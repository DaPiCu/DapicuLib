package net.dapicu.lib.api;

import net.dapicu.lib.api.config.Config;
import net.dapicu.lib.core.config.ConfigRegistry;

public interface DaPiCuLibConfig {

    Config define();

    default Config getOrCreateConfig()   {
        return ConfigRegistry.getOrCreate(this);
    }
}
