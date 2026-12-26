package com.aghabanafshi.iraniancars.mixin;

import com.aghabanafshi.iraniancars.client.animation.DriverView;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Places the first-person camera at the driver's eye position inside the cabin.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
@Mixin(Camera.class)
public abstract class CameraMixin {

    @Shadow protected abstract void setPos(double x, double y, double z);
    @Shadow protected abstract void setPos(net.minecraft.util.math.Vec3d pos);
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update", at = @At("TAIL"))
    private void iraniancars$driverCamera(ClientWorld world, Entity focusedEntity, boolean thirdPerson,
                                          boolean inverseView, float tickDelta, CallbackInfo ci) {
        if (thirdPerson || inverseView) return;
        DriverView.applyCamera(focusedEntity, tickDelta, this::setPosVec, this::setRot);
    }

    // functional bridges so DriverView stays mixin-free
    private void setPosVec(net.minecraft.util.math.Vec3d p) { this.setPos(p); }
    private void setRot(float yaw, float pitch) { this.setRotation(yaw, pitch); }
}
