# Task 8

## Project Setup

### Prerequisites
Make sure you have the following installed:

- **Java 25**  
  _(or use [SDKMAN!](https://sdkman.io); a `.sdkmanrc` file is included)_
- **Maven 3.9**  
  _(Maven Wrapper `mvnw` is included)_
- **Docker** running in the background

## Part 1

### Сконфігурувати кластер з 3-х нод та Перевірити правильність конфігурації за допомогою nodetool status

Run cassandra:
```shell
docker compose -f compose.yml up -d
docker exec -it cassandra-1 nodetool status
docker ps
docker exec -it cassandra-1 cqlsh
```

### Викоритовуючи  cqlsh, створити три Keyspace з replication factor 1, 2, 3 з SimpleStrategy

```cassandraql
CREATE KEYSPACE IF NOT EXISTS website_rf_1
WITH REPLICATION = {
  'class' : 'SimpleStrategy',
  'replication_factor' : 1
};

CREATE KEYSPACE IF NOT EXISTS website_rf_2
WITH REPLICATION = {
  'class' : 'SimpleStrategy',
  'replication_factor' : 2
};

CREATE KEYSPACE IF NOT EXISTS website_rf_3
WITH REPLICATION = {
  'class' : 'SimpleStrategy',
  'replication_factor' : 3
};
```
### В кожному з кейспейсів створити прості таблиці

*I will change my mind about using the range key later*

```cassandraql
use website_rf_1;
create table website_rf_1.items (
  item_id int,
  name text,
  primary key ((item_id), name)
);

use website_rf_2;
create table website_rf_2.items (
  item_id int,
  name text,
  primary key ((item_id), name)
);

use website_rf_3;
create table website_rf_3.items (
  item_id int,
  name text,
  primary key ((item_id), name)
);

```

## Спробуйте писати і читати в ці таблиці підключаюсь до різних нод через cqlsh

### Keyspace with replication factor 1
```shell
docker exec -it cassandra-1 cqlsh
```

```cassandraql
use website_rf_1;
insert into website_rf_1.items(item_id, name) values (1, 'Apple iPhone 17');
insert into website_rf_1.items(item_id, name) values (2, 'Samsung S25');
insert into website_rf_1.items(item_id, name) values (3, 'LG G5');
```

```shell
exit
docker exec -it cassandra-2 cqlsh
```

<details>
<summary>Result</summary>

![](./screenshots/screenshot1.png)

</details>

```cassandraql
use website_rf_1;
select * from website_rf_1.items;
```

<details>
<summary>Result</summary>

![](./screenshots/screenshot2.png)
</details>

### Keyspace with replication factor 2
```shell
docker exec -it cassandra-2 cqlsh
```

```cassandraql
use website_rf_2;
insert into website_rf_2.items(item_id, name) values (1, 'Apple watch ultra');
insert into website_rf_2.items(item_id, name) values (2, 'Samsung Watch Ultra');
insert into website_rf_2.items(item_id, name) values (3, 'Pixel Watch 4');
```

```shell
exit
docker exec -it cassandra-3 cqlsh
```

<details>
<summary>Result</summary>

![](./screenshots/screenshot3.png)
</details>

```cassandraql
use website_rf_2;
select * from website_rf_2.items;
```

<details>
<summary>Result</summary>

![](./screenshots/screenshot4.png)
</details>

### Keyspace with replication factor 3

```shell
docker exec -it cassandra-3 cqlsh
```

```cassandraql
use website_rf_3;
insert into website_rf_3.items(item_id, name) values (1, 'Sony bravia 8');
insert into website_rf_3.items(item_id, name) values (2, 'Sharp QLED');
insert into website_rf_3.items(item_id, name) values (3, 'TCL MiniLED');
```

```shell
exit
docker exec -it cassandra-1 cqlsh
```

<details>
<summary>Result</summary>

![](./screenshots/screenshot5.png)
</details>

```cassandraql
use website_rf_3;
select * from website_rf_3.items;
```

<details>
<summary>Result</summary>

![](./screenshots/screenshot6.png)
</details>

## Вставте дані в створені таблиці і подивіться на їх розподіл по вузлах кластера окремо для кожного з кейспесов (команда nodetool status) - має бути видно відсоток даних який зберігається на ноді

```shell
docker exec -it cassandra-1 nodetool status website_rf_1
```

<details>
<summary>Result</summary>

![](./screenshots/screenshot7.png)
</details>

```shell
docker exec -it cassandra-1 nodetool status website_rf_2
```

<details>
<summary>Result</summary>

![](./screenshots/screenshot8.png)
</details>

```shell
docker exec -it cassandra-1 nodetool status website_rf_3
```

<details>
<summary>Result</summary>

![](./screenshots/screenshot9.png)
</details>


## Для якогось запису з кожного з кейспейсу виведіть ноди на яких зберігаються дані - має бути видно ip-адреси вузлів на яких зберігається даний рядок

```shell
docker exec -it cassandra-1 nodetool getendpoints website_rf_1 items 1
docker exec -it cassandra-1 nodetool getendpoints website_rf_2 items 1
docker exec -it cassandra-1 nodetool getendpoints website_rf_3 items 1
```


<details>
<summary>Result</summary>

![](./screenshots/screenshot10.png)
</details>

## Відключити одну з нод. Для кожного з кейспейсів перевірити з якими рівнями consistency можемо читати та писати
для Keyspace з replication factor 1 - CONSISTENCY ONE
для Keyspace з replication factor 2 - CONSISTENCY ONE/TWO
для Keyspace з replication factor 3 - CONSISTENCY ONE/TWO/THREE

```shell
docker network disconnect distributeddatabases_default cassandra-1
```

### replication factor 1

Consistency ONE

<details>
<summary>Result</summary>

![](./screenshots/screenshot11.png)
</details>

Consistency TWO\THREE

<details>
<summary>Result</summary>

![](./screenshots/screenshot12.png)
</details>

Consistency two and three can't be achieved due to replication factor 1.

### replication factor 2

*Consistency ONE*

<details>
<summary>Result</summary>

![](./screenshots/screenshot13.png)
</details>

*Consistency TWO*

<details>
<summary>Result</summary>

![](./screenshots/screenshot14.png)
</details>

Works only for replicated rows.

*Consistency THREE*

<details>
<summary>Result</summary>

![](./screenshots/screenshot15.png)
</details>

Consistency three can't be achieved due to replication factor 2.

### replication factor 3

*Consistency ONE*

<details>
<summary>Result</summary>

![](./screenshots/screenshot16.png)
</details>

*Consistency TWO*

<details>
<summary>Result</summary>

![](./screenshots/screenshot17.png)
</details>

Works only for replicated rows.

*Consistency THREE*

<details>
<summary>Result</summary>

![](./screenshots/screenshot18.png)
</details>

Consistency three can't be achieved as there are 2 nodes only.

## Зробить так щоб три ноди працювали, але не бачили одна одну по мережі (заблокуйте чи відключити зв'язок між ними)
```shell
docker network create n_cassandra1
docker network disconnect distributeddatabases_default cassandra-1 
docker network connect n_cassandra1 cassandra-1 

docker network create n_cassandra2 
docker network disconnect distributeddatabases_default cassandra-2 
docker network connect n_cassandra2 cassandra-2 

docker network create n_cassandra3
docker network disconnect distributeddatabases_default cassandra-3
docker network connect n_cassandra3 cassandra-3
```

Check the cluster status
```shell
docker exec -it cassandra-1 nodetool status
docker exec -it cassandra-2 nodetool status
docker exec -it cassandra-3 nodetool status
```
<details>
<summary>Result</summary>

![](./screenshots/screenshot19.png)
</details>

## Для кейспейсу з replication factor 3 задайте рівень consistency рівним 1. Виконайте по черзі запис значення з однаковим primary key, але різними іншими значенням окремо на кожну з нод (тобто створіть конфлікт)

```shell
docker exec -it cassandra-1 cqlsh
```

```cassandraql
USE website_rf_3 ;
CONSISTENCY ONE ;
insert into website_rf_3.items(item_id, name) values (4, 'Haier QLED 1');
```

```shell
docker exec -it cassandra-2 cqlsh
```

```cassandraql
USE website_rf_3 ;
CONSISTENCY ONE ;
insert into website_rf_3.items(item_id, name) values (4, 'Haier QLED 2');
```

```shell
docker exec -it cassandra-3 cqlsh
```

```cassandraql
USE website_rf_3 ;
CONSISTENCY ONE ;
insert into website_rf_3.items(item_id, name) values (4, 'Haier QLED 3');
```

## Відновіть зв'язок між нодами, і перевірте що вони знову об'єдналися у кластер. Визначте яким чином була вирішений конфлікт даних та яке значення було прийнято кластером та за яким принципом

```shell
docker network disconnect n_cassandra1 cassandra-1
docker network connect distributeddatabases_default cassandra-1

docker network disconnect n_cassandra2 cassandra-2
docker network connect distributeddatabases_default cassandra-2

docker network disconnect n_cassandra3 cassandra-3
docker network connect distributeddatabases_default cassandra-3

docker exec -it cassandra-1 nodetool status
```

<details>
<summary>Result</summary>

![](screenshots/screenshot20.png)
</details>

In my case all 3 inserts are present as the field 'name' is a range key.

<details>
<summary>Result</summary>

![](screenshots/screenshot21.png)
</details>

Repeat all the previous steps, but this time with an extra column 'price'
```cassandraql
create table website_rf_3.items_2 (
  item_id int,
  name text,
  price int,
  primary key ((item_id), name)
);
insert into website_rf_3.items_2(item_id, name, price) values (4, 'Haier QLED 1', 10);
insert into website_rf_3.items_2(item_id, name, price) values (4, 'Haier QLED 1', 20);
insert into website_rf_3.items_2(item_id, name, price) values (4, 'Haier QLED 1', 30);
```

<details>
<summary>Result</summary>

![](screenshots/screenshot22.png)
</details>

The last insert win.

## Перевірте поведінку lightweight transactions для попередніх пунктів у розділеному та не розділеному на три частини кластері

### non-partitioned cluster

Run insert operation on each node separately:
Node1
```shell
docker exec -it cassandra-1 cqlsh
```
```cassandraql
insert into website_rf_3.items_2(item_id, name, price) values (5, 'Haier QLED', 10) if not exists;
```

Node2
```shell
docker exec -it cassandra-2 cqlsh
```
```cassandraql
insert into website_rf_3.items_2(item_id, name, price) values (5, 'Haier QLED', 20) if not exists;
```

Node3
```shell
docker exec -it cassandra-3 cqlsh
```
```cassandraql
insert into website_rf_3.items_2(item_id, name, price) values (5, 'Haier QLED', 30) if not exists;
```

<details>
<summary>Result</summary>

![](./screenshots/screenshot23.png)
</details>

Only the very first insert is applied.

### partitioned cluster

```shell
docker exec -it cassandra-1 cqlsh
```
```cassandraql
insert into website_rf_3.items_2(item_id, name, price) values (6, 'Haier QLED', 10) if not exists;
```

<details>
<summary>Result</summary>

![](./screenshots/screenshot24.png)
</details>

The insert failed as the required number of replicas are not available.




## Part 2

Аналогічно попереднім завданням, необхідно, для кластеру налаштованому у попередній частині, створити таблицю з каунтером лайків. Далі з 10 окремих клієнтів одночасно запустити інкерементацію каунтеру лайків по 10_000 на кожного клієнта з різними опціями взаємодії з Cassandra.
Таблиця має бути створена у Keyspace з replication factor 3.
Для створення каунтеру використовуйте спеціальний тип колонки - counter (цей тип буде підтримувати операції increment/decrement in-place)

### Schema
Created during the app startup [CounterService](./src/main/java/com/example/ds/CounterService.java)

### Result

[Prerequisites](#Prerequisites)


Running the app inside the docker to resolve an issue with the connection to the database.
```shell
# Build the application
./mvnw clean compile jib:dockerBuild

# Run the mongo cluster
docker compose -f compose.yml up

# Run the application
docker compose -f compose-app.yml up
```

### Consistency level ONE
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.WebCounterOneSimulation
```

<details>
<summary>Result</summary>

![](screenshots/screenshot25.png)
</details>

Increment
```shell
curl -X POST --location "http://localhost:8080/counter/inc?cl=ONE" -H "Content-Type: application/json"
```
Get current count
```shell
curl -X GET --location "http://localhost:8080/counter" -H "Content-Type: application/json"
```
Reset
```shell
curl -X POST --location "http://localhost:8080/counter/reset" -H "Content-Type: application/json"
```

### Consistency level QUORUM

```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.WebCounterQuorumSimulation
```

<details>
<summary>Result</summary>

![](screenshots/screenshot26.png)
</details>

Increment
```shell
curl -X POST --location "http://localhost:8080/counter/inc?cl=QUORUM" -H "Content-Type: application/json"
```
Get current count
```shell
curl -X GET --location "http://localhost:8080/counter" -H "Content-Type: application/json"
```
Reset
```shell
curl -X POST --location "http://localhost:8080/counter/reset" -H "Content-Type: application/json"
```


**Result**
The execution time is almost the same. I guess it's because the cassandra cluster is on the same machine and the network communication is fast.