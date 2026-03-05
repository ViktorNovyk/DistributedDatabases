package com.example.ds;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;
import java.time.Duration;

public class WebCounterMajoritySimulation extends Simulation {
  private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(5);
  private static final int MAX_RETRIES = 10;

  HttpProtocolBuilder httpProtocol =
      http.baseUrl("http://localhost:8080")
          .acceptHeader("application/json")
          .contentTypeHeader("application/json");

  ChainBuilder incrementOnce =
      exec(
          http("request_inc_majority")
              .post("/counter/inc")
              .queryParam("writeConcern", "majority")
              .requestTimeout(REQUEST_TIMEOUT)
              .check(status().is(200)));

  ScenarioBuilder scn =
      scenario("Increment 10 clients")
          .repeat(10000)
          .on(tryMax(MAX_RETRIES).on(incrementOnce).exitHereIfFailed());

  ScenarioBuilder checkScn =
      scenario("Check count")
          .exec(
              http("check_count")
                  .get("/counter")
                  .silent()
                  .check(status().is(200))
                  .check(bodyString().is("100000")));

  {
    setUp(scn.injectOpen(atOnceUsers(10)).andThen(checkScn.injectOpen(atOnceUsers(1))))
        .protocols(httpProtocol);
  }
}
