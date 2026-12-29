package me.jackstar.drakescrates.oracle;

import java.util.Map;

/**
 * Configurable key-exchange recipe for /oraculo canjear.
 */
public record OracleExchange(
        String id,
        String name,
        String outputRelicary,
        int outputAmount,
        Map<String, Integer> costs
) {
}
