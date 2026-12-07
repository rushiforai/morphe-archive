// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/LowerMinSdkPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Lower minimum Android SDK in AndroidManifest.xml
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import org.w3c.dom.Element

private val minSdkOption = stringOption(
    key = "minSdk",
    default = "26",
    values = mapOf(
        "Android 8.0 (API 26)" to "26",
        "Android 9 (API 28)" to "28",
        "Android 10 (API 29)" to "29",
        "Android 11 (API 30)" to "30",
        "Android 12 (API 31)" to "31",
    ),
    title = "Minimum Android API level",
    description = "Experimental: lowers android:minSdkVersion in AndroidManifest.xml so newer SoundCloud builds can install on older Android devices.",
    required = true,
) { it?.toIntOrNull()?.let { lvl -> lvl in 26..32 } == true }

@Suppress("unused")
val lowerMinSdkPatch = patch(
    name = "Lower minimum Android version",
    description = "Experimental opt-in patch that lowers minSdkVersion in AndroidManifest.xml so newer SoundCloud releases can install on older Android versions.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)
    minSdkOption()

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.LOWER_MIN_SDK)
        val sdk = minSdkOption.value?.trim().orEmpty()
        if (sdk.toIntOrNull() !in 26..32) throw PatchException("Invalid minSdk option: $sdk")

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.getElementsByTagName("manifest").item(0) as Element
            val usesSdk = manifest.getElementsByTagName("uses-sdk").item(0) as? Element
                ?: manifest.createElement("uses-sdk").also { root.insertBefore(it, root.firstChild) }
            usesSdk.setAttribute("android:minSdkVersion", sdk)
        }
    }
}
