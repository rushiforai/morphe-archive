package app.fblite.patches.video

import app.fblite.patches.font.AttachBaseContextFingerprint
import app.fblite.patches.shared.Constants.COMPATIBILITY_FACEBOOK_LITE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val MAIN_ACTIVITY_NAME = "com.facebook.lite.MainActivity"

/** Lets MainActivity go into picture in picture without being recreated when its window changes size. */
private val pictureInPictureManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val activities = document.getElementsByTagName("activity")
            val activity = (0 until activities.length)
                .map { activities.item(it) as Element }
                .firstOrNull { it.getAttribute("android:name") == MAIN_ACTIVITY_NAME }
                ?: throw PatchException("$MAIN_ACTIVITY_NAME is not in the manifest")

            activity.setAttribute("android:supportsPictureInPicture", "true")

            val changes = activity.getAttribute("android:configChanges")
                .split('|')
                .filter { it.isNotEmpty() }
                .toMutableSet()
            changes += listOf("orientation", "screenSize", "smallestScreenSize", "screenLayout")
            activity.setAttribute("android:configChanges", changes.joinToString("|"))
        }
    }
}

/**
 * The extension does the work at run time: MainActivity and the video views are in the compressed secondary dex, which
 * the patcher cannot reach.
 */
@Suppress("unused")
val pictureInPicturePatch = bytecodePatch(
    name = "Picture in picture",
    description = "Keeps a playing video in a small floating window when you leave the app (Android 12 and newer). " +
        "Switched in the Morphe settings screen.",
    default = true
) {
    compatibleWith(COMPATIBILITY_FACEBOOK_LITE)

    dependsOn(videoFeaturesBasePatch, pictureInPictureManifestPatch)

    extendWith("extensions/extension.mpe")

    execute {
        AttachBaseContextFingerprint.method.addInstructions(0, featureMarks("picture_in_picture"))
    }
}
