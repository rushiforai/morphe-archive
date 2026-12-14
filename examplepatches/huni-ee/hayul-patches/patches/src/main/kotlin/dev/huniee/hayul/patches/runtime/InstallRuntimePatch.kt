package dev.huniee.hayul.patches.runtime

import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import dev.huniee.hayul.patches.shared.Constants.COMPATIBILITY_KAKAOTALK
import dev.huniee.hayul.patches.shared.Constants.COMPATIBILITY_TERMUX
import dev.huniee.hayul.patches.shared.Constants.FACTORY_NAME
import dev.huniee.hayul.patches.shared.requireSupportedPackage
import dev.huniee.hayul.patches.signature.preserveOriginalSignaturePatch

val installRuntimePatch = patch(
    name = "Spoof app signature",
    description = "Returns the original signing certificate when the app checks its own signature after Morphe re-signs the APK.",
    default = true
) {
    compatibleWith(COMPATIBILITY_KAKAOTALK, COMPATIBILITY_TERMUX)
    availability { _, _ -> PatchAvailability.REQUIRED }

    dependsOn(preserveOriginalSignaturePatch)

    extendWith {
        val packageName = packageMetadata.packageName
        requireSupportedPackage(packageName)
        HayulPayload.forPackage(packageName).inputStream()
    }

    execute {
        resourceXml("AndroidManifest.xml").use { xml ->
            val application = xml.root.children("application").singleOrNull()
                ?: throw PatchException("AndroidManifest.xml must contain exactly one <application> element.")
            application.setAttribute("android:appComponentFactory", FACTORY_NAME)
        }
    }
}
