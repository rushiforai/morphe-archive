# tvQuickActions 3.9.0 (435) — native investigation log

Findings that shaped `nativeEngine39Patch`. Every offset below was verified against the
shipped `libd.so` / `liba.so` of versionCode 435.

## arm64 (Samsung G990E, Android 16) — solved

1. Patching only the constructor `0x68F434` gives `SIGILL` at `0x6E7ACC` inside
   `linker64 call_constructors`: the anti-tamper plants `udf #0` instructions.
2. Replacing those `udf` with `nop` turns the crash into `SIGSEGV` at `0x6E7DCC`, because the
   `udf` is the *target of a jump table* — the branch falls through into table data.
3. The fix is to cut the calls into the verification routine (`bl 0x6E747C` from `0x6D9118`,
   `0x8493EC`, `0x871514`, `0x871654`) and leave the traps alone: without callers they are
   unreachable.

## arm32 (Android TV 10, armeabi-v7a) — partially solved

Ordered by what the logs proved, not by what looked plausible:

- The punishment fires on a **re-signed APK only**: a build with zero modified bytes still dies
  with `FORTIFY: pthread_mutex_lock called on a destroyed mutex`, so the trigger is the signature
  and the payload is in a **constructor**, not in the code the constructors call.
- Disabling one constructor is not enough: **all ten** `init_array` entries of `libd`
  (`0x308440, 0x34BBF0, 0x359BC0, 0x35E520, 0x361664, 0x362CF0, 0x364750, 0x368D14, 0x375830,
  0x4BBBF0`) must return before the app starts at all.
- With the app alive, the **ADB server process** still died. Milestones inside `Server.main`
  showed it reached `Looper.loop()` and installed a shutdown hook that never fired, so it was not
  `System.exit`: the process was killed from native code.
- The engine's start-up coroutine (`Q3/h2->o`) calls `System.load("/data/app/…/lib/arm/liba.so")`
  and **dies inside that call**; disabling the **twelve** `liba` constructors
  (`0x38B040, 0x3C5FCC, 0x3E4F88, 0x3E9BEC, 0x3F0AD0, 0x3F1534, 0x3F21D0, 0x3F6568, 0x402048,
  0x6641D0, 0x68486C, 0x68C53C`) makes the load succeed.
- After that, `p0.e.native*` wrappers abort the runtime with `JNI DETECTED ERROR: mid == null`:
  `nativeControl` looks a Java callback up by name and `GetMethodID` fails. Guarding the Java
  wrappers with a null check does not help (the object is not null), and returning early from all
  five wrappers silently kills the input path.
- Working state: neutralise the **entry** of `Java_p0_e_nativeControl` (`0x2795BC` -> `bx lr`).
  `nativeDispatch` (`0x2FC7E0`), `nativeCursor` (`0x67AB38`) and `nativeRender` (`0x67B538`) are
  the input path and must keep their original code. A no-op on `nativeDispatch` must at least
  return a valid reference (`movs r0,#0; bx lr`), otherwise Java stores garbage and ART aborts
  with `use of invalid jobject`.

## Known limitation

With the above, the default (in-process) mode works but needs a few clicks, and the
separate-process mode still does not answer. The remaining defect is the failing
`GetMethodID` inside `nativeDispatch`: its name and signature are obfuscated (the string table is
encrypted and the calls go through a jump table), so finding it needs a string deobfuscator
rather than more log rounds.

## Version-agnostic patching

`genericEnginePatch` (Kotlin) and `docs/elfscan.py` + `docs/generic_patch.py` (the reference
implementation used to verify it) discover every target from the library itself:

| Target | How it is found |
|---|---|
| constructors | `DT_INIT_ARRAY` + `DT_INIT_ARRAYSZ`; each slot is pointed at an existing `ret` / `bx lr` in the same library |
| `pthread_mutex_destroy`, `dlclose` | `DT_JMPREL` jump-slot relocation names the symbol, then the PLT stub body is decoded (`add ip,pc` + `add ip,ip` + `ldr pc,[ip]`) to get the stub of that symbol |
| call sites of those stubs | every `bl`/`blx` in the LOAD segments whose computed target is the stub |
| `Java_p0_e_nativeControl` | `DT_SYMTAB` + `DT_STRTAB` |

Verified against versionCode 435: the scanner reports the same ten `libd` constructors, the same
twelve `liba` constructors, `pthread_mutex_destroy` at `0x7C78A0` with **five** call sites and
`0x8EFF20` with **four** — exactly the numbers that had been found by hand, which is what makes the
structural approach trustworthy for the next release.
