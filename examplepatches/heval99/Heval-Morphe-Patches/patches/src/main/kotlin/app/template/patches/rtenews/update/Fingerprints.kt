package app.template.patches.rtenews.update

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

// What the server says about the newest version. toString() names its fields.
internal object AppUpdateInfoFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("AppUpdateInfo(isForced=", StringComparisonType.STARTS_WITH)),
)

// Compares the installed version with that; its answer is the update dialog to show, or null.
internal object UpdateCheckFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("0.0.0", "v1", "v2"),
    filters = listOf(methodCall(definingClass = "Landroid/content/pm/PackageManager;", name = "getPackageInfo")),
)
