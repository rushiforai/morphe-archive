package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val ramblerVoiceOrbPatch = bytecodePatch(
    name = "Rambler Voice Toolbar",
    description = "Adds a movable Floating Voice Toolbar & Shrinkable Circular Rambler+ Orb " +
        "(drag anywhere on screen, Horizontal or Vertical pill layout, animated perimeter waveform " +
        "border reacting live to voice RMS & processing states, GTA 5-style hold-and-slide radial " +
        "selection wheel for languages, expand/full keyboard, and zero bottom popup overlay), " +
        "replaces Seamless voice typing, and compacts the legacy 4-square grid menu " +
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
