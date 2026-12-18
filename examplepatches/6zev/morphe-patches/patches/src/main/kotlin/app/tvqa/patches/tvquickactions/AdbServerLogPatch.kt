/*
 * Patches for tvQuickActions Pro.
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.tvqa.patches.tvquickactions

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.tvqa.patches.shared.Constants.TVQUICKACTIONS

/** A literal only the engine's logger builds, and it builds it in every message it prints. */
private const val LOGGER_SENTINEL = "[server] DEBUG: "

/**
 * Opens the engine's log gate.
 *
 * Every engine message goes through a logger class whose `a(String)` / `b(String, Throwable)`
 * methods first ask a `static boolean (int)` whether that message's level is enabled. On a release
 * build the answer is no for everything, which is why a device log shows a server that starts,
 * runs for a few seconds and disappears without a single line saying why - the reason is written
 * to a log that is switched off.
 *
 * That gate is replaced with `return true`, so `Log.d("Server", …)` prints the whole lifecycle:
 * `Loading library …`, `Starting Tcp Server...`, `Accepted connection from: …`,
 * `Descriptor list is empty: stopping service and listening.`, `Main Service process has died…`,
 * and the two `System.exit` reasons the server can take. Together with the markers already in the
 * bundle this is what turns "it just stops" into a line number.
 *
 * The gate is found by its shape inside the logger, never by its name: it is `d(int)` in 3.8.0 and
 * 3.9.0 and became `c(int)` in 3.10.0.
 *
 * Diagnostic patch: leave it off unless a log is being captured.
 */
@Suppress("unused")
val adbServerLogPatch = bytecodePatch(
    name = "ADB speed-up: verbose server logs",
    description = "Unlocks the engine's own log so a device log says why the ADB server stops. " +
            "Every message the engine prints is gated by a level check that is always false in a " +
            "release build; this patch makes it always true, so the lifecycle and both System.exit " +
            "reasons show up under the \"Server\" tag.",
    default = false,
) {
    compatibleWith(TVQUICKACTIONS)

    execute {
        val holder = classDefByStrings(LOGGER_SENTINEL, StringComparisonType.EQUALS).firstOrNull()
            ?: throw PatchException(
                "Could not find the engine logger: no class builds \"$LOGGER_SENTINEL\"."
            )

        val gate = mutableClassDefBy(holder.type).methods.firstOrNull { method ->
            method.returnType.toString() == "Z" &&
                    method.parameterTypes.map { it.toString() } == listOf("I")
        } ?: throw PatchException(
            "Could not find the engine log gate: the logger has no static boolean (int) method."
        )

        val registers = gate.implementation?.registerCount
            ?: throw PatchException("The engine log gate has no body")
        if (registers - 1 < 1) {
            throw PatchException("The engine log gate has no local register to answer in")
        }

        gate.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )

        println("[adb] the engine log gate is open")
    }
}
