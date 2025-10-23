package com.example.MonitoringCommunication;

import com.example.MonitoringCommunication.simulator.SmartMeterSimulator;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MonitoringAndCommunication {

	@Autowired
	private SmartMeterSimulator smartMeterSimulator;

	public static void main(String[] args) {
		SpringApplication.run(MonitoringAndCommunication.class, args);
	}

	/*@PostConstruct
	public void startSimulator() {
		System.out.println("Starting simulator...");
		String csvFilePath = "./sensor.csv";
		smartMeterSimulator.start(csvFilePath,"1");
	}*/
}
