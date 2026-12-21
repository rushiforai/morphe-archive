package app.template.patches.lemurbrowser.telemetry

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal const val UM_CONFIGURE = "Lcom/umeng/commonsdk/UMConfigure;"

// The app's analytics gate (kept name; 2.7.6.049 class yxq): every Umeng event, the home-tile
// exposure reports, the Firebase consent sync and the preinstall reports ask it first.
internal object CanCollectAnalyticsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    name = "canCollectAnalytics",
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("first_run_tos_accepted"),
)

// Umeng's own entry points (SDK names are not renamed). The app calls preInit and the five-argument
// init; the three-argument init is what the five-argument one delegates to.
internal object UmengInitFingerprint : Fingerprint(
    definingClass = UM_CONFIGURE,
    name = "init",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;", "I", "Ljava/lang/String;"),
)

internal object UmengInitShortFingerprint : Fingerprint(
    definingClass = UM_CONFIGURE,
    name = "init",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "I", "Ljava/lang/String;"),
)

internal object UmengPreInitFingerprint : Fingerprint(
    definingClass = UM_CONFIGURE,
    name = "preInit",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;"),
)

// The search beacon (kept name; 2.7.6.049 class mx, reached only through the u6d delegate of the
// same name): reports the search host and partner tag of every search results page.
internal object SearchBeaconFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    name = "analyzeSearch",
    returnType = "V",
    parameters = listOf("Lorg/chromium/url/GURL;", "Z"),
    strings = listOf("baidu.com", "/search"),
)

// The launch beacon: device id, brand, language, resolution and channel, posted once per launch
// after the country lookup (which stays).
internal object LaunchBeaconFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/lemur/analyze/AnalyzeMode;",
    name = "toAnalyze",
    returnType = "V",
    parameters = listOf(),
)
