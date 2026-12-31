package app.yair.patches.mysudo.shared

import app.morphe.patcher.Fingerprint

/** The first code of the app that runs. */
object AppOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/anonyome/mysudo/App;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

/** Kotlin's Unit, which suspend functions return when they have nothing to return. */
internal const val UNIT = "Laxi;->a:Laxi;"
