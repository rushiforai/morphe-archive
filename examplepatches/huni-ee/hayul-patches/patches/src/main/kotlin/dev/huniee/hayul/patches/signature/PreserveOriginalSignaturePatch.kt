package dev.huniee.hayul.patches.signature

import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import dev.huniee.hayul.patches.shared.Constants.COMPATIBILITY_KAKAOTALK
import dev.huniee.hayul.patches.shared.Constants.COMPATIBILITY_TERMUX
import dev.huniee.hayul.patches.shared.Constants.FACTORY_NAME
import dev.huniee.hayul.patches.shared.Constants.FACTORY_TYPE
import dev.huniee.hayul.patches.shared.Constants.SHARED_USER_ID
import dev.huniee.hayul.patches.shared.requireSupportedPackage

val preserveOriginalSignaturePatch = patch(
    name = "Provide Original app certificate",
    description = "Automatically saves the app's original signing certificate in the patched APK for Hayul to use.",
    default = true
) {
    compatibleWith(COMPATIBILITY_KAKAOTALK, COMPATIBILITY_TERMUX)
    availability { _, _ -> PatchAvailability.REQUIRED }

    execute {
        requireSupportedPackage(packageMetadata.packageName)
        if (classDefByOrNull(FACTORY_TYPE) != null && MARKER_PATH !in listApkEntries()) {
            throw PatchException("This APK already contains the Hayul runtime. Select the original APK.")
        }
        val signature = originalSignature()
        resourceFile(SIGNATURE_PATH, copy = false).writeText(signature)
        resourceFile(MARKER_PATH, copy = false).apply {
            parentFile.mkdirs()
            writeText(MARKER_CONTENT)
        }
    }

    finalize { requireCompleteHayulPatch() }
}

private fun requireCompleteHayulPatch() {
    val (uidApplied, factoryApplied) = resourceXml("AndroidManifest.xml").use { xml ->
        (xml.root.attribute("android:sharedUserId") == SHARED_USER_ID) to
            (xml.root.children("application").singleOrNull()?.attribute("android:appComponentFactory") == FACTORY_NAME)
    }
    val missing = buildList {
        if (!factoryApplied || classDefByOrNull(FACTORY_TYPE) == null) add("Spoof app signature")
        if (!uidApplied) add("Add shared user ID")
    }
    if (missing.isNotEmpty()) {
        throw PatchException(
            "Hayul could not finish patching.\n" +
                "Missing required patches: ${missing.joinToString(", ")}\n" +
                "Using multiple patch sources can make required patches optional.\n" +
                "Select all three Hayul patches and try again.",
        )
    }
}
