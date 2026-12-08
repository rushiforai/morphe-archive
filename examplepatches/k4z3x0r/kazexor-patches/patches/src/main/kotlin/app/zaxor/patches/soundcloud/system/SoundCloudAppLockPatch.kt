// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/SoundCloudAppLockPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Non-root Biometric & Device PIN App Lock for SoundCloud

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureSoundCloudLifecycleHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import org.w3c.dom.Element

@Suppress("unused")
val soundCloudAppLockPatch = patch(
    name = "Biometric & PIN app lock",
    description = "Protects SoundCloud behind Android BiometricPrompt (fingerprint, face, or device PIN) with configurable lock timeout and automatic pass-through if no device lock is configured (100% non-root).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val perms = manifest.getElementsByTagName("uses-permission")
            val exists = (0 until perms.length).any { i ->
                (perms.item(i) as? Element)?.getAttribute("android:name") == "android.permission.USE_BIOMETRIC"
            }
            if (!exists) {
                val perm = doc.createElement("uses-permission")
                perm.setAttribute("android:name", "android.permission.USE_BIOMETRIC")
                manifest.appendChild(perm)
            }
        }
        markSoundCloudFeatureApplied(SoundCloudFeatureId.APP_LOCK)
        ensureSoundCloudLifecycleHooked()
    }
}
