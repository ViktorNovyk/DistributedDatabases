# Task 4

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

Run mongodb:
```shell
docker compose -f compose.yml up -d
docker ps
docker exec -ti <contaienr_id> mongosh
test> use website
```



### Створіть декілька товарів з різним набором властивостей Phone/TV/Smart Watch/

```shell
db.products.insertMany([
  { "_id": 1, "category": "watch", "model": "ultra", "producer": "apple", price: 100},
  { "_id": 2, "category": "watch", "model": "fe", "producer": "samsung", price: 90},
  { "_id": 3, "category": "phone", "model": "pixel", "producer": "google", price: 400},
  { "_id": 4, "category": "phone", "model": "x9", "producer": "oppo", price: 450},
  { "_id": 5, "category": "tv", "model": "g5", "producer": "lg", price: 850},
  { "_id": 6, "category": "tv", "model": "bravia", "producer": "sony", price: 650},
  { "_id": 7, "category": "tv", "model": "neo", "producer": "samsung", price: 750}
])
```
![screenshot1](./screenshots/screenshot1.png)



### Напишіть запит, який виводіть усі товари (відображення у JSON)

```shell
db.products.find({})
```
```mongodb-json
[
  { _id: 1, category: 'watch', model: 'ultra', producer: 'apple', price: 100 },
  { _id: 2, category: 'watch', model: 'fe', producer: 'samsung', price: 90 },
  { _id: 3, category: 'phone', model: 'pixel', producer: 'google', price: 400 },
  { _id: 4, category: 'phone', model: 'x9', producer: 'oppo', price: 450 },
  { _id: 5, category: 'tv', model: 'g5', producer: 'lg', price: 850 },
  { _id: 6, category: 'tv', model: 'bravia', producer: 'sony', price: 650 },
  { _id: 7, category: 'tv', model: 'neo', producer: 'samsung', price: 750 }
]
```
![screenshot2](./screenshots/screenshot2.png)



### Підрахуйте скільки товарів у певної категорії
```shell
db.products.countDocuments({'category': 'tv'})
```

![screenshot3](./screenshots/screenshot3.png)



### Підрахуйте скільки є різних категорій товарів
```shell
db.products.distinct('category').length
```
![screenshot4](./screenshots/screenshot4.png)



### Виведіть список всіх виробників товарів без повторів
```shell
db.products.distinct('producer')
```
![screenshot5](./screenshots/screenshot5.png)



### Напишіть запити, які вибирають товари за різними критеріям і їх сукупності:
#### категорія та ціна (в проміжку) - конструкція $and,
```shell
db.products.find({
  'category': 'tv',
  price: {
    $gte: 700,
    $lte: 800
  }
})
```
![screenshot6](./screenshots/screenshot6.png)
#### модель чи одна чи інша - конструкція $or,
```shell
db.products.find({
  $or: [
    { "model": "pixel"},
    { "model": "ultra"}
  ]
})
```
![screenshot7](./screenshots/screenshot7.png)

#### виробники з переліку - конструкція $in
```shell
db.products.find({
  "producer": { $in: ["samsung", "google"]}
})
```
![screenshot8](./screenshots/screenshot8.png)



### Оновить запитом (updateMany) певні товари, змінивши існуючі значення і додайте нові властивості (характеристики) усім товарам за певним критерієм
```shell
db.products.updateMany(
  { category: "watch", producer: "apple" },
  {
    $set: {
      features: ["gps", "waterproof"]
    }
  }
)
```
![screenshot9](./screenshots/screenshot9.png)



### Знайдіть товари у яких є (присутнє поле) певні властивості
```shell
db.products.find({
  'features': { $exists: true }
})
```
![screenshot10](./screenshots/screenshot10.png)



### Для знайдених товарів збільшіть їх вартість на певну суму
```shell
db.products.updateMany(
  { "features": { $exists: true } },
  { $inc: { "price": 33 } }
)
```
![screenshot11](./screenshots/screenshot11.png)



### Створіть кілька замовлень з різними наборами товарів, але так щоб один з товарів був у декількох замовленнях

```shell
db.orders.insertMany([
  {
    "_id": 100,
	"order_number" : 200000,
	"date" : ISODate("2026-01-01"),
	"total_sum" : 1923.4,
	"customer" : { "name" : "Oleksandr", "surname" : "Kvitka", "phones" : [ 1111, 2222], "address" : "Shevcheko 7, Vinnytsia, UA" },
	"payment" : { "card_owner" : "Oleksandr Kvitka", "cardId" : 12345678 },
	"items_id" : [1, 3]
  },
  {
    "_id": 101,
	"order_number" : 200001,
	"date" : ISODate("2026-01-02"),
	"total_sum" : 223.3,
	"customer" : { "name" : "Petro", "surname" : "Velykyy", "phones" : [ 3333], "address" : "Privitna 98, Cherkasy, UA" },
	"payment" : { "card_owner" : "Petro Vekykyy", "cardId" : 23456789 },
	"items_id" : [3, 5]
  },
  {
    "_id": 102,
	"order_number" : 200002,
	"date" : ISODate("2026-01-03"),
	"total_sum" : 321.9,
	"customer" : { "name" : "Marichka", "surname" : "Mudra", "phones" : [ 4444], "address" : "Sobornosty 34, Lviv, UA" },
	"payment" : { "card_owner" : "Marichka Mudra", "cardId" : 34567890 },
	"items_id" : [5, 7]
  },
  {
    "_id": 103,
	"order_number" : 200003,
	"date" : ISODate("2026-01-04"),
	"total_sum" : 1000.9,
	"customer" : { "name" : "Marichka", "surname" : "Mudra", "phones" : [ 4444], "address" : "Sobornosty 34, Lviv, UA" },
	"payment" : { "card_owner" : "Marichka Mudra", "cardId" : 34567890 },
	"items_id" : [2, 6]
  }
])
```
![screenshot12](./screenshots/screenshot12.png)



### Виведіть всі замовлення
```shell
db.orders.find({})
```
![screenshot13](./screenshots/screenshot13.png)



### Виведіть замовлення з вартістю більше певного значення
```shell
db.orders.find({ "total_sum": { $gt: 1001 }})
```
![screenshot14](./screenshots/screenshot14.png)



### Знайдіть замовлення зроблені одним замовником
```shell
db.orders.find({ "customer.name": "Petro", "customer.surname": "Velykyy" })
```
![screenshot15](./screenshots/screenshot15.png)



### Знайдіть всі замовлення з певним товаром (товарами) (шукати можна по ObjectId)
```shell
db.orders.find({ "items_id": { "$in": [3, 6]}})
```
![screenshot16](./screenshots/screenshot16.png)



### Додайте в усі замовлення з певним товаром ще один товар і збільште існуючу вартість замовлення на деяке значення Х
```shell
db.orders.updateMany(
  { "items_id": { "$in": [6]}},
  { $addToSet: { "items_id": 1}}
)
```
![screenshot17](./screenshots/screenshot17.png)



### Виведіть тільки інформацію про кастомера і номери кредитної карт, для замовлень вартість яких перевищує певну суму
```shell
db.orders.find(
  { "total_sum": { $gt: 1000 }},
  { "_id": 0, "customer.name": 1, "customer.surname": 1, "payment.cardId": 1},
)
```
![screenshot18](./screenshots/screenshot18.png)



### Видаліть товар з замовлень, зроблених за певний період дат
```shell
db.orders.updateMany({ 
  $and: [ 
    { "date": { $gte: ISODate("2026-01-02"), $lte: ISODate("2026-01-06") } }, 
    { "items_id": { $in: [ 1 ]}}
  ] 
},
{
  $pull: { "items_id": 1 }
}
)
```
![screenshot19](./screenshots/screenshot19.png)



### Перейменуйте у всіх замовлення ім'я (прізвище) замовника
```shell
db.orders.updateMany(
  { $and:[ {"customer.name": "Marichka"}, {"customer.surname": "Mudra"} ] },
  { $set: { "customer.name": "Olena" }}
)
```
![screenshot20](./screenshots/screenshot20.png)



### Для певного замовлення виведіть прізвище кастомера та товари у замовлені підставивши замість ref/ObjectId("***") назви товарів та їх вартість (аналог join-а між таблицями orders та items).
```shell
db.orders.aggregate([
  { $match: { "_id": 101 }},
  { $lookup: {
      "from": "products",
      "localField": "items_id",
      "foreignField": "_id",
      "as": "items"
    }
  },
  {
    $project: {
      "_id": 0,
      "customer.surname": "$customer.surname",
      "items": {
        $map: {
          "input": "$items",
          "as": "p",
          "in": {
            "category": "$$p.category",
            "model": "$$p.model",
            "producer": "$$p.producer",
            "price": "$$p.price"
          }
        }
      }
    }
  }
])
```
![screenshot21](./screenshots/screenshot21.png)



### Створіть Сapped collection яка б містила 5 останніх відгуків на наш інтернет-магазин. Структуру запису визначіть самостійно. Перевірте що при досягненні обмеження старі відгуки будуть затиратись

```shell
db.createCollection( "orders_reviews", { capped: true, size: 4096, max: 5 } )
db.orders_reviews.insertMany([
  { "_id": 1, "orderId": 1, "review": "Fast shipping, great quality."},
  { "_id": 2, "orderId": 5, "review": "Excellent value for money."},
  { "_id": 3, "orderId": 2, "review": "Customer support was helpful."},
  { "_id": 4, "orderId": 3, "review": "Works exactly as described."},
  { "_id": 5, "orderId": 1, "review": "Sleek design, easy setup."}
])
db.orders_reviews.find({})
db.orders_reviews.insertMany([{ "_id": 6, "orderId": 9, "review": "Would definitely buy again."}])
db.orders_reviews.find({})
```
![screenshot22](./screenshots/screenshot22.png)



## Part 2

Тестування продуктивності counter у MongoDB

Використати MongoDB (з однією нодою) у якості сховища для Завдання 1 з Web-counter, і провести тест продуктивності для 10 клієнтів які одночасно роблять по 10К викликів кожен

### Результат

[Prerequisites](#Prerequisites)

Run the test:
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.WebCounterSimulation
```
![screenshot23](./screenshots/screenshot23.png)

Increment
```shell
curl -X POST --location "http://localhost:8080/counter/inc" -H "Content-Type: application/json"
```
Get current count
```shell
curl -X GET --location "http://localhost:8080/counter" -H "Content-Type: application/json"
```