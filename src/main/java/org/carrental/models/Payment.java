package org.carrental.models;

import org.carrental.enums.PaymentStatus;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Record of a single payment transaction. Immutable identity fields;
 * status is mutable because gateway callbacks update it post-creation.
 */
public class Payment {

    private final String paymentId;
    private final String bookingId;
    private final double amount;
    private final LocalDateTime createdAt;
    private PaymentStatus status;

    public Payment(String paymentId, String bookingId, double amount) {
        this.paymentId  = Objects.requireNonNull(paymentId,  "paymentId is required");
        this.bookingId  = Objects.requireNonNull(bookingId,  "bookingId is required");
        if (amount < 0) throw new IllegalArgumentException("Payment amount cannot be negative: " + amount);
        this.amount     = amount;
        this.createdAt  = LocalDateTime.now();
        this.status     = PaymentStatus.PENDING;
    }

    public String getPaymentId()     { return paymentId; }
    public String getBookingId()     { return bookingId; }
    public double getAmount()        { return amount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public PaymentStatus getStatus() { return status; }

    public void markPaid()     { this.status = PaymentStatus.PAID; }
    public void markFailed()   { this.status = PaymentStatus.FAILED; }
    public void markRefunded() { this.status = PaymentStatus.REFUNDED; }

    @Override
    public String toString() {
        return String.format("Payment[%s | booking: %s | ₹%.2f | %s]",
                paymentId, bookingId, amount, status);
    }
}
