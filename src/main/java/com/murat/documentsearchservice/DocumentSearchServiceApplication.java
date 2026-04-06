package com.murat.documentsearchservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class DocumentSearchServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(DocumentSearchServiceApplication.class, args);
    }

}
