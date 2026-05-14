package com.rpissarra.electricitypricespoc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class ElectricityPricesPocApplication {

    public static void main(String[] args) {
        SpringApplication.run(ElectricityPricesPocApplication.class, args);
    }

}
