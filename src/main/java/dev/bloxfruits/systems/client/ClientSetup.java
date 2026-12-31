package dev.bloxfruits.systems.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.bloxfruits.systems.BloxSystems;
import dev.bloxfruits.systems.network.Net;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

public final class ClientSetup {
    public static final KeyMapping[] KEYS = {
            key("z", GLFW.GLFW_KEY_Z), key("x", GLFW.GLFW_KEY_X), key("c", GLFW.GLFW_KEY_C),
            key("v", GLFW.GLFW_KEY_V), key("f", GLFW.GLFW_KEY_F)};

    private static KeyMapping key(String id, int code) {
        return new KeyMapping("key.bloxfruits." + id, InputConstants.Type.KEYSYM, code, "key.categories.bloxfruits");
    }

    private static boolean hasFruit() {
        return ClientData.state != null && !ClientData.state.fruit().equals("NONE");
    }

    @Mod.EventBusSubscriber(modid = BloxSystems.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModBus {
        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent e) {
            for (KeyMapping k : KEYS) e.register(k);
        }

        @SubscribeEvent
        public static void overlays(RegisterGuiOverlaysEvent e) {
            e.registerAboveAll("fruit_hud", new FruitHudOverlay());
        }
    }

    @Mod.EventBusSubscriber(modid = BloxSystems.ID, value = Dist.CLIENT)
    public static final class ForgeBus {
        // Raw key events, because vanilla also uses F, C and X
        @SubscribeEvent
        public static void input(InputEvent.Key e) {
            Minecraft mc = Minecraft.getInstance();
            if (e.getAction() != GLFW.GLFW_PRESS || mc.screen != null || mc.player == null || !hasFruit()) return;
            for (int i = 0; i < KEYS.length; i++)
                if (KEYS[i].matches(e.getKey(), e.getScanCode())) Net.sendCast(i);
        }

        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent e) {
            Minecraft mc = Minecraft.getInstance();
            if (e.phase != TickEvent.Phase.START || mc.player == null || !hasFruit()) return;
            if (mc.options.keySwapOffhand.getKey().equals(KEYS[4].getKey()))
                while (mc.options.keySwapOffhand.consumeClick()) { /* F belongs to the fruit */ }
        }

        @SubscribeEvent
        public static void logout(ClientPlayerNetworkEvent.LoggingOut e) {
            ClientData.state = null;
        }
    }
}
