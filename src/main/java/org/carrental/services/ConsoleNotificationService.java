package org.carrental.services;

import org.carrental.interfaces.BookingEventListener;
import org.carrental.models.Booking;
import org.carrental.models.Payment;

import java.util.logging.Logger;

/**
 * Observer that logs booking events to console. A real system would have
 * EmailNotificationService, SmsNotificationService, AuditLogService — each
 * registered independently. RentalService doesn't know they exist.
 */
public class ConsoleNotificationService implements BookingEventListener {

    private static final Logger LOG = Logger.getLogger(ConsoleNotificationService.class.getName());

    @Override
    public void onBookingCreated(Booking booking) {
        LOG.info(String.format("[NOTIFY] Booking confirmed for %s → %s | %s",
                booking.getCustomer().getName(),
                booking.getVehicle().getLicenseNumber(),
                booking.getBookingId()));
    }

    @Override
    public void onBookingCompleted(Booking booking, Payment payment) {
        LOG.info(String.format("[NOTIFY] Thank you %s! Booking %s complete. Charged: ₹%.2f",
                booking.getCustomer().getName(),
                booking.getBookingId(),
                payment.getAmount()));
    }

    @Override
    public void onBookingCancelled(Booking booking) {
        LOG.info(String.format("[NOTIFY] Booking %s cancelled for %s.",
                booking.getBookingId(),
                booking.getCustomer().getName()));
    }
}
