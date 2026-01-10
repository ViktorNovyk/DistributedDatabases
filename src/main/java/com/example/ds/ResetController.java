package com.example.ds;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ResetController {
  private final JdbcTemplate jdbcTemplate;

  public ResetController(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  @PostMapping(path = "/reset")
  void reset() {
    jdbcTemplate.update("update user_counter set counter=0");
  }
}
