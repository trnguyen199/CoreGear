package com.coregear.platform;

import com.coregear.Constants;
import com.coregear.effect.AutoSmeltLootModifier;
import com.coregear.platform.services.IPlatformHelper;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class ForgePlatformHelper implements IPlatformHelper {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, Constants.MOD_ID);
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, Constants.MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Constants.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Constants.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, Constants.MOD_ID);
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Constants.MOD_ID);

    private static final List<VanillaTabEntry> VANILLA_TAB_ENTRIES = new ArrayList<>();
    private static Consumer<ServerPlayer> toggleMagnetHandler;

    public static final SimpleChannel CHANNEL = ChannelBuilder.named(Constants.id("main"))
            .networkProtocolVersion(1)
            .simpleChannel();

    static {
        LOOT_MODIFIERS.register("auto_smelt", AutoSmeltLootModifier.CODEC);
    }

    public static void registerAll(IEventBus modEventBus) {
        DATA_COMPONENTS.register(modEventBus);
        ARMOR_MATERIALS.register(modEventBus);
        ITEMS.register(modEventBus);
        TABS.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
        LOOT_MODIFIERS.register(modEventBus);
        modEventBus.addListener(ForgePlatformHelper::onBuildCreativeTab);
        CHANNEL.messageBuilder(ToggleMagnetPacket.class, 0)
                .encoder(ToggleMagnetPacket::encode)
                .decoder(ToggleMagnetPacket::decode)
                .consumerMainThread(ToggleMagnetPacket::handle)
                .add();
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
    public <T> Supplier<DataComponentType<T>> registerDataComponent(String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        return DATA_COMPONENTS.register(name, () -> builder.apply(DataComponentType.builder()).build());
    }

    @Override
    public Supplier<Holder<ArmorMaterial>> registerArmorMaterial(String name, Supplier<ArmorMaterial> factory) {
        RegistryObject<ArmorMaterial> reg = ARMOR_MATERIALS.register(name, factory);
        return () -> reg.getHolder().orElseThrow();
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
        CHANNEL.send(new ToggleMagnetPacket(), PacketDistributor.SERVER.noArg());
    }

    private record VanillaTabEntry(ResourceKey<CreativeModeTab> tab, Supplier<List<Supplier<? extends Item>>> items) {
    }

    public static class ToggleMagnetPacket {
        public static void encode(ToggleMagnetPacket msg, FriendlyByteBuf buf) {
        }

        public static ToggleMagnetPacket decode(FriendlyByteBuf buf) {
            return new ToggleMagnetPacket();
        }

        public static void handle(ToggleMagnetPacket msg, CustomPayloadEvent.Context ctx) {
            ServerPlayer player = ctx.getSender();
            if (player != null && toggleMagnetHandler != null) {
                toggleMagnetHandler.accept(player);
            }
            ctx.setPacketHandled(true);
        }
    }
}
