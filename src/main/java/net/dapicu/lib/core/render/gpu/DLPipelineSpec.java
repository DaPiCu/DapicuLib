package net.dapicu.lib.core.render.gpu;

import java.util.List;

public record DLPipelineSpec(String name, String vertexShader, String fragmentShader, DLVertexFormat format, DLBlend blend, List<String> uniforms, List<String> samplers) {

    public DLPipelineSpec {
        uniforms = List.copyOf(uniforms);
        samplers = List.copyOf(samplers);
    }
}
