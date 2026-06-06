package org.tayatu;

// add a distinction between Sedan and SUV
public class Car implements Vehicle {
    private final String licenseNumber;
    private VehicleStatus vehicleStatus;
    private final VehicleType vehicleType;

    public Car(String licenseNumber, VehicleType vehicleType, VehicleStatus vehicleStatus) {
        this.licenseNumber = licenseNumber;
        this.vehicleType = vehicleType;
        this.vehicleStatus = vehicleStatus;
    }

    @Override
    public VehicleStatus getVehicleStatus() {
        return vehicleStatus;
    }

    @Override
    public VehicleType getVehicleType() {
        return vehicleType;
    }

    @Override
    public String getLicenseNumber() {
        return licenseNumber;
    }

    @Override
    public void updateVehicleStatus(VehicleStatus vehicleStatus){
        this.vehicleStatus = vehicleStatus;
    }
}
