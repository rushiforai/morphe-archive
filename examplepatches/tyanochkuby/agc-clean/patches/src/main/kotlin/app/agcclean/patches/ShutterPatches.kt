package app.agcclean.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel

private const val BUTTON = "Lcom/google/android/apps/camera/ui/shutterbutton/ShutterButton;"
private const val QUEUED_PRESS = "$EXTENSION_PACKAGE/QueuedPress;"

@Suppress("unused")
val silentShutterPatch = patch(
    name = "Silent when the phone is silent",
    description = "Plays camera sounds only when the ringer is on, not in vibrate or silent mode.",
    default = true,
) {
    compatibleWith(AGC)
    extendWith(EXTENSION)

    execute {
        method("Lmhm;", "g", "I", "F").apply {
            addInstructions(
                0,
                """
                    iget-object v0, p0, Lmhm;->f:Landroid/content/Context;
                    invoke-static { v0 }, $EXTENSION_PACKAGE/Ringer;->isOn(Landroid/content/Context;)Z
                    move-result v0
                    if-nez v0, :play
                    return-void
                """,
                ExternalLabel("play", instructions[0]),
            )
        }
    }
}

@Suppress("unused")
val queuedPressPatch = patch(
    name = "Remember an early shutter press",
    description = "Takes a photo pressed too early as soon as the camera can, instead of ignoring the press.",
    default = true,
) {
    compatibleWith(AGC)
    extendWith(EXTENSION)

    execute {
        method(QUEUED_PRESS, "mode", BUTTON).addInstructions(
            0,
            """
                invoke-virtual { p0 }, $BUTTON->d()Lnga;
                move-result-object v0
                return-object v0
            """,
        )
        method(BUTTON, "dispatchTouchEvent", "Landroid/view/MotionEvent;").addInstructions(
            0,
            "invoke-static/range { p0 .. p1 }, $QUEUED_PRESS->onTouch(${BUTTON}Landroid/view/MotionEvent;)V",
        )
        method(BUTTON, "performClick").apply {
            addInstructions(indexOfCall(BUTTON, "isEnabled"), "invoke-static { p0 }, $QUEUED_PRESS->remember($BUTTON)V")
        }
        method(BUTTON, "k", "Z").apply {
            addInstructions(indexOfCall(BUTTON, "invalidate") + 1, "invoke-static { p0 }, $QUEUED_PRESS->onReady($BUTTON)V")
        }
    }
}
