package com.aghabanafshi.iraniancars.command;

import com.aghabanafshi.iraniancars.config.ModConfig;
import com.aghabanafshi.iraniancars.dealership.DealershipManager;
import com.aghabanafshi.iraniancars.economy.EconomyManager;
import com.aghabanafshi.iraniancars.entity.VehicleEntity;
import com.aghabanafshi.iraniancars.garage.GarageManager;
import com.aghabanafshi.iraniancars.network.ModPayloads;
import com.aghabanafshi.iraniancars.registry.VehicleType;
import com.aghabanafshi.iraniancars.registry.VehicleTypes;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/**
 * /icars garage | dealership | reload | spawn | remove | info
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public final class IcarsCommand {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
                literal("icars")
                        .then(literal("garage").executes(IcarsCommand::openGarage))
                        .then(literal("dealership")
                                .executes(IcarsCommand::dealershipTeleport)
                                .then(literal("here").requires(s -> s.hasPermissionLevel(2)).executes(IcarsCommand::dealershipHere))
                                .then(literal("regenerate").requires(s -> s.hasPermissionLevel(2)).executes(IcarsCommand::dealershipRegenerate))
                                .then(literal("remove").requires(s -> s.hasPermissionLevel(2)).executes(IcarsCommand::dealershipRemove)))
                        .then(literal("reload").requires(s -> s.hasPermissionLevel(2)).executes(IcarsCommand::reload))
                        .then(literal("spawn")
                                .requires(s -> s.hasPermissionLevel(2))
                                .then(argument("vehicle", StringArgumentType.string()).suggests((ctx, builder) -> {
                                    for (VehicleType t : VehicleTypes.all()) builder.suggest(t.id.getPath());
                                    return builder.buildFuture();
                                }).executes(IcarsCommand::spawnVehicle)))
                        .then(literal("remove").requires(s -> s.hasPermissionLevel(2)).executes(IcarsCommand::removeVehicle))
                        .then(literal("info").then(argument("vehicle", StringArgumentType.string()).suggests((ctx, builder) -> {
                            for (VehicleType t : VehicleTypes.all()) builder.suggest(t.id.getPath());
                            return builder.buildFuture();
                        }).executes(IcarsCommand::vehicleInfo)))
                        .executes(ctx -> {
                            ctx.getSource().sendMessage(Text.literal(
                                    "IRANIAN CARS 3D - CREATED BY AGHABANAFSHI | /icars garage | /icars dealership | /icars info <vehicle>"));
                            return 1;
                        })
        ));
    }

    private static int openGarage(CommandContext<ServerCommandSource> ctx) {
        ServerPlayerEntity player = ctx.getSource().getPlayer();
        if (player == null) return 0;
        GarageManager.save(player.getUuid());
        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player,
                new ModPayloads.GarageData(GarageManager.garageJson(player.getUuid())));
        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, new ModPayloads.OpenScreen(1, 0));
        return 1;
    }

    private static int dealershipTeleport(CommandContext<ServerCommandSource> ctx) {
        ServerPlayerEntity player = ctx.getSource().getPlayer();
        BlockPos pos = DealershipManager.dealershipPos(ctx.getSource().getServer());
        if (player == null || pos == null) {
            ctx.getSource().sendMessage(Text.literal("No dealership exists yet. Restart the server or run /icars dealership regenerate."));
            return 0;
        }
        player.teleport(player.getServerWorld(), pos.getX() + 14.5, pos.getY() + 1, pos.getZ() + 6, java.util.Set.of(), player.getYaw(), 0, false);
        ctx.getSource().sendMessage(Text.literal("Welcome to the IRANIAN CAR DEALERSHIP."));
        return 1;
    }

    private static int dealershipHere(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource src = ctx.getSource();
        ServerWorld world = src.getWorld();
        BlockPos pos = BlockPos.ofFloored(src.getPosition());
        DealershipManager.buildAt(world, pos);
        src.sendMessage(Text.literal("Iranian Car Dealership built at " + pos.toShortString() + "."));
        return 1;
    }

    private static int dealershipRegenerate(CommandContext<ServerCommandSource> ctx) {
        DealershipManager.removeSaved(ctx.getSource().getServer());
        DealershipManager.ensureDealership(ctx.getSource().getServer());
        ctx.getSource().sendMessage(Text.literal("Dealership regenerated near world spawn."));
        return 1;
    }

    private static int dealershipRemove(CommandContext<ServerCommandSource> ctx) {
        DealershipManager.removeSaved(ctx.getSource().getServer());
        ctx.getSource().sendMessage(Text.literal("Dealership location cleared. It will be generated again near spawn on next restart, or use /icars dealership here."));
        return 1;
    }

    private static int reload(CommandContext<ServerCommandSource> ctx) {
        ModConfig.reload();
        ctx.getSource().sendMessage(Text.literal("Iranian Cars 3D config reloaded (" + VehicleTypes.size() + " vehicles, " + ModConfig.get().prices.size() + " price entries)."));
        return 1;
    }

    private static int spawnVehicle(CommandContext<ServerCommandSource> ctx) {
        ServerPlayerEntity player = ctx.getSource().getPlayer();
        if (player == null) return 0;
        String path = StringArgumentType.getString(ctx, "vehicle");
        VehicleType type = VehicleTypes.byPath(path);
        if (type == null) {
            ctx.getSource().sendMessage(Text.literal("Unknown vehicle: " + path));
            return 0;
        }
        VehicleEntity vehicle = new VehicleEntity(player.getServerWorld(), type);
        vehicle.setPosition(player.getX(), player.getY(), player.getZ());
        vehicle.setYaw(player.getYaw() + 90.0f);
        player.getServerWorld().spawnEntity(vehicle);
        ctx.getSource().sendMessage(Text.literal("Spawned " + path + " (debug)."));
        return 1;
    }

    private static int removeVehicle(CommandContext<ServerCommandSource> ctx) {
        ServerPlayerEntity player = ctx.getSource().getPlayer();
        if (player == null) return 0;
        List<VehicleEntity> near = player.getServerWorld().getEntitiesByClass(VehicleEntity.class,
                player.getBoundingBox().expand(8.0), v -> !v.isDisplay());
        VehicleEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (VehicleEntity v : near) {
            double d = v.squaredDistanceTo(player);
            if (d < bestD) { bestD = d; best = v; }
        }
        if (best == null) {
            ctx.getSource().sendMessage(Text.literal("No vehicle within 8 blocks."));
            return 0;
        }
        best.removeAllPassengers();
        best.discard();
        ctx.getSource().sendMessage(Text.literal("Removed nearest vehicle."));
        return 1;
    }

    private static int vehicleInfo(CommandContext<ServerCommandSource> ctx) {
        String path = StringArgumentType.getString(ctx, "vehicle");
        VehicleType t = VehicleTypes.byPath(path);
        if (t == null) {
            ctx.getSource().sendMessage(Text.literal("Unknown vehicle: " + path));
            return 0;
        }
        ctx.getSource().sendMessage(Text.literal("=== " + t.id.getPath() + " (Iranian Cars 3D by AghaBanafshi) ==="));
        ctx.getSource().sendMessage(Text.literal("Body: " + t.bodyType + " | Seats: " + t.seatCount + " | Transmission: " + t.transmission));
        ctx.getSource().sendMessage(Text.literal("Max speed: " + (int) t.maxSpeedKmh + " km/h | Acceleration: " + t.acceleration + " m/s² | Mass: " + (int) t.mass + " kg"));
        ctx.getSource().sendMessage(Text.literal("Fuel: " + (int) t.fuelCapacity + " L tank, " + t.fuelConsumption + " L/100km | Engine: " + t.engineFamily));
        ctx.getSource().sendMessage(Text.literal("Price: " + EconomyManager.priceText(t)));
        return 1;
    }
}
