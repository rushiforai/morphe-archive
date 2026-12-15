# KazeXor Patches · Phân phối lại / Redistribution

> [!IMPORTANT]
> **Bản quyền © 2026 k4z3x0r ([`https://github.com/k4z3x0r/kazexor-patches`](https://github.com/k4z3x0r/kazexor-patches))**
> Dự án phát hành theo giấy phép **GNU General Public License v3.0** ([`LICENSE`](../LICENSE)) kèm các điều khoản ràng buộc bổ sung theo **GPL-3.0 §7(b) & §7(c)** trong [`NOTICE`](../NOTICE) và **Chuẩn Ghi Công Tệp `Modified by` của Morphe**.

### Quyền & Nghĩa Vụ Bắt Buộc Khi Sao Chép, Fork, Port Hoặc Phân Phối Lại

| Phạm vi | Quy định pháp lý bắt buộc |
| :--- | :--- |
| **✅ Được phép** | Sử dụng cá nhân, nghiên cứu học thuật, fork, port bản vá hoặc tích hợp mã nguồn vào dự án mở nguồn khác **khi tuân thủ đầy đủ 100% các nghĩa vụ bên dưới**. |
| **📌 Bắt buộc — Ghi công người nghiên cứu (`GPL-3.0 §5(d), §7(b)`)** | Ghi rõ và dễ thấy **`KazeXor Patches — k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)`** tại `README.md`, `NOTICE`, trang nguồn Morphe, trang phát hành (`.mpp`/APK) và mục *Giới thiệu / Pháp lý* trong ứng dụng. |
| **📌 Bắt buộc — Tiêu đề tệp chuẩn Morphe (`GPL-3.0 §4, §5(a)`)** | Mọi tệp sao chép hoặc chỉnh sửa từ KazeXor **PHẢI giữ nguyên dòng `Copyright` của `k4z3x0r`** và thêm dòng `Modified by <URL repo của bạn>` ngay bên dưới (xem khung chuẩn bên dưới). |
| **📌 Bắt buộc — Mở nguồn Copyleft (`GPL-3.0 §5(c), §6`)** | Bảo toàn nguyên bản [`LICENSE`](../LICENSE), [`NOTICE`](../NOTICE), [`THIRD_PARTY_NOTICES.md`](../THIRD_PARTY_NOTICES.md) và công bố đầy đủ mã nguồn tương ứng dưới **GNU GPL-3.0-or-later** cho mọi gói `.mpp` / `.mpe` / APK phân phối ra ngoài. |
| **🚫 Nghiêm cấm (`GPL-3.0 §7(c), §8`)** | Xóa/tẩy trắng tên tác giả nghiên cứu (`k4z3x0r`) hoặc tệp `NOTICE`; đổi tên biến/cấu trúc để nhận làm mã nguồn tự viết; đóng nguồn hoặc bán thương mại giấu code; dùng tên **`KazeXor`**, **`KazeXor Patches`**, **`Aurora X0R`** hay **`Morphe`** làm thương hiệu cho bản fork/phái sinh. |

**Mẫu tiêu đề tệp bắt buộc theo Luật Morphe cho mọi bản chỉnh sửa / port từ KazeXor Patches:**

```kotlin
/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * Modified by https://github.com/<your-username>/<your-repo>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
```

> [!CAUTION]
> **Hiệu lực chấm dứt giấy phép & Giám sát tự động 24/7:** Mọi hành vi sao chép vi phạm điều khoản ghi công, xóa `NOTICE` hoặc đóng nguồn sẽ **tự động chấm dứt toàn bộ quyền sử dụng giấy phép theo GPL-3.0 §8**.
> Hệ thống **[Downstream Code & Feature Reuse Watch](../scripts/downstream_reuse_watch.py)** ([workflow](../.github/workflows/downstream-reuse-watch.yml)) tự động quét hàng ngày trên `780+` bundle Morphe và toàn bộ GitHub để kiểm toán tính tuân thủ `NOTICE` và bản quyền tác giả.

---

> [!IMPORTANT]
> **Copyright © 2026 k4z3x0r ([`https://github.com/k4z3x0r/kazexor-patches`](https://github.com/k4z3x0r/kazexor-patches))**
> Licensed under **GNU General Public License v3.0** ([`LICENSE`](../LICENSE)) with binding **GPL-3.0 §7(b) & §7(c)** attribution and branding terms in [`NOTICE`](../NOTICE) and the **Morphe File-Level `Modified by` Standard**.

### Rights & Mandatory Obligations for Forks, Ports, Code Reuse & Redistributions

| Scope | Binding Legal Requirements |
| :--- | :--- |
| **✅ Permitted** | Personal use, security/reverse-engineering study, forking, porting patches, or reusing code in open-source derivatives **when 100% of the obligations below are honored**. |
| **📌 Required — Researcher Credit (`GPL-3.0 §5(d), §7(b)`)** | Visibly attribute **`KazeXor Patches — k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)`** in `README.md`, `NOTICE`, Morphe source listings, release notes (`.mpp`/APK), and in-app *About / Legal* notices. |
| **📌 Required — Morphe File Header (`GPL-3.0 §4, §5(a)`)** | Every copied or modified source file derived from KazeXor **MUST preserve `k4z3x0r`'s original `Copyright` line** and add a `Modified by <your-repo-url>` line immediately below it (template below). |
| **📌 Required — Copyleft Source Disclosure (`GPL-3.0 §5(c), §6`)** | Keep [`LICENSE`](../LICENSE), [`NOTICE`](../NOTICE), and [`THIRD_PARTY_NOTICES.md`](../THIRD_PARTY_NOTICES.md) verbatim and publish the full corresponding source code under **GNU GPL-3.0-or-later** for every distributed `.mpp` / `.mpe` / APK. |
| **🚫 Strictly Prohibited (`GPL-3.0 §7(c), §8`)** | Stripping `k4z3x0r` attribution or deleting `NOTICE`; obfuscating/renaming code to conceal origin; closed-source or binary-only commercial re-packaging; using **`KazeXor`**, **`KazeXor Patches`**, **`Aurora X0R`**, or **`Morphe`** as fork/derivative branding. |

**Mandatory Morphe File-Level Attribution Header for any modified or ported KazeXor file:**

```kotlin
/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * Modified by https://github.com/<your-username>/<your-repo>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
```

> [!CAUTION]
> **Automatic License Termination & 24/7 Automated Watch:** Failing to preserve researcher attribution, deleting `NOTICE`, or distributing closed-source derivatives **automatically terminates all license rights under GPL-3.0 §8**.
> Our **[Downstream Code & Feature Reuse Watch](../scripts/downstream_reuse_watch.py)** ([workflow](../.github/workflows/downstream-reuse-watch.yml)) scans `780+` public Morphe bundles and GitHub repositories daily to audit `NOTICE` and copyright compliance.
