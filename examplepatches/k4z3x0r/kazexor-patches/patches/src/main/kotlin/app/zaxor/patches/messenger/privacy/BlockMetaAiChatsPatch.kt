/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/BlockMetaAiChatsPatch.kt
package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.PRIVACY_SAFETY_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags

private const val THREAD_VIEW_PARAMS = "Lcom/facebook/messaging/threadview/params/ThreadViewParams;"

@Suppress("unused")
val blockMetaAiChatsPatch = bytecodePatch(
    name = "Block Meta AI thread initiation",
    description = "Stops direct conversations with Meta AI and AI bots from opening via search, links, or the chat list. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.BLOCK_META_AI_CHATS)

        val targets = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
                val pts = m.parameterTypes.map { it.toString() }
                if (m.returnType == "Z" &&
                    pts.size == 4 &&
                    pts[0] == "Landroid/content/Context;" &&
                    pts[2] == FB_USER_SESSION &&
                    pts[3] == THREAD_VIEW_PARAMS &&
                    "messaging.navigation.threadviewlauncher.ThreadViewLauncherSpec" in m.stringConstants()
                ) {
                    targets.add(cls.type to m.hookId())
                }
            }
        }
        if (targets.isEmpty()) {
            throw PatchException("Messenger blockMetaAiChats: Could not locate ThreadViewLauncherSpec launcher")
        }
        for ((clsType, methodId) in targets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            if (m.localRegisterCount() < 1) continue
            val paramsReg = m.parameterRegister(4)
            m.addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v0, v$paramsReg
                    invoke-static {v0}, $PRIVACY_SAFETY_CLASS->shouldBlockAiChat(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :stock_open_chat
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
                ExternalLabel("stock_open_chat", m.getInstruction(0)),
            )
        }
    }
}
