package org.tayatu;

public interface Vehicle {
    public VehicleStatus getVehicleStatus();
    public VehicleType getVehicleType() ;
    public String getLicenseNumber();

    public void updateVehicleStatus(VehicleStatus vehicleStatus);
}
