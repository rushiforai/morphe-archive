package app.godusopp.patches.websankul.watermarks

import app.godusopp.patches.websankul.shared.Constants
import app.godusopp.patches.websankul.shared.patchMethodInClass
import app.godusopp.patches.websankul.shared.returnBooleanEarly
import app.godusopp.patches.websankul.shared.returnVoidEarly
import app.morphe.patcher.patch.patch

private const val CONFIG_HELPER = "Lcom/appx/core/helper/ConfigHelper;"
private const val BASE_PDF_ACTIVITY = "Lcom/appx/core/activity/BasePdfFileRendererActivity;"
private const val TEST_ACTIVITY = "Lcom/appx/core/activity/TestActivity;"

/**
 * Hides floating user-info watermark overlays across PDF viewers, video players, and tests.
 */
@Suppress("unused")
val hideWatermarksPatch = patch(
    name = "Hide video and PDF watermarks",
    description = "Hides floating watermark overlays in course videos, live streams, PDF viewers, and tests.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_WEBSANKUL)

    execute {
        // Force ConfigHelper watermark toggles to false so players & PDF viewers take their hide branch.
        listOf(
            "getWaterMarkForVideos",
            "getPdfWatermark",
            "getEnabelWaterMarkInSscUITest",
        ).forEach { getter ->
            patchMethodInClass(CONFIG_HELPER, getter, emptyList(), "Z") {
                it.returnBooleanEarly(false)
            }
        }

        // Prevent custom server-styled PDF watermarks or test watermarks from appearing.
        patchMethodInClass(
            BASE_PDF_ACTIVITY,
            "setCustomWaterMarkStyle",
            listOf("Lcom/appx/core/model/pdfWaterMark/PdfWatermarkResponseModel\$Data;"),
            "V",
        ) { it.returnVoidEarly() }

        patchMethodInClass(TEST_ACTIVITY, "enableWaterMark", emptyList(), "V") {
            it.returnVoidEarly()
        }
    }
}
