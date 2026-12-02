/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakhradio.patches

import app.fakhradio.patches.shared.Constants.COMPATIBILITY_RADIO_ID
import app.fakhradio.patches.shared.references
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val LONG_MAX = "Ljava/lang/Long;->max(JJ)J"

/**
 * The splash coroutine that runs the remote config fetch under `withTimeoutOrNull(Long.max(5000, MAX_TIME_SPLASH))`:
 * the only method of the splash package that calls `Long.max`.
 */
private val splashFetchFingerprint = Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    custom = { method, classDef ->
        classDef.type.startsWith("Lcom/appmind/countryradios/screens/splash/") && method.references(LONG_MAX)
    },
)

@Suppress("unused")
val fasterStartupPatch = patch(
    name = "Faster startup",
    description = "Skips the splash screen's wait of up to 5 seconds.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RADIO_ID)
    category("Feature")

    execute {
        // The splash runs the remote config fetch under
        // withTimeoutOrNull(Long.max(5000, MAX_TIME_SPLASH)) and waits for it,
        // even though only a success listener ends the wait early. A 1 ms
        // timeout still runs the block up to its first suspension (set the
        // defaults, start fetchAndActivate), then lets the splash move on.
        val fetch = splashFetchFingerprint.method
        val maxIndex = fetch.instructions.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.toString() == LONG_MAX
        }
        val timeoutRegister = (fetch.instructions[maxIndex + 1] as OneRegisterInstruction).registerA

        fetch.replaceInstruction(maxIndex + 1, "const-wide/16 v$timeoutRegister, 0x1")
    }
}
