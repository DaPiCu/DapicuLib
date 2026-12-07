package net.dapicu.lib.core.render.glass.gui;

import net.dapicu.lib.core.render.element.DLElement;
import net.dapicu.lib.core.render.element.DLElementKind;
import net.dapicu.lib.core.render.element.DLRect;
import net.dapicu.lib.core.render.element.DLVertexSink;
import net.dapicu.lib.core.render.glass.api.GlassStyle;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;

public record LiquidGlassGuiElementRenderState(float x1, float y1, float x2, float y2, float cornerRadius, @Nullable Component text, GlassStyle style, Matrix3x2f pose, @Nullable DLRect scissorArea, float hover, float focus, float stretchX, float stretchY) implements DLElement {

    @Override
    public DLElementKind kind() {
        return DLElementKind.FLAT;
    }

    @Override
    public void emit(final DLVertexSink sink) {
        sink.posed(this.pose, this.x1, this.y1).color(0);
        sink.posed(this.pose, this.x1, this.y2).color(0);
        sink.posed(this.pose, this.x2, this.y2).color(0);
        sink.posed(this.pose, this.x2, this.y1).color(0);
    }

    @Override
    public @Nullable DLRect bounds() {
        final DLRect ownBounds = new DLRect(Math.round(this.x1), Math.round(this.y1), Math.round(this.x2 - this.x1), Math.round(this.y2 - this.y1)).transformMaxBounds(this.pose);
        return DLRect.clipped(ownBounds, this.scissorArea);
    }
}
