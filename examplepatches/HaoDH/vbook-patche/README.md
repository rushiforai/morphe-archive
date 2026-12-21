Bản sửa: [vBook1.3.3 AI12.5 ARM64](https://github.com/HaoDH/vbook-patche/releases/tag/vbook-1.3.3-ai.12.5) — sửa lỗi Scoped native AI preload blocked khi dùng DeepSeek, giữ Premium/TTS/Khám phá. Morphe1.11.1. [Chi tiết](docs/apk-builds/vbook-1.3.3-ai-controls-12.5.md).

Bản mới: [vBook1.3.3 AI12.4 ARM64](https://github.com/HaoDH/vbook-patche/releases/tag/vbook-1.3.3-ai.12.4) — tăng tải trước đoạn TTS và chuẩn bị chương kế sớm hơn, giữ Premium/AI/Khám phá. Morphe1.11.0. [Chi tiết](docs/apk-builds/vbook-1.3.3-ai-controls-12.4.md).

Bản mới: [vBook1.3.3 AI12.3 ARM64](https://github.com/HaoDH/vbook-patche/releases/tag/vbook-1.3.3-ai.12.3) — bổ sung Premium cục bộ, sửa Khám phá, giữ tính năng AI và TTS. Morphe1.10.2. [Chi tiết](docs/apk-builds/vbook-1.3.3-ai-controls-12.3.md).

Bản sửa Khám phá: [vBook1.3.3 AI12.1 ARM64](https://github.com/HaoDH/vbook-patche/releases/tag/vbook-1.3.3-ai.12.1), Morphe1.10.1.

Bản mới: [vBook 1.3.3 AI12 ARM64](https://github.com/HaoDH/vbook-patche/releases/tag/vbook-1.3.3-ai.12) — giữ hàng đợi AI, bản dịch đã lưu và sửa TTS lặp tiêu đề. Morphe thêm hỗ trợ1.3.3 trong1.10.0.

Bản sửa TTS: [vBook 1.3.2 AI11.1 ARM64](https://github.com/HaoDH/vbook-patche/releases/tag/vbook-1.3.2-ai.11.1) — tránh đọc lặp tiêu đề khi mở bản dịch đã lưu.

# HaoDH vBook Patches

**APK ARM64 mới:** [vBook 1.3.2 AI Controls11](https://github.com/HaoDH/vbook-patche/releases/tag/vbook-1.3.2-ai.11) — cài đè cùng khóa ký; giữ các chức năng AI10. [Chi tiết](docs/apk-builds/vbook-1.3.2-ai-controls-11.md).

Custom Morphe patches for the authorized local vBook 1.2.5, 1.2.6, 1.2.7 and 1.2.9 test builds (`com.vbook.android`, original version codes 27, 28, 29 and 31).

**Android device behavior has not yet been verified end to end through Morphe. Use only published release artifacts whose build completed successfully.**

**Morphe mới:** v1.5.0 hỗ trợ riêng APK gốc vBook1.3.2 ARM64/code34; giữ bản vá1.3.1 và các bản cũ.

## Included patches

- **Native reader AI (vBook 1.3.2)**: AI11 for the stock ARM64 APK, versionCode34.

- **Native reader AI**: AI7 chapter actions, queue/reader improvements and native saved translations; only stock 1.3.1 ARM64 APK.
- **Local Premium state**: sets device-side Premium state for guest and signed-in flows.
- **Local installer test**: disables scheduling the startup Play installer gate in the local test build; retains null-context and isolated-process handling.

These patches do not grant server-side entitlements or forge Play Integrity tokens. The two legacy patches remain limited to vBook 1.2.5, 1.2.6, 1.2.7 and 1.2.9. The native AI patch targets only 1.3.1 ARM64 APK (33). Obfuscated class names are version-specific; structural checks fail if the expected instructions are absent or ambiguous.

## Build

Use Java 21 and the official Gradle wrapper:

```sh
./gradlew :patches:buildAndroid
```

The official Morphe dependencies are hosted on GitHub Packages. Local builds need package-read credentials configured as described in the upstream template documentation. Do not commit tokens or send tokens in chat.

Output: `patches/build/libs/patches-*.mpp`.

The release workflow and generated metadata are inherited from the official Morphe template. Work on `dev`; release from `main` with semantic commit messages. Keep both branches available for the upstream backmerge workflow.

## Apply after a verified release exists

1. Add `https://github.com/HaoDH/vbook-patche` as a patch source in Morphe Manager.
2. For Native reader AI, select stock vBook 1.3.1 ARM64 APK (33). The legacy patches still require their declared 1.2.x XAPK. Do not use a prepatched input.
3. Select the required patches, build and install.

Morphe may sign with a different key from the previously supplied test XAPK. Import the existing signing key through supported Morphe settings if available, or back up your data before uninstalling the prior app. Never publish the app signing key, its password, or the original APK/XAPK in this repository.

## Scope and attribution

No APKs, user data, account tokens or signing keys are included. This is an independent project, not an official Morphe release. Based on the [official Morphe patches template](https://github.com/MorpheApp/morphe-patches-template); see `LICENSE` and `NOTICE`.

## Available patches

<!-- PATCHES_START -->
> **[v1.21.0](https://github.com/HaoDH/vbook-patche/releases/tag/v1.21.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;10 patches total
<details open>
<summary>📦 vBook&nbsp;&nbsp;•&nbsp;&nbsp;10 patches</summary>
<br>

**Package name:** `com.vbook.android`

**🎯 Supported versions:**

| 1.2.9 | 1.2.7 | 1.2.6 | 1.2.5 |
| :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Local Premium state](#local-premium-state) | Enable device-side Premium state for the authorized vBook 1.2.5, 1.2.6, 1.2.7 and 1.2.9 test builds. Server entitlements are unchanged. |  |
| [Local installer test](#local-installer-test) | Skip the Play installer gate in an authorized local test build. Does not change server integrity checks. |  |
| [Native reader AI](#native-reader-ai) | Reader AI actions and user-configured providers. Stock vBook 1.3.1 (33), ARM64 only. |  |
| [Native reader AI (vBook 1.3.2)](#native-reader-ai-vbook-1-3-2) | Reader AI actions and user-configured providers. Stock vBook 1.3.2 (34), ARM64 only. |  |
| [Native reader AI (vBook 1.3.3)](#native-reader-ai-vbook-1-3-3) | Reader AI, bounded TTS prefetch, local Premium state and compatible source decoder. Stock vBook 1.3.3 (35), ARM64 only. Server entitlements unchanged. |  |
| [Native reader AI (vBook 1.3.5)](#native-reader-ai-vbook-1-3-5) | Reader AI, bounded TTS prefetch, local Premium state and compatible source decoder. Stock vBook 1.3.5 (38), ARM64 only. Server entitlements unchanged. |  |
| [Native reader AI (vBook 1.3.6)](#native-reader-ai-vbook-1-3-6) | Reader AI, bounded TTS prefetch, local Premium state and compatible source decoder. Stock vBook 1.3.6 (40), ARM64 only. Server entitlements unchanged. |  |
| [Native reader AI (vBook 1.3.7)](#native-reader-ai-vbook-1-3-7) | Reader AI, bounded TTS prefetch, local Premium state and compatible source decoder. Stock vBook 1.3.7 (41), ARM64 only. Server entitlements unchanged. |  |
| [Native reader AI (vBook 1.3.8)](#native-reader-ai-vbook-1-3-8) | Reader AI, bounded TTS prefetch, local Premium state and compatible source decoder. Stock vBook 1.3.8 (42), ARM64 only. Server entitlements unchanged. |  |
| [Native reader AI (vBook 1.4.0)](#native-reader-ai-vbook-1-4-0) | Reader AI, bounded TTS prefetch, local Premium state and compatible source decoder. Stock vBook 1.4.0 (44), ARM64 only. Server entitlements unchanged. |  |

</details>

<!-- PATCHES_END -->
