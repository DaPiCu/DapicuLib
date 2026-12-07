package net.dapicu.lib.core;

import net.dapicu.lib.core.platform.compat.NeoForgeBootstrap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(value = "dapiculib", dist = Dist.CLIENT)
public final class DaPiCuLibNeoForge {
    public DaPiCuLibNeoForge(final IEventBus modBus, final ModContainer container) {
        NeoForgeBootstrap.install(modBus);
    }
}
