package com.splitease;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class SplitEaseApplication {
    public static void main(String[] args) {
        SpringApplication.run(SplitEaseApplication.class, args);
    }
}
