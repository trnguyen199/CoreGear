package com.coregear.item;

import net.minecraft.block.BlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.IItemTier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolItem;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.common.ToolType;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class PaxelItem extends ToolItem {
    public PaxelItem(IItemTier tier, float attackDamage, float attackSpeed, Properties properties) {
        super(attackDamage, attackSpeed, tier, Collections.emptySet(),
                properties.addToolType(ToolType.PICKAXE, tier.getLevel())
                        .addToolType(ToolType.AXE, tier.getLevel())
                        .addToolType(ToolType.SHOVEL, tier.getLevel()));
    }

    @Override
    public boolean isCorrectToolForDrops(BlockState state) {
        ToolType harvest = state.getHarvestTool();
        if (harvest == ToolType.PICKAXE || harvest == ToolType.AXE || harvest == ToolType.SHOVEL || harvest == null) {
            return state.getHarvestLevel() <= getTier().getLevel();
        }
        return super.isCorrectToolForDrops(state);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        ToolType harvest = state.getHarvestTool();
        if (harvest == ToolType.PICKAXE || harvest == ToolType.AXE || harvest == ToolType.SHOVEL) {
            return this.speed;
        }
        return super.getDestroySpeed(stack, state);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        super.appendHoverText(stack, world, tooltip, flag);
        tooltip.add(new TranslationTextComponent("tooltip.coregear.paxel.1").withStyle(TextFormatting.YELLOW));
        tooltip.add(new TranslationTextComponent("tooltip.coregear.paxel.2").withStyle(TextFormatting.GRAY));
    }
}
