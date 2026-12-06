package com.coregear.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class AutoSmeltLootModifier extends LootModifier {
    public static final Supplier<MapCodec<AutoSmeltLootModifier>> CODEC = () ->
            RecordCodecBuilder.mapCodec(inst -> codecStart(inst).apply(inst, AutoSmeltLootModifier::new));

    public AutoSmeltLootModifier(LootItemCondition[] conditionsIn) {
        super(conditionsIn);
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(LootTable table, ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        ItemStack tool = context.getOptionalParameter(LootContextParams.TOOL);
        if (tool == null || tool.isEmpty()) {
            Entity killer = context.getOptionalParameter(LootContextParams.ATTACKING_ENTITY);
            if (killer instanceof Player player) {
                tool = player.getMainHandItem();
            }
        }
        if (tool == null || !CoreGearEffects.hasAutoSmelt(tool)) {
            return generatedLoot;
        }
        ServerLevel level = context.getLevel();
        ObjectArrayList<ItemStack> updated = new ObjectArrayList<>(generatedLoot.size());
        for (ItemStack drop : generatedLoot) {
            updated.add(CoreGearEffects.trySmelt(level, drop));
        }
        return updated;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}