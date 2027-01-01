package app.voidhack.patches.applemusic.lyrics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.smali.ExternalLabel
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicLyricsExtension
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val HOOK = "Lapp/voidhack/extension/applemusic/lyrics/LyricsControls;"
private const val HOST = "Lapp/voidhack/extension/applemusic/lyrics/LyricsControls\$Host;"

internal class LyricsControlsMethods(player: MutableClass) {
    val fade = player.methods.single { it.parameterTypes == listOf("I", "[I") && it.returnType == "V" }
    val cancel = player.timerMethod("removeMessages")
    val schedule = player.timerMethod("obtainMessage")

    private fun MutableClass.timerMethod(handlerCall: String) = methods.single { method ->
        method.parameterTypes.isEmpty() && method.returnType == "V" && method.implementation != null &&
            method.instructions.any { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "Landroid/os/Handler;" && ref.name == handlerCall
            }
    }
}

@Suppress("unused")
val lyricsControlsPatch = appleMusicBytecodePatch(
    name = "Keep playback controls visible in lyrics",
    description = "Adds a switch in Lyrics settings to keep playback controls visible during playback and scrolling. Off by default.",
    default = false,
) {
    category("Lyrics")
    dependsOn(appleMusicLyricsExtension)

    compatibleWith(appleMusicCompatibility)
    dependsOn(lyricsSettingsPatch)

    execute {
        enableLyricsFeature("keepControlsVisible")
        val lyrics = mutableClassDefBy(LYRICS_FRAGMENT)
        val controls = LyricsControlsMethods(mutableClassDefBy(checkNotNull(lyrics.superclass)))
        lyrics.interfaces.add(HOST)
        // A settings sheet can open over lyrics after the native timer has already fired.
        lyrics.addBridge("voidhackRefreshLyricsControls", listOf("Z"), "V", 4, """
            invoke-virtual {p0}, ${controls.cancel}
            if-eqz p1, :resume
            const/4 v0, 0x0
            filled-new-array {v0}, [I
            move-result-object v1
            invoke-virtual {p0, v0, v1}, ${controls.fade}
            return-void
            :resume
            invoke-virtual {p0}, ${controls.schedule}
            return-void
        """)

        // The three-second timer and the scroll listener both request INVISIBLE here.
        // Up Next shares this method, but only the lyrics fragment implements Host.
        val fade = controls.fade
        check(checkNotNull(fade.implementation).registerCount > 3) { "No scratch register in $fade" }
        fade.addInstructionsWithLabels(0, """
            invoke-static {p0, p1}, $HOOK->shouldBlockFade(Ljava/lang/Object;I)Z
            move-result v0
            if-eqz v0, :native_fade
            return-void
        """, ExternalLabel("native_fade", fade.getInstruction(0)))
    }
}
