package com.murat.documentsearchservice;

import org.springframework.boot.SpringApplication;

public class TestDocumentSearchServiceApplication {

    public static void main(String[] args) {
        SpringApplication.from(DocumentSearchServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
