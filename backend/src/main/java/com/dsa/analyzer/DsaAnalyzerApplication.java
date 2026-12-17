package com.dsa.analyzer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class DsaAnalyzerApplication {

    public static void main(String[] args) {
        SpringApplication.run(DsaAnalyzerApplication.class, args);
    }
}
