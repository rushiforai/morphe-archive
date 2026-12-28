package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val MINIMIZE_MOTION_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerMinimizeMotion;"
private const val ANIMATOR_TYPE = "Landroid/animation/Animator;"
private const val ANIMATION_UTILS_TAG =
    "com/google/android/libraries/inputmethod/companionwidget/animation/WidgetAnimationUtils"

private fun Method.instructionList(): List<Instruction> =
    implementation?.instructions?.toList().orEmpty()

private fun Instruction.methodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Method.calls(owner: String, method: String): Boolean = instructionList().any {
    val ref = it.methodRef()
    ref?.definingClass == owner && ref.name == method
}

private fun Method.isBarAnimationFactory(): Boolean =
    AccessFlags.STATIC.isSet(accessFlags) && returnType == ANIMATOR_TYPE &&
        parameterTypes.map { it.toString() } == listOf("Landroid/view/View;", "Z", "I")

/** Names of Gboard's "small bar comes in" and "small bar goes away" animation factories. */
internal data class BarAnimationFactories(val type: String, val enter: String, val exit: String)

internal fun findBarAnimationFactories(cls: ClassDef): BarAnimationFactories? {
    val factories = cls.methods.filter { it.isBarAnimationFactory() }
    if (factories.size < 2 || cls.methods.none { method ->
            method.instructionList().any {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == ANIMATION_UTILS_TAG
            }
        }
    ) {
        return null
    }
    // Only the way out sets its own easing. One more method picks between that and the bar at the cursor.
    val stockExit = factories.singleOrNull {
        it.calls("Landroid/animation/AnimatorSet;", "setInterpolator") ||
            it.calls(ANIMATOR_TYPE, "setInterpolator")
    } ?: return null
    val exit = factories.singleOrNull { method ->
        method.calls(cls.type, stockExit.name) && method.instructionList().any {
            it.opcode == Opcode.INSTANCE_OF && it is ReferenceInstruction && it.reference is TypeReference
        }
    } ?: stockExit
    val enter = factories.singleOrNull {
        it.name != stockExit.name && it.name != exit.name && it.calls(ANIMATOR_TYPE, "setTarget")
    } ?: return null
    return BarAnimationFactories(cls.type, enter.name, exit.name)
}

/**
 * Swaps in [MINIMIZE_MOTION_TYPE]'s animations, lets the bar come in while the keyboard is still
 * leaving, and gives the keyboard's way back a softer start. Returns false and changes nothing when Gboard's code looks different.
 */
internal fun installMinimizeMotionHooks(context: BytecodePatchContext): Boolean {
    var found: BarAnimationFactories? = null
    context.classDefForEach { cls -> if (found == null) found = findBarAnimationFactories(cls) }
    val factories = found ?: return false

    // The controller plays [keyboard out, bar in]. The class that moves the bar between two
    // places also calls the stock way out, and must stay as it is.
    var controllerType: String? = null
    context.classDefForEach { cls ->
        if (controllerType == null && cls.type != factories.type &&
            cls.methods.any { it.calls(factories.type, factories.enter) && sequentialCallIndex(it) >= 0 } &&
            cls.methods.none { method ->
                method.instructionList().any { insn ->
                    val ref = insn.methodRef()
                    ref?.definingClass == factories.type && ref.returnType == ANIMATOR_TYPE &&
                        ref.name != factories.enter
                }
            }
        ) {
            controllerType = cls.type
        }
    }

    val utils = context.mutableClassDefBy(factories.type)
    for ((name, helper) in listOf(factories.enter to "enter", factories.exit to "exit")) {
        installFactoryHook(utils.methods.single { it.name == name && it.isBarAnimationFactory() }, helper)
    }
    controllerType?.let { type ->
        context.mutableClassDefBy(type).methods
            .filter { it.calls(factories.type, factories.enter) && sequentialCallIndex(it) >= 0 }
            .forEach { installOverlapHook(it, "playMinimize") }
    }

    // The way back plays [bar out, keyboard in] in another class.
    val expandTypes = mutableListOf<String>()
    context.classDefForEach { cls ->
        if (cls.type != factories.type && cls.type != controllerType && cls.methods.any {
                it.calls(factories.type, factories.exit) && sequentialCallIndex(it) >= 0
            }
        ) {
            expandTypes += cls.type
        }
    }
    expandTypes.forEach { type ->
        context.mutableClassDefBy(type).methods
            .filter { it.calls(factories.type, factories.exit) && sequentialCallIndex(it) >= 0 }
            .forEach { installOverlapHook(it, "playExpand") }
    }
    return true
}

internal fun installFactoryHook(method: MutableMethod, helper: String) {
    method.addInstructionsWithLabels(
        0,
        """
        invoke-static/range {p0 .. p1}, $MINIMIZE_MOTION_TYPE->$helper(Landroid/view/View;Z)$ANIMATOR_TYPE
        move-result-object v0
        if-eqz v0, :rambler_stock_motion
        return-object v0
        """.trimIndent(),
        ExternalLabel("rambler_stock_motion", method.implementation!!.instructions.first()),
    )
}

private fun sequentialCallIndex(method: Method): Int {
    val calls = method.instructionList().withIndex().filter { (_, insn) ->
        val ref = insn.methodRef()
        insn.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == "Landroid/animation/AnimatorSet;" &&
            ref.name == "playSequentially" &&
            ref.parameterTypes.map { it.toString() } == listOf("[$ANIMATOR_TYPE")
    }
    return calls.singleOrNull()?.index ?: -1
}

internal fun installOverlapHook(method: MutableMethod, helper: String) {
    val index = sequentialCallIndex(method)
    val call = method.instructionList()[index] as FiveRegisterInstruction
    method.replaceInstruction(
        index,
        "invoke-static {v${call.registerC}, v${call.registerD}}, " +
            "$MINIMIZE_MOTION_TYPE->$helper(Landroid/animation/AnimatorSet;[$ANIMATOR_TYPE)V",
    )
}
