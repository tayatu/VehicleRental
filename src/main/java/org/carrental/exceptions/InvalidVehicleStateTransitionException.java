package org.carrental.exceptions;

import org.carrental.enums.VehicleStatus;

/** Thrown when a vehicle state change violates the defined state machine. */
public class InvalidVehicleStateTransitionException extends RuntimeException {
    private final VehicleStatus from;
    private final VehicleStatus to;

    public InvalidVehicleStateTransitionException(VehicleStatus from, VehicleStatus to) {
        super("Invalid vehicle state transition: " + from + " → " + to);
        this.from = from;
        this.to = to;
    }

    public VehicleStatus getFrom() { return from; }
    public VehicleStatus getTo()   { return to; }
}
