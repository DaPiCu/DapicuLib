package net.dapicu.lib.core.mixin.core.render.blur;

import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla throws "Can only blur once per frame" when a second blur is requested in the same frame.
 * With several glass/blur mods installed (e.g. DaPiCuLib + WalksyLib in Mod Menu) that crashes the
 * game. A second request is now ignored instead: the screen is already blurred, so nothing is lost.
 */
@Mixin(GuiRenderState.class)
public abstract class GuiRenderStateBlurOnceMixin {
    @Shadow private int firstStratumAfterBlur;

    @Inject(method = "blurBeforeThisStratum", at = @At("HEAD"), cancellable = true)
    private void dapiculib$ignoreSecondBlur(final CallbackInfo ci) {
        if (this.firstStratumAfterBlur != Integer.MAX_VALUE) {
            ci.cancel();
        }
    }
}
