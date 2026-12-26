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
// Shared hooks on Locket's friend row.

package me.toidicakhia.patches.locket.friends

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val ROWS = "Lme/toidicakhia/extension/locket/friends/LocketFriendRows;"

internal val locketFriendRowPatch = patch(
    description = "Adds a username and UID line, tap and long-press to Locket's friend rows.",
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    dependsOn(locketSettingsInitPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketFriendsStateInitFingerprint.matchSingle().method.addInstructions(0, """
            invoke-static/range {p5 .. p5}, $ROWS->onFriends(Ljava/util/List;)Ljava/util/List;
            move-result-object p5
        """.trimIndent())

        val row = LocketFriendRowFingerprint.matchSingle().method
        requireLocalRegisters(row, 3, "friend row")
        // p3 = subtitle, p5 = modifier, p14 = default-argument mask.
        row.addInstructions(0, """
            move-object/from16 v0, p0
            move-object/from16 v1, p3
            invoke-static {v0, v1}, $ROWS->subtitle(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v1
            move-object/16 p3, v1
            move/from16 v2, p14
            invoke-static {v0, v1, v2}, $ROWS->defaults(Ljava/lang/Object;Ljava/lang/String;I)I
            move-result v2
            move/16 p14, v2
            move-object/from16 v1, p5
            invoke-static {v0, v1}, $ROWS->modifier(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v1
            check-cast v1, La5a;
            move-object/16 p5, v1
        """.trimIndent())
    }
}
