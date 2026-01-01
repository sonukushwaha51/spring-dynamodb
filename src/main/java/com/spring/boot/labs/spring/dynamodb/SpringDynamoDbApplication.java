package com.spring.boot.labs.spring.dynamodb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

import java.util.Objects;

@SpringBootApplication
public class SpringDynamoDbApplication extends SpringBootServletInitializer {

    @Override
    public SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(SpringDynamoDbApplication.class);
    }

    public static void main(String[] args) {
        String environemnt = Objects.requireNonNullElse(System.getProperty("env"), "local");
        SpringApplication application = new SpringApplication(SpringDynamoDbApplication.class);
        application.setAdditionalProfiles(environemnt);
        application.run(args);
    }
}
