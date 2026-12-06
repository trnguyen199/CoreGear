package com.coregear.item;

import com.coregear.config.CoreGearConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.ArrayList;
import java.util.List;

public class SmartHammerItem extends DiggerItem {
    private static final ThreadLocal<Boolean> IS_AOE_MINING = ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<Direction> LAST_HIT_FACE = new ThreadLocal<>();

    public SmartHammerItem(ToolMaterial tier, float attackDamage, float attackSpeed, Properties properties) {
        super(tier, BlockTags.MINEABLE_WITH_PICKAXE, attackDamage, attackSpeed, properties);
    }

    public static void onBeforeBlockBreak(Player player) {
        if (IS_AOE_MINING.get()) {
            return;
        }
        if (player.getMainHandItem().getItem() instanceof SmartHammerItem
                && !player.isShiftKeyDown()
                && CoreGearConfig.get().enableSmartHammer3x3) {
            HitResult hit = player.pick(player.blockInteractionRange(), 0.0f, false);
            if (hit instanceof BlockHitResult bhr) {
                LAST_HIT_FACE.set(bhr.getDirection());
            } else {
                LAST_HIT_FACE.set(Direction.UP);
            }
        } else {
            LAST_HIT_FACE.remove();
        }
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        boolean result = super.mineBlock(stack, level, state, pos, miner);
        if (IS_AOE_MINING.get() || level.isClientSide || !(miner instanceof ServerPlayer player)) {
            return result;
        }
        Direction face = LAST_HIT_FACE.get();
        LAST_HIT_FACE.remove();
        if (face == null || player.isShiftKeyDown() || !CoreGearConfig.get().enableSmartHammer3x3) {
            return result;
        }
        float centerHardness = state.getDestroySpeed(level, pos);
        if (centerHardness < 0 || !stack.isCorrectToolForDrops(state)) {
            return result;
        }
        breakSurrounding3x3(level, player, stack, pos, face, centerHardness);
        return result;
    }

    private static void breakSurrounding3x3(Level level, ServerPlayer player, ItemStack stack,
                                            BlockPos centerPos, Direction face, float centerHardness) {
        List<BlockPos> neighbors = get3x3PlanePositions(centerPos, face);
        int brokenCount = 0;
        IS_AOE_MINING.set(true);
        try {
            for (BlockPos targetPos : neighbors) {
                if (stack.isEmpty()) break;
                if (!player.isCreative() && stack.isDamageableItem() && stack.getDamageValue() >= stack.getMaxDamage()) break;

                BlockState targetState = level.getBlockState(targetPos);
                if (targetState.isAir() || !targetState.getFluidState().isEmpty()) continue;

                float targetHardness = targetState.getDestroySpeed(level, targetPos);
                if (targetHardness < 0) continue;
                if (!stack.isCorrectToolForDrops(targetState)) continue;
                if (targetHardness > Math.max(2.5f, centerHardness * 2.5f)) continue;

                if (player.gameMode.destroyBlock(targetPos)) {
                    brokenCount++;
                    if (level instanceof ServerLevel sw) {
                        sw.sendParticles(ParticleTypes.CRIT,
                                targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5,
                                3, 0.25, 0.25, 0.25, 0.02);
                    }
                }
            }
        } finally {
            IS_AOE_MINING.set(false);
        }
        if (brokenCount > 0 && level instanceof ServerLevel sw) {
            float pitch = 0.8f + sw.random.nextFloat() * 0.3f;
            level.playSound(null, centerPos, SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.25f, pitch);
        }
    }

    private static List<BlockPos> get3x3PlanePositions(BlockPos center, Direction face) {
        List<BlockPos> positions = new ArrayList<>(8);
        Direction.Axis axis = face.getAxis();
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                if (a == 0 && b == 0) continue;
                BlockPos pos = switch (axis) {
                    case Y -> center.offset(a, 0, b);
                    case X -> center.offset(0, a, b);
                    case Z -> center.offset(a, b, 0);
                };
                positions.add(pos);
            }
        }
        return positions;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.coregear.smart_hammer.1").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.coregear.smart_hammer.2").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.coregear.smart_hammer.3").withStyle(ChatFormatting.DARK_GRAY));
    }
}
