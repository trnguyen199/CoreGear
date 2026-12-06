# CoreGear — CurseForge Listing Kit

## 1. Project Metadata
- **Mod Name:** CoreGear
- **Mod ID:** `coregear`
- **Minecraft Version:** `1.21.1`
- **Mod Loader:** Fabric (Fabric Loader `>= 0.16.0`, Java `21`)
- **Required Dependency:** `Fabric API`
- **Optional / Recommended:** `Cloth Config API`, `Mod Menu`, `JEI` or `EMI`
- **Categories:** Armor, Tools, and Weapons • Combat • Utility & QoL • Adventure and RPG
- **License:** MIT

---

## 2. Short Description / Summary (Max ~150–250 chars for CurseForge Summary field)

**English (Recommended for CurseForge):**
> Playstyle-driven armor sets, special effect weapons, 3-in-1 Paxels, Sneak-smart 3x3 Hammers, Filtered Magnet, and a 1.21.1 Data-Component Smithing Socket system for Fabric.

**Vietnamese (Nếu muốn dùng song ngữ):**
> Bộ giáp nội tại riêng, vũ khí hiệu ứng, Paxel 3-trong-1, Búa đào thông minh 3x3, Nam châm lọc đồ và hệ thống ép Lõi cường hóa trên Bàn Rèn cho Fabric 1.21.1.

---

## 3. Full CurseForge Description (Markdown — Copy & Paste)

```markdown
# CoreGear (Fabric 1.21.1)

**CoreGear** upgrades vanilla progression with playstyle-focused armor sets, special combat weapons, smart mining multi-tools, a toggleable Filtered Magnet, and a Data-Component-powered **Socket & Upgrade System** right on the vanilla Smithing Table — all fully configurable and bilingual (**English & Vietnamese**).

---

## 🛡️ Playstyle Armor Sets (Full Set Bonus — 4 Pieces)

Instead of simple stat sticks, each material rewards a distinct way to play:

- **Copper Armor — *Storm Conductor***
  - Craftable early game with Copper Ingots.
  - Grants **Speed** when it is raining or near a **Lightning Rod** (8-block radius).
  - **Lightning Immunity** + **35% chance** to retaliate with electric shock damage & spark particles when hit.
- **Emerald Armor — *Merchant's Favor***
  - Automatically grants **Hero of the Village** while wearing the full set.
  - Slaying mobs awards **bonus XP (+6)** and a **35% chance** (60% on Raiders) to drop bonus **Emeralds**.
- **Amethyst Armor — *Crystal Resonance***
  - Periodically chimes and alerts you when **hostile mobs** or **rare ores** (Diamond, Emerald, Gold, Ancient Debris, Amethyst) are within 10 blocks.
  - Extends your natural item pickup aura (**4.5-block radius**).

---

## ⚔️ Signature Weapons

- **Flame Greatsword (`coregear:flame_sword`)**
  - Animated blazing texture that **glows in dark caves** (both self-luminous rendering and ambient light around the wielder).
  - Ignites targets for 5s, deals bonus fire damage, and **auto-smelts** meat from mob kills and raw ores from mined blocks.
- **Gravity Warhammer (`coregear:gravity_hammer`)**
  - Landing a **Critical Hit** triggers a gravity shockwave (4.5-block radius), launching surrounding enemies into the air with cloud particles and heavy mace smash audio.
- **Amethyst Scythe (`coregear:amethyst_scythe`)**
  - Delivers a fast crystalline arc sweep hitting nearby enemies within 3.0 blocks with amethyst chime feedback.

---

## ⛏️ Smart Multi-Tools & Filtered Magnet

- **3-in-1 Paxels (`Copper`, `Emerald`, `Amethyst`)**
  - Combines **Pickaxe + Axe + Shovel** into one tool via `#coregear:mineable/paxel`.
- **Smart 3x3 Hammers (`Copper`, `Emerald`, `Amethyst`)**
  - Mines a **3x3 area** perpendicular to the block face you strike.
  - **Hold `Shift` (Sneak)** to temporarily mine **1x1** when building bases.
  - Checks tool tier (`isSuitableFor` — Copper Hammer will never break Obsidian) and consumes exact durability per block broken.
- **Filtered Magnet (`coregear:filtered_magnet`)**
  - Works from anywhere in your inventory within a **10-block radius**.
  - **Right-Click** or press **`M`** (rebindable) to toggle ON/OFF.
  - **`Shift + Right-Click`** to toggle the **Trash Filter** (ignores Cobblestone, Cobbled Deepslate, Dirt, Gravel, Netherrack, Andesite, Diorite, Granite, Tuff when enabled; customizable in config).

---

## 💎 Smithing Table Socket & Upgrade System

Upgrade **any vanilla or CoreGear sword/tool** directly on a **Smithing Table** using the **Socket Smithing Template** + an **Upgrade Core** (up to 3 sockets by default, stored cleanly via 1.21.1 Data Components):

- **Speed Core** — `+0.4` Attack Speed
- **Power Core** — `+2.0` Attack Damage
- **Vampiric Core** — Heals `1 Heart (2.0 HP)` on kill
- **Smelting Core** — Auto-smelts mob loot & mined ore drops
- **Reach Core** — `+0.75` Attack & Mining Reach

---

## ⚙️ Configuration & Compatibility

- **Config File:** `config/coregear.json` (server-friendly JSON for tuning armor bonuses, radii, chances, weapon damage, magnet filter items, and max sockets).
- **In-Game Config UI:** Supported via **Mod Menu** + **Cloth Config**.
- **Recipe Viewers:** Standard 1.21.1 JSON recipes work automatically with **JEI** and **EMI**.
- **Languages:** Full **English (`en_us`)** and **Vietnamese (`vi_vn`)** translations + detailed item tooltips.
```

---

## 4. Mô tả Tiếng Việt (Dành cho bài đăng Facebook / Discord / Diễn đàn)

```markdown
🔥 **CoreGear (Fabric 1.21.1)** — Mod trang bị lối chơi riêng, công cụ đa năng & hệ thống ép Lõi cường hóa!

✨ **Tính năng nổi bật:**
- **3 Bộ Giáp Nội Tại (Full Set Bonus):**
  - **Giáp Đồng:** Tăng tốc chạy khi trời mưa hoặc gần Cột Thu Lôi, miễn nhiễm sét & 35% phản sát thương điện.
  - **Giáp Ngọc Lục Bảo:** Nhận hiệu ứng *Hero of the Village* vĩnh viễn + rơi thêm XP và Ngọc Lục Bảo khi hạ quái.
  - **Giáp Thạch Anh Tím:** Chuông cảnh báo quái/quặng hiếm gần đó + tăng tầm hút vật phẩm tự nhiên.
- **3 Vũ Khí Hiệu Ứng:**
  - **Đại Đao Lửa:** Hiệu ứng lửa động, phát sáng trong hang tối, gây cháy và **tự động nung chảy** thịt/quặng.
  - **Búa Chiến Trọng Lực:** Nhảy chém (Crit) hất tung toàn bộ quái xung quanh lên không trung.
  - **Lưỡi Hái Thạch Anh Tím:** Chém quét lan hình vòng cung cực mượt.
- **Công Cụ Tiện Lợi:**
  - **Paxel (3 trong 1):** Gộp Cúp + Rìu + Xẻng làm một.
  - **Búa Đào Thông Minh 3x3:** Đứng đào 3x3, giữ `Shift` để đào 1x1 khi xây nhà; kiểm tra cấp độ đào & trừ độ bền chuẩn từng block.
  - **Nam Châm Lọc Đồ:** Bật/tắt bằng phím `M` hoặc chuột phải; `Shift + Chuột phải` để bật/tắt bộ lọc bỏ Đá cuội, Đất, Sỏi...
- **Cường Hóa Trên Bàn Rèn (Smithing Table):** Dùng Khuôn Rèn + 5 Viên Lõi (*Tốc Độ, Sức Mạnh, Hút Máu, Nung Chảy, Tầm Đánh*) ép trực tiếp vào vũ khí/công cụ qua Data Components (1.21.1).
- Hỗ trợ **JEI / EMI**, **Cloth Config + ModMenu**, file `config/coregear.json` và **Song ngữ Anh – Việt**.
```
