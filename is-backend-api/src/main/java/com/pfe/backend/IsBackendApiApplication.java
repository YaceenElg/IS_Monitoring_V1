package com.pfe.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class IsBackendApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(IsBackendApiApplication.class, args);
    }
}
