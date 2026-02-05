# Task 5

## Project Setup

### Prerequisites
Make sure you have the following installed:

- **Java 25**  
  _(or use [SDKMAN!](https://sdkman.io); a `.sdkmanrc` file is included)_
- **Maven 3.9**  
  _(Maven Wrapper `mvnw` is included)_
- **Docker** running in the background
- **Run** the app
```shell
./mvnw spring-boot:run
```

## Part 1

Run cassandra:
```shell
docker compose -f compose.yml up -d
docker exec -it cassandra-1 nodetool status
docker ps
docker exec -it cassandra-1 cqlsh
test> use website
```

#### Keyspace
```cassandraql
CREATE KEYSPACE IF NOT EXISTS website
WITH REPLICATION = {
  'class' : 'SimpleStrategy',
  'replication_factor' : 1
};
```
## Part 1.1
#### Items table
```cassandraql
create table website.items (
  category text,
  item_id int,
  name text,
  model text,
  producer text,
  price int,
  attrs map<text, text>, 
  primary key ((category), price, item_id)
) with clustering order by (price asc, item_id asc);

create index items_name on website.items (name) using 'sai';
create index items_producer on website.items (producer) using 'sai';
create index items_attrs_keys on website.items (keys(attrs)) using 'sai';
create index items_attrs_entries on website.items (entries(attrs)) using 'sai';
```

### Initial data
```cassandraql
insert into website.items(category, price, item_id, name, model, producer, attrs) values ('watch', 100, 1, 'Apple watch ultra', 'ultra', 'apple', {'os': 'watch OS 12', 'display-type': 'oled'});
insert into website.items(category, price, item_id, name, model, producer, attrs) values ('watch', 90, 2, 'Samsung Galaxy', 'galaxy', 'samsung', {'os': 'Wear OS', 'display-type': 'amoled'});
insert into website.items(category, price, item_id, name, model, producer, attrs) values ('tv', 850, 3, 'LG G5', 'g5', 'lg', {'os': 'WebOS', 'display-frequency': '120'});
insert into website.items(category, price, item_id, name, model, producer, attrs) values ('tv', 650, 4, 'Sony bravia', 'bravia', 'sony', {'os': 'AndroidTV', 'display-frequency': '120'});
insert into website.items(category, price, item_id, name, model, producer, attrs) values ('tv', 750, 5, 'SSamsung NEO', 'neo', 'samsung', {'os': 'Tizen', 'display-frequency': '100'});
```

### Напишіть запит, який показує структуру створеної таблиці (команда DESCRIBE)
![screnshot1](./screenshots/screenshot1.png)

### Напишіть запит, який виводить усі товари в певній категорії відсортовані за ціною
```cassandraql
select * from website.items where category = 'tv' order by price asc;
```
![screnshot2](./screenshots/screenshot2.png)

### Напишіть запити, які вибирають товари за різними критеріями в межах певної категорії:

#### назва
```cassandraql
select * from website.items where category = 'tv' and name = 'LG G5';
```
![screnshot3](./screenshots/screenshot3.png)

#### ціна (в проміжку)
```cassandraql
select * from website.items where category = 'tv' and price > 600 and price < 800;
```
![screnshot4](./screenshots/screenshot4.png)

#### ціна та виробник 
```cassandraql
select * from website.items where category = 'watch' and price = 90 and producer = 'samsung';
```
![screnshot5](./screenshots/screenshot5.png)

### Напишіть запити, які вибирають товари за:
#### наявність певних характеристик
```cassandraql
select * from website.items where category = 'tv' and attrs contains key 'os';
```
![screnshot6](./screenshots/screenshot6.png)

#### певна характеристика та її значення
```cassandraql
select * from website.items where category = 'tv' and attrs['os'] = 'AndroidTV';
```
![screnshot7](./screenshots/screenshot7.png)

### Оновити опис товару:
#### змінить існуючі значення певної характеристики
```cassandraql
update website.items set attrs['os'] = 'watchOS 12' where category = 'watch' and price=100 and item_id=1;
```
![screnshot8](./screenshots/screenshot8.png)
#### додайте нові властивості (характеристики) товару
```cassandraql
update website.items set attrs = attrs + {'storage': '128GB'} where category = 'watch' and price=90 and item_id=2;
```
![screnshot9](./screenshots/screenshot9.png)

#### видалить характеристику товару
```cassandraql
delete attrs['os']
from website.items
where category = 'tv' and price = 750 and item_id = 5;
```
![screnshot10](./screenshots/screenshot10.png)

## Part 1.2

I didn't manage to fit all the required queries into a single table with requirements:
 - У запитах заборонено використовувати ALLOW FILTERING
 - Для кожного замовника повинна бути можливість швидко шукати його замовлення і виконувати по них запити
 - Для перших двох частин завдання для роботи та взаємодії з Cassandra достатньо використовувати командний рядок та мову запитів CQL

 So I will create 3 tables:
 - orders_by_time - customer orders sorted by an order time
 - orders_by_total_and_time - customer orders sorted by total price and order time
 - orders_total - customer orders total
```cassandraql
create table website.orders_by_time (
    customer_id int,
    ordered_at timestamp,
    order_id int,
    item_ids set<int>,
    total_price int,
    primary key ( (customer_id), ordered_at, order_id )
) with clustering order by (ordered_at desc, order_id desc);

create index orders_item_ids on website.orders_by_time(item_ids);

create table website.orders_by_total_and_time
(
    customer_id int,
    total_price int,
    ordered_at  timestamp,
    order_id    int,
    item_ids    set<int>,
    primary key ( (customer_id), total_price, ordered_at, order_id)
) with clustering order by (total_price desc, ordered_at desc, order_id desc);
                                              
create table website.orders_total (
    customer_id int,
    total_spent int,
    total_count int,
    primary key ( (customer_id) )
);

```

### Напишіть запит, який показує структуру створеної таблиці (команда DESCRIBE)
```cassandraql
describe website.orders_by_time;
```
![screnshot11](./screenshots/screenshot11.png)

```cassandraql
describe website.orders_by_total_and_time;
```
![screnshot12](./screenshots/screenshot12.png)

```cassandraql
describe website.orders_total;
```
![screnshot13](./screenshots/screenshot13.png)

### Preparing data
```cassandraql
-- customer 1
insert into website.orders_by_time(customer_id, ordered_at, order_id, total_price, item_ids) values (1, '2025-01-01T01:00:00Z', 1, 512, {1, 3, 5});
insert into website.orders_by_time(customer_id, ordered_at, order_id, total_price, item_ids) values (1, '2025-01-10T01:00:00Z', 2, 256, {2, 6});

insert into website.orders_by_total_and_time(customer_id, total_price, ordered_at, order_id, item_ids) values (1, 512, '2025-01-10T01:00:00Z', 1, {2, 6});
insert into website.orders_by_total_and_time(customer_id, total_price, ordered_at, order_id, item_ids) values (1, 256, '2025-01-10T01:00:00Z', 2, {2, 6});

insert into website.orders_total(customer_id, total_spent, total_count) values (1, 768, 2);

-- customer 2
insert into website.orders_by_time(customer_id, ordered_at, order_id, total_price, item_ids) values (2, '2026-01-01T01:00:00Z', 3, 1024, {3, 7});

insert into website.orders_by_total_and_time(customer_id, total_price, ordered_at, order_id, item_ids) values (2, 1024, '2026-01-10T01:00:00Z', 3, {3, 7});

insert into website.orders_total(customer_id, total_spent, total_count) values (2, 1024, 1);
```
```cassandraql
select * from website.orders_by_time;
select * from website.orders_by_total_and_time;
select * from website.orders_total;
```
![screnshot14](./screenshots/screenshot14.png)

### Для замовника виведіть всі його замовлення відсортовані за часом коли вони були зроблені
```cassandraql
select * from website.orders_by_time where customer_id = 1 order by ordered_at, order_id;
```
![screnshot15](./screenshots/screenshot15.png)

### Для замовника знайдіть замовлення з певним товаром
```cassandraql
select * from website.orders_by_time where customer_id = 1 and item_ids contains 2;
```
![screnshot16](./screenshots/screenshot16.png)

### Для замовника знайдіть замовлення за певний період часу і їх кількість
```cassandraql
select * from website.orders_by_time
where customer_id = 1
  and ordered_at >= '2025-01-01T00:00:00Z'
  and ordered_at <= '2025-01-10T00:00:00Z';

select count(*) from website.orders_by_time
where customer_id = 1
  and ordered_at >= '2025-01-01T00:00:00Z'
  and ordered_at <= '2025-01-10T00:00:00Z';
```
![screnshot17](./screenshots/screenshot17.png)

### Для кожного замовників визначте суму на яку були зроблені усі його замовлення
```cassandraql
-- Warnings : Aggregation query used without partition key
select customer_id, sum(total_price) from website.orders_by_time where customer_id group by customer_id;

-- Warnings : Aggregation query used on multiple partition keys (IN restriction)
select customer_id, sum(total_price) from website.orders_by_time where customer_id in (1, 2) group by customer_id;

-- No warnings
select customer_id, sum(total_price) from website.orders_by_time where customer_id = 1 group by customer_id;
select customer_id, sum(total_price) from website.orders_by_time where customer_id = 2 group by customer_id;
```
![screnshot18](./screenshots/screenshot18.png)

Ideally, it should be preaggregated and stored in a separate table.
```cassandraql
select * from website.orders_total;
```
![screnshot19](./screenshots/screenshot19.png)

### Для кожного замовників визначте замовлення з максимальною вартістю
```cassandraql
select * from website.orders_by_total_and_time per partition limit 1;
```
![screnshot20](./screenshots/screenshot20.png)

### Модифікуйте певне замовлення додавши / видаливши один або кілька товарів при цьому також змінюючи вартість замовлення
```cassandraql
update website.orders_by_time
set item_ids = item_ids + {10}, total_price = 1152
where customer_id = 2 and ordered_at = '2026-01-01T01:00:00Z' and order_id = 3;

-- as price is a part of primary key we need to delete and insert data
delete
from website.orders_by_total_and_time
where customer_id = 2 and total_price = 1024 and ordered_at = '2026-01-10T01:00:00Z' and order_id = 3;

insert into website.orders_by_total_and_time(customer_id, total_price, ordered_at, order_id, item_ids) values (2, 1152, '2026-01-10T01:00:00Z', 3, {3, 7, 10});

-- Keeping things consistent
update website.orders_total set total_spent = 1152 where customer_id = 2;

```
![screnshot21](./screenshots/screenshot21.png)

### Для кожного замовлення виведіть час коли його ціна були занесена в базу (SELECT WRITETIME)
```cassandraql
select customer_id, ordered_at, order_id, total_price, item_ids, writetime(total_price) from website.orders_by_time;
```
![screnshot22](./screenshots/screenshot22.png)

### Створіть замовлення з певним часом життя (TTL), після якого воно видалиться 
```cassandraql
insert into website.orders_by_time(customer_id, ordered_at, order_id, total_price, item_ids)
values (3, '2026-01-10T01:00:00Z', 4, 2048, {15, 20})
using ttl 300;
```
![screnshot23](./screenshots/screenshot23.png)

After 5 minutes
![screnshot24](./screenshots/screenshot24.png)


## Part 2

Тестування продуктивності counter у Cassandra.

Використати Cassandra (з однією нодою) у якості сховища для Завдання 1 з Web-counter, і провести тест продуктивності для 10 клієнтів які одночасно роблять по 10К викликів кожен.

### Schema
Created during the app startup [CounterService](./src/main/java/com/example/ds/CounterService.java)

### Result

[Prerequisites](#Prerequisites)

Run the test:
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.WebCounterSimulation
```
![screenshot25](./screenshots/screenshot25.png)

Increment
```shell
curl -X POST --location "http://localhost:8080/counter/inc" -H "Content-Type: application/json"
```
Get current count
```shell
curl -X GET --location "http://localhost:8080/counter" -H "Content-Type: application/json"
```
Reset
```shell
curl -X POST --location "http://localhost:8080/counter/reset" -H "Content-Type: application/json"
```