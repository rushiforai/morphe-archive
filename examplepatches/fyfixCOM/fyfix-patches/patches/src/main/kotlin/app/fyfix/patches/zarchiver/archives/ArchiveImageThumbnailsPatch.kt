/*
 * Ported from hxreborn/morphe-patches (GPL-3.0-only).
 *
 * Only the resource-side patch is ported here; the upstream "Edit files in archives" and
 * "Saved passwords" patches need the morphe runtime extension, and "Unlock themes" needs the
 * shared smali assembler — neither is available in this bundle yet.
 */
package app.fyfix.patches.zarchiver.archives

import app.fyfix.internal.util.findElementByAttributeValueOrThrow
import app.fyfix.patches.zarchiver.shared.Constants.COMPATIBILITY_ZARCHIVER
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch

private const val ARCHIVE_THUMBNAILS_KEY = "iFMShowArchiveThumb"

@Suppress("unused")
val archiveImageThumbnailsPatch = patch(
    name = "Archive image thumbnails",
    description = "Enables the option to show image thumbnails inside archives.",
) {
    compatibleWith(COMPATIBILITY_ZARCHIVER)

    execute {
        for ((directory, preferenceTag) in listOf("xml" to "CheckBoxPreference", "xml-v21" to "SwitchPreference")) {
            document("res/$directory/pref_fm.xml").use { document ->
                val preference = document.getElementsByTagName(preferenceTag)
                    .findElementByAttributeValueOrThrow("android:key", ARCHIVE_THUMBNAILS_KEY)
                preference.removeAttribute("android:enabled")
                preference.setAttribute("android:summary", "@string/OPT_ARCHIVE_IMG_THUMB_SETUP")
            }
        }
    }
}
