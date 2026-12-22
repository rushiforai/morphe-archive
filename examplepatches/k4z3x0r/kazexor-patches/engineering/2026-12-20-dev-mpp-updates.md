# Tạo gói MPP khi cập nhật dev ngày 20/12/2026

Mốc ban đầu là ae38afa3. Trước thay đổi, kiểm thử với commit chore và commit công bố danh mục của dev.4 trả về undefined. Sau thay đổi, bộ phân tích bổ sung đề xuất patch cho dev khi có cập nhật. Kiểm thử giữ mức minor và major, không phát hành lại khi chỉ còn commit tự động, không thay đổi cách phân tích main và tôn trọng yêu cầu bỏ qua phát hành.

Đã chạy npm test (8/8), kiểm thử bảo vệ quy trình (5/5), kiểm tra tài liệu và nguồn gốc nghiêm ngặt. Kiểm tra thực tế bằng commit chore trong lần gộp này. Đối chiếu mã nguồn, tài sản và chứng thực theo [quy trình phát hành](../docs/RELEASE_CHECKLIST.md). Gói trước là v1.159.1-dev.4. Không đổi tên gói ứng dụng hoặc cấu hình ký.
