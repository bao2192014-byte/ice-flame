package dev.bloxfruits.systems.data;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;

public final class FruitCapability {
    public static final Capability<PlayerFruitData> CAP = CapabilityManager.get(new CapabilityToken<>() {});

    public static LazyOptional<PlayerFruitData> get(Player p) {
        return p.getCapability(CAP);
    }

    public static class Provider implements ICapabilitySerializable<CompoundTag> {
        private final PlayerFruitData data = new PlayerFruitData();
        private final LazyOptional<PlayerFruitData> opt = LazyOptional.of(() -> data);

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
            return CAP.orEmpty(cap, opt);
        }

        @Override
        public CompoundTag serializeNBT() { return data.save(); }

        @Override
        public void deserializeNBT(CompoundTag tag) { data.load(tag); }
    }
}
