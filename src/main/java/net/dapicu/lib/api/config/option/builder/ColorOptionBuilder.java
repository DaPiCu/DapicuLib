package net.dapicu.lib.api.config.option.builder;

import net.dapicu.lib.api.config.value.DLColor;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ColorOptionBuilder extends OptionBuilder<DLColor, ColorOptionBuilder> {
    private boolean alphaEditable = true;
    private boolean chromaEditable = true;

    public ColorOptionBuilder(final String name, final Supplier<DLColor> getter, final DLColor defaultValue, final Consumer<DLColor> setter) {
        super(name, getter, defaultValue, setter);
    }

    public ColorOptionBuilder disableAlpha() {
        this.alphaEditable = false;
        return this;
    }

    public ColorOptionBuilder disableChroma() {
        this.chromaEditable = false;
        return this;
    }

    @Override
    public boolean alphaEditable() {
        return this.alphaEditable;
    }

    @Override
    public boolean chromaEditable() {
        return this.chromaEditable;
    }

    @Override
    public Class<DLColor> valueType() {
        return DLColor.class;
    }
}
