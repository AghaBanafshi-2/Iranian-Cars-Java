package com.aghabanafshi.iraniancars.client.model;

import com.aghabanafshi.iraniancars.registry.VehicleType;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

/**
 * Procedural 3D vehicle model factory.
 *
 * Every vehicle gets genuine 3D geometry: body shell with hood/cabin/trunk
 * shaped by its body type, separate transparent glass panes, a fully modeled
 * interior (dashboard, steering wheel, seats, console, pedals, mirrors,
 * carpet, roof lining) and four wheels with rims.
 *
 * Coordinate system: car space in units (1 unit = 1/16 block),
 * x = right, z = front is NEGATIVE z (vanilla model convention),
 * y = up (converted to the y-down model space via 24 - y).
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public final class VehicleModelFactory {

    // Shared texture atlas coordinates (see assets/iraniancars/textures/entity/)
    public static final Identifier BODY_TEXTURE = Identifier.of("iraniancars", "textures/entity/vehicle_body.png");
    public static final Identifier DETAIL_TEXTURE = Identifier.of("iraniancars", "textures/entity/vehicle_detail.png");
    public static final Identifier GLASS_TEXTURE = Identifier.of("iraniancars", "textures/entity/glass.png");

    // UV origins in the shared detail atlas
    private static final int UV_TIRE = 0, UV_RIM = 16, UV_HEADLIGHT = 32, UV_TAILLIGHT = 40;
    private static final int UV_BUMPER = 48, UV_DASH = 0, UV_SEAT = 32, UV_STEERING = 48;
    private static final int UV_LINING = 0, UV_CARPET = 16, UV_PLATE = 32, UV_GRILLE = 40;
    private static final int UV_CHROME = 56, UV_CONSOLE = 48;

    private static final Map<String, VehicleModel> CACHE = new HashMap<>();

    public static VehicleModel get(VehicleType type, int wheelStyle) {
        String key = type.id + "/" + wheelStyle;
        return CACHE.computeIfAbsent(key, k -> build(type, wheelStyle));
    }

    private static VehicleModel build(VehicleType type, int wheelStyle) {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        ModelPartData body = root.addChild("body", ModelPartBuilder.create(), ModelTransform.origin(0, 0, 0));
        ModelPartData detail = root.addChild("detail", ModelPartBuilder.create(), ModelTransform.origin(0, 0, 0));
        ModelPartData glass = root.addChild("glass", ModelPartBuilder.create(), ModelTransform.origin(0, 0, 0));

        float L = type.length, W = type.width, H = type.height, gc = type.groundClearance;
        float hoodF = type.hoodLength, cabinF = type.cabinLength, roofF = type.roofLength;
        float r = type.wheelRadius, ww = type.wheelWidth;

        float frontZ = -L / 2f, rearZ = L / 2f;
        float belt = gc + 3 + (H - gc) * 0.42f;   // beltline height
        float cabinFront = frontZ + hoodF * L;     // windshield base
        float cabinRear = cabinFront + cabinF * L; // greenhouse rear
        boolean hasTrunk = type.bodyType != VehicleType.BodyType.HATCHBACK
                && type.bodyType != VehicleType.BodyType.WAGON
                && type.bodyType != VehicleType.BodyType.SUV
                && type.bodyType != VehicleType.BodyType.MICRO;
        boolean pickup = type.bodyType == VehicleType.BodyType.PICKUP;
        float roofY = H;

        // ================= BODY (painted shell) =================
        // Lower body box between the axles
        box(body, "lower_body", -W / 2, W / 2, gc, belt, frontZ + 1.5f, rearZ - 1.5f, 0);
        // Hood
        if (!pickup && type.bodyType != VehicleType.BodyType.MICRO) {
            box(body, "hood", -W / 2, W / 2, belt - 2, belt, frontZ + 1.5f, cabinFront, 8);
        } else if (type.bodyType == VehicleType.BodyType.MICRO) {
            // Short van hood
            box(body, "hood", -W / 2, W / 2, belt - 2, belt, frontZ + 1.5f, cabinFront, 8);
        } else {
            // Pickup cab front
            box(body, "hood", -W / 2, W / 2, belt - 2, belt, frontZ + 1.5f, cabinFront, 8);
        }
        // Trunk / rear deck
        if (hasTrunk) {
            box(body, "trunk", -W / 2, W / 2, belt - 2, belt, cabinRear, rearZ - 1.5f, 8);
        } else if (pickup) {
            // Pickup bed: floor + side walls + tailgate
            box(body, "bed_floor", -W / 2 + 1, W / 2 - 1, belt - 2.5f, belt - 2, cabinRear, rearZ - 1.5f, 8);
            box(body, "bed_wall_l", -W / 2, -W / 2 + 1, belt - 2, belt + 2, cabinRear, rearZ - 1.5f, 8);
            box(body, "bed_wall_r", W / 2 - 1, W / 2, belt - 2, belt + 2, cabinRear, rearZ - 1.5f, 8);
            box(body, "tailgate", -W / 2, W / 2, belt - 2, belt + 2, rearZ - 1.5f, rearZ - 0.5f, 8);
        } else {
            // Hatchback/wagon/SUV: full-width rear deck up to roof
            box(body, "rear_deck", -W / 2, W / 2, belt - 2, belt, cabinRear, rearZ - 1.5f, 8);
        }
        // Roof (greenhouse top)
        float glassFrontZ = cabinFront + 3.5f;
        float glassRearZ = cabinRear - 1.5f;
        box(body, "roof", -W / 2 + 1.2f, W / 2 - 1.2f, roofY - 1.5f, roofY, glassFrontZ - 0.5f, glassRearZ + 0.5f, 16);
        // A-pillars and C-pillars
        box(body, "pillar_a_l", -W / 2 + 0.8f, -W / 2 + 2.0f, belt - 1, roofY, cabinFront, cabinFront + 2.5f, 16);
        box(body, "pillar_a_r", W / 2 - 2.0f, W / 2 - 0.8f, belt - 1, roofY, cabinFront, cabinFront + 2.5f, 16);
        box(body, "pillar_c_l", -W / 2 + 0.8f, -W / 2 + 2.0f, belt - 1, roofY, cabinRear - 2.5f, cabinRear, 16);
        box(body, "pillar_c_r", W / 2 - 2.0f, W / 2 - 0.8f, belt - 1, roofY, cabinRear - 2.5f, cabinRear, 16);
        // B-pillar (4+ seat vehicles)
        if (type.seatCount >= 4) {
            float bz = cabinFront + (cabinRear - cabinFront) * 0.42f;
            box(body, "pillar_b_l", -W / 2 + 0.8f, -W / 2 + 1.8f, belt - 1, roofY, bz, bz + 1.2f, 16);
            box(body, "pillar_b_r", W / 2 - 1.8f, W / 2 - 0.8f, belt - 1, roofY, bz, bz + 1.2f, 16);
        }
        // Front doors (painted, animated: hinge at the front edge)
        float doorFrontZ = cabinFront + 2.5f;
        float doorRearZ = Math.min(doorFrontZ + 11, cabinRear - 2);
        addDoor(body, "door_left", -W / 2, W / 2, gc, belt - 1, doorFrontZ, doorRearZ, -1);
        addDoor(body, "door_right", -W / 2, W / 2, gc, belt - 1, doorFrontZ, doorRearZ, 1);

        // ================= GLASS (transparent) =================
        // Windshield (slanted via rotated part)
        ModelPartData windshield = glass.addChild("windshield",
                ModelPartBuilder.create().uv(0, 0)
                        .cuboid(-W / 2 + 2, -6.5f, 0, W - 4, 6.5f, 0.8f),
                ModelTransform.of(0, 24 - roofY, cabinFront + 4.6f, -0.42f, 0, 0));
        // Rear glass (slanted opposite)
        glass.addChild("rear_glass",
                ModelPartBuilder.create().uv(0, 0)
                        .cuboid(-W / 2 + 2, -4.5f, -0.8f, W - 4, 4.5f, 0.8f),
                ModelTransform.of(0, 24 - roofY, cabinRear - 3.4f, 0.35f, 0, 0));
        // Side windows (between pillars), below B-pillar area is door window
        float bz = cabinFront + (cabinRear - cabinFront) * 0.42f;
        box(glass, "glass_side_front_l", -W / 2 - 0.2f, -W / 2 + 0.6f, belt + 0.5f, roofY - 1.8f, doorFrontZ, bz - 0.8f, 0);
        box(glass, "glass_side_front_r", W / 2 - 0.6f, W / 2 + 0.2f, belt + 0.5f, roofY - 1.8f, doorFrontZ, bz - 0.8f, 0);
        if (type.seatCount >= 4) {
            box(glass, "glass_side_rear_l", -W / 2 - 0.2f, -W / 2 + 0.6f, belt + 0.5f, roofY - 1.8f, bz + 1.4f, cabinRear - 2.5f, 0);
            box(glass, "glass_side_rear_r", W / 2 - 0.6f, W / 2 + 0.2f, belt + 0.5f, roofY - 1.8f, bz + 1.4f, cabinRear - 2.5f, 0);
        }

        // ================= INTERIOR (visible through the glass) =================
        // Floor + carpet
        box(detail, "floor", -W / 2 + 1, W / 2 - 1, gc + 0.5f, gc + 1.5f, cabinFront + 1, rearZ - 2, UV_CARPET);
        // Dashboard
        box(detail, "dash", -W / 2 + 1, W / 2 - 1, belt - 4.5f, belt - 1, cabinFront + 1.5f, cabinFront + 4.5f, UV_DASH);
        // Instrument binnacle in front of the driver (speedometer block)
        box(detail, "binnacle", -W / 2 + 3, -W / 2 + 11, belt - 4, belt - 3.2f, cabinFront + 4.3f, cabinFront + 6.2f, UV_CONSOLE);
        // Rear-view mirror
        box(detail, "mirror", -1.5f, 1.5f, roofY - 4, roofY - 2.8f, cabinFront + 2.6f, cabinFront + 3.6f, UV_CHROME);
        // Center console + gear stick
        box(detail, "console", -2.5f, 2.5f, belt - 3, belt - 1, cabinFront + 6, cabinFront + 16, UV_CONSOLE);
        box(detail, "gear_stick", -0.5f, 0.5f, belt - 5, belt - 3, cabinFront + 9, cabinFront + 10, UV_CHROME);
        // Pedals
        box(detail, "pedal_gas", -4, -2, gc + 1.5f, gc + 4.5f, cabinFront + 2.8f, cabinFront + 3.6f, UV_CHROME);
        box(detail, "pedal_brake", 2, 4, gc + 1.5f, gc + 4.5f, cabinFront + 2.8f, cabinFront + 3.6f, UV_CHROME);
        // Steering wheel (tilted, animated)
        float driverX = -W / 2 + 6.5f;
        detail.addChild("steering",
                ModelPartBuilder.create().uv(UV_STEERING, 0)
                        .cuboid(-2.75f, -0.5f, -2.75f, 5.5f, 1.0f, 5.5f, false)
                        .cuboid(-0.9f, -1.4f, -0.9f, 1.8f, 1.8f, 1.8f, false),
                ModelTransform.of(driverX, 24 - (belt - 3.5f), cabinFront + 7.0f, -0.95f, 0, 0));
        // Seats: driver + front passenger + rear bench
        float seatBaseY0 = gc + 1.5f, seatBaseY1 = gc + 6.5f;
        float seatTopY1 = belt - 0.5f;
        float frontSeatZ = cabinFront + 7;
        float rearSeatZ = cabinFront + 18;
        addSeat(detail, "seat_driver", driverX - 3.2f, driverX + 3.2f, seatBaseY0, seatBaseY1, seatTopY1, frontSeatZ);
        if (type.seatCount >= 2) {
            float passX = W / 2 - 6.5f;
            addSeat(detail, "seat_passenger", passX - 3.2f, passX + 3.2f, seatBaseY0, seatBaseY1, seatTopY1, frontSeatZ);
        }
        if (type.seatCount >= 4) {
            addSeat(detail, "seat_rear_l", -W / 2 + 3, -2, seatBaseY0, seatBaseY1, seatTopY1 - 2, rearSeatZ);
            addSeat(detail, "seat_rear_r", 2, W / 2 - 3, seatBaseY0, seatBaseY1, seatTopY1 - 2, rearSeatZ);
        }
        // Roof lining
        box(detail, "lining", -W / 2 + 1.5f, W / 2 - 1.5f, roofY - 2.4f, roofY - 1.5f, cabinFront + 1, cabinRear - 1, UV_LINING);
        // Interior door panels
        box(detail, "panel_inner_l", -W / 2 + 1, -W / 2 + 2, belt - 1, belt + 2, doorFrontZ, doorRearZ, UV_DASH);
        box(detail, "panel_inner_r", W / 2 - 2, W / 2 - 1, belt - 1, belt + 2, doorFrontZ, doorRearZ, UV_DASH);
        // Interior light
        box(detail, "interior_light", -1.5f, 1.5f, roofY - 3.2f, roofY - 2.4f, cabinFront + 8, cabinFront + 11, UV_LINING);

        // ================= EXTERIOR DETAILS (unpainted) =================
        // Bumpers
        box(detail, "bumper_f", -W / 2 - 0.4f, W / 2 + 0.4f, gc, gc + 3.5f, frontZ - 0.5f, frontZ + 2, UV_BUMPER);
        box(detail, "bumper_r", -W / 2 - 0.4f, W / 2 + 0.4f, gc, gc + 3.5f, rearZ - 2, rearZ + 0.5f, UV_BUMPER);
        // Headlights
        box(detail, "light_l", -W / 2 + 1.5f, -W / 2 + 7, gc + 5, gc + 8.5f, frontZ + 0.8f, frontZ + 2.2f, UV_HEADLIGHT);
        box(detail, "light_r", W / 2 - 7, W / 2 - 1.5f, gc + 5, gc + 8.5f, frontZ + 0.8f, frontZ + 2.2f, UV_HEADLIGHT);
        // Taillights
        box(detail, "tail_l", -W / 2 + 1.5f, -W / 2 + 7, gc + 5, gc + 8.5f, rearZ - 2.2f, rearZ - 0.8f, UV_TAILLIGHT);
        box(detail, "tail_r", W / 2 - 7, W / 2 - 1.5f, gc + 5, gc + 8.5f, rearZ - 2.2f, rearZ - 0.8f, UV_TAILLIGHT);
        // Grille
        box(detail, "grille", -W / 2 + 7, W / 2 - 7, gc + 5.5f, gc + 8, frontZ + 0.8f, frontZ + 2, UV_GRILLE);
        // Side mirrors
        box(detail, "mirror_l", -W / 2 - 1.8f, -W / 2 + 0.2f, belt + 0.5f, belt + 3, cabinFront + 2, cabinFront + 4.2f, UV_CHROME);
        box(detail, "mirror_r", W / 2 - 0.2f, W / 2 + 1.8f, belt + 0.5f, belt + 3, cabinFront + 2, cabinFront + 4.2f, UV_CHROME);
        // Door handles
        box(detail, "handle_l", -W / 2 - 0.3f, -W / 2 + 0.4f, belt - 2.5f, belt - 1.5f, doorFrontZ + 2, doorFrontZ + 4.5f, UV_CHROME);
        box(detail, "handle_r", W / 2 - 0.4f, W / 2 + 0.3f, belt - 2.5f, belt - 1.5f, doorFrontZ + 2, doorFrontZ + 4.5f, UV_CHROME);
        // License plates
        box(detail, "plate_f", -4, 4, gc + 1, gc + 3.5f, frontZ - 0.6f, frontZ + 0.4f, UV_PLATE);
        box(detail, "plate_r", -4, 4, gc + 1, gc + 3.5f, rearZ - 0.4f, rearZ + 0.6f, UV_PLATE);
        // Exhaust
        box(detail, "exhaust", W / 2 - 5, W / 2 - 3, gc + 0.5f, gc + 1.8f, rearZ - 1.5f, rearZ + 0.8f, UV_CHROME);

        // ================= WHEELS =================
        float wheelX = W / 2 - ww / 2 - 0.5f;
        float wheelFrontZ = frontZ + r + 2.5f;
        float wheelRearZ = rearZ - r - 2.5f;
        addWheel(detail, "wheel_fl", -wheelX, r, wheelFrontZ, r, ww, wheelStyle);
        addWheel(detail, "wheel_fr", wheelX, r, wheelFrontZ, r, ww, wheelStyle);
        addWheel(detail, "wheel_rl", -wheelX, r, wheelRearZ, r, ww, wheelStyle);
        addWheel(detail, "wheel_rr", wheelX, r, wheelRearZ, r, ww, wheelStyle);

        TexturedModelData tmd = TexturedModelData.of(data, 64, 64);
        ModelPart rootPart = tmd.createModel();
        return new VehicleModel(rootPart);
    }

    /** Static box helper: car-space (y up, front = -z) into model space. */
    private static void box(ModelPartData parent, String name,
                            float x0, float x1, float y0, float y1, float z0, float z1, int uv) {
        parent.addChild(name,
                ModelPartBuilder.create().uv(uv, 0)
                        .cuboid(x0, 24 - y1, z0, x1 - x0, y1 - y0, z1 - z0),
                ModelTransform.origin(0, 0, 0));
    }

    private static void addDoor(ModelPartData body, String name,
                                float x0, float x1, float y0, float y1, float z0, float z1, int side) {
        // Hinge at the front edge of the door; panel spans the sill to the beltline
        ModelPartBuilder b = ModelPartBuilder.create().uv(24, 8)
                .cuboid(side < 0 ? x0 + 0.2f : x0, 24 - y1, 0, x1 - x0 - 0.2f, y1 - y0, z1 - z0);
        body.addChild(name, b, ModelTransform.origin(x0 + (side < 0 ? 0.2f : 0), 24 - y1, z0));
    }

    private static void addSeat(ModelPartData detail, String name,
                                float x0, float x1, float y0, float y1, float backTopY, float z) {
        box(detail, name + "_base", x0, x1, y0, y1, z - 3, z + 3, UV_SEAT);
        box(detail, name + "_back", x0, x1, y0, backTopY, z + 3, z + 4.5f, UV_SEAT);
    }

    private static void addWheel(ModelPartData detail, String name, float px, float py, float pz,
                                 float r, float ww, int style) {
        // Tire (rotates with the wheel part around its X axis)
        ModelPartData wheel = detail.addChild(name,
                ModelPartBuilder.create().uv(UV_TIRE, 0)
                        .cuboid(-ww / 2, -r, -r, ww, r * 2, r * 2),
                ModelTransform.origin(px, 24 - py, pz));
        // Rim on the outer face
        float rimDepth = switch (style) { case 3 -> 1.8f; default -> 1.0f; };
        wheel.addChild("rim",
                ModelPartBuilder.create().uv(UV_RIM, 0)
                        .cuboid(ww / 2 - 0.6f, -r + 1.6f, -r + 1.6f, rimDepth, r * 2 - 3.2f, r * 2 - 3.2f),
                ModelTransform.origin(0, 0, 0));
        // Rim style details
        switch (style) {
            case 1 -> { // sport spokes (cross)
                wheel.addChild("spokes", ModelPartBuilder.create().uv(UV_RIM, 0)
                        .cuboid(ww / 2 - 0.55f, -r + 1.6f, -0.7f, 0.4f, r * 2 - 3.2f, 1.4f)
                        .cuboid(ww / 2 - 0.55f, -0.7f, -r + 1.6f, 0.4f, 1.4f, r * 2 - 3.2f),
                        ModelTransform.origin(0, 0, 0));
            }
            case 2 -> { // dish (wider rim face)
                wheel.addChild("dish", ModelPartBuilder.create().uv(UV_RIM, 0)
                        .cuboid(ww / 2 - 0.5f, -r + 1.0f, -r + 1.0f, 0.5f, r * 2 - 2.0f, r * 2 - 2.0f),
                        ModelTransform.origin(0, 0, 0));
            }
            case 3 -> { // chrome hubcap
                wheel.addChild("hubcap", ModelPartBuilder.create().uv(UV_CHROME, 0)
                        .cuboid(ww / 2 - 0.3f, -r + 1.0f, -r + 1.0f, 1.0f, r * 2 - 2.0f, r * 2 - 2.0f),
                        ModelTransform.origin(0, 0, 0));
            }
            default -> { } // standard steel wheel
        }
    }
}
