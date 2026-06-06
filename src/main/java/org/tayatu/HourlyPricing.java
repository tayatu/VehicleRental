package org.tayatu;

import java.time.Duration;
import java.time.LocalDateTime;

public class HourlyPricing implements  PricingStrategy {

    private final double BASE_PRICE = 100;

    @Override
    public double calculateAmount(Booking booking) {
        VehicleType vehicleType = booking.getVehicle().getVehicleType();
        double hourlyRate = getHourlyRate(vehicleType);
        long duration = Duration.between(booking.getEndTime(), booking.getStartTime()).toHours();
        return BASE_PRICE + duration * hourlyRate;
    }

    private double getHourlyRate(VehicleType vehicleType) {
        switch (vehicleType){
            case TWO_WHEELER -> {
                return 50;
            }
            case FOUR_WHEELER ->  {
                return 100;
            }
            default -> {
                throw  new IllegalArgumentException("Unknown vehicle type");
            }
        }
    }
}
