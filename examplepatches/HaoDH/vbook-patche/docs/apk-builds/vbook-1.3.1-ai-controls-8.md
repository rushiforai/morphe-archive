# vBook 1.3.1 AI Controls8 — sửa loading chương đã tải

AI8 khôi phục lệnh đọc bản dịch đã lưu p0 và coroutine có sẵn của vBook. Mở chương tải sẵn không đi qua hàng đợi đọc tùy chỉnh và không hủy chỉ vì model/cấu hình còn đang khởi tạo. Chương đã tải được ưu tiên theo engine gốc của app; muốn tạo lại theo model mới, dùng Biên tập lại chương này.

Sửa thêm cầu nối ghi kho chương: ss1.j/k yêu cầu đối tượng kế thừa SuspendLambda nnh, trong khi AI7 truyền Java Proxy chỉ triển khai Function2. NativeDbCallback nay kế thừa đúng lớp gốc, giữ arity2 và chuyển thao tác đồng bộ tới NativeAiStorage. Bản gốc, bản tải, API key, cache extension và chữ ký APK được giữ nguyên. Không cần gỡ app hoặc extension; tiếp tục dùng DeepSeek1.7.0/Local1.1.0.

Hai lỗi được tái hiện bằng kiểm thử thất bại trước sửa: native DB cast và thay đổi model trong lúc mở chương đã có. Sau sửa các kiểm thử đều đạt, gồm lưu/đọc lại bằng callback đúng lớp, mở bản tải qua lúc khởi tạo cấu hình, cùng bộ hồi quy menu/hàng đợi/coroutine. Kiểm tra cấu trúc xác nhận F1 gọi trực tiếp cji.p0 và đánh dấu kết quả tải sẵn trước kiểm tra tác vụ sinh mới.

Build áp delta AI7 có SHA256, ghép NativeDbCallback smali và helper Java. APK sau ký được giải mã/đối chiếu toàn bộ DEX thay đổi, chỉ classes.dex/classes3.dex khác bản gốc. Morphe áp thực tế lên APK gốc, đối chiếu mọi lớp/phương thức và tài nguyên. Chưa kiểm tra trực tiếp trên điện thoại; không gọi API thật trong kiểm thử.
