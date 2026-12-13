/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/ads/HideAiSummariesPatch.kt
// Kotlin / Morphe Patcher 2.7 / Hide Meta AI unread message summary pills & links

package app.zaxor.patches.messenger.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_ADS_AI
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.THREAD_KEY_TYPE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.injectRuntimeGuard
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val AI_SUMMARY_PILL_HANDLER = "AiSummaryFloatingPillEventHandler"
private const val CAPABILITIES_TYPE = "Lcom/facebook/xapp/messaging/capability/vector/Capabilities;"

@Suppress("unused")
val hideAiSummariesPatch = bytecodePatch(
    name = "Hide AI unread summaries",
    description = "Hides Meta AI 'Summarize N unread messages' floating pills, unread divider summary links, and inbox summary pills. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_ADS_AI)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_AI_SUMMARIES)

        val expectedParams = listOf(THREAD_KEY_TYPE, CAPABILITIES_TYPE, "J", "Z", "Z")
        val checkRefs = LinkedHashSet<Pair<String, String>>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val isHandler = cls.methods.any { AI_SUMMARY_PILL_HANDLER in it.stringConstants() }
            if (!isHandler) return@classDefForEach
            for (m in cls.methods) {
                val insns = m.implementation?.instructions ?: continue
                for (ins in insns) {
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.returnType == "Z" && ref.parameterTypes.map { it.toString() } == expectedParams) {
                        checkRefs.add(ref.definingClass to "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}")
                    }
                }
            }
        }

        var hooked = 0
        for ((ownerType, methodId) in checkRefs) {
            val cls = classDefByOrNull(ownerType) ?: continue
            val target = cls.methods.firstOrNull { it.hookId() == methodId && it.implementation != null } ?: continue
            if (target.localRegisterCount() >= 1) {
                val mutable = mutableClassDefBy(cls).methods.first { it.hookId() == methodId }
                mutable.injectRuntimeGuard("shouldHideAiSummaries", "const/4 v0, 0x0\nreturn v0")
                hooked++
            }
        }

        if (hooked == 0) {
            throw PatchException("Messenger hideAiSummaries: Could not resolve AI summary eligibility check")
        }
    }
}
