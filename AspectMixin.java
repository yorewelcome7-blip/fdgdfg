package school.visuals.mixin;

import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import school.visuals.Config;

/** Aspect ratio: растягивает картинку, как в других пропорциях экрана. */
@Mixin(GameRenderer.class)
public class AspectMixin {
    private static final float[] RATIOS = {4f / 3f, 1.6f, 1f, 21f / 9f};

    @Inject(method = "getProjectionMatrix", at = @At("RETURN"))
    private void schoolvisuals$aspect(float fov, CallbackInfoReturnable<Matrix4f> info) {
        Config config = Config.get();
        if (!config.on("aspect")) return;
        Matrix4f matrix = info.getReturnValue();
        matrix.m00(matrix.m11() / RATIOS[config.opt("aspect.ratio") % RATIOS.length]);
    }
}
