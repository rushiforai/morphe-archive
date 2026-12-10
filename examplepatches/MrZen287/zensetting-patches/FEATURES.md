# FEATURES.md — Danh mục tính năng Zensetting Patches

Phạm vi hỗ trợ hiện tại: **Zalo Android `26.11.01` (ARM64)** · Tổng cộng **50 patch Morphe** (40 patch nhánh `app.template` + 10 patch nhánh `app.zeldrisho`).

---

## 1. Tính năng đã hoàn thành (Hoạt động ổn định)

### Giao diện & Trải nghiệm máy gập (Fold — 2 cột)
- **Tin nhắn hai cột cho máy gập (`FoldMessagesPatch`):** Bố cục 2 cột màn trong (danh sách hội thoại bên trái, khung chat/cài đặt bên phải), kéo chỉnh độ rộng cột, vuốt quay lại (`FoldReturnSwipe`), vuốt dock (`FoldDockSwipe`), nền hội thoại tùy chỉnh (`ChatWallpaper` — doodle sáng/tối), cố định hình học trình sửa ảnh toàn màn hình.
- **Cài đặt Zen 2 cột (`ZenSettingsPage`):** Đặt mục *Cài đặt Zalo* trên cùng, gom nhóm rõ ràng (*Ghi âm cuộc gọi*, *Cuộc gọi và tin nhắn*, *Giao diện*, *Hiệu ứng tan biến*, *Âm thanh*, *Gỡ lỗi*, *Kiểm tra cập nhật*), ghim *Mời Zen một ly cà phê* & thông tin phiên bản ở đáy, status bar trong suốt.
- **Nút bánh răng Cài đặt Zen trên thanh dock (`LiquidGlassNav` / `DialogDock`):** Đặt ngoài cùng bên phải mọi thanh dock, chuyển xanh khi chọn, hỗ trợ chuyển tab mượt từ trong hộp thoại cài đặt.
- **Tab phân loại hội thoại tùy chỉnh (`ConversationFoldersPatch`):** Tối đa 8 tab phân loại kèm bảng màu riêng, huy hiệu chưa đọc có quầng sáng, gạch chân sáng mờ, đo chiều rộng tab động theo chữ & badge.
- **Avatar GIF & Viền sao băng (`ChatAvatarCometPatch` / `HeaderAvatarGif`):** Nhấn giữ avatar ở đầu tab Tin nhắn để chọn GIF/ảnh động có sẵn; viền sao băng cho avatar.
- **Lưới liên hệ đã tìm (`SearchRecentContactsGridPatch`):** Hiển thị lưới 5 cột × 2 hàng trong màn tìm kiếm toàn cục.
- **Giao diện AMOLED tối (`AmoledThemePatch`):** Nền đen thuần cho chế độ tối + tùy chọn nền đen màn hình gọi.
- **Đổi biểu tượng Zalo (`CustomAppIconPatch`):** Chuyển đổi icon launcher trực tiếp trong Cài đặt Zen.
- **Đổi phông chữ (`CustomFontPatch`):** Chọn phông chữ tùy chỉnh cho giao diện và tin nhắn.

### Hiệu ứng hình ảnh
- **Thanh điều hướng, Màn chat & Menu hội thoại Kính lỏng (`LiquidGlassNavigationBarPatch`, `ChatScreenGlassPatch`, `ConversationGlassPatch`):** Hỗ trợ 3 kiểu dock (*Mặc định*, *Zen mập mờ*, *Liquid Glass · Beta* có hộp thoại cảnh báo trước khi bật), bảng tinh chỉnh độ mờ, khúc xạ, độ phủ màu, ánh cầu vồng (`LiquidGlassDialog`).
- **Hiệu ứng tan biến Thanos (`ThanosEffect` / `ThanosPreview`):** Hiệu ứng tan biến hạt khi xóa tin nhắn / đóng trang, có khung xem trước và bộ thanh kéo có trần an toàn 60% + giới hạn tối đa 4.000 hạt chống ANR.

### Ghi âm & Quay video cuộc gọi 1–1
- **Ghi âm & quay video cuộc gọi (`CallRecordingPatch`):**
  - Ghi thoại (`.m4a`/`.wav`) và quay video cuộc gọi 1–1 có hình + tiếng (`.mp4`), hỗ trợ ghi tự động riêng cho thoại/video hoặc chạm logo Zalo để ghi/dừng thủ công.
  - Tự tạm dừng khi rời màn hình cuộc gọi và cắt bỏ đoạn tạm dừng khi xuất file (`PauseTimeline`).
  - Thư viện bản ghi theo từng hội thoại (`RecordingLibrary`): phát/tua sóng âm, phân biệt IN/OUT + icon camera cho video, chọn nhiều, chia sẻ qua `RecordingShareProvider`, xóa.
  - Tự động dọn bản ghi quá hạn (`RecordingRetention`) cho đủ cả `.m4a`, `.wav` và `.mp4`.

### Quyền riêng tư & Tiện ích trò chuyện
- **Ẩn trạng thái đã xem (`HideReadReceiptsPatch`)** + nút *Đánh dấu đã đọc* chủ động trên thanh công cụ chat.
- **Ẩn trạng thái đã nhận (`HideDeliveryReceiptsPatch`).**
- **Ẩn trạng thái đang nhập (`HideTextTypingPatch`).**
- **Xem trạng thái hoạt động riêng tư (`ViewOnlineStatusPrivatelyPatch`).**
- **Giữ tin nhắn đã thu hồi (`KeepRecalledMessagesPatch`).**
- **Tùy chỉnh bảo vệ trò chuyện (`BypassConversationProtectionPatch`):** Cho phép chụp màn hình, quay màn hình, sao chép, chuyển tiếp, lưu media ở hội thoại được bảo vệ.
- **Định dạng chữ trong tin nhắn (`RichTextFormattingPatch`):** Thanh công cụ `Aa` định dạng đậm/nghiêng/gạch chân/màu sắc, hỗ trợ copy/paste và mention.
- **Bảng chọn cảm xúc (`ChatReactionPickerPatch`):** Mở khóa bộ chọn cảm xúc không cần gói trả phí.
- **Bỏ giới hạn tin nhắn nhanh (`UnlimitedQuickMessagesPatch`).**
- **Đánh dấu đã đọc từ thông báo (`NotificationMarkAsReadPatch`).**
- **Cửa sổ chat nổi (`ChatHeadsPatch`):** Dùng chat head overlay thay cho Android Bubbles.
- **Tắt thông báo @All (`MuteAllNotificationsPatch`)** theo nhóm đang tắt thông báo.
- **Mở liên kết bằng trình duyệt ngoài (`OpenLinksExternallyPatch`).**
- **Gửi ảnh chất lượng gốc mặc định (`SendPhotoAsFilePatch`).**
- **Lưu ảnh & video (`SaveMediaPatch`):** Lưu avatar, ảnh bìa, Story, bài đăng, Zalo Video (HLS).
- **Giữ quyền mở media hết hạn (`KeepMediaAccessiblePatch`) & Bỏ giới hạn tuổi media khi sao lưu (`RemoveMediaBackupAgeLimitPatch`).**
- **Tùy chỉnh âm báo (`CustomSoundsPatch`):** Chọn âm báo tin nhắn & nhạc chuông cuộc gọi riêng qua `SoundProvider`.
- **Sao lưu Google Drive qua microG (`DriveBackupMicroGPatch`).**

### Chặn quảng cáo, Telemetry & Lọc rác
- **Chặn quảng cáo tổng hợp (`DisableZaloAdsPatch`), Bỏ quyền mã quảng cáo (`RemoveZaloAdIdPatch`), Tắt thu thập dữ liệu chẩn đoán (`DisableTelemetryPatch`).**
- **Ẩn quảng cáo trong Tin nhắn (`HideMessageAdsPatch`), Ẩn quảng cáo Nhật ký (`HideFeedAdsPatch`), Chặn quảng cáo Zalo Video (`HideZaloVideoAdsPatch`).**
- **Ẩn Business Box (`HideBusinessBoxPatch`), Ẩn Media Box (`HideMediaBoxPatch`), Ẩn tài khoản OA (`HideOfficialAccountsPatch`), Ẩn zStyle (`HideZStylePatch`), Ẩn zBusiness & zStyle ở tab Cá nhân (`HidePersonalPromotionsPatch`).**
- **Ẩn tab điều hướng (`HideNavigationTabsPatch`), Ẩn thông báo kết thúc cuộc gọi (`HideCallEndedToastPatch`), Lọc thông báo khuyến mãi (`FilterPromoNotificationsPatch`), Bật thông báo tin nhắn người lạ (`EnableStrangerNotificationsPatch`).**

### Hệ thống lõi, Cập nhật & Gỡ lỗi
- **Tương thích chữ ký APK (`NativeSignaturePatch`):** Vá `libnative_utils.so` (ARM64) để Zalo chạy sau khi ký lại.
- **Tạo bản Zalo thứ hai (`ClonePackagePatch`):** Cài song song Zalo Clone với package name & tên app tùy chọn.
- **Nhật ký lỗi Zen (`BugLogPatch`):** Ghi crash, ANR, exit reasons, hook hits, tự ẩn dữ liệu nhạy cảm và xuất file log.
- **Cập nhật Zen trực tiếp (`ZenReleaseCheck`, `ZenApkUpdate`, `ZenUpdatePanel`, `ZenUpdateProvider`):** Kiểm tra GitHub Releases theo 3 khung giờ địa phương, hỗ trợ công tắc *Nhận beta sớm*, xác minh SHA-256 + dung lượng + package + versionCode + chứng thư ký, tự dọn APK tạm cũ, bánh răng dock chuyển đỏ xoay tăng tốc + tia lửa khi có bản mới.
- **Mời Zen một ly cà phê (`ZenSupportPatch`):** Hiển thị QR, sao chép STK, lưu QR, mở ứng dụng ngân hàng, liên kết Zalo/Telegram/WhatsApp và lời cảm ơn hiệu ứng Thanos.

---

## 2. Tính năng đang phát triển / Hoàn thiện thêm

- **Liquid Glass (Beta):** Tiếp tục tối ưu hiệu năng blur/khúc xạ trên các máy Android 12–16 và tinh chỉnh đồng bộ ánh sáng giữa các màn hình.
- **Tối ưu sâu giao diện máy gập (nhánh `2.1.0.1-beta`):**
  - Tinh chỉnh bố cục cột trái ở mọi mức kéo độ rộng (từ hẹp nhất đến rộng).
  - Kiểm thử thực tế trên thiết bị cho hiệu ứng bánh răng đỏ + tia lửa trên mọi kiểu dock (Mặc định, Zen mập mờ, Liquid Glass) và luồng tự cập nhật APK end-to-end khi phát hành release có gắn tag `zen:<pkg>:<sha256>`.
- **Mở rộng độ phủ Unit Test:** Hiện có 20 suite / 145 test (tập trung ở `buglog`, `richtext`, `VideoRecordingTimeline`, `GlassConfig`, `ZenApkAsset`, `Version`, `RecordingRetention`, `ThanosControl`); cần bổ sung thêm test cho luồng `FoldMessages` và `ConversationFolders`.

---

## 3. Lỗi tồn đọng & Hạn chế đã biết

- **Chuyển đổi cuộc gọi thoại ↔ video hoặc reconnect giữa chừng (`CallRecorder.java:26`):** Bộ ghi âm native của Zalo có thể dừng khi cuộc gọi chuyển chế độ audio-to-video hoặc mất kết nối tạm thời; hiện chưa tự động nối lại bản ghi trong cùng cuộc gọi.
- **Chỉ hỗ trợ Zalo `26.11.01` ARM64 (`arm64-v8a`):** `NativeSignaturePatch` và các fingerprint bytecode phụ thuộc chặt vào phiên bản Zalo `26.11.01`; ARMv7 không được hỗ trợ và khi Zalo lên phiên bản mới cần cập nhật fingerprint.
- **Clone package (`ClonePackagePatch`):** Không được kết hợp với patch đổi tên gói khác; việc đăng nhập đồng thời hai tài khoản phụ thuộc kiểm tra phía máy chủ Zalo và cần xác minh trên thiết bị thật.
- **Cảnh báo deprecation ở 4 patch `zeldrisho`:** `HideZStylePatch`, `HideNavigationTabsPatch`, `ZeldrisSettingsPatch`, `EnableStrangerNotificationsPatch` vẫn tham chiếu hằng số `COMPATIBILITY_ZALO_261002_AND_EXPERIMENTAL` (chỉ là warning lúc biên dịch Kotlin, không ảnh hưởng chạy thực tế).
- **Chưa có khóa ký release cục bộ:** Build cục bộ tạo `.mpp` chưa ký (`No signing key is set`); bản phát hành chính thức cần khóa `MORPHE_SIGNING_KEY` trên GitHub Actions (hoặc chạy `./gradlew generateSigningKey` một lần khi thiết lập khóa mới).
