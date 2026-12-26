package com.aghabanafshi.iraniancars.garage;

import net.minecraft.util.Identifier;

/** One owned vehicle in a player's personal garage. */
public class VehicleRecord {
    public String path;       // vehicle type path, e.g. "pride_131"
    public int paint;
    public int tint;
    public int wheelStyle;
    public String plate;
    public String name;

    public VehicleRecord() {}

    public VehicleRecord(String path, int paint, int tint, int wheelStyle, String plate, String name) {
        this.path = path; this.paint = paint; this.tint = tint; this.wheelStyle = wheelStyle;
        this.plate = plate == null ? "" : plate; this.name = name == null ? "" : name;
    }

    public Identifier typeId() { return Identifier.of("iraniancars", path); }
}
