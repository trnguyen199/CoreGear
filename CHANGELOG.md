# Changelog

All notable changes to **CoreGear** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- **MIT `LICENSE` file** at repository root.
- **Advancement Tree** (`coregear:root`, `smart_tools`, `signature_weapons`, `filtered_magnet`, `socket_master`).
- **7 New Upgrade Cores**:
  - **Armor Cores**: `vitality_core` (+Max Health), `agility_core` (+Movement Speed), `steadfast_core` (+Knockback Resistance), `feather_core` (+Safe Fall Distance & reduced fall damage).
  - **Weapon/Tool & Universal Cores**: `frost_core` (Slowness II + snowflake particles), `wisdom_core` (bonus XP on kill), `solar_core` (gradual daylight durability repair).
- **Core Extractor & Extraction Recipe**: Removes socketed Upgrade Cores and `socket_*` modifiers in a Crafting Table.
- **Structure Chest Loot Injection**: Adds `socket_smithing_template` and Upgrade Cores to Mineshaft, Simple Dungeon, Bastion Treasure, Ancient City, and Trial Chambers reward chests.
- **QoL Improvements**:
  - Client-side **3x3 wireframe block outline preview** when holding a Smart Hammer (hidden while sneaking).
  - **Paxel right-click actions**: strips logs / scrapes copper and creates dirt paths.
  - **1.21.1 Enchantment Tags** (`mining`, `mining_loot`, `weapon`, `sharp_weapon`, `durability`).

## [1.0.0] - 2026-12-07

### Added
- **Playstyle Armor Sets** with full 4-piece bonuses:
  - **Copper Armor (*Storm Conductor*)**: Speed boost during rain or near a Lightning Rod, lightning immunity, and electric retaliation thorns.
  - **Emerald Armor (*Merchant's Favor*)**: Hero of the Village aura, bonus XP on mob kills, and chance for bonus Emerald drops.
  - **Amethyst Armor (*Crystal Resonance*)**: Periodic chime & overlay alerts for nearby hostile mobs or rare ores, plus extended item pickup radius.
- **Signature Weapons**:
  - **Flame Greatsword**: Animated self-luminous flame texture, ambient cave light, fire damage/ignition, and auto-smelting drops.
  - **Gravity Warhammer**: Critical hits unleash a gravity shockwave launching nearby enemies into the air.
  - **Amethyst Scythe**: Fast crystalline arc sweep hitting surrounding enemies.
- **Smart Multi-Tools & Utility**:
  - **Copper, Emerald, and Amethyst Paxels** (3-in-1 Pickaxe + Axe + Shovel).
  - **Smart 3x3 Hammers** with sneak-to-mine-1x1 toggle, mining-tier validation, and accurate per-block durability consumption.
  - **Filtered Magnet**: Inventory-wide 10-block pickup aura, toggleable via Right-Click or keybind (`M`), and `Shift + Right-Click` Trash Filter toggle.
- **Smithing Table Socket & Upgrade System**:
  - Added **Socket Smithing Template** and 5 Upgrade Cores (**Speed**, **Power**, **Vampiric**, **Smelting**, **Reach**) using Data Components (`1.20.6+`) / NBT (`1.16.5`–`1.20.4`).
- **Configuration & Localization**:
  - Server-friendly `config/coregear.json` plus Fabric in-game UI integration via **Mod Menu** and **Cloth Config**.
  - Full **English (`en_us`)** and **Vietnamese (`vi_vn`)** translations and tooltips.
  - Multi-version & multi-loader support covering Minecraft `1.16.5` through `26.1.2` across **Fabric**, **Forge**, and **NeoForge**.

[Unreleased]: https://github.com/trnguyen199/CoreGear/compare/v1.0.0...HEAD
[1.0.0]: https://github.com/trnguyen199/CoreGear/releases/tag/v1.0.0
