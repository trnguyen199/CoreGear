package com.coregear;

import com.coregear.effect.CoreGearEffects;
import com.coregear.item.SmartHammerItem;
import com.coregear.platform.ForgePlatformHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(Constants.MOD_ID)
public class CoreGearForge {
    public CoreGearForge() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        CoreGearCommon.init();
        ForgePlatformHelper.registerAll(modEventBus);
        MinecraftForge.EVENT_BUS.register(ForgeGameEvents.class);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener(CoreGearForgeClient::onRegisterKeys);
            MinecraftForge.EVENT_BUS.register(CoreGearForgeClient.class);
        }
    }

    public static final class ForgeGameEvents {
        @SubscribeEvent
        public static void onLevelTick(TickEvent.LevelTickEvent event) {
            if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel sw) {
                CoreGearEffects.onWorldTick(sw);
            }
        }

        @SubscribeEvent
        public static void onLivingAttack(LivingAttackEvent event) {
            if (!CoreGearEffects.onAllowDamage(event.getEntity(), event.getSource())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onLivingHurt(LivingHurtEvent event) {
            CoreGearEffects.onAfterDamage(event.getEntity(), event.getSource(), event.getAmount());
        }

        @SubscribeEvent
        public static void onLivingDeath(LivingDeathEvent event) {
            CoreGearEffects.onAfterDeath(event.getEntity(), event.getSource());
        }

        @SubscribeEvent
        public static void onBlockBreak(BlockEvent.BreakEvent event) {
            if (!event.getLevel().isClientSide() && event.getPlayer() != null) {
                SmartHammerItem.onBeforeBlockBreak(event.getPlayer());
            }
        }

        @SubscribeEvent
        public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
            CoreGearEffects.clearFlameLight(event.getEntity().getUUID());
        }

        @SubscribeEvent
        public static void onPlayerDimChange(PlayerEvent.PlayerChangedDimensionEvent event) {
            CoreGearEffects.clearFlameLight(event.getEntity().getUUID());
        }

        @SubscribeEvent
        public static void onServerStopping(ServerStoppingEvent event) {
            CoreGearEffects.clearAllFlameLights();
        }
    }
}
