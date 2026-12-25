# Chọn bản vá và kiểm tra bản tải về / Patch and download guide

## Tiếng Việt

1. Tìm tên gói Android trong [bảng ứng dụng](../README.md#ung-dung-ho-tro). Hai ứng dụng có tên gần giống nhau có thể dùng hai gói khác nhau.
2. Chọn đúng phiên bản APK rồi mở [danh mục bản vá](../PATCHES.md) để xem mô tả và tùy chọn. Đối với bản cũ, hãy dùng danh mục ở thẻ Git tương ứng.
3. Nếu tải riêng tệp `.mpp`, đối chiếu mã SHA-256 với tệp trong [bản phát hành](https://github.com/k4z3x0r/kazexor-patches/releases) và kiểm tra chứng thực từ GitHub Actions bằng lệnh bên dưới. Thay `VERSION` bằng số phiên bản, bỏ tiền tố `v`.

## English

Match the stock app’s package ID and version to the [application index](../README.md#supported-applications). Follow its app link to view patch descriptions and options. For older bundles, use the catalog at the matching Git tag.

For a standalone `.mpp` file, compare its SHA-256 with the asset on the [release page](https://github.com/k4z3x0r/kazexor-patches/releases). Verify build provenance with GitHub CLI, replacing `VERSION` with the version number without the leading `v`.

```sh
gh attestation verify patches-VERSION.mpp --repo k4z3x0r/kazexor-patches
```

## Maintainers

Each GitHub Release generated with the credits workflow links to both credits tables and the `NOTICE` at that release tag. For older releases, open `NOTICE` and the provenance registry from the tag’s source tree.

The [release catalog](../patches-list.json) supplies both indexes, the [full reference](../PATCHES.md), the banners, and the application dropdowns. The [bundle manifest](../patches-bundle.json) identifies the download. To validate the published files offline, run these commands from the repository root.

```sh
python3 .github/scripts/generate_patches_readme.py --check
python3 scripts/generate_patch_credits.py --check
python3 scripts/check_locket_credits.py --docs-only
python3 scripts/check_docs.py
python3 scripts/test_catalog.py
```

[Support](../.github/SUPPORT.md) · [Release checklist](RELEASE_CHECKLIST.md) · [License](../LICENSE) · [Attribution](../NOTICE)
