package semicoloncolonel.mobilestream.patches.betamaniac.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// Beta Maniac 0.17.0 (versionCode 161).
//
// Premium is a local SharedPreferences flag "key_pro_plan" (default false).
// The check lives in an R8-obfuscated class that reads the boolean and is
// called from onboarding, paywall, and ad-loading paths. Returning true makes
// every caller treat the user as premium, which skips ads and closes the
// paywall sheet.
//
// PairIP is still present. LicenseContentProvider.onCreate runs before any
// Activity and calls LicenseClient.checkLicense; on a re-signed APK it
// launches LicenseActivity and kills the process. LicenseResponseHelper
// validates the RSA signature. Both are neutralized.

private val COMPATIBILITY = Compatibility(
    name = "Beta Maniac",
    packageName = "it.mirko.beta",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0xFF5722,
    targets = listOf(AppTarget(version = "0.17.0", versionCode = 161))
)

internal object ProPlanFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = emptyList(),
    filters = listOf(
        string("key_pro_plan"),
        methodCall(
            definingClass = "Landroid/content/SharedPreferences;",
            name = "getBoolean",
        ),
    ),
)

internal object PairIpContentProviderFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseContentProvider;",
    name = "onCreate",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = emptyList(),
)

internal object PairIpValidateResponseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseResponseHelper;",
    name = "validateResponse",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/os/Bundle;", "Ljava/lang/String;"),
)

@Suppress("unused")
val mirkoUnlockPremiumPatch = bytecodePatch(
    default = false,
    name = "Unlock Premium",
    description = "Unlocks premium in Beta Maniac by forcing the pro-plan flag true and neutralizing PairIP license checks.",
) {
    category("Premium")
    compatibleWith(COMPATIBILITY)

    execute {
        // Force key_pro_plan reader to always return true.
        ProPlanFingerprint.method.returnEarly("const/4 v0, 0x1\nreturn v0")

        // Skip PairIP startup license check.
        PairIpContentProviderFingerprint.method.returnEarly("const/4 v0, 0x1\nreturn v0")

        // Skip PairIP RSA response validation.
        PairIpValidateResponseFingerprint.method.returnEarly("return-void")
    }
}
