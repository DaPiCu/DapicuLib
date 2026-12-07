package net.dapicu.lib.api.event.impl;

import net.dapicu.lib.api.event.Cancellable;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;

@FunctionalInterface
public interface MainThreadPacketEvent {
    void receive(Packet<?> packet, PacketListener listener, Cancellable cancellable);
}
