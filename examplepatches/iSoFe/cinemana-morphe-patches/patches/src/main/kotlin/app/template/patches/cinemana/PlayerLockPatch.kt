package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA

private const val EXTENSION_CLASS = "Lapp/template/extension/PlayerLock;"

private const val CONTROLS_LAYOUT = "res/layout/cinemana_playback_control_view.xml"

private object PlayerOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/cinemana/player/VideoPlayerActivity;",
    name = "onResume",
)

/**
 * Reorganizes the bottom of the player controls into two rows:
 * the progress row (current time, full width seek bar, total time) and below it a row of buttons.
 * Left group: subtitles, speed, lock. Right group: settings, orientation, quality.
 */
private val playerLockResourcePatch = patch {
    execute {
        resourceXml(CONTROLS_LAYOUT).use { layout ->
            fun find(name: String) = layout.elements().firstOrNull {
                it.attribute("android:id")?.endsWith("/$name") == true
            } ?: throw PatchException("Could not find $name in the player controls layout")

            fun guideline(id: String, orientation: String, anchor: String, offset: String) {
                layout.root.appendChild("androidx.constraintlayout.widget.Guideline") {
                    setAttribute("android:id", "@+id/$id")
                    setAttribute("android:layout_width", "wrap_content")
                    setAttribute("android:layout_height", "wrap_content")
                    setAttribute("android:orientation", orientation)
                    setAttribute("app:layout_constraintGuide_$anchor", offset)
                }
            }

            val seekRowGuideline = find("guideline4")
            val timeCurrent = find("time_current")
            val time = find("time")
            val toggleOrientation = find("toggle_orientation")
            val settings = find("settings")
            val episodes = find("player_episodes")

            // The progress row moves up to make room for the buttons row below it.
            seekRowGuideline.setAttribute("app:layout_constraintGuide_end", "58dp")

            // Time labels: wrap their content on one line, so long times never move to a second line.
            timeCurrent.setAttribute("android:layout_width", "wrap_content")
            timeCurrent.setAttribute("android:minWidth", "46dp")
            timeCurrent.setAttribute("android:maxLines", "1")
            timeCurrent.setAttribute("android:layout_marginStart", "16dp")
            timeCurrent.setAttribute("android:gravity", "start")

            time.setAttribute("android:layout_width", "wrap_content")
            time.setAttribute("android:minWidth", "46dp")
            time.setAttribute("android:maxLines", "1")
            time.setAttribute("android:gravity", "end")
            time.setAttribute("app:layout_constraintEnd_toStartOf", "@id/player_seek_end_guideline")

            // Guidelines: buttons row center, seek bar end, and the slots of the right group.
            guideline("player_buttons_guideline", "horizontal", "end", "28dp")
            guideline("player_seek_end_guideline", "vertical", "end", "16dp")
            guideline("player_orientation_end_guideline", "vertical", "end", "50dp")
            guideline("player_settings_end_guideline", "vertical", "end", "92dp")
            guideline("player_settings_top_guideline", "horizontal", "end", "46dp")
            guideline("player_episodes_bottom_guideline", "horizontal", "begin", "56dp")
            guideline("player_episodes_end_guideline", "vertical", "end", "4dp")

            // Orientation button: second slot of the right group (quality is the last one).
            toggleOrientation.setAttribute("app:layout_constraintTop_toTopOf", "@id/player_buttons_guideline")
            toggleOrientation.setAttribute("app:layout_constraintBottom_toTopOf", "@id/player_buttons_guideline")
            toggleOrientation.setAttribute("app:layout_constraintEnd_toEndOf", "@id/player_orientation_end_guideline")
            toggleOrientation.setAttribute("android:layout_marginEnd", "0dp")

            // Settings button moves from the top to the buttons row, first slot of the right group.
            settings.setAttribute("app:layout_constraintTop_toBottomOf", "@id/player_settings_top_guideline")
            settings.setAttribute("app:layout_constraintEnd_toEndOf", "@id/player_settings_end_guideline")
            settings.setAttribute("android:layout_marginTop", "0dp")
            settings.setAttribute("android:layout_marginEnd", "0dp")

            // The episodes button used to follow the settings button, so it is pinned to the top right now.
            episodes.setAttribute("app:layout_constraintTop_toTopOf", "@id/guideline")
            episodes.setAttribute("android:layout_marginTop", "4dp")
            episodes.setAttribute("app:layout_constraintBottom_toBottomOf", "@id/player_episodes_bottom_guideline")
            episodes.setAttribute("app:layout_constraintEnd_toStartOf", "@id/player_episodes_end_guideline")

            // Lock button: third slot of the left group (after subtitles and speed).
            layout.root.appendChild("ImageView") {
                setAttribute("android:id", "@+id/player_lock")
                setAttribute("android:layout_width", "38dp")
                setAttribute("android:layout_height", "38dp")
                setAttribute("android:layout_marginStart", "4dp")
                setAttribute("android:padding", "8dp")
                setAttribute("android:background", "@drawable/ripple")
                setAttribute("android:scaleType", "fitCenter")
                setAttribute("android:contentDescription", "Lock")
                setAttribute("app:layout_constraintStart_toEndOf", "@id/player_speed")
                setAttribute("app:layout_constraintTop_toTopOf", "@id/player_buttons_guideline")
                setAttribute("app:layout_constraintBottom_toTopOf", "@id/player_buttons_guideline")
            }
        }
    }
}

@Suppress("unused")
val playerLockPatch = patch(
    name = "Player lock button",
    description = "Adds a lock button to the player that blocks touches until unlocked, " +
        "and moves the bottom buttons below a full width seek bar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)

    dependsOn(playerLockResourcePatch)

    extendWith("extensions/extension.mpe")

    execute {
        PlayerOnResumeFingerprint.method.addInstruction(
            0,
            "invoke-static {p0}, $EXTENSION_CLASS->attach(Landroid/app/Activity;)V"
        )
    }
}
