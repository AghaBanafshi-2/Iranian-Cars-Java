package com.aghabanafshi.iraniancars.mixin;

import com.aghabanafshi.iraniancars.client.animation.SteerStateProvider;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * Adds a driving/steer field to the player render state.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
@Mixin(PlayerEntityRenderState.class)
public abstract class PlayerEntityRenderStateMixin implements SteerStateProvider {

    @Unique
    private float iraniancars$steer = Float.NaN;

    @Unique
    private float iraniancars$doorAnim = 0f;

    @Override
    public float iraniancars$getSteer() {
        return iraniancars$steer;
    }

    @Override
    public void iraniancars$setSteer(float steer) {
        this.iraniancars$steer = steer;
    }
}
