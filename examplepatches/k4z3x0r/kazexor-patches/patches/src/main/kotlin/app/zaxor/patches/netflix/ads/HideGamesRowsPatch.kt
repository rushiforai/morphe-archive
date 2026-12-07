// patches/src/main/kotlin/app/zaxor/patches/netflix/ads/HideGamesRowsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Filter Games rows from Home feed

package app.zaxor.patches.netflix.ads

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_ADS
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.ensureHomeRowsFiltered
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

@Suppress("unused")
val hideGamesRowsPatch = bytecodePatch(
    name = "Hide games rows",
    description = "Removes Netflix Games carousels and billboards from the Home feed. [Toggle in Settings: Live (pull-to-refresh)]",
    default = false,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.HIDE_GAMES_ROWS)
        ensureHomeRowsFiltered()
    }
}
