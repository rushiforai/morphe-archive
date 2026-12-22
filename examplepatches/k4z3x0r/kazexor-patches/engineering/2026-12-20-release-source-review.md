# Rà soát PR #355 ngày 20/12/2026

- Mốc rà soát ban đầu là 1bf4efab, nền dev 0292d277. Không thay đổi thẻ, tài sản, nội dung ghi chú phát hành hoặc trạng thái quy trình Release.
- Tái tạo bảng 375 phiên bản từ 373 tệp MPP lưu trong bộ nhớ đệm và hai gói dev.1, dev.2 của 1.159.1. Đối chiếu mã băm MPP và Locket MPE, sau đó kiểm tra GitHub, từng cây nguồn và các mục giấy phép trong [bảng đối chiếu](release-source-inventory.tsv).
- Đối chiếu lại 11 tệp cũ và 22 tệp hiện tại với bản lưu d7bef8e2. Cập nhật bốn dòng thống kê sau PR #356. Phép so khớp dòng không xác định tác giả.
- Gói cũ thiếu META-INF/LICENSE khi chạy kiểm tra mới. Sau thay đổi đóng gói, bốn kiểm thử thông báo và kiểm tra trực tiếp gói dựng đạt. Kiểm tra xuất bản nghiêm ngặt tiếp tục chặn Locket vì UNVERIFIED.
- Báo cáo #314 và #343 được người dùng xác nhận còn lỗi trên v1.159.1-dev.2. Không xem nhãn fixed-in-dev là bằng chứng khắc phục.
- Xem [phương pháp và giới hạn](../docs/LOCKET_PROVENANCE.md). Cần kiểm tra các đường xử lý tính năng, khả năng dựng lại và ghi công hiển thị trên thiết bị trước khi xem xét xuất bản.

## Đối chiếu tệp sản xuất

[Bảng đối chiếu](source-candidates.tsv) bao gồm 423 tệp Zalo và 22 tệp Locket ở hai thư mục mã ứng dụng. Không bao gồm các thư viện dùng chung ngoài hai thư mục. Tái tạo bằng `python scripts/source_candidates.py CACHE` với 12 bản ZIP từ 11 kho tại các commit trong PINS. Dùng `git archive --format=zip --output=CACHE/OWNER-SHA.zip SHA` trong từng kho. Riêng mốc 10a2e203 dùng tên chủ kho cục bộ `nezumi-before-import`. Kiểm tra chú thích ZIP theo SHA chỉ phát hiện nhầm mốc, không xác thực nguồn tải. Dùng bản lưu từ Git tin cậy.

Mỗi dòng ghi SHA-256 sau chuẩn hóa LF, nguồn đã khai báo, số dòng phân biệt sau lọc, kết quả cao nhất và kết quả cao nhất ngoài nguồn đã khai báo. So khớp từng dòng sau khi bỏ khoảng trắng hai đầu, bỏ dòng ngắn hơn 40 ký tự và các dòng bắt đầu bằng dấu chú thích, package hoặc import. Không tính lặp. Đồng hạng chọn theo tên kho, SHA và đường dẫn.

Trong 225 tệp Zalo chưa khai báo nguồn phái sinh, 41 tệp có ít nhất 10 dòng trùng với một tệp đối chiếu. Trong Locket, chỉ AuroraAppL10nGenerated.java vượt ngưỡng này với 52 dòng. Đây là thứ tự ưu tiên đọc thủ công. Dòng dịch sinh tự động, mẫu API chung và các bản lưu muộn hơn ngày nhập đều có thể tạo kết quả trùng.

- ChatQuickRename, HighQualityVoiceMessagesPatch và ExpandMultiSelectLimitPatch đã có trong lịch sử KazeXor ngày 06/12, trước mốc 655fda3 ngày 07/12 trong lịch sử đã xem của MrZen287. Không suy diễn hướng sao chép.
- So sánh tại lần thêm đầu tiên [b154b243](https://github.com/k4z3x0r/kazexor-patches/commit/b154b2436acacffe1d1b922b4a66915f4b954011) ngày 10/12 với các mốc 08/12 của MrZen287 cho thấy ChatBubbleGlass trùng 57/93 dòng với [2f24ba8](https://github.com/MrZen287/zensetting-patches/commit/2f24ba8042180b69402e8298d830068fab5c98f8), VietnameseLunarCalendar trùng 58/187 với [59664c4](https://github.com/MrZen287/zensetting-patches/commit/59664c4cf172b0c0a1c2979282a7f3743f675703). Tệp lịch âm nêu thuật toán Hồ Ngọc Đức và Jean Meeus. Cần phân biệt mã triển khai với công thức dùng chung trước khi xác định nguồn trực tiếp. MrZen287 đã được ghi nhận ở NOTICE và THIRD_PARTY_NOTICES.md.

## Đối chứng Locket 2.6.2 (688)

Morphe đọc đủ bốn phần của bộ cài, bỏ qua 50 bản vá do không tương thích và vẫn tạo APK với mã thoát 0. Kiểm tra danh mục từ chối kết quả này. Đã thêm kiểm thử hồi quy và thông báo rõ hơn. Không cài APK đầu ra hoặc mở rộng danh sách hỗ trợ.

## Đối chiếu màn hình và trạng thái công tắc

[Bảng 115 bản vá](patch-runtime-review.tsv) liên kết từng tên trong patches-list.json với tệp và dòng khai báo. REVIEW gồm 65 bản Zalo chờ đánh giá riêng. Với 50 bản Locket, LIVE_CONTROL gồm 15 công tắc có đường xử lý, ACTION_OR_STATIC gồm sáu mục cài đặt, tác vụ hoặc thay đổi đóng gói, HIDDEN gồm 29 mục chưa xác minh được đường gọi hoặc hành vi đúng như mô tả. Ví dụ, dọn bộ nhớ đệm vẫn là tác vụ riêng, chưa có bằng chứng giới hạn tự phát video theo Wi-Fi. Không dùng trạng thái chọn trong Morphe để khẳng định hành vi trọn vẹn.

Bản dựng cục bộ trên nền a09a6b2b có SHA-256 MPP `5a15fa2e6a911847c2ef89d552d705b516398b4dc19a0247de27c8a42d5ce62d`. Gradle, kiểm tra API và đối chiếu 48 bản mặc định trên Locket 2.6.0 (684) đều đạt. Chữ ký thử v3 và căn chỉnh APK hợp lệ.

Máy ảo sạch API 35 x86_64 hỗ trợ ARM64 khởi động nguội trong 5065 ms và giữ cùng tiến trình qua sáu mẫu cách nhau 5 giây. Trang cài đặt mở trong 1534 ms. UI Automator xác nhận cả hai URL nguồn lịch sử, GPLv3, nút nổi tắt và bộ đếm 4/15 → 0/15 → 4/15 khi tạm dừng rồi bật lại. Đối chiếu toàn bộ 50 tiêu đề tiếng Anh khi cuộn cho kết quả đúng 15 tiêu đề, không thiếu hoặc dư. Đã đối chiếu SHA-256 trước khi gỡ gói thử và tắt máy ảo. Chưa xác minh toàn bộ hành vi được mô tả của từng mục, đặc biệt các luồng cần tài khoản và phần cứng camera.

Trạng thái phát hành vẫn bị chặn. Giao diện thử nghiệm không thay đổi các gói đã phát hành và không thay thế việc rà soát danh mục Morphe trước khi xuất bản.
