package com.kushagra.ai_support_assistant;

import com.kushagra.ai_support_assistant.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class AiSupportAssistantApplication {

	public static void main(String[] args) {
		SpringApplication.run(AiSupportAssistantApplication.class, args);
	}

}
