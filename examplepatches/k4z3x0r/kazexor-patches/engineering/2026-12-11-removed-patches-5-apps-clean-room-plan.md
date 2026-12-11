# Kế Hoạch Tổng Kiểm Toán 104 Bản Vá Đã Gỡ & Lộ Trình Nghiên Cứu Phát Triển Lại Clean-Room (5 Apps)

- **Ngày lập:** `2026-12-11`
- **Nhánh mục tiêu:** `dev` (`k4z3x0r/kazexor-patches`)
- **Phạm vi:** Toàn bộ **5 ứng dụng hiện tại** (`Google Maps`, `Google Photos`, `Zalo`, `Locket Widget`, `Netflix`)
- **Tiêu chuẩn bắt buộc:** Tuân thủ tuyệt đối 40 điều khoản Hiến pháp [`AGENTS.md`](../AGENTS.md) — **100% Clean-Room (`modified_by = 0`, zero copy upstream)**, **Zero Hardcoded Obfuscation**, **Zero Dead Hub Controls**, **Smart Recommended Defaults**, và **Rule 35 (Security & Policy Invariants)**.

---

## 1. Tổng Quan Số Liệu & Phân Tầng Khả Thi

Tổng cộng đã có **104 đầu mục bản vá** bị gỡ bỏ trên cả 5 ứng dụng qua 4 đợt dọn dẹp chính (`f6c50063`, `cffadd13`, `cd327dcd`, và đợt Google Maps Clean-Room Purge hiện tại trên `working tree`):

| App | Tổng bản vá đã gỡ | 🟢 Tầng 1 (Tự đúc Clean-Room ngay) | 🟡 Tầng 2 (Clean-Room cần Stock APK thật) | ✅ Đã có bản Clean-Room mới | 🔴 Tầng 3 (Khóa cứng Rule 35 — KHÔNG làm lại) |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **Google Maps** | **59** | 12 | 46 | 0 | 1 |
| **Google Photos** | **26** *(gồm 3 cặp trùng lặp)* | 19 | 7 | 0 | 0 |
| **Zalo** | **5** | 1 | 1 | 1 | 2 |
| **Locket Widget** | **9** | 1 | 0 | 0 | 8 |
| **Netflix** | **5** | 3 | 0 | 0 | 2 |
| **TỔNG CỘNG** | **104** | **36** | **54** | **1** | **13** |

- **🟢 Tầng 1 — Tự thiết kế & code Clean-Room được ngay:** Hoạt động qua Android SDK công khai (`ActivityLifecycleCallbacks`, `AudioAttributes`, `DynamicsProcessing`, `MediaSession`, `AppWidgetHost`, `SQLite`/JSON, `SensorManager`, `Window`, `Manifest`/`Resources`), không cần phụ thuộc bytecode rối của app gốc và **không dính `Modified by`**.
- **🟡 Tầng 2 — Tự nghiên cứu & đúc Clean-Room cần Stock APK thật:** Phải can thiệp vào logic/UI nội bộ của app đích (lọc quảng cáo protobuf, chỉnh giao diện navigation, mở khóa cờ nội bộ, sửa giới hạn offline...). Để đảm bảo 100% Clean-Room & Rule 15, cần file **Stock APK chính chủ trên máy** để tự phân tích cấu trúc, viết `structural fingerprint` mới (cấm hardcoded `LX/*`), và kiểm chứng bằng `morphe-cli --validate`.
- **✅ Đã có bản Clean-Room mới:** Bản vá đã được viết lại sạch theo ngoại lệ được Chủ dự án phê duyệt.
- **🔴 Tầng 3 — Cấm làm lại (Rule 35):** Đụng ranh giới cấm của `AGENTS.md` (mở khóa gói trả phí/Gold, bypass DRM/Widevine/`FLAG_SECURE`/chụp màn hình, bypass SSL pinning, bypass reCAPTCHA, bypass tin nhắn tự hủy/View-Once, xóa watermark) và đã bị khóa bằng `forbidden-token` trong unit test.

---

## 2. Danh Sách Chi Tiết Toàn Bộ 104 Bản Vá Đã Gỡ & Miêu Tả Chức Năng

### APP 1: Google Maps — 59 Bản Vá Đã Gỡ Hoàn Toàn (Đợt Clean-Room Purge Hiện Tại)

#### 1A. Tài khoản, GMS, MicroG, Quảng cáo & Mạng (14 bản vá)

| # | Tên bản vá đã gỡ | Bản vá đó làm được gì | Phân tầng & Hướng Clean-Room |
| :---: | :--- | :--- | :--- |
| 1 | **Bypass Play Services checks** | Vượt qua kiểm tra chữ ký & trạng thái Google Play Services để Maps đã ký lại (hoặc máy không có GMS) vẫn tải được bản đồ, tìm kiếm, dẫn đường bằng Cronet mặc định của Android và không bị crash hay hiện trang báo chưa chứng nhận Play Protect. | 🟡 **Tầng 2** — Cần Stock APK Maps để viết structural hook sạch cho lớp kiểm tra GMS/Cronet fallback. |
| 2 | **Device certification fix** | Bỏ qua màn hình khóa máy chưa chứng nhận Google (`UncertifiedDeviceActivity`), giúp Maps chạy bình thường trên ROM tùy biến, máy nội địa Trung Quốc hoặc đầu màn hình Android ô tô. | 🟡 **Tầng 2** — Cần Stock APK Maps để định vị activity/gate kiểm tra chứng nhận theo cấu trúc (không hardcoded tên lớp). |
| 3 | **Add original microG support** | Cho phép đăng nhập Google thông qua original microG trên các ROM hỗ trợ `signature spoofing`, giữ nguyên package gốc `com.google.android.apps.maps`. | 🟢 **Tầng 1** — Tự viết Clean-Room manifest/metadata bridge tương tự `Maps X0R GmsCore / MicroG-RE Compatibility Bridge` (opt-in, xung đột loại trừ với MicroG-RE). |
| 4 | **Location provider toggle** | Cho phép chọn nguồn định vị trực tiếp trong cài đặt: Android GPS/Network gốc, microG-RE, hoặc Google Play Services Fused; giữ provider Wi-Fi/trạm phát sóng hoạt động trong nhà để vị trí không bị đứng yên. | 🟡 **Tầng 2** — Cần Stock APK Maps để hook bộ chọn FusedLocationProvider bên trong Maps (kết hợp lớp bọc `LocationManager` chuẩn). |
| 5 | **Account sheet cleanup** | Xóa nhãn thừa `"More from this app"` trong bảng tài khoản (Account Sheet) và giữ bảng này không tự đóng khi quay lại từ Settings/Customization hoặc bấm `"Your profile"`. | 🟡 **Tầng 2** — Cần Stock APK Maps để chỉnh sạch luồng đóng mở Account Sheet. |
| 6 | **Remove sign-in prompts** | Ẩn các bảng mời đăng nhập Google: màn hình khởi động `"Make it your map"`, thẻ `"Tired of typing?"` ở ô tìm kiếm, và nút `"Sign in"` trên bảng tài khoản. | 🟡 **Tầng 2** — Cần Stock APK Maps để ẩn các card/promo mời đăng nhập qua structural UI hook. |
| 7 | **Trim account menu** | Ẩn các dòng không dùng được khi chạy bản không đăng nhập (Your Timeline, Location sharing, Your data in Maps, Help & feedback) trong bảng tài khoản. | 🟡 **Tầng 2** — Cần Stock APK Maps để lọc danh mục row động theo trạng thái MicroG. |
| 8 | **Hide ads and clutter** | Ẩn ghim quảng cáo trên bản đồ/lộ trình và kết quả tìm kiếm `"Sponsored"`, ẩn tóm tắt AI Gemini (`"Know before you go"`), ẩn hàng gợi ý doanh nghiệp dưới địa chỉ, ẩn feed Explore và các tab Explore / Contribute / You (bật tắt từng mục). | 🟡 **Tầng 2** — **Ưu tiên cao khi có Stock APK**: tự nghiên cứu cấu trúc protobuf/UI card để lọc quảng cáo & clutter bằng Clean-Room hook. |
| 9 | **Hide Ask Maps & Gemini search promos** | Tắt các banner mời dùng tính năng AI `"Ask Maps"` và gợi ý tìm kiếm AI tạo sinh bên trong Google Maps. | 🟡 **Tầng 2** — Cần Stock APK Maps để cấu trúc hóa hook cho cổng `gen_ai_search_opt_in`. |
| 10 | **Hide screenshot share sheet** | Ngăn Maps tự bật bảng chia sẻ nội bộ mỗi khi người dùng chụp ảnh màn hình, giúp tính năng chụp cuộn (`scrolling screenshot`) của hệ điều hành Android hoạt động bình thường. | 🟡 **Tầng 2** — Cần Stock APK Maps để chặn listener phát hiện chụp màn hình phục vụ share sheet (chỉ chặn popup share, không phá bảo mật). |
| 11 | **Remove permissions** | Cắt 11 quyền nhạy cảm/không cần thiết khỏi `AndroidManifest.xml` (vị trí nền, nhận diện hoạt động, danh bạ, mic, camera, tốc độ xe, `AD_ID`, push...) khi dùng bản không đăng nhập. *(Bản mới mới chỉ cắt nhóm `AD_ID`.)* | 🟢 **Tầng 1** — Tự làm sạch 100% bằng thao tác `AndroidManifest.xml` tùy chọn theo profile quyền (opt-in từng nhóm quyền để không làm hỏng tìm kiếm giọng nói/MicroG). |
| 12 | **Remove telemetry** | Chuyển hướng check-in Firebase Installations/Play compliance về host rỗng, chặn ping đo đạc quảng cáo (ad impression/click), tắt thư viện logging/survey/federated-learning. | 🟡 **Tầng 2** — Manifest service deregistration làm được ở Tầng 1; chặn sâu ping telemetry bên trong DEX cần Stock APK để viết structural hook sạch. |
| 13 | **Proxy** | Định tuyến toàn bộ lưu lượng HTTP và tải dữ liệu bản đồ Cronet qua một HTTP proxy do người dùng cấu hình (ví dụ Orbot `127.0.0.1:8118` để đi qua Tor) theo cơ chế fail-closed (proxy ngắt là không rò kết nối trực tiếp). | 🟢 **Tầng 1 (Java HTTP)** / 🟡 **Tầng 2 (Cronet native)** — Phần Java `ProxySelector` / OkHttp tự xây Clean-Room ngay; phần ép Cronet engine fail-closed cần Stock APK. |
| 14 | **Review counts in navigation search** | Hiển thị số lượng đánh giá (review count) ngay bên cạnh điểm sao khi tìm kiếm địa điểm trong lúc đang dẫn đường. | 🟡 **Tầng 2** — Cần Stock APK Maps để móc formatter dòng kết quả tìm kiếm khi đang dẫn đường. |

#### 1B. Android Auto, Ô Tô Điện (EV/BYD) & Tính Năng Mở Rộng (10 bản vá)

| # | Tên bản vá đã gỡ | Bản vá đó làm được gì | Phân tầng & Hướng Clean-Room |
| :---: | :--- | :--- | :--- |
| 15 | **Native navigation for any Android Auto host** | Chiếu giao diện dẫn đường ô tô gốc của Google Maps lên mọi Android Auto host tương thích (Google AA, DriveDeck, Gearslip, MyCar, Flywheel, BetterAuto, AARE) với bản đồ, thẻ rẽ, ETA, tìm kiếm và bàn phím đầy đủ. | 🟡 **Tầng 2** — Dự án lớn; nếu làm lại phải tự xây mới 100% Clean-Room `CarAppService` projection bridge + kiểm chứng trên Stock APK và đầu xe/emulator DHU. |
| 16 | **Android Auto options** | Thêm tùy chỉnh trực tiếp cho màn hình Android Auto: bật bản đồ vệ tinh trên xe, tự khôi phục bản đồ vệ tinh khi mở máy, và giữ biểu tượng xe 3D (`navatar`) trên màn hình xe. | 🟡 **Tầng 2** — Cần Stock APK Maps để resolve các preference key của Android Auto theo cấu trúc. |
| 17 | **Android Auto travel modes & crash guard** | Mở khóa dẫn đường xe máy/hai bánh (`two-wheeler`) và mọi chế độ di chuyển trên Android Auto, thêm nút mặc định chọn xe máy, và chống crash `SecurityException` ở `CarConnectionHandler` trên bản ký lại. | 🟡 **Tầng 2** — Cần Stock APK Maps để viết Clean-Room structural hook cho car mode & exception guard. |
| 18 | **Android Auto template-only app** | Tùy chọn khai báo Maps thuần túy là ứng dụng dẫn đường dạng template cho Android Auto (gỡ bỏ intent-filter chiếu cũ) để khắc phục lỗi một số đầu xe nhận nhầm thành app nhắn tin. | 🟢 **Tầng 1** — Thuần chỉnh sửa `AndroidManifest.xml` (`service` / `intent-filter` của Android Auto, opt-in). |
| 19 | **Find Hub people on Android Auto** | Hiển thị vị trí bạn bè/người thân chia sẻ vị trí (`Find Hub`) bằng ghim ảnh đại diện độ phân giải cao ngay trên màn hình bản đồ Android Auto. | 🟡 **Tầng 2** — Cần Stock APK Maps + tài khoản MicroG-RE để tự phát triển bridge hiển thị ghim Find Hub. |
| 20 | **BYD EV battery & range on navigation card** | Gắn thông tin % pin xe điện BYD và quãng đường còn lại trực tiếp (đọc từ `byd-open-remote`) lên dòng trạng thái của thẻ dẫn đường trên điện thoại và Android Auto. | 🟡 **Tầng 2** — Kén phần cứng BYD; cần Stock APK để gắn chuỗi vào nav card (nếu chỉ hiện trên `MapsLiveHud` thì làm Tầng 1 được). |
| 21 | **BYD dead-reckoning motion sensors** | Trên đầu màn hình BYD DiLink 3 thiếu con quay hồi chuyển chưa hiệu chuẩn, bắc cầu cảm biến IMU `smi230` của xe vào bộ nội suy quán tính (`dead-reckoning`) của Maps giúp đi hầm/mất GPS mượt hơn. | 🟡 **Tầng 2** — Đặc thù phần cứng BYD DiLink 3; cần Stock APK + thiết bị BYD để kiểm chứng thực tế. |
| 22 | **EV arrival battery icon** | Vẽ mức pin ước tính khi tới đích (`BatteryOnArrivalInfo`) thành biểu tượng viên pin nằm ngang đổi màu trực quan (xanh lá >=50%, vàng cam 20–49%, đỏ <20%) có ghi số % bên trong. | 🟡 **Tầng 2** — Cần Stock APK Maps để vẽ lại drawable/span trên dòng ETA xe điện. |
| 23 | **Ditto 3D navigation vehicle** | Thêm nhân vật 3D Ditto có chuyển động vào mục chọn xe dẫn đường 3D trong Maps (tải gói model về một lần ở lần mở đầu). | 🟡 **Tầng 2** — Tính năng giải trí phụ, phụ thuộc asset 3D bên thứ ba (không khuyến nghị ưu tiên để tránh bản quyền hình ảnh Pokémon). |
| 24 | **Pokémon GO auto-catcher stats** | Hiển thị thẻ nổi nhỏ gọn trên bản đồ thống kê số lượng bắt được, quay PokéStop và chạy mất của thiết bị tự bắt Pokémon GO thông qua quyền đọc thông báo Android. | 🟢 **Tầng 1** — Làm thuần bằng `NotificationListenerService` + overlay `DecorView` nếu thực sự muốn giữ (ưu tiên rất thấp). |

#### 1C. Camera Phạt Nguội, Radar Tốc Độ & Cảnh Báo Bên Thứ Ba (6 bản vá)

| # | Tên bản vá đã gỡ | Bản vá đó làm được gì | Phân tầng & Hướng Clean-Room |
| :---: | :--- | :--- | :--- |
| 25 | **Speed cameras** | Tải dữ liệu camera bắn tốc độ cố định và camera đèn đỏ từ OpenStreetMap (bán kính tùy chọn 25–175 km), cắm ghim lên bản đồ và phát thông báo + chuông khi sắp tới gần. | 🟢 **Tầng 1 (HUD/Alert)** / 🟡 **Tầng 2 (Map Pin)** — Tự viết 100% Clean-Room **Offline/OSM Speed Camera Engine** (Overpass/JSON cục bộ + tính khoảng cách/hướng đi + cảnh báo ngay trên `MapsLiveHud` không cần copy `nl.johninnl`). |
| 26 | **Speeding chime** | Phát âm thanh cảnh báo kiểu Waze khi xe vượt quá giới hạn tốc độ trong lúc dẫn đường (mặc định Maps chỉ đổi màu đỏ đồng hồ tốc độ mà không kêu). | 🟢 **Tầng 1** — Tự thiết kế Clean-Room kết hợp nguồn giới hạn tốc độ từ VietMap Widget / OSM Camera Engine / Personal Speed Limit (`ToneGenerator` / `SoundPool` tùy chọn âm). |
| 27 | **Live mobile speed cameras (Blitzer.de)** | Tích hợp dữ liệu trạm bắn tốc độ di động trực tuyến từ Blitzer.de/Atudo vào lớp cảnh báo camera và âm báo của Maps. | 🟢 **Tầng 1 (Optional Provider)** — Thiết kế kiến trúc **Plugin Alert Provider** sạch để người dùng tự cấu hình nguồn dữ liệu hợp lệ (không hardcode code `v1rtu0s`), ở VN ưu tiên OSM + VietMap Live hơn Blitzer.de. |
| 28 | **Flock cameras** | Hiển thị vị trí các camera đọc biển số (Flock / ALPR từ bản đồ cộng đồng OpenStreetMap/DeFlock) và phát chuông cảnh báo khi đi gần. | 🟢 **Tầng 1** — Dùng chung kiến trúc Clean-Room OSM Camera Engine của #25 với bộ lọc tag OSM (`surveillance:type=ALPR`). |
| 29 | **Avoid Flock cameras** | Tự động tính đường vòng tránh camera Flock qua máy chủ định tuyến BRouter (OpenStreetMap) rồi yêu cầu Maps dẫn đường theo điểm trung gian đó (tự bỏ qua nếu đường vòng dài hơn 50%). | 🟡 **Tầng 2** — Phần gọi BRouter làm ở Tầng 1 được, nhưng chèn waypoint ép Maps vẽ lại route cần Stock APK (chủ yếu hữu ích ở Mỹ). |
| 30 | **Receive alerts from a third-party application** | Nhận cảnh báo giao thông, tốc độ, giới hạn tốc độ và khu vực đo tốc độ trung bình từ app ngoài (De-Waze, Flitsmeister, Waze share feed) để hiện ghim, thẻ xe, chuông và giọng đọc. | 🟢 **Tầng 1** — Thiết kế Clean-Room **Unified Road-Alert Receiver Interface** (Broadcast / AppWidgetHost / Notification bridge chuẩn Android, không phụ thuộc code `JohnInNL`). |

#### 1D. Dẫn Đường, Giọng Nói & Điều Khiển Nhạc (13 bản vá)

| # | Tên bản vá đã gỡ | Bản vá đó làm được gì | Phân tầng & Hướng Clean-Room |
| :---: | :--- | :--- | :--- |
| 31 | **Zoom controls in navigation** | Thêm các nút phóng to (`+`), thu nhỏ (`−`) và đưa camera về vị trí xe trong lúc đang dẫn đường mà vẫn giữ chế độ camera tự bám theo xe. | 🟡 **Tầng 2** — Cần Stock APK Maps để hook bộ điều khiển camera dẫn đường (`NavigationCamera`). |
| 32 | **Elevate right navigation buttons** | Đẩy cụm nút bên phải màn hình dẫn đường dọc (Tìm kiếm, Âm thanh, Báo cáo, Nhạc) lên cao hơn theo số `dp` tùy chỉnh để không bị bảng nhạc hay thanh dưới che khuất. | 🟡 **Tầng 2** — Cần Stock APK Maps để chỉnh margin/layout của container nút phải khi dẫn đường. |
| 33 | **Show all map icons while navigating** | Giữ nguyên các biểu tượng địa điểm (cây xăng, quán ăn, cửa hàng) và ghim cá nhân (Nhà, Cơ quan, Địa điểm đã lưu, Find Hub) hiển thị rõ ngay cả khi đang chạy dẫn đường. | 🟡 **Tầng 2** — Cần Stock APK Maps để mở cờ lọc POI trong chế độ navigation. |
| 34 | **Navigation vehicle in all travel modes** | Hiển thị biểu tượng xe 3D tự chọn cả khi dẫn đường đi bộ, xe đạp, xe máy, taxi hoặc phương tiện công cộng thay vì chỉ hiện mũi tên xanh đơn điệu. | 🟡 **Tầng 2** — Cần Stock APK Maps để móc lớp chọn icon navatar theo `TravelMode`. |
| 35 | **Unlock 3D buildings in navigation** | Mở khóa lớp hiển thị tòa nhà 3D khi đang dẫn đường và hiện nút bật tắt trong cài đặt Navigation ngay cả khi máy chủ khóa theo vùng. | 🟡 **Tầng 2** — Cần Stock APK Maps để cấu trúc hóa override cờ `three_dimensional_buildings`. |
| 36 | **Unlock speed limits setting** | Ngăn Maps ẩn tùy chọn hiển thị giới hạn tốc độ gốc trong cài đặt Navigation ở các khu vực bị hạn chế hoặc máy không có GMS. | 🟡 **Tầng 2** — Cần Stock APK Maps để cấu trúc hóa override cờ `speed_limits_ever_shown`. |
| 37 | **Unlock speed-cam full audio & alert options** | Mở khóa menu `Navigation Alert Options` gốc của Maps và bật đọc đầy đủ cảnh báo camera bắn tốc độ bất kể giới hạn khu vực từ máy chủ. | 🟡 **Tầng 2** — Cần Stock APK Maps để cấu trúc hóa override cờ `navigation_alert_options_setting`. |
| 38 | **Use the system voice for navigation** | Dùng bộ đọc giọng nói hệ thống của điện thoại (Sherpa-ONNX, Samsung TTS, DriveDeck...) để đọc chỉ dẫn đường thay vì bị ép dùng Google TTS. | 🟡 **Tầng 2** — Cần Stock APK Maps để chuyển luồng tổng hợp giọng nói dẫn đường sang `android.speech.tts.TextToSpeech` hệ thống. |
| 39 | **ElevenLabs voice for navigation** | Đọc chỉ đường bằng giọng AI của ElevenLabs (tích hợp khung nhập API key, chọn giọng và model trong app; tự động lùi về System TTS / giọng Google khi mất mạng hoặc chưa cấu hình). | 🟡 **Tầng 2** — Phụ thuộc cùng router giọng nói với #38 (cần Stock APK); có thể mở rộng thành Clean-Room Custom HTTP TTS Provider nếu cần. |
| 40 | **Any media app** | Hiển thị tất cả ứng dụng nghe nhạc/podcast hỗ trợ Android Auto (như Poweramp...) trong mục `Default media app` của Navigation Settings, kể cả ở vùng bị Google tắt điều khiển nhạc. | 🟡 **Tầng 2** — Cần Stock APK Maps để bỏ bộ lọc danh sách package media player nội bộ. |
| 41 | **Allow Morphe YouTube Music mini player** | Chuyển hướng trình phát nhạc thu nhỏ YouTube Music tích hợp trong Maps sang bản YouTube Music đã mod (`Morphe` / `ReVanced` / `RVX`) với `<queries>` khoanh vùng chặt chẽ. | 🟡 **Tầng 2** — Manifest `<queries>` làm Tầng 1 được; đổi đích package YTM trong DEX cần kiểm chứng chuỗi/method trên Stock APK Maps. |
| 42 | **Media panel can be closed** | Giữ nút mở/đóng bảng nhạc luôn nổi lên trên thanh điều khiển để có thể gập gọn lại dễ dàng và cho phép cuộn ngang danh sách ứng dụng nhạc. | 🟡 **Tầng 2** — Cần Stock APK Maps để điều chỉnh thứ tự view/layout của media panel. |
| 43 | **Follow playing media** | Hiển thị bài nhạc đang phát ngay cả với các app không cho phép kết nối trực tiếp với Maps (như Pocket Casts, TIDAL...) bằng cách đọc qua `NotificationListenerService`. | 🟢 **Tầng 1** — Tự thiết kế **Clean-Room Floating Compact Media Strip** gắn vào `MapsLiveHud` dùng chuẩn `MediaSessionManager` / `NotificationListenerService` (chạy với MỌI app nhạc: Spotify, YT Music mod, Zing MP3, Poweramp, TIDAL). |

#### 1E. Giao Diện, Theme, Hình Khối, Vùng Bản Đồ & Branding Cũ (11 bản vá)

| # | Tên bản vá đã gỡ | Bản vá đó làm được gì | Phân tầng & Hướng Clean-Room |
| :---: | :--- | :--- | :--- |
| 44 | **Black theme** | Giao diện đen tuyền chuẩn AMOLED (`#000000`): khóa chế độ tối, remapping tài nguyên màu, drawable fill và màu vẽ thời gian thực để mọi menu, thẻ chỉ đường không còn màu xám. | 🟡 **Tầng 2** — Phần màu XML resource làm Tầng 1 được, nhưng phủ sạch bề mặt nền đen draw-time (`Paint`/navigation cards) cần Stock APK để viết Clean-Room resource + theme mapper. |
| 45 | **Light map** | Giữ nền bản đồ ở chế độ sáng trong khi các thanh menu và giao diện xung quanh vẫn để chế độ tối/AMOLED. | 🟡 **Tầng 2** — Cần Stock APK Maps để tách cấu hình theme canvas bản đồ khỏi theme giao diện chính. |
| 46 | **Power saving mode** | Mang chế độ siêu tiết kiệm pin khi lái xe độc quyền của dòng Pixel lên mọi điện thoại Android: màn hình đen tối giản chỉ hiện hướng rẽ kế tiếp + đồng hồ tốc độ, tự chuyển khi rảnh tay, giảm FPS và tiết kiệm pin OLED tối đa. | 🟢 **Tầng 1 (Clean-Room Cockpit Mode)** / 🟡 **Tầng 2 (Native Pixel Mode)** — Tự thiết kế **KazeXor OLED Driving Power-Saver Activity** 100% Clean-Room (nền `#000000`, đọc hướng rẽ từ Notification dẫn đường + tốc độ GPS + giảm refresh rate xuống 30/60Hz). |
| 47 | **Rectangle shapes** | Vuông hóa các góc bo tròn trên toàn bộ giao diện Maps, kể cả hai nút tròn nổi khi đang dẫn đường. | 🟡 **Tầng 2** — Cần Stock APK Maps để kiểm kê chính xác các dimen/corner radius & shape drawable của bản Maps đích. |
| 48 | **Map region** | Thêm mục chọn quốc gia/khu vực trong cài đặt để thay đổi cách hiển thị tên địa danh và đường biên giới trên bản đồ. | 🟢 **Tầng 1 (Locale/Region Override)** / 🟡 **Tầng 2 (Internal Carrier/MCC Override)** — Ghi đè `Locale` / `TelephonyManager.getNetworkCountryIso` chuẩn SDK có thể làm Clean-Room ngay. |
| 49 | **Always show map scale bar** | Giữ thanh thước tỷ lệ khoảng cách (`ScalebarView`) luôn hiển thị cố định trên màn hình bản đồ thay vì tự mờ biến mất sau khi thả tay zoom. | 🟡 **Tầng 2** — Cần Stock APK Maps để chặn hiệu ứng fade-out của `ScalebarView`. |
| 50 | **Disable video autoplay in places** | Chặn video tự động phát khi mở trang chi tiết địa điểm để tiết kiệm dữ liệu di động 4G/5G và pin. | 🟡 **Tầng 2** — Cần Stock APK Maps để hook bộ giải mã `video_autoplay_preference`. |
| 51 | **Hide Live View AR button** | Ẩn nút máy ảnh AR Live View / Lens trên thanh tìm kiếm để giao diện bản đồ gọn gàng hơn. | 🟡 **Tầng 2** — Cần Stock APK Maps để ẩn ViewModel/nút Live View theo cấu trúc. |
| 52 | **Hide map watermark** | Ẩn logo chữ Google mờ nổi trên nền bản đồ. | 🔴 **Tầng 3 — KHÔNG LÀM LẠI** *(Rule 35 cấm watermark bypass)*. |
| 53 | **Blue pin** | Đổi toàn bộ logo ghim trong ứng dụng và biểu tượng đầu ô tìm kiếm sang ghim phẳng màu xanh Chromium. | 🟢 **Tầng 1 (Không cần khôi phục nguyên bản)** — Đã thay bằng 6 bộ **Vector Adaptive Icon tự vẽ** (`Maps X0R Custom App Name & Vector Adaptive Icon Studio`); có thể bổ sung thêm 1 theme màu xanh Chromium tự vẽ. |
| 54 | **Legacy icon** | Khôi phục biểu tượng ghim phẳng đa sắc kiểu cũ của Google Maps trước năm 2025 làm icon launcher và màn hình chờ. | 🟢 **Tầng 1 (Thay bằng Vector tự thiết kế)** — Cấm dùng PNG gốc của Google/bên thứ ba; đã thay thế sạch bằng 6 Vector Icon độc quyền KazeXor. |

#### 1F. Bản Đồ Ngoại Tuyến & Địa Điểm Đã Lưu Cục Bộ (5 bản vá)

| # | Tên bản vá đã gỡ | Bản vá đó làm được gì | Phân tầng & Hướng Clean-Room |
| :---: | :--- | :--- | :--- |
| 55 | **Better offline maps** | Nâng cấp trình chọn vùng tải bản đồ ngoại tuyến: cho phép phóng nhỏ chọn vùng rộng vượt giới hạn Google, kéo tự do 4 cạnh/4 góc khung chọn, tự chia nhỏ vùng lớn thành nhiều gói tải có báo tổng dung lượng thật, và vẽ sẵn các vùng đã tải lên bản đồ. | 🟡 **Tầng 2** — **Tính năng cực kỳ giá trị**; cần Stock APK Maps để tự nghiên cứu & viết lại bộ chọn khung tải Clean-Room không copy code `Bearinmind`. |
| 56 | **Allow offline maps over mobile data** | Vượt qua khóa chỉ cho phép tải/cập nhật bản đồ ngoại tuyến qua Wi-Fi, cho phép tải trực tiếp bằng mạng 4G/5G. | 🟡 **Tầng 2** — Cần Stock APK Maps để override cờ `offline_download_wifi_only` sạch sẽ. |
| 57 | **Offline saved places** | Lưu địa điểm hoàn toàn cục bộ trên máy không cần tài khoản Google: tạo danh sách (Muốn đến, Yêu thích, Ghi chú...), nhập/xuất file backup, `KML`, toàn bộ `Google Takeout .zip`, kèm lịch sử di chuyển cục bộ (`Local Timeline`) xuất ra file `GPX`. | 🟢 **Tầng 1** — **Ưu tiên số 1 cho Maps Clean-Room!** Tự xây kho **KazeXor Local Places & Timeline Engine** (`SQLite`/JSON nội bộ + import/export `KML`/`GPX`/`GeoJSON`/Takeout `.zip` + mở dẫn đường 1 chạm qua `geo:` ngay trong Hub & Floating Pill — 100% không cần mổ APK). |
| 58 | **Home and Work shortcuts** | Thêm hai nút tắt 1 chạm **Nhà (Home)** và **Cơ quan (Work)** để mở dẫn đường tức thì lấy tọa độ từ kho Địa điểm đã lưu cục bộ. | 🟢 **Tầng 1** — Tích hợp trực tiếp thành 2 chip 1 chạm trên **Floating Pill / Live HUD / Hub** lấy tọa độ từ #57 (100% Clean-Room). |
| 59 | **Label search suggestions** | Khi gõ tìm kiếm, hiển thị gợi ý tức thì các địa điểm cục bộ (Nhà, Cơ quan, nhãn tùy chỉnh, ghi chú, lịch sử gần đây) hỗ trợ tìm không phân biệt dấu tiếng Việt 100% trên thiết bị. | 🟢 **Tầng 1** — Tích hợp thanh tìm kiếm tức thì không dấu tiếng Việt (`Normalizer.Form.NFD`) ngay trong **KazeXor Local Places Hub / Quick Search Overlay** (muốn chèn thẳng vào ô search gốc của Maps thì bổ sung thêm hook Tầng 2 sau). |

---

### APP 2: Google Photos — 26 Bản Vá Đã Gỡ (`21` từ `cd327dcd` + `5` từ `cffadd13`)

*(Ghi chú: Có **3 cặp trùng chức năng** giữa `cffadd13` và `cd327dcd`: #60↔#81, #61↔#75, #63↔#71 — khi khôi phục Clean-Room chỉ gộp thành 1 module duy nhất cho mỗi cặp.)*

#### 2A. 5 Bản Vá Gỡ Ở `cffadd13` (Clean-Room Dedup)

| # | Tên bản vá đã gỡ | Bản vá đó làm được gì | Phân tầng & Hướng Clean-Room |
| :---: | :--- | :--- | :--- |
| 60 | **Pre-share EXIF & GPS privacy audit badge** *(trùng #81)* | Quét file ảnh JPEG phát hiện tọa độ GPS, thông tin máy ảnh EXIF, XMP và ảnh động (motion trailer) đang nhúng sẵn, hiện huy hiệu cảnh báo quyền riêng tư ngay trên trình xem ảnh toàn màn hình trước khi chia sẻ. | 🟢 **Tầng 1** — Gộp chung với #81 thành 1 module **EXIF/GPS Auditor & Lossless Scrubber** siêu gọn. |
| 61 | **Offline photo journal & album notes** *(trùng #75)* | Kho ghi chú nhật ký ảnh & chú thích album 100% ngoại tuyến (tối đa 100 mục, có tìm kiếm và xuất file văn bản thuần) nằm trong Photos X0R, không tải lên đám mây. | 🟢 **Tầng 1** — Gộp chung với #75 thành 1 module duy nhất. |
| 62 | **Night-safe OLED viewer comfort dimmer** | Phủ lớp làm dịu màn hình OLED xuyên chạm (`touch-passthrough`) chỉ áp dụng trên màn hình xem ảnh/video toàn màn hình để đỡ chói mắt ban đêm, tự tắt khi thoát. | 🟢 **Tầng 1** — Tự xây Clean-Room gắn vào `ActivityLifecycleCallbacks` cho Viewer Activity. |
| 63 | **Viewing session eye-rest timer** *(trùng #71)* | Đếm thời gian xem thư viện ảnh cục bộ và hiện nhắc nghỉ mắt nhẹ nhàng sau khoảng thời gian người dùng chọn (15–180 phút). | 🟢 **Tầng 1** — Gộp chung với #71. |
| 64 | **Viewer double-back exit guard** | Chống vuốt lùi nhầm làm thoát trình xem ảnh/video toàn màn hình bằng cách yêu cầu bấm/vuốt Back 2 lần trong vòng 2 giây. | 🟢 **Tầng 1** — Clean-Room `AuroraBackGuard` (API 33–38). |

#### 2B. 21 Bản Vá Bloat Gỡ Ở `cd327dcd` (Prune `55 -> 34`)

| # | Tên bản vá đã gỡ | Bản vá đó làm được gì | Phân tầng & Hướng Clean-Room |
| :---: | :--- | :--- | :--- |
| 65 | **Auto-download AI models** | Tự động kích hoạt mồi tải các model AI trên thiết bị (Gemini Nano, Magic Eraser, MDD editing) để công cụ chỉnh sửa AI chạy luôn không phải chờ Play Store đẩy xuống. | 🟡 **Tầng 2** — Cần Stock APK Photos kiểm chứng cờ MDD hiện tại. |
| 66 | **Custom UI font scale** | Phóng to/thu nhỏ cỡ chữ riêng bên trong Google Photos từ 85% đến 130% mà không làm đổi cỡ chữ toàn hệ thống Android. | 🟢 **Tầng 1** — Clean-Room `ContextThemeWrapper` / `Configuration.fontScale`. |
| 67 | **Exynos video encoder compatibility** | Vá lỗi tương thích bộ mã hóa video `MediaCodec` trên máy chip Samsung Exynos để phát và xuất video mượt hơn mà không cần giả lập gói Google One. | 🟡 **Tầng 2** — Cần Stock APK Photos + xác thực trên thiết bị Exynos. |
| 68 | **Floating tab bar** | Cho phép chuyển đổi kiểu thanh điều hướng nổi (`Stock` / `Compact` / `Minimal`) cả lúc patch lẫn trực tiếp trong Photos X0R. | 🟡 **Tầng 2** — Cần Stock APK Photos để map layout thanh tab mới nhất. |
| 69 | **Google Photos toolkit** | Kích hoạt bộ công cụ Native Media Toolkit, cầu nối WebView Toolkit cục bộ và hàng đợi xuất ảnh hàng loạt hỗ trợ tiếp tục (`resumable Batch Export Queue`) trong Photos X0R. | 🟡 **Tầng 2** — Rà soát đối chiếu với 26 Quick Studios hiện có trong bản 19 flagship suites trước khi khôi phục. |
| 70 | **Grayscale monochrome viewing mode** | Áp dụng lớp lọc đen trắng tăng tốc phần cứng (`ColorMatrix` saturation=0) lên giao diện Photos để kiểm tra ánh sáng/tương phản ảnh hoặc dịu mắt khi xem lâu. | 🟢 **Tầng 1** — Thuần `View.setLayerType(LAYER_TYPE_HARDWARE, paint)` với `ColorMatrix`. |
| 71 | **Gallery session timer & eye-rest guard** *(trùng #63)* | Theo dõi thời gian xem thư viện hàng ngày trên máy và bật nhắc nghỉ mắt 20 giây theo chu kỳ tự chọn, không telemetry. | 🟢 **Tầng 1** — Clean-Room Lifecycle timer + non-blocking banner. |
| 72 | **Headphone disconnect auto-pause** | Lắng nghe sự kiện hệ thống `ACTION_AUDIO_BECOMING_NOISY` (chuẩn API 33+ `RECEIVER_NOT_EXPORTED`) để tự động tạm dừng video ngay khi rút tai nghe/ngắt Bluetooth. | 🟢 **Tầng 1** — Cực gọn & sạch 100% chuẩn Android SDK. |
| 73 | **High-contrast timeline date headers (WCAG AA)** | Tăng độ tương phản cho thanh ngày tháng trên dòng thời gian ảnh đạt chuẩn dễ đọc WCAG AA/AAA với nền pill rõ nét, trả về giao diện gốc khi tắt. | 🟢 **Tầng 1** — Clean-Room ViewTree walker + style backup/restore. |
| 74 | **Low-memory gallery thumbnail trim guard** | Bắt tín hiệu thiếu RAM `ComponentCallbacks2.onTrimMemory` để tự dọn file thumbnail tạm đã hết hạn trong thư mục cache của app mà không đụng ảnh người dùng. | 🟢 **Tầng 1** — Thuần `Application.registerComponentCallbacks`. |
| 75 | **Offline photo & album notes vault** *(trùng #61)* | Kho ghi chú ảnh & hành trình 100% ngoại tuyến có lọc ký tự an toàn (tối đa 100 mục, tìm kiếm, mốc thời gian, xuất JSON & văn bản thuần). | 🟢 **Tầng 1** — Gộp với #61 thành 1 module chuẩn. |
| 76 | **Metered cellular backup reminder** | Phát hiện máy đang chạy mạng di động giới hạn dung lượng (`isActiveNetworkMetered`) khi mở app và hiện nhắc một lần mỗi phiên để tránh sao lưu video ngốn sạch 4G/5G. | 🟢 **Tầng 1** — Thuần `ConnectivityManager`, 0 quyền nhạy cảm. |
| 77 | **Per-app HTTP & SOCKS5 proxy router** | Định tuyến yêu cầu mạng HTTP/HTTPS/SOCKS5 của tầng Java bên trong Photos qua proxy người dùng chỉ định, tự bỏ qua `localhost`, không cần root. | 🟢 **Tầng 1** — Clean-Room `ProxySelector` cài trong `Application.onCreate`. |
| 78 | **Phenotype flag manager** | Mở trình quản lý cờ nội bộ `Phenotype Flag Manager`, cung cấp các gói preset dựng sẵn (`Ultra Pixel`, `Modern UI`, `Editor`) và tự áp cờ khi khởi động. | 🟡 **Tầng 2** — Cần Stock APK Photos để xác thực bảng Phenotype mới nhất. |
| 79 | **Prevent temp cache gallery pollution (`.nomedia`)** | Tự tạo và duy trì file `.nomedia` trong thư mục cache ngoài của Photos X0R để ảnh thumbnail tạm không bị quét nhân bản rác vào ứng dụng Thư viện khác. | 🟢 **Tầng 1** — Siêu nhẹ, thuần `java.io.File` trên app-private external cache. |
| 80 | **Restore Made for You & creation downloads** | Khôi phục mục `Made for You` trong tab Tạo mới và cho phép lưu sản phẩm tạo tự động (Creations / Stories) xuống bộ nhớ máy không cần tải lên đám mây. | 🟡 **Tầng 2** — Cần Stock APK Photos để hook lại đường dẫn Creation/Story. |
| 81 | **Viewer EXIF & display HUD badge** *(trùng #60)* | Hiện huy hiệu góc gọn nhẹ khi xem ảnh toàn màn hình báo tần số quét (Hz) và 1 chạm kiểm tra/xóa sạch không mất chất lượng (`lossless scrub`) GPS/EXIF/XMP/motion trailer trong JPEG. | 🟢 **Tầng 1** — **Đáng khôi phục cao nhất bên Photos** (thuần parser JPEG/EXIF độc lập, 0 upstream). |
| 82 | **Viewer orientation lock** | Khóa hướng xoay màn hình (Dọc / Ngang / Ngang cảm biến) riêng cho trình xem ảnh/video toàn màn hình và tự trả về cài đặt hệ thống khi thoát. | 🟢 **Tầng 1** — Clean-Room `Activity.setRequestedOrientation` qua LifecycleCallbacks. |
| 83 | **Story fonts & Memory carousel** | Tải trước phông chữ Google Sans cho bộ dựng hiệu ứng Skottie và bật giao diện băng chuyền Kỷ niệm (`Memory carousel`) kiểu sổ lưu niệm. | 🟡 **Tầng 2** — Cần Stock APK Photos để móc bộ nạp font/Skottie. |
| 84 | **Thermal & low-battery refresh governor** | Tự động hạ chế độ ép 120Hz về mặc định hệ thống khi máy nóng từ mức Moderate trở lên (API 29+ `PowerManager.ThermalStatus`) hoặc pin không sạc tụt xuống dưới 15%. | 🟢 **Tầng 1** — Thuần `PowerManager` + `ACTION_BATTERY_CHANGED`, rất tốt cho bảo vệ pin/nhiệt. |
| 85 | **Video playback loudness normalizer** | Gắn `LoudnessEnhancer` (+0 đến +800 mB) ở phạm vi phiên phát cho video quay tại nhà có tiếng quá nhỏ mà không sửa file gốc. | 🟢 **Tầng 1** — Thuần Android `android.media.audiofx.LoudnessEnhancer`. |

---

### APP 3: Zalo — 5 Bản Vá Đã Gỡ (`4` từ `f6c50063` + `1` từ `cffadd13`)

| # | Tên bản vá đã gỡ | Đợt gỡ | Bản vá đó làm được gì | Phân tầng & Hướng Clean-Room |
| :---: | :--- | :---: | :--- | :--- |
| 86 | **Keep recalled messages** | `f6c50063` | Giữ lại tin nhắn văn bản và ảnh đã lưu cục bộ khi người gửi thu hồi tin nhắn (bật/tắt trong Zaxor Settings). | ✅ **ĐÃ CÓ BẢN CLEAN-ROOM MỚI** — Được phê duyệt ngoại lệ riêng trong Rule 35 và đã triển khai tại `patches/src/main/kotlin/app/zaxor/patches/zalo/RecalledMessageVaultPatch.kt` (đang chờ commit). |
| 87 | **Voice playback speed memory** | `cffadd13` | Ghi nhớ tốc độ phát tin nhắn thoại ưa thích (`1.25x` / `1.5x` / `2.0x`) qua các phiên mở app thay vì mỗi lần mở lại bị Zalo reset về `1.0x`. | 🟢 **Tầng 1** — Tích hợp lại siêu gọn vào Flagship Suite Audio/Chat của Zalo (100% Clean-Room). |
| 88 | **Chat reaction picker** | `f6c50063` | Cho phép mở bộ chọn biểu cảm (reaction) mở rộng trong khung chat mà không yêu cầu gói đăng ký tương ứng. | 🟡 **Tầng 2 (chỉ làm nếu là UX cục bộ hợp lệ)** — Nếu dính mở khóa gói trả phí (`zCloud`/`zBusiness` entitlement) thì rơi vào 🔴 Tầng 3 Rule 35; chỉ xem xét nếu là thanh chọn emoji/UX cục bộ thuần không vượt paywall. |
| 89 | **Bypass conversation protection** | `f6c50063` | Gỡ chặn chụp ảnh màn hình, quay màn hình, chuyển tiếp, sao chép và lưu media trong các cuộc trò chuyện được bật chế độ bảo vệ. | 🔴 **Tầng 3 — KHÔNG LÀM LẠI** *(Rule 35 cấm vượt `FLAG_SECURE` & chống chụp màn hình)*. |
| 90 | **Keep disappearing messages** | `f6c50063` | Chặn tác vụ hết hạn TTL cục bộ của Zalo để không xóa các tin nhắn tự hủy trên thiết bị. | 🔴 **Tầng 3 — KHÔNG LÀM LẠI** *(Rule 35 cấm vượt tin nhắn tự hủy / View-Once)*. |

---

### APP 4: Locket Widget — 9 Bản Vá Đã Gỡ (`8` từ `f6c50063` + `1` từ `cffadd13`)

| # | Tên bản vá đã gỡ | Đợt gỡ | Bản vá đó làm được gì | Phân tầng & Hướng Clean-Room |
| :---: | :--- | :---: | :--- | :--- |
| 91 | **Live Now-Playing Auto-Sync (YT Music / Spotify)** | `cffadd13` | Tự động đọc bài hát đang phát thực tế từ YouTube Music, ReVanced YT Music, Spotify, SoundCloud, Zing MP3 qua `MediaSession`/Broadcast (không cần root) và điền trực tiếp vào nhãn Now Playing của Locket (`<1 ms`). | 🟢 **Tầng 1** — **Rất đáng khôi phục!** Đúc lại 100% Clean-Room bằng `NotificationListenerService` + `MediaController` chuẩn Android, không trùng lặp và không dính `Modified by`. |
| 92 | **Unlock Gold** | `f6c50063` | Mở khóa tính năng gói trả phí Locket Gold ở phía client (giữ icon app Gold, khung widget và theme máy ảnh). | 🔴 **Tầng 3 — KHÔNG LÀM LẠI** *(Rule 35 cấm mở khóa paid-tier)*. |
| 93 | **Locket Gold ring & badge** | `f6c50063` | Hiển thị vòng đại diện Locket Gold và huy hiệu tim Gold cục bộ ở phía client. | 🔴 **Tầng 3 — KHÔNG LÀM LẠI** *(Rule 35 cấm giả lập entitlement trả phí)*. |
| 94 | **Upload videos from camera roll** | `f6c50063` | Cho phép chọn và đăng tải video có sẵn từ thư viện máy lên Locket (vốn phụ thuộc gói Unlock Gold). | 🔴 **Tầng 3 — KHÔNG LÀM LẠI** *(Rule 35 cấm vượt paywall Gold)*. |
| 95 | **Bypass SSL pinning** | `f6c50063` | Tin cậy chứng chỉ CA người dùng và vô hiệu hóa `OkHttp CertificatePinner` + `HostnameVerifier` để soi HTTPS qua proxy. | 🔴 **Tầng 3 — KHÔNG LÀM LẠI** *(Rule 35 cấm SSL-pinning bypass)*. |
| 96 | **Bypass remaining reCAPTCHA gates** | `f6c50063` | Tắt các cổng xác thực reCAPTCHA Android khi kết bạn, vào nhóm, đổi tên, xuất dữ liệu hoặc đăng ký. | 🔴 **Tầng 3 — KHÔNG LÀM LẠI** *(Rule 35 cấm reCAPTCHA bypass)*. |
| 97 | **Anti-unsend (keep retracted messages)** | `f6c50063` | Giữ tin nhắn DM & nhóm hiển thị ngay cả khi đối phương gỡ tin nhắn, lưu lâu dài qua lần khởi động lại và gắn nhãn `[unsent]`. | 🔴 **Tầng 3 — KHÔNG LÀM LẠI** *(Đã khóa vĩnh viễn bởi `f6c50063` + `forbidden-token guard` trong Locket Sync Test)*. |
| 98 | **Keep deleted Lockets** | `f6c50063` | Ngăn mục Lịch sử xóa các khoảnh khắc (Moments) đã cache khi người gửi xóa bài. | 🔴 **Tầng 3 — KHÔNG LÀM LẠI** *(Đã khóa vĩnh viễn bởi `f6c50063` + `forbidden-token guard`)*. |
| 99 | **Screenshot & recording privacy** | `f6c50063` | Chặn callback phát hiện chụp ảnh màn hình Android 14+, gỡ `FLAG_SECURE` và tắt chụp giao diện lỗi Sentry. | 🔴 **Tầng 3 — KHÔNG LÀM LẠI** *(Rule 35 cấm screenshot-detection bypass)*. |

---

### APP 5: Netflix — 5 Bản Vá Đã Gỡ (`2` từ `f6c50063` + `3` từ `cffadd13`)

| # | Tên bản vá đã gỡ | Đợt gỡ | Bản vá đó làm được gì | Phân tầng & Hướng Clean-Room |
| :---: | :--- | :---: | :--- | :--- |
| 100 | **Binge-watch session timer & eye-break notice** | `cffadd13` | Theo dõi thời gian xem phim liên tục trên `PlayerActivity` hoàn toàn cục bộ và hiện nhắc nghỉ mắt nhẹ nhàng khi hết hạn mức phiên xem, 0 telemetry. | 🟢 **Tầng 1** — Đúc lại 100% Clean-Room qua `ActivityLifecycleCallbacks` + overlay không chặn chạm. |
| 101 | **Night-mode dynamic audio range leveler** | `cffadd13` | Bật bộ cân bằng dải động đa băng tần (`DynamicsProcessing` API 28+) trên phiên `AudioTrack` của trình phát giúp giọng thoại nhỏ rõ hơn và nén tiếng cháy nổ quá lớn khi xem đêm mà không đụng Widevine L1. | 🟢 **Tầng 1** — **Cực kỳ hữu ích cho trải nghiệm xem đêm!** Thuần Android AudioFX API 28+ (`@TargetApi(28)` bọc an toàn cho AnimalSniffer API 26). |
| 102 | **Offline episode timecode & watch-notes vault** | `cffadd13` | Kho lưu mốc thời gian tập phim và ghi chú xem phim 100% ngoại tuyến dưới dạng JSON UTF-8 trên thiết bị, không đồng bộ đám mây. | 🟢 **Tầng 1** — Đúc lại Clean-Room 100% vào Hub Netflix X0R. |
| 103 | **Allow UI screenshots** | `f6c50063` | Gỡ cờ `Window FLAG_SECURE` trên màn hình giao diện Netflix (lưu ý luồng video Widevine L1 vẫn bị phần cứng chặn). | 🔴 **Tầng 3 — KHÔNG LÀM LẠI** *(Rule 35 cấm vượt DRM / `FLAG_SECURE`)*. |
| 104 | **Bypass SSL pinning** | `f6c50063` | Tin cậy CA người dùng và vô hiệu hóa `OkHttp CertificatePinner` / `HostnameVerifier` cho proxy giải mã HTTPS. | 🔴 **Tầng 3 — KHÔNG LÀM LẠI** *(Rule 35 cấm SSL-pinning bypass)*. |

---

## 3. Lộ Trình Thực Thi Clean-Room (5 Giai Đoạn Từ A → Z)

### Phase 0 — Khóa Nền `modified_by = 0` & Dọn Sạch 4 Ổ Tàn Dư Google Maps *(Ưu tiên chạy ngay)*
1. Viết lại sạch 100% `MapsVietmapWidget.java` và `MapsVietmapWidgetReader.java` theo thiết kế Clean-Room độc lập từ Android `AppWidgetHost` SDK để kéo `provenance_attribution_gate.py --strict` về đúng **`modified_by = 0`**.
2. Dọn bỏ **23 cờ chết `*Patched()`** và hằng `KEY_*` mồ côi trong `ZaxorMapsPrefs.java` cùng dòng comment `Lorg/ungoogled/...` ở `ExtensionBridgeVerificationTest.kt`.
3. Đồng bộ lại toàn bộ 7 file tài liệu trong `docs/maps/` và checkpoint `engineering/2026-12-11-google-maps-aurora-v51-revival-checkpoint.md` cho khớp thực tế **16 Maps Suites / 87 Tổng Suites**.

### Phase 1 — Đúc Lại Nhóm 🟢 Tầng 1 Cho Google Maps *(Tăng lực ngay không cần APK)*
Gói gọn thành **3 Flagship Suites Clean-Room mới** (tránh phình danh sách patch, giữ 0/N external collision):
1. **Local Places Vault, Offline Timeline & Home/Work Quick Search** *(gồm #57, #58, #59)*: Kho `SQLite`/JSON nội bộ, nhập/xuất `KML`/`GPX`/Takeout `.zip`, chip Nhà/Cơ quan 1 chạm, tìm không dấu tiếng Việt (`Normalizer.NFD`).
2. **Offline OSM Speed Camera, ALPR & Multi-Source Road Alert Hub** *(gồm #25, #26, #28, #30)*: Bộ nạp dữ liệu camera OSM/cộng đồng VN offline, tính khoảng cách + góc phương vị, chuông báo vượt tốc độ, giao diện nhận cảnh báo mở rộng.
3. **OLED Power-Saving Driving Cockpit, Floating Media Bar & Region/Permissions Suite** *(gồm #46, #43, #48, #11, #13 bản Java, #18, #3 opt-in)*: Màn hình lái xe đen tuyền tiết kiệm pin, thanh điều khiển nhạc đa app qua `MediaSession`, tùy chọn vùng/ngôn ngữ, lọc quyền Manifest chọn lọc, và cầu nối Original MicroG ROM (opt-in).

### Phase 2 — Khôi Phục Chọn Lọc 🟢 Tầng 1 Cho 4 App Còn Lại *(Tích hợp vào Flagship Suites có sẵn, không gây bloat)*
- **Locket Widget:** Khôi phục **Live Now-Playing Auto-Sync (#91)** bằng `MediaSession`/`NotificationListenerService` Clean-Room.
- **Netflix:** Khôi phục **Night-Mode DRC Audio Leveler (#101)** + **Binge-Watch Eye-Break Timer (#100)** + **Offline Watch-Notes Vault (#102)** vào các Suite hiện có.
- **Zalo:** Khôi phục **Voice Playback Speed Memory (#87)** vào Suite Chat/Audio (giữ nguyên bản Clean-Room **Recalled Message Vault (#86)** đang có).
- **Google Photos:** Chọn lọc khôi phục nhóm tiện ích thực dụng nhất không gây nặng máy: **Viewer EXIF/GPS HUD & Lossless Scrubber (#60/#81)**, **Headphone Disconnect Auto-Pause (#72)**, **Viewer Orientation Lock (#82)**, **Thermal & Low-Battery Refresh Governor (#84)**, **Video Loudness Normalizer (#85)**, **Metered Cellular Backup Reminder (#76)**, **`.nomedia` Cache Guard (#79)** *(các món còn lại như Grayscale, Notes Vault, Font Scale, Night Dimmer, Double-Back, High-Contrast Headers, Per-App Proxy đưa vào tùy chọn mở rộng theo nhu cầu)*.

### Phase 3 — Nghiên Cứu & Phát Triển 🟡 Tầng 2 Bằng Stock APK Thật *(Google Maps & Google Photos)*
- **Điều kiện tiên quyết:** Nạp file **Stock APK Google Maps** (và Stock APK Photos nếu làm nhóm Tầng 2 của Photos) vào thư mục kiểm thử cục bộ (ngoài Git).
- **Nhóm ưu tiên hàng đầu trên Stock APK Google Maps:**
  1. `Hide ads & sponsored pins` + `Hide Ask Maps / Gemini promos` + `Account / Sign-in cleanup` (#5, #6, #7, #8, #9)
  2. `Better offline maps` + `Allow offline maps over mobile data` (#55, #56)
  3. `True-Black AMOLED Theme` + `Light map` + `Always show scale bar` + `Disable video autoplay` (#44, #45, #49, #50)
  4. `Navigation UX Pro`: `Zoom controls (+/-)`, `Elevate right nav buttons`, `Show all map icons`, `Unlock 3D buildings / Speed limits / Speed-cam full audio`, `System TTS Voice` (#31, #32, #33, #35, #36, #37, #38)
  5. `Bypass Play Services checks` + `Device certification fix` + `Android Auto Options & Travel Modes` (#1, #2, #16, #17)
- **Quy trình bắt buộc:** Tự giải nén kiểm tra cấu trúc → viết `structural fingerprint` độc lập (0 hardcoded `LX/*`, 0 copy upstream) → kiểm định bằng `morphe-cli --validate` + `dexdump -c` + `apksigner verify` + test cài thực tế bằng clone package trên thiết bị Android.

### Phase 4 — Cổng Kiểm Định Bắt Buộc & Khắc Sử (`Verification & Release Gate`)
- Chạy full Gradle: `:extensions:maps:testDebugUnitTest :extensions:zalo:testDebugUnitTest :extensions:photos:testDebugUnitTest :extensions:locket:testDebugUnitTest :extensions:netflix:testDebugUnitTest :patches:test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList`.
- Chạy full Python CI Gates (`provenance_attribution_gate.py --strict` buộc **`modified_by=0`**, `feature_gap_gate.py --strict`, `support_center_gate.py`, `PatchNameOriginalityTest` buộc **`0` collision**).
- Lưu checkpoint mới dưới `engineering/`, commit sạch lên nhánh `dev` và báo cáo trạng thái kiểm chứng trung thực (Rule 17).
