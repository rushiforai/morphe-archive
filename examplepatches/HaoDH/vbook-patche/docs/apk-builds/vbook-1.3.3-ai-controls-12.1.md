# vBook 1.3.3 AI12.1 — sửa Khám phá không tải nội dung

Nhật ký điện thoại AI12 ghi ClassCastException: koi cannot be cast to sxi tại qoj.C khi mở nguồn trong Khám phá. Nhánh kiểm tra ngôn ngữ của bản vá đã dùng nhầm state h0 của màn khám phá; state ngôn ngữ biên tập của1.3.3 là g0. Getter ngôn ngữ cũng đã được1.3.3 thay bằng trường c.

Sửa nhánh này để chỉ đọc state biên tập khi đang chọn extension AI được hỗ trợ; kiểm tra kiểu trước khi dùng, dùng trường native c, còn nguồn khác tiếp tục nhánh gốc. Đồng thời sửa ánh xạ profile AI của lớp cha: provider W, model S, style T, ngôn ngữ Y/Z, cấu hình g0. Không sửa dữ liệu truyện, nguồn, cấu hình API hay extension.

Bổ sung kiểm tra hồi quy Khám phá/profile,31 hợp đồng reflection; sửa bộ đối chiếu để không chấp nhận nhầm getter bị bỏ qua lớp Object. Tất cả nhóm host,7.695 tham chiếu native và kiểm tra TTS đạt. APK v2/v3, zipalign và đối chiếu16.908 lớp đạt; chỉ classes.dex/classes3.dex đổi. Morphe áp thật:18 phương thức,25.440 lớp/115.029 phương thức stock và54 helper đúng bản dựng. Cùng khóa ký cũ, đã cài đè thành công lên điện thoại bằng USB. Kiểm tra Khám phá trực tiếp đang chờ mở khóa màn hình; chưa tuyên bố đã xác nhận giao diện trên thiết bị.

Morphe1.10.1 cập nhật mục Native reader AI (vBook1.3.3). Extension hiện tại giữ nguyên.
