package com.aghabanafshi.iraniancars.client.gui;

import com.aghabanafshi.iraniancars.client.IranianCarsClient;
import com.aghabanafshi.iraniancars.client.animation.DriverView;
import com.aghabanafshi.iraniancars.customization.VehicleData;
import com.aghabanafshi.iraniancars.entity.VehicleEntity;
import com.aghabanafshi.iraniancars.network.ModPayloads;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

/**
 * Key bindings and per-tick input handling.
 * Entry/exit uses the game's configured Sneak key (never hardcoded Shift).
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public final class ModKeys {
    public static KeyBinding gearUp, gearDown, reverse, neutral, park, camera, horn, lights,
            engine, signalLeft, signalRight, door, customize, garage, transMode;

    private static boolean sneakWasDown = false;
    private static boolean hintShown = false;

    public static void register() {
        String cat = "key.category.iraniancars";
        gearUp = bind("gear_up", GLFW.GLFW_KEY_PAGE_UP, cat);
        gearDown = bind("gear_down", GLFW.GLFW_KEY_PAGE_DOWN, cat);
        reverse = bind("reverse", GLFW.GLFW_KEY_R, cat);
        neutral = bind("neutral", GLFW.GLFW_KEY_N, cat);
        park = bind("park", GLFW.GLFW_KEY_P, cat);
        camera = bind("camera", GLFW.GLFW_KEY_C, cat);
        horn = bind("horn", GLFW.GLFW_KEY_H, cat);
        lights = bind("lights", GLFW.GLFW_KEY_L, cat);
        engine = bind("engine", GLFW.GLFW_KEY_G, cat);
        signalLeft = bind("signal_left", GLFW.GLFW_KEY_LEFT_BRACKET, cat);
        signalRight = bind("signal_right", GLFW.GLFW_KEY_RIGHT_BRACKET, cat);
        door = bind("door", GLFW.GLFW_KEY_K, cat);
        transMode = bind("transmission", GLFW.GLFW_KEY_M, cat);
        customize = bind("customize", GLFW.GLFW_KEY_O, cat);
        garage = bind("garage", GLFW.GLFW_KEY_B, cat);
        ClientTickEvents.END_CLIENT_TICK.register(ModKeys::tick);
    }

    private static KeyBinding bind(String name, int defaultKey, String category) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.iraniancars." + name, InputUtil.Type.KEYSYM, defaultKey, category));
    }

    private static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.currentScreen != null) return;

        VehicleEntity vehicle = DriverView.vehicle(mc.player);

        if (vehicle != null) {
            // ---------------- Driving ----------------
            if (vehicle.isDriver(mc.player)) {
                // Continuous input packet (server-authoritative physics)
                float throttle = 0, brake = 0;
                while (mc.options.forwardKey.isPressed()) throttle = 1;
                boolean rev = mc.options.backKey.isPressed();
                while (mc.options.jumpKey.isPressed()) brake = 1;
                float steer = 0;
                if (mc.options.leftKey.isPressed()) steer += 1;
                if (mc.options.rightKey.isPressed()) steer -= 1;
                float st = vehicle.inputSteer;
                st += (steer - st) * 0.35f; // smooth steering
                IranianCarsClient.sendInput(throttle, rev ? -1 : 0, st, brake);

                // Discrete controls
                if (gearUp.wasPressed()) IranianCarsClient.sendAction(ModPayloads.ControlAction.GEAR_UP, 0);
                if (gearDown.wasPressed()) IranianCarsClient.sendAction(ModPayloads.ControlAction.GEAR_DOWN, 0);
                if (reverse.wasPressed()) IranianCarsClient.sendAction(ModPayloads.ControlAction.REVERSE, 0);
                if (neutral.wasPressed()) IranianCarsClient.sendAction(ModPayloads.ControlAction.NEUTRAL, 0);
                if (park.wasPressed()) IranianCarsClient.sendAction(ModPayloads.ControlAction.PARK, 0);
                if (engine.wasPressed()) IranianCarsClient.sendAction(ModPayloads.ControlAction.ENGINE_TOGGLE, 0);
                if (lights.wasPressed()) IranianCarsClient.sendAction(ModPayloads.ControlAction.LIGHTS, 0);
                if (horn.wasPressed()) IranianCarsClient.sendAction(ModPayloads.ControlAction.HORN, 0);
                if (signalLeft.wasPressed()) IranianCarsClient.sendAction(ModPayloads.ControlAction.SIGNAL_LEFT, 0);
                if (signalRight.wasPressed()) IranianCarsClient.sendAction(ModPayloads.ControlAction.SIGNAL_RIGHT, 0);
                if (door.wasPressed()) IranianCarsClient.sendAction(ModPayloads.ControlAction.DOOR, 0);
                if (transMode.wasPressed()) IranianCarsClient.sendAction(
                        vehicle.transmissionMode() == 1 ? ModPayloads.ControlAction.TRANS_MANUAL : ModPayloads.ControlAction.TRANS_AUTO, 0);
                if (camera.wasPressed()) {
                    if (mc.options.getPerspective().isFirstPerson()) {
                        mc.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_BACK);
                    } else {
                        mc.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON);
                    }
                }
                // O: customize the vehicle being driven
                if (customize.wasPressed()) {
                    mc.setScreen(new CustomizeScreen(vehicle, false));
                }
            }
            // Exit uses the vanilla Sneak key (handled by the game itself).
        } else {
            // ---------------- On foot ----------------
            if (mc.options.forwardKey.isPressed() || IranianCarsClient.lastInput != null) {
                IranianCarsClient.sendInput(0, 0, 0, 0); // clear stale input once off the car
            }
            boolean sneakDown = mc.options.sneakKey.isPressed();
            // Press the configured Sneak key near a vehicle to enter
            if (sneakDown && !sneakWasDown) {
                VehicleEntity near = nearestVehicle(mc);
                if (near != null) {
                    IranianCarsClient.sendEnterRequest();
                    showHint(mc, near);
                }
            }
            sneakWasDown = sneakDown;
            // O: customize the held vehicle item
            if (customize.wasPressed()) {
                var stack = mc.player.getMainHandStack();
                if (!stack.isEmpty() && stack.get(VehicleData.COMPONENT) != null) {
                    mc.setScreen(new CustomizeScreen(stack, null));
                }
            }
            // B: open the personal garage (server validates + sends data)
            if (garage.wasPressed()) {
                IranianCarsClient.sendGarageOpen();
            }
            // Interaction hint near vehicles
            VehicleEntity near = nearestVehicle(mc);
            if (near != null && !hintShown) {
                showHint(mc, near);
            } else if (near == null) {
                hintShown = false;
            }
        }
    }

    private static VehicleEntity nearestVehicle(MinecraftClient mc) {
        return mc.world.getEntitiesByClass(VehicleEntity.class, mc.player.getBoundingBox().expand(4.0),
                v -> !v.isDisplay() && !v.hasPassenger(mc.player))
                .stream()
                .min((a, b) -> Float.compare(a.distanceTo(mc.player), b.distanceTo(mc.player)))
                .orElse(null);
    }

    private static void showHint(MinecraftClient mc, VehicleEntity vehicle) {
        net.minecraft.text.Text sneakKey = mc.options.sneakKey.getBoundKeyLocalizedText();
        mc.player.sendMessage(Text.literal("[Iranian Cars 3D] Press " + sneakKey + " to enter the "
                + vehicle.vehicleType().id.getPath().replace('_', ' ')), true);
        hintShown = true;
    }
}
