package school.visuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;

/** Минималистичное главное меню в общей визуальной системе клиента. */
public class MenuScreen extends ClickScreen {
    public MenuScreen() {
        super("School Visuals");
    }

    @Override
    protected void paint(GuiGraphics g) {
        Config config = Config.get();
        int accent = config.accent, cx = width / 2;
        g.fillGradient(0, 0, width, height, 0xFF090B12, 0xFF151827);
        // Два мягких цветовых пятна вместо дорогой анимированной геометрии.
        Draw.box(g, cx - 190, height / 2 - 115, 380, 230, 34, 0x182D4B83);
        Draw.box(g, cx - 170, height / 2 - 95, 340, 190, 30, 0x102F2858);
        Draw.snow(g, width, height, 34);

        int panelW = Math.min(390, width - 32), panelH = 270;
        int x = cx - panelW / 2, y = (height - panelH) / 2;
        Draw.box(g, x - 1, y - 1, panelW + 2, panelH + 2, 18, Draw.alpha(accent, 75));
        Draw.box(g, x, y, panelW, panelH, 17, 0xE910121B);
        Draw.box(g, x + 2, y + 1, panelW - 4, 2, 2, 0x887FAFFF);
        Draw.box(g, cx - 21, y + 27, 42, 42, 13, 0xFF1D2335);
        Draw.center(g, Draw.LOGO_BIG, cx, y + 34, 0xFFFFFFFF);
        Draw.center(g, "SCHOOL VISUALS", cx, y + 83, 0xFFF0F2FC);
        Draw.center(g, "CLIENT  •  1.21", cx, y + 101, 0xFF858A9D);

        int bw = Math.min(270, panelW - 42), bx = cx - bw / 2, by = y + 128;
        if (button(g, "Одиночная игра", bx, by, bw, true)) minecraft.setScreen(new SelectWorldScreen(this));
        if (button(g, "Сетевая игра", bx, by + 34, bw, false)) minecraft.setScreen(new JoinMultiplayerScreen(this));
        int smallW = (bw - 8) / 2;
        if (button(g, "Визуалы", bx, by + 75, smallW, false)) minecraft.setScreen(new GuiScreen(this));
        if (button(g, "Настройки", bx + smallW + 8, by + 75, smallW, false)) minecraft.setScreen(new OptionsScreen(this, minecraft.options));
        Draw.center(g, "RIGHT SHIFT  ·  CLICKGUI", cx, y + panelH - 17, 0xFF626779);
    }

    private boolean button(GuiGraphics g, String name, int x, int y, int w, boolean main) {
        boolean over = hover(x, y, w, 28);
        int accent = Config.get().accent;
        Draw.box(g, x, y + 2, w, 28, 9, 0x55000000);
        Draw.box(g, x, over ? y - 1 : y, w, 28, 9,
                main ? (over ? 0xFF9BC8FF : 0xFF83B9FF) : over ? 0xFF30364A : 0xFF202431);
        Draw.center(g, name, x + w / 2, (over ? y - 1 : y) + 10,
                main ? 0xFF101522 : 0xFFE7EAF5);
        return click(x, y - 1, w, 30);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
