package com.aghabanafshi.iraniancars.client.render;

import com.aghabanafshi.iraniancars.registry.VehicleType;
import net.minecraft.client.render.entity.state.EntityRenderState;

/**
 * Render state for vehicles (1.21.5 state-based rendering).
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public class VehicleRenderState extends EntityRenderState {
    public VehicleType type;
    public int paint;
    public int tint;          // window tint (0 = clear)
    public int wheelStyle;
    public float bodyYaw;
    public float wheelRotation;
    public float steerAngle;
    public float doorOpen;    // 0..1
    public boolean lights;
    public boolean brake;
    public int signal;
    public boolean engineOn;
    public String plate;
    public String customName;
    public float speedKmh;
    public int gear;
    public int transMode;
}
