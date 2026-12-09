package semicoloncolonel.mobilestream.patches.viki.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.w3c.dom.Element
import semicoloncolonel.mobilestream.patches.viki.shared.Constants

// Viki 26.24.0 plays video in com.viki.android.video.VideoActivity, which does
// not declare android:supportsPictureInPicture, so Android never offers
// picture-in-picture. The activity already handles size and orientation
// changes itself (configChanges), which picture-in-picture needs.
//
// The patch declares the attribute and adds onUserLeaveHint(), which Android
// calls when the user leaves with Home or a gesture. It calls the original
// and then VikiPictureInPicture, which enters picture-in-picture at 16:9.

private const val VIDEO_ACTIVITY = "com.viki.android.video.VideoActivity"
private const val VIDEO_ACTIVITY_TYPE = "Lcom/viki/android/video/VideoActivity;"
private const val EXTENSION =
    "Lsemicoloncolonel/mobilestream/extension/viki/misc/VikiPictureInPicture;"

private val supportsPictureInPicturePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val activities = document.getElementsByTagName("activity")
            val activity = (0 until activities.length)
                .map { activities.item(it) as Element }
                .singleOrNull { it.getAttribute("android:name") == VIDEO_ACTIVITY }
                ?: throw PatchException("$VIDEO_ACTIVITY is not in the manifest")
            activity.setAttribute("android:supportsPictureInPicture", "true")
        }
    }
}

@Suppress("unused")
val pictureInPicturePatch = bytecodePatch(
    name = "Picture-in-picture (experimental)",
    description = "Keeps the video playing in a small window when you leave the player. " +
        "Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.PLAYER_FEATURES_COMPATIBILITY)

    dependsOn(supportsPictureInPicturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        val activity = mutableClassDefBy(VIDEO_ACTIVITY_TYPE)
        val call = "invoke-static { p0 }, $EXTENSION->onUserLeaveHint(Landroid/app/Activity;)V"
        val existing = activity.methods.firstOrNull { it.name == "onUserLeaveHint" && it.parameterTypes.isEmpty() }
        if (existing != null) {
            existing.addInstruction(0, call)
            return@execute
        }

        val superclass = activity.superclass ?: throw PatchException("VideoActivity has no superclass")
        val method = ImmutableMethod(
            VIDEO_ACTIVITY_TYPE,
            "onUserLeaveHint",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(1),
        ).toMutable()
        method.addInstructions(
            0,
            """
                invoke-super { p0 }, $superclass->onUserLeaveHint()V
                $call
                return-void
            """,
        )
        activity.methods.add(method)
    }
}
