package app.jofslash.patches.googledrive.permissions

import app.jofslash.patches.googledrive.shared.Constants.COMPATIBILITY_GOOGLE_DRIVE
import app.jofslash.patches.googledrive.shared.elements
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch

private val UNNEEDED = setOf(
    // Suggests the phone's contacts when sharing.
    "android.permission.READ_CONTACTS",
    // Reads Gmail's labels and unread counts.
    "com.google.android.gm.permission.READ_GMAIL",
    // Not used by Android any more.
    "android.permission.SUBSCRIBED_FEEDS_READ",
    "android.permission.SUBSCRIBED_FEEDS_WRITE",
)

@Suppress("unused")
val removePermissionsPatch = resourcePatch(
    name = "Remove unneeded permissions",
    description = "Removes access to the phone's contacts and to Gmail's data. Sharing doesn't suggest people from " +
            "the phone's contacts any more.",
    default = false
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_GOOGLE_DRIVE)

    execute {
        document("AndroidManifest.xml").use { document ->
            val found = document.elements().filter {
                it.tagName.startsWith("uses-permission") && it.getAttribute("android:name") in UNNEEDED
            }
            if (found.isEmpty()) throw PatchException("None of the permissions are in the manifest")
            found.forEach { it.parentNode.removeChild(it) }
        }
    }
}
