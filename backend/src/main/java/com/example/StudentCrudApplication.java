package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * StudentCrudApplication - Main entry point for the Spring Boot Application
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.example")
public class StudentCrudApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentCrudApplication.class, args);
    }
}
