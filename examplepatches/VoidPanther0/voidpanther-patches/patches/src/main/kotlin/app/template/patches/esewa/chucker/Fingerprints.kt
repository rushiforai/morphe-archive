package app.template.patches.esewa.chucker

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/*
 * NetworkDebugChecker.a()Z reads the "isNetworkDebuggingEnabled" preference.
 * Its consumer adds the Chucker interceptor only when it is true.
 */
object NetworkDebugCheckerFingerprint : Fingerprint(
    definingClass = "Lcom/esewa/core/utility/NetworkDebugChecker;",
    name = "a",
    returnType = "Z",
    filters = listOf(
        string("isNetworkDebuggingEnabled"),
        methodCall(
            definingClass = "Landroid/content/SharedPreferences;",
            name = "getBoolean",
        ),
    ),
)
