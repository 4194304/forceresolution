package sh.fluorine.forceresolution.mixin;

import net.minecraft.client.LoadingScreenRenderer;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LoadingScreenRenderer.class)
public class LoadingScreenRendererMixin {

    @Redirect(
        method = "setLoadingProgress",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/shader/Framebuffer;framebufferRender(II)V"
        )
    )
    private void renderStretchedLoadingScreen(Framebuffer fb, int width, int height) {
        fb.framebufferRender(Display.getWidth(), Display.getHeight());
    }
}
