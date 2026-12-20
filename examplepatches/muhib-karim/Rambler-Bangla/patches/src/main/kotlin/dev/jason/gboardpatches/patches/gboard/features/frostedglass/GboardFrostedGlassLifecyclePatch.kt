package dev.jason.gboardpatches.patches.gboard.features.frostedglass

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.*
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val FROSTED_CONFIGURE_DESCRIPTOR = "Lphr;->onConfigureWindow(Landroid/view/Window;ZZ)V"
private val FROSTED_CONFIGURE_RUNTIME_DESCRIPTOR = RuntimeAbiCatalog.abi(RuntimeCallId.FROSTED_GLASS_RUNTIME_AFTER_CONFIGURE_WINDOW).reference

internal val gboardFrostedGlassLifecyclePatch = bytecodePatch(description = "在 Gboard IME Window lifecycle 加入 Frosted Glass runtime delegate。") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch)
    execute {
        val onConfigureWindow = GboardVersionBindings.frostedConfigure
        val modelType = GboardVersionBindings.frostedNavParamsConstructor.ownerDescriptor
        findMutableMethodOrThrow(GboardVersionBindings.frostedShown).addInstructions(0, RuntimeCallEmitter.invoke(RuntimeCallId.FROSTED_GLASS_RUNTIME_ON_INPUT_VIEW_STARTED, "p0 .. p0"))
        findMutableMethodOrThrow(GboardVersionBindings.frostedHidden).applyVoidExitLifecycleDelegate(RuntimeCallId.FROSTED_GLASS_RUNTIME_ON_INPUT_WINDOW_HIDDEN, "p0")
        val configure = findMutableMethodOrThrow(onConfigureWindow); val patched = configure.applyFrostedGlassConfigureDelegate()
        if (patched !== configure) check(mutableClass(onConfigureWindow.ownerDescriptor).methods.let { it.remove(configure) && it.add(patched) }) {
            "Could not replace expanded $FROSTED_CONFIGURE_DESCRIPTOR"
        }
        val nav = GboardVersionBindings.frostedNavApply.resolve(this)
        check(nav.accessFlags and AccessFlags.STATIC.value == 0 && nav.returnType == "V" && nav.parameterTypes == listOf("Landroid/view/Window;", modelType))
        GboardVersionBindings.frostedNavParamsConstructor.resolve(this)
        listOf(GboardVersionBindings.frostedNavColor, GboardVersionBindings.frostedNavDivider, GboardVersionBindings.frostedNavBody, GboardVersionBindings.frostedNavHeader, GboardVersionBindings.frostedNavLight)
            .forEach { it.resolve(this).also { f -> check(f.accessFlags and AccessFlags.FINAL.value != 0 && f.accessFlags and AccessFlags.STATIC.value == 0) } }
        nav.applySeamlessNavBarDelegates(modelType)
    }
}

/** Replaces the applied model at entry and lets the runtime re-style the Window at exit. */
internal fun MutableMethod.applySeamlessNavBarDelegates(modelType: String = GboardVersionBindings.frostedNavParamsConstructor.ownerDescriptor) {
    val impl = implementation ?: error("Navigation method has no implementation"); val insns = impl.instructions.toList()
    if (insns.any { it.isMethodReference(RuntimeAbiCatalog.abi(RuntimeCallId.FROSTED_GLASS_RUNTIME_ON_APPLY_NAV_BAR_ENTRY).reference) }) return
    val modelReg = impl.registerCount - 1
    check(insns.any { it.opcode == Opcode.RETURN_VOID }) { "Navigation method has no void exit" }
    check(insns.none { it is OneRegisterInstruction && it.opcode.setsRegister() && (it.registerA == modelReg || it.opcode.setsWideRegister() && it.registerA + 1 == modelReg) }) {
        "Navigation model register is overwritten; exit delegate would receive an invalid model"
    }
    addInstructions(0, "${RuntimeCallEmitter.invoke(RuntimeCallId.FROSTED_GLASS_RUNTIME_ON_APPLY_NAV_BAR_ENTRY, "p1, p0, p2")}\nmove-result-object p2\ncheck-cast p2, $modelType")
    applyVoidExitLifecycleDelegate(RuntimeCallId.FROSTED_GLASS_RUNTIME_ON_APPLY_NAV_BAR_EXIT, "p2")
}

private fun MutableMethod.applyFrostedGlassConfigureDelegate(): MutableMethod {
    val impl = implementation ?: error("$FROSTED_CONFIGURE_DESCRIPTOR has no implementation")
    if (impl.registerCount == 17) { check(impl.instructions.count { it.isMethodReference(FROSTED_CONFIGURE_RUNTIME_DESCRIPTOR) } == 1); return this }
    check(impl.registerCount == 11) { "Unexpected register count in $FROSTED_CONFIGURE_DESCRIPTOR: ${impl.registerCount}" }
    return expandRegisterCount(17).also { expanded ->
        expanded.addInstructions(0, "move-object/from16 v7, p0\nmove-object/from16 v8, p1\nmove/from16 v9, p2\nmove/from16 v10, p3\nmove/from16 v11, p2\nmove/from16 v12, p3")
        val layoutCalls = expanded.methodCallIndices("Landroid/view/Window;", "setLayout", "V", listOf("I", "I"))
        check(layoutCalls.size == 1) { "Expected exactly one Window.setLayout in $FROSTED_CONFIGURE_DESCRIPTOR" }
        expanded.addInstructions(layoutCalls.single() + 1, RuntimeCallEmitter.invoke(RuntimeCallId.FROSTED_GLASS_RUNTIME_AFTER_CONFIGURE_WINDOW, "p1, v11, v12"))
    }
}
