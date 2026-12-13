# Telegram 13.4.6 migration audit

## Scope

This migration targets only:

| Variant | Package | Version code |
|---|---|---:|
| Telegram Android | `org.telegram.messenger` | 74211 |
| Telegram Web | `org.telegram.messenger.web` | 74219 |

Both APKs were decompiled and the patch fingerprints and runtime mappings below were checked against their smali trees.

## Patcher toolchain

| Component | Version / revision |
|---|---|
| Morphe patches Gradle plugin | 2.3.0 |
| Morphe Patcher | 2.8.2 |
| Gradle wrapper | 9.9.3 |
| Kotlin | 2.4.21 |
| Smali | `a68ae1212f` |
| ARSCLib | `e016e76dcc` |
| Guava | 33.8.0-jre |

The patch source uses the Patcher 2.8.2 `patch` DSL and current instruction, class, and document APIs. Patcher and ARSCLib are explicit compile-only dependencies; Guava is pinned to the aligned runtime version.

## Fingerprint verification

A local scan checked 109 expected method descriptors against the corresponding Android and Web APK smali trees:

- Expected method owner and name.
- Return descriptor.
- Ordered parameter descriptors.
- Variant-specific class and method names.

**Result: 109 passed, 0 failed.**

The central `TelegramFingerprints.kt` now contains only 13.4.6 declarations. Patch-local fingerprints are likewise restricted to the two 13.4.6 APK variants.

## Native Morphe Settings entry

The following Telegram 13.4.6 methods and adapter paths were checked in both APKs:

| Purpose | Android | Web |
|---|---|---|
| Profile row builder | `ProfileActivity.p4()V` | `ProfileActivity.p4()V` |
| Native click dispatcher | `ProfileActivity.I2(...)` | `ProfileActivity.I2(...)` |
| Adapter | `xo8` | `ip8` |
| Row type method | `d(I)I` | `d(I)I` |
| Row binder | `t(La59;I)V` | `t(Lj59;I)V` |
| Native cell | `m62` / `bgb` | `n62` / `ahb` |

The profile builder, click dispatcher, adapter binder register counts, row-position writes, and the binder's unique copy of the position parameter were checked. The patch derives the binder register from that copy rather than assuming a fixed register.

The injected row now obtains its icon from `MorpheSettingsEntry.nativeSettingsIconResourceId()`, which returns `android.R.drawable.ic_menu_preferences`. The old custom Web row smali and fallback `ic_menu_manage` row construction were removed.

## Dialog and account lookup

The Settings UI uses the current obfuscated Android/Web mappings:

| Purpose | Android | Web |
|---|---|---|
| UserConfig | `a6c` | `e7c` |
| Selected account field | `t0` | `t0` |
| MessagesController | `x87` | `d97` |
| Controller instance | `s1(int)` | `s1(int)` |
| Resolve user | `X1(Long)` | `X1(Long)` |
| Resolve chat | `M0(Long)` | `M0(Long)` |
| Dialog folders | `w` (`SparseArray`) | `w` (`SparseArray`) |

The UI reads dialogs from all folder lists and resolves user/chat names through the native controller. The older version-specific class and field fallbacks were removed.

## Forward and Copy runtime

The runtime now accepts only profile IDs 12 (Android) and 13 (Web).

| Purpose | Android | Web |
|---|---|---|
| NotificationCenter | `tk7` | `zk7` |
| Notification delegate | `pk7` | `vk7` |
| MessageObject | `s07` | `w07` |
| SendMessagesHelper | `h4a` | `h5a` |
| AccountInstance | `h5` | `i5` |
| Default send options | `d37` | `i37` |
| Native Forward | `p0` | `p0` |
| Native Message Copy | `b0` | `b0` |
| Native text composer | `Z` | `Z` |

Forward and Copy remain separate. Copy uses Telegram's native text composer for plain text and media captions, and the native MessageObject composer for rich text, previews, and media. The legacy 13.4.4 adapter and generic fallback send paths were removed.

## Background and timed-media mappings

- Telegram 13.4.6 Android starts the native push service through `ApplicationLoader.s()V`; Web uses `ApplicationLoader.w()V`.
- Selected account is read from the 13.4.6 UserConfig `t0` field.
- Timed-media tracking uses MessageObject `s07` / `w07` and the matching encrypted-dialog classifier `jb3` / `ib3`.
- Legacy timed-media close classifiers and old profile branches were removed; Telegram's close callback remains stock while the 13.4.6 storage-retention hooks track received timed media.

## Build verification

GitHub Actions run [48730341852](https://github.com/rahul9999xda/morphe-patches/actions/runs/48730341852) completed successfully. It compiled the patch sources, built the Android MPP, compiled the extension Debug and Release variants, and uploaded [the migration artifact](https://github.com/rahul9999xda/morphe-patches/actions/runs/48730341852/artifacts/16494077605).

The artifact itself was inspected after download:

- The MPP manifest reports `Patcher-Version: 2.8.2` and `Version: 1.17.0`.
- It contains 23 registered patch classes and the compiled `extensions/extension.mpe` DEX.
- String scans of the packaged patch DEX and extension DEX found no pre-13.4.6 fingerprint names, old profile IDs, `TelegramR8` names, legacy Web row helpers, or old Forward/Copy fallback method names.

The repository currently has no patch or extension unit-test sources; Gradle reports those test tasks as `NO-SOURCE`.

## Remaining validation

Static descriptor and bytecode-structure checks do not replace patch application or device testing. Before merging, apply the generated MPP to both APKs in Morphe Manager and verify:

- Morphe Settings visibility and Preferences icon.
- Account selection, group/channel names and IDs.
- Automation notifications and background delivery.
- Forward and Copy, including restricted-channel content and caption behavior.
- Anti-delete and timed disappearing-media retention.
- Anti-screenshot, auto-update, ads, integrity and Premium patches.

This audit records static APK and build verification only; it does not claim successful patch application or runtime testing on a device.
