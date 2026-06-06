package org.carrental.repositories;

import org.carrental.interfaces.BookingRepository;
import org.carrental.models.Booking;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory booking store. Booking objects are mutable (status changes in-place),
 * so put() on update simply overwrites. ConcurrentHashMap prevents torn reads.
 *
 * Trade-off acknowledged: findByCustomerId() is O(n). A production repo would
 * maintain a secondary Map<String, List<String>> customerIdToBookingIds index.
 */
public class InMemoryBookingRepository implements BookingRepository {

    // bookingId → Booking: O(1) lookup by booking ID (the hot path)
    private final Map<String, Booking> store = new ConcurrentHashMap<>();

    @Override
    public void save(Booking booking) {
        if (store.putIfAbsent(booking.getBookingId(), booking) != null) {
            throw new IllegalArgumentException("Booking already exists: " + booking.getBookingId());
        }
    }

    @Override
    public Optional<Booking> findById(String bookingId) {
        return Optional.ofNullable(store.get(bookingId));
    }

    @Override
    public List<Booking> findByCustomerId(String customerId) {
        return store.values().stream()
                .filter(b -> b.getCustomer().getCustomerId().equals(customerId))
                .collect(Collectors.toList());
    }

    @Override
    public void update(Booking booking) {
        if (!store.containsKey(booking.getBookingId())) {
            throw new IllegalArgumentException("Cannot update non-existent booking: " + booking.getBookingId());
        }
        store.put(booking.getBookingId(), booking);
    }
}
