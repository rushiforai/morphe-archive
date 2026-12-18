# Cập nhật tài liệu công khai ngày 17/12/2026

Nhánh đích là `dev`. Phạm vi gồm hướng dẫn chọn bản phát hành, danh mục tra cứu, hình ảnh nhận diện, lộ trình và kiểm tra liên kết. Không thay đổi bản vá, ứng dụng hay khóa ký. Danh mục web đọc dữ liệu từ thẻ ổn định và tách trạng thái thử trên thiết bị khỏi phiên bản mục tiêu.

Kiểm tra bằng `python .github/scripts/generate_patches_readme.py --check`, `python scripts/check_docs.py` và `python .github/check_public_docs.py`. Xem kết quả kiểm thử bản dựng trong GitHub Actions của lần đẩy mã tương ứng. Nếu cần hoàn tác, dùng git revert cho thay đổi tài liệu và triển khai lại bản website trước đó.
