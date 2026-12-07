package net.dapicu.lib.core.render.element;

import net.dapicu.lib.core.render.gpu.DLTexture;
import org.jetbrains.annotations.Nullable;

public interface DLElement {
    DLElementKind kind();

    default @Nullable DLTexture texture() {
        return null;
    }

    @Nullable DLRect scissorArea();

    @Nullable DLRect bounds();

    void emit(DLVertexSink sink);
}
