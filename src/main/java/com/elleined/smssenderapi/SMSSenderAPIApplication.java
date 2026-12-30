package com.elleined.smssenderapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class SMSSenderAPIApplication {
    public static void main(String[] args) {
        SpringApplication.run(SMSSenderAPIApplication.class, args);
    }
}
