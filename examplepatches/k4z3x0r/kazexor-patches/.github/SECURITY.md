<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="assets/kazexor-banner-dark.svg">
  <source media="(prefers-color-scheme: light)" srcset="assets/kazexor-banner-light.svg">
  <img alt="KazeXor Patches — Aurora X0R v5.1" src="assets/kazexor-banner-dark.svg" width="100%">
</picture>

# 🛡️ Chính Sách Bảo Mật · Security Policy

### Coordinated Vulnerability Disclosure · Cryptographic Provenance · Privacy Architecture

<p>
  <a href="https://github.com/k4z3x0r/kazexor-patches/security/advisories/new">
    <img src="https://img.shields.io/badge/Report-Private%20Security%20Advisory-EF4444?style=for-the-badge&logo=github" alt="Report Vulnerability">
  </a>
  <img src="https://img.shields.io/badge/Ack%20SLA-%E2%89%A4%2048%20Hours-10B981?style=for-the-badge" alt="Ack SLA <=48h">
  <img src="https://img.shields.io/badge/Provenance-GitHub%20SLSA%20Attested-6366F1?style=for-the-badge" alt="SLSA Attested">
  <img src="https://img.shields.io/badge/Telemetry-Zero%20Hidden%20Uploads-06B6D4?style=for-the-badge" alt="Zero Telemetry">
</p>

<p>
  <strong>
    <a href="#supported-versions">Supported Versions</a> &nbsp;&middot;&nbsp;
    <a href="#scope">Vulnerability Scope</a> &nbsp;&middot;&nbsp;
    <a href="#disclosure">Disclosure &amp; SLA</a> &nbsp;&middot;&nbsp;
    <a href="#provenance">Verify Release Integrity</a> &nbsp;&middot;&nbsp;
    <a href="#vi">Tiếng Việt</a>
  </strong>
</p>

<p>
  <sub>
    <a href="../README.md">README</a> &middot;
    <a href="CONTRIBUTING.md">Contributing</a> &middot;
    <a href="CODE_OF_CONDUCT.md">Code of Conduct</a> &middot;
    <a href="SUPPORT.md">Support</a> &middot;
    <a href="../LICENSE">GPL-3.0 License</a>
  </sub>
</p>

</div>

---

> [!CAUTION]
> **Never report security vulnerabilities in public GitHub Issues or Pull Requests.** Publicly disclosing an unpatched App Lock bypass, PII redaction leak, Intent/WebView vulnerability, or supply-chain defect puts users at immediate risk. Always use **GitHub Private Vulnerability Reporting**.

<a id="supported-versions"></a>

## 1. Supported Versions

Security fixes, hardening patches, and cryptographically attested `.mpp` bundles are delivered strictly on the latest release channel:

| Channel / Version | Security Fixes | Build Provenance Attestation | Status |
| :--- | :---: | :---: | :--- |
| **Latest Stable (`main`)** | Supported | Attested (`actions/attest-build-provenance`) | **Recommended** |
| **Prerelease (`dev`)** | Best-effort | Attested | Testing / Preview |
| **Older Stable Releases** | Unsupported | Historical only | Upgrade to latest `main` |

---

<a id="scope"></a>

## 2. Vulnerability Scope Matrix

| In-Scope Security Findings | Out-of-Scope Findings |
| :--- | :--- |
| **App Lock / Biometric / PIN Bypasses** (PBKDF2-100k, lockout bypass, lock screen dismissal via Activity/Recents/Deep-link) | Bugs originating purely in unmodified upstream vendor servers or stock APKs |
| **`FLAG_SECURE` & Privacy Shield Leaks** (screenshots or Recents thumbnails exposed while protected dialogs/screens are active) | Modified third-party forks, unofficial pre-patched APKs, or tampered `.mpp` bundles |
| **EXIF / GPS / Metadata Scrubber Bypasses** (location or sensitive camera headers leaking on upload when enabled) | Rooted/LSPosed/Magisk environment conflicts (production targets non-root exclusively) |
| **Intent, Deep-Link, WebView, or Proxy Injection** (exported activity abuse, `file://` traversal, XXE in GPX/JSON importers, SSRF/credential leakage) | Requests to bypass paid subscriptions, Widevine DRM, Play Integrity, or fair-play controls |
| **Diagnostics & Redaction Leaks** (tokens, cookies, Bearer headers, or PII surviving `AuroraRedactor` exports) | Denial-of-service caused by manually feeding corrupted user-edited config files |
| **CI / Supply-Chain & Provenance Integrity** (GitHub Actions workflow injection, dependency compromise, attestation mismatch) | Social engineering or physical device compromise with unlocked screen |

---

<a id="disclosure"></a>

## 3. Coordinated Private Disclosure & Response SLA

### How to Report Privately
1. **Preferred Channel — GitHub Private Vulnerability Reporting:**
   Open the **Security** tab &rarr; **Advisories** &rarr; [**Report a vulnerability**](https://github.com/k4z3x0r/kazexor-patches/security/advisories/new).
2. **Fallback Channel (if GitHub Advisories is inaccessible):**
   Email `nguyenngocanhtuwork@gmail.com` with subject prefix `[SECURITY][KazeXor]`.
3. **Include Actionable Technical Details:**
   - Affected application / module (`patches/<app>`, `extensions/<app>`, `shared-ui`, or `.github/workflows`)
   - Exact bundle version (`v1.x.y`), stock APK version, Android version, and architecture
   - Step-by-step Proof of Concept (PoC), sanitized Logcat/stack trace, and assessed security impact

### Maintainer Response & Remediation SLA

| Milestone / Severity | Target Window | Action Taken |
| :--- | :--- | :--- |
| **Initial Acknowledgement** | `<= 48 hours` | Private confirmation of receipt and assigned tracking advisory |
| **Triage & Root-Cause Validation** | `<= 5 business days` | Reproduce defect, classify CVSS severity, and agree on disclosure timeline |
| **Critical** *(Auth/Lock bypass, RCE, Secret Leak, Supply Chain)* | `<= 7 days` | Expedited fix, regression gate, new attested release, and coordinated advisory |
| **High** *(Privacy shield leak, Intent/URI injection, EXIF leak)* | `<= 14 days` | Verified fix + dual-device ART check + attested patch release |
| **Medium** *(Scoped UI/redaction edge case, non-critical hardening)* | `<= 30 days` | Scheduled fix in upcoming release + regression test |
| **Low** *(Defense-in-depth improvement)* | Next release cycle | Tracked and resolved in regular hardening batch |

---

<a id="provenance"></a>

## 4. Cryptographic Supply-Chain & Integrity Verification

Every official `.mpp` bundle built from `main` is cryptographically signed with **GitHub Artifact Attestations (SLSA Build Provenance)**. Users and downstream integrators can verify artifact authenticity before patching:

```bash
# 1. Verify official .mpp release provenance against this exact repository
gh attestation verify patches-<version>.mpp --repo k4z3x0r/kazexor-patches

# 2. Verify SHA-256 integrity of your local stock APK & output patched APK
sha256sum stock.apk patched.apk

# 3. Verify Android APK v2/v3 signature scheme integrity
apksigner verify --verbose --print-certs patched.apk
```

> [!TIP]
> **Only patch official unmodified stock APKs** acquired from **Google Play** or verified **APKMirror** uploads matching the exact SHA-256 / signing certificate lineage of the official developer.

---

## 5. Core Security & Privacy Architecture Guarantees

- **Zero Hidden Telemetry:** KazeXor extensions contain zero background analytics, tracking beacons, or automatic crash uploads. Diagnostic exports (`TXT`/`JSON`/`ZIP`) require explicit user initiation via Android Share Sheet or `ACTION_SENDTO`.
- **Linear $O(N)$ Secret Redaction (`AuroraRedactor`):** Every diagnostic log and crash report passes through a deterministic, ReDoS-safe scrubber that strips Bearer/JWT tokens, cookies, API headers, emails, and private identifiers prior to preview or export.
- **Fail-Closed Security Controls:** PBKDF2-HMAC-SHA256 (`100,000` iterations) + `BIOMETRIC_STRONG` App Locks enforce persistent exponential attempt lockouts, propagate `FLAG_SECURE` to every child dialog, remain immune to `Master Pause` / `Safe Mode`, and sweep floating overlays immediately on background lock.
- **Non-Root Principle of Least Privilege:** Production builds never request `su`, `SYSTEM_ALERT_WINDOW`, `WRITE_SETTINGS`, `QUERY_ALL_PACKAGES`, or `MANAGE_EXTERNAL_STORAGE`.

### Safe Harbor
Good-faith security research conducted on your own devices and test accounts — without accessing other users' data, disrupting external services, or publicly leaking unpatched vulnerabilities — is welcomed and protected under coordinated disclosure.

---

<a id="vi"></a>

## Tóm Tắt Tiếng Việt — Chính Sách Bảo Mật

- **Phiên bản được hỗ trợ:** Chỉ bản phát hành ổn định mới nhất trên nhánh `main` nhận bản vá bảo mật chính thức và chứng thực nguồn gốc **GitHub Build Provenance Attestation**.
- **Báo cáo riêng tư (cấm mở Issue công khai):** Gửi trực tiếp qua [GitHub Private Security Advisories](https://github.com/k4z3x0r/kazexor-patches/security/advisories/new) hoặc email `nguyenngocanhtuwork@gmail.com` với tiêu đề `[SECURITY][KazeXor]`.
- **Cam kết phản hồi (SLA):** Xác nhận tiếp nhận trong **`<= 48 giờ`**, thẩm định trong **`<= 5 ngày làm việc`**, và vá lỗ hổng nghiêm trọng (vượt Khóa Ứng Dụng, rò rỉ bí mật/PII qua `AuroraRedactor`, lỗi `FLAG_SECURE`, lỗ hổng Intent/WebView hoặc chuỗi cung ứng) trong **`<= 7 ngày`**.
- **Xác thực tệp `.mpp` chính chủ trước khi dùng:** Chạy `gh attestation verify patches-<version>.mpp --repo k4z3x0r/kazexor-patches` và chỉ vá trên tệp APK gốc chuẩn từ Google Play / APKMirror.
- **Cam kết quyền riêng tư tuyệt đối:** 0% telemetry ngầm, mọi báo cáo lỗi trong **Aurora Support Center** đều được lọc sạch bí mật/PII và chỉ gửi khi người dùng chủ động xác nhận.
