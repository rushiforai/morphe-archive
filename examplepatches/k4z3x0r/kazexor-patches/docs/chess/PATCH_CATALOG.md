# Chess X0R — Complete Bilingual Patch Catalog (`com.chess` 4.10.33-googleplay)

> **49 modular patches** (`45` enabled by default + `4` opt-in) · **100% Non-Root** · **Strict Fair-Play** · **Zero Paywall Bypass** · **Bilingual VI/EN `Chess X0R Studio`**

---

## 1. Settings & Core (`1` Default)

| Patch Name | Default | Summary (EN / VI) |
| :--- | :---: | :--- |
| **Chess X0R settings** | ON | Injects the native bilingual VI/EN **Chess X0R Studio** hub into the `More` tab + deep link `zaxor-chess://settings` with Hero card, live `VI/EN` toggle, `Master Pause`, diacritic-insensitive search, and allowlisted JSON backup/restore. / Nhúng trung tâm cài đặt song ngữ **Chess X0R Studio** vào tab `Thêm` & deep link `zaxor-chess://settings`. |

---

## 2. Analysis & Puzzles — Strictly Fair-Play Post-Game Only (`8` Default)

> **Fair-Play Lock**: Every engine/export hook below is strictly gated to finished/archived/standalone analysis screens (`GameExplorerActivity`, `ArchivedLiveGameActivity`, `ArchivedBotGameActivityV2`, `StandaloneAnalysisActivity`, `StandaloneAnalysisActivityV2`, `GameReviewActivity`) and NEVER executes during live, daily, puzzle, bot, or coach matches.

| Patch Name | Default | Summary (EN / VI) |
| :--- | :---: | :--- |
| **Unlimited Game Review** | ON | Replaces server-quota Game Review on finished games with local offline Stockfish 19, Lichess Server Review, or PC `sf-bridge` (4.10.33 verified). / Phân tích ván đấu đã kết thúc bằng Stockfish 19 ngoại tuyến, máy chủ Lichess hoặc PC qua Wi-Fi. |
| **Stockfish analysis** | ON | Bundles per-ABI GPL-3.0 Stockfish 19 (`libstockfish.so`) for offline best-move arrows, MultiPV (1–3), eval bar, threat arrow, and real UCI Elo strength limiting (`1320–3200`) on post-game/analysis boards only. / Phân tích Stockfish 19 ngoại tuyến (mũi tên, thanh đánh giá, giới hạn Elo) chỉ trên ván đã lưu/phân tích. |
| **Great and Brilliant moves analysis** | ON | MultiPV-2 heuristics to classify Great (`!`) and Brilliant (`!!`) sacrifices in local Stockfish and PC bridge reviews. / Phân tích 2 nhánh chấm điểm nước Tuyệt vời (`!`) và Thiên tài (`!!`). |
| **Game Review on your computer** | ON | Offloads post-game Stockfish analysis over Wi-Fi LAN to a desktop running `sf-bridge` (`NetEngine`, `BridgeSettings`, `BridgeBenchmark`). / Đẩy phân tích sau ván qua Wi-Fi sang Stockfish trên máy tính cá nhân. |
| **Find the computer on the network** | ON | Non-blocking Selector LAN subnet sweep (`BridgeDiscovery`) to auto-discover `sf-bridge` without typing IP addresses. / Tự động quét mạng Wi-Fi cục bộ tìm `sf-bridge`. |
| **Lichess Cloud Eval & Syzygy Tablebase** | ON | Fast Lichess Cloud Eval (depth 30+) and `<=7`-piece Syzygy endgame tablebase lookup with EWMA latency failover (`ApiEngine`). / Tra cứu nhanh Lichess Cloud Eval & cờ tàn 7 quân Syzygy. |
| **Lichess Puzzles** | ON | Open-source CC0 Lichess puzzle engine inside Chess.com's native board with offline Glicko-2 rating and themes (4.10.33 verified). / Kho bài tập nguồn mở Lichess chạy ngay trên bàn cờ gốc với điểm Glicko-2 cục bộ. |
| **Post-game FEN & Lichess export** | ON | One-tap copy FEN & open in Lichess Analysis pill restricted exclusively to finished/archived/standalone analysis boards. / Nút 1 chạm sao chép FEN & mở phân tích Lichess (chỉ hiện sau ván). |

---

## 3. Board, Gameplay & Accessibility (`13` Default)

| Patch Name | Default | Summary (EN / VI) |
| :--- | :---: | :--- |
| **Arrows in games** | ON | Manual finger-drawn planning Arrows and Clear buttons in Live, Daily, Pass & Play, and Bot control bars (like right-click on web). / Vẽ mũi tên tính nước & đánh dấu ô bằng tay ngay trong ván đấu. |
| **Arrows in reviews** | ON | Adds Arrows and Clear buttons directly into Game Review's Compose bottom bar (fixed for 4.10.33). / Thêm nút vẽ mũi tên & Xóa vào thanh điều khiển Game Review. |
| **All-square coordinates** | ON | Displays algebraic coordinates (`a1–h8`) on every board square with optional high-contrast styling. / Hiển thị tọa độ `a1–h8` trên mọi ô bàn cờ. |
| **Blindfold mode** | ON | Hides piece drawings on the V2 `PiecesView` canvas for blindfold visualization training. / Ẩn toàn bộ quân cờ để luyện đánh cờ mù. |
| **Speak coordinates & move notation (TTS)** | ON | Speaks tapped squares and played moves aloud in Vietnamese or English via Android TextToSpeech. / Đọc to tọa độ ô & ký hiệu nước đi bằng giọng Tiếng Việt hoặc Tiếng Anh. |
| **Arcade animations** | ON | Custom piece/capture animation packs with interactive Studio preview. / Bộ hiệu ứng di chuyển/ăn quân phong cách Arcade kèm xem trước trực tiếp. |
| **Time controls under a minute** | ON | Unlocks 15-second and 30-second Hyperbullet custom seeks (4.10.33 clean smali). / Mở khóa thể thức siêu chớp 15 giây & 30 giây. |
| **Zen / Focus mode** | ON | Hooks `PlayerStatusView` to hide opponent Elo rating, trophies/leagues, and chat distractions during play. / Ẩn Elo đối thủ, danh hiệu giải đấu & khung chat để tập trung tuyệt đối. |
| **Keep screen on** | ON | Prevents display timeout while playing, studying puzzles, or reviewing games. / Giữ màn hình luôn sáng trong ván đấu & bài tập. |
| **Double-back exit guard** | ON | Requires two Back presses within 2 seconds on Home and live games to prevent accidental exits. / Nhấn Back 2 lần để thoát, tránh chạm nhầm khi đang đánh. |
| **Audio volume & quiet study mode** | ON | Independent software volume slider (`0%–100%`) on `SoundPool.play(...)` without lowering music/system volume. / Chỉnh âm lượng tiếng cờ độc lập (`0%–100%`) hoặc chế độ học yên tĩnh. |
| **Disable move haptics** | ON | Disables move, capture, and check vibrations (`HapticsPlayer`) independently of system haptics. / Tắt riêng phản hồi rung khi đi quân. |
| **Local session stats & Tilt Guard** | ON | 100% offline tracker for session duration, games, puzzles, reviews, and configurable Tilt-Guard break reminders. / Thống kê phiên chơi ngoại tuyến & nhắc nghỉ ngơi chống cay cú (Tilt Guard). |

---

## 4. Interface, Themes & Declutter (`15` Default)

| Patch Name | Default | Summary (EN / VI) |
| :--- | :---: | :--- |
| **AMOLED black** | ON | True pitch-black `#000000` dark theme across Chess.com and Chess X0R Studio. / Giao diện đen tuyền AMOLED `#000000` tiết kiệm pin. |
| **Curated dark theme palettes** | ON | 6 curated dark palettes (`AMOLED`, `Catppuccin Mocha`, `Nord`, `Dracula`, `Tokyo Night`, `Grandmaster Forest`) with live Studio preview. / 6 bảng màu tối tuyển chọn xem trước tức thì. |
| **Accent color** | ON | Custom accent color picker with presets and hex input. / Tùy biến màu điểm nhấn toàn ứng dụng. |
| **Board colors** | ON | Custom light/dark square color studio plus "Use app's board theme" mode. / Tùy chỉnh màu ô sáng/tối bàn cờ hoặc giữ chủ đề gốc. |
| **Customize Home screen** | ON | Hide unwanted Home feed sections dynamically. / Ẩn bớt các thẻ không cần thiết trên Trang chủ. |
| **Customize bottom bar** | ON | Hide or reorder bottom navigation tabs. / Tùy biến ẩn/hiện các tab thanh điều hướng dưới. |
| **Hide Premium-only content** | ON | Removes Diamond membership upsell cards, banners, and upgrade prompts cleanly. / Ẩn quảng bá & nút mời nâng cấp Diamond. |
| **Limits as toasts** | ON | Replaces full-screen quota modal popups with unobtrusive toasts. / Chuyển hộp thoại giới hạn thành thông báo nổi gọn nhẹ. |
| **No ads** | ON | Blocks ad banners and ad loaders throughout the app. / Chặn toàn bộ quảng cáo trong ứng dụng. |
| **No rating prompts** | ON | Suppresses Google Play review/rating popups. / Chặn hộp thoại xin đánh giá Google Play. |
| **120Hz high refresh rate** | ON | Unlocks native `90/120/144Hz` display modes for ultra-smooth piece dragging. / Mở khóa tần số quét cao `90/120/144Hz`. |
| **Night dimmer & blue-light filter** | ON | Pass-through AMOLED screen dimmer (`0–75%`), warm amber blue-light filter (`0–65%`), and dusk/dawn schedule. / Giảm sáng sâu ban đêm, lọc ánh sáng xanh & tự bật theo khung giờ. |
| **Orientation lock & immersive fullscreen** | ON | 4 orientation lock modes (`Auto`, `Portrait`, `Landscape`, `Sensor Landscape`) + immersive fullscreen. / Khóa xoay màn hình 4 chế độ & toàn màn hình Immersive. |
| **Custom UI font scale & high-contrast coordinates** | ON | Per-app UI font scale (`85%–135%`) + high-contrast coordinates for accessibility. / Tùy chỉnh cỡ chữ giao diện & tọa độ tương phản cao. |
| **Local cosmetic title flair** | ON | Local-only cosmetic title badge (`GM`, `IM`, `FM`, `NM`, `CM`, `WGM`, `X0R`, custom) visible only on your own device for your own account. / Danh hiệu trang trí cục bộ chỉ hiển thị trên máy bạn. |

---

## 5. Privacy, Security & System (`8` Default + `4` Opt-In)

| Patch Name | Default | Summary (EN / VI) |
| :--- | :---: | :--- |
| **Block telemetry & trackers** | ON | Strips `AD_ID`, `ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, `ACCESS_ADSERVICES_TOPICS`, `BIND_GET_INSTALL_REFERRER_SERVICE`, and `DETECT_SCREEN_CAPTURE` from manifest and short-circuits `com.chess.analytics.o` & `AppsFlyerManager` while preserving live games & history. / Gỡ 6 quyền quảng cáo/phát hiện chụp màn hình & chặn telemetry/AppsFlyer (giữ nguyên đồng bộ ván đấu). |
| **Sanitize shared links** | ON | Strips `utm_*`, `ref`, `fbclid`, `gclid`, `mc_eid`, `igshid` from shared Chess.com URLs. / Tự động làm sạch mã theo dõi khỏi liên kết chia sẻ. |
| **Biometric / PIN app lock & Recents shield** | ON | Biometric/PIN lock with relock grace timer + `FLAG_SECURE` Recents/screenshot shield. / Khóa ứng dụng bằng Vân tay/PIN & khiên che cửa sổ Đa nhiệm. |
| **Top-bar long-press Quick Menu** | ON | Long-press the top app bar to open a bilingual quick-toggle overlay. / Nhấn giữ thanh tiêu đề mở menu bật/tắt nhanh song ngữ. |
| **Global Crash Handler** | ON | Captures uncaught crashes into a copyable/shareable diagnostic screen (`CrashActivity`). / Bắt lỗi sập app hiển thị stack trace dễ sao chép & báo lỗi. |
| **App logs** | ON | Built-in diagnostic log viewer (`LogsActivity`) with automatic `Utils.redact()` secret redaction. / Trình xem nhật ký chẩn đoán trong app có tự động ẩn token/cookie. |
| **Storage & cache manager** | ON | Inspect and safely clear image/WebView/review/log caches without touching user login state. / Kiểm tra và dọn dẹp bộ nhớ đệm an toàn không mất đăng nhập. |
| **Fix EMUI adaptive launcher icon** | ON | Fixes cropped adaptive launcher icons on Huawei/Honor EMUI devices. / Sửa lỗi cắt viền biểu tượng thích ứng trên Huawei/Honor EMUI. |
| **Discord Rich Presence** | *Opt-in* | PKCE OAuth2 + Discord Gateway Rich Presence showing live chess activity. / Hiển thị trạng thái đang đánh cờ lên Discord (tùy chọn bật khi vá). |
| **Clone Chess.com** | *Opt-in* | Changes package name (default `com.chess.x0r`) for side-by-side install alongside stock Chess.com. / Đổi tên gói (`com.chess.x0r`) để cài song song với bản gốc. |
| **Custom app name** | *Opt-in* | Customizes the launcher display name (default `Chess X0R`). / Đổi tên hiển thị trên màn hình chính (`Chess X0R`). |
| **Disable Play Store auto-updates** | *Opt-in* | Sets manifest `versionCode` to `2147483647` so Google Play never overwrites the patched APK. / Đẩy `versionCode` lên `2147483647` chống Google Play tự cập nhật đè. |
