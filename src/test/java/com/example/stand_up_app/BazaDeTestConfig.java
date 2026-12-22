package com.example.stand_up_app;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.MySQLContainer;

/** Porneste un MySQL temporar in Docker, ca testele sa nu atinga baza de date locala. */
@TestConfiguration(proxyBeanMethods = false)
class BazaDeTestConfig {

    @Bean
    @ServiceConnection
    MySQLContainer<?> mysql() {
        return new MySQLContainer<>("mysql:8.4");
    }
}
