package com.parser.logicexpander;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for the Logic Expander Spring Boot application.
 * This application provides a REST API to expand logical expressions using
 * a Recursive Descent Parser.
 */
@SpringBootApplication
public class LogicExpanderApplication {

    public static void main(String[] args) {
        SpringApplication.run(LogicExpanderApplication.class, args);
    }
}
