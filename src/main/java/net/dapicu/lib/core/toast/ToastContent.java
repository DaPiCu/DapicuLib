package net.dapicu.lib.core.toast;

import net.dapicu.lib.core.render.DLGraphics2D;

public interface ToastContent {

    float width(float uiScale);

    float height(float uiScale);

    void extract(DLGraphics2D graphics, float x, float y, float width, float height, float alpha, float uiScale, int layer);
}
