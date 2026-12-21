package app.template.patches.onefootball.misc.sharing

import app.morphe.patcher.Fingerprint

private const val GENERATOR = "Lcom/onefootball/android/share/SharingDataGenerator;"
private const val DEEP_LINK_URI = "Lde/motain/iliga/deeplink/DeepLinkUri;"
internal const val MATCH_UTM = "&utm_source=android-app&utm_medium=organic-share&utm_campaign="
internal const val MATCH_UTM_CONTENT = "&utm_content=match"

// The match share link: https://www.onefootball.com/match/... ?locale, utcOffset, period, variable,
// then the utm_source/medium/campaign (screen name) and utm_content parameters, one StringBuilder.
internal object MatchSharingDataFingerprint : Fingerprint(
    definingClass = GENERATOR,
    name = "createSharingData",
    returnType = "Lcom/onefootball/android/share/data/SharingData;",
    parameters = listOf(
        "Lcom/onefootball/android/share/data/SharableMatch;",
        "Lcom/onefootball/android/share/data/SharingTrackingOptions;",
        "Lcom/onefootball/android/share/data/SharingFeatureType;",
    ),
    strings = listOf(MATCH_UTM, MATCH_UTM_CONTENT),
)

// Video links (content type contains "video"): utm_content/medium/source/campaign/id appended to
// the link string, or put into a copy of the deep link's parameters.
internal object VideoUtmStringFingerprint : Fingerprint(
    definingClass = GENERATOR,
    name = "enrichWithVideoUtm",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/Long;", "Ljava/lang/String;"),
    strings = listOf("video", "utm_source", "utm_campaign"),
)

internal object VideoUtmDeepLinkFingerprint : Fingerprint(
    definingClass = GENERATOR,
    name = "enrichWithVideoUtm",
    returnType = DEEP_LINK_URI,
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/Long;", DEEP_LINK_URI),
    strings = listOf("video", "utm_source", "utm_campaign"),
)

// The shareable match deep link: competitionId and seasonId, then four utm_* map entries.
internal object ShareableMatchViewFingerprint : Fingerprint(
    definingClass = "Lcom/onefootball/core/navigation/deeplink/DeepLinkUriBuilder;",
    name = "buildForShareableMatchView",
    returnType = DEEP_LINK_URI,
    parameters = listOf("Lcom/onefootball/android/share/data/SharableMatch;", "Ljava/lang/String;"),
    strings = listOf("utm_source", "utm_medium", "utm_content", "utm_campaign"),
)
