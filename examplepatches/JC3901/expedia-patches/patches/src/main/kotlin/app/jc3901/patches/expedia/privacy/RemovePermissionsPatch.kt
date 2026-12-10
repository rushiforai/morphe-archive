// Adapted from JoFSlash/morphe-patches (GPLv3), patches/booking/permissions/RemovePermissionsPatch.kt.

package app.jc3901.patches.expedia.privacy

import app.jc3901.patches.expedia.gms.gmsCoreSupportPatch
import app.jc3901.patches.expedia.shared.Constants.COMPATIBILITY_EXPEDIA
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/**
 * Takes [permissions] out of the manifest. Each of them is one Android asks you about while the
 * app runs, and the app copes with a no, so without them it acts as if you had said no.
 */
private fun ResourcePatchContext.removePermissions(permissions: Set<String>) {
    document("AndroidManifest.xml").use { document ->
        val found = mutableSetOf<String>()
        val elements = document.getElementsByTagName("uses-permission")
        for (i in elements.length - 1 downTo 0) {
            val element = elements.item(i) as Element
            val name = element.getAttribute("android:name")
            if (name in permissions) {
                element.parentNode.removeChild(element)
                found += name
            }
        }
        if (found.isEmpty()) throw PatchException("Couldn't find any of $permissions in the manifest")
    }
}

@Suppress("unused")
val removeUnneededPermissionsPatch = resourcePatch(
    name = "Remove unneeded permissions",
    description = "Removes phone state access, which only device fingerprinting code reads (your network type, " +
            "phone details). Nothing you use needs it.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_EXPEDIA)
    // MicroG-RE support is part of every patch, so it can't be left out.
    dependsOn(gmsCoreSupportPatch)

    execute {
        removePermissions(
            setOf(
                // Read only by the risk "trust widget" collectors and bundled SDKs, after checking
                // that the permission was granted; the app never asks you for it.
                "android.permission.READ_PHONE_STATE",
                // A system-only permission that a store app can never be granted.
                "android.permission.READ_PRIVILEGED_PHONE_STATE",
            )
        )
    }
}

@Suppress("unused")
val removeMicrophoneAccessPatch = resourcePatch(
    name = "Remove microphone access",
    description = "Removes the microphone permission. Voice features, such as the audio guide's voice mode, " +
            "stop working.",
    default = false
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_EXPEDIA)
    // MicroG-RE support is part of every patch, so it can't be left out.
    dependsOn(gmsCoreSupportPatch)

    execute {
        removePermissions(setOf("android.permission.RECORD_AUDIO"))
    }
}

@Suppress("unused")
val removeCalendarAccessPatch = resourcePatch(
    name = "Remove calendar access",
    description = "Removes calendar access. \"Add to calendar\" for a trip stops working.",
    default = false
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_EXPEDIA)
    // MicroG-RE support is part of every patch, so it can't be left out.
    dependsOn(gmsCoreSupportPatch)

    execute {
        removePermissions(setOf("android.permission.READ_CALENDAR", "android.permission.WRITE_CALENDAR"))
    }
}
