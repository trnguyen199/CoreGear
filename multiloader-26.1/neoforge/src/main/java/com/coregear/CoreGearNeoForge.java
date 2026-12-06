package com.coregear;

import com.coregear.effect.CoreGearEffects;
import com.coregear.item.SmartHammerItem;
import com.coregear.platform.NeoForgePlatformHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@Mod(Constants.MOD_ID)
public class CoreGearNeoForge {
    public CoreGearNeoForge(IEventBus modEventBus) {
        CoreGearCommon.init();
        NeoForgePlatformHelper.registerAll(modEventBus);
        NeoForge.EVENT_BUS.register(NeoForgeGameEvents.class);

        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            modEventBus.addListener(CoreGearNeoForgeClient::onRegisterKeys);
            NeoForge.EVENT_BUS.register(CoreGearNeoForgeClient.class);
        }
    }

    public static final class NeoForgeGameEvents {
        @SubscribeEvent
        public static void onLevelTick(LevelTickEvent.Post event) {
            if (event.getLevel() instanceof ServerLevel sw) {
                CoreGearEffects.onWorldTick(sw);
            }
        }

        @SubscribeEvent
        public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
            if (!CoreGearEffects.onAllowDamage(event.getEntity(), event.getSource())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onLivingDamagePost(LivingDamageEvent.Post event) {
            CoreGearEffects.onAfterDamage(event.getEntity(), event.getSource(), event.getNewDamage());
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
        public static void onBlockDrops(BlockDropsEvent event) {
            ServerLevel sw = event.getLevel();
            if (!CoreGearEffects.hasAutoSmelt(event.getTool())) {
                return;
            }
            boolean smeltedAny = false;
            for (ItemEntity itemEntity : event.getDrops()) {
                ItemStack orig = itemEntity.getItem();
                ItemStack smelted = CoreGearEffects.trySmelt(sw, orig);
                if (!ItemStack.isSameItemSameComponents(orig, smelted)) {
                    itemEntity.setItem(smelted);
                    smeltedAny = true;
                }
            }
            if (smeltedAny) {
                var pos = event.getPos();
                sw.sendParticles(ParticleTypes.FLAME,
                        pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        6, 0.25, 0.25, 0.25, 0.02);
            }
        }

        @SubscribeEvent
        public static void onLivingDrops(LivingDropsEvent event) {
            if (!(event.getEntity().level() instanceof ServerLevel sw)) return;
            if (!(event.getSource().getEntity() instanceof Player player)) return;
            if (!CoreGearEffects.hasAutoSmelt(player.getMainHandItem())) return;
            for (ItemEntity itemEntity : event.getDrops()) {
                itemEntity.setItem(CoreGearEffects.trySmelt(sw, itemEntity.getItem()));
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

