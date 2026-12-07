package net.dapicu.lib.core.integration;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.dapicu.lib.api.DaPiCuLibApi;
import net.dapicu.lib.api.config.Config;
import net.dapicu.lib.core.gui.DaPiCuLibPanelScreen;
import net.fabricmc.loader.api.FabricLoader;

import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public final class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new DaPiCuLibPanelScreen(parent, "DaPiCuLib").openOnAllMods();
    }

    @Override
    public Map<String, ConfigScreenFactory<?>> getProvidedConfigScreenFactories() {
        return FabricLoader.getInstance().getEntrypointContainers("dapiculib", DaPiCuLibApi.class).stream().map(c -> {
            final Config config = c.getEntrypoint().getConfig();
            if (config == null) {
                return null;
            }
            final String id = c.getProvider().getMetadata().getId();
            final String name = c.getProvider().getMetadata().getName();
            return Map.entry(id, (ConfigScreenFactory<?>) parent -> new DaPiCuLibPanelScreen(parent, name).preselect(id));
        }).filter(Objects::nonNull).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}
