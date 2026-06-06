package org.carrental.models;

import java.util.Objects;

/**
 * Represents a registered customer. Immutable — personal details don't
 * change within a booking lifecycle; updates go through a profile service.
 */
public class Customer {

    private final String customerId;
    private final String name;
    private final String email;
    private final String phone;
    private final String drivingLicenseNumber;

    public Customer(String customerId, String name, String email,
                    String phone, String drivingLicenseNumber) {
        this.customerId           = Objects.requireNonNull(customerId,           "customerId is required");
        this.name                 = Objects.requireNonNull(name,                 "name is required");
        this.email                = Objects.requireNonNull(email,                "email is required");
        this.phone                = Objects.requireNonNull(phone,                "phone is required");
        this.drivingLicenseNumber = Objects.requireNonNull(drivingLicenseNumber, "drivingLicenseNumber is required");
    }

    public String getCustomerId()           { return customerId; }
    public String getName()                 { return name; }
    public String getEmail()                { return email; }
    public String getPhone()                { return phone; }
    public String getDrivingLicenseNumber() { return drivingLicenseNumber; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer)) return false;
        return customerId.equals(((Customer) o).customerId);
    }

    @Override
    public int hashCode() { return customerId.hashCode(); }

    @Override
    public String toString() { return "Customer[" + customerId + ", " + name + "]"; }
}
