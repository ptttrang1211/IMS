package com.springboot.fjb_02_mock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

@SpringBootApplication(exclude = { SecurityAutoConfiguration.class })
public class Fjb02MockApplication {

    public static void main(String[] args) {
        SpringApplication.run(Fjb02MockApplication.class, args);
    }

}
