package com.aghabanafshi.iraniancars.registry;

import com.aghabanafshi.iraniancars.IranianCars;
import com.aghabanafshi.iraniancars.customization.VehicleData;
import com.aghabanafshi.iraniancars.item.VehicleItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One inventory item per vehicle.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public final class ModItems {
    private static final Map<Identifier, VehicleItem> VEHICLE_ITEMS = new LinkedHashMap<>();

    public static Map<Identifier, VehicleItem> vehicleItems() { return VEHICLE_ITEMS; }

    public static VehicleItem vehicleItem(Identifier typeId) { return VEHICLE_ITEMS.get(typeId); }

    public static void init() {
        for (var type : VehicleTypes.all()) {
            RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, type.id);
            VehicleItem item = new VehicleItem(new Item.Settings()
                    .maxCount(1)
                    .registryKey(key)
                    .component(VehicleData.COMPONENT, defaultData(type)));
            Registry.register(Registries.ITEM, key, item);
            VEHICLE_ITEMS.put(type.id, item);
        }
        IranianCars.LOGGER.info("IRANIAN CARS 3D (AghaBanafshi): " + VEHICLE_ITEMS.size() + " vehicle items registered");
    }

    public static VehicleData defaultData(VehicleType type) {
        return new VehicleData(type.id, type.paintColor, 0, 0, "", "", "");
    }
}
