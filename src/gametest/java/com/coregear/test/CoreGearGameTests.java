package com.coregear.test;

import com.coregear.component.CoreGearComponents;
import com.coregear.component.MagnetData;
import com.coregear.component.SocketData;
import com.coregear.effect.CoreGearEffects;
import com.coregear.item.FilteredMagnetItem;
import com.coregear.registry.ModItems;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.command.argument.EntityAnchorArgumentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.SmithingRecipe;
import net.minecraft.recipe.input.SmithingRecipeInput;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

import java.util.List;
import java.util.Optional;

public class CoreGearGameTests implements FabricGameTest {

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void testPaxelMinesPickaxeAxeShovel(TestContext context) {
        ItemStack paxel = new ItemStack(ModItems.EMERALD_PAXEL);
        context.assertTrue(paxel.isSuitableFor(Blocks.STONE.getDefaultState()), "Paxel must mine stone");
        context.assertTrue(paxel.isSuitableFor(Blocks.OAK_LOG.getDefaultState()), "Paxel must mine logs");
        context.assertTrue(paxel.isSuitableFor(Blocks.DIRT.getDefaultState()), "Paxel must mine dirt");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void testSmartHammerRespectsMiningTier(TestContext context) {
        ItemStack copperHammer = new ItemStack(ModItems.COPPER_HAMMER);
        ItemStack emeraldHammer = new ItemStack(ModItems.EMERALD_HAMMER);

        context.assertTrue(copperHammer.isSuitableFor(Blocks.STONE.getDefaultState()), "Copper hammer mines stone");
        context.assertFalse(copperHammer.isSuitableFor(Blocks.OBSIDIAN.getDefaultState()), "Copper hammer must NOT mine obsidian");
        context.assertTrue(emeraldHammer.isSuitableFor(Blocks.OBSIDIAN.getDefaultState()), "Emerald hammer mines obsidian");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void testSmartHammer3x3AndSneak1x1(TestContext context) {
        ServerWorld world = context.getWorld();
        // Build a 3x3 vertical stone wall at z=5 with 1 obsidian block in the corner
        for (int x = 1; x <= 3; x++) {
            for (int y = 2; y <= 4; y++) {
                context.setBlockState(x, y, 5, (x == 1 && y == 2) ? Blocks.OBSIDIAN : Blocks.STONE);
            }
        }

        ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
        player.changeGameMode(GameMode.SURVIVAL);
        Vec3d eyeStand = context.getAbsolutePos(new BlockPos(2, 2, 2)).toCenterPos();
        player.refreshPositionAndAngles(eyeStand.x, eyeStand.y, eyeStand.z, 0.0f, 0.0f);
        BlockPos centerWallAbs = context.getAbsolutePos(new BlockPos(2, 3, 5));
        player.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, centerWallAbs.toCenterPos());

        ItemStack hammer = new ItemStack(ModItems.COPPER_HAMMER);
        player.setStackInHand(Hand.MAIN_HAND, hammer);

        // Standing -> 3x3 breaks all 8 stone blocks, spares 1 obsidian, consumes 8 durability
        boolean broken = player.interactionManager.tryBreakBlock(centerWallAbs);
        context.assertTrue(broken, "Center stone block should break");
        context.expectBlock(Blocks.OBSIDIAN, 1, 2, 5);
        context.expectBlock(Blocks.AIR, 2, 3, 5);
        context.expectBlock(Blocks.AIR, 3, 4, 5);
        context.assertTrue(hammer.getDamage() == 8,
                "Expected 8 durability used (8 stone broken, 1 obsidian skipped), got " + hammer.getDamage());

        // Rebuild 3x3 stone wall, sneak -> 1x1 only
        for (int x = 1; x <= 3; x++) {
            for (int y = 2; y <= 4; y++) {
                context.setBlockState(x, y, 5, Blocks.STONE);
            }
        }
        player.setSneaking(true);
        player.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, centerWallAbs.toCenterPos());
        int prevDamage = hammer.getDamage();
        boolean sneakBroken = player.interactionManager.tryBreakBlock(centerWallAbs);
        context.assertTrue(sneakBroken, "Sneak center stone block should break");
        context.expectBlock(Blocks.AIR, 2, 3, 5);
        context.expectBlock(Blocks.STONE, 1, 2, 5);
        context.expectBlock(Blocks.STONE, 3, 4, 5);
        context.assertTrue(hammer.getDamage() == prevDamage + 1,
                "Sneaking 1x1 must only consume 1 durability");

        world.removePlayer(player, Entity.RemovalReason.DISCARDED);
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void testSocketSmithingRecipeUpgradesInPlace(TestContext context) {
        ServerWorld world = context.getWorld();
        ItemStack template = new ItemStack(ModItems.SOCKET_SMITHING_TEMPLATE);
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        ItemStack speedCore = new ItemStack(ModItems.SPEED_CORE);

        SmithingRecipeInput input1 = new SmithingRecipeInput(template, sword, speedCore);
        Optional<RecipeEntry<SmithingRecipe>> match1 = world.getRecipeManager()
                .getFirstMatch(RecipeType.SMITHING, input1, world);
        context.assertTrue(match1.isPresent(), "Socket smithing recipe must match diamond sword + speed core");

        ItemStack upgraded1 = match1.get().value().craft(input1, world.getRegistryManager());
        SocketData data1 = upgraded1.get(CoreGearComponents.SOCKET_DATA);
        context.assertTrue(data1 != null && data1.cores().equals(List.of("speed")), "SocketData should contain [speed]");

        AttributeModifiersComponent mods = upgraded1.get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
        context.assertTrue(mods != null && mods.modifiers().stream()
                .anyMatch(e -> e.attribute().equals(EntityAttributes.GENERIC_ATTACK_DAMAGE))
                && mods.modifiers().stream()
                .anyMatch(e -> e.attribute().equals(EntityAttributes.GENERIC_ATTACK_SPEED)
                        && e.modifier().id().getPath().startsWith("socket_0_speed")),
                "Upgraded sword must keep base damage and gain socket_0_speed");

        SmithingRecipeInput input2 = new SmithingRecipeInput(template, upgraded1, new ItemStack(ModItems.VAMPIRIC_CORE));
        Optional<RecipeEntry<SmithingRecipe>> match2 = world.getRecipeManager()
                .getFirstMatch(RecipeType.SMITHING, input2, world);
        context.assertTrue(match2.isPresent(), "Second socket should match");
        ItemStack upgraded2 = match2.get().value().craft(input2, world.getRegistryManager());
        SocketData data2 = upgraded2.get(CoreGearComponents.SOCKET_DATA);
        context.assertTrue(data2 != null && data2.cores().equals(List.of("speed", "vampiric")),
                "SocketData should contain [speed, vampiric]");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void testAutoSmeltBlockAndMobDrops(TestContext context) {
        ServerWorld world = context.getWorld();
        BlockPos pos = context.getAbsolutePos(new BlockPos(1, 2, 1));
        ItemStack flameSword = new ItemStack(ModItems.FLAME_SWORD);

        List<ItemStack> drops = Block.getDroppedStacks(
                Blocks.IRON_ORE.getDefaultState(), world, pos, null, null, flameSword);
        context.assertTrue(!drops.isEmpty() && drops.get(0).isOf(Items.IRON_INGOT),
                "Flame sword block drop mixin should smelt iron ore into iron ingot");

        ItemStack cooked = CoreGearEffects.trySmelt(world, new ItemStack(Items.BEEF, 3));
        context.assertTrue(cooked.isOf(Items.COOKED_BEEF) && cooked.getCount() == 3,
                "trySmelt should cook raw beef preserving stack count");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void testWeaponEffectsFlameGravityAndScythe(TestContext context) {
        ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
        player.changeGameMode(GameMode.SURVIVAL);
        Vec3d pPos = context.getAbsolutePos(new BlockPos(2, 2, 2)).toCenterPos();
        player.setPosition(pPos);

        // 1. Flame Sword ignites target
        ZombieEntity z1 = context.spawnMob(EntityType.ZOMBIE, 2, 2, 3);
        ItemStack flame = new ItemStack(ModItems.FLAME_SWORD);
        flame.getItem().postDamageEntity(flame, z1, player);
        context.assertTrue(z1.getFireTicks() > 0, "Flame sword should ignite target");

        // 2. Gravity Hammer Critical Hit launches nearby enemies
        ZombieEntity z2 = context.spawnMob(EntityType.ZOMBIE, 3, 2, 3);
        player.setOnGround(false);
        player.fallDistance = 1.5f;
        player.setSprinting(false);
        ItemStack gravity = new ItemStack(ModItems.GRAVITY_HAMMER);
        gravity.getItem().postDamageEntity(gravity, z1, player);
        context.assertTrue(z2.getVelocity().y > 0.3, "Gravity Hammer crit should launch nearby zombie upward");

        // 3. Amethyst Scythe sweeps nearby fresh enemy
        ZombieEntity z3 = context.spawnMob(EntityType.ZOMBIE, 3, 2, 2);
        float prevHealth = z3.getHealth();
        ItemStack scythe = new ItemStack(ModItems.AMETHYST_SCYTHE);
        scythe.getItem().postDamageEntity(scythe, z1, player);
        context.assertTrue(z3.getHealth() < prevHealth, "Amethyst Scythe should deal sweep damage to nearby zombie");

        context.getWorld().removePlayer(player, Entity.RemovalReason.DISCARDED);
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void testArmorFullSetBonusesAndMagnetFilter(TestContext context) {
        ServerWorld world = context.getWorld();
        context.setBlockState(2, 2, 2, Blocks.LIGHTNING_ROD);
        ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
        player.changeGameMode(GameMode.SURVIVAL);
        Vec3d pPos = context.getAbsolutePos(new BlockPos(3, 2, 2)).toCenterPos();
        player.setPosition(pPos);

        // Copper Armor: Speed near Lightning Rod + Lightning immunity
        player.equipStack(EquipmentSlot.HEAD, new ItemStack(ModItems.COPPER_HELMET));
        player.equipStack(EquipmentSlot.CHEST, new ItemStack(ModItems.COPPER_CHESTPLATE));
        player.equipStack(EquipmentSlot.LEGS, new ItemStack(ModItems.COPPER_LEGGINGS));
        player.equipStack(EquipmentSlot.FEET, new ItemStack(ModItems.COPPER_BOOTS));
        context.assertFalse(player.damage(world.getDamageSources().lightningBolt(), 5.0f),
                "Full Copper Armor must ground lightning damage");

        // Filtered Magnet active with filter ON
        ItemStack magnet = new ItemStack(ModItems.FILTERED_MAGNET);
        magnet.set(CoreGearComponents.MAGNET_DATA, new MagnetData(true, true));
        player.getInventory().insertStack(magnet);

        ItemEntity cobble = context.spawnItem(Items.COBBLESTONE, 6.5f, 2.0f, 2.5f);
        ItemEntity diamond = context.spawnItem(Items.DIAMOND, 6.5f, 2.0f, 3.5f);
        cobble.setVelocity(Vec3d.ZERO);
        diamond.setVelocity(Vec3d.ZERO);
        cobble.resetPickupDelay();
        diamond.resetPickupDelay();
        Vec3d cobbleStart = cobble.getPos();

        // Run a few ticks until worldTime % 10 == 0 triggers Copper & Magnet ticks
        context.waitAndRun(15, () -> {
            context.assertTrue(player.hasStatusEffect(StatusEffects.SPEED),
                    "Full Copper Armor near Lightning Rod must apply Speed");
            context.assertTrue(diamond.getPos().distanceTo(player.getPos()) < 2.2,
                    "Active Filtered Magnet must pull Diamond toward player");
            double cobbleHorizMoved = Math.hypot(cobble.getX() - cobbleStart.x, cobble.getZ() - cobbleStart.z);
            context.assertTrue(cobble.isAlive() && cobbleHorizMoved < 0.35,
                    "Trash Filter ON must ignore Cobblestone (horiz moved " + cobbleHorizMoved + ")");

            // Swap to Emerald Armor and verify Hero of the Village after 22 ticks
            player.equipStack(EquipmentSlot.HEAD, new ItemStack(ModItems.EMERALD_HELMET));
            player.equipStack(EquipmentSlot.CHEST, new ItemStack(ModItems.EMERALD_CHESTPLATE));
            player.equipStack(EquipmentSlot.LEGS, new ItemStack(ModItems.EMERALD_LEGGINGS));
            player.equipStack(EquipmentSlot.FEET, new ItemStack(ModItems.EMERALD_BOOTS));
            context.waitAndRun(22, () -> {
                context.assertTrue(player.hasStatusEffect(StatusEffects.HERO_OF_THE_VILLAGE),
                        "Full Emerald Armor must apply Hero of the Village");
                world.removePlayer(player, Entity.RemovalReason.DISCARDED);
                context.complete();
            });
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void testFlameSwordDynamicLightAndCleanup(TestContext context) {
        ServerWorld world = context.getWorld();
        ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
        player.changeGameMode(GameMode.SURVIVAL);
        BlockPos standPos = context.getAbsolutePos(new BlockPos(3, 2, 3));
        player.setPosition(standPos.toCenterPos());
        player.setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.FLAME_SWORD));

        context.waitAndRun(3, () -> {
            BlockPos lightPos = player.getBlockPos().up();
            context.assertTrue(world.getBlockState(lightPos).isOf(Blocks.LIGHT),
                    "Holding Flame Sword should place dynamic Light block at player head");

            player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            context.waitAndRun(3, () -> {
                context.assertTrue(world.getBlockState(lightPos).isAir(),
                        "Unequipping Flame Sword must remove dynamic Light block cleanly");
                CoreGearEffects.clearFlameLight(player.getUuid());
                world.removePlayer(player, Entity.RemovalReason.DISCARDED);
                context.complete();
            });
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void testFilteredMagnetComponentState(TestContext context) {
        ItemStack magnet = new ItemStack(ModItems.FILTERED_MAGNET);
        MagnetData initial = FilteredMagnetItem.getData(magnet);
        context.assertFalse(initial.active(), "Magnet starts inactive");
        context.assertFalse(initial.filterEnabled(), "Magnet filter starts disabled so all mined blocks pull by default");

        magnet.set(CoreGearComponents.MAGNET_DATA, initial.toggleActive().toggleFilter());
        MagnetData updated = FilteredMagnetItem.getData(magnet);
        context.assertTrue(updated.active(), "Magnet should be active after toggle");
        context.assertTrue(updated.filterEnabled(), "Magnet filter should be enabled after toggle");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void testFilteredMagnetEndToEndPickup(TestContext context) {
        ServerWorld world = context.getWorld();
        ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
        player.changeGameMode(GameMode.SURVIVAL);
        player.setPosition(context.getAbsolutePos(new BlockPos(2, 2, 2)).toCenterPos());

        ItemStack magnet = new ItemStack(ModItems.FILTERED_MAGNET);
        player.setStackInHand(Hand.MAIN_HAND, magnet);

        // Right-click turns magnet ON (filter OFF by default -> pulls everything including Cobblestone)
        magnet.use(world, player, Hand.MAIN_HAND);
        context.assertTrue(FilteredMagnetItem.getData(magnet).active(), "Right-click must turn magnet ON");
        context.assertFalse(FilteredMagnetItem.getData(magnet).filterEnabled(), "Filter starts OFF by default");

        ItemEntity diamond = context.spawnItem(Items.DIAMOND, 6.5f, 2.0f, 2.5f);
        ItemEntity cobble1 = context.spawnItem(Items.COBBLESTONE, 6.5f, 2.0f, 3.5f);
        diamond.resetPickupDelay();
        cobble1.resetPickupDelay();

        context.waitAndRun(20, () -> {
            context.assertTrue(player.getInventory().contains(new ItemStack(Items.DIAMOND)),
                    "Active magnet must pull and collect Diamond into player inventory");
            context.assertTrue(player.getInventory().contains(new ItemStack(Items.COBBLESTONE)),
                    "With Trash filter OFF by default, active magnet must collect Cobblestone too");

            // Shift + Right-click enables Trash Filter -> new Cobblestone is ignored while Gold Ingot is collected
            player.setSneaking(true);
            magnet.use(world, player, Hand.MAIN_HAND);
            context.assertTrue(FilteredMagnetItem.getData(magnet).filterEnabled(),
                    "Shift+Right-click must enable trash filter");

            ItemEntity cobble2 = context.spawnItem(Items.COBBLESTONE, 6.5f, 2.0f, 3.5f);
            ItemEntity gold = context.spawnItem(Items.GOLD_INGOT, 6.5f, 2.0f, 2.5f);
            cobble2.resetPickupDelay();
            gold.resetPickupDelay();

            context.waitAndRun(20, () -> {
                context.assertTrue(player.getInventory().contains(new ItemStack(Items.GOLD_INGOT)),
                        "With Trash filter ON, active magnet must still collect Gold Ingot");
                context.assertTrue(cobble2.isAlive(),
                        "With Trash filter ON, active magnet must ignore Cobblestone");
                world.removePlayer(player, Entity.RemovalReason.DISCARDED);
                context.complete();
            });
        });
    }
}
