package org.carrental.models;

import org.carrental.enums.BookingStatus;
import org.carrental.enums.PricingType;
import org.carrental.exceptions.InvalidBookingStateException;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Aggregate root for a single rental transaction. Uses Builder because
 * it has 6 required fields at creation and 2 that are set post-construction
 * (actualEndTime, status) — a 6-param constructor is a maintenance trap.
 *
 * Booking does NOT calculate cost itself — that is the pricing service's job.
 * Booking stores which PricingType was chosen so the service can reconstitute
 * the correct strategy when needed.
 */
public class Booking {

    private final String bookingId;
    private final Customer customer;
    private final Vehicle vehicle;
    private final LocalDateTime scheduledStartTime;
    private final LocalDateTime scheduledEndTime;
    private final PricingType pricingType;
    private LocalDateTime actualEndTime;
    private BookingStatus status;

    private Booking(Builder builder) {
        this.bookingId          = builder.bookingId;
        this.customer           = builder.customer;
        this.vehicle            = builder.vehicle;
        this.scheduledStartTime = builder.scheduledStartTime;
        this.scheduledEndTime   = builder.scheduledEndTime;
        this.pricingType        = builder.pricingType;
        this.status             = BookingStatus.CONFIRMED;
    }

    public String getBookingId()                  { return bookingId; }
    public Customer getCustomer()                 { return customer; }
    public Vehicle getVehicle()                   { return vehicle; }
    public LocalDateTime getScheduledStartTime()  { return scheduledStartTime; }
    public LocalDateTime getScheduledEndTime()    { return scheduledEndTime; }
    public PricingType getPricingType()           { return pricingType; }
    public LocalDateTime getActualEndTime()       { return actualEndTime; }
    public BookingStatus getStatus()              { return status; }

    public boolean isConfirmed()  { return status == BookingStatus.CONFIRMED; }
    public boolean isCompleted()  { return status == BookingStatus.COMPLETED; }
    public boolean isCancelled()  { return status == BookingStatus.CANCELLED; }

    public void markCompleted(LocalDateTime returnTime) {
        requireConfirmed("complete");
        this.actualEndTime = Objects.requireNonNull(returnTime, "returnTime is required");
        this.status        = BookingStatus.COMPLETED;
    }

    public void markCancelled() {
        requireConfirmed("cancel");
        this.status = BookingStatus.CANCELLED;
    }

    private void requireConfirmed(String operation) {
        if (!isConfirmed()) {
            throw new InvalidBookingStateException(bookingId, status, operation);
        }
    }

    @Override
    public String toString() {
        return String.format("Booking[%s | %s | %s | %s → %s | %s]",
                bookingId, customer.getName(), vehicle.getLicenseNumber(),
                scheduledStartTime, scheduledEndTime, status);
    }

    // ── Builder ─────────────────────────────────────────────────────────────

    public static class Builder {
        private String bookingId;
        private Customer customer;
        private Vehicle vehicle;
        private LocalDateTime scheduledStartTime;
        private LocalDateTime scheduledEndTime;
        private PricingType pricingType;

        public Builder bookingId(String bookingId) {
            this.bookingId = bookingId;
            return this;
        }
        public Builder customer(Customer customer) {
            this.customer = customer;
            return this;
        }
        public Builder vehicle(Vehicle vehicle) {
            this.vehicle = vehicle;
            return this;
        }
        public Builder scheduledStartTime(LocalDateTime start) {
            this.scheduledStartTime = start;
            return this;
        }
        public Builder scheduledEndTime(LocalDateTime end) {
            this.scheduledEndTime = end;
            return this;
        }
        public Builder pricingType(PricingType pricingType) {
            this.pricingType = pricingType;
            return this;
        }

        public Booking build() {
            Objects.requireNonNull(bookingId,          "bookingId is required");
            Objects.requireNonNull(customer,           "customer is required");
            Objects.requireNonNull(vehicle,            "vehicle is required");
            Objects.requireNonNull(scheduledStartTime, "scheduledStartTime is required");
            Objects.requireNonNull(scheduledEndTime,   "scheduledEndTime is required");
            Objects.requireNonNull(pricingType,        "pricingType is required");
            if (!scheduledEndTime.isAfter(scheduledStartTime)) {
                throw new IllegalArgumentException("scheduledEndTime must be after scheduledStartTime");
            }
            return new Booking(this);
        }
    }
}
