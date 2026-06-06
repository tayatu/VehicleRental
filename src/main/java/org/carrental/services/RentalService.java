package org.carrental.services;

import org.carrental.enums.PricingType;
import org.carrental.enums.VehicleStatus;
import org.carrental.enums.VehicleType;
import org.carrental.exceptions.BookingNotFoundException;
import org.carrental.exceptions.VehicleNotAvailableException;
import org.carrental.interfaces.BookingEventListener;
import org.carrental.interfaces.BookingRepository;
import org.carrental.interfaces.PaymentProcessor;
import org.carrental.interfaces.PricingStrategy;
import org.carrental.interfaces.VehicleRepository;
import org.carrental.models.Booking;
import org.carrental.models.Customer;
import org.carrental.models.Payment;
import org.carrental.models.Vehicle;
import org.carrental.pricing.PricingStrategyFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Logger;

/**
 * Core orchestrator for the rental flow. Owns: booking creation, vehicle return,
 * and cancellation. Delegates: pricing, payment, notifications, persistence.
 *
 * Thread safety:
 *   bookingLock guards the "find available vehicle → mark BOOKED → save booking"
 *   critical section. Without this, two concurrent requests for the last SEDAN
 *   both pass the availability check before either marks the vehicle BOOKED.
 *   ReentrantLock chosen over 'synchronized' for explicit lock visibility and
 *   the ability to add tryLock() timeouts in a production variant.
 *
 * All dependencies are injected — this class is testable without any real
 * repository, payment processor, or notification service.
 */
public class RentalService {

    private static final Logger LOG = Logger.getLogger(RentalService.class.getName());

    private final VehicleRepository vehicleRepository;
    private final BookingRepository bookingRepository;
    private final PricingStrategyFactory pricingStrategyFactory;
    private final PaymentProcessor paymentProcessor;

    // ArrayList: iteration-dominant (notify all); order of registration is preserved
    private final List<BookingEventListener> eventListeners = new ArrayList<>();

    // Protects the find-and-book atomic window
    private final ReentrantLock bookingLock = new ReentrantLock();

    public RentalService(VehicleRepository vehicleRepository,
                         BookingRepository bookingRepository,
                         PricingStrategyFactory pricingStrategyFactory,
                         PaymentProcessor paymentProcessor) {
        this.vehicleRepository     = Objects.requireNonNull(vehicleRepository);
        this.bookingRepository     = Objects.requireNonNull(bookingRepository);
        this.pricingStrategyFactory = Objects.requireNonNull(pricingStrategyFactory);
        this.paymentProcessor      = Objects.requireNonNull(paymentProcessor);
    }

    public void addEventListener(BookingEventListener listener) {
        eventListeners.add(Objects.requireNonNull(listener));
    }

    // ── Public API ───────────────────────────────────────────────────────────

    public Booking createBooking(Customer customer, VehicleType vehicleType,
                                 LocalDateTime startTime, LocalDateTime endTime,
                                 PricingType pricingType) {
        validateBookingWindow(startTime, endTime);
        PricingStrategy strategy = pricingStrategyFactory.getStrategy(pricingType);

        bookingLock.lock();
        try {
            Vehicle vehicle = pickAvailableVehicle(vehicleType);
            vehicle.transitionTo(VehicleStatus.BOOKED);

            Booking booking = new Booking.Builder()
                    .bookingId(UUID.randomUUID().toString())
                    .customer(customer)
                    .vehicle(vehicle)
                    .scheduledStartTime(startTime)
                    .scheduledEndTime(endTime)
                    .pricingType(pricingType)
                    .build();

            bookingRepository.save(booking);
            LOG.info("Booking created: " + booking.getBookingId());
            notifyCreated(booking);
            return booking;
        } finally {
            bookingLock.unlock(); // always released, even on exception
        }
    }

    public Payment completeBooking(String bookingId) {
        Booking booking = requireConfirmedBooking(bookingId);
        LocalDateTime returnTime = LocalDateTime.now();

        double cost = computeCost(booking, returnTime);
        Payment payment = paymentProcessor.processPayment(bookingId, cost);

        // Mutate state only after payment succeeds — rollback-friendly ordering
        booking.markCompleted(returnTime);
        booking.getVehicle().transitionTo(VehicleStatus.AVAILABLE);
        bookingRepository.update(booking);

        LOG.info("Booking completed: " + bookingId + " | cost: ₹" + cost);
        notifyCompleted(booking, payment);
        return payment;
    }

    public void cancelBooking(String bookingId) {
        Booking booking = requireConfirmedBooking(bookingId);

        booking.markCancelled();
        booking.getVehicle().transitionTo(VehicleStatus.AVAILABLE);
        bookingRepository.update(booking);

        LOG.info("Booking cancelled: " + bookingId);
        notifyCancelled(booking);
    }

    public List<Vehicle> searchAvailableVehicles(VehicleType vehicleType) {
        return vehicleRepository.findAvailableByType(vehicleType);
    }

    public List<Booking> getBookingsForCustomer(String customerId) {
        return bookingRepository.findByCustomerId(customerId);
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private Vehicle pickAvailableVehicle(VehicleType vehicleType) {
        return vehicleRepository.findAvailableByType(vehicleType)
                .stream()
                .findFirst()
                .orElseThrow(() -> new VehicleNotAvailableException(vehicleType));
    }

    private Booking requireConfirmedBooking(String bookingId) {
        return bookingRepository.findById(bookingId)
                .filter(Booking::isConfirmed)
                .orElseThrow(() -> {
                    // Distinguish "not found" from "wrong state" for the caller
                    return bookingRepository.findById(bookingId)
                            .map(b -> (RuntimeException) new org.carrental.exceptions.InvalidBookingStateException(
                                    bookingId, b.getStatus(), "operate on"))
                            .orElse(new BookingNotFoundException(bookingId));
                });
    }

    private double computeCost(Booking booking, LocalDateTime returnTime) {
        PricingStrategy strategy = pricingStrategyFactory.getStrategy(booking.getPricingType());
        return strategy.calculateCost(booking.getVehicle(), booking.getScheduledStartTime(), returnTime);
    }

    private void validateBookingWindow(LocalDateTime startTime, LocalDateTime endTime) {
        Objects.requireNonNull(startTime, "startTime is required");
        Objects.requireNonNull(endTime,   "endTime is required");
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "endTime must be after startTime. Got: start=" + startTime + ", end=" + endTime);
        }
    }

    private void notifyCreated(Booking booking) {
        eventListeners.forEach(l -> l.onBookingCreated(booking));
    }

    private void notifyCompleted(Booking booking, Payment payment) {
        eventListeners.forEach(l -> l.onBookingCompleted(booking, payment));
    }

    private void notifyCancelled(Booking booking) {
        eventListeners.forEach(l -> l.onBookingCancelled(booking));
    }
}
