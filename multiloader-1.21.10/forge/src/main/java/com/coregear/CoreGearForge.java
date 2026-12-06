package com.coregear;

import com.coregear.effect.CoreGearEffects;
import com.coregear.item.SmartHammerItem;
import com.coregear.platform.ForgePlatformHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Constants.MOD_ID)
public class CoreGearForge {
    public CoreGearForge(FMLJavaModLoadingContext context) {
        BusGroup modBusGroup = context.getModBusGroup();
        CoreGearCommon.init();
        ForgePlatformHelper.registerAll(modBusGroup);
    }

    @Mod.EventBusSubscriber(modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class ForgeGameEvents {
        @SubscribeEvent
        public static void onLevelTick(TickEvent.LevelTickEvent.Post event) {
            if (event.level() instanceof ServerLevel sw) {
                CoreGearEffects.onWorldTick(sw);
            }
        }

        @SubscribeEvent
        public static boolean onLivingAttack(LivingAttackEvent event) {
            return !CoreGearEffects.onAllowDamage(event.getEntity(), event.getSource());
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