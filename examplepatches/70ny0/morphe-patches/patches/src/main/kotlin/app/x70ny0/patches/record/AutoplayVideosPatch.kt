package app.x70ny0.patches.record

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.indexOfLast
import app.x70ny0.patches.shared.indexOfOnly
import app.x70ny0.patches.shared.loadsString
import app.x70ny0.patches.shared.method
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction

// The match video screen opens the vsports web player with autostart=false unless the app
// preference has been enabled by hand. Always request autostart=true and allow the WebView to
// start playback without a user gesture, so the video starts when the row is tapped.
private const val VIDEO_ACTIVITY = "Lcom/mobinteg/record/activities/FullScreenVideoActivity;"

@Suppress("unused")
val autoplayVideosPatch = patch(
    name = "Autoplay videos",
    description = "Starts match videos as soon as the player opens instead of waiting for a tap " +
        "on the poster image.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RECORD)

    execute {
        method(VIDEO_ACTIVITY, "onCreate", "V", "Landroid/os/Bundle;").apply {
            // Always take the autostart=true branch of the video URL handling.
            val logTag = indexOfOnly("VIDEO: log tag") { it.loadsString("VIDEO:") }
            val branch = logTag + 1
            if (getInstruction<Instruction>(branch).opcode != Opcode.IF_EQZ) {
                error("Unexpected branch after VIDEO: tag")
            }
            replaceInstruction(branch, "nop")

            // Allow playback to begin without a WebView user gesture.
            val end = indexOfLast("return-void") { it.opcode == Opcode.RETURN_VOID }
            addInstructions(
                end,
                """
                    iget-object p1, p0, $VIDEO_ACTIVITY->mVideo:Lim/delight/android/webview/AdvancedWebView;
                    invoke-virtual {p1}, Lim/delight/android/webview/AdvancedWebView;->getSettings()Landroid/webkit/WebSettings;
                    move-result-object p1
                    const/4 v0, 0x0
                    invoke-virtual {p1, v0}, Landroid/webkit/WebSettings;->setMediaPlaybackRequiresUserGesture(Z)V
                """.trimIndent(),
            )
        }
    }
}
