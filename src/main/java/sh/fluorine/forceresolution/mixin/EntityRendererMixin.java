package sh.fluorine.forceresolution.mixin;

import net.minecraft.client.renderer.EntityRenderer;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import sh.fluorine.forceresolution.ResolutionHelper;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {

    @Redirect(
        method = "updateCameraAndRender",
        at = @At(
            value = "INVOKE",
            target = "Lorg/lwjgl/input/Mouse;getX()I",
            remap = false
        )
    )
    private int redirectGetX() {
        return ResolutionHelper.remapMouseX(Mouse.getX());
    }

    @Redirect(
        method = "updateCameraAndRender",
        at = @At(
            value = "INVOKE",
            target = "Lorg/lwjgl/input/Mouse;getY()I",
            remap = false
        )
    )
    private int redirectGetY() {
        return ResolutionHelper.remapMouseY(Mouse.getY());
    }
}
