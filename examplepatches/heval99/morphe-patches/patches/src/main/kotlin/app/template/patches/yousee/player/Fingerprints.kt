package app.template.patches.yousee.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string

// The state of the "next episode" banner. toString() names its fields.
internal object BingeViewStateFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("BingeViewState(auto=", StringComparisonType.STARTS_WITH)),
)
