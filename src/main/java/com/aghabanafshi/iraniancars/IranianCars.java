package com.aghabanafshi.iraniancars;

import com.aghabanafshi.iraniancars.command.IcarsCommand;
import com.aghabanafshi.iraniancars.config.ModConfig;
import com.aghabanafshi.iraniancars.customization.VehicleData;
import com.aghabanafshi.iraniancars.dealership.DealershipManager;
import com.aghabanafshi.iraniancars.garage.GarageManager;
import com.aghabanafshi.iraniancars.network.ModPayloads;
import com.aghabanafshi.iraniancars.registry.ModEntities;
import com.aghabanafshi.iraniancars.registry.ModItems;
import com.aghabanafshi.iraniancars.registry.ModSounds;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * IRANIAN CARS 3D - CREATED BY AGHABANAFSHI
 * Main mod initializer (common + server side).
 */
public class IranianCars implements ModInitializer {
    public static final String MOD_ID = "iraniancars";
    public static final String CREATOR = "AghaBanafshi";
    public static final Logger LOGGER = LoggerFactory.getLogger("IranianCars3D");

    @Override
    public void onInitialize() {
        LOGGER.info("IRANIAN CARS 3D - CREATED BY AGHABANAFSHI - initializing...");

        ModConfig.load();
        VehicleData.init();
        ModEntities.init();
        ModItems.init();
        ModSounds.init();
        ModPayloads.registerCommon();
        ModPayloads.registerServerHandlers();
        IcarsCommand.register();

        // The one Iranian Car Dealership per world
        ServerLifecycleEvents.SERVER_STARTED.register(DealershipManager::ensureDealership);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> GarageManager.onServerStopping());

        LOGGER.info("IRANIAN CARS 3D (AghaBanafshi): " + com.aghabanafshi.iraniancars.registry.VehicleTypes.size() + " Iranian vehicles ready");
    }
}
