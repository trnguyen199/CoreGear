package com.coregear.registry;

import com.coregear.CoreGearMod;
import com.coregear.recipe.SocketSmithingRecipe;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModRecipes {
    public static final DeferredRegister<IRecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, CoreGearMod.MOD_ID);

    public static final RegistryObject<IRecipeSerializer<?>> SOCKET_UPGRADE_SERIALIZER =
            SERIALIZERS.register("socket_upgrade", SocketSmithingRecipe.Serializer::new);

    private ModRecipes() {
    }
}
