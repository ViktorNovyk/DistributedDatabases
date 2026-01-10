package com.example.ds.counter;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

public abstract class BaseCounterService implements CounterService {
  protected final JdbcTemplate jdbc;

  public BaseCounterService(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  protected Integer getCounter(int userId) {
    return jdbc.queryForObject(
        "select counter from user_counter where user_id = ?", Integer.class, userId);
  }

  @Transactional(isolation = Isolation.READ_COMMITTED)
  public Integer counter(int userId) {
    return getCounter(userId);
  }
}
