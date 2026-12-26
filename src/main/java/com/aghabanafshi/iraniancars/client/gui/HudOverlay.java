package com.aghabanafshi.iraniancars.client.gui;

import com.aghabanafshi.iraniancars.client.animation.DriverView;
import com.aghabanafshi.iraniancars.config.ModConfig;
import com.aghabanafshi.iraniancars.entity.VehicleEntity;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

/**
 * Driving HUD: speed, gear, transmission, engine, fuel.
 * Only rendered while driving; configurable via config.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public final class HudOverlay {

    private HudOverlay() {}

    public static void register() {
        HudRenderCallback.EVENT.register((context, tickCounter) -> render(context, tickCounter));
    }

    private static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        if (!ModConfig.get().showHud) return;
        VehicleEntity vehicle = DriverView.vehicle(mc.player);
        if (vehicle == null) return;
        if (!vehicle.isDriver(mc.player)) return; // passengers get no driver HUD

        int speed = MathHelper.clamp(Math.round(vehicle.speedKmh()), 0, 999);
        String gear = gearText(vehicle);
        String trans = vehicle.transmissionMode() == 1 ? "AUTOMATIC" : "MANUAL";
        String engine = vehicle.engineOn() ? "ENGINE ON" : "ENGINE OFF";
        int fuelPct = Math.round(vehicle.fuelLevel() / vehicle.vehicleType().fuelCapacity * 100);

        int w = 128;
        int x = ctx.getScaledWindowWidth() - w - 8;
        int y = 8;

        ctx.fill(x, y, x + w, y + 58, 0xB0000000);
        ctx.drawBorder(x, y, w, 58, 0xFFC8102E);

        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("IRANIAN CARS 3D"), x + 6, y + 4, 0xFFFFD700);
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("SPEED: " + String.format("%03d", speed) + " KM/H"), x + 6, y + 16, 0xFFFFFFFF);
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("GEAR: " + gear), x + 6, y + 26, 0xFF7FD4FF);
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("TRANSMISSION: " + trans), x + 6, y + 36, 0xFFB0B0B0);
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal(engine + "  FUEL " + fuelPct + "%"), x + 6, y + 46,
                vehicle.engineOn() ? 0xFF9F9 : fuelPct < 15 ? 0xFFFF5555 : 0xFFAAAAAA);
    }

    public static String gearText(VehicleEntity v) {
        if (v.transmissionMode() == 1) {
            return v.gear() == -1 ? "R" : v.gear() == 0 ? "N" : "D";
        }
        return switch (v.gear()) {
            case -1 -> "R";
            case 0 -> "N";
            default -> String.valueOf(v.gear());
        };
    }
}
