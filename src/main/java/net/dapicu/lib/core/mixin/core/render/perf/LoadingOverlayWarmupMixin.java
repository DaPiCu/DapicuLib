package net.dapicu.lib.core.mixin.core.render.perf;

import net.dapicu.lib.core.DaPiCuLib;
import net.dapicu.lib.core.render.GuiContext;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayWarmupMixin {
    @Shadow
    private long fadeOutStart;

    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V", at = @At("RETURN"))
    private void dapiculib$warmPanel(final GuiGraphicsExtractor context, final int mouseX, final int mouseY, final float delta, final CallbackInfo ci) {
        if (this.fadeOutStart != -1L) {
            this.fadeOutStart += DaPiCuLib.getInstance().getPanelWarmup().onLoadingFinished(GuiContext.graphics(context));
        }
    }
}
