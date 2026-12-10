/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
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

@Suppress("unused")
val chatScreenGlassPatch = patch(
    name = "Chat screen glass",
    description = "Full Liquid Glass & Soft Blur engine for Chat header/composer, Global Search bar, Main top bar, and Glass dialogs plus pulsing Unread Glow halo on dock tabs, while preserving all native buttons.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch, liquidGlassNavigationBarPatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.CHAT_SCREEN_GLASS)

        val targets = listOf(
            ChatScreenCreateViewFingerprint to "attachChat",
            SearchGlobalCreateViewFingerprint to "attachSearch",
            SearchGlobalV3CreateViewFingerprint to "attachSearch",
        )
        val hooked = mutableListOf<app.morphe.patcher.util.proxy.mutableTypes.MutableMethod>()
        for ((fp, methodName) in targets) {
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
            hooked += m
        }

        registerHooks(PatchId.CHAT_SCREEN_GLASS, *hooked.toTypedArray())
        attachZaxorSettings("attachChatScreenGlass")
    }
}
