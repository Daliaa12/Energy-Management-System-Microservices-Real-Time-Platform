package com.example.MonitoringCommunication.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public Queue energyDataQueue() {
        return new Queue("energy_data_queue", true); // Durable queue
    }

    @Bean
    public TopicExchange energyExchange() {
        return new TopicExchange("energy_exchange");
    }

    @Bean
    public Binding energyDataQueueBinding(Queue energyDataQueue, TopicExchange energyExchange) {
        return BindingBuilder.bind(energyDataQueue).to(energyExchange).with("energy.routing.key");
    }
    @Bean
    public Queue deviceUpdateQueue() {
        return new Queue("device_update_queue", true);
    }

    @Bean
    public Binding deviceUpdateQueueBinding(Queue deviceUpdateQueue, TopicExchange deviceExchange) {
        return BindingBuilder.bind(deviceUpdateQueue).to(deviceExchange).with("device.routing.key");
    }

}

