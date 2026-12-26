/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private object ChatScreenCreateViewFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/ChatView;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
    returnType = "Landroid/view/View;",
)

private object SearchGlobalCreateViewFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/searchglobal/SearchGlobalView;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
    returnType = "Landroid/view/View;",
)

private object SearchGlobalV3CreateViewFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/globalsearch/view/GlobalSearchViewV3;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
    returnType = "Landroid/view/View;",
)

internal val chatScreenGlassPatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)

    dependsOn(liquidGlassNavigationBarPatch, chatBubbleRendererPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.CHAT_SCREEN_GLASS)

        val bubbleGlass = mutableClassDefBy(CHAT_BUBBLE_GLASS)
        val bubbleDefault = bubbleGlass.methods.single {
            it.name == "defaultEnabled" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }
        check(bubbleDefault.implementation!!.instructions.first().opcode == Opcode.CONST_4)
        bubbleDefault.replaceInstruction(0, "const/4 v0, 0x1")

        val hooked = insertChatGlassViewReturnHooks()
        registerHooks(PatchId.CHAT_SCREEN_GLASS, ChatRowBubbleDrawFingerprint.method, *hooked.toTypedArray())
        attachZaxorSettings("attachChatScreenGlass")
    }
}

/** Installs only view-return hooks, without installing any prerequisite patch. */
internal fun insertChatGlassViewReturnHooks(): List<app.morphe.patcher.util.proxy.mutableTypes.MutableMethod> {
    val targets = listOf(
        ChatScreenCreateViewFingerprint to "attachChat",
        SearchGlobalCreateViewFingerprint to "attachSearch",
        SearchGlobalV3CreateViewFingerprint to "attachSearch",
    )
    return targets.map { (fp, methodName) ->
        check(fp.matchAll(1..1).size == 1)
        val m = fp.method
        val code = checkNotNull(m.implementation).instructions.toList()
        val exits = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }
        check(exits.isNotEmpty()) { "No return-object in ${m.definingClass}->${m.name}" }
        for (idx in exits.asReversed()) {
            val rootReg = (code[idx] as OneRegisterInstruction).registerA
            m.replaceInstruction(
                idx,
                "invoke-static/range {v$rootReg .. v$rootReg}, $CHAT_SCREEN_GLASS->$methodName(Landroid/view/View;)V",
            )
            m.addInstructions(idx + 1, "return-object v$rootReg")
        }
        m
    }
}
