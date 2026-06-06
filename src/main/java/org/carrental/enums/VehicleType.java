package org.carrental.enums;

/**
 * Vehicle category enum. Owns per-type rates so no switch/if-else is needed
 * anywhere in pricing logic — adding a new type is a single enum entry.
 */
public enum VehicleType {
    HATCHBACK(40.0, 550.0),
    SEDAN(55.0, 750.0),
    SUV(85.0, 1150.0),
    LUXURY(220.0, 3000.0),
    TWO_WHEELER(22.0, 300.0);

    private final double hourlyRate;
    private final double dailyRate;

    VehicleType(double hourlyRate, double dailyRate) {
        this.hourlyRate = hourlyRate;
        this.dailyRate = dailyRate;
    }

    public double getHourlyRate() { return hourlyRate; }
    public double getDailyRate()  { return dailyRate; }
}
