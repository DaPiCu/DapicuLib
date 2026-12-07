package net.dapicu.lib.core.render.gpu;

import com.mojang.renderpearl.api.buffers.GpuBufferSlice;

public final class DLTransform {
    private final GpuBufferSlice slice;

    public DLTransform(final GpuBufferSlice slice) {
        this.slice = slice;
    }

    GpuBufferSlice slice() {
        return this.slice;
    }
}
