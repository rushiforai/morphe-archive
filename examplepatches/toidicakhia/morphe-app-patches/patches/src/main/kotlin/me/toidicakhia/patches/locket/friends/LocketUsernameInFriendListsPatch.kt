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
// Show usernames in friend lists.

package me.toidicakhia.patches.locket.friends

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22t
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketFriendRowSubtitleFingerprint
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

@Suppress("unused")
val locketUsernameInFriendListsPatch = bytecodePatch(
    name = "Show usernames in friend lists",
    description = "Shows a person's username under their name in search results and " +
            "friend suggestions, so the right account is easier to pick.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.FRIENDS)

    execute {
        val method = LocketFriendRowSubtitleFingerprint.matchSingle().method
        val implementation = method.implementation
            ?: throw PatchException("Friend-row composable has no mutable implementation.")
        val body = implementation.instructions.toList()

        val sparkleIndex = body.indexOfFirst { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)
                ?.string
                ?.contains("\u2728") == true
        }
        // 🐉 username-in-friend-fa1554
        if (sparkleIndex < 0) {
            throw PatchException("Could not locate the mutual-friends subtitle.")
        }
        val branchIndex = (sparkleIndex - 1 downTo 0).firstOrNull { index ->
            body[index].opcode == Opcode.IF_LT
        } ?: throw PatchException("Could not locate the mutual-friends branch.")

        val branch = body[branchIndex] as? BuilderInstruction22t
            ?: throw PatchException("The mutual-friends branch is not a two-register branch.")
        implementation.replaceInstruction(
            branchIndex,
            BuilderInstruction22t(
                Opcode.IF_EQ,
                branch.registerA,
                branch.registerA,
                branch.target
            )
        )
    }
}
