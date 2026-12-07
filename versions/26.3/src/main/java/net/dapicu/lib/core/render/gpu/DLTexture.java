package net.dapicu.lib.core.render.gpu;

import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import org.jetbrains.annotations.Nullable;

public final class DLTexture implements AutoCloseable {
    private final GpuTexture texture;
    private final GpuTextureView view;
    private final @Nullable GpuSampler sampler;
    private final boolean owned;

    public DLTexture(final GpuTexture texture, final GpuTextureView view, @Nullable final GpuSampler sampler, final boolean owned) {
        this.texture = texture;
        this.view = view;
        this.sampler = sampler;
        this.owned = owned;
    }

    public static DLTexture wrap(final GpuTextureView view, @Nullable final GpuSampler sampler) {
        return new DLTexture(view.texture(), view, sampler, false);
    }

    public int width() {
        return this.view.getWidth(0);
    }

    public int height() {
        return this.view.getHeight(0);
    }

    public GpuTexture gpuTexture() {
        return this.texture;
    }

    public GpuTextureView view() {
        return this.view;
    }

    public @Nullable GpuSampler sampler() {
        return this.sampler;
    }

    @Override
    public void close() {
        if (this.owned) {
            this.view.close();
            this.texture.close();
        }
    }

    @Override
    public boolean equals(final Object other) {
        return other instanceof final DLTexture that && this.view == that.view && this.sampler == that.sampler;
    }

    @Override
    public int hashCode() {
        return 31 * System.identityHashCode(this.view) + System.identityHashCode(this.sampler);
    }
}
