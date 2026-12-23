package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.section
import dev.syrup.tekelsilen.extension.bindings.HappyPage
import dev.syrup.tekelsilen.extension.bindings.WheelCard
import dev.syrup.tekelsilen.vodafone.settings.HomeSettings
import dev.syrup.tekelsilen.vodafone.settings.OtherSettings
import dev.syrup.tekelsilen.vodafone.settings.VodafoneStrings

val wheelOnHome = patch(PatchStrings.wheelOnHome) {
    description(PatchStrings.wheelOnHomeDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionHome, HomeSettings.wheelOnHome))

    dependsOn(appLinks)

    execute {
        gate(HomeSettings.wheelOnHome) { createBill.after { WheelCard.add(thisObject) } }
        log.info("Gift wheel: ${createBill.descriptor} adds the card next to the bill.")
    }
}

val skipHappyAnimation = patch(PatchStrings.skipHappyAnimation) {
    description(PatchStrings.skipHappyAnimationDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionOther, OtherSettings.skipHappyAnimation))

    execute {
        // The extension also darkens the page, so it runs whether or not the animation is skipped.
        pageStarted.before { HappyPage.onPageStarted(param(0), param(1)) }
        log.info("Happy: ${pageStarted.descriptor} skips the welcome animation.")
    }
}
