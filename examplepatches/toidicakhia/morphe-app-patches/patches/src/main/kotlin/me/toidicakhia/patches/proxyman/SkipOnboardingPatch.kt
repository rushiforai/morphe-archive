package me.toidicakhia.patches.proxyman

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.shared.Constants.PROXYMAN_COMPATIBILITY

private const val ONBOARDING_PREF = "com.proxyman.onboarding.hasCompleted.v1"

@Suppress("unused")
val proxymanSkipOnboardingPatch = patch(
    name = "Skip onboarding",
    description = "Skips the first-launch welcome tour and opens the capture screen directly.",
    default = true,
) {
    compatibleWith(PROXYMAN_COMPATIBILITY)
    dependsOn(proxymanBypassPairIpPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Keep the Activity reference for the Extra panel switches.
        val onCreate = MainActivityOnCreateFingerprint.match().method
        onCreate.addInstructions(
            0,
            "invoke-static {p0}, $PROXYMAN_RUNTIME->install(Landroid/app/Activity;)V",
        )

        val onStart = MainActivityOnStartFingerprint.match().method
        val stringIndex = onStart.indexOfStringConstant(ONBOARDING_PREF)
        if (stringIndex < 0) {
            throw PatchException("Onboarding preference key not found in MainActivity.onStart")
        }
        val getBooleanIndex = onStart.findMethodCallAfter(
            stringIndex,
            "Landroid/content/SharedPreferences;",
            "getBoolean",
        )
        if (getBooleanIndex < 0) {
            throw PatchException("Onboarding preference read not found")
        }
        val moveResultIndex = onStart.requireMoveResultAfter(getBooleanIndex)
        onStart.addInstructions(
            moveResultIndex + 1,
            """
                invoke-static {v4}, $PROXYMAN_RUNTIME->onboardingCompleted(Z)Z
                move-result v4
            """.trimIndent(),
        )
    }
}
