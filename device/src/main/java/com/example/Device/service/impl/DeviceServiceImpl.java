package com.example.Device.service.impl;

import com.example.Device.message.DeviceEventProducer;
import com.example.Device.model.Device;
import com.example.Device.repository.DeviceRepository;
import com.example.Device.service.DeviceEventPublisher;
import com.example.Device.service.DeviceService;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@Transactional
public class DeviceServiceImpl implements DeviceService {
    private  final DeviceRepository deviceRepository;
    private final DeviceEventProducer deviceEventProducer;

    public DeviceServiceImpl(DeviceRepository deviceRepository, DeviceEventProducer deviceEventProducer) {
        this.deviceRepository = deviceRepository;
        this.deviceEventProducer = deviceEventProducer;
    }

    @Override
    public List<Device> findAll() {
        return (List<Device>) deviceRepository.findAll();
    }

    @Override
    public Device updateDevice(Device device) {
        return deviceRepository.findById(device.getId()).map(existingDevice -> {
            existingDevice.setAddress(device.getAddress());
            existingDevice.setDescription(device.getDescription());
            existingDevice.setMaxHourlyConsumption(device.getMaxHourlyConsumption());
            deviceEventProducer.sendDeviceEvent(existingDevice);
            return deviceRepository.save(existingDevice);
        }).orElse(null);
    }
    @Override
    public Device updateDeviceUserId(Device device) {
        return deviceRepository.findById(device.getId()).map(existingDevice -> {
            existingDevice.setUserId(device.getUserId());
            deviceEventProducer.sendDeviceEvent(existingDevice);
            return deviceRepository.save(existingDevice);
        }).orElse(null);
    }

    @Override
    public Device findDeviceById(Long id) {
        return deviceRepository.findById(id).orElseThrow();
    }



    @Override
    public boolean deleteDevice(Long id) {
        deviceRepository.deleteById(id);
        deviceEventProducer.sendDeviceEvent(new Device(id, null, null, 0, 0));
        return deviceRepository.findById(id).isEmpty();
    }
    @Override
    public Device saveDevice(Device device) {
        Device entity = new Device();
        entity.setDescription(device.getDescription());
        entity.setAddress(device.getAddress());
        entity.setMaxHourlyConsumption(device.getMaxHourlyConsumption());
        entity.setUserId(device.getUserId());
        entity = deviceRepository.save(entity);
        deviceEventProducer.sendDeviceEvent(entity);
        return entity;
    }
    @Override
    public List<Device> findDevicesByUserId(int userId) {
        return deviceRepository.findByUserId(userId);
    }


}
