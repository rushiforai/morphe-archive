package app.template.patches.camscanner.watermark

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.camscanner.WatermarkHiddenFingerprint
import app.template.patches.shared.Constants.COMPATIBILITY_CAMSCANNER

/**
 * ShareRightsUtil.checkWatermarkHidden is the single decision point read by the PDF export,
 * SharePdf and PdfEditingActivity. Returning true hides the "Scanned with CamScanner" mark
 * without touching the native PDF engine.
 */
@Suppress("unused")
val removeWatermarkPatch = bytecodePatch(
    name = "Remove PDF watermark",
    description = "Stops the Scanned with CamScanner watermark from being drawn into PDFs.",
) {
    compatibleWith(COMPATIBILITY_CAMSCANNER)

    execute {
        WatermarkHiddenFingerprint.method.returnEarly(true)
    }
}
