package app.arham.patches.twoplayer

import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.xml.XmlElement

private const val UNITY_SPLASH = "unity.splash-enable"
private const val ANDROID_NAME = "android:name"
private const val ANDROID_VALUE = "android:value"

private fun manifestAvailability(installer: InstallerType): PatchAvailability =
    if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE else PatchAvailability.ENABLED

private fun XmlElement.setBooleanMetadata(name: String, value: Boolean) {
    val tags = children("meta-data").filter { it.attribute(ANDROID_NAME) == name }
    require(tags.size <= 1) { "Duplicate Android manifest metadata: $name" }
    val tag = tags.singleOrNull() ?: appendChild("meta-data") { setAttribute(ANDROID_NAME, name) }
    tag.removeAttribute("android:resource")
    tag.setAttribute(ANDROID_VALUE, value.toString())
}

@Suppress("unused")
val skipToMainMenuPatch = patch(
    name = "Skip to main menu",
    description = "Skips Unity's startup splash, the loading bar's final animation and startup cross-promotion while preserving game initialization.",
    default = false
) {
    compatibleWith(arm64GameCompatibility)
    availability { installer, _ -> manifestAvailability(installer) }
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            applyNative(NativeHouseAdPatcher.Mode.SKIP_STARTUP)
            application.setBooleanMetadata(UNITY_SPLASH, false)
        }
    }
}

@Suppress("unused")
val disableReviewPromptsPatch = patch(
    name = "Disable review prompts",
    description = "Suppresses the game's rating popups and Google Play's in-app review prompt.",
    default = false
) {
    compatibleWith(arm64GameCompatibility)
    execute { applyNative(NativeHouseAdPatcher.Mode.DISABLE_REVIEWS) }
}

@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Disables Firebase Analytics, automatic Crashlytics reporting, Unity analytics and the game's Logstash event uploads without forcing offline mode.",
    default = false
) {
    compatibleWith(arm64GameCompatibility)
    availability { installer, _ -> manifestAvailability(installer) }
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            applyNative(NativeHouseAdPatcher.Mode.DISABLE_TELEMETRY)
            application.setBooleanMetadata("firebase_analytics_collection_enabled", false)
            application.setBooleanMetadata("firebase_analytics_collection_deactivated", true)
            application.setBooleanMetadata("firebase_crashlytics_collection_enabled", false)
        }
    }
}

private val adStartupProviders = setOf(
    "com.applovin.sdk.AppLovinInitProvider",
    "com.google.android.gms.ads.MobileAdsInitProvider",
    "com.facebook.ads.AudienceNetworkContentProvider",
    "com.vungle.ads.VungleProvider",
    "io.bidmachine.BidMachineInitProvider",
    "com.ironsource.lifecycle.IronsourceLifecycleProvider",
    "com.ironsource.lifecycle.LevelPlayActivityLifecycleProvider",
    "com.mbridge.msdk.config.component.status.MBComponentLifecycleProvider"
)

@Suppress("unused")
val skipAdSdkInitializationPatch = patch(
    name = "Skip ad SDK initialization",
    description = "Skips the game's ad SDK startup and disables advertising providers that start automatically. SDK-backed ads, including rewarded ads, may be unavailable.",
    default = false
) {
    compatibleWith(arm64GameCompatibility)
    availability { installer, _ -> manifestAvailability(installer) }
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            val providers = application.children("provider")
            applyNative(NativeHouseAdPatcher.Mode.SKIP_AD_INITIALIZATION)
            providers.filter { it.attribute(ANDROID_NAME) in adStartupProviders }
                .forEach { it.setAttribute("android:enabled", "false") }
            providers.filter { it.attribute(ANDROID_NAME) == "androidx.startup.InitializationProvider" }
                .flatMap { it.children("meta-data") }
                .filter { it.attribute(ANDROID_NAME) == "com.unity3d.services.core.configuration.AdsSdkInitializer" }
                .forEach { it.remove() }
            application.setBooleanMetadata("com.yandex.mobile.ads.AUTOMATIC_SDK_INITIALIZATION", false)
        }
    }
}
