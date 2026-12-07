package com.campuscart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CampusCartApplication {
    public static void main(String[] args) {
        SpringApplication.run(CampusCartApplication.class, args);
    }
}
