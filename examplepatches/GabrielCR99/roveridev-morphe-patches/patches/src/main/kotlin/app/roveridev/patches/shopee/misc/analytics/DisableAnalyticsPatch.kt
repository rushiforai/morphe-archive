/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.patches.shopee.misc.analytics

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.roveridev.patches.shared.Constants.SHOPEE_BR
import app.roveridev.patches.shared.putMetaData
import app.roveridev.patches.shopee.ShopeeAttachBaseContextFingerprint
import app.roveridev.patches.shopee.misc.settings.patchesMenuPatch
import app.roveridev.patches.shopee.misc.network.networkHookPatch

/** The documented manifest switches of the Firebase and Facebook SDKs. */
private val SDK_FLAGS = mapOf(
    "firebase_analytics_collection_deactivated" to "true",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
)

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Stops usage tracking by Shopee's own trackers, AppsFlyer, Firebase Analytics " +
        "and Facebook App Events.",
) {
    compatibleWith(SHOPEE_BR)

    dependsOn(networkHookPatch, patchesMenuPatch)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            SDK_FLAGS.forEach { (name, value) -> manifest.putMetaData(name, value) }
        }

        ShopeeAttachBaseContextFingerprint.method.addInstruction(
            0,
            "invoke-static { p1 }, Lapp/roveridev/extension/shopee/analytics/Analytics;->disable(Landroid/content/Context;)V",
        )
    }
}
