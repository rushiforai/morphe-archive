/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.truecaller.patches.declutter

import app.jigar.patches.universal.menuFlagPatch
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.truecaller.patches.shared.Constants.COMPATIBILITY_TRUECALLER
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val TABS = "Lapp/jigar/extension/TruecallerTabs;"

/**
 * The one method that decides which tabs the bottom bar shows (qq6.b in 26.47.6). It takes whether the user is
 * signed in, the Family role and the Calls, Messages and Scam feed badge counts, and returns the tab list. The bar's
 * menu and its saved state are both built from that list. Its parameter list names Truecaller's Family role class,
 * which is not renamed, so the shape identifies it in every release.
 */
private val bottomBarTabs = Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = listOf("Z", "Lcom/truecaller/familyprotect/api/model/Family\$MemberRole;", "I", "I", "I", "Z"),
)

@Suppress("unused")
val hideTabsPatch = bytecodePatch(
    name = "Hide bottom bar tabs (Truecaller)",
    description = "Removes Premium, Assistant, Scam feed, Family and Invite from the bottom bar and can keep the You " +
        "tab. Switches in Jigar Morphe > Tabs.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TRUECALLER)
    dependsOn(menuPatch, menuFlagPatch("app.jigar.menu.tctabs"))

    execute {
        // "Show the You tab": the one no-argument boolean in the tab builder's class that reads a lazy flag and asks
        // a server feature flag (an interface `c()Z`). Its sibling a() reads only the lazy (also an interface call, on
        // kotlin.Lazy), so the pair is told apart by a boolean interface call that is not Lazy's. Answered first by the switch; off, Truecaller's own check runs unchanged.
        val builder = mutableClassDefBy(bottomBarTabs.classDef)
        val youChecks = builder.methods.filter { m ->
            m.returnType == "Z" && m.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.implementation?.instructions?.any { i ->
                    i.opcode == Opcode.INVOKE_INTERFACE &&
                        (i as ReferenceInstruction).reference.toString().let { !it.startsWith("Lkotlin/Lazy;") && it.endsWith(")Z") }
                } == true &&
                m.implementation?.instructions?.any { i ->
                    (i as? ReferenceInstruction)?.reference?.toString()?.startsWith("Lkotlin/Lazy;->getValue") == true
                } == true
        }
        val youCheck = youChecks.singleOrNull()
            ?: throw PatchException("Truecaller: expected one You-tab check, found ${youChecks.size}")
        if (youCheck.implementation!!.registerCount < 2) throw PatchException("Truecaller: You-tab check has no free register")
        youCheck.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $TABS->forceYouTab()Z
                move-result v0
                if-eqz v0, :truecaller
                const/4 v0, 0x1
                return v0
            """,
            ExternalLabel("truecaller", youCheck.getInstruction(0)),
        )

        val method = bottomBarTabs.method
        val returns = method.implementation!!.instructions.withIndex()
            .filter { (_, instruction) -> instruction.opcode == Opcode.RETURN_OBJECT }
            .map { (index, instruction) -> index to (instruction as OneRegisterInstruction).registerA }
        if (returns.isEmpty()) throw PatchException("Truecaller: the bottom bar tab list has no return to hook")

        for ((index, register) in returns.sortedByDescending { it.first }) {
            method.addInstructions(
                index,
                """
                    invoke-static {v$register}, $TABS->filter(Ljava/util/List;)Ljava/util/List;
                    move-result-object v$register
                """,
            )
        }
    }
}
