package org.carrental.models;

import org.carrental.enums.FuelType;
import org.carrental.enums.VehicleType;

/**
 * Four-wheeled rentable vehicle. Adds seating capacity and AC flag
 * on top of the shared Vehicle identity and state machine.
 */
public class Car extends Vehicle {

    private static final int MIN_SEATS = 2;
    private static final int MAX_SEATS = 9;

    private final int seatingCapacity;
    private final boolean hasAirConditioning;

    public Car(String vehicleId, String licenseNumber, VehicleType vehicleType,
               FuelType fuelType, String brand, String model, int year,
               int seatingCapacity, boolean hasAirConditioning) {
        super(vehicleId, licenseNumber, vehicleType, fuelType, brand, model, year);
        if (vehicleType == org.carrental.enums.VehicleType.TWO_WHEELER) {
            throw new IllegalArgumentException("TWO_WHEELER type is not valid for Car — use Bike");
        }
        if (seatingCapacity < MIN_SEATS || seatingCapacity > MAX_SEATS) {
            throw new IllegalArgumentException("Seating capacity must be between " + MIN_SEATS + " and " + MAX_SEATS);
        }
        this.seatingCapacity     = seatingCapacity;
        this.hasAirConditioning  = hasAirConditioning;
    }

    public int getSeatingCapacity()    { return seatingCapacity; }
    public boolean hasAirConditioning(){ return hasAirConditioning; }
}
