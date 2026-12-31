package dev.bloxfruits.ice;

import dev.bloxfruits.ice.block.IceCageBlock;
import dev.bloxfruits.ice.effect.FrozenMobEffect;
import dev.bloxfruits.ice.entity.IceBirdEntity;
import dev.bloxfruits.ice.entity.IceSpearEntity;
import dev.bloxfruits.systems.api.FruitRegistry;
import dev.bloxfruits.systems.data.FruitType;
import dev.bloxfruits.systems.item.FruitItem;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(IceMod.ID)
public class IceMod {
    public static final String ID = "bloxfruits_ice_core";
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ID);

    public static final RegistryObject<Item> FRUIT = ITEMS.register("ice_fruit", () -> new FruitItem(FruitType.ICE));
    public static final RegistryObject<Block> FLOOR = BLOCKS.register("ice_floor", () -> new Block(ice().friction(0.92f)));
    public static final RegistryObject<Block> SPIKE = BLOCKS.register("ice_spike", () -> new Block(ice()));
    public static final RegistryObject<Block> CAGE = BLOCKS.register("ice_cage", () -> new IceCageBlock(ice().noOcclusion()));
    public static final RegistryObject<MobEffect> FROZEN = EFFECTS.register("frozen", FrozenMobEffect::new);
    public static final RegistryObject<EntityType<IceSpearEntity>> SPEAR = entity("ice_spear", IceSpearEntity::new, 0.5f);
    public static final RegistryObject<EntityType<IceBirdEntity>> BIRD = entity("ice_bird", IceBirdEntity::new, 1.5f);

    private static BlockBehaviour.Properties ice() {
        return BlockBehaviour.Properties.of().strength(0.6f).noLootTable()
                .pushReaction(PushReaction.BLOCK).sound(SoundType.GLASS);
    }

    private static <T extends Entity> RegistryObject<EntityType<T>> entity(String name, EntityType.EntityFactory<T> f, float size) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(f, MobCategory.MISC)
                .sized(size, size).clientTrackingRange(8).updateInterval(1).noSave().build(name));
    }

    public IceMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        BLOCKS.register(bus);
        ENTITIES.register(bus);
        EFFECTS.register(bus);
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) e.accept(FRUIT);
        });
        FruitRegistry.register(FruitType.ICE, new IceKit());
    }
}
