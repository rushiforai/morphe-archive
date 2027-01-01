package farm911tech.morphe.patches.com.mobilexsoft.ezanvakti

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

/**
 * Disable PairIP check (Java part) for Ezan Vakti
 * (com.mobilexsoft.ezanvakti 9.5.22-ps, versionCode 755).
 *
 * Ezan Vakti is protected with PairIP:
 *  - Manifest Application is com.pairip.application.Application; its
 *    attachBaseContext() calls SignatureCheck.verifyIntegrity(), which
 *    compares the APK signing certificate (SHA-256, Base64) against a
 *    hardcoded expected signature and throws SignatureTamperedException
 *    on mismatch.
 *  - androidx.core.app.CoreComponentFactory.<clinit>() (PairIP-injected)
 *    calls StartupLauncher.launch(), which runs a PairIP VM program in
 *    the native pairipcore library. That VM program decrypts the app's
 *    string constants into holder classes (e.g. in
 *    com.mobilexsoft.ezanvakti.util.geofence.Nygb) - skipping it leaves
 *    strings null and crashes the app (verified: Firebase Crashlytics
 *    FileStore NPE from a null decrypted string).
 *
 * This patch therefore only bypasses the Java SignatureCheck gates and
 * deliberately leaves the VM startup (and string decryption) alone.
 * Note: the native VM program performs its own signature/installer
 * check inside pairipcore and may still react to a re-signed APK
 * (e.g. open the Play Store); defeating that requires patching the
 * native library, which is out of scope for this bytecode patch.
 */
@Suppress("unused")
val disablePairIpPatch = bytecodePatch(
    name = "Disable PairIP check",
    description = "Bypasses Ezan Vakti's Java PairIP signature check " +
        "(SignatureCheck.verifyIntegrity/verifySignatureMatches). " +
        "The native PairIP VM check in pairipcore may still react to " +
        "re-signed builds. Tested on 9.5.22-ps (755).",
    default = true,
) {
    compatibleWith(EzanVaktiCompatibility.EZAN_VAKTI)

    execute {
        fun forceVoid(
            definingClass: String,
            name: String,
            parameters: List<String>,
        ): Boolean {
            return try {
                val fingerprint = Fingerprint(
                    definingClass = definingClass,
                    name = name,
                    returnType = "V",
                    parameters = parameters,
                )
                val method = fingerprint.method ?: return false
                method.addInstructions(0, "return-void")
                true
            } catch (_: Exception) {
                false
            }
        }

        fun forceTrue(
            definingClass: String,
            name: String,
            parameters: List<String>,
        ): Boolean {
            return try {
                val fingerprint = Fingerprint(
                    definingClass = definingClass,
                    name = name,
                    returnType = "Z",
                    parameters = parameters,
                )
                val method = fingerprint.method ?: return false
                method.addInstructions(
                    0,
                    """
                        const/4 v0, 0x1
                        return v0
                    """,
                )
                true
            } catch (_: Exception) {
                false
            }
        }

        var hits = 0

        if (
            forceVoid(
                "Lcom/pairip/SignatureCheck;",
                "verifyIntegrity",
                listOf("Landroid/content/Context;"),
            )
        ) hits++
        if (
            forceTrue(
                "Lcom/pairip/SignatureCheck;",
                "verifySignatureMatches",
                listOf("Ljava/lang/String;"),
            )
        ) hits++

        if (hits == 0) {
            throw PatchException(
                "Ezan Vakti: could not find PairIP SignatureCheck gates " +
                    "(verifyIntegrity/verifySignatureMatches)."
            )
        }
    }
}
