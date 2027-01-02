package app.kidsfilter.patches.allowlist

import app.kidsfilter.patches.shared.Constants.EXTENSION_PACKAGE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/KidsFilter;"

// Obfuscated class names in comments are orientation only (YouTube Kids 11.46.543).

// region Playback

/**
 * Player request builder (rri.e). Builds the /player request; p1 = videoId.
 * Unique by its 15-parameter shape.
 */
internal object PlayerRequestBuilderFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf(
        "Ljava/lang/String;", "[B", "Ljava/lang/String;", "Ljava/lang/String;",
        "I", "Z", "I", "L", "Ljava/util/Set;", "Ljava/lang/String;", "Ljava/lang/String;",
        "L", "Z", "Z", "Lj\$/time/Duration;",
    ),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/Set;", name = "iterator"),
    ),
)

/**
 * Network player response callback (rro.j): receives the PlayerResponse proto of every fetched
 * video, wraps it in the player's model and hands it on.
 */
internal object PlayerResponseCallbackFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.SYNTHETIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(definingClass = "Lj\$/time/Instant;", name = "now"),
        methodCall(definingClass = "Ljava/lang/Long;", name = "valueOf"),
        methodCall(definingClass = "Ljava/util/Set;", name = "iterator"),
    ),
)

/**
 * Watch-screen channel binding (kga.b). Not hooked (it never runs on the current watch page);
 * only used to resolve the VideoDetails field of the player response.
 */
internal object WatchChannelBindFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "parent_curation_channel_button_text"),
        methodCall(
            definingClass = "Lcom/google/android/apps/youtube/kids/ui/ParentCurationButton;",
            name = "setVisibility",
        ),
        methodCall(
            definingClass = "Lcom/google/android/libraries/youtube/common/ui/TouchImageView;",
            name = "setVisibility",
        ),
    ),
)

// endregion

// region Feeds

/**
 * RecyclerTileAdapter.getItemViewType (ged.b). Class anchor.
 */
internal object RecyclerTileAdapterFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("I"),
    filters = listOf(string("RecyclerTileAdapter.getItemViewType(): unexpected item renderer.")),
)

/**
 * RecyclerTileAdapter supported-item check (ged.s(Object)Z).
 */
internal object RecyclerTileAdapterIsSupportedItemFingerprint : Fingerprint(
    classFingerprint = RecyclerTileAdapterFingerprint,
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(opcode(Opcode.INSTANCE_OF, InstructionLocation.MatchFirst())),
)

/**
 * Shared section-list controller bulk insert (szp.e(Collection)V).
 */
internal object SectionControllerAddAllFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PROTECTED, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/util/Collection;"),
    filters = listOf(
        literal(0x2ba2292L), // 45752978 feature-flag id
        methodCall(
            name = "addAll",
            parameters = listOf("I", "Ljava/util/Collection;"),
            returnType = "Z",
        ),
    ),
)

/**
 * Shared section-list controller single insert (szp.d(Object, int)V).
 */
internal object SectionControllerAddFingerprint : Fingerprint(
    classFingerprint = SectionControllerAddAllFingerprint,
    accessFlags = listOf(AccessFlags.PROTECTED, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;", "I"),
    filters = listOf(
        methodCall(
            name = "add",
            parameters = listOf("I", "Ljava/lang/Object;"),
            returnType = "V",
        ),
    ),
)

/**
 * Continuation (next page) request in the section list controller's base class (szn.J).
 */
internal object SectionControllerContinuationFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Class;", name = "getSimpleName"),
        methodCall(definingClass = "Ljava/lang/System;", name = "arraycopy"),
        methodCall(definingClass = "Lj\$/util/concurrent/ConcurrentHashMap;", name = "clear"),
    ),
)

/**
 * [SectionControllerContinuationFingerprint] since 11.50.541 (thw.M): pending requests are no
 * longer dropped with ConcurrentHashMap.clear(), the new one is only added with put().
 * Callers must check that it is declared in the section list controller's base class.
 */
internal object SectionControllerContinuationPutFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Class;", name = "getSimpleName"),
        methodCall(definingClass = "Ljava/lang/System;", name = "arraycopy"),
        methodCall(definingClass = "Lj\$/util/concurrent/ConcurrentHashMap;", name = "put"),
    ),
)

/**
 * Video tile presenter bind (fyy.d(sxm, Object)). Its first check-cast is the video tile
 * renderer proto class, which the extension needs to recognize video items.
 */
internal object VideoTilePresenterBindFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/Object;"),
    filters = listOf(
        string("watched_videos_cache_preferences"),
        resourceLiteral(ResourceType.STRING, "parent_curation_video_button_text"),
    ),
)

/**
 * Channel tile presenter bind (fyr.d(sxm, Object)). Its first check-cast is the channel tile
 * renderer proto class.
 */
internal object ChannelTilePresenterBindFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/Object;"),
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "parent_curation_channel_button_text"),
    ),
)

// endregion

// region UI

/**
 * Watch-view curation binder constructor (kga.<init>(..., View)).
 */
internal object WatchCurationBinderCtorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("L", "L", "L", "L", "L", "L", "Landroid/view/View;"),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "player_overflow_button"),
        resourceLiteral(ResourceType.ID, "video_parent_curation_button"),
        resourceLiteral(ResourceType.ID, "parent_curation_header_button"),
    ),
)

/**
 * C4 (channel page) header presenter constructor (fyp.<init>).
 */
internal object C4HeaderPresenterCtorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(
        resourceLiteral(ResourceType.LAYOUT, "c4_tabbed_header_item"),
        resourceLiteral(ResourceType.ID, "parent_curation_header_button"),
    ),
)

/**
 * C4 header bind (fyp.g(wxt)V).
 */
internal object C4HeaderBindFingerprint : Fingerprint(
    classFingerprint = C4HeaderPresenterCtorFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "parent_curation_channel_button_text"),
    ),
)

/**
 * Parent settings fragment onPreferenceTreeClick (fvx.o(Preference)Z).
 */
internal object ParentSettingsClickFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Landroidx/preference/Preference;"),
    filters = listOf(
        string("search_mode_summary"),
        string("delete_passcode"),
        string("clear_blocklist"),
    ),
)

/**
 * Parent settings fragment create (fvx.ae(Bundle)V), sets the preference screen.
 */
internal object ParentSettingsCreateFingerprint : Fingerprint(
    classFingerprint = ParentSettingsClickFingerprint,
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("kids_non_flow_reauth_success"),
        string("account_info"),
    ),
)

/**
 * [ParentSettingsCreateFingerprint] since 11.50.541 (fye.p()V): the screen is set in
 * PreferenceFragmentCompat.onCreatePreferences, whose unused parameters were removed. It is
 * called once, at the end of the fragment's onCreate.
 */
internal object ParentSettingsCreatePreferencesFingerprint : Fingerprint(
    classFingerprint = ParentSettingsClickFingerprint,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("kids_non_flow_reauth_success"),
        string("account_info"),
    ),
)

/**
 * androidx PreferenceGroup.addPreference (obfuscated name, readable class).
 */
internal object PreferenceGroupAddFingerprint : Fingerprint(
    definingClass = "Landroidx/preference/PreferenceGroup;",
    returnType = "V",
    parameters = listOf("Landroidx/preference/Preference;"),
    filters = listOf(string("Found duplicated key: \"")),
)

/**
 * androidx Preference.toString: first CharSequence field read is the title.
 */
internal object PreferenceToStringFingerprint : Fingerprint(
    definingClass = "Landroidx/preference/Preference;",
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

/**
 * androidx Preference.setSummary(CharSequence) (obfuscated name, readable class and string).
 */
internal object PreferenceSetSummaryFingerprint : Fingerprint(
    definingClass = "Landroidx/preference/Preference;",
    returnType = "V",
    parameters = listOf("Ljava/lang/CharSequence;"),
    filters = listOf(string("Preference already has a SummaryProvider set.")),
)

/**
 * MainActivity.onCreate (readable).
 */
internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/kids/main/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

// endregion

// region Extension

internal object ExtensionVideoTileClassFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "videoTileRendererClass",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

internal object ExtensionChannelTileClassFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "channelTileRendererClass",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

internal object ExtensionSettingsMembersFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "settingsMembers",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

// endregion

// region Play services

/**
 * BaseGmsClient.getRemoteService (hjz.x(Lhld;Ljava/util/Set;)V): calls
 * IGmsServiceBroker.getService and handles its failures. Log strings are kept by the library.
 */
internal object GmsClientGetServiceFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "Ljava/util/Set;"),
    filters = listOf(
        string("com.google.android.gms.common.internal.IGmsServiceBroker"),
        string("mServiceBroker is null, client disconnected"),
        string("IGmsServiceBroker.getService failed"),
    ),
)

// endregion

/** Browse request logging its fields (nut). Anchors the request class and its browseId field. */
internal object BrowseRequestFingerprint : Fingerprint(
    filters = listOf(string("browseId"), string("language")),
    custom = { method, _ -> method.parameterTypes.isEmpty() },
)

/** Stub in the extension that receives the browse service member names. */
internal object ExtensionBrowseMembersFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "browseMembers",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

/** Stub in the extension that receives the list controller's bulk insert method. */
internal object ExtensionListAddAllFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "listAddAllMethod",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

/** Stub in the extension that receives the playback start descriptor field names. */
internal object ExtensionDescriptorMembersFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "descriptorMembers",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)
