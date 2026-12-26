package com.aghabanafshi.iraniancars.network;

import com.aghabanafshi.iraniancars.IranianCars;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * All networking payloads. Server-authoritative: every handler validates.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public final class ModPayloads {

    // ================= C2S =================

    /** Driver input, sent every client tick while driving. */
    public record DriverInput(float throttle, float steer, float brake, boolean handbrake) implements CustomPayload {
        public static final CustomPayload.Id<DriverInput> ID = new CustomPayload.Id<>(Identifier.of(IranianCars.MOD_ID, "driver_input"));
        public static final PacketCodec<PacketByteBuf, DriverInput> CODEC = PacketCodec.of(
                (p, buf) -> { buf.writeFloat(p.throttle); buf.writeFloat(p.steer); buf.writeFloat(p.brake); buf.writeBoolean(p.handbrake); },
                buf -> new DriverInput(buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readBoolean()));
        @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    /** Discrete control actions (engine, gears, lights, horn, signals, door, transmission). */
    public record ControlAction(int action, int value) implements CustomPayload {
        public static final int ENGINE_TOGGLE = 0, GEAR_UP = 1, GEAR_DOWN = 2, REVERSE = 3, NEUTRAL = 4, PARK = 5,
                LIGHTS = 6, HORN = 7, SIGNAL_LEFT = 8, SIGNAL_RIGHT = 9, DOOR = 10, TRANS_AUTO = 11, TRANS_MANUAL = 12;
        public static final CustomPayload.Id<ControlAction> ID = new CustomPayload.Id<>(Identifier.of(IranianCars.MOD_ID, "control_action"));
        public static final PacketCodec<PacketByteBuf, ControlAction> CODEC = PacketCodec.of(
                (p, buf) -> { buf.writeVarInt(p.action); buf.writeVarInt(p.value); },
                buf -> new ControlAction(buf.readVarInt(), buf.readVarInt()));
        @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    /** Request to enter the nearest vehicle (uses the configured Sneak key). */
    public record EnterVehicle() implements CustomPayload {
        public static final CustomPayload.Id<EnterVehicle> ID = new CustomPayload.Id<>(Identifier.of(IranianCars.MOD_ID, "enter_vehicle"));
        public static final PacketCodec<PacketByteBuf, EnterVehicle> CODEC = PacketCodec.of(
                (p, buf) -> {}, buf -> new EnterVehicle());
        @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    /** Purchase a vehicle from the dealership (item-based economy). */
    public record Purchase(String vehiclePath) implements CustomPayload {
        public static final CustomPayload.Id<Purchase> ID = new CustomPayload.Id<>(Identifier.of(IranianCars.MOD_ID, "purchase"));
        public static final PacketCodec<PacketByteBuf, Purchase> CODEC = PacketCodec.of(
                (p, buf) -> buf.writeString(p.vehiclePath),
                buf -> new Purchase(buf.readString(256)));
        @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    /** Spawn an owned vehicle from the personal garage. */
    public record GarageSpawn(int recordIndex) implements CustomPayload {
        public static final CustomPayload.Id<GarageSpawn> ID = new CustomPayload.Id<>(Identifier.of(IranianCars.MOD_ID, "garage_spawn"));
        public static final PacketCodec<PacketByteBuf, GarageSpawn> CODEC = PacketCodec.of(
                (p, buf) -> buf.writeVarInt(p.recordIndex),
                buf -> new GarageSpawn(buf.readVarInt()));
        @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    /** Request garage data + open the garage screen. */
    public record GarageOpen() implements CustomPayload {
        public static final CustomPayload.Id<GarageOpen> ID = new CustomPayload.Id<>(Identifier.of(IranianCars.MOD_ID, "garage_open"));
        public static final PacketCodec<PacketByteBuf, GarageOpen> CODEC = PacketCodec.of(
                (p, buf) -> {}, buf -> new GarageOpen());
        @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    /**
     * Apply customization. target 0 = held vehicle item, 1 = driven vehicle entity.
     */
    public record Customize(int target, int paint, int tint, int wheelStyle, String plate, String name) implements CustomPayload {
        public static final CustomPayload.Id<Customize> ID = new CustomPayload.Id<>(Identifier.of(IranianCars.MOD_ID, "customize"));
        public static final PacketCodec<PacketByteBuf, Customize> CODEC = PacketCodec.of(
                (p, buf) -> { buf.writeVarInt(p.target); buf.writeInt(p.paint); buf.writeInt(p.tint); buf.writeVarInt(p.wheelStyle); buf.writeString(p.plate); buf.writeString(p.name); },
                buf -> new Customize(buf.readVarInt(), buf.readInt(), buf.readInt(), buf.readVarInt(), buf.readString(24), buf.readString(64)));
        @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    // ================= S2C =================

    /** Server tells the client to open a GUI: 0 dealership, 1 garage, 2 customization(item), 3 customization(entity). */
    public record OpenScreen(int screen, int entityId) implements CustomPayload {
        public static final CustomPayload.Id<OpenScreen> ID = new CustomPayload.Id<>(Identifier.of(IranianCars.MOD_ID, "open_screen"));
        public static final PacketCodec<PacketByteBuf, OpenScreen> CODEC = PacketCodec.of(
                (p, buf) -> { buf.writeVarInt(p.screen); buf.writeVarInt(p.entityId); },
                buf -> new OpenScreen(buf.readVarInt(), buf.readVarInt()));
        @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    /** Garage contents as JSON (owned vehicles + customization). */
    public record GarageData(String json) implements CustomPayload {
        public static final CustomPayload.Id<GarageData> ID = new CustomPayload.Id<>(Identifier.of(IranianCars.MOD_ID, "garage_data"));
        public static final PacketCodec<PacketByteBuf, GarageData> CODEC = PacketCodec.of(
                (p, buf) -> buf.writeString(p.json, 262144),
                buf -> new GarageData(buf.readString(262144)));
        @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    // ================= Registration =================

    public static void registerCommon() {
        PayloadTypeRegistry.playC2S().register(DriverInput.ID, DriverInput.CODEC);
        PayloadTypeRegistry.playC2S().register(ControlAction.ID, ControlAction.CODEC);
        PayloadTypeRegistry.playC2S().register(EnterVehicle.ID, EnterVehicle.CODEC);
        PayloadTypeRegistry.playC2S().register(Purchase.ID, Purchase.CODEC);
        PayloadTypeRegistry.playC2S().register(GarageSpawn.ID, GarageSpawn.CODEC);
        PayloadTypeRegistry.playC2S().register(GarageOpen.ID, GarageOpen.CODEC);
        PayloadTypeRegistry.playC2S().register(Customize.ID, Customize.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenScreen.ID, OpenScreen.CODEC);
        PayloadTypeRegistry.playS2C().register(GarageData.ID, GarageData.CODEC);
    }

    public static void registerServerHandlers() {
        NetworkHandlers.registerAll();
        IranianCars.LOGGER.info("IRANIAN CARS 3D (AghaBanafshi): networking registered");
    }
}
