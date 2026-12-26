package com.aghabanafshi.iraniancars.dealership;

import com.aghabanafshi.iraniancars.IranianCars;
import com.aghabanafshi.iraniancars.economy.EconomyManager;
import com.aghabanafshi.iraniancars.garage.GarageManager;
import com.aghabanafshi.iraniancars.network.ModPayloads;
import com.aghabanafshi.iraniancars.registry.ModSounds;
import com.aghabanafshi.iraniancars.registry.VehicleType;
import com.aghabanafshi.iraniancars.registry.VehicleTypes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SignBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.WorldSavePath;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The one Iranian Car Dealership per world: generation, persistence, purchase logic.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public final class DealershipManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Location location;
    private static final int PURCHASE_RADIUS = 30;

    public static class Location {
        public int x, y, z;
        public boolean generated;
        public String world = "minecraft:overworld";
    }

    private static Path fileFor(MinecraftServer server) {
        return server.getSavePath(WorldSavePath.ROOT).resolve("iraniancars").resolve("dealership.json");
    }

    // ---------------- Generation ----------------

    public static void ensureDealership(MinecraftServer server) {
        ServerWorld world = server.getOverworld();
        if (world == null) return;

        Location loc = load(server);
        if (loc.generated) {
            IranianCars.LOGGER.info("IRANIAN CARS 3D (AghaBanafshi): dealership already exists at " + loc.x + "," + loc.y + "," + loc.z);
            return;
        }
        // Pick a flat-ish spot near world spawn
        BlockPos spawn = world.getSpawnPos();
        BlockPos site = findSite(world, spawn);
        build(world, site);
        loc.x = site.getX(); loc.y = site.getY(); loc.z = site.getZ();
        loc.generated = true;
        loc.world = world.getRegistryKey().getValue().toString();
        save(server, loc);
        IranianCars.LOGGER.info("IRANIAN CARS 3D (AghaBanafshi): IRANIAN CAR DEALERSHIP generated at " + loc.x + "," + loc.y + "," + loc.z);
    }

    private static Location load(MinecraftServer server) {
        if (location != null) return location;
        Path f = fileFor(server);
        if (Files.exists(f)) {
            try {
                location = GSON.fromJson(Files.readString(f), Location.class);
                if (location != null) return location;
            } catch (Exception e) {
                IranianCars.LOGGER.error("IRANIAN CARS 3D (AghaBanafshi): corrupted dealership.json, regenerating", e);
            }
        }
        location = new Location();
        return location;
    }

    private static void save(MinecraftServer server, Location loc) {
        try {
            Files.createDirectories(fileFor(server).getParent());
            Files.writeString(fileFor(server), GSON.toJson(loc));
        } catch (IOException e) {
            IranianCars.LOGGER.error("IRANIAN CARS 3D (AghaBanafshi): cannot save dealership location", e);
        }
    }

    public static BlockPos dealershipPos(MinecraftServer server) {
        Location loc = load(server);
        if (!loc.generated) return null;
        return new BlockPos(loc.x, loc.y, loc.z);
    }

    private static BlockPos findSite(ServerWorld world, BlockPos spawn) {
        // Simple spiral search for a reasonably flat 40x40 area
        for (int r = 0; r < 12; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) != r && Math.abs(dz) != r) continue;
                    BlockPos p = spawn.add(dx * 24, 0, dz * 24);
                    int y = world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, p.getX(), p.getZ());
                    if (y <= world.getBottomY() + 2) continue;
                    if (isFlat(world, p, y)) return new BlockPos(p.getX(), y, p.getZ());
                }
            }
        }
        // Fallback: spawn itself
        int y = world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, spawn.getX(), spawn.getZ());
        return new BlockPos(spawn.getX(), y, spawn.getZ());
    }

    private static boolean isFlat(ServerWorld world, BlockPos center, int baseY) {
        for (int dx = -20; dx <= 20; dx += 4) {
            for (int dz = -20; dz <= 20; dz += 4) {
                BlockPos p = center.add(dx, 0, dz);
                int y = world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, p.getX(), p.getZ());
                if (Math.abs(y - baseY) > 3) return false;
            }
        }
        return true;
    }

    /** Force build at a site (admin commands). */
    public static void buildAt(ServerWorld world, BlockPos site) {
        build(world, site);
        location = new Location();
        location.x = site.getX(); location.y = site.getY(); location.z = site.getZ();
        location.generated = true;
        location.world = world.getRegistryKey().getValue().toString();
        save(world.getServer(), location);
    }

    public static void removeSaved(MinecraftServer server) {
        Location loc = new Location();
        loc.generated = false;
        save(server, loc);
        location = loc;
    }

    private static void build(ServerWorld world, BlockPos origin) {
        new DealershipStructure(world, origin).build();
    }

    // ---------------- Interaction ----------------

    public static void openDealershipScreen(ServerPlayerEntity player) {
        BlockPos pos = dealershipPos(player.getServer());
        if (pos != null && player.getBlockPos().getManhattanDistance(pos) > PURCHASE_RADIUS) {
            EconomyManager.sendMessage(player, "You are too far from the Iranian Car Dealership.");
            return;
        }
        ServerPlayNetworking.send(player, new ModPayloads.OpenScreen(0, 0));
    }

    /** Server-validated purchase from the dealership. */
    public static void purchase(ServerPlayerEntity player, String vehiclePath) {
        VehicleType type = VehicleTypes.byPath(vehiclePath);
        if (type == null) {
            EconomyManager.sendMessage(player, "Unknown vehicle: " + vehiclePath);
            return;
        }
        BlockPos pos = dealershipPos(player.getServer());
        if (pos == null || player.getBlockPos().getManhattanDistance(pos) > Math.max(PURCHASE_RADIUS, com.aghabanafshi.iraniancars.config.ModConfig.get().dealershipPurchaseRadius)) {
            EconomyManager.sendMessage(player, "You must be inside the dealership to buy a vehicle.");
            return;
        }
        if (EconomyManager.canAfford(player, type)) {
            if (EconomyManager.charge(player, type)) {
                GarageManager.addVehicle(player, type, null);
                world(player).playSound(null, player.getBlockPos(), ModSounds.PURCHASE, SoundCategory.PLAYERS, 1.0f, 1.0f);
                EconomyManager.sendMessage(player, "Congratulations! You bought a " + vehiclePath.replace('_', ' ')
                        + " for " + EconomyManager.priceText(type) + ". It is now in your garage (/icars garage).");
            }
        } else {
            EconomyManager.sendMessage(player, "Not enough items. Price: " + EconomyManager.priceText(type));
        }
    }

    private static ServerWorld world(ServerPlayerEntity player) {
        return player.getServerWorld();
    }
}
