package net.dapicu.lib.core.render.font.msdf;

import net.dapicu.lib.core.render.DLRenderSystem;
import net.dapicu.lib.core.render.gpu.DLPipeline;
import net.dapicu.lib.core.render.gpu.DLPipelineSpec;

final class BitmapTextPipeline {
    private static final DLPipelineSpec SPEC = TextRenderPipelines.spec("bitmap_text", "bitmap_text", "Projection", "DynamicTransforms");
    private static final DLPipelineSpec STRETCHED = TextRenderPipelines.spec("bitmap_text_stretched", "bitmap_text_stretched", "Projection", "DynamicTransforms");
    private static final DLPipelineSpec PIXEL = TextRenderPipelines.spec("bitmap_text_pixel", "bitmap_text_pixel", "Projection", "DynamicTransforms");

    private BitmapTextPipeline() {
    }

    static DLPipeline get() {
        return DLRenderSystem.pipeline(SPEC);
    }

    static DLPipeline stretched() {
        return DLRenderSystem.pipeline(STRETCHED);
    }

    static DLPipeline pixel() {
        return DLRenderSystem.pipeline(PIXEL);
    }
}
