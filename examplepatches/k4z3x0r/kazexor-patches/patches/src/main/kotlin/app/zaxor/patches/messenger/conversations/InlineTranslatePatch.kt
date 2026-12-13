/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/InlineTranslatePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room Inline Message Translator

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
import app.zaxor.patches.messenger.shared.MessengerConstants.IMMUTABLE_LIST
import app.zaxor.patches.messenger.shared.MessengerConstants.THREAD_KEY_TYPE
import app.zaxor.patches.messenger.shared.MessengerConstants.TRANSLATOR_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CAPABILITIES_TYPE = "Lcom/facebook/xapp/messaging/capability/vector/Capabilities;"
private const val MORE_DRAWER_ANCHOR = "MORE_ACTION_DRAWER_MENU_DIALOG_TAG"

@Suppress("unused")
val inlineTranslatePatch = bytecodePatch(
    name = "Inline message translator",
    description = "Surfaces a quick Translate (X0R) action when long-pressing text messages with VI/EN/JA/KO/ZH target selection, local caching, and optional pinned [Translated] badges below bubbles. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.INLINE_TRANSLATE)
        val targets = LinkedHashSet<Triple<String, String, Int>>()

        // 1. Anchor A: Message More-Action Drawer opener (contains MORE_ACTION_DRAWER_MENU_DIALOG_TAG)
        var vsYType = ""
        classDefForEach { cls ->
            if (vsYType.isNotEmpty() || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
                if (MORE_DRAWER_ANCHOR !in m.stringConstants()) continue
                val pts = m.parameterTypes.map { it.toString() }
                if (pts.size >= 3 && pts.last().startsWith("L")) {
                    vsYType = pts.last()
                    targets.add(Triple(cls.type, m.hookId(), pts.size)) // last param index (1-based since instance)
                    break
                }
            }
        }

        // 2. Anchor B: Immediate message long-press action list builder (ThreadKey, VsY) -> ImmutableList
        if (vsYType.isNotEmpty()) {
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
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.returnType == CAPABILITIES_TYPE
                    }
                    if (callsBuilderAndCaps) {
                        targets.add(Triple(cls.type, m.hookId(), 2)) // p2 = VsY
                    }
                }
            }
        }

        if (targets.isEmpty()) {
            throw PatchException("Messenger inlineTranslate: Could not locate message long-press action hooks")
        }

        for ((clsType, methodId, vsYParamIdx) in targets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val reg = m.parameterRegister(vsYParamIdx)
            m.addInstructions(
                0,
                "invoke-static/range {v$reg .. v$reg}, $TRANSLATOR_CLASS->onMessageLongPressed(Ljava/lang/Object;)V",
            )
        }
    }
}
