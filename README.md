# Ngọc Rồng Offline (DragonBallOffline)

Ứng dụng Android **Kotlin + Jetpack Compose + Material 3** được viết lại từ repo mod `hade267/DragonBallOffline` (*Ngọc Rồng Offline 2.0.6 by Kkrot*).

> **Lưu ý kiến trúc:** Repo gốc chỉ chứa lớp overlay Java/Smali/DEX (`mod_src`, `patched_dex`, `smali_c21`) và tài nguyên Map 179 (`apk_overlay`), không chứa APK nền đóng nguồn. Phiên bản này tái hiện toàn bộ tính năng mod, công thức, hội thoại, bảng rơi đồ, mini-game và tài nguyên Map 179 trực tiếp trong ứng dụng Android gốc bằng Kotlin & Jetpack Compose.

## Tính năng đã chuyển đổi

- **Bản đồ & Chiến đấu (`ArenaScreen`):**
  - Hiển thị trực tiếp lớp nền parallax & tileset của **Map 179 (Phòng thí nghiệm Myuu)** từ `apk_overlay/x3/`.
  - Thanh HUD hiển thị Vàng, Ngọc xanh, HP/KI, Sức đánh, Chí mạng, tốc độ game và trạng thái chế độ cheat.
  - Nút **Focus Boss nhanh**, điều khiển ảo (trái/phải, **Tấn công**, **TDHS** Thái Dương Hạ San gây choáng/chat bot).
  - Hiệu ứng **Cải trang Xên Bọ Hung** (option 8 hút % HP/KI mỗi 5s), **Cải trang Mabư** (option 24 làm chậm, 25 tàng hình mỗi 5s, 26 hóa đá mỗi 30s) và **Boss Mabư 12h**.
  - **Bot PK AI (`SmartBotAI` + `BotNameGen`):** tên bot sinh ngẫu nhiên xác định theo ID, mời PK dạo, đếm ngược và phản hồi thắng/thua/hết hạn.
  - **Thanh lệnh Chat nhanh:** hỗ trợ `cheat`, `cheat2`–`cheat10`, `xacnhancheat`, `m<số map>` (vd: `m5`, `m154`, `m163`, `m179`), `pk`/`solo`.
- **Hệ thống Boss & Mini-Boss (`BossListScreen`):**
  - **Boss Thế giới:** Tiểu đội Sát Thủ Namek/Fide, Bojack, Fide Đại Ca, Android 13, Pic, Xên Bọ Hung, Black Goku, Cooler, Mabư 12h, **Baby (3 dạng 200M/300M/500M HP)**, **Chilled (2 dạng 150M/300M HP)**, Cumber, Fide Vàng.
  - **12 Mini-Boss:** Kuku, Mập đầu đinh, Rambo, Ở dơ, Ăn trộm (cơn mưa ngọc xanh), Sói Héc Quyn, Super Broly, Virut, Raiti, Pi láp, Mai, Su.
  - Đếm ngược hồi sinh 10 phút và giới hạn dịch chuyển trực tiếp theo chế độ Cheat an toàn / đầy đủ.
- **Cửa hàng & Mini-Game (`ShopAndGamesScreen`):**
  - **Shop Ôsin (Map 154):** Cua rang me (880), Bạch tuộc nướng (881), Tôm tẩm bột chiên xù (882) với bộ đếm buff 10 phút.
  - **Ký gửi cấp 2:** Bánh tét (752, +20%), Bánh chưng (753, +30%) với bộ đếm 45 phút.
  - **NPC Lý Tiểu Nương (Map 5):** Kéo Búa Bao (10/50/100 Tr vàng, chống lặp >5 lần), Con số may mắn (0–99, 10 ngọc → +500 ngọc), Chọn ai đây (50/50).
  - **Thiên Sứ (1048–1062) & Giải Ngoại hạng ĐHVT** (cooldown 60 phút).
- **Mod & Cài đặt (`ModSettingsScreen`):**
  - Chế độ **Cheat an toàn / Đầy đủ** (xác nhận tắt kiểu *"Cheat chán rồi hả con!"*).
  - **Tốc độ game 1x–10x** (độ mịn 0.25x), công tắc tắt âm thanh / bật bàn phím ảo.
  - **3 chế độ chơi:** Dễ / Gốc / Khó.
  - **Chọn 5 loại Đệ tử** (Thường, Mabư, Uub, Kid Beer, Kid Jiren) kèm kiểm tra tháo đồ & tách hợp thể.
  - **Ngọc Rồng (1–7 sao)** & biểu mẫu **Lấy item** (ID, Option, Param, Số lượng).
  - **Tự động cập nhật (`AutoUpdater`):** kiểm tra GitHub Releases (`duykhang020806/DragonBallOffline`) so với `v1.0.32` và mở link tải qua trình duyệt.
  - **ModLog & Chẩn đoán:** crash handler, stack trace, copy và share log qua Android Share Sheet.

## Build

```bash
./gradlew assembleDebug
```

APK đầu ra: `app/build/outputs/apk/debug/app-debug.apk`.
