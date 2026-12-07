package app.morphe.patches.yahoofantasy.misc.extension

import app.morphe.patches.all.misc.extension.activityOnCreateExtensionHook
import app.morphe.patches.all.misc.extension.sharedExtensionPatch

internal val yahooFantasyApplicationOnCreateHook = activityOnCreateExtensionHook(
    activityClassType = "Lcom/yahoo/mobile/client/android/fantasyfootball/YahooFantasyApp;"
)

val sharedExtensionPatch = sharedExtensionPatch(
    listOf("yahoofantasy"),
    yahooFantasyApplicationOnCreateHook
)
