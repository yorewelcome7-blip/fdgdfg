package school.visuals.mixin;

import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import school.visuals.Config;

@Mixin(EntityRenderDispatcher.class)
public class HitboxMixin {
    private static final String BOX = "Lnet/minecraft/client/renderer/ShapeRenderer;renderLineBox(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/world/phys/AABB;FFFF)V";

    private static float channel(float old, int shift) {
        Config config = Config.get();
        return config.on("hitbox") ? (config.color("hitbox.color") >> shift & 255) / 255f : old;
    }

    @ModifyArg(method = "renderHitbox", at = @At(value = "INVOKE", target = BOX), index = 3, require = 0)
    private static float schoolvisuals$red(float old) {
        return channel(old, 16);
    }

    @ModifyArg(method = "renderHitbox", at = @At(value = "INVOKE", target = BOX), index = 4, require = 0)
    private static float schoolvisuals$green(float old) {
        return channel(old, 8);
    }

    @ModifyArg(method = "renderHitbox", at = @At(value = "INVOKE", target = BOX), index = 5, require = 0)
    private static float schoolvisuals$blue(float old) {
        return channel(old, 0);
    }
}
