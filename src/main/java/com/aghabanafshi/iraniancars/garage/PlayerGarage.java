package com.aghabanafshi.iraniancars.garage;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Per-player garage: owned vehicles + currently spawned entity ids. */
public class PlayerGarage {
    public List<VehicleRecord> vehicles = new ArrayList<>();
    public transient Set<UUID> spawnedEntities = new HashSet<>();
    public transient long lastSpawnTick = 0;
}
