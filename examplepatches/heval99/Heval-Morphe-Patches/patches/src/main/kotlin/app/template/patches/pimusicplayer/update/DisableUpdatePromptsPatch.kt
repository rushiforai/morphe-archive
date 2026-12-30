package app.template.patches.pimusicplayer.update

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_PIMUSICPLAYER

internal const val PI_UPDATE_SWITCH = "show_in_app_update"

// The remote switch for the optional Google Play update dialog (n0.x0). The main screen asks it before it starts the updater.
internal object UpdateSwitchFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf(PI_UPDATE_SWITCH),
)

@Suppress("unused")
val disableUpdatePromptsPatch = bytecodePatch(
    name = "Disable update prompts",
    description = "Disables the optional update prompt.",
) {
    compatibleWith(COMPATIBILITY_PIMUSICPLAYER)

    execute { UpdateSwitchFingerprint.method.returnEarly(false) }
}
