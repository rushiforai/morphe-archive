package io.github.sabopura.violatv.targets

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** A reply's parent message, a model class whose name and getters R8 keeps. */
internal const val REPLY_PARENT_INFO = "Ltv/twitch/android/models/chat/ReplyParentInfo;"

/** Twitch's Application. Its name is kept by R8 because the manifest names it. */
internal const val TWITCH_APPLICATION = "Ltv/twitch/android/app/consumer/TwitchApplication;"

/** The app's first code: ViolaTV records each start here to notice crash loops (goal R5). */
val applicationCreate = Target(
    "core.application_create",
    Fingerprint(definingClass = TWITCH_APPLICATION, name = "onCreate", returnType = "V", parameters = listOf()),
)

/**
 * Firebase Installations opens its connection here and adds the app's package and signing
 * certificate as headers; Google refuses the request when they do not match the API key's app.
 */
val firebaseInstallationsConnection = Target(
    "fix.firebase_installations_connection",
    Fingerprint(filters = listOf(string("X-Android-Package"), string("X-Android-Cert"))),
)

/**
 * The Compose function that draws the account section of Twitch's settings (signed in): Account,
 * Preferences, Notifications. Found by the names of those rows' strings, which survive R8.
 */
val accountSettingsSection = Target(
    "core.settings_account_section",
    Fingerprint(
        returnType = "V",
        filters = listOf(
            resourceLiteral(ResourceType.STRING, "account"),
            resourceLiteral(ResourceType.STRING, "preferences"),
            resourceLiteral(ResourceType.STRING, "preferences_description_v2"),
            resourceLiteral(ResourceType.STRING, "notifications"),
        ),
    ),
)

/**
 * Where a live channel is sent to the React Native "Ultralight" theatre (the decision Route) or to the
 * Android one (any other decision); both callers only compare the result with Route. A Kotlin file
 * class: R8 keeps its name and the function's.
 */
val theatreRoute = Target(
    "playback.theatre_route",
    Fingerprint(
        definingClass = "Ltv/twitch/android/feature/discovery/feed/rn/theatre/RNTheatreRouteDecisionKt;",
        name = "rnTheatreRouteDecision",
    ),
)

/** Twitch's start screen. Its name is kept by R8 because the manifest names it. */
internal const val LANDING_ACTIVITY = "Ltv/twitch/android/app/core/LandingActivity;"

/** The start screen's creation, where it starts asking Branch. */
val startScreenCreate = Target(
    "fix.start_screen_create",
    Fingerprint(definingClass = LANDING_ACTIVITY, name = "onCreate", returnType = "V", parameters = listOf("Landroid/os/Bundle;")),
)

/** The start screen's routing to the next screen, which Twitch runs once Branch has answered. */
val startScreenRoute = Target(
    "fix.start_screen_route",
    Fingerprint(definingClass = LANDING_ACTIVITY, returnType = "V", parameters = listOf(), filters = listOf(string("parse_launcher_intent"))),
)

/** Reads the recent searches Twitch keeps on the device (a JSON list in its "recentSearches" setting). */
val recentSearches = Target(
    "privacy.recent_searches",
    Fingerprint(returnType = "Ljava/util/ArrayList;", parameters = listOf(), filters = listOf(string("recentSearches"))),
)

private const val SHAREABLE = "Ltv/twitch/android/shared/twitch/share/sheet/pub/TwitchShareableContent"

/**
 * The link of each kind of item Twitch's share sheet shares (stream, clip, VOD, story, recap, plain
 * link). The share text and the copied link both come from it. The classes are Parcelable models,
 * so R8 keeps their names.
 */
val shareableLinks: List<Target> = listOf("Stream", "Clip", "VOD", "Story", "Recap", "BasicLink").map { kind ->
    Target(
        "privacy.shareable_link_${kind.lowercase()}",
        Fingerprint(definingClass = "$SHAREABLE\$$kind;", name = "getShareableLink", returnType = "Ljava/lang/String;", parameters = listOf()),
    )
}

/** A VOD's share text: its link plus "&t=" and the position. */
val vodShareText = Target(
    "privacy.vod_share_text",
    Fingerprint(definingClass = "$SHAREABLE\$VOD;", name = "shareableText", returnType = "Ljava/lang/String;"),
)

/** React Native's share (the React Native screens' share button), which puts the text into the share intent. */
val reactNativeShare = Target(
    "privacy.react_native_share",
    Fingerprint(definingClass = "Lcom/facebook/react/modules/share/ShareModule;", name = "share", returnType = "V"),
)

/**
 * Twitch's read of the "keep playing audio in the background" setting, which falls back to "never"
 * when the setting was never chosen; the only place the setting is read.
 */
val backgroundAudioSetting = Target(
    "playback.background_audio_setting",
    Fingerprint(parameters = listOf(), filters = listOf(string("background_audio_setting"), string("headphones_speaker"))),
)

internal const val MEDIA_CHANNEL_MODEL = "Ltv/twitch/android/models/channel/ChannelModel;"

/**
 * TwitchPlaybackService's selection of the artwork URL for the media notification: it asks the channel for its
 * profile banner first and falls back to its square logo when there is none.
 */
val mediaNotificationBanner = Target(
    "playback.media_notification_banner",
    Fingerprint(
        definingClass = "Ltv/twitch/android/shared/background/audio/service/TwitchPlaybackService;",
        filters = listOf(
            methodCall(definingClass = MEDIA_CHANNEL_MODEL, name = "getProfileBanner"),
            methodCall(definingClass = MEDIA_CHANNEL_MODEL, name = "getLogo"),
        ),
    ),
)

/**
 * Where Twitch fills the Android media session metadata (title, "PLAYING <GAME>" artist, display icon and album art)
 * for a background stream notification.
 */
val mediaNotificationCard = Target(
    "playback.media_notification_card",
    Fingerprint(
        filters = listOf(
            string("android.media.metadata.DISPLAY_ICON"),
            string("android.media.metadata.ALBUM_ART"),
        ),
        custom = { method, _ ->
            MEDIA_CHANNEL_MODEL in method.parameterTypes.map(CharSequence::toString)
        },
    ),
)

/**
 * React Native's fetch, past its entry: it hands the request's URL to OkHttp's request builder
 * (the only call in it that takes a String and returns nothing).
 */
val reactNativeRequest = Target(
    "ads.react_native_request",
    Fingerprint(definingClass = "Lcom/facebook/react/modules/network/NetworkingModule;", name = "sendRequestInternalReal", returnType = "V"),
)

/**
 * Retrofit's creation of the HTTP call for one request of a service (its OkHttpCall's createRawCall),
 * which joins the service's base URL and the request's path. The Android screens fetch ads this way.
 */
val retrofitCreateCall = Target(
    "ads.retrofit_create_call",
    Fingerprint(parameters = listOf(), filters = listOf(string("Malformed URL. Base: "), string("Argument count ("))),
)

/**
 * The Android side's Spade dispatcher, through which every usage report goes: (event name,
 * properties, completion callback or null, whether to queue it). It sends minute-watched apart.
 */
val spadeEvent = Target(
    "privacy.spade_event",
    Fingerprint(
        returnType = "V",
        parameters = listOf("Ljava/lang/String;", "Ljava/util/LinkedHashMap;", "L", "Z"),
        filters = listOf(string("mweb_device_id"), string("x_untrusted_minute-watched_spade")),
    ),
)

/** Branch's read of a yes/no setting from its own preferences, such as whether tracking is off. */
val branchPreference = Target(
    "privacy.branch_preference",
    Fingerprint(
        returnType = "Z",
        parameters = listOf("Ljava/lang/String;"),
        custom = { method, classDef ->
            method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { r ->
                    r.definingClass == "Landroid/content/SharedPreferences;" && r.name == "getBoolean"
                } == true
            } == true && classDef.methods.any { m ->
                m.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "branch_referral_shared_pref"
                } == true
            }
        },
    ),
)

/** Branch's switch of its tracking state, (context, whether to turn tracking off). */
val branchTrackingSwitch = Target(
    "privacy.branch_tracking_switch",
    Fingerprint(
        returnType = "V",
        parameters = listOf("Landroid/content/Context;", "Z"),
        filters = listOf(string("disableTracking context: "), string("Tracking disabled. Clearing all pending requests")),
    ),
)

/**
 * Crashlytics' answer to whether it may collect and send on its own (its DataCollectionArbiter): the
 * one ()Z method of the class that keeps Crashlytics' preferences and reads its manifest switch.
 */
val crashlyticsCollection = Target(
    "privacy.crashlytics_collection",
    Fingerprint(
        returnType = "Z",
        parameters = listOf(),
        custom = { method, classDef ->
            val strings = classDef.methods.flatMap { m ->
                m.implementation?.instructions?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.orEmpty()
            }
            !AccessFlags.STATIC.isSet(method.accessFlags) && "com.google.firebase.crashlytics" in strings &&
                "firebase_crashlytics_collection_enabled" in strings
        },
    ),
)

/**
 * The run of Twitch's ANR watchdog, a thread that posts to the main thread every 5 seconds and reports one that
 * doesn't answer with the crash reports. It names itself in its run; Sentry's watchdog of the same name names
 * itself when it is made.
 */
val anrWatchdog = Target(
    "privacy.anr_watchdog",
    Fingerprint(
        name = "run",
        returnType = "V",
        parameters = listOf(),
        filters = listOf(string("|ANR-WatchDog|")),
        custom = { _, classDef -> classDef.superclass == "Ljava/lang/Thread;" },
    ),
)

/** Where Twitch starts Comscore (Analytics.start, with its publisher), told whether the viewer consented. */
val comscoreStart = Target(
    "privacy.comscore_start",
    Fingerprint(
        returnType = "V",
        parameters = listOf("Z"),
        filters = listOf(methodCall(definingClass = "Lcom/comscore/Analytics;", name = "start")),
    ),
)

/**
 * Comscore's set-up, which loads its native library (libcomScore.so) and configures it. Each of Comscore's classes runs
 * it when it is first used, and so does each of its calls: the Android player tells Comscore when it goes to the
 * background and comes back, started or not. Comscore keeps its own names (it refuses to run obfuscated).
 */
val comscoreSetup = Target(
    "privacy.comscore_setup",
    Fingerprint(definingClass = "Lcom/comscore/util/setup/Setup;", name = "setUp", returnType = "V", parameters = listOf()),
)

/**
 * Comscore's calls the Android player makes each time it goes to the background and comes back. Without the set-up,
 * each would end in a missing native method, which Android logs as an error.
 */
val comscoreForegroundCalls = listOf(
    "privacy.comscore_enter_foreground" to "notifyEnterForeground",
    "privacy.comscore_exit_foreground" to "notifyExitForeground",
).map { (id, name) -> Target(id, Fingerprint(definingClass = "Lcom/comscore/Analytics;", name = name, returnType = "V", parameters = listOf())) }

/**
 * The Eppo SDK's timer task, as it sets up its next fetch of the experiments' settings: once when the client is
 * made with polling on, then again after each fetch.
 */
val experimentPolling = Target(
    "privacy.experiment_polling",
    Fingerprint(returnType = "V", parameters = listOf(), filters = listOf(string("[Eppo SDK] Error scheduling next fetch task"))),
)

private const val HOT_UPDATER = "Lcom/hotupdater/HotUpdaterModule;"

/**
 * The React Native bundle the app's React Native host loads: the one Twitch sent over the air when it has kept one,
 * else the one in the app, as the updater picks it in its one call taking nothing and returning a path (the pick
 * also reads and rewrites the kept downloads' records). Its one caller is the host's source preparer. Kept by R8
 * (Twitch's own runtime package).
 */
val reactNativeBundleFile = Target(
    "fix.react_native_bundle_file",
    Fingerprint(
        definingClass = "Ltv/twitch/android/feature/discovery/feed/rn/runtime/StockRNHotUpdaterGateway;",
        name = "getJSBundleFile",
        returnType = "Ljava/lang/String;",
        parameters = listOf("Landroid/content/Context;"),
    ),
)

/** Downloads and keeps a new bundle for the next start, answering its promise. Only JavaScript calls it. */
val reactNativeBundleUpdate = Target(
    "fix.react_native_bundle_update",
    Fingerprint(
        definingClass = HOT_UPDATER,
        name = "updateBundle",
        returnType = "V",
        parameters = listOf("Lcom/facebook/react/bridge/ReadableMap;", "Lcom/facebook/react/bridge/Promise;"),
    ),
)

private const val ENGAGE_RECEIVER ="Ltv/twitch/android/feature/tablet/homeshelf/HomeMediaRowBroadcastReceiver;"

/**
 * Whether Google Engage can be used here: a suspending function (its one parameter is the continuation) of the
 * scheduler of Engage's job, the one field Hilt fills in the receiver Google Play wakes (a manifest class, so R8 keeps
 * its name). Both ways the job is scheduled, at the app's start and from that receiver, ask it, and enqueue the
 * periodic job when the answer is yes or cancel it when it is no. It keeps the answer in an AtomicReference, returns it
 * boxed, and lets a cancellation through while it treats any other failure as no.
 */
fun BytecodePatchContext.engageAvailability(): List<Method> {
    val schedulers = classDefBy(ENGAGE_RECEIVER).fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }.map { it.type }
    val scheduler = schedulers.singleOrNull() ?: throw PatchException("Engage's receiver has ${schedulers.size} fields")
    return classDefBy(scheduler).methods.filter {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.name != "<init>" && it.returnType == "Ljava/lang/Object;" && it.parameterTypes.size == 1 &&
            ENGAGE_ANSWER_CALLS.all { call -> calls(it, call) } &&
            it.implementation?.tryBlocks?.any { block -> block.exceptionHandlers.any { h -> h.exceptionType == CANCELLATION } } == true
    }
}

private const val CANCELLATION = "Ljava/util/concurrent/CancellationException;"

/** The calls Engage's check makes on the answer it keeps: read it, keep it, box it. */
private val ENGAGE_ANSWER_CALLS = listOf(
    "Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;",
    "Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V",
    "Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;",
)

private fun calls(method: Method, descriptor: String) = method.implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == descriptor
} == true

val engageAvailabilitySearch = Search("privacy.engage_availability") { engageAvailability().size }

/** Twitch's one door to Sprig, its survey service: it starts Sprig the first time, then tracks the event. */
val sprigEvent = Target(
    "privacy.sprig_event",
    Fingerprint(
        returnType = "V",
        filters = listOf(methodCall(definingClass = "Lcom/userleap/Sprig;", name = "configure")),
        custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
    ),
)

/** The Android player's send of a Nielsen audit ping, through the Retrofit service of Nielsen's server. */
val nielsenPing = Target(
    "privacy.nielsen_ping",
    Fingerprint(
        returnType = "V",
        filters = listOf(methodCall(definingClass = "Ltv/twitch/android/shared/nielsen/NielsenS2SApi\$NielsenS2SService;", name = "firePing")),
    ),
)

/**
 * The player's handling of the recommendation shown when a video ends: a tap, the countdown running
 * out ("player_rec_autoplay"), or a dismissal, each sent to the player as "play this next".
 */
val recommendationDispatch = Target(
    "playback.recommendation_dispatch",
    Fingerprint(name = "invoke", filters = listOf(string("player_rec_autoplay"))),
)

/**
 * Google Play Core's reading of Play's answer to "is there an update?" (AppUpdateInfo) out of the
 * Bundle Play sends back. Play Core's keys never change, so the strings find it in every version.
 */
val playUpdateInfo = Target(
    "fix.play_update_info",
    Fingerprint(
        returnType = "V",
        parameters = listOf("Landroid/os/Bundle;"),
        filters = listOf(string("update.availability"), string("nonblocking.intent")),
    ),
)

/** A channel's points: the balance and the bonus on offer. R8 keeps its name. */
internal const val POINTS_MODEL = "Ltv/twitch/android/models/communitypoints/CommunityPointsModel;"

/**
 * Where a channel's points provider takes in each new points model (a new balance, a bonus chest on
 * offer): the one lambda that stores a points model in another class, the provider.
 */
val pointsUpdate = Target(
    "rewards.points_update",
    Fingerprint(
        name = "invoke",
        returnType = "Ljava/lang/Object;",
        parameters = listOf("Ljava/lang/Object;"),
        custom = { method, _ ->
            method.implementation?.instructions?.any { instruction ->
                instruction.opcode == Opcode.IPUT_OBJECT &&
                    ((instruction as ReferenceInstruction).reference as FieldReference).let { it.type == POINTS_MODEL && it.definingClass != method.definingClass }
            } == true
        },
    ),
)

/**
 * The player's read of the quality saved for a kind of video (`"video_quality" + suffix`), which gives
 * "auto" when none is saved.
 */
val savedQuality = Target(
    "playback.saved_quality",
    Fingerprint(
        returnType = "Ljava/lang/String;",
        parameters = listOf(),
        filters = listOf(string("auto"), string("video_quality"), methodCall(definingClass = "Ljava/lang/String;", name = "concat")),
    ),
)

/**
 * The player's view model reading the saved quality into the state its quality list shows (and, for
 * "audio_only", restoring audio-only mode); it too gives "auto" when none is saved.
 */
val savedQualityState = Target(
    "playback.saved_quality_state",
    Fingerprint(
        name = "emit",
        filters = listOf(string("video_quality"), string("auto"), string("audio_only")),
    ),
)

/**
 * The Android player's choice of a quality by name: "auto", or the quality whose IVS name equals the
 * name asked for. IVS keeps its names.
 */
val qualityByName = Target(
    "playback.quality_by_name",
    Fingerprint(
        returnType = "V",
        parameters = listOf("Ljava/lang/String;", "Z"),
        filters = listOf(
            string("auto"),
            methodCall(definingClass = "Lcom/amazonaws/ivs/player/Player;", name = "getQualities"),
            methodCall(definingClass = "Lcom/amazonaws/ivs/player/Quality;", name = "getName"),
        ),
    ),
)

/**
 * The Android player's handling of a live stream's timed ID3 metadata (loudness, Twitch's commands),
 * which arrives every few seconds while a live stream plays.
 */
val playerMetadata = Target(
    "playback.player_metadata",
    Fingerprint(
        returnType = "V",
        parameters = listOf("Lorg/json/JSONObject;"),
        filters = listOf(string("stream_loudness"), string("TXXX")),
    ),
)

/** Where the live player's controls take the viewer count's view, after the bottom controls'. */
val streamStats = Target(
    "playback.stream_stats",
    Fingerprint(
        filters = listOf(
            resourceLiteral(ResourceType.ID, "bottom_overlay_controls"),
            resourceLiteral(ResourceType.ID, "stream_stats_text"),
        ),
    ),
)

/** The state of the buttons in a stream's info (Follow, Subscribe, Gift a Sub, notifications): its toString. */
val streamButtons = Target(
    "interface.stream_buttons",
    Fingerprint(
        name = "toString",
        returnType = "Ljava/lang/String;",
        parameters = listOf(),
        filters = listOf(string("Visible(buttons="), string(", onNotificationSettingSelected=")),
    ),
)

/** The state of the buttons in the chat's header, beside the channel's name (Follow, Subscribe, Gift a Sub): its toString. */
/** What the chat header's buttons may show (Follow, Subscribe, Gift, Get Bits): its toString. */
val chatHeaderEligibility = Target(
    "interface.chat_header_eligibility",
    Fingerprint(
        name = "toString",
        returnType = "Ljava/lang/String;",
        parameters = listOf(),
        filters = listOf(string("ButtonsEligibilityState(followState="), string(", isBitsButtonEnabled=")),
    ),
)

val chatHeaderButtons = Target(
    "interface.chat_header_buttons",
    Fingerprint(
        name = "toString",
        returnType = "Ljava/lang/String;",
        parameters = listOf(),
        filters = listOf(string("Visible(buttons="), string(", isViewerFollowing=")),
    ),
)

/** The route of the Turbo offer that opens over the home screen when the app starts: its toString. */
val turboStartRoute = Target(
    "interface.turbo_start_route",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("TurboAppStartUpsell"))),
)

/**
 * The landing screen's offer of Turbo right after signing up: the coroutine that asks whether the trial is open to the
 * new viewer and hands the offer to the Turbo router. It alone names the trial's helper, a lateinit field it checks.
 */
val turboSignupOffer = Target(
    "interface.turbo_signup_offer",
    Fingerprint(returnType = "Ljava/lang/Object;", filters = listOf(string("turboFreeTrialEligibilityHelper"))),
)

/** Whether a stream says it is sponsored: a getter of the stream's model, a class whose names R8 keeps. */
val streamSponsored = Target(
    "interface.stream_sponsored",
    Fingerprint(definingClass = "Ltv/twitch/android/models/streams/StreamModel;", name = "getHasBrandedContent", returnType = "Ljava/lang/Boolean;", parameters = listOf()),
)

/** Whether a video says it is sponsored: a getter of the video's model, a class whose names R8 keeps. */
val videoSponsored = Target(
    "interface.video_sponsored",
    Fingerprint(definingClass = "Ltv/twitch/android/models/videos/VodModel;", name = "getHasBrandedContent", returnType = "Ljava/lang/Boolean;", parameters = listOf()),
)

/** Settings' Turbo row, which draws its "Ad-free viewing" label when its first argument says so. */
val turboRow = Target(
    "interface.turbo_row",
    Fingerprint(
        returnType = "V",
        filters = listOf(
            resourceLiteral(ResourceType.STRING, "viewer_account_menu_turbo"),
            resourceLiteral(ResourceType.STRING, "viewer_account_menu_turbo_upsell"),
        ),
    ),
)

/**
 * The certificate-error handling of Twitch's in-app web pages (its portal), which logs the error and
 * hands it to the page's listener; the other web page client hands it to the same listener.
 */
val webPageSslError = Target(
    "fix.web_page_ssl_error",
    Fingerprint(
        name = "onReceivedSslError",
        returnType = "V",
        parameters = listOf("Landroid/webkit/WebView;", "Landroid/webkit/SslErrorHandler;", "Landroid/net/http/SslError;"),
        filters = listOf(string("onReceivedSslError(view=")),
    ),
)

/**
 * Twitch's routing to a destination (an enum of screens): a signed-out user is sent to the login screen
 * for every destination but Family Center, a signed-in one to the main screen.
 */
val destinationRoute = Target(
    "interface.destination_route",
    Fingerprint(returnType = "V", filters = listOf(string("destinationOrdinal"), string("intent_router"))),
)

/**
 * The main screen's choice of its form (tabs, Family Center, or the login wall): signed out, it shows the login wall
 * unless the destination is Family Center. A method of its own taking the Intent on 32.2.0; inline in the main
 * screen's onCreate on 32.1.0.
 */
val mainScreenForm = Target(
    "interface.main_screen_form",
    Fingerprint(filters = listOf(string("destinationOrdinal"), string("navigation_controller"))),
)

/** The chat's view of its message list, which takes the list's RecyclerView from its layout. */
val chatList = Target(
    "chat.message_list",
    Fingerprint(
        name = "<init>",
        parameters = listOf("I", "Landroid/view/View;"),
        filters = listOf(resourceLiteral(ResourceType.ID, "chat_message_recycler_view")),
    ),
)

/** A live chat message as it arrives (sender, tokens of its text): its toString. */
val liveChatMessage = Target(
    "chat.live_message",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("LiveChatMessage(messageId="))),
)

/** A row of the chat list, made from a message: its toString. */
val chatRow = Target(
    "chat.row",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("MessageRecyclerItem(messageId="))),
)

/** The sender of a chat message: its toString. */
val chatUser = Target(
    "chat.user",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("ChatMessageUser(userId="))),
)

/** The signed-in user the chat connection uses (an ID, a display name, a user name and a token): its toString. */
val loggedInUser = Target(
    "chat.logged_in_user",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("LoggedInUser(userId="))),
)

/** The chat connection's setting of the user it signs in as, which it logs ("Setting active user: <ID>"). */
val chatActiveUser = Target(
    "chat.active_user",
    Fingerprint(returnType = "V", filters = listOf(string("Setting active user: "))),
)

/**
 * The live chat's view of its message list: its constructor, which takes the view and the list's own view, finds
 * the "more messages below" pill and gives the list its touch listener. (Twitch's other chat lists, such as a
 * video's chat replay, are made elsewhere; the broadcaster's own chat while streaming makes its view from a Context.)
 */
val liveChatView = Target(
    "chat.live_view",
    Fingerprint(
        name = "<init>",
        custom = { method, _ -> method.parameterTypes.size == 2 && method.parameterTypes.first().toString() == "Landroid/view/View;" },
        filters = listOf(
            resourceLiteral(ResourceType.ID, "chat_more_messages_below_text"),
            methodCall(name = "setOnTouchListener", parameters = listOf("Landroid/view/View${'$'}OnTouchListener;"), returnType = "V"),
        ),
    ),
)

/**
 * The chat's sending of a message the viewer typed: it refuses one over Twitch's 500 characters (the "over the
 * limit" plural) and takes the message replied to (ReplyParentInfo, a model class whose name R8 keeps).
 */
val chatSend = Target(
    "chat.send",
    Fingerprint(
        returnType = "Z",
        filters = listOf(resourceLiteral(ResourceType.PLURALS, "over_char_limit")),
        custom = { method, _ -> method.parameterTypes.lastOrNull()?.toString() == REPLY_PARENT_INFO },
    ),
)

/**
 * The chat input's hiding of the keyboard: it hides the soft input from its box (a MultiAutoCompleteTextView, the
 * only box of that kind that hides it) and clears the box's focus (R8 calls that View's clearFocus).
 */
val chatInputHide = Target(
    "chat.input_hide",
    Fingerprint(
        returnType = "V",
        parameters = listOf(),
        filters = listOf(
            methodCall(definingClass = "Landroid/view/inputmethod/InputMethodManager;", name = "hideSoftInputFromWindow"),
            methodCall(definingClass = "Landroid/view/View;", name = "clearFocus"),
        ),
        custom = { method, _ ->
            method.implementation?.instructions?.any {
                it.opcode == Opcode.CHECK_CAST && ((it as ReferenceInstruction).reference as TypeReference).type == "Landroid/widget/MultiAutoCompleteTextView;"
            } == true
        },
    ),
)

/**
 * The chat's message bar being built: the view that inflates the bar's layout (the message box, the channel points
 * and send buttons) and takes the bar's background from it. Twitch builds the bar here only, for the chat of a
 * stream (portrait and landscape alike).
 */
val chatInputRow = Target(
    "chat.input_row",
    Fingerprint(
        name = "<init>",
        filters = listOf(
            resourceLiteral(ResourceType.LAYOUT, "chat_message_input_view"),
            resourceLiteral(ResourceType.ID, "chat_input_background"),
        ),
    ),
)

/** A comment of a video's chat replay (commenter, message): its toString. */
val replayComment = Target(
    "chat.replay_comment",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("ChommentModel(id="))),
)

/** The message of a chat replay comment (body, emotes): its toString. */
val replayMessage = Target(
    "chat.replay_message",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("ChommentMessageModel(body="))),
)

/** The commenter of a chat replay comment: its toString. */
val replayCommenter = Target(
    "chat.replay_commenter",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("ChommentCommenterModel(id="))),
)

/** The holder of a chat replay row, which takes the comment's text view from its layout. */
val replayRowHolder = Target(
    "chat.replay_row_holder",
    Fingerprint(name = "<init>", parameters = listOf("Landroid/view/View;"), filters = listOf(resourceLiteral(ResourceType.ID, "chomment_text_view"))),
)

/** A Drop to claim: its instance, the Drop and the channel. R8 keeps its name. */
internal const val DROPS_CLAIM = "Ltv/twitch/android/shared/drops/model/DropsClaim;"

/** A presenter's state, which RxPresenter takes in its push of a new one. R8 keeps the name. */
internal const val PRESENTER_STATE = "Ltv/twitch/android/core/mvp/presenter/PresenterState;"

/**
 * Each state [code] makes of a Drop alone (`new state(DropsClaim)`) and pushes to its presenter: the state register is
 * followed from its `new-instance` through its constructor to the next call handed it, which must take one
 * PresenterState and return nothing (RxPresenter's push). A state handed anything else first, or not before a jump, a
 * return or a write over its register, is not one: the view's own state, which also holds the Drop, goes to the view
 * after a jump, however R8 lays the branches out.
 */
fun claimStates(code: List<Instruction>): List<Pair<String, MethodReference>> = code.indices.mapNotNull { i ->
    val made = (code[i].takeIf { it.opcode == Opcode.NEW_INSTANCE } as? ReferenceInstruction)?.reference as? TypeReference ?: return@mapNotNull null
    val state = (code[i] as OneRegisterInstruction).registerA
    var constructed = false
    for (at in i + 1 until code.size) {
        val instruction = code[at]
        val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        val registers = instruction.registers()
        if (call != null && state in registers) {
            val params = call.parameterTypes.map(CharSequence::toString)
            if (constructed) {
                return@mapNotNull (made.type to call).takeIf {
                    call.returnType == "V" && params == listOf(PRESENTER_STATE) && registers.size == 2 && registers[1] == state
                }
            }
            if (call.definingClass != made.type || call.name != "<init>" || registers.first() != state || params != listOf(DROPS_CLAIM)) return@mapNotNull null
            constructed = true
        }
        if (!instruction.opcode.canContinue() || instruction.writes(state)) return@mapNotNull null
    }
    null
}

/**
 * The lambda of the channel's Drops notice: one case takes a claimable Drop and shows the notice as
 * claimable (it pushes a state made of the Drop), another takes the notice's taps and claims the Drop by its
 * instance ID. The push's name changes with R8 (u2 on 32.2.0, v2 on 32.1.0), so it is found by what it is handed.
 */
val dropsNotice = Target(
    "rewards.drops_notice",
    Fingerprint(
        name = "invoke",
        returnType = "Ljava/lang/Object;",
        parameters = listOf("Ljava/lang/Object;"),
        custom = { method, _ ->
            val code = method.implementation?.instructions?.toList().orEmpty()
            code.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { r -> r.definingClass == DROPS_CLAIM && r.name == "getDropInstanceId" } == true } &&
                claimStates(code).isNotEmpty()
        },
    ),
)

/** A video's chat replay is told the video and its channel (whose names R8 keeps) as it connects. */
val replayChannel = Target(
    "emotes.replay_channel",
    Fingerprint(
        returnType = "V",
        parameters = listOf("Ltv/twitch/android/models/videos/VodModel;", "Ltv/twitch/android/models/channel/ChannelModel;"),
        filters = listOf(string("chat_connectedfor_vod")),
    ),
)

/** The chat header's view, which takes its buttons' ComposeView from its layout. */
val chatHeaderView = Target(
    "emotes.chat_header_view",
    Fingerprint(name = "<init>", filters = listOf(resourceLiteral(ResourceType.ID, "chat_header_buttons_container"))),
)

private fun describedAs(id: String, start: String) =
    Target(id, Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string(start))))

/** A cell of the emote picker (its id, the emote a tap gives, how it shows): its toString. */
val pickerCell = describedAs("emotes.picker_cell", "EmoteUiModel(id=")

/** A set of the emote picker (a header and its cells): its toString. */
val pickerSet = describedAs("emotes.picker_set", "EmoteUiSet(header=")

/** A picker header with a channel's name (the channel's set, or one you subscribe to): its toString. */
val pickerNamedHeader = describedAs("emotes.picker_named_header", "EmoteHeaderNamedUiModel(loginName=")

/** An emote of the picker you can use (a tap puts it in the message): its toString. */
val pickerUnlocked = describedAs("emotes.picker_unlocked", "Unlocked(emote=")

/** What a tap on an emote puts in the message (its code and id): its toString. */
val emoteInput = describedAs("emotes.message_input", "EmoteMessageInput(code=")

/** An emote with the channel it belongs to: its toString. */
val ownedEmote = describedAs("emotes.owned_emote", "WithOwner(id=")

/** The event Twitch keeps a tapped emote by, for its "Frequently Used" set: its toString. */
val emoteTapped = describedAs("emotes.emote_tapped", "EmoteClicked(emoteModel=")

/** The emote picker's view, which takes its tab buttons from its layout. */
val pickerView = Target(
    "emotes.picker_view",
    Fingerprint(
        name = "<init>",
        filters = listOf(resourceLiteral(ResourceType.ID, "frequent_emotes_button"), resourceLiteral(ResourceType.ID, "all_emotes_button")),
    ),
)

/** The chat input's emote suggestions for the word being typed, which drop a leading colon. */
val emoteSuggestions = Target(
    "emotes.suggestions",
    Fingerprint(returnType = "Ljava/util/ArrayList;", parameters = listOf("Ljava/lang/CharSequence;"), filters = listOf(string(":"))),
)

/** A row of the chat input's suggestions, made from its layout. */
val suggestionRow = Target(
    "emotes.suggestion_row",
    Fingerprint(
        name = "getView",
        returnType = "Landroid/view/View;",
        parameters = listOf("I", "Landroid/view/View;", "Landroid/view/ViewGroup;"),
        filters = listOf(resourceLiteral(ResourceType.LAYOUT, "autocomplete_dropdown_item")),
    ),
)

/** The app's check before a video ad of its own: an Rx emitter's case (R8 merged it with others) that reads the staff's ad test settings. */
val clientAdCheck = Target(
    "ads.client_ad_check",
    Fingerprint(
        returnType = "V",
        filters = listOf(string("bypass_ad_eligibility"), string("skip_preroll"), string("decline_all_ads")),
        custom = { method, _ -> method.name != "<init>" && method.parameterTypes.size == 1 },
    ),
)

/** The native player's handler of the playlist's cues (an ad starts, the stream is back, picture-by-picture). */
val playerCues = Target(
    "ads.player_cues",
    Fingerprint(
        returnType = "V",
        parameters = listOf("Lorg/json/JSONObject;"),
        filters = listOf(string("twitch-stitched-ad"), string("twitch-stream-source"), string("pbyp-preflight")),
    ),
)

/** Twitch's own bar over a stream's ad (the countdown, Learn more): its render. */
val adBar = Target(
    "ads.ad_bar",
    Fingerprint(
        returnType = "V",
        parameters = listOf("Ltv/twitch/android/core/mvp/viewdelegate/ViewDelegateState;"),
        filters = listOf(string("install_now_url"), string("learn_more_url")),
    ),
)

/** The ad bar's state while an ad plays: its toString. */
val adPlaying = Target(
    "ads.ad_playing",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("AdPlaying(countdownText="))),
)

/** The info every ad request of the app's own carries (its channel among it): its toString. */
val adRequestInfo = Target(
    "ads.ad_request_info",
    Fingerprint(
        name = "toString",
        returnType = "Ljava/lang/String;",
        parameters = listOf(),
        filters = listOf(string("BaseAdRequestInfo(playerAdTrackingSnapshot=")),
    ),
)

/**
 * Twitch's line under the video during an ad ("Thanks for watching this ad to support …") and the small picture of the
 * stream beside it: its view's constructor.
 */
val adNotice = Target(
    "ads.ad_notice",
    Fingerprint(
        name = "<init>",
        filters = listOf(resourceLiteral(ResourceType.ID, "ad_metadata_channel_name"), resourceLiteral(ResourceType.ID, "ads_pbyp_portrait_container")),
    ),
)

/** Twitch's one shortener of counts ("12.8K"), whose German form has a format of its own. */
val compactCount = Target(
    "interface.compact_count",
    Fingerprint(
        definingClass = "Ltv/twitch/android/util/NumberFormatUtil;",
        returnType = "Ljava/lang/String;",
        parameters = listOf("J", "Z"),
        filters = listOf(string("%.1f Tsd.")),
    ),
)

/** Whether the viewer has seen the mature content warning for a channel (with Twitch's debug override). */
val matureWarningSeen = Target(
    "interface.mature_warning_seen",
    Fingerprint(returnType = "Z", parameters = listOf("Ljava/lang/String;"), filters = listOf(string("override_mature_checks"))),
)

/** The render of the content classification label (in a class R8 merged with other views). */
val contentLabel = Target(
    "interface.content_label",
    Fingerprint(
        returnType = "V",
        parameters = listOf("Ltv/twitch/android/core/mvp/viewdelegate/ViewDelegateState;"),
        filters = listOf(resourceLiteral(ResourceType.STRING, "ccl_disclosure_label_error")),
    ),
)

/** The content label's state for a mature stream: its toString. */
val matureContentState = Target(
    "interface.mature_content_state",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("MatureContent(matureContentTagNames="))),
)

/** The destination of a stream (its model, a raid's ID among others): its toString. */
val streamDestination = Target(
    "playback.stream_destination",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("Theatre(model="), string(", raidId="))),
)

/** Twitch's chat line builder: its constructor makes the time format "H:mm". */
val chatLineBuilder = Target(
    "chat.line_builder",
    Fingerprint(name = "<init>", filters = listOf(string("H:mm"))),
)

/**
 * The chat line builder's name colour: the one method of the builder taking (Context, Integer, String, int) and
 * returning an int, the sender's colour as it reads on the background it gets (0 when the line goes over the video).
 */
fun BytecodePatchContext.nameColors() = classDefBy(find(chatLineBuilder).method.definingClass).methods.filter {
    it.returnType == "I" &&
        it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "Ljava/lang/Integer;", "Ljava/lang/String;", "I")
}

val chatNameColor = Search("chat.name_color") { nameColors().size }

/**
 * Twitch's Compose theme: the one static function taking (dark, over the video, content, composer, int, int) that
 * hands its screens their colour palettes (Twitch's main palette, its brand palette and an extended one, each for
 * light, dark and over the video). Each palette but the main one is the static instance of its own class, so the
 * function reads several static fields whose class is their type.
 */
val composeTheme = Target(
    "appearance.compose_theme",
    Fingerprint(
        returnType = "V",
        custom = { method, _ ->
            val types = method.parameterTypes.map(CharSequence::toString)
            AccessFlags.STATIC.isSet(method.accessFlags) && types.size == 6 && types[0] == "Z" && types[1] == "Z" &&
                types[2] == "Lkotlin/jvm/functions/Function2;" && types[4] == "I" && types[5] == "I" &&
                (method.implementation?.instructions ?: emptyList()).count { instruction ->
                    val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                    instruction.opcode == Opcode.SGET_OBJECT && field != null && field.definingClass == field.type
                } >= 2
        },
    ),
)

/** A palette's class: one whose instances hold ten or more colours (long fields, its own or its superclass's). */
private fun BytecodePatchContext.isPalette(type: String): Boolean {
    var colours = 0
    var current: String? = type
    while (current != null && current.startsWith("L")) {
        val def = classDefByOrNull(current) ?: break
        colours += def.fields.count { it.type == "J" && !AccessFlags.STATIC.isSet(it.accessFlags) }
        current = def.superclass
    }
    return colours >= 10
}

/** The static fields holding the palettes the Compose theme hands out, in the order it reads them (`LA;->f:LT;`). */
fun BytecodePatchContext.composePalettes(): List<String> =
    find(composeTheme).method.implementation!!.instructions.mapNotNull { instruction ->
        if (instruction.opcode != Opcode.SGET_OBJECT) return@mapNotNull null
        val field = (instruction as ReferenceInstruction).reference as FieldReference
        if (isPalette(field.type)) "${field.definingClass}->${field.name}:${field.type}" else null
    }.distinct()

/** How many palettes the extension can take (ComposePalettes' bridges palette0 to palette8). */
const val COMPOSE_PALETTE_BRIDGES = 9

/** 1 when the theme hands out palettes and the extension has a bridge for each, as the patch wants. */
val composePaletteSearch = Search("appearance.compose_palettes") { if (composePalettes().size in 1..COMPOSE_PALETTE_BRIDGES) 1 else 0 }

/**
 * The size in pixels Twitch loads an image of a chat message at (an emote, a badge): the one static method that
 * takes a context and an image, and asks the image whether it fits its height, its landscape size and its size.
 */
val chatImageSize = Target(
    "chat.image_size",
    Fingerprint(
        returnType = "I",
        filters = listOf(methodCall(definingClass = "Ljava/lang/Integer;", name = "intValue")),
        custom = { method, _ ->
            val types = method.parameterTypes.map(CharSequence::toString)
            val image = types.getOrNull(1)
            AccessFlags.STATIC.isSet(method.accessFlags) && types.size == 2 && types[0] == "Landroid/content/Context;" &&
                method.implementation?.instructions?.mapNotNull {
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)
                        ?.takeIf { r -> r.definingClass == image && r.parameterTypes.isEmpty() }?.returnType
                }?.toSet()?.containsAll(listOf("Z", "I", "Ljava/lang/Integer;")) == true
        },
    ),
)

/** An emote in a chat message's text: its toString. */
val emoteToken = Target(
    "chat.emote_token",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("EmoteToken(id="))),
)

/** An added community highlight (hype train, gift subs, polls, ...): its toString. */
val addHighlight = Target(
    "chat.add_highlight",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("AddCommunityHighlight(model="))),
)

/** The hype train highlight's kind: its toString. */
val hypeTrainKind = Target(
    "chat.hype_train_kind",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("HypeTrain(isGoldenKappaTrain="))),
)

/**
 * The maker of a chat message's header: a method (static or not) that takes the live message alone and, for a reply,
 * makes the "Replying to" line from the ReplyParentInfo (a model class whose name R8 keeps) it reads off that message.
 */
val replyHeader = Target(
    "chat.reply_header",
    Fingerprint(
        filters = listOf(methodCall(definingClass = REPLY_PARENT_INFO, name = "getParentMessageBody")),
        custom = { method, _ ->
            val message = method.parameterTypes.singleOrNull()?.toString()
            message != null && message != "Ljava/lang/Object;" && method.returnType != "V" && method.implementation?.instructions?.any {
                it.opcode == Opcode.IGET_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).let { field ->
                    field.definingClass == message && field.type == REPLY_PARENT_INFO
                }
            } == true
        },
    ),
)

/** A private callout (a watch streak reached, a resub anniversary, ...), the kind of which is an enum: its toString. */
val privateCallout = Target(
    "chat.private_callout",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("PrivateCalloutsCommonModel(id="))),
)

/** The event that queues a private callout to show: its toString. */
val privateCalloutReceived = Target(
    "chat.private_callout_received",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("PrivateCalloutReceived(privateCalloutsCommonModel="))),
)

/** An on-screen celebration (a Power-up's or an alert's) waiting for its delay: its toString. */
val delayedCelebration = Target(
    "chat.delayed_celebration",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("DelayedCelebrationEvent(delayMs="))),
)

/** The event that queues an on-screen celebration to play: its toString. */
val celebrationReceived = Target(
    "chat.celebration_received",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("CelebrationReceived(delayedCelebrationEvent="))),
)

/** The lambda that queues each arriving private callout, and its queueing call (see [queueing]). */
val calloutQueueing = Search("chat.private_callout_queueing") { queueings(find(privateCalloutReceived).originalMethod.definingClass).count() }

/** The lambda that queues each on-screen celebration to play, and its queueing call (see [queueing]). */
val celebrationQueueing = Search("chat.celebration_queueing") { queueings(find(celebrationReceived).originalMethod.definingClass).count() }

/**
 * The one lambda (an invoke(Object)Object of Twitch's, which R8 may have merged with others) that makes new [event]s,
 * and the call it queues each with, the same for every one (see [queueings]).
 */
fun BytecodePatchContext.queueing(event: String): Pair<MutableMethod, String> {
    val found = queueings(event)
    val (lambda, call) = found.singleOrNull() ?: throw PatchException("$event is queued in ${found.size} places: ${found.map { it.second }}")
    val method = lambda.originalMethod
    call ?: throw PatchException("${method.definingClass}->${method.name} makes $event but queues it with no call found")
    return lambda.method to call
}

/**
 * Each lambda that makes new [event]s, once for each different call it queues them with (null where none is found).
 * The call is looked for after the event's constructor, in the same run of code: before the run ends (a return, a
 * goto or a throw) or the event's register is written again. It is a method that returns nothing and takes the new
 * event alone, as the event's own type or one of its supertypes, called on another object (invoke-virtual or
 * invoke-interface, with its registers listed or as a range), so an unrelated call of another branch is never taken.
 */
fun BytecodePatchContext.queueings(event: String): List<Pair<Match, String?>> {
    val makes = { instruction: Instruction ->
        instruction.opcode == Opcode.NEW_INSTANCE && ((instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type == event
    }
    val lambdas = Fingerprint(name = "invoke", returnType = "Ljava/lang/Object;", parameters = listOf("Ljava/lang/Object;"), custom = { method, _ ->
        inTwitch(method.definingClass) && method.implementation?.instructions?.any(makes) == true
    }).matchAllOrNull().orEmpty()
    return lambdas.flatMap { lambda ->
        val code = lambda.originalMethod.implementation!!.instructions.toList()
        code.indices.filter { makes(code[it]) }.map { queueCall(code, it, event) }.distinct().map { lambda to it }
    }
}

/** How many places [queueings] found, or 0 when one of them has no call: what fpscan reports. */
private fun List<Pair<Match, String?>>.count() = if (any { it.second == null }) 0 else size

private val QUEUE_CALLS = setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_INTERFACE, Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_INTERFACE_RANGE)

/** The call that queues the [event] made at [made] of [code], as a descriptor, or null (see [queueings]). */
private fun BytecodePatchContext.queueCall(code: List<Instruction>, made: Int, event: String): String? {
    val register = (code[made] as OneRegisterInstruction).registerA
    var constructed = false
    for (at in made + 1 until code.size) {
        val instruction = code[at]
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        val registers = instruction.registers()
        if (reference != null && !constructed) {
            constructed = reference.definingClass == event && reference.name == "<init>" && registers.firstOrNull() == register
        } else if (reference != null && instruction.opcode in QUEUE_CALLS && reference.returnType == "V" && reference.parameterTypes.size == 1 &&
            registers.size == 2 && registers[1] == register && isA(event, reference.parameterTypes.single().toString())
        ) {
            return reference.descriptor()
        }
        if (!instruction.opcode.canContinue() || instruction.writes(register)) return null
    }
    return null
}

/** The registers an invoke passes, the object called on first. */
private fun Instruction.registers(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

private fun Instruction.writes(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val written = (this as? OneRegisterInstruction)?.registerA ?: return false
    return written == register || (opcode.setsWideRegister() && written + 1 == register)
}

/** Whether a [type] of Twitch's is a [parent]: itself, a superclass or an interface, followed through Twitch's classes. */
private fun BytecodePatchContext.isA(type: String, parent: String): Boolean {
    if (type == parent || parent == "Ljava/lang/Object;") return true
    val def = classDefByOrNull(type) ?: return false
    return def.superclass?.let { isA(it, parent) } == true || def.interfaces.any { isA(it, parent) }
}

/** The viewer's data consent (its options, vendors, GDPR and DMA choices): its toString. */
val userDataConsent = Target(
    "privacy.user_data_consent",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("UserDataConsent(consentOptions="))),
)

/** The consent's options (whether to show the cookie notice among them): its toString. */
val consentOptions = Target(
    "privacy.consent_options",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("ConsentOptions(isDeniedUnderage="))),
)

/** The countdown of a highlight banner above the chat: its toString. */
val bannerCountdown = Target(
    "rewards.banner_countdown",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("BannerCountdown(durationMS="))),
)

/** A chat line redrawn after its message was deleted ("<message deleted>"). */
val deletedLine = Target(
    "chat.deleted_line",
    Fingerprint(
        returnType = "Landroid/text/Spanned;",
        parameters = listOf("Ljava/lang/String;", "Landroid/text/SpannedString;", "Landroid/content/Context;", "Ltv/twitch/android/core/mvp/viewdelegate/EventDispatcher;", "Z"),
    ),
)

/** The chat's reader of moderation messages (message deletions, chat clears). */
val chatModeration = Target(
    "chat.moderation",
    Fingerprint(filters = listOf(string(" but no target-msg-id in tags found"), string("target-user-id"))),
)

/** A chat line's spans (timestamp, badges, sender, message): its toString. */
val chatSpanGroup = Target(
    "chat.span_group",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("ChatMessageSpanGroup(timestampSpan="))),
)

/** A badge in a chat line (its name and image): its toString. */
val badgeModel = Target(
    "chat.badge_model",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("MessageBadgeViewModel(name="))),
)

/** A badge's key in Twitch's badge registry (its set and version): its toString. */
val badgeKey = Target(
    "chat.badge_key",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("BadgeKey(setId="))),
)

/** The chat connection's join of a channel (ChannelInfo, StreamType, reconnecting). */
val chatJoin = Target(
    "chat.join",
    Fingerprint(
        returnType = "V",
        parameters = listOf("Ltv/twitch/android/models/channel/ChannelInfo;", "Ltv/twitch/android/models/streams/StreamType;", "Z"),
        filters = listOf(string("outstanding_disconnect")),
    ),
)

/** The chat's event of messages received, live or from its history: its toString. */
val chatMessagesEvent = Target(
    "chat.messages_event",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("MessagesReceivedEvent(channelId="))),
)

/** A message as the chat connection keeps it (its ID and its info): its toString. */
val chatConnectionMessage = Target(
    "chat.connection_message",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("ChatLiveMessage(messageId="))),
)

/** A line of the chat server taken apart (tags, prefix, command, channel, text): its toString. */
val chatServerLine = Target(
    "chat.server_line",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("IrcEventComponents(messageTags="))),
)

/** A chat channel's properties (the viewer, the channel, its restrictions): its toString. */
val chatChannelProperties = Target(
    "chat.channel_properties",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("ChatChannelProperties(userInfo="))),
)

/** A chat channel's info (its name, language, restrictions on the viewer): its toString. */
val chatChannelInfo = Target(
    "chat.channel_info",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("ChatChannelInfo(name="))),
)

/** A message's info (sender, flags, time, text, badges): its toString. */
val chatMessageInfo = Target(
    "chat.message_info",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("ChatMessageInfo(userInfo="))),
)

/**
 * The chat's asking Twitch's server for a channel's history (a suspend function of the channel, its config and a
 * continuation), which ends in the chat's event of messages from history.
 */
val chatHistory = Target(
    "chat.history",
    Fingerprint(
        returnType = "Ljava/lang/Object;",
        custom = { method, _ ->
            method.parameterTypes.size == 3 && method.parameterTypes[0].toString() == "Ltv/twitch/android/models/Tuid;" &&
                method.parameterTypes[1].toString() == "Ltv/twitch/android/shared/chat/pub/messages/ChatHistoryRequestConfig;"
        },
    ),
)

/**
 * One part of the screen's start of a channel's chat (the chat's config of history alone): Twitch's history of the
 * channel first, then the channel's live messages, each from a source of its own that this part keeps.
 */
val chatHistoryAndLive = Target(
    "chat.history_and_live",
    Fingerprint(
        parameters = listOf("Ltv/twitch/android/shared/chat/pub/messages/ChatHistoryRequestConfig;"),
        custom = { method, _ -> inTwitch(method.definingClass) && method.name != "<init>" && !AccessFlags.STATIC.isSet(method.accessFlags) },
    ),
)

/** Whether the player shows its video debug panel (a staff debug setting). */
val videoDebugPanel = Target(
    "playback.video_debug_panel",
    Fingerprint(returnType = "Z", parameters = listOf(), filters = listOf(string("showVideoDebugPanel"))),
)

/** The player presenters' base class: its static init names the presenter's disposables. */
val playerPresenter = Target(
    "playback.player_presenter",
    Fingerprint(name = "<clinit>", filters = listOf(string("playerStateAndEventDisposable"))),
)

/** A live stream's model, whose name R8 keeps. */
private const val STREAM_MODEL = "Ltv/twitch/android/models/streams/StreamModel;"

/**
 * The live player presenters: the kinds of the player presenters' base class that hold one stream (StreamModel keeps its
 * name). One in each Twitch version here; the channel memory, the stream rhythm and multiview read the stream it holds,
 * and Reload tells a live stream by it (through the first two).
 */
fun BytecodePatchContext.livePresenters(): List<String> {
    val base = find(playerPresenter).method.definingClass
    return Fingerprint(custom = { method, classDef ->
        method.name == "<init>" && classDef.superclass == base
            && classDef.fields.count { it.type == STREAM_MODEL && !AccessFlags.STATIC.isSet(it.accessFlags) } == 1
    }).matchAllOrNull().orEmpty().map { it.method.definingClass }.filter(::inTwitch).distinct()
}

val livePresenterSearch = Search("playback.live_presenter") { livePresenters().size }

/** The player settings sheet (the gear's): its constructor, which finds the Background audio and Picture in picture rows. */
val playerSettingsSheet = Target(
    "playback.player_settings_sheet",
    Fingerprint(
        name = "<init>",
        filters = listOf(resourceLiteral(ResourceType.ID, "background_audio_text"), resourceLiteral(ResourceType.ID, "pip_wrapper")),
    ),
)

/** The video's gesture listener: its long press, which reads where the finger is (not a generic view's performLongClick). */
val videoLongPress = Target(
    "playback.video_long_press",
    Fingerprint(
        name = "onLongPress",
        returnType = "V",
        parameters = listOf("Landroid/view/MotionEvent;"),
        custom = { method, classDef ->
            classDef.superclass == "Landroid/view/GestureDetector\$SimpleOnGestureListener;" &&
                classDef.methods.any { it.name == "onFling" } &&
                classDef.methods.any { it.name == "onSingleTapConfirmed" } &&
                method.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { r ->
                        r.definingClass == "Landroid/view/MotionEvent;" && r.name == "getX" && r.parameterTypes.isEmpty()
                    } == true
                } == true &&
                method.implementation?.instructions?.none {
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "performLongClick"
                } == true
        },
    ),
)

/** The player view's display types (fit, crop, match width): their static init names them. */
val playerDisplayType = Target(
    "playback.player_display_type",
    Fingerprint(name = "<clinit>", filters = listOf(string("AspectRatio"), string("ForceCrop"), string("MatchWidth"))),
)

/** The native player's view: its constructor finds the video's container, the error frame and the captions. */
val playerVideoView = Target(
    "playback.player_video_view",
    Fingerprint(
        name = "<init>",
        filters = listOf(
            resourceLiteral(ResourceType.ID, "playback_view_container"),
            resourceLiteral(ResourceType.ID, "error_frame"),
            resourceLiteral(ResourceType.ID, "cc_tv"),
        ),
    ),
)

/** Twitch's full-screen insets listener: it pads its view by the bars, with or without the camera cutout. */
val fullScreenInsets = Target(
    "playback.full_screen_insets",
    Fingerprint(
        name = "onApplyWindowInsets",
        custom = { method, _ ->
            val literals = method.implementation?.instructions?.mapNotNull { (it as? WideLiteralInstruction)?.wideLiteral }.orEmpty()
            0x28fL in literals && 0x20fL in literals
        },
    ),
)

/** The video overlay's touch on rewind and fast forward: it boxes the seconds of each jump (-10 for a rewind). */
val videoSeekTouch = Target(
    "playback.video_seek_touch",
    Fingerprint(
        name = "onTouch",
        returnType = "Z",
        parameters = listOf("Landroid/view/View;", "Landroid/view/MotionEvent;"),
        custom = { method, _ ->
            method.implementation?.instructions?.any { (it as? WideLiteralInstruction)?.wideLiteral == -10L } == true
        },
    ),
)

/**
 * The media session's fast forward, which seeks by 30000 milliseconds from the FORWARD_BUTTON: one lambda holding the
 * rewind (-10000) too on 32.2.0, a method of its own beside the rewind's on 32.1.0.
 */
val mediaSessionSeek = Target(
    "playback.media_session_seek",
    Fingerprint(
        custom = { method, _ ->
            val code = method.implementation?.instructions?.toList().orEmpty()
            code.any { (it as? WideLiteralInstruction)?.wideLiteral == 30_000L } &&
                code.any { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == "FORWARD_BUTTON" }
        },
    ),
)

/** The video player's presenter (VodPlayerPresenter in Twitch's own messages): one of its methods says so. */
val vodPresenter = Target(
    "playback.vod_presenter",
    Fingerprint(filters = listOf(string("Should not be called from VodPlayerPresenter"))),
)

/** The clips feed's (⋮) menu: its view, built from its layout and bound to its presenter. R8 keeps the fragment's name. */
val clipFeedMenu = Target(
    "playback.clip_feed_menu",
    Fingerprint(
        definingClass = "Ltv/twitch/android/feature/discovery/feed/overflow/DiscoveryFeedOverflowMenuFragment;",
        name = "onCreateView",
        returnType = "Landroid/view/View;",
    ),
)

/** Home's pages and the places they show. R8 keeps these names: the pages are Parcelable models. */
internal const val FEED_PAGE = "Ltv/twitch/android/models/feed/DiscoveryFeedPage;"
internal const val FEED_LOCATION_PAGE = "Ltv/twitch/android/models/feed/DiscoveryFeedPage\$FeedLocationPage;"
private const val FOLLOWING_PAGE = "Ltv/twitch/android/models/feed/DiscoveryFeedPage\$FollowingPage;"
private const val LIVE_LOCATION = "Ltv/twitch/android/models/feed/FeedLocation\$Live;"
private const val CLIPS_LOCATION = "Ltv/twitch/android/models/feed/FeedLocation\$Clips;"

/** Whether [method] reads the static field `INSTANCE` of [type], how Kotlin objects such as Home's pages are reached. */
private fun readsInstance(method: Method, type: String) =
    method.implementation?.instructions?.any {
        it.opcode == Opcode.SGET_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).let { f -> f.definingClass == type && f.name == "INSTANCE" }
    } == true

/**
 * Home's tabs when you are signed in, (whether Turbo may have its page) to the pages in order: Following,
 * Live, Clips. The tabs and their pager both take this list.
 */
val signedInHomeTabs = Target(
    "core.signed_in_home_tabs",
    Fingerprint(
        returnType = "Ljava/util/List;",
        parameters = listOf("Z"),
        custom = { method, _ ->
            readsInstance(method, FOLLOWING_PAGE) && readsInstance(method, LIVE_LOCATION) && readsInstance(method, CLIPS_LOCATION)
        },
    ),
)

/** Home's tabs when you are signed out: Live and Clips, the same list with no Following page. */
val signedOutHomeTabs = Target(
    "core.signed_out_home_tabs",
    Fingerprint(
        returnType = "Ljava/util/List;",
        parameters = listOf("Z"),
        custom = { method, _ ->
            !readsInstance(method, FOLLOWING_PAGE) && readsInstance(method, LIVE_LOCATION) && readsInstance(method, CLIPS_LOCATION)
        },
    ),
)

/** The page Home opens on: the one its arguments name, or Live when they name none. */
val homeOpeningPage = Target(
    "core.home_opening_page",
    Fingerprint(returnType = FEED_PAGE, filters = listOf(string("DiscoveryFeedPage argument not supported for fragment "))),
)

/** Home's injection, which reads from its arguments whether to show the Stories row. R8 keeps Hilt's class names. */
val homeStoriesFlag = Target(
    "interface.home_stories_flag",
    Fingerprint(
        definingClass = "Ltv/twitch/android/feature/discovery/feed/tab/Hilt_DiscoveryFeedHomeFragment;",
        name = "inject",
        filters = listOf(string("ShowStoriesShelf")),
    ),
)

/**
 * The sections of Home's Following page that ViolaTV can hide, each found by its toString. Each answers
 * "am I empty?" with its one ()Z method, and the page leaves out a section that is.
 */
val followingResumeWatching = Target("interface.following_resume_watching", Fingerprint(name = "toString", filters = listOf(string("ResumeWatching(vods="))))
val followingRecommended = Target("interface.following_recommended", Fingerprint(name = "toString", filters = listOf(string("RecommendedLiveChannels(recs="))))
val followingOffline = Target("interface.following_offline", Fingerprint(name = "toString", filters = listOf(string("OfflineChannels(channels="))))

/** The toString of a feed item's stream recap, whose one maker reads it from the feed's answer. */
val feedRecap = Target("interface.feed_recap", Fingerprint(name = "toString", filters = listOf(string("OnFeedRecap(id="))))

/** Where Home's Live feed puts its recaps shelf in front of the feed's items. R8 keeps the item's name. */
val homeRecapsShelf = Target(
    "interface.home_recaps_shelf",
    Fingerprint(
        returnType = "Ltv/twitch/android/core/mvp/presenter/StateAndAction;",
        custom = { method, _ ->
            method.implementation?.instructions?.any {
                it.opcode == Opcode.NEW_INSTANCE &&
                    ((it as ReferenceInstruction).reference as TypeReference).type ==
                    "Ltv/twitch/android/shared/viewer/pub/FeedItem\$StreamRecapsShelfItem;"
            } == true
        },
    ),
)

/** The drawing of a channel page's shelves, among them the recaps shelf under its key. */
val channelRecapsShelf = Target("interface.channel_recaps_shelf", Fingerprint(name = "invoke", filters = listOf(string("streamRecapsShelfKey"))))

/**
 * React Native's handling of an HTTP response: a body that a response handler (the blob module's, for
 * JavaScript's fetch) asks for is read whole and handed to it. React Native keeps the module's names.
 */
val reactNativeResponse = Target(
    "interface.react_native_response",
    Fingerprint(
        name = "onResponse",
        returnType = "V",
        filters = listOf(methodCall(definingClass = "Lcom/facebook/react/modules/network/NetworkingModule;", name = "access\$getResponseHandlers\$p")),
    ),
)

private const val FEED_PRELOAD_HOLDER = "Ltv/twitch/android/feature/discovery/feed/rn/feed/TwitchRNFeedPreloadHolder;"

/**
 * The React Native feed's first page, fetched ahead by the app, as the feed takes it when it is made and the page is
 * ready. Twitch's own class, which R8 keeps by name as its preload holder.
 */
val feedPreload = Target(
    "interface.feed_preload",
    Fingerprint(definingClass = FEED_PRELOAD_HOLDER, name = "consumeIfReady", returnType = "Ljava/lang/String;", parameters = listOf()),
)

/**
 * The same page, as the feed waits for it when it was made before the page came: a suspending function (its one
 * parameter is the continuation), which returns the page, or the marker of suspending and later the page.
 */
val feedPreloadAwait = Target(
    "interface.feed_preload_await",
    Fingerprint(
        definingClass = FEED_PRELOAD_HOLDER,
        name = "awaitPreload",
        returnType = "Ljava/lang/Object;",
        custom = { method, _ -> method.parameterTypes.size == 1 },
    ),
)

/**
 * The one read of Twitch's Video Autoplay setting (the preference autoplay_enabled), which
 * returns the setting's enum: what its settings screen shows, and where the enum and the function that makes it
 * from the saved text are found.
 */
val autoplaySetting = Target(
    "playback.autoplay_setting",
    Fingerprint(
        parameters = listOf(),
        filters = listOf(string("autoplay_enabled")),
        custom = { method, _ -> method.returnType.startsWith("L") && method.returnType != "Ljava/lang/String;" },
    ),
)

/** React Native's feed settings module: React Native looks its methods up by name, so R8 keeps them. */
private const val FEED_SETTINGS_MODULE = "Ltv/twitch/android/feature/discovery/feed/rn/bridge/TwitchRNFeedSettingsModule;"

/**
 * What the React Native feed asks the app, synchronously, before playing a preview by itself: whether autoplay is
 * off, the opposite of the one function that decides it from the Video Autoplay setting and Wi-Fi.
 */
val disableAutoplay = Target(
    "playback.disable_autoplay",
    Fingerprint(definingClass = FEED_SETTINGS_MODULE, name = "getDisableAutoplay", returnType = "Z", parameters = listOf()),
)

/** What the React Native clips feed asks the app before moving on to the next clip: its saved Auto-Advance. */
val clipAutoAdvance = Target(
    "playback.clip_auto_advance",
    Fingerprint(definingClass = FEED_SETTINGS_MODULE, name = "getClipAutoAdvanceEnabled", returnType = "Z", parameters = listOf()),
)

/**
 * Whether the React Native clips feed has its newer clip options (an experiment): without them it moves on to
 * the next clip whatever Auto-Advance says, and its clip menu has no Auto-Advance switch.
 */
val clipOptions = Target(
    "playback.clip_options",
    Fingerprint(definingClass = FEED_SETTINGS_MODULE, name = "getClipOptionEnhancementsEnabled", returnType = "Z", parameters = listOf()),
)

/**
 * The Android home's feed, as it starts: it moves on to the next clip only when the saved Auto-Advance (true while
 * never set) says yes. The one method outside React Native's feed that reads it, besides the store's listener.
 */
val nativeClipAutoAdvance = Target(
    "playback.native_clip_auto_advance",
    Fingerprint(
        returnType = "V",
        filters = listOf(string("clips_feed_auto_advance_enabled")),
        custom = { method, _ -> method.parameterTypes.size == 1 && !method.definingClass.startsWith("Ltv/twitch/android/feature/discovery/feed/rn/") },
    ),
)

/** A channel page's tab titles: the one (position) to String method that names the Clips tab's screen. */
val channelTabNames = Target(
    "interface.channel_tab_names",
    Fingerprint(returnType = "Ljava/lang/String;", parameters = listOf("I"), filters = listOf(string("profile_clips"), string("profile_home"))),
)

/** The theatre screen's shrink to the mini player, which other screens ask for (a link opened over the player). R8 keeps both names. */
val theatreShrink = Target(
    "fix.theatre_shrink",
    Fingerprint(definingClass = "Ltv/twitch/android/feature/theatre/TheatreModeFragment;", name = "shrinkPlayer", returnType = "Z", parameters = listOf()),
)

/**
 * The player screen's shrink to the mini player: (source) -> whether it shrank. It reports how it was asked, with the
 * names "dismiss_gesture" and "back_press" that only it holds.
 */
val playerShrink = Target(
    "playback.player_shrink",
    Fingerprint(
        returnType = "Z",
        filters = listOf(string("dismiss_gesture")),
        custom = { method, _ ->
            method.parameterTypes.size == 1 && !AccessFlags.STATIC.isSet(method.accessFlags) && method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "back_press"
            } == true
        },
    ),
)

/** The theatre's picture in picture listener: it tells the player when picture in picture starts or ends. */
val theatrePictureInPicture = Target(
    "fix.theatre_picture_in_picture",
    Fingerprint(
        name = "accept",
        custom = { method, _ ->
            method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { r ->
                    r.name == "onPictureInPictureModeChanged" && r.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                        !r.definingClass.startsWith("Landroidx/")
                } == true
            } == true
        },
    ),
)

/** Expo's haptics: V1's single void method calling createWaveform (through 32.2.0), or V2's HapticsModule.notificationAsync (32.3.0+). */
val expoHapticsPlay = Target(
    "interface.expo_haptics_play",
    Fingerprint(
        custom = { method, classDef ->
            val v1 = method.returnType == "V" && method.parameterTypes.size == 1 &&
                method.parameterTypes[0].startsWith("L") &&
                method.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { r ->
                        r.definingClass == "Landroid/os/VibrationEffect;" && r.name == "createWaveform" &&
                            r.parameterTypes == listOf("[J", "[I", "I")
                    } == true
                } == true
            val v2 = classDef.type == "Lexpo/modules/haptics/HapticsModule;" &&
                method.name == "notificationAsync" && method.returnType == "Ljava/lang/Object;" &&
                method.parameterTypes.size == 2
            v1 || v2
        },
    ),
)

/** Expo's haptics' table of notice types (success, warning, error): the method that looks a type up, by its error. */
val expoHapticsNotices = Target(
    "interface.expo_haptics_notices",
    Fingerprint(returnType = "L", parameters = listOf("Ljava/lang/String;"), filters = listOf(string("'type' must be one of ['success', 'warning', 'error']. Obtained '"))),
)

/** React Native's Vibration module, whose names React Native keeps: one vibration of a length, and one of a pattern. */
private const val RN_VIBRATION = "Lcom/facebook/react/modules/vibration/VibrationModule;"
val reactNativeVibrate = Target(
    "interface.react_native_vibrate",
    Fingerprint(definingClass = RN_VIBRATION, name = "vibrate", returnType = "V", parameters = listOf("D")),
)
val reactNativeVibratePattern = Target(
    "interface.react_native_vibrate_pattern",
    Fingerprint(definingClass = RN_VIBRATION, name = "vibrateByPattern", returnType = "V", parameters = listOf("Lcom/facebook/react/bridge/ReadableArray;", "D")),
)

/**
 * React Native's style applicator, whose names React Native keeps: how it sets the background colour of a view it draws
 * (reading its Integer twice: whether there is one, and which), and the colour of one of its borders.
 */
private const val RN_STYLES = "Lcom/facebook/react/uimanager/BackgroundStyleApplicator;"
val reactNativeBackgroundColor = Target(
    "appearance.react_native_background",
    Fingerprint(definingClass = RN_STYLES, name = "setBackgroundColor", returnType = "V", parameters = listOf("Landroid/view/View;", "Ljava/lang/Integer;")),
)
val reactNativeBorderColor = Target(
    "appearance.react_native_border",
    Fingerprint(
        definingClass = RN_STYLES,
        name = "setBorderColor",
        returnType = "V",
        parameters = listOf("Landroid/view/View;", "Lcom/facebook/react/uimanager/style/LogicalEdge;", "Ljava/lang/Integer;"),
    ),
)

/** The colour spans React Native's text is drawn with: the text's own colour and its highlight. */
private const val RN_TEXT_COLOR = "Lcom/facebook/react/views/text/internal/span/ReactForegroundColorSpan;"
private const val RN_TEXT_HIGHLIGHT = "Lcom/facebook/react/views/text/internal/span/ReactBackgroundColorSpan;"

/** Whether [instruction] makes a new [type]. */
private fun makes(instruction: Instruction, type: String) =
    instruction.opcode == Opcode.NEW_INSTANCE && ((instruction as ReferenceInstruction).reference as TypeReference).type == type

/**
 * React Native's text layout (its class renamed): the static method that builds a text's Spannable from its fragments,
 * the one that makes both colour spans.
 */
val reactNativeTextSpans = Target(
    "appearance.react_native_text_spans",
    Fingerprint(
        returnType = "Landroid/text/Spannable;",
        custom = { method, _ ->
            val instructions = method.implementation?.instructions ?: emptyList()
            AccessFlags.STATIC.isSet(method.accessFlags) &&
                instructions.any { makes(it, RN_TEXT_COLOR) } && instructions.any { makes(it, RN_TEXT_HIGHLIGHT) }
        },
    ),
)

const val INTEGER_VALUE = "Ljava/lang/Integer;->intValue()I"
private const val NUMBER_VALUE = "Ljava/lang/Number;->intValue()I"

/**
 * How React Native's text layout reads its colours: Number's intValue() or Integer's, the one kind it calls, as many
 * times as it makes a colour span (each colour is read just before its span is made). Throws otherwise, as a read of
 * some other number would then take Nocturne's colours too.
 */
fun BytecodePatchContext.reactNativeTextColorRead(): String {
    val instructions = find(reactNativeTextSpans).originalMethod.implementation!!.instructions
    val calls = instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
    val reads = calls.filter { it.name == "intValue" && it.parameterTypes.isEmpty() && it.returnType == "I" }.map { "${it.definingClass}->intValue()I" }
    val spans = instructions.count { instruction ->
        instruction.opcode == Opcode.INVOKE_DIRECT && ((instruction as ReferenceInstruction).reference as MethodReference).let {
            it.name == "<init>" && it.definingClass in setOf(RN_TEXT_COLOR, RN_TEXT_HIGHLIGHT)
        }
    }
    val kinds = reads.distinct()
    if (kinds.size != 1 || kinds.single() !in setOf(NUMBER_VALUE, INTEGER_VALUE) || reads.size != spans) {
        throw PatchException("React Native's text layout reads ${reads.size} numbers ($kinds) for $spans colour spans")
    }
    return kinds.single()
}

/** 1 when the text layout reads its colours as the patch wants. */
val reactNativeTextColorSearch = Search("appearance.react_native_text_colors") { reactNativeTextColorRead(); 1 }

/** Every search, so fpscan measures them with the targets. */
val allSearches: List<Search> = listOf(adRequestSearch, livePresenterSearch, calloutQueueing, celebrationQueueing, liveRepeatsSearch, engageAvailabilitySearch, chatNameColor, composePaletteSearch,
    reactNativeTextColorSearch)

/** Every target, so fpscan can measure them all. A target missing here is never measured. */
val allTargets: List<Target> = listOf(applicationCreate, firebaseInstallationsConnection, accountSettingsSection, theatreRoute,
    startScreenCreate, startScreenRoute, recentSearches, vodShareText, reactNativeShare, backgroundAudioSetting, reactNativeRequest,
    retrofitCreateCall, spadeEvent, branchPreference, branchTrackingSwitch,
    crashlyticsCollection, anrWatchdog, comscoreStart, comscoreSetup, experimentPolling, reactNativeBundleFile, reactNativeBundleUpdate, sprigEvent, nielsenPing, recommendationDispatch, playUpdateInfo, pointsUpdate,
    savedQuality, savedQualityState, qualityByName, playerMetadata,
    streamStats, streamButtons, chatHeaderButtons, turboStartRoute, turboSignupOffer, streamSponsored, videoSponsored, turboRow, webPageSslError, destinationRoute, mainScreenForm, chatList, liveChatMessage, chatRow, chatUser,
    loggedInUser, chatActiveUser, liveChatView, chatSend, chatInputHide, chatInputRow, replayComment, replayMessage, replayCommenter, replayRowHolder, dropsNotice, replayChannel, chatHeaderView, clientAdCheck, playerCues, adBar, adPlaying, adRequestInfo, adNotice, compactCount, matureWarningSeen, contentLabel, matureContentState, streamDestination, chatLineBuilder, composeTheme, chatImageSize, emoteToken, addHighlight, hypeTrainKind, chatHeaderEligibility, replyHeader, privateCallout, privateCalloutReceived, delayedCelebration, celebrationReceived, userDataConsent, consentOptions, bannerCountdown, deletedLine, chatModeration, chatSpanGroup, badgeModel, badgeKey, chatJoin, chatMessagesEvent, chatConnectionMessage, chatServerLine, chatChannelProperties, chatChannelInfo, chatMessageInfo, chatHistory, chatHistoryAndLive, videoDebugPanel, playerPresenter, playerSettingsSheet, videoLongPress, playerDisplayType, playerVideoView, fullScreenInsets, videoSeekTouch, mediaSessionSeek, vodPresenter, clipFeedMenu, signedInHomeTabs, signedOutHomeTabs, homeOpeningPage, homeStoriesFlag, followingResumeWatching, followingRecommended, followingOffline, feedRecap, homeRecapsShelf, channelRecapsShelf, reactNativeResponse, feedPreload, feedPreloadAwait, autoplaySetting, disableAutoplay, clipAutoAdvance, clipOptions, nativeClipAutoAdvance, channelTabNames, theatreShrink, playerShrink, theatrePictureInPicture, pickerCell, pickerSet, pickerNamedHeader, pickerUnlocked, emoteInput, ownedEmote, emoteTapped, pickerView, emoteSuggestions, suggestionRow, expoHapticsPlay, expoHapticsNotices, reactNativeVibrate, reactNativeVibratePattern,
    reactNativeBackgroundColor, reactNativeBorderColor, reactNativeTextSpans, mediaNotificationBanner, mediaNotificationCard) + shareableLinks + comscoreForegroundCalls
