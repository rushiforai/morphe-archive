<div align="center">

# toidicakhia's Morphe Patches

**Tổng hợp 208 bản vá cho 16 ứng dụng Android, dùng với [Morphe](https://morphe.software).**

[English](../README.md) · [Tiếng Việt](README.vi.md)

<p> <a href="https://morphe.software/add-source?github=toidicakhia/morphe-app-patches"> <img src="../.github/assets/add-to-morphe.svg" alt="Thêm vào Morphe" width="185" height="48"> </a> </p>

<p> <img src="https://img.shields.io/badge/Patches-208-6366f1?style=for-the-badge" alt="Tổng số bản vá"> <img src="https://img.shields.io/badge/Apps-16-0ea5e9?style=for-the-badge" alt="Ứng dụng được hỗ trợ"> <a href="../LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-22c55e?style=for-the-badge" alt="Giấy phép GPL-3.0"></a> <a href="https://github.com/toidicakhia/morphe-app-patches/issues"><img src="https://img.shields.io/github/issues/toidicakhia/morphe-app-patches?style=for-the-badge&color=f59e0b" alt="GitHub Issues"></a> <a href="https://discord.gg/evvcz7Muyj"><img src="https://img.shields.io/badge/Discord-Join%20Server-5865F2?style=for-the-badge&logo=discord&logoColor=white" alt="Discord"></a> </p>

<p> <a href="https://ko-fi.com/toidicakhia"> <img src="https://ko-fi.com/img/githubbutton_sm.svg" alt="ko-fi"> </a> </p>

<p> <a href="#danh-sách-ứng-dụng">Ứng dụng hỗ trợ</a> • <a href="#cách-sử-dụng">Cách sử dụng</a> • <a href="#tự-build-từ-mã-nguồn">Tự build</a> • <a href="#đóng-góp">Đóng góp</a> • <a href="#cộng-đồng">Discord</a> • <a href="#ủng-hộ">Ủng hộ</a> • <a href="PATCHES.md">Chi tiết bản vá</a> • <a href="../CHANGELOG.md">Lịch sử thay đổi</a> </p>

</div>

---

> [!TIP]
> Bạn gặp lỗi, muốn đề xuất tính năng mới hoặc cần cập nhật khi ứng dụng có bản mới? Hãy **[mở issue](https://github.com/toidicakhia/morphe-app-patches/issues)** và chọn đúng mẫu nhé:
>
> * **Bug report** — báo lỗi trên phiên bản đang được hỗ trợ
> * **Feature request** — đề xuất ý tưởng bản vá hoặc cải tiến mới
> * **Suggest new app** — yêu cầu thêm ứng dụng chưa có trong danh sách
> * **Suggest app update** — báo khi ứng dụng đã có phiên bản mới hơn

---

## Danh sách ứng dụng

Bộ patch này hiện có **208 bản vá** cho **16 ứng dụng**. Lưu ý là chỉ các **phiên bản đúng như bên dưới** mới được hỗ trợ — nếu ứng dụng lên bản mới hơn thì thường sẽ cần cập nhật lại fingerprint.

| \# | Ứng dụng | Số bản vá | Phiên bản hỗ trợ | Package ID |
| ---: | --- | :---: | :---: | --- |
| 1 | **[1.1.1.1](PATCHES.md#1111-comcloudflareonedotonedotonedotone)** | `3` | `6.38.12` | [`com.cloudflare.onedotonedotonedotone`](https://play.google.com/store/apps/details?id=com.cloudflare.onedotonedotonedotone) |
| 2 | **[Claude](PATCHES.md#claude-comanthropicclaude)** | `12` | `1.261216.19` | [`com.anthropic.claude`](https://play.google.com/store/apps/details?id=com.anthropic.claude) |
| 3 | **[EZVIZ](PATCHES.md#ezviz-comezviz)** | `3` | `7.6.11.1125` | [`com.ezviz`](https://play.google.com/store/apps/details?id=com.ezviz) |
| 4 | **[G Navigation](PATCHES.md#g-navigation-comgnavigationmobile)** | `9` | `2.9`, `2.8`, `2.7` | [`com.gnavigation.mobile`](https://play.google.com/store/apps/details?id=com.gnavigation.mobile) |
| 5 | **[HTTP Sniffer](PATCHES.md#http-sniffer-comanetcapturemock)** | `2` | `3.1.1-ad_mob` | [`com.anetcapture.mock`](https://play.google.com/store/apps/details?id=com.anetcapture.mock) |
| 6 | **[Locket Widget](PATCHES.md#locket-widget-comlocketlocket)** | `112` | `2.5.2` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 7 | **[NetMonster](PATCHES.md#netmonster-czmroczisnetmonster)** | `3` | `5.5.0` | [`cz.mroczis.netmonster`](https://play.google.com/store/apps/details?id=cz.mroczis.netmonster) |
| 8 | **[Proxyman](PATCHES.md#proxyman-comproxymanproxymanandroid)** | `1` | `1.34.0` | [`com.proxyman.proxymanandroid`](https://play.google.com/store/apps/details?id=com.proxyman.proxymanandroid) |
| 9 | **[QuickEdit Text Editor](PATCHES.md#quickedit-text-editor-comrhmsoftedit)** | `2` | `1.11.7` | [`com.rhmsoft.edit`](https://play.google.com/store/apps/details?id=com.rhmsoft.edit) |
| 10 | **[Scientific Calculator 991+](PATCHES.md#scientific-calculator-991-advancedscientificcalculatorcalc991plus)** | `3` | `7.7.8.345` | [`advanced.scientific.calculator.calc991.plus`](https://play.google.com/store/apps/details?id=advanced.scientific.calculator.calc991.plus) |
| 11 | **[TeraBox](PATCHES.md#terabox-comduboxdrive)** | `1` | `4.31.0` | [`com.dubox.drive`](https://play.google.com/store/apps/details?id=com.dubox.drive) |
| 12 | **[Universal Copy](PATCHES.md#universal-copy-comcamelcorpuniversalcopy)** | `3` | `8.0.2` | [`com.camel.corp.universalcopy`](https://play.google.com/store/apps/details?id=com.camel.corp.universalcopy) |
| 13 | **[VTVGo](PATCHES.md#vtvgo-vnvtvvtvgo)** | `14` | `12.12.18` | [`vn.vtv.vtvgo`](https://play.google.com/store/apps/details?id=vn.vtv.vtvgo) |
| 14 | **[W3Schools](PATCHES.md#w3schools-comw3schoolsappprod)** | `31` | `1.0.12` | [`com.w3schools.app.prod`](https://play.google.com/store/apps/details?id=com.w3schools.app.prod) |
| 15 | **[WeDJ](PATCHES.md#wedj-compioneerdjwedj)** | `2` | `1.1.4.5` | [`com.pioneerdj.WeDJ`](https://play.google.com/store/apps/details?id=com.pioneerdj.WeDJ) |
| 16 | **[WiFi Master](PATCHES.md#wifi-master-comhalowifikeywifilocating)** | `7` | `5.6.7` | [`com.halo.wifikey.wifilocating`](https://play.google.com/store/apps/details?id=com.halo.wifikey.wifilocating) |

> Xem mô tả chi tiết, các tùy chọn và lưu ý tương thích của từng bản vá tại **[PATCHES.md](PATCHES.md)**, và lịch sử cập nhật tại **[CHANGELOG.md](../CHANGELOG.md)**.

---

## Cách sử dụng

1. **Cài Morphe** — Tải [Morphe Manager](https://github.com/MorpheApp/morphe-manager) (cho Android) hoặc [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) (cho máy tính).
2. **Thêm nguồn patch** — Nhấn nút **Thêm vào Morphe** ở đầu trang, hoặc dán URL của file `patches-bundle.json` được tạo tự động.
3. **Chọn & patch** — Chọn ứng dụng bạn muốn cùng các bản vá cần áp dụng rồi tiến hành patch.
4. **Cài đặt APK** — Nếu báo xung đột chữ ký, bạn hãy gỡ ứng dụng gốc trước khi cài bản đã patch.

> [!NOTE]
> File APK sau khi patch sẽ được ký bằng khóa khác. Vì vậy, **hãy sao lưu dữ liệu ứng dụng** trước khi gỡ bản gốc nhé. Ngoài ra, một số bản vá có chủ đích tắt bớt quyền hoặc tính năng nhất định (ví dụ như bỏ quyền Internet trên Universal Copy).

---

## Giới hạn đã biết

### Claude — đăng nhập cần Play Integrity xác nhận ứng dụng

Bản đã patch (ký lại) của `com.anthropic.claude` không đăng nhập được. Server của Anthropic (`/auth/verify_google_mobile`, `/auth/verify_magic_link`) yêu cầu verdict Play Integrity có `appRecognitionVerdict: PLAY_RECOGNIZED`, mà verdict này gắn với chứng chỉ ký của APK. APK ký lại luôn trả về `UNRECOGNIZED_APP` / `UNRECOGNIZED_VERSION`, nên mọi cách đăng nhập — Google, mã 6 số qua email, magic link — đều bị từ chối với lỗi *"sign-in could not be completed because the app could not be verified with Google Play"*. Token do Google ký và quyết định nằm ở server Anthropic, nên không bản vá phía client nào tạo ra được. Không chỉ bản mod: bản tải từ Play trên máy root, máy không có Google hoặc máy ảo cũng bị chặn y như vậy khi verdict thiết bị không đạt.

Cách duy nhất giữ được đăng nhập là để ứng dụng giữ nguyên chữ ký gốc của Anthropic: chế độ patch **Root mount** của Morphe, mount đè APK đã patch lên bản cài gốc nên Android vẫn thấy đúng package, chứng chỉ và thư mục dữ liệu cũ. Các bản vá vẫn hoạt động ở chế độ này; patch MicroG-RE không cần thiết và đã bị tắt cho mount install. Máy cũng phải ẩn root đủ tốt để vẫn đạt `MEETS_DEVICE_INTEGRITY`, còn **Fake clean Sift device signals** lo phần dò root của chính ứng dụng.

Không có root thì bản patch không đăng nhập được — hãy dùng Claude trên trình duyệt. Cơ chế này do phía Anthropic áp đặt, bộ patch này không thể vượt qua.

---

## Tự build từ mã nguồn

Yêu cầu môi trường: **JDK 21**, **Android SDK 36** (cấu hình qua biến `ANDROID_HOME` hoặc `sdk.dir` trong `local.properties`), và tài khoản GitHub có token quyền `read:packages` để tải từ Morphe GitHub Packages registry.

```bash
export GITHUB_ACTOR=<tên tài khoản GitHub của bạn>
export GITHUB_TOKEN=<token có quyền read:packages>

./gradlew :patches:buildAndroid
```

File bundle sau khi build sẽ nằm ở `patches/build/libs/patches-*.mpp` và có thể dùng trực tiếp với Morphe Desktop hoặc Morphe CLI.\
Xem thêm **[CONTRIBUTING.md](CONTRIBUTING.md)** để biết hướng dẫn đầy đủ về cài đặt, build và phát triển.

---

## Đóng góp

Mọi đóng góp đều rất được hoan nghênh — từ thêm bản vá mới, cập nhật fingerprint, sửa lỗi cho đến hoàn thiện tài liệu.

* **Báo lỗi & đề xuất tính năng:** Mở báo cáo qua [GitHub Issues](https://github.com/toidicakhia/morphe-app-patches/issues).
* **Gửi Pull Request:** Đọc **[CONTRIBUTING.md](CONTRIBUTING.md)** trước để nắm rõ yêu cầu, quy chuẩn code và một số mẹo khi làm việc với patch.

---

## Cộng đồng

Tham gia Discord server để được hỗ trợ, cập nhật bản vá và thảo luận:

**[Tham gia toidicakhia's patches trên Discord →](https://discord.gg/evvcz7Muyj)**

---

## Ủng hộ

Toàn bộ bản vá ở đây đều được mình duy trì miễn phí trong thời gian rảnh. Nếu thấy hữu ích, bạn có thể mời mình một ly cà phê để có thêm động lực cập nhật fingerprint mỗi khi ứng dụng ra bản mới. Mọi sự ủng hộ đều hoàn toàn tự nguyện — thực ra chỉ cần bạn dùng patch, gắn sao (star) cho repo hay báo lỗi giúp mình thôi là đã quý lắm rồi!

| Kênh | Liên kết / Thông tin |
| --- | --- |
| **Ko-fi** | [ko-fi.com/toidicakhia](https://ko-fi.com/toidicakhia) |
| **Zypage** | [zypage.com/toidicakhia](https://zypage.com/toidicakhia) |
| **Crypto (ETH - ERC20)** | `0x13bE2bDc9Fd8b548E504A61bcA34e3eE5549f786` |
| **Crypto (USDT - TRC20)** | `TBmbf3G7nhSiwkyrAqcRV9QFxsFTHStGcC` |

<details> <summary><b>Mã QR MoMo / VietQR (Việt Nam)</b></summary>

<p align="center"> <img src="https://vietqr.app/img?bank=MBBank&acc=VQRQAOMYP2762&template=compact" alt="Mã QR MoMo" width="200" height="219"> </p>

</details>

> [!CAUTION]
> Hãy kiểm tra kỹ **mạng chuyển** (`ERC20` cho ETH, `TRC20` cho USDT) trước khi gửi tiền mã hóa nhé.

---

## Ghi nhận đóng góp

* **[KazeXor Patches — k4z3x0r](https://github.com/k4z3x0r/kazexor-patches)** — Custom Captions Studio, Custom Home Screen Widget, Monthly Rewind 24/7, No-Crop photo fit và các nghiên cứu về patch Locket (GPL-3.0).
* **[RyuuseiAkira/locket-patches](https://github.com/RyuuseiAkira/locket-patches)** — Cảm ơn vì những bản sửa lỗi rất thú vị!
* **[RyuuseiAkira/w3s-patches](https://github.com/RyuuseiAkira/w3s-patches)** — Các bản vá dành cho W3Schools.

---

## Giấy phép

Dự án này được phát hành theo giấy phép **[GNU General Public License v3.0](../LICENSE)**.
