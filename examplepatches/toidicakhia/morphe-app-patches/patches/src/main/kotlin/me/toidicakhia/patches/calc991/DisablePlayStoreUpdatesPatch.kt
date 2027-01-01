package me.toidicakhia.patches.calc991

import me.toidicakhia.patches.shared.Constants.CALC991_APKS_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CALC991_COMPATIBILITY
import me.toidicakhia.patches.shared.disablePlayStoreUpdatesPatch

/**
 * Sets manifest `android:versionCode` to `Int.MAX_VALUE` so Google Play never
 * overwrites the patched calculator with a stock update, while returning the
 * genuine version code inside the app. Build-time only (not runtime-toggleable),
 * opt-in like the Locket/W3Schools/Claude variants.
 */
@Suppress("unused")
val calc991DisablePlayStoreUpdatesPatch = disablePlayStoreUpdatesPatch(
    name = "Disable Play Store auto-updates",
    description = "Sets manifest android:versionCode to Int.MAX_VALUE so Google Play " +
        "never overwrites patched Scientific Calculator 991+, while returning the " +
        "genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable).",
    default = false,
    compatibilities = listOf(CALC991_COMPATIBILITY, CALC991_APKS_COMPATIBILITY),
    packageName = "advanced.scientific.calculator.calc991.plus",
    mainActivityType = "Ladvanced/scientific/calculator/calc991/plus/main/GlobalClustererRowShapeEmphasizerActivity;",
    helperMethodPrefix = "calc991",
    extraDependencies = listOf(pairIpBypassPatch),
)
