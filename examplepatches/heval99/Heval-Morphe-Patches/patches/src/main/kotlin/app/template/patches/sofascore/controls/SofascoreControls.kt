package app.template.patches.sofascore.controls

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalGroup
import app.template.patches.shared.hevalcontrols.hevalControlsPatch
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private val shortcutLogger = Logger.getLogger("SofascoreControls")

internal const val SOFASCORE_CONTROLS_ENTRY = "Lapp/template/extension/sofascore/HevalControlsEntry;"

/** The profile picture long press (#264) in extensions/sofascore. */
internal const val SOFASCORE_SHORTCUT = "Lapp/template/extension/sofascore/PatchSettingsShortcut;"

/** The Sofascore runtime hooks (modal queue, match tabs, sports list) in extensions/sofascore. */
internal const val SOFASCORE_CONTROLS = "Lapp/template/extension/sofascore/SofascoreControls;"

/** The "Animation speed" hooks (getFloat redirect, ValueAnimator scale, transitions) in extensions/sofascore. */
internal const val SOFASCORE_ANIMATION_SPEED = "Lapp/template/extension/sofascore/AnimationSpeed;"

/** The "Clean shared links" hooks (share text cleaner, utm parameter skip) in extensions/sofascore. */
internal const val SOFASCORE_SHARE_LINKS = "Lapp/template/extension/sofascore/ShareLinks;"

/** The "Keep screen on" and screenshot prompt hooks in extensions/sofascore. */
internal const val SOFASCORE_SCREEN_CALM = "Lapp/template/extension/sofascore/ScreenCalm;"

/** The "Open links in browser" hook (plain browser view of a link) in extensions/sofascore. */
internal const val SOFASCORE_EXTERNAL_LINKS = "Lapp/template/extension/sofascore/ExternalLinks;"

/** The "24-hour time" hook (is24HourFormat redirect) in extensions/sofascore. */
internal const val SOFASCORE_HOUR_FORMAT = "Lapp/template/extension/sofascore/HourFormat;"

/** The "Start sport" hook (the home sport getter's once-per-process answer) in extensions/sofascore. */
internal const val SOFASCORE_START_SPORT = "Lapp/template/extension/sofascore/StartSport;"

/** The "Default match tab" hook (the match page's initialTab when none was given) in extensions/sofascore. */
internal const val SOFASCORE_MATCH_TAB = "Lapp/template/extension/sofascore/MatchTab;"

/** The "Default competition / team / player / Favorites tab" hooks (fresh-page note, initial tab) in extensions/sofascore. */
internal const val SOFASCORE_PAGE_TABS = "Lapp/template/extension/sofascore/PageTabs;"

/** The "Hide competition cards" hook (the competition page's card list) in extensions/sofascore. */
internal const val SOFASCORE_COMPETITION_CARDS = "Lapp/template/extension/sofascore/CompetitionCards;"

/** The "Hide shorts and influencer videos" hook (the group a feed place gets) in extensions/sofascore. */
internal const val SOFASCORE_FEED_VIDEOS = "Lapp/template/extension/sofascore/FeedVideos;"

/** The "Hide finished matches", "Only show matches between two times" and "Hide competition types" rules (day check, Live tab) in extensions/sofascore. */
internal const val SOFASCORE_MATCH_FILTER = "Lapp/template/extension/sofascore/MatchFilter;"

/** The "Quiet hours" and "Separate red card and penalty alerts" hooks in extensions/sofascore. */
internal const val SOFASCORE_ALERTS = "Lapp/template/extension/sofascore/Alerts;"

/** The "Delay alerts" hooks (push receiver, app start, read-aloud start) in extensions/sofascore. */
internal const val SOFASCORE_DELAYED_ALERTS = "Lapp/template/extension/sofascore/DelayedAlerts;"

/** The "Full standings details" hooks (difference column, logos, cell text) in extensions/sofascore. */
internal const val SOFASCORE_STANDINGS_DETAILS = "Lapp/template/extension/sofascore/StandingsDetails;"

/** The "Copy match details" hooks (match page menu item) in extensions/sofascore. */
internal const val SOFASCORE_COPY_MATCH = "Lapp/template/extension/sofascore/CopyMatch;"

/** The "Add TV channels to calendar entries" hooks (loaded channels, calendar button) in extensions/sofascore. */
internal const val SOFASCORE_CALENDAR_TV = "Lapp/template/extension/sofascore/CalendarTv;"

/** The "Hide news with chosen words" hook (the builder of the news cards) in extensions/sofascore. */
internal const val SOFASCORE_NEWS_WORDS = "Lapp/template/extension/sofascore/NewsWords;"

/** The "Copy match statistics" hooks (match page menu item, the statistics tab's period) in extensions/sofascore. */
internal const val SOFASCORE_COPY_STATISTICS = "Lapp/template/extension/sofascore/CopyStatistics;"

/** The "Hide player sheet sections" hook (the sections of a player's match sheet) in extensions/sofascore. */
internal const val SOFASCORE_PLAYER_SHEET = "Lapp/template/extension/sofascore/PlayerSheet;"

/** The "Hide in line-ups" hooks (what a player is drawn with) in extensions/sofascore. */
internal const val SOFASCORE_LINEUPS = "Lapp/template/extension/sofascore/Lineups;"

/** The "Date order" hook (the locale of the date skeleton lookup) in extensions/sofascore. */
internal const val SOFASCORE_DATE_ORDER = "Lapp/template/extension/sofascore/DateOrder;"

/**
 * Sections of the Sofascore features on the Patch settings screen (titles only: the saved choices are
 * keyed by feature id, so regrouping never resets them). Listed in registration order, except that
 * the spoiler section always comes first. Regrouped 2026-11-11 (owner: plain sections a football fan
 * expects): betting joins the promo sections, and the theme, animation and widget rows share
 * "Look and feel". Row names and descriptions are plain, one short sentence each; the Manager patch
 * names stay as they were.
 */
internal object SofascoreControlsCategory {
    const val SPOILER_FREE = "Scores and spoilers"
    const val LEAGUES = HevalGroup.MATCH_FILTERS
    const val SPORTS = "Sports"
    const val MATCH_PAGE = "Match page"
    const val PAGES = "Competition, team and player pages"
    const val FEED = "Never Miss"
    const val MAIN_TABS = "Bottom tabs"
    const val POPUPS = "Pop-ups and banners"
    const val BETTING = "Betting and promotions"
    const val PROMO_SECTIONS = BETTING
    const val DISPLAY = "Look and feel"
    const val PERFORMANCE = "Performance"

    // Heval Controls 2.0 (2026-12-19): sections that the home screen files under Navigation and behaviour
    // and Privacy. Only titles move; feature ids, and so saved choices, stay.
    const val BEHAVIOUR = "Behaviour"
    const val PRIVACY = "Privacy"

    /** Added 2026-12-24 with "Quiet hours". */
    const val NOTIFICATIONS = "Notifications"
}

/**
 * The in-app entry points: a "Patch settings" row after "Preferences" on Sofascore's Settings
 * screen, built like the stock rows (HevalControlsEntry in extensions/sofascore), and a long press
 * on the toolbar's profile picture (#264, PatchSettingsShortcut). They are part of the "Patch
 * settings" patch, so the screen can always be reached.
 */
private val sofascoreControlsEntryPatch = bytecodePatch(
    description = "Adds a \"Patch settings\" row to Sofascore's Settings screen.",
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    extendWith("extensions/sofascore.mpe")

    execute {
        classDefBy(SOFASCORE_CONTROLS_ENTRY)
        classDefBy(SOFASCORE_CONTROLS)
        classDefBy(SOFASCORE_SHORTCUT)

        // At the start: p1 is still the root view there (the method reuses p1 right away), and the
        // rows are already inflated (onCreateView built the binding). p1 may be a high register in
        // a later build, hence /range.
        val onViewCreated = SettingsFragmentViewCreatedFingerprint.method
        onViewCreated.requireNoBranchTargetAt(0, "Patch settings row")
        onViewCreated.addInstructionsChecked(
            0,
            "invoke-static/range {p1 .. p1}, $SOFASCORE_CONTROLS_ENTRY->addRow(Landroid/view/View;)V",
        )

        // #264: a long press on the profile picture in the main toolbar opens Patch settings too (a
        // tap stays stock). Right after the toolbar menu is inflated: the action views exist, and
        // the stock code only sets a click listener on the picture's. p1 is the Menu (not reused
        // before the hook); /range in case it becomes a high register.
        // The shortcut is optional: if its site moves, the row above still opens Patch settings, so
        // this logs and skips instead of failing the patch (and every feature that depends on it).
        try {
            val optionsMenu = MainActivityOptionsMenuFingerprint.method
            val inflates = optionsMenu.instructions.withIndex().filter { (_, instruction) ->
                val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                call?.definingClass == "Landroid/view/MenuInflater;" && call.name == "inflate"
            }
            val inflate = inflates.singleOrNull()?.index
                ?: throw PatchException("MainActivity.onCreateOptionsMenu inflates ${inflates.size} menus, expected one")
            val menuRegister = optionsMenu.implementation!!.registerCount - 1
            val inflateCall = optionsMenu.getInstruction<Instruction>(inflate)
            if (inflateCall !is FiveRegisterInstruction || inflateCall.registerE != menuRegister) {
                throw PatchException("MainActivity.onCreateOptionsMenu does not inflate into p1 (v$menuRegister)")
            }
            optionsMenu.requireNoBranchTargetAt(inflate + 1, "profile picture shortcut")
            optionsMenu.addInstructionsChecked(
                inflate + 1,
                "invoke-static/range {p1 .. p1}, $SOFASCORE_SHORTCUT->addToMenu(Landroid/view/Menu;)V",
            )
        } catch (skipped: Exception) {
            shortcutLogger.warning("Profile picture shortcut skipped: ${skipped.message}")
        }
    }
}

/** The Sofascore Heval Controls host; the switchable Sofascore patches are its feature patches. */
internal val sofascoreControls = hevalControlsPatch(
    COMPATIBILITY_SOFASCORE,
    dependencies = setOf(sofascoreControlsEntryPatch),
    mountHost = "com.facebook.CustomTabMainActivity",
)

// Expose the host patch, so Manager lists "Patch settings".
@Suppress("unused")
val sofascoreHevalControlsPatch = sofascoreControls.patch
