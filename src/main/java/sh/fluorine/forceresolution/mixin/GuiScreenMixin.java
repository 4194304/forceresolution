package sh.fluorine.forceresolution.mixin;

import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import sh.fluorine.forceresolution.ResolutionHelper;

@Mixin(GuiScreen.class)
public class GuiScreenMixin {

    @Redirect(
        method = "handleMouseInput",
        at = @At(
            value = "INVOKE",
            target = "Lorg/lwjgl/input/Mouse;getEventX()I",
            remap = false
        )
    )
    private int redirectGetEventX() {
        return ResolutionHelper.remapMouseX(Mouse.getEventX());
    }

    @Redirect(
        method = "handleMouseInput",
        at = @At(
            value = "INVOKE",
            target = "Lorg/lwjgl/input/Mouse;getEventY()I",
            remap = false
        )
    )
    private int redirectGetEventY() {
        return ResolutionHelper.remapMouseY(Mouse.getEventY());
    }
}
