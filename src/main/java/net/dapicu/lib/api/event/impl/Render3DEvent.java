package net.dapicu.lib.api.event.impl;

import net.dapicu.lib.api.render.DLGraphics3D;

@FunctionalInterface
public interface Render3DEvent {
    void render(DLGraphics3D graphics);
}
