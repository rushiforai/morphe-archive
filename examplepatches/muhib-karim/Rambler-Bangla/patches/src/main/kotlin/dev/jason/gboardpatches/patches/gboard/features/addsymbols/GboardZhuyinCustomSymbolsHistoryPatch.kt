package dev.jason.gboardpatches.patches.gboard.features.addsymbols

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.*
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*

private const val EMOTICON_ITEM_CLICK_CONSUMER_CLASS = "Ljhc;"
private const val EMOTICON_HISTORY_MANAGER_CLASS = "Lgqt;"
private const val EMOTICON_KEYBOARD_CLASS = "Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;"
private const val EMOTICON_HISTORY_FIELD = "b"

internal val gboardZhuyinCustomSymbolsHistoryPatch = bytecodePatch(description = "調整 add-symbols 的 recent/history namespace 隔離。") {
    dependsOn(gboardZhuyinCustomSymbolsExtensionPatch)
    execute { findMutableMethodOrThrow(EMOTICON_ITEM_CLICK_CONSUMER_CLASS, "accept", "V", listOf("Ljava/lang/Object;")).applyZhuyinCustomSymbolsHistoryDelegate() }
}

internal fun MutableMethod.applyZhuyinCustomSymbolsHistoryDelegate(): MutableMethod {
    val impl = checkNotNull(implementation) { "$EMOTICON_ITEM_CLICK_CONSUMER_CLASS.accept() has no implementation" }
    val insns = impl.instructions
    val writeIndices = insns.indices.filter { i ->
        val mRef = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference
        val fRef = if (i > 0) (insns[i - 1] as? ReferenceInstruction)?.reference as? FieldReference else null
        mRef?.definingClass == EMOTICON_HISTORY_MANAGER_CLASS && mRef.name == "b" &&
            mRef.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") && mRef.returnType == "V" &&
            fRef?.definingClass == EMOTICON_KEYBOARD_CLASS && fRef.name == EMOTICON_HISTORY_FIELD && fRef.type == EMOTICON_HISTORY_MANAGER_CLASS
    }
    check(writeIndices.size == 1) { "Expected one EmoticonKeyboardM2 history write, found ${writeIndices.size}" }
    val writeIndex = writeIndices.single()
    val write = insns[writeIndex] as? FiveRegisterInstruction ?: error("EmoticonKeyboardM2 history write is not a five-register invoke")
    val firstParam = impl.registerCount - 2
    fun regName(reg: Int) = if (reg < firstParam) "v$reg" else "p${reg - firstParam}"
    check(write.registerC != 6 && write.registerD != 6) { "History redirect scratch v6 aliases an input" }
    addInstructionsWithLabels(writeIndex, HISTORY_WRITE_DELEGATE.format(regName(write.registerC), regName(write.registerD)),
        ExternalLabel("jasondev_history_handled", insns[writeIndex + 1]))
    return this
}

private val HISTORY_WRITE_DELEGATE =
    "move-object/from16 v6, p0\n${RuntimeCallEmitter.invoke(RuntimeCallId.ADD_SYMBOLS_RUNTIME_INTERCEPT_HISTORY_WRITE, "v6, %s, %s")}\nmove-result p1\nif-nez p1, :jasondev_history_handled"
