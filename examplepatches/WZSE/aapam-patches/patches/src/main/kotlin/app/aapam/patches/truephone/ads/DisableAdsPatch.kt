package app.aapam.patches.truephone.ads

import app.aapam.patches.truephone.shared.AppFreeIsFreeTierFingerprint
import app.aapam.patches.truephone.shared.AppFreeShouldShowAdsFingerprint
import app.aapam.patches.truephone.shared.Constants
import app.aapam.patches.truephone.shared.IsActivationValidFingerprint
import app.aapam.patches.truephone.shared.SignatureCrcFingerprint
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly

private val AD_MANIFEST_COMPONENTS = setOf(
    "com.yandex.mobile.ads.common.AdActivity",
    "com.yandex.mobile.ads.core.initializer.YandexAdsInitializeProvider",
    "com.yandex.mobile.ads.features.debugpanel.ui.IntegrationInspectorActivity",
    "com.yandex.mobile.ads.features.debugpanel.data.local.DebugPanelFileProvider",
    "com.facebook.ads.AudienceNetworkActivity",
    "com.facebook.ads.AudienceNetworkContentProvider",
)

@Suppress("unused")
val disableAdsPatch = patch(
    name = "Disable ads",
    description = "Disables ads and upgrade prompts, removes Meta Audience Network's DEX payload, and strips Meta/Yandex ad SDK manifest components.",
) {
    compatibleWith(Constants.COMPATIBILITY_TRUE_PHONE)

    execute {
        // Preserve the original certificate CRC32 so XOR-obfuscated @ri/@qy view IDs still resolve after re-signing.
        SignatureCrcFingerprint.method.returnEarly(Constants.ORIGINAL_SIGNATURE_CRC32)

        AppFreeShouldShowAdsFingerprint.method.returnEarly(false)
        AppFreeIsFreeTierFingerprint.method.returnEarly(false)
        IsActivationValidFingerprint.method.returnEarly(true)

        // Drop Meta Audience Network's dynamically loaded DEX payload (~2.5 MB compressed).
        deleteResource("assets/audience_network/")

        // Remove ad SDK activities and initialization providers so they never start at launch.
        resourceXml("AndroidManifest.xml").use { xml ->
            xml.elements()
                .filter { it.tag == "activity" || it.tag == "provider" }
                .filter { it.attribute("android:name") in AD_MANIFEST_COMPONENTS }
                .toList()
                .forEach { it.remove() }
        }
    }
}
