package net.dapicu.lib.core.render.element;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.dapicu.lib.core.render.GuiContext;
import net.dapicu.lib.core.render.gpu.DLTexture;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.jetbrains.annotations.Nullable;

public final class VanillaElement implements DLElement {
    private final GuiElementRenderState state;
    private final DLElementKind kind;
    private final @Nullable DLTexture texture;
    private final @Nullable DLRect scissor;
    private final @Nullable DLRect bounds;

    public VanillaElement(final GuiElementRenderState state) {
        this.state = state;
        final TextureSetup setup = state.textureSetup();
        this.texture = setup.texure0() == null ? null : DLTexture.wrap(setup.texure0(), setup.sampler0());
        final RenderPipeline pipeline = state.pipeline();
        this.kind = this.texture == null ? DLElementKind.FLAT : pipeline == RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA ? DLElementKind.PREMULTIPLIED : pipeline == RenderPipelines.GUI_TEXT_GRAYSCALE ? DLElementKind.GRAYSCALE : DLElementKind.TEXTURED;
        this.scissor = GuiContext.rect(state.scissorArea());
        this.bounds = GuiContext.rect(state.bounds());
    }

    public GuiElementRenderState state() {
        return this.state;
    }

    @Override
    public DLElementKind kind() {
        return this.kind;
    }

    @Override
    public @Nullable DLTexture texture() {
        return this.texture;
    }

    @Override
    public @Nullable DLRect scissorArea() {
        return this.scissor;
    }

    @Override
    public @Nullable DLRect bounds() {
        return this.bounds;
    }

    @Override
    public void emit(final DLVertexSink sink) {
        this.state.buildVertices(new SinkConsumer(sink));
    }

    private record SinkConsumer(DLVertexSink sink) implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(final float x, final float y, final float z) {
            this.sink.vertex(x, y);
            return this;
        }

        @Override
        public VertexConsumer setColor(final int r, final int g, final int b, final int a) {
            this.sink.color((a << 24) | (r << 16) | (g << 8) | b);
            return this;
        }

        @Override
        public VertexConsumer setColor(final int argb) {
            this.sink.color(argb);
            return this;
        }

        @Override
        public VertexConsumer setUv(final float u, final float v) {
            this.sink.uv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(final int u, final int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv3(final float u, final float v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(final int u, final int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(final float x, final float y, final float z) {
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(final float width) {
            return this;
        }
    }
}
