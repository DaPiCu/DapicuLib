package net.dapicu.lib.core.render.element;

import net.dapicu.lib.core.render.gpu.DLVertexFormat;

public enum DLElementKind {
    FLAT(DLVertexFormat.POSITION_COLOR),
    INVERT(DLVertexFormat.POSITION_COLOR),
    TEXTURED(DLVertexFormat.POSITION_TEX_COLOR),
    PREMULTIPLIED(DLVertexFormat.POSITION_TEX_COLOR),
    GRAYSCALE(DLVertexFormat.POSITION_TEX_COLOR),
    ROUNDED_TEXTURED(DLVertexFormat.POSITION_TEX_COLOR),
    CORNER(DLVertexFormat.POSITION_TEX_COLOR),
    CHECKER(DLVertexFormat.POSITION_TEX_COLOR),
    BITMAP_TEXT(DLVertexFormat.POSITION_TEX_COLOR),
    BITMAP_TEXT_PIXEL(DLVertexFormat.POSITION_TEX_COLOR);

    private final DLVertexFormat format;

    DLElementKind(final DLVertexFormat format) {
        this.format = format;
    }

    public DLVertexFormat format() {
        return this.format;
    }

    public boolean textured() {
        return this == TEXTURED || this == PREMULTIPLIED || this == GRAYSCALE || this == ROUNDED_TEXTURED || this == BITMAP_TEXT || this == BITMAP_TEXT_PIXEL;
    }
}
