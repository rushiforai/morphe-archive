# Truy lịch sử 41 tệp Zalo ngày 20/12/2026

## Cập nhật ghi công

Hai mục `DRAWABLE_REVIEW` và `CALENDAR_REVIEW` trong bảng lịch sử đã được đối chiếu lại với mã Zalo trên `dev` tại `7ef61c4d`. Đã ghi công MrZen287 cho phần triển khai còn dùng ở `ChatBubbleGlass.java` và `VietnameseLunarCalendar.java`. Phần lịch tiếp tục ghi nguồn thuật toán Hồ Ngọc Đức và Jean Meeus. [Hồ sơ công khai](../docs/PROVENANCE_AUDIT.md#zalo-source-and-modification-notes) ghi từng mốc upstream và phần KazeXor phát triển thêm. Còn 36 ứng viên trong đợt sàng lọc ban đầu chưa được xác nhận nguồn theo từng tệp. Các số đếm bên dưới giữ nguyên theo mốc lịch sử.

[Bảng đối chiếu](zalo-lineage-19abbf7a.tsv) cố định theo [19abbf7a](https://github.com/k4z3x0r/kazexor-patches/commit/19abbf7a9596743780c2dd60c8237a4308a168b5). Chọn 41 tệp Zalo chưa đăng ký có ít nhất 10 dòng trùng theo [phương pháp sàng lọc](2026-12-20-release-source-review.md). Sau lần bổ sung này còn 38 tệp trong nhóm ban đầu chưa đăng ký. Mỗi kết quả chỉ áp dụng cho đường dẫn đã kiểm tra.

## Ba tệp được bổ sung ghi công

Đối chiếu [Nezumi-2711 tại 10a2e203](https://github.com/Nezumi-2711/morphe-patches/tree/10a2e2032c0407a5118af7db40b1a570fe12828f) ngày 05/12 lúc 09:42 UTC, [lần nhập efc20d2c](https://github.com/k4z3x0r/kazexor-patches/tree/efc20d2cc676d002cdfe096ace9eda07d65f0579) lúc 21:05 UTC cùng ngày và cây nguồn tại 19abbf7a. Số đếm là số dòng phân biệt sau lọc cùng có mặt trong các phiên bản tương ứng.

| Tệp gốc → tệp hiện tại | Nguồn và lần nhập | Cả ba cây | Bằng chứng bổ sung |
|---|---:|---:|---|
| GroupCallRecorder.java → JavaAudioCaptureSession.java | 138 | 31 | [2ee42f6a](https://github.com/k4z3x0r/kazexor-patches/commit/2ee42f6a225963e12bf70cfd02785e3a3ca3f425) chuyển cả 31 dòng ra khỏi lớp cũ khi tạo lớp mới, gồm hàng đợi, thông số kênh và bộ đệm âm thanh. |
| RecalledMessages.java → ZaloRecalledMessageKeeper.java | 71 | 17 | Tệp mới giữ cách khóa, tạo khóa tra cứu và đánh dấu tin nhắn. Còn 65 dòng chung với phiên bản liền trước lần xóa f6c50063. |
| KeepRecalledMessagesPatch.kt → RecalledMessageVaultPatch.kt | 46 | 15 | Tệp mới giữ cách nhận diện hai sự kiện và thứ tự xử lý. Còn 38 dòng chung với phiên bản liền trước lần xóa f6c50063. |

Hai tệp sau được thêm tại [6e502c2f](https://github.com/k4z3x0r/kazexor-patches/commit/6e502c2f). Chỉ bổ sung nguồn, ngày và người sửa trong phần đầu ba tệp. Giữ nguyên thông báo bản quyền hiện có. Đã cập nhật sổ đăng ký và bỏ nhận định toàn bộ phần ghi âm Java là mã riêng.

## Giới hạn của 38 trường hợp còn lại

- LATER_PATH (22) — đường dẫn ứng viên xuất hiện sau đường dẫn KazeXor. Chưa xác định các tiền thân đổi tên hoặc nguồn chung.
- ANDROID_UI (6) — các dòng đối chiếu chủ yếu dựng hộp thoại, bố cục và kiểu chữ Android. Chưa đủ dấu hiệu nhận diện riêng.
- LOCAL_HISTORY (4) — so với lần nhập efc20d2c, ZaloRecalledVaultStore và NotificationHistory trùng lần lượt 58 và 41 dòng với RecallHistory. ZaloRecalledVaultStudio và NotificationHistoryPage trùng 33 và 67 dòng với RecallHistoryPage. Hai tệp tiền thân không có cùng tên tại mốc Nezumi đã kiểm tra. Cần tìm nguồn trước lần nhập.
- DRAWABLE_REVIEW và CALENDAR_REVIEW — đã tìm thấy phần xử lý trường drawable và lịch âm tương tự ở MrZen287 trước thời điểm nhập. Cần xác minh đường chuyển mã và phân biệt công thức chung với phần triển khai. Xem [phân tích từng mốc](2026-12-20-release-source-review.md).
- LOCK_REVIEW, SCROLLER_REVIEW và hai ANCHORS_REVIEW — cần đối chiếu thêm phần quản lý trạng thái khóa, thanh cuộn và các mẫu nhận diện phương thức. Chưa gán tác giả từ những dòng Android hoặc chữ ký Zalo giống nhau.

## Cách đọc lại

Trong mỗi kho, dùng Git log với `--no-renames --diff-filter=A --format="%H %ct"` tại mốc đã ghim và giới hạn theo đường dẫn. Lấy dòng cuối của lịch sử trả về cho localFirst và upstreamFirst. Dùng thời điểm commit UTC. Tìm phiên bản chạm đường dẫn nguồn trước khi thêm tệp cục bộ bằng `git log -1 --before=@<giây> <mốc> -- <đường dẫn>` với thời gian cục bộ trừ một giây.

priorMatches so sánh phiên bản trước đó với lần thêm cục bộ. snapshotMatches so sánh hai mốc ghim. Các cột Run là độ dài đoạn khớp liên tiếp dài nhất sau lọc bằng SequenceMatcher với autojunk tắt. Dấu gạch ngang nghĩa là chưa tìm thấy mốc trước đó. Thời gian commit không xác nhận thời gian công bố hoặc hướng sao chép.

Kiểm thử mới phát hiện năm sai lệch trước đây có thể lọt qua bước rà soát, gồm thiếu đăng ký, trùng đường dẫn, sai tổng, đường dẫn trống và tệp biến mất. Không thay đổi điều kiện chặn phát hành Locket.
