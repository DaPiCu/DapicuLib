package net.dapicu.lib.api.config.value;

import net.dapicu.lib.api.render.PreviewCanvas;

@FunctionalInterface
public interface Preview {
    void render(PreviewCanvas canvas);
}
