package dev.bloxfruits.flame.client;

import dev.bloxfruits.flame.FlameMod;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = FlameMod.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class FlameClient {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(FlameMod.BULLET.get(), NoopRenderer::new);
        e.registerEntityRenderer(FlameMod.COLUMN.get(), NoopRenderer::new);
        e.registerEntityRenderer(FlameMod.EMPEROR.get(), NoopRenderer::new);
    }
}
