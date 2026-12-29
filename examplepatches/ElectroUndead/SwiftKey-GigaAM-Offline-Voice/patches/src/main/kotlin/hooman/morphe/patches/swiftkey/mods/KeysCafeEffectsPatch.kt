package hooman.morphe.patches.swiftkey.mods

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility
import hooman.morphe.patches.swiftkey.voice.gigaAmVoiceInputPatch

private const val KEYS_CAFE_CLASS =
    "Lapp/morphe/extension/swiftkey/mods/visual/KeysCafeEffects;"
private const val KEYBOARD_FRAME_CLASS =
    "Lcom/touchtype/keyboard/view/frames/KeyboardFrame;"

@Suppress("unused")
val keysCafeEffectsPatch = bytecodePatch(
    name = "Keys Cafe effects",
    description = "Adds selectable Keys Cafe style touch and swipe effects (sparks, ripple, bubbles, comet trail, neon glow) with live style switching in Mod settings.",
    default = false,
) {
    compatibleWith(swiftKeyCompatibility)

    dependsOn(gigaAmVoiceInputPatch)

    extendWith("extensions/swiftkey.mpe")

    execute {
        val effectsClass = mutableClassDefBy(KEYS_CAFE_CLASS)
        val isPatchEnabled = effectsClass.methods.singleOrNull { it.name == "isPatchEnabled" }
            ?: throw PatchException("Could not find KeysCafeEffects.isPatchEnabled()")

        isPatchEnabled.replaceInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        // Hook KeyboardFrame.dispatchTouchEvent(MotionEvent) directly so Keys Cafe effects fire
        // ONLY on touches that hit the keyboard key grid — never on the top toolbar, candidate
        // strip, or any menu/panel (Emoji, Clipboard, GIF, More, Resize, TextEdit, Voice).
        val keyboardFrame = classDefByOrNull(KEYBOARD_FRAME_CLASS)
            ?: throw PatchException("Could not find KeyboardFrame class for Keys Cafe touch hook")
        val dispatchTouch = mutableClassDefBy(keyboardFrame.type).methods.firstOrNull {
            it.name == "dispatchTouchEvent"
                && it.parameterTypes == listOf("Landroid/view/MotionEvent;")
                && it.returnType == "Z"
        } ?: throw PatchException("Could not find KeyboardFrame.dispatchTouchEvent(MotionEvent)")

        dispatchTouch.addInstructions(
            0,
            "invoke-static/range {p0 .. p1}, $KEYS_CAFE_CLASS->onKeyboardFrameTouch(Landroid/view/View;Landroid/view/MotionEvent;)V",
        )
    }
}
