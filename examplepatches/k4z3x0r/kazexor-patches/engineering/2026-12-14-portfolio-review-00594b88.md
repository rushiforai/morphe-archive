# Rà soát KazeXor Patches ngày 14/12/2026

**Khuyến nghị tạm hoãn phát hành bản đang sửa trên máy.** Hai kiểm tra đã thất bại vì dữ liệu không đồng bộ. Cổng phản hồi còn có thể báo gửi thành công khi cả hai nơi nhận đều gặp lỗi.

## Phạm vi và phiên bản

Đánh giá trên bản sao của `dev` tại `00594b88`, gồm 38 tệp sửa, 18 tệp xóa và 10 tệp mới chưa được Git theo dõi. Đã kiểm tra lại các tệp đầu vào so với bản sao. Không sửa mã ứng dụng, thay đổi nhánh, ký gói hay gửi báo cáo ra ngoài.

| Nguồn | Ứng dụng | Bản vá |
| --- | ---: | ---: |
| Mã Kotlin local và kết quả xuất danh mục từ các lớp đã biên dịch | 9 | 809 |
| `patches-list.json` local | 9 | 808 |
| Bảng tự sinh trong README local | 9 | 831 |
| Huy hiệu README local | 8 | 524 |
| Phần tổng hợp trong `engineering/APPLICATION_REGISTRY.json` | 5 | 280 |
| [Bảng README trên dev tại fcee1180](https://github.com/k4z3x0r/kazexor-patches/blob/fcee11806a36a33979cff31d15c167b30627af68/README.md) | 9 | 832 |

Nhánh từ xa thay đổi trong khi rà soát. Các con số trên thuộc từng bản riêng. `git cherry` xác định thay đổi của commit Spotify local đã có bản tương đương trên nhánh từ xa. Nên lưu toàn bộ thay đổi local kể cả tệp mới trước khi đồng bộ. Xuất lại danh mục từ bản build hoàn chỉnh rồi dùng nó để sinh bảng, huy hiệu và số tổng, giữ riêng bằng chứng thử máy theo phiên bản. Không sửa tay JSON tự sinh.

**Cập nhật sau đợt kiểm thử.** Trong lúc rà soát, mã Instagram và tài liệu tiếp tục thay đổi. Quét lại theo biểu thức của `PatchNameOriginalityTest` cho 810 tên trong mã và 808 trong JSON. Hai mục chênh lệch là `Instagram Custom Launcher Icon` và `Restore Spotify APK signature trust`. Các số liệu kiểm thử bên dưới chỉ áp dụng cho bản sao ban đầu. Với mã mới trong `InstagramWave4SystemAndApkPatches.kt:219–230`, cần kiểm tra định dạng và kích thước ảnh đầu vào trước khi ghi. Hiện mã kiểm tra dung lượng rồi sao chép cùng một tệp vào cả đích PNG lẫn WebP mà không chuyển định dạng. Chưa thử đóng gói thay đổi này.

## Các việc cần làm trước phát hành

1. **Bảo vệ dữ liệu và tránh mất phản hồi.** Trong `feedback-worker/worker.js` dòng 193–224, 389–415 và 438–473, Worker đưa thông tin liên hệ, mô tả và phần log đính kèm vào nội dung Issue. Thử bằng dữ liệu giả với toàn bộ kết nối ngoài được mô phỏng đã xác nhận hai trường liên hệ và log xuất hiện trong yêu cầu tạo Issue. Chưa có bằng chứng về việc lộ dữ liệu thực tế. Nên lọc tại Worker, tách thông tin liên hệ khỏi Issue công khai và cho người gửi xem trước nội dung công khai. Khi cả hai đích trả 503, Worker vẫn trả HTTP 200 với `ok=true`. Lần gửi lại trả `duplicate=true` và không thử giao lại. Chỉ xác nhận sau khi một đích nhận thành công hoặc hàng đợi bền vững ghi nhận. Kiểm thử cả tình huống lỗi một phần và gửi lại.
2. **Đồng bộ tên và danh mục.** `PatchNameOriginalityTest.kt:108` mong đợi 808 nhưng đếm được 809. Mục thiếu trong JSON là `Restore Spotify APK signature trust`. Đây là lỗi số lượng, không phải phát hiện trùng tên. Tại `docs/FEATURE_GAP_MATRIX.json` dòng 3016 và 3076, thay hai tên Netflix cũ bằng `Keep Screen Awake, Brightness & Controls Timeout` và `Player Orientation & System Rotation Lock`. Thử riêng hai thay đổi trên bản sao đã đưa số lỗi của `feature_gap_gate.py --root . --strict` từ 2 về 0. Nên so sánh tập tên theo ứng dụng với danh mục sinh từ cùng lần build.
3. **Chặn phát hành khi kết quả kiểm tra chưa đáng tin cậy.** `scripts/npm_security_gate.py:17–51` báo 0 ở mọi mức và thoát thành công dù npm gặp ENOTFOUND, mã thoát 1 và `counts={}`. Cần trả lỗi riêng nếu thiếu dữ liệu hoặc npm báo lỗi kết nối. `.github/workflows/release.yml` và CI cùng chạy khi push, không có điều kiện đợi CI thành công cho cùng SHA. Đã thấy hai workflow chạy đồng thời trên [59d63804](https://github.com/k4z3x0r/kazexor-patches/commit/59d63804af7d565547e8301703b75356f1add4cb). Chỉ cấp quyền phát hành và khóa ký cho bước phát hành trên nhánh hợp lệ sau khi các kiểm tra của đúng SHA đã qua.
4. **Sửa số liệu Google Photos.** `PhotosBackupHealthMonitor.java:519–594` cộng kết quả từ mọi CSDL `gphotos*.db`. Truy vấn dự phòng bỏ cả điều kiện trạng thái và phép loại trùng, ngay cả khi truy vấn đầu chạy thành công nhưng rỗng. Với SQLite trong bộ nhớ, ba dòng có trạng thái khác 0 cho kết quả 0 rồi 3. Chỉ dùng phương án dự phòng khi xác định lược đồ không hỗ trợ, giữ nguyên kết quả rỗng hợp lệ và tránh dùng số cũ sau khi đổi tài khoản. Thử lại với hai tài khoản và thư viện rỗng trên máy thật.
5. **Kiểm tra hai tính năng Netflix mới trước khi quảng bá.** `NetflixPlayerToolbox.java:136–147,213–216` đọc `nf_last_title` nhưng không tìm thấy đoạn ghi khóa này. `NetflixTraktScrobbler.java:43–55` bỏ qua tiêu đề rỗng. Công thức chia vị trí mili giây cho 36.000 mặc định thời lượng 60 phút, nên ở phút 30 của phim dài 120 phút sẽ tính 50% thay vì 25%. Cần dùng thời lượng thật và chỉ báo đã kết nối sau khi xác thực. `NetflixAiSubTranslator.java:77–154,222–244` mở luồng theo câu phụ đề, giữ chuỗi rỗng trong cache khi lỗi và chỉ cập nhật cache khi có kết quả. Cần giới hạn đồng thời, thử lại có giới hạn, kiểm tra phụ đề còn hiển thị, giải thích việc gửi văn bản cho dịch vụ ngoài và bảo vệ khóa API cùng token Trakt khi lưu.

## Độ phủ kiểm tra

Hai script `support_center_gate.py:26` và `feature_gap_gate.py:83` chỉ yêu cầu Locket, Maps, Netflix, Photos và Zalo. Cần bổ sung bốn ứng dụng còn lại hoặc ghi rõ phần chưa áp dụng. `ExtensionBridgeVerificationTest.kt:76–97,236` vẫn cho phép tối thiểu bốn tệp MPE. Nên kiểm tra đủ tên module thay vì chỉ đếm tệp.

| Module | Bản vá theo mã local | Kiểm thử Java đạt khi chạy riêng |
| --- | ---: | ---: |
| Facebook Lite | 50 | 8 |
| Instagram | 250 | 22 |
| Locket | 65 | 167 |
| Maps | 50 | 58 |
| Messenger | 200 | 52 |
| Netflix | 50 | 75 |
| Photos | 35 | 114 |
| Spotify | 48 | 30 |
| Zalo | 61 | 509 |
| shared-ui | — | 42 |
| **Tổng** | **809** | **1.077** |

Số bài kiểm thử không thể hiện tỷ lệ tính năng đã được xác minh. Đã rà 34 Issue mở và các bình luận liên quan. Ưu tiên thử lại lỗi văng [Zalo #156](https://github.com/k4z3x0r/kazexor-patches/issues/156), màn hình trống [Spotify #179](https://github.com/k4z3x0r/kazexor-patches/issues/179), đăng nhập [Maps #180](https://github.com/k4z3x0r/kazexor-patches/issues/180) và [Locket #170](https://github.com/k4z3x0r/kazexor-patches/issues/170). Trạng thái mở không chứng minh lỗi vẫn tồn tại ở bản mới nhất.

## Bằng chứng và giới hạn

- **PASS** cho kiểm tra chất lượng mã, nguồn gốc, bản địa hóa, kiểm kê tương thích và return hooks. Có 245 locale chưa có bản ghi duyệt thủ công. Hai cảnh báo MEDIUM tại `StructuralFlagHookEngine.kt:367,401` đều có kiểm tra `isParamIntact(0)` trước đó. Chưa xác nhận lỗi runtime tại hai điểm này.
- **PASS** cho 7 ca Worker có sẵn và 6 nhóm kiểm thử native trên máy phát triển. Hai thử nghiệm bổ sung ở Worker dùng dữ liệu giả và chặn mọi yêu cầu mạng.
- **PASS** cho 1.077 bài Java chạy trực tiếp bằng JDK 21, Android SDK và JUnit 4, loại các tệp phụ thuộc Robolectric. Kotlin biên dịch riêng được. JUnit 5 chạy trực tiếp đạt 164/166 với tài nguyên nguồn. Dùng thêm 9 MPE có sẵn đạt 165/166, còn lỗi đếm 808/809. MPE có sẵn chưa được xác minh là sinh từ đúng bản đang sửa.
- **BLOCKED** với bản build Gradle đầy đủ do tiến trình worker không kết nối được qua loopback. Chưa xác minh AnimalSniffer cho gói hoàn chỉnh và chưa lấy được dữ liệu npm audit. **NOT_RUN** với Morphe CLI trên APK gốc, Robolectric và kiểm thử thiết bị. Chưa có kết luận tương thích trên máy không root cho bản đang sửa.
