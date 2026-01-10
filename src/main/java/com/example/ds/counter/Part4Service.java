package com.example.ds.counter;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service("part4")
public class Part4Service extends BaseCounterService {

  public Part4Service(JdbcTemplate jdbc) {
    super(jdbc);
  }

  @Transactional(isolation = Isolation.READ_COMMITTED)
  public Integer increment(int userId) {
    final var counter =
        jdbc.queryForObject(
            "SELECT counter FROM user_counter WHERE user_id = ? FOR UPDATE", Integer.class, userId);
    final var incremented = counter + 1;
    jdbc.update("update user_counter set counter = ? where user_id = ?", incremented, userId);

    return incremented;
  }
}
