package io.github.mohamedbm.googlephone

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/**
 * E. Optional removal of the legacy dialer support library declaration.
 *
 * Manifest-only and deliberately idempotent: builds without the declaration are left unchanged.
 */
@Suppress("unused")
val removeDialerSupportLibraryPatch = patch(
    name = "Remove dialer support library declaration (optional)",
    description = "Removes <uses-library android:name=\"com.google.android.dialer.support\" /> from the manifest when it is present.",
    default = false,
) {
    compatibleWith(GOOGLE_PHONE_COMPATIBILITY)

    execute {
        requireGooglePhone("RemoveDialerSupportLibraryPatch")

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("uses-library")
                .toList()
                .firstOrNull { it.attribute("android:name") == "com.google.android.dialer.support" }
                ?.remove()
        }
    }
}
