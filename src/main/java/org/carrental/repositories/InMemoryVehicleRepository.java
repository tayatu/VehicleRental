package org.carrental.repositories;

import org.carrental.enums.VehicleStatus;
import org.carrental.enums.VehicleType;
import org.carrental.interfaces.VehicleRepository;
import org.carrental.models.Vehicle;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory vehicle store backed by ConcurrentHashMap.
 * ConcurrentHashMap: safe concurrent reads (dominant operation in search flow)
 * without locking the entire map. Write contention on add is negligible vs. lookups.
 *
 * NOTE: findAvailableByType() scans O(n). A production store would maintain
 * a secondary index Map<VehicleType, Set<String>> vehicleIdsByType for O(1) type lookup.
 */
public class InMemoryVehicleRepository implements VehicleRepository {

    // vehicleId → Vehicle: O(1) lookup by ID
    private final Map<String, Vehicle> store = new ConcurrentHashMap<>();

    @Override
    public void addVehicle(Vehicle vehicle) {
        if (store.putIfAbsent(vehicle.getVehicleId(), vehicle) != null) {
            throw new IllegalArgumentException("Vehicle already registered: " + vehicle.getVehicleId());
        }
    }

    @Override
    public Optional<Vehicle> findById(String vehicleId) {
        return Optional.ofNullable(store.get(vehicleId));
    }

    @Override
    public List<Vehicle> findAvailableByType(VehicleType vehicleType) {
        return store.values().stream()
                .filter(v -> v.getVehicleType() == vehicleType
                          && v.getStatus() == VehicleStatus.AVAILABLE)
                .collect(Collectors.toList());
    }

    @Override
    public List<Vehicle> findAll() {
        return new ArrayList<>(store.values()); // defensive copy — callers must not modify store
    }
}
