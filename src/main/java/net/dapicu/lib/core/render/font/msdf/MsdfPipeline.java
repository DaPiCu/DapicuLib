package net.dapicu.lib.core.render.font.msdf;

import net.dapicu.lib.core.render.DLRenderSystem;
import net.dapicu.lib.core.render.gpu.DLPipeline;
import net.dapicu.lib.core.render.gpu.DLPipelineSpec;

final class MsdfPipeline {
    private static final DLPipelineSpec SPEC = TextRenderPipelines.spec("msdf_text", "msdf_text", "Projection", "DynamicTransforms", "MsdfParams");

    private MsdfPipeline() {
    }

    static DLPipeline get() {
        return DLRenderSystem.pipeline(SPEC);
    }
}
