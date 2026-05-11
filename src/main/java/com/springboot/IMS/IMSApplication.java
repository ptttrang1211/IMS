package com.springboot.IMS;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class IMSApplication {

    public static void main(String[] args) {
        SpringApplication.run(IMSApplication.class, args);
    }

}
