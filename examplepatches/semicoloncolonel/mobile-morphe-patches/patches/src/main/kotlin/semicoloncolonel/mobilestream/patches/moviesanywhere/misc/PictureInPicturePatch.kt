package semicoloncolonel.mobilestream.patches.moviesanywhere.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.w3c.dom.Element
import semicoloncolonel.mobilestream.patches.moviesanywhere.shared.Constants

// Movies Anywhere 1.54.0 plays every title in MobilePlayerActivity, which
// does not declare picture-in-picture support. On Android 7 and later the
// activity keeps the player running through onPause and stops it in onStop,
// so a picture-in-picture window, which is paused but not stopped, keeps
// playing.
//
// The manifest entry gains supportsPictureInPicture and the size
// configChanges, so the activity is resized rather than recreated when it
// enters the window. The activity gains an onUserLeaveHint override, which
// calls the superclass and then PictureInPicture.enter, so pressing Home or
// switching apps during playback opens the window. MobilePlayerActivity keeps
// its name.

private const val PLAYER_ACTIVITY = "com.disney.brooklyn.mobile.ui.playerv2.MobilePlayerActivity"
private const val PLAYER_ACTIVITY_TYPE = "Lcom/disney/brooklyn/mobile/ui/playerv2/MobilePlayerActivity;"
private const val PICTURE_IN_PICTURE =
    "Lsemicoloncolonel/mobilestream/extension/moviesanywhere/misc/PictureInPicture;"
private val SIZE_CHANGES = listOf("screenSize", "smallestScreenSize", "screenLayout", "orientation")

private val declarePictureInPicturePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val activities = document.getElementsByTagName("activity")
            val player = (0 until activities.length)
                .map { activities.item(it) as Element }
                .singleOrNull { it.getAttribute("android:name") == PLAYER_ACTIVITY }
                ?: throw PatchException("MobilePlayerActivity not found in the manifest")

            player.setAttribute("android:supportsPictureInPicture", "true")
            player.setAttribute("android:resizeableActivity", "true")
            val changes = player.getAttribute("android:configChanges")
                .split('|').filter { it.isNotBlank() }.toMutableList()
            SIZE_CHANGES.forEach { if (it !in changes) changes += it }
            player.setAttribute("android:configChanges", changes.joinToString("|"))
        }
    }
}

@Suppress("unused")
val pictureInPicturePatch = bytecodePatch(
    name = "Picture-in-picture (experimental)",
    description = "Keeps the video playing in a floating window when you leave the player. " +
        "Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(Constants.REQUIRE_NATIVE_LIBS, declarePictureInPicturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        val original = classDefByOrNull(PLAYER_ACTIVITY_TYPE)
            ?: throw PatchException("MobilePlayerActivity not found")
        if (original.methods.any { it.name == "onUserLeaveHint" && it.parameterTypes.isEmpty() }) {
            throw PatchException("MobilePlayerActivity already overrides onUserLeaveHint")
        }
        val superType = original.superclass ?: throw PatchException("MobilePlayerActivity has no superclass")

        val method = ImmutableMethod(
            PLAYER_ACTIVITY_TYPE,
            "onUserLeaveHint",
            listOf(),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(1),
        ).toMutable()
        method.addInstructions(
            0,
            """
                invoke-super { p0 }, $superType->onUserLeaveHint()V
                invoke-static { p0 }, $PICTURE_IN_PICTURE->enter(Landroid/app/Activity;)V
                return-void
            """,
        )
        mutableClassDefBy(PLAYER_ACTIVITY_TYPE).methods.add(method)
    }
}
