package com.example.Device.service;

import com.example.Device.model.Device;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class DeviceEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public DeviceEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = new ObjectMapper();
    }

    public void publishDeviceEvent(Device device) {
        try {
            String message = objectMapper.writeValueAsString(device);
            rabbitTemplate.convertAndSend("device_exchange", "device.routing.key", message);
            System.out.println("Device event published: " + message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
