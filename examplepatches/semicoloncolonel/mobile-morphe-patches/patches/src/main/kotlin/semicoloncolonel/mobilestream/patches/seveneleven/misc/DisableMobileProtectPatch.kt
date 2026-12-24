package semicoloncolonel.mobilestream.patches.seveneleven.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import semicoloncolonel.mobilestream.patches.seveneleven.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// ─────────────────────────────────────────────────────────────────────────────
// Disable Data Theorem Mobile Protect (RASP).
//
// 7-Eleven bundles Data Theorem Mobile Protect (libMobileProtect.so and
// com.datatheorem.mobileprotect.*). Its res/xml/mobileprotect.xml turns on
// TamperDetection, RootDetection, and VerifyApps, and TamperProtection reports
// a failure through CrashHelper, which schedules a background crash. A
// re-signed install changes the signing certificate, so TamperDetection fires
// and the app crash-loops shortly after launch. This neutralizes the SDK so a
// re-signed copy can run.
//
// Two independent hooks, both on the SDK's own kept classes (the app does not
// obfuscate the library's public shape):
//
//   - MobileProtect.a(Application, InitConfig): the SDK's single init entry,
//     called once from MainApplication. It is made a no-op, so no protection
//     runs, the native library is never loaded, and no telemetry is sent. This
//     is the app's only reference to the MobileProtect class, so nothing else
//     changes.
//   - CrashHelper.a(String, boolean): the tamper/root remediation that
//     schedules the crash. Also made a no-op, as defense in depth in case a
//     future build reaches it by another path.
//
// This is the on-device RASP only. It does not change Google Play Integrity,
// which 7-Eleven verifies server-side; a re-signed install still reports a
// degraded integrity verdict, and the backend may flag or limit the account.
// ─────────────────────────────────────────────────────────────────────────────

private const val MOBILE_PROTECT = "Lcom/datatheorem/mobileprotect/MobileProtect;"
private const val CRASH_HELPER = "Lcom/datatheorem/mobileprotect/protection/CrashHelper;"
private const val INIT_CONFIG = "Lcom/datatheorem/mobileprotect/InitConfig;"

// MobileProtect.a(Application, InitConfig): the public static init entry.
// Matched by signature, not by the (obfuscated) name, which is stable across
// versions.
internal object MobileProtectInitFingerprint : Fingerprint(
    definingClass = MOBILE_PROTECT,
    returnType = "V",
    custom = { method, _ ->
        (method.accessFlags and AccessFlags.STATIC.value) != 0 &&
            method.parameterTypes.map { it.toString() } ==
            listOf("Landroid/app/Application;", INIT_CONFIG)
    },
)

// CrashHelper.a(String, boolean): the static crash remediation.
internal object CrashHelperFingerprint : Fingerprint(
    definingClass = CRASH_HELPER,
    returnType = "V",
    custom = { method, _ ->
        (method.accessFlags and AccessFlags.STATIC.value) != 0 &&
            method.parameterTypes.map { it.toString() } ==
            listOf("Ljava/lang/String;", "Z")
    },
)

@Suppress("unused")
val disableMobileProtectPatch = bytecodePatch(
    name = "Disable Mobile Protect (experimental)",
    description = "Experimental. Lets a re-signed 7-Eleven start by turning off Data Theorem Mobile Protect's " +
        "tamper, root, and app-verification checks. Does not affect Play Integrity.",
) {
    category("Setup")
    compatibleWith(Constants.COMPATIBILITY)

    // A root mount keeps the stock package name and Google's signature, so
    // Mobile Protect's tamper check passes and this is not needed. Every
    // re-signed install needs it to start.
    availability { installer, _ ->
        when (installer) {
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.REQUIRED
        }
    }

    execute {
        MobileProtectInitFingerprint.method.returnEarly("return-void")
        CrashHelperFingerprint.methodOrNull?.returnEarly("return-void")
    }
}
