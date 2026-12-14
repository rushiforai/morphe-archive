# Instagram `458.0.0.58.163` — Master Missing Patches & Flagship Roadmap (`k4z3x0r/kazexor-patches`)

- **Ngày lập:** `2026-12-14`
- **Target APK:** `com.instagram.android` `458.0.0.58.163`
- **Baseline hiện tại của `k4z3x0r`:** **42 patches** (đồng bộ 1:1 với `extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramPatchFeature.java`)
- **Phạm vi đối chiếu:** Toàn bộ danh sách vá từ 9 repo Morphe (`HushGram`, `Xboyrex`, `Sayan201`, `Piko`, `Ineednotitle`, `Oxbow`, `Brosssh`, `Southstar21dev`, `Hemk651`) + hệ sinh thái ngoài Morphe (`Eclipse 2 / InstaEclipse`, `Instafel`, `ReelsBlock`, `SCInsta / BHInsta`, `ReGram`, `Theta`) + sáng tạo Clean-Room độc quyền KazeXor.
- **Nguyên tắc bắt buộc:** 100% Clean-Room original architecture, 100% Non-Root Android API 26+, tên tiếng Anh tự nhiên không tiền tố `X0R`, `default = true` cho các feature live-toggle, mọi UI control đều `isApplied`-gated.

---

## Phần 1 — 4 Món Partial Gap (Đã Có Tên Tương Tự Nhưng Code Thực Tế Mới Làm Một Nửa)

- [ ] **View Profile Picture (Fullscreen Avatar Viewer)**: Nâng cấp `HD Media, Reels, Story & Avatar Saver` để hỗ trợ nhấn giữ ảnh đại diện trên Profile phóng to xem trực tiếp full-size (không chỉ dán/chọn URL trong dialog Hub).
- [ ] **Translate Comments Automatically**: Nâng cấp `Bio, Comment Copy & Inline Translator` hỗ trợ tự động dịch inline hàng loạt bình luận ngay trong luồng comment.
- [ ] **Make Ephemeral Media Permanent (In-Chat Replay)**: Nâng cấp `Recalled DM Vault & View-Once Archive` cho phép mở xem lại ảnh/video View-Once vô hạn lần trực tiếp ngay trong khung chat DM (không chỉ lưu vào Vault).
- [ ] **Focus Lock / Conscious Gate**: Nâng cấp `Doomscroll Timer & Bedtime Curfew` bổ sung khóa cứng Focus Lock & màn hình chờ có chủ đích (5s pause gate) trước khi mở app/tab Reels.

---

## Phần 2 — Toàn Bộ Các Vá Còn Thiếu Từ 9 Repo Morphe (`458.0.0.58.163`)

### 2.1. Privacy, Ghost Mode & System Hardening
- [ ] **View Live Anonymously**: Xem Livestream ẩn danh không gửi tín hiệu tham gia/đã xem.
- [ ] **View Instants Anonymously**: Xem Instants ẩn danh.
- [ ] **View DM Photos & Videos Anonymously**: Xem ảnh/video gửi trong DM ẩn danh không báo đã mở/đã xem media.
- [ ] **Hide Active Status**: Ẩn trạng thái đang hoạt động (`Active Now`).
- [ ] **Keep Online History & Show Last Active**: Lưu lịch sử online và hiển thị lần cuối hoạt động của người khác.
- [ ] **Pause / Don't Send Reels Watch History**: Chặn gửi lịch sử xem Reels về server.
- [ ] **Don't Send Feed View History**: Chặn gửi lịch sử xem Feed về server.
- [ ] **Don't Report Blend Visits**: Chặn báo cáo lượt ghé thăm Blend.
- [ ] **Mark Chat as Read Manually**: Chỉ đánh dấu đã đọc DM khi bấm nút thủ công.
- [ ] **Mark as Read After Reply**: Tự động đánh dấu đã đọc DM chỉ sau khi mình nhắn trả lời.
- [ ] **Block Likes, Replies & Posts in Ghost Mode**: Khóa thao tác bấm nhầm thả tim/reply/đăng bài khi đang bật Ghost Mode.
- [ ] **Allow Screenshots (`FLAG_SECURE` Bypass)**: Cho phép chụp màn hình ở mọi màn hình Instagram chặn.
- [ ] **Spoof Location**: Giả lập tọa độ GPS bên trong ứng dụng.
- [ ] **Remove Build Expired Popup / Remove Snooze Warning**: Gỡ popup cảnh báo bản build đã hết hạn.
- [ ] **Bypass Signature Check / Restore Trust on Re-Signed Builds**: Vượt kiểm tra chữ ký APK sau khi re-sign.
- [ ] **Block Crash & Diagnostics**: Chặn gửi log crash & chẩn đoán về Meta.
- [ ] **Strip Unused Permissions**: Gỡ các quyền Android thừa không cần thiết.
- [ ] **Stop Background Wake-Ups**: Chặn các tác vụ tự đánh thức chạy ngầm.
- [ ] **Popup Hiding Pack**: Bỏ qua các popup xin quyền danh bạ, vị trí, nhắc dữ liệu quảng cáo (`Skip ad data reminder`), nhắc Tiêu chuẩn cộng đồng (`Hide Community Standards reminder`), lời nhắc đánh giá app (`Hide App Rating Prompt`), lời nhắc bật thông báo (`Hide notification prompts`), và lời mời `Instagram Plus`.
- [ ] **GmsCore Support / Run Without Play Services**: Cho phép chạy ổn định trên máy không cài Google Play Services.
- [ ] **Start on x86 Devices**: Hỗ trợ khởi chạy trên thiết bị/giả lập kiến trúc x86.
- [ ] **AR Effects Slimmer**: Loại bỏ tài nguyên hiệu ứng AR thừa cho nhẹ app.
- [ ] **Notification Filter**: Bộ lọc ẩn/chặn thông báo theo từ khóa hoặc loại thông báo.
- [ ] **Force Notification Grouping**: Ép gom nhóm thông báo Instagram gọn gàng trên thanh trạng thái.
- [ ] **System / Dev Utilities**: `Change version code`, `Change channel name`, `Install-packages permission`, `Debug bridge`, `Restart relay`.

### 2.2. Media, Downloader, Zoom & Video Codec
- [ ] **Download Voice Messages**: Tải tin nhắn thoại trong DM.
- [ ] **Save Chat Photos & Videos**: Nút tải trực tiếp ảnh/video gửi bình thường trong khung chat DM.
- [ ] **Save Instants to Gallery & Upload Instants from Gallery**: Lưu Instants về thư viện và tải lên Instants từ thư viện ảnh.
- [ ] **Save Comment Photo / Zoom Comment Photos / Open Comment GIFs Full Screen / Back Closes Comment Photo**: Trọn bộ lưu, xem full-screen và zoom ảnh/GIF trong bình luận.
- [ ] **Pinch to Zoom on Reels & Long Press to Zoom (`Improve image viewing`)**: Nhấn giữ hoặc chụm ngón tay để zoom ảnh Feed & Reels.
- [ ] **Full Resolution Photos**: Ép hiển thị và tải ảnh ở độ phân giải gốc tối đa.
- [ ] **External Downloader**: Đẩy link media sang ứng dụng tải ngoài (Seal, yt-dlp, v.v.).
- [ ] **Keep Photo Locations from Instagram**: Giữ nguyên dữ liệu vị trí EXIF khi tải ảnh.
- [ ] **Turn Off HDR Brightness Boosts / Force SDR Display**: Tắt tự động kích độ sáng tối đa khi xem ảnh/video HDR.
- [ ] **Keep HDR on Photo & Video Uploads**: Giữ nguyên dải màu HDR khi upload ảnh và video.
- [ ] **Ask for VP9 Instead of AV1**: Ưu tiên codec VP9 thay cho AV1.
- [ ] **Default Playback Quality & Data Saver**: Chọn chất lượng phát video mặc định & chế độ tiết kiệm dữ liệu.
- [ ] **Keep Playing in the Background**: Phát tiếp âm thanh/video Reels khi chuyển app hoặc tắt màn hình.
- [ ] **Clear the Media Cache**: Nút dọn sạch cache ảnh/video ngay trong cài đặt.

### 2.3. Reels & Video Playback Controls
- [ ] **Disable / Stop Reels Scrolling**: Khóa cuộn sang Reel tiếp theo (chống doomscroll cứng).
- [ ] **Disable Video Autoplay / Tap to Play**: Tắt tự động phát video trên Feed, chỉ phát khi chạm.
- [ ] **Tap a Feed Video to Pause It**: Chạm vào video trên Feed để tạm dừng thay vì bật/tắt tiếng.
- [ ] **Stop Videos Looping**: Tắt tự động phát lặp lại video/Reels.
- [ ] **Start Feed Videos / Reels / Stories with Sound**: Mặc định bật tiếng khi mở video, Reels và Story.
- [ ] **Double Tap to Skip on Reels (`Reels double-tap seek`)**: Chạm đúp cạnh trái/phải để tua nhanh/lùi trên Reels.
- [ ] **Hold for 2x on Feed Videos**: Nhấn giữ để tua nhanh 2x ngay trên video Feed.
- [ ] **Auto Scroll (Reels / Home / Carousel)**: Tự động cuộn Reels (`Keep Reels auto scroll on`), tự cuộn Home (`Auto scroll in Home`) và tự lướt Carousel (`Carousel auto scroll`).
- [ ] **Seek Bar on Feed Videos**: Thanh tua tiến trình cho video trên trang chủ Feed.
- [ ] **Resume Long Videos / Resume Reels After Scrolling / Keep Your Place in Home / Keep the Reel Speed**: Giữ vị trí đang xem dở của video dài, Reels, trang chủ và nhớ mức tốc độ Reels đã chọn.
- [ ] **Let the Screen Sleep When a Reel Stops**: Chỉ giữ sáng màn hình khi Reel đang phát, tạm dừng là cho phép màn hình tự tắt.
- [ ] **Clean up Reels**: Dọn gọn lớp chữ/nút overlay đè trên Reels.
- [ ] **Control the Reel Above Comments**: Điều khiển (tạm dừng/tua) khung Reel thu nhỏ phía trên bảng bình luận.
- [ ] **Open Reel Links on That Reel**: Mở link chia sẻ Reel nhảy thẳng đúng Reel đó.
- [ ] **Find the Reel You Came From & Watch History**: Xem lại lịch sử đã xem và quay lại Reel nguồn.
- [ ] **Swipe Through Saved Reels**: Vuốt lướt liền mạch danh sách Reels đã lưu như tab Reels.
- [ ] **Watch Again in the Feed**: Hiện nút xem lại cho video trên Feed.
- [ ] **Hide Reels Comment Bar & Hide Reel Author Comments**: Ẩn thanh nhập bình luận trên Reels và ẩn bình luận của tác giả.
- [ ] **Smart Reels Filters**: Lọc Reels theo từ khóa caption (`Hide reels by caption words`), ẩn Reels ít lượt xem (`Hide reels with few views`), ẩn Reels đã xem (`Hide reels you've seen`), ẩn Reels gắn nhãn AI (`Hide AI-labeled reels`), ẩn Reels trả phí/tài trợ (`Hide paid partnership Reels`), ẩn Livestream trong Reels (`Hide lives in Reels`), ẩn nhãn `Made with Edits`.

### 2.4. Story Power Controls
- [ ] **Seek Bar on Stories & Speed Button on Stories**: Thanh tua và nút chỉnh tốc độ phát ngay trên Story.
- [ ] **Loop a Story**: Lặp lại liên tục 1 Story đang xem.
- [ ] **Keep Stories Playing While Zooming**: Không bị dừng Story khi đang zoom.
- [ ] **View Story Mentions & Story Mention Indicator**: Hiển thị danh sách tài khoản bị gắn thẻ ẩn trong Story.
- [ ] **Keep Story Viewers / Story Viewer Alerts / Story Like History**: Lưu danh sách người xem Story, báo khi có người xem mới và lưu lịch sử ai thả tim Story.
- [ ] **Archive Current Story**: Lưu trữ nhanh Story đang xem.
- [ ] **Stories Priority & Filter Stories**: Sắp xếp ưu tiên và lọc Story hiển thị.
- [ ] **Disable Swipe-Up Quick Reactions / Stop Swipe Up to Reply**: Tắt vuốt lên thả cảm xúc nhanh hoặc trả lời trên Story.
- [ ] **Hide the Reply Box on Stories**: Ẩn thanh nhập tin nhắn trả lời dưới đáy Story.
- [ ] **Keep Story Buttons Below the Story**: Đẩy hàng nút thao tác xuống dưới khung Story.
- [ ] **Customise Story Ring Size & Customise Story Timestamp**: Tùy chỉnh kích thước vòng Story và định dạng thời gian Story.
- [ ] **Thicker Story Progress Bar & Smooth Story Opening**: Làm dày thanh tiến trình Story và mượt hóa hiệu ứng mở Story.
- [ ] **Story Rings on Saved Posts**: Hiển thị vòng Story ngay trên avatar trong mục bài đã lưu.
- [ ] **Story Text Fonts**: Mở rộng bộ font chữ khi tạo Story.

### 2.5. DM / Chat & Call Tools
- [ ] **Inbox Lock / Lock Your Messages**: Khóa riêng mục hộp thư DM (độc lập với khóa toàn app).
- [ ] **Hidden Chats**: Ẩn các đoạn hội thoại riêng tư khỏi danh sách DM chính.
- [ ] **Preview Chats**: Xem trước nội dung đoạn chat không cần mở phòng.
- [ ] **Chat Only Mode**: Chế độ chỉ dùng nhắn tin DM, ẩn toàn bộ mạng xã hội.
- [ ] **Disable Disappearing Messages Swipe**: Tắt thao tác vuốt lên kích hoạt Vanish Mode (tin nhắn tự hủy).
- [ ] **Send Keyboard GIFs**: Cho phép gửi ảnh GIF trực tiếp từ bàn phím hệ thống.
- [ ] **Call Blocker & Record Calls**: Chặn cuộc gọi Instagram và ghi âm cuộc gọi.
- [ ] **Keep in Chat**: Giữ tin nhắn/media trong khung chat không tự biến mất.
- [ ] **Keep DM Scroll Position**: Giữ nguyên vị trí cuộn khi rời và quay lại phòng chat.
- [ ] **Swipe Through a Chat's Photos, Posts & Reels**: Vuốt lướt liền mạch ảnh, bài đăng và Reels đã gửi trong chat.
- [ ] **Chat History Tools**: Bộ công cụ quản lý/tìm kiếm/xuất lịch sử chat.
- [ ] **Primary and General Tabs**: Bật tách hộp thư Chính / Chung cho tài khoản cá nhân.
- [ ] **Shorter Active Now**: Thu gọn thanh "Đang hoạt động" trên đầu hộp thư DM.
- [ ] **Hide Hidden Requests & Hide New Message Button and Suggestions**: Ẩn mục tin nhắn chờ ẩn, nút "Tin nhắn mới" và khung gợi ý trong DM.
- [ ] **Mark One-Time Photos and Videos**: Đánh dấu nhận diện rõ media xem 1 lần trong chat.
- [ ] **Chat UI Customization**: `Center names in chats`, `Chat bubbles`, `Chat plus menu`, `Message box buttons`, `Copy links from chat buttons`.

### 2.6. Feed, Profile, Social & Navigation Controls
- [ ] **Limit Feed to Following Profiles / Start Home on Following**: Mở trang chủ mặc định ở tab Đang theo dõi, bỏ thuật toán đề xuất.
- [ ] **Friendship Status Indicator / Show If a Profile Follows You**: Hiển thị huy hiệu báo người đó có đang follow lại bạn hay không.
- [ ] **Follower Tracker & Sent Follow Requests**: Theo dõi biến động người follow/unfollow và xem danh sách yêu cầu follow đã gửi.
- [ ] **Show Exact Timestamp (Post / Reel / Story)**: Hiển thị ngày giờ đăng chính xác.
- [ ] **Show Hidden Like Counts**: Hiện lại số lượt thích bị tác giả ẩn.
- [ ] **Sort Reels on Profiles / Jump a Profile's Posts to a Date / Profile Posts as a List**: Sắp xếp Reels trên trang cá nhân, nhảy bài theo mốc ngày và xem bài dạng danh sách.
- [ ] **Carousel Arrows**: Thêm nút mũi tên trái/phải để chuyển ảnh trong bài Carousel.
- [ ] **Expand Captions & Preserve Post Caption**: Tự động mở rộng caption và giữ nguyên caption bài viết.
- [ ] **Search Comments / Open Comments Without Keyboard / Don't Reply on Comment Tap / Comments and Endless Scroll**: Tìm kiếm trong bình luận, mở comment không bật sẵn bàn phím, tắt chạm comment tự nhảy Reply và kiểm soát cuộn vô tận bình luận.
- [ ] **Disable Double Tap Like**: Tắt chạm đúp thả tim trên bài đăng Feed.
- [ ] **Disable Swipe to Create / Camera & Stop Swiping Between Tabs**: Tắt vuốt mở camera và tắt vuốt ngang chuyển tab.
- [ ] **Swipe Left to Open the Profile**: Vuốt sang trái trên bài đăng để mở thẳng trang cá nhân tác giả.
- [ ] **Ask Before a Refresh**: Hỏi xác nhận trước khi kéo làm mới (pull-to-refresh) trang chủ.
- [ ] **Open Links Externally & Custom Sharing Domain**: Mở mọi liên kết bằng trình duyệt ngoài & tự động đổi domain link chia sẻ (`vxinstagram`/`ddinstagram`).
- [ ] **Skip the Collections Tray**: Bấm Lưu bài là lưu thẳng, bỏ qua bảng chọn bộ sưu tập.
- [ ] **Saved on Your Profile & Save in the Post Menu**: Đưa lối tắt Đã lưu lên trang cá nhân và đưa nút Save vào menu 3 chấm.
- [ ] **More Options on Post / Three-Dot Menu Items & More Options on Profile**: Mở rộng/tùy biến menu 3 chấm của bài viết và trang cá nhân.
- [ ] **Explore Without Personalization**: Tắt cá nhân hóa trang Khám phá (Explore).
- [ ] **Map Button on Search & Show All Recent Searches**: Khôi phục nút Bản đồ trên trang Tìm kiếm & hiện đầy đủ toàn bộ lịch sử tìm kiếm gần đây.
- [ ] **Select All in Your Activity & Search Blocked Accounts**: Nút Chọn tất cả trong Hoạt động của bạn và thanh tìm kiếm trong danh sách đã chặn.
- [ ] **Hide Posts When You Block Someone**: Ẩn sạch bài viết của người vừa bị chặn ngay lập tức.
- [ ] **Content Response Filtering / Feed Item Filtering**: Bộ lọc JSON/HTTP response tổng quát cho Feed & Content.

### 2.7. UI, Declutter, Theme, Font & Navigation Layout
- [ ] **Customize Navigation Bar / Tab Bar Layout / Saved Tab on Tab Bar / Hide Navigation Buttons / Remove Empty Bottom Space**: Tùy biến thanh điều hướng đáy, gắn tab Đã lưu và xóa khoảng trống thừa.
- [ ] **Keep Bars Visible**: `Keep Home's top bar`, `Keep the Reels top bar`, `Keep the tab bar on a reel's profile`, `Keep the tab bar on reel links`.
- [ ] **Back Leaves Home / Hidden Home in Back History**: Bấm Back tại Home thoát thẳng app hoặc ẩn Home khỏi lịch sử Back.
- [ ] **Full Screen Reels and Home / Phone Layout on Big Screens / Reels on Home Below the Name**: Tùy biến layout full màn hình và ép bố cục điện thoại trên máy tính bảng/màn gập.
- [ ] **Hide Notes Tray / Hide Notes on Profile Pictures / Split the Notes Row**: Ẩn hoặc tách hàng Ghi chú (Notes).
- [ ] **Hide Instants**: Ẩn hoàn toàn mục Instants.
- [ ] **Hide Suggested Accounts Everywhere**: Ẩn gợi ý tài khoản trong DMs, Reels, Profiles, Story tray, Discover people & Follow recommendations.
- [ ] **Granular UI Element Hiders**: Ẩn thanh Stories (`Hide stories tray` / `Hide all stories`), ẩn bài Feed (`Hide feed posts` / `Hide the home feed`), ẩn Explore grid, ẩn Highlights, ẩn Comments, ẩn Captions, ẩn Followers/Following trên Profile, ẩn Profile tabs/banners, ẩn dòng phụ dưới tên (`Hide the line under names`), ẩn Activity bubbles, ẩn các nút lẻ (Like, Save, Reels Save, Share, Repost/Reshare, Group creation on sharesheet, Audio icon, 2x popup, GIFs in comments, Comment emoji row, Search bar in Messages, Rows in Instagram's settings).
- [ ] **Liquid Glass & Blur UI**: `Liquid Glass navigation bar / dock`, `Glass tab bar`, `Glass in chats`, `Glass over videos`, `AMOLED Blur UI & Navigation`, `Blur the bars around Reels`, `Ambient light (Dynamic Glow)`.
- [ ] **Visual Theme & Styling**: `Accent color`, `Theme`, `Rounded post corners`, `iOS look for shared posts`, `Change like animation`, `Home header text`, `Change/Pick app icon`, `Launch screen / Look / Mascot`.
- [ ] **Custom Font & Apple Emojis**: Nạp file font `.ttf` tùy chỉnh (`Custom font`) và bộ Emoji Apple iOS toàn app (`Custom emoji font` / `Apple emojis everywhere`).

---

## Phần 3 — 36 Ý Tưởng Tinh Hoa Bổ Sung (Ngoài Morphe & Độc Quyền Clean-Room KazeXor)

### Đợt 1 — 12 Món Tinh Hoa Từ Hệ Sinh Thái Android/iOS (ReGram, SCInsta, Theta, Eclipse 2, ReelsBlock) & Sáng Tạo
- [ ] **1. Smart Media Downloader v2 (`@username` Naming + Auto-Subfolder)**: Tự đặt tên file `@username_YYYYMMDD_id.mp4` và chia thư mục theo từng tác giả (cảm hứng ReGram).
- [ ] **2. Custom Startup Tab**: Mở app nhảy thẳng vào tab người dùng chọn (`Following`, `DM`, `Profile`, `Search`).
- [ ] **3. Force SDR & Anti-HDR Flashbang Guard**: Chặn IG tự kích độ sáng 100% khi gặp video HDR ban đêm.
- [ ] **4. Reels Quota & Single-Reel Lock**: Giới hạn số Reels xem tối đa mỗi phiên (SCInsta) + chế độ chỉ xem đúng 1 Reel từ link rồi khóa vuốt (ReelsBlock).
- [ ] **5. Accidental Gesture Guard v2**: Hỏi xác nhận trước khi gửi Voice Message & bật Vanish/Shh Mode (SCInsta).
- [ ] **6. Exact Timestamp + Hidden Likes + Friendship Badge Bundle**: Gói thông tin minh bạch ngay trên Feed & Profile.
- [ ] **7. Pinch-to-Zoom Anywhere + Background Audio Playback**: Zoom tự do mọi media + nghe Reels/Live chạy nền.
- [ ] **8. Smart Keyword & Spam Feed Shield**: Danh sách từ khóa cấm offline do người dùng tự nhập để lọc sạch Feed/Reels/Comment.
- [ ] **9. Offline Passive Unfollower & Profile Diff Snapshot**: Ghi nhận thụ động khi người dùng tự mở danh sách Follower/Following rồi so sánh local (0% spam API, 0% nguy cơ checkpoint/ban).
- [ ] **10. Clean Link Resolver (`vxinstagram` / `ddinstagram` + External Browser)**: Tự đổi domain share đẹp preview + mở link ngoài bằng trình duyệt mặc định.
- [ ] **11. Inbox-Only Biometric Lock + Decoy / Hidden Threads**: Khóa riêng hộp thư DM & ẩn cuộc trò chuyện theo mã bí mật.
- [ ] **12. Shake-to-Open Aurora Hub & Auto-Clear Media Cache**: Lắc điện thoại mở Hub (cảm hứng Theta) + tự dọn cache khi vượt ngưỡng dung lượng.

### Đợt 2 — 12 Món Thực Dụng Chuyên Sâu Cho DM, Creator & Pin
- [ ] **13. DM Quick-Reply Macros (`/stk`, `/dc`, `/hi`)**: Gõ lệnh tắt bung đoạn trả lời soạn sẵn offline.
- [ ] **14. Voice Note Speed (1.25x–2x) + Voice Clarity Boost**: Tăng tốc phát tin nhắn thoại DM + kích tiếng/lọc nhiễu.
- [ ] **15. Unlimited Local Chat Pinning & Message Bookmarks**: Ghim vô hạn đoạn chat local + đánh dấu từng tin nhắn quan trọng trong DM.
- [ ] **16. DM Anti-Phishing & Link Preview Guard**: Cảnh báo link rút gọn/tên miền lừa đảo trước khi mở trong DM.
- [ ] **17. EXIF & GPS Privacy Stripper Before Upload**: Tự động xóa tọa độ GPS/dòng máy/EXIF nhạy cảm trước khi đăng ảnh/video.
- [ ] **18. Batch Carousel & Full Highlight Downloader**: 1 chạm tải trọn bộ cả Carousel (10–20 tấm) hoặc cả 1 Story Highlight.
- [ ] **19. Clean Frame Capture & Frame-by-Frame Stepper**: Tua từng bước nhỏ trên video & chụp 1 frame gốc sạch UI trực tiếp từ buffer.
- [ ] **20. Offline 3x3 Profile Grid Previewer**: Ướm thử 1–9 ảnh lên lưới 3 cột của Profile trước khi đăng thật.
- [ ] **21. Auto Eco Mode (4G/5G & Low-Battery Shield)**: Tự hạ 120Hz về 60Hz, tắt preload & autoplay khi dùng mạng di động hoặc pin < 20%.
- [ ] **22. VIP Story Priority & Custom HEX Story Palette**: Ghim danh sách VIP lên đầu thanh Story + bảng màu HEX/HSV tự do cho Story.
- [ ] **23. Per-Account X0R Profiles**: Gán cấu hình X0R riêng tự động chuyển theo từng tài khoản đang đăng nhập.
- [ ] **24. Smart Media Storage Cleaner & Size Analyzer**: Thống kê dung lượng cache từng mục (Reels/ExoPlayer/Images/AR) + dọn 1 chạm.

### Đợt 3 — 12 Món Hoàn Thiện Hệ Sinh Thái 360° (Live, Audio, Safety, Network)
- [ ] **25. Reels Audio Extractor (`.m4a`/`.mp3`)**: Tách lưu riêng track nhạc nền của Reels về `Music/InstagramX0R`.
- [ ] **26. Clean Live Mode & Picture-in-Picture (PiP)**: Ẩn mưa bình luận/tim trên Livestream + thu nhỏ cửa sổ nổi PiP.
- [ ] **27. Auto-Caption Extractor & Quick Copy**: Trích xuất/sao chép/dịch nhanh phụ đề (`Closed Captions`) của Reels.
- [ ] **28. Close-Friends / Public Story Post Guard**: Xác nhận bắt buộc trước khi đăng Story công khai (tránh đăng nhầm bí mật).
- [ ] **29. Smart Notification Privacy Mask & Quiet Hours**: Che nội dung/tên người gửi trên thông báo Android + đặt khung giờ im lặng riêng cho IG.
- [ ] **30. Bot & Spam Comment Filter**: Tự ẩn bình luận rác dạng bot/link cờ bạc/spam emoji dài.
- [ ] **31. 1-Tap Clean Viewing Mode**: 1 chạm ẩn sạch toàn bộ UI đè trên ảnh/Reels để ngắm full màn.
- [ ] **32. Local "Remind Me Later" on DM & Posts**: Gắn nhắc nhở cục bộ (`AlarmManager`) trực tiếp cho tin nhắn DM hoặc bài viết.
- [ ] **33. Export Saved Posts & Reels to JSON / Markdown**: Backup danh sách bài đã lưu ra file offline.
- [ ] **34. AMOLED Anti-Smear Dark Gray (`#121212`) + Auto Sunset Theme**: Nền xám tối chống bệt bóng ma OLED + tự đổi sáng/tối theo giờ.
- [ ] **35. Built-in Meta Tracker Domain Blocker (No-VPN)**: Chặn domain tracking/telemetry của Meta ngay tầng mạng extension.
- [ ] **36. Pro Media HUD (Codec / Bitrate / FPS Overlay)**: Thanh thông số kỹ thuật hiển thị độ phân giải, codec (`AV1/HEVC/VP9`) và bitrate thật của video đang phát.
