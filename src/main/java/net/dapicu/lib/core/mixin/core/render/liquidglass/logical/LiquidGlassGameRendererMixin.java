package net.dapicu.lib.core.mixin.core.render.liquidglass.logical;

import net.dapicu.lib.core.render.DLRenderSystem;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.PostChain;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// priority > 1000: applies after other libs (e.g. WalksyLib) so the WrapOperation chains with their @Redirect
@Mixin(value = GameRenderer.class, priority = 1100)
public abstract class LiquidGlassGameRendererMixin {

    @Inject(method = "extract", at = @At("HEAD"))
    private void dapiculib$beginGuiFrame(final DeltaTracker tickCounter, final boolean tick, final CallbackInfo ci) {
        DLRenderSystem.beginFrame();
    }

    @WrapOperation(method = "processBlurEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/PostChain;process(Lcom/mojang/blaze3d/pipeline/RenderTarget;Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;)V"))
    private void dapiculib$blurOnlyForScreens(final PostChain chain, final RenderTarget target, final GraphicsResourceAllocator pool, final Operation<Void> original) {
        if (DLRenderSystem.glassUniforms().wantsVanillaBlur()) {
            original.call(chain, target, pool);
        }
    }

    @Inject(method = "processBlurEffect", at = @At("RETURN"))
    private void dapiculib$renderLiquidGlass(final CallbackInfo ci) {
        DLRenderSystem.renderGlass();
    }
}
