# IRANIAN CARS 3D — Complete Iranian Vehicle Simulator for Minecraft

**CREATED BY AGHABANAFSHI**

A Fabric mod for **Minecraft Java Edition 1.21.5** that adds a complete Iranian
vehicle simulator: fully modeled 3D exteriors **and interiors**, real transparent
glass, first-person driving with the player's own skin and animated hands on a
real 3D steering wheel, working dashboard and speedometer, manual and automatic
gearboxes, server-authoritative multiplayer seating, vehicle customization, the
**Iranian Car Dealership**, an item-based economy and personal garages.

> Only Iranian-produced or Iranian-assembled vehicles are included. No
> imported-only foreign vehicles.

---

## Requirements

| Component | Version |
|---|---|
| Minecraft | **1.21.5** (Java Edition) |
| Mod loader | **Fabric Loader** ≥ 0.16.0 (tested with 0.20.1) |
| Fabric API | 0.128.2+1.21.5 (bundled recommended version) |
| Java | **21** |
| Build system | Fabric Loom 1.11.8 + Gradle 8.14 |

This mod uses **Fabric exclusively** — no Forge/NeoForge code or configuration.

## Quick start

1. Install the Fabric Loader for Minecraft **1.21.5**.
2. Put **`iranian-cars-3d-1.0.0.jar`** (this project's build output) **and**
   **Fabric API** (`fabric-api-0.128.2+1.21.5.jar`) into your `mods/` folder.
3. Launch the game. On a dedicated server install both jars on the server too.

## Installation — dedicated server

1. Download the Minecraft **1.21.5** server jar + Fabric server launcher
   (`fabric-server-mc.1.21.5-loader.0.20.1-launcher.1.0.0.jar` from FabricMC).
2. Drop `iranian-cars-3d-1.0.0.jar` and Fabric API into the server's `mods/`.
3. Start the server. On first start:
   - the **Iranian Car Dealership** is generated once near world spawn,
   - its location is saved to `<world>/iraniancars/dealership.json`,
   - it is **not** generated again after restarts, reloads or dimension changes.

## Controls (all rebindable in Options → Controls → Iranian Cars 3D)

| Action | Default key |
|---|---|
| Enter / exit vehicle | **Sneak** (uses the game's configured Sneak key — never hardcoded) |
| Accelerate / steer / brake | W / A–D / Space |
| Engine start–stop | G |
| Gear up / down (manual) | Page Up / Page Down |
| Reverse (stationary) | R |
| Neutral | N |
| Park | P |
| Transmission manual/automatic | M |
| Headlights | L |
| Horn | H |
| Turn signals | `[` / `]` |
| Door open/close | K |
| Camera change | C |
| **Customization (hold vehicle item or drive)** | **O** |
| Personal garage | B |

## Commands

| Command | Description | Permission |
|---|---|---|
| `/icars garage` | Open your personal garage | everyone |
| `/icars dealership` | Teleport to the dealership | everyone |
| `/icars info <vehicle>` | Show specs + price | everyone |
| `/icars dealership here\|regenerate\|remove` | Manage the structure | op level 2 |
| `/icars spawn <vehicle>` | Spawn (debug) | op level 2 |
| `/icars remove` | Remove nearest vehicle | op level 2 |
| `/icars reload` | Reload `config/iraniancars.json` | op level 2 |

## Economy (item-based — no real-world money)

Vehicles are bought **with Minecraft items** at the dealership (example
starting prices, editable in `config/iraniancars.json`):

| Vehicle | Price |
|---|---|
| Pride 131 | 8 Iron Ingots + 2 Copper Ingots |
| Peugeot 405 GLX | 12 Iron + 4 Copper |
| Peugeot 206 | 16 Iron + 4 Copper |
| Samand LX | 20 Iron + 6 Copper (+1 Emerald) |
| Dena Plus Turbo / Runna / Tara | 24 Iron + 8 Copper + 2 Emeralds + 4 Gold |

Purchases are fully server-validated: inventory is checked before charging,
payment items are removed atomically, ownership is written to the player's
garage and persisted to disk. Item duplication and fake client purchases are
rejected.

## Vehicle catalog (47 vehicles)

**Iran Khodro:** Peugeot 405 GLX / SLX, Pars, Pars ELX, 206 Type 2 / Type 5,
207i, Samand LX / SE / Soren, Soren Plus, Dena, Dena Plus, Dena Plus Turbo,
Runna, Runna Plus, Tara, Arisan, Arisan 2, Paykan, Paykan Pickup, Paykan Wagon,
Rey.
**Saipa:** Pride 111 / 131 / 132 / 141 / Pickup, Tiba, Tiba 2, Saina, Saina S
Quick, Quick R, Shahin, Atlas, Sahand, Zamyad Z24, Saipa Bardo.
**Other Iranian produced/assembled:** Peugeot RD (pickup), Nissan Junior
(Zamyad), Morattab Patrol, Morattab Land Rover, Saipa Chavan, Saipa 151,
Saipa Vanette, Azarakhsh, M-07 Saba.

Every vehicle has: its own parameterized 3D body (sedan / hatchback / pickup /
SUV / wagon / micro / sport geometry from its real proportions), a fully modeled
interior, individual physics (top speed, acceleration, mass, grip, fuel), a
price, and its own engine-sound family.

## Architecture

```
com.aghabanafshi.iraniancars
├── registry        VehicleType(s), ModEntities, ModItems, ModSounds
├── entity          VehicleEntity: server-authoritative physics, gears,
│                   lights, signals, fuel, 4-seat passenger system, NBT
├── item            VehicleItem (spawns vehicles, data-component based)
├── customization   VehicleData component (paint/tint/wheels/plate/name)
├── network         ModPayloads + NetworkHandlers (C2S/S2C, all validated)
├── dealership      DealershipManager + DealershipStructure (1 per world)
├── economy         EconomyManager (item prices, atomic charging)
├── garage          GarageManager, PlayerGarage, VehicleRecord (JSON persist)
├── command         IcarsCommand (/icars ...)
├── config          ModConfig (prices, HUD, limits; /icars reload)
└── client
    ├── model       VehicleModelFactory: procedural 3D models (body+glass+
    │               interior+wheels+doors), shared tinted/unpainted atlases
    ├── render      VehicleRenderer + VehicleRenderState (translucent glass)
    ├── animation   DriverView (first-person camera), steering state
    ├── gui         DealershipScreen, GarageScreen, CustomizeScreen (3D
    │               preview), HudOverlay, ModKeys
    ├── sound       EngineLoopSound (RPM-pitched, per engine family)
    └── mixin       CameraMixin (driver eye camera), PlayerEntityModelMixin
                    (arms on steering wheel), LivingEntityRendererMixin,
                    PlayerEntityRenderStateMixin
```

### Rendering approach

Each vehicle model is built procedurally from its spec: painted shell (rendered
with the paint color as a vertex tint), unpainted detail layer (bumpers, lights,
tires, rims, dashboard, seats, console, pedals, carpet, roof lining), and a
separate **translucent glass layer** — the interior is genuinely visible through
the windows. Four wheels roll with distance and steer; the steering wheel turns
with the front wheels; doors swing open.

## Tested

- `gradle build` with Java 21 / Loom 1.11.8 — **BUILD SUCCESSFUL**
- Production jar verified: remapped to intermediary, `fabric.mod.json` expanded,
  creator metadata (`AghaBanafshi`) present, 22 sounds, 47 item textures,
  `en_us` + `fa_ir` packed
- **Dedicated Fabric server launched with the mod**: registration, world load
  and the one-per-world dealership generation were exercised; garage and
  dealership JSON persistence files created and reloaded across restarts

### Known limitations (stated honestly)

- Real-time reflections and shadows require shader packs; the mod renders
  correctly without shaders (baked shading in textures instead).
- Door glass is static (only the painted door panel swings).
- Vehicle-vs-vehicle collision is not simulated; block collision is.
- The first-person view renders the real cabin; a dedicated first-person hand
  layer is not drawn (arms animation applies to the third-person player model).
- Prices/limits are configurable, but HUD layout is fixed (configurable on/off).

---

IRANIAN CARS 3D — CREATED BY AGHABANAFSHI
