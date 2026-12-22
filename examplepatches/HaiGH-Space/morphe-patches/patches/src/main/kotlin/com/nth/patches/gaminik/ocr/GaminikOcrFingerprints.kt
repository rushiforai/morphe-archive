package com.nth.patches.gaminik.ocr

import app.morphe.patcher.Fingerprint

/**
 * Fingerprint matching OCR engine default selector.
 */
object GaminikOcrDefaultFingerprint : Fingerprint(
    returnType = "Lcom/gaminik/model/OcrEngineType;",
    parameters = emptyList(),
    strings = listOf("FastLocal", "AccurateLocal")
)
