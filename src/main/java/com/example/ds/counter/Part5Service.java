package com.example.ds.counter;

import java.util.concurrent.TimeUnit;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service("part5")
public class Part5Service extends BaseCounterService {

  public Part5Service(JdbcTemplate jdbc) {
    super(jdbc);
  }

  @Retryable(
      delay = 20L,
      multiplier = 2,
      maxRetries = 25,
      jitter = 35,
      timeUnit = TimeUnit.MILLISECONDS,
      includes = {OptimisticLockingFailureException.class})
  @Transactional(isolation = Isolation.READ_COMMITTED)
  public Integer increment(int userId) {
    final var userCounter =
        jdbc.queryForObject(
            "SELECT counter, version FROM user_counter WHERE user_id = ?",
            new BeanPropertyRowMapper<>(UserCounter.class),
            userId);
    final var incremented = userCounter.getCounter() + 1;
    final var version = userCounter.getVersion() + 1;
    final var updatedCount =
        jdbc.update(
            "update user_counter set counter = ?, version = ? where user_id = ? and version = ?",
            incremented,
            version,
            userId,
            userCounter.getVersion());
    if (updatedCount < 1) {
      throw new OptimisticLockingFailureException("Version was updated");
    }
    return incremented;
  }

  private static class UserCounter {
    private Integer counter;
    private Integer version;

    public Integer getCounter() {
      return counter;
    }

    public void setCounter(Integer counter) {
      this.counter = counter;
    }

    public Integer getVersion() {
      return version;
    }

    public void setVersion(Integer version) {
      this.version = version;
    }
  }
}
