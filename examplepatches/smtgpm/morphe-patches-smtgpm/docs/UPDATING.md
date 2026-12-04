# Updating the patches for a new Belote.com version

The native patches do not use fixed addresses. They find everything by **name** in
[`targets.txt`](../patches/src/main/resources/belote/targets.txt): methods, fields, hook sites
and the instructions they change. A normal game update (same code recompiled) usually needs
**no change at all**. When a target moved, the patch that needs it stops with the reason, and
`tools/check_update.py` tells you which line of `targets.txt` to change.

This guide is written so that it can be followed step by step, including by an AI assistant
that cannot run commands: you run the commands, paste the outputs.

## 1. Get the new version

From a phone with the new version installed from the Play Store (or download the `.apkm` of the
new version from APKMirror and skip this step):

```bash
adb shell pm path com.gameduell.mobile.belote
```

Pull the two files it lists (`base.apk` and `split_config.arm64_v8a.apk`) and bundle them:

```bash
adb pull <path>/base.apk
adb pull <path>/split_config.arm64_v8a.apk
zip -0 belote-NEW.apkm base.apk split_config.arm64_v8a.apk
```

## 2. Check the targets

Needs Python 3 only:

```bash
python3 tools/check_update.py belote-NEW.apkm
```

- `ALL OK`: go to step 4.
- Some `FAILED line N: ...` lines: go to step 3.
- An `ERROR:` line before any target (metadata version not supported, encrypted metadata, no
  arm64 library): the game changed its engine or protection. That needs a deeper look than this
  guide; see "When it is more than renamed targets" below.

## 3. Fix `targets.txt`

Each failure names the line of `targets.txt` and gives hints. Typical cases:

| Message | Meaning | Fix |
|---|---|---|
| `class X: 0 matches. closest classes: Y, ...` | The class was renamed or moved to another namespace | Use the right name from the hint on that line |
| `Cls::M(n): 0 matches. candidates in the class: M2(k), ...` | Method renamed, or its parameter count changed | Use the new name and/or count |
| `Cls::M(n): 2 matches` | An overload was added | Add the overload number (1-based, in metadata order) at the end of the line, as `menu_show` does |
| `Cls.f: field not found. closest fields: ...` | Field renamed | Use the new field name |
| `0 loads of 0.35 into s0, expected 1. float loads in this method, in order: ...` | A wait value or count changed in that coroutine | Pick the value from the list that plays the same role; adjust `<old>`, `<which>` and `<count>` |
| `<d__*>` / `<b__*>` class or method not found | Compiler-generated names keep their prefix; the number is matched by `*` | Check the method still exists in the hint list |
| `no longer reads offset 0x20` (`const` line) | The generic base class layout changed | Find the new offset of `view` in `MenuUIViewController.RefreshShop`; see below |
| `first instruction ... is PC-relative` (`hook` line) | The hooked method now starts with an instruction that cannot be moved | Needs a different hook site; see below |

The line formats are explained at the top of `targets.txt`. Run step 2 again until it prints
`ALL OK`.

### Prompt for an assistant

> Here is the output of `tools/check_update.py` for a new Belote.com version, the repository's
> `docs/UPDATING.md` and `patches/src/main/resources/belote/targets.txt`. Propose the exact
> changed lines of `targets.txt`, one per failure, following the table in step 3. Do not change
> anything else.

Paste the three texts after it.

## 4. Build and patch

```bash
./gradlew :patches:buildAndroid
```

(Needs `ANDROID_HOME` pointing to an Android SDK.) The bundle is `patches/build/libs/patches-*.mpp`.
Patch the new `.apkm` with Morphe Desktop, or push the change and let Morphe Manager patch it:

```bash
java -jar morphe-desktop.jar patch -p patches/build/libs/patches-<version>.mpp belote-NEW.apkm
```

The patcher log line `Belote.com <version>: IL2CPP metadata v31, 111 targets, 38 edits, 0 not found`
confirms everything resolved. A patch whose targets are missing stops with the same messages as
`check_update.py`.

## 5. Test in the game

The checks prove the patches found the same code; only the game shows they still do the right thing.

| Patch | How to test |
|---|---|
| Claim rewards automatically | Launch when the free spin is ready: no wheel, the chip counter counts up. Open "My packs" with several packs: they all open fast. Finish a mission in a game: it is claimed and the next one appears |
| Remove full-screen ads | Start a Solo game (with ad blocking off) |
| Speed up the game | The result screen appears right after the last trick. Start the game behind a VPN: no "cannot sync" error loop |
| Keep the game connection in the background | During an online game, switch to another app for a minute and come back: still at the table. A "Game still connected" notification shows meanwhile |
| Show win rates at the table | Start a game: a small box with the win rate (the profile's overall win rate) appears above each real player's name, none for bots |
| Browse the tricks of the round | After two tricks, "< 2/2" shows under the Last trick panel; the arrows show the earlier tricks |
| Disable analytics and tracking | `adb logcat`: "App measurement deactivated via the manifest" and Braze "outbound network requests are now disabled" |
| Rotate in both landscape directions | Turn the phone upside down |
| MicroG-RE support | Log in with Google |

If a patch misbehaves, read the game's log right after it happens, without restarting the game:
`adb logcat -d -s Unity:*`.

## 6. Release

Commit on `dev` with a `fix:` message (for example `fix: Support Belote.com 2.13.0`), update
`Constants.VERSION`/`VERSION_CODE` to the tested version, and push. The workflow publishes a
pre-release; merge `dev` into `main` for a stable release.

## When it is more than renamed targets

- **The hook logic must change** (a method now takes different arguments, a field has a new
  meaning): edit `native/belote/hooks.c` and run `python3 native/belote/build.py` (needs
  `clang-18` and `ld.lld`). It regenerates `shared/NativeData.kt` and refuses a payload that is
  not position independent.
- **A field of a generic base class moved** (`const` lines): the metadata does not store those
  offsets. Disassemble the named method and look for the `ldr` that reads the view, or add a
  hook that logs it.
- **New metadata version or encrypted metadata**: the readers in `tools/belote_targets.py` and
  `shared/il2cpp/` support IL2CPP metadata v29 and v31.

The Python tool and the Kotlin code (`patches/.../belote/shared/il2cpp/`) implement the same
rules; change both together.
