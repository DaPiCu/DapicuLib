package net.dapicu.lib.core.mixin.core.render.item;

import net.dapicu.lib.core.render.texture.ItemModels;
import net.minecraft.client.gui.render.GuiItemAtlas;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

// priority > 1000: applies after other libs (e.g. WalksyLib) so the WrapOperation chains with their @Redirect
@Mixin(value = GuiRenderer.class, priority = 1100)
public abstract class GuiItemAtlasMixin {
    @Shadow @Final private GuiRenderState renderState;
    @Shadow private GuiItemAtlas itemAtlas;

    @Inject(method = "prepareItemElements", at = @At("HEAD"))
    private void dapiculib$resizeAtlasForOurItems(final CallbackInfo ci) {
        if (ItemModels.consumeAtlasSlotSizeChanged() && this.itemAtlas != null) {
            this.itemAtlas.close();
            this.itemAtlas = null;
        }
    }

    @ModifyArg(method = "prepareItemElements", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;prepareItemAtlas(Ljava/util/Set;I)Lnet/minecraft/client/gui/render/GuiItemAtlas;"), index = 1)
    private int dapiculib$atlasSlotSize(final int vanillaSlotSize) {
        return Math.max(vanillaSlotSize, ItemModels.demandedAtlasSlotSize());
    }

    @WrapOperation(method = "prepareItemElements", at = @At(value = "INVOKE", target = "Ljava/util/Set;isEmpty()Z"))
    private boolean dapiculib$keepGoingForOurItems(final Set<Object> vanillaIdentities, final Operation<Boolean> original) {
        return original.call(vanillaIdentities) && ItemModels.noFadedQueued();
    }

    @ModifyArg(method = "prepareItemElements", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;prepareItemAtlas(Ljava/util/Set;I)Lnet/minecraft/client/gui/render/GuiItemAtlas;"), index = 0)
    private Set<Object> dapiculib$growAtlasForOurItems(final Set<Object> vanillaIdentities) {
        return ItemModels.withFadedIdentities(vanillaIdentities);
    }

    @Inject(method = "prepareItemElements", at = @At("RETURN"))
    private void dapiculib$flushFadedItems(final CallbackInfo ci) {
        ItemModels.flushFaded(this.itemAtlas, this.renderState);
    }
}
