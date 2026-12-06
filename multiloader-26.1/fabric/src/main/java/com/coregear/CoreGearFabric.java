package com.coregear;

import com.coregear.effect.CoreGearEffects;
import com.coregear.item.SmartHammerItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public class CoreGearFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        CoreGearCommon.init();

        ServerTickEvents.END_LEVEL_TICK.register(CoreGearEffects::onWorldTick);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> CoreGearEffects.onAllowDamage(entity, source));
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) ->
                CoreGearEffects.onAfterDamage(entity, source, taken));
        ServerLivingEntityEvents.AFTER_DEATH.register(CoreGearEffects::onAfterDeath);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                CoreGearEffects.clearFlameLight(handler.player.getUUID()));
        ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((player, origin, destination) ->
                CoreGearEffects.clearFlameLight(player.getUUID()));
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> CoreGearEffects.clearAllFlameLights());

        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> {
            SmartHammerItem.onBeforeBlockBreak(player);
            return true;
        });
    }
}

