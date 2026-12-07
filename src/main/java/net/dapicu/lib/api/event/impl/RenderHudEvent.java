package net.dapicu.lib.api.event.impl;

import net.dapicu.lib.core.render.DLGraphics2D;
import net.minecraft.client.DeltaTracker;

@FunctionalInterface
public interface RenderHudEvent {
    void render(DLGraphics2D graphics, DeltaTracker deltaTracker);
}
