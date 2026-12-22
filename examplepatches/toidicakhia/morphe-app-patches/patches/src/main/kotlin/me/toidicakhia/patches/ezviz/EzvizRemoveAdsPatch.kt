package me.toidicakhia.patches.ezviz

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.EZVIZ_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.EZVIZ_XAPK_COMPATIBILITY

@Suppress("unused")
val ezvizRemoveAdsPatch = patch(name = "Remove ads",
    description = "Removes banner, splash, app-open, reward video ads and the offer wall.", default = true) {
    compatibleWith(EZVIZ_COMPATIBILITY, EZVIZ_XAPK_COMPATIBILITY)
    dependsOn(ezvizSignatureCheckPatch)

    execute {
        EzvizAdsSwitchFingerprint.match().method.returnEarly(false)
        EzvizHotSplashAdsFingerprint.match().method.returnEarly(false)
        EzvizAdsRequestCheckFingerprint.match().method.returnEarly(false)
        EzvizOfferWallInitFingerprint.match().method.returnEarly()
    }
}
