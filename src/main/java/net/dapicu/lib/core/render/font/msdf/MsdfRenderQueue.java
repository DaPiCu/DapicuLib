package net.dapicu.lib.core.render.font.msdf;

import net.dapicu.lib.core.DaPiCuLibConstants;
import net.dapicu.lib.core.render.ContentStretch;
import net.dapicu.lib.core.render.DevicePixels;
import net.dapicu.lib.core.render.OverlayBounds;
import net.dapicu.lib.core.render.DLRenderSystem;
import net.dapicu.lib.core.render.element.DLRect;
import net.dapicu.lib.core.render.gpu.DLFilter;
import net.dapicu.lib.core.render.gpu.DLMapping;
import net.dapicu.lib.core.render.gpu.DLPass;
import net.dapicu.lib.core.render.gpu.DLTexture;
import net.dapicu.lib.core.render.gpu.DLTransform;
import net.dapicu.lib.core.render.gpu.DLUniformBuffer;
import net.dapicu.lib.core.render.gpu.DLVertexBuffer;
import net.dapicu.lib.core.render.perf.UiProfiler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;
import org.joml.Matrix4f;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

@Environment(EnvType.CLIENT)
public final class MsdfRenderQueue {
    static final int VERTEX_STRIDE = 12 + 8 + 4;
    private static final List<Item> QUEUE = new ArrayList<>();
    private static final List<Item> EARLY = new ArrayList<>();
    private static final List<Item> CONTENT = new ArrayList<>();
    private static final List<Item> POPOVER = new ArrayList<>();
    private static final List<Item> DEV = new ArrayList<>();
    private static final List<Item> TOP = new ArrayList<>();
    private static final DLVertexBuffer TAIL_VERTS = DLRenderSystem.vertexBuffer("dapiculib msdf verts");
    private static final DLVertexBuffer EARLY_VERTS = DLRenderSystem.vertexBuffer("dapiculib msdf verts (early)");
    private static final DLVertexBuffer CONTENT_VERTS = DLRenderSystem.vertexBuffer("dapiculib msdf verts (content)");
    private static final DLVertexBuffer POPOVER_VERTS = DLRenderSystem.vertexBuffer("dapiculib msdf verts (popover)");
    private static final DLVertexBuffer DEV_VERTS = DLRenderSystem.vertexBuffer("dapiculib msdf verts (dev)");
    private static final DLVertexBuffer TOP_VERTS = DLRenderSystem.vertexBuffer("dapiculib msdf verts (top)");
    private static final Supplier<String> PASS_LABEL = () -> "dapiculib msdf text";
    private static DLUniformBuffer projectionUbo;
    private static final Matrix4f PROJECTION = new Matrix4f();
    private static final Matrix4f MODEL_VIEW = new Matrix4f();

    record Item(MsdfFont font, String text, Matrix3x2f pose, float x, float y, float size, int color, @Nullable DLRect scissor, @Nullable ContentStretch stretch) {}

    private MsdfRenderQueue() {
    }

    static void enqueue(final MsdfFont font, final String text, final Matrix3x2f pose, final float x, final float y, final float size, final int color, @Nullable final DLRect scissor) {
        QUEUE.add(new Item(font, text, pose, x, y, size, color, scissor, ContentStretch.current()));
    }

    public static void markEarlySince(final int mark) {
        if (mark >= QUEUE.size()) {
            return;
        }
        final List<Item> tail = QUEUE.subList(Math.max(0, mark), QUEUE.size());
        EARLY.addAll(tail);
        tail.clear();
    }

    public static int queuedCount() {
        return QUEUE.size();
    }

    public static void markContentSince(final int mark) {
        if (mark >= QUEUE.size()) {
            return;
        }
        final List<Item> tail = QUEUE.subList(Math.max(0, mark), QUEUE.size());
        CONTENT.addAll(tail);
        tail.clear();
    }

    public static void markPopoverContentSince(final int mark) {
        if (mark >= QUEUE.size()) {
            return;
        }
        final List<Item> tail = QUEUE.subList(Math.max(0, mark), QUEUE.size());
        POPOVER.addAll(tail);
        tail.clear();
    }

    public static void markDevSince(final int mark) {
        if (mark >= QUEUE.size()) {
            return;
        }
        final List<Item> tail = QUEUE.subList(Math.max(0, mark), QUEUE.size());
        DEV.addAll(tail);
        tail.clear();
    }

    public static void markTopSince(final int mark) {
        if (mark >= QUEUE.size()) {
            return;
        }
        final List<Item> tail = QUEUE.subList(Math.max(0, mark), QUEUE.size());
        TOP.addAll(tail);
        tail.clear();
    }

    public static boolean hasEarly() {
        return !EARLY.isEmpty();
    }

    public static boolean hasContent() {
        return !CONTENT.isEmpty();
    }

    public static boolean hasPopoverContent() {
        return !POPOVER.isEmpty();
    }

    public static void flushEarly(final DLTexture target) {
        render(EARLY, new DLTexture[] {target}, true, EARLY_VERTS, DLRenderSystem.earlyTextBounds());
    }

    public static void flushContent(final DLTexture overlay) {
        render(CONTENT, new DLTexture[] {overlay}, true, CONTENT_VERTS, DLRenderSystem.contentBounds());
    }

    public static void flushPopoverContent(final DLTexture overlay) {
        render(POPOVER, new DLTexture[] {overlay}, true, POPOVER_VERTS, DLRenderSystem.popoverContentBounds());
    }

    public static void flush() {
        if (!EARLY.isEmpty()) {
            QUEUE.addAll(0, EARLY);
            EARLY.clear();
        }
        if (!CONTENT.isEmpty()) {
            QUEUE.addAll(0, CONTENT);
            CONTENT.clear();
        }
        if (!POPOVER.isEmpty()) {
            QUEUE.addAll(0, POPOVER);
            POPOVER.clear();
        }
        render(QUEUE, new DLTexture[] {DLRenderSystem.mainTarget()}, true, TAIL_VERTS, null);
    }

    public static void flushDev() {
        render(DEV, new DLTexture[] {DLRenderSystem.mainTarget()}, true, DEV_VERTS, null);
    }

    public static void flushTop() {
        render(TOP, new DLTexture[] {DLRenderSystem.mainTarget()}, true, TOP_VERTS, null);
    }

    static DLUniformBuffer guiProjection() {
        if (projectionUbo == null) {
            projectionUbo = DLRenderSystem.uniformBuffer("dapiculib text projection", 64);
        }
        final Matrix4f proj = PROJECTION.setOrtho(0f, DevicePixels.logicalWidth(), DevicePixels.logicalHeight(), 0f, 1000f, 21000f);
        try (final DLMapping map = projectionUbo.map()) {
            map.writer().putMat4f(proj);
        }
        return projectionUbo;
    }

    private static void render(final List<Item> queue, final DLTexture[] targets, final boolean ownProjection, final DLVertexBuffer vertexSlot, @Nullable final OverlayBounds bounds) {
        if (queue.isEmpty()) {
            return;
        }
        record GroupKey(MsdfFont font, @Nullable DLRect scissor) {}
        final Map<GroupKey, List<Item>> byFont = new LinkedHashMap<>();
        GroupKey key = null;
        List<Item> bucket = null;
        for (final Item item : queue) {
            if (bucket == null || key.font() != item.font() || !Objects.equals(key.scissor(), item.scissor())) {
                key = new GroupKey(item.font(), item.scissor());
                bucket = byFont.computeIfAbsent(key, k -> new ArrayList<>());
            }
            bucket.add(item);
        }
        final Matrix4f modelView = MODEL_VIEW.setTranslation(0f, 0f, -11000f);
        final DLTransform transform = DLRenderSystem.transform(modelView);
        record Group(MsdfFont font, @Nullable DLRect scissor, List<Item> items, int totalGlyphs, int byteOffset, int byteLength) {}
        final List<Group> groups = new ArrayList<>();
        int totalBytes = 0;
        for (final var entry : byFont.entrySet()) {
            final MsdfFont font = entry.getKey().font();
            final List<Item> items = entry.getValue();
            int totalGlyphs = 0;
            for (final Item it : items) {
                totalGlyphs += font.countRenderable(it.text());
            }
            if (totalGlyphs == 0) {
                continue;
            }
            final int byteLength = totalGlyphs * 4 * VERTEX_STRIDE;
            groups.add(new Group(font, entry.getKey().scissor(), items, totalGlyphs, totalBytes, byteLength));
            totalBytes += byteLength;
            if (DaPiCuLibConstants.DEV_BUILD) {
                UiProfiler.count(UiProfiler.Counter.GLYPHS, totalGlyphs);
            }
        }
        if (groups.isEmpty()) {
            queue.clear();
            return;
        }
        try (final DLMapping map = vertexSlot.map(totalBytes)) {
            final ByteBuffer buf = map.data();
            buf.order(ByteOrder.nativeOrder());
            for (final Group group : groups) {
                buf.position(group.byteOffset());
                for (final Item item : group.items()) {
                    group.font().buildVerticesRaw(buf, item.pose(), item.text(), item.size(), item.x(), item.y(), item.color(), bounds, item.stretch());
                }
            }
        }
        final int targetHeightPx = DLRenderSystem.targetHeight();
        final DLUniformBuffer projection = ownProjection ? guiProjection() : null;
        for (final DLTexture target : targets) {
            if (DaPiCuLibConstants.DEV_BUILD) {
                UiProfiler.count(UiProfiler.Counter.RENDER_PASSES, 1L);
            }
            try (final DLPass pass = DLRenderSystem.pass(PASS_LABEL, target)) {
                for (final Group group : groups) {
                    int[] rect = null;
                    if (group.scissor() != null) {
                        rect = DevicePixels.scissorToRenderPass(group.scissor(), targetHeightPx);
                        if (rect == null) {
                            continue;
                        }
                    }
                    pass.pipeline(MsdfPipeline.get());
                    if (ownProjection) {
                        pass.uniform("Projection", projection);
                    } else {
                        pass.defaultUniforms();
                    }
                    pass.transforms(transform);
                    pass.uniform("MsdfParams", group.font().getParamsUbo());
                    pass.texture("Sampler0", DLRenderSystem.texture(group.font().getTexture()), DLFilter.LINEAR);
                    if (rect != null) {
                        pass.scissor(rect[0], rect[1], rect[2], rect[3]);
                    } else {
                        pass.noScissor();
                    }
                    pass.drawQuads(vertexSlot, group.byteOffset(), group.byteLength(), group.totalGlyphs() * 4);
                }
            }
        }
        queue.clear();
    }
}
