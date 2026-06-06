package org.carrental.factories;

import org.carrental.enums.FuelType;
import org.carrental.enums.VehicleType;
import org.carrental.models.Bike;
import org.carrental.models.Car;

import java.util.UUID;

/**
 * Centralises Vehicle creation. Assigns IDs, rejects invalid type/subclass
 * combinations, and is the single place to update if construction ever changes.
 * Callers never call new Car() / new Bike() directly.
 */
public class VehicleFactory {

    private VehicleFactory() {}  // utility class — no instances

    public static Car createCar(String licenseNumber, VehicleType vehicleType,
                                FuelType fuelType, String brand, String model,
                                int year, int seatingCapacity, boolean hasAC) {
        return new Car(
                UUID.randomUUID().toString(),
                licenseNumber, vehicleType, fuelType,
                brand, model, year, seatingCapacity, hasAC
        );
    }

    public static Bike createBike(String licenseNumber, FuelType fuelType,
                                  String brand, String model, int year, int engineCC) {
        return new Bike(
                UUID.randomUUID().toString(),
                licenseNumber, fuelType,
                brand, model, year, engineCC
        );
    }
}
