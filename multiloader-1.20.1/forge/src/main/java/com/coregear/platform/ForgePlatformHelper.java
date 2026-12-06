package com.coregear.platform;

import com.coregear.Constants;
import com.coregear.effect.AutoSmeltLootModifier;
import com.coregear.platform.services.IPlatformHelper;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ForgePlatformHelper implements IPlatformHelper {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Constants.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Constants.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, Constants.MOD_ID);
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Constants.MOD_ID);

    private static final List<VanillaTabEntry> VANILLA_TAB_ENTRIES = new ArrayList<>();
    private static Consumer<ServerPlayer> toggleMagnetHandler;

    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            Constants.id("main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    static {
        LOOT_MODIFIERS.register("auto_smelt", AutoSmeltLootModifier.CODEC);
    }

    public static void registerAll(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        TABS.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
        LOOT_MODIFIERS.register(modEventBus);
        modEventBus.addListener(ForgePlatformHelper::onBuildCreativeTab);
        CHANNEL.registerMessage(0, ToggleMagnetPacket.class,
                ToggleMagnetPacket::encode,
                ToggleMagnetPacket::decode,
                ToggleMagnetPacket::handle);
    }

    private static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        for (VanillaTabEntry entry : VANILLA_TAB_ENTRIES) {
            if (event.getTabKey().equals(entry.tab())) {
                for (Supplier<? extends Item> item : entry.items().get()) {
                    event.accept(item.get());
                }
            }
        }
    }

    @Override
    public String getPlatformName() {
        return "Forge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLEnvironment.production;
    }

    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public <T extends Item> Supplier<T> registerItem(String name, Supplier<T> factory) {
        return ITEMS.register(name, factory);
    }

    @Override
    public Supplier<CreativeModeTab> registerCreativeTab(String name, Supplier<ItemStack> icon, Supplier<List<Supplier<? extends Item>>> items) {
        return TABS.register(name, () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup." + Constants.MOD_ID + "." + name))
                .icon(icon)
                .displayItems((params, output) -> {
                    for (Supplier<? extends Item> s : items.get()) {
                        output.accept(s.get());
                    }
                })
                .build());
    }

    @Override
    public void addItemsToVanillaTab(ResourceKey<CreativeModeTab> tab, Supplier<List<Supplier<? extends Item>>> items) {
        VANILLA_TAB_ENTRIES.add(new VanillaTabEntry(tab, items));
    }

    @Override
    public Supplier<RecipeSerializer<?>> registerRecipeSerializer(String name, Supplier<RecipeSerializer<?>> factory) {
        return RECIPE_SERIALIZERS.register(name, factory);
    }

    @Override
    public void registerToggleMagnetServerHandler(Consumer<ServerPlayer> handler) {
        toggleMagnetHandler = handler;
    }

    @Override
    public void sendToggleMagnetToServer() {
        CHANNEL.sendToServer(new ToggleMagnetPacket());
    }

    @Override
    public void applyReachSocketModifier(ItemStack stack, int slotIndex, double bonus) {
        UUID blockUuid = UUID.nameUUIDFromBytes(("coregear:socket_" + slotIndex + "_block_reach").getBytes(StandardCharsets.UTF_8));
        UUID entityUuid = UUID.nameUUIDFromBytes(("coregear:socket_" + slotIndex + "_entity_reach").getBytes(StandardCharsets.UTF_8));
        stack.addAttributeModifier(ForgeMod.BLOCK_REACH.get(),
                new AttributeModifier(blockUuid, "CoreGear Block Reach Socket", bonus, AttributeModifier.Operation.ADDITION),
                EquipmentSlot.MAINHAND);
        stack.addAttributeModifier(ForgeMod.ENTITY_REACH.get(),
                new AttributeModifier(entityUuid, "CoreGear Entity Reach Socket", bonus, AttributeModifier.Operation.ADDITION),
                EquipmentSlot.MAINHAND);
    }

    private record VanillaTabEntry(ResourceKey<CreativeModeTab> tab, Supplier<List<Supplier<? extends Item>>> items) {
    }

    public static class ToggleMagnetPacket {
        public static void encode(ToggleMagnetPacket msg, FriendlyByteBuf buf) {
        }

        public static ToggleMagnetPacket decode(FriendlyByteBuf buf) {
            return new ToggleMagnetPacket();
        }

        public static void handle(ToggleMagnetPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player != null && toggleMagnetHandler != null) {
                    toggleMagnetHandler.accept(player);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }
}
