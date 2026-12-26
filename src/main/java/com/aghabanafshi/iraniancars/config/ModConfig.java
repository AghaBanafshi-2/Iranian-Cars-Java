package com.aghabanafshi.iraniancars.config;

import com.aghabanafshi.iraniancars.IranianCars;
import com.aghabanafshi.iraniancars.registry.VehicleType;
import com.aghabanafshi.iraniancars.registry.VehicleTypes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Server configuration (prices, HUD, dealership). /icars reload re-reads it.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ModConfig instance;

    /** path -> [[itemId, count], ...]. Empty = use built-in price. */
    public Map<String, List<List<Integer>>> prices = new HashMap<>();
    public boolean showHud = true;
    public boolean enableFuel = true;
    public int maxActiveVehicles = 3;
    public int dealershipPurchaseRadius = 30;

    public static ModConfig get() {
        if (instance == null) load();
        return instance;
    }

    public static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("iraniancars.json");
    }

    public static void load() {
        instance = new ModConfig();
        Path f = file();
        if (Files.exists(f)) {
            try {
                ModConfig loaded = GSON.fromJson(Files.readString(f), ModConfig.class);
                if (loaded != null) instance = loaded;
            } catch (Exception e) {
                IranianCars.LOGGER.error("IRANIAN CARS 3D (AghaBanafshi): failed to read config, using defaults", e);
            }
        } else {
            save();
        }
        apply();
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(instance));
        } catch (IOException e) {
            IranianCars.LOGGER.error("IRANIAN CARS 3D (AghaBanafshi): failed to write config", e);
        }
    }

    /** Applies config limits and gives admins a template with every vehicle price. */
    private static void apply() {
        if (instance.prices.isEmpty()) {
            // Pre-fill the config file with default prices so admins can edit them easily
            for (VehicleType t : VehicleTypes.all()) {
                List<List<Integer>> entry = new ArrayList<>();
                for (VehicleType.PriceEntry p : t.price) {
                    List<Integer> pair = new ArrayList<>();
                    pair.add(itemIdOf(p.item()));
                    pair.add(p.count());
                    entry.add(pair);
                }
                instance.prices.put(t.id.getPath(), entry);
            }
            save();
        }
    }

    private static int itemIdOf(net.minecraft.item.Item item) {
        return net.minecraft.item.Item.getRawId(item);
    }

    public static void reload() {
        load();
    }
}
