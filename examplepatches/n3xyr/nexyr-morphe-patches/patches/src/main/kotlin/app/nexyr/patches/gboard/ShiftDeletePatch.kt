package app.nexyr.patches.gboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val SHIFT_DELETE = "Lapp/nexyr/extension/gboard/ShiftDelete;"
private const val SHIFT_STATE = "Lapp/nexyr/extension/gboard/ShiftDelete\$ShiftState;"

/** Gboard's codes for Shift held down and released, and for a key used: delete. */
private const val SHIFT_DOWN = -10032L
private const val SHIFT_UP = -10033L
private const val LOCK_SHIFT = -10012L
private const val CAPS_LOCK = 115L
private const val KEYCODE_DEL = 67L

@Suppress("unused")
val shiftDeletePatch = bytecodePatch(
    name = "Shift + delete deletes a word",
    description = "While Shift is held, the delete key deletes the word before the cursor (or the selected text) " +
        "instead of one letter, and keeps deleting words while held. Shift stays as it was. Can be turned off on the " +
        "\"nexyr patches\" page in Gboard's settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(gboardExtensionPatch, settingsPatch)

    execute {
        setConstant(SHIFT_DELETE, "applied", 1)

        // Every touch on the keyboard goes through its view's touch dispatch first.
        mutableClassDefBy(SOFT_KEYBOARD_VIEW).methods.singleOrNull {
            it.name == "dispatchTouchEvent" && it.implementation != null &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/MotionEvent;")
        }?.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range {p0 .. p1}, $SHIFT_DELETE->onKeyboardTouch(Landroid/view/View;Landroid/view/MotionEvent;)Landroid/view/MotionEvent;
                    move-result-object p1
                    if-nez p1, :dispatch
                    const/4 v0, 0x1
                    return v0
                """,
                ExternalLabel("dispatch", getInstruction(0)),
            )
        } ?: throw PatchException("Keyboard touch dispatch not found")

        tellShiftWhenDeleting()
    }
}

/**
 * Gboard's Shift state: it handles Shift's own keys (held down, released, locks) in one method and
 * every other key in another, which marks Shift as used when it is held (so its release puts Shift
 * back). Shift + delete tells it delete was used, and drops a capitals lock until Shift is lifted.
 */
private fun app.morphe.patcher.patch.BytecodePatchContext.tellShiftWhenDeleting() {
    fun Method.oneParam() = parameterTypes.size == 1 && returnType == "Z" && implementation != null
    fun Method.handlesShiftKeys() = oneParam() && literals().let {
        SHIFT_DOWN in it && SHIFT_UP in it && LOCK_SHIFT in it && CAPS_LOCK in it
    }
    fun Method.handlesOtherKeys() = oneParam() && !handlesShiftKeys() && literals().let {
        KEYCODE_DEL in it && 62L in it && 66L in it
    }
    val stateClass = classDefBy { cd -> cd.methods.any { it.handlesShiftKeys() } && cd.methods.any { it.handlesOtherKeys() } }
    val state = mutableClassDefBy(stateClass)
    val shiftKeys = state.methods.filter { it.handlesShiftKeys() }.only("Shift state: Shift's keys")
    val otherKeys = state.methods.filter { it.handlesOtherKeys() }.only("Shift state: other keys")
    val eventType = otherKeys.parameterTypes[0].toString()

    // An event for a key code, as Gboard makes them (the trackpad's selection mode makes one).
    val makeEvent = mutableClassDefBy(FREE_CURSOR_KEYBOARD).methods.asSequence()
        .mapNotNull { it.implementation?.instructions }.flatten()
        .filter { it.opcode == Opcode.INVOKE_STATIC }
        .map { (it as ReferenceInstruction).reference as MethodReference }
        .firstOrNull {
            it.returnType == eventType && it.parameterTypes.map(CharSequence::toString) == listOf("I", "Ljava/lang/Object;")
        } ?: throw PatchException("Shift state: key event factory not found")

    state.interfaces.add(SHIFT_STATE)
    state.methods.add(
        ImmutableMethod(
            state.type, "nexyrShiftUsed", emptyList(), "V", AccessFlags.PUBLIC.value, null, null,
            MutableMethodImplementation(3),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    const/16 v0, $KEYCODE_DEL
                    const/4 v1, 0x0
                    invoke-static {v0, v1}, $makeEvent
                    move-result-object v0
                    invoke-virtual {p0, v0}, ${state.type}->${otherKeys.name}($eventType)Z
                    return-void
                """,
            )
        },
    )

    // The key code Shift's handler reads, which a capitals lock is dropped from during Shift + delete.
    val instructions = shiftKeys.implementation!!.instructions.toList()
    val keyData = instructions.indexOfFirst {
        it.opcode == Opcode.INVOKE_VIRTUAL && ((it as ReferenceInstruction).reference as MethodReference).let { m ->
            m.definingClass == eventType && m.parameterTypes.isEmpty() && m.returnType.startsWith("L")
        }
    }
    val keyDataType = (instructions.getOrNull(keyData)?.let { (it as ReferenceInstruction).reference as MethodReference })?.returnType
    val readCode = instructions.indices.firstOrNull { i ->
        i > keyData && instructions[i].opcode == Opcode.IGET &&
            ((instructions[i] as ReferenceInstruction).reference as FieldReference).let { it.definingClass == keyDataType && it.type == "I" }
    } ?: throw PatchException("Shift state: key code not found")
    val code = (instructions[readCode] as OneRegisterInstruction).registerA
    shiftKeys.addInstructions(
        readCode + 1,
        """
            invoke-static/range {v$code .. v$code}, $SHIFT_DELETE->shiftKeycode(I)I
            move-result v$code
        """,
    )
    shiftKeys.addInstructions(0, "invoke-static/range {p0 .. p0}, $SHIFT_DELETE->onShiftState(Ljava/lang/Object;)V")
}
