package net.dapicu.lib.core.gui.widget.options;

import net.dapicu.lib.api.config.option.Option;
import net.dapicu.lib.core.gui.DaPiCuLibPanelScreen;
import net.dapicu.lib.core.gui.liquid.LiquidRect;
import net.dapicu.lib.core.gui.modal.PopoverHost;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public record RowContext(Consumer<Option<?>> onFocusDescription, BiConsumer<LiquidRect, PopoverHost.PopoverContent> onOpenPopover, BiConsumer<LiquidRect, PopoverHost.PopoverContent> onOpenCenteredPopover, OpenAt onOpenPopoverAt, Runnable onClosePopover, int cardLayer) {
    public static final int DEFAULT_CARD_LAYER = DaPiCuLibPanelScreen.PANEL_LAYER + 1;

    public RowContext(final Consumer<Option<?>> onFocusDescription, final BiConsumer<LiquidRect, PopoverHost.PopoverContent> onOpenPopover, final BiConsumer<LiquidRect, PopoverHost.PopoverContent> onOpenCenteredPopover, final OpenAt onOpenPopoverAt, final Runnable onClosePopover) {
        this(onFocusDescription, onOpenPopover, onOpenCenteredPopover, onOpenPopoverAt, onClosePopover, DEFAULT_CARD_LAYER);
    }

    public interface OpenAt {
        void accept(LiquidRect anchor, float x, float y, PopoverHost.PopoverContent content);
    }
}
