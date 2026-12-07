package net.dapicu.lib.core.render.gpu;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.textures.GpuSampler;
import org.jetbrains.annotations.Nullable;

public final class DLPass implements AutoCloseable {
    private final RenderPass pass;

    public DLPass(final RenderPass pass) {
        this.pass = pass;
    }

    public DLPass pipeline(final DLPipeline pipeline) {
        this.pass.setPipeline(RenderSystem.getCompiledPipeline(pipeline.pipeline()));
        return this;
    }

    public DLPass uniform(final String name, final DLUniformBuffer buffer) {
        this.pass.setUniform(name, buffer.buffer());
        return this;
    }

    public DLPass transforms(final DLTransform transform) {
        this.pass.setUniform("DynamicTransforms", transform.slice());
        return this;
    }

    public DLPass defaultUniforms() {
        RenderSystem.bindDefaultUniforms(this.pass);
        return this;
    }

    public DLPass texture(final String name, final DLTexture texture, @Nullable final DLFilter filter) {
        final GpuSampler sampler = filter != null ? DLGpu.sampler(filter) : texture.sampler() != null ? texture.sampler() : DLGpu.sampler(DLFilter.LINEAR);
        this.pass.setUniform(name, texture.view(), sampler);
        return this;
    }

    public DLPass scissor(final int x, final int y, final int width, final int height) {
        this.pass.enableScissor(x, y, width, height);
        return this;
    }

    public DLPass noScissor() {
        this.pass.disableScissor();
        return this;
    }

    public void drawQuads(final DLVertexBuffer vertices, final int byteOffset, final int byteLength, final int vertexCount) {
        final int indexCount = vertexCount / 4 * 6;
        final RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        this.pass.setVertexBuffer(0, vertices.buffer().slice(byteOffset, byteLength));
        this.pass.setIndexBuffer(indices.getBuffer(indexCount), indices.type());
        this.pass.drawIndexed(indexCount, 1, 0, 0, 0);
    }

    public void drawFullscreenQuad() {
        final RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        this.pass.setVertexBuffer(0, DLGpu.quadVertices().slice());
        this.pass.setIndexBuffer(indices.getBuffer(6), indices.type());
        this.pass.drawIndexed(6, 1, 0, 0, 0);
    }

    @Override
    public void close() {
        this.pass.close();
    }
}
