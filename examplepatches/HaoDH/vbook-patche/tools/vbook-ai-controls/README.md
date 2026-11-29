# vBook 1.3.1 AI Controls — ARM64 thử nghiệm

Bản APK dùng chữ ký của các bản HaoDH trước. Có thể cài đè bản đã ký cùng khóa; bản Morphe tự ký hoặc bản chính thức dùng khóa khác. Sao lưu dữ liệu trước khi đổi nhánh cài đặt. Không gỡ ứng dụng chỉ để thử cập nhật.

## Có trong bản này

- Extension biên tập 1.5.0: thống kê usage do API báo; hạn mức lượt/token cục bộ mỗi ngày; khóa nguồn trả phí mặc định; biên tập lại một chương mà chỉ thay cache khi thành công.
- Cổng Việt→Việt trong APK chỉ dành cho hai engine HaoDH có định danh cố định. Chọn nguồn Việt convert, đích **Tiếng Việt – biên tập (APK AI Controls)** trong extension 1.5.0. Đích qaa cũ vẫn dùng được, không bắt buộc đổi.
- Các công cụ dịch khác giữ luồng kiểm tra ngôn ngữ gốc.

Extension ZIP là gói riêng, cần cập nhật trong vBook. APK không nhúng API key hoặc tự cài extension.

## Chưa có

Hiện bản gốc ngay rồi tự thay bằng AI và hàng đợi tự biên tập 3–5 chương kế tiếp **chưa được triển khai**. Đường đọc native chờ một kết quả; trả về sớm không tạo lần cập nhật tiếp theo. Chưa xác minh được cách thay cache/phân trang và giữ vị trí an toàn nên không thêm luồng nền suy đoán. Chức năng A–B thủ công hiện có vẫn dùng được.

## Kiểm tra

- Build và giải mã lại APK đã ký thành công; v2/v3 và zipalign hợp lệ.
- Chứng chỉ SHA256: `4d64b36456a4c410a4c52f195ad59a303377f9d5a02572c6d920b1508b190a77`.
- Đối chiếu 17.045 lớp trong hai DEX thay đổi với mã dự kiến; các tài nguyên, manifest, thư viện ARM64 và hai DEX còn lại giữ nguyên từ bản gốc.
- Kiểm thử nhánh helper theo engine/ngôn ngữ và 60 kiểm thử extension. Chưa kiểm thử cài/chạy trên điện thoại, chưa gọi API thật.

## Tái tạo

1. Dùng mã Premium 1.3.1 đã kiểm tra trong `tools/build_vbook_1_3_1.py`, tạo thư mục giải mã riêng.
2. `python patch.py <decoded>` thêm helper và hai hook đã kiểm tra cấu trúc. Chỉ dùng đúng lớp của 1.3.1; bản khác cần phân tích lại.
3. Build bằng Apktool 3.0.3. `python artifact.py repack <original.apk> <rebuilt.apk> <unsigned.apk>` lấy đúng hai DEX đã đổi và giữ tài nguyên gốc.
4. Ký bằng khóa riêng hiện có; không đưa khóa/mật khẩu vào kho. Giải mã APK đã ký rồi chạy `python artifact.py verify <original.apk> <signed.apk> <expected-decoded> <signed-decoded> <report.json>`.
5. `python test_gate.py` kiểm thử helper. Đây không thay thế kiểm thử Android thực tế.

Kho GitHub hiện riêng tư. Link release cần đăng nhập; nguồn raw không có xác thực sẽ không cập nhật tự động trong vBook. Giữ nguyên đường dẫn và định danh extension cho khi nguồn được truy cập lại; không đổi URL để né lỗi tải.
