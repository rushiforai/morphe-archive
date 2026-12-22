# Locket 1.x — Ghi công và phạm vi rà soát

KazeXor ghi nhận đóng góp trong các phiên bản Locket trước đây từ [toidicakhia/morphe-app-patches](https://github.com/toidicakhia/morphe-app-patches/tree/d7bef8e20202db7e930a3a9f2de481f7b140a549) và [RyuuseiAkira/locket-patches](https://github.com/RyuuseiAkira/locket-patches/tree/e06358319609defb765e98fba2b85e7d6976c00c). Xem [thông báo bản quyền](../THIRD_PARTY_NOTICES.md) và [GPL](../LICENSE). Tuyên bố độc lập tuyệt đối trước đây được rút lại. Bảng tra tính năng trong cây hiện tại có phân loại **VERIFIED_UPSTREAM_DERIVED**. Xem [bằng chứng theo tệp](../engineering/2026-12-20-locket-current-lineage.md). Các trạng thái UNVERIFIED dưới đây ghi lại từng đợt rà soát trước. Việc kiểm kê các bản cũ vẫn tiếp tục. Bản sửa này chưa thay đổi các gói đã tải lên.

## Lịch sử thay đổi của KazeXor

| Ngày theo Git | Bản sửa | Phạm vi |
|---|---|---|
| 06/12/2026 | [0f6faa4f](https://github.com/k4z3x0r/kazexor-patches/commit/0f6faa4f) | Ghi nguồn trong hộp thoại và mã camera |
| 07/12/2026 | [c2d99276](https://github.com/k4z3x0r/kazexor-patches/commit/c2d99276) | Bỏ ghi nhận trong giao diện và thêm kiểm thử phủ định tên |
| 10/12/2026 | [cffadd13](https://github.com/k4z3x0r/kazexor-patches/commit/cffadd13) | Bỏ chú thích về nguồn cảm hứng trong mã camera |
| 18/12/2026 | [262b1a14](https://github.com/k4z3x0r/kazexor-patches/commit/262b1a14) | Khôi phục ghi nhận trong mười tệp Locket |
| 18/12/2026 | [7fc19aeb](https://github.com/k4z3x0r/kazexor-patches/commit/7fc19aeb) | Thay bộ Locket cũ bằng bộ 2.6.0, thêm kiểm thử cấm tên |
| 19/12/2026 UTC | [3405ac51](https://github.com/k4z3x0r/kazexor-patches/commit/3405ac51) và bản sửa ghi công | Bỏ hai tên khỏi kiểm thử, bổ sung ghi công lịch sử và thu hồi tuyên bố chưa đủ bằng chứng |

## Kiểm kê và thứ tự xử lý

[Sổ phát hành](../engineering/locket-credits.tsv) gồm 380 thẻ, 375 bản công bố và 5 thẻ không có bản công bố tại thời điểm kiểm tra. Đã đối chiếu 375 mã SHA-256 của MPP với GitHub và kiểm tra phần mở rộng Locket trong từng gói. Có 42 gói chứa URL dự án. Trong 333 gói còn lại, 270 thẻ có dấu hiệu kiểm thử phủ định tên và 63 thẻ không có dấu hiệu này. Chuỗi trong DEX không xác nhận giao diện thực tế.

[Bảng theo phiên bản](../engineering/locket-release-review.tsv) đối chiếu đúng 11 đường dẫn trong [sổ nguồn gốc](provenance-registry.json). Các nhóm dưới đây loại trừ lẫn nhau.

| Ưu tiên | Số bản | Phạm vi kiểm tra thủ công |
|---|---:|---|
| 1 | 56 | Có tệp, thiếu tên dự án trong cả tệp được xét và NOTICE |
| 2 | 192 | Có tệp, tên xuất hiện trong NOTICE nhưng không thấy trong các tệp được xét |
| 3 | 116 | Có ghi nguồn trong ít nhất một tệp. Đối chiếu bản quyền, ngày sửa, giấy phép và thông báo đi kèm |
| 4 | 11 | Không có đường dẫn đã ghim. Kiểm tra đổi tên, tách tệp và mã thay thế, bao gồm v1.159.1-dev.2 |

Không phát hiện dòng chứa đồng thời từ copyright và tên toidicakhia trong 11 đường dẫn được xét. Phép tìm này bỏ sót thông báo nhiều dòng và các tệp khác. Không dùng số liệu để kết luận số vụ vi phạm.

[Đối chiếu mã](../engineering/locket-source-review.tsv) xét 11 tệp lịch sử và 22 tệp hiện hành. So sánh các dòng khác nhau dài từ 40 ký tự sau khi bỏ khoảng trắng hai đầu, loại dòng chú thích, import và package. Các điểm trùng gồm thao tác giao diện Android, đọc JSON và xử lý dấu JPEG. Cần xem lại ngữ cảnh LocketUsernameLookup và LocketCameraStudioEngine. Mốc upstream d7bef8e2 chỉ là bản so sánh, có thể ra sau mã được xét. Phương pháp này không xác định tác giả hoặc loại trừ việc chuyển mã.

## Điều kiện rà soát lại các gói lịch sử

Đối chiếu từng nhóm tệp với phiên bản upstream tại thời điểm tích hợp, giữ thông báo bản quyền, giấy phép, miễn bảo hành và ngày sửa thích hợp. Kiểm tra khả năng nhận đúng mã nguồn tương ứng gồm cả tập lệnh dựng gói. Ghi kết quả và đường dẫn đính chính theo từng phiên bản. Nếu không thể xác nhận hoặc khắc phục, trình chủ kho quyết định rút gói liên quan. Giữ thẻ, lịch sử và bằng chứng. Chỉ cập nhật phân loại khi đã đủ bằng chứng.

## Tái kiểm tra

Dùng kho KazeXor đủ lịch sử và bản lưu ZIP tạo bằng Git từ kho upstream.

~~~sh
git -C ../morphe-app-patches archive --format=zip -o ../locket-upstream.zip d7bef8e20202db7e930a3a9f2de481f7b140a549 -- extensions patches
python scripts/compare_locket_sources.py ../locket-upstream.zip
python scripts/locket_release_review.py --cache ../mpp-cache
python scripts/check_locket_credits.py
~~~

Bỏ tùy chọn `--cache ../mpp-cache` nếu chỉ kiểm tra cây Git. Lệnh cuối dùng gói đã biên dịch trong patches/build/libs. Đối chiếu URL và bản quyền trong gói là một kiểm tra bổ sung. Việc phê duyệt phát hành vẫn phụ thuộc vào sổ nguồn gốc.

## Đối chiếu bổ sung ngày 20/12/2026

[Bảng 56 bản ưu tiên](../engineering/locket-priority.tsv) ghi mã commit, liên kết nguồn, mã đối tượng Git của NOTICE và LICENSE, cùng số tệp dựng gói đã kiểm tra. Tái tạo bằng `python scripts/locket_priority.py` với đủ thẻ Git. 56 bản dùng chung 11 đối tượng mã nguồn tại các đường dẫn đã xét. Cả 56 có gradlew, settings.gradle.kts và patches/build.gradle.kts. Sự hiện diện của ba tệp chưa chứng minh khả năng dựng lại gói.

So từ khai báo package đến cuối tệp với các mốc trong sổ nguồn gốc, bảy tệp khớp hoàn toàn. Ba tệp LocketAccentColorEngine.java, LocketUsernameLookup.java và Wave9HermesRewriter.kt chỉ khác một dòng chú thích mỗi tệp. CapCameraPhotoResolutionPatch.kt khác cả phần triển khai. Đây là so sánh giữa hai mốc KazeXor, không phải phép đo mức sao chép từ dự án khác. Ghi công bổ sung trong ghi chú phát hành không thay đổi mã hoặc tệp nhị phân cũ.

Đợt đầu kiểm tra 198 tệp. [Đối chiếu lịch sử Zalo](../engineering/2026-12-20-zalo-lineage.md) bổ sung ba tệp, nâng tổng số lên 201. Đã bổ sung ba ghi nhận nguồn trung gian của Zalo sau khi đối chiếu mã đối tượng tại [Nezumi-2711](https://github.com/Nezumi-2711/morphe-patches/tree/10a2e2032c0407a5118af7db40b1a570fe12828f). Kiểm tra tự động yêu cầu từng địa chỉ đã đăng ký xuất hiện ở đầu tệp. Không suy ra toàn bộ nguồn lịch sử đã được xác định.

## Đối chiếu bản phát hành và thông báo trong gói

[Bảng 375 bản phát hành](../engineering/release-source-inventory.tsv) đối chiếu mã commit của 380 thẻ từ xa, ID bản phát hành, tên tài sản, SHA-256 trên GitHub và SHA-256 của từng tệp MPP đã tải về. Cả 375 cây Git có LICENSE, NOTICE và bảy tệp cấu hình hoặc tập lệnh dựng gói được liệt kê trong [công cụ kiểm tra](../scripts/release_source_inventory.py). Có 257 cây chứa THIRD_PARTY_NOTICES.md. Bảy tệp chỉ là điều kiện đầu vào, chưa chứng minh mã nguồn đầy đủ hoặc dựng lại thành công.

Khi xét tên mục trong MPP theo các tiền tố LICENSE, NOTICE, THIRD_PARTY_NOTICES và COPYING, 262 gói không có mục khớp. 113 gói còn lại chỉ có giấy phép AndroidX Car. Phép đo này không xét chuỗi trong DEX, giao diện hay tài liệu phân phối riêng. Không dùng các số liệu này để kết luận vi phạm.

Trong ghi chú GitHub, 56 bản có liên kết dạng `/tree/<commit đầy đủ>`. 370 bản nhắc tới cả hai tên nguồn lịch sử. Năm bản còn lại là v1.159.0, v1.159.0-dev.1, v1.159.0-dev.2, v1.159.1-dev.1 và v1.159.1-dev.2. Đây là các bản sau thay đổi cấu trúc Locket. Cần đối chiếu riêng trước khi mô tả phạm vi kế thừa.

Tái tạo với kho Git đầy đủ lịch sử và thư mục lưu MPP gốc bằng `python scripts/release_source_inventory.py --cache <thư-mục>`. Có thể truyền nhiều thư mục. Chương trình dừng nếu danh sách bản phát hành thay đổi hoặc nếu tệp MPP, mã băm, tên tệp, mã thẻ hay ID phát hành không khớp.

Bản dựng phục vụ rà soát đóng gói LICENSE, NOTICE, THIRD_PARTY_NOTICES.md và licenses/Liquid-Glass-Android-MIT.txt trong META-INF. Kiểm tra mỗi mục có đúng một bản sao và trùng từng byte với tệp nguồn của lần dựng đó. Không sửa các gói đã phát hành. Trạng thái Locket vẫn là UNVERIFIED.

## Bổ sung đối chiếu theo thời điểm

[Báo cáo 99 phép đối chiếu](../engineering/2026-12-20-locket-chronology.md) lần theo 11 đường dẫn lịch sử và 22 tệp tại mốc viết lại. Dữ liệu dịch cũ đã được thay trong bản rà soát. Giữ nguyên phân loại UNVERIFIED và điều kiện kiểm tra trước khi phát hành.

[Đối chiếu đầu và thân tệp](../engineering/2026-12-20-historical-headers.md) xác định 22 thẻ chỉ ghi nguồn trong thân tệp và hai dẫn chiếu trực tiếp đến bản sửa upstream.

## Kết quả dựng lại ngày 20/12/2026

[Bảng kết quả 375 bản](../engineering/release-rebuild-results.tsv) ghi commit, SHA-256 công bố và dựng lại, số mục, tệp khác biệt và việc có lưu mã băm từng mục hay không. Đã đối chiếu các thẻ GitHub và nhật ký dựng bằng Gradle ngoại tuyến với các phụ thuộc đã lưu. Tổng cộng 991.988 lượt mục trong MPP, không thiếu hoặc dư mục. Sáu bản chỉ khác trường Timestamp trong manifest. 369 bản còn khác LF và CRLF ở 1.558 lượt tệp văn bản. Không ghi nhận khác biệt nội dung DEX, MPE, class hoặc thư viện .so. Mã băm toàn gói khác bản công bố ở cả 375 bản. Có 365 bản lưu thêm mã băm từng mục khác biệt.

Các phép so sánh này không chứng minh khả năng tải đủ phụ thuộc từ môi trường trống. Trong 375 MPP lịch sử, 113 gói có tệp giấy phép AndroidX Car App, 262 gói không có mục mang tên thông báo được tìm trong phép kiểm kê. Không gói nào có đầy đủ các tệp thông báo của [bản sửa hiện tại](MORPHE_NOTICES.md). Không thay đổi tài sản cũ hoặc kết luận về quyền phân phối chỉ từ tên tệp.

## Đối chiếu toàn tệp trên 375 bản công bố

[Bảng theo đường dẫn và thẻ](../engineering/locket-normalized-matches.tsv) bao gồm các cặp có phần văn bản chuẩn hóa trùng nhau. Truy từ thẻ về commit KazeXor bằng [sổ phiên bản](../engineering/locket-release-review.tsv). Với hai bản sao Git đầy đủ, chạy từ thư mục gốc dự án.

~~~sh
python scripts/locket_normalized_matches.py ../morphe-app-patches ../locket-patches --check
~~~

Xét 109.157 lượt tệp Java và Kotlin trong thư mục mã chính của phần mở rộng và bản vá Locket. Với mỗi commit KazeXor, chọn commit có thời gian gần nhất không muộn hơn nó trên chuỗi cha thứ nhất của mỗi mốc đối chiếu. Bỏ khoảng trắng đầu cuối từng dòng, dòng trống, dòng bắt đầu bằng //, package hoặc import. So SHA-256 theo thứ tự các dòng còn lại khi có ít nhất 20 dòng. Không loại bình luận khối.

Có 1.772 cặp thuộc 38 đường dẫn KazeXor trên 122 thẻ trùng với RyuuseiAkira theo tiêu chí trên. Ví dụ tại v1.0.0, Wave4Phase2Rewriter.kt có 3.400 dòng sau chuẩn hóa trùng với [mốc 26581ba3](https://github.com/RyuuseiAkira/locket-patches/tree/26581ba382c4b62ab241ee4021f962f8e5072a91). Không thấy cặp trùng toàn tệp với toidicakhia. Phép so bỏ sót mã đã sửa hoặc tách tệp. Những thẻ không có trong bảng vẫn cần đối chiếu từng phần.

[Thông báo của toidicakhia](https://github.com/toidicakhia/morphe-app-patches/blob/d7bef8e20202db7e930a3a9f2de481f7b140a549/NOTICE) ghi Copyright (C) 2026 RyuuseiAkira cho các thành phần đã điều chỉnh. [Thông báo của RyuuseiAkira](https://github.com/RyuuseiAkira/locket-patches/blob/e06358319609defb765e98fba2b85e7d6976c00c/NOTICE) cũng ghi nhận cả KazeXor và toidicakhia. Thời điểm commit và nội dung trùng không xác định được hướng chuyển mã. Cần đọc từng bản gốc trước khi xác nhận tác giả, giấy phép hoặc quyền phân phối.

Xem [kiểm thử thông báo trên Android 15](../engineering/2026-12-20-locket-device-credits.md).
