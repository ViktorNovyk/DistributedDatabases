# Task 2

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
- **Reset** counters (if needed)
```shell
curl -XPOST http://localhost:8080/reset
```
## Part 1. Lost-update (реалізація що втрачатиме значення)

[service source code](./src/main/java/com/example/ds/counter/Part1Service.java)

Run the test:
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.Part1Simulation
```

![screenshot1](./screenshots/part1.png)

It took 49s and the result counter was 11208.
Obviously, I faced the lost-update issue.

### Manual call
```shell
curl -XPOST http://localhost:8080/part1/inc/1
curl -XGET http://localhost:8080/part1/count/1
```

## Part 2. Serializable update
[service source code](./src/main/java/com/example/ds/counter/Part2Service.java)

Run the test:
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.Part2Simulation
```
![screenshot2](./screenshots/part2.png)

It took 55s and the result counter was 28000.
The counter is 28000 and lots of errors
```text
org.postgresql.util.PSQLException: ERROR: could not serialize access due to concurrent update
```

### Manual call
```shell
curl -XPOST http://localhost:8080/part2/inc/2
curl -XGET http://localhost:8080/part2/count/2
```

## Part 2 fixed. Serializable update with retries
One of the fixes is adding retries (delay+multiplier+jitter).

[service source code](./src/main/java/com/example/ds/counter/Part2FixedService.java)

Run the test:
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.Part2FixedSimulation
```

![screenshot2fixed](./screenshots/part2fixed.png)

Now, it took 1m 57s, no errors, and the counter is 100K.

### Manual call
```shell
curl -XPOST http://localhost:8080/part2fixed/inc/3
curl -XGET http://localhost:8080/part2fixed/count/3
```

## Part 3. In-place update

[service source code](./src/main/java/com/example/ds/counter/Part3Service.java)

Run the test:
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.Part3Simulation
```
![screenshot3](./screenshots/part3.png)

It took 48s and the result counter was 100K.
No errors.

### Manual call
```shell
curl -XPOST http://localhost:8080/part3/inc/4
curl -XGET http://localhost:8080/part3/count/4
```

## Part 4. Row-level locking

[service source code](./src/main/java/com/example/ds/counter/Part4Service.java)

Run the test:
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.Part4Simulation
```
![screenshot4](./screenshots/part4.png)

It took 1m and the result counter was 100K.
No errors.

### Manual call
```shell
curl -XPOST http://localhost:8080/part4/inc/5
curl -XGET http://localhost:8080/part4/count/5
```

## Part 5. Optimistic concurrency control

[service source code](./src/main/java/com/example/ds/counter/Part5Service.java)

Run the test:
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.Part5Simulation
```
![screenshot4](./screenshots/part5.png)

It took 1m 29s and the result counter was 100K.
No errors.

### Manual call
```shell
curl -XPOST http://localhost:8080/part5/inc/6
curl -XGET http://localhost:8080/part5/count/6
```

## Part 6. In-place update for a web counter
[Check part 3](#part-3-in-place-update)

## Comparison results

| Type                 |  Time  | Concurrent safety  |
|:---------------------|:------:|:------------------:|
| Lost-update          | 0m 49s |         ❌          |
| Serializable         | 0m 55s |         ❌          |
| Serializable & retry | 1m 57s |         ✅          |
| In-place update      | 0m 48s |         ✅          |
| Row-level locking    | 1m 00s |         ✅          |
| Optimistick          | 1m 28s |         ✅          |
