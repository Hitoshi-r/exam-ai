package com.examai;

import com.examai.config.AiConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AiConfig.class)
public class ExamAiServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExamAiServerApplication.class, args);
    }
}