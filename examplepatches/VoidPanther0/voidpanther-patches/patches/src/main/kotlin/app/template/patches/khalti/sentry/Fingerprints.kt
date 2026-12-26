package app.template.patches.khalti.sentry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

/*
 * Single writer of SentryOptions.dsn. The DSN arrives from Dart through
 * SentryFlutterPlugin; leaving it null disables event delivery without
 * touching plugin registration or method channels.
 */
object SentrySetDsnFingerprint : Fingerprint(
    definingClass = "Lio/sentry/SentryOptions;",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/String;", name = "trim"),
        fieldAccess(
            definingClass = "this",
            name = "dsn",
            type = "Ljava/lang/String;",
            opcode = Opcode.IPUT_OBJECT,
        ),
    ),
)
