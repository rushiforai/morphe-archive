package io.github.sabopura.violatv.targets

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.Method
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
 * The main screen's choice of its form (an enum: tabs, Family Center, or the login wall): signed out, it
 * shows the login wall unless the destination is Family Center.
 */
val mainScreenForm = Target(
    "interface.main_screen_form",
    Fingerprint(parameters = listOf("Landroid/content/Intent;"), filters = listOf(string("destinationOrdinal"), string("navigation_controller"))),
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

/**
 * The lambda of the channel's Drops notice: one case takes a claimable Drop and shows the notice as
 * claimable, another takes the notice's taps and claims the Drop by its instance ID.
 */
val dropsNotice = Target(
    "rewards.drops_notice",
    Fingerprint(
        name = "invoke",
        returnType = "Ljava/lang/Object;",
        parameters = listOf("Ljava/lang/Object;"),
        custom = { method, _ ->
            val calls = method.implementation?.instructions?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }.orEmpty()
            calls.any { it.definingClass == DROPS_CLAIM && it.name == "getDropInstanceId" } && calls.any { it.name == "u2" }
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

/** The channel's leaderboard settings: its toString. */
val leaderboardSettings = Target(
    "chat.leaderboard_settings",
    Fingerprint(name = "toString", returnType = "Ljava/lang/String;", parameters = listOf(), filters = listOf(string("ChannelLeaderboardSettings(defaultLeaderboard="))),
)

/** The extensions' icons above the chat: a method that inflates the single icon's layout. */
val extensionIcons = Target(
    "chat.extension_icons",
    Fingerprint(filters = listOf(resourceLiteral(ResourceType.LAYOUT, "extension_entry_point_single_icon"))),
)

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

/** The player settings sheet (the gear's): its constructor, which finds the Background audio and Picture in picture rows. */
val playerSettingsSheet = Target(
    "playback.player_settings_sheet",
    Fingerprint(
        name = "<init>",
        filters = listOf(resourceLiteral(ResourceType.ID, "background_audio_text"), resourceLiteral(ResourceType.ID, "pip_wrapper")),
    ),
)

/** The video's gesture listener: its long press, which reads where the finger is. */
val videoLongPress = Target(
    "playback.video_long_press",
    Fingerprint(
        name = "onLongPress",
        returnType = "V",
        parameters = listOf("Landroid/view/MotionEvent;"),
        custom = { method, classDef ->
            classDef.superclass == "Landroid/view/GestureDetector\$SimpleOnGestureListener;" && method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { r ->
                    r.definingClass == "Landroid/view/MotionEvent;" && r.name == "getX" && r.parameterTypes.isEmpty()
                } == true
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

/** The media session's actions: rewind and fast forward seek by -10000 and 30000 milliseconds. */
val mediaSessionSeek = Target(
    "playback.media_session_seek",
    Fingerprint(
        name = "invoke",
        custom = { method, _ ->
            val literals = method.implementation?.instructions?.mapNotNull { (it as? WideLiteralInstruction)?.wideLiteral }.orEmpty()
            30_000L in literals && -10_000L in literals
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

/** Every target, so fpscan can measure them all. A target missing here is never measured. */
val allTargets: List<Target> = listOf(applicationCreate, firebaseInstallationsConnection, accountSettingsSection, theatreRoute,
    startScreenCreate, startScreenRoute, recentSearches, vodShareText, reactNativeShare, backgroundAudioSetting, reactNativeRequest,
    retrofitCreateCall, spadeEvent, branchPreference, branchTrackingSwitch,
    crashlyticsCollection, recommendationDispatch, playUpdateInfo, pointsUpdate,
    savedQuality, savedQualityState, qualityByName, playerMetadata,
    streamStats, streamButtons, chatHeaderButtons, turboStartRoute, turboRow, webPageSslError, destinationRoute, mainScreenForm, chatList, liveChatMessage, chatRow, chatUser,
    replayComment, replayMessage, replayCommenter, replayRowHolder, dropsNotice, replayChannel, chatHeaderView, clientAdCheck, playerCues, adBar, adPlaying, compactCount, matureWarningSeen, contentLabel, matureContentState, streamDestination, chatLineBuilder, emoteToken, addHighlight, hypeTrainKind, leaderboardSettings, extensionIcons, userDataConsent, consentOptions, bannerCountdown, deletedLine, chatModeration, chatSpanGroup, badgeModel, badgeKey, videoDebugPanel, playerPresenter, playerSettingsSheet, videoLongPress, playerDisplayType, playerVideoView, fullScreenInsets, videoSeekTouch, mediaSessionSeek, vodPresenter, clipFeedMenu, signedInHomeTabs, signedOutHomeTabs, homeOpeningPage, homeStoriesFlag, followingResumeWatching, followingRecommended, followingOffline, feedRecap, homeRecapsShelf, channelRecapsShelf, reactNativeResponse, channelTabNames, theatreShrink, theatrePictureInPicture, pickerCell, pickerSet, pickerNamedHeader, pickerUnlocked, emoteInput, ownedEmote, emoteTapped, pickerView, emoteSuggestions, suggestionRow) + shareableLinks
