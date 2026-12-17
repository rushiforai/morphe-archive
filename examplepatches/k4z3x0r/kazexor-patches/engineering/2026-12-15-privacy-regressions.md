# Kiểm tra riêng tư và hồi quy ngày 15/12/2026

Mốc đối chiếu ban đầu là dev.7. Đã đồng bộ thêm thay đổi đến aed4a63f. Không sửa khóa ký hay nhánh ổn định.

- Messenger #245 và #246 cần kiểm tra trên máy báo lỗi. Dùng dữ liệu giả để thử khóa hội thoại trống, quá dài, đổi hội thoại, số chưa đọc về 0 và 900 hội thoại liên tiếp. Giới hạn bộ nhớ tạm không phải là kết quả đo RAM trên máy.
- Zalo #244 cần đối chiếu độ tương phản trên cả hai giao diện. Thử ghi nhật ký khi tắt và bật, mở ghi chú phát hành dài và chọn phông từ ứng dụng Tệp.
- Kiểm tra đường dẫn video, nguồn tài liệu và dữ liệu nhật ký. Chỉ dùng mã truy cập giả khi thử chuyển hướng HTTP.
- Kiểm thử trên máy phát triển không xác nhận mức tiêu thụ pin, thời gian khởi động hoặc hết treo trên thiết bị khác. Giữ các báo lỗi mở.
- Đối chiếu kết quả CodeQL với 87 cảnh báo trước đợt này sau khi GitHub quét xong. Không tắt quy tắc. Nếu có hồi quy, hoàn tác commit trên dev, chạy lại CI và đối chiếu chữ ký cùng SHA-256 trước khi dùng gói đã phát hành.

## Xác minh sau phát hành

Nguồn `37f4e072` đã qua CI và quét CodeQL trên nhánh và PR. Đối chiếu mã cảnh báo cho thấy số đang mở trên dev giảm từ 87 xuống 71, gồm 22 mức cao và 49 mức trung bình. Không dập cảnh báo hoặc kết luận các báo lỗi thiết bị đã hết.

Đã tải lại [v1.153.0-dev.8](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.153.0-dev.8), xác minh thẻ `fed8ae38`, nguồn, chứng thực GitHub, danh mục 893 bản vá và gói 33.714.866 byte. SHA-256 là `ca03db173381e8569d93f225085080913a766f136b112258fa8f1d944ef1e769`. Giữ v1.152.0 làm mốc ổn định.

Kiểm thử bổ sung dùng chuỗi giả đã tái hiện việc trích mã nguồn trong cảnh báo phụ làm lộ lại giá trị đã che. Chỉ ghi vị trí và mã kiểm tra thay vì chép nội dung dòng. Sửa ưu tiên #245 thành P1 theo nhãn GitHub. Các thay đổi này thuộc bộ kiểm tra và hồ sơ kỹ thuật, không thay đổi gói Android.
