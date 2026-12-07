package net.dapicu.lib.core.mixin.core.render.toast;

import net.dapicu.lib.core.render.DLRenderSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.vulkanmod.vulkan.Renderer", remap = false)
public abstract class VulkanModPresentMixin {
    @Inject(method = "endFrame", at = @At(value = "INVOKE", target = "Lnet/vulkanmod/vulkan/pass/MainPass;end(Lorg/lwjgl/vulkan/VkCommandBuffer;)V"), require = 0, remap = false)
    private void dapiculib$compositeTopBeforeMainPassEnds(final CallbackInfo ci) {
        if (DLRenderSystem.takeDeferredTopAtFrameEnd()) {
            DLRenderSystem.renderGlassTop();
        }
    }
}
