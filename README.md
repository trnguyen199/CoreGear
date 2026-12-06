# CoreGear

<p align="center">
  <img src="showcase/01_coregear_hero_banner.png" alt="CoreGear Banner" width="100%" />
</p>

<p align="center">
  <a href="https://www.curseforge.com/minecraft/mc-mods/[CURSEFORGE_SLUG]">
    <img src="https://img.shields.io/badge/Minecraft-1.16.5%20--%2026.1.2-62B47A?style=for-the-badge&logo=minecraft&logoColor=white" alt="Minecraft Versions" />
  </a>
  <img src="https://img.shields.io/badge/Loaders-Fabric%20%7C%20Forge%20%7C%20NeoForge-3B82F6?style=for-the-badge" alt="Mod Loaders" />
  <a href="https://opensource.org/licenses/MIT">
    <img src="https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge" alt="License: MIT" />
  </a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/[CURSEFORGE_SLUG]">
    <img src="https://img.shields.io/curseforge/dt/[CURSEFORGE_SLUG]?style=for-the-badge&logo=curseforge&label=CurseForge%20Downloads&color=F16436" alt="CurseForge Downloads" />
  </a>
  <a href="https://discord.gg/YOUR_INVITE_CODE">
    <img src="https://img.shields.io/badge/Discord-Join%20Server-5865F2?style=for-the-badge&logo=discord&logoColor=white" alt="Discord" />
  </a>
</p>

**CoreGear** (`coregear`) nâng cấp trải nghiệm sinh tồn vanilla với các **bộ giáp nội tại theo lối chơi**, **vũ khí hiệu ứng đặc trưng**, **công cụ đa năng thông minh** (Paxel 3-trong-1, Búa đào 3x3 thông minh, Nam châm lọc đồ) và **hệ thống ép Lõi Cường Hóa (Socket & Upgrade System)** trực tiếp trên Bàn Rèn (Smithing Table) — hỗ trợ cấu hình đầy đủ và song ngữ **Tiếng Anh (`en_us`) & Tiếng Việt (`vi_vn`)**.

---

## ✨ Tính năng chính

### 🛡️ Bộ Giáp Nội Tại (Full Set Bonus — Đủ 4 món)
- **Copper Armor (*Storm Conductor*)**: Tăng tốc chạy (**Speed**) khi trời mưa hoặc ở gần **Lightning Rod** (bán kính 8 block); **miễn nhiễm sét** và có **35% tỷ lệ** phản sát thương điện kèm tia lửa khi bị đánh.
- **Emerald Armor (*Merchant's Favor*)**: Tự động nhận hiệu ứng **Hero of the Village**; hạ gục quái thưởng thêm **XP** và có **35% tỷ lệ** (**60%** với Raider) rơi thêm **Emerald**.
- **Amethyst Armor (*Crystal Resonance*)**: Phát tiếng chuông cảnh báo khi có **quái thù địch** hoặc **quặng hiếm** (Diamond, Emerald, Gold, Ancient Debris, Amethyst) trong phạm vi 10 block; mở rộng bán kính hút vật phẩm tự nhiên lên **4.5 block**.

### ⚔️ Vũ Khí Đặc Trưng
- **Flame Greatsword (`coregear:flame_sword`)**: Texture lửa động phát sáng trong hang tối (kèm ánh sáng môi trường xung quanh người cầm), gây cháy 5s + sát thương lửa cộng thêm, và **tự động nung chảy (Auto-Smelt)** thịt từ quái hoặc quặng thô khi đào.
- **Gravity Warhammer (`coregear:gravity_hammer`)**: Đánh chí mạng (**Critical Hit**) tạo sóng xung kích trọng lực bán kính 4.5 block, hất tung toàn bộ kẻ địch xung quanh lên không trung.
- **Amethyst Scythe (`coregear:amethyst_scythe`)**: Chém quét vòng cung pha lê tốc độ cao, gây sát thương diện rộng trong phạm vi 3.0 block.

### ⛏️ Công Cụ Thông Minh & Nam Châm Lọc Đồ
- **3-in-1 Paxels (`Copper`, `Emerald`, `Amethyst`)**: Kết hợp **Cúp + Rìu + Xẻng** trong một công cụ duy nhất (`#coregear:mineable/paxel`).
- **Smart 3x3 Hammers (`Copper`, `Emerald`, `Amethyst`)**: Đào diện tích **3x3** theo mặt block bạn đập; **giữ `Shift` (Sneak)** để tạm thời đào **1x1** khi xây dựng; kiểm tra cấp độ đào chuẩn và trừ độ bền chính xác từng block.
- **Filtered Magnet (`coregear:filtered_magnet`)**: Hoạt động từ bất kỳ ô nào trong túi đồ trong bán kính **10 block**.
  - **Chuột phải** hoặc nhấn phím **`M`** (có thể đổi trong Controls) để bật/tắt.
  - **`Shift + Chuột phải`** để bật/tắt **Trash Filter** (tự động bỏ qua Cobblestone, Cobbled Deepslate, Dirt, Gravel, Netherrack, Andesite, Diorite, Granite, Tuff; tùy chỉnh được trong config).

### 💎 Hệ Thống Ép Lõi Bàn Rèn (Smithing Table Socket Upgrades)
Ép tối đa **3 Lõi Cường Hóa** (mặc định) vào bất kỳ kiếm/công cụ vanilla hoặc CoreGear nào trên **Smithing Table** bằng **Socket Smithing Template** + **Upgrade Core**:
- **Speed Core**: `+0.4` Attack Speed
- **Power Core**: `+2.0` Attack Damage
- **Vampiric Core**: Hồi `1 Tim (2.0 HP)` mỗi khi hạ mục tiêu
- **Smelting Core**: Tự động nung chảy loot thịt & quặng đào được
- **Reach Core**: `+0.75` tầm đánh và tầm đào

### ⚙️ Cấu hình & Tương thích
- **File cấu hình**: `config/coregear.json` (tùy chỉnh chỉ số giáp, bán kính, tỷ lệ, sát thương vũ khí, danh sách lọc nam châm, số ô socket tối đa).
- **In-Game Config UI**: Hỗ trợ **Mod Menu** + **Cloth Config** (trên Fabric).
- **Recipe Viewers**: Tương thích chuẩn với **JEI** và **EMI**.

---

## 🖼️ Showcase

> _Thay thế hoặc bổ sung ảnh/GIF thực tế trong game vào các khung dưới đây._

| Hero Banner | Playstyle Armor Sets |
| :---: | :---: |
| ![CoreGear Hero Banner](showcase/01_coregear_hero_banner.png) | ![Armor Sets](showcase/02_armor_sets_playstyles.png) |

| Signature Weapons | Smart Tools & Filtered Magnet |
| :---: | :---: |
| ![Signature Weapons](showcase/03_signature_weapons.png) | ![Smart Tools & Magnet](showcase/04_smart_tools_and_magnet.png) |

| Smithing Socket System | Recipes & Config |
| :---: | :---: |
| ![Socket System](showcase/05_socket_upgrade_system.png) | ![Recipes & Config](showcase/06_recipes_and_config_overview.png) |

<!-- Ví dụ chèn thêm GIF gameplay:
![Gameplay Demo](showcase/demo_gameplay.gif)
-->

---

## 📥 Hướng dẫn cài đặt

### Yêu cầu
- **Minecraft**: `1.21.1` (bản gốc tại root) hoặc các phiên bản từ `1.16.5` đến `26.1.2` trong các thư mục multiloader.
- **Java**:
  - Minecraft `1.16.5`: **Java 8**
  - Minecraft `1.20.1` – `1.20.4`: **Java 17**
  - Minecraft `1.20.6` – `1.21.11`: **Java 21**
  - Minecraft `26.1` – `26.1.2`: **Java 25**
- **Mod Loader & Dependencies**:
  - **Fabric**: Cần [Fabric Loader](https://fabricmc.net/) (`>= 0.16.0`) và **[Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api)** *(bắt buộc)*. Khuyến nghị cài thêm **Cloth Config API** và **Mod Menu** để chỉnh config ngay trong game.
  - **Forge**: Cần [Minecraft Forge](https://files.minecraftforge.net/) tương ứng phiên bản Minecraft.
  - **NeoForge**: Cần [NeoForge](https://neoforged.net/) tương ứng phiên bản Minecraft (`1.21.1+`).

### Các bước cài đặt
1. Cài đặt **Fabric Loader**, **Forge**, hoặc **NeoForge** đúng phiên bản Minecraft bạn chơi.
2. Tải file `coregear-<loader>-<mcversion>-<modversion>.jar` từ **GitHub Releases** hoặc **CurseForge**.
3. Nếu dùng **Fabric**, tải thêm **Fabric API** đúng phiên bản Minecraft.
4. Chép file `.jar` vào thư mục `.minecraft/mods/`.
5. Khởi chạy Minecraft và trải nghiệm!

---

## 🛠️ Hướng dẫn Build từ mã nguồn

### 1. Build bản Fabric 1.21.1 mặc định (Root Project)
Yêu cầu **JDK 21**:

```bash
git clone https://github.com/trnguyen199/CoreGear.git
cd CoreGear
./gradlew build
```

Trên Windows PowerShell:
```powershell
.\gradlew.bat build
```

File `.jar` thành phẩm nằm tại `build/libs/coregear-1.0.0.jar`.

### 2. Build các phiên bản Multiloader (Fabric / Forge / NeoForge)
Chuyển vào thư mục phiên bản tương ứng (ví dụ `multiloader-1.21.1`, `multiloader-1.21.11`, `multiloader-26.1`, hoặc `forge-1.16.5`) và chạy Gradle wrapper bên trong:

```bash
cd multiloader-1.21.1
./gradlew build
```

File `.jar` đầu ra nằm trong `<loader>/build/libs/` (`fabric/build/libs/`, `forge/build/libs/`, `neoforge/build/libs/`).

---

## 📄 License

Dự án được phát hành theo giấy phép **MIT License**.
