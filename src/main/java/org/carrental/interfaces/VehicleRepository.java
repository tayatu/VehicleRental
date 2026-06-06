package org.carrental.interfaces;

import org.carrental.enums.VehicleType;
import org.carrental.models.Vehicle;

import java.util.List;
import java.util.Optional;

/**
 * Port for vehicle persistence. High-level services depend on this abstraction,
 * not on InMemoryVehicleRepository — swapping to JPA requires zero service changes.
 */
public interface VehicleRepository {
    void addVehicle(Vehicle vehicle);
    Optional<Vehicle> findById(String vehicleId);
    List<Vehicle> findAvailableByType(VehicleType vehicleType);
    List<Vehicle> findAll();
}
