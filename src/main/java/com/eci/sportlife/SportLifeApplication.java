package com.eci.sportlife;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Aplicación principal de SportLife
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.eci.sportlife"})
public class SportLifeApplication {

    public static void main(String[] args) {
        SpringApplication.run(SportLifeApplication.class, args);
    }
}
