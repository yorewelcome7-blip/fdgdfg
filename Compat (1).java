package school.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

public final class Compat {
    public static void push(GuiGraphics g, float scale) {
        g.pose().pushMatrix();
        g.pose().scale(scale, scale);
    }

    public static void pop(GuiGraphics g) {
        g.pose().popMatrix();
    }

    public static void effectIcon(GuiGraphics g, Holder<MobEffect> effect, int x, int y, int size) {
        g.blitSprite(RenderPipelines.GUI_TEXTURED, Gui.getMobEffectSprite(effect), x, y, size, size);
    }

    public static void hitboxes(Minecraft mc, boolean on) {
        mc.debugEntries.setStatus(DebugScreenEntries.ENTITY_HITBOXES,
                on ? DebugScreenEntryStatus.ALWAYS_ON : DebugScreenEntryStatus.NEVER);
    }
}
