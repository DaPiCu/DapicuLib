package net.dapicu.lib.core;

import net.fabricmc.api.ClientModInitializer;

public final class DaPiCuLibEntrypoint implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DaPiCuLib.getInstance().onInitializeClient();
    }
}
