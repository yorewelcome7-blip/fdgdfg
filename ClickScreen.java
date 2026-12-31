package school.visuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Экран, где клики читаются напрямую из GLFW: так код одинаков для 1.21.4 и 1.21.11. */
public abstract class ClickScreen extends Screen {
    private boolean wasDown = true;
    private boolean clicked;
    private boolean rightWasDown = true;
    private boolean rightClicked;
    private int mx, my;

    protected ClickScreen(String title) {
        super(Component.literal(title));
    }

    protected abstract void paint(GuiGraphics g);

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        boolean down = Draw.mouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
        clicked = down && !wasDown;
        wasDown = down;
        boolean right = Draw.mouse(GLFW.GLFW_MOUSE_BUTTON_RIGHT);
        rightClicked = right && !rightWasDown;
        rightWasDown = right;
        mx = mouseX;
        my = mouseY;
        paint(g);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
    }

    protected boolean hover(int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    /** true ровно один раз на клик внутри области. */
    protected boolean click(int x, int y, int w, int h) {
        if (!clicked || !hover(x, y, w, h)) return false;
        clicked = false;
        return true;
    }

    protected boolean rightClick(int x, int y, int w, int h) {
        if (!rightClicked || !hover(x, y, w, h)) return false;
        rightClicked = false;
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
