# AGENTS.md — `gboard-voicefirst`

## 1. Minimal-Delta Philosophy
- Intervene **only** where our voice-first philosophy genuinely differs from Google's.
- Defer all surrounding implementation detail to Google's native plumbing whenever it aligns.
- Never build heavy custom workarounds when a small native hook, existing override pref, or bare session directive works.
- Keep every patch small enough to upgrade effortlessly across Gboard releases — or delete the day Google aligns with us.

## 2. Zero Hardcoded R8 Names
- Never hardcode obfuscated Gboard class, method, or field names in patches or Java runtime code.
- Always discover targets dynamically in Kotlin patches via stable string anchors, resource IDs, structural signatures, and dataflow checks.
- Rewrite stub direct-bytecode host-bridge methods on `VoiceFirstRuntime` / `GboardPhenotypeRuntime` using `replaceMethodBody(...)` from `PatchHelpers.kt` instead of reflection.

## 3. Register Safety
- Never guess scratch registers when injecting Dalvik bytecode.
- Verify liveness with `checkRegisterDeadFrom(...)` from `PatchHelpers.kt` (fail-loud on any ambiguity or reachable switch payload).
- Keep `invoke-*` operands in `v0..v15`, or use `invoke-*/range` plus `check-cast` when a register may exceed `v15` or needs an exact verifier type.

## 4. Device-Protected (`DE`) Storage Rule
- Gboard reads its settings from **Device-Protected (`DE`) storage**, not Credential-Encrypted (`CE`) storage.
- Always access SharedPreferences via `createDeviceProtectedStorageContext()` (see `VoiceFirstRuntime.dePreferences(Context)`).

## 5. Privacy Rule
- Gate all transcript, utterance, and session `logcat` logging behind `Log.isLoggable("VoiceFirstDebug", Log.DEBUG)`.
- Never log user speech or dictated text unconditionally.

## 6. Verification Checklist
- Build with `./gboard-voicefirst-patch/scripts/build-apk.sh` and confirm all 7/7 patches apply cleanly, `sanitize-and-sign.py` succeeds, and APK signatures verify.
- Inspect every rewritten host bridge and injected hook method with `dexdump` to confirm exact types and zero verifier hazards.
- When installing on device, verify AOT/verifier cleanliness with `cmd package compile -m verify com.topgboard.voicefirst`.
- Keep root and `gboard-voicefirst-patch/` copies of `patches-list.json` and `patches-bundle.json` in sync.
