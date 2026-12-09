package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val ramblerVoiceOrbPatch = bytecodePatch(
    name = "Rambler Voice Toolbar",
    description = "Adds a movable Floating Voice Toolbar & Shrinkable Circular Rambler+ Orb " +
        "(live Gboard keyboard theme sync, drag anywhere on screen, Horizontal or Vertical pill " +
        "layout, contextual mini Backspace chip beside the Orb, customizable animated perimeter " +
        "waveform border across 16 styles, GTA 5-style hold-and-slide radial selection wheel with " +
        "optional quick Undo & Send, real EN & Bangla InputConnection voice commands, and zero " +
        "bottom popup overlay), keeps optional Google Seamless voice typing working cleanly, " +
        "and compacts the legacy 4-square grid menu (verified on 18.5.4; compatible with newer " +
        "Gboard builds).",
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
