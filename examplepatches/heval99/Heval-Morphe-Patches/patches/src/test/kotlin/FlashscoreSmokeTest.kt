import java.io.File
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

private const val PKG = "eu.livesport.FlashScore_com"
private val FLASHSCORE_PATCHES = setOf(
    "Block marketing popups",
    "Disable ads",
    "Disable rating prompts",
    "Disable update prompts",
    "Enable Premium",
    "Disable telemetry",
    "Hide betting content",
    "Hide match polls",
    "Hide news",
    "Hide TV listings",
    "Use system font",
    "Spoof signature",
    "Patch settings",
    "Animation speed",
    "Force edge-to-edge",
    "Block marketing notifications",
    "AMOLED black",
    "Colour-blind palette",
    "Default match tab",
    "Spoiler-free mode",
    "Hide competitions",
    "Hide countries",
    "Hide team logos",
    "Keep screen on",
    "Clean shared links",
    // 2026-12-24
    "Hide finished matches",
    "Only show matches between two times",
    "Hide competition types",
    "Hide competitions by name",
    "Quiet hours",
    "12-hour time",
    "Date order",
    "Copy match details",
    "Add to calendar",
    "Hide line-up ratings",
    "Separate alert types",
    "Hide news with chosen words",
)

class FlashscoreSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `all Flashscore patches apply and mutate the expected bytecode`() {
        val root = repoRoot()
        val apk = File(root, "apks/flashscore/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "26.12.2",
            patchNames = FLASHSCORE_PATCHES,
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        assertMountHost(classes, "com.facebook.CustomTabMainActivity")

        FlashscoreRun(apk, workDir, classes).apply {
            assertAdSlotsEmpty()
            assertAppsFlyerSilent()
            assertClaritySilent()
            assertCrashlyticsAndApptentiveSilent()
            assertRatingPromptsOff()
            assertScreenKeptOn(modelRead = assertMarketingPopupsBlocked())
            assertSharedLinksCleaned()
            assertAudienceNetworkNeverStarts()
            assertUpgradeRowHidden()
            assertUpdatePromptsOff()
            assertPremiumFlagForced()
            assertRemoteConfig()
            assertBettingStripsEmpty()
            assertOddsTabDropped()
            assertSummaryOddsWidgetsOff()
            assertTelemetryManifest()
            assertSystemFont()
            assertSettingsEntry()
            assertSpoilerRowsMasked()
            assertLegacyListsGate()
            assertSpoilerStubsAndPush()
            assertSpoilerMatchPage()
            assertSpoilerMatchPageStubs()
            assertMainListFilter(filterType = assertEventFilter())
            assertHideCompetitionInDialog()
            assertQuietHours()
            assertDateAndTimeTexts()
            assertLineupRatingsHidden()
            assertSeparateAlertTypes()
            assertNewsWords()
            assertRegistry()
            assertDefaults()
            assertAmoledBlack()
            assertColourBlindPalette()
            assertDefaultMatchTab()
            assertEdgeToEdge()
            assertMarketingNotificationsBlocked()
        }
    }
}
