package com.coregear.recipe;

import com.coregear.config.CoreGearConfig;
import com.coregear.item.UpgradeCoreItem;
import com.coregear.nbt.CoreGearNbt;
import com.coregear.platform.Services;
import com.coregear.registry.ModRecipes;
import com.google.common.collect.Multimap;
import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.level.Level;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SocketSmithingRecipe implements SmithingRecipe {
    private final ResourceLocation id;
    private final Ingredient template;
    private final Ingredient base;
    private final Ingredient addition;

    public SocketSmithingRecipe(ResourceLocation id, Ingredient template, Ingredient base, Ingredient addition) {
        this.id = id;
        this.template = template;
        this.base = base;
        this.addition = addition;
    }

    @Override
    public boolean matches(Container container, Level level) {
        ItemStack templateStack = container.getItem(0);
        ItemStack baseStack = container.getItem(1);
        ItemStack additionStack = container.getItem(2);
        if (!isTemplateIngredient(templateStack) || !isBaseIngredient(baseStack) || !isAdditionIngredient(additionStack)) {
            return false;
        }
        List<String> cores = CoreGearNbt.getSockets(baseStack);
        if (cores.size() >= CoreGearConfig.get().maxSocketsPerItem) {
            return false;
        }
        if (additionStack.getItem() instanceof UpgradeCoreItem core
                && "smelting".equals(core.getCoreId())
                && CoreGearNbt.hasSocket(baseStack, "smelting")) {
            return false;
        }
        return true;
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        ItemStack result = container.getItem(1).copyWithCount(1);
        ItemStack additionStack = container.getItem(2);
        if (!(additionStack.getItem() instanceof UpgradeCoreItem coreItem)) {
            return result;
        }
        int slotIndex = CoreGearNbt.getSockets(result).size();
        String coreId = coreItem.getCoreId();
        CoreGearNbt.addSocket(result, coreId);

        CoreGearConfig cfg = CoreGearConfig.get();
        if ("speed".equals(coreId)) {
            ensureBaseModifiersInNbt(result);
            UUID uuid = UUID.nameUUIDFromBytes(("coregear:socket_" + slotIndex + "_speed").getBytes(StandardCharsets.UTF_8));
            result.addAttributeModifier(Attributes.ATTACK_SPEED,
                    new AttributeModifier(uuid, "CoreGear Speed Socket", cfg.speedCoreBonus, AttributeModifier.Operation.ADDITION),
                    EquipmentSlot.MAINHAND);
        } else if ("power".equals(coreId)) {
            ensureBaseModifiersInNbt(result);
            UUID uuid = UUID.nameUUIDFromBytes(("coregear:socket_" + slotIndex + "_power").getBytes(StandardCharsets.UTF_8));
            result.addAttributeModifier(Attributes.ATTACK_DAMAGE,
                    new AttributeModifier(uuid, "CoreGear Power Socket", cfg.powerCoreBonus, AttributeModifier.Operation.ADDITION),
                    EquipmentSlot.MAINHAND);
        } else if ("reach".equals(coreId)) {
            ensureBaseModifiersInNbt(result);
            Services.PLATFORM.applyReachSocketModifier(result, slotIndex, cfg.reachCoreBonus);
        }
        return result;
    }

    public static void ensureBaseModifiersInNbt(ItemStack stack) {
        CompoundTag nbt = stack.getOrCreateTag();
        if (nbt.contains("AttributeModifiers", Tag.TAG_LIST)) {
            return;
        }
        Multimap<Attribute, AttributeModifier> baseMods = stack.getAttributeModifiers(EquipmentSlot.MAINHAND);
        for (Map.Entry<Attribute, AttributeModifier> entry : baseMods.entries()) {
            stack.addAttributeModifier(entry.getKey(), entry.getValue(), EquipmentSlot.MAINHAND);
        }
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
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
    public ResourceLocation getId() {
        return id;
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
        @Override
        public SocketSmithingRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            Ingredient template = Ingredient.fromJson(json.get("template"));
            Ingredient base = Ingredient.fromJson(json.get("base"));
            Ingredient addition = Ingredient.fromJson(json.get("addition"));
            return new SocketSmithingRecipe(recipeId, template, base, addition);
        }

        @Override
        public SocketSmithingRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
            Ingredient template = Ingredient.fromNetwork(buffer);
            Ingredient base = Ingredient.fromNetwork(buffer);
            Ingredient addition = Ingredient.fromNetwork(buffer);
            return new SocketSmithingRecipe(recipeId, template, base, addition);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, SocketSmithingRecipe recipe) {
            recipe.template.toNetwork(buffer);
            recipe.base.toNetwork(buffer);
            recipe.addition.toNetwork(buffer);
        }
    }
}
