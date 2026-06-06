package org.carrental.exceptions;

/** Thrown when a booking ID does not exist in the repository. */
public class BookingNotFoundException extends RuntimeException {
    private final String bookingId;

    public BookingNotFoundException(String bookingId) {
        super("Booking not found: " + bookingId);
        this.bookingId = bookingId;
    }

    public String getBookingId() { return bookingId; }
}
