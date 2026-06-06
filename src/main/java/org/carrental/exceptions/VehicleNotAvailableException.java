package org.carrental.exceptions;

import org.carrental.enums.VehicleType;

/** Thrown when no vehicle of the requested type is currently available. */
public class VehicleNotAvailableException extends RuntimeException {
    private final VehicleType requestedType;

    public VehicleNotAvailableException(VehicleType requestedType) {
        super("No available vehicle of type: " + requestedType);
        this.requestedType = requestedType;
    }

    public VehicleType getRequestedType() { return requestedType; }
}
