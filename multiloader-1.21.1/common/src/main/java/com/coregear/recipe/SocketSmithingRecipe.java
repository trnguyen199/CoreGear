package com.coregear.recipe;

import com.coregear.Constants;
import com.coregear.component.CoreGearComponents;
import com.coregear.component.SocketData;
import com.coregear.config.CoreGearConfig;
import com.coregear.item.UpgradeCoreItem;
import com.coregear.registry.ModRecipes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;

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
    public boolean matches(SmithingRecipeInput input, Level level) {
        if (!isTemplateIngredient(input.template()) || !isBaseIngredient(input.base()) || !isAdditionIngredient(input.addition())) {
            return false;
        }
        SocketData data = input.base().getOrDefault(CoreGearComponents.SOCKET_DATA.get(), SocketData.EMPTY);
        if (data.cores().size() >= CoreGearConfig.get().maxSocketsPerItem) {
            return false;
        }
        if (input.addition().getItem() instanceof UpgradeCoreItem core
                && "smelting".equals(core.getCoreId())
                && data.hasCore("smelting")) {
            return false;
        }
        return true;
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input, HolderLookup.Provider registries) {
        ItemStack result = input.base().copyWithCount(1);
        if (!(input.addition().getItem() instanceof UpgradeCoreItem coreItem)) {
            return result;
        }

        SocketData current = result.getOrDefault(CoreGearComponents.SOCKET_DATA.get(), SocketData.EMPTY);
        int slotIndex = current.cores().size();
        String coreId = coreItem.getCoreId();
        result.set(CoreGearComponents.SOCKET_DATA.get(), current.withCore(coreId));

        CoreGearConfig cfg = CoreGearConfig.get();
        ItemAttributeModifiers modifiers = result.getOrDefault(
                DataComponents.ATTRIBUTE_MODIFIERS,
                ItemAttributeModifiers.EMPTY
        );

        switch (coreId) {
            case "speed" -> modifiers = modifiers.withModifierAdded(
                    Attributes.ATTACK_SPEED,
                    new AttributeModifier(
                            Constants.id("socket_" + slotIndex + "_speed"),
                            cfg.speedCoreBonus,
                            AttributeModifier.Operation.ADD_VALUE
                    ),
                    EquipmentSlotGroup.MAINHAND
            );
            case "power" -> modifiers = modifiers.withModifierAdded(
                    Attributes.ATTACK_DAMAGE,
                    new AttributeModifier(
                            Constants.id("socket_" + slotIndex + "_power"),
                            cfg.powerCoreBonus,
                            AttributeModifier.Operation.ADD_VALUE
                    ),
                    EquipmentSlotGroup.MAINHAND
            );
            case "reach" -> {
                modifiers = modifiers.withModifierAdded(
                        Attributes.ENTITY_INTERACTION_RANGE,
                        new AttributeModifier(
                                Constants.id("socket_" + slotIndex + "_entity_reach"),
                                cfg.reachCoreBonus,
                                AttributeModifier.Operation.ADD_VALUE
                        ),
                        EquipmentSlotGroup.MAINHAND
                );
                modifiers = modifiers.withModifierAdded(
                        Attributes.BLOCK_INTERACTION_RANGE,
                        new AttributeModifier(
                                Constants.id("socket_" + slotIndex + "_block_reach"),
                                cfg.reachCoreBonus,
                                AttributeModifier.Operation.ADD_VALUE
                        ),
                        EquipmentSlotGroup.MAINHAND
                );
            }
            default -> {
            }
        }

        result.set(DataComponents.ATTRIBUTE_MODIFIERS, modifiers);
        return result;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return template.test(stack);
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return base.test(stack);
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return addition.test(stack);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.SOCKET_UPGRADE_SERIALIZER.get();
    }

    @Override
    public boolean isIncomplete() {
        return template.isEmpty() || base.isEmpty() || addition.isEmpty();
    }

    public static class Serializer implements RecipeSerializer<SocketSmithingRecipe> {
        private static final MapCodec<SocketSmithingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC.fieldOf("template").forGetter(r -> r.template),
                Ingredient.CODEC.fieldOf("base").forGetter(r -> r.base),
                Ingredient.CODEC.fieldOf("addition").forGetter(r -> r.addition)
        ).apply(instance, SocketSmithingRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, SocketSmithingRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, r -> r.template,
                Ingredient.CONTENTS_STREAM_CODEC, r -> r.base,
                Ingredient.CONTENTS_STREAM_CODEC, r -> r.addition,
                SocketSmithingRecipe::new
        );

        @Override
        public MapCodec<SocketSmithingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SocketSmithingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
