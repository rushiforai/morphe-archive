// patches/src/main/kotlin/app/zaxor/patches/netflix/appearance/WatchlistNotesPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / On-device personal watchlist & episode rating notes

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
val watchlistNotesPatch = bytecodePatch(
    name = "Local watchlist & episode notes",
    description = "Stores up to 64 offline show/episode notes, 1-5 star ratings, and rewatch reminders locally in Netflix X0R Settings with instant search and 1-tap text export. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.WATCHLIST_NOTES)
        ensureApplicationOnCreateHooked()
    }
}
