package com.example.ds;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.springframework.stereotype.Service;

@Service
public class CounterSerivce {
  public static final Bson idFilter = Filters.eq("_id", 1);
  private final MongoCollection<Document> collection;

  public CounterSerivce(MongoCollection<Document> counterCollection) {
    this.collection = counterCollection;
  }

  public Number increment() {
    Bson updater = Updates.inc("counter", 1);
    FindOneAndUpdateOptions options =
        new FindOneAndUpdateOptions().upsert(true).returnDocument(ReturnDocument.AFTER);
    return collection.findOneAndUpdate(idFilter, updater, options).get("counter", Number.class);
  }

  public Number get() {
    try (var item = collection.find(idFilter).iterator()) {
      return item.next().get("counter", Number.class);
    }
  }
}
