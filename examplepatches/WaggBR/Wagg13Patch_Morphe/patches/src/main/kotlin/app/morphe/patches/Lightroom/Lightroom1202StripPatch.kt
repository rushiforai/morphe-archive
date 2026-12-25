package app.morphe.patches.lightroom

import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// PATCH INTERNO AGREGADOR (sem nome) — Lightroom 12.1.02 SAMSUNG STORE ONLY.
//
// O build da Galaxy Store nao tem PairIP (sem com/pairip, sem
// libpairipcore.so): este agregador existe so pelo suplemento de manifesto
// GmsCore (lightroomPairipManifestPatch, herdado da 12.0.11). O bytecode
// patch e gracioso (pula tudo que nao existe neste build).
// NAO aplicar no build APKMirror/Play da 12.1.02: aquele tem PairIP nativo
// (1469 slots GOT virtualizados) e o app nao abre re-assinado.
// ============================================================================

internal val lightroom1202PairipStripPatch = bytecodePatch {
    compatibleWith(LightroomCompatibility.LIGHTROOM_12_1_02_SAMSUNG)
    dependsOn(
        lightroomPairipManifestPatch,
        lightroom1202PairipBytecodePatch,
    )
}
