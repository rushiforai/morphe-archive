package com.akshaykadam.pixelboard.patches.gboard.features.keyboard

import com.akshaykadam.pixelboard.patches.gboard.shared.GboardMethodTarget
import com.akshaykadam.pixelboard.patches.gboard.shared.addHelperMethodIfMissing
import com.akshaykadam.pixelboard.patches.gboard.shared.findMutableMethodOrNull
import com.akshaykadam.pixelboard.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import com.akshaykadam.pixelboard.patches.gboard.shared.isFieldReference
import com.akshaykadam.pixelboard.patches.gboard.shared.isMethodReference
import com.akshaykadam.pixelboard.patches.gboard.shared.isOpcode
import com.akshaykadam.pixelboard.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import com.akshaykadam.pixelboard.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import com.akshaykadam.pixelboard.patches.gboard.shared.runtimeabi.RuntimeCallId
import com.akshaykadam.pixelboard.patches.shared.BytecodePatchContext
import com.akshaykadam.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.akshaykadam.pixelboard.patches.shared.ExternalLabel
import com.akshaykadam.pixelboard.patches.shared.MutableMethod
import com.akshaykadam.pixelboard.patches.shared.addInstructions
import com.akshaykadam.pixelboard.patches.shared.addInstructionsWithLabels
import com.akshaykadam.pixelboard.patches.shared.bytecodePatch
import java.lang.reflect.Modifier

private const val LATIN_IME = "Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;"
private const val ABSTRACT_IME = "Lcom/google/android/libraries/inputmethod/ime/AbstractIme;"
private const val IME_DEF = "Lcom/google/android/libraries/inputmethod/metadata/ImeDef;"
private const val SOFT_KEY_DEF = "Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;"
private const val SOFT_KEY_VIEW = "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;"
private const val ACTION_DEF = "Lcom/google/android/libraries/inputmethod/metadata/ActionDef;"

private const val VIXA_ACTIVATE_HELPER = "vixaOnActivate"
private const val VIXA_KEY_HELPER = "vixaOnKeyEvent"

private data class VixaInputTarget(
    val eventClass: String,
    val keyDataClass: String,
    val keyCodeField: String,
    val keyDataValueField: String,
    val eventActionField: String,
    val eventSoftKeyField: String,
    val eventKeyDataGetter: String,
    val delegateField: String,
    val handleMethod: GboardMethodTarget,
    val activateMethod: GboardMethodTarget,
    val showPopupMethod: GboardMethodTarget,
    val longPressRunnableMethod: GboardMethodTarget,
    val qmfHandleActionMethod: GboardMethodTarget,
    val qmfScheduleLongPressMethod: GboardMethodTarget,
    val popupActionDefField: String,
    val popupSoftKeyGetter: String,
)

private val VIXA_INPUT_TARGET_1883 = VixaInputTarget(
    eventClass = "Lojj;",
    keyDataClass = "Lqey;",
    keyCodeField = "Lqey;->c:I",
    keyDataValueField = "Lqey;->e:Ljava/lang/Object;",
    eventActionField = "Lojj;->a:Lqdz;",
    eventSoftKeyField = "Lojj;->c:$SOFT_KEY_DEF",
    eventKeyDataGetter = "Lojj;->g()Lqey;",
    delegateField = "$ABSTRACT_IME->G:Lpac;",
    handleMethod = GboardMethodTarget(LATIN_IME, "p", listOf("Lojj;"), "Z"),
    activateMethod = GboardMethodTarget(
        LATIN_IME,
        "fK",
        listOf("Landroid/view/inputmethod/EditorInfo;", "Z", "Lqge;"),
        "V",
    ),
    showPopupMethod = GboardMethodTarget("Lqmf;", "F", listOf("J"), "V"),
    longPressRunnableMethod = GboardMethodTarget("Lpyg;", "run", emptyList(), "V"),
    qmfHandleActionMethod = GboardMethodTarget(
        "Lqmf;",
        "o",
        listOf(ACTION_DEF, "Z", "Z", "Z", "J", "I"),
        "V",
    ),
    qmfScheduleLongPressMethod = GboardMethodTarget("Lqmf;", "B", emptyList(), "V"),
    popupActionDefField = "Lqmf;->o:$ACTION_DEF",
    popupSoftKeyGetter = "Lqmf;->n()$SOFT_KEY_DEF",
)

internal val vixaKeyboardInputPatch = bytecodePatch(
    description = "Wire Vixa Keyboard long-press V auto-paste, offline Smart Shortcuts, and active language tracking for Bangla/Avro voice routing.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        val target = VIXA_INPUT_TARGET_1883
        val handleMethod = findMutableMethodOrNull(target.handleMethod) ?: return@execute
        val activateMethod = findMutableMethodOrNull(target.activateMethod)
        val showPopupMethod = findMutableMethodOrNull(target.showPopupMethod)
        val longPressRunnable = findMutableMethodOrNull(target.longPressRunnableMethod)
        val qmfHandleAction = findMutableMethodOrNull(target.qmfHandleActionMethod)
        val qmfScheduleLongPress = findMutableMethodOrNull(target.qmfScheduleLongPressMethod)

        installActivateHelper(target)
        installKeyEventHelper(target)

        activateMethod?.let { method ->
            val helperRef = "$LATIN_IME->$VIXA_ACTIVATE_HELPER()V"
            val instructions = method.implementation?.instructions
            if (instructions != null && instructions.none { it.isMethodReference(helperRef) }) {
                method.addInstructions(0, "invoke-direct/range {p0 .. p0}, $helperRef")
            }
        }

        val keyHelperRef = "$LATIN_IME->$VIXA_KEY_HELPER(${target.eventClass})Z"
        val handleInstructions = handleMethod.implementation?.instructions
        if (handleInstructions != null && handleInstructions.none { it.isMethodReference(keyHelperRef) }) {
            handleMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-direct/range {p0 .. p1}, $keyHelperRef
                    move-result v0
                    if-eqz v0, :vixa_continue_handle
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
                ExternalLabel("vixa_continue_handle", handleInstructions.first()),
            )
        }

        showPopupMethod?.patchLongPressVPopup(target)
        qmfHandleAction?.patchLongPressActionGate()
        qmfScheduleLongPress?.patchLongPressDelayFallback()
        longPressRunnable?.patchLongPressTimerRunnable(target)
    }
}

private fun BytecodePatchContext.installActivateHelper(target: VixaInputTarget) {
    val rememberBridge = RuntimeCallId.VIXA_IME_BRIDGE_REMEMBER
    val rememberLang = RuntimeCallId.RAMBLER_RUNTIME_REMEMBER_ACTIVE_LANGUAGE_TAG
    addHelperMethodIfMissing(
        classType = LATIN_IME,
        name = VIXA_ACTIVATE_HELPER,
        parameterTypes = emptyList(),
        returnType = "V",
        accessFlags = Modifier.PRIVATE or Modifier.FINAL,
        registerCount = 3,
        body = """
            iget-object v0, p0, $ABSTRACT_IME->E:Landroid/content/Context;
            iget-object v1, p0, ${target.delegateField}
            ${RuntimeCallEmitter.invoke(rememberBridge, "v0, v1")}
            iget-object v0, p0, $ABSTRACT_IME->H:$IME_DEF
            if-eqz v0, :skip_lang
            iget-object v0, v0, $IME_DEF->A:Lskw;
            ${RuntimeCallEmitter.invoke(rememberLang, "v0")}
            :skip_lang
            return-void
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.installKeyEventHelper(target: VixaInputTarget) {
    val longPressCall = RuntimeCallId.VIXA_QUICK_PASTE_HANDLE_LONG_PRESS
    val shortcutsCall = RuntimeCallId.VIXA_SMART_SHORTCUTS_HANDLE_KEY
    val rememberLang = RuntimeCallId.RAMBLER_RUNTIME_REMEMBER_ACTIVE_LANGUAGE_TAG
    addHelperMethodIfMissing(
        classType = LATIN_IME,
        name = VIXA_KEY_HELPER,
        parameterTypes = listOf(target.eventClass),
        returnType = "Z",
        accessFlags = Modifier.PRIVATE or Modifier.FINAL,
        registerCount = 10,
        body = """
            iget-object v7, p0, $ABSTRACT_IME->H:$IME_DEF
            if-eqz v7, :skip_lang
            iget-object v7, v7, $IME_DEF->A:Lskw;
            ${RuntimeCallEmitter.invoke(rememberLang, "v7")}
            :skip_lang
            iget-object v0, p0, $ABSTRACT_IME->E:Landroid/content/Context;
            iget-object v1, p0, ${target.delegateField}
            iget-object v2, p1, ${target.eventActionField}
            iget-object v3, p1, ${target.eventSoftKeyField}
            invoke-virtual {p1}, ${target.eventKeyDataGetter}
            move-result-object v7
            const/4 v4, 0x0
            const/4 v5, 0x0
            if-eqz v7, :no_keydata
            iget v4, v7, ${target.keyCodeField}
            iget-object v5, v7, ${target.keyDataValueField}
            :no_keydata
            ${RuntimeCallEmitter.invoke(longPressCall, "v0 .. v5")}
            move-result v6
            if-eqz v6, :check_shortcuts
            const/4 v0, 0x1
            return v0
            :check_shortcuts
            iget-object v7, p0, $ABSTRACT_IME->J:Landroid/view/inputmethod/EditorInfo;
            const/4 v6, 0x0
            if-eqz v7, :no_editor
            iget v6, v7, Landroid/view/inputmethod/EditorInfo;->inputType:I
            :no_editor
            move-object v7, v1
            move v1, v4
            move-object v3, v5
            move v4, v6
            move-object v5, v7
            ${RuntimeCallEmitter.invoke(shortcutsCall, "v0 .. v5")}
            move-result v0
            return v0
        """.trimIndent(),
    )
}

private fun MutableMethod.patchLongPressVPopup(target: VixaInputTarget) {
    val call = RuntimeCallId.VIXA_QUICK_PASTE_HANDLE_SHOW_POPUP
    val callRef = RuntimeAbiCatalog.abi(call).reference
    val instructions = implementation?.instructions ?: return
    if (instructions.any { it.isMethodReference(callRef) }) return

    val actionValidRef = "$ACTION_DEF->d()Z"
    val isValidIndex = instructions.indexOfFirst { it.isMethodReference(actionValidRef) }
    if (isValidIndex < 0) return

    val branchIndex = (isValidIndex + 1 until instructions.size)
        .take(3)
        .firstOrNull { idx -> instructions[idx].isOpcode("IF_EQZ") }
        ?: return

    val endTraceIndex = instructions.indices.firstOrNull { idx ->
        instructions[idx].isMethodReference("Landroid/os/Trace;->endSection()V") &&
            idx > branchIndex
    } ?: return

    // In qmf.F, v0 is this (Lqmf;); v3, v4, and v5 are dead immediately after ActionDef.d()Z.
    addInstructionsWithLabels(
        branchIndex + 1,
        """
            invoke-virtual {v0}, ${target.popupSoftKeyGetter}
            move-result-object v3
            iget-object v4, v0, ${target.popupActionDefField}
            const/4 v5, 0x0
            ${RuntimeCallEmitter.invoke(call, "v3, v4, v5")}
            move-result v3
            if-nez v3, :vixa_suppress_v_popup
        """.trimIndent(),
        ExternalLabel("vixa_suppress_v_popup", instructions[endTraceIndex]),
    )
}

private fun MutableMethod.patchLongPressActionGate() {
    val call = RuntimeCallId.VIXA_QUICK_PASTE_SHOULD_FORCE_LONG_PRESS_FOR_V
    val callRef = RuntimeAbiCatalog.abi(call).reference
    val instructions = implementation?.instructions ?: return
    if (instructions.any { it.isMethodReference(callRef) }) return

    val agRef = "Lqmf;->ag($ACTION_DEF)Z"
    val agIndex = instructions.indexOfFirst { it.isMethodReference(agRef) }
    if (agIndex < 0) return

    val branchIndex = (agIndex + 1 until instructions.size)
        .take(3)
        .firstOrNull { idx -> instructions[idx].isOpcode("IF_EQZ") }
        ?: return

    // At 335dd2 in qmf.o (18.8.3): v0 is this (Lqmf;), v1 is ActionDef, v2 is boolean from ag(v1).
    addInstructionsWithLabels(
        branchIndex,
        """
            if-nez v2, :vixa_do_lp_gate
            ${RuntimeCallEmitter.invoke(call, "v0, v1")}
            move-result v2
        """.trimIndent(),
        ExternalLabel("vixa_do_lp_gate", instructions[branchIndex]),
    )
}

private fun MutableMethod.patchLongPressDelayFallback() {
    val call = RuntimeCallId.VIXA_QUICK_PASTE_RESOLVE_LONG_PRESS_DELAY_FOR_V
    val callRef = RuntimeAbiCatalog.abi(call).reference
    val instructions = implementation?.instructions ?: return
    if (instructions.any { it.isMethodReference(callRef) }) return

    val delayFieldRef = "$SOFT_KEY_DEF->o:I"
    val delayReadIndex = instructions.indexOfFirst { it.isFieldReference(delayFieldRef) }
    if (delayReadIndex < 0) return

    val branchIndex = (delayReadIndex + 1 until instructions.size)
        .take(4)
        .firstOrNull { idx -> instructions[idx].isOpcode("IF_LTZ") }
        ?: return

    // At 334e34 in qmf.B (18.8.3): v5 is this (Lqmf;), v0 is delay int; v1..v4 are dead.
    // Original instruction is `if-ltz v0, :return`, so skip helper when v0 >= 0 (if-gez).
    addInstructionsWithLabels(
        branchIndex,
        """
            if-gez v0, :vixa_keep_lp_delay
            ${RuntimeCallEmitter.invoke(call, "v5, v0")}
            move-result v0
        """.trimIndent(),
        ExternalLabel("vixa_keep_lp_delay", instructions[branchIndex]),
    )
}

private fun MutableMethod.patchLongPressTimerRunnable(target: VixaInputTarget) {
    val call = RuntimeCallId.VIXA_QUICK_PASTE_HANDLE_LONG_PRESS_TIMEOUT
    val callRef = RuntimeAbiCatalog.abi(call).reference
    val instructions = implementation?.instructions ?: return
    if (instructions.any { it.isMethodReference(callRef) }) return

    val getActionRef = "Lqmf;->l(Lqdz;)$ACTION_DEF"
    val longPressFieldRef = "Lqdz;->b:Lqdz;"
    val invokeIndex = instructions.indices.firstOrNull { idx ->
        instructions[idx].isMethodReference(getActionRef) &&
            (maxOf(0, idx - 6) until idx).any { prev ->
                instructions[prev].isFieldReference(longPressFieldRef)
            }
    } ?: return

    // In Lpyg.run (18.8.3), right before qmf.l(Lqdz.b): v0 is Lqdz.b, v1 is Lqmf;
    // v2 is overwritten by move-result-object and v3 is overwritten on both successor paths.
    // qmf.u(0L) immediately dismisses the open v/V key preview bubble.
    addInstructionsWithLabels(
        invokeIndex,
        """
            invoke-virtual {v1}, ${target.popupSoftKeyGetter}
            move-result-object v2
            iget-object v3, v1, Lqmf;->n:$SOFT_KEY_VIEW
            ${RuntimeCallEmitter.invoke(call, "v2, v3")}
            move-result v2
            if-eqz v2, :vixa_not_lp_paste
            const-wide/16 v2, 0x0
            invoke-virtual {v1, v2, v3}, Lqmf;->u(J)V
            invoke-virtual {v1}, Lqmf;->z()V
            invoke-virtual {v1}, Lqmf;->r()V
            invoke-virtual {v1}, Lqmf;->q()V
            invoke-virtual {v1}, Lqmf;->p()V
            const/4 v2, 0x0
            iput-object v2, v1, Lqmf;->o:$ACTION_DEF
            iput-object v2, v1, Lqmf;->j:Lqdz;
            return-void
        """.trimIndent(),
        ExternalLabel("vixa_not_lp_paste", instructions[invokeIndex]),
    )
}
