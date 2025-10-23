package com.example.MonitoringCommunication.message;

import com.example.MonitoringCommunication.config.NotificationWebSocketHandler;
import com.example.MonitoringCommunication.data.EnergyData;
import com.example.MonitoringCommunication.model.Device;
import com.example.MonitoringCommunication.model.EnergyConsumption;
import com.example.MonitoringCommunication.repository.DeviceRepository;
import com.example.MonitoringCommunication.repository.EnergyConsumptionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
public class EnergyDataConsumer {

    private final EnergyConsumptionRepository repository;
    private final DeviceRepository deviceRepository;
    private final NotificationWebSocketHandler webSocketHandler;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final Set<String> notificationTracker = new HashSet<>();

    public EnergyDataConsumer(EnergyConsumptionRepository repository, DeviceRepository deviceRepository, NotificationWebSocketHandler webSocketHandler) {
        this.repository = repository;
        this.deviceRepository = deviceRepository;
        this.webSocketHandler = webSocketHandler;
    }

    @RabbitListener(queues = "energy_data_queue")
    public void consumeMessage(String message) {
        System.out.println("Received message from RabbitMQ: " + message);
        try {
            EnergyData energyData = objectMapper.readValue(message, EnergyData.class);

            long hourTimestamp = energyData.getTimestamp() / 3600000 * 3600000;
            System.out.println("Hour timestamp for device " + energyData.getDeviceId() + ": " + hourTimestamp);

            Optional<EnergyConsumption> existingRecord = repository.findByDeviceIdAndTimestamp(
                    energyData.getDeviceId(), hourTimestamp);

            EnergyConsumption consumption = existingRecord.orElseGet(() -> {
                EnergyConsumption newConsumption = new EnergyConsumption();
                newConsumption.setDeviceId(energyData.getDeviceId());
                newConsumption.setTimestamp(hourTimestamp);
                newConsumption.setTotalConsumption(0.0);
                return newConsumption;
            });

            double newTotal = consumption.getTotalConsumption() + energyData.getMeasurementValue();
            System.out.println("Device ID: " + energyData.getDeviceId() +
                    ", Measurement: " + energyData.getMeasurementValue() +
                    ", Current Total: " + consumption.getTotalConsumption());
            consumption.setTotalConsumption(newTotal);
            System.out.println("Calcul!!!!!" + newTotal);

            double maxLimit = fetchMaxHourlyConsumption(consumption.getDeviceId());
            System.out.println("Device " + consumption.getDeviceId() + " has max limit: " + maxLimit);

            if (newTotal > maxLimit && !notificationAlreadySent(energyData.getDeviceId(), hourTimestamp)) {
                consumption.setExceeded(true);
                repository.save(consumption);

                String clientId = fetchClientIdForDevice(energyData.getDeviceId());
                notifyUser(energyData.getDeviceId(), newTotal, maxLimit); //, clientId);
                markNotificationAsSent(energyData.getDeviceId(), hourTimestamp);
            } else {
                repository.save(consumption);
            }

        } catch (Exception e) {
            System.err.println("Error processing message: " + e.getMessage());
        }
    }
    private String fetchClientIdForDevice(String deviceId) {
        return deviceRepository.findById(Long.parseLong(deviceId))
                .map(device -> String.valueOf(device.getUserId()))
                .orElseThrow(() -> new RuntimeException("Device not found: " + deviceId));
    }

    private double fetchMaxHourlyConsumption(String deviceId) {
        return deviceRepository.findById(Long.parseLong(deviceId))
                .map(device -> device.getMaxHourlyConsumption())
                .orElseThrow(() -> new RuntimeException("Device not found: " + deviceId));
    }

    private void notifyUser(String deviceId, double totalConsumption, double maxLimit){ //, String clientId) {
        String notificationMessage = String.format(
                "Device %s exceeded consumption limit. Total: %.2f, Limit: %.2f",
                deviceId, totalConsumption, maxLimit);
        webSocketHandler.sendMessageToClients(notificationMessage);
        System.out.println(notificationMessage);
    }



    private boolean notificationAlreadySent(String deviceId, long timestamp) {
        String key = deviceId + ":" + timestamp;
        return notificationTracker.contains(key);
    }

    private void markNotificationAsSent(String deviceId, long timestamp) {
        String key = deviceId + ":" + timestamp;
        notificationTracker.add(key);
    }
}
