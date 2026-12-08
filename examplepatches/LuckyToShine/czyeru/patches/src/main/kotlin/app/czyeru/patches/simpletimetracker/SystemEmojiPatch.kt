package app.czyeru.patches.simpletimetracker

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.czyeru.patches.shared.Constants.COMPATIBILITY_SIMPLE_TIME_TRACKER

private const val BUNDLED_EMOJI_FONT = "assets/NotoColorEmojiCompat.ttf"

private val disableBundledEmojiPatch = bytecodePatch {
    execute {
        // TimeTrackerApp.initLibraries() only initializes BundledEmojiCompatConfig.
        InitLibrariesFingerprint.method.addInstruction(0, "return-void")
    }
}

@Suppress("unused")
val systemEmojiPatch = rawResourcePatch(
    name = "Use system emojis",
    description = "Removes the bundled 10.8 MB Noto Color Emoji font and uses your phone's system emojis.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SIMPLE_TIME_TRACKER)
    dependsOn(disableBundledEmojiPatch)

    execute {
        if (BUNDLED_EMOJI_FONT !in listApkEntries(BUNDLED_EMOJI_FONT)) {
            throw PatchException("$BUNDLED_EMOJI_FONT not found in APK.")
        }
        delete(BUNDLED_EMOJI_FONT)
    }
}
