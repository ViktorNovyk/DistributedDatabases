package com.example.ds;


import static org.neo4j.driver.Values.parameters;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.SessionConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Service
public class CounterService {
  private static final Logger log = LoggerFactory.getLogger(CounterService.class);
  public static final String ITEM_ID = "KaSim";
  private final Driver driver;

  public CounterService(Driver driver) {
    this.driver = driver;
  }

  public void increment() {
    String cypher =
        """
            MATCH (i:Item {id: $itemId})
            SET i.likes = i.likes + 1
            RETURN i.likes AS likes
            """;

    executeQuery(cypher, ITEM_ID);
  }

  public void reset() {
    String cypher =
        """
            match (i:Item {id: $itemId})
            set i.likes = 0
            return i.likes AS likes
            """;

    executeQuery(cypher, ITEM_ID);
    log.info("Likes field reset for item {}", ITEM_ID);
  }

  private void executeQuery(String cypher, String itemId) {
    try (Session session = newSession()) {
      session.executeWriteWithoutResult(
          tx -> {
            Result result = tx.run(cypher, parameters("itemId", itemId));
            if (!result.hasNext()) {
              throw new IllegalArgumentException("Item not found: " + itemId);
            }
            result.consume();
          });
    }
  }

  public Long get() {
    String cypher =
        """
            MATCH (i:Item {id: $itemId})
            RETURN coalesce(i.likes, 0) AS likes
            """;

    try (Session session = newSession()) {
      return session.executeRead(
          tx -> {
            Result result = tx.run(cypher, parameters("itemId", ITEM_ID));
            if (!result.hasNext()) {
              throw new IllegalArgumentException("Item not found: " + ITEM_ID);
            }
            return result.single().get("likes").asLong();
          });
    }
  }

  @EventListener(ApplicationReadyEvent.class)
  public void onApplicationReadyEvent() {
    precreateLikesField(ITEM_ID);
    reset();
  }

  private Session newSession() {
    return driver.session(SessionConfig.forDatabase("neo4j"));
  }

  public void precreateLikesField(String itemId) {
    String cypher =
        """
            match (i:Item {id: $itemId})
            set i.likes = coalesce(i.likes, 0)
            return i.likes AS likes
            """;

    executeQuery(cypher, itemId);
    log.info("Likes field precreated for item {}", itemId);
  }
}
