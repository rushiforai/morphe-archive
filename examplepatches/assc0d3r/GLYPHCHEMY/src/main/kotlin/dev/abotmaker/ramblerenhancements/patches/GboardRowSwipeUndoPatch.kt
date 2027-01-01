/*
 * Row Swipe Undo & Redo patch for Gboard.
 *
 * Ported and adapted from Rambler / PixelBoard (GPL-3.0).
 */
package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val UNDO_EXTENSION_MARKER = "com/google/android/libraries/inputmethod/undo/UndoExtension"
private const val UNDO_STACK_MARKER = "com/google/android/libraries/inputmethod/undo/UndoStack"
private const val UNDO_RANGE_OLDER_MARKER = "UndoRange(olderChunks="
private const val UNDO_RANGE_NEWER_MARKER = ", newerChunks="
private const val UNDO_RANGE_CURRENT_ID_MARKER = ", currentChunkId="
private const val SOFT_KEYBOARD_VIEW_TYPE = "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;"
private const val ROW_SWIPE_NEXT_HELPER = "morpheRamblerRowSwipeNextDispatchTouch"

internal data class UndoExtensionTargets(
    val undoExtensionClass: MutableClass,
    val undoExtensionCtor: MutableMethod,
    val undoExtensionClassName: String,
    val undoStackFieldName: String,
    val undoSuspendedFieldName: String,
    val undoStepMethodName: String,
    val undoStackGetRangeMethodName: String,
    val undoRangeOlderFieldName: String,
    val undoRangeNewerFieldName: String,
    val undoRangeCurrentIdFieldName: String,
    val softKeyboardViewClass: MutableClass,
)

@Suppress("unused")
val gboardRowSwipeUndoPatch = bytecodePatch(
    name = "Row Swipe Undo & Redo",
    description = "Adds horizontal left/right swipe gestures on the 2nd (A-L) and 3rd (Z-M) " +
        "keyboard rows to Undo (or Delete previous word, Flexboard style) and Redo via Gboard's " +
        "native Undo engine with Android editor fallback. Leaves Top-Row Swipe, Shift, " +
        "Backspace, Spacebar, and long-press popups untouched. Controls live in Rambler " +
        "Enhancements > Dictation & reliability > Dictation behavior.",
    default = true,
) {
    compatibleWith(FORK_COMPATIBILITY_GBOARD)
    dependsOn(
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        gboardRowSwipeUndoResourcePatch,
    )

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.ROW_SWIPE_UNDO)
    }
}

internal fun resolveRowSwipeUndoExtensionTargets(
    context: BytecodePatchContext,
): UndoExtensionTargets? {
    val allClasses = ArrayList<ClassDef>(16384)
    context.classDefForEach { cls -> allClasses.add(cls) }

    val undoExtCandidates = ArrayList<ClassDef>()
    val undoStackCandidates = ArrayList<ClassDef>()
    val undoRangeCandidates = ArrayList<ClassDef>()
    for (cls in allClasses) {
        var sawExt = false
        var sawStack = false
        var sawRange = false
        for (method in cls.methods) {
            val insns = method.implementation?.instructions ?: continue
            for (insn in insns) {
                val ref = (insn as? ReferenceInstruction)?.reference as? StringReference ?: continue
                when (ref.string) {
                    UNDO_EXTENSION_MARKER -> sawExt = true
                    UNDO_STACK_MARKER -> sawStack = true
                    UNDO_RANGE_OLDER_MARKER -> sawRange = true
                }
            }
        }
        if (sawExt) undoExtCandidates.add(cls)
        if (sawStack) undoStackCandidates.add(cls)
        if (sawRange) undoRangeCandidates.add(cls)
    }

    val undoExtDef = undoExtCandidates.singleOrNull() ?: return null
    val undoStackDef = undoStackCandidates.firstOrNull { it.type != undoExtDef.type } ?: return null
    val undoRangeDef = undoRangeCandidates.singleOrNull { cls ->
        cls.methods.any { m ->
            m.name == "toString" &&
                m.parameterTypes.isEmpty() &&
                m.hasGboardInsn { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                        UNDO_RANGE_OLDER_MARKER
                }
        }
    } ?: return null

    val undoStackField = undoExtDef.instanceFields.singleOrNull { it.type == undoStackDef.type }
        ?: return null
    val undoSuspendedField = undoExtDef.instanceFields.singleOrNull { it.type == "Z" } ?: return null
    val undoStepMethod = undoExtDef.methods.singleOrNull { m ->
        m.gboardIsNonStaticSig(listOf("I"), "V") &&
            m.hasGboardInsn {
                it.opcode == Opcode.ADD_INT || it.opcode == Opcode.ADD_INT_2ADDR
            } &&
            !m.hasGboardInsn { insn ->
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name ==
                    "hasPrevious"
            }
    } ?: return null
    val undoStackGetRangeMethod = undoStackDef.methods.singleOrNull { m ->
        m.gboardIsNonStaticSig(emptyList(), undoRangeDef.type) &&
            !m.hasGboardInsn { insn ->
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name ==
                    "clear"
            }
    } ?: return null

    val toStringInsns = undoRangeDef.methods.singleOrNull {
        it.name == "toString" && it.parameterTypes.isEmpty()
    }?.implementation?.instructions ?: return null
    var lastStr: String? = null
    var olderField: String? = null
    var newerField: String? = null
    var currentIdField: String? = null
    for (insn in toStringInsns) {
        when (insn.opcode) {
            Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> {
                lastStr = ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
            }
            Opcode.IGET -> {
                val fieldRef = (insn as? ReferenceInstruction)?.reference as? FieldReference
                if (fieldRef != null &&
                    fieldRef.definingClass == undoRangeDef.type &&
                    fieldRef.type == "I"
                ) {
                    when (lastStr) {
                        UNDO_RANGE_OLDER_MARKER -> if (olderField == null) olderField = fieldRef.name
                        UNDO_RANGE_NEWER_MARKER -> if (newerField == null) newerField = fieldRef.name
                        UNDO_RANGE_CURRENT_ID_MARKER -> {
                            if (currentIdField == null) currentIdField = fieldRef.name
                        }
                    }
                }
            }
            else -> Unit
        }
    }
    if (olderField == null || newerField == null || currentIdField == null) return null

    val softKeyboardDef = allClasses.firstOrNull { it.type == SOFT_KEYBOARD_VIEW_TYPE } ?: return null
    val mutableUndoExt = context.mutableClassDefBy(undoExtDef.type)
    val undoCtor = mutableUndoExt.methods.singleOrNull {
        it.name == "<init>" && it.implementation != null
    } ?: return null
    return UndoExtensionTargets(
        undoExtensionClass = mutableUndoExt,
        undoExtensionCtor = undoCtor,
        undoExtensionClassName = descriptorToJavaName(undoExtDef.type),
        undoStackFieldName = undoStackField.name,
        undoSuspendedFieldName = undoSuspendedField.name,
        undoStepMethodName = undoStepMethod.name,
        undoStackGetRangeMethodName = undoStackGetRangeMethod.name,
        undoRangeOlderFieldName = olderField,
        undoRangeNewerFieldName = newerField,
        undoRangeCurrentIdFieldName = currentIdField,
        softKeyboardViewClass = context.mutableClassDefBy(softKeyboardDef.type),
    )
}

internal fun installRowSwipeUndoExtensionHook(targets: UndoExtensionTargets) {
    val ctor = targets.undoExtensionCtor
    if (ctor.hasGboardMethodCall(ROW_SWIPE_UNDO_RUNTIME_TYPE, "onUndoExtensionCreated")) return
    val impl = ctor.implementation
        ?: throw PatchException("FAIL-CLOSED: UndoExtension.<init> has no implementation")
    val retIndices = impl.instructions.indices.filter {
        impl.instructions[it].opcode == Opcode.RETURN_VOID
    }
    if (retIndices.isEmpty()) {
        throw PatchException(
            "FAIL-CLOSED: UndoExtension.<init> has no return-void on ${targets.undoExtensionClass.type}",
        )
    }
    for (retIdx in retIndices.asReversed()) {
        ctor.addInstructions(
            retIdx,
            "invoke-static/range {p0 .. p0}, $ROW_SWIPE_UNDO_RUNTIME_TYPE->onUndoExtensionCreated(Ljava/lang/Object;)V",
        )
    }
}

internal fun installRowSwipeUndoTouchHook(
    context: BytecodePatchContext,
    state: RamblerPatchRunState,
): Boolean {
    var softKeyboardDef: ClassDef? = null
    context.classDefForEach { cls ->
        if (softKeyboardDef == null && cls.type == SOFT_KEYBOARD_VIEW_TYPE) softKeyboardDef = cls
    }
    val def = softKeyboardDef ?: return false
    val softKeyboardClass = context.mutableClassDefBy(def.type)
    if (softKeyboardClass.methods.any { it.name == ROW_SWIPE_NEXT_HELPER }) {
        state.rowSwipeTouchHookInstalled = true
        return true
    }
    val dispatchTouch = softKeyboardClass.methods.singleOrNull { m ->
        m.name == "dispatchTouchEvent" &&
            m.parameterTypes.map { it.toString() } == listOf("Landroid/view/MotionEvent;") &&
            m.returnType == "Z"
    } ?: return false
    val dispatchImpl = dispatchTouch.implementation ?: return false

    val touchParams = listOf(
        ImmutableMethodParameter("Landroid/view/MotionEvent;", emptySet(), null),
    )
    val touchAccess = dispatchTouch.accessFlags
    val touchAnnotations = dispatchTouch.annotations
    val touchHiddenApi = dispatchTouch.hiddenApiRestrictions

    softKeyboardClass.methods.remove(dispatchTouch)

    val renamedDispatch = ImmutableMethod(
        softKeyboardClass.type,
        ROW_SWIPE_NEXT_HELPER,
        touchParams,
        "Z",
        AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
        emptySet(),
        emptySet(),
        dispatchImpl,
    ).toMutable()
    softKeyboardClass.methods.add(renamedDispatch)

    val wrapper = ImmutableMethod(
        softKeyboardClass.type,
        "dispatchTouchEvent",
        touchParams,
        "Z",
        touchAccess,
        touchAnnotations,
        touchHiddenApi,
        MutableMethodImplementation(3),
    ).toMutable()
    wrapper.addInstructionsWithLabels(
        0,
        """
        invoke-static {p0, p1}, $ROW_SWIPE_UNDO_RUNTIME_TYPE->onKeyboardTouchEvent(Landroid/view/View;Landroid/view/MotionEvent;)Z
        move-result v0
        if-eqz v0, :rambler_row_swipe_next
        const/4 v0, 0x1
        return v0
        :rambler_row_swipe_next
        invoke-direct {p0, p1}, ${softKeyboardClass.type}->$ROW_SWIPE_NEXT_HELPER(Landroid/view/MotionEvent;)Z
        move-result v0
        return v0
        """.trimIndent(),
    )
    softKeyboardClass.methods.add(wrapper)
    state.rowSwipeTouchHookInstalled = true
    return true
}

private fun Method.gboardIsNonStaticSig(params: List<String>, returnType: String): Boolean =
    parameterTypes.map { it.toString() } == params &&
        this.returnType == returnType &&
        (accessFlags and AccessFlags.STATIC.value) == 0

private fun Method.hasGboardInsn(predicate: (Instruction) -> Boolean): Boolean =
    implementation?.instructions?.any(predicate) == true

private fun Method.hasGboardMethodCall(owner: String, name: String): Boolean =
    hasGboardInsn { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == owner && ref.name == name
    }

private fun descriptorToJavaName(descriptor: String): String {
    if (!descriptor.startsWith("L") || !descriptor.endsWith(";")) {
        throw PatchException("Expected class descriptor, got $descriptor")
    }
    return descriptor.substring(1, descriptor.length - 1).replace('/', '.')
}
