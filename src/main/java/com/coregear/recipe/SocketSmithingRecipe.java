package com.coregear.recipe;

import com.coregear.CoreGearMod;
import com.coregear.component.CoreGearComponents;
import com.coregear.component.SocketData;
import com.coregear.config.CoreGearConfig;
import com.coregear.item.UpgradeCoreItem;
import com.coregear.registry.ModRecipes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SmithingRecipe;
import net.minecraft.recipe.input.SmithingRecipeInput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.World;

/**
 * Custom Smithing Table recipe that sockets Upgrade Cores into any eligible weapon or tool
 * using Minecraft 1.21.1 Data Components without creating duplicate items.
 */
public class SocketSmithingRecipe implements SmithingRecipe {
    private final Ingredient template;
    private final Ingredient base;
    private final Ingredient addition;

    public SocketSmithingRecipe(Ingredient template, Ingredient base, Ingredient addition) {
        this.template = template;
        this.base = base;
        this.addition = addition;
    }

    @Override
    public boolean matches(SmithingRecipeInput input, World world) {
        if (!testTemplate(input.template()) || !testBase(input.base()) || !testAddition(input.addition())) {
            return false;
        }
        SocketData data = input.base().getOrDefault(CoreGearComponents.SOCKET_DATA, SocketData.EMPTY);
        if (data.cores().size() >= CoreGearConfig.get().maxSocketsPerItem) {
            return false;
        }
        // Auto-smelt core doesn't stack beyond 1 since smelting is binary
        if (input.addition().getItem() instanceof UpgradeCoreItem core
                && "smelting".equals(core.getCoreId())
                && data.hasCore("smelting")) {
            return false;
        }
        return true;
    }

    @Override
    public ItemStack craft(SmithingRecipeInput input, RegistryWrapper.WrapperLookup lookup) {
        ItemStack result = input.base().copyWithCount(1);
        if (!(input.addition().getItem() instanceof UpgradeCoreItem coreItem)) {
            return result;
        }

        SocketData current = result.getOrDefault(CoreGearComponents.SOCKET_DATA, SocketData.EMPTY);
        int slotIndex = current.cores().size();
        String coreId = coreItem.getCoreId();
        result.set(CoreGearComponents.SOCKET_DATA, current.withCore(coreId));

        CoreGearConfig cfg = CoreGearConfig.get();
        AttributeModifiersComponent modifiers = result.getOrDefault(
                DataComponentTypes.ATTRIBUTE_MODIFIERS,
                AttributeModifiersComponent.DEFAULT
        );

        switch (coreId) {
            case "speed" -> modifiers = modifiers.with(
                    EntityAttributes.GENERIC_ATTACK_SPEED,
                    new EntityAttributeModifier(
                            CoreGearMod.id("socket_" + slotIndex + "_speed"),
                            cfg.speedCoreBonus,
                            EntityAttributeModifier.Operation.ADD_VALUE
                    ),
                    AttributeModifierSlot.MAINHAND
            );
            case "power" -> modifiers = modifiers.with(
                    EntityAttributes.GENERIC_ATTACK_DAMAGE,
                    new EntityAttributeModifier(
                            CoreGearMod.id("socket_" + slotIndex + "_power"),
                            cfg.powerCoreBonus,
                            EntityAttributeModifier.Operation.ADD_VALUE
                    ),
                    AttributeModifierSlot.MAINHAND
            );
            case "reach" -> {
                modifiers = modifiers.with(
                        EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE,
                        new EntityAttributeModifier(
                                CoreGearMod.id("socket_" + slotIndex + "_entity_reach"),
                                cfg.reachCoreBonus,
                                EntityAttributeModifier.Operation.ADD_VALUE
                        ),
                        AttributeModifierSlot.MAINHAND
                );
                modifiers = modifiers.with(
                        EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE,
                        new EntityAttributeModifier(
                                CoreGearMod.id("socket_" + slotIndex + "_block_reach"),
                                cfg.reachCoreBonus,
                                EntityAttributeModifier.Operation.ADD_VALUE
                        ),
                        AttributeModifierSlot.MAINHAND
                );
            }
            default -> {
                // vampiric and smelting are handled dynamically in CoreGearEffects
            }
        }

        result.set(DataComponentTypes.ATTRIBUTE_MODIFIERS, modifiers);
        return result;
    }

    @Override
    public ItemStack getResult(RegistryWrapper.WrapperLookup registriesLookup) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean testTemplate(ItemStack stack) {
        return template.test(stack);
    }

    @Override
    public boolean testBase(ItemStack stack) {
        return base.test(stack);
    }

    @Override
    public boolean testAddition(ItemStack stack) {
        return addition.test(stack);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.SOCKET_UPGRADE_SERIALIZER;
    }

    @Override
    public boolean isEmpty() {
        return template.isEmpty() || base.isEmpty() || addition.isEmpty();
    }

    public static class Serializer implements RecipeSerializer<SocketSmithingRecipe> {
        private static final MapCodec<SocketSmithingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.ALLOW_EMPTY_CODEC.fieldOf("template").forGetter(r -> r.template),
                Ingredient.ALLOW_EMPTY_CODEC.fieldOf("base").forGetter(r -> r.base),
                Ingredient.ALLOW_EMPTY_CODEC.fieldOf("addition").forGetter(r -> r.addition)
        ).apply(instance, SocketSmithingRecipe::new));

        private static final PacketCodec<RegistryByteBuf, SocketSmithingRecipe> PACKET_CODEC = PacketCodec.tuple(
                Ingredient.PACKET_CODEC, r -> r.template,
                Ingredient.PACKET_CODEC, r -> r.base,
                Ingredient.PACKET_CODEC, r -> r.addition,
                SocketSmithingRecipe::new
        );

        @Override
        public MapCodec<SocketSmithingRecipe> codec() {
            return CODEC;
        }

        @Override
        public PacketCodec<RegistryByteBuf, SocketSmithingRecipe> packetCodec() {
            return PACKET_CODEC;
        }
    }
}
