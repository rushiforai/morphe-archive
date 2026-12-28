package app.template.patches.puzzleforchildren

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
 * Puzzle For Children (com.tappyhappy.puzzleforchildren).
 *
 * Gate: SharedPreferences key "purchase" read by
 * Lcom/tappyhappy/puzzleforchildren/k;->l(Landroid/content/Context;)Z
 *
 * When true:
 *  - k.b() returns ALL Ld0/i values (multi-piece puzzle packs)
 *  - k.c() returns ALL Ld0/x values (other content packs)
 * Free tier only includes enum entries with field c == true (first 4 puzzles).
 *
 * Forcing l() to true unlocks every level/pack without IAP.
 */
private val PUZZLE_FOR_CHILDREN = Compatibility(
    name = "Puzzle For Children",
    packageName = "com.tappyhappy.puzzleforchildren",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF9800,
    targets = listOf(AppTarget(version = null)),
)

/**
 * Prefs helper: returns SharedPreferences boolean "purchase".
 * Static method, single Context arg, returns Z, string "purchase".
 */
private object PurchaseFlagFingerprint : Fingerprint(
    definingClass = "Lcom/tappyhappy/puzzleforchildren/k;",
    name = "l",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("purchase"),
)

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock all levels",
    description = "Forces purchase flag true so every puzzle pack is available.",
    default = true,
) {
    compatibleWith(PUZZLE_FOR_CHILDREN)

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
