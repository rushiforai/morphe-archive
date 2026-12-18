package app.morphe.patches.lightroom

import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// PATCH INTERNO AGREGADOR (sem nome): remove o Pairip completamente e restaura
// os métodos virtualizados. Não aparece no Manager; é puxado pelos patches
// visíveis via dependsOn (docs/patcher-notes.md §19).
// ============================================================================

internal val lightroomPairipStripPatch = bytecodePatch {
    dependsOn(
        lightroomPairipResourcesPatch,
        lightroomPairipManifestPatch,
        lightroomPairipBytecodePatch,
    )
}
