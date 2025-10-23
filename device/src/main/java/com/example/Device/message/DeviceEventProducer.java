package com.example.Device.message;

import com.example.Device.model.Device;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class DeviceEventProducer {
    private final RabbitTemplate rabbitTemplate;

    public DeviceEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendDeviceEvent(Device device) {
        rabbitTemplate.convertAndSend("device_exchange", "device.routing.key", device);
    }
}
