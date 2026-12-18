package app.laftel.patches.shared.misc.moment

import app.laftel.patches.shared.misc.extension.sharedExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode

private const val EXTENSION_CLASS = "Lapp/laftel/extension/moment/MomentTrim;"

/**
 * Internal patch: registers each `LaftelClipView` (moment editor preview, feed and loop clips)
 * with the extension's moment editor overlay. Feature patches (Moment trim buttons, Playback
 * bookmarks) depend on this and register their name; the extension shows only what is applied.
 * Evidence: docs/analysis/findings/2026-12-16-moment-trim-and-portrait-seek.md §1.5.
 */
internal val momentEditorHookPatch = patch {
    dependsOn(sharedExtensionPatch)

    execute {
        LaftelClipViewConstructorFingerprint.method.apply {
            findInstructionIndicesReversedOrThrow(opcode(Opcode.RETURN_VOID)).forEach { index ->
                addInstruction(
                    index,
                    "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onClipViewCreated(Ljava/lang/Object;)V",
                )
            }
        }
    }
}
