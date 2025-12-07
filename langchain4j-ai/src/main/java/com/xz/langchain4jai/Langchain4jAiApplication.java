package com.xz.langchain4jai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.aspectj.EnableSpringConfigured;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableSpringConfigured
public class Langchain4jAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(Langchain4jAiApplication.class, args);
    }

}
