/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/MinimalMediaButtonsPatch.kt
// Kotlin / Morphe Patcher 2.x / Clean-room opt-in hiding of quick-forward/share & quick-heart bubble icons

package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal val minimalMediaButtonsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.HIDE_QUICK_MEDIA_BUTTONS)

        val chatRow = mutableClassDefBy(ZALO_CHAT_ROW)

        // 1. Structurally discover ChatRow's forward-button visibility field (j2) from
        //    ChatRow.getJsonAutomationTestDefault() ("btn_forward"), then resolve its ()Z getter (R0).
        val autoTest = chatRow.methods.single {
            it.name == "getJsonAutomationTestDefault" && it.parameterTypes.isEmpty()
        }
        val autoInsns = checkNotNull(autoTest.implementation).instructions.toList()
        val fwdStrIdx = autoInsns.indexOfFirst { ins ->
            ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "btn_forward"
        }
        check(fwdStrIdx > 0) { "MinimalMediaButtons: 'btn_forward' marker not found in ChatRow" }
        val forwardFlagField = (fwdStrIdx - 1 downTo maxOf(0, fwdStrIdx - 12)).firstNotNullOfOrNull { idx ->
            val ins = autoInsns[idx]
            if (ins.opcode != Opcode.IGET_BOOLEAN) return@firstNotNullOfOrNull null
            ((ins as ReferenceInstruction).reference as? FieldReference)?.takeIf {
                it.definingClass == ZALO_CHAT_ROW && it.type == "Z"
            }?.name
        } ?: error("MinimalMediaButtons: forward-button boolean field not found before 'btn_forward'")

        val forwardGetter = chatRow.methods.single { m ->
            if (m.returnType != "Z" || m.parameterTypes.isNotEmpty()) return@single false
            val insns = m.implementation?.instructions?.toList() ?: return@single false
            val callsBubbleStyle = insns.any { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.definingClass == ZALO_CHAT_ROW && ref.name == "getBubbleStyle"
            }
            val readsFlag = insns.any { ins ->
                ins.opcode == Opcode.IGET_BOOLEAN &&
                    ((ins as ReferenceInstruction).reference as? FieldReference)?.let {
                        it.definingClass == ZALO_CHAT_ROW && it.name == forwardFlagField
                    } == true
            }
            callsBubbleStyle && readsFlag
        }
        check(forwardGetter.implementation!!.registerCount >= 2 &&
            ZaloPolicyKernel.isV0UnusedBeforeFirstWrite(forwardGetter)) {
            "MinimalMediaButtons: ${forwardGetter.definingClass}->${forwardGetter.name} cannot safely use v0"
        }
        val fwdFirst = forwardGetter.implementation!!.instructions.first()
        forwardGetter.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $MINIMAL_MEDIA_BUTTONS->isHidden()Z
                move-result v0
                if-eqz v0, :zaxor_allow_quick_forward
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_allow_quick_forward", fwdFirst),
        )

        // 2. Also guard unobfuscated ChatRow.setForceHiddenForwardBtn(Z)V so enabling hide keeps it forced.
        val forceHiddenSetter = chatRow.methods.single {
            it.name == "setForceHiddenForwardBtn" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Z")
        }
        forceHiddenSetter.addInstructions(
            0,
            """
                invoke-static {p1}, $MINIMAL_MEDIA_BUTTONS->resolveForceHidden(Z)Z
                move-result p1
            """.trimIndent(),
        )

        // 3. Guard ChatRow quick-heart eligibility predicate alongside ReactionControlsPatch.
        val quickHeart = ZaloReactionAndComposerAnchor.resolveChatRowQuickHeartMethod()
        val qhFirst = checkNotNull(quickHeart.implementation).instructions.first()
        quickHeart.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $MINIMAL_MEDIA_BUTTONS->isHidden()Z
                move-result v0
                if-eqz v0, :zaxor_allow_quick_heart_minimal
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_allow_quick_heart_minimal", qhFirst),
        )

        registerHooks(PatchId.HIDE_QUICK_MEDIA_BUTTONS, forwardGetter, forceHiddenSetter, quickHeart)
        attachZaxorSettings("attachHideQuickMediaButtons")
    }
}
