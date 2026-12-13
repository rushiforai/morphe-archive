/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/PinMoreChatsPatch.kt
// Kotlin / Morphe Patcher 2.7 / Raise pinned-chat cap to 20 & reorder local pins (0 hardcoded MC IDs)

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.INBOX_CHAT_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.THREAD_KEY_TYPE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureInboxThreadListFilterHooked
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val pinMoreChatsPatch = bytecodePatch(
    name = "Pin more chats locally",
    description = "Raises Messenger's pinned-conversation cap up to 20 chats locally and keeps overflow pinned chats ordered right below server pins (0 hardcoded MobileConfig IDs). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.PIN_MORE_CHATS)
        if (!ensureInboxThreadListFilterHooked()) {
            throw PatchException("Messenger pinMoreChats: Could not hook ThreadListItemSupplierImplementation")
        }

        // Structurally discover PIN_FULL -> Owner -> PIN_ASK -> dynamic MC long limit ID
        var pinFullClass: String? = null
        var ownerClass: String? = null
        classDefForEach { cls ->
            if (pinFullClass != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                if (m.name != "invoke" || m.returnType != "Ljava/lang/Object;" ||
                    m.parameterTypes.map { it.toString() } != listOf("Ljava/lang/Object;")
                ) continue
                for (ins in impl.instructions) {
                    if (ins.opcode != Opcode.INVOKE_STATIC && ins.opcode != Opcode.INVOKE_STATIC_RANGE) continue
                    val ref = (ins as ReferenceInstruction).reference as? MethodReference ?: continue
                    val pts = ref.parameterTypes.map { it.toString() }
                    if (ref.returnType == "V" && pts.size == 6 &&
                        pts[0] == "Landroid/app/Activity;" &&
                        pts[1] == "Landroid/content/Context;" &&
                        pts[2] == "Landroid/content/DialogInterface\$OnClickListener;" &&
                        pts[4] == "I" && pts[5] == "I"
                    ) {
                        pinFullClass = cls.type
                        ownerClass = pts[3]
                        break
                    }
                }
                if (pinFullClass != null) break
            }
        }

        val targetFull = pinFullClass
        val targetOwner = ownerClass
        if (targetFull != null && targetOwner != null) {
            val limitFlags = LinkedHashSet<Long>()
            classDefForEach { cls ->
                if (cls.type != targetOwner) return@classDefForEach
                for (m in cls.methods) {
                    val code = m.implementation?.instructions?.toList() ?: continue
                    if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V") continue
                    if (THREAD_KEY_TYPE !in m.parameterTypes.map { it.toString() }) continue
                    val createsFull = code.any {
                        it.opcode == Opcode.NEW_INSTANCE &&
                            ((it as ReferenceInstruction).reference as? TypeReference)?.type == targetFull
                    }
                    if (!createsFull) continue
                    code.filter { it.opcode == Opcode.CONST_WIDE }.forEach {
                        val lit = (it as WideLiteralInstruction).wideLiteral
                        if (((lit ushr 48) and 0xFFL) == 0x82L || (lit ushr 48) == 0x0082L || (lit ushr 48) == 0x0102L) {
                            limitFlags.add(lit)
                        }
                    }
                }
            }
            if (limitFlags.isNotEmpty()) {
                val readers = LinkedHashSet<Pair<String, String>>()
                classDefForEach { cls ->
                    if (cls.type.startsWith(EXTENSION_PREFIX) || cls.type == targetOwner) return@classDefForEach
                    for (m in cls.methods) {
                        val impl = m.implementation ?: continue
                        if (impl.instructions.any {
                                it.opcode == Opcode.CONST_WIDE && (it as WideLiteralInstruction).wideLiteral in limitFlags
                            }
                        ) {
                            readers.add(cls.type to m.hookId())
                        }
                    }
                }
                for ((clsType, methodId) in readers) {
                    val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
                    val code = m.implementation!!.instructions.toList()
                    val sites = mutableListOf<Pair<Int, Int>>()
                    for (i in code.indices) {
                        if (code[i].opcode != Opcode.CONST_WIDE ||
                            (code[i] as WideLiteralInstruction).wideLiteral !in limitFlags
                        ) continue
                        for (j in i + 1 until minOf(code.size - 1, i + 6)) {
                            val ref = (code[j] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                            if (ref.returnType == "I" && ref.parameterTypes.lastOrNull()?.toString() == "J" &&
                                code[j + 1].opcode == Opcode.MOVE_RESULT
                            ) {
                                val r = (code[j + 1] as OneRegisterInstruction).registerA
                                sites.add((j + 2) to r)
                                break
                            }
                        }
                    }
                    for ((insertAt, r) in sites.sortedByDescending { it.first }) {
                        m.addInstructions(
                            insertAt,
                            """
                                invoke-static/range {v$r .. v$r}, $INBOX_CHAT_CLASS->pinnedChatLimit(I)I
                                move-result v$r
                            """.trimIndent(),
                        )
                    }
                }
            }
        }
    }
}
