package school.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

public final class Draw {
    public static final String LOGO_BIG = "\uE000", LOGO = "\uE001";

    public static boolean key(int key) {
        return GLFW.glfwGetKey(GLFW.glfwGetCurrentContext(), key) == GLFW.GLFW_PRESS;
    }

    public static boolean mouse(int button) {
        return GLFW.glfwGetMouseButton(GLFW.glfwGetCurrentContext(), button) == GLFW.GLFW_PRESS;
    }

    public static int alpha(int color, int alpha) {
        return (color & 0xFFFFFF) | (alpha << 24);
    }

    private static int scale() {
        return (int) Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
    }

    /** Гладкое скругление: рисуем в настоящих пикселях экрана со сглаженным краем. */
    public static void box(GuiGraphics g, int x, int y, int w, int h, int radius, int color) {
        int s = scale();
        int left = x * s, top = y * s, width = w * s, height = h * s;
        int r = Math.min(radius * s, Math.min(width, height) / 2);
        int a = color >>> 24;
        Compat.push(g, 1f / s);
        g.fill(left, top + r, left + width, top + height - r, color);
        for (int row = 0; row < r; row++) {
            double dy = r - row - 0.5;
            double edge = r - Math.sqrt(r * r - dy * dy);
            int full = (int) Math.ceil(edge);
            int soft = alpha(color, (int) (a * (full - edge)));
            for (int line : new int[] {top + row, top + height - 1 - row}) {
                g.fill(left + full, line, left + width - full, line + 1, color);
                if (full > 0 && (soft >>> 24) > 3) {
                    g.fill(left + full - 1, line, left + full, line + 1, soft);
                    g.fill(left + width - full, line, left + width - full + 1, line + 1, soft);
                }
            }
        }
        Compat.pop(g);
    }

    public static void text(GuiGraphics g, String text, int x, int y, int color) {
        g.drawString(Minecraft.getInstance().font, text, x, y, color, false);
    }

    public static int width(String text) {
        return Minecraft.getInstance().font.width(text);
    }

    public static void center(GuiGraphics g, String text, int x, int y, int color) {
        text(g, text, x - width(text) / 2, y, color);
    }

    /** Переключатель-таблетка. */
    public static void toggle(GuiGraphics g, int x, int y, boolean on, int accent) {
        box(g, x, y, 20, 11, 6, on ? accent : 0xFF35323D);
        box(g, on ? x + 10 : x + 1, y + 1, 9, 9, 5, on ? 0xFF17141A : 0xFF8F8A99);
    }

    /** Лёгкие частицы: фиксированное число простых примитивов на кадр. */
    public static void snow(GuiGraphics g, int width, int height, int count) {
        if (width <= 0 || height <= 0) return;
        double time = System.currentTimeMillis() / 1000.0;
        for (int i = 0; i < count; i++) {
            double phase = i * 17.731;
            int x = Math.floorMod((int) (i * 97 + Math.sin(time * 0.45 + phase) * 9), width);
            int y = Math.floorMod((int) (i * 53 + time * (10 + i % 9) * 2.0), height);
            int color = alpha(0xFFDCEBFF, 65 + (i * 13) % 95);
            g.fill(x, y, x + 2, y + 2, color);
        }
    }

}
