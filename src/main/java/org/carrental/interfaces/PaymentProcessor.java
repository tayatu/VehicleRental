package org.carrental.interfaces;

import org.carrental.models.Payment;

/**
 * Port for payment gateway integration. RentalService calls this without
 * knowing whether the impl is Razorpay, Stripe, or a mock.
 */
public interface PaymentProcessor {
    Payment processPayment(String bookingId, double amount);
    Payment processRefund(String paymentId, double refundAmount);
}
