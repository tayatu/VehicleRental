package org.carrental.exceptions;

/** Thrown when the payment gateway rejects or errors during processing. */
public class PaymentFailedException extends RuntimeException {
    private final String bookingId;
    private final double attemptedAmount;

    public PaymentFailedException(String bookingId, double attemptedAmount, String reason) {
        super("Payment failed for booking " + bookingId + " (amount: " + attemptedAmount + "): " + reason);
        this.bookingId = bookingId;
        this.attemptedAmount = attemptedAmount;
    }

    public String getBookingId()       { return bookingId; }
    public double getAttemptedAmount() { return attemptedAmount; }
}
