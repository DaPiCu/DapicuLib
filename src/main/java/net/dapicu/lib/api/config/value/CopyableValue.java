package net.dapicu.lib.api.config.value;

public interface CopyableValue<T extends CopyableValue<T>> {
    T copy();
}
