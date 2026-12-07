package net.dapicu.lib.core.network;

@FunctionalInterface
public interface ServerOptOutResponse {
    void respond(boolean disabled);
}
