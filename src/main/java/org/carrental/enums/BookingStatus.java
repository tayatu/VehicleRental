package org.carrental.enums;

/** Lifecycle states of a single booking. */
public enum BookingStatus {
    CONFIRMED,   // created, vehicle reserved
    COMPLETED,   // vehicle returned, payment collected
    CANCELLED    // cancelled before return
}
