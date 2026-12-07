package net.dapicu.lib.core.render.gpu;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;

public final class DLPipeline {
    private final RenderPipeline pipeline;

    public DLPipeline(final RenderPipeline pipeline) {
        this.pipeline = pipeline;
    }

    public RenderPipeline pipeline() {
        return this.pipeline;
    }
}
