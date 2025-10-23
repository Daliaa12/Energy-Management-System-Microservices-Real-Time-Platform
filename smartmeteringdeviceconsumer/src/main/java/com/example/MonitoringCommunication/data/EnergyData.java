package com.example.MonitoringCommunication.data;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
//jsonul ce va fi transmis
public class EnergyData {
    private long timestamp;
    private String deviceId;
    private double measurementValue;
}
