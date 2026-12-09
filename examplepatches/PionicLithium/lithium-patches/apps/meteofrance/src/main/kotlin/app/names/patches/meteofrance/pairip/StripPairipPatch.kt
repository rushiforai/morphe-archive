package app.names.patches.meteofrance.pairip

import app.morphe.patcher.patch.patch

internal val stripPairipPatch = patch(
    name = "Strip PairIP (bypass)",
    description = "Bypasses the PairIP signature and license checks, " +
        "redirects StartupLauncher, and replaces libpairipcore.so.",
    default = false,
) {
    dependsOn(
        PairipResourcesPatch,
        NativeLibsPatch,
        BytecodePatch,
        ExtensionPatch,
    )
}
