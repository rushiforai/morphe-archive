package me.toidicakhia.patches.ezviz

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.EZVIZ_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.EZVIZ_XAPK_COMPATIBILITY

@Suppress("unused")
val ezvizHidePromosPatch = patch(
    name = "Hide promos & upsells",
    description = "Blocks value-add popups, cloud trial prompts and the app rating dialog.",
    default = true,
) {
    compatibleWith(EZVIZ_COMPATIBILITY, EZVIZ_XAPK_COMPATIBILITY)

    execute {
        EzvizValueAddCheckFingerprint.match().method.returnEarly()
        EzvizValueAddShowFingerprint.match().method.returnEarly()
        EzvizHomeValueAddDialogFingerprint.match().method.returnEarly()
        EzvizCloudTryDialogFingerprint.match().method.returnEarly()
        EzvizAppRatingPredicateFingerprint.match().method.returnEarly(false)
    }
}
