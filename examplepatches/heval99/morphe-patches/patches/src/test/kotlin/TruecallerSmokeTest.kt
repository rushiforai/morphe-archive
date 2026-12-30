import app.morphe.patcher.patch.Patch
import app.template.patches.shared.hevalcontrols.HEVAL_SETTINGS_CLASS
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.HevalGroup
import app.template.patches.shared.hevalcontrols.HevalPageFeature
import app.template.patches.truecaller.controls.TRUECALLER_CONTROLS_ENTRY
import app.template.patches.truecaller.misc.privacy.PRIVACY_FEATURES
import app.template.patches.truecaller.layout.BRAND_MEDIA_HELPER
import app.template.patches.truecaller.layout.CALL_LOG_NUMBER_SEPARATOR
import app.template.patches.truecaller.layout.CALL_LOG_SUBTITLE_HELPER
import app.template.patches.truecaller.layout.INBOX_CATEGORIES_EXTENSION
import app.template.patches.truecaller.layout.INBOX_CATEGORIES_HELPER
import app.template.patches.truecaller.layout.SHOW_CALLER_NUMBER_CONTACTS
import app.template.patches.truecaller.misc.blocking.BLOCK_NUMBER_PATTERNS
import app.template.patches.truecaller.misc.gms.DRIVE_BACKUP_LOG
import app.template.patches.truecaller.shared.toStringFields
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Format
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import com.reandroid.arsc.chunk.TableBlock
import java.io.File
import java.nio.ByteBuffer
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element
import org.w3c.dom.Node

private const val PKG = "com.truecaller"
private const val TRUECALLER_INIT = "Lcom/truecaller/ui/TruecallerInit;"
private const val SIGNATURE_SHA1 = "0ac1169ae6cead75264c725febd8e8d941f25e31"

private const val PREMIUM_TIER_TYPE = "Lcom/truecaller/premium/data/tier/PremiumTierType;"
private const val PREMIUM_FEATURE = "Lcom/truecaller/premium/data/feature/PremiumFeature;"
private const val PREMIUM_FEATURE_STATUS = "Lcom/truecaller/premium/data/feature/PremiumFeatureStatus;"
private const val SUBSCRIPTION_WORKER = "Lcom/truecaller/premium/PremiumSubscriptionStatusNotificationWorker;"
private const val OTP_SMS_API = "Lcom/truecaller/wizard/verification/otp/sms/OtpSmsApi;"
private const val UPDATE_TRIGGER = "Lcom/truecaller/inappupdate/UpdateTrigger;"
private const val ADS_CONTAINER = "Lcom/truecaller/ads/ui/AdsContainer;"
private const val ADS_CONTAINER_LIGHT = "Lcom/truecaller/ads/ui/AdsContainerLight;"
private const val ADS_SWITCH_VIEW = "Lcom/truecaller/ads/ui/AdsSwitchView;"
private const val AD_LAYOUT_TYPE = "Lcom/truecaller/ads/AdLayoutTypeX;"
private const val BOTTOM_BAR_BUTTON_TYPE = "Lcom/truecaller/bottombar/BottomBarButtonType;"
private const val FAMILY_MEMBER_ROLE = "Lcom/truecaller/familyprotect/api/model/Family\$MemberRole;"
private const val BOTTOM_BAR_VIEW = "Lcom/truecaller/bottombar/BottomBarView;"
private const val RECYCLER_VIEW = "Landroidx/recyclerview/widget/RecyclerView;"
private const val AD_PLACEMENT = "Lcom/truecaller/ads/api/model/ad/AdPlacement;"
private const val FEATURE_STATE = "Lcom/truecaller/featuretoggles/FeatureState;"
private const val T9_REBUILD_ALL_KEY = "RefreshT9MappingWorker.RebuildAll"
private const val T9_INCREMENTAL_HELPER = "morpheRefreshT9Incremental"
private const val CLEVERTAP_FEATURE_KEY = "featureCleverTap"
private const val CRASHLYTICS_COLLECTION_KEY = "firebase_crashlytics_collection_enabled"
private const val CONTACT_TYPE = "Lcom/truecaller/enterpriseinfo/api/model/ContactType;"
private const val CALL_LOG_FILTER_TYPE = "Lcom/truecaller/calllog/api/FilterType;"
private const val CALL_UI_HAPTIC = "Lcom/truecaller/callui/presentation/ui/CallUIHaptic;"
private const val SWIPE_DRAGGING_STATE = "Lcom/truecaller/callui/presentation/ui/components/CallUISwipeButtonDraggingState;"
private val BLOCK_END_OPCODES = setOf(
    Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW,
    Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32, Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH,
)
private const val MOBILE_NUMBERS_SELECTION ="data_type = ? AND data_phonebook_id NOT NULL AND data8 = ?"
private const val HEVAL_EXTENSION = "Lapp/template/extension/hevalcontrols/"
private const val CATEGORIES_FRAGMENT = "Lcom/truecaller/settings/impl/ui/categories/CategoriesFragment;"

// Heval Controls feature ids. They name the user's saved choices, so a shipped id never changes.
private const val HIDE_PROMOTIONS = "truecaller.hide_promotions"
private const val DISABLE_NAGS = "truecaller.disable_nags"
private const val DISABLE_AUTO_LAUNCH = "truecaller.disable_auto_launch"
private const val DISABLE_UPDATE_PROMPTS = "truecaller.disable_update_prompts"
private const val HIDE_AFTER_CALL_CONTACTS = "truecaller.hide_after_call_contacts"
private const val HIDE_FAMILY_BUTTON = "truecaller.hide_family_button"
private const val HIDE_BUSINESS_MEDIA = "truecaller.hide_business_media"
private const val HIDE_ASSISTANT_TAB = "truecaller.hide_assistant_tab"
private const val HIDE_SCAM_FEED = "truecaller.hide_scam_feed"
private const val HIDE_BLOCKING_TAB = "truecaller.hide_blocking_tab"
private const val SHOW_CALLER_NUMBER = "truecaller.show_caller_number"
private const val FIX_T9_SEARCH = "truecaller.fix_t9_search"
private const val HIDE_MESSAGES_TAB = "truecaller.hide_messages_tab"
private const val HIDE_PREMIUM_TAB = "truecaller.hide_premium_tab"
private const val HIDE_YOU_TAB = "truecaller.hide_you_tab"
private const val HIDE_SUBSCRIPTION_OFFERS = "truecaller.hide_subscription_offers"
private const val RESTORE_CLASSIC_CALL_LOG = "truecaller.restore_classic_call_log"
private const val HIDE_CALL_LOG_FILTERS = "truecaller.hide_call_log_filters"
private const val HIDE_FREQUENT_CONTACTS = "truecaller.hide_frequent_contacts"
private const val HIDE_SURVEYS = "truecaller.hide_surveys"
private const val HIDE_IMPORTANT_SENDERS = "truecaller.hide_important_senders"
private const val HIDE_INBOX_CATEGORIES = "truecaller.hide_inbox_categories"
private const val DISABLE_CALL_HAPTICS = "truecaller.disable_call_button_haptics"
private const val HIDE_POOR_NETWORK_WARNING = "truecaller.hide_poor_network_warning"
private const val SWAP_CALL_BUTTONS = "truecaller.swap_call_buttons"
private const val SWAP_CALL_LAYOUTS = "Lapp/template/extension/truecaller/SwapCallButtons;"
private const val DISABLE_WHO_VIEWED_ME = "truecaller.disable_who_viewed_me"
private const val HIDE_INBOX_CARDS = "truecaller.hide_inbox_cards"
private const val TAP_CALL_HISTORY = "truecaller.tap_call_history_to_call"
private const val RETURN_TO_CALL_LOG = "truecaller.return_to_call_log"
private const val HIDE_SEARCH_IN_TEXT_MENU = "truecaller.hide_search_in_text_menu"
private const val AD_CAMPAIGN_ANALYTICS = "truecaller.turn_off_ad_campaign_analytics"
private const val USE_SMS_VERIFICATION = "truecaller.use_sms_verification"
private const val HIDE_AD_CONTROLS_ROW = "truecaller.hide_ad_controls_row"
private const val HIDE_LINKEDIN_VERIFY = "truecaller.hide_linkedin_verify"
private const val LINKEDIN_PROMO = "Lapp/template/extension/truecaller/LinkedInPromo;"
private const val FLOATING_BAR_PAGE = "truecaller.floating_navigation_bar_page"
private const val NAVIGATION_BAR_PAGE = "Lapp/template/extension/truecaller/glass/NavigationBarPage;"
private const val GLASS_PACKAGE = "Lapp/template/extension/truecaller/glass/"
private const val PROCESS_TEXT_MENU = "Lapp/template/extension/truecaller/ProcessTextMenu;"
private const val FLOATING_BAR = "Lapp/template/extension/truecaller/glass/FloatingNavigationBar;"
private const val FLOATING_VIEW = "Lapp/template/extension/truecaller/glass/FloatingNavigationView;"
private const val SEARCH_BAR_VIEW = "Lcom/truecaller/ui/view/SearchBarView;"
private const val CONTROL_ADS = "Lcom/truecaller/settings/impl/ui/privacy/PrivacySettings\$Activity\$ControlAds;"
private const val BANNER_ITEM = "Lcom/truecaller/messaging/messaginglist/v2/model/BannerItem;"

// Disable telemetry step 8: first-party reporting toggles, off in every resolver.
private val TELEMETRY_TOGGLE_KEYS = listOf(
    "featureAppsInstalledHeartbeat",
    "featureUploadTelecomOperatorNames",
    "featureAppProcessHeartbeatReporter",
    "featureCleverTapNotificationsTracking",
    "featureTrackWearables_50625",
    "trackOtherVerificationApps_62593",
    "featureViewImpressionPixels",
    "featureFireClickCoordinateEventPixel",
    "featureDiagnosticContactDataCollection",
    "featureBackgroundWorkMetrics",
    "featureLogSharedPrefsStats",
)

/** Patch name, feature id, category and restartRequired of every Truecaller Heval Controls feature. */
private val HEVAL_FEATURES = listOf(
    Triple("Hide promotions", HIDE_PROMOTIONS, "Promotions & nags" to true),
    Triple("Disable nags", DISABLE_NAGS, "Promotions & nags" to false),
    Triple("Disable auto-launch", DISABLE_AUTO_LAUNCH, "Promotions & nags" to false),
    Triple("Disable update prompts", DISABLE_UPDATE_PROMPTS, "Promotions & nags" to false),
    Triple("Hide Assistant tab", HIDE_ASSISTANT_TAB, "Tabs & buttons" to true),
    Triple("Hide Scam feed", HIDE_SCAM_FEED, "Tabs & buttons" to true),
    Triple("Hide Blocking tab", HIDE_BLOCKING_TAB, "Tabs & buttons" to true),
    Triple("Hide family button", HIDE_FAMILY_BUTTON, "Tabs & buttons" to true),
    Triple("Show caller number in call log", SHOW_CALLER_NUMBER, "Call log & search" to false),
    Triple("Fix T9 contact search", FIX_T9_SEARCH, "Call log & search" to true),
    Triple("Hide after-call screen for contacts", HIDE_AFTER_CALL_CONTACTS, "Contacts & business" to false),
    Triple("Hide business media", HIDE_BUSINESS_MEDIA, "Contacts & business" to false),
    Triple("Hide Messages tab", HIDE_MESSAGES_TAB, "Tabs & buttons" to true),
    Triple("Hide Premium tab", HIDE_PREMIUM_TAB, "Tabs & buttons" to true),
    Triple("Hide You tab", HIDE_YOU_TAB, "Tabs & buttons" to true),
    Triple("Hide subscription offers", HIDE_SUBSCRIPTION_OFFERS, "Promotions & nags" to false),
    Triple("Restore classic call log", RESTORE_CLASSIC_CALL_LOG, "Call log & search" to true),
    Triple("Hide call log filters", HIDE_CALL_LOG_FILTERS, "Call log & search" to true),
    Triple("Hide frequently called contacts", HIDE_FREQUENT_CONTACTS, "Call log & search" to false),
    Triple("Hide important senders", HIDE_IMPORTANT_SENDERS, "Messages" to false),
    Triple("Hide inbox categories", HIDE_INBOX_CATEGORIES, "Messages" to false),
    Triple("Hide surveys", HIDE_SURVEYS, "Promotions & nags" to false),
    Triple("Disable call button haptics", DISABLE_CALL_HAPTICS, "Call screen" to false),
    Triple("Swap call answer and decline buttons", SWAP_CALL_BUTTONS, "Call screen" to false),
    Triple("Hide poor network warning", HIDE_POOR_NETWORK_WARNING, "Call screen" to false),
    Triple("Return to call log after calls", RETURN_TO_CALL_LOG, "Call log & search" to false),
    Triple("Hide Search in Truecaller", HIDE_SEARCH_IN_TEXT_MENU, "Call log & search" to true),
)

// #254 (2026-12-15): every Truecaller feature patch is selected by default, and only these switches
// start on; all other switches start off, so a fresh install is stock until the user turns them on.
private val SWITCHES_ON_BY_DEFAULT = setOf(HIDE_PROMOTIONS, DISABLE_NAGS, DISABLE_AUTO_LAUNCH, DISABLE_UPDATE_PROMPTS, HIDE_SURVEYS)

// Controls that stay off in the app until the user turns them on (registry default false; the patch
// is selected by default since #254).
private val OPT_IN_FEATURES = listOf(
    Triple("Disable Who viewed me", DISABLE_WHO_VIEWED_ME, "Privacy"),
    Triple("Hide inbox cards", HIDE_INBOX_CARDS, "Promotions & nags"),
    Triple("Tap call history to call", TAP_CALL_HISTORY, "Call log & search"),
    // #256 (2026-12-17): the two remaining opt-in patches got switches; #252 follow-up row switch.
    Triple("Turn off Ad Campaign Analytics", AD_CAMPAIGN_ANALYTICS, "Privacy"),
    Triple("Use SMS for verification codes", USE_SMS_VERIFICATION, "Sign-in"),
    Triple("Hide ad controls in Privacy Center", HIDE_AD_CONTROLS_ROW, "Privacy"),
    // #252 (2026-12-18): the Verify on LinkedIn promo card on the profile screen.
    Triple("Hide Verify on LinkedIn", HIDE_LINKEDIN_VERIFY, "Profile menu"),
    // 2026-12-20: Announce caller ID's plain "Call from <name>" sentence (TruecallerAnnounceSmokeTest).
    Triple("Plain caller announcement", "truecaller.plain_caller_announcement", "Call screen"),
    // 2026-12-20: chat privacy (TruecallerChatPrivacySmokeTest).
    Triple("Hide typing status", "truecaller.hide_typing_status", "Privacy"),
    Triple("Private read receipts", "truecaller.private_read_receipts", "Privacy"),
    // 2026-12-24: the time on older call log rows (TruecallerCallsSmokeTest).
    Triple("Show the time on older calls", "truecaller.call_log_exact_time", "Call log & search"),
)

// Of the controls above, the ones whose switch starts on: SMS verification is needed during sign-up,
// before Patch settings can be opened (#273).
private val OPT_IN_FEATURES_ON_BY_DEFAULT = setOf(USE_SMS_VERIFICATION)

// "Hide profile menu items" (#120): six switches in one patch (Fraud insurance added for #252), all off by default, no restart.
private const val PROFILE_MENU_PATCH = "Hide profile menu items"
private const val HIDE_PROFILE_PREMIUM_BANNER = "truecaller.hide_profile_premium_banner"
private const val PROFILE_MENU_ITEM = "Lcom/truecaller/usershome/presentaion/ui/components/menuitems/MenuItem;"

/** Feature id, MenuItem constant and row title of each profile menu row switch. */
private val PROFILE_MENU_ROWS = listOf(
    Triple("truecaller.hide_profile_fraud_insurance", "FRAUD_INSURANCE", "Fraud insurance"),
    Triple("truecaller.hide_profile_watch", "ANDROID_WATCH", "Android watch"),
    Triple("truecaller.hide_profile_invite", "INVITE_FRIENDS", "Invite friends"),
    Triple("truecaller.hide_profile_connect", "CONNECT_WITH_US", "Connect with us"),
    Triple("truecaller.hide_profile_help", "HELP", "Help"),
)

/** The registry records of the profile menu switches. */
private val PROFILE_MENU_FEATURES = listOf(
    HevalFeature(
        HIDE_PROFILE_PREMIUM_BANNER, "Hide Premium banner", "Hides the Premium banner at the top of the profile menu.",
        "Profile menu", default = false,
    ),
) + PROFILE_MENU_ROWS.map { (id, _, title) ->
    HevalFeature(id, "Hide $title", "Hides $title in the profile menu.", "Profile menu", default = false)
}

class TruecallerSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun List<ClassDef>.methodsWhere(predicate: (ClassDef, Method) -> Boolean): List<Pair<ClassDef, Method>> =
        flatMap { cls -> cls.methods.filter { predicate(cls, it) }.map { cls to it } }

    private fun List<ClassDef>.singleMethod(label: String, predicate: (ClassDef, Method) -> Boolean): Pair<ClassDef, Method> {
        val found = methodsWhere(predicate)
        check(found.size == 1) { "expected one $label, found ${found.map { (c, m) -> "${c.type}.${m.name}" }}" }
        return found.single()
    }

    /** Index of the instruction the branch at [index] jumps to. */
    private fun List<Instruction>.branchTarget(index: Int): Int {
        val offsets = runningFold(0) { offset, instruction -> offset + instruction.codeUnits }
        val target = offsets[index] + (this[index] as OffsetInstruction).codeOffset
        return offsets.indexOf(target)
    }

    private fun assertReturnsGold(method: Method, label: String) {
        val insns = method.instructions()
        val gold = insns.getOrNull(0)?.fieldRef()
        check(insns.getOrNull(0)?.opcode == Opcode.SGET_OBJECT && gold?.definingClass == PREMIUM_TIER_TYPE && gold.name == "GOLD") {
            "$label does not load PremiumTierType.GOLD first; got ${insns.getOrNull(0)?.opcode} $gold"
        }
        check(insns.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT) { "$label does not return GOLD at once" }
    }

    /**
     * The instructions at [at] are the Heval Controls gate for [featureId]: const-string vX, the
     * /range isEnabled call on vX, move-result vX and [branch] vX (IF_EQZ for addHevalGate, IF_NEZ for
     * addHevalStockPath). Returns the index the branch jumps to (the original code).
     */
    private fun assertGate(method: Method, featureId: String, label: String, branch: Opcode = Opcode.IF_EQZ, at: Int = 0): Int {
        val insns = method.instructions()
        val id = insns.getOrNull(at)
        check(id?.opcode == Opcode.CONST_STRING && id.stringRef() == featureId) {
            "$label does not start its Heval Controls gate with \"$featureId\"; got ${id?.opcode} ${id?.stringRef()}"
        }
        val register = (id as OneRegisterInstruction).registerA
        val call = insns.getOrNull(at + 1)
        check(call?.opcode == Opcode.INVOKE_STATIC_RANGE && call.methodRef()?.definingClass == HEVAL_SETTINGS_CLASS &&
            call.methodRef()?.name == "isEnabled" && (call as RegisterRangeInstruction).startRegister == register && call.registerCount == 1
        ) { "$label does not ask HevalSettings.isEnabled(v$register); got ${call?.opcode} ${call?.methodRef()}" }
        val result = insns.getOrNull(at + 2)
        val test = insns.getOrNull(at + 3)
        check(result?.opcode == Opcode.MOVE_RESULT && (result as OneRegisterInstruction).registerA == register &&
            test?.opcode == branch && (test as OneRegisterInstruction).registerA == register
        ) { "$label: the gate does not branch on the isEnabled result with $branch; got ${result?.opcode} ${test?.opcode}" }
        return insns.branchTarget(at + 3)
    }

    /**
     * Instructions [at] and [at] + 1 pass v[register] through a Heval Controls value helper of
     * [type] (`invoke-static/range {vR .. vR}`, `move-result vR`): a static (T)T that starts with the
     * [featureId] gate and returns its argument unchanged at the gate's stock target. Returns the
     * helper's patched path (the instructions between the gate and that `return p0`).
     */
    private fun assertThroughValueHelper(
        insns: List<Instruction>, at: Int, register: Int, byType: Map<String, ClassDef>,
        featureId: String, type: String, label: String,
    ): List<Instruction> {
        val call = insns.getOrNull(at)
        val ref = call?.methodRef()
        check(call?.opcode == Opcode.INVOKE_STATIC_RANGE && ref?.params() == listOf(type) && ref.returnType == type &&
            (call as RegisterRangeInstruction).startRegister == register && call.registerCount == 1
        ) { "$label does not pass v$register through a ($type)$type helper; got ${call?.opcode} $ref" }
        val result = insns.getOrNull(at + 1)
        check(result?.opcode == Opcode.MOVE_RESULT && (result as OneRegisterInstruction).registerA == register) {
            "$label does not keep the helper's result in v$register; got ${result?.opcode}"
        }
        val helper = (byType[ref.definingClass] ?: error("${ref.definingClass} not found")).method(ref.name, listOf(type))
        val helperLabel = "${ref.definingClass}.${ref.name}($type)"
        check(AccessFlags.STATIC.isSet(helper.accessFlags)) { "$helperLabel is not static" }
        val stock = assertGate(helper, featureId, helperLabel)
        val body = helper.instructions()
        val p0 = helper.implementation!!.registerCount - 1
        check(stock == body.lastIndex && body[stock].opcode == Opcode.RETURN && (body[stock] as OneRegisterInstruction).registerA == p0) {
            "$helperLabel does not return its argument unchanged while $featureId is off"
        }
        return body.subList(4, stock)
    }

    /** [path] is `const/4 vX, 0` then `return vX`: the helper answers false / 0 while its feature is on. */
    private fun List<Instruction>.isReturnZero() = size == 2 && this[0].opcode == Opcode.CONST_4 &&
        (this[0] as NarrowLiteralInstruction).narrowLiteral == 0 && this[1].opcode == Opcode.RETURN &&
        (this[1] as OneRegisterInstruction).registerA == (this[0] as OneRegisterInstruction).registerA

    /**
     * The four instructions before [at] are the Heval Controls skip gate for [featureId]
     * (`if-nez` on the isEnabled result), jumping to [target].
     */
    private fun assertSkipGate(method: Method, featureId: String, at: Int, target: Int, label: String) {
        check(at >= 4) { "$label has no room for a skip gate before $at" }
        val jump = assertGate(method, featureId, label, branch = Opcode.IF_NEZ, at = at - 4)
        check(jump == target) { "$label: the $featureId skip gate jumps to $jump, expected $target" }
    }

    private fun assertHevalControls(byType: Map<String, ClassDef>, allPatches: Set<Patch>) {
        //1. The extension classes (core, screen, init provider, the Settings row helper) are merged.
        for (type in listOf(HEVAL_SETTINGS_CLASS, "${HEVAL_EXTENSION}Registry;", "${HEVAL_EXTENSION}InitProvider;",
            "${HEVAL_EXTENSION}ui/HevalControlsActivity;", TRUECALLER_CONTROLS_ENTRY)) {
            check(type in byType) { "$type is not in the patched dex" }
        }
        // The screen title and the Settings row label use the UI name "Patch settings".
        for (type in listOf("${HEVAL_EXTENSION}ui/HevalControlsActivity;", TRUECALLER_CONTROLS_ENTRY)) {
            val strings = byType.getValue(type).methods.flatMap { it.strings() }
            check("Patch settings" in strings) { "$type does not use the \"Patch settings\" name" }
            check(strings.none { "Heval Controls" in it }) { "$type still shows \"Heval Controls\"" }
        }

        // 2. The registry lists exactly the converted features, with each patch's Manager name and
        // description, on by default only for SWITCHES_ON_BY_DEFAULT (#254: the rest start off; Swap
        // call buttons was already off, owner 2026-11-23), the opt-in controls (default off) and the
        // profile menu switches (default off). They are written in registration (patch execution)
        // order, so the records are compared as a set.
        val expected = HEVAL_FEATURES.map { (name, id, rest) ->
            val patch = allPatches.single { p -> p.name == name && p.compatibility.orEmpty().any { it.packageName == PKG } }
            HevalFeature(id, name, patch.description!!, rest.first, default = id in SWITCHES_ON_BY_DEFAULT, restartRequired = rest.second)
        } + OPT_IN_FEATURES.map { (name, id, category) ->
            val patch = allPatches.single { p -> p.name == name && p.compatibility.orEmpty().any { it.packageName == PKG } }
            // Sign-in is listed under Navigation and behaviour on the Patch settings home (2026-12-19).
            HevalFeature(id, name, patch.description!!, category, default = id in OPT_IN_FEATURES_ON_BY_DEFAULT,
                group = if (id == USE_SMS_VERIFICATION) HevalGroup.NAVIGATION else "")
        } + PROFILE_MENU_FEATURES + PRIVACY_FEATURES + SHOW_CALLER_NUMBER_CONTACTS + BLOCK_NUMBER_PATTERNS + HevalFeature(
            "truecaller.floating_navigation_bar", "Floating navigation bar", "Turns the bottom bar into a floating glass bar.",
            "Tabs & buttons", default = false, restartRequired = true,
        ) + HevalPageFeature(
            FLOATING_BAR_PAGE, "Navigation bar", "Glass, labels and size of the floating navigation bar.",
            "Tabs & buttons", page = "app.template.extension.truecaller.glass.NavigationBarPage",
            dependencies = listOf("truecaller.floating_navigation_bar"), icon = "sliders",
        ) + HevalFeature(
            "truecaller.hide_after_call_missed_contacts", "Also hide after-call for missed calls from contacts",
            "Also hides the after-call screen for missed calls from saved contacts.",
            "Contacts & business", default = false, dependencies = listOf(HIDE_AFTER_CALL_CONTACTS),
        )
        // #254: every patch with a Patch settings switch is selected by default (its switch decides).
        val switchPatches = HEVAL_FEATURES.map { it.first } + OPT_IN_FEATURES.map { it.first } + PROFILE_MENU_PATCH + "Floating navigation bar" + BLOCK_NUMBER_PATTERNS.name
        val notSelected = switchPatches.filter { name ->
            !allPatches.single { p -> p.name == name && p.compatibility.orEmpty().any { it.packageName == PKG } }.default
        }
        check(notSelected.isEmpty()) { "Patch settings feature patches not selected by default: $notSelected" }
        val registry = byType.getValue("${HEVAL_EXTENSION}Registry;").methods.single { it.name == "encoded" }.instructions()
        check(registry.getOrNull(0)?.opcode == Opcode.CONST_STRING_JUMBO && registry.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT) {
            "Registry.encoded() was not rewritten"
        }
        val encoded = registry[0].stringRef()!!.split('\n')
        val wanted = encodeRegistry(expected.map { it.inItsList() }).split('\n')
        check(encoded.first() == wanted.first() && encoded.size == wanted.size && encoded.toSet() == wanted.toSet()) {
            "Registry.encoded() is\n${encoded.joinToString("\n")}\nexpected (any record order)\n${wanted.joinToString("\n")}"
        }

        // 3. Manifest: the non-exported init provider (initOrder 1000) and the non-exported screen.
        val manifestFile = workDir.walkTopDown()
            .firstOrNull { it.name == "AndroidManifest.xml" && it.readText().contains("hevalcontrols") }
            ?: error("no decoded AndroidManifest.xml with Heval Controls under $workDir")
        val manifest = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifestFile).documentElement
        fun elements(tag: String) = manifest.getElementsByTagName(tag).let { list -> (0 until list.length).map { list.item(it) as Element } }
        val provider = elements("provider").single { it.getAttribute("android:name") == "app.template.extension.hevalcontrols.InitProvider" }
        check(provider.getAttribute("android:authorities") == "$PKG.hevalcontrols" && provider.getAttribute("android:exported") == "false" &&
            provider.getAttribute("android:initOrder") == "1000"
        ) { "Heval Controls provider has the wrong authority, exported flag or initOrder" }
        val activity = elements("activity").single { it.getAttribute("android:name") == "app.template.extension.hevalcontrols.ui.HevalControlsActivity" }
        check(activity.getAttribute("android:exported") == "false") { "HevalControlsActivity is exported" }
        check(activity.getAttribute("android:label") == "Patch settings") { "HevalControlsActivity label is ${activity.getAttribute("android:label")}" }

        // 4. The Settings row: CategoriesFragment.onViewCreated passes its root view (p1) to
        // HevalControlsEntry.addRow right after super.onViewCreated.
        val onViewCreated = (byType[CATEGORIES_FRAGMENT] ?: error("$CATEGORIES_FRAGMENT not found"))
            .method("onViewCreated", listOf("Landroid/view/View;", "Landroid/os/Bundle;"))
        val insns = onViewCreated.instructions()
        val superCall = insns.indexOfFirst {
            (it.opcode == Opcode.INVOKE_SUPER || it.opcode == Opcode.INVOKE_SUPER_RANGE) && it.methodRef()?.name == "onViewCreated"
        }
        check(superCall >= 0) { "CategoriesFragment.onViewCreated does not call super.onViewCreated" }
        val p1 = onViewCreated.implementation!!.registerCount - 2 // this, view, state
        val entry = insns.getOrNull(superCall + 1)
        check(entry?.opcode == Opcode.INVOKE_STATIC_RANGE && entry.methodRef()?.definingClass == TRUECALLER_CONTROLS_ENTRY &&
            entry.methodRef()?.name == "addRow" && entry.methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf("Landroid/view/View;") &&
            (entry as RegisterRangeInstruction).startRegister == p1 && entry.registerCount == 1
        ) { "CategoriesFragment.onViewCreated does not call addRow(p1) after super.onViewCreated; got ${entry?.opcode} ${entry?.methodRef()}" }
        check(insns.count { it.methodRef()?.definingClass == TRUECALLER_CONTROLS_ENTRY } == 1) { "addRow is called more than once" }
    }

    @Test
    fun `Truecaller patches unlock premium, remove ads, telemetry, contact upload, update prompts, auto-launch, nags, promotions and optional UI, show caller numbers in the call log, hide its filters, frequent contacts and important senders, and route GMS to MicroG RE`() {
        val root = repoRoot()
        val apk = File(root, "apks/truecaller/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val allPatches = loadAllPatches(newestPatchBundle(root))
        // No Clone package name option (#50): a com.truecaller clone cannot install next to stock.
        val gmsCore = allPatches.single { p ->
            p.name == "GmsCore support" && p.compatibility.orEmpty().any { it.packageName == PKG }
        }
        check("packageName" !in gmsCore.options.keys) { "Truecaller GmsCore support still offers the packageName option" }

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "26.49.9",
            patchNames = setOf(
                "Enable Premium",
                "Disable ads",
                "Disable telemetry",
                "Turn off Ad Campaign Analytics",
                "Privacy defaults",
                "Disable update prompts",
                "Hide Assistant tab",
                "Hide Scam feed",
                "Hide Premium tab",
                "Hide You tab",
                "Hide subscription offers",
                "Hide Blocking tab",
                "Hide Messages tab",
                "Hide family button",
                "Restore classic call log",
                "Use SMS for verification codes",
                "Fix T9 contact search",
                "Hide Wear OS settings",
                "Hide business media",
                "Disable contact upload",
                "Disable auto-launch",
                "Disable nags",
                "Hide promotions",
                "Hide after-call screen for contacts",
                "Show caller number in call log",
                "Hide call log filters",
                "Hide frequently called contacts",
                "Hide important senders",
                "Hide inbox categories",
                "Hide surveys",
                "Swap call answer and decline buttons",
                "Disable call button haptics",
                "Hide poor network warning",
                "Return to call log after calls",
                "Disable Who viewed me",
                "Hide inbox cards",
                "Tap call history to call",
                "Floating navigation bar",
                "Hide Search in Truecaller",
                "Hide ad controls in Privacy Center",
                "Hide Verify on LinkedIn",
                "Plain caller announcement",
                "Hide typing status",
                "Private read receipts",
                "Show the time on older calls",
                "Block number patterns",
                PROFILE_MENU_PATCH,
                "GmsCore support",
                "Spoof signature",
                "Patch settings",
            ),
            allPatches = allPatches,
        )
        assertMountHost(classes, "com.truecaller.ui.FeedbackFormActivity")
        val byType = classes.associateBy { it.type }

        assertHevalControls(byType, allPatches)
        assertEnablePremium(classes, byType)
        assertDisableAds(classes, byType)
        assertDisableTelemetry(classes, byType)
        assertTurnOffAdCampaignAnalytics(classes, byType)
        assertPrivacyDefaults(classes)
        assertAvatarShortcut(byType)
        assertHideSearchInTextMenu(byType)
        assertFloatingNavigationBar(byType)
        assertHideAdControlsRow(classes)
        assertHideLinkedInVerify(classes, byType)
        assertDisableUpdatePrompts(classes)
        assertFeatureToggles(classes)
        assertYouTabSwitch(classes)
        assertReferralGate(classes)
        assertFeedbackCardGates(classes)
        assertSurveyGate(classes)
        assertCallerIdBannerGate(classes)
        assertWhatsAppCallsPromoGate(classes)
        assertHiddenTabs(classes)
        assertHideMessagesTab(classes)
        assertHiddenSettingsRows(classes)
        assertHideSubscriptionOffers(classes, byType)
        assertToggleOverrides(classes)
        assertDriveBackupErrorLogged(classes)
        assertHideAfterCallConfigGetters(classes)
        assertHideAfterCallSavedContacts(classes, byType)
        assertPromoCooldownReads(classes)
        assertClassicCallLogSwipe(classes, byType)
        assertUseSmsVerification(classes)
        assertFixT9ContactSearch(classes, byType)
        assertHideBusinessMedia(classes)
        assertDisableContactUpload(classes)
        assertShowCallerNumber(classes, byType, apk)
        assertHideCallLogFilters(classes, byType)
        assertHideListItems(classes)
        assertHideInboxCategories(classes, byType, allPatches)
        assertHideInboxCards(classes, allPatches)
        assertTapCallHistoryToCall(classes)
        assertSwapCallButtons(classes, byType)
        assertDisableCallButtonHaptics(classes, byType)
        assertHidePoorNetworkWarning(classes, apk)
        assertHideProfileMenuItems(classes, byType, allPatches, apk)
        // onGetCredential tests isAvailableOnDevice(int) in this build, so the routing applies.
        // The contact editor's account type sites keep "com.google" (#187); assertContactEditorKeepsGoogleAccountType
        // pins exactly which methods those are.
        assertGmsCoreSupport(
            classes, workDir, PKG, TRUECALLER_INIT, SIGNATURE_SHA1, expectCredentialRouting = true,
            keepsGoogleAccountType = { _, m ->
                val strings = m.strings()
                "phoneAccount" in strings || ("account_type" in strings && "account_name" in strings) ||
                    (m.returnType == "Ljava/util/ArrayList;" && m.parameterTypes.isEmpty() &&
                        m.instructions().any { it.methodRef()?.name == "getAccountsByType" })
            },
        )
        assertSpoofSignature(classes, PKG, SIGNATURE_SHA1)
        assertContactEditorKeepsGoogleAccountType(classes)
    }

    /**
     * #187: the shared GmsCore string rewrite turns the exact "com.google" account type into
     * "app.morphe". The contact editor's "Save to" list (getAccountsByType("com.google") returning an
     * ArrayList) and its default-account mapper ("phoneAccount" next to "com.google") must keep the real
     * Google account type, or no Google account is found and saving can fail. Every other
     * getAccountsByType caller (Google sign-in, backup) keeps the rewrite. On a build where the rewrite
     * hit the contact editor, the two exempt methods would hold "app.morphe" and no "com.google", so
     * these checks fail there.
     */
    private fun assertContactEditorKeepsGoogleAccountType(classes: List<ClassDef>) {
        fun Method.callsGetAccountsByType() = instructions().any {
            it.methodRef()?.let { c -> c.definingClass == "Landroid/accounts/AccountManager;" && c.name == "getAccountsByType" } == true
        }
        val vendor = "app.morphe"

        // 1. The list builder keeps "com.google" and still calls getAccountsByType.
        val (listClass, list) = classes.singleMethod("contact editor Google accounts list") { _, m ->
            m.returnType == "Ljava/util/ArrayList;" && m.parameterTypes.isEmpty() && m.callsGetAccountsByType() &&
                m.strings().any { it == "com.google" || it == vendor }
        }
        val listLabel = "${listClass.type}.${list.name}"
        check("com.google" in list.strings() && vendor !in list.strings()) {
            "$listLabel (contact editor accounts) lost its \"com.google\" account type: ${list.strings()}"
        }

        // 2. The default-account mapper sits in the same class (it also holds "phoneAccount") and keeps it.
        val (mapperClass, mapper) = classes.singleMethod("contact editor default account mapper") { _, m ->
            m.returnType == "Ljava/lang/Object;" && "phoneAccount" in m.strings() &&
                m.strings().any { it == "com.google" || it == vendor }
        }
        check(mapperClass.type == listClass.type) { "the default account mapper is in ${mapperClass.type}, not ${listClass.type}" }
        check("com.google" in mapper.strings() && vendor !in mapper.strings()) {
            "${mapperClass.type}.${mapper.name} (default account mapper) lost its \"com.google\": ${mapper.strings()}"
        }

        // 3. The contact details loader (a merged coroutine case that reads the contacts provider's
        // account_type / account_name columns) keeps it too.
        val (readerClass, reader) = classes.singleMethod("contact account type reader") { _, m ->
            m.returnType == "Ljava/lang/Object;" && "account_type" in m.strings() && "account_name" in m.strings() &&
                m.strings().any { it == "com.google" || it == vendor }
        }
        check("com.google" in reader.strings() && vendor !in reader.strings()) {
            "${readerClass.type}.${reader.name} (contact account reader) lost its \"com.google\": ${reader.strings()}"
        }

        // 4. The sign-in / backup lookups (GET_ACCOUNTS permission check, then getAccountsByType) are
        // still rewritten: at least one exists, every one holds the vendor type and none "com.google".
        val signIn = classes.methodsWhere { _, m ->
            "android.permission.GET_ACCOUNTS" in m.strings() && m.callsGetAccountsByType()
        }
        check(signIn.isNotEmpty()) { "no GET_ACCOUNTS + getAccountsByType site found" }
        for ((cls, m) in signIn) {
            check(vendor in m.strings() && "com.google" !in m.strings()) {
                "${cls.type}.${m.name} (sign-in/backup account lookup) is not rewritten to $vendor: ${m.strings()}"
            }
        }
        // 5. No other getAccountsByType caller still holds "com.google" (library sites are rewritten too).
        val leftovers = classes.methodsWhere { cls, m ->
            !(cls.type == listClass.type && m == list) && m.callsGetAccountsByType() && "com.google" in m.strings()
        }
        check(leftovers.isEmpty()) { "getAccountsByType callers still holding \"com.google\": ${leftovers.map { (c, m) -> "${c.type}.${m.name}" }}" }
    }

    /**
     * Tap call history to call: in the revamped call log's event dispatcher (found by its instance-of
     * ItemClick plus a ViewProfile construction), the ItemClick case's selection branch (if-eqz up to
     * 26.45.5, if-nez since 26.46.7) is preceded by the gate and a (id, false) call of the view model's
     * call method, which then jumps to the case's exit (the selection-mode path), so ViewProfile is skipped.
     */
    private fun assertTapCallHistoryToCall(classes: List<ClassDef>) {
        val label = "Tap call history to call"
        val string = "Ljava/lang/String;"
        val itemClick = classes.singleMethod("ItemClick toString") { _, m ->
            m.name == "toString" && m.strings().any { it.startsWith("ItemClick(id=") }
        }.first.type
        val viewProfiles = classes.filter { cls ->
            cls.methods.any { m -> m.name == "toString" && m.strings().any { it.startsWith("ViewProfile(normalisedNumber=") } }
        }.map { it.type }.toSet()
        check(viewProfiles.isNotEmpty()) { "no ViewProfile class" }
        val (viewModel, callMethod) = classes.singleMethod("call log call method") { _, m ->
            m.returnType == "V" && m.params() == listOf(string, "Z") &&
                m.instructions().any { it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.name == "CALLBACK" }
        }
        val (dispatcherClass, dispatcher) = classes.singleMethod("call log event dispatcher") { _, m ->
            m.name == "invoke" && m.returnType == "Ljava/lang/Object;" && m.params() == listOf("Ljava/lang/Object;") &&
                m.instructions().let { insns ->
                    insns.any { it.opcode == Opcode.INSTANCE_OF && it.typeRef() == itemClick } &&
                        insns.any { it.opcode == Opcode.NEW_INSTANCE && it.typeRef() in viewProfiles }
                }
        }
        val where = "${dispatcherClass.type}.${dispatcher.name}"
        val insns = dispatcher.instructions()
        val test = insns.indexOfFirst { it.opcode == Opcode.INSTANCE_OF && it.typeRef() == itemClick }
        val caseEnd = (test + 1 until insns.size).first { insns[it].opcode == Opcode.INSTANCE_OF }
        val selectionCall = (test + 1 until caseEnd).first { index ->
            val call = insns[index].methodRef()
            insns[index].opcode == Opcode.INVOKE_VIRTUAL && call?.definingClass == viewModel.type &&
                call.returnType == "Z" && call.params() == listOf(string)
        }
        val selection = (insns[selectionCall + 1] as OneRegisterInstruction).registerA
        val invoke = insns[selectionCall] as FiveRegisterInstruction
        check(insns[selectionCall + 1].opcode == Opcode.MOVE_RESULT) { "$where: the selection result is not kept" }

        // if-nez selection -> the original if-eqz (selection mode keeps the stock branch).
        val original = selectionCall + 10
        check(insns[selectionCall + 2].opcode == Opcode.IF_NEZ && (insns[selectionCall + 2] as OneRegisterInstruction).registerA == selection &&
            insns.branchTarget(selectionCall + 2) == original
        ) { "$where: the selection result is not tested for the stock path before the gate" }
        // The gate: isEnabled(feature) on the same register, if-eqz -> the original if-eqz.
        check(assertGate(dispatcher, TAP_CALL_HISTORY, where, at = selectionCall + 3) == original) { "$where: the feature gate does not fall back to the stock branch" }
        check((insns[selectionCall + 3] as OneRegisterInstruction).registerA == selection) { "$where: the gate uses another register than the selection result" }
        // const/4 selection, 0; view model.call(id, selection) with the selection check's receiver and id.
        check(insns[selectionCall + 7].opcode == Opcode.CONST_4 && (insns[selectionCall + 7] as OneRegisterInstruction).registerA == selection &&
            (insns[selectionCall + 7] as NarrowLiteralInstruction).narrowLiteral == 0
        ) { "$where: the call does not pass false" }
        val invokeD = insns[selectionCall + 8]
        check(invokeD.opcode == Opcode.INVOKE_VIRTUAL && invokeD.methodRef()?.definingClass == viewModel.type && invokeD.methodRef()?.name == callMethod.name &&
            invokeD.methodRef()?.params() == listOf(string, "Z") &&
            (invokeD as FiveRegisterInstruction).let { it.registerC == invoke.registerC && it.registerD == invoke.registerD && it.registerE == selection }
        ) { "$where: the gate does not call ${callMethod.name}(id, false) on the call log view model" }
        // The stock branch faces either way: up to 26.45.5 `if-eqz sel, :lookup; goto :exit; :lookup`, since
        // 26.46.7 `if-nez sel, :exit; <lookup>`. Either way the exit is the selection-true path's target.
        val stock = insns[original]
        check((stock.opcode == Opcode.IF_EQZ || stock.opcode == Opcode.IF_NEZ) && (stock as OneRegisterInstruction).registerA == selection) {
            "$where: the stock branch on the selection result is gone"
        }
        val exit = if (stock.opcode == Opcode.IF_EQZ) {
            check(insns[original + 1].opcode in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32) && insns.branchTarget(original) == original + 2) {
                "$where: the stock if-eqz is not followed by the exit goto"
            }
            insns.branchTarget(original + 1)
        } else {
            insns.branchTarget(original)
        }
        // Then it jumps to the case's exit, where the stock case goes when selecting.
        check(insns[selectionCall + 9].opcode == Opcode.GOTO_16 && insns.branchTarget(selectionCall + 9) == exit) {
            "$where: the call does not jump to the case's exit"
        }
        // The stock path still builds ViewProfile in this case (after the branch's target, before the next event type).
        val profile = (original + 1 until insns.size).firstOrNull { insns[it].opcode == Opcode.INSTANCE_OF || (insns[it].opcode == Opcode.NEW_INSTANCE && insns[it].typeRef() in viewProfiles) }
        check(profile != null && insns[profile].opcode == Opcode.NEW_INSTANCE) { "$where: the ItemClick case no longer builds ViewProfile for the stock path" }
        // The call method is untouched.
        check(callMethod.instructions().none { it.methodRef()?.definingClass == HEVAL_SETTINGS_CLASS }) { "${callMethod.name} was changed" }
    }

    private fun assertEnablePremium(classes: List<ClassDef>, byType: Map<String, ClassDef>) {
        // 1. Tier getter ("premiumLevel") returns GOLD.
        val (store, tier) = classes.singleMethod("premiumLevel tier getter") { _, m ->
            m.returnType == PREMIUM_TIER_TYPE && m.parameterTypes.isEmpty() && "premiumLevel" in m.strings()
        }
        assertReturnsGold(tier, "${store.type}.${tier.name}() (tier)")

        // 2. The plain isPremium getter in the same class; the grace-period getter is untouched.
        val isPremium = store.methods.single {
            it.returnType == "Z" && it.parameterTypes.isEmpty() &&
                "isPremiumExpired" in it.strings() && "isInGracePeriod" !in it.strings()
        }
        assertForcedBoolean(isPremium, expected = true, label = "${store.type}.${isPremium.name}() (isPremium)")
        val grace = store.methods.single { "isInGracePeriod" in it.strings() && it.returnType == "Z" }
        check(grace.instructions().first().opcode != Opcode.CONST_4) { "${store.type}.${grace.name}() (grace period) was changed" }

        // 3. Static PremiumFeatureStatus == INCLUDED check.
        val (gateClass, gate) = classes.singleMethod("PremiumFeatureStatus gate") { _, m ->
            m.returnType == "Z" && m.params() == listOf(PREMIUM_FEATURE_STATUS) && AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.instructions().any { it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.name == "INCLUDED" }
        }
        assertForcedBoolean(gate, expected = true, label = "${gateClass.type}.${gate.name}(PremiumFeatureStatus)")

        // 4. isFeatureAvailable(feature, refresh): true at once for the device-checked features;
        // CALL_ASSISTANT and FAMILY_SHARING (both only work through Truecaller's servers) return
        // false at once, so the premium UI does not offer them as unlocked. The stock check
        // (with the server's kill-switch list) stays below the early returns, unreached.
        val (featureClass, feature) = classes.singleMethod("feature availability check") { _, m ->
            m.returnType == "Z" && m.params() == listOf(PREMIUM_FEATURE, "Z") && "disabledPremiumFeatures" in m.strings()
        }
        val featureLabel = "${featureClass.type}.${feature.name}(PremiumFeature, Z)"
        val featureInsns = feature.instructions()
        val featureP1 = feature.implementation!!.registerCount - 2 // this + feature + Z
        for ((index, constant) in listOf(0 to "CALL_ASSISTANT", 2 to "FAMILY_SHARING")) {
            val get = featureInsns.getOrNull(index)
            check(get?.opcode == Opcode.SGET_OBJECT && get.fieldRef()?.definingClass == PREMIUM_FEATURE && get.fieldRef()?.name == constant) {
                "$featureLabel does not load PremiumFeature.$constant at $index; got ${get?.opcode} ${get?.fieldRef()}"
            }
            val branch = featureInsns[index + 1]
            check(branch.opcode == Opcode.IF_EQ && (branch as TwoRegisterInstruction).registerA == featureP1 &&
                branch.registerB == (get as OneRegisterInstruction).registerA) {
                "$featureLabel does not compare p1 with PremiumFeature.$constant"
            }
            // Both server-backed branches reach the false return at 6, before the stock code.
            check(featureInsns.branchTarget(index + 1) == 6) { "$featureLabel: the $constant branch does not reach the server-backed false return" }
        }
        val forced = featureInsns.getOrNull(4)
        check(forced?.opcode == Opcode.CONST_4 && (forced as NarrowLiteralInstruction).narrowLiteral == 1 &&
            featureInsns.getOrNull(5)?.opcode == Opcode.RETURN &&
            (featureInsns[5] as OneRegisterInstruction).registerA == (forced as OneRegisterInstruction).registerA
        ) { "$featureLabel does not return true for the other features" }
        val unavailable = featureInsns.getOrNull(6)
        check(unavailable?.opcode == Opcode.CONST_4 && (unavailable as NarrowLiteralInstruction).narrowLiteral == 0 &&
            featureInsns.getOrNull(7)?.opcode == Opcode.RETURN &&
            (featureInsns[7] as OneRegisterInstruction).registerA == (unavailable as OneRegisterInstruction).registerA
        ) { "$featureLabel does not return false for the server-backed features" }
        check(featureInsns.drop(8).any { it.stringRef() == "disabledPremiumFeatures" }) { "$featureLabel lost its stock check" }

        // 5. PremiumState constructor: const/16 p1, 0x1 and sget-object p2, GOLD before anything else.
        val stateClass = classes.single { cls -> cls.methods.any { m -> m.strings().any { it.startsWith("PremiumState(isPremium=") } } }
        val constructor = stateClass.method(
            "<init>",
            listOf(
                "Z", PREMIUM_TIER_TYPE, "Lcom/truecaller/premium/data/ProductKind;",
                "Lcom/truecaller/premium/data/PremiumScope;", "Lcom/truecaller/premium/data/InsuranceState;",
            ),
        )
        val p1 = constructor.implementation!!.registerCount - 5 // this + 5 single-register parameters
        val insns = constructor.instructions()
        val first = insns.getOrNull(0)
        check(
            first?.opcode == Opcode.CONST_16 && (first as OneRegisterInstruction).registerA == p1 &&
                (first as NarrowLiteralInstruction).narrowLiteral == 1
        ) { "${stateClass.type}.<init> does not start with const/16 p1, 0x1; got ${first?.opcode}" }
        val second = insns.getOrNull(1)
        check(
            second?.opcode == Opcode.SGET_OBJECT && (second as OneRegisterInstruction).registerA == p1 + 1 &&
                second.fieldRef()?.definingClass == PREMIUM_TIER_TYPE && second.fieldRef()?.name == "GOLD"
        ) { "${stateClass.type}.<init> does not set p2 to GOLD second; got ${second?.opcode} ${second?.fieldRef()}" }

        // 6. The subscription worker returns a fresh no-arg Result (Failure in this build) at once.
        val result = listOf("Success {mOutputData=", "Failure {mOutputData=").map { text ->
            classes.single { cls -> cls.methods.any { m -> m.name == "toString" && text in m.strings() } }
        }.first { cls -> cls.methods.any { it.name == "<init>" && it.parameterTypes.isEmpty() } }
        val doWork = (byType[SUBSCRIPTION_WORKER] ?: error("$SUBSCRIPTION_WORKER not found")).methods.single { it.name == "doWork" }
        val work = doWork.instructions()
        check(work.getOrNull(0)?.opcode == Opcode.NEW_INSTANCE &&
            ((work[0] as ReferenceInstruction).reference as TypeReference).type == result.type) {
            "doWork does not start with new-instance ${result.type}; got ${work.getOrNull(0)?.opcode}"
        }
        val init = work.getOrNull(1)?.methodRef()
        check(work.getOrNull(1)?.opcode == Opcode.INVOKE_DIRECT && init?.definingClass == result.type && init.name == "<init>" &&
            init.parameterTypes.isEmpty()) { "doWork does not construct ${result.type}; got $init" }
        check(work.getOrNull(2)?.opcode == Opcode.RETURN_OBJECT) { "doWork does not return the Result at once" }

        // 7. The premium status sync writer returns Unit before storing anything or sending the
        // PremiumStatusUpdate event.
        val (writerClass, writer) = classes.singleMethod("premium status writer") { _, m ->
            m.returnType == "Ljava/lang/Object;" && m.parameterTypes.size == 2 &&
                m.strings().containsAll(listOf("premiumHadPremiumBefore", "entitledCatalogItemIds"))
        }
        val writerInsns = writer.instructions()
        val unit = writerInsns.getOrNull(0)
        check(unit?.opcode == Opcode.SGET_OBJECT && unit.fieldRef()?.definingClass == "Lkotlin/Unit;" &&
            unit.fieldRef()?.type == "Lkotlin/Unit;") {
            "${writerClass.type}.${writer.name} does not load kotlin.Unit first; got ${unit?.opcode} ${unit?.fieldRef()}"
        }
        val ret = writerInsns.getOrNull(1)
        check(ret?.opcode == Opcode.RETURN_OBJECT && (ret as OneRegisterInstruction).registerA == (unit as OneRegisterInstruction).registerA) {
            "${writerClass.type}.${writer.name} does not return Unit at once"
        }

        // 8. Premium tab (#77): the tab's state chooser (builds the Entitled and Paywall states, reads
        // "isSubscriptionOnHoldOrPaused" and a PremiumLaunchContext.Static constant) overwrites its one
        // isPremium result with false right after the move-result, before the branch that reads it,
        // so the tab shows the plans. The isPremium getter itself stays forced true (step 2).
        fun stateType(prefix: String) = classes.single { cls ->
            cls.methods.any { m -> m.name == "toString" && m.strings().any { it.startsWith(prefix) } }
        }.type
        val states = listOf(stateType("Entitled(subscriptionFetchResult="), stateType("Paywall(subscriptionFetchResult="))
        val (chooserClass, chooser) = classes.singleMethod("Premium tab state chooser") { _, m ->
            m.returnType == "Ljava/lang/Object;" && m.parameterTypes.size == 1 && "isSubscriptionOnHoldOrPaused" in m.strings() &&
                m.instructions().any {
                    it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.type == "Lcom/truecaller/premium/PremiumLaunchContext\$Static;"
                } &&
                states.all { state ->
                    m.instructions().any { it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == state }
                }
        }
        val chooserLabel = "${chooserClass.type}.${chooser.name} (Premium tab state chooser)"
        val chooserInsns = chooser.instructions()
        val premiumReads = chooserInsns.indices.filter { index ->
            chooserInsns[index].methodRef()?.let { it.definingClass == store.type && it.name == isPremium.name && it.parameterTypes.isEmpty() } == true
        }
        check(premiumReads.size == 1) { "$chooserLabel reads isPremium ${premiumReads.size} times, expected 1" }
        val read = premiumReads.single()
        val premiumResult = chooserInsns[read + 1]
        check(premiumResult.opcode == Opcode.MOVE_RESULT) { "$chooserLabel: no move-result after isPremium; got ${premiumResult.opcode}" }
        val premiumRegister = (premiumResult as OneRegisterInstruction).registerA
        val notPremium = chooserInsns.getOrNull(read + 2)
        check(notPremium?.opcode == Opcode.CONST_16 && (notPremium as OneRegisterInstruction).registerA == premiumRegister &&
            (notPremium as NarrowLiteralInstruction).narrowLiteral == 0) {
            "$chooserLabel does not overwrite the isPremium result v$premiumRegister with false; got ${notPremium?.opcode}"
        }
        val decision = chooserInsns.getOrNull(read + 3)
        check(decision?.opcode == Opcode.IF_EQZ && (decision as OneRegisterInstruction).registerA == premiumRegister) {
            "$chooserLabel: the isPremium branch does not follow the forced false; got ${decision?.opcode}"
        }
    }

    private fun assertDisableAds(classes: List<ClassDef>, byType: Map<String, ClassDef>) {
        fun require(type: String) = byType[type] ?: error("$type not found")

        // Banner and native binds: the holder types are derived the same way the patch does.
        val switchView = require(ADS_SWITCH_VIEW)
        val bannerHolder = switchView.methods.single {
            it.returnType == "V" && it.params().size == 2 && it.params()[1] == AD_LAYOUT_TYPE
        }.params().first()
        val container = require(ADS_CONTAINER)
        val light = require(ADS_CONTAINER_LIGHT)
        val layoutConfig = container.methods.first {
            it.returnType == "V" && it.params().size >= 2 && it.params().first() == bannerHolder
        }.params()[1]
        val nativeHolders = (container.methods + light.methods).map { it.params() }
            .filter { it.size >= 2 && it[1] == layoutConfig && it[0] != bannerHolder }.map { it.first() }.toSet()
        check(nativeHolders.isNotEmpty()) { "no native ad holder type found" }
        val adTypes = nativeHolders + bannerHolder + AD_LAYOUT_TYPE

        var banner = 0
        var native = 0
        for (cls in listOf(container, light, switchView)) {
            val binds = cls.methods.filter { m ->
                m.returnType == "V" && m.name != "<init>" && !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.params().firstOrNull()?.startsWith("L") == true && m.params().any { it in adTypes }
            }
            check(binds.isNotEmpty()) { "no ad bind method in ${cls.type}" }
            for (bind in binds) {
                val label = "${cls.type}.${bind.name}(${bind.params().joinToString()})"
                val p0 = bind.implementation!!.registerCount - bind.params().sumOf { if (it == "J" || it == "D") 2 else 1 } - 1
                val insns = bind.instructions()
                val gone = insns.getOrNull(0)
                check(gone?.opcode == Opcode.CONST_16 && (gone as OneRegisterInstruction).registerA == p0 + 1 &&
                    (gone as NarrowLiteralInstruction).narrowLiteral == 8) { "$label does not start with const/16 p1, 0x8" }
                val set = insns.getOrNull(1)
                check(set?.opcode == Opcode.INVOKE_VIRTUAL_RANGE && set.methodRef()?.name == "setVisibility" &&
                    (set as RegisterRangeInstruction).startRegister == p0 && set.registerCount == 2) {
                    "$label does not call setVisibility(p0, GONE); got ${set?.opcode} ${set?.methodRef()}"
                }
                check(insns.getOrNull(2)?.opcode == Opcode.RETURN_VOID) { "$label does not return after hiding" }
                if (bannerHolder in bind.params()) banner++
                if (bind.params().any { it in nativeHolders }) native++
            }
        }
        check(banner >= 3 && native >= 4) { "only $banner banner and $native native bind methods patched" }
        // AdsSwitchView's position helper c(I)V is left alone.
        val position = switchView.methods.single { it.returnType == "V" && it.params() == listOf("I") }
        check(position.instructions().first().opcode != Opcode.CONST_16) { "AdsSwitchView.${position.name}(I) was changed" }

        // Interstitials: the manager's "featureInterstitialAd" check returns false, so placements
        // run the user's action at once.
        val (gateClass, gate) = classes.singleMethod("interstitial ads check") { _, m ->
            m.returnType == "Z" && m.parameterTypes.isEmpty() && "featureInterstitialAd" in m.strings()
        }
        assertForcedBoolean(gate, expected = false, label = "${gateClass.type}.${gate.name}() (featureInterstitialAd)")

        // Ads V2 placements: the (AdPlacement, continuation) check returns Boolean.FALSE at once, which
        // also drops the call log's "Upgrade for an ad-free experience" placeholder row.
        val (placementClass, placement) = classes.singleMethod("Ads V2 placement check") { _, m ->
            m.returnType == "Ljava/lang/Object;" && m.params().size == 2 && m.params().first() == AD_PLACEMENT &&
                "featureAdsV2OnClList" in m.strings()
        }
        val placementInsns = placement.instructions()
        val no = placementInsns.getOrNull(0)
        check(no?.opcode == Opcode.SGET_OBJECT && no.fieldRef()?.definingClass == "Ljava/lang/Boolean;" && no.fieldRef()?.name == "FALSE" &&
            placementInsns.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT &&
            (placementInsns[1] as OneRegisterInstruction).registerA == (no as OneRegisterInstruction).registerA
        ) { "${placementClass.type}.${placement.name}(AdPlacement, ...) does not return Boolean.FALSE at once; got ${no?.opcode} ${no?.fieldRef()}" }

        // The master "ads allowed" check (the only ()Z method reading both strings) returns false.
        val (allowedClass, allowed) = classes.singleMethod("ads allowed check") { _, m ->
            m.returnType == "Z" && m.parameterTypes.isEmpty() && m.strings().containsAll(listOf("qaForceAds", "adsDisabledUntil"))
        }
        assertForcedBoolean(allowed, expected = false, label = "${allowedClass.type}.${allowed.name}() (ads allowed)")

        // Only the app-open loading screen still finishes right after super.onCreate; the
        // interstitial activities, which deliver the pending action or reward, are untouched.
        for ((type, finishes) in listOf(
            "Lcom/truecaller/ads/interstitial/AdAppOpeningActivity;" to true,
            "Lcom/truecaller/ads/interstitial/AdInterstitialActivity;" to false,
            "Lcom/truecaller/ads/adsrouter/ui/interstitial/AdRouterInterstitialActivity;" to false,
        )) {
            val insns = require(type).method("onCreate", listOf("Landroid/os/Bundle;")).instructions()
            val superCall = insns.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER && it.methodRef()?.name == "onCreate" }
            check(superCall >= 0) { "$type.onCreate does not call super.onCreate" }
            val finish = insns.getOrNull(superCall + 1)
            val finished = finish?.opcode == Opcode.INVOKE_VIRTUAL_RANGE && finish.methodRef()?.name == "finish" &&
                finish.methodRef()?.definingClass == "Landroid/app/Activity;"
            check(finished == finishes) {
                "$type.onCreate ${if (finishes) "does not finish()" else "still finishes"} right after super.onCreate; got ${finish?.opcode} ${finish?.methodRef()}"
            }
            if (finishes) {
                check(insns.getOrNull(superCall + 2)?.opcode == Opcode.RETURN_VOID) { "$type.onCreate does not return after finish()" }
            }
        }
    }

    private fun assertDisableTelemetry(classes: List<ClassDef>, byType: Map<String, ClassDef>) {
        val tracker = byType["Lcom/truecaller/analytics/technical/AppStartTracker;"] ?: error("AppStartTracker not found")
        assertReturnsEarlyVoid(tracker.method("enableTracking", emptyList()), label = "AppStartTracker.enableTracking()")

        val cleverTap = classes.filter { "Lcom/truecaller/clevertap/CleverTapManager;" in it.interfaces }
        check(cleverTap.isNotEmpty()) { "no CleverTapManager implementation found" }
        for (cls in cleverTap) {
            assertReturnsEarlyVoid(cls.method("push", listOf("Ljava/lang/String;")), label = "${cls.type}.push(String)")
            assertReturnsEarlyVoid(
                cls.method("push", listOf("Ljava/lang/String;", "Ljava/util/Map;")),
                label = "${cls.type}.push(String, Map)",
            )
        }

        val appsFlyer = classes.filter { it.superclass == "Lcom/appsflyer/AppsFlyerLib;" }
        check(appsFlyer.isNotEmpty()) { "no AppsFlyerLib subclass found" }
        for (cls in appsFlyer) {
            val starts = cls.methods.filter { it.name == "start" && it.params().firstOrNull() == "Landroid/content/Context;" }
            check(starts.any { it.params().size == 1 }) { "${cls.type} has no start(Context)" }
            starts.forEach { assertReturnsEarlyVoid(it, label = "${cls.type}.start(${it.params().joinToString()})") }
        }

        // Every getBoolean("featureCleverTap", ...) read outside the QA menu is zeroed right after
        // its move-result (SDK init + second gate, CRM push handler, refresh work action).
        val cleverTapReads = forcedReads(classes, CLEVERTAP_FEATURE_KEY, skipPrefix = "Lcom/truecaller/qa/", isRead = {
            it.definingClass == "Landroid/content/SharedPreferences;" && it.name == "getBoolean"
        }) { forced, result ->
            (forced.opcode == Opcode.CONST_4 || forced.opcode == Opcode.CONST_16) &&
                (forced as OneRegisterInstruction).registerA == result && (forced as NarrowLiteralInstruction).narrowLiteral == 0
        }
        check(cleverTapReads >= 4) { "only $cleverTapReads featureCleverTap reads forced to false, expected at least 4" }

        // Firebase Analytics: the measurement config's Boolean get(key) reads deactivated = TRUE and
        // advertising ID collection = FALSE right after its move-result-object.
        val isConfigRead: (MethodReference) -> Boolean = {
            it.returnType == "Ljava/lang/Boolean;" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
        }
        fun loadsBoolean(name: String): (Instruction, Int) -> Boolean = { forced, result ->
            forced.opcode == Opcode.SGET_OBJECT && (forced as OneRegisterInstruction).registerA == result &&
                forced.fieldRef()?.definingClass == "Ljava/lang/Boolean;" && forced.fieldRef()?.name == name
        }
        val deactivated = forcedReads(classes, "firebase_analytics_collection_deactivated", isRead = isConfigRead, isForced = loadsBoolean("TRUE"))
        check(deactivated >= 1) { "firebase_analytics_collection_deactivated is not forced to TRUE" }
        val adid = forcedReads(classes, "google_analytics_adid_collection_enabled", isRead = isConfigRead, isForced = loadsBoolean("FALSE"))
        check(adid >= 2) { "only $adid google_analytics_adid_collection_enabled reads forced to FALSE, expected 2" }

        // Crashlytics: every ()Z getter of the data collection arbiter returns false.
        val arbiters = classes.filter { cls ->
            cls.methods.any { CRASHLYTICS_COLLECTION_KEY in it.strings() } &&
                cls.methods.any { "Crashlytics automatic data collection " in it.strings() }
        }
        check(arbiters.size == 1) { "expected one Crashlytics data collection arbiter, found ${arbiters.map { it.type }}" }
        val getters = arbiters.single().methods.filter { it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null }
        check(getters.isNotEmpty()) { "${arbiters.single().type} has no ()Z getter" }
        getters.forEach { assertForcedBoolean(it, expected = false, label = "${arbiters.single().type}.${it.name}() (Crashlytics collection)") }

        // Firebase Sessions: the manifest override getter returns Boolean.FALSE at once.
        val (sessionsClass, sessions) = classes.singleMethod("Firebase Sessions enabled override") { _, m ->
            m.returnType == "Ljava/lang/Boolean;" && m.parameterTypes.isEmpty() && "firebase_sessions_enabled" in m.strings() &&
                m.instructions().any { it.methodRef()?.definingClass == "Landroid/os/BaseBundle;" && it.methodRef()?.name == "getBoolean" }
        }
        val sessionsInsns = sessions.instructions()
        check(sessionsInsns.getOrNull(0)?.let { loadsBoolean("FALSE")(it, (it as? OneRegisterInstruction)?.registerA ?: -1) } == true &&
            sessionsInsns.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT &&
            (sessionsInsns[1] as OneRegisterInstruction).registerA == (sessionsInsns[0] as OneRegisterInstruction).registerA
        ) { "${sessionsClass.type}.${sessions.name}() does not return Boolean.FALSE at once" }

        // The switches are bytecode-only: the manifest keeps its stock Crashlytics flag and gains none.
        val manifest = workDir.walkTopDown()
            .filter { it.name == "AndroidManifest.xml" }
            .map { it.readText() }
            .firstOrNull { it.contains("package=\"$PKG\"") && it.contains("<application") }
            ?: error("no decoded $PKG AndroidManifest.xml under $workDir")
        check(Regex("""android:name="firebase_crashlytics_collection_enabled"\s+android:value="true"""").containsMatchIn(manifest) &&
            "firebase_analytics_collection_deactivated" !in manifest && "firebase_sessions_enabled" !in manifest
        ) { "Disable telemetry changed the Firebase manifest meta-data" }
        // Step 8, the reporting toggles (TELEMETRY_TOGGLE_KEYS), is checked in assertToggleOverrides.

        // Step 9: the first-party analytics tracker, found like the patch does (its constructor names
        // the coroutine "Analytics" and the class is a CoroutineScope), drops every event.
        val (trackerClass, _) = classes.singleMethod("first-party analytics tracker constructor") { cls, m ->
            m.name == "<init>" && "Analytics" in m.strings() &&
                m.instructions().count { it.methodRef()?.definingClass == "Lkotlin/coroutines/CoroutineContext;" && it.methodRef()?.name == "plus" } >= 2 &&
                cls.methods.any { it.name == "getCoroutineContext" && it.parameterTypes.isEmpty() }
        }
        val trackerMethods = trackerClass.methods.filter { it.implementation != null && !AccessFlags.STATIC.isSet(it.accessFlags) }
        val suspendTrack = trackerMethods.single {
            it.returnType == "Ljava/lang/Object;" && it.params().size == 2 && it.params()[0].startsWith("L") && !it.params()[0].startsWith("Ljava/")
        }
        val eventType = suspendTrack.params()[0]
        val track = trackerMethods.single { it.returnType == "V" && it.params() == listOf(eventType) }
        val dispatch = trackerMethods.single { m ->
            m.returnType == "V" && m.params().size == 1 && m.params()[0] != eventType && m.instructions().any {
                it.methodRef()?.let { c -> c.definingClass == trackerClass.type && c.name == track.name && c.parameterTypes.map(CharSequence::toString) == listOf(eventType) } == true
            }
        }
        assertReturnsEarlyVoid(track, label = "${trackerClass.type}.${track.name}($eventType) (track)")
        assertReturnsEarlyVoid(dispatch, label = "${trackerClass.type}.${dispatch.name}(${dispatch.params().single()}) (dispatch)")
        // The suspending track(event) returns the Unit singleton at once; the stock body follows untouched.
        val suspendLabel = "${trackerClass.type}.${suspendTrack.name}($eventType, ...) (suspending track)"
        val suspendInsns = suspendTrack.instructions()
        val unit = suspendInsns.getOrNull(0)
        check(unit?.opcode == Opcode.SGET_OBJECT && unit.fieldRef()?.definingClass == "Lkotlin/Unit;" && unit.fieldRef()?.type == "Lkotlin/Unit;" &&
            suspendInsns.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT &&
            (suspendInsns[1] as OneRegisterInstruction).registerA == (unit as OneRegisterInstruction).registerA
        ) { "$suspendLabel does not return Unit at once" }
        // p1 (the event) is the register overwritten: this + event + continuation are the last three.
        check(unit.registerA == suspendTrack.implementation!!.registerCount - 2) { "$suspendLabel overwrites v${unit.registerA}, not p1" }
        val unitField = byType["Lkotlin/Unit;"]?.fields?.single { it.type == "Lkotlin/Unit;" && AccessFlags.STATIC.isSet(it.accessFlags) }
        check(unit.fieldRef()?.name == unitField?.name) { "$suspendLabel loads ${unit.fieldRef()?.name}, not the Unit instance field ${unitField?.name}" }
        if (StockMethods.available) {
            val stock = StockMethods.find(suspendTrack) ?: error("$suspendLabel has no stock counterpart")
            check(suspendInsns.drop(2).map { it.opcode } == stock.instructions().map { it.opcode }) { "$suspendLabel no longer keeps its stock body after the early return" }
        }
    }

    /** #264: SearchBarView.onAttachedToWindow passes the bar (p0) to addAvatarShortcut right after super. */
    private fun assertAvatarShortcut(byType: Map<String, ClassDef>) {
        val attached = (byType[SEARCH_BAR_VIEW] ?: error("$SEARCH_BAR_VIEW not found")).method("onAttachedToWindow", listOf())
        val insns = attached.instructions()
        val superCall = insns.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER && it.methodRef()?.name == "onAttachedToWindow" }
        check(superCall >= 0) { "SearchBarView.onAttachedToWindow does not call super" }
        val p0 = attached.implementation!!.registerCount - 1
        val hook = insns.getOrNull(superCall + 1)
        check(hook?.opcode == Opcode.INVOKE_STATIC_RANGE && hook.methodRef()?.definingClass == TRUECALLER_CONTROLS_ENTRY &&
            hook.methodRef()?.name == "addAvatarShortcut" && hook.methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf("Landroid/view/View;") &&
            (hook as RegisterRangeInstruction).startRegister == p0 && hook.registerCount == 1
        ) { "SearchBarView.onAttachedToWindow does not call addAvatarShortcut(p0) after super; got ${hook?.opcode} ${hook?.methodRef()}" }
        // The stock body follows unchanged (the profile view model binding).
        check(insns.getOrNull(superCall + 2)?.methodRef()?.name == "getProfileViewModel") { "SearchBarView.onAttachedToWindow: stock code moved" }
        val strings = byType.getValue(TRUECALLER_CONTROLS_ENTRY).methods.flatMap { it.strings() }
        check("avatar" in strings && "invalidAvatarIcon" in strings) { "addAvatarShortcut does not look up the profile picture ids" }
    }

    /** #257: TruecallerInit.onCreate calls ProcessTextMenu.apply(this) right after setContentView(View). */
    private fun assertHideSearchInTextMenu(byType: Map<String, ClassDef>) {
        val onCreate = (byType[TRUECALLER_INIT] ?: error("$TRUECALLER_INIT not found")).method("onCreate", listOf("Landroid/os/Bundle;"))
        val insns = onCreate.instructions()
        val p0 = onCreate.implementation!!.registerCount - 2 // this, bundle
        val contentView = insns.indices.single { insns[it].methodRef()?.name == "setContentView" &&
            insns[it].methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf("Landroid/view/View;") }
        val hook = insns[contentView + 1]
        check(hook.opcode == Opcode.INVOKE_STATIC_RANGE && hook.methodRef()?.definingClass == PROCESS_TEXT_MENU &&
            hook.methodRef()?.name == "apply" && hook.methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf("Landroid/content/Context;") &&
            (hook as RegisterRangeInstruction).startRegister == p0 && hook.registerCount == 1
        ) { "TruecallerInit.onCreate does not call ProcessTextMenu.apply(p0) after setContentView; got ${hook.opcode} ${hook.methodRef()}" }
        // p0 still holds the activity there: nothing before the hook writes it.
        check(insns.subList(0, contentView + 1).none { (it as? OneRegisterInstruction)?.registerA == p0 && it.opcode.setsRegister() }) {
            "TruecallerInit.onCreate overwrites p0 (v$p0) before ProcessTextMenu.apply"
        }
        check(insns.count { it.methodRef()?.definingClass == PROCESS_TEXT_MENU } == 1) { "ProcessTextMenu.apply is called more than once" }
        val strings = (byType[PROCESS_TEXT_MENU] ?: error("$PROCESS_TEXT_MENU not merged")).methods.flatMap { it.strings() }
        check(HIDE_SEARCH_IN_TEXT_MENU in strings && "com.truecaller.search.process_text.ProcessTextActivity" in strings) {
            "ProcessTextMenu does not name the switch and the ProcessTextActivity"
        }
        check("Lcom/truecaller/search/process_text/ProcessTextActivity;" in byType) { "ProcessTextActivity is gone" }
    }

    /**
     * The floating bar install call right after TruecallerInit.onCreate stores the bar in the
     * BottomBarView (the iput's bar register), the #262 shade in HIDDEN_IDS, and the #260 Navigation
     * bar page: its public create(Activity, Runnable, Runnable) factory, the settings the glass view
     * reads when it loads, and the live-bar hand-off to
     * the preview.
     */
    private fun assertFloatingNavigationBar(byType: Map<String, ClassDef>) {
        val onCreate = byType.getValue(TRUECALLER_INIT).method("onCreate", listOf("Landroid/os/Bundle;"))
        val insns = onCreate.instructions()
        val store = insns.indices.single { insns[it].opcode == Opcode.IPUT_OBJECT && insns[it].fieldRef()?.definingClass == BOTTOM_BAR_VIEW }
        val bar = (insns[store] as TwoRegisterInstruction).registerB
        val install = insns[store + 1]
        check(install.opcode == Opcode.INVOKE_STATIC && install.methodRef()?.definingClass == FLOATING_BAR && install.methodRef()?.name == "install" &&
            (install as FiveRegisterInstruction).registerCount == 1 && install.registerC == bar
        ) { "TruecallerInit.onCreate does not pass the bar (v$bar) to FloatingNavigationBar.install after the store; got ${install.opcode} ${install.methodRef()}" }
        val barStrings = (byType[FLOATING_BAR] ?: error("$FLOATING_BAR not merged")).methods.flatMap { it.strings() }
        check("floatingToolbarGradient" in barStrings && "bottom_bar_revamp_divider" in barStrings) { "the floating toolbar shade is not hidden (#262)" }
        check("truecaller.floating_navigation_bar_hide_labels" !in barStrings) { "the replaced Hide labels switch is still read" }
        val installChecked = byType.getValue(FLOATING_BAR).methods.single { it.name == "installChecked" }
        check(installChecked.instructions().any { it.methodRef()?.definingClass == "${GLASS_PACKAGE}GlassPreview;" && it.methodRef()?.name == "remember" }) {
            "FloatingNavigationBar does not hand the installed bar to the page preview"
        }
        // #304: a second view under the bar's id is handed the bar's saved state, on which a plain View throws.
        check(installChecked.instructions().any { it.methodRef()?.definingClass == "${GLASS_PACKAGE}FloatingNavigationBar\$PlaceholderView;" && it.methodRef()?.name == "<init>" }) {
            "FloatingNavigationBar does not use PlaceholderView in the bar's old place"
        }
        assertIgnoresSavedState(byType.getValue("${GLASS_PACKAGE}FloatingNavigationBar\$PlaceholderView;"))
        assertIgnoresSavedState(byType.getValue(FLOATING_VIEW))
        val loadSettings = (byType[FLOATING_VIEW] ?: error("$FLOATING_VIEW not merged")).methods.single { it.name == "loadSettings" }
        val reads = loadSettings.instructions().mapNotNull { it.methodRef() }.filter { it.definingClass.startsWith(GLASS_PACKAGE) }
            .map { it.definingClass.removePrefix(GLASS_PACKAGE).removeSuffix(";") + "." + it.name }.toSet()
        for (read in listOf("LabelsSetting.mode", "SelectionSetting.isActive", "FloatingBarSetting.value",
            "GlassSetting.blurStrengthDp", "GlassSetting.tintAlpha", "GlassSetting.refraction", "GlassChoice.read",
            "GlassChoice.hasRoundEnds", "BehaviourSetting.isEnabled", "HideOnScroll.setEnabled")) {
            check(read in reads) { "FloatingNavigationView.loadSettings does not read $read; reads $reads" }
        }
        // #279 Hide on scroll: the window scroll listener drives it, and BottomSpace hands over the lists it pads.
        fun ClassDef.callsIn(name: String) = methods.single { it.name == name }.instructions().mapNotNull { it.methodRef() }
            .filter { it.definingClass.startsWith(GLASS_PACKAGE) }
            .map { it.definingClass.removePrefix(GLASS_PACKAGE).removeSuffix(";") + "." + it.name }.toSet()
        check("HideOnScroll.onScrolled" in byType.getValue(FLOATING_VIEW).callsIn("onPageScrolled")) {
            "FloatingNavigationView.onPageScrolled does not call HideOnScroll.onScrolled"
        }
        check("FloatingNavigationView.trackScroller" in (byType["${GLASS_PACKAGE}BottomSpace;"] ?: error("BottomSpace not merged"))
            .callsIn("reserve")) { "BottomSpace.reserve does not hand padded lists to the bar" }
        // #260 on Compose pages (Messages, newer Calls) it follows the finger instead: install hands over the page and
        // the bar watches the window's touches while it is attached.
        check(installChecked.instructions().any { it.methodRef()?.definingClass == FLOATING_VIEW && it.methodRef()?.name == "setPage" }) {
            "FloatingNavigationBar does not hand the page to the bar"
        }
        check("HideOnScroll.onAttached" in byType.getValue(FLOATING_VIEW).callsIn("attachGlass") &&
            "HideOnScroll.onDetached" in byType.getValue(FLOATING_VIEW).callsIn("onDetachedFromWindow") &&
            "HideOnScroll.onTouch" in byType.getValue(FLOATING_VIEW).callsIn("onPageTouched")) {
            "FloatingNavigationView does not drive the touch watch"
        }
        check((byType["${GLASS_PACKAGE}HideOnScroll;"] ?: error("HideOnScroll not merged")).callsIn("watchTouches")
            .containsAll(listOf("TouchWatch.start", "TouchWatch.stop"))) { "HideOnScroll does not start and stop the touch watch" }
        val page = byType[NAVIGATION_BAR_PAGE] ?: error("$NAVIGATION_BAR_PAGE not merged")
        val create = page.methods.singleOrNull {
            it.name == "create" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Landroid/app/Activity;", "Ljava/lang/Runnable;", "Ljava/lang/Runnable;")
        } ?: error("NavigationBarPage has no create(Activity, Runnable, Runnable)")
        check(create.returnType == "Landroid/view/View;" && AccessFlags.STATIC.isSet(create.accessFlags) &&
            AccessFlags.PUBLIC.isSet(create.accessFlags) && AccessFlags.PUBLIC.isSet(page.accessFlags)) {
            "NavigationBarPage.create is not a public static View factory"
        }
    }

    /**
     * #252: the Privacy Center row builder call that takes the ControlAds singleton is skipped while
     * the switch is on; the gate sits between the load and the call and its scratch register is none
     * of the call's arguments.
     */
    private fun assertHideAdControlsRow(classes: List<ClassDef>) {
        val sites = classes.flatMap { it.methods }.mapNotNull { method ->
            val insns = method.instructions()
            val load = insns.indexOfFirst {
                it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.definingClass == CONTROL_ADS && it.fieldRef()?.type == CONTROL_ADS
            }
            if (load < 0 || insns.getOrNull(load + 1)?.stringRef() != HIDE_AD_CONTROLS_ROW) null else method to load
        }
        check(sites.size == 1) { "expected one gated ControlAds row, found ${sites.map { (m, _) -> "${m.definingClass}->${m.name}" }}" }
        val (method, load) = sites.single()
        val label = "${method.definingClass}->${method.name}"
        val insns = method.instructions()
        val call = load + 5
        assertSkipGate(method, HIDE_AD_CONTROLS_ROW, call, call + 1, label)
        val builder = insns[call]
        check(builder.opcode == Opcode.INVOKE_STATIC_RANGE && builder.methodRef()?.returnType == "V" &&
            builder.methodRef()?.parameterTypes?.map(CharSequence::toString)?.getOrNull(1) == "Lcom/truecaller/settings/impl/framework/ui/model/CategoryType;"
        ) { "$label: the skipped call is not the row builder; got ${builder.opcode} ${builder.methodRef()}" }
        val range = builder as RegisterRangeInstruction
        val arguments = range.startRegister until range.startRegister + range.registerCount
        val controlAds = (insns[load] as OneRegisterInstruction).registerA
        val scratch = (insns[load + 1] as OneRegisterInstruction).registerA
        check(range.startRegister + 1 == controlAds) { "$label: the row builder does not take ControlAds (v$controlAds)" }
        check(scratch !in arguments) { "$label: the gate's scratch v$scratch is an argument of the row builder" }
        // The scratch is dead at the call on both paths: the skip target loads a constant into it.
        val next = insns[call + 1]
        check(next is NarrowLiteralInstruction && (next as OneRegisterInstruction).registerA == scratch) {
            "$label: the skip target ${next.opcode} does not overwrite the gate's scratch v$scratch"
        }
    }

    /**
     * #252: the Verify on LinkedIn promo state (found by its toString, as the patch does) passes its
     * one constructor parameter through LinkedInPromo.linkedInPromoVisible(Z)Z before anything else,
     * and the stock body still stores that same register into isVisible. The helper is called nowhere
     * else, and it answers the stock flag unless the switch is on.
     */
    private fun assertHideLinkedInVerify(classes: List<ClassDef>, byType: Map<String, ClassDef>) {
        val (state, _) = classes.singleMethod("LinkedInStickyPromoViewState.toString") { _, m ->
            m.name == "toString" && m.parameterTypes.isEmpty() &&
                m.strings().any { it.startsWith("LinkedInStickyPromoViewState(") }
        }
        val label = "${state.type}.<init>(Z)"
        val constructors = state.methods.filter { it.name == "<init>" }
        check(constructors.size == 1 && constructors.single().params() == listOf("Z")) {
            "${state.type}: expected one (Z)V constructor, found ${constructors.map { it.params() }}"
        }
        val constructor = constructors.single()
        val p0 = constructor.implementation!!.registerCount - 2
        val p1 = p0 + 1
        val insns = constructor.instructions()
        val hook = insns.getOrNull(0)
        check(hook?.opcode == Opcode.INVOKE_STATIC_RANGE && hook.methodRef()?.definingClass == LINKEDIN_PROMO &&
            hook.methodRef()?.name == "linkedInPromoVisible" && hook.methodRef()?.params() == listOf("Z") && hook.methodRef()?.returnType == "Z" &&
            (hook as RegisterRangeInstruction).startRegister == p1 && hook.registerCount == 1
        ) { "$label does not start with LinkedInPromo.linkedInPromoVisible(p1); got ${hook?.opcode} ${hook?.methodRef()}" }
        val result = insns.getOrNull(1)
        check(result?.opcode == Opcode.MOVE_RESULT && (result as OneRegisterInstruction).registerA == p1) {
            "$label does not keep the helper's answer in p1 (v$p1); got ${result?.opcode}"
        }
        // Stock body after the hook: super(), iput-boolean p1 -> isVisible on p0, return-void.
        val stock = insns.drop(2)
        check(stock.map { it.opcode } == listOf(Opcode.INVOKE_DIRECT, Opcode.IPUT_BOOLEAN, Opcode.RETURN_VOID)) {
            "$label: the stock body changed: ${stock.map { it.opcode }}"
        }
        val store = stock[1] as TwoRegisterInstruction
        check(stock[1].fieldRef()?.definingClass == state.type && stock[1].fieldRef()?.type == "Z" && store.registerA == p1 && store.registerB == p0) {
            "$label does not store p1 (v$p1) into its boolean on p0 (v$p0); got v${store.registerA} -> v${store.registerB} ${stock[1].fieldRef()}"
        }
        val callers = classes.methodsWhere { c, m ->
            c.type != LINKEDIN_PROMO && m.instructions().any { it.methodRef()?.definingClass == LINKEDIN_PROMO }
        }
        check(callers.map { (c, m) -> c.type to m.name } == listOf(state.type to "<init>")) {
            "LinkedInPromo is called from ${callers.map { (c, m) -> "${c.type}.${m.name}" }}, expected only $label"
        }
        val helper = (byType[LINKEDIN_PROMO] ?: error("$LINKEDIN_PROMO is not in the patched dex")).method("linkedInPromoVisible", listOf("Z"))
        check(AccessFlags.STATIC.isSet(helper.accessFlags) && helper.returnType == "Z") { "$LINKEDIN_PROMO.linkedInPromoVisible is not a static (Z)Z" }
        check(byType.getValue(LINKEDIN_PROMO).methods.any { HIDE_LINKEDIN_VERIFY in it.strings() }) {
            "$LINKEDIN_PROMO does not ask for $HIDE_LINKEDIN_VERIFY"
        }
    }

    private fun assertTurnOffAdCampaignAnalytics(classes: List<ClassDef>, byType: Map<String, ClassDef>) {
        val key = "biz_privacy_vc_events"
        fun Instruction.getBoolean() = methodRef()?.takeIf {
            (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE) &&
                it.returnType == "Z" &&
                it.parameterTypes.map(CharSequence::toString).let { p ->
                    p.size == 3 && p[0].startsWith("L") && p[0] != "Ljava/lang/String;" &&
                        p[1] == "Ljava/lang/String;" && p[2] == "Z"
                }
        }
        fun keyRegister(method: Method): Int? {
            val insns = method.instructions()
            return insns.getOrNull(insns.indexOfFirst { it.stringRef() == key })?.let { (it as OneRegisterInstruction).registerA }
        }
        fun Instruction.readsKey(register: Int) = getBoolean() != null && when (this) {
            is FiveRegisterInstruction -> registerCount == 3 && registerD == register
            is RegisterRangeInstruction -> registerCount == 3 && startRegister + 1 == register
            else -> false
        }

        val readers = classes.flatMap { it.methods }.filter { method ->
            val register = keyRegister(method) ?: return@filter false
            method.instructions().any { it.readsKey(register) }
        }
        check(readers.size == 3) {
            "Ad Campaign Analytics readers: ${readers.map { "${it.definingClass}->${it.name}" }}"
        }
        for (reader in readers) {
            val label = "${reader.definingClass}->${reader.name}"
            val insns = reader.instructions()
            val keyReg = keyRegister(reader)!!
            val keyAt = insns.indexOfFirst { it.stringRef() == key }
            val call = (keyAt + 1 until insns.size).first { insns[it].readsKey(keyReg) }
            val register = when (val invoke = insns[call]) {
                is FiveRegisterInstruction -> invoke.registerE
                is RegisterRangeInstruction -> invoke.startRegister + 2
                else -> error("$label: getBoolean is not a register invoke (${invoke.opcode})")
            }
            // #256: the fallback goes through the switch's (Z)Z helper, which answers false while
            // the switch is on and passes the stock fallback through while it is off.
            val path = assertThroughValueHelper(insns, call - 2, register, byType, AD_CAMPAIGN_ANALYTICS, "Z", label)
            check(path.isReturnZero()) { "$label: the Ad Campaign Analytics helper does not answer false while on" }
            // The shared fallback register is saved before and restored after the read.
            val save = insns[call - 3].takeIf {
                it.opcode == Opcode.MOVE_16 && (it as TwoRegisterInstruction).registerB == register
            } as TwoRegisterInstruction?
            val result = (insns[call + 1] as? OneRegisterInstruction)?.registerA?.takeIf { insns[call + 1].opcode == Opcode.MOVE_RESULT }
            if (result != register) {
                val restore = insns[if (result != null) call + 2 else call + 1]
                val restored = if (save != null) {
                    restore.opcode == Opcode.MOVE_16 && (restore as TwoRegisterInstruction).registerA == register &&
                        restore.registerB == save.registerA
                } else {
                    restore.opcode == Opcode.CONST_16 && (restore as OneRegisterInstruction).registerA == register
                }
                check(restored) { "$label: v$register is not restored after the read; got ${restore.opcode}" }
            }
        }
    }

    /**
     * Privacy defaults: each read of a key (the first boolean read after the key is loaded) passes
     * its fallback through the switch's (Z)Z helper and restores the register afterwards; no other
     * read in the method is touched (the v2.3.0-dev.1 bug gated reads of unrelated keys).
     */
    private fun assertPrivacyDefaults(classes: List<ClassDef>) {
        val features = mapOf(
            "availability_disabled" to ("truecaller.privacy_availability" to 1),
            "showProfileViewNotifications" to ("truecaller.privacy_profile_views" to 0),
            "supernovaOptIn" to ("truecaller.privacy_social_graph" to 0),
            "verifiedBusinessCallLogsOptIn" to ("truecaller.privacy_business_call_logs" to 0),
        )
        val helperNames = features.values.associate { (id, literal) -> "heval_" + id.replace('.', '_') to (id to literal) }
        fun Instruction.isHelperCall() = opcode == Opcode.INVOKE_STATIC_RANGE && methodRef()?.name in helperNames.keys
        val byType = classes.associateBy { it.type }
        var sites = 0
        for (method in classes.flatMap { it.methods }) {
            val insns = method.instructions()
            val helperCalls = insns.indices.filter { insns[it].isHelperCall() }
            if (helperCalls.isEmpty()) continue
            val label = "${method.definingClass}->${method.name}"
            for (at in helperCalls) {
                val helper = insns[at].methodRef()!!
                val (featureId, literal) = helperNames.getValue(helper.name)
                val fallback = (insns[at] as RegisterRangeInstruction).startRegister
                // Saved to a local first, unless the register holds a literal the restore loads again.
                val save = insns[at - 1].takeIf {
                    it.opcode == Opcode.MOVE_16 && (it as TwoRegisterInstruction).registerB == fallback
                } as TwoRegisterInstruction?
                check(insns[at + 1].opcode == Opcode.MOVE_RESULT && (insns[at + 1] as OneRegisterInstruction).registerA == fallback) {
                    "$label: ${helper.name}'s result is not moved into v$fallback"
                }
                // The read itself: its key is one of the privacy keys and its fallback is vF.
                val read = insns[at + 2]
                val readRegisters = when (read) {
                    is FiveRegisterInstruction -> listOf(read.registerC, read.registerD, read.registerE).take(read.registerCount)
                    is RegisterRangeInstruction -> (read.startRegister until read.startRegister + read.registerCount).toList()
                    else -> error("$label: no read after ${helper.name}")
                }
                check(read.methodRef()?.returnType == "Z" && readRegisters.size == 3 && readRegisters[2] == fallback) {
                    "$label: ${helper.name} is not followed by a boolean read using v$fallback"
                }
                val key = insns.subList(0, at).indexOfLast { it.stringRef() != null &&
                    (it as OneRegisterInstruction).registerA == readRegisters[1] }.let { insns[it].stringRef() }
                check(features[key]?.first == featureId) { "$label: ${helper.name} gates the read of \"$key\"" }
                // The restore right after the read (and its move-result), unless the result reuses vF.
                val resultAt = at + 3
                val result = (insns[resultAt] as? OneRegisterInstruction)?.registerA
                    ?.takeIf { insns[resultAt].opcode == Opcode.MOVE_RESULT }
                if (result != fallback) {
                    val restore = insns[if (result != null) resultAt + 1 else resultAt]
                    val restored = if (save != null) {
                        restore.opcode == Opcode.MOVE_16 && (restore as TwoRegisterInstruction).registerA == fallback &&
                            restore.registerB == save.registerA
                    } else {
                        restore.opcode == Opcode.CONST_16 && (restore as OneRegisterInstruction).registerA == fallback
                    }
                    check(restored) { "$label: v$fallback is not restored after the read; got ${restore.opcode}" }
                }
                // The helper answers the private value while the switch is on.
                val helperMethod = byType.getValue(helper.definingClass).methods.single { it.name == helper.name }
                val body = helperMethod.instructions()
                val helperLabel = "${helper.definingClass}->${helper.name}"
                val stock = assertGate(helperMethod, featureId, helperLabel)
                val answer = body[4] as? NarrowLiteralInstruction
                check(stock == 6 && body[4].opcode == Opcode.CONST_4 && answer?.narrowLiteral == literal &&
                    body[5].opcode == Opcode.RETURN &&
                    (body[5] as OneRegisterInstruction).registerA == (body[4] as OneRegisterInstruction).registerA
                ) { "$helperLabel does not return $literal while $featureId is on" }
                check(body[stock].opcode == Opcode.RETURN &&
                    (body[stock] as OneRegisterInstruction).registerA == helperMethod.implementation!!.registerCount - 1
                ) { "$helperLabel does not return its argument while $featureId is off" }
                sites++
            }
        }
        check(sites > 0) { "Privacy defaults: no read is passed through a helper" }
        for ((key, feature) in features.mapValues { it.value.first }) {
            check(classes.flatMap { it.methods }.any { m -> m.instructions().let { insns ->
                insns.indices.any { insns[it].isHelperCall() && insns[it].methodRef()!!.name == "heval_" + feature.replace('.', '_') }
            } }) { "no read of $key is gated" }
        }
        // One gated read is not enough: a key read in two places has to be gated in both.
        val open = classes.flatMap { it.methods }.flatMap { method ->
            val insns = method.instructions()
            insns.indices.filter { insns[it].stringRef() in features.keys }.mapNotNull { loaded ->
                val keyRegister = (insns[loaded] as OneRegisterInstruction).registerA
                // The first call the key goes to: a read answers a boolean, everything else (writes, lists) is left alone.
                (loaded + 1 until insns.size).firstOrNull { insns[it].arguments()?.contains(keyRegister) == true }
                    ?.takeIf { at -> insns[at].methodRef()?.let { it.returnType == "Z" && it.params().takeLast(2) == listOf("Ljava/lang/String;", "Z") } == true }
                    ?.takeUnless { insns[it - 2].isHelperCall() }
                    ?.let { "${method.definingClass}->${method.name} #$it (${insns[loaded].stringRef()})" }
            }
        }
        check(open.isEmpty()) { "Privacy defaults: reads without the helper: $open" }
    }

    /**
     * Counts the reads of [key] (a const-string whose register is next passed as the key, at
     * argument 1, to a call [isRead] accepts) whose result is overwritten right after its
     * move-result by an instruction [isForced] accepts; fails on any read that is not forced.
     */
    private fun forcedReads(
        classes: List<ClassDef>,
        key: String,
        skipPrefix: String? = null,
        isRead: (MethodReference) -> Boolean,
        isForced: (Instruction, Int) -> Boolean,
    ): Int {
        var forced = 0
        for ((cls, method) in classes.methodsWithString(key).filter { (cls, _) -> skipPrefix == null || !cls.type.startsWith(skipPrefix) }) {
            val insns = method.instructions()
            for (index in insns.indices.filter { insns[it].stringRef() == key }) {
                val register = (insns[index] as OneRegisterInstruction).registerA
                val use = (index + 1 until insns.size).firstOrNull { insns[it].arguments()?.contains(register) == true } ?: continue
                val call = insns[use].methodRef()
                if (call == null || !isRead(call) || insns[use].arguments()?.getOrNull(1) != register) continue
                val label = "${cls.type}.${method.name} ($key read)"
                val result = insns.getOrNull(use + 1)
                check(result?.opcode == Opcode.MOVE_RESULT || result?.opcode == Opcode.MOVE_RESULT_OBJECT) { "$label has no move-result" }
                val next = insns.getOrNull(use + 2)
                check(next != null && isForced(next, (result as OneRegisterInstruction).registerA)) {
                    "$label is not forced after its move-result; got ${next?.opcode}"
                }
                forced++
            }
        }
        return forced
    }

    private fun Instruction.arguments(): List<Int>? = when (this) {
        is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
        is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
        else -> null
    }

    private fun assertDisableUpdatePrompts(classes: List<ClassDef>) {
        val manager = classes.single { cls ->
            cls.methods.any {
                it.returnType == "Ljava/util/concurrent/CompletableFuture;" &&
                    it.params() == listOf("Landroid/app/Activity;", UPDATE_TRIGGER)
            }
        }
        val start = manager.methods.single {
            it.returnType == "Ljava/lang/Object;" && it.params().size == 3 &&
                it.params().take(2) == listOf("Landroid/app/Activity;", UPDATE_TRIGGER)
        }
        // Both start with the Disable update prompts gate; its patched path is the early return.
        val startLabel = "${manager.type}.${start.name}"
        check(assertGate(start, DISABLE_UPDATE_PROMPTS, startLabel) == 6) { "$startLabel: the gate does not skip the early return" }
        val insns = start.instructions()
        val value = insns.getOrNull(4)?.fieldRef()
        check(insns.getOrNull(4)?.opcode == Opcode.SGET_OBJECT && value?.definingClass == "Ljava/lang/Boolean;" && value.name == "FALSE") {
            "$startLabel does not load Boolean.FALSE after the gate; got ${insns.getOrNull(4)?.opcode} $value"
        }
        check(insns.getOrNull(5)?.opcode == Opcode.RETURN_OBJECT) { "$startLabel does not return after the gate" }

        // The stored server forced-update state always reads NONE.
        val (typeOwner, typeGetter) = classes.singleMethod("forced update type getter") { _, m ->
            m.returnType == "Lcom/truecaller/forcedupdate/UpdateType;" && m.parameterTypes.isEmpty() &&
                "forcedUpdate_updateType" in m.strings()
        }
        val typeLabel = "${typeOwner.type}.${typeGetter.name}()"
        check(assertGate(typeGetter, DISABLE_UPDATE_PROMPTS, typeLabel) == 6) { "$typeLabel: the gate does not skip the early return" }
        val typeInsns = typeGetter.instructions()
        val type = typeInsns.getOrNull(4)?.fieldRef()
        check(typeInsns.getOrNull(4)?.opcode == Opcode.SGET_OBJECT && type?.name == "NONE" &&
            type.definingClass == "Lcom/truecaller/forcedupdate/UpdateType;" &&
            typeInsns.getOrNull(5)?.opcode == Opcode.RETURN_OBJECT
        ) { "$typeLabel does not return UpdateType.NONE after the gate; got ${typeInsns.getOrNull(4)?.opcode} $type" }
    }

    private fun assertFeatureToggles(classes: List<ClassDef>) {
        // Each master switch starts with its feature's gate, whose patched path answers false.
        for ((key, feature) in listOf("featureCallAssistant" to HIDE_ASSISTANT_TAB, "featureScamFeed" to HIDE_SCAM_FEED)) {
            val (cls, toggle) = classes.singleMethod("$key toggle") { _, m ->
                m.returnType == "Z" && m.parameterTypes.isEmpty() && key in m.strings()
            }
            val label = "${cls.type}.${toggle.name}() ($key)"
            check(assertGate(toggle, feature, label) == 6) { "$label: the gate does not skip the forced value" }
            val insns = toggle.instructions()
            check(insns[4].opcode == Opcode.CONST_4 && (insns[4] as NarrowLiteralInstruction).narrowLiteral == 0 &&
                insns[5].opcode == Opcode.RETURN && (insns[5] as OneRegisterInstruction).registerA == (insns[4] as OneRegisterInstruction).registerA
            ) { "$label does not answer false after the gate" }
            check(key in insns.drop(6).mapNotNull { it.stringRef() }) { "$label lost its stock code" }
        }
    }

    private fun assertYouTabSwitch(classes: List<ClassDef>) {
        // Hide You tab: the tab assembler (the class of the (Z, Family$MemberRole, I, I, I, Z) -> List
        // tab list method) has two no-argument booleans. The You tab switch (Lazy flag, then an
        // injected ()Z check) starts with the feature's gate answering false and keeps its stock
        // code; the other one (a Lazy flag only) is untouched.
        val assembler = classes.single { cls ->
            cls.methods.any {
                it.returnType == "Ljava/util/List;" && !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.params() == listOf("Z", "Lcom/truecaller/familyprotect/api/model/Family\$MemberRole;", "I", "I", "I", "Z")
            }
        }
        val booleans = assembler.methods.filter {
            it.returnType == "Z" && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags)
        }
        val gated = booleans.filter { m -> m.instructions().any { it.methodRef()?.definingClass == HEVAL_SETTINGS_CLASS } }
        check(booleans.size == 2 && gated.size == 1) {
            "${assembler.type}: expected two booleans with one gated, got ${booleans.map { it.name }} gated ${gated.map { it.name }}"
        }
        val switch = gated.single()
        val label = "${assembler.type}.${switch.name}() (You tab switch)"
        check(assertGate(switch, HIDE_YOU_TAB, label) == 6) { "$label: the gate does not skip the forced value" }
        val insns = switch.instructions()
        check(insns[4].opcode == Opcode.CONST_4 && (insns[4] as NarrowLiteralInstruction).narrowLiteral == 0 &&
            insns[5].opcode == Opcode.RETURN && (insns[5] as OneRegisterInstruction).registerA == (insns[4] as OneRegisterInstruction).registerA
        ) { "$label does not answer false after the gate" }
        val stockCalls = insns.drop(6).filter { it.opcode == Opcode.INVOKE_INTERFACE }.mapNotNull { it.methodRef() }
        check(stockCalls.any { it.definingClass == "Lkotlin/Lazy;" && it.name == "getValue" } &&
            stockCalls.any { it.definingClass != "Lkotlin/Lazy;" && it.returnType == "Z" && it.parameterTypes.isEmpty() }
        ) { "$label lost its stock Lazy flag and injected check" }
    }

    private fun assertReferralGate(classes: List<ClassDef>) {
        // Hide promotions step 3: the per-context referral gate, found as the patch finds it (the one
        // (String)Z holding "featureReferralNavigationDrawer" and "featureGoPro" that reads
        // SharedPreferences.getBoolean), starts with the feature's gate, whose patched path answers
        // false; while the feature is off it runs its stock code, which still starts with the
        // key's hashCode switch and keeps every key.
        val keys = listOf("featureReferralNavigationDrawer", "featureGoPro", "featurePushNotification", "featureReferralPremiumTabV2")
        val (cls, gate) = classes.singleMethod("referral context gate") { _, m ->
            m.returnType == "Z" && m.params() == listOf("Ljava/lang/String;") && m.implementation != null &&
                m.strings().containsAll(keys.take(2)) &&
                m.instructions().any { it.methodRef()?.let { c -> c.definingClass == "Landroid/content/SharedPreferences;" && c.name == "getBoolean" } == true }
        }
        val label = "${cls.type}.${gate.name}(String) (referral context gate)"
        val stock = assertGate(gate, HIDE_PROMOTIONS, label)
        val insns = gate.instructions()
        check(stock == 6 && insns.subList(4, stock).isReturnZero()) { "$label does not answer false after the Hide promotions gate" }
        check(insns[stock].opcode == Opcode.INVOKE_VIRTUAL && insns[stock].methodRef()?.name == "hashCode") {
            "$label: the stock path does not start with the key's hashCode; got ${insns[stock].opcode} ${insns[stock].methodRef()}"
        }
        check(insns.drop(stock).mapNotNull { it.stringRef() }.containsAll(keys)) { "$label lost its stock code" }
        check(insns.count { it.methodRef()?.definingClass == HEVAL_SETTINGS_CLASS } == 1) { "$label has more than one Heval Controls gate" }
    }

    private fun assertFeedbackCardGates(classes: List<ClassDef>) {
        // Hide promotions step 4: the Share and Invite card checks on FeedbackItemView.DisplaySource
        // start with the feature's gate (patched path answers false) and keep their stock code;
        // shouldShowFeedback (rate us) stays untouched.
        val cls = classes.single { it.type == "Lcom/truecaller/ui/components/FeedbackItemView\$DisplaySource;" }
        for (name in listOf("shouldShowShare", "shouldShowInviteFriends")) {
            val m = cls.methods.single { it.name == name && it.parameters.isEmpty() && it.returnType == "Z" }
            val label = "${cls.type}.$name"
            val stock = assertGate(m, HIDE_PROMOTIONS, label)
            check(m.instructions().subList(stock - 2, stock).isReturnZero()) { "$label does not answer false after the Hide promotions gate" }
            check(m.instructions().size > stock) { "$label lost its stock code" }
        }
        val feedback = cls.methods.single { it.name == "shouldShowFeedback" }
        check(feedback.instructions().none { it.methodRef()?.definingClass == HEVAL_SETTINGS_CLASS }) { "shouldShowFeedback must stay stock" }
    }

    private fun assertCallerIdBannerGate(classes: List<ClassDef>) {
        // Disable nags (#166): the Settings banner picker (the only method returning the kept BannerType;
        // its first call is a ()Z check on its own class, right before the CALLER_ID constant) calls a
        // check that starts with the feature's gate whose patched path answers false, then keeps its
        // stock code (the RoleManager-backed tests).
        val bannerType = "Lcom/truecaller/settings/impl/ui/categories/banner/BannerType;"
        val (pickerClass, picker) = classes.singleMethod("banner picker") { _, m ->
            m.returnType == bannerType && m.params().isEmpty() && m.implementation != null
        }
        val insns = picker.instructions()
        val callerId = insns.indexOfFirst { it.fieldRef()?.let { f -> f.definingClass == bannerType && f.name == "CALLER_ID" } == true }
        check(callerId > 0) { "${pickerClass.type}.${picker.name} does not load BannerType.CALLER_ID" }
        val call = insns.subList(0, callerId).firstNotNullOfOrNull { it.methodRef() }
        check(call != null && call.returnType == "Z" && call.params().isEmpty() && call.definingClass == pickerClass.type) {
            "${pickerClass.type}.${picker.name} does not start with its own ()Z check; got $call"
        }
        val gate = pickerClass.methods.single { it.name == call.name && it.parameters.isEmpty() && it.returnType == "Z" }
        val label = "${pickerClass.type}.${gate.name}() (default caller ID check)"
        val stock = assertGate(gate, DISABLE_NAGS, label)
        val body = gate.instructions()
        check(stock == 6 && body.subList(4, stock).isReturnZero()) { "$label does not answer false after the Disable nags gate" }
        check(body.drop(stock).count { it.methodRef() != null } >= 3) { "$label lost its stock code" }
        check(body.count { it.methodRef()?.definingClass == HEVAL_SETTINGS_CLASS } == 1) { "$label has more than one Heval Controls gate" }
    }

    private fun assertWhatsAppCallsPromoGate(classes: List<ClassDef>) {
        // Disable nags (#153): the "Identify WhatsApp Calls" card check (a concrete instance ()Z holding the
        // dismissal-time key and a SharedPreferences.getLong call) starts with the feature's gate whose
        // patched path answers false, then keeps its stock code.
        val key = "key_whats_app_in_call_log_notif_promo_last_time"
        val (cls, gate) = classes.singleMethod("WhatsApp calls promo check") { _, m ->
            m.returnType == "Z" && m.params().isEmpty() && m.implementation != null && (m.accessFlags and 8) == 0 &&
                key in m.strings() && m.instructions().any { it.methodRef()?.let { c -> c.definingClass == "Landroid/content/SharedPreferences;" && c.name == "getLong" } == true }
        }
        val label = "${cls.type}.${gate.name}() (WhatsApp calls promo check)"
        val stock = assertGate(gate, DISABLE_NAGS, label)
        val body = gate.instructions()
        check(stock == 6 && body.subList(4, stock).isReturnZero()) { "$label does not answer false after the Disable nags gate" }
        check(body.drop(stock).any { it.methodRef()?.name == "getLong" }) { "$label lost its stock code" }
        check(body.count { it.methodRef()?.definingClass == HEVAL_SETTINGS_CLASS } == 1) { "$label has more than one Heval Controls gate" }
    }

    private fun assertSurveyGate(classes: List<ClassDef>) {
        // Hide surveys: the survey eligibility check (Z, (R8 state, ContactSurveyEntity, SurveyConfig)),
        // found by its kept parameter types as the patch finds it, starts with the feature's gate whose
        // patched path answers false, then keeps its stock code (the frequency and cooldown checks).
        val (cls, gate) = classes.singleMethod("survey eligibility check") { _, m ->
            m.returnType == "Z" && m.implementation != null && m.params().size == 3 &&
                m.params()[1] == "Lcom/truecaller/contact/entity/model/ContactSurveyEntity;" &&
                m.params()[2] == "Lcom/truecaller/surveys/data/domain/SurveyConfig;"
        }
        val label = "${cls.type}.${gate.name} (survey eligibility check)"
        val stock = assertGate(gate, HIDE_SURVEYS, label)
        val insns = gate.instructions()
        check(stock == 6 && insns.subList(4, stock).isReturnZero()) { "$label does not answer false after the Hide surveys gate" }
        check(insns.drop(stock).any { it.methodRef()?.name == "getPerNumberCooldown" } &&
            insns.drop(stock).any { it.methodRef()?.name == "getLastTimeAnswered" }) { "$label lost its stock code" }
        check(insns.count { it.methodRef()?.definingClass == HEVAL_SETTINGS_CLASS } == 1) { "$label has more than one Heval Controls gate" }
    }

    private fun assertHiddenTabs(classes: List<ClassDef>) {
        // The bottom bar builder passes the finished tab list (from the tab assembler call) through
        // one helper per tab patch; together they drop PREMIUM, BLOCKING, FAMILY_PROTECTION_CONFIG and MESSAGES.
        val (builderClass, builder) = classes.singleMethod("bottom bar builder") { _, m ->
            m.returnType == "V" && m.params() == listOf("Landroid/util/SparseIntArray;") &&
                m.instructions().any { it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.definingClass == BOTTOM_BAR_BUTTON_TYPE && it.fieldRef()?.name == "CALLS" }
        }
        val label = "${builderClass.type}.${builder.name}(SparseIntArray)"
        val insns = builder.instructions()
        val assemble = insns.indexOfFirst {
            it.opcode == Opcode.INVOKE_VIRTUAL_RANGE && it.methodRef()?.returnType == "Ljava/util/List;" &&
                it.methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf("Z", FAMILY_MEMBER_ROLE, "I", "I", "I", "Z")
        }
        check(assemble >= 0 && insns[assemble + 1].opcode == Opcode.MOVE_RESULT_OBJECT) { "$label has no tab assembler call" }
        val list = (insns[assemble + 1] as OneRegisterInstruction).registerA
        val itemType = insns.mapNotNull { it.methodRef() }.first { it.returnType == BOTTOM_BAR_BUTTON_TYPE && it.parameterTypes.isEmpty() }.definingClass
        val hidden = mutableSetOf<String>()
        for (n in 0 until 3) {
            val call = insns[assemble + 2 + n * 2]
            val ref = call.methodRef()
            check(call.opcode == Opcode.INVOKE_STATIC && ref?.definingClass == builderClass.type &&
                ref.returnType == "Ljava/util/List;" && ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;") &&
                (call as FiveRegisterInstruction).registerC == list &&
                insns[assemble + 3 + n * 2].opcode == Opcode.MOVE_RESULT_OBJECT &&
                (insns[assemble + 3 + n * 2] as OneRegisterInstruction).registerA == list
            ) { "$label does not pass the tab list v$list through a helper after the assembler; got ${call.opcode} $ref" }
            val helper = builderClass.method(ref.name, listOf("Ljava/util/List;"))
            val helperInsns = helper.instructions()
            check(helperInsns.any { it.methodRef()?.name == "add" && it.methodRef()?.definingClass == "Ljava/util/ArrayList;" }) {
                "${builderClass.type}.${helper.name} does not build a filtered list"
            }
            check(helperInsns.any { it.methodRef()?.returnType == BOTTOM_BAR_BUTTON_TYPE && it.methodRef()?.definingClass == itemType }) {
                "${builderClass.type}.${helper.name} does not read the tab type"
            }
            val types = helperInsns.filter { it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.definingClass == BOTTOM_BAR_BUTTON_TYPE }
                .map { it.fieldRef()!!.name }
            hidden += types
            // Each helper is gated by its own patch's Heval Controls feature: while it is off the
            // helper returns the list at once, so the other tab patches are not switched with it.
            val helperLabel = "${builderClass.type}.${helper.name}"
            val feature = when {
                "BLOCKING" in types -> HIDE_BLOCKING_TAB
                "PREMIUM" in types -> HIDE_PREMIUM_TAB
                "MESSAGES" in types -> HIDE_MESSAGES_TAB
                else -> error("$helperLabel hides $types")
            }
            val stock = assertGate(helper, feature, helperLabel, branch = Opcode.IF_NEZ)
            check(stock == 5 && helperInsns[4].opcode == Opcode.RETURN_OBJECT && helperInsns[5].opcode == Opcode.NEW_INSTANCE) {
                "$helperLabel does not return the list at once while $feature is off"
            }
        }
        check(hidden == setOf("PREMIUM", "BLOCKING", "FAMILY_PROTECTION_CONFIG", "MESSAGES")) { "$label hides $hidden" }
    }

    private fun assertHideMessagesTab(classes: List<ClassDef>) {
        val (builderClass, builder) = classes.singleMethod("bottom bar builder") { _, m ->
            m.returnType == "V" && m.params() == listOf("Landroid/util/SparseIntArray;") &&
                m.instructions().any { it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.definingClass == BOTTOM_BAR_BUTTON_TYPE && it.fieldRef()?.name == "CALLS" }
        }
        fun Instruction.isTabType(name: String) =
            opcode == Opcode.SGET_OBJECT && fieldRef()?.definingClass == BOTTOM_BAR_BUTTON_TYPE && fieldRef()?.name == name

        // The "default_tab_on_launch" getter returns CALLS at once while the feature is on.
        val defaultTab = builderClass.methods.single {
            it.returnType == BOTTOM_BAR_BUTTON_TYPE && it.parameterTypes.isEmpty() && "default_tab_on_launch" in it.strings()
        }
        val defaultLabel = "${builderClass.type}.${defaultTab.name}() (default tab)"
        check(assertGate(defaultTab, HIDE_MESSAGES_TAB, defaultLabel) == 6) { "$defaultLabel: the gate does not skip the forced tab" }
        val defaultInsns = defaultTab.instructions()
        check(defaultInsns[4].isTabType("CALLS") && defaultInsns[5].opcode == Opcode.RETURN_OBJECT &&
            (defaultInsns[5] as OneRegisterInstruction).registerA == (defaultInsns[4] as OneRegisterInstruction).registerA
        ) { "$defaultLabel does not return CALLS after the gate" }
        check("default_tab_on_launch" in defaultInsns.drop(6).mapNotNull { it.stringRef() }) { "$defaultLabel lost its stock code" }

        // selectTab(type, Z) swaps MESSAGES for CALLS before its stock code while the feature is on.
        val select = builderClass.methods.single {
            it.returnType == "V" && it.params() == listOf(BOTTOM_BAR_BUTTON_TYPE, "Z") &&
                it.instructions().any { insn -> insn.methodRef()?.name == "setSelectedItemId" }
        }
        val selectLabel = "${builderClass.type}.${select.name}(BottomBarButtonType, Z)"
        check(assertGate(select, HIDE_MESSAGES_TAB, selectLabel) == 7) { "$selectLabel: the gate does not skip the swap" }
        val selectInsns = select.instructions()
        val p1 = select.implementation!!.registerCount - 2 // the type, then Z
        check(selectInsns[4].isTabType("MESSAGES")) { "$selectLabel does not load MESSAGES after the gate" }
        val compare = selectInsns[5]
        check(compare.opcode == Opcode.IF_NE && (compare as TwoRegisterInstruction).registerA == p1 &&
            compare.registerB == (selectInsns[4] as OneRegisterInstruction).registerA && selectInsns.branchTarget(5) == 7
        ) { "$selectLabel does not skip the swap for other tabs" }
        check(selectInsns[6].isTabType("CALLS") && (selectInsns[6] as OneRegisterInstruction).registerA == p1) {
            "$selectLabel does not replace MESSAGES with CALLS"
        }
        check(selectInsns.drop(7).any { it.methodRef()?.name == "setSelectedItemId" }) { "$selectLabel lost its stock code" }

        // Right after the BottomBarView cast, the builder passes the bar and the final tab list to a
        // helper that keeps the bar visible (it pads for the navigation bar, issue #61) and, with
        // fewer than two tabs, hides its tab menu and drops its minimum height (saved in a new field).
        val insns = builder.instructions()
        val assemble = insns.indexOfFirst {
            it.opcode == Opcode.INVOKE_VIRTUAL_RANGE && it.methodRef()?.returnType == "Ljava/util/List;" &&
                it.methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf("Z", FAMILY_MEMBER_ROLE, "I", "I", "I", "Z")
        }
        val cast = insns.indexOfFirst {
            it.opcode == Opcode.CHECK_CAST && ((it as ReferenceInstruction).reference as TypeReference).type == BOTTOM_BAR_VIEW
        }
        check(assemble >= 0 && cast > assemble) { "bottom bar builder has no tab assembler call before its BottomBarView cast" }
        val list = (insns[assemble + 1] as OneRegisterInstruction).registerA
        val call = insns[cast + 1]
        val ref = call.methodRef()
        check(call.opcode == Opcode.INVOKE_STATIC && ref?.definingClass == builderClass.type &&
            ref.parameterTypes.map(CharSequence::toString) == listOf(BOTTOM_BAR_VIEW, "Ljava/util/List;") &&
            (call as FiveRegisterInstruction).registerC == (insns[cast] as OneRegisterInstruction).registerA && call.registerD == list
        ) { "bottom bar builder does not pass the bar and the tab list to a helper after the cast; got ${call.opcode} $ref" }
        val helperLabel = "${builderClass.type}.${ref.name}"
        val helperMethod = builderClass.method(ref.name, listOf(BOTTOM_BAR_VIEW, "Ljava/util/List;"))
        val bar = 4 // p0 of the 6-register helper
        // While the feature is off the helper returns at once (stock), unless it collapsed the bar
        // earlier in this process: iget-object vX, bar.saved; if-nez vX, :heval_stock; return-void.
        check(assertGate(helperMethod, HIDE_MESSAGES_TAB, helperLabel, branch = Opcode.IF_NEZ) == 7) {
            "$helperLabel: the gate does not jump to the helper body"
        }
        val gateInsns = helperMethod.instructions()
        val saved = gateInsns[4]
        check(saved.opcode == Opcode.IGET_OBJECT && (saved as TwoRegisterInstruction).registerB == bar &&
            saved.fieldRef()?.definingClass == BOTTOM_BAR_VIEW && gateInsns[5].opcode == Opcode.IF_NEZ &&
            (gateInsns[5] as OneRegisterInstruction).registerA == saved.registerA && gateInsns.branchTarget(5) == 7 &&
            gateInsns[6].opcode == Opcode.RETURN_VOID
        ) { "$helperLabel does not return at once while Hide Messages tab is off and the bar is not collapsed" }
        val helper = gateInsns.drop(7)
        check(helper.getOrNull(0)?.opcode == Opcode.CONST_4 && (helper[0] as NarrowLiteralInstruction).narrowLiteral == 0 &&
            helper.getOrNull(1)?.methodRef()?.name == "setVisibility" && (helper[1] as FiveRegisterInstruction).registerC == bar &&
            (helper[1] as FiveRegisterInstruction).registerD == (helper[0] as OneRegisterInstruction).registerA
        ) { "$helperLabel does not keep the bar VISIBLE first" }
        val barVisibility = helper.drop(2).filter { it.methodRef()?.name == "setVisibility" }
        check(barVisibility.size == 1 && (barVisibility.single() as FiveRegisterInstruction).registerC != bar) {
            "$helperLabel changes the bar's visibility again instead of its children's"
        }
        check(helper.any { it.methodRef()?.name == "size" && it.methodRef()?.definingClass == "Ljava/util/List;" } &&
            helper.any { it.opcode == Opcode.IF_LT } &&
            helper.any { it.methodRef()?.name == "getChildAt" && it.methodRef()?.definingClass == "Landroid/view/ViewGroup;" } &&
            helper.any { it.opcode == Opcode.CONST_16 && (it as NarrowLiteralInstruction).narrowLiteral == 8 }
        ) { "$helperLabel does not hide the bar's children below two tabs" }
        check(helper.count { it.methodRef()?.name == "setMinimumHeight" && (it as FiveRegisterInstruction).registerC == bar } == 2 &&
            helper.any { it.methodRef()?.name == "getMinimumHeight" }
        ) { "$helperLabel does not drop and restore the bar's minimum height" }
        val savedField = helper.mapNotNull { it.fieldRef() }.distinct().singleOrNull()
        check(savedField?.definingClass == BOTTOM_BAR_VIEW && savedField.type == "Ljava/lang/Integer;" &&
            helper.any { it.opcode == Opcode.IPUT_OBJECT } && helper.any { it.opcode == Opcode.IGET_OBJECT }
        ) { "$helperLabel does not save the minimum height on the bar; got $savedField" }
        val barClass = classes.single { it.type == BOTTOM_BAR_VIEW }
        check(barClass.fields.any { it.name == savedField.name && it.type == savedField.type && AccessFlags.PUBLIC.isSet(it.accessFlags) }) {
            "$BOTTOM_BAR_VIEW has no public ${savedField.name} field"
        }
    }

    private fun assertHiddenSettingsRows(classes: List<ClassDef>) {
        // The Settings screen state's toString reads isPremiumItemVisible and isWatchItemVisible
        // first, in that order ("Hide Premium tab" and "Hide Wear OS settings" zero both).
        val (stateClass, toString) = classes.singleMethod("CategoriesSettingsState.toString") { _, m ->
            m.name == "toString" && m.parameterTypes.isEmpty() && m.strings().any { it.startsWith("CategoriesSettingsState(") }
        }
        check(toString.strings().containsAll(listOf("CategoriesSettingsState(isPremiumItemVisible=", ", isWatchItemVisible="))) {
            "${stateClass.type}.toString lost the premium/watch labels: ${toString.strings()}"
        }
        val flags = toString.instructions().filter { it.opcode == Opcode.IGET_BOOLEAN && it.fieldRef()?.definingClass == stateClass.type }
            .map { it.fieldRef()!!.name }
        check(flags.size >= 3) { "${stateClass.type}.toString reads only $flags" }
        val (premium, watch) = flags.take(2) // isPremiumItemVisible, isWatchItemVisible

        // "Hide Wear OS settings" stores const/16 0; "Hide Premium tab" (a Heval Controls feature)
        // passes the stored value through a (Z)Z helper that answers false while it is on.
        val byType = classes.associateBy { it.type }
        val constructors = stateClass.methods.filter { it.name == "<init>" && it.implementation != null }
        check(constructors.isNotEmpty()) { "${stateClass.type} has no constructor" }
        for (constructor in constructors) {
            val label = "${stateClass.type}.<init>(${constructor.params().joinToString()})"
            val insns = constructor.instructions()
            val stores = insns.indices.filter { insns[it].opcode == Opcode.IPUT_BOOLEAN && insns[it].fieldRef()?.definingClass == stateClass.type }
            val zeroed = stores.filter { index ->
                val store = insns[index] as TwoRegisterInstruction
                val previous = insns.getOrNull(index - 1)
                previous?.opcode == Opcode.CONST_16 && (previous as OneRegisterInstruction).registerA == store.registerA &&
                    (previous as NarrowLiteralInstruction).narrowLiteral == 0
            }.map { insns[it].fieldRef()!!.name }.toSet()
            check(zeroed == setOf(watch)) { "$label zeroes $zeroed, expected $watch" }
            val gated = stores.filter { insns[it].fieldRef()!!.name == premium }
            check(gated.isNotEmpty()) { "$label never stores $premium" }
            for (index in gated) {
                val register = (insns[index] as TwoRegisterInstruction).registerA
                val path = assertThroughValueHelper(insns, index - 2, register, byType, HIDE_PREMIUM_TAB, "Z", "$label ($premium)")
                check(path.isReturnZero()) { "$label: the $premium helper does not answer false while Hide Premium tab is on" }
            }
        }
    }

    private fun assertHideSubscriptionOffers(classes: List<ClassDef>, byType: Map<String, ClassDef>) {
        // Hide subscription offers (#171): PremiumSettingsState's primary constructor passes
        // shouldHideUpgradeCategory through a helper that answers true while the feature is on, and
        // isUpgradeButtonEnabled through one that answers false. Fields are mapped from the toString labels.
        val (stateClass, toString) = classes.singleMethod("PremiumSettingsState.toString") { _, m ->
            m.name == "toString" && m.parameterTypes.isEmpty() && m.strings().any { it.startsWith("PremiumSettingsState(") }
        }
        fun stateField(label: String): FieldReference =
            toStringFields(toString, stateClass.type) { byType[it] }.filter { (name, field) -> name == label && field.type == "Z" }
                .map { it.second }.distinctBy { it.name }.singleOrNull() ?: error("${stateClass.type}.toString does not print one boolean $label")
        val category = stateField("shouldHideUpgradeCategory")
        val button = stateField("isUpgradeButtonEnabled")
        check(category.name != button.name) { "both flags map to ${category.name}" }

        val constructors = stateClass.methods.filter { it.name == "<init>" && it.implementation != null }
        check(constructors.isNotEmpty()) { "${stateClass.type} has no constructor" }
        var gatedConstructors = 0
        for (constructor in constructors) {
            val label = "${stateClass.type}.<init>(${constructor.params().joinToString()})"
            val insns = constructor.instructions()
            for ((field, value) in listOf(category to 1, button to 0)) {
                val stores = insns.indices.filter { insns[it].opcode == Opcode.IPUT_BOOLEAN && insns[it].fieldRef()?.name == field.name }
                for (index in stores) {
                    val register = (insns[index] as TwoRegisterInstruction).registerA
                    val path = assertThroughValueHelper(insns, index - 2, register, byType, HIDE_SUBSCRIPTION_OFFERS, "Z", "$label (${field.name})")
                    check(path.size == 2 && path[0].opcode == Opcode.CONST_4 && (path[0] as NarrowLiteralInstruction).narrowLiteral == value &&
                        path[1].opcode == Opcode.RETURN
                    ) { "$label: the ${field.name} helper does not answer $value while Hide subscription offers is on" }
                }
                if (stores.isNotEmpty()) gatedConstructors++
            }
        }
        // The primary constructor stores both flags.
        check(gatedConstructors >= 2) { "${stateClass.type}: the flags are gated in $gatedConstructors constructor stores" }
        val primary = constructors.filter { c -> c.instructions().count { it.opcode == Opcode.IPUT_BOOLEAN && it.fieldRef()?.name in setOf(category.name, button.name) } == 2 }
        check(primary.isNotEmpty()) { "no constructor of ${stateClass.type} stores both flags" }
    }

    private fun assertHideAfterCallConfigGetters(classes: List<ClassDef>) {
        // Hide after-call screen for contacts, issue #181: the seven phonebook getters of the server-driven
        // FullscreenAcsConfig pass their field value through a static helper on the config class that
        // gates on the feature and answers FacsBehavior.DO_NOTHING. The two *PbMissed getters pass through a
        // second helper that asks the extension (contacts switch AND missed-call switch); every other getter
        // keeps its two stock instructions.
        val facs = "Lcom/truecaller/acs/util/FacsBehavior;"
        val cls = classes.single { it.type == "Lcom/truecaller/incallui/utils/FullscreenAcsConfig;" }
        val patched = setOf(
            "getUnlockedPbIncomingAccept", "getUnlockedPbIncomingDismiss", "getUnlockedPbIncomingDismissNotification",
            "getUnlockedPbOutgoing", "getLockedPbIncomingAccept", "getLockedPbIncomingDismiss", "getLockedPbOutgoing",
        )
        val missed = setOf("getUnlockedPbMissed", "getLockedPbMissed")
        val getters = cls.methods.filter { it.name.startsWith("get") && it.parameters.isEmpty() && it.returnType == facs }
        check(getters.map { it.name }.containsAll(patched + missed)) {
            "FullscreenAcsConfig getters not found: ${getters.map { it.name }}"
        }
        var helperRef: MethodReference? = null
        var missedRef: MethodReference? = null
        for (getter in getters) {
            val insns = getter.instructions()
            if (getter.name !in patched && getter.name !in missed) {
                check(insns.size == 2 && insns[0].opcode == Opcode.IGET_OBJECT && insns[1].opcode == Opcode.RETURN_OBJECT) {
                    "${getter.name} must stay stock; got ${insns.map { it.opcode }}"
                }
                continue
            }
            check(insns.size == 4 && insns[0].opcode == Opcode.IGET_OBJECT && insns[2].opcode == Opcode.MOVE_RESULT_OBJECT &&
                insns[3].opcode == Opcode.RETURN_OBJECT && insns[1].opcode == Opcode.INVOKE_STATIC_RANGE
            ) { "${getter.name} does not pass its field through the helper; got ${insns.map { it.opcode }}" }
            val field = (insns[0] as OneRegisterInstruction).registerA
            val call = insns[1] as RegisterRangeInstruction
            check(call.startRegister == field && call.registerCount == 1 && (insns[2] as OneRegisterInstruction).registerA == field) {
                "${getter.name}: the helper call does not use the field register"
            }
            val ref = call.methodRef()!!
            check(ref.definingClass == cls.type && ref.returnType == facs && ref.parameterTypes.map(CharSequence::toString) == listOf(facs)) {
                "${getter.name}: unexpected helper $ref"
            }
            if (getter.name in missed) {
                check(missedRef == null || missedRef.name == ref.name) { "the *PbMissed getters use different helpers" }
                missedRef = ref
            } else {
                check(helperRef == null || (helperRef.name == ref.name)) { "the getters use different helpers" }
                helperRef = ref
            }
        }
        check(helperRef != null && missedRef != null && helperRef.name != missedRef.name) {
            "the *PbMissed getters must use their own helper (${helperRef?.name} / ${missedRef?.name})"
        }
        val missedHelper = cls.methods.single { it.name == missedRef.name && it.parameterTypes.map(CharSequence::toString) == listOf(facs) }
        val missedCode = missedHelper.instructions()
        check(missedCode.map { it.opcode } == listOf(
            Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.SGET_OBJECT, Opcode.RETURN_OBJECT,
        )) { "unexpected *PbMissed helper body ${missedCode.map { it.opcode }}" }
        val ask = missedCode[0].methodRef()!!
        check(ask.definingClass == "Lapp/template/extension/truecaller/AfterCallSavedContacts;" && ask.name == "hideMissedBehavior" &&
            ask.parameterTypes.isEmpty() && ask.returnType == "Z" && missedCode[3].fieldRef()?.let { it.definingClass == facs && it.name == "DO_NOTHING" } == true &&
            missedHelper.instructions().branchTarget(2) == 4
        ) { "the *PbMissed helper does not answer DO_NOTHING from AfterCallSavedContacts.hideMissedBehavior()" }
        val helper = cls.methods.single { it.name == helperRef!!.name && it.parameterTypes.map(CharSequence::toString) == listOf(facs) }
        val label = "${cls.type}.${helper.name}"
        val stock = assertGate(helper, HIDE_AFTER_CALL_CONTACTS, label)
        val insns = helper.instructions()
        val doNothing = insns[4]
        check(doNothing.opcode == Opcode.SGET_OBJECT && doNothing.fieldRef()?.let { it.definingClass == facs && it.name == "DO_NOTHING" } == true &&
            insns[stock].opcode == Opcode.RETURN_OBJECT && stock == 5
        ) { "$label does not answer FacsBehavior.DO_NOTHING while the feature is on" }
    }

    private fun assertHideAfterCallSavedContacts(classes: List<ClassDef>, byType: Map<String, ClassDef>) {
        // Hide after-call screen for contacts, issue #181 (second part): a number that Android's contacts
        // lookup finds counts as a saved contact too. Each Contact.k0() test (kl.b twice, bf.c's first)
        // runs its result through the static helper HistoryEvent.morpheOrSaved (added by the patch, so
        // absent in the stock APK) at the join where the null-contact path meets it, so a null contact
        // is covered and the branch from the invoke now lands on the helper call.
        val history = "Lcom/truecaller/data/entity/HistoryEvent;"
        val contact = "Lcom/truecaller/data/entity/Contact;"
        val extension = "Lapp/template/extension/truecaller/AfterCallSavedContacts;"
        check(extension in byType) { "the AfterCallSavedContacts extension class is not merged" }
        val helper = byType.getValue(history).methods.single { it.name == "morpheOrSaved" }
        // Public: the rules and behaviour methods are other classes (a private helper would throw IllegalAccessError).
        check(AccessFlags.PUBLIC.isSet(helper.accessFlags) && AccessFlags.STATIC.isSet(helper.accessFlags) &&
            helper.returnType == "Z" && helper.params() == listOf("Z", history)
        ) {
            "unexpected helper signature ${helper.params()}${helper.returnType}"
        }
        val helperCode = helper.instructions()
        check(helperCode.map { it.opcode } == listOf(
            Opcode.IF_NEZ, Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.RETURN,
        )) { "unexpected helper body ${helperCode.map { it.opcode }}" }
        val extensionCall = helperCode[3].methodRef()!!
        check(extensionCall.definingClass == extension && extensionCall.name == "isSaved" &&
            extensionCall.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
            extensionCall.returnType == "Z"
        ) { "the helper does not call AfterCallSavedContacts.isSaved(String, String)" }
        val fields = listOf(helperCode[1], helperCode[2]).map { it.fieldRef()!! }
        check(fields.all { it.definingClass == history && it.type == "Ljava/lang/String;" } && fields[0].name != fields[1].name) {
            "the helper does not read two String fields of HistoryEvent"
        }

        fun Instruction.isHelperCall() = opcode == Opcode.INVOKE_STATIC && methodRef()?.let {
            it.definingClass == history && it.name == "morpheOrSaved"
        } == true

        fun assertSites(label: String, method: Method, expected: Int) {
            val insns = method.instructions()
            val tests = insns.withIndex().filter { (_, insn) ->
                insn.opcode == Opcode.INVOKE_VIRTUAL && insn.methodRef()?.let {
                    it.definingClass == contact && it.returnType == "Z" && it.parameterTypes.isEmpty()
                } == true
            }.map { it.index }
            check(tests.size == 2) { "$label: expected 2 Contact boolean tests, found ${tests.size}" }
            val hooks = insns.withIndex().filter { it.value.isHelperCall() }.map { it.index }
            check(hooks.size == expected) { "$label: expected $expected helper calls, found ${hooks.size}" }
            for ((site, hook) in hooks.withIndex()) {
                val test = tests[site]
                val result = (insns[test + 1] as OneRegisterInstruction).registerA
                check(insns[test + 1].opcode == Opcode.MOVE_RESULT) { "$label: no move-result after the Contact test" }
                // The invoke's own branch lands on the helper call, not past it.
                check(insns[test + 2].opcode in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32) && insns.branchTarget(test + 2) == hook) {
                    "$label: the Contact test at $test does not jump to the helper call at $hook"
                }
                // The null-contact path falls into the helper call after writing the register.
                check((insns[hook - 1] as? OneRegisterInstruction)?.registerA == result && hook - 1 > test + 2) {
                    "$label: the null-contact path does not write v$result right before the helper call"
                }
                val call = insns[hook] as FiveRegisterInstruction
                check(call.registerCount == 2 && call.registerC == result) { "$label: the helper call does not take the test result first" }
                val moved = insns[hook + 1]
                check(moved.opcode == Opcode.MOVE_RESULT && (moved as OneRegisterInstruction).registerA == result) {
                    "$label: the helper call is not followed by move-result v$result"
                }
                check(call.registerD <= 15 && call.registerC <= 15) { "$label: helper call register above v15" }
            }
        }

        val rules = classes.methodsWhere { _, method ->
            method.returnType == "Z" && method.params().let { it.size == 4 && it[0] == history } &&
                method.strings().any { it.startsWith("ACS for phonebook contacts is disabled or ACS for all incoming") }
        }.single().second
        assertSites("caller-ID rules", rules, 2)
        val behavior = classes.methodsWhere { _, method ->
            method.returnType == "Lcom/truecaller/acs/util/FacsBehavior;" && method.params().let { it.size == 4 && it[0] == history } &&
                method.strings().contains("afterCallForPbContacts")
        }.single().second
        assertSites("after-call behaviour", behavior, 1)

        // Entry hook of the rules (issue #181, missed calls): morpheSuppressAcs(p1) -> return false early.
        val entry = rules.instructions()
        val hook = entry.getOrNull(0)
        check(hook?.opcode == Opcode.INVOKE_STATIC_RANGE && hook.methodRef()?.let {
            it.definingClass == history && it.name == "morpheSuppressAcs" && it.returnType == "Z" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(history)
        } == true && (hook as RegisterRangeInstruction).registerCount == 1) {
            "the caller-ID rules do not start with HistoryEvent.morpheSuppressAcs(p1); got ${hook?.opcode} ${hook?.methodRef()}"
        }
        val verdict = (entry[1] as OneRegisterInstruction).registerA
        check(entry[1].opcode == Opcode.MOVE_RESULT && entry[2].opcode == Opcode.IF_EQZ &&
            (entry[2] as OneRegisterInstruction).registerA == verdict && entry[3].opcode == Opcode.CONST_4 &&
            (entry[3] as OneRegisterInstruction).registerA == verdict && (entry[3] as WideLiteralInstruction).wideLiteral == 0L &&
            entry[4].opcode == Opcode.RETURN && (entry[4] as OneRegisterInstruction).registerA == verdict &&
            entry.branchTarget(2) == 5
        ) { "the entry hook does not return false when the helper says suppress" }
        val suppressHelper = classes.single { it.type == history }.methods.single { it.name == "morpheSuppressAcs" }
        val suppressCall = suppressHelper.instructions().single {
            it.opcode == Opcode.INVOKE_STATIC && it.methodRef()?.name == "shouldSuppress"
        }.methodRef()!!
        check(suppressCall.definingClass == extension && suppressCall.returnType == "Z" &&
            suppressCall.parameterTypes.map(CharSequence::toString) ==
            listOf("I", "Z", "Ljava/lang/String;", "Ljava/lang/String;")
        ) { "morpheSuppressAcs does not call AfterCallSavedContacts.shouldSuppress(int, boolean, String, String)" }
        check(suppressHelper.instructions().count { it.opcode == Opcode.INVOKE_VIRTUAL && it.methodRef()?.definingClass == contact } == 1) {
            "morpheSuppressAcs does not test the contact once"
        }

        // Issue #232: both after-call launchers (the AfterCallScreen implementation's two
        // (AfterCallHistoryEvent)V methods) start with the same gate: null event or null HistoryEvent
        // continues as stock, else morpheSuppressAcs(event.getHistoryEvent()) true returns at once.
        val afterCallEvent = "Lcom/truecaller/acs/data/AfterCallHistoryEvent;"
        val launchers = classes.filter { "Lcom/truecaller/acs/AfterCallScreen;" in it.interfaces }.flatMap { cls ->
            cls.methods.filter { it.returnType == "V" && it.params() == listOf(afterCallEvent) && it.implementation != null }
        }
        check(launchers.size == 2) { "expected two AfterCallScreen launcher methods, found ${launchers.size}" }
        check(byType.getValue(afterCallEvent).methods.any {
            it.name == "getHistoryEvent" && it.returnType == history && it.params().isEmpty() && it.implementation != null
        }) { "AfterCallHistoryEvent has no getHistoryEvent()" }
        for (launcher in launchers) {
            val label = "${launcher.definingClass}->${launcher.name}"
            val code = launcher.implementation!!
            // this + the event are the last two registers; v0 must be a local, i.e. below both.
            check(code.registerCount >= 3) { "$label has no local register for the gate" }
            val eventRegister = code.registerCount - 1
            val insns = launcher.instructions()
            val ops = insns.take(9).map { it.opcode }
            check(ops == listOf(
                Opcode.IF_EQZ, Opcode.INVOKE_VIRTUAL_RANGE, Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, Opcode.INVOKE_STATIC,
                Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID, Opcode.NOP,
            )) { "$label does not start with the after-call gate: $ops" }
            check((insns[0] as OneRegisterInstruction).registerA == eventRegister) { "$label: the null test is not on the event parameter" }
            val read = insns[1].methodRef()!!
            check(read.definingClass == afterCallEvent && read.name == "getHistoryEvent" && read.returnType == history &&
                read.parameterTypes.isEmpty() && (insns[1] as RegisterRangeInstruction).let {
                    it.registerCount == 1 && it.startRegister == eventRegister
                }
            ) { "$label does not read AfterCallHistoryEvent.getHistoryEvent() from the event parameter" }
            val temp = (insns[2] as OneRegisterInstruction).registerA
            check(temp == 0 && (insns[3] as OneRegisterInstruction).registerA == temp) { "$label: the HistoryEvent is not held in v0 and null-tested" }
            val call = insns[4] as FiveRegisterInstruction
            check(insns[4].methodRef()?.let { it.definingClass == history && it.name == "morpheSuppressAcs" && it.returnType == "Z" } == true &&
                call.registerCount == 1 && call.registerC == temp
            ) { "$label does not pass the HistoryEvent to morpheSuppressAcs" }
            check((insns[5] as OneRegisterInstruction).registerA == temp && (insns[6] as OneRegisterInstruction).registerA == temp) {
                "$label does not branch on the morpheSuppressAcs result"
            }
            // Every null or false path lands on the nop in front of the stock code.
            check(listOf(0, 3, 6).all { insns.branchTarget(it) == 8 }) { "$label: the gate branches do not continue at the stock code" }
        }
    }

    private fun assertPromoCooldownReads(classes: List<ClassDef>) {
        // Disable nags, issue #153: every cooldown read of the Missed Call Notifications and Ring silent
        // (Do Not Disturb access) promo keys (const-string key, (String)Z call on the same register, move-result)
        // is followed by NagPromos.hideCooldownPromo(Z)Z on the move-result register. The (String)V writers are
        // not hooked. Expected: missed-call key 2 reads (legacy picker, banner framework), DND key 1.
        val extension = "Lapp/template/extension/truecaller/NagPromos;"
        val keys = setOf("key_missed_call_notif_promo_last_time", "key_dnd_promo_last_time")
        val found = mutableListOf<String>()
        for ((cls, method) in classes.methodsWhere { _, m -> m.strings().any { it in keys } }) {
            val insns = method.instructions()
            insns.forEachIndexed { index, insn ->
                val key = insn.stringRef()?.takeIf { it in keys } ?: return@forEachIndexed
                val call = insns[index + 1]
                val ref = call.methodRef() ?: return@forEachIndexed
                val label = "${cls.type}.${method.name} $key"
                if (ref.returnType != "Z") {
                    check(ref.returnType == "V") { "$label: unexpected call $ref" }
                    return@forEachIndexed
                }
                check(call.opcode == Opcode.INVOKE_VIRTUAL && ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
                    (call as FiveRegisterInstruction).registerD == (insn as OneRegisterInstruction).registerA
                ) { "$label: not a (String)Z read of the key" }
                val result = insns[index + 2]
                check(result.opcode == Opcode.MOVE_RESULT) { "$label: no move-result" }
                val register = (result as OneRegisterInstruction).registerA
                val hook = insns[index + 3]
                val hookCall = hook.methodRef()
                check(hook.opcode == Opcode.INVOKE_STATIC_RANGE && hookCall?.definingClass == extension &&
                    hookCall.name == "hideCooldownPromo" && hookCall.returnType == "Z" &&
                    hookCall.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                    (hook as RegisterRangeInstruction).startRegister == register && hook.registerCount == 1
                ) { "$label: the read is not followed by NagPromos.hideCooldownPromo(v$register)" }
                val moved = insns[index + 4]
                check(moved.opcode == Opcode.MOVE_RESULT && (moved as OneRegisterInstruction).registerA == register) {
                    "$label: the hook result is not written back to v$register"
                }
                found += key
            }
        }
        check(found.sorted() == listOf("key_dnd_promo_last_time", "key_missed_call_notif_promo_last_time", "key_missed_call_notif_promo_last_time")) {
            "unexpected hooked promo cooldown reads: $found"
        }
    }

    private fun assertToggleOverrides(classes: List<ClassDef>) {
        // Every toggle resolver isEnabled(key, FeatureState) (three in 26.42.5: the SharedPreferences
        // store, the Firebase experiments and a default-only one) starts with one
        // "key.equals(p1) -> return value" block per override, each falling through to the next and
        // finally to the stock code. Hide family button and Restore classic call log add one each,
        // Disable ads five (incl. the Offer Hub), Hide business media the seven verified business
        // campaign toggles, Disable contact upload the Call Assistant number sync and the contact
        // editor name suggestion, Disable auto-launch one, Disable nags eleven (incl. the call-log tabs tooltip), Hide promotions six
        // (incl. the Verified Business / priority call awareness announcements), Hide after-call
        // screen for contacts two, Disable Who viewed me one and Disable telemetry four
        // (installed-apps and app process heartbeats, telecom operator name upload, CleverTap
        // notification tracking). 2026-12-14 added Hide promotions +2 experiments, Hide family button
        // +1, Disable nags +1, Hide Assistant tab +2 experiments and Disable telemetry +7 (wearables,
        // other verification apps, two ad pixels, diagnostic contact data, work metrics, prefs stats).
        val resolvers = classes.methodsWhere { _, m ->
            m.returnType == "Z" && m.params() == listOf("Ljava/lang/String;", FEATURE_STATE) && m.implementation != null
        }
        check(resolvers.size >= 2) { "expected the toggle resolvers, found ${resolvers.map { (c, m) -> "${c.type}.${m.name}" }}" }
        val expected = mapOf(
            "featureFamilyProtect" to 0,
            "featureCallLogRevamp" to 0,
            "featureAdsOptimisationOnListView" to 1,
            "featureAdsRestrictCampaignProcessing" to 1,
            "featureConfigManagementSystem" to 0,
            "featureEnableOfflineAds" to 0,
            "featureAdsOnOfferHub" to 0,
            "featureBizVerifiedCampaigns" to 0,
            "featureBizVerifiedCampaignForOutgoingCalls" to 0,
            "featureBizVerifiedCampaignInRevampedInCallUi" to 0,
            "featureBizVerifiedCampaignsCarouselACS" to 0,
            "featureBizVerifiedCampaignsDetailsView" to 0,
            "featureBizVerifiedCampaignsCarouselDetailsView" to 0,
            "featureBizVerifiedCampaignsDV3" to 0,
            "featureCallAssistantNumberSync" to 0,
            "featureContactEditorNameSuggestion" to 0,
            "featureAutoAppLaunchPassive" to 0,
            "featureDefaultDialerInterstitial" to 0,
            "featureDefaultDialerPermanentSpace" to 0,
            "featureNotificationsPermissionBanner" to 0,
            "featureDOOABanner" to 0,
            "featureDisableBatteryOptimizationBanner" to 0,
            "featurePeriodicallyCheckPermissions" to 0,
            "featureRatingsAndReviewsSurveys" to 0,
            "featureBlockSurveyFlow" to 0,
            "featureFeedbackSurvey" to 0,
            "featurePersonalSafetyPromo" to 0,
            "featureAcsWhoViewedMeBanner" to 0,
            "featureReferralNavDrawer" to 0,
            "featureRedeemPromo" to 0,
            "featureGoldPremiumGift" to 0,
            "featureVerifiedBusinessAwareness" to 0,
            "featureBizPriorityCallAwareness" to 0,
            "featureShowACSAllIncoming" to 0,
            "featureShowACSAllOutgoing" to 0,
            "featureInvalidProfileNotification" to 0,
            "featureCtTabsMigrationTooltip" to 0,
            "featureWhoViewedMe" to 0,
            // 2026-12-14: Hide promotions (social proof banner, after-call Premium promo), Hide family
            // button (Family plan), Disable nags (messaging shortcut nudge), Hide Assistant tab (in-call hints).
            "ShowSocialProofBanner_60490" to 0,
            "EnableACSPremiumPromo_45105" to 0,
            "featureFamilyPlan" to 0,
            "featureMessagingShortcutNudge" to 0,
            "EnableAssistantHintForIncomingCalls_44218" to 0,
            "EnableAssistantHintForOngoingCalls_44401" to 0,
            // 2026-12-15 (#232): Return to call log after calls.
            "showDVPostInAppCall_53449" to 0,
            "showDVPostPSTNCallFromACS_56352" to 0,
            // 2026-12-19 (#268): GmsCore support keeps Drive backup on the renewable GoogleSignIn token.
            "backupGoogleLoginCredManager_61687" to 0,
        ) + TELEMETRY_TOGGLE_KEYS.associateWith { 0 }
        // Not here on purpose: "DisableWVMNotifications_65487" (2026-12-26). Read as on, it also stops the profile view
        // notifications a user turned on in Privacy Center; the resolvers must hold exactly the keys above.
        // The overrides of Heval Controls features apply only while their feature is on; the rest
        // (Disable ads, Disable contact upload, Disable telemetry) are unconditional.
        val gates = mapOf(
            "featureFamilyProtect" to HIDE_FAMILY_BUTTON,
            "featureCallLogRevamp" to RESTORE_CLASSIC_CALL_LOG,
            "featureAutoAppLaunchPassive" to DISABLE_AUTO_LAUNCH,
            "featureInvalidProfileNotification" to DISABLE_NAGS,
            "featureCtTabsMigrationTooltip" to DISABLE_NAGS,
            "featureWhoViewedMe" to DISABLE_WHO_VIEWED_ME,
            "ShowSocialProofBanner_60490" to HIDE_PROMOTIONS,
            "EnableACSPremiumPromo_45105" to HIDE_PROMOTIONS,
            "featureFamilyPlan" to HIDE_FAMILY_BUTTON,
            "featureMessagingShortcutNudge" to DISABLE_NAGS,
            "EnableAssistantHintForIncomingCalls_44218" to HIDE_ASSISTANT_TAB,
            "EnableAssistantHintForOngoingCalls_44401" to HIDE_ASSISTANT_TAB,
            "showDVPostInAppCall_53449" to RETURN_TO_CALL_LOG,
            "showDVPostPSTNCallFromACS_56352" to RETURN_TO_CALL_LOG,
        ) + listOf(
            "featureBizVerifiedCampaigns", "featureBizVerifiedCampaignForOutgoingCalls", "featureBizVerifiedCampaignInRevampedInCallUi",
            "featureBizVerifiedCampaignsCarouselACS", "featureBizVerifiedCampaignsDetailsView",
            "featureBizVerifiedCampaignsCarouselDetailsView", "featureBizVerifiedCampaignsDV3",
        ).associateWith { HIDE_BUSINESS_MEDIA } + listOf(
            "featureDefaultDialerInterstitial", "featureDefaultDialerPermanentSpace", "featureNotificationsPermissionBanner",
            "featureDOOABanner", "featureDisableBatteryOptimizationBanner", "featurePeriodicallyCheckPermissions",
            "featureRatingsAndReviewsSurveys", "featureBlockSurveyFlow", "featureFeedbackSurvey",
        ).associateWith { DISABLE_NAGS } + listOf(
            "featurePersonalSafetyPromo", "featureAcsWhoViewedMeBanner", "featureReferralNavDrawer", "featureRedeemPromo",
            "featureGoldPremiumGift", "featureVerifiedBusinessAwareness", "featureBizPriorityCallAwareness",
        ).associateWith { HIDE_PROMOTIONS } + listOf(
            "featureShowACSAllIncoming", "featureShowACSAllOutgoing",
        ).associateWith { HIDE_AFTER_CALL_CONTACTS }
        for ((cls, resolver) in resolvers) assertOverrideBlocks(cls, resolver, expected, gates)
        // The Firebase experiment and the SharedPreferences toggles are each read through some resolver.
        assertResolverReads(classes, resolvers, expected.keys)
        // The keys added on 26.43.5 are also checked at register level: some method loads the key and
        // passes that very register as the key argument of a resolver call (a key that only shares a
        // method with another key's resolver read would pass assertResolverReads).
        for (key in listOf(
            "featureInvalidProfileNotification", "featureWhoViewedMe", "featureVerifiedBusinessAwareness",
            "featureBizPriorityCallAwareness", "featureCtTabsMigrationTooltip",
            "ShowSocialProofBanner_60490", "EnableACSPremiumPromo_45105", "featureFamilyPlan", "featureMessagingShortcutNudge",
            "EnableAssistantHintForIncomingCalls_44218", "EnableAssistantHintForOngoingCalls_44401",
            "showDVPostInAppCall_53449", "showDVPostPSTNCallFromACS_56352", "backupGoogleLoginCredManager_61687",
        ) + TELEMETRY_TOGGLE_KEYS) {
            assertPassesKeyToResolver(classes, resolvers, key)
        }
    }

    /** The Drive backup error mapper hands its exception to DriveBackupLog first (#268); the stock code follows unchanged. */
    private fun assertDriveBackupErrorLogged(classes: List<ClassDef>) {
        val (cls, mapper) = classes.methodsWhere { _, m ->
            m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Exception;") &&
                m.strings().containsAll(listOf("storageQuotaExceeded", "usageLimits", "backupSignInRequired", "backup_enabled"))
        }.single()
        val label = "Drive backup error mapper ${cls.type}->${mapper.name}"
        val insns = mapper.instructions()
        check(insns[0].opcode == Opcode.INVOKE_STATIC && insns[0].arguments() == listOf(mapper.implementation!!.registerCount - 1)) { "$label does not pass on its exception" }
        check(insns[0].methodRef()?.let { it.definingClass == DRIVE_BACKUP_LOG && it.name == "failed" } == true) { "$label does not log" }
        check(classes.single { it.type == DRIVE_BACKUP_LOG }.methods.any { it.name == "failed" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Throwable;") }) {
            "DriveBackupLog.failed is missing"
        }
        if (StockMethods.available) {
            val stock = (StockMethods.find(mapper) ?: error("$label has no stock counterpart")).instructions()
            check(insns.drop(1).map { it.opcode } == stock.map { it.opcode }) { "$label: the stock body changed" }
        }
    }

    /** Some method loads [key] with const-string vK and the next instruction that touches vK is a resolver call taking vK as the key. */
    private fun assertPassesKeyToResolver(classes: List<ClassDef>, resolvers: List<Pair<ClassDef, Method>>, key: String) {
        val targets = resolvers.map { (cls, m) -> cls.type to m.name }.toSet()
        val passes = classes.methodsWithString(key).any { (_, m) ->
            val insns = m.instructions()
            insns.indices.filter { insns[it].stringRef() == key }.any { load ->
                val register = (insns[load] as OneRegisterInstruction).registerA
                val use = (load + 1 until insns.size).firstOrNull { i ->
                    insns[i].arguments()?.contains(register) == true ||
                        (insns[i].opcode.setsRegister() && (insns[i] as? OneRegisterInstruction)?.registerA == register)
                } ?: return@any false
                val call = insns[use].methodRef()
                call != null && (call.definingClass to call.name) in targets && call.returnType == "Z" &&
                    call.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", FEATURE_STATE) &&
                    insns[use].arguments()?.getOrNull(1) == register // receiver, key, state
            }
        }
        check(passes) { "no method passes \"$key\" itself as the key of a toggle resolver call" }
    }

    /** Some method other than a resolver loads each key and later calls one of the [resolvers] with it. */
    private fun assertResolverReads(classes: List<ClassDef>, resolvers: List<Pair<ClassDef, Method>>, keys: Set<String>) {
        val targets = resolvers.map { (cls, m) -> cls.type to m.name }.toSet()
        fun Instruction.isResolverCall() = methodRef()?.let {
            (it.definingClass to it.name) in targets && it.returnType == "Z" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", FEATURE_STATE)
        } == true
        val callers = classes.methodsWhere { _, m -> m.implementation != null && m.instructions().any { it.isResolverCall() } }
        for (key in keys) {
            check(callers.any { (_, m) ->
                val insns = m.instructions()
                val load = insns.indexOfFirst { it.stringRef() == key }
                load >= 0 && insns.drop(load + 1).any { it.isResolverCall() }
            }) { "no method passes $key to a toggle resolver" }
        }
    }

    /**
     * The [resolver] starts with "key.equals(p1) -> return value" blocks, each falling through to
     * the next and finally to the stock code; they are parsed until the pattern stops and must be
     * exactly [expected]. A key in [gates] has the 10-instruction gated shape (its Heval Controls
     * gate between the key match and the value, jumping to the same stock path); every other key the
     * plain 6-instruction one.
     */
    private fun assertOverrideBlocks(cls: ClassDef, resolver: Method, expected: Map<String, Int>, gates: Map<String, String>) {
        val label = "${cls.type}.${resolver.name}(String, FeatureState)"
        val insns = resolver.instructions()
        val keyRegister = resolver.implementation!!.registerCount - 2 // this + key + state
        val overrides = mutableMapOf<String, Int>()
        val gated = mutableMapOf<String, String>()
        var start = 0
        while (insns.getOrNull(start)?.opcode == Opcode.CONST_STRING && insns.getOrNull(start + 1)?.methodRef()?.name == "equals") {
            val key = insns[start].stringRef()!!
            val equals = insns[start + 1]
            check(equals.opcode == Opcode.INVOKE_VIRTUAL && equals.methodRef()?.definingClass == "Ljava/lang/String;" &&
                (equals as FiveRegisterInstruction).registerD == keyRegister
            ) { "$label: $key is not compared with p1" }
            check(insns[start + 2].opcode == Opcode.MOVE_RESULT && insns[start + 3].opcode == Opcode.IF_EQZ) { "$label: $key has no branch" }
            val isGated = insns[start + 4].opcode == Opcode.CONST_STRING && insns[start + 5].methodRef()?.name == "isEnabled"
            val size = if (isGated) 10 else 6
            check(insns.branchTarget(start + 3) == start + size) { "$label: a non-matching $key does not fall through" }
            if (isGated) {
                check(assertGate(resolver, insns[start + 4].stringRef()!!, "$label ($key)", at = start + 4) == start + size) {
                    "$label: $key does not resolve as stock while its feature is off"
                }
                gated[key] = insns[start + 4].stringRef()!!
            }
            val value = insns[start + size - 2]
            check(value.opcode == Opcode.CONST_4 && insns[start + size - 1].opcode == Opcode.RETURN) { "$label: $key does not return a constant" }
            check(overrides.put(key, (value as NarrowLiteralInstruction).narrowLiteral) == null) { "$label overrides $key twice" }
            start += size
        }
        check(overrides == expected) { "$label overrides $overrides, expected $expected" }
        check(gated == gates) { "$label gates $gated, expected $gates" }
    }

    private fun assertSwapCallButtons(classes: List<ClassDef>, byType: Map<String, ClassDef>) {
        // The incoming call buttons composable loads the decline and then the answer test tag; the
        // offset(x, y) modifier call right before each now gets its x through a (F)F helper that
        // negates it while the feature is on (decline moves right, answer left) and passes it
        // through while it is off.
        val (cls, buttons) = classes.singleMethod("incoming call buttons composable") { _, m ->
            m.returnType == "V" && AccessFlags.STATIC.isSet(m.accessFlags) && m.implementation != null &&
                m.strings().containsAll(listOf("rejectCallButton", "answerCallButton"))
        }
        val label = "${cls.type}.${buttons.name}"
        val insns = buttons.instructions()
        val modifier = buttons.params().first()
        for (tag in listOf("rejectCallButton", "answerCallButton")) {
            val tagIndex = insns.indexOfFirst { it.opcode == Opcode.CONST_STRING && it.stringRef() == tag }
            check(tagIndex >= 0) { "$label does not load $tag" }
            val offset = (tagIndex - 1 downTo 0).first { index ->
                insns[index].opcode == Opcode.INVOKE_STATIC && insns[index].methodRef()?.returnType == modifier &&
                    insns[index].methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf("F", "F", "I", modifier)
            }
            val x = (insns[offset] as FiveRegisterInstruction).registerC
            val path = assertThroughValueHelper(insns, offset - 2, x, byType, SWAP_CALL_BUTTONS, "F", "$label ($tag offset x)")
            check(path.size == 2 && path[0].opcode == Opcode.NEG_FLOAT && path[1].opcode == Opcode.RETURN &&
                (path[0] as TwoRegisterInstruction).let { it.registerA == it.registerB && it.registerA == (path[1] as OneRegisterInstruction).registerA }
            ) { "$label: the $tag offset helper does not negate x while the feature is on" }
        }

        // The incoming call notification builder: the ()Z call style check after the "Decline"
        // PendingIntent now has its result passed through a (Z)Z helper (false while the feature is
        // on) right after its move-result.
        val (notificationCls, notification) = classes.singleMethod("incoming call notification builder") { _, m ->
            m.returnType == "V" && AccessFlags.STATIC.isSet(m.accessFlags) && m.implementation != null &&
                m.strings().containsAll(listOf("incoming_calls", "Answer", "Decline"))
        }
        val notificationLabel = "${notificationCls.type}.${notification.name}"
        val body = notification.instructions()
        val decline = body.indexOfFirst { it.opcode == Opcode.CONST_STRING && it.stringRef() == "Decline" }
        val check = (decline + 1 until body.size).first { index ->
            body[index].opcode == Opcode.INVOKE_VIRTUAL && body[index].methodRef()?.let { it.returnType == "Z" && it.parameterTypes.isEmpty() } == true
        }
        check(body[check + 1].opcode == Opcode.MOVE_RESULT) { "$notificationLabel does not keep the call style check" }
        val result = (body[check + 1] as OneRegisterInstruction).registerA
        val path = assertThroughValueHelper(body, check + 2, result, byType, SWAP_CALL_BUTTONS, "Z", "$notificationLabel (call style check)")
        check(path.isReturnZero()) { "$notificationLabel: the call style check is not false while the feature is on" }

        // The own layout notification class (the one whose constructor inflates RemoteViews from the
        // six incoming call layouts) passes each layout id through SwapCallButtons.layout(I)I right
        // before new RemoteViews(packageName, layout).
        val swapLayout = byType[SWAP_CALL_LAYOUTS] ?: error("$SWAP_CALL_LAYOUTS is not in the patched dex")
        check(SWAP_CALL_BUTTONS in swapLayout.methods.flatMap { it.strings() }) { "$SWAP_CALL_LAYOUTS does not read $SWAP_CALL_BUTTONS" }
        val inflations = classes.methodsWhere { _, m -> m.name == "<init>" && m.implementation != null }.flatMap { (c, m) ->
            val code = m.instructions()
            code.indices.filter { index ->
                code[index].opcode == Opcode.INVOKE_DIRECT && code[index].methodRef()?.let {
                    it.definingClass == "Landroid/widget/RemoteViews;" && it.name == "<init>" && it.params() == listOf("Ljava/lang/String;", "I")
                } == true && code.getOrNull(index - 2)?.methodRef()?.definingClass == SWAP_CALL_LAYOUTS
            }.map { Triple(c, m, it) }
        }
        check(inflations.size == 6 && inflations.map { it.first.type }.distinct().size == 1) {
            "expected six redirected RemoteViews in one notification class, found ${inflations.map { (c, m, i) -> "${c.type}.${m.name}@$i" }}"
        }
        for ((c, m, index) in inflations) {
            val code = m.instructions()
            val layoutRegister = (code[index] as FiveRegisterInstruction).registerE
            val call = code[index - 2]
            check(code[index - 3].opcode == Opcode.CONST && (code[index - 3] as OneRegisterInstruction).registerA == layoutRegister &&
                call.opcode == Opcode.INVOKE_STATIC_RANGE && call.methodRef()?.name == "layout" && call.methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf("I") &&
                (call as RegisterRangeInstruction).startRegister == layoutRegister && call.registerCount == 1 &&
                code[index - 1].opcode == Opcode.MOVE_RESULT && (code[index - 1] as OneRegisterInstruction).registerA == layoutRegister
            ) { "${c.type}.<init>@$index does not pass its layout constant through SwapCallButtons.layout" }
        }

        assertSwappedNotificationLayouts()
    }

    // Swap call answer and decline buttons, resources. The stock layouts are untouched: decline right
    // before answer in one LinearLayout, the small row with marginEnd 16dp on both and the big row with
    // marginStart 8dp on answer only. Their <name>_heval_swapped copies have answer first, and the
    // margins stay with the slot, so answer takes the first slot's margins. The big copy's button
    // row is shorter (issue #116). The copies of the including layouts include the swapped copies.
    private fun assertSwappedNotificationLayouts() {
        fun Element.margins(): Map<String, Float> =
            (0 until attributes.length).map { attributes.item(it) }
                .filter { it.nodeName.startsWith("android:layout_margin") }
                .associate { it.nodeName to it.nodeValue.removeSuffix("dip").removeSuffix("dp").toFloat() }
        fun Element.previousElement(): Element? {
            var node: Node? = previousSibling
            while (node != null && node !is Element) node = node.previousSibling
            return node as? Element
        }
        fun layout(name: String) = workDir.walkTopDown().singleOrNull { it.name == "$name.xml" && it.parentFile.name == "layout" }
            ?.let { DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(it) }
            ?: error("no decoded layout/$name.xml under $workDir")
        val small = mapOf("android:layout_marginEnd" to 16f)
        val big = mapOf("android:layout_marginStart" to 8f)
        // Margins of the first and the second button, the same in the stock layout and its copy.
        val expected = mapOf(
            "notification_call_incoming" to listOf(small, small),
            "notification_call_incoming_big" to listOf(emptyMap(), big),
        )
        for ((name, margins) in expected) {
            for ((file, first, second) in listOf(
                Triple("${name}_heval_swapped", "button_answer", "button_decline"),
                Triple(name, "button_decline", "button_answer"),
            )) {
                val doc = layout(file)
                val all = doc.getElementsByTagName("*")
                fun view(id: String): Element {
                    val matches = (0 until all.length).map { all.item(it) as Element }
                        .filter { it.getAttribute("android:id").substringAfter('/') == id }
                    return matches.singleOrNull() ?: error("$file.xml: expected one view $id, found ${matches.size}")
                }
                val a = view(first)
                val b = view(second)
                check(b.previousElement() === a && b.parentNode === a.parentNode) { "$file.xml: $first is not right before $second in the same parent" }
                check(a.margins() == margins[0]) { "$file.xml: $first margins ${a.margins()}, expected ${margins[0]}" }
                check(b.margins() == margins[1]) { "$file.xml: $second margins ${b.margins()}, expected ${margins[1]}" }

                // Issue #116: the big copy's button row fits the Android 12+ height cap (8dp gap
                // above, 40dp buttons, 8dp below); the stock big layout keeps 16dp above, no
                // margin below and the 44dp dimen. The collapsed layout's 44dp icon buttons are
                // the same in both.
                val row = a.parentNode as Element
                val buttons = (0 until row.childNodes.length).mapNotNull { row.childNodes.item(it) as? Element }
                val heights = buttons.map { it.getAttribute("android:layout_height") }
                val rowMargins = row.margins()
                val swapped = file.endsWith("_heval_swapped")
                if (name == "notification_call_incoming_big") {
                    check(buttons.size == 3) { "$file.xml: ${buttons.size} views in the button row, expected 3" }
                    val (expectedHeights, expectedRow) = if (swapped) {
                        "40.0dp" to mapOf("android:layout_marginTop" to 8f, "android:layout_marginBottom" to 8f)
                    } else {
                        "@dimen/notification_call_button_big_height" to mapOf("android:layout_marginTop" to 16f)
                    }
                    check(heights.all { it == expectedHeights }) { "$file.xml: button heights $heights, expected $expectedHeights" }
                    check(rowMargins == expectedRow) { "$file.xml: button row margins $rowMargins, expected $expectedRow" }
                } else {
                    check(heights.all { it == "@dimen/notification_call_button_size" }) { "$file.xml: button heights $heights" }
                    check(rowMargins.isEmpty()) { "$file.xml: button row margins $rowMargins, expected none" }
                }
            }
        }
        val includes = mapOf(
            "notification_call_incoming_big_new" to "notification_call_incoming",
            "notification_call_incoming_dark" to "notification_call_incoming",
            "notification_call_incoming_default" to "notification_call_incoming",
            "notification_call_incoming_big_dark" to "notification_call_incoming_big",
            "notification_call_incoming_big_default" to "notification_call_incoming_big",
            "notification_call_incoming_big_dark_new" to "notification_call_incoming_big_new",
            "notification_call_incoming_big_default_new" to "notification_call_incoming_big_new",
        )
        for ((name, inner) in includes) {
            for ((file, target) in listOf("${name}_heval_swapped" to "${inner}_heval_swapped", name to inner)) {
                val layouts = layout(file).getElementsByTagName("include").let { list ->
                    (0 until list.length).map { (list.item(it) as Element).getAttribute("layout") }
                }
                check(layouts == listOf("@layout/$target")) { "$file.xml includes $layouts, expected @layout/$target" }
            }
        }
    }

    /** Indices that a branch, a switch case or an exception handler jumps to. */
    private fun List<Instruction>.jumpTargets(method: Method): Set<Int> {
        val addresses = runningFold(0) { offset, instruction -> offset + instruction.codeUnits }
        val targets = mutableSetOf<Int>()
        forEachIndexed { index, instruction ->
            if (instruction is OffsetInstruction) {
                val target = addresses.indexOf(addresses[index] + instruction.codeOffset)
                val payload = getOrNull(target)
                if (payload is SwitchPayload) {
                    payload.switchElements.forEach { targets += addresses.indexOf(addresses[index] + it.offset) }
                } else {
                    targets += target
                }
            }
        }
        method.implementation?.tryBlocks?.forEach { block ->
            block.exceptionHandlers.forEach { targets += addresses.indexOf(it.handlerCodeAddress) }
        }
        return targets
    }

    private fun Instruction.isCallUiHaptic() = opcode == Opcode.SGET_OBJECT && fieldRef()?.definingClass == CALL_UI_HAPTIC

    /**
     * True when the haptic event built from the CallUIHaptic read at [haptic] is dispatched right
     * away, false when nothing dispatches it, and null when the dispatch sits behind the Disable
     * call button haptics skip gate (dispatched only while that feature is off).
     */
    private fun List<Instruction>.hapticDispatched(method: Method, haptic: Int, label: String): Boolean? {
        val create = this[haptic - 1]
        val init = this[haptic + 1]
        check(create.opcode == Opcode.NEW_INSTANCE && init.opcode == Opcode.INVOKE_DIRECT &&
            init.methodRef()?.params() == listOf(CALL_UI_HAPTIC)
        ) { "$label: the CallUIHaptic at $haptic is not passed to a new haptic event" }
        val event = (create as OneRegisterInstruction).registerA
        fun dispatchAt(index: Int) = getOrNull(index).let { next ->
            (next?.opcode == Opcode.INVOKE_VIRTUAL || next?.opcode == Opcode.INVOKE_INTERFACE) &&
                next.methodRef()?.returnType == "V" && (next as FiveRegisterInstruction).registerCount == 2 && next.registerD == event
        }
        if (getOrNull(haptic + 2)?.stringRef() == DISABLE_CALL_HAPTICS) {
            assertSkipGate(method, DISABLE_CALL_HAPTICS, haptic + 6, haptic + 7, label)
            check(dispatchAt(haptic + 6)) { "$label: the skip gate does not guard the haptic dispatch" }
            return null
        }
        return dispatchAt(haptic + 2)
    }

    /**
     * The R8-merged lambda behind the function reference [handler] the incoming call screen builds,
     * and the instruction range of its switch case (switch target to first return or throw).
     */
    private fun swipeHandlerCase(classes: List<ClassDef>, byType: Map<String, ClassDef>, handler: String): Triple<String, Method, IntRange> {
        val (cls, composable) = classes.singleMethod("incoming call screen with the swipe handlers") { _, m ->
            m.strings().containsAll(listOf("onCallUiSwipeButtonDraggingStateChanged", "onDraggingProgressChanged"))
        }
        val insns = composable.instructions()
        val name = insns.indexOfFirst { it.opcode == Opcode.CONST_STRING && it.stringRef() == handler }
        val constructor = (name + 1 until insns.size).first { insns[it].methodRef()?.name == "<init>" }
        val call = insns[constructor].methodRef()!!
        check(call.params() == listOf("I", "Ljava/lang/Object;", "Ljava/lang/Class;", "Ljava/lang/String;", "Ljava/lang/String;", "I", "B")) {
            "${cls.type}.${composable.name}: $handler goes to $call"
        }
        val range = insns[constructor] as RegisterRangeInstruction
        val caseRegister = range.startRegister + range.registerCount - 1
        val case = (constructor - 1 downTo 0).map { insns[it] }
            .first { it is OneRegisterInstruction && it.registerA == caseRegister && it.opcode.setsRegister() }
            .let { (it as NarrowLiteralInstruction).narrowLiteral }

        val lambda = byType.getValue(call.definingClass)
        val invoke = lambda.methods.single { it.name == "invoke" && it.implementation != null }
        val body = invoke.instructions()
        val addresses = body.runningFold(0) { offset, instruction -> offset + instruction.codeUnits }
        val selector = body.indexOfFirst { it.opcode == Opcode.IGET_BYTE && it.fieldRef()?.definingClass == lambda.type }
        val switch = (selector + 1 until body.size).first { body[it].opcode == Opcode.PACKED_SWITCH || body[it].opcode == Opcode.SPARSE_SWITCH }
        check((body[switch] as OneRegisterInstruction).registerA == (body[selector] as TwoRegisterInstruction).registerA) {
            "${lambda.type}.invoke does not switch on its case field"
        }
        val payload = body[addresses.indexOf(addresses[switch] + (body[switch] as OffsetInstruction).codeOffset)] as SwitchPayload
        val start = payload.switchElements.firstOrNull { it.key == case }
            ?.let { addresses.indexOf(addresses[switch] + it.offset) } ?: (switch + 1)
        val returns = setOf(Opcode.RETURN_OBJECT, Opcode.RETURN_VOID, Opcode.THROW)
        val end = (start until body.size).first { body[it].opcode in returns }
        // A case R8 outlined into a private method of the lambda (26.43.5: onDraggingProgressChanged
        // is invoke-direct {this, arg}, b(Object)Object; move-result-object; return-object), as the
        // patch follows it.
        val delegate = body[start].methodRef()?.takeIf {
            end == start + 2 && it.definingClass == lambda.type && it.name != "<init>" &&
                body[start].opcode in setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE) &&
                body[start + 1].opcode == Opcode.MOVE_RESULT_OBJECT && body[end].opcode == Opcode.RETURN_OBJECT
        } ?: return Triple("${lambda.type}.invoke case $case ($handler)", invoke, start..end)
        val outlined = lambda.methods.single { it.name == delegate.name && it.params() == delegate.params() && it.returnType == delegate.returnType }
        val outlinedBody = outlined.instructions()
        return Triple("${lambda.type}.${outlined.name} (outlined case $case, $handler)", outlined, 0..outlinedBody.indexOfFirst { it.opcode in returns })
    }

    private fun assertDisableCallButtonHaptics(classes: List<ClassDef>, byType: Map<String, ClassDef>) {
        // 1. Every handler that reports an ACCEPT or REJECT call UI action (full screen, details
        // view, PiP) still builds its CONFIRM / REJECT haptic event and dispatches it only while the
        // feature is off (a skip gate jumps over the dispatch). Handlers reporting HANGUP keep
        // dispatching the same REJECT haptic unconditionally.
        val analytics = "Lcom/truecaller/callui/api/internal/analytics/model/"
        val enums = listOf("CallUIActions", "CallUIDetailsViewAction", "CallUIPipActions").map { "$analytics$it;" }
        val answerDecline = enums.flatMap { listOf((it to "ACCEPT") to "CONFIRM", (it to "REJECT") to "REJECT") }.toMap()
        val hangUp = enums.map { it to "HANGUP" }.toSet()
        val gated = mutableSetOf<Pair<String, String>>()
        val kept = mutableSetOf<Pair<String, String>>()
        for (cls in classes) for (method in cls.methods) {
            val insns = method.instructions()
            val actions = insns.indices.filter { index ->
                insns[index].opcode == Opcode.SGET_OBJECT &&
                    insns[index].fieldRef()?.let { (it.definingClass to it.name) in answerDecline || (it.definingClass to it.name) in hangUp } == true
            }
            if (actions.isEmpty()) continue
            // A skip gate's target (right after the dispatch) does not end the straight-line path.
            val targets = insns.jumpTargets(method).filterNot { insns.getOrNull(it - 5)?.stringRef() == DISABLE_CALL_HAPTICS }.toSet()
            for (index in actions) {
                // The haptic read on the straight-line path into the action, as the patch finds it.
                val haptic = (index - 1 downTo 0).firstOrNull { i ->
                    insns[i].isCallUiHaptic() || insns[i].opcode in BLOCK_END_OPCODES || i in targets
                }?.takeIf { insns[it].isCallUiHaptic() } ?: continue
                val field = insns[index].fieldRef()!!
                val action = field.definingClass to field.name
                val label = "${cls.type}.${method.name} (${field.name})"
                if (action in answerDecline) {
                    check(insns[haptic].fieldRef()?.name == answerDecline.getValue(action)) { "$label plays ${insns[haptic].fieldRef()?.name}" }
                    check(insns.hapticDispatched(method, haptic, label) == null) { "$label does not gate its haptic dispatch" }
                    gated += action
                } else {
                    check(insns.hapticDispatched(method, haptic, label) == true) { "$label (hang-up) lost its haptic" }
                    kept += action
                }
            }
        }
        check(gated == answerDecline.keys) { "answer/decline haptics gated for $gated, expected ${answerDecline.keys}" }
        check(kept.isNotEmpty()) { "no hang-up haptic dispatch found to check" }

        // 2. The dragging state case: the CLICK event behind "state != IDLE" is dispatched only while
        // the feature is off.
        run {
            val (label, invoke, block) = swipeHandlerCase(classes, byType, "onCallUiSwipeButtonDraggingStateChanged")
            val insns = invoke.instructions()
            val idle = block.first { insns[it].opcode == Opcode.SGET_OBJECT && insns[it].fieldRef()?.definingClass == SWIPE_DRAGGING_STATE && insns[it].fieldRef()?.name == "IDLE" }
            check(insns[idle + 1].opcode == Opcode.IF_EQ || insns[idle + 1].opcode == Opcode.IF_NE) { "$label does not compare IDLE" }
            val haptic = (idle + 2..block.last).first { insns[it].isCallUiHaptic() }
            check(insns[haptic].fieldRef()?.name == "CLICK") { "$label plays ${insns[haptic].fieldRef()?.name}" }
            check(insns.hapticDispatched(invoke, haptic, label) == null) { "$label does not gate the drag start CLICK" }
        }

        // 3. The dragging progress case: right before the 0.1f compare the progress goes through a
        // (F)F helper that answers 0 while the feature is on, so the looping vibration never starts.
        run {
            val (label, invoke, block) = swipeHandlerCase(classes, byType, "onDraggingProgressChanged")
            val insns = invoke.instructions()
            val threshold = block.first { insns[it].opcode == Opcode.CONST && (insns[it] as NarrowLiteralInstruction).narrowLiteral == 0.1f.toRawBits() }
            val compare = insns[threshold + 3]
            check(compare.opcode == Opcode.CMPG_FLOAT || compare.opcode == Opcode.CMPL_FLOAT) { "$label: no float compare after 0.1f; got ${compare.opcode}" }
            val thresholdRegister = (insns[threshold] as OneRegisterInstruction).registerA
            val progress = (compare as ThreeRegisterInstruction).let { if (it.registerC == thresholdRegister) it.registerB else it.registerC }
            val path = assertThroughValueHelper(insns, threshold + 1, progress, byType, DISABLE_CALL_HAPTICS, "F", "$label (drag progress)")
            check(path.isReturnZero()) { "$label: the progress helper does not answer 0 while the feature is on" }
        }
    }

    private fun assertHidePoorNetworkWarning(classes: List<ClassDef>, apk: File) {
        val tooltipType = "Lcom/truecaller/callui/presentation/ui/components/tooltip/CallUITooltipViewModel\$Type;"
        val signal = "$tooltipType->SIGNAL:$tooltipType"
        fun Instruction.tooltipField() = fieldRef()?.let { "${it.definingClass}->${it.name}:${it.type}" }
        fun Instruction.signalConstructor() = (this as? ReferenceInstruction)?.reference as? MethodReference

        // Stock: the single method that passes Type.SIGNAL to a tooltip constructor, and the
        // no-tooltip constant it returns for another state (a static field of its own type, read
        // and returned right away).
        val stockReaders = patchedApkClasses(apk).flatMap { it.methods }.filter { method ->
            method.instructions().indices.any { index ->
                val insns = method.instructions()
                insns[index].tooltipField() == signal &&
                    insns.getOrNull(index + 1)?.signalConstructor()
                        ?.let { it.name == "<init>" && it.parameterTypes.lastOrNull()?.toString() == tooltipType } == true
            }
        }
        check(stockReaders.size == 1) {
            "stock Type.SIGNAL readers: ${stockReaders.map { "${it.definingClass}->${it.name}" }}"
        }
        val stock = stockReaders.single()
        val stockInsns = stock.instructions()
        val noneFields = stockInsns.indices.mapNotNull { index ->
            val read = stockInsns[index]
            if (read.opcode != Opcode.SGET_OBJECT) return@mapNotNull null
            val field = read.fieldRef() ?: return@mapNotNull null
            if (field.type != field.definingClass || field.type == "Ljava/lang/Object;") return@mapNotNull null
            val ret = stockInsns.getOrNull(index + 1) ?: return@mapNotNull null
            if (ret.opcode != Opcode.RETURN_OBJECT) return@mapNotNull null
            if ((read as OneRegisterInstruction).registerA != (ret as OneRegisterInstruction).registerA) return@mapNotNull null
            "${field.definingClass}->${field.name}:${field.type}"
        }.distinct()
        check(noneFields.size == 1) { "stock no-tooltip constants in ${stock.definingClass}->${stock.name}: $noneFields" }
        val none = noneFields.single()

        // Patched: the gate sits before the SIGNAL tooltip's constructor and answers with the same
        // no-tooltip constant while the feature is on.
        val patched = classes.single { it.type == stock.definingClass }.methods.single {
            it.name == stock.name &&
                it.parameterTypes.map(CharSequence::toString) == stock.parameterTypes.map(CharSequence::toString)
        }
        val insns = patched.instructions()
        val signalIndex = insns.indexOfFirst { it.tooltipField() == signal }
        check(signalIndex > 0) { "${stock.definingClass}->${stock.name} no longer reads Type.SIGNAL" }
        val newInstance = signalIndex - 1
        check(insns[newInstance].opcode == Opcode.NEW_INSTANCE) {
            "the instruction before Type.SIGNAL is ${insns[newInstance].opcode}, not the tooltip constructor"
        }
        val at = newInstance - 6
        val target = assertGate(patched, HIDE_POOR_NETWORK_WARNING, "poor network tooltip", at = at)
        check(target == newInstance) { "the poor network gate falls through to $target, not the stock constructor at $newInstance" }
        check(insns[at + 4].opcode == Opcode.SGET_OBJECT && insns[at + 4].tooltipField() == none) {
            "the poor network gate does not read the stock no-tooltip constant $none; " +
                "got ${insns[at + 4].opcode} ${insns[at + 4].tooltipField()}"
        }
        check(insns[at + 5].opcode == Opcode.RETURN_OBJECT) {
            "the poor network gate does not return the no-tooltip constant; got ${insns[at + 5].opcode}"
        }
    }

    private fun assertClassicCallLogSwipe(classes: List<ClassDef>, byType: Map<String, ClassDef>) {
        // "featureCallLogRevamp" is checked in assertToggleOverrides. The classic lists' RecyclerView
        // setup reads "featureFavouriteContacts" and, with it on, skipped the swipe helper; the
        // result is now replaced with false right before that branch.
        val calls = listOf("addOnItemTouchListener", "addItemDecoration", "setItemAnimator", "setHasFixedSize")
        fun List<Instruction>.recyclerCall(name: String) =
            indexOfFirst { it.methodRef()?.definingClass == RECYCLER_VIEW && it.methodRef()?.name == name }
        val (cls, setup) = classes.singleMethod("call log RecyclerView setup") { _, m ->
            m.returnType == "V" && m.parameterTypes.isEmpty() && m.implementation != null &&
                m.instructions().let { insns -> calls.map { insns.recyclerCall(it) } }.let { it.all { index -> index >= 0 } && it == it.sorted() }
        }
        val label = "${cls.type}.${setup.name}()"
        val insns = setup.instructions()
        val touch = insns.recyclerCall("addOnItemTouchListener")
        val decoration = insns.recyclerCall("addItemDecoration")

        // The touch listener is the swipe helper (it fires ItemEvent.SWIPE_START).
        val listener = (insns[touch] as FiveRegisterInstruction).registerD
        val cast = insns.take(touch).last { it.opcode == Opcode.CHECK_CAST && (it as OneRegisterInstruction).registerA == listener }
        val helperType = ((cast as ReferenceInstruction).reference as TypeReference).type
        val helper = byType[helperType] ?: error("$label: swipe helper $helperType not found")
        check(helper.methods.any { "ItemEvent.SWIPE_START" in it.strings() }) { "$label: $helperType does not fire ItemEvent.SWIPE_START" }

        // invoke ...()Z, move-result vX, then vX through a (Z)Z helper (false while Restore classic
        // call log is on), then if-nez vX past the item decoration. 21t/22t are the if-* formats.
        val branches = (0 until touch).filter { insns[it].opcode.format in setOf(Format.Format21t, Format.Format22t) }
        check(branches.size == 1) { "$label has ${branches.size} branches before its touch listener" }
        val guard = branches.single()
        val register = (insns[guard] as OneRegisterInstruction).registerA
        check(insns[guard].opcode == Opcode.IF_NEZ) { "$label: the swipe guard is ${insns[guard].opcode}, expected if-nez" }
        val path = assertThroughValueHelper(insns, guard - 2, register, byType, RESTORE_CLASSIC_CALL_LOG, "Z", "$label (swipe guard)")
        check(path.isReturnZero()) { "$label: the swipe guard helper does not answer false while the feature is on" }
        val moveResult = insns[guard - 3]
        val toggle = insns[guard - 4].methodRef()
        check(moveResult.opcode == Opcode.MOVE_RESULT && (moveResult as OneRegisterInstruction).registerA == register &&
            toggle?.returnType == "Z" && toggle.parameterTypes.isEmpty()
        ) { "$label: the forced register is not the result of a ()Z toggle read; got ${moveResult.opcode} $toggle" }
        check(insns.branchTarget(guard) > decoration) { "$label: the swipe guard no longer skips the item decoration" }
    }

    private fun assertUseSmsVerification(classes: List<ClassDef>) {
        // #256: a gate right before the selection branch's GOOGLE load returns SMS while the switch
        // is on; while it is off the stock load and comparison run.
        val selections = classes.methodsWhere { _, m ->
            m.returnType == "Ljava/lang/Object;" && m.parameterTypes.isEmpty() &&
                m.instructions().any { it.opcode == Opcode.CONST_STRING && it.stringRef() == USE_SMS_VERIFICATION }
        }
        check(selections.size == 1) { "expected one gated OtpSmsApi selection, found ${selections.map { (c, m) -> "${c.type}.${m.name}" }}" }
        val (cls, method) = selections.single()
        val label = "${cls.type}.${method.name}"
        val insns = method.instructions()
        val gate = insns.indexOfFirst { it.stringRef() == USE_SMS_VERIFICATION }
        val stock = assertGate(method, USE_SMS_VERIFICATION, label, at = gate)
        val scratch = (insns[gate] as OneRegisterInstruction).registerA
        // The patched path: load SMS into the scratch register and return it.
        val sms = insns[gate + 4]
        val ret = insns[gate + 5]
        check(sms.opcode == Opcode.SGET_OBJECT && sms.fieldRef()?.definingClass == OTP_SMS_API && sms.fieldRef()?.name == "SMS" &&
            (sms as OneRegisterInstruction).registerA == scratch && ret.opcode == Opcode.RETURN_OBJECT &&
            (ret as OneRegisterInstruction).registerA == scratch
        ) { "$label: the switch path does not return OtpSmsApi.SMS from v$scratch" }
        // The stock path: the GOOGLE load into the same register, compared with the configured value
        // (a different, live register set by the check-cast right before the gate).
        val google = insns[stock]
        check(stock == gate + 6 && google.opcode == Opcode.SGET_OBJECT && google.fieldRef()?.definingClass == OTP_SMS_API &&
            google.fieldRef()?.name == "GOOGLE" && (google as OneRegisterInstruction).registerA == scratch
        ) { "$label: the gate's stock target is not the GOOGLE load into v$scratch" }
        val cast = insns[gate - 1]
        check(cast.opcode == Opcode.CHECK_CAST && cast.typeRef() == OTP_SMS_API) { "$label: no check-cast to OtpSmsApi before the gate" }
        val configured = (cast as OneRegisterInstruction).registerA
        check(configured != scratch) { "$label: the gate overwrites the configured value v$configured" }
        val compare = insns[stock + 1]
        check(compare.opcode == Opcode.IF_NE && (compare as TwoRegisterInstruction).let {
            setOf(it.registerA, it.registerB) == setOf(configured, scratch)
        }) { "$label: the stock comparison of v$configured with GOOGLE is gone; got ${compare.opcode}" }
    }

    private fun assertFixT9ContactSearch(classes: List<ClassDef>, byType: Map<String, ClassDef>) {
        // The RebuildAll helper and its incremental copy share the shape the patch anchors on.
        val helpers = classes.methodsWhere { _, m ->
            m.returnType == "V" && m.params() == listOf("Landroid/content/Context;") && AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.strings().containsAll(listOf(T9_REBUILD_ALL_KEY, "RefreshT9MappingWorker"))
        }
        val (cloneClass, clone) = helpers.singleOrNull { (_, m) -> m.name == T9_INCREMENTAL_HELPER }
            ?: error("expected one $T9_INCREMENTAL_HELPER, found ${helpers.map { (c, m) -> "${c.type}.${m.name}" }}")
        val (helperClass, helper) = helpers.singleOrNull { (_, m) -> m.name != T9_INCREMENTAL_HELPER }
            ?: error("expected one RefreshT9MappingWorker helper, found ${helpers.map { (c, m) -> "${c.type}.${m.name}" }}")
        check(cloneClass.type == helperClass.type) { "$T9_INCREMENTAL_HELPER is in ${cloneClass.type}, not ${helperClass.type}" }
        val label = "${cloneClass.type}.$T9_INCREMENTAL_HELPER(Context)"
        check(AccessFlags.PUBLIC.isSet(clone.accessFlags) && AccessFlags.STATIC.isSet(clone.accessFlags)) { "$label is not public static" }

        fun List<Instruction>.booleanLoads(name: String) = withIndex().filter { (_, insn) ->
            insn.opcode == Opcode.SGET_OBJECT && insn.fieldRef()?.definingClass == "Ljava/lang/Boolean;" && insn.fieldRef()?.name == name
        }.map { it.index }

        // The copy starts with the Fix T9 contact search gate: while the feature is off it returns
        // at once (nothing is enqueued, as in stock).
        val body = assertGate(clone, FIX_T9_SEARCH, label, branch = Opcode.IF_NEZ)
        val cloneInsns = clone.instructions()
        check(body == 5 && cloneInsns[4].opcode == Opcode.RETURN_VOID) { "$label does not return at once while its feature is off" }
        val copy = cloneInsns.drop(body)

        // The original still enqueues RebuildAll = TRUE; the copy is identical except for FALSE there.
        val stock = helper.instructions()
        val original = stock.booleanLoads("TRUE")
        check(original.size == 1 && stock.booleanLoads("FALSE").isEmpty()) {
            "${helperClass.type}.${helper.name} (RebuildAll helper) was changed: TRUE at $original"
        }
        check(copy.booleanLoads("FALSE") == original && copy.booleanLoads("TRUE").isEmpty()) {
            "$label does not load Boolean.FALSE in place of TRUE; FALSE at ${copy.booleanLoads("FALSE")}, TRUE at ${copy.booleanLoads("TRUE")}"
        }
        check(copy.map { it.opcode } == stock.map { it.opcode } && copy.mapNotNull { it.stringRef() } == helper.strings()) {
            "$label is not a copy of ${helperClass.type}.${helper.name}"
        }

        // TruecallerInit.onCreate calls the copy with p0 right after super.onCreate.
        val onCreate = (byType[TRUECALLER_INIT] ?: error("$TRUECALLER_INIT not found")).method("onCreate", listOf("Landroid/os/Bundle;"))
        val insns = onCreate.instructions()
        val superCall = insns.indexOfFirst {
            (it.opcode == Opcode.INVOKE_SUPER || it.opcode == Opcode.INVOKE_SUPER_RANGE) && it.methodRef()?.name == "onCreate"
        }
        check(superCall >= 0) { "TruecallerInit.onCreate does not call super.onCreate" }
        val call = insns.getOrNull(superCall + 1)
        val p0 = onCreate.implementation!!.registerCount - 2 // this + Bundle
        check(call?.opcode == Opcode.INVOKE_STATIC_RANGE && call.methodRef()?.definingClass == helperClass.type &&
            call.methodRef()?.name == T9_INCREMENTAL_HELPER && (call as RegisterRangeInstruction).startRegister == p0 && call.registerCount == 1
        ) { "TruecallerInit.onCreate does not call $label with p0 after super.onCreate; got ${call?.opcode} ${call?.methodRef()}" }
    }

    private fun assertHideBusinessMedia(classes: List<ClassDef>) {
        // 1. The BusinessDetailsModel constructor passes brandMedia (p6) through morpheBrandMedia,
        // which returns a new empty ArrayList while Hide business media is on, the list otherwise.
        val (modelClass, _) = classes.singleMethod("BusinessDetailsModel.toString") { _, m ->
            m.name == "toString" && m.strings().any { it.startsWith("BusinessDetailsModel(description=") } &&
                ", brandMedia=" in m.strings()
        }
        // The six fields lead the parameter list (26.43.5 appended a contactId Long).
        val leading = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", CONTACT_TYPE, "Ljava/lang/String;", "Ljava/util/ArrayList;")
        val constructor = modelClass.methods.single { it.name == "<init>" && it.implementation != null && it.params().take(6) == leading }
        val label = "${modelClass.type}.<init>"
        // p0 = v(registers - ins); this + the six object parameters before brandMedia make it p6.
        val ins = 1 + constructor.params().sumOf { if (it == "J" || it == "D") 2L else 1L }.toInt()
        val p6 = constructor.implementation!!.registerCount - ins + 6
        val insns = constructor.instructions()
        val call = insns.getOrNull(0)
        check(call?.opcode == Opcode.INVOKE_STATIC_RANGE && call.methodRef()?.definingClass == modelClass.type &&
            call.methodRef()?.name == BRAND_MEDIA_HELPER && call.methodRef()?.returnType == "Ljava/util/ArrayList;" &&
            (call as RegisterRangeInstruction).startRegister == p6 && call.registerCount == 1
        ) { "$label does not start with $BRAND_MEDIA_HELPER(p6); got ${call?.opcode} ${call?.methodRef()}" }
        val result = insns.getOrNull(1)
        check(result?.opcode == Opcode.MOVE_RESULT_OBJECT && (result as OneRegisterInstruction).registerA == p6) {
            "$label does not put the $BRAND_MEDIA_HELPER result in p6; got ${result?.opcode}"
        }
        val stored = insns.drop(2).single { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef()?.type == "Ljava/util/ArrayList;" }
        check((stored as TwoRegisterInstruction).registerA == p6) { "$label does not store p6 as brandMedia" }
        val helper = modelClass.method(BRAND_MEDIA_HELPER, listOf("Ljava/util/ArrayList;"))
        val helperLabel = "${modelClass.type}.$BRAND_MEDIA_HELPER"
        check(AccessFlags.STATIC.isSet(helper.accessFlags) && helper.returnType == "Ljava/util/ArrayList;") { "$helperLabel is not a static ArrayList getter" }
        val stockPath = assertGate(helper, HIDE_BUSINESS_MEDIA, helperLabel)
        val h = helper.instructions()
        val list = h[4]
        check(stockPath == 7 && list.opcode == Opcode.NEW_INSTANCE && ((list as ReferenceInstruction).reference as TypeReference).type == "Ljava/util/ArrayList;" &&
            h[5].opcode == Opcode.INVOKE_DIRECT_RANGE && h[5].methodRef()?.definingClass == "Ljava/util/ArrayList;" && h[5].methodRef()?.name == "<init>" &&
            h[5].methodRef()?.parameterTypes?.isEmpty() == true && h[6].opcode == Opcode.RETURN_OBJECT &&
            (h[6] as OneRegisterInstruction).registerA == (list as OneRegisterInstruction).registerA
        ) { "$helperLabel does not return a new empty ArrayList while its feature is on" }
        val p0 = helper.implementation!!.registerCount - 1
        check(h.size == 8 && h[7].opcode == Opcode.RETURN_OBJECT && (h[7] as OneRegisterInstruction).registerA == p0) {
            "$helperLabel does not return the list unchanged while its feature is off"
        }

        // 2. BusinessDetailsScreen clears its video thumbnail slot (p4; a Function2 up to 26.45.5, an R8
        // implementor of it since 26.46.7, so any object type) first.
        val (screenClass, screen) = classes.singleMethod("BusinessDetailsScreen") { _, m ->
            AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" && m.params().size == 7 &&
                m.params()[1] == modelClass.type && m.params()[4].startsWith("L") &&
                m.strings().containsAll(listOf("BusinessDetailsScreen", "BusinessDesTitle"))
        }
        val p4 = screen.implementation!!.registerCount - 7 + 4 // static, 7 single-register parameters
        // The gate's patched path clears p4 and falls through into the stock code.
        check(assertGate(screen, HIDE_BUSINESS_MEDIA, "${screenClass.type}.${screen.name}") == 5) {
            "${screenClass.type}.${screen.name}: the gate does not skip only the clear"
        }
        val clear = screen.instructions().getOrNull(4)
        check(clear?.opcode == Opcode.CONST_16 && (clear as OneRegisterInstruction).registerA == p4 &&
            (clear as NarrowLiteralInstruction).narrowLiteral == 0
        ) { "${screenClass.type}.${screen.name} does not clear p4 (const/16 p4, 0x0) after the gate; got ${clear?.opcode}" }
        check(screen.instructions().drop(5).any { it.opcode == Opcode.MOVE_OBJECT_FROM16 && (it as TwoRegisterInstruction).registerB == p4 }) {
            "${screenClass.type}.${screen.name} no longer reads p4"
        }

        // 3. The verified business campaign toggles are checked in assertToggleOverrides.
    }

    private fun assertHideCallLogFilters(classes: List<ClassDef>, byType: Map<String, ClassDef>) {
        // 1. The filter row composable (static, void, 14 parameters since 26.45.5, "filtersStartPadding")
        // returns at once while the feature is on.
        val (rowClass, row) = classes.singleMethod("call log filter row") { _, m ->
            AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" && m.params().size == 14 &&
                m.params()[2] == "Lkotlin/jvm/functions/Function1;" && m.params()[4] == "I" &&
                m.params()[6] == "Lkotlin/jvm/functions/Function0;" && m.params()[7] == "Z" &&
                "filtersStartPadding" in m.strings()
        }
        val rowLabel = "${rowClass.type}.${row.name} (call log filter row)"
        check(assertGate(row, HIDE_CALL_LOG_FILTERS, rowLabel) == 5 && row.instructions()[4].opcode == Opcode.RETURN_VOID) {
            "$rowLabel does not return at once while the feature is on"
        }

        // 2. The filter setter TruecallerInit uses for the intent extras (the (FilterType)V call after
        // "set_missed_filter" and FilterType.MISSED in onNewIntent) loads FilterType.NONE into p1 right
        // after its gate (while the feature is on).
        fun Instruction.setterCall() = methodRef()?.takeIf {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(CALL_LOG_FILTER_TYPE)
        }
        val init = byType[TRUECALLER_INIT] ?: error("$TRUECALLER_INIT not found")
        val onNewIntent = init.method("onNewIntent", listOf("Landroid/content/Intent;")).instructions()
        val extra = onNewIntent.indexOfFirst { it.stringRef() == "set_missed_filter" }
        check(extra >= 0) { "TruecallerInit.onNewIntent no longer reads set_missed_filter" }
        val missed = (extra until onNewIntent.size).first { onNewIntent[it].fieldRef()?.let { f ->
            f.definingClass == CALL_LOG_FILTER_TYPE && f.name == "MISSED"
        } == true }
        val setterRef = (missed until onNewIntent.size).firstNotNullOf { onNewIntent[it].setterCall() }
        val setter = (byType[setterRef.definingClass] ?: error("${setterRef.definingClass} not found"))
            .method(setterRef.name, listOf(CALL_LOG_FILTER_TYPE))
        val label = "${setterRef.definingClass}.${setterRef.name}(FilterType)"
        val p1 = setter.implementation!!.registerCount - 1 // this + one FilterType parameter
        check(assertGate(setter, HIDE_CALL_LOG_FILTERS, label) == 5) { "$label: the gate does not skip the forced filter" }
        val first = setter.instructions().getOrNull(4)
        check(first?.opcode == Opcode.SGET_OBJECT && (first as OneRegisterInstruction).registerA == p1 &&
            first.fieldRef()?.let { it.definingClass == CALL_LOG_FILTER_TYPE && it.name == "NONE" } == true
        ) { "$label does not load sget-object p1, FilterType.NONE after its gate; got ${first?.opcode} ${first?.fieldRef()}" }
        // The forced value reaches the coroutine that reloads the list (a constructor taking the FilterType),
        // with nothing writing p1 before it (R8 reuses p1 for a constant afterwards).
        val insns = setter.instructions()
        val reload = insns.indexOfFirst { insn ->
            insn.methodRef()?.let { it.name == "<init>" && CALL_LOG_FILTER_TYPE in it.parameterTypes.map(CharSequence::toString) } == true
        }
        check(reload > 0 && (insns[reload] as? FiveRegisterInstruction)?.let { five ->
            listOf(five.registerC, five.registerD, five.registerE, five.registerF, five.registerG).take(five.registerCount).contains(p1)
        } == true) { "$label does not pass p1 to the reload coroutine" }
        check((5 until reload).none { insns[it] is OneRegisterInstruction && insns[it].opcode.setsRegister() && (insns[it] as OneRegisterInstruction).registerA == p1 }) {
            "$label overwrites p1 before the reload coroutine"
        }
        // onCreate and onNewIntent select filters through this one setter only.
        for (name in listOf("onCreate", "onNewIntent")) {
            val calls = init.methods.filter { it.name == name }.flatMap { m -> m.instructions().mapNotNull { it.setterCall() } }
            check(calls.isNotEmpty() && calls.all { it.definingClass == setterRef.definingClass && it.name == setterRef.name }) {
                "TruecallerInit.$name selects filters through ${calls.map { "${it.definingClass}->${it.name}" }.distinct()}, not $label"
            }
        }
    }

    private fun assertHideListItems(classes: List<ClassDef>) {
        // "Hide frequently called contacts" and "Hide important senders": in each list builder
        // (invoke(Object)Object loading the item key), the key goes to a static void item helper,
        // and the nearest branch before it that jumps past that call now has the feature's skip gate
        // right before it, jumping to the same target: while the feature is on the item is never
        // added, while it is off the stock branch decides.
        for ((key, guardOpcode, feature) in listOf(
            Triple("frequent_contacts_id", Opcode.IF_EQZ, HIDE_FREQUENT_CONTACTS),
            Triple("important-senders-header", Opcode.IF_LT, HIDE_IMPORTANT_SENDERS),
        )) {
            val (cls, builder) = classes.singleMethod("$key list builder") { _, m ->
                m.name == "invoke" && m.returnType == "Ljava/lang/Object;" && m.params() == listOf("Ljava/lang/Object;") && key in m.strings()
            }
            val label = "${cls.type}.${builder.name} ($key)"
            val insns = builder.instructions()
            val keyIndex = insns.indexOfFirst { it.stringRef() == key }
            val keyRegister = (insns[keyIndex] as OneRegisterInstruction).registerA
            val addCall = (keyIndex + 1 until insns.size).first { insns[it].arguments()?.contains(keyRegister) == true }
            check(insns[addCall].opcode == Opcode.INVOKE_STATIC && insns[addCall].methodRef()?.returnType == "V") {
                "$label does not pass the key to a static void item helper; got ${insns[addCall].opcode} ${insns[addCall].methodRef()}"
            }
            val guard = (keyIndex - 1 downTo 0).firstOrNull {
                insns[it].opcode in (if (guardOpcode == Opcode.IF_LT) setOf(Opcode.IF_LT, Opcode.IF_NEZ) else setOf(Opcode.IF_EQZ)) &&
                    insns.branchTarget(it) > addCall
            } ?: error("$label has no guard that skips the item")
            // Important senders: up to 26.45.5 the nearest guard is the if-lt on the size; since 26.46.7 an
            // if-nez on List.isEmpty() sits after it (same target) and the gate goes before that if-nez.
            val stockGuard = if (guardOpcode == Opcode.IF_LT && insns[guard].opcode == Opcode.IF_NEZ) {
                // Skip the four gate instructions right before the if-nez (the gate's own if-nez has the same target).
                (guard - 5 downTo 0).first { insns[it].opcode.name.startsWith("if-") && insns.branchTarget(it) == insns.branchTarget(guard) }
            } else guard
            check(insns[stockGuard].opcode == guardOpcode) { "$label is guarded by ${insns[stockGuard].opcode}, expected $guardOpcode" }
            assertSkipGate(builder, feature, guard, insns.branchTarget(guard), label)
            if (guardOpcode == Opcode.IF_LT) {
                // The guard compares importantSenders.size() (List.size, then move-result into its first register).
                val sizeRegister = (insns[stockGuard] as TwoRegisterInstruction).registerA
                val result = (stockGuard - 1 downTo 0).first {
                    insns[it].opcode.setsRegister() && (insns[it] as? OneRegisterInstruction)?.registerA == sizeRegister
                }
                check(insns[result].opcode == Opcode.MOVE_RESULT && insns[result - 1].methodRef()?.let {
                    it.definingClass == "Ljava/util/List;" && it.name == "size"
                } == true) { "$label: the guard does not compare a List.size() result" }
            }
        }
    }

    private fun assertHideInboxCategories(classes: List<ClassDef>, byType: Map<String, ClassDef>, allPatches: Set<Patch>) {
        // "Hide inbox categories" (#249): Business Home's list builder (invoke(Object)Object loading
        // "available-filters", found as the patch does) adds the Categories tiles behind
        // `if (filters != null && !filters.isEmpty())`. Right before the stock if-nez on the isEmpty()
        // result vR the patch adds three instructions: the same if-nez vR (same target), then
        // invoke-static/range {vState}, State.morpheHideInboxCategories(State)Z and move-result vR, so
        // the stock if-nez also skips the item while the helper answers true.
        val patch = allPatches.single { p -> p.name == "Hide inbox categories" && p.compatibility.orEmpty().any { it.packageName == PKG } }
        // #254: selected by default; its switch (registry default off) keeps it stock.
        check(patch.default) { "Hide inbox categories is not selected by default" }
        val key = "available-filters"
        val (cls, builder) = classes.singleMethod("$key list builder") { _, m ->
            m.name == "invoke" && m.returnType == "Ljava/lang/Object;" && m.params() == listOf("Ljava/lang/Object;") && key in m.strings()
        }
        val label = "${cls.type}.${builder.name} ($key)"
        val insns = builder.instructions()
        check(insns.count { it.stringRef() == key } == 1) { "$label loads \"$key\" more than once" }
        val keyIndex = insns.indexOfFirst { it.stringRef() == key }
        val keyRegister = (insns[keyIndex] as OneRegisterInstruction).registerA
        val addCall = (keyIndex + 1 until insns.size).first { insns[it].arguments()?.contains(keyRegister) == true }
        check(insns[addCall].opcode == Opcode.INVOKE_STATIC && insns[addCall].methodRef()?.returnType == "V") {
            "$label does not pass the key to a static void item helper; got ${insns[addCall].opcode} ${insns[addCall].methodRef()}"
        }

        // 1. The stock guard: the nearest if-nez before the key that jumps past the item. Its target is
        // the stock skip target, the instruction right after the item call.
        val guard = (keyIndex - 1 downTo 0).firstOrNull { insns[it].opcode == Opcode.IF_NEZ && insns.branchTarget(it) > addCall }
            ?: error("$label has no if-nez that skips the item")
        val target = insns.branchTarget(guard)
        check(target == addCall + 1) { "$label: the Categories guard jumps to $target, not right past the item call at $addCall" }
        val resultRegister = (insns[guard] as OneRegisterInstruction).registerA

        // 2. The three inserted instructions, right before the guard and before the key.
        check(guard >= 6 && guard - 3 < keyIndex) { "$label: no room for the Categories gate before the key" }
        val (repeat, helperCall, helperResult) = insns.subList(guard - 3, guard)
        check(repeat.opcode == Opcode.IF_NEZ && (repeat as OneRegisterInstruction).registerA == resultRegister &&
            insns.branchTarget(guard - 3) == target
        ) { "$label: the stock isEmpty() test is not kept as if-nez v$resultRegister to the skip target; got ${repeat.opcode}" }
        val helperRef = helperCall.methodRef()
        check(helperCall.opcode == Opcode.INVOKE_STATIC_RANGE && helperRef?.name == INBOX_CATEGORIES_HELPER &&
            helperRef.returnType == "Z" && helperRef.params() == listOf(helperRef.definingClass) &&
            (helperCall as RegisterRangeInstruction).registerCount == 1
        ) { "$label does not call $INBOX_CATEGORIES_HELPER(State)Z on one register; got ${helperCall.opcode} $helperRef" }
        val stateRegister = (helperCall as RegisterRangeInstruction).startRegister
        check(helperResult.opcode == Opcode.MOVE_RESULT && (helperResult as OneRegisterInstruction).registerA == resultRegister) {
            "$label does not put the helper's answer into the guard register v$resultRegister"
        }

        // 3. Before them is the stock test: move-result vR of isEmpty() on the list read from the state's
        // filters field through the same state register, which nothing writes between that read and the
        // helper call (the helper gets the same state object).
        val isEmptyCall = insns[guard - 5]
        check(insns[guard - 4].opcode == Opcode.MOVE_RESULT && (insns[guard - 4] as OneRegisterInstruction).registerA == resultRegister &&
            isEmptyCall.opcode == Opcode.INVOKE_INTERFACE && isEmptyCall.methodRef()?.name == "isEmpty"
        ) { "$label: the guard register is not the stock isEmpty() result; got ${isEmptyCall.opcode} ${isEmptyCall.methodRef()}" }
        val listRegister = (isEmptyCall as FiveRegisterInstruction).registerC
        val read = (guard - 6 downTo 0).first { insns[it].opcode.setsRegister() && (insns[it] as? OneRegisterInstruction)?.registerA == listRegister }
        check(insns[read].opcode == Opcode.IGET_OBJECT && (insns[read] as TwoRegisterInstruction).registerB == stateRegister) {
            "$label: the filters list is not read from the helper's state register v$stateRegister"
        }
        check((read + 1 until guard - 2).none { insns[it].opcode.setsRegister() && (insns[it] as? OneRegisterInstruction)?.registerA == stateRegister }) {
            "$label overwrites the state register v$stateRegister before the helper call"
        }
        val stateType = insns[read].fieldRef()!!.definingClass
        check(helperRef.definingClass == stateType) { "$label: the helper is on ${helperRef.definingClass}, not the state class $stateType" }
        val stateClass = byType.getValue(stateType)
        val toString = stateClass.method("toString", emptyList())
        check(toString.strings().any { it.startsWith("BusinessHomeScreenState(") }) { "$stateType is not BusinessHomeScreenState" }
        val fields = toStringFields(toString, stateType) { byType[it] }
        val filters = fields.single { it.first == "filters" }.second
        val recents = fields.single { it.first == "recents" }.second
        check(insns[read].fieldRef() == filters) { "$label: the tested list is ${insns[read].fieldRef()}, not filters ($filters)" }

        // 4. The helper reads the state's recents and asks the extension: iget-object v0, p0, recents;
        // invoke-static {v0}, InboxCategories.hide(Object)Z; move-result v0; return v0.
        val helper = stateClass.method(INBOX_CATEGORIES_HELPER, listOf(stateType))
        check(AccessFlags.STATIC.isSet(helper.accessFlags) && AccessFlags.PUBLIC.isSet(helper.accessFlags)) { "$stateType.$INBOX_CATEGORIES_HELPER is not public static" }
        val h = helper.instructions()
        val p0 = helper.implementation!!.registerCount - 1
        val hide = h.getOrNull(1)?.methodRef()
        check(h.size == 4 && h[0].opcode == Opcode.IGET_OBJECT && h[0].fieldRef() == recents && (h[0] as TwoRegisterInstruction).registerB == p0 &&
            h[1].opcode == Opcode.INVOKE_STATIC && hide?.definingClass == INBOX_CATEGORIES_EXTENSION && hide.name == "hide" &&
            hide.params() == listOf("Ljava/lang/Object;") && hide.returnType == "Z" &&
            (h[1] as FiveRegisterInstruction).registerCount == 1 &&
            (h[1] as FiveRegisterInstruction).registerC == (h[0] as TwoRegisterInstruction).registerA &&
            h[2].opcode == Opcode.MOVE_RESULT && h[3].opcode == Opcode.RETURN &&
            (h[2] as OneRegisterInstruction).registerA == (h[3] as OneRegisterInstruction).registerA
        ) { "$stateType.$INBOX_CATEGORIES_HELPER does not return InboxCategories.hide(recents); got ${h.map { it.opcode }}" }
        // The extension asks the feature switch and tests the recents for a non-empty Collection.
        val extension = byType[INBOX_CATEGORIES_EXTENSION] ?: error("$INBOX_CATEGORIES_EXTENSION is not in the patched dex")
        val extensionInsns = extension.methods.flatMap { it.instructions() }
        check(extension.method("hide", listOf("Ljava/lang/Object;")).instructions().any {
            it.methodRef()?.let { c -> c.definingClass == HEVAL_SETTINGS_CLASS && c.name == "isEnabled" } == true
        } && extensionInsns.any { it.stringRef() == HIDE_INBOX_CATEGORIES }) { "InboxCategories.hide does not ask HevalSettings.isEnabled(\"$HIDE_INBOX_CATEGORIES\")" }
        check(extensionInsns.any { it.opcode == Opcode.INSTANCE_OF && it.typeRef() == "Ljava/util/Collection;" } &&
            extensionInsns.any { it.methodRef()?.let { c -> c.definingClass == "Ljava/util/Collection;" && c.name == "isEmpty" } == true }
        ) { "InboxCategories does not test the recents for a non-empty Collection" }

        // 5. Apart from the three inserted instructions and other features' four-instruction skip gates
        // (Hide important senders), the builder is the stock method with the stock register count:
        // every stock register, including those the "important-senders-header" and Recents items read
        // after the block, keeps its stock code.
        val stock = StockMethods.find(builder) ?: error("stock $label not found")
        check(builder.implementation!!.registerCount == stock.implementation!!.registerCount) {
            "$label has ${builder.implementation!!.registerCount} registers, stock ${stock.implementation!!.registerCount}"
        }
        val rank = insns.indices.filter { insns[it].opcode != Opcode.NOP }.withIndex().associate { (k, index) -> index to k }
        // The other gates: const-string "<feature>", invoke-static/range HevalSettings.isEnabled, move-result,
        // if-*. Only Hide important senders gates this builder.
        val gates = insns.indices.filter { i ->
            insns[i].opcode == Opcode.CONST_STRING &&
                insns.getOrNull(i + 1)?.methodRef()?.let { it.definingClass == HEVAL_SETTINGS_CLASS && it.name == "isEnabled" } == true &&
                insns.getOrNull(i + 2)?.opcode == Opcode.MOVE_RESULT && insns.getOrNull(i + 3)?.opcode?.name?.startsWith("if-") == true
        }
        check(gates.map { insns[it].stringRef() } == listOf(HIDE_IMPORTANT_SENDERS)) {
            "$label has the feature gates ${gates.map { insns[it].stringRef() }}, expected only $HIDE_IMPORTANT_SENDERS"
        }
        val removed = sortedSetOf(rank.getValue(guard - 3), rank.getValue(guard - 2), rank.getValue(guard - 1))
        gates.forEach { gate -> (gate until gate + 4).forEach { removed += rank.getValue(it) } }
        // Branch and switch-case targets are renumbered as if the removed instructions were not there.
        val reduced = builder.normalizedInstructions { to -> to - removed.count { it < to } }.filterIndexed { i, _ -> i !in removed }
        val stockBody = stock.normalizedInstructions()
        check(reduced == stockBody) {
            val diff = reduced.indices.firstOrNull { reduced[it] != stockBody.getOrNull(it) }
            "$label differs from stock beyond the inserted instructions; first difference at $diff: " +
                "${diff?.let { reduced[it] }} vs ${diff?.let { stockBody.getOrNull(it) }}"
        }
    }

    private fun assertHideInboxCards(classes: List<ClassDef>, allPatches: Set<Patch>) {
        // "Hide inbox cards": the Messages inbox builder (found by its banner keys and the BannerItem
        // filter calls, as the patch does) checks ArrayList.isEmpty() on the filtered banner list
        // right before the card carousel (spacer, item keyed 1111111, spacer). The skip gate sits
        // right before that if-nez and jumps to its target, past the carousel; the other banners'
        // keys are all outside the skipped range, and the gate id occurs nowhere else.
        val (cls, builder) = classes.singleMethod("inbox list builder") { _, m ->
            val strings = m.strings()
            m.name == "invoke" && m.returnType == "Ljava/lang/Object;" && m.params() == listOf("Ljava/lang/Object;") &&
                "filteringMessagesBanner" in strings && m.instructions().any { it.methodRef()?.definingClass == BANNER_ITEM }
        }
        val label = "${cls.type}.${builder.name} (inbox cards)"
        for (name in listOf("Hide inbox cards", "Disable Who viewed me")) {
            val patch = allPatches.single { p -> p.name == name && p.compatibility.orEmpty().any { it.packageName == PKG } }
            check(patch.default) { "$name is not selected by default (#254)" }
        }
        val insns = builder.instructions()
        val isEmpty = insns.indices.filter {
            insns[it].methodRef()?.let { c -> c.definingClass == "Ljava/util/ArrayList;" && c.name == "isEmpty" } == true
        }.singleOrNull() ?: error("$label does not call ArrayList.isEmpty() exactly once")
        check(insns[isEmpty + 1].opcode == Opcode.MOVE_RESULT) { "$label: isEmpty() result is not moved" }
        val resultRegister = (insns[isEmpty + 1] as OneRegisterInstruction).registerA
        // The gate: const-string, isEnabled, move-result, if-nez (4 instructions), then the stock if-nez.
        val guard = isEmpty + 6
        check(insns[guard].opcode == Opcode.IF_NEZ && (insns[guard] as OneRegisterInstruction).registerA == resultRegister) {
            "$label: the carousel guard is not an if-nez on the isEmpty() result right after the gate; got ${insns[guard].opcode}"
        }
        val target = insns.branchTarget(guard)
        assertSkipGate(builder, HIDE_INBOX_CARDS, guard, target, label)
        val gateRegister = (insns[isEmpty + 2] as OneRegisterInstruction).registerA
        check(gateRegister != resultRegister) { "$label: the gate overwrites the isEmpty() result register v$resultRegister" }

        // The skipped range is the carousel only: its Integer key and a static void item call, none
        // of the other banner keys or the conversations' items.
        val skipped = guard + 1 until target
        check(skipped.any { (insns[it] as? NarrowLiteralInstruction)?.narrowLiteral == 1111111 }) { "$label: the carousel key 1111111 is not skipped" }
        check(skipped.any { insns[it].methodRef()?.let { c -> c.definingClass == "Ljava/lang/Integer;" && c.name == "valueOf" } == true }) {
            "$label: the carousel key is not boxed inside the skipped range"
        }
        val boxedAt = skipped.first { insns[it].methodRef()?.let { c -> c.definingClass == "Ljava/lang/Integer;" && c.name == "valueOf" } == true }
        check(insns[boxedAt + 1].opcode == Opcode.MOVE_RESULT_OBJECT) { "$label: the boxed key is not moved to a register" }
        val keyRegister = (insns[boxedAt + 1] as OneRegisterInstruction).registerA
        val itemCall = skipped.first { it > boxedAt + 1 && insns[it].opcode == Opcode.INVOKE_STATIC && insns[it].methodRef()?.returnType == "V" }
        check(insns[itemCall].arguments()?.contains(keyRegister) == true) { "$label: the item call does not take the boxed key in v$keyRegister" }
        // Exactly one item helper call (the keyed item); the two spacers are another static void helper.
        val itemHelper = insns[itemCall].methodRef()
        check(skipped.count { insns[it].opcode == Opcode.INVOKE_STATIC && insns[it].methodRef() == itemHelper } == 1) {
            "$label: the skipped range does not hold exactly one item helper call"
        }
        check(skipped.count { insns[it].opcode == Opcode.INVOKE_STATIC && insns[it].methodRef()?.returnType == "V" } == 3) {
            "$label: the skipped range is not spacer + item + spacer (3 static void calls)"
        }
        check(skipped.none { insns[it].stringRef() != null }) { "$label: the skipped range holds a keyed item" }
        for (key in listOf("FraudModelUserOnboardBanner", "OverrideCategoryBanner", "filteringMessagesBanner")) {
            val at = insns.indexOfFirst { it.stringRef() == key }
            check(at in 0 until guard - 5) { "$label: \"$key\" is not an untouched item before the carousel gate" }
        }
        for (key in listOf("messageSyncStateBanner", "markAllAsReadUndoBanner", "markAllAsReadBanner")) {
            val at = insns.indexOfFirst { it.stringRef() == key }
            check(at >= target) { "$label: \"$key\" is not an item after the carousel" }
        }
        // Only one gate on this feature, in this one method.
        val gates = classes.flatMap { c ->
            c.methods.filter { m -> m.instructions().any { it.stringRef() == HIDE_INBOX_CARDS } }.map { c.type to it.name }
        }
        check(gates.size == 1 && gates.single().first == cls.type) { "The $HIDE_INBOX_CARDS gate is in $gates, expected only $label" }
        check(builder.instructions().count { it.stringRef() == HIDE_INBOX_CARDS } == 1) { "$label has more than one inbox cards gate" }
    }

    private fun assertHideProfileMenuItems(classes: List<ClassDef>, byType: Map<String, ClassDef>, allPatches: Set<Patch>, apk: File) {
        val patch = allPatches.single { p -> p.name == PROFILE_MENU_PATCH && p.compatibility.orEmpty().any { it.packageName == PKG } }
        check(patch.default) { "$PROFILE_MENU_PATCH is not selected by default (#254)" }
        fun isEnabledCall(insn: Instruction?, register: Int) = insn?.methodRef()?.let {
            it.definingClass == HEVAL_SETTINGS_CLASS && it.name == "isEnabled"
        } == true && insn.arguments() == listOf(register)
        fun helperOf(insn: Instruction, label: String): Method {
            val ref = insn.methodRef() ?: error("$label: no helper call")
            val helper = (byType[ref.definingClass] ?: error("${ref.definingClass} not found")).method(ref.name, ref.parameterTypes.map(CharSequence::toString))
            check(AccessFlags.STATIC.isSet(helper.accessFlags)) { "$label: ${ref.definingClass}.${ref.name} is not static" }
            return helper
        }
        fun stateClass(prefix: String): Pair<ClassDef, Method> = classes.singleMethod("$prefix toString") { _, m ->
            m.name == "toString" && m.parameterTypes.isEmpty() && m.strings().any { it.startsWith(prefix) }
        }
        fun stateField(cls: ClassDef, toString: Method, label: String, type: String): FieldReference =
            toStringFields(toString, cls.type) { byType[it] }.filter { (name, field) -> name == label && field.type == type }
                .map { it.second }.distinctBy { it.name }.singleOrNull() ?: error("${cls.type}.toString does not print one $label")
        fun FieldReference.storedBy(insn: Instruction) = insn.fieldRef()?.let { it.definingClass == definingClass && it.name == name } == true

        // 1. Rows: each MenuItemUiState constructor passes (item, isVisible) through a static
        // (MenuItem, Z)Z helper right before it stores isVisible. The helper keeps a hidden row
        // hidden, and for each of the four rows compares the item with its MenuItem constant, loads
        // that row's feature id and asks isEnabled: true gives false (row dropped), else isVisible.
        val (rowClass, rowToString) = stateClass("MenuItemUiState(item=")
        val item = stateField(rowClass, rowToString, "item", PROFILE_MENU_ITEM)
        val visible = stateField(rowClass, rowToString, "isVisible", "Z")
        var rowStores = 0
        for (constructor in rowClass.methods.filter { it.name == "<init>" && it.implementation != null }) {
            val label = "${rowClass.type}.<init>(${constructor.params().joinToString()})"
            val insns = constructor.instructions()
            val itemStore = insns.singleOrNull { it.opcode == Opcode.IPUT_OBJECT && item.storedBy(it) } ?: continue
            val itemRegister = (itemStore as TwoRegisterInstruction).registerA
            for (index in insns.indices.filter { insns[it].opcode == Opcode.IPUT_BOOLEAN && visible.storedBy(insns[it]) }) {
                val value = (insns[index] as TwoRegisterInstruction).registerA
                val call = insns[index - 2]
                check(call.opcode == Opcode.INVOKE_STATIC && call.methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf(PROFILE_MENU_ITEM, "Z") &&
                    call.methodRef()?.returnType == "Z" && call.arguments() == listOf(itemRegister, value) &&
                    insns[index - 1].opcode == Opcode.MOVE_RESULT && (insns[index - 1] as OneRegisterInstruction).registerA == value
                ) { "$label does not pass (item, ${visible.name}) through a (MenuItem, Z)Z helper; got ${call.opcode} ${call.methodRef()}" }
                val helper = helperOf(call, label)
                val h = helper.instructions()
                val p0 = helper.implementation!!.registerCount - 2
                check(h.first().opcode == Opcode.IF_EQZ && (h.first() as OneRegisterInstruction).registerA == p0 + 1) {
                    "$label: the row helper does not keep hidden rows hidden first"
                }
                for ((id, constant, _) in PROFILE_MENU_ROWS) {
                    val load = h.indexOfFirst { it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.definingClass == PROFILE_MENU_ITEM && it.fieldRef()?.name == constant }
                    check(load >= 0 && h[load + 1].opcode == Opcode.IF_NE && (h[load + 1] as TwoRegisterInstruction).registerA == p0 &&
                        h[load + 2].stringRef() == id
                    ) { "$label: the row helper does not map MenuItem.$constant to $id" }
                }
                val ask = h.indexOfFirst { it.methodRef()?.name == "isEnabled" }
                check(isEnabledCall(h.getOrNull(ask), 0) && h[ask + 2].opcode == Opcode.IF_EQZ &&
                    h[ask + 3].opcode == Opcode.CONST_4 && (h[ask + 3] as NarrowLiteralInstruction).narrowLiteral == 0 &&
                    h[ask + 4].opcode == Opcode.RETURN && h.last().opcode == Opcode.RETURN && (h.last() as OneRegisterInstruction).registerA == p0 + 1
                ) { "$label: the row helper does not answer false for a switched-on row and isVisible otherwise" }
                rowStores++
            }
        }
        check(rowStores > 0) { "${rowClass.type} has no constructor storing ${visible.name} through the row helper" }

        // 2. Groups: each MenuItemsViewState constructor passes groups through a static (List)List
        // helper that returns groups unchanged unless one of the four row switches is on, and then
        // drops the empty groups (List.isEmpty).
        val (groupsClass, groupsToString) = stateClass("MenuItemsViewState(groups=")
        val groups = stateField(groupsClass, groupsToString, "groups", "Ljava/util/List;")
        var groupStores = 0
        for (constructor in groupsClass.methods.filter { it.name == "<init>" && it.implementation != null }) {
            val label = "${groupsClass.type}.<init>(${constructor.params().joinToString()})"
            val insns = constructor.instructions()
            for (index in insns.indices.filter { insns[it].opcode == Opcode.IPUT_OBJECT && groups.storedBy(insns[it]) }) {
                val value = (insns[index] as TwoRegisterInstruction).registerA
                val call = insns[index - 2]
                check(call.opcode == Opcode.INVOKE_STATIC_RANGE && call.methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf("Ljava/util/List;") &&
                    call.methodRef()?.returnType == "Ljava/util/List;" && call.arguments() == listOf(value) &&
                    insns[index - 1].opcode == Opcode.MOVE_RESULT_OBJECT && (insns[index - 1] as OneRegisterInstruction).registerA == value
                ) { "$label does not pass ${groups.name} through a (List)List helper; got ${call.opcode} ${call.methodRef()}" }
                val h = helperOf(call, label).instructions()
                PROFILE_MENU_ROWS.forEachIndexed { row, (id, _, _) ->
                    check(h[row * 4].stringRef() == id && isEnabledCall(h[row * 4 + 1], 0) && h[row * 4 + 3].opcode == Opcode.IF_NEZ) {
                        "$label: the groups helper does not check $id at ${row * 4}"
                    }
                }
                check(h[PROFILE_MENU_ROWS.size * 4].opcode == Opcode.RETURN_OBJECT &&
                    h.any { it.methodRef()?.let { c -> c.definingClass == "Ljava/util/List;" && c.name == "isEmpty" } == true }
                ) { "$label: the groups helper does not return groups unchanged with every switch off, or never drops empty groups" }
                groupStores++
            }
        }
        check(groupStores > 0) { "${groupsClass.type} has no constructor storing ${groups.name} through the groups helper" }

        // 3. Premium banner: every static renderer of the optional row states (first parameter the
        // interface of the "Enabled(iconRes=" state, tests instance-of Enabled) starts by passing that
        // parameter through a static helper, which returns the Disabled object for an Enabled state
        // whose titleRes is one of the two banner titles while the banner switch is on.
        val (enabledClass, enabledToString) = classes.singleMethod("Enabled(iconRes= toString") { _, m ->
            m.name == "toString" && m.parameterTypes.isEmpty() && "Enabled(iconRes=" in m.strings() && ", titleRes=" in m.strings()
        }
        val titleRes = stateField(enabledClass, enabledToString, "titleRes", "I")
        val stateType = enabledClass.interfaces.single()
        // Patcher 2.3.0 no longer writes a decoded res/values/public.xml, so read the ids from the
        // stock resources.arsc (the patch resolves them with resourceId the same way).
        val table = ZipFile(apk).use { zip -> zip.getInputStream(zip.getEntry("resources.arsc")).use { TableBlock.load(it) } }
        val titleIds = listOf("usershome_premium_section_premium_member", "usershome_premium_section_upgrade_to_premium").map { name ->
            (table.getLocalResource("string", name) ?: error("string/$name is not in resources.arsc")).resourceId
        }
        val renderers = classes.methodsWhere { _, m ->
            AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" && m.params().firstOrNull() == stateType &&
                m.instructions().any { it.opcode == Opcode.INSTANCE_OF && ((it as ReferenceInstruction).reference as TypeReference).type == enabledClass.type }
        }.filter { (cls, _) -> !cls.type.startsWith("Lapp/template/") }
        check(renderers.isNotEmpty()) { "no static renderer takes a $stateType and tests for ${enabledClass.type}" }
        for ((cls, renderer) in renderers) {
            val label = "${cls.type}.${renderer.name}(${renderer.params().joinToString()})"
            val insns = renderer.instructions()
            val first = renderer.implementation!!.registerCount - renderer.params().sumOf { if (it == "J" || it == "D") 2 else 1 }
            val call = insns[0]
            check(call.opcode == Opcode.INVOKE_STATIC_RANGE && call.methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf(stateType) &&
                call.methodRef()?.returnType == stateType && call.arguments() == listOf(first) &&
                insns[1].opcode == Opcode.MOVE_RESULT_OBJECT && (insns[1] as OneRegisterInstruction).registerA == first
            ) { "$label does not pass its state through a ($stateType)$stateType helper first; got ${call.opcode} ${call.methodRef()}" }
            val bannerHelper = helperOf(call, label)
            check(AccessFlags.PUBLIC.isSet(bannerHelper.accessFlags) || call.methodRef()?.definingClass == cls.type) {
                "$label: the banner helper is not public, so the call from ${cls.type} fails with IllegalAccessError"
            }
            val h = bannerHelper.instructions()
            check(h[0].opcode == Opcode.INSTANCE_OF && ((h[0] as ReferenceInstruction).reference as TypeReference).type == enabledClass.type &&
                h.any { it.opcode == Opcode.IGET && it.fieldRef()?.name == titleRes.name && it.fieldRef()?.definingClass == enabledClass.type }
            ) { "$label: the banner helper does not read titleRes of an Enabled state" }
            val literals = h.filter { it.opcode == Opcode.CONST }.map { (it as NarrowLiteralInstruction).narrowLiteral }
            check(literals == titleIds) { "$label: the banner helper compares titleRes with $literals, expected $titleIds" }
            val ask = h.indexOfFirst { it.methodRef()?.name == "isEnabled" }
            check(h[ask - 1].stringRef() == HIDE_PROFILE_PREMIUM_BANNER && isEnabledCall(h[ask], 0)) {
                "$label: the banner helper does not ask $HIDE_PROFILE_PREMIUM_BANNER"
            }
            val disabled = h[ask + 3].fieldRef()
            check(h[ask + 2].opcode == Opcode.IF_EQZ && h[ask + 3].opcode == Opcode.SGET_OBJECT && disabled != null &&
                disabled.type == disabled.definingClass && byType[disabled.type]?.interfaces?.contains(stateType) == true &&
                h[ask + 4].opcode == Opcode.RETURN_OBJECT && h.last().opcode == Opcode.RETURN_OBJECT
            ) { "$label: the banner helper does not return the Disabled object while the switch is on" }
            check(byType.getValue(disabled.type).methods.single { it.name == "toString" }.strings() == listOf("Disabled")) {
                "$label: ${disabled.type} is not the Disabled state"
            }
        }
    }

    private fun assertDisableContactUpload(classes: List<ClassDef>) {
        // 1. Both saved-mobile-number queries (chat contact discovery, contacts' Premium status) pass
        // the selection ending in " AND 0" to ContentResolver.query; no method keeps the stock one.
        check(classes.methodsWhere { _, m -> MOBILE_NUMBERS_SELECTION in m.strings() }.isEmpty()) {
            "a method still queries with the stock mobile number selection"
        }
        val emptied = classes.methodsWhere { _, m -> "$MOBILE_NUMBERS_SELECTION AND 0" in m.strings() }
        check(emptied.size == 2) { "expected 2 emptied mobile number queries, found ${emptied.map { (c, m) -> "${c.type}.${m.name}" }}" }
        for ((cls, method) in emptied) {
            val label = "${cls.type}.${method.name} (mobile number query)"
            val insns = method.instructions()
            val selections = insns.indices.filter { insns[it].stringRef() == "$MOBILE_NUMBERS_SELECTION AND 0" }
            check(selections.size == 1) { "$label loads the emptied selection ${selections.size} times" }
            val register = (insns[selections.single()] as OneRegisterInstruction).registerA
            val query = insns.drop(selections.single() + 1).firstOrNull { it.arguments()?.contains(register) == true }
            check(query?.methodRef()?.definingClass == "Landroid/content/ContentResolver;" && query.methodRef()?.name == "query" &&
                query.arguments()?.getOrNull(3) == register
            ) { "$label does not pass the emptied selection to ContentResolver.query; got ${query?.opcode} ${query?.methodRef()}" }
        }

        // 2. and 3. "featureCallAssistantNumberSync" and "featureContactEditorNameSuggestion" are
        // checked in assertToggleOverrides; both are still read through the resolver.
        for (key in listOf("featureCallAssistantNumberSync", "featureContactEditorNameSuggestion")) {
            check(classes.methodsWhere { _, m ->
                key in m.strings() && m.instructions().any {
                    it.methodRef()?.returnType == "Z" && it.methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf("Ljava/lang/String;", FEATURE_STATE)
                }
            }.isNotEmpty()) { "no method reads $key through the toggle resolver" }
        }
    }

    private fun assertShowCallerNumber(classes: List<ClassDef>, byType: Map<String, ClassDef>, apk: File) {
        // 1. The source model (CallLogHistoryEntryData) and the row (HistoryEntry), mapped by their
        // toString labels as the patch does.
        val (sourceClass, sourceToString) = classes.singleMethod("CallLogHistoryEntryData.toString") { _, m ->
            m.name == "toString" && m.parameterTypes.isEmpty() &&
                m.strings().any { it.startsWith("CallLogHistoryEntryData(primaryHistoryEventId=") }
        }
        val sourceFields = toStringFields(sourceToString, sourceClass.type) { byType[it] }.groupBy({ it.first }, { it.second })
        fun sourceField(name: String, type: String): FieldReference {
            val fields = sourceFields[name].orEmpty().distinctBy { "${it.name}:${it.type}" }
            check(fields.size == 1 && fields.single().type == type) { "${sourceClass.type}.toString prints $name from $fields, expected one $type" }
            return fields.single()
        }
        val phonebookId = sourceField("phonebookId", "J")
        val number = sourceField("normalisedNumber", "Ljava/lang/String;")
        val countryCode = sourceField("countryCode", "Ljava/lang/String;")
        val callerName = sourceField("name", "Ljava/lang/String;")
        val isBlocked = sourceField("isBlocked", "Z")
        sourceField("isSpam", "Z")
        sourceField("spamScoreLabel", "Ljava/lang/String;")
        sourceField("blockReasonLabel", "Ljava/lang/String;")

        val (rowClass, rowToString) = classes.singleMethod("HistoryEntry.toString") { _, m ->
            m.name == "toString" && m.parameterTypes.isEmpty() && m.strings().any { it.startsWith("HistoryEntry(id=") } &&
                ", subtitleLabel=" in m.strings()
        }
        val rowFields = toStringFields(rowToString, rowClass.type) { byType[it] }.toMap()
        val subtitle = rowFields["subtitleLabel"] ?: error("${rowClass.type}.toString prints no subtitleLabel")
        val labelType = subtitle.type

        // 2. The helper: morpheCallLogSubtitle(entry, label): label, public static on the mapper's class.
        val (mapperClass, helper) = classes.singleMethod(CALL_LOG_SUBTITLE_HELPER) { _, m -> m.name == CALL_LOG_SUBTITLE_HELPER }
        val label = "${mapperClass.type}.$CALL_LOG_SUBTITLE_HELPER"
        check(helper.params() == listOf(sourceClass.type, labelType) && helper.returnType == labelType &&
            AccessFlags.PUBLIC.isSet(helper.accessFlags) && AccessFlags.STATIC.isSet(helper.accessFlags)
        ) { "$label has signature ${helper.params()} -> ${helper.returnType}" }
        val insns = helper.instructions()
        val p0 = helper.implementation!!.registerCount - 2
        val p1 = p0 + 1
        val keep = insns.lastIndex
        check(insns[keep].opcode == Opcode.RETURN_OBJECT && (insns[keep] as OneRegisterInstruction).registerA == p1) {
            "$label does not end with return-object p1"
        }
        // While Show caller number in call log is off, the helper returns the label at once (stock).
        val body = assertGate(helper, SHOW_CALLER_NUMBER, label, branch = Opcode.IF_NEZ)
        check(body == 5 && insns[4].opcode == Opcode.RETURN_OBJECT && (insns[4] as OneRegisterInstruction).registerA == p1) {
            "$label does not return the label unchanged while its feature is off"
        }
        // Each check reads its field from p0, and its first branch after the read keeps the label.
        fun Instruction.reads(expected: FieldReference, opcode: Opcode) = this.opcode == opcode && fieldRef()?.let {
            it.definingClass == expected.definingClass && it.name == expected.name && it.type == expected.type
        } == true && (this as TwoRegisterInstruction).registerB == p0
        fun firstBranchAfter(index: Int) = (index + 1..keep).first { insns[it].opcode.format in setOf(Format.Format21t, Format.Format22t) }
        for ((field, opcode) in listOf(
            phonebookId to Opcode.IGET_WIDE,
            isBlocked to Opcode.IGET_BOOLEAN,
            callerName to Opcode.IGET_OBJECT,
            number to Opcode.IGET_OBJECT,
        )) {
            val read = insns.indexOfFirst { it.reads(field, opcode) }
            check(read >= 0) { "$label does not read ${field.name}" }
            check(insns.branchTarget(firstBranchAfter(read)) == keep) { "$label does not keep the label after reading ${field.name}" }
        }
        val phonebookRead = insns.indexOfFirst { it.reads(phonebookId, Opcode.IGET_WIDE) }
        check(insns[phonebookRead + 2].opcode == Opcode.CMP_LONG && insns[firstBranchAfter(phonebookRead)].opcode == Opcode.IF_NEZ) {
            "$label does not keep the label for phonebookId != 0"
        }
        // "Also for contacts": while it is on, the helper skips the phonebook test (#134).
        val contactsGate = insns.indexOfFirst { it.stringRef() == SHOW_CALLER_NUMBER_CONTACTS.id }
        val blockedRead = insns.indexOfFirst { it.reads(isBlocked, Opcode.IGET_BOOLEAN) }
        check(contactsGate in 0 until phonebookRead &&
            insns[contactsGate + 1].methodRef()?.let { it.definingClass == HEVAL_SETTINGS_CLASS && it.name == "isEnabled" } == true &&
            insns[contactsGate + 3].opcode == Opcode.IF_NEZ && insns.branchTarget(contactsGate + 3) == blockedRead
        ) { "$label does not skip the phonebook test while ${SHOW_CALLER_NUMBER_CONTACTS.id} is on" }
        // A blank name or number (TextUtils.getTrimmedLength == 0) keeps the label.
        val trimmed = insns.indices.filter {
            insns[it].methodRef()?.let { c -> c.definingClass == "Landroid/text/TextUtils;" && c.name == "getTrimmedLength" } == true
        }
        check(trimmed.size == 2 && trimmed.all { insns[firstBranchAfter(it)].opcode == Opcode.IF_EQZ && insns.branchTarget(firstBranchAfter(it)) == keep }) {
            "$label does not keep the label for a blank name or number"
        }
        // A label that is not the text label (a resource label: recording, video, WhatsApp, ...) is kept.
        val instanceOf = insns.indices.singleOrNull { insns[it].opcode == Opcode.INSTANCE_OF } ?: error("$label has no single instance-of")
        val textType = ((insns[instanceOf] as ReferenceInstruction).reference as TypeReference).type
        check((insns[instanceOf] as TwoRegisterInstruction).registerB == p1 && insns[instanceOf + 1].opcode == Opcode.IF_EQZ &&
            insns.branchTarget(instanceOf + 1) == keep
        ) { "$label does not keep labels that are not $textType" }
        val textClass = byType[textType] ?: error("$textType not found")
        check(textClass.superclass == labelType && textClass.methods.any { m -> m.name == "toString" && m.strings().any { it.startsWith("Text(text=") } }) {
            "$textType is not the text subtitle label (superclass ${textClass.superclass})"
        }
        // The number is formatted for the row's country and joined after " Â· ".
        check(insns.any { it.reads(countryCode, Opcode.IGET_OBJECT) }) { "$label does not read ${countryCode.name}" }
        check(insns.any { it.methodRef()?.let { c -> c.definingClass == "Landroid/telephony/PhoneNumberUtils;" && c.name == "formatNumber" } == true }) {
            "$label does not call PhoneNumberUtils.formatNumber"
        }
        check(insns.any { it.stringRef() == CALL_LOG_NUMBER_SEPARATOR }) { "$label does not join with \"$CALL_LOG_NUMBER_SEPARATOR\"" }
        // The new text label is built and returned right before the keep exit.
        val newText = insns[keep - 3]
        val textInit = insns[keep - 2].methodRef()
        check(newText.opcode == Opcode.NEW_INSTANCE && ((newText as ReferenceInstruction).reference as TypeReference).type == textType &&
            textInit?.definingClass == textType && textInit.name == "<init>" && textInit.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
            insns[keep - 1].opcode == Opcode.RETURN_OBJECT
        ) { "$label does not return a new $textType" }
        // One catch-all for Exception over the whole body after the gate, handled by the keep exit.
        val offsets = insns.runningFold(0) { offset, instruction -> offset + instruction.codeUnits }
        val tryBlock = helper.implementation!!.tryBlocks.singleOrNull() ?: error("$label has no single try block")
        val handler = tryBlock.exceptionHandlers.singleOrNull()
        check(tryBlock.startCodeAddress == offsets[body] && tryBlock.codeUnitCount == offsets[keep] - offsets[body] &&
            handler?.exceptionType == "Ljava/lang/Exception;" && handler.handlerCodeAddress == offsets[keep]
        ) { "$label: the try block does not cover the body with an Exception handler at the keep exit" }

        // 3. The mapper calls the helper once, before building the row: label = helper(entry, label).
        val callers = classes.methodsWhere { _, m -> m.instructions().any { it.methodRef()?.name == CALL_LOG_SUBTITLE_HELPER } }
        val (callerClass, mapper) = callers.singleOrNull()
            ?: error("expected one caller of $label, found ${callers.map { (c, m) -> "${c.type}.${m.name}" }}")
        check(callerClass.type == mapperClass.type && mapper.params() == listOf("Ljava/util/List;", "Z")) { "$label is called from ${callerClass.type}.${mapper.name}" }
        val where = "${mapperClass.type}.${mapper.name}(List, Z)"
        val minsns = mapper.instructions()
        val call = minsns.indices.single { minsns[it].methodRef()?.name == CALL_LOG_SUBTITLE_HELPER }
        val construction = minsns.indices.single { minsns[it].methodRef()?.let { c -> c.definingClass == rowClass.type && c.name == "<init>" } == true }
        check(call < construction && minsns[construction].opcode == Opcode.INVOKE_DIRECT_RANGE) { "$where does not call $label before building the row" }
        // The row constructor stores its subtitle parameter (a plain parameter register) into subtitleLabel.
        val constructorParams = minsns[construction].methodRef()!!.parameterTypes.map(CharSequence::toString)
        val constructor = rowClass.method("<init>", constructorParams)
        val widths = constructorParams.map { if (it == "J" || it == "D") 2 else 1 }
        val firstParameter = constructor.implementation!!.registerCount - widths.sum()
        val subtitleStore = constructor.instructions().single {
            it.opcode == Opcode.IPUT_OBJECT && it.fieldRef()?.name == subtitle.name && it.fieldRef()?.definingClass == rowClass.type
        }
        val subtitleParam = widths.runningFold(firstParameter) { register, width -> register + width }
            .indexOf((subtitleStore as TwoRegisterInstruction).registerA)
        check(subtitleParam in constructorParams.indices && constructorParams[subtitleParam] == labelType) {
            "${rowClass.type}.<init> does not take the subtitle label as a parameter"
        }
        val labelRegister = (minsns[construction] as RegisterRangeInstruction).startRegister + 1 + widths.take(subtitleParam).sum()
        val entryCast = minsns.subList(0, construction).last { it.opcode == Opcode.CHECK_CAST && ((it as ReferenceInstruction).reference as TypeReference).type == sourceClass.type }
        val entryRegister = (entryCast as OneRegisterInstruction).registerA

        val (labelIn, entryIn, invoke, result, labelOut) = minsns.subList(call - 2, call + 3)
        val scratchLabel = (labelIn as TwoRegisterInstruction).registerA
        val scratchEntry = (entryIn as TwoRegisterInstruction).registerA
        val helperCall = invoke.methodRef()
        check(labelIn.opcode == Opcode.MOVE_OBJECT_FROM16 && labelIn.registerB == labelRegister &&
            entryIn.opcode == Opcode.MOVE_OBJECT_FROM16 && entryIn.registerB == entryRegister &&
            invoke.opcode == Opcode.INVOKE_STATIC && helperCall?.definingClass == mapperClass.type &&
            helperCall.parameterTypes.map(CharSequence::toString) == listOf(sourceClass.type, labelType) && helperCall.returnType == labelType &&
            (invoke as FiveRegisterInstruction).registerCount == 2 && invoke.registerC == scratchEntry && invoke.registerD == scratchLabel &&
            result.opcode == Opcode.MOVE_RESULT_OBJECT && (result as OneRegisterInstruction).registerA == scratchLabel &&
            labelOut.opcode == Opcode.MOVE_OBJECT_FROM16 && (labelOut as TwoRegisterInstruction).registerA == labelRegister &&
            labelOut.registerB == scratchLabel
        ) {
            "$where does not set v$labelRegister = $CALL_LOG_SUBTITLE_HELPER(v$entryRegister, v$labelRegister) through two scratch registers; " +
                "got ${minsns.subList(call - 2, call + 3).map { it.opcode }}"
        }
        check((call + 3 until construction).none { minsns[it].opcode.setsRegister() && (minsns[it] as? OneRegisterInstruction)?.registerA == labelRegister }) {
            "$where overwrites the label between $CALL_LOG_SUBTITLE_HELPER and the row"
        }

        // 4. Apart from those five instructions the mapper is unchanged, and every branch that went to
        // the join now runs them first.
        val stockMapper = ZipFile(apk).use { zip ->
            zip.entries().toList().filter { Regex("classes\\d*\\.dex").matches(it.name) }.firstNotNullOfOrNull { entry ->
                val bytes = zip.getInputStream(entry).use { it.readBytes() }
                DexBackedDexFile(Opcodes.forApi(36), ByteBuffer.wrap(bytes)).classes.firstOrNull { it.type == mapperClass.type }
            }
        }?.methods?.single { it.name == mapper.name && it.params() == mapper.params() && it.returnType == mapper.returnType }
            ?: error("stock ${mapperClass.type} not found")
        val join = minsns.take(call - 2).count { it.opcode != Opcode.NOP }
        val patched = mapper.normalizedInstructions()
        val stock = stockMapper.normalizedInstructions { target -> if (target <= join) target else target + 5 }
        check(stock.count { it.endsWith("-> $join") } >= 2) { "stock $where has fewer than two branches to the join" }
        val expected = stock.take(join) + patched.subList(join, join + 5) + stock.drop(join)
        check(patched == expected) {
            val diff = patched.indices.firstOrNull { patched[it] != expected.getOrNull(it) }
            "$where differs from stock beyond the five instructions inserted at $join; first difference at $diff: " +
                "${diff?.let { patched[it] }} vs ${diff?.let { expected.getOrNull(it) }}"
        }
    }

    /**
     * Each non-NOP instruction as text: opcode (goto widths merged), registers, reference, literal and
     * branch target as a non-NOP index, passed through [target].
     */
    private fun Method.normalizedInstructions(target: (Int) -> Int = { it }): List<String> {
        val insns = instructions()
        val offsets = insns.runningFold(0) { offset, instruction -> offset + instruction.codeUnits }
        val indexAt = offsets.withIndex().associate { (index, offset) -> offset to index }
        val kept = insns.indices.filter { insns[it].opcode != Opcode.NOP }
        val rank = kept.withIndex().associate { (k, index) -> index to k }
        val gotos = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
        // A switch payload's case offsets are relative to the switch that references it.
        val switchOffsetOfPayload = insns.indices.filter { insns[it].opcode == Opcode.PACKED_SWITCH || insns[it].opcode == Opcode.SPARSE_SWITCH }
            .associate { index -> indexAt.getValue(offsets[index] + (insns[index] as OffsetInstruction).codeOffset) to offsets[index] }
        return kept.map { index ->
            val insn = insns[index]
            buildString {
                append(if (insn.opcode in gotos) "goto" else insn.opcode.toString())
                when (insn) {
                    is RegisterRangeInstruction -> append(" {v${insn.startRegister} +${insn.registerCount}}")
                    is FiveRegisterInstruction -> append(
                        listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
                            .take(insn.registerCount).joinToString(prefix = " {", postfix = "}"),
                    )
                    is ThreeRegisterInstruction -> append(" v${insn.registerA}, v${insn.registerB}, v${insn.registerC}")
                    is TwoRegisterInstruction -> append(" v${insn.registerA}, v${insn.registerB}")
                    is OneRegisterInstruction -> append(" v${insn.registerA}")
                }
                (insn as? ReferenceInstruction)?.let { append(" ").append(ReferenceUtil.getReferenceString(it.reference)) }
                (insn as? WideLiteralInstruction)?.let { append(" #").append(it.wideLiteral) }
                (insn as? SwitchPayload)?.let { payload ->
                    append(" keys=").append(payload.switchElements.map { element -> element.key })
                    // Case targets as non-NOP indices, passed through [target] like branch targets.
                    val switchOffset = switchOffsetOfPayload.getValue(index)
                    append(" cases=").append(payload.switchElements.map { element ->
                        target(rank.getValue(indexAt.getValue(switchOffset + element.offset)))
                    })
                }
                if (insn is OffsetInstruction) append(" -> ").append(target(rank.getValue(indexAt.getValue(offsets[index] + insn.codeOffset))))
            }
        }
    }
}




