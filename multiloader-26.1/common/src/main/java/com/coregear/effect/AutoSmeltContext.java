package com.coregear.effect;

import net.minecraft.server.level.ServerLevel;

public final class AutoSmeltContext {
    public static final ThreadLocal<ServerLevel> ACTIVE_LEVEL = new ThreadLocal<>();

    private AutoSmeltContext() {
    }
}

