/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/X0rActionMenuEditorPatch.kt
// Kotlin / Morphe Patcher 2.7 / Clean-room Message Action Menu Editor (live ImmutableList filter)

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.IMMUTABLE_LIST
import app.zaxor.patches.messenger.shared.MessengerConstants.THREAD_KEY_TYPE
import app.zaxor.patches.messenger.shared.MessengerConstants.WAVE9_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CAPABILITIES_TYPE_MENU = "Lcom/facebook/xapp/messaging/capability/vector/Capabilities;"
private const val MORE_DRAWER_ANCHOR_MENU = "MORE_ACTION_DRAWER_MENU_DIALOG_TAG"

@Suppress("unused")
val x0rActionMenuEditorPatch = bytecodePatch(
    name = "X0R Message action menu editor",
    description = "Filters unused long-press message actions by label right out of Messenger's action builder list to keep your menu clean and thumb-friendly. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch, inlineTranslatePatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_ACTION_MENU_EDITOR)

        var vsYType = ""
        classDefForEach { cls ->
            if (vsYType.isNotEmpty() || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
                if (MORE_DRAWER_ANCHOR_MENU !in m.stringConstants()) continue
                val pts = m.parameterTypes.map { it.toString() }
                if (pts.size >= 3 && pts.last().startsWith("L")) {
                    vsYType = pts.last()
                    break
                }
            }
        }
        if (vsYType.isEmpty()) return@execute

        val targets = LinkedHashSet<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
                if (m.returnType != IMMUTABLE_LIST) continue
                val pts = m.parameterTypes.map { it.toString() }
                if (pts != listOf(THREAD_KEY_TYPE, vsYType)) continue
                val callsBuilderAndCaps = m.implementation!!.instructions.any { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == IMMUTABLE_LIST && it.name == "builder"
                    } == true
                } && m.implementation!!.instructions.any { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.returnType == CAPABILITIES_TYPE_MENU
                }
                if (callsBuilderAndCaps) {
                    targets.add(cls.type to m.hookId())
                }
            }
        }

        for ((clsType, methodId) in targets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val retIndices = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }.sortedDescending()
            for (retIdx in retIndices) {
                val reg = (code[retIdx] as OneRegisterInstruction).registerA
                m.replaceInstruction(
                    retIdx,
                    "invoke-static/range {v$reg .. v$reg}, $WAVE9_CLASS->filterActionImmutableList(Ljava/lang/Object;)Ljava/lang/Object;",
                )
                m.addInstructions(
                    retIdx + 1,
                    """
                        move-result-object v$reg
                        check-cast v$reg, $IMMUTABLE_LIST
                        return-object v$reg
                    """.trimIndent(),
                )
            }
        }
    }
}
