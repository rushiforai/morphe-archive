/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/TypingInChatListPatch.kt
package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.APPEARANCE_NAV_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val TYPING_METADATA_LOADER =
    "Lcom/facebook/messaging/typingindicator/plugins/metadataloader/inbox/TypingIndicatorMetadataLoader;"
private const val TYPING_SNIPPET_IMPL =
    "Lcom/facebook/messaging/typingindicator/plugins/threadsnippet/typing/TypingThreadSnippetImplementation;"
private const val MC_UNSAFE = "Lcom/facebook/mobileconfig/factory/MobileConfigUnsafeContext;"

@Suppress("unused")
val typingInChatListPatch = bytecodePatch(
    name = "Typing indicator in chat list",
    description = "Shows 'typing...' directly over a conversation's last message in your inbox list without opening the chat (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.TYPING_IN_CHAT_LIST)

        // 1) Dynamically extract the shared MobileConfig flag ID from TypingIndicatorMetadataLoader & TypingThreadSnippetImplementation callers
        val metaFlags = LinkedHashSet<Long>()
        val snippetFlags = LinkedHashSet<Long>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                val news = code.mapNotNull { ins ->
                    if (ins.opcode == Opcode.NEW_INSTANCE) {
                        ((ins as ReferenceInstruction).reference as? TypeReference)?.type
                    } else null
                }.toSet()
                val wides = code.filter { it.opcode == Opcode.CONST_WIDE }
                    .map { (it as WideLiteralInstruction).wideLiteral }
                if (TYPING_METADATA_LOADER in news) metaFlags.addAll(wides)
                if (TYPING_SNIPPET_IMPL in news) snippetFlags.addAll(wides)
            }
        }

        val sharedFlag = metaFlags.intersect(snippetFlags).singleOrNull()
            ?: throw PatchException("Messenger typingInChatList: Could not dynamically resolve shared inbox typing flag")

        // 2) Hook all MobileConfigUnsafeContext.(J)Z reads of sharedFlag across all DEXes
        val targets = LinkedHashSet<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                if (code.any { it.opcode == Opcode.CONST_WIDE && (it as WideLiteralInstruction).wideLiteral == sharedFlag }) {
                    targets.add(cls.type to m.hookId())
                }
            }
        }

        var hooked = 0
        for ((clsType, methodId) in targets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val sites = mutableListOf<Pair<Int, Int>>()
            for (i in code.indices) {
                if (code[i].opcode != Opcode.CONST_WIDE || (code[i] as WideLiteralInstruction).wideLiteral != sharedFlag) continue
                for (j in i + 1 until minOf(code.size - 1, i + 6)) {
                    val call = code[j]
                    val ref = (call as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.definingClass == MC_UNSAFE && ref.returnType == "Z" &&
                        code[j + 1].opcode == Opcode.MOVE_RESULT
                    ) {
                        val resReg = (code[j + 1] as OneRegisterInstruction).registerA
                        if (resReg < 16) sites.add((j + 2) to resReg)
                        break
                    }
                }
            }
            for ((insertAt, resReg) in sites.sortedByDescending { it.first }) {
                m.addInstructions(
                    insertAt,
                    """
                        invoke-static {v$resReg}, $APPEARANCE_NAV_CLASS->overrideTypingInChatList(Z)Z
                        move-result v$resReg
                    """.trimIndent(),
                )
                hooked++
            }
        }
        if (hooked == 0) {
            throw PatchException("Messenger typingInChatList: Found flag 0x${sharedFlag.toString(16)} but 0 MC call sites")
        }
    }
}
