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
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object CustomMainTabNewBadgeFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/widget/CustomMainTab;",
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "numnotification"),
        string("N"),
    ),
)

private object CustomMainTabInitDiscoveryDotFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/widget/CustomMainTab;",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
    filters = listOf(
        string("discovery_reddot_tabbar"),
        methodCall(
            definingClass = "Lcom/zing/zalo/zdesign/component/Badge;",
            name = "setIdTracking",
            parameters = listOf("Ljava/lang/String;"),
            returnType = "V",
        ),
    ),
)

private object CustomMainTabBadgeDotFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/widget/CustomMainTab;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "badge_dot"),
    ),
)

@Suppress("unused")
val hideDiscoveryRedDotsPatch = patch(
    name = "Hide Discovery red dots",
    description = "Opt-in toggle in Zaxor Settings to hide Discovery red notification dots and 'N' badges on bottom navigation tabs while keeping numeric unread message counts untouched.",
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
        registerApplied(PatchId.HIDE_DISCOVERY_RED_DOTS)

        // 1. Suppress "N" promotional tab badge setter.
        check(CustomMainTabNewBadgeFingerprint.matchAll(1..1).size == 1)
        val newBadge = CustomMainTabNewBadgeFingerprint.method
        val newBadgeImpl = newBadge.implementation!!
        check(newBadgeImpl.registerCount - 2 >= 1) { "CustomMainTab new-badge setter has no free register" }
        val newBadgeFirst = newBadgeImpl.instructions.first()
        newBadge.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isDiscoveryRedDotsHidden()Z
                move-result v0
                if-eqz v0, :zaxor_hide_n_badge_orig
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_hide_n_badge_orig", newBadgeFirst),
        )

        // 2. Hide Discovery's persistent tabbar Badge right after setIdTracking("discovery_reddot_tabbar").
        check(CustomMainTabInitDiscoveryDotFingerprint.matchAll(1..1).size == 1)
        val initMethod = CustomMainTabInitDiscoveryDotFingerprint.method
        val initInsns = initMethod.implementation!!.instructions.toList()
        val trackIdx = initInsns.indexOfFirst { insn ->
            (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.definingClass == "Lcom/zing/zalo/zdesign/component/Badge;" && ref.name == "setIdTracking"
                } == true
        }
        check(trackIdx > 0) { "Badge.setIdTracking call not found in CustomMainTab.<init>" }
        val badgeReg = when (val trackInsn = initInsns[trackIdx]) {
            is FiveRegisterInstruction -> trackInsn.registerC
            is RegisterRangeInstruction -> trackInsn.startRegister
            else -> error("Unexpected invoke format at CustomMainTab.<init>[$trackIdx]")
        }
        initMethod.addInstruction(
            trackIdx + 1,
            "invoke-static/range {v$badgeReg .. v$badgeReg}, $ZAXOR_EXTRAS->hideDiscoveryBadgeDot(Landroid/view/View;)V",
        )

        // 3. Hide tab badge_dot and return null when enabled so callers (h5.run) cannot re-show it.
        check(CustomMainTabBadgeDotFingerprint.matchAll(1..1).size == 1)
        val badgeDotMethod = CustomMainTabBadgeDotFingerprint.method
        val badgeDotInsns = badgeDotMethod.implementation!!.instructions.toList()
        val lastRetIdx = badgeDotInsns.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        check(lastRetIdx > 0) { "CustomMainTab badge_dot lookup missing return-object" }
        val retReg = (badgeDotInsns[lastRetIdx] as OneRegisterInstruction).registerA
        badgeDotMethod.addInstructions(
            lastRetIdx,
            """
                invoke-static/range {v$retReg .. v$retReg}, $ZAXOR_EXTRAS->hideTabBadgeDotIfEnabled(Landroid/view/View;)Landroid/view/View;
                move-result-object v$retReg
            """.trimIndent(),
        )

        registerHooks(PatchId.HIDE_DISCOVERY_RED_DOTS, newBadge, initMethod, badgeDotMethod)
        attachZaxorSettings("attachHideDiscoveryRedDots")
    }
}
