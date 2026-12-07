# Threads X0R — Hướng Dẫn Toàn Tập 100% Tiếng Việt (`67` Bản Vá Non-Root • `457.0.0.57.74`)

Tài liệu tiếng Việt đầy đủ cho **Threads X0R** (`com.instagram.barcelona` `457.0.0.57.74`, xác thực trên cả bản chính `arm64-v8a` `512708498` lẫn `x86_64` `512708510`, tương thích hoàn toàn **100% không cần root**).

- **100% Không Cần Root (Non-Root):** Hoạt động hoàn toàn trong sandbox chuẩn Android (`minSdk 28`, đạt chuẩn AnimalSniffer API 26 với `0` lỗi), không cần Magisk, KernelSU hay LSPosed.
- **67 Bản Vá Mô-đun (`60` Mặc định BẬT + `7` Tùy chọn):** Kế thừa toàn bộ 34 bản vá từ `HushThreads`, 6 bản vá từ `Zeldris`, 4 bản vá từ `Chiggi` và **bổ sung 33 bản vá độc quyền Threads X0R** — trong đó Wave 4 mang tới **+9 bản vá tinh hoa mới** (*Tốc độ phát video `0.5x–2.0x`*, *Âm thanh video mặc định mở tiếng lúc đầu / luôn bật / luôn tắt*, *Bảng tin mặc định Đang theo dõi / Dành cho bạn / Bài viết ẩn*, *Tải ảnh lên chất lượng tối đa JPEG 100%*, *Xóa EXIF & tọa độ GPS + Motion Photo khi đăng ảnh*, *Ẩn từng tab thanh điều hướng Tìm kiếm / Đăng bài / Hoạt động / Tin nhắn*, *Ẩn số lượt tương tác Chế độ Zen*, *Hỏi xác nhận trước khi Thích & Đăng lại*, *Hẹn giờ sử dụng & nhắc nghỉ mắt mỗi ngày*) cộng thêm **Hồ sơ nhanh 1 chạm (Quick Profiles + Hoàn tác tức thì)**.
- **Giao Diện 100% Tiếng Việt Thuần (`649` chuỗi dịch chuẩn xác):** Tự động nhận diện tiếng Việt theo máy hoặc chuyển đổi trực tiếp **12 ngôn ngữ** ngay trong mục *Tạm dừng, sao lưu và chẩn đoán → Ngôn ngữ giao diện cài đặt* mà không ảnh hưởng ngôn ngữ hệ thống.

---

## 1. Cách Mở Cài Đặt `Threads X0R`

1. **Trong Cài đặt Threads:** Mở Trang cá nhân → Menu → Cài đặt → chọn mục **`Threads X0R`** ngay phía trên *Cài đặt khác*.
2. **Nhấn giữ logo Threads:** Nhấn giữ biểu tượng Threads trên đầu bảng tin để mở thẳng bảng điều khiển.
3. **Lối tắt màn hình chính:** Nhấn giữ biểu tượng ứng dụng Threads → chọn **`Threads X0R`**.
4. **Liên kết nhanh (Deep Link):** Mở `zaxor-threads://settings` (hoạt động cả khi ứng dụng vừa khởi động lạnh; nếu Khóa ứng dụng đang bật sẽ yêu cầu mở khóa trước).

---

## 2. Nhóm Tính Năng Nổi Bật (`67` Bản Vá)

### A. Quyền Riêng Tư & Tàng Hình DM (`9` bản vá)
- **DM Ghost Mode — Ẩn trạng thái đã xem (4 lớp):** Chặn đồng thời `ChatRepository.A0a`, mutation Slide `BcnMarkThreadReadMutationProcessor` (gọi callback `LX/QmL;.E9G(null)` chống nghẽn hàng đợi), trạng thái đang mở cuộc trò chuyện `BcnMarkUserActiveInThreadProcessor` và yêu cầu Direct `mark_thread_seen-`.
- **DM Ghost Mode — Ẩn trạng thái đang gõ:** Chặn `BcnPublishTypingIndicatorEventMutation` để đối phương không thấy bạn đang nhập tin nhắn.
- **Xóa EXIF & tọa độ GPS khi đăng ảnh (`Strip photo EXIF & GPS on upload`):** Quét cấu trúc ITU-T T.81 JPEG chuẩn xác để xóa sạch tọa độ GPS, tên máy ảnh, mốc thời gian, XMP/IPTC/COM và đuôi Motion Photo trước khi tải lên mà vẫn giữ nguyên hướng xoay ảnh và hồ sơ màu ICC; đồng thời lọc `ExifInterface` chỉ giữ các thẻ hình học an toàn.
- **Tắt phân tích & theo dõi (`Disable analytics`):** Chặn tải dữ liệu đo đạc trên cả 3 kênh `PIGEON`, `DEFAULT` và `MQTT`.
- **Tắt phát hiện chụp màn hình (`Disable screenshot detection`):** Chặn cảm biến chụp/quay màn hình Android 14+.
- **Làm sạch liên kết chia sẻ (`Sanitize sharing links`):** Xóa sạch tham số theo dõi `xmt`, `slof`, `igsh`.
- **Gỡ ID quảng cáo (`Remove the advertising ID`)** & **Giả lập vùng SIM (`Spoof SIM region`)**.
- **Gỡ 8 quyền xâm phạm (`Remove invasive permissions`, tùy chọn):** Gỡ danh bạ, trạng thái điện thoại, gọi điện, vị trí chính xác/gần đúng/media và quyền phát hiện chụp/quay màn hình ngay từ Manifest.

### B. Bảo Mật & Mạng Riêng (`5` bản vá)
- **Khóa ứng dụng Sinh trắc học & Mã PIN (`App lock`):** Cảm biến vân tay/khuôn mặt (`BIOMETRIC_STRONG`) hoặc mã PIN 4–8 số băm `PBKDF2WithHmacSHA256` (`100.000` vòng), khóa chống dò sau 5 lần sai, miễn nhiễm Master Pause/Safe Mode và chặn bypass qua deep link.
- **Lá chắn riêng tư màn hình (`Recents & screenshot privacy shield`):** Bật `FLAG_SECURE` và chặn chụp thu nhỏ trong đa nhiệm Android 13+ trên toàn bộ Activity và cửa sổ Cài đặt.
- **Cho phép chụp màn hình mọi nơi (`Allow screenshots everywhere`):** Tự động nhường quyền nếu Khóa ứng dụng hoặc Lá chắn riêng tư đang bật để không bao giờ xung đột.
- **Proxy HTTP/HTTPS & SOCKS5 riêng cho ứng dụng (`Per-app HTTP proxy`):** Định tuyến lưu lượng riêng của Threads kèm nút **Kiểm tra kết nối Proxy** trực tiếp qua TCP (`Proxy.NO_PROXY`), mật khẩu tự động ẩn khi sao lưu hoặc xuất nhật ký.
- **Tin cậy chứng chỉ người dùng (`Trust user-added certificates`, tùy chọn).**

### C. Bảng Tin, Bình Luận & Bài Viết (`21` bản vá)
- **Bảng tin mặc định khi mở app (`Default home feed`):** Mở thẳng Threads vào **Đang theo dõi**, **Dành cho bạn** hoặc **Bài viết ẩn** mà không bị Meta reset về mặc định.
- **Tốc độ phát video (`Video playback speed`):** Tùy chọn tốc độ từ `0.5x` đến `2.0x` (`0.5x / 0.75x / 1.0x / 1.25x / 1.5x / 1.75x / 2.0x`) trên toàn bộ trình phát HeroPlayer.
- **Chế độ âm thanh video mặc định (`Default video audio mode`):** Chọn *Mở tiếng lúc đầu (chạm vẫn tắt được)*, *Luôn bật tiếng* hoặc *Luôn tắt tiếng* trên cả HeroPlayer và MediaPlayer.
- **Ẩn số lượt tương tác — Chế độ Zen (`Hide engagement counts`):** Ẩn sạch con số lượt thích, bình luận, đăng lại và chia sẻ dưới bài viết để lướt nhẹ đầu mà vẫn giữ nguyên mọi nút tương tác.
- **Hỏi xác nhận trước khi Thích & Đăng lại (`Confirm before Like & Repost`):** Công tắc tách rời cho từng hành động Thích và Đăng lại, tránh lỡ tay chạm nhầm khi lướt nhanh.
- **Ẩn quảng cáo**, **Ẩn tài khoản gợi ý**, **Ẩn thẻ xu hướng & quảng bá (đủ 80 loại feed unit)**, **Ẩn gợi ý sở thích**, **Ẩn bong bóng bài viết ẩn danh**, **Ẩn gợi ý Meta AI**.
- **Bộ lọc bài viết bảng tin (`Filter feed posts`):** Lọc ngay trên máy theo từ khóa, `#hashtag`, `@username`, `/regex/` kèm 6 công tắc nhanh (Ẩn đăng lại, Ẩn trích dẫn, Ẩn bài có liên kết ngoài, Ẩn bài gắn nhãn AI, Ẩn bài tự hủy, Ẩn tài khoản tích xanh).
- **Lọc bình luận rác (`Filter comments`)**, **Tự động mở spoiler (cả chữ lẫn ảnh/video, giữ nguyên bản nháp)**, **Chặn tự làm mới bảng tin khi quay lại**, **Tắt tự động phát video**, **Tắt lặp lại video (Hero + MediaPlayer)**, **Ẩn từng nút tương tác**, **Hiển thị giờ đăng chính xác**, **Mở liên kết ngoài trình duyệt**, và **Tên miền chia sẻ tùy chỉnh** (`vxthreads.net`, `fixthreads.net` hoặc tên miền riêng).

### D. Đa Phương Tiện & Tải Xuống (`4` bản vá)
- **Tải ảnh lên chất lượng tối đa (`High-quality photo uploads`):** Ép bật cờ tải chất lượng cao `high_quality_media_upload` và đẩy chất lượng nén JPEG lên `100%` khi đăng ảnh.
- **Lưu ảnh, video & bộ ảnh carousel (`Save photos and videos`):** Không cần root, có chọn chất lượng, thư mục lưu và mẫu đặt tên tệp.
- **Xem ảnh đại diện kích thước gốc (`Full size profile pictures`)** & **Chất lượng ảnh tối đa (`Max image quality`)**.

### E. Màn Hình & Giao Diện Cao Cấp (`21` bản vá)
- **Hẹn giờ sử dụng & nhắc nghỉ mắt (`Conscious usage gate & daily timer`):** Đếm thời gian mở Threads mỗi ngày cục bộ trên máy (`15–120 phút`), tự nhắc nghỉ khi hết giờ (kèm nút **Thêm 15 phút** và **Đóng Threads**), hiển thị thời lượng đã dùng trong ngày và chạm 1 lần để đặt lại.
- **Ẩn các tab thanh điều hướng (`Hide navigation tabs`):** Ẩn riêng từng tab *Tìm kiếm*, *Đăng bài (+)*, *Hoạt động (trái tim)* hoặc *Tin nhắn*, luôn bảo vệ *Trang chủ* và *Hồ sơ* (tương thích mượt với Thanh tab nổi).
- **Khóa tần số quét cao (`120Hz / 90Hz / 60Hz / Tối đa`)**, **Tắt tăng sáng HDR gây chói (chặn đủ 5 API / 11 vị trí)**, **Bộ lọc tối dịu mắt OLED & ánh sáng ấm ban đêm**, **Giữ màn hình luôn sáng**, **Cho phép xoay ngang & chia đôi màn hình (16 Activity)**, **Tắt phản hồi rung (cả View & Vibrator)**.
- **Chế độ đen tuyền AMOLED** + **6 bảng màu tối tinh chọn** (*AMOLED Đen Tuyền, Catppuccin Mocha, Nord Polar, Tokyo Night, Midnight Ocean, Dracula*), **9 màu nhấn tùy chỉnh + Material You (Android 12+)**, **Tỷ lệ cỡ chữ UI độc lập (`80%–135%`)**, **Phông chữ tùy chỉnh (`.ttf`/`.otf`)**, **Thanh tab nổi**, **Ẩn tích xanh (chỉ giao diện UI)**, **Ẩn chấm đỏ Hoạt động / nút Instagram / nút Tạo nhóm**, **Tắt vuốt sang Tìm kiếm**, **Bấm Back 2 lần để thoát (hỗ trợ Predictive Back Android 13–17)**, và **Logo tiêu đề Threads X0R**.

### F. Đóng Gói & Cài Song Song (`5` bản vá tùy chọn)
- **Đổi tên gói ứng dụng** (cài song song độc lập ví dụ `com.instagram.barcelona.zaxor`), **Đổi tên ứng dụng**, **Biểu tượng tùy chỉnh**, **Nâng mã phiên bản (`2147483647`) chống Google Play tự ghi đè**, và **Ẩn khỏi bảng chia sẻ Android**.

### G. Tiện Ích Tích Hợp Trong Trung Tâm Cài Đặt
- **Hồ sơ nhanh 1 chạm (`Quick profiles` + `Undo`):** Chọn nhanh *Đọc đêm (OLED)*, *Tàng hình bảo mật* hoặc *Tập trung thanh tịnh (Zen)* — tự động lưu ảnh chụp trạng thái trước đó để **Hoàn tác hồ sơ gần nhất** chỉ bằng 1 chạm (tuyệt đối không tự đụng vào Khóa ứng dụng, Lá chắn riêng tư hay Proxy).
- **Tạm dừng toàn bộ (Master Pause) & CrashGuard Safe Mode** (tự chuyển sang an toàn nếu gặp 3 lần sập liên tiếp trong 60 giây đầu).
- **Sao lưu & Khôi phục JSON** (tự động loại trừ dữ liệu nhạy cảm như mã PIN, khóa ứng dụng và mật khẩu proxy).
- **Thống kê lọc & quyền riêng tư cục bộ theo phiên**, **Dọn bộ nhớ đệm đa phương tiện an toàn** (chỉ dọn thư mục cache, chống symlink NIO, giữ nguyên 100% tài khoản đăng nhập), và **Chuyển đổi 12 ngôn ngữ tức thì**.
