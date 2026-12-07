package net.dapicu.lib.core.mixin.events;

import net.dapicu.lib.core.DaPiCuLib;
import net.dapicu.lib.api.event.DaPiCuLibEvents;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
    @Inject(method = "keyPress", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/FramerateLimitTracker;onInputReceived()V"))
    public void onKey(final long handle, final int action, final KeyEvent event, final CallbackInfo ci) {
        DaPiCuLib.getInstance().onKeyInput(event.key(), action, event.scancode());
        DaPiCuLibEvents.KEY_INPUT.invoker().key(event.key(), action, event.scancode(), event.modifiers());
    }
}
