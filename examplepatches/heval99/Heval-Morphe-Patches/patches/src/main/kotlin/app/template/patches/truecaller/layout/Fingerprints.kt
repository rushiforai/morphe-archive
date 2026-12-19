package app.template.patches.truecaller.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val BOTTOM_BAR_BUTTON_TYPE = "Lcom/truecaller/bottombar/BottomBarButtonType;"
internal const val BOTTOM_BAR_VIEW = "Lcom/truecaller/bottombar/BottomBarView;"
internal const val RECYCLER_VIEW = "Landroidx/recyclerview/widget/RecyclerView;"

// Feature toggles are read as isEnabled("<key>", default state) in small R8-renamed getters. The
// keys are exact-matched: both are prefixes of other toggles ("featureCallAssistantNumberSync",
// "featureScamFeedBottomTab", ...), which a plain `strings` match would also accept.

// Master switch of the Call Assistant: about 30 call sites check it, among them the Assistant
// tab, its deep links, FCM message handling and the assistant auth token worker.
internal object CallAssistantFeatureFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(string("featureCallAssistant")),
)

// Master switch of the Scam Feed: the bottom tab, the drawer menu entry, its deep link, the
// call-history hook and the Scam Feed notification worker all check it first.
internal object ScamFeedFeatureFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(string("featureScamFeed")),
)

// The per-context referral gate (xrz.n(String)Z in 26.43.5): every referral entry point (drawer,
// bottom bar, promo popup, search screen promo, deep link, Premium tab) asks it with its context
// key. "featureReferralNavigationDrawer" goes to the toggle resolver as "featureReferralNavDrawer",
// "featureGoPro" answers false, two keys answer true, and the rest are read from SharedPreferences
// that a server map writes, so toggle overrides cannot reach them.
internal object ReferralContextGateFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        string("featureReferralNavigationDrawer"),
        string("featureGoPro"),
        methodCall(definingClass = "Landroid/content/SharedPreferences;", name = "getBoolean"),
    ),
)

// The Search history card pickers on FeedbackItemView.DisplaySource (kept, non-obfuscated names):
// "Share Truecaller with your friends" (shouldShowShare) and the invite card (shouldShowInviteFriends).
// Plain public enum methods reading SharedPreferences; the enum constants have no bodies of their own.
internal object FeedbackShareCardFingerprint : Fingerprint(
    definingClass = "Lcom/truecaller/ui/components/FeedbackItemView${'$'}DisplaySource;",
    name = "shouldShowShare",
    returnType = "Z",
    parameters = listOf(),
)

internal object FeedbackInviteCardFingerprint : Fingerprint(
    definingClass = "Lcom/truecaller/ui/components/FeedbackItemView${'$'}DisplaySource;",
    name = "shouldShowInviteFriends",
    returnType = "Z",
    parameters = listOf(),
)

// The survey eligibility check (hh40.N in 26.44.6, g740.O in 26.45.5, a member of the surveys
// repository): true when the survey's frequency and the per-number cooldown have both passed. The
// first parameter (the R8-named last-shown state) is matched by position only; the other two are kept
// types. The survey start (sj50.e / du50.e) and the "has a survey for this context" check
// (hh40.a0 / g740.e0, used by the details view, block and after-call hosts) both call it.
internal object SurveyEligibilityFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(
        "L",
        "Lcom/truecaller/contact/entity/model/ContactSurveyEntity;",
        "Lcom/truecaller/surveys/data/domain/SurveyConfig;",
    ),
    custom = { method, _ -> method.implementation != null },
)

internal const val HISTORY_EVENT = "Lcom/truecaller/data/entity/HistoryEvent;"
internal const val CONTACT = "Lcom/truecaller/data/entity/Contact;"
private const val FULLSCREEN_ACS_CONFIG_TYPE = "Lcom/truecaller/incallui/utils/FullscreenAcsConfig;"
private const val FACS_BEHAVIOR_TYPE = "Lcom/truecaller/acs/util/FacsBehavior;"

// toString() of HistoryEvent (kept class name, R8-renamed fields): the labels name the normalizedNumber
// and rawNumber fields.
internal object HistoryEventToStringFingerprint : Fingerprint(
    definingClass = HISTORY_EVENT,
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("HistoryEvent:{id=", StringComparisonType.STARTS_WITH)),
)

// The caller-ID rules (kl.b in 26.45.5) that decide whether the after-call screen shows when
// Truecaller is not the default dialer. A phonebook contact is Contact.k0() (R8 name); the method is
// found by its log text for the phonebook rule and its shape.
internal object AcsRulesFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(HISTORY_EVENT, "Lcom/truecaller/blocking/api/model/FilterMatch;", "Z", "Z"),
    filters = listOf(
        string("ACS for phonebook contacts is disabled or ACS for all incoming", StringComparisonType.STARTS_WITH),
    ),
)

// The full-screen after-call behaviour for a call (bf.c in 26.45.5): reads "afterCallForPbContacts"
// and the FullscreenAcsConfig getters, and answers a FacsBehavior.
internal object FacsBehaviorFingerprint : Fingerprint(
    returnType = FACS_BEHAVIOR_TYPE,
    parameters = listOf(HISTORY_EVENT, "Z", "Z", "Z"),
    filters = listOf(
        string("afterCallForPbContacts"),
        methodCall(definingClass = FULLSCREEN_ACS_CONFIG_TYPE, name = "getUnlockedPbIncomingAccept"),
    ),
)

internal const val FAMILY_MEMBER_ROLE= "Lcom/truecaller/familyprotect/api/model/Family\$MemberRole;"

// The bottom bar builder (xm6.g(SparseIntArray) in 26.39.6, cp6.g in 26.40.5, mr6.i in 26.44.6):
// reads the CALLS / MESSAGES / SCAM_FEED badge counts, asks the tab assembler for the tab list and
// hands it to BottomBarView (inlined since 26.40.5), which ignores lists with fewer than two tabs.
// Up to 26.43.5 the builder filled an array itself (null for a slot without a tab) and called
// filterNotNull(array).take(n); since 26.44.6 a separate assembler class (ir6) returns the finished
// List from (isFamilyAdmin, MemberRole, three badge counts, flag). The tab items share an
// obfuscated base class whose only no-argument getter returning BottomBarButtonType (kept enum)
// gives each tab's type.
internal object BottomBarTabsFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/util/SparseIntArray;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = BOTTOM_BAR_BUTTON_TYPE, name = "CALLS"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = BOTTOM_BAR_BUTTON_TYPE, name = "MESSAGES"),
        methodCall(
            parameters = listOf("Z", FAMILY_MEMBER_ROLE, "I", "I", "I", "Z"),
            returnType = "Ljava/util/List;",
        ),
    ),
)

// The builder class's default tab getter (cp6.c() in 26.40.5): "default_tab_on_launch" == 0 ?
// CALLS : MESSAGES. The back button reads it ("return to the default tab before leaving"); the
// launch-tab helper reads the pref itself, but its choice then goes through selectTab below.
internal object DefaultTabFingerprint : Fingerprint(
    classFingerprint = BottomBarTabsFingerprint,
    returnType = BOTTOM_BAR_BUTTON_TYPE,
    parameters = listOf(),
    filters = listOf(string("default_tab_on_launch")),
)

// toString() of the main Settings screen's state (a7a in 26.40.5), a Kotlin data class whose
// isPremiumItemVisible / isWatchItemVisible / ... flags CategoriesFragment applies to its fixed
// rows (item_premium, item_watch, ... plus their dividers). Only the stable prefix is matched.
internal object CategoriesSettingsStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("CategoriesSettingsState(", StringComparisonType.STARTS_WITH)),
)

// toString() of the Settings > Premium screen's state (p2y in 26.45.5), a Kotlin data class whose
// shouldHideUpgradeCategory and isUpgradeButtonEnabled flags PremiumSettingsFragment applies to the
// Upgrade category and to the Upgrade button of the status card. Only the stable prefix is matched.
internal object PremiumSettingsStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("PremiumSettingsState(", StringComparisonType.STARTS_WITH)),
)

// toString() of the profile screen's Verify on LinkedIn promo state (atq in 26.48.7), a Kotlin data
// class with one boolean, isVisible; the sticky promo card is drawn only while it is true. Only the
// stable prefix is matched.
internal object LinkedInStickyPromoStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("LinkedInStickyPromoViewState(", StringComparisonType.STARTS_WITH)),
)

// The builder class's selectTab(type, fromUser) (cp6.e in 26.40.5): every programmatic tab switch
// (launch tab, notification and deep-link intents, back button) goes through it. It calls the
// fragment switch directly for CALLS on a fresh bar, otherwise NavigationBarView.setSelectedItemId,
// which does nothing for a tab that is not in the bar.
internal object SelectTabFingerprint : Fingerprint(
    classFingerprint = BottomBarTabsFingerprint,
    returnType = "V",
    parameters = listOf(BOTTOM_BAR_BUTTON_TYPE, "Z"),
    filters = listOf(methodCall(name = "setSelectedItemId", parameters = listOf("I"))),
)

// The classic call lists' shared RecyclerView setup (g68.I() in 26.40.5, called by the call history
// tab and the dialer's list): adapter, layout manager, scroll listener, then, unless
// "featureFavouriteContacts" is on, the swipe-to-call/SMS helper as touch listener and item
// decoration, then setItemAnimator(null) and setHasFixedSize(true). Only the kept RecyclerView method names are
// matched, not the obfuscated argument types; the patch checks the guard and the swipe helper.
internal object CallLogSwipeSetupFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = RECYCLER_VIEW, name = "addOnItemTouchListener"),
        methodCall(definingClass = RECYCLER_VIEW, name = "addItemDecoration"),
        methodCall(definingClass = RECYCLER_VIEW, name = "setItemAnimator"),
        methodCall(definingClass = RECYCLER_VIEW, name = "setHasFixedSize"),
    ),
)

// toString() of the business contact details model (q27 in 26.40.5), a Kotlin data class holding
// the description, tcId, business number, contact type, display name and brandMedia (the
// ArrayList of brand images the details screen shows in its media carousel). Only the stable
// prefix and the brandMedia label are matched.
internal object BusinessDetailsModelToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("BusinessDetailsModel(description=", StringComparisonType.STARTS_WITH),
        string(", brandMedia="),
    ),
)

// The Compose BusinessDetailsScreen (static n27.a in 26.40.5): (modifier, model, onMediaClick,
// onVideoClick, videoThumbnail, composer, changed). It lays out the media carousel (brand images
// plus, when the nullable Function2 slot is set, the "BusinessVideoThumbnail" promo video item)
// only when brandMedia is not empty or the video slot is set, then the "BusinessDesTitle" /
// "BusinessDescription" texts. The website and call/message/save/block buttons are not part of it.
internal object BusinessDetailsScreenFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        // The video slot (index 4) is a Function2 up to 26.45.5; R8 narrowed it to an implementor in 26.46.7.
        "L", "L", "Lkotlin/jvm/functions/Function1;", "Lkotlin/jvm/functions/Function0;",
        "L", "L", "I",
    ),
    strings = listOf(
        string("BusinessDetailsScreen", StringComparisonType.CONTAINS),
        string("BusinessDesTitle", StringComparisonType.CONTAINS),
    ),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

internal const val CALL_LOG_FILTER_TYPE = "Lcom/truecaller/calllog/api/FilterType;"

// The revamped call log's filter row (static a050.e in 26.41.5), the only renderer of the filter chips
// (All / Missed / Not spam / Spam / ...) and the SIM selector next to them (shown with two or more
// SIMs): (modifier, filter chips, chip click, SIMs, selected SIM index, ..., selected FilterType (kept
// type, added in 26.45.5 as ya.e), a click lambda, composer, two changed ints). The
// call log screen draws it pinned above the list or as the LazyColumn item "call_log_filters"; its
// restart lambda calls it again. "filtersStartPadding" is its padding animation label.
internal object CallLogFiltersRowFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf(
        "L", "L", "Lkotlin/jvm/functions/Function1;", "L", "I", "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function0;", "Z", "Lkotlin/jvm/functions/Function1;",
        "Lcom/truecaller/calllog/presentation/ui/screen/model/FiltersState\$CallHistoryFilter\$FilterType;",
        "Lkotlin/jvm/functions/Function1;", "L", "I", "I",
    ),
    strings = listOf("filtersStartPadding"),
)

// TruecallerInit.onNewIntent: the "set_missed_filter" extra (missed call notifications) selects the
// MISSED filter through the call log's filter setter (ud8.f(FilterType) in 26.41.5); the voicemail and
// assistant extras and onCreate use the same setter. The matched call names the setter.
internal object CallLogFilterIntentFingerprint : Fingerprint(
    definingClass = "Lcom/truecaller/ui/TruecallerInit;",
    name = "onNewIntent",
    parameters = listOf("Landroid/content/Intent;"),
    filters = listOf(
        string("set_missed_filter"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = CALL_LOG_FILTER_TYPE, name = "MISSED"),
        methodCall(returnType = "V", parameters = listOf(CALL_LOG_FILTER_TYPE)),
    ),
)

internal const val CALL_LOG_HISTORY_ENTRY = "Lcom/truecaller/calllog/presentation/ui/screen/model/CallLogHistoryItem\$HistoryEntry"

// toString() of the call log's source model (CallLogHistoryEntryData, ch8 in 26.41.5), a Kotlin data
// class with phonebookId (0 for numbers not in the phonebook), normalisedNumber (E.164), countryCode,
// name, isSpam, spamScoreLabel, isBlocked, blockReasonLabel and more. Parts of it are R8-outlined;
// the patch maps the fields through the replayed append order.
internal object CallLogHistoryEntryDataToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("CallLogHistoryEntryData(primaryHistoryEventId=", StringComparisonType.STARTS_WITH)),
    strings = listOf(
        string(", phonebookId=", StringComparisonType.CONTAINS),
        string(", normalisedNumber=", StringComparisonType.CONTAINS),
        string(", blockReasonLabel=", StringComparisonType.CONTAINS),
    ),
)

// toString() of the revamped call log's row model (CallLogHistoryItem.HistoryEntry, mh8 in 26.41.5),
// whose subtitleLabel (an R8-merged base class) is the text or resource label under the name.
internal object CallLogHistoryRowToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("HistoryEntry(id=", StringComparisonType.STARTS_WITH)),
    strings = listOf(
        string(", subtitleLabel=", StringComparisonType.CONTAINS),
        string(", normalisedNumber=", StringComparisonType.CONTAINS),
    ),
)

// The revamped call log's row mapper (nf8.l(List, boolean) in 26.48.7): for each
// CallLogHistoryEntryData it picks the context action (SAVE_CONTACT, ...), the name (Resource
// UNKNOWN when there is no name or number) and the subtitle label (Resource RECORDING / VIDEO /
// WHATSAPP / WHATSAPP_VIDEO / ..., or a text label), then builds one HistoryEntry. The kept enum
// constants are matched in that order. 26.48.7 added a boolean parameter (the preliminary missed-call
// scan); the return type and the four field filters are unchanged.
internal object CallLogRowMapperFingerprint : Fingerprint(
    // No access flags: the mapper is public in 26.45.5 and public final in 26.46.7.
    returnType = "L",
    parameters = listOf("Ljava/util/List;", "Z"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "$CALL_LOG_HISTORY_ENTRY\$ContextAction\$Type;",
            name = "SAVE_CONTACT",
        ),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = "$CALL_LOG_HISTORY_ENTRY\$Name\$Resource\$Type;", name = "UNKNOWN"),
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "$CALL_LOG_HISTORY_ENTRY\$SubtitleLabel\$Resource\$Type;",
            name = "RECORDING",
        ),
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "$CALL_LOG_HISTORY_ENTRY\$SubtitleLabel\$Resource\$Type;",
            name = "WHATSAPP_VIDEO",
        ),
    ),
)

// toString() of the revamped call log's row tap event (ItemClick, czm in 26.44.6), a Kotlin data class
// (id). Its sibling events (LongClick, DeleteClick, PrimaryActionClick, AvatarClick) go through the
// same R8-merged Function1 dispatcher; the patch finds that dispatcher by the instance-of of this type.
internal object CallLogItemClickToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("ItemClick(id=", StringComparisonType.STARTS_WITH)),
)

internal const val CALL_LOG_ACTION = "Lcom/truecaller/calllog/api/internal/analytics/model/CallLogAction;"

// The call log view model's call method (um8.D(String id, boolean video) in 26.44.6): looks the row up
// by id, reports the CALLBACK analytics action for voicemail rows and starts the call through
// InitiateCallHelper (no fixed SIM, so the SIM choice is the same as the call button's). The only
// (String, Z)V method that reads CallLogAction.CALLBACK; the enum's own <clinit> and $values have other
// signatures.
internal object CallLogCallMethodFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Z"),
    filters = listOf(fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = CALL_LOG_ACTION, name = "CALLBACK")),
)

// The revamped call log's LazyColumn builder (an R8-merged Function1 lambda, qh8.invoke in 26.41.5):
// banners, the header ad, then the frequently called contacts row as the item "frequent_contacts_id"
// (only when its show flag is set), the "call_log_filters" item, the history rows and the footers.
internal object FrequentContactsListFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(string("frequent_contacts_id")),
)

// The Messages tab's LazyColumn builder (an R8-merged Function1 lambda, c67.invoke in 26.41.5) for
// BusinessHomeScreenState: the banners, the "available-filters" Categories row, then the Important
// senders grid as the item "important-senders-header" (only with six or more important senders),
// then "recentHeader" and the recent conversations.
internal object ImportantSendersListFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(string("important-senders-header")),
)

// The same Messages tab builder (s77.invoke in 26.48.7), found by the key of its Categories row, the
// item "available-filters" (only when the filters list is non-empty and the screen is not EMPTY).
internal object InboxCategoriesListFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(string("available-filters")),
)

// toString() of the Messages tab's screen state (BusinessHomeScreenState, d67 in 26.41.5), a Kotlin
// data class whose importantSenders list feeds the Important senders grid. Only the stable prefix and
// the importantSenders label are matched.
internal object BusinessHomeScreenStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("BusinessHomeScreenState(", StringComparisonType.STARTS_WITH)),
    strings = listOf(string(", importantSenders=", StringComparisonType.CONTAINS)),
)

internal const val BANNER_ITEM = "Lcom/truecaller/messaging/messaginglist/v2/model/BannerItem;"

// The Messages inbox's LazyColumn builder (an R8-merged Function1 lambda, e7d.invoke in 26.44.6;
// another lambda in the same packed switch also holds "filteringMessagesBanner", so the banner
// filter is part of the match): the fraud onboarding, override category and filtering messages
// banners, then the card carousel, whose guard filters the banner list by the current filter type
// and isCleared() into an ArrayList and checks isEmpty() (the last filter, matched at the call),
// then the sync state and mark-all-as-read banners and the conversations.
internal object InboxCardCarouselFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("filteringMessagesBanner"),
        methodCall(definingClass = BANNER_ITEM, name = "getFilterType"),
        methodCall(definingClass = BANNER_ITEM, name = "isCleared", parameters = listOf(), returnType = "Z"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "isEmpty", parameters = listOf(), returnType = "Z"),
    ),
)

internal const val PROFILE_MENU_ITEM = "Lcom/truecaller/usershome/presentaion/ui/components/menuitems/MenuItem;"

// toString() of a profile menu row's state (MenuItemUiState, zrr in 26.42.5), a Kotlin data class
// (item: MenuItem, trailingText, isVisible). The users home view model (UsersHomeActivity) builds one
// per MenuItem of its premium and other lists and keeps only the visible ones.
internal object MenuItemUiStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("MenuItemUiState(item=", StringComparisonType.STARTS_WITH)),
    strings = listOf(string(", isVisible=", StringComparisonType.CONTAINS)),
)

// toString() of the profile menu's list state (MenuItemsViewState, esr in 26.42.5): groups, a list of
// row lists. The menu draws a section divider after every group but the last one.
internal object MenuItemsViewStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("MenuItemsViewState(groups=", StringComparisonType.STARTS_WITH)),
)

// toString() of the "Enabled" state of the users home screen's optional rows (fmj in 26.42.5; the
// "Disabled" object is its sibling under the same interface): iconRes, titleRes, subtitleViewState,
// trailingContent and showNewBadge. The Premium banner at the top of the profile menu is one of them.
internal object MenuRowEnabledToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf(
        string("Enabled(iconRes=", StringComparisonType.EQUALS),
        string(", titleRes=", StringComparisonType.EQUALS),
        string(", subtitleViewState=", StringComparisonType.EQUALS),
    ),
)

// The incoming call buttons composable (iis.d in 26.42.5): a Box that places the decline and the
// answer swipe buttons (test tags "rejectCallButton" / "answerCallButton", in that order), each
// aligned the same way and pushed sideways by an offset(x) of -/+ width / 3.5. Each button is
// dragged in any direction (the swipe progress is the drag distance), so where it sits does not
// change how it is used.
internal object IncomingCallButtonsFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("rejectCallButton"),
        string("answerCallButton"),
    ),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

// The incoming call notification builder (static m5m.x in 26.42.5): picks the "incoming_calls" or
// "phone_calls" channel, builds the "Answer" and "Decline" PendingIntents, then asks a ()Z check
// (Android 12+, the featureCallStyleNotifications experiment, maker and device not excluded)
// whether to build a system call style notification or Truecaller's own RemoteViews layout. The
// last filter is that check.
internal object IncomingCallNotificationFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(
        string("incoming_calls"),
        string("Answer"),
        string("Decline"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf(), returnType = "Z"),
    ),
)
