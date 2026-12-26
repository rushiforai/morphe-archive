package app.noam.patches.chesscom.home

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.noam.patches.chesscom.misc.settings.settingsPatch
import app.noam.patches.chesscom.shared.Constants
import app.noam.patches.chesscom.shared.fieldForLabel
import app.noam.patches.chesscom.shared.filterStores
import app.noam.patches.chesscom.shared.markFeaturePatched

private const val HOME_LAYOUT = "${Constants.EXTENSION_PACKAGE}/home/HomeLayout;"

/** toString() of the Home screen's content (every section of the screen). */
internal object HomeContentToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("Content(showOfflineBanner="),
)

/** The parts of the Home screen's content, as it prints them, and what the extension does with each. */
private val PARTS = mapOf(
    "recommendedActivitiesSection" to "recommendedActivities",
    "quickPlay" to "quickPlay",
    "headerSection" to "section",
    "statsSection" to "section",
    "gameHistorySection" to "section",
    "friendsSection" to "section",
    "challengesSection" to "section",
    "dailyGameSection" to "section",
    "activityFeedSection" to "section",
    "onlineNow" to "onlineNow",
)

@Suppress("unused")
val customHomePatch = bytecodePatch(
    name = "Customize Home screen",
    description = "Choose which tiles and sections the Home screen shows, and the order of the tiles.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("customHomePatched")

        mutableClassDefBy(HomeContentToStringFingerprint.originalClassDef).apply {
            PARTS.forEach { (part, method) ->
                filterStores(fieldForLabel(", $part="), "$HOME_LAYOUT->$method(Ljava/lang/Object;)Ljava/lang/Object;")
            }
            filterStores(fieldForLabel(", showYearInChessBanner=", "Z"), "$HOME_LAYOUT->yearInChess(Z)Z")
        }
    }
}
