package org.carrental.exceptions;

import org.carrental.enums.BookingStatus;

/** Thrown when an operation is attempted on a booking in an incompatible state. */
public class InvalidBookingStateException extends RuntimeException {
    private final BookingStatus currentStatus;

    public InvalidBookingStateException(String bookingId, BookingStatus currentStatus, String operation) {
        super("Cannot perform '" + operation + "' on booking " + bookingId
                + " — current status: " + currentStatus);
        this.currentStatus = currentStatus;
    }

    public BookingStatus getCurrentStatus() { return currentStatus; }
}
