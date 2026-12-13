/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/ChatPreviewLongPressPatch.kt
package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.APPEARANCE_NAV_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensurePreviewDialogHooked
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PREVIEW_DIALOG =
    "Lcom/facebook/messaging/threadlist/threaditemmenu/preview/InboxThreadPreviewDialogFragment;"
private const val MC_UNSAFE = "Lcom/facebook/mobileconfig/factory/MobileConfigUnsafeContext;"

@Suppress("unused")
val chatPreviewLongPressPatch = bytecodePatch(
    name = "Long-press peek thread preview",
    description = "Enables Messenger's long-press chat preview so you can peek at messages without marking them read (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.CHAT_PREVIEW_LONG_PRESS)
        var builderId: String? = null
        classDefForEach { cls ->
            if (builderId != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation == null || m.returnType != "Z") continue
                val allocatesPreview = m.implementation!!.instructions.any { ins ->
                    ins.opcode == Opcode.NEW_INSTANCE &&
                        ((ins as ReferenceInstruction).reference as? TypeReference)?.type == PREVIEW_DIALOG
                }
                if (allocatesPreview) {
                    builderId = m.hookId()
                    break
                }
            }
        }
        val bId = builderId
            ?: throw PatchException("Messenger chatPreviewLongPress: Could not find InboxThreadPreviewDialogFragment builder")

        val callers = mutableListOf<Triple<String, String, Set<Long>>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                val callsBuilder = code.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                    "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}" == bId
                }
                if (!callsBuilder) continue
                val wides = code.filter { it.opcode == Opcode.CONST_WIDE }
                    .map { (it as WideLiteralInstruction).wideLiteral }.toSet()
                callers.add(Triple(cls.type, m.hookId(), wides))
            }
        }
        if (callers.isEmpty()) {
            throw PatchException("Messenger chatPreviewLongPress: Found builder but 0 callers")
        }

        val commonBoolFlags = callers.map { it.third }
            .reduce { a, b -> a.intersect(b) }
            .filter { (it ushr 48) == 0x0101L || (it ushr 48) == 0x0081L }
        val mainPreviewFlag = commonBoolFlags.firstOrNull()
        val enableFlags = LinkedHashSet<Long>()
        val disableColdFlags = LinkedHashSet<Long>()
        if (mainPreviewFlag != null) {
            enableFlags.add(mainPreviewFlag)
            val configId = (mainPreviewFlag ushr 24) and 0xFFFFL
            for ((_, _, wides) in callers) {
                for (w in wides) {
                    if ((w ushr 48) == 0x2101L && ((w ushr 24) and 0xFFFFL) == configId) {
                        disableColdFlags.add(w)
                    }
                }
            }
        }
        for ((clsType, methodId, _) in callers) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val counts = HashMap<Long, Int>()
            code.filter { it.opcode == Opcode.CONST_WIDE }.forEach {
                val v = (it as WideLiteralInstruction).wideLiteral
                if ((v ushr 48) == 0x0101L) counts[v] = (counts[v] ?: 0) + 1
            }
            counts.filter { it.value >= 2 && it.key !in disableColdFlags }.keys.forEach(enableFlags::add)
        }

        var flagHooks = 0
        for ((clsType, methodId, _) in callers) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val sites = mutableListOf<Triple<Int, Int, String>>()
            for (i in code.indices) {
                if (code[i].opcode != Opcode.CONST_WIDE) continue
                val lit = (code[i] as WideLiteralInstruction).wideLiteral
                val helper = when (lit) {
                    in enableFlags -> "overrideChatPreviewFlag"
                    in disableColdFlags -> "overrideChatPreviewColdFlag"
                    else -> continue
                }
                for (j in i + 1 until minOf(code.size - 1, i + 6)) {
                    val ref = (code[j] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    val isDirectMc = ref.definingClass == MC_UNSAFE && ref.returnType == "Z"
                    val isStaticMcWrapper = code[j].opcode == Opcode.INVOKE_STATIC &&
                        ref.returnType == "Z" &&
                        ref.parameterTypes.lastOrNull()?.toString() == "J" &&
                        classDefByOrNull(ref.definingClass)?.methods?.firstOrNull { wm ->
                            wm.name == ref.name &&
                                wm.parameterTypes.map { it.toString() } == ref.parameterTypes.map { it.toString() }
                        }?.implementation?.instructions?.any { wi ->
                            ((wi as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == MC_UNSAFE
                        } == true
                    if ((isDirectMc || isStaticMcWrapper) && code[j + 1].opcode == Opcode.MOVE_RESULT) {
                        val r = (code[j + 1] as OneRegisterInstruction).registerA
                        sites.add(Triple(j + 2, r, helper))
                        break
                    }
                }
            }
            for ((insertAt, reg, helper) in sites.sortedByDescending { it.first }) {
                m.addInstructions(
                    insertAt,
                    """
                        invoke-static/range {v$reg .. v$reg}, $APPEARANCE_NAV_CLASS->$helper(Z)Z
                        move-result v$reg
                    """.trimIndent(),
                )
                flagHooks++
            }
        }
        if (flagHooks == 0) {
            throw PatchException("Messenger chatPreviewLongPress: Matched callers but hooked 0 MobileConfig preview flags")
        }
    }
}

@Suppress("unused")
val biggerChatPreviewPatch = bytecodePatch(
    name = "Expanded full-height peek preview",
    description = "Expands the long-press chat preview sheet to 65% of screen height with drag-to-scroll support. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.BIGGER_CHAT_PREVIEW)
        if (!ensurePreviewDialogHooked()) {
            throw PatchException("Messenger biggerChatPreview: Could not hook InboxThreadPreviewDialogFragment.onCreateView")
        }
    }
}
