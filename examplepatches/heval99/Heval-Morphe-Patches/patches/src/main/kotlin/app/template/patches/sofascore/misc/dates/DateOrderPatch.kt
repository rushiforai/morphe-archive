package app.template.patches.sofascore.misc.dates

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.SOFASCORE_DATE_ORDER
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls

/**
 * The "Date order" choice (stock is "Normal"): one option per order. Formatters the app already built
 * keep their pattern, so a restart is asked for.
 */
internal val DATE_ORDER_FEATURES: List<HevalFeature> = listOf(
    "day" to "Day first (31/12/2026)",
    "month" to "Month first (12/31/2026)",
    "year" to "Year first (2026-12-31)",
).map { (id, title) ->
    HevalFeature(
        id = "sofascore.date_order_$id",
        name = title,
        description = "Shows dates in this order.",
        category = SofascoreControlsCategory.DISPLAY,
        default = false,
        restartRequired = true,
        icon = "clock",
        choice = "Date order",
    )
}

// Every date skeleton the app uses goes through one lookup (DatePatternFingerprint). While a choice is
// on, that lookup is given the locale of a well-known date order, so "MMMd" becomes "d MMM" or "MMM d" and
// "yMMdd" becomes "dd/MM/y", "MM/dd/y" or "y-MM-dd". Only the pattern comes from that locale; names of
// months and days still use the phone's language. Dates the app builds from fixed patterns (SimpleDateFormat
// with a literal pattern, 80 call sites) are not covered.
@Suppress("unused")
val dateOrderPatch = bytecodePatch(
    name = "Date order",
    description = "Adds a setting to show dates in the order you choose.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch)

    execute {
        val lookup = DatePatternFingerprint.method
        if (lookup.implementation == null) throw PatchException("The date pattern lookup has no body")
        lookup.requireNoBranchTargetAt(0, "date order hook")
        // Static (String, Locale): the locale is the last parameter register.
        val locale = lookup.implementation!!.registerCount - 1
        lookup.addInstructionsChecked(
            0,
            """
                invoke-static/range { v$locale .. v$locale }, $SOFASCORE_DATE_ORDER->locale(Ljava/util/Locale;)Ljava/util/Locale;
                move-result-object v$locale
            """.trimIndent(),
        )

        DATE_ORDER_FEATURES.forEach { sofascoreControls.register(it) }
    }
}
