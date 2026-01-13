package com.example.ds;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;
import java.time.Duration;
import java.time.temporal.ChronoUnit;

public abstract class PartSimulation extends Simulation {

  HttpProtocolBuilder httpProtocol =
      http.baseUrl("http://localhost:8080")
          .acceptHeader("application/json")
          .contentTypeHeader("application/json");

  ScenarioBuilder scn =
      scenario("Increment 10 clients")
          .repeat(10000)
          .on(
              exec(
                  http("request_inc")
                      .post(incUrl(part(), capitalId()))
                      .requestTimeout(Duration.of(5L, ChronoUnit.MINUTES))
                      .check(status().is(200))));

  ScenarioBuilder checkScn =
      scenario("Check count")
          .exec(
              http("check_count")
                  .get(countUrl(part(), capitalId()))
                  .silent()
                  .check(status().is(200))
                  .check(bodyString().is("100000")));

  {
    setUp(scn.injectOpen(atOnceUsers(10)).andThen(checkScn.injectOpen(atOnceUsers(1))))
        .protocols(httpProtocol);
  }

  private String incUrl(final String part, final int capitalId) {
    return "/%s/inc/%d".formatted(part, capitalId);
  }

  private String countUrl(final String part, final int capitalId) {
    return "/%s/count/%d".formatted(part, capitalId);
  }

  protected abstract String part();

  protected abstract int capitalId();
}
