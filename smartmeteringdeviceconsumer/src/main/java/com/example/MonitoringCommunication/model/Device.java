package com.example.MonitoringCommunication.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Builder
public class Device {
    @Id
    private Long id;
    private String description;
    private String address;
    private double maxHourlyConsumption;
    private int userId;

}
