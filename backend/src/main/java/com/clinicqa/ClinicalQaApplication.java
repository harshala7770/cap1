package com.clinicqa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ClinicalQaApplication {
    public static void main(String[] args) {
        SpringApplication.run(ClinicalQaApplication.class, args);
    }
}
