package com.aghabanafshi.iraniancars.client.sound;

import com.aghabanafshi.iraniancars.entity.VehicleEntity;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.MathHelper;

/**
 * Looping engine sound that follows the vehicle and pitches with RPM.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public class EngineLoopSound extends MovingSoundInstance {
    private final VehicleEntity vehicle;
    private final boolean driver;

    public EngineLoopSound(VehicleEntity vehicle, SoundEvent loop, boolean driver) {
        super(loop, SoundCategory.NEUTRAL, SoundInstance.createRandom());
        this.vehicle = vehicle;
        this.driver = driver;
        this.repeat = true;
        this.repeatDelay = 0;
        this.attenuationType = SoundInstance.AttenuationType.LINEAR;
        this.x = vehicle.getX();
        this.y = vehicle.getY();
        this.z = vehicle.getZ();
        this.volume = 0.9f;
        this.pitch = 1.0f;
        this.relative = false;
    }

    @Override
    public void tick() {
        if (vehicle == null || !vehicle.isAlive() || !vehicle.engineOn()) {
            this.setDone();
            return;
        }
        this.x = vehicle.getX();
        this.y = vehicle.getY();
        this.z = vehicle.getZ();
        float rpm = vehicle.rpm();
        // 800 idle .. 7000 redline
        float frac = MathHelper.clamp((rpm - 800) / 6200f, 0, 1.2f);
        this.pitch = 0.55f + frac * 0.95f;
        this.volume = driver ? 0.85f : 0.55f;
    }
}
