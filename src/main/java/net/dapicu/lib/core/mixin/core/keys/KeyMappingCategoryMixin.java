package net.dapicu.lib.core.mixin.core.keys;

import net.dapicu.lib.core.platform.DLKeys;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyMapping.Category.class)
public abstract class KeyMappingCategoryMixin {
    @Inject(method = "label", at = @At("HEAD"), cancellable = true)
    private void dapiculib$categoryName(final CallbackInfoReturnable<Component> cir) {
        final String name = DLKeys.categoryName((KeyMapping.Category) (Object) this);
        if (name != null) {
            cir.setReturnValue(Component.translatable(name));
        }
    }
}
