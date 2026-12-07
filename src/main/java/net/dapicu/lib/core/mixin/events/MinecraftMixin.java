package net.dapicu.lib.core.mixin.events;

import net.dapicu.lib.core.DaPiCuLib;
import net.dapicu.lib.api.event.DaPiCuLibEvents;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "onResourceLoadFinished", at = @At("TAIL"))
    private void dapiculib$onClientReady(final CallbackInfo ci) {
        DaPiCuLib.getInstance().onClientReady();
        DaPiCuLibEvents.CLIENT_READY.invoker().ready(Minecraft.class.cast(this));
    }

    @Inject(method = "tick", at = @At("HEAD"))
    public void onStartTick(final CallbackInfo ci) {
        DaPiCuLibEvents.START_CLIENT_TICK.invoker().tick(Minecraft.class.cast(this));
    }

    @Inject(method = "tick", at = @At("TAIL"))
    public void onEndTick(final CallbackInfo ci) {
        final Minecraft minecraft = Minecraft.class.cast(this);
        DaPiCuLib.getInstance().onClientTickEnd(minecraft);
        DaPiCuLibEvents.END_CLIENT_TICK.invoker().tick(minecraft);
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void dapiculib$onClientStopping(final CallbackInfo ci) {
        DaPiCuLib.getInstance().onClientStopping();
    }
}
