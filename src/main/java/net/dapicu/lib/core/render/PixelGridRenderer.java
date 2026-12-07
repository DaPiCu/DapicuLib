package net.dapicu.lib.core.render;

import net.dapicu.lib.api.config.value.PixelGrid;
import net.dapicu.lib.core.render.element.DLElement;
import net.dapicu.lib.core.render.element.DLElementKind;
import net.dapicu.lib.core.render.element.DLRect;
import net.dapicu.lib.core.render.element.DLVertexSink;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;

public final class PixelGridRenderer {
    private PixelGridRenderer() {
    }

    public static void render(final DLGraphics2D graphics, final PixelGrid grid, final float x, final float y, final int pixelSize, final int gapSize, final boolean blend) {
        final DLElementKind kind = blend ? DLElementKind.INVERT : DLElementKind.FLAT;
        final Matrix3x2f pose = new Matrix3x2f(graphics.pose());
        final DLRect scissor = graphics.scissor();
        for (int gy = 0; gy < grid.getHeight(); gy++) {
            for (int gx = 0; gx < grid.getWidth(); gx++) {
                final int color = grid.getColor(gx, gy);
                if (color == 0) {
                    continue;
                }
                final float px = x + gx * (pixelSize + gapSize);
                final float py = y + gy * (pixelSize + gapSize);
                add(graphics, new CellQuad(kind, pose, px, py, px + pixelSize, py + pixelSize, color, scissor));
            }
        }
    }

    private static void add(final DLGraphics2D graphics, final DLElement element) {
        if (DLRenderSystem.contentStratum().isTopActive()) {
            DLRenderSystem.contentStratum().addTop(element);
        } else if (DLRenderSystem.contentStratum().isPopoverActive()) {
            DLRenderSystem.contentStratum().addPopover(element);
        } else if (DLRenderSystem.contentStratum().isActive()) {
            DLRenderSystem.contentStratum().add(element);
        } else {
            graphics.context().submit(element);
        }
    }

    private record CellQuad(DLElementKind kind, Matrix3x2f pose, float x0, float y0, float x1, float y1, int col, @Nullable DLRect scissorArea, @Nullable DLRect bounds) implements DLElement {

        CellQuad(final DLElementKind kind, final Matrix3x2f pose, final float x0, final float y0, final float x1, final float y1, final int col, final @Nullable DLRect scissorArea) {
            this(kind, pose, x0, y0, x1, y1, col, scissorArea, boundsOf(x0, y0, x1, y1, pose, scissorArea));
        }

        private static @Nullable DLRect boundsOf(final float x0, final float y0, final float x1, final float y1, final Matrix3x2f pose, final @Nullable DLRect scissor) {
            final DLRect rect = new DLRect((int) x0, (int) y0, (int) (x1 - x0), (int) (y1 - y0)).transformMaxBounds(pose);
            return DLRect.clipped(rect, scissor);
        }

        @Override
        public void emit(final DLVertexSink sink) {
            sink.posed(this.pose, this.x0, this.y0).color(this.col);
            sink.posed(this.pose, this.x0, this.y1).color(this.col);
            sink.posed(this.pose, this.x1, this.y1).color(this.col);
            sink.posed(this.pose, this.x1, this.y0).color(this.col);
        }
    }
}
