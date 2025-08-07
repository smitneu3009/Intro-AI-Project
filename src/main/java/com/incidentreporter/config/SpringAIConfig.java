package com.incidentreporter.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;

@Configuration
@EnableAutoConfiguration  // 🔥 IMPORTANT: Enables OpenAiChatClient auto-config
@ComponentScan(basePackages = {
        "com.incidentreporter.service",
        "org.springframework.ai.openai",     // Ensure it's scanned
        "org.springframework.ai.chat"
})
@PropertySource("classpath:application.properties")
public class SpringAIConfig {
}
