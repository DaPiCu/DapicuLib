package net.dapicu.lib.core.mixin.core.render.liquidglass.client;

import net.dapicu.lib.core.render.GuiContext;
import net.dapicu.lib.core.render.DLRenderSystem;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class ScreenRenderMixin {
    @Inject(method = "extractBlurredBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", at = @At("HEAD"), cancellable = true)
    private void dapiculib$takeOverBlur(final GuiGraphicsExtractor context, final CallbackInfo ci) {
        DLRenderSystem.glassUniforms().requestScreenBlur(GuiContext.graphics(context));
        ci.cancel();
    }
}
