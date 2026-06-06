package org.carrental.pricing;

import org.carrental.interfaces.PricingStrategy;
import org.carrental.models.Vehicle;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Bills by calendar days (ceiling). A 25-hour rental is billed as 2 days.
 * Minimum 1 day — ensures we always collect the daily rate floor.
 */
public class DailyPricingStrategy implements PricingStrategy {

    private static final long HOURS_PER_DAY         = 24L;
    private static final long MINIMUM_BILLABLE_DAYS  = 1L;

    @Override
    public double calculateCost(Vehicle vehicle, LocalDateTime startTime, LocalDateTime endTime) {
        long totalHours = Duration.between(startTime, endTime).toHours();
        long days = Math.max(MINIMUM_BILLABLE_DAYS,
                (long) Math.ceil((double) totalHours / HOURS_PER_DAY));
        return days * vehicle.getVehicleType().getDailyRate();
    }

    @Override
    public String getStrategyName() { return "DAILY"; }
}
