# VidHub reverse-engineering notes

Target: VidHub 3.0.4 (versionCode 329), `com.oumi.utility.media.hub` (TV) and
`com.mac.utility.media.hub` (mobile). A local copy of the XAPK is in `/tmp/vhcheck/v.xapk`.

## Framework and packing

Not Flutter. The app is a Kotlin/Android TV app on VLC with Play Billing and Firebase. The manifest
application is `com.netease.nis.wrapper.MyApplication` (NetEase NIS / 易盾 `7.6.0_744`). The visible
`classes.dex` is only 55 KB of shell classes; the real application is encrypted in
`assets/nedata.db` and decrypted at runtime by `libnesec.so`.

## Why the native library cannot be byte-patched

`libnesec.so` is a self-decrypting ELF:

- `.gnu.fragment` is ciphertext on disk; disassembly of it yields random instructions. There is no
  exported `JNI_OnLoad`; the only defined dynamic symbol has an obfuscated name.
- `DT_INIT_ARRAY` has three constructors that unpack the library. Turning them into `ret` breaks
  the app.
- SONAME is `libsecexe.so`, which identifies the NIS build structurally.
- Imports include `dlopen`/`dlsym`, `mmap`/`mprotect`, `popen`, `getenv`, `readlink`, `uname`,
  `memcmp` — the usual anti-tamper vocabulary.

A device log with the earlier bytecode-only patch showed `libnesec.so ... ok` and **no FATAL
EXCEPTION**, followed by a process restart. That is the NIS risk engine terminating the process
through `exit_group` before Java sees anything.

## Native exit trap (from vipfucker v0.0.9 and the working ReSeam patch)

`qianqi32/vipfucker` handles the NIS tamper verdict in `defpackage/pr3.java`: it seals `NEDialog`
and `System.exit` / `Runtime.exit|halt` / `Process.killProcess|killProcessQuiet|sendSignal`, then
calls `NativeGuard.arm()`. That loads `libvipfucker.so` and calls `nativeArm()`, which installs a
`SIGSYS` handler, sets `PR_SET_NO_NEW_PRIVS` and a seccomp filter trapping `exit_group` (AArch64
syscall 94) when its first argument is 28 — the status the NIS shell uses for a tampered app.

This bundle reproduces that statically, the same way the ReSeam patch does:

- `libvipfucker.so` is bundled for `arm64-v8a` and `x86_64` and added only to APKs that already
  ship native code for those ABIs. Builds with only 32-bit libraries cannot load the guard.
- The compiled extension dex (`app.daremote.vidhub.VidhubPremium`, `Callbacks`,
  `com.vipfucker.app.NativeGuard`) is added as the next free `classesN.dex`.
- `MyApplication.attachBaseContext` calls `VidhubPremium.markOfficial(context)` before the shell
  initialises, which arms the native guard and sets `mOfficial = true`.
- `MyApplication.onCreate` calls `VidhubPremium.init(context)` after the real application starts,
  which seeds preferences and repeats the licence injection while the decrypted classes appear.

## Premium state

`LicensesHelper.isVip()` and `SharedUtils.isLogon()` live in the decrypted dex, so neither Morphe
nor ReSeam can intercept them statically. Both reproduce the data state vipfucker forces:

| State | Seeded value |
| --- | --- |
| `isVip`, `vip`, `svip`, `isLogon`, `PERMANENT_VIP`, … | `true` in every plausible preference file |
| `vip_expire`, `last_retrieve_licenses_date`, … | `Long.MAX_VALUE` |
| `licenses`, `licenses_response_key` | `[]` |
| `vip_type` | `PERMANENT_VIP` |
| `VIDEO_PLAY_LIMIT_COUNT` | `Integer.MAX_VALUE` |
| `PLAYED_MEDIA_COUNT` | `0` |
| `LicensesHelper.setLicenses([VHLicense(0, null)])` | invoked once the real classes are visible |

`NEDialog.showRiskMessage`, `showDialog`, `showProbation` and `showToast` are neutralised, and
`exitApp` returns false. Only the shell dex is present at patch time, so these are the bytecode
half of the fix.

## Testing on a device

Uninstall any previous VidHub first so stale `shared_preferences` cannot overwrite the seeded
values. Install with an official installer tag so the NIS install-source probe has a chance to
pass even before the guard is armed:

```sh
adb install-multiple -r -i com.android.vending base.apk config.armeabi_v7a.apk
```

Some builds only accept a Chinese store installer; try `-i com.xiaomi.market` or
`-i com.huawei.appmarket`. Then open VidHub and check the purchase page and playback quota.
