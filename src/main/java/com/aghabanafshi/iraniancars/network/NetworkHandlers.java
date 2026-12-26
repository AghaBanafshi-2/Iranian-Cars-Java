package com.aghabanafshi.iraniancars.network;

import com.aghabanafshi.iraniancars.customization.VehicleData;
import com.aghabanafshi.iraniancars.dealership.DealershipManager;
import com.aghabanafshi.iraniancars.entity.VehicleEntity;
import com.aghabanafshi.iraniancars.garage.GarageManager;
import com.aghabanafshi.iraniancars.item.VehicleItem;
import com.aghabanafshi.iraniancars.registry.ModItems;
import com.aghabanafshi.iraniancars.registry.VehicleType;
import com.aghabanafshi.iraniancars.registry.VehicleTypes;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.UUID;

/**
 * Server-side network handlers. Every request is validated here.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
final class NetworkHandlers {

    static void registerAll() {
        ServerPlayNetworking.registerGlobalReceiver(ModPayloads.DriverInput.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            handleOnEntity(player, vehicle -> {
                if (vehicle.isDriver(player)) {
                    vehicle.inputThrottle = clamp(payload.throttle(), -1, 1);
                    vehicle.inputSteer = clamp(payload.steer(), -1, 1);
                    vehicle.inputBrake = clamp(payload.brake(), 0, 1);
                    vehicle.inputHandbrake = payload.handbrake();
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(ModPayloads.ControlAction.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            handleOnEntity(player, vehicle -> {
                if (!vehicle.isDriver(player)) return;
                switch (payload.action()) {
                    case ModPayloads.ControlAction.ENGINE_TOGGLE -> vehicle.setEngineOn(!vehicle.engineOn());
                    case ModPayloads.ControlAction.GEAR_UP -> vehicle.cycleGear(1);
                    case ModPayloads.ControlAction.GEAR_DOWN -> vehicle.cycleGear(-1);
                    case ModPayloads.ControlAction.REVERSE -> { if (vehicle.speedKmh() < 1) vehicle.setReverse(true); }
                    case ModPayloads.ControlAction.NEUTRAL -> vehicle.setNeutral();
                    case ModPayloads.ControlAction.PARK -> vehicle.setPark();
                    case ModPayloads.ControlAction.LIGHTS -> vehicle.toggleLights();
                    case ModPayloads.ControlAction.HORN -> vehicle.honk();
                    case ModPayloads.ControlAction.SIGNAL_LEFT -> vehicle.cycleSignal(1);
                    case ModPayloads.ControlAction.SIGNAL_RIGHT -> vehicle.cycleSignal(2);
                    case ModPayloads.ControlAction.DOOR -> vehicle.toggleDoor();
                    case ModPayloads.ControlAction.TRANS_AUTO -> vehicle.setTransmissionMode(1);
                    case ModPayloads.ControlAction.TRANS_MANUAL -> vehicle.setTransmissionMode(0);
                    default -> { }
                }
            });
        });

        // Enter the nearest vehicle via the configured Sneak key
        ServerPlayNetworking.registerGlobalReceiver(ModPayloads.EnterVehicle.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            if (player.hasVehicle()) return; // already driving/riding
            VehicleEntity best = null;
            double bestDist = 4.0 * 4.0;
            for (VehicleEntity v : player.getServerWorld().getEntitiesByClass(VehicleEntity.class, player.getBoundingBox().expand(5.0), v -> !v.isDisplay())) {
                double d = v.squaredDistanceTo(player);
                if (d < bestDist) { bestDist = d; best = v; }
            }
            if (best != null) best.tryAddPassenger(player);
        });

        ServerPlayNetworking.registerGlobalReceiver(ModPayloads.Purchase.ID, (payload, context) -> {
            DealershipManager.purchase(context.player(), payload.vehiclePath());
        });

        ServerPlayNetworking.registerGlobalReceiver(ModPayloads.GarageOpen.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            GarageManager.save(player.getUuid());
            ServerPlayNetworking.send(player, new ModPayloads.GarageData(GarageManager.garageJson(player.getUuid())));
            ServerPlayNetworking.send(player, new ModPayloads.OpenScreen(1, 0));
        });

        ServerPlayNetworking.registerGlobalReceiver(ModPayloads.GarageSpawn.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            int index = payload.recordIndex();
            GarageManager.save(player.getUuid());
            var rec = GarageManager.record(player.getUuid(), index);
            if (rec == null) {
                player.sendMessage(Text.literal("[Iranian Cars 3D] That garage slot is empty."), true);
                return;
            }
            if (!GarageManager.canSpawnVehicle(player)) return;
            VehicleType type = VehicleTypes.get(Identifier.of("iraniancars", rec.path));
            if (type == null) return;
            VehicleEntity vehicle = new VehicleEntity(player.getServerWorld(), type);
            vehicle.setPosition(player.getX(), player.getY(), player.getZ());
            vehicle.setYaw(player.getYaw() + 90.0f);
            vehicle.applyCustomization(rec.paint, rec.tint, rec.wheelStyle, rec.plate, rec.name);
            vehicle.setOwnerUuid(player.getUuid());
            vehicle.setRecordIndex(index);
            player.getServerWorld().spawnEntity(vehicle);
            GarageManager.onVehicleSpawned(player, vehicle);
            player.sendMessage(Text.literal("[Iranian Cars 3D] Vehicle spawned from garage."), true);
        });

        ServerPlayNetworking.registerGlobalReceiver(ModPayloads.Customize.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            int paint = payload.paint() & 0xFFFFFF;
            int tint = payload.tint() & 0xFFFFFF;
            int wheelStyle = Math.min(payload.wheelStyle(), 3);
            String plate = sanitize(payload.plate(), 12);
            String name = sanitize(payload.name(), 32);
            if (payload.target() == 0) {
                // Customizing the held vehicle item
                ItemStack stack = player.getMainHandStack();
                if (!(stack.getItem() instanceof VehicleItem)) {
                    stack = player.getOffHandStack();
                    if (!(stack.getItem() instanceof VehicleItem)) return;
                }
                VehicleData data = stack.get(VehicleData.COMPONENT);
                if (data == null) return;
                // Ownership: only the item's owner (or an admin) may customize
                if (!data.owner.isEmpty() && !data.owner.equals(player.getUuid().toString()) && !player.hasPermissionLevel(2)) return;
                stack.set(VehicleData.COMPONENT, data.with(paint, tint, wheelStyle, plate, name));
                // If this item matches a garage record with identical customization, keep garage in sync
                player.sendMessage(Text.literal("[Iranian Cars 3D] Vehicle item customized."), true);
            } else {
                handleOnEntity(player, vehicle -> {
                    if (!vehicle.isDriver(player)) return;
                    if (vehicle.ownerUuid() != null && !vehicle.ownerUuid().equals(player.getUuid()) && !player.hasPermissionLevel(2)) return;
                    vehicle.applyCustomization(paint, tint, wheelStyle, plate, name);
                    if (vehicle.recordIndex() >= 0) {
                        GarageManager.updateRecord(player.getUuid(), vehicle.recordIndex(), paint, tint, wheelStyle, plate, name);
                    }
                    player.sendMessage(Text.literal("[Iranian Cars 3D] Vehicle customized."), true);
                });
            }
        });
    }

    private interface VehicleConsumer {
        void accept(VehicleEntity vehicle);
    }

    private static void handleOnEntity(ServerPlayerEntity player, VehicleConsumer consumer) {
        if (player.getVehicle() instanceof VehicleEntity v) consumer.accept(v);
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    private static String sanitize(String s, int maxLen) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (Character.isLetterOrDigit(c) || c == ' ' || c == '-' || c == '_') sb.append(c);
            if (sb.length() >= maxLen) break;
        }
        return sb.toString();
    }
}
