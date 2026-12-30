# YouCut

`com.camerasideas.trimmer`, `COMPATIBILITY_YOUCUT`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Checked 2026-11-13 against com.camerasideas.trimmer 1.722.1225 (versionCode 1225, Google
Play arm64-v8a split set merged; signer CN=CameraIdeas, cert SHA-256 0920a104...8d74).

The app was dropped on 2026-10-09 (issue #44) because every re-signed build was SIGKILLed
by a native signature/anti-debug gate. morphe-patcher's rawResourcePatch can rewrite a
native library, so that blocker is now handled in-patch.
  - Disable native signature check (rawResourcePatch): libisvideoengine.so verifies the
    signing certificate and checks for a debugger at load time and calls
    kill(getpid(), SIGKILL) when either fails. The single "mov w1, #9; bl kill@plt" call
    (unique in the library) is replaced with a NOP, so the gate returns 1 instead of
    killing the process. Only the arm64 library is patched (see the 2026-11-26 note).
  - Enable Premium: client-side. store/billing/d.d(Context)Z reads the "SubscribePro" /
    "com.camerasideas.trimmer.vip" preferences, User.expireType and the fup/redeem package
    flags; 82 call sites use it (editor gates, export watermark, template locks, ads). It
    returns true now. Server-side Pro services (cloud/AI) can still be refused by InShot.
  - Disable ads: the app mediates through AppLovin MAX (all formats; the Unity/IronSource/
    Vungle/Mintegral/Pangle/InMobi classes are MAX adapters) and also loads Google Mobile
    Ads directly through its own banner/interstitial/rewarded wrappers. The app's placement
    switch (mobileads/a, boolean(String), the path a Pro user takes) is forced false, and
    the GMA + MAX load/show entry points are neutered with MAX views kept GONE.
  - Disable telemetry: Firebase Analytics (two app emitters reach the Analytics collector)
    and Crashlytics (59 recordException call sites plus automatic capture); both emitters
    return at once, every public void FirebaseCrashlytics method is a no-op, and the
    manifest collection switches are forced off. Firebase Messaging is not used. Tencent
    xlog is local logging (no upload path), and the bundled libapminsighta/b.so are not
    referenced by any dex class.
Smoke-tested and bytecode-verified; the native kill site is asserted in the emitted APK.
NOT run on a device.

2026-11-25: updated to version 1.730.1226 (versionCode 1226; Google Play arm64-v8a merge,
same signer). All four patches' anchors re-verified by YouCutSmokeTest, including the single
"mov w1, #9; bl kill" site in libisvideoengine.so. The Pro gate moved from store/billing/d
to store/billing/c (same d(Context)Z, 82 callers); the Disable ads anchor now matches any
static boolean(Context) in the billing package instead of the class name.

2026-11-26 (#190): multi-ABI APKs (APKMirror bundle with armeabi-v7a copies) are now
accepted; only the arm64 library is patched and the v7a copy is left as is (a 64-bit device
never loads it). 32-bit-only devices are unsupported. Runtime NOT_RUN; the multi-ABI case
is verified with a synthetic APK (arm64 base + dummy v7a entry), not the real APKMirror bundle.

## Newer notes
