package app.template.patches.esewa.httplogs

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_ESEWA

@Suppress("unused")
val unredactHttpLogsPatch = patch(
    name = "Unredact HTTP logs",
    description = "Stops adding header names to the HTTP logging redaction set. " +
        "This exposes tpin, token and Authorization values in logs and is a security risk.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ESEWA)

    execute {
        HttpLoggingInterceptorRedactionFingerprint.method.returnEarly()
    }
}
