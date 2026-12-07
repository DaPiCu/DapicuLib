package net.dapicu.lib.core.network;

import net.dapicu.lib.core.DaPiCuLib;
import net.dapicu.lib.core.platform.DLNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class ServerControlNetworking {
    private final ServerOptOuts optOuts;
    private boolean helloSent;
    private boolean warnedUnreadable;

    public ServerControlNetworking(final ServerOptOuts optOuts) {
        this.optOuts = optOuts;
    }

    public void register() {
        if (!this.optOuts.any()) {
            return;
        }
        DLNetworking.registerClientbound(ServerControlPayload.TYPE, ServerControlPayload.CODEC);
        DLNetworking.registerServerbound(ServerHelloPayload.TYPE, ServerHelloPayload.CODEC);
        ClientPlayNetworking.registerGlobalReceiver(ServerControlPayload.TYPE, this::receive);
    }

    public void tick() {
        this.optOuts.tick();
    }

    public void onJoinedServer() {
        this.reset();
    }

    public void onLeftServer() {
        this.reset();
    }

    private void receive(final ServerControlPayload payload, final ClientPlayNetworking.Context context) {
        if (!this.helloSent) {
            this.helloSent = true;
            context.responseSender().sendPacket(this.optOuts.hello());
        }
        if (!payload.readable()) {
            if (!this.warnedUnreadable) {
                this.warnedUnreadable = true;
                DaPiCuLib.getLogger().warn("The server sent a dapiculib:control message this version cannot " + "read (newer protocol, or malformed)");
            }
            return;
        }
        this.optOuts.apply(payload);
    }

    private void reset() {
        this.helloSent = false;
        this.warnedUnreadable = false;
        this.optOuts.reset();
    }
}
