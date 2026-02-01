package com.example.ds;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/counter")
public class CounterController {
  private final CounterSerivce counterSerivce;

  public CounterController(CounterSerivce counterSerivce) {
    this.counterSerivce = counterSerivce;
  }

  @PostMapping(path = "/inc")
  public Number increment() {
    return counterSerivce.increment();
  }

  @GetMapping
  public Object get() {
    return counterSerivce.get();
  }
}
