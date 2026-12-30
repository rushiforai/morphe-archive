package app.template.patches.peekabookids

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.cert.extractApkCertificatePatch
import app.template.patches.shared.firebase.spoofFirebaseCertHashPatch
import app.template.patches.shared.installer.spoofInstallSourcePatch
import app.template.patches.shared.signature.spoofSignatureVerificationPatch

/**
 * Peekaboo Kids 1.25 (vc 25) — com.tappyhappy.peekaboo
 *
 * Gate: SharedPreferences key "purchase" read by
 * Lcom/tappyhappy/peekaboo/n;->n(Landroid/content/Context;)Z
 *
 * When true:
 *  - n.b() / n.c() return ALL Lc0/e categories (farm, savannah, forest,
 *    garage, music_scene, quiz)
 * Free tier only includes enum entries with field d == true (FARM free).
 *
 * Forcing n() to true unlocks every category without IAP.
 * Same tappyhappy pattern as Fun For Toddlers / Puzzle For Children.
 *
 * Fingerprint: public static, Context → Z, string "purchase" in method body.
 * Uses isStatic (not accessFlags) per kit fingerprint rules.
 */
private val PEEKABOO_KIDS = Compatibility(
    name = "Peekaboo Kids",
    packageName = "com.tappyhappy.peekaboo",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x4CAF50,
    targets = listOf(
        AppTarget(version = "1.25", versionCode = 25),
        AppTarget(version = null),
    ),
)

/**
 * Prefs helper: returns SharedPreferences boolean "purchase".
 * Defining class + name + returnType + parameters + string keep the match unique.
 */
private object PeekabooPurchaseFlagFingerprint : Fingerprint(
    definingClass = "Lcom/tappyhappy/peekaboo/n;",
    name = "n",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    isStatic = true,
    strings = listOf("purchase"),
)

@Suppress("unused")
val unlockPurchasePatch = bytecodePatch(
    name = "Unlock all categories",
    description = "Unlocks every category so all content is available without purchase.",
    default = true,
) {
    compatibleWith(PEEKABOO_KIDS)

    dependsOn(
        extractApkCertificatePatch,
        spoofFirebaseCertHashPatch,
        spoofInstallSourcePatch,
        spoofSignatureVerificationPatch,
    )

    execute {
        PeekabooPurchaseFlagFingerprint.method.returnEarly(true)
    }
}
