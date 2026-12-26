package com.aghabanafshi.iraniancars.registry;

import com.aghabanafshi.iraniancars.IranianCars;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

/**
 * Sound events. Engine loops come in 5 families so a Pride does not sound
 * like a Dena or a Zamyad diesel.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public final class ModSounds {
    public static final SoundEvent HORN = register("horn");
    public static final SoundEvent GEAR_SHIFT = register("gear_shift");
    public static final SoundEvent DOOR_OPEN = register("door_open");
    public static final SoundEvent DOOR_CLOSE = register("door_close");
    public static final SoundEvent BRAKE = register("brake");
    public static final SoundEvent SIGNAL_TICK = register("signal_tick");
    public static final SoundEvent PURCHASE = register("purchase");

    private static SoundEvent register(String path) {
        return Registry.register(Registries.SOUND_EVENT, Identifier.of(IranianCars.MOD_ID, path), SoundEvent.of(Identifier.of(IranianCars.MOD_ID, path)));
    }

    // Engine family sounds: start / stop / loop per family
    public static SoundEvent engineStart(VehicleType.EngineFamily f) { return get("engine_" + fam(f) + "_start"); }
    public static SoundEvent engineStop(VehicleType.EngineFamily f) { return get("engine_" + fam(f) + "_stop"); }
    public static SoundEvent engineLoop(VehicleType.EngineFamily f) { return get("engine_" + fam(f) + "_loop"); }

    private static String fam(VehicleType.EngineFamily f) {
        return switch (f) {
            case SMALL_I4 -> "small";
            case STD_I4 -> "std";
            case TURBO_I4 -> "turbo";
            case DIESEL_I4 -> "diesel";
            case SPORT_I4 -> "sport";
        };
    }

    private static SoundEvent get(String path) {
        return Registries.SOUND_EVENT.get(Identifier.of(IranianCars.MOD_ID, path));
    }

    public static void init() {
        // Register the family sounds
        for (String f : new String[]{"small", "std", "turbo", "diesel", "sport"}) {
            register("engine_" + f + "_start");
            register("engine_" + f + "_stop");
            register("engine_" + f + "_loop");
        }
        IranianCars.LOGGER.info("IRANIAN CARS 3D (AghaBanafshi): sounds registered");
    }
}
