package com.aghabanafshi.iraniancars.client.render;

import com.aghabanafshi.iraniancars.client.model.VehicleModel;
import com.aghabanafshi.iraniancars.client.model.VehicleModelFactory;
import com.aghabanafshi.iraniancars.entity.VehicleEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/**
 * Vehicle renderer: painted shell + unpainted details + transparent glass.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public class VehicleRenderer extends EntityRenderer<VehicleEntity, VehicleRenderState> {

    public VehicleRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.9f;
        this.shadowOpacity = 0.6f;
    }

    @Override
    public VehicleRenderState createRenderState() {
        return new VehicleRenderState();
    }

    @Override
    public void updateRenderState(VehicleEntity entity, VehicleRenderState state, float tickDelta) {
        super.updateRenderState(entity, state, tickDelta);
        state.type = entity.vehicleType();
        state.paint = entity.paint();
        state.tint = entity.tint();
        state.wheelStyle = entity.wheelStyle();
        state.bodyYaw = entity.getYaw(tickDelta);
        state.wheelRotation = entity.wheelRotation();
        state.steerAngle = entity.steerAngle();
        state.doorOpen = entity.isDoorOpen();
        state.lights = entity.lightsOn();
        state.brake = entity.brakeOn();
        state.signal = entity.signal();
        state.engineOn = entity.engineOn();
        state.plate = entity.plate();
        state.customName = entity.vehicleName();
        state.speedKmh = entity.speedKmh();
        state.gear = entity.gear();
        state.transMode = entity.transmissionMode();
        if (entity.hasCustomName()) {
            state.displayName = entity.getCustomName();
        }
    }

    @Override
    public void render(VehicleRenderState state, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        matrices.push();
        // Model space: y=24 is the ground; front of the car is -Z
        matrices.translate(0, 1.5, 0);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180 - state.bodyYaw));
        // Suspension bob for a bit of life at speed
        float speedFactor = Math.min(state.speedKmh / 120f, 1f);
        matrices.translate(0, MathHelper.sin(state.age * 0.6f) * 0.012f * speedFactor, 0);

        VehicleModel model = VehicleModelFactory.get(state.type, state.wheelStyle);
        animate(state, model);

        Identifier bodyTex = VehicleModelFactory.BODY_TEXTURE;
        Identifier detailTex = VehicleModelFactory.DETAIL_TEXTURE;
        Identifier glassTex = VehicleModelFactory.GLASS_TEXTURE;

        // Painted body + doors (tinted with the vehicle paint color)
        VertexConsumer bodyVc = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(bodyTex));
        model.body.render(matrices, bodyVc, light, 0, state.paint | 0xFF000000);

        // Details, interior, wheels (no tint)
        VertexConsumer detailVc = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(detailTex));
        model.detail.render(matrices, detailVc, light, 0, -1);

        // Transparent glass — actual translucent geometry, interior visible through it
        VertexConsumer glassVc = consumers.getBuffer(RenderLayer.getEntityTranslucent(glassTex));
        model.glass.render(matrices, glassVc, light, 0, tintAlpha(state.tint));

        matrices.pop();
        super.render(state, matrices, consumers, light);
    }

    private static int tintAlpha(int tint) {
        // Window tint darkens the glass; 0 = clear
        if (tint == 0) return 0x5FFFFFFF;
        int shade = 0x38 - Math.min(0x30, Math.max(0, (tint >> 4) & 0x3F) >> 2);
        return (0x20 + shade / 2) << 24 | 0x1E1E28;
    }

    private void animate(VehicleRenderState state, VehicleModel model) {
        float rotRad = state.wheelRotation * MathHelper.RADIANS_PER_DEGREE;
        float steerRad = state.steerAngle * 0.55f;
        model.wheelFL.roll = 0; model.wheelFL.pitch = rotRad; model.wheelFL.yaw = steerRad;
        model.wheelFR.roll = 0; model.wheelFR.pitch = rotRad; model.wheelFR.yaw = steerRad;
        model.wheelRL.roll = 0; model.wheelRL.pitch = rotRad; model.wheelRL.yaw = 0;
        model.wheelRR.roll = 0; model.wheelRR.pitch = rotRad; model.wheelRR.yaw = 0;
        // Steering wheel turns with the front wheels
        model.steeringWheel.roll = -state.steerAngle * 2.6f;
        // Doors swing open
        float doorAngle = state.doorOpen * 1.05f;
        model.doorLeft.yaw = -doorAngle;
        model.doorRight.yaw = doorAngle;
    }

    @Override
    protected boolean hasLabel(VehicleEntity entity, double distance) {
        return entity.hasCustomName();
    }

    @Override
    protected Text getDisplayName(VehicleEntity entity) {
        return entity.getCustomName();
    }
}
