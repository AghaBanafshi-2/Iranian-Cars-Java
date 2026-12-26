package com.aghabanafshi.iraniancars.entity;

import com.aghabanafshi.iraniancars.registry.ModEntities;
import com.aghabanafshi.iraniancars.registry.ModSounds;
import com.aghabanafshi.iraniancars.registry.VehicleType;
import com.aghabanafshi.iraniancars.registry.VehicleTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;
import java.util.UUID;

/**
 * The vehicle entity. Server-authoritative physics; clients render + drive the HUD.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public class VehicleEntity extends Entity {

    // ---------------- Tracked data ----------------
    private static final TrackedData<String> VEHICLE_TYPE = DataTracker.registerData(VehicleEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<Float> SPEED_KMH = DataTracker.registerData(VehicleEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> RPM = DataTracker.registerData(VehicleEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> FUEL = DataTracker.registerData(VehicleEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Integer> GEAR = DataTracker.registerData(VehicleEntity.class, TrackedDataHandlerRegistry.INTEGER); // -1 R, 0 N/P, 1..5
    private static final TrackedData<Integer> TRANS_MODE = DataTracker.registerData(VehicleEntity.class, TrackedDataHandlerRegistry.INTEGER); // 0 manual 1 auto
    private static final TrackedData<Boolean> ENGINE_ON = DataTracker.registerData(VehicleEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> LIGHTS = DataTracker.registerData(VehicleEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> BRAKE = DataTracker.registerData(VehicleEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Integer> SIGNAL = DataTracker.registerData(VehicleEntity.class, TrackedDataHandlerRegistry.INTEGER); // 0 none 1 left 2 right
    private static final TrackedData<Float> STEER = DataTracker.registerData(VehicleEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> WHEEL_ROT = DataTracker.registerData(VehicleEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> DOOR_OPEN = DataTracker.registerData(VehicleEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Integer> PAINT = DataTracker.registerData(VehicleEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> TINT = DataTracker.registerData(VehicleEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> WHEEL_STYLE = DataTracker.registerData(VehicleEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<String> PLATE = DataTracker.registerData(VehicleEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<String> CUSTOM_NAME = DataTracker.registerData(VehicleEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<Boolean> DISPLAY = DataTracker.registerData(VehicleEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    // ---------------- Server-side driver input ----------------
    public float inputThrottle, inputSteer, inputBrake;
    public boolean inputHandbrake;

    /** Server-only simulation state. */
    private double speed; // m/s, signed (negative = reversing)
    private int signalTimer;
    private boolean doorOpen;
    private float doorAnim;
    private UUID ownerUuid;
    /** Index into the owner's garage record list (-1 = not linked). */
    private int recordIndex = -1;

    public VehicleEntity(EntityType<? extends VehicleEntity> type, World world) {
        super(type, world);
    }

    public VehicleEntity(World world, VehicleType type) {
        super(ModEntities.VEHICLE, world);
        this.dataTracker.set(VEHICLE_TYPE, type.id.toString());
        this.dataTracker.set(PAINT, type.paintColor);
        this.dataTracker.set(FUEL, type.fuelCapacity);
        this.dataTracker.set(TRANS_MODE, type.transmission == VehicleType.Transmission.MANUAL ? 0 : 1);
    }

    // ---------------- Type lookup ----------------
    public VehicleType vehicleType() {
        String s = this.dataTracker.get(VEHICLE_TYPE);
        VehicleType t = s == null ? null : VehicleTypes.get(Identifier.tryParse(s));
        if (t == null) t = VehicleTypes.byPath("peugeot_405_glx");
        return t;
    }

    // ---------------- Data tracker init ----------------
    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(VEHICLE_TYPE, "iraniancars:peugeot_405_glx");
        builder.add(SPEED_KMH, 0.0f);
        builder.add(RPM, 0.0f);
        builder.add(FUEL, 50.0f);
        builder.add(GEAR, 0);
        builder.add(TRANS_MODE, 1);
        builder.add(ENGINE_ON, false);
        builder.add(LIGHTS, false);
        builder.add(BRAKE, false);
        builder.add(SIGNAL, 0);
        builder.add(STEER, 0.0f);
        builder.add(WHEEL_ROT, 0.0f);
        builder.add(DOOR_OPEN, 0.0f);
        builder.add(PAINT, 0xFFFFFFFF);
        builder.add(TINT, 0);
        builder.add(WHEEL_STYLE, 0);
        builder.add(PLATE, "");
        builder.add(CUSTOM_NAME, "");
        builder.add(DISPLAY, false);
    }

    // ---------------- Physics (server side) ----------------
    @Override
    public void tick() {
        super.tick();
        VehicleType type = vehicleType();

        if (this.dataTracker.get(DISPLAY)) {
            return; // static dealership display car: no physics
        }

        if (!this.getWorld().isClient) {
            serverTick(type);
        }

        // Door animation
        doorAnim = MathHelper.stepTowards(doorAnim, doorOpen ? 1.0f : 0.0f, 0.15f);
        this.dataTracker.set(DOOR_OPEN, doorAnim);
    }

    private void serverTick(VehicleType type) {
        boolean engineOn = this.dataTracker.get(ENGINE_ON);
        boolean driverControlled = !this.getPassengerList().isEmpty();
        float fuel = this.dataTracker.get(FUEL);

        boolean automatic = this.dataTracker.get(TRANS_MODE) == 1;
        int gear = this.dataTracker.get(GEAR);

        double maxSpeed = type.maxSpeedKmh / 3.6;

        // ---- Automatic transmission ----
        if (automatic && engineOn) {
            if (speed > 0.5) {
                gear = Math.max(1, Math.min(5, (int) (1 + (speed / Math.max(maxSpeed, 0.01)) * 4.4)));
            } else if (speed < -0.5) {
                gear = -1;
            } else if (inputThrottle < 0) {
                gear = -1;
            } else if (speed <= 0.5) {
                gear = 0;
            }
        }

        // ---- Acceleration ----
        double accel = 0;
        boolean brake = inputBrake > 0.05f || inputHandbrake;
        this.dataTracker.set(BRAKE, brake && Math.abs(speed) > 0.05);

        if (engineOn && fuel > 0 && driverControlled) {
            if (gear == -1) {
                if (inputThrottle < 0) accel = -type.acceleration * 0.5;
            } else if (gear >= 1) {
                double gearMax = maxSpeed * gearMaxFraction(gear);
                if (speed < gearMax) {
                    accel = type.acceleration * inputThrottle * (1.15 - (speed / Math.max(maxSpeed, 0.01)) * 0.9);
                }
            }
        }

        // ---- Braking / drag ----
        if (brake) {
            if (speed > 0) accel -= type.braking * inputBrake;
            else if (speed < 0) accel += type.braking * inputBrake;
        }
        accel -= speed * 0.45 + Math.signum(speed) * (0.8 + type.mass / 4000.0);

        speed += accel * 0.05; // 20 TPS
        if (brake && Math.abs(speed) < 0.25 && inputThrottle == 0) speed = 0;
        if (Math.abs(speed) < 0.05 && accel == 0) speed = 0;
        speed = MathHelper.clamp(speed, -maxSpeed * 0.35, maxSpeed);

        // ---- Steering ----
        float steer = MathHelper.clamp(inputSteer, -1, 1);
        double speedFactor = Math.min(Math.abs(speed) / 3.0, 1.0) / (1.0 + Math.abs(speed) / 22.0);
        double yawRate = steer * 48.0 * type.grip * speedFactor * (speed < 0 ? -1 : 1);
        if (Math.abs(speed) > 0.05) {
            this.setYaw((float) (this.getYaw() - yawRate * 0.05));
            this.velocityDirty = true;
        }
        this.dataTracker.set(STEER, steer);

        // ---- Fuel ----
        if (engineOn && Math.abs(speed) > 0.1) {
            double kmPerTick = Math.abs(speed) * 0.05 / 1000.0;
            fuel = Math.max(0, fuel - (float) (kmPerTick * type.fuelConsumption));
            this.dataTracker.set(FUEL, fuel);
        }

        // ---- Wheel rotation ----
        double wheelCirc = 2 * Math.PI * (type.wheelRadius / 16.0);
        float rot = (this.dataTracker.get(WHEEL_ROT) + (float) Math.toDegrees(speed * 0.05 / wheelCirc)) % 360;
        this.dataTracker.set(WHEEL_ROT, rot);

        // ---- RPM ----
        double rpm = 0;
        if (engineOn) {
            if (gear >= 1 && speed > 0.2) {
                double frac = speed / Math.max(maxSpeed * gearMaxFraction(gear), 0.01);
                rpm = 900 + MathHelper.clamp(frac, 0, 1.3) * 6100;
            } else if (gear == -1 && speed < -0.2) {
                rpm = 900 + Math.min(Math.abs(speed) / (maxSpeed * 0.3), 1.2) * 5500;
            } else {
                rpm = 800 + Math.abs(inputThrottle) * 3800;
            }
        }
        this.dataTracker.set(RPM, (float) rpm);
        this.dataTracker.set(SPEED_KMH, (float) Math.abs(speed * 3.6));
        this.dataTracker.set(GEAR, gear);

        // ---- Movement ----
        if (Math.abs(speed) > 0.001) {
            Vec3d dir = Vec3d.fromPolar(0, this.getYaw());
            double v = speed * 0.05;
            double vy = this.getVelocity().y;
            if (!this.isOnGround()) vy -= 0.03;
            this.move(MovementType.SELF, new Vec3d(dir.x * v, vy, dir.z * v));
            if (this.horizontalCollision) speed *= 0.25;
        }

        // ---- Turn signal auto-cancel ----
        if (this.dataTracker.get(SIGNAL) != 0) {
            signalTimer++;
            if (signalTimer > 1200) this.dataTracker.set(SIGNAL, 0);
        } else {
            signalTimer = 0;
        }
    }

    /** Fraction of max speed reachable in gear g (1..5). */
    private double gearMaxFraction(int g) {
        return Math.min(1.0, 0.22 + 0.19 * g);
    }

    // ---------------- Seats ----------------
    /** Seat offsets in car space (units, 16 = 1 block). Front = -Z. */
    public Vec3d seatOffsetInUnits(int index, VehicleType type) {
        float halfW = type.width / 2;
        float frontSeatZ = -type.length * 0.5f + type.hoodLength * type.length + 9;
        float rearSeatZ = frontSeatZ + 13;
        int i = Math.min(index, type.seatCount - 1);
        return switch (i) {
            case 0 -> new Vec3d(-halfW + 6.5, 0, frontSeatZ);
            case 1 -> new Vec3d(halfW - 6.5, 0, frontSeatZ);
            case 2 -> new Vec3d(-halfW + 6.5, 0, rearSeatZ);
            case 3 -> new Vec3d(halfW - 6.5, 0, rearSeatZ);
            default -> new Vec3d(0, 0, rearSeatZ);
        };
    }

    public int seatCount() { return vehicleType().seatCount; }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        if (this.dataTracker.get(DISPLAY)) return false;
        return this.getPassengerList().size() < seatCount();
    }

    @Override
    protected void updatePassengerPosition(Entity passenger, PositionUpdater updater) {
        VehicleType type = vehicleType();
        int idx = this.getPassengerList().indexOf(passenger);
        if (idx < 0) idx = 0;
        Vec3d seat = seatOffsetInUnits(idx, type);
        float scale = 1.0f / 16.0f;
        float yawRad = this.getYaw() * MathHelper.RADIANS_PER_DEGREE;
        double rx = seat.x * MathHelper.cos(yawRad) + seat.z * MathHelper.sin(yawRad);
        double rz = -seat.x * MathHelper.sin(yawRad) + seat.z * MathHelper.cos(yawRad);
        updater.accept(passenger, this.getX() + rx * scale, this.getY() + seat.y * scale, this.getZ() + rz * scale);
    }

    @Override
    public void onPassengerLookAround(Entity passenger) {
        passenger.setBodyYaw(this.getYaw());
    }

    @Override
    public LivingEntity getControllingPassenger() {
        List<Entity> list = this.getPassengerList();
        if (!list.isEmpty() && list.get(0) instanceof LivingEntity living) return living;
        return null;
    }

    /** The first passenger (driver), or null. */
    public PlayerEntity getDriver() {
        List<Entity> list = this.getPassengerList();
        if (!list.isEmpty() && list.get(0) instanceof PlayerEntity p) return p;
        return null;
    }

    public boolean isDriver(PlayerEntity player) {
        return player != null && !this.getPassengerList().isEmpty() && this.getPassengerList().get(0) == player;
    }

    // ---------------- Interaction ----------------
    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (this.dataTracker.get(DISPLAY)) {
            if (!this.getWorld().isClient && player instanceof ServerPlayerEntity sp) {
                com.aghabanafshi.iraniancars.dealership.DealershipManager.openDealershipScreen(sp);
            }
            return ActionResult.SUCCESS;
        }
        if (!this.getWorld().isClient) {
            tryAddPassenger(player);
        }
        return ActionResult.SUCCESS;
    }

    /** Server-side: seat the player in the first free seat. */
    public boolean tryAddPassenger(PlayerEntity player) {
        if (this.dataTracker.get(DISPLAY)) return false;
        if (this.getPassengerList().contains(player)) return false;
        if (this.getPassengerList().size() >= seatCount()) return false;
        player.startRiding(this, true);
        setDoorOpen(true);
        playDoorSound(true);
        return true;
    }

    public void removePassengerSafely(Entity passenger) {
        if (passenger == null) return;
        passenger.stopRiding();
        setDoorOpen(false);
        playDoorSound(false);
    }

    // ---------------- Controls (server API used by network handlers) ----------------
    public void setDoorOpen(boolean open) { this.doorOpen = open; }
    public void toggleDoor() { this.doorOpen = !this.doorOpen; }

    public void setEngineOn(boolean on) {
        if (on && this.dataTracker.get(FUEL) <= 0.01f) return;
        this.dataTracker.set(ENGINE_ON, on);
        if (!on) this.dataTracker.set(RPM, 0f);
        VehicleType t = vehicleType();
        this.getWorld().playSound(null, this.getBlockPos(),
                on ? ModSounds.engineStart(t.engineFamily) : ModSounds.engineStop(t.engineFamily),
                getSoundCategory(), 1.0f, 1.0f);
    }

    public void cycleGear(int delta) {
        if (this.dataTracker.get(TRANS_MODE) == 1) return; // automatic: no manual shifting
        int g = this.dataTracker.get(GEAR);
        if (g < 0) { this.dataTracker.set(GEAR, 0); return; }
        int next = MathHelper.clamp(g + delta, 1, 5);
        this.dataTracker.set(GEAR, next);
        this.getWorld().playSound(null, this.getBlockPos(), ModSounds.GEAR_SHIFT, getSoundCategory(), 0.7f, 1.0f);
    }

    public void setReverse(boolean reverse) {
        this.dataTracker.set(GEAR, reverse ? -1 : 0);
    }

    public void setNeutral() { this.dataTracker.set(GEAR, 0); }
    public void setPark() { this.dataTracker.set(GEAR, 0); this.dataTracker.set(SPEED_KMH, 0f); }

    public void toggleLights() { this.dataTracker.set(LIGHTS, !this.dataTracker.get(LIGHTS)); }

    public void cycleSignal(int dir) {
        int cur = this.dataTracker.get(SIGNAL);
        this.dataTracker.set(SIGNAL, cur == dir ? 0 : dir);
        signalTimer = 0;
    }

    public void setTransmissionMode(int mode) {
        this.dataTracker.set(TRANS_MODE, MathHelper.clamp(mode, 0, 1));
    }

    public void honk() {
        this.getWorld().playSound(null, this.getBlockPos(), ModSounds.HORN, getSoundCategory(), 1.4f, 1.0f);
    }

    public boolean engineOn() { return this.dataTracker.get(ENGINE_ON); }
    public float speedKmh() { return this.dataTracker.get(SPEED_KMH); }
    public float rpm() { return this.dataTracker.get(RPM); }
    public float fuelLevel() { return this.dataTracker.get(FUEL); }
    public int gear() { return this.dataTracker.get(GEAR); }
    public int transmissionMode() { return this.dataTracker.get(TRANS_MODE); }
    public boolean lightsOn() { return this.dataTracker.get(LIGHTS); }
    public boolean brakeOn() { return this.dataTracker.get(BRAKE); }
    public int signal() { return this.dataTracker.get(SIGNAL); }
    public float steerAngle() { return this.dataTracker.get(STEER); }
    public float wheelRotation() { return this.dataTracker.get(WHEEL_ROT); }
    public float isDoorOpen() { return this.dataTracker.get(DOOR_OPEN); }

    // ---------------- Customization ----------------
    public void applyCustomization(int paint, int tint, int wheelStyle, String plate, String customName) {
        this.dataTracker.set(PAINT, paint);
        this.dataTracker.set(TINT, tint);
        this.dataTracker.set(WHEEL_STYLE, wheelStyle);
        this.dataTracker.set(PLATE, plate == null ? "" : plate);
        if (customName != null && !customName.isBlank()) {
            this.dataTracker.set(CUSTOM_NAME, customName);
            this.setCustomName(Text.literal(customName));
        }
    }

    public int paint() { return this.dataTracker.get(PAINT); }
    public int tint() { return this.dataTracker.get(TINT); }
    public int wheelStyle() { return this.dataTracker.get(WHEEL_STYLE); }
    public String plate() { return this.dataTracker.get(PLATE); }
    public String vehicleName() {
        String n = this.dataTracker.get(CUSTOM_NAME);
        return n == null || n.isBlank() ? null : n;
    }
    public boolean isDisplay() { return this.dataTracker.get(DISPLAY); }
    public void setDisplay(boolean display) { this.dataTracker.set(DISPLAY, display); }
    public UUID ownerUuid() { return ownerUuid; }
    public void setOwnerUuid(UUID uuid) { this.ownerUuid = uuid; }
    public int recordIndex() { return recordIndex; }
    public void setRecordIndex(int index) { this.recordIndex = index; }
    public void setFuel(float f) { this.dataTracker.set(FUEL, MathHelper.clamp(f, 0, vehicleType().fuelCapacity)); }

    // ---------------- NBT persistence ----------------
    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.dataTracker.set(VEHICLE_TYPE, nbt.getString("VehicleType", "iraniancars:peugeot_405_glx"));
        this.dataTracker.set(PAINT, nbt.getInt("Paint", vehicleType().paintColor));
        this.dataTracker.set(TINT, nbt.getInt("Tint", 0));
        this.dataTracker.set(WHEEL_STYLE, nbt.getInt("WheelStyle", 0));
        this.dataTracker.set(PLATE, nbt.getString("Plate", ""));
        this.dataTracker.set(CUSTOM_NAME, nbt.getString("CustomName", ""));
        this.dataTracker.set(FUEL, nbt.getFloat("Fuel", vehicleType().fuelCapacity));
        this.dataTracker.set(TRANS_MODE, nbt.getInt("TransMode", 1));
        this.dataTracker.set(DISPLAY, nbt.getBoolean("Display", false));
        if (nbt.contains("Owner")) this.ownerUuid = UUID.fromString(nbt.getString("Owner", ""));
        this.speed = nbt.getDouble("Speed", 0);
        this.recordIndex = nbt.getInt("RecordIndex", -1);
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putString("VehicleType", this.dataTracker.get(VEHICLE_TYPE));
        nbt.putInt("Paint", this.dataTracker.get(PAINT));
        nbt.putInt("Tint", this.dataTracker.get(TINT));
        nbt.putInt("WheelStyle", this.dataTracker.get(WHEEL_STYLE));
        nbt.putString("Plate", this.dataTracker.get(PLATE));
        nbt.putString("CustomName", this.dataTracker.get(CUSTOM_NAME));
        nbt.putFloat("Fuel", this.dataTracker.get(FUEL));
        nbt.putInt("TransMode", this.dataTracker.get(TRANS_MODE));
        nbt.putBoolean("Display", this.dataTracker.get(DISPLAY));
        if (ownerUuid != null) nbt.putString("Owner", ownerUuid.toString());
        nbt.putDouble("Speed", speed);
        nbt.putInt("RecordIndex", recordIndex);
    }

    // ---------------- Misc entity plumbing ----------------
    @Override
    public Vec3d getVehicleAttachmentPos(Entity entity) {
        VehicleType type = vehicleType();
        return new Vec3d(0, (type.height / 16.0) * 0.55, 0);
    }

    @Override
    public boolean isPushable() { return false; }

    @Override
    public boolean canHit() { return true; }

    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        if (this.getWorld().isClient) return false;
        if (this.dataTracker.get(DISPLAY)) return false;
        if (source.getAttacker() instanceof PlayerEntity p && this.isDriver(p)) return false;
        if (amount > 8.0f) {
            this.removeAllPassengers();
            this.discard();
            this.getWorld().playSound(null, this.getBlockPos(), ModSounds.BRAKE, getSoundCategory(), 1.2f, 0.6f);
            return true;
        }
        return false;
    }

    @Override
    public EntityDimensions getDimensions(EntityPose pose) {
        VehicleType type = vehicleType();
        return EntityDimensions.changing(Math.max(type.width, 20) / 16.0f, Math.max(type.height, 16) / 16.0f);
    }

    @Override
    public boolean shouldRender(double distance) { return distance < 64 * 64; }

    @Override
    public SoundCategory getSoundCategory() { return SoundCategory.NEUTRAL; }

    private void playDoorSound(boolean open) {
        this.getWorld().playSound(null, this.getBlockPos(),
                open ? ModSounds.DOOR_OPEN : ModSounds.DOOR_CLOSE,
                getSoundCategory(), 0.9f, 1.0f);
    }
}
