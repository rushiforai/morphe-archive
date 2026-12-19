package app.nexyr.patches.gboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val KEYBOARD_VIEW_DEF = "Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;"

private const val EXTENSION = "Lapp/nexyr/extension/gboard/TrackpadShiftSelect;"
private const val HOST = "Lapp/nexyr/extension/gboard/TrackpadShiftSelect\$Host;"
private const val HOST_METHOD = "nexyrSetShiftSelecting"

/** KEYCODE_SHIFT_LEFT: the trackpad's selection mode sends it down to the app, then up. */
private const val KEYCODE_SHIFT_LEFT = 59L

/** Event code the trackpad sends when its selection mode starts (and with each move in it). */
private const val SELECTION_EVENT = -10090L

@Suppress("unused")
val trackpadShiftSelectPatch = bytecodePatch(
    name = "Trackpad Shift selection",
    description = "Adds a Shift key to the cursor trackpad (long press on the space bar). Hold it with one finger " +
        "while the other moves the cursor to select text from where Shift went down. Turns the trackpad on by " +
        "itself: no other patch needed. Can be turned off on the \"nexyr patches\" page in Gboard's settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(trackpadCorePatch)

    execute {
        setConstant(EXTENSION, "applied", 1)

        val keyboard = mutableClassDefBy(FREE_CURSOR_KEYBOARD)
        val noArgVoid = keyboard.methods.filter { it.parameterTypes.isEmpty() && it.returnType == "V" }

        // The trackpad's own selection mode: start (shift down) and end (shift up).
        val startSelection = noArgVoid.filter {
            it.literals().let { l -> KEYCODE_SHIFT_LEFT in l && SELECTION_EVENT in l }
        }.only("FreeCursorKeyboard selection start")
        val endSelection = noArgVoid.filter {
            it.literals().let { l -> KEYCODE_SHIFT_LEFT in l && SELECTION_EVENT !in l }
        }.only("FreeCursorKeyboard selection end")

        // FreeCursorKeyboard implements TrackpadShiftSelect.Host by calling them.
        keyboard.interfaces.add(HOST)
        keyboard.methods.add(
            ImmutableMethod(
                FREE_CURSOR_KEYBOARD,
                HOST_METHOD,
                listOf(ImmutableMethodParameter("Z", null, null)),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(2),
            ).toMutable().apply {
                addInstructionsWithLabels(
                    0,
                    """
                        if-eqz p1, :end
                        invoke-virtual {p0}, $FREE_CURSOR_KEYBOARD->${startSelection.name}()V
                        return-void
                        :end
                        invoke-virtual {p0}, $FREE_CURSOR_KEYBOARD->${endSelection.name}()V
                        return-void
                    """,
                )
            },
        )

        // Adds the Shift key when the trackpad's views are set up.
        keyboard.methods.filter {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(SOFT_KEYBOARD_VIEW, KEYBOARD_VIEW_DEF)
        }.only("FreeCursorKeyboard view setup").addInstructions(
            0,
            "invoke-static/range {p0 .. p1}, $EXTENSION->onKeyboardView(Ljava/lang/Object;Landroid/view/View;)V",
        )

        // Looks for a finger already on Shift when the trackpad opens.
        keyboard.methods.filter {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Landroid/view/inputmethod/EditorInfo;", "Ljava/lang/Object;")
        }.only("FreeCursorKeyboard activation")
            .addInstructions(0, "invoke-static/range {p0 .. p0}, $EXTENSION->onTrackpadOpened(Ljava/lang/Object;)V")

        // Forgets the finger on Shift when the trackpad closes.
        noArgVoid.filter { "FREE_CURSOR_SWIPE_DEL" in it.strings() }
            .only("FreeCursorKeyboard deactivation")
            .addInstructions(0, "invoke-static {}, $EXTENSION->onTrackpadClosed()V")

        // Keeps a finger left on Shift when the trackpad closed away from the letters keyboard.
        mutableClassDefBy(SOFT_KEYBOARD_VIEW).methods.filter {
            it.name == "dispatchTouchEvent" && it.implementation != null &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/MotionEvent;")
        }.only("SoftKeyboardView touch dispatch").apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range {p1 .. p1}, $EXTENSION->dropLeftover(Landroid/view/MotionEvent;)Z
                    move-result v0
                    if-eqz v0, :dispatch
                    const/4 v0, 0x1
                    return v0
                """,
                ExternalLabel("dispatch", getInstruction(0)),
            )
        }

        // Takes the finger on Shift out of the trackpad's touch events.
        val touchHandlers = mutableClassDefBy(FREE_CURSOR_HANDLER).methods.filter {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/MotionEvent;") &&
                it.implementation != null
        }
        if (touchHandlers.isEmpty()) throw PatchException("FreeCursorMotionEventHandler: no touch handler found")
        touchHandlers.forEach(::filterTouches)
    }
}

private fun filterTouches(method: MutableMethod) {
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static/range {p1 .. p1}, $EXTENSION->filterMotionEvent(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;
            move-result-object p1
            if-nez p1, :handle
            return-void
        """,
        ExternalLabel("handle", method.getInstruction(0)),
    )
}
