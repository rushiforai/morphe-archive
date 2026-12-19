package app.template.patches.fotmob.misc.time

import app.morphe.patcher.patch.PatchException
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.samsung.redirectCalls
import java.util.logging.Logger

internal const val FOTMOB_HOUR_FORMAT = "Lapp/template/extension/fotmob/HourFormat;"

internal val TIME_24_HOUR = HevalFeature(
    id = "fotmob.time_24_hour",
    name = "24-hour time",
    description = "Shows match times on a 24-hour clock whatever your phone is set to.",
    category = FotMobControlsCategory.DISPLAY,
    default = false,
    icon = "clock",
)

/**
 * The framework calls that decide between the 12- and 24-hour clock in FotMob, as class to
 * "name(params)return". Each one is redirected on its own so a missing kind can be reported.
 */
internal val TIME_FORMAT_CALLS = listOf(
    "Landroid/text/format/DateFormat;" to "is24HourFormat(Landroid/content/Context;)Z",
    "Landroid/text/format/DateFormat;" to "getTimeFormat(Landroid/content/Context;)Ljava/text/DateFormat;",
    "Landroid/text/format/DateUtils;" to "formatDateTime(Landroid/content/Context;JI)Ljava/lang/String;",
)

// A Heval Controls feature, off by default (2026-12-18, port of Sofascore's 24-hour time). Every app call
// (not the Heval extensions) to the three framework methods that pick the clock goes to the same-named static
// of HourFormat with the same registers, found by the framework reference so R8 renames do not matter
// (245: is24HourFormat in 5 methods, getTimeFormat in 19, formatDateTime in 27). While the switch is on
// is24HourFormat answers true, getTimeFormat returns the locale's "Hm" pattern (the framework asks its own
// is24HourFormat inside, which the redirect does not reach), and formatDateTime adds FORMAT_24HOUR when it
// shows a time and the caller chose no clock; otherwise each returns the framework's answer.
// Not changed on purpose: the fixed 12-hour patterns in gson's default date adapter (245: gn7.D, "h:mm a")
// and its SQL time adapter (hrd, "hh:mm:ss a") serialise data, not labels; the time zone notice (zec) uses
// java.text.DateFormat.getTimeInstance, which follows the locale only.
@Suppress("unused")
val twentyFourHourTimePatch = fotMobControls.featurePatch(
    TIME_24_HOUR,
    default = false,
) {
    classDefBy(FOTMOB_HOUR_FORMAT)

    // One redirect per method. A kind an update no longer calls is only logged (the smoke test asserts all
    // three on the supported version); the patch fails only when no clock call is left at all.
    var total = 0
    for ((owner, shape) in TIME_FORMAT_CALLS) {
        val moved = redirectCalls(FOTMOB_HOUR_FORMAT, mapOf(owner to setOf(shape)))
        if (moved == 0) logger.warning("24-hour time: no $owner->$shape call found; that kind stays stock")
        total += moved
    }
    if (total == 0) throw PatchException("24-hour time: no clock call found")
}

private val logger = Logger.getLogger("TwentyFourHourTime")
