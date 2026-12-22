package com.coregear.registry;

import com.coregear.CoreGearMod;
import com.coregear.recipe.CoreExtractionRecipe;
import com.coregear.recipe.SocketSmithingRecipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialRecipeSerializer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/**
 * Registers custom RecipeSerializers for CoreGear.
 */
public final class ModRecipes {
    public static final RecipeSerializer<SocketSmithingRecipe> SOCKET_UPGRADE_SERIALIZER = Registry.register(
            Registries.RECIPE_SERIALIZER,
            CoreGearMod.id("socket_upgrade"),
            new SocketSmithingRecipe.Serializer()
    );

    public static final RecipeSerializer<CoreExtractionRecipe> CORE_EXTRACTION_SERIALIZER = Registry.register(
            Registries.RECIPE_SERIALIZER,
            CoreGearMod.id("core_extraction"),
            new SpecialRecipeSerializer<>(CoreExtractionRecipe::new)
    );

    private ModRecipes() {
    }

    public static void init() {
        // Class-load triggers static registration
    }
}
