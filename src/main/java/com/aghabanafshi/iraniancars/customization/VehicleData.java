package com.aghabanafshi.iraniancars.customization;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.component.ComponentType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import com.aghabanafshi.iraniancars.IranianCars;

/**
 * Persistent customization data stored on vehicle items (data component).
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public final class VehicleData {
    public static final Codec<VehicleData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Identifier.CODEC.fieldOf("type").forGetter(d -> d.type),
            Codec.INT.fieldOf("paint").forGetter(d -> d.paint),
            Codec.INT.fieldOf("tint").forGetter(d -> d.tint),
            Codec.INT.fieldOf("wheel_style").forGetter(d -> d.wheelStyle),
            Codec.STRING.fieldOf("plate").forGetter(d -> d.plate),
            Codec.STRING.fieldOf("custom_name").forGetter(d -> d.customName),
            Codec.STRING.optionalFieldOf("owner", "").forGetter(d -> d.owner)
    ).apply(instance, VehicleData::new));

    public static final ComponentType<VehicleData> COMPONENT = Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            Identifier.of(IranianCars.MOD_ID, "vehicle_data"),
            ComponentType.<VehicleData>builder().codec(CODEC).build()
    );

    public final Identifier type;
    public final int paint;
    public final int tint;
    public final int wheelStyle;
    public final String plate;
    public final String customName;
    public final String owner;

    public VehicleData(Identifier type, int paint, int tint, int wheelStyle, String plate, String customName, String owner) {
        this.type = type;
        this.paint = paint;
        this.tint = tint;
        this.wheelStyle = wheelStyle;
        this.plate = plate == null ? "" : plate;
        this.customName = customName == null ? "" : customName;
        this.owner = owner == null ? "" : owner;
    }

    public VehicleData with(int paint, int tint, int wheelStyle, String plate, String name) {
        return new VehicleData(type, paint, tint, wheelStyle, plate, name, owner);
    }

    public static void init() {
        IranianCars.LOGGER.info("IRANIAN CARS 3D (AghaBanafshi): vehicle data component registered");
    }
}
