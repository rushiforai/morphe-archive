// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/ui/CoverScreenLayoutPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Reactive cover screen & Galaxy Z Flip Flex Window layout redesign

package io.github.ryuuseiakira.locket.patches.locket.ui

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_APPEARANCE
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.MAIN_ACTIVITY_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PREVIEW_VIEW_MANAGER_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.ensureMainActivityTouchHooked
import io.github.ryuuseiakira.locket.patches.shared.ensurePreviewGridDrawableHooked
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

internal val VALID_COVER_SCREEN_MODES = setOf("auto", "always", "off")
internal val VALID_COVER_SCREEN_LAYOUTS = setOf("split", "vertical")
internal val VALID_COVER_SCREEN_NAV_BARS = setOf("hidden", "compact", "stock")

/**
 * Attachment:
 * - Hermes HBC v96 (`44` dynamically discovered sites across `useDimensions` module init & hook,
 *   `Home` module init `styles` & export getter, `Home`'s 4 style `useMemo` closures,
 *   `CAPTURE_BUTTON_WIDTH_RATIO` & `CAPTURE_BUTTON_BORDER_RATIO` getters, `NAV_BAR_RESERVED_HEIGHT`
 *   & `REACTION_BAR_NAV_GAP` getters, `FloatingNavBar`, `FloatingNavBarAccessories`, `HomeBottomSection`,
 *   `QrCodeDiscoveryTooltip`, `HistoryCell`'s 3 style `useMemo` closures, `FloatingHeader` (swipe-down
 *   cover reveal), `HomeHeader`, `REACTION_BAR_HEIGHT` getter, live module-init style getters for
 *   `SendReaction`, `HistoryScreen`, `HistoryCell`, `HistoryCellBottomData` (regular & group metadata),
 *   `ReactionSelectorWithEmojiPicker`, `ActivitySharedStyles`, `ActivityPill`, `StackedAvatars`
 *   (vertical `1.0x` crescent-cutout overlap), and `HomeTabHeader` (`54 dp` cover height & `14 dp`
 *   horizontal padding), plus live fold/unfold remount keys on `History` `reactionBar` & `HistoryCell`
 *   `HistoryCellBottomData` and `SendReaction`'s `hideTextReply` prop for the 5-icon vertical rail).
 * - `AndroidManifest.xml`: appends `density|fontScale` to `MainActivity`'s `android:configChanges` so
 *   live Z Flip fold/unfold DPI and font-scale transitions never destroy/recreate the Activity.
 * Mechanism:
 * 1. Upgrades `useDimensions()` to subscribe live to React Native's `useWindowDimensions()` so fold
 *    and unfold transitions update all layout consumers instantaneously without restarting Locket.
 * 2. On square / compact cover screens (`aspectRatio < 1.35 || appHeight < 560` in Auto mode),
 *    collapses the top bar (`FloatingHeader` Polls/Friends/Avatar hidden by default with `headerHeight = 0`
 *    and revealable on demand via cover swipe-down as a `54 dp` frosted `HomeTabHeader` with `14 dp`
 *    horizontal padding; Post-Capture `HomeHeader` hidden) to maximize viewfinder size, applies either
 *    Split Studio (left 1:1 viewfinder + balanced right vertical thumb rail clear of the Z Flip
 *    bottom-right camera cutout) or Compact Vertical, scales the shutter/send target to a confident
 *    `56–82 dp` (`58–68 dp` Vertical) with a crisp `~3.8 dp` gold ring, keeps a slim `History v` cue
 *    when `FloatingNavBar` is hidden, suppresses clipped cover tooltips (`QrCodeDiscoveryTooltip`),
 *    and hides or compacts (`0.86x`, `50 dp` reserved) `FloatingNavBar`.
 * 3. Keeps `Home`'s `container` in stock `flexDirection: 'column'` at all times (Split Studio places
 *    the right thumb rail via `position: 'absolute', top: 4, right: 0`) so Fabric/Yoga never retains
 *    stale `computedFlexBasis` across live cover -> main transitions. On tall unfolded screens
 *    (`!isCover`), returns 100% stock Locket metrics and explicitly resets every cover-modified Yoga
 *    property (`position`, `top`, `right`, `left`, `flexDirection`, `width`, `height`, `flex`,
 *    `flexGrow`, `flexShrink`, `flexBasis`, `alignSelf`, `marginLeft`, `marginTop`, `paddingTop`,
 *    `justifyContent`, `transform`) with explicit `'auto'` / `0` values so both Pre-Capture and
 *    Post-Capture snap cleanly back to stock layout.
 * Constraint: Leaves `Home` (`fn#52236`/`52238`/`52240`) bytecode untouched (`0` bytes modified,
 * `frameSize == 125 <= 127`) so it composes cleanly alongside all other camera/UI mutations; never
 * short-circuits before React hooks and introduces zero new HBC strings.
 */
@Suppress("unused")
val coverScreenLayoutPatch = patch(
    name = "Cover screen & Z Flip layout",
    description = "Fixes clipped camera controls on Galaxy Z Flip Flex Window, Motorola Razr, and compact square cover screens with live fold/unfold reactivity, Split Studio & Compact Vertical presets, and FloatingNavBar auto-hide/compact modes. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_APPEARANCE)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val coverScreenMode by stringOption(
        key = "coverScreenMode",
        default = "auto",
        values = mapOf(
            "Auto (Cover / compact screens)" to "auto",
            "Always on" to "always",
            "Off (Stock)" to "off",
        ),
        title = "Cover screen detection mode",
        description = "Controls when the cover screen layout activates (Auto triggers on square or short windows; unfold snaps back to stock live).",
        required = false,
    ) { value -> value == null || value in VALID_COVER_SCREEN_MODES }

    val coverScreenLayout by stringOption(
        key = "coverScreenLayout",
        default = "split",
        values = mapOf(
            "Split Studio (Left viewfinder + right rail)" to "split",
            "Compact Vertical (Centered stack)" to "vertical",
        ),
        title = "Cover screen layout preset",
        description = "Split Studio places the 1:1 viewfinder on the left and a vertical thumb rail on the right; Compact Vertical keeps a centered stacked layout.",
        required = false,
    ) { value -> value == null || value in VALID_COVER_SCREEN_LAYOUTS }

    val coverScreenNavBar by stringOption(
        key = "coverScreenNavBar",
        default = "hidden",
        values = mapOf(
            "Auto-hide (Swipe to navigate)" to "hidden",
            "Compact pill" to "compact",
            "Stock pill" to "stock",
        ),
        title = "Cover screen navigation bar",
        description = "Hides or shrinks the floating bottom navigation pill on cover screens to reclaim vertical viewfinder space.",
        required = false,
    ) { value -> value == null || value in VALID_COVER_SCREEN_NAV_BARS }

    val coverScreenSwipeDownHeader by booleanOption(
        key = "coverScreenSwipeDownHeader",
        default = true,
        title = "Swipe down for top bar",
        description = "Swipe down on the cover viewfinder to reveal the hidden Friends, Profile/Settings, and Polls top bar (swipe up still opens History).",
        required = false,
    ) { value -> value == null || value == true || value == false }

    execute {
        val resolvedMode = coverScreenMode ?: "auto"
        if (resolvedMode !in VALID_COVER_SCREEN_MODES) {
            throw PatchException("coverScreenMode must be one of $VALID_COVER_SCREEN_MODES (got '$resolvedMode').")
        }
        val resolvedLayout = coverScreenLayout ?: "split"
        if (resolvedLayout !in VALID_COVER_SCREEN_LAYOUTS) {
            throw PatchException("coverScreenLayout must be one of $VALID_COVER_SCREEN_LAYOUTS (got '$resolvedLayout').")
        }
        val resolvedNavBar = coverScreenNavBar ?: "hidden"
        if (resolvedNavBar !in VALID_COVER_SCREEN_NAV_BARS) {
            throw PatchException("coverScreenNavBar must be one of $VALID_COVER_SCREEN_NAV_BARS (got '$resolvedNavBar').")
        }
        val resolvedSwipeDown = coverScreenSwipeDownHeader ?: true

        markFeatureAppliedInMainApplication(PatchFeatureId.COVER_SCREEN_LAYOUT)
        applyPatchDefaultInMainApplication(PatchOptionId.COVER_SCREEN_MODE, resolvedMode)
        applyPatchDefaultInMainApplication(PatchOptionId.COVER_SCREEN_LAYOUT, resolvedLayout)
        applyPatchDefaultInMainApplication(PatchOptionId.COVER_SCREEN_NAV_BAR, resolvedNavBar)
        applyPatchDefaultInMainApplication(PatchOptionId.COVER_SCREEN_SWIPE_DOWN_HEADER, resolvedSwipeDown.toString())

        // Idempotent hooks so cover viewfinder swipe-down works even if CameraGridOverlayPatch is unchecked.
        ensurePreviewGridDrawableHooked(mutableClassDefBy(PREVIEW_VIEW_MANAGER_CLASS))
        ensureMainActivityTouchHooked(mutableClassDefBy(MAIN_ACTIVITY_CLASS))

        // Prevent MainActivity destruction/recreation on Z Flip fold/unfold DPI & fontScale changes so
        // CameraX preview surfaces and RN useWindowDimensions() remain seamlessly synchronized live.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml does not contain an <application> element.")
            val mainActivity = application.children("activity").firstOrNull { activity ->
                val name = activity.attribute("android:name")
                name == "com.locket.Locket.MainActivity" || name == ".MainActivity"
            } ?: throw PatchException("AndroidManifest.xml does not contain com.locket.Locket.MainActivity.")

            val existing = mainActivity.attribute("android:configChanges")?.trim().orEmpty()
            val updated = if (existing.startsWith("0x", ignoreCase = true)) {
                val bits = existing.substring(2).toLongOrNull(16) ?: 0x0fb0L
                // CONFIG_DENSITY (0x1000) | CONFIG_FONT_SCALE (0x40000000)
                "0x" + (bits or 0x1000L or 0x40000000L).toString(16)
            } else {
                val tokens = existing.split('|').map(String::trim).filter(String::isNotEmpty).toMutableList()
                if ("density" !in tokens) tokens.add("density")
                if ("fontScale" !in tokens) tokens.add("fontScale")
                tokens.joinToString("|")
            }
            mainActivity.setAttribute("android:configChanges", updated)
        }

        queueBundleMutations(
            "Cover screen & Z Flip layout",
            HermesMutation.ViewfinderDrawerStageSync,
            HermesMutation.CommandChannel,
            HermesMutation.CoverScreenLayout(
                configKey = "screenLayout",
                modeValueKey = "displayMode",
                layoutValueKey = "containerLayout",
                navBarValueKey = "barStyle",
            ),
        )
    }
}
