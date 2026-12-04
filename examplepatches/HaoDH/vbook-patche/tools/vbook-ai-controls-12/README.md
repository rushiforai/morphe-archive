# vBook1.3.3 AI12.5 — sửa Scoped native AI preload blocked
+
+Sửa lỗi khi đọc/biên tập bằng DeepSeek trên1.3.3: kết quả tải trước native oxi đổi tham số thứ ba thành mia, trong khi helper vẫn tìm constructor nhận List. Lỗi phản chiếu được hiển thị thành Scoped native AI preload blocked. Cập nhật đúng kiểu native, không bỏ cơ chế giới hạn tải trước hoặc bật gọi API không kiểm soát.
+
+Cập nhật fixture theo cấu trúc thật của APK1.3.3 và bổ sung hợp đồng ABI của constructor. Đã tái hiện đúng lỗi trước sửa; sau sửa toàn bộ nhóm host AI/TTS đạt. DeepSeek và Local đều đạt kiểm thử trên bản sao LF, không gọi API thật từ bộ kiểm thử. Giữ extension DeepSeek1.12.0/metadata32 và Local1.6.0/metadata13; không đổi API key/prompt/cache.
+
+Đã cài đè AI12.5 lên AI12.4, xác minh SHA256 của APK đang cài. Người dùng xác nhận chương từng lỗi đã mở được sau Tải lại. Giữ Premium, sửa Khám phá, tải trước TTS và các chức năng AI cũ. Chỉ NativeAiQueue thay đổi trong các helper so với AI12.4; kiểm thử vẫn chặn kiểu raw không hợp lệ.
+
+APK ký v2/v3, zipalign đạt, cùng chứng chỉ cũ. Đối chiếu25.360 lớp trong ba DEX thay đổi.8.871 tham chiếu native không thiếu;32 hợp đồng reflection đạt. Morphe áp thật đạt25 phương thức native,25.440 lớp stock/115.029 phương thức và55 helper; tài nguyên giữ nguyên trừ thư viện giải mã tương thích đã xác nhận ở bản trước.
+
+Bản Morphe1.11.1 cập nhật mục Native reader AI (vBook1.3.3). Không cần gỡ/cài lại extension. Chưa kiểm tra mọi truyện hoặc mọi nhà cung cấp; tải trước TTS không bảo đảm loại bỏ mọi khoảng chờ mạng.
+

# vBook1.3.3 AI12.4 — tải trước TTS

TTS hệ thống: xếp trước tối đa ba đoạn sau đoạn hiện tại, thay vì một đoạn. Giữ cơ chế chống xếp trùng, kiểm tra phiên phát, dừng/đổi giọng và khoảng nghỉ đoạn theo cài đặt hiện có.

TTS qua extension: nguồn quảng bá hỗ trợ tải trước được dùng bộ đệm3–6 đoạn; nguồn trả0 hoặc âm vẫn tắt tải trước. Giữ chế độ tuần tự/song song của nguồn và khóa cache âm thanh gốc. Không tự ép nguồn không hỗ trợ.

Chuẩn bị chương kế từ20% tiến độ nghe thay vì70%, qua luồng tải văn bản/chuẩn bị âm thanh có sẵn của app. Giữ giới hạn một chương kế, cờ chỉ chạy một lần, kiểm tra cuối truyện và luồng hủy/cache gốc. Việc chuẩn bị âm thanh chương kế phụ thuộc khả năng của bộ TTS. Không tự bật hàng đợi biên tập AI hay thay đổi hạn mức dịch.

Giữ Premium cục bộ, sửa Khám phá, hàng đợi/menu AI, lưu bản dịch, bảo vệ tên chương và sửa TTS đọc lặp tiêu đề từ AI12.3. Không đổi extension hoặc API key. Cùng chứng chỉ HaoDH để cài đè.

Kiểm tra:10 ca chính sách bộ đệm, kiểm tra tích hợp bộ đệm/chuẩn bị chương kế, toàn bộ nhóm host AI/TTS đạt;8.871 tham chiếu native không thiếu,31 hợp đồng reflection đạt. APK v2/v3 và zipalign đạt; đối chiếu25.360 lớp trong ba DEX thay đổi. Bộ Morphe áp thật:25 phương thức thay thế,25.440 lớp stock/115.029 phương thức kiểm chứng,55 helper giống bản dựng. Manifest/tài nguyên giữ nguyên; vẫn giữ thư viện giải mã tương thích đã xác nhận ở AI12.2.

Giới hạn: bộ đệm giúp giảm chờ, không bảo đảm âm thanh liền mạch khi mạng hoặc dịch vụ TTS quá chậm. Chưa đo khoảng gián đoạn âm thanh thực tế trên điện thoại. Bỏ qua đoạn/chương đã chuẩn bị có thể vẫn tiêu tốn lượt TTS của nhà cung cấp. Khoảng nghỉ chủ động trong cài đặt không bị xóa.


# vBook 1.3.3 AI12.3 — ARM64

Bổ sung Premium cục bộ cho trạng thái tài khoản, giao diện người dùng và nhánh chưa đăng nhập. Không thay đổi quyền hoặc hạn mức do máy chủ quản lý.

Giữ toàn bộ AI12.1: hàng đợi trong menu chương, biên tập lại, thống kê/lỗi, lưu bản dịch theo engine, mở bản dịch đã lưu, giữ vị trí đọc, bảo vệ/khôi phục tên chương và sửa TTS lặp tiêu đề. Extension DeepSeek và Local giữ phiên bản hiện tại, không thay API key.

Bao gồm sửa Khám phá của AI12.2: thay riêng thư viện giải mã nguồn ARM64 bằng thư viện từ APK chính thức 1.3.2, kiểm tra SHA256 đầu vào và đầu ra. Giữ nguyên các kiểm tra định dạng/toàn vẹn của bộ giải mã. Đã xác nhận menu và danh sách truyện Truyện CV/[APP] Wikidich trên điện thoại. Không kèm mã ghi nhật ký chẩn đoán.

APK ký v2/v3 và zipalign bằng cùng chứng chỉ HaoDH; đã cài đè thành công, người dùng xác nhận nhận Premium. Chỉ ba phương thức trạng thái cục bộ đổi so với AI12.2. Bản gốc 1.3.3 chính thức không có cổng Play installer như APKPure cũ.

Morphe1.10.2 cập nhật mục Native reader AI (vBook1.3.3), gồm AI/Premium/bộ giải mã tương thích. Đã áp thử:21 phương thức thay thế; đối chiếu25.440 lớp stock/115.029 phương thức;54 helper giống bản dựng; tài nguyên giữ nguyên trừ thư viện giải mã đã kiểm tra. Bộ vá legacy giữ nguyên phạm vi phiên bản cũ.

Giới hạn: chưa thử lại toàn bộ chức năng AI trên điện thoại sau bổ sung Premium; quyền máy chủ và hạn mức API không thay đổi. Morphe có thể dùng khóa ký khác, cần cùng khóa với APK đang cài nếu muốn cài đè.


# vBook 1.3.3 AI12.1 — sửa Khám phá không tải nội dung

Nhật ký điện thoại AI12 ghi ClassCastException: koi cannot be cast to sxi tại qoj.C khi mở nguồn trong Khám phá. Nhánh kiểm tra ngôn ngữ của bản vá đã dùng nhầm state h0 của màn khám phá; state ngôn ngữ biên tập của1.3.3 là g0. Getter ngôn ngữ cũng đã được1.3.3 thay bằng trường c.

Sửa nhánh này để chỉ đọc state biên tập khi đang chọn extension AI được hỗ trợ; kiểm tra kiểu trước khi dùng, dùng trường native c, còn nguồn khác tiếp tục nhánh gốc. Đồng thời sửa ánh xạ profile AI của lớp cha: provider W, model S, style T, ngôn ngữ Y/Z, cấu hình g0. Không sửa dữ liệu truyện, nguồn, cấu hình API hay extension.

Bổ sung kiểm tra hồi quy Khám phá/profile,31 hợp đồng reflection; sửa bộ đối chiếu để không chấp nhận nhầm getter bị bỏ qua lớp Object. Tất cả nhóm host,7.695 tham chiếu native và kiểm tra TTS đạt. APK v2/v3, zipalign và đối chiếu16.908 lớp đạt; chỉ classes.dex/classes3.dex đổi. Morphe áp thật:18 phương thức,25.440 lớp/115.029 phương thức stock và54 helper đúng bản dựng. Cùng khóa ký cũ, đã cài đè thành công lên điện thoại bằng USB. Kiểm tra Khám phá trực tiếp đang chờ mở khóa màn hình; chưa tuyên bố đã xác nhận giao diện trên thiết bị.

Morphe1.10.1 cập nhật mục Native reader AI (vBook1.3.3). Extension hiện tại giữ nguyên.

# vBook 1.3.3 AI12 — ARM64

Cập nhật từ APK ARM64 chính thức 1.3.3, versionCode35. SHA256 gốc: 7c1798e9c7e0046651ba03e55e5257ea9bb18f4a22411ae6ccf74b82700571cf; khớp cả SHA512 trong latest-android.yml. Giữ skin toàn ứng dụng và chế độ chống say xe của bản gốc.

Giữ hàng đợi AI trong menu chương, biên tập/lưu vào kho chương, mở bản dịch đã lưu, giữ vị trí đọc và bảo vệ tên chương. Bao gồm bản sửa TTS không ghép lặp tiêu đề của AI11.1. Giữ các cập nhật extension trên GitHub: DeepSeek1.12.0 và Local1.6.0; không thay cấu hình/API key.

APK ký cùng chứng chỉ các bản trước để cài đè. Morphe1.10.0 thêm mục Native reader AI (vBook1.3.3), dùng APK gốc ARM64 versionCode35; các mục1.3.2/1.3.1 và cũ giữ nguyên.

1.3.3 đổi tên lớp, bỏ getter DTO và gộp tiện ích phân tích nội dung. Đã chuyển18 phương thức trên nền stock mới; đọc trực tiếp trường native tương đương cho getter đã bỏ. Hàng đợi giữ tiện ích phân tích HTML và bỏ chú thích tương đương để tạo cache key. Các điểm coroutine và trạng thái Compose được chuyển theo biến của bản mới.

Kiểm tra: toàn bộ nhóm host queue/storage/title/anchor/startup/TTS đạt, gồm104 tình huống coroutine và kiểm tra getter mới. 7.694 tham chiếu native không thiếu;24 hợp đồng reflection và kiểm tra đúng biến stage/commit đạt. APK ký v2/v3, zipalign và đối chiếu16.908 lớp trong DEX thay đổi đạt; chỉ classes.dex/classes3.dex thay đổi, manifest/tài nguyên/thư viện native giữ nguyên. Morphe áp thật:18 phương thức,25.440 lớp stock/115.029 phương thức kiểm chứng,54 helper trùng bản dựng. Guard từ chối sai gói, phiên bản, versionCode và hàm gốc bị sửa.

140 kiểm tra extension đã đạt trên bản sao chuẩn hóa LF; kiểm tra so sánh mã của extension phụ thuộc xuống dòng LF. Không sửa nội dung extension.

Chưa kiểm tra trên điện thoại. Người dùng tự kiểm tra sau như đã thống nhất; không tuyên bố đã xác nhận runtime trên thiết bị.
