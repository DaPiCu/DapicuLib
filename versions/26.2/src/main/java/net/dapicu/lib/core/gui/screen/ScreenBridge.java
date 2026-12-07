package net.dapicu.lib.core.gui.screen;

import net.dapicu.lib.core.render.GuiContext;
import net.dapicu.lib.core.render.DLGraphics2D;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public abstract class ScreenBridge extends Screen {
    protected ScreenBridge(final Component title) {
        super(title);
    }

    @Override
    public final void extractRenderState(final GuiGraphicsExtractor extractor, final int mouseX, final int mouseY, final float delta) {
        this.renderFrame(GuiContext.graphics(extractor), mouseX, mouseY, delta);
    }

    protected abstract void renderFrame(DLGraphics2D graphics, int mouseX, int mouseY, float delta);

    protected final void renderChildren(final DLGraphics2D graphics, final int mouseX, final int mouseY, final float delta) {
        super.extractRenderState(graphics.context().extractor(), mouseX, mouseY, delta);
    }

    @Override
    protected final void extractBlurredBackground(final GuiGraphicsExtractor extractor) {
        this.extractBlurredBackground(GuiContext.graphics(extractor));
    }

    protected void extractBlurredBackground(final DLGraphics2D graphics) {
        super.extractBlurredBackground(graphics.context().extractor());
    }

    @Override
    public final void extractBackground(final GuiGraphicsExtractor extractor, final int mouseX, final int mouseY, final float delta) {
        this.extractBackground(GuiContext.graphics(extractor), mouseX, mouseY, delta);
    }

    protected void extractBackground(final DLGraphics2D graphics, final int mouseX, final int mouseY, final float delta) {
        super.extractBackground(graphics.context().extractor(), mouseX, mouseY, delta);
    }

    protected final void extractPanorama(final DLGraphics2D graphics, final float delta) {
        super.extractPanorama(graphics.context().extractor(), delta);
    }

    protected final void extractScreenBlur(final DLGraphics2D graphics, final float delta) {
        this.extractBlurredBackground(graphics.context().extractor());
    }

    @Override
    public final void extractTransparentBackground(final GuiGraphicsExtractor extractor) {
        this.extractTransparentBackground(GuiContext.graphics(extractor));
    }

    protected void extractTransparentBackground(final DLGraphics2D graphics) {
    }

    @Override
    protected final void extractMenuBackground(final GuiGraphicsExtractor extractor, final int x, final int y, final int width, final int height) {
        this.extractMenuBackground(GuiContext.graphics(extractor), x, y, width, height);
    }

    protected void extractMenuBackground(final DLGraphics2D graphics, final int x, final int y, final int width, final int height) {
        super.extractMenuBackground(graphics.context().extractor(), x, y, width, height);
    }
}
