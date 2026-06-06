package org.carrental;

import org.carrental.enums.FuelType;
import org.carrental.enums.PricingType;
import org.carrental.enums.VehicleType;
import org.carrental.exceptions.InvalidBookingStateException;
import org.carrental.exceptions.VehicleNotAvailableException;
import org.carrental.factories.VehicleFactory;
import org.carrental.models.Bike;
import org.carrental.models.Booking;
import org.carrental.models.Car;
import org.carrental.models.Customer;
import org.carrental.models.Payment;
import org.carrental.models.Vehicle;
import org.carrental.pricing.PricingStrategyFactory;
import org.carrental.repositories.InMemoryBookingRepository;
import org.carrental.repositories.InMemoryVehicleRepository;
import org.carrental.services.ConsoleNotificationService;
import org.carrental.services.MockPaymentProcessor;
import org.carrental.services.RentalService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;

/**
 * Wires the full object graph and exercises all major flows + edge cases.
 * No Spring / DI framework — manual wiring demonstrates the dependency structure.
 */
public class RentalSystemDemo {

    private static final Logger LOG = Logger.getLogger(RentalSystemDemo.class.getName());

    public static void main(String[] args) {

        // ── Build the object graph ───────────────────────────────────────────
        InMemoryVehicleRepository vehicleRepo  = new InMemoryVehicleRepository();
        InMemoryBookingRepository bookingRepo  = new InMemoryBookingRepository();
        PricingStrategyFactory    pricingFactory = new PricingStrategyFactory();
        MockPaymentProcessor      paymentProcessor = new MockPaymentProcessor();

        RentalService rentalService = new RentalService(
                vehicleRepo, bookingRepo, pricingFactory, paymentProcessor);
        rentalService.addEventListener(new ConsoleNotificationService());

        // ── Populate inventory ───────────────────────────────────────────────
        Car    sedan1  = VehicleFactory.createCar("MH01AB1234", VehicleType.SEDAN,
                             FuelType.PETROL, "Honda", "City", 2022, 5, true);
        Car    sedan2  = VehicleFactory.createCar("MH01AB5678", VehicleType.SEDAN,
                             FuelType.DIESEL, "Maruti", "Dzire", 2023, 5, true);
        Car    suv     = VehicleFactory.createCar("MH01CD9999", VehicleType.SUV,
                             FuelType.DIESEL, "Toyota", "Fortuner", 2023, 7, true);
        Bike   bike    = VehicleFactory.createBike("MH01EF3456",
                             FuelType.PETROL, "Royal Enfield", "Classic 350", 2022, 350);

        vehicleRepo.addVehicle(sedan1);
        vehicleRepo.addVehicle(sedan2);
        vehicleRepo.addVehicle(suv);
        vehicleRepo.addVehicle(bike);

        // ── Customers ────────────────────────────────────────────────────────
        Customer alice = new Customer("C001", "Alice", "alice@example.com", "9900000001", "DL-ALICE-001");
        Customer bob   = new Customer("C002", "Bob",   "bob@example.com",   "9900000002", "DL-BOB-002");
        Customer carol = new Customer("C003", "Carol", "carol@example.com", "9900000003", "DL-CAROL-003");

        LocalDateTime now = LocalDateTime.now();

        // ── Flow 1: Alice books a SEDAN for 3 hours (hourly pricing) ─────────
        section("Flow 1: Alice books SEDAN for 3 hours");
        Booking aliceBooking = rentalService.createBooking(
                alice, VehicleType.SEDAN, now, now.plusHours(3), PricingType.HOURLY);
        LOG.info(aliceBooking.toString());

        // ── Flow 2: Bob books the second available SEDAN simultaneously ──────
        section("Flow 2: Bob books second SEDAN");
        Booking bobBooking = rentalService.createBooking(
                bob, VehicleType.SEDAN, now, now.plusHours(5), PricingType.HOURLY);
        LOG.info(bobBooking.toString());

        // ── Flow 3: Carol tries to book a SEDAN — none available ─────────────
        section("Flow 3: Carol tries SEDAN — should throw VehicleNotAvailableException");
        try {
            rentalService.createBooking(carol, VehicleType.SEDAN, now, now.plusHours(2), PricingType.HOURLY);
            LOG.severe("BUG: should have thrown VehicleNotAvailableException");
        } catch (VehicleNotAvailableException e) {
            LOG.info("Correctly caught: " + e.getMessage());
        }

        // ── Flow 4: Carol books a bike instead ───────────────────────────────
        section("Flow 4: Carol books TWO_WHEELER");
        Booking carolBooking = rentalService.createBooking(
                carol, VehicleType.TWO_WHEELER, now, now.plusHours(4), PricingType.HOURLY);
        LOG.info(carolBooking.toString());

        // ── Flow 5: Alice returns the SEDAN ──────────────────────────────────
        section("Flow 5: Alice returns SEDAN");
        Payment alicePayment = rentalService.completeBooking(aliceBooking.getBookingId());
        LOG.info("Alice paid: " + alicePayment);

        // ── Flow 6: SEDAN now available — Carol switches to it (daily) ───────
        section("Flow 6: Carol books the freed SEDAN for 2 days");
        Booking carolSedan = rentalService.createBooking(
                carol, VehicleType.SEDAN, now, now.plusDays(2), PricingType.DAILY);
        LOG.info(carolSedan.toString());

        // ── Flow 7: Cancel Carol's bike booking ──────────────────────────────
        section("Flow 7: Carol cancels the bike booking");
        rentalService.cancelBooking(carolBooking.getBookingId());

        // ── Flow 8: Attempt to complete an already-cancelled booking ─────────
        section("Flow 8: Attempt to complete cancelled booking — should throw");
        try {
            rentalService.completeBooking(carolBooking.getBookingId());
            LOG.severe("BUG: should have thrown InvalidBookingStateException");
        } catch (InvalidBookingStateException e) {
            LOG.info("Correctly caught: " + e.getMessage());
        }

        // ── Flow 9: Attempt to double-complete Alice's booking ───────────────
        section("Flow 9: Double-complete Alice's booking — should throw");
        try {
            rentalService.completeBooking(aliceBooking.getBookingId());
            LOG.severe("BUG: should have thrown InvalidBookingStateException");
        } catch (InvalidBookingStateException e) {
            LOG.info("Correctly caught: " + e.getMessage());
        }

        // ── Flow 10: Invalid booking window ──────────────────────────────────
        section("Flow 10: endTime before startTime — should throw");
        try {
            rentalService.createBooking(alice, VehicleType.SUV, now.plusHours(5), now, PricingType.DAILY);
            LOG.severe("BUG: should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            LOG.info("Correctly caught: " + e.getMessage());
        }

        // ── Flow 11: Vehicle state machine — retire a vehicle ────────────────
        section("Flow 11: Retire a vehicle — invalid transition should throw");
        try {
            bike.transitionTo(org.carrental.enums.VehicleStatus.RETIRED);  // BOOKED → RETIRED: invalid
        } catch (org.carrental.exceptions.InvalidVehicleStateTransitionException e) {
            LOG.info("Correctly caught: " + e.getMessage());
        }

        // ── Flow 12: Customer booking history ────────────────────────────────
        section("Flow 12: Alice's booking history");
        rentalService.getBookingsForCustomer("C001")
                .forEach(b -> LOG.info("  " + b));

        // ── Flow 13: Search available vehicles ───────────────────────────────
        section("Flow 13: Available SEDANs after all flows");
        List<Vehicle> available = rentalService.searchAvailableVehicles(VehicleType.SEDAN);
        LOG.info("Available SEDANs: " + available.size() + " (expected 0 — both booked)");

        LOG.info("=== Demo complete ===");
    }

    private static void section(String title) {
        LOG.info("\n─── " + title + " ───");
    }
}
