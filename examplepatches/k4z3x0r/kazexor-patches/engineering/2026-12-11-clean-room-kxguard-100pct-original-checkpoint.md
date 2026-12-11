# Engineering Checkpoint — 100% Clean-Room KazeXor (`libkxguard.so` + `PatchCatalogExporter.kt`)

- **Date:** `2026-12-11`
- **Branch:** `dev` (based on `6a029fec`; `main` untouched)
- **Scope:** Eliminate the last two remaining third-party artifacts in the entire repository — replacing the prebuilt upstream `libnfkill.so` (`And64InlineHook`) binary with KazeXor's clean-room W^X AArch64 native engine **`libkxguard.so`** (`native/kxguard/`), and replacing Morphe's verbatim `util/PatchListGenerator.kt` template with KazeXor's clean-room **`PatchCatalogExporter.kt`**.

## 1. Clean-Room Native Guard Engine (`native/kxguard/` → `libkxguard.so`)

### Architectural Improvements Over Legacy `libnfkill.so`
1. **Zero Third-Party Code (`0` `And64InlineHook` / `A64HookFunction`):**
   - Authored completely from scratch in standard C17/C23 across [`native/kxguard/kx_policy.h`](../native/kxguard/kx_policy.h), [`native/kxguard/kx_a64_reloc.h`](../native/kxguard/kx_a64_reloc.h), [`native/kxguard/kxguard.c`](../native/kxguard/kxguard.c), [`native/kxguard/test_kxguard_host.c`](../native/kxguard/test_kxguard_host.c), and reproducible NDK-free builder [`native/kxguard/build_kxguard.py`](../native/kxguard/build_kxguard.py).
2. **Strict W^X Memory Hygiene (`rwx_maps = 0`):**
   - Allocates one 16 KB anonymous slab via `/proc/self/maps` gap scanning within `±112 MiB` of `libc.so` as `PROT_READ | PROT_WRITE`, populates bridges and relocated trampolines, flushes `CTR_EL0` (`dc cvau`/`ic ivau`), and seals the slab permanently to `PROT_READ | PROT_EXEC` before patching `libc.so`.
   - Restores every patched `libc.so` code page immediately back to `PROT_READ | PROT_EXEC` — leaving **zero `rwxp` mappings** in `/proc/self/maps` after `JNI_OnLoad` returns.
3. **ARMv8.5-A BTI + PAC Native Compliance & Minimal 4–8 Byte Patching:**
   - Preserves existing `bti c` landing pads (`killpg`, `syscall`: overwrites only `+0x04` = **4 bytes**), converts `paciasp` entries cleanly to `bti c` + near `B` (**8 bytes**), and returns from the near trampoline slab back into `libc.so` using direct PC-relative `B` (`PSTATE.BTYPE = 00`) so strict hardware-BTI CPUs never fault with `SIGILL`.
   - Compiled with `-mbranch-protection=standard`, `GNU_RELRO`, `BIND_NOW`, `GNU_STACK RW` (non-executable), `.note.android.ident` (API 26), and **16 KB `PT_LOAD` alignment** (`3/3` segments at `0x4000`, `13,752` B, SHA-256 `dbb45e6274db4bc29139d748a9e7caf9fee6f1b226dd47eef6b3e8d2cecacaf4`).
4. **Widevine L1 Preserved & Full 8-Target Coverage:**
   - Intercepts fatal self-termination signals (`SIGQUIT`/`SIGABRT`/`SIGBUS`/`SIGKILL`/`SIGSEGV`/`SIGTERM`) on `kill`, `killpg`, `raise`, `pthread_kill`, parks tamper `abort()` threads, blocks self-exit/kill syscalls (`SYS_exit=93`, `SYS_exit_group=94`, `SYS_kill=129`, `SYS_tkill=130`, `SYS_tgkill=131`), and blocks crash-watchdog DNS (`bugsnag.com`, `logs.netflix.com`) on `getaddrinfo` / `android_getaddrinfofornet` without touching MediaDrm or streaming APIs.

## 2. Clean-Room Catalog Exporter (`PatchCatalogExporter.kt`)
- Replaced verbatim Morphe template `patches/src/main/kotlin/util/PatchListGenerator.kt` with clean-room KazeXor [`patches/src/main/kotlin/app/zaxor/patches/shared/PatchCatalogExporter.kt`](../patches/src/main/kotlin/app/zaxor/patches/shared/PatchCatalogExporter.kt), wired in [`patches/build.gradle.kts`](../patches/build.gradle.kts).
- Verified byte-for-byte Morphe schema compatibility via `:patches:generatePatchesList` (`git diff patches-list.json` changed only the `Bypass tamper protection` description).

## 3. Verification Matrix (Rule 17 Honest Statuses)

| Check | Status | Details |
| :--- | :---: | :--- |
| Host C Unit Tests (`native/kxguard/test_kxguard_host.c` via `build_kxguard.py`) | `PASS` | `6/6` suites PASS (`-Wall -Wextra -Werror`): signal bitmask, syscall filter, case-insensitive DNS filter, real Android 15 `killpg` `TBNZ` relocation, `ADRP`/`CBZ`/`B.cond`/`BL`/`LDR literal` relocation, 8-byte aligned bridge |
| Live Physical ARM64 Android 15 Execution (`49d8c506`, Xiaomi 12T Pro) | `PASS` | Executed standalone AArch64 harness loading `libkxguard.so` on real Android 15 Bionic: `jni=0x10006`, `hooked=8/8`, `near=8/8`, `rwx_maps=0`, blocked `kill(TERM)`/`killpg(KILL)`/`raise(ABRT)`/`pthread_kill(SEGV)`/`syscall(129,93)`/`bugsnag.com`/`LOGS.NETFLIX.COM`, passed `kill(0)=0`, `killpg(-1,0)=-1`, `syscall(172)=30349`, `getaddrinfo(127.0.0.1)=0` (`RESULT: ALL_PASS`, `fails=0`) |
| Fresh Non-Cached Full Gradle (`test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList --rerun-tasks`) | `PASS` | `210/210` tasks executed (`1m 49s`), AnimalSniffer API 26 clean, `NetflixExtensionSyncTest` verified ELF64 `EM_AARCH64`, exports, and zero `And64InlineHook`/`A64HookFunction`/`NFKill` strings |
| Full-Repo Provenance & Binary Audit (`811` production `.kt`/`.java`/`.c`/`.h` files + bundled `.so`) | `PASS` | `MODIFIED_BY=0`, `THIRD_PARTY_HITS=[]`, sole bundled `.so` is clean-room `libkxguard.so` (`so_16kb=1/1`, `blockers=0`, `warnings=0`) |
| Morphe CLI `--validate` + Live Patched Netflix APK Launch with `libkxguard.so` | `NOT_RUN` / `REAL_DEVICE_TEST_REQUIRED` | Stock Netflix APKS not staged in workspace; `libkxguard.so` itself passed live ARM64 execution on Android 15 (`49d8c506`), while full patched Netflix APK playback/Widevine L1 check awaits stock APKS patching on device |
