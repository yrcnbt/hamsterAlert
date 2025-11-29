package com.example.hamsteralert;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class HamsterAlertApplication {

    public static void main(String[] args) {
        SpringApplication.run(HamsterAlertApplication.class, args);
    }

}
