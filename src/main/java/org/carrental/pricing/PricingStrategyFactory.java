package org.carrental.pricing;

import org.carrental.enums.PricingType;
import org.carrental.interfaces.PricingStrategy;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * Maps PricingType → PricingStrategy. Strategies are singletons here because
 * they are stateless — no need to instantiate per-request.
 * registerStrategy() allows callers to plug in new strategies (like WeeklyPricingStrategy)
 * without modifying this class — Open/Closed in action.
 */
public class PricingStrategyFactory {

    // EnumMap: O(1) lookup, no boxing, tight memory for enum key sets
    private final Map<PricingType, PricingStrategy> registry = new EnumMap<>(PricingType.class);

    public PricingStrategyFactory() {
        registry.put(PricingType.HOURLY, new HourlyPricingStrategy());
        registry.put(PricingType.DAILY,  new DailyPricingStrategy());
    }

    public PricingStrategy getStrategy(PricingType type) {
        return Optional.ofNullable(registry.get(type))
                .orElseThrow(() -> new IllegalArgumentException(
                        "No PricingStrategy registered for type: " + type));
    }

    /** Extension point — register new strategies without modifying this class. */
    public void registerStrategy(PricingType type, PricingStrategy strategy) {
        registry.put(type, strategy);
    }
}
