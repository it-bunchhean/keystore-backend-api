package com.it_chhean.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class KeyStoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(KeyStoreApplication.class, args);
    }

}