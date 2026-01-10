package com.example.ds;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

public class Part1Simulation extends PartSimulation {

  @Override
  protected String part() {
    return "part1";
  }

  @Override
  protected int userId() {
    return 1;
  }
}
