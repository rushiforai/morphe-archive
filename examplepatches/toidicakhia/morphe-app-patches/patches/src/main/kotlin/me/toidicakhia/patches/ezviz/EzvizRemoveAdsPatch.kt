package me.toidicakhia.patches.ezviz

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.EZVIZ_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.EZVIZ_XAPK_COMPATIBILITY

@Suppress("unused")
val ezvizRemoveAdsPatch = bytecodePatch(name = "Remove ads",
    description = "Removes banner, splash and app-open ads.", default = true) {
    compatibleWith(EZVIZ_COMPATIBILITY, EZVIZ_XAPK_COMPATIBILITY)
    dependsOn(ezvizSignatureCheckPatch)

    execute {
        EzvizAdsSwitchFingerprint.match().method.returnEarly(false)
        EzvizHotSplashAdsFingerprint.match().method.returnEarly(false)
    }
}
