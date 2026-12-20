package dev.jason.gboardpatches.patches.gboard.features.addsymbols

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import com.android.tools.smali.dexlib2.iface.instruction.*
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*

private const val EMOTICON_KEYBOARD_CLASS = "Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;"
private const val EMOTICON_HEADER_CALLBACK_CLASS = "Lgnv;"
private const val HEADER_VIEW_CLASS = "Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;"
private const val VIEW_UTIL_CLASS = "Ltmk;"

internal val gboardZhuyinCustomSymbolsEmoticonStatePatch = bytecodePatch(description = "調整 add-symbols 的 emoticon host / state isolation / header 主線。") {
    dependsOn(gboardZhuyinCustomSymbolsExtensionPatch)
    execute {
        patchConstructor()

        val eR = findMutableMethodOrThrow(EMOTICON_KEYBOARD_CLASS, name = "eR", returnType = "V", parameterTypes = listOf("Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;", "Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;"))
        val bodyReadyFieldWriteIndex = eR.indexOfFirstFieldAccess(EMOTICON_KEYBOARD_CLASS, name = "q", type = "Landroid/view/ViewGroup;", opcodeName = "IPUT_OBJECT")
        check(bodyReadyFieldWriteIndex >= 0) { "Could not resolve EmoticonKeyboardM2.q assignment in eR()" }
        val erImpl = checkNotNull(eR.implementation) { "EmoticonKeyboardM2.eR() has no implementation" }
        val qInsn = erImpl.instructions[bodyReadyFieldWriteIndex] as? TwoRegisterInstruction ?: error("EmoticonKeyboardM2.q assignment does not expose object register")
        check(qInsn.registerB == erImpl.registerCount - 3) { "EmoticonKeyboardM2.q assignment receiver is not p0" }
        eR.addInstructions(bodyReadyFieldWriteIndex + 1, BODY_READY_DELEGATE)

        findMutableMethodOrThrow(EMOTICON_KEYBOARD_CLASS, name = "l", returnType = "Ljava/lang/String;", parameterTypes = listOf("I")).addInstructions(0, CATEGORY_NAME_LOOKUP_DELEGATE)
        findMutableMethodOrThrow(EMOTICON_KEYBOARD_CLASS, name = "k", returnType = "I", parameterTypes = listOf("Lwns;")).addInstructions(0, SELECTED_INDEX_DELEGATE)
        findMutableMethodOrThrow(EMOTICON_KEYBOARD_CLASS, name = "E", returnType = "V", parameterTypes = listOf("I", "I")).addInstructions(0, CATEGORY_CHANGE_DELEGATE)
        findMutableMethodOrThrow(EMOTICON_KEYBOARD_CLASS, name = "D", returnType = "V", parameterTypes = listOf("Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonRecyclerView;", "Ljava/lang/String;")).addInstructions(0, CATEGORY_BIND_DELEGATE)

        val accept = findMutableMethodOrThrow(EMOTICON_HEADER_CALLBACK_CLASS, name = "accept", returnType = "V", parameterTypes = listOf("Ljava/lang/Object;"))
        val cbIdx = accept.indexOfMethodCallOrThrow(EMOTICON_KEYBOARD_CLASS, "E", "V", listOf("I", "I"))
        val cbImpl = checkNotNull(accept.implementation) { "Emoticon header callback accept() has no implementation" }
        val cbInsn = cbImpl.instructions[cbIdx] as? FiveRegisterInstruction ?: error("EmoticonKeyboardM2.E() call does not expose receiver register")
        val firstParam = cbImpl.registerCount - 2
        val headerReceiverRegister = if (cbInsn.registerC < firstParam) "v${cbInsn.registerC}" else "p${cbInsn.registerC - firstParam}"
        accept.addInstructions(cbIdx + 1, HEADER_CALLBACK_DELEGATE.format(headerReceiverRegister))

        findMutableMethodOrThrow(HEADER_VIEW_CLASS, name = "n", returnType = "V", parameterTypes = listOf("Lgph;")).addInstructions(0, HEADER_START_EDGE_GUARD_DELEGATE)
        findMutableMethodOrThrow(VIEW_UTIL_CLASS, name = "j", returnType = "Landroid/view/View;", parameterTypes = listOf("Landroid/graphics/Matrix;", "Landroid/view/View;", "Landroid/view/View;")).addInstructions(0, VIEW_UTIL_TRANSFORM_GUARD_DELEGATE)
    }
}

context(context: BytecodePatchContext)
private fun patchConstructor() = with(context) {
    val mutableMethod = findMutableMethodOrThrow(EMOTICON_KEYBOARD_CLASS, name = "<init>", returnType = "V", parameterTypes = listOf("Landroid/content/Context;", "Lpkz;", "Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;", "Lcom/google/android/libraries/inputmethod/metadata/ImeDef;", "Lqch;"))
    val returns = mutableMethod.instructionIndices("RETURN_VOID").also { check(it.isNotEmpty()) { "Could not resolve return-void instructions in EmoticonKeyboardM2.<init>()" } }
    returns.sortedDescending().forEach { mutableMethod.addInstructions(it, CONSTRUCTOR_DELEGATE) }
}

private fun guardDelegate(runtimeCall: RuntimeCallId, args: String, returnLine: String = "return-void") =
    "${RuntimeCallEmitter.invoke(runtimeCall, args)}\nmove-result v0\nif-eqz v0, :jasondev_continue\n$returnLine\n:jasondev_continue\nnop"

private val CONSTRUCTOR_DELEGATE = RuntimeCallEmitter.invoke(RuntimeCallId.ADD_SYMBOLS_RUNTIME_ON_EMOTICON_KEYBOARD_CONSTRUCTED, "p0")
private val BODY_READY_DELEGATE = RuntimeCallEmitter.invoke(RuntimeCallId.ADD_SYMBOLS_RUNTIME_ON_EMOTICON_BODY_READY, "p0")
private val CATEGORY_NAME_LOOKUP_DELEGATE =
    "${RuntimeCallEmitter.invoke(RuntimeCallId.ADD_SYMBOLS_RUNTIME_OVERRIDE_CATEGORY_NAME_FROM_INDEX, "p0, p1")}\nmove-result-object v0\nif-eqz v0, :jasondev_continue\nreturn-object v0\n:jasondev_continue\nnop"
private val SELECTED_INDEX_DELEGATE =
    "${RuntimeCallEmitter.invoke(RuntimeCallId.ADD_SYMBOLS_RUNTIME_RESOLVE_SELECTED_CATEGORY_INDEX, "p0, p1")}\nmove-result v0\nconst/4 v1, -0x1\nif-eq v0, v1, :jasondev_continue\nreturn v0\n:jasondev_continue\nnop"
private val CATEGORY_CHANGE_DELEGATE = guardDelegate(RuntimeCallId.ADD_SYMBOLS_RUNTIME_HANDLE_CATEGORY_CHANGE, "p0, p1, p2")
private val CATEGORY_BIND_DELEGATE = guardDelegate(RuntimeCallId.ADD_SYMBOLS_RUNTIME_HANDLE_CATEGORY_BIND, "p0, p1, p2")
private val HEADER_CALLBACK_DELEGATE = RuntimeCallEmitter.invoke(RuntimeCallId.ADD_SYMBOLS_RUNTIME_ON_HEADER_CALLBACK_AFTER, "%s")
private val HEADER_START_EDGE_GUARD_DELEGATE = guardDelegate(RuntimeCallId.ADD_SYMBOLS_RUNTIME_SHOULD_SKIP_HEADER_START_EDGE_UPDATE, "p0")
private val VIEW_UTIL_TRANSFORM_GUARD_DELEGATE = guardDelegate(RuntimeCallId.ADD_SYMBOLS_RUNTIME_SHOULD_SKIP_DETACHED_VIEW_TRANSFORM, "p0, p1, p2", "return-object p1")
