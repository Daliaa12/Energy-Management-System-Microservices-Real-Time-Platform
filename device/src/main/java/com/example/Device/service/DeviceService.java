package com.example.Device.service;

import com.example.Device.model.Device;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Component;

import java.util.List;
@Component
public interface DeviceService {
    List<Device> findAll();
    Device saveDevice(Device device);
    Device updateDevice(Device user);
    boolean deleteDevice(Long id);
    Device findDeviceById(Long id);
    List<Device> findDevicesByUserId(int userId);
    Device updateDeviceUserId(Device device);
}

