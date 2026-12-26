package com.aghabanafshi.iraniancars.mixin;

import com.aghabanafshi.iraniancars.client.animation.SteerStateProvider;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Poses the player's actual arms onto the steering wheel while driving,
 * following the steering angle (uses the player's own skin).
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
@Mixin(PlayerEntityModel.class)
public abstract class PlayerEntityModelMixin {

    @Shadow public final ModelPart rightArm = null;
    @Shadow public final ModelPart leftArm = null;

    @Inject(method = "setAngles(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)V", at = @At("TAIL"))
    private void iraniancars$drivingArms(PlayerEntityRenderState state, CallbackInfo ci) {
        if (!(state instanceof SteerStateProvider sp)) return;
        float steer = sp.iraniancars$getSteer();
        if (Float.isNaN(steer)) return; // not driving a vehicle

        // Both hands on the wheel: arms reach forward and follow the steering angle
        float reach = -1.25f;
        float steerOffset = steer * 0.45f;
        rightArm.pitch = reach;
        leftArm.pitch = reach;
        rightArm.yaw = 0.18f + steerOffset;
        leftArm.yaw = -0.18f + steerOffset;
        rightArm.roll = -0.05f;
        leftArm.roll = 0.05f;
    }
}
