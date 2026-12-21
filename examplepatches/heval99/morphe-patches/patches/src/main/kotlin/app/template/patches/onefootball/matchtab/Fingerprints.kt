package app.template.patches.onefootball.matchtab

import app.morphe.patcher.Fingerprint

internal const val MATCH_PAGE_TYPE = "Lcom/onefootball/core/navigation/startpage/MatchPageType;"

// Every match page intent (match lists, notifications, live updates, deep links) is built here: the
// page type goes into the Flutter route and the "startPageType" argument.
internal object MatchOverviewNewIntentFingerprint : Fingerprint(
    definingClass = "Lcom/onefootball/core/navigation/Activities\$MatchOverview;",
    name = "newIntent",
    isStatic = true,
    returnType = "Landroid/content/Intent;",
    parameters = listOf(
        "Landroid/content/Context;", "J", "J", "J", "Ljava/lang/String;", "Ljava/lang/String;", "Z",
        "Ljava/lang/String;", MATCH_PAGE_TYPE, "Ljava/util/Map;", "Ljava/lang/String;",
    ),
    strings = listOf("startPageType", "/match/details/"),
)
