package app.morphe.patches.docubay.content

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnBoxedBooleanEarly
import app.morphe.patches.docubay.shared.Constants.COMPATIBILITY_DOCUBAY
import app.morphe.patches.docubay.shared.morphe.com.epic.docubay.model.contentDetails.Episode
import app.morphe.patches.docubay.shared.morphe.com.epic.docubay.model.contentDetails.SeasonData
import app.morphe.patches.docubay.shared.morphe.com.epic.docubay.model.contentDetails.ShowDetails
import app.morphe.patches.docubay.shared.morphe.com.epic.docubay.model.docuByte.DocuByteContent
import app.morphe.patches.docubay.shared.morphe.com.epic.docubay.model.relatedContent.RelatedContentModel

val freeContentPatch =
    patch(
        name = "Free content",
        description = "Marks content as free.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_DOCUBAY)

        execute {
            Episode.GetPremiumFingerprint
                .matchSingle()
                .method
                .returnBoxedBooleanEarly(false)

            SeasonData.GetPremiumFingerprint
                .matchSingle()
                .method
                .returnBoxedBooleanEarly(false)

            ShowDetails.GetPremiumFingerprint
                .matchSingle()
                .method
                .returnBoxedBooleanEarly(false)

            DocuByteContent.GetPremiumFingerprint
                .matchSingle()
                .method
                .returnBoxedBooleanEarly(false)

            RelatedContentModel.GetPremiumFingerprint
                .matchSingle()
                .method
                .returnBoxedBooleanEarly(false)
        }
    }
