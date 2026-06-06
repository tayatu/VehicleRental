package org.carrental.enums;

/** Pricing mode selected at booking time. Maps 1:1 to a PricingStrategy impl. */
public enum PricingType {
    HOURLY,
    DAILY,
    WEEKLY   // implemented in extensibility proof — no existing class modified
}
