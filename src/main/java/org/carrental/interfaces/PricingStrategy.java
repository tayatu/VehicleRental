package org.carrental.interfaces;

import org.carrental.models.Vehicle;

import java.time.LocalDateTime;

/**
 * Strategy contract for cost calculation. Callers pass the vehicle (for its type's
 * rates) and the time window; the strategy owns the billing formula.
 * New billing models = new class, no existing code modified.
 */
public interface PricingStrategy {
    double calculateCost(Vehicle vehicle, LocalDateTime startTime, LocalDateTime endTime);
    String getStrategyName();
}
