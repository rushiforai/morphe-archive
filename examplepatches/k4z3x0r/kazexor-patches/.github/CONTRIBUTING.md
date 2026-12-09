<div align="center">

# Contributing to KazeXor Patches / Hướng Dẫn Đóng Góp

### Principal-Engineering Workflow · 9 Automated CI Gates · 100% Non-Root Standard

<p>
  <img src="https://img.shields.io/badge/CI%20Gates-9%20Automated-6366F1?style=for-the-badge&logo=githubactions" alt="9 Automated CI Gates">
  <img src="https://img.shields.io/badge/Android%20API-26%2B%20Zero%20Violations-10B981?style=for-the-badge&logo=android" alt="API 26+">
  <img src="https://img.shields.io/badge/Commits-Conventional%20Commits-06B6D4?style=for-the-badge" alt="Conventional Commits">
  <img src="https://img.shields.io/badge/License-GPL--3.0%20%C2%A77(b%2Fc%2Fe)-8B5CF6?style=for-the-badge" alt="GPL-3.0">
</p>

<p>
  <strong>
    <a href="#workflow">PR Workflow</a> &nbsp;&middot;&nbsp;
    <a href="#vi">Tiếng Việt</a> &nbsp;&middot;&nbsp;
    <a href="#en">English</a> &nbsp;&middot;&nbsp;
    <a href="#verification">3-Tier Verification</a> &nbsp;&middot;&nbsp;
    <a href="#commits">Commit Conventions</a>
  </strong>
</p>

<p>
  <sub>
    <a href="../README.md">README</a> &middot;
    <a href="CODE_OF_CONDUCT.md">Code of Conduct</a> &middot;
    <a href="SECURITY.md">Security Policy</a> &middot;
    <a href="SUPPORT.md">Support</a> &middot;
    <a href="PULL_REQUEST_TEMPLATE.md">PR Template</a> &middot;
    <a href="../PATCHES.md">Patch Catalog</a>
  </sub>
</p>

</div>

---

<a id="workflow"></a>

## End-to-End Contribution Lifecycle

```mermaid
flowchart LR
    A["1. Fork & Branch<br/>feat/ • fix/ • perf/"] --> B["2. Implement<br/>Zero R8 • API 26+<br/>Reversible Switch"]
    B --> C["3. Tier 1 Check<br/>Gradle Build + Test<br/>AnimalSniffer API 26"]
    C --> D["4. Tier 2 Check<br/>All 9 Automated<br/>CI Quality Gates"]
    D --> E["5. Tier 3 Check<br/>Morphe --validate<br/>Non-Root ART 0 Err"]
    E --> F["6. Open PR<br/>Complete Checklist<br/>+ Evidence"]
    F --> G["7. Merge & Ship<br/>Semantic Release<br/>+ SLSA Attestation"]
```

---

<a id="vi"></a>

## Tiếng Việt

Cảm ơn bạn đã tham gia phát triển **KazeXor Patches** — hệ sinh thái bản vá Android **100% Non-Root** mã nguồn mở cho **Morphe** (**48 ứng dụng · 51 gói · 2.308 bản vá duy nhất**, tích hợp **Aurora X0R v4.0 Adaptive UI**, **96 ngôn ngữ / 9 RTL**, và **Trung tâm Hỗ trợ & Chẩn đoán Thông minh**).

> [!NOTE]
> Trước khi gửi Pull Request đầu tiên, vui lòng đọc [Quy tắc Ứng xử](CODE_OF_CONDUCT.md) và [Chính sách Bảo mật](SECURITY.md). Nếu bạn định phát triển tính năng lớn hoặc thêm ứng dụng mới, hãy mở một [Feature Request](https://github.com/k4z3x0r/kazexor-patches/issues/new?template=feature_request.yml) để thống nhất thiết kế trước khi viết mã.

### 1. Kiến Trúc Kho Mã Nguồn

| Thư Mục | Vai Trò & Ngăn Xếp Kỹ Thuật |
| :--- | :--- |
| `patches/` | Định nghĩa bản vá **Kotlin** (`Morphe Patcher 2.7`, JVM 11/21), Fingerprint cấu trúc, biến đổi DEX/Smali và tài nguyên. |
| `extensions/` | Thư viện runtime **Java** nén bằng R8, tuân thủ nghiêm ngặt **Android API 26+** (`AnimalSniffer` bắt cứng `0` vi phạm). |
| `shared-ui/` | Hệ thiết kế **Aurora X0R v4.0** (Bento Hub, AGSL `0.25×`, `AuroraPerformanceGovernor`, mã chia sẻ `X0R1-` CRC32, **96 ngôn ngữ / 9 RTL**, Support Center & `AuroraRedactor`). |
| `scripts/` | **9 cửa ải kiểm định tự động** chạy đồng bộ giữa máy cục bộ và GitHub Actions CI. |
| `docs/registries/` | Sổ cái máy đọc (`JSON`) theo dõi phiên bản APK, nguồn upstream, kết quả kiểm thử thiết bị thật và ma trận Android 7–18. |

### 2. Quy Trình Thao Tác Chuẩn Theo Loại Công Việc

<details open>
<summary><strong>Kịch bản A — Thêm bản vá mới cho ứng dụng có sẵn</strong></summary>

1. Tạo nhánh sạch từ `main`: `git checkout -b feat/<app>-<ten-ban-va>`.
2. Viết Fingerprint cấu trúc (tuyệt đối không hardcode lớp R8 `LX/...`, `Lp/...` hay hex ID `0x7f......`) trong `patches/src/main/kotlin/app/zaxor/patches/<app>/`.
3. Viết logic runtime Java an toàn API 26+ trong `extensions/<app>/`, nối trực tiếp vào công tắc ON/OFF trong **Aurora X0R** và đảm bảo tắt (`OFF`) trả nguyên trạng hành vi gốc.
4. Đăng ký bản vá, khai báo tương thích chính xác, thêm chuỗi bản địa hóa, và ghi nguồn (nếu kế thừa mã mở hợp lệ) vào [`NOTICE`](../NOTICE).
5. Chạy trọn gói [Bộ Kiểm Định 3 Tầng](#verification) trước khi mở PR.

</details>

<details>
<summary><strong>Kịch bản B — Đưa ứng dụng mới vào hệ sinh thái KazeXor</strong></summary>

1. Xác minh `packageName`, phiên bản ổn định mới nhất, nguồn APK chính thức (Google Play / APKMirror) và ranh giới chính sách (không vượt gói trả phí/DRM/anti-tamper).
2. Khởi tạo cặp mô-đun `patches/.../<app>/` + `extensions/<app>/`, tích hợp **Aurora X0R v4.0** (`96` ngôn ngữ + `9` RTL + Support Center).
3. Cập nhật sổ cái trong `docs/registries/`, tạo tài liệu `docs/<app>/README.md`, ghi nguồn GPL-3.0 §7(b)/(c)/(e) trong [`NOTICE`](../NOTICE).
4. Vượt qua 100% cả 3 tầng kiểm định bao gồm vá APK gốc với `--validate` và xác minh ART trên thiết bị Non-Root thật (`su = NO_SU`).

</details>

<details>
<summary><strong>Kịch bản C — Sửa lỗi hoặc hồi quy (`Bug Fix / Regression`)</strong></summary>

1. Tái hiện lỗi trên đúng phiên bản APK bị ảnh hưởng và thu thập bằng chứng Logcat / stack trace thật.
2. Phân tích **nguyên nhân gốc** (không chỉ bọc `try/catch` nuốt lỗi che giấu nguyên nhân).
3. Viết bản sửa tối giản, sạch sẽ kèm kiểm thử đơn vị / kiểm thử hồi quy (`Unit Test` hoặc script gate trong `scripts/`).
4. Xác minh lại trên APK đã vá mới và gắn liên kết `Fixes #<so-issue>` trong mô tả PR.

</details>

<details>
<summary><strong>Kịch bản D — Cập nhật hoặc hiệu đính bản dịch (96 ngôn ngữ / 9 RTL)</strong></summary>

1. Sửa chuỗi nguồn trong kho bản địa hóa `shared-ui/` và giữ nguyên mọi placeholder định dạng (`%s`, `%d`, `%1$s`).
2. Kiểm tra bố cục RTL đối với 9 ngôn ngữ `ar`, `ckb`, `fa`, `he`, `ps`, `sd`, `ug`, `ur`, `yi` và giữ nguyên ký tự cách ly BiDi (`\u2066...\u2069`) cho số liệu/phiên bản.
3. Chạy `python3 scripts/localization_quality_gate.py --root . --strict` để đảm bảo `18.432` chuỗi sạch `0` lỗi trước khi gửi PR.

</details>

### 3. Sáu Bất Biến Kỹ Thuật & Bảo Mật (Cứng 100%)

> [!CAUTION]
> **Ranh giới đỏ bắt buộc — PR vi phạm bất kỳ mục nào dưới đây sẽ bị từ chối tự động:**
> - **100% Non-Root Production:** Cấm phụ thuộc `su`, Magisk, KernelSU, LSPosed/Xposed, `Runtime.exec`, `ProcessBuilder("su")`, `SYSTEM_ALERT_WINDOW`, `WRITE_SETTINGS`, `QUERY_ALL_PACKAGES`, `MANAGE_EXTERNAL_STORAGE`.
> - **Không Vượt Bản Quyền / Thanh Toán / Công Bằng:** Cấm bẻ khóa gói trả phí (VIP/Pro/Nitro/Diamond/Premium/Super/WARP+), phá Widevine DRM / Play Billing / Play Integrity, xóa watermark/anti-tamper bản quyền (`libluster.so`/`CrackingInterceptor`), phá giới hạn View-Once, hoặc vô hiệu hóa khóa `fail-closed` chống gian lận ván đấu trực tiếp trên Chess.com.
> - **Không Đẩy Tệp Nhạy Cảm:** Cấm tuyệt đối commit APK/APKM/XAPK, keystore (`.keystore`/`.jks`), khóa riêng tư, tệp `.env`, API token hoặc thư mục `build/`.

- **Không Hardcode Làm Rối (`Zero Obfuscation Coupling`):** Cấm `LX/...`, `Lp/...`, và mã hex tài nguyên `0x7f......`. Luôn dùng Fingerprint cấu trúc và tra cứu tài nguyên động theo tên.
- **An Toàn Bytecode D8/R8, API 26+ & Hermes `HBC98`:**
  - Mọi hook chèn trước `RETURN_VOID` đọc `p0..pN` **bắt buộc** dùng `ReturnVoidSafety.kt` (`insertSafeReturnVoidHook` / `isParamRegisterClobbered`) hoặc `ReturnHookSafety.kt` (`isParamIntact`) hoặc bắt tham số ở đầu hàm (`index 0`) qua `ThreadLocal<Deque<WeakReference<...>>>`.
  - Dùng `invoke-static/range { pN .. pN }` để tránh tràn thanh ghi 4-bit (`>= 16`).
  - Tách toàn bộ API Android 28–35+ (`getCurrentThermalStatus`, `getDisplay`, `EXTRA_IS_SENSITIVE`, `clearPrimaryClip`, ...) vào lớp tĩnh lồng nhau `Api28`/`Api29`/`Api30`/`Api31`/`Api33` sau kiểm tra `Build.VERSION.SDK_INT`.
  - Mã JS Discord (`bootstrap.js`) **bắt buộc** là **ES5 thuần 7-bit ASCII** tương thích Hermes `HBC98`.
- **Không Công Tắc Giả & Không Chặn UI Thread:** Mọi công tắc cài đặt phải có hiệu lực thực và hoàn nguyên sạch khi tắt; mọi thao tác đĩa/cache phải chạy trên luồng nền có khóa chống trùng `AtomicBoolean`; tránh vòng giữ mạnh `Activity` trong `WeakHashMap`.
- **Tuân Thủ GPL-3.0 §7(b)/(c)/(e):** Mọi mã nguồn mở tương thích (`GPL-3.0`, `MIT`, `Apache-2.0`, `BSD`) phải được ghi rõ kho gốc, giấy phép và commit SHA trong [`NOTICE`](../NOTICE). Cấm sao chép mã từ kho không có giấy phép (`NOASSERTION`/`NONE`) — bắt buộc cài đặt độc lập (`clean-room`).

---

<a id="en"></a>

## English

Thank you for contributing to **KazeXor Patches** — an open-source, **100% Non-Root** Android patch ecosystem for **Morphe** (**48 apps · 51 packages · 2,308 unique patches**, unified under **Aurora X0R v4.0**, **96 global languages / 9 RTL**, and an in-app **Smart Support & Diagnostics Center**).

### 1. Repository Architecture

| Directory | Responsibility & Stack |
| :--- | :--- |
| `patches/` | **Kotlin** Morphe Patcher 2.7 definitions, structural fingerprints, DEX/Smali & resource transformations. |
| `extensions/` | **Java** runtime extensions (R8-minified, strictly **Android API 26+** verified via `AnimalSniffer`). |
| `shared-ui/` | **Aurora X0R v4.0** design system (Bento Hub, `0.25×` AGSL shader, `AuroraPerformanceGovernor`, CRC32 `X0R1-` theme codes, **96 locales / 9 RTL**, Support Center & `AuroraRedactor`). |
| `scripts/` | **9 automated quality, security, bytecode & localization gates** enforced identically in local dev and CI. |
| `docs/registries/` | Machine-readable JSON accountability ledgers for APK provenance, upstream sync, device verification, and Android 7–18 compatibility. |

### 2. Non-Negotiable Engineering & Security Standards

> [!CAUTION]
> **Hard Rejection Criteria:** PRs that depend on root (`su`, Magisk, KernelSU, LSPosed/Xposed), invasive permissions (`SYSTEM_ALERT_WINDOW`, `WRITE_SETTINGS`, `QUERY_ALL_PACKAGES`, `MANAGE_EXTERNAL_STORAGE`), prohibited bypasses (paid VIP/Pro/Nitro/Premium unlocks, Widevine DRM, Play Billing/Integrity, licensed watermarks/anti-tamper, View-Once privacy bypasses, or live-match Chess.com fair-play circumvention), or committed APKs/secrets will be rejected.

- **Zero Hardcoded Obfuscation:** Never hardcode `LX/...`, `Lp/...`, or `0x7f......` resource IDs; always use structural fingerprints and dynamic lookups.
- **D8/R8, ART & API 26+ Safety:** Guard `RETURN_VOID` parameter hooks via `ReturnVoidSafety` / `ReturnHookSafety` or index-0 `ThreadLocal` entry capture; prefer `invoke-static/range`; outline API 28–35+ calls into `Api28`..`Api33` nested static classes; keep Discord `bootstrap.js` strictly **7-bit ASCII ES5** (`HBC98`).
- **Zero Fake Switches & Non-Blocking Runtime:** Every toggle must be wired end-to-end and cleanly revert when switched OFF; offload disk I/O to `AtomicBoolean`-guarded background threads; avoid strong `Activity` retention cycles in `WeakHashMap` values.
- **GPL-3.0 §7(b)/(c)/(e) Attribution:** Credit compatible upstream sources with exact commit SHA in [`NOTICE`](../NOTICE). Never copy code from `NOASSERTION`/`NONE` repositories — implement clean-room alternatives.

---

<a id="verification"></a>

## 3-Tier Mandatory Local Verification Pipeline

Run all applicable stages locally before opening a Pull Request:

### Tier 1 — Gradle Build, Unit Tests, AnimalSniffer API 26 & Catalog Generation
```bash
./gradlew test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList --no-daemon
```

### Tier 2 — All 9 Automated Quality, Security, Bytecode & Localization Gates *(Matches CI 1:1)*
```bash
python3 scripts/portfolio_quality_gate.py --root . --strict-warnings
python3 scripts/feature_gap_gate.py --root . --strict
python3 scripts/localization_quality_gate.py --root . --strict
python3 scripts/support_center_gate.py --root . --strict
python3 scripts/verify_return_hooks_audit.py --root . --strict
node scripts/test_discord_bootstrap.mjs
python3 scripts/test_device_coordinator.py
python3 scripts/test_crash_triage_engine.py
python3 scripts/test_diagnostic_processor.py
```

### Tier 3 — Real Stock APK & Dual-Device ART Verification *(Required for Bytecode / UI Changes)*
1. Patch a verified official stock APK using **Morphe CLI** with `--validate` (**never `--force`**) and verify signature integrity via `apksigner verify --print-certs`.
2. Verify installation, strict ART verification (`scripts/art_verify_gate.py` &rarr; **`0` `VerifyError`s**), live **ON/OFF** toggle reversibility, and **`0` fatal Logcat crashes** on a physical Android device and/or genuine non-root (`su = NO_SU`) environment.
3. Coordinate shared test devices via atomic FIFO exclusive locks using `scripts/device_coordinator.py`.

---

<a id="commits"></a>

## Branching, Conventional Commits & Merge Protocol

### Branch Naming
- `feat/<app>-<slug>` — new patch or capability
- `fix/<app>-<issue-or-slug>` — bug fix or regression repair
- `perf/<app>-<slug>` — performance, memory, or rendering optimization
- `docs/<slug>` or `chore/<slug>` — documentation, translations, or CI maintenance

### Conventional Commits & `semantic-release` Impact

| Prefix | Example | Automated Release Action |
| :--- | :--- | :--- |
| `feat(<scope>):` | `feat(instagram): add reel zoom memory guard` | Triggers **Minor** release (`1.X.0`) + `.mpp` Attestation |
| `fix(<scope>):` | `fix(zalo): clamp mini chat floating touch bounds` | Triggers **Patch** release (`1.x.Y`) + `.mpp` Attestation |
| `perf(<scope>):` | `perf(capcut): offload thumbnail disk trim to IO pool` | Triggers **Patch** release (`1.x.Y`) + `.mpp` Attestation |
| `docs(<scope>):` | `docs(github): update security policy and PR playbook` | **No** version bump (compile verification only) |
| `ci(<scope>):` / `chore(<scope>):` | `ci(gates): enforce strict localization check` | **No** version bump (runs full 9-gate CI) |

> [!TIP]
> **Signed commits (`SSH` or `GPG` via `git commit -S`)** are strongly encouraged. Before clicking **Create Pull Request**, complete every section of [`.github/PULL_REQUEST_TEMPLATE.md`](PULL_REQUEST_TEMPLATE.md) so reviewers can validate and merge without back-and-forth.
