package dev.bloxfruits.flame;

import dev.bloxfruits.flame.ability.FlameAbilities;
import dev.bloxfruits.flame.block.ScorchedGroundBlock;
import dev.bloxfruits.flame.effect.IgnitedMobEffect;
import dev.bloxfruits.flame.entity.*;
import dev.bloxfruits.flame.item.FlameFruitItem;
import dev.bloxfruits.systems.api.FruitRegistry;
import dev.bloxfruits.systems.data.FruitType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(FlameMod.ID)
public class FlameMod {
    public static final String ID = "flame_fruit_mod";
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ID);

    public static final RegistryObject<Item> FRUIT = ITEMS.register("flame_fruit", FlameFruitItem::new);
    public static final RegistryObject<Block> SCORCHED = BLOCKS.register("scorched_ground", ScorchedGroundBlock::new);
    public static final RegistryObject<MobEffect> IGNITED = EFFECTS.register("ignited", IgnitedMobEffect::new);
    public static final RegistryObject<EntityType<FireBulletEntity>> BULLET = entity("fire_bullet", FireBulletEntity::new, 0.4f);
    public static final RegistryObject<EntityType<FireColumnEntity>> COLUMN = entity("fire_column", FireColumnEntity::new, 1f);
    public static final RegistryObject<EntityType<FlameEmperorEntity>> EMPEROR = entity("flame_emperor", FlameEmperorEntity::new, 2f);

    private static <T extends net.minecraft.world.entity.Entity> RegistryObject<EntityType<T>> entity(
            String name, EntityType.EntityFactory<T> factory, float size) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(factory, MobCategory.MISC)
                .sized(size, size).clientTrackingRange(8).updateInterval(1).noSave().build(name));
    }

    public FlameMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        BLOCKS.register(bus);
        ENTITIES.register(bus);
        EFFECTS.register(bus);
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) e.accept(FRUIT);
        });
        FruitRegistry.register(FruitType.FLAME, new FlameAbilities());
    }
}
