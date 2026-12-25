# Giữ nguyên đường trả view khi port Liquid Glass — 261202903

Fixture dùng chung hàm chèn hook với vá hiện có nhưng chỉ áp logic chèn vào
ba view, không áp các phụ thuộc của suite. Bản stock được khóa bằng SHA-256
`2e4b831e4dd9f9e05864298e4c719998a1e4d4c40e0fa8e0e11dd98223223444`.
Theo hồ sơ `migration-ui-search-bytecode-02.json`, màn chat có một
`return-object v0`, màn tìm kiếm cũ có một `return-object v4`, còn tìm kiếm
V3 có ba đường trả (`v10`, `v9`, `v9`). Fixture kiểm đúng lớp và thứ tự
thanh ghi gốc, đúng một lời gọi nhận cùng view ngay trước mỗi đường trả.

Fixture chạy khi có `KZX_ZALO_PREVIEW_STOCK_APK`; CI thường không có APK
đầu vào nên chỉ kiểm việc biên dịch test, không kiểm việc áp hook.
Đây chưa phải port của cả suite. Renderer, Settings, dock, menu và hành vi
bật/tắt vẫn cần kiểm riêng. Không đổi đích phát hành ở bước này.
