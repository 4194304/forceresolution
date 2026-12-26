package sh.fluorine.forceresolution.mixin;

import net.minecraft.client.gui.GuiOverlayDebug;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sh.fluorine.forceresolution.ResolutionHelper;

import java.util.List;

@Mixin(GuiOverlayDebug.class)
public class GuiOverlayDebugMixin {

    @Inject(method = "getDebugInfoRight", at = @At("RETURN"))
    private void onGetDebugInfoRight(CallbackInfoReturnable<List<String>> cir) {
        if (!ResolutionHelper.isEnabled()) return;
        List<String> list = cir.getReturnValue();
        if (list == null) return;

        String line = String.format(
            "Rendered resolution: %dx%d",
            ResolutionHelper.getForcedWidth(),
            ResolutionHelper.getForcedHeight()
        );

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i) != null && list.get(i).startsWith("Display:")) {
                list.add(i + 1, line);
                return;
            }
        }
        
        list.add(line);
    }
}
