package net.dapicu.lib.core.mixin.events;

import net.dapicu.lib.core.render.GuiContext;

import net.dapicu.lib.core.DaPiCuLib;
import net.dapicu.lib.api.event.DaPiCuLibEvents;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {
    @Shadow
    private boolean isHidden;

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void onExtractRenderState(final GuiGraphicsExtractor graphics, final DeltaTracker deltaTracker, final CallbackInfo ci) {
        if (this.isHidden) {
            dapiculib$renderHud(graphics, deltaTracker);
        }
    }

    @Inject(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractCameraOverlays(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V", shift = At.Shift.AFTER))
    private void afterCameraOverlays(final GuiGraphicsExtractor graphics, final DeltaTracker deltaTracker, final CallbackInfo ci) {
        dapiculib$renderHud(graphics, deltaTracker);
    }

    @Unique
    private static void dapiculib$renderHud(final GuiGraphicsExtractor graphics, final DeltaTracker deltaTracker) {
        DaPiCuLibEvents.RENDER_HUD.invoker().render(GuiContext.graphics(graphics), deltaTracker);
        DaPiCuLib.getInstance().getHudSpaces().renderAll(GuiContext.graphics(graphics));
    }
}
