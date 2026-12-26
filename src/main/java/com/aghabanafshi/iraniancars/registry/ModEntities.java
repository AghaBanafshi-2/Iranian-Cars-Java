package com.aghabanafshi.iraniancars.registry;

import com.aghabanafshi.iraniancars.IranianCars;
import com.aghabanafshi.iraniancars.entity.VehicleEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

/**
 * Entity registrations.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public final class ModEntities {
    public static final RegistryKey<EntityType<?>> VEHICLE_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(IranianCars.MOD_ID, "vehicle"));

    public static final EntityType<VehicleEntity> VEHICLE = Registry.register(
            Registries.ENTITY_TYPE,
            VEHICLE_KEY,
            EntityType.Builder.<VehicleEntity>create(VehicleEntity::new, SpawnGroup.MISC)
                    .dimensions(1.6f, 1.4f)
                    .build(VEHICLE_KEY)
    );

    private ModEntities() {}

    public static void init() {
        IranianCars.LOGGER.info("IRANIAN CARS 3D (AghaBanafshi): entities registered");
    }
}
