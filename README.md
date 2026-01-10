# Task 1. Part 2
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
- **Run** tests and check generated result
```shell
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.Inc1Simulation
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.Inc2Simulation
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.Inc5Simulation
./mvnw gatling:test -Dgatling.simulationClass=com.example.ds.Inc10Simulation
```

## Final results

### 1 user, 10K requests
![screenshot1](./screenshots/1_user.png)

### 2 users, 10K requests each
![screenshot2](./screenshots/2_users.png)

### 5 users, 10K requests each
![screenshot3](./screenshots/5_users.png)

### 10 users, 10K requests each
![screenshot4](./screenshots/10_users.png)

## Comparison results

| # Users \ Type |  Memory-based  |     File-based |
|:---------------|:--------------:|---------------:|
| 1 User         | 3333.33 req/s  |     2500 req/s |
| 2 Users        | 6666.67 req/s  |     5000 req/s |
| 5 Users        | 16666.67 req/s |    10000 req/s |
| 10 Users       |  25000 req/s   | 11111.11 req/s |

## Observations
### Memory-based scales much better
1 --> 2 --> 5 users scales well (3333 --> 6667 --> 16667 req/s).

At 10 users, it still increases to 25,000 req/s, though scaling becomes less than linear.

### File-based scales good enough
From 1 to 5 users, file-based grows linearly: 2500 --> 5000 --> 10000 req/s.

At 10 users, throughput only reaches 11111 req/s, which is far below the linear expectation.

### Memory-based is consistently faster than file-based, and the gap widens at higher load
Memory-based vs File-based ratio:
 - 1 user: 3333 / 2500 ~ 1.33x
 - 2 users: 6667 / 5000 ~ 1.33x
 - 5 users: 16667 / 10000 ~ 1.67x
 - 10 users: 25000 / 11111 ~ 2.25x