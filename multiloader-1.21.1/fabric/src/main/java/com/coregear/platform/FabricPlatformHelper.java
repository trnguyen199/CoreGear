package com.coregear.platform;

import com.coregear.Constants;
import com.coregear.network.ToggleMagnetPayload;
import com.coregear.platform.services.IPlatformHelper;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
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

public class FabricPlatformHelper implements IPlatformHelper {
    private static Runnable clientSendToggleMagnet;

    public static void setClientToggleMagnetSender(Runnable sender) {
        clientSendToggleMagnet = sender;
    }

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public Path getConfigDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public <T> Supplier<DataComponentType<T>> registerDataComponent(String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        DataComponentType<T> type = Registry.register(
                BuiltInRegistries.DATA_COMPONENT_TYPE,
                Constants.id(name),
                builder.apply(DataComponentType.builder()).build()
        );
        return () -> type;
    }

    @Override
    public Supplier<Holder<ArmorMaterial>> registerArmorMaterial(String name, Supplier<ArmorMaterial> factory) {
        Holder<ArmorMaterial> holder = Registry.registerForHolder(BuiltInRegistries.ARMOR_MATERIAL, Constants.id(name), factory.get());
        return () -> holder;
    }

    @Override
    public <T extends Item> Supplier<T> registerItem(String name, Supplier<T> factory) {
        T item = Registry.register(BuiltInRegistries.ITEM, Constants.id(name), factory.get());
        return () -> item;
    }

    @Override
    public Supplier<CreativeModeTab> registerCreativeTab(String name, Supplier<ItemStack> icon, Supplier<List<Supplier<? extends Item>>> items) {
        CreativeModeTab tab = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Constants.id(name),
                FabricItemGroup.builder()
                        .title(Component.translatable("itemGroup." + Constants.MOD_ID + "." + name))
                        .icon(icon)
                        .displayItems((params, output) -> {
                            for (Supplier<? extends Item> s : items.get()) {
                                output.accept(s.get());
                            }
                        })
                        .build());
        return () -> tab;
    }

    @Override
    public void addItemsToVanillaTab(ResourceKey<CreativeModeTab> tab, Supplier<List<Supplier<? extends Item>>> items) {
        ItemGroupEvents.modifyEntriesEvent(tab).register(entries -> {
            for (Supplier<? extends Item> s : items.get()) {
                entries.accept(s.get());
            }
        });
    }

    @Override
    public Supplier<RecipeSerializer<?>> registerRecipeSerializer(String name, Supplier<RecipeSerializer<?>> factory) {
        RecipeSerializer<?> serializer = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Constants.id(name), factory.get());
        return () -> serializer;
    }

    @Override
    public void registerToggleMagnetServerHandler(Consumer<ServerPlayer> handler) {
        PayloadTypeRegistry.playC2S().register(ToggleMagnetPayload.TYPE, ToggleMagnetPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ToggleMagnetPayload.TYPE, (payload, context) ->
                context.server().execute(() -> handler.accept(context.player())));
    }

    @Override
    public void sendToggleMagnetToServer() {
        if (clientSendToggleMagnet != null) {
            clientSendToggleMagnet.run();
        }
    }
}
