package com.aghabanafshi.iraniancars.client.gui;

import com.aghabanafshi.iraniancars.client.model.VehicleModel;
import com.aghabanafshi.iraniancars.client.model.VehicleModelFactory;
import com.aghabanafshi.iraniancars.registry.VehicleType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

/**
 * Renders a rotating 3D vehicle preview inside GUI screens.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public final class VehiclePreviewRenderer {

    private VehiclePreviewRenderer() {}

    public static void draw(net.minecraft.client.gui.DrawContext context, VehicleType type, int wheelStyle,
                            int paint, float angleDeg, int x, int y, float scale) {
        MinecraftClient mc = MinecraftClient.getInstance();
        MatrixStack matrices = context.getMatrices();
        VehicleModel model = VehicleModelFactory.get(type, wheelStyle);

        VertexConsumerProvider.Immediate immediate =
                VertexConsumerProvider.immediate(new BufferAllocator(1024 * 256));

        matrices.push();
        matrices.translate(x, y, 150);
        matrices.scale(scale, -scale, scale);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(angleDeg));

        float rotRad = (angleDeg * 3) % 360 * net.minecraft.util.math.MathHelper.RADIANS_PER_DEGREE;
        model.wheelFL.pitch = rotRad; model.wheelFR.pitch = rotRad;
        model.wheelRL.pitch = rotRad; model.wheelRR.pitch = rotRad;

        VertexConsumer bodyVc = immediate.getBuffer(RenderLayer.getEntityCutoutNoCull(VehicleModelFactory.BODY_TEXTURE));
        model.body.render(matrices, bodyVc, 0xF000F0, 0, paint | 0xFF000000);
        VertexConsumer detailVc = immediate.getBuffer(RenderLayer.getEntityCutoutNoCull(VehicleModelFactory.DETAIL_TEXTURE));
        model.detail.render(matrices, detailVc, 0xF000F0, 0, -1);
        VertexConsumer glassVc = immediate.getBuffer(RenderLayer.getEntityTranslucent(VehicleModelFactory.GLASS_TEXTURE));
        model.glass.render(matrices, glassVc, 0xF000F0, 0, 0x5FFFFFFF);

        immediate.draw();
        matrices.pop();
    }
}
