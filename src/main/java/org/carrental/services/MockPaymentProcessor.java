package org.carrental.services;

import org.carrental.exceptions.PaymentFailedException;
import org.carrental.interfaces.PaymentProcessor;
import org.carrental.models.Payment;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

/**
 * Stub payment processor for demo/testing. In production this calls a real
 * payment gateway (Razorpay, Stripe) and handles async callbacks.
 * The interface abstraction means RentalService needs zero changes to switch.
 */
public class MockPaymentProcessor implements PaymentProcessor {

    private static final Logger LOG = Logger.getLogger(MockPaymentProcessor.class.getName());

    // paymentId → Payment; allows refund to look up the original payment
    private final Map<String, Payment> paymentStore = new ConcurrentHashMap<>();

    @Override
    public Payment processPayment(String bookingId, double amount) {
        Payment payment = new Payment(UUID.randomUUID().toString(), bookingId, amount);
        payment.markPaid();
        paymentStore.put(payment.getPaymentId(), payment);
        LOG.info("Payment processed: " + payment);
        return payment;
    }

    @Override
    public Payment processRefund(String paymentId, double refundAmount) {
        Payment original = paymentStore.get(paymentId);
        if (original == null) {
            throw new PaymentFailedException(paymentId, refundAmount, "Original payment not found");
        }
        if (refundAmount > original.getAmount()) {
            throw new PaymentFailedException(paymentId, refundAmount,
                    "Refund exceeds original payment of " + original.getAmount());
        }
        Payment refund = new Payment(UUID.randomUUID().toString(), original.getBookingId(), refundAmount);
        refund.markRefunded();
        LOG.info("Refund processed: " + refund);
        return refund;
    }
}
