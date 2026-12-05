# Why the patched app crashes, and what the patch does now

Written from the APK **and** from device logs. Target: `tvQuickActions_Pro_v3.8.0_427.apk`
(`dev.vodik7.tvquickactions`, versionCode 427).

## Summary

The app aborts on any APK that is not signed with the developer's certificate, before it draws a
frame. The abort is native: `libd.so` carries an anti-tamper constructor that destroys a global
mutex, and every thread that locks that mutex afterwards dies in libc's FORTIFY check.

Two APKs were built to prove the point. `V0` is the untouched APK, **only re-signed** - not one
byte of dex changed. It crashes exactly like the patched one:

```
F libc: FORTIFY: pthread_mutex_lock called on a destroyed mutex (0x78a6dbe5a8)
F libc: Fatal signal 6 (SIGABRT), code -1 (SI_QUEUE) in tid 17677 (DefaultDispatch)
```

So the bundle needs **two** patches, not one: the licence grant (Java) and the engine disarm
(native). The current release had dropped the second one, which is why every build crashed.

## 1. The native abort

`readelf -d lib/arm64-v8a/libd.so` gives `INIT_ARRAY` at `0xbf96e8`, 13 slots. The table is filled
at load time by `R_AARCH64_RELATIVE` relocations, so the entries read as zero in the file and the
constructor addresses live in `.rela.dyn`:

| slot | constructor | what it is |
|---|---|---|
| `INIT_ARRAY[0]` | `0xb606a4` | engine init |
| `INIT_ARRAY[1]` | `0xb60cd8` | engine init, guards itself with a variable |
| `INIT_ARRAY[2]` | `0x68fb4c` | **anti-tamper**: destroys a global mutex |
| … | `0x6d35f8`, `0x6e35dc`, `0x6e90e8`, `0x6ed20c`, `0x6ef064`, `0x6f0a08`, `0x6f5a08`, `0x700170`, `0x869814` | OpenSSL / libc++ initialisers |

The verification routine starts at `0x6e2b80` (`stp x29, x30, [sp, #-96]!`), and it is salted with
traps for a modified APK: `udf #0` at `0x6e2e1c` and `0x6e2e30` (SIGILL), and stores of the markers
`0xdead`/`0xdeadbeef` to a null pointer at `0x6e30d0`, `0x6e33f8`, `0x6e3414` (SIGSEGV). It is
called from four places: `0x6d4db4`, `0x8492f0`, `0x849700`, `0x85ed34`.

A first pass through the binary looked only for `pthread_mutex_destroy` *directly inside* a
constructor and concluded there was no anti-tamper. That pass was wrong: the constructor calls a
blob of obfuscated code, and the destroy happens inside it. The device log settles the question.

### What the patch changes in the library

| Address | Now | Becomes |
|---|---|---|
| `.rela.dyn` addend for `INIT_ARRAY[2]` | `0x68fb4c` | `0xb60cd8` (the guarded constructor) |
| `0x6e2e1c`, `0x6e2e30` | `udf #0` | `nop` |
| `0x6e30d0`, `0x6e33f8`, `0x6e3414` | trap stores | `nop` |
| `0x6d4db4`, `0x8492f0`, `0x849700`, `0x85ed34` | `bl 0x6e2b80` | `nop` |

The routine itself is not removed and not stubbed. Two earlier attempts failed for opposite
reasons: gutting its prologue (`mov w0, wzr; ret`) came up half-initialised and killed
`nativeActions`, the JNI entry every key-code injection goes through; running it in full never
returns on a re-signed APK and the app ANRs during startup. Dropping its four callers is what
leaves the engine working.

The 32-bit build (`lib/armeabi-v7a/libd.so`) gets the same treatment, with `bx lr` in place of the
constructor being redirected - there is no guarded constructor to borrow there - and `nop.n`
pairs over the four Thumb `BL`s. Android TV 10 boxes are often 32-bit, so both are patched.

Every address above is checked against the file before anything is written, and the patch refuses
the APK when a guard does not match, so it cannot corrupt a different build.

## 2. The licence path, and why one Java method is enough

```
J3/i   policy (reads "com.google.android.vending.licensing.ServerManagedPolicy")
  a()Z                      allowAccess()
  b(I,LJ3/h;)V              processServerResponse()

J3/d   licence checker (binds ILicensingService)
  b(LJ3/e;)V                checkAccess(), declared-synchronized
  c(LJ3/g;)V                verify() after a server response

J3/e   callback: a(I) = allow, c(I) = applicationError, e(I) = dontAllow
```

`checkAccess()` opens like this (smali, `.locals 7`):

```
monitor-enter p0
:try_start_0
iget-object v0, p0, LJ3/d;->d:LJ3/i;
invoke-virtual {v0}, LJ3/i;->a()Z      # policy.allowAccess()
move-result v0
if-eqz v0, :cond_0
    const/16 v0, 0x100                 # LICENSED
    invoke-interface {p1, v0}, LJ3/e;->a(I)V
    goto :goto_1                       # monitor-exit; return
:cond_0
    ...bind the service, ask the server...
```

With `allowAccess()` returning true the checker answers `allow(256)` on its first two instructions,
without binding anything and without a server round-trip. `LicenseValidator` re-checks the same
method after a response. The only callers of `J3/i;->a()Z` are `J3/d` and `J3/g`, so this one
method is the whole licence grant:

```smali
.method public final a()Z
    .locals 1
    const/4 v0, 0x1
    return v0
.end method
```

## 3. What the previous five-transform bundle also broke

Those transforms were chasing this same crash and were never the cause. Three of them emit
instructions the verifier rejects, and they are gone:

- **licence checker**: `invoke-interface {v1}, LJ3/e;->c(I)V` - one register for a two-word call,
  `v1` untyped, callback `c` is `applicationError` rather than `a` (`allow`), emitted over the
  method's `monitor-enter`.
- **preference-store factory**: `Context.getSharedPreferences(String, int)` emitted with register
  count 2 instead of 3, and the `.preferences_pb` suffix blanked, which `E3.D` validates and
  rejects with `IllegalStateException`.
- **Firebase heartbeat**: `return-object` before `monitor-exit`, and a catch handler that opens
  with `throw v0` instead of `move-exception`.

The DataStore shared-counter rewrite was type-correct but unnecessary: `nativeGetCounterValue(J)I`
returns `int`, and with the native abort gone nothing forces the counter to be avoided.

## 4. What the bundle does now

| Patch | Kind | What it changes |
|---|---|---|
| **Unlock premium** | bytecode | `J3/i;->a()Z` returns true |
| **Unlock native engine** | native library | `libd.so` anti-tamper disarm, ARM64 + ARM32 |
| **Never stop itself** | bytecode | drops `am force-stop dev.vodik7.tvquickactions` before the shell |

## 4a. The third failure: the app stops itself once ADB works

With "Use ADB speed up" enabled the app runs its stop actions over its own ADB server:

```
05:43:05.504  AndroidRuntime: Calling main entry dev.vodik7.tvquickactions.server.Server
05:43:07.493  ActivityManager: Force stopping dev.vodik7.tvquickactions ... from pid 5989
05:43:07.501  ActivityManager: Scheduling restart of crashed service .../.KeyAccessibilityService
```

`am force-stop` needs the ADB connection, so the loop only starts when the speed-up server is up:
the app stops itself, the services restart, the server starts again, and it stops itself again -
every 13 to 70 seconds. `Never stop itself` drops that command in the service's command runner and
in the shell helper a custom "ADB command" action uses, so no action - Stop recent apps, Restart
app, Force stop app - can stop the app.

`Unlock native engine` depends on `Unlock premium`, so selecting it runs both.

## 4b. The second failure: dex version against the device's Android

An ARM32 box (Android 9, API 28) rejected the rebuilt dex outright:

```
Didn't find class "dev.vodik7.tvquickactions.App"
Suppressed: java.io.IOException: Failed to open dex files from .../base.apk
  because: Unrecognized version number in .../base.apk: 0 4 0
```

The original `classes.dex` is **037** (`dex\n037`), which is what R8 emits for a `minSdk 24` app.
Rebuilding it with smali's default API level produced **040**, and only API 30+ accepts that. The
pipeline now pins the level to the input dex:

```
smali -a 24   -> 037   (matches the original)
smali -a 26   -> 038
smali -a 30   -> 040
```

`make_variant.sh` takes `SDK` (default 26) and every rebuild must use `SDK=24` for this APK. The
same applies to anything else that writes the dex - including Morphe's own writer: a bundle that
emits a newer dex version installs and runs on new devices and dies on old ones with this exact
message, with no crash and no tombstone.

## 5. Variants used for the bisect

Built with `work/lead/pipeline/make_variant.sh` and `add_libpatch.py` (baksmali/smali → repack →
zipalign → apksigner; no Gradle, no Morphe artefacts needed):

| Variant | Contents | Device result |
|---|---|---|
| `V0` | re-signed only | **crashes** - destroyed mutex (proves the crash is native) |
| `V1` | licence grant only | **crashes** - same, one thread later |
| `V4` | `libd.so` disarm only | **starts**, no FORTIFY; shows NotLicensed (no licence patch, as designed) |
| `V5` | `libd.so` disarm + licence grant | starts, licensed (this is the shipped patch) |

```
adb logcat -c && adb install -r V5.apk && adb logcat | grep -E "AndroidRuntime|FORTIFY|FATAL"
```

## 6. Toolchain

`/opt/jdk21` (Temurin 21), jadx 1.5.1, apktool 2.10.0, apksigner + zipalign, smali/baksmali 3.0.9,
androguard 4.x, capstone 5, pyelftools, objdump/readelf.
