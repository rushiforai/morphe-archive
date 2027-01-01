package me.toidicakhia.patches.calc991

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.CALC991_APKS_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CALC991_COMPATIBILITY

private const val PATCH_NAME = "Calc991 Disable rate app prompt"

/**
 * RateThisApp library entry points in `Lygffpsehbd/p50/e;`:
 * `a(Context)` writes the RateThisApp install-date/counter prefs, `b()Z` decides
 * whether the launch prompt should appear, and `c(BoardCameraActivity)` shows it.
 */
private val RateAppInitFingerprint = Fingerprint(
    definingClass = "Lygffpsehbd/p50/e;",
    name = "a",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

private val RateAppShouldPromptFingerprint = Fingerprint(
    definingClass = "Lygffpsehbd/p50/e;",
    name = "b",
    parameters = emptyList(),
    returnType = "Z",
)

private val RateAppShowFingerprint = Fingerprint(
    definingClass = "Lygffpsehbd/p50/e;",
    name = "c",
    parameters = listOf("Ladvanced/scientific/calculator/calc991/plus/main/BoardCameraActivity;"),
    returnType = "V",
)

@Suppress("unused")
val calc991DisableRatePromptPatch = patch(
    name = "Disable rate app prompt",
    description = "Stops the RateThisApp prompt from appearing on launch and makes the " +
        "\"Rate the app\" drawer action a no-op; no RateThisApp preferences are written.",
    default = true,
) {
    compatibleWith(CALC991_COMPATIBILITY, CALC991_APKS_COMPATIBILITY)
    dependsOn(pairIpBypassPatch)

    execute {
        RateAppInitFingerprint.matchSingle().method.addInstructions(0, "return-void")
        RateAppShouldPromptFingerprint.matchSingle().method.addInstructions(
            0,
            "const/4 v0, 0x0\nreturn v0",
        )
        RateAppShowFingerprint.matchSingle().method.addInstructions(0, "return-void")
    }
}
