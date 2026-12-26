package com.aghabanafshi.iraniancars.client.gui;

import com.aghabanafshi.iraniancars.client.IranianCarsClient;
import com.aghabanafshi.iraniancars.entity.VehicleEntity;
import com.aghabanafshi.iraniancars.registry.VehicleType;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

/**
 * Vehicle customization (O key): paint color picker, window tint, wheel
 * style, license plate, custom name — with a live 3D preview.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public class CustomizeScreen extends Screen {

    private final VehicleType type;
    private final VehicleEntity entity;   // null when customizing a held item
    private final ItemStack stack;        // null when customizing a driven entity

    private int paint = 0xFFFFFF;
    private int tint = 0;
    private int wheelStyle = 0;
    private String plate = "";
    private String name = "";

    private int paintR = 255, paintG = 255, paintB = 255, tintLevel = 0;

    public CustomizeScreen(VehicleEntity entity, boolean driving) {
        super(Text.literal("VEHICLE CUSTOMIZATION"));
        this.entity = entity;
        this.stack = null;
        this.type = entity.vehicleType();
        this.paint = entity.paint();
        this.tint = entity.tint();
        this.wheelStyle = entity.wheelStyle();
        this.plate = entity.plate();
        this.name = entity.vehicleName() == null ? "" : entity.vehicleName();
        unpack();
    }

    public CustomizeScreen(ItemStack stack, Void unusedMarker) {
        super(Text.literal("VEHICLE CUSTOMIZATION"));
        this.entity = null;
        this.stack = stack;
        var data = stack.get(com.aghabanafshi.iraniancars.customization.VehicleData.COMPONENT);
        this.type = com.aghabanafshi.iraniancars.registry.VehicleTypes.get(data.type);
        this.paint = data.paint;
        this.tint = data.tint;
        this.wheelStyle = data.wheelStyle;
        this.plate = data.plate;
        this.name = data.customName;
        unpack();
    }

    private void unpack() {
        paintR = (paint >> 16) & 0xFF;
        paintG = (paint >> 8) & 0xFF;
        paintB = paint & 0xFF;
        tintLevel = tint & 0xFF;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = 44;

        addDrawableChild(new ColorSlider(cx - 190, y, 170, 16, "R", paintR, v -> { paintR = v; pack(); }));
        addDrawableChild(new ColorSlider(cx - 190, y + 20, 170, 16, "G", paintG, v -> { paintG = v; pack(); }));
        addDrawableChild(new ColorSlider(cx - 190, y + 40, 170, 16, "B", paintB, v -> { paintB = v; pack(); }));
        addDrawableChild(new ColorSlider(cx - 190, y + 64, 170, 16, "TINT", tintLevel, v -> { tintLevel = v; this.tint = v; }));

        addDrawableChild(ButtonWidget.builder(Text.literal("WHEELS: " + wheelStyleName()), b -> {
            wheelStyle = (wheelStyle + 1) % 4;
            b.setMessage(Text.literal("WHEELS: " + wheelStyleName()));
        }).dimensions(cx - 190, y + 88, 170, 20).build());

        TextFieldWidget plateField = new TextFieldWidget(this.textRenderer, cx + 10, y, 120, 16, Text.literal("Plate"));
        plateField.setText(plate);
        plateField.setChangedListener(s -> plate = s);
        plateField.setMaxLength(12);
        addSelectableChild(plateField); // rendered manually below
        this.plateField = plateField;

        TextFieldWidget nameField = new TextFieldWidget(this.textRenderer, cx + 10, y + 24, 120, 16, Text.literal("Name"));
        nameField.setText(name);
        nameField.setChangedListener(s -> name = s);
        nameField.setMaxLength(24);
        addSelectableChild(nameField);
        this.nameField = nameField;

        addDrawableChild(ButtonWidget.builder(Text.literal("SAVE"), b -> {
            int target = entity != null ? 1 : 0;
            IranianCarsClient.sendCustomize(target, paint, tint, wheelStyle, plate, name);
            close();
        }).dimensions(cx + 10, this.height - 30, 90, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("CLOSE"), b -> close())
                .dimensions(cx + 106, this.height - 30, 90, 20).build());
    }

    private TextFieldWidget plateField;
    private TextFieldWidget nameField;

    private void pack() {
        paint = (paintR << 16) | (paintG << 8) | paintB;
    }

    private String wheelStyleName() {
        return switch (wheelStyle) {
            case 1 -> "SPORT";
            case 2 -> "DISH";
            case 3 -> "CHROME";
            default -> "STEEL";
        };
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int cx = this.width / 2;
        ctx.drawTextWithShadow(this.textRenderer, this.title, cx - 190, 12, 0xFFFFD700);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("IRANIAN CARS 3D - CREATED BY AGHABANAFSHI"), cx - 190, 22, 0xFF888888);

        // Live 3D preview
        VehiclePreviewRenderer.draw(ctx, type, wheelStyle, paint,
                (System.currentTimeMillis() % 7200) / 20f, cx + 60, this.height / 2 + 30, 16.0f);

        // Text fields (rendered manually)
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("PLATE:"), cx + 10, y0() - 10, 0xFFFFFF);
        plateField.render(ctx, mouseX, mouseY, delta);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("NAME:"), cx + 10, y0() + 18, 0xFFFFFF);
        nameField.render(ctx, mouseX, mouseY, delta);

        // Current values
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("R" + paintR + " G" + paintG + " B" + paintB), cx - 190, this.height - 44, 0xFFAAAAAA);
    }

    private int y0() { return 44; }

    @Override
    public boolean shouldPause() { return false; }

    /** RGB slider with label + value callback. */
    private static class ColorSlider extends SliderWidget {
        private final String label;
        private final IntConsumer onChange;

        ColorSlider(int x, int y, int w, int h, String label, int initial, IntConsumer onChange) {
            super(x, y, w, h, Text.literal(label), initial / 255.0);
            this.label = label;
            this.onChange = onChange;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            int v = (int) Math.round(this.value * 255);
            setMessage(Text.literal(label + ": " + v));
        }

        @Override
        protected void applyValue() {
            onChange.accept((int) Math.round(this.value * 255));
        }
    }

    @FunctionalInterface
    private interface IntConsumer {
        void accept(int v);
    }
}
