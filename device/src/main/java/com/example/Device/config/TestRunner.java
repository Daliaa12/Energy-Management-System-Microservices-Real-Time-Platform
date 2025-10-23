package com.example.Device.config;

import com.example.Device.message.DeviceEventProducer;
import com.example.Device.model.Device;
import com.example.Device.repository.DeviceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;


@Component
public class TestRunner implements CommandLineRunner {

    @Autowired
    private DeviceRepository deviceRepository;

    @Override
    public void run(String... args) {
        Device device = Device.builder().description("Device InteligentTestBia").address("Castanilor").maxHourlyConsumption(3.4).userId(1).build();
        deviceRepository.save(device);
        System.out.println("Device saved: " + deviceRepository.findAll());
    }
}
