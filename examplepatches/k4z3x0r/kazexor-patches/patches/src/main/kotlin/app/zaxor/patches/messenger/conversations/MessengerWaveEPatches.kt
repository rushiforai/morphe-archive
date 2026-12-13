/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/MessengerWaveEPatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean-Room Wave E 6 Exclusive Flagship Patches (120 -> 125)

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.MAIN_ACTIVITY_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.WAVE11_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val x0rContactNotesPatch = bytecodePatch(
    name = "X0R Per-contact private notes",
    description = "Saves encrypted-private on-device notes per conversation (phone numbers, addresses, birthdays, orders) via a Liquid Glass notepad sheet. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CONTACT_NOTES)
    }
}

@Suppress("unused")
val x0rMessageReminderPatch = bytecodePatch(
    name = "X0R Message follow-up reminder",
    description = "Schedules local follow-up reminder notifications (15m / 1h / 3h / Tomorrow 08:00) via a Liquid Glass sheet so you never forget important messages. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_MESSAGE_REMINDER)
    }
}

@Suppress("unused")
val x0rVaultEncryptedBackupPatch = bytecodePatch(
    name = "X0R Encrypted Vault backup (AES-256)",
    description = "Exports your Recalled Message Vault into a password-protected PBKDF2 + AES-256-GCM .x0r backup file under Download/Zaxor/Messenger/Backups/. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_VAULT_ENCRYPTED_BACKUP)
    }
}

@Suppress("unused")
val x0rChatFontScalePatch = bytecodePatch(
    name = "X0R Independent Messenger font scale",
    description = "Customizes text size (85%-130%) exclusively inside Messenger without changing your phone's global font scale. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CHAT_FONT_SCALE)

        mutableClassDefByOrNull(MAIN_ACTIVITY_CLASS)?.methods
            ?.firstOrNull { it.name == "onResume" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null }
            ?.addInstructions(
                0,
                "invoke-static {p0}, $WAVE11_CLASS->applyChatFontScale(Landroid/content/Context;)V",
            )
    }
}

@Suppress("unused")
val x0rAutoMuteVideosPatch = bytecodePatch(
    name = "X0R Auto-mute inline chat videos",
    description = "Automatically mutes MediaPlayer volume on inline chat videos so accidental taps never blast audio in public or offices. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_AUTO_MUTE_VIDEOS)

        // Structurally intercept MediaPlayer.start() inside video player classes to zero volume when enabled
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val low = cls.type.lowercase()
            if (!low.contains("video") || low.contains("audio") || low.contains("voice")) return@classDefForEach
            val matchingSigs = cls.methods.filter { m ->
                m.implementation?.instructions?.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == "Landroid/media/MediaPlayer;" && ref.name == "start" && ref.parameterTypes.isEmpty()
                } == true
            }.map { it.name + it.parameterTypes.joinToString("") + it.returnType }
            if (matchingSigs.isEmpty()) return@classDefForEach

            val mCls = mutableClassDefBy(cls.type)
            for (m in mCls.methods) {
                val sig = m.name + m.parameterTypes.joinToString("") + m.returnType
                if (sig !in matchingSigs) continue
                val insns = m.implementation!!.instructions.toList()
                val callIndices = insns.indices.filter { idx ->
                    val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == "Landroid/media/MediaPlayer;" && ref.name == "start" && ref.parameterTypes.isEmpty()
                }.sortedDescending()
                for (idx in callIndices) {
                    val callIns = insns[idx]
                    val mpReg = when (callIns) {
                        is FiveRegisterInstruction -> callIns.registerC
                        is RegisterRangeInstruction -> callIns.startRegister
                        else -> -1
                    }
                    if (mpReg >= 0) {
                        m.addInstructions(
                            idx,
                            "invoke-static/range {v$mpReg .. v$mpReg}, $WAVE11_CLASS->maybeMuteVideoPlayer(Landroid/media/MediaPlayer;)V",
                        )
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val x0rChatQuickDockPatch = bytecodePatch(
    name = "X0R Liquid Glass chat quick-dock",
    description = "Adds an optional (default OFF) compact floating ✦ X0R Liquid Glass pill for 1-tap access to Notes, Reminders, Quick Macros, Any File Picker, Cache Cleaner, and AES-256 Vault Backup. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CHAT_QUICK_DOCK)

        mutableClassDefByOrNull(MAIN_ACTIVITY_CLASS)?.methods
            ?.firstOrNull { it.name == "onResume" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null }
            ?.addInstructions(
                0,
                "invoke-static {p0}, $WAVE11_CLASS->attachQuickDockIfEnabled(Landroid/app/Activity;)V",
            )
    }
}
