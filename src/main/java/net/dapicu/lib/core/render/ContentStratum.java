package net.dapicu.lib.core.render;

import net.dapicu.lib.core.DaPiCuLibConstants;
import net.dapicu.lib.core.render.element.ByteVertexSink;
import net.dapicu.lib.core.render.element.DLElement;
import net.dapicu.lib.core.render.element.DLElementKind;
import net.dapicu.lib.core.render.element.DLRect;
import net.dapicu.lib.core.render.gpu.DLBlend;
import net.dapicu.lib.core.render.gpu.DLMapping;
import net.dapicu.lib.core.render.gpu.DLPass;
import net.dapicu.lib.core.render.gpu.DLPipeline;
import net.dapicu.lib.core.render.gpu.DLPipelineSpec;
import net.dapicu.lib.core.render.gpu.DLTexture;
import net.dapicu.lib.core.render.gpu.DLTransform;
import net.dapicu.lib.core.render.gpu.DLUniformBuffer;
import net.dapicu.lib.core.render.gpu.DLVertexBuffer;
import net.dapicu.lib.core.render.gpu.DLVertexFormat;
import net.dapicu.lib.core.render.perf.UiProfiler;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class ContentStratum {
    private static final List<String> MATRICES = List.of("Projection", "DynamicTransforms");
    private static final List<String> SAMPLER = List.of("Sampler0");
    private static final DLPipelineSpec COLOR = new DLPipelineSpec("content_color", "core/content_color", "program/content_color", DLVertexFormat.POSITION_COLOR, DLBlend.TRANSLUCENT, MATRICES, List.of());
    private static final DLPipelineSpec TEXTURED = new DLPipelineSpec("content_tex", "core/msdf_text", "program/content_tex", DLVertexFormat.POSITION_TEX_COLOR, DLBlend.TRANSLUCENT, MATRICES, SAMPLER);
    private static final DLPipelineSpec PREMULTIPLIED = new DLPipelineSpec("content_tex_premultiplied", "core/msdf_text", "program/content_tex", DLVertexFormat.POSITION_TEX_COLOR, DLBlend.PREMULTIPLIED, MATRICES, SAMPLER);
    private static final DLPipelineSpec GRAYSCALE = new DLPipelineSpec("content_tex_grayscale", "core/msdf_text", "program/content_tex_grayscale", DLVertexFormat.POSITION_TEX_COLOR, DLBlend.TRANSLUCENT, MATRICES, SAMPLER);
    private static final DLPipelineSpec ROUNDED_TEXTURED = new DLPipelineSpec("content_tex_rounded", "core/msdf_text", "program/rounded_tex", DLVertexFormat.POSITION_TEX_COLOR, DLBlend.TRANSLUCENT, MATRICES, SAMPLER);
    private static final DLPipelineSpec CORNER = new DLPipelineSpec("content_corner", "core/rounded_corner", "program/rounded_corner", DLVertexFormat.POSITION_TEX_COLOR, DLBlend.TRANSLUCENT, MATRICES, List.of());
    private static final DLPipelineSpec CHECKER = new DLPipelineSpec("content_checker", "core/rounded_corner", "program/rounded_checker", DLVertexFormat.POSITION_TEX_COLOR, DLBlend.TRANSLUCENT, MATRICES, List.of());
    private static final DLPipelineSpec BITMAP_TEXT = new DLPipelineSpec("content_bitmap_text", "core/msdf_text", "program/bitmap_text", DLVertexFormat.POSITION_TEX_COLOR, DLBlend.TRANSLUCENT, MATRICES, SAMPLER);
    private static final DLPipelineSpec BITMAP_TEXT_PIXEL = new DLPipelineSpec("content_bitmap_text_pixel", "core/msdf_text", "program/bitmap_text_pixel", DLVertexFormat.POSITION_TEX_COLOR, DLBlend.TRANSLUCENT, MATRICES, SAMPLER);
    private static final Supplier<String> PASS_LABEL = () -> "dapiculib content stratum";
    private DLUniformBuffer projectionUbo;
    private final Channel row = new Channel();
    private final Channel early = new Channel();
    private final Channel popover = new Channel();
    private final Channel dev = new Channel();
    private final Channel top = new Channel();
    private final Channel direct = new Channel();
    private static final int DEFAULT_POPOVER_BOUNDARY = 30;
    private int popoverContentBoundary = DEFAULT_POPOVER_BOUNDARY;

    private final class Channel {
        private final List<DLElement> queue = new ArrayList<>();
        private final ByteVertexSink sink = new ByteVertexSink();
        private boolean active;
        private DLVertexBuffer vertices;

        boolean isActive() {
            return this.active;
        }

        void begin() {
            this.active = true;
        }

        void end() {
            this.active = false;
        }

        void add(final DLElement element) {
            if (DaPiCuLibConstants.DEV_BUILD) {
                UiProfiler.count(UiProfiler.Counter.STRATUM_SHAPES, 1L);
            }
            this.queue.add(element);
        }

        void discardStale() {
            this.queue.clear();
            this.active = false;
        }

        boolean hasQueued() {
            return !this.queue.isEmpty();
        }

        void flush(final DLTexture[] targets, @Nullable final OverlayBounds bounds) {
            if (this.queue.isEmpty()) {
                return;
            }
            try {
                this.render(targets, bounds);
            } finally {
                this.queue.clear();
            }
        }

        private void render(final DLTexture[] targets, @Nullable final OverlayBounds bounds) {
            record Group(DLElementKind kind, @Nullable DLTexture texture, @Nullable DLRect scissor, List<DLElement> items) {}
            final List<Group> groups = new ArrayList<>();
            Group current = null;
            for (final DLElement item : this.queue) {
                final DLElementKind kind = batchKind(item);
                final DLRect scissor = item.scissorArea();
                if (current == null || current.kind() != kind || !Objects.equals(current.texture(), item.texture()) || !Objects.equals(current.scissor(), scissor)) {
                    current = new Group(kind, item.texture(), scissor, new ArrayList<>());
                    groups.add(current);
                }
                current.items().add(item);
            }
            record Built(Group group, int vertexCount, int byteOffset, int byteLength) {}
            final List<Built> built = new ArrayList<>();
            final ByteVertexSink sink = this.sink;
            sink.reset();
            for (final Group group : groups) {
                sink.format(group.kind().format());
                final int start = sink.position();
                for (final DLElement item : group.items()) {
                    item.emit(sink);
                    if (bounds != null) {
                        final DLRect box = item.bounds();
                        if (box != null) {
                            bounds.add(box.left(), box.top());
                            bounds.add(box.right(), box.bottom());
                        }
                    }
                }
                final int vertexCount = sink.finish();
                if (vertexCount == 0) {
                    continue;
                }
                built.add(new Built(group, vertexCount, start, sink.position() - start));
            }
            if (built.isEmpty()) {
                return;
            }
            if (this.vertices == null) {
                this.vertices = DLRenderSystem.vertexBuffer("dapiculib content stratum verts");
            }
            try (final DLMapping map = this.vertices.map(sink.position())) {
                map.data().position(0).put(sink.contents());
            }
            final Matrix4f modelView = new Matrix4f().setTranslation(0f, 0f, -11000f);
            final DLTransform transform = DLRenderSystem.transform(modelView);
            final int targetHeightPx = DLRenderSystem.targetHeight();
            final DLUniformBuffer projection = ContentStratum.this.guiProjection();
            for (final DLTexture target : targets) {
                if (DaPiCuLibConstants.DEV_BUILD) {
                    UiProfiler.count(UiProfiler.Counter.RENDER_PASSES, 1L);
                }
                try (final DLPass pass = DLRenderSystem.pass(PASS_LABEL, target)) {
                    for (final Built b : built) {
                        final DLRect sc = b.group().scissor();
                        int[] rect = null;
                        if (sc != null) {
                            rect = DevicePixels.scissorToRenderPass(sc, targetHeightPx);
                            if (rect == null) {
                                continue;
                            }
                        }
                        pass.pipeline(pipelineFor(b.group().kind()));
                        pass.uniform("Projection", projection);
                        pass.transforms(transform);
                        if (b.group().kind().textured()) {
                            pass.texture("Sampler0", b.group().texture(), null);
                        }
                        if (rect != null) {
                            pass.scissor(rect[0], rect[1], rect[2], rect[3]);
                        } else {
                            pass.noScissor();
                        }
                        pass.drawQuads(this.vertices, b.byteOffset(), b.byteLength(), b.vertexCount());
                    }
                }
            }
        }
    }

    private static DLElementKind batchKind(final DLElement element) {
        final DLElementKind kind = element.kind();
        if (kind == DLElementKind.CORNER || kind == DLElementKind.CHECKER) {
            return kind;
        }
        if (element.texture() == null) {
            return DLElementKind.FLAT;
        }
        if (kind == DLElementKind.PREMULTIPLIED || kind == DLElementKind.GRAYSCALE || kind == DLElementKind.ROUNDED_TEXTURED || kind == DLElementKind.BITMAP_TEXT || kind == DLElementKind.BITMAP_TEXT_PIXEL) {
            return kind;
        }
        return DLElementKind.TEXTURED;
    }

    private static DLPipeline pipelineFor(final DLElementKind kind) {
        return DLRenderSystem.pipeline(switch (kind) {
            case FLAT, INVERT -> COLOR;
            case TEXTURED -> TEXTURED;
            case PREMULTIPLIED -> PREMULTIPLIED;
            case GRAYSCALE -> GRAYSCALE;
            case ROUNDED_TEXTURED -> ROUNDED_TEXTURED;
            case CORNER -> CORNER;
            case CHECKER -> CHECKER;
            case BITMAP_TEXT -> BITMAP_TEXT;
            case BITMAP_TEXT_PIXEL -> BITMAP_TEXT_PIXEL;
        });
    }

    public boolean isActive() {
        return this.row.isActive();
    }

    public void begin() {
        this.row.begin();
    }

    public void end() {
        this.row.end();
    }

    public void add(final DLElement element) {
        this.row.add(element);
    }

    public void flush(final DLTexture... targets) {
        this.row.flush(targets, DLRenderSystem.contentBounds());
    }

    public boolean hasRowContent() {
        return this.row.hasQueued();
    }

    public void addEarly(final DLElement element) {
        this.early.add(element);
    }

    public boolean hasEarlyContent() {
        return this.early.hasQueued();
    }

    public void flushEarly(final DLTexture target) {
        this.early.flush(new DLTexture[] {target}, DLRenderSystem.earlyTextBounds());
    }

    public boolean hasPopoverContent() {
        return this.popover.hasQueued();
    }

    public boolean isPopoverActive() {
        return this.popover.isActive();
    }

    public void beginPopover() {
        this.beginPopover(DEFAULT_POPOVER_BOUNDARY);
    }

    public void beginPopover(final int panelLayer) {
        this.popover.begin();
        this.popoverContentBoundary = Math.max(this.popoverContentBoundary, panelLayer);
    }

    public void raisePopoverBoundary(final int layer) {
        this.popoverContentBoundary = Math.max(this.popoverContentBoundary, layer);
    }

    public int popoverContentBoundary() {
        return this.popoverContentBoundary;
    }

    public void endPopover() {
        this.popover.end();
    }

    public void addPopover(final DLElement element) {
        this.popover.add(element);
    }

    public void flushPopover(final DLTexture... targets) {
        this.popover.flush(targets, DLRenderSystem.popoverContentBounds());
    }

    public boolean isDevActive() {
        return this.dev.isActive();
    }

    public void beginDev() {
        this.dev.begin();
    }

    public void endDev() {
        this.dev.end();
    }

    public void addDev(final DLElement element) {
        this.dev.add(element);
    }

    public void flushDev(final DLTexture target) {
        this.dev.flush(new DLTexture[] {target}, null);
    }

    public boolean isTopActive() {
        return this.top.isActive();
    }

    public void beginTop() {
        this.top.begin();
    }

    public void endTop() {
        this.top.end();
    }

    public void addTop(final DLElement element) {
        this.top.add(element);
    }

    public void flushTop(final DLTexture target) {
        this.top.flush(new DLTexture[] {target}, null);
    }

    public void addDirect(final DLElement element) {
        this.direct.add(element);
    }

    public boolean hasDirect() {
        return this.direct.hasQueued();
    }

    public void flushDirect(final DLTexture target) {
        this.direct.flush(new DLTexture[] {target}, null);
    }

    public void discardStale() {
        this.popoverContentBoundary = DEFAULT_POPOVER_BOUNDARY;
        this.row.discardStale();
        this.early.discardStale();
        this.popover.discardStale();
        this.dev.discardStale();
        this.top.discardStale();
        this.direct.discardStale();
    }

    private DLUniformBuffer guiProjection() {
        if (this.projectionUbo == null) {
            this.projectionUbo = DLRenderSystem.uniformBuffer("dapiculib content projection", 64);
        }
        final Matrix4f proj = new Matrix4f().setOrtho(0f, DevicePixels.logicalWidth(), DevicePixels.logicalHeight(), 0f, 1000f, 21000f);
        try (final DLMapping map = this.projectionUbo.map()) {
            map.writer().putMat4f(proj);
        }
        return this.projectionUbo;
    }
}
