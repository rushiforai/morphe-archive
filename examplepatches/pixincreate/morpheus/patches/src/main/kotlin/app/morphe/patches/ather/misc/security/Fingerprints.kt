/*
 * Ather Morphe patches.
 * Copyright 2026 pixincreate.
 * SPDX-License-Identifier: Apache-2.0
 */

package app.morphe.patches.ather.misc.security

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches the security-check factory the app runs on start-up.
 *
 * ```
 * public static CheckResult b(boolean developerOptionsEnabled)
 * ```
 *
 * The method returns `DeveloperOptionsEnabled` when Developer Options are on,
 * `Compromised` when root, LSPosed or Frida indicators are found and `Secure`
 * otherwise. MainActivity stores the result in the Compose state that gates the app
 * behind a blocking warning screen.
 *
 * The names are obfuscated, and the 13.5.1 build renamed every one of them:
 * `SecurityCheck` -> `w`, `CheckResult` -> `v`, `Secure` -> `u`,
 * `Compromised` -> `s` and `DeveloperOptionsEnabled` -> `t`. The fingerprint pins
 * the defining class, the method name and the signature the 13.5.1 build ships.
 */
internal object SecurityCheckFingerprint : Fingerprint(
    definingClass = "Lcom/ather/common/utils/coreUtils/w;",
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Lcom/ather/common/utils/coreUtils/v;",
    parameters = listOf("Z"),
)

/**
 * Matches the same check in Ather 13.6.0, where the factory moved to `i0`.
 *
 * ```
 * public static i0.a b(boolean developerOptionsEnabled)
 * ```
 *
 * The result is `i0.a.a` (`Compromised`), `i0.a.b` (`DeveloperOptionsEnabled`) or
 * `i0.a.c` (`Secure`). The old `coreUtils.w` class is now an unrelated enum.
 */
internal object SecurityCheck1360Fingerprint : Fingerprint(
    definingClass = "Lcom/ather/common/utils/coreUtils/i0;",
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Lcom/ather/common/utils/coreUtils/i0\$a;",
    parameters = listOf("Z"),
)

/**
 * Matches the 14.0.0 local check, which moved to `o0`.
 *
 * ```
 * public static o0.a b(o0, boolean developerOptionsEnabled, int mask)
 * ```
 *
 * The result subtypes are `o0.a.a` (`Compromised`), `o0.a.b`
 * (`DeveloperOptionsEnabled`) and `o0.a.c` (`Secure`).
 */
internal object SecurityCheck1400Fingerprint : Fingerprint(
    definingClass = "Lcom/ather/common/utils/coreUtils/o0;",
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Lcom/ather/common/utils/coreUtils/o0\$a;",
    parameters = listOf(
        "Lcom/ather/common/utils/coreUtils/o0;",
        "Z",
        "I",
    ),
)

/**
 * Matches [com.ather.common.utils.coreUtils.SecurityCheck.performSecurityCheck].
 *
 * ```
 * public final CheckResult performSecurityCheck(boolean developerOptionsEnabled)
 * ```
 *
 * The 13.5.0 build ships this class under its real name. The 13.5.1 build obfuscates
 * it (see [SecurityCheckFingerprint]), so the patch tries that one first.
 */
internal object PerformSecurityCheckFingerprint : Fingerprint(
    definingClass = "Lcom/ather/common/utils/coreUtils/SecurityCheck;",
    name = "performSecurityCheck",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/ather/common/utils/coreUtils/SecurityCheck\$CheckResult;",
    parameters = listOf("Z"),
)

/**
 * Matches the native signature guard that closes the app when the APK is not signed
 * by Ather.
 *
 * ```
 * public final boolean a(c callback)
 * ```
 *
 * `MainActivity.onCreate` calls the guard before it does anything else and returns
 * when the guard returns false. The class loads the native `atherkeys` library and
 * asks it to verify the APK's signing certificate, then runs the callback when the
 * check fails. A re-signed build therefore never reaches the UI.
 */
internal object SignatureGuardFingerprint : Fingerprint(
    definingClass = "Lcom/ather/common/utils/coreUtils/SignatureGuard;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    // The callback type is obfuscated and renamed between releases (`navigation.c` in
    // 13.5.1, `ui.main.x` in 13.6.0), so only the single-parameter shape is pinned.
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

/**
 * Matches `AndroidUtilsLight.getPackageCertificateHashBytes`.
 *
 * ```
 * public static byte[] getPackageCertificateHashBytes(Context context, String packageName)
 * ```
 *
 * Firebase Installations, Firebase Auth and Remote Config all funnel their
 * `X-Android-Cert` header through this helper, and Ather's Google API key is
 * restricted to Ather's own signing certificate. Both the class and the method name
 * are obfuscated in 13.5.0, so the fingerprint pins the defining class and the exact
 * signature rather than readable names.
 */
internal object PackageCertificateHashFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/util/c;",
    name = "e",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "[B",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
)

/**
 * Matches the same helper in Ather 13.6.0, where Play services moved it to
 * `com.google.android.gms.common.util.a` and left `c` as an interface.
 *
 * ```
 * public static byte[] a(Context context, String packageName)
 * ```
 */
internal object PackageCertificateHash1360Fingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/util/a;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "[B",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
)

/**
 * Matches PairIP's `Application.attachBaseContext`.
 *
 * ```
 * protected void attachBaseContext(Context context)
 * ```
 *
 * PairIP injects this class as the app's real `Application`, and its
 * `attachBaseContext` is the single place where the Play licence check starts. The
 * class name survives obfuscation because PairIP must reference it from the manifest.
 *
 * The 13.5.1 build no longer bundles PairIP, so this fingerprint matches nothing
 * there and the patch that uses it leaves the app untouched.
 */
internal object PairIpAttachBaseContextFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/application/Application;",
    name = "attachBaseContext",
    accessFlags = listOf(AccessFlags.PROTECTED),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)
