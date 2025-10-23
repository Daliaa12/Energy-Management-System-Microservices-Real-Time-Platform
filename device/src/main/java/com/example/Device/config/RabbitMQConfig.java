package com.example.Device.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public Queue deviceUpdateQueue() {
        return new Queue("device_update_queue", true); // Durable queue
    }

    @Bean
    public TopicExchange deviceExchange() {
        return new TopicExchange("device_exchange");
    }

    @Bean
    public Binding deviceQueueBinding(Queue deviceUpdateQueue, TopicExchange deviceExchange) {
        return BindingBuilder.bind(deviceUpdateQueue).to(deviceExchange).with("device.routing.key");
    }
}

