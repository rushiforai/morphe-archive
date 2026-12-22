# Đối chiếu lịch sử và bản dịch Locket ngày 20/12/2026

[Bảng 99 phép đối chiếu](locket-chronology.tsv) so sánh 11 đường dẫn lịch sử ở lần thêm đầu tiên và 22 tệp tại [lần viết lại 7fc19aeb](https://github.com/k4z3x0r/kazexor-patches/commit/7fc19aeb239cb7d7224d3ad7b6d86c1eec8a5e11) với ba cây mã có trước từng mốc.

## Phương pháp

- Với 11 đường dẫn trong historicalAttribution, truy vấn `git log --no-renames --diff-filter=A --format=%H` từ phiên bản đã ghim theo từng đường dẫn và dùng dòng cuối. Với 22 tệp tại lần viết lại, dùng cùng mốc 7fc19aeb kể cả khi đường dẫn đã tồn tại.
- Trong lịch sử [toidicakhia](https://github.com/toidicakhia/morphe-app-patches/tree/d7bef8e20202db7e930a3a9f2de481f7b140a549) và [RyuuseiAkira](https://github.com/RyuuseiAkira/locket-patches/tree/e06358319609defb765e98fba2b85e7d6976c00c), dùng `git rev-list -1 --before=@<giây> <mốc>` với thời điểm commit cục bộ trừ một giây. Với KazeXor dùng cha thứ nhất của commit được xét. Bảng ghi đầy đủ mã commit. Đây là thứ tự theo Git, không chứng minh thời điểm công khai.
- Xét mã Java và Kotlin thuộc các thư mục Locket trong extensions và patches, bỏ đường dẫn test. Dùng bộ lọc dòng của [compare_locket_sources.py](../scripts/compare_locket_sources.py). totalShared đếm dòng phân biệt có mặt ở bất kỳ tệp đối chiếu nào. bestShared ghi số dòng chung cao nhất với một tệp. Nếu hòa, chọn đường dẫn đầu tiên theo thứ tự từ điển.

## Kết quả

- LocketUsernameLookup ở 4dffbd4a có 11/81 dòng chung với tệp cùng tên trong [a7308337](https://github.com/toidicakhia/morphe-app-patches/tree/a7308337aebbad53b70b13a27d61db529e434d58), gồm xử lý phản hồi JSON. Giữ thông báo lịch sử. Đối chiếu bản muộn hơn chỉ thấy ba dòng chung và không thay thế được mốc này.
- LocketCameraStudioEngine tại lần viết lại có tối đa một dòng trùng trên từng tệp với mỗi cây nguồn. Dòng trùng với LocketSettings là xử lý ngoại lệ định dạng số. Không dùng phép đo này để khẳng định nguồn gốc độc lập.
- Tệp sinh AuroraAppL10nGenerated giữ cả 1.982 dòng phân biệt từ cây cha 717b2923. Trong số đó 52 dòng trùng với LocketPatchOption trong bản RyuuseiAkira đã ghim. Tại dbc59be0, cả 30 chuỗi tiêu đề và mô tả đang hiển thị đều thiếu trong bảng tra nguyên câu cũ. Vì vậy cần phân biệt phần mã đã thay với dữ liệu dịch đi kèm.

## Thay đổi và kiểm tra

Gói mới lấy 50 tiêu đề, 50 mô tả và bảy tên mục hiện hành từ LocketPatchFeature. Đã chỉnh mô tả của 15 công tắc theo đường xử lý thực tế. Ví dụ, chỉnh cỡ chữ không còn được quảng bá là nhập tệp phông chữ, đặt giờ yên lặng không còn được mô tả là tắt riêng từng người.

Dùng dịch máy Google Translate cho các chuỗi giao diện, giữ lại giá trị đã có trong bộ nhớ đệm. Các bản dịch chưa được người bản ngữ duyệt. Chạy `python scripts/build_all_apps_l10n.py --app locket --emit-only` để dựng lại ngoại tuyến. Hai lần sinh tại cùng môi trường cho cùng SHA-256 tệp Java. Dữ liệu nén giảm từ 1.204.861 xuống 177.922 byte. Lịch sử Git và bộ nhớ đệm dùng chung vẫn giữ dữ liệu cũ.

Kiểm thử mới thất bại với gói cũ có 1.125 khóa. Gói mới có đủ 107 khóa ở 60 mã ngôn ngữ, gồm ba biến thể vùng. Kiểm tra 1.800 lượt tra cứu qua AuroraI18n cho 30 chuỗi đang hiện và kiểm tra riêng zh-TW, zh-HK, zh-CN, vi, en. Đây là đối chiếu cấu trúc và đường tra cứu. Không đánh giá chất lượng ngôn ngữ hoặc toàn bộ giao diện.

Gradle, kiểm tra API 26 và 750 bài JUnit đạt. Morphe áp dụng đúng 48 bản mặc định trên Locket 2.6.0 (684). Bản thử có SHA-256 MPP `dfcee859633b25be5d3aef208927cb3e6f9eca52036cd01f860cbda48b94aa45`. Việc thay gói dịch không giải quyết toàn bộ lịch sử nguồn hoặc thay đổi phân loại UNVERIFIED.

## Kiểm tra đường hiển thị

Trên máy ảo API 35, sau khi thay gói dịch nhưng trước khi sửa bộ lấy nhãn, chọn tiếng Pháp vẫn cho 0/15 tiêu đề và 0/15 mô tả tiếng Pháp. Bộ lấy nhãn đã truyền mã nội bộ vào tham số ngôn ngữ. Kiểm thử hồi quy tái hiện lỗi với Text size thay cho Taille du texte. Bản sửa dùng ngôn ngữ người dùng chọn, tải lại lựa chọn đã lưu khi mở trang cài đặt và kiểm tra cả tìm kiếm.

Gói có 6.420 ô dữ liệu. 462 ô còn giống nguyên văn tiếng Anh, gồm một số tên nhóm, nhãn kỹ thuật và mục chưa hiển thị. Trong phạm vi 30 chuỗi của 15 công tắc có đường xử lý, không ô nào của 60 mã ngôn ngữ trùng nguyên văn tiếng Anh. Khác chuỗi không chứng minh dịch đúng.

Sau khi sửa, UI Automator xác nhận 15/15 tiêu đề và 15/15 mô tả tiếng Pháp trong Locket 2.6.0 (684) trên máy ảo API 35. Dừng tiến trình rồi mở lại trang cài đặt vẫn giữ Français. Nhập truy vấn tiếng Anh `text size` trả về `Taille du texte`. Một số nút và gợi ý tìm kiếm ngoài danh sách công tắc còn dùng tiếng Anh. Đã xác minh mã băm APK trước khi gỡ bản thử và tắt máy ảo.
