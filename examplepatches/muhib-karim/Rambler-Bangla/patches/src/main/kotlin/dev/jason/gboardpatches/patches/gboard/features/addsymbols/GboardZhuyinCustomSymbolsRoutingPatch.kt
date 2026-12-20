package dev.jason.gboardpatches.patches.gboard.features.addsymbols

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.*
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*

private const val PROVIDER_RECEIVER_WRAPPER_CLASS = "Lplg;"
private const val METRICS_UTILS_CLASS = "Lihe;"
private const val FOOTER_TAB_CLICK_CONSUMER_CLASS = "Lgyt;"
private const val KEYBOARD_WRAPPER_CLASS = "Lpbw;"
private const val SCROLLABLE_NAVIGATION_VIEW_CLASS = "Lcom/google/android/apps/inputmethod/libs/expression/navbar/ScrollableNavigationView;"

internal val gboardZhuyinCustomSymbolsRoutingPatch = bytecodePatch(description = "調整 add-symbols 的 provider / routing / tab identity 主線。") {
    dependsOn(gboardZhuyinCustomSymbolsExtensionPatch)
    execute {
        findMutableMethodOrThrow(GboardVersionBindings.keyboardExtensionManager).addInstructions(0, RuntimeCallEmitter.invoke(RuntimeCallId.ADD_SYMBOLS_RUNTIME_ENSURE_EXTENSION_PROVIDER_MAPPING, "p0, p1"))
        findMutableMethodOrThrow(GboardVersionBindings.keyboardProviderRequest).addInstructions(0, PROVIDER_REQUEST_DELEGATE)
        findMutableMethodOrThrow(PROVIDER_RECEIVER_WRAPPER_CLASS, "a", "V", listOf("Lqch;", "Lpky;", "Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;")).addInstructions(0, PROVIDER_WRAPPER_TYPE_DELEGATE)
        findMutableMethodOrThrow(PROVIDER_RECEIVER_WRAPPER_CLASS, name = "b", returnType = "Lpky;", parameterTypes = listOf("Lqch;", "Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;")).addInstructions(0, PROVIDER_WRAPPER_TYPE_DELEGATE)
        findMutableMethodOrThrow(PROVIDER_RECEIVER_WRAPPER_CLASS, name = "c", returnType = "Z", parameterTypes = listOf("Lqch;")).addInstructions(0, PROVIDER_WRAPPER_TYPE_DELEGATE)
        findMutableMethodOrThrow(METRICS_UTILS_CLASS, name = "b", returnType = "Lxgs;", parameterTypes = listOf("Lqch;")).addInstructions(0, METRICS_ALIAS_DELEGATE)
        findMutableMethodOrThrow(SCROLLABLE_NAVIGATION_VIEW_CLASS, "a", "V", listOf("Landroid/view/inputmethod/EditorInfo;", "Lqch;", "Z", "Ljava/util/function/Consumer;", "Landroid/os/Parcelable;", "Ljava/util/function/Supplier;", "Ljava/util/function/Supplier;")).addInstructions(0, NAVIGATION_IDENTITY_DELEGATE)
        val consumerClass = mutableClass(FOOTER_TAB_CLICK_CONSUMER_CLASS)
        val accept = findMutableMethodOrThrow(FOOTER_TAB_CLICK_CONSUMER_CLASS, "accept", "V", listOf("Ljava/lang/Object;"))
        val insns = accept.implementation?.instructions.orEmpty()
        val shape = FooterTabClickConsumerShape(
            consumerClass.fields.count { it.type == SCROLLABLE_NAVIGATION_VIEW_CLASS },
            insns.any { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.let { f -> f.definingClass == FOOTER_TAB_CLICK_CONSUMER_CLASS && f.type == SCROLLABLE_NAVIGATION_VIEW_CLASS } == true },
            insns.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == SCROLLABLE_NAVIGATION_VIEW_CLASS },
        )
        check(isValidFooterTabClickConsumerShape(shape)) { "Footer tab click consumer drifted: $shape" }
        accept.addInstructions(0, RuntimeCallEmitter.invoke(RuntimeCallId.ADD_SYMBOLS_RUNTIME_ON_EXPRESSION_CORPUS_FOOTER_TAB_CLICK, "p0, p1"))
        findMutableMethodOrThrow(KEYBOARD_WRAPPER_CLASS, "a", "V", listOf("Lpky;", "Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;", "Lqch;"))
            .addInstructions(0, RuntimeCallEmitter.invoke(RuntimeCallId.ADD_SYMBOLS_RUNTIME_ON_KEYBOARD_READY, "p0 .. p3"))
    }
}

private val PROVIDER_REQUEST_DELEGATE by lazy {
    "move-object v2, p4\n${RuntimeCallEmitter.invoke(RuntimeCallId.ADD_SYMBOLS_RUNTIME_REWRITE_PROVIDER_REQUEST_TYPE, "p4")}\nmove-result-object p4\n" +
        "check-cast p4, ${GboardVersionBindings.keyboardDefinitionType.descriptor}\n" +
        "${RuntimeCallEmitter.invoke(RuntimeCallId.ADD_SYMBOLS_RUNTIME_BRIDGE_PROVIDER_RECEIVER, "p0, v2, p7")}\nmove-result-object p7\n" +
        "check-cast p7, ${GboardVersionBindings.keyboardCompletionCallbackType.descriptor}"
}
private val PROVIDER_WRAPPER_TYPE_DELEGATE = "${RuntimeCallEmitter.invoke(RuntimeCallId.ADD_SYMBOLS_RUNTIME_REWRITE_PROVIDER_WRAPPER_KEYBOARD_TYPE, "p1")}\nmove-result-object p1\ncheck-cast p1, Lqch;"
private val METRICS_ALIAS_DELEGATE = "${RuntimeCallEmitter.invoke(RuntimeCallId.ADD_SYMBOLS_RUNTIME_REWRITE_METRICS_KEYBOARD_TYPE, "p0")}\nmove-result-object p0\ncheck-cast p0, Lqch;"
private val NAVIGATION_IDENTITY_DELEGATE = "${RuntimeCallEmitter.invoke(RuntimeCallId.ADD_SYMBOLS_RUNTIME_REWRITE_NAVIGATION_KEYBOARD_TYPE, "p2")}\nmove-result-object p2\ncheck-cast p2, Lqch;"

internal data class FooterTabClickConsumerShape(val scrollableNavigationFieldCount: Int, val acceptReadsScrollableNavigationField: Boolean, val acceptCallsScrollableNavigationView: Boolean)
internal fun isValidFooterTabClickConsumerShape(shape: FooterTabClickConsumerShape) =
    shape.scrollableNavigationFieldCount == 1 && shape.acceptReadsScrollableNavigationField && shape.acceptCallsScrollableNavigationView
