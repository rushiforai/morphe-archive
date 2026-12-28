# Samsung Music 16.2.46.0 — Non-One UI compatibility analysis

Target APK: `com.sec.android.app.music`  
Version: `16.2.46.0`  
Version code: `1624600200`  
Min SDK: `28`  
Target SDK: `36`  
APK SHA-256: `9d1e35cf0311f6713acd213df0253ac998a00db84404e047de5cb0d734f06235`

Analysis was performed against the supplied APK's `classes.dex`, `classes2.dex`, and binary `AndroidManifest.xml`. Counts below use the same matching rules as the adapted patch helpers rather than carrying forward the 16.2.45.1 constants.

## Manifest

Samsung Music declares 12 `uses-library` entries. Exactly one is required:

| Library | Original required flag |
|---|---:|
| `com.samsung.device` | `true` |
| The other 11 declarations | `false` |

No required `uses-native-library` declaration was found. The compatibility patch changes only `com.samsung.device` to optional and leaves the other declarations untouched.

## One UI framework references

Using the upstream matcher — owner begins with `Landroid/`, member name matches `^(sem[A-Z]|SEM_|mSem[A-Z])` — the APK contains:

| Reference type | Sites | Unique signatures |
|---|---:|---:|
| One UI method call sites | **72** | 54 |
| One UI field access sites | **7** | 5 |

The 72 method sites comprise 62 virtual calls and 10 static calls. No `invoke-super` site matched this One UI member filter. The 7 field sites are:
- `Configuration.semDisplayDeviceType`: 3 reads/writes
- `Build.VERSION.SEM_INT`: 1
- `UserHandle.SEM_OWNER`: 1
- `Configuration.semDesktopModeEnabled`: 1
- `Build.VERSION.SEM_PLATFORM_INT`: 1

The patch fails closed if the target APK produces different method or field site counts.

## SQLite collation strings

The patch helper rewrites both DEX `const-string` instructions and initial values of static String fields.

- `COLLATE LOCALIZED_NATURAL` const-string sites: **117**
- Static String field values: **2**
- Total rewrite targets: **119**

Each target is changed to `COLLATE LOCALIZED`. The patch fails closed unless the helper reports exactly 119 rewritten values.

## Updated fingerprints

**SoundAlive fallback**

`Lcom/samsung/android/app/music/util/d;->o(Landroidx/fragment/app/L;IZ)V`

Matched by:
- `android.media.action.DISPLAY_AUDIO_EFFECT_CONTROL_PANEL`
- `launch() but no action.`

The first `android.util.Log.i` in this method is immediately followed by `IF_EQZ v1`. The DEX has already called `Boolean.booleanValue()` and moved the primitive result into `v1`; therefore the injected helper descriptor is `available(Z, Context): Z`, not an Object-typed parameter. The fallback checks whether Android's standard audio-effect panel can handle the intent.

**MediaBrowser system-caller fallback**

`Lcom/samsung/android/app/musiclibrary/core/service/browser/b;->a(Landroid/content/Context;Ljava/lang/String;)Z`

Matched by:
- `This request is not valid name`

The method has 12 registers and 2 incoming parameter registers, leaving local register `v0` for the injected platform-signature check. A platform-signed ROM caller is accepted; other callers continue through Samsung's original validation.

## Morphe Manager selection

`Non-One UI Compatibility` is published as a separate, visible patch. It is disabled by default and must be enabled manually alongside the user's chosen visual patches on non-One UI ROMs. It is no longer an implicit dependency of the Full Player, Library Theme, or Mini Player patches.

## Device validation status

This is static APK/DEX/manifest analysis and a compile-time patch preparation report. It does not claim that every non-One UI ROM has been device-tested. Runtime validation is still required on Samsung One UI and on non-Samsung Android devices, including a ROM with platform-signed SystemUI/Bluetooth.
