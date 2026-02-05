package com.example.ds;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/counter")
public class CounterController {
  private final CounterService counterService;

  public CounterController(CounterService counterService) {
    this.counterService = counterService;
  }

  @PostMapping(path = "/inc")
  public void increment() {
    counterService.increment();
  }

  @PostMapping(path = "/reset")
  public void reset() {
    counterService.reset();
  }

  @GetMapping
  public Object get() {
    return counterService.get();
  }
}
