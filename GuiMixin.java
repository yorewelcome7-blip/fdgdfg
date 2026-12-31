package school.visuals.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import school.visuals.Config;
import school.visuals.Hud;

@Mixin(Gui.class)
public class GuiMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void schoolvisuals$hud(GuiGraphics g, DeltaTracker delta, CallbackInfo info) {
        Hud.draw(g);
    }

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void schoolvisuals$crosshair(GuiGraphics g, DeltaTracker delta, CallbackInfo info) {
        if (Config.get().on("crosshair")) info.cancel();
    }
}
