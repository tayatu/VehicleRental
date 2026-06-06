package org.carrental.pricing;

import org.carrental.interfaces.PricingStrategy;
import org.carrental.models.Vehicle;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Bills by hours elapsed. Minimum 1 hour — sub-hour rentals still charge 1h.
 * Rate comes from VehicleType, so this class never needs to change when
 * a new vehicle type is added.
 */
public class HourlyPricingStrategy implements PricingStrategy {

    private static final long MINIMUM_BILLABLE_HOURS = 1L;

    @Override
    public double calculateCost(Vehicle vehicle, LocalDateTime startTime, LocalDateTime endTime) {
        long hours = Math.max(MINIMUM_BILLABLE_HOURS,
                Duration.between(startTime, endTime).toHours());
        return hours * vehicle.getVehicleType().getHourlyRate();
    }

    @Override
    public String getStrategyName() { return "HOURLY"; }
}
