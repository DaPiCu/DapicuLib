package net.dapicu.lib.core.gui.style;

import net.dapicu.lib.core.DaPiCuLib;

public enum UiStyle {
    MODERN,
    MINECRAFT;

    public static UiStyle current() {
        final DaPiCuLib lib = DaPiCuLib.getInstance();
        if (lib == null || lib.getAppearancePage() == null) {
            return MODERN;
        }
        return lib.getAppearancePage().style();
    }

    public static boolean minecraft() {
        return current() == MINECRAFT;
    }
}
