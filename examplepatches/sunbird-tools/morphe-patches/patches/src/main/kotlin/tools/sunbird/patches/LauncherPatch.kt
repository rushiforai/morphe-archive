package tools.sunbird.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string

/**
 * Discord's launcher picks Phoenix or the React Native client, and falls back to React Native on
 * builds and accounts outside the rollout. Sunbird's patcher makes it return true, as `dex.rs` does.
 */
private object PhoenixLauncherFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(string("Phoenix didn't stay up for 3 launches", StringComparisonType.STARTS_WITH)),
)

internal val launcherPatch = bytecodePatch(
    description = "Makes Discord always start Phoenix.",
) {
    execute {
        PhoenixLauncherFingerprint.method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}
