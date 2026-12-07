package net.dapicu.lib.core.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

@FunctionalInterface
public interface DLGeometry {
    void emit(PoseStack matrices, VertexConsumer buffer);
}
