package com.Excelr;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = "com.Excelr.entity") // Scan only your entities
@EnableJpaRepositories(basePackages = "com.Excelr.repository") // Scan only your repositories
public class BloggingAppApplication {
    public static void main(String[] args) {
        SpringApplication.run(BloggingAppApplication.class, args);
    }
}
