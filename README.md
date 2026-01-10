# Task 1. Part 1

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
