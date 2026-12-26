package com.aghabanafshi.iraniancars.garage;

import com.aghabanafshi.iraniancars.IranianCars;
import com.aghabanafshi.iraniancars.customization.VehicleData;
import com.aghabanafshi.iraniancars.entity.VehicleEntity;
import com.aghabanafshi.iraniancars.registry.VehicleType;
import com.aghabanafshi.iraniancars.registry.VehicleTypes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.WorldSavePath;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Personal garages. Ownership data survives server restarts (JSON in world folder).
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public final class GarageManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<UUID, PlayerGarage> GARAGES = new HashMap<>();
    private static final int MAX_ACTIVE_VEHICLES = 3;
    private static final int SPAWN_COOLDOWN_TICKS = 100; // 5 seconds
    private static Path saveDir;

    public static void init(MinecraftServer server) {
        saveDir = server.getSavePath(WorldSavePath.ROOT).resolve("iraniancars");
        try { Files.createDirectories(saveDir); } catch (IOException e) {
            IranianCars.LOGGER.error("IRANIAN CARS 3D (AghaBanafshi): cannot create save dir", e);
        }
        GARAGES.clear();
    }

    public static void onServerStopping() {
        for (UUID id : GARAGES.keySet()) save(id);
        GARAGES.clear();
    }

    private static Path fileFor(UUID playerId) {
        return saveDir.resolve("garage_" + playerId + ".json");
    }

    public static PlayerGarage garage(UUID playerId) {
        PlayerGarage g = GARAGES.get(playerId);
        if (g == null) {
            g = load(playerId);
            GARAGES.put(playerId, g);
        }
        return g;
    }

    private static PlayerGarage load(UUID playerId) {
        Path f = fileFor(playerId);
        if (Files.exists(f)) {
            try {
                String json = Files.readString(f);
                PlayerGarage g = GSON.fromJson(json, PlayerGarage.class);
                if (g != null) {
                    if (g.spawnedEntities == null) g.spawnedEntities = new java.util.HashSet<>();
                    g.lastSpawnTick = 0;
                    return g;
                }
            } catch (Exception e) {
                // Corrupted data: start a fresh garage rather than crashing the server
                IranianCars.LOGGER.error("IRANIAN CARS 3D (AghaBanafshi): corrupted garage file for " + playerId + ", starting fresh", e);
            }
        }
        PlayerGarage g = new PlayerGarage();
        g.spawnedEntities = new java.util.HashSet<>();
        return g;
    }

    public static void save(UUID playerId) {
        PlayerGarage g = GARAGES.get(playerId);
        if (g == null || saveDir == null) return;
        try {
            Files.writeString(fileFor(playerId), GSON.toJson(g));
        } catch (IOException e) {
            IranianCars.LOGGER.error("IRANIAN CARS 3D (AghaBanafshi): cannot save garage for " + playerId, e);
        }
    }

    /** Registers ownership after a successful purchase. */
    public static VehicleRecord addVehicle(ServerPlayerEntity player, VehicleType type, VehicleData data) {
        PlayerGarage g = garage(player.getUuid());
        VehicleRecord rec = new VehicleRecord(
                type.id.getPath(),
                data == null ? type.paintColor : data.paint,
                data == null ? 0 : data.tint,
                data == null ? 0 : data.wheelStyle,
                data == null ? "" : data.plate,
                data == null ? "" : data.customName);
        g.vehicles.add(rec);
        save(player.getUuid());
        return rec;
    }

    /** Registers ownership without a player context (admin give). */
    public static VehicleRecord addVehicle(UUID playerId, VehicleType type) {
        PlayerGarage g = garage(playerId);
        VehicleRecord rec = new VehicleRecord(type.id.getPath(), type.paintColor, 0, 0, "", "");
        g.vehicles.add(rec);
        save(playerId);
        return rec;
    }

    public static VehicleRecord record(UUID playerId, int index) {
        PlayerGarage g = garage(playerId);
        if (index < 0 || index >= g.vehicles.size()) return null;
        return g.vehicles.get(index);
    }

    // ---------------- Spawning ----------------

    public static boolean canSpawnVehicle(PlayerEntity player) {
        if (!(player instanceof ServerPlayerEntity sp)) return false;
        PlayerGarage g = garage(player.getUuid());
        long now = sp.getServerWorld().getTime();
        if (now - g.lastSpawnTick < SPAWN_COOLDOWN_TICKS) {
            player.sendMessage(Text.literal("[Iranian Cars 3D] Please wait before spawning another vehicle."), true);
            return false;
        }
        purgeInvalid(sp, g);
        int maxActive = Math.max(1, com.aghabanafshi.iraniancars.config.ModConfig.get().maxActiveVehicles);
        if (g.spawnedEntities.size() >= maxActive) {
            player.sendMessage(Text.literal("[Iranian Cars 3D] You already have " + maxActive + " vehicles in the world."), true);
            return false;
        }
        return true;
    }

    public static void onVehicleSpawned(PlayerEntity player, VehicleEntity vehicle) {
        PlayerGarage g = garage(player.getUuid());
        g.lastSpawnTick = player.getWorld().getTime();
        g.spawnedEntities.add(vehicle.getUuid());
    }

    private static void purgeInvalid(ServerPlayerEntity player, PlayerGarage g) {
        g.spawnedEntities.removeIf(id -> {
            var e = player.getServerWorld().getEntity(id);
            return e == null || !e.isAlive();
        });
    }

    public static void onVehicleRemoved(VehicleEntity vehicle) {
        if (vehicle.ownerUuid() == null) return;
        PlayerGarage g = GARAGES.get(vehicle.ownerUuid());
        if (g != null) g.spawnedEntities.remove(vehicle.getUuid());
    }

    // ---------------- Client data ----------------

    public static String garageJson(UUID playerId) {
        PlayerGarage g = garage(playerId);
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < g.vehicles.size(); i++) {
            VehicleRecord r = g.vehicles.get(i);
            if (i > 0) sb.append(',');
            sb.append("{\"index\":").append(i)
              .append(",\"path\":\"").append(r.path).append('"')
              .append(",\"paint\":").append(r.paint)
              .append(",\"tint\":").append(r.tint)
              .append(",\"wheelStyle\":").append(r.wheelStyle)
              .append(",\"plate\":\"").append(r.plate.replace("\"", ""))
              .append("\",\"name\":\"").append(r.name.replace("\"", "")).append("\"}");
        }
        sb.append(']');
        return sb.toString();
    }

    public static void updateRecord(UUID playerId, int index, int paint, int tint, int wheelStyle, String plate, String name) {
        VehicleRecord r = record(playerId, index);
        if (r == null) return;
        r.paint = paint; r.tint = tint; r.wheelStyle = wheelStyle; r.plate = plate; r.name = name;
        save(playerId);
    }
}
