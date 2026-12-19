package app.template.patches.onefootball.misc.time

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_ONEFOOTBALL
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.misc.exacttimes.EXACT_TIMES
import app.template.patches.shared.misc.exacttimes.EXACT_TIMES_EXTENSION
import app.template.patches.shared.misc.exacttimes.redirectRelativeTimeCalls

// 2026-12-15, 15.153.1: news, video, transfer, search and bookmark times all come from
// DateUtils.getRelativeTimeSpanString, called directly from 23 first-party methods (bookmarks from an
// R8-named top-level class, so no package filter): 18 x (J), 1 x (Context, J), 4 x (J, J, J, I).
// Every call goes to ExactTimes; the (J, J, J, I) twin keeps day labels (minimum resolution of a day,
// DayFormatter's Today / Tomorrow / Yesterday) as they are. Kickoff times, match minutes and match-day
// headers use formatDateTime and are not touched. The news widget has its own formatter, which now
// returns the exact time first.
@Suppress("unused")
val exactTimesPatch = bytecodePatch(
    name = "Exact times",
    description = "Shows real dates and times instead of times like \"5m ago\".",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ONEFOOTBALL)
    extendWith(EXACT_TIMES_EXTENSION)

    execute {
        val counts = redirectRelativeTimeCalls(listOf("L"))
        if ((counts["J"] ?: 0) == 0 || counts.values.sum() < 10) {
            throw PatchException("Exact times: expected the news and video relative-time calls, found $counts")
        }

        val widget = WidgetRelativeTimeFingerprint.method
        if (widget.implementation!!.registerCount <= 9) {
            throw PatchException("Exact times: the widget formatter has no free register")
        }
        // p0 = Context, p1/p2 = the item time; v0 is not read before stock code writes it.
        widget.addInstructionsWithLabelsChecked(
            0,
            """
                invoke-static/range { p0 .. p2 }, $EXACT_TIMES->exact(Landroid/content/Context;J)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :stock
                return-object v0
            """,
            ExternalLabel("stock", widget.getInstruction(0)),
        )
    }
}
