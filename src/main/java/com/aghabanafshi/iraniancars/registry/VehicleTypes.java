package com.aghabanafshi.iraniancars.registry;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;

import com.aghabanafshi.iraniancars.IranianCars;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The complete catalog of Iranian vehicles.
 * Only Iranian-produced or Iranian-assembled vehicles are included.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public final class VehicleTypes {
    private static final Map<Identifier, VehicleType> ALL = new LinkedHashMap<>();

    // Palette of classic Iranian factory paints
    private static final int WHITE   = 0xFFF5F5F0;
    private static final int SILVER  = 0xFFB8BCC2;
    private static final int GREY    = 0xFF6E7379;
    private static final int BLACK   = 0xFF1B1B1E;
    private static final int NAVY    = 0xFF1E3A6E;
    private static final int BLUE    = 0xFF2D6CB5;
    private static final int SKYBLUE = 0xFF9FC4DB;
    private static final int RED     = 0xFFB01822;
    private static final int MAROON  = 0xFF5E1420;
    private static final int GREEN   = 0xFF1F5B38;
    private static final int BEIGE   = 0xFFCBB88C;
    private static final int ORANGE  = 0xFFD2691E;
    private static final int YELLOW  = 0xFFD9B23A;
    private static final int DARKGREEN = 0xFF153A2A;

    private static VehicleType add(VehicleType t) {
        ALL.put(t.id, t);
        return t;
    }

    /** Compact helper for the common sedan shapes. */
    private static VehicleType sedan(String name, int paint, float maxKmh, float accel, float mass,
                                     float grip, VehicleType.EngineFamily fam, int seats, VehicleType.Transmission tr,
                                     Item[] payItems, int[] payCounts) {
        VehicleType t = new VehicleType(idOf(name), VehicleType.BodyType.SEDAN, tr,
                74, 27, 22, 3.0f, 0.38f, 0.40f, 0.30f, 8.0f, 4.5f,
                paint, 0xFF2B2B2B, false,
                maxKmh, accel, 8.5f, mass, grip, 55, 7.5f, fam, seats);
        return priceAll(t, payItems, payCounts);
    }

    private static Identifier idOf(String path) { return Identifier.of(IranianCars.MOD_ID, path); }

    private static VehicleType priceAll(VehicleType t, Item[] items, int[] counts) {
        for (int i = 0; i < items.length; i++) t.price.add(new VehicleType.PriceEntry(items[i], counts[i]));
        return t;
    }

    private static Item[] pay(int code) {
        // 0=cheap(iron+copper) 1=mid(iron+copper) 2=upper(iron+copper+emerald) 3=premium
        return switch (code) {
            case 1 -> new Item[]{Items.IRON_INGOT, Items.COPPER_INGOT};
            case 2 -> new Item[]{Items.IRON_INGOT, Items.COPPER_INGOT, Items.EMERALD};
            case 3 -> new Item[]{Items.IRON_INGOT, Items.COPPER_INGOT, Items.EMERALD, Items.GOLD_INGOT};
            default -> new Item[]{Items.IRON_INGOT, Items.COPPER_INGOT};
        };
    }

    private static int[] cnt(int code) {
        return switch (code) {
            case 1 -> new int[]{12, 4};
            case 2 -> new int[]{16, 6, 1};
            case 3 -> new int[]{24, 8, 2, 4};
            default -> new int[]{8, 2};
        };
    }

    static {
        // ==================== IRAN KHODRO ====================
        // Peugeot 405 family (Khodro sedan, the classic Tehran taxi)
        add(sedan("peugeot_405_glx", WHITE, 175, 5.5f, 1010, 1.0f, VehicleType.EngineFamily.STD_I4, 5, VehicleType.Transmission.BOTH, pay(1), cnt(1)));
        add(sedan("peugeot_405_slx", SILVER, 180, 5.8f, 1030, 1.0f, VehicleType.EngineFamily.STD_I4, 5, VehicleType.Transmission.BOTH, pay(1), cnt(1)));
        add(sedan("peugeot_pars", NAVY, 185, 6.0f, 1050, 1.05f, VehicleType.EngineFamily.STD_I4, 5, VehicleType.Transmission.BOTH, pay(1), cnt(1)));
        add(sedan("peugeot_pars_elx", BLACK, 188, 6.2f, 1060, 1.05f, VehicleType.EngineFamily.STD_I4, 5, VehicleType.Transmission.BOTH, pay(2), cnt(2)));
        // Peugeot 206 (hatchback)
        add(hatch("peugeot_206_type2", RED, 175, 6.0f, 950, 1.15f, VehicleType.EngineFamily.SMALL_I4, 5, VehicleType.Transmission.BOTH, pay(1), cnt(1)));
        add(hatch("peugeot_206_type5", SKYBLUE, 178, 6.2f, 965, 1.15f, VehicleType.EngineFamily.SMALL_I4, 5, VehicleType.Transmission.BOTH, pay(1), cnt(1)));
        add(hatch("peugeot_207i", GREEN, 190, 6.8f, 1000, 1.2f, VehicleType.EngineFamily.TURBO_I4, 5, VehicleType.Transmission.BOTH, pay(2), cnt(2)));
        // Samand family
        add(sedan("samand_lx", SILVER, 180, 5.9f, 1100, 1.0f, VehicleType.EngineFamily.STD_I4, 5, VehicleType.Transmission.BOTH, pay(2), cnt(2)));
        add(sedan("samand_se", GREY, 178, 5.7f, 1090, 1.0f, VehicleType.EngineFamily.STD_I4, 5, VehicleType.Transmission.BOTH, pay(1), cnt(1)));
        add(sedan("samand_soren", NAVY, 185, 6.1f, 1120, 1.05f, VehicleType.EngineFamily.STD_I4, 5, VehicleType.Transmission.BOTH, pay(2), cnt(2)));
        add(sedan("soren_plus", BLACK, 190, 6.4f, 1140, 1.1f, VehicleType.EngineFamily.TURBO_I4, 5, VehicleType.Transmission.BOTH, pay(2), cnt(2)));
        // Dena family
        add(sedan("dena", MAROON, 185, 6.2f, 1130, 1.1f, VehicleType.EngineFamily.STD_I4, 5, VehicleType.Transmission.BOTH, pay(2), cnt(2)));
        add(sedan("dena_plus", WHITE, 192, 6.6f, 1150, 1.12f, VehicleType.EngineFamily.TURBO_I4, 5, VehicleType.Transmission.BOTH, pay(2), cnt(2)));
        add(sedan("dena_plus_turbo", BLUE, 200, 7.2f, 1170, 1.15f, VehicleType.EngineFamily.TURBO_I4, 5, VehicleType.Transmission.BOTH, pay(3), cnt(3)));
        // Runna / Tara
        add(sedan("runna", SILVER, 195, 6.8f, 1120, 1.18f, VehicleType.EngineFamily.TURBO_I4, 5, VehicleType.Transmission.BOTH, pay(3), cnt(3)));
        add(sedan("runna_plus", BLACK, 200, 7.0f, 1140, 1.2f, VehicleType.EngineFamily.TURBO_I4, 5, VehicleType.Transmission.BOTH, pay(3), cnt(3)));
        add(sedan("tara", NAVY, 205, 7.4f, 1180, 1.22f, VehicleType.EngineFamily.TURBO_I4, 5, VehicleType.Transmission.BOTH, pay(3), cnt(3)));
        // Arisan (van on Samand platform)
        add(addVan("arisan", WHITE, 150, 4.5f, 1300, 0.85f, 5));
        add(addVan("arisan_2", SILVER, 152, 4.6f, 1320, 0.85f, 5));
        // Paykan (the legend) + pickup + wagon
        add(sedan("paykan", BEIGE, 140, 4.2f, 950, 0.85f, VehicleType.EngineFamily.SMALL_I4, 5, VehicleType.Transmission.MANUAL, pay(0), cnt(0)));
        add(pickup("paykan_pickup", SKYBLUE, 130, 3.8f, 1000, 0.85f, 2, pay(0), cnt(0)));
        add(wagon("paykan_wagon", BEIGE, 138, 4.0f, 990, 0.85f, VehicleType.EngineFamily.SMALL_I4, 5, pay(0), cnt(0)));
        add(sedan("rey", MAROON, 150, 4.6f, 980, 0.9f, VehicleType.EngineFamily.SMALL_I4, 5, VehicleType.Transmission.MANUAL, pay(1), cnt(1)));

        // ==================== SAIPA ====================
        // Pride family
        add(hatch("pride_111", WHITE, 140, 4.4f, 780, 0.95f, VehicleType.EngineFamily.SMALL_I4, 4, VehicleType.Transmission.MANUAL, pay(0), cnt(0)));
        add(sedan("pride_131", RED, 145, 4.5f, 790, 0.95f, VehicleType.EngineFamily.SMALL_I4, 4, VehicleType.Transmission.MANUAL, pay(0), cnt(0)));
        add(wagon("pride_132", SKYBLUE, 142, 4.4f, 820, 0.95f, VehicleType.EngineFamily.SMALL_I4, 5, pay(0), cnt(0)));
        add(hatch("pride_141", YELLOW, 138, 4.3f, 800, 0.92f, VehicleType.EngineFamily.SMALL_I4, 4, VehicleType.Transmission.MANUAL, pay(0), cnt(0)));
        add(pickup("pride_pickup", WHITE, 135, 4.0f, 850, 0.9f, 2, pay(0), cnt(0)));
        // Tiba / Saina / Quick
        add(hatch("tiba", BLUE, 150, 5.0f, 870, 1.0f, VehicleType.EngineFamily.SMALL_I4, 4, VehicleType.Transmission.BOTH, pay(1), cnt(1)));
        add(hatch("tiba2", RED, 155, 5.2f, 880, 1.0f, VehicleType.EngineFamily.SMALL_I4, 4, VehicleType.Transmission.BOTH, pay(1), cnt(1)));
        add(sedan("saina", SILVER, 155, 5.2f, 930, 1.0f, VehicleType.EngineFamily.SMALL_I4, 5, VehicleType.Transmission.BOTH, pay(1), cnt(1)));
        add(sedan("saina_s_quick", GREY, 158, 5.4f, 940, 1.05f, VehicleType.EngineFamily.SMALL_I4, 5, VehicleType.Transmission.BOTH, pay(1), cnt(1)));
        add(hatch("quick_r", ORANGE, 160, 5.6f, 900, 1.1f, VehicleType.EngineFamily.SMALL_I4, 4, VehicleType.Transmission.BOTH, pay(1), cnt(1)));
        // Shahin / Atlas / Sahand
        add(sedan("shahin", NAVY, 180, 6.0f, 1050, 1.1f, VehicleType.EngineFamily.STD_I4, 5, VehicleType.Transmission.BOTH, pay(2), cnt(2)));
        add(suv("atlas", WHITE, 165, 5.5f, 1450, 0.95f, VehicleType.EngineFamily.STD_I4, 5, pay(2), cnt(2)));
        add(suv("sahand", GREEN, 160, 5.3f, 1420, 0.95f, VehicleType.EngineFamily.STD_I4, 5, pay(2), cnt(2)));
        // Zamyad pickups
        add(pickup("zamyad_z24", NAVY, 130, 3.6f, 1500, 0.8f, 2, pay(1), cnt(1)));
        add(pickup("saipa_bardo", SILVER, 140, 4.0f, 1500, 0.85f, 2, pay(1), cnt(1)));

        // ==================== OTHER IRANIAN-PRODUCED / ASSEMBLED ====================
        add(pickup("peugeot_rd", WHITE, 150, 4.8f, 1100, 0.9f, 2, pay(1), cnt(1)));
        add(pickup("nissan_junior", RED, 135, 3.8f, 1450, 0.8f, 2, pay(1), cnt(1)));
        add(suv("morattab_patrol", DARKGREEN, 140, 4.2f, 1800, 0.8f, VehicleType.EngineFamily.DIESEL_I4, 6, pay(2), cnt(2)));
        add(suv("morattab_landrover", DARKGREEN, 120, 3.8f, 1500, 0.8f, VehicleType.EngineFamily.DIESEL_I4, 4, pay(1), cnt(1)));
        add(addVan("saipa_chavan", WHITE, 125, 3.5f, 1400, 0.8f, 5));
        add(addTruck("saipa_151", SILVER, 110, 3.0f, 2300, 0.7f, VehicleType.EngineFamily.DIESEL_I4, 3));
        add(addMicro("saipa_nissan_vanette", WHITE, 130, 3.6f, 1300, 0.8f, 5));
        add(sport("azarakhsh", RED, 240, 9.5f, 1000, 1.3f, VehicleType.EngineFamily.SPORT_I4, 2, pay(3), cnt(3)));
        add(sport("m07_saba", YELLOW, 210, 8.5f, 980, 1.25f, VehicleType.EngineFamily.SPORT_I4, 2, pay(3), cnt(3)));
    }

    private static VehicleType hatch(String name, int paint, float kmh, float acc, float mass, float grip,
                                     VehicleType.EngineFamily fam, int seats, VehicleType.Transmission tr, Item[] p, int[] c) {
        VehicleType t = new VehicleType(idOf(name), VehicleType.BodyType.HATCHBACK, tr,
                62, 26, 23, 3.0f, 0.30f, 0.44f, 0.38f, 7.5f, 4.5f,
                paint, 0xFF2B2B2B, false,
                kmh, acc, 8.0f, mass, grip, 45, 6.5f, fam, seats);
        return priceAll(t, p, c);
    }

    private static VehicleType wagon(String name, int paint, float kmh, float acc, float mass, float grip,
                                     VehicleType.EngineFamily fam, int seats, Item[] p, int[] c) {
        VehicleType t = new VehicleType(idOf(name), VehicleType.BodyType.WAGON, VehicleType.Transmission.MANUAL,
                72, 27, 23, 3.0f, 0.35f, 0.44f, 0.38f, 8.0f, 4.5f,
                paint, 0xFF2B2B2B, false,
                kmh, acc, 8.0f, mass, grip, 55, 7.0f, fam, seats);
        return priceAll(t, p, c);
    }


    private static VehicleType pickup(String name, int paint, float kmh, float acc, float mass, float grip,
                                      int seats, Item[] p, int[] c) {
        VehicleType t = new VehicleType(idOf(name), VehicleType.BodyType.PICKUP, VehicleType.Transmission.MANUAL,
                76, 27, 21, 3.5f, 0.34f, 0.30f, 0.0f, 9.0f, 5.0f,
                paint, 0xFF2B2B2B, true,
                kmh, acc, 7.5f, mass, grip, 60, 10.0f, VehicleType.EngineFamily.DIESEL_I4, seats);
        return priceAll(t, p, c);
    }

    private static VehicleType suv(String name, int paint, float kmh, float acc, float mass, float grip,
                                   VehicleType.EngineFamily fam, int seats, Item[] p, int[] c) {
        VehicleType t = new VehicleType(idOf(name), VehicleType.BodyType.SUV, VehicleType.Transmission.BOTH,
                80, 29, 27, 4.5f, 0.36f, 0.40f, 0.34f, 10.0f, 5.5f,
                paint, 0xFF2B2B2B, false,
                kmh, acc, 8.0f, mass, grip, 70, 11.0f, fam, seats);
        return priceAll(t, p, c);
    }

    private static VehicleType sport(String name, int paint, float kmh, float acc, float mass, float grip,
                                     VehicleType.EngineFamily fam, int seats, Item[] p, int[] c) {
        VehicleType t = new VehicleType(idOf(name), VehicleType.BodyType.SPORT, VehicleType.Transmission.BOTH,
                66, 26, 19, 2.5f, 0.40f, 0.36f, 0.28f, 8.0f, 5.0f,
                paint, 0xFF2B2B2B, false,
                kmh, acc, 10.5f, mass, grip, 55, 9.0f, fam, seats);
        return priceAll(t, p, c);
    }

    private static VehicleType addVan(String name, int paint, float kmh, float acc, float mass, float grip, int seats) {
        VehicleType t = new VehicleType(idOf(name), VehicleType.BodyType.MICRO, VehicleType.Transmission.MANUAL,
                78, 28, 26, 3.5f, 0.26f, 0.55f, 0.42f, 8.5f, 5.0f,
                paint, 0xFF333333, false,
                kmh, acc, 7.0f, mass, grip, 60, 9.5f, VehicleType.EngineFamily.SMALL_I4, seats);
        return t.price(Items.IRON_INGOT, 14).price(Items.COPPER_INGOT, 5);
    }

    private static VehicleType addTruck(String name, int paint, float kmh, float acc, float mass, float grip,
                                        VehicleType.EngineFamily fam, int seats) {
        VehicleType t = new VehicleType(idOf(name), VehicleType.BodyType.PICKUP, VehicleType.Transmission.MANUAL,
                88, 30, 24, 4.0f, 0.30f, 0.28f, 0.0f, 10.0f, 5.5f,
                paint, 0xFF2B2B2B, true,
                kmh, acc, 6.5f, mass, grip, 80, 14.0f, fam, seats);
        return t.price(Items.IRON_INGOT, 18).price(Items.COPPER_INGOT, 6);
    }

    private static VehicleType addMicro(String name, int paint, float kmh, float acc, float mass, float grip, int seats) {
        VehicleType t = new VehicleType(idOf(name), VehicleType.BodyType.MICRO, VehicleType.Transmission.MANUAL,
                80, 28, 26, 3.5f, 0.28f, 0.50f, 0.40f, 8.5f, 5.0f,
                paint, 0xFF333333, false,
                kmh, acc, 7.0f, mass, grip, 60, 9.5f, VehicleType.EngineFamily.SMALL_I4, seats);
        return t.price(Items.IRON_INGOT, 14).price(Items.COPPER_INGOT, 5);
    }

    public static Collection<VehicleType> all() { return ALL.values(); }

    public static VehicleType get(Identifier id) { return ALL.get(id); }

    public static VehicleType byPath(String path) {
        return ALL.get(Identifier.of(IranianCars.MOD_ID, path));
    }

    public static int size() { return ALL.size(); }
}
