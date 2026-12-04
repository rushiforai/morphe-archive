package app.morphe.patches.music.layout.miniplayer.m3navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val TRANSPARENT_STATUS_BAR_CLASS =
    "Lapp/morphe/extension/music/patches/miniplayer/TransparentStatusBarFilter;"

@Suppress("unused")
val transparentStatusBarPatch = patch(
    name = "Transparent status bar",
    description = "Makes the status bar completely transparent with true edge-to-edge scrolling across YouTube Music (Home, Samples, Explore, Library, Playlists, Albums, Artists, Search, and Now Playing) while keeping the status bar clock and icons visible.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC_ANY)
    extendWith("extensions/m3navigation.mpe")

    finalize {
        MusicPlayerAttachFingerprint.let {
            it.clearMatch()
            it.method.apply {
                val findViewByIdIndex = it.instructionMatches[1].index
                val parentViewRegister = getInstruction<FiveRegisterInstruction>(findViewByIdIndex).registerC

                addInstruction(
                    findViewByIdIndex,
                    "invoke-static/range { v$parentViewRegister .. v$parentViewRegister }, " +
                        "$TRANSPARENT_STATUS_BAR_CLASS->onAttach(Landroid/view/View;)V"
                )
            }
        }
    }
}
