package app.bettercord.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string

/**
 * Credit: Sunbird's Morphe launcher patch (sunbird-tools/morphe-patches,
 * patches/src/main/kotlin/tools/sunbird/patches/LauncherPatch.kt) fingerprints the same
 * method and forces it to return true. This patch is the inverse: it forces the launcher
 * decision to return false so Discord stays on the classic React Native client. Both
 * projects are GPL-3.0.
 */
private object StayOnClassicDiscordFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(string("Phoenix didn't stay up for ", StringComparisonType.STARTS_WITH)),
)

@Suppress("unused")
val stayOnClassicDiscordPatch = bytecodePatch(
    name = "Stay on classic Discord",
    description = "Blocks Discord from switching the classic React Native client into Phoenix on restart, " +
        "so Bettercord's classic settings and features remain available without clearing app storage. " +
        "Opt-in (off by default) so it never silently blocks 'Bettercord Phoenix Runtime & Hub (Lab)'. " +
        "Standalone classic-client lock (no Bettercord settings dependency).",
    default = false
) {
    compatibleWith(discord)
    section(CORE)
    execute {
        StayOnClassicDiscordFingerprint.method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
    }
}
