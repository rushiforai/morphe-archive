package app.fyfix.patches.vneditor.misc

import app.morphe.patcher.Fingerprint

/*
 * Fingerprints for the export-success flow and the shared ad layout.
 * All matches are structural (stable class names or persistent UI strings)
 * so they survive R8 renames across app updates.
 */

/** ExportSuccessActivity.onCreate — shows ReviewEvaluateDialog after export. */
object ExportReviewDialogFingerprint : Fingerprint(
    definingClass = "Lcom/frontrow/common/ui/export/ExportSuccessActivity;",
    name = "onCreate",
    strings = listOf("ReviewEvaluateDialog"),
)

/**
 * ExportAdSectionConfig constructor — hardcodes the guidance tips banner text.
 * Parameter p5 is showGuidanceBanner (written to field e).
 */
object ExportGuidanceBannerFingerprint : Fingerprint(
    strings = listOf("Enhance your videos with simple, inspiring tips"),
)

/** Shared ads host used by Projects / Create / Export banners. */
object SetupAdsBeanListFingerprint : Fingerprint(
    definingClass = "Lcom/frontrow/common/widget/ads/BaseAdsLayout;",
    name = "setupAdsBeanList",
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
)
