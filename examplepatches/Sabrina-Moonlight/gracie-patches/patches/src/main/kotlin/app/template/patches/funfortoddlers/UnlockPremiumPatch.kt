package app.template.patches.funfortoddlers

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import app.template.patches.shared.cert.extractApkCertificatePatch
import app.template.patches.shared.firebase.spoofFirebaseCertHashPatch
import app.template.patches.shared.installer.spoofInstallSourcePatch
import app.template.patches.shared.signature.spoofSignatureVerificationPatch

/**
 * Fun For Toddlers 1.15 (vc 15) — com.tappyhappy.funfortoddlers
 *
 * Gate: SharedPreferences key "purchase" read by
 * Lcom/tappyhappy/funfortoddlers/i0;->k(Landroid/content/Context;)Z
 *
 * When true:
 *  - i0.b() returns ALL Lcom/tappyhappy/funfortoddlers/u0; enum values
 * Free tier only includes entries with field c == true.
 *
 * Forcing k() to true unlocks every level/pack without IAP.
 * Same pattern as Puzzle For Children (tappyhappy k.l / "purchase").
 */
private val FUN_FOR_TODDLERS = Compatibility(
    name = "Fun For Toddlers",
    packageName = "com.tappyhappy.funfortoddlers",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF5722,
    targets = listOf(
        AppTarget(version = "1.15", versionCode = 15),
        AppTarget(version = null),
    ),
)

/**
 * Prefs helper: returns SharedPreferences boolean "purchase".
 * Static method, single Context arg, returns Z, string "purchase".
 */
private object PurchaseFlagFingerprint : Fingerprint(
    definingClass = "Lcom/tappyhappy/funfortoddlers/i0;",
    name = "k",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("purchase"),
)

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock all levels",
    description = "Forces purchase flag true so every content pack is available.",
    default = true,
) {
    compatibleWith(FUN_FOR_TODDLERS)

    dependsOn(
        extractApkCertificatePatch,
        spoofFirebaseCertHashPatch,
        spoofInstallSourcePatch,
        spoofSignatureVerificationPatch,
    )

    execute {
        PurchaseFlagFingerprint.method.returnEarly(true)
    }
}
