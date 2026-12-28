package app.tikkamasalla.stremio.introskip

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.tikkamasalla.stremio.tryHook
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val CLOCK_CLASS = "Lapp/tikkamasalla/stremio/introskip/PlayerClock;"

/**
 * Brings Stremio 1.10+'s player clock ("current time" + "Ends at ...") to Stremio 1.6.12.
 * On 1.10.4+ (which already has a built-in player clock), StartStreamPlaybackFingerprint is absent
 * so this patch cleanly no-ops without error or duplicate overlays.
 */
@Suppress("unused")
val playerClockPatch = bytecodePatch(
    name = "Player clock",
    description = "Shows the current time and estimated finish time ('Ends at') in the player overlay on Stremio 1.6.12, matching the player clock built into newer Stremio TV versions.",
    default = true,
) {
    compatibleWith(Constants.STREMIO_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        val startStream = tryHook("PlayerFragment.startStreamPlayback of 1.6.12") {
            StartStreamPlaybackFingerprint.method
        } ?: return@execute

        // Reads p0 (PlayerFragment) and the stored StremioPlayer register without clobbering any register,
        // so execution order relative to IntroSkipPatch and PlayerTuningPatch never matters.
        val index = playerAssignedIndex(startStream)
        val stored = (startStream.implementation!!.instructions[index - 1] as TwoRegisterInstruction).registerA
        if (stored > 15) throw IllegalStateException("player register out of invoke range")
        startStream.addInstructions(
            index,
            "invoke-static {p0, v$stored}, $CLOCK_CLASS->onFragmentPlayerSet(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        tryHook("rows in the 1.6.12 settings screens") {
            hookReturnVoidWithThis(
                PreferencesFragmentOnCreatePreferencesFingerprint.method,
                "$CLOCK_CLASS->addSettingsRow(Landroidx/preference/PreferenceFragmentCompat;)V",
            )
        }
    }
}
