package org.tayatu;

import java.time.LocalDateTime;

public class Booking {
    private final Customer customer;
    private final Vehicle vehicle;
    private LocalDateTime startTime;
    private LocalDateTime endTime;


    public Booking(Customer customer, Vehicle vehicle) {
        this.customer = customer;
        this.vehicle = vehicle;
        this.startTime = LocalDateTime.now();
    }

    public Customer getCustomer() {
        return customer;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
}
