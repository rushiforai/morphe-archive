import app.template.patches.shared.hevalcontrols.HEVAL_SETTINGS_CLASS
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.HevalFeatureKind
import app.template.patches.shared.isGoto
import app.template.patches.shared.isTwoAddress
import app.template.patches.shared.isWide
import app.template.patches.sofascore.controls.SOFASCORE_CONTROLS
import app.template.patches.sofascore.controls.SOFASCORE_CONTROLS_ENTRY
import app.template.patches.sofascore.controls.SOFASCORE_EXTERNAL_LINKS
import app.template.patches.sofascore.controls.SOFASCORE_HOUR_FORMAT
import app.template.patches.sofascore.controls.SOFASCORE_SCREEN_CALM
import app.template.patches.sofascore.controls.SOFASCORE_SHARE_LINKS
import app.template.patches.sofascore.controls.SOFASCORE_SHORTCUT
import app.template.patches.sofascore.layout.HIDE_AI_INSIGHTS
import app.template.patches.sofascore.layout.HIDE_TICKET_TRACKER
import app.template.patches.sofascore.misc.font.CUSTOM_FONT_BOLD_RESOURCE
import app.template.patches.sofascore.misc.font.CUSTOM_FONT_MEDIUM_RESOURCE
import app.template.patches.sofascore.misc.font.CUSTOM_FONT_RESOURCE
import app.template.patches.sofascore.misc.font.FontSlotWeight
import app.template.patches.sofascore.misc.font.SOFASCORE_FONTS
import app.template.patches.sofascore.misc.font.fontFamilyXml
import app.template.patches.sofascore.misc.font.readFontInfo
import com.reandroid.arsc.chunk.TableBlock
import com.reandroid.arsc.chunk.xml.ResXmlDocument
import app.template.patches.sofascore.misc.links.OPEN_LINKS_IN_BROWSER
import app.template.patches.sofascore.misc.lists.COMPACT_MATCH_LISTS
import app.template.patches.sofascore.misc.screen.KEEP_SCREEN_ON
import app.template.patches.sofascore.misc.screenshot.DISABLE_SCREENSHOT_PROMPT
import app.template.patches.sofascore.misc.sharing.CLEAN_SHARE_LINKS
import app.morphe.patcher.patch.Patch
import app.template.patches.sofascore.misc.theme.ACCENT_TOKENS
import app.template.patches.sofascore.misc.theme.AMOLED_BLACK
import app.template.patches.sofascore.misc.theme.BACKGROUNDS_AMOLED_CONFLICT
import app.template.patches.sofascore.misc.theme.DARK_STYLE_BLACK
import app.template.patches.sofascore.misc.theme.DARK_STYLE_TINTED
import app.template.patches.sofascore.misc.theme.DAY_SURFACES
import app.template.patches.sofascore.misc.theme.NIGHT_SURFACES_TINTED
import app.template.patches.sofascore.misc.theme.WIDGET_BACKGROUND
import app.template.patches.sofascore.misc.theme.WIDGET_HEADER_BACKGROUND
import app.template.patches.sofascore.misc.theme.WIDGET_HEADER_FOREGROUND
import app.template.patches.sofascore.misc.theme.nightKept
import app.template.patches.sofascore.misc.theme.nightSurfaces
import app.template.patches.sofascore.misc.theme.SCHEME_MATERIAL_YOU
import app.template.patches.shared.misc.theme.CLUB_COLOURS
import app.template.patches.shared.misc.theme.accent
import app.template.patches.shared.misc.theme.argb
import app.template.patches.sofascore.misc.time.TIME_24_HOUR
import app.template.patches.sofascore.misc.tips.HIDE_INBOX_TIPS
import app.template.patches.sofascore.misc.video.FEED_GROUP_NAMES
import app.template.patches.sofascore.misc.video.FEED_VIDEO_FEATURES
import app.template.patches.sofascore.misc.video.TURN_OFF_VIDEO_AUTOPLAY
import app.template.patches.sofascore.layout.HIDE_MATCH_CHAT
import app.template.patches.sofascore.layout.MAIN_TAB_FEATURES
import app.template.patches.sofascore.layout.MATCH_TAB_FEATURES
import app.template.patches.sofascore.layout.DEFAULT_MATCH_TAB_FEATURES
import app.template.patches.sofascore.layout.DEFAULT_MATCH_TAB_TITLES
import app.template.patches.sofascore.layout.DEFAULT_COMPETITION_TAB_FEATURES
import app.template.patches.sofascore.layout.DEFAULT_COMPETITION_TAB_TITLES
import app.template.patches.sofascore.layout.DEFAULT_TEAM_TAB_FEATURES
import app.template.patches.sofascore.layout.DEFAULT_TEAM_TAB_TITLES
import app.template.patches.sofascore.layout.DEFAULT_PLAYER_TAB_FEATURES
import app.template.patches.sofascore.layout.DEFAULT_PLAYER_TAB_TITLES
import app.template.patches.sofascore.layout.DEFAULT_FAVORITES_TAB_FEATURES
import app.template.patches.sofascore.layout.DEFAULT_FAVORITES_TAB_TITLES
import app.template.patches.sofascore.layout.FAVORITES_ROOT
import app.template.patches.sofascore.layout.HIDEABLE_PAGES
import app.template.patches.sofascore.layout.LEAGUE_ACTIVITY_CLASS
import app.template.patches.sofascore.layout.PLAYER_ACTIVITY_CLASS
import app.template.patches.sofascore.layout.TEAM_ACTIVITY_CLASS
import app.template.patches.fotmob.models.ModelSource
import app.template.patches.fotmob.models.toStringField
import app.template.patches.sofascore.details.COMPETITION_CARDS
import app.template.patches.sofascore.details.COMPETITION_CARD_FEATURES
import app.template.patches.sofascore.details.LEAGUE_DETAILS_FRAGMENT
import app.template.patches.sofascore.details.MATCH_CARDS
import app.template.patches.sofascore.details.MATCH_CARD_FEATURES
import app.template.patches.sofascore.misc.theme.COLOUR_BLIND_DAY
import app.template.patches.sofascore.misc.theme.COLOUR_BLIND_NIGHT
import app.template.patches.sofascore.misc.dates.DATE_ORDER_FEATURES
import app.template.patches.sofascore.sports.START_SPORT_FEATURES
import app.template.patches.sofascore.sports.SPORT_FEATURES
import app.template.patches.sofascore.misc.popups.PROMO_POPUP_FEATURES
import app.template.patches.sofascore.misc.rating.DISABLE_RATING_PROMPTS
import app.template.patches.sofascore.misc.notifications.BLOCK_MARKETING_NOTIFICATIONS
import app.template.patches.sofascore.misc.notifications.BLOCK_PROMO_ALERTS
import app.template.patches.sofascore.misc.promo.PROMO_TEXT_FEATURES
import app.template.patches.sofascore.misc.tips.SKIP_TIPS
import app.template.patches.sofascore.details.DETAIL_MODULES
import app.template.patches.sofascore.details.DETAIL_MODULE_HIDDEN_NAMES
import app.template.patches.sofascore.details.DETAIL_MODULE_SPOILER_NAMES
import app.template.patches.sofascore.details.HIDE_PREDICTIONS
import app.template.patches.sofascore.details.HIDE_TV_CHANNELS
import app.template.patches.sofascore.details.QUICK_LINK_NAMES
import app.template.patches.sofascore.details.COPY_MATCH
import app.template.patches.sofascore.details.COPY_STATISTICS
import app.template.patches.sofascore.details.CALENDAR_TV
import app.template.patches.sofascore.details.HIDE_IN_LINEUPS
import app.template.patches.sofascore.details.SHEET_SECTIONS
import app.template.patches.sofascore.details.contextField
import app.template.patches.sofascore.details.shownPeriod
import app.template.patches.sofascore.matches.DAY_LIST_SITES
import app.template.patches.sofascore.matches.HIDE_COMPETITION_TYPES
import app.template.patches.sofascore.matches.HIDE_FINISHED_MATCHES
import app.template.patches.sofascore.matches.KICKOFF_HOURS
import app.template.patches.sofascore.matches.SHOWS_MATCH
import app.template.patches.sofascore.matches.SHOWS_PINNED_MATCH
import app.template.patches.sofascore.misc.notifications.ALERT_CHANNELS
import app.template.patches.sofascore.misc.notifications.NOTIFICATION_SETTING
import app.template.patches.sofascore.misc.notifications.DELAY_ALERTS_FEATURES
import app.template.patches.sofascore.misc.notifications.QUIET_HOURS
import app.template.patches.sofascore.misc.notifications.TTS_SETTING
import app.template.patches.sofascore.controls.SOFASCORE_ALERTS
import app.template.patches.sofascore.controls.SOFASCORE_DELAYED_ALERTS
import app.template.patches.sofascore.controls.SOFASCORE_STANDINGS_DETAILS
import app.template.patches.sofascore.layout.DIFFERENCE_COLUMN
import app.template.patches.sofascore.layout.FULL_STANDINGS
import app.template.patches.sofascore.layout.STANDINGS_COLUMNS
import app.template.patches.flashscore.shared.findEnumConstantField
import app.template.patches.sofascore.controls.SOFASCORE_COPY_MATCH
import app.template.patches.sofascore.controls.SOFASCORE_COPY_STATISTICS
import app.template.patches.sofascore.controls.SOFASCORE_CALENDAR_TV
import app.template.patches.sofascore.controls.SOFASCORE_NEWS_WORDS
import app.template.patches.sofascore.misc.news.HIDE_NEWS_WORDS
import app.template.patches.sofascore.misc.news.NEWS_CARD_PARAMETERS
import app.template.patches.sofascore.controls.SOFASCORE_LINEUPS
import app.template.patches.sofascore.controls.SOFASCORE_MATCH_FILTER
import app.template.patches.sofascore.controls.SOFASCORE_PLAYER_SHEET
import app.template.patches.sofascore.betting.HIDE_BETTING_CONTENT
import app.template.patches.sofascore.betting.HIDE_GAMBLING_WARNING
import app.template.patches.sofascore.misc.promo.PROMO_SECTION_FEATURES
import app.template.patches.sofascore.misc.animations.ANIMATION_FEATURES
import app.template.patches.sofascore.misc.memory.LOW_MEMORY_MODE
import app.template.patches.sofascore.misc.widget.SLOWER_WIDGET_REFRESH
import app.template.patches.sofascore.misc.lists.HIDE_TRENDING_MATCHES
import app.template.patches.sofascore.misc.lists.MATCH_ROW_FEATURES
import app.template.patches.sofascore.controls.SOFASCORE_ANIMATION_SPEED
import app.template.patches.sofascore.competitions.HIDDEN_COMPETITIONS
import app.template.patches.sofascore.countries.COMPETITION_FILTER
import app.template.patches.sofascore.countries.COUNTRY_FILTER
import app.template.patches.sofascore.countries.HIDDEN_COUNTRIES
import app.template.patches.sofascore.countries.HIDDEN_COUNTRIES_IN_SPORT
import app.template.patches.sofascore.countries.ONLY_SHOW_COUNTRIES
import app.template.patches.sofascore.countries.CATEGORY_SCHEDULED_EVENTS_PATH
import app.template.patches.sofascore.countries.DATE_POPULAR_EVENTS_PATH
import app.template.patches.sofascore.countries.INDEXED_EVENTS_PAGE_PATH
import app.template.patches.sofascore.countries.SPORT_LIVE_EVENTS_PATH
import app.template.patches.sofascore.countries.UNIQUE_TOURNAMENT_SCHEDULED_EVENTS_PATH
import app.template.patches.sofascore.countries.annotationStrings
import app.template.patches.sofascore.countries.COLLAPSIBLE_CATEGORY_PREFIX
import app.template.patches.sofascore.countries.QUICK_HIDE
import app.template.patches.sofascore.countries.QUICK_HIDE_CLASS
import app.template.patches.sofascore.countries.VIEW_HOLDER
import app.template.patches.sofascore.spoiler.EVENT_ACTIVITY
import app.template.patches.sofascore.spoiler.LEAGUE_ACTIVITY
import app.template.patches.sofascore.spoiler.SCORE_TEXT_VIEW
import app.template.patches.sofascore.spoiler.SPOILER_FEATURES
import app.template.patches.sofascore.spoiler.SPOILER_FREE
import app.template.patches.sofascore.spoiler.SPOILER_FREE_MODE
import app.template.patches.sofascore.spoiler.SPOILER_KEEP_FINAL_HIDDEN
import app.template.patches.sofascore.spoiler.SPOILER_LISTS
import app.template.patches.sofascore.spoiler.SPOILER_MATCH_PAGE
import app.template.patches.sofascore.spoiler.SPOILER_NOTIFICATIONS
import app.template.patches.sofascore.spoiler.SPOILER_STANDINGS
import app.template.patches.sofascore.spoiler.SPOILER_TAB_NAMES
import app.template.patches.sofascore.spoiler.SPOILER_WIDGET
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.ByteBuffer
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

private const val PKG = "com.sofascore.results"
private const val USER_ACCOUNT = "Lcom/sofascore/local_persistance/UserAccount;"
private const val PROFILE_DATA = "Lcom/sofascore/model/profile/ProfileData;"
private const val APPSFLYER_LIB = "Lcom/appsflyer/AppsFlyerLib;"
private val APPSFLYER_METHODS = setOf("start", "logEvent", "logSession", "logAdRevenue")
private const val GMS_MEASUREMENT = "Lcom/google/android/gms/measurement/api/AppMeasurementSdk;"
private const val ANALYTICS_DEACTIVATED_KEY = "firebase_analytics_collection_deactivated"
private const val FACEBOOK_PROVIDER = "Lcom/facebook/internal/FacebookInitProvider;"
private const val AUDIENCE_PROVIDER = "Lcom/facebook/ads/AudienceNetworkContentProvider;"
private const val PROMOTION_MODAL = "Lcom/sofascore/results/event/details/view/promotion/PromotionModal;"
private const val CRASHLYTICS_KEY = "firebase_crashlytics_collection_enabled"
private val PROMO_BANNERS = listOf(
    "Lcom/sofascore/results/event/details/view/promotion/PromotionBannerView;",
    "Lcom/sofascore/results/featuredtournament/view/PromotionalOffersBannerView;",
)

private const val PROMO_ALERTS = "Lapp/template/extension/sofascore/PromoAlerts;"
private const val CONTEXT = "Landroid/content/Context;"
private const val SHARED_PREFERENCES = "Landroid/content/SharedPreferences;"
private const val EVENT_HEAD_FLAGS = "Lcom/sofascore/model/mvvm/model/EventHeadFlags;"
private const val BET365_SIGN_UP_PREFIX = "https://www.bet365.com/olp/open-account?affiliate="

private const val EVENT_ACTIVITY_TYPE = "Lcom/sofascore/results/event/EventActivity;"
private const val RELEASE_APP = "Lcom/sofascore/results/ReleaseApp;"
private const val FIREBASE_BUNDLE = "Lcom/sofascore/model/FirebaseBundle;"
private val CONSENT_TYPES = listOf("ad_personalization", "ad_user_data", "analytics_storage", "ad_storage")

private const val START_ACTIVITY = "Lcom/sofascore/results/main/MainActivity;"
private const val SIGNATURE_SHA1 = "e235776bc0ad3837b01359177c438658b1424d23"

private val SOFASCORE_PATCHES = setOf(
    "AMOLED black",
    "Accent colours",
    "Animation speed",
    "Block marketing notifications",
    "Clean shared links",
    "Compact match lists",
    "Disable screenshot prompt",
    "Keep screen on",
    "Open links in browser",
    "24-hour time",
    "Disable Facebook SDK",
    "Disable ads",
    "Disable rating prompts",
    "Disable telemetry",
    "Disable update prompts",
    "Enable Premium",
    "GmsCore support",
    "Patch settings",
    "Hide AI insights",
    "Hide betting content",
    "Hide competitions",
    "Hide countries",
    "Hide gambling warning pop-up",
    "Hide main tabs",
    "Hide Ticket Tracker",
    "Hide match chat",
    "Hide match tabs",
    "Hide promo pop-ups",
    "Hide promo sections",
    "Hide TV channels",
    "Hide predictions and challenges",
    "Skip tips",
    "Hide sports",
    "Start sport",
    "Default match tab",
    "Default competition tab",
    "Default team tab",
    "Hide match cards",
    "Default player tab",
    "Hide competition, team and player tabs",
    "Simpler match rows",
    "Hide trending matches",
    "Default Favorites tab",
    "Hide competition cards",
    "Hide inbox tips",
    "Hide shorts and influencer videos",
    "Date order",
    "Slower widget refresh",
    "Low memory mode",
    "Spoiler-free mode",
    "Spoof signature",
    "Turn off video autoplay",
    "Unlock developer options",
    "Use custom font",
    "Hide finished matches",
    "Only show matches between two times",
    "Hide competition types",
    "Quiet hours",
    "Separate red card and penalty alerts",
    "Delay alerts",
    "Full standings details",
    "Copy match details",
    "Copy match statistics",
    "Hide in line-ups",
    "Hide player sheet sections",
    "Add the stadium to calendar entries",
    "Add TV channels to calendar entries",
    "Hide news with chosen words",
)

private val AD_SDK_PROVIDERS = listOf(
    "Lcom/ironsource/lifecycle/IronsourceLifecycleProvider;",
    "Lcom/ironsource/lifecycle/LevelPlayActivityLifecycleProvider;",
    "Lcom/mbridge/msdk/config/component/status/MBComponentLifecycleProvider;",
    "Lcom/vungle/ads/VungleProvider;",
)
private const val UNITY_ADS_INITIALIZER = "Lcom/unity3d/services/core/configuration/AdsSdkInitializer;"
private const val PICASSO_PROVIDER = "Lcom/squareup/picasso/PicassoProvider;"
private const val EMOJI_COMPAT_INITIALIZER = "Landroidx/emoji2/text/EmojiCompatInitializer;"
private const val FIAM_DATA_COLLECTION_KEY = "firebase_inapp_messaging_auto_data_collection_enabled"
private const val GLOBAL_SETTINGS = "Landroid/provider/Settings\$Global;"
private const val WIDGET_REFRESH_WORKER = "Lcom/sofascore/results/service/WidgetPeriodicRefreshWorker;"

private const val SETTINGS_FRAGMENT = "Lcom/sofascore/results/settings/SettingsFragment;"
private const val MAIN_ACTIVITY = "Lcom/sofascore/results/main/MainActivity;"
private const val HEVAL_EXTENSION = "Lapp/template/extension/hevalcontrols/"

/**
 * Every Sofascore Heval Controls feature, as the patches register it (id, name, category, default,
 * restartRequired). Ids name the user's saved choices, so a shipped id never changes.
 */
private val HEVAL_FEATURES: List<HevalFeature> = listOf(HIDE_AI_INSIGHTS) +
    MATCH_TAB_FEATURES.map { it.second } +
    SPORT_FEATURES.map { it.second } +
    START_SPORT_FEATURES.map { it.second } +
    DEFAULT_MATCH_TAB_FEATURES.map { it.second } +
    DEFAULT_COMPETITION_TAB_FEATURES.map { it.second } +
    DEFAULT_TEAM_TAB_FEATURES.map { it.second } +
    MATCH_CARD_FEATURES.map { it.second } +
    DEFAULT_PLAYER_TAB_FEATURES.map { it.second } +
    HIDEABLE_PAGES.flatMap { it.features } +
    MATCH_ROW_FEATURES +
    HIDE_TRENDING_MATCHES +
    DEFAULT_FAVORITES_TAB_FEATURES.map { it.second } +
    COMPETITION_CARD_FEATURES.map { it.second } +
    HIDE_INBOX_TIPS +
    FEED_VIDEO_FEATURES +
    DATE_ORDER_FEATURES +
    DISABLE_RATING_PROMPTS +
    BLOCK_MARKETING_NOTIFICATIONS +
    BLOCK_PROMO_ALERTS +
    HIDE_TV_CHANNELS +
    HIDE_PREDICTIONS +
    SKIP_TIPS +
    PROMO_TEXT_FEATURES.map { it.second } +
    HIDE_BETTING_CONTENT +
    HIDE_GAMBLING_WARNING +
    PROMO_POPUP_FEATURES.map { it.second } +
    PROMO_SECTION_FEATURES.map { it.second } +
    ANIMATION_FEATURES +
    SLOWER_WIDGET_REFRESH +
    LOW_MEMORY_MODE +
    QUICK_HIDE +
    HIDDEN_COUNTRIES +
    ONLY_SHOW_COUNTRIES +
    HIDDEN_COUNTRIES_IN_SPORT +
    HIDDEN_COMPETITIONS +
    HIDE_MATCH_CHAT +
    HIDE_TICKET_TRACKER +
    MAIN_TAB_FEATURES +
    SPOILER_FEATURES +
    AMOLED_BLACK +
    TURN_OFF_VIDEO_AUTOPLAY +
    COMPACT_MATCH_LISTS +
    KEEP_SCREEN_ON +
    CLEAN_SHARE_LINKS +
    OPEN_LINKS_IN_BROWSER +
    TIME_24_HOUR +
    DISABLE_SCREENSHOT_PROMPT +
    HIDE_FINISHED_MATCHES +
    KICKOFF_HOURS +
    HIDE_COMPETITION_TYPES +
    QUIET_HOURS +
    ALERT_CHANNELS +
    DELAY_ALERTS_FEATURES +
    FULL_STANDINGS +
    COPY_MATCH +
    COPY_STATISTICS +
    HIDE_IN_LINEUPS +
    CALENDAR_TV +
    HIDE_NEWS_WORDS +
    SHEET_SECTIONS.map { it.feature }

class SofascoreSmokeTest {

    @TempDir
    lateinit var workDir: File

    /** The patched classes with what several checks look up. */
    private class Patched(val classes: List<ClassDef>) {
        val byType = classes.associateBy { it.type }
        val diagnostics = "emitted classes=${classes.size}"

        fun require(type: String): ClassDef =
            byType[type] ?: error("$type not found in emitted dexes\n$diagnostics")
    }

    private fun ClassDef.methodsNamed(name: String): List<Method> = methods.filter { it.name == name }

    private fun ClassDef.referencesString(value: String): Boolean = methods.any { method ->
        method.instructions().any { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference
            ref is StringReference && ref.string == value
        }
    }

    private fun assertForcedBoxedTrue(method: Method, label: String, diagnostics: String) {
        val insns = method.instructions()
        val first = insns.getOrNull(0) as? ReferenceInstruction
        val ref = first?.reference as? FieldReference
        assertTrue(
            first != null &&
                first.opcode == Opcode.SGET_OBJECT &&
                ref != null &&
                ref.definingClass == "Ljava/lang/Boolean;" &&
                ref.name == "TRUE",
            "$label was not forced to Boolean.TRUE; first instruction is ${insns.getOrNull(0)?.opcode}\n$diagnostics"
        )
        assertTrue(
            insns.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT,
            "$label does not return immediately; second instruction is ${insns.getOrNull(1)?.opcode}\n$diagnostics"
        )
    }

    /** The modal-queue predicate, found like sofascore/shared/ModalQueue.kt finds it. */
    private fun modalPredicate(classes: List<ClassDef>, modalName: String, anchor: String, diagnostics: String): Method {
        val byType = classes.associateBy { it.type }
        val descriptor = classes.filter { cls ->
            cls.methods.any { it.name == "<clinit>" && modalName in it.strings() }
        }.singleOrNull() ?: error("no single modal descriptor named \"$modalName\"\n$diagnostics")
        val created = descriptor.methods.single { it.name == "<clinit>" }.instructions()
            .filter { it.opcode == Opcode.NEW_INSTANCE }
            .map { ((it as ReferenceInstruction).reference as TypeReference).type }
        return created.mapNotNull { byType[it] }
            .filter { "Lkotlin/jvm/functions/Function1;" in it.interfaces }
            .mapNotNull { cls -> cls.methods.firstOrNull { it.name == "invoke" && anchor in it.strings() } }
            .singleOrNull() ?: error("no single \"$modalName\" predicate holding \"$anchor\"\n$diagnostics")
    }

    /** The call [call] selects (exactly one) is followed by move-result vX, then const vX, [expected]. */
    private fun assertCallResultForced(
        method: Method,
        expected: Boolean,
        label: String,
        diagnostics: String,
        call: (MethodReference, Int) -> Boolean,
    ) {
        val insns = method.instructions()
        val index = insns.indices.singleOrNull { i ->
            val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && call(ref, i) // only invoke-* carry a MethodReference
        } ?: error("$label: call not found exactly once\n$diagnostics")
        val moveResult = insns.getOrNull(index + 1) as? OneRegisterInstruction
        val forced = insns.getOrNull(index + 2)
        assertTrue(
            insns.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT && moveResult != null &&
                forced is NarrowLiteralInstruction && forced is OneRegisterInstruction &&
                (forced.opcode == Opcode.CONST_4 || forced.opcode == Opcode.CONST_16) &&
                forced.registerA == moveResult.registerA &&
                forced.narrowLiteral == if (expected) 1 else 0,
            "$label is not forced to $expected after its move-result; got ${forced?.opcode}\n$diagnostics"
        )
    }

    /**
     * Whether [register] is written before it is read on every path from instruction [start]: fall-through,
     * branch and switch targets, and the catch handlers covering each instruction that can throw. Wide
     * reads of the register below count as reads.
     */
    private fun Method.registerDeadAt(register: Int, start: Int): Boolean {
        val impl = implementation!!
        val insns = impl.instructions.toList()
        val offsets = insns.runningFold(0) { offset, instruction -> offset + instruction.codeUnits }
        val indexAt = offsets.withIndex().associate { (i, offset) -> offset to i }
        val handlers = impl.tryBlocks.map { block ->
            Triple(block.startCodeAddress, block.startCodeAddress + block.codeUnitCount, block.exceptionHandlers.map { it.handlerCodeAddress })
        }
        fun Instruction.writes(): Int? =
            if (opcode.setsRegister() && opcode != Opcode.CHECK_CAST) (this as? OneRegisterInstruction)?.registerA else null
        fun Instruction.reads(): List<Int> {
            val all = when (this) {
                is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
                is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
                is ThreeRegisterInstruction -> listOf(registerA, registerB, registerC)
                is TwoRegisterInstruction -> listOf(registerA, registerB)
                is OneRegisterInstruction -> listOf(registerA)
                else -> emptyList()
            }
            // The /2addr forms read their A register as well as writing it.
            val read = if (writes() != null && !opcode.isTwoAddress) all.drop(1) else all
            return if (opcode.isWide) read + read.map { it + 1 } else read
        }
        val seen = HashSet<Int>()
        val work = ArrayDeque(listOf(start))
        while (work.isNotEmpty()) {
            val i = work.removeLast()
            if (i !in insns.indices || !seen.add(i)) continue
            val insn = insns[i]
            if (register in insn.reads()) return false
            if (insn.opcode.canThrow()) {
                handlers.filter { (from, to, _) -> offsets[i] in from until to }
                    .forEach { (_, _, targets) -> targets.forEach { indexAt[it]?.let(work::add) } }
            }
            if (insn.writes() == register) continue
            when {
                insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH -> {
                    val payload = insns[indexAt.getValue(offsets[i] + (insn as OffsetInstruction).codeOffset)] as SwitchPayload
                    payload.switchElements.forEach { work.add(indexAt.getValue(offsets[i] + it.offset)) }
                    work.add(i + 1)
                }
                insn.opcode == Opcode.FILL_ARRAY_DATA -> work.add(i + 1)
                insn is OffsetInstruction -> {
                    work.add(indexAt.getValue(offsets[i] + insn.codeOffset))
                    if (insn.opcode.canContinue()) work.add(i + 1)
                }
                insn.opcode.canContinue() -> work.add(i + 1)
            }
        }
        return true
    }

    /** Index of the instruction the branch at [index] jumps to. */
    private fun List<Instruction>.branchTarget(index: Int): Int {
        val offsets = runningFold(0) { offset, instruction -> offset + instruction.codeUnits }
        val target = offsets[index] + (this[index] as OffsetInstruction).codeOffset
        return offsets.indexOf(target)
    }

    /**
     * The instructions at [at] are the Heval Controls gate for [featureId]: const-string vX, the
     * /range isEnabled call on vX, move-result vX and if-eqz vX. Returns the index it jumps to.
     */
    private fun assertGate(method: Method, featureId: String, label: String, at: Int = 0): Int {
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
            test?.opcode == Opcode.IF_EQZ && (test as OneRegisterInstruction).registerA == register
        ) { "$label: the gate does not branch on the isEnabled result; got ${result?.opcode} ${test?.opcode}" }
        return insns.branchTarget(at + 3)
    }

    /**
     * [method] starts with the Heval Controls gate for [featureId], whose enabled path is [body]
     * (opcodes) and then jumps over it into the stock code; [literal] checks the body's first
     * instruction when it is a constant.
     */
    private fun assertGatedPath(method: Method, featureId: String, label: String, body: List<Opcode>, literal: Int? = null) {
        val target = assertGate(method, featureId, label)
        val insns = method.instructions()
        val path = insns.subList(4, minOf(insns.size, 4 + body.size))
        check(path.map { it.opcode } == body) { "$label: the gated path is ${path.map { it.opcode }}, expected $body" }
        if (literal != null) {
            check((path[0] as? NarrowLiteralInstruction)?.narrowLiteral == literal) { "$label: the gated path does not load $literal" }
        }
        check(target == 4 + body.size || body.last() !in setOf(Opcode.RETURN, Opcode.RETURN_OBJECT, Opcode.RETURN_VOID)) {
            "$label: the gate does not jump past the gated path"
        }
    }

    /**
     * The boolean getter answers `flag && !isEnabled(featureId)`: right before its single return
     * vX come if-eqz vX (to the return), const-string vX, the isEnabled call, move-result vX and
     * xor-int/lit8 vX, vX, 1.
     */
    private fun assertFlagGate(method: Method, featureId: String, label: String) {
        val insns = method.instructions()
        val returns = insns.indices.filter { insns[it].opcode == Opcode.RETURN }
        check(returns.size == 1) { "$label has ${returns.size} returns" }
        val ret = returns.single()
        check(ret >= 5) { "$label has no gate before its return" }
        val gate = insns.subList(ret - 5, ret)
        val register = (insns[ret] as OneRegisterInstruction).registerA
        check(
            gate[0].opcode == Opcode.IF_EQZ && (gate[0] as OneRegisterInstruction).registerA == register &&
                insns.branchTarget(ret - 5) == ret &&
                gate[1].opcode == Opcode.CONST_STRING && gate[1].stringRef() == featureId &&
                gate[2].opcode == Opcode.INVOKE_STATIC_RANGE && gate[2].methodRef()?.definingClass == HEVAL_SETTINGS_CLASS &&
                gate[2].methodRef()?.name == "isEnabled" && (gate[2] as RegisterRangeInstruction).startRegister == register &&
                gate[3].opcode == Opcode.MOVE_RESULT && (gate[3] as OneRegisterInstruction).registerA == register &&
                gate[4].opcode == Opcode.XOR_INT_LIT8 && (gate[4] as NarrowLiteralInstruction).narrowLiteral == 1
        ) { "$label is not gated by \"$featureId\" before its return; got ${gate.map { it.opcode }}" }
    }

    private fun assertHevalControls(byType: Map<String, ClassDef>) {
        // 1. The extension classes (core, screen, init provider, the Sofascore helpers) are merged.
        for (type in listOf(HEVAL_SETTINGS_CLASS, "${HEVAL_EXTENSION}Registry;", "${HEVAL_EXTENSION}InitProvider;",
            "${HEVAL_EXTENSION}ui/HevalControlsActivity;", SOFASCORE_CONTROLS_ENTRY, SOFASCORE_CONTROLS)) {
            check(type in byType) { "$type is not in the patched dex" }
        }
        // The screen title and the Settings row label use the UI name "Patch settings".
        for (type in listOf("${HEVAL_EXTENSION}ui/HevalControlsActivity;", SOFASCORE_CONTROLS_ENTRY)) {
            val strings = byType.getValue(type).methods.flatMap { it.strings() }
            check("Patch settings" in strings) { "$type does not use the \"Patch settings\" name" }
            check(strings.none { "Heval Controls" in it }) { "$type still shows \"Heval Controls\"" }
        }

        // 2. The registry lists exactly the Sofascore features. They are written in registration
        // (patch execution) order, so the records are compared as a set.
        val registry = byType.getValue("${HEVAL_EXTENSION}Registry;").methods.single { it.name == "encoded" }.instructions()
        check(registry.getOrNull(0)?.opcode == Opcode.CONST_STRING_JUMBO && registry.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT) {
            "Registry.encoded() was not rewritten"
        }
        val encoded = registry[0].stringRef()!!.split('\n')
        val wanted = encodeRegistry(HEVAL_FEATURES).split('\n')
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

        // 4. The Settings row: SettingsFragment's (View, Bundle)V onViewCreated work (R8-renamed,
        // found by shape like the fingerprint) passes its root view (p1) to addRow first.
        val onViewCreated = (byType[SETTINGS_FRAGMENT] ?: error("$SETTINGS_FRAGMENT not found")).methods.single {
            it.returnType == "V" && it.params() == listOf("Landroid/view/View;", "Landroid/os/Bundle;")
        }
        val p1 = onViewCreated.implementation!!.registerCount - 2 // this, view, state
        val entry = onViewCreated.instructions().first()
        check(entry.opcode == Opcode.INVOKE_STATIC_RANGE && entry.methodRef()?.definingClass == SOFASCORE_CONTROLS_ENTRY &&
            entry.methodRef()?.name == "addRow" && (entry as RegisterRangeInstruction).startRegister == p1 && entry.registerCount == 1
        ) { "SettingsFragment.${onViewCreated.name} does not call addRow(p1) first; got ${entry.opcode} ${entry.methodRef()}" }
        check(onViewCreated.instructions().count { it.methodRef()?.definingClass == SOFASCORE_CONTROLS_ENTRY } == 1) {
            "addRow is called more than once"
        }

        // 5. #264: MainActivity.onCreateOptionsMenu passes the Menu (p1, the stock inflate target)
        // to addToMenu right after the single MenuInflater.inflate; the stock findItem code follows.
        val optionsMenu = (byType[MAIN_ACTIVITY] ?: error("$MAIN_ACTIVITY not found")).methods.single {
            it.name == "onCreateOptionsMenu" && it.params() == listOf("Landroid/view/Menu;")
        }
        val menuInsns = optionsMenu.instructions()
        val menuP1 = optionsMenu.implementation!!.registerCount - 1
        val inflates = menuInsns.withIndex().filter { it.value.methodRef()?.let { c -> c.definingClass == "Landroid/view/MenuInflater;" && c.name == "inflate" } == true }
        check(inflates.size == 1) { "onCreateOptionsMenu inflates ${inflates.size} menus" }
        val inflateAt = inflates.single().index
        check((menuInsns[inflateAt] as FiveRegisterInstruction).registerE == menuP1) { "the stock inflate no longer targets p1" }
        val shortcut = menuInsns.getOrNull(inflateAt + 1)
        check(shortcut?.opcode == Opcode.INVOKE_STATIC_RANGE && shortcut.methodRef()?.definingClass == SOFASCORE_SHORTCUT &&
            shortcut.methodRef()?.name == "addToMenu" && shortcut.methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf("Landroid/view/Menu;") &&
            (shortcut as RegisterRangeInstruction).startRegister == menuP1 && shortcut.registerCount == 1
        ) { "onCreateOptionsMenu does not call addToMenu(p1) after inflate; got ${shortcut?.opcode} ${shortcut?.methodRef()}" }
        check(menuInsns.getOrNull(inflateAt + 3)?.methodRef()?.name == "findItem") { "onCreateOptionsMenu: stock findItem moved" }
        check(menuInsns.count { it.methodRef()?.definingClass == SOFASCORE_SHORTCUT } == 1) { "addToMenu is called more than once" }
        check("menu_profile" in byType.getValue(SOFASCORE_SHORTCUT).methods.flatMap { it.strings() }) {
            "PatchSettingsShortcut does not look up menu_profile"
        }
        check("${HEVAL_EXTENSION}ui/ProfileShortcut;" in byType) { "ProfileShortcut is not in the patched dex" }
    }

    /**
     * Use custom font: every stock font resource keeps its name and id but now holds a font-family XML that points
     * at the added custom font resource with the weight the resource stands for. [variable] is the variable font
     * file (wght 300-800, wdth 80-100), [staticBold] the static bold file.
     */
    private fun assertCustomFont(stock: File, patched: File, variable: File, staticBold: File, replaceDigits: Boolean = false) {
        fun table(apk: File) = ZipFile(apk).use { zip -> zip.getInputStream(zip.getEntry("resources.arsc")).use { TableBlock.load(it) } }
        val stockTable = table(stock)
        val patchedTable = table(patched)
        fun font(table: TableBlock, name: String) = table.getLocalResource("font", name) ?: error("font/$name is not in resources.arsc")
        val stockIds = SOFASCORE_FONTS.map { font(stockTable, it.name).resourceId }.toSet()
        check(stockIds.size == 9) { "expected nine stock font ids, got $stockIds" }

        // The added resources: the variable font (.ttf) and the static bold file (.otf, CFF); no medium file was given.
        val added = mapOf(
            "res/font/$CUSTOM_FONT_RESOURCE.ttf" to variable.readBytes(),
            "res/font/$CUSTOM_FONT_BOLD_RESOURCE.otf" to staticBold.readBytes(),
        )
        for ((name, path) in listOf(CUSTOM_FONT_RESOURCE to added.keys.first(), CUSTOM_FONT_BOLD_RESOURCE to added.keys.last())) {
            val entry = font(patchedTable, name)
            check(entry.resourceId !in stockIds && entry.resourceId ushr 16 == 0x7f09) { "font/$name got id 0x%08x".format(entry.resourceId) }
            check(entry.stringValues.asSequence().toList() == listOf(path)) { "font/$name points at ${entry.stringValues.asSequence().toList()}" }
        }
        check(patchedTable.getLocalResource("font", CUSTOM_FONT_MEDIUM_RESOURCE) == null) { "a medium font was added without a medium file" }

        // Expected weight, variation settings and target per stock font. The condensed width is clamped to the
        // font's 80 minimum; the static bold file keeps its own weight (OS/2 700) and gets no variation settings.
        val expected = mapOf(
            "optimistic_vf" to Triple(CUSTOM_FONT_RESOURCE, 400, "'wght' 400"),
            "roboto_medium_numbers" to Triple(CUSTOM_FONT_RESOURCE, 500, "'wght' 500"),
            "sofascore_mono_regular" to Triple(CUSTOM_FONT_RESOURCE, 400, "'wght' 400"),
            "sofascore_sans_bold" to Triple(CUSTOM_FONT_BOLD_RESOURCE, 700, null),
            "sofascore_sans_bold_condensed" to Triple(CUSTOM_FONT_BOLD_RESOURCE, 700, null),
            "sofascore_sans_medium" to Triple(CUSTOM_FONT_RESOURCE, 500, "'wght' 500"),
            "sofascore_sans_medium_condensed" to Triple(CUSTOM_FONT_RESOURCE, 500, "'wght' 500, 'wdth' 80"),
            "sofascore_sans_regular" to Triple(CUSTOM_FONT_RESOURCE, 400, "'wght' 400"),
            "sofascore_sans_regular_condensed" to Triple(CUSTOM_FONT_RESOURCE, 400, "'wght' 400, 'wdth' 80"),
        )
        check(expected.keys == SOFASCORE_FONTS.map { it.name }.toSet()) { "font list changed: ${SOFASCORE_FONTS.map { it.name }}" }
        val attribute = Regex("""(?:android:)?(\w+)="([^"]*)"""")
        val fontAttributeIds = mapOf(
            "r0x01010532" to "font", "r0x01010533" to "fontWeight", "r0x0101053f" to "fontStyle", "r0x01010570" to "fontVariationSettings",
        )
        ZipFile(patched).use { zip ->
            for ((path, bytes) in added) {
                val entry = zip.getEntry(path) ?: error("$path missing from patched APK")
                check(zip.getInputStream(entry).use { it.readBytes() }.contentEquals(bytes)) { "$path is not the custom font file" }
            }
            for (font in SOFASCORE_FONTS) {
                if (font.tabular && !replaceDigits) {
                    // "Replace score digits" is off by default: the fixed-width digit fonts stay the stock files.
                    val entry = font(patchedTable, font.name)
                    check(entry.stringValues.asSequence().toList() == listOf(font.path)) {
                        "font/${font.name} should stay stock, points at ${entry.stringValues.asSequence().toList()}"
                    }
                    val kept = zip.getEntry(font.path) ?: error("${font.path} missing: the digit font must stay")
                    val stockBytes = ZipFile(stock).use { s -> s.getInputStream(s.getEntry(font.path)).use { it.readBytes() } }
                    check(zip.getInputStream(kept).use { it.readBytes() }.contentEquals(stockBytes)) { "${font.path} changed" }
                    check(zip.getEntry(font.xmlPath) == null) { "${font.xmlPath} added although digits stay stock" }
                    continue
                }
                val (target, weight, variation) = expected.getValue(font.name)
                check(zip.getEntry(font.path) == null) { "${font.path} is still in the patched APK" }
                // Same name and id as stock; the entry now names the XML.
                val entry = font(patchedTable, font.name)
                check(entry.resourceId == font(stockTable, font.name).resourceId) {
                    "font/${font.name} id changed: 0x%08x -> 0x%08x".format(font(stockTable, font.name).resourceId, entry.resourceId)
                }
                check(entry.stringValues.asSequence().toList() == listOf(font.xmlPath)) {
                    "font/${font.name} points at ${entry.stringValues.asSequence().toList()}"
                }
                val xmlEntry = zip.getEntry(font.xmlPath) ?: error("${font.xmlPath} missing from patched APK")
                val document = ResXmlDocument()
                zip.getInputStream(xmlEntry).use { document.readBytes(it) }
                document.setPackageBlock(patchedTable.pickOne())
                val xml = document.serializeToXml()
                check(Regex("<font-family\\s").containsMatchIn(xml) && Regex("<font\\s").findAll(xml).count() == 1) {
                    "${font.xmlPath} is not a one-font font-family:\n$xml"
                }
                // Without the framework table ARSCLib prints android attributes by id (r0x0101xxxx).
                val fontElement = Regex("<font\\s[^>]*>").find(xml)!!.value
                val attributes = attribute.findAll(fontElement).associate { (fontAttributeIds[it.groupValues[1]] ?: it.groupValues[1]) to it.groupValues[2] }
                check(attributes["font"] == "@font/$target") { "${font.xmlPath}: font=${attributes["font"]}, want @font/$target\n$xml" }
                check(attributes["fontWeight"] == "$weight") { "${font.xmlPath}: fontWeight=${attributes["fontWeight"]}, want $weight\n$xml" }
                check(attributes["fontStyle"] == "0" || attributes["fontStyle"] == "normal") { "${font.xmlPath}: fontStyle=${attributes["fontStyle"]}\n$xml" }
                check(attributes["fontVariationSettings"] == variation) {
                    "${font.xmlPath}: fontVariationSettings=${attributes["fontVariationSettings"]}, want $variation\n$xml"
                }
            }
        }

        // A single static font keeps its own weight in every resource and gets no variation settings: Android
        // would not make it bold, so the bold resources do not claim 700.
        val staticRegular = ZipFile(stock).use { zip -> zip.getInputStream(zip.getEntry("res/font/sofascore_sans_regular.otf")).use { it.readBytes() } }
        val staticInfo = readFontInfo(staticRegular)
        check(staticInfo.axes.isEmpty() && staticInfo.weightClass == 400) { "static test font: axes=${staticInfo.axes.keys} weight=${staticInfo.weightClass}" }
        for (slot in FontSlotWeight.entries) {
            val xml = fontFamilyXml(CUSTOM_FONT_RESOURCE, staticInfo, slot, condensed = true)
            check("android:fontWeight=\"400\"" in xml && "fontVariationSettings" !in xml && "@font/$CUSTOM_FONT_RESOURCE\"" in xml) {
                "static font XML for $slot:\n$xml"
            }
        }
        val variableInfo = readFontInfo(variable.readBytes())
        check(variableInfo.axes["wght"]?.let { it.min == 300f && it.max == 800f } == true && variableInfo.axes["wdth"]?.min == 80f) {
            "variable test font axes: ${variableInfo.axes.mapValues { "${it.value.min}..${it.value.max}" }}"
        }
    }

    @Test
    fun `custom font with replaced digits also turns the tabular fonts into XMLs`() {
        val root = repoRoot()
        val apk = File(root, "apks/sofascore/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        val dir = File(workDir, "digits").apply { mkdirs() }
        val customFont = File(dir, "custom-font.ttf")
        val customBoldFont = File(dir, "custom-font-bold.otf")
        ZipFile(apk).use { zip ->
            for ((path, copy) in listOf("res/font/optimistic_vf.ttf" to customFont, "res/font/sofascore_sans_bold.otf" to customBoldFont)) {
                zip.getInputStream(zip.getEntry(path) ?: error("stock font $path not found")).use { input -> copy.outputStream().use { input.copyTo(it) } }
            }
        }
        var patched: File? = null
        val allPatches = loadAllPatches(newestPatchBundle(root))
        try {
            applyPatches(
                apk = apk,
                workDir = dir,
                pkg = PKG,
                version = "26.12.14",
                patchNames = setOf("Use custom font"),
                expectDex = false,
                allPatches = allPatches,
                onPatchedApk = { patched = File(dir, "kept-digits.apk").also { copy -> it.copyTo(copy, overwrite = true) } },
                options = mapOf(
                    "Use custom font" to mapOf(
                        "fontFile" to customFont.absolutePath, "boldFontFile" to customBoldFont.absolutePath, "replaceDigits" to true,
                    ),
                ),
            )
        } finally {
            // Patch objects are shared by the tests in this JVM: leave the font options at their defaults.
            allPatches.filter { it.name == "Use custom font" }.forEach { patch -> patch.options.values.forEach { it.reset() } }
        }
        assertCustomFont(apk, patched ?: error("patched APK missing"), customFont, customBoldFont, replaceDigits = true)
    }

    // Issue #275: each picked hide patch brings its four pictures (light and dark, off and on), byte for byte.
    private fun assertPreviewPictures(patched: File) {
        val names = listOf(
            "hide_trending_matches", "hide_team_logos", "hide_row_bell", "hide_main_tab", "hide_tab",
            "hide_betting_content", "hide_predictions", "hide_match_chat", "hide_tv_channels",
        )
        val expected = names.flatMap { name -> listOf("light_off", "light_on", "dark_off", "dark_on").map { "${name}_$it.webp" } }.toSet()
        ZipFile(patched).use { zip ->
            val prefix = "assets/heval_previews/"
            val found = zip.entries().asSequence().filter { !it.isDirectory }.map { it.name }.filter { it.startsWith(prefix) }.map { it.removePrefix(prefix) }.toSet()
            assertEquals(expected, found, "preview pictures in the patched APK")
            for (file in expected) {
                val source = File(repoRoot(), "patches/src/main/resources/previews/sofascore/$file").readBytes()
                val packed = zip.getInputStream(zip.getEntry(prefix + file)).use { it.readBytes() }
                assertTrue(source.contentEquals(packed), "$file differs from the source picture")
                assertTrue(String(source, 0, 4, Charsets.US_ASCII) == "RIFF" && String(source, 8, 4, Charsets.US_ASCII) == "WEBP", "$file is not a WebP picture")
            }
        }
    }

    @Test
    fun `all Sofascore patches apply and mutate the expected bytecode`() {
        val root = repoRoot()
        val apk = File(root, "apks/sofascore/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        var patchedApkFile: File? = null
        // Use custom font: Sofascore's own variable font (wght 300-800, wdth 80-100) as the font file and its
        // static bold file as the bold font file, so both kinds are checked in one run.
        val customFont = File(workDir, "custom-font.ttf")
        val customBoldFont = File(workDir, "custom-font-bold.otf")
        ZipFile(apk).use { zip ->
            for ((path, copy) in listOf("res/font/optimistic_vf.ttf" to customFont, "res/font/sofascore_sans_bold.otf" to customBoldFont)) {
                val entry = zip.getEntry(path) ?: error("stock font $path not found")
                zip.getInputStream(entry).use { input -> copy.outputStream().use { input.copyTo(it) } }
            }
        }
        val allPatches = loadAllPatches(newestPatchBundle(root))
        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "26.12.14",
            patchNames = SOFASCORE_PATCHES,
            allPatches = allPatches,
            onPatchedApk = { patchedApkFile = File(workDir, "kept-chelsea.apk").also { copy -> it.copyTo(copy, overwrite = true) } },
            options = mapOf(
                "Accent colours" to mapOf("scheme" to "Chelsea"),
                "Use custom font" to mapOf(
                    "fontFile" to customFont.absolutePath, "boldFontFile" to customBoldFont.absolutePath, "replaceDigits" to false,
                ),
            ),
        )
        assertCustomFont(apk, patchedApkFile ?: error("patched APK missing"), customFont, customBoldFont)
        assertPreviewPictures(patchedApkFile ?: error("patched APK missing"))
        assertMountHost(classes, "com.facebook.CustomTabMainActivity")
        val patched = Patched(classes)
        val byType = patched.byType
        val diagnostics = patched.diagnostics

        with(patched) {
            assertAdFlagsForced()
            assertPremiumForced()
            assertAnalyticsSilent()
            assertCrashlyticsSilent()
            assertOwnAnalyticsAndPerformanceSilent()
            assertFacebookAdsOnlyOff()
            assertMarketingBlocked()
            assertUpgradeSheetNotQueued()
            assertAdStartupOff()
            assertModalQueueFiltered()
            assertBettingHidden()
        }

        // GmsCore support + Spoof signature (MicroG RE push and Google login). The shared
        // assertion also checks ensurePlayServicesAvailable, here a(Context)V.
        assertGmsCoreSupport(classes, workDir, PKG, START_ACTIVITY, SIGNATURE_SHA1, expectCredentialRouting = true)
        assertSpoofSignature(classes, PKG, SIGNATURE_SHA1)
        with(patched) {
            assertDeveloperOptionsUnlocked()
            assertMatchTabFlags()
            assertSportsHidden()
            assertPromoSectionsHidden()
            assertHiddenTabsNotOpened()
        }

        // Start-up work, animation speed and widget refresh (2026-11-03).
        assertStartupAndSpeed(classes, byType, diagnostics)

        // Hide countries (2026-11-03): getter filters, request lambda filters and picker seeds.
        assertHideCountries(classes, byType, diagnostics)

        // Update prompts, match chat and main tabs (2026-11-06).
        assertUpdateChatAndTabs(classes, byType)

        // Spoiler-free mode (2026-11-08): push gate, menu items, list rows and widget.
        val stockClasses = originalClasses(apk)
        SpoilerFreeChecks(byType, stockClasses).assertAll()
        assertSofascoreSpoilerGaps(classes)
        assertMatchFilter(classes, stockClasses)
        assertCopyStatistics(classes, stockClasses)
        assertAlerts(classes, stockClasses)
        assertDelayAlerts(classes, stockClasses)
        assertFullStandings(classes, stockClasses)
        assertLineups(classes, stockClasses)
        assertPlayerSheetAndCalendar(classes, stockClasses)
        assertCalendarTv(classes, stockClasses)
        assertNewsWords(classes, stockClasses)

        // Idea batch (2026-11-29): promo alerts, TV and prediction hiding, tips, more Remote Config keys.
        assertPromoAlertsTvPredictionsAndTips(classes, byType)

        // Start sport and Date order (2026-12-01).
        assertStartSportAndDateOrder(classes, stockClasses)

        // Default match tab (2026-12-13).
        assertMatchPageAdditions(classes, stockClasses)

        // Default competition tab, Default team tab and Hide match cards (2026-12-18).
        assertPageTabsAndCards(classes, stockClasses)
        assertHiddenPageTabs(classes, stockClasses)
        assertSimplerMatchRows(classes, stockClasses)
        assertHiddenTrendingMatches(classes, stockClasses)

        // Default Favorites tab, Hide competition cards, Hide inbox tips, Hide shorts and influencer videos (2026-12-23).
        assertFavoritesCardsTipsAndFeed(classes, stockClasses)

        // Hide from pages (2026-11-23): the Leagues tab's country row hook (the page gates are in assertSpoilerFree).
        assertQuickHideRow(classes, stockClasses)

        // Sponsor branding, Games reminders, feed home-tab prompt and Facebook app events (2026-12-14).
        assertBrandingRemindersAndEvents(classes, stockClasses)

        patched.assertGamblingWarningHidden(stockClasses)

        // AMOLED black (2026-11-09): the night cards and elevated surfaces are near black.
        assertAmoledBlack()

        // Comfort batch (2026-11-12): compact match rows, keep screen on, clean shared links, screenshot prompt.
        assertCompactMatchLists()
        assertComfortHooks(classes, byType, diagnostics)

        // Spoiler-free phase 5, Open links in browser and 24-hour time (2026-12-01).
        assertLinksAndTime(classes, byType, stockClasses, diagnostics)

        // Heval Controls: extension, registry, manifest components and the Settings row.
        assertHevalControls(byType)

        // Accent colours (2026-12-01): the club scheme above, then a Material You run of its own (last, because
        // it decodes into a second work directory).
        assertAccentColours(apk, patchedApkFile ?: error("onPatchedApk was not called"), allPatches)
        // Colour-blind palette (2026-12-13): a run of its own, so the Accent colours run keeps its exact colour set.
        assertColourBlindPalette(apk, patchInto(apk, allPatches, "colour-blind", setOf("Colour-blind palette")).first)

        // Material You backgrounds (2026-12-02): runs of its own, because it cannot be combined with AMOLED black.
        assertMaterialYouBackgrounds(apk, allPatches)
    }

    private fun Patched.assertAdFlagsForced() {
        // Disable ads: the three UserAccount flags the ad logic consults.
        assertForcedBoolean(
            require(USER_ACCOUNT).methodsNamed("getForceAds").single(),
            expected = false, label = "UserAccount.getForceAds()", diagnostics
        )
        assertForcedBoolean(
            require(USER_ACCOUNT).methodsNamed("getForceHideAds").single(),
            expected = true, label = "UserAccount.getForceHideAds()", diagnostics
        )
        assertForcedBoolean(
            require(USER_ACCOUNT).methodsNamed("getHasServerAds").single(),
            expected = false, label = "UserAccount.getHasServerAds()", diagnostics
        )
    }

    private fun Patched.assertPremiumForced() {
        // Enable Premium: both boxed-Boolean premium flags.
        assertForcedBoxedTrue(
            require(USER_ACCOUNT).methodsNamed("getHasPremium").single(),
            label = "UserAccount.getHasPremium()", diagnostics
        )
        assertForcedBoxedTrue(
            require(PROFILE_DATA).methodsNamed("getHasPremium").single(),
            label = "ProfileData.getHasPremium()", diagnostics
        )
    }

    private fun Patched.assertAnalyticsSilent() {
        // Disable telemetry: AppsFlyer (start, both logEvent overloads, logSession and
        // logAdRevenue, found like the patch by the AppsFlyerLib superclass), the measurement
        // logEvent entry point, and the Firebase Analytics manifest switch.
        val appsFlyer = classes.firstOrNull { it.superclass == APPSFLYER_LIB }
            ?: error("AppsFlyerLib subclass not found in emitted dexes\n$diagnostics")
        for (method in appsFlyer.methods.filter {
            it.name in APPSFLYER_METHODS && it.returnType == "V" && it.implementation != null
        }) {
            assertReturnsEarlyVoid(
                method,
                label = "${appsFlyer.type}.${method.name}(${method.parameterTypes.joinToString()})",
                diagnostics,
            )
        }
        // Every name must be present (the patch fails when one matches nothing): an anchor that
        // matched nothing must fail the test.
        for (name in APPSFLYER_METHODS) {
            assertTrue(
                appsFlyer.methods.any { it.name == name && it.returnType == "V" && it.implementation != null },
                "AppsFlyerLib subclass has no concrete $name()\n$diagnostics",
            )
        }
        val measurementEvents = require(GMS_MEASUREMENT).methodsNamed("logEvent")
            .filter { it.returnType == "V" && it.implementation != null }
        assertTrue(measurementEvents.isNotEmpty(), "AppMeasurementSdk has no concrete logEvent\n$diagnostics")
        for (event in measurementEvents) {
            assertReturnsEarlyVoid(
                event,
                label = "AppMeasurementSdk.logEvent(${event.parameterTypes.joinToString()})", diagnostics
            )
        }

        // The "firebase_analytics_collection_deactivated" read (the R8-renamed measurement
        // config, found like the patch: the single method holding the string) answers
        // Boolean.TRUE right after its move-result-object, so measurement never starts and
        // the automatic first_open / session_start / screen_view events never fire.
        val analyticsReaders = classes.flatMap { cls -> cls.methods }
            .filter { method -> ANALYTICS_DEACTIVATED_KEY in method.strings() }
        assertTrue(
            analyticsReaders.size == 1,
            "expected one $ANALYTICS_DEACTIVATED_KEY reader, found " +
                "${analyticsReaders.map { "${it.definingClass}.${it.name}" }}\n$diagnostics",
        )
        val readInsns = analyticsReaders.single().instructions()
        val keyIndex = readInsns.indexOfFirst { it.stringRef() == ANALYTICS_DEACTIVATED_KEY }
        assertTrue(keyIndex >= 0, "the $ANALYTICS_DEACTIVATED_KEY string vanished\n$diagnostics")
        val keyRegister = (readInsns[keyIndex] as OneRegisterInstruction).registerA
        val invoke = readInsns.getOrNull(keyIndex + 1)
        val call = (invoke as? ReferenceInstruction)?.reference as? MethodReference
        assertTrue(
            invoke is FiveRegisterInstruction && invoke.registerCount == 2 &&
                call?.returnType == "Ljava/lang/Boolean;" &&
                call.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
                invoke.registerD == keyRegister,
            "the $ANALYTICS_DEACTIVATED_KEY string is not read through a Boolean get(String) " +
                "instance call taking it as the key; got ${invoke?.opcode} $call\n$diagnostics",
        )
        val move = readInsns.getOrNull(keyIndex + 2) as? OneRegisterInstruction
        val forced = readInsns.getOrNull(keyIndex + 3) as? ReferenceInstruction
        val forcedField = forced?.reference as? FieldReference
        assertTrue(
            readInsns.getOrNull(keyIndex + 2)?.opcode == Opcode.MOVE_RESULT_OBJECT && move != null &&
                forced?.opcode == Opcode.SGET_OBJECT &&
                forcedField?.definingClass == "Ljava/lang/Boolean;" && forcedField.name == "TRUE" &&
                (forced as OneRegisterInstruction).registerA == move.registerA,
            "the $ANALYTICS_DEACTIVATED_KEY read is not overwritten with Boolean.TRUE; got " +
                "${readInsns.drop(keyIndex).take(4).map { it.opcode }}\n$diagnostics",
        )
    }

    private fun Patched.assertCrashlyticsSilent() {
        // Crashlytics is R8-renamed; locate its classes the same way the patch does.
        val crashlyticsClasses = classes.filter { it.referencesString(CRASHLYTICS_KEY) }
        assertTrue(
            crashlyticsClasses.isNotEmpty(),
            "no class referencing '$CRASHLYTICS_KEY' in emitted dexes\n$diagnostics"
        )
        // Every concrete method the patch targets, not only the first (the patch throws when there is none).
        val crashlyticsGetters = crashlyticsClasses.flatMap { cls ->
            cls.methods.filter { it.implementation != null && it.returnType == "Z" && it.parameterTypes.isEmpty() }
        }
        assertTrue(crashlyticsGetters.isNotEmpty(), "Crashlytics settings getter not found\n$diagnostics")
        for (getter in crashlyticsGetters) {
            assertForcedBoolean(
                getter, expected = false,
                label = "Crashlytics ${getter.definingClass}.${getter.name}() getter", diagnostics
            )
        }
        classes.firstOrNull { it.type == "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;" }?.let { crashlyticsApi ->
            for (name in listOf("recordException", "log", "setCustomKey")) {
                val concrete = crashlyticsApi.methods.filter { it.name == name && it.returnType == "V" && it.implementation != null }
                assertTrue(concrete.isNotEmpty(), "FirebaseCrashlytics has no concrete $name, $diagnostics")
                for (m in concrete) {
                    assertReturnsEarlyVoid(m, label = "FirebaseCrashlytics.$name(${m.parameterTypes.joinToString()})", diagnostics)
                }
            }
            assertTrue(
                crashlyticsApi.methods.count { it.name == "recordException" && it.implementation != null } >= 2,
                "expected both recordException overloads, $diagnostics"
            )
        }
        classes.firstOrNull { it.type == "Lcom/google/firebase/crashlytics/ndk/FirebaseCrashlyticsNdk;" }?.let { crashlyticsNdk ->
            for (name in listOf("prepareNativeSession", "installSignalHandler")) {
                val m = crashlyticsNdk.methods.single { it.name == name && it.implementation != null }
                assertReturnsEarlyVoid(m, label = "FirebaseCrashlyticsNdk.$name", diagnostics)
            }
            // The session id check still reads the (now never set) field, so it stays stock and false.
            assertTrue(
                crashlyticsNdk.methods.single { it.name == "hasCrashDataForCurrentSession" }.instructions().first().opcode ==
                    Opcode.IGET_OBJECT,
                "hasCrashDataForCurrentSession must stay stock, $diagnostics"
            )
        }
    }

    private fun Patched.assertOwnAnalyticsAndPerformanceSilent() {
        // Sofascore's own analytics sender, found like the fingerprint: the (String,
        // FirebaseBundle)V method holding "event_date" and "event_timestamp". It returns at once.
        val analyticsSenders = classes.flatMap { it.methods }.filter { m ->
            m.returnType == "V" && m.params() == listOf("Ljava/lang/String;", FIREBASE_BUNDLE) &&
                m.strings().containsAll(listOf("event_date", "event_timestamp"))
        }
        assertTrue(
            analyticsSenders.size == 1,
            "expected one Sofascore analytics sender, found ${analyticsSenders.size}\n$diagnostics"
        )
        assertReturnsEarlyVoid(
            analyticsSenders.single(),
            label = "Sofascore analytics sender ${analyticsSenders.single().definingClass}", diagnostics
        )

        // Firebase Performance: isPerformanceMonitoringEnabled (R8-renamed; the no-arg boolean
        // holding the "fpr_*" keys and "com.google.firebase.perf.SdkEnabled") returns false.
        val perfEnabled = classes.flatMap { it.methods }.filter { m ->
            m.returnType == "Z" && m.parameterTypes.isEmpty() &&
                m.strings().containsAll(
                    listOf("fpr_enabled", "fpr_disabled_android_versions", "com.google.firebase.perf.SdkEnabled")
                )
        }
        assertTrue(
            perfEnabled.size == 1,
            "expected one isPerformanceMonitoringEnabled, found ${perfEnabled.size}\n$diagnostics"
        )
        assertForcedBoolean(
            perfEnabled.single(), expected = false,
            label = "Firebase Performance isPerformanceMonitoringEnabled()", diagnostics
        )
    }

    private fun Patched.assertFacebookAdsOnlyOff() {
        // Disable Facebook SDK: only the Audience Network (ads) init provider is
        // neutered. FacebookInitProvider must keep initializing the SDK, otherwise
        // the login screen crashes with "SDK has not been initialized" (issue #24).
        assertForcedBoolean(
            require(AUDIENCE_PROVIDER).methodsNamed("onCreate").single(),
            expected = false, label = "AudienceNetworkContentProvider.onCreate()", diagnostics
        )
        // FacebookInitProvider.onCreate() keeps its stock start: getContext(), a null check, then the
        // synchronized SDK initialisation (static call taking the Context) before the final
        // `return false`. The class behind the init call is R8-renamed, so only its shape is checked.
        val initOnCreate = require(FACEBOOK_PROVIDER).methodsNamed("onCreate").single()
        val initInsns = initOnCreate.instructions()
        assertTrue(
            initInsns.take(8).map { it.opcode } == listOf(
                Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, Opcode.SGET_OBJECT,
                Opcode.CONST_CLASS, Opcode.MONITOR_ENTER, Opcode.INVOKE_STATIC, Opcode.MONITOR_EXIT,
            ) && initInsns[0].methodRef()?.let {
                it.definingClass == "Landroid/content/ContentProvider;" && it.name == "getContext"
            } == true && initInsns[6].methodRef()?.let {
                it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(CONTEXT)
            } == true && initInsns.size == 19,
            "FacebookInitProvider.onCreate() is not the stock sdkInitialize() path - login needs it " +
                "(issue #24); got ${initInsns.map { it.opcode }}\n$diagnostics"
        )
        // The two manifest flags are present and false (overwritten when the stock manifest had one).
        val facebookManifest = workDir.walkTopDown()
            .firstOrNull { it.name == "AndroidManifest.xml" && it.readText().contains("hevalcontrols") }
            ?: error("no decoded AndroidManifest.xml under $workDir")
        val facebookApplication = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(facebookManifest)
            .documentElement.getElementsByTagName("application").item(0) as Element
        val facebookMeta = facebookApplication.getElementsByTagName("meta-data").let { list ->
            (0 until list.length).map { list.item(it) as Element }
        }
        for (flag in listOf("com.facebook.sdk.AutoLogAppEventsEnabled", "com.facebook.sdk.AdvertiserIDCollectionEnabled")) {
            val entries = facebookMeta.filter { it.getAttribute("android:name") == flag }
            assertTrue(entries.size == 1, "expected one $flag meta-data, found ${entries.size}")
            assertTrue(entries.single().getAttribute("android:value") == "false", "$flag is not false")
        }

        // Disable Play Integrity is intentionally absent: the Play Integrity classes are not
        // bundled in this build (the AppsFlyer SDK only references them, behind a catch), so
        // there is nothing to patch. The patch was removed as part of the 26.09.07 update.
    }

    private fun Patched.assertMarketingBlocked() {
        // Block marketing notifications (a Heval Controls switch): while it is on, the promo sheet
        // dismisses before rendering, the promotion banners stay GONE and every FIAM display returns.
        val marketing = BLOCK_MARKETING_NOTIFICATIONS.id
        val dismiss = listOf(Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID)
        assertGatedPath(require(PROMOTION_MODAL).methodsNamed("onViewCreated").single(), marketing, "PromotionModal.onViewCreated()", dismiss)
        // R8 renames DialogFragment.dismiss(), so what it does is checked: dismissInternal(false, false).
        val dismissCall = require(PROMOTION_MODAL).methodsNamed("onViewCreated").single().instructions()[4].methodRef()!!
        val dismissBody = byType[dismissCall.definingClass]?.methods
            ?.singleOrNull { it.name == dismissCall.name && it.params().isEmpty() && it.returnType == "V" }?.instructions().orEmpty()
        check(
            dismissCall.definingClass == "Landroidx/fragment/app/DialogFragment;" &&
                dismissBody.map { it.opcode } == listOf(Opcode.CONST_4, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID) &&
                (dismissBody[0] as NarrowLiteralInstruction).narrowLiteral == 0 &&
                dismissBody[1].methodRef()!!.let { it.definingClass == dismissCall.definingClass && it.params() == listOf("Z", "Z") } &&
                (dismissBody[1] as FiveRegisterInstruction).let { it.registerD == it.registerE && it.registerD == (dismissBody[0] as OneRegisterInstruction).registerA },
        ) { "PromotionModal.onViewCreated() does not dismiss: $dismissCall ${dismissBody.map { it.opcode }}" }
        for (banner in PROMO_BANNERS) {
            // const/16 p1, 0x8, then the stock setVisibility (the gate falls through).
            assertGatedPath(require(banner).method("setVisibility", listOf("I")), marketing, "$banner.setVisibility", listOf(Opcode.CONST_16), literal = 8)
        }
        val fiamDisplays = classes.filter {
            "Lcom/google/firebase/inappmessaging/FirebaseInAppMessagingDisplay;" in it.interfaces
        }.map { it.methodsNamed("displayMessage").single() }.filter { it.instructions().first().opcode != Opcode.RETURN_VOID }
        assertTrue(fiamDisplays.isNotEmpty(), "no FirebaseInAppMessagingDisplay implementation with a body\n$diagnostics")
        for (display in fiamDisplays) {
            assertGatedPath(display, marketing, "${display.definingClass}.displayMessage()", listOf(Opcode.RETURN_VOID))
        }
    }

    private fun Patched.assertUpgradeSheetNotQueued() {
        // Disable ads: the "Active subscription" upgrade sheet's queue predicate reads
        // getHasServerAds() as true, so the sheet is not queued for everyone.
        assertCallResultForced(
            modalPredicate(classes, "Active subscription", "PR_XAIST", diagnostics),
            expected = true, label = "Active subscription predicate getHasServerAds()", diagnostics
        ) { ref, _ -> ref.definingClass == USER_ACCOUNT && ref.name == "getHasServerAds" }
    }

    private fun Patched.assertAdStartupOff() {
        // Disable ads: ReleaseApp's consent method (no-arg void holding the consent-type strings)
        // keeps its Firebase consent code. Since 26.10.26 it is declared by ReleaseApp's R8-renamed
        // superclass, so search the whole chain.
        val appChain = generateSequence(RELEASE_APP) { byType[it]?.superclass }.mapNotNull { byType[it] }.toList()
        val consentMethod = appChain.flatMap { it.methods }.filter { m ->
            m.returnType == "V" && m.parameterTypes.isEmpty() &&
                m.strings().containsAll(listOf("ad_personalization", "analytics_storage"))
        }.singleOrNull() ?: error("no single ReleaseApp consent method\n$diagnostics")
        fun Method.calls(owner: String, name: String) = instructions().count { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.definingClass == owner && ref.name == name
        }
        assertTrue(
            consentMethod.strings().containsAll(CONSENT_TYPES) &&
                consentMethod.calls("Landroid/os/BaseBundle;", "putString") >= CONSENT_TYPES.size &&
                consentMethod.calls("Lcom/google/firebase/analytics/FirebaseAnalytics;", "getInstance") == 1,
            "ReleaseApp.${consentMethod.name}() lost its Firebase consent code\n$diagnostics"
        )
        // The ad SDK start-up (since 26.11.16 the invokeSuspend of the coroutine the consent method
        // launches; found by its Vungle setGDPRStatus call, as the patch does) builds the thread
        // but never starts it: its constructor is followed by the Unit load and return-object.
        val startup = classes.flatMap { it.methods }.filter { m ->
            m.implementation != null && m.calls("Lcom/vungle/ads/VunglePrivacySettings;", "setGDPRStatus") > 0
        }.singleOrNull() ?: error("no single ad SDK start-up method\n$diagnostics")
        val startupInsns = startup.instructions()
        assertTrue(
            startup.calls("Ljava/lang/Thread;", "start") == 0,
            "${startup.definingClass}->${startup.name} still calls Thread.start()\n$diagnostics"
        )
        val threadInit = startupInsns.indexOfLast { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Ljava/lang/Thread;" && ref.name == "<init>"
        }
        assertTrue(
            threadInit >= 0 && startupInsns.drop(threadInit + 1).take(2).any { it.opcode == Opcode.RETURN_OBJECT },
            "${startup.definingClass}->${startup.name}: Thread.<init> is not followed by return-object; got " +
                "${startupInsns.drop(threadInit + 1).take(2).map { it.opcode }}\n$diagnostics"
        )
        // Disable ads, rule 9: with init skipped, every MobileAds static void returns at once
        // (openDebugMenu is reachable from the hidden developer options).
        val mobileAds = require("Lcom/google/android/gms/ads/MobileAds;")
        for (name in listOf("initialize", "openDebugMenu", "setAppVolume", "setAppMuted")) {
            val statics = mobileAds.methods.filter { it.name == name && it.returnType == "V" && it.implementation != null }
            assertTrue(statics.isNotEmpty(), "MobileAds.$name not found\n$diagnostics")
            statics.forEach { assertReturnsEarlyVoid(it, label = "MobileAds.$name(${it.parameterTypes.joinToString()})") }
        }
    }

    private fun Patched.assertModalQueueFiltered() {
        // Disable rating prompts and Hide promo pop-ups: the modal queue's enqueue ((descriptor)Z
        // holding "last_shown_pop_up_timestamp") and its evaluator ((descriptor, ...)Serializable in
        // the same class) start with: if p1 != null && hideModal(p1.name) return false / FALSE.
        // The "Rating Info" predicate itself stays stock.
        val ratingPredicate = modalPredicate(classes, "Rating Info", "ask_review_v3", diagnostics)
        val ratingInsns = ratingPredicate.instructions()
        val askReviewLoad = ratingInsns.indexOfFirst { it.stringRef() == "ask_review_v3" }
        val askReviewCall = (askReviewLoad + 1 until ratingInsns.size).first { ratingInsns[it].methodRef() != null }
        check(ratingInsns.getOrNull(askReviewCall + 2)?.opcode !in setOf(Opcode.CONST_4, Opcode.CONST_16)) {
            "the Rating Info predicate still forces getBoolean(\"ask_review_v3\")"
        }
        val modalBase = classes.single { cls -> cls.methods.any { it.name == "<clinit>" && "Rating Info" in it.strings() } }.superclass!!
        val enqueue = classes.flatMap { it.methods }.single { m ->
            m.returnType == "Z" && m.params() == listOf(modalBase) && "last_shown_pop_up_timestamp" in m.strings()
        }
        val evaluator = byType.getValue(enqueue.definingClass).methods.single {
            it.returnType == "Ljava/io/Serializable;" && it.params().firstOrNull() == modalBase
        }
        for ((method, dropped) in listOf(enqueue to listOf(Opcode.CONST_4, Opcode.RETURN), evaluator to listOf(Opcode.SGET_OBJECT, Opcode.RETURN_OBJECT))) {
            val insns = method.instructions()
            val p1 = method.implementation!!.registerCount - method.parameterTypes.size
            check(
                insns[0].opcode == Opcode.IF_EQZ && (insns[0] as OneRegisterInstruction).registerA == p1 &&
                    insns[1].opcode == Opcode.IGET_OBJECT && insns[2].methodRef()?.let { it.definingClass == SOFASCORE_CONTROLS && it.name == "hideModal" } == true &&
                    insns[3].opcode == Opcode.MOVE_RESULT && insns[4].opcode == Opcode.IF_EQZ &&
                    insns.subList(5, 7).map { it.opcode } == dropped &&
                    insns.branchTarget(0) == 7 && insns.branchTarget(4) == 7
            ) { "modal queue hook in ${method.definingClass}.${method.name} is malformed: ${insns.take(8).map { it.opcode }}" }
        }
    }

    private fun Patched.assertBettingHidden() {
        // Hide betting content. The helpers are R8-renamed; find them by key plus shape, like
        // the fingerprints, and check each shape is unique.
        fun staticWith(returnType: String, params: List<String>, string: (String) -> Boolean): Method {
            val found = classes.flatMap { it.methods }.filter { m ->
                m.isStatic() && m.returnType == returnType && m.params() == params && m.strings().any(string)
            }
            assertTrue(found.size == 1, "expected one static ($params)$returnType, found ${found.size}\n$diagnostics")
            return found.single()
        }
        // Hide betting content is a Heval Controls switch: each site answers its forced value
        // only while it is on.
        val betting = HIDE_BETTING_CONTENT.id
        val forcedBody = { value: Int -> listOf(Opcode.CONST_4, Opcode.RETURN) to value }
        for ((label, site) in listOf(
            "odds decision (PREF_PROVIDER_ODDS_ENABLE)" to staticWith("Z", listOf(CONTEXT, SHARED_PREFERENCES)) { it == "PREF_PROVIDER_ODDS_ENABLE" },
            "promotions setting (PREF_PROMOTIONS_ENABLE)" to staticWith("Z", listOf(CONTEXT)) { it == "PREF_PROMOTIONS_ENABLE" },
        )) {
            val (body, value) = forcedBody(0)
            assertGatedPath(site, betting, label, body, literal = value)
        }
        val (trueBody, trueValue) = forcedBody(1)
        assertGatedPath(staticWith("Z", listOf(CONTEXT)) { it == "ODDS_PROVIDERS_DISABLED" }, betting,
            "odds providers disabled (ODDS_PROVIDERS_DISABLED)", trueBody, literal = trueValue)
        for (getter in listOf("getAdditionalOdds", "getAdditionalOddsComparison", "getRecommendedPrematchOdds")) {
            assertFlagGate(require(EVENT_HEAD_FLAGS).method(getter, emptyList()), betting, "EventHeadFlags.$getter()")
        }
        assertGatedPath(staticWith("Ljava/lang/String;", listOf(CONTEXT)) { it.startsWith(BET365_SIGN_UP_PREFIX) }, betting,
            "Bet365 sign-up link", listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT), literal = 0)
    }

    private fun Patched.assertDeveloperOptionsUnlocked() {
        // Unlock developer options: the About password gate pins the hash-comparison result to true.
        val developerDialog = "Lcom/sofascore/results/settings/developer/DeveloperOptionsFullScreenDialog;"
        fun Instruction.isDeveloperDialog() = opcode == Opcode.NEW_INSTANCE &&
            ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type == developerDialog
        fun Instruction.isHashEquals(): Boolean {
            if (opcode != Opcode.INVOKE_STATIC && opcode != Opcode.INVOKE_STATIC_RANGE) return false
            val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
            return ref.returnType == "Z" &&
                ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Ljava/lang/String;", "Z")
        }
        val gateHandlers = classes.flatMap { it.methods }.filter { method ->
            val insns = method.implementation?.instructions?.toList() ?: return@filter false
            insns.any { it.isDeveloperDialog() } && insns.any { it.isHashEquals() } && insns.any { insn ->
                // The password gate hashes the typed value before comparing the hashes.
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "Ljava/lang/String;" && ref.name == "getBytes"
            }
        }
        check(gateHandlers.size == 1) {
            "developer dialog handlers: ${gateHandlers.map { "${it.definingClass}->${it.name}" }}"
        }
        val handler = gateHandlers.single()
        val handlerInsns = handler.instructions()
        val dialogIndex = handlerInsns.indexOfFirst { it.isDeveloperDialog() }
        val compareIndex = (0 until dialogIndex).last { handlerInsns[it].isHashEquals() }
        val gateRegister = (handlerInsns[compareIndex + 1] as OneRegisterInstruction).registerA
        val gateBranch = (compareIndex + 2..minOf(compareIndex + 4, handlerInsns.lastIndex)).first { index ->
            (handlerInsns[index].opcode == Opcode.IF_EQZ || handlerInsns[index].opcode == Opcode.IF_NEZ) &&
                (handlerInsns[index] as OneRegisterInstruction).registerA == gateRegister
        }
        val pinned = handlerInsns[gateBranch - 1]
        check(
            pinned is NarrowLiteralInstruction && pinned.opcode == Opcode.CONST_16 &&
                pinned.narrowLiteral == 1 && (pinned as OneRegisterInstruction).registerA == gateRegister,
        ) { "${handler.definingClass}->${handler.name}: the password gate is not pinned true" }
        check(handlerInsns[gateBranch].opcode == Opcode.IF_EQZ) { "the password branch changed shape" }
    }

    private fun Patched.assertMatchTabFlags() {
        // Hide AI insights: EventHeadFlags.getAiInsights answers flag && !isEnabled.
        assertFlagGate(require(EVENT_HEAD_FLAGS).method("getAiInsights", emptyList()), HIDE_AI_INSIGHTS.id, "EventHeadFlags.getAiInsights()")

        // Hide match tabs: each tab's EventHeadFlags getter is gated by its own switch.
        for ((getter, feature) in MATCH_TAB_FEATURES) {
            assertFlagGate(require(EVENT_HEAD_FLAGS).method(getter, emptyList()), feature.id, "EventHeadFlags.$getter()")
        }
        check(MATCH_TAB_FEATURES.map { it.second.id }.toSet() == setOf(
            "sofascore.hide_tab_commentary", "sofascore.hide_tab_crowdsourcing", "sofascore.hide_tab_media",
            "sofascore.hide_tab_graphs", "sofascore.hide_tab_standings", "sofascore.hide_tab_cup_tree", "sofascore.hide_tab_matches",
        )) { "match tab feature ids changed: ${MATCH_TAB_FEATURES.map { it.second.id }}" }
    }

    private fun Patched.assertSportsHidden() {
        // Hide sports: every sport_order query result and the home sport pass through the
        // extension right before they are returned: vX = helper(vX); return-object vX.
        check(SPORT_FEATURES.size == 25 && SPORT_FEATURES.all { (slug, f) -> f.id == "sofascore.hide_sport_" + slug.replace('-', '_') }) {
            "sport feature ids changed"
        }
        // The selected-sport setter (2026-11-22), found like SelectSportFingerprint: the final
        // (String, Z)V calling Sports.getEntries and List.contains that stores the String cache the
        // PREF_HOME_SPORT_V2 getter reads. It starts with p1 = visibleSport(p1), then the stock getClass.
        val homeGetter = classes.flatMap { it.methods }.single { m ->
            m.isStatic() && m.returnType == "Ljava/lang/String;" && m.params() == listOf(CONTEXT) && "PREF_HOME_SPORT_V2" in m.strings()
        }
        fun Instruction.stringField() = ((this as? ReferenceInstruction)?.reference as? FieldReference)
            ?.takeIf { it.type == "Ljava/lang/String;" }?.let { "${it.definingClass}->${it.name}" }
        val homeCache = homeGetter.instructions().filter { it.opcode == Opcode.SGET_OBJECT }.mapNotNull { it.stringField() }.distinct().single()
        val setters = classes.flatMap { it.methods }.filter { m ->
            !m.isStatic() && AccessFlags.FINAL.isSet(m.accessFlags) && m.returnType == "V" && m.params() == listOf("Ljava/lang/String;", "Z") &&
                m.instructions().any { it.methodRef()?.let { c -> c.definingClass == "Lcom/sofascore/model/Sports;" && c.name == "getEntries" } == true } &&
                m.instructions().any { it.opcode == Opcode.SPUT_OBJECT && it.stringField() == homeCache }
        }
        check(setters.size == 1) { "expected one selected-sport setter, found ${setters.map { "${it.definingClass}->${it.name}" }}" }
        val setter = setters.single()
        val setterInsns = setter.instructions()
        val slug = setter.implementation!!.registerCount - 2
        check(setterInsns[0].opcode == Opcode.INVOKE_STATIC_RANGE && setterInsns[0].methodRef()?.definingClass == SOFASCORE_CONTROLS &&
            setterInsns[0].methodRef()?.name == "visibleSport" && (setterInsns[0] as RegisterRangeInstruction).startRegister == slug &&
            (setterInsns[0] as RegisterRangeInstruction).registerCount == 1 &&
            setterInsns[1].opcode == Opcode.MOVE_RESULT_OBJECT && (setterInsns[1] as OneRegisterInstruction).registerA == slug &&
            setterInsns[2].methodRef()?.name == "getClass" && (setterInsns[2] as FiveRegisterInstruction).registerC == slug
        ) { "${setter.definingClass}->${setter.name} does not start with p1 = visibleSport(p1); got ${setterInsns.take(3).map { it.opcode }}" }
        check(setterInsns.count { it.methodRef()?.name == "visibleSport" } == 1) { "the selected-sport setter calls visibleSport more than once" }
        // Every other visibleSport site is a return filter (below).

        fun assertReturnFilter(helper: String, expected: Map<String, Int>) {
            val sites = classes.flatMap { it.methods }.filterNot {
                it.definingClass == setter.definingClass && it.name == setter.name && it.params() == setter.params()
            }.flatMap { m ->
                val insns = m.instructions()
                insns.indices.filter { insns[it].methodRef()?.let { c -> c.definingClass == SOFASCORE_CONTROLS && c.name == helper } == true }
                    .map { m to it }
            }
            val byQuery = sites.groupingBy { (m, _) ->
                listOf("SELECT * FROM sport_order ORDER BY sportOrder ASC", "SELECT sportName FROM sport_order ORDER BY sportOrder ASC",
                    "SELECT sportName FROM sport_order WHERE isSelected = 1", "PREF_HOME_SPORT_V2").filter { it in m.strings() }.joinToString()
            }.eachCount()
            check(byQuery == expected) { "$helper is called from $byQuery, expected $expected" }
            for ((m, i) in sites) {
                val insns = m.instructions()
                val register = (insns[i] as RegisterRangeInstruction).startRegister
                check(insns[i].opcode == Opcode.INVOKE_STATIC_RANGE && (insns[i] as RegisterRangeInstruction).registerCount == 1 &&
                    insns[i + 1].opcode == Opcode.MOVE_RESULT_OBJECT && (insns[i + 1] as OneRegisterInstruction).registerA == register &&
                    insns[i + 2].opcode == Opcode.RETURN_OBJECT && (insns[i + 2] as OneRegisterInstruction).registerA == register
                ) { "$helper in ${m.definingClass}.${m.name} is not vX = $helper(vX); return vX" }
            }
        }
        // 26.11.09: the rows and the selected-sport case share one lambda class; the names query
        // sits alone in another, loaded once above a switch and prepared by two of its cases.
        val rowsAndSelected = "SELECT * FROM sport_order ORDER BY sportOrder ASC, SELECT sportName FROM sport_order WHERE isSelected = 1"
        // 26.11.16: the rows query is also held alone by a second lambda class (rowsOnly); 26.11.23 merged that
        // class with the names lambdas (rows + names, y2m: the names SQL loaded at the top, a column-name load
        // into the same register in another case).
        // 26.12.07 split them again: the rows query alone in one lambda class (jem), the names query alone
        // in another (qzl, loaded once above its switch). 26.12.14 merged them again (dam): the names SQL at the
        // top for two cases, the rows SQL in a case of its own.
        val rowsAndNames = "SELECT * FROM sport_order ORDER BY sportOrder ASC, SELECT sportName FROM sport_order ORDER BY sportOrder ASC"
        assertReturnFilter("filterSportOrders", mapOf(rowsAndSelected to 1, rowsAndNames to 1))
        assertReturnFilter("filterSportNames", mapOf(rowsAndNames to 2))
        // One selected-sport case in 26.11.16 (two before: rows+selected and names+selected); two again in 26.11.23
        // (two cases of the one lambda class prepare the selected SQL, kept in v0), and the three returns of the
        // PREF_HOME_SPORT_V2 getter.
        assertReturnFilter("visibleSport", mapOf(rowsAndSelected to 2, "PREF_HOME_SPORT_V2" to 3))
    }

    private fun Patched.assertPromoSectionsHidden() {
        // Hide promo sections: Remote Config getBoolean (the instance (String)Z reading the value
        // handler's Patterns; the handler is found by its TRUE regex) asks hidePromoSection(key)
        // first and answers false for a hidden section.
        val configHandler = classes.single { cls ->
            cls.methods.any { it.name == "<clinit>" && "^(1|true|t|yes|y|on)$" in it.strings() }
        }.type
        val getBoolean = classes.flatMap { it.methods }.single { m ->
            !m.isStatic() && m.returnType == "Z" && m.params() == listOf("Ljava/lang/String;") &&
                m.instructions().any { (it as? ReferenceInstruction)?.reference.let { r -> r is FieldReference && r.definingClass == configHandler } }
        }
        val configInsns = getBoolean.instructions()
        val p1 = getBoolean.implementation!!.registerCount - 1
        check(
            configInsns[0].opcode == Opcode.INVOKE_STATIC_RANGE && configInsns[0].methodRef()?.name == "hidePromoSection" &&
                configInsns[0].methodRef()?.definingClass == SOFASCORE_CONTROLS && (configInsns[0] as RegisterRangeInstruction).startRegister == p1 &&
                configInsns.subList(1, 5).map { it.opcode } == listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_4, Opcode.RETURN) &&
                (configInsns[3] as NarrowLiteralInstruction).narrowLiteral == 0 && configInsns.branchTarget(2) == 5
        ) { "Remote Config getBoolean is not gated: ${configInsns.take(6).map { it.opcode }}" }
    }

    private fun Patched.assertHiddenTabsNotOpened() {
        // The shared navigateToTab guard: right after the cast to the match page tab enum (found
        // like the patch, by its <clinit> names), isEventTabHidden(tab) returns Boolean.FALSE.
        val tabEnum = classes.single { cls ->
            cls.superclass == "Ljava/lang/Enum;" && cls.methods.any { m ->
                m.name == "<clinit>" && m.strings().containsAll(listOf("DETAILS", "AI_INSIGHTS", "COMMENTARY", "CUP_TREE"))
            }
        }.type
        val guards = classes.flatMap { it.methods }.filter { m -> m.instructions().any { it.methodRef()?.name == "isEventTabHidden" } }
        check(guards.size == 1) { "expected one navigateToTab guard, found ${guards.map { it.definingClass }}" }
        val guardInsns = guards.single().instructions()
        val guard = guardInsns.indexOfFirst { it.methodRef()?.name == "isEventTabHidden" }
        val cast = guardInsns[guard - 1]
        check(
            cast.opcode == Opcode.CHECK_CAST && ((cast as ReferenceInstruction).reference as TypeReference).type == tabEnum &&
                (guardInsns[guard] as RegisterRangeInstruction).startRegister == (cast as OneRegisterInstruction).registerA &&
                guardInsns[guard].methodRef()?.definingClass == SOFASCORE_CONTROLS &&
                guardInsns[guard + 1].opcode == Opcode.MOVE_RESULT && guardInsns[guard + 2].opcode == Opcode.IF_EQZ &&
                (guardInsns[guard + 3] as? ReferenceInstruction)?.reference.let { it is FieldReference && it.name == "FALSE" } &&
                guardInsns[guard + 4].opcode == Opcode.RETURN_OBJECT
        ) { "the navigateToTab guard is malformed: ${guardInsns.subList(guard - 1, guard + 5).map { it.opcode }}" }
    }

    private fun Patched.assertGamblingWarningHidden(stockClasses: List<ClassDef>) {
        // Hide gambling warning pop-up (2026-11-26, issue #189): the Spanish responsible-gambling
        // dialog's show method is found like the fingerprint (static void(Context) holding both strings),
        // starts with the gate and returns void while the switch is on; the stock code is untouched after it.
        fun gamblingShow(from: List<ClassDef>) = from.flatMap { it.methods }.filter { m ->
            m.isStatic() && m.returnType == "V" && m.params() == listOf(CONTEXT) &&
                "SpainGamblingMessageDialog" in m.strings() && "SPAIN_GAMBLING_MESSAGE_INDEX" in m.strings()
        }
        val gamblingShows = gamblingShow(classes)
        assertTrue(gamblingShows.size == 1, "expected one Spain gambling dialog show method, found ${gamblingShows.size}")
        val gamblingShow = gamblingShows.single()
        assertGatedPath(gamblingShow, HIDE_GAMBLING_WARNING.id, "Spain gambling dialog show method", listOf(Opcode.RETURN_VOID))
        val stockGamblingShow = gamblingShow(stockClasses).single {
            it.definingClass == gamblingShow.definingClass && it.name == gamblingShow.name
        }
        assertTrue(
            stockGamblingShow.instructions().none { it.stringRef() == HIDE_GAMBLING_WARNING.id },
            "the stock show method already has the gate",
        )
        assertTrue(
            gamblingShow.instructions().drop(5).map { it.opcode }.filter { it != Opcode.NOP } ==
                stockGamblingShow.instructions().map { it.opcode }.filter { it != Opcode.NOP },
            "the Spain gambling dialog show method changed after the gate",
        )
    }

    /** Patches [names] into a work directory of its own and returns the patched APK and that directory. */
    private fun patchInto(
        stockApk: File, allPatches: Set<Patch>, dirName: String, names: Set<String>,
        options: Map<String, Map<String, Any?>> = emptyMap(),
    ): Pair<File, File> {
        val dir = File(workDir, dirName).also { it.mkdirs() }
        var kept: File? = null
        applyPatches(
            apk = stockApk, workDir = dir, pkg = PKG, version = "26.12.14",
            // A bytecode patch rides along: the harness needs a patched dex to emit the APK.
            patchNames = names + "Disable ads", allPatches = allPatches,
            onPatchedApk = { kept = File(dir, "kept.apk").also { copy -> it.copyTo(copy, overwrite = true) } },
            options = options,
        )
        return (kept ?: error("onPatchedApk was not called")) to dir
    }

    private fun assertMaterialYouBackgrounds(stockApk: File, allPatches: Set<Patch>) {
        fun eq(expected: Any?, actual: Any?, message: String) = org.junit.jupiter.api.Assertions.assertEquals(expected, actual, message)
        val stock = resourceEntries(stockApk)
        val name = "Material You backgrounds"
        val accentNames = ACCENT_TOKENS.map { it.name }.toSet()

        // 0. Both "Dark style" values (2026-12-05): "Black page" keeps the page and surface_2 stock, "Tinted page"
        // (the default) maps the page to neutral1_900, cards and pills to neutral2_800, sheets to neutral2_700 and
        // the toolbar to neutral1_900.
        for (style in listOf(DARK_STYLE_BLACK, DARK_STYLE_TINTED)) {
            val night = nightSurfaces(style)
            val (styleApk, styleDir) = patchInto(stockApk, allPatches, "backgrounds-${style.replace(' ', '-')}", setOf(name),
                mapOf(name to mapOf("darkStyle" to style)))
            val styled = resourceEntries(styleApk)
            fun value(entries: Map<String, ResEntry>, token: String) = entries.values.single { it.type == "color" && it.name == token }.values
            eq((DAY_SURFACES + night).map { it.name }.toSet(),
                stock.filter { (id, e) -> styled[id]?.values != e.values }.values.filter { it.type == "color" }.map { it.name }.toSet(), "colors that changed ($style)")
            for (token in night) {
                val v = value(styled, token.name)["night-v31"] ?: error("${token.name} has no night-v31 entry ($style): ${value(styled, token.name)}")
                if (token.needsStateList) {
                    check("res/color-night-v31/${token.name}.xml" in v) { "${token.name} night-v31 is not its colour state list ($style): $v" }
                    val text = styleDir.walkTopDown().single { it.invariantSeparatorsPath.endsWith("/res/color-night-v31/${token.name}.xml") }.readText()
                    check("@android:color/system_neutral${token.palette}_${token.step}" in text) { "${token.name} ($style): wrong colour in $text" }
                } else check(v.startsWith("@0x0106")) { "${token.name} night-v31 is not a framework reference ($style): $v" }
                for ((config, stockValue) in value(stock, token.name)) eq(stockValue, value(styled, token.name)[config], "${token.name} $config stays stock ($style)")
            }
            // The marker the AMOLED black patch looks for exists in both styles.
            check(styleDir.walkTopDown().any { it.invariantSeparatorsPath.endsWith("/res/color-night-v31/surface_P.xml") }) { "AMOLED marker missing ($style)" }
            // The two untouched night tokens have no night-v31 entry.
            for (kept in nightKept(style).keys) eq(null, value(styled, kept)["night-v31"], "$kept has no night-v31 entry ($style)")
            // The widget follows the dark style: accent2 in "Tinted page", the neutral ladder in "Black page".
            val widgetNight = styleDir.walkTopDown().singleOrNull {
                it.invariantSeparatorsPath.endsWith("/res/values-night-v31/colors.xml")
            }?.readText() ?: error("values-night-v31/colors.xml was not written ($style)")
            val (widgetBackground, widgetHeader, widgetDate) = if (style == DARK_STYLE_TINTED) {
                Triple("system_accent2_800", "system_accent2_800", "system_accent2_700")
            } else {
                Triple("system_neutral1_900", "system_neutral1_800", "system_neutral1_700")
            }
            check("<color name=\"$WIDGET_BACKGROUND\">@android:color/$widgetBackground</color>" in widgetNight) {
                "$WIDGET_BACKGROUND is not $widgetBackground ($style): $widgetNight"
            }
            check("<color name=\"$WIDGET_HEADER_BACKGROUND\">@android:color/$widgetHeader</color>" in widgetNight) {
                "$WIDGET_HEADER_BACKGROUND is not $widgetHeader ($style): $widgetNight"
            }
            check("<color name=\"$WIDGET_HEADER_FOREGROUND\">@android:color/system_neutral1_10</color>" in widgetNight) {
                "$WIDGET_HEADER_FOREGROUND is not the on-primary white ($style): $widgetNight"
            }
            val widgetDateXml = styleDir.walkTopDown().singleOrNull {
                it.invariantSeparatorsPath.endsWith("/res/drawable-night-v31/widget_date_background.xml")
            }?.readText() ?: error("widget date drawable was not written ($style)")
            check("@android:color/$widgetDate" in widgetDateXml) { "widget date is not $widgetDate ($style): $widgetDateXml" }
            val stockWidget = styleDir.walkTopDown().singleOrNull {
                it.invariantSeparatorsPath.endsWith("/res/values/colors.xml")
            }?.readText() ?: error("values/colors.xml was not decoded ($style)")
            check("<color name=\"$WIDGET_BACKGROUND\">@color/surface_1</color>" in stockWidget) {
                "$WIDGET_BACKGROUND stock value missing ($style): $stockWidget"
            }
            check("<color name=\"$WIDGET_HEADER_BACKGROUND\">@color/primary_default</color>" in stockWidget) {
                "$WIDGET_HEADER_BACKGROUND stock value missing ($style): $stockWidget"
            }
            check("<color name=\"$WIDGET_HEADER_FOREGROUND\">@color/surface_1</color>" in stockWidget) {
                "$WIDGET_HEADER_FOREGROUND stock value missing ($style): $stockWidget"
            }
            val stockNight = styleDir.walkTopDown().singleOrNull {
                it.invariantSeparatorsPath.endsWith("/res/values-night/colors.xml")
            }?.readText() ?: error("values-night/colors.xml was not decoded ($style)")
            check("<color name=\"$WIDGET_HEADER_FOREGROUND\">@color/surface_1</color>" in stockNight) {
                "$WIDGET_HEADER_FOREGROUND below-v31 night is not surface_1 ($style): $stockNight"
            }
            val headerButton = styleDir.walkTopDown().singleOrNull {
                it.invariantSeparatorsPath.endsWith("/res/drawable-night-v31/widget_header_button.xml")
            }?.readText() ?: error("widget header button drawable was not written ($style)")
            check("#33000000" in headerButton) { "widget header button is not the dark v31 chip ($style): $headerButton" }
            if (style == DARK_STYLE_TINTED) {
                // The Letterboxd-like mapping, token by token: page and toolbar neutral1_900, cards/pills neutral2_800,
                // sheets neutral2_700.
                eq(listOf("surface_0" to "system_neutral1_900", "surface_1" to "system_neutral2_800", "surface_P" to "system_neutral2_700", "primary_variant" to "system_neutral1_900"),
                    night.map { it.name to "system_neutral${it.palette}_${it.step}" }, "tinted night mapping")
            }
        }
        val surfaceNames = (DAY_SURFACES + NIGHT_SURFACES_TINTED).map { it.name }.toSet()

        // 1. Alone (default style "Tinted page"): exactly the surface tokens change; every stock configuration keeps its stock value and the
        // new v31 / night-v31 entries are added. The string table is identical (rule 12).
        val (aloneApk, aloneDir) = patchInto(stockApk, allPatches, "backgrounds", setOf(name))
        val alone = resourceEntries(aloneApk)
        eq(surfaceNames, stock.filter { (id, e) -> alone[id]?.values != e.values }.values.filter { it.type == "color" }.map { it.name }.toSet(), "colors that changed (Material You backgrounds)")
        check(stock.filter { (id, e) -> e.type == "string" && alone[id]?.values != e.values }.isEmpty()) { "string values changed (Material You backgrounds)" }
        val added = (alone.keys - stock.keys).map { alone.getValue(it).name }.toSet()
        val removed = (stock.keys - alone.keys).map { stock.getValue(it).name }.toSet()
        check(added == setOf(WIDGET_BACKGROUND, WIDGET_HEADER_BACKGROUND, WIDGET_HEADER_FOREGROUND)) { "added colors: $added" }
        check(removed.isEmpty()) { "removed resource ids: $removed" }
        fun colour(entries: Map<String, ResEntry>, token: String) = entries.values.single { it.type == "color" && it.name == token }.values
        for (token in DAY_SURFACES) {
            for ((config, value) in colour(stock, token.name)) eq(value, colour(alone, token.name)[config], "${token.name} $config stays stock")
            val v31 = colour(alone, token.name)["v31"] ?: error("${token.name} has no v31 entry: ${colour(alone, token.name)}")
            if (token.needsStateList) check("res/color-v31/${token.name}.xml" in v31) { "${token.name} v31 is not its colour state list: $v31" }
            else check(v31.startsWith("@0x0106")) { "${token.name} v31 is not a framework reference: $v31" }
        }
        for (token in NIGHT_SURFACES_TINTED) {
            for ((config, value) in colour(stock, token.name)) eq(value, colour(alone, token.name)[config], "${token.name} $config stays stock")
            val v31 = colour(alone, token.name)["night-v31"] ?: error("${token.name} has no night-v31 entry: ${colour(alone, token.name)}")
            if (token.needsStateList) check("res/color-night-v31/${token.name}.xml" in v31) { "${token.name} night-v31 is not its colour state list: $v31" }
            else check(v31.startsWith("@0x0106")) { "${token.name} night-v31 is not a framework reference: $v31" }
        }
        // The kept night value (scrim) and every day config of the night-only token are untouched.
        eq(null, colour(alone, "surface_2")["night-v31"], "surface_2 has no night-v31 entry")
        eq(null, colour(alone, "primary_variant")["v31"], "primary_variant has no day v31 entry (Accent colours owns it)")
        // The generated colour state lists carry the L* (decoded copies under the work directory).
        fun decoded(relative: String) = aloneDir.walkTopDown().singleOrNull { it.invariantSeparatorsPath.endsWith("/res/$relative") }?.readText()
            ?: error("res/$relative was not written under $aloneDir")
        for (token in (DAY_SURFACES + NIGHT_SURFACES_TINTED).filter { it.needsStateList }) {
            val text = decoded("color${if (token.night) "-night" else ""}-v31/${token.name}.xml")
            if (token.lStar != null) check("android:lStar=\"%.1f\"".format(java.util.Locale.ROOT, token.lStar) in text) { "${token.name}: no lStar in $text" }
            check("@android:color/system_neutral${token.palette}_${token.step}" in text) { "${token.name}: wrong colour in $text" }
        }
        check("android:alpha=\"0.502\"" in decoded("color-v31/surface_2.xml")) { "surface_2 lost its alpha" }

        // The widget layout points at the two new colours; the date drawable only has a night-v31 variant.
        val widgetLayout = decoded("layout/widget_favorites.xml")
        check("@color/$WIDGET_BACKGROUND" in widgetLayout) { "widget body background missing: $widgetLayout" }
        check("@color/$WIDGET_HEADER_BACKGROUND" in widgetLayout) { "widget header background missing: $widgetLayout" }
        check("@color/$WIDGET_HEADER_FOREGROUND" in widgetLayout) { "widget header actions do not use the qualified foreground: $widgetLayout" }
        check("@color/surface_1" !in widgetLayout) { "widget header actions still use surface_1: $widgetLayout" }
        val widgetDate = decoded("drawable-night-v31/widget_date_background.xml")
        check("@android:color/system_accent2_700" in widgetDate) { "widget date is not accent2_700: $widgetDate" }

        // The provider's body/header setBackgroundColor calls are gone; the widget_stale badge keeps its own.
        // Resource ids move between releases; resolve them by name from the stock table.
        fun resId(type: String, name: String) = stock.entries.single {
            it.value.type == type && it.value.name == name
        }.key.removePrefix("0x").toLong(16).toInt()
        val widgetProvider = originalClasses(aloneApk).flatMap { it.methods }.singleOrNull { method ->
            method.returnType == "Landroid/widget/RemoteViews;" &&
                method.instructions().any { (it as? NarrowLiteralInstruction)?.narrowLiteral == resId("layout", "widget_favorites") }
        } ?: error("widget_favorites provider not found in the patched dex")
        fun Method.setIntCallViews(methodName: String): List<Int?> {
            val insns = instructions()
            return insns.withIndex().mapNotNull { (index, insn) ->
                val call = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
                if (insn.opcode != Opcode.INVOKE_VIRTUAL || call.definingClass != "Landroid/widget/RemoteViews;" ||
                    call.name != "setInt" ||
                    call.parameterTypes.map(CharSequence::toString) != listOf("I", "Ljava/lang/String;", "I")
                ) return@mapNotNull null
                val registers = insn as FiveRegisterInstruction
                val name = (index - 1 downTo maxOf(0, index - 12)).firstNotNullOfOrNull { i ->
                    val previous = insns[i]
                    if (previous.opcode == Opcode.CONST_STRING && (previous as OneRegisterInstruction).registerA == registers.registerE) {
                        ((previous as ReferenceInstruction).reference as? StringReference)?.string
                    } else null
                }
                if (name != methodName) return@mapNotNull null
                (index - 1 downTo maxOf(0, index - 24)).firstNotNullOfOrNull { i ->
                    val previous = insns[i]
                    val literal = (previous as? NarrowLiteralInstruction)?.narrowLiteral
                    if (literal != null && (previous as OneRegisterInstruction).registerA == registers.registerD) literal
                    else null
                }
            }
        }
        fun Method.colorStateListCallViews(methodName: String): List<Int?> {
            val insns = instructions()
            return insns.withIndex().mapNotNull { (index, insn) ->
                val call = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
                if (insn.opcode != Opcode.INVOKE_VIRTUAL || call.definingClass != "Landroid/widget/RemoteViews;" ||
                    call.name != "setColorStateList" ||
                    call.parameterTypes.map(CharSequence::toString) !=
                    listOf("I", "Ljava/lang/String;", "Landroid/content/res/ColorStateList;")
                ) return@mapNotNull null
                val registers = insn as FiveRegisterInstruction
                val name = (index - 1 downTo maxOf(0, index - 12)).firstNotNullOfOrNull { i ->
                    val previous = insns[i]
                    if (previous.opcode == Opcode.CONST_STRING && (previous as OneRegisterInstruction).registerA == registers.registerE) {
                        ((previous as ReferenceInstruction).reference as? StringReference)?.string
                    } else null
                }
                if (name != methodName) return@mapNotNull null
                (index - 1 downTo maxOf(0, index - 24)).firstNotNullOfOrNull { i ->
                    val previous = insns[i]
                    val literal = (previous as? NarrowLiteralInstruction)?.narrowLiteral
                    if (literal != null && (previous as OneRegisterInstruction).registerA == registers.registerD) literal
                    else null
                }
            }
        }
        // id/widget_stale keeps its background call; the body/header calls are the ones removed.
        val staleId = resId("id", "widget_stale")
        val remainingBackgrounds = widgetProvider.setIntCallViews("setBackgroundColor")
        check(remainingBackgrounds == listOf(staleId)) {
            "expected only the widget_stale background call ($staleId), got $remainingBackgrounds"
        }
        val surface1 = resId("color", "surface_1")
        check(widgetProvider.instructions().any { (it as? NarrowLiteralInstruction)?.narrowLiteral == surface1 }) {
            "the widget provider lost the stock surface_1 used by the stale text"
        }
        val filterViews = widgetProvider.setIntCallViews("setColorFilter")
        check(filterViews.size == 2) { "expected only the two logo setColorFilter calls, found $filterViews" }
        check(widgetProvider.colorStateListCallViews("setIndeterminateTintList").isEmpty()) {
            "the progress setIndeterminateTintList call is still present"
        }

        // 2. With "Accent colours" (Material You): both apply, the token sets are disjoint except primary_variant,
        // which Accent owns by day (v31) and this patch by night (night-v31), and every entry of both is there.
        val (bothApk, _) = patchInto(stockApk, allPatches, "backgrounds-accent", setOf(name, "Accent colours"),
            mapOf("Accent colours" to mapOf("scheme" to SCHEME_MATERIAL_YOU)))
        val both = resourceEntries(bothApk)
        eq(surfaceNames + accentNames, stock.filter { (id, e) -> both[id]?.values != e.values }.values.filter { it.type == "color" }.map { it.name }.toSet(), "colors that changed (backgrounds + Accent colours)")
        check(stock.filter { (id, e) -> e.type == "string" && both[id]?.values != e.values }.isEmpty()) { "string values changed (backgrounds + Accent colours)" }
        for (token in DAY_SURFACES) eq(colour(alone, token.name)["v31"], colour(both, token.name)["v31"], "${token.name} v31 with Accent colours")
        for (token in NIGHT_SURFACES_TINTED) eq(colour(alone, token.name)["night-v31"], colour(both, token.name)["night-v31"], "${token.name} night-v31 with Accent colours")
        check(colour(both, "primary_variant")["v31"] != null && colour(both, "primary_variant")["night-v31"] != null) {
            "primary_variant lost an entry: ${colour(both, "primary_variant")}"
        }
        check(colour(both, "primary_default")["v31"] != null && colour(both, "primary_default")["night-v31"] != null) { "primary_default lost an entry" }
        for (token in listOf(WIDGET_BACKGROUND, WIDGET_HEADER_BACKGROUND, WIDGET_HEADER_FOREGROUND)) {
            eq(colour(alone, token)["night-v31"], colour(both, token)["night-v31"], "$token night-v31 with Accent colours")
        }

        // 3. With AMOLED black: refused with the clear message (whichever of the two runs first; the other side's
        // check is covered by MaterialYouBackgroundsTest and the marker file).
        val failure = org.junit.jupiter.api.Assertions.assertThrows(Throwable::class.java) {
            patchInto(stockApk, allPatches, "backgrounds-amoled", setOf(name, "AMOLED black", "Patch settings"))
        }
        val causes = generateSequence<Throwable>(failure) { it.cause }.joinToString(" <- ") { it.message.orEmpty() }
        check(BACKGROUNDS_AMOLED_CONFLICT in causes) { "AMOLED black + $name did not fail with the conflict message: $causes" }
    }

    private class ResEntry(val type: String, val name: String, val values: Map<String, String>)

    private fun aapt2(): File {
        val sdk = listOfNotNull(System.getenv("ANDROID_HOME"), System.getenv("ANDROID_SDK_ROOT")).map(::File)
        val exe = if (System.getProperty("os.name").startsWith("Windows")) "aapt2.exe" else "aapt2"
        return sdk.flatMap { it.resolve("build-tools").listFiles().orEmpty().sortedByDescending { d -> d.name } }
            .map { it.resolve(exe) }.firstOrNull { it.exists() } ?: error("aapt2 not found under ANDROID_HOME/build-tools")
    }

    /** `aapt2 dump resources`: the color and string entries by resource id, each with its value per configuration. */
    private fun resourceEntries(apk: File): Map<String, ResEntry> =
        if (apk.name == "base.apk") stockEntries ?: readResourceEntries(apk).also { stockEntries = it } else readResourceEntries(apk)

    // The stock app's, which several checks compare with.
    private var stockEntries: Map<String, ResEntry>? = null

    private fun readResourceEntries(apk: File): Map<String, ResEntry> {
        val proc = ProcessBuilder(aapt2().path, "dump", "resources", apk.path).redirectErrorStream(true).start()
        val lines = proc.inputStream.bufferedReader().readLines()
        proc.waitFor()
        val result = HashMap<String, ResEntry>()
        var id: String? = null
        var type = ""
        var name = ""
        var values = LinkedHashMap<String, String>()
        fun flush() { if (id != null && (type == "color" || type == "string" || type == "id" || type == "layout")) result[id!!] = ResEntry(type, name, values) }
        val header = Regex("""^\s*resource (0x[0-9a-f]+) (\w+)/(\S+)""")
        val value = Regex("""^\s+\(([^)]*)\) (.*)$""")
        for (line in lines) {
            val h = header.find(line)
            if (h != null) {
                flush()
                id = h.groupValues[1]; type = h.groupValues[2]; name = h.groupValues[3]; values = LinkedHashMap()
            } else if (id != null) {
                value.find(line)?.let { values[it.groupValues[1]] = it.groupValues[2].trim() }
            }
        }
        flush()
        return result
    }

    private fun assertAccentColours(stockApk: File, chelseaApk: File, allPatches: Set<Patch>) {
        fun eq(expected: Any?, actual: Any?, message: String) = org.junit.jupiter.api.Assertions.assertEquals(expected, actual, message)
        val stock = resourceEntries(stockApk)
        val chelsea = resourceEntries(chelseaApk)
        check(stock.size > 1000) { "only ${stock.size} color/string entries read from the stock APK" }
        val accentNames = app.template.patches.sofascore.misc.theme.ACCENT_TOKENS.map { it.name }.toSet()

        // Club scheme (Chelsea): only the accent tokens (and the two AMOLED black surfaces) differ; every string is identical.
        // Entries are compared by resource id, so a name a resource patch changed on Windows (case duplicates become
        // id_0x...) does not count as a difference.
        val changed = stock.filter { (id, entry) -> chelsea[id]?.values != entry.values }.values.filter { it.type == "color" }
        eq(accentNames + setOf("surface_1", "surface_P"), changed.map { it.name }.toSet(), "colors that changed (Chelsea + AMOLED black)")
        val stringDiffs = stock.filter { (id, e) -> e.type == "string" && chelsea[id]?.values != e.values }
        check(stringDiffs.isEmpty()) { "string values changed: ${stringDiffs.values.map { it.name }.take(10)}" }
        check(chelsea.keys == stock.keys) { "resource ids differ: ${(chelsea.keys - stock.keys).take(5)} / ${(stock.keys - chelsea.keys).take(5)}" }

        val chelseaAccent = CLUB_COLOURS.single { it.name == "Chelsea" }.accent()
        for (token in ACCENT_TOKENS) {
            val entry = chelsea.values.single { it.type == "color" && it.name == token.name }
            eq(argb(token.dayAlpha, if (token.variant) chelseaAccent.dayVariant else chelseaAccent.day), entry.values[""], "${token.name} day")
            // aapt2 prints every colour as #aarrggbb.
            // primary_variant keeps its stock night value (a grey surface colour, not an accent).
            val stockNight = stock.values.single { it.type == "color" && it.name == token.name }.values["night"]
            eq(if (token.variant) stockNight else token.nightAlpha?.let { argb(it, chelseaAccent.night) }, entry.values["night"], "${token.name} night")
        }
        // Literal expectations (computed outside this code base), not taken from accent(): Chelsea.
        fun chelseaColor(name: String) = chelsea.values.single { it.type == "color" && it.name == name }.values
        eq("#ff034694", chelseaColor("primary_default")[""], "Chelsea primary_default day")
        eq("#ff3a93fb", chelseaColor("primary_default")["night"], "Chelsea primary_default night")
        eq("#26034694", chelseaColor("primary_highlight")[""], "Chelsea primary_highlight day")
        eq("#403a93fb", chelseaColor("primary_highlight")["night"], "Chelsea primary_highlight night")
        eq("#ff023876", chelseaColor("primary_variant")[""], "Chelsea primary_variant day")
        // Meaning colours and surfaces are untouched (AMOLED owns surface_1 and surface_P).
        for (name in listOf("home_primary", "away_primary", "away_primary_10", "surface_0", "surface_T", "secondary_default")) {
            val id = stock.entries.single { it.value.type == "color" && it.value.name == name }.key
            eq(stock.getValue(id).values, chelsea.getValue(id).values, name)
        }

        // Material You: a second run with only this patch.
        val myDir = File(workDir, "material-you").also { it.mkdirs() }
        var myApk: File? = null
        applyPatches(
            apk = stockApk,
            workDir = myDir,
            pkg = PKG,
            version = "26.12.14",
            // A bytecode patch rides along: the harness needs a patched dex to emit the APK.
            patchNames = setOf("Accent colours", "Disable ads"),
            allPatches = allPatches,
            onPatchedApk = { myApk = File(myDir, "kept-my.apk").also { copy -> it.copyTo(copy, overwrite = true) } },
            options = mapOf("Accent colours" to mapOf("scheme" to "Material You (Android 12+)")),
        )
        val my = resourceEntries(myApk ?: error("onPatchedApk was not called"))
        val myChanged = stock.filter { (id, e) -> my[id]?.values != e.values }.values.filter { it.type == "color" }
        eq(accentNames, myChanged.map { it.name }.toSet(), "colors that changed (Material You)")
        check(stock.filter { (id, e) -> e.type == "string" && my[id]?.values != e.values }.isEmpty()) { "string values changed (Material You)" }
        for (token in app.template.patches.sofascore.misc.theme.ACCENT_TOKENS) {
            val before = stock.values.single { it.type == "color" && it.name == token.name }
            val after = my.values.single { it.type == "color" && it.name == token.name }
            // Every stock configuration keeps its stock value; Android 12 and newer get their own entries.
            for ((config, value) in before.values) eq(value, after.values[config], "${token.name} $config stays stock")
            check(after.values.keys.any { it.contains("v31") }) { "${token.name} has no v31 entry: ${after.values}" }
            if (token.nightStock != null) check("night-v31" in after.values) { "${token.name} has no night-v31 entry: ${after.values}" }
        }
        // The opaque tokens point at the system accent; the alpha tokens are colour state lists.
        // aapt2 prints the framework ids: android.R.color.system_accent1_400 = 0x0106003d, _600 = 0x0106003f, _700 = 0x01060040.
        fun color(name: String) = my.values.single { it.type == "color" && it.name == name }.values
        eq("@0x0106003f", color("primary_default")["v31"], "primary_default v31")
        eq("@0x0106003d", color("primary_default")["night-v31"], "primary_default night-v31 (tone 400, not 200: label contrast)")
        eq("@0x01060040", color("primary_variant")["v31"], "primary_variant v31")
        eq(null, color("primary_variant")["night-v31"], "primary_variant has no night-v31 entry (its night value is a grey surface)")
        check(my.values.single { it.name == "primary_default_10" }.values["v31"]!!.contains("res/color-v31/primary_default_10.xml"))
        // Surfaces and meaning colours: identical to stock.
        for (name in listOf("home_primary", "away_primary", "surface_0", "surface_1", "surface_P", "surface_T")) {
            val id = stock.entries.single { it.value.type == "color" && it.value.name == name }.key
            eq(stock.getValue(id).values, my.getValue(id).values, "$name (Material You)")
        }
    }

    /** The Sofascore idea batch (2026-11-29), found the way the patches find their sites. */
    private fun assertPromoAlertsTvPredictionsAndTips(classes: List<ClassDef>, byType: Map<String, ClassDef>) {
        fun cls(type: String): ClassDef = byType[type] ?: error("$type not found in emitted dexes")

        // Block promo alerts: the local Pro offer reminder returns at once (the push gate is in assertSpoilerFree).
        assertGatedPath(
            cls("Lcom/sofascore/results/event/aiInsights/EventAiInsightsAlarmReceiver;").methodsNamed("onReceive").single(),
            BLOCK_PROMO_ALERTS.id, "EventAiInsightsAlarmReceiver.onReceive", listOf(Opcode.RETURN_VOID),
        )

        // Hide predictions and challenges: the weekly reminder returns, the worker's check answers false.
        assertGatedPath(
            cls("Lcom/sofascore/results/weeklyChallenge/WeeklyAlarmReceiver;").methodsNamed("onReceive").single(),
            HIDE_PREDICTIONS.id, "WeeklyAlarmReceiver.onReceive", listOf(Opcode.RETURN_VOID),
        )
        val worker = cls("Lcom/sofascore/results/service/WeeklyChallengeWorker;").methods.single {
            it.returnType == "Z" && it.parameterTypes.isEmpty() && "weekly_challenge" in it.strings()
        }
        assertGatedPath(worker, HIDE_PREDICTIONS.id, "WeeklyChallengeWorker check", listOf(Opcode.CONST_4, Opcode.RETURN), literal = 0)

        // The module enums hold every name the extension drops, and the extension carries the same names.
        fun enumOf(anchor: String): ClassDef = classes.filter { c ->
            c.superclass == "Ljava/lang/Enum;" && c.methods.any { it.name == "<clinit>" && anchor in it.strings() }
        }.single()
        val moduleEnum = enumOf("TV_CHANNELS")
        val moduleStrings = moduleEnum.methods.single { it.name == "<clinit>" }.strings().toSet()
        val moduleNames = DETAIL_MODULE_HIDDEN_NAMES + DETAIL_MODULE_SPOILER_NAMES
        check(moduleStrings.containsAll(moduleNames)) { "the Details module enum lacks ${moduleNames - moduleStrings}" }
        val extensionStrings = cls(DETAIL_MODULES).methods.flatMap { it.strings() }.toSet()
        check(extensionStrings.containsAll(moduleNames)) { "DetailModules lacks ${moduleNames - extensionStrings}" }
        val quickEnum = enumOf("PICKEM")
        check(quickEnum.methods.single { it.name == "<clinit>" }.strings().containsAll(QUICK_LINK_NAMES)) { "the quick link enum lacks $QUICK_LINK_NAMES" }
        check(extensionStrings.containsAll(listOf("TV_SCHEDULE", "PICKEM"))) { "DetailModules lacks the quick link names" }

        // The module adder (the fragment's (List, Z)V): the module list goes through filterModules first.
        val adder = cls("Lcom/sofascore/results/event/details/EventDetailsFragment;").methods.single {
            it.name != "<init>" && !it.isStatic() && it.returnType == "V" && it.params() == listOf("Ljava/util/List;", "Z")
        }
        val adderInsns = adder.instructions()
        val adderP0 = adder.implementation!!.registerCount - 3
        check(
            adderInsns[0].opcode == Opcode.INVOKE_STATIC_RANGE && adderInsns[0].methodRef()?.definingClass == DETAIL_MODULES &&
                adderInsns[0].methodRef()?.name == "filterModules" && (adderInsns[0] as RegisterRangeInstruction).let { it.startRegister == adderP0 && it.registerCount == 2 } &&
                adderInsns[1].opcode == Opcode.MOVE_RESULT_OBJECT && (adderInsns[1] as OneRegisterInstruction).registerA == adderP0 + 1 &&
                adderInsns[2].opcode == Opcode.CHECK_CAST
        ) { "the Details module adder does not start with filterModules(this, list): ${adderInsns.take(3).map { it.opcode }}" }
        check(adderInsns.any { it.opcode == Opcode.CHECK_CAST && ((it as ReferenceInstruction).reference as TypeReference).type == moduleEnum.type }) {
            "the Details module adder never casts to the module enum"
        }

        // The quick link builder: filterQuickLinks right after the entries list is read.
        val builders = classes.flatMap { c -> c.methods.map { c to it } }.filter { (_, m) ->
            val insns = m.instructions()
            m.returnType == "Ljava/util/ArrayList;" && !m.isStatic() && m.params() == listOf("Z") && insns.size > 4 &&
                insns[0].opcode == Opcode.INVOKE_STATIC && insns[0].methodRef()?.definingClass == quickEnum.type &&
                insns[1].opcode == Opcode.MOVE_RESULT_OBJECT
        }
        check(builders.size == 1) { "expected one quick link builder, found ${builders.size}" }
        val builder = builders.single().second.instructions()
        val entries = (builder[1] as OneRegisterInstruction).registerA
        check(
            builder[2].opcode == Opcode.INVOKE_STATIC_RANGE && builder[2].methodRef()?.definingClass == DETAIL_MODULES &&
                builder[2].methodRef()?.name == "filterQuickLinks" && (builder[2] as RegisterRangeInstruction).startRegister == entries &&
                builder[3].opcode == Opcode.MOVE_RESULT_OBJECT && (builder[3] as OneRegisterInstruction).registerA == entries
        ) { "the quick link builder does not filter its entries: ${builder.take(4).map { it.opcode }}" }

        // Skip tips: every read of each tip preference is followed by its helper.
        val tipReads = mapOf(
            "PREF_SHOW_LEAGUES_TOOLTIP" to "tipWanted",
            "PREF_SHOW_WEEKLY_STREAK_TOOLTIP" to "tipWanted",
            "TENNIS_SWITCHER_TOOLTIP_SHOWN" to "tipWanted",
        )
        for ((key, helper) in tipReads) {
            val reads = classes.filterNot { it.type.startsWith("Lapp/template/extension/") }.flatMap { c -> c.methods.toList() }.flatMap { m ->
                val insns = m.instructions()
                insns.indices.filter { insns[it].stringRef() == key }.mapNotNull { i ->
                    val get = (i + 1..minOf(i + 3, insns.lastIndex)).firstOrNull { insns[it].methodRef()?.name == "getBoolean" } ?: return@mapNotNull null
                    insns to get
                }
            }
            check(reads.size == 1) { "$key is read ${reads.size} times, expected once" }
            val (insns, get) = reads.single()
            val register = (insns[get + 1] as OneRegisterInstruction).registerA
            check(
                insns[get + 1].opcode == Opcode.MOVE_RESULT &&
                    insns[get + 2].opcode == Opcode.INVOKE_STATIC_RANGE && insns[get + 2].methodRef()?.definingClass == SOFASCORE_CONTROLS &&
                    insns[get + 2].methodRef()?.name == helper && (insns[get + 2] as RegisterRangeInstruction).startRegister == register &&
                    insns[get + 3].opcode == Opcode.MOVE_RESULT && (insns[get + 3] as OneRegisterInstruction).registerA == register
            ) { "the $key read is not passed through $helper: ${insns.subList(get, get + 4).map { it.opcode }}" }
        }

        // Hide promo sections: the new keys are read by the app, and Remote Config getString answers ""
        // for a hidden text key (first, before the stock code), like getBoolean answers false.
        val newKeys = listOf("chat_translate_showDialog", "air_cash_promotion", "social_sign_in_prompt_countries")
        for (key in newKeys) {
            check(classes.any { c -> !c.type.startsWith("Lapp/template/extension/") && c.referencesString(key) }) { "the app no longer reads $key" }
        }
        val configHandler = classes.single { c -> c.methods.any { it.name == "<clinit>" && "^(1|true|t|yes|y|on)$" in it.strings() } }
        val configOwner = classes.flatMap { c -> c.methods.map { c to it } }.single { (_, m) ->
            !m.isStatic() && m.returnType == "Z" && m.params() == listOf("Ljava/lang/String;") &&
                m.instructions().any { (it as? ReferenceInstruction)?.reference.let { r -> r is FieldReference && r.definingClass == configHandler.type } }
        }.first
        val getStrings = configOwner.methods.filter { !it.isStatic() && it.returnType == "Ljava/lang/String;" && it.params() == listOf("Ljava/lang/String;") }
        check(getStrings.size == 1) { "expected one Remote Config getString, found ${getStrings.size}" }
        val text = getStrings.single().instructions()
        val p1 = getStrings.single().implementation!!.registerCount - 1
        check(
            text[0].opcode == Opcode.INVOKE_STATIC_RANGE && text[0].methodRef()?.name == "hidePromoText" &&
                text[0].methodRef()?.definingClass == SOFASCORE_CONTROLS && (text[0] as RegisterRangeInstruction).startRegister == p1 &&
                text.subList(1, 5).map { it.opcode } == listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_STRING, Opcode.RETURN_OBJECT) &&
                text[3].stringRef() == "" && text.branchTarget(2) == 5
        ) { "Remote Config getString is not gated: ${text.take(6).map { it.opcode }}" }
    }

    /**
     * Opcode, registers and reference of an instruction, without branch offsets (they move when code is
     * inserted), so stock and patched code can be compared register for register.
     */
    private fun Instruction.describe(): String = buildString {
        append(opcode.name)
        when (val i = this@describe) {
            is RegisterRangeInstruction -> append(" {v${i.startRegister}+${i.registerCount}}")
            is FiveRegisterInstruction -> append(" {").append(listOf(i.registerC, i.registerD, i.registerE, i.registerF, i.registerG).take(i.registerCount).joinToString()).append("}")
            is TwoRegisterInstruction -> append(" v${i.registerA}, v${i.registerB}")
            is OneRegisterInstruction -> append(" v${i.registerA}")
        }
        (this@describe as? NarrowLiteralInstruction)?.let { append(" #${it.narrowLiteral}") }
        (this@describe as? ReferenceInstruction)?.let { append(" ${it.reference}") }
    }

    /** (branch index, target index) pairs, both counted without NOPs; switches and array data are left out. */
    private fun List<Instruction>.branchesWithoutNops(): List<Pair<Int, Int>> {
        val withoutNops = runningFold(0) { n, insn -> if (insn.opcode == Opcode.NOP) n else n + 1 }
        val skipped = setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.FILL_ARRAY_DATA)
        return indices.filter { this[it] is OffsetInstruction && this[it].opcode !in skipped }
            .map { withoutNops[it] to withoutNops[branchTarget(it)] }
    }

    private fun assertBrandingRemindersAndEvents(classes: List<ClassDef>, stockClasses: List<ClassDef>) {
        val stockByType = stockClasses.associateBy { it.type }
        val byType = classes.associateBy { it.type }
        fun stockOf(method: Method) = stockByType.getValue(method.definingClass).methods.single {
            it.name == method.name && it.params() == method.params() && it.returnType == method.returnType
        }
        fun patchedOf(method: Method) = byType.getValue(method.definingClass).methods.single {
            it.name == method.name && it.params() == method.params() && it.returnType == method.returnType
        }
        fun List<Instruction>.withoutNops() = filter { it.opcode != Opcode.NOP }

        // 1. Hide betting content, sponsor branding: the one static BrandingConfig field, found like the patch.
        val brandingConfig = "Lcom/sofascore/local_persistance/BrandingConfig;"
        val fields = stockClasses.flatMap { c -> c.staticFields.filter { it.type == brandingConfig }.map { c.type to it.name } }
        check(fields.size == 1) { "expected one static BrandingConfig field, found $fields" }
        val (owner, name) = fields.single()
        fun Instruction.touches(opcode: Opcode) = this.opcode == opcode &&
            fieldRef()?.let { it.definingClass == owner && it.name == name } == true
        val readers = stockClasses.flatMap { it.methods }.filter { m ->
            val insns = m.instructions()
            insns.any { it.touches(Opcode.SGET_OBJECT) } && insns.none { it.touches(Opcode.SPUT_OBJECT) }
        }
        val readSites = readers.sumOf { m -> m.instructions().count { it.touches(Opcode.SGET_OBJECT) } }
        // 26.12.07: 9, one more than 26.11.30 (four (I, Context, String, Z)BrandingEvent lookups, the feed,
        // fantasy, two coroutines and the loader); every read is hooked the same way.
        check(readers.size == 9 && readSites == 9) { "expected 9 branding reads in 9 methods, found $readSites in ${readers.size}" }
        for (stock in readers) {
            val label = "${stock.definingClass}->${stock.name}"
            val s = stock.instructions().withoutNops()
            val p = patchedOf(stock).instructions().withoutNops()
            val stockSites = s.indices.filter { s[it].touches(Opcode.SGET_OBJECT) }
            // Stock index j moves by three for every read before it.
            fun moved(j: Int) = j + 3 * stockSites.count { it < j }
            val patchedSites = p.indices.filter { p[it].touches(Opcode.SGET_OBJECT) }
            check(patchedSites == stockSites.map(::moved)) { "$label: the branding reads moved unexpectedly: $patchedSites vs $stockSites" }
            for (at in patchedSites) {
                val register = (p[at] as OneRegisterInstruction).registerA
                val call = p[at + 1]
                check(
                    call.opcode == Opcode.INVOKE_STATIC_RANGE && call.methodRef()?.definingClass == SOFASCORE_CONTROLS &&
                        call.methodRef()?.name == "sponsorBranding" && (call as RegisterRangeInstruction).startRegister == register &&
                        call.registerCount == 1 &&
                        p[at + 2].opcode == Opcode.MOVE_RESULT_OBJECT && (p[at + 2] as OneRegisterInstruction).registerA == register &&
                        p[at + 3].opcode == Opcode.CHECK_CAST && (p[at + 3] as OneRegisterInstruction).registerA == register &&
                        ((p[at + 3] as ReferenceInstruction).reference as TypeReference).type == brandingConfig
                ) { "$label: the branding read at $at is not filtered: ${p.subList(at, at + 4).map { it.describe() }}" }
            }
            // Apart from the three inserted instructions per read, the code is stock register for register.
            val inserted = patchedSites.flatMap { listOf(it + 1, it + 2, it + 3) }.toSet()
            val rest = p.filterIndexed { i, _ -> i !in inserted }
            check(rest.map { it.describe() } == s.map { it.describe() }) { "$label changed beyond the branding filter" }
            // Every stock branch keeps its target; a jump to the instruction after a read (the failed branding
            // check, with null already in the register) lands after the filter, not on it.
            val expected = s.branchesWithoutNops().map { (from, to) -> moved(from) to moved(to) }
            val sRaw = stock.instructions()
            val pRaw = patchedOf(stock).instructions()
            check(pRaw.branchesWithoutNops() == expected) { "$label: a branch target moved (stock ${sRaw.branchesWithoutNops().size} branches)" }
        }

        // 2. Hide Games tab, Games reminders: the reminder check (static (Context)Z holding the Remote Config key,
        // found like the fingerprint) answers false while the switch is on, and the reminder work finishes with
        // Result.success(); after each gate the code is stock.
        val gamesId = "sofascore.hide_main_tab_games"
        fun singleStatic(from: List<ClassDef>, returnType: String, params: List<String>, vararg strings: String) =
            from.flatMap { it.methods }.filter { m ->
                m.isStatic() && m.returnType == returnType && m.params() == params && m.strings().containsAll(strings.toList())
            }.also { check(it.size == 1) { "expected one static $returnType${params} holding ${strings.toList()}, found ${it.size}" } }.single()
        fun assertStockAfter(method: Method, skip: Int, label: String) = check(
            method.instructions().drop(skip).withoutNops().map { it.describe() } ==
                stockOf(method).instructions().withoutNops().map { it.describe() },
        ) { "$label changed after its gate" }

        val reminders = singleStatic(classes, "Z", listOf(CONTEXT), "games_reminders_enabled")
        assertGatedPath(reminders, gamesId, "Games reminder check", listOf(Opcode.CONST_4, Opcode.RETURN), literal = 0)
        assertStockAfter(reminders, 6, "Games reminder check")

        val worker = byType["Lcom/sofascore/results/games/reminder/GamesReminderWorker;"]?.methodsNamed("doWork")?.singleOrNull()
            ?: error("GamesReminderWorker.doWork not found")
        assertGatedPath(worker, gamesId, "GamesReminderWorker.doWork", listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT))
        val success = worker.instructions()[4].methodRef()
        check(success?.definingClass == "Landroidx/work/ListenableWorker\$Result;" && success.name == "success" && success.parameterTypes.isEmpty()) {
            "GamesReminderWorker.doWork does not answer Result.success(): $success"
        }
        check((worker.instructions()[5] as OneRegisterInstruction).registerA == (worker.instructions()[6] as OneRegisterInstruction).registerA) {
            "GamesReminderWorker.doWork returns another register than the success result"
        }
        assertStockAfter(worker, 7, "GamesReminderWorker.doWork")

        // 3. Skip tips, the feed's home-tab prompt: its check answers false while the switch is on.
        val feedPrompt = singleStatic(classes, "Z", listOf(CONTEXT), "PRIMARY_TAB_PROMPT_DISMISSED", "NUMBER_OF_FEED_OPENINGS")
        assertGatedPath(feedPrompt, SKIP_TIPS.id, "Feed home-tab prompt check", listOf(Opcode.CONST_4, Opcode.RETURN), literal = 0)
        assertStockAfter(feedPrompt, 6, "Feed home-tab prompt check")

        // 4. Disable telemetry, Facebook app events: the app's AppEventsLogger sender returns at once.
        val prefix = "FacebookSdk not initialized while attempting logging"
        val stockSender = stockClasses.flatMap { it.methods }.filter { m ->
            m.isStatic() && m.returnType == "V" && m.params() == listOf(CONTEXT, FIREBASE_BUNDLE, "Ljava/lang/String;") &&
                m.strings().any { it.startsWith(prefix) }
        }
        check(stockSender.size == 1) { "expected one stock Facebook app-event sender, found ${stockSender.size}" }
        assertReturnsEarlyVoid(patchedOf(stockSender.single()), "Facebook app-event sender ${stockSender.single().definingClass}")
    }

    /** The unpatched classes, read straight from the APK's dex files. */
    private fun originalClasses(apk: File): List<ClassDef> = ZipFile(apk).use { zip ->
        zip.entries().toList()
            .filter { Regex("classes\\d*\\.dex").matches(it.name) }
            .flatMap { entry ->
                val bytes = zip.getInputStream(entry).use { it.readBytes() }
                DexBackedDexFile(Opcodes.forApi(36), ByteBuffer.wrap(bytes)).classes.toList()
            }
    }

    // Spoiler-free mode: every hook starts with the gate of its own switch (the master for the menu
    // items, one switch per surface for the rest), the gate jumps straight into the unchanged stock
    // code when that switch is off, and the enabled path calls the SpoilerFree helper.
    /** AMOLED black: surface_1 and surface_P of the decoded values-night/colors.xml carry the AMOLED values. */
    private fun assertAmoledBlack() {
        val colors = workDir.walkTopDown().singleOrNull { it.name == "colors.xml" && it.parentFile.name == "values-night" }
            ?: error("res/values-night/colors.xml was not decoded under $workDir")
        val doc = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(colors)
        val nodes = doc.getElementsByTagName("color")
        val values = (0 until nodes.length).associate { index ->
            val node = nodes.item(index) as org.w3c.dom.Element
            node.getAttribute("name") to node.textContent.trim().lowercase().let { if (it.length == 9 && it.startsWith("#ff")) "#" + it.substring(3) else it }
        }
        org.junit.jupiter.api.Assertions.assertEquals("#0a0a0a", values["surface_1"], "AMOLED black: surface_1")
        org.junit.jupiter.api.Assertions.assertEquals("#141414", values["surface_P"], "AMOLED black: surface_P")
        // The page background stays pure black.
        org.junit.jupiter.api.Assertions.assertEquals("#000000", values["surface_0"], "surface_0")
    }

    /** Compact match lists: the decoded list_event_row.xml carries the compact dp values (and the checked ones are unchanged). */
    private fun assertCompactMatchLists() {
        val layouts = workDir.walkTopDown().filter { it.name == "list_event_row.xml" }.toList()
        check(layouts.size == 1) { "expected one decoded list_event_row.xml under $workDir, found ${layouts.size}" }
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(layouts.single())
        val all = doc.getElementsByTagName("*")
        val elements = (0 until all.length).map { all.item(it) as Element }
        fun value(owner: String?, attribute: String): String {
            val element = if (owner == null) doc.documentElement else elements.single { it.getAttribute("android:id").substringAfterLast('/') == owner }
            return element.getAttribute(attribute)
        }
        val expected = listOf(
            Triple(null, "android:minHeight", "44.0dp"), Triple(null, "android:paddingVertical", "2.0dp"),
            Triple("first_team_name", "android:layout_marginTop", "3.0dp"),
            Triple("second_team_name", "android:layout_marginTop", "2.0dp"),
            Triple("second_team_name", "android:layout_marginBottom", "3.0dp"),
            Triple("second_team_name", "app:layout_goneMarginBottom", "3.0dp"),
            Triple("action_layout", "android:layout_height", "40.0dp"),
            // Unchanged on purpose.
            Triple("time_lower", "android:layout_marginTop", "4.0dp"),
            Triple("vertical_guideline_start", "app:layout_constraintGuide_begin", "72.0dp"),
            Triple("action_layout", "android:layout_width", "56.0dp"),
        )
        expected.forEach { (owner, attribute, want) ->
            org.junit.jupiter.api.Assertions.assertEquals(want, value(owner, attribute), "Compact match lists: ${owner ?: "root"} $attribute")
        }
    }

    /** The registers of an instance method's parameters: this is p0, the first parameter p1. */
    private fun Method.parameterRegister(index: Int) = implementation!!.registerCount - (parameterTypes.size + 1) + index

    /**
     * Phase 5 modules, Open links in browser and 24-hour time, found the way the patches find their sites.
     * Stock must lack every hook; the emitted code must carry exactly the expected ones.
     */
    private fun assertLinksAndTime(classes: List<ClassDef>, byType: Map<String, ClassDef>, stock: List<ClassDef>, diagnostics: String) {
        fun require(type: String): ClassDef = byType[type] ?: error("$type not found in emitted dexes\n$diagnostics")
        require(SOFASCORE_EXTERNAL_LINKS)
        require(SOFASCORE_HOUR_FORMAT)

        // Phase 5: the nine module names sit in the module enum (the fingerprint's own check) and in the extension's drop list.
        val phase5 = listOf(
            "LIVE_ACTION_WIDGET", "HIGHLIGHTED_MEDIA_ITEM", "STREAM_VIDEO", "FEATURED_PLAYERS", "FEATURED_ODDS", "ODDS_BUTTON",
            "MMA_POSTMATCH_VOTING", "MMA_STRIKE_ZONES", "PREMATCH_STANDINGS",
        )
        check(DETAIL_MODULE_SPOILER_NAMES.containsAll(phase5)) { "the patch's spoiler module names lack ${phase5 - DETAIL_MODULE_SPOILER_NAMES.toSet()}" }
        val dropList = require(DETAIL_MODULES).methods.single { it.name == "<clinit>" }.strings().toSet()
        check(dropList.containsAll(phase5)) { "DetailModules.SPOILER_MODULES lacks ${phase5 - dropList}" }
        val stockModuleStrings = stock.filter { c ->
            c.superclass == "Ljava/lang/Enum;" && c.methods.any { it.name == "<clinit>" && "TV_CHANNELS" in it.strings() }
        }.single().methods.single { it.name == "<clinit>" }.strings().toSet()
        check(stockModuleStrings.containsAll(phase5)) { "the stock module enum lacks ${phase5 - stockModuleStrings}" }
        // Phase 6 (2026-12-14): the period score table module of every sport is dropped too.
        check("TABLE_VIEW" in DETAIL_MODULE_SPOILER_NAMES && "TABLE_VIEW" in dropList && "TABLE_VIEW" in stockModuleStrings) {
            "TABLE_VIEW is not in the patch's names, DetailModules.SPOILER_MODULES and the stock module enum"
        }

        // Open links in browser: the one static (Context, String)V Custom Tabs opener starts with its gate, the
        // ExternalLinks.open call on (p0, p1), and returns void when it answers true; the stock code follows.
        fun openers(from: List<ClassDef>) = from.flatMap { it.methods }.filter { m ->
            m.isStatic() && m.returnType == "V" && m.params() == listOf(CONTEXT, "Ljava/lang/String;") &&
                "org.chromium.chrome.browser.customtabs.EXTRA_DISABLE_DOWNLOAD_BUTTON" in m.strings()
        }
        val stockOpener = openers(stock).single()
        check(stockOpener.instructions().none { it.methodRef()?.definingClass == SOFASCORE_EXTERNAL_LINKS }) { "the stock opener already calls ExternalLinks" }
        val opener = openers(classes).single()
        check(opener.definingClass == stockOpener.definingClass && opener.name == stockOpener.name) { "the emitted opener is not the stock one" }
        // The gate sits after the stock opt-out early return (getDataSharingOptOut, if-eqz, return-void), the Custom Tab's
        // new-instance and its constructor call: g = index of the stock if-eqz + 4.
        val stockInsns = stockOpener.instructions()
        val optOutRead = stockInsns.indexOfFirst { it.methodRef()?.let { c -> c.definingClass == USER_ACCOUNT && c.name == "getDataSharingOptOut" } == true }
        check(optOutRead >= 0) { "the stock opener does not read getDataSharingOptOut" }
        val optOutBranch = (optOutRead + 1 until stockInsns.size).first { stockInsns[it].opcode == Opcode.IF_EQZ }
        check(stockInsns[optOutBranch + 1].opcode == Opcode.RETURN_VOID && stockInsns.branchTarget(optOutBranch) == optOutBranch + 2 &&
            stockInsns[optOutBranch + 2].opcode == Opcode.NEW_INSTANCE && stockInsns[optOutBranch + 3].opcode == Opcode.INVOKE_DIRECT
        ) { "the stock opt-out early return has an unexpected shape" }
        val g = optOutBranch + 4
        val insns = opener.instructions()
        // Everything before the gate is the stock code, so an opted-out user still gets nothing.
        check(insns.take(g).map { it.opcode } == stockInsns.take(g).map { it.opcode }) { "the opener changed before the gate" }
        val stockTarget = assertGate(opener, OPEN_LINKS_IN_BROWSER.id, "Custom Tabs opener", at = g)
        val p0 = opener.implementation!!.registerCount - 2
        val open = insns[g + 4]
        val moved = insns[g + 5] as? OneRegisterInstruction
        val test = insns[g + 6] as? OneRegisterInstruction
        check(open.opcode == Opcode.INVOKE_STATIC_RANGE && open.methodRef()?.let { it.definingClass == SOFASCORE_EXTERNAL_LINKS && it.name == "open" && it.returnType == "Z" } == true &&
            (open as RegisterRangeInstruction).let { it.startRegister == p0 && it.registerCount == 2 } &&
            insns[g + 5].opcode == Opcode.MOVE_RESULT && insns[g + 6].opcode == Opcode.IF_EQZ && moved != null && test != null && moved.registerA == test.registerA &&
            insns.branchTarget(g + 6) == g + 8 && insns[g + 7].opcode == Opcode.RETURN_VOID && stockTarget == g + 8
        ) { "the opener's gated path is not open(p0, p1), if-eqz over a return-void; got ${insns.drop(g).take(9).map { it.opcode }}" }
        check(insns.drop(g + 8).map { it.opcode } == stockInsns.drop(g).map { it.opcode }) { "the Custom Tabs opener changed after the gate" }
        // The same string in the ad SDK's builder (another return type) is untouched.
        val otherHolders = classes.filter { !it.type.startsWith("Lapp/template/extension/") }.flatMap { it.methods }.filter { m ->
            m.definingClass != opener.definingClass || m.name != opener.name
        }.filter { "org.chromium.chrome.browser.customtabs.EXTRA_DISABLE_DOWNLOAD_BUTTON" in it.strings() }
        check(otherHolders.all { m -> m.instructions().none { it.methodRef()?.definingClass == SOFASCORE_EXTERNAL_LINKS } }) { "another EXTRA_DISABLE_DOWNLOAD_BUTTON holder was hooked" }

        // 24-hour time: every app call to DateFormat.is24HourFormat(Context) is now HourFormat.is24HourFormat, method by
        // method with the same call count, the same range/non-range form and the same registers; no framework call is left
        // outside the extension.
        fun isFramework(c: MethodReference) = c.definingClass == "Landroid/text/format/DateFormat;" && c.name == "is24HourFormat" &&
            c.parameterTypes.map(CharSequence::toString) == listOf(CONTEXT) && c.returnType == "Z"
        fun isExtension(c: MethodReference) = c.definingClass == SOFASCORE_HOUR_FORMAT && c.name == "is24HourFormat" &&
            c.parameterTypes.map(CharSequence::toString) == listOf(CONTEXT) && c.returnType == "Z"
        fun key(m: Method) = "${m.definingClass}->${m.name}(${m.params().joinToString("")})${m.returnType}"
        val stockCalls = stock.filterNot { it.type.startsWith("Lapp/template/extension/") }.flatMap { it.methods }.associate { m ->
            key(m) to m.instructions().filter { it.methodRef()?.let(::isFramework) == true }.map { it.opcode to (it as? FiveRegisterInstruction)?.registerC }
        }.filterValues { it.isNotEmpty() }
        check(stockCalls.size in 20..80) { "expected the app's ~35 methods to call is24HourFormat, found ${stockCalls.size}" }
        val emitted = classes.filterNot { it.type.startsWith("Lapp/template/extension/") }.flatMap { it.methods }
        check(emitted.none { m -> m.instructions().any { it.methodRef()?.let(::isFramework) == true } }) {
            "a framework is24HourFormat call is left in ${emitted.filter { m -> m.instructions().any { it.methodRef()?.let(::isFramework) == true } }.map(::key)}"
        }
        val patchedCalls = emitted.associate { m ->
            key(m) to m.instructions().filter { it.methodRef()?.let(::isExtension) == true }.map { it.opcode to (it as? FiveRegisterInstruction)?.registerC }
        }.filterValues { it.isNotEmpty() }
        check(patchedCalls == stockCalls) { "the redirected calls differ from the stock calls: ${(patchedCalls.keys + stockCalls.keys).filter { patchedCalls[it] != stockCalls[it] }}" }
        // The extension's own call is the framework one (it must answer stock while the switch is off).
        check(require(SOFASCORE_HOUR_FORMAT).methods.single { it.name == "is24HourFormat" }.instructions().any { it.methodRef()?.let(::isFramework) == true }) {
            "HourFormat no longer calls the framework is24HourFormat"
        }
    }

    /** Keep screen on, Clean shared links and Disable screenshot prompt: the hooks in the emitted bytecode. */
    private fun assertComfortHooks(classes: List<ClassDef>, byType: Map<String, ClassDef>, diagnostics: String) {
        fun require(type: String): ClassDef = byType[type] ?: error("$type not found in emitted dexes\n$diagnostics")
        require(SOFASCORE_SCREEN_CALM)
        require(SOFASCORE_SHARE_LINKS)
        val allMethods = classes.flatMap { it.methods }

        fun assertRangeCallFirst(method: Method, owner: String, name: String, register: Int, label: String): Int {
            val first = method.instructions().firstOrNull()
            check(first != null && first.opcode == Opcode.INVOKE_STATIC_RANGE && first.methodRef()?.definingClass == owner &&
                first.methodRef()?.name == name && (first as RegisterRangeInstruction).startRegister == register && first.registerCount == 1
            ) { "$label does not start with $owner->$name(v$register); got ${first?.opcode} ${first?.methodRef()}" }
            return register
        }

        // Keep screen on: EventActivity.onResume()V starts with ScreenCalm.keepScreenOn(this), onPause()V with releaseScreen(this).
        val eventActivity = require(EVENT_ACTIVITY_TYPE)
        val onResume = eventActivity.methods.single { it.name == "onResume" && it.params().isEmpty() && it.returnType == "V" }
        assertRangeCallFirst(onResume, SOFASCORE_SCREEN_CALM, "keepScreenOn", onResume.parameterRegister(0), "EventActivity.onResume()")
        val onPause = eventActivity.methods.single { it.name == "onPause" && it.params().isEmpty() && it.returnType == "V" }
        assertRangeCallFirst(onPause, SOFASCORE_SCREEN_CALM, "releaseScreen", onPause.parameterRegister(0), "EventActivity.onPause()")
        // The stock super call is still there, right after the hook.
        check(onResume.instructions()[1].methodRef()?.name == "onResume" && onPause.instructions()[1].methodRef()?.name == "onPause") {
            "EventActivity onResume/onPause lost their super call after the hook"
        }

        // Clean shared links, image shares: the (Context, Bitmap, String, ?) share helper holding the three
        // intent strings passes its String argument (p3) through ShareLinks.cleanShareText before anything else.
        val shareHelpers = allMethods.filter { m ->
            !m.isStatic() && m.returnType == "Ljava/lang/Object;" && m.params().let { p ->
                p.size == 4 && p[0] == CONTEXT && p[1] == "Landroid/graphics/Bitmap;" && p[2] == "Ljava/lang/String;"
            } && m.strings().containsAll(listOf("android.intent.action.SEND", "image/*", "android.intent.extra.STREAM"))
        }
        check(shareHelpers.size == 1) { "expected one image share helper, found ${shareHelpers.size}\n$diagnostics" }
        val share = shareHelpers.single()
        val text = share.parameterRegister(3)
        val shareFirst = share.instructions()
        assertRangeCallFirst(share, SOFASCORE_SHARE_LINKS, "cleanShareText", text, "image share helper")
        check(shareFirst[0].methodRef()?.returnType == "Ljava/lang/String;" &&
            shareFirst[1].opcode == Opcode.MOVE_RESULT_OBJECT && (shareFirst[1] as OneRegisterInstruction).registerA == text
        ) { "the share helper does not store the cleaned text back into p3; got ${shareFirst[1].opcode}" }
        check(share.strings().containsAll(listOf("android.intent.extra.TEXT"))) { "the share helper lost EXTRA_TEXT" }

        // Clean shared links, highlight links: the link builder (utm_source + "app referrals") calls the
        // extension for all four appendQueryParameter calls and the framework one nowhere.
        val linkBuilders = allMethods.filter { "utm_source" in it.strings() && "app referrals" in it.strings() }
        check(linkBuilders.size == 1) { "expected one highlight link builder, found ${linkBuilders.size}\n$diagnostics" }
        val builder = linkBuilders.single()
        val extensionCalls = builder.instructions().filter { it.methodRef()?.let { c -> c.definingClass == SOFASCORE_SHARE_LINKS && c.name == "appendQueryParameter" } == true }
        check(extensionCalls.size == 4 && extensionCalls.all { it.opcode == Opcode.INVOKE_STATIC }) {
            "the link builder calls ShareLinks.appendQueryParameter ${extensionCalls.size} times, expected 4"
        }
        check(builder.instructions().none { it.methodRef()?.let { c -> c.definingClass == "Landroid/net/Uri\$Builder;" && c.name == "appendQueryParameter" } == true }) {
            "the link builder still calls Uri.Builder.appendQueryParameter"
        }

        // Disable screenshot prompt: in every method that holds PREF_SCREENSHOT_DO_NOT_SHOW_AGAIN, every
        // SharedPreferences.getBoolean call (counted over the whole method, not a window after the literal)
        // is followed by move-result vX, ScreenCalm.screenshotPromptHidden(vX), move-result vX. 26.11.03 has
        // exactly 4 reads: EventActivity.onStart 1, LeagueActivity.onStart 1, the capture callback 2; the
        // two other holders only write the key and call no getBoolean.
        val readsByOwner = sortedMapOf<String, Int>()
        for (cls in classes.filterNot { it.type.startsWith("Lapp/template/extension/") }) {
            for (m in cls.methods) {
                val insns = m.instructions()
                if (insns.none { it.stringRef() == "PREF_SCREENSHOT_DO_NOT_SHOW_AGAIN" }) continue
                val owner = "${cls.type}->${m.name}"
                insns.indices.filter { i ->
                    insns[i].methodRef()?.let { it.name == "getBoolean" && it.definingClass == SHARED_PREFERENCES } == true
                }.forEach { getBoolean ->
                    readsByOwner.merge(owner, 1, Int::plus)
                    val result = insns[getBoolean + 1] as OneRegisterInstruction
                    val hook = insns[getBoolean + 2]
                    check(insns[getBoolean + 1].opcode == Opcode.MOVE_RESULT && hook.opcode == Opcode.INVOKE_STATIC_RANGE &&
                        hook.methodRef()?.let { it.definingClass == SOFASCORE_SCREEN_CALM && it.name == "screenshotPromptHidden" } == true &&
                        (hook as RegisterRangeInstruction).startRegister == result.registerA && hook.registerCount == 1 &&
                        insns[getBoolean + 3].opcode == Opcode.MOVE_RESULT && (insns[getBoolean + 3] as OneRegisterInstruction).registerA == result.registerA
                    ) { "$owner: the screenshot preference read is not filtered; got ${hook.opcode}" }
                }
            }
        }
        check(readsByOwner.values.sum() == 4) { "expected 4 screenshot preference reads, found $readsByOwner" }
        check(readsByOwner["$EVENT_ACTIVITY_TYPE->onStart"] == 1 && readsByOwner["Lcom/sofascore/results/league/LeagueActivity;->onStart"] == 1) {
            "the onStart screenshot reads are not hooked once each: $readsByOwner"
        }
        check(readsByOwner.filter { it.key.endsWith("->onScreenCaptured") }.values.sum() == 2) {
            "the capture callback's two reads are not hooked: $readsByOwner"
        }
        // The hook is called exactly once per read, nowhere else.
        val hookCalls = classes.flatMap { it.methods }.sumOf { m ->
            m.instructions().count { it.methodRef()?.let { c -> c.definingClass == SOFASCORE_SCREEN_CALM && c.name == "screenshotPromptHidden" } == true }
        }
        check(hookCalls == 4) { "screenshotPromptHidden is called $hookCalls times, expected 4" }
    }

    /** Spoiler-free mode: one function per surface. Every site is found like the patch finds it. */
    private inner class SpoilerFreeChecks(private val byType: Map<String, ClassDef>, stock: List<ClassDef>) {
        private val stockByType = stock.associateBy { it.type }
        private val event = "Lcom/sofascore/model/mvvm/model/Event;"
        private val obj = "Ljava/lang/Object;"
        private val switches = setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH)

        private fun List<Instruction>.opcodesWithoutNops() = map { it.opcode }.filter { it != Opcode.NOP }
        private fun Instruction.callsHelper(name: String) = methodRef()?.let { it.definingClass == SPOILER_FREE && it.name == name } == true

        /** The gate of [featureId] at [at], then [body] (calling [helper]); returns the gate's target. */
        private fun assertHook(method: Method, stockMethod: Method?, featureId: String, body: List<Opcode>, helper: String, at: Int = 0): Int {
            val label = "${method.definingClass}->${method.name}"
            val target = assertGate(method, featureId, label, at)
            val insns = method.instructions()
            val path = insns.subList(at + 4, target)
            check(path.map { it.opcode } == body) { "$label: spoiler path is ${path.map { it.opcode }}, expected $body" }
            check(path.any { it.callsHelper(helper) }) { "$label does not call SpoilerFree.$helper" }
            if (stockMethod != null) {
                check(insns.drop(target).opcodesWithoutNops() == stockMethod.instructions().opcodesWithoutNops()) {
                    "$label: the stock code after the gate changed"
                }
            }
            return target
        }
        private fun pair(type: String, select: (Method) -> Boolean): Pair<Method, Method> {
            val patched = byType.getValue(type).methods.filter(select)
            val original = stockByType.getValue(type).methods.filter(select)
            check(patched.size == 1 && original.size == 1) { "$type: ${patched.size}/${original.size} matching methods" }
            return patched.single() to original.single()
        }
        private fun stockOf(method: Method) = stockByType.getValue(method.definingClass).methods
            .single { it.name == method.name && it.params() == method.params() && it.returnType == method.returnType }
        /** The method without the instructions at [added] equals the stock method. */
        private fun assertOnlyAdded(method: Method, added: Collection<Int>, label: String) {
            val kept = method.instructions().filterIndexed { i, _ -> i !in added }
            check(kept.opcodesWithoutNops() == stockOf(method).instructions().opcodesWithoutNops()) { "$label changed outside the Spoiler-free hook" }
        }
        private val appMethods = byType.values.filterNot { it.type.startsWith("Lapp/template/extension/") }.flatMap { it.methods }
        private fun callers(name: String) = appMethods.filter { m -> m.instructions().any { it.callsHelper(name) } }
        private fun List<Instruction>.jumpsTo(target: Int) = indices.filter { this[it] is OffsetInstruction && this[it].opcode !in switches && branchTarget(it) == target }
        private val helper = byType.getValue(SPOILER_FREE)
        private fun helperMethod(name: String, params: List<String>, returnType: String) =
            helper.methods.singleOrNull { it.name == name && it.params() == params && it.returnType == returnType }
                ?: error("SpoilerFree.$name$params$returnType is missing")
        private val decision = helperMethod("hidesScore", listOf("Ljava/lang/Object;"), "Z")
        private fun Method.callsMethod(target: Method) = instructions().any { insn ->
            insn.methodRef()?.let { it.definingClass == SPOILER_FREE && it.name == target.name && it.returnType == target.returnType &&
                it.parameterTypes.map(CharSequence::toString) == target.params() } == true
        }
        private fun assertRangeHook(method: Method, helperName: String, count: Int) {
            val first = method.instructions().first()
            check(first.opcode == Opcode.INVOKE_STATIC_RANGE && first.callsHelper(helperName) &&
                (first as RegisterRangeInstruction).startRegister == method.parameterRegister(0) && first.registerCount == count
            ) { "${method.definingClass}->${method.name} does not start with SpoilerFree.$helperName(p0..); got ${first.opcode} ${first.methodRef()}" }
            val stockMethod = stockByType.getValue(method.definingClass).methods.single { it.name == method.name && it.params() == method.params() }
            check(method.instructions().drop(1).opcodesWithoutNops() == stockMethod.instructions().opcodesWithoutNops()) {
                "${method.definingClass}->${method.name} changed after the $helperName hook"
            }
        }
        private fun Method.calls(name: String) = instructions().any { it.callsHelper(name) }
        private val matchPageHides = helperMethod("matchPageHides", listOf(obj), "Z")

        fun assertAll() {
            check(SPOILER_FREE in byType) { "SpoilerFree is not in the patched dex" }
            assertPushesBlocked()
            assertMenusAndSubjects()
            assertListRowsMasked()
            assertWidgetMasked()
            assertRowMapperNotesEvent(rowModel = assertComposeRowsMasked())
            assertScoreDecision()
            assertPushRule()
            assertMatchHeaderMasked()
            assertDetailsModulesMasked()
            assertTabsDropped()
            assertHiddenTabsNotOpenable()
            assertIncidentsHidden()
            assertShareModalIncidentsHidden()
            assertSearchResultsMasked()
            assertHelperDecisions()
            assertHighlightBannerHidden()
            assertEsportsBlockHidden()
            assertPointByPointHidden()
            assertStandingsHidden()
        }

        fun assertPushesBlocked() {
            // 1. Notifications: three blocks sit at the start in any order, each falling through into the next and the
            // last into the stock code: Spoiler-free's and Block promo alerts' gates (2026-11-29), which hand the message
            // Bundle to blocksPush and return for a blocked push, and Delay alerts (2026-12-25), which returns for a held one.
            val (push, stockPush) = pair("Lcom/sofascore/results/firebase/push/FCMListenerService;") { it.name == "onMessageReceived" }
            val pushBody = listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID)
            val pushHelpers = mapOf(SPOILER_NOTIFICATIONS.id to SPOILER_FREE, BLOCK_PROMO_ALERTS.id to PROMO_ALERTS)
            val pushInsns = push.instructions()
            fun Instruction.isMessageBundle() = fieldRef()?.let { it.definingClass == "Lcom/google/firebase/messaging/RemoteMessage;" && it.type == "Landroid/os/Bundle;" } == true

            val held = pushInsns.indexOfFirst { it.callsAny(SOFASCORE_DELAYED_ALERTS) && it.methodRef()?.name == "holds" } - 3
            check(held in listOf(0, 10, 20)) { "Delay alerts sits at $held of onMessageReceived" }
            val hold = pushInsns.subList(held, held + 7)
            check(hold.map { it.opcode } == listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_FROM16) + pushBody.drop(1)) { "the delay hook is ${hold.map { it.opcode }}" }
            check(hold.take(2).map { it as TwoRegisterInstruction }.map { it.registerA to it.registerB } ==
                listOf(0 to push.parameterRegister(0), 1 to push.parameterRegister(0) + 1) &&
                (hold[2] as TwoRegisterInstruction).let { it.registerA == 1 && it.registerB == 1 } && hold[2].isMessageBundle() &&
                hold[3].arguments() == listOf(0, 1) && hold[4].result() == 0 && hold[5].result() == 0 && pushInsns.branchTarget(held + 5) == held + 7
            ) { "the delay hook does not ask holds(service, message bundle), or an alert that is not held does not go on" }

            val gates = listOf(0, 10, 20).filter { it != held }.map { if (it > held) it - 3 else it }
            val pushIds = gates.map { pushInsns.getOrNull(it)?.stringRef() }
            check(pushIds.toSet() == pushHelpers.keys) { "onMessageReceived gates are $pushIds, expected both ${pushHelpers.keys}" }
            for ((n, at) in gates.withIndex()) {
                val id = pushIds[n]!!
                val target = assertGate(push, id, "onMessageReceived", at)
                check(target == at + 10) { "the push gate $id does not fall through into the next code" }
                check(pushInsns.subList(at + 4, at + 10).map { it.opcode } == pushBody) { "the push gate $id has the wrong shape" }
                val call = pushInsns[at + 6].methodRef()
                check(call?.definingClass == pushHelpers.getValue(id) && call.name == "blocksPush") { "the push gate $id does not call blocksPush" }
                check(pushInsns[at + 5].isMessageBundle()) { "the push gate $id does not read the RemoteMessage Bundle" }
                // The inner if-eqz lands on the next block or on the original first instruction.
                check(pushInsns.branchTarget(at + 8) == at + 10) { "a push that $id does not block does not reach the next code" }
            }
            // The rest is stock but for the two calls of Alerts (each with its move-result, checked in assertAlerts) and the
            // start of the read-aloud service, which goes through DelayedAlerts (assertDelayAlerts).
            val pushRest = pushInsns.withIndex().drop(27).filterNot { (i, insn) ->
                insn.callsAny(SOFASCORE_ALERTS) || pushInsns[i - 1].callsAny(SOFASCORE_ALERTS)
            }.map { (_, insn) -> if (insn.callsAny(SOFASCORE_DELAYED_ALERTS)) Opcode.INVOKE_VIRTUAL else insn.opcode }
            check(pushRest.filter { it != Opcode.NOP } == stockPush.instructions().opcodesWithoutNops()) { "the stock code after the push gates changed" }
        }

        fun assertMenusAndSubjects() {
            // 2. and 3. The menu items and the page subjects (master switch). LeagueActivity's two methods
            // also carry the "Hide from pages" gates (2026-11-23), chained with Spoiler-free's in either order.
            val menu = listOf("Landroid/view/Menu;")
            val (matchMenu, stockMatchMenu) = pair(EVENT_ACTIVITY) { it.name == "onCreateOptionsMenu" && it.params() == menu }
            // "Copy match details" (2026-12-24) and "Copy match statistics" (2026-12-26) hook the same two methods.
            assertChainedPageGates(matchMenu, stockMatchMenu, mapOf(
                SPOILER_FREE_MODE.id to (SPOILER_FREE to "addMatchItem"),
                COPY_MATCH.id to (SOFASCORE_COPY_MATCH to "addItem"),
                COPY_STATISTICS.id to (SOFASCORE_COPY_STATISTICS to "addItem"),
            ))
            val (matchSetter, stockMatchSetter) = pair(EVENT_ACTIVITY) {
                it.returnType == "V" && it.params() == listOf("Lcom/sofascore/model/mvvm/model/Event;") && !it.isStatic()
            }
            assertChainedPageGates(matchSetter, stockMatchSetter, mapOf(
                SPOILER_FREE_MODE.id to (SPOILER_FREE to "onMatch"),
                COPY_MATCH.id to (SOFASCORE_COPY_MATCH to "onMatch"),
                COPY_STATISTICS.id to (SOFASCORE_COPY_STATISTICS to "onMatch"),
            ))
            val (leagueMenu, stockLeagueMenu) = pair(LEAGUE_ACTIVITY) { it.name == "onCreateOptionsMenu" && it.params() == menu }
            assertChainedPageGates(leagueMenu, stockLeagueMenu, mapOf(
                SPOILER_FREE_MODE.id to (SPOILER_FREE to "addCompetitionItem"),
                QUICK_HIDE.id to (QUICK_HIDE_CLASS to "addLeagueItems"),
            ))
            val (leagueSetter, stockLeagueSetter) = pair(LEAGUE_ACTIVITY) {
                it.returnType == "V" && it.params() == listOf("Lcom/sofascore/model/mvvm/model/UniqueTournament;") && !it.isStatic()
            }
            assertChainedPageGates(leagueSetter, stockLeagueSetter, mapOf(
                SPOILER_FREE_MODE.id to (SPOILER_FREE to "onCompetition"),
                QUICK_HIDE.id to (QUICK_HIDE_CLASS to "onLeague"),
            ))
        }

        fun assertListRowsMasked() {
            // 4. List rows: setText filters its text through scoreText into p1, and the row binder marks
            // every score cell the stock binder reads for the row's Event.
            val (setText, stockSetText) = pair(SCORE_TEXT_VIEW) { it.name == "setText" && it.params() == listOf("Ljava/lang/String;") }
            assertHook(setText, stockSetText, SPOILER_LISTS.id, listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT_OBJECT), "scoreText")
            val p1 = setText.implementation!!.registerCount - 1
            check((setText.instructions()[5] as OneRegisterInstruction).registerA == p1) { "scoreText's result does not replace p1" }

            val binders = byType.values.flatMap { it.methods }.filter { m -> m.instructions().any { it.callsHelper("markRow") } }
            check(binders.size == 1) { "${binders.size} methods call SpoilerFree.markRow, expected one (the row binder)" }
            val binder = binders.single()
            val stockBinder = stockByType.getValue(binder.definingClass).methods.single { it.name == binder.name && it.params() == binder.params() }
            val cells = stockBinder.instructions().filter { it.opcode == Opcode.IGET_OBJECT }
                .mapNotNull { it.fieldRef() }.filter { it.type == SCORE_TEXT_VIEW }.distinctBy { it.name }
            check(cells.size >= 5) { "the stock row binder reads ${cells.size} score cells" }
            val rowTarget = assertHook(
                binder, stockBinder, SPOILER_LISTS.id,
                listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.IGET_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT) +
                    cells.flatMap { listOf(Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC) },
                "markRow",
            )
            val marked = binder.instructions().subList(4, rowTarget).windowed(2)
                .filter { it[1].opcode == Opcode.INVOKE_STATIC && it[1].methodRef()?.name == "markRow" }.map { it[0].fieldRef()!!.name }
            check(marked.toSet() == cells.map { it.name }.toSet()) { "markRow covers $marked, the binder's score cells are ${cells.map { it.name }}" }

            // The legacy list_event_row hooks stay (asserted above): the binder still marks every score cell.
            check(binders.size == 1 && setText.instructions().any { it.callsHelper("scoreText") }) { "the legacy list row hooks are gone" }
        }

        fun assertWidgetMasked() {
            // 5. Widget: the gate sits before the single return-object, a nop holds the return's old
            // labels (so no branch skips the gate), and maskWidgetRow gets the returned RemoteViews.
            val widgets = byType.values.flatMap { it.methods }.filter { m -> m.instructions().any { it.callsHelper("maskWidgetRow") } }
            check(widgets.size == 1) { "${widgets.size} methods call SpoilerFree.maskWidgetRow, expected one" }
            val widget = widgets.single()
            val w = widget.instructions()
            val gateAt = w.indexOfFirst { it.opcode == Opcode.CONST_STRING && it.stringRef() == SPOILER_WIDGET.id }
            val widgetTarget = assertHook(
                widget, null, SPOILER_WIDGET.id,
                listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.IGET_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.INVOKE_STATIC),
                "maskWidgetRow", at = gateAt,
            )
            check(w[gateAt - 1].opcode == Opcode.NOP) { "the widget gate is not preceded by the label-holding nop" }
            check(w[widgetTarget].opcode == Opcode.RETURN_OBJECT) { "the widget gate does not jump to the return" }
            val mask = w[widgetTarget - 1] as FiveRegisterInstruction
            check(mask.registerD == (w[widgetTarget] as OneRegisterInstruction).registerA) { "maskWidgetRow does not get the returned RemoteViews" }
            val toReturn = w.indices.filter { w[it] is OffsetInstruction && w[it].opcode !in switches && w.branchTarget(it) == widgetTarget }
            check(toReturn == listOf(gateAt + 3)) { "branches skip the widget gate: $toReturn" }
            val stockWidget = stockByType.getValue(widget.definingClass).methods.single { it.name == widget.name && it.params() == widget.params() }
            check(w.filterIndexed { i, _ -> i < gateAt - 1 || i >= widgetTarget }.opcodesWithoutNops() == stockWidget.instructions().opcodesWithoutNops()) {
                "the widget row builder changed outside the gate"
            }
        }

        fun assertComposeRowsMasked(): ClassDef {
            // 4b. Compose rows: found like the patch does, by the toString constant of the row model.
            val rowModels = byType.values.filter { c ->
                c.methods.any { m -> m.name == "toString" && m.params().isEmpty() && m.strings().any { it.startsWith("EventRowModel(eventId=") } }
            }
            check(rowModels.size == 1) { "${rowModels.size} classes with an EventRowModel toString, expected one" }
            val rowModel = rowModels.single()
            val ctor = rowModel.methods.single { it.name == "<init>" }
            val ctorInsns = ctor.instructions()
            val ctorStock = stockByType.getValue(rowModel.type).methods.single { it.name == "<init>" }.instructions()
            val maskCall = ctorInsns[0]
            check(maskCall.opcode == Opcode.INVOKE_STATIC_RANGE && maskCall.callsHelper("maskRow") &&
                maskCall.methodRef()!!.let { it.returnType == "Ljava/lang/Object;" && it.parameterTypes.map(CharSequence::toString) == listOf("I") + List(4) { "Ljava/lang/Object;" } } &&
                (maskCall as RegisterRangeInstruction).startRegister == ctor.parameterRegister(1) && maskCall.registerCount == 5
            ) { "the row model constructor does not start with maskRow(p1 .. p5); got ${maskCall.opcode} ${maskCall.methodRef()}" }
            val statusReg = ctor.parameterRegister(3)
            check(ctorInsns[1].opcode == Opcode.MOVE_RESULT_OBJECT && (ctorInsns[1] as OneRegisterInstruction).registerA == statusReg) {
                "maskRow's result does not go to p3 (the status text)"
            }
            val cast = ctorInsns[2]
            check(cast.opcode == Opcode.CHECK_CAST && (cast as OneRegisterInstruction).registerA == statusReg &&
                ((cast as ReferenceInstruction).reference as TypeReference).type == ctor.parameterTypes[2].toString()
            ) { "p3 is not cast back to the RowText type: ${cast.opcode}" }
            check(ctorInsns.drop(3).opcodesWithoutNops() == ctorStock.opcodesWithoutNops()) { "the row model constructor changed after the hook" }
            check(ctor.params().let { it.size == 11 && it[0] == "I" && it[1] == it[2] && it[3] == it[4] }) { "row model constructor shape: ${ctor.params()}" }
            return rowModel
        }

        fun assertRowMapperNotesEvent(rowModel: ClassDef) {
            // The mapper notes the Event right before the row model's new-instance. The Event register is
            // no longer the row register; the note reads the register that survived from the Event call.
            val notes = byType.values.flatMap { it.methods }.filter { m -> m.instructions().any { it.callsHelper("noteEvent") } }
            check(notes.size == 1) { "${notes.size} methods call SpoilerFree.noteEvent, expected one (the row mapper)" }
            val mapper = notes.single()
            val m = mapper.instructions()
            val noteAt = m.indexOfFirst { it.callsHelper("noteEvent") }
            check(m.count { it.callsHelper("noteEvent") } == 1) { "the mapper calls noteEvent more than once" }
            val note = m[noteAt]
            val created = m[noteAt + 1]
            check(note.opcode == Opcode.INVOKE_STATIC && (note as FiveRegisterInstruction).registerCount == 1 &&
                created.opcode == Opcode.NEW_INSTANCE && ((created as ReferenceInstruction).reference as TypeReference).type == rowModel.type
            ) { "noteEvent is not right before the row model's new-instance: ${created.opcode}" }
            val eventUse = (noteAt - 1 downTo 0).first { m[it].methodRef() != null && (m[it] as? FiveRegisterInstruction)?.let { c -> c.registerCount > 0 && c.registerC == note.registerC } == true }
            check(m[eventUse].methodRef()!!.let { it.definingClass == "Lcom/sofascore/model/mvvm/model/Event;" || it.parameterTypes.firstOrNull()?.toString() == "Lcom/sofascore/model/mvvm/model/Event;" }) {
                "the register noteEvent reads does not carry an Event (last use ${m[eventUse].methodRef()})"
            }
            check(m.drop(noteAt + 1).any { it.opcode == Opcode.INVOKE_DIRECT_RANGE && it.methodRef()?.let { c -> c.definingClass == rowModel.type && c.name == "<init>" } == true }) {
                "the mapper no longer calls the row model constructor after noteEvent"
            }
            val jumpsTo = { target: Int -> m.indices.filter { m[it] is OffsetInstruction && m[it].opcode !in switches && m.branchTarget(it) == target } }
            check(jumpsTo(noteAt).isEmpty() && jumpsTo(noteAt + 1).isEmpty()) {
                "a branch enters the row model's new-instance block: ${jumpsTo(noteAt)} / ${jumpsTo(noteAt + 1)}"
            }
            // The stock mapper is otherwise unchanged (one added instruction).
            val stockMapper = stockByType.getValue(mapper.definingClass).methods.single { it.name == mapper.name && it.params() == mapper.params() }
            check(m.filterIndexed { i, _ -> i != noteAt }.opcodesWithoutNops() == stockMapper.instructions().opcodesWithoutNops()) { "the row mapper changed outside the noteEvent hook" }
        }

        fun assertScoreDecision() {
            // Full time (2026-11-22): the merged extension routes every score hook through the shared
            // decision, which reads the status type and the keep-final-hidden option.
            val pure = helperMethod("hidesScore", listOf("Z", "Z", "Ljava/lang/String;", "Z"), "Z")
            val statusType = helperMethod("statusType", listOf("Ljava/lang/Object;"), "Ljava/lang/String;")
            // Fail-closed change (2026-11-24): the decision for a marked match lives in markedHides (which also
            // reads the keep-final option through a Flag), so the checks follow calls, SpoilerFree field reads
            // and SpoilerFree inner classes transitively instead of looking at one method body.
            val helperPrefix = SPOILER_FREE.removeSuffix(";")
            fun Method.reachable(): List<Method> {
                val seen = LinkedHashSet<Method>()
                fun visit(m: Method) {
                    if (!seen.add(m)) return
                    m.instructions().forEach { insn ->
                        val ref = (insn as? ReferenceInstruction)?.reference
                        val owner = when (ref) {
                            is MethodReference -> ref.definingClass
                            is FieldReference -> ref.definingClass
                            is TypeReference -> ref.type
                            else -> null
                        }
                        if (owner == null || !(owner == SPOILER_FREE || owner.startsWith("$helperPrefix\$"))) return@forEach
                        val cls = byType[owner] ?: return@forEach
                        when (ref) {
                            is MethodReference -> cls.methods.filter { it.name == ref.name && it.params() == ref.parameterTypes.map(CharSequence::toString) && it.returnType == ref.returnType }
                                .forEach(::visit)
                            is FieldReference -> cls.methods.filter { it.name == "<clinit>" }.forEach(::visit)
                            else -> cls.methods.forEach(::visit)
                        }
                    }
                }
                visit(this)
                return seen.toList()
            }
            fun Method.reaches(target: Method) = reachable().any { it.callsMethod(target) }
            fun Method.reachedStrings() = reachable().flatMap { it.strings() }
            val markedHides = helper.methods.filter { it.name == "markedHides" && it.returnType == "Z" }
            check(markedHides.isNotEmpty()) { "SpoilerFree.markedHides is missing" }
            // The marked-match decision itself: pure rule, status type and keep-final option, all on its path.
            check(markedHides.any { it.callsMethod(pure) && it.callsMethod(statusType) }) { "markedHides does not use the pure decision and the status" }
            check(markedHides.any { SPOILER_KEEP_FINAL_HIDDEN.id in it.reachedStrings() }) { "markedHides does not read ${SPOILER_KEEP_FINAL_HIDDEN.id}" }
            // Every score hook reaches that decision.
            check(decision.reaches(pure) && decision.reaches(statusType)) { "hidesScore(Object) does not reach the pure decision and the status" }
            check(SPOILER_KEEP_FINAL_HIDDEN.id in decision.reachedStrings()) { "hidesScore(Object) does not reach ${SPOILER_KEEP_FINAL_HIDDEN.id}" }
            check(decision.callsMethod(markedHides.first { it.params().size == 3 })) { "hidesScore(Object) does not decide through markedHides" }
            check("getStatusType" in statusType.strings()) { "statusType does not call Event.getStatusType" }
            val noteEvent = helperMethod("noteEvent", listOf("Ljava/lang/Object;"), "V")
            check(noteEvent.reaches(pure) && noteEvent.reaches(statusType) && SPOILER_KEEP_FINAL_HIDDEN.id in noteEvent.reachedStrings()) {
                "noteEvent does not decide with the status and the keep-final-hidden option"
            }
            check(noteEvent.callsMethod(markedHides.first { it.params().size == 3 })) { "noteEvent does not decide through markedHides" }
            check(helperMethod("markRow", listOf("Landroid/view/View;", "Ljava/lang/Object;"), "V").callsMethod(decision)) { "markRow does not use hidesScore(Object)" }
            check(helperMethod("maskWidgetRow", listOf(CONTEXT, "Landroid/widget/RemoteViews;", "Ljava/lang/Object;"), "V").callsMethod(decision)) {
                "maskWidgetRow does not use hidesScore(Object)"
            }
            check(byType.getValue("Lcom/sofascore/model/mvvm/model/Event;").methods.any { it.name == "getStatusType" && it.params().isEmpty() && it.returnType == "Ljava/lang/String;" }) {
                "Event.getStatusType()String is gone"
            }
        }

        fun assertPushRule() {
            // 1. Pushes (2026-11-22): the Bundle entry point uses the pure push rule with the keep-final option.
            val pushRule = helperMethod("blocksPush", listOf("Ljava/lang/String;", "${SPOILER_FREE.removeSuffix(";")}\$Marks;", "Z"), "Z")
            val pushEntry = helperMethod("blocksPush", listOf("Landroid/os/Bundle;"), "Z")
            check(pushEntry.callsMethod(pushRule) && SPOILER_KEEP_FINAL_HIDDEN.id in pushEntry.strings()) { "blocksPush(Bundle) does not use the push rule and the keep-final option" }
            check("finish" in helper.methods.flatMap { it.strings() } && "icon" in pushRule.strings()) { "the push rule does not read the icon" }
        }

        fun assertMatchHeaderMasked() {
            // 6. Match page header (2026-11-22): found like the patch does, the FrameLayout base with setResultView and
            // the abstract setEvent(Event). Every concrete setEvent below it starts with onHeader(p0, p1), the base's
            // setResultView with onResultView(p0, p1), and setFootballGoals with its gate and hidesHeaderGoals.
            val event = "Lcom/sofascore/model/mvvm/model/Event;"
            val bases = byType.values.filter { c ->
                c.superclass == "Landroid/widget/FrameLayout;" &&
                    c.methods.any { it.name == "setResultView" && it.params() == listOf("Landroid/view/ViewGroup;") } &&
                    c.methods.any { it.name == "setEvent" && it.params() == listOf(event) && AccessFlags.ABSTRACT.isSet(it.accessFlags) }
            }
            check(bases.size == 1) { "${bases.size} match header base classes, expected one" }
            val base = bases.single()
            fun below(type: String): Boolean {
                var current = byType[type]?.superclass
                while (current != null) {
                    if (current == base.type) return true
                    current = byType[current]?.superclass
                }
                return false
            }
            val headerSetEvents = byType.values.filter { below(it.type) }.flatMap { c ->
                c.methods.filter { it.name == "setEvent" && it.params() == listOf(event) && it.returnType == "V" && it.implementation != null }
            }
            // 26.11.09: uq1 (football and the generic sports), fvm (tennis), gzo (volleyball), ss3 (chat).
            check(headerSetEvents.size == 4) { "${headerSetEvents.size} concrete header setEvent methods, expected 4: ${headerSetEvents.map { it.definingClass }}" }
            headerSetEvents.forEach { assertRangeHook(it, "onHeader", 2) }
            assertRangeHook(base.methods.single { it.name == "setResultView" }, "onResultView", 2)
            val (goals, stockGoals) = byType.values.filter { below(it.type) }.flatMap { c -> c.methods.filter { it.name == "setFootballGoals" } }.single().let { m ->
                m to stockByType.getValue(m.definingClass).methods.single { it.name == m.name && it.params() == m.params() }
            }
            assertHook(goals, stockGoals, SPOILER_MATCH_PAGE.id, listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID), "hidesHeaderGoals")
            val onHeader = helperMethod("onHeader", listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), "V")
            check(onHeader.callsMethod(decision) && SPOILER_MATCH_PAGE.id in onHeader.strings() && "getResultView" in onHeader.strings()) {
                "onHeader does not use hidesScore(Object), its switch and the result view"
            }
            check(base.methods.any { it.name == "getResultView" && it.params().isEmpty() && it.returnType == "Landroid/view/ViewGroup;" }) { "getResultView() is gone" }
        }

        fun assertDetailsModulesMasked() {
            // 7. Details tab (2026-11-22): the module base's setVisibility starts with moduleVisibility(p0, p1) into
            // p1; the three period score tables' (Event)V binders and the period points graph start with maskModule.
            val appMethods = byType.values.filterNot { it.type.startsWith("Lapp/template/extension/") }.flatMap { it.methods }
            val maskers = appMethods.filter { m -> m.instructions().firstOrNull()?.callsHelper("maskModule") == true }
            // 26.11.09: vhm.a, mk5.a, u75.a (one interface method) and szo.l (the graph).
            check(maskers.size == 4) { "${maskers.size} methods start with maskModule, expected 4: ${maskers.map { "${it.definingClass}->${it.name}" }}" }
            maskers.forEach { assertRangeHook(it, "maskModule", 2) }
            val tables = maskers.filter { it.params() == listOf(event) }
            check(tables.size == 3 && tables.map { byType.getValue(it.definingClass).superclass }.distinct().size == 1) { "the score tables do not share one module base" }
            check(maskers.single { it !in tables }.params() == listOf(event, "Ljava/util/List;")) { "the graph hook is not on an (Event, List) method" }
            val moduleBase = byType.getValue(byType.getValue(tables.first().definingClass).superclass!!)
            val setVisibility = moduleBase.methods.single { it.name == "setVisibility" && it.params() == listOf("I") }
            val visibilityInsns = setVisibility.instructions()
            check(visibilityInsns[0].opcode == Opcode.INVOKE_STATIC_RANGE && visibilityInsns[0].callsHelper("moduleVisibility") &&
                (visibilityInsns[0] as RegisterRangeInstruction).startRegister == setVisibility.parameterRegister(0) &&
                visibilityInsns[1].opcode == Opcode.MOVE_RESULT && (visibilityInsns[1] as OneRegisterInstruction).registerA == setVisibility.parameterRegister(1)
            ) { "the module base's setVisibility does not filter p1 through moduleVisibility" }
            val stockVisibility = stockByType.getValue(moduleBase.type).methods.single { it.name == "setVisibility" && it.params() == listOf("I") }
            check(visibilityInsns.drop(2).opcodesWithoutNops() == stockVisibility.instructions().opcodesWithoutNops()) { "setVisibility changed after the hook" }
            val maskModule = helperMethod("maskModule", listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), "V")
            check(maskModule.callsMethod(decision) && SPOILER_MATCH_PAGE.id in maskModule.strings()) {
                "maskModule does not use hidesScore(Object) and its switch"
            }
            // 8. Share modal header: a module of the same base whose (?, Event) bind starts with maskShareHeader(p0 .. p2).
            val shares = appMethods.filter { m -> m.instructions().firstOrNull()?.callsHelper("maskShareHeader") == true }
            check(shares.size == 1 && byType.getValue(shares.single().definingClass).superclass == moduleBase.type && shares.single().params().last() == event) {
                "expected one share header bind starting with maskShareHeader, found ${shares.map { it.definingClass }}"
            }
            assertRangeHook(shares.single(), "maskShareHeader", 3)
            check(helperMethod("maskShareHeader", List(3) { "Ljava/lang/Object;" }, "V").callsMethod(maskModule)) { "maskShareHeader does not use maskModule" }
        }

        fun assertTabsDropped() {
            // 9. The tab builder: found by the AI tab's preference keys and the EventHeadData component calls.
            val builders = appMethods.filter { m ->
                m.strings().containsAll(listOf("DEV_MODE_SHORTEN_AI_RELEVANCE", "PREF_AI_TAB_OPEN_COUNT")) &&
                    m.instructions().any { it.methodRef()?.let { c -> c.definingClass == "Lcom/sofascore/model/mvvm/model/EventHeadData;" && c.name == "component1" } == true }
            }
            check(builders.size == 1) { "${builders.size} match tab builders, expected one" }
            val builder = builders.single()
            val b = builder.instructions()
            val activityCast = b.single { it.opcode == Opcode.CHECK_CAST && ((it as ReferenceInstruction).reference as TypeReference).type == EVENT_ACTIVITY }
            val activity = (activityCast as OneRegisterInstruction).registerA
            val component1 = b.indexOfFirst { it.methodRef()?.name == "component1" && it.methodRef()?.definingClass == "Lcom/sofascore/model/mvvm/model/EventHeadData;" }
            val note = b[component1 + 2] as FiveRegisterInstruction
            check(b[component1 + 2].callsHelper("onHeadData") && note.registerCount == 2 && note.registerC == activity &&
                note.registerD == (b[component1 + 1] as OneRegisterInstruction).registerA
            ) { "the tab builder does not hand the activity and component1()'s Event to onHeadData right after it" }
            val filter = b.indexOfFirst { it.callsHelper("filterTabs") }
            val setTabs = b[filter + 1]
            check(filter > component1 && b.count { it.callsHelper("filterTabs") } == 1 && setTabs.opcode == Opcode.INVOKE_VIRTUAL &&
                setTabs.methodRef()!!.let { it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;") } &&
                (b[filter] as FiveRegisterInstruction).let { it.registerC == activity && it.registerD == (setTabs as FiveRegisterInstruction).registerD }
            ) { "filterTabs(activity, tabs) is not right before the tab list call" }
            check(b.jumpsTo(filter + 1).isEmpty()) { "branches into the tab list call skip filterTabs" }
            assertOnlyAdded(builder, listOf(component1 + 2, filter), "the tab builder")
        }

        fun assertHiddenTabsNotOpenable() {
            // navigateToTab: the method with the shared guard asks blocksTab(tab, activity) right after the activity cast.
            val navs = callers("blocksTab")
            check(navs.size == 1 && navs.single().instructions().any { it.methodRef()?.name == "isEventTabHidden" }) {
                "blocksTab is called by ${navs.map { it.definingClass }}, expected the navigateToTab lambda with the shared guard"
            }
            val n = navs.single().instructions()
            val ask = n.indexOfFirst { it.callsHelper("blocksTab") }
            val navActivity = n[ask - 1]
            check(navActivity.opcode == Opcode.CHECK_CAST && ((navActivity as ReferenceInstruction).reference as TypeReference).type == EVENT_ACTIVITY &&
                (n[ask] as FiveRegisterInstruction).registerD == (navActivity as OneRegisterInstruction).registerA &&
                n[ask + 1].opcode == Opcode.MOVE_RESULT && n[ask + 2].opcode == Opcode.IF_EQZ &&
                n[ask + 3].fieldRef()?.name == "FALSE" && n[ask + 4].opcode == Opcode.RETURN_OBJECT
            ) { "the navigateToTab blocksTab check is malformed: ${n.subList(ask - 1, ask + 5).map { it.opcode }}" }
            val tabRegister = n.indices.filter { i -> i < ask && n[i].opcode == Opcode.CHECK_CAST && n[i + 1].methodRef()?.name == "isEventTabHidden" }
                .single().let { (n[it] as OneRegisterInstruction).registerA }
            check((n[ask] as FiveRegisterInstruction).registerC == tabRegister) { "blocksTab does not get the tab the guard checks" }
            check(n.branchTarget(ask + 2) == ask + 5) { "the blocksTab check does not fall through to the stock code right after its return" }
            val guardAt = n.indexOfFirst { it.methodRef()?.name == "isEventTabHidden" }
            assertOnlyAdded(navs.single(), (guardAt until guardAt + 5) + (ask until ask + 5), "navigateToTab")
        }

        fun assertIncidentsHidden() {
            // 10. Incidents: the fill method starts with iget Context (p0), incidents(Context, p1), move-result p1.
            val fills = appMethods.filter { m -> m.instructions().getOrNull(1)?.callsHelper("incidents") == true }
            check(fills.size == 1 && callers("incidents").size == 1) { "expected one incidents fill hook, found ${fills.map { it.definingClass }}" }
            val fill = fills.single()
            val f = fill.instructions()
            check(fill.params().let { it.size == 5 && it[0] == "Ljava/util/List;" && it[3] == "Z" && it[4] == "Ljava/lang/Long;" }) { "the incidents fill has the parameters ${fill.params()}" }
            check(f[0].opcode == Opcode.IGET_OBJECT && f[0].fieldRef()?.type == CONTEXT && (f[0] as TwoRegisterInstruction).registerB == fill.parameterRegister(0) &&
                (f[1] as FiveRegisterInstruction).let { it.registerCount == 2 && it.registerC == (f[0] as OneRegisterInstruction).registerA && it.registerD == fill.parameterRegister(1) } &&
                f[2].opcode == Opcode.MOVE_RESULT_OBJECT && (f[2] as OneRegisterInstruction).registerA == fill.parameterRegister(1)
            ) { "the incidents fill does not start with incidents(adapter Context, p1) into p1" }
            assertOnlyAdded(fill, listOf(0, 1, 2), "the incidents fill")
            // The period groupings: every (ArrayList, Event)LinkedHashMap override starts with clearIfHidden(p1 .. p2).
            val groupings = appMethods.filter { m -> m.instructions().firstOrNull()?.callsHelper("clearIfHidden") == true }
            check(groupings.size == 2 && groupings.all { it.params() == listOf("Ljava/util/ArrayList;", event) && it.returnType == "Ljava/util/LinkedHashMap;" }) {
                "expected the two period incident groupings (26.11.09: uv7.K, uzo.K), found ${groupings.map { "${it.definingClass}->${it.name}" }}"
            }
            groupings.forEach { m ->
                val first = m.instructions().first()
                check(first.opcode == Opcode.INVOKE_STATIC_RANGE && (first as RegisterRangeInstruction).startRegister == m.parameterRegister(1) && first.registerCount == 2) {
                    "${m.definingClass}->${m.name} does not start with clearIfHidden(p1 .. p2)"
                }
                assertOnlyAdded(m, listOf(0), "${m.definingClass}->${m.name}")
            }
        }

        fun assertShareModalIncidentsHidden() {
            // 11. The share modal: every read of its incidents getter is passed through shareIncidents(modal, list).
            val modalType = "Lcom/sofascore/results/sharemodal/match/ShareMatchDetailsModal;"
            val modal = byType.getValue(modalType)
            val getter = modal.methods.single { it.returnType == "Ljava/util/ArrayList;" && it.parameterTypes.isEmpty() && !it.isStatic() }
            check(modal.methods.count { it.returnType == event && it.parameterTypes.isEmpty() && !it.isStatic() } == 1) { "the share modal does not have one ()Event method" }
            var reads = 0
            modal.methods.forEach { m ->
                val insns = m.instructions()
                val added = mutableListOf<Int>()
                insns.indices.filter { insns[it].methodRef()?.let { c -> c.definingClass == modalType && c.name == getter.name } == true }.forEach { i ->
                    reads++
                    val list = (insns[i + 1] as OneRegisterInstruction).registerA
                    val pass = insns[i + 2] as? FiveRegisterInstruction
                    check(insns[i + 2].callsHelper("shareIncidents") && pass!!.registerC == (insns[i] as FiveRegisterInstruction).registerC && pass.registerD == list &&
                        insns[i + 3].opcode == Opcode.MOVE_RESULT_OBJECT && (insns[i + 3] as OneRegisterInstruction).registerA == list
                    ) { "$modalType->${m.name}@$i: the incidents read is not passed through shareIncidents(modal, list)" }
                    added += listOf(i + 2, i + 3)
                }
                if (added.isNotEmpty()) assertOnlyAdded(m, added, "$modalType->${m.name}")
            }
            val stockReads = stockByType.getValue(modalType).methods.sumOf { m -> m.instructions().count { it.methodRef()?.let { c -> c.definingClass == modalType && c.name == getter.name } == true } }
            check(reads == stockReads && reads > 0 && callers("shareIncidents").sumOf { m -> m.instructions().count { it.callsHelper("shareIncidents") } } == reads) {
                "$reads of the $stockReads share incident reads are passed through shareIncidents"
            }
        }

        fun assertSearchResultsMasked() {
            // 12. Search results: the (binding, I, Event)V row binder masks the binding's score view before its return.
            val searches = callers("maskSearchScore")
            check(searches.size == 1) { "${searches.size} methods call maskSearchScore, expected one (the search row)" }
            val search = searches.single()
            val s = search.instructions()
            check(search.params().let { it.size == 3 && it[1] == "I" && it[2] == event } && search.returnType == "V") { "the search row has the shape ${search.params()}" }
            val ret = s.indexOfFirst { it.opcode == Opcode.RETURN_VOID }
            check(s.count { it.opcode == Opcode.RETURN_VOID } == 1 && s[ret - 1].callsHelper("maskSearchScore")) { "maskSearchScore is not right before the single return" }
            val viewField = s[ret - 3].fieldRef()
            check(s[ret - 4].opcode == Opcode.MOVE_OBJECT_FROM16 && (s[ret - 4] as TwoRegisterInstruction).registerB == search.parameterRegister(1) &&
                s[ret - 3].opcode == Opcode.IGET_OBJECT && viewField?.definingClass == search.params()[0] &&
                s[ret - 2].opcode == Opcode.MOVE_OBJECT_FROM16 && (s[ret - 2] as TwoRegisterInstruction).registerB == search.parameterRegister(3) &&
                (s[ret - 1] as FiveRegisterInstruction).let { it.registerC == (s[ret - 3] as OneRegisterInstruction).registerA && it.registerD == (s[ret - 2] as OneRegisterInstruction).registerA }
            ) { "maskSearchScore does not get the binding's score view and p3 (the Event)" }
            // The masked view is the one the row casts to TextView and fills with the formatted result.
            val stockSearch = stockOf(search).instructions()
            val format = stockSearch.indexOfFirst { it.methodRef()?.let { c -> c.definingClass == "Ljava/lang/String;" && c.name == "format" } == true }
            val scoreText = (format until stockSearch.size).first { stockSearch[it].methodRef()?.name == "setText" }
            val scoreView = (stockSearch[scoreText] as FiveRegisterInstruction).registerC
            val scoreRead = (scoreText - 1 downTo 0).first { stockSearch[it].opcode == Opcode.IGET_OBJECT && (stockSearch[it] as OneRegisterInstruction).registerA == scoreView }
            check(stockSearch[scoreRead].fieldRef() == viewField) { "maskSearchScore gets ${viewField}, the score text is set on ${stockSearch[scoreRead].fieldRef()}" }
            check(s.jumpsTo(ret).isEmpty()) { "branches skip the search row hook" }
            assertOnlyAdded(search, (ret - 4 until ret).toList(), "the search row")
        }

        fun assertHelperDecisions() {
            // The helpers: one page decision for the page surfaces, the shared decision for the rest.
            check(matchPageHides.calls("hidesScore") && SPOILER_MATCH_PAGE.id in matchPageHides.strings() && matchPageHides.calls("statusType")) {
                "matchPageHides does not use the match page switch, hidesScore and the status"
            }
            check(helperMethod("pageHides", listOf(obj), "Z").calls("matchPageHides")) { "pageHides does not use matchPageHides" }
            check(helperMethod("filterTabs", listOf(obj, "Ljava/util/List;"), "V").calls("pageHides")) { "filterTabs does not use pageHides" }
            check(helperMethod("blocksTab", listOf("Ljava/lang/Enum;", obj), "Z").calls("pageHides")) { "blocksTab does not use pageHides" }
            check(helperMethod("incidents", listOf(CONTEXT, "Ljava/util/List;"), "Ljava/util/List;").calls("pageHides")) { "incidents does not use pageHides" }
            check(helperMethod("clearIfHidden", listOf("Ljava/util/ArrayList;", obj), "V").calls("matchPageHides")) { "clearIfHidden does not use matchPageHides" }
            check(helperMethod("shareIncidents", listOf(obj, "Ljava/util/ArrayList;"), "Ljava/util/ArrayList;").calls("matchPageHides")) { "shareIncidents does not use matchPageHides" }
            val maskSearch = helperMethod("maskSearchScore", listOf(obj, obj), "V")
            check(maskSearch.calls("hidesScore") && SPOILER_LISTS.id in maskSearch.strings()) { "maskSearchScore does not use hidesScore and the list switch" }
            check(SPOILER_FREE_MODE.id in helperMethod("onHeadData", listOf(obj, obj), "V").strings()) { "onHeadData does not read the master switch" }
            val tabNames = helper.methods.flatMap { it.strings() }.toSet()
            check(tabNames.containsAll(SPOILER_TAB_NAMES)) { "SpoilerFree does not drop the tabs ${SPOILER_TAB_NAMES - tabNames}" }
            // Phase 6 (2026-12-14): Standings and Knockout are dropped too, and the module filter's decision
            // follows the full-time rule (markedHides: not over, or final scores kept hidden).
            check(tabNames.containsAll(listOf("STANDINGS", "CUP_TREE")) && SPOILER_TAB_NAMES.containsAll(listOf("STANDINGS", "CUP_TREE"))) {
                "the STANDINGS and CUP_TREE tabs are not dropped"
            }
            check(helperMethod("marksPage", listOf(obj, obj), "Z").calls("markedHides")) { "marksPage does not apply the full-time rule (markedHides)" }
        }

        fun assertHighlightBannerHidden() {
            // 13. The Details media highlight banner: right before the block's requireContext() (just after the
            // banner's null check), hidesMediaBanner(fragment) -> the requireContext() result register -> if-nez
            // to the null check's own target, so a hidden page skips the bind and the adapter add.
            fun Instruction.callsBanner() = methodRef()?.let { it.definingClass == DETAIL_MODULES && it.name == "hidesMediaBanner" } == true
            val bannerHosts = appMethods.filter { m -> m.instructions().any { it.callsBanner() } }
            check(bannerHosts.size == 1 && bannerHosts.single().definingClass == "Lcom/sofascore/results/event/details/EventDetailsFragment;") {
                "hidesMediaBanner is called from ${bannerHosts.map { "${it.definingClass}->${it.name}" }}, expected one EventDetailsFragment method"
            }
            val bannerHost = bannerHosts.single()
            val bh = bannerHost.instructions()
            val k = bh.indexOfFirst { it.callsBanner() }
            check(bh.count { it.callsBanner() } == 1) { "the banner hook is emitted more than once" }
            val stockB = stockOf(bannerHost).instructions()
            check(stockB[k].methodRef()?.let { it.definingClass == "Landroidx/fragment/app/Fragment;" && it.name == "requireContext" } == true &&
                stockB[k - 1].opcode == Opcode.IF_EQZ && stockB[k + 1].opcode == Opcode.MOVE_RESULT_OBJECT
            ) { "the banner hook is not right before the stock requireContext() that follows the banner's null check" }
            val fragmentReg = (stockB[k] as FiveRegisterInstruction).registerC
            val scratchReg = (stockB[k + 1] as OneRegisterInstruction).registerA
            val skipTo = stockB.branchTarget(k - 1)
            check((k until skipTo).any { stockB[it].methodRef()?.parameterTypes?.map(CharSequence::toString) ==
                listOf(CONTEXT, "Lcom/sofascore/model/mvvm/IRecent;", "Lcom/sofascore/model/network/response/MediaHighlightSummaryResponse;") }
            ) { "the skipped block does not build the media highlight banner" }
            check((bh[k] as RegisterRangeInstruction).let { it.startRegister == fragmentReg && it.registerCount == 1 } &&
                bh[k + 1].opcode == Opcode.MOVE_RESULT && (bh[k + 1] as OneRegisterInstruction).registerA == scratchReg &&
                bh[k + 2].opcode == Opcode.IF_NEZ && (bh[k + 2] as OneRegisterInstruction).registerA == scratchReg &&
                bh[k + 3].methodRef()?.name == "requireContext"
            ) { "the banner hook does not pass the fragment v$fragmentReg and test v$scratchReg (the requireContext() result register)" }
            check(bh.branchTarget(k + 2) == bh.branchTarget(k - 1) && bh.branchTarget(k - 1) == skipTo + 3) {
                "the banner hook does not jump to the null check's own target"
            }
            // The scratch is dead at the target: written before any read on every stock path from there
            // (26.11.30 straight-line; 26.12.07 the next module's null check branches first).
            check(stockOf(bannerHost).registerDeadAt(scratchReg, skipTo)) {
                "v$scratchReg may be read after the banner skip target before it is written"
            }
            check(stockB.jumpsTo(k).isEmpty()) { "branches land on the banner hook site" }
            assertOnlyAdded(bannerHost, listOf(k, k + 1, k + 2), "the media banner block")
            val bannerHelper = byType.getValue(DETAIL_MODULES).methods.single { it.name == "hidesMediaBanner" && it.params() == listOf(obj) && it.returnType == "Z" }
            check(bannerHelper.calls("matchPageHides") && bannerHelper.calls("pageHides")) { "hidesMediaBanner does not use the match page rule" }
        }

        fun assertEsportsBlockHidden() {
            // 15. The Details esports block (2026-12-21): right after the stock series length check (the first
            // if-gt after ESportsEvent.getBestOf, following EsportsGamesResponse.getGames), hidesEsportsSeries(the
            // getBestOf receiver) -> a scratch dead on both paths -> if-nez to the check's own target, past every
            // game row; found the way the patch finds it, in the only method that reads the games and the best-of.
            fun Instruction.callsEsports() = callsHelper("hidesEsportsSeries")
            val esportsHosts = appMethods.filter { m -> m.instructions().any { it.callsEsports() } }
            check(esportsHosts.size == 1) { "hidesEsportsSeries is called from ${esportsHosts.map { "${it.definingClass}->${it.name}" }}, expected one method" }
            val esportsHost = esportsHosts.single()
            val eh = esportsHost.instructions()
            val ek = eh.indexOfFirst { it.callsEsports() }
            check(eh.count { it.callsEsports() } == 1) { "the esports hook is emitted more than once" }
            val stockE = stockOf(esportsHost).instructions()
            val gamesRead = stockE.indexOfFirst { it.methodRef()?.let { c -> c.definingClass == "Lcom/sofascore/model/newNetwork/EsportsGamesResponse;" && c.name == "getGames" } == true }
            val bestOfAt = (gamesRead + 1 until stockE.size).firstOrNull { stockE[it].methodRef()?.let { c -> c.definingClass == "Lcom/sofascore/model/mvvm/model/ESportsEvent;" && c.name == "getBestOf" } == true }
            check(gamesRead >= 0 && bestOfAt != null) { "the esports hook host does not read the games and then the best-of" }
            val lengthCheck = (bestOfAt!! + 1 until stockE.size).first { stockE[it].opcode == Opcode.IF_GT }
            check(ek == lengthCheck + 1) { "the esports hook is at $ek, not right after the series length check at $lengthCheck" }
            val matchReg = (stockE[bestOfAt] as FiveRegisterInstruction).registerC
            check((bestOfAt + 1..lengthCheck).none { (stockE[it] as? OneRegisterInstruction)?.registerA == matchReg && stockE[it].opcode.setsRegister() }) {
                "the match v$matchReg is overwritten before the series length check"
            }
            val esportsSkip = stockE.branchTarget(lengthCheck)
            check((lengthCheck until esportsSkip).count { i ->
                stockE[i].opcode == Opcode.INVOKE_DIRECT && stockE[i].methodRef()?.let { it.name == "<init>" && it.parameterTypes.any { p -> p.toString() == "Lcom/sofascore/model/newNetwork/EsportsGame;" } } == true
            } >= 2) { "the skipped block does not build the game rows" }
            val esportsScratch = (eh[ek + 1] as OneRegisterInstruction).registerA
            check((eh[ek] as FiveRegisterInstruction).let { it.registerCount == 1 && it.registerC == matchReg } &&
                eh[ek].methodRef()!!.let { it.parameterTypes.map(CharSequence::toString) == listOf(obj) && it.returnType == "Z" } &&
                eh[ek + 1].opcode == Opcode.MOVE_RESULT && esportsScratch != matchReg &&
                eh[ek + 2].opcode == Opcode.IF_NEZ && (eh[ek + 2] as OneRegisterInstruction).registerA == esportsScratch
            ) { "the esports hook does not pass the match v$matchReg and test its result" }
            check(eh.branchTarget(ek + 2) == eh.branchTarget(lengthCheck) && eh.branchTarget(lengthCheck) == esportsSkip + 3) {
                "the esports hook does not jump to the series length check's own target"
            }
            check(stockOf(esportsHost).registerDeadAt(esportsScratch, ek) && stockOf(esportsHost).registerDeadAt(esportsScratch, esportsSkip)) {
                "v$esportsScratch may be read after the esports hook or its target before it is written"
            }
            check(stockE.jumpsTo(ek).isEmpty()) { "branches land on the esports hook site" }
            assertOnlyAdded(esportsHost, listOf(ek, ek + 1, ek + 2), "the esports Details block")
            val esportsHelper = helperMethod("hidesEsportsSeries", listOf(obj), "Z")
            check(esportsHelper.calls("matchPageHides") && SPOILER_FREE_MODE.id in esportsHelper.strings()) {
                "hidesEsportsSeries does not use the master switch and the match page rule"
            }
        }

        fun assertPointByPointHidden() {
            // 16. Point by point (2026-12-24): the only reader of the list that does not walk its sets passes the
            // list and the coroutine's match to pointByPoint right after the read, result in the same register.
            val pointResponse = "Lcom/sofascore/model/newNetwork/PointByPointResponse;"
            fun Instruction.readsPoints() = methodRef()?.let { it.definingClass == pointResponse && it.name == "getPointByPoint" } == true
            val pointReaders = appMethods.filter { m -> m.instructions().any { it.readsPoints() } }
            check(pointReaders.size == 2) { "${pointReaders.size} methods read the point-by-point list, expected the loader and the team swap" }
            val pointHosts = callers("pointByPoint")
            check(pointHosts.size == 1 && pointHosts.single() in pointReaders) { "pointByPoint is called from ${pointHosts.map { "${it.definingClass}->${it.name}" }}, expected the loader" }
            val pointHost = pointHosts.single()
            check((pointReaders - pointHost).single().instructions().any { it.methodRef()?.definingClass == "Lcom/sofascore/model/newNetwork/SetPP;" }) {
                "the unhooked reader of the point-by-point list is not the team swap"
            }
            val ph = pointHost.instructions()
            val pk = ph.indexOfFirst { it.callsHelper("pointByPoint") }
            check(ph.count { it.callsHelper("pointByPoint") } == 1 && ph[pk - 2].readsPoints() && ph[pk - 1].opcode == Opcode.MOVE_RESULT_OBJECT) {
                "the point-by-point hook is not right after the single read of the list"
            }
            val stockP = stockOf(pointHost).instructions()
            val pointList = (ph[pk - 1] as OneRegisterInstruction).registerA
            val eventLoad = stockP.indices.single { stockP[it].opcode == Opcode.IGET_OBJECT && stockP[it].fieldRef()?.type == event }
            val pointMatch = (stockP[eventLoad] as OneRegisterInstruction).registerA
            val request = (pk - 1 downTo 0).first { event in stockP[it].methodRef()?.parameterTypes.orEmpty().map(CharSequence::toString) }
            check(eventLoad < stockP.indexOfFirst { it.opcode in switches } && (stockP[request] as FiveRegisterInstruction).registerD == pointMatch &&
                (request until pk).none { stockP[it].opcode.setsRegister() && (stockP[it] as? OneRegisterInstruction)?.registerA == pointMatch }
            ) { "v$pointMatch is not the match the point-by-point list was requested for" }
            check((ph[pk] as FiveRegisterInstruction).let { it.registerCount == 2 && it.registerC == pointList && it.registerD == pointMatch } &&
                ph[pk + 1].opcode == Opcode.MOVE_RESULT_OBJECT && (ph[pk + 1] as OneRegisterInstruction).registerA == pointList
            ) { "the point-by-point hook does not pass the list v$pointList and the match v$pointMatch and keep the result" }
            check(stockP.jumpsTo(pk).isEmpty()) { "branches land on the point-by-point hook site" }
            assertOnlyAdded(pointHost, listOf(pk, pk + 1), "the point-by-point loader")
            val pointHelper = helperMethod("pointByPoint", listOf("Ljava/util/List;", obj), "Ljava/util/List;")
            check(pointHelper.calls("matchPageHides") && pointHelper.calls("incidentsFor") && SPOILER_FREE_MODE.id in pointHelper.strings()) {
                "pointByPoint does not use the master switch and the match page rule"
            }
        }

        fun assertStandingsHidden() {
            // 14. Standings (phase 7, 2026-12-15): StandingsResponse.getStandings passes its stock list register
            // and p0 to SpoilerStandings.standings and returns the result in the same register; nothing else
            // in the app calls the helper, and the getter is the only reader of the table list field.
            val standingsType = "Lcom/sofascore/model/newNetwork/StandingsResponse;"
            val standingsHelperClass = "Lapp/template/extension/sofascore/SpoilerStandings;"
            val list = "Ljava/util/List;"
            fun Instruction.callsStandings(name: String) = methodRef()?.let { it.definingClass == standingsHelperClass && it.name == name } == true
            val getStandings = byType.getValue(standingsType).methods.single { it.name == "getStandings" && it.params().isEmpty() && it.returnType == list }
            val gs = getStandings.instructions()
            val stockGs = stockOf(getStandings).instructions()
            val stockRead = stockGs.indexOfFirst { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.definingClass == standingsType }
            val stockReturn = stockGs.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
            val listReg = (stockGs[stockReturn] as OneRegisterInstruction).registerA
            check(stockRead >= 0 && (stockGs[stockRead] as TwoRegisterInstruction).registerA == listReg) { "stock getStandings does not return its table list field" }
            val h = gs.indexOfFirst { it.callsStandings("standings") }
            check(gs.count { it.callsStandings("standings") } == 1 && h > stockRead) { "getStandings does not call SpoilerStandings.standings once after the field read" }
            check(gs[h].methodRef()!!.let { it.parameterTypes.map(CharSequence::toString) == listOf(list, obj) && it.returnType == list } &&
                (gs[h] as FiveRegisterInstruction).let { it.registerCount == 2 && it.registerC == listReg && it.registerD == getStandings.parameterRegister(0) } &&
                gs[h + 1].opcode == Opcode.MOVE_RESULT_OBJECT && (gs[h + 1] as OneRegisterInstruction).registerA == listReg &&
                gs[h + 2].opcode == Opcode.RETURN_OBJECT && (gs[h + 2] as OneRegisterInstruction).registerA == listReg
            ) { "the standings hook does not pass the stock list v$listReg and p0 and return the filtered list" }
            assertOnlyAdded(getStandings, listOf(h, h + 1), "getStandings")
            check(appMethods.count { m -> m.instructions().any { it.callsStandings("standings") } } == 1) { "SpoilerStandings.standings has other app callers" }
            val tableField = stockGs[stockRead].fieldRef()!!
            val fieldReaders = byType.getValue(standingsType).methods.filter { m ->
                m.instructions().any { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.let { f -> f.definingClass == standingsType && f.name == tableField.name } == true }
            }.map { it.name }.toSet()
            check(fieldReaders == setOf("getStandings", "write\$Self\$model_release")) { "the table list field is read by $fieldReaders" }
            // The helper: its switch, the marks, the full-time option and the rule; the sightings come from SpoilerFree.
            val standingsHelpers = byType.getValue(standingsHelperClass)
            val standingsGate = standingsHelpers.methods.single { it.name == "standings" && it.params() == listOf(list, obj) }
            // The switch, the marks and the full-time option are read by marks(), which both gates call.
            val marksReader = standingsHelpers.methods.single { it.name == "marks" && it.params().isEmpty() }
            check(SPOILER_STANDINGS.id in marksReader.strings() && "sofascore.spoiler_keep_final" in marksReader.strings() &&
                "sofascore.spoiler_events" in marksReader.strings() && "sofascore.spoiler_competitions" in marksReader.strings()
            ) { "SpoilerStandings.marks does not read its switch, the marks and the full-time option" }
            check(standingsGate.instructions().any { it.callsStandings("marks") } && standingsGate.instructions().any { it.callsStandings("filter") }) {
                "SpoilerStandings.standings does not read the marks or filter the tables"
            }
            // The per-table check is an anonymous class of SpoilerStandings (SpoilerStandings$N).
            val standingsClasses = byType.values.filter { it.type == standingsHelperClass || it.type.startsWith(standingsHelperClass.removeSuffix(";") + "$") }
            check(standingsClasses.flatMap { it.methods }.any { m -> m.instructions().any { it.callsStandings("hidesTable") } && m.instructions().any { it.callsStandings("tableOf") } }) {
                "no SpoilerStandings method applies hidesTable to tableOf"
            }
            // 14b. Knockout trees: CupTreesResponse.getCupTrees, the same shape with SpoilerStandings.cupTrees.
            val treesType = "Lcom/sofascore/model/cuptree/CupTreesResponse;"
            val getCupTrees = byType.getValue(treesType).methods.single { it.name == "getCupTrees" && it.params().isEmpty() && it.returnType == list }
            val ct = getCupTrees.instructions()
            val stockCt = stockOf(getCupTrees).instructions()
            val stockTreesRead = stockCt.indexOfFirst { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.definingClass == treesType }
            val treesReg = (stockCt[stockCt.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }] as OneRegisterInstruction).registerA
            check(stockTreesRead >= 0 && (stockCt[stockTreesRead] as TwoRegisterInstruction).registerA == treesReg) { "stock getCupTrees does not return its tree list field" }
            val t = ct.indexOfFirst { it.callsStandings("cupTrees") }
            check(ct.count { it.callsStandings("cupTrees") } == 1 && t > stockTreesRead &&
                ct[t].methodRef()!!.let { it.parameterTypes.map(CharSequence::toString) == listOf(list, obj) && it.returnType == list } &&
                (ct[t] as FiveRegisterInstruction).let { it.registerCount == 2 && it.registerC == treesReg && it.registerD == getCupTrees.parameterRegister(0) } &&
                ct[t + 1].opcode == Opcode.MOVE_RESULT_OBJECT && (ct[t + 1] as OneRegisterInstruction).registerA == treesReg &&
                ct[t + 2].opcode == Opcode.RETURN_OBJECT && (ct[t + 2] as OneRegisterInstruction).registerA == treesReg
            ) { "the cup tree hook does not pass the stock list v$treesReg and p0 and return the filtered list" }
            assertOnlyAdded(getCupTrees, listOf(t, t + 1), "getCupTrees")
            check(appMethods.count { m -> m.instructions().any { it.callsStandings("cupTrees") } } == 1) { "SpoilerStandings.cupTrees has other app callers" }
            // No app code bypasses the getter: component1 and setCupTrees are never called, and the only CupTree deserializer user is the response.
            check(appMethods.none { m -> m.instructions().any { i -> i.methodRef()?.let { it.definingClass == treesType && it.name in setOf("component1", "setCupTrees") } == true } }) {
                "app code reads or replaces the cup tree list without getCupTrees"
            }
            val treesGate = standingsHelpers.methods.single { it.name == "cupTrees" && it.params() == listOf(list, obj) }
            check(treesGate.instructions().any { it.callsStandings("marks") } && treesGate.instructions().any { it.callsStandings("filter") }) {
                "SpoilerStandings.cupTrees does not read the marks or filter the trees"
            }
            check(standingsClasses.flatMap { it.methods }.any { m -> m.instructions().any { it.callsStandings("hidesTree") } && m.instructions().any { it.callsStandings("blocksOf") } }) {
                "no SpoilerStandings method applies hidesTree to blocksOf"
            }
            check(helperMethod("noteEvent", listOf(obj), "V").instructions().any { it.callsStandings("noteCompetition") }) { "noteEvent does not record event competitions for the knockout tree rule" }
            check(helperMethod("hidesScore", listOf(obj), "Z").instructions().any { it.callsStandings("seen") }) { "hidesScore does not record marked matches for the standings rule" }
            check(helperMethod("noteEvent", listOf(obj), "V").instructions().any { it.callsStandings("seenIfMarked") }) { "noteEvent does not record marked matches for the standings rule" }
            check(helper.methods.any { m -> m.instructions().any { it.callsStandings("forget") } }) { "un-marking does not forget the stored match data" }
        }
    }

    /**
     * Default match tab: right after EventActivity.onCreate stores the initialTab extra (iput-object vV, vA,
     * <tab enum field>) comes `if-nez vV; if-nez p1; const-class vS <tab enum>; invoke-static/range {vS}
     * MatchTab.pick(Class); move-result-object vS; if-eqz vS; check-cast vS <tab enum>; move-object/from16 vV, vS;
     * iput-object vV, vA, <same field>`, every branch landing on the stock next instruction; vV and vA are the
     * stock store's registers and vS is none of vV, vA, p1.
     */
    private fun assertMatchPageAdditions(classes: List<ClassDef>, stockClasses: List<ClassDef>) {
        fun List<ClassDef>.onCreate() = single { it.type == "Lcom/sofascore/results/event/EventActivity;" }.methods
            .single { it.name == "onCreate" && it.params() == listOf("Landroid/os/Bundle;") }
        val method = classes.onCreate()
        val p = method.instructions()
        val stock = stockClasses.onCreate().instructions()
        fun storeIndex(list: List<Instruction>): Int {
            val key = list.indexOfFirst { it.opcode == Opcode.CONST_STRING && ((it as ReferenceInstruction).reference as StringReference).string == "initialTab" }
            return (key + 1 until list.size).first { list[it].opcode == Opcode.IPUT_OBJECT && list[it].fieldRef()?.definingClass == "Lcom/sofascore/results/event/EventActivity;" }
        }
        val si = storeIndex(stock)
        val pi = storeIndex(p)
        val stockStore = stock[si] as TwoRegisterInstruction
        val field = stock[si].fieldRef()!!
        val value = stockStore.registerA
        val activity = stockStore.registerB
        val bundle = method.implementation!!.registerCount - 1
        val scratch = (p[pi + 3] as OneRegisterInstruction).registerA
        val after = pi + 10
        check(
            (p[pi] as TwoRegisterInstruction).registerA == value && (p[pi] as TwoRegisterInstruction).registerB == activity &&
                p[pi + 1].opcode == Opcode.IF_NEZ && (p[pi + 1] as OneRegisterInstruction).registerA == value && p.branchTarget(pi + 1) == after &&
                p[pi + 2].opcode == Opcode.IF_NEZ && (p[pi + 2] as OneRegisterInstruction).registerA == bundle && p.branchTarget(pi + 2) == after &&
                p[pi + 3].opcode == Opcode.CONST_CLASS && ((p[pi + 3] as ReferenceInstruction).reference as TypeReference).type == field.type &&
                p[pi + 4].opcode == Opcode.INVOKE_STATIC_RANGE && p[pi + 4].methodRef()?.definingClass == "Lapp/template/extension/sofascore/MatchTab;" &&
                p[pi + 4].methodRef()?.name == "pick" && (p[pi + 4] as RegisterRangeInstruction).startRegister == scratch &&
                (p[pi + 4] as RegisterRangeInstruction).registerCount == 1 &&
                p[pi + 5].opcode == Opcode.MOVE_RESULT_OBJECT && (p[pi + 5] as OneRegisterInstruction).registerA == scratch &&
                p[pi + 6].opcode == Opcode.IF_EQZ && (p[pi + 6] as OneRegisterInstruction).registerA == scratch && p.branchTarget(pi + 6) == after &&
                p[pi + 7].opcode == Opcode.CHECK_CAST && ((p[pi + 7] as ReferenceInstruction).reference as TypeReference).type == field.type &&
                p[pi + 8].opcode == Opcode.MOVE_OBJECT_FROM16 && (p[pi + 8] as TwoRegisterInstruction).registerA == value &&
                (p[pi + 8] as TwoRegisterInstruction).registerB == scratch &&
                p[pi + 9].opcode == Opcode.IPUT_OBJECT && (p[pi + 9] as TwoRegisterInstruction).registerA == value &&
                (p[pi + 9] as TwoRegisterInstruction).registerB == activity && p[pi + 9].fieldRef() == field &&
                scratch != value && scratch != activity && scratch != bundle
        ) { "the initialTab store is not followed by the MatchTab seed: ${p.subList(pi, minOf(p.size, pi + 11)).map { it.opcode }}" }
        // The stock instruction after the store follows the hook, and the scratch register is written by the
        // stock code before it is read again (the next instructions are invoke-virtual {p0} / move-result).
        check(p[after].opcode == stock[si + 1].opcode) { "the stock code after the initialTab store moved" }
        val tail = p.drop(after).take(12)
        val firstUse = tail.indexOfFirst { insn ->
            when (insn) {
                is FiveRegisterInstruction -> listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG).take(insn.registerCount).contains(scratch)
                is RegisterRangeInstruction -> scratch in insn.startRegister until insn.startRegister + insn.registerCount
                is TwoRegisterInstruction -> insn.registerB == scratch || (insn.opcode.name.startsWith("iput") && insn.registerA == scratch)
                else -> false
            }
        }
        val firstWrite = tail.indexOfFirst { it is OneRegisterInstruction && it.opcode.name.startsWith("move-result") && it.registerA == scratch ||
            it is OneRegisterInstruction && (it.opcode.name.startsWith("const") || it.opcode.name.startsWith("sget")) && it.registerA == scratch ||
            it is TwoRegisterInstruction && it.opcode.name.startsWith("iget") && it.registerA == scratch }
        check(firstWrite >= 0 && (firstUse < 0 || firstWrite < firstUse)) { "v$scratch may still be live after the match tab seed" }
        DEFAULT_MATCH_TAB_TITLES.forEach { (tab, _) ->
            check(classes.single { it.type == field.type }.methods.single { it.name == "<clinit>" }.strings().contains(tab)) { "$tab not in ${field.type}" }
        }
    }

    /**
     * Hide competition, team and player tabs (2026-12-23): the adapter method the three pages hand their tabs to starts
     * with `invoke-static/range {p1} PageTabs.visibleTabs; move-result-object p1` before the stock code, and the
     * three PageTabs stubs answer the enum each page really builds its tabs from.
     */
    private fun assertHiddenPageTabs(classes: List<ClassDef>, stockClasses: List<ClassDef>) {
        val pageTabs = "Lapp/template/extension/sofascore/PageTabs;"
        fun Method.setTabsCalls() = instructions().mapNotNull { it.methodRef() }
            .filter { it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;") }
        val setTabs = stockClasses.single { it.type == TEAM_ACTIVITY_CLASS }.methods.single {
            it.params() == listOf("Lcom/sofascore/model/mvvm/model/TeamDetailsHeadFlags;")
        }.setTabsCalls().single()
        // The competition page uses the same method, and so does the observer that fills the player page.
        check(stockClasses.single { it.type == LEAGUE_ACTIVITY_CLASS }.methods.any { m -> m.implementation != null && setTabs in m.setTabsCalls() })
        check(stockClasses.methodsWithCodeWhere { m ->
            m.name == "onChanged" && setTabs in m.setTabsCalls() && m.instructions().any { it.methodRef()?.definingClass == PLAYER_ACTIVITY_CLASS }
        }.isNotEmpty()) { "no observer hands the player page's tabs to $setTabs" }

        fun List<ClassDef>.adapter() = single { it.type == setTabs.definingClass }.methods
            .single { it.name == setTabs.name && it.params() == listOf("Ljava/util/List;") }
        val method = classes.adapter()
        val p = method.instructions()
        val stock = stockClasses.adapter().instructions()
        val list = method.implementation!!.registerCount - 1
        check(
            p.size == stock.size + 2 && p[0].opcode == Opcode.INVOKE_STATIC_RANGE && p[0].methodRef()?.definingClass == pageTabs &&
                p[0].methodRef()?.name == "visibleTabs" && (p[0] as RegisterRangeInstruction).startRegister == list &&
                (p[0] as RegisterRangeInstruction).registerCount == 1 && p[1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                (p[1] as OneRegisterInstruction).registerA == list && p.drop(2).map { it.opcode } == stock.map { it.opcode }
        ) { "$setTabs does not start with PageTabs.visibleTabs(p1) before the stock code: ${p.take(3).map { it.opcode }}" }

        val stubs = classes.single { it.type == pageTabs }.methods
        val enums = HIDEABLE_PAGES.map { page ->
            val stub = stubs.single { it.name == page.stub }.instructions()
            check(stub[0].opcode == Opcode.CONST_CLASS && stub[1].opcode == Opcode.RETURN_OBJECT) { "PageTabs.${page.stub} answers no class" }
            val type = ((stub[0] as ReferenceInstruction).reference as TypeReference).type
            val names = stockClasses.single { it.type == type }.methods.single { it.name == "<clinit>" }.strings()
            check(names.containsAll(page.tabs.map { it.first } + "DETAILS")) { "$type is not the ${page.id} page's tab enum: $names" }
            type
        }
        check(enums.toSet().size == HIDEABLE_PAGES.size) { "two pages share a tab enum: $enums" }
    }

    /**
     * Hide trending matches (2026-12-23): the loader of the date page's popular matches starts with the gate and
     * answers null while the switch is on; the stock code follows unchanged. Its one caller that builds the block
     * null-checks the list right after the cast, as it must for a failed request.
     */
    private fun assertHiddenTrendingMatches(classes: List<ClassDef>, stockClasses: List<ClassDef>) {
        val events = "Lcom/sofascore/model/newNetwork/EventListResponse;"
        val api = stockClasses.flatMap { it.methods }.single { DATE_POPULAR_EVENTS_PATH in it.annotationStrings() }
        fun Instruction.callsMethod(m: Method) = methodRef()?.let { it.definingClass == m.definingClass && it.name == m.name && it.parameterTypes.map(CharSequence::toString) == m.params() } == true
        val request = stockClasses.methodsWithCodeWhere { m -> m.instructions().any { it.callsMethod(api) } }.single().definingClass
        val stock = stockClasses.methodsWithCodeWhere { m ->
            m.returnType == "Ljava/lang/Object;" && m.params().size == 1 &&
                m.instructions().any { it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == request } &&
                m.instructions().any { it.methodRef()?.let { c -> c.definingClass == events && c.name == "getEvents" } == true }
        }.single()
        val loader = classes.single { it.type == stock.definingClass }.methods.single { it.name == stock.name && it.params() == stock.params() }
        assertGatedPath(loader, HIDE_TRENDING_MATCHES.id, "trending matches loader", listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT), 0)
        check(loader.instructions().drop(6).map { it.opcode }.filter { it != Opcode.NOP } == stock.instructions().map { it.opcode }.filter { it != Opcode.NOP }) {
            "the trending matches loader changed after the gate"
        }
        val builders = stockClasses.single { it.type == stock.definingClass }.methods.filter { m -> m.implementation != null && m.instructions().any { it.callsMethod(stock) } }
        check(builders.size == 1) { "${builders.size} methods of the date page build the block" }
        val b = builders.single().instructions()
        val cast = b.withIndex().first { (i, it) -> i > b.indexOfFirst { c -> c.callsMethod(stock) } && it.opcode == Opcode.CHECK_CAST }
        check(((cast.value as ReferenceInstruction).reference as TypeReference).type == "Ljava/util/List;" && b[cast.index + 1].opcode == Opcode.IF_EQZ &&
            (b[cast.index + 1] as OneRegisterInstruction).registerA == (cast.value as OneRegisterInstruction).registerA
        ) { "the date page does not null-check its trending matches" }
    }

    /**
     * Simpler match rows (2026-12-23): both team line constructors start with MatchRows.logo on the parameter they
     * store as the logo; every read of the two icons in the row's drawing code is followed by its filter on the
     * same register; the drawer of the row's end starts with the bell check. Each filter is cast back to the stock
     * type, nothing else changes, and the stock drawing code null-checks what the filters may take away.
     */
    private fun assertSimplerMatchRows(classes: List<ClassDef>, stockClasses: List<ClassDef>) {
        val rows = "Lapp/template/extension/sofascore/MatchRows;"
        val helpers = setOf("logo", "bell", "liveStream", "crowdsourcing")
        fun Instruction.rowsCall() = methodRef()?.takeIf { it.definingClass == rows && it.name in helpers }?.name
        fun Instruction.register() = (this as OneRegisterInstruction).registerA
        fun stockModel(start: String) = stockClasses.single { c ->
            c.methods.any { m -> m.name == "toString" && m.params().isEmpty() && m.strings().any { it.startsWith(start) } }
        }
        fun ClassDef.fieldAfter(label: String): FieldReference {
            val code = methods.single { it.name == "toString" && it.params().isEmpty() }.instructions()
            return code.drop(code.indexOfFirst { it.stringRef() == label } + 1).firstNotNullOf { it.fieldRef() }
        }
        /** The filter [helper] at [at]: range call on [register], result back into it, cast to [type]. */
        fun List<Instruction>.checkFilter(at: Int, helper: String, register: Int, type: String, label: String) {
            val call = this[at]
            val argument = if (call is RegisterRangeInstruction) call.startRegister else (call as FiveRegisterInstruction).registerC
            check(call.rowsCall() == helper && argument == register && this[at + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                this[at + 1].register() == register && this[at + 2].opcode == Opcode.CHECK_CAST &&
                this[at + 2].register() == register && this[at + 2].typeRef() == type
            ) { "$label: expected MatchRows.$helper(v$register) cast to $type, got ${subList(at, at + 3).map { it.opcode }}" }
        }
        fun patchedTwin(stock: Method) = classes.single { it.type == stock.definingClass }.methods
            .single { it.name == stock.name && it.params() == stock.params() && it.returnType == stock.returnType }

        listOf("EventTeamLine(name=", "CricketTeamLine(name=").forEach { start ->
            val line = stockModel(start)
            val logo = line.fieldAfter(", logo=")
            val stock = line.methods.single { it.name == "<init>" }
            val stored = stock.instructions().single { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef() == logo }.register()
            check(stored == stock.parameterRegister(2)) { "$start) stores v$stored as its logo, not the second parameter" }
            val patched = patchedTwin(stock).instructions()
            patched.checkFilter(0, "logo", stored, logo.type, "$start)")
            check(patched.drop(3).map { it.opcode } == stock.instructions().map { it.opcode }) { "$start) constructor changed after the filter" }
        }

        val row = stockModel("EventRowModel(eventId=")
        val icons = mapOf(row.fieldAfter(", liveStream=") to "liveStream", row.fieldAfter(", crowdsourcing=") to "crowdsourcing")
        val stockReader = stockClasses.methodsWithCodeWhere { m ->
            m.isStatic() && m.returnType == "V" && m.params().firstOrNull() == row.type &&
                m.instructions().any { it.opcode == Opcode.IGET_OBJECT && it.fieldRef() in icons }
        }.single()
        val reader = patchedTwin(stockReader).instructions()
        val reads = reader.indices.filter { reader[it].opcode == Opcode.IGET_OBJECT && reader[it].fieldRef() in icons }
        check(reads.map { reader[it].fieldRef() }.toSet() == icons.keys) { "the row drawing code reads ${reads.map { reader[it].fieldRef() }}" }
        reads.forEach { reader.checkFilter(it + 1, icons.getValue(reader[it].fieldRef()!!), reader[it].register(), reader[it].fieldRef()!!.type, "row icon") }
        val added = reads.flatMap { listOf(it + 1, it + 2, it + 3) }.toSet()
        check(reader.filterIndexed { i, _ -> i !in added }.map { it.opcode } == stockReader.instructions().map { it.opcode }) {
            "the row drawing code changed outside the icon filters"
        }

        val end = row.fieldAfter(", endAction=").type
        val bell = stockModel("Bell(key=").type
        val stockDrawer = stockClasses.methodsWithCodeWhere { m ->
            m.isStatic() && m.returnType == "V" && m.params().firstOrNull() == end &&
                m.instructions().any { it.opcode == Opcode.INSTANCE_OF && it.typeRef() == bell }
        }.single()
        val method = patchedTwin(stockDrawer)
        val drawer = method.instructions()
        val p0 = method.parameterRegister(1) // static: the first parameter
        val test = drawer[0]
        check(test.opcode == Opcode.INSTANCE_OF && test.typeRef() == bell && (test as TwoRegisterInstruction).registerA == 0 && test.registerB == p0 &&
            drawer[1].opcode == Opcode.IF_EQZ && drawer[1].register() == 0 && drawer.branchTarget(1) == 5
        ) { "the row end drawer does not start with the bell check: ${drawer.take(6).map { it.opcode }}" }
        drawer.checkFilter(2, "bell", p0, end, "row end")
        check(drawer.drop(5).filter { it.opcode != Opcode.NOP }.map { it.opcode } == stockDrawer.instructions().filter { it.opcode != Opcode.NOP }.map { it.opcode }) {
            "the row end drawer changed after the bell check"
        }
        check(classes.flatMap { it.methods }.sumOf { m -> if (m.definingClass == rows) 0 else m.instructions().count { it.rowsCall() != null } } == 3 + reads.size) {
            "MatchRows is called from an unexpected place"
        }
    }

    /**
     * Default competition tab and Default team tab (2026-12-18), Default player tab (2026-12-23), Hide match cards (2026-12-18).
     * The page onCreates start with `invoke-static/range {p0 .. p1} PageTabs.onCreate` before the stock
     * invoke-super. Team (player the same with SELECT_TAB and playerTab): right after the INITIAL_TAB store (iput-object vV, p0, <field>) comes `if-nez vV;
     * const-class vS; invoke-static {p0, vS} teamTab; move-result-object vS; if-eqz vS; check-cast vS;
     * iput-object vS, p0, <field>`, vV untouched and vS dead in the stock code there. Competition: in the
     * season observer, between the initialTab cast (vV) and its stock if-nez, `if-nez vV; const-class vT;
     * invoke-static {vA, vT} competitionTab; move-result-object vT; if-eqz vT; check-cast vT; invoke-virtual
     * {vA} <stock adapter getter>; move-result-object vS; invoke-virtual {vS, vT} <stock indexOf>; move-result
     * vS; if-ltz vS; move-object vV, vT`, every skip landing on the stock if-nez; vT and vS are dead there in
     * the stock code (the sport slug, the saved tab and the other live registers are not touched).
     */
    private fun assertPageTabsAndCards(classes: List<ClassDef>, stockClasses: List<ClassDef>) {
        val pageTabs = "Lapp/template/extension/sofascore/PageTabs;"
        fun List<ClassDef>.onCreate(type: String) = single { it.type == type }.methods
            .single { it.name == "onCreate" && it.params() == listOf("Landroid/os/Bundle;") }
        fun List<ClassDef>.enumNames(type: String) = single { it.type == type }.methods.single { it.name == "<clinit>" }.strings().toSet()

        // 1. The fresh-page note at the start of the onCreates.
        for (type in listOf(LEAGUE_ACTIVITY_CLASS, TEAM_ACTIVITY_CLASS, PLAYER_ACTIVITY_CLASS)) {
            val method = classes.onCreate(type)
            val p = method.instructions()
            val stock = stockClasses.onCreate(type).instructions()
            val p0 = method.implementation!!.registerCount - 2
            check(
                p[0].opcode == Opcode.INVOKE_STATIC_RANGE && p[0].methodRef()?.definingClass == pageTabs && p[0].methodRef()?.name == "onCreate" &&
                    (p[0] as RegisterRangeInstruction).startRegister == p0 && (p[0] as RegisterRangeInstruction).registerCount == 2 &&
                    p[1].opcode == stock[0].opcode && p[1].methodRef() == stock[0].methodRef()
            ) { "$type.onCreate does not start with PageTabs.onCreate(p0, p1) before the stock code: ${p.take(2).map { it.opcode }}" }
        }

        // 2. Team and player: the seed right after the tab extra's store.
        fun assertSeed(activityClass: String, extra: String, pick: String, offered: List<Pair<String, String>>) {
            val method = classes.onCreate(activityClass)
            val stockMethod = stockClasses.onCreate(activityClass)
            val p = method.instructions()
            val stock = stockMethod.instructions()
            fun storeIndex(list: List<Instruction>): Int {
                val key = list.indexOfFirst { it.opcode == Opcode.CONST_STRING && ((it as ReferenceInstruction).reference as StringReference).string == extra }
                return (key + 1 until list.size).first { list[it].opcode == Opcode.IPUT_OBJECT && list[it].fieldRef()?.definingClass == activityClass }
            }
            val si = storeIndex(stock)
            val pi = storeIndex(p)
            val stockStore = stock[si] as TwoRegisterInstruction
            val field = stock[si].fieldRef()!!
            val value = stockStore.registerA
            val activity = stockStore.registerB
            val scratch = (p[pi + 2] as OneRegisterInstruction).registerA
            val after = pi + 8
            val call = p[pi + 3] as? FiveRegisterInstruction
            check(
                activity == method.implementation!!.registerCount - 2 &&
                    (p[pi] as TwoRegisterInstruction).registerA == value && (p[pi] as TwoRegisterInstruction).registerB == activity &&
                    p[pi + 1].opcode == Opcode.IF_NEZ && (p[pi + 1] as OneRegisterInstruction).registerA == value && p.branchTarget(pi + 1) == after &&
                    p[pi + 2].opcode == Opcode.CONST_CLASS && ((p[pi + 2] as ReferenceInstruction).reference as TypeReference).type == field.type &&
                    p[pi + 3].opcode == Opcode.INVOKE_STATIC && p[pi + 3].methodRef()?.definingClass == pageTabs && p[pi + 3].methodRef()?.name == pick &&
                    call != null && call.registerCount == 2 && call.registerC == activity && call.registerD == scratch &&
                    p[pi + 4].opcode == Opcode.MOVE_RESULT_OBJECT && (p[pi + 4] as OneRegisterInstruction).registerA == scratch &&
                    p[pi + 5].opcode == Opcode.IF_EQZ && (p[pi + 5] as OneRegisterInstruction).registerA == scratch && p.branchTarget(pi + 5) == after &&
                    p[pi + 6].opcode == Opcode.CHECK_CAST && ((p[pi + 6] as ReferenceInstruction).reference as TypeReference).type == field.type &&
                    p[pi + 7].opcode == Opcode.IPUT_OBJECT && (p[pi + 7] as TwoRegisterInstruction).registerA == scratch &&
                    (p[pi + 7] as TwoRegisterInstruction).registerB == activity && p[pi + 7].fieldRef() == field &&
                    scratch != value && scratch != activity
            ) { "the $extra store is not followed by the PageTabs.$pick seed: ${p.subList(pi, minOf(p.size, pi + 9)).map { it.opcode }}" }
            check(p[after].opcode == stock[si + 1].opcode && p[after].methodRef() == stock[si + 1].methodRef()) { "the stock code after the $extra store moved" }
            check(stockMethod.registerDeadAt(scratch, si + 1)) { "v$scratch is live in the stock $activityClass onCreate after the $extra store" }
            val names = classes.enumNames(field.type)
            offered.forEach { (tab, _) -> check(tab in names) { "$tab not in ${field.type}" } }
        }
        assertSeed(TEAM_ACTIVITY_CLASS, "INITIAL_TAB", "teamTab", DEFAULT_TEAM_TAB_TITLES)
        assertSeed(PLAYER_ACTIVITY_CLASS, "SELECT_TAB", "playerTab", DEFAULT_PLAYER_TAB_TITLES)

        // 3. Competition: the seed in the season observer, between the initialTab cast and its null check.
        run {
            fun List<ClassDef>.observer() = flatMap { it.methods }.single { m ->
                m.name == "onChanged" && m.params() == listOf("Ljava/lang/Object;") && m.returnType == "V" &&
                    m.strings().containsAll(listOf("initialTab", "basketball", "football"))
            }
            val method = classes.observer()
            val stockMethod = stockClasses.observer()
            val p = method.instructions()
            val stock = stockMethod.instructions()
            fun readIndex(list: List<Instruction>): Int {
                val key = list.indexOfFirst { it.opcode == Opcode.CONST_STRING && ((it as ReferenceInstruction).reference as StringReference).string == "initialTab" }
                return (key + 1 until list.size).first { list[it].opcode == Opcode.INVOKE_STATIC && list[it].methodRef()?.returnType == "Ljava/io/Serializable;" }
            }
            val sr = readIndex(stock)
            val pr = readIndex(p)
            val sAt = sr + 3
            val at = pr + 3
            val tabEnum = ((stock[sr + 2] as ReferenceInstruction).reference as TypeReference).type
            val value = (stock[sr + 2] as OneRegisterInstruction).registerA
            check(stock[sAt].opcode == Opcode.IF_NEZ) { "the stock initialTab cast is not followed by if-nez" }
            val lookup = stock.branchTarget(sAt)
            val activity = (stock[lookup] as FiveRegisterInstruction).registerC
            val adapterRef = stock[lookup].methodRef()
            val indexRef = stock[lookup + 2].methodRef()
            val tab = (p[at + 1] as OneRegisterInstruction).registerA
            val scratch = (p[at + 7] as OneRegisterInstruction).registerA
            val stockCheck = at + 12
            val seed = p[at + 2] as? FiveRegisterInstruction
            val adapter = p[at + 6] as? FiveRegisterInstruction
            val index = p[at + 8] as? FiveRegisterInstruction
            check(
                adapterRef != null && adapterRef.definingClass == LEAGUE_ACTIVITY_CLASS && indexRef != null && indexRef.returnType == "I" &&
                    p[at].opcode == Opcode.IF_NEZ && (p[at] as OneRegisterInstruction).registerA == value && p.branchTarget(at) == stockCheck &&
                    p[at + 1].opcode == Opcode.CONST_CLASS && ((p[at + 1] as ReferenceInstruction).reference as TypeReference).type == tabEnum &&
                    p[at + 2].opcode == Opcode.INVOKE_STATIC && p[at + 2].methodRef()?.definingClass == pageTabs && p[at + 2].methodRef()?.name == "competitionTab" &&
                    seed != null && seed.registerCount == 2 && seed.registerC == activity && seed.registerD == tab &&
                    p[at + 3].opcode == Opcode.MOVE_RESULT_OBJECT && (p[at + 3] as OneRegisterInstruction).registerA == tab &&
                    p[at + 4].opcode == Opcode.IF_EQZ && (p[at + 4] as OneRegisterInstruction).registerA == tab && p.branchTarget(at + 4) == stockCheck &&
                    p[at + 5].opcode == Opcode.CHECK_CAST && ((p[at + 5] as ReferenceInstruction).reference as TypeReference).type == tabEnum &&
                    (p[at + 5] as OneRegisterInstruction).registerA == tab &&
                    p[at + 6].opcode == Opcode.INVOKE_VIRTUAL && p[at + 6].methodRef() == adapterRef && adapter != null && adapter.registerCount == 1 && adapter.registerC == activity &&
                    p[at + 7].opcode == Opcode.MOVE_RESULT_OBJECT &&
                    p[at + 8].opcode == Opcode.INVOKE_VIRTUAL && p[at + 8].methodRef() == indexRef && index != null && index.registerCount == 2 &&
                    index.registerC == scratch && index.registerD == tab &&
                    p[at + 9].opcode == Opcode.MOVE_RESULT && (p[at + 9] as OneRegisterInstruction).registerA == scratch &&
                    p[at + 10].opcode == Opcode.IF_LTZ && (p[at + 10] as OneRegisterInstruction).registerA == scratch && p.branchTarget(at + 10) == stockCheck &&
                    p[at + 11].opcode == Opcode.MOVE_OBJECT && (p[at + 11] as TwoRegisterInstruction).registerA == value &&
                    (p[at + 11] as TwoRegisterInstruction).registerB == tab &&
                    p[stockCheck].opcode == Opcode.IF_NEZ && (p[stockCheck] as OneRegisterInstruction).registerA == value &&
                    p[p.branchTarget(stockCheck)].methodRef() == adapterRef &&
                    tab != scratch && tab != value && tab != activity && scratch != value && scratch != activity
            ) { "the initialTab cast is not followed by the PageTabs.competitionTab seed: ${p.subList(at, minOf(p.size, at + 13)).map { it.opcode }}" }
            check(stockMethod.registerDeadAt(tab, sAt) && stockMethod.registerDeadAt(scratch, sAt)) {
                "v$tab or v$scratch is live in the stock season observer at the initialTab null check"
            }
            val names = classes.enumNames(tabEnum)
            DEFAULT_COMPETITION_TAB_TITLES.forEach { (t, _) -> check(t in names) { "$t not in $tabEnum" } }
        }

        // 4. Hide match cards: every card still names a Details module, and the extension carries the names and
        // applies the hidden cards at the shared module hook (asserted in assertPromoAlertsTvPredictionsAndTips).
        val moduleNames = classes.filter { c ->
            c.superclass == "Ljava/lang/Enum;" && c.methods.any { it.name == "<clinit>" && "TV_CHANNELS" in it.strings() }
        }.single().methods.single { it.name == "<clinit>" }.strings().toSet()
        MATCH_CARDS.forEach { (key, _, modules) ->
            check(modules.all { it in moduleNames }) { "the Details module enum lacks ${modules - moduleNames} (card $key)" }
        }
        val detailModules = classes.single { it.type == DETAIL_MODULES }
        val extensionStrings = detailModules.methods.flatMap { it.strings() }.toSet()
        val cardStrings = MATCH_CARDS.flatMap { (key, _, modules) -> modules + key } + "sofascore.hide_card_"
        check(extensionStrings.containsAll(cardStrings)) { "DetailModules lacks ${cardStrings - extensionStrings}" }
        val filter = detailModules.methods.single { it.name == "filterModules" }.instructions()
        check(filter.any { it.methodRef()?.name == "hiddenCards" } && filter.any { it.methodRef()?.name == "withoutModules" && it.methodRef()?.parameterTypes?.size == 5 }) {
            "DetailModules.filterModules does not apply the hidden cards"
        }
    }

    /**
     * The four hooks of 2026-12-23. Default Favorites tab: the fragment's view setup notes its saved state
     * first, and after the page callback registration on pager vP comes `const-class vT; invoke-static {p0, vT}
     * favoritesTab; move-result-object vT; if-eqz vT; <the stock lazy adapter read> vS; invoke-virtual {vS, vT}
     * (Enum)I; move-result vS; if-ltz vS; const/4 vT, 0; invoke-virtual {vP, vS, vT} (IZ)V`, with vT and vS dead in the
     * stock code there. Competition cards: the card builder's list goes through CompetitionCards.filter first.
     * Inbox tips: the coroutine that saves the app's own messages answers Unit at once behind its gate. Feed
     * groups: all four picks lead to FeedVideos.group in front of the stock null test.
     */
    private fun assertFavoritesCardsTipsAndFeed(classes: List<ClassDef>, stockClasses: List<ClassDef>) {
        val extension = "Lapp/template/extension/sofascore/"
        val byType = classes.associateBy { it.type }
        fun enumWith(vararg names: String) = classes.single { c ->
            c.superclass == "Ljava/lang/Enum;" && c.methods.any { it.name == "<clinit>" && it.strings().containsAll(names.toList()) }
        }
        fun Instruction.args() = (this as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG).take(it.registerCount) }
        fun Instruction.a() = (this as OneRegisterInstruction).registerA
        /** The patched code from [from] is the stock code from [stockFrom], instruction for instruction. */
        fun assertSameTail(p: List<Instruction>, from: Int, stock: List<Instruction>, stockFrom: Int, label: String) {
            val left = p.drop(from).map { it.opcode }.filter { it != Opcode.NOP }
            val right = stock.drop(stockFrom).map { it.opcode }.filter { it != Opcode.NOP }
            check(left == right) { "$label: the stock code after the hook changed" }
        }

        // 1. Default Favorites tab.
        run {
            fun List<ClassDef>.setup() = single { it.type == FAVORITES_ROOT }.methods
                .single { it.returnType == "V" && it.params() == listOf("Landroid/view/View;", "Landroid/os/Bundle;") }
            val method = classes.setup()
            val stockMethod = stockClasses.setup()
            val p = method.instructions()
            val stock = stockMethod.instructions()
            val pagerType = "Landroidx/viewpager2/widget/ViewPager2;"
            val p0 = method.implementation!!.registerCount - 3
            check(p[0].opcode == Opcode.INVOKE_STATIC && p[0].methodRef()?.definingClass == "${extension}PageTabs;" &&
                p[0].methodRef()?.name == "onFavoritesView" && p[0].args() == listOf(p0, p0 + 2)) { "Favorites does not note its saved state first" }
            val si = stock.indices.last { stock[it].methodRef()?.definingClass == pagerType }
            val at = si + 2 // the note, then the instruction after the callback registration
            check(p[at - 1].methodRef() == stock[si].methodRef()) { "the page callback registration moved" }
            val pager = stock[si].args()[0]
            val tab = p[at].a()
            val scratch = p[at + 4].a()
            val end = at + 13
            val setAdapter = stock.indexOfFirst { it.methodRef()?.name == "setAdapter" }
            val tabEnum = enumWith("EVENTS", "TICKET_TRACKER", "TEAMS", "COMPETITIONS", "ATHLETES")
            val jump = p[at + 12].methodRef()
            check(
                p[at].opcode == Opcode.CONST_CLASS && p[at].typeRef() == tabEnum.type &&
                    p[at + 1].methodRef()?.definingClass == "${extension}PageTabs;" && p[at + 1].methodRef()?.name == "favoritesTab" && p[at + 1].args() == listOf(p0, tab) &&
                    p[at + 2].opcode == Opcode.MOVE_RESULT_OBJECT && p[at + 2].a() == tab &&
                    p[at + 3].opcode == Opcode.IF_EQZ && p[at + 3].a() == tab && p.branchTarget(at + 3) == end &&
                    p[at + 4].opcode == Opcode.IGET_OBJECT && p[at + 4].fieldRef() == stock[setAdapter - 4].fieldRef() && (p[at + 4] as TwoRegisterInstruction).registerB == p0 &&
                    p[at + 5].opcode == Opcode.INVOKE_INTERFACE && p[at + 5].methodRef() == stock[setAdapter - 3].methodRef() && p[at + 5].args() == listOf(scratch) &&
                    p[at + 6].opcode == Opcode.MOVE_RESULT_OBJECT && p[at + 6].a() == scratch &&
                    p[at + 7].opcode == Opcode.CHECK_CAST && p[at + 7].typeRef() == stock[setAdapter - 1].typeRef() && p[at + 7].a() == scratch &&
                    p[at + 8].opcode == Opcode.INVOKE_VIRTUAL && p[at + 8].methodRef()?.returnType == "I" && p[at + 8].args() == listOf(scratch, tab) &&
                    p[at + 9].opcode == Opcode.MOVE_RESULT && p[at + 9].a() == scratch &&
                    p[at + 10].opcode == Opcode.IF_LTZ && p[at + 10].a() == scratch && p.branchTarget(at + 10) == end &&
                    p[at + 11].opcode == Opcode.CONST_4 && p[at + 11].a() == tab && (p[at + 11] as NarrowLiteralInstruction).narrowLiteral == 0 &&
                    p[at + 12].opcode == Opcode.INVOKE_VIRTUAL && jump?.definingClass == pagerType && jump.parameterTypes.map(CharSequence::toString) == listOf("I", "Z") &&
                    p[at + 12].args() == listOf(pager, scratch, tab) && setOf(pager, scratch, tab, p0).size == 4
            ) { "the Favorites tab hook is ${p.subList(at, minOf(p.size, at + 14)).map { it.opcode }}" }
            // The same two calls the app uses for a tab it asks for itself.
            val request = stockClasses.asSequence().flatMap { it.methods }.filter { m ->
                val calls = m.instructions().mapNotNull { it.methodRef() }
                p[at + 8].methodRef() in calls && jump in calls && m.instructions().any { it.opcode == Opcode.CHECK_CAST && it.typeRef() == FAVORITES_ROOT }
            }.toList()
            check(request.isNotEmpty()) { "no stock code selects a Favorites tab with ${p[at + 8].methodRef()} and $jump" }
            check(stockMethod.registerDeadAt(tab, si + 1) && stockMethod.registerDeadAt(scratch, si + 1)) { "v$tab or v$scratch is live after the page callback" }
            assertSameTail(p, end, stock, si + 1, "Favorites view setup")
            val names = tabEnum.methods.single { it.name == "<clinit>" }.strings()
            check(DEFAULT_FAVORITES_TAB_TITLES.all { it.first in names }) { "a Favorites tab is not in ${tabEnum.type}" }
        }

        // 2. Hide competition cards.
        run {
            fun List<ClassDef>.builder() = single { it.type == LEAGUE_DETAILS_FRAGMENT }.methods
                .single { it.returnType == "Ljava/util/ArrayList;" && it.params().size == 2 && it.params()[0] == "Ljava/util/List;" }
            val method = classes.builder()
            val p = method.instructions()
            val list = method.implementation!!.registerCount - 2
            check(
                p[0].opcode == Opcode.INVOKE_STATIC_RANGE && p[0].methodRef()?.definingClass == "${extension}CompetitionCards;" && p[0].methodRef()?.name == "filter" &&
                    (p[0] as RegisterRangeInstruction).startRegister == list && (p[0] as RegisterRangeInstruction).registerCount == 1 &&
                    p[1].opcode == Opcode.MOVE_RESULT_OBJECT && p[1].a() == list
            ) { "the competition card builder does not filter its list first: ${p.take(3).map { it.opcode }}" }
            assertSameTail(p, 2, stockClasses.builder().instructions(), 0, "competition card builder")
            val cardEnum = enumWith("TOP_WEEKLY_PERFORMERS", "TOTW", "HEADER_VIEW")
            val fields = cardEnum.methods.single { it.name == "<clinit>" }.instructions().let { code ->
                code.indices.filter { code[it].opcode == Opcode.CONST_STRING }.associate { i ->
                    code[i].stringRef()!! to code.drop(i).first { it.opcode == Opcode.SPUT_OBJECT }.fieldRef()!!.name
                }
            }
            val used = stockClasses.single { it.type == LEAGUE_DETAILS_FRAGMENT }.methods.flatMap { it.instructions() }
                .filter { it.opcode == Opcode.SGET_OBJECT }.mapNotNull { it.fieldRef() }.filter { it.definingClass == cardEnum.type }.map { it.name }.toSet()
            val strings = byType.getValue("${extension}CompetitionCards;").methods.flatMap { it.strings() }.toSet()
            COMPETITION_CARDS.forEach { (key, _, cards) ->
                check(cards.all { fields[it] in used }) { "the page never shows one of $cards (card $key)" }
                check(strings.containsAll(cards + key)) { "CompetitionCards lacks one of ${cards + key}" }
            }
        }

        // 3. Hide inbox tips.
        run {
            fun List<ClassDef>.writer() = flatMap { it.methods }.single { m ->
                m.name == "invokeSuspend" && "app_session" in m.strings() && m.instructions().any { it.fieldRef()?.name == "LOCAL_WELCOME" }
            }
            val method = classes.writer()
            assertGatedPath(method, HIDE_INBOX_TIPS.id, "local inbox messages", listOf(Opcode.SGET_OBJECT, Opcode.RETURN_OBJECT))
            val p = method.instructions()
            check(p[4].fieldRef()?.type == "Lkotlin/Unit;" && p[4].a() == p[5].a()) { "the inbox tips gate does not return Unit" }
            assertSameTail(p, 6, stockClasses.writer().instructions(), 0, "local inbox messages")
        }

        // 4. Hide shorts and influencer videos.
        run {
            val group = enumWith(*FEED_GROUP_NAMES.toTypedArray()).type
            fun List<ClassDef>.grouping() = filter { it.type != group && !it.type.startsWith("Lapp/template/") }.flatMap { it.methods }
                .single { m -> m.instructions().any { it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.definingClass == group } }
            val p = classes.grouping().instructions()
            val stock = stockClasses.grouping().instructions()
            val hook = p.indexOfFirst { it.methodRef()?.definingClass == "${extension}FeedVideos;" }
            val register = (p[hook] as RegisterRangeInstruction).startRegister
            check(
                p[hook].methodRef()?.name == "group" && (p[hook] as RegisterRangeInstruction).registerCount == 1 &&
                    p[hook + 1].opcode == Opcode.MOVE_RESULT_OBJECT && p[hook + 1].a() == register &&
                    p[hook + 2].opcode == Opcode.CHECK_CAST && p[hook + 2].typeRef() == group && p[hook + 2].a() == register &&
                    p[hook + 3].opcode == Opcode.IF_EQZ && p[hook + 3].a() == register
            ) { "the feed group hook is ${p.subList(hook, hook + 4).map { it.opcode }}" }
            val picks = p.indices.filter { p[it].opcode == Opcode.SGET_OBJECT && p[it].fieldRef()?.type == group }
            check(picks.size == FEED_GROUP_NAMES.size && picks.all { i ->
                p[i].a() == register && (i + 1 == hook || p[i + 1].opcode.isGoto && p.branchTarget(i + 1) == hook)
            }) { "a feed group pick skips FeedVideos.group: $picks, hook at $hook" }
            check(p.indices.none { p[it] is OffsetInstruction && p.branchTarget(it) in hook + 1..hook + 3 }) { "a jump lands inside or behind the feed group hook" }
            assertSameTail(p, hook + 3, stock, hook, "feed grouping")
            check(p.take(hook).map { it.opcode } == stock.take(hook).map { it.opcode }) { "the feed grouping before the hook changed" }
            val strings = byType.getValue("${extension}FeedVideos;").let { c -> c.methods.flatMap { it.strings() } }.toSet()
            check(strings.containsAll(FEED_VIDEO_FEATURES.map { it.id } + "SHORTS_GROUP" + "INFLUENCER_VIDEO_GROUP")) { "FeedVideos lacks an id or a group name" }
        }
    }

    /** Colour-blind palette: every listed token carries the replacement day / night value, stock values elsewhere untouched. */
    private fun assertColourBlindPalette(stockApk: File, patchedApk: File) {
        fun eq(expected: Any?, actual: Any?, message: String) = org.junit.jupiter.api.Assertions.assertEquals(expected, actual, message)
        val stock = resourceEntries(stockApk)
        val patched = resourceEntries(patchedApk)
        fun values(entries: Map<String, ResEntry>, name: String) = entries.values.single { it.type == "color" && it.name == name }.values
        for ((name, change) in COLOUR_BLIND_DAY) {
            eq(change.first, values(stock, name)[""], "$name stock day")
            eq(change.second, values(patched, name)[""], "$name day")
            val night = COLOUR_BLIND_NIGHT[name]
            eq(night?.first, values(stock, name)["night"], "$name stock night")
            eq(night?.second, values(patched, name)["night"], "$name night")
        }
        for (kept in listOf("rating_00", "live", "home_primary", "away_primary", "heatmap_100")) {
            eq(values(stock, kept), values(patched, kept), "$kept must keep its stock values")
        }
    }

    /**
     * Start sport: the home sport getter (static (Context)String holding PREF_HOME_SPORT_V2) starts with
     * `invoke-static {} StartSport.take; move-result-object vL; if-eqz vL :stock; sput-object vL cache`
     * where cache is the one static String field it reads, and the stock code follows unchanged (its first
     * instruction, a const-string into the same register, is the branch target). Date order: the date
     * skeleton lookup (static (String, Locale)String with Locale.Builder.setScript and computeIfAbsent)
     * starts with DateOrder.locale(p1) written back to p1, stock after.
     */
    private fun assertStartSportAndDateOrder(classes: List<ClassDef>, stockClasses: List<ClassDef>) {
        fun List<ClassDef>.homeGetter() = flatMap { it.methods }.single { m ->
            m.isStatic() && m.returnType == "Ljava/lang/String;" && m.params() == listOf("Landroid/content/Context;") &&
                "PREF_HOME_SPORT_V2" in m.strings()
        }
        val home = classes.homeGetter()
        val stockHome = stockClasses.homeGetter()
        val h = home.instructions()
        val stock = stockHome.instructions()
        val cacheFields = stock.filter { it.opcode == Opcode.SGET_OBJECT }.map { (it as ReferenceInstruction).reference as FieldReference }
            .filter { it.type == "Ljava/lang/String;" }.map { "${it.definingClass}->${it.name}" }.distinct()
        check(cacheFields.size == 1) { "expected one home sport cache, found $cacheFields" }
        fun fieldName(i: Int) = ((h[i] as ReferenceInstruction).reference as FieldReference).let { "${it.definingClass}->${it.name}" }
        check(
            h[0].opcode == Opcode.SGET_OBJECT && (h[0] as OneRegisterInstruction).registerA == 0 && fieldName(0) == cacheFields.single() &&
                h[1].opcode == Opcode.IF_NEZ && (h[1] as OneRegisterInstruction).registerA == 0 && h.branchTarget(1) == 6 &&
                h[2].opcode == Opcode.INVOKE_STATIC && h[2].methodRef()?.definingClass == "Lapp/template/extension/sofascore/StartSport;" &&
                h[2].methodRef()?.name == "take" && (h[2] as FiveRegisterInstruction).registerCount == 0 &&
                h[3].opcode == Opcode.MOVE_RESULT_OBJECT && (h[3] as OneRegisterInstruction).registerA == 0 &&
                h[4].opcode == Opcode.IF_EQZ && (h[4] as OneRegisterInstruction).registerA == 0 && h.branchTarget(4) == 6 &&
                h[5].opcode == Opcode.SPUT_OBJECT && (h[5] as OneRegisterInstruction).registerA == 0 && fieldName(5) == cacheFields.single()
        ) { "the home sport getter is not seeded only while its cache is null: ${h.take(7).map { it.opcode }}" }
        // The stock code is unchanged behind the hook (index 6 on), starting with its const-string.
        // (Hide sports rewrites the returns, so only the code before the first return is compared.)
        val untilReturn = stock.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
        check(untilReturn > 0 && h.drop(6).take(untilReturn).map { it.opcode } == stock.take(untilReturn).map { it.opcode }) {
            "the stock home sport code changed"
        }
        check(stock[0].opcode == Opcode.CONST_STRING && h[6].opcode == Opcode.CONST_STRING &&
            (stock[0] as OneRegisterInstruction).registerA == (h[6] as OneRegisterInstruction).registerA) { "stock first instruction moved" }
        // The database follows a start sport (2026-12-26): `if (selected(repository.selected()) == null) repository.select(sport)`,
        // reached from both the direct and the resumed path, and the setter takes the answer back.
        val startSport = "Lapp/template/extension/sofascore/StartSport;"
        val sites = classes.flatMap { c -> c.methods }.filter { m -> m.instructions().any { it.methodRef()?.let { r -> r.definingClass == startSport && r.name == "selected" } == true } }
        val site = sites.singleOrNull() ?: error("StartSport.selected is called in ${sites.size} methods")
        check(site.name == "invokeSuspend") { "StartSport.selected is not in a coroutine: ${site.definingClass}->${site.name}" }
        val s = site.instructions()
        val at = s.indices.single { s[it].methodRef()?.name == "selected" && s[it].methodRef()?.definingClass == startSport }
        val held = (s[at] as RegisterRangeInstruction).startRegister
        val stockSite = stockClasses.single { it.type == site.definingClass }.methods.single { it.name == site.name && it.params() == site.params() }.instructions()
        check(
            s[at + 1].opcode == Opcode.MOVE_RESULT_OBJECT && (s[at + 1] as OneRegisterInstruction).registerA == held &&
                s[at + 2].opcode == Opcode.IF_NEZ && (s[at + 2] as OneRegisterInstruction).registerA == held &&
                stockSite[at].opcode == Opcode.IF_NEZ && (stockSite[at] as OneRegisterInstruction).registerA == held &&
                s.branchTarget(at + 2) == stockSite.branchTarget(at) + 2 && s.size == stockSite.size + 2,
        ) { "the selected sport check is not wrapped: ${s.drop(at).take(4).map { it.opcode }}" }
        fun List<Instruction>.jumpsTo(target: Int) = indices.count { this[it] is OffsetInstruction && this[it].opcode != Opcode.PACKED_SWITCH && this[it].opcode != Opcode.SPARSE_SWITCH && branchTarget(it) == target }
        check(s.jumpsTo(at) == stockSite.jumpsTo(at) && s.jumpsTo(at) > 0) { "the resumed coroutine jumps past the start sport hook" }
        val store = s.drop(at + 3).take(6).mapNotNull { it.methodRef() }.first()
        check(store.parameterTypes.size == 2 && store.parameterTypes.first().toString() == "Ljava/lang/String;") { "no sport is stored after the check: $store" }
        val setter = classes.flatMap { it.methods }.filter { m -> m.instructions().any { it.methodRef()?.let { r -> r.definingClass == startSport && r.name == "chosenByApp" } == true } }.single()
        val set = setter.instructions()
        val told = set.indices.single { set[it].methodRef()?.name == "chosenByApp" }
        val storedIn = ((set[told - 1] as? ReferenceInstruction)?.reference as? FieldReference)?.let { "${it.definingClass}->${it.name}" }
        check(setter.params() == listOf("Ljava/lang/String;", "Z") && set[told - 1].opcode == Opcode.SPUT_OBJECT && storedIn == cacheFields.single()) {
            "the sport setter does not take the start sport back after storing its own"
        }

        fun List<ClassDef>.lookup() = flatMap { it.methods }.single { m ->
            m.isStatic() && m.returnType == "Ljava/lang/String;" && m.params() == listOf("Ljava/lang/String;", "Ljava/util/Locale;") &&
                m.instructions().any { it.methodRef()?.name == "setScript" } && m.instructions().any { it.methodRef()?.name == "computeIfAbsent" }
        }
        val date = classes.lookup().instructions()
        val stockDate = stockClasses.lookup().instructions()
        val localeRegister = classes.lookup().implementation!!.registerCount - 1
        check(
            date[0].opcode == Opcode.INVOKE_STATIC_RANGE && date[0].methodRef()?.definingClass == "Lapp/template/extension/sofascore/DateOrder;" &&
                date[0].methodRef()?.name == "locale" && (date[0] as RegisterRangeInstruction).startRegister == localeRegister &&
                (date[0] as RegisterRangeInstruction).registerCount == 1 &&
                date[1].opcode == Opcode.MOVE_RESULT_OBJECT && (date[1] as OneRegisterInstruction).registerA == localeRegister &&
                date.drop(2).map { it.opcode } == stockDate.map { it.opcode }
        ) { "the date skeleton lookup is not wrapped by DateOrder.locale: ${date.take(3).map { it.opcode }}" }
    }

    private fun assertUpdateChatAndTabs(classes: List<ClassDef>, byType: Map<String, ClassDef>) {
        fun Method.calls(owner: String, name: String) = instructions().any { it.methodRef()?.let { c -> c.definingClass == owner && c.name == name } == true }
        // 26.11.30 registers the update-info success listener through Play Core's Task wrapper
        // (R8 `ugt`), so the listener parameter type is the stable part of the check shape.
        fun Method.takesOnSuccessListener() = instructions().any { insn ->
            insn.methodRef()?.parameterTypes?.any { it.toString() == "Lcom/google/android/gms/tasks/OnSuccessListener;" } == true
        }

        // Disable update prompts: the in-app update helper's check and flow return at once.
        // 26.11.30 replaced Task.addOnSuccessListener with ugt.e(OnSuccessListener); the same
        // predicate the patch uses is applied here so the test asserts what the patch patched.
        val helpers = classes.filter { c ->
            c.methods.any { it.name == "<init>" && it.params().firstOrNull() == "Landroidx/activity/ComponentActivity;" } &&
                c.methods.any { it.returnType == "V" && it.params().size == 2 && it.params()[0] == CONTEXT && it.takesOnSuccessListener() } &&
                c.methods.any { it.returnType == "V" && it.params().size == 2 && it.calls("Landroid/app/PendingIntent;", "getIntentSender") }
        }
        check(helpers.size <= 1) { "expected at most one in-app update helper, found ${helpers.map { it.type }}" }
        val helper = helpers.singleOrNull()
        if (helper != null) {
            val check = helper.methods.single { it.returnType == "V" && it.params().size == 2 && it.params()[0] == CONTEXT && it.takesOnSuccessListener() }
            val flow = helper.methods.single { it.returnType == "V" && it.params().size == 2 && it.calls("Landroid/app/PendingIntent;", "getIntentSender") }
            for ((label, method) in listOf("update check" to check, "update flow" to flow)) {
                check(method.instructions().first().opcode == Opcode.RETURN_VOID) { "$label ${helper.type}->${method.name} does not return at once" }
            }
        }
        // The Feed's update card (2026-11-22): the static (Context)Z holding "feed_min_version" and
        // "PREF_FEED_UPDATE_ON_VERSION" answers false at once.
        val feedCards = classes.flatMap { it.methods }.filter { m ->
            m.isStatic() && m.returnType == "Z" && m.params() == listOf(CONTEXT) &&
                m.strings().containsAll(listOf("feed_min_version", "PREF_FEED_UPDATE_ON_VERSION"))
        }
        check(feedCards.size <= 1) { "expected at most one Feed update card check, found ${feedCards.size}" }
        if (feedCards.size == 1) {
            assertForcedBoolean(feedCards.single(), expected = false, label = "Feed update card ${feedCards.single().definingClass}->${feedCards.single().name}")
        }

        // Hide match chat: the chat button helper and the button's motion method ask
        // hideChatButton(p0) first and return when it answers true.
        val fab = "Lcom/google/android/material/floatingactionbutton/ExtendedFloatingActionButton;"
        val chatHelpers = classes.flatMap { c ->
            c.methods.filter { it.isStatic() && it.returnType == "V" && it.params() == listOf(fab, "Lkotlin/jvm/functions/Function0;") &&
                "PREF_CHAT_SHOW_ANIMATED_CHAT_ICON" in it.strings() }
        }
        check(chatHelpers.size == 1) { "expected one chat button helper, found ${chatHelpers.size}" }
        val chatHelper = chatHelpers.single()
        val motionCall = chatHelper.instructions().mapNotNull { it.methodRef() }
            .firstOrNull { it.definingClass == fab && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("I") }
        val methodsToCheck = mutableListOf("chat button helper" to chatHelper)
        if (motionCall != null) {
            val motion = byType.getValue(fab).methods.single { it.name == motionCall.name && it.params() == listOf("I") }
            methodsToCheck += "chat button motion" to motion
        }
        for ((label, method) in methodsToCheck) {
            val insns = method.instructions()
            val p0 = method.implementation!!.registerCount - method.params().size - (if (method.isStatic()) 0 else 1)
            val call = insns[0]
            check(call.opcode == Opcode.INVOKE_STATIC_RANGE && call.methodRef()?.definingClass == SOFASCORE_CONTROLS &&
                call.methodRef()?.name == "hideChatButton" && (call as RegisterRangeInstruction).startRegister == p0 && call.registerCount == 1
            ) { "$label does not start with hideChatButton(p0); got ${call.opcode} ${call.methodRef()}" }
            val result = (insns[1] as? OneRegisterInstruction)?.registerA
            check(insns[1].opcode == Opcode.MOVE_RESULT && insns[2].opcode == Opcode.IF_EQZ &&
                (insns[2] as OneRegisterInstruction).registerA == result && insns[3].opcode == Opcode.RETURN_VOID
            ) { "$label: the hideChatButton gate is malformed: ${insns.take(4).map { it.opcode }}" }
            check(insns.branchTarget(2) == 4) { "$label: the gate does not fall through to the stock code" }
        }

        // Hide main tabs: every return of the tab list builder passes the list through filterMainTabs.
        val builders = classes.flatMap { c ->
            c.methods.filter { it.isStatic() && it.returnType == "Ljava/util/ArrayList;" && it.params() == listOf(CONTEXT, "Ljava/lang/String;") &&
                "should_show_world_cup" in it.strings() && "DEV_MODE_SHOW_WORLD_CUP" in it.strings() }
        }
        check(builders.size == 1) { "expected one main tab list builder, found ${builders.size}" }
        val insns = builders.single().instructions()
        // Hide Games tab: the main-tab enum (found by its <clinit> names, like the patch) holds GAMES and the
        // builder reads that very constant (the tab it adds), so the switch has something to hide.
        val mainTabEnum = classes.single { cls ->
            cls.superclass == "Ljava/lang/Enum;" && cls.methods.any { m ->
                m.name == "<clinit>" && m.strings().containsAll(listOf("MATCHES", "FAVORITES", "FEATURED_TOURNAMENT", "FEED", "FANTASY", "GAMES"))
            }
        }
        val clinit = mainTabEnum.methods.single { it.name == "<clinit>" }.instructions()
        val gamesLoad = clinit.indexOfFirst { it.stringRef() == "GAMES" }
        val gamesField = clinit.drop(gamesLoad).first { it.opcode == Opcode.SPUT_OBJECT }.let { (it as ReferenceInstruction).reference as FieldReference }
        check(gamesField.definingClass == mainTabEnum.type) { "GAMES is not stored in the main tab enum: $gamesField" }
        check(insns.any { it.opcode == Opcode.SGET_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).let { f -> f.definingClass == gamesField.definingClass && f.name == gamesField.name } }) {
            "the main tab list builder does not add the GAMES constant ${gamesField.name}"
        }
        val returns = insns.indices.filter { insns[it].opcode == Opcode.RETURN_OBJECT }
        check(returns.isNotEmpty()) { "the main tab list builder has no return-object" }
        for (ret in returns) {
            val register = (insns[ret] as OneRegisterInstruction).registerA
            val call = insns[ret - 2]
            check(call.opcode == Opcode.INVOKE_STATIC_RANGE && call.methodRef()?.definingClass == SOFASCORE_CONTROLS &&
                call.methodRef()?.name == "filterMainTabs" && (call as RegisterRangeInstruction).startRegister == register &&
                insns[ret - 1].opcode == Opcode.MOVE_RESULT_OBJECT && (insns[ret - 1] as OneRegisterInstruction).registerA == register
            ) { "main tab list return at $ret is not filtered; got ${call.opcode} ${call.methodRef()} ${insns[ret - 1].opcode}" }
        }
        // No jump may skip the filter: nothing branches straight to a return.
        val targets = insns.indices.filter { insns[it] is OffsetInstruction }.map { insns.branchTarget(it) }.toSet()
        check(returns.none { it in targets }) { "a branch skips the main tab filter" }
    }

    /**
     * [method] starts with one page gate per [gates] entry (feature id -> helper class and name), in
     * any order: the gate, then `invoke-static/range { p0 .. p1 }` of the helper; each gate's stock
     * branch lands on the next gate and the last one on the stock code, which is unchanged.
     */
    private fun assertChainedPageGates(method: Method, stockMethod: Method, gates: Map<String, Pair<String, String>>) {
        val label = "${method.definingClass}->${method.name}"
        val insns = method.instructions()
        val p0 = method.implementation!!.registerCount - 1 - method.parameterTypes.size
        val seen = mutableListOf<String>()
        var at = 0
        repeat(gates.size) {
            val id = insns.getOrNull(at)?.stringRef() ?: error("$label: no gate at $at")
            val (owner, helper) = gates[id] ?: error("$label: unexpected gate \"$id\" at $at")
            val target = assertGate(method, id, label, at)
            val call = insns[at + 4]
            check(call.opcode == Opcode.INVOKE_STATIC_RANGE && call.methodRef()?.definingClass == owner && call.methodRef()?.name == helper &&
                (call as RegisterRangeInstruction).startRegister == p0 && call.registerCount == 2
            ) { "$label: the \"$id\" gate does not call $owner->$helper(p0, p1); got ${call.opcode} ${call.methodRef()}" }
            check(target == at + 5) { "$label: the \"$id\" gate does not fall through to the next code" }
            seen += id
            at += 5
        }
        check(seen.toSet() == gates.keys) { "$label: gates $seen, expected ${gates.keys}" }
        check(insns.drop(at).map { it.opcode }.filter { it != Opcode.NOP } == stockMethod.instructions().map { it.opcode }.filter { it != Opcode.NOP }) {
            "$label: the stock code after the gates changed"
        }
        println("$label: page gates in order $seen")
    }

    /**
     * Hide from pages (2026-11-23), the Leagues tab's country row: the binder of the holder that keeps
     * the category_header_cell binding (found like the patch: the (I, I, Object)V method that casts to
     * the CollapsibleCategory model and reads its Category) starts with the QuickHide row hook, and its
     * stock code follows unchanged. The page gates are checked in assertSpoilerFree.
     */
    private fun assertQuickHideRow(classes: List<ClassDef>, stock: List<ClassDef>) {
        check(QUICK_HIDE_CLASS in classes.map { it.type }) { "QuickHide is not in the patched dex" }
        check(QUICK_HIDE.id == "sofascore.quick_hide" && !QUICK_HIDE.default) { "the Hide from pages switch changed its id or default" }
        val callers = classes.flatMap { it.methods }.filter { m ->
            m.instructions().any { it.methodRef()?.let { c -> c.definingClass == QUICK_HIDE_CLASS && c.name == "onCountryRow" } == true }
        }
        check(callers.size == 1) { "${callers.size} methods call QuickHide.onCountryRow, expected one" }
        val row = callers.single()
        val label = "${row.definingClass}->${row.name}"
        check(row.returnType == "V" && row.params() == listOf("I", "I", "Ljava/lang/Object;") && !row.isStatic()) { "$label has the wrong shape" }
        val stockRow = stock.single { it.type == row.definingClass }.methods.single { it.name == row.name && it.params() == row.params() }
        check(row.implementation!!.registerCount == stockRow.implementation!!.registerCount) { "$label: the register count changed" }

        // The model it reads: the class the stock binder casts to whose toString starts with the prefix.
        val byType = stock.associateBy { it.type }
        val model = stockRow.instructions().filter { it.opcode == Opcode.CHECK_CAST }
            .mapNotNull { ((it as ReferenceInstruction).reference as? TypeReference)?.type }
            .filter { type ->
                byType[type]?.methods?.singleOrNull { it.name == "toString" && it.parameterTypes.isEmpty() }
                    ?.strings()?.firstOrNull()?.startsWith(COLLAPSIBLE_CATEGORY_PREFIX) == true
            }.distinct().single()
        val categoryField = byType.getValue(model).fields.single { it.type == "Lcom/sofascore/model/mvvm/model/Category;" && !AccessFlags.STATIC.isSet(it.accessFlags) }

        val insns = row.instructions()
        val registers = row.implementation!!.registerCount
        val p0 = registers - 4
        val expected = listOf(
            Opcode.MOVE_OBJECT_FROM16, Opcode.IGET_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.INSTANCE_OF, Opcode.IF_EQZ,
            Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.GOTO, Opcode.CONST_4, Opcode.INVOKE_STATIC,
        )
        check(insns.take(expected.size).map { it.opcode } == expected) { "$label: the row hook is ${insns.take(expected.size).map { it.opcode }}" }
        check((insns[0] as TwoRegisterInstruction).let { it.registerA == 0 && it.registerB == p0 }) { "$label: the hook does not read p0" }
        check(insns[1].fieldRef()?.let { it.definingClass == VIEW_HOLDER && it.name == "itemView" } == true) { "$label: the hook does not read itemView" }
        check((insns[2] as TwoRegisterInstruction).let { it.registerA == 1 && it.registerB == p0 + 3 }) { "$label: the hook does not read p3 (the item)" }
        check(((insns[3] as ReferenceInstruction).reference as TypeReference).type == model) { "$label: the hook does not test for $model" }
        check(insns.branchTarget(4) == 8) { "$label: a row that is not a country does not pass null" }
        check(((insns[5] as ReferenceInstruction).reference as TypeReference).type == model) { "$label: the hook does not cast to $model" }
        check(insns[6].fieldRef()?.let { it.definingClass == model && it.name == categoryField.name } == true) { "$label: the hook does not read the row's Category" }
        check(insns.branchTarget(7) == 9) { "$label: the country path does not reach the call" }
        val call = insns[9] as FiveRegisterInstruction
        check(call.registerCount == 2 && call.registerC == 0 && call.registerD == 1 &&
            insns[9].methodRef()?.let { it.definingClass == QUICK_HIDE_CLASS && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;", "Ljava/lang/Object;") } == true
        ) { "$label: the hook does not call QuickHide.onCountryRow(itemView, category)" }
        check(insns.drop(expected.size).map { it.opcode }.filter { it != Opcode.NOP } == stockRow.instructions().map { it.opcode }.filter { it != Opcode.NOP }) {
            "$label: the stock binder changed after the hook"
        }
    }

    private fun assertHideCountries(classes: List<ClassDef>, byType: Map<String, ClassDef>, diagnostics: String) {
        fun require(type: String): ClassDef = byType[type] ?: error("$type not found in emitted dexes\n$diagnostics")
        val filter = require(COUNTRY_FILTER)
        check(HIDDEN_COUNTRIES.id == "sofascore.hidden_countries") { "the Hidden countries list id changed" }

        // Seeds: CountryFilter.seeds() returns the app's country list ("code TAB name" lines).
        val seeds = filter.methods.single { it.name == "seeds" }.instructions()
        check(seeds.getOrNull(0)?.opcode == Opcode.CONST_STRING_JUMBO && seeds.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT) {
            "CountryFilter.seeds() was not rewritten; got ${seeds.take(2).map { it.opcode }}"
        }
        val lines = ((seeds[0] as ReferenceInstruction).reference as StringReference).string.split('\n')
        check(lines.size >= 200 && lines.all { it.count { c -> c == '\t' } == 1 } &&
            listOf("AF\tAfghanistan", "EN\tEngland", "SX\tScotland", "WA\tWales", "NX\tNorthern Ireland", "XK\tKosovo").all { it in lines }
        ) { "CountryFilter.seeds() has ${lines.size} lines: ${lines.take(5)}" }

        // ReleaseApp.onCreate registers them: every return-void is preceded by CountryFilter.init().
        val onCreate = require(RELEASE_APP).methods.single { it.name == "onCreate" && it.returnType == "V" && it.parameterTypes.isEmpty() }
        val onCreateInsns = onCreate.instructions()
        val returns = onCreateInsns.indices.filter { onCreateInsns[it].opcode == Opcode.RETURN_VOID }
        check(returns.isNotEmpty() && returns.all { i ->
            onCreateInsns.getOrNull(i - 1)?.methodRef()?.let { it.definingClass == COUNTRY_FILTER && it.name == "init" } == true
        }) { "ReleaseApp.onCreate does not call CountryFilter.init() before every return-void" }
        check(onCreateInsns.count { it.methodRef()?.definingClass == COUNTRY_FILTER } == returns.size) { "CountryFilter.init() called off a return" }

        // Picker flags (2026-11-03): CountryFilter.init registers CountryIcons. Codes outside ISO
        // alpha-2 need their own case in CountryIcons (SX is ISO, Sint Maarten, but Scotland here).
        // With images (2026-11-03): CountryIcons also names Sofascore's flag image per alpha2 key.
        assertOptionIconsWired(byType, filter.methods.single { it.name == "init" }, "Lapp/template/extension/sofascore/CountryIcons;", images = true)
        val iso = java.util.Locale.getISOCountries().toSet() + "XK"
        val nonIso = lines.map { it.substringBefore('\t') }.filterNot { it in iso }.toSet()
        check((nonIso - setOf("EN", "WA", "NX", "TU", "SW")).isEmpty()) {
            "Sofascore codes outside ISO alpha-2: $nonIso; give the new ones a flag in CountryIcons"
        }

        // Each feature patch turns its part of the shared hooks on: patched() returns true.
        for (type in listOf(COUNTRY_FILTER, COMPETITION_FILTER)) {
            val patched = require(type).methods.single { it.name == "patched" && it.returnType == "Z" && it.parameterTypes.isEmpty() }
            assertForcedBoolean(patched, expected = true, label = "$type.patched()", diagnostics = diagnostics)
        }

        // Hide competitions (2026-11-03): CountryFilter.init also registers the competition logos
        // (CompetitionIcons: Sofascore's unique-tournament image, the country's flag or a trophy).
        check(HIDDEN_COMPETITIONS.id == "sofascore.hidden_competitions") { "the Hidden competitions list id changed" }
        check(require(COMPETITION_FILTER).methods.flatMap { it.strings() }
            .contains("https://img.sofascore.com/api/v1/unique-tournament/%s/image")) { "CompetitionFilter lost its logo URL" }
        check(filter.methods.single { it.name == "init" }.instructions().any {
            it.methodRef()?.let { c -> c.definingClass == COMPETITION_FILTER && c.name == "init" } == true
        }) { "CountryFilter.init() does not call CompetitionFilter.init()" }
        assertOptionIconsWired(byType, require(COMPETITION_FILTER).methods.single { it.name == "init" },
            "Lapp/template/extension/sofascore/CompetitionIcons;", images = true)
        // The picker's tree of sports and kinds (2026-12-24).
        assertCompetitionGroups(byType, COMPETITION_FILTER, "Lapp/template/extension/sofascore/SofascoreKinds;")
        assertCountryLists(byType, COUNTRY_FILTER, listOf(HIDDEN_COUNTRIES.id, HIDDEN_COUNTRIES_IN_SPORT.id), ONLY_SHOW_COUNTRIES.id)

        // Getters: iget-object vX; vX = CountryFilter.<helper>(vX); return-object vX.
        for ((type, getter, helper) in listOf(
            Triple("Lcom/sofascore/model/newNetwork/SportCategoriesResponse;", "getCategories", "filterCategories"),
            Triple("Lcom/sofascore/model/newNetwork/CategoriesForDateResponse;", "getCategories", "filterCategoryWrappers"),
            Triple("Lcom/sofascore/model/network/response/SearchResponse;", "getResults", "filterSearchResults"),
            // A country's competitions in Leagues (Hide competitions).
            Triple("Lcom/sofascore/model/newNetwork/UniqueTournamentGroupResponse;", "getUniqueTournaments", "filterUniqueTournaments"),
        )) {
            val insns = require(type).methods.single { it.name == getter && it.parameterTypes.isEmpty() }.instructions()
            val register = (insns[0] as OneRegisterInstruction).registerA
            check(insns.size == 4 && insns[0].opcode == Opcode.IGET_OBJECT &&
                insns[1].opcode == Opcode.INVOKE_STATIC_RANGE && insns[1].methodRef()?.definingClass == COUNTRY_FILTER &&
                insns[1].methodRef()?.name == helper && (insns[1] as RegisterRangeInstruction).startRegister == register &&
                (insns[1] as RegisterRangeInstruction).registerCount == 1 &&
                insns[2].opcode == Opcode.MOVE_RESULT_OBJECT && (insns[2] as OneRegisterInstruction).registerA == register &&
                insns[3].opcode == Opcode.RETURN_OBJECT && (insns[3] as OneRegisterInstruction).registerA == register
            ) { "$type.$getter is not filtered through $helper: ${insns.map { it.opcode }}" }
        }

        // Live tab, chronological view and an expanded country of the date feed: in the lambda
        // calling the request, the register returning the request's result (the result register, or
        // a move-object copy of it: categoryScheduledEvents in ro3) goes through the filter right
        // before its return, and every branch that returned it now jumps to the filter.
        // A date's popular matches in the Matches tab (2026-11-22): the (sport, countryCode, date)
        // request; the other popular-events requests are different paths. 26.12.07 renames the
        // Retrofit service (NetworkCoroutineAPI) and its methods, so each request is found by its
        // endpoint path on the service method's annotation.
        fun endpoint(path: String): Method {
            val found = classes.filter { AccessFlags.INTERFACE.isSet(it.accessFlags) }.flatMap { it.methods }
                .filter { it.implementation == null && path in it.annotationStrings() }
            check(found.size == 1) { "expected one service method for $path, found ${found.size}" }
            return found.single()
        }
        fun MethodReference.isApi(api: Method) = definingClass == api.definingClass && name == api.name &&
            returnType == api.returnType && parameterTypes.map { it.toString() } == api.parameterTypes.map { it.toString() }
        for ((path, helper) in listOf(
            SPORT_LIVE_EVENTS_PATH to "filterEventList",
            INDEXED_EVENTS_PAGE_PATH to "filterEventList",
            CATEGORY_SCHEDULED_EVENTS_PATH to "filterCategoryEvents",
            DATE_POPULAR_EVENTS_PATH to "filterEventList",
        )) {
            val api = endpoint(path)
            val callers = classes.flatMap { it.methods }.filter { m ->
                m.instructions().any { it.methodRef()?.isApi(api) == true }
            }
            check(callers.size == 1) { "expected one caller of $api, found ${callers.map { it.definingClass }}" }
            val insns = callers.single().instructions()
            val call = insns.indexOfFirst { it.methodRef()?.isApi(api) == true }
            val result = (insns[call + 1] as OneRegisterInstruction).registerA
            val hook = (call + 2 until insns.size).first {
                insns[it].opcode == Opcode.RETURN_OBJECT || insns[it].methodRef()?.definingClass == COUNTRY_FILTER
            }
            val returned = (insns.getOrNull(hook + 1) as? OneRegisterInstruction)?.registerA
            // The Live tab's answer also passes through "Hide competition types", before or after this filter.
            val others = if (path == SPORT_LIVE_EVENTS_PATH) listOf(hook - 2, hook + 2).filter { insns[it].callsAny(SOFASCORE_MATCH_FILTER) } else emptyList()
            check(path != SPORT_LIVE_EVENTS_PATH || others.size == 1) { "the Live tab's answer passes ${others.size} type filters, expected one" }
            val first = minOf(hook, others.firstOrNull() ?: hook)
            val last = maxOf(hook, others.firstOrNull() ?: hook) + 2
            others.singleOrNull()?.let { other ->
                check(insns[other].methodRef()?.name == "filterLive" && insns[other].opcode == Opcode.INVOKE_STATIC_RANGE &&
                    (insns[other] as RegisterRangeInstruction).startRegister == returned && (insns[other] as RegisterRangeInstruction).registerCount == 1 &&
                    insns[other + 1].opcode == Opcode.MOVE_RESULT_OBJECT && (insns[other + 1] as OneRegisterInstruction).registerA == returned
                ) { "the Live tab's answer is not passed through MatchFilter.filterLive" }
            }
            check(insns[hook].opcode == Opcode.INVOKE_STATIC_RANGE && insns[hook].methodRef()?.name == helper &&
                (insns[hook] as RegisterRangeInstruction).startRegister == returned &&
                (insns[hook] as RegisterRangeInstruction).registerCount == 1 &&
                insns[hook + 1].opcode == Opcode.MOVE_RESULT_OBJECT && (insns[hook + 1] as OneRegisterInstruction).registerA == returned &&
                insns[last].opcode == Opcode.RETURN_OBJECT && (insns[last] as OneRegisterInstruction).registerA == returned
            ) { "$api's result is not passed through $helper before its return" }
            check(returned == result || (call + 2 until hook).any { i ->
                insns[i].opcode == Opcode.MOVE_OBJECT && (insns[i] as TwoRegisterInstruction).let { it.registerA == returned && it.registerB == result }
            }) { "$api: the filtered register v$returned does not hold the result v$result" }
            val targets = insns.indices.filter { i ->
                insns[i] is OffsetInstruction &&
                    insns[i].opcode !in setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.FILL_ARRAY_DATA)
            }.map { insns.branchTarget(it) }
            check(first in targets && (first + 1..last).none { it in targets }) { "$api: a branch skips $helper" }
            check(insns.count { it.methodRef()?.definingClass == COUNTRY_FILTER } == 1) { "$api's lambda calls CountryFilter more than once" }
        }
        // Pinned leagues stay (the rows say so): the per-league request behind the Matches tab's
        // pinned section and a league's page is not filtered.
        val pinned = endpoint(UNIQUE_TOURNAMENT_SCHEDULED_EVENTS_PATH)
        val pinnedCallers = classes.flatMap { it.methods }.filter { m ->
            m.instructions().any { it.methodRef()?.isApi(pinned) == true }
        }
        check(pinnedCallers.isNotEmpty() && pinnedCallers.none { m -> m.instructions().any { it.methodRef()?.definingClass == COUNTRY_FILTER } }) {
            "uniqueTournamentScheduledEvents callers ${pinnedCallers.map { it.definingClass }} are missing or filtered"
        }
    }

    private fun Instruction.callsAny(owner: String) = methodRef()?.definingClass == owner

    /** The registers an invoke passes, in order. */
    private fun Instruction.arguments(): List<Int> = when (this) {
        is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
        is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
        else -> error("$opcode is no call")
    }

    private fun Instruction.result() = (this as OneRegisterInstruction).registerA

    private fun Method.sameAs(other: Method) = definingClass == other.definingClass && name == other.name &&
        returnType == other.returnType && params() == other.params()

    /** [patched] without the instructions at [added] has the opcodes of its stock method. */
    private fun assertOnlyAdded(patched: Method, stock: List<ClassDef>, added: Set<Int>) {
        val original = stock.single { it.type == patched.definingClass }.methods.single { it.sameAs(patched) }
        val left = patched.instructions().filterIndexed { i, _ -> i !in added }.map { it.opcode }.filter { it != Opcode.NOP }
        check(left == original.instructions().map { it.opcode }.filter { it != Opcode.NOP }) {
            "${patched.definingClass}->${patched.name}: more than the hook changed"
        }
        check(patched.implementation!!.registerCount == original.implementation!!.registerCount) { "${patched.name}: the register count changed" }
    }

    /**
     * Hide finished matches and Hide competition types (2026-12-24): four of the eight calls of the stock day check
     * (the lists whose day is a field of a page's view model) go to a new method beside it with the same registers; it
     * asks the stock check first and MatchFilter only about a match of the day. The other calls stay stock.
     */
    private fun assertMatchFilter(classes: List<ClassDef>, stock: List<ClassDef>) {
        val event = "Lcom/sofascore/model/mvvm/model/Event;"
        val checks = stock.flatMap { it.methods }.filter { m ->
            m.isStatic() && m.returnType == "Z" && m.params() == listOf(event, "J") && m.instructions().any { it.methodRef()?.name == "getONGOING_STATUS_TYPES" }
        }
        val dayCheck = checks.singleOrNull() ?: error("${checks.size} stock day checks, expected one")
        fun Instruction.asks(name: String) = methodRef()?.let {
            it.definingClass == dayCheck.definingClass && it.name == name && it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == dayCheck.params()
        } == true

        for ((name, filter) in listOf(SHOWS_MATCH to "keeps", SHOWS_PINNED_MATCH to "keepsPinned")) {
            val shows = classes.single { it.type == dayCheck.definingClass }.methods.single { it.name == name }
            val body = shows.instructions()
            val p0 = shows.implementation!!.registerCount - 3
            check(shows.isStatic() && AccessFlags.PUBLIC.isSet(shows.accessFlags) && p0 == 1 && shows.params() == dayCheck.params()) { "$name has the wrong shape" }
            check(body.map { it.opcode } == listOf(
                Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.RETURN,
            ) && body[0].asks(dayCheck.name) && body[3].callsAny(SOFASCORE_MATCH_FILTER) && body[3].methodRef()?.name == filter &&
                body[0].arguments() == listOf(p0, p0 + 1, p0 + 2) && body[3].arguments() == body[0].arguments() &&
                listOf(1, 2, 4, 5).all { body[it].result() == 0 } && body.branchTarget(2) == 5
            ) { "$name does not ask the stock check and then MatchFilter: ${body.map { it.opcode }}" }
        }
        // The stock check itself is unchanged.
        assertOnlyAdded(classes.single { it.type == dayCheck.definingClass }.methods.single { it.sameAs(dayCheck) }, stock, emptySet())

        var replaced = 0
        var kept = 0
        var pinned = 0
        for (method in stock.flatMap { it.methods }) {
            val before = method.instructions()
            val calls = before.indices.filter { before[it].asks(dayCheck.name) }
            if (calls.isEmpty()) continue
            val label = "${method.definingClass}->${method.name}"
            val patched = classes.single { it.type == method.definingClass }.methods.single { it.sameAs(method) }.instructions()
            val now = patched.indices.filter { patched[it].asks(dayCheck.name) || patched[it].asks(SHOWS_MATCH) || patched[it].asks(SHOWS_PINNED_MATCH) }
            check(now.size == calls.size) { "$label: ${now.size} day checks, stock has ${calls.size}" }
            for ((was, at) in calls.zip(now)) {
                val day = before[was - 1].takeIf { it.opcode == Opcode.IGET_WIDE }?.fieldRef()?.definingClass
                val list = day != null && stock.single { it.type == day }.methods.any { it.name == "<init>" && "ARG_TIMESTAMP" in it.strings() }
                // Pinned leagues: the list that also leaves out tennis qualifications.
                val pinnedList = list && before.drop(was).take(20).any { it.methodRef()?.name == "getQualificationOrPreliminary" }
                check(patched[at].asks(if (pinnedList) SHOWS_PINNED_MATCH else if (list) SHOWS_MATCH else dayCheck.name)) { "$label: the day check at $at is ${patched[at].methodRef()}, list=$list" }
                check(patched[at].opcode == before[was].opcode && patched[at].arguments() == before[was].arguments() &&
                    patched[at + 1].opcode == Opcode.MOVE_RESULT && patched[at + 1].result() == before[was + 1].result()
                ) { "$label: the day check at $at has other registers" }
                if (list) replaced++ else kept++
                if (pinnedList) pinned++
            }
        }
        check(pinned == 1) { "$pinned lists of pinned leagues, expected one" }
        check(replaced == DAY_LIST_SITES && kept == 4) { "$replaced day checks replaced and $kept kept, expected $DAY_LIST_SITES and 4" }
        check((HIDE_COMPETITION_TYPES + HIDE_FINISHED_MATCHES + KICKOFF_HOURS).none { it.default }) { "a match filter is on by default" }
        val ids = classes.single { it.type == SOFASCORE_MATCH_FILTER }.methods.flatMap { it.strings() }
        check((HIDE_COMPETITION_TYPES + HIDE_FINISHED_MATCHES + KICKOFF_HOURS).all { it.id in ids }) { "MatchFilter does not read every switch" }
        check(KICKOFF_HOURS.id == "sofascore.kickoff_hours" && KICKOFF_HOURS.kind == HevalFeatureKind.HOURS) { "the two times changed their id or kind" }
    }

    /**
     * Copy match statistics (2026-12-26): the statistics tab hands its period over right before it creates its list,
     * behind the switch and in the register of that list; the stand-ins of CopyStatistics call the app's own two
     * translations. The two menu gates are checked in assertMenusAndSubjects.
     */
    private fun assertCopyStatistics(classes: List<ClassDef>, stock: List<ClassDef>) {
        check(COPY_STATISTICS.id == "sofascore.copy_statistics" && !COPY_STATISTICS.default) { "Copy match statistics changed its id or default" }
        val string = "Ljava/lang/String;"
        val context = "Landroid/content/Context;"
        val original = stock.flatMap { it.methods }.filter {
            it.returnType == "V" && it.params().isEmpty() && it.strings().containsAll(listOf("statisticsList", "DISTANCE_COVERED_SEEN_COUNTER"))
        }.let { it.singleOrNull() ?: error("${it.size} stock statistics lists, expected one") }
        val at = original.shownPeriod()
        val list = classes.single { it.type == original.definingClass }.methods.single { it.sameAs(original) }
        val code = list.instructions()
        check(assertGate(list, COPY_STATISTICS.id, "the statistics list", at.index) == at.index + 6) { "the statistics hook does not fall through to the list" }
        check(code[at.index].result() == at.scratch) { "the statistics gate uses v${code[at.index].result()}, expected v${at.scratch}" }
        val read = code[at.index + 4]
        val field = original.contextField()
        check(read.opcode == Opcode.IGET_OBJECT && (read as TwoRegisterInstruction).let { it.registerA == at.scratch && it.registerB == at.adapter } &&
            read.fieldRef()?.let { it.definingClass == field.definingClass && it.name == field.name && it.type == context } == true
        ) { "the statistics hook does not read the list's Context" }
        val call = code[at.index + 5]
        check(call.opcode == Opcode.INVOKE_STATIC && call.callsAny(SOFASCORE_COPY_STATISTICS) && call.methodRef()?.name == "onShown" &&
            call.arguments() == listOf(at.scratch, at.period)
        ) { "the statistics hook does not hand over the context and the period: ${call.methodRef()}" }
        assertOnlyAdded(list, stock, (at.index until at.index + 6).toSet())
        check(classes.flatMap { it.methods }.count { m -> m.instructions().any { it.callsAny(SOFASCORE_COPY_STATISTICS) && it.methodRef()?.name == "onShown" } } == 1) {
            "CopyStatistics.onShown is not called from exactly one method"
        }

        val helper = classes.single { it.type == SOFASCORE_COPY_STATISTICS }
        for ((name, known) in mapOf("statisticName" to listOf("Accumulated Fouls", "Comeback to win"), "periodName" to listOf("ALL_PERIODS", "OT5"))) {
            val app = stock.flatMap { it.methods }.single {
                it.isStatic() && it.returnType == string && it.params() == listOf(context, string, string) && it.strings().containsAll(known)
            }
            val body = helper.methods.single { it.name == name }
            val p0 = body.implementation!!.registerCount - 3
            val insns = body.instructions()
            check(body.isStatic() && body.params() == app.params() && insns.take(3).map { it.opcode } ==
                listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT) &&
                insns[0].methodRef()?.let { it.definingClass == app.definingClass && it.name == app.name } == true &&
                insns[0].arguments() == listOf(p0, p0 + 1, p0 + 2) && insns[1].result() == p0 && insns[2].result() == p0
            ) { "CopyStatistics.$name does not answer with the app's ${app.definingClass}->${app.name}" }
        }
    }

    /** Quiet hours and Separate red card and penalty alerts (2026-12-24): the push receiver's two values and the builder's silent flag. */
    private fun assertAlerts(classes: List<ClassDef>, stock: List<ClassDef>) {
        val push = classes.single { it.type == "Lcom/sofascore/results/firebase/push/FCMListenerService;" }.methods.single { it.name == "onMessageReceived" }
        val insns = push.instructions()
        check(insns.filter { it.callsAny(SOFASCORE_ALERTS) }.map { it.methodRef()!!.name }.sorted() == listOf("channelFor", "speaks")) { "the push receiver's calls of Alerts changed" }

        // vX = getBoolean(PREF_NOTIFICATION_TTS); vX = speaks(vX).
        val speaks = insns.indexOfFirst { it.callsAny(SOFASCORE_ALERTS) && it.methodRef()?.name == "speaks" }
        val spoken = insns[speaks - 1].result()
        check(insns[speaks - 2].methodRef()?.name == "getBoolean" && insns[speaks - 1].opcode == Opcode.MOVE_RESULT &&
            insns.subList(speaks - 5, speaks - 2).any { it.stringRef() == TTS_SETTING } &&
            insns[speaks].arguments() == listOf(spoken) && insns[speaks + 1].opcode == Opcode.MOVE_RESULT && insns[speaks + 1].result() == spoken
        ) { "the read-aloud setting is not passed through speaks" }

        // vC = setting.getChannelId(); vC = channelFor(setting, vC, manager); manager.getNotificationChannel(vC).
        val own = insns.indexOfFirst { it.callsAny(SOFASCORE_ALERTS) && it.methodRef()?.name == "channelFor" }
        val channel = insns[own - 1].result()
        val lookup = insns.drop(own + 2).first { it.methodRef()?.name == "getNotificationChannel" }
        check(insns[own - 2].methodRef()?.let { it.definingClass == NOTIFICATION_SETTING && it.name == "getChannelId" } == true &&
            insns[own].arguments() == listOf(insns[own - 2].arguments().single(), channel, lookup.arguments()[0]) &&
            insns[own + 1].opcode == Opcode.MOVE_RESULT_OBJECT && insns[own + 1].result() == channel && lookup.arguments()[1] == channel
        ) { "the alert's channel is not passed through channelFor" }
        val targets = insns.indices.filter { insns[it] is OffsetInstruction && !insns[it].opcode.name.contains("switch") && insns[it].opcode != Opcode.FILL_ARRAY_DATA }
            .map { insns.branchTarget(it) }.toSet()
        check(listOf(speaks, speaks + 1, speaks + 2, own, own + 1, own + 2).none { it in targets }) { "a jump skips an alert hook" }

        // NotificationCompat.Builder.build: if (quiet()) this.silent = true, then the stock code.
        val builders = classes.flatMap { it.methods }.filter { m -> m.instructions().any { it.callsAny(SOFASCORE_ALERTS) && it.methodRef()?.name == "quiet" } }
        val build = builders.singleOrNull() ?: error("${builders.size} methods ask quiet(), expected the notification builder")
        check(build.returnType == "Landroid/app/Notification;" && build.params().isEmpty() && "androidx.core.app.extra.COMPAT_TEMPLATE" in build.strings()) { "quiet() is asked in ${build.definingClass}->${build.name}" }
        val start = build.instructions()
        val self = build.implementation!!.registerCount - 1
        check(start.take(4).map { it.opcode } == listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.IPUT_BOOLEAN) &&
            start[1].result() == 0 && start[2].result() == 0 && start.branchTarget(2) == 4 && self > 0 &&
            (start[3] as TwoRegisterInstruction).let { it.registerA == 0 && it.registerB == self }
        ) { "the builder does not set its flag from quiet(): ${start.take(4).map { it.opcode }}" }
        assertOnlyAdded(build, stock, setOf(0, 1, 2, 3))
        // That flag is the one the stock app sets itself for an alert without sound, and androidx reads it right before "silent".
        val silent = start[3].fieldRef()!!
        val flags = insns.filter { it.opcode == Opcode.IPUT_BOOLEAN }.mapNotNull { it.fieldRef() }.filter { it.definingClass == build.definingClass }
        check(flags.map { it.name }.toSet() == setOf(silent.name) && silent.type == "Z") { "the stock app sets ${flags.map { it.name }}, the hook ${silent.name}" }
        val readers = stock.flatMap { it.methods }.filter { m -> m.name == "<init>" && m.params() == listOf(build.definingClass) && "silent" in m.strings() }
        val reader = readers.single().instructions()
        val group = reader.indexOfFirst { it.stringRef() == "silent" }
        check(reader.take(group).last { it.opcode == Opcode.IGET_BOOLEAN }.fieldRef()?.name == silent.name) { "androidx does not read ${silent.name} for a silent notification" }
        check(!QUIET_HOURS.default && !ALERT_CHANNELS.default) { "an alert feature is on by default" }
    }

    /** The indexes a branch of this code lands on. */
    private fun List<Instruction>.jumpTargets(): Set<Int> =
        indices.filter { this[it] is OffsetInstruction && !this[it].opcode.name.contains("switch") && this[it].opcode != Opcode.FILL_ARRAY_DATA }
            .map { branchTarget(it) }.toSet()

    /** Delay alerts (2026-12-25): the entry hook is checked in assertPushesBlocked; here the rest it needs. */
    private fun assertDelayAlerts(classes: List<ClassDef>, stock: List<ClassDef>) {
        fun List<ClassDef>.push() = single { it.type == "Lcom/sofascore/results/firebase/push/FCMListenerService;" }.methods.single { it.name == "onMessageReceived" }.instructions()
        val insns = classes.push()
        check(insns.filter { it.callsAny(SOFASCORE_DELAYED_ALERTS) }.map { it.methodRef()!!.name } == listOf("holds", "startSpeech")) { "the push receiver's calls of DelayedAlerts changed" }

        // The read-aloud service is started through the extension, with the registers of the stock call and its Intent.
        val speech = insns.single { it.callsAny(SOFASCORE_DELAYED_ALERTS) && it.methodRef()?.name == "startSpeech" }
        val stockStart = stock.push().single { it.methodRef()?.name == "startForegroundService" }
        check(speech.opcode == Opcode.INVOKE_STATIC && speech.arguments() == stockStart.arguments() && stockStart.arguments().size == 2 &&
            speech.methodRef()!!.let { it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "Landroid/content/Intent;") }
        ) { "the read-aloud service is not started with the stock context and intent" }
        check(insns.none { it.methodRef()?.name == "startForegroundService" }) { "a service is still started directly" }

        // The app's start asks again for held alerts: init(p0) among the calls onCreate starts with.
        val onCreate = classes.single { it.type == RELEASE_APP }.methods.single { it.name == "onCreate" && it.params().isEmpty() }
        val init = onCreate.instructions().takeWhile { it.opcode == Opcode.INVOKE_STATIC_RANGE }.single { it.callsAny(SOFASCORE_DELAYED_ALERTS) }
        check(init.methodRef()?.name == "init" && init.arguments() == listOf(onCreate.parameterRegister(0))) { "ReleaseApp.onCreate does not call DelayedAlerts.init(p0) at its start" }

        // What the extension looks up by name: the receiver, the action its service takes, and the message's constructor.
        val helper = classes.filter { it.type.startsWith(SOFASCORE_DELAYED_ALERTS.removeSuffix(";")) }.flatMap { c -> c.methods.flatMap { it.strings() } }
        val receiver = "com.google.firebase.iid.FirebaseInstanceIdReceiver"
        val action = "com.google.firebase.messaging.RECEIVE_DIRECT_BOOT"
        check(receiver in helper && action in helper) { "DelayedAlerts no longer sends $action to $receiver" }
        check(stock.any { it.type == "L${receiver.replace('.', '/')};" } && stock.any { c -> c.methods.any { it.name == "handleIntent" && action in it.strings() } }) {
            "the app has no $receiver, or its push service does not take $action"
        }
        check(stock.single { it.type == "Lcom/google/firebase/messaging/RemoteMessage;" }.methods.any { it.name == "<init>" && it.params() == listOf("Landroid/os/Bundle;") }) {
            "RemoteMessage cannot be made from a Bundle"
        }
        check(DELAY_ALERTS_FEATURES.none { it.default } && DELAY_ALERTS_FEATURES.all { it.id in helper } && DELAY_ALERTS_FEATURES.map { it.choice }.distinct().size == 1) {
            "the Delay alerts choice is on by default, or DelayedAlerts does not read every option"
        }
    }

    /** Full standings details (2026-12-25): the difference column's sport test, the logo flag of the row layout and the cell text. */
    private fun assertFullStandings(classes: List<ClassDef>, stock: List<ClassDef>) {
        val layoutType = stock.dataClass("StandingsRowLayout(cardWidth=") // Once: it reads the whole app.
        val layout = stock.single { it.type == layoutType }
        val mode = layout.fields.single { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type.startsWith("L") }
        val columns = stock.single { c -> c.superclass == "Ljava/lang/Enum;" && c.methods.any { it.name == "<clinit>" && it.strings().containsAll(STANDINGS_COLUMNS) } }
        val difference = findEnumConstantField(columns.type, columns.methods.single { it.name == "<clinit>" }.instructions(), DIFFERENCE_COLUMN)

        fun caller(name: String): Pair<Method, Int> {
            val callers = classes.filterNot { it.type.startsWith("Lapp/template/extension/") }.flatMap { it.methods }
                .filter { m -> m.instructions().any { it.callsAny(SOFASCORE_STANDINGS_DETAILS) && it.methodRef()?.name == name } }
            val method = callers.singleOrNull() ?: error("${callers.size} methods call StandingsDetails.$name")
            val sites = method.instructions().indices.filter { method.instructions()[it].callsAny(SOFASCORE_STANDINGS_DETAILS) }
            return method to (sites.singleOrNull() ?: error("StandingsDetails.$name is called ${sites.size} times"))
        }

        // vX = sports.contains(sport); vX = showsDifference(vX, sport); if (vX == 0 && column == SCORE_DIFF) skip.
        val (table, has) = caller("showsDifference")
        table.instructions().let { insns ->
            val answer = insns[has - 1].result()
            check(insns[has - 1].opcode == Opcode.MOVE_RESULT && insns[has - 2].methodRef()?.let { it.definingClass == "Ljava/util/Set;" && it.name == "contains" } == true &&
                insns[has].arguments() == listOf(answer, insns[has - 2].arguments()[1]) && insns[has + 1].opcode == Opcode.MOVE_RESULT && insns[has + 1].result() == answer &&
                insns[has + 2].opcode == Opcode.IF_NEZ && insns[has + 2].result() == answer && insns[has + 3].opcode == Opcode.SGET_OBJECT &&
                insns[has + 3].fieldRef() == difference && insns[has + 4].opcode == Opcode.IF_EQ
            ) { "the difference column's sport test is not passed through showsDifference" }
            check(insns.jumpTargets().none { it in has..has + 2 }) { "a jump skips the difference column hook" }
            assertOnlyAdded(table, stock, setOf(has, has + 1))
        }

        // new StandingsRowLayout(width, mode, showsLogos(mode, isWide), ...): both ways to the constructor run the hook.
        val (builder, logos) = caller("showsLogos")
        builder.instructions().let { insns ->
            val made = insns[logos + 2]
            check(made.methodRef()?.let { it.definingClass == layout.type && it.name == "<init>" && it.parameterTypes.take(3).map(CharSequence::toString) == listOf("F", mode.type, "Z") } == true) {
                "showsLogos is not followed by the row layout; got ${made.methodRef()}"
            }
            val (modeRegister, wide) = made.arguments().subList(2, 4)
            check(insns[logos].arguments() == listOf(modeRegister, wide) && insns[logos + 1].opcode == Opcode.MOVE_RESULT && insns[logos + 1].result() == wide) {
                "the row layout's isWide is not passed through showsLogos"
            }
            check(insns.jumpTargets().let { logos in it && logos + 1 !in it && logos + 2 !in it }) { "a jump skips the logo hook" }
            assertOnlyAdded(builder, stock, setOf(logos, logos + 1))
        }

        // vS = getFontScale(); vS = cellScale(vS, layout.mode); if (vS > 1f). The mode borrows the register of the 1.0.
        val (cells, scaled) = caller("cellScale")
        cells.instructions().let { insns ->
            val scale = insns[scaled - 3].result()
            val borrowed = insns[scaled - 1].let { (it as TwoRegisterInstruction).registerA }
            val one = insns[scaled + 2]
            check(insns[scaled - 4].methodRef()?.name == "getFontScale" && insns[scaled - 3].opcode == Opcode.MOVE_RESULT &&
                insns[scaled].arguments() == listOf(scale, borrowed) && insns[scaled + 1].opcode == Opcode.MOVE_RESULT && insns[scaled + 1].result() == scale &&
                one is NarrowLiteralInstruction && one.narrowLiteral == 1f.toRawBits() && one.result() == borrowed && insns[scaled + 3].opcode == Opcode.CMPL_FLOAT
            ) { "the standings cells' font scale is not passed through cellScale" }
            val words = cells.params().map { if (it == "J" || it == "D") 2 else 1 }
            val parameter = cells.implementation!!.registerCount - words.sum() + words.take(cells.params().indexOf(layout.type)).sum()
            check(insns[scaled - 2].opcode == Opcode.MOVE_OBJECT_FROM16 && (insns[scaled - 2] as TwoRegisterInstruction).let { it.registerA == borrowed && it.registerB == parameter } &&
                insns[scaled - 1].fieldRef()?.let { it.definingClass == layout.type && it.name == mode.name } == true && insns.take(scaled).none { it.opcode.setsRegister() && it.opcode != Opcode.CHECK_CAST && (it as? OneRegisterInstruction)?.registerA == parameter }
            ) { "cellScale does not get the mode of the table's layout" }
            check(insns.jumpTargets().none { it in scaled - 2..scaled + 2 }) { "a jump skips the cell text hook" }
            assertOnlyAdded(cells, stock, setOf(scaled - 2, scaled - 1, scaled, scaled + 1))
        }
        check(!FULL_STANDINGS.default) { "Full standings details is on by default" }
    }

    /** The class whose generated toString holds [prefix]. */
    private fun List<ClassDef>.dataClass(prefix: String) = single { c -> c.methods.any { it.name == "toString" && prefix in it.strings() } }.type

    /** Hide in line-ups (2026-12-24): the arguments of the three constructor calls that pass through Lineups, and nothing else. */
    private fun assertLineups(classes: List<ClassDef>, stock: List<ClassDef>) {
        check(HIDE_IN_LINEUPS.map { it.id } == listOf("sofascore.lineup_hide_ratings", "sofascore.lineup_hide_events") && HIDE_IN_LINEUPS.none { it.default })
        val hooked = classes.flatMap { it.methods }.filter { m -> m.instructions().any { it.callsAny(SOFASCORE_LINEUPS) } }
        check(hooked.size == 2 && hooked.all { it.params().first() == "Lcom/sofascore/model/mvvm/model/PlayerData;" }) { "Lineups is called from ${hooked.map { it.definingClass }}" }
        // Per constructor: argument position -> the Lineups method, in call order.
        val expected = mapOf(
            stock.dataClass("LineupFieldPlayerUIModel(id=") to
                listOf(5 to "rating", 17 to "rating", 22 to "rating", 15 to "event", 16 to "event", 18 to "event", 19 to "event", 20 to "event"),
            stock.dataClass("LineupsListPlayerChipData(showRating=") to listOf(1 to "rating", 5 to "rating"),
            stock.dataClass("LineupsListPlayerUiModel(playerId=") to listOf(4 to "rating", 5 to "icons", 6 to "icons"),
        )
        val seen = mutableSetOf<String>()
        for (method in hooked) {
            val insns = method.instructions()
            val added = mutableSetOf<Int>()
            for ((type, values) in expected) {
                val call = insns.indices.singleOrNull { insns[it].opcode == Opcode.INVOKE_DIRECT_RANGE && insns[it].methodRef()?.definingClass == type } ?: continue
                seen += type
                val constructor = insns[call].methodRef()!!
                val target = insns[call].arguments()
                val found = mutableListOf<Pair<Int, String>>()
                // Walk back over the inserted calls.
                var at = call
                while (true) {
                    val casts = insns[at - 1].opcode == Opcode.CHECK_CAST && insns[at - 3].callsAny(SOFASCORE_LINEUPS)
                    val copies = insns[at - 1].opcode == Opcode.MOVE_RESULT_OBJECT && insns.getOrNull(at - 4)?.callsAny(SOFASCORE_LINEUPS) == true
                    val from = if (casts) at - 3 else if (copies) at - 4 else if (insns[at - 2].callsAny(SOFASCORE_LINEUPS)) at - 2 else break
                    val register = insns[from].arguments().single()
                    val position = target.indexOf(register)
                    check(position > 0 && (from + 1 until at).all { i -> if (i == from + 2 && copies) insns[i].arguments() == listOf(register) else insns[i].result() == register }) {
                        "${method.name}: v$register does not get its own value back at $from"
                    }
                    val wanted = constructor.parameterTypes[position - 1].toString()
                    val answered = when {
                        casts -> ((insns[at - 1] as ReferenceInstruction).reference as TypeReference).type
                        copies -> insns[from + 2].methodRef()!!.returnType
                        else -> insns[from].methodRef()!!.returnType
                    }
                    check(answered == wanted) { "${method.name}: argument $position of $type gets a $answered, expected $wanted" }
                    found.add(0, position to insns[from].methodRef()!!.name)
                    added += from until at
                    at = from
                }
                check(found == values) { "$type: the filtered arguments are $found, expected $values" }
                val jumps = insns.indices.filter { insns[it] is OffsetInstruction && it !in added }.map { insns.branchTarget(it) }
                check(jumps.none { it in at + 1..call }) { "$type: a jump skips a line-up filter" }
            }
            assertOnlyAdded(method, stock, added)
        }
        check(seen == expected.keys) { "line-up models hooked: $seen, expected ${expected.keys}" }
    }

    /** Hide player sheet sections and the calendar entry's place (2026-12-24). */
    private fun assertPlayerSheetAndCalendar(classes: List<ClassDef>, stock: List<ClassDef>) {
        val state = stock.dataClass("PESMState(selectedPlayer=")
        val constructor = classes.single { it.type == state }.methods.single { it.name == "<init>" }
        val insns = constructor.instructions()
        val p2 = constructor.implementation!!.registerCount - 2
        val list = constructor.params()[1]
        check(insns.take(4).map { it.opcode } == listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT_OBJECT) &&
            insns[0].callsAny(SOFASCORE_PLAYER_SHEET) && insns[0].methodRef()?.name == "keep" && insns[2].methodRef()?.returnType == list &&
            insns[2].methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf("Ljava/lang/Iterable;") &&
            listOf(0, 2).all { insns[it].arguments() == listOf(p2) } && listOf(1, 3).all { insns[it].result() == p2 }
        ) { "$state.<init> does not filter its sections first: ${insns.take(4).map { it.opcode }}" }
        assertOnlyAdded(constructor, stock, setOf(0, 1, 2, 3))
        val names = classes.single { it.type == SOFASCORE_PLAYER_SHEET }.methods.single { it.name == "classes" }.instructions()
        val expected = SHEET_SECTIONS.flatMap { section ->
            section.classes.map { "${section.key}\t${stock.dataClass(it).removePrefix("L").removeSuffix(";").replace('/', '.')}" }
        }
        check(names[0].stringRef() == expected.joinToString("\n") && names[1].opcode == Opcode.RETURN_OBJECT) { "PlayerSheet.classes() is ${names[0].stringRef()}, expected $expected" }
        check(expected.size == 6 && expected.toSet().size == 6 && SHEET_SECTIONS.none { it.feature.default }) { "the section classes are not six different ones" }

        val clicks = classes.flatMap { it.methods }.filter { m -> m.instructions().any { it.callsAny(SOFASCORE_COPY_MATCH) && it.methodRef()?.name == "addPlace" } }
        val click = clicks.singleOrNull() ?: error("${clicks.size} methods call addPlace, expected the calendar button")
        check(click.name == "onClick" && "add_to_calendar_button" in click.strings()) { "addPlace is called from ${click.definingClass}->${click.name}" }
        // The stadium and the TV channels (2026-12-27) each add one call right after the end time, in either order.
        val steps = click.instructions()
        val added = steps.indices.filter { steps[it].methodRef()?.definingClass?.startsWith("Lapp/template/extension/") == true }
        val first = added.first()
        val match = (0 until first).last { steps[it].methodRef()?.definingClass == "Lcom/sofascore/model/mvvm/model/Event;" }
        check(added == listOf(first, first + 1) && added.map { steps[it].methodRef()!!.let { hook -> hook.definingClass to hook.name } }.toSet() ==
            setOf(SOFASCORE_COPY_MATCH to "addPlace", SOFASCORE_CALENDAR_TV to "addChannels")
        ) { "the calendar button's hooks are ${added.map { steps[it].methodRef() }}" }
        check(steps[first - 1].methodRef()?.let { it.definingClass == "Landroid/content/Intent;" && it.name == "putExtra" && it.parameterTypes.last().toString() == "J" } == true &&
            added.all { steps[it].arguments() == listOf(steps[match].arguments().first(), steps[first - 1].arguments().first()) } &&
            steps.drop(first).any { it.methodRef()?.name == "startActivity" }
        ) { "the calendar button's hooks do not get the match and the calendar intent" }
        // The app's own description (the match's link) is there before the channels are added to it.
        check((0 until first).any { steps[it].stringRef() == "description" }) { "the calendar entry has no description before the hooks" }
        assertOnlyAdded(click, stock, added.toSet())
    }

    /** Add TV channels to calendar entries (2026-12-27): the TV block's setter and the four readers of its data. */
    private fun assertCalendarTv(classes: List<ClassDef>, stock: List<ClassDef>) {
        val data = "Lcom/sofascore/results/event/details/view/tv/model/TvChannelData;"
        val setter = classes.flatMap { it.methods }.single { it.name == "setTvChannelsListData" }
        val insns = setter.instructions()
        val self = setter.implementation!!.registerCount - 2
        val load = insns[0] as TwoRegisterInstruction
        check(insns[0].opcode == Opcode.IGET_OBJECT && insns[0].fieldRef()?.let { it.definingClass == setter.definingClass && it.type == data } == true &&
            load.registerB == self && load.registerA < self && insns[1].methodRef()?.let { it.definingClass == SOFASCORE_CALENDAR_TV && it.name == "remember" } == true &&
            insns[1].arguments() == listOf(load.registerA, self + 1)
        ) { "the TV block does not hand over its match and list first: ${insns.take(2).map { it.opcode }}" }
        assertOnlyAdded(setter, stock, setOf(0, 1))
        // The block sets its match before it asks for the list to be shown.
        val filler = stock.single { it.type == setter.definingClass }.methods.single { it.params().firstOrNull() == data }.instructions()
        val stored = filler.indexOfFirst { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef()?.type == data }
        check(stored >= 0 && stored < filler.indexOfFirst { it.methodRef()?.name == "setTvChannelsListData" }) { "the TV block's match is set after its list" }

        val list = setter.params().single()
        val channel = stock.dataClass("TvChannelUiModel(id=")
        check(stock.dataClass("TvChannelsListData(selectedCountry=") == list) { "the TV block takes $list" }
        val source = ModelSource({ type -> stock.firstOrNull { it.type == type } }, { action -> stock.forEach(action) })
        fun field(type: String, label: String) = toStringField(stock.single { it.type == type }, label, source)
        val expected = mapOf(
            "matchId" to field(data, "TvChannelData(eventId="),
            "type" to field(data, ", tvType="),
            "channels" to field(list, ", tvChannels="),
            "channelName" to field(channel, ", name="),
        )
        check(expected.getValue("matchId").type == "I" && expected.getValue("channelName").type == "Ljava/lang/String;") { "the TV fields are $expected" }
        val helper = classes.single { it.type == SOFASCORE_CALENDAR_TV }
        for ((name, field) in expected) {
            val reader = helper.methods.single { it.name == name }.instructions()
            check(reader[0].opcode == Opcode.CHECK_CAST && reader[1].opcode in setOf(Opcode.IGET, Opcode.IGET_OBJECT) && reader[2].opcode in setOf(Opcode.RETURN, Opcode.RETURN_OBJECT) &&
                reader[1].fieldRef()?.let { it.definingClass == field.definingClass && it.name == field.name && it.type == field.type } == true
            ) { "CalendarTv.$name reads ${reader[1].fieldRef()}, expected $field" }
        }
        val channelStrings = helper.methods.flatMap { it.strings() }
        check(CALENDAR_TV.id in channelStrings && "EVENT" in channelStrings) { "CalendarTv never asks for its switch or the match type" }
        check(stock.single { it.type == "Lcom/sofascore/model/TvType;" }.fields.any { it.name == "EVENT" }) { "TvType has no EVENT" }
    }

    /** Hide news with chosen words (2026-12-27): the news card builder answers null for a hidden post, else stock. */
    private fun assertNewsWords(classes: List<ClassDef>, stock: List<ClassDef>) {
        val builders = classes.flatMap { it.methods }.filter { it.params().dropLast(1) == NEWS_CARD_PARAMETERS && !it.isStatic() }
        val builder = builders.singleOrNull() ?: error("${builders.size} news card builders, expected one")
        val insns = builder.instructions()
        val post = builder.implementation!!.registerCount - builder.params().size
        check(insns.take(5).map { it.opcode } == listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_4, Opcode.RETURN_OBJECT) &&
            insns[0].callsAny(SOFASCORE_NEWS_WORDS) && insns[0].methodRef()?.name == "hidden" && insns[0].arguments() == listOf(post) &&
            (insns[3] as NarrowLiteralInstruction).narrowLiteral == 0 && listOf(1, 2, 3, 4).map { insns[it].result() }.distinct().size == 1 && insns[1].result() < post
        ) { "the news card builder does not ask for its post first: ${insns.take(5).map { it.opcode }}" }
        // "Not hidden" goes on with the first stock instruction.
        val offsets = insns.runningFold(0) { at, insn -> at + insn.codeUnits }
        check(offsets[2] + (insns[2] as OffsetInstruction).codeOffset == offsets[5]) { "a post that stays skips stock code" }
        assertOnlyAdded(builder, stock, setOf(0, 1, 2, 3, 4))
        // The stock builder answers null itself for a post it cannot show, which is what its callers are made for.
        val original = stock.single { it.type == builder.definingClass }.methods.single { it.sameAs(builder) }.instructions()
        val places = original.runningFold(0) { at, insn -> at + insn.codeUnits }
        val nulls = original.filter { it.opcode == Opcode.CONST_4 && (it as NarrowLiteralInstruction).narrowLiteral == 0 }.map { it.result() }.toSet()
        check(original.withIndex().any { (i, insn) ->
            // if-eqz card -> return-object null
            insn.opcode == Opcode.IF_EQZ && original.getOrNull(places.indexOf(places[i] + (insn as OffsetInstruction).codeOffset))
                ?.let { it.opcode == Opcode.RETURN_OBJECT && it.result() in nulls } == true
        }) {
            "the news card builder never answers null any more"
        }
        val helper = classes.single { it.type == SOFASCORE_NEWS_WORDS }
        for ((name, getter) in mapOf("headline" to "getHeader", "text" to "getDescription")) {
            val reader = helper.methods.single { it.name == name }.instructions()
            check(reader[1].methodRef()?.let { it.definingClass == NEWS_CARD_PARAMETERS.first() && it.name == getter } == true && reader[3].opcode == Opcode.RETURN_OBJECT) { "NewsWords.$name reads ${reader[1].methodRef()}" }
        }
        check(HIDE_NEWS_WORDS.id in helper.methods.flatMap { it.strings() }) { "NewsWords never asks for its list" }
    }

    /** `sget-object Boolean.FALSE` into some register, then `return-object` of that register. */
    private fun assertReturnsBooleanFalse(method: Method, label: String) {
        val insns = method.instructions()
        val load = insns.getOrNull(0)
        val field = (load as? ReferenceInstruction)?.reference as? FieldReference
        check(
            load?.opcode == Opcode.SGET_OBJECT && field?.definingClass == "Ljava/lang/Boolean;" && field.name == "FALSE" &&
                insns.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT &&
                (insns[1] as OneRegisterInstruction).registerA == (load as OneRegisterInstruction).registerA
        ) { "$label does not return Boolean.FALSE first; got ${insns.take(2).map { it.opcode }}" }
    }

    private fun assertStartupAndSpeed(classes: List<ClassDef>, byType: Map<String, ClassDef>, diagnostics: String) {
        fun require(type: String): ClassDef = byType[type] ?: error("$type not found in emitted dexes\n$diagnostics")
        fun ClassDef.single(name: String, returnType: String, params: List<String>) =
            methods.single { it.name == name && it.returnType == returnType && it.params() == params }

        // Disable ads: the ad SDK lifecycle providers report success without starting anything,
        // and Unity's androidx.startup Initializer returns at once. PicassoProvider stays stock.
        for (provider in AD_SDK_PROVIDERS) {
            val providerClass = byType[provider] ?: continue
            assertForcedBoolean(providerClass.single("onCreate", "Z", emptyList()), expected = true, label = "$provider.onCreate()", diagnostics)
        }
        assertReturnsBooleanFalse(require(UNITY_ADS_INITIALIZER).single("create", "Ljava/lang/Object;", listOf(CONTEXT)), "AdsSdkInitializer.create(Context)")
        check(require(PICASSO_PROVIDER).single("onCreate", "Z", emptyList()).instructions().first().opcode != Opcode.CONST_4) {
            "PicassoProvider.onCreate() must stay stock (Picasso.get() needs its context)"
        }

        // Disable telemetry: FIAM's data-collection getter (the no-arg boolean holding the manifest
        // key and "auto_init") answers false; the EmojiCompat Initializer returns at once.
        val fiam = classes.flatMap { it.methods }.filter { m ->
            m.returnType == "Z" && m.parameterTypes.isEmpty() && m.strings().containsAll(listOf(FIAM_DATA_COLLECTION_KEY, "auto_init"))
        }
        check(fiam.size == 1) { "expected one FIAM data-collection getter, found ${fiam.size}\n$diagnostics" }
        assertForcedBoolean(fiam.single(), expected = false, label = "FIAM isAutomaticDataCollectionEnabled()", diagnostics)
        assertReturnsBooleanFalse(require(EMOJI_COMPAT_INITIALIZER).single("create", "Ljava/lang/Object;", listOf(CONTEXT)), "EmojiCompatInitializer.create(Context)")

        // Animation speed: the extension is merged; init(p0) is among the calls ReleaseApp.onCreate starts with
        // (Delay alerts adds one, in either order).
        val speed = require(SOFASCORE_ANIMATION_SPEED)
        val onCreate = require(RELEASE_APP).single("onCreate", "V", emptyList())
        val p0 = onCreate.implementation!!.registerCount - 1
        val init = onCreate.instructions().take(2).firstOrNull { it.methodRef()?.definingClass == SOFASCORE_ANIMATION_SPEED } ?: onCreate.instructions().first()
        check(init.opcode == Opcode.INVOKE_STATIC_RANGE && onCreate.instructions().first().opcode == Opcode.INVOKE_STATIC_RANGE && init.methodRef()?.definingClass == SOFASCORE_ANIMATION_SPEED &&
            init.methodRef()?.name == "init" && (init as RegisterRangeInstruction).startRegister == p0 && init.registerCount == 1
        ) { "ReleaseApp.onCreate() does not call AnimationSpeed.init(p0) first; got ${init.opcode} ${init.methodRef()}" }

        // Every app call to Settings.Global.getFloat(ContentResolver, String, F) now goes to the
        // extension's getFloat with the same signature; only the extension still calls the framework.
        fun Method.isGlobalGetFloat(owner: String) = instructions().count { insn ->
            insn.methodRef()?.let { it.definingClass == owner && it.name == "getFloat" && it.returnType == "F" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/ContentResolver;", "Ljava/lang/String;", "F") } == true
        }
        val leftover = classes.filterNot { it.type.startsWith("Lapp/template/extension/") }.flatMap { it.methods }
            .filter { it.isGlobalGetFloat(GLOBAL_SETTINGS) > 0 }
        check(leftover.isEmpty()) { "Settings.Global.getFloat is still called from ${leftover.map { "${it.definingClass}->${it.name}" }}" }
        val redirected = classes.flatMap { it.methods }.filter { it.isGlobalGetFloat(SOFASCORE_ANIMATION_SPEED) > 0 }
        check(redirected.size >= 10) { "AnimationSpeed.getFloat is called from only ${redirected.size} methods" }
        // Every caller is one of the "animator_duration_scale" readers.
        check(redirected.all { "animator_duration_scale" in it.strings() }) {
            "a redirected getFloat caller does not read animator_duration_scale: " +
                redirected.filterNot { "animator_duration_scale" in it.strings() }.map { "${it.definingClass}->${it.name}" }
        }
        check(speed.single("getFloat", "F", listOf("Landroid/content/ContentResolver;", "Ljava/lang/String;", "F")).isGlobalGetFloat(GLOBAL_SETTINGS) == 1) {
            "AnimationSpeed.getFloat no longer calls through to Settings.Global.getFloat"
        }

        // Turn off video autoplay: the YouTube player's load-or-cue helper (static (?, Z, String, F)V
        // holding "loadVideo" and "cueVideo", 4 registers = all parameters, so no scratch register)
        // starts with invoke-static/range {p1 .. p1}, <class>->morpheVideoAutoplay(Z)Z; move-result p1.
        // That (Z)Z helper (added to the same class) runs the Patch settings gate on v0 and, only
        // while the switch is on, answers false (const/4 v0, 0x0; return v0) instead of its
        // argument, so the helper cues the video instead of loading it. The extension is merged.
        require(HEVAL_SETTINGS_CLASS)
        val loadOrCue = classes.flatMap { it.methods }.filter { m ->
            m.isStatic() && m.returnType == "V" && m.params().let { p ->
                p.size == 4 && p[1] == "Z" && p[2] == "Ljava/lang/String;" && p[3] == "F"
            } && m.strings().containsAll(listOf("loadVideo", "cueVideo"))
        }
        check(loadOrCue.size == 1) { "expected one load-or-cue helper, found ${loadOrCue.size}\n$diagnostics" }
        val cueMethod = loadOrCue.single()
        val cueInsns = cueMethod.instructions()
        // p1 = the second parameter of a static method, i.e. register (registers - 4 + 1).
        val autoPlay = cueMethod.implementation!!.registerCount - 4 + 1
        val filter = cueInsns[0] as? RegisterRangeInstruction
        check(filter != null && filter.opcode == Opcode.INVOKE_STATIC_RANGE && filter.startRegister == autoPlay &&
            filter.registerCount == 1 && filter.methodRef()?.definingClass == cueMethod.definingClass &&
            filter.methodRef()?.name == "morpheVideoAutoplay" && filter.methodRef()?.returnType == "Z" &&
            cueInsns[1].opcode == Opcode.MOVE_RESULT && (cueInsns[1] as OneRegisterInstruction).registerA == autoPlay
        ) { "load-or-cue helper does not pass autoPlay (v$autoPlay) through morpheVideoAutoplay first; got ${cueInsns[0].opcode} ${cueInsns[0].methodRef()}" }
        // The stock calls are still there.
        check(cueMethod.strings().containsAll(listOf("loadVideo", "cueVideo"))) { "load-or-cue helper lost its player commands" }
        val autoPlayHelper = classes.single { it.type == cueMethod.definingClass }.methods.single {
            it.name == "morpheVideoAutoplay" && it.returnType == "Z" && it.params() == listOf("Z") && it.isStatic()
        }
        assertGatedPath(autoPlayHelper, TURN_OFF_VIDEO_AUTOPLAY.id, "morpheVideoAutoplay(Z)Z", listOf(Opcode.CONST_4, Opcode.RETURN), literal = 0)
        check(autoPlayHelper.instructions().last().opcode == Opcode.RETURN) { "morpheVideoAutoplay must end by returning its argument" }
        // Low memory mode: the app's one "weak phone" answer is true while the switch is on; the whole stock
        // method follows, with its own three ways to say yes and its remembered answer.
        val lowRam = classes.flatMap { it.methods }.filter { m ->
            m.isStatic() && m.returnType == "Z" && m.params() == listOf(CONTEXT) && "DEV_MODE_SIMULATE_LOW_RAM" in m.strings()
        }
        check(lowRam.size == 1) { "expected one weak phone check, found ${lowRam.size}\n$diagnostics" }
        val weakPhone = lowRam.single()
        assertGatedPath(weakPhone, LOW_MEMORY_MODE.id, "Low memory mode", listOf(Opcode.CONST_4, Opcode.RETURN), literal = 1)
        val stockWeakPhone = checkNotNull(StockMethods.find(weakPhone)) { "the stock weak phone check is missing" }
        assertEquals(stockWeakPhone.instructions().map { it.opcode }, weakPhone.instructions().drop(6).map { it.opcode },
            "Low memory mode changed the app's own weak phone check")

        // Slower widget refresh: in the widget scheduler (static (Context)V holding the unique work
        // label and the worker class), the 30-minute interval passes through widgetRefreshMinutes
        // before PeriodicWorkRequest.Builder(Class, long, TimeUnit.MINUTES) gets it (26.11.09):
        // const-wide vX, 30; invoke-static/range {vX .. vX+1}; move-result-wide vX.
        val scheduler = classes.flatMap { it.methods }.filter { m ->
            m.isStatic() && m.returnType == "V" && m.params() == listOf(CONTEXT) &&
                "widget_periodic_refresh" in m.strings() &&
                m.instructions().any { (it as? ReferenceInstruction)?.reference.let { r -> r is TypeReference && r.type == WIDGET_REFRESH_WORKER } }
        }
        check(scheduler.size == 1) { "expected one widget refresh scheduler, found ${scheduler.size}\n$diagnostics" }
        val wInsns = scheduler.single().instructions()
        val hook = wInsns.indexOfFirst { it.methodRef()?.let { c -> c.definingClass == SOFASCORE_CONTROLS && c.name == "widgetRefreshMinutes" } == true }
        check(hook > 0) { "the widget scheduler does not call widgetRefreshMinutes" }
        val load = wInsns[hook - 1]
        val register = (load as OneRegisterInstruction).registerA
        check(
            (load as? com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction)?.wideLiteral == 30L &&
                wInsns[hook].opcode == Opcode.INVOKE_STATIC_RANGE && (wInsns[hook] as RegisterRangeInstruction).startRegister == register &&
                (wInsns[hook] as RegisterRangeInstruction).registerCount == 2 &&
                wInsns[hook + 1].opcode == Opcode.MOVE_RESULT_WIDE && (wInsns[hook + 1] as OneRegisterInstruction).registerA == register &&
                wInsns.subList(hook + 2, wInsns.size).first { it.opcode == Opcode.INVOKE_DIRECT }.methodRef()
                    .let { it?.definingClass == "Landroidx/work/PeriodicWorkRequest\$Builder;" && it.name == "<init>" }
        ) { "the widget interval hook is malformed: ${wInsns.subList(hook - 1, hook + 3).map { it.opcode }}" }
        check(wInsns.count { it.methodRef()?.name == "widgetRefreshMinutes" } == 1) { "widgetRefreshMinutes is called more than once" }

        // Hide Ticket Tracker: FavoritesRootFragment's tab builder passes the tab list through
        // filterFavoriteTabs before the pager adapter stores it, so the tab and its page go
        // together while the switch is on.
        val favorites = require("Lcom/sofascore/results/main/favorites/FavoritesRootFragment;")
        val favoritesBuilder = favorites.methods.single { m ->
            m.returnType == "V" && m.params().isEmpty() && m.instructions().any { insn ->
                insn.methodRef()?.let { it.definingClass == SOFASCORE_CONTROLS && it.name == "filterFavoriteTabs" } == true
            }
        }
        val favoritesInsns = favoritesBuilder.instructions()
        val filterIndex = favoritesInsns.indexOfFirst {
            it.methodRef()?.let { call -> call.definingClass == SOFASCORE_CONTROLS && call.name == "filterFavoriteTabs" } == true
        }
        check(filterIndex >= 0) { "the favorites tab builder does not call filterFavoriteTabs\n$diagnostics" }
        val filterCall = favoritesInsns[filterIndex] as RegisterRangeInstruction
        val filteredRegister = filterCall.startRegister
        check(
            filterCall.opcode == Opcode.INVOKE_STATIC_RANGE && filterCall.registerCount == 1 &&
                favoritesInsns[filterIndex + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                (favoritesInsns[filterIndex + 1] as OneRegisterInstruction).registerA == filteredRegister
        ) { "the favorites filter is malformed: ${favoritesInsns.subList(filterIndex, filterIndex + 2).map { it.opcode }}" }
        val pagerCall = favoritesInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                insn.methodRef()?.let { call ->
                    call.returnType == "V" && call.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;")
                } == true
        }
        check(pagerCall == filterIndex + 2) {
            "the favorites filter is not immediately before the pager call (filter=$filterIndex, pager=$pagerCall)"
        }
    }
}
