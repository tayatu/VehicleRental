package org.carrental.interfaces;

import org.carrental.models.Booking;

import java.util.List;
import java.util.Optional;

/**
 * Port for booking persistence. Keeps RentalService agnostic of storage technology.
 */
public interface BookingRepository {
    void save(Booking booking);
    Optional<Booking> findById(String bookingId);
    List<Booking> findByCustomerId(String customerId);
    void update(Booking booking);
}
