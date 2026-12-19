package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA

private const val EXTENSION_CLASS = "Lapp/template/extension/PlayerSheets;"

private const val CONTROLS_LAYOUT = "res/layout/cinemana_playback_control_view.xml"

private object PlayerSheetsOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/cinemana/player/VideoPlayerActivity;",
    name = "onResume",
)

/** Subtitles: first slot of the left group. Quality: last slot of the right group. */
private val sheetButtonsResourcePatch = patch {
    dependsOn(speedPanelPatch)

    execute {
        resourceXml(CONTROLS_LAYOUT).use { layout ->
            layout.root.appendChild("ImageView") {
                setAttribute("android:id", "@+id/player_quality")
                setAttribute("android:layout_width", "38dp")
                setAttribute("android:layout_height", "38dp")
                setAttribute("android:layout_marginEnd", "8dp")
                setAttribute("android:padding", "8dp")
                setAttribute("android:background", "@drawable/ripple")
                setAttribute("android:scaleType", "fitCenter")
                setAttribute("android:contentDescription", "Quality")
                setAttribute("app:layout_constraintEnd_toEndOf", "parent")
                setAttribute("app:layout_constraintTop_toTopOf", "@id/player_buttons_guideline")
                setAttribute("app:layout_constraintBottom_toTopOf", "@id/player_buttons_guideline")
            }

            layout.root.appendChild("ImageView") {
                setAttribute("android:id", "@+id/player_subtitles")
                setAttribute("android:layout_width", "38dp")
                setAttribute("android:layout_height", "38dp")
                setAttribute("android:layout_marginStart", "8dp")
                setAttribute("android:padding", "8dp")
                setAttribute("android:background", "@drawable/ripple")
                setAttribute("android:scaleType", "fitCenter")
                setAttribute("android:contentDescription", "Subtitles")
                setAttribute("app:layout_constraintStart_toStartOf", "parent")
                setAttribute("app:layout_constraintTop_toTopOf", "@id/player_buttons_guideline")
                setAttribute("app:layout_constraintBottom_toTopOf", "@id/player_buttons_guideline")
            }
        }
    }
}

@Suppress("unused")
val playerSheetsPatch = patch(
    name = "Player quality and subtitles buttons",
    description = "Adds quality and subtitles buttons to the bottom row of the player. " +
        "They open the same pages as the player settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)

    dependsOn(sheetButtonsResourcePatch)

    extendWith("extensions/extension.mpe")

    execute {
        PlayerSheetsOnResumeFingerprint.method.addInstruction(
            0,
            "invoke-static {p0}, $EXTENSION_CLASS->attach(Landroid/app/Activity;)V"
        )
    }
}
