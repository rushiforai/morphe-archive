# vBook 1.3.2 AI11.1 — sửa TTS đọc lặp tên chương

Sửa nhánh TTS lấy bản dịch đã lưu: app trước đây thêm tiêu đề vào nội dung vốn đã chứa tiêu đề do extension giữ lại. Chỉ loại các dòng tiêu đề trùng hoàn toàn ở đầu nội dung trước khi ghép cho TTS (chuẩn hóa Unicode, chữ hoa/thường và khoảng trắng). Giữ câu văn, tên chương khác và tiêu đề nằm giữa nội dung. Không sửa kho chương, tên chương trong mục lục, trang đọc hay cấu hình extension.

APK ARM64 ký cùng chứng chỉ bản AI11 để cài đè. Morphe 1.5.1 cập nhật mục Native reader AI (vBook 1.3.2); các mục phiên bản cũ giữ nguyên. Extension DeepSeek 1.7.2 không đổi.

Kiểm tra: tái hiện lỗi bằng test trước sửa, 8 ca TTS sau sửa và toàn bộ nhóm host AI11 đạt; 8.622 tham chiếu native không thiếu, 24 hợp đồng reflection đạt. APK ký v2/v3, zipalign và đối chiếu toàn bộ 16.723 lớp trong DEX thay đổi đạt; tài nguyên/manifest/native libs giữ nguyên. Morphe áp thật đạt: 18 phương thức thay thế, 25.149 lớp stock/113.879 phương thức kiểm chứng, 52 helper trùng bản dựng. Chưa kiểm tra trên điện thoại; người dùng tự kiểm tra như đã thống nhất.

# vBook 1.3.2 AI11 — ARM64

Dựa trên APK độc lập ARM64 chính thức từ https://github.com/Darkrai9x/vbook-settings/releases/tag/android, versionCode34. Tệp gốc khớp SHA512 trong latest-android.yml. Không cần tải XAPK/APKPure.

Giữ chức năng AI10: hàng đợi trong menu chương, đọc trực tiếp bản dịch đã lưu, lưu vào kho chương, giữ vị trí đọc và khôi phục tên chương có bằng chứng cùng bản sao lưu. Đã chuyển17 điểm nối native, API lưu/đọc và lớp Compose sang cấu trúc mới; giữ thay đổi giao diện/hành vi của app1.3.2. Giữ trạng thái cục bộ như APK đã phát hành trước.

Morphe1.5.0 thêm mục Native reader AI (vBook1.3.2), bảo vệ bằng phiên bản34 và hash các phương thức gốc. Các mục cho1.3.1 và phiên bản cũ giữ nguyên. Chọn APK gốc1.3.2 ARM64 khi vá trong Morphe. Bản APK dựng sẵn đã ký cùng chứng chỉ cũ, hỗ trợ cài đè và giữ dữ liệu/API key.

Extension DeepSeek1.7.2 (metadata24) chỉ còn một đích Tiếng Việt – biên tập (qaa). Lời gọi vi từ cấu hình cũ vẫn được chấp nhận; không xóa cache/API key/bộ nhớ. Cập nhật extension từ nguồn hiện có trong vBook, không gỡ cài đặt. Local1.1.1 không thay đổi.

Kiểm tra trên máy tính: mọi nhóm host/storage/title/anchor qua;90 ca extension qua;8.620 lời gọi native được đối chiếu, không tham chiếu thiếu;24 hợp đồng reflection đã kiểm chứng, gồm state màn hình mới m2; guard từ chối sai gói/phiên bản/code. Morphe áp thật và đối chiếu25.149 lớp stock/113.879 phương thức,51 helper giống bản dựng. APK ký v2/v3 và zipalign đạt, chỉ classes.dex/classes3.dex thay đổi; manifest, tài nguyên và thư viện native giữ nguyên. Chuẩn hóa riêng các giá trị mặc định static null/false/zero/long-zero tương đương của DEX khi đối chiếu.

Bản ứng viên1.3.2 đã đọc được chương6 đã lưu với SHA nội dung hiển thị trùng kho cũ. Bản cuối đã sửa thêm cổng hiển thị và kiểm tra ABI; kiểm tra bản cuối trên điện thoại để người dùng thực hiện theo yêu cầu, không tuyên bố đã xác nhận đầy đủ trên thiết bị.
