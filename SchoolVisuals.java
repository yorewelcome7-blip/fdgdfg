package school.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;

public class SchoolVisuals implements ClientModInitializer {
    private static boolean shiftWasDown;
    private static Integer fovBeforeZoom;
    private static boolean hitboxesOn, brightOn;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.screen != null && mc.screen.getClass() == TitleScreen.class) mc.setScreen(new MenuScreen());

            boolean shift = Draw.key(GLFW.GLFW_KEY_RIGHT_SHIFT);
            if (shift && !shiftWasDown) {
                if (mc.screen == null && mc.player != null) mc.setScreen(new GuiScreen(null));
                else if (mc.screen instanceof GuiScreen gui) gui.onClose();
            }
            shiftWasDown = shift;

            Config config = Config.get();
            boolean zoom = config.on("zoom") && mc.screen == null && Draw.key(GLFW.GLFW_KEY_C);
            if (zoom && fovBeforeZoom == null) {
                fovBeforeZoom = mc.options.fov().get();
                mc.options.fov().set(30 + config.opt("zoom.fov") * 10);
            } else if (!zoom && fovBeforeZoom != null) {
                mc.options.fov().set(fovBeforeZoom);
                fovBeforeZoom = null;
            }

            world(mc, config);
            var player = mc.player;
            if (config.on("sprint") && player != null && mc.screen == null && mc.options.keyUp.isDown()
                    && !player.isShiftKeyDown() && !player.isUsingItem() && !player.horizontalCollision
                    && player.getFoodData().getFoodLevel() > 6) {
                player.setSprinting(true);
            }
        });
    }

    private static void world(Minecraft mc, Config config) {
        boolean hitbox = config.on("hitbox") && mc.level != null;
        if (hitbox != hitboxesOn) {
            Compat.hitboxes(mc, hitbox);
            hitboxesOn = hitbox;
        }

        // full bright: ночное зрение только на стороне клиента
        var player = mc.player;
        if (player != null && config.on("fullbright")) {
            var current = player.getEffect(MobEffects.NIGHT_VISION);
            if (current == null || !current.isVisible() && current.getDuration() < 300) {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1200, 0, false, false, false));
                brightOn = true;
            }
        } else if (brightOn && player != null) {
            var current = player.getEffect(MobEffects.NIGHT_VISION);
            if (current != null && !current.isVisible()) player.removeEffect(MobEffects.NIGHT_VISION);
            brightOn = false;
        }

        var level = mc.level;
        if (level != null && config.on("world")) {
            long[] times = {6000, 12500, 18000};
            level.setTimeFromServer(level.getGameTime(), times[config.opt("world.time") % 3], false);
            if (config.opt("world.weather") == 0) {
                level.setRainLevel(0);
                level.setThunderLevel(0);
            }
        }
    }
}
