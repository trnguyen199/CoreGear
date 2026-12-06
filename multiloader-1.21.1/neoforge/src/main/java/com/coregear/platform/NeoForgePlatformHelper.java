package com.coregear.platform;

import com.coregear.Constants;
import com.coregear.network.ToggleMagnetPayload;
import com.coregear.platform.services.IPlatformHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class NeoForgePlatformHelper implements IPlatformHelper {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, Constants.MOD_ID);
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, Constants.MOD_ID);
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(Constants.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Constants.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, Constants.MOD_ID);

    private static final List<VanillaTabEntry> VANILLA_TAB_ENTRIES = new ArrayList<>();
    private static Consumer<ServerPlayer> toggleMagnetHandler;

    public static void registerAll(IEventBus modEventBus) {
        DATA_COMPONENTS.register(modEventBus);
        ARMOR_MATERIALS.register(modEventBus);
        ITEMS.register(modEventBus);
        TABS.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
        modEventBus.addListener(NeoForgePlatformHelper::onBuildCreativeTab);
        modEventBus.addListener(NeoForgePlatformHelper::onRegisterPayloads);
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

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(
                ToggleMagnetPayload.TYPE,
                ToggleMagnetPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer sp && toggleMagnetHandler != null) {
                        toggleMagnetHandler.accept(sp);
                    }
                })
        );
    }

    @Override
    public String getPlatformName() {
        return "NeoForge";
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
    public <T> Supplier<DataComponentType<T>> registerDataComponent(String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        return DATA_COMPONENTS.register(name, () -> builder.apply(DataComponentType.builder()).build());
    }

    @Override
    public Supplier<Holder<ArmorMaterial>> registerArmorMaterial(String name, Supplier<ArmorMaterial> factory) {
        DeferredHolder<ArmorMaterial, ArmorMaterial> holder = ARMOR_MATERIALS.register(name, factory);
        return () -> holder;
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
        PacketDistributor.sendToServer(new ToggleMagnetPayload());
    }

    private record VanillaTabEntry(ResourceKey<CreativeModeTab> tab, Supplier<List<Supplier<? extends Item>>> items) {
    }
}
