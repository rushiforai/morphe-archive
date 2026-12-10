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
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private object AboutViewCreateFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/settings/AboutView;",
    returnType = "Landroid/view/View;",
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "about_view"),
        fieldAccess(opcode = Opcode.SGET, name = "sv_all_dev_tools"),
    ),
)

@Suppress("unused")
val restoreDevToolsMenuPatch = patch(
    name = "Restore Dev Tools menu",
    description = "Opt-in toggle in Zaxor Settings (Debugging) that unhides and wires functional Dev Tools inside Settings > About Zalo.",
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

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.RESTORE_DEV_TOOLS_MENU)
        check(AboutViewCreateFingerprint.matchAll(1..1).size == 1)
        val method = AboutViewCreateFingerprint.method
        val impl = method.implementation!!
        val insns = impl.instructions.toList()
        val paramSlots = 1 + method.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
        val localCount = impl.registerCount - paramSlots
        check(localCount >= 2) { "AboutView view creator lacks 2 local registers" }
        // Target ONLY the inflated-view return (preceded by check-cast), skipping the null-return error path.
        val returnSite = insns.withIndex().single { (idx, insn) ->
            insn.opcode == Opcode.RETURN_OBJECT &&
                idx > 0 && insns[idx - 1].opcode == Opcode.CHECK_CAST
        }
        val retReg = (returnSite.value as OneRegisterInstruction).registerA
        check(retReg < 16) { "Expected low return register v$retReg in AboutView" }
        val selfCopyReg = if (retReg == 0) 1 else 0
        method.addInstructions(
            returnSite.index,
            """
                move-object/from16 v$selfCopyReg, p0
                invoke-static {v$selfCopyReg, v$retReg}, $ZAXOR_EXTRAS->applyDevToolsMenu(Ljava/lang/Object;Landroid/view/View;)V
            """.trimIndent(),
        )
        registerHooks(PatchId.RESTORE_DEV_TOOLS_MENU, method)
        attachZaxorSettings("attachRestoreDevToolsMenu")
    }
}
