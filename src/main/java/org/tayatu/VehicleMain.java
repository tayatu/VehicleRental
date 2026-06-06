package org.tayatu;

import java.time.LocalDateTime;

public class VehicleMain {

    private final PricingStrategy pricingStrategy;
    private final Inventory inventory;

    VehicleMain(PricingStrategy pricingStrategy, Inventory inventory){
        this.pricingStrategy = pricingStrategy;
        this.inventory = inventory;
    }

    private double calculateCost(Booking booking){
        return pricingStrategy.calculateAmount(booking);
    }

    public synchronized Booking bookVehicle( VehicleType vehicleType, Customer customer){
       Vehicle vehicle = inventory.getSuitableVehicle(vehicleType);
       if(vehicle == null){
           throw  new IllegalArgumentException("No such vehicle");
       }

       Booking booking = new Booking(customer, vehicle);
       vehicle.updateVehicleStatus(VehicleStatus.BOOKED);
       return booking;
    }

    public synchronized double returnVehicle(Booking booking){
        booking.getVehicle().updateVehicleStatus(VehicleStatus.AVAILABLE);
        booking.setEndTime(LocalDateTime.now());
        return calculateCost(booking);
    }

}
