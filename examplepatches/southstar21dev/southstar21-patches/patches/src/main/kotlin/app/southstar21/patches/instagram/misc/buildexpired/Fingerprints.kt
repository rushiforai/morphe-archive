@file:Suppress("ktlint:standard:filename")

package app.southstar21.patches.instagram.misc.buildexpired

import app.morphe.patcher.Fingerprint

/**
 * The lockout manager is handed the build's age in days as its int parameter, and shows the
 * popup once that reaches 7 or 14 depending on its flags. Its constructor ends with that int and
 * two flags; the objects before them change between versions (459 dropped a Handler).
 */
internal object SnoozeExpirationManagerInitFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        strings = listOf("snooze_expiration_lockout_manager"),
        returnType = "Z",
    ),
    name = "<init>",
    custom = { method, _ ->
        method.parameterTypes.map { it.toString() }.takeLast(3) == listOf("I", "Z", "Z")
    },
)
