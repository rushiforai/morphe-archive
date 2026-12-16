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

/**
 * The last line of the engine's shutdown routine, thrown as an exception if `System.exit` ever
 * returns. Nothing else in the app carries it, so it identifies that routine on every build.
 */
private const val SHUTDOWN_SENTINEL =
    "System.exit returned normally, while it was supposed to halt JVM."

/** The routine itself, which no build has ever renamed: `static void x(boolean)`. */
private const val SHUTDOWN_NAME = "x"

private const val BOOLEAN = "Z"
private const val VOID = "V"

/**
 * Keeps the ADB speed-up server process alive.
 *
 * The engine has exactly one way out: a static `x(boolean)` routine that flips its "stopping"
 * flags, waits 300ms, calls `System.exit(0)` and then throws. It is reached from the client binder
 * (a transaction), from the "descriptor list is empty" path that runs when no client is connected,
 * from a watchdog, and from the native error handler.
 *
 * On a device log the server starts, runs for about six seconds and vanishes with no exception and
 * no tombstone - the signature of that `System.exit`. With the process gone the app loses the
 * socket it injects through and falls back to spawning `/system/bin/input` for every key, so the
 * speed-up does nothing.
 *
 * The routine is turned into a plain `return`, so the process - and its listening socket - stays
 * up. Nothing else is changed: the callers keep running, the flags they set stay set, and the app
 * keeps the connection it opened.
 *
 * Trade-off: a server that would have stopped now keeps running and keeps port 15000 open. If
 * speed-up is switched off in the app, the app's own "stop the server" step leaves a process
 * behind; disable this patch when that matters.
 */
@Suppress("unused")
val adbServerKeepAlivePatch = bytecodePatch(
    name = "ADB speed-up: keep the server alive",
    description = "Stops the ADB speed-up server from exiting a few seconds after it starts. The " +
            "engine's shutdown routine calls System.exit from a watchdog and from the \"no client " +
            "connected\" path, which leaves the app without a socket and makes every key press fall " +
            "back to a slow `input` command. The routine is turned into a return instead.",
    default = true,
) {
    compatibleWith(TVQUICKACTIONS)

    execute {
        val holder = classDefByStrings(SHUTDOWN_SENTINEL, StringComparisonType.EQUALS)
            .firstOrNull { classDef ->
                classDef.methods.any { method -> method.isShutdownRoutine() }
            } ?: throw PatchException(
            "Could not find the engine shutdown routine: no class carries the " +
                    "shutdown message together with a static x(boolean) method."
        )

        val shutdown = mutableClassDefBy(holder.type).methods.first { method ->
            method.isShutdownRoutine()
        }

        // Returning at the entry skips the flag flips, the 300ms wait, the exit and the throw.
        shutdown.addInstructions(0, "return-void")

        println("[adb] the engine shutdown routine returns instead of exiting")
    }
}

private fun com.android.tools.smali.dexlib2.iface.Method.isShutdownRoutine() =
    name == SHUTDOWN_NAME &&
            returnType.toString() == VOID &&
            parameterTypes.map { it.toString() } == listOf(BOOLEAN)
