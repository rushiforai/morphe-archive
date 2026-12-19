package app.template.patches.livescore.misc.time

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COMPATIBILITY_LIVESCORE
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.misc.exacttimes.EXACT_TIMES
import app.template.patches.shared.misc.exacttimes.EXACT_TIMES_EXTENSION
import app.morphe.patcher.util.smali.ExternalLabel

// 2026-12-15, 10.6: LiveScore formats relative times itself (its DateUtils relative-time calls are all
// in the bundled Zendesk chat). Two formatters cover the feed, aggregated news, live summary cards,
// tipsters, tweets and the Watch tab; both now return the exact time first. Items older than a week
// already showed a date. Not covered: YouTube video cards, which get pre-bucketed "x min ago" values
// without the timestamp. Match minutes and kickoff times do not use these formatters.
@Suppress("unused")
val exactTimesPatch = bytecodePatch(
    name = "Exact times",
    description = "Shows real dates and times instead of times like \"5m ago\".",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LIVESCORE)
    extendWith(EXACT_TIMES_EXTENSION)

    execute {
        // static (Context, J): p0 = Context, p1/p2 = time.
        ElapsedTimeFingerprint.method.returnExactFirst(parameterRegisters = 3, call = "{ p0 .. p2 }", descriptor = "(Landroid/content/Context;J)")
        // instance (J): p0 = this, p1/p2 = time; the extension takes the app's Context.
        WatchVideoTimeFingerprint.method.returnExactFirst(parameterRegisters = 3, call = "{ p1 .. p2 }", descriptor = "(J)")
    }
}

private fun MutableMethod.returnExactFirst(parameterRegisters: Int, call: String, descriptor: String) {
    if (implementation!!.registerCount <= parameterRegisters) {
        throw PatchException("Exact times: $definingClass->$name has no free register")
    }
    // v0 is a local that the stock code writes before it reads it.
    addInstructionsWithLabelsChecked(
        0,
        """
            invoke-static/range $call, $EXACT_TIMES->exact${descriptor}Ljava/lang/String;
            move-result-object v0
            if-eqz v0, :stock
            return-object v0
        """,
        ExternalLabel("stock", getInstruction(0)),
    )
}
