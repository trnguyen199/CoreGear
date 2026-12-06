package com.coregear.platform;

import com.coregear.Constants;
import com.coregear.platform.services.IPlatformHelper;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class FabricPlatformHelper implements IPlatformHelper {
    public static final ResourceLocation TOGGLE_MAGNET_ID = Constants.id("toggle_magnet");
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
    public <T extends Item> Supplier<T> registerItem(String name, Supplier<T> factory) {
        T item = Registry.register(BuiltInRegistries.ITEM, Constants.id(name), factory.get());
        return () -> item;
    }

    @Override
    public Supplier<CreativeModeTab> registerCreativeTab(String name, Supplier<ItemStack> icon, Supplier<List<Supplier<? extends Item>>> items) {
        CreativeModeTab tab = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Constants.id(name),
                FabricItemGroup.builder()
                        .title(net.minecraft.network.chat.Component.translatable("itemGroup." + Constants.MOD_ID + "." + name))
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
        ServerPlayNetworking.registerGlobalReceiver(TOGGLE_MAGNET_ID, (server, player, listener, buf, responseSender) ->
                server.execute(() -> handler.accept(player)));
    }

    @Override
    public void sendToggleMagnetToServer() {
        if (clientSendToggleMagnet != null) {
            clientSendToggleMagnet.run();
        }
    }

    @Override
    public void applyReachSocketModifier(ItemStack stack, int slotIndex, double bonus) {
        // Handled dynamically on Fabric 1.20.1 via client reach mixins and CoreGearEffects.getReachBonus
    }
}
