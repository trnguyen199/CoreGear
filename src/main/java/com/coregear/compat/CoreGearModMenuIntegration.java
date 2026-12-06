package com.coregear.compat;

import com.coregear.config.CoreGearConfig;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * Integrates CoreGear's config screen into ModMenu using Cloth Config when available.
 */
public class CoreGearModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        if (!FabricLoader.getInstance().isModLoaded("cloth-config")) {
            return parent -> null;
        }
        return ClothScreenBuilder::create;
    }

    private static final class ClothScreenBuilder {
        private static Screen create(Screen parent) {
            CoreGearConfig cfg = CoreGearConfig.get();
            ConfigBuilder builder = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Text.translatable("config.coregear.title"));
            builder.setSavingRunnable(CoreGearConfig::save);

            ConfigEntryBuilder entry = builder.entryBuilder();

            // Armor Category
            ConfigCategory armor = builder.getOrCreateCategory(Text.translatable("config.coregear.category.armor"));
            armor.addEntry(entry.startBooleanToggle(Text.translatable("config.coregear.copper_bonus"), cfg.enableCopperArmorBonus)
                    .setDefaultValue(true)
                    .setSaveConsumer(val -> cfg.enableCopperArmorBonus = val)
                    .build());
            armor.addEntry(entry.startIntField(Text.translatable("config.coregear.copper_rod_radius"), cfg.copperLightningRodRadius)
                    .setDefaultValue(8).setMin(2).setMax(32)
                    .setSaveConsumer(val -> cfg.copperLightningRodRadius = val)
                    .build());
            armor.addEntry(entry.startDoubleField(Text.translatable("config.coregear.copper_thorns_chance"), cfg.copperThornsChance)
                    .setDefaultValue(0.35).setMin(0.0).setMax(1.0)
                    .setSaveConsumer(val -> cfg.copperThornsChance = val)
                    .build());
            armor.addEntry(entry.startBooleanToggle(Text.translatable("config.coregear.emerald_bonus"), cfg.enableEmeraldArmorBonus)
                    .setDefaultValue(true)
                    .setSaveConsumer(val -> cfg.enableEmeraldArmorBonus = val)
                    .build());
            armor.addEntry(entry.startDoubleField(Text.translatable("config.coregear.emerald_gem_chance"), cfg.emeraldBonusGemChance)
                    .setDefaultValue(0.35).setMin(0.0).setMax(1.0)
                    .setSaveConsumer(val -> cfg.emeraldBonusGemChance = val)
                    .build());
            armor.addEntry(entry.startIntField(Text.translatable("config.coregear.emerald_bonus_xp"), cfg.emeraldBonusXp)
                    .setDefaultValue(6).setMin(0).setMax(50)
                    .setSaveConsumer(val -> cfg.emeraldBonusXp = val)
                    .build());
            armor.addEntry(entry.startBooleanToggle(Text.translatable("config.coregear.amethyst_bonus"), cfg.enableAmethystArmorBonus)
                    .setDefaultValue(true)
                    .setSaveConsumer(val -> cfg.enableAmethystArmorBonus = val)
                    .build());
            armor.addEntry(entry.startIntField(Text.translatable("config.coregear.amethyst_scan_radius"), cfg.amethystScanRadius)
                    .setDefaultValue(10).setMin(3).setMax(24)
                    .setSaveConsumer(val -> cfg.amethystScanRadius = val)
                    .build());
            armor.addEntry(entry.startDoubleField(Text.translatable("config.coregear.amethyst_pickup_radius"), cfg.amethystPickupRadius)
                    .setDefaultValue(4.5).setMin(1.0).setMax(12.0)
                    .setSaveConsumer(val -> cfg.amethystPickupRadius = val)
                    .build());

            // Weapons & Tools Category
            ConfigCategory weapons = builder.getOrCreateCategory(Text.translatable("config.coregear.category.weapons"));
            weapons.addEntry(entry.startIntField(Text.translatable("config.coregear.flame_burn_seconds"), cfg.flameSwordBurnSeconds)
                    .setDefaultValue(5).setMin(1).setMax(30)
                    .setSaveConsumer(val -> cfg.flameSwordBurnSeconds = val)
                    .build());
            weapons.addEntry(entry.startBooleanToggle(Text.translatable("config.coregear.flame_auto_smelt"), cfg.enableFlameSwordAutoSmelt)
                    .setDefaultValue(true)
                    .setSaveConsumer(val -> cfg.enableFlameSwordAutoSmelt = val)
                    .build());
            weapons.addEntry(entry.startBooleanToggle(Text.translatable("config.coregear.flame_dynamic_light"), cfg.enableFlameSwordDynamicLight)
                    .setDefaultValue(true)
                    .setSaveConsumer(val -> cfg.enableFlameSwordDynamicLight = val)
                    .build());
            weapons.addEntry(entry.startDoubleField(Text.translatable("config.coregear.gravity_radius"), cfg.gravityHammerShockwaveRadius)
                    .setDefaultValue(4.5).setMin(1.0).setMax(12.0)
                    .setSaveConsumer(val -> cfg.gravityHammerShockwaveRadius = val)
                    .build());
            weapons.addEntry(entry.startFloatField(Text.translatable("config.coregear.gravity_damage"), cfg.gravityHammerShockwaveDamage)
                    .setDefaultValue(5.0f).setMin(0.0f).setMax(30.0f)
                    .setSaveConsumer(val -> cfg.gravityHammerShockwaveDamage = val)
                    .build());
            weapons.addEntry(entry.startBooleanToggle(Text.translatable("config.coregear.smart_hammer_3x3"), cfg.enableSmartHammer3x3)
                    .setDefaultValue(true)
                    .setSaveConsumer(val -> cfg.enableSmartHammer3x3 = val)
                    .build());

            // Magnet & Sockets Category
            ConfigCategory utility = builder.getOrCreateCategory(Text.translatable("config.coregear.category.utility"));
            utility.addEntry(entry.startBooleanToggle(Text.translatable("config.coregear.enable_magnet"), cfg.enableMagnet)
                    .setDefaultValue(true)
                    .setSaveConsumer(val -> cfg.enableMagnet = val)
                    .build());
            utility.addEntry(entry.startDoubleField(Text.translatable("config.coregear.magnet_radius"), cfg.magnetRadius)
                    .setDefaultValue(10.0).setMin(2.0).setMax(24.0)
                    .setSaveConsumer(val -> cfg.magnetRadius = val)
                    .build());
            utility.addEntry(entry.startIntField(Text.translatable("config.coregear.max_sockets"), cfg.maxSocketsPerItem)
                    .setDefaultValue(3).setMin(1).setMax(6)
                    .setSaveConsumer(val -> cfg.maxSocketsPerItem = val)
                    .build());
            utility.addEntry(entry.startFloatField(Text.translatable("config.coregear.vampiric_heal"), cfg.vampiricCoreKillHeal)
                    .setDefaultValue(2.0f).setMin(0.5f).setMax(20.0f)
                    .setSaveConsumer(val -> cfg.vampiricCoreKillHeal = val)
                    .build());

            return builder.build();
        }
    }
}
