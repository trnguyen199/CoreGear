package com.coregear.registry;

import com.coregear.platform.Services;
import com.coregear.recipe.SocketSmithingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.function.Supplier;

public final class ModRecipes {
    public static Supplier<RecipeSerializer<?>> SOCKET_UPGRADE_SERIALIZER;

    private ModRecipes() {
    }

    public static void init() {
        SOCKET_UPGRADE_SERIALIZER = Services.PLATFORM.registerRecipeSerializer(
                "socket_upgrade",
                () -> SocketSmithingRecipe.SERIALIZER
        );
    }
}

