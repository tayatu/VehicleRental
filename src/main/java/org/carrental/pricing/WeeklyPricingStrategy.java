package org.carrental.pricing;

import org.carrental.interfaces.PricingStrategy;
import org.carrental.models.Vehicle;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * NEW class — no existing class modified. OCP proof.
 *
 * Weekly billing: (weeks × 7 × dailyRate) × 0.85 (15% loyalty discount).
 * Partial weeks round up — a 9-day rental is billed as 2 weeks.
 * To activate: pricingFactory.registerStrategy(PricingType.WEEKLY, new WeeklyPricingStrategy())
 */
public class WeeklyPricingStrategy implements PricingStrategy {

    private static final long   HOURS_PER_WEEK    = 168L;
    private static final long   MINIMUM_WEEKS     = 1L;
    private static final double WEEKLY_DISCOUNT   = 0.85;

    @Override
    public double calculateCost(Vehicle vehicle, LocalDateTime startTime, LocalDateTime endTime) {
        long hours = Duration.between(startTime, endTime).toHours();
        long weeks = Math.max(MINIMUM_WEEKS,
                (long) Math.ceil((double) hours / HOURS_PER_WEEK));
        double baseWeeklyCost = weeks * 7 * vehicle.getVehicleType().getDailyRate();
        return baseWeeklyCost * WEEKLY_DISCOUNT;
    }

    @Override
    public String getStrategyName() { return "WEEKLY"; }
}
