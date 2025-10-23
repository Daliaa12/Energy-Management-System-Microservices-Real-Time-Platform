package com.example.MonitoringCommunication.repository;

import com.example.MonitoringCommunication.model.EnergyConsumption;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnergyConsumptionRepository extends CrudRepository<EnergyConsumption, Long> {
    Optional<EnergyConsumption> findByDeviceIdAndTimestamp(String deviceId, long timestamp);
}
