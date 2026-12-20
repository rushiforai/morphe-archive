package dev.jason.gboardpatches.patches.gboard.features.addsymbols

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*

private const val BASE_RECYCLER_ADAPTER_CLASS = "Ljt;"
private const val EMOTICON_RECYCLER_ADAPTER_CLASS = "Ljiu;"

internal val gboardZhuyinCustomSymbolsRecyclerPatch = bytecodePatch(description = "調整 add-symbols 的 custom recycler bind rendering。") {
    dependsOn(gboardZhuyinCustomSymbolsExtensionPatch)
    execute {
        val mutableMethod = findMutableMethodOrThrow(EMOTICON_RECYCLER_ADAPTER_CLASS, "<init>", "V", listOf("Landroid/content/Context;", "Ljjn;", "Ljava/util/function/Consumer;", "I", "I"))
        val returns = mutableMethod.instructionIndices("RETURN_VOID").also { check(it.isNotEmpty()) { "Could not resolve return-void instructions in $EMOTICON_RECYCLER_ADAPTER_CLASS.<init>()" } }
        returns.sortedDescending().forEach { mutableMethod.addInstructions(it, CONSTRUCTOR_DELEGATE) }
        findMutableMethodOrThrow(BASE_RECYCLER_ADAPTER_CLASS, name = "gW", returnType = "I", parameterTypes = listOf("I")).addInstructions(0, VIEW_TYPE_DELEGATE)
        findMutableMethodOrThrow(EMOTICON_RECYCLER_ADAPTER_CLASS, name = "d", returnType = "Lkr;", parameterTypes = listOf("Landroid/view/ViewGroup;", "I")).addInstructions(0, CREATE_VIEW_HOLDER_DELEGATE)
        findMutableMethodOrThrow(EMOTICON_RECYCLER_ADAPTER_CLASS, name = "p", returnType = "V", parameterTypes = listOf("Lkr;", "I")).addInstructions(0, BIND_VIEW_HOLDER_DELEGATE)
    }
}

private val CONSTRUCTOR_DELEGATE = RuntimeCallEmitter.invoke(RuntimeCallId.ADD_SYMBOLS_RUNTIME_ON_EMOTICON_RECYCLER_ADAPTER_CONSTRUCTED, "p0, p3")
private val BIND_VIEW_HOLDER_DELEGATE = "${RuntimeCallEmitter.invoke(RuntimeCallId.ADD_SYMBOLS_RUNTIME_BIND_CUSTOM_VIEW_HOLDER, "p0, p1, p2")}\nmove-result v0\nif-eqz v0, :jasondev_continue\nreturn-void\n:jasondev_continue\nnop"
private val VIEW_TYPE_DELEGATE = "${RuntimeCallEmitter.invoke(RuntimeCallId.ADD_SYMBOLS_RUNTIME_RESOLVE_CUSTOM_VIEW_TYPE, "p0, p1")}\nmove-result p0\nconst/4 p1, -0x1\nif-eq p0, p1, :jasondev_continue\nreturn p0\n:jasondev_continue\nnop"
private val CREATE_VIEW_HOLDER_DELEGATE = "${RuntimeCallEmitter.invoke(RuntimeCallId.ADD_SYMBOLS_RUNTIME_CREATE_CUSTOM_VIEW_HOLDER, "p0, p1, p2")}\nmove-result-object v0\nif-eqz v0, :jasondev_continue\ncheck-cast v0, Lkr;\nreturn-object v0\n:jasondev_continue\nnop"
