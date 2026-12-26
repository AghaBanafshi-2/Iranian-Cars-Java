package com.aghabanafshi.iraniancars.mixin;

import com.aghabanafshi.iraniancars.client.animation.SteerStateProvider;
import com.aghabanafshi.iraniancars.client.animation.DriverView;
import com.aghabanafshi.iraniancars.entity.VehicleEntity;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Copies the steering state from the driven vehicle into the render state.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Inject(method = "updateRenderState", at = @At("TAIL"))
    private void iraniancars$updateSteerState(net.minecraft.entity.Entity entity,
                                              LivingEntityRenderState state, float tickDelta, CallbackInfo ci) {
        if (state instanceof SteerStateProvider sp) {
            VehicleEntity vehicle = DriverView.vehicle(entity);
            sp.iraniancars$setSteer(vehicle == null ? Float.NaN : vehicle.steerAngle());
        }
    }
}
