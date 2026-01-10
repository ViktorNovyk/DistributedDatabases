package com.example.ds.counter;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service("part3")
public class Part3Service extends BaseCounterService {

  public Part3Service(JdbcTemplate jdbc) {
    super(jdbc);
  }

  @Transactional(isolation = Isolation.READ_COMMITTED)
  public Integer increment(int userId) {
    return jdbc.queryForObject(
        "update user_counter set counter = counter + 1 where user_id = ? returning counter",
        Integer.class,
        userId);
  }
}
