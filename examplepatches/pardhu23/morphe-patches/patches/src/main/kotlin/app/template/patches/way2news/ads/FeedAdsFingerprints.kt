package app.template.patches.way2news.ads

import app.morphe.patcher.Fingerprint

// The news feed (MainActivity.Td) gets its own ad cards (full_img_ad, banner_ad, webview ...)
// inserted by these methods. The class name is not obfuscated, the method names are, so they
// are tied to the version listed in Constants (9.58).

private const val MAIN_ACTIVITY = "Lsun/way2sms/hyd/com/way2news/activities/MainActivity;"
private const val NEWSPAPER_MODEL = "Lsun/way2sms/hyd/com/way2news/pojo/NewspaperModel;"
private const val JSON_OBJECT = "Lorg/json/JSONObject;"

// C5(JSONObject, int, NewspaperModel, boolean, int): backfill ad inserted after a post.
object FeedBackfillAdFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "C5",
    returnType = "V",
    parameters = listOf(JSON_OBJECT, "I", NEWSPAPER_MODEL, "Z", "I"),
)

// D5(): inserts "webview" ad pages from the ads json.
object FeedWebviewAdFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "D5",
    returnType = "V",
    parameters = listOf(),
)

// D9(String, JSONObject, int, boolean): addPanelAdsToArray, full image / video ad cards.
object FeedPanelAdFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "D9",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", JSON_OBJECT, "I", "Z"),
)

// E6(JSONObject, int): banner_ad cards.
object FeedBannerAdFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "E6",
    returnType = "V",
    parameters = listOf(JSON_OBJECT, "I"),
)
