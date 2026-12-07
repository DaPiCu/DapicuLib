package net.dapicu.lib.core.mixin.core.render.preview;

import net.dapicu.lib.core.DaPiCuLib;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.dapicu.lib.core.render.gpu.DLTexture;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PictureInPictureRenderer.class)
public abstract class PictureInPictureCaptureMixin {
    @Shadow
    private GpuTextureView textureView;

    @Inject(method = "blitTexture", at = @At("HEAD"), cancellable = true)
    private void dapiculib$capturePreviewEntity(final PictureInPictureRenderState state, final GuiRenderState guiRenderState, final CallbackInfo ci) {
        if (this.textureView != null && DaPiCuLib.getInstance().getPreviewEntities().capture(state, DLTexture.wrap(this.textureView, RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST)))) {
            ci.cancel();
        }
    }
}
