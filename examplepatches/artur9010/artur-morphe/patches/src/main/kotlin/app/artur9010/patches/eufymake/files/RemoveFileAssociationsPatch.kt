package app.artur9010.patches.eufymake.files

import app.artur9010.patches.shared.Constants.COMPATIBILITY_EUFYMAKE
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element
import org.w3c.dom.Node

/**
 * `ReceiveFileActivity` declares two `VIEW` intent filters for `file://` and `content://` URIs.
 * Each filter puts its wildcard MIME type in a separate `<data>` element:
 *
 * ```
 * <data android:scheme="file" />
 * <data android:mimeType="*&#47;*" />
 * <data android:pathPattern=".*\.gcode" />
 * ```
 *
 * `<data>` elements of one filter are ORed for matching, so the wildcard MIME entry alone makes
 * the app a candidate for every file the system can open, which is why it shows up in "Open with"
 * for practically any extension. The `pathPattern` and the `stl`/`obj` types were clearly meant to
 * be the real filter, but they do not restrict the wildcard.
 *
 * Removing the filters drops the app from "Open with" entirely. Sharing a design file into the app
 * still works, as that goes through `ACTION_SEND`/the share sheet, which is not registered here.
 */
private const val FILE_ACTIVITY = "com.oceanwing.FDMPrint.ReceiveFileActivity"

@Suppress("unused")
val removeFileAssociationsPatch = patch(
    name = "Remove file handler registration",
    description = "Removes the VIEW intent filters of ReceiveFileActivity, so Anker Make stops " +
        "offering itself in \"Open with\" for every file extension. Sharing files into the app " +
        "keeps working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_EUFYMAKE)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            val activities = manifest.getElementsByTagName("activity")
            val activity = (0 until activities.length)
                .map { activities.item(it) as Element }
                .firstOrNull { it.getAttribute("android:name") == FILE_ACTIVITY }
                ?: throw PatchException(
                    "AndroidManifest.xml has no $FILE_ACTIVITY. Anker Make 5.1.0_9454 is " +
                        "probably unsupported; re-resolve the activity and update the patch and " +
                        "Constants.kt together.",
                )

            val filters = activity.getElementsByTagName("intent-filter")
            val toRemove = (0 until filters.length)
                .map { filters.item(it) as Element }
                .filter { filter -> filter.hasViewAction() }

            if (toRemove.isEmpty()) {
                throw PatchException(
                    "$FILE_ACTIVITY declares no VIEW intent filter. Anker Make 5.1.0_9454 is " +
                        "probably unsupported; re-resolve the filters before applying the patch.",
                )
            }

            toRemove.forEach { filter ->
                (filter.parentNode as Node).removeChild(filter)
            }
        }
    }
}

private fun Element.hasViewAction(): Boolean {
    val actions = getElementsByTagName("action")
    return (0 until actions.length)
        .map { actions.item(it) as Element }
        .any { it.getAttribute("android:name") == "android.intent.action.VIEW" }
}
