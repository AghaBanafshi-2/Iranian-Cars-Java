package com.aghabanafshi.iraniancars.client.gui;

import com.aghabanafshi.iraniancars.client.IranianCarsClient;
import com.aghabanafshi.iraniancars.economy.EconomyManager;
import com.aghabanafshi.iraniancars.registry.VehicleType;
import com.aghabanafshi.iraniancars.registry.VehicleTypes;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * IRANIAN CAR DEALERSHIP purchase screen: browse, inspect, buy with items.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public class DealershipScreen extends Screen {

    private final List<VehicleType> vehicles = new ArrayList<>(VehicleTypes.all());
    private int scroll = 0;
    private static final int ROWS = 8;
    private int selected = -1;
    private float previewAngle = 0;

    public DealershipScreen() {
        super(Text.literal("IRANIAN CAR DEALERSHIP"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("◄"), b -> { scroll = Math.max(0, scroll - 1); })
                .dimensions(cx - 210, 30, 20, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("►"), b -> {
                    scroll = Math.min(Math.max(0, vehicles.size() - ROWS), scroll + 1);
                }).dimensions(cx + 190, 30, 20, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("CLOSE"), b -> close())
                .dimensions(cx - 50, this.height - 30, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("BUY SELECTED"), b -> {
                    if (selected >= 0 && selected < vehicles.size()) {
                        IranianCarsClient.sendPurchase(vehicles.get(selected).id.getPath());
                    }
                }).dimensions(cx + 100, this.height - 60, 140, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int cx = this.width / 2;

        ctx.drawTextWithShadow(this.textRenderer, this.title, cx - 100, 12, 0xFFFFD700);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("CREATED BY AGHABANAFSHI"), cx - 100, 24, 0xFF888888);

        // Vehicle list
        int x = cx - 210, y = 56, w = 420;
        ctx.fill(x - 4, y - 4, x + w + 4, y + ROWS * 18 + 4, 0xC0000000);
        for (int i = 0; i < ROWS; i++) {
            int idx = scroll + i;
            if (idx >= vehicles.size()) break;
            VehicleType t = vehicles.get(idx);
            boolean hovered = mouseX >= x && mouseX < x + w && mouseY >= y + i * 18 && mouseY < y + i * 18 + 18;
            int bg = idx == selected ? 0xFF1E3A6E : hovered ? 0xFF303030 : 0xFF1A1A1A;
            ctx.fill(x, y + i * 18, x + w, y + i * 18 + 18, bg);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(displayName(t)), x + 6, y + i * 18 + 5, 0xFFFFFF);
            String price = EconomyManager.priceText(t);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal(price.length() > 40 ? price.substring(0, 40) : price),
                    x + w - 6 - this.textRenderer.getWidth(Text.literal(price.length() > 40 ? price.substring(0, 40) : price)), y + i * 18 + 5, 0xFF7FD4FF);
            if (hovered && this.mouseWasClicked(mouseX, mouseY)) {
                // handled in mouseClicked
            }
        }

        // Spec panel + 3D preview of selected vehicle
        if (selected >= 0 && selected < vehicles.size()) {
            VehicleType t = vehicles.get(selected);
            previewAngle += 0.6f;
            VehiclePreviewRenderer.draw(ctx, t, 0, t.paintColor, previewAngle, cx - 140, this.height - 100, 11.0f);
            int sx = cx - 90, sy = this.height - 130;
            ctx.drawTextWithShadow(this.textRenderer, Text.literal("MAX SPEED: " + (int) t.maxSpeedKmh + " KM/H"), sx, sy, 0xFFFFFF);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal("0-100: " + String.format("%.1f", 27.8 / t.acceleration) + "s (approx)"), sx, sy + 10, 0xFFFFFF);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal("MASS: " + (int) t.mass + " KG | SEATS: " + t.seatCount), sx, sy + 20, 0xFFFFFF);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal("TRANSMISSION: " + t.transmission), sx, sy + 30, 0xFFFFFF);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal("ENGINE: " + t.engineFamily), sx, sy + 40, 0xFFFFFF);
            ctx.drawTextWithShadow(this.textRenderer, Text.literal("PRICE: " + EconomyManager.priceText(t)), sx, sy + 50, 0xFFFFD700);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int cx = this.width / 2;
        int x = cx - 210, y = 56, w = 420;
        if (mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + ROWS * 18) {
            int row = (int) ((mouseY - y) / 18);
            int idx = scroll + row;
            if (idx >= 0 && idx < vehicles.size()) selected = idx;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll = MathHelper.clamp(scroll - (int) vertical, 0, Math.max(0, vehicles.size() - ROWS));
        return true;
    }

    private boolean mouseWasClicked(double mouseX, double mouseY) { return false; }

    private String displayName(VehicleType t) {
        String name = Text.translatable(t.nameKey()).getString();
        return name.isEmpty() ? t.id.getPath() : name;
    }

    @Override
    public boolean shouldPause() { return false; }
}
