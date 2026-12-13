/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/SmartAutoReplyPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room Smart Auto-Reply & Quiet Mode

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.AUTO_REPLY_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags

private const val SIDE_CHANNEL_ANCHOR = "android.support.useSideChannel"
private const val NMC_ANCHOR = "NotificationManagerCompat"

@Suppress("unused")
val smartAutoReplyPatch = bytecodePatch(
    name = "Smart auto-reply & quiet mode",
    description = "Automatically replies to incoming messages matching your keyword rules or active Quiet Mode schedule via standard Android RemoteInput direct-reply with per-thread cooldown and anti-loop protection. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SMART_AUTO_REPLY)
        var target: Pair<String, String>? = null

        classDefForEach { cls ->
            if (target != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null || m.returnType != "V") continue
                val pts = m.parameterTypes.map { it.toString() }
                if (pts != listOf("Ljava/lang/String;", "I", "Landroid/app/Notification;")) continue
                val strs = m.stringConstants()
                if (SIDE_CHANNEL_ANCHOR in strs && NMC_ANCHOR in strs) {
                    target = cls.type to m.hookId()
                    break
                }
            }
        }

        val (clsType, methodId) = target
            ?: throw PatchException("Messenger smartAutoReply: Could not locate NotificationManagerCompat.notify hook")

        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val p1 = m.parameterRegister(1)
        val p3 = m.parameterRegister(3)
        if (p3 != p1 + 2) {
            throw PatchException("Messenger smartAutoReply: Unexpected notify register layout")
        }
        m.addInstructions(
            0,
            "invoke-static/range {v$p1 .. v$p3}, $AUTO_REPLY_CLASS->onNotificationPosted(Ljava/lang/String;ILandroid/app/Notification;)V",
        )
    }
}
