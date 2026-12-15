package app.brokenn.patches.oxford.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

internal object BootPreferencesFingerprint : Fingerprint(
    name = "onCreate",
    returnType = "V",
    filters = listOf(
        string("KEY_IN_APP_PURCHASED"),
        string("purchased_preference"),
    ),
    custom = { _, classDef -> classDef.superclass == "Landroid/app/Application;" },
)
