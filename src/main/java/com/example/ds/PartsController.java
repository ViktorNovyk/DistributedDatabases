package com.example.ds;

import com.example.ds.counter.CounterServiceHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/{part}")
public class PartsController {

  private final CounterServiceHolder holder;

  public PartsController(CounterServiceHolder holder) {
    this.holder = holder;
  }

  @PostMapping(path = "/inc/{userId}")
  public Integer inc(@PathVariable final String part, @PathVariable final Integer userId) {
    return holder.lookup(part).increment(userId);
  }

  @GetMapping(path = "/count/{userId}")
  public int counter(@PathVariable final String part, @PathVariable final Integer userId) {
    return holder.lookup(part).counter(userId);
  }
}
