package school.visuals.mixin;

import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import school.visuals.Config;

@Mixin(EntityHitboxDebugRenderer.class)
public class HitboxMixin {
    @ModifyArg(method = "showHitboxes",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/gizmos/GizmoStyle;stroke(I)Lnet/minecraft/gizmos/GizmoStyle;"),
            index = 0, require = 0)
    private int schoolvisuals$color(int old) {
        Config config = Config.get();
        return config.on("hitbox") ? config.color("hitbox.color") : old;
    }
}
