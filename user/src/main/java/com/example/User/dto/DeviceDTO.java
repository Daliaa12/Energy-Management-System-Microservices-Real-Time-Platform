package com.example.User.dto;


import lombok.Data;

@Data
public class DeviceDTO {
    private Long id;
    private String description;
    private String address;
    private double maxHourlyConsumption;
    private int userId;
}

