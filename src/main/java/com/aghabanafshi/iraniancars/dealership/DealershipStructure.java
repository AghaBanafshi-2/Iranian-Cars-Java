package com.aghabanafshi.iraniancars.dealership;

import com.aghabanafshi.iraniancars.IranianCars;
import com.aghabanafshi.iraniancars.economy.EconomyManager;
import com.aghabanafshi.iraniancars.entity.VehicleEntity;
import com.aghabanafshi.iraniancars.registry.ModEntities;
import com.aghabanafshi.iraniancars.registry.VehicleType;
import com.aghabanafshi.iraniancars.registry.VehicleTypes;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds the IRANIAN CAR DEALERSHIP structure: glass showroom, reception,
 * display platforms with Iranian cars, information boards and a parking area.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
final class DealershipStructure {
    private final ServerWorld world;
    private final BlockPos origin; // front-left corner of the lot, y = ground level
    private static final int LOT_W = 40;  // x extent
    private static final int LOT_D = 34;  // z extent
    private static final int SHOWROOM_W = 28;
    private static final int SHOWROOM_D = 18;
    private static final int WALL_H = 8;

    DealershipStructure(ServerWorld world, BlockPos origin) {
        this.world = world;
        this.origin = origin;
    }

    private void set(BlockPos pos, Block block) {
        world.setBlockState(pos, block.getDefaultState());
    }

    void build() {
        BlockPos p = origin;
        // ---- Parking area floor ----
        for (int x = 0; x < LOT_W; x++) {
            for (int z = 0; z < LOT_D; z++) {
                set(p.add(x, -1, z), Blocks.STONE_BRICKS);
            }
        }
        // Parking lot white lines in front of showroom
        for (int x = 2; x < LOT_W - 2; x += 6) {
            for (int z = SHOWROOM_D + 3; z < SHOWROOM_D + 12; z++) {
                set(p.add(x, -1, z), Blocks.WHITE_CONCRETE);
            }
        }

        // ---- Showroom: glass walls, polished floor, lit interior ----
        int wx = 3, wz = 2; // showroom top-left within lot
        for (int x = 0; x < SHOWROOM_W; x++) {
            for (int z = 0; z < SHOWROOM_D; z++) {
                for (int y = 0; y < WALL_H; y++) {
                    boolean border = x == 0 || z == 0 || x == SHOWROOM_W - 1 || z == SHOWROOM_D - 1;
                    boolean floorOrRoof = y == 0 || y == WALL_H - 1;
                    BlockPos bp = p.add(wx + x, y, wz + z);
                    if (floorOrRoof) {
                        set(bp, y == 0 ? Blocks.POLISHED_ANDESITE : Blocks.SMOOTH_STONE_SLAB);
                    } else if (border) {
                        boolean pillar = (x % 7 == 0 || x == SHOWROOM_W - 1) && (z % 9 == 0 || z == SHOWROOM_D - 1);
                        boolean entrance = z == 0 && x > SHOWROOM_W / 2 - 3 && x < SHOWROOM_W / 2 + 3;
                        set(bp, pillar ? Blocks.POLISHED_GRANITE : entrance ? Blocks.AIR : Blocks.GLASS);
                    } else {
                        set(bp, Blocks.AIR);
                    }
                }
            }
        }

        // Interior lighting
        for (int x = 5; x < SHOWROOM_W; x += 6) {
            for (int z = 5; z < SHOWROOM_D; z += 6) {
                set(p.add(wx + x, WALL_H - 2, wz + z), Blocks.LANTERN);
            }
        }

        // ---- Display platforms + Iranian cars inside the showroom ----
        List<BlockPos> platforms = new ArrayList<>();
        platforms.add(p.add(wx + 5, 1, wz + 6));
        platforms.add(p.add(wx + 13, 1, wz + 6));
        platforms.add(p.add(wx + 21, 1, wz + 6));
        platforms.add(p.add(wx + 5, 1, wz + 13));
        platforms.add(p.add(wx + 21, 1, wz + 13));

        List<String> displayVehicles = List.of(
                "peugeot_405_glx", "samand_lx", "pride_131", "dena_plus", "peugeot_206_type5");
        for (int i = 0; i < platforms.size(); i++) {
            BlockPos plat = platforms.get(i);
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                set(plat.add(dx, -1, dz), dx == 0 && dz == 0 ? Blocks.POLISHED_GRANITE : Blocks.STONE_BRICKS);
            }
            spawnDisplayVehicle(plat.add(0, 0, 0), displayVehicles.get(i % displayVehicles.size()));
        }

        // ---- Reception desk ----
        BlockPos desk = p.add(wx + 2, 1, wz + 2);
        for (int dx = 0; dx < 4; dx++) {
            set(desk.add(dx, 0, 0), Blocks.BIRCH_SLAB);
            set(desk.add(dx, -1, 0), Blocks.BIRCH_LOG);
        }

        // ---- Vehicle information boards (wall signs with name + price) ----
        List<String> boardVehicles = List.of(
                "pride_131", "peugeot_405_glx", "peugeot_206_type2", "samand_lx", "dena_plus", "shahin", "tara", "zamyad_z24");
        int boardIndex = 0;
        for (int x = 4; x < SHOWROOM_W - 2 && boardIndex < boardVehicles.size(); x += 3) {
            BlockPos bp = p.add(wx + x, 3, wz + SHOWROOM_D - 1);
            world.setBlockState(bp, Blocks.OAK_WALL_SIGN.getDefaultState()
                    .with(WallSignBlock.FACING, Direction.NORTH));
            if (world.getBlockEntity(bp) instanceof SignBlockEntity sign) {
                String path = boardVehicles.get(boardIndex);
                VehicleType t = VehicleTypes.byPath(path);
                SignText text = new SignText().withColor(DyeColor.BLACK).withGlowing(true);
                text = text.withMessage(0, Text.literal(""));
                text = text.withMessage(1, Text.literal(t == null ? path : displayName(path)));
                text = text.withMessage(2, Text.literal(t == null ? "" : EconomyManager.priceText(t)));
                text = text.withMessage(3, Text.literal("AghaBanafshi"));
                sign.setText(text, true);
            }
            boardIndex++;
        }

        // ---- Rooftop sign: IRANIAN CAR DEALERSHIP ----
        BlockPos signPos = p.add(wx + SHOWROOM_W / 2 - 4, WALL_H, wz + 1);
        for (int dx = 0; dx < 9; dx++) {
            set(signPos.add(dx, 0, 0), dx % 2 == 0 ? Blocks.GREEN_CONCRETE : Blocks.WHITE_CONCRETE);
        }

        // ---- Outdoor test cars in the parking area ----
        spawnDisplayVehicle(p.add(6, 0, SHOWROOM_D + 6), "peugeot_pars");
        spawnDisplayVehicle(p.add(12, 0, SHOWROOM_D + 6), "tiba2");
        spawnDisplayVehicle(p.add(24, 0, SHOWROOM_D + 6), "zamyad_z24");
        spawnDisplayVehicle(p.add(30, 0, SHOWROOM_D + 6), "paykan");

        IranianCars.LOGGER.info("IRANIAN CARS 3D (AghaBanafshi): dealership structure built");
    }

    private String displayName(String path) {
        // Short title-case name; full localized names live in lang files
        String[] parts = path.split("_");
        StringBuilder sb = new StringBuilder();
        for (String s : parts) {
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(Character.toUpperCase(s.charAt(0))).append(s.substring(1));
        }
        return sb.length() > 28 ? sb.substring(0, 28) : sb.toString();
    }

    private void spawnDisplayVehicle(BlockPos pos, String vehiclePath) {
        VehicleType type = VehicleTypes.byPath(vehiclePath);
        if (type == null) return;
        VehicleEntity vehicle = new VehicleEntity(world, type);
        vehicle.setPosition(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        vehicle.setYaw(180.0f);
        vehicle.setDisplay(true);

        world.spawnEntity(vehicle);
    }
}
