package com.coregear.platform.services;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public interface IPlatformHelper {
    String getPlatformName();

    boolean isModLoaded(String modId);

    boolean isDevelopmentEnvironment();

    Path getConfigDir();

    <T> Supplier<DataComponentType<T>> registerDataComponent(String name, UnaryOperator<DataComponentType.Builder<T>> builder);

    Supplier<Holder<ArmorMaterial>> registerArmorMaterial(String name, Supplier<ArmorMaterial> factory);

    <T extends Item> Supplier<T> registerItem(String name, Supplier<T> factory);

    Supplier<CreativeModeTab> registerCreativeTab(String name, Supplier<ItemStack> icon, Supplier<List<Supplier<? extends Item>>> items);

    void addItemsToVanillaTab(ResourceKey<CreativeModeTab> tab, Supplier<List<Supplier<? extends Item>>> items);

    Supplier<RecipeSerializer<?>> registerRecipeSerializer(String name, Supplier<RecipeSerializer<?>> factory);

    void registerToggleMagnetServerHandler(Consumer<ServerPlayer> handler);

    void sendToggleMagnetToServer();
}
