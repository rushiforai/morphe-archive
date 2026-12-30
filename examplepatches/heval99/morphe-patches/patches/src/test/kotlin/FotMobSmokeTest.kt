import app.template.patches.fotmob.betting.HIDE_BETTING_CONTENT
import app.template.patches.fotmob.misc.animations.DISABLE_ANIMATIONS
import app.template.patches.fotmob.misc.cookies.COOKIE_BANNER_HIDER
import app.template.patches.fotmob.misc.cookies.HIDE_COOKIE_BANNERS
import app.template.patches.fotmob.misc.cookies.HTML_WRAPPER_ACTIVITY
import app.template.patches.fotmob.misc.animations.FASTER_ANIMATIONS
import app.template.patches.fotmob.misc.font.USE_SYSTEM_FONT
import app.template.patches.fotmob.misc.font.FOTMOB_CUSTOM_BOLD_RESOURCE
import app.template.patches.fotmob.misc.font.FOTMOB_CUSTOM_MEDIUM_RESOURCE
import app.template.patches.fotmob.misc.font.FOTMOB_FONT_FAMILIES
import app.template.patches.fotmob.misc.font.FOTMOB_FONT_FILE
import app.template.patches.fotmob.misc.font.FOTMOB_NUMBERS_FONT_FILE
import app.template.patches.fotmob.misc.time.FOTMOB_HOUR_FORMAT
import app.template.patches.fotmob.misc.time.TIME_FORMAT_CALLS
import app.template.patches.fotmob.misc.time.TIME_24_HOUR
import com.reandroid.arsc.chunk.xml.ResXmlDocument
import app.template.patches.fotmob.misc.theme.AMOLED_BLACK
import app.template.patches.fotmob.misc.theme.FOTMOB_RATING_ATTRIBUTES
import app.template.patches.fotmob.misc.theme.FOTMOB_RATING_COLOURS
import app.template.patches.fotmob.misc.theme.FOTMOB_RATING_COMPOSE
import app.template.patches.fotmob.misc.theme.RATING_COLORS_TO_STRING
import app.template.patches.shared.misc.theme.ColourBlindScale
import app.template.patches.fotmob.misc.promotions.DISABLE_PLUS_PROMO_POPUP
import app.template.patches.fotmob.misc.rating.DISABLE_RATING_PROMPTS
import app.template.patches.fotmob.misc.articles.EXTERNAL_ARTICLES
import app.template.patches.fotmob.misc.articles.OPEN_ARTICLES_IN_BROWSER
import app.template.patches.fotmob.misc.live.DISABLE_LIVE_MATCH_NOTIFICATION
import app.template.patches.fotmob.misc.promotions.CARD_OFFER_APP_MESSAGE
import app.template.patches.fotmob.misc.promotions.HIDE_PROMO_CARDS
import app.template.patches.fotmob.misc.settings.HIDE_SETTINGS_ROWS
import app.template.patches.fotmob.prompts.HIDE_NOTIFICATION_PERMISSION_PROMPT
import app.template.patches.fotmob.prompts.HIDE_ONBOARDING_SHEETS
import app.template.patches.fotmob.prompts.PROMPT_QUEUE
import app.template.patches.fotmob.tabs.MAIN_TABS
import app.template.patches.fotmob.tabs.MAIN_TAB_FEATURES
import app.template.patches.fotmob.matchtabs.HIDEABLE_TABS
import app.template.patches.fotmob.pagetabs.DEFAULT_PAGE_TAB_FEATURES
import app.template.patches.fotmob.pagetabs.HIDE_PAGE_TAB_FEATURES
import app.template.patches.fotmob.pagetabs.LEAGUE_ACTIVITY
import app.template.patches.fotmob.pagetabs.PAGE_TABS
import app.template.patches.fotmob.pagetabs.PLAYER_ACTIVITY
import app.template.patches.fotmob.pagetabs.TABBED_PAGES
import app.template.patches.fotmob.pagetabs.TEAM_ACTIVITY
import app.template.patches.fotmob.matchtabs.MATCH_TABS
import app.template.patches.fotmob.matchtabs.MATCH_TAB_FEATURES
import app.template.patches.fotmob.matchtabs.DEFAULT_MATCH_TAB_FEATURES
import app.template.patches.fotmob.matchtabs.FOTMOB_MATCH_ACTIVITY
import app.template.patches.fotmob.matchtabs.OPEN_TAB_CALL
import app.template.patches.fotmob.matchtabs.VIEW_PAGER2
import app.template.patches.fotmob.misc.screen.KEEP_SCREEN_ON
import app.template.patches.fotmob.misc.screen.KEEP_SCREEN_ON_FEATURE
import app.template.patches.fotmob.misc.screen.MATCH_ACTIVITY
import app.template.patches.fotmob.tabs.START_ON_FOLLOWING
import app.template.patches.fotmob.tabs.START_TAB_FEATURES
import app.template.patches.fotmob.matchfacts.FACTS_CARDS
import app.template.patches.fotmob.matchfacts.MATCH_FACTS_CARDS
import app.template.patches.fotmob.misc.promotions.HIDE_PREDICTOR_PROMOS
import app.template.patches.fotmob.misc.settings.SETTINGS_ROWS
import app.template.patches.fotmob.misc.cookies.SIMPLE_HTML_WRAPPER_ACTIVITY
import app.template.patches.fotmob.misc.updates.DISABLE_UPDATE_PROMPTS
import app.template.patches.fotmob.remoteconfig.FOTMOB_REMOTE_CONFIG_OVERRIDES
import app.template.patches.fotmob.misc.refresh.SLOWER_LIVE_REFRESH
import app.template.patches.fotmob.competitions.COMPETITION_RULES
import app.template.patches.fotmob.competitions.COMPETITION_TYPE_FEATURES
import app.template.patches.fotmob.competitions.HIDDEN_COMPETITIONS
import app.template.patches.fotmob.competitions.HIDDEN_COMPETITION_NAMES
import app.template.patches.fotmob.lineups.LINE_UPS
import app.template.patches.fotmob.lineups.LINE_UP_FEATURES
import app.template.patches.fotmob.lineups.T_EVENT_TYPES
import app.template.patches.fotmob.lineups.T_LINEUP_FILTER
import app.template.patches.fotmob.lineups.T_LINEUP_PLAYER
import app.template.patches.fotmob.lineups.T_LINEUP_TEAM
import app.template.patches.fotmob.lineups.T_PERFORMANCE
import app.template.patches.fotmob.lineups.filterRegister
import app.template.patches.fotmob.lineups.lineUpFields
import app.template.patches.fotmob.matches.CALENDAR_TV
import app.template.patches.fotmob.matches.CALENDAR_TV_CHANNELS
import app.template.patches.fotmob.matches.COPY_MATCH
import app.template.patches.fotmob.matches.COPY_MATCH_DETAILS
import app.template.patches.fotmob.matches.COPY_MATCH_STATISTICS
import app.template.patches.fotmob.matches.COPY_STATISTICS
import app.template.patches.fotmob.matches.HIDE_FINISHED_MATCHES
import app.template.patches.fotmob.matches.ROW_MENU_PARAMETERS
import app.template.patches.fotmob.matches.STATUSES_WITHOUT_SCORE
import app.template.patches.fotmob.matches.TV_INFO
import app.template.patches.fotmob.matches.TV_SCHEDULES
import app.template.patches.fotmob.matches.T_MATCH_FACT
import app.template.patches.fotmob.matches.finishedRows
import app.template.patches.fotmob.matches.isEnumOfPeriods
import app.template.patches.fotmob.models.resolveCopyNames
import app.template.patches.fotmob.notifications.ALERTS_MUTED
import app.template.patches.fotmob.notifications.QUIET_ALERTS
import app.template.patches.fotmob.notifications.QUIET_HOURS
import app.template.patches.fotmob.notifications.mutedGetter
import app.template.patches.fotmob.notifications.mutedKey
import app.template.patches.fotmob.notifications.mutedReads
import app.template.patches.fotmob.countries.COMPETITION_FILTER
import app.template.patches.fotmob.countries.COUNTRY_FILTER
import app.template.patches.fotmob.countries.HIDDEN_COUNTRIES
import app.template.patches.fotmob.countries.ONLY_SHOW_COUNTRIES
import app.template.patches.fotmob.countries.REFLECTED_CONSTRUCTORS
import app.template.patches.fotmob.countries.SUGGESTION_FILTER_LABELS
import app.template.patches.fotmob.countries.suggestionFilters
import app.template.patches.fotmob.models.ModelSource
import app.template.patches.fotmob.models.T_LEAGUE
import app.template.patches.fotmob.models.T_MATCH
import app.template.patches.fotmob.models.T_MATCH_STATUS
import app.template.patches.fotmob.models.T_TEAM
import app.template.patches.fotmob.models.fieldOfType
import app.template.patches.fotmob.models.key
import app.template.patches.fotmob.models.matchStatusConstants
import app.template.patches.fotmob.models.resolveFilterFields
import app.template.patches.fotmob.models.resolveSpoilerFields
import app.template.patches.fotmob.models.resolveStatisticsNames
import app.template.patches.fotmob.models.toStringField
import app.template.patches.fotmob.spoiler.AGGREGATE_FORMAT
import app.template.patches.fotmob.spoiler.FINISHED_STATUSES
import app.template.patches.fotmob.spoiler.LIVE_SCORE_WIDGET
import app.template.patches.fotmob.spoiler.HIDING_GETTER
import app.template.patches.fotmob.spoiler.SCORE_FORMAT
import app.template.patches.fotmob.spoiler.SPOILER_FREE_KEEP_FINAL
import app.template.patches.fotmob.spoiler.THIN_DASH
import app.template.patches.fotmob.spoiler.SPOILER_FREE
import app.template.patches.fotmob.spoiler.SPOILER_FREE_COMPETITIONS
import app.template.patches.fotmob.spoiler.SPOILER_FREE_LISTS
import app.template.patches.fotmob.spoiler.SPOILER_FREE_MATCHES
import app.template.patches.fotmob.spoiler.SPOILER_FREE_MATCH_PAGE
import app.template.patches.fotmob.spoiler.SPOILER_FREE_NOTIFICATIONS
import app.template.patches.fotmob.spoiler.SPOILER_FREE_WIDGET
import app.template.patches.fotmob.spoiler.SPOILER_FREE_MODE
import app.template.patches.fotmob.spoiler.isLeagueTableReader
import app.template.patches.fotmob.spoiler.leagueTableHelper
import app.template.patches.shared.hevalcontrols.HEVAL_SETTINGS_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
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
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import app.morphe.patcher.patch.PatchException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.ByteBuffer
import java.util.zip.ZipFile
import com.reandroid.arsc.chunk.TableBlock
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

private const val PKG = "com.mobilefootie.wc2010"
private val SWITCHES = setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.FILL_ARRAY_DATA)
private val FILTER_GETTERS = setOf("League.shownName", "League.shownParentName", "LocalizedName.shown")
private const val STAFF_EMAIL = "norapps.as@"
private const val NO_SUBSCRIPTION_TEXT = "No active subscriptions found"
private const val MEMBERSHIP_ACTIVITY = "Lcom/fotmob/android/feature/billing/ui/MembershipActivity;"
private const val MAIN_ACTIVITY = "Lcom/fotmob/android/ui/MainActivity;"
private const val SIGNATURE_SHA1 = "5546e6c4b0c1f31b9e5a953a89a8bb6f25a2ad6f"
private const val TYPE_NO_CREDENTIAL = "android.credentials.GetCredentialException.TYPE_NO_CREDENTIAL"
private const val NO_ACCOUNT_LOG = "Did not find any existing Google accounts already used for logging"
private const val DISMISSED_LOG = "User seemingly dismissed the automatic Google sign-in prompt"
private const val SANCTIONED_LOG = "Ads disabled: user is in sanctioned country"
private const val APPSFLYER_LIB = "Lcom/appsflyer/AppsFlyerLib;"
private val APPSFLYER_METHODS = setOf("start", "logEvent", "logSession", "logAdRevenue")
private const val GMS_MEASUREMENT = "Lcom/google/android/gms/measurement/api/AppMeasurementSdk;"
private const val ANALYTICS_DEACTIVATED_KEY = "firebase_analytics_collection_deactivated"
private const val CRASHLYTICS_KEY = "firebase_crashlytics_collection_enabled"
private const val ODDS_GATE_LOG = "User has disabled odds in settings"
private const val RATING_APP_MESSAGE = "Lcom/fotmob/android/feature/appmessage/model/RatingAppMessage;"
private const val PLUS_PROMO_CONFIG = "Lcom/fotmob/android/feature/billing/model/PlusPromoConfig;"
private const val PLUS_PROMO_KEY = "fotmobplus_promo"
private const val TYPEFACE = "Landroid/graphics/Typeface;"
private const val SYSTEM_FONT_EXTENSION = "Lapp/template/extension/fotmob/SystemFontPatch;"
private const val ANIMATION_SPEED = "Lapp/template/extension/fotmob/AnimationSpeed;"
private const val ACTIVITY_HOOKS = "Lapp/template/extension/fotmob/ActivityHooks;"
private const val FOTMOB_CONTROLS_ENTRY = "Lapp/template/extension/fotmob/HevalControlsEntry;"
private const val HEVAL_EXTENSION = "Lapp/template/extension/hevalcontrols/"
private const val SETTINGS_GLOBAL = "Landroid/provider/Settings\$Global;"
private const val SETTINGS_ACTIVITY = "Lcom/fotmob/android/feature/setting/ui/SettingsActivity;"
private const val MATCH_ACTIVITY_TYPE = "Lcom/fotmob/android/feature/match/ui/MatchActivity;"
private const val LIVE_UPDATE_WORKER_TYPE = "Lcom/fotmob/android/feature/liveupdate/worker/LiveUpdateWorker;"
private const val RC_REALTIME_PATH = "/namespaces/firebase:streamFetchInvalidations"

class FotMobSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.referencesString(value: String): Boolean {
        val ref = (this as? ReferenceInstruction)?.reference
        return ref is StringReference && ref.string == value
    }

    // Mirrors the patch: the subscription getter is the manager's only no-arg boolean method
    // that is neither the staff check (holds the staff email string) nor a constant-false stub.
    private fun Method.isSubscriptionGetter(): Boolean {
        if (parameterTypes.isNotEmpty() || returnType != "Z") return false
        val insns = implementation?.instructions?.toList() ?: return false
        val holdsStaffEmail = insns.any { it.referencesString(STAFF_EMAIL) }
        val constantFalse = insns.size <= 2 &&
            (insns.firstOrNull() as? NarrowLiteralInstruction)?.narrowLiteral?.toInt() == 0
        return !holdsStaffEmail && !constantFalse
    }

    @Test
    fun `all FotMob patches apply and mutate the expected bytecode`() {
        val root = repoRoot()
        val apk = File(root, "apks/fotmob/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        // Use custom font: FotMob's own variable Roboto Flex with a marker appended (so the replaced file can be
        // told from stock) as the font file and the static digits font as the bold file.
        val customFont = File(workDir, "custom-font.ttf")
        val customBoldFont = File(workDir, "custom-font-bold.ttf")
        ZipFile(apk).use { zip ->
            customFont.writeBytes(zip.getInputStream(zip.getEntry(FOTMOB_FONT_FILE)).use { it.readBytes() } + "HEVALFONT".toByteArray())
            customBoldFont.writeBytes(zip.getInputStream(zip.getEntry(FOTMOB_NUMBERS_FONT_FILE)).use { it.readBytes() })
        }
        var patchedApkFile: File? = null
        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "246.18986.20261214",
            onPatchedApk = { patchedApkFile = File(workDir, "kept-patched.apk").also { copy -> it.copyTo(copy, overwrite = true) } },
            options = mapOf(
                "Use custom font" to mapOf("fontFile" to customFont.absolutePath, "boldFontFile" to customBoldFont.absolutePath),
            ),
            patchNames = setOf(
                "24-hour time", "Use custom font",
                "Disable ads", "Disable telemetry", "Enable FotMob+", "GmsCore support", "Spoof signature",
                "Hide betting content", "Disable rating prompts", "Disable FotMob+ promo popup",
                "Use system font", "Patch settings", "Turn off animations", "Faster animations", "Slower live refresh",
                "Hide countries", "Hide competitions", "Show FotMob+ logo", "Spoiler-free mode", "AMOLED black",
                "Hide cookie banners", "Disable update prompts", "Hide promo cards", "Hide social and advertising rows",
                "Disable live match notification", "Open articles in browser",
                "Hide main tabs", "Start tab", "Hide notification permission prompt", "Hide onboarding sheets",
                "Hide match tabs", "Keep screen on in matches", "Hide match facts cards", "Hide Predictor promos",
                "Default match tab", "Hide league, team and player tabs", "Default league, team and player tabs",
                "Hide competition types", "Hide competitions by name", "Hide finished matches", "Quiet hours",
                "Copy match details", "Copy match statistics", "Hide in line-ups", "Add TV channels to calendar entries",
            ),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        assertMountHost(classes, "com.facebook.CustomTabMainActivity")
        val stock = originalClasses(apk)

        // The manager is R8-renamed every release, so find it the same way the patch does:
        // the class whose staff check contains the unique email string. 240 also has an unrelated
        // method with the same address (ks4.b(Lir4;)Z), so require the patch's no-arg Boolean shape.
        val manager = classes.firstOrNull { cls ->
            cls.methods.any { method ->
                method.returnType == "Z" && method.parameterTypes.isEmpty() &&
                    method.implementation?.instructions?.any { it.referencesString(STAFF_EMAIL) } == true
            }
        } ?: error("subscription manager (staff email string) not found in emitted dexes")

        val staff = manager.methods.first { method ->
            method.returnType == "Z" && method.parameterTypes.isEmpty() &&
                method.implementation?.instructions?.any { it.referencesString(STAFF_EMAIL) } == true
        }
        assertForcedBoolean(staff, expected = false, label = "${manager.type}.${staff.name} (staff check)")

        // Exactly one candidate, like the patch requires (it throws on none or several).
        val getters = manager.methods.filter { it.isSubscriptionGetter() }
        assertEquals(1, getters.size, "subscription getter candidates in ${manager.type}: ${getters.map { it.name }}")
        val getter = getters.single()
        assertForcedBoolean(getter, expected = true, label = "${manager.type}.${getter.name} (subscription)")

        // App icons: the membership screen lambda (the only method with the NoEntitlement text)
        // now calls the icon picker in the NoEntitlement branch too, right after the Text call.
        val screen = classes.asSequence().flatMap { it.methods.asSequence() }.firstOrNull { method ->
            method.instructions().any { it.referencesString(NO_SUBSCRIPTION_TEXT) }
        } ?: error("membership screen lambda (\"$NO_SUBSCRIPTION_TEXT\") not found in emitted dexes")
        val insns = screen.instructions()
        val label = "${screen.definingClass}.${screen.name}"

        val textIndex = insns.indexOfFirst { it.referencesString(NO_SUBSCRIPTION_TEXT) }
        val textCall = (textIndex + 1 until insns.size).first { index ->
            val ref = insns[index].methodRef()
            insns[index].opcode == Opcode.INVOKE_STATIC_RANGE && ref?.returnType == "V" &&
                ref.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/String;"
        }
        val zero = insns[textCall + 1]
        val added = insns[textCall + 2]
        val endGroup = insns[textCall + 3]
        val composerType = endGroup.methodRef()?.definingClass
        assertTrue(
            zero.opcode == Opcode.CONST_4 && (zero as NarrowLiteralInstruction).narrowLiteral == 0,
            "$label: Text call is not followed by const/4 0; got ${zero.opcode}"
        )
        assertTrue(
            endGroup.opcode == Opcode.INVOKE_VIRTUAL &&
                endGroup.methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf("Z"),
            "$label: the NoEntitlement group no longer closes with composer.(Z)V after the picker"
        )

        // The picker is found like the patch does: the most-called MembershipActivity
        // (I, composer)V method. Three entitlement branches call it in stock 238 and 239; now four.
        val pickerCalls = insns.filter { insn ->
            val ref = insn.methodRef()
            insn.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == MEMBERSHIP_ACTIVITY &&
                ref.returnType == "V" &&
                ref.parameterTypes.map(CharSequence::toString) == listOf("I", composerType)
        }.groupBy { it.methodRef()!!.name }.maxBy { it.value.size }
        assertEquals(4, pickerCalls.value.size, "$label: expected 4 calls to ${pickerCalls.key}")

        val addedRef = added.methodRef()
        assertTrue(
            added.opcode == Opcode.INVOKE_VIRTUAL && addedRef?.definingClass == MEMBERSHIP_ACTIVITY &&
                addedRef.name == pickerCalls.key,
            "$label: no ${pickerCalls.key} call directly after the NoEntitlement Text call; got ${added.opcode} $addedRef"
        )
        val registers = added as FiveRegisterInstruction
        // R8 keeps the activity in v0 in some branches and v5 in others (242), so the register must be
        // one the stock picker calls use, and inside the NoEntitlement branch it may only have been
        // written by a move-object (a copy of the activity), never by another kind of write.
        val activityRegs = pickerCalls.value.map { (it as FiveRegisterInstruction).registerC }.toSet()
        assertTrue(registers.registerC in activityRegs, "$label: picker call is not on an activity register $activityRegs")
        val branchStart = (textIndex downTo 0).first {
            insns[it].opcode in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
        }
        for (index in branchStart + 1 until textCall + 2) {
            val insn = insns[index]
            if (insn is OneRegisterInstruction && insn.opcode.setsRegister() && insn.registerA == registers.registerC) {
                assertTrue(
                    insn.opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16),
                    "$label: v${registers.registerC} is overwritten by ${insn.opcode} in the NoEntitlement branch"
                )
            }
        }
        assertEquals((zero as OneRegisterInstruction).registerA, registers.registerD, "$label: picker flags register")
        assertEquals((endGroup as FiveRegisterInstruction).registerC, registers.registerE, "$label: picker composer register")

        // GmsCore support + Spoof signature (MicroG RE for Google sign-in, issue #64).
        assertGmsCoreSupport(classes, workDir, PKG, MAIN_ACTIVITY, SIGNATURE_SHA1, expectCredentialRouting = true)
        assertSpoofSignature(classes, PKG, SIGNATURE_SHA1)

        // GmsCore support also skips the onboarding auto sign-in: right after the request reads
        // google_server_client_id, it throws NoCredentialException inside the try block whose
        // NoCredentialException handler is the stock "no account found" path.
        assertOnboardingAutoSignInSkipped(classes, stock)

        assertAdsDisabled(classes)
        assertTelemetryDisabled(classes, stock)
        assertBettingRatingAndPromoDisabled(classes)
        assertSystemFont(classes)
        assertSystemFontStyles()
        assertAnimationSpeed(classes)
        assertSlowerLiveRefresh(classes)
        assertHideCountries(classes, stock)
        assertCompetitionRules(classes)
        assertQuietHours(classes, stock)
        assertCopyMatchDetails(classes, stock)
        assertCalendarTv(classes, stock)
        assertCopyMatchStatistics(classes, stock)
        assertHideInLineUps(classes, stock)
        assertHevalControls(classes)
        assertSpoilerFree(classes, stock)
        assertSpoilerFreeHeaderExtras(classes, stock)
        assertTwentyFourHourTime(classes, stock)
        assertCustomFont(apk, patchedApkFile ?: error("patched APK missing"), customFont, customBoldFont)

        // AMOLED black (2026-11-09): the night theme's cards, surfaces, bottom bar and sheets are AMOLED values.
        assertAmoledBlack(classes)
        assertAccentColours(apk, stock, loadAllPatches(newestPatchBundle(root)))
        assertColourBlindPalette(apk, stock, loadAllPatches(newestPatchBundle(root)))

        // Hide cookie banners (2026-11-28, #197): the article WebView goes to CookieBannerHider.install.
        assertHideCookieBanners(classes, stock)

        // 2026-11-29 idea batch: Remote Config hook, update prompts, promo cards, settings rows, live
        // notification, articles in the browser, remote debug logging, house ads, SimpleHtmlWrapper cookies.
        assertFotMobIdeas(classes, stock)

        // 2026-12-01 batch: Hide main tabs, Start on Following, notification permission prompt, onboarding sheets.
        assertTabsAndPrompts(classes, stock)

        // 2026-12-01 batch C-I: match page tab hook, league table overlay, keep screen on.
        assertMatchTabsTableAndScreen(classes, stock)

        // 2026-12-21: Default match tab (the attach listener's Facts jump asks MatchTabs.openTab first).
        assertDefaultMatchTab(classes, stock)
        assertPageTabs(classes, stock)

        // 2026-12-14: Hide match facts cards, Hide Predictor promos, the resubscribe sheet rule.
        assertFactsCards(classes, stock)
        assertPredictorAndResubscribe(classes, stock)

        // Show FotMob+ logo: the toolbar refresher's shouldUseFotMobPlusLogo read is replaced
        // with const/4 1, so it always picks the Plus wordmark.
        val logoOwner = classes.firstOrNull { cls -> cls.fields.any { it.name == "shouldUseFotMobPlusLogo" } }
            ?: error("shouldUseFotMobPlusLogo field not found")
        fun Method.readsPlusLogo() = instructions().any {
            it.opcode == Opcode.IGET_BOOLEAN && it.fieldRef()?.name == "shouldUseFotMobPlusLogo"
        }
        fun Method.writesPlusLogo() = instructions().any {
            it.opcode == Opcode.IPUT_BOOLEAN && it.fieldRef()?.name == "shouldUseFotMobPlusLogo"
        }
        val stockReader = stock.first { it.type == logoOwner.type }
            .methods.single { it.returnType == "V" && it.parameterTypes.isEmpty() && it.readsPlusLogo() && !it.writesPlusLogo() }
        val readIndex = stockReader.instructions().indexOfFirst {
            it.opcode == Opcode.IGET_BOOLEAN && it.fieldRef()?.name == "shouldUseFotMobPlusLogo"
        }
        val patchedReader = logoOwner.methods.single {
            it.returnType == stockReader.returnType &&
                it.parameterTypes.map(CharSequence::toString) == stockReader.parameterTypes.map(CharSequence::toString) &&
                it.name == stockReader.name
        }
        val forced = patchedReader.instructions()[readIndex]
        assertTrue(
            forced is NarrowLiteralInstruction && forced.opcode == Opcode.CONST_4 && forced.narrowLiteral == 1,
            "${logoOwner.type}->${patchedReader.name}: the FotMob+ logo read is not forced true; got ${forced.opcode}",
        )

        // The home toolbar observer's normal-logo branch is skipped: the if-eqz before the Plus
        // drawable const is now a nop.
        fun Instruction.literal(): Long? = (this as? NarrowLiteralInstruction)?.narrowLiteral?.toLong()
        fun Method.setsToolbarLogo() = instructions().any {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Landroidx/appcompat/widget/Toolbar;" && ref.name == "setLogo"
        }
        // The drawable ids come from the stock resources.arsc by name, as the patch resolves them.
        val table = ZipFile(apk).use { zip -> zip.getInputStream(zip.getEntry("resources.arsc")).use { TableBlock.load(it) } }
        // CountryData.competitionSeeds reads it by name.
        assertTrue(table.getLocalResource("raw", "leagues_with_transfers") != null, "the bundled leagues file is gone, the picker starts empty")
        fun drawableId(name: String) =
            (table.getLocalResource("drawable", name) ?: error("drawable/$name is not in resources.arsc")).resourceId.toLong()
        val plusLogo = drawableId("ic_fotmob_plus_logo_app_bar")
        val normalLogo = drawableId("ic_fotmob_logo_app_bar")
        val hook = classes.flatMap { it.methods }.filter { it.implementation != null }.singleOrNull { method ->
            method.setsToolbarLogo() &&
                method.instructions().any { it.literal() == plusLogo } &&
                method.instructions().any { it.literal() == normalLogo }
        } ?: error("toolbar logo observer not found")
        val hookInsns = hook.instructions()
        val plus = hookInsns.indexOfFirst { it.literal() == plusLogo }
        assertEquals(Opcode.NOP, hookInsns[plus - 1].opcode, "${hook.definingClass}->${hook.name}: normal-logo branch")
    }

    /** The instruction index the offset instruction at [index] jumps to. */
    private fun List<Instruction>.branchTarget(index: Int): Int {
        val offsets = runningFold(0) { address, insn -> address + insn.codeUnits }
        return offsets.indexOf(offsets[index] + (this[index] as OffsetInstruction).codeOffset)
    }

    /**
     * The instructions at [at] are the Patch settings gate for [featureId] (const-string vX, the
     * /range isEnabled call, move-result vX, if-eqz vX). Returns the index it jumps to.
     */
    private fun assertGate(method: Method, featureId: String, label: String, at: Int = 0): Int {
        val insns = method.instructions()
        val id = insns.getOrNull(at)
        assertTrue(id?.opcode == Opcode.CONST_STRING && id.stringRef() == featureId, "$label: no \"$featureId\" gate at $at; got ${id?.opcode}")
        val register = (id as OneRegisterInstruction).registerA
        val call = insns[at + 1]
        assertTrue(
            call.opcode == Opcode.INVOKE_STATIC_RANGE && call.methodRef()?.definingClass == HEVAL_SETTINGS_CLASS &&
                call.methodRef()?.name == "isEnabled" && (call as RegisterRangeInstruction).startRegister == register,
            "$label: the gate does not ask HevalSettings.isEnabled(v$register); got ${call.opcode} ${call.methodRef()}"
        )
        assertTrue(
            insns[at + 2].opcode == Opcode.MOVE_RESULT && (insns[at + 2] as OneRegisterInstruction).registerA == register &&
                insns[at + 3].opcode == Opcode.IF_EQZ && (insns[at + 3] as OneRegisterInstruction).registerA == register,
            "$label: the gate does not branch on the isEnabled result; got ${insns[at + 2].opcode} ${insns[at + 3].opcode}"
        )
        return insns.branchTarget(at + 3)
    }

    /** [method] starts with the gate for [featureId], then [body] (opcodes); the gate jumps past it. */
    private fun assertGatedPath(method: Method, featureId: String, label: String, body: List<Opcode>): List<Instruction> {
        val target = assertGate(method, featureId, label)
        val path = method.instructions().subList(4, 4 + body.size)
        assertEquals(body, path.map { it.opcode }, "$label: gated path")
        assertEquals(4 + body.size, target, "$label: the gate does not jump past the gated path")
        return path
    }

    /**
     * The static (T)T value helper [ref]: the gate for [featureId], `const` [literal] + return,
     * then `return p0` as the stock path.
     */
    private fun assertValueHelper(classes: List<ClassDef>, ref: MethodReference, featureId: String, literal: Int) {
        val helper = classes.single { it.type == ref.definingClass }.methods.single {
            it.name == ref.name && it.parameterTypes.map(CharSequence::toString) == ref.parameterTypes.map(CharSequence::toString)
        }
        val label = "${ref.definingClass}->${ref.name}"
        val target = assertGate(helper, featureId, label)
        val insns = helper.instructions()
        assertEquals(literal, (insns[4] as NarrowLiteralInstruction).narrowLiteral, "$label: value while on")
        assertEquals(Opcode.RETURN, insns[5].opcode, "$label: no return after the value")
        assertEquals(6, target, "$label: the stock path is not the gate target")
        assertEquals(Opcode.RETURN, insns[6].opcode, "$label: stock path")
        assertEquals(helper.implementation!!.registerCount - 1, (insns[6] as OneRegisterInstruction).registerA, "$label: stock path returns p0")
    }

    /** At [index]: invoke-static/range {vR .. vR} of a static (T)T helper, then move-result vR. */
    private fun valueHelperCallAt(insns: List<Instruction>, index: Int, register: Int, label: String): MethodReference {
        val call = insns[index]
        val ref = call.methodRef()
        assertTrue(
            call.opcode == Opcode.INVOKE_STATIC_RANGE && (call as RegisterRangeInstruction).startRegister == register &&
                call.registerCount == 1 && ref != null && ref.parameterTypes.size == 1,
            "$label: no value helper call on v$register at $index; got ${call.opcode} $ref"
        )
        assertTrue(
            insns[index + 1].opcode == Opcode.MOVE_RESULT && (insns[index + 1] as OneRegisterInstruction).registerA == register,
            "$label: the helper result does not go back into v$register"
        )
        return ref!!
    }

    // Turn off animations / Faster animations: every Settings.Global.getFloat(ContentResolver,
    // String, float) of the app (11 methods in 240 and 241) calls AnimationSpeed.getFloat with the same
    // arguments; the extension keeps the direct framework call (its call-through).
    private fun assertAnimationSpeed(classes: List<ClassDef>) {
        fun MethodReference.isGetFloat(owner: String) = definingClass == owner && name == "getFloat" && returnType == "F" &&
            parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/ContentResolver;", "Ljava/lang/String;", "F")
        val extension = classes.singleOrNull { it.type == ANIMATION_SPEED } ?: error("AnimationSpeed is not in the patched dex")
        assertTrue(
            extension.methods.single { it.name == "getFloat" }.instructions().any { it.methodRef()?.isGetFloat(SETTINGS_GLOBAL) == true },
            "AnimationSpeed.getFloat no longer calls Settings.Global.getFloat itself"
        )
        val app = classes.filter { !it.type.startsWith("Lapp/template/extension/") }
        val direct = app.flatMap { cls ->
            cls.methods.filter { m -> m.instructions().any { it.methodRef()?.isGetFloat(SETTINGS_GLOBAL) == true } }.map { "${cls.type}->${it.name}" }
        }
        assertTrue(direct.isEmpty(), "Settings.Global.getFloat still called directly: $direct")
        val redirected = app.flatMap { cls ->
            cls.methods.filter { m -> m.instructions().any { it.methodRef()?.isGetFloat(ANIMATION_SPEED) == true } }.map { "${cls.type}->${it.name}" }
        }
        // 14 methods in 243 (12 in 242, 11 in 240 and 241); the patch redirects every direct call, none are left (checked above).
        assertEquals(14, redirected.size, "methods calling AnimationSpeed.getFloat: $redirected")
        assertTrue(
            redirected.any { it.startsWith("Lcom/fotmob/android/feature/onboarding/ui/firstrun/OnboardingStartActivity;") },
            "the onboarding call site is not redirected"
        )

        // The lifecycle hooks are registered from FotMobApp.onCreate right after super.onCreate().
        val onCreate = classes.single { it.type == "Lcom/fotmob/android/FotMobApp;" }.method("onCreate", listOf())
        val insns = onCreate.instructions()
        val superCall = insns.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER && it.methodRef()?.name == "onCreate" }
        val hook = insns[superCall + 1]
        assertTrue(
            hook.opcode == Opcode.INVOKE_STATIC_RANGE && hook.methodRef()?.definingClass == ACTIVITY_HOOKS &&
                hook.methodRef()?.name == "register" &&
                (hook as RegisterRangeInstruction).startRegister == onCreate.implementation!!.registerCount - 1,
            "FotMobApp.onCreate does not call ActivityHooks.register(this) after super.onCreate(); got ${hook.opcode} ${hook.methodRef()}"
        )
    }

    // Hide countries: each data path goes through CountryFilter right before it is stored or
    // returned (invoke-static/range on the value register, move-result-object into the same one).
    private fun assertFilteredAt(insns: List<Instruction>, index: Int, register: Int, helper: String, label: String, cast: String? = null) {
        val tail = if (cast != null) 3 else 2
        val call = insns[index - tail]
        val ref = call.methodRef()
        assertTrue(
            call.opcode == Opcode.INVOKE_STATIC_RANGE && ref?.definingClass == COUNTRY_FILTER && ref.name == helper &&
                (call as RegisterRangeInstruction).startRegister == register && call.registerCount == 1,
            "$label: not filtered by CountryFilter.$helper (v$register); got ${call.opcode} $ref"
        )
        val move = insns[index - tail + 1]
        assertTrue(move.opcode == Opcode.MOVE_RESULT_OBJECT && (move as OneRegisterInstruction).registerA == register, "$label: no move-result-object v$register")
        if (cast != null) assertEquals(cast, insns[index - 1].typeRef(), "$label: check-cast")
    }

    /** The resolvers' view of [classes] (the whole dex, like the patch context's lookups). */
    private fun modelSource(classes: List<ClassDef>): ModelSource {
        val byType = classes.associateBy { it.type }
        return ModelSource({ byType[it] }, { action -> classes.forEach(action) })
    }

    /** The "key=name" pairs a patched FotMobModels stub returns (its first const-string), empty when it is not rewritten. */
    private fun modelNames(classes: List<ClassDef>, stub: String): Map<String, String> {
        val method = classes.single { it.type == "Lapp/template/extension/fotmob/FotMobModels;" }.methods.single { it.name == stub }
        val text = method.instructions().firstNotNullOfOrNull { it.stringRef() }.orEmpty()
        return if (text.isEmpty()) emptyMap() else text.split(";").associate { it.substringBefore('=') to it.substringAfter('=') }
    }

    /**
     * Hide countries/competitions, 243: every model field the filters read by reflection is resolved at
     * patch time (R8 renamed them) and written into FotMobModels.filterNames. The written names must be
     * exactly what the resolvers find on the stock dex, each an existing field of the expected type,
     * and the old pre-R8 names must not be what the dex has any more (a literal-name lookup would fail).
     */
    private fun assertFilterModelNames(classes: List<ClassDef>, stock: List<ClassDef>) {
        val expected = resolveFilterFields(modelSource(stock))
        val written = modelNames(classes, "filterNames")
        assertEquals(expected.toMap(), written, "FotMobModels.filterNames vs the resolvers on the stock dex")
        val byType = stock.associateBy { it.type }
        for ((key, name) in written) {
            val cls = byType["Lcom/fotmob/models/${key.substringBefore('.')};"]
                ?: byType["Lcom/fotmob/models/search/${key.substringBefore('.')};"]
                ?: error("$key: no model class")
            if (key in FILTER_GETTERS) {
                assertTrue(cls.methods.any { it.name == name && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" }, "$key -> ${cls.type} has no getter $name")
            } else {
                assertTrue(cls.fields.any { it.name == name }, "$key -> ${cls.type} has no field $name")
            }
        }
        // Teams: home and away are two fields of one type, told apart by their toString labels only.
        assertTrue(written.getValue("Match.HomeTeam") != written.getValue("Match.AwayTeam"), "home and away team resolved to one field")
        assertTrue(written.keys.containsAll(FILTER_GETTERS) && written.getValue("League.shownName") != written.getValue("League.shownParentName"),
            "the league's own and its parent's shown name")
        // The extension's default stub is empty (identity names), so the patch really rewrote it.
        assertTrue(written.isNotEmpty(), "FotMobModels.filterNames was not rewritten")
        // Suggestion's list fields: found by label, each distinct and a List.
        val suggestions = suggestionFilters(modelSource(stock))
        assertEquals(SUGGESTION_FILTER_LABELS.size, suggestions.size, "Suggestion filtered fields")
        val suggestionFields = byType.getValue("Lcom/fotmob/models/search/Suggestion;").fields.associate { it.name to it.type }
        assertTrue(suggestions.keys.all { suggestionFields[it] == "Ljava/util/List;" }, "Suggestion filtered fields are not Lists: $suggestions")
    }

    /**
     * The resolvers fail loudly (no silent fallback): a class with two candidates of a type, an unknown
     * toString label and a class without the shape all throw. Run on the real Match, League and Team.
     */
    private fun assertModelResolversFailLoudly(stock: List<ClassDef>) {
        val source = modelSource(stock)
        val match = source.cls(T_MATCH)
        // Match has two Team fields (home and away): by type alone that is ambiguous.
        assertThrows(PatchException::class.java) { match.fieldOfType(T_TEAM) }
        // A class with no field of the type.
        assertThrows(PatchException::class.java) { source.cls(T_TEAM).fieldOfType(T_LEAGUE) }
        // A label the toString does not have, and one that is not followed by a field.
        assertThrows(PatchException::class.java) { toStringField(match, ",noSuchLabel:", source) }
        assertThrows(PatchException::class.java) { toStringField(match, ")", source) }
        // The positive controls resolve to String and Team typed fields.
        assertEquals("Ljava/lang/String;", toStringField(match, "Match(id:", source).type)
        assertEquals(T_TEAM, toStringField(match, ",homeTeam:", source).type)
        // MatchStatus: the constants keep their runtime names, the static fields do not; After90Minutes has none.
        val constants = matchStatusConstants(source.cls(T_MATCH_STATUS))
        assertTrue(constants.names.containsAll(FINISHED_STATUSES + listOf("NotStarted", "KickOffDelayed", "After90Minutes")), "MatchStatus constants ${constants.names}")
        assertTrue("After90Minutes" !in constants.fields, "After90Minutes unexpectedly has a field")
        assertEquals(constants.fields.values.toSet().size, constants.fields.size, "two MatchStatus constants share a field")
    }

    internal fun assertHideCountries(classes: List<ClassDef>, stock: List<ClassDef>) {
        assertFilterModelNames(classes, stock)
        assertModelResolversFailLoudly(stock)
        val suggestionFilters = suggestionFilters(modelSource(stock))
        val byType = classes.associateBy { it.type }

        // The constructors CountryFilter calls through reflection still exist (the patch checks them too).
        for ((type, shape) in REFLECTED_CONSTRUCTORS) {
            assertTrue(
                byType.getValue(type).methods.any {
                    // 243: the search holders keep only the kotlinx (int seen-bits, List) constructor.
                    val p = it.parameterTypes.map(CharSequence::toString)
                    it.name == "<init>" && (p == shape || (type.contains("/search/") && p == listOf("I") + shape))
                },
                "$type has no $shape constructor",
            )
        }
        assertEquals(5, REFLECTED_CONSTRUCTORS.size, "reflected constructors")

        val holder = byType.getValue("Lcom/fotmob/models/LiveMatchesAndLeagueRank;")
            .method("<init>", listOf("Lcom/fotmob/models/LiveMatches;", "Ljava/util/List;", "Lcom/fotmob/models/SystemMessage;")).instructions()
        val store = holder.indexOfFirst { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef()?.type == "Lcom/fotmob/models/LiveMatches;" }
        assertFilteredAt(holder, store, (holder[store] as TwoRegisterInstruction).registerA, "filterLiveMatches",
            "LiveMatchesAndLeagueRank.<init>", "Lcom/fotmob/models/LiveMatches;")

        val convert = byType.getValue("Lcom/fotmob/network/converters/LeagueConverter;")
            .method("convert", listOf("Lokhttp3/ResponseBody;")).instructions()
        val returns = convert.indices.filter { convert[it].opcode == Opcode.RETURN_OBJECT }
        assertTrue(returns.isNotEmpty(), "LeagueConverter.convert has no return-object")
        returns.forEach { assertFilteredAt(convert, it, (convert[it] as OneRegisterInstruction).registerA, "filterLeagues", "LeagueConverter.convert") }

        val suggestion = byType.getValue("Lcom/fotmob/models/search/Suggestion;")
        val seen = mutableSetOf<String>()
        suggestion.methods.filter { it.name == "<init>" && it.implementation != null }.forEach { ctor ->
            val insns = ctor.instructions()
            insns.indices.filter { insns[it].opcode == Opcode.IPUT_OBJECT }.forEach { index ->
                val field = insns[index].fieldRef()!!
                val helper = suggestionFilters[field.name] ?: return@forEach
                seen += field.name
                assertFilteredAt(insns, index, (insns[index] as TwoRegisterInstruction).registerA, helper,
                    "Suggestion.<init>${ctor.parameterTypes} ${field.name}")
            }
        }
        assertEquals(suggestionFilters.keys, seen, "Suggestion fields stored by a constructor")

        // Followed leagues and teams (2026-12-24): FotMob's two favourites indexes hand over the id set they are about to
        // store. The set is the one FotMob's own "is this a favourite" check, an (int)boolean that asks contains(), reads.
        val names = modelNames(classes, "filterNames")
        for ((model, key, helper) in listOf(Triple(T_LEAGUE, "League.id", "followedLeagues"), Triple(T_TEAM, "Team.id", "followedTeams"))) {
            val calls = classes.flatMap { it.methods }.filter { m ->
                m.instructions().any { it.methodRef()?.let { r -> r.definingClass == COUNTRY_FILTER && r.name == helper } == true }
            }
            assertEquals(1, calls.size, "methods that call CountryFilter.$helper")
            val index = calls.single()
            val code = index.instructions()
            val call = code.indexOfFirst { it.methodRef()?.name == helper }
            val indexStore = code[call + 1]
            assertTrue(indexStore.opcode == Opcode.IPUT_OBJECT && indexStore.fieldRef()!!.type == "Ljava/util/HashSet;", "$helper: the id set is not stored right after the call")
            assertEquals((indexStore as TwoRegisterInstruction).registerA, (code[call] as RegisterRangeInstruction).startRegister, "$helper: not the stored set")
            assertTrue(
                code.any { it.opcode == Opcode.IGET && it.fieldRef()!!.let { f -> f.definingClass == model && f.name == names.getValue(key) } },
                "$helper: the set is not filled from $key",
            )
            val set = indexStore.fieldRef()!!
            assertTrue(
                stock.flatMap { it.methods }.any { m ->
                    m.returnType == "Z" && m.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                        m.instructions().any { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()!!.let { f -> f.definingClass == set.definingClass && f.name == set.name } } &&
                        m.instructions().any { it.methodRef()?.name == "contains" }
                },
                "$helper: FotMob no longer answers \"is this a favourite\" from this set",
            )
        }

        // Both list patches are selected, yet each site is filtered once (the shared hooks patch).
        fun List<Instruction>.filterCalls() = count { it.methodRef()?.definingClass == COUNTRY_FILTER }
        assertEquals(1, holder.filterCalls(), "CountryFilter calls in LiveMatchesAndLeagueRank.<init>")
        assertEquals(returns.size, convert.filterCalls(), "CountryFilter calls in LeagueConverter.convert")
        val suggestionStores = suggestion.methods.filter { it.name == "<init>" && it.implementation != null }.sumOf { ctor ->
            ctor.instructions().count { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef()?.name in suggestionFilters.keys }
        }
        assertEquals(suggestionStores, suggestion.methods.sumOf { it.instructions().filterCalls() }, "CountryFilter calls in Suggestion constructors")

        // The picker seeds come from ActivityHooks.register (FotMobApp.onCreate).
        val register = byType.getValue(ACTIVITY_HOOKS).method("register", listOf("Landroid/app/Application;")).instructions()
        assertTrue(register.any { it.methodRef()?.let { r -> r.definingClass == COUNTRY_FILTER && r.name == "init" } == true },
            "ActivityHooks.register does not call CountryFilter.init")
        // Picker flags (2026-11-03): CountryFilter.init registers CountryIcons (FIFA -> ISO table,
        // every seed code covered: extensions/fotmob CountryIconsTest).
        val init = byType.getValue(COUNTRY_FILTER).method("init", listOf("Landroid/app/Application;"))
        assertOptionIconsWired(byType, init, "Lapp/template/extension/fotmob/CountryIcons;", images = true)

        // Hide competitions (2026-11-03) shares every hook above (fotMobListFiltersPatch, edited
        // once: one filter call per site, checked by assertFilteredAt's exact positions and below).
        // Each feature patch turns its part on: patched() returns true.
        for (type in listOf(COUNTRY_FILTER, COMPETITION_FILTER)) {
            val patched = byType.getValue(type).methods.single { it.name == "patched" && it.returnType == "Z" && it.parameterTypes.isEmpty() }
            assertForcedBoolean(patched, expected = true, label = "$type.patched()")
        }
        assertEquals("fotmob.hidden_competitions", HIDDEN_COMPETITIONS.id, "the Hidden competitions list id changed")
        assertCompetitionGroups(byType, COMPETITION_FILTER, "Lapp/template/extension/fotmob/FotMobKinds;")
        assertCountryLists(byType, COUNTRY_FILTER, listOf(HIDDEN_COUNTRIES.id), ONLY_SHOW_COUNTRIES.id)
        val competition = byType.getValue(COMPETITION_FILTER)
        assertTrue(competition.methods.flatMap { m -> m.instructions().mapNotNull { it.stringRef() } }
            .contains("https://images.fotmob.com/image_resources/logo/leaguelogo/%s.png"), "CompetitionFilter lost its logo URL")
        assertTrue(competition.methods.flatMap { m -> m.instructions().mapNotNull { it.stringRef() } }
            .contains("fotmob.hidden_competitions"), "CompetitionFilter does not use the fotmob.hidden_competitions list")
        assertTrue(init.instructions().any { it.methodRef()?.let { r -> r.definingClass == COMPETITION_FILTER && r.name == "init" } == true },
            "CountryFilter.init does not call CompetitionFilter.init")
        val competitionInit = competition.methods.single { it.name == "init" }
        assertOptionIconsWired(byType, competitionInit, "Lapp/template/extension/fotmob/CompetitionIcons;", images = true)
        // The seeds: the bundled leagues file (CountryData.competitionSeeds) goes to registerOptions
        // on a background thread started by CompetitionFilter.init.
        assertTrue(competitionInit.instructions().any { it.methodRef()?.let { r -> r.definingClass == "Ljava/lang/Thread;" && r.name == "start" } == true },
            "CompetitionFilter.init does not start the seed thread")
        val seedRunner = classes.filter { it.type.startsWith("Lapp/template/extension/fotmob/CompetitionFilter$") }
            .flatMap { it.methods }.flatMap { it.instructions() }.mapNotNull { it.methodRef() }
        assertTrue(seedRunner.any { it.definingClass == "Lapp/template/extension/fotmob/CountryData;" && it.name == "competitionSeeds" } &&
            seedRunner.any { it.definingClass == HEVAL_SETTINGS_CLASS && it.name == "registerOptions" },
            "the seed thread does not register CountryData.competitionSeeds")

        // Every hook consults the competition list too (and the countries list through patched()).
        val filter = byType.getValue(COUNTRY_FILTER)
        for (hook in listOf("filterLiveMatches", "filterLeagues") + SUGGESTION_FILTER_LABELS.values) {
            val calls = filter.methods.single { it.name == hook && it.parameterTypes.size == 1 }.instructions().mapNotNull { it.methodRef() }
            assertTrue(calls.any { it.definingClass == COMPETITION_FILTER && (it.name == "hidden" || it.name == "patched") },
                "CountryFilter.$hook does not consult CompetitionFilter")
        }
        // Competitions are offered from the leagues list, search and (246 has no full bundled list) the match lists.
        val reporters = filter.methods.filter { m -> m.instructions().any { it.methodRef()?.let { r -> r.definingClass == COMPETITION_FILTER && r.name == "reportSeen" } == true } }
            .map { it.name }.toSet()
        assertEquals(setOf("filterLeagues", "filterLeagueSuggestions", "offerCompetitions"), reporters, "CompetitionFilter.reportSeen callers")
    }

    /** The 2026-12-24 rows: opt-in, short, and one plain sentence. */
    @Test
    fun `the new FotMob rows are opt-in and plain`() {
        val rows = COMPETITION_TYPE_FEATURES + HIDDEN_COMPETITION_NAMES + HIDE_FINISHED_MATCHES + QUIET_HOURS + COPY_MATCH_DETAILS + COPY_MATCH_STATISTICS + LINE_UP_FEATURES
        assertEquals(
            listOf("hide_women", "hide_youth", "hide_reserves", "hide_friendlies", "hide_lower", "hide_names", "hide_finished", "quiet_hours", "copy_match", "copy_statistics", "lineup_hide_ratings", "lineup_hide_events")
                .map { "fotmob.$it" },
            rows.map { it.id },
        )
        rows.forEach { row ->
            assertTrue(!row.default && !row.calm, "${row.id} must be off by default")
            assertTrue(row.description.endsWith('.') && row.description.length <= 90 && row.name.length <= 40, "${row.id}: ${row.name} / ${row.description}")
            assertTrue(". " !in row.description, "${row.id}: not one sentence")
        }
        assertEquals(listOf("Hide competition types", "Hide in line-ups"), rows.map { it.checklist }.filter { it.isNotEmpty() }.distinct())
        encodeRegistry(rows)
    }

    // 2026-12-24: competition types, own words and finished matches share the list hooks (their sites are checked in
    // assertHideCountries). Every hook asks CompetitionRules for the saved choices before its "nothing is picked" exit.
    private fun assertCompetitionRules(classes: List<ClassDef>) {
        val byType = classes.associateBy { it.type }
        val filter = byType.getValue(COUNTRY_FILTER)
        for (hook in listOf("filterLiveMatches", "filterLeagues") + SUGGESTION_FILTER_LABELS.values) {
            val calls = filter.methods.single { it.name == hook && it.parameterTypes.size == 1 }.instructions().mapNotNull { it.methodRef() }
            assertEquals(1, calls.count { it.definingClass == COMPETITION_RULES && it.name == "current" }, "CountryFilter.$hook: rules asked")
            assertTrue(calls.any { it.definingClass == COMPETITION_RULES && it.name == "any" }, "CountryFilter.$hook leaves before the rules")
        }
        val rules = byType.getValue(COMPETITION_RULES).methods.flatMap { m -> m.instructions().mapNotNull { it.stringRef() } }
        val ids = (COMPETITION_TYPE_FEATURES + HIDDEN_COMPETITION_NAMES + HIDE_FINISHED_MATCHES).map { it.id }
        assertEquals(listOf("women", "youth", "reserves", "friendlies", "lower", "names", "finished").map { "fotmob.hide_$it" }, ids, "feature ids")
        assertTrue(rules.containsAll(ids), "CompetitionRules does not ask $ids")
    }

    /** Opcodes without alignment nops, and with the forms the dex writer picks by distance or index made equal. */
    private fun List<Instruction>.plainOpcodes() = map {
        when (it.opcode) {
            Opcode.GOTO_16, Opcode.GOTO_32 -> Opcode.GOTO
            Opcode.CONST_STRING_JUMBO -> Opcode.CONST_STRING
            else -> it.opcode
        }
    }.filter { it != Opcode.NOP }

    private fun Method.sameSignature(other: Method) = definingClass == other.definingClass && name == other.name && returnType == other.returnType &&
        parameterTypes.map(CharSequence::toString) == other.parameterTypes.map(CharSequence::toString)

    private fun List<ClassDef>.like(method: Method) = single { it.type == method.definingClass }.methods.single { it.sameSignature(method) }

    /** [patched] without the instructions at [inserted] is the stock method. */
    private fun assertOnlyInserted(patched: Method, stock: Method, inserted: Set<Int>, label: String) = assertEquals(
        stock.instructions().plainOpcodes(), patched.instructions().filterIndexed { i, _ -> i !in inserted }.plainOpcodes(), "$label: stock code changed",
    )

    /** At [index]: invoke-static/range {vR .. vR} of [owner].[helper], then the move of its result back into vR. */
    private fun assertThroughHelper(insns: List<Instruction>, index: Int, register: Int, owner: String, helper: String, move: Opcode, label: String) {
        val call = insns[index]
        assertTrue(
            call.opcode == Opcode.INVOKE_STATIC_RANGE && call.methodRef()?.let { it.definingClass == owner && it.name == helper } == true &&
                (call as RegisterRangeInstruction).let { it.startRegister == register && it.registerCount == 1 },
            "$label: v$register does not go through $helper; got ${call.opcode} ${call.methodRef()}",
        )
        assertTrue(insns[index + 1].opcode == move && (insns[index + 1] as OneRegisterInstruction).registerA == register, "$label: no $move v$register")
    }

    /** Calls of [owner] from outside: its own nested classes do not count. */
    private fun List<ClassDef>.callsTo(owner: String) = filter { it.type != owner && !it.type.startsWith(owner.dropLast(1) + "$") }.sumOf { cls ->
        cls.methods.sumOf { m -> m.instructions().count { it.methodRef()?.definingClass == owner } }
    }

    // Quiet hours (2026-12-24): each answer of FotMob's own "mute all alerts" setting in the push dispatcher (one) and in
    // the live update worker (two) goes through QuietAlerts.muted in its own register. Nothing else asks it: the setting's
    // row and the quick tile keep the user's own choice.
    private fun assertQuietHours(classes: List<ClassDef>, stock: List<ClassDef>) {
        fun Method.holds(vararg texts: String) = instructions().mapNotNull { it.stringRef() }.containsAll(texts.toList())
        // Up to 245 both read the preference by name; 246 asks the settings class's getter for it.
        val getter = stock.flatMap { it.methods }.singleOrNull { it.name == "<init>" && it.holds(ALERTS_MUTED) }
            ?.let { table -> mutedKey(table).let { key -> mutedGetter(stock.single { it.type == key.definingClass }, key) } }
        val dispatcher = stock.flatMap { it.methods }.single {
            it.returnType == "Ljava/lang/Object;" && it.holds("Got exception while processing push notification with bundle ", "newsAlert", "syncRequest")
        }
        val worker = stock.single { it.type == LIVE_UPDATE_WORKER_TYPE }.methods.single { mutedReads(it, getter).isNotEmpty() }
        for ((method, reads, helper) in listOf(Triple(dispatcher, 1, "muted"), Triple(worker, 2, "mutedLive"))) {
            val label = "${method.definingClass}->${method.name}"
            val patched = classes.like(method)
            val insns = patched.instructions()
            val calls = insns.indices.filter { insns[it].methodRef()?.definingClass == QUIET_ALERTS }
            assertEquals(reads, calls.size, "$label: quiet hours calls")
            val key = insns.singleOrNull { it.stringRef() == ALERTS_MUTED }?.let { (it as OneRegisterInstruction).registerA }
            assertEquals(getter == null, key != null, "$label: reads $ALERTS_MUTED by name")
            for (at in calls) {
                val read = insns[at - 2]
                assertTrue(
                    if (getter != null) {
                        read.methodRef()!!.let { it.definingClass == getter.definingClass && it.name == getter.name && it.parameterTypes.isEmpty() }
                    } else {
                        read.opcode == Opcode.INVOKE_VIRTUAL && (read as FiveRegisterInstruction).registerD == key &&
                            read.methodRef()!!.let { it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Z") }
                    },
                    "$label: not after a read of $ALERTS_MUTED",
                )
                assertEquals(Opcode.MOVE_RESULT, insns[at - 1].opcode, label)
                assertThroughHelper(insns, at, (insns[at - 1] as OneRegisterInstruction).registerA, QUIET_ALERTS, helper, Opcode.MOVE_RESULT, label)
            }
            assertOnlyInserted(patched, method, calls.flatMap { listOf(it, it + 1) }.toSet(), label)
        }
        assertEquals(3, classes.callsTo(QUIET_ALERTS), "QuietAlerts callers")
        val quiet = classes.single { it.type == QUIET_ALERTS }
        for (name in listOf("muted", "mutedLive")) {
            val helper = quiet.methods.single { it.name == name }.instructions()
            assertTrue(helper.any { it.stringRef() == QUIET_HOURS.id } && helper.any { it.methodRef()?.name == "active" }, "QuietAlerts.$name does not ask ${QUIET_HOURS.id}")
        }
        // The end of the quiet hours: FotMob's own scheduler, with the seconds passed on and no match to restore.
        val schedule = stock.flatMap { it.methods }.single { it.returnType == "V" && it.holds("live-update-wake-up", "Scheduling Live Update wake-up in %s seconds") }
        val wakeUp = quiet.methods.single { it.name == "wakeUp" }
        assertTrue(quiet.methods.single { it.name == "mutedLive" }.instructions().any { it.methodRef()?.name == "wakeUp" }, "mutedLive does not book the wake-up")
        val call = wakeUp.instructions().first()
        assertTrue(call.methodRef()!!.let { it.definingClass == schedule.definingClass && it.name == schedule.name }, "wakeUp calls ${call.methodRef()}")
        assertEquals(wakeUp.implementation!!.registerCount - 4 to 4, (call as RegisterRangeInstruction).let { it.startRegister to it.registerCount }, "wakeUp arguments")
    }

    // Add TV channels to calendar entries (2026-12-27): the listings' constructor hands itself over at its end, the one
    // calendar entry builder passes its match and intent on after the end time, and four readers read the listings.
    private fun assertCalendarTv(classes: List<ClassDef>, stock: List<ClassDef>) {
        fun ClassDef.toStringMethod() = methods.single { it.name == "toString" && it.parameterTypes.isEmpty() }
        val listings = stock.single { it.type == TV_SCHEDULES }
        val constructor = listings.methods.single { it.name == "<init>" }
        val patchedConstructor = classes.like(constructor)
        val end = patchedConstructor.instructions().lastIndex - 1
        val handed = patchedConstructor.instructions()[end]
        assertTrue(handed.methodRef()?.let { it.definingClass == CALENDAR_TV && it.name == "remember" } == true && patchedConstructor.instructions()[end + 1].opcode == Opcode.RETURN_VOID, "the TV listings' constructor")
        assertEquals(patchedConstructor.implementation!!.registerCount - 1 to 1, (handed as RegisterRangeInstruction).let { it.startRegister to it.registerCount }, "the constructor hands over itself")
        assertOnlyInserted(patchedConstructor, constructor, setOf(end), "TvSchedules.<init>")

        val builder = stock.flatMap { it.methods }.single { m -> m.instructions().any { it.stringRef() == "vnd.android.cursor.item/event" } && m.parameterTypes.any { it.toString() == T_MATCH } }
        val patched = classes.like(builder)
        val insns = patched.instructions()
        val at = insns.indices.single { insns[it].methodRef()?.definingClass == CALENDAR_TV }
        val call = insns[at] as FiveRegisterInstruction
        val intent = (insns[at - 1] as OneRegisterInstruction).registerA
        assertTrue(insns[at - 1].opcode == Opcode.MOVE_RESULT_OBJECT && insns[at - 2].methodRef()?.let { it.name == "putExtra" && it.parameterTypes.last().toString() == "J" } == true, "not after the end time")
        assertEquals(Triple(2, patched.implementation!!.registerCount - 2, intent), Triple(call.registerCount, call.registerC, call.registerD), "the match and the intent")
        // The next read of a team still takes the match from the same register, so it is the match there.
        assertTrue(insns[at + 1].fieldRef()?.definingClass == T_MATCH && (insns[at + 1] as TwoRegisterInstruction).registerB == call.registerC, "the match's register after the hook")
        assertTrue(insns.none { it.stringRef() == "description" }, "FotMob's entry has a description of its own now")
        assertOnlyInserted(patched, builder, setOf(at), "calendar entry")
        assertEquals(2, classes.callsTo(CALENDAR_TV), "CalendarTv callers")

        val helper = classes.single { it.type == CALENDAR_TV }
        fun reads(name: String) = helper.methods.single { it.name == name }.instructions()[1]
        assertEquals(toStringField(stock.single { it.type == T_MATCH }, "Match(id:", modelSource(stock)).name, reads("matchId").fieldRef()?.name, "Match.id")
        val byMatch = listings.toStringMethod().instructions().mapNotNull { it.fieldRef() }.single()
        assertEquals(byMatch.name to "Ljava/util/LinkedHashMap;", reads("liveMatches").fieldRef()?.let { it.name to it.type }, "the listings by match id")
        // FotMob's own "is this match on TV" question asks the same map with a String and reads a TvInfo from it.
        assertTrue(stock.filter { it.type != TV_SCHEDULES }.flatMap { it.methods }.any { m ->
            m.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/String;" && m.instructions().let { code ->
                val read = code.indexOfFirst { it.fieldRef()?.let { f -> f.definingClass == TV_SCHEDULES && f.name == byMatch.name } == true }
                read >= 0 && code.drop(read).take(4).any { it.methodRef()?.name == "get" } &&
                    code.drop(read).take(6).any { it.opcode == Opcode.CHECK_CAST && (it as ReferenceInstruction).reference.toString() == TV_INFO }
            }
        }, "no app code asks the listings by match id")
        val station = stock.single { it.type == TV_INFO.replace("TvInfo", "TvScheduleChannel") }
        assertEquals(toStringField(station, ", name=", modelSource(stock)).name, reads("stationName").fieldRef()?.name, "the station's name")
        val stations = reads("stations").methodRef()!!
        assertTrue(stations.definingClass == TV_INFO && stock.single { it.type == TV_INFO }.methods.single { it.name == stations.name && it.parameterTypes.isEmpty() }.returnType == "Ljava/util/List;", "the stations of a match")
        assertTrue(helper.methods.any { m -> m.instructions().any { it.stringRef() == CALENDAR_TV_CHANNELS.id } }, "CalendarTv never asks for its switch")
    }

    // Copy match details (2026-12-24): the row menu builder and the match page's menu builder start with one call that
    // passes their own parameters on; the rest is stock. CopyMatch returns at once while the switch is off.
    private fun assertCopyMatchDetails(classes: List<ClassDef>, stock: List<ClassDef>) {
        val rowMenu = stock.flatMap { it.methods }.single { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                m.parameterTypes.drop(1).take(3).map(CharSequence::toString) == ROW_MENU_PARAMETERS
        }
        val pageMenu = stock.flatMap { it.methods }.single { m ->
            m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/Menu;", "Landroid/view/MenuInflater;") &&
                m.instructions().any { (it as? NarrowLiteralInstruction)?.narrowLiteral == 0x7f0f0002 }
        }
        for ((method, helper, count) in listOf(Triple(rowMenu, "addRowItem", 4), Triple(pageMenu, "addPageItem", 2))) {
            val label = "${method.definingClass}->${method.name}"
            val patched = classes.like(method)
            val insns = patched.instructions()
            val at = insns.indices.single { insns[it].methodRef()?.definingClass == COPY_MATCH }
            val first = patched.implementation!!.registerCount - patched.parameterTypes.size - if (AccessFlags.STATIC.isSet(patched.accessFlags)) 0 else 1
            val call = insns[at] as RegisterRangeInstruction
            assertEquals(helper, insns[at].methodRef()!!.name, label)
            assertEquals(first to count, call.startRegister to call.registerCount, "$label: the call does not pass p0 and on")
            if (method === rowMenu) {
                assertEquals(0, at, "$label: not at entry")
                assertOnlyInserted(patched, method, setOf(at), label)
            }
        }
        // CopyStatistics uses a few of its helpers.
        assertEquals(2, classes.filter { it.type != COPY_STATISTICS }.callsTo(COPY_MATCH), "CopyMatch callers")
        // The fields CopyMatch.only finds by type.
        assertEquals(1, stock.single { it.type == pageMenu.definingClass }.fields.count { it.type == MATCH_ACTIVITY_TYPE }, "the builder's page")
        assertEquals(1, stock.single { it.type == MATCH_ACTIVITY_TYPE }.fields.count { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == T_MATCH }, "the page's match")

        val written = modelNames(classes, "copyNames")
        assertEquals(resolveCopyNames(modelSource(stock)).toMap(), written, "FotMobModels.copyNames vs the resolvers on the stock dex")
        val match = stock.single { it.type == T_MATCH }
        assertEquals("I", match.fields.single { it.name == written.getValue("Match.homeScore") }.type, "home score")
        assertTrue(written.getValue("Match.homeScore") != written.getValue("Match.awayScore"), "home and away score resolved to one field")
        assertTrue(stock.single { it.type == T_TEAM }.methods.any {
            it.name == written.getValue("Team.shownName") && it.returnType == "Ljava/lang/String;" && it.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z")
        }, "Team.shownName")

        // FotMob's own "has started" rule names the same statuses, and its web link the same address.
        val constants = matchStatusConstants(stock.single { it.type == T_MATCH_STATUS }).fields
        val excluded = STATUSES_WITHOUT_SCORE.map { constants[it] ?: error("MatchStatus.$it has no field") }.toSet()
        assertTrue(match.methods.any { m ->
            m.returnType == "Z" && m.parameterTypes.isEmpty() &&
                m.instructions().filter { it.opcode == Opcode.SGET_OBJECT }.mapNotNull { it.fieldRef() }.map { it.name }.let { it.size == excluded.size && it.toSet() == excluded }
        }, "no Match getter excludes exactly $STATUSES_WITHOUT_SCORE")
        fun strings(all: List<ClassDef>, type: String) = all.single { it.type == type }.methods.flatMap { m -> m.instructions().mapNotNull { it.stringRef() } }
        val link = "https://www.fotmob.com/match/"
        assertTrue(stock.single { it.type == "Lcom/fotmob/network/FotMobDataLocation;" }.methods.single { it.name == "getUrlForMatchOnWeb" }
            .instructions().any { it.stringRef() == link }, "FotMob's match link changed")
        assertTrue(strings(classes, COPY_MATCH).containsAll(listOf(link, COPY_MATCH_DETAILS.id) + STATUSES_WITHOUT_SCORE), "CopyMatch strings")
    }

    // Copy match statistics (2026-12-26): the method that builds the Stats tab's rows hands them over with its MatchFact and
    // its period once they are finished, in the register it fills next; the match page's menu builder passes its own
    // parameters on. CopyStatistics returns at once while the switch is off.
    private fun assertCopyMatchStatistics(classes: List<ClassDef>, stock: List<ClassDef>) {
        val builder = stock.flatMap { it.methods }.single { m ->
            m.name == "invokeSuspend" && m.instructions().any { it.stringRef() == "statsMode, %s, matchResource: %s" }
        }
        val label = "${builder.definingClass}->${builder.name}"
        val at = builder.finishedRows { type -> stock.firstOrNull { it.type == type }?.isEnumOfPeriods() == true }
        val patched = classes.like(builder)
        val insns = patched.instructions()
        val period = insns[at.index]
        assertTrue(
            period.opcode == Opcode.IGET_OBJECT && (period as TwoRegisterInstruction).let { it.registerA == at.scratch && it.registerB == at.self } &&
                period.fieldRef()!!.let { it.definingClass == builder.definingClass && it.name == at.period.name },
            "$label: does not read its period into v${at.scratch}",
        )
        val call = insns[at.index + 1]
        assertTrue(call.opcode == Opcode.INVOKE_STATIC && call.methodRef()!!.let { it.definingClass == COPY_STATISTICS && it.name == "onRows" }, "$label: calls ${call.methodRef()}")
        assertEquals(
            listOf(3, at.rows, at.fact, at.scratch),
            (call as FiveRegisterInstruction).let { listOf(it.registerCount, it.registerC, it.registerD, it.registerE) }, "$label: arguments",
        )
        // The register is filled again right after, and stock casts the MatchFact right before.
        assertEquals(at.scratch, (insns[at.index + 2] as TwoRegisterInstruction).registerA, "$label: the borrowed register is not filled again")
        assertEquals(Opcode.CHECK_CAST, insns[at.index - 1].opcode, "$label: the hook does not follow the cast")
        assertOnlyInserted(patched, builder, setOf(at.index, at.index + 1), label)

        val pageMenu = classes.flatMap { it.methods }.single { m ->
            m.returnType == "V" && m.instructions().any { it.methodRef()?.let { c -> c.definingClass == COPY_STATISTICS && c.name == "addPageItem" } == true }
        }
        assertTrue(pageMenu.instructions().any { (it as? NarrowLiteralInstruction)?.narrowLiteral == 0x7f0f0002 }, "the entry is not in the match page's menu")
        val add = pageMenu.instructions().single { it.methodRef()?.definingClass == COPY_STATISTICS } as RegisterRangeInstruction
        assertEquals(pageMenu.implementation!!.registerCount - 3 to 2, add.startRegister to add.registerCount, "addPageItem does not get p0 and p1")
        assertEquals(2, classes.callsTo(COPY_STATISTICS), "CopyStatistics callers")
        assertEquals(1, stock.single { it.type == T_MATCH_FACT }.fields.count { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == T_MATCH }, "the fact's match")

        // Every name the extension reads exists in the class it reads it from.
        val written = modelNames(classes, "statisticsNames")
        assertEquals(resolveStatisticsNames(modelSource(stock)).toMap(), written, "FotMobModels.statisticsNames vs the resolvers on the stock dex")
        val number = "Ljava/lang/Number;"
        val list = "Ljava/util/List;"
        val format = "Ljava/text/NumberFormat;"
        val fields = mapOf(
            "StatRow" to mapOf("title" to "I", "home" to number, "away" to number, "format" to format, "words" to "Lkotlin/jvm/functions/Function1;"),
            "PairRow" to mapOf("title" to "I", "home" to list, "away" to list),
            "PossessionRow" to mapOf("title" to "I", "home" to "F", "away" to "F", "format" to format),
            "HeaderRow" to mapOf("id" to "Ljava/lang/Integer;", "text" to "Ljava/lang/String;"),
        )
        for ((row, types) in fields) {
            val cls = stock.single { it.type == "L" + written.getValue("$row.class").replace('.', '/') + ";" }
            for ((name, type) in types) assertEquals(type, cls.fields.single { it.name == written.getValue("$row.$name") }.type, "$row.$name")
        }
        assertEquals(fields.keys.size, fields.keys.map { written.getValue("$it.class") }.toSet().size, "row classes")

        // The possession row's two shares have no names of their own: its view writes "home" into the left text and "away"
        // into the right one (id/stat_value and id/stat_value_2).
        val possession = stock.single { it.type == "L" + written.getValue("PossessionRow.class").replace('.', '/') + ";" }
        val draw = possession.methods.single { it.isStatic() && it.params().size == 6 && it.params().subList(2, 5) == listOf("F", "F", "Lkotlin/Pair;") }
        fun Instruction.draws() = methodRef()?.let { it.definingClass == draw.definingClass && it.name == draw.name && it.params() == draw.params() } == true
        val binder = possession.methods.single { m -> m.params() == listOf(draw.params()[1]) && m.instructions().any { it.draws() } }.instructions()
        val drawn = binder.indices.single { binder[it].draws() }
        val shares = (binder[drawn] as RegisterRangeInstruction).startRegister + 2
        assertEquals(
            listOf("home", "away").map { written.getValue("PossessionRow.$it") },
            listOf(shares, shares + 1).map { register ->
                binder.take(drawn).last { it.opcode == Opcode.IGET && (it as TwoRegisterInstruction).registerA == register }.fieldRef()!!.name
            },
            "the shares the possession row's view gets",
        )
        val resources = resourceTable(File(repoRoot(), "apks/fotmob/base.apk"))
        val holder = stock.single { it.type == draw.params()[1] }
        val views = holder.methods.single { it.name == "<init>" }.instructions()
        fun viewField(id: String): String {
            val number = resources.getLocalResource("id", id)!!.resourceId
            val from = views.indices.single { (views[it] as? NarrowLiteralInstruction)?.narrowLiteral == number }
            return views.drop(from).first { it.opcode == Opcode.IPUT_OBJECT }.fieldRef()!!.name
        }
        // Without an animation each text is fetched right before its share: p2 left, p3 right.
        val texts = draw.instructions()
        val firstShare = draw.implementation!!.registerCount - draw.parameterTypes.size + 2
        for ((offset, id) in listOf("stat_value", "stat_value_2").withIndex()) {
            val value = texts.indices.single {
                texts[it].methodRef()?.let { c -> c.definingClass == "Ljava/lang/Float;" && c.name == "valueOf" } == true &&
                    (texts[it] as FiveRegisterInstruction).registerC == firstShare + offset
            }
            val getter = texts.take(value).last { it.methodRef()?.definingClass == holder.type }.methodRef()!!
            assertEquals(viewField(id), holder.methods.single { it.name == getter.name && it.params().isEmpty() }.instructions().first().fieldRef()!!.name, "$id does not show share $offset")
        }
    }

    // Hide in line-ups (2026-12-24): only what the drawing code reads changes. Every reader of a rating or best-player mark
    // that knows the line-up's filter asks LineUps first and skips the read when hidden; the team's rating and the
    // substitutions pass through a helper; the event getter answers an empty list. Models and other readers stay stock.
    private fun assertHideInLineUps(classes: List<ClassDef>, stock: List<ClassDef>) {
        val fields = lineUpFields(modelSource(stock))
        fun Instruction.reads(field: FieldReference) = opcode.name.startsWith("iget") &&
            fieldRef()?.let { it.definingClass == field.definingClass && it.name == field.name && it.type == field.type } == true
        fun readers(vararg wanted: FieldReference) = stock.filter { !it.type.startsWith("Lcom/fotmob/models/") }.flatMap { it.methods }
            .filter { m -> m.instructions().any { insn -> wanted.any { insn.reads(it) } } }

        val badges = readers(fields.rating, fields.best).filter { T_LINEUP_FILTER in it.params() }
        assertEquals(2, badges.size, "methods that draw a rating: ${badges.map { it.name }}")
        for (method in badges) {
            val patched = classes.like(method)
            val insns = patched.instructions()
            val label = "${method.definingClass}->${method.name}"
            val filter = filterRegister(patched)!!
            val inserted = mutableSetOf<Int>()
            for (field in listOf(fields.rating, fields.best)) {
                val read = insns.indices.single { insns[it].reads(field) }
                val (target, source) = (insns[read] as TwoRegisterInstruction).let { it.registerA to it.registerB }
                assertTrue(target != source, "$label: the read's target is not free before it")
                assertEquals(
                    listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_4, Opcode.GOTO),
                    insns.subList(read - 5, read).plainOpcodes(), "$label: in front of ${field.name}",
                )
                val call = insns[read - 5]
                assertTrue(
                    call.methodRef()?.let { it.definingClass == LINE_UPS && it.name == "hidesRatings" } == true &&
                        (call as RegisterRangeInstruction).let { it.startRegister == filter && it.registerCount == 1 },
                    "$label: the filter v$filter is not asked",
                )
                for (at in read - 4 until read - 1) assertEquals(target, (insns[at] as OneRegisterInstruction).registerA, "$label: register at $at")
                assertEquals(0, (insns[read - 2] as NarrowLiteralInstruction).narrowLiteral, "$label: hidden value")
                assertEquals(read, insns.branchTarget(read - 3), "$label: off does not reach the stock read")
                assertEquals(read + 1, insns.branchTarget(read - 1), "$label: hidden does not skip the read")
                // A jump to the stock read would skip the question.
                val jumps = insns.indices.filter { insns[it] is OffsetInstruction && insns[it].opcode !in SWITCHES && insns.branchTarget(it) == read }
                assertEquals(listOf(read - 3), jumps, "$label: jumps to the read")
                inserted += read - 5 until read
            }
            assertOnlyInserted(patched, method, inserted, label)
        }

        val team = readers(fields.teamRating).single { it.returnType == "V" && it.params().firstOrNull() == T_LINEUP_TEAM && it.name != "<init>" }
        val swaps = readers(fields.substitutions).single { it.returnType == "V" && it.name != "<init>" && it.params().take(2) == listOf(T_LINEUP_PLAYER, T_LINEUP_FILTER) }
        for ((method, field, helper) in listOf(Triple(team, fields.teamRating, "teamRating"), Triple(swaps, fields.substitutions, "substitutions"))) {
            val patched = classes.like(method)
            val insns = patched.instructions()
            val label = "${method.definingClass}->${method.name}"
            val read = insns.indices.single { insns[it].reads(field) }
            assertThroughHelper(insns, read + 1, (insns[read] as TwoRegisterInstruction).registerA, LINE_UPS, helper, Opcode.MOVE_RESULT_OBJECT, label)
            assertOnlyInserted(patched, method, setOf(read + 1, read + 2), label)
        }

        val events = stock.single { it.type == T_PERFORMANCE }.methods.single { it.returnType == "Ljava/util/ArrayList;" && it.params() == listOf(T_EVENT_TYPES) }
        val patched = classes.like(events).instructions()
        assertEquals(listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, Opcode.RETURN_OBJECT), patched.take(4).map { it.opcode }, "events")
        assertTrue(patched[0].methodRef()?.let { it.definingClass == LINE_UPS && it.name == "events" } == true, "events: ${patched[0].methodRef()}")
        for (at in 1..3) assertEquals(0, (patched[at] as OneRegisterInstruction).registerA, "events: register at $at")
        assertEquals(4, patched.branchTarget(2), "events: off does not reach the stock code")
        assertOnlyInserted(classes.like(events), events, setOf(0, 1, 2, 3), "events")
        // Only the class that draws the players asks for events, so nothing else loses them.
        val callers = stock.filter { cls -> cls.methods.any { m -> m.instructions().any { it.methodRef()?.let { r -> r.definingClass == T_PERFORMANCE && r.name == events.name && r.returnType == events.returnType } == true } } }
        assertEquals(badges.map { it.definingClass }.distinct(), callers.map { it.type }, "callers of the event getter")
        assertEquals(7, classes.callsTo(LINE_UPS), "LineUps callers")
        // The constant LineUps compares with is the enum's own name.
        assertTrue(stock.single { it.type == T_LINEUP_FILTER }.methods.single { it.name == "<clinit>" }.instructions().any { it.stringRef() == "TOTW" }, "LineupFilter.TOTW")
        val strings = classes.single { it.type == LINE_UPS }.methods.flatMap { m -> m.instructions().mapNotNull { it.stringRef() } }
        assertTrue(strings.containsAll(LINE_UP_FEATURES.map { it.id } + "TOTW"), "LineUps strings: $strings")
    }

    // Slower live refresh: in the match page ticker (found like the fingerprint), the const/16 15
    // limit goes through the feature's value helper (30 while on) right before the if-lt.
    private fun assertSlowerLiveRefresh(classes: List<ClassDef>) {
        val sites = classes.flatMap { it.methods }.flatMap { m ->
            val insns = m.instructions()
            insns.indices.filter { insns[it].referencesString("Refreshing match facts!") }.mapNotNull { log ->
                // 245 hoists the log string to the method start; the ticker compare follows it.
                (log + 1 until insns.size).firstOrNull { insns[it].opcode == Opcode.IF_LT }?.let { Triple(m, insns, it) }
            }
        }
        assertEquals(1, sites.size, "match refresh tickers: ${sites.map { "${it.first.definingClass}.${it.first.name}" }}")
        val (method, insns, branch) = sites.single()
        val label = "${method.definingClass}.${method.name} (match refresh)"
        val limit = (insns[branch] as TwoRegisterInstruction).registerB
        val ref = valueHelperCallAt(insns, branch - 2, limit, label)
        // 243 hoists the limit's `const/16 15` to the start of the method: it must still be there, in the
        // compare's register, and the compare reads the counter first.
        assertTrue(
            insns.take(branch).any {
                it.opcode == Opcode.CONST_16 && (it as NarrowLiteralInstruction).narrowLiteral == 15 && (it as OneRegisterInstruction).registerA == limit
            },
            "$label: no const 15 into the compared limit v$limit before the if-lt"
        )
        assertEquals(Opcode.IGET, insns[branch - 3].opcode, "$label: the counter is not read right before the helper")
        assertEquals(method.definingClass, ref.definingClass, "$label: helper class")
        // The helper scales its argument (15 -> 30) while on and returns it otherwise.
        val helper = classes.single { it.type == ref.definingClass }.methods.single {
            it.name == ref.name && it.parameterTypes.map(CharSequence::toString) == ref.parameterTypes.map(CharSequence::toString)
        }
        val hLabel = "${ref.definingClass}->${ref.name}"
        val target = assertGate(helper, SLOWER_LIVE_REFRESH.id, hLabel)
        val h = helper.instructions()
        val p0 = helper.implementation!!.registerCount - 1
        assertTrue(
            h[4].opcode == Opcode.MUL_INT_LIT8 && (h[4] as NarrowLiteralInstruction).narrowLiteral == 2 &&
                (h[4] as TwoRegisterInstruction).registerB == p0 && h[5].opcode == Opcode.RETURN &&
                (h[5] as OneRegisterInstruction).registerA == (h[4] as TwoRegisterInstruction).registerA,
            "$hLabel: the enabled path does not return p0 * 2"
        )
        assertEquals(6, target, "$hLabel: the stock path is not the gate target")
        assertEquals(Opcode.RETURN, h[6].opcode, "$hLabel: stock path")
        assertEquals(p0, (h[6] as OneRegisterInstruction).registerA, "$hLabel: stock path returns p0")
    }

    private fun assertHevalControls(classes: List<ClassDef>) {
        val byType = classes.associateBy { it.type }
        for (type in listOf(HEVAL_SETTINGS_CLASS, "${HEVAL_EXTENSION}Registry;", "${HEVAL_EXTENSION}InitProvider;",
            "${HEVAL_EXTENSION}ui/HevalControlsActivity;", FOTMOB_CONTROLS_ENTRY, ACTIVITY_HOOKS, ANIMATION_SPEED, SYSTEM_FONT_EXTENSION,
            COUNTRY_FILTER, "Lapp/template/extension/fotmob/CountryData;", "Lapp/template/extension/fotmob/CountrySeeds;",
            COMPETITION_FILTER, "Lapp/template/extension/fotmob/CompetitionIcons;")) {
            assertTrue(type in byType, "$type is not in the patched dex")
        }
        val entryStrings = byType.getValue(FOTMOB_CONTROLS_ENTRY).methods.flatMap { m -> m.instructions().mapNotNull { it.stringRef() } }
        assertTrue("Patch settings" in entryStrings, "the Settings row does not say \"Patch settings\"")

        // The registry lists exactly the FotMob features (any record order: execution order).
        val registry = byType.getValue("${HEVAL_EXTENSION}Registry;").methods.single { it.name == "encoded" }.instructions()
        assertTrue(registry[0].opcode == Opcode.CONST_STRING_JUMBO && registry[1].opcode == Opcode.RETURN_OBJECT, "Registry.encoded() was not rewritten")
        val encoded = registry[0].stringRef()!!.split('\n')
        val wanted = encodeRegistry(
            listOf(
                HIDE_BETTING_CONTENT, DISABLE_RATING_PROMPTS, DISABLE_PLUS_PROMO_POPUP, USE_SYSTEM_FONT, AMOLED_BLACK,
                DISABLE_ANIMATIONS, FASTER_ANIMATIONS, SLOWER_LIVE_REFRESH, HIDDEN_COUNTRIES, ONLY_SHOW_COUNTRIES, HIDDEN_COMPETITIONS,
                SPOILER_FREE_MODE, SPOILER_FREE_MATCHES, SPOILER_FREE_COMPETITIONS,
                SPOILER_FREE_NOTIFICATIONS, SPOILER_FREE_LISTS, SPOILER_FREE_MATCH_PAGE, SPOILER_FREE_WIDGET,
                SPOILER_FREE_KEEP_FINAL, HIDE_COOKIE_BANNERS, DISABLE_UPDATE_PROMPTS, HIDE_PROMO_CARDS,
                HIDE_SETTINGS_ROWS, DISABLE_LIVE_MATCH_NOTIFICATION, OPEN_ARTICLES_IN_BROWSER,
                HIDE_NOTIFICATION_PERMISSION_PROMPT, HIDE_ONBOARDING_SHEETS, HIDE_PREDICTOR_PROMOS, TIME_24_HOUR,
            ) + START_TAB_FEATURES + MAIN_TAB_FEATURES + MATCH_TAB_FEATURES + DEFAULT_MATCH_TAB_FEATURES + HIDE_PAGE_TAB_FEATURES + DEFAULT_PAGE_TAB_FEATURES + KEEP_SCREEN_ON_FEATURE + FACTS_CARDS.map { it.feature } +
                COMPETITION_TYPE_FEATURES + HIDDEN_COMPETITION_NAMES + HIDE_FINISHED_MATCHES + QUIET_HOURS + COPY_MATCH_DETAILS + COPY_MATCH_STATISTICS + LINE_UP_FEATURES +
                CALENDAR_TV_CHANNELS,
        ).split('\n')
        assertTrue(
            encoded.first() == wanted.first() && encoded.size == wanted.size && encoded.toSet() == wanted.toSet(),
            "Registry.encoded() is\n${encoded.joinToString("\n")}\nexpected (any order)\n${wanted.joinToString("\n")}"
        )

        // The "Animation speed" row shows the first option that is on. Both start on, and off wins in AnimationSpeed.
        fun row(id: String) = encoded.indexOfFirst { id in it }.also { assertTrue(it > 0, "$id is not registered") }
        assertTrue(row(DISABLE_ANIMATIONS.id) < row(FASTER_ANIMATIONS.id), "the animation row would show Faster animations while animations are off")

        // Manifest: the non-exported init provider (initOrder 1000) and the non-exported screen.
        val manifestFile = workDir.walkTopDown()
            .firstOrNull { it.name == "AndroidManifest.xml" && it.readText().contains("hevalcontrols") }
            ?: error("no decoded AndroidManifest.xml with Patch settings under $workDir")
        val manifest = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifestFile).documentElement
        fun elements(tag: String) = manifest.getElementsByTagName(tag).let { list -> (0 until list.length).map { list.item(it) as Element } }
        val provider = elements("provider").single { it.getAttribute("android:name") == "app.template.extension.hevalcontrols.InitProvider" }
        assertTrue(
            provider.getAttribute("android:authorities") == "$PKG.hevalcontrols" && provider.getAttribute("android:exported") == "false" &&
                provider.getAttribute("android:initOrder") == "1000",
            "Patch settings provider has the wrong authority, exported flag or initOrder"
        )
        val activity = elements("activity").single { it.getAttribute("android:name") == "app.template.extension.hevalcontrols.ui.HevalControlsActivity" }
        assertEquals("false", activity.getAttribute("android:exported"), "HevalControlsActivity exported")

        // The Settings row: SettingsActivity.onCreate calls addRow(this) right after setContentView.
        val onCreate = byType.getValue(SETTINGS_ACTIVITY).method("onCreate", listOf("Landroid/os/Bundle;"))
        val insns = onCreate.instructions()
        val setContent = insns.indexOfFirst { it.methodRef()?.name == "setContentView" }
        val entry = insns[setContent + 1]
        assertTrue(
            entry.opcode == Opcode.INVOKE_STATIC_RANGE && entry.methodRef()?.definingClass == FOTMOB_CONTROLS_ENTRY &&
                entry.methodRef()?.name == "addRow" &&
                (entry as RegisterRangeInstruction).startRegister == onCreate.implementation!!.registerCount - 2,
            "SettingsActivity.onCreate does not call addRow(p0) after setContentView; got ${entry.opcode} ${entry.methodRef()}"
        )
        assertEquals(1, insns.count { it.methodRef()?.definingClass == FOTMOB_CONTROLS_ENTRY }, "addRow calls")

        // #264: on every resume, ActivityHooks (registered from FotMobApp.onCreate, a dependency of
        // Patch settings) calls PatchSettingsShortcut.onResumed, which puts the long press on the
        // More tab of the bottom bar and the navigation rail through the core's ProfileShortcut.
        val shortcut = "Lapp/template/extension/fotmob/PatchSettingsShortcut;"
        val resumed = byType.getValue(ACTIVITY_HOOKS).method("onActivityResumed", listOf("Landroid/app/Activity;")).instructions()
        assertEquals(1, resumed.count { it.methodRef()?.let { r -> r.definingClass == shortcut && r.name == "onResumed" } == true },
            "ActivityHooks.onActivityResumed does not call PatchSettingsShortcut.onResumed once")
        val shortcutStrings = byType[shortcut]?.methods?.flatMap { m -> m.instructions().mapNotNull { it.stringRef() } }
            ?: error("$shortcut is not in the patched dex")
        for (name in listOf("navigation_more", "bottomNavigationView", "navigationRailView")) {
            assertTrue(name in shortcutStrings, "PatchSettingsShortcut does not look up $name")
        }
        assertTrue(byType[shortcut]!!.methods.flatMap { it.instructions() }.any {
            it.methodRef()?.let { r -> r.definingClass == "${HEVAL_EXTENSION}ui/ProfileShortcut;" && r.name == "attach" } == true
        }, "PatchSettingsShortcut does not attach the long press")
        assertTrue("${HEVAL_EXTENSION}ui/ProfileShortcut;" in byType, "ProfileShortcut is not in the patched dex")
    }

    // Spoiler-free mode. 1: onMessageReceived starts with the switch gate, then reads RemoteMessage's
    // Bundle, asks SpoilerFree.blocksPush and returns; the gate and the "not blocked" branch both land
    // on the stock first instruction. 2/3: the (Menu, MenuInflater) builders that inflate
    // menu/activity_match_facts_v2 and menu/league_info (241 ids, aapt2 dump resources) start with the
    // gate, then pass the menu and the builder's activity field to the extension.
    /** Whether [this] instruction writes [register] (a wide result also writes the next one). */
    private fun Instruction.writesRegisterOrPair(register: Int): Boolean {
        if (!opcode.setsRegister() || this !is OneRegisterInstruction) return false
        return registerA == register || (opcode.setsWideRegister() && registerA + 1 == register)
    }

    /**
     * Batch C-I (2026-12-01, 243). The match page tab list builder is found like the patch does (the
     * method with the eight tab keys and the odds log line, in the stock and the patched dex). Each of the
     * six hideable tabs' `ArrayList.add(descriptor)` is replaced by MatchTabs.add(list, descriptor, match,
     * key) on the registers the stock add used, the key register still holds the key string at the add, the
     * Match register is the MatchFact read before the Facts tab and nothing writes it before the add; the
     * Facts and Odds adds stay stock. The league table row's Match read is followed by the pass-through on
     * its own register and the stock null check. KeepScreenOn is wired from the activity hooks.
     */
    private fun assertMatchTabsTableAndScreen(classes: List<ClassDef>, stock: List<ClassDef>) {
        val matchType = "Lcom/fotmob/models/Match;"
        val matchFact = "Lcom/fotmob/android/feature/match/model/MatchFact;"
        fun builder(all: List<ClassDef>) = all.flatMap { cls -> cls.methods.filter { m ->
            m.name == "invokeSuspend" && m.instructions().let { insns ->
                insns.any { it.stringRef() == "Should show odds tab, building url" } &&
                    HIDEABLE_TABS.all { tab -> insns.any { it.stringRef() == tab.key } }
            }
        } }.single()
        val before = builder(stock).instructions()
        val after = builder(classes).instructions()

        // Stock facts: each hideable tab's add is ArrayList.add right after the descriptor constructor.
        val listRegister = (before.first { it.methodRef()?.name == "add" && it.methodRef()?.definingClass == "Ljava/util/ArrayList;" } as FiveRegisterInstruction).registerC
        val factsAt = before.indexOfFirst { it.stringRef() == "Facts" }
        val matchRead = (0 until factsAt).last { i ->
            before[i].opcode == Opcode.IGET_OBJECT && before[i].fieldRef()?.let { it.definingClass == matchFact && it.type == matchType } == true
        }
        val matchRegister = (before[matchRead] as OneRegisterInstruction).registerA
        assertTrue(matchRegister <= 15 && listRegister <= 15, "the builder's list v$listRegister / Match v$matchRegister do not fit a 4-bit operand")

        var replaced = 0
        for (tab in HIDEABLE_TABS) {
            val const = before.indexOfFirst { it.stringRef() == tab.key }
            assertTrue(const > matchRead, "${tab.key}: added before the Match is read")
            val ctor = (const + 1 until before.size).first { before[it].opcode == Opcode.INVOKE_DIRECT && before[it].methodRef()?.name == "<init>" }
            val keyRegister = (before[const] as OneRegisterInstruction).registerA
            val stockAdd = before[ctor + 1] as FiveRegisterInstruction
            assertTrue(
                stockAdd.opcode == Opcode.INVOKE_VIRTUAL && stockAdd.methodRef()?.name == "add" &&
                    stockAdd.registerD == (before[ctor] as FiveRegisterInstruction).registerC && stockAdd.registerC == listRegister,
                "${tab.key}: the stock add is not ArrayList.add(new descriptor)",
            )
            assertEquals(keyRegister, (before[ctor] as FiveRegisterInstruction).registerE, "${tab.key}: the constructor takes the key string")
            assertTrue((const + 1 until ctor).none { before[it].writesRegisterOrPair(keyRegister) }, "${tab.key}: the key register is overwritten")
            assertTrue((matchRead + 1..ctor + 1).none { before[it].writesRegisterOrPair(matchRegister) }, "${tab.key}: the Match register is overwritten before the add")

            // Patched: same position (the replacement is one-for-one), the call on exactly those registers.
            val call = after[ctor + 1]
            val ref = call.methodRef()
            assertTrue(
                call.opcode == Opcode.INVOKE_STATIC && ref?.definingClass == MATCH_TABS && ref.name == "add" &&
                    ref.parameterTypes.map(CharSequence::toString) ==
                    listOf("Ljava/util/List;", "Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/String;"),
                "${tab.key}: no MatchTabs.add at the stock add; got ${call.opcode} $ref",
            )
            call as FiveRegisterInstruction
            assertEquals(
                listOf(listRegister, stockAdd.registerD, matchRegister, keyRegister),
                listOf(call.registerC, call.registerD, call.registerE, call.registerF),
                "${tab.key}: MatchTabs.add registers (list, descriptor, match, key)",
            )
            // The patched key const-string and constructor are untouched.
            assertEquals(tab.key, after[const].stringRef(), "${tab.key}: key const-string")
            assertEquals(keyRegister, (after[const] as OneRegisterInstruction).registerA, "${tab.key}: key register")
            assertEquals(before[ctor].methodRef()?.name, after[ctor].methodRef()?.name, "${tab.key}: descriptor constructor")
            assertEquals(before[ctor].methodRef()?.definingClass, after[ctor].methodRef()?.definingClass, "${tab.key}: descriptor class")
            replaced++
        }
        assertEquals(HIDEABLE_TABS.size, replaced)
        assertEquals(before.size, after.size, "one-for-one: the builder keeps its instruction count")
        assertEquals(HIDEABLE_TABS.size, after.count { it.methodRef()?.definingClass == MATCH_TABS }, "MatchTabs.add calls")
        // The Facts and Odds adds (and nothing else) stay ArrayList.add.
        val adds = after.count { it.opcode == Opcode.INVOKE_VIRTUAL && it.methodRef()?.name == "add" && it.methodRef()?.definingClass == "Ljava/util/ArrayList;" }
        val stockAdds = before.count { it.opcode == Opcode.INVOKE_VIRTUAL && it.methodRef()?.name == "add" && it.methodRef()?.definingClass == "Ljava/util/ArrayList;" }
        assertEquals(stockAdds - HIDEABLE_TABS.size, adds, "ArrayList.add calls left (Facts and Odds)")
        assertTrue(classes.any { it.type == MATCH_TABS }, "MatchTabs is not in the patched dex")

        // League table overlay: the stock row reads its Match field and checks it for null; the patched
        // row passes that same register through SpoilerFree.tableOverlayMatch before the check.
        fun tableRow(all: List<ClassDef>) = all.flatMap { cls -> cls.methods.filter { m ->
            m.returnType == "V" && m.instructions().any { it.stringRef() == "\nposition difference " }
        } }.single()
        fun Instruction.isRowMatchRead(owner: String) = opcode == Opcode.IGET_OBJECT && fieldRef()?.let { it.definingClass == owner && it.type == matchType } == true
        val stockRow = tableRow(stock)
        val rowBefore = stockRow.instructions()
        val readAt = rowBefore.indices.single { rowBefore[it].isRowMatchRead(stockRow.definingClass) }
        val rowRegister = (rowBefore[readAt] as OneRegisterInstruction).registerA
        assertEquals(Opcode.IF_EQZ, rowBefore[readAt + 1].opcode, "stock row: the Match read is not followed by its null check")
        assertEquals(rowRegister, (rowBefore[readAt + 1] as OneRegisterInstruction).registerA, "stock row: null check register")
        val rowAfter = tableRow(classes).instructions()
        assertEquals(
            listOf(Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT_OBJECT, Opcode.CHECK_CAST, Opcode.IF_EQZ),
            rowAfter.subList(readAt, readAt + 5).map { it.opcode }, "table row: read, pass-through, null check",
        )
        val overlay = rowAfter[readAt + 1] as RegisterRangeInstruction
        assertTrue(
            overlay.methodRef()?.definingClass == SPOILER_FREE && overlay.methodRef()?.name == "tableOverlayMatch" &&
                overlay.startRegister == rowRegister && overlay.registerCount == 1,
            "table row: tableOverlayMatch must take v$rowRegister; got ${overlay.methodRef()} v${overlay.startRegister}",
        )
        assertEquals(rowRegister, (rowAfter[readAt + 2] as OneRegisterInstruction).registerA, "table row: result register")
        assertEquals(rowRegister, (rowAfter[readAt + 3] as OneRegisterInstruction).registerA, "table row: cast register")
        assertEquals(matchType, ((rowAfter[readAt + 3] as ReferenceInstruction).reference as TypeReference).type, "table row: cast type")
        assertEquals(rowRegister, (rowAfter[readAt + 4] as OneRegisterInstruction).registerA, "table row: null check register")
        assertEquals(rowBefore.size + 3, rowAfter.size, "table row: exactly three instructions added")

        assertBatchC2(classes, stock)
        assertSpoilerFreeChunkA(classes, stock)
        assertSpoilerFreeTables(classes, stock)

        // Keep screen on: the activity hooks' onActivityResumed calls KeepScreenOn.onResumed(activity).
        val hooks = classes.single { it.type == ACTIVITY_HOOKS }
        assertTrue(
            hooks.method("onActivityResumed").instructions().any { it.methodRef()?.definingClass == KEEP_SCREEN_ON && it.methodRef()?.name == "onResumed" },
            "ActivityHooks.onActivityResumed does not call KeepScreenOn.onResumed",
        )
        assertTrue(classes.any { it.type == MATCH_ACTIVITY_TYPE }, "MatchActivity is not in the app")
        // The extension's class-name string is the activity the patch asserts exists.
        val keepOn = classes.single { it.type == KEEP_SCREEN_ON }
        assertTrue(
            keepOn.methods.any { m -> m.instructions().any { it.stringRef() == MATCH_ACTIVITY.removeSurrounding("L", ";").replace('/', '.') } },
            "KeepScreenOn's activity name is not the patch's MATCH_ACTIVITY ($MATCH_ACTIVITY)",
        )
        // The switch id the extension reads is the registered feature's id.
        assertTrue(
            keepOn.methods.any { m -> m.instructions().any { it.stringRef() == KEEP_SCREEN_ON_FEATURE.id } },
            "KeepScreenOn does not read the switch ${KEEP_SCREEN_ON_FEATURE.id}",
        )
    }

    /**
     * Hide cookie banners: in HtmlWrapperActivity.onCreate the only WebView.setWebViewClient call is
     * followed by invoke-static/range CookieBannerHider.install on the same WebView register; the
     * null-WebView branch still jumps past both, the rest of onCreate is stock, and the extension
     * (with its wrapping client and the page script) is merged.
     */
    private fun assertHideCookieBanners(classes: List<ClassDef>, stock: List<ClassDef>) {
        val byType = classes.associateBy { it.type }
        for (type in listOf(COOKIE_BANNER_HIDER, "${COOKIE_BANNER_HIDER.removeSuffix(";")}\$Client;", "Lapp/template/extension/fotmob/CookieBanners;")) {
            assertTrue(type in byType, "$type is not in the patched dex")
        }
        val hider = byType.getValue(COOKIE_BANNER_HIDER)
        val install = hider.method("install", listOf("Landroid/webkit/WebView;"))
        assertTrue(AccessFlags.STATIC.isSet(install.accessFlags), "CookieBannerHider.install is not static")
        assertTrue(install.instructions().any { it.methodRef()?.let { r -> r.definingClass == COOKIE_BANNER_HIDER && r.name == "isEnabled" } == true },
            "CookieBannerHider.install does not check the Patch settings switch")
        assertTrue(hider.method("isEnabled", listOf()).instructions().any {
            it.methodRef()?.let { r -> r.definingClass == HEVAL_SETTINGS_CLASS && r.name == "isEnabled" } == true
        }, "CookieBannerHider.isEnabled does not ask HevalSettings")
        // D8 may outline the API 26 getWebViewClient call into an ExternalSyntheticApiModelOutline
        // static (WebView)WebViewClient, so follow one static call.
        fun MethodReference.isGetClient() = definingClass == "Landroid/webkit/WebView;" && name == "getWebViewClient"
        val installCalls = install.instructions().mapNotNull { it.methodRef() }
        val readsClient = installCalls.any { ref ->
            ref.isGetClient() || (ref.returnType == "Landroid/webkit/WebViewClient;" &&
                ref.parameterTypes.map(CharSequence::toString) == listOf("Landroid/webkit/WebView;") &&
                byType[ref.definingClass]?.methods?.singleOrNull {
                    it.name == ref.name && it.returnType == ref.returnType &&
                        it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/webkit/WebView;")
                }
                    ?.instructions()?.any { it.methodRef()?.isGetClient() == true } == true)
        }
        assertTrue(readsClient, "CookieBannerHider.install does not keep FotMob's client")
        assertTrue(installCalls.any { it.definingClass == "Landroid/webkit/WebView;" && it.name == "setWebViewClient" } &&
            install.instructions().any { it.opcode == Opcode.INSTANCE_OF && it.typeRef() == "${COOKIE_BANNER_HIDER.removeSuffix(";")}\$Client;" },
            "CookieBannerHider.install does not set its wrapping client once")
        val client = byType.getValue("${COOKIE_BANNER_HIDER.removeSuffix(";")}\$Client;")
        for (callback in listOf("onPageCommitVisible", "onPageFinished")) {
            val body = client.method(callback, listOf("Landroid/webkit/WebView;", "Ljava/lang/String;")).instructions().mapNotNull { it.methodRef() }
            assertTrue(body.any { it.definingClass == "Landroid/webkit/WebViewClient;" && it.name == callback }, "Client.$callback does not forward to FotMob's client")
            assertTrue(body.any { it.definingClass == COOKIE_BANNER_HIDER && it.name == "inject" }, "Client.$callback does not run the page script")
        }
        val scriptStrings = byType.getValue("Lapp/template/extension/fotmob/CookieBanners;").methods
            .flatMap { m -> m.instructions().mapNotNull { it.stringRef() } }
        assertTrue("#onetrust-consent-sdk" in scriptStrings && "didomi-popup-open" in scriptStrings, "CookieBanners lost its selector lists")

        val params = listOf("Landroid/os/Bundle;")
        val onCreate = byType.getValue(HTML_WRAPPER_ACTIVITY).method("onCreate", params)
        val stockOnCreate = stock.single { it.type == HTML_WRAPPER_ACTIVITY }.method("onCreate", params)
        val label = "HtmlWrapperActivity.onCreate"
        val insns = onCreate.instructions()
        fun Instruction.isSetClient() = methodRef()?.let { it.definingClass == "Landroid/webkit/WebView;" && it.name == "setWebViewClient" } == true
        assertEquals(1, insns.count { it.isSetClient() }, "$label: setWebViewClient calls")
        val set = insns.indexOfFirst { it.isSetClient() }
        val webView = (insns[set] as FiveRegisterInstruction).registerC
        val hook = insns[set + 1]
        assertTrue(
            hook.opcode == Opcode.INVOKE_STATIC_RANGE && hook.methodRef()?.definingClass == COOKIE_BANNER_HIDER &&
                hook.methodRef()?.name == "install" && (hook as RegisterRangeInstruction).startRegister == webView &&
                hook.registerCount == 1,
            "$label: no CookieBannerHider.install(v$webView) right after setWebViewClient; got ${hook.opcode} ${hook.methodRef()}"
        )
        assertEquals(1, insns.count { it.methodRef()?.definingClass == COOKIE_BANNER_HIDER }, "$label: CookieBannerHider calls")
        // The null check before the client setup jumps past setWebViewClient and the hook.
        val guard = (set downTo 0).first { insns[it].opcode == Opcode.IF_EQZ && (insns[it] as OneRegisterInstruction).registerA == webView }
        assertEquals(set + 2, insns.branchTarget(guard), "$label: the null-WebView branch does not land after the hook")
        assertEquals(
            stockOnCreate.instructions().map { it.opcode }.filter { it != Opcode.NOP },
            insns.filterIndexed { index, _ -> index != set + 1 }.map { it.opcode }.filter { it != Opcode.NOP },
            "$label: stock code changed",
        )
    }

    /**
     * AMOLED black (a Patch settings switch): the night Base.Theme.FotMob.DayNight is untouched, a new
     * HevalAmoledOverlay style holds the twenty attributes at near-black values, and the activity hook
     * applies it (AmoledBlack.applyTheme from ActivityHooks.onActivityCreated).
     */
    private fun assertAmoledBlack(classes: List<ClassDef>) {
        fun styles(dir: String): Map<String, Map<String, String>> {
            val file = workDir.walkTopDown().singleOrNull { it.name == "styles.xml" && it.parentFile.name == dir }
                ?: error("no decoded $dir/styles.xml under $workDir")
            val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
            val nodes = doc.getElementsByTagName("style")
            return (0 until nodes.length).map { nodes.item(it) as Element }.associate { style ->
                val items = style.getElementsByTagName("item")
                style.getAttribute("name") to (0 until items.length).map { items.item(it) as Element }
                    .associate { it.getAttribute("name") to it.textContent.trim() }
            }
        }
        val night = styles("values-night")["Base.Theme.FotMob.DayNight"] ?: error("values-night: Base.Theme.FotMob.DayNight not found")
        assertEquals("@color/nero_black", night["cardBackgroundColor"], "the night theme keeps its stock cardBackgroundColor")
        assertEquals("@color/chinese_black", night["bottomNavBackgroundColor"], "the night theme keeps its stock bottomNavBackgroundColor")
        assertEquals("@color/black", night["appBackground"], "appBackground stays black")
        assertEquals("@color/nero_black", night["colorContainer"], "the night theme keeps its stock colorContainer")
        assertEquals("@color/dark_charcoal", night["popupMenuBackgroundColor"], "the night theme keeps its stock popupMenuBackgroundColor")

        val overlay = styles("values")["HevalAmoledOverlay"] ?: error("values: HevalAmoledOverlay not found")
        fun String.opaque() = lowercase().let { if (it.length == 9 && it.startsWith("#ff")) "#" + it.substring(3) else it }
        val expected = mapOf(
            "cardBackgroundColor" to "#0a0a0a", "colorSurface" to "#0a0a0a", "colorSurfaceContainer" to "#0a0a0a",
            "colorSurfaceContainerLow" to "#0a0a0a", "colorSurfaceContainerHigh" to "#0a0a0a",
            "colorSurfaceContainerHighest" to "#0a0a0a", "bottomNavBackgroundColor" to "#000000",
            "cardInCardHeaderBackground" to "#141414", "chipBackgroundUnselected" to "#141414",
            "bottomSheetBackgroundColor" to "#121212", "popupMenuBackgroundColor" to "#121212",
            "colorContainer" to "#0a0a0a", "predictorCardBackgroundColor" to "#0a0a0a",
            "predictorBottomSheetBackgroundColor" to "#0a0a0a", "onboardingBottomSheetBackground" to "#0a0a0a",
            "newsTopTransferItemBackgroundColor" to "#0a0a0a", "segmentedButtonsBackgroundColor" to "#0a0a0a",
            "segmentedButtonsInsideCardSelectedBackgroundColor" to "#0a0a0a",
            "fifaRankGraphBackgroundColor" to "#0a0a0a", "switchTrackBackgroundColorUnchecked" to "#0a0a0a",
        )
        // Issue #146: every item must reference a color resource, never a raw value. FotMob resolves
        // some of these attributes through TypedArray.getResourceId + Context.getColorStateList (qo0.z,
        // used by the league table row); a raw value has resource id 0, the call throws and the row
        // stops binding, so the table showed no points.
        overlay.forEach { (name, value) ->
            assertTrue(value.startsWith("@color/"), "HevalAmoledOverlay $name must reference a color resource, is $value")
        }
        val colorsFile = workDir.walkTopDown().singleOrNull { it.name == "colors.xml" && it.parentFile.name == "values" }
            ?: error("no decoded values/colors.xml under $workDir")
        val colorDoc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(colorsFile)
        val colorNodes = colorDoc.getElementsByTagName("color")
        val colors = (0 until colorNodes.length).map { colorNodes.item(it) as Element }
            .associate { it.getAttribute("name") to it.textContent.trim() }
        val resolved = overlay.mapValues { (name, ref) ->
            colors[ref.removePrefix("@color/")]?.opaque() ?: error("values/colors.xml has no ${ref.removePrefix("@color/")} for $name")
        }
        assertEquals(expected, resolved, "HevalAmoledOverlay items (resolved colors)")

        // The hook: ActivityHooks.onActivityCreated calls AmoledBlack.applyTheme.
        val hooks = classes.single { it.type == "Lapp/template/extension/fotmob/ActivityHooks;" }
        val created = hooks.methods.single { it.name == "onActivityCreated" }
        val calls = created.implementation!!.instructions.mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference) }
        assertTrue(
            calls.any { it.definingClass == "Lapp/template/extension/fotmob/AmoledBlack;" && it.name == "applyTheme" },
            "ActivityHooks.onActivityCreated does not apply the AMOLED overlay",
        )
        assertTrue(classes.any { it.type == "Lapp/template/extension/fotmob/AmoledBlack;" }, "AmoledBlack is not in the patched dex")
    }

    internal fun assertSpoilerFree(classes: List<ClassDef>, stock: List<ClassDef>) {
        val featureId = SPOILER_FREE_MODE.id
        assertTrue(classes.any { it.type == SPOILER_FREE }, "SpoilerFree is not in the patched dex")
        val service = "Lcom/fotmob/android/feature/notification/push/PushMessagingService;"
        val remoteMessage = "Lcom/google/firebase/messaging/RemoteMessage;"
        val params = listOf(remoteMessage)
        val push = classes.single { it.type == service }.method("onMessageReceived", params)
        val stockPush = stock.single { it.type == service }.method("onMessageReceived", params)
        val label = "PushMessagingService.onMessageReceived"
        val target = assertGate(push, featureId, label)
        val insns = push.instructions()
        assertEquals(
            listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID),
            insns.subList(4, 10).map { it.opcode }, "$label: spoiler path",
        )
        val bundle = insns[5].fieldRef()
        assertTrue(bundle?.definingClass == remoteMessage && bundle.type == "Landroid/os/Bundle;", "$label: reads $bundle, not the message Bundle")
        val check = insns[6].methodRef()
        assertTrue(check?.definingClass == SPOILER_FREE && check.name == "blocksPush", "$label: calls $check, not SpoilerFree.blocksPush")
        assertEquals(10, target, "$label: the gate does not jump to the stock code")
        assertEquals(10, insns.branchTarget(8), "$label: a push that is not blocked does not reach the stock code")
        assertEquals(
            stockPush.instructions().map { it.opcode }.filter { it != Opcode.NOP },
            insns.drop(10).map { it.opcode }.filter { it != Opcode.NOP }, "$label: stock code changed",
        )

        val menuShape = listOf("Landroid/view/Menu;", "Landroid/view/MenuInflater;")
        fun builder(all: List<ClassDef>, menuId: Long) = all.flatMap { it.methods }.filter { m ->
            m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == menuShape &&
                m.instructions().any { (it as? NarrowLiteralInstruction)?.narrowLiteral?.toLong() == menuId } &&
                m.instructions().any { it.methodRef()?.let { r -> r.definingClass == "Landroid/view/MenuInflater;" && r.name == "inflate" } == true }
        }.also { assertEquals(1, it.size, "builders inflating menu 0x${menuId.toString(16)}") }.single()
        for ((menuId, helper) in listOf(0x7f0f0002L to "addMatchItem", 0x7f0f0004L to "addCompetitionItem")) {
            val method = builder(classes, menuId)
            val stockMethod = builder(stock, menuId)
            val where = "${method.definingClass}->${method.name} ($helper)"
            // Copy match details and Copy match statistics each add one call to the match menu, before or after this gate.
            val copies = setOf(COPY_MATCH, COPY_STATISTICS)
            val start = method.instructions().takeWhile { it.methodRef()?.definingClass in copies }.size
            val menuTarget = assertGate(method, featureId, where, start)
            val body = method.instructions()
            // Compact form (p1 at most v15): iget-object v0, p0 + invoke-static {p1, v0}; else the
            // parameters are first copied into v0/v1 with move-object/from16.
            val path = body.subList(start + 4, menuTarget).map { it.opcode }
            assertTrue(
                path == listOf(Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC) ||
                    path == listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.IGET_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.INVOKE_STATIC),
                "$where: menu item path is $path",
            )
            val host = body.subList(start + 4, menuTarget).single { it.opcode == Opcode.IGET_OBJECT }.fieldRef()!!
            assertEquals(method.definingClass, host.definingClass, "$where: the activity field is not the builder's own")
            if (helper == "addMatchItem") assertEquals("Lcom/fotmob/android/feature/match/ui/MatchActivity;", host.type, "$where: activity field")
            val call = body[menuTarget - 1].methodRef()
            assertTrue(call?.definingClass == SPOILER_FREE && call.name == helper, "$where: calls $call")
            // Alignment nops before switch payloads move with the inserted code, so they are ignored.
            fun List<Instruction>.withoutNops() = map { it.opcode }.filter { it != Opcode.NOP }
            assertEquals(stockMethod.instructions().withoutNops(), body.drop(menuTarget).filter { it.methodRef()?.definingClass !in copies }.withoutNops(), "$where: stock builder changed")
        }

        // 4. Live score widget (242): the state builder that LiveScoreAppWidget's row builder calls (static
        // (Context, Match, String)) carries the started-flag override at every started check. A marked
        // match counts as not started there, so the row shows the kickoff time (if-eqz skips the call
        // for a match that has not started).
        val widgetRow = classes.single { it.type == LIVE_SCORE_WIDGET }.methods.single {
            it.returnType == "Landroid/widget/RemoteViews;" && !AccessFlags.SYNTHETIC.isSet(it.accessFlags) &&
                it.parameterTypes.take(2).map(CharSequence::toString) == listOf("Landroid/content/Context;", "Lcom/fotmob/models/Match;")
        }
        val builderRef = widgetRow.instructions().mapNotNull { it.methodRef() }.single {
            it.returnType != "V" && it.returnType != "Landroid/widget/RemoteViews;" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "Lcom/fotmob/models/Match;", "Ljava/lang/String;")
        }
        val widget = classes.single { it.type == builderRef.definingClass }.methods.single {
            it.name == builderRef.name && it.parameterTypes.map(CharSequence::toString) == builderRef.parameterTypes.map(CharSequence::toString)
        }
        val w = widget.instructions()
        val wLabel = "${widget.definingClass}->${widget.name}"
        val hides = w.indices.filter { w[it].methodRef()?.let { r -> r.definingClass == SPOILER_FREE && r.name == "hidesScoreInWidget" } == true }
        assertTrue(hides.isNotEmpty(), "$wLabel: no hidesScoreInWidget override")
        val startedCalls = w.indices.filter {
            w[it].opcode == Opcode.INVOKE_VIRTUAL && w[it].methodRef()?.let { r ->
                r.definingClass == "Lcom/fotmob/models/Match;" && r.returnType == "Z" && r.parameterTypes.isEmpty() &&
                    r.name == w[hides.first() - 3].methodRef()?.name
            } == true
        }
        assertEquals(startedCalls.size, hides.size, "$wLabel: started checks and overrides")
        val started = w[hides.first() - 3].methodRef()
        for (hide in hides) {
            val flag = (w[hide - 2] as OneRegisterInstruction).registerA
            assertEquals(
                listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.XOR_INT_LIT8),
                w.subList(hide - 2, hide + 3).map { it.opcode }, "$wLabel: started-check override at $hide",
            )
            assertTrue(w[hide - 3].opcode == Opcode.INVOKE_VIRTUAL && w[hide - 3].methodRef()?.name == started?.name, "$wLabel: override at $hide does not follow the started check")
            assertEquals((w[hide - 3] as FiveRegisterInstruction).registerC, (w[hide] as RegisterRangeInstruction).startRegister, "$wLabel: hidesScore gets the match")
            assertTrue(
                (w[hide - 1] as OneRegisterInstruction).registerA == flag && (w[hide + 1] as OneRegisterInstruction).registerA == flag &&
                    (w[hide + 2] as TwoRegisterInstruction).registerA == flag && (w[hide + 2] as NarrowLiteralInstruction).narrowLiteral == 1,
                "$wLabel: the override at $hide does not write !hidesScore back into the started flag v$flag",
            )
            assertEquals(hide + 3, w.branchTarget(hide - 1), "$wLabel: a match that has not started does not skip the override at $hide")
        }

        // 5. Match rows: each method that formats the live score ("%d %s- %d") carries the same
        // started-flag override at every started check (six in 241), and no started check is left bare.
        val rowMethods = classes.flatMap { it.methods }.filter { m ->
            val ins = m.instructions()
            ins.any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == SCORE_FORMAT } &&
                ins.any { it.methodRef()?.let { r -> r.definingClass == SPOILER_FREE && r.name.startsWith("hidesScore") } == true }
        }
        assertEquals(6, rowMethods.size, "methods that format the live score and carry the started override")
        var matchPageObservers = 0
        var fixtureRows = 0
        var tieRows = 0
        var headerAggregates = 0
        for (row in rowMethods) {
            val r = row.instructions()
            val rLabel = "${row.definingClass}->${row.name}"
            val hides = r.indices.filter {
                r[it].methodRef()?.let { ref -> ref.definingClass == SPOILER_FREE && ref.name.startsWith("hidesScore") } == true
            }
            val startedCalls = r.indices.filter {
                r[it].methodRef()?.let { ref ->
                    ref.definingClass == "Lcom/fotmob/models/Match;" && ref.name == started!!.name &&
                        ref.returnType == "Z" && ref.parameterTypes.isEmpty()
                } == true
            }
            // Two rows clear a flag parameter at their start: the fixture row, which carries the override at its finished
            // and in-progress checks too, and the tie row, whose caller decides whether the score is written.
            val clearsFlag = hides.first() == 0
            val isFixtureRow = clearsFlag && row.parameterTypes.first().toString() == "Lcom/fotmob/models/Match;"
            val isTieRow = clearsFlag && !isFixtureRow
            if (isFixtureRow) fixtureRows++
            if (isTieRow) {
                tieRows++
                assertTieRowInputs(row, classes, stock, rLabel)
            }
            if (clearsFlag) assertCountsPassThrough(r, rLabel)
            // The match page header also writes the aggregate, behind a boolean field of the Match.
            val (aggregates, overrides) = hides.drop(if (clearsFlag) 1 else 0).partition { r[it - 2].opcode == Opcode.IGET_BOOLEAN }
            headerAggregates += aggregates.size
            for (at in aggregates) {
                val get = r[at - 2] as TwoRegisterInstruction
                assertEquals("Lcom/fotmob/models/Match;", r[at - 2].fieldRef()?.definingClass, "$rLabel: aggregate flag at $at")
                assertEquals(get.registerB, (r[at] as RegisterRangeInstruction).startRegister, "$rLabel: hidesScore gets the match")
                assertTrue(
                    r[at - 1].opcode == Opcode.IF_EQZ && r[at + 1].opcode == Opcode.MOVE_RESULT && r[at + 2].opcode == Opcode.XOR_INT_LIT8 &&
                        listOf(at - 1, at + 1, at + 2).all { (r[it] as OneRegisterInstruction).registerA == get.registerA },
                    "$rLabel: the aggregate flag v${get.registerA} is not cleared",
                )
            }
            if (isFixtureRow) assertTrue(overrides.size > startedCalls.size, "$rLabel: only the started checks are hooked")
            else assertEquals(startedCalls.size, overrides.size, "$rLabel: started checks and overrides")
            // Each surface answers to its own switch: the match page (MatchActivity and its observers,
            // which hold the activity in a field: 242's header observer e28), the ongoing notification
            // and every other row use their own SpoilerFree check.
            val expectedHelper = when (row.definingClass) {
                MATCH_ACTIVITY_TYPE -> "hidesScoreOnMatchPage"
                LIVE_UPDATE_WORKER_TYPE -> "hidesScoreInNotifications"
                else -> if (classes.single { it.type == row.definingClass }.holdsMatchActivity()) "hidesScoreOnMatchPage" else "hidesScoreInLists"
            }
            if (row.definingClass != MATCH_ACTIVITY_TYPE && expectedHelper == "hidesScoreOnMatchPage") matchPageObservers++
            assertTrue(
                hides.all { r[it].methodRef()?.name == expectedHelper },
                "$rLabel: the override must call SpoilerFree.$expectedHelper; got ${hides.map { r[it].methodRef()?.name }}",
            )
            // What the hooks are for: with the score hidden, no path writes it (the notification masks its text instead).
            if (expectedHelper != "hidesScoreInNotifications") {
                fun flow(hidden: Boolean) = row.constantFlow { call ->
                    when {
                        call.definingClass != SPOILER_FREE -> null
                        call.name == expectedHelper -> if (hidden) 1 else 0
                        call.name == "countInLists" && hidden -> 0
                        else -> null
                    }
                }
                val shown = flow(hidden = false)
                val hiddenFlow = flow(hidden = true)
                assertTrue(shown.formats(SCORE_FORMAT).isNotEmpty(), "$rLabel: the score is never written, marked or not")
                assertEquals(listOf<Int>(), hiddenFlow.formats(SCORE_FORMAT), "$rLabel: writes the score of a hidden match")
                // MatchActivity's countdown text ("%s" from the resources) is the one format the flow cannot name.
                assertEquals(if (row.definingClass == MATCH_ACTIVITY_TYPE) 1 else 0, hiddenFlow.openFormats().size, "$rLabel: a format nobody looked at")
                if (isFixtureRow) {
                    // The won/drawn/lost colour asks which team the page is about, the red cards take their count and a list of views.
                    fun Instruction.isResult() = opcode == Opcode.IGET && fieldRef()?.definingClass == T_TEAM
                    fun Instruction.isRedCards() = methodRef()?.parameterTypes?.any { it.toString() == "Ljava/util/ArrayList;" } == true
                    assertTrue(shown.reaches { it.isResult() }.isNotEmpty() && shown.reaches { it.isRedCards() }.isNotEmpty(), "$rLabel: no result colour or red cards")
                    assertEquals(listOf<Int>(), hiddenFlow.reaches { it.isResult() || it.isRedCards() }, "$rLabel: result colour or red cards of a hidden match")
                }
            }
            for (h in overrides) {
                assertEquals(
                    listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.XOR_INT_LIT8),
                    r.subList(h - 2, h + 3).map { it.opcode }, "$rLabel: started-check override at $h",
                )
                val receiver = when (val call = r[h - 3]) {
                    is FiveRegisterInstruction -> call.registerC
                    is RegisterRangeInstruction -> call.startRegister
                    else -> -1
                }
                assertEquals(receiver, (r[h] as RegisterRangeInstruction).startRegister, "$rLabel: hidesScore gets the match")
                val flag = (r[h - 2] as OneRegisterInstruction).registerA
                assertTrue(
                    (r[h + 1] as OneRegisterInstruction).registerA == flag && (r[h + 2] as TwoRegisterInstruction).registerA == flag &&
                        (r[h + 2] as NarrowLiteralInstruction).narrowLiteral == 1,
                    "$rLabel: the override does not write !hidesScore back into the started flag v$flag",
                )
                assertEquals(h + 3, r.branchTarget(h - 1), "$rLabel: a match that has not started does not skip the override")
            }
        }
        // The match header observer (e28 in 242) is a separate class holding MatchActivity: it must
        // answer to the match page switch, not the lists switch.
        assertTrue(matchPageObservers >= 1, "no MatchActivity observer row uses hidesScoreOnMatchPage")
        assertEquals(1, fixtureRows, "fixture rows (competition and team pages)")
        assertEquals(1, tieRows, "tie rows (team-vs-team lists)")
        assertEquals(1, headerAggregates, "aggregate flags of the match page header")

        assertSpoilerFreeLiveOnly(classes, stock)
        assertResultsHidden(classes, stock)
    }

    /** Every int a list row reads from its Match goes through SpoilerFree.countInLists back into its register. */
    private fun assertCountsPassThrough(r: List<Instruction>, label: String) {
        val reads = r.indices.filter { r[it].opcode == Opcode.IGET && r[it].fieldRef()?.let { f -> f.definingClass == "Lcom/fotmob/models/Match;" && f.type == "I" } == true }
        assertEquals(4, reads.size, "$label: counts read from the Match")
        for (at in reads) {
            val get = r[at] as TwoRegisterInstruction
            assertEquals("countInLists", r[at + 1].methodRef()?.name, "$label: the count read at $at is not passed through")
            assertEquals(listOf(get.registerB, get.registerA), (r[at + 1] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD) }, "$label: arguments of the count at $at")
            assertTrue(r[at + 2].opcode == Opcode.MOVE_RESULT && (r[at + 2] as OneRegisterInstruction).registerA == get.registerA, "$label: the count at $at is not written back")
        }
    }

    /** The tie row's bold winner: the aggregate status and the result word answer null while hidden (the counts are checked with the other rows). */
    private fun assertTieRowInputs(row: Method, classes: List<ClassDef>, stock: List<ClassDef>, label: String) {
        val match = "Lcom/fotmob/models/Match;"
        val r = row.instructions()
        val stockRow = stock.single { it.type == row.definingClass }.methods.single { it.name == row.name && it.parameterTypes.map(CharSequence::toString) == row.parameterTypes.map(CharSequence::toString) }
        val aggregate = modelNames(classes, "spoilerNames").getValue("Match.StatusAggregate")
        fun Instruction.reads(test: (FieldReference) -> Boolean) = opcode == Opcode.IGET_OBJECT && fieldRef()?.let { it.definingClass == match && test(it) } == true
        val status = stockRow.instructions().single { i -> i.reads { it.name == aggregate } } as TwoRegisterInstruction
        assertTrue(r.none { i -> i.reads { it.name == aggregate } }, "$label: the aggregate status is still read")
        val call = r.indices.single { r[it].methodRef()?.name == "aggregateStatusInLists" }
        assertEquals(status.registerB, (r[call] as RegisterRangeInstruction).startRegister, "$label: aggregateStatusInLists gets the match")
        assertEquals(status.registerA, (r[call + 1] as OneRegisterInstruction).registerA, "$label: aggregate status register")
        val word = r.indices.single { at -> r[at].reads { it.type == "Ljava/lang/String;" } }
        val get = r[word] as TwoRegisterInstruction
        assertEquals("resultTextInLists", r[word + 1].methodRef()?.name, "$label: the result word is not passed through")
        assertEquals(listOf(get.registerA, get.registerB), (r[word + 1] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD) }, "$label: arguments of the result word")
        assertEquals(get.registerA, (r[word + 2] as OneRegisterInstruction).registerA, "$label: result word register")
    }

    /**
     * Colour-blind palette (2026-12-13), in its own run. Resources: values/colors.xml gains the five heval_rating_*
     * colours, and in Base.Theme.FotMob.DayNight (day and night) the four rating attributes and textColorRating point
     * at them; nothing else in the theme changes. Compose: the FotMobRatingColors constructor (the (JJJJJ)V <init>
     * of the class whose toString names it) is the stock super call, then `const-wide p1, p3, p5, p7, p9` with the
     * packed new colours, then the stock five iput-wide of the same registers into the same fields.
     */
    private fun assertColourBlindPalette(apk: File, stock: List<ClassDef>, allPatches: Set<app.morphe.patcher.patch.Patch>) {
        val dir = File(workDir, "colour-blind").also { it.mkdirs() }
        val classes = applyPatches(
            apk = apk, workDir = dir, pkg = PKG, version = "246.18986.20261214",
            patchNames = setOf("Colour-blind palette"), allPatches = allPatches,
        )
        fun doc(values: String, name: String) = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
            dir.walkTopDown().singleOrNull { it.name == name && it.parentFile.name == values } ?: error("no decoded $values/$name under $dir"),
        )
        fun theme(values: String): Map<String, String> {
            val styles = doc(values, "styles.xml").getElementsByTagName("style")
            val style = (0 until styles.length).map { styles.item(it) as Element }.single { it.getAttribute("name") == "Base.Theme.FotMob.DayNight" }
            val items = style.getElementsByTagName("item")
            return (0 until items.length).map { items.item(it) as Element }.associate { it.getAttribute("name") to it.textContent.trim() }
        }
        val colourNodes = doc("values", "colors.xml").getElementsByTagName("color")
        val colours = (0 until colourNodes.length).map { colourNodes.item(it) as Element }.associate { it.getAttribute("name") to it.textContent.trim().lowercase() }
        FOTMOB_RATING_COLOURS.forEach { (name, value) -> assertEquals(value, colours[name], "values/colors.xml $name") }
        assertEquals(setOf(ColourBlindScale.WORST, ColourBlindScale.MIDDLE_LOW, ColourBlindScale.MIDDLE_HIGH, ColourBlindScale.BEST, "#ffffffff"),
            FOTMOB_RATING_COLOURS.values.toSet(), "the rating colours come from the shared scale, text white")
        for (values in listOf("values", "values-night")) {
            val items = theme(values)
            FOTMOB_RATING_ATTRIBUTES.forEach { (attribute, change) -> assertEquals("@color/${change.third}", items[attribute], "$values $attribute") }
            if (values == "values") assertEquals("@color/fot_mob_green", items["awaitingResultColor"], "other theme items keep their stock references")
        }

        fun List<ClassDef>.ratingInit(): Method {
            val holder = single { c -> c.methods.any { m -> m.name == "toString" && m.implementation?.instructions?.any { i ->
                i.opcode == Opcode.CONST_STRING && ((i as ReferenceInstruction).reference as StringReference).string == RATING_COLORS_TO_STRING } == true } }
            return holder.methods.single { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == List(5) { "J" } }
        }
        val init = classes.ratingInit()
        val stockInit = stock.ratingInit()
        val code = init.implementation!!.instructions.toList()
        val stockCode = stockInit.implementation!!.instructions.toList()
        val registers = init.implementation!!.registerCount
        assertEquals(stockInit.implementation!!.registerCount, registers, "FotMobRatingColors.<init> register count")
        assertEquals(stockCode.size + 5, code.size, "five instructions are added")
        assertEquals(Opcode.INVOKE_DIRECT, code[0].opcode, "the super call stays first")
        FOTMOB_RATING_COMPOSE.forEachIndexed { i, colour ->
            val literal = code[1 + i]
            val param = registers - 10 + 2 * i
            assertTrue(literal.opcode == Opcode.CONST_WIDE && (literal as OneRegisterInstruction).registerA == param &&
                (literal as WideLiteralInstruction).wideLiteral == ColourBlindScale.composeColor(colour),
                "FotMobRatingColors.<init> argument $i is not set to $colour: $literal")
        }
        stockCode.drop(1).forEachIndexed { i, insn ->
            val patched = code[6 + i]
            assertEquals(insn.opcode, patched.opcode, "stock instruction ${i + 1} after the new colours")
            if (insn is TwoRegisterInstruction) {
                assertEquals(insn.registerA, (patched as TwoRegisterInstruction).registerA, "iput-wide ${i + 1} keeps its stock register")
                assertEquals((insn as ReferenceInstruction).reference.toString(), (patched as ReferenceInstruction).reference.toString(), "iput-wide ${i + 1} keeps its field")
            }
        }
        assertEquals((1..5).map { registers - 12 + 2 * it }, stockCode.filterIsInstance<TwoRegisterInstruction>().map { it.registerA },
            "the stock constructor stores p1, p3, p5, p7, p9")
    }

    /**
     * Accent colours (243): Chelsea and a custom colour, each in its own run. The resource step adds the heval_accent
     * colours and repoints only the brand attributes (the win, live and rating greens keep their stock reference); the
     * bytecode step replaces the two pool loads (#00985f, #61df6e) in the Compose theme holder's static initializer
     * with the computed colours passed through the same Color(long) converter, and leaves the pool itself alone.
     */
    private fun assertAccentColours(apk: File, stock: List<ClassDef>, allPatches: Set<app.morphe.patcher.patch.Patch>) {
        fun run(name: String, options: Map<String, Any?>): Pair<List<ClassDef>, File> {
            val dir = File(workDir, name).also { it.mkdirs() }
            val classes = applyPatches(
                apk = apk, workDir = dir, pkg = PKG, version = "246.18986.20261214",
                patchNames = setOf("Accent colours"), allPatches = allPatches,
                options = mapOf("Accent colours" to options),
            )
            return classes to dir
        }
        fun items(dir: File, values: String, style: String): Map<String, String> {
            val file = dir.walkTopDown().singleOrNull { it.name == "styles.xml" && it.parentFile.name == values }
                ?: error("no decoded $values/styles.xml under $dir")
            val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
            val nodes = doc.getElementsByTagName("style")
            val element = (0 until nodes.length).map { nodes.item(it) as Element }.single { it.getAttribute("name") == style }
            val list = element.getElementsByTagName("item")
            return (0 until list.length).map { list.item(it) as Element }.associate { it.getAttribute("name") to it.textContent.trim() }
        }
        fun colours(dir: File, values: String): Map<String, String> {
            val file = dir.walkTopDown().singleOrNull { it.name == "colors.xml" && it.parentFile.name == values }
                ?: error("no decoded $values/colors.xml under $dir")
            val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
            val nodes = doc.getElementsByTagName("color")
            return (0 until nodes.length).map { nodes.item(it) as Element }.associate { it.getAttribute("name") to it.textContent.trim() }
        }
        fun literals(method: Method) = method.instructions()
            .filterIsInstance<com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction>().map { it.wideLiteral }
        fun ownInstances(cls: ClassDef) = cls.methods.firstOrNull { it.name == "<clinit>" }?.instructions()?.count {
            it.opcode == Opcode.SPUT_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).type == cls.type
        } ?: 0

        val theme = "Base.Theme.FotMob.DayNight"
        val stockPool = stock.single { cls -> cls.methods.any { m -> m.name == "<clinit>" && 0xFF00985FL in literals(m) && 0xFF61DF6EL in literals(m) } }
        val stockHolder = stock.single { cls ->
            ownInstances(cls) == 3 && cls.methods.first { it.name == "<clinit>" }.instructions().any { i ->
                i.opcode == Opcode.SGET_WIDE && ((i as ReferenceInstruction).reference as FieldReference).definingClass == stockPool.type
            }
        }

        for (case in listOf(
            AccentCase("accent-chelsea", mapOf("scheme" to "Chelsea"), 0xFF034694L, 0xFF4B9DFBL, 0xFF0B7AFAL),
            AccentCase("accent-custom", mapOf("scheme" to "Custom colour", "customColour" to "#2E7D32"), 0xFF2C7730L, 0xFF41B046L, 0xFF348D38L),
        )) {
            val name = case.name
            val (classes, dir) = run(name, case.options)
            val day = items(dir, "values", theme)
            val night = items(dir, "values-night", theme)
            // Brand attributes now read the new colours; meaning attributes keep the stock greens.
            assertEquals("@color/heval_accent", day["colorAccent"], "$name day colorAccent")
            assertEquals("@color/heval_accent", day["switchTrackBackgroundColorChecked"], "$name day switch")
            assertEquals("@color/heval_accent_on_dark", day["snackBarButtonTextColor"], "$name day snack bar button")
            assertEquals("@color/heval_accent", night["tabIndicatorColor"], "$name night tabIndicator")
            for ((attribute, stockRef) in mapOf(
                "winIndicatorColor" to "@color/fot_mob_green", "homeStatColor" to "@color/fot_mob_green",
                "liveIndicatorColor" to "@color/fot_mob_green", "ratingGoodColor" to "@color/ufo_green",
                "oddsTextColor" to "@color/fot_mob_green", "substitutionOnColor" to "@color/fot_mob_green",
            )) assertEquals(stockRef, day[attribute], "$name day $attribute stays stock")
            assertEquals("@color/accent_green", night["liveIndicatorColor"], "$name night liveIndicatorColor stays stock")
            assertEquals("@color/ufo_green", night["ratingGoodColor"], "$name night ratingGoodColor stays stock")
            val dayColours = colours(dir, "values")
            val nightColours = colours(dir, "values-night")
            assertEquals("#00985f", dayColours["fot_mob_green"], "$name fot_mob_green itself is not edited")
            assertEquals("#61df6e", dayColours["accent_green"], "$name accent_green itself is not edited")
            val dayHex = "#ff%06x".format((case.dayArgb and 0xFFFFFF).toInt())
            val nightHex = "#ff%06x".format((case.nightArgb and 0xFFFFFF).toInt())
            assertEquals(dayHex, dayColours["heval_accent"], "$name day heval_accent")
            assertEquals(nightHex, nightColours["heval_accent"], "$name night heval_accent")
            assertEquals(nightHex, dayColours["heval_accent_on_dark"], "$name heval_accent_on_dark")
            assertEquals("#ff%06x".format((case.variantArgb and 0xFFFFFF).toInt()), nightColours["heval_accent_variant"], "$name night heval_accent_variant")
            // The stock night distinction survives: selected (accent_green) vs not selected (fot_mob_green) are different colours.
            assertEquals("@color/heval_accent", night["selectedAlternativeColor"], "$name night selected")
            assertEquals("@color/heval_accent_variant", night["notSelectedAlternativeColor"], "$name night not selected")
            assertEquals("@color/heval_accent_variant", night["switchTrackBackgroundColorChecked"], "$name night switch track")
            assertEquals("@color/heval_accent", day["selectedAlternativeColor"], "$name day selected")
            assertEquals("@color/heval_accent_on_dark", day["notSelectedAlternativeColor"], "$name day not selected")

            // Bytecode: the holder builds both computed colours through the converter; the pool is stock.
            val holder = classes.single { it.type == stockHolder.type }
            val insns = holder.methods.first { it.name == "<clinit>" }.instructions()
            // The pool's own Color(long) converter, read from the stock pool <clinit> (the invoke right after the #00985f literal).
            val stockPoolInsns = stockPool.methods.first { it.name == "<clinit>" }.instructions()
            val converter = ((stockPoolInsns[stockPoolInsns.indexOfFirst {
                it is com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction && it.wideLiteral == 0xFF00985FL
            } + 1] as ReferenceInstruction).reference as MethodReference).toString()
            val injected = insns.filter { it.opcode == Opcode.INVOKE_STATIC_RANGE && ((it as ReferenceInstruction).reference as MethodReference).toString() == converter }
            assertEquals(4, injected.size, "$name: day load, night load, dark switch-track variant and day restore all call the pool converter")
            // Day appears twice (the load and the restore after the dark palette's switch-track constructor), variant once.
            assertEquals(2, insns.count { it is com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction && it.wideLiteral == case.dayArgb }, "$name day literal count")
            assertEquals(1, insns.count { it is com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction && it.wideLiteral == case.variantArgb }, "$name variant literal count")
            for (argb in listOf(case.dayArgb, case.nightArgb, case.variantArgb)) {
                val at = insns.indexOfFirst { it is com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction && it.wideLiteral == argb }
                check(at >= 0) { "$name: ${java.lang.Long.toHexString(argb)} not built in ${holder.type}.<clinit>" }
                assertEquals(Opcode.INVOKE_STATIC_RANGE, insns[at + 1].opcode, "$name: converter call after ${java.lang.Long.toHexString(argb)}")
                assertEquals(Opcode.MOVE_RESULT_WIDE, insns[at + 2].opcode, "$name: converter result")
                assertEquals((insns[at] as OneRegisterInstruction).registerA, (insns[at + 2] as OneRegisterInstruction).registerA, "$name: result lands in the loaded register")
            }
            val stockLoads = stockHolder.methods.first { it.name == "<clinit>" }.instructions().count { it.opcode == Opcode.SGET_WIDE }
            assertEquals(stockLoads - 2, insns.count { it.opcode == Opcode.SGET_WIDE }, "$name: exactly the two pool loads are replaced")
            val pool = classes.single { it.type == stockPool.type }.methods.first { it.name == "<clinit>" }
            assertEquals(literals(stockPool.methods.first { it.name == "<clinit>" }), literals(pool), "$name: the colour pool is untouched")
        }
    }

    private data class AccentCase(val name: String, val options: Map<String, Any?>, val dayArgb: Long, val nightArgb: Long, val variantArgb: Long)

    /**
     * Spoiler-free, 243: SpoilerFree's five reflected fields are resolved at patch time and written into
     * FotMobModels.spoilerNames; they must equal what the resolvers find on the stock dex, and the
     * pre-R8 names the 242 extension used must no longer be fields of the model classes.
     */
    private fun assertSpoilerModelNames(classes: List<ClassDef>, stock: List<ClassDef>) {
        val expected = resolveSpoilerFields(modelSource(stock))
        val written = modelNames(classes, "spoilerNames")
        assertEquals(expected.toMap(), written, "FotMobModels.spoilerNames vs the resolvers on the stock dex")
        assertEquals(
            setOf("Match.id", "Match.league", "Match.StatusOfMatch", "Match.StatusAggregate", "League.id", "League.parentId",
                "Match.matchDate", "LeagueTable.id", "LeagueTable.tables", "LeagueTable.table1", "LeagueTable.table2"),
            written.keys, "the fields Spoiler-free resolves",
        )
        val leagueTable = stock.single { it.type == "Lcom/fotmob/models/LeagueTable;" }
        fun ClassDef.fieldType(name: String) = fields.singleOrNull { it.name == name }?.type
        assertEquals("Ljava/util/Date;", stock.single { it.type == T_MATCH }.fieldType(written.getValue("Match.matchDate")), "Match.matchDate")
        assertEquals("I", leagueTable.fieldType(written.getValue("LeagueTable.id")), "LeagueTable.id")
        assertEquals("Ljava/util/List;", leagueTable.fieldType(written.getValue("LeagueTable.tables")), "LeagueTable.tables")
        assertEquals("Lcom/fotmob/models/Table;", leagueTable.fieldType(written.getValue("LeagueTable.table1")), "LeagueTable.table1")
        assertEquals("Lcom/fotmob/models/Table;", leagueTable.fieldType(written.getValue("LeagueTable.table2")), "LeagueTable.table2")
        // LeagueTable.id is the int its toString prints after "', id=".
        val tableToString = leagueTable.methods.single { it.name == "toString" }.instructions()
        assertTrue(tableToString.any { it.opcode == Opcode.IGET && it.fieldRef()?.name == written.getValue("LeagueTable.id") } &&
            tableToString.any { it.stringRef() == "', id=" }, "LeagueTable.id is not the field its toString prints")
        val match = stock.single { it.type == T_MATCH }
        val league = stock.single { it.type == T_LEAGUE }
        fun ClassDef.type(name: String) = fields.singleOrNull { it.name == name }?.type
        assertEquals("Ljava/lang/String;", match.type(written.getValue("Match.id")), "Match.id")
        assertEquals(T_LEAGUE, match.type(written.getValue("Match.league")), "Match.league")
        assertEquals(T_MATCH_STATUS, match.type(written.getValue("Match.StatusOfMatch")), "Match status")
        assertEquals("Lcom/fotmob/models/Match\$AggregateStatus;", match.type(written.getValue("Match.StatusAggregate")), "Match aggregate status")
        assertEquals("I", league.type(written.getValue("League.id")), "League.id")
        assertEquals("I", league.type(written.getValue("League.parentId")), "League.parentId")
        assertTrue(written.getValue("League.id") != written.getValue("League.parentId"), "League id and parent id resolved to one field")
        // The 242 names are gone from the model classes (so a literal-name lookup would have failed).
        assertTrue(match.fields.none { it.name == "StatusOfMatch" || it.name == "league" }, "the stock Match still has its pre-R8 field names")
    }

    /** The register that holds a Match at [insn] (mirrors the patch's matchWitness), or -1. */
    private fun matchWitness(insn: Instruction): Int {
        val match = "Lcom/fotmob/models/Match;"
        insn.methodRef()?.let { ref ->
            val name = insn.opcode.key()
            if (!name.startsWith("INVOKE_")) return -1
            val instance = !name.startsWith("INVOKE_STATIC")
            val registers = when (insn) {
                is FiveRegisterInstruction -> listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG).take(insn.registerCount)
                is RegisterRangeInstruction -> (insn.startRegister until insn.startRegister + insn.registerCount).toList()
                else -> emptyList()
            }
            if (instance && ref.definingClass == match) return registers.firstOrNull() ?: -1
            val at = ref.parameterTypes.indexOfFirst { it == match }
            return if (at >= 0) registers.getOrNull(at + if (instance) 1 else 0) ?: -1 else -1
        }
        if (insn.opcode in setOf(Opcode.IGET, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN) && insn.fieldRef()?.definingClass == match) {
            val get = insn as TwoRegisterInstruction
            return if (get.registerA == get.registerB) -1 else get.registerB
        }
        return -1
    }

    private fun Instruction.registers(): List<Int> = when (this) {
        is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
        is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
        is TwoRegisterInstruction -> listOf(registerA, registerB)
        is OneRegisterInstruction -> listOf(registerA)
        else -> emptyList()
    }

    /**
     * Batch C-II (2026-12-01, 243): the Facts tab builder, the team widget model and the bracket node.
     * Every hook is checked against the stock registers and liveness: the Match register passed is the
     * one the stock builder loaded, the value register is the stock read's own register, and the first
     * instruction after each block is the stock one and still reads that register.
     */
    private fun assertBatchC2(classes: List<ClassDef>, stock: List<ClassDef>) {
        val matchT = "Lcom/fotmob/models/Match;"
        fun methods(all: List<ClassDef>, wanted: (Method) -> Boolean) = all.flatMap { c -> c.methods.filter(wanted) }
        fun Instruction.isFactsLog() = stringRef()?.startsWith("Should show new insight card") == true

        // ---- Facts tab builder
        val factsStock = methods(stock) { m -> m.returnType == "Ljava/lang/Object;" && m.instructions().any { it.isFactsLog() } }.single().instructions()
        val facts = methods(classes) { m -> m.returnType == "Ljava/lang/Object;" && m.instructions().any { it.isFactsLog() } }.single().instructions()
        val log = factsStock.indexOfFirst { it.isFactsLog() }
        val matchRead = (0 until log).last { factsStock[it].opcode == Opcode.IGET_OBJECT && factsStock[it].fieldRef()?.type == matchT }
        val matchReg = (factsStock[matchRead] as OneRegisterInstruction).registerA
        // Six card/list pass-throughs and the betting list (3 each), the "not played yet" override (3), and the
        // "Hide match facts cards" pass-throughs (3 each, asserted in assertFactsCards).
        assertEquals(factsStock.size + 7 * 3 + 3 + FACTS_CARDS.size * 3, facts.size, "facts: added instructions")
        val helperCalls = facts.indices.filter {
            facts[it].opcode == Opcode.INVOKE_STATIC && facts[it].methodRef()?.definingClass == SPOILER_FREE &&
                facts[it].methodRef()?.name in setOf("factsCard", "factsList")
        }
        assertEquals(listOf("factsCard", "factsCard", "factsCard", "factsCard", "factsCard", "factsList", "factsList").sorted(),
            helperCalls.map { facts[it].methodRef()!!.name }.sorted(), "facts: helper calls")
        var betting = 0
        // Pin WHICH fields are hooked: the six the toString labels name, resolved as the patch does.
        val labelSource = modelSource(stock)
        fun dataClass(start: String) = stock.single { c -> c.methods.any { m -> m.name == "toString" && m.instructions().any { it.stringRef()?.startsWith(start) == true } } }
        val expectedFields = listOf(
            toStringField(dataClass("MatchCards(match="), ", officialHighlightsCard=", labelSource),
            toStringField(dataClass("MatchCards(match="), ", storiesCard=", labelSource),
            toStringField(dataClass("MatchCards(match="), ", reviewArticleCard=", labelSource),
            toStringField(dataClass("OddsAdapterItems(matchOdds="), ", oddsItem=", labelSource),
            toStringField(dataClass("OneTimeDownloadCards(matchTvCard="), ", relatedNewsCard=", labelSource),
            toStringField(dataClass("OneTimeDownloadCards(matchTvCard="), ", fotMobRankCard=", labelSource),
        ).map { "${it.definingClass}->${it.name}" }.sorted()
        val hookedFields = helperCalls.mapNotNull { facts[it - 1].takeIf { p -> p.opcode == Opcode.IGET_OBJECT }?.fieldRef() }
            .map { "${it.definingClass}->${it.name}" }.sorted()
        assertEquals(expectedFields, hookedFields, "facts: the hooked fields are the labelled ones")
        for (i in helperCalls) {
            val call = facts[i] as FiveRegisterInstruction
            assertEquals(matchReg, call.registerD, "facts: the helper gets the Match register v$matchReg")
            val value = call.registerC
            assertTrue(facts[i + 1].opcode == Opcode.MOVE_RESULT_OBJECT && (facts[i + 1] as OneRegisterInstruction).registerA == value, "facts: result goes back into v$value")
            assertTrue(facts[i + 2].opcode == Opcode.CHECK_CAST && (facts[i + 2] as OneRegisterInstruction).registerA == value, "facts: cast of v$value")
            val read = facts[i - 1]
            if (read.opcode == Opcode.IGET_OBJECT) {
                assertEquals(value, (read as OneRegisterInstruction).registerA, "facts: the value is the read's register")
                val field = read.fieldRef()!!
                val stockRead = factsStock.indices.single { s -> factsStock[s].opcode == Opcode.IGET_OBJECT && factsStock[s].fieldRef()?.let { it.definingClass == field.definingClass && it.name == field.name } == true }
                // The stock code after the read (an unrelated sget may sit before the null check) follows the block
                // unchanged; "Hide match facts cards" may put its own pass-through of the same card in between.
                val next = if (facts[i + 3].methodRef()?.definingClass == MATCH_FACTS_CARDS) i + 6 else i + 3
                for (k in 1..2) {
                    assertEquals(factsStock[stockRead + k].opcode, facts[next + k - 1].opcode, "facts: stock instruction $k after the read follows the block")
                    assertEquals(factsStock[stockRead + k].registers(), facts[next + k - 1].registers(), "facts: stock consumer $k after the read")
                }
                assertTrue((1..2).any { value in factsStock[stockRead + it].registers() }, "facts: the stock consumer reads v$value")
                assertTrue((matchRead + 1 until stockRead).none { s -> factsStock[s].opcode.setsRegister() && (factsStock[s] as? OneRegisterInstruction)?.registerA == matchReg },
                    "facts: nothing writes the Match register v$matchReg between its read and the read of ${field.name}")
            } else {
                betting++
                assertEquals(Opcode.IF_EQZ, read.opcode, "facts: the betting list goes in after the Match null check")
                assertEquals(matchReg, (read as OneRegisterInstruction).registerA)
                val cast = factsStock.indices.single { s ->
                    factsStock[s].opcode == Opcode.CHECK_CAST && factsStock[s].typeRef() == "Ljava/util/List;" && factsStock[s - 1].opcode == Opcode.IGET_OBJECT &&
                        factsStock[s - 1].fieldRef()?.definingClass == methods(stock) { m -> m.instructions().any { it.isFactsLog() } }.single().definingClass
                }
                assertEquals((factsStock[cast] as OneRegisterInstruction).registerA, value, "facts: the list register is the stock cast's")
                assertEquals(factsStock[matchRead + 2].opcode, facts[i + 3].opcode, "facts: the stock instruction after the null check")
            }
        }
        assertEquals(1, betting, "facts: one betting list hook")
        // The "not played yet" check (246): true stays true, false becomes SpoilerFree.hidesFacts(match). Its stock
        // consumer (if-eqz to the played path) now follows the override.
        val stockCall = factsStock.indices.single { s ->
            factsStock[s].opcode == Opcode.INVOKE_VIRTUAL && factsStock[s].methodRef()?.let { it.definingClass == matchT && it.returnType == "Z" && it.parameterTypes.isEmpty() } == true
        }
        val flag = (factsStock[stockCall + 1] as OneRegisterInstruction).registerA
        assertEquals(matchReg, (factsStock[stockCall] as FiveRegisterInstruction).registerC, "facts: the check is on the Match register")
        val hide = facts.indices.single { facts[it].opcode == Opcode.INVOKE_STATIC_RANGE && facts[it].methodRef()?.name == "hidesFacts" }
        assertEquals(
            listOf(Opcode.MOVE_RESULT, Opcode.IF_NEZ, Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_EQZ),
            facts.subList(hide - 2, hide + 3).map { it.opcode }, "facts: the override and the stock branch to the played path",
        )
        assertEquals(matchReg, (facts[hide] as RegisterRangeInstruction).startRegister, "facts: override Match register")
        for (k in listOf(hide - 2, hide - 1, hide + 1, hide + 2)) assertEquals(flag, (facts[k] as OneRegisterInstruction).registerA, "facts: flag register at $k")
        assertEquals(hide + 2, facts.branchTarget(hide - 1), "facts: a true flag skips the override")
        assertEquals(Opcode.IF_EQZ, factsStock[stockCall + 2].opcode, "facts: the stock branch leaves for the played path on false")
        // What the hooked check means: started -> false, Cancelled -> false, otherwise true.
        val check = stock.single { it.type == matchT }.methods.single { it.name == factsStock[stockCall].methodRef()!!.name && it.returnType == "Z" && it.parameterTypes.isEmpty() }.instructions()
        assertEquals(
            listOf(Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.IF_NEZ, Opcode.IGET_OBJECT, Opcode.SGET_OBJECT, Opcode.IF_EQ, Opcode.CONST_4, Opcode.RETURN, Opcode.CONST_4, Opcode.RETURN),
            check.map { it.opcode }, "facts: the \"not played yet\" check's body",
        )
        assertEquals(listOf(1, 0), listOf(6, 8).map { (check[it] as NarrowLiteralInstruction).narrowLiteral }, "facts: its answers")
        assertEquals(listOf(8, 8), listOf(check.branchTarget(2), check.branchTarget(5)), "facts: started and Cancelled answer false")

        // ---- Team widget: the score strings of the OngoingMatchUiModel constructor call.
        val modelType = stock.single { c -> c.methods.any { m -> m.name == "toString" && m.instructions().any { it.stringRef()?.startsWith("OngoingMatchUiModel(matchId=") == true } } }.type
        fun widgetBuilder(all: List<ClassDef>) = methods(all) { m ->
            m.instructions().any { it.opcode == Opcode.INVOKE_DIRECT_RANGE && it.methodRef()?.let { r -> r.definingClass == modelType && r.name == "<init>" && r.parameterTypes.size == 11 } == true }
        }.single().instructions()
        val widgetStock = widgetBuilder(stock)
        val widget = widgetBuilder(classes)
        assertEquals(widgetStock.size + 4, widget.size, "team widget: two pass-throughs of two instructions")
        val widgetCalls = widget.indices.filter { widget[it].methodRef()?.name == "maskScoreInTeamWidget" }
        assertEquals(2, widgetCalls.size, "team widget: score hooks")
        for (i in widgetCalls) {
            val call = widget[i] as FiveRegisterInstruction
            val get = widget[i - 3]
            assertTrue(get.opcode == Opcode.IGET && get.fieldRef()?.definingClass == matchT && get.fieldRef()?.type == "I", "team widget: the score is a Match int read")
            assertEquals(Opcode.INVOKE_STATIC, widget[i - 2].opcode)
            assertEquals("valueOf", widget[i - 2].methodRef()?.name)
            val score = (widget[i - 1] as OneRegisterInstruction).registerA
            assertEquals(Opcode.MOVE_RESULT_OBJECT, widget[i - 1].opcode)
            assertEquals(score, call.registerC, "team widget: the helper gets the score string v$score")
            assertEquals((get as TwoRegisterInstruction).registerB, call.registerD, "team widget: the helper gets the register the int was read from")
            assertTrue(widget[i + 1].opcode == Opcode.MOVE_RESULT_OBJECT && (widget[i + 1] as OneRegisterInstruction).registerA == score, "team widget: the result goes back into v$score")
            // The constructor still takes that register, set by the same stock read.
            val ctor = widget.single { it.opcode == Opcode.INVOKE_DIRECT_RANGE && it.methodRef()?.let { r -> r.definingClass == modelType && r.parameterTypes.size == 11 } == true }
            assertTrue(score in ctor.registers(), "team widget: the constructor reads v$score")
            val stockGet = widgetStock.indices.single { s -> widgetStock[s].opcode == Opcode.IGET && widgetStock[s].fieldRef() == get.fieldRef() && (widgetStock[s] as TwoRegisterInstruction).registerB == get.registerB && (widgetStock[s + 2] as OneRegisterInstruction).registerA == score }
            assertEquals(Opcode.MOVE_RESULT_OBJECT, widgetStock[stockGet + 2].opcode)
        }

        // ---- League bracket node: both score boxes.
        fun bracket(all: List<ClassDef>) = all.single { it.type == "Lcom/fotmob/android/feature/league/ui/playoffbracket/PlayOffBracketsMatchView;" }.methods.single {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Lcom/fotmob/models/playoff/PlayOffMatchups;", "I", "Z", "Z", "I", "Z")
        }.instructions()
        val bracketStock = bracket(stock)
        val bracketTie = stock.single { it.type == "Lcom/fotmob/android/feature/league/ui/playoffbracket/PlayOffBracketsMatchView;" }.methods.single {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Lcom/fotmob/models/playoff/PlayOffMatchups;", "I", "Z", "Z", "I", "Z")
        }.implementation!!.registerCount - 6
        assertTrue(bracketStock.none { it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == bracketTie }, "bracket: the tie parameter is never overwritten")
        val bracketNow = bracket(classes)
        // Each read of the tie's result or of a leg's counts is a getter call and its result since 2026-12-24.
        val throughGetter = bracketNow.count { it.methodRef()?.name?.startsWith(HIDING_GETTER) == true }
        assertEquals(bracketStock.size + 6 + throughGetter, bracketNow.size, "bracket: two pass-throughs of three instructions and the getters")
        val boxes = bracketNow.indices.filter { bracketNow[it].methodRef()?.name == "maskBracketScore" }
        assertEquals(2, boxes.size, "bracket: score boxes")
        for (i in boxes) {
            val call = bracketNow[i] as FiveRegisterInstruction
            val text = call.registerC
            assertTrue(bracketNow[i - 3].methodRef()?.name == "format" && bracketNow[i - 2].opcode == Opcode.MOVE_RESULT_OBJECT &&
                (bracketNow[i - 2] as OneRegisterInstruction).registerA == text, "bracket: the helper gets the String.format result")
            assertTrue(bracketNow[i + 1].opcode == Opcode.MOVE_RESULT_OBJECT && (bracketNow[i + 1] as OneRegisterInstruction).registerA == text, "bracket: result back into v$text")
            val setText = bracketNow[i + 2]
            assertTrue(setText.methodRef()?.name == "setText" && (setText as FiveRegisterInstruction).registerD == text, "bracket: setText still takes v$text")
            // The tie is copied from the PlayOffMatchups parameter, which the stock node never overwrites, into a
            // register other than the text; the stock code writes that register before it reads it again.
            val copy = bracketNow[i - 1]
            assertEquals(Opcode.MOVE_OBJECT_FROM16, copy.opcode, "bracket: the tie is copied down")
            assertEquals(bracketTie, (copy as TwoRegisterInstruction).registerB, "bracket: the copy reads the tie parameter")
            assertEquals(copy.registerA, call.registerD, "bracket: the helper gets the tie")
            assertTrue(call.registerD != text, "bracket: the copy does not overwrite the score")
            val end = (i + 3 until bracketNow.size).first { bracketNow[it].opcode == Opcode.RETURN_VOID }
            val after = (i + 3 until end).firstOrNull { copy.registerA in bracketNow[it].registers() }
            assertTrue(after == null || bracketNow[after].opcode.setsRegister() && (bracketNow[after] as OneRegisterInstruction).registerA == copy.registerA,
                "bracket: v${copy.registerA} is still used at $after")
        }
    }

    // Spoiler-free 2026-12-14 (245): the event share text and the Compose bracket are gated at entry with
    // the method's own empty result; the team-vs-team row's winner inputs answer null while hidden.
    private fun assertSpoilerFreeChunkA(classes: List<ClassDef>, stock: List<ClassDef>) {
        val match = "Lcom/fotmob/models/Match;"
        fun List<ClassDef>.methodWhere(test: (Method) -> Boolean) = flatMap { it.methods }.single(test)
        // The first instruction of a stock method that names [register] writes it: the register is dead at entry.
        fun assertDeadAtEntry(insns: List<Instruction>, register: Int, label: String) {
            val first = insns.indexOfFirst { register in it.registers() || it.writesRegisterOrPair(register) }
            assertTrue(first >= 0 && insns[first].writesRegisterOrPair(register) && register !in insns[first].registers().drop(1),
                "$label: v$register is read before it is written in the stock method")
        }

        // ---- Event share text (Resources, Match, MatchFactEvent): hidesScoreOnMatchPage(p1) -> "" before the stock body.
        fun isEventShare(m: Method) = AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "Ljava/lang/String;" &&
            m.params() == listOf("Landroid/content/res/Resources;", match, "Lcom/fotmob/models/MatchFactEvent;") &&
            m.instructions().any { it.stringRef() == " #FotMob" }
        val shareStock = stock.methodWhere(::isEventShare)
        val shareNow = classes.methodWhere(::isEventShare)
        val s = shareNow.instructions()
        val sLabel = "event share ${shareNow.definingClass}->${shareNow.name}"
        assertEquals(listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_STRING, Opcode.RETURN_OBJECT),
            s.take(5).map { it.opcode }, "$sLabel: entry gate shape")
        assertEquals("hidesScoreOnMatchPage", s[0].methodRef()?.name, "$sLabel: gate helper")
        assertEquals(SPOILER_FREE, s[0].methodRef()?.definingClass, "$sLabel: gate owner")
        assertEquals(shareNow.implementation!!.registerCount - 2, (s[0] as RegisterRangeInstruction).startRegister, "$sLabel: the helper gets p1 (the Match)")
        val flag = (s[1] as OneRegisterInstruction).registerA
        assertTrue(flag < shareNow.implementation!!.registerCount - 3, "$sLabel: v$flag is a parameter, not a local")
        assertTrue((s[2] as OneRegisterInstruction).registerA == flag && (s[3] as OneRegisterInstruction).registerA == flag &&
            (s[4] as OneRegisterInstruction).registerA == flag, "$sLabel: the gate does not test and return v$flag")
        assertEquals("", s[3].stringRef(), "$sLabel: the hidden result is the method's own empty text")
        assertEquals(5, s.branchTarget(2), "$sLabel: a shown match goes to the stock body")
        // The gate is nine code units, so the writer pads the method's switch payload (246) with a nop to keep it
        // 4-byte aligned: compare the stock body itself, without such padding.
        fun body(code: List<Instruction>) = code.filter { it.opcode != Opcode.NOP }.map { it.opcode to it.registers() }
        assertEquals(body(shareStock.instructions()), body(s.drop(5)), "$sLabel: the stock body follows the five added instructions")
        assertTrue(s.indices.filter { s[it].opcode == Opcode.NOP }.all { s.getOrNull(it + 1) is SwitchPayload }, "$sLabel: a nop that is not payload padding")
        assertDeadAtEntry(shareStock.instructions(), flag, sLabel)

        // ---- Team-vs-team row ("won"/"lost"): the winner inputs answer null while hidden.
        fun isWinnerRow(m: Method) = m.returnType == "V" && m.params() == listOf(match) &&
            m.instructions().let { i -> i.any { it.stringRef() == "won" } && i.any { it.stringRef() == "lost" } }
        val rowStock = stock.methodWhere(::isWinnerRow)
        val rowNow = classes.methodWhere(::isWinnerRow)
        val r = rowNow.instructions()
        val rLabel = "winner row ${rowNow.definingClass}->${rowNow.name}"
        val names = modelNames(classes, "spoilerNames")
        val statusReads = setOf(names.getValue("Match.StatusAggregate"), names.getValue("Match.StatusOfMatch"))
        val stockReads = rowStock.instructions().filter { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.definingClass == match &&
            (it.fieldRef()!!.name in statusReads || it.fieldRef()!!.type == "Ljava/lang/String;") }
        assertEquals(3, stockReads.size, "$rLabel: stock winner reads (aggregate status, status, result word)")
        assertTrue(r.none { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.definingClass == match && it.fieldRef()!!.name in statusReads },
            "$rLabel: a status read is still there")
        for (read in stockReads) {
            val get = read as TwoRegisterInstruction
            val field = read.fieldRef()!!
            if (field.type == "Ljava/lang/String;") {
                // The result word: the stock read stays, then resultTextInLists(word, match) back into the word register.
                val at = r.indexOfFirst { it.opcode == Opcode.IGET_OBJECT && it.fieldRef() == field }
                val call = r[at + 1] as FiveRegisterInstruction
                assertEquals("resultTextInLists", r[at + 1].methodRef()?.name, "$rLabel: result word pass-through")
                assertEquals(get.registerA, call.registerC, "$rLabel: the helper gets the word v${get.registerA}")
                assertEquals(get.registerB, call.registerD, "$rLabel: the helper gets the Match register v${get.registerB}")
                assertTrue(r[at + 2].opcode == Opcode.MOVE_RESULT_OBJECT && (r[at + 2] as OneRegisterInstruction).registerA == get.registerA,
                    "$rLabel: the word result goes back into v${get.registerA}")
            } else {
                val helper = if (field.name == names.getValue("Match.StatusAggregate")) "aggregateStatusInLists" else "matchStatusInLists"
                val at = r.indexOfFirst { it.methodRef()?.name == helper }
                assertTrue(at >= 0, "$rLabel: no $helper")
                assertEquals(get.registerB, (r[at] as RegisterRangeInstruction).startRegister, "$rLabel: $helper gets the stock read's object v${get.registerB}")
                assertTrue(r[at + 1].opcode == Opcode.MOVE_RESULT_OBJECT && (r[at + 1] as OneRegisterInstruction).registerA == get.registerA &&
                    r[at + 2].opcode == Opcode.CHECK_CAST && r[at + 2].typeRef() == field.type, "$rLabel: $helper result into v${get.registerA}, cast to ${field.type}")
            }
        }
        // Two reads replaced by three instructions each (+2 net), one pass-through of two.
        assertEquals(rowStock.instructions().size + 6, r.size, "$rLabel: instruction count")

        // ---- Compose bracket score: hidesBracketScore(tie) -> ScoreDisplayData(null, null, false).
        val data = classes.single { c -> c.methods.any { m -> m.name == "toString" && m.instructions().any { it.stringRef()?.startsWith("ScoreDisplayData(mainScore=") == true } } }.type
        fun isBracketScore(m: Method) = AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == data &&
            m.params() == listOf("Lcom/fotmob/models/playoff/PlayOffMatchups;", match, match, "Z")
        val bStock = stock.methodWhere(::isBracketScore)
        val bNow = classes.methodWhere(::isBracketScore)
        val b = bNow.instructions()
        val bLabel = "compose bracket ${bNow.definingClass}->${bNow.name}"
        assertEquals(listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.NEW_INSTANCE, Opcode.CONST_4, Opcode.INVOKE_DIRECT, Opcode.RETURN_OBJECT),
            b.take(7).map { it.opcode }, "$bLabel: entry gate shape")
        assertEquals("hidesBracketScore", b[0].methodRef()?.name, "$bLabel: gate helper")
        assertEquals(bNow.implementation!!.registerCount - 4, (b[0] as RegisterRangeInstruction).startRegister, "$bLabel: the helper gets p0 (the tie)")
        val result = (b[1] as OneRegisterInstruction).registerA
        val zero = (b[4] as OneRegisterInstruction).registerA
        assertEquals(0, (b[4] as NarrowLiteralInstruction).narrowLiteral, "$bLabel: the empty data uses zero")
        assertEquals(data, b[3].typeRef(), "$bLabel: builds ${data}")
        val ctor = b[5] as FiveRegisterInstruction
        assertEquals(listOf(result, zero, zero, zero), b[5].registers(), "$bLabel: ScoreDisplayData(null, null, false)")
        assertEquals(listOf("Ljava/lang/String;", "Ljava/lang/String;", "Z"), b[5].methodRef()!!.parameterTypes.map(CharSequence::toString), "$bLabel: constructor")
        assertEquals(4, ctor.registerCount)
        assertEquals(7, b.branchTarget(2), "$bLabel: a shown tie goes to the stock body")
        // Beside the gate, every stock read of the tie's result and of a leg's counts (246: five and four) is a getter
        // call of two instructions instead of one. That none is left is checked in assertResultsHidden.
        val throughGetter = b.count { it.methodRef()?.name?.startsWith(HIDING_GETTER) == true }
        val counts = bStock.instructions().count { it.opcode == Opcode.IGET && it.fieldRef()?.definingClass == match }
        val tieReads = bStock.instructions().count { it.opcode.name.startsWith("iget") && it.fieldRef()?.let { f -> f.definingClass == "Lcom/fotmob/models/playoff/PlayOffMatchups;" && f.type in setOf("Z", "Ljava/lang/Integer;") } == true }
        assertEquals(counts + tieReads, throughGetter, "$bLabel: getters for the stock reads")
        assertEquals(bStock.instructions().size + 7 + throughGetter, b.size, "$bLabel: the gate and the getters")
        assertDeadAtEntry(bStock.instructions(), result, bLabel)
        assertDeadAtEntry(bStock.instructions(), zero, bLabel)
        // The stock builder itself returns the same data for a missing tie.
        assertTrue(bStock.instructions().any { it.opcode == Opcode.INVOKE_DIRECT && it.methodRef()?.definingClass == data }, "$bLabel: stock builds $data")
    }

    /**
     * League tables (2026-12-15): every stock read of LeagueTable's sub-table list or extra Table fields
     * outside the model's own methods and the LeagueTable builders is replaced with
     * SpoilerFree.leagueTables|leagueTable1|leagueTable2(receiver) into the stock destination register.
     */
    private fun assertSpoilerFreeTables(classes: List<ClassDef>, stock: List<ClassDef>) {
        val leagueTable = "Lcom/fotmob/models/LeagueTable;"
        val names = modelNames(classes, "spoilerNames")
        val helpers = mapOf(
            names.getValue("LeagueTable.tables") to "leagueTables",
            names.getValue("LeagueTable.table1") to "leagueTable1",
            names.getValue("LeagueTable.table2") to "leagueTable2",
        )
        fun Method.sig() = "$name(${parameterTypes.joinToString("")})$returnType"
        val extension = classes.single { it.type == SPOILER_FREE }
        for (helper in helpers.values) {
            assertTrue(extension.methods.any { it.name == helper && AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") && it.returnType == "Ljava/lang/Object;" },
                "SpoilerFree.$helper(Object)Object is missing")
        }
        val readers = stock.flatMap { c -> c.methods.filter { isLeagueTableReader(c.type, it, helpers) }.map { c.type to it } }
        val bySig = classes.associateBy { it.type }
        var replaced = 0
        for ((type, stockMethod) in readers) {
            val label = "table reader $type->${stockMethod.name}"
            val now = bySig.getValue(type).methods.single { it.sig() == stockMethod.sig() }
            val s = stockMethod.instructions()
            val n = now.instructions()
            val reads = s.filter { it.leagueTableHelper(helpers) != null }
            assertTrue(n.none { it.leagueTableHelper(helpers) != null }, "$label: a table read is still there")
            val calls = n.indices.filter { n[it].methodRef()?.let { r -> r.definingClass == SPOILER_FREE && r.name in helpers.values } == true }
            assertEquals(reads.size, calls.size, "$label: one helper call per stock read")
            reads.zip(calls).forEach { (read, at) ->
                val get = read as TwoRegisterInstruction
                val field = read.fieldRef()!!
                val call = n[at] as RegisterRangeInstruction
                assertEquals(helpers.getValue(field.name), n[at].methodRef()!!.name, "$label: helper for ${field.name}")
                assertEquals(get.registerB, call.startRegister, "$label: the helper gets the stock receiver v${get.registerB}")
                assertEquals(1, call.registerCount, "$label: one argument")
                assertTrue(n[at + 1].opcode == Opcode.MOVE_RESULT_OBJECT && (n[at + 1] as OneRegisterInstruction).registerA == get.registerA,
                    "$label: the result goes into the stock destination v${get.registerA}")
                assertTrue(n[at + 2].opcode == Opcode.CHECK_CAST && (n[at + 2] as OneRegisterInstruction).registerA == get.registerA &&
                    n[at + 2].typeRef() == field.type, "$label: cast to ${field.type}")
            }
            // Exact unless another patch also hooks the method (xh8: Hide Predictor promos).
            val otherHooks = n.count { insn -> insn.methodRef()?.let { it.definingClass.startsWith("Lapp/template/extension/") &&
                !(it.definingClass == SPOILER_FREE && it.name in helpers.values) } == true }
            if (otherHooks == 0) assertEquals(s.size + 2 * reads.size, n.size, "$label: two instructions added per read")
            else assertTrue(n.size >= s.size + 2 * reads.size, "$label: fewer instructions than the table hooks add")
            replaced += reads.size
        }
        // The readers that matter are among them (found by shape, not by name).
        fun covered(what: String, test: (String, Method) -> Boolean) =
            assertTrue(readers.any { (type, m) -> test(type, m) }, "the $what is not hooked")
        covered("league page table builder") { _, m -> m.returnType == "Ljava/util/List;" &&
            m.parameterTypes.firstOrNull()?.toString() == leagueTable && m.parameterTypes.any { it.toString() == T_LEAGUE } }
        covered("match page Table tab") { _, m -> m.parameterTypes.map(CharSequence::toString) ==
            listOf(T_MATCH, "Lcom/fotmob/android/network/model/NetworkResult;", "Lcom/fotmob/android/feature/league/model/LeaguePositionGraph;") }
        covered("LeagueTable team lookup") { type, m -> type == leagueTable && m.returnType == "Lcom/fotmob/models/Table;" &&
            m.parameterTypes.map(CharSequence::toString) == listOf("I") }
        covered("team season stats table") { _, m -> m.instructions().any { it.opcode == Opcode.NEW_INSTANCE && it.typeRef() == "Lcom/fotmob/models/TeamSeasonStats\$Table;" } }
        covered("team rank") { _, m -> m.instructions().any { it.stringRef()?.startsWith("Rank for team (") == true } }
        assertTrue(replaced >= 10, "only $replaced table reads replaced")
        // The code that builds a LeagueTable from another (a copy) keeps its stock reads.
        assertTrue(classes.any { c -> c.methods.any { m -> m.instructions().let { i ->
            i.any { it.opcode == Opcode.NEW_INSTANCE && it.typeRef() == leagueTable } && i.any { it.leagueTableHelper(helpers) != null } } } },
            "the LeagueTable copy lost its stock reads")
    }

    private fun ClassDef.holdsMatchActivity() =
        fields.any { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == MATCH_ACTIVITY_TYPE }

    /** At [index]: a flag override (if-eqz, the SpoilerFree [helper] on the receiver of the call at [index] - 3, xor 1). */
    private fun assertFlagOverride(insns: List<Instruction>, hide: Int, helper: String, label: String) {
        assertEquals(
            listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.XOR_INT_LIT8),
            insns.subList(hide - 2, hide + 3).map { it.opcode }, "$label: flag override at $hide",
        )
        assertEquals(helper, insns[hide].methodRef()?.name, "$label: override helper")
        val receiver = when (val call = insns[hide - 3]) {
            is FiveRegisterInstruction -> call.registerC
            is RegisterRangeInstruction -> call.startRegister
            else -> -1
        }
        assertEquals(receiver, (insns[hide] as RegisterRangeInstruction).startRegister, "$label: the helper gets the match")
        val flag = (insns[hide - 2] as OneRegisterInstruction).registerA
        assertTrue(
            (insns[hide - 1] as OneRegisterInstruction).registerA == flag && (insns[hide + 1] as OneRegisterInstruction).registerA == flag &&
                (insns[hide + 2] as TwoRegisterInstruction).registerA == flag && (insns[hide + 2] as NarrowLiteralInstruction).narrowLiteral == 1,
            "$label: the override does not write !hides back into v$flag",
        )
        assertEquals(hide + 3, insns.branchTarget(hide - 1), "$label: a false flag does not skip the override")
    }

    /**
     * At [move] (a move-result-object vX of [call]): invoke-static {vX, vMatch} SpoilerFree.[helper],
     * move-result-object vX, and optionally check-cast vX back to [castTo]. vMatch is the receiver of
     * the nearest Match call before [call].
     */
    private fun assertPassThrough(insns: List<Instruction>, move: Int, helper: String, label: String, castTo: String? = null) {
        assertEquals(Opcode.MOVE_RESULT_OBJECT, insns[move].opcode, "$label: no result move at $move")
        val value = (insns[move] as OneRegisterInstruction).registerA
        val call = insns[move + 1]
        assertTrue(
            call.opcode == Opcode.INVOKE_STATIC && call.methodRef()?.definingClass == SPOILER_FREE && call.methodRef()?.name == helper,
            "$label: no SpoilerFree.$helper after $move; got ${call.opcode} ${call.methodRef()}",
        )
        val match = (move - 2 downTo 0).first { matchWitness(insns[it]) >= 0 }.let { matchWitness(insns[it]) }
        val args = call as FiveRegisterInstruction
        assertEquals(2, args.registerCount, "$label: helper arguments")
        assertEquals(value, args.registerC, "$label: the helper gets the value")
        assertEquals(match, args.registerD, "$label: the helper gets the match")
        assertTrue(
            insns[move + 2].opcode == Opcode.MOVE_RESULT_OBJECT && (insns[move + 2] as OneRegisterInstruction).registerA == value,
            "$label: the helper result does not go back into v$value",
        )
        if (castTo != null) {
            assertTrue(
                insns[move + 3].opcode == Opcode.CHECK_CAST && insns[move + 3].typeRef() == castTo &&
                    (insns[move + 3] as OneRegisterInstruction).registerA == value,
                "$label: no check-cast v$value, $castTo",
            )
        }
    }

    // Spoiler-free, live only (2026-11-22): the status rule in the extension, the keep-final switch,
    // the live-update texts, the main row's aggregate and bold winner, the share text and the push status.
    private fun assertSpoilerFreeLiveOnly(classes: List<ClassDef>, stock: List<ClassDef>) {
        assertSpoilerModelNames(classes, stock)
        val match = "Lcom/fotmob/models/Match;"
        val rules = classes.singleOrNull { it.type == "Lapp/template/extension/fotmob/SpoilerRules;" }
            ?: error("SpoilerRules is not in the patched dex")
        // The extension's finished set (the names its static initialiser builds the set from) and the
        // patch's FINISHED_STATUSES (checked against the MatchStatus constants) must not drift apart.
        val ruleNames = rules.methods.single { it.name == "<clinit>" }.instructions().mapNotNull { it.stringRef() }
            .filter { s -> s.isNotEmpty() && s.all(Char::isLetter) }.toSet()
        // <clinit> also builds NOT_PLAYED (the match page tabs stay for those), whose names the patch checks exist.
        val notPlayed = setOf("NotStarted", "Postponed", "KickOffDelayed", "Cancelled")
        assertEquals(FINISHED_STATUSES.toSet() + notPlayed, ruleNames, "SpoilerRules.FINISHED + NOT_PLAYED vs the patch's statuses")
        assertTrue("After90Minutes" !in ruleNames, "After90Minutes is the break before extra time, not finished")
        val spoiler = classes.single { it.type == SPOILER_FREE }
        val spoilerStrings = spoiler.methods.flatMap { m -> m.instructions().mapNotNull { it.stringRef() } }
        assertTrue("Match.StatusOfMatch" in spoilerStrings, "SpoilerFree does not read the Match status field")
        assertTrue(SPOILER_FREE_KEEP_FINAL.id in spoilerStrings, "SpoilerFree does not ask the keep-final switch")
        assertEquals(false, SPOILER_FREE_KEEP_FINAL.default, "Keep final scores hidden must be off by default")
        val push = spoiler.methods.single { it.name == "blocksPush" }.instructions()
        assertTrue(push.any { it.stringRef() == "status" }, "blocksPush does not read the push's match status")

        // Live-update notification: the header after the thin-space dash and every "%d %s- %d" format.
        val worker = classes.single { it.type == LIVE_UPDATE_WORKER_TYPE }.methods.single { m ->
            m.instructions().any { it.stringRef() == SCORE_FORMAT }
        }
        val w = worker.instructions()
        val wLabel = "LiveUpdateWorker->${worker.name}"
        val dash = w.indexOfFirst { it.stringRef() == THIN_DASH }
        assertTrue(dash >= 0, "$wLabel: no header text")
        val toString = (dash + 1 until w.size).first { w[it].methodRef()?.let { r -> r.definingClass == "Ljava/lang/StringBuilder;" && r.name == "toString" } == true }
        assertPassThrough(w, toString + 1, "maskLeadingScoreInNotifications", "$wLabel header")
        val formats = w.indices.filter { w[it].methodRef()?.let { r -> r.definingClass == "Ljava/lang/String;" && r.name == "format" } == true }
        // 242: the score and the penalties.
        assertEquals(2, formats.size, "$wLabel: String.format calls")
        formats.forEach { assertPassThrough(w, it + 1, "maskScoreInNotifications", "$wLabel format at $it") }
        assertEquals(2, w.count { it.methodRef()?.name == "maskScoreInNotifications" }, "$wLabel: score masks")

        // The main row: the aggregate text's hasAggregate check and the bold winner names.
        val aggregate = classes.flatMap { it.methods }.filter { m -> m.instructions().any { it.stringRef() == AGGREGATE_FORMAT } }
        assertEquals(1, aggregate.size, "methods with the aggregate format")
        val a = aggregate.single().instructions()
        val aLabel = "${aggregate.single().definingClass}->${aggregate.single().name}"
        val aggregateHides = a.indices.filter { a[it].methodRef()?.let { r -> r.definingClass == SPOILER_FREE && r.name == "hidesScoreInLists" } == true }
        assertEquals(1, aggregateHides.size, "$aLabel: aggregate overrides")
        // 243: R8 inlined Match's getters, so the override follows the binder's one Match boolean read
        // (iget-boolean vFlag, vMatch), laid out as iget-boolean, if-eqz, invoke-static/range, move-result, xor.
        val at = aggregateHides.single()
        assertEquals(
            listOf(Opcode.IGET_BOOLEAN, Opcode.IF_EQZ, Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.XOR_INT_LIT8),
            a.subList(at - 2, at + 3).map { it.opcode }, "$aLabel: aggregate override at $at",
        )
        val flagRead = a[at - 2] as TwoRegisterInstruction
        val hasAggregate = a[at - 2].fieldRef()!!
        assertTrue(hasAggregate.definingClass == match && hasAggregate.type == "Z", "$aLabel: the override does not follow a Match boolean read")
        assertTrue(flagRead.registerA != flagRead.registerB, "$aLabel: the flag read overwrites the Match register")
        assertEquals(flagRead.registerB, (a[at] as RegisterRangeInstruction).startRegister, "$aLabel: hidesScoreInLists gets the match")
        val flag = flagRead.registerA
        assertTrue(
            (a[at - 1] as OneRegisterInstruction).registerA == flag && (a[at + 1] as OneRegisterInstruction).registerA == flag &&
                (a[at + 2] as TwoRegisterInstruction).registerA == flag && (a[at + 2] as NarrowLiteralInstruction).narrowLiteral == 1,
            "$aLabel: the override does not write !hidesScore back into v$flag",
        )
        assertEquals(at + 3, a.branchTarget(at - 1), "$aLabel: a false flag does not skip the override")
        assertEquals(1, a.count { it.opcode == Opcode.IGET_BOOLEAN && it.fieldRef()?.definingClass == match }, "$aLabel: Match boolean reads")

        // The bold winner names: every read of Match's aggregate status and status in the row's (holder)V
        // method became SpoilerFree.<aggregateStatus|matchStatus>InLists(match) + move-result-object +
        // check-cast, in the registers the stock reads used (the read often overwrote its own object).
        val rowClass = classes.single { it.type == aggregate.single().definingClass }
        val bolder = rowClass.methods.single { m -> m.instructions().any { it.methodRef()?.name == "aggregateStatusInLists" } }
        val b = bolder.instructions()
        val bLabel = "${rowClass.type}->${bolder.name}"
        val names = modelNames(classes, "spoilerNames")
        val stockBolder = stock.single { it.type == rowClass.type }.methods.single { it.name == bolder.name && it.parameterTypes.map(CharSequence::toString) == bolder.parameterTypes.map(CharSequence::toString) }
        val stockReads = stockBolder.instructions().filter { i ->
            i.opcode == Opcode.IGET_OBJECT && i.fieldRef()?.let { f ->
                f.definingClass == match && (f.name == names.getValue("Match.StatusAggregate") || f.name == names.getValue("Match.StatusOfMatch"))
            } == true
        }
        // 243: one aggregate status read and one status read (the "won on penalties" test).
        assertEquals(2, stockReads.size, "$bLabel: stock winner reads")
        assertTrue(b.none { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.definingClass == match &&
            (it.fieldRef()!!.name == names.getValue("Match.StatusAggregate") || it.fieldRef()!!.name == names.getValue("Match.StatusOfMatch")) },
            "$bLabel: a winner read is still there")
        val calls = b.indices.filter { b[it].methodRef()?.definingClass == SPOILER_FREE && b[it].methodRef()?.name?.endsWith("StatusInLists") == true }
        assertEquals(stockReads.size, calls.size, "$bLabel: winner replacements")
        for ((read, call) in stockReads.zip(calls)) {
            val get = read as TwoRegisterInstruction
            val readName = read.fieldRef()!!.name
            val expectedHelper = if (readName == names.getValue("Match.StatusAggregate")) "aggregateStatusInLists" else "matchStatusInLists"
            val ref = b[call].methodRef()!!
            assertEquals(expectedHelper, ref.name, "$bLabel: helper at $call")
            assertEquals(Opcode.INVOKE_STATIC_RANGE, b[call].opcode, "$bLabel: call kind at $call")
            assertEquals(get.registerB, (b[call] as RegisterRangeInstruction).startRegister, "$bLabel: the helper gets the stock read's object register")
            assertEquals(1, (b[call] as RegisterRangeInstruction).registerCount, "$bLabel: helper arguments at $call")
            assertTrue(
                b[call + 1].opcode == Opcode.MOVE_RESULT_OBJECT && (b[call + 1] as OneRegisterInstruction).registerA == get.registerA,
                "$bLabel: the helper result does not go into the stock read's value register v${get.registerA}",
            )
            assertTrue(
                b[call + 2].opcode == Opcode.CHECK_CAST && b[call + 2].typeRef() == read.fieldRef()!!.type &&
                    (b[call + 2] as OneRegisterInstruction).registerA == get.registerA,
                "$bLabel: no check-cast v${get.registerA}, ${read.fieldRef()!!.type}",
            )
        }
        assertTrue(spoilerStrings.contains("Match.StatusAggregate"), "SpoilerFree does not read the aggregate status field")

        // The share text: every started check answers to the match page switch.
        val share = classes.flatMap { it.methods }.filter { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "Ljava/lang/String;" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/app/Activity;", match) &&
                m.instructions().any { it.stringRef() == " #FotMob" }
        }
        assertEquals(1, share.size, "share text builders")
        val s = share.single().instructions()
        val sLabel = "${share.single().definingClass}->${share.single().name}"
        val shareHides = s.indices.filter { s[it].methodRef()?.definingClass == SPOILER_FREE }
        assertTrue(shareHides.isNotEmpty(), "$sLabel: no override")
        val startedCalls = s.indices.filter { i ->
            s[i].opcode == Opcode.INVOKE_VIRTUAL && s[i].methodRef()?.let { r ->
                r.definingClass == match && r.returnType == "Z" && r.parameterTypes.isEmpty()
            } == true
        }
        assertEquals(startedCalls.size, shareHides.size, "$sLabel: started checks and overrides")
        for (h in shareHides) {
            assertEquals("hidesScoreOnMatchPage", s[h].methodRef()?.name, "$sLabel: override helper at $h")
            if (s[h + 1].opcode == Opcode.MOVE_RESULT && s[h + 2].opcode == Opcode.INVOKE_VIRTUAL) {
                // 243 hxc.e: the started check's result overwrites the Match register, so the answer is asked
                // first into a dead scratch register: invoke-static/range, move-result scratch, <started check>,
                // move-result flag, if-eqz scratch (skip), const/16 flag 0.
                val scratch = (s[h + 1] as OneRegisterInstruction).registerA
                val matchReg = (s[h] as RegisterRangeInstruction).startRegister
                val call = s[h + 2] as FiveRegisterInstruction
                val flag = (s[h + 3] as OneRegisterInstruction).registerA
                assertEquals(matchReg, call.registerC, "$sLabel: the helper and the started check get the same match")
                assertEquals(flag, matchReg, "$sLabel: this layout is for a result that overwrites the match")
                assertTrue(scratch != matchReg && scratch != flag, "$sLabel: the scratch v$scratch clobbers the match or the flag")
                assertEquals(
                    listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_16),
                    s.subList(h + 3, h + 6).map { it.opcode }, "$sLabel: scratch override at $h",
                )
                assertEquals(scratch, (s[h + 4] as OneRegisterInstruction).registerA, "$sLabel: the skip tests the scratch")
                assertEquals(flag, (s[h + 5] as OneRegisterInstruction).registerA, "$sLabel: the flag is cleared")
                assertEquals(0L, (s[h + 5] as NarrowLiteralInstruction).narrowLiteral.toLong(), "$sLabel: the flag is cleared to false")
                assertEquals(h + 6, s.branchTarget(h + 4), "$sLabel: a false answer does not skip the clear")
            } else {
                assertFlagOverride(s, h, "hidesScoreOnMatchPage", "$sLabel")
            }
        }
    }

    // Use system font, bytecode: both targets found like the patch does (the "my" locale check
    // storing a boolean of its own class; the static (Context, I, String, I)Typeface loader).
    private fun assertSystemFont(classes: List<ClassDef>) {
        val flagInits = classes.flatMap { cls ->
            cls.methods.filter { m ->
                m.name == "<clinit>" && m.instructions().any { it.referencesString("my") } &&
                    m.instructions().any { it.methodRef()?.let { r -> r.definingClass == "Ljava/util/Locale;" && r.name == "getLanguage" } == true } &&
                    m.instructions().any { it.opcode == Opcode.SPUT_BOOLEAN && it.fieldRef()?.definingClass == cls.type }
            }
        }
        assertEquals(1, flagInits.size, "font flag initializers: ${flagInits.map { it.definingClass }}")
        val init = flagInits.single()
        val initLabel = "${init.definingClass}.<clinit> (font flag)"
        val initInsns = init.instructions()
        val myIndex = initInsns.indexOfFirst { it.referencesString("my") }
        val store = (myIndex until initInsns.size).first { i ->
            initInsns[i].opcode == Opcode.SPUT_BOOLEAN && initInsns[i].fieldRef()?.definingClass == init.definingClass
        }
        // The stored flag goes through the feature's (Z)Z value helper (false while on).
        val flagRegister = (initInsns[store] as OneRegisterInstruction).registerA
        val helper = valueHelperCallAt(initInsns, store - 2, flagRegister, initLabel)
        assertEquals(init.definingClass, helper.definingClass, "$initLabel: helper class")
        assertValueHelper(classes, helper, USE_SYSTEM_FONT.id, 0)
        // Both branches of the "my" check must run the helper: no jump may land between it and the store.
        val addresses = initInsns.runningFold(0) { address, insn -> address + insn.codeUnits }
        val targets = initInsns.indices.mapNotNull { i ->
            (initInsns[i] as? OffsetInstruction)?.let { addresses[i] + it.codeOffset }
        }.toSet()
        assertTrue(addresses[store] !in targets && addresses[store - 1] !in targets, "$initLabel: a branch jumps past the helper call")
        assertTrue(addresses[store - 2] in targets, "$initLabel: no branch reaches the helper call")

        val loaders = classes.flatMap { it.methods }.filter { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == TYPEFACE &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "I", "Ljava/lang/String;", "I") &&
                m.instructions().any { insn ->
                    insn.methodRef()?.let { it.definingClass == TYPEFACE && it.name == "create" && it.parameterTypes.firstOrNull()?.toString() == TYPEFACE } == true
                }
        }
        assertEquals(1, loaders.size, "Typeface loaders: ${loaders.map { "${it.definingClass}.${it.name}" }}")
        val loader = loaders.single()
        val loaderLabel = "${loader.definingClass}.${loader.name} (Typeface loader)"
        // While the feature is on: SystemFontPatch.create(p2 family, p3 style) is returned at once.
        val path = assertGatedPath(
            loader, USE_SYSTEM_FONT.id, loaderLabel,
            listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT),
        )
        val call = path[0]
        val callRef = call.methodRef()
        val p2 = loader.implementation!!.registerCount - 4 + 2
        assertTrue(
            callRef?.definingClass == SYSTEM_FONT_EXTENSION && callRef.name == "create" &&
                callRef.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "I") && callRef.returnType == TYPEFACE &&
                (call as RegisterRangeInstruction).startRegister == p2 && call.registerCount == 2,
            "$loaderLabel: the gated path is not SystemFontPatch.create(p2 family, p3 style); got ${call.opcode} $callRef"
        )
        assertEquals(
            (path[1] as OneRegisterInstruction).registerA, (path[2] as OneRegisterInstruction).registerA,
            "$loaderLabel: the created Typeface is not returned"
        )

        // The extension is merged, and no app code calls Typeface.create(String, int) directly any
        // more: AppCompat's fontFamily resolution, Compose and the loader all go through it.
        val extension = classes.singleOrNull { it.type == SYSTEM_FONT_EXTENSION }
        assertTrue(extension != null, "SystemFontPatch extension class is missing")
        assertTrue(
            extension!!.methods.any { it.name == "composeFamily" } && extension.methods.any { it.name == "create" },
            "SystemFontPatch lacks create/composeFamily"
        )
        fun MethodReference.isCreateByName() = definingClass == TYPEFACE && name == "create" &&
            parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "I")
        // The redirect skips the extension package: its fallbacks (create's original call, the
        // device-font lookups in map/weighted) must stay direct framework calls, or every
        // Typeface.create would recurse into itself.
        val extensionCreate = extension.method("create", listOf("Ljava/lang/String;", "I"))
        assertTrue(
            extensionCreate.instructions().any { it.methodRef()?.isCreateByName() == true },
            "SystemFontPatch.create no longer falls back to Typeface.create(String, int) directly"
        )
        val selfCalls = extension.methods.flatMap { m ->
            m.instructions().mapNotNull { it.methodRef() }
                .filter { it.definingClass == SYSTEM_FONT_EXTENSION && it.name == "create" }
                .map { "${m.name} -> ${it.name}" }
        }
        assertTrue(selfCalls.isEmpty(), "SystemFontPatch calls its own create (would recurse): $selfCalls")
        val direct = classes.filter { it.type != SYSTEM_FONT_EXTENSION }.flatMap { cls ->
            cls.methods.filter { m -> m.instructions().any { it.methodRef()?.isCreateByName() == true } }
                .map { "${cls.type}->${it.name}" }
        }
        assertTrue(direct.isEmpty(), "Typeface.create(String, int) still called directly: $direct")
        val redirected = classes.filter { it.type != SYSTEM_FONT_EXTENSION }.sumOf { cls ->
            cls.methods.sumOf { m ->
                m.instructions().count { insn ->
                    insn.methodRef()?.let { it.definingClass == SYSTEM_FONT_EXTENSION && it.name == "create" } == true
                }
            }
        }
        assertTrue(redirected >= 10, "only $redirected calls go through SystemFontPatch.create")

        // Compose's platform typeface factory (found by its library shape) first maps the family.
        val factories = classes.flatMap { it.methods }.filter { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == TYPEFACE && m.parameterTypes.size == 3 &&
                m.parameterTypes[0].toString() == "Ljava/lang/String;" && m.parameterTypes[2].toString() == "I" &&
                m.instructions().any { it.fieldRef()?.let { f -> f.definingClass == TYPEFACE && f.name == "DEFAULT_BOLD" } == true } &&
                m.instructions().any { insn ->
                    insn.methodRef()?.let { it.definingClass == TYPEFACE && it.name == "create" && it.parameterTypes.size == 3 } == true
                }
        }
        assertEquals(1, factories.size, "Compose typeface factories: ${factories.map { "${it.definingClass}.${it.name}" }}")
        val factory = factories.single()
        val factoryInsns = factory.instructions()
        val p0 = factory.implementation!!.registerCount - 3
        val mapCall = factoryInsns[0]
        assertTrue(
            mapCall.methodRef()?.let { it.definingClass == SYSTEM_FONT_EXTENSION && it.name == "composeFamily" } == true &&
                (mapCall as FiveRegisterInstruction).registerCount == 1 && mapCall.registerC == p0 &&
                factoryInsns[1].opcode == Opcode.MOVE_RESULT_OBJECT && (factoryInsns[1] as OneRegisterInstruction).registerA == p0,
            "${factory.definingClass}.${factory.name}: does not start with p0 = SystemFontPatch.composeFamily(p0); got ${factoryInsns.take(2)}"
        )
    }

    /**
     * Spoiler-free item 18 (2026-12-18): MatchActivity.onCreate's "PARAM_HASSCORE" flag goes through
     * SpoilerFree.headerHasScore(flag, extras) right after its move-result, on the stock flag and Bundle
     * registers (the Bundle the "PARAM_MATCHID" getString also reads), and the stock code follows unchanged.
     */
    private fun assertSpoilerFreeHeaderExtras(classes: List<ClassDef>, stock: List<ClassDef>) {
        fun onCreate(all: List<ClassDef>) = all.single { it.type == MATCH_ACTIVITY_TYPE }.methods
            .single { it.name == "onCreate" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;") }
        val label = "MatchActivity.onCreate (Spoiler-free header extras)"
        val before = onCreate(stock).instructions()
        val after = onCreate(classes).instructions()
        val s = before.indexOfFirst { it.referencesString("PARAM_HASSCORE") }
        val p = after.indexOfFirst { it.referencesString("PARAM_HASSCORE") }
        assertTrue(s >= 0 && p >= 0, "$label: no \"PARAM_HASSCORE\" read (stock $s, patched $p)")
        val stockRead = before[s + 1] as FiveRegisterInstruction
        assertEquals("getBoolean", stockRead.methodRef()?.name, "$label: stock flag read")
        val extras = stockRead.registerC
        val flag = (before[s + 2] as OneRegisterInstruction).registerA
        assertEquals(Opcode.MOVE_RESULT, before[s + 2].opcode, "$label: stock flag move")
        // The match id comes from the same Bundle register.
        val id = before.indexOfFirst { it.referencesString("PARAM_MATCHID") }
        assertTrue(id >= 0, "$label: no \"PARAM_MATCHID\" read in stock onCreate")
        assertEquals(extras, (before[id + 1] as FiveRegisterInstruction).registerC, "$label: PARAM_MATCHID is read from another register")

        val read = after[p + 1] as FiveRegisterInstruction
        assertEquals(stockRead.methodRef().toString(), read.methodRef().toString(), "$label: flag read changed")
        assertEquals(listOf(stockRead.registerC, stockRead.registerD, stockRead.registerE),
            listOf(read.registerC, read.registerD, read.registerE), "$label: flag read registers")
        assertTrue(after[p + 2].opcode == Opcode.MOVE_RESULT && (after[p + 2] as OneRegisterInstruction).registerA == flag, "$label: flag move")
        val call = after[p + 3]
        val ref = call.methodRef()
        assertTrue(
            call.opcode == Opcode.INVOKE_STATIC && ref?.definingClass == SPOILER_FREE && ref.name == "headerHasScore" &&
                ref.parameterTypes.map(CharSequence::toString) == listOf("Z", "Landroid/os/Bundle;") && ref.returnType == "Z",
            "$label: no SpoilerFree.headerHasScore(Z, Bundle)Z after the flag read; got ${call.opcode} $ref",
        )
        call as FiveRegisterInstruction
        assertEquals(listOf(flag, extras), listOf(call.registerC, call.registerD), "$label: headerHasScore registers")
        assertTrue(after[p + 4].opcode == Opcode.MOVE_RESULT && (after[p + 4] as OneRegisterInstruction).registerA == flag, "$label: result not back in v$flag")
        assertEquals(before[s + 3].opcode, after[p + 5].opcode, "$label: stock code after the hook")
        assertEquals(before[s + 3].fieldRef().toString(), after[p + 5].fieldRef().toString(), "$label: stock read after the hook")
        assertEquals(before.size + 2, after.size, "$label: only the two hook instructions are added")
        val helper = classes.single { it.type == SPOILER_FREE }.methods.single { it.name == "headerHasScore" }
        assertTrue(helper.instructions().any { it.referencesString("PARAM_MATCHID") }, "$label: headerHasScore no longer reads PARAM_MATCHID")
    }

    /**
     * 24-hour time (2026-12-18): for each framework clock call (is24HourFormat, getTimeFormat, formatDateTime),
     * every stock app method that made it now calls HourFormat's same-named static instead, in the same order,
     * with the same opcode and argument registers; no app call to the framework method is left, and HourFormat
     * itself still calls the framework.
     */
    private fun assertTwentyFourHourTime(classes: List<ClassDef>, stock: List<ClassDef>) {
        fun MethodReference.shape() = "$name(${parameterTypes.joinToString("")})$returnType"
        fun Method.key() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
        fun Instruction.arguments(): List<Int> = when (this) {
            is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
            is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
            else -> emptyList()
        }
        fun List<ClassDef>.app() = filterNot { it.type.startsWith("Lapp/template/extension/") }
        val patched = classes.app().flatMap { it.methods }.associateBy { it.key() }
        val hour = classes.single { it.type == FOTMOB_HOUR_FORMAT }
        for ((owner, shape) in TIME_FORMAT_CALLS) {
            val label = "24-hour time ($owner->$shape)"
            fun Instruction.isFramework() = methodRef()?.let { it.definingClass == owner && it.shape() == shape } == true
            fun Instruction.isHook() = methodRef()?.let { it.definingClass == FOTMOB_HOUR_FORMAT && it.shape() == shape } == true
            val sites = stock.app().flatMap { it.methods }.filter { m -> m.instructions().any { it.isFramework() } }
            assertTrue(sites.isNotEmpty(), "$label: no stock call")
            for (site in sites) {
                val after = patched[site.key()] ?: error("$label: ${site.key()} missing from the patched APK")
                val want = site.instructions().filter { it.isFramework() }.map { it.opcode to it.arguments() }
                val got = after.instructions().filter { it.isHook() }.map { it.opcode to it.arguments() }
                assertEquals(want, got, "$label: ${site.key()} hook calls (opcode, registers)")
            }
            val left = patched.values.filter { m -> m.instructions().any { it.isFramework() } }.map { it.key() }
            assertTrue(left.isEmpty(), "$label: framework calls left in $left")
            assertTrue(
                hour.methods.any { m -> m.instructions().any { it.isFramework() } },
                "$label: HourFormat no longer calls the framework method",
            )
        }
    }

    /**
     * Use custom font (2026-12-18): roboto_flex.ttf holds the font file and the digits font the font file too (no
     * medium file was given); the bold file is a new font resource, and every flex_* family entry of weight 600 or
     * more points at it without variation settings while the lighter ones keep roboto_flex and their stock
     * variation settings. Every stock font resource keeps its id.
     */
    private fun assertCustomFont(stock: File, patched: File, regular: File, bold: File) {
        fun table(apk: File) = ZipFile(apk).use { zip -> zip.getInputStream(zip.getEntry("resources.arsc")).use { TableBlock.load(it) } }
        val stockTable = table(stock)
        val patchedTable = table(patched)
        fun font(table: TableBlock, name: String) = table.getLocalResource("font", name)
        val stockNames = (FOTMOB_FONT_FAMILIES + FOTMOB_FONT_FILE + FOTMOB_NUMBERS_FONT_FILE).map { it.substringAfterLast('/').substringBefore('.') }
        val stockIds = stockNames.associateWith { (font(stockTable, it) ?: error("stock font/$it missing")).resourceId }
        for ((name, id) in stockIds) {
            assertEquals(id, font(patchedTable, name)?.resourceId, "font/$name id")
        }
        val boldPath = "res/font/$FOTMOB_CUSTOM_BOLD_RESOURCE.ttf"
        val added = font(patchedTable, FOTMOB_CUSTOM_BOLD_RESOURCE) ?: error("font/$FOTMOB_CUSTOM_BOLD_RESOURCE was not added")
        assertTrue(added.resourceId !in stockIds.values && added.resourceId ushr 16 == 0x7f09, "font/$FOTMOB_CUSTOM_BOLD_RESOURCE id 0x%08x".format(added.resourceId))
        assertEquals(listOf(boldPath), added.stringValues.asSequence().toList(), "font/$FOTMOB_CUSTOM_BOLD_RESOURCE path")
        assertTrue(font(patchedTable, FOTMOB_CUSTOM_MEDIUM_RESOURCE) == null, "a medium font was added without a medium file")

        val stockVariation = mutableMapOf<String, List<String?>>()
        val attribute = Regex("""(?:android:)?([\w]+)="([^"]*)"""")
        val names = mapOf("r0x01010532" to "font", "r0x01010533" to "fontWeight", "r0x01010570" to "fontVariationSettings")
        fun entries(zip: ZipFile, table: TableBlock, path: String): List<Map<String, String>> {
            val document = ResXmlDocument()
            zip.getInputStream(zip.getEntry(path) ?: error("$path missing")).use { document.readBytes(it) }
            document.setPackageBlock(table.pickOne())
            val xml = document.serializeToXml()
            // Android attributes only (ARSCLib prints them by id without the framework table); app: ones mirror them.
            return Regex("<font\\s[^>]*>").findAll(xml).map { element ->
                attribute.findAll(element.value).mapNotNull { m ->
                    val name = names[m.groupValues[1]] ?: m.groupValues[1].takeIf { it in names.values }
                    name?.let { it to m.groupValues[2] }
                }.toMap()
            }.toList()
        }
        ZipFile(stock).use { zip -> FOTMOB_FONT_FAMILIES.forEach { path -> stockVariation[path] = entries(zip, stockTable, path).map { it["fontVariationSettings"] } } }
        ZipFile(patched).use { zip ->
            fun bytes(path: String) = zip.getInputStream(zip.getEntry(path) ?: error("$path missing")).use { it.readBytes() }
            assertTrue(bytes(FOTMOB_FONT_FILE).contentEquals(regular.readBytes()), "$FOTMOB_FONT_FILE is not the font file")
            assertTrue(bytes(FOTMOB_NUMBERS_FONT_FILE).contentEquals(regular.readBytes()), "$FOTMOB_NUMBERS_FONT_FILE is not the font file")
            assertTrue(bytes(boldPath).contentEquals(bold.readBytes()), "$boldPath is not the bold file")
            var heavy = 0
            for (path in FOTMOB_FONT_FAMILIES) {
                val fonts = entries(zip, patchedTable, path)
                assertEquals(stockVariation.getValue(path).size, fonts.size, "$path entries")
                fonts.forEachIndexed { index, entry ->
                    val weight = entry["fontWeight"]?.toInt() ?: error("$path: no fontWeight in $entry")
                    if (weight >= 600) {
                        heavy++
                        assertEquals("@font/$FOTMOB_CUSTOM_BOLD_RESOURCE", entry["font"], "$path ($weight)")
                        assertTrue(entry["fontVariationSettings"] == null, "$path ($weight): variation settings kept")
                    } else {
                        assertEquals("@font/roboto_flex", entry["font"], "$path ($weight)")
                        assertEquals(stockVariation.getValue(path)[index], entry["fontVariationSettings"], "$path ($weight) variation")
                    }
                }
            }
            // flex_bold, extra_bold, native_ad_title, semi_bold, splash_tagline and flex_regular's bold entry.
            assertEquals(6, heavy, "family entries of weight 600 and more")
        }
    }

    // Use system font, resources: the stock theme and switch styles are untouched (the switch can be
    // off), and the overlay the extension applies holds the system families of the base/Burmese
    // themes plus a switch style whose text appearance uses the system medium family.
    private fun assertSystemFontStyles() {
        fun styles(dir: String): Map<String, Map<String, String>> {
            val file = workDir.walkTopDown().singleOrNull { it.name == "styles.xml" && it.parentFile.name == dir }
                ?: error("no decoded $dir/styles.xml under $workDir")
            val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
            val nodes = doc.getElementsByTagName("style")
            return (0 until nodes.length).map { nodes.item(it) as Element }.associate { style ->
                val items = style.getElementsByTagName("item")
                style.getAttribute("name") to (0 until items.length).map { items.item(it) as Element }
                    .associate { it.getAttribute("name") to it.textContent.trim() }
            }
        }
        val theme = styles("values-v26")["Base.Theme.FotMob.V26"] ?: error("values-v26: Base.Theme.FotMob.V26 not found")
        assertEquals("@font/flex_regular", theme["font_regular"], "Base.Theme.FotMob.V26 font_regular (stock)")
        val base = styles("values")
        val switch = base["TextAppearance.FotMob.Switch"] ?: error("values: TextAppearance.FotMob.Switch not found")
        assertEquals("@font/flex_semi_bold", switch["android:fontFamily"], "TextAppearance.FotMob.Switch android:fontFamily (stock)")

        val expected = mapOf(
            "font_regular" to "sans-serif", "font_medium" to "sans-serif-medium", "font_semi_bold" to "sans-serif-medium",
            "font_extra_bold" to "sans-serif-black", "nativeAdBodyFont" to "sans-serif", "nativeAdTitleFont" to "sans-serif-medium",
            "materialSwitchStyle" to "@style/HevalSystemFontSwitch",
        )
        assertEquals(expected, base["HevalSystemFontOverlay"], "HevalSystemFontOverlay items")
        assertEquals(mapOf("android:textAppearance" to "@style/HevalSystemFontSwitchText"), base["HevalSystemFontSwitch"], "HevalSystemFontSwitch")
        assertEquals(
            mapOf("android:fontFamily" to "sans-serif-medium", "fontFamily" to "sans-serif-medium"),
            base["HevalSystemFontSwitchText"], "HevalSystemFontSwitchText",
        )
    }

    // Hide betting content, Disable rating prompts, Disable FotMob+ promo popup: each target is
    // found like its patch (log prefix, RatingAppMessage constructor call, PlusPromoConfig reader)
    // and must now return its "nothing to show" value at index 0.
    private fun assertBettingRatingAndPromoDisabled(classes: List<ClassDef>) {
        val methods = classes.flatMap { it.methods }
        fun Method.isContinuationShape() =
            returnType == "Ljava/lang/Object;" && parameterTypes.size == 1 &&
                parameterTypes.single().toString().startsWith("L")

        val gates = methods.filter { m -> m.isContinuationShape() && m.instructions().any { it.stringStartsWith(ODDS_GATE_LOG) } }
        assertEquals(1, gates.size, "odds gate candidates: ${gates.map { "${it.definingClass}.${it.name}" }}")
        val gate = gates.single()
        val gatePath = assertGatedPath(
            gate, HIDE_BETTING_CONTENT.id, "${gate.definingClass}.${gate.name} (odds gate)",
            listOf(Opcode.SGET_OBJECT, Opcode.RETURN_OBJECT),
        )
        val falseField = gatePath[0].fieldRef()
        assertTrue(
            falseField?.definingClass == "Ljava/lang/Boolean;" && falseField.name == "FALSE" &&
                (gatePath[0] as OneRegisterInstruction).registerA == (gatePath[1] as OneRegisterInstruction).registerA,
            "${gate.definingClass}.${gate.name} (odds gate): the gated path does not return Boolean.FALSE"
        )

        val producers = methods.filter { m ->
            m.isContinuationShape() && m.instructions().any { insn ->
                val ref = insn.methodRef()
                insn.opcode == Opcode.INVOKE_DIRECT && ref?.definingClass == RATING_APP_MESSAGE && ref.name == "<init>"
            }
        }
        assertEquals(1, producers.size, "RatingAppMessage producers: ${producers.map { "${it.definingClass}.${it.name}" }}")
        assertReturnsNull(producers.single(), "RatingAppMessage producer", DISABLE_RATING_PROMPTS.id)

        // 243 inlined the PlusPromoConfig getter: its two callers read the key through the typed
        // Remote Config reader, and the cast result is nulled before their null check.
        val readers = methods.filter { m -> m.instructions().any { it.referencesString(PLUS_PROMO_KEY) } }
        assertEquals(2, readers.size, "PlusPromoConfig readers: ${readers.map { "${it.definingClass}.${it.name}" }}")
        for (reader in readers) {
            assertNullsConfigObject(reader, PLUS_PROMO_CONFIG, DISABLE_PLUS_PROMO_POPUP.id, "${reader.definingClass}.${reader.name} (PlusPromoConfig read)")
        }
        assertTrue(
            readers.any { m -> m.instructions().any { it.referencesString("trial_popup_experiment_group") } } &&
                readers.any { m -> m.instructions().any { it.referencesString("Promo not enabled in config: %s") } },
            "the two PlusPromoConfig readers are the RevenueCat attribute setter and the eligibility coroutine",
        )
    }

    /**
     * "Hide match facts cards": every card of FACTS_CARDS goes through its MatchFactsCards helper once
     * (`invoke-static/range {vR .. vR}`, `move-result-object vR`, `check-cast vR`), where vR is the
     * register of the stock read (found by the holders' toString labels, as the patch does). A card read
     * once: the read, Spoiler-free's pass-through if it has one, this block, then the stock instruction
     * that followed the read. A card with two sources (insights, referee): the block sits on the stock
     * meeting point after the second read, the stock branch that skips that read now lands on the block,
     * and the stock instruction of the meeting point follows it.
     */
    private fun assertFactsCards(classes: List<ClassDef>, stock: List<ClassDef>) {
        fun Instruction.isFactsLog() = stringRef()?.startsWith("Should show new insight card") == true
        fun builder(all: List<ClassDef>) = all.flatMap { it.methods }.single { m -> m.returnType == "Ljava/lang/Object;" && m.instructions().any { it.isFactsLog() } }
        val factsStock = builder(stock).instructions()
        val facts = builder(classes).instructions()
        val source = modelSource(stock)
        fun holder(start: String) = stock.single { c -> c.methods.any { m -> m.name == "toString" && m.instructions().any { it.stringRef()?.startsWith(start) == true } } }
        fun field(start: String, label: String) = toStringField(holder(start), label, source)
        fun reads(code: List<Instruction>, f: FieldReference) =
            code.indices.filter { code[it].opcode == Opcode.IGET_OBJECT && code[it].fieldRef()?.let { r -> r.definingClass == f.definingClass && r.name == f.name } == true }
        val extension = classes.single { it.type == MATCH_FACTS_CARDS }
        val extensionStrings = extension.methods.flatMap { m -> m.instructions().mapNotNull { it.stringRef() } }

        val calls = facts.indices.filter { facts[it].methodRef()?.definingClass == MATCH_FACTS_CARDS }
        assertEquals(FACTS_CARDS.map { it.helper }.sorted(), calls.map { facts[it].methodRef()!!.name }.sorted(), "facts cards: one helper call per card")
        for (card in FACTS_CARDS) {
            val label = "facts card ${card.key}"
            assertTrue(card.feature.id in extensionStrings, "$label: MatchFactsCards lost \"${card.feature.id}\"")
            assertTrue(extension.methods.any { it.name == card.helper && it.returnType == "Ljava/lang/Object;" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") },
                "$label: no MatchFactsCards.${card.helper}(Object)Object")
            assertTrue(!card.feature.default && card.feature.category == "Match facts", "$label: switch must be off by default, in Match facts")
            val call = calls.single { facts[it].methodRef()!!.name == card.helper }
            val register = (facts[call] as RegisterRangeInstruction).let { assertEquals(1, it.registerCount, "$label: one argument"); it.startRegister }
            val f = field(card.holder, card.label)
            assertEquals(if (card.list) "Ljava/util/List;" else f.type, f.type, "$label: field type")
            assertTrue(facts[call + 1].opcode == Opcode.MOVE_RESULT_OBJECT && (facts[call + 1] as OneRegisterInstruction).registerA == register, "$label: the result goes back into v$register")
            assertTrue(facts[call + 2].opcode == Opcode.CHECK_CAST && (facts[call + 2] as OneRegisterInstruction).registerA == register, "$label: cast of v$register")
            if (card.otherHolder == null) {
                assertEquals(f.type, facts[call + 2].typeRef(), "$label: cast to the field type")
                val stockRead = reads(factsStock, f).single()
                val read = reads(facts, f).single()
                assertEquals((factsStock[stockRead] as OneRegisterInstruction).registerA, register, "$label: the helper gets the stock read's register")
                assertEquals(register, (facts[read] as OneRegisterInstruction).registerA, "$label: patched read register")
                // Between the read and this block only Spoiler-free's own pass-through of the same register.
                var at = read + 1
                while (at < call) {
                    assertTrue(facts[at].methodRef()?.definingClass == SPOILER_FREE && (facts[at] as FiveRegisterInstruction).registerC == register &&
                        (facts[at + 1] as OneRegisterInstruction).registerA == register && facts[at + 2].opcode == Opcode.CHECK_CAST, "$label: unexpected code between the read and the block at $at")
                    at += 3
                }
                assertEquals(call, at, "$label: the block follows the read")
                assertEquals(factsStock[stockRead + 1].opcode, facts[call + 3].opcode, "$label: the stock instruction after the read follows the block")
                assertEquals(factsStock[stockRead + 1].registers(), facts[call + 3].registers(), "$label: stock registers after the block")
            } else {
                val o = field(card.otherHolder!!, card.otherLabel!!)
                // The stock pair: one read of each into the same register; the meeting point follows the second.
                val pair = reads(factsStock, f).flatMap { a -> reads(factsStock, o).map { b -> a to b } }
                    .single { (a, b) -> (factsStock[a] as OneRegisterInstruction).registerA == (factsStock[b] as OneRegisterInstruction).registerA }
                val first = minOf(pair.first, pair.second)
                val second = maxOf(pair.first, pair.second)
                assertEquals((factsStock[first] as OneRegisterInstruction).registerA, register, "$label: the helper gets the stock register")
                val secondField = factsStock[second].fieldRef()!!
                assertTrue(facts[call - 1].opcode == Opcode.IGET_OBJECT && facts[call - 1].fieldRef()?.let { it.definingClass == secondField.definingClass && it.name == secondField.name } == true &&
                    (facts[call - 1] as OneRegisterInstruction).registerA == register, "$label: the block does not follow the second read")
                assertEquals(factsStock[second + 1].opcode, facts[call + 3].opcode, "$label: the stock meeting point follows the block")
                assertEquals(factsStock[second + 1].registers(), facts[call + 3].registers(), "$label: stock registers at the meeting point")
                // The stock skip of the second read (a branch between the reads to the meeting point) now lands on the block.
                val skips = (first + 1 until second).filter { factsStock[it] is OffsetInstruction && factsStock.branchTarget(it) == second + 1 }
                assertEquals(1, skips.size, "$label: stock skips of the second read")
                val skipOp = factsStock[skips.single()]
                val patchedSkip = (0 until call).single { facts[it] is OffsetInstruction && facts[it].opcode == skipOp.opcode && facts[it].registers() == skipOp.registers() && facts.branchTarget(it) in call - 1..call + 3 }
                assertEquals(call, facts.branchTarget(patchedSkip), "$label: the skip of the second read lands on the block")
                // Both sources fit the cast (the one-time referee is the base type of the MatchCards one).
                assertTrue(facts[call + 2].typeRef() in setOf(f.type, o.type), "$label: cast to one of the source types")
            }
        }
    }

    /**
     * "Hide Predictor promos": the one match page reader of "predictor_onboarding" with the coroutine shape
     * nulls the typed config object behind its gate (the click handler, the other reader, is untouched).
     * "Disable FotMob+ promo popup" also forces "fotmobplus_show_expire_sheet" false: the rule table holds
     * it and the resubscribe check reads that key through the hooked Remote Config boolean getter.
     */
    private fun assertPredictorAndResubscribe(classes: List<ClassDef>, stock: List<ClassDef>) {
        val methods = classes.filter { !it.type.startsWith("Lapp/template/extension/") }.flatMap { it.methods }.filter { it.implementation != null }
        val readers = methods.filter { m -> m.instructions().any { it.referencesString("predictor_onboarding") } }
        assertEquals(2, readers.size, "predictor_onboarding readers: ${readers.map { "${it.definingClass}.${it.name}" }}")
        val reader = readers.single { it.returnType == "Ljava/lang/Object;" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") }
        val label = "${reader.definingClass}.${reader.name} (Predictor onboarding read)"
        assertNullsConfigObject(reader, "Lcom/fotmob/models/predictor/PredictorOnboarding;", HIDE_PREDICTOR_PROMOS.id, label)
        val gated = methods.filter { m -> m.instructions().any { it.referencesString(HIDE_PREDICTOR_PROMOS.id) } }
        assertEquals(listOf(reader.definingClass to reader.name), gated.map { it.definingClass to it.name }, "methods carrying the Predictor gate")
        // The stock consumer: null skips the league list check, so the card builder gets false.
        val stockReader = stock.single { it.type == reader.definingClass }.methods.single { it.name == reader.name && it.parameterTypes.map(CharSequence::toString) == reader.parameterTypes.map(CharSequence::toString) }
        val stockInsns = stockReader.instructions()
        val cast = stockInsns.indices.single { stockInsns[it].typeRef() == "Lcom/fotmob/models/predictor/PredictorOnboarding;" }
        assertEquals(Opcode.IF_EQZ, stockInsns[cast + 1].opcode, "$label: stock null check after the cast")
        assertEquals((stockInsns[cast] as OneRegisterInstruction).registerA, (stockInsns[cast + 1] as OneRegisterInstruction).registerA, "$label: stock null check register")

        // The resubscribe sheet rule.
        val key = "fotmobplus_show_expire_sheet"
        val rules = classes.single { it.type == "Lapp/template/extension/fotmob/RemoteConfigRules;" }.methods.flatMap { m -> m.instructions().mapNotNull { it.stringRef() } }
        assertTrue(key in rules && DISABLE_PLUS_PROMO_POPUP.id in rules, "RemoteConfigRules lost the resubscribe sheet rule")
        fun Method.isConfigGetter() = AccessFlags.STATIC.isSet(accessFlags) && returnType == "Z" &&
            parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Z") &&
            instructions().any { it.referencesString("Got exception while trying to get value for key [") }
        val getter = methods.single { it.isConfigGetter() }
        assertTrue(getter.instructions().take(10).any { it.methodRef()?.definingClass == "Lapp/template/extension/fotmob/RemoteConfigOverrides;" }, "the Remote Config boolean getter is not hooked")
        val sheet = methods.single { m -> m.instructions().any { it.referencesString(key) } && m.instructions().any { it.referencesString("Resubscribe message not enabled in remote config") } }
        val sheetInsns = sheet.instructions()
        val keyAt = sheetInsns.indexOfFirst { it.referencesString(key) }
        val keyRegister = (sheetInsns[keyAt] as OneRegisterInstruction).registerA
        val read = sheetInsns[keyAt + 1]
        assertTrue(read.opcode == Opcode.INVOKE_STATIC && read.methodRef()?.let { it.definingClass == getter.definingClass && it.name == getter.name } == true &&
            (read as FiveRegisterInstruction).registerC == keyRegister, "${sheet.definingClass}.${sheet.name}: \"$key\" is not read through the hooked getter")
    }

    /**
     * [method] reads a typed Remote Config object (`invoke-static reader(KSerializer, String)Object`,
     * `move-result-object`, `check-cast [castType]`) and, right after the cast, runs the [featureId]
     * gate whose enabled path sets the cast register to null, then the stock null check.
     */
    private fun assertNullsConfigObject(method: Method, castType: String, featureId: String, label: String) {
        val insns = method.instructions()
        val casts = insns.indices.filter { i ->
            insns[i].opcode == Opcode.CHECK_CAST && insns[i].typeRef() == castType && i >= 2 &&
                insns[i - 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                insns[i - 2].methodRef()?.let { r ->
                    r.returnType == "Ljava/lang/Object;" &&
                        r.parameterTypes.map(CharSequence::toString) == listOf("Lkotlinx/serialization/KSerializer;", "Ljava/lang/String;")
                } == true
        }
        assertEquals(1, casts.size, "$label: typed config reads cast to $castType")
        val cast = casts.single()
        val register = (insns[cast] as OneRegisterInstruction).registerA
        val gate = cast + 1
        assertEquals(gate + 5, assertGate(method, featureId, label, gate), "$label: the gate does not jump to the stock null check")
        val scratch = (insns[gate] as OneRegisterInstruction).registerA
        assertTrue(scratch != register, "$label: the gate scratch register v$scratch is the config register")
        assertTrue(
            (insns[gate + 4].opcode == Opcode.CONST_4 || insns[gate + 4].opcode == Opcode.CONST_16) &&
                (insns[gate + 4] as NarrowLiteralInstruction).narrowLiteral == 0 && (insns[gate + 4] as OneRegisterInstruction).registerA == register,
            "$label: the gated path does not null v$register",
        )
        assertTrue(
            (insns[gate + 5].opcode == Opcode.IF_EQZ || insns[gate + 5].opcode == Opcode.IF_NEZ) &&
                (insns[gate + 5] as OneRegisterInstruction).registerA == register,
            "$label: the stock null check of v$register does not follow",
        )
    }

    /** [method] starts with the [featureId] gate whose path is const/4 0 + return-object. */
    private fun assertReturnsNull(method: Method, what: String, featureId: String) {
        val path = assertGatedPath(method, featureId, "${method.definingClass}.${method.name} ($what)", listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT))
        assertTrue(
            (path[0] as NarrowLiteralInstruction).narrowLiteral == 0 &&
                (path[0] as OneRegisterInstruction).registerA == (path[1] as OneRegisterInstruction).registerA,
            "${method.definingClass}.${method.name} ($what): the gated path does not return null"
        )
    }

    /**
     * The 2026-12-01 batch, every target found by string or shape like its patch: (1) the main tab hook
     * is the first instruction of MainActivity's (Z)V "tab_number" method, (2) the prompt queue observer
     * asks PromptQueue.skips(tag) before the prompt call and answers the "has not taken turn" constant
     * instead, (3) the notification permission prompt starts with its gate and returns that constant,
     * (4) the activity hooks resume callback reaches MainTabs.
     */
    private fun assertTabsAndPrompts(classes: List<ClassDef>, stock: List<ClassDef>) {
        val byType = classes.associateBy { it.type }
        for (type in listOf(MAIN_TABS, PROMPT_QUEUE)) assertTrue(type in byType, "$type is not in the patched dex")
        val methods = classes.filter { !it.type.startsWith("Lapp/template/extension/") }.flatMap { it.methods }.filter { it.implementation != null }
        val stockMethods = stock.flatMap { it.methods }.filter { it.implementation != null }
        fun Method.holds(text: String) = instructions().any { it.referencesString(text) }
        fun Method.paramTypes() = parameterTypes.map(CharSequence::toString)

        // 1. Main tab hooks (243: the tab-from-intent code is inlined in two places). (a) The onNewIntent
        // helper, the only (Intent)V that names "tab_number" and "matches_time": MainTabs.prepareIntent(p0, p1) first.
        fun Method.isNewIntentHelper() = definingClass == MAIN_ACTIVITY && returnType == "V" && paramTypes() == listOf("Landroid/content/Intent;") &&
            holds("tab_number") && holds("matches_time")
        val tabMethod = methods.filter { it.isNewIntentHelper() }.single()
        val stockTab = stockMethods.filter { it.isNewIntentHelper() }.single()
        val tab = tabMethod.instructions()
        val tabLabel = "${tabMethod.definingClass}.${tabMethod.name} (new intent helper)"
        val tabHook = tab[0]
        val firstParam = tabMethod.implementation!!.registerCount - 2
        assertTrue(
            tabHook.opcode == Opcode.INVOKE_STATIC_RANGE && tabHook.methodRef()?.definingClass == MAIN_TABS &&
                tabHook.methodRef()?.name == "prepareIntent" &&
                tabHook.methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf("Landroid/app/Activity;", "Landroid/content/Intent;") &&
                (tabHook as RegisterRangeInstruction).startRegister == firstParam && tabHook.registerCount == 2,
            "$tabLabel: no MainTabs.prepareIntent(p0, p1) first; got ${tabHook.opcode} ${tabHook.methodRef()}"
        )
        assertEquals(stockTab.instructions().map { it.opcode }, tab.drop(1).map { it.opcode }, "$tabLabel: stock code changed")
        // (b) onCreate: MainTabs.prepareOnCreate(p0, p1) right after the one super.onCreate call, before the saved-state branch.
        val create = methods.single { it.definingClass == MAIN_ACTIVITY && it.name == "onCreate" && it.holds("tab_number") }
        val stockCreate = stockMethods.single { it.definingClass == MAIN_ACTIVITY && it.name == "onCreate" && it.holds("tab_number") }
        val c = create.instructions()
        val cLabel = "${create.definingClass}.onCreate (tab hook)"
        val superCall = c.indices.single { c[it].opcode == Opcode.INVOKE_SUPER && c[it].methodRef()?.name == "onCreate" }
        val createHook = c[superCall + 1]
        val createFirst = create.implementation!!.registerCount - 2
        assertTrue(
            createHook.opcode == Opcode.INVOKE_STATIC_RANGE && createHook.methodRef()?.definingClass == MAIN_TABS &&
                createHook.methodRef()?.name == "prepareOnCreate" &&
                (createHook as RegisterRangeInstruction).startRegister == createFirst && createHook.registerCount == 2,
            "$cLabel: no MainTabs.prepareOnCreate(p0, p1) after super.onCreate; got ${createHook.opcode} ${createHook.methodRef()}"
        )
        // Other patches (gates, the update prompt) also insert into onCreate, so the stock code only has to
        // be an unchanged subsequence of the patched code.
        val patchedOps = c.filterIndexed { i, _ -> i != superCall + 1 }.map { it.opcode }
        var at = 0
        for (op in stockCreate.instructions().map { it.opcode }) {
            while (at < patchedOps.size && patchedOps[at] != op) at++
            assertTrue(at < patchedOps.size, "$cLabel: stock code changed (no $op left in order)")
            at++
        }
        // The hook's p1 is the Bundle super.onCreate got (the call's own argument register).
        assertEquals(createFirst + 1, (c[superCall] as FiveRegisterInstruction).registerD, "$cLabel: super.onCreate does not take p1 as its Bundle")
        val resumed = byType.getValue(ACTIVITY_HOOKS).method("onActivityResumed", listOf("Landroid/app/Activity;")).instructions()
        assertTrue(resumed.any { it.methodRef()?.let { r -> r.definingClass == MAIN_TABS && r.name == "onResumed" } == true },
            "ActivityHooks.onActivityResumed does not call MainTabs.onResumed")
        val tabStrings = byType.getValue(MAIN_TABS).methods.flatMap { m -> m.instructions().mapNotNull { it.stringRef() } }
        val tabIds = MAIN_TAB_FEATURES.map { it.id } + START_TAB_FEATURES.map { it.id }
        assertEquals(
            listOf("fotmob.hide_main_tab_news", "fotmob.hide_main_tab_leagues", "fotmob.hide_main_tab_following",
                "fotmob.start_on_following", "fotmob.start_on_leagues", "fotmob.start_on_news"),
            tabIds, "tab switch ids"
        )
        // "Start tab" is one choice whose Following option keeps the earlier "Start on Following" id.
        assertEquals("fotmob.start_on_following", START_ON_FOLLOWING.id, "the Following option keeps its id")
        assertTrue(START_TAB_FEATURES.all { it.choice == "Start tab" && !it.default }, "the start tab options are one choice, off by default")
        for (text in tabIds + listOf("navigation_news", "navigation_leagues", "navigation_favorites", "navigation_matches", "navigation_more",
            "bottomNavigationView", "navigationRailView", "tab_number", "setSelectedItemId")) {
            assertTrue(text in tabStrings, "MainTabs lost \"$text\"")
        }
        // The menu item and view ids it resolves by name exist in the stock resources.
        val table = ZipFile(File(repoRoot(), "apks/fotmob/base.apk")).use { zip -> zip.getInputStream(zip.getEntry("resources.arsc")).use { TableBlock.load(it) } }
        for (name in listOf("navigation_news", "navigation_leagues", "navigation_favorites", "navigation_matches", "navigation_more", "bottomNavigationView", "navigationRailView")) {
            assertTrue(table.getLocalResource("id", name) != null, "id/$name is not in resources.arsc")
        }

        // 2. Prompt queue observer: tag -> PromptQueue.skips -> enum constant, else the stock prompt call.
        fun Method.isObserver() = returnType == "V" && paramTypes() == listOf("Ljava/lang/Object;") && holds("Prompt observed %s")
        val observer = methods.filter { it.isObserver() }.single()
        val stockObserver = stockMethods.filter { it.isObserver() }.single()
        val oLabel = "${observer.definingClass}.${observer.name} (prompt queue observer)"
        val o = observer.instructions()
        val skips = o.indexOfFirst { it.methodRef()?.let { r -> r.definingClass == PROMPT_QUEUE && r.name == "skips" } == true }
        assertTrue(skips >= 2, "$oLabel: no PromptQueue.skips call")
        val tagCall = o[skips - 2]
        val promptCall = o[skips + 5]
        val promptRef = promptCall.methodRef()
        assertTrue(
            promptCall.opcode == Opcode.INVOKE_INTERFACE && promptRef != null && promptRef.parameterTypes.size == 1 &&
                o[skips + 6].opcode == Opcode.MOVE_RESULT_OBJECT,
            "$oLabel: the prompt call does not follow the hook; got ${promptCall.opcode} $promptRef"
        )
        val prompt = (promptCall as FiveRegisterInstruction).registerC
        val host = promptCall.registerD
        // The stock code reuses the prompt's register for the call's result; the skip path writes the same one.
        val result = (o[skips + 6] as OneRegisterInstruction).registerA
        val stockPromptCall = stockObserver.instructions().first { it.opcode == Opcode.INVOKE_INTERFACE && it.methodRef() == promptRef }
        assertEquals((stockPromptCall as FiveRegisterInstruction).registerC, prompt, "$oLabel: the stock prompt call changed its receiver")
        assertEquals(stockPromptCall.registerD, host, "$oLabel: the stock prompt call changed its host argument")
        val scratch = (o[skips - 1] as OneRegisterInstruction).registerA
        assertTrue(scratch != prompt && scratch != host, "$oLabel: the hook's scratch register v$scratch is the prompt (v$prompt) or the host (v$host)")
        assertTrue(scratch < observer.implementation!!.registerCount - observer.parameterTypes.size - 1, "$oLabel: v$scratch is not a local")
        // On the not-skipped path (everything from the hook start to the stock call) no instruction writes the prompt or the host.
        for (index in skips - 2 until skips + 5) {
            val insn = o[index]
            if (index == skips + 3) continue // the skip path's constant, behind the branch
            if (insn is OneRegisterInstruction && insn.opcode.setsRegister()) {
                assertTrue(insn.registerA != prompt && insn.registerA != host, "$oLabel: ${insn.opcode} at the hook writes v${insn.registerA}, the prompt or host")
            }
        }
        val tagRef = tagCall.methodRef()
        assertTrue(
            tagCall.opcode == Opcode.INVOKE_INTERFACE_RANGE && (tagCall as RegisterRangeInstruction).startRegister == prompt &&
                tagCall.registerCount == 1 && tagRef?.definingClass == promptRef!!.definingClass && tagRef.returnType == "Ljava/lang/String;" &&
                tagRef.parameterTypes.isEmpty() && o[skips - 1].opcode == Opcode.MOVE_RESULT_OBJECT,
            "$oLabel: the hook does not read the prompt's tag; got ${tagCall.opcode} $tagRef"
        )
        assertTrue(
            o[skips].opcode == Opcode.INVOKE_STATIC_RANGE && (o[skips] as RegisterRangeInstruction).startRegister == scratch &&
                o[skips + 1].opcode == Opcode.MOVE_RESULT && (o[skips + 1] as OneRegisterInstruction).registerA == scratch &&
                o[skips + 2].opcode == Opcode.IF_EQZ && (o[skips + 2] as OneRegisterInstruction).registerA == scratch &&
                o[skips + 3].opcode == Opcode.SGET_OBJECT && (o[skips + 3] as OneRegisterInstruction).registerA == result &&
                o[skips + 4].opcode == Opcode.GOTO,
            "$oLabel: the hook is not tag -> skips -> if-eqz -> constant -> goto"
        )
        assertEquals(skips + 5, o.branchTarget(skips + 2), "$oLabel: a kept prompt does not reach the stock prompt call")
        assertEquals(skips + 7, o.branchTarget(skips + 4), "$oLabel: a skipped prompt does not skip the stock prompt call")
        // The constant is the enum's HAS_NOT_TAKEN_TURN (found by its kept name in <clinit>).
        val enumType = promptRef!!.returnType
        val constant = o[skips + 3].fieldRef()!!
        val enumClinit = byType.getValue(enumType).method("<clinit>", listOf()).instructions()
        val named = enumClinit.indexOfFirst { it.referencesString("HAS_NOT_TAKEN_TURN") }
        assertTrue(named >= 0, "$enumType lost HAS_NOT_TAKEN_TURN")
        assertEquals(constant.name, enumClinit.drop(named).first { it.opcode == Opcode.SPUT_OBJECT }.fieldRef()!!.name, "$oLabel: not the HAS_NOT_TAKEN_TURN constant")
        assertEquals(
            stockObserver.instructions().map { it.opcode }.filter { it != Opcode.NOP },
            o.filterIndexed { index, _ -> index !in skips - 2..skips + 4 }.map { it.opcode }.filter { it != Opcode.NOP },
            "$oLabel: stock code changed"
        )
        // Every onboarding tag exists as a prompt tag in the stock dex, the excluded ones are still stock.
        val stockStrings = stockMethods.flatMap { m -> m.instructions().mapNotNull { it.stringRef() } }.toSet()
        for (name in listOf("WearOnboardingBottomSheet", "video-onboarding", "onboarding-dialog", "card-offer", "age-gate", "plus-promo-bottom-sheet")) {
            assertTrue(name in stockStrings, "stock FotMob has no prompt tag \"$name\"")
        }
        val queueStrings = byType.getValue(PROMPT_QUEUE).methods.flatMap { m -> m.instructions().mapNotNull { it.stringRef() } }
        val dropped = listOf("WearOnboardingBottomSheet", "video-onboarding", "onboarding-dialog", "card-offer", "pass-map-intro")
        for (name in dropped + HIDE_ONBOARDING_SHEETS.id) {
            assertTrue(name in queueStrings, "PromptQueue lost \"$name\"")
        }
        // Every tagged prompt of the app is either dropped or left alone on purpose: a new one in an update fails here
        // ("pass-map-intro" went unnoticed because only the known tags were looked up).
        val promptType = promptRef!!.definingClass
        val prompts = stock.filter { (promptType in it.interfaces || it.superclass == promptType) && !AccessFlags.ABSTRACT.isSet(it.accessFlags) }
        val tagged = prompts.associateWith { prompt ->
            prompt.methods.singleOrNull { it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" && it.name != "toString" && it.implementation != null }
                ?.instructions()?.firstNotNullOfOrNull { it.stringRef() }
        }
        // One prompt has no tag of its own, so nothing can drop it by tag: the notification permission question (246: d2a).
        assertEquals(1, tagged.values.count { it == null }, "prompts without a tag: ${tagged.filterValues { it == null }.keys.map { it.type }}")
        val tags = tagged.values.filterNotNull().toSet()
        assertEquals((dropped + listOf("age-gate", "plus-promo-bottom-sheet", "resubscribe-bottom-sheet")).toSet(), tags, "FotMob's prompt tags")
        for (name in listOf("age-gate", "plus-promo-bottom-sheet", "resubscribe-bottom-sheet")) {
            assertTrue(name !in queueStrings, "PromptQueue drops \"$name\"")
        }

        // 3. Notification permission prompt: starts with its gate, then the constant and return.
        fun Method.isNotificationPrompt() = !AccessFlags.STATIC.isSet(accessFlags) && parameterTypes.size == 1 && returnType == enumType &&
            instructions().any { it.opcode == Opcode.INVOKE_STATIC && it.methodRef()?.let { r -> r.returnType == "Z" && r.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;") } == true } &&
            instructions().any { it.opcode == Opcode.INVOKE_STATIC && it.methodRef()?.let { r -> r.returnType == "V" && r.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "Landroid/app/Activity;") } == true }
        val notification = methods.filter { it.isNotificationPrompt() }.single()
        val stockNotification = stockMethods.filter { it.isNotificationPrompt() }.single()
        val nLabel = "${notification.definingClass}.${notification.name} (notification permission prompt)"
        val path = assertGatedPath(notification, HIDE_NOTIFICATION_PERMISSION_PROMPT.id, nLabel, listOf(Opcode.SGET_OBJECT, Opcode.RETURN_OBJECT))
        assertEquals(constant, path[0].fieldRef(), "$nLabel: not the HAS_NOT_TAKEN_TURN constant")
        assertEquals(stockNotification.instructions().map { it.opcode }, notification.instructions().drop(6).map { it.opcode }, "$nLabel: stock code changed")
        // The permission check it calls reads POST_NOTIFICATIONS; the user-initiated callers are not hooked.
        val checkRef = stockNotification.instructions().first { it.opcode == Opcode.INVOKE_STATIC && it.methodRef()?.returnType == "Z" }.methodRef()!!
        val check = stockMethods.single { it.definingClass == checkRef.definingClass && it.name == checkRef.name && it.paramTypes() == listOf("Landroid/content/Context;") }
        assertTrue(check.holds("android.permission.POST_NOTIFICATIONS"), "$nLabel: its check does not read POST_NOTIFICATIONS")
        val gated = methods.filter { m -> m.instructions().any { it.referencesString(HIDE_NOTIFICATION_PERMISSION_PROMPT.id) } }
        assertEquals(listOf(notification.definingClass to notification.name), gated.map { it.definingClass to it.name }, "methods carrying the notification prompt gate")
    }

    /**
     * The 2026-11-29 idea batch, every target found by string or shape like its patch:
     * the shared Remote Config getter (the RemoteConfigOverrides hook and Disable ads' show_house_ads
     * check, in either order, then the stock code), update prompts, promo cards, the settings rows hook,
     * the rule table, "Open articles in browser", the remote debug log methods and the second cookie hook.
     */
    private fun assertFotMobIdeas(classes: List<ClassDef>, stock: List<ClassDef>) {
        val byType = classes.associateBy { it.type }
        val rulesType = "Lapp/template/extension/fotmob/RemoteConfigRules;"
        for (type in listOf(FOTMOB_REMOTE_CONFIG_OVERRIDES, rulesType, EXTERNAL_ARTICLES, SETTINGS_ROWS, "Lapp/template/extension/fotmob/ArticleLinks;")) {
            assertTrue(type in byType, "$type is not in the patched dex")
        }
        val methods = classes.filter { !it.type.startsWith("Lapp/template/extension/") }.flatMap { it.methods }.filter { it.implementation != null }
        val stockMethods = stock.flatMap { it.methods }.filter { it.implementation != null }
        fun Method.holds(text: String) = instructions().any { it.referencesString(text) }
        fun Method.paramTypes() = parameterTypes.map(CharSequence::toString)

        // Every key a switch or patch forces exists in the stock dex (a misspelt key would silently do nothing).
        val stockStrings = stockMethods.flatMap { m -> m.instructions().mapNotNull { it.stringRef() } }.toSet()
        for (key in listOf("betting_insight_enabled", "android_enable_live_update_notifications", "show_house_ads", "app_update_android")) {
            assertTrue(key in stockStrings, "stock FotMob has no string \"$key\"")
        }
        val ruleStrings = byType.getValue(rulesType).methods.flatMap { m -> m.instructions().mapNotNull { it.stringRef() } }
        for (text in listOf("betting_insight_enabled", HIDE_BETTING_CONTENT.id, "android_enable_live_update_notifications", DISABLE_LIVE_MATCH_NOTIFICATION.id)) {
            assertTrue(text in ruleStrings, "RemoteConfigRules lost \"$text\"")
        }
        assertTrue("match_insights_enabled" !in ruleStrings && "enable_totw_v4" !in ruleStrings, "RemoteConfigRules forces a key that was meant to stay stock")

        // 1. Remote Config boolean getter: two hook blocks (4 and 6 instructions) in front of the stock code.
        fun Method.isConfigGetter() = isStatic() && returnType == "Z" && paramTypes() == listOf("Ljava/lang/String;", "Z") &&
            holds("Got exception while trying to get value for key [") && holds("]. Returning default value [")
        val getter = methods.filter { it.isConfigGetter() }.single()
        val stockGetter = stockMethods.filter { it.isConfigGetter() }.single()
        val getterLabel = "${getter.definingClass}.${getter.name} (Remote Config getter)"
        val insns = getter.instructions()
        assertEquals(stockGetter.instructions().map { it.opcode }, insns.drop(10).map { it.opcode }, "$getterLabel: stock code changed")
        val keyRegister = getter.implementation!!.registerCount - 2
        val get = insns.indexOfFirst { it.methodRef()?.let { r -> r.definingClass == FOTMOB_REMOTE_CONFIG_OVERRIDES && r.name == "get" } == true }
        assertTrue(get == 0 || get == 6, "$getterLabel: the override block is at $get")
        assertTrue(
            insns[get].opcode == Opcode.INVOKE_STATIC && (insns[get] as FiveRegisterInstruction).registerC == keyRegister &&
                insns[get].methodRef()?.returnType == "I",
            "$getterLabel: no RemoteConfigOverrides.get(p0)I at $get"
        )
        val answer = (insns[get + 1] as OneRegisterInstruction).registerA
        assertTrue(
            insns[get + 1].opcode == Opcode.MOVE_RESULT && insns[get + 2].opcode == Opcode.IF_LTZ &&
                (insns[get + 2] as OneRegisterInstruction).registerA == answer &&
                insns[get + 3].opcode == Opcode.RETURN && (insns[get + 3] as OneRegisterInstruction).registerA == answer,
            "$getterLabel: the override block does not return the forced value"
        )
        assertEquals(get + 4, insns.branchTarget(get + 2), "$getterLabel: a -1 answer does not continue after the override block")
        val house = if (get == 0) 4 else 0
        assertTrue(insns[house].referencesString("show_house_ads"), "$getterLabel: no show_house_ads check at $house")
        val houseRegister = (insns[house] as OneRegisterInstruction).registerA
        val equals = insns[house + 1]
        assertTrue(
            equals.opcode == Opcode.INVOKE_VIRTUAL && equals.methodRef()?.let { it.definingClass == "Ljava/lang/String;" && it.name == "equals" } == true &&
                (equals as FiveRegisterInstruction).registerC == houseRegister && equals.registerD == keyRegister,
            "$getterLabel: the house ads check does not compare the key with String.equals"
        )
        assertTrue(
            insns[house + 2].opcode == Opcode.MOVE_RESULT && insns[house + 3].opcode == Opcode.IF_EQZ &&
                insns[house + 4].opcode == Opcode.CONST_4 && (insns[house + 4] as NarrowLiteralInstruction).narrowLiteral == 0 &&
                insns[house + 5].opcode == Opcode.RETURN,
            "$getterLabel: the house ads check does not answer false"
        )
        assertEquals(house + 6, insns.branchTarget(house + 3), "$getterLabel: other keys do not continue after the house ads check")

        // 2. Disable update prompts: the app_update_android reader answers null while the switch is on.
        // 243 inlined the reader into MainActivity.onCreate: the AppUpdate cast result is nulled before its null check.
        val update = methods.filter { it.holds("app_update_android") }.single()
        assertEquals("onCreate", update.name, "app update config is read in onCreate")
        assertNullsConfigObject(update, "Lcom/fotmob/models/AppUpdate;", DISABLE_UPDATE_PROMPTS.id, "${update.definingClass}.${update.name} (app update config)")

        // 3. Hide promo cards: the CardOffer result is nulled right before its null check.
        val producers = methods.filter { m -> m.instructions().any { it.opcode == Opcode.NEW_INSTANCE && it.typeRef() == CARD_OFFER_APP_MESSAGE } }
        assertEquals(1, producers.size, "CardOffer producers: ${producers.map { "${it.definingClass}.${it.name}" }}")
        val producer = producers.single()
        val pLabel = "${producer.definingClass}.${producer.name} (CardOffer producer)"
        val p = producer.instructions()
        val gate = p.indexOfFirst { it.referencesString(HIDE_PROMO_CARDS.id) }
        assertTrue(gate > 0, "$pLabel: no ${HIDE_PROMO_CARDS.id} gate")
        assertEquals(gate + 5, assertGate(producer, HIDE_PROMO_CARDS.id, pLabel, gate), "$pLabel: the gate does not jump to the stock null check")
        val offerRegister = (p[gate - 1] as OneRegisterInstruction).registerA
        assertTrue(
            p[gate - 1].opcode == Opcode.MOVE_RESULT_OBJECT || (p[gate - 1].opcode == Opcode.IGET_OBJECT && p[gate - 1].fieldRef()?.definingClass == "Lcom/fotmob/android/network/model/NetworkResult;"),
            "$pLabel: the gate does not follow the NetworkResult data read",
        )
        assertTrue(
            (p[gate + 4].opcode == Opcode.CONST_4 || p[gate + 4].opcode == Opcode.CONST_16) &&
                (p[gate + 4] as NarrowLiteralInstruction).narrowLiteral == 0 && (p[gate + 4] as OneRegisterInstruction).registerA == offerRegister &&
                p[gate + 5].opcode == Opcode.IF_EQZ && (p[gate + 5] as OneRegisterInstruction).registerA == offerRegister &&
                p[gate + 6].opcode == Opcode.NEW_INSTANCE && p[gate + 6].typeRef() == CARD_OFFER_APP_MESSAGE,
            "$pLabel: the gated path does not null the CardOffer before the stock null check"
        )
        assertTrue((p[gate] as OneRegisterInstruction).registerA != offerRegister, "$pLabel: the gate scratch register is the CardOffer register")

        // 4. Open articles in browser: the launcher's only startActivity became ExternalArticles.start.
        fun Method.isLauncher() = isStatic() && returnType == "V" && holds("registerWebviewWithGoogleAds") &&
            paramTypes() == listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Z", "Z", "I")
        val launcher = methods.filter { it.isLauncher() }.single()
        val stockLauncher = stockMethods.filter { it.isLauncher() }.single()
        val lLabel = "${launcher.definingClass}.${launcher.name} (article launcher)"
        fun Instruction.isContextStart() = methodRef()?.let { it.definingClass == "Landroid/content/Context;" && it.name == "startActivity" } == true
        val stockStart = stockLauncher.instructions().indexOfFirst { it.isContextStart() }
        val l = launcher.instructions()
        assertEquals(0, l.count { it.isContextStart() }, "$lLabel: Context.startActivity is still called")
        val redirect = l[stockStart]
        assertTrue(
            redirect.opcode == Opcode.INVOKE_STATIC && redirect.methodRef()?.let { it.definingClass == EXTERNAL_ARTICLES && it.name == "start" } == true &&
                (redirect as FiveRegisterInstruction).registerC == (stockLauncher.instructions()[stockStart] as FiveRegisterInstruction).registerC &&
                redirect.registerD == (stockLauncher.instructions()[stockStart] as FiveRegisterInstruction).registerD,
            "$lLabel: startActivity is not ExternalArticles.start on the same registers; got ${redirect.opcode} ${redirect.methodRef()}"
        )
        assertEquals(
            stockLauncher.instructions().mapIndexed { i, insn -> if (i == stockStart) Opcode.INVOKE_STATIC else insn.opcode },
            l.map { it.opcode }, "$lLabel: other code changed"
        )
        assertTrue(l.any { it.opcode == Opcode.CONST_CLASS && it.typeRef() == HTML_WRAPPER_ACTIVITY }, "$lLabel: no HtmlWrapperActivity intent")
        val articleStrings = byType.getValue(EXTERNAL_ARTICLES).methods.flatMap { m -> m.instructions().mapNotNull { it.stringRef() } }
        assertTrue(OPEN_ARTICLES_IN_BROWSER.id in articleStrings && "url" in articleStrings, "ExternalArticles lost its switch id or the url extra")

        // 5. Hide social and advertising rows: the activity hooks resume callback reaches SettingsRows.
        val resumed = byType.getValue(ACTIVITY_HOOKS).method("onActivityResumed", listOf("Landroid/app/Activity;")).instructions()
        assertTrue(resumed.any { it.methodRef()?.let { r -> r.definingClass == SETTINGS_ROWS && r.name == "onResumed" } == true },
            "ActivityHooks.onActivityResumed does not call SettingsRows.onResumed")
        val rowStrings = byType.getValue(SETTINGS_ROWS).methods.flatMap { m -> m.instructions().mapNotNull { it.stringRef() } }
        for (text in listOf("layout_social", "layout_advertise_with_us", HIDE_SETTINGS_ROWS.id)) {
            assertTrue(text in rowStrings, "SettingsRows lost \"$text\"")
        }

        // 6. Disable telemetry: both remote debug log methods return at once.
        val evaluation = methods.filter { it.returnType == "V" && it.holds("Remote debug log evaluation: match=%s, allowedCount=%d, installationId=%s") }.single()
        val flush = methods.filter { it.returnType == "V" && it.parameterTypes.isEmpty() && it.holds("remote_debug_log_flush") }.single()
        for (method in listOf(evaluation, flush)) {
            assertEquals(Opcode.RETURN_VOID, method.instructions().first().opcode, "${method.definingClass}.${method.name} (remote debug log) does not return at once")
        }

        // 7. Hide cookie banners also hooks SimpleHtmlWrapperActivity.onCreate, like HtmlWrapperActivity's.
        val params = listOf("Landroid/os/Bundle;")
        val simple = byType.getValue(SIMPLE_HTML_WRAPPER_ACTIVITY).method("onCreate", params).instructions()
        val stockSimple = stock.single { it.type == SIMPLE_HTML_WRAPPER_ACTIVITY }.method("onCreate", params).instructions()
        fun Instruction.isSetClient() = methodRef()?.let { it.definingClass == "Landroid/webkit/WebView;" && it.name == "setWebViewClient" } == true
        assertEquals(1, simple.count { it.isSetClient() }, "SimpleHtmlWrapperActivity.onCreate: setWebViewClient calls")
        val set = simple.indexOfFirst { it.isSetClient() }
        val webView = (simple[set] as FiveRegisterInstruction).registerC
        val hook = simple[set + 1]
        assertTrue(
            hook.opcode == Opcode.INVOKE_STATIC_RANGE && hook.methodRef()?.definingClass == COOKIE_BANNER_HIDER &&
                hook.methodRef()?.name == "install" && (hook as RegisterRangeInstruction).startRegister == webView && hook.registerCount == 1,
            "SimpleHtmlWrapperActivity.onCreate: no CookieBannerHider.install(v$webView) right after setWebViewClient; got ${hook.opcode} ${hook.methodRef()}"
        )
        assertEquals(1, simple.count { it.methodRef()?.definingClass == COOKIE_BANNER_HIDER }, "SimpleHtmlWrapperActivity.onCreate: CookieBannerHider calls")
        assertEquals(
            stockSimple.map { it.opcode }.filter { it != Opcode.NOP },
            simple.filterIndexed { index, _ -> index != set + 1 }.map { it.opcode }.filter { it != Opcode.NOP },
            "SimpleHtmlWrapperActivity.onCreate: stock code changed",
        )
    }

    // Disable ads: shouldShowAds(), found like the patch by its no-arg boolean shape and the
    // "Ads disabled: user is in sanctioned country" log prefix, returns false.
    private fun assertAdsDisabled(classes: List<ClassDef>) {
        val gates = classes.flatMap { it.methods }.filter { method ->
            method.returnType == "Z" && method.parameterTypes.isEmpty() &&
                method.instructions().any { it.stringStartsWith(SANCTIONED_LOG) }
        }
        assertEquals(1, gates.size, "shouldShowAds candidates: ${gates.map { "${it.definingClass}.${it.name}" }}")
        val gate = gates.single()
        assertForcedBoolean(gate, expected = false, label = "${gate.definingClass}.${gate.name} (shouldShowAds)")

        // The Meta Audience Network and Vungle startup providers answer true at once.
        for (provider in listOf("Lcom/facebook/ads/AudienceNetworkContentProvider;", "Lcom/vungle/ads/VungleProvider;")) {
            val onCreate = classes.single { it.type == provider }.method("onCreate", listOf())
            assertForcedBoolean(onCreate, expected = true, label = "$provider.onCreate")
        }
    }

    private fun assertTelemetryDisabled(classes: List<ClassDef>, stock: List<ClassDef>) {
        // AppsFlyer: the concrete AppsFlyerLib subclass's six sending entry points.
        val appsFlyer = classes.single { it.superclass == APPSFLYER_LIB }
        val appsFlyerMethods = appsFlyer.methods.filter {
            it.name in APPSFLYER_METHODS && it.returnType == "V" && it.implementation != null
        }
        assertEquals(6, appsFlyerMethods.size, "AppsFlyer methods in ${appsFlyer.type}: ${appsFlyerMethods.map { it.name }}")
        assertTrue(appsFlyerMethods.any { it.name == "start" }, "${appsFlyer.type} has no concrete start()")
        for (method in appsFlyerMethods) {
            assertReturnsEarlyVoid(method, label = "${appsFlyer.type}.${method.name}(${method.parameterTypes.joinToString()})")
        }

        // Firebase Analytics: the measurement SDK's logEvent entry point returns early.
        val measurement = classes.single { it.type == GMS_MEASUREMENT }
        assertReturnsEarlyVoid(
            measurement.method("logEvent", listOf("Ljava/lang/String;", "Ljava/lang/String;", "Landroid/os/Bundle;")),
            label = "AppMeasurementSdk.logEvent(String, String, Bundle)",
        )

        // The single "firebase_analytics_collection_deactivated" read (R8-renamed config, found
        // by the string like the patch) is overwritten with Boolean.TRUE after its move-result.
        val readers = classes.flatMap { it.methods }.filter { m -> m.instructions().any { it.referencesString(ANALYTICS_DEACTIVATED_KEY) } }
        assertEquals(1, readers.size, "$ANALYTICS_DEACTIVATED_KEY readers: ${readers.map { "${it.definingClass}.${it.name}" }}")
        val reader = readers.single()
        val readLabel = "${reader.definingClass}.${reader.name} ($ANALYTICS_DEACTIVATED_KEY)"
        val readInsns = reader.instructions()
        val keyIndex = readInsns.indexOfFirst { it.referencesString(ANALYTICS_DEACTIVATED_KEY) }
        val keyRegister = (readInsns[keyIndex] as OneRegisterInstruction).registerA
        val read = readInsns[keyIndex + 1]
        val readRef = read.methodRef()
        assertTrue(
            read is FiveRegisterInstruction && read.registerCount == 2 && read.registerD == keyRegister &&
                readRef?.returnType == "Ljava/lang/Boolean;" &&
                readRef.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;"),
            "$readLabel: the key is not read through a Boolean get(String); got ${read.opcode} $readRef"
        )
        val move = readInsns[keyIndex + 2]
        val forced = readInsns[keyIndex + 3]
        val forcedField = (forced as? ReferenceInstruction)?.reference as? FieldReference
        assertTrue(
            move.opcode == Opcode.MOVE_RESULT_OBJECT && forced.opcode == Opcode.SGET_OBJECT &&
                forcedField?.definingClass == "Ljava/lang/Boolean;" && forcedField.name == "TRUE" &&
                (forced as OneRegisterInstruction).registerA == (move as OneRegisterInstruction).registerA,
            "$readLabel: the read is not overwritten with Boolean.TRUE; got ${readInsns.drop(keyIndex).take(4).map { it.opcode }}"
        )

        // Crashlytics: in the classes holding the collection-enabled key (found like the patch),
        // exactly the synchronized no-arg boolean (the DataCollectionArbiter getter) returns
        // false. Every other no-arg boolean there, such as the static SDK_INT check R8 merged
        // into the other class, keeps its stock code.
        fun List<ClassDef>.crashlyticsClasses() = filter { cls ->
            cls.methods.any { m -> m.instructions().any { it.referencesString(CRASHLYTICS_KEY) } }
        }
        fun Method.isNoArgBoolean() = implementation != null && returnType == "Z" && parameterTypes.isEmpty()
        fun Method.isSynchronized() =
            AccessFlags.DECLARED_SYNCHRONIZED.isSet(accessFlags) || AccessFlags.SYNCHRONIZED.isSet(accessFlags)
        val crashlytics = classes.crashlyticsClasses()
        assertEquals(stock.crashlyticsClasses().map { it.type }.toSet(), crashlytics.map { it.type }.toSet(), "Crashlytics classes")
        val arbiters = crashlytics.flatMap { it.methods }.filter { it.isNoArgBoolean() && it.isSynchronized() }
        assertEquals(1, arbiters.size, "synchronized ()Z Crashlytics getters: ${arbiters.map { "${it.definingClass}.${it.name}" }}")
        val arbiter = arbiters.single()
        assertForcedBoolean(arbiter, expected = false, label = "${arbiter.definingClass}.${arbiter.name} (Crashlytics collection)")

        val stockByType = stock.associateBy { it.type }
        val untouched = crashlytics.flatMap { it.methods }.filter { it.isNoArgBoolean() && !it.isSynchronized() }
        // 242 had a static SDK_INT check merged into the other class; 243 has none, so the untouched
        // ones (if any) are only compared with stock.
        for (method in untouched) {
            val stockMethod = stockByType.getValue(method.definingClass).methods.single { it.name == method.name && it.isNoArgBoolean() }
            assertEquals(
                stockMethod.instructions().map { it.opcode },
                method.instructions().map { it.opcode },
                "${method.definingClass}.${method.name}()Z (not the Crashlytics getter) was changed",
            )
        }

        // Remote Config realtime: in the client holding the stream path, the synchronized (J)V
        // that schedules the connection returns at once; its other methods keep their stock code.
        val realtime = classes.single { cls -> cls.methods.any { m -> m.instructions().any { it.referencesString(RC_REALTIME_PATH) } } }
        val schedulers = realtime.methods.filter {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("J") && it.isSynchronized()
        }
        assertEquals(1, schedulers.size, "synchronized (J)V in ${realtime.type}: ${schedulers.map { it.name }}")
        assertReturnsEarlyVoid(schedulers.single(), label = "${realtime.type}.${schedulers.single().name} (realtime connection)")
        val stockRealtime = stockByType.getValue(realtime.type)
        val schedulerName = schedulers.single().name
        for (method in realtime.methods.filter { it.name != schedulerName && it.implementation != null }) {
            val stockMethod = stockRealtime.methods.single {
                it.name == method.name && it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
            }
            assertEquals(stockMethod.instructions().map { it.opcode }, method.instructions().map { it.opcode }, "${realtime.type}.${method.name} was changed")
        }

        // AppsFlyer init: right after the "enable_appsflyer_sdk" getter's move-result, the result
        // register is set to 0 (FotMob's "disabled in Remote Config" path).
        val afGates = classes.flatMap { it.methods }.filter { m ->
            m.instructions().any { it.referencesString("enable_appsflyer_sdk") } &&
                m.instructions().any { it.methodRef()?.let { r -> r.definingClass == APPSFLYER_LIB && r.name == "init" } == true }
        }
        assertEquals(1, afGates.size, "AppsFlyer init methods: ${afGates.map { "${it.definingClass}.${it.name}" }}")
        val afInsns = afGates.single().instructions()
        val afKey = afInsns.indexOfFirst { it.referencesString("enable_appsflyer_sdk") }
        val afMove = (afKey + 1 until afKey + 4).first { afInsns[it].opcode == Opcode.MOVE_RESULT }
        val afForced = afInsns[afMove + 1]
        assertTrue(
            afForced.opcode in setOf(Opcode.CONST_4, Opcode.CONST_16) && (afForced as NarrowLiteralInstruction).narrowLiteral == 0 &&
                (afForced as OneRegisterInstruction).registerA == (afInsns[afMove] as OneRegisterInstruction).registerA &&
                afInsns[afMove + 2].opcode == Opcode.IF_NEZ,
            "AppsFlyer init flag is not forced to 0 before its check; got ${afInsns.subList(afMove, afMove + 3).map { it.opcode }}"
        )
        // The firebase.test.lab check in FotMobApp.onCreate is untouched (it also gates account sync).
        val app = classes.single { it.type == "Lcom/fotmob/android/FotMobApp;" }.method("onCreate", listOf())
        val appInsns = app.instructions()
        val lab = appInsns.indexOfFirst { it.referencesString("firebase.test.lab") }
        assertTrue(lab > 0 && appInsns[lab + 1].methodRef()?.name == "getString", "FotMobApp firebase.test.lab check changed")

        // EmojiCompatInitializer.create returns Boolean.TRUE at once.
        val emoji = classes.single { it.type == "Landroidx/emoji2/text/EmojiCompatInitializer;" }
            .method("create", listOf("Landroid/content/Context;")).instructions()
        assertTrue(
            emoji[0].opcode == Opcode.SGET_OBJECT && emoji[0].fieldRef()?.let { it.definingClass == "Ljava/lang/Boolean;" && it.name == "TRUE" } == true &&
                emoji[1].opcode == Opcode.RETURN_OBJECT,
            "EmojiCompatInitializer.create does not return Boolean.TRUE at once; got ${emoji.take(2).map { it.opcode }}"
        )
    }

    private fun assertOnboardingAutoSignInSkipped(classes: List<ClassDef>, stock: List<ClassDef>) {
        // Both found like the patch does: the NoCredentialException(CharSequence) constructor by
        // its type string, the onboarding coroutine by its two log prefixes.
        fun noCredentialType(all: List<ClassDef>) = all.single { cls ->
            cls.methods.any { m ->
                m.name == "<init>" && AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                    m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/CharSequence;") &&
                    m.instructions().any { it.referencesString(TYPE_NO_CREDENTIAL) }
            }
        }.type
        fun Method.isOnboardingAutoSignIn() = returnType == "Ljava/lang/Object;" &&
            parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") &&
            instructions().any { it.stringStartsWith(NO_ACCOUNT_LOG) } &&
            instructions().any { it.stringStartsWith(DISMISSED_LOG) }
        val noCredential = noCredentialType(classes)
        assertEquals(noCredentialType(stock), noCredential, "NoCredentialException resolves differently in stock and patched dex")
        val method = classes.flatMap { it.methods }.single { it.isOnboardingAutoSignIn() }
        val label = "${method.definingClass}.${method.name} (onboarding auto sign-in)"
        val insns = method.instructions()

        // The inserted new-instance / invoke-direct <init>(CharSequence) / throw on one register.
        val newInstance = insns.indices.singleOrNull { i ->
            insns[i].opcode == Opcode.NEW_INSTANCE && insns[i].typeRef() == noCredential &&
                insns.getOrNull(i + 2)?.opcode == Opcode.THROW
        } ?: error("$label: no new-instance $noCredential followed by throw")
        val exceptionReg = (insns[newInstance] as OneRegisterInstruction).registerA
        val init = insns[newInstance + 1]
        val initRef = init.methodRef()
        val initRegs = init as FiveRegisterInstruction
        assertTrue(
            init.opcode == Opcode.INVOKE_DIRECT && initRef?.definingClass == noCredential && initRef.name == "<init>" &&
                initRef.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/CharSequence;") &&
                initRegs.registerCount == 2 && initRegs.registerC == exceptionReg,
            "$label: the exception is not built with $noCredential.<init>(CharSequence); got ${init.opcode} $initRef"
        )
        assertEquals(exceptionReg, (insns[newInstance + 2] as OneRegisterInstruction).registerA, "$label: throws another register")

        // Directly after Context.getString(I) + move-result-object, whose result is the message.
        val getString = insns[newInstance - 2]
        val moveResult = insns[newInstance - 1]
        val getStringRef = getString.methodRef()
        assertTrue(
            getString.opcode == Opcode.INVOKE_VIRTUAL && getStringRef?.definingClass == "Landroid/content/Context;" &&
                getStringRef.name == "getString" && getStringRef.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                moveResult.opcode == Opcode.MOVE_RESULT_OBJECT,
            "$label: the throw does not follow Context.getString(I) + move-result-object; got ${getString.opcode} $getStringRef"
        )
        assertEquals((moveResult as OneRegisterInstruction).registerA, initRegs.registerD, "$label: the message is not the getString result")
        assertTrue(exceptionReg != initRegs.registerD, "$label: exception and message share v$exceptionReg")

        // The throw lies inside one try block whose first handler able to catch it is the
        // NoCredentialException one (the Exception and catch-all handlers come after it).
        val addresses = insns.runningFold(0) { address, insn -> address + insn.codeUnits }
        val throwAddress = addresses[newInstance + 2]
        val covering = method.implementation!!.tryBlocks.filter {
            throwAddress >= it.startCodeAddress && throwAddress < it.startCodeAddress + it.codeUnitCount
        }
        assertEquals(1, covering.size, "$label: try blocks covering the throw at 0x${throwAddress.toString(16)}")
        val firstCatching = covering.single().exceptionHandlers.first { handler ->
            handler.exceptionType == null || handler.exceptionType == noCredential ||
                handler.exceptionType == "Ljava/lang/Exception;" || handler.exceptionType == "Ljava/lang/Throwable;"
        }
        assertEquals(noCredential, firstCatching.exceptionType, "$label: the throw is not caught by the NoCredentialException handler first")

        // The patch adds exactly this one NoCredentialException, and every other method that reads
        // the same client id resource (the Sign in with Google buttons in SignInActivity, the
        // predictor and the profile screens) is unchanged.
        fun List<ClassDef>.noCredentialNews() = sumOf { cls ->
            cls.methods.sumOf { m -> m.instructions().count { it.opcode == Opcode.NEW_INSTANCE && it.typeRef() == noCredential } }
        }
        assertEquals(stock.noCredentialNews() + 1, classes.noCredentialNews(), "NoCredentialException new-instance count")

        val idRegister = (getString as FiveRegisterInstruction).registerD
        val clientIdRes = insns.subList(0, newInstance - 2).last { insn ->
            insn is NarrowLiteralInstruction && (insn as? OneRegisterInstruction)?.registerA == idRegister
        }.let { (it as NarrowLiteralInstruction).narrowLiteral }
        fun List<ClassDef>.clientIdReaders() = flatMap { cls -> cls.methods.map { m -> "${cls.type}->${m.name}${m.parameterTypes}" to m } }
            .filter { (_, m) ->
                !m.isOnboardingAutoSignIn() && m.instructions().any { insn ->
                    insn.opcode.name.startsWith("const") && (insn as? NarrowLiteralInstruction)?.narrowLiteral == clientIdRes
                }
            }.toMap()
        val stockReaders = stock.clientIdReaders()
        val patchedReaders = classes.clientIdReaders()
        assertEquals(stockReaders.keys, patchedReaders.keys, "methods reading the client id resource")
        assertTrue(stockReaders.size >= 3, "expected the Sign in with Google call sites to read the client id; found ${stockReaders.keys}")
        for ((key, stockMethod) in stockReaders) {
            assertEquals(
                stockMethod.instructions().map { it.opcode },
                patchedReaders.getValue(key).instructions().map { it.opcode },
                "$key (reads the client id) was changed",
            )
        }
    }

    private fun Instruction.stringStartsWith(prefix: String): Boolean =
        ((this as? ReferenceInstruction)?.reference as? StringReference)?.string?.startsWith(prefix) == true

    /** The unpatched classes, read straight from the APK's dex files. */
    internal fun originalClasses(apk: File): List<ClassDef> = ZipFile(apk).use { zip ->
        zip.entries().toList()
            .filter { Regex("classes\\d*\\.dex").matches(it.name) }
            .flatMap { entry ->
                val bytes = zip.getInputStream(entry).use { it.readBytes() }
                DexBackedDexFile(Opcodes.forApi(36), ByteBuffer.wrap(bytes)).classes.toList()
            }
    }

    /**
     * Default match tab (2026-12-21, 245). The match activity's attach listener is found like the patch does
     * (V, (FragmentManager, Fragment), "Fragment attached: " and "show_lineup"). Stock facts first: its first
     * setCurrentItem(I) runs behind `instance-of <Facts fragment>` (the const-class before the builder's
     * "Facts" key) and a pager null check. Patched: right before that call, the two MatchActivity request
     * flags and the change id read after "show_lineup" jump to the unchanged stock call, then the adapter's
     * tab list (MatchActivity.<adapter>.<List>, as the listener reads it) goes with the stock pager and index
     * registers to MatchTabs.openTab, whose true result skips to the "show_lineup" code. The scratch register
     * is written by the stock code before it is read again. MatchTabs.showPage calls the (I, Z)V method that
     * stock ViewPager2.setCurrentItem(I) delegates to.
     */
    private fun assertDefaultMatchTab(classes: List<ClassDef>, stock: List<ClassDef>) {
        fun listener(all: List<ClassDef>) = all.flatMap { cls -> cls.methods.filter { m ->
            m.returnType == "V" && m.parameterTypes.size == 2 && m.parameterTypes[1].toString() == "Landroidx/fragment/app/Fragment;" &&
                m.instructions().let { insns -> insns.any { it.stringRef() == "Fragment attached: " } && insns.any { it.stringRef() == "show_lineup" } }
        } }.single()
        val stockListener = listener(stock)
        val before = stockListener.instructions()
        val patched = listener(classes)
        assertEquals(stockListener.definingClass to stockListener.name, patched.definingClass to patched.name, "the same attach listener")
        val after = patched.instructions()

        // Stock: the Facts jump and what the hook reads.
        fun isSetCurrentItem(insn: Instruction) = insn.opcode == Opcode.INVOKE_VIRTUAL && insn.methodRef()?.let {
            it.definingClass == VIEW_PAGER2 && it.name == "setCurrentItem" && it.parameterTypes.map(CharSequence::toString) == listOf("I")
        } == true
        val lineup = before.indexOfFirst { it.stringRef() == "show_lineup" }
        val call = (0 until lineup).single { isSetCurrentItem(before[it]) }
        val stockCall = before[call] as FiveRegisterInstruction
        val pagerRead = before[call - 2] as TwoRegisterInstruction
        assertTrue(
            before[call - 2].opcode == Opcode.IGET_OBJECT && before[call - 2].fieldRef()?.let { it.definingClass == FOTMOB_MATCH_ACTIVITY && it.type == VIEW_PAGER2 } == true &&
                pagerRead.registerA == stockCall.registerC && before[call - 1].opcode == Opcode.IF_EQZ,
            "stock: the Facts jump does not read the pager from MatchActivity",
        )
        val activity = pagerRead.registerB
        val builder = stock.flatMap { cls -> cls.methods.filter { m ->
            m.name == "invokeSuspend" && m.instructions().any { it.stringRef() == "Should show odds tab, building url" }
        } }.single().instructions()
        val factsKey = builder.indexOfFirst { it.stringRef() == "Facts" }
        val factsClass = ((builder[(factsKey - 1 downTo 0).first { builder[it].opcode == Opcode.CONST_CLASS }] as ReferenceInstruction).reference as TypeReference).type
        assertEquals(Opcode.INSTANCE_OF, before[call - 4].opcode, "stock: the Facts jump has no instance-of check")
        assertEquals(factsClass, ((before[call - 4] as ReferenceInstruction).reference as TypeReference).type, "stock: the jump is the Facts fragment's")
        val request = before[lineup + 1].fieldRef()!!
        assertTrue(request.definingClass == FOTMOB_MATCH_ACTIVITY && request.type == "Ljava/lang/String;", "stock: \"show_lineup\" is not compared with a MatchActivity String")
        val flags = before.drop(lineup).filter { it.opcode == Opcode.IGET_BOOLEAN && it.fieldRef()?.definingClass == FOTMOB_MATCH_ACTIVITY }
            .map { it.fieldRef()!!.let { f -> "${f.name}:${f.type}" } }.distinct()
        assertEquals(2, flags.size, "stock: MatchActivity request flags after \"show_lineup\": $flags")
        val adapterRead = (0 until call).single { i ->
            before[i].opcode == Opcode.IGET_OBJECT && before[i].fieldRef()?.let { it.definingClass == FOTMOB_MATCH_ACTIVITY && it.type != VIEW_PAGER2 } == true &&
                before.getOrNull(i + 3)?.fieldRef()?.let { it.definingClass == before[i].fieldRef()!!.type && it.type == "Ljava/util/List;" } == true
        }
        val adapter = before[adapterRead].fieldRef()!!
        val tabs = before[adapterRead + 3].fieldRef()!!

        // Patched: the inserted block, then the untouched stock call, then the stock "show_lineup" code.
        val inserted = 11
        assertEquals(before.size + inserted, after.size, "the listener grows by the hook only")
        val scratch = (after[call] as TwoRegisterInstruction).registerA
        assertTrue(scratch <= 15 && scratch !in setOf(activity, stockCall.registerC, stockCall.registerD), "scratch v$scratch clashes with a stock register")
        val expectedOps = listOf(
            Opcode.IGET_BOOLEAN, Opcode.IF_NEZ, Opcode.IGET_BOOLEAN, Opcode.IF_NEZ, Opcode.IGET_OBJECT, Opcode.IF_NEZ,
            Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_NEZ,
        )
        assertEquals(expectedOps, (call until call + inserted).map { after[it].opcode }, "Default match tab hook opcodes")
        val readFlags = listOf(after[call], after[call + 2]).map { it.fieldRef()!!.let { f -> "${f.name}:${f.type}" } }
        assertEquals(flags.toSet(), readFlags.toSet(), "the hook reads both request flags")
        for (at in listOf(call, call + 2, call + 4, call + 6)) {
            val read = after[at] as TwoRegisterInstruction
            assertTrue(read.registerA == scratch && read.registerB == activity, "hook read at $at is not v$scratch <- v$activity")
            assertEquals(FOTMOB_MATCH_ACTIVITY, after[at].fieldRef()!!.definingClass, "hook read at $at is not a MatchActivity field")
        }
        assertEquals("${request.name}:${request.type}", after[call + 4].fieldRef()!!.let { "${it.name}:${it.type}" }, "the hook reads the change id")
        assertEquals("${adapter.name}:${adapter.type}", after[call + 6].fieldRef()!!.let { "${it.name}:${it.type}" }, "the hook reads the adapter")
        val listRead = after[call + 7] as TwoRegisterInstruction
        assertTrue(listRead.registerA == scratch && listRead.registerB == scratch, "the tab list read is not v$scratch <- v$scratch")
        assertEquals("${tabs.definingClass}->${tabs.name}:${tabs.type}", after[call + 7].fieldRef()!!.let { "${it.definingClass}->${it.name}:${it.type}" }, "the hook reads the tab list")
        val open = after[call + 8] as FiveRegisterInstruction
        assertEquals(OPEN_TAB_CALL, open.methodRef()!!.let { "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" }, "openTab call")
        assertEquals(listOf(stockCall.registerC, stockCall.registerD, scratch), listOf(open.registerC, open.registerD, open.registerE), "openTab(pager, stock index, tabs) registers")
        assertEquals(3, open.registerCount, "openTab argument count")
        assertEquals(scratch, (after[call + 9] as OneRegisterInstruction).registerA, "openTab result register")
        for (at in listOf(call + 1, call + 3, call + 5, call + 10)) {
            assertEquals(scratch, (after[at] as OneRegisterInstruction).registerA, "if-nez at $at tests v$scratch")
        }
        for (at in listOf(call + 1, call + 3, call + 5)) assertEquals(call + inserted, after.branchTarget(at), "request check at $at goes to the stock call")
        assertEquals(call + inserted + 1, after.branchTarget(call + 10), "a handled open skips the stock call")
        val keptCall = after[call + inserted] as FiveRegisterInstruction
        assertTrue(isSetCurrentItem(after[call + inserted]) && keptCall.registerC == stockCall.registerC && keptCall.registerD == stockCall.registerD,
            "the stock setCurrentItem(v${stockCall.registerC}, v${stockCall.registerD}) is not kept after the hook")
        assertEquals("show_lineup", after[call + inserted + 1].stringRef(), "the handled-open target is the \"show_lineup\" code")
        // The scratch register is dead at the hook: after the stock call (no jump goes back before it), either
        // no stock instruction names it, or straight-line stock code writes it before anything reads it.
        fun names(insn: Instruction, register: Int) = when (insn) {
            is FiveRegisterInstruction -> listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG).take(insn.registerCount).contains(register)
            is RegisterRangeInstruction -> register in insn.startRegister until insn.startRegister + insn.registerCount
            is TwoRegisterInstruction -> insn.registerA == register || insn.registerB == register
            is OneRegisterInstruction -> insn.registerA == register
            else -> false
        }
        assertTrue((call + 1 until before.size).none { i -> before[i] is OffsetInstruction && before.branchTarget(i) <= call }, "a stock jump goes back before the Facts jump")
        val scratchUnused = (call + 1 until before.size).none { names(before[it], scratch) }
        for (i in if (scratchUnused) IntRange.EMPTY else call + 1 until before.size) {
            val insn = before[i]
            val reads = when (insn) {
                is FiveRegisterInstruction -> listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG).take(insn.registerCount)
                is TwoRegisterInstruction -> listOfNotNull(insn.registerB, insn.registerA.takeUnless { insn.opcode.setsRegister() })
                is OneRegisterInstruction -> listOfNotNull(insn.registerA.takeUnless { insn.opcode.setsRegister() })
                else -> emptyList()
            }
            assertTrue(scratch !in reads, "stock reads scratch v$scratch at $i before writing it")
            if (insn.opcode.setsRegister() && (insn as? OneRegisterInstruction)?.registerA == scratch) break
            assertTrue(insn !is OffsetInstruction, "a branch at $i comes before the stock code writes scratch v$scratch")
            if (insn.opcode == Opcode.RETURN_VOID) break
        }

        // MatchTabs.showPage: ((ViewPager2) p0).<setCurrentItem(int, boolean)>(p1, p2), the method stock
        // ViewPager2.setCurrentItem(I) delegates to.
        val pagerClass = stock.single { it.type == VIEW_PAGER2 }
        val delegate = pagerClass.method("setCurrentItem", listOf("I")).instructions().single {
            it.opcode == Opcode.INVOKE_VIRTUAL && it.methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf("I", "Z")
        }.methodRef()!!
        val matchTabs = classes.single { it.type == MATCH_TABS }
        val showPage = matchTabs.method("showPage", listOf("Ljava/lang/Object;", "I", "Z")).instructions()
        assertEquals(listOf(Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID), showPage.map { it.opcode }, "showPage body")
        assertEquals(VIEW_PAGER2, ((showPage[0] as ReferenceInstruction).reference as TypeReference).type, "showPage casts to ViewPager2")
        val showCall = showPage[1] as FiveRegisterInstruction
        assertEquals("${delegate.definingClass}->${delegate.name}", showCall.methodRef()!!.let { "${it.definingClass}->${it.name}" }, "showPage calls setCurrentItem(int, boolean)")
        assertEquals(listOf(0, 1, 2), listOf(showCall.registerC, showCall.registerD, showCall.registerE), "showPage passes (pager, index, smooth)")
        assertTrue(matchTabs.methods.any { it.name == "openTab" && it.returnType == "Z" }, "MatchTabs.openTab is missing")
    }

    /**
     * League, team and player page tabs: each builder's finished list passes through its PageTabs.hide method
     * before the page uses it, the league page's asked-for tab goes through leagueStart before its comparison
     * and the index it opens through leagueIndex(activity, index),
     * and the team and player observers call openTeam / openPlayer(activity, pager, tabs) right after the
     * adapter got the tabs, borrowing the adapter's register and putting the adapter back.
     */
    private fun assertPageTabs(classes: List<ClassDef>, stock: List<ClassDef>) {
        fun params(m: Method) = m.parameterTypes.map(CharSequence::toString)
        fun args(insn: Instruction) = (insn as FiveRegisterInstruction).let {
            listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG).take(it.registerCount)
        }
        fun List<Instruction>.jumps() = indices.filter { this[it] is OffsetInstruction && this[it].opcode !in setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.FILL_ARRAY_DATA) }
        // The hooked method, its instructions, the hook indexes by PageTabs method, and its stock twin.
        class Hooked(val patched: List<Instruction>, val before: List<Instruction>, val calls: Map<String, Int>)
        fun hooked(hook: String): Hooked {
            val method = classes.flatMap { it.methods }.single { m -> m.definingClass != PAGE_TABS && m.instructions().any { it.methodRef()?.let { r -> r.definingClass == PAGE_TABS && r.name == hook } == true } }
            val insns = method.instructions()
            val calls = insns.indices.filter { insns[it].methodRef()?.definingClass == PAGE_TABS }.associateBy { insns[it].methodRef()!!.name }
            return Hooked(insns, stock.single { it.type == method.definingClass }.method(method.name, params(method)).instructions(), calls)
        }
        // The nop that aligns a switch or array payload comes and goes with the code size before it.
        fun List<Instruction>.opcodes() = filterIndexed { i, insn -> insn.opcode != Opcode.NOP || getOrNull(i + 1)?.opcode?.name?.endsWith("-payload") != true }.map { it.opcode }
        fun remainder(hook: Hooked, inserted: Set<Int>, label: String) = assertEquals(
            hook.before.opcodes(), hook.patched.filterIndexed { i, _ -> i !in inserted }.opcodes(), "$label: the stock code around the hooks changed",
        )
        fun List<Instruction>.listOfTab(key: String): Int {
            val add = drop(indexOfFirst { it.stringRef() == key }).first { it.methodRef()?.let { r -> r.definingClass == "Ljava/util/ArrayList;" && r.name == "add" } == true }
            return args(add)[0]
        }

        // 1. The league builder: filter, then the lookup.
        val league = hooked("hideLeague")
        assertEquals(setOf("hideLeague", "leagueStart"), league.calls.keys, "league page hooks")
        val hide = league.calls.getValue("hideLeague")
        val l = league.patched
        assertEquals(listOf(l.listOfTab("TOTW4")), args(l[hide]), "hideLeague argument")
        assertEquals(Opcode.IGET_BOOLEAN, l[hide + 1].opcode, "hideLeague is not right before the lookup")
        assertTrue(l.jumps().none { l.branchTarget(it) == hide + 1 } && l.jumps().any { l.branchTarget(it) == hide }, "a jump to the lookup skips hideLeague")
        assertTrue(l.indices.filter { l[it].stringRef() in TABBED_PAGES[0].hideable.map { tab -> tab.first } }.all { it < hide }, "a league tab is built after the filter")
        val startCall = l.indices.single { l[it].methodRef()?.name == "leagueStart" }
        val asked = (l[startCall - 1] as TwoRegisterInstruction).registerA
        assertTrue(l[startCall - 1].opcode == Opcode.IGET_OBJECT && l[startCall - 1].fieldRef()!!.let { it.type == "Ljava/lang/String;" && it.definingClass == l[hide + 1].fieldRef()!!.definingClass }, "leagueStart does not follow the read of the asked-for tab")
        assertEquals(listOf(asked), args(l[startCall]), "leagueStart argument")
        assertTrue(l[startCall + 1].opcode == Opcode.MOVE_RESULT_OBJECT && (l[startCall + 1] as OneRegisterInstruction).registerA == asked, "leagueStart result")
        assertTrue(l[startCall + 2].methodRef()?.name == "equals" && args(l[startCall + 2])[1] == asked, "the stock comparison does not get the answer")
        remainder(league, setOf(hide, startCall, startCall + 1), "league page")

        val opens = hooked("leagueIndex")
        val indexCall = opens.calls.getValue("leagueIndex")
        val o = opens.patched
        val index = (o[indexCall - 1] as TwoRegisterInstruction).registerA
        val pagerRead = o[indexCall + 3] as TwoRegisterInstruction
        assertEquals(listOf(Opcode.IGET, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_LT, Opcode.IGET_OBJECT), (indexCall - 1..indexCall + 3).map { o[it].opcode }, "leagueIndex place")
        assertTrue(o[indexCall + 3].fieldRef()!!.let { it.definingClass == LEAGUE_ACTIVITY && it.type == VIEW_PAGER2 }, "leagueIndex is not before the league pager")
        assertEquals(listOf(pagerRead.registerB, index), args(o[indexCall]), "leagueIndex(activity, index)")
        assertEquals(listOf(index, index), listOf((o[indexCall + 1] as OneRegisterInstruction).registerA, (o[indexCall + 2] as TwoRegisterInstruction).registerA), "leagueIndex answer")
        remainder(opens, setOf(indexCall, indexCall + 1), "league observer")

        // 2. The team and player builders.
        val team = hooked("hideTeam")
        val teamAt = team.calls.getValue("hideTeam")
        assertEquals(listOf(team.patched.listOfTab("Transfers")), args(team.patched[teamAt]), "hideTeam argument")
        assertTrue(team.patched[teamAt + 1].methodRef()?.name == "emit" && args(team.patched[teamAt + 1])[1] == args(team.patched[teamAt])[0], "hideTeam is not right before the list is emitted")
        assertTrue(team.patched.jumps().none { team.patched.branchTarget(it) == teamAt + 1 }, "a jump skips hideTeam")
        remainder(team, setOf(teamAt), "team page")
        val player = hooked("hidePlayer")
        val playerAt = player.calls.getValue("hidePlayer")
        val returned = player.patched[playerAt + 1]
        assertTrue(returned.opcode == Opcode.RETURN_OBJECT && (returned as OneRegisterInstruction).registerA == args(player.patched[playerAt]).single(), "hidePlayer is not right before the return of its list")
        assertEquals(1, player.patched.count { it.opcode == Opcode.RETURN_OBJECT }, "player builder returns")
        assertTrue(player.patched.jumps().none { player.patched.branchTarget(it) == playerAt + 1 }, "a jump skips hidePlayer")
        remainder(player, setOf(playerAt), "player page")

        // 3. The observers.
        for ((open, activityType) in listOf("openTeam" to TEAM_ACTIVITY, "openPlayer" to PLAYER_ACTIVITY)) {
            val hook = hooked(open)
            val call = hook.calls.getValue(open)
            val code = hook.patched
            val (adapter, list) = args(code[call - 2])
            val read = code[call - 4] as TwoRegisterInstruction
            val field = code[call - 4].fieldRef()!!
            assertTrue(code[call - 2].opcode == Opcode.INVOKE_VIRTUAL && code[call - 2].methodRef()!!.definingClass == field.type && field.definingClass == activityType && read.registerA == adapter,
                "$open does not follow the adapter's tab list call")
            assertEquals(listOf(read.registerB, adapter, list), args(code[call]), "$open(activity, pager, tabs) registers")
            val pager = code[call - 1] as TwoRegisterInstruction
            assertTrue(code[call - 1].opcode == Opcode.IGET_OBJECT && code[call - 1].fieldRef()!!.let { it.definingClass == activityType && it.type == VIEW_PAGER2 } &&
                pager.registerA == adapter && pager.registerB == read.registerB, "$open does not get the activity's pager")
            val restore = code[call + 1] as TwoRegisterInstruction
            assertTrue(code[call + 1].opcode == Opcode.IGET_OBJECT && code[call + 1].fieldRef()!!.let { it.definingClass == activityType && it.name == field.name } &&
                restore.registerA == adapter && restore.registerB == read.registerB, "$open does not put the adapter back")
            remainder(hook, setOf(call - 1, call, call + 1), open)
        }

        // 4. The stubs, and the keys on both sides.
        val extension = classes.single { it.type == PAGE_TABS }
        val key = extension.methods.single { it.name == "keyOf" }
        val body = key.instructions().take(3)
        assertEquals(listOf(Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT), body.map { it.opcode }, "keyOf body")
        val descriptor = l.drop(l.indexOfFirst { it.stringRef() == "TOTW4" }).first { it.opcode == Opcode.INVOKE_DIRECT }.methodRef()!!.definingClass
        assertTrue(body[1].fieldRef()!!.let { it.definingClass == descriptor && it.type == "Ljava/lang/String;" }, "keyOf does not read the tab descriptor's key")
        assertTrue(body.all { (it as OneRegisterInstruction).registerA == key.implementation!!.registerCount - 1 }, "keyOf writes another register than p0")
        val show = extension.method("showPage", listOf("Ljava/lang/Object;", "I", "Z")).instructions()
        assertEquals(listOf(Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID), show.map { it.opcode }, "showPage body")
        assertEquals(listOf("I", "Z"), show[1].methodRef()!!.parameterTypes.map(CharSequence::toString), "showPage calls setCurrentItem(int, boolean)")
        val known = extension.methods.flatMap { it.instructions() }.mapNotNull { it.stringRef() }.toSet()
        for (page in TABBED_PAGES) assertTrue(known.containsAll((page.hideable + page.startOnly).map { it.first }), "PageTabs does not know every ${page.id} tab")
    }

}
