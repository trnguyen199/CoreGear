package com.coregear;

import com.coregear.component.CoreGearComponents;
import com.coregear.config.CoreGearConfig;
import com.coregear.effect.CoreGearEffects;
import com.coregear.item.SmartHammerItem;
import com.coregear.loot.CoreGearLootTables;
import com.coregear.network.ModNetworking;
import com.coregear.registry.ModArmorMaterials;
import com.coregear.registry.ModItems;
import com.coregear.registry.ModRecipes;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main entrypoint for CoreGear (Fabric 1.21.1).
 */
public class CoreGearMod implements ModInitializer {
    public static final String MOD_ID = "coregear";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        CoreGearConfig.load();
        CoreGearComponents.init();
        ModArmorMaterials.init();
        ModItems.init();
        ModRecipes.init();
        ModNetworking.init();
        SmartHammerItem.registerEvents();
        CoreGearEffects.init();
        CoreGearLootTables.init();
        LOGGER.info("CoreGear initialized successfully!");
    }
}
