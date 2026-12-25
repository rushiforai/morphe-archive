package app.morphe.patches.torque.logging

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.torque.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.torque.misc.extension.torqueExtensionPatch
import app.morphe.patches.torque.shared.Constants.COMPATIBILITY_TORQUE_PRO
import app.morphe.util.setExtensionIsPatchIncluded

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/UploadSettingsPatch;"

@Suppress("unused")
val disableUnsupportedFeaturesPatch = bytecodePatch(
    name = "Disable unsupported features",
    description = "Greys out Twitter and Facebook logging in Data Logging & Upload, which no longer work, " +
            "and only turns on web upload once you enter a webserver URL.",
) {
    compatibleWith(COMPATIBILITY_TORQUE_PRO)

    dependsOn(torqueExtensionPatch)

    execute {
        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
