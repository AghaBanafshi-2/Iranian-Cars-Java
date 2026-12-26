package com.aghabanafshi.iraniancars.client;

import com.aghabanafshi.iraniancars.IranianCars;
import com.aghabanafshi.iraniancars.client.gui.CustomizeScreen;
import com.aghabanafshi.iraniancars.client.gui.DealershipScreen;
import com.aghabanafshi.iraniancars.client.gui.GarageScreen;
import com.aghabanafshi.iraniancars.client.gui.HudOverlay;
import com.aghabanafshi.iraniancars.client.gui.ModKeys;
import com.aghabanafshi.iraniancars.client.render.VehicleRenderer;
import com.aghabanafshi.iraniancars.client.sound.EngineLoopSound;
import com.aghabanafshi.iraniancars.entity.VehicleEntity;
import com.aghabanafshi.iraniancars.network.ModPayloads;
import com.aghabanafshi.iraniancars.registry.ModSounds;
import com.aghabanafshi.iraniancars.registry.VehicleType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.SoundInstance;

/**
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 * Client initializer: renderers, models, HUD, screens, keys, engine sounds.
 */
public class IranianCarsClient implements ClientModInitializer {

    /** Last driver input, kept for smoothing on the client. */
    public static float[] lastInput = null;

    private static EngineLoopSound engineLoop;

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(com.aghabanafshi.iraniancars.registry.ModEntities.VEHICLE, VehicleRenderer::new);
        ModKeys.register();
        HudOverlay.register();

        // Screens opened by the server (dealership, garage)
        ClientPlayNetworking.registerGlobalReceiver(ModPayloads.OpenScreen.ID, (payload, context) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            mc.execute(() -> {
                switch (payload.screen()) {
                    case 0 -> mc.setScreen(new DealershipScreen());
                    case 1 -> mc.setScreen(new GarageScreen(payload.entityId()));
                    case 2, 3 -> { }
                    default -> { }
                }
            });
        });

        // Garage contents for the garage screen
        ClientPlayNetworking.registerGlobalReceiver(ModPayloads.GarageData.ID, (payload, context) -> {
            GarageScreen.garageJson = payload.json();
        });

        // Engine loop sound management
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) return;
            VehicleEntity vehicle = mc.player.getVehicle() instanceof VehicleEntity v ? v : null;
            if (vehicle != null && vehicle.engineOn()) {
                if (engineLoop == null || engineLoop.isDone()) {
                    VehicleType t = vehicle.vehicleType();
                    engineLoop = new EngineLoopSound(vehicle, ModSounds.engineLoop(t.engineFamily), true);
                    mc.getSoundManager().play(engineLoop);
                }
            } else if (engineLoop != null && !engineLoop.isDone()) {
                // keep playing briefly if we just exited; the sound stops itself when engine off
            }
        });

        IranianCars.LOGGER.info("IRANIAN CARS 3D (AghaBanafshi): client initialized");
    }

    // ---------------- Outgoing helpers ----------------

    public static void sendInput(float throttle, float reverse, float steer, float brake) {
        lastInput = new float[]{throttle, steer, brake};
        ClientPlayNetworking.send(new ModPayloads.DriverInput(throttle, steer, brake, false));
    }

    public static void sendAction(int action, int value) {
        ClientPlayNetworking.send(new ModPayloads.ControlAction(action, value));
    }

    public static void sendEnterRequest() {
        ClientPlayNetworking.send(new ModPayloads.EnterVehicle());
    }

    public static void sendGarageOpen() {
        ClientPlayNetworking.send(new ModPayloads.GarageOpen());
    }

    public static void sendGarageSpawn(int index) {
        ClientPlayNetworking.send(new ModPayloads.GarageSpawn(index));
    }

    public static void sendPurchase(String vehiclePath) {
        ClientPlayNetworking.send(new ModPayloads.Purchase(vehiclePath));
    }

    public static void sendCustomize(int target, int paint, int tint, int wheelStyle, String plate, String name) {
        ClientPlayNetworking.send(new ModPayloads.Customize(target, paint, tint, wheelStyle, plate, name));
    }
}
