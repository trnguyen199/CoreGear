package com.coregear.item;

import com.coregear.config.CoreGearConfig;
import net.minecraft.block.BlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.IItemTier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.ToolType;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class SmartHammerItem extends PickaxeItem {
    private static final ThreadLocal<Boolean> IS_AOE_MINING = ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<Direction> LAST_HIT_FACE = new ThreadLocal<>();

    public SmartHammerItem(IItemTier tier, float attackDamage, float attackSpeed, Properties properties) {
        super(tier, (int) attackDamage, attackSpeed, properties.addToolType(ToolType.PICKAXE, tier.getLevel()));
    }

    public static void onBeforeBlockBreak(PlayerEntity player) {
        if (IS_AOE_MINING.get()) {
            return;
        }
        if (player.getMainHandItem().getItem() instanceof SmartHammerItem
                && !player.isShiftKeyDown()
                && CoreGearConfig.get().enableSmartHammer3x3) {
            double reach = player.getAttributeValue(ForgeMod.REACH_DISTANCE.get());
            RayTraceResult hit = player.pick(reach, 0.0f, false);
            if (hit instanceof BlockRayTraceResult) {
                LAST_HIT_FACE.set(((BlockRayTraceResult) hit).getDirection());
            } else {
                LAST_HIT_FACE.set(Direction.UP);
            }
        } else {
            LAST_HIT_FACE.remove();
        }
    }

    @Override
    public boolean mineBlock(ItemStack stack, World world, BlockState state, BlockPos pos, LivingEntity miner) {
        boolean result = super.mineBlock(stack, world, state, pos, miner);
        if (IS_AOE_MINING.get() || world.isClientSide || !(miner instanceof ServerPlayerEntity)) {
            return result;
        }
        Direction face = LAST_HIT_FACE.get();
        LAST_HIT_FACE.remove();
        ServerPlayerEntity player = (ServerPlayerEntity) miner;
        if (face == null || player.isShiftKeyDown() || !CoreGearConfig.get().enableSmartHammer3x3) {
            return result;
        }
        float centerHardness = state.getDestroySpeed(world, pos);
        if (centerHardness < 0 || !stack.isCorrectToolForDrops(state)) {
            return result;
        }
        breakSurrounding3x3(world, player, stack, pos, face, centerHardness);
        return result;
    }

    private static void breakSurrounding3x3(World world, ServerPlayerEntity player, ItemStack stack,
                                            BlockPos centerPos, Direction face, float centerHardness) {
        List<BlockPos> neighbors = get3x3PlanePositions(centerPos, face);
        int brokenCount = 0;
        IS_AOE_MINING.set(true);
        try {
            for (BlockPos targetPos : neighbors) {
                if (stack.isEmpty()) break;
                if (!player.isCreative() && stack.isDamageableItem() && stack.getDamageValue() >= stack.getMaxDamage()) break;

                BlockState targetState = world.getBlockState(targetPos);
                if (targetState.isAir(world, targetPos) || !targetState.getFluidState().isEmpty()) continue;

                float targetHardness = targetState.getDestroySpeed(world, targetPos);
                if (targetHardness < 0) continue;
                if (!stack.isCorrectToolForDrops(targetState)) continue;
                if (targetHardness > Math.max(2.5f, centerHardness * 2.5f)) continue;

                if (player.gameMode.destroyBlock(targetPos)) {
                    brokenCount++;
                    if (world instanceof ServerWorld) {
                        ((ServerWorld) world).sendParticles(ParticleTypes.CRIT,
                                targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5,
                                3, 0.25, 0.25, 0.25, 0.02);
                    }
                }
            }
        } finally {
            IS_AOE_MINING.set(false);
        }
        if (brokenCount > 0 && world instanceof ServerWorld) {
            float pitch = 0.8f + ((ServerWorld) world).random.nextFloat() * 0.3f;
            world.playSound(null, centerPos, SoundEvents.ANVIL_PLACE, SoundCategory.PLAYERS, 0.25f, pitch);
        }
    }

    private static List<BlockPos> get3x3PlanePositions(BlockPos center, Direction face) {
        List<BlockPos> positions = new ArrayList<>(8);
        Direction.Axis axis = face.getAxis();
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                if (a == 0 && b == 0) continue;
                if (axis == Direction.Axis.Y) {
                    positions.add(center.offset(a, 0, b));
                } else if (axis == Direction.Axis.X) {
                    positions.add(center.offset(0, a, b));
                } else {
                    positions.add(center.offset(a, b, 0));
                }
            }
        }
        return positions;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        super.appendHoverText(stack, world, tooltip, flag);
        tooltip.add(new TranslationTextComponent("tooltip.coregear.smart_hammer.1").withStyle(TextFormatting.AQUA));
        tooltip.add(new TranslationTextComponent("tooltip.coregear.smart_hammer.2").withStyle(TextFormatting.GRAY));
        tooltip.add(new TranslationTextComponent("tooltip.coregear.smart_hammer.3").withStyle(TextFormatting.DARK_GRAY));
    }
}
