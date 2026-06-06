package org.carrental.models;

import org.carrental.enums.FuelType;
import org.carrental.enums.VehicleType;

/**
 * Two-wheeled rentable vehicle. Always typed as TWO_WHEELER.
 * Adds engine displacement as the only bike-specific attribute.
 */
public class Bike extends Vehicle {

    private static final int MIN_ENGINE_CC = 50;
    private static final int MAX_ENGINE_CC = 2000;

    private final int engineCC;

    public Bike(String vehicleId, String licenseNumber, FuelType fuelType,
                String brand, String model, int year, int engineCC) {
        super(vehicleId, licenseNumber, VehicleType.TWO_WHEELER, fuelType, brand, model, year);
        if (engineCC < MIN_ENGINE_CC || engineCC > MAX_ENGINE_CC) {
            throw new IllegalArgumentException("Engine CC must be between " + MIN_ENGINE_CC + " and " + MAX_ENGINE_CC);
        }
        this.engineCC = engineCC;
    }

    public int getEngineCC() { return engineCC; }
}
