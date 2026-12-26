package com.aghabanafshi.iraniancars.client.model;

import net.minecraft.client.model.ModelPart;

/**
 * A fully assembled vehicle model with references to animated parts.
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 */
public class VehicleModel {
    public final ModelPart root;
    public final ModelPart body;      // paintable shell (tinted with the vehicle color)
    public final ModelPart detail;    // unpainted parts: bumpers, lights, interior
    public final ModelPart glass;     // transparent windows
    public final ModelPart wheelFL, wheelFR, wheelRL, wheelRR;
    public final ModelPart steeringWheel;
    public final ModelPart doorLeft, doorRight;

    public VehicleModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.detail = root.getChild("detail");
        this.glass = root.getChild("glass");
        this.wheelFL = detail.getChild("wheel_fl");
        this.wheelFR = detail.getChild("wheel_fr");
        this.wheelRL = detail.getChild("wheel_rl");
        this.wheelRR = detail.getChild("wheel_rr");
        this.steeringWheel = detail.getChild("steering");
        this.doorLeft = body.getChild("door_left");
        this.doorRight = body.getChild("door_right");
    }
}
