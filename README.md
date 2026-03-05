# Task 7

## Project Setup

### Prerequisites
Make sure you have the following installed:

- **Java 25**  
  _(or use [SDKMAN!](https://sdkman.io); a `.sdkmanrc` file is included)_
- **Maven 3.9**  
  _(Maven Wrapper `mvnw` is included)_
- **Docker** running in the background

## Part 1

### Налаштувати реплікацію в конфігурації: Primary with Two Secondary Members (P-S-S) (всі ноди можуть бути запущені як окремі процеси або у Docker контейнерах)
Run mongodb cluster:
```shell
docker compose -f compose.yml up -d
docker ps
docker compose exec mongo3 mongosh "mongodb://mongo1:27017,mongo2:27017,mongo3:27017/?replicaSet=myReplicaSet"
```
Verify that the cluster is up and running.
```shell
rs.status()
```

### Спробувати зробити запис з однією відключеною нодою та write concern рівнім 3 та нескінченім таймаутом. Спробувати під час таймаута включити відключену ноду 
Stop one of the nodes:
```shell
docker pause mongo2
```
```mongodb-json
db.webcollection.insertOne(
{ "name": "MongoDB", createdAt: new Date() },
{ writeConcern: { w: 3, wtimeout: 0 } }
)
```
While the mongo2 is stopped, the insert operation will wait for the node to be up again.
```shell
docker unpause mongo2
```
After the node is up again, the insert operation will complete successfully.
![](./screenshots/screenshot1.png)

### Аналогічно попередньому пункту, але задати скінченний таймаут та дочекатись його закінчення. Перевірити чи данні записались і чи доступні на читання з рівнем readConcern: “majority”
Stop one of the nodes:
```shell
docker pause mongo2
```
```mongodb-json
db.webcollection.insertOne(
{ "name": "MongoDB with timeout", createdAt: new Date() },
{ writeConcern: { w: 3, wtimeout: 10000 } }
)
```
After the timeout is reached, find all the documents in the collection.
```mongodb-json
db.webcollection.find({}).readConcern("majority")
```

<details>
<summary>Result</summary>

![](./screenshots/screenshot2.png)

</details>

The document is available for reading in the collection because the majority of the nodes (2) are up.
```shell
docker unpause mongo2
```

### Продемонструвати перевибори primary node відключивши поточний primary (Replica Set Elections)

Checking which node is primary:
```mongodb-json
rs.status()
```
Stop the primary node
```shell
docker pause mongo1
```

Do an insert
```mongodb-json
db.webcollection.insertOne(
{ "name": "MongoDB another primary", createdAt: new Date() }
)
```

Starting the mongo1 again and wait for being available in the cluster
```shell
docker unpause mongo1
```

Connect to mongo1 and find the document
```shell
docker compose exec mongo1 mongosh "mongodb://mongo1:27017/?directConnection=true&readPreference=secondary"
```
```mongodb-json
db.hello().me
db.webcollection.find({}).readConcern("local")
```

![](./screenshots/screenshot3.png)

### Привести кластер до неконсистентного стану користуючись моментом часу коли primary node не одразу помічає відсутність secondary node

#### відключивши дві secondary node, протягом 5 сек. на мастер записати значення (з w:1) і перевірити, що воно записалось
<details>
<summary>Initial cluster state</summary>

```mongodb-json
rs.status()
{
  set: 'myReplicaSet',
  date: ISODate('2026-03-05T11:43:51.860Z'),
  myState: 1,
  term: Long('1'),
  syncSourceHost: '',
  syncSourceId: -1,
  heartbeatIntervalMillis: Long('2000'),
  majorityVoteCount: 2,
  writeMajorityCount: 2,
  votingMembersCount: 3,
  writableVotingMembersCount: 3,
  optimes: {
    lastCommittedOpTime: { ts: Timestamp({ t: 1772711023, i: 1 }), t: Long('1') },
    lastCommittedWallTime: ISODate('2026-03-05T11:43:43.053Z'),
    readConcernMajorityOpTime: { ts: Timestamp({ t: 1772711023, i: 1 }), t: Long('1') },
    appliedOpTime: { ts: Timestamp({ t: 1772711023, i: 1 }), t: Long('1') },
    durableOpTime: { ts: Timestamp({ t: 1772711023, i: 1 }), t: Long('1') },
    writtenOpTime: { ts: Timestamp({ t: 1772711023, i: 1 }), t: Long('1') },
    lastAppliedWallTime: ISODate('2026-03-05T11:43:43.053Z'),
    lastDurableWallTime: ISODate('2026-03-05T11:43:43.053Z'),
    lastWrittenWallTime: ISODate('2026-03-05T11:43:43.053Z')
  },
  lastStableRecoveryTimestamp: Timestamp({ t: 1772710992, i: 1 }),
  electionCandidateMetrics: {
    lastElectionReason: 'electionTimeout',
    lastElectionDate: ISODate('2026-03-05T11:43:23.023Z'),
    electionTerm: Long('1'),
    lastCommittedOpTimeAtElection: { ts: Timestamp({ t: 1772710992, i: 1 }), t: Long('-1') },
    lastSeenWrittenOpTimeAtElection: { ts: Timestamp({ t: 1772710992, i: 1 }), t: Long('-1') },
    lastSeenOpTimeAtElection: { ts: Timestamp({ t: 1772710992, i: 1 }), t: Long('-1') },
    numVotesNeeded: 2,
    priorityAtElection: 1,
    electionTimeoutMillis: Long('10000'),
    numCatchUpOps: Long('0'),
    newTermStartDate: ISODate('2026-03-05T11:43:23.042Z'),
    wMajorityWriteAvailabilityDate: ISODate('2026-03-05T11:43:23.544Z')
  },
  members: [
    {
      _id: 0,
      name: 'mongo1:27017',
      health: 1,
      state: 1,
      stateStr: 'PRIMARY',
      uptime: 45,
      optime: { ts: Timestamp({ t: 1772711023, i: 1 }), t: Long('1') },
      optimeDate: ISODate('2026-03-05T11:43:43.000Z'),
      optimeWritten: { ts: Timestamp({ t: 1772711023, i: 1 }), t: Long('1') },
      optimeWrittenDate: ISODate('2026-03-05T11:43:43.000Z'),
      lastAppliedWallTime: ISODate('2026-03-05T11:43:43.053Z'),
      lastDurableWallTime: ISODate('2026-03-05T11:43:43.053Z'),
      lastWrittenWallTime: ISODate('2026-03-05T11:43:43.053Z'),
      syncSourceHost: '',
      syncSourceId: -1,
      infoMessage: 'Could not find member to sync from',
      electionTime: Timestamp({ t: 1772711003, i: 1 }),
      electionDate: ISODate('2026-03-05T11:43:23.000Z'),
      configVersion: 1,
      configTerm: 1,
      self: true,
      lastHeartbeatMessage: ''
    },
    {
      _id: 1,
      name: 'mongo2:27017',
      health: 1,
      state: 2,
      stateStr: 'SECONDARY',
      uptime: 39,
      optime: { ts: Timestamp({ t: 1772711023, i: 1 }), t: Long('1') },
      optimeDurable: { ts: Timestamp({ t: 1772711023, i: 1 }), t: Long('1') },
      optimeWritten: { ts: Timestamp({ t: 1772711023, i: 1 }), t: Long('1') },
      optimeDate: ISODate('2026-03-05T11:43:43.000Z'),
      optimeDurableDate: ISODate('2026-03-05T11:43:43.000Z'),
      optimeWrittenDate: ISODate('2026-03-05T11:43:43.000Z'),
      lastAppliedWallTime: ISODate('2026-03-05T11:43:43.053Z'),
      lastDurableWallTime: ISODate('2026-03-05T11:43:43.053Z'),
      lastWrittenWallTime: ISODate('2026-03-05T11:43:43.053Z'),
      lastHeartbeat: ISODate('2026-03-05T11:43:51.075Z'),
      lastHeartbeatRecv: ISODate('2026-03-05T11:43:50.059Z'),
      pingMs: Long('0'),
      lastHeartbeatMessage: '',
      syncSourceHost: 'mongo1:27017',
      syncSourceId: 0,
      infoMessage: '',
      configVersion: 1,
      configTerm: 1
    },
    {
      _id: 2,
      name: 'mongo3:27017',
      health: 1,
      state: 2,
      stateStr: 'SECONDARY',
      uptime: 39,
      optime: { ts: Timestamp({ t: 1772711023, i: 1 }), t: Long('1') },
      optimeDurable: { ts: Timestamp({ t: 1772711023, i: 1 }), t: Long('1') },
      optimeWritten: { ts: Timestamp({ t: 1772711023, i: 1 }), t: Long('1') },
      optimeDate: ISODate('2026-03-05T11:43:43.000Z'),
      optimeDurableDate: ISODate('2026-03-05T11:43:43.000Z'),
      optimeWrittenDate: ISODate('2026-03-05T11:43:43.000Z'),
      lastAppliedWallTime: ISODate('2026-03-05T11:43:43.053Z'),
      lastDurableWallTime: ISODate('2026-03-05T11:43:43.053Z'),
      lastWrittenWallTime: ISODate('2026-03-05T11:43:43.053Z'),
      lastHeartbeat: ISODate('2026-03-05T11:43:51.075Z'),
      lastHeartbeatRecv: ISODate('2026-03-05T11:43:50.060Z'),
      pingMs: Long('0'),
      lastHeartbeatMessage: '',
      syncSourceHost: 'mongo1:27017',
      syncSourceId: 0,
      infoMessage: '',
      configVersion: 1,
      configTerm: 1
    }
  ],
  ok: 1,
  '$clusterTime': {
    clusterTime: Timestamp({ t: 1772711023, i: 1 }),
    signature: {
      hash: Binary.createFromBase64('AAAAAAAAAAAAAAAAAAAAAAAAAAA=', 0),
      keyId: Long('0')
    }
  },
  operationTime: Timestamp({ t: 1772711023, i: 1 })
}
```
</details>

Disconnect two secondaries
```shell
docker network disconnect distributeddatabases_default mongo2
docker network disconnect distributeddatabases_default mongo3
```

Insert the document
```mongodb-json
db.webcollection.insertOne(
{ "name": "MongoDB wc1", createdAt: new Date() },
{ writeConcern: { w: 1, wtimeout: 10 } }
)

db.webcollection.find({}).readConcern("local")
db.webcollection.find({}).readConcern("majority")
db.webcollection.find({}).readConcern("linearizable")
```
![](./screenshots/screenshot4.png)
#### включити дві інші ноди таким чином, щоб вони не бачили попереднього мастера (його можна відключити) і дочекатись поки вони оберуть нового мастера

```shell
docker network disconnect distributeddatabases_default mongo1
docker network connect distributeddatabases_default mongo2
docker network connect distributeddatabases_default mongo3
```
<details>
<summary>Cluster state with 2 nodes</summary>

```mongodb-json
rs.status()
{
  set: 'myReplicaSet',
  date: ISODate('2026-03-05T11:46:06.612Z'),
  myState: 1,
  term: Long('2'),
  syncSourceHost: '',
  syncSourceId: -1,
  heartbeatIntervalMillis: Long('2000'),
  majorityVoteCount: 2,
  writeMajorityCount: 2,
  votingMembersCount: 3,
  writableVotingMembersCount: 3,
  optimes: {
    lastCommittedOpTime: { ts: Timestamp({ t: 1772711160, i: 1 }), t: Long('2') },
    lastCommittedWallTime: ISODate('2026-03-05T11:46:00.045Z'),
    readConcernMajorityOpTime: { ts: Timestamp({ t: 1772711160, i: 1 }), t: Long('2') },
    appliedOpTime: { ts: Timestamp({ t: 1772711160, i: 1 }), t: Long('2') },
    durableOpTime: { ts: Timestamp({ t: 1772711160, i: 1 }), t: Long('2') },
    writtenOpTime: { ts: Timestamp({ t: 1772711160, i: 1 }), t: Long('2') },
    lastAppliedWallTime: ISODate('2026-03-05T11:46:00.045Z'),
    lastDurableWallTime: ISODate('2026-03-05T11:46:00.045Z'),
    lastWrittenWallTime: ISODate('2026-03-05T11:46:00.045Z')
  },
  lastStableRecoveryTimestamp: Timestamp({ t: 1772711053, i: 1 }),
  electionCandidateMetrics: {
    lastElectionReason: 'electionTimeout',
    lastElectionDate: ISODate('2026-03-05T11:45:50.027Z'),
    electionTerm: Long('2'),
    lastCommittedOpTimeAtElection: { ts: Timestamp({ t: 1772711053, i: 1 }), t: Long('1') },
    lastSeenWrittenOpTimeAtElection: { ts: Timestamp({ t: 1772711053, i: 1 }), t: Long('1') },
    lastSeenOpTimeAtElection: { ts: Timestamp({ t: 1772711053, i: 1 }), t: Long('1') },
    numVotesNeeded: 2,
    priorityAtElection: 1,
    electionTimeoutMillis: Long('10000'),
    numCatchUpOps: Long('0'),
    newTermStartDate: ISODate('2026-03-05T11:45:50.042Z'),
    wMajorityWriteAvailabilityDate: ISODate('2026-03-05T11:45:50.142Z')
  },
  electionParticipantMetrics: {
    votedForCandidate: true,
    electionTerm: Long('1'),
    lastVoteDate: ISODate('2026-03-05T11:43:23.024Z'),
    electionCandidateMemberId: 0,
    voteReason: '',
    lastWrittenOpTimeAtElection: { ts: Timestamp({ t: 1772710992, i: 1 }), t: Long('-1') },
    maxWrittenOpTimeInSet: { ts: Timestamp({ t: 1772710992, i: 1 }), t: Long('-1') },
    lastAppliedOpTimeAtElection: { ts: Timestamp({ t: 1772710992, i: 1 }), t: Long('-1') },
    maxAppliedOpTimeInSet: { ts: Timestamp({ t: 1772710992, i: 1 }), t: Long('-1') },
    priorityAtElection: 1
  },
  members: [
    {
      _id: 0,
      name: 'mongo1:27017',
      health: 0,
      state: 8,
      stateStr: '(not reachable/healthy)',
      uptime: 0,
      optime: { ts: Timestamp({ t: 0, i: 0 }), t: Long('-1') },
      optimeDurable: { ts: Timestamp({ t: 0, i: 0 }), t: Long('-1') },
      optimeWritten: { ts: Timestamp({ t: 0, i: 0 }), t: Long('-1') },
      optimeDate: ISODate('1970-01-01T00:00:00.000Z'),
      optimeDurableDate: ISODate('1970-01-01T00:00:00.000Z'),
      optimeWrittenDate: ISODate('1970-01-01T00:00:00.000Z'),
      lastAppliedWallTime: ISODate('2026-03-05T11:44:13.056Z'),
      lastDurableWallTime: ISODate('2026-03-05T11:44:13.056Z'),
      lastWrittenWallTime: ISODate('2026-03-05T11:44:13.056Z'),
      lastHeartbeat: ISODate('2026-03-05T11:46:06.163Z'),
      lastHeartbeatRecv: ISODate('2026-03-05T11:44:13.124Z'),
      pingMs: Long('0'),
      lastHeartbeatMessage: 'Error connecting to mongo1:27017 :: caused by :: Could not find address for mongo1:27017: SocketException: onInvoke :: caused by :: Host not found (authoritative)',
      syncSourceHost: '',
      syncSourceId: -1,
      infoMessage: '',
      configVersion: 1,
      configTerm: 1
    },
    {
      _id: 1,
      name: 'mongo2:27017',
      health: 1,
      state: 2,
      stateStr: 'SECONDARY',
      uptime: 17,
      optime: { ts: Timestamp({ t: 1772711160, i: 1 }), t: Long('2') },
      optimeDurable: { ts: Timestamp({ t: 1772711160, i: 1 }), t: Long('2') },
      optimeWritten: { ts: Timestamp({ t: 1772711160, i: 1 }), t: Long('2') },
      optimeDate: ISODate('2026-03-05T11:46:00.000Z'),
      optimeDurableDate: ISODate('2026-03-05T11:46:00.000Z'),
      optimeWrittenDate: ISODate('2026-03-05T11:46:00.000Z'),
      lastAppliedWallTime: ISODate('2026-03-05T11:46:00.045Z'),
      lastDurableWallTime: ISODate('2026-03-05T11:46:00.045Z'),
      lastWrittenWallTime: ISODate('2026-03-05T11:46:00.045Z'),
      lastHeartbeat: ISODate('2026-03-05T11:46:06.062Z'),
      lastHeartbeatRecv: ISODate('2026-03-05T11:46:06.579Z'),
      pingMs: Long('0'),
      lastHeartbeatMessage: '',
      syncSourceHost: 'mongo3:27017',
      syncSourceId: 2,
      infoMessage: '',
      configVersion: 1,
      configTerm: 2
    },
    {
      _id: 2,
      name: 'mongo3:27017',
      health: 1,
      state: 1,
      stateStr: 'PRIMARY',
      uptime: 180,
      optime: { ts: Timestamp({ t: 1772711160, i: 1 }), t: Long('2') },
      optimeDate: ISODate('2026-03-05T11:46:00.000Z'),
      optimeWritten: { ts: Timestamp({ t: 1772711160, i: 1 }), t: Long('2') },
      optimeWrittenDate: ISODate('2026-03-05T11:46:00.000Z'),
      lastAppliedWallTime: ISODate('2026-03-05T11:46:00.045Z'),
      lastDurableWallTime: ISODate('2026-03-05T11:46:00.045Z'),
      lastWrittenWallTime: ISODate('2026-03-05T11:46:00.045Z'),
      syncSourceHost: '',
      syncSourceId: -1,
      infoMessage: 'Could not find member to sync from',
      electionTime: Timestamp({ t: 1772711150, i: 1 }),
      electionDate: ISODate('2026-03-05T11:45:50.000Z'),
      configVersion: 1,
      configTerm: 2,
      self: true,
      lastHeartbeatMessage: ''
    }
  ],
  ok: 1,
  '$clusterTime': {
    clusterTime: Timestamp({ t: 1772711160, i: 1 }),
    signature: {
      hash: Binary.createFromBase64('AAAAAAAAAAAAAAAAAAAAAAAAAAA=', 0),
      keyId: Long('0')
    }
  },
  operationTime: Timestamp({ t: 1772711160, i: 1 })
}
```
</details>

The cluster do not have any data in the collection.
```mongodb-json
db.webcollection.find({})
```

#### підключити (включити) попередню primary-ноду до кластеру і подивитись, що сталось зі значенням яке було на неї записано - воно має зникнути
```shell
docker network connect distributeddatabases_default mongo1
```
Still, the cluster do not have any data in the collection.
```mongodb-json
db.webcollection.find({})
```

### Земулювати eventual consistency за допомогою установки затримки реплікації для репліки

```mongodb-json
cfg = rs.conf();
cfg.members[0].priority = 0;
cfg.members[0].hidden = true;
cfg.members[0].secondaryDelaySecs = 30;
cfg.version++;
rs.reconfig(cfg);
```

```mongodb-json
db.webcollection.insertOne(
{ "name": "MongoDB with delay", createdAt: new Date() }
)
```

Connect to the mongo1 directly to verify that the document is not replicated.
```shell
docker compose exec mongo1 mongosh "mongodb://mongo1:27017/?directConnection=true"
```

After 30 seconds the secondary will receive the document.
```mongodb-json
db.webcollection.find({})
```
![](./screenshots/screenshot5.png)

### Лишити primary та secondary  для якої налаштована затримка реплікації (інший secondary відключити). Записати декілька значень. Спробувати прочитати значення з readConcern: {level: "linearizable"} Має бути затримка поки значення не реплікуються на більшість нод
<details>
<summary>Cluster state with 2 nodes</summary>

```mongodb-json
rs.status()
{
  set: 'myReplicaSet',
  date: ISODate('2026-03-05T12:19:27.159Z'),
  myState: 1,
  term: Long('2'),
  syncSourceHost: '',
  syncSourceId: -1,
  heartbeatIntervalMillis: Long('2000'),
  majorityVoteCount: 2,
  writeMajorityCount: 2,
  votingMembersCount: 3,
  writableVotingMembersCount: 3,
  optimes: {
    lastCommittedOpTime: { ts: Timestamp({ t: 1772713130, i: 1 }), t: Long('2') },
    lastCommittedWallTime: ISODate('2026-03-05T12:18:50.676Z'),
    readConcernMajorityOpTime: { ts: Timestamp({ t: 1772713130, i: 1 }), t: Long('2') },
    appliedOpTime: { ts: Timestamp({ t: 1772713160, i: 1 }), t: Long('2') },
    durableOpTime: { ts: Timestamp({ t: 1772713160, i: 1 }), t: Long('2') },
    writtenOpTime: { ts: Timestamp({ t: 1772713160, i: 1 }), t: Long('2') },
    lastAppliedWallTime: ISODate('2026-03-05T12:19:20.687Z'),
    lastDurableWallTime: ISODate('2026-03-05T12:19:20.687Z'),
    lastWrittenWallTime: ISODate('2026-03-05T12:19:20.687Z')
  },
  lastStableRecoveryTimestamp: Timestamp({ t: 1772713130, i: 1 }),
  electionCandidateMetrics: {
    lastElectionReason: 'electionTimeout',
    lastElectionDate: ISODate('2026-03-05T11:45:50.027Z'),
    electionTerm: Long('2'),
    lastCommittedOpTimeAtElection: { ts: Timestamp({ t: 1772711053, i: 1 }), t: Long('1') },
    lastSeenWrittenOpTimeAtElection: { ts: Timestamp({ t: 1772711053, i: 1 }), t: Long('1') },
    lastSeenOpTimeAtElection: { ts: Timestamp({ t: 1772711053, i: 1 }), t: Long('1') },
    numVotesNeeded: 2,
    priorityAtElection: 1,
    electionTimeoutMillis: Long('10000'),
    numCatchUpOps: Long('0'),
    newTermStartDate: ISODate('2026-03-05T11:45:50.042Z'),
    wMajorityWriteAvailabilityDate: ISODate('2026-03-05T11:45:50.142Z')
  },
  electionParticipantMetrics: {
    votedForCandidate: true,
    electionTerm: Long('1'),
    lastVoteDate: ISODate('2026-03-05T11:43:23.024Z'),
    electionCandidateMemberId: 0,
    voteReason: '',
    lastWrittenOpTimeAtElection: { ts: Timestamp({ t: 1772710992, i: 1 }), t: Long('-1') },
    maxWrittenOpTimeInSet: { ts: Timestamp({ t: 1772710992, i: 1 }), t: Long('-1') },
    lastAppliedOpTimeAtElection: { ts: Timestamp({ t: 1772710992, i: 1 }), t: Long('-1') },
    maxAppliedOpTimeInSet: { ts: Timestamp({ t: 1772710992, i: 1 }), t: Long('-1') },
    priorityAtElection: 1
  },
  members: [
    {
      _id: 0,
      name: 'mongo1:27017',
      health: 1,
      state: 2,
      stateStr: 'SECONDARY',
      uptime: 1972,
      optime: { ts: Timestamp({ t: 1772713130, i: 1 }), t: Long('2') },
      optimeDurable: { ts: Timestamp({ t: 1772713130, i: 1 }), t: Long('2') },
      optimeWritten: { ts: Timestamp({ t: 1772713130, i: 1 }), t: Long('2') },
      optimeDate: ISODate('2026-03-05T12:18:50.000Z'),
      optimeDurableDate: ISODate('2026-03-05T12:18:50.000Z'),
      optimeWrittenDate: ISODate('2026-03-05T12:18:50.000Z'),
      lastAppliedWallTime: ISODate('2026-03-05T12:18:50.676Z'),
      lastDurableWallTime: ISODate('2026-03-05T12:18:50.676Z'),
      lastWrittenWallTime: ISODate('2026-03-05T12:18:50.676Z'),
      lastHeartbeat: ISODate('2026-03-05T12:19:26.030Z'),
      lastHeartbeatRecv: ISODate('2026-03-05T12:19:26.030Z'),
      pingMs: Long('0'),
      lastHeartbeatMessage: '',
      syncSourceHost: 'mongo3:27017',
      syncSourceId: 2,
      infoMessage: '',
      configVersion: 2,
      configTerm: 2
    },
    {
      _id: 1,
      name: 'mongo2:27017',
      health: 0,
      state: 8,
      stateStr: '(not reachable/healthy)',
      uptime: 0,
      optime: { ts: Timestamp({ t: 0, i: 0 }), t: Long('-1') },
      optimeDurable: { ts: Timestamp({ t: 0, i: 0 }), t: Long('-1') },
      optimeWritten: { ts: Timestamp({ t: 0, i: 0 }), t: Long('-1') },
      optimeDate: ISODate('1970-01-01T00:00:00.000Z'),
      optimeDurableDate: ISODate('1970-01-01T00:00:00.000Z'),
      optimeWrittenDate: ISODate('1970-01-01T00:00:00.000Z'),
      lastAppliedWallTime: ISODate('2026-03-05T12:14:40.610Z'),
      lastDurableWallTime: ISODate('2026-03-05T12:14:40.610Z'),
      lastWrittenWallTime: ISODate('2026-03-05T12:14:40.610Z'),
      lastHeartbeat: ISODate('2026-03-05T12:19:27.065Z'),
      lastHeartbeatRecv: ISODate('2026-03-05T12:14:41.630Z'),
      pingMs: Long('0'),
      lastHeartbeatMessage: 'Error connecting to mongo2:27017 :: caused by :: Could not find address for mongo2:27017: SocketException: onInvoke :: caused by :: Host not found (authoritative)',
      syncSourceHost: '',
      syncSourceId: -1,
      infoMessage: '',
      configVersion: 2,
      configTerm: 2
    },
    {
      _id: 2,
      name: 'mongo3:27017',
      health: 1,
      state: 1,
      stateStr: 'PRIMARY',
      uptime: 2181,
      optime: { ts: Timestamp({ t: 1772713160, i: 1 }), t: Long('2') },
      optimeDate: ISODate('2026-03-05T12:19:20.000Z'),
      optimeWritten: { ts: Timestamp({ t: 1772713160, i: 1 }), t: Long('2') },
      optimeWrittenDate: ISODate('2026-03-05T12:19:20.000Z'),
      lastAppliedWallTime: ISODate('2026-03-05T12:19:20.687Z'),
      lastDurableWallTime: ISODate('2026-03-05T12:19:20.687Z'),
      lastWrittenWallTime: ISODate('2026-03-05T12:19:20.687Z'),
      syncSourceHost: '',
      syncSourceId: -1,
      infoMessage: '',
      electionTime: Timestamp({ t: 1772711150, i: 1 }),
      electionDate: ISODate('2026-03-05T11:45:50.000Z'),
      configVersion: 2,
      configTerm: 2,
      self: true,
      lastHeartbeatMessage: ''
    }
  ],
  ok: 1,
  '$clusterTime': {
    clusterTime: Timestamp({ t: 1772713160, i: 1 }),
    signature: {
      hash: Binary.createFromBase64('AAAAAAAAAAAAAAAAAAAAAAAAAAA=', 0),
      keyId: Long('0')
    }
  },
  operationTime: Timestamp({ t: 1772713160, i: 1 })
}
```
</details>

Adding a document to the collection.
```mongodb-json
print(new Date(Date.now()).toISOString());
db.webcollection.insertOne(
{ "name": "MongoDB eventual", createdAt: new Date() }
);
print(new Date(Date.now()).toISOString())
```

![](./screenshots/screenshot6.png)

Reading the collection documents.
```mongodb-json
print(new Date(Date.now()).toISOString());
print(db.webcollection.find({}).readConcern("linearizable"));
print(new Date(Date.now()).toISOString());
```
![](./screenshots/screenshot7.png)

## Part 2

Running the app inside the docker to resolve an issue with the connection to the database.
```shell
# Build the application
./mvnw clean compile jib:dockerBuild

# Run the mongo cluster
docker compose -f compose.yml up

# Run the application
docker compose -f compose-app.yml up
```

### Task 1
Вказавши у парметрах findOneAndUpdate writeConcern = 1 (це буде означати, що запис іде тільки на Primary ноду і не чекає відповіді від Secondary), запустіть 10 клієнтів  з інкрементом по 10_000 на кожному з них. Виміряйте час виконання та перевірте чи кінцеве значення буде дорівнювати очікуваному - 100К

#### Execution

Run the test
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.WebCounterW1Simulation
```
![](./screenshots/screenshot8.png)

Get counter value
```shell
curl -X GET  "http://localhost:8080/counter"
```
Increment with writeConcern = 1
```shell
curl -X POST "http://localhost:8080/counter/inc?writeConcern=1"
```

### Task 2
Вказавши у парметрах findOneAndUpdate writeConcern = majority (це буде означати, що Primary чекає поки значення запишется на більшість нод), запустіть 10 клієнтів  з інкрементом по 10_000 на кожному з них. Виміряйте час виконання та перевірте чи кінцеве значення буде дорівнювати очікуваному - 100К

#### Execution

Run the test
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.WebCounterMajoritySimulation
```
![](./screenshots/screenshot9.png)

Get counter value
```shell
curl -X GET  "http://localhost:8080/counter"
```
Increment with writeConcern = 1
```shell
curl -X POST "http://localhost:8080/counter/inc?writeConcern=majority"
```

### Task 3
Повторно запустить код при writeConcern = 1, але тепер під час роботи відключіть Primary ноду і подивитись що буде обрана інша Primary нода, яка продовжить обробку запитів, і чи кінцевий результат буде коректним.

#### Execution

Run the test
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.WebCounterW1Simulation
```

Pause a primary node
```shell
docker pause mongo1
```
![](./screenshots/screenshot10.png)

*Result* counter value is 100000

There were 40 errors that were retried.

### Task 4
Повторно запустить код при writeConcern = majority, але тепер під час роботи відключіть Primary ноду і подивитись що буде обрана інша Primary нода, яка продовжить обробку запитів, і чи кінцевий результат буде коректним.

#### Execution

Run the test
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.WebCounterMajoritySimulation
```

Disconnect a primary node
```shell
docker pause mongo2
```
![](./screenshots/screenshot11.png)

*Result* counter value is 100000

There were 40 errors that were retried.