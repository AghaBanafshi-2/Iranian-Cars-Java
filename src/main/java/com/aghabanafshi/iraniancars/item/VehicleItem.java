package com.aghabanafshi.iraniancars.item;

import com.aghabanafshi.iraniancars.customization.VehicleData;
import com.aghabanafshi.iraniancars.entity.VehicleEntity;
import com.aghabanafshi.iraniancars.garage.GarageManager;
import com.aghabanafshi.iraniancars.registry.ModEntities;
import com.aghabanafshi.iraniancars.registry.VehicleTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.UUID;

/**
 * Spawns the vehicle it represents, applying saved customization.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public class VehicleItem extends Item {

    public VehicleItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        VehicleData data = stack.get(VehicleData.COMPONENT);
        if (data == null || world.isClient) return ActionResult.SUCCESS;

        // Ownership check: the item's owner must be the player (admins bypass)
        if (!data.owner.isEmpty()) {
            UUID owner = UUID.fromString(data.owner);
            if (!owner.equals(user.getUuid()) && !hasAdminPermission(user)) {
                return ActionResult.FAIL;
            }
        }
        // Anti-spam: cooldown + active vehicle limit
        if (!GarageManager.canSpawnVehicle(user)) return ActionResult.FAIL;

        var type = VehicleTypes.get(data.type);
        if (type == null) return ActionResult.FAIL;

        HitResult hit = user.raycast(6.0, 0.0f, false);
        if (hit.getType() == HitResult.Type.MISS) return ActionResult.FAIL;
        BlockPos pos = BlockPos.ofFloored(hit.getPos()).down();

        VehicleEntity vehicle = new VehicleEntity(world, type);
        vehicle.setPosition(hit.getPos().x, hit.getPos().y, hit.getPos().z);
        vehicle.applyCustomization(data.paint, data.tint, data.wheelStyle, data.plate, data.customName);
        vehicle.setOwnerUuid(data.owner.isEmpty() ? null : UUID.fromString(data.owner));
        vehicle.setYaw(user.getYaw() + 90.0f);
        world.spawnEntity(vehicle);

        GarageManager.onVehicleSpawned(user, vehicle);
        return ActionResult.SUCCESS;
    }

    private boolean hasAdminPermission(PlayerEntity player) {
        return player.hasPermissionLevel(2);
    }
}
