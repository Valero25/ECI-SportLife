package com.eci.sportlife.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

/**
 * Configuración de persistencia no relacional con MongoDB
 */
@Configuration
@EnableMongoRepositories(
    basePackages = "com.eci.sportlife.repository.mongo"
)
public class NoRelationalPersistenceConfig {
    // MongoDB es auto-configurado por Spring Boot si está en el classpath
    // y las credenciales están en application.yml o application-mongo.yml
}
