# AGENTS.md — Zensetting Patches (Zalo on Morphe)

Tài liệu định hướng cho các AI Agent (Antigravity, Codex, Claude Code, v.v.) và lập trình viên khi làm việc trên dự án **Zensetting Patches**.

---

## 1. Tổng quan kiến trúc

Dự án là bộ bản vá **Morphe** (`app.morphe.patches:2.1.0`, `morphe-patcher:2.2.0`) dành cho ứng dụng **Zalo Android (`com.zing.zalo`, mục tiêu ổn định `26.11.01`, ARM64)**.

Hệ thống gồm 2 module Gradle chính:

```text
zen-fold-trial/
├── patches/                        # Kotlin — Morphe bytecode & resource patches
│   └── src/main/
│       ├── kotlin/
│       │   ├── app/template/patches/zalo/     # 40 patch chính (Zen + Nezumi)
│       │   ├── app/zeldrisho/patches/zalo/    # 10 patch bổ sung (quảng cáo, telemetry, thông báo, tab)
│       │   └── util/PatchListGenerator.kt     # Sinh patches-list.json từ file .mpp
│       └── resources/zalo/                    # Tài nguyên nhúng (icon, ảnh hỗ trợ, drawable)
├── extensions/
│   └── extension/                  # Java (Android library) — mã runtime biên dịch thành extension.mpe (DEX)
│       └── src/
│           ├── main/java/app/template/extension/zalo/
│           │   ├── appearance/     # AMOLED dark, CustomFont, CustomIcon, AppIconPage
│           │   ├── backup/         # Sao lưu Google Drive qua microG
│           │   ├── buglog/         # Nhật ký lỗi, CrashCapture, ExitReasons, ExportSummary
│           │   ├── call/           # Ghi âm thoại/video 1-1, PauseTimeline, RecordingLibrary, Retention
│           │   ├── chat/           # Quyền riêng tư, tin thu hồi, MarkAsRead, OnlineStatus, MuteMentionAll
│           │   │   └── richtext/   # Bộ định dạng chữ trong tin nhắn (17 lớp)
│           │   ├── feed/           # Ẩn quảng cáo Nhật ký
│           │   ├── media/          # Tải ảnh/video/Story/Zalo Video (HLS)
│           │   ├── messages/       # Máy gập 2 cột (FoldMessages), ThanosEffect, ChatWallpaper, Swipe
│           │   ├── navigation/     # Tab phân loại hội thoại, LiquidGlassNav, DialogDock, FoldChrome
│           │   │   └── liquidglass/# Engine kính lỏng (BackdropCapture, GlassLensRenderer, AGSL)
│           │   ├── quickmessage/   # Bỏ giới hạn tin nhắn nhanh
│           │   ├── settings/       # ZenSettingsPage, ZenPrefs, ZenSupport, RestartPrompt
│           │   ├── shared/         # ZaloEnv (reflection & context helpers)
│           │   ├── sound/          # Âm báo & nhạc chuông tùy chọn + SoundProvider
│           │   ├── ui/             # ZaloUi, ChatAvatarComet, UnreadGlow, LineIcon
│           │   ├── update/         # Kiểm tra & tải cập nhật APK trực tiếp từ GitHub Releases
│           │   └── video/          # Chặn quảng cáo Zalo Video
│           ├── main/java/app/zeldrisho/zalo/extension/  # Runtime hooks cho nhóm patch zeldrisho
│           └── test/java/          # 20 bộ JUnit 4 unit test (chạy thuần JVM)
├── .github/workflows/              # CI/CD: test, buildAndroid, semantic-release, ký .mpp
├── gradle/libs.versions.toml       # Khai báo version dependency
└── settings.gradle.kts             # Cấu hình plugin app.morphe.patches
```

### Luồng hoạt động
1. **Lúc build:** `:extensions:extension` biên dịch toàn bộ mã Java thành `extensions/extension.mpe` (DEX), sau đó `:patches` nhúng `extension.mpe` và biên dịch các patch Kotlin + tài nguyên thành file `patches-<version>.mpp`. Lệnh `buildAndroid` bổ sung `classes.dex` vào `.mpp` để chạy được trên cả Morphe Manager (Android) lẫn Morphe Desktop.
2. **Lúc patch APK Zalo:** Morphe áp dụng các `bytecodePatch` / `resourcePatch` / `rawResourcePatch` lên APK Zalo `26.11.01`, chèn lệnh gọi sang các lớp trong `extension.mpe` và khai báo các `ContentProvider` (`ZenUpdateProvider`, `RecordingShareProvider`, `SoundProvider`) trong `AndroidManifest.xml`.
3. **Lúc chạy trên thiết bị:** Người dùng bật/tắt tính năng trong **Cài đặt Zen** (`ZenSettingsPage`, lưu qua `SharedPreferences` tên `"nezumi_settings"` trong `ZenPrefs`).

---

## 2. Quy tắc chỉnh sửa bắt buộc

### Bytecode / Smali (`patches/`)
- **Tuyệt đối kiểm tra thanh ghi (register allocation) trước khi chèn smali:** Với phương thức có `registerCount = R` và `P` tham số (gồm `p0 = this` nếu không static), các thanh ghi local chỉ là `v0 .. v(R-P-1)`, còn `p0` bắt đầu từ `v(R-P)`. Không bao giờ ghi đè `p1`/`p2` bằng `move-result` nếu phía sau vẫn đọc lại tham số đó, và không giả định `p1` giữ kiểu gốc nếu bytecode Zalo đã tái sử dụng thanh ghi đó cho biến khác (ví dụ `QuickPickerView.T0`).
- **Giữ chặt assertion fingerprint:** Mọi fingerprint (`check(...matchAll(1..1).size == 1)`, `check(registerCount == ...)`) là lưới an toàn cho Zalo `26.11.01`. Không nới lỏng bừa bãi.
- **Tài nguyên & Manifest dùng chung:** `ContentProvider` phải luôn đặt `android:exported="false"` và `android:grantUriPermissions="true"`. Mọi quyền/provider dùng chung cho cài đặt lõi phải nằm trong `resourcePatch` dùng chung (ví dụ `zenUpdateProviderPatch`), không cột vào patch tùy chọn có thể bị bỏ tick.

### Extension Java (`extensions/extension/`)
- **Vòng đời View & bộ nhớ:**
  - Mọi `ViewTreeObserver.OnPreDrawListener` / `OnGlobalLayoutListener` phải đăng ký theo mẫu `if (v.isAttachedToWindow()) add...` kết hợp `OnAttachStateChangeListener` để gỡ sạch khi `onViewDetachedFromWindow`.
  - Mọi `ValueAnimator` / `ObjectAnimator` vô hạn hoặc chạy kéo dài phải hủy khi detach.
  - Mọi `Bitmap.createBitmap(...)` dùng tạm phải `recycle()` khi kết thúc/thất bại/đổi kích thước.
- **Tương thích Android API:** Bọc `Build.VERSION.SDK_INT` đầy đủ cho API 28+ (`signingInfo`, `getLongVersionCode`), API 30+ (`WindowInsets.Type`, `setStateDescription`), API 31+ (`RenderEffect`), API 33+ (`RuntimeShader`, `registerReceiver`).
- **Threading:** Không gọi mạng hoặc I/O đĩa trên Main Thread; không sửa View hoặc `ArrayList` trạng thái dùng chung từ background thread mà không đồng bộ hoặc `MAIN.post(...)`.
- **Không lưu đường dẫn cục bộ hoặc khóa bí mật** (`C:\`, `D:\`, token, `morphe-signing.key`, APK gốc) vào trong mã nguồn hoặc repo Git.

### Quy ước làm việc, commit & kiểm thử
- **Quy tắc code trước, chỉ build/test khi được lệnh:** Khi được yêu cầu lấy/port tính năng hoặc sửa mã, chỉ thực hiện đọc/sửa/viết code (kèm unit test nếu cần) rồi báo **đã sửa mã / đã code xong** cùng tóm tắt các file đã thay đổi. **Không** tự ý chạy Gradle `testDebugUnitTest` hay `buildAndroid` cho đến khi người dùng yêu cầu build hoặc gửi lệnh `1`.
- Tuân thủ **Conventional Commits** (`feat:`, `fix:`, `perf:`, `chore:`, `docs:`) để tương thích `.releaserc`.
- Khi người dùng yêu cầu build (hoặc gửi lệnh `1`), chạy đủ unit test và `buildAndroid`.
- Với các logic thuần Java (version, bộ lọc file, tính toán giới hạn, parser), luôn viết kèm JUnit test trong `extensions/extension/src/test/java/`.

---

## 3. Quy trình kiểm thử & build chuẩn

Xem chi tiết thiết lập môi trường tại [BUILD.md](BUILD.md). Lệnh chuẩn hằng ngày:

```bash
# 1. Chạy toàn bộ unit test (JVM)
./gradlew :extensions:extension:testDebugUnitTest --no-daemon

# 2. Build gói .mpp chạy được trên cả Morphe Manager (Android) và Morphe Desktop
./gradlew buildAndroid --no-daemon

# 3. Build phiên bản test không sửa gradle.properties
./gradlew buildAndroid "-Pversion=2.1.0.1-beta.15" --no-daemon
```

Sản phẩm build nằm tại: `patches/build/libs/patches-<version>.mpp`.
