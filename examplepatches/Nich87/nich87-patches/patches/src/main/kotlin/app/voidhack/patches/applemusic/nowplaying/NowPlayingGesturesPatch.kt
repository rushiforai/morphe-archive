package app.voidhack.patches.applemusic.nowplaying

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.voidhack.patches.applemusic.appearance.MainActivityCreated
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicNowPlayingExtension
import app.voidhack.patches.applemusic.shared.enableSettingsEntry
import app.voidhack.patches.applemusic.shared.playerTouchDispatch
import com.android.tools.smali.dexlib2.AccessFlags

private const val GESTURES = "Lapp/voidhack/extension/applemusic/gestures/NowPlayingGestures;"

@Suppress("unused")
val nowPlayingGesturesPatch = appleMusicBytecodePatch(
    name = "Now Playing swipe gestures",
    description = "Adds left/right swipe to change tracks and upward swipe to open lyrics or playback queue on Now Playing.",
    default = false,
) { finish ->
    category("Now Playing")
    dependsOn(appleMusicNowPlayingExtension)

    compatibleWith(appleMusicCompatibility)
    dependsOn(playerTouchDispatch)

    execute {
        enableSettingsEntry("nowPlayingGestures")
        bindPlayerSheetState(GESTURES)

        val host = MainActivityCreated.classDef
        val clear = "invoke-static/range {p0 .. p0}, $GESTURES->clear(Landroid/app/Activity;)V"
        check(host.methods.none { it.name == "onPause" && it.parameterTypes.isEmpty() })
        host.addHelper("onPause", emptyList(), "V", 1, AccessFlags.PUBLIC.value, """
            $clear
            invoke-super {p0}, ${host.superclass}->onPause()V
            return-void
        """)
        host.methods.single { it.name == "onDestroy" && it.parameterTypes.isEmpty() }.addInstruction(0, clear)
    }

    // Run after all insertions so Immersive observes first and a claimed swipe cancels
    // Glass, the native touch target and the bottom-bar scroll observer in that order.
    finish {
        val dispatch = MainActivityCreated.classDef.methods.single { it.name == "voidhackDispatchPlayerTouch" }
        dispatch.addInstructionsWithLabels(0, """
            invoke-static {p0, p1}, $GESTURES->onTouch(Landroid/app/Activity;Landroid/view/MotionEvent;)Z
            move-result v0
            if-eqz v0, :pass
            return v0
        """, ExternalLabel("pass", dispatch.getInstruction(0)))
    }
}
