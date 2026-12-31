package dev.bloxfruits.systems.data;

public enum FruitType {
    NONE, ICE, FLAME;

    public static FruitType byName(String s) {
        for (FruitType t : values()) if (t.name().equals(s)) return t;
        return NONE;
    }
}
