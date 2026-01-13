# Task 3

## Project Setup

### Prerequisites
Make sure you have the following installed:

- **Java 25**  
  _(or use [SDKMAN!](https://sdkman.io); a `.sdkmanrc` file is included)_
- **Maven 3.9**  
  _(Maven Wrapper `mvnw` is included)_
- **Docker** running in the background
- Following the [Hazelcast docs](https://docs.hazelcast.com/hazelcast/5.6/getting-started/get-started-docker#step-2-start-a-local-member)
  In the [compose.yml](./compose.yml) replace 192.168.0.100 with your host IP
```shell
# MacOS
ipconfig getifaddr en0
# > 192.168.0.100
```
- **Run** the app
```shell
./mvnw spring-boot:run
```
- **Reset** counters (if needed)

 > Just restart the app
## Part 1. Distributed Map (no locking)

[service source code](./src/main/java/com/example/ds/counter/DistributedMapCounterService.java)

Run the test:
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.DistributedMapSimulation
```

![screenshot1](./screenshots/part1.png)

It took 13s and the result counter was 18624.
Obviously, I faced the lost-update issue.

### Manual call
```shell
curl -XPOST http://localhost:8080/distributed-map/inc/1   
curl -XGET http://localhost:8080/distributed-map/count/1
```

## Part 2. Pessimistic lock
[service source code](./src/main/java/com/example/ds/counter/PessimisticLockCounterService.java)

Run the test:
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.PessimisticLockSimulation
```
![screenshot2](./screenshots/part2.png)

It took 1m 45s and the result counter was 100000. No errors.

### Manual call
```shell
curl -XPOST http://localhost:8080/pessimistic-lock/inc/2
curl -XGET http://localhost:8080/pessimistic-lock/count/2 
```

## Part 3. Optimistic lock

[service source code](./src/main/java/com/example/ds/counter/OptimisticLockCounterService.java)

Run the test:
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.OptimisticLockSimulation
```
![screenshot3](./screenshots/part3.png)

It took 45s and the result counter was 100K. 
`IMap.replace` result check and infinite retry made it possible to have the correct counter value.
No errors.

### Manual call
```shell
curl -XPOST http://localhost:8080/optimistic-lock/inc/3
curl -XGET http://localhost:8080/optimistic-lock/count/3
```

## Part 4. Pessimistic lock (one node deleted)
[service source code](./src/main/java/com/example/ds/counter/PessimisticLockCounterService.java)

Run the test:
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.PessimisticLockSimulation
```
![screenshot4](./screenshots/part4.png)

It took 2m 04s and the result counter was 100000. No errors.

There were logs about reties to the failed node. Eventually, the failed node was removed from the cluster
```text
2026-01-13T13:04:23.254+02:00  WARN 81246 --- [task3] [nt_1.internal-8] c.h.c.i.c.ClientConnectionManager        : hz.client_1 [task3] [5.4.0] Could not connect to member 02abfeb4-2738-4b64-89d4-870a798190df, reason com.hazelcast.core.HazelcastException: java.io.IOException: Connection refused to address /192.168.0.100:5702
2026-01-13T13:04:24.230+02:00  INFO 81246 --- [task3] [lient_1.event-4] c.h.c.impl.spi.ClientClusterService      : hz.client_1 [task3] [5.4.0]

Members [2] {
        Member [192.168.0.100]:5701 - 6ed26040-5989-45ef-9e29-5587608c7325
        Member [192.168.0.100]:5703 - c952ff52-0eb6-42b0-a616-9760d677c7d7
}

```

### Manual call
```shell
curl -XPOST http://localhost:8080/pessimistic-lock/inc/2
curl -XGET http://localhost:8080/pessimistic-lock/count/2 
```

## Part 5. Optimistic lock (one node deleted)

[service source code](./src/main/java/com/example/ds/counter/OptimisticLockCounterService.java)

Run the test:
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.OptimisticLockSimulation
```
![screenshot3](./screenshots/part5.png)

It took 1m 0s and the result counter was 99996. Distributed map does not guarantee replication before failure.
There were logs about reties to the failed node. Eventually, the failed node was removed from the cluster
```text
2026-01-13T14:00:47.098+02:00  WARN 84340 --- [task3] [nt_1.internal-8] c.h.c.i.c.ClientConnectionManager        : hz.client_1 [task3] [5.4.0] Could not connect to member 7a1950d6-6dc9-4633-8863-ff81a4237355, reason com.hazelcast.core.HazelcastException: java.io.IOException: Connection refused to address /192.168.0.100:5703
2026-01-13T14:00:47.137+02:00  INFO 84340 --- [task3] [lient_1.event-4] c.h.c.impl.spi.ClientClusterService      : hz.client_1 [task3] [5.4.0] 

Members [2] {
        Member [192.168.0.100]:5701 - f6de1355-c179-4864-8f5d-fc3922dcf40e
        Member [192.168.0.100]:5702 - dcb5c824-a341-4961-afaf-0044c45c749d
}
```

### Manual call
```shell
curl -XPOST http://localhost:8080/optimistic-lock/inc/3
curl -XGET http://localhost:8080/optimistic-lock/count/3
```

## Part 6. Atomic long

[service source code](./src/main/java/com/example/ds/counter/AtomicLongCounterService.java)

[Enable CP subsystem by uncommenting the config](./hazelcast.yaml)

Run the test:
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.AtomicLongSimulation
```
![screenshot6](./screenshots/part6.png)

It took 16s and the result counter was 100K.
No errors.

### Manual call
```shell
curl -XPOST http://localhost:8080/atomic-long/inc/3 
curl -XGET http://localhost:8080/atomic-long/count/3 
```

## Part 7. Atomic long with a leader failure

[service source code](./src/main/java/com/example/ds/counter/AtomicLongCounterService.java)

Run the test:
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.AtomicLongSimulation
```
![screenshot7](./screenshots/part7.png)

It took 33s and the result counter was 100K.
No errors.

On the app side:
```text
2026-01-13T14:24:40.768+02:00  WARN 86291 --- [task3] [nt_1.internal-7] c.h.c.i.c.ClientConnectionManager        : hz.client_1 [task3] [5.4.0] Could not connect to member 8fa987dd-4552-49d0-9f84-61e0568bfc59, reason com.hazelcast.core.HazelcastException: java.io.IOException: Connection refused to address /192.168.0.100:5702
2026-01-13T14:24:41.565+02:00  INFO 86291 --- [task3] [lient_1.event-2] c.h.c.impl.spi.ClientClusterService      : hz.client_1 [task3] [5.4.0] 

Members [2] {
        Member [192.168.0.100]:5701 - e700c3cc-dd92-4909-97b5-87435a17f9c6
        Member [192.168.0.100]:5703 - 63805ddd-7b33-4785-a9eb-fe62a44ed93d
}
```

On the cluster side:
```text
2026-01-13 12:21:47,941 [ INFO] [hz.elegant_goldwasser.partition-operation.thread-2] [c.h.c.i.r.i.RaftNode(default)]: [192.168.0.100]:5703 [task3] [5.4.0] 

CP Group Members {groupId: default(9336), size:3, term:2, logIndex:0} [
        CPMember{uuid=63805ddd-7b33-4785-a9eb-fe62a44ed93d, address=[192.168.0.100]:5703} - FOLLOWER this
        CPMember{uuid=8fa987dd-4552-49d0-9f84-61e0568bfc59, address=[192.168.0.100]:5702} - LEADER
        CPMember{uuid=e700c3cc-dd92-4909-97b5-87435a17f9c6, address=[192.168.0.100]:5701}
]
2026-01-13 12:24:26,270 [ INFO] [hz.elegant_goldwasser.IO.thread-in-0] [c.h.i.s.t.TcpServerConnection]: [192.168.0.100]:5703 [task3] [5.4.0] Connection[id=4, /172.18.0.3:5701->/172.18.0.2:42599, qualifier=null, endpoint=[192.168.0.100]:5702, remoteUuid=8fa987dd-4552-49d0-9f84-61e0568bfc59, alive=false, connectionType=MEMBER, planeIndex=0] closed. Reason: Connection closed by the other side
2026-01-13 12:24:26,270 [ WARN] [hz.elegant_goldwasser.IO.thread-in-2] [c.h.i.s.t.TcpServerConnection]: [192.168.0.100]:5703 [task3] [5.4.0] Connection[id=2, /172.18.0.3:55459->hazelcast-member-2/172.18.0.2:5701, qualifier=null, endpoint=[192.168.0.100]:5702, remoteUuid=8fa987dd-4552-49d0-9f84-61e0568bfc59, alive=false, connectionType=MEMBER, planeIndex=0] closed. Reason: Exception in Connection[id=2, /172.18.0.3:55459->hazelcast-member-2/172.18.0.2:5701, qualifier=null, endpoint=[192.168.0.100]:5702, remoteUuid=8fa987dd-4552-49d0-9f84-61e0568bfc59, alive=true, connectionType=MEMBER, planeIndex=0], thread=hz.elegant_goldwasser.IO.thread-in-2
java.net.SocketException: Connection reset
        at java.base/sun.nio.ch.SocketChannelImpl.throwConnectionReset(SocketChannelImpl.java:401) ~[?:?]
        at java.base/sun.nio.ch.SocketChannelImpl.read(SocketChannelImpl.java:434) ~[?:?]
        at com.hazelcast.internal.networking.nio.NioInboundPipeline.process(NioInboundPipeline.java:115) ~[hazelcast-5.4.0.jar:5.4.0]
        at com.hazelcast.internal.networking.nio.NioThread.processSelectionKey(NioThread.java:383) [hazelcast-5.4.0.jar:5.4.0]
        at com.hazelcast.internal.networking.nio.NioThread.processSelectionKeys(NioThread.java:368) [hazelcast-5.4.0.jar:5.4.0]
        at com.hazelcast.internal.networking.nio.NioThread.selectLoop(NioThread.java:294) [hazelcast-5.4.0.jar:5.4.0]
        at com.hazelcast.internal.networking.nio.NioThread.executeRun(NioThread.java:249) [hazelcast-5.4.0.jar:5.4.0]
        at com.hazelcast.internal.util.executor.HazelcastManagedThread.run(HazelcastManagedThread.java:111) [hazelcast-5.4.0.jar:5.4.0]
2026-01-13 12:24:26,275 [ INFO] [hz.elegant_goldwasser.cached.thread-4] [c.h.i.s.t.TcpServerConnector]: [192.168.0.100]:5703 [task3] [5.4.0] Connecting to /192.168.0.100:5702, timeout: 10000, bind-any: true
2026-01-13 12:24:26,281 [ INFO] [hz.elegant_goldwasser.IO.thread-in-0] [c.h.i.s.t.TcpServerConnection]: [192.168.0.100]:5703 [task3] [5.4.0] Connection[id=7, /172.18.0.3:53239->/192.168.0.100:5702, qualifier=null, endpoint=[192.168.0.100]:5702, remoteUuid=null, alive=false, connectionType=NONE, planeIndex=-1] closed. Reason: Connection closed by the other side
2026-01-13 12:24:41,559 [ WARN] [hz.elegant_goldwasser.cached.thread-4] [c.h.i.s.t.TcpServerConnectionErrorHandler]: [192.168.0.100]:5703 [task3] [5.4.0] Removing connection to endpoint [192.168.0.100]:5702 Cause => java.io.IOException {Connection refused to address /192.168.0.100:5702}, Error-Count: 5
2026-01-13 12:24:41,560 [ WARN] [hz.elegant_goldwasser.cached.thread-4] [c.h.i.c.i.MembershipManager]: [192.168.0.100]:5703 [task3] [5.4.0] Member [192.168.0.100]:5702 - 8fa987dd-4552-49d0-9f84-61e0568bfc59 is suspected to be dead for reason: No connection
2026-01-13 12:24:41,562 [ INFO] [hz.elegant_goldwasser.priority-generic-operation.thread-0] [c.h.i.p.i.PartitionStateManager]: [192.168.0.100]:5703 [task3] [5.4.0] Storing snapshot of partition assignments while removing UUID 8fa987dd-4552-49d0-9f84-61e0568bfc59
2026-01-13 12:24:41,564 [ INFO] [hz.elegant_goldwasser.priority-generic-operation.thread-0] [c.h.i.c.ClusterService]: [192.168.0.100]:5703 [task3] [5.4.0] 

Members {size:2, ver:4} [
        Member [192.168.0.100]:5701 - e700c3cc-dd92-4909-97b5-87435a17f9c6
        Member [192.168.0.100]:5703 - 63805ddd-7b33-4785-a9eb-fe62a44ed93d this
]

2026-01-13 12:24:41,567 [ INFO] [hz.elegant_goldwasser.cached.thread-4] [c.h.t.TransactionManagerService]: [192.168.0.100]:5703 [task3] [5.4.0] Committing/rolling-back live transactions of [192.168.0.100]:5702, UUID: 8fa987dd-4552-49d0-9f84-61e0568bfc59
2026-01-13 12:24:41,571 [ WARN] [hz.elegant_goldwasser.cached.thread-4] [c.h.c.i.RaftService]: [192.168.0.100]:5703 [task3] [5.4.0] CPMember{uuid=8fa987dd-4552-49d0-9f84-61e0568bfc59, address=[192.168.0.100]:5702} is not present in the cluster. It will be auto-removed from the CP Subsystem after 14400 seconds.
2026-01-13 12:24:42,444 [ WARN] [hz.elegant_goldwasser.partition-operation.thread-2] [c.h.c.i.r.i.RaftNodeImpl$LeaderFailureDetectionTask(default)]: [192.168.0.100]:5703 [task3] [5.4.0] Current leader RaftEndpoint{uuid='8fa987dd-4552-49d0-9f84-61e0568bfc59'} is not reachable. Will start new election round...
2026-01-13 12:24:42,445 [ INFO] [hz.elegant_goldwasser.partition-operation.thread-2] [c.h.c.i.r.i.RaftNode(default)]: [192.168.0.100]:5703 [task3] [5.4.0] 

CP Group Members {groupId: default(9336), size:3, term:2, logIndex:0} [
        CPMember{uuid=63805ddd-7b33-4785-a9eb-fe62a44ed93d, address=[192.168.0.100]:5703} - FOLLOWER this
        CPMember{uuid=8fa987dd-4552-49d0-9f84-61e0568bfc59, address=[192.168.0.100]:5702}
        CPMember{uuid=e700c3cc-dd92-4909-97b5-87435a17f9c6, address=[192.168.0.100]:5701}
]

2026-01-13 12:24:42,445 [ INFO] [hz.elegant_goldwasser.partition-operation.thread-2] [c.h.c.i.r.i.t.PreVoteTask(default)]: [192.168.0.100]:5703 [task3] [5.4.0] Pre-vote started for next term: 3, last log index: 32704, last log term: 2
2026-01-13 12:24:42,445 [ INFO] [hz.elegant_goldwasser.partition-operation.thread-2] [c.h.c.i.r.i.RaftNode(default)]: [192.168.0.100]:5703 [task3] [5.4.0] 

CP Group Members {groupId: default(9336), size:3, term:2, logIndex:0} [
        CPMember{uuid=63805ddd-7b33-4785-a9eb-fe62a44ed93d, address=[192.168.0.100]:5703} - FOLLOWER this
        CPMember{uuid=8fa987dd-4552-49d0-9f84-61e0568bfc59, address=[192.168.0.100]:5702}
        CPMember{uuid=e700c3cc-dd92-4909-97b5-87435a17f9c6, address=[192.168.0.100]:5701}
]

2026-01-13 12:24:43,100 [ INFO] [hz.elegant_goldwasser.partition-operation.thread-2] [c.h.c.i.r.i.h.PreVoteRequestHandlerTask(default)]: [192.168.0.100]:5703 [task3] [5.4.0] Granted pre-vote for PreVoteRequest{candidate=RaftEndpoint{uuid='e700c3cc-dd92-4909-97b5-87435a17f9c6'}, nextTerm=3, lastLogTerm=2, lastLogIndex=32705}
2026-01-13 12:24:43,106 [ INFO] [hz.elegant_goldwasser.partition-operation.thread-2] [c.h.c.i.r.i.h.VoteRequestHandlerTask(default)]: [192.168.0.100]:5703 [task3] [5.4.0] Moving to new term: 3 from current term: 2 after VoteRequest{candidate=RaftEndpoint{uuid='e700c3cc-dd92-4909-97b5-87435a17f9c6'}, term=3, lastLogTerm=2, lastLogIndex=32705, disruptive=false}
2026-01-13 12:24:43,106 [ INFO] [hz.elegant_goldwasser.partition-operation.thread-2] [c.h.c.i.r.i.RaftNode(default)]: [192.168.0.100]:5703 [task3] [5.4.0] 

CP Group Members {groupId: default(9336), size:3, term:3, logIndex:0} [
        CPMember{uuid=63805ddd-7b33-4785-a9eb-fe62a44ed93d, address=[192.168.0.100]:5703} - FOLLOWER this
        CPMember{uuid=8fa987dd-4552-49d0-9f84-61e0568bfc59, address=[192.168.0.100]:5702}
        CPMember{uuid=e700c3cc-dd92-4909-97b5-87435a17f9c6, address=[192.168.0.100]:5701}
]

2026-01-13 12:24:43,106 [ INFO] [hz.elegant_goldwasser.partition-operation.thread-2] [c.h.c.i.r.i.h.VoteRequestHandlerTask(default)]: [192.168.0.100]:5703 [task3] [5.4.0] Granted vote for VoteRequest{candidate=RaftEndpoint{uuid='e700c3cc-dd92-4909-97b5-87435a17f9c6'}, term=3, lastLogTerm=2, lastLogIndex=32705, disruptive=false}
2026-01-13 12:24:43,109 [ INFO] [hz.elegant_goldwasser.partition-operation.thread-2] [c.h.c.i.r.i.h.AppendRequestHandlerTask(default)]: [192.168.0.100]:5703 [task3] [5.4.0] Setting leader: RaftEndpoint{uuid='e700c3cc-dd92-4909-97b5-87435a17f9c6'}
2026-01-13 12:24:43,109 [ INFO] [hz.elegant_goldwasser.partition-operation.thread-2] [c.h.c.i.r.i.RaftNode(default)]: [192.168.0.100]:5703 [task3] [5.4.0] 

CP Group Members {groupId: default(9336), size:3, term:3, logIndex:0} [
        CPMember{uuid=63805ddd-7b33-4785-a9eb-fe62a44ed93d, address=[192.168.0.100]:5703} - FOLLOWER this
        CPMember{uuid=8fa987dd-4552-49d0-9f84-61e0568bfc59, address=[192.168.0.100]:5702}
        CPMember{uuid=e700c3cc-dd92-4909-97b5-87435a17f9c6, address=[192.168.0.100]:5701} - LEADER
]

2026-01-13 12:24:47,908 [ INFO] [hz.elegant_goldwasser.cached.thread-2] [c.h.c.i.RaftGroupMembershipManager]: [192.168.0.100]:5703 [task3] [5.4.0] Skipped CPMember{uuid=8fa987dd-4552-49d0-9f84-61e0568bfc59, address=[192.168.0.100]:5702} for leadership rebalancing due to java.util.concurrent.CompletionException: com.hazelcast.spi.exception.TargetNotMemberException: Not Member! target: [192.168.0.100]:5702, partitionId: -1, operation: com.hazelcast.cp.internal.operation.GetLeadedGroupsOp, service: hz:core:raft
2026-01-13 12:24:47,909 [ INFO] [hz.elegant_goldwasser.cached.thread-2] [c.h.c.i.RaftGroupMembershipManager]: [192.168.0.100]:5703 [task3] [5.4.0] Current leadership claims:
        CPMember{uuid=e700c3cc-dd92-4909-97b5-87435a17f9c6, address=[192.168.0.100]:5701} priority 0 has 1,
        CPMember{uuid=63805ddd-7b33-4785-a9eb-fe62a44ed93d, address=[192.168.0.100]:5703} priority 0 has 1, leaderships.
```


## Part 8. Atomic long with a leader failure and redo operation enabled

[service source code](./src/main/java/com/example/ds/counter/AtomicLongCounterService.java)

[Enable redo operation by uncommenting the config](./src/main/java/com/example/ds/SpringHazelcastConfiguration.java)

Run the test:
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.AtomicLongSimulation
```
![screenshot8](./screenshots/part8.png)

It took 32s and the result counter was 100004. It looks like the client retried 4 operations what caused the counter to be > 100K, because the operation is not idempotent.

The docs:
```text
If true, client will redo the operations that were executing on the server and client lost the connection. 
This can be because of network, or simply because the member died. However it is not clear whether the application is performed or not. 
For idempotent operations this is harmless, but for non idempotent ones retrying can cause to undesirable effects. 
Note that the redo can perform on any member.
```


On the app side:
```text
2026-01-13T14:40:58.491+02:00  INFO 87598 --- [task3] [.IO.thread-in-2] c.h.c.i.c.tcp.TcpClientConnection        : hz.client_1 [task3] [5.4.0] ClientConnection{alive=false, connectionId=3, channel=NioChannel{/192.168.0.100:50956->/192.168.0.100:5702}, remoteAddress=[192.168.0.100]:5702, lastReadTime=2026-01-13 14:40:58.480, lastWriteTime=2026-01-13 14:40:58.480, closedTime=2026-01-13 14:40:58.487} closed. Reason: Connection closed by the other side
2026-01-13T14:40:58.493+02:00  INFO 87598 --- [task3] [.IO.thread-in-2] c.h.c.i.c.ClientConnectionManager        : hz.client_1 [task3] [5.4.0] Removed connection to endpoint: [192.168.0.100]:5702:60ec39fe-5b9a-4429-bc9e-ddd471522c75, connection: ClientConnection{alive=false, connectionId=3, channel=NioChannel{/192.168.0.100:50956->/192.168.0.100:5702}, remoteAddress=[192.168.0.100]:5702, lastReadTime=2026-01-13 14:40:58.480, lastWriteTime=2026-01-13 14:40:58.480, closedTime=2026-01-13 14:40:58.487}
2026-01-13T14:41:13.590+02:00  WARN 87598 --- [task3] [.IO.thread-in-0] c.h.c.i.c.tcp.TcpClientConnection        : hz.client_1 [task3] [5.4.0] ClientConnection{alive=false, connectionId=4, channel=NioChannel{/192.168.0.100:51408->/192.168.0.100:5702}, remoteAddress=null, lastReadTime=1970-01-01 02:59:59.999, lastWriteTime=2026-01-13 14:41:13.539, closedTime=2026-01-13 14:41:13.589} closed. Reason: Exception in ClientConnection{alive=true, connectionId=4, channel=NioChannel{/192.168.0.100:51408->/192.168.0.100:5702}, remoteAddress=null, lastReadTime=1970-01-01 02:59:59.999, lastWriteTime=2026-01-13 14:41:13.539, closedTime=never}, thread=hz.hz.client_1.IO.thread-in-0

java.net.SocketException: Connection reset
        at java.base/sun.nio.ch.SocketChannelImpl.throwConnectionReset(SocketChannelImpl.java:399) ~[na:na]
        at java.base/sun.nio.ch.SocketChannelImpl.implRead(SocketChannelImpl.java:431) ~[na:na]
        at java.base/sun.nio.ch.SocketChannelImpl.read(SocketChannelImpl.java:489) ~[na:na]
        at com.hazelcast.internal.networking.nio.NioInboundPipeline.process(NioInboundPipeline.java:115) ~[hazelcast-5.4.0.jar:5.4.0]
        at com.hazelcast.internal.networking.nio.NioThread.processSelectionKey(NioThread.java:383) ~[hazelcast-5.4.0.jar:5.4.0]
        at com.hazelcast.internal.networking.nio.NioThread.processSelectionKeys(NioThread.java:368) ~[hazelcast-5.4.0.jar:5.4.0]
        at com.hazelcast.internal.networking.nio.NioThread.selectLoop(NioThread.java:294) ~[hazelcast-5.4.0.jar:5.4.0]
        at com.hazelcast.internal.networking.nio.NioThread.executeRun(NioThread.java:249) ~[hazelcast-5.4.0.jar:5.4.0]
        at com.hazelcast.internal.util.executor.HazelcastManagedThread.run(HazelcastManagedThread.java:111) ~[hazelcast-5.4.0.jar:5.4.0]

2026-01-13T14:41:13.593+02:00  WARN 87598 --- [task3] [t_1.internal-10] c.h.c.i.c.ClientConnectionManager        : hz.client_1 [task3] [5.4.0] Could not connect to member 60ec39fe-5b9a-4429-bc9e-ddd471522c75, reason com.hazelcast.spi.exception.TargetDisconnectedException: Exception in ClientConnection{alive=true, connectionId=4, channel=NioChannel{/192.168.0.100:51408->/192.168.0.100:5702}, remoteAddress=null, lastReadTime=1970-01-01 02:59:59.999, lastWriteTime=2026-01-13 14:41:13.539, closedTime=never}, thread=hz.hz.client_1.IO.thread-in-0
2026-01-13T14:41:13.632+02:00  WARN 87598 --- [task3] [nt_1.internal-4] c.h.c.i.c.ClientConnectionManager        : hz.client_1 [task3] [5.4.0] Could not connect to member 60ec39fe-5b9a-4429-bc9e-ddd471522c75, reason com.hazelcast.core.HazelcastException: java.io.IOException: Connection refused to address /192.168.0.100:5702
2026-01-13T14:41:13.764+02:00  INFO 87598 --- [task3] [lient_1.event-5] c.h.c.impl.spi.ClientClusterService      : hz.client_1 [task3] [5.4.0] 

Members [2] {
        Member [192.168.0.100]:5701 - b89f142b-1218-4340-bb85-1126c5bc0e6d
        Member [192.168.0.100]:5703 - fa134e3a-5391-40b8-8992-641aa0aa011c
}
```

On the cluster side:
```text
2026-01-13 12:37:21,963 [ INFO] [hz.hopeful_fermi.partition-operation.thread-5] [c.h.c.i.r.i.RaftNode(default)]: [192.168.0.100]:5703 [task3] [5.4.0] 

CP Group Members {groupId: default(7191), size:3, term:2, logIndex:0} [
        CPMember{uuid=60ec39fe-5b9a-4429-bc9e-ddd471522c75, address=[192.168.0.100]:5702} - LEADER
        CPMember{uuid=b89f142b-1218-4340-bb85-1126c5bc0e6d, address=[192.168.0.100]:5701}
        CPMember{uuid=fa134e3a-5391-40b8-8992-641aa0aa011c, address=[192.168.0.100]:5703} - FOLLOWER this
]

2026-01-13 12:40:58,485 [ INFO] [hz.hopeful_fermi.IO.thread-in-0] [c.h.i.s.t.TcpServerConnection]: [192.168.0.100]:5703 [task3] [5.4.0] Connection[id=4, /172.18.0.3:5701->/172.18.0.4:59213, qualifier=null, endpoint=[192.168.0.100]:5702, remoteUuid=60ec39fe-5b9a-4429-bc9e-ddd471522c75, alive=false, connectionType=MEMBER, planeIndex=0] closed. Reason: Connection closed by the other side
2026-01-13 12:40:58,486 [ WARN] [hz.hopeful_fermi.IO.thread-in-0] [c.h.i.s.t.TcpServerConnection]: [192.168.0.100]:5703 [task3] [5.4.0] Connection[id=1, /172.18.0.3:55483->hazelcast-member-2/172.18.0.4:5701, qualifier=null, endpoint=[192.168.0.100]:5702, remoteUuid=60ec39fe-5b9a-4429-bc9e-ddd471522c75, alive=false, connectionType=MEMBER, planeIndex=0] closed. Reason: Exception in Connection[id=1, /172.18.0.3:55483->hazelcast-member-2/172.18.0.4:5701, qualifier=null, endpoint=[192.168.0.100]:5702, remoteUuid=60ec39fe-5b9a-4429-bc9e-ddd471522c75, alive=true, connectionType=MEMBER, planeIndex=0], thread=hz.hopeful_fermi.IO.thread-in-0
java.net.SocketException: Connection reset
        at java.base/sun.nio.ch.SocketChannelImpl.throwConnectionReset(SocketChannelImpl.java:401) ~[?:?]
        at java.base/sun.nio.ch.SocketChannelImpl.read(SocketChannelImpl.java:434) ~[?:?]
        at com.hazelcast.internal.networking.nio.NioInboundPipeline.process(NioInboundPipeline.java:115) ~[hazelcast-5.4.0.jar:5.4.0]
        at com.hazelcast.internal.networking.nio.NioThread.processSelectionKey(NioThread.java:383) [hazelcast-5.4.0.jar:5.4.0]
        at com.hazelcast.internal.networking.nio.NioThread.processSelectionKeys(NioThread.java:368) [hazelcast-5.4.0.jar:5.4.0]
        at com.hazelcast.internal.networking.nio.NioThread.selectLoop(NioThread.java:294) [hazelcast-5.4.0.jar:5.4.0]
        at com.hazelcast.internal.networking.nio.NioThread.executeRun(NioThread.java:249) [hazelcast-5.4.0.jar:5.4.0]
        at com.hazelcast.internal.util.executor.HazelcastManagedThread.run(HazelcastManagedThread.java:111) [hazelcast-5.4.0.jar:5.4.0]
2026-01-13 12:40:58,493 [ INFO] [hz.hopeful_fermi.cached.thread-1] [c.h.i.s.t.TcpServerConnector]: [192.168.0.100]:5703 [task3] [5.4.0] Connecting to /192.168.0.100:5702, timeout: 10000, bind-any: true
2026-01-13 12:40:58,495 [ INFO] [hz.hopeful_fermi.IO.thread-in-0] [c.h.i.s.t.TcpServerConnection]: [192.168.0.100]:5703 [task3] [5.4.0] Connection[id=7, /172.18.0.3:36609->/192.168.0.100:5702, qualifier=null, endpoint=[192.168.0.100]:5702, remoteUuid=null, alive=false, connectionType=NONE, planeIndex=-1] closed. Reason: Connection closed by the other side

2026-01-13 12:41:13,758 [ WARN] [hz.hopeful_fermi.cached.thread-2] [c.h.i.s.t.TcpServerConnectionErrorHandler]: [192.168.0.100]:5703 [task3] [5.4.0] Removing connection to endpoint [192.168.0.100]:5702 Cause => java.io.IOException {Connection refused to address /192.168.0.100:5702}, Error-Count: 5
2026-01-13 12:41:13,759 [ WARN] [hz.hopeful_fermi.cached.thread-2] [c.h.i.c.i.MembershipManager]: [192.168.0.100]:5703 [task3] [5.4.0] Member [192.168.0.100]:5702 - 60ec39fe-5b9a-4429-bc9e-ddd471522c75 is suspected to be dead for reason: No connection
2026-01-13 12:41:13,761 [ INFO] [hz.hopeful_fermi.priority-generic-operation.thread-0] [c.h.i.p.i.PartitionStateManager]: [192.168.0.100]:5703 [task3] [5.4.0] Storing snapshot of partition assignments while removing UUID 60ec39fe-5b9a-4429-bc9e-ddd471522c75
2026-01-13 12:41:13,763 [ INFO] [hz.hopeful_fermi.priority-generic-operation.thread-0] [c.h.i.c.ClusterService]: [192.168.0.100]:5703 [task3] [5.4.0] 

Members {size:2, ver:4} [
        Member [192.168.0.100]:5701 - b89f142b-1218-4340-bb85-1126c5bc0e6d
        Member [192.168.0.100]:5703 - fa134e3a-5391-40b8-8992-641aa0aa011c this
]

2026-01-13 12:41:13,766 [ INFO] [hz.hopeful_fermi.cached.thread-2] [c.h.t.TransactionManagerService]: [192.168.0.100]:5703 [task3] [5.4.0] Committing/rolling-back live transactions of [192.168.0.100]:5702, UUID: 60ec39fe-5b9a-4429-bc9e-ddd471522c75
2026-01-13 12:41:13,769 [ WARN] [hz.hopeful_fermi.cached.thread-2] [c.h.c.i.RaftService]: [192.168.0.100]:5703 [task3] [5.4.0] CPMember{uuid=60ec39fe-5b9a-4429-bc9e-ddd471522c75, address=[192.168.0.100]:5702} is not present in the cluster. It will be auto-removed from the CP Subsystem after 14400 seconds.
2026-01-13 12:41:14,686 [ WARN] [hz.hopeful_fermi.partition-operation.thread-5] [c.h.c.i.r.i.RaftNodeImpl$LeaderFailureDetectionTask(default)]: [192.168.0.100]:5703 [task3] [5.4.0] Current leader RaftEndpoint{uuid='60ec39fe-5b9a-4429-bc9e-ddd471522c75'} is not reachable. Will start new election round...
2026-01-13 12:41:14,686 [ INFO] [hz.hopeful_fermi.partition-operation.thread-5] [c.h.c.i.r.i.RaftNode(default)]: [192.168.0.100]:5703 [task3] [5.4.0] 

CP Group Members {groupId: default(7191), size:3, term:2, logIndex:0} [
        CPMember{uuid=60ec39fe-5b9a-4429-bc9e-ddd471522c75, address=[192.168.0.100]:5702}
        CPMember{uuid=b89f142b-1218-4340-bb85-1126c5bc0e6d, address=[192.168.0.100]:5701}
        CPMember{uuid=fa134e3a-5391-40b8-8992-641aa0aa011c, address=[192.168.0.100]:5703} - FOLLOWER this
]

2026-01-13 12:41:14,693 [ INFO] [hz.hopeful_fermi.partition-operation.thread-5] [c.h.c.i.r.i.t.PreVoteTask(default)]: [192.168.0.100]:5703 [task3] [5.4.0] Pre-vote started for next term: 3, last log index: 33489, last log term: 2
2026-01-13 12:41:14,693 [ INFO] [hz.hopeful_fermi.partition-operation.thread-5] [c.h.c.i.r.i.RaftNode(default)]: [192.168.0.100]:5703 [task3] [5.4.0] 

CP Group Members {groupId: default(7191), size:3, term:2, logIndex:0} [
        CPMember{uuid=60ec39fe-5b9a-4429-bc9e-ddd471522c75, address=[192.168.0.100]:5702}
        CPMember{uuid=b89f142b-1218-4340-bb85-1126c5bc0e6d, address=[192.168.0.100]:5701}
        CPMember{uuid=fa134e3a-5391-40b8-8992-641aa0aa011c, address=[192.168.0.100]:5703} - FOLLOWER this
]

2026-01-13 12:41:14,703 [ INFO] [hz.hopeful_fermi.partition-operation.thread-5] [c.h.c.i.r.i.h.PreVoteResponseHandlerTask(default)]: [192.168.0.100]:5703 [task3] [5.4.0] Pre-vote granted from RaftEndpoint{uuid='b89f142b-1218-4340-bb85-1126c5bc0e6d'} for term: 3, number of votes: 2, majority: 2
2026-01-13 12:41:14,703 [ INFO] [hz.hopeful_fermi.partition-operation.thread-5] [c.h.c.i.r.i.h.PreVoteResponseHandlerTask(default)]: [192.168.0.100]:5703 [task3] [5.4.0] We have the majority during pre-vote phase. Let's start real election!
2026-01-13 12:41:14,704 [ INFO] [hz.hopeful_fermi.partition-operation.thread-5] [c.h.c.i.r.i.t.LeaderElectionTask(default)]: [192.168.0.100]:5703 [task3] [5.4.0] Leader election started for term: 3, last log index: 33489, last log term: 2
2026-01-13 12:41:14,704 [ INFO] [hz.hopeful_fermi.partition-operation.thread-5] [c.h.c.i.r.i.RaftNode(default)]: [192.168.0.100]:5703 [task3] [5.4.0] 

CP Group Members {groupId: default(7191), size:3, term:3, logIndex:0} [
        CPMember{uuid=60ec39fe-5b9a-4429-bc9e-ddd471522c75, address=[192.168.0.100]:5702}
        CPMember{uuid=b89f142b-1218-4340-bb85-1126c5bc0e6d, address=[192.168.0.100]:5701}
        CPMember{uuid=fa134e3a-5391-40b8-8992-641aa0aa011c, address=[192.168.0.100]:5703} - CANDIDATE this
]

2026-01-13 12:41:14,707 [ INFO] [hz.hopeful_fermi.partition-operation.thread-5] [c.h.c.i.r.i.h.VoteResponseHandlerTask(default)]: [192.168.0.100]:5703 [task3] [5.4.0] Vote granted from RaftEndpoint{uuid='b89f142b-1218-4340-bb85-1126c5bc0e6d'} for term: 3, number of votes: 2, majority: 2
2026-01-13 12:41:14,707 [ INFO] [hz.hopeful_fermi.partition-operation.thread-5] [c.h.c.i.r.i.h.VoteResponseHandlerTask(default)]: [192.168.0.100]:5703 [task3] [5.4.0] We are the LEADER!
2026-01-13 12:41:14,708 [ INFO] [hz.hopeful_fermi.partition-operation.thread-5] [c.h.c.i.r.i.RaftNode(default)]: [192.168.0.100]:5703 [task3] [5.4.0] 

CP Group Members {groupId: default(7191), size:3, term:3, logIndex:0} [
        CPMember{uuid=60ec39fe-5b9a-4429-bc9e-ddd471522c75, address=[192.168.0.100]:5702}
        CPMember{uuid=b89f142b-1218-4340-bb85-1126c5bc0e6d, address=[192.168.0.100]:5701}
        CPMember{uuid=fa134e3a-5391-40b8-8992-641aa0aa011c, address=[192.168.0.100]:5703} - LEADER this
]
```

## Part 9. Web counter with atomic long
[Check part 6](#part-6-atomic-long)

## Comparison results

| Type                                        |  Time  | Valid counter |
|:--------------------------------------------|:------:|:-------------:|
| Distributed map                             | 0m 13s |       ❌       |
| Pessimistic lock                            | 1m 45s |       ✅       |
| Optimistic lock                             | 0m 45s |       ✅       |
| Pessimistic lock & node failure             | 2m 04s |       ✅       |
| Optimistic lock & node failure              | 1m 00s |       ❌       |
| Atomic long                                 | 0m 16s |       ✅       |
| Atomic long & leader failure                | 0m 33s |       ✅       |
| Atomic long & leader failure & redo enabled | 0m 32s |       ❌       |
