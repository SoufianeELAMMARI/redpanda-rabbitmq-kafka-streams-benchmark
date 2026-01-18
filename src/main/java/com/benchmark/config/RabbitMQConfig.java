package com.benchmark.config;

import com.rabbitmq.stream.Environment;
import com.rabbitmq.stream.Producer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    
    @Value("${spring.rabbitmq.stream.host}")
    private String host;
    
    @Value("${spring.rabbitmq.stream.port}")
    private int port;
    
    @Value("${spring.rabbitmq.username}")
    private String username;
    
    @Value("${spring.rabbitmq.password}")
    private String password;
    
    @Value("${spring.rabbitmq.stream.name}")
    private String streamName;
    

    @Bean
    public Environment rabbitEnvironment() {
        return Environment.builder()
                .host(host)
                .port(port)
                .username(username)
                .password(password)
                .build();
    }
    
    @Bean
    public Producer rabbitProducer(Environment environment) {
        // Create stream if it doesn't exist
        try {
            environment.streamCreator().stream(streamName).create();
        } catch (Exception e) {
            // Stream might already exist
        }
        
        return environment.producerBuilder()
                .stream(streamName)
                .build();
    }
    
    public String getStreamName() {
        return streamName;
    }
}
