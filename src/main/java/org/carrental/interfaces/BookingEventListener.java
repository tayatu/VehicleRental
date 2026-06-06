package org.carrental.interfaces;

import org.carrental.models.Booking;
import org.carrental.models.Payment;

/**
 * Observer interface for booking lifecycle events. Decouples RentalService
 * from any notification/audit concern — add SMS, audit log, analytics
 * as new implementations without touching the service.
 */
public interface BookingEventListener {
    void onBookingCreated(Booking booking);
    void onBookingCompleted(Booking booking, Payment payment);
    void onBookingCancelled(Booking booking);
}
