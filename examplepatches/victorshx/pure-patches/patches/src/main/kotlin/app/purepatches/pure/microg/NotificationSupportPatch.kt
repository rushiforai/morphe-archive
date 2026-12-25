package app.purepatches.pure.microg

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.purepatches.pure.settings.patchesSettingsPatch
import app.purepatches.pure.shared.Constants.COMPATIBILITY_PURE
import app.purepatches.pure.shared.PREFS_CLASS
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val ORIGINAL_SIGNATURE = "00891093725b43d0e45ee6b00a32a479d459e5ad"
private const val ORIGINAL_SIGNATURE_UPPER = "00891093725B43D0E45EE6B00A32A479D459E5AD"
private const val MICROG_PACKAGE = "app.revanced.android.gms"

internal object InstallationsCertHeaderFingerprint : Fingerprint(
    returnType = "Ljava/net/HttpURLConnection;",
    parameters = listOf("Ljava/net/URL;", "Ljava/lang/String;"),
    strings = listOf("X-Android-Package", "X-Android-Cert"),
    filters = listOf(
        string("X-Android-Cert"),
        methodCall(name = "addRequestProperty")
    )
)

@Suppress("unused")
val notificationSupportPatch = patch(
    name = "Notification support",
    description = "Restores push notifications on a patched copy when you run a microG setup " +
        "in place of Google Play services.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PURE)

    dependsOn(patchesSettingsPatch)

    execute {
        InstallationsCertHeaderFingerprint.let {
            val index = it.instructionMatches.last().index
            val valueRegister = it.method.getInstruction<FiveRegisterInstruction>(index).registerE
            it.method.addInstructions(
                index,
                """
                    invoke-static { }, $PREFS_CLASS->notifications()Z
                    move-result t0
                    if-eqz t0, :vs_skip
                    const-string v$valueRegister, "$ORIGINAL_SIGNATURE_UPPER"
                    :vs_skip
                """
            )
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()

            val metaData = mapOf(
                "app.revanced.android.gms.SPOOFED_PACKAGE_NAME" to "com.getpure.pure",
                "app.revanced.android.gms.SPOOFED_PACKAGE_SIGNATURE" to ORIGINAL_SIGNATURE,
                "app.revanced.MICROG_PACKAGE_NAME" to MICROG_PACKAGE
            )

            metaData.forEach { (name, value) ->
                application.appendChild("meta-data") {
                    setAttribute("android:name", name)
                    setAttribute("android:value", value)
                }
            }
        }
    }
}
