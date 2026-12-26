package com.aghabanafshi.iraniancars.economy;

import com.aghabanafshi.iraniancars.config.ModConfig;
import com.aghabanafshi.iraniancars.registry.VehicleType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/**
 * Item-based economy: vehicles are bought with inventory items (iron, copper, emeralds...).
 * No real-world money. All checks happen server-side.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public final class EconomyManager {

    /** Effective price list (config overrides built-in defaults). */
    public static List<VehicleType.PriceEntry> priceOf(VehicleType type) {
        List<VehicleType.PriceEntry> result = new ArrayList<>();
        var cfg = ModConfig.get();
        List<List<Integer>> entry = cfg.prices.get(type.id.getPath());
        if (entry != null && !entry.isEmpty()) {
            for (List<Integer> pair : entry) {
                if (pair.size() < 2) continue;
                int id = pair.get(0);
                int count = pair.get(1);
                if (id < 0 || count <= 0 || count > 64 * 36) continue; // reject negative/absurd quantities
                Item item = Item.byRawId(id);
                if (item != null) result.add(new VehicleType.PriceEntry(item, count));
            }
            if (!result.isEmpty()) return result;
        }
        return type.price;
    }

    public static boolean canAfford(ServerPlayerEntity player, VehicleType type) {
        for (VehicleType.PriceEntry p : priceOf(type)) {
            if (player.getInventory().count(p.item()) < p.count()) return false;
        }
        return true;
    }

    /** Removes payment items atomically: verify everything first, then charge. */
    public static boolean charge(ServerPlayerEntity player, VehicleType type) {
        List<VehicleType.PriceEntry> price = priceOf(type);
        // Verify
        for (VehicleType.PriceEntry p : price) {
            if (player.getInventory().count(p.item()) < p.count()) return false;
        }
        // Charge
        for (VehicleType.PriceEntry p : price) {
            removeItems(player, p.item(), p.count());
        }
        return true;
    }

    private static void removeItems(ServerPlayerEntity player, Item item, int count) {
        var inventory = player.getInventory();
        int left = count;
        for (int slot = 0; slot < inventory.size() && left > 0; slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (!stack.getItem().equals(item)) continue;
            int take = Math.min(left, stack.getCount());
            stack.decrement(take);
            left -= take;
        }
    }

    public static String priceText(VehicleType type) {
        StringBuilder sb = new StringBuilder();
        for (VehicleType.PriceEntry p : priceOf(type)) {
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(p.count()).append(" × ").append(p.item().getName().getString());
        }
        return sb.toString();
    }

    public static void sendMessage(ServerPlayerEntity player, String msg) {
        player.sendMessage(Text.literal("[Iranian Cars 3D] " + msg), false);
    }
}
