package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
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
        gate(HomeSettings.usageOnHome) {
            createUsageCard.after { HomeUsage.onCreated(thisObject) }
            usageLoaded.after { HomeUsage.onLoaded(thisObject, paramOfType(USAGES)) }
        }
        log.info("Home usage: ${createUsageCard.descriptor} places the tariff and add-ons on the home screen.")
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
        gate(OtherSettings.usedAmounts) {
            createUsageBar.before { UsedAmount.beginBar(paramOfType(DETAILED_PACKAGE)) }
            createUsageBar.after { UsedAmount.endBar() }
            // The first text is what is left and the second the total, as the bar's toString lists them.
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

        gate(OtherSettings.usageColors) {
            createUsageFillContent.before {
                paramOfType(Type.Long).assign(UsageColors.glow(paramOfType(Type.Float), paramOfType(Type.Long)))
            }
            // The fill creates its gradient right away, so the extension knows which gradient belongs to a bar.
            usageFill.before { UsageColors.beginFill(paramOfType(progressStyle.descriptor).fieldOfType(Type.Long)) }
            usageFill.after { UsageColors.endFill() }
            createGradient.before {
                whenTrue(UsageColors.isFilling()) {
                    fun box(color: ValueRef) = newInstance(boxColor.owner, boxColor.proto, color)
                    paramOfType(LIST).assign(
                        UsageColors.gradient(box(UsageColors.fillStart()), box(UsageColors.fillEnd())),
                    )
                }
            }
        }
        log.info("Usage colors: ${createUsageFillContent.descriptor} glows from green to red by what is left.")
        log.info("Usage colors: ${usageFill.descriptor} gets the same colors from ${createGradient.descriptor}.")

        // The unlimited bars play an animation from the app's raw resources, which Lottie opens by id.
        val rawFiles = bytecode.redirectCalls("android.content.res.Resources", "openRawResource", UsageColors.openRawResource)
        check(rawFiles > 0) { "The app opens no raw resources" }
        log.info("Usage colors: $rawFiles calls open raw resources, which give the unlimited bars a green animation.")
    }
}
