package app.template.patches.adguard.update

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string

/*
 * ApplicationUpdateManager's result is a sealed UpdateInfo with three cases, all Kotlin data
 * objects/classes whose toString is a stable literal: FailedToCheckForUpdates, UpToDate and
 * Available(...). R8 rotates their names every release (4.16.2 phone: i/d$d$a, i/d$d$b,
 * i/d$d$c); the TV build of the same version has a second, unrelated "UpToDate" toString, so the
 * patch takes the UpToDate class that shares FailedToCheckForUpdates' superclass.
 */

/** UpdateInfo.FailedToCheckForUpdates.toString(). */
internal val FailedToCheckForUpdatesToString = Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    name = "toString",
    strings = listOf(string("FailedToCheckForUpdates", StringComparisonType.EQUALS)),
)

/** Every toString() that returns exactly "UpToDate" (one of them is UpdateInfo.UpToDate). */
internal val UpToDateToString = Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    name = "toString",
    strings = listOf(string("UpToDate", StringComparisonType.EQUALS)),
)
