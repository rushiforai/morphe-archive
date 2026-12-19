// SPDX-FileCopyrightText: 2026 ReVanced contributors
// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.fix.inbox

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import io.github.joancomasfdz.patches.baconreader.misc.extension.EXTENSION_PACKAGE
import io.github.joancomasfdz.patches.baconreader.misc.extension.sharedExtensionPatch
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER_PREMIUM

private const val EXTENSION_CLASS_DESCRIPTOR = "$EXTENSION_PACKAGE/inbox/UnreadMessagesPatch;"

@Suppress("unused")
val fixUnreadMessagesPatch = bytecodePatch(
    name = "Fix unread messages",
    description = "Turns the orange inbox envelope back to normal when the last unread message is marked as read, " +
        "marks as read the unread messages the inbox doesn't show, " +
        "and removes \"Mark unread\", which Reddit no longer supports.",
) {
    compatibleWith(COMPATIBILITY_BACONREADER, COMPATIBILITY_BACONREADER_PREMIUM)

    dependsOn(sharedExtensionPatch)

    execute {
        // "Mark read" only told Reddit and never updated the envelope.
        SetPostStatusFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $EXTENSION_CLASS_DESCRIPTOR->setPostStatus(Ljava/lang/Object;)V
                return-void
            """,
        )

        // The envelope followed every page of the inbox, so a page with no unread message turned it back to normal,
        // and an unread message past the first page kept it orange with nothing to mark as read.
        InboxReceiveFingerprint.let {
            // The later instruction first, so the earlier one's index still holds.
            val receiveIndex = it.instructionMatches[1].index
            val receive = it.method.getInstruction<FiveRegisterInstruction>(receiveIndex)
            it.method.replaceInstruction(
                receiveIndex,
                "invoke-static { v${receive.registerC}, v${receive.registerD} }, $EXTENSION_CLASS_DESCRIPTOR->" +
                    "receiveInbox(Ljava/util/List;Z)V",
            )
            val addAllIndex = it.instructionMatches[0].index
            val items = it.method.getInstruction<FiveRegisterInstruction>(addAllIndex).registerC
            it.method.addInstruction(
                addAllIndex,
                "invoke-static { v$items }, $EXTENSION_CLASS_DESCRIPTOR->onInboxPage(Ljava/util/List;)V",
            )
        }

        // Reddit answers api/unread_message with 404: "Mark unread" did nothing.
        InboxMenuFingerprint.method.apply {
            val builderIndex = InboxMenuFingerprint.instructionMatches[0].index
            // builder.setAdapter(menu, listener): the menu, already created before the builder.
            val adapterRegister =
                getInstruction<FiveRegisterInstruction>(InboxMenuFingerprint.instructionMatches[1].index).registerD
            addInstruction(
                builderIndex,
                "invoke-static { v$adapterRegister }, $EXTENSION_CLASS_DESCRIPTOR->" +
                    "removeMarkUnread(Landroid/widget/ArrayAdapter;)V",
            )
        }
    }
}
