package org.tayatu;

import java.util.List;

public class Inventory {
    private final List<Vehicle> vehicles;

    Inventory(List<Vehicle> vehicles) {
        this.vehicles = vehicles;
    }

    public Vehicle getSuitableVehicle(VehicleType vehicleType){
        return  vehicles.stream().filter(vehicle ->
                vehicle.getVehicleType().equals(vehicleType) && vehicle.getVehicleStatus().equals(VehicleStatus.AVAILABLE)
        ).findFirst().orElse(null);
    }
}
