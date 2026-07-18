package com.credx.jobmatching;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class SmartJobMatchingApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartJobMatchingApplication.class, args);
    }
}
