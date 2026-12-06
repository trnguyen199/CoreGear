package com.coregear.effect;

import com.coregear.component.CoreGearComponents;
import com.coregear.component.MagnetData;
import com.coregear.component.SocketData;
import com.coregear.config.CoreGearConfig;
import com.coregear.item.FilteredMagnetItem;
import com.coregear.item.FlameSwordItem;
import com.coregear.platform.Services;
import com.coregear.registry.ModItems;
import com.coregear.registry.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class CoreGearEffects {
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final Map<UUID, BlockPos> FLAME_LIGHT_POS = new HashMap<>();
    private static final Map<UUID, ServerLevel> FLAME_LIGHT_LEVEL = new HashMap<>();

    private CoreGearEffects() {
    }

    public static void init() {
        Services.PLATFORM.registerToggleMagnetServerHandler(CoreGearEffects::handleToggleMagnet);
    }

    public static void handleToggleMagnet(ServerPlayer player) {
        if (player == null) return;
        if (player.getMainHandItem().getItem() instanceof FilteredMagnetItem) {
            FilteredMagnetItem.toggleActiveWithFeedback(player, player.getMainHandItem());
            player.getInventory().setChanged();
            player.containerMenu.broadcastChanges();
            return;
        }
        if (player.getOffhandItem().getItem() instanceof FilteredMagnetItem) {
            FilteredMagnetItem.toggleActiveWithFeedback(player, player.getOffhandItem());
            player.getInventory().setChanged();
            player.containerMenu.broadcastChanges();
            return;
        }
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.getItem() instanceof FilteredMagnetItem) {
                FilteredMagnetItem.toggleActiveWithFeedback(player, stack);
                inv.setChanged();
                player.containerMenu.broadcastChanges();
                return;
            }
        }
        player.displayClientMessage(Component.translatable("message.coregear.magnet.missing").withStyle(ChatFormatting.YELLOW), true);
    }

    public static void onWorldTick(ServerLevel level) {
        CoreGearConfig cfg = CoreGearConfig.get();
        long time = level.getGameTime();
        for (ServerPlayer player : level.players()) {
            if (!player.isAlive() || player.isSpectator()) {
                clearFlameLight(player.getUUID());
                continue;
            }
            if (cfg.enableCopperArmorBonus && hasFullCopperArmor(player)) {
                tickCopperArmor(level, player, cfg, time);
            }
            if (cfg.enableEmeraldArmorBonus && hasFullEmeraldArmor(player)) {
                tickEmeraldArmor(player, cfg, time);
            }
            if (cfg.enableAmethystArmorBonus && hasFullAmethystArmor(player)) {
                tickAmethystArmor(level, player, cfg, time);
            }
            if (cfg.enableMagnet) {
                tickFilteredMagnet(level, player, cfg, time);
            }
            tickFlameSwordLight(level, player, cfg, time);
        }
    }

    public static void clearAllFlameLights() {
        for (UUID id : List.copyOf(FLAME_LIGHT_POS.keySet())) {
            clearFlameLight(id);
        }
    }

    public static void clearFlameLight(UUID playerUuid) {
        BlockPos prevPos = FLAME_LIGHT_POS.remove(playerUuid);
        ServerLevel prevLevel = FLAME_LIGHT_LEVEL.remove(playerUuid);
        if (prevPos != null && prevLevel != null && prevLevel.getBlockState(prevPos).is(Blocks.LIGHT)) {
            prevLevel.setBlock(prevPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
    }

    private static void tickFlameSwordLight(ServerLevel level, ServerPlayer player, CoreGearConfig cfg, long time) {
        boolean holding = cfg.enableFlameSwordDynamicLight && (
                player.getMainHandItem().getItem() instanceof FlameSwordItem
                        || player.getOffhandItem().getItem() instanceof FlameSwordItem
        );
        if (!holding) {
            clearFlameLight(player.getUUID());
            return;
        }
        if (time % 10 == 0) {
            level.sendParticles(ParticleTypes.SMALL_FLAME,
                    player.getX(), player.getY(0.55), player.getZ(),
                    1, 0.35, 0.25, 0.35, 0.01);
        }
        BlockPos candidate = player.blockPosition().above();
        if (!level.getBlockState(candidate).isAir() && !level.getBlockState(candidate).is(Blocks.LIGHT)) {
            candidate = player.blockPosition();
        }
        UUID uuid = player.getUUID();
        BlockPos prevPos = FLAME_LIGHT_POS.get(uuid);
        ServerLevel prevLevel = FLAME_LIGHT_LEVEL.get(uuid);
        if (prevPos != null && prevLevel != null && (prevLevel != level || !prevPos.equals(candidate))) {
            if (prevLevel.getBlockState(prevPos).is(Blocks.LIGHT)) {
                prevLevel.setBlock(prevPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
            FLAME_LIGHT_POS.remove(uuid);
            FLAME_LIGHT_LEVEL.remove(uuid);
        }
        BlockState currentState = level.getBlockState(candidate);
        if (currentState.isAir()) {
            level.setBlock(candidate, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 13), Block.UPDATE_ALL);
            FLAME_LIGHT_POS.put(uuid, candidate.immutable());
            FLAME_LIGHT_LEVEL.put(uuid, level);
        } else if (currentState.is(Blocks.LIGHT)) {
            FLAME_LIGHT_POS.put(uuid, candidate.immutable());
            FLAME_LIGHT_LEVEL.put(uuid, level);
        }
    }

    private static void tickCopperArmor(ServerLevel level, ServerPlayer player, CoreGearConfig cfg, long time) {
        if (time % 10 != 0) return;
        boolean energized = level.isRaining() || isNearLightningRod(level, player.blockPosition(), cfg.copperLightningRodRadius);
        if (energized) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 45, cfg.copperSpeedAmplifier, true, false, true));
            if (time % 40 == 0) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        player.getX(), player.getY(0.5), player.getZ(),
                        4, 0.35, 0.5, 0.35, 0.02);
            }
        }
    }

    private static void tickEmeraldArmor(ServerPlayer player, CoreGearConfig cfg, long time) {
        if (time % 20 != 0) return;
        player.addEffect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, 60, cfg.emeraldHeroAmplifier, true, false, true));
    }

    private static void tickAmethystArmor(ServerLevel level, ServerPlayer player, CoreGearConfig cfg, long time) {
        if (cfg.amethystPickupRadius > 0.5) {
            AABB pickupBox = player.getBoundingBox().inflate(cfg.amethystPickupRadius);
            List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, pickupBox,
                    item -> item.isAlive() && !item.hasPickUpDelay());
            Vec3 target = player.position().add(0.0, 0.75, 0.0);
            for (ItemEntity item : items) {
                Vec3 delta = target.subtract(item.position());
                if (delta.length() > 0.1) {
                    Vec3 pull = delta.normalize().scale(0.22);
                    item.push(pull.x, pull.y, pull.z);
                    item.hurtMarked = true;
                }
            }
        }

        int interval = Math.max(20, cfg.amethystScanIntervalTicks);
        if (time % interval != 0) return;

        int r = cfg.amethystScanRadius;
        boolean foundHostile = !level.getEntitiesOfClass(Monster.class,
                player.getBoundingBox().inflate(r), Entity::isAlive).isEmpty();
        BlockPos rareOrePos = findNearestRareOre(level, player.blockPosition(), Math.min(r, 8));

        if (foundHostile || rareOrePos != null) {
            float pitch = 0.9f + level.random.nextFloat() * 0.35f;
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.75f, pitch);
            level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getEyeY(), player.getZ(),
                    5, 0.5, 0.3, 0.5, 0.01);
            if (rareOrePos != null) {
                player.displayClientMessage(Component.translatable("message.coregear.amethyst_ore_sense")
                        .withStyle(ChatFormatting.LIGHT_PURPLE), true);
            } else {
                player.displayClientMessage(Component.translatable("message.coregear.amethyst_mob_sense")
                        .withStyle(ChatFormatting.DARK_PURPLE), true);
            }
        }
    }

    private static void tickFilteredMagnet(ServerLevel level, ServerPlayer player, CoreGearConfig cfg, long time) {
        ItemStack activeMagnet = findActiveMagnet(player);
        if (activeMagnet.isEmpty()) return;

        MagnetData data = FilteredMagnetItem.getData(activeMagnet);
        AABB box = player.getBoundingBox().inflate(cfg.magnetRadius);
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, box,
                item -> item.isAlive() && !item.hasPickUpDelay());
        if (items.isEmpty()) return;

        Vec3 target = player.position().add(0.0, 0.65, 0.0);
        for (ItemEntity item : items) {
            if (data.filterEnabled() && isFilteredTrash(item.getItem(), cfg)) continue;
            Vec3 delta = target.subtract(item.position());
            double dist = delta.length();
            if (dist < 1.25) {
                item.setPos(player.getX(), player.getY() + 0.25, player.getZ());
                item.playerTouch(player);
            } else {
                Vec3 pull = delta.normalize().scale(cfg.magnetPullSpeed);
                double vy = (item.getY() < target.y - 0.25 || item.horizontalCollision)
                        ? Math.max(pull.y + 0.10, 0.18)
                        : pull.y + 0.04;
                item.setDeltaMovement(pull.x, vy, pull.z);
                item.hurtMarked = true;
            }
            if (time % 10 == 0) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, item.getX(), item.getY() + 0.2, item.getZ(),
                        1, 0.05, 0.05, 0.05, 0.0);
            }
        }
    }

    public static boolean onAllowDamage(LivingEntity entity, DamageSource source) {
        if (entity instanceof Player player
                && CoreGearConfig.get().enableCopperArmorBonus
                && hasFullCopperArmor(player)
                && source.is(DamageTypes.LIGHTNING_BOLT)) {
            return false;
        }
        return true;
    }

    public static void onAfterDamage(LivingEntity entity, DamageSource source, float damageTaken) {
        if (damageTaken <= 0 || !(entity.level() instanceof ServerLevel sw)) return;
        if (entity instanceof Player player
                && CoreGearConfig.get().enableCopperArmorBonus
                && hasFullCopperArmor(player)
                && source.getEntity() instanceof LivingEntity attacker
                && attacker != player) {
            CoreGearConfig cfg = CoreGearConfig.get();
            if (sw.random.nextDouble() < cfg.copperThornsChance) {
                attacker.hurtServer(sw, sw.damageSources().lightningBolt(), cfg.copperThornsDamage);
                sw.sendParticles(ParticleTypes.ELECTRIC_SPARK, attacker.getX(), attacker.getY(0.5), attacker.getZ(),
                        14, 0.35, 0.45, 0.35, 0.08);
                float pitch = 1.0f + sw.random.nextFloat() * 0.3f;
                sw.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(),
                        SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.45f, pitch);
            }
        }
    }

    public static void onAfterDeath(LivingEntity entity, DamageSource source) {
        if (!(entity.level() instanceof ServerLevel sw)) return;
        if (!(source.getEntity() instanceof ServerPlayer player)) return;

        CoreGearConfig cfg = CoreGearConfig.get();
        if (cfg.enableEmeraldArmorBonus && hasFullEmeraldArmor(player)) {
            if (cfg.emeraldBonusXp > 0) {
                ExperienceOrb.award(sw, entity.position(), cfg.emeraldBonusXp);
            }
            double gemChance = (entity instanceof Raider)
                    ? Math.min(1.0, cfg.emeraldBonusGemChance + 0.25)
                    : cfg.emeraldBonusGemChance;
            if (sw.random.nextDouble() < gemChance) {
                entity.spawnAtLocation(sw, Items.EMERALD);
                sw.sendParticles(ParticleTypes.HAPPY_VILLAGER, entity.getX(), entity.getY(0.5), entity.getZ(),
                        10, 0.4, 0.4, 0.4, 0.02);
                float pitch = 0.95f + sw.random.nextFloat() * 0.25f;
                sw.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                        SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.6f, pitch);
            }
        }

        SocketData sockets = player.getMainHandItem().getOrDefault(CoreGearComponents.SOCKET_DATA.get(), SocketData.EMPTY);
        int vampCount = sockets.count("vampiric");
        if (vampCount > 0 && cfg.vampiricCoreKillHeal > 0.0f) {
            player.heal(cfg.vampiricCoreKillHeal * vampCount);
            sw.sendParticles(ParticleTypes.HEART, player.getX(), player.getY(0.8), player.getZ(),
                    3 + vampCount, 0.3, 0.3, 0.3, 0.02);
        }
    }

    public static boolean hasAutoSmelt(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        if (stack.getItem() instanceof FlameSwordItem && CoreGearConfig.get().enableFlameSwordAutoSmelt) {
            return true;
        }
        SocketData sockets = stack.getOrDefault(CoreGearComponents.SOCKET_DATA.get(), SocketData.EMPTY);
        return sockets.hasCore("smelting");
    }

    public static ItemStack trySmelt(ServerLevel level, ItemStack input) {
        if (input == null || input.isEmpty()) return input;
        Optional<RecipeHolder<SmeltingRecipe>> match = level.recipeAccess()
                .getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(input), level);
        if (match.isPresent()) {
            ItemStack result = match.get().value().assemble(new SingleRecipeInput(input), level.registryAccess()).copy();
            if (!result.isEmpty()) {
                result.setCount(result.getCount() * input.getCount());
                return result;
            }
        }
        return input;
    }

    private static boolean isNearLightningRod(ServerLevel level, BlockPos center, int radius) {
        for (BlockPos pos : BlockPos.withinManhattan(center, radius, 4, radius)) {
            if (level.getBlockState(pos).is(Blocks.LIGHTNING_ROD)) {
                return true;
            }
        }
        return false;
    }

    private static BlockPos findNearestRareOre(ServerLevel level, BlockPos center, int radius) {
        for (BlockPos pos : BlockPos.withinManhattan(center, radius, radius / 2 + 2, radius)) {
            if (level.getBlockState(pos).is(ModTags.Blocks.RARE_ORES)) {
                return pos.immutable();
            }
        }
        return null;
    }

    private static ItemStack findActiveMagnet(ServerPlayer player) {
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.getItem() instanceof FilteredMagnetItem && FilteredMagnetItem.getData(stack).active()) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean isFilteredTrash(ItemStack stack, CoreGearConfig cfg) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return cfg.magnetIgnoredItems.contains(id.toString());
    }

    public static boolean hasFullCopperArmor(Player player) {
        return hasFullSet(player, ModItems.COPPER_HELMET.get(), ModItems.COPPER_CHESTPLATE.get(),
                ModItems.COPPER_LEGGINGS.get(), ModItems.COPPER_BOOTS.get());
    }

    public static boolean hasFullEmeraldArmor(Player player) {
        return hasFullSet(player, ModItems.EMERALD_HELMET.get(), ModItems.EMERALD_CHESTPLATE.get(),
                ModItems.EMERALD_LEGGINGS.get(), ModItems.EMERALD_BOOTS.get());
    }

    public static boolean hasFullAmethystArmor(Player player) {
        return hasFullSet(player, ModItems.AMETHYST_HELMET.get(), ModItems.AMETHYST_CHESTPLATE.get(),
                ModItems.AMETHYST_LEGGINGS.get(), ModItems.AMETHYST_BOOTS.get());
    }

    private static boolean hasFullSet(Player player, Item helmet, Item chest, Item legs, Item boots) {
        Item[] expected = {helmet, chest, legs, boots};
        for (int i = 0; i < 4; i++) {
            if (!player.getItemBySlot(ARMOR_SLOTS[i]).is(expected[i])) {
                return false;
            }
        }
        return true;
    }
}
