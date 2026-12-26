/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// "Only me" recipient for private uploads.

package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val PRIVATE_UPLOAD = "Lme/toidicakhia/extension/locket/privacy/LocketPrivateUpload;"

/** SendSelection(recipientIds, allSelected, group, totalFriendCount). */
private object SendSelectionInitFingerprint : Fingerprint(definingClass = "Lr4e;", name = "<init>",
    parameters = listOf("Ljava/util/List;", "Z", "Lj67;", "Ljava/lang/Integer;"), returnType = "V")

/** Full constructor of the queued upload: (6 strings, J, recipients, selfOnly, sentToAll, ...). */
private object QueuedUploadInitFingerprint : Fingerprint(definingClass = "Ly3e;", name = "<init>",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;",
        "Ljava/lang/String;", "Ljava/lang/String;", "J", "Ljava/util/List;", "Z", "Z", "Ljava/lang/String;",
        "Ljava/lang/String;", "Lt4e;", "Lt4e;", "Ljava/lang/String;", "Ljava/lang/String;", "Li3e;", "I", "I",
        "Ljava/lang/Long;", "Z", "Lj67;", "Ljava/lang/Long;", "Lhig;", "Ljava/lang/String;", "Lp6a;", "Z",
        "Lre2;", "Lzib;", "Z", "Lz39;", "Ljava/lang/Integer;", "Ln7e;", "Z"), returnType = "V")

@Suppress("unused")
val locketPrivateUploadPatch = patch(
    name = "Private upload (Only me)",
    description = "Adds an Only me choice to the send row. The Locket is uploaded to your own History and sent " +
        "to nobody. It is still stored on Locket's servers. A Locket Extra switch controls it.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(1,
            "invoke-static {}, $SETTINGS->markPrivateUploadPatchApplied()V")

        LocketSendStateInitFingerprint.matchSingle().method.addInstructions(0, """
            invoke-static/range {p1 .. p1}, $PRIVATE_UPLOAD->addTile(Ljava/util/List;)Ljava/util/List;
            move-result-object p1
            invoke-static/range {p2 .. p2}, $PRIVATE_UPLOAD->normalizeSelection(Ljava/util/Set;)Ljava/util/Set;
            move-result-object p2
        """.trimIndent())

        SendSelectionInitFingerprint.matchSingle().method.addInstructions(0, """
            invoke-static/range {p4 .. p4}, $PRIVATE_UPLOAD->friendCount(Ljava/lang/Integer;)Ljava/lang/Integer;
            move-result-object p4
        """.trimIndent())

        // J takes p7-p8, so p9 = recipients, p10 = self only, p11 = sent to all.
        QueuedUploadInitFingerprint.matchSingle().method.addInstructions(0, """
            invoke-static/range {p9 .. p10}, $PRIVATE_UPLOAD->selfOnly(Ljava/util/List;Z)Z
            move-result p10
            invoke-static/range {p9 .. p11}, $PRIVATE_UPLOAD->sentToAll(Ljava/util/List;ZZ)Z
            move-result p11
            invoke-static/range {p9 .. p9}, $PRIVATE_UPLOAD->recipients(Ljava/util/List;)Ljava/util/List;
            move-result-object p9
        """.trimIndent())
    }
}
