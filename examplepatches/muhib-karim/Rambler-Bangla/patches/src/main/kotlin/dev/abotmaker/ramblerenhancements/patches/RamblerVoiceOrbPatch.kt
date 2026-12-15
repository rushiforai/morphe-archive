package dev.abotmaker.ramblerenhancements.patches

@Suppress("unused")
val ramblerVoiceOrbPatch = ramblerFeaturePatch(
    name = "Rambler Voice Toolbar",
    description = "Adds a movable Floating Voice Toolbar & Shrinkable Circular Rambler+ Orb " +
        "(live Gboard keyboard theme sync, drag anywhere on screen, Horizontal or Vertical pill " +
        "layout, contextual mini Backspace chip beside the Orb, customizable animated perimeter " +
        "waveform border across 26 styles, GTA 5-style hold-and-slide radial selection wheel with " +
        "optional quick Undo & Enter, real EN & Bangla InputConnection voice commands, and zero " +
        "bottom popup overlay), and compacts the legacy 4-square grid menu (verified on 18.5.4; " +
        "compatible with newer Gboard builds).",
    feature = RamblerFeature.VOICE_ORB,
    ramblerVoiceOrbResourcePatch,
)
