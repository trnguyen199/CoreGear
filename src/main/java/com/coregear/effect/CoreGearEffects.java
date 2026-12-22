package com.coregear.effect;

import com.coregear.component.CoreGearComponents;
import com.coregear.component.MagnetData;
import com.coregear.component.SocketData;
import com.coregear.config.CoreGearConfig;
import com.coregear.item.FilteredMagnetItem;
import com.coregear.item.FlameSwordItem;
import com.coregear.registry.ModItems;
import com.coregear.registry.ModTags;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LightBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.raid.RaiderEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.SmeltingRecipe;
import net.minecraft.recipe.input.SingleStackRecipeInput;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Handles Full Armor Set passives, Vampiric Core lifesteal, Auto-Smelt helper, Filtered Magnet attraction,
 * and Flame Sword dynamic illumination in darkness.
 */
public final class CoreGearEffects {
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final Map<UUID, BlockPos> FLAME_LIGHT_POS = new HashMap<>();
    private static final Map<UUID, ServerWorld> FLAME_LIGHT_WORLD = new HashMap<>();

    private CoreGearEffects() {
    }

    public static void init() {
        ServerTickEvents.END_WORLD_TICK.register(CoreGearEffects::onWorldTick);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(CoreGearEffects::onAllowDamage);
        ServerLivingEntityEvents.AFTER_DAMAGE.register(CoreGearEffects::onAfterDamage);
        ServerLivingEntityEvents.AFTER_DEATH.register(CoreGearEffects::onAfterDeath);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                clearFlameLight(handler.player.getUuid()));
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) ->
                clearFlameLight(player.getUuid()));
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            for (UUID id : List.copyOf(FLAME_LIGHT_POS.keySet())) {
                clearFlameLight(id);
            }
        });
    }

    private static void onWorldTick(ServerWorld world) {
        CoreGearConfig cfg = CoreGearConfig.get();
        long time = world.getTime();

        for (ServerPlayerEntity player : world.getPlayers()) {
            if (!player.isAlive() || player.isSpectator()) {
                clearFlameLight(player.getUuid());
                continue;
            }

            if (cfg.enableCopperArmorBonus && hasFullCopperArmor(player)) {
                tickCopperArmor(world, player, cfg, time);
            }

            if (cfg.enableEmeraldArmorBonus && hasFullEmeraldArmor(player)) {
                tickEmeraldArmor(player, cfg, time);
            }

            if (cfg.enableAmethystArmorBonus && hasFullAmethystArmor(player)) {
                tickAmethystArmor(world, player, cfg, time);
            }

            if (cfg.enableMagnet) {
                tickFilteredMagnet(world, player, cfg, time);
            }

            tickFlameSwordLight(world, player, cfg, time);
            tickSolarCores(world, player, time);
        }
    }

    private static void tickSolarCores(ServerWorld world, ServerPlayerEntity player, long time) {
        if (time % 80 != 0 || !world.isDay() || !world.isSkyVisible(player.getBlockPos())) {
            return;
        }
        repairIfSolar(player.getMainHandStack());
        repairIfSolar(player.getOffHandStack());
        for (ItemStack armor : player.getArmorItems()) {
            repairIfSolar(armor);
        }
    }

    private static void repairIfSolar(ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamaged()) {
            return;
        }
        int solarCount = stack.getOrDefault(CoreGearComponents.SOCKET_DATA, SocketData.EMPTY).count("solar");
        if (solarCount > 0) {
            stack.setDamage(Math.max(0, stack.getDamage() - solarCount));
        }
    }

    private static void tickFlameSwordLight(ServerWorld world, ServerPlayerEntity player, CoreGearConfig cfg, long time) {
        boolean holdingFlameSword = cfg.enableFlameSwordDynamicLight && (
                player.getMainHandStack().getItem() instanceof FlameSwordItem
                        || player.getOffHandStack().getItem() instanceof FlameSwordItem
        );
        if (!holdingFlameSword) {
            clearFlameLight(player.getUuid());
            return;
        }

        if (time % 10 == 0) {
            world.spawnParticles(
                    ParticleTypes.SMALL_FLAME,
                    player.getX(), player.getBodyY(0.55), player.getZ(),
                    1, 0.35, 0.25, 0.35, 0.01
            );
        }

        BlockPos candidate = player.getBlockPos().up();
        if (!world.getBlockState(candidate).isAir() && !world.getBlockState(candidate).isOf(Blocks.LIGHT)) {
            candidate = player.getBlockPos();
        }

        UUID uuid = player.getUuid();
        BlockPos prevPos = FLAME_LIGHT_POS.get(uuid);
        ServerWorld prevWorld = FLAME_LIGHT_WORLD.get(uuid);

        if (prevPos != null && prevWorld != null && (prevWorld != world || !prevPos.equals(candidate))) {
            if (prevWorld.getBlockState(prevPos).isOf(Blocks.LIGHT)) {
                prevWorld.setBlockState(prevPos, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
            }
            FLAME_LIGHT_POS.remove(uuid);
            FLAME_LIGHT_WORLD.remove(uuid);
        }

        BlockState currentState = world.getBlockState(candidate);
        if (currentState.isAir()) {
            world.setBlockState(
                    candidate,
                    Blocks.LIGHT.getDefaultState().with(LightBlock.LEVEL_15, 13),
                    Block.NOTIFY_LISTENERS
            );
            FLAME_LIGHT_POS.put(uuid, candidate.toImmutable());
            FLAME_LIGHT_WORLD.put(uuid, world);
        } else if (currentState.isOf(Blocks.LIGHT)) {
            FLAME_LIGHT_POS.put(uuid, candidate.toImmutable());
            FLAME_LIGHT_WORLD.put(uuid, world);
        }
    }

    public static void clearFlameLight(UUID playerUuid) {
        BlockPos prevPos = FLAME_LIGHT_POS.remove(playerUuid);
        ServerWorld prevWorld = FLAME_LIGHT_WORLD.remove(playerUuid);
        if (prevPos != null && prevWorld != null && prevWorld.getBlockState(prevPos).isOf(Blocks.LIGHT)) {
            prevWorld.setBlockState(prevPos, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
        }
    }

    private static void tickCopperArmor(ServerWorld world, ServerPlayerEntity player, CoreGearConfig cfg, long time) {
        if (time % 10 != 0) {
            return;
        }
        boolean energized = world.isRaining() || isNearLightningRod(world, player.getBlockPos(), cfg.copperLightningRodRadius);
        if (energized) {
            player.addStatusEffect(new StatusEffectInstance(
                    StatusEffects.SPEED, 45, cfg.copperSpeedAmplifier, true, false, true));
            if (time % 40 == 0) {
                world.spawnParticles(
                        ParticleTypes.ELECTRIC_SPARK,
                        player.getX(), player.getBodyY(0.5), player.getZ(),
                        4, 0.35, 0.5, 0.35, 0.02
                );
            }
        }
    }

    private static void tickEmeraldArmor(ServerPlayerEntity player, CoreGearConfig cfg, long time) {
        if (time % 20 != 0) {
            return;
        }
        player.addStatusEffect(new StatusEffectInstance(
                StatusEffects.HERO_OF_THE_VILLAGE, 60, cfg.emeraldHeroAmplifier, true, false, true));
    }

    private static void tickAmethystArmor(ServerWorld world, ServerPlayerEntity player, CoreGearConfig cfg, long time) {
        // Extended item pickup aura
        if (cfg.amethystPickupRadius > 0.5) {
            Box pickupBox = player.getBoundingBox().expand(cfg.amethystPickupRadius);
            List<ItemEntity> items = world.getEntitiesByClass(
                    ItemEntity.class, pickupBox,
                    item -> item.isAlive() && !item.cannotPickup()
            );
            Vec3d target = player.getPos().add(0.0, 0.75, 0.0);
            for (ItemEntity item : items) {
                Vec3d delta = target.subtract(item.getPos());
                double dist = delta.length();
                if (dist > 0.1) {
                    Vec3d pull = delta.normalize().multiply(0.22);
                    item.addVelocity(pull.x, pull.y, pull.z);
                    item.velocityModified = true;
                }
            }
        }

        // Resonance chime when hostile mobs or rare ores are nearby
        int interval = Math.max(20, cfg.amethystScanIntervalTicks);
        if (time % interval != 0) {
            return;
        }

        int r = cfg.amethystScanRadius;
        boolean foundHostile = !world.getEntitiesByClass(
                HostileEntity.class, player.getBoundingBox().expand(r), Entity::isAlive).isEmpty();
        BlockPos rareOrePos = findNearestRareOre(world, player.getBlockPos(), Math.min(r, 8));

        if (foundHostile || rareOrePos != null) {
            float pitch = 0.9f + world.random.nextFloat() * 0.35f;
            player.playSoundToPlayer(
                    SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                    SoundCategory.PLAYERS,
                    0.75f,
                    pitch
            );
            world.spawnParticles(
                    ParticleTypes.END_ROD,
                    player.getX(), player.getEyeY(), player.getZ(),
                    5, 0.5, 0.3, 0.5, 0.01
            );
            if (rareOrePos != null) {
                player.sendMessage(Text.translatable("message.coregear.amethyst_ore_sense")
                        .formatted(Formatting.LIGHT_PURPLE), true);
            } else {
                player.sendMessage(Text.translatable("message.coregear.amethyst_mob_sense")
                        .formatted(Formatting.DARK_PURPLE), true);
            }
        }
    }

    private static void tickFilteredMagnet(ServerWorld world, ServerPlayerEntity player, CoreGearConfig cfg, long time) {
        ItemStack activeMagnet = findActiveMagnet(player);
        if (activeMagnet.isEmpty()) {
            return;
        }
        MagnetData data = FilteredMagnetItem.getData(activeMagnet);
        Box box = player.getBoundingBox().expand(cfg.magnetRadius);
        List<ItemEntity> items = world.getEntitiesByClass(
                ItemEntity.class, box,
                item -> item.isAlive() && !item.cannotPickup()
        );
        if (items.isEmpty()) {
            return;
        }

        Vec3d target = player.getPos().add(0.0, 0.65, 0.0);
        for (ItemEntity item : items) {
            if (data.filterEnabled() && isFilteredTrash(item.getStack(), cfg)) {
                continue;
            }
            Vec3d delta = target.subtract(item.getPos());
            double dist = delta.length();
            if (dist < 1.25) {
                item.setPosition(player.getX(), player.getY() + 0.25, player.getZ());
                item.onPlayerCollision(player);
            } else {
                Vec3d pull = delta.normalize().multiply(cfg.magnetPullSpeed);
                double vy = (item.getY() < target.y - 0.25 || item.horizontalCollision)
                        ? Math.max(pull.y + 0.10, 0.18)
                        : pull.y + 0.04;
                item.setVelocity(pull.x, vy, pull.z);
                item.velocityModified = true;
            }
            if (time % 10 == 0) {
                world.spawnParticles(
                        ParticleTypes.ELECTRIC_SPARK,
                        item.getX(), item.getY() + 0.2, item.getZ(),
                        1, 0.05, 0.05, 0.05, 0.0
                );
            }
        }
    }

    private static boolean onAllowDamage(LivingEntity entity, DamageSource source, float amount) {
        if (entity instanceof PlayerEntity player
                && CoreGearConfig.get().enableCopperArmorBonus
                && hasFullCopperArmor(player)
                && source.isOf(DamageTypes.LIGHTNING_BOLT)) {
            return false; // Copper armor grounds lightning damage
        }
        return true;
    }

    private static void onAfterDamage(LivingEntity entity, DamageSource source, float baseDamageTaken, float damageTaken, boolean blocked) {
        if (damageTaken <= 0 || !(entity.getWorld() instanceof ServerWorld serverWorld)) {
            return;
        }
        if (entity instanceof PlayerEntity player
                && CoreGearConfig.get().enableCopperArmorBonus
                && hasFullCopperArmor(player)
                && source.getAttacker() instanceof LivingEntity attacker
                && attacker != player) {
            CoreGearConfig cfg = CoreGearConfig.get();
            if (serverWorld.random.nextDouble() < cfg.copperThornsChance) {
                attacker.damage(serverWorld.getDamageSources().lightningBolt(), cfg.copperThornsDamage);
                serverWorld.spawnParticles(
                        ParticleTypes.ELECTRIC_SPARK,
                        attacker.getX(), attacker.getBodyY(0.5), attacker.getZ(),
                        14, 0.35, 0.45, 0.35, 0.08
                );
                float pitch = 1.0f + serverWorld.random.nextFloat() * 0.3f;
                serverWorld.playSound(
                        null, attacker.getX(), attacker.getY(), attacker.getZ(),
                        SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.PLAYERS,
                        0.45f, pitch
                );
            }
        }
        if (source.getAttacker() instanceof PlayerEntity attacker) {
            int frostCount = attacker.getMainHandStack()
                    .getOrDefault(CoreGearComponents.SOCKET_DATA, SocketData.EMPTY)
                    .count("frost");
            if (frostCount > 0) {
                entity.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60 * frostCount, 1));
                serverWorld.spawnParticles(
                        ParticleTypes.SNOWFLAKE,
                        entity.getX(), entity.getBodyY(0.5), entity.getZ(),
                        8, 0.35, 0.4, 0.35, 0.02
                );
            }
        }
    }

    private static void onAfterDeath(LivingEntity entity, DamageSource source) {
        if (!(entity.getWorld() instanceof ServerWorld serverWorld)) {
            return;
        }
        if (!(source.getAttacker() instanceof ServerPlayerEntity player)) {
            return;
        }

        CoreGearConfig cfg = CoreGearConfig.get();

        // Emerald Armor bonus gems & XP on kill
        if (cfg.enableEmeraldArmorBonus && hasFullEmeraldArmor(player)) {
            if (cfg.emeraldBonusXp > 0) {
                ExperienceOrbEntity.spawn(serverWorld, entity.getPos(), cfg.emeraldBonusXp);
            }
            double gemChance = (entity instanceof RaiderEntity)
                    ? Math.min(1.0, cfg.emeraldBonusGemChance + 0.25)
                    : cfg.emeraldBonusGemChance;
            if (serverWorld.random.nextDouble() < gemChance) {
                entity.dropStack(new ItemStack(Items.EMERALD, 1));
                serverWorld.spawnParticles(
                        ParticleTypes.HAPPY_VILLAGER,
                        entity.getX(), entity.getBodyY(0.5), entity.getZ(),
                        10, 0.4, 0.4, 0.4, 0.02
                );
                float pitch = 0.95f + serverWorld.random.nextFloat() * 0.25f;
                serverWorld.playSound(
                        null, entity.getX(), entity.getY(), entity.getZ(),
                        SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS,
                        0.6f, pitch
                );
            }
        }

        // Vampiric Core heal on kill
        SocketData sockets = player.getMainHandStack().getOrDefault(CoreGearComponents.SOCKET_DATA, SocketData.EMPTY);
        int vampCount = sockets.count("vampiric");
        if (vampCount > 0 && cfg.vampiricCoreKillHeal > 0.0f) {
            player.heal(cfg.vampiricCoreKillHeal * vampCount);
            serverWorld.spawnParticles(
                    ParticleTypes.HEART,
                    player.getX(), player.getBodyY(0.8), player.getZ(),
                    3 + vampCount, 0.3, 0.3, 0.3, 0.02
            );
        }

        // Wisdom Core bonus XP on kill
        int wisdomCount = sockets.count("wisdom");
        if (wisdomCount > 0 && cfg.wisdomCoreBonusXp > 0) {
            ExperienceOrbEntity.spawn(serverWorld, entity.getPos(), cfg.wisdomCoreBonusXp * wisdomCount);
        }
    }

    public static boolean hasAutoSmelt(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof FlameSwordItem && CoreGearConfig.get().enableFlameSwordAutoSmelt) {
            return true;
        }
        SocketData sockets = stack.getOrDefault(CoreGearComponents.SOCKET_DATA, SocketData.EMPTY);
        return sockets.hasCore("smelting");
    }

    public static ItemStack trySmelt(ServerWorld world, ItemStack input) {
        if (input.isEmpty()) {
            return input;
        }
        Optional<RecipeEntry<SmeltingRecipe>> match = world.getRecipeManager()
                .getFirstMatch(RecipeType.SMELTING, new SingleStackRecipeInput(input), world);
        if (match.isPresent()) {
            ItemStack result = match.get().value().getResult(world.getRegistryManager()).copy();
            if (!result.isEmpty()) {
                result.setCount(result.getCount() * input.getCount());
                return result;
            }
        }
        return input;
    }

    private static boolean isNearLightningRod(ServerWorld world, BlockPos center, int radius) {
        for (BlockPos pos : BlockPos.iterateOutwards(center, radius, 4, radius)) {
            if (world.getBlockState(pos).isOf(Blocks.LIGHTNING_ROD)) {
                return true;
            }
        }
        return false;
    }

    private static BlockPos findNearestRareOre(ServerWorld world, BlockPos center, int radius) {
        for (BlockPos pos : BlockPos.iterateOutwards(center, radius, radius / 2 + 2, radius)) {
            BlockState state = world.getBlockState(pos);
            if (state.isIn(ModTags.Blocks.RARE_ORES)) {
                return pos.toImmutable();
            }
        }
        return null;
    }

    private static ItemStack findActiveMagnet(ServerPlayerEntity player) {
        PlayerInventory inv = player.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.getItem() instanceof FilteredMagnetItem && FilteredMagnetItem.getData(stack).active()) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean isFilteredTrash(ItemStack stack, CoreGearConfig cfg) {
        Identifier id = Registries.ITEM.getId(stack.getItem());
        return cfg.magnetIgnoredItems.contains(id.toString());
    }

    public static boolean hasFullCopperArmor(PlayerEntity player) {
        return hasFullSet(player,
                ModItems.COPPER_HELMET, ModItems.COPPER_CHESTPLATE,
                ModItems.COPPER_LEGGINGS, ModItems.COPPER_BOOTS);
    }

    public static boolean hasFullEmeraldArmor(PlayerEntity player) {
        return hasFullSet(player,
                ModItems.EMERALD_HELMET, ModItems.EMERALD_CHESTPLATE,
                ModItems.EMERALD_LEGGINGS, ModItems.EMERALD_BOOTS);
    }

    public static boolean hasFullAmethystArmor(PlayerEntity player) {
        return hasFullSet(player,
                ModItems.AMETHYST_HELMET, ModItems.AMETHYST_CHESTPLATE,
                ModItems.AMETHYST_LEGGINGS, ModItems.AMETHYST_BOOTS);
    }

    private static boolean hasFullSet(PlayerEntity player, Item helmet, Item chest, Item legs, Item boots) {
        Item[] expected = {helmet, chest, legs, boots};
        for (int i = 0; i < 4; i++) {
            if (!player.getEquippedStack(ARMOR_SLOTS[i]).isOf(expected[i])) {
                return false;
            }
        }
        return true;
    }
}
