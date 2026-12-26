package sh.fluorine.forceresolution.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.LWJGLException;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sh.fluorine.forceresolution.ResolutionHelper;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Shadow public int displayWidth;
    @Shadow public int displayHeight;
    @Shadow private boolean fullscreen;
    @Shadow public Framebuffer framebufferMc;
    @Shadow public GuiScreen currentScreen;
    @Shadow public EntityRenderer entityRenderer;

    @Shadow protected abstract void updateFramebufferSize();
    @Shadow protected abstract void resize(int width, int height);

    @Inject(method = "createDisplay", at = @At("HEAD"))
    private void onCreateDisplay(CallbackInfo ci) {
        if (ResolutionHelper.isEnabled()) {
            this.displayWidth = ResolutionHelper.getForcedWidth();
            this.displayHeight = ResolutionHelper.getForcedHeight();
        }
    }

    @Inject(method = "checkWindowResize", at = @At("HEAD"), cancellable = true)
    private void onCheckWindowResize(CallbackInfo ci) {
        if (!ResolutionHelper.isEnabled()) {
            return;
        }

        if (!this.fullscreen && Display.wasResized()) {
            int targetW = ResolutionHelper.getForcedWidth();
            int targetH = ResolutionHelper.getForcedHeight();
            if (this.displayWidth != targetW || this.displayHeight != targetH) {
                this.displayWidth = targetW;
                this.displayHeight = targetH;
                this.resize(targetW, targetH);
            }
        }
        ci.cancel();
    }

    @Inject(method = "resize", at = @At("HEAD"), cancellable = true)
    private void onResize(int width, int height, CallbackInfo ci) {
        if (!ResolutionHelper.isEnabled()) {
            return;
        }

        this.displayWidth = ResolutionHelper.getForcedWidth();
        this.displayHeight = ResolutionHelper.getForcedHeight();

        if (this.currentScreen != null) {
            ScaledResolution sr = new ScaledResolution((Minecraft) (Object) this);
            this.currentScreen.onResize((Minecraft) (Object) this, sr.getScaledWidth(), sr.getScaledHeight());
        }

        if (this.framebufferMc != null) {
            this.updateFramebufferSize();
        }
        if (this.entityRenderer != null) {
            this.entityRenderer.updateShaderGroupSize(this.displayWidth, this.displayHeight);
        }

        ci.cancel();
    }

    @Redirect(
        method = "runGameLoop",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/shader/Framebuffer;framebufferRender(II)V"
        )
    )
    private void renderStretchedFramebuffer(Framebuffer fb, int width, int height) {
        int winW = Display.getWidth();
        int winH = Display.getHeight();
        if (winW <= 0 || winH <= 0) return;
    
        fb.unbindFramebuffer();
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        GlStateManager.viewport(0, 0, winW, winH);
        GlStateManager.clearColor(0.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.clear(GL11.GL_COLOR_BUFFER_BIT);
    
        fb.framebufferRender(winW, winH);
    }
    
    @Redirect(
        method = "drawSplashScreen",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/shader/Framebuffer;framebufferRender(II)V"
        )
    )
    private void renderStretchedSplash(Framebuffer fb, int width, int height) {
        fb.framebufferRender(Display.getWidth(), Display.getHeight());  
    }

        
    private int configCheckTicks = 0;
    private int lastWinW = -1;
    private int lastWinH = -1;
    private int settleTicks = -1;
    
    @Inject(method = "runTick", at = @At("HEAD"))
    private void onRunTick(CallbackInfo ci) {
        int w = Display.getWidth();
        int h = Display.getHeight();
        if (w != this.lastWinW || h != this.lastWinH) {
            this.lastWinW = w;
            this.lastWinH = h;
            this.settleTicks = 4;
        }
        if (this.settleTicks > 0) {
            this.settleTicks--;
        } else if (this.settleTicks == 0) {
            this.settleTicks = -1;
            int x = Display.getX();
            int y = Display.getY();
            Display.setLocation(x + 1, y);
            Display.setLocation(x, y);
        }
    
        if (++this.configCheckTicks >= 20) {
            this.configCheckTicks = 0;
            if (ResolutionHelper.checkAndReload()) {
                this.resize(ResolutionHelper.getForcedWidth(), ResolutionHelper.getForcedHeight());
            }
        }
    }
}
