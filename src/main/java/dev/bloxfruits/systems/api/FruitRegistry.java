package dev.bloxfruits.systems.api;

import dev.bloxfruits.systems.data.FruitType;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class FruitRegistry {
    private static final Map<FruitType, FruitKit> KITS = new ConcurrentHashMap<>();
    public static void register(FruitType type, FruitKit kit) { KITS.put(type, kit); }
    public static FruitKit get(FruitType type) { return KITS.get(type); }
}
