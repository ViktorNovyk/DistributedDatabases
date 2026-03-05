package com.example.ds;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class DemoApplication {
  static void main(String[] args) {
    SpringApplication.run(DemoApplication.class, args);
  }

  @Bean
  public MongoClient mongoClient(@Value("${mongo.uri}") String connectionString) {
    return MongoClients.create(connectionString);
  }

  @Bean
  public MongoCollection<Document> productCollection(MongoClient mongoClient) {
    return mongoClient.getDatabase("website").getCollection("products");
  }
}
