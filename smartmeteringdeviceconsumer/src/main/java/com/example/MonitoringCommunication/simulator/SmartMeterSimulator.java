package com.example.MonitoringCommunication.simulator;

import com.example.MonitoringCommunication.data.EnergyData;
import com.example.MonitoringCommunication.model.Device;
import com.example.MonitoringCommunication.repository.DeviceRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

@Component
public class SmartMeterSimulator {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final DeviceRepository deviceRepository;
    private String deviceId;
    private int currentLine = 0;
    public SmartMeterSimulator(RabbitTemplate rabbitTemplate, DeviceRepository deviceRepository) {
        this.rabbitTemplate = rabbitTemplate;
        this.deviceRepository = deviceRepository;
    }

    public void start(String csvFilePath, String deviceId) {
        this.deviceId = deviceId;

        if (!isDeviceIdValid()) {
            System.err.println("Invalid device ID: " + deviceId);
            return;
        }

        Timer timer = new Timer();
        System.out.println("Starting simulator with file: " + csvFilePath + " for device ID: " + deviceId);

        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                try {
                    String measurement = readNextMeasurement(csvFilePath);

                    if (measurement != null) {
                        double measurementValue = Double.parseDouble(measurement.trim());

                        long currentTimestamp = System.currentTimeMillis();
                        EnergyData data = new EnergyData(currentTimestamp, deviceId, measurementValue);

                        String message = objectMapper.writeValueAsString(data);
                        System.out.println("Sending message to RabbitMQ: " + message);
                        rabbitTemplate.convertAndSend("energy_exchange", "energy.routing.key", message);

                        System.out.println("Message sent to RabbitMQ successfully.");
                    } else {
                        System.out.println("All data processed. Restarting simulation.");
                        currentLine = 0;
                    }
                } catch (NumberFormatException e) {
                    System.err.println("Invalid measurement format in CSV file. Skipping line.");
                } catch (IOException e) {
                    System.err.println("Error reading file: " + e.getMessage());
                }
            }
        }, 0, 10 * 1000);
    }

    private String readNextMeasurement(String csvFilePath) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(csvFilePath))) {
            int lineNumber = 0;
            String line;

            while ((line = br.readLine()) != null) {
                if (lineNumber == currentLine) {
                    currentLine++;
                    return line.trim();
                }
                lineNumber++;
            }
        }
        return null;
    }

    private boolean isDeviceIdValid() {
        Optional<Device> device = deviceRepository.findById(Long.parseLong(deviceId));
        return device.isPresent();
    }
}

