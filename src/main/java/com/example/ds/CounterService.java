package com.example.ds;

import com.datastax.oss.driver.api.core.ConsistencyLevel;
import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.Row;
import com.datastax.oss.driver.api.core.cql.SimpleStatement;
import com.datastax.oss.driver.api.core.type.DataTypes;
import com.datastax.oss.driver.api.querybuilder.SchemaBuilder;
import com.datastax.oss.driver.api.querybuilder.schema.CreateTableWithOptions;
import java.util.Iterator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Service
public class CounterService {
  private static final Logger log = LoggerFactory.getLogger(CounterService.class);
  private final CqlSession cqlSession;

  public CounterService(CqlSession cqlSession) {
    this.cqlSession = cqlSession;
  }

  public void increment(final ConsistencyLevel cl) {
    SimpleStatement simpleStatement =
        SimpleStatement.builder(
                "update webscale.likes set likes_cnt = likes_cnt + 1 where user_id = 1")
            .setConsistencyLevel(cl)
            .build();
    cqlSession.execute(simpleStatement);
  }

  public void reset() {
    Long v = get();
    if (v > 0L) {
      cqlSession.execute(
          "update webscale.likes set likes_cnt = likes_cnt - %d where user_id = 1".formatted(v));
      log.info("Counter reset");
    }
  }

  public Long get() {
    Iterator<Row> iter =
        cqlSession.execute("select likes_cnt from webscale.likes where user_id = 1").iterator();
    if (iter.hasNext()) {

      return iter.next().get(0, Long.class);
    }

    return 0L;
  }

  @EventListener(ApplicationReadyEvent.class)
  public void onApplicationReadyEvent() {
    createKeyspace(cqlSession, "webscale");
    createTable(cqlSession, "webscale", "likes");
    reset();
  }

  public static void createKeyspace(CqlSession session, String keyspaceName) {
    session.execute(
        SchemaBuilder.createKeyspace(keyspaceName).ifNotExists().withSimpleStrategy(3).build());
    log.info("Keyspace {} created", keyspaceName);
  }

  public static void createTable(CqlSession session, String keyspace, String tableName) {
    CreateTableWithOptions createTable =
        SchemaBuilder.createTable(keyspace, tableName)
            .ifNotExists()
            .withPartitionKey("user_id", DataTypes.INT)
            .withColumn("likes_cnt", DataTypes.COUNTER);

    session.execute(createTable.build());
    log.info("Table {} created", tableName);
  }
}
