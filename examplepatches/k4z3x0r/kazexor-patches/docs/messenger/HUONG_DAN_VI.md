# Messenger X0R — Hướng Dẫn Toàn Tập 100% Tiếng Việt (`161` Bản Vá Non-Root • Wave 3 Ultimate)

Tài liệu tiếng Việt đầy đủ dành cho **Messenger X0R** (`com.facebook.orca` — xác thực toàn diện trên bản `589.0.0.118.98` `arm64-v8a` `nodpi`, `versionCode 347826165`, tương thích cấu trúc tiến tiếp với `588.1.0.66.98` và các bản mới hơn mà **không** hardcode tên lớp `LX/*` hay ID MobileConfig dễ gãy).

- **100% Không Cần Root (Non-Root):** Hoạt động hoàn toàn trong sandbox ứng dụng Android chuẩn (`minSdk 28`, đạt chuẩn AnimalSniffer API 26 với `0` lỗi), không cần Magisk, KernelSU, LSPosed hay quyền root.
- **161 Bản Vá Mô-đun (`124` Mặc định BẬT + `37` Tùy chọn):** Vượt mốc 150+ bản vá của toàn bộ hệ sinh thái Morphe/ReVanced Messenger (`HushMessenger` 145 bản vá, `De-Vanced`, `Prophet1218`, `rushiforai`, `quang-patches`, `FacebookGoodies`) kết hợp bộ Quicksnap/View Once độc quyền và **44 điểm gia cố từ 2 vòng phản biện mã nguồn & DEX xuất ra độc lập**.
- **Trung Tâm Điều Khiển Hoạt Ảnh Cao Cấp v3 (`Obsidian Aurora Glass`):** Giao diện tối giản kính mờ cao cấp với hiệu ứng bung/đóng lò xo mượt mà, viên thuốc đếm trực tiếp `đang bật`, thanh lọc nhanh theo danh mục, thẻ nhóm đóng/mở mềm mại (`Accordion`), **3 cấu hình nhanh 1 chạm** (`👻 Tàng hình tối đa`, `⚡ Siêu mượt 120Hz`, `🧹 Siêu gọn gàng`), **Kho Quản Lý Wave 3 tương tác** (Đoạn chat ẩn, Liên hệ đặc biệt, Hẹn giờ gửi tin, Tìm tin đã lưu ngoại tuyến), công tắc phát sáng phản hồi rung (`Haptics`), và **0.0% CPU khi đứng yên**.
- **100% Tiếng Việt Thuần & Song Ngữ Tức Thì (`Tiếng Việt` / `English` / `Tự động`):** Đã kiểm toán thực tế **299 chuỗi Tiếng Việt trên máy Non-Root Android 12 & 241 chuỗi trên Android 15 với `0` chữ tiếng Anh lọt khe**, hỗ trợ chọn sẵn tiếng Việt khi vá (`-e "Settings menu" -O defaultLanguage=vi`).

---

## 1. Cách Mở Trung Tâm Điều Khiển `Messenger X0R`

1. **Trong Cài đặt Messenger:** Mở ảnh đại diện → Cài đặt → chạm nút nổi xanh **`⚙ Messenger X0R • Cài đặt nâng cao`** góc dưới phải.
2. **Nút nổi nhanh trên màn hình Đoạn chat:** Chạm viên thuốc **`⚙ X0R`** nhỏ gọn ở góc trên phải (có thể bật/tắt trực tiếp trong cài đặt).
3. **Trong Menu hoặc nhấn giữ chữ Messenger:** Nhờ bản vá Wave 3 *Mở cài đặt từ Menu & nhấn giữ biểu trưng*, bạn có thể mở trực tiếp từ mục Menu hoặc nhấn giữ tiêu đề trang chủ.
4. **Lối tắt màn hình chính & Deep Link:** Nhấn giữ biểu tượng Messenger → **`Cài đặt Messenger X0R`**, hoặc mở `zaxor-messenger://settings` (hoạt động cả khi ứng dụng đang tắt hoàn toàn).

---

## 2. Những Tinh Hoa Đỉnh Cao Trong Bản Wave 3 Ultimate (`161` Bản Vá)

### Giao Diện Điều Khiển Cao Cấp Hoạt Ảnh Mượt Mà (Control Hub v3)
- **Chuyển động lò xo 60–120fps (`PathInterpolator`):** Hiệu ứng trượt + phóng nhẹ khi mở/đóng hộp thoại, chuyển mượt khi lọc danh mục, bật/tắt nhóm thẻ (Accordion) xoay mũi tên mềm, nháy sáng hàng công tắc khi gạt và phản hồi rung nhẹ từng chạm.
- **3 Cấu Hình Nhanh 1 Chạm:** `👻 Tàng hình tối đa` (bật trọn bộ ẩn Đã xem/Đang gõ/Online/Story/Quicksnap/Chống thu hồi/Khung viền Đã xem), `⚡ Siêu mượt 120Hz` (ép 120Hz + Trượt ngang + Làm mờ GPU + AMOLED + Thanh nổi + Vuốt đổi tab), và `🧹 Siêu gọn gàng` (chặn sạch quảng cáo, Meta AI, gợi ý, đo đạc).
- **Kho Quản Lý Wave 3 Tương Tác:** Mở ngay trong màn hình chính của `Messenger X0R` để hiện lại Đoạn chat đang ẩn, xem nhật ký Trực tuyến/Đang gõ của Liên hệ đặc biệt, hủy Tin nhắn hẹn giờ đang chờ, hoặc mở trình Tìm kiếm tin nhắn đã lưu ngoại tuyến.

### Bộ Tính Năng Wave 3 Mở Rộng Toàn Diện (+65 Bản Vá Mới & Tách Mô-đun Chi Tiết)
- **Nền tảng & Hệ sinh thái (`10` bản vá):** Nhân bản ứng dụng độc lập (`Clone install` đổi tên gói, quyền chữ ký & tài nguyên để cài 2 Messenger cùng lúc), hỗ trợ `GmsCore / microG` cho máy không có Google Play Services, Giả lập nguồn cài đặt Google Play (`Spoof install source`), Đọc & trả lời tin nhắn qua **Android Auto**, và Mở cài đặt từ Menu/nhấn giữ tiêu đề.
- **Cuộc gọi, Yên lặng & Quyền riêng tư nâng cao (`30` bản vá):** Ghi âm cuộc gọi chất lượng cao WAV/M4A không cần root, Phụ đề trực tiếp cuộc gọi trên máy (Android 13+ on-device SpeechRecognizer), **Chế độ Yên lặng** (hẹn giờ 15p/1h/2h/8h hoặc tự động mỗi đêm 23h–7h, vẫn cho phép Liên hệ đặc biệt gọi tới), **Theo dõi Liên hệ đặc biệt** (báo trực tuyến/ngoại tuyến/đang gõ), Nút **Đánh dấu đã đọc thủ công** ngay trong chat, **Đánh dấu viền tin chưa báo Đã xem & tin đã thu hồi** trên Litho 589, và Khôi phục nút Xóa liên hệ.
- **Công cụ Hộp thư & Trò chuyện Chuyên Sâu (`22` bản vá):** Ẩn đoạn chat tùy chọn, Ẩn đoạn chat cộng đồng đã tham gia, Ghim thêm tới 20 đoạn chat cục bộ, Thanh Tin nhắn đã ghim trong chat E2EE, Chọn tất cả đoạn chat khi chọn nhiều, Nhảy về tin nhắn đầu tiên hoặc chọn theo ngày, **Tìm kiếm tin nhắn đã lưu ngoại tuyến** (tiến trình riêng `:zaxorsearch`), **Hẹn giờ gửi tin nhắn** (`AlarmManager` + `RemoteInput`), Thu hồi nhiều tin nhắn một lúc, Tùy biến ẩn mục menu đoạn chat / menu trang cá nhân / thanh hành động tin nhắn, và Giữ thao tác chạm trong khung xem trước chat.
- **Ảnh, Video & Bộ Quicksnap Độc Quyền (`18` bản vá):** Chọn ảnh bằng ứng dụng Thư viện gốc điện thoại, Chụp ảnh bằng ứng dụng Camera gốc (HDR/Night), Đăng ảnh từ thư viện vào **Quicksnap / Instants** (tự cắt giữa & chuẩn xoay EXIF), **Đặt chữ chú thích lên trên ảnh**, Phát trực tiếp liên kết YouTube/TikTok/Vimeo/Streamable trong khung nổi, Nút Lưu tin nhắn thoại trong menu tin nhắn, Đổi âm báo tin nhắn mới + Bộ Quicksnap Xem lại / Lưu không root / Chọn tất cả 1 chạm.
- **Giao diện Cao Cấp (`27` bản vá):** **Chủ đề động Material You (Monet)** đổi màu theo hình nền Android 12+, **Thanh điều hướng nổi dạng viên thuốc gốc**, Tự động ẩn thanh điều hướng khi cuộn (không ảnh hưởng nút Quay lại), Thanh điều hướng mờ xuyên thấu (30–85%), **Vuốt ngang chuyển đổi giữa các tab**, Tùy chỉnh biểu tượng tab, Thanh trên/dưới trong suốt kiểu iOS, Ảnh đại diện bo góc vuông, Hàng Tin thu gọn (`75%`/`85%`/`100%`), Dùng phông chữ riêng, và Làm mờ nút thanh trên/dưới tối giản.

---

## 3. Danh Sách Đầy Đủ `161` Bản Vá (`160` Tính Năng + `Trung tâm Cài đặt`)

### 0. Trung Tâm Điều Khiển Cốt Lõi (`1` bản vá)
1. **Trung tâm Cài đặt `Messenger X0R` (`Settings menu`)** (`Mặc định BẬT`) — Giao diện Obsidian Aurora Glass 100% Tiếng Việt / English (`-O defaultLanguage=vi`), hoạt ảnh lò xo 120Hz, 3 cấu hình nhanh 1 chạm, lọc danh mục, thẻ Accordion, Kho Quản Lý Wave 3, Tìm kiếm không dấu, Tạm dừng toàn bộ, CrashGuard, Nhật ký tin nhắn và Sao lưu/Khôi phục JSON v1.

### 1. Nền tảng & Tương thích (`10` bản vá)
2. **Cài song song với ứng dụng Meta** (`Mặc định BẬT` • Khởi động lại) — Đổi tên quyền chữ ký trùng lặp để cài mượt cùng Facebook và Instagram.
3. **Khôi phục tin cậy bản ký lại** (`Mặc định BẬT` • Khởi động lại) — Sửa lỗi màn hình trắng, thông báo đẩy FBNS và mở liên kết Threads/Instagram trên bản APK đã ký lại.
4. **Bỏ qua đăng nhập Passkey** (`Tùy chọn` • Bật/tắt tức thì) — Tắt lời nhắc Passkey khi đăng nhập để tránh vòng lặp xác thực trên bản APK ký lại, chuyển sang duyệt thiết bị hoặc mật khẩu.
5. **Giữ thông báo bật lên của đoạn chat** (`Mặc định BẬT` • Bật/tắt tức thì) — Ngăn Messenger tự hạ mức ưu tiên kênh thông báo tin nhắn xuống im lặng và tự nâng lại nếu chưa bị chỉnh thủ công.
6. **Giữ bản sao đổi tên gói chạy ổn định** (`Mặc định BẬT` • Khởi động lại) — Sửa đường dẫn bộ nhớ sao lưu mã hóa, tệp đính kèm TAM và nhà cung cấp đẩy để bản sao đổi gói ứng dụng không bị treo.
7. **Nhân bản cài dưới tên gói khác** (`Tùy chọn` • Khởi động lại) — Cài bản Messenger thứ hai song song với bản gốc dưới tên gói riêng và tên ứng dụng riêng.
8. **Hỗ trợ thông báo đẩy qua GmsCore (microG)** (`Tùy chọn` • Khởi động lại) — Chuyển hướng dịch vụ đẩy và đăng nhập của Messenger qua microG / GmsCore thay cho Google Play Services.
9. **Giả lập nguồn cài đặt Google Play** (`Tùy chọn` • Khởi động lại) — Báo nguồn cài đặt là cửa hàng Google Play để tránh cảnh báo hoặc khóa tính năng do cài tệp APK ngoài.
10. **Đọc & trả lời tin nhắn qua Android Auto** (`Mặc định BẬT` • Bật/tắt tức thì) — Bật mở rộng thông báo cho Android Auto để đọc to tin nhắn Messenger và trả lời bằng giọng nói trên xe.
11. **Mở cài đặt từ Menu & nhấn giữ biểu trưng** (`Mặc định BẬT` • Bật/tắt tức thì) — Thêm lối vào Messenger X0R vào mục Menu và cho phép nhấn giữ dòng chữ Messenger đầu hộp thư để mở nhanh cài đặt.

### 2. Quyền riêng tư, Tàng hình & Cuộc gọi (`30` bản vá)
12. **Ẩn trạng thái đã xem** (`Mặc định BẬT` • Bật/tắt tức thì) — Chặn gửi báo đã xem ở cả trò chuyện thường lẫn trò chuyện mã hóa E2EE.
13. **Ẩn trạng thái đã nhận tin** (`Tùy chọn` • Bật/tắt tức thì) — Chặn gửi báo đã nhận tin nhắn an toàn sau khi xả hàng đợi, không tích tụ gói tin.
14. **Ẩn trạng thái đang gõ** (`Mặc định BẬT` • Bật/tắt tức thì) — Chặn báo đang soạn tin ở cả trò chuyện thường lẫn trò chuyện mã hóa E2EE.
15. **Ẩn trạng thái trực tuyến (Vẫn thấy người khác)** (`Tùy chọn` • Bật/tắt tức thì) — Chặn báo trực tuyến chiều gửi đi ở cả 4 kênh nhưng vẫn nhìn thấy chấm xanh của bạn bè.
16. **Xem Tin (Story) ẩn danh** (`Mặc định BẬT` • Bật/tắt tức thì) — Xem Tin mà không gửi lượt đã xem về máy chủ Meta.
17. **Xem lại Quicksnap & Ảnh xem 1 lần** (`Mặc định BẬT` • Bật/tắt tức thì) — Chặn đánh dấu đã xem và chống hết hạn ở cả Quicksnap lẫn Ảnh/Video xem 1 lần (chat thường & E2EE) để xem lại không giới hạn.
18. **Chống thu hồi tin nhắn** (`Mặc định BẬT` • Bật/tắt tức thì) — Chặn lệnh xóa tin nhắn thu hồi và tự động đánh dấu tin bị gỡ trong Nhật ký tin nhắn.
19. **Nhật ký tin nhắn (Cả chat tắt thông báo)** (`Mặc định BẬT` • Bật/tắt tức thì) — Lưu bản sao cục bộ tin nhắn đến (kể cả cuộc trò chuyện đã tắt chuông) để xem lại trong Messenger X0R.
20. **Cho phép chụp & quay màn hình** (`Mặc định BẬT` • Bật/tắt tức thì) — Gỡ khóa cấm chụp và quay màn hình trên Quicksnap, Ảnh/Video xem 1 lần (cả thường lẫn mã hóa E2EE).
21. **Chặn thông báo khi chụp màn hình** (`Mặc định BẬT` • Bật/tắt tức thì) — Chặn cảm biến chụp/quay màn hình trên Android 14/15 và chặn gửi báo cáo chụp màn hình lên máy chủ Meta.
22. **Khóa riêng tư & ẩn xem trước đa nhiệm** (`Tùy chọn` • Bật/tắt tức thì) — Che nội dung Messenger trong màn hình ứng dụng gần đây để bảo vệ tin nhắn riêng tư.
23. **Chặn mở đoạn chat với Meta AI** (`Tùy chọn` • Bật/tắt tức thì) — Ngăn mở khung trò chuyện riêng với Meta AI và bot AI từ tìm kiếm, liên kết hoặc danh sách đoạn chat.
24. **Chặn quét Wi-Fi, Bluetooth & vị trí xung quanh** (`Mặc định BẬT` • Bật/tắt tức thì) — Tắt bộ hẹn giờ quét Wi-Fi/Bluetooth/vị trí nền và ẩn tên/địa chỉ mạng Wi-Fi đang kết nối (trừ cuộc gọi WebRTC).
25. **Cuộc gọi đến im lặng** (`Tùy chọn` • Bật/tắt tức thì) — Tắt đổ chuông, rung và màn hình cuộc gọi bật đè; cuộc gọi đến vẫn chờ gọn trên thanh thông báo.
26. **Chế độ Yên lặng hẹn giờ** (`Tùy chọn` • Bật/tắt tức thì) — Tạm tắt chuông tin nhắn và cuộc gọi trong 15 phút, 1 giờ, 2 giờ, 8 giờ hoặc theo lịch ban đêm (ngoại trừ Liên hệ đặc biệt).
27. **Ghi âm cuộc gọi thoại & video** (`Tùy chọn` • Khởi động lại) — Thêm nút Ghi âm nổi trong cuộc gọi để lưu cả hai chiều vào thư mục Recordings/Messenger Calls (không cần root).
28. **Phụ đề trực tiếp trong cuộc gọi (Android 13+)** (`Tùy chọn` • Khởi động lại) — Hiển thị phụ đề nhận diện ngay trên máy và hỗ trợ dịch lời đối phương trong cuộc gọi (yêu cầu Android 13 trở lên).
29. **Thông báo cho đoạn chat bị hạn chế** (`Tùy chọn` • Bật/tắt tức thì) — Nhận thông báo tin nhắn từ người trong danh sách hạn chế trong khi họ vẫn không thấy trạng thái trực tuyến hay đã xem.
30. **Ẩn ảnh đại diện trong danh sách Chặn** (`Tùy chọn` • Bật/tắt tức thì) — Ẩn ảnh đại diện của những tài khoản đã chặn trong mục Quyền riêng tư & an toàn, chỉ giữ lại tên và nút bỏ chặn.
31. **Hiện mã khôi phục E2EE 40 ký tự** (`Mặc định BẬT` • Bật/tắt tức thì) — Luôn hiển thị tùy chọn tạo mã khôi phục 40 ký tự trong cài đặt Bộ nhớ tin nhắn mã hóa đầu cuối.
32. **Ẩn tin nhắn chứa từ khóa tùy chọn** (`Tùy chọn` • Bật/tắt tức thì) — Che nội dung tin nhắn chứa từ khóa bạn nhập thành [đã ẩn] và tắt thông báo tương ứng ngay trên máy.
33. **Hỏi xác nhận trước khi nhắn người lạ** (`Tùy chọn` • Bật/tắt tức thì) — Giữ lại lần bấm Gửi đầu tiên trong đoạn chat 1-1 với người chưa kết bạn; bấm lại trong 5 giây mới gửi đi.
34. **Ẩn nút gọi thoại & video** (`Tùy chọn` • Bật/tắt tức thì) — Gỡ bỏ nút gọi thoại và gọi video trên thanh tiêu đề đoạn chat, chat doanh nghiệp và màn tạo tin mới để tránh bấm nhầm.
35. **Hỏi xác nhận trước khi gọi** (`Tùy chọn` • Bật/tắt tức thì) — Hiện hộp thoại xác nhận trước khi đổ chuông mỗi khi bấm nút gọi thoại hoặc gọi video.
36. **Đánh dấu đã đọc chỉ trên máy này** (`Mặc định BẬT` • Bật/tắt tức thì) — Bấm Đánh dấu đã đọc ngoài danh sách chat chỉ xóa in đậm và số chưa đọc trên máy mà không gửi báo Đã xem lên máy chủ.
37. **Tự đánh dấu đã đọc cục bộ khi mở chat** (`Mặc định BẬT` • Bật/tắt tức thì) — Tự động đánh dấu đoạn chat đã đọc ngay trên máy (xóa chữ in đậm và giảm số chưa đọc) khi mở xem mà không gửi báo Đã xem lên máy chủ.
38. **Nút dấu tích xanh đánh dấu đã đọc cục bộ** (`Mặc định BẬT` • Bật/tắt tức thì) — Thêm nút dấu tích xanh nổi trong đoạn chat: bấm để đánh dấu đã đọc cục bộ không gửi Đã xem, hoặc nhấn giữ để xác nhận gửi Đã xem lên máy chủ.
39. **Theo dõi Liên hệ đặc biệt** (`Tùy chọn` • Bật/tắt tức thì) — Thêm mục Theo dõi người này khi nhấn giữ đoạn chat 1-1 để ghi lại lịch sử trực tuyến, đang gõ và cho phép xuyên Chế độ Yên lặng.
40. **Khôi phục nút Xóa liên hệ (không cần chặn)** (`Mặc định BẬT` • Bật/tắt tức thì) — Hiện lại tùy chọn Xóa liên hệ cho người chưa kết bạn để gỡ khỏi danh bạ Messenger mà không cần chặn.
41. **Huy hiệu tin chưa báo Đã xem & tin đã gỡ** (`Tùy chọn` • Bật/tắt tức thì) — Hiển thị ký hiệu nhỏ gọn cạnh bong bóng tin nhắn đến khi bạn chưa gửi báo Đã xem lên máy chủ hoặc tin bị thu hồi.

### 3. Chặn Quảng cáo & Meta AI (`11` bản vá)
42. **Chặn quảng cáo trong hộp thư** (`Mặc định BẬT` • Bật/tắt tức thì) — Lọc sạch các dòng quảng cáo tài trợ hiển thị ngay trong danh sách cuộc trò chuyện.
43. **Gỡ toàn diện Meta AI** (`Mặc định BẬT` • Khởi động lại) — Ẩn nút nổi AI, mục AI/MUSE, nút thanh công cụ, gợi ý @Meta AI và toàn bộ cờ cấu hình Meta AI.
44. **Ẩn tóm tắt tin chưa đọc bằng AI** (`Mặc định BẬT` • Bật/tắt tức thì) — Ẩn nút 'Tóm tắt tin nhắn chưa đọc' của Meta AI trong khung trò chuyện.
45. **Ẩn công cụ nhãn dán AI** (`Mặc định BẬT` • Khởi động lại) — Ẩn mục tạo nhãn dán bằng AI và hàng gợi ý AI trong khay nhãn dán.
46. **Ẩn bảng khuyến mãi trong hộp thư** (`Mặc định BẬT` • Khởi động lại) — Chặn các bảng quảng bá nhanh hiển thị ngay trên danh sách đoạn chat.
47. **Ẩn bảng khuyến mãi trong khung chat** (`Mặc định BẬT` • Khởi động lại) — Chặn các biểu ngữ quảng bá chen ngang bên trong cuộc trò chuyện.
48. **Ẩn thẻ gợi ý sự kiện trong chat** (`Mặc định BẬT` • Khởi động lại) — Ẩn các thẻ mời tạo hoặc quảng bá sự kiện xuất hiện trong khung trò chuyện.
49. **Ẩn biểu ngữ quảng cáo trong chat doanh nghiệp** (`Mặc định BẬT` • Khởi động lại) — Ẩn biểu ngữ hiển thị bài quảng cáo đầu khung chat khi nhắn tin từ quảng cáo.
50. **Ẩn gợi ý trả lời nhanh doanh nghiệp** (`Mặc định BẬT` • Khởi động lại) — Ẩn các nút gợi ý câu trả lời tự động trong cuộc trò chuyện với trang doanh nghiệp.
51. **Ẩn gợi ý gõ trong chat doanh nghiệp** (`Mặc định BẬT` • Khởi động lại) — Tắt các gợi ý bật lên khi đang gõ tin nhắn trong trò chuyện với doanh nghiệp.
52. **Ẩn bảng mời dùng thử & mẹo Ghi chú** (`Mặc định BẬT` • Khởi động lại) — Chặn thẻ quảng bá tính năng mới và bảng hướng dẫn Ghi chú gây phiền.

### 4. Dọn dẹp Hộp thư & Thanh điều hướng (`28` bản vá)
53. **Ẩn hàng Tin & Ghi chú** (`Tùy chọn` • Khởi động lại) — Ẩn hàng bong bóng Tin và Ghi chú phía trên cùng danh sách đoạn chat và thu gọn khoảng trắng thừa.
54. **Ẩn thanh lọc phụ hộp thư** (`Tùy chọn` • Khởi động lại) — Ẩn các thẻ lọc phụ (Tất cả / Chưa đọc / Nhóm / Kênh) trên đầu hộp thư.
55. **Ẩn gợi ý Những người bạn có thể biết** (`Mặc định BẬT` • Khởi động lại) — Ẩn mục gợi ý kết bạn ở đầu/cuối danh sách chat và trong kết quả tìm kiếm.
56. **Ẩn thẻ lời mời kết bạn trong hộp thư** (`Mặc định BẬT` • Khởi động lại) — Ẩn các thẻ lời mời kết bạn chiếm chỗ trong danh sách trò chuyện (không tự từ chối ai).
57. **Ẩn các nút & lối tắt Facebook** (`Mặc định BẬT` • Khởi động lại) — Ẩn nút nhảy sang Facebook trên thanh công cụ, menu, trang cá nhân và nút chia sẻ Facebook.
58. **Ẩn mục Danh bạ** (`Tùy chọn` • Khởi động lại) — Ẩn mục Danh bạ khỏi thanh điều hướng dưới cùng.
59. **Ẩn mục Thông báo** (`Tùy chọn` • Khởi động lại) — Ẩn mục Thông báo khỏi thanh điều hướng dưới cùng.
60. **Ẩn thư mục Khoảnh khắc** (`Mặc định BẬT` • Khởi động lại) — Ẩn mục Khoảnh khắc khỏi trình đơn điều hướng.
61. **Ẩn chấm thông báo Reels** (`Mặc định BẬT` • Khởi động lại) — Ẩn huy hiệu chấm đỏ thông báo Reels gây phân tâm.
62. **Ẩn mục nhãn dán Avatar** (`Tùy chọn` • Khởi động lại) — Ẩn mục nhãn dán Avatar 3D khỏi khay nhãn dán.
63. **Ẩn nút Tùy chỉnh trong chi tiết chat** (`Tùy chọn` • Khởi động lại) — Gỡ nút Tùy chỉnh khỏi trang chi tiết trò chuyện ở cả chat cá nhân và nhóm.
64. **Ẩn mục Đánh dấu đã đọc khi nhấn giữ** (`Tùy chọn` • Khởi động lại) — Gỡ mục Đánh dấu đã đọc khỏi menu nhấn giữ đoạn chat để tránh bấm nhầm làm báo Đã xem.
65. **Ẩn thẻ gợi ý ảnh vừa chụp** (`Tùy chọn` • Bật/tắt tức thì) — Tắt thẻ gợi ý gửi ảnh chụp màn hình hoặc ảnh vừa chụp hiện phía trên ô soạn tin nhắn.
66. **Ẩn nút nổi + Instants** (`Tùy chọn` • Bật/tắt tức thì) — Ẩn nút dấu cộng trượt ở cạnh phải danh sách đoạn chat và nút Instants dưới bong bóng chat.
67. **Ẩn ô Tạo tin ở đầu hàng Tin** (`Tùy chọn` • Bật/tắt tức thì) — Gỡ bỏ ô Tạo tin ở đầu hàng Tin & Ghi chú phía trên danh sách đoạn chat.
68. **Ẩn trò chơi trong cuộc gọi video** (`Mặc định BẬT` • Bật/tắt tức thì) — Gỡ bỏ mục trò chơi trong menu cuộc gọi video để không ai mở nhầm khi đang gọi.
69. **Ẩn nút Soạn tin nhắn mới** (`Tùy chọn` • Bật/tắt tức thì) — Gỡ nút soạn tin mới trên thanh đầu hộp thư (vẫn bắt đầu trò chuyện bình thường qua ô Tìm kiếm).
70. **Ẩn nút Xem trang cá nhân trong chat trống** (`Tùy chọn` • Bật/tắt tức thì) — Ẩn nút Xem trang cá nhân ở phần mở đầu khi tạo đoạn chat mới.
71. **Ẩn nút Thêm bạn bè trên đầu khung chat** (`Tùy chọn` • Bật/tắt tức thì) — Gỡ nút Thêm bạn bè trên thanh tiêu đề của cuộc trò chuyện với người chưa kết bạn.
72. **Ẩn các đoạn chat đã chọn khỏi hộp thư** (`Tùy chọn` • Bật/tắt tức thì) — Thêm mục Ẩn khỏi danh sách chat khi nhấn giữ đoạn chat; đoạn chat ẩn sẽ không tự hiện lại khi có tin mới.
73. **Ẩn các đoạn chat Cộng đồng đã tham gia** (`Tùy chọn` • Bật/tắt tức thì) — Ẩn nhóm chat cộng đồng khỏi danh sách chat chính (vẫn mở được trong Tìm kiếm và thư mục Cộng đồng).
74. **Ẩn mục Gợi ý trong Tìm kiếm** (`Tùy chọn` • Bật/tắt tức thì) — Ẩn danh sách người được gợi ý trên cùng khi bấm vào ô Tìm kiếm trước lúc gõ.
75. **Ẩn Reels xem gần đây trong Tìm kiếm** (`Tùy chọn` • Bật/tắt tức thì) — Ẩn hàng video Reels bạn vừa xem khỏi màn hình Tìm kiếm.
76. **Ẩn người lạ chưa kết bạn trong Tìm kiếm** (`Tùy chọn` • Bật/tắt tức thì) — Chỉ hiện bạn bè và nhóm của bạn khi gõ Tìm kiếm, lọc bỏ tài khoản người lạ để tránh nhắn nhầm.
77. **Giữ thanh tìm kiếm dạng dài** (`Tùy chọn` • Khởi động lại) — Giữ nguyên thanh tìm kiếm rộng ở đầu danh sách đoạn chat thay vì bị thu gọn thành một biểu tượng nhỏ.
78. **Khôi phục khay Emoji kiểu cũ** (`Tùy chọn` • Khởi động lại) — Tắt giao diện khay biểu tượng cảm xúc thiết kế mới của Meta để giữ lại bố cục cổ điển quen thuộc.
79. **Giữ tìm kiếm trong mục Emoji** (`Tùy chọn` • Bật/tắt tức thì) — Khi gõ tìm biểu tượng trong khay Emoji, khóa luôn ở mục Emoji thay vì tự nhảy sang tìm nhãn dán.
80. **Gom nút Máy ảnh, Ảnh & Mic vào dấu +** (`Tùy chọn` • Bật/tắt tức thì) — Thu gọn các nút Máy ảnh, Thư viện ảnh và Ghi âm vào menu dấu + để khung soạn tin rộng rãi hơn.

### 5. Ảnh, Video, Máy ảnh & Âm thanh (`19` bản vá)
81. **Gửi ảnh chất lượng gốc (Không nén)** (`Mặc định BẬT` • Bật/tắt tức thì) — Giữ nguyên ảnh JPEG độ phân giải gốc (tối đa 20MB, giữ đúng góc xoay) thay vì bị nén mờ.
82. **Gửi video chất lượng gốc** (`Mặc định BẬT` • Bật/tắt tức thì) — Bỏ qua bước nén giảm chất lượng video (trong giới hạn 25MB của Messenger) để giữ nguyên độ nét.
83. **Sửa lỗi không gửi được video (xHE-AAC)** (`Mặc định BẬT` • Bật/tắt tức thì) — Tự động chuyển luồng âm thanh xHE-AAC sang AAC-LC chuẩn Android khi gửi hoặc chia sẻ video.
84. **Sửa lỗi đen màn hình video bong bóng chat** (`Mặc định BẬT` • Bật/tắt tức thì) — Khắc phục tình trạng video bị đen hoặc đứng khung hình khi mở trong bong bóng chat.
85. **Đổi ứng dụng Google Photos khi chọn ảnh** (`Tùy chọn` • Khởi động lại) — Mở bản Google Photos tùy chỉnh thay vì bản gốc khi chọn ảnh từ khay phương tiện.
86. **Sửa lỗi bấm nút Google Photos không mở** (`Mặc định BẬT` • Khởi động lại) — Khắc phục lỗi chặn trình chọn ảnh bên ngoài trên cả khung soạn tin mới và cũ.
87. **Lưu ảnh & video Quicksnap / Xem 1 lần** (`Mặc định BẬT` • Bật/tắt tức thì) — Thêm nút 💾 Lưu nổi (kéo thả được) trên Quicksnap & Xem 1 lần và mở khóa nút Lưu gốc ở chat mã hóa E2EE — lưu thẳng vào thư viện không cần root.
88. **Lưu mọi Tin (Story) của người khác** (`Mặc định BẬT` • Bật/tắt tức thì) — Thêm tùy chọn Lưu vào menu dấu ba chấm (⋮) khi xem Tin ảnh hoặc video của bạn bè để tải thẳng về máy.
89. **Tự động lưu tin nhắn thoại khi phát** (`Tùy chọn` • Bật/tắt tức thì) — Tự động lưu mỗi tin nhắn thoại bạn bấm nghe vào thư mục Recordings/Messenger (chống lưu trùng).
90. **Nút Lưu khi nhấn giữ tin nhắn thoại** (`Mặc định BẬT` • Bật/tắt tức thì) — Thêm tùy chọn Lưu tin nhắn thoại ngay trong menu nhấn giữ tin nhắn thoại để tải riêng từng đoạn.
91. **Bật tùy chọn Xem 1 lần ở mọi đoạn chat** (`Mặc định BẬT` • Bật/tắt tức thì) — Luôn hiển thị nút chuyển Xem 1 lần trong khay chọn ảnh của mọi cuộc trò chuyện, bao gồm cả nhóm chat.
92. **Dán ảnh vào trình chỉnh sửa trước khi gửi** (`Tùy chọn` • Bật/tắt tức thì) — Khi dán ảnh từ bàn phím hoặc bộ nhớ tạm, mở trình chỉnh sửa để xem trước/viết chú thích thay vì gửi thẳng ngay lập tức.
93. **Mở ứng dụng Thư viện ảnh gốc của điện thoại** (`Tùy chọn` • Bật/tắt tức thì) — Bấm nút chọn ảnh trong khung chat sẽ mở ứng dụng Thư viện ảnh của điện thoại thay vì khay ảnh tích hợp.
94. **Đưa ảnh đã chọn từ Thư viện vào ô soạn tin** (`Tùy chọn` • Bật/tắt tức thì) — Khi bật Mở Thư viện ảnh gốc, đưa thẳng ảnh/video vừa chọn vào khung soạn tin thay vì nhảy qua trình sửa toàn màn hình.
95. **Dùng ứng dụng Máy ảnh gốc của điện thoại** (`Tùy chọn` • Bật/tắt tức thì) — Bấm nút Máy ảnh trong khung chat sẽ chụp/quay bằng ứng dụng Máy ảnh gốc sắc nét của điện thoại rồi trả về Messenger.
96. **Gửi Instants (Quicksnap) bằng ảnh có sẵn** (`Tùy chọn` • Bật/tắt tức thì) — Bấm nút chụp trong Instants sẽ mở thư viện ảnh để bạn chọn bất kỳ ảnh nào gửi đi như một Instant mới chụp.
97. **Gửi dòng chữ lên phía trên ảnh/video** (`Tùy chọn` • Bật/tắt tức thì) — Khi vừa gõ chữ vừa đính kèm ảnh/video, tự động gửi dòng chữ đi trước để hiện phía trên ảnh thay vì bên dưới.
98. **Tự chọn tệp âm thanh trò chuyện riêng** (`Tùy chọn` • Bật/tắt tức thì) — Thay âm thanh gửi tin, đã gửi và thông báo trong ứng dụng bằng tệp âm thanh riêng trên máy bất cứ lúc nào.
99. **Đổi âm báo tin nhắn mới (khi vá)** (`Tùy chọn` • Khởi động lại) — Thay âm báo tin nhắn mới mặc định của Messenger bằng tệp .ogg/.mp3/.m4a/.wav riêng ngay lúc vá.

### 6. Trò chuyện, Công cụ & Trình đơn (`24` bản vá)
100. **Mở liên kết bằng trình duyệt ngoài** (`Mặc định BẬT` • Bật/tắt tức thì) — Luôn mở liên kết web bằng trình duyệt mặc định của máy thay vì trình duyệt tích hợp trong Messenger.
101. **Phát video YouTube/TikTok/IG/FB ngay trong chat** (`Tùy chọn` • Bật/tắt tức thì) — Mở video liên kết YouTube, TikTok, Instagram hoặc Facebook trong cửa sổ nổi ngay trên khung chat.
102. **Chặn vuốt lên bật tin nhắn tự hủy** (`Mặc định BẬT` • Bật/tắt tức thì) — Ngăn việc vô tình vuốt mạnh lên trong khung chat làm bật chế độ tin nhắn tự hủy.
103. **Viết Ghi chú dài hơn (Tới 500 ký tự)** (`Mặc định BẬT` • Bật/tắt tức thì) — Mở rộng giới hạn 60 ký tự mặc định của Ghi chú lên 120 / 250 / 500 ký tự.
104. **Giữ nguyên Tin (Story) khi hết giờ** (`Tùy chọn` • Bật/tắt tức thì) — Không tự động chuyển sang Tin tiếp theo khi hết thanh thời gian; tự chạm hoặc vuốt để chuyển.
105. **Phát âm báo khi đang mở khung chat** (`Tùy chọn` • Bật/tắt tức thì) — Phát âm thanh tin nhắn đến ngay cả khi bạn đang mở sẵn cuộc trò chuyện đó (tôn trọng chế độ im lặng).
106. **Chọn tất cả người nhận Quicksnap (1 chạm)** (`Mặc định BẬT` • Bật/tắt tức thì) — Thêm nút ✓ Chọn tất cả / Bỏ chọn (tự động tải thêm trang) trong màn hình chọn bạn bè & tạo danh sách gửi Quicksnap.
107. **Hiện trạng thái đang nhập ngoài danh sách chat** (`Mặc định BẬT` • Khởi động lại) — Bật hiển thị chữ đang nhập ngay trên dòng tin cuối ở danh sách đoạn chat mà không cần bấm mở khung chat.
108. **Xem trước đoạn chat khi nhấn giữ** (`Mặc định BẬT` • Khởi động lại) — Bật khung xem trước khi nhấn giữ đoạn chat để đọc trộm mà không gửi báo Đã xem.
109. **Mở rộng khung xem trước đoạn chat (65% + cuộn)** (`Mặc định BẬT` • Bật/tắt tức thì) — Tăng chiều cao khung xem trước lên 65% màn hình và cho phép vuốt cuộn đọc lại các tin phía trên.
110. **Giữ thao tác chạm bên trong khung xem trước** (`Tùy chọn` • Bật/tắt tức thì) — Chạm vào khung xem trước sẽ không tự mở đoạn chat mà gửi thao tác trực tiếp vào khung xem trước (thêm mục Mở đoạn chat bên dưới).
111. **Chữ đậm & chữ nghiêng trong khung chat** (`Mặc định BẬT` • Bật/tắt tức thì) — Thêm nút Đậm và Nghiêng vào thanh công cụ khi bôi đen chữ đang soạn (dùng ký tự Unicode hiển thị trên mọi thiết bị).
112. **Tự động trả lời tin nhắn (hỗ trợ cả E2EE)** (`Tùy chọn` • Bật/tắt tức thì) — Tự động hồi âm khi nhận tin nhắn khớp từ khóa hoặc mọi tin mới qua phản hồi thông báo (chống vòng lặp & giới hạn tần suất).
113. **Ẩn mục Tin của bạn khi chia sẻ từ ứng dụng khác** (`Tùy chọn` • Bật/tắt tức thì) — Gỡ mục Tin của bạn khỏi bảng chia sẻ của điện thoại và danh sách Gửi tới để tránh đăng nhầm lên Tin.
114. **Ghim không giới hạn đoạn chat lên đầu** (`Mặc định BẬT` • Bật/tắt tức thì) — Mở rộng giới hạn ghim đoạn chat và lưu thêm các đoạn chat ghim ngay trên máy (tới 20 đoạn chat).
115. **Thanh tin nhắn đã ghim trong chat mã hóa E2EE** (`Mặc định BẬT` • Bật/tắt tức thì) — Hiển thị thanh tin nhắn ghim mới nhất ngay dưới tên cuộc trò chuyện E2EE, chạm để nhảy thẳng tới tin đó.
116. **Chọn tất cả đoạn chat (khi xóa/lưu trữ hàng loạt)** (`Mặc định BẬT` • Bật/tắt tức thì) — Thêm nút Chọn tất cả bên cạnh Xóa và Lưu trữ khi bật chế độ chọn nhiều đoạn chat trong hộp thư.
117. **Nhảy tới tin nhắn đầu tiên hoặc chọn ngày** (`Mặc định BẬT` • Bật/tắt tức thì) — Nhấn giữ tên đoạn chat ở đầu khung trò chuyện để nhảy nhanh tới tin đầu tiên hoặc một ngày bất kỳ.
118. **Tìm kiếm trong bộ nhớ tin nhắn lưu cục bộ** (`Mặc định BẬT` • Bật/tắt tức thì) — Thêm nút tìm trực tiếp trong cơ sở dữ liệu tin nhắn đã lưu trên máy cho các đoạn chat cũ.
119. **Hẹn giờ gửi tin nhắn (hỗ trợ cả E2EE)** (`Mặc định BẬT` • Bật/tắt tức thì) — Thêm mục Hẹn giờ gửi tin khi nhấn giữ đoạn chat — chọn ngày giờ và tin nhắn sẽ tự động gửi đi đúng hẹn.
120. **Thu hồi hàng loạt nhiều tin nhắn cùng lúc** (`Mặc định BẬT` • Bật/tắt tức thì) — Thêm nút Chọn thêm vào hộp thoại Thu hồi để tích chọn và gỡ hàng loạt tin nhắn bạn đã gửi.
121. **Tùy chỉnh & sắp xếp menu nhấn giữ tin nhắn** (`Tùy chọn` • Bật/tắt tức thì) — Sắp xếp lại thứ tự và ẩn các hành động không dùng trong menu nhấn giữ tin nhắn (riêng cho tin gửi đi và tin nhận).
122. **Ẩn mục tùy chọn trong menu nhấn giữ đoạn chat** (`Tùy chọn` • Bật/tắt tức thì) — Cho phép ẩn các mục thừa trong menu khi nhấn giữ một đoạn chat ngoài hộp thư.
123. **Ẩn mục tùy chọn khi chạm ảnh đại diện trong chat** (`Tùy chọn` • Bật/tắt tức thì) — Cho phép ẩn các mục thừa trong hộp thoại khi bấm vào ảnh đại diện của ai đó trong khung chat.

### 7. Giao diện, Chủ đề & Hiệu ứng (`31` bản vá)
124. **Giao diện đen tuyền AMOLED (Tiết kiệm pin)** (`Tùy chọn` • Bật/tắt tức thì) — Phủ nền đen tuyệt đối #000000 ở Chế độ tối ngay tầng cửa sổ, không gây nóng máy hay hao CPU.
125. **Giao diện động Material You (theo hình nền)** (`Tùy chọn` • Khởi động lại) — Nhuộm Chế độ tối Messenger theo bảng màu hình nền động Android 12+ (hoặc bảng màu chọn sẵn trên Android 11).
126. **Thanh điều hướng kính mờ nổi (X0R)** (`Tùy chọn` • Bật/tắt tức thì) — Biến thanh điều hướng đáy thành thanh nổi bo tròn hiệu ứng kính mờ bán trong suốt và tự khôi phục khi tắt.
127. **Thanh điều hướng nổi gốc của Messenger** (`Tùy chọn` • Khởi động lại) — Bật thanh điều hướng dạng viên thuốc nổi phía trên danh sách trò chuyện.
128. **Thanh điều hướng nổi trong suốt** (`Tùy chọn` • Bật/tắt tức thì) — Chỉnh độ trong suốt của thanh điều hướng nổi để thấy đoạn chat cuộn mượt bên dưới.
129. **Tự ẩn thanh điều hướng khi cuộn xuống** (`Tùy chọn` • Khởi động lại) — Tự động trượt ẩn thanh điều hướng dưới cùng khi cuộn danh sách chat xuống và hiện lại khi cuộn lên.
130. **Vuốt ngang để chuyển mục thanh điều hướng** (`Tùy chọn` • Khởi động lại) — Vuốt trái/phải ngay trên màn hình hộp thư để chuyển nhanh giữa các mục ở thanh điều hướng dưới.
131. **Biểu tượng thanh điều hướng nét mảnh tùy chỉnh** (`Tùy chọn` • Khởi động lại) — Chuyển các biểu tượng thanh điều hướng dưới sang phong cách nét mảnh tối giản hoặc dùng ảnh riêng của bạn.
132. **Thanh trên & ô soạn tin kính mờ trong suốt** (`Tùy chọn` • Bật/tắt tức thì) — Làm thanh tiêu đề và ô soạn tin trong khung chat trở nên trong suốt làm mờ như iOS với tin nhắn cuộn phía sau.
133. **Bật Bong bóng chat & Chia đôi màn hình** (`Mặc định BẬT` • Khởi động lại) — Chọn chế độ Bong bóng chat, Bong bóng Android hoặc Mặc định gốc, đồng thời bật đầy đủ chia đôi màn hình.
134. **Giữ màn hình luôn sáng trong Messenger** (`Tùy chọn` • Bật/tắt tức thì) — Ngăn màn hình tự tắt khi đang đọc tin nhắn dài hoặc theo dõi cuộc trò chuyện.
135. **Đổi tên hiển thị ứng dụng** (`Tùy chọn` • Khởi động lại) — Tùy chỉnh tên hiển thị của Messenger trên màn hình chính khi vá.
136. **Ẩn mục Tin ở thanh điều hướng dưới** (`Tùy chọn` • Khởi động lại) — Gỡ bỏ mục Tin khỏi thanh điều hướng dưới cùng.
137. **Hiện mục Menu trên thanh điều hướng dưới** (`Tùy chọn` • Khởi động lại) — Khôi phục mục Menu ngay trên thanh điều hướng đáy cho các tài khoản bị đổi sang thanh trượt bên.
138. **Hiện mục Danh bạ trên thanh điều hướng dưới** (`Tùy chọn` • Khởi động lại) — Đưa mục Danh bạ trở lại thanh điều hướng đáy ngay sau mục Đoạn chat.
139. **Hiện mục Cài đặt trên thanh điều hướng dưới** (`Tùy chọn` • Khởi động lại) — Đặt mục Cài đặt tài khoản ở cuối thanh điều hướng đáy để mở chỉ với 1 chạm.
140. **Hiện mục Instants giữa thanh điều hướng** (`Tùy chọn` • Khởi động lại) — Đưa mục Instants vào vị trí chính giữa thanh điều hướng dưới cùng.
141. **Ẩn chữ dưới biểu tượng thanh điều hướng** (`Tùy chọn` • Khởi động lại) — Gỡ dòng chữ mô tả dưới thanh điều hướng dưới, chỉ giữ biểu tượng gọn gàng (vẫn giữ trợ năng đọc màn hình).
142. **Ẩn chấm đỏ & số đếm trên thanh điều hướng** (`Tùy chọn` • Khởi động lại) — Ẩn chấm đỏ và số đếm trên thanh điều hướng, nút Facebook và biểu tượng ứng dụng trên Vivo. Vẫn giữ thông báo tin nhắn.
143. **Dùng bộ Emoji gốc của điện thoại** (`Tùy chọn` • Khởi động lại) — Hiển thị biểu tượng cảm xúc theo bộ phông Emoji của hệ thống thay vì bộ Emoji của Meta (giữ nguyên biểu tượng Thích).
144. **Dùng phông chữ hệ thống hoặc tệp .ttf/.otf riêng** (`Tùy chọn` • Khởi động lại) — Hiển thị văn bản Messenger theo phông chữ của điện thoại hoặc tệp phông .ttf/.otf bạn chọn (giữ nguyên Emoji).
145. **Cho phép xoay ngang màn hình** (`Tùy chọn` • Khởi động lại) — Mở khóa xoay ngang theo cài đặt tự động xoay của máy để gõ phím rộng và xem ảnh/video thoải mái hơn.
146. **Tùy chỉnh tần số quét màn hình (60/90/120Hz)** (`Tùy chọn` • Bật/tắt tức thì) — Yêu cầu màn hình chạy đúng tần số quét đã chọn (60Hz, 90Hz, 120Hz hoặc Tối đa) khi mở Messenger.
147. **Làm mờ nền phía sau menu (Android 12+)** (`Tùy chọn` • Bật/tắt tức thì) — Tạo hiệu ứng làm mờ kính kiểu iPhone phía sau menu nhấn giữ tin nhắn, đoạn chat và các hộp thoại nổi.
148. **Hiệu ứng trượt ngang khi mở/đóng đoạn chat** (`Tùy chọn` • Bật/tắt tức thì) — Tạo chuyển động trượt ngang mượt mà kiểu iOS mỗi khi mở đoạn chat hoặc vuốt quay về danh sách.
149. **Viền vòng Tin mảnh gọn** (`Tùy chọn` • Bật/tắt tức thì) — Thu mảnh đường viền màu quanh ảnh đại diện có Tin theo độ dày tùy chọn (tự ẩn luôn khi tắt hàng Tin).
150. **Ảnh đại diện hình vuông / bo góc** (`Tùy chọn` • Khởi động lại) — Đổi ảnh đại diện và viền Tin từ hình tròn sang hình vuông hoặc hình vuông bo góc mềm mại.
151. **Thu nhỏ hàng Tin & Ghi chú đầu hộp thư** (`Tùy chọn` • Bật/tắt tức thì) — Thu gọn tỷ lệ hàng bong bóng Tin và Ghi chú phía trên danh sách chat để hiển thị nhiều người hơn.
152. **Làm mờ / tàng hình các nút tùy chọn** (`Tùy chọn` • Bật/tắt tức thì) — Làm mờ hoặc ẩn hình ảnh của các nút bạn chọn trong khi vẫn giữ nguyên vùng chạm bình thường.
153. **Tùy chỉnh tiêu đề Trang chủ** (`Tùy chọn` • Bật/tắt tức thì) — Thay dòng chữ biểu trưng Messenger ở đầu danh sách đoạn chat bằng tên hoặc dòng chữ riêng của bạn.
154. **Đổi biểu tượng ứng dụng tối giản** (`Tùy chọn` • Khởi động lại) — Đổi biểu tượng Messenger trên màn hình chính sang kiểu trắng trên nền đen hoặc đen trên nền trắng ngay khi vá.

### 8. Chặn Theo dõi & Hệ thống (`7` bản vá)
155. **Chặn tải lên dữ liệu phân tích hành vi** (`Mặc định BẬT` • Bật/tắt tức thì) — Chặn toàn bộ dịch vụ nền tải lên thống kê sử dụng, lịch trình Google Play và bộ xả XAnalytics (giải phóng wakelock an toàn).
156. **Chặn gửi mã định danh quảng cáo** (`Mặc định BẬT` • Bật/tắt tức thì) — Ngăn tiến trình đọc mã quảng cáo của điện thoại và đồng bộ trạng thái theo dõi quảng cáo về máy chủ Meta.
157. **Chặn ghi nhận hiển thị hộp thư & nhấn quảng cáo** (`Mặc định BẬT` • Bật/tắt tức thì) — Chặn ghi nhận vùng hộp thư đang xem (inbox2_vr) và chặn gửi sự kiện khi nhấn vào liên kết quảng cáo.
158. **Chặn đo thời gian dừng mắt trên màn hình** (`Mặc định BẬT` • Bật/tắt tức thì) — Chặn báo cáo đo thời gian bạn nhìn từng mục trên màn hình và thứ tự tương tác gửi về Meta.
159. **Chặn đo đạc kết nối trực tiếp MQTT** (`Mặc định BẬT` • Bật/tắt tức thì) — Thay các gói báo cáo sức khỏe MQTT và nhật ký đẩy thử nghiệm bằng gói ping thuần siêu nhẹ.
160. **Chặn quét danh sách ứng dụng & đồng bộ mã thiết bị** (`Mặc định BẬT` • Bật/tắt tức thì) — Chặn Messenger quét các ứng dụng Meta khác trên máy và chặn phát sóng chia sẻ mã thiết bị PhoneID.
161. **Chống Google Play tự cập nhật ghi đè** (`Tùy chọn` • Khởi động lại) — Nâng mã phiên bản lên mức tối đa để chặn Google Play ghi đè (giữ nguyên mã gốc khi ứng dụng tự đọc để tránh lỗi).
