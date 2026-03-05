package com.example.ds;

import com.mongodb.WriteConcern;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Updates;
import java.util.Locale;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.springframework.stereotype.Service;

@Service
public class CounterService {
  public static final Bson idFilter = Filters.eq("_id", 1);
  private final MongoCollection<Document> collection;

  public CounterService(MongoCollection<Document> counterCollection) {
    this.collection = counterCollection;
  }

  public Number increment(String writeConcern) {
    WriteConcern effectiveWriteConcern = resolveWriteConcern(writeConcern);
    Bson updater = Updates.inc("counter", 1);
    FindOneAndUpdateOptions options =
        new FindOneAndUpdateOptions().upsert(true).returnDocument(ReturnDocument.AFTER);
    return collection
        .withWriteConcern(effectiveWriteConcern)
        .findOneAndUpdate(idFilter, updater, options)
        .get("counter", Number.class);
  }

  public Number get() {
    try (var item = collection.find(idFilter).iterator()) {
      return item.next().get("counter", Number.class);
    }
  }

  public Number reset() {
    Bson updater = Updates.set("counter", 0);
    FindOneAndUpdateOptions options =
        new FindOneAndUpdateOptions().upsert(true).returnDocument(ReturnDocument.AFTER);
    return collection.findOneAndUpdate(idFilter, updater, options).get("counter", Number.class);
  }

  private WriteConcern resolveWriteConcern(String writeConcern) {
    if (writeConcern == null || writeConcern.isBlank()) {
      return collection.getWriteConcern();
    }
    String normalized = writeConcern.trim().toLowerCase(Locale.ROOT);
    return switch (normalized) {
      case "1" -> WriteConcern.W1;
      case "majority" -> WriteConcern.MAJORITY;
      default ->
          throw new IllegalArgumentException("not supported write concern: " + writeConcern);
    };
  }
}
