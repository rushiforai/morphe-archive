# toidicakhia's patches

[English](../README.md) · [Tiếng Việt](README.vi.md)

Tuyển tập patch cho các ứng dụng Android, dành cho [Morphe](https://morphe.software).

<a href="https://morphe.software/add-source?github=toidicakhia/morphe-app-patches">
  <img src="../.github/assets/add-to-morphe.svg" alt="Add to Morphe" width="180" height="48">
</a>

> [!NOTE]
> **Locket Widget:** bộ patch hiện hỗ trợ Locket `2.5.2`.

> [!TIP]
> Muốn có tính năng mới, gặp lỗi, hoặc muốn hỗ trợ app mới / phiên bản mới hơn? Hãy
> [mở issue](https://github.com/toidicakhia/morphe-app-patches/issues) trên GitHub và
> chọn mẫu phù hợp: *Bug report* để báo lỗi trên phiên bản đã hỗ trợ, *Feature request*
> để đề xuất tính năng, *Suggest new app* cho app chưa hỗ trợ, và *Suggest app update*
> cho phiên bản mới hơn của app đã hỗ trợ.

## Bộ patch có gì

Bộ patch hiện hỗ trợ **15 ứng dụng** với **206 patch**:

| # | Ứng dụng | Số patch | Phiên bản | Package |
|---:|-----|:------:|---------|---------|
| 1 | [**1.1.1.1**](PATCHES.md#1111-comcloudflareonedotonedotonedotone) | 3 | `6.38.12` | [`com.cloudflare.onedotonedotonedotone`](https://play.google.com/store/apps/details?id=com.cloudflare.onedotonedotonedotone) |
| 2 | [**Claude**](PATCHES.md#claude-comanthropicclaude) | 12 | `1.261211.51` | [`com.anthropic.claude`](https://play.google.com/store/apps/details?id=com.anthropic.claude) |
| 3 | [**EZVIZ**](PATCHES.md#ezviz-comezviz) | 3 | `7.6.11.1125` | [`com.ezviz`](https://play.google.com/store/apps/details?id=com.ezviz) |
| 4 | [**G Navigation**](PATCHES.md#g-navigation-comgnavigationmobile) | 9 | `2.8`, `2.7` | [`com.gnavigation.mobile`](https://play.google.com/store/apps/details?id=com.gnavigation.mobile) |
| 5 | [**HTTP Sniffer**](PATCHES.md#http-sniffer-comanetcapturemock) | 2 | `3.1.1-ad_mob` | [`com.anetcapture.mock`](https://play.google.com/store/apps/details?id=com.anetcapture.mock) |
| 6 | [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 112 | `2.5.2` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 7 | [**NetMonster**](PATCHES.md#netmonster-czmroczisnetmonster) | 3 | `5.5.0` | [`cz.mroczis.netmonster`](https://play.google.com/store/apps/details?id=cz.mroczis.netmonster) |
| 8 | [**Proxyman**](PATCHES.md#proxyman-comproxymanproxymanandroid) | 1 | `1.33.0` | [`com.proxyman.proxymanandroid`](https://play.google.com/store/apps/details?id=com.proxyman.proxymanandroid) |
| 9 | [**Scientific Calculator 991+**](PATCHES.md#scientific-calculator-991-advancedscientificcalculatorcalc991plus) | 3 | `7.7.8.345` | [`advanced.scientific.calculator.calc991.plus`](https://play.google.com/store/apps/details?id=advanced.scientific.calculator.calc991.plus) |
| 10 | [**TeraBox**](PATCHES.md#terabox-comduboxdrive) | 1 | `4.30.0` | [`com.dubox.drive`](https://play.google.com/store/apps/details?id=com.dubox.drive) |
| 11 | [**Universal Copy**](PATCHES.md#universal-copy-comcamelcorpuniversalcopy) | 3 | `7.2.3` | [`com.camel.corp.universalcopy`](https://play.google.com/store/apps/details?id=com.camel.corp.universalcopy) |
| 12 | [**VTVGo**](PATCHES.md#vtvgo-vnvtvvtvgo) | 14 | `12.12.10` | [`vn.vtv.vtvgo`](https://play.google.com/store/apps/details?id=vn.vtv.vtvgo) |
| 13 | [**W3Schools**](PATCHES.md#w3schools-comw3schoolsappprod) | 31 | `1.0.12` | [`com.w3schools.app.prod`](https://play.google.com/store/apps/details?id=com.w3schools.app.prod) |
| 14 | [**WeDJ**](PATCHES.md#wedj-compioneerdjwedj) | 2 | `1.1.4.5` | [`com.pioneerdj.WeDJ`](https://play.google.com/store/apps/details?id=com.pioneerdj.WeDJ) |
| 15 | [**WiFi Master**](PATCHES.md#wifi-master-comhalowifikeywifilocating) | 7 | `5.6.7` | [`com.halo.wifikey.wifilocating`](https://play.google.com/store/apps/details?id=com.halo.wifikey.wifilocating) |

Bộ patch chỉ hỗ trợ đúng các phiên bản nêu trên. Khi ứng dụng ra bản mới, thường phải cập
nhật fingerprint thì patch mới áp dụng được. Danh sách patch, mô tả, tuỳ chọn và phiên bản
hỗ trợ có trong [PATCHES.md](PATCHES.md); lịch sử phát hành nằm trong
[CHANGELOG.md](../CHANGELOG.md).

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

## Quyên góp

Các patch này được duy trì miễn phí trong thời gian rảnh. Nếu thấy hữu ích và muốn ủng hộ
công việc này, bạn có thể quyên góp qua một trong các kênh sau. Khoản ủng hộ giúp trang
trải thời gian cập nhật fingerprint cho các phiên bản ứng dụng mới. Việc quyên góp hoàn
toàn tự nguyện — dùng patch và báo lỗi hay đề xuất tính năng cũng đã là cách giúp đỡ
rất quý.

- **Ko-fi:** [ko-fi.com/toidicakhia](https://ko-fi.com/toidicakhia)
- **MoMo / VietQR:**<br>
  <img src="../.github/assets/momo.webp" alt="MoMo QR code" width="180" height="197">
- **Crypto:** (nhớ chọn đúng mạng/network tương ứng với từng địa chỉ)
  - ETH (ERC20): `0x13bE2bDc9Fd8b548E504A61bcA34e3eE5549f786`
  - USDT (TRC20): `TBmbf3G7nhSiwkyrAqcRV9QFxsFTHStGcC`

## Ghi công

- [KazeXor Patches — k4z3x0r](https://github.com/k4z3x0r/kazexor-patches) — Custom Captions Studio, Custom Home Screen Widget, Monthly Rewind 24/7, No-Crop photo fit, và nghiên cứu patch Locket (GPL-3.0).
- [RyuuseiAkira/locket-patches](https://github.com/RyuuseiAkira/locket-patches) — nguồn của nhiều bản fix rất thú vị!
- [RyuuseiAkira/w3s-patches](https://github.com/RyuuseiAkira/w3s-patches) — các patch W3Schools.

## Giấy phép

toidicakhia's patches được phát hành theo [GNU General Public License v3.0](../LICENSE).
