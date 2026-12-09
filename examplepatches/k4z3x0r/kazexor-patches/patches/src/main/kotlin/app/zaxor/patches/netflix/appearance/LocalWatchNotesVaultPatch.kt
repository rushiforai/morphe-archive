// patches/src/main/kotlin/app/zaxor/patches/netflix/appearance/LocalWatchNotesVaultPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Offline episode timecode & watch-notes vault (Wave V)

package app.zaxor.patches.netflix.appearance

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.ensureApplicationOnCreateHooked
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

@Suppress("unused")
val localWatchNotesVaultPatch = bytecodePatch(
    name = "Offline episode timecode & watch-notes vault",
    description = "Provides a private 100% offline episode timecode and watch-notes vault in UTF-8 JSON for saving scene timestamps and notes locally with zero cloud upload. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.NF_LOCAL_WATCH_NOTES_VAULT)
        ensureApplicationOnCreateHooked()
    }
}
