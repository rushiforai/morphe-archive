package com.nth.patches.wikiloc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.nth.patches.shared.misc.pairip.vmintegrity.bypassPairipIntegrityPatch
import com.nth.patches.wikiloc.microg.wikilocMicroGSupportPatch
import com.nth.patches.wikiloc.shared.WikilocConstants.COMPATIBILITY_WIKILOC

@Suppress("unused")
val wikilocPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks Wikiloc Premium membership features and integrates MicroG support.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WIKILOC)
    dependsOn(bypassPairipIntegrityPatch)
    dependsOn(wikilocMicroGSupportPatch)

    execute {
        WikilocLoggedUserIsPremiumFingerprint.method.returnEarly(true)
        WikilocUserDbGetPremiumFingerprint.method.returnEarly(true)
        WikilocOwnUserRepositoryIsPremiumFingerprint.method.returnEarly(true)
    }
}
