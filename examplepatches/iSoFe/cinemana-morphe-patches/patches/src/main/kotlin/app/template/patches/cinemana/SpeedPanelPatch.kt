package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA

private const val EXTENSION_CLASS = "Lapp/template/extension/SpeedPanel;"

private const val CONTROLS_LAYOUT = "res/layout/cinemana_playback_control_view.xml"

private object SpeedPanelOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/cinemana/player/VideoPlayerActivity;",
    name = "onResume",
)

/** Adds the speed button to the bottom row, second slot of the left group (after subtitles). */
private val speedButtonResourcePatch = patch {
    dependsOn(playerLockPatch)

    execute {
        resourceXml(CONTROLS_LAYOUT).use { layout ->
            layout.root.appendChild("ImageView") {
                setAttribute("android:id", "@+id/player_speed")
                setAttribute("android:layout_width", "38dp")
                setAttribute("android:layout_height", "38dp")
                setAttribute("android:layout_marginStart", "4dp")
                setAttribute("android:padding", "8dp")
                setAttribute("android:background", "@drawable/ripple")
                setAttribute("android:scaleType", "fitCenter")
                setAttribute("android:contentDescription", "Speed")
                setAttribute("app:layout_constraintStart_toEndOf", "@id/player_subtitles")
                setAttribute("app:layout_constraintTop_toTopOf", "@id/player_buttons_guideline")
                setAttribute("app:layout_constraintBottom_toTopOf", "@id/player_buttons_guideline")
            }
        }
    }
}

@Suppress("unused")
val speedPanelPatch = patch(
    name = "Player speed panel",
    description = "Adds a speed button to the player that opens a ruler to slide the playback speed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)

    dependsOn(speedButtonResourcePatch)

    extendWith("extensions/extension.mpe")

    execute {
        SpeedPanelOnResumeFingerprint.method.addInstruction(
            0,
            "invoke-static {p0}, $EXTENSION_CLASS->attach(Landroid/app/Activity;)V"
        )
    }
}
