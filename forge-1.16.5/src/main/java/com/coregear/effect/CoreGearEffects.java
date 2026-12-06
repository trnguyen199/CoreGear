package com.coregear.effect;

import com.coregear.config.CoreGearConfig;
import com.coregear.item.FilteredMagnetItem;
import com.coregear.item.FlameSwordItem;
import com.coregear.item.SmartHammerItem;
import com.coregear.nbt.CoreGearNbt;
import com.coregear.registry.ModItems;
import com.coregear.registry.ModTags;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.item.ExperienceOrbEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.monster.AbstractRaiderEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.FurnaceRecipe;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Optional;

public final class CoreGearEffects {
    private static final EquipmentSlotType[] ARMOR_SLOTS = {
            EquipmentSlotType.HEAD, EquipmentSlotType.CHEST, EquipmentSlotType.LEGS, EquipmentSlotType.FEET
    };

    private CoreGearEffects() {
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!event.getWorld().isClientSide() && event.getPlayer() != null) {
            SmartHammerItem.onBeforeBlockBreak(event.getPlayer());
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.player;
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }
        ServerWorld world = player.getLevel();
        CoreGearConfig cfg = CoreGearConfig.get();
        long time = world.getGameTime();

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
        tickFlameSwordGlow(world, player, cfg, time);
    }

    private static void tickFlameSwordGlow(ServerWorld world, ServerPlayerEntity player, CoreGearConfig cfg, long time) {
        if (!cfg.enableFlameSwordDynamicLight) return;
        boolean holding = player.getMainHandItem().getItem() instanceof FlameSwordItem
                || player.getOffhandItem().getItem() instanceof FlameSwordItem;
        if (holding && time % 10 == 0) {
            world.sendParticles(ParticleTypes.FLAME,
                    player.getX(), player.getY(0.55), player.getZ(),
                    1, 0.35, 0.25, 0.35, 0.01);
        }
    }

    private static void tickCopperArmor(ServerWorld world, ServerPlayerEntity player, CoreGearConfig cfg, long time) {
        if (time % 10 != 0) return;
        boolean energized = world.isRaining() || isNearConductor(world, player.blockPosition(), cfg.copperLightningRodRadius);
        if (energized) {
            player.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED, 45, cfg.copperSpeedAmplifier, true, false, true));
            if (time % 40 == 0) {
                world.sendParticles(ParticleTypes.CRIT, player.getX(), player.getY(0.5), player.getZ(),
                        4, 0.35, 0.5, 0.35, 0.02);
            }
        }
    }

    private static boolean isNearConductor(ServerWorld world, BlockPos center, int radius) {
        int r = Math.min(radius, 8);
        for (BlockPos pos : BlockPos.withinManhattan(center, r, 4, r)) {
            BlockState st = world.getBlockState(pos);
            if (st.is(Blocks.IRON_BARS) || st.is(Blocks.REDSTONE_TORCH)) {
                return true;
            }
        }
        return false;
    }

    private static void tickEmeraldArmor(ServerPlayerEntity player, CoreGearConfig cfg, long time) {
        if (time % 20 != 0) return;
        player.addEffect(new EffectInstance(Effects.HERO_OF_THE_VILLAGE, 60, cfg.emeraldHeroAmplifier, true, false, true));
    }

    private static void tickAmethystArmor(ServerWorld world, ServerPlayerEntity player, CoreGearConfig cfg, long time) {
        if (cfg.amethystPickupRadius > 0.5) {
            AxisAlignedBB box = player.getBoundingBox().inflate(cfg.amethystPickupRadius);
            List<ItemEntity> items = world.getLoadedEntitiesOfClass(ItemEntity.class, box,
                    item -> item.isAlive() && !item.hasPickUpDelay());
            Vector3d target = player.position().add(0.0, 0.75, 0.0);
            for (ItemEntity item : items) {
                Vector3d delta = target.subtract(item.position());
                if (delta.length() > 0.1) {
                    Vector3d pull = delta.normalize().scale(0.22);
                    item.push(pull.x, pull.y, pull.z);
                    item.hurtMarked = true;
                }
            }
        }

        int interval = Math.max(20, cfg.amethystScanIntervalTicks);
        if (time % interval != 0) return;

        int r = Math.min(cfg.amethystScanRadius, 8);
        boolean foundHostile = !world.getLoadedEntitiesOfClass(MonsterEntity.class,
                player.getBoundingBox().inflate(cfg.amethystScanRadius), Entity::isAlive).isEmpty();
        BlockPos rareOrePos = findNearestRareOre(world, player.blockPosition(), r);

        if (foundHostile || rareOrePos != null) {
            float pitch = 0.9f + world.random.nextFloat() * 0.35f;
            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.NOTE_BLOCK_CHIME, SoundCategory.PLAYERS, 0.75f, pitch);
            world.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getEyeY(), player.getZ(),
                    5, 0.5, 0.3, 0.5, 0.01);
            if (rareOrePos != null) {
                player.displayClientMessage(new TranslationTextComponent("message.coregear.amethyst_ore_sense")
                        .withStyle(TextFormatting.LIGHT_PURPLE), true);
            } else {
                player.displayClientMessage(new TranslationTextComponent("message.coregear.amethyst_mob_sense")
                        .withStyle(TextFormatting.DARK_PURPLE), true);
            }
        }
    }

    private static void tickFilteredMagnet(ServerWorld world, ServerPlayerEntity player, CoreGearConfig cfg, long time) {
        ItemStack activeMagnet = findActiveMagnet(player);
        if (activeMagnet.isEmpty()) return;

        boolean filterOn = CoreGearNbt.isMagnetFilterEnabled(activeMagnet);
        AxisAlignedBB box = player.getBoundingBox().inflate(cfg.magnetRadius);
        List<ItemEntity> items = world.getLoadedEntitiesOfClass(ItemEntity.class, box,
                item -> item.isAlive() && !item.hasPickUpDelay());
        if (items.isEmpty()) return;

        Vector3d target = player.position().add(0.0, 0.65, 0.0);
        for (ItemEntity item : items) {
            if (filterOn && isFilteredTrash(item.getItem(), cfg)) continue;
            Vector3d delta = target.subtract(item.position());
            double dist = delta.length();
            if (dist < 1.25) {
                item.setPos(player.getX(), player.getY() + 0.25, player.getZ());
                item.playerTouch(player);
            } else {
                Vector3d pull = delta.normalize().scale(cfg.magnetPullSpeed);
                double vy = (item.getY() < target.y - 0.25 || item.horizontalCollision)
                        ? Math.max(pull.y + 0.10, 0.18)
                        : pull.y + 0.04;
                item.setDeltaMovement(pull.x, vy, pull.z);
                item.hurtMarked = true;
            }
            if (time % 10 == 0) {
                world.sendParticles(ParticleTypes.CRIT, item.getX(), item.getY() + 0.2, item.getZ(),
                        1, 0.05, 0.05, 0.05, 0.0);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        if (event.getEntityLiving() instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) event.getEntityLiving();
            if (CoreGearConfig.get().enableCopperArmorBonus
                    && hasFullCopperArmor(player)
                    && event.getSource() == DamageSource.LIGHTNING_BOLT) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getAmount() <= 0 || !(event.getEntityLiving().level instanceof ServerWorld)) {
            return;
        }
        if (event.getEntityLiving() instanceof PlayerEntity && event.getSource().getEntity() instanceof LivingEntity) {
            PlayerEntity player = (PlayerEntity) event.getEntityLiving();
            LivingEntity attacker = (LivingEntity) event.getSource().getEntity();
            if (attacker != player && CoreGearConfig.get().enableCopperArmorBonus && hasFullCopperArmor(player)) {
                ServerWorld sw = (ServerWorld) player.level;
                CoreGearConfig cfg = CoreGearConfig.get();
                if (sw.random.nextDouble() < cfg.copperThornsChance) {
                    attacker.hurt(DamageSource.LIGHTNING_BOLT, cfg.copperThornsDamage);
                    sw.sendParticles(ParticleTypes.CRIT, attacker.getX(), attacker.getY(0.5), attacker.getZ(),
                            14, 0.35, 0.45, 0.35, 0.08);
                    float pitch = 1.0f + sw.random.nextFloat() * 0.3f;
                    sw.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(),
                            SoundEvents.LIGHTNING_BOLT_IMPACT, SoundCategory.PLAYERS, 0.45f, pitch);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntityLiving().level instanceof ServerWorld)) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayerEntity)) return;

        LivingEntity entity = event.getEntityLiving();
        ServerWorld sw = (ServerWorld) entity.level;
        ServerPlayerEntity player = (ServerPlayerEntity) event.getSource().getEntity();
        CoreGearConfig cfg = CoreGearConfig.get();

        if (cfg.enableEmeraldArmorBonus && hasFullEmeraldArmor(player)) {
            if (cfg.emeraldBonusXp > 0) {
                sw.addFreshEntity(new ExperienceOrbEntity(sw, entity.getX(), entity.getY(), entity.getZ(), cfg.emeraldBonusXp));
            }
            double gemChance = (entity instanceof AbstractRaiderEntity)
                    ? Math.min(1.0, cfg.emeraldBonusGemChance + 0.25)
                    : cfg.emeraldBonusGemChance;
            if (sw.random.nextDouble() < gemChance) {
                entity.spawnAtLocation(new ItemStack(Items.EMERALD, 1));
                sw.sendParticles(ParticleTypes.HAPPY_VILLAGER, entity.getX(), entity.getY(0.5), entity.getZ(),
                        10, 0.4, 0.4, 0.4, 0.02);
                sw.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                        SoundEvents.EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.6f, 1.0f);
            }
        }

        int vampCount = CoreGearNbt.countSocket(player.getMainHandItem(), "vampiric");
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
        return CoreGearNbt.hasSocket(stack, "smelting");
    }

    public static ItemStack trySmelt(ServerWorld world, ItemStack input) {
        if (input == null || input.isEmpty()) return input;
        Inventory inv = new Inventory(input);
        Optional<FurnaceRecipe> match = world.getRecipeManager().getRecipeFor(IRecipeType.SMELTING, inv, world);
        if (match.isPresent()) {
            ItemStack result = match.get().getResultItem().copy();
            if (!result.isEmpty()) {
                result.setCount(result.getCount() * input.getCount());
                return result;
            }
        }
        return input;
    }

    private static BlockPos findNearestRareOre(ServerWorld world, BlockPos center, int radius) {
        for (BlockPos pos : BlockPos.withinManhattan(center, radius, radius / 2 + 2, radius)) {
            if (world.getBlockState(pos).is(ModTags.Blocks.RARE_ORES)) {
                return pos.immutable();
            }
        }
        return null;
    }

    private static ItemStack findActiveMagnet(ServerPlayerEntity player) {
        PlayerInventory inv = player.inventory;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.getItem() instanceof FilteredMagnetItem && CoreGearNbt.isMagnetActive(stack)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean isFilteredTrash(ItemStack stack, CoreGearConfig cfg) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return id != null && cfg.magnetIgnoredItems.contains(id.toString());
    }

    public static boolean hasFullCopperArmor(PlayerEntity player) {
        return hasFullSet(player, ModItems.COPPER_HELMET.get(), ModItems.COPPER_CHESTPLATE.get(),
                ModItems.COPPER_LEGGINGS.get(), ModItems.COPPER_BOOTS.get());
    }

    public static boolean hasFullEmeraldArmor(PlayerEntity player) {
        return hasFullSet(player, ModItems.EMERALD_HELMET.get(), ModItems.EMERALD_CHESTPLATE.get(),
                ModItems.EMERALD_LEGGINGS.get(), ModItems.EMERALD_BOOTS.get());
    }

    public static boolean hasFullAmethystArmor(PlayerEntity player) {
        return hasFullSet(player, ModItems.AMETHYST_HELMET.get(), ModItems.AMETHYST_CHESTPLATE.get(),
                ModItems.AMETHYST_LEGGINGS.get(), ModItems.AMETHYST_BOOTS.get());
    }

    private static boolean hasFullSet(PlayerEntity player, Item helmet, Item chest, Item legs, Item boots) {
        Item[] expected = {helmet, chest, legs, boots};
        for (int i = 0; i < 4; i++) {
            if (player.getItemBySlot(ARMOR_SLOTS[i]).getItem() != expected[i]) {
                return false;
            }
        }
        return true;
    }
}
