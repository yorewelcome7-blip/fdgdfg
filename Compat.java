package school.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

public final class Compat {
    public static void push(GuiGraphics g, float scale) {
        g.pose().pushPose();
        g.pose().scale(scale, scale, 1);
    }

    public static void pop(GuiGraphics g) {
        g.pose().popPose();
    }

    public static void effectIcon(GuiGraphics g, Holder<MobEffect> effect, int x, int y, int size) {
        g.blitSprite(RenderType::guiTextured, Minecraft.getInstance().getMobEffectTextures().get(effect), x, y, size, size);
    }

    public static void hitboxes(Minecraft mc, boolean on) {
        mc.getEntityRenderDispatcher().setRenderHitBoxes(on);
    }
}
