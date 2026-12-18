package app.aawireless.patches

import app.aawireless.patches.shared.Constants.COMPATIBILITY_AAWIRELESS
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private const val MAX_VERSION_CODE = "2147483647"

@Suppress("unused")
val preventPlayStoreUpdatesPatch = patch(
    name = "Prevent Play Store updates",
    description = "Raises the manifest versionCode to 2147483647 so Google Play treats the installed version as up to date and does not automatically update it.",
    default = true
) {
    compatibleWith(COMPATIBILITY_AAWIRELESS)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.setAttribute("android:versionCode", MAX_VERSION_CODE)
        }
    }
}
