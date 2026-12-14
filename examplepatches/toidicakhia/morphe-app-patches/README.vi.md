# toidicakhia's patches

[English](README.md) · [Tiếng Việt](README.vi.md)

Tuyển tập patch cho các ứng dụng Android, dành cho [Morphe](https://morphe.software).

<a href="https://morphe.software/add-source?github=toidicakhia/morphe-app-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

> [!NOTE]
> **Locket Widget:** bộ patch hiện hỗ trợ Locket `2.4.1`.

> [!TIP]
> Muốn có tính năng mới hoặc gặp lỗi? Hãy
> [mở issue](https://github.com/toidicakhia/morphe-app-patches/issues) trên GitHub.
> Dùng mẫu *Feature request* để đề xuất tính năng và *Bug report* để báo lỗi.

## Bộ patch có gì

Bộ patch hiện hỗ trợ **13 ứng dụng** với **155 patch**:

| # | Ứng dụng | Số patch | Phiên bản | Package |
|---:|-----|:------:|---------|---------|
| 1 | [**1.1.1.1**](PATCHES.md#1111-comcloudflareonedotonedotonedotone) | 3 | `6.38.12` | [`com.cloudflare.onedotonedotonedotone`](https://play.google.com/store/apps/details?id=com.cloudflare.onedotonedotonedotone) |
| 2 | [**EZVIZ**](PATCHES.md#ezviz-comezviz) | 3 | `7.6.11.1125` | [`com.ezviz`](https://play.google.com/store/apps/details?id=com.ezviz) |
| 3 | [**HTTP Sniffer**](PATCHES.md#http-sniffer-comanetcapturemock) | 2 | `3.1.1-ad_mob` | [`com.anetcapture.mock`](https://play.google.com/store/apps/details?id=com.anetcapture.mock) |
| 4 | [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 85 | `2.4.1` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 5 | [**NetMonster**](PATCHES.md#netmonster-czmroczisnetmonster) | 3 | `5.5.0` | [`cz.mroczis.netmonster`](https://play.google.com/store/apps/details?id=cz.mroczis.netmonster) |
| 6 | [**Proxyman**](PATCHES.md#proxyman-comproxymanproxymanandroid) | 1 | `1.33.0` | [`com.proxyman.proxymanandroid`](https://play.google.com/store/apps/details?id=com.proxyman.proxymanandroid) |
| 7 | [**Scientific Calculator 991+**](PATCHES.md#scientific-calculator-991-advancedscientificcalculatorcalc991plus) | 3 | `7.7.8.345` | [`advanced.scientific.calculator.calc991.plus`](https://play.google.com/store/apps/details?id=advanced.scientific.calculator.calc991.plus) |
| 8 | [**TeraBox**](PATCHES.md#terabox-comduboxdrive) | 1 | `4.30.0` | [`com.dubox.drive`](https://play.google.com/store/apps/details?id=com.dubox.drive) |
| 9 | [**Universal Copy**](PATCHES.md#universal-copy-comcamelcorpuniversalcopy) | 3 | `7.2.3` | [`com.camel.corp.universalcopy`](https://play.google.com/store/apps/details?id=com.camel.corp.universalcopy) |
| 10 | [**VTVGo**](PATCHES.md#vtvgo-vnvtvvtvgo) | 13 | `12.12.10` | [`vn.vtv.vtvgo`](https://play.google.com/store/apps/details?id=vn.vtv.vtvgo) |
| 11 | [**W3Schools**](PATCHES.md#w3schools-comw3schoolsappprod) | 31 | `1.0.11` | [`com.w3schools.app.prod`](https://play.google.com/store/apps/details?id=com.w3schools.app.prod) |
| 12 | [**WeDJ**](PATCHES.md#wedj-compioneerdjwedj) | 2 | `1.1.4.5` | [`com.pioneerdj.WeDJ`](https://play.google.com/store/apps/details?id=com.pioneerdj.WeDJ) |
| 13 | [**WiFi Master**](PATCHES.md#wifi-master-comhalowifikeywifilocating) | 5 | `5.6.7` | [`com.halo.wifikey.wifilocating`](https://play.google.com/store/apps/details?id=com.halo.wifikey.wifilocating) |

Bộ patch chỉ hỗ trợ đúng các phiên bản nêu trên. Khi ứng dụng ra bản mới, thường phải cập
nhật fingerprint thì patch mới áp dụng được. Danh sách patch, mô tả, tuỳ chọn và phiên bản
hỗ trợ có trong [PATCHES.md](PATCHES.md); lịch sử phát hành nằm trong
[CHANGELOG.md](CHANGELOG.md).

## Cách sử dụng

1. Cài [Morphe Manager](https://github.com/MorpheApp/morphe-manager) hoặc
   [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop).
2. Thêm nguồn này bằng liên kết ở đầu trang, hoặc dán URL của file
   `patches-bundle.json` được tạo tự động.
3. Chọn ứng dụng và các patch bạn muốn rồi áp dụng.
4. Cài APK đã patch. Nếu bị xung đột chữ ký, hãy gỡ bản gốc trước.

> **Lưu ý:** APK đã patch được ký bằng khoá khác, nên hãy sao lưu dữ liệu ứng dụng trước
> khi thay thế bản gốc. Một số patch cố ý bỏ quyền hoặc tính năng, ví dụ quyền Internet
> trong Universal Copy.

## Tự build từ mã nguồn

Bạn cần JDK 21, Android SDK 36 (`ANDROID_HOME` hoặc `sdk.dir` trong `local.properties`),
cùng thông tin đăng nhập GitHub có quyền `read:packages` để truy cập Morphe GitHub
Packages registry.

```bash
export GITHUB_ACTOR=<your GitHub user>
export GITHUB_TOKEN=<token with read:packages>

./gradlew :patches:buildAndroid
```

File bundle nằm ở `patches/build/libs/patches-*.mpp`, có thể áp dụng bằng Morphe Desktop
hoặc Morphe CLI. Hướng dẫn đầy đủ về cài đặt, build và phát triển có trong
[CONTRIBUTING.md](CONTRIBUTING.md).

## Đóng góp

Mọi đóng góp đều được hoan nghênh — patch mới, cập nhật fingerprint, sửa lỗi hay tài liệu.
Muốn đề xuất tính năng hoặc báo lỗi, hãy mở [issue](https://github.com/toidicakhia/morphe-app-patches/issues);
nếu đóng góp code, xem [CONTRIBUTING.md](CONTRIBUTING.md) để biết yêu cầu, quy trình phát
triển và các mẹo làm việc với patch.

## Ghi công

- [RyuuseiAkira/locket-patches](https://github.com/RyuuseiAkira/locket-patches) — nguồn của nhiều bản fix rất thú vị!
- [RyuuseiAkira/w3s-patches](https://github.com/RyuuseiAkira/w3s-patches) — các patch W3Schools.

## Giấy phép

toidicakhia's patches được phát hành theo [GNU General Public License v3.0](LICENSE).
