package net.dapicu.lib.core.render.glass;

import net.dapicu.lib.core.render.DLRenderSystem;
import net.dapicu.lib.core.render.gpu.DLBlend;
import net.dapicu.lib.core.render.gpu.DLPipeline;
import net.dapicu.lib.core.render.gpu.DLPipelineSpec;
import net.dapicu.lib.core.render.gpu.DLVertexFormat;

import java.util.List;

public final class LiquidGlassPipelines {
    private static final List<String> UNIFORMS = List.of("SamplerInfo", "CustomUniforms", "WidgetInfo", "BgConfig");
    private static final List<String> SAMPLERS = List.of("Sampler0", "Sampler1", "Sampler2", "Sampler3", "Sampler4", "Sampler5", "Sampler6", "Sampler7", "Sampler8", "Sampler9", "Sampler10", "Sampler11");
    private static final DLPipelineSpec LIQUID_GLASS_GUI = new DLPipelineSpec("liquid_glass_gui", "core/blit_fullscreen", "program/liquid_glass_gui", DLVertexFormat.POSITION, DLBlend.OPAQUE, UNIFORMS, SAMPLERS);
    private static final DLPipelineSpec LIQUID_GLASS_GUI_OVER = new DLPipelineSpec("liquid_glass_gui_over", "core/blit_fullscreen", "program/liquid_glass_gui", DLVertexFormat.POSITION, DLBlend.PREMULTIPLIED, UNIFORMS, SAMPLERS);

    private LiquidGlassPipelines() {
    }

    public static DLPipeline getGuiPipeline() {
        return DLRenderSystem.pipeline(LIQUID_GLASS_GUI);
    }

    public static DLPipeline getGuiOverPipeline() {
        return DLRenderSystem.pipeline(LIQUID_GLASS_GUI_OVER);
    }
}
