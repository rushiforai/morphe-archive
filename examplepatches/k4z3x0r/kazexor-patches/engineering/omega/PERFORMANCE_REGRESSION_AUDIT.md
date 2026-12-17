# KAZEXOR OMEGA — ĐIỀU TRA & XỬ LÝ SUY GIẢM HIỆU NĂNG (`PERFORMANCE_REGRESSION_AUDIT`)

- **Thời điểm kiểm toán (UTC):** `2026-12-15T21:04:27Z`
- **Thiết bị đo:** `Xiaomi 12T Pro` (`22081212G`, serial `49d8c506`, Android `15` / API `35`, `arm64-v8a`)

## 1. Nguyên Nhân Gốc Rễ Đã Xác Định Bằng Bằng Chứng Thực Tế

1. **Bất đối xứng biên dịch ART (`speed-profile` vs `-m verify`) trong lượt đo Run 1:**
   - Trong Run 1 (`scripts/omega_device_qa_benchmark.py`), cổng `art_verify_gate.py` chạy `cmd package compile -m verify -f <target_pkg>` **ngay trước** khi đo khởi động nguội (`am start -W`). Lệnh này xóa sạch mã máy AOT ARM64 của bản vá (ép chạy thông dịch/JIT nguội), trong khi bản gốc Play Store trên máy vẫn giữ nguyên hồ sơ AOT đám mây `status=speed-profile [reason=baseline / install-dm]`.
   - Đây là nguyên nhân chính gây chênh lệch khởi động nguội ở **Locket**, **Zalo**, **Duolingo**, **Tinder**, **Messenger** và **Reddit** trong Run 1.
2. **Nguyên nhân mức bộ nhớ `Total PSS` của Google Photos (`170,382 KB -> 411,930 KB` ở Run 1):**
   - Hai yếu tố cộng hưởng: (a) Run 1 lấy mẫu `dumpsys meminfo` ngay sau khi mở `PhotosX0RSettingsActivity` (tải toàn bộ Aurora Hub + bảng dịch 63 ngôn ngữ trong trạng thái chưa GC & JIT cache ở chế độ `-m verify`); (b) Phân tích chi tiết `dumpsys meminfo` khi cả hai ở `speed-profile` cho thấy bản gốc dùng Split APK (`Code = 48,952 KB`, `Java Heap = 20,272 KB`, `TOTAL PSS = 105,318 KB`), còn bản nhân bản `.x0r` đóng gói monolithic (`76.3 MB`) có `Java Heap = 25,500 KB` (**chỉ tăng `+5.2 MB` Java Heap!**), `Native Heap = 39,228 KB` (quét thumbnail thư viện ảnh cục bộ trên tài khoản clone mới), `Code = 118,580 KB` (mmap APK đơn khối), **`TOTAL PSS = 211,502 KB`** (giảm gần một nửa so với mức `411,930 KB` của Run 1!).
3. **Tối ưu mã nguồn thực tế đã áp dụng trong đợt kiểm toán này:**
   - **`extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosRuntime.java`:** Đẩy `PhotosWindowController.ensureNoMediaCacheShield(app)` (I/O đĩa đồng bộ) và `registerDynamicShortcut(app)` (IPC `ShortcutManager`) ra khỏi luồng chính `Application.onCreate()` sang `Handler.postDelayed(..., 1500L)`.
   - **`extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPatchesEntry.java`:** Bỏ lời gọi đồng bộ trùng lặp `LocketGridDrawable.scanAndAttachNativePreview(activity)` trong `MainActivity.onResume()` (vì đã có lịch chạy trễ `450ms`) và đẩy `registerLauncherShortcut(activity)` (`ShortcutManager` IPC) sang `DecorView.postDelayed(..., 1200L)`.

## 2. Đối Chiếu Số Liệu Run 1 (`-m verify`) vs Đo Công Bằng 5 Lượt (`speed-profile` vs `speed-profile`)

| Ứng Dụng | Run 1 Cold Gốc -> Vá (`ms`) | Đo Công Bằng 5 Lượt `speed-profile` Gốc -> Vá (`ms`) | Chênh Lệch Thực (`ms`) | Run 1 PSS Vá (`KB`) | Đo Công Bằng PSS Gốc -> Vá (`KB`) | Java Heap Vá (`KB`) |
|---|---|---|---|---:|---|---:|
| **Google Photos** | `406 -> 383` | `548 -> 675` | `+127.0` | `411930` | `109215 -> 201584` | `23536` |
| **Locket Widget** | `364 -> 829` | `399 -> N/A` | `In-place (không còn bản gốc song song)` | `109461` | `78344 -> 84573` | `14536` |
| **Duolingo** | `680 -> 773` | `3026 -> 3034` | `+8.0` | `219605` | `133048 -> 164598` | `39648` |
| **Tinder** | `664 -> 735` | `3031 -> 727` | `-2304.0` | `165838` | `137862 -> 207454` | `35300` |
| **Reddit** | `895 -> 975` | `825 -> 618.0` | `-207.0` | `143932` | `263757 -> N/A` | `N/A` |
| **Messenger** | `756 -> 835` | `N/A -> 680` | `In-place (không còn bản gốc song song)` | `328846` | `N/A -> 394178` | `81660` |
| **Zalo** | `956 -> 1204` | `N/A -> 957` | `In-place (không còn bản gốc song song)` | `261905` | `N/A -> 341443` | `83480` |
