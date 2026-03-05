package com.example.ds;

import com.mongodb.MongoNodeIsRecoveringException;
import com.mongodb.MongoNotPrimaryException;
import com.mongodb.MongoSocketException;
import com.mongodb.MongoTimeoutException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping(path = "/counter")
public class CounterController {
  private final CounterService counterService;

  public CounterController(CounterService counterService) {
    this.counterService = counterService;
  }

  @PostMapping(path = "/inc")
  public Number increment(
      @RequestParam(name = "writeConcern", required = true) String writeConcern) {
    try {
      return counterService.increment(writeConcern);
    } catch (IllegalArgumentException ex) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
    } catch (MongoTimeoutException
        | MongoNotPrimaryException
        | MongoNodeIsRecoveringException
        | MongoSocketException ex) {
      throw new ResponseStatusException(
          HttpStatus.SERVICE_UNAVAILABLE, "Mongo primary election in progress. Retry request.", ex);
    }
  }

  @GetMapping
  public Object get() {
    return counterService.get();
  }

  @PostMapping(path = "/reset")
  public Number reset() {
    return counterService.reset();
  }
}
