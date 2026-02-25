# Task 6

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

Run neo4j:
```shell
docker compose -f compose.yml up
```
Змоделювати наступну предметну область:
- Є: Items, Customers, Orders
- Customer може додати Item(s) до Order (тобто купити Товар)
- У Customer може бути багато Orders
- Item може входити в багато Orders, i у Item є вартість
- Customer може переглядати (view), але при цьому не купувати Items
## Data preparation
```cypher
// Create customers
CREATE (:Customer {fullName: 'Оксана Коваленко'});
CREATE (:Customer {fullName: 'Соломія Шевчук'});
CREATE (:Customer {fullName: 'Леся Бондарчук'});
CREATE (:Customer {fullName: 'Тарас Мельник'});

CREATE CONSTRAINT customer_fn_uniq IF NOT EXISTS
FOR (c:Customer) REQUIRE c.fullName IS UNIQUE;

// Create items
CREATE (:Item {id: 'TyZab', name: '«Тіні забутих предків» — Михайло Коцюбинський', price_usd: 30});
CREATE (:Item {id: 'Zem', name: '«Земля» — Ольга Кобилянська', price_usd: 20});
CREATE (:Item {id: 'ChRad', name: '«Чорна рада» — Пантелеймон Куліш', price_usd: 19});
CREATE (:Item {id: 'NaPol', name: '«Наталка Полтавка» — Іван Котляревський', price_usd: 22});
CREATE (:Item {id: 'HiRev', name: '«Хіба ревуть воли, як ясла повні?» — Панас Мирний (разом з Іваном Біликом)', price_usd: 24});
CREATE (:Item {id: 'MaChyr', name: '«Маруся Чурай» — Ліна Костенко', price_usd: 29});
CREATE (:Item {id: 'ZaBer', name: '«Захар Беркут» — Іван Франко', price_usd: 15});
CREATE (:Item {id: 'LiPis', name: '«Лісова пісня» — Леся Українка', price_usd: 25});
CREATE (:Item {id: 'Tuhrol', name: '«Тигролови» — Іван Багряний', price_usd: 27});
CREATE (:Item {id: 'KaSim', name: '«Кайдашева сім’я» — Іван Нечуй-Левицький', price_usd: 28});

CREATE CONSTRAINT item_id_uniq IF NOT EXISTS
FOR (i:Item) REQUIRE i.id IS UNIQUE;

// Create orders
CREATE (:Order {orderId: 'OkKov1', orderedAt: '2026-01-01T00:00:00Z'});
CREATE (:Order {orderId: 'OkKov2', orderedAt: '2026-02-01T00:00:00Z'});
CREATE (:Order {orderId: 'SoShev1', orderedAt: '2026-01-01T01:00:00Z'});
CREATE (:Order {orderId: 'LeBon1', orderedAt: '2026-01-01T02:00:00Z'});
CREATE (:Order {orderId: 'LeBon2', orderedAt: '2026-02-01T02:00:00Z'});

CREATE CONSTRAINT order_id_uniq IF NOT EXISTS
FOR (o:Order) REQUIRE o.orderId IS UNIQUE;

// Create Order1
MATCH (c:Customer {fullName: 'Оксана Коваленко'}), (o:Order {orderId: 'OkKov1'})
CREATE (c)-[:PLACED]->(o)
RETURN c, o;
MATCH (o:Order {orderId: 'OkKov1'}), (i:Item {id: 'TyZab'})
CREATE (o)-[:HAS_ITEM]->(i)
RETURN o, i;
MATCH (o:Order {orderId: 'OkKov1'}), (i:Item {id: 'Zem'})
CREATE (o)-[:HAS_ITEM]->(i)
RETURN o, i;

// Create Order2
MATCH (c:Customer {fullName: 'Оксана Коваленко'}), (o:Order {orderId: 'OkKov2'})
CREATE (c)-[:PLACED]->(o)
RETURN c, o;
MATCH (o:Order {orderId: 'OkKov2'}), (i:Item {id: 'Zem'})
CREATE (o)-[:HAS_ITEM]->(i)
RETURN o, i;
MATCH (o:Order {orderId: 'OkKov2'}), (i:Item {id: 'ChRad'})
CREATE (o)-[:HAS_ITEM]->(i)
RETURN o, i;

// Create Order3
MATCH (c:Customer {fullName: 'Соломія Шевчук'}), (o:Order {orderId: 'SoShev1'})
CREATE (c)-[:PLACED]->(o)
RETURN c, o;
MATCH (o:Order {orderId: 'SoShev1'}), (i:Item {id: 'ChRad'})
CREATE (o)-[:HAS_ITEM]->(i)
RETURN o, i;
MATCH (o:Order {orderId: 'SoShev1'}), (i:Item {id: 'NaPol'})
CREATE (o)-[:HAS_ITEM]->(i)
RETURN o, i;

// Create Order4
MATCH (c:Customer {fullName: 'Леся Бондарчук'}), (o:Order {orderId: 'LeBon1'})
CREATE (c)-[:PLACED]->(o)
RETURN c, o;
MATCH (o:Order {orderId: 'LeBon1'}), (i:Item {id: 'HiRev'})
CREATE (o)-[:HAS_ITEM]->(i)
RETURN o, i;
MATCH (o:Order {orderId: 'LeBon1'}), (i:Item {id: 'MaChyr'})
CREATE (o)-[:HAS_ITEM]->(i)
RETURN o, i;

// Create Order4
MATCH (c:Customer {fullName: 'Леся Бондарчук'}), (o:Order {orderId: 'LeBon2'})
CREATE (c)-[:PLACED]->(o)
RETURN c, o;
MATCH (o:Order {orderId: 'LeBon2'}), (i:Item {id: 'ZaBer'})
CREATE (o)-[:HAS_ITEM]->(i)
RETURN o, i;

// Create viewed items
MATCH (c:Customer {fullName: 'Оксана Коваленко'}), (i:Item {id: 'ZaBer'})
CREATE (c)-[:VIEWED]->(i)
RETURN c, i;

MATCH (c:Customer {fullName: 'Оксана Коваленко'}), (i:Item {id: 'TyZab'})
CREATE (c)-[:VIEWED]->(i)
RETURN c, i;

MATCH (c:Customer {fullName: 'Оксана Коваленко'}), (i:Item {id: 'Zem'})
CREATE (c)-[:VIEWED]->(i)
RETURN c, i;

MATCH (c:Customer {fullName: 'Оксана Коваленко'}), (i:Item {id: 'ChRad'})
CREATE (c)-[:VIEWED]->(i)
RETURN c, i;

MATCH (c:Customer {fullName: 'Леся Бондарчук'}), (i:Item {id: 'TyZab'})
CREATE (c)-[:VIEWED]->(i)
RETURN c, i;
```

### Знайти Items які входять в конкретний Order
```cypher
match (o:Order {orderId: 'OkKov1'})-[hi:HAS_ITEM]->(i:Item)
return i;
```
![](./screenshots/screenshot1.png)

### Підрахувати вартість конкретного Order
```cypher
match (o:Order {orderId: 'OkKov1'})-[hi:HAS_ITEM]->(i:Item)
return sum(i.price_usd);
```
![](./screenshots/screenshot2.png)

### Знайти всі Orders конкретного Customer
```cypher
match (:Customer {fullName: 'Леся Бондарчук'})-[:PLACED]->(o:Order)
return o.orderedAt;
```
![](./screenshots/screenshot3.png)

### Знайти всі Items куплені конкретним Customer (через Order)
```cypher
match (c:Customer {fullName: 'Леся Бондарчук'})-[:PLACED]-> (o:Order)-[:HAS_ITEM]->(i:Item)
return i;
```
![](./screenshots/screenshot4.png)

### Знайти кількість Items куплені конкретним Customer (через Order)
```cypher
match (c:Customer {fullName: 'Леся Бондарчук'})-[:PLACED]-> (o:Order)-[:HAS_ITEM]->(i:Item)
return count(i);
```
![](./screenshots/screenshot5.png)

### Знайти для Customer на яку суму він придбав товарів (через Order)
```cypher
match (c:Customer {fullName: 'Оксана Коваленко'})-[:PLACED]-> (o:Order)-[:HAS_ITEM]->(i:Item)
return sum(i.price_usd);
```
![](./screenshots/screenshot6.png)

### Знайти скільки разів кожен товар був придбаний, відсортувати за цим значенням
```cypher
match (i:Item)
optional match (:Order)-[r:HAS_ITEM]->(i)
return i.name, count(r) as purchasedCnt
order by purchasedCnt desc, i.name;
```
![](./screenshots/screenshot7.png)

### Знайти всі Items переглянуті (view) конкретним Customer
```cypher
match (:Customer {fullName: 'Оксана Коваленко'})-[:VIEWED]->(i:Item)
return i;
```
![](./screenshots/screenshot8.png)

### Знайти інші Items що купувались разом з конкретним Item (тобто всі Items що входять до Order-s разом з даними Item)
```cypher
match(interestedItem:Item {id: 'ChRad'})<-[:HAS_ITEM]-(o:Order)-[:HAS_ITEM]->(anotherInOrderItem:Item)
where interestedItem <> anotherInOrderItem
return anotherInOrderItem.name
```
![](./screenshots/screenshot9.png)

### Знайти Customers які купили даний конкретний Item
```cypher
match (i:Item {id: 'ChRad'})<-[:HAS_ITEM]-(:Order)<-[:PLACED]-(c:Customer)
return c.fullName;
```
![](./screenshots/screenshot10.png)

### Знайти для певного Customer(а) товари, які він переглядав, але не купив
```cypher
match (c:Customer {fullName: 'Оксана Коваленко'})-[:VIEWED]->(i:Item)
where not exists {match (c)-[:PLACED]->(:Order)-[:HAS_ITEM]->(i)}
return i.name;
```
![](./screenshots/screenshot11.png)
## Part 2

Тестування продуктивності counter у Neo4j.

Як і в попередніх завданнях, для якогось одного обраного Item додайте поле з кількістю його лайків.
З 10 окремих клієнтів одночасно запустити інкерементацію каунтеру лайків по 10_000 на кожного клієнта
зробіть так щоб не було втрат та перевірте щоб фінальне значення було 100_000
заміряйте час роботи

### Schema
Preinsert the item if it doesn't exist:
```cypher
CREATE (:Item {id: 'KaSim', name: '«Кайдашева сім’я» — Іван Нечуй-Левицький', price_usd: 28});
```
Likes field is initialized during the app startup [CounterService](./src/main/java/com/example/ds/CounterService.java)

### Result

[Prerequisites](#Prerequisites)

Run the test:
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.WebCounterSimulation
```
![](./screenshots/screenshot12.png)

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