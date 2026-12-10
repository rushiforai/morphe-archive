package app.template.patches.firefox.misc.quit

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.firefox.shared.concreteMethod
import app.template.patches.firefox.shared.fieldRef
import app.template.patches.firefox.shared.firefoxClass
import app.template.patches.firefox.shared.insns
import app.template.patches.firefox.shared.methodRef
import app.template.patches.firefox.shared.params
import app.template.patches.firefox.shared.smali
import app.template.patches.shared.Constants.COMPATIBILITY_FIREFOX
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val PROVIDER = "Lorg/mozilla/fenix/settings/deletebrowsingdata/QuitMenuItemProvider;"
private const val HOST = "Lorg/mozilla/fenix/components/menu/DefaultMenuHost;"
private const val EVENT = "Lmozilla/components/compose/menu/store/MenuEvent;"
private const val FUNCTION = "Lkotlin/jvm/functions/Function0;"
private const val CONTROLLER = "Lorg/mozilla/fenix/settings/deletebrowsingdata/DefaultDeleteBrowsingDataController;"
private const val CONTINUATION = "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
private const val ARRAYLIST = "Ljava/util/ArrayList;"
private const val HOOK = "Lapp/template/extension/firefoxquit/ExitPanel;"

@Suppress("unused")
val alwaysShowQuitPatch = bytecodePatch(
    name = "Always show Quit",
    description = "Adds an exit panel with persistent choices, Cancel, Quit without deleting and Delete and quit. No browsing data is deleted before confirmation.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FIREFOX)
    extendWith("extensions/firefoxquit.mpe")

    execute {
        val provider = firefoxClass(PROVIDER)
        val constructor = provider.methods.singleOrNull {
            it.name == "<init>" && it.returnType == "V" && it.params().size == 6 &&
                it.params().take(2) == listOf("Ljava/lang/String;", "Z") &&
                it.params()[3] == FUNCTION && it.implementation != null
        } ?: throw PatchException("Firefox Quit provider constructor shape changed")
        val providerImpl = constructor.implementation!!
        val code = constructor.insns()
        val instance = providerImpl.registerCount - 7
        val wipeEnabled = instance + 2
        if (instance !in 0..15 || wipeEnabled !in 0..15)
            throw PatchException("Firefox Quit constructor registers changed")
        val gate = code.indices.singleOrNull { index ->
            val insn = code[index]
            val setup = code.getOrNull(index - 1)
            insn.opcode == Opcode.IF_NE && (insn as TwoRegisterInstruction).registerA == wipeEnabled &&
                setup?.opcode == Opcode.CONST_4 && (setup as OneRegisterInstruction).registerA == insn.registerB &&
                (setup as NarrowLiteralInstruction).narrowLiteral == 1 &&
                code.getOrNull(index + 1)?.methodRef()?.name == "defaultMenuItem"
        } ?: throw PatchException("Firefox Quit display gate missing")

        val handler = concreteMethod(PROVIDER, "onEvent", listOf(EVENT, HOST))
        val handlerImpl = handler.implementation!!
        val body = handler.insns()
        val delegateIndex = body.indices.singleOrNull { index ->
            val hint = body[index].fieldRef()
            body[index].opcode == Opcode.IGET_OBJECT && hint?.definingClass == PROVIDER &&
                hint.name == "quitApplicationDelegate" && hint.type == FUNCTION
        } ?: throw PatchException("Firefox Quit completion delegate missing")
        val delegateField = body[delegateIndex].fieldRef()!!.smali()
        val out = (body[delegateIndex] as TwoRegisterInstruction).registerA
        val handlerThis = handlerImpl.registerCount - 3
        if (handler.returnType != "V" || handlerImpl.registerCount !in 4..16 ||
            out == handlerThis || (body[delegateIndex] as TwoRegisterInstruction).registerB != handlerThis)
            throw PatchException("Firefox Quit event registers changed")

        val controller = concreteMethod(CONTROLLER, "clearBrowsingDataOnQuit", listOf(FUNCTION, CONTINUATION))
        val ctrlImpl = controller.implementation!!
        val ctrl = controller.insns()
        val callback = ctrlImpl.registerCount - 2
        val emptyIndex = ctrl.indices.singleOrNull { index ->
            val insn = ctrl[index]
            val ref = insn.methodRef()
            insn.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == ARRAYLIST &&
                ref.name == "isEmpty" && ref.parameterTypes.isEmpty() && ref.returnType == "Z" &&
                (insn as FiveRegisterInstruction).registerCount == 1
        } ?: throw PatchException("Firefox's native deletion list check changed")
        val list = (ctrl[emptyIndex] as FiveRegisterInstruction).registerC
        if (callback !in 0..15 || list !in 0..15 || callback == list ||
            ctrl.getOrNull(emptyIndex + 1)?.opcode != Opcode.MOVE_RESULT ||
            ctrl.drop(emptyIndex + 1).none { it.methodRef()?.name == "invoke" &&
                it.methodRef()?.definingClass == FUNCTION &&
                (it as? FiveRegisterInstruction)?.registerC == callback })
            throw PatchException("Firefox's native deletion callback registers changed")

        val activity = concreteMethod("Lorg/mozilla/fenix/HomeActivity;", "onCreate", listOf("Landroid/os/Bundle;"))
        activity.requireNoBranchTargetAt(0, "remembering the active Firefox window")
        constructor.requireNoBranchTargetAt(gate, "showing Firefox Quit")
        handler.requireNoBranchTargetAt(0, "showing Firefox exit choices")
        handler.requireNoBranchTargetAt(delegateIndex + 1, "carrying the approved exit selection")

        activity.addInstructionsChecked(0,
            "invoke-static/range {p0 .. p0}, $HOOK->bind(Landroid/app/Activity;)V")
        providerImpl.replaceInstruction(gate, BuilderInstruction10x(Opcode.NOP))
        val ctorReturn = constructor.insns().indices.singleOrNull { constructor.insns()[it].opcode == Opcode.RETURN_VOID }
            ?: throw PatchException("Firefox Quit provider return changed")
        constructor.requireNoBranchTargetAt(ctorReturn, "opening a requested toolbar exit confirmation")
        constructor.addInstructionsChecked(ctorReturn, """
            iget-object v0, p0, $delegateField
            invoke-static {p0, v0}, $HOOK->onToolbarProviderReady(Ljava/lang/Object;$FUNCTION)V
        """)
        ctrlImpl.replaceInstruction(emptyIndex, BuilderInstruction35c(
            Opcode.INVOKE_STATIC, 2, list, callback, 0, 0, 0,
            ImmutableMethodReference(HOOK, "isEmptyWithSelection", listOf(ARRAYLIST, "Ljava/lang/Object;"), "Z"),
        ))
        handler.addInstructionsChecked(delegateIndex + 1, """
            invoke-static {p0, v$out}, $HOOK->decorate(Ljava/lang/Object;$FUNCTION)$FUNCTION
            move-result-object v$out
        """)
        handler.addInstructionsWithLabelsChecked(0, """
            iget-object v0, p0, $delegateField
            invoke-static {p0, p1, p2, v0}, $HOOK->intercept(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;$FUNCTION)Z
            move-result v0
            if-eqz v0, :stock
            return-void
        """, ExternalLabel("stock", handlerImpl.instructions[0]))
    }
}
