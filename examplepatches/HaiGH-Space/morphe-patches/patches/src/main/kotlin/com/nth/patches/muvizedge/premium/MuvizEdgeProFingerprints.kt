package com.nth.patches.muvizedge.premium

import app.morphe.patcher.Fingerprint

/**
 * Target fingerprints for Muviz Edge (com.sparkine.muvizedge) Pro unlock.
 */

// Matches lh.c(String) -> boolean which checks if all_access_pass or a specific pack is unlocked
internal object MuvizEdgeIsProFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("all_access_pass"),
    isStatic = true
)

// Matches lh.<clinit>()V static initializer
internal object MuvizEdgeInitPacksFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("aod_freedom_pack", "particles_pack", "color_freedom_pack"),
    isStatic = true
)
