package net.dapicu.lib.core.render.glass.gui;

import net.dapicu.lib.core.render.DevicePixels;
import net.dapicu.lib.core.render.DLRenderSystem;
import net.dapicu.lib.core.render.element.DLElement;
import net.dapicu.lib.core.render.element.DLElementKind;
import net.dapicu.lib.core.render.element.DLRect;
import net.dapicu.lib.core.render.element.DLVertexSink;
import net.dapicu.lib.core.render.glass.LiquidGlassComposite;
import net.dapicu.lib.core.render.gpu.DLTexture;
import org.jetbrains.annotations.Nullable;

public final class LiquidGlassLayerElement implements DLElement {
    private final DLTexture texture;
    private final DLRect bounds;
    private final long frame;

    public LiquidGlassLayerElement(final DLTexture texture, final DLRect bounds) {
        this.texture = texture;
        this.bounds = bounds;
        this.frame = DLRenderSystem.frameId();
    }

    @Override
    public DLElementKind kind() {
        return DLElementKind.PREMULTIPLIED;
    }

    @Override
    public @Nullable DLTexture texture() {
        return this.texture;
    }

    @Override
    public @Nullable DLRect scissorArea() {
        return null;
    }

    @Override
    public @Nullable DLRect bounds() {
        return this.bounds;
    }

    @Override
    public void emit(final DLVertexSink sink) {
        final int[] area = LiquidGlassComposite.layerArea(this.frame);
        if (area == null) {
            sink.vertex(0f, 0f).uv(0f, 0f).color(0);
            sink.vertex(0f, 0f).uv(0f, 0f).color(0);
            sink.vertex(0f, 0f).uv(0f, 0f).color(0);
            sink.vertex(0f, 0f).uv(0f, 0f).color(0);
            return;
        }
        final float fbW = DLRenderSystem.targetWidth();
        final float fbH = DLRenderSystem.targetHeight();
        final float scaleX = DevicePixels.perLogicalX();
        final float scaleY = DevicePixels.perLogicalY();
        final float gx0 = area[0];
        final float gy0 = area[1];
        final float gx1 = area[0] + area[2];
        final float gy1 = area[1] + area[3];
        final float x0 = gx0 / scaleX;
        final float x1 = gx1 / scaleX;
        final float top = (fbH - gy1) / scaleY;
        final float bottom = (fbH - gy0) / scaleY;
        final float u0 = gx0 / fbW;
        final float u1 = gx1 / fbW;
        final boolean bottomUp = DLRenderSystem.renderTargetsBottomUp();
        final float vTop = bottomUp ? gy1 / fbH : 1f - gy1 / fbH;
        final float vBottom = bottomUp ? gy0 / fbH : 1f - gy0 / fbH;
        sink.vertex(x0, top).uv(u0, vTop).color(-1);
        sink.vertex(x0, bottom).uv(u0, vBottom).color(-1);
        sink.vertex(x1, bottom).uv(u1, vBottom).color(-1);
        sink.vertex(x1, top).uv(u1, vTop).color(-1);
    }
}
