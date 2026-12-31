package dev.bloxfruits.systems.client;

import dev.bloxfruits.systems.api.FruitKit;
import dev.bloxfruits.systems.api.FruitRegistry;
import dev.bloxfruits.systems.api.Move;
import dev.bloxfruits.systems.data.FruitType;
import dev.bloxfruits.systems.network.Net;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public class FruitHudOverlay implements IGuiOverlay {
    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partial, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        Net.Sync s = ClientData.state;
        if (s == null || mc.options.hideGui || mc.player == null || mc.player.isSpectator()) return;
        Font font = mc.font;

        // Level widget, top left
        g.fill(4, 4, 124, 38, 0x90000000);
        g.drawString(font, "Level " + s.level() + " / " + s.maxLevel(), 8, 7, 0xFFFFFF);
        double ratio = s.level() >= s.maxLevel() ? 1 : Math.min(1.0, s.xp() / (double) Math.max(1, s.xpNeeded()));
        g.fill(8, 18, 120, 22, 0xFF333333);
        g.fill(8, 18, 8 + (int) (112 * ratio), 22, 0xFF55DD55);
        g.drawString(font, "Strength Points: " + s.points(), 8, 26, 0xFFCC55);

        FruitKit kit = FruitRegistry.get(FruitType.byName(s.fruit()));
        if (kit == null) return;
        float scale = Math.min(1f, height / 240f);
        g.pose().pushPose();
        g.pose().scale(scale, scale, 1);
        int w = 124, row = 21, x = (int) (width / scale) - w - 4, y = (int) (height / scale) / 2 - 65;
        String[] keys = new String[5];
        for (int i = 0; i < 5; i++) keys[i] = ClientSetup.KEYS[i].getTranslatedKeyMessage().getString();
        for (int i = 0; i < 5; i++, y += row) {
            Move m = kit.moves()[i];
            int cd = i < s.cooldowns().length ? s.cooldowns()[i] : 0;
            boolean low = s.energy() < m.energy();
            g.fill(x, y, x + w, y + 19, 0x90000000);
            g.renderOutline(x, y, w, 19, cd == 0 && !low ? kit.color() : 0xFF555555);
            g.drawString(font, "[" + keys[i] + "] " + m.name(), x + 4, y + 6, low ? 0x777777 : 0xFFFFFF);
            if (cd > 0) {
                g.fill(x + 1, y + 1, x + 1 + (int) ((w - 2) * (cd / (float) m.cooldown())), y + 18, 0xA0000000);
                String t = String.format("%.1f", cd / 20f);
                g.drawString(font, t, x + w - 4 - font.width(t), y + 6, 0xFFFF55);
            }
        }
        g.fill(x, y + 2, x + w, y + 8, 0xFF222222);
        g.fill(x, y + 2, x + (int) (w * Math.min(1, s.energy() / s.maxEnergy())), y + 8, 0xFF33AAFF);
        g.drawString(font, "Energy " + (int) s.energy() + "/" + (int) s.maxEnergy(), x, y + 10, 0xFFFFFF);
        g.pose().popPose();
    }
}
