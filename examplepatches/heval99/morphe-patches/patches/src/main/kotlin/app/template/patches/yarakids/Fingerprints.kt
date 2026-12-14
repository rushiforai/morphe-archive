package app.template.patches.yarakids

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

// The static "is subscribed" getter: reads SharedPreferences "name_is_subscribed", boolean "key_is_subscribed".
internal object PremiumGetterFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        string("name_is_subscribed"),
        methodCall(definingClass = "Landroid/content/Context;", name = "getSharedPreferences"),
        string("key_is_subscribed"),
        methodCall(definingClass = "Landroid/content/SharedPreferences;", name = "getBoolean"),
    ),
)

// Every method that READS the flag. 47 has six (the getter, the banner constructor, the
// (Activity,int) reader and three more direct readers). The only writer (putBoolean) has no
// getBoolean call, so it is not matched.
internal object SubscribedReadersFingerprint : Fingerprint(
    filters = listOf(
        string("key_is_subscribed"),
        methodCall(definingClass = "Landroid/content/SharedPreferences;", name = "getBoolean"),
    ),
)

// The banner constructor: reads the flag itself, hides its container when subscribed, else loads the banner.
internal object BannerCtorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
    filters = listOf(
        string("key_is_subscribed"),
        methodCall(definingClass = "Landroid/view/ViewTreeObserver;", name = "addOnGlobalLayoutListener"),
    ),
)

// The second direct reader, (Activity, int)V; it bypasses the getter too.
internal object ActivityIntReaderFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "I"),
    filters = listOf(string("key_is_subscribed")),
)

// Interstitial loader: requests an ad and logs "admob_requested" through the app's analytics
// wrapper. 47 changed it from a static (Activity) method to an instance (Context) method and
// dropped the direct FirebaseAnalytics.getInstance call; the three stable strings still identify it.
internal object InterstitialLoaderFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(string("Requesting interstitial ad via coordinator", StringComparisonType.STARTS_WITH)),
)
