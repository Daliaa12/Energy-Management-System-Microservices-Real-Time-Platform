package com.example.MonitoringCommunication.message;
import com.example.MonitoringCommunication.model.Device;
import com.example.MonitoringCommunication.repository.DeviceRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class DeviceEventConsumer {
    private final DeviceRepository deviceRepository;
    private final ObjectMapper objectMapper;

    public DeviceEventConsumer(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
        this.objectMapper = new ObjectMapper();
    }

    @RabbitListener(queues = "device_update_queue")
    public void consumeDeviceEvent(String message) {
        System.out.println("Received message from device_update_queue: " + message);
        try {
            Device device = objectMapper.readValue(message, Device.class);
            System.out.println("Received device with ID: " + device.getId());
            deviceRepository.save(device);
            System.out.println("Device saved to database: " + device);
        } catch (Exception e) {
            System.err.println("Failed to process message: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
