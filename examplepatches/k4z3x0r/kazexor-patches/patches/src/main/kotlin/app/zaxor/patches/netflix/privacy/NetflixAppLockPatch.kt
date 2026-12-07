// patches/src/main/kotlin/app/zaxor/patches/netflix/privacy/NetflixAppLockPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Biometric & Device-PIN App Lock

package app.zaxor.patches.netflix.privacy

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intOption
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PRIVACY
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

private val appLockTimeoutOption = intOption(
    key = "appLockTimeoutSec",
    default = 60,
    values = mapOf(
        "Immediate (0s)" to 0,
        "1 minute" to 60,
        "5 minutes" to 300,
        "15 minutes" to 900,
    ),
    title = "App Lock re-lock timeout",
    description = "Seconds in background before Netflix requires Biometric or Device PIN authentication.",
    required = true,
) { it in 0..3600 }

@Suppress("unused")
val netflixAppLockPatch = bytecodePatch(
    name = "Biometric & PIN app lock",
    description = "Protects Netflix with Android BiometricPrompt / Device PIN authentication after leaving the app (100% non-root, API 28+). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    appLockTimeoutOption()

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.APP_LOCK)
        applyNetflixDefault("nf_app_lock_timeout_sec", (appLockTimeoutOption.value ?: 60).toString())
    }
}
