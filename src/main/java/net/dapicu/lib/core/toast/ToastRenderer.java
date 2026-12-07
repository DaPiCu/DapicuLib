package net.dapicu.lib.core.toast;

import net.dapicu.lib.core.platform.DLClient;
import net.dapicu.lib.core.render.TextQueueMark;
import net.dapicu.lib.core.render.DLRenderSystem;
import net.dapicu.lib.core.DaPiCuLib;
import net.dapicu.lib.core.gui.DLScreen;
import net.dapicu.lib.core.gui.DaPiCuLibPanelScreen;
import net.dapicu.lib.core.render.DLGraphics2D;
import net.dapicu.lib.core.render.font.Fonts;

import java.util.List;

public final class ToastRenderer {
    private static final float MARGIN = 9f;
    private static final float GAP = 6f;
    private static final float PANEL_DROP = 6f;

    private ToastRenderer() {
    }

    public static void render(final DLGraphics2D graphics, final float topInset) {
        if (Fonts.SFPRO_DISPLAY == null || Fonts.SFPRO_DISPLAY_BOLD == null) {
            return;
        }
        if (DLClient.overlay() != null) {
            return;
        }
        final DLToastManager toasts = DaPiCuLib.getInstance().getToastManager();
        final List<ToastCard> cards = toasts.beginFrame();
        if (!cards.isEmpty()) {
            extractOnTop(graphics, cards, topInset);
        }
        toasts.endFrame();
    }

    private static void extractOnTop(final DLGraphics2D graphics, final List<ToastCard> cards, final float topInset) {
        final TextQueueMark textMark = DLRenderSystem.textMark();
        DLRenderSystem.contentStratum().beginTop();
        try {
            extract(graphics, cards, topInset);
        } finally {
            DLRenderSystem.contentStratum().endTop();
            DLRenderSystem.markTopText(textMark);
        }
    }

    private static void extract(final DLGraphics2D graphics, final List<ToastCard> cards, final float topInset) {
        final float dt = DLRenderSystem.frameDeltaSeconds();
        final float scale = DLScreen.uiScaleFactor();
        final float margin = MARGIN * scale;
        final float gap = GAP * scale;
        final float windowWidth = graphics.guiWidth();
        final float available = Math.max(1f, windowWidth - margin * 2f);
        final ToastCorner corner = DaPiCuLib.getInstance().getAppearancePage().toastCorner();
        final float panelDrop = DLClient.screen() instanceof DaPiCuLibPanelScreen ? PANEL_DROP * scale : 0f;
        float y = (corner.isRight() ? topInset : 0f) + margin + panelDrop;
        final float cardScale = scale * DaPiCuLib.getInstance().getAppearancePage().toastSizeScale();
        for (final ToastCard card : cards) {
            card.measure(cardScale, available);
            card.update(dt, y);
            y += (card.height() + gap) * card.occupancy();
        }
        for (final ToastCard card : cards) {
            card.extract(graphics, windowWidth, margin, corner);
        }
    }
}
