package com.coregear.config;

import com.coregear.Constants;
import com.coregear.platform.Services;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CoreGearConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = Services.PLATFORM.getConfigDir().resolve("coregear.json");
    private static CoreGearConfig instance = new CoreGearConfig();

    public boolean enableCopperArmorBonus = true;
    public int copperLightningRodRadius = 8;
    public int copperSpeedAmplifier = 0;
    public double copperThornsChance = 0.35;
    public float copperThornsDamage = 3.0f;

    public boolean enableEmeraldArmorBonus = true;
    public int emeraldHeroAmplifier = 0;
    public double emeraldBonusGemChance = 0.35;
    public int emeraldBonusXp = 6;

    public boolean enableAmethystArmorBonus = true;
    public int amethystScanRadius = 10;
    public int amethystScanIntervalTicks = 50;
    public double amethystPickupRadius = 4.5;

    public int flameSwordBurnSeconds = 5;
    public float flameSwordBonusFireDamage = 2.0f;
    public boolean enableFlameSwordAutoSmelt = true;
    public boolean enableFlameSwordDynamicLight = true;

    public double gravityHammerShockwaveRadius = 4.5;
    public float gravityHammerShockwaveDamage = 5.0f;
    public double gravityHammerLaunchVelocity = 0.65;

    public double amethystScytheSweepRadius = 3.0;
    public float amethystScytheSweepDamageRatio = 0.6f;

    public boolean enableSmartHammer3x3 = true;

    public boolean enableMagnet = true;
    public double magnetRadius = 10.0;
    public double magnetPullSpeed = 0.45;
    public List<String> magnetIgnoredItems = new ArrayList<>(List.of(
            "minecraft:cobblestone",
            "minecraft:cobbled_deepslate",
            "minecraft:dirt",
            "minecraft:gravel",
            "minecraft:netherrack",
            "minecraft:andesite",
            "minecraft:diorite",
            "minecraft:granite",
            "minecraft:tuff"
    ));

    public int maxSocketsPerItem = 3;
    public double speedCoreBonus = 0.4;
    public double powerCoreBonus = 2.0;
    public double reachCoreBonus = 0.75;
    public float vampiricCoreKillHeal = 2.0f;

    public static CoreGearConfig get() {
        return instance;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                CoreGearConfig loaded = GSON.fromJson(reader, CoreGearConfig.class);
                if (loaded != null) {
                    if (loaded.magnetIgnoredItems == null) {
                        loaded.magnetIgnoredItems = new ArrayList<>();
                    }
                    instance = loaded;
                }
            } catch (Exception e) {
                Constants.LOG.warn("Failed to read CoreGear config: {}", e.getMessage());
            }
        }
        save();
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            Constants.LOG.error("Failed to save CoreGear config: {}", e.getMessage());
        }
    }
}

