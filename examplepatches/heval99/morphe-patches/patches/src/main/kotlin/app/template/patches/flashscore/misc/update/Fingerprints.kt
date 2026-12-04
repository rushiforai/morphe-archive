package app.template.patches.flashscore.misc.update

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string

// The Play in-app update manager's getAppUpdateInfo() (R8-renamed, lys.a() in 26.12.1): the Play
// Core "requestUpdateInfo(%s)" log call, then a Task for the result. The log text is the head of a
// longer format string, so it is matched with CONTAINS (an exact match finds nothing). The same text
// sits in a void Runnable (wdt.a()V), which the Task return type and the empty parameter list rule out.
internal object AppUpdateInfoFingerprint : Fingerprint(
    returnType = "Lcom/google/android/gms/tasks/Task;",
    parameters = listOf(),
    filters = listOf(string("requestUpdateInfo(%s)", StringComparisonType.CONTAINS)),
)
