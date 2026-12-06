package com.coregear;

import com.coregear.component.CoreGearComponents;
import com.coregear.config.CoreGearConfig;
import com.coregear.effect.CoreGearEffects;
import com.coregear.platform.Services;
import com.coregear.registry.ModArmorMaterials;
import com.coregear.registry.ModItems;
import com.coregear.registry.ModRecipes;

public final class CoreGearCommon {
    private CoreGearCommon() {
    }

    public static void init() {
        CoreGearConfig.load();
        CoreGearComponents.init();
        ModArmorMaterials.init();
        ModItems.init();
        ModRecipes.init();
        CoreGearEffects.init();
        Constants.LOG.info("CoreGear common initialized on {}", Services.PLATFORM.getPlatformName());
    }
}
