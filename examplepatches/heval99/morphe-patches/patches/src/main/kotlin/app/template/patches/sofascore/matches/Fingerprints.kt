package app.template.patches.sofascore.matches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

private const val EVENT = "Lcom/sofascore/model/mvvm/model/Event;"

// Whether a match belongs to a day given in epoch seconds (26.12.07: vt9.w): a static helper that lets a running
// match stay on today's list. Kept model calls in order; the class and method names are R8's.
internal object MatchDayCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(EVENT, "J"),
    filters = listOf(
        methodCall(definingClass = EVENT, name = "getEndTimestamp"),
        methodCall(definingClass = "Lcom/sofascore/model/mvvm/model/StatusKt;", name = "getONGOING_STATUS_TYPES"),
        methodCall(definingClass = "Lcom/sofascore/model/mvvm/model/Status;", name = "getType"),
        methodCall(definingClass = EVENT, name = "getStartTimestamp"),
    ),
)
