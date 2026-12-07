package net.dapicu.lib.core.render;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.dapicu.lib.core.render.element.VanillaElement;
import net.dapicu.lib.core.render.element.DLElement;
import net.dapicu.lib.core.render.element.DLElementKind;
import net.dapicu.lib.core.render.element.DLRect;
import net.dapicu.lib.core.render.element.DLVertexSink;
import net.dapicu.lib.core.render.gpu.DLTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2fStack;

public final class GuiContext {
    private static GuiGraphicsExtractor lastExtractor;
    private static DLGraphics2D lastGraphics;
    private static RenderPipeline cornerPipeline;
    private static RenderPipeline checkerPipeline;
    private static RenderPipeline bitmapTextPipeline;
    private static RenderPipeline pixelTextPipeline;
    private final GuiGraphicsExtractor extractor;

    private GuiContext(final GuiGraphicsExtractor extractor) {
        this.extractor = extractor;
    }

    public static DLGraphics2D graphics(final GuiGraphicsExtractor extractor) {
        if (lastExtractor != extractor || lastGraphics == null) {
            lastGraphics = new DLGraphics2D(new GuiContext(extractor));
            lastExtractor = extractor;
        }
        return lastGraphics;
    }

    public static @Nullable DLRect rect(@Nullable final ScreenRectangle rectangle) {
        return rectangle == null ? null : new DLRect(rectangle.left(), rectangle.top(), rectangle.width(), rectangle.height());
    }

    public static @Nullable ScreenRectangle screen(@Nullable final DLRect rect) {
        return rect == null ? null : new ScreenRectangle(rect.left(), rect.top(), rect.width(), rect.height());
    }

    public GuiGraphicsExtractor extractor() {
        return this.extractor;
    }

    public Matrix3x2fStack pose() {
        return this.extractor.pose();
    }

    public @Nullable DLRect scissor() {
        return rect(this.extractor.scissorStack.peek());
    }

    public void enableScissor(final int x0, final int y0, final int x1, final int y1) {
        this.extractor.enableScissor(x0, y0, x1, y1);
    }

    public void disableScissor() {
        this.extractor.disableScissor();
    }

    public boolean containsPointInScissor(final int x, final int y) {
        return this.extractor.containsPointInScissor(x, y);
    }

    public int guiWidth() {
        return this.extractor.guiWidth();
    }

    public int guiHeight() {
        return this.extractor.guiHeight();
    }

    public void pointingHandCursor() {
        this.extractor.requestCursor(CursorTypes.POINTING_HAND);
    }

    public void nextStratum() {
        this.extractor.nextStratum();
    }

    public void blurBeforeThisStratum() {
        this.extractor.blurBeforeThisStratum();
    }

    public TextureAtlasSprite sprite(final Identifier atlas, final Identifier texture) {
        return this.extractor.getSprite(new SpriteId(atlas, texture));
    }

    public void item(final ItemStack stack, final int x, final int y) {
        this.extractor.item(stack, x, y);
    }

    public void itemDecorations(final Font font, final ItemStack stack, final int x, final int y) {
        this.extractor.itemDecorations(font, stack, x, y);
    }

    public void text(final Font font, final String text, final int x, final int y, final int color, final boolean shadow) {
        this.extractor.text(font, text, x, y, color, shadow);
    }

    public void blitSprite(final Identifier sprite, final int x, final int y, final int width, final int height) {
        this.extractor.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height);
    }

    public DLTexture texture(final Identifier id) {
        final var texture = Minecraft.getInstance().getTextureManager().getTexture(id);
        return DLTexture.wrap(texture.getTextureView(), texture.getSampler());
    }

    public void widget(final AbstractWidget widget, final int mouseX, final int mouseY, final float delta) {
        widget.extractRenderState(this.extractor, mouseX, mouseY, delta);
    }

    public boolean hudHidden() {
        return Minecraft.getInstance().gui.hud.isHidden();
    }

    public void extractHud() {
        final Minecraft minecraft = Minecraft.getInstance();
        minecraft.gui.hud.extractRenderState(this.extractor, minecraft.getDeltaTracker());
    }

    public void flushHud() {
    }

    public static boolean vanillaBatching() {
        return true;
    }

    public void submit(final DLElement element) {
        this.extractor.guiRenderState.addGuiElement(vanilla(element));
    }

    public static GuiElementRenderState vanilla(final DLElement element) {
        if (element instanceof final VanillaElement vanilla) {
            return vanilla.state();
        }
        return new VanillaState(element, pipeline(element.kind()), textureSetup(element.texture()), screen(element.scissorArea()), screen(element.bounds()));
    }

    private static TextureSetup textureSetup(@Nullable final DLTexture texture) {
        if (texture == null) {
            return TextureSetup.noTexture();
        }
        return TextureSetup.singleTexture(texture.view(), texture.sampler() != null ? texture.sampler() : RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
    }

    private static RenderPipeline pipeline(final DLElementKind kind) {
        return switch (kind) {
            case FLAT -> RenderPipelines.GUI;
            case INVERT -> RenderPipelines.GUI_INVERT;
            case TEXTURED, ROUNDED_TEXTURED -> RenderPipelines.GUI_TEXTURED;
            case PREMULTIPLIED -> RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA;
            case GRAYSCALE -> RenderPipelines.GUI_TEXT_GRAYSCALE;
            case CORNER -> cornerPipeline();
            case CHECKER -> checkerPipeline();
            case BITMAP_TEXT -> bitmapTextPipeline();
            case BITMAP_TEXT_PIXEL -> pixelTextPipeline();
        };
    }

    private static RenderPipeline bitmapTextPipeline() {
        if (bitmapTextPipeline == null) {
            bitmapTextPipeline = textPipeline("pipeline/gui_bitmap_text", "program/bitmap_text");
        }
        return bitmapTextPipeline;
    }

    private static RenderPipeline pixelTextPipeline() {
        if (pixelTextPipeline == null) {
            pixelTextPipeline = textPipeline("pipeline/gui_bitmap_text_pixel", "program/bitmap_text_pixel");
        }
        return pixelTextPipeline;
    }

    private static RenderPipeline textPipeline(final String location, final String fragment) {
        final RenderPipeline pipeline = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath("dapiculib", location))
            .withVertexShader(Identifier.fromNamespaceAndPath("dapiculib", "core/msdf_text"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("dapiculib", fragment))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION).withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS).withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .build();
        RenderSystem.getCompiledPipeline(pipeline);
        return pipeline;
    }

    private static RenderPipeline cornerPipeline() {
        if (cornerPipeline == null) {
            cornerPipeline = RenderPipeline.builder()
                .withLocation(Identifier.fromNamespaceAndPath("dapiculib", "pipeline/rounded_gradient_rect"))
                .withVertexShader(Identifier.fromNamespaceAndPath("dapiculib", "core/rounded_corner"))
                .withFragmentShader(Identifier.fromNamespaceAndPath("dapiculib", "program/rounded_corner"))
                .withBindGroupLayout(BindGroupLayouts.PROJECTION).withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                .build();
            RenderSystem.getCompiledPipeline(cornerPipeline);
        }
        return cornerPipeline;
    }

    private static RenderPipeline checkerPipeline() {
        if (checkerPipeline == null) {
            checkerPipeline = RenderPipeline.builder()
                .withLocation(Identifier.fromNamespaceAndPath("dapiculib", "pipeline/rounded_checker"))
                .withVertexShader(Identifier.fromNamespaceAndPath("dapiculib", "core/rounded_corner"))
                .withFragmentShader(Identifier.fromNamespaceAndPath("dapiculib", "program/rounded_checker"))
                .withBindGroupLayout(BindGroupLayouts.PROJECTION).withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                .build();
            RenderSystem.getCompiledPipeline(checkerPipeline);
        }
        return checkerPipeline;
    }

    private record VanillaState(DLElement element, RenderPipeline pipeline, TextureSetup textureSetup, @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds) implements GuiElementRenderState {
        @Override
        public void buildVertices(final VertexConsumer consumer) {
            this.element.emit(new ConsumerSink(consumer));
        }
    }

    private record ConsumerSink(VertexConsumer consumer) implements DLVertexSink {
        @Override
        public DLVertexSink vertex(final float x, final float y) {
            this.consumer.addVertex(x, y, 0f);
            return this;
        }

        @Override
        public DLVertexSink uv(final float u, final float v) {
            this.consumer.setUv(u, v);
            return this;
        }

        @Override
        public DLVertexSink color(final int argb) {
            this.consumer.setColor(argb);
            return this;
        }
    }
}
