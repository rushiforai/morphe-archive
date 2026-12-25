# Đối chiếu ghi công ở mức mã / Code-level attribution review

## Tiếng Việt

Mốc mã KazeXor `2a2d1fce`. [Bảng theo bản vá](../docs/PATCH_CREDITS.md) liên kết vị trí khai báo và triển khai từ sổ nguồn. Tại mốc rà soát, 231 bản vá có 596 vị trí trong sổ khớp với dòng mã hiện hành. Danh mục còn có 219 tệp ghi công và ghi chú riêng cho các tệp lịch sử của Locket.

Đối chiếu tĩnh xét 85 bản vá có nguồn ngoài và 10 mốc upstream tải theo SHA, với 232 phép so cặp theo từng bản vá. Có 21 bản chưa thiết lập được cặp tệp theo tiêu chí này. [Kết quả theo tệp và dòng](patch-credit-source-comparison.json) ghi 33 cặp tệp có đoạn trùng, thuộc 28 bản vá. Tệp ứng viên gồm đường dẫn được ghi trực tiếp trong sổ và tệp trùng tên trong các kho được ghi công cho bản vá. So sánh chuẩn hóa khoảng trắng và bỏ dòng ngắn, chú thích, khai báo package, import và annotation. Mỗi cặp lưu đoạn liên tiếp dài nhất từ sáu dòng trở lên sau lọc. Số dòng liên kết tính trên tệp gốc.

Đoạn trùng là bằng chứng đối chiếu văn bản ở cấp tệp. Hướng chuyển mã, phạm vi trong từng tính năng và phần đã viết lại cần thêm bằng chứng. Hàng thiếu đoạn trùng chỉ mô tả tập tệp đã xét. Mục nào chỉ có công lao ở cấp kho sẽ tiếp tục dẫn tới kho hoặc mốc đã ghim. [Ghi chú triển khai](patch-credit-implementation-notes.json) mô tả các điểm tích hợp quan sát được trong mã KazeXor và ghi phần khác biệt khi có căn cứ.

### Đối chiếu từng tệp ghi công

[Danh mục đối chiếu 219 tệp](patch-credit-file-evidence.json) ghim mốc KazeXor `5f0d12a5` và đường dẫn upstream theo SHA đầy đủ. Mỗi tệp được xét trong các kho đã ghi công cho tệp đó. Tệp cùng tên được lọc theo ứng dụng khi đường dẫn có tên ứng dụng. Các tệp đã đổi tên trong [hồ sơ lịch sử Zalo](2026-12-20-zalo-lineage.md) và đường dẫn đã ghi trong sổ nguồn được xét riêng. Với tệp chưa có đoạn trùng, rà thêm tệp khác tên trong cùng ứng dụng và cùng loại mã, giữ đoạn có ít nhất 12 dòng sau lọc với ít nhất 10 dòng phân biệt. Với các mốc MrZen287, dùng commit riêng cho phần giao diện bong bóng chat và lịch âm trong [hồ sơ sửa đổi](../docs/PROVENANCE_AUDIT.md#zalo-source-and-modification-notes).

Kết quả có 175 cặp ứng viên. Trong 219 tệp KazeXor, 149 tệp có ít nhất một đoạn trùng từ sáu dòng sau lọc và chuẩn hóa khoảng trắng, 25 tệp có ứng viên nhưng chưa xác nhận đoạn dùng lại, và 45 tệp chưa tìm được cặp tại các mốc đã xét. Cột **Đối chiếu mã** dẫn tới đoạn dài nhất quan sát được trong từng cặp. Đoạn trùng ghi nhận nội dung chung của hai tệp. Phạm vi kế thừa theo tính năng và tên tác giả vẫn dựa vào sổ nguồn, thông báo bản quyền và hồ sơ lịch sử.

## English

KazeXor baseline `2a2d1fce`. The [patch-by-patch index](../docs/PATCH_CREDITS.en.md) links declaration and implementation sites from the registry. At the review baseline, 231 patches had 596 registry locations confirmed against their current source lines. The index also covers 219 credited files and preserves historical Locket file credits.

The static comparison covers 85 upstream-credited patches and ten SHA-pinned upstream archives, with 232 pair comparisons counted per patch. For 21 patches the candidate rules did not yield a file pair. The [file and line evidence](patch-credit-source-comparison.json) records 33 matching file pairs across 28 patches. Candidates are explicit registry paths and same-basename files in the credited repositories. Comparison normalizes whitespace and omits short lines, comments, package and import declarations, and annotation-prefixed lines. Each pair records its longest matching run of at least six retained lines. The links use line numbers from the original files.

These matches document file-level text overlap. Transfer direction, feature-level authorship and rewritten sections require separate evidence. Rows without a match describe the candidate set examined. Where evidence is at repository level, the credit links to that repository or the pinned revision. The [implementation notes](patch-credit-implementation-notes.json) record KazeXor integration points and supported differences.

### Credited-file comparison

The [219-file comparison index](patch-credit-file-evidence.json) pins KazeXor to `5f0d12a5` and upstream paths to full revisions. Each file was compared within its credited repositories. Same-name candidates were filtered by app where the local path identifies an app. Renames documented in the [Zalo lineage review](2026-12-20-zalo-lineage.md) and upstream paths already in the registry were examined separately. Files without a match were also compared against different filenames within the same app and source language, retaining runs of at least 12 lines with at least 10 distinct lines. For MrZen287, the chat bubble and lunar calendar use their respective commits from the [modification record](../docs/PROVENANCE_AUDIT.md#zalo-source-and-modification-notes).

The review found 175 candidate pairs. Of 219 KazeXor files, 149 have a match of at least six retained lines after whitespace normalization, 25 have candidates with unresolved reused spans, and 45 have no established pair at the reviewed revisions. The **Code comparison** column links each pair's longest observed span. Matching spans document shared text between files. Feature-level lineage and authorship remain grounded in the registry, copyright notices and historical records.
