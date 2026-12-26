package com.aghabanafshi.iraniancars.client.animation;

import com.aghabanafshi.iraniancars.client.model.VehicleModelFactory;
import com.aghabanafshi.iraniancars.entity.VehicleEntity;
import com.aghabanafshi.iraniancars.registry.VehicleType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.function.Consumer;

/**
 * First-person driver view: camera at the driver's eye, looking through the
 * real windshield at the real road.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public final class DriverView {

    private DriverView() {}

    public static boolean isDriving(Entity entity) {
        return entity != null && entity.getVehicle() instanceof VehicleEntity;
    }

    public static VehicleEntity vehicle(Entity entity) {
        return entity.getVehicle() instanceof VehicleEntity v ? v : null;
    }

    /** Driver eye position in world space (car space seat 0 + eye height). */
    public static Vec3d eyePos(VehicleEntity vehicle, float tickDelta) {
        VehicleType type = vehicle.vehicleType();
        Vec3d seat = vehicle.seatOffsetInUnits(0, type);
        // Eye height: above the seat, below the roof line
        double eyeCarY = type.height * 0.62;
        double carX = seat.x;
        double carZ = seat.z - 1.5; // slightly forward toward the dash
        double carY = eyeCarY;
        float yawRad = vehicle.getYaw(tickDelta) * MathHelper.RADIANS_PER_DEGREE;
        double rx = carX * MathHelper.cos(yawRad) + carZ * MathHelper.sin(yawRad);
        double rz = -carX * MathHelper.sin(yawRad) + carZ * MathHelper.cos(yawRad);
        double scale = 1.0 / 16.0;
        double x = vehicle.getLerpedPos(tickDelta).x + rx * scale;
        double y = vehicle.getLerpedPos(tickDelta).y + carY * scale + 0.10;
        double z = vehicle.getLerpedPos(tickDelta).z + rz * scale;
        return new Vec3d(x, y, z);
    }

    public static void applyCamera(Entity focused, float tickDelta,
                                   Consumer<Vec3d> setPos, Consumer2 setRot) {
        VehicleEntity vehicle = vehicle(focused);
        if (vehicle == null) return;
        setPos.accept(eyePos(vehicle, tickDelta));
        // Player still looks around freely; yaw relative to the vehicle body
        float playerYaw = focused.getYaw(tickDelta);
        float playerPitch = focused.getPitch(tickDelta);
        setRot.accept(playerYaw, playerPitch);
    }

    @FunctionalInterface
    public interface Consumer2 {
        void accept(float a, float b);
    }
}
