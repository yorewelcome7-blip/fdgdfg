package school.visuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

/** ЛКМ включает функцию, ПКМ открывает её параметры. */
public class GuiScreen extends ClickScreen {
    private record Option(String id, String name, String... values) {}
    private record Module(String id, String name, Option... options) {}

    private static final String[] TABS = {"Visuals", "HUD", "Utilities"};
    private static final Module[][] MODULES = {
        {
            new Module("aspect", "Aspect Ratio", new Option("aspect.ratio", "Пропорции", "4:3", "16:10", "1:1", "21:9")),
            new Module("hitbox", "Custom Hitboxes", new Option("hitbox.color", "Цвет", "Тема", "Белый", "Красный", "Зелёный")),
            new Module("fullbright", "Full Bright"),
            new Module("world", "World Customizer", new Option("world.time", "Время", "День", "Закат", "Ночь"),
                    new Option("world.weather", "Погода", "Ясно", "Как на сервере")),
            new Module("crosshair", "Crosshair", new Option("crosshair.size", "Размер", "Малый", "Средний", "Большой"),
                    new Option("crosshair.color", "Цвет", "Тема", "Белый", "Красный", "Зелёный")),
            new Module("snow", "Snow", new Option("snow.count", "Частицы", "Мало", "Средне", "Много")),
            new Module("tint", "Vignette", new Option("tint.power", "Сила", "Слабая", "Средняя", "Сильная")),
            new Module("watermark", "Watermark"),
        },
        {
            new Module("armor", "Armor HUD", new Option("armor.style", "Прочность", "Проценты", "Числа")),
            new Module("potions", "Potions", new Option("potions.side", "Положение", "Слева", "Справа")),
            new Module("keys", "Keystrokes", new Option("keys.mouse", "Кнопки мыши", "Видны", "Скрыты")),
            new Module("cps", "CPS"),
            new Module("fps", "FPS"),
            new Module("ping", "Ping"),
            new Module("coords", "Coordinates"),
        },
        {
            new Module("sprint", "Auto Sprint"),
            new Module("zoom", "Zoom (C)", new Option("zoom.fov", "Угол обзора", "30", "40", "50")),
        }
    };
    private static final int[] COLORS = {0xFF83B9FF,  0xFFB18AFF, 0xFF70D6C1, 0xFFE9A36B, 0xFFE17F9B, 0xFF9AA8C8};
    private static int tab;
    private Module settings;
    private final Screen parent;

    public GuiScreen(Screen parent) {
        super("School Visuals");
        this.parent = parent;
    }

    @Override
    protected void paint(GuiGraphics g) {
        Config config = Config.get();
        int accent = config.accent;
        g.fill(0, 0, width, height, 0x9906070D);

        int w = Math.min(570, width - 28), h = Math.min(330, height - 28);
        int x = (width - w) / 2, y = (height - h) / 2;
        Draw.box(g, x - 1, y - 1, w + 2, h + 2, 17, Draw.alpha(accent, 75));
        Draw.box(g, x, y, w, h, 16, 0xF7111119);
        // Верхняя грань и мягкий блик в духе референса.
        Draw.box(g, x + 2, y + 1, w - 4, 2, 2, 0x887FAFFF);
        Draw.box(g, x + 12, y + 12, 24, 24, 8, 0xFF171B29);
        Draw.text(g, Draw.LOGO, x + 17, y + 17, 0xFF83B9FF);

        int tx = x + 48;
        for (int i = 0; i < TABS.length; i++) {
            int tw = Draw.width(TABS[i]) + 22;
            boolean selected = tab == i;
            if (selected) Draw.box(g, tx, y + 13, tw, 22, 7, 0xFF252638);
            Draw.text(g, TABS[i], tx + 11, y + 20,
                    selected ? 0xFFF3F4FF : hover(tx, y + 13, tw, 22) ? 0xFFD8D9E5 : 0xFF777987);
            if (click(tx, y + 13, tw, 22)) {
                tab = i;
                settings = null;
            }
            tx += tw + 7;
        }

        int gearX = x + w - 35;
        Draw.box(g, gearX, y + 15, 20, 20, 7, hover(gearX, y + 15, 20, 20) ? 0xFF34364A : 0xFF20212D);
        Draw.center(g, "✦", gearX + 10, y + 21, accent);
        if (click(gearX, y + 15, 20, 20)) {
            int index = 0;
            for (int i = 0; i < COLORS.length; i++) if (COLORS[i] == config.accent) index = i;
            config.accent = COLORS[(index + 1) % COLORS.length];
            config.save();
        }

        Draw.box(g, x + 12, y + 47, w - 24, 1, 1, 0x332D3040);
        if (settings == null) modules(g, config, x, y, w, h);
        else settings(g, config, x, y, w, h);

        Draw.text(g, settings == null ? "ПКМ по функции — параметры" : "Настройки функции",
                x + 14, y + h - 17, 0xFF777987);
        Draw.text(g, "RIGHT SHIFT  ·  CLOSE", x + w - 132, y + h - 17, 0xFF555866);
    }

    private void modules(GuiGraphics g, Config config, int x, int y, int w, int h) {
        Module[] list = MODULES[tab];
        int gap = 12, left = x + 14, top = y + 59;
        int cardW = (w - 40) / 2, cardH = 43, step = 51;
        for (int i = 0; i < list.length; i++) {
            Module module = list[i];
            int col = i % 2, row = i / 2;
            int cx = left + col * (cardW + gap), cy = top + row * step;
            boolean on = config.on(module.id()), over = hover(cx, cy, cardW, cardH);
            Draw.box(g, cx, cy + 2, cardW, cardH, 9, 0x44000000);
            Draw.box(g, cx, cy, cardW, cardH, 9,
                    over ? 0xFF222431 : on ? 0xFF1D202C : 0xFF181A24);
            if (on) Draw.box(g, cx + 1, cy + 1, cardW - 2, 1, 1, Draw.alpha(config.accent, 90));
            Draw.text(g, module.name(), cx + 14, cy + 17, on ? 0xFFF0F1FA : 0xFF9A9CAA);
            if (module.options().length > 0) {
                Draw.text(g, "•••", cx + cardW - 61, cy + 17, 0xFF777B8C);
                if (hover(cx + cardW - 69, cy + 7, 25, 28)) Draw.text(g, "•••", cx + cardW - 61, cy + 17, 0xFFDDE3FF);
            }
            Draw.toggle(g, cx + cardW - 43, cy + 16, on, config.accent);
            if (rightClick(cx, cy, cardW, cardH) ||
                    module.options().length > 0 && click(cx + cardW - 72, cy, 29, cardH)) {
                settings = module;
            } else if (click(cx, cy, cardW, cardH)) {
                config.modules.put(module.id(), !on);
                config.save();
            }
        }
    }

    private void settings(GuiGraphics g, Config config, int x, int y, int w, int h) {
        if (button(g, "←  Назад", x + 14, y + 58, 78, 25)) {
            settings = null;
            return;
        }
        Draw.text(g, settings.name(), x + 108, y + 67, config.accent);
        int row = y + 101;
        if (settings.options().length == 0) {
            Draw.text(g, "Для этой функции дополнительных параметров нет.", x + 18, row + 8, 0xFF999BAA);
        }
        for (Option option : settings.options()) {
            Draw.box(g, x + 14, row, w - 28, 39, 9, 0xFF1A1C26);
            Draw.text(g, option.name(), x + 27, row + 15, 0xFFE5E6EF);
            int value = Math.floorMod(config.opt(option.id()), option.values().length);
            if (button(g, option.values()[value] + "  ›", x + w - 145, row + 7, 116, 25)) {
                config.options.put(option.id(), (value + 1) % option.values().length);
                config.save();
            }
            row += 46;
        }
    }

    private boolean button(GuiGraphics g, String name, int x, int y, int w, int h) {
        boolean over = hover(x, y, w, h);
        Draw.box(g, x, y + 2, w, h, 8, 0x44000000);
        Draw.box(g, x, y, w, h, 8, over ? 0xFF34384B : 0xFF252735);
        Draw.center(g, name, x + w / 2, y + h / 2 - 3, 0xFFE7E9F5);
        return click(x, y, w, h);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
