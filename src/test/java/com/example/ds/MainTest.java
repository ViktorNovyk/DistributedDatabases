package com.example.ds;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Testcontainers
public class MainTest {
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18.1-alpine3.23") // Specify image version
            .withDatabaseName("integration-tests-db")
            .withUsername("postgres")
            .withPassword("123");

    @TestConfiguration
    static class TestContainersConfiguration {
        @Bean
        @ServiceConnection
            // This is the key annotation
        PostgreSQLContainer<?> postgresContainer() {
            return postgres;
        }
    }

    @Test
    void run() {}
}
