// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/RemovePhonePermissionPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Strip unnecessary READ_PHONE_STATE permission
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import org.w3c.dom.Element

@Suppress("unused")
val removePhonePermissionPatch = patch(
    name = "Remove Phone State permission",
    description = "Removes unnecessary android.permission.READ_PHONE_STATE from AndroidManifest.xml (Android audio focus already pauses playback during phone calls).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.REMOVE_PHONE_PERMISSION)

        document("AndroidManifest.xml").use { manifest ->
            val nodes = manifest.getElementsByTagName("uses-permission")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == "android.permission.READ_PHONE_STATE") {
                    toRemove.add(el)
                }
            }
            for (el in toRemove) {
                el.parentNode?.removeChild(el)
            }
        }
    }
}
