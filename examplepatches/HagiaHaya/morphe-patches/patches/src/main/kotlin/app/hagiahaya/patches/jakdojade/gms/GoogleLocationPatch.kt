package app.hagiahaya.patches.jakdojade.gms

import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_JAKDOJADE
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Extension class of the patch. The GmsCore support patch does not rename its strings, which name
 * Google Play services itself.
 */
internal const val GOOGLE_LOCATION_EXTENSION_CLASS = "Lapp/hagiahaya/extension/jakdojade/GoogleLocationPatch;"

@Suppress("unused")
val googleLocationPatch = patch(
    name = "Location from Google Play services",
    description = "Gets the location from Google Play services, when it is installed and turned on, instead " +
        "of from MicroG-RE. Google Play services also finds the location from Wi-Fi networks and cell " +
        "towers, so it finds it where GPS does not, such as indoors. Signing in with Google and " +
        "notifications still use MicroG-RE.",
    default = true
) {
    compatibleWith(COMPATIBILITY_JAKDOJADE)

    dependsOn(gmsCoreSupportPatch)

    execute {
        requireExtensionMethods(GOOGLE_LOCATION_EXTENSION_CLASS, "getLocationServiceIntent", "isPatchIncluded")

        // The startup check of GmsCore then does not ask to let GmsCore access the location.
        GoogleLocationPatchIncludedFingerprint.method.returnEarly(true)

        // Bind the location service of Google Play services instead of the one of GmsCore, which the
        // GmsCore support patch made the action and the package name. The extension returns null for
        // other services, and when Google Play services is missing or turned off.
        ServiceBindIntentFingerprint.let {
            val action = it.instructionMatches[1]
            val actionRegister = action.getInstruction<OneRegisterInstruction>().registerA
            val index = action.index + 1
            val intentRegister = it.method.findFreeRegister(index, actionRegister, it.method.p0Register)

            it.method.addInstructionsWithLabels(
                index,
                """
                    invoke-static { p0, v$actionRegister }, $GOOGLE_LOCATION_EXTENSION_CLASS->getLocationServiceIntent(Landroid/content/Context;Ljava/lang/String;)Landroid/content/Intent;
                    move-result-object v$intentRegister
                    if-eqz v$intentRegister, :gms_core
                    return-object v$intentRegister
                    :gms_core
                    nop
                """
            )
        }
    }
}
