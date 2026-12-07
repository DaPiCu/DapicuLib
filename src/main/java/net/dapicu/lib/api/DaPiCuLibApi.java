package net.dapicu.lib.api;

import net.dapicu.lib.api.config.Config;

public interface DaPiCuLibApi extends DaPiCuLibConfig {

    default Config getConfig() {
        return this.getOrCreateConfig();
    }
}
