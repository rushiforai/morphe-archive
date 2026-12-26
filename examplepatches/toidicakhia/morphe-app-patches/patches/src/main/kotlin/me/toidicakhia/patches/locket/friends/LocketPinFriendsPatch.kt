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
// Pinned friends and groups.

package me.toidicakhia.patches.locket.friends

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val PINS = "Lme/toidicakhia/extension/locket/friends/LocketPins;"

/** Friend directory view model. */
private object FriendsViewModelInitFingerprint : Fingerprint(definingClass = "Lql6;", name = "<init>",
    parameters = listOf("Lavc;", "Lzf6;", "Lmbg;", "Lfh6;"), returnType = "V")

/** Chat inbox view model. */
private object InboxViewModelInitFingerprint : Fingerprint(definingClass = "Le68;", name = "<init>",
    parameters = listOf("Ljava/lang/String;", "Lq8;", "Lavc;", "Lmbg;", "Lai5;", "Lck8;", "Lt16;", "Ldl1;",
        "Lt16;", "Lt16;"), returnType = "V")

@Suppress("unused")
val locketPinFriendsPatch = patch(
    name = "Pin friends & groups",
    description = "Long-press a friend, or hold a chat, to pin them. Pinned friends and groups come first in " +
        "the friend list, send row, History friend picker and chats. A Locket Extra switch controls it.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.FRIENDS)
    dependsOn(locketExtraMenuPatch, locketFriendRowPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(1,
            "invoke-static {}, $SETTINGS->markPinFriendsPatchApplied()V")

        // Register numbers are the list parameter of each state's full constructor.
        listOf(
            LocketFriendsStateInitFingerprint to "p5",
            LocketInboxStateInitFingerprint to "p1",
            LocketSendStateInitFingerprint to "p1",
            LocketHistoryStateInitFingerprint to "p14",
        ).forEach { (fingerprint, list) ->
            fingerprint.matchSingle().method.addInstructions(0, """
                invoke-static/range {$list .. $list}, $PINS->sort(Ljava/util/List;)Ljava/util/List;
                move-result-object $list
            """.trimIndent())
        }

        listOf(FriendsViewModelInitFingerprint, InboxViewModelInitFingerprint, LocketSendViewModelInitFingerprint,
            LocketHistoryViewModelInitFingerprint).forEach { fingerprint ->
            val method = fingerprint.matchSingle().method
            method.addInstruction(lastReturnVoidIndex(method, method.definingClass),
                "invoke-static/range {p0 .. p0}, $PINS->trackOwner(Ljava/lang/Object;)V")
        }
    }
}
