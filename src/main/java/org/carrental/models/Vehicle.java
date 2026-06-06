package org.carrental.models;

import org.carrental.enums.FuelType;
import org.carrental.enums.VehicleStatus;
import org.carrental.enums.VehicleType;
import org.carrental.exceptions.InvalidVehicleStateTransitionException;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Abstract base for all rentable vehicles. Owns identity, shared attributes,
 * and the state-machine enforcement — subclasses add type-specific fields only.
 */
public abstract class Vehicle {

    // EnumMap for O(1) transition lookup with zero boxing overhead.
    private static final Map<VehicleStatus, Set<VehicleStatus>> VALID_TRANSITIONS =
            new EnumMap<>(VehicleStatus.class);

    static {
        VALID_TRANSITIONS.put(VehicleStatus.AVAILABLE,
                EnumSet.of(VehicleStatus.BOOKED, VehicleStatus.MAINTENANCE, VehicleStatus.RETIRED));
        VALID_TRANSITIONS.put(VehicleStatus.BOOKED,
                EnumSet.of(VehicleStatus.AVAILABLE, VehicleStatus.MAINTENANCE));
        VALID_TRANSITIONS.put(VehicleStatus.MAINTENANCE,
                EnumSet.of(VehicleStatus.AVAILABLE, VehicleStatus.RETIRED));
        VALID_TRANSITIONS.put(VehicleStatus.RETIRED,
                EnumSet.noneOf(VehicleStatus.class));
    }

    private final String vehicleId;
    private final String licenseNumber;
    private final VehicleType vehicleType;
    private final FuelType fuelType;
    private final String brand;
    private final String model;
    private final int year;
    // volatile ensures cross-thread visibility of status reads without full sync overhead
    private volatile VehicleStatus status;

    protected Vehicle(String vehicleId, String licenseNumber, VehicleType vehicleType,
                      FuelType fuelType, String brand, String model, int year) {
        this.vehicleId     = Objects.requireNonNull(vehicleId,      "vehicleId is required");
        this.licenseNumber = Objects.requireNonNull(licenseNumber,   "licenseNumber is required");
        this.vehicleType   = Objects.requireNonNull(vehicleType,     "vehicleType is required");
        this.fuelType      = Objects.requireNonNull(fuelType,        "fuelType is required");
        this.brand         = Objects.requireNonNull(brand,           "brand is required");
        this.model         = Objects.requireNonNull(model,           "model is required");
        if (year < 1886 || year > 2100) throw new IllegalArgumentException("Implausible vehicle year: " + year);
        this.year   = year;
        this.status = VehicleStatus.AVAILABLE;
    }

    public String getVehicleId()       { return vehicleId; }
    public String getLicenseNumber()   { return licenseNumber; }
    public VehicleType getVehicleType(){ return vehicleType; }
    public FuelType getFuelType()      { return fuelType; }
    public String getBrand()           { return brand; }
    public String getModel()           { return model; }
    public int getYear()               { return year; }
    public VehicleStatus getStatus()   { return status; }
    public boolean isAvailable()       { return status == VehicleStatus.AVAILABLE; }

    /**
     * Thread-safe status transition. Rejects any move not in the state machine.
     * Synchronized on the vehicle instance — fine-grained locking, not global.
     */
    public synchronized void transitionTo(VehicleStatus target) {
        if (!VALID_TRANSITIONS.get(this.status).contains(target)) {
            throw new InvalidVehicleStateTransitionException(this.status, target);
        }
        this.status = target;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehicle)) return false;
        return vehicleId.equals(((Vehicle) o).vehicleId);
    }

    @Override
    public int hashCode() { return vehicleId.hashCode(); }

    @Override
    public String toString() {
        return String.format("%s[%s | %s %s %d | %s]",
                getClass().getSimpleName(), licenseNumber, brand, model, year, status);
    }
}
