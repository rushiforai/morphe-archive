package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import app.reseam.patch.dex.Opcode
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.section
import dev.syrup.tekelsilen.extension.bindings.HomeUsage
import dev.syrup.tekelsilen.extension.bindings.UsageColors
import dev.syrup.tekelsilen.extension.bindings.UsedAmount
import dev.syrup.tekelsilen.vodafone.settings.HomeSettings
import dev.syrup.tekelsilen.vodafone.settings.OtherSettings
import dev.syrup.tekelsilen.vodafone.settings.VodafoneStrings

val usageOnHome = patch(PatchStrings.usageOnHome) {
    description(PatchStrings.usageOnHomeDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionHome, HomeSettings.usageOnHome))
    dependsOn(appContext, appLinks)

    execute {
        val createCard = usageCard.method("<init>")
        gate(HomeSettings.usageOnHome) {
            createCard.after { HomeUsage.onCreated(thisObject) }
            usageLoaded.after { HomeUsage.onLoaded(thisObject, param(0)) }
        }
        log.info("Home usage: ${createCard.descriptor} places the tariff and add-ons on the home screen.")
        log.info("Home usage: ${usageLoaded.descriptor} fills them.")
    }
}

val showUsedAmounts = patch(PatchStrings.showUsedAmounts) {
    description(PatchStrings.showUsedAmountsDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionOther, OtherSettings.usedAmounts))
    dependsOn(appContext)

    execute {
        // The bar's fields are final, so its total is changed while the bar is created, from the package
        // that the app is creating it for.
        val createBar = usageBar.method("<init>")
        gate(OtherSettings.usedAmounts) {
            createUsageBar.before { UsedAmount.beginBar(param(0)) }
            createUsageBar.after { UsedAmount.endBar() }
            createBar.before { param(1).assign(UsedAmount.barTotal(param(1))) }
        }
        log.info("Used amounts: ${createUsageBar.descriptor} adds the used amount to the total of ${createBar.descriptor}.")
    }
}

val usageColors = patch(PatchStrings.usageColors) {
    description(PatchStrings.usageColorsDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionOther, OtherSettings.usageColors))

    execute {
        appEntry { UsageColors.install() }

        // The gradient's two colors are the only constants the fill reads; the first is where it starts.
        val gradient = usageFill.points("gradientColor") { opcode(Opcode.SGET_WIDE) }.all
        if (gradient.size != 2) error("The fill of the usage bars has ${gradient.size} colors, not 2")
        val createContent = usageFillContent.method("<init>")
        gate(OtherSettings.usageColors) {
            gradient[0].captureAs("start").after {
                capture("start").assign(UsageColors.fillStart(param(1).field(fillProgress), capture("start")))
            }
            gradient[1].captureAs("end").after {
                capture("end").assign(UsageColors.fillEnd(param(1).field(fillProgress), capture("end")))
            }
            createContent.before {
                paramOfType(Type.Long).assign(UsageColors.glow(paramOfType(Type.Float), paramOfType(Type.Long)))
            }
        }
        log.info("Usage colors: ${usageFill.descriptor} fills the bars from green to red by ${fillProgress.descriptor}.")
        log.info("Usage colors: ${createContent.descriptor} gives their glow the same color.")

        // The unlimited bars play an animation from the app's raw resources, which Lottie opens by id.
        val rawFiles = bytecode.redirectCalls("android.content.res.Resources", "openRawResource", UsageColors.openRawResource)
        if (rawFiles == 0) error("The app opens no raw resources")
        log.info("Usage colors: $rawFiles calls open raw resources, which give the unlimited bars a green animation.")
    }
}
