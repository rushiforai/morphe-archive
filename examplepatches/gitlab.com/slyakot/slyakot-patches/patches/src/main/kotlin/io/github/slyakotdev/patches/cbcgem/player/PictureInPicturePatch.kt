package io.github.slyakotdev.patches.cbcgem.player

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM
import io.github.slyakotdev.patches.cbcgem.shared.EXTENSION
import io.github.slyakotdev.patches.cbcgem.shared.RETURN_TRUE
import io.github.slyakotdev.patches.cbcgem.shared.calls
import io.github.slyakotdev.patches.cbcgem.shared.fillStub
import io.github.slyakotdev.patches.cbcgem.shared.indexOfCall
import io.github.slyakotdev.patches.cbcgem.shared.insertBefore
import io.github.slyakotdev.patches.cbcgem.shared.methodFrom
import io.github.slyakotdev.patches.cbcgem.shared.methodOf
import io.github.slyakotdev.patches.cbcgem.shared.args
import io.github.slyakotdev.patches.cbcgem.shared.prepend
import io.github.slyakotdev.patches.cbcgem.shared.superCall

private const val PIP = "${EXTENSION}PictureInPicture;"

@Suppress("unused")
val pictureInPicturePatch = patch(
    name = "Picture-in-picture",
    description = "Keeps a playing CBC Gem video in a small floating window, with a play/pause button, " +
        "when you leave the app. Close the window to stop the video. Needs Android 8 or newer.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CBCGEM)
    dependsOn(playerHooksPatch)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("activity")
                .single { it.attribute("android:name") == "tv.tou.android.video.VideoFullscreenActivity" }
                .apply {
                    setAttribute("android:supportsPictureInPicture", "true")
                    setAttribute("android:resizeableActivity", "true")
                }
        }

        fillStub("PlayerHooks", "pipEnabled", RETURN_TRUE)

        // The app pauses the video here. Skip that while it plays; the extension pauses it if the
        // screen is stopped without a floating window. The matching onResume work is skipped too.
        methodOf(VIDEO_ACTIVITY, "the player screen's onPause") { name == "onPause" }.apply {
            insertBefore(
                0,
                """
                    invoke-static {p0}, $PIP->onPause(Landroid/app/Activity;)Z
                    move-result v0
                    if-eqz v0, :app
                    invoke-super {p0}, ${superCall()}
                    return-void
                """,
            )
        }

        methodOf(VIDEO_ACTIVITY, "the player screen's onResume") { name == "onResume" }.apply {
            insertBefore(
                indexOfCall("super.onResume()") { name == "onResume" } + 1,
                """
                    invoke-static {p0}, $PIP->onResume(Landroid/app/Activity;)Z
                    move-result v0
                    if-eqz v0, :app
                    return-void
                """,
            )
        }

        // The player is shared by all player screens. When a new video replaces the floating one,
        // the old screen must go away without resetting it.
        methodOf(VIDEO_ACTIVITY, "the player screen's onDestroy") { name == "onDestroy" }.apply {
            insertBefore(
                0,
                """
                    invoke-static {p0}, $PIP->isReplaced(Landroid/app/Activity;)Z
                    move-result v0
                    if-eqz v0, :app
                    invoke-super {p0}, ${superCall()}
                    return-void
                """,
            )
        }

        // Starting that new video cancels the floating one's pending request, which the player would
        // report to the new screen as "Error 5107". A cancelled request is not a failure.
        methodFrom(PLAYER_CONTROLLER, "the player's error report") {
            returnType == "V" && args == listOf("Ljava/lang/Throwable;") &&
                calls.any { it.definingClass == "Landroid/os/Handler;" }
        }.insertBefore(
            0,
            """
                instance-of v0, p1, Ljava/util/concurrent/CancellationException;
                if-eqz v0, :app
                return-void
            """,
        )

        // androidx ComponentActivity, because the player screen does not override these.
        methodFrom("ComponentActivity.kt", "onUserLeaveHint") { name == "onUserLeaveHint" }
            .prepend("invoke-static {p0}, $PIP->onUserLeaveHint(Landroid/app/Activity;)V")
        methodFrom("ComponentActivity.kt", "onPictureInPictureModeChanged") {
            name == "onPictureInPictureModeChanged" && args.size == 2
        }.prepend("invoke-static {p0, p1}, $PIP->onModeChanged(Landroid/app/Activity;Z)V")
    }
}
