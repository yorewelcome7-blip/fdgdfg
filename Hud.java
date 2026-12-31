package school.visuals;

import java.util.ArrayDeque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public final class Hud {
    private static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
    private static boolean wasDown;

    public static void draw(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        Config config = Config.get();
        if (mc.player == null || mc.options.hideGui) return;
        int width = g.guiWidth(), height = g.guiHeight(), accent = config.accent;

        long now = System.currentTimeMillis();
        boolean down = mc.screen == null && Draw.mouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
        if (down && !wasDown) CLICKS.add(now);
        wasDown = down;
        while (!CLICKS.isEmpty() && now - CLICKS.peek() > 1000) CLICKS.poll();

        if (config.on("tint")) {
            for (int i = 0; i < 24; i++) {
                int c = Draw.alpha(accent, (24 - i) * (1 + config.opt("tint.power")));
                g.fill(0, i, width, i + 1, c);
                g.fill(0, height - i - 1, width, height - i, c);
            }
        }
        if (config.on("snow")) Draw.snow(g, width, height, new int[] {25, 45, 80}[config.opt("snow.count") % 3]);
        if (config.on("crosshair") && mc.options.getCameraType().isFirstPerson()) {
            int x = width / 2, y = height / 2;
            int len = 3 + config.opt("crosshair.size") * 2, color = config.color("crosshair.color");
            g.fill(x - 2 - len, y, x - 2, y + 1, color);
            g.fill(x + 3, y, x + 3 + len, y + 1, color);
            g.fill(x, y - 2 - len, x + 1, y - 2, color);
            g.fill(x, y + 3, x + 1, y + 3 + len, color);
        }

        int y = 6;
        if (config.on("watermark")) y = watermark(g, mc.getUser().getName(), y, accent);
        if (config.on("fps")) y = line(g, "FPS " + mc.getFps(), y, 0xFFFFFFFF);
        if (config.on("cps")) y = line(g, "CPS " + CLICKS.size(), y, 0xFFFFFFFF);
        if (config.on("ping") && mc.getConnection() != null) {
            var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) y = line(g, "Пинг " + info.getLatency(), y, 0xFFFFFFFF);
        }
        if (config.on("coords")) {
            y = line(g, "XYZ " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ(), y, 0xFFFFFFFF);
        }

        if (config.on("keys")) {
            int x = 6, top = y + 2;
            key(g, "W", x + 20, top, 18, mc.options.keyUp.isDown());
            key(g, "A", x, top + 20, 18, mc.options.keyLeft.isDown());
            key(g, "S", x + 20, top + 20, 18, mc.options.keyDown.isDown());
            key(g, "D", x + 40, top + 20, 18, mc.options.keyRight.isDown());
            if (config.opt("keys.mouse") == 0) {
                key(g, "ЛКМ", x, top + 40, 28, down);
                key(g, "ПКМ", x + 30, top + 40, 28, mc.screen == null && Draw.mouse(GLFW.GLFW_MOUSE_BUTTON_RIGHT));
            }
        }

        if (config.on("potions")) potions(g, mc, config, width, height);

        if (config.on("armor")) {
            int row = height - 100;
            for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack item = mc.player.getItemBySlot(slot);
                if (!item.isEmpty()) {
                    Draw.box(g, width - 66, row, 60, 19, 6, 0xB0141318);
                    g.renderItem(item, width - 64, row + 1);
                    if (item.isDamageableItem()) {
                        int max = item.getMaxDamage(), have = max - item.getDamageValue(), left = have * 100 / max;
                        String label = config.opt("armor.style") == 0 ? left + "%" : String.valueOf(have);
                        Draw.text(g, label, width - 44, row + 5, left < 20 ? 0xFFFF5566 : 0xFFF4F0E6);
                    }
                }
                row += 21;
            }
        }
    }

    private static void potions(GuiGraphics g, Minecraft mc, Config config, int width, int height) {
        int x = config.opt("potions.side") == 0 ? 6 : width - 116;
        int y = height / 2 - 20;
        for (MobEffectInstance effect : mc.player.getActiveEffects()) {
            // ночное зрение от full bright не показываем
            if (config.on("fullbright") && effect.getEffect().equals(MobEffects.NIGHT_VISION) && !effect.isVisible()) continue;
            Draw.box(g, x, y, 110, 24, 7, 0xB0141318);
            Compat.effectIcon(g, effect.getEffect(), x + 4, y + 3, 18);
            String name = effect.getEffect().value().getDisplayName().getString();
            if (effect.getAmplifier() > 0) name += " " + (effect.getAmplifier() + 1);
            while (Draw.width(name) > 80) name = name.substring(0, name.length() - 1);
            int seconds = effect.getDuration() / 20;
            String time = effect.isInfiniteDuration() ? "∞"
                    : (seconds / 60) + ":" + (seconds % 60 < 10 ? "0" : "") + (seconds % 60);
            Draw.text(g, name, x + 26, y + 3, 0xFFF4F0E6);
            Draw.text(g, time, x + 26, y + 13, config.accent);
            y += 27;
        }
    }

    /** Иконка клиента, название и ник игрока в одной плашке. */
    private static int watermark(GuiGraphics g, String nick, int y, int accent) {
        String title = "SchoolVisuals";
        int titleWidth = Draw.width(title);
        int nickWidth = Draw.width(nick);
        int total = titleWidth + nickWidth + 58;
        Draw.box(g, 6, y + 2, total, 23, 8, 0x55000000);
        Draw.box(g, 6, y, total, 23, 8, 0xD910121B);
        Draw.box(g, 7, y + 1, total - 2, 1, 1, Draw.alpha(accent, 150));
        Draw.text(g, Draw.LOGO, 11, y + 4, 0xFFFFFFFF);
        Draw.text(g, title, 31, y + 7, accent);
        int divider = 37 + titleWidth;
        g.fill(divider, y + 6, divider + 1, y + 17, 0x667F8497);
        Draw.text(g, nick, divider + 7, y + 7, 0xFFF0F1F7);
        return y + 28;
    }

    private static int line(GuiGraphics g, String text, int y, int color) {
        Draw.box(g, 6, y, Draw.width(text) + 12, 14, 5, 0xB0141318);
        Draw.text(g, text, 12, y + 3, color);
        return y + 16;
    }

    private static void key(GuiGraphics g, String name, int x, int y, int width, boolean pressed) {
        Draw.box(g, x, y, width, 18, 5, pressed ? Config.get().accent : 0xB0141318);
        Draw.center(g, name, x + width / 2, y + 5, pressed ? 0xFF15120C : 0xFFFFFFFF);
    }
}
