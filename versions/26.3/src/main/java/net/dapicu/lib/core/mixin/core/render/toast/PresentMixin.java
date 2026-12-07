package net.dapicu.lib.core.mixin.core.render.toast;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.device.GpuSurface;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.dapicu.lib.core.render.DLRenderSystem;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
public abstract class PresentMixin {
    @WrapOperation(method = "renderFrame", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/device/GpuSurface;blitFromTexture(Lcom/mojang/renderpearl/api/commands/CommandEncoder;Lcom/mojang/renderpearl/api/textures/GpuTextureView;)V"))
    private void dapiculib$compositeTopBeforePresent(final GpuSurface surface, final CommandEncoder encoder, final GpuTextureView texture, final Operation<Void> original) {
        if (DLRenderSystem.takeDeferredTop()) {
            DLRenderSystem.renderGlassTop();
        }
        original.call(surface, encoder, texture);
    }
}
