package com.coregear.effect;

import com.google.gson.JsonObject;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootContext;
import net.minecraft.loot.LootParameters;
import net.minecraft.loot.conditions.ILootCondition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.loot.GlobalLootModifierSerializer;
import net.minecraftforge.common.loot.LootModifier;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

public class AutoSmeltLootModifier extends LootModifier {
    public AutoSmeltLootModifier(ILootCondition[] conditionsIn) {
        super(conditionsIn);
    }

    @Nonnull
    @Override
    protected List<ItemStack> doApply(List<ItemStack> generatedLoot, LootContext context) {
        ItemStack tool = context.getParamOrNull(LootParameters.TOOL);
        if (tool == null || tool.isEmpty()) {
            Entity killer = context.getParamOrNull(LootParameters.KILLER_ENTITY);
            if (killer instanceof PlayerEntity) {
                tool = ((PlayerEntity) killer).getMainHandItem();
            }
        }
        if (tool == null || !CoreGearEffects.hasAutoSmelt(tool)) {
            return generatedLoot;
        }
        ServerWorld world = context.getLevel();
        List<ItemStack> result = new ArrayList<>(generatedLoot.size());
        for (ItemStack drop : generatedLoot) {
            result.add(CoreGearEffects.trySmelt(world, drop));
        }
        return result;
    }

    public static class Serializer extends GlobalLootModifierSerializer<AutoSmeltLootModifier> {
        @Override
        public AutoSmeltLootModifier read(ResourceLocation location, JsonObject object, ILootCondition[] ailootcondition) {
            return new AutoSmeltLootModifier(ailootcondition);
        }

        @Override
        public JsonObject write(AutoSmeltLootModifier instance) {
            return makeConditions(instance.conditions);
        }
    }
}
