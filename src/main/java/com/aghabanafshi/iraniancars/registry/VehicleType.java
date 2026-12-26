package com.aghabanafshi.iraniancars.registry;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/**
 * Specification of a single Iranian vehicle.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public final class VehicleType {

    public enum BodyType { SEDAN, HATCHBACK, PICKUP, SUV, WAGON, MICRO, SPORT }
    public enum Transmission { MANUAL, AUTOMATIC, BOTH }

    /** Engine sound family. Each family has its own synthesized engine loop. */
    public enum EngineFamily { SMALL_I4, STD_I4, TURBO_I4, DIESEL_I4, SPORT_I4 }

    public final Identifier id;
    public final BodyType bodyType;
    public final Transmission transmission;

    // Dimensions in car-space units (1 unit = 1/16 block). Used by the model factory.
    public final float length;   // total length (front bumper to rear bumper)
    public final float width;    // total width (mirrors excluded)
    public final float height;   // roof height above ground
    public final float groundClearance;
    public final float hoodLength;   // front axle -> windshield base (relative fraction of length)
    public final float cabinLength;  // greenhouse length
    public final float roofLength;
    public final float wheelRadius;  // model units
    public final float wheelWidth;
    public final int paintColor;     // default factory paint (ARGB)
    public final int trimColor;      // interior trim color
    public final boolean isPickupBed;

    // Physics (per-vehicle individual characteristics)
    public final float maxSpeedKmh;
    public final float acceleration;   // m/s^2 at full throttle in first gear band
    public final float braking;        // m/s^2
    public final float mass;           // kg (influences inertia + collision push)
    public final float grip;           // steering responsiveness multiplier
    public final float fuelCapacity;   // litres
    public final float fuelConsumption;// litres per 100 km
    public final EngineFamily engineFamily;
    public final int seatCount;        // total seats including driver (>= 1)

    // Economy
    public final List<PriceEntry> price = new ArrayList<>();

    public VehicleType(Identifier id, BodyType bodyType, Transmission transmission,
                       float length, float width, float height, float groundClearance,
                       float hoodLength, float cabinLength, float roofLength,
                       float wheelRadius, float wheelWidth,
                       int paintColor, int trimColor, boolean pickupBed,
                       float maxSpeedKmh, float acceleration, float braking, float mass, float grip,
                       float fuelCapacity, float fuelConsumption, EngineFamily engineFamily,
                       int seatCount) {
        this.id = id;
        this.bodyType = bodyType;
        this.transmission = transmission;
        this.length = length;
        this.width = width;
        this.height = height;
        this.groundClearance = groundClearance;
        this.hoodLength = hoodLength;
        this.cabinLength = cabinLength;
        this.roofLength = roofLength;
        this.wheelRadius = wheelRadius;
        this.wheelWidth = wheelWidth;
        this.paintColor = paintColor;
        this.trimColor = trimColor;
        this.isPickupBed = pickupBed;
        this.maxSpeedKmh = maxSpeedKmh;
        this.acceleration = acceleration;
        this.braking = braking;
        this.mass = mass;
        this.grip = grip;
        this.fuelCapacity = fuelCapacity;
        this.fuelConsumption = fuelConsumption;
        this.engineFamily = engineFamily;
        this.seatCount = seatCount;
    }

    public String nameKey() { return "vehicle.iraniancars." + id.getPath(); }

    public VehicleType price(Item item, int count) {
        price.add(new PriceEntry(item, count));
        return this;
    }

    public record PriceEntry(Item item, int count) {
        public String itemName() {
            return Items.AIR == item ? "?" : item.getName().getString();
        }
    }
}
