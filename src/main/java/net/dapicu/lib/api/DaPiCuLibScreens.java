package net.dapicu.lib.api;

import net.dapicu.lib.core.gui.DaPiCuLibPanelScreen;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.Nullable;

/** Public entry points for opening the DaPiCuLib panel from a mod (e.g. from a key binding). */
public final class DaPiCuLibScreens {
    private DaPiCuLibScreens() {
    }

    /** Creates the liquid-glass panel with the given mod's page selected. */
    public static Screen forMod(@Nullable final Screen parent, final String modId) {
        final String name = FabricLoader.getInstance().getModContainer(modId)
            .map(c -> c.getMetadata().getName())
            .orElse(modId);
        return new DaPiCuLibPanelScreen(parent, name).preselect(modId);
    }

    /** Creates the liquid-glass panel showing all mods. */
    public static Screen allMods(@Nullable final Screen parent) {
        return new DaPiCuLibPanelScreen(parent, "DaPiCuLib").openOnAllMods();
    }
}
