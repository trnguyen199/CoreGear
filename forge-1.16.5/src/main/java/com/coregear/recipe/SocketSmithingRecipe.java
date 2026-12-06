package com.coregear.recipe;

import com.coregear.config.CoreGearConfig;
import com.coregear.item.UpgradeCoreItem;
import com.coregear.nbt.CoreGearNbt;
import com.coregear.registry.ModRecipes;
import com.google.common.collect.Multimap;
import com.google.gson.JsonObject;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.SmithingRecipe;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.JSONUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.registries.ForgeRegistryEntry;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SocketSmithingRecipe extends SmithingRecipe {
    private final Ingredient base;
    private final Ingredient addition;

    public SocketSmithingRecipe(ResourceLocation id, Ingredient base, Ingredient addition) {
        super(id, base, addition, ItemStack.EMPTY);
        this.base = base;
        this.addition = addition;
    }

    @Override
    public boolean matches(IInventory inv, World world) {
        ItemStack baseStack = inv.getItem(0);
        ItemStack additionStack = inv.getItem(1);
        if (!this.base.test(baseStack) || !this.addition.test(additionStack)) {
            return false;
        }
        List<String> cores = CoreGearNbt.getSockets(baseStack);
        if (cores.size() >= CoreGearConfig.get().maxSocketsPerItem) {
            return false;
        }
        if (additionStack.getItem() instanceof UpgradeCoreItem) {
            UpgradeCoreItem core = (UpgradeCoreItem) additionStack.getItem();
            if ("smelting".equals(core.getCoreId()) && CoreGearNbt.hasSocket(baseStack, "smelting")) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack assemble(IInventory inv) {
        ItemStack result = inv.getItem(0).copy();
        result.setCount(1);
        ItemStack additionStack = inv.getItem(1);
        if (!(additionStack.getItem() instanceof UpgradeCoreItem)) {
            return result;
        }
        UpgradeCoreItem coreItem = (UpgradeCoreItem) additionStack.getItem();
        int slotIndex = CoreGearNbt.getSockets(result).size();
        String coreId = coreItem.getCoreId();
        CoreGearNbt.addSocket(result, coreId);

        CoreGearConfig cfg = CoreGearConfig.get();
        if ("speed".equals(coreId)) {
            ensureBaseModifiersInNbt(result);
            UUID uuid = UUID.nameUUIDFromBytes(("coregear:socket_" + slotIndex + "_speed").getBytes(StandardCharsets.UTF_8));
            result.addAttributeModifier(Attributes.ATTACK_SPEED,
                    new AttributeModifier(uuid, "CoreGear Speed Socket", cfg.speedCoreBonus, AttributeModifier.Operation.ADDITION),
                    EquipmentSlotType.MAINHAND);
        } else if ("power".equals(coreId)) {
            ensureBaseModifiersInNbt(result);
            UUID uuid = UUID.nameUUIDFromBytes(("coregear:socket_" + slotIndex + "_power").getBytes(StandardCharsets.UTF_8));
            result.addAttributeModifier(Attributes.ATTACK_DAMAGE,
                    new AttributeModifier(uuid, "CoreGear Power Socket", cfg.powerCoreBonus, AttributeModifier.Operation.ADDITION),
                    EquipmentSlotType.MAINHAND);
        } else if ("reach".equals(coreId)) {
            ensureBaseModifiersInNbt(result);
            UUID uuid = UUID.nameUUIDFromBytes(("coregear:socket_" + slotIndex + "_reach").getBytes(StandardCharsets.UTF_8));
            result.addAttributeModifier(ForgeMod.REACH_DISTANCE.get(),
                    new AttributeModifier(uuid, "CoreGear Reach Socket", cfg.reachCoreBonus, AttributeModifier.Operation.ADDITION),
                    EquipmentSlotType.MAINHAND);
        }
        return result;
    }

    private static void ensureBaseModifiersInNbt(ItemStack stack) {
        CompoundNBT nbt = stack.getOrCreateTag();
        if (nbt.contains("AttributeModifiers", Constants.NBT.TAG_LIST)) {
            return;
        }
        Multimap<Attribute, AttributeModifier> baseMods = stack.getItem().getAttributeModifiers(EquipmentSlotType.MAINHAND, stack);
        for (Map.Entry<Attribute, AttributeModifier> entry : baseMods.entries()) {
            stack.addAttributeModifier(entry.getKey(), entry.getValue(), EquipmentSlotType.MAINHAND);
        }
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public IRecipeSerializer<?> getSerializer() {
        return ModRecipes.SOCKET_UPGRADE_SERIALIZER.get();
    }

    public static class Serializer extends ForgeRegistryEntry<IRecipeSerializer<?>> implements IRecipeSerializer<SocketSmithingRecipe> {
        @Override
        public SocketSmithingRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            Ingredient base = Ingredient.fromJson(JSONUtils.getAsJsonObject(json, "base"));
            Ingredient addition = Ingredient.fromJson(JSONUtils.getAsJsonObject(json, "addition"));
            return new SocketSmithingRecipe(recipeId, base, addition);
        }

        @Override
        public SocketSmithingRecipe fromNetwork(ResourceLocation recipeId, PacketBuffer buffer) {
            Ingredient base = Ingredient.fromNetwork(buffer);
            Ingredient addition = Ingredient.fromNetwork(buffer);
            return new SocketSmithingRecipe(recipeId, base, addition);
        }

        @Override
        public void toNetwork(PacketBuffer buffer, SocketSmithingRecipe recipe) {
            recipe.base.toNetwork(buffer);
            recipe.addition.toNetwork(buffer);
        }
    }
}
