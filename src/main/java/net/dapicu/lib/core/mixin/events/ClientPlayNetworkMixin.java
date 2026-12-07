package net.dapicu.lib.core.mixin.events;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.dapicu.lib.api.event.Cancellable;
import net.dapicu.lib.api.event.DaPiCuLibEvents;
import net.dapicu.lib.core.DaPiCuLib;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPlayNetworkMixin {
    @Inject(method = "handleLogin", at = @At("TAIL"))
    private void dapiculib$onJoinedServer(final ClientboundLoginPacket packet, final CallbackInfo ci) {
        DaPiCuLibEvents.CLIENT_JOIN_SERVER.invoker().join(packet);
        DaPiCuLib.getInstance().onJoinedServer();
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void dapiculib$onLeftServer(final CallbackInfo ci) {
        DaPiCuLibEvents.CLIENT_LEFT_SERVER.invoker().leave();
        Minecraft.getInstance().execute(() -> DaPiCuLib.getInstance().onLeftServer());
    }

    @WrapOperation(method = "handleBundlePacket", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/Packet;handle(Lnet/minecraft/network/PacketListener;)V"))
    private void dapiculib$onBundledPacket(final Packet<?> packet, final PacketListener listener, final Operation<Void> original) {
        final Cancellable cancellable = new Cancellable();
        DaPiCuLibEvents.START_RECEIVE_PACKET_MAIN.invoker().receive(packet, listener, cancellable);
        if (cancellable.isCancelled()) {
            return;
        }
        original.call(packet, listener);
        DaPiCuLibEvents.END_RECEIVE_PACKET_MAIN.invoker().receive(packet, listener, new Cancellable());
    }
}
