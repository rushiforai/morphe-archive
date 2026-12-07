package app.likith007.patches.bizom

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

private const val SETTINGS_GLOBAL = "Landroid/provider/Settings\$Global;"

/**
 * Bizom Next is obfuscated, so its checks are matched by the stable Android APIs and
 * setting names they use instead of by class or method names.
 */
internal object DeveloperSettingsFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("development_settings_enabled"),
        methodCall(
            definingClass = SETTINGS_GLOBAL,
            name = "getInt",
            returnType = "I",
        ),
    ),
)
