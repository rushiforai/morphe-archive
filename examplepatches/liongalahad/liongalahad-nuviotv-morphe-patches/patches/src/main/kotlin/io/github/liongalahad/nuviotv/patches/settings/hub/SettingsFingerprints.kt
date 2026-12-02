package io.github.liongalahad.nuviotv.patches.settings.hub

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall

/** The first ordinal drives category visibility. The following titles identify the rail. */
internal object SettingsScreenFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Enum;", name = "ordinal", returnType = "I"),
        literal(0x7f110aae), // settings_experience
        literal(0x7f110aad), // settings_debug
        literal(0x7f110025)  // about_title
    )
)

internal object ExperienceSettingsHeaderFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(literal(0x7f110a8a), literal(0x7f110604))
)

internal object ExperienceSettingsCardFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = List(3) { "Ljava/lang/Object;" },
    filters = listOf(literal(0x7f110603), literal(0x7f110605), literal(0x7f110600)),
    custom = { _, classDef -> "Lkotlin/jvm/functions/Function3;" in classDef.interfaces }
)
