package io.github.slyakotdev.patches.childgrowthtracker.pro

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.string

/** Compose group key opened around the product list of the "Available Upgrades" section. */
internal const val CATALOG_GROUP_KEY = -0x62b57b19

/**
 * Content of the Upgrades screen, a three-parameter composable lambda
 * (`qn6.invoke` in A.2026.11.12, `fc7.invoke` in A.2026.12.15).
 */
internal object UpgradesScreenFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        string("purch_error_msg"),
        literal(CATALOG_GROUP_KEY),
    ),
)
