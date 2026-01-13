package com.example.ds;

public class PessimisticLockSimulation extends PartSimulation {

  @Override
  protected String part() {
    return "pessimistic-lock";
  }

  @Override
  protected int capitalId() {
    return 2;
  }
}
