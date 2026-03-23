package com.campus.events;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Campus Event Planning System
 * Main entry point for the Spring Boot application.
 *
 * Run this class to start the embedded Tomcat server on port 8080.
 * Access the app at: http://localhost:8080
 * Admin dashboard:   http://localhost:8080/admin/dashboard
 * Default credentials: admin / admin123
 */
@SpringBootApplication
public class CampusEventsApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusEventsApplication.class, args);
    }
}
