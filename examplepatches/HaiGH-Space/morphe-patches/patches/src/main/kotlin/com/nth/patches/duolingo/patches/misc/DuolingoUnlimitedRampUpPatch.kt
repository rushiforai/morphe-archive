package com.nth.patches.duolingo.patches.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.nth.patches.duolingo.fingerprints.misc.DuolingoRampUpPausedFingerprint
import com.nth.patches.duolingo.fingerprints.misc.DuolingoRampUpTickFingerprint
import com.nth.patches.duolingo.shared.DuolingoConstants.COMPATIBILITY_DUOLINGO

private const val SECONDS_PER_HOUR = 3600

/**
 * The RampUp challenge timer is carried by the session state objects: a `Tick` (the per-second
 * timer update) and a `Paused` (timer stopped) each hold the remaining seconds. Both constructors take
 * the seconds as their first parameter, so overwriting it with an hour keeps the timer from ever
 * reaching zero.
 */
@Suppress("unused")
val duolingoUnlimitedRampUpPatch = patch(
    name = "Unlimited RampUp time",
    description = "The timer for RampUp challenges will never decrease.",
    default = false
) {
    compatibleWith(COMPATIBILITY_DUOLINGO)

    execute {
        val stateFingerprints = listOf(
            DuolingoRampUpPausedFingerprint,
            DuolingoRampUpTickFingerprint
        )

        stateFingerprints.forEach { fingerprint ->
            val clazz = mutableClassDefBy(fingerprint.classDef)
            val constructor = clazz.methods.firstOrNull { it.name == "<init>" }
                ?: throw PatchException("Could not find constructor in ${clazz.type}")

            if (constructor.parameterTypes.firstOrNull()?.toString() != "I") {
                throw PatchException(
                    "Expected ${clazz.type}-> constructor to take remaining seconds as first int parameter"
                )
            }

            constructor.addInstructions(0, "const p1, $SECONDS_PER_HOUR")
        }
    }
}
