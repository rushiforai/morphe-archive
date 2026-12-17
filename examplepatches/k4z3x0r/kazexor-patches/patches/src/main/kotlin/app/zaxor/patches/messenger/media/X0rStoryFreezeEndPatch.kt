/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/media/X0rStoryFreezeEndPatch.kt
// Kotlin / Morphe Patcher 2.7 / Clean-room Story auto-advance hold while keeping manual navigation

package app.zaxor.patches.messenger.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.WAVE7_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val MONTAGE_VIEWER_FRAGMENT =
    "Lcom/facebook/messaging/montage/viewer/MontageViewerFragment;"
private const val MONTAGE_PROGRESS_VIEW =
    "Lcom/facebook/messaging/montage/viewer/progressindicator/MontageProgressIndicatorView;"
private const val ANIMATOR_TYPE = "Landroid/animation/Animator;"
private const val VALUE_ANIMATOR_TYPE = "Landroid/animation/ValueAnimator;"
private const val ANIMATOR_LISTENER_TYPE = "Landroid/animation/Animator\$AnimatorListener;"

@Suppress("unused")
val x0rStoryFreezeEndPatch = bytecodePatch(
    name = "Story freeze at end",
    description = "Holds the current Story on screen when its timer completes instead of auto-advancing to the next person, while preserving manual taps and swipes. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_STORY_FREEZE_END)

        val viewerCls = mutableClassDefByOrNull(MONTAGE_VIEWER_FRAGMENT)
            ?: throw PatchException("X0R Story freeze: missing $MONTAGE_VIEWER_FRAGMENT")

        val autoAdvanceHandlers = viewerCls.methods.filter { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameterTypes.size == 2 &&
                m.parameterTypes[0] == MONTAGE_VIEWER_FRAGMENT &&
                m.parameterTypes[1] == "Ljava/lang/String;" &&
                m.implementation?.instructions?.any { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "AUTO_PLAY"
                } == true
        }
        if (autoAdvanceHandlers.isEmpty()) {
            throw PatchException("X0R Story freeze: missing static (MontageViewerFragment, String)V AUTO_PLAY handler")
        }

        for (autoAdvanceHandler in autoAdvanceHandlers) {
            autoAdvanceHandler.addInstructionsWithLabels(
                0,
                """
                    invoke-static {p1}, $WAVE7_CLASS->shouldFreezeStoryAdvance(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :zaxor_allow_story_adv
                    return-void
                    :zaxor_allow_story_adv
                    nop
                """.trimIndent(),
            )
        }

        // Issue #169: Intercept ValueAnimator/Animator.addListener(AnimatorListener) inside
        // MontageProgressIndicatorView directly (immune to R8/Redex AnimatorListenerAdapter class merging!)
        // so Story progress bar completion never auto-advances to the next card or user when Story Freeze is ON.
        val progressCls = mutableClassDefByOrNull(MONTAGE_PROGRESS_VIEW)
            ?: throw PatchException("X0R Story freeze: missing $MONTAGE_PROGRESS_VIEW")
        var listenerHooks = 0
        for (m in progressCls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            for (idx in insns.indices.reversed()) {
                val insn = insns[idx]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if ((ref.definingClass == VALUE_ANIMATOR_TYPE || ref.definingClass == ANIMATOR_TYPE) &&
                    ref.name == "addListener" &&
                    ref.returnType == "V" &&
                    ref.parameterTypes.map(CharSequence::toString) == listOf(ANIMATOR_LISTENER_TYPE)
                ) {
                    val replacement = when (insn) {
                        is FiveRegisterInstruction ->
                            "invoke-static {v${insn.registerC}, v${insn.registerD}}, " +
                                "$WAVE7_CLASS->addStoryProgressListener($ANIMATOR_TYPE$ANIMATOR_LISTENER_TYPE)V"
                        is RegisterRangeInstruction ->
                            "invoke-static/range {v${insn.startRegister} .. v${insn.startRegister + 1}}, " +
                                "$WAVE7_CLASS->addStoryProgressListener($ANIMATOR_TYPE$ANIMATOR_LISTENER_TYPE)V"
                        else -> continue
                    }
                    m.replaceInstruction(idx, replacement)
                    listenerHooks++
                }
            }
        }
        if (listenerHooks == 0) {
            throw PatchException("X0R Story freeze: missing ValueAnimator.addListener hook site in $MONTAGE_PROGRESS_VIEW")
        }

        // Also structurally discover MontageProgressIndicatorView's 1-method onFinish()V listener interface
        // and guard every concrete implementation of onFinish()V so neither timer nor video-completion
        // callbacks can auto-advance past the current Story when Story Freeze is ON (#169).
        val finishListenerInterfaces = HashSet<String>()
        for (field in progressCls.fields) {
            val fType = field.type
            if (!fType.startsWith("L") || fType.startsWith("Landroid/") || fType.startsWith("Ljava/")) continue
            val ifaceDef = classDefByOrNull(fType) ?: continue
            if (!AccessFlags.INTERFACE.isSet(ifaceDef.accessFlags)) continue
            val methods = ifaceDef.methods.toList()
            if (methods.size == 1 &&
                methods[0].name == "onFinish" &&
                methods[0].parameterTypes.isEmpty() &&
                methods[0].returnType == "V"
            ) {
                finishListenerInterfaces.add(fType)
            }
        }
        if (finishListenerInterfaces.isNotEmpty()) {
            val implTypes = ArrayList<String>()
            classDefForEach { cls ->
                if (cls.interfaces.any { it in finishListenerInterfaces }) {
                    implTypes.add(cls.type)
                }
            }
            val delegatedAutoAdvanceTargets = LinkedHashMap<Pair<String, String>, Int>()
            for (implType in implTypes) {
                val mutImpl = mutableClassDefBy(implType)
                for (m in mutImpl.methods) {
                    if (m.name == "onFinish" && m.parameterTypes.isEmpty() && m.returnType == "V") {
                        // Also trace 1-hop static (Owner, Z)V delegators (e.g. video + timer story advance)
                        // so video-story playback completion is frozen identically to photo-story timers (#169).
                        val insns = m.implementation?.instructions?.toList().orEmpty()
                        var lastConst4: Int? = null
                        for (ins in insns) {
                            if (ins.opcode == Opcode.CONST_4 && ins is com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction) {
                                lastConst4 = ins.narrowLiteral
                            } else if (ins.opcode == Opcode.INVOKE_STATIC) {
                                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                                val flag = lastConst4
                                if (ref != null && flag != null && (flag == 0 || flag == 1) &&
                                    ref.returnType == "V" &&
                                    ref.parameterTypes.size == 2 &&
                                    ref.parameterTypes[0].toString() == ref.definingClass &&
                                    ref.parameterTypes[1].toString() == "Z"
                                ) {
                                    delegatedAutoAdvanceTargets[ref.definingClass to ref.name] = flag
                                }
                            }
                        }
                        m.addInstructionsWithLabels(
                            0,
                            """
                                invoke-static {}, $WAVE7_CLASS->isStoryFreezeEnabled()Z
                                move-result v0
                                if-eqz v0, :zaxor_allow_on_finish
                                return-void
                                :zaxor_allow_on_finish
                                nop
                            """.trimIndent(),
                        )
                    }
                }
            }
            for ((targetKey, autoFlag) in delegatedAutoAdvanceTargets) {
                val (ownerType, methodName) = targetKey
                val ownerCls = mutableClassDefByOrNull(ownerType) ?: continue
                val targetMethod = ownerCls.methods.firstOrNull { m ->
                    AccessFlags.STATIC.isSet(m.accessFlags) &&
                        m.name == methodName &&
                        m.returnType == "V" &&
                        m.parameterTypes.size == 2 &&
                        m.parameterTypes[0].toString() == ownerType &&
                        m.parameterTypes[1].toString() == "Z" &&
                        m.implementation != null
                } ?: continue
                val branchOp = if (autoFlag == 0) "if-nez p1, :zaxor_allow_story_delegate" else "if-eqz p1, :zaxor_allow_story_delegate"
                targetMethod.addInstructionsWithLabels(
                    0,
                    """
                        $branchOp
                        invoke-static {}, $WAVE7_CLASS->isStoryFreezeEnabled()Z
                        move-result v0
                        if-eqz v0, :zaxor_allow_story_delegate
                        return-void
                        :zaxor_allow_story_delegate
                        nop
                    """.trimIndent(),
                )
            }
        }
    }
}
