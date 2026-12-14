package com.nth.patches.gaminik.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.nth.patches.gaminik.fingerprints.GaminikOcrDefaultFingerprint
import com.nth.patches.gaminik.shared.GaminikConstants.COMPATIBILITY_GAMINIK

@Suppress("unused")
val gaminikOcrPatch = patch(
    name = "Offline & Local OCR Default",
    description = "Defaults OCR engine to local on-device ML Kit (FastLocal/AccurateLocal) for reliable offline translation and text recognition.",
    default = false
) {
    compatibleWith(COMPATIBILITY_GAMINIK)
    dependsOn(gaminikBypassSecurityPatch)

    execute {
        try {
            GaminikOcrDefaultFingerprint.method.addInstructions(
                0,
                """
                    sget-object v0, Lcom/gaminik/model/OcrEngineType;->FastLocal:Lcom/gaminik/model/OcrEngineType;
                    return-object v0
                """.trimIndent()
            )
        } catch (_: Throwable) {
            // Ignore if method signature varies
        }
    }
}
