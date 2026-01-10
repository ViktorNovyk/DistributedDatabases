package com.example.ds.counter;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service("part1")
public class Part1Service extends BaseCounterService {

  public Part1Service(JdbcTemplate jdbc) {
    super(jdbc);
  }

  @Transactional(isolation = Isolation.READ_COMMITTED)
  public Integer increment(int userId) {
    final var counter = getCounter(userId);
    final var incremented = counter + 1;
    jdbc.update("update user_counter set counter = ? where user_id = ?", incremented, userId);

    return incremented;
  }
}
