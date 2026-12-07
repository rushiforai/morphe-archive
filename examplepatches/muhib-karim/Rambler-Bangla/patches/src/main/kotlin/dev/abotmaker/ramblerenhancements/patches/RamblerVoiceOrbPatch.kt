package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val ramblerVoiceOrbPatch = bytecodePatch(
    name = "Rambler Voice Toolbar",
    description = "Unlocks Gboard's built-in horizontal & vertical Voice Toolbar in the classic " +
        "grid menu, fixes Rambler+ dictation inside the Voice Toolbar (prevents " +
        "VoiceKeyboardFacilitator from cancelling VOICE -> RAMBLER transitions), and hides the " +
        "permanent 'Hold and drag to customize' banner so all toolbar icons fit on one screen " +
        "(verified on 18.5.4; compatible with newer Gboard builds).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        ramblerVoiceOrbResourcePatch,
    )

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.VOICE_ORB)
    }
}
