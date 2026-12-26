package com.aghabanafshi.iraniancars.client.gui;

import com.aghabanafshi.iraniancars.client.IranianCarsClient;
import com.aghabanafshi.iraniancars.registry.VehicleTypes;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/**
 * Personal garage: owned vehicles, colors, customization; spawn vehicles.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public class GarageScreen extends Screen {

    /** Filled by the GarageData S2C payload before the screen opens. */
    public static String garageJson = "[]";

    public record OwnedVehicle(int index, String path, int paint, int tint, int wheelStyle, String plate, String name) {}

    private List<OwnedVehicle> vehicles = List.of();
    private int selected = -1;

    public GarageScreen(int entityId) {
        super(Text.literal("PERSONAL GARAGE"));
        parse();
    }

    private void parse() {
        List<OwnedVehicle> list = new ArrayList<>();
        try {
            JsonArray arr = JsonParser.parseString(garageJson).getAsJsonArray();
            for (JsonElement el : arr) {
                var o = el.getAsJsonObject();
                list.add(new OwnedVehicle(
                        o.get("index").getAsInt(),
                        o.get("path").getAsString(),
                        o.get("paint").getAsInt(),
                        o.get("tint").getAsInt(),
                        o.get("wheelStyle").getAsInt(),
                        o.get("plate").getAsString(),
                        o.get("name").getAsString()));
            }
        } catch (Exception ignored) {
        }
        this.vehicles = list;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("SPAWN SELECTED"), b -> {
            if (selected >= 0 && selected < vehicles.size()) {
                IranianCarsClient.sendGarageSpawn(vehicles.get(selected).index());
                close();
            }
        }).dimensions(cx - 160, this.height - 30, 150, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("CLOSE"), b -> close())
                .dimensions(cx + 10, this.height - 30, 150, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int cx = this.width / 2;
        ctx.drawTextWithShadow(this.textRenderer, this.title, cx - 120, 12, 0xFFFFD700);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("Owned vehicles: " + vehicles.size()), cx - 120, 24, 0xFFAAAAAA);

        int x = cx - 210, y = 44, w = 420, rowH = 22;
        ctx.fill(x - 4, y - 4, x + w + 4, y + Math.max(1, vehicles.size()) * rowH + 4, 0xC0000000);
        if (vehicles.isEmpty()) {
            ctx.drawTextWithShadow(this.textRenderer, Text.literal("Your garage is empty."), x + 8, y + 8, 0xFF888888);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal("Buy vehicles at the IRANIAN CAR DEALERSHIP."), x + 8, y + 24, 0xFF888888);
        }
        for (int i = 0; i < vehicles.size(); i++) {
            OwnedVehicle v = vehicles.get(i);
            boolean sel = i == selected;
            int bg = sel ? 0xFF1E3A6E : ((mouseY >= y + i * rowH && mouseY < y + i * rowH + rowH && mouseX >= x && mouseX < x + w) ? 0xFF303030 : 0xFF1A1A1A);
            ctx.fill(x, y + i * rowH, x + w, y + i * rowH + rowH, bg);
            String name = v.name().isEmpty()
                    ? Text.translatable("vehicle.iraniancars." + v.path()).getString()
                    : v.name();
            ctx.drawTextWithShadow(this.textRenderer, Text.literal((sel ? "▶ " : "  ") + name), x + 8, y + i * rowH + 7, 0xFFFFFF);
            ctx.fill(x + w - 70, y + i * rowH + 6, x + w - 40, y + i * rowH + rowH - 6, v.paint() | 0xFF000000);
            ctx.drawBorder(x + w - 70, y + i * rowH + 6, 30, rowH - 12, 0xFF666666);
            if (!v.plate().isEmpty()) {
                ctx.drawTextWithShadow(this.textRenderer, Text.literal(v.plate()), x + w - 130, y + i * rowH + 7, 0xFF7FD4FF);
            }
        }

        // 3D preview of selected vehicle
        if (selected >= 0 && selected < vehicles.size()) {
            OwnedVehicle v = vehicles.get(selected);
            var type = VehicleTypes.byPath(v.path());
            if (type != null) {
                VehiclePreviewRenderer.draw(ctx, type, v.wheelStyle(), v.paint(),
                        (System.currentTimeMillis() % 7200) / 20f, cx - 100, this.height - 90, 10.0f);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int cx = this.width / 2;
        int x = cx - 210, y = 44, w = 420, rowH = 22;
        if (mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + vehicles.size() * rowH) {
            selected = (int) ((mouseY - y) / rowH);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() { return false; }
}
