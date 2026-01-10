package com.example.ds.counter;

import java.util.concurrent.TimeUnit;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service("part2fixed")
public class Part2FixedService extends BaseCounterService {

  public Part2FixedService(JdbcTemplate jdbc) {
    super(jdbc);
  }

  @Retryable(
      delay = 20L,
      multiplier = 2,
      maxRetries = 15,
      jitter = 35,
      timeUnit = TimeUnit.MILLISECONDS,
      includes = {CannotAcquireLockException.class})
  @Transactional(isolation = Isolation.SERIALIZABLE)
  public Integer increment(int userId) {
    final var counter = getCounter(userId);
    final var incremented = counter + 1;
    jdbc.update("update user_counter set counter = ? where user_id = ?", incremented, userId);

    return incremented;
  }
}
