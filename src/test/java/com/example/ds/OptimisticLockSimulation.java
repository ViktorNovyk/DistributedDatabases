package com.example.ds;

public class OptimisticLockSimulation extends PartSimulation {

  @Override
  protected String part() {
    return "optimistic-lock";
  }

  @Override
  protected int capitalId() {
    return 3;
  }
}
