package dev.bloxfruits.systems;

import com.mojang.serialization.Codec;
import dev.bloxfruits.systems.loot.AddFruitModifier;
import dev.bloxfruits.systems.network.Net;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

@Mod(BloxSystems.ID)
public class BloxSystems {
    public static final String ID = "bloxfruits_systems";

    public BloxSystems() {
        DeferredRegister<Codec<? extends IGlobalLootModifier>> loot =
                DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ID);
        loot.register("add_fruit", () -> AddFruitModifier.CODEC);
        loot.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC, ID + ".toml");
        Net.register();
    }
}
