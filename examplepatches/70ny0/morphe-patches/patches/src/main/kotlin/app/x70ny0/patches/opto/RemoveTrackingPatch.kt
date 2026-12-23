package app.x70ny0.patches.opto

import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.*
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val STRING = "Ljava/lang/String;"
private const val HASH_MAP = "Ljava/util/HashMap;"
private const val CONTEXT = "Landroid/content/Context;"
private const val GEMIUS_CONFIG = "Lcom/gemius/sdk/Config;"
private const val GEMIUS_DEPENDENCIES = "Lcom/gemius/sdk/internal/Dependencies;"
private const val GEMIUS_EVENT = "Lcom/gemius/sdk/audience/AudienceEvent;"
private const val YOUBORA = "Lcom/kaltura/playkit/plugins/youbora/YouboraPlugin;"
private const val KAVA = "Lcom/kaltura/playkit/plugins/kava/KavaAnalyticsPlugin;"
private const val PHOENIX = "Lcom/kaltura/playkit/plugins/ott/PhoenixAnalyticsPlugin;"
private const val TVPAPI = "Lcom/kaltura/playkit/plugins/ott/TVPAPIAnalyticsPlugin;"
private const val PHOENIX_ACTION = "Lcom/kaltura/playkit/plugins/ott/PhoenixAnalyticsPlugin\$PhoenixActionType;"
private const val MAIN_VIEW_MODEL = "Lcom/magycal/androidott/ui/main/l;"
private const val FIREBASE_ANALYTICS = "Lcom/google/firebase/analytics/FirebaseAnalytics;"

// m2/n is the app's analytics helper (obfuscated, pinned to 4.6.3). Its static field a holds the
// Youbora (NPAW) plugin.
private const val APP_ANALYTICS = "Lm2/n;"

// Kaltura plugin lifecycle callback, same signature on every analytics plugin.
private val ON_LOAD = arrayOf(
    "Lcom/kaltura/playkit/Player;",
    "Ljava/lang/Object;",
    "Lcom/kaltura/playkit/MessageBus;",
    CONTEXT,
    "Landroid/app/Activity;",
)

// App methods that call getInfinity() on the Youbora plugin with no null check. The plugin is
// never created once the app's analytics setup is a no-op, so that call (four instructions,
// starting at the read of m2/n.a) is removed from each.
private val UNGUARDED_YOUBORA_USES = listOf(
    Triple("Li1/x;", "onChanged", listOf("Ljava/lang/Object;")),
    Triple("Lk2/d0;", "onLogoutAccountEvent", listOf("Lj1/c;")),
    Triple("Lcom/magycal/androidott/ui/main/profile/l1;", "onChanged", listOf("Ljava/lang/Object;")),
    Triple("Ly1/f;", "onChanged", listOf("Ljava/lang/Object;")),
    Triple("Ly1/l;", "g", listOf("Ly1/l;")),
)

@Suppress("unused")
val removeTrackingPatch = patch(
    name = "Remove tracking SDKs",
    description = "Disables Gemius audience measurement, Youbora (NPAW) playback analytics, the " +
        "Kaltura Kava, Phoenix and TVPAPI analytics plugins and the app's own analytics events, " +
        "so no audience, playback or usage tracking is initialised or sent.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OPTO)

    execute {
        // Gemius: Never initialise, configure or send.
        returnNull(GEMIUS_DEPENDENCIES, "init", GEMIUS_DEPENDENCIES, CONTEXT)
        returnNull(GEMIUS_DEPENDENCIES, "initNetpanel", GEMIUS_DEPENDENCIES, CONTEXT)
        noOp(GEMIUS_CONFIG, "setAppInfo", CONTEXT)
        noOp(GEMIUS_CONFIG, "setAppInfo", STRING, STRING)
        noOp(GEMIUS_CONFIG, "setCmpTimeout", "Lcom/gemius/sdk/utils/Duration;")
        noOp(
            GEMIUS_CONFIG,
            "setDataProcessingConsentSource",
            "Lcom/gemius/sdk/usertracking/DataProcessingConsentSource;",
        )
        noOp(GEMIUS_CONFIG, "setLoggingEnabled", "Z")
        noOp(GEMIUS_CONFIG, "setUserTrackingEnabled", "Z")
        noOp(GEMIUS_EVENT, "sendEvent")

        // Content detail tab selection builds and sends a Gemius page view. With the SDK never
        // initialised that would crash, so the whole block is removed.
        method(
            "Lcom/magycal/androidott/ui/main/content_detail/n;",
            "onTabSelected",
            "V",
            "Lcom/google/android/material/tabs/TabLayout\$Tab;",
        ).apply {
            val start = indexOfOnly("new AudienceEvent") {
                it.opcode == Opcode.NEW_INSTANCE &&
                    ((it as ReferenceInstruction).reference as TypeReference).type == GEMIUS_EVENT
            }
            val end = indexOfOnly("AudienceEvent.sendEvent") { it.callsMethod("sendEvent", GEMIUS_EVENT) }
            removeInstructions(start, end - start + 1)
        }

        // The app's own analytics events and its Youbora setup do nothing.
        noOp(APP_ANALYTICS, "A", FIREBASE_ANALYTICS, CONTEXT, MAIN_VIEW_MODEL, STRING)
        noOp(APP_ANALYTICS, "B", FIREBASE_ANALYTICS, CONTEXT, MAIN_VIEW_MODEL, STRING, HASH_MAP)
        noOp(APP_ANALYTICS, "C", FIREBASE_ANALYTICS, CONTEXT, MAIN_VIEW_MODEL, STRING, HASH_MAP, HASH_MAP, STRING)
        noOp(APP_ANALYTICS, "D", FIREBASE_ANALYTICS, CONTEXT, MAIN_VIEW_MODEL, STRING, "Z")
        noOp(APP_ANALYTICS, "E", FIREBASE_ANALYTICS, CONTEXT, MAIN_VIEW_MODEL, STRING, "Z", HASH_MAP, STRING)
        noOp(APP_ANALYTICS, "J", FIREBASE_ANALYTICS)
        noOp(
            APP_ANALYTICS,
            "u",
            CONTEXT,
            MAIN_VIEW_MODEL,
            "Lcom/magycal/ottmodels/account/MGOTTAccount;",
            "Z",
        )

        UNGUARDED_YOUBORA_USES.forEach { (definingClass, name, parameters) ->
            method(definingClass, name, "V", *parameters.toTypedArray()).apply {
                val start = indexOfOnly("read of m2/n.a") { it.accessesField(APP_ANALYTICS, "a") }
                expect(start + 1, "getInfinity") { it.callsMethod("getInfinity") }
                expect(start + 3, "Infinity.b") { it.callsMethod("b", "Le3/b;") }
                removeInstructions(start, 4)
            }
        }

        // Youbora player plugin.
        noOp(YOUBORA, "loadPlugin")
        noOp(YOUBORA, "onApplicationPaused")
        noOp(YOUBORA, "onApplicationResumed")
        noOp(YOUBORA, "onDestroy")
        noOp(YOUBORA, "onLoad", *ON_LOAD)
        noOp(YOUBORA, "onUpdateConfig", "Ljava/lang/Object;")
        noOp(YOUBORA, "onUpdateMedia", "Lcom/kaltura/playkit/PKMediaConfig;")

        // Kaltura Kava analytics, including the impression beacon sent outside the plugin.
        noOp(
            "Lcom/kaltura/playkit/utils/NetworkUtils;",
            "sendKavaAnalytics",
            CONTEXT,
            "I",
            STRING,
            STRING,
            STRING,
        )
        noOp(KAVA, "addListeners")
        noOp(KAVA, "sendAnalyticsEvent", "Lcom/kaltura/playkit/plugins/kava/KavaEvents;")
        noOp(KAVA, "onApplicationPaused")
        noOp(KAVA, "onApplicationResumed")
        noOp(KAVA, "onDestroy")
        noOp(KAVA, "onLoad", *ON_LOAD)
        noOp(KAVA, "onUpdateConfig", "Ljava/lang/Object;")
        noOp(KAVA, "onUpdateMedia", "Lcom/kaltura/playkit/PKMediaConfig;")

        // Kaltura Phoenix and TVPAPI analytics.
        noOp(PHOENIX, "addListeners")
        noOp(PHOENIX, "sendAnalyticsEvent", PHOENIX_ACTION)
        noOp(PHOENIX, "onApplicationPaused")
        noOp(PHOENIX, "onApplicationResumed")
        noOp(PHOENIX, "onDestroy")
        noOp(PHOENIX, "onLoad", *ON_LOAD)
        noOp(PHOENIX, "onUpdateConfig", "Ljava/lang/Object;")
        noOp(PHOENIX, "onUpdateMedia", "Lcom/kaltura/playkit/PKMediaConfig;")
        noOp(TVPAPI, "sendAnalyticsEvent", PHOENIX_ACTION)
        noOp(TVPAPI, "onLoad", *ON_LOAD)
        noOp(TVPAPI, "onUpdateConfig", "Ljava/lang/Object;")
    }
}
