// ZenTasksApplication.java - Main Spring Boot Application Entry Point
package com.zentasks;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CONCEPT 1: Spring Boot Application
 *
 * @SpringBootApplication is a convenience annotation that combines:
 * - @Configuration: Marks this class as a source of bean definitions
 * - @EnableAutoConfiguration: Tells Spring Boot to auto-configure based on dependencies
 * - @ComponentScan: Scans for components, configurations, and services in this package
 *
 * Spring Boot eliminates boilerplate configuration and provides:
 * - Embedded web server (Tomcat)
 * - Auto-configuration of database connections
 * - Dependency injection container
 * - Production-ready features (health checks, metrics)
 */
@SpringBootApplication
public class ZenTasksApplication {

    public static void main(String[] args) {
        // Starts the entire Spring application context
        // This initializes the embedded server, database connections, and all beans
        SpringApplication.run(ZenTasksApplication.class, args);
    }

    /**
     * CONCEPT 2: CORS Configuration
     *
     * CORS (Cross-Origin Resource Sharing) allows your API to be accessed
     * from different origins (e.g., a frontend running on localhost:3000
     * can call your API on localhost:8080)
     *
     * Without CORS, browsers block cross-origin requests for security
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("//api/tasks/**")  // Apply to all API endpoints
                        .allowedOrigins("http://localhost:5173","http://localhost:3000")
                        .allowCredentials(true)
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*");

            }
        };
    }
}

/**
 * KEY LEARNING POINTS:
 *
 * 1. DEPENDENCY INJECTION: Spring manages object creation and lifecycle
 *    - Objects (beans) are created by Spring, not by you using 'new'
 *    - Dependencies are "injected" automatically
 *
 * 2. INVERSION OF CONTROL (IoC): Framework controls the flow
 *    - Traditional: Your code calls the framework
 *    - IoC: Framework calls your code (through annotations like @RestController)
 *
 * 3. CONVENTION OVER CONFIGURATION: Spring Boot uses sensible defaults
 *    - Automatically configures database if it finds JDBC driver
 *    - Starts web server if spring-boot-starter-web is present
 *
 * 4. MICROSERVICES READY: This architecture scales easily
 *    - Stateless design (each request is independent)
 *    - REST API can serve multiple clients (web, mobile, desktop)
 *    - Can be deployed in containers (Docker)
 */