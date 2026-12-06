package com.coregear;

import com.coregear.config.CoreGearConfig;
import com.coregear.effect.CoreGearEffects;
import com.coregear.network.ModNetworking;
import com.coregear.registry.ModItems;
import com.coregear.registry.ModLootModifiers;
import com.coregear.registry.ModRecipes;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.api.distmarker.Dist;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(CoreGearMod.MOD_ID)
public class CoreGearMod {
    public static final String MOD_ID = "coregear";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public CoreGearMod() {
        CoreGearConfig.load();
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(modBus);
        ModRecipes.SERIALIZERS.register(modBus);
        ModLootModifiers.SERIALIZERS.register(modBus);
        modBus.addListener(this::onCommonSetup);

        MinecraftForge.EVENT_BUS.register(CoreGearEffects.class);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            modBus.addListener(CoreGearClient::onClientSetup);
            MinecraftForge.EVENT_BUS.register(CoreGearClient.class);
        }
    }

    private void onCommonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetworking::init);
        LOGGER.info("CoreGear (Forge 1.16.5) initialized!");
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
