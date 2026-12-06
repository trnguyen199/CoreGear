package com.coregear.item;

import com.coregear.config.CoreGearConfig;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MiningToolItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * Smart 3x3 Hammer:
 * - Standing: breaks a 3x3 plane perpendicular to the mined block face.
 * - Sneaking (Shift): temporarily mines 1x1 to avoid breaking walls while building.
 * - Checks isCorrectForDrops / isSuitableFor and syncs durability for each block actually broken.
 */
public class SmartHammerItem extends MiningToolItem {
    private static final ThreadLocal<Boolean> IS_AOE_MINING = ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<Direction> LAST_HIT_FACE = new ThreadLocal<>();

    public SmartHammerItem(ToolMaterial material, Settings settings) {
        super(material, BlockTags.PICKAXE_MINEABLE, settings);
    }

    public static void registerEvents() {
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            if (IS_AOE_MINING.get()) {
                return true;
            }
            if (player.getMainHandStack().getItem() instanceof SmartHammerItem
                    && !player.isSneaking()
                    && CoreGearConfig.get().enableSmartHammer3x3) {
                HitResult hit = player.raycast(player.getBlockInteractionRange(), 0.0f, false);
                if (hit instanceof BlockHitResult bhr) {
                    LAST_HIT_FACE.set(bhr.getSide());
                } else {
                    LAST_HIT_FACE.set(Direction.UP);
                }
            } else {
                LAST_HIT_FACE.remove();
            }
            return true;
        });

        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (IS_AOE_MINING.get()) {
                return;
            }
            Direction face = LAST_HIT_FACE.get();
            LAST_HIT_FACE.remove();

            if (face == null
                    || !(player instanceof ServerPlayerEntity serverPlayer)
                    || player.isSneaking()
                    || !CoreGearConfig.get().enableSmartHammer3x3) {
                return;
            }

            ItemStack stack = player.getMainHandStack();
            if (!(stack.getItem() instanceof SmartHammerItem)) {
                return;
            }

            float centerHardness = state.getHardness(world, pos);
            if (centerHardness < 0 || !stack.isSuitableFor(state)) {
                return;
            }

            breakSurrounding3x3(world, serverPlayer, stack, pos, face, centerHardness);
        });
    }

    private static void breakSurrounding3x3(
            World world,
            ServerPlayerEntity player,
            ItemStack stack,
            BlockPos centerPos,
            Direction face,
            float centerHardness) {
        List<BlockPos> neighbors = get3x3PlanePositions(centerPos, face);
        int brokenCount = 0;

        IS_AOE_MINING.set(true);
        try {
            for (BlockPos targetPos : neighbors) {
                if (stack.isEmpty()) {
                    break;
                }
                if (!player.isCreative() && stack.isDamageable() && stack.getDamage() >= stack.getMaxDamage()) {
                    break;
                }

                BlockState targetState = world.getBlockState(targetPos);
                if (targetState.isAir() || !targetState.getFluidState().isEmpty()) {
                    continue;
                }

                float targetHardness = targetState.getHardness(world, targetPos);
                if (targetHardness < 0) {
                    continue;
                }

                // Respect mining tier (isCorrectForDrops) so lower-tier hammers cannot break Obsidian
                if (!stack.isSuitableFor(targetState)) {
                    continue;
                }
                if (targetHardness > Math.max(2.5f, centerHardness * 2.5f)) {
                    continue;
                }

                if (player.interactionManager.tryBreakBlock(targetPos)) {
                    brokenCount++;
                    if (world instanceof ServerWorld serverWorld) {
                        serverWorld.spawnParticles(
                                ParticleTypes.CRIT,
                                targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5,
                                3, 0.25, 0.25, 0.25, 0.02
                        );
                    }
                }
            }
        } finally {
            IS_AOE_MINING.set(false);
        }

        if (brokenCount > 0 && world instanceof ServerWorld serverWorld) {
            float pitch = 0.8f + serverWorld.random.nextFloat() * 0.3f;
            serverWorld.playSound(
                    null, centerPos,
                    SoundEvents.BLOCK_ANVIL_PLACE, SoundCategory.PLAYERS,
                    0.25f, pitch
            );
        }
    }

    private static List<BlockPos> get3x3PlanePositions(BlockPos center, Direction face) {
        List<BlockPos> positions = new ArrayList<>(8);
        Direction.Axis axis = face.getAxis();
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                if (a == 0 && b == 0) {
                    continue;
                }
                BlockPos pos = switch (axis) {
                    case Y -> center.add(a, 0, b);
                    case X -> center.add(0, a, b);
                    case Z -> center.add(a, b, 0);
                };
                positions.add(pos);
            }
        }
        return positions;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        tooltip.add(Text.translatable("tooltip.coregear.smart_hammer.1").formatted(Formatting.AQUA));
        tooltip.add(Text.translatable("tooltip.coregear.smart_hammer.2").formatted(Formatting.GRAY));
        tooltip.add(Text.translatable("tooltip.coregear.smart_hammer.3").formatted(Formatting.DARK_GRAY));
    }
}
