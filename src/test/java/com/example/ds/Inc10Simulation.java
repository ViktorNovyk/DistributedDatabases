package com.example.ds;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

public class Inc10Simulation extends Simulation {

    HttpProtocolBuilder httpProtocol = http
        .baseUrl("http://localhost:8080")
        .acceptHeader("application/json")
        .contentTypeHeader("application/json");

    ScenarioBuilder scn = scenario("Increment 10 clients")
        .repeat(10000).on(
            exec(http("request_inc")
                .post("/inc")
                .check(status().is(200)))
        );

    ScenarioBuilder checkScn = scenario("Check count")
        .exec(http("check_count")
            .get("/count")
            .silent()
            .check(status().is(200))
            .check(bodyString().is("100000")));

    {
        setUp(
            scn.injectOpen(atOnceUsers(10))
               .andThen(checkScn.injectOpen(atOnceUsers(1)))
        ).protocols(httpProtocol);
    }
}
