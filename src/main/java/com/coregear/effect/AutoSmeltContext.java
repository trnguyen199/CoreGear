package com.coregear.effect;

import net.minecraft.server.world.ServerWorld;

/**
 * Thread-local flag indicating an active auto-smelt loot generation pass.
 */
public final class AutoSmeltContext {
    public static final ThreadLocal<ServerWorld> ACTIVE_WORLD = new ThreadLocal<>();

    private AutoSmeltContext() {
    }
}
