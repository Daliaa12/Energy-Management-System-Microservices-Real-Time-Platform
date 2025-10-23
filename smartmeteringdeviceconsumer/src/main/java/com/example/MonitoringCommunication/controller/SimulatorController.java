package com.example.MonitoringCommunication.controller;

import com.example.MonitoringCommunication.simulator.SmartMeterSimulator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "http://localhost:3000/", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
@RequestMapping("/api/simulator")
public class SimulatorController {

    @Autowired
    private SmartMeterSimulator smartMeterSimulator;

    @PostMapping("/start")
    public String startSimulation(@RequestParam String deviceId) {
        String csvFilePath = "./sensor.csv";
        try {
            smartMeterSimulator.start(csvFilePath, deviceId);
            return "Simulation started for device ID: " + deviceId;
        } catch (Exception e) {
            return "Error starting simulation: " + e.getMessage();
        }
    }
}
