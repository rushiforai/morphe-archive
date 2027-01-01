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
// Bypass Play Integrity.

package me.toidicakhia.patches.locket.network

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketAppCheckFetchTokenFingerprint
import me.toidicakhia.patches.locket.LocketAppCheckTokenFingerprint
import me.toidicakhia.patches.locket.LocketCallableInvokeFingerprint
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketInteropAppCheckTokenFingerprint
import me.toidicakhia.patches.locket.requireLocalRegisters
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val LOOKUP =
    "Lme/toidicakhia/extension/locket/friends/LocketUsernameLookup;"

private const val PLACEHOLDER_TOKEN = "eyJlcnJvciI6IlVOS05PV05fRVJST1IifQ=="

@Suppress("unused")
val locketBypassPlayIntegrityPatch = patch(
    name = "Bypass Play Integrity",
    description = "Skips the doomed Play Integrity exchange on modified builds by answering " +
        "App Check token requests with the placeholder token, and resolves friendship " +
        "status through fetchUserV2 when no App Check token is available. Server-enforced " +
        "endpoints such as sending friend requests still require a valid verdict.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.NETWORK)
    extendWith("extensions/extension.mpe")

    execute {

        // 🐉 bypass-play-integrity-e538ca
        LocketAppCheckTokenFingerprint.matchSingle().method.apply {
            requireLocalRegisters(this, 1, "Lap5;.H0")
            addInstructions(
                0,
                """
                    invoke-static {}, $LOOKUP->shouldShortCircuitAppCheck()Z
                    move-result v0
                    if-eqz v0, :stock_token
                    const-string v0, "$PLACEHOLDER_TOKEN"
                    invoke-static {v0}, Lcom/google/android/gms/tasks/Tasks;->forResult(Ljava/lang/Object;)Lcom/google/android/gms/tasks/Task;
                    move-result-object v0
                    return-object v0
                    :stock_token
                    nop
                """.trimIndent(),
            )
        }

        // DefaultFirebaseAppCheck.getToken(boolean) used by Firebase Storage, Functions, and Auth.
        LocketInteropAppCheckTokenFingerprint.matchSingle().method.apply {
            requireLocalRegisters(this, 1, "Lr24;.c")
            addInstructions(
                0,
                """
                    invoke-static {}, $LOOKUP->shouldShortCircuitAppCheck()Z
                    move-result v0
                    if-eqz v0, :stock_interop_token
                    new-instance v0, Lc14;
                    const-string v1, "$PLACEHOLDER_TOKEN"
                    const/4 v2, 0x0
                    invoke-direct {v0, v1, v2}, Lc14;-><init>(Ljava/lang/String;Lyq5;)V
                    invoke-static {v0}, Lcom/google/android/gms/tasks/Tasks;->forResult(Ljava/lang/Object;)Lcom/google/android/gms/tasks/Task;
                    move-result-object v0
                    return-object v0
                    :stock_interop_token
                    nop
                """.trimIndent(),
            )
        }

        // DefaultFirebaseAppCheck.fetchTokenFromProvider() called directly by Lhn and auto-refresh (Lk54).
        LocketAppCheckFetchTokenFingerprint.matchSingle().method.apply {
            requireLocalRegisters(this, 5, "Lr24;.b")
            addInstructions(
                0,
                """
                    invoke-static {}, $LOOKUP->shouldShortCircuitAppCheck()Z
                    move-result v0
                    if-eqz v0, :stock_fetch_token
                    new-instance v0, Lb14;
                    const-wide/32 v1, 0x36ee80
                    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J
                    move-result-wide v3
                    const-string v5, "$PLACEHOLDER_TOKEN"
                    invoke-direct/range {v0 .. v5}, Lb14;-><init>(JJLjava/lang/String;)V
                    invoke-static {v0}, Lcom/google/android/gms/tasks/Tasks;->forResult(Ljava/lang/Object;)Lcom/google/android/gms/tasks/Task;
                    move-result-object v0
                    return-object v0
                    :stock_fetch_token
                    nop
                """.trimIndent(),
            )
        }

        LocketCallableInvokeFingerprint.matchSingle().method.apply {
            requireLocalRegisters(this, 1, "Lwr5;.a")
            addInstructions(
                0,
                """
                    invoke-static/range {p1 .. p2}, $LOOKUP->lookupFriendshipJson(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :stock_friendship
                    return-object v0
                    :stock_friendship
                    nop
                """.trimIndent(),
            )
        }
    }
}
