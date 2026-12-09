// patches/src/main/kotlin/app/zaxor/patches/tinder/swipe/TinderWaveRPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 5 Wave R Non-Root Original Innovations for Tinder X0R

package app.zaxor.patches.tinder.swipe

import app.morphe.patcher.patch.patch
import app.zaxor.patches.tinder.settings.tinderSettingsMenuPatch
import app.zaxor.patches.tinder.shared.TinderConstants.CATEGORY_PRIVACY
import app.zaxor.patches.tinder.shared.TinderConstants.CATEGORY_SYSTEM
import app.zaxor.patches.tinder.shared.TinderConstants.COMPATIBILITY_TINDER
import app.zaxor.patches.tinder.shared.TinderConstants.EXTENSION_FILE
import app.zaxor.patches.tinder.shared.TinderFeatureId
import app.zaxor.patches.tinder.shared.markTinderFeatureApplied

@Suppress("unused")
val grayscaleMindfulModePatch = patch(
    name = "Grayscale mindful swipe mode",
    description = "Applies a GPU hardware B&W grayscale layer across Tinder screens to encourage mindful browsing and reduce late-night glare.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTinderFeatureApplied(TinderFeatureId.GRAYSCALE_MINDFUL_MODE) }
}

@Suppress("unused")
val outdoorCardBrightnessPatch = patch(
    name = "Outdoor swipe card brightness boost",
    description = "Boosts window screen brightness (50-100%) on active swipe screens for bright daylight viewing and restores system brightness cleanly on exit.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTinderFeatureApplied(TinderFeatureId.OUTDOOR_CARD_BRIGHTNESS) }
}

@Suppress("unused")
val tinderCustomFontScalePatch = patch(
    name = "Custom UI font scale",
    description = "Scales Tinder bio and chat typography between 85% and 130% without modifying Android system-wide font size.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTinderFeatureApplied(TinderFeatureId.CUSTOM_UI_FONT_SCALE) }
}

@Suppress("unused")
val tinderStorageCacheCleanerPatch = patch(
    name = "Storage & media cache cleaner",
    description = "Measures and safely clears Tinder temporary photo, WebView, and media disk caches asynchronously without touching login or matches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTinderFeatureApplied(TinderFeatureId.STORAGE_CACHE_CLEANER) }
}

@Suppress("unused")
val tinderPerAppProxyRouterPatch = patch(
    name = "Per-app HTTP & SOCKS5 proxy router",
    description = "Routes in-app Java HTTP/HTTPS/SOCKS5 network traffic through your configured proxy endpoint while bypassing localhost cleanly without root.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_PRIVACY)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTinderFeatureApplied(TinderFeatureId.PER_APP_PROXY_ROUTER) }
}
