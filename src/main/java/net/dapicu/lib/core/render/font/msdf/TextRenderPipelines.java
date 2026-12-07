package net.dapicu.lib.core.render.font.msdf;

import net.dapicu.lib.core.render.gpu.DLBlend;
import net.dapicu.lib.core.render.gpu.DLPipelineSpec;
import net.dapicu.lib.core.render.gpu.DLVertexFormat;

import java.util.List;

final class TextRenderPipelines {
    private TextRenderPipelines() {
    }

    static DLPipelineSpec spec(final String pipelineName, final String fragmentShader, final String... uniforms) {
        return new DLPipelineSpec(pipelineName, "core/msdf_text", "program/" + fragmentShader, DLVertexFormat.POSITION_TEX_COLOR, DLBlend.TRANSLUCENT, List.of(uniforms), List.of("Sampler0"));
    }
}
