/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * TelegramAntiScreenshotNotificationPatch.kt
 *
 * Targets re-verified on Telegraph 13.4.6.2:
 *  - org/telegram/messenger/f1;->x0(TLRPC$User;I;TLRPC$Message;)V builds
 *    TLRPC$TL_messages_sendScreenshotNotification (regular chats).
 *  - Lz69;->z(TLRPC$EncryptedChat;ArrayList;TLRPC$Message;)V builds
 *    TLRPC$TL_decryptedMessageActionScreenshotMessages (secret chats).
 */
package app.morphe.patches.telegraph

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.newInstance
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.telegraph.signature.spoofSignaturePatch

@Suppress("unused")
val antiScreenshotNotificationPatch = bytecodePatch(
    name = "Anti-screenshot notification",
    description = "Blocks screenshot notifications from being sent to the other user.",
    default = true
) {
    compatibleWith(TelegraphCompatibility.TELEGRAPH)
    dependsOn(spoofSignaturePatch)

    val regularChatFingerprint = Fingerprint(
        definingClass = "Lorg/telegram/messenger/f1;",
        name = "x0",
        returnType = "V",
        parameters = listOf(
            "Lorg/telegram/tgnet/TLRPC\$User;",
            "I",
            "Lorg/telegram/tgnet/TLRPC\$Message;",
        ),
        filters = listOf(
            newInstance("Lorg/telegram/tgnet/TLRPC\$TL_messages_sendScreenshotNotification;"),
        ),
    )

    val secretChatFingerprint = Fingerprint(
        definingClass = "Lz69;",
        name = "z",
        returnType = "V",
        parameters = listOf(
            "Lorg/telegram/tgnet/TLRPC\$EncryptedChat;",
            "Ljava/util/ArrayList;",
            "Lorg/telegram/tgnet/TLRPC\$Message;",
        ),
        filters = listOf(
            newInstance("Lorg/telegram/tgnet/TLRPC\$TL_decryptedMessageActionScreenshotMessages;"),
        ),
    )

    execute {
        regularChatFingerprint.method.addInstructions(0, "return-void")
        secretChatFingerprint.method.addInstructions(0, "return-void")
    }
}
