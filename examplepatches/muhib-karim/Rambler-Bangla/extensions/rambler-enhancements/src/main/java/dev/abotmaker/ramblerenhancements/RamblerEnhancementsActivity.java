package dev.abotmaker.ramblerenhancements;

import android.Manifest;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLayoutPair;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Unified standalone DayNight settings activity launched from Gboard Settings
 * (Voice typing -> Rambler voice typing or Voice typing -> Rambler Enhancements).
 */
public final class RamblerEnhancementsActivity extends Activity {
    private static final String TAG = "RamblerEnhancements";
    private static final int REQ_IMPORT_WORDS = 4101;
    private static final int REQ_EXPORT_WORDS = 4102;
    private static final int REQ_CONTACTS_PERMISSION = 4103;
    private static final int PREVIEW_WORD_LIMIT = 8;
    private static final String EXPORT_FILE_NAME = "rambler-voice-dictionary.txt";
    static final int MAX_SAF_READ_BYTES = 5 * 1024 * 1024; // 5 MB hard cap for SAF imports
    private static final String SAF_FILE_TOO_LARGE_MSG =
            "File is too large (maximum supported size is 5 MB).";
    static final String SECTION_HUB = "";
    private static final String STATE_ACTIVE_SECTION = "state_active_section";
    private static final String STATE_BACK_STACK = "state_back_stack";
    private static final String STATE_PENDING_EXPORT_KIND = "state_pending_export_kind";
    private static final String STATE_FINISH_ON_STRIP_DISMISS = "state_finish_on_strip_dismiss";
    private static final String STATE_SCROLL_Y = "state_scroll_y";
    private static final String STATE_HUB_SEARCH_QUERY = "state_hub_search_query";
    private static final String EXPORT_KIND_WORDS = "words";
    static final String GITHUB_ISSUES_URL = "https://github.com/muhib-karim/Rambler-Bangla/issues";
    static final String TAG_HUB_SEARCH_INPUT = "rambler_hub_search_input";
    static final String TAG_HUB_SEARCH_CLEAR = "rambler_hub_search_clear";
    static final String TAG_HUB_SEARCH_RESULTS = "rambler_hub_search_results";
    static final String TAG_HUB_BODY = "rambler_hub_body";

    public static final String EXTRA_SECTION = "section";
    public static final String EXTRA_OPEN_MANAGER = "open_manager";
    public static final String SECTION_BANGLA = "bangla";
    public static final String SECTION_AI_ENGINE = "ai_engine";
    public static final String SECTION_PLAYGROUND = "playground";
    public static final String SECTION_WAVEFORM = "waveform";
    public static final String SECTION_VOICE_ORB = "voice_orb";
    public static final String SECTION_CUSTOM_INSTRUCTIONS = "custom_instructions";
    public static final String SECTION_BEHAVIOR = "behavior";
    public static final String SECTION_PRODUCTIVITY = "productivity";
    public static final String SECTION_DICTIONARY = "dictionary";
    public static final String SECTION_CONTACTS = "contacts";
    public static final String SECTION_HISTORY = "history";
    public static final String SECTION_HISTORY_LIST = "history_list";
    public static final String SECTION_PERSONALIZED_STRIP = "personalized_strip";
    public static final String SECTION_UPDATES = "updates";

    private static final String[] LISTENING_VALUES = {
            RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
            RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE,
            RamblerWaveformSettings.LISTENING_LIQUID_RIBBON,
            RamblerWaveformSettings.LISTENING_SPECTRUM_BARS,
            RamblerWaveformSettings.LISTENING_AURORA_WAVE,
            RamblerWaveformSettings.LISTENING_VOICE_FILAMENT,
            RamblerWaveformSettings.LISTENING_PARTICLE_STREAM,
            RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR,
            RamblerWaveformSettings.LISTENING_CLAUDE_SPARK,
            RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT,
            RamblerWaveformSettings.LISTENING_SIRI_AURA,
            RamblerWaveformSettings.LISTENING_LIQUID_GLASS,
            RamblerWaveformSettings.LISTENING_STOCK,
            RamblerWaveformSettings.LISTENING_STOCK_GRADIENT
    };
    private static final String[] LISTENING_LABELS = {
            "Hex Dot Scope", "Hex Android Wave", "Liquid Ribbon", "Spectrum Bars",
            "Aurora Wave", "Voice Filament", "Particle Stream", "Perplexity Liquid",
            "Claude Spark", "Gemini Aurora", "Siri Aura", "Liquid Glass",
            "Gboard Default", "Gboard Default (Gradient)"
    };
    private static final String[] LISTENING_DESCS = {
            "Braided dual-trace dot oscilloscope with phosphor trails (Hex macOS/iOS).",
            "7-row scrolling dot sine wave driven by live speech level (Hex Android).",
            "Three overlapping translucent harmonic silk ribbons with an incandescent crest.",
            "Center-mirrored studio EQ capsules with spring-damped peak-hold caps.",
            "Flowing luminous aurora curtains crowned by a razor-sharp horizon spline.",
            "Analog CRT phosphor oscilloscope spline with dual fading ghost-echo trails.",
            "Center-emitting stardust embers with velocity micro-streaks and soft halos.",
            "Whole-bar Perplexity liquid-teal fluid wave shader, Comet shimmer & 3D particle voice orb.",
            "Claude Code terracotta-cream shimmer with live animated Mini Clawd & starburst.",
            "Editorial Google Gemini diffused bottom-up plasma mesh & graceful cubic-Bezier sparkle.",
            "Apple Intelligence chromatic pastel nebula mesh across the full bar & morphing glass orb.",
            "Frosted liquid-glass optical refraction & minimalist studio voice wave (fits every color).",
            "Disable custom animations and use Gboard's stock Rambler light bar.",
            "Gboard's stock bar in its four-colour GLIF gradient look, which Gboard itself switches to while it listens."
    };

    private static final String[] PROCESSING_VALUES = {
            RamblerWaveformSettings.PROCESSING_FLOW,
            RamblerWaveformSettings.PROCESSING_PULSE,
            RamblerWaveformSettings.PROCESSING_SWEEP,
            RamblerWaveformSettings.PROCESSING_COMET_ORBIT,
            RamblerWaveformSettings.PROCESSING_THINKING_WAVE,
            RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE,
            RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER,
            RamblerWaveformSettings.PROCESSING_PERPLEXITY_SONAR,
            RamblerWaveformSettings.PROCESSING_CLAUDE_SPARK,
            RamblerWaveformSettings.PROCESSING_GEMINI_STARLIGHT,
            RamblerWaveformSettings.PROCESSING_SIRI_AURA,
            RamblerWaveformSettings.PROCESSING_LIQUID_GLASS
    };
    private static final String[] PROCESSING_LABELS = {
            "Flow", "Pulse", "Sweep", "Comet Orbit", "Thinking Wave", "Harmonic Ripple",
            "Prism Shimmer", "Perplexity Liquid", "Claude Spark", "Gemini Aurora", "Siri Aura", "Liquid Glass"
    };
    private static final String[] PROCESSING_DESCS = {
            "Braid keeps turning while light flows left to right.",
            "Light rings pulse outward from the center.",
            "Braid flattens into a line and a light beam sweeps back and forth.",
            "Three glowing beads glide along a figure-8 Lissajous orbit with comet tails.",
            "Calm breathing dual silk ribbon with a bright traveling phase crest.",
            "Symmetrical center-out cosine ripple gliding across rounded studio bars.",
            "Translucent AI thinking capsule with dual counter-traveling shimmer highlights.",
            "Full-bar Perplexity Comet diagonal light-beam sweep & swirling 3D teal particle orb.",
            "Claude Code rotating 12-petal terracotta starburst & warm copper-cream shimmer.",
            "Google Gemini diffused velvet veil & signature smooth 90\u00b0 quarter-turn sparkle.",
            "Apple Intelligence rotating pastel nebula aura & morphing pearlescent glass core.",
            "Silky frosted-glass diagonal refraction sweep & rippling studio micro-capsules."
    };

    private static final String[] COLOR_VALUES = {
            RamblerWaveformSettings.COLOR_HEX_DEFAULT, RamblerWaveformSettings.COLOR_THEME_AUTO,
            RamblerWaveformSettings.COLOR_BRAND_GEMINI, RamblerWaveformSettings.COLOR_BRAND_CLAUDE,
            RamblerWaveformSettings.COLOR_BRAND_PERPLEXITY, RamblerWaveformSettings.COLOR_BRAND_SIRI,
            RamblerWaveformSettings.PRESET_PEARL, RamblerWaveformSettings.PRESET_AGENT_BLUE,
            RamblerWaveformSettings.PRESET_CORAL, RamblerWaveformSettings.PRESET_EMERALD,
            RamblerWaveformSettings.PRESET_VIOLET, RamblerWaveformSettings.PRESET_AMBER,
            RamblerWaveformSettings.PRESET_CYAN, RamblerWaveformSettings.PRESET_WHITE,
            RamblerWaveformSettings.COLOR_SELECTION_CUSTOM
    };
    private static final String[] LISTENING_COLOR_LABELS = {
            "Hex Pearl", "Theme accent", "Gemini", "Claude", "Perplexity", "Siri Aura",
            "Pearl", "Agent Blue", "Coral", "Emerald", "Violet", "Amber", "Cyan", "White", "Custom"
    };
    private static final String[] PROCESSING_COLOR_LABELS = {
            "Hex Blue", "Theme accent", "Gemini", "Claude", "Perplexity", "Siri Aura",
            "Pearl", "Agent Blue", "Coral", "Emerald", "Violet", "Amber", "Cyan", "White", "Custom"
    };

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final RamblerPlaygroundSection.State playgroundState = new RamblerPlaygroundSection.State();
    private ScrollView rootScrollView;
    private LinearLayout contentContainer;
    private HexDotScopeSimulation.Stage previewStage = HexDotScopeSimulation.Stage.RECORDING;
    private int orbPreviewStage = RamblerBorderWaveformRenderer.STAGE_LISTENING;
    private String pendingExportKind;
    private final SectionNavigator navigator = new SectionNavigator();
    private Object backInvokedCallback;
    private String activeSection;
    private String hubSearchQuery = "";
    private int pendingRestoreScrollY;
    private String historySearchQuery = "";
    private Runnable historyListRefreshCallback;
    private volatile List<RamblerCustomInstructionRules.AppEntry> installedAppsCache;
    private volatile Map<String, String> packageLabelCache;
    private volatile boolean loadingInstalledApps;
    private boolean refreshUiAfterInstalledAppsLoad;
    private final List<PendingInstalledAppsRequest> pendingInstalledAppsRequests = new ArrayList<>();
    private final Set<AlertDialog> trackedDialogs = new LinkedHashSet<>();
    private volatile List<String> cachedDictWords;
    private volatile boolean dictWordsLoaded;
    private volatile boolean loadingDictWords;
    private volatile boolean dictWordsReloadPending;
    private static volatile RamblerAutoUpdater.ReleaseInfo availableUpdateInfo;
    private volatile boolean checkingForUpdates;
    private boolean autoUpdateCheckedThisSession;
    private boolean pendingAutoOpenStripManager;
    private boolean finishOnStripManagerDismiss;
    private boolean isActivityResumed;
    private AlertDialog activeUpdateProgressDialog;
    private TextView activeUpdateStatusView;
    private AlertDialog activeStripManagerDialog;
    private static volatile File lastVerifiedApkFile;
    private static volatile String lastVerifiedApkName;
    private static volatile Intent pendingInstallConfirmIntent;

    private static final Object UPDATE_STATE_LOCK = new Object();
    private static volatile Handler appMainHandler;
    private static volatile String activeUpdateTag;
    private static volatile String activeUpdateStatusText;
    private static volatile boolean activeUpdateStaging;
    private static volatile AtomicBoolean activeCancelFlag;
    private static volatile String activeUpdateError;
    private static volatile String pendingFallbackMessage;
    private static volatile boolean pendingInstallReady;
    private static volatile int activeUpdateGeneration;

    private static final Object INSTALL_RECEIVER_LOCK = new Object();
    private static volatile BroadcastReceiver appInstallResultReceiver;
    private static volatile WeakReference<RamblerEnhancementsActivity> activeActivityRef = new WeakReference<>(null);

    static final class SectionNavigator {
        private String currentSection;
        private final ArrayDeque<String> backStack = new ArrayDeque<>();

        void setRoot(String section) {
            backStack.clear();
            currentSection = normalizeSection(section);
        }

        String current() { return currentSection; }

        boolean navigateTo(String section) {
            String target = normalizeSection(section);
            if (Objects.equals(target, currentSection)) return false;
            backStack.push(currentSection == null ? SECTION_HUB : currentSection);
            currentSection = target;
            return true;
        }

        boolean navigateBack() {
            if (backStack.isEmpty()) return false;
            String previous = backStack.pop();
            currentSection = (previous == null || previous.isEmpty()) ? null : normalizeSection(previous);
            return true;
        }

        boolean canGoBack() { return !backStack.isEmpty(); }
        ArrayList<String> snapshotBackStack() { return new ArrayList<>(backStack); }

        void restore(String savedCurrent, List<String> savedStack) {
            backStack.clear();
            currentSection = normalizeSection(savedCurrent);
            if (savedStack != null) {
                for (String token : savedStack) {
                    backStack.addLast(token == null ? SECTION_HUB : token);
                }
            }
        }
    }

    static final class BoundedReadResult {
        final String content;
        final boolean tooLarge;
        final boolean readError;

        BoundedReadResult(String content, boolean tooLarge, boolean readError) {
            this.content = content;
            this.tooLarge = tooLarge;
            this.readError = readError;
        }
    }

    static final class SettingsSearchEntry {
        final String title, summary, section, keywords;

        SettingsSearchEntry(String title, String summary, String section, String keywords) {
            this.title = title;
            this.summary = summary;
            this.section = section;
            this.keywords = keywords;
        }
    }

    private static final SettingsSearchEntry[] SETTINGS_SEARCH_INDEX = {
            new SettingsSearchEntry("Bangla script correction (3-keyboard modes)",
                    "বাংলা 100% Unicode, Mixed abc→বাংলা & English (US) phonetic dictation modes.",
                    SECTION_BANGLA, "bangla bengali phonetic mixed english script modes keyboard engine"),
            new SettingsSearchEntry("Bengali numerals (০-৯) on Bangla keyboard",
                    "Convert spoken numbers and percentages to Bengali digits on the native বাংলা keyboard.",
                    SECTION_BANGLA, "digits numerals numbers bangla ascii zero nine percent"),
            new SettingsSearchEntry("Spoken Bangla ITN (numbers, currency & dates)",
                    "Normalize spoken Bengali number phrases, taka amounts, percentages, and dates.",
                    SECTION_BANGLA, "itn inverse text normalization numbers taka currency dates percentage"),
            new SettingsSearchEntry("Auto-punctuation (smart dari & questions)",
                    "Restore Bengali dari (।) or question marks (?) when dictated sentences finish.",
                    SECTION_BANGLA, "punctuation autopunct auto-punctuation dari question mark smart"),
            new SettingsSearchEntry("Also mix Bangla on English (US) keyboard",
                    "Optional layout pairing to allow Bangla conversion on the English (US) keyboard.",
                    SECTION_BANGLA, "mix english us layout pair banglish keyboard"),
            new SettingsSearchEntry("Optional Cloud AI (API Key)",
                    "Plug in your own Gemini or OpenAI/Whisper API key for BYOK cleanup or Direct ASR.",
                    SECTION_AI_ENGINE, "cloud ai gemini openai whisper api key byok direct asr cleanup"),
            new SettingsSearchEntry("Live Dictation Playground",
                    "Test Pure Bangla, Mixed abc→বাংলা & English live with stage trace and 1-tap Fix & Learn.",
                    SECTION_PLAYGROUND, "playground test live trace debug fix learn simulator"),
            new SettingsSearchEntry("Waveform animation (Hex & Studio)",
                    "Perplexity Liquid, Gemini Aurora, Claude Spark, Siri Aura, Liquid Glass, Hex Dot Scope & 12 processing effects.",
                    SECTION_WAVEFORM, "waveform hex dot scope android wave liquid ribbon spectrum bars aurora filament particle perplexity sonar liquid claude spark gemini starlight aurora siri apple intelligence liquid glass comet orbit prism shimmer color glow full bar halo listening processing bar"),
            new SettingsSearchEntry("Floating Voice Toolbar & Orb",
                    "Movable pill, circular orb, radial wheel, settings destination, dim slider, button reorder, full-bar glow & live voice commands.",
                    SECTION_VOICE_ORB, "floating voice toolbar orb radial wheel horizontal vertical shrink drag reorder arrange settings button destination gboard enhancements language add languages dim level slider opacity full bar glow waveform border backspace chip enter auto hide quick actions undo live voice commands seamless"),
            new SettingsSearchEntry("Instructions, per-app & language rules",
                    "Default custom instructions, per-app rules, per-language locale rules, and disabled apps.",
                    SECTION_CUSTOM_INSTRUCTIONS, "custom instructions prompt rules per app language locale tone formatting disabled"),
            new SettingsSearchEntry("Append-only dictation & Cursor-aware editing",
                    "Insert speech at the cursor, selected-text spoken edits, and post-edit reselection.",
                    SECTION_BEHAVIOR, "append only cursor aware editing reselect spacing"),
            new SettingsSearchEntry("App context & Strip trailing period",
                    "Share active app context or remove trailing periods on casual dictations.",
                    SECTION_BEHAVIOR, "app context strip trailing period punctuation casual"),
            new SettingsSearchEntry("Dictation haptics & sounds",
                    "Tactile haptics and optional Start/Commit audio cues with stock beep suppression.",
                    SECTION_BEHAVIOR, "haptics vibration sounds audio cue tone click tick soft wood thock classic headphones"),
            new SettingsSearchEntry("Session reliability, auto-stop & retry",
                    "Auto parallel retry on flaky networks, max dictation duration, and silence auto-stop.",
                    SECTION_BEHAVIOR, "auto stop silence timeout max duration parallel retry flaky network reliability"),
            new SettingsSearchEntry("Long-press spacebar for Rambler & Toolbar button",
                    "Hold spacebar to start Rambler, Ridmik-style Spacebar swipe to switch language, or pin toolbar button.",
                    SECTION_BEHAVIOR, "spacebar long press trigger toolbar quick access button ridmik swipe switch change language bangla english layout"),
            new SettingsSearchEntry("Bluetooth earbuds low-latency audio",
                    "Eliminate 2–4s Bluetooth earbuds voice-typing delay with Instant Phone Mic or Keep-Warm SCO mode.",
                    SECTION_BEHAVIOR, "bluetooth earbuds headset airpods galaxy buds delay lag latency sco phone mic keep warm audio"),
            new SettingsSearchEntry("Rambler UI & live flags",
                    "Toggle live Rambler feature flags and UI extras.",
                    SECTION_BEHAVIOR, "flags hidden overrides ui extras live"),
            new SettingsSearchEntry("Hands-free voice actions (Send & Search)",
                    "Voice Send, Voice Search, and Auto-search on commit per app.",
                    SECTION_PRODUCTIVITY, "voice actions send search auto search commit hands free"),
            new SettingsSearchEntry("Spoken snippets & auto-replace rules",
                    "Expand spoken trigger phrases into snippets or apply automatic find-and-replace rules.",
                    SECTION_PRODUCTIVITY, "snippets replace rules macros shortcuts spoken text"),
            new SettingsSearchEntry("Voice dictionary, accuracy guard & contacts",
                    "Personal MUSE_STATS voice dictionary, strict name & word guard, dual-stream arbitration, learned fixes, and contacts.",
                    SECTION_DICTIONARY, "dictionary vocabulary words contacts sync learned fixes strict name word guard biasing phoneme hallucination dual stream arbitration experimental"),
            new SettingsSearchEntry("Dictation stats & history",
                    "On-device WPM, latency, time-saved metrics, and searchable recent dictation history.",
                    SECTION_HISTORY, "history stats wpm latency time saved recent dictations"),
            new SettingsSearchEntry("Personalized strip (@, /, #, emails)",
                    "Quick-insert @mentions, /snippets, #hashtags, and emails from the suggestion strip.",
                    SECTION_PERSONALIZED_STRIP, "personalized strip mention email slash hashtag shortcuts suggestion"),
            new SettingsSearchEntry("App updates & Help (GitHub)",
                    "Check SHA-256-verified updates or report an issue / request a feature on GitHub.",
                    SECTION_UPDATES, "updates release download version github auto check ota help feedback bug issue")
    };

    static boolean isSectionAvailable(String section) {
        String normalized = normalizeSection(section);
        if (normalized == null) return true;
        return switch (normalized) {
            case SECTION_BANGLA -> RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT
                    || RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC;
            case SECTION_AI_ENGINE, SECTION_PLAYGROUND, SECTION_UPDATES -> true;
            case SECTION_WAVEFORM -> RamblerDynamicConfig.FEATURE_WAVEFORM;
            case SECTION_VOICE_ORB -> RamblerDynamicConfig.FEATURE_VOICE_ORB
                    || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
            case SECTION_CUSTOM_INSTRUCTIONS -> RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS;
            case SECTION_BEHAVIOR -> RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                    || RamblerDynamicConfig.FEATURE_APP_CONTEXT
                    || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                    || RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS
                    || RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS;
            case SECTION_PRODUCTIVITY, SECTION_HISTORY, SECTION_HISTORY_LIST ->
                    RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
            case SECTION_DICTIONARY -> RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                    || RamblerDynamicConfig.FEATURE_CONTACT_NAMES;
            case SECTION_PERSONALIZED_STRIP -> RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS;
            default -> false;
        };
    }

    static List<SettingsSearchEntry> searchSettings(String rawQuery) {
        List<SettingsSearchEntry> matches = new ArrayList<>();
        if (rawQuery == null) return matches;
        String trimmed = rawQuery.trim().toLowerCase(Locale.ROOT);
        if (trimmed.isEmpty()) return matches;
        String[] terms = trimmed.split("\\s+");
        for (SettingsSearchEntry entry : SETTINGS_SEARCH_INDEX) {
            if (!isSectionAvailable(entry.section)) continue;
            String haystack = (entry.title + " " + entry.summary + " " + entry.keywords
                    + " " + titleForSection(entry.section)).toLowerCase(Locale.ROOT);
            boolean allMatched = true;
            for (String term : terms) {
                if (!term.isEmpty() && !haystack.contains(term)) {
                    allMatched = false;
                    break;
                }
            }
            if (allMatched) matches.add(entry);
        }
        return matches;
    }

    // -------------------------------------------------------------------------
    // Activity Lifecycle & Navigation
    // -------------------------------------------------------------------------

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        RamblerFlagRuntime.seedAndRefreshIfNeeded(this);
        RamblerWaveformRuntime.seedApplicationContext(this);
        boolean migrated = RamblerEnhancementsSettings.migrateV3801DefaultsIfNeeded(this)
                | RamblerEnhancementsSettings.migrateV3901DefaultsIfNeeded(this)
                | RamblerEnhancementsSettings.migrateV4010DefaultsIfNeeded(this);
        if (migrated) {
            RamblerHiddenFlagOverrideRuntime.applyVoiceToolbarOverrides(this);
            RamblerFlagRuntime.refreshLiveFlags();
        }
        Intent launchIntent = getIntent();
        if (savedInstanceState != null) {
            navigator.restore(savedInstanceState.getString(STATE_ACTIVE_SECTION),
                    savedInstanceState.getStringArrayList(STATE_BACK_STACK));
            activeSection = navigator.current();
            pendingExportKind = savedInstanceState.getString(STATE_PENDING_EXPORT_KIND);
            finishOnStripManagerDismiss = savedInstanceState.getBoolean(STATE_FINISH_ON_STRIP_DISMISS, false);
            pendingAutoOpenStripManager = finishOnStripManagerDismiss && SECTION_PERSONALIZED_STRIP.equals(activeSection);
            pendingRestoreScrollY = Math.max(0, savedInstanceState.getInt(STATE_SCROLL_Y, 0));
            String savedHubQuery = savedInstanceState.getString(STATE_HUB_SEARCH_QUERY);
            hubSearchQuery = savedHubQuery == null ? "" : savedHubQuery;
        } else {
            navigator.setRoot(launchIntent == null ? null : launchIntent.getStringExtra(EXTRA_SECTION));
            activeSection = navigator.current();
            pendingAutoOpenStripManager = launchIntent != null && launchIntent.getBooleanExtra(EXTRA_OPEN_MANAGER, false);
            finishOnStripManagerDismiss = pendingAutoOpenStripManager && SECTION_PERSONALIZED_STRIP.equals(activeSection);
            if (launchIntent != null && pendingAutoOpenStripManager) {
                launchIntent.removeExtra(EXTRA_OPEN_MANAGER);
            }
        }
        setTitle(titleForSection(activeSection));
        ActionBar actionBar = getActionBar();
        if (actionBar != null) actionBar.setDisplayHomeAsUpEnabled(true);

        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(this);
        contentContainer = RamblerUiFactory.col(this, 16, 14, 16, 28);
        ScrollView scroll = RamblerUiFactory.wrapScroll(this, contentContainer);
        scroll.setFitsSystemWindows(true);
        scroll.setBackgroundColor(pal.background);
        scroll.setFillViewport(true);
        rootScrollView = scroll;
        setContentView(scroll);

        activeActivityRef = new WeakReference<>(this);
        registerInstallResultReceiver(this);
        syncPredictiveBackCallback();
        handleUpdateInstallIntent(launchIntent);
        if (launchIntent != null && RamblerAutoUpdater.ACTION_INSTALL_RESULT.equals(launchIntent.getAction())) {
            launchIntent.setAction(null);
        }
        refreshUi();
        maybeAutoOpenStripManager();
        maybeRunAutoUpdateCheck();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_ACTIVE_SECTION, activeSection == null ? SECTION_HUB : activeSection);
        outState.putStringArrayList(STATE_BACK_STACK, navigator.snapshotBackStack());
        if (pendingExportKind != null) outState.putString(STATE_PENDING_EXPORT_KIND, pendingExportKind);
        outState.putBoolean(STATE_FINISH_ON_STRIP_DISMISS, finishOnStripManagerDismiss);
        outState.putInt(STATE_SCROLL_Y, rootScrollView != null ? rootScrollView.getScrollY() : 0);
        outState.putString(STATE_HUB_SEARCH_QUERY, hubSearchQuery == null ? "" : hubSearchQuery);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent != null && RamblerAutoUpdater.ACTION_INSTALL_RESULT.equals(intent.getAction())) {
            handleUpdateInstallIntent(intent);
            return;
        }
        setIntent(intent);
        String newSection = normalizeSection(intent == null ? null : intent.getStringExtra(EXTRA_SECTION));
        boolean openManager = intent != null && intent.getBooleanExtra(EXTRA_OPEN_MANAGER, false);
        if (!Objects.equals(newSection, activeSection)) {
            navigator.setRoot(newSection);
            activeSection = navigator.current();
            syncPredictiveBackCallback();
            setTitle(titleForSection(activeSection));
            refreshUi(true);
            if (SECTION_UPDATES.equals(activeSection)) {
                autoUpdateCheckedThisSession = false;
                maybeRunAutoUpdateCheck();
            }
        }
        if (openManager) {
            pendingAutoOpenStripManager = true;
            finishOnStripManagerDismiss = SECTION_PERSONALIZED_STRIP.equals(activeSection);
            intent.removeExtra(EXTRA_OPEN_MANAGER);
            maybeAutoOpenStripManager();
        } else {
            finishOnStripManagerDismiss = false;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        isActivityResumed = true;
        activeActivityRef = new WeakReference<>(this);
        Context appCtx = appContext();
        runAsync(() -> {
            if (RamblerBackupManager.flushPendingDictionaryWords(appCtx, true) > 0) {
                mainHandler.post(() -> {
                    if (RamblerUiFactory.isUsable(this)) {
                        invalidateDictWordsCacheAndReload();
                        refreshUi();
                    }
                });
            }
        });
        if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                && (activeSection == null || SECTION_DICTIONARY.equals(activeSection))) {
            ensureDictWordsLoadedAsync(true);
        }
        refreshUi();
        syncUpdateUiState(true);
    }

    @Override
    protected void onPause() {
        isActivityResumed = false;
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        unregisterPredictiveBackCallback();
        playgroundState.generation.incrementAndGet();
        playgroundState.pendingDebounce = null;
        mainHandler.removeCallbacksAndMessages(null);
        RamblerDictationSounds.cancelAudition();
        historyListRefreshCallback = null;
        pendingInstalledAppsRequests.clear();
        dismissUpdateProgressDialog();
        dismissStripManagerDialog();
        dismissAllTrackedDialogs();
        if (activeActivityRef.get() == this) activeActivityRef = new WeakReference<>(null);
        super.onDestroy();
    }

    // -------------------------------------------------------------------------
    // OTA Install Broadcast & Rotation-Safe Update Coordination
    // -------------------------------------------------------------------------

    private static final class InstallResultReceiver extends BroadcastReceiver {
        private final Handler appMainHandler = new Handler(Looper.getMainLooper());

        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null || !RamblerAutoUpdater.ACTION_INSTALL_RESULT.equals(intent.getAction())) return;
            int status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
            synchronized (UPDATE_STATE_LOCK) {
                activeUpdateGeneration++;
                clearActiveUpdateStateLocked();
                if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
                    Intent confirm = extractConfirmIntent(intent);
                    if (confirm != null) pendingInstallConfirmIntent = confirm;
                } else if (status == PackageInstaller.STATUS_SUCCESS) {
                    pendingInstallConfirmIntent = null;
                }
            }
            appMainHandler.post(() -> {
                RamblerEnhancementsActivity activity = activeActivityRef.get();
                if (RamblerUiFactory.isUsable(activity)) {
                    activity.handleUpdateInstallIntent(intent);
                } else {
                    synchronized (UPDATE_STATE_LOCK) {
                        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
                            if (extractConfirmIntent(intent) == null) {
                                pendingFallbackMessage = "Android did not provide an install confirmation prompt.";
                            }
                        } else if (status == PackageInstaller.STATUS_FAILURE_ABORTED) {
                            activeUpdateError = "Update installation cancelled.";
                        } else if (status != PackageInstaller.STATUS_SUCCESS) {
                            String msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);
                            pendingFallbackMessage = "Android PackageInstaller returned error " + status
                                    + (msg == null || msg.isEmpty() ? "." : ": " + msg);
                        }
                    }
                }
            });
        }
    }

    private static void registerInstallResultReceiver(Context context) {
        if (appInstallResultReceiver != null || context == null) return;
        synchronized (INSTALL_RECEIVER_LOCK) {
            if (appInstallResultReceiver != null) return;
            try {
                Context appCtx = context.getApplicationContext();
                if (appCtx == null) return;
                BroadcastReceiver receiver = new InstallResultReceiver();
                IntentFilter filter = new IntentFilter(RamblerAutoUpdater.ACTION_INSTALL_RESULT);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    appCtx.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
                } else {
                    appCtx.registerReceiver(receiver, filter);
                }
                appInstallResultReceiver = receiver;
            } catch (Throwable err) {
                Log.w(TAG, "Failed to register install result receiver", err);
            }
        }
    }

    private void maybeAutoOpenStripManager() {
        if (!pendingAutoOpenStripManager) return;
        pendingAutoOpenStripManager = false;
        if (!SECTION_PERSONALIZED_STRIP.equals(activeSection) || !RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS) {
            finishOnStripManagerDismiss = false;
            return;
        }
        mainHandler.post(() -> {
            if (RamblerUiFactory.isUsable(this) && SECTION_PERSONALIZED_STRIP.equals(activeSection)) {
                dismissStripManagerDialog();
                activeStripManagerDialog = RamblerStripManagerDialog.show(this, this::refreshUi, () -> {
                    activeStripManagerDialog = null;
                    if (finishOnStripManagerDismiss && RamblerUiFactory.isUsable(this) && !isChangingConfigurations()) {
                        finishOnStripManagerDismiss = false;
                        finish();
                    }
                });
            }
        });
    }

    private void handleUpdateInstallIntent(Intent intent) {
        if (intent == null || !RamblerAutoUpdater.ACTION_INSTALL_RESULT.equals(intent.getAction())) return;
        synchronized (UPDATE_STATE_LOCK) {
            activeUpdateGeneration++;
            clearActiveUpdateStateLocked();
        }
        dismissUpdateProgressDialog();
        int status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            Intent confirm = extractConfirmIntent(intent);
            if (confirm == null) {
                showInstallFallbackDialog("Android did not provide an install confirmation prompt.");
            } else if (isActivityResumed && RamblerUiFactory.isUsable(this)) {
                launchConfirmIntentNow(confirm);
            } else {
                synchronized (UPDATE_STATE_LOCK) { pendingInstallConfirmIntent = confirm; }
                refreshUi();
            }
        } else if (status == PackageInstaller.STATUS_SUCCESS) {
            synchronized (UPDATE_STATE_LOCK) { pendingInstallConfirmIntent = null; }
            showToast("Rambler Bangla updated successfully!");
        } else if (status == PackageInstaller.STATUS_FAILURE_ABORTED) {
            showToast("Update installation cancelled.");
        } else {
            String msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);
            showInstallFallbackDialog("Android PackageInstaller returned error " + status
                    + (msg == null || msg.isEmpty() ? "." : ": " + msg));
        }
    }

    @SuppressWarnings("deprecation")
    private static Intent extractConfirmIntent(Intent intent) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ? intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent.class)
                : intent.getParcelableExtra(Intent.EXTRA_INTENT);
    }

    private void launchConfirmIntentNow(Intent confirm) {
        synchronized (UPDATE_STATE_LOCK) { pendingInstallConfirmIntent = null; }
        try {
            startActivity(confirm);
        } catch (Throwable firstErr) {
            try {
                confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(confirm);
            } catch (Throwable secondErr) {
                synchronized (UPDATE_STATE_LOCK) { pendingInstallConfirmIntent = confirm; }
                showInstallFallbackDialog("Could not open Android installer: " + secondErr.getMessage());
            }
        }
    }

    static boolean isContextUsableForDialog(Context context) {
        if (context == null) return false;
        return !(context instanceof Activity act) || (!act.isFinishing() && !act.isDestroyed());
    }

    static AlertDialog showTrackedDialog(Context context, AlertDialog dialog) {
        if (dialog == null || !isContextUsableForDialog(context)) return null;
        if (context instanceof RamblerEnhancementsActivity act) act.trackDialog(dialog, null);
        dialog.show();
        return dialog;
    }

    static AlertDialog showTrackedDialog(Context context, AlertDialog.Builder builder) {
        return (builder == null || !isContextUsableForDialog(context)) ? null : showTrackedDialog(context, builder.create());
    }

    void trackDialog(AlertDialog dialog, DialogInterface.OnDismissListener extraOnDismiss) {
        if (dialog == null) return;
        trackedDialogs.add(dialog);
        dialog.setOnDismissListener(d -> {
            trackedDialogs.remove(dialog);
            if (extraOnDismiss != null) extraOnDismiss.onDismiss(d);
        });
    }

    private void dismissAllTrackedDialogs() {
        if (trackedDialogs.isEmpty()) return;
        List<AlertDialog> copy = new ArrayList<>(trackedDialogs);
        trackedDialogs.clear();
        for (AlertDialog dlg : copy) {
            if (dlg != null) {
                try { if (dlg.isShowing()) dlg.dismiss(); } catch (Throwable ignored) {}
            }
        }
    }

    int trackedDialogCountForTesting() { return trackedDialogs.size(); }

    private void dismissUpdateProgressDialog() {
        AlertDialog dlg = activeUpdateProgressDialog;
        activeUpdateProgressDialog = null;
        activeUpdateStatusView = null;
        dismissSafely(dlg);
    }

    private void dismissStripManagerDialog() {
        AlertDialog dlg = activeStripManagerDialog;
        activeStripManagerDialog = null;
        dismissSafely(dlg);
    }

    private static void dismissSafely(AlertDialog dlg) {
        if (dlg != null) {
            try { dlg.dismiss(); } catch (Throwable ignored) {}
        }
    }

    private void showInstallFallbackDialog(String reason) {
        if (!RamblerUiFactory.isUsable(this)) return;
        Intent retryIntent;
        synchronized (UPDATE_STATE_LOCK) { retryIntent = pendingInstallConfirmIntent; }
        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle("Installer needs manual step")
                .setMessage(reason + "\n\nYou can save the SHA-256-verified APK directly to your Downloads folder and tap it to install.")
                .setNegativeButton("Close", null);
        if (retryIntent != null) {
            b.setNeutralButton("Retry Installer", (d, w) -> launchConfirmIntentNow(retryIntent));
        }
        if (lastVerifiedApkFile != null && lastVerifiedApkFile.isFile()) {
            File apk = lastVerifiedApkFile;
            String name = lastVerifiedApkName;
            Context appCtx = appContext();
            b.setPositiveButton("Save to Downloads", (d, w) -> runAsync(() -> {
                try {
                    String saved = RamblerAutoUpdater.saveApkToDownloads(appCtx, apk, name);
                    toastOnMain("Saved verified APK to " + saved + ". Tap it in Files to install.");
                } catch (Throwable err) {
                    toastOnMain("Could not save APK: " + err.getMessage());
                }
            }));
        }
        showTrackedDialog(this, b);
    }

    private void maybeRunAutoUpdateCheck() {
        if (autoUpdateCheckedThisSession || (activeSection != null && !SECTION_UPDATES.equals(activeSection))) return;
        autoUpdateCheckedThisSession = true;
        RamblerAutoUpdater.checkForUpdateAsync(this, false, (latest, newer, err) -> {
            if (RamblerUiFactory.isUsable(this) && latest != null && newer) {
                availableUpdateInfo = latest;
                refreshUi();
            }
        });
    }

    private void triggerManualUpdateCheck() {
        if (checkingForUpdates) {
            showToast("Already checking GitHub for updates...");
            return;
        }
        checkingForUpdates = true;
        refreshUi();
        RamblerAutoUpdater.checkForUpdateAsync(this, true, (latest, newer, err) -> {
            checkingForUpdates = false;
            if (!RamblerUiFactory.isUsable(this)) return;
            if (err != null) {
                refreshUi();
                showToast("Update check failed: " + err);
                return;
            }
            if (latest != null && newer) {
                availableUpdateInfo = latest;
                refreshUi();
                showUpdateAvailableDialog(latest);
            } else {
                availableUpdateInfo = null;
                refreshUi();
                showToast("You're on the latest version (v" + RamblerAutoUpdater.CURRENT_VERSION + ").");
            }
        });
    }

    private void showUpdateAvailableDialog(RamblerAutoUpdater.ReleaseInfo info) {
        if (!RamblerUiFactory.isUsable(this) || info == null) return;
        String sizeLabel = info.apkSizeBytes > 0L
                ? String.format(Locale.US, "%.1f MB", info.apkSizeBytes / (1024.0 * 1024.0))
                : "APK";
        String tipSize = info.apkSizeBytes > 0L ? (sizeLabel + " ") : "";
        String msg = "Installed: v" + RamblerAutoUpdater.CURRENT_VERSION
                + "\nLatest: " + info.tagName + " (" + sizeLabel + ", SHA-256 verified)\n\n"
                + "Tip: After tapping Update (or 'Install without scanning'), Android typically takes 20–30 seconds to verify and install this "
                + tipSize + "keyboard package in the background. Please wait — it will finish automatically.\n\n"
                + info.notesPreview;
        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle("Update available: " + info.tagName)
                .setMessage(msg)
                .setNegativeButton("Later", null);
        if (info.hasDirectApk()) {
            b.setPositiveButton("Download & Update", (d, w) -> startInAppUpdateDownload(info));
        } else if (!info.htmlUrl.isEmpty()) {
            b.setPositiveButton("Open GitHub", (d, w) -> openUrl(info.htmlUrl, null));
        }
        showTrackedDialog(this, b);
    }

    private void startInAppUpdateDownload(RamblerAutoUpdater.ReleaseInfo info) {
        if (info == null) return;
        if (!RamblerAutoUpdater.canRequestPackageInstalls(this)) {
            showTrackedDialog(this, new AlertDialog.Builder(this)
                    .setTitle("Allow in-app updates")
                    .setMessage("Android requires allowing 'Install unknown apps' once for Rambler Bangla so updates can install in 1 tap without leaving the app.")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Open permission", (d, w) -> {
                        try { RamblerAutoUpdater.openUnknownAppSourcesSettings(this); }
                        catch (Throwable err) { showToast("Could not open permission screen."); }
                    }));
            return;
        }
        AtomicBoolean cancelFlag = new AtomicBoolean(false);
        String initialStatus = "Downloading " + info.tagName + " and verifying SHA-256...";
        int generation;
        String existingStatus = null;
        boolean existingStaging = false;
        synchronized (UPDATE_STATE_LOCK) {
            if (activeUpdateTag != null) {
                existingStatus = activeUpdateStatusText != null ? activeUpdateStatusText : ("Downloading " + activeUpdateTag + "...");
                existingStaging = activeUpdateStaging;
                generation = activeUpdateGeneration;
            } else {
                generation = ++activeUpdateGeneration;
                activeUpdateTag = info.tagName;
                activeUpdateStatusText = initialStatus;
                activeUpdateStaging = false;
                activeCancelFlag = cancelFlag;
                activeUpdateError = null;
                pendingFallbackMessage = null;
                pendingInstallReady = false;
            }
        }
        if (existingStatus != null) {
            showOrUpdateProgressDialog(existingStatus, existingStaging);
            return;
        }
        showOrUpdateProgressDialog(initialStatus, false);
        runInAppUpdateDownload(appContext(), info, cancelFlag, generation);
    }

    private static void runInAppUpdateDownload(
            Context appCtx, RamblerAutoUpdater.ReleaseInfo info, AtomicBoolean cancelFlag, int generation) {
        RamblerAutoUpdater.downloadAndVerifyAsync(appCtx, info, cancelFlag, new RamblerAutoUpdater.DownloadCallback() {
            @Override
            public void onProgress(int percent, long downloadedBytes, long totalBytes) {
                double dlMb = downloadedBytes / (1024.0 * 1024.0);
                String status = (totalBytes > 0L && percent >= 0)
                        ? String.format(Locale.US, "Downloading %s... %d%% (%.1f / %.1f MB)", info.tagName, percent, dlMb, totalBytes / (1024.0 * 1024.0))
                        : String.format(Locale.US, "Downloading %s... %.1f MB", info.tagName, dlMb);
                synchronized (UPDATE_STATE_LOCK) {
                    if (activeUpdateGeneration != generation || cancelFlag.get()) return;
                    activeUpdateStatusText = status;
                }
                dispatchUpdateStateToActiveActivity();
            }

            @Override
            public void onReadyToInstall(File verifiedApk, String sha256Hex) {
                beginInstallStaging(appCtx, info.apkName, verifiedApk, sha256Hex, cancelFlag, generation);
            }

            @Override
            public void onError(String message) {
                synchronized (UPDATE_STATE_LOCK) {
                    if (activeUpdateGeneration != generation || cancelFlag.get()) return;
                    clearActiveUpdateStateLocked();
                    activeUpdateError = "Update failed: " + message;
                }
                dispatchUpdateStateToActiveActivity();
            }
        });
    }

    static void beginInstallStaging(
            Context appCtx, String apkName, File verifiedApk, String sha256Hex,
            AtomicBoolean cancelFlag, int generation) {
        synchronized (UPDATE_STATE_LOCK) {
            if (activeUpdateGeneration != generation || (cancelFlag != null && cancelFlag.get())) return;
            activeUpdateStaging = true;
            pendingInstallReady = true;
            activeUpdateStatusText = "SHA-256 verified!\nPreparing Android installer... 0%";
        }
        lastVerifiedApkFile = verifiedApk;
        lastVerifiedApkName = apkName;
        dispatchUpdateStateToActiveActivity();

        RamblerAutoUpdater.launchPackageInstallerAsync(appCtx, verifiedApk, sha256Hex,
                new RamblerAutoUpdater.InstallStageCallback() {
                    @Override
                    public void onStageProgress(int percent) {
                        synchronized (UPDATE_STATE_LOCK) {
                            if (activeUpdateGeneration != generation) return;
                            activeUpdateStaging = true;
                            activeUpdateStatusText = "SHA-256 verified!\nPreparing Android installer... " + percent + "%";
                        }
                        dispatchUpdateStateToActiveActivity();
                    }

                    @Override
                    public void onCommitted(int sessionId) {
                        synchronized (UPDATE_STATE_LOCK) {
                            if (activeUpdateGeneration != generation) return;
                            activeUpdateStaging = true;
                            activeUpdateStatusText = "Opening Android Update confirmation...\n\n"
                                    + "After tapping Update, please allow ~20–30 seconds for Android to finish updating the keyboard.";
                        }
                        dispatchUpdateStateToActiveActivity();
                        appMainHandler().postDelayed(() -> {
                            boolean timedOut = false;
                            synchronized (UPDATE_STATE_LOCK) {
                                if (activeUpdateGeneration == generation && activeUpdateTag != null && pendingInstallConfirmIntent == null) {
                                    clearActiveUpdateStateLocked();
                                    pendingFallbackMessage = "Android did not open the update confirmation sheet within 10 seconds.";
                                    timedOut = true;
                                }
                            }
                            if (timedOut) dispatchUpdateStateToActiveActivity();
                        }, 10_000L);
                    }

                    @Override
                    public void onStageError(String message) {
                        synchronized (UPDATE_STATE_LOCK) {
                            if (activeUpdateGeneration != generation) return;
                            clearActiveUpdateStateLocked();
                            pendingFallbackMessage = "Could not prepare Android installer: " + message;
                        }
                        dispatchUpdateStateToActiveActivity();
                    }
                });
    }

    private static void clearActiveUpdateStateLocked() {
        activeUpdateTag = null;
        activeUpdateStatusText = null;
        activeUpdateStaging = false;
        activeCancelFlag = null;
        pendingInstallReady = false;
    }

    private static Handler appMainHandler() {
        Handler handler = appMainHandler;
        if (handler == null) {
            synchronized (UPDATE_STATE_LOCK) {
                handler = appMainHandler;
                if (handler == null) {
                    handler = new Handler(Looper.getMainLooper());
                    appMainHandler = handler;
                }
            }
        }
        return handler;
    }

    private static void dispatchUpdateStateToActiveActivity() {
        appMainHandler().post(() -> {
            RamblerEnhancementsActivity activity = activeActivityRef.get();
            if (RamblerUiFactory.isUsable(activity)) activity.syncUpdateUiState(false);
        });
    }

    private void showOrUpdateProgressDialog(String statusText, boolean staging) {
        if (!RamblerUiFactory.isUsable(this)) return;
        String safeStatus = statusText == null ? "" : statusText;
        AlertDialog existing = activeUpdateProgressDialog;
        if (existing != null && existing.isShowing() && activeUpdateStatusView != null) {
            activeUpdateStatusView.setText(safeStatus);
            Button cancelBtn = existing.getButton(AlertDialog.BUTTON_NEGATIVE);
            if (cancelBtn != null) cancelBtn.setEnabled(!staging);
            return;
        }
        TextView statusView = new TextView(this);
        statusView.setPadding(dp(24), dp(16), dp(24), dp(8));
        statusView.setText(safeStatus);
        AlertDialog progressDialog = new AlertDialog.Builder(this)
                .setTitle("Updating Rambler Bangla")
                .setView(statusView)
                .setCancelable(false)
                .setNegativeButton("Cancel", (d, w) -> cancelActiveUpdateDownload())
                .create();
        dismissUpdateProgressDialog();
        activeUpdateProgressDialog = progressDialog;
        activeUpdateStatusView = statusView;
        trackDialog(progressDialog, null);
        progressDialog.show();
        Button cancelBtn = progressDialog.getButton(AlertDialog.BUTTON_NEGATIVE);
        if (cancelBtn != null) cancelBtn.setEnabled(!staging);
    }

    private void cancelActiveUpdateDownload() {
        AtomicBoolean flagToCancel;
        synchronized (UPDATE_STATE_LOCK) {
            if (activeUpdateStaging) return;
            flagToCancel = activeCancelFlag;
            activeUpdateGeneration++;
            clearActiveUpdateStateLocked();
        }
        RamblerAutoUpdater.cancelDownload(flagToCancel);
        dismissUpdateProgressDialog();
        showToast("Update download cancelled.");
    }

    private void syncUpdateUiState(boolean launchPendingConfirm) {
        if (!RamblerUiFactory.isUsable(this)) return;
        String statusText, errorMsg = null, fallbackMsg = null;
        boolean staging;
        synchronized (UPDATE_STATE_LOCK) {
            statusText = activeUpdateTag != null ? activeUpdateStatusText : null;
            staging = activeUpdateStaging;
            if (isActivityResumed) {
                errorMsg = activeUpdateError;
                activeUpdateError = null;
                fallbackMsg = pendingFallbackMessage;
                pendingFallbackMessage = null;
            }
        }
        if (statusText != null) showOrUpdateProgressDialog(statusText, staging);
        else dismissUpdateProgressDialog();
        if (errorMsg != null) showToast(errorMsg);
        if (fallbackMsg != null) showInstallFallbackDialog(fallbackMsg);
        if (launchPendingConfirm) {
            Intent confirm = consumePendingInstallConfirmIntent();
            if (confirm != null) {
                mainHandler.post(() -> {
                    if (isActivityResumed && RamblerUiFactory.isUsable(this)) {
                        launchConfirmIntentNow(confirm);
                    } else {
                        synchronized (UPDATE_STATE_LOCK) {
                            if (pendingInstallConfirmIntent == null) pendingInstallConfirmIntent = confirm;
                        }
                    }
                });
            }
        }
    }

    static Intent consumePendingInstallConfirmIntent() {
        synchronized (UPDATE_STATE_LOCK) {
            Intent confirm = pendingInstallConfirmIntent;
            pendingInstallConfirmIntent = null;
            return confirm;
        }
    }

    static void setPendingInstallConfirmIntentForTesting(Intent confirm) {
        synchronized (UPDATE_STATE_LOCK) { pendingInstallConfirmIntent = confirm; }
    }

    static int seedActiveUpdateForTesting(String tag, String statusText, boolean staging, AtomicBoolean cancelFlag) {
        synchronized (UPDATE_STATE_LOCK) {
            int gen = ++activeUpdateGeneration;
            activeUpdateTag = tag;
            activeUpdateStatusText = statusText;
            activeUpdateStaging = staging;
            activeCancelFlag = cancelFlag;
            activeUpdateError = null;
            pendingFallbackMessage = null;
            pendingInstallReady = staging;
            return gen;
        }
    }

    static boolean isUpdateActiveForTesting() { synchronized (UPDATE_STATE_LOCK) { return activeUpdateTag != null; } }
    static boolean isUpdateStagingForTesting() { synchronized (UPDATE_STATE_LOCK) { return activeUpdateStaging; } }
    static String pendingFallbackMessageForTesting() { synchronized (UPDATE_STATE_LOCK) { return pendingFallbackMessage; } }

    static void resetOtaStateForTesting() {
        synchronized (UPDATE_STATE_LOCK) {
            activeUpdateGeneration++;
            clearActiveUpdateStateLocked();
            activeUpdateError = null;
            pendingFallbackMessage = null;
            pendingInstallConfirmIntent = null;
        }
        lastVerifiedApkFile = null;
        lastVerifiedApkName = null;
        availableUpdateInfo = null;
        activeActivityRef = new WeakReference<>(null);
    }

    // -------------------------------------------------------------------------
    // Predictive Back, Activity Result & Permissions
    // -------------------------------------------------------------------------

    private void syncPredictiveBackCallback() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        try {
            if (navigator.canGoBack()) {
                if (backInvokedCallback == null) {
                    android.window.OnBackInvokedCallback cb = () -> { if (!navigateBackInActivity()) finish(); };
                    getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                            android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb);
                    backInvokedCallback = cb;
                }
            } else {
                unregisterPredictiveBackCallback();
            }
        } catch (Throwable ignored) {
        }
    }

    private void unregisterPredictiveBackCallback() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        Object cb = backInvokedCallback;
        backInvokedCallback = null;
        if (cb instanceof android.window.OnBackInvokedCallback bic) {
            try { getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(bic); } catch (Throwable ignored) {}
        }
    }

    private boolean navigateBackInActivity() {
        if (!navigator.navigateBack()) {
            syncPredictiveBackCallback();
            return false;
        }
        activeSection = navigator.current();
        syncPredictiveBackCallback();
        setTitle(titleForSection(activeSection));
        refreshUi(true);
        return true;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (!navigateBackInActivity()) super.onBackPressed();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item != null && item.getItemId() == android.R.id.home) {
            if (!navigateBackInActivity()) finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            pendingExportKind = null;
            return;
        }
        Uri uri = data.getData();
        if (requestCode == REQ_IMPORT_WORDS) {
            runAsync(() -> {
                BoundedReadResult read = readTextFromUri(uri);
                if (read.tooLarge) { toastOnMain(SAF_FILE_TOO_LARGE_MSG); return; }
                if (read.readError) { toastOnMain("Could not read selected file."); return; }
                LinkedHashSet<String> words = RamblerMuseStatsBridge.parseWordList(read.content);
                if (words.isEmpty()) { toastOnMain("No valid words found to import."); return; }
                addWordsToDictionaryOnWorker(words, " to Rambler voice dictionary.",
                        "Rambler dictionary isn't ready yet. Dictate once and try again.");
            });
        } else if (requestCode == REQ_EXPORT_WORDS) {
            pendingExportKind = null;
            runAsync(() -> {
                List<String> words = RamblerMuseStatsBridge.readWords(this);
                if (words == null) { toastOnMain("Dictionary not ready yet. Dictate once first."); return; }
                if (words.isEmpty()) { toastOnMain("Voice dictionary is empty."); return; }
                boolean ok = writeTextToUri(uri, RamblerMuseStatsBridge.formatExportText(words));
                toastOnMain(ok ? "Exported Rambler voice dictionary." : "Failed to write export file.");
            });
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_CONTACTS_PERMISSION) {
            boolean granted = grantResults != null && grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED;
            if (granted) syncContactsNow();
            else { showToast("Contacts permission not granted."); refreshUi(); }
        }
    }

    static String normalizeSection(String section) {
        if (section == null || section.isEmpty()) return null;
        if (SECTION_CONTACTS.equals(section)) return SECTION_DICTIONARY;
        return switch (section) {
            case SECTION_BANGLA, SECTION_AI_ENGINE, SECTION_PLAYGROUND, SECTION_WAVEFORM,
                    SECTION_VOICE_ORB, SECTION_CUSTOM_INSTRUCTIONS, SECTION_BEHAVIOR,
                    SECTION_PRODUCTIVITY, SECTION_DICTIONARY, SECTION_HISTORY,
                    SECTION_HISTORY_LIST, SECTION_PERSONALIZED_STRIP, SECTION_UPDATES -> section;
            default -> null;
        };
    }

    static String titleForSection(String section) {
        String normalized = normalizeSection(section);
        if (normalized == null) return "Rambler Enhancements";
        return switch (normalized) {
            case SECTION_BANGLA -> "Rambler Bangla (engine & modes)";
            case SECTION_AI_ENGINE -> "Optional Cloud AI (API Key)";
            case SECTION_PLAYGROUND -> "Live Dictation Playground";
            case SECTION_WAVEFORM -> "Waveform animation (Hex)";
            case SECTION_VOICE_ORB -> "Floating Voice Toolbar";
            case SECTION_CUSTOM_INSTRUCTIONS -> "Instructions & app rules";
            case SECTION_BEHAVIOR -> "Dictation & reliability";
            case SECTION_PRODUCTIVITY -> "Voice actions, snippets & replace";
            case SECTION_DICTIONARY -> "Voice dictionary & contacts";
            case SECTION_HISTORY -> "Dictation stats & history";
            case SECTION_HISTORY_LIST -> "Dictation history";
            case SECTION_PERSONALIZED_STRIP -> "Personalized strip (@, /, #, emails)";
            case SECTION_UPDATES -> "App updates";
            default -> "Rambler Enhancements";
        };
    }

    private void openSection(String section) {
        if (!navigator.navigateTo(section)) return;
        activeSection = navigator.current();
        syncPredictiveBackCallback();
        setTitle(titleForSection(activeSection));
        refreshUi(true);
        if (SECTION_UPDATES.equals(activeSection)) {
            autoUpdateCheckedThisSession = false;
            maybeRunAutoUpdateCheck();
        }
    }

    String getActiveSectionForTesting() { return activeSection; }
    ScrollView getRootScrollViewForTesting() { return rootScrollView; }
    void openSectionForTesting(String section) { openSection(section); }
    void refreshUiForTesting(boolean resetScroll) { refreshUi(resetScroll); }
    private void refreshUi() { refreshUi(false); }

    private void refreshUi(boolean resetScroll) {
        if (contentContainer == null || !RamblerUiFactory.isUsable(this)) return;
        int savedScrollY = resetScroll ? 0
                : (pendingRestoreScrollY > 0 ? pendingRestoreScrollY
                        : (rootScrollView != null ? rootScrollView.getScrollY() : 0));
        pendingRestoreScrollY = 0;
        historyListRefreshCallback = null;
        contentContainer.removeAllViews();

        if (activeSection == null || !isSectionAvailable(activeSection)) {
            buildHubScreen();
        } else {
            switch (activeSection) {
                case SECTION_BANGLA -> buildBanglaSection();
                case SECTION_AI_ENGINE -> buildAiEngineSection();
                case SECTION_PLAYGROUND -> RamblerPlaygroundSection.build(this, contentContainer, playgroundState, mainHandler);
                case SECTION_WAVEFORM -> buildWaveformSection();
                case SECTION_VOICE_ORB -> buildVoiceOrbSection();
                case SECTION_CUSTOM_INSTRUCTIONS -> buildCustomInstructionsSection();
                case SECTION_BEHAVIOR -> buildDictationBehaviorSection();
                case SECTION_PRODUCTIVITY -> buildProductivitySection();
                case SECTION_DICTIONARY -> buildDictionaryAndContactsSection();
                case SECTION_HISTORY -> buildHistorySection();
                case SECTION_HISTORY_LIST -> buildHistoryListSection();
                case SECTION_PERSONALIZED_STRIP -> buildPersonalizedStripSection();
                case SECTION_UPDATES -> buildUpdatesSection();
                default -> buildHubScreen();
            }
        }

        if (rootScrollView != null) {
            ScrollView sv = rootScrollView;
            if (resetScroll) {
                sv.scrollTo(0, 0);
                sv.post(() -> sv.scrollTo(0, 0));
            } else if (savedScrollY > 0) {
                sv.scrollTo(0, savedScrollY);
                sv.post(() -> sv.scrollTo(0, savedScrollY));
            }
        }
    }

    // -------------------------------------------------------------------------
    // Hub Screen & Search
    // -------------------------------------------------------------------------

    private void buildHubScreen() {
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(this);
        RamblerUiFactory.SearchBarViews search = RamblerUiFactory.searchBar(
                this, "Search settings…", hubSearchQuery, "Clear", pal, null);
        search.input.setTag(TAG_HUB_SEARCH_INPUT);
        search.actionBtn.setTag(TAG_HUB_SEARCH_CLEAR);
        search.actionBtn.setOnClickListener(v -> search.input.setText(""));
        contentContainer.addView(search.container, RamblerUiFactory.matchWrap(this, 0, 10));

        LinearLayout searchResultsBox = RamblerUiFactory.col(this);
        searchResultsBox.setTag(TAG_HUB_SEARCH_RESULTS);
        contentContainer.addView(searchResultsBox, RamblerUiFactory.matchWrap());

        LinearLayout hubBodyBox = RamblerUiFactory.col(this);
        hubBodyBox.setTag(TAG_HUB_BODY);
        contentContainer.addView(hubBodyBox, RamblerUiFactory.matchWrap());

        LinearLayout prev = contentContainer;
        contentContainer = hubBodyBox;
        try { buildHubBodyContent(); } finally { contentContainer = prev; }

        Runnable applyFilter = () -> {
            String query = hubSearchQuery == null ? "" : hubSearchQuery.trim();
            boolean hasQuery = !query.isEmpty();
            search.actionBtn.setVisibility(hasQuery ? View.VISIBLE : View.GONE);
            hubBodyBox.setVisibility(hasQuery ? View.GONE : View.VISIBLE);
            searchResultsBox.setVisibility(hasQuery ? View.VISIBLE : View.GONE);
            searchResultsBox.removeAllViews();
            if (!hasQuery) return;
            List<SettingsSearchEntry> matches = searchSettings(query);
            if (matches.isEmpty()) {
                TextView empty = RamblerUiFactory.text(this, "No settings match \"" + query + "\".", 13f, pal.secondary, false);
                empty.setPadding(dp(6), dp(12), dp(6), dp(12));
                searchResultsBox.addView(empty);
                return;
            }
            for (SettingsSearchEntry entry : matches) {
                LinearLayout card = RamblerUiFactory.addSettingsRow(
                        this, searchResultsBox, entry.title, entry.summary, titleForSection(entry.section), true,
                        () -> { hubSearchQuery = ""; openSection(entry.section); });
                card.setTag(entry.section);
            }
        };
        RamblerUiFactory.onTextChanged(search.input, text -> { hubSearchQuery = text; applyFilter.run(); });
        applyFilter.run();
    }

    private void buildHubBodyContent() {
        RamblerAutoUpdater.ReleaseInfo pendingUpdate = availableUpdateInfo;
        boolean hasNewerUpdate = pendingUpdate != null
                && RamblerAutoUpdater.isNewerVersion(pendingUpdate.tagName, RamblerAutoUpdater.CURRENT_VERSION);
        if (hasNewerUpdate) {
            addRow("App update available (" + pendingUpdate.tagName + ")",
                    "SHA-256-verified release ready — tap to view notes and update.",
                    "Update", true, () -> showUpdateAvailableDialog(pendingUpdate));
        }
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            contentContainer.addView(
                    RamblerStatsCardView.buildCard(this, true, () -> openSection(SECTION_HISTORY), this::refreshUi),
                    RamblerUiFactory.matchWrap(this, 0, 10));
        }

        // Group 1: Bangla & voice engine
        addSectionHeader("Bangla & voice engine");
        if (isSectionAvailable(SECTION_BANGLA)) {
            boolean enabled = GboardRamblerScriptFixSettings.isEnabled(this);
            int converted = GboardRamblerScriptFixSettings.getConvertedCount(this);
            String base = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC
                    ? "3-keyboard modes, ITN & auto-punctuation" : "Lite Bangla script policy";
            addRow("Rambler Bangla (engine & modes)",
                    converted > 0 ? (base + " · " + converted + " converted") : base,
                    enabled ? "ON" : "OFF", true, () -> openSection(SECTION_BANGLA));
        }
        if (isSectionAvailable(SECTION_VOICE_ORB)) {
            boolean floatingOn = RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(this);
            String orientation = RamblerEnhancementsSettings.readFloatingToolbarOrientation(this);
            boolean shrunk = RamblerEnhancementsSettings.readFloatingToolbarShrunk(this);
            boolean voiceCmdsOn = RamblerEnhancementsSettings.readVoiceControlCommandsEnabled(this);
            String badge = !floatingOn ? "Off"
                    : (shrunk ? (voiceCmdsOn ? "Orb · Voice Cmds" : "Orb")
                            : (RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL.equals(orientation) ? "Horizontal" : "Vertical"));
            addRow("Floating Voice Toolbar & Orb",
                    "Movable pill, circular orb, radial wheel & live voice commands",
                    badge, true, () -> openSection(SECTION_VOICE_ORB));
        }
        if (RamblerDynamicConfig.FEATURE_WAVEFORM) {
            RamblerWaveformSettings.SettingsSnapshot snap =
                    RamblerWaveformSettings.snapshotFromPreferences(RamblerWaveformSettings.preferencesOrNull(this));
            boolean hexOn = !snap.isGboardDefault();
            addRow("Waveform animation (Hex)",
                    hexOn ? (displayColor(snap.getListeningColorValue(), false) + " · Processing: " + displayProcessing(snap.getProcessingStyle()))
                            : "Using Gboard stock light bar",
                    displayListening(snap.getListeningStyle()), true, () -> openSection(SECTION_WAVEFORM));
        }
        addRow("Live Dictation Playground", "Test Bangla modes live with stage trace & Fix & Learn",
                "Test", true, () -> openSection(SECTION_PLAYGROUND));

        // Group 2: Dictation rules & automation
        if (isSectionAvailable(SECTION_CUSTOM_INSTRUCTIONS) || isSectionAvailable(SECTION_BEHAVIOR)) {
            addSectionHeader("Dictation rules & automation");
        }
        if (RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS) {
            String defInstr = RamblerMuseStatsBridge.readCustomInstruction(this).trim();
            int rules = RamblerCustomInstructionRules.readRules(this).size();
            int localeRules = RamblerCustomInstructionRules.readLocaleRules(this).size();
            int disabled = RamblerCustomInstructionRules.readDisabledApps(this).size();
            int total = rules + localeRules;
            String badge = total > 0 ? plural(total, "rule", "rules") : (defInstr.isEmpty() ? "Empty" : "Default");
            String summary = (defInstr.isEmpty() ? "No default" : "Default set")
                    + " · " + plural(rules, "app", "apps")
                    + (localeRules == 0 ? "" : (" · " + localeRules + " lang"))
                    + (disabled == 0 ? "" : (" · " + disabled + " off"));
            addRow("Instructions & app rules", summary, badge, true, () -> openSection(SECTION_CUSTOM_INSTRUCTIONS));
        }
        if (isSectionAvailable(SECTION_BEHAVIOR)) {
            List<String> parts = new ArrayList<>();
            if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
                parts.add("Cursor " + (RamblerEnhancementsSettings.readCursorEditingEnabled(this) ? "ON" : "OFF"));
                if (RamblerEnhancementsSettings.readAppendOnly(this)) parts.add("Append-only");
            }
            if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
                if (RamblerEnhancementsSettings.readDictationSoundsEnabled(this)) {
                    parts.add("Sounds " + RamblerDictationSounds.displayStyleName(
                            RamblerEnhancementsSettings.readDictationSoundsStyle(this)));
                } else if (RamblerEnhancementsSettings.readDictationHapticsEnabled(this)) {
                    parts.add("Haptics ON");
                }
                if (RamblerEnhancementsSettings.readAutoParallelRetryEnabled(this)) parts.add("Retry ON");
            }
            int autoStopSec = RamblerEnhancementsSettings.readRamblerAutoStopSeconds(this);
            if (autoStopSec > 0) parts.add("Auto-stop " + autoStopSec + "s");
            String badge = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                    ? RamblerTextPipeline.formatDurationBadge(RamblerEnhancementsSettings.readMaxSessionSeconds(this))
                    : "Configure";
            addRow("Dictation & reliability",
                    parts.isEmpty() ? "Haptics, sounds, auto-stop & triggers" : String.join(" · ", parts),
                    badge, true, () -> openSection(SECTION_BEHAVIOR));
        }
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            boolean sendOn = RamblerEnhancementsSettings.readVoiceSendEnabled(this);
            boolean searchOn = RamblerEnhancementsSettings.readVoiceSearchEnabled(this);
            int autoSearchAppCount = RamblerEnhancementsSettings.readAutoSearchApps(this).size();
            boolean autoSearchActive = RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(this) && autoSearchAppCount > 0;
            int snippetCount = RamblerTextPipeline.readSnippets(this).size();
            int replaceCount = RamblerTextPipeline.readReplaceRules(this).size();
            String badge = autoSearchActive && sendOn ? "Auto-search · Send"
                    : autoSearchActive ? ("Auto-search (" + autoSearchAppCount + ")")
                    : sendOn && searchOn ? "Send · Search"
                    : sendOn ? "Send ON"
                    : searchOn ? "Search ON"
                    : (snippetCount + replaceCount > 0 ? plural(snippetCount + replaceCount, "rule", "rules") : "Off");
            String summary = plural(snippetCount, "snippet", "snippets") + " · " + replaceCount + " replace"
                    + (sendOn ? " · Send ON" : "")
                    + (autoSearchActive ? (" · Auto-search (" + autoSearchAppCount + ")") : "");
            addRow("Voice actions, spoken snippets & replace", summary, badge, true, () -> openSection(SECTION_PRODUCTIVITY));
        }

        // Group 3: Vocabulary & history
        if (isSectionAvailable(SECTION_DICTIONARY) || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            addSectionHeader("Vocabulary & history");
        }
        if (isSectionAvailable(SECTION_DICTIONARY)) {
            List<String> parts = new ArrayList<>();
            String badge = "Manage";
            if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) {
                ensureDictWordsLoadedAsync(false);
                parts.add("Dictionary " + (RamblerEnhancementsSettings.readUseDictionaryWords(this) ? "ON" : "OFF"));
                if (!dictWordsLoaded) {
                    parts.add("Loading…");
                    badge = "…";
                } else if (cachedDictWords == null) {
                    parts.add("Store pending");
                } else {
                    badge = plural(cachedDictWords.size(), "word", "words");
                    parts.add(badge);
                }
            }
            if (RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
                int seeded = RamblerContactsRuntime.readSeededCount(this);
                parts.add(seeded + " contacts");
                if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) badge = seeded + " synced";
            }
            addRow("Voice dictionary & contacts", String.join(" · ", parts), badge, true, () -> openSection(SECTION_DICTIONARY));
        }
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            boolean histOn = RamblerEnhancementsSettings.readHistoryEnabled(this);
            int count = RamblerTextPipeline.readHistory(this).size();
            addRow("Dictation stats & history",
                    (histOn ? "History ON" : "History OFF") + " · On-device WPM, time saved & recent dictations",
                    count + " saved", true, () -> openSection(SECTION_HISTORY));
        }

        // Group 4: About & updates
        addSectionHeader("About & updates");
        addRow("App updates",
                hasNewerUpdate ? ("Update " + pendingUpdate.tagName + " ready to install")
                        : "Check GitHub Releases for verified updates",
                hasNewerUpdate ? ("Update " + pendingUpdate.tagName) : ("v" + RamblerAutoUpdater.CURRENT_VERSION),
                true, () -> openSection(SECTION_UPDATES));
        addRow("Help & feedback", "Report an issue or request a feature on GitHub", "GitHub", true, this::openGitHubIssues);
        addFooterNote("Rambler Bangla v" + RamblerAutoUpdater.CURRENT_VERSION + " — by muhib-karim (GPLv3)", 10);
    }

    private void openGitHubIssues() {
        openUrl(GITHUB_ISSUES_URL, "Open " + GITHUB_ISSUES_URL);
    }

    private void openUrl(String url, String fallbackToast) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Throwable err) {
            if (fallbackToast != null) showToast(fallbackToast);
        }
    }

    // -------------------------------------------------------------------------
    // Updates, Bangla & Cloud AI Sections
    // -------------------------------------------------------------------------

    private void buildUpdatesSection() {
        addSectionHeader("GitHub Releases auto-updater");
        addToggleRow("Auto-check for updates",
                "Automatically checks muhib-karim/Rambler-Bangla on GitHub Releases (at most once every 12h when opening Settings). Downloads are SHA-256 verified before 1-tap install.",
                RamblerEnhancementsSettings.readAutoCheckUpdates(this),
                checked -> {
                    RamblerEnhancementsSettings.writeAutoCheckUpdates(this, checked);
                    if (checked) triggerManualUpdateCheck(); else refreshUi();
                });
        RamblerAutoUpdater.ReleaseInfo pending = availableUpdateInfo;
        boolean hasNewer = pending != null && RamblerAutoUpdater.isNewerVersion(pending.tagName, RamblerAutoUpdater.CURRENT_VERSION);
        String latestSeen = RamblerEnhancementsSettings.readLatestSeenTag(this);
        String badge = checkingForUpdates ? "Checking..."
                : (hasNewer ? ("Update " + pending.tagName) : ("v" + RamblerAutoUpdater.CURRENT_VERSION));
        String summary = checkingForUpdates
                ? "Checking GitHub Releases for a newer Rambler Bangla build..."
                : (hasNewer
                        ? ("New release ready (" + pending.tagName + "). Tap to download, verify SHA-256, and update in-place.")
                        : ("Installed: v" + RamblerAutoUpdater.CURRENT_VERSION
                                + (latestSeen != null && !latestSeen.isEmpty() ? " · Latest checked: " + latestSeen : "")
                                + ". Tap to check GitHub Releases now."));
        addRow("Check for updates now", summary, badge, true, () -> {
            if (hasNewer) showUpdateAvailableDialog(pending); else triggerManualUpdateCheck();
        });
        addRow("Help & feedback", "Report an issue or request a feature on GitHub", "GitHub", true, this::openGitHubIssues);
        addFooterNote("Updates download exclusively from github.com/" + RamblerAutoUpdater.REPO_SLUG
                + " and verify SHA256SUMS.txt before handing off to Android's installer.\n\n"
                + "Note: Because Rambler Bangla is an ~89 MB full keyboard package, Android typically takes 20–30 seconds after you tap Update (and 'Install without scanning' if prompted) to verify and complete the update in the background. Please wait — your keyboard will refresh automatically.", 10);
    }

    private void buildBanglaSection() {
        addSectionHeader("Bengali script & voice engine");
        boolean enabled = GboardRamblerScriptFixSettings.isEnabled(this);
        addToggle("Bangla script correction (3-keyboard modes)",
                "বাংলা = 100% Bangla Unicode (with loanwords) · abc → বাংলা = Mixed Bangla + English inside the same sentence · English (US) = English / phonetic Latin only. Preserves #hashtags, @handles, URLs, and emails.",
                enabled, v -> GboardRamblerScriptFixSettings.setEnabled(this, v));
        addToggle("Bengali numerals (০-৯) on Bangla keyboard",
                "Convert spoken numbers and percentages (e.g. 100% → ১০০%) to Bengali digits on the native বাংলা keyboard. URLs, emails, handles, and times like 10:30am stay ASCII.",
                GboardRamblerScriptFixSettings.isBanglaDigitsEnabled(this),
                v -> GboardRamblerScriptFixSettings.setBanglaDigitsEnabled(this, v));
        addToggle("Spoken Bangla ITN (numbers, currency & dates)",
                "Normalizes spoken Bengali number phrases, taka amounts, percentages, and dates (e.g. \"পাঁচশো টাকা\") into clean numerals while keeping URLs and handles untouched.",
                RamblerEnhancementsSettings.readBanglaItnEnabled(this),
                v -> RamblerEnhancementsSettings.writeBanglaItnEnabled(this, v));

        String autoPunctMode = RamblerEnhancementsSettings.readAutoPunctuationMode(this);
        boolean effectiveAutoPunct = RamblerEnhancementsSettings.readAutoPunctuationEnabled(this)
                && !RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_OFF.equals(autoPunctMode);
        addToggle("Auto-punctuation (smart dari & questions)",
                "Automatically restores Bengali dari (।) or question marks (?) when a dictated sentence finishes without ending punctuation (skipped in search bars and sensitive fields).",
                effectiveAutoPunct, checked -> {
                    RamblerEnhancementsSettings.writeAutoPunctuationEnabled(this, checked);
                    if (checked && RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_OFF.equals(
                            RamblerEnhancementsSettings.readAutoPunctuationMode(this))) {
                        RamblerEnhancementsSettings.writeAutoPunctuationMode(this, RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_SMART);
                    }
                });
        if (effectiveAutoPunct) {
            addRow("Auto-punctuation style", describeAutoPunctuationMode(autoPunctMode),
                    displayAutoPunctuationMode(autoPunctMode), true, () -> showAutoPunctuationModeDialog(autoPunctMode));
        }
        addToggle("Also mix Bangla on English (US) keyboard",
                "Off by default so English (US) stays 100% English / phonetic Latin even when you speak Bangla. Turn ON only if you want English (US) to also convert Bangla into Bengali script.",
                GboardRamblerLayoutPair.isToggleOn(this), v -> GboardRamblerLayoutPair.setToggleOn(this, v));

        addSectionHeader("Status");
        String activeLayers = "Active mode: " + GboardRamblerScriptFix.activeModeSummary() + "\n"
                + (RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT ? "Lite prompt policy: ACTIVE\n" : "Lite prompt policy: not patched\n")
                + (RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC
                        ? "3-Mode Phonetic + Mixed + Context LM engine: ACTIVE\n" + GboardRamblerScriptFix.activeEngineMetricsSummary() + "\n"
                        : "Phonetic engine: not patched\n")
                + "Converted voice commits: " + GboardRamblerScriptFixSettings.getConvertedCount(this);
        addRow("Active Bangla layers", activeLayers, enabled ? "Active" : "Paused", false, null);
        boolean cloudAiActive = RamblerEnhancementsSettings.readByokCleanupEnabled(this)
                || RamblerEnhancementsSettings.readDirectAsrEnabled(this);
        addRow("Optional Cloud AI (API Key)",
                "Not needed for offline Bangla. Only open this if you want to plug in your own Gemini or OpenAI/Whisper API key.",
                cloudAiActive ? "Active" : "Off", true, () -> openSection(SECTION_AI_ENGINE));
    }

    private void buildAiEngineSection() {
        addRow("Offline Bangla is already active",
                "All built-in Bangla & Bangladeshi speech improvements run offline automatically. You do not need anything on this screen unless you have your own Gemini or OpenAI/Whisper API key.",
                null, false, null);

        addSectionHeader("AI text polish (optional)");
        boolean byokOn = RamblerEnhancementsSettings.readByokCleanupEnabled(this);
        addToggle("Polish Bangla with AI after typing",
                "Types offline Bangla immediately, then asks Gemini or OpenAI to fix remaining slips in-place. Skipped in passwords & incognito.",
                byokOn, checked -> {
                    RamblerEnhancementsSettings.writeByokCleanupEnabled(this, checked);
                    if (checked && !RamblerEnhancementsSettings.hasUsableByokConfig(this)) {
                        showToast("Paste an API key below to activate AI polish.");
                    }
                });
        if (byokOn) {
            String provider = RamblerEnhancementsSettings.readByokProvider(this);
            boolean isOpenAi = RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT.equals(provider);
            String byokModel = RamblerEnhancementsSettings.readByokModel(this);
            String byokEndpoint = RamblerEnhancementsSettings.readByokEndpoint(this);
            addRow("AI provider",
                    isOpenAi ? "OpenAI-compatible HTTPS API or local loopback server (127.0.0.1)" : "Google Gemini API",
                    isOpenAi ? "OpenAI / Local" : "Gemini", true, () -> {
                        String next = isOpenAi ? RamblerByokCleanupEngine.PROVIDER_GEMINI : RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT;
                        RamblerEnhancementsSettings.writeByokProvider(this, next);
                        RamblerEnhancementsSettings.writeByokModel(this, "");
                        showToast("AI provider: " + next);
                        refreshUi();
                    });
            addRow("Model", "Model name sent to the selected AI provider.", byokModel, true,
                    () -> showInputDialog("AI model", "e.g. gemini-2.5-flash-lite", byokModel, true, false, val -> {
                        RamblerEnhancementsSettings.writeByokModel(this, val);
                        refreshUi();
                    }));
            if (isOpenAi) {
                addRow("Endpoint URL", "HTTPS URL (or http://127.0.0.1 for a local server).",
                        byokEndpoint.isEmpty() ? "Default" : byokEndpoint, true,
                        () -> showInputDialog("Endpoint URL", "https://api.groq.com/openai/v1/chat/completions", byokEndpoint, true, false, val -> {
                            if (!val.trim().isEmpty() && !RamblerByokCleanupEngine.isAllowedEndpoint(val.trim())) {
                                showToast("Only HTTPS or localhost loopback endpoints are allowed.");
                                return;
                            }
                            RamblerEnhancementsSettings.writeByokEndpoint(this, val);
                            refreshUi();
                        }));
            }
            addRow("API key", "Saved privately on this device only. Never logged and never exported in backups.",
                    RamblerEnhancementsSettings.readByokApiKey(this).isEmpty() ? "Not set" : "Saved", true,
                    () -> showInputDialog("API key (leave blank to clear)", "Paste API key", "", true, true, val -> {
                        RamblerEnhancementsSettings.writeByokApiKey(this, val);
                        showToast(val.trim().isEmpty() ? "API key cleared" : "API key saved");
                        refreshUi();
                    }));
        }

        addSectionHeader("Cloud mic on Spacebar hold (optional)");
        boolean directOn = RamblerEnhancementsSettings.readDirectAsrEnabled(this);
        boolean nativeOk = RamblerDirectAsrModelManager.hasNativeRuntimeSupport(this);
        addToggle("Use Gemini / Whisper mic on Spacebar hold",
                "Replaces Gboard / Rambler+ when you long-press Spacebar and sends your voice straight to Gemini or Whisper. Requires an API key.",
                directOn, checked -> {
                    RamblerEnhancementsSettings.writeDirectAsrEnabled(this, checked);
                    if (checked && !RamblerEnhancementsSettings.hasUsableDirectAsrConfig(this)) {
                        showToast("Paste an API key below — Spacebar hold uses this service while ON.");
                    }
                });
        if (directOn) {
            String asrMode = RamblerEnhancementsSettings.readDirectAsrMode(this);
            if (!nativeOk && RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA.equals(asrMode)) {
                asrMode = RamblerDirectAsrEngine.MODE_GEMINI_AUDIO;
                RamblerEnhancementsSettings.writeDirectAsrMode(this, asrMode);
            }
            if (!RamblerEnhancementsSettings.hasUsableDirectAsrConfig(this)) {
                addRow("API key required",
                        "Spacebar hold will not dictate until you paste an API key below (or turn the switch above OFF to use normal Rambler+).",
                        "Action needed", false, null);
            }
            String activeMode = asrMode;
            String modeLabel = RamblerDirectAsrEngine.MODE_WHISPER_API.equals(activeMode) ? "Whisper API"
                    : (RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA.equals(activeMode) ? "On-Device Pack" : "Gemini Audio");
            addRow("Audio service",
                    nativeOk ? "Tap to switch: Gemini Audio, Whisper API, or On-Device Pack."
                            : "Tap to switch between Google Gemini Audio and Whisper API.",
                    modeLabel, true, () -> {
                        String next = RamblerDirectAsrEngine.MODE_GEMINI_AUDIO.equals(activeMode)
                                ? RamblerDirectAsrEngine.MODE_WHISPER_API
                                : (nativeOk && RamblerDirectAsrEngine.MODE_WHISPER_API.equals(activeMode)
                                        ? RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA
                                        : RamblerDirectAsrEngine.MODE_GEMINI_AUDIO);
                        RamblerEnhancementsSettings.writeDirectAsrMode(this, next);
                        RamblerEnhancementsSettings.writeDirectAsrModel(this, "");
                        showToast("Audio service: " + next);
                        refreshUi();
                    });
            if (!RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA.equals(activeMode)) {
                String asrModel = RamblerEnhancementsSettings.readDirectAsrModel(this);
                String asrEndpoint = RamblerEnhancementsSettings.readDirectAsrEndpoint(this);
                addRow("Audio model", "Model name for voice transcription.", asrModel, true,
                        () -> showInputDialog("Audio model", "e.g. gemini-2.5-flash or whisper-large-v3-turbo", asrModel, true, false, val -> {
                            RamblerEnhancementsSettings.writeDirectAsrModel(this, val);
                            refreshUi();
                        }));
                if (RamblerDirectAsrEngine.MODE_WHISPER_API.equals(activeMode)) {
                    addRow("Whisper API URL", "HTTPS /v1/audio/transcriptions URL.",
                            asrEndpoint.isEmpty() ? "Default" : asrEndpoint, true,
                            () -> showInputDialog("Whisper endpoint URL", RamblerDirectAsrEngine.DEFAULT_WHISPER_ENDPOINT, asrEndpoint, true, false, val -> {
                                if (!val.trim().isEmpty() && !RamblerByokCleanupEngine.isAllowedEndpoint(val.trim())) {
                                    showToast("Only HTTPS or localhost endpoints are allowed.");
                                    return;
                                }
                                RamblerEnhancementsSettings.writeDirectAsrEndpoint(this, val);
                                refreshUi();
                            }));
                }
                addRow("Audio API key", "Reuses your Gemini key automatically if left blank in Gemini Audio mode. Never backed up.",
                        RamblerEnhancementsSettings.readDirectAsrApiKey(this).isEmpty() ? "Not set" : "Saved", true,
                        () -> showInputDialog("Audio API key (blank clears)", "Paste API key", "", true, true, val -> {
                            RamblerEnhancementsSettings.writeDirectAsrApiKey(this, val);
                            showToast(val.trim().isEmpty() ? "Audio API key cleared" : "Audio API key saved");
                            refreshUi();
                        }));
            }
        }

        List<RamblerDirectAsrModelManager.ModelPackDescriptor> availablePacks = new ArrayList<>();
        for (RamblerDirectAsrModelManager.ModelPackDescriptor pack : RamblerDirectAsrModelManager.getCatalog()) {
            if (RamblerDirectAsrModelManager.isPackInstalled(this, pack) || (nativeOk && pack.hasValidSha256())) {
                availablePacks.add(pack);
            }
        }
        if (!availablePacks.isEmpty()) {
            addSectionHeader("On-device model packs");
            for (RamblerDirectAsrModelManager.ModelPackDescriptor pack : availablePacks) {
                boolean installed = RamblerDirectAsrModelManager.isPackInstalled(this, pack);
                String sizeMb = String.format(Locale.US, "%.0f MB", pack.sizeBytes / (1024.0 * 1024.0));
                addRow(pack.displayName, pack.description + " (" + sizeMb + ")",
                        installed ? "Installed" : "Download", true, () -> {
                            if (installed) {
                                showConfirmDialog("Delete model pack?",
                                        "Remove " + pack.displayName + " from local storage?", () -> {
                                            RamblerDirectAsrModelManager.deletePack(this, pack.id);
                                            showToast("Deleted " + pack.displayName);
                                            refreshUi();
                                        });
                            } else {
                                Context appCtx = appContext();
                                RamblerDirectAsrModelManager.downloadPackAsync(
                                        appCtx, pack, new ModelPackDownloadCallback(appCtx, this));
                                showToast("Downloading " + pack.displayName + "…");
                            }
                        });
            }
        }
    }

    // -------------------------------------------------------------------------
    // Waveform & Voice Orb Sections
    // -------------------------------------------------------------------------

    private void buildWaveformSection() {
        SharedPreferences prefs = RamblerWaveformSettings.preferencesOrNull(this);
        RamblerWaveformSettings.SettingsSnapshot snapshot = RamblerWaveformSettings.snapshotFromPreferences(prefs);
        boolean hexEnabled = !snapshot.isGboardDefault();
        if (!hexEnabled) previewStage = HexDotScopeSimulation.Stage.RECORDING;

        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(this);
        LinearLayout previewHeader = RamblerUiFactory.rowCenter(this);
        previewHeader.addView(RamblerUiFactory.text(this, "Live preview", 12f, pal.secondary, false), RamblerUiFactory.weight1());
        if (hexEnabled) {
            previewHeader.addView(RamblerUiFactory.linkAction(this,
                    previewStage == HexDotScopeSimulation.Stage.RECORDING
                            ? "Listening (tap for Processing)" : "Processing (tap for Listening)",
                    12f, pal.accent, 8, 2, 4, 2, () -> {
                        previewStage = previewStage == HexDotScopeSimulation.Stage.RECORDING
                                ? HexDotScopeSimulation.Stage.PROCESSING : HexDotScopeSimulation.Stage.RECORDING;
                        refreshUi();
                    }));
        }
        contentContainer.addView(previewHeader);

        RamblerWaveformPreviewView preview = new RamblerWaveformPreviewView(this);
        preview.setPreviewState(snapshot, previewStage);
        LinearLayout.LayoutParams pLp = RamblerUiFactory.matchHeight(this, 60);
        pLp.topMargin = dp(6);
        pLp.bottomMargin = dp(12);
        contentContainer.addView(preview, pLp);

        addAiBrandThemeStudio(snapshot, false);
        addWaveformStyleAndColorRows(prefs, snapshot, false, hexEnabled);

        addToggle("Full-bar toolbar glow",
                "Animates the entire Floating Toolbar pill surface with fluid waves, plasma clouds & glass shimmer (turn off for border-only).",
                snapshot.isFullBarGlowEnabled(), v -> RamblerWaveformSettings.writeFullBarGlowEnabled(this, v));
        addRow("Hex tuning",
                hexEnabled ? "Glow style (Strip trace or iOS halo), dot spacing, glow strength, and voice response."
                        : "Select a Hex listening animation above to customize.",
                hexEnabled ? displayTuning(snapshot) : "Stock", hexEnabled,
                () -> RamblerWaveformDialogs.showTuningDialog(this, snapshot, (glowLook, spacing, glow, response) -> {
                    RamblerWaveformSettings.writeTuning(this, glowLook, spacing, glow, response);
                    refreshUi();
                }));

        if (isSectionAvailable(SECTION_VOICE_ORB)) {
            boolean orbFollows = RamblerWaveformSettings.readOrbBorderFollowsWaveform(this);
            RamblerWaveformSettings.SettingsSnapshot orbSnap = RamblerWaveformSettings.orbCustomSnapshot(this);
            addRow("Floating Toolbar & Orb border",
                    orbFollows ? "Matching keyboard waveform — tap to customize separately."
                            : ("Custom: " + displayListening(orbSnap.getListeningStyle()) + " · " + displayProcessing(orbSnap.getProcessingStyle())),
                    orbFollows ? "Matching" : "Custom", true, () -> openSection(SECTION_VOICE_ORB));
        }
    }

    private void addWaveformStyleAndColorRows(
            SharedPreferences prefs, RamblerWaveformSettings.SettingsSnapshot snap,
            boolean orbOnly, boolean enabled) {
        addRow(orbOnly ? "Orb listening animation" : "Listening animation",
                orbOnly ? "Border & surface animation while speaking (all 14 styles)."
                        : "14 Listening + 12 Processing styles · also animates the Floating Toolbar & Orb",
                displayListening(snap.getListeningStyle()), true,
                () -> openAnimationDialog(orbOnly, false, snap));
        addRow(orbOnly ? "Orb processing animation" : "Processing animation",
                orbOnly ? "Border & surface animation while Rambler transcribes (all 12 styles)."
                        : (enabled ? "Plays after you stop speaking, while Rambler transcribes and formats."
                                : "Select a Hex listening animation above to customize."),
                enabled ? displayProcessing(snap.getProcessingStyle()) : "Stock", enabled,
                () -> openAnimationDialog(orbOnly, true, snap));

        String listenSel = orbOnly ? RamblerWaveformSettings.readOrbListeningColorSelection(prefs)
                : RamblerWaveformSettings.readListeningColorSelection(prefs);
        String listenCustom = orbOnly ? RamblerWaveformSettings.readOrbListeningCustomColor(prefs)
                : RamblerWaveformSettings.readListeningCustomColor(prefs);
        addRow(orbOnly ? "Orb listening color" : "Listening color",
                orbOnly ? "Border color while speaking."
                        : (enabled ? "Waveform color shown while you speak."
                                : "Select a Hex listening animation above to customize."),
                enabled ? displayColor(snap.getListeningColorValue(), false) : "Stock", enabled,
                () -> openWaveformColorDialog(orbOnly, false,
                        orbOnly ? "Orb listening color" : "Listening waveform color",
                        snap.getListeningColorValue(), listenSel, listenCustom, snap));

        String procSel = orbOnly ? RamblerWaveformSettings.readOrbProcessingColorSelection(prefs)
                : RamblerWaveformSettings.readProcessingColorSelection(prefs);
        String procCustom = orbOnly ? RamblerWaveformSettings.readOrbProcessingCustomColor(prefs)
                : RamblerWaveformSettings.readProcessingCustomColor(prefs);
        addRow(orbOnly ? "Orb processing color" : "Processing color",
                orbOnly ? "Border color while transcribing."
                        : (enabled ? "Animation color shown while Rambler transcribes."
                                : "Select a Hex listening animation above to customize."),
                enabled ? displayColor(snap.getProcessingColorValue(), true) : "Stock", enabled,
                () -> openWaveformColorDialog(orbOnly, true,
                        orbOnly ? "Orb processing color" : "Processing waveform color",
                        snap.getProcessingColorValue(), procSel, procCustom, snap));
    }

    private void openAnimationDialog(
            boolean orbOnly, boolean isProcessing, RamblerWaveformSettings.SettingsSnapshot snap) {
        String title = orbOnly
                ? (isProcessing ? "Orb processing animation" : "Orb listening animation")
                : (isProcessing ? "Processing animation" : "Listening animation");
        String caption = orbOnly
                ? (isProcessing ? "Shown around the Floating Toolbar & Orb while transcribing."
                        : "Shown around the Floating Toolbar & Orb while speaking.")
                : (isProcessing ? "Shown briefly after you stop speaking while Rambler transcribes."
                        : "Shown while you speak. Tap an option to preview.");
        RamblerWaveformDialogs.showAnimationChoiceDialog(
                this, title, caption,
                isProcessing ? PROCESSING_LABELS : LISTENING_LABELS,
                isProcessing ? PROCESSING_DESCS : LISTENING_DESCS,
                isProcessing ? PROCESSING_VALUES : LISTENING_VALUES,
                isProcessing ? snap.getProcessingStyle() : snap.getListeningStyle(),
                snap, isProcessing, selected -> {
                    if (orbOnly) {
                        if (isProcessing) RamblerWaveformSettings.writeOrbProcessingStyle(this, selected);
                        else RamblerWaveformSettings.writeOrbListeningStyle(this, selected);
                    } else {
                        if (isProcessing) RamblerWaveformSettings.writeProcessingStyle(this, selected);
                        else RamblerWaveformSettings.writeListeningStyle(this, selected);
                    }
                    String matchedBrand = RamblerWaveformSettings.brandColorForStyle(selected);
                    String prevColor = isProcessing ? snap.getProcessingColorValue() : snap.getListeningColorValue();
                    if (matchedBrand != null && (RamblerWaveformSettings.isHexDefault(prevColor)
                            || RamblerWaveformSettings.isBrandColor(prevColor))) {
                        if (orbOnly) {
                            if (isProcessing) RamblerWaveformSettings.writeOrbProcessingColor(this, matchedBrand);
                            else RamblerWaveformSettings.writeOrbListeningColor(this, matchedBrand);
                        } else {
                            if (isProcessing) RamblerWaveformSettings.writeProcessingColor(this, matchedBrand);
                            else RamblerWaveformSettings.writeListeningColor(this, matchedBrand);
                        }
                    }
                    refreshUi();
                });
    }

    private void buildVoiceOrbSection() {
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(this);
        RamblerWaveformSettings.SettingsSnapshot activeOrbSnap = RamblerWaveformSettings.orbBorderSnapshot(this);

        LinearLayout previewHeader = RamblerUiFactory.rowCenter(this);
        previewHeader.addView(RamblerUiFactory.text(this, "Live border preview", 12f, pal.secondary, false),
                RamblerUiFactory.weight1());
        RamblerBorderWaveformPreviewView orbPreview = new RamblerBorderWaveformPreviewView(this);
        orbPreview.setPreviewState(activeOrbSnap, orbPreviewStage);
        orbPreview.setClickable(true);
        orbPreview.setFocusable(true);
        orbPreview.setOnClickListener(v -> orbPreview.triggerCommitSweep());

        TextView stageToggle = RamblerUiFactory.linkAction(this,
                orbPreviewStage == RamblerBorderWaveformRenderer.STAGE_LISTENING ? "Listening" : "Processing",
                12f, pal.accent, 8, 2, 8, 2, null);
        stageToggle.setOnClickListener(v -> {
            orbPreviewStage = orbPreviewStage == RamblerBorderWaveformRenderer.STAGE_LISTENING
                    ? RamblerBorderWaveformRenderer.STAGE_PROCESSING : RamblerBorderWaveformRenderer.STAGE_LISTENING;
            orbPreview.setPreviewState(activeOrbSnap, orbPreviewStage);
            stageToggle.setText(orbPreviewStage == RamblerBorderWaveformRenderer.STAGE_LISTENING ? "Listening" : "Processing");
        });
        previewHeader.addView(stageToggle);
        previewHeader.addView(RamblerUiFactory.linkAction(
                this, "Commit sweep", 12f, pal.accent, 8, 2, 4, 2, orbPreview::triggerCommitSweep));
        contentContainer.addView(previewHeader);

        LinearLayout.LayoutParams orbLp = RamblerUiFactory.matchHeight(this, 96);
        orbLp.topMargin = dp(6);
        orbLp.bottomMargin = dp(12);
        contentContainer.addView(orbPreview, orbLp);

        addSectionHeader("Orb & toolbar border animation");
        boolean followsWaveform = RamblerWaveformSettings.readOrbBorderFollowsWaveform(this);
        addAiBrandThemeStudio(activeOrbSnap, !followsWaveform);
        addToggle("Full-bar toolbar glow",
                "Animates the entire Floating Toolbar pill surface with fluid waves, plasma clouds & glass shimmer (turn off for border-only).",
                activeOrbSnap.isFullBarGlowEnabled(), v -> RamblerWaveformSettings.writeFullBarGlowEnabled(this, v));
        addToggle("Match keyboard waveform",
                "Use the same listening/processing styles and colors as the keyboard waveform.",
                followsWaveform, v -> RamblerWaveformSettings.writeOrbBorderFollowsWaveform(this, v));
        if (!followsWaveform) {
            addWaveformStyleAndColorRows(
                    RamblerWaveformSettings.preferencesOrNull(this),
                    RamblerWaveformSettings.orbCustomSnapshot(this), true, true);
        }

        addSectionHeader("Orb & wheel controls");
        addToggle("Show Voice Toolbar button",
                "Adds a draggable Voice Toolbar entry in Gboard's 4-square quick menu.",
                RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(this), checked -> {
                    RamblerEnhancementsSettings.writeFloatingVoiceToolbarEnabled(this, checked);
                    RamblerToolbarAccessPoint.refreshRegisteredControllers(this);
                    if (!checked && RamblerVoiceOrbRuntime.isFloatingModeActive()) {
                        RamblerVoiceOrbRuntime.exitFloatingMode();
                    }
                });

        String settingsTarget = RamblerEnhancementsSettings.readOrbSettingsTarget(this);
        addRow("Settings button opens", describeOrbSettingsTarget(settingsTarget),
                displayOrbSettingsTarget(settingsTarget), true, () -> RamblerUiFactory.showSingleChoiceDialog(
                        this, "Settings button (\u2699) opens",
                        new String[]{"Gboard Settings (Default)", "Rambler+ Enhancements Hub", "Voice Toolbar & Orb Settings"},
                        new String[]{RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_GBOARD,
                                RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ENHANCEMENTS,
                                RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ORB},
                        settingsTarget, v -> { RamblerEnhancementsSettings.writeOrbSettingsTarget(this, v); refreshUi(); }));

        String chipMode = RamblerEnhancementsSettings.readOrbBackspaceChipMode(this);
        addRow("Orb quick chips (⌫ & ↵)", describeOrbBackspaceChipMode(chipMode),
                displayOrbBackspaceChipMode(chipMode), true, () -> RamblerUiFactory.showSingleChoiceDialog(
                        this, "Orb quick chips (⌫ & ↵)",
                        new String[]{"Auto-hide when idle or empty (Recommended)", "Smart — stay out when box has text", "Always visible", "Off"},
                        new String[]{RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO,
                                RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_SMART,
                                RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_ALWAYS,
                                RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_OFF},
                        chipMode, v -> { RamblerEnhancementsSettings.writeOrbBackspaceChipMode(this, v); refreshUi(); }));

        if (!RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_OFF.equals(chipMode)) {
            addToggle("Show 1-tap Enter wing on right",
                    "Places ⌫ on the left and a 1-tap ↵ Enter wing on the right (switches to Search in search bars) — auto-hiding cleanly when the box is empty or while speaking.",
                    RamblerEnhancementsSettings.readOrbSendChipEnabled(this),
                    v -> RamblerEnhancementsSettings.writeOrbSendChipEnabled(this, v));
        }
        addToggle("Swipe to dock on screen edge",
                "Push or flick the Orb or Floating Toolbar into the left or right screen edge to tuck it into a slim side handle (tap or swipe in to reopen).",
                RamblerEnhancementsSettings.readOrbSideDockEnabled(this),
                v -> RamblerEnhancementsSettings.writeOrbSideDockEnabled(this, v));

        boolean idleDimOn = RamblerEnhancementsSettings.readOrbIdleDimEnabled(this);
        int idleDimPct = Math.round(RamblerEnhancementsSettings.readOrbIdleDimAlpha(this) * 100f);
        addToggle("Auto-dim idle Orb",
                "Gently dims the shrunk Orb (" + idleDimPct + "%) and side wings after 5 seconds idle so chat text underneath stays easy to read (wakes instantly on tap or voice).",
                idleDimOn, v -> RamblerEnhancementsSettings.writeOrbIdleDimEnabled(this, v));
        if (idleDimOn) {
            int minPct = Math.round(RamblerEnhancementsSettings.MIN_ORB_IDLE_DIM_ALPHA * 100f);
            int maxPct = Math.round(RamblerEnhancementsSettings.MAX_ORB_IDLE_DIM_ALPHA * 100f);
            RamblerUiFactory.addSliderRow(this, contentContainer,
                    "Idle Orb dim level",
                    "Lower values make the idle Orb & side wings more see-through (20%–95%).",
                    "Idle Orb dim level slider", minPct, maxPct, idleDimPct,
                    pct -> pct + "%",
                    pct -> {
                        RamblerEnhancementsSettings.writeOrbIdleDimAlpha(this, pct / 100f);
                        RamblerVoiceOrbRuntime.refreshIdleDimFromSettings(this);
                    },
                    pct -> {
                        RamblerEnhancementsSettings.writeOrbIdleDimAlpha(this, pct / 100f);
                        RamblerVoiceOrbRuntime.refreshIdleDimFromSettings(this);
                        refreshUi();
                    });
        }
        addToggle("Magnetic edge snap",
                "Snaps the shrunk Orb neatly to the nearest left or right screen edge when you finish dragging.",
                RamblerEnhancementsSettings.readOrbEdgeSnapEnabled(this),
                v -> RamblerEnhancementsSettings.writeOrbEdgeSnapEnabled(this, v));
        addToggle("Quick Undo & Enter in radial wheel",
                "Adds ↩ Undo & ↵ Enter alongside Toolbar, Settings, Keyboard & Languages.",
                RamblerEnhancementsSettings.readRadialWheelQuickActionsEnabled(this),
                v -> RamblerEnhancementsSettings.writeRadialWheelQuickActionsEnabled(this, v));
        addToggle("Live voice commands (EN & Bangla)",
                "Undo, scratch that, delete word/sentence, clear all, send, new line, switch language & expand/shrink by voice.",
                RamblerEnhancementsSettings.readVoiceControlCommandsEnabled(this),
                v -> RamblerEnhancementsSettings.writeVoiceControlCommandsEnabled(this, v));

        String currentOrientation = RamblerEnhancementsSettings.readFloatingToolbarOrientation(this);
        boolean isHoriz = RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL.equals(currentOrientation);
        addRow("Default orientation", "Open toolbar Vertical or Horizontal (flip live anytime).",
                isHoriz ? "Horizontal" : "Vertical", true, () -> RamblerUiFactory.showSingleChoiceDialog(
                        this, "Default orientation",
                        new String[]{
                                "Vertical (Recommended)\nSleek compact side pill that stays out of your way.",
                                "Horizontal\nCompact top/bottom pill with wide thumb controls."
                        },
                        new String[]{RamblerEnhancementsSettings.FLOATING_ORIENTATION_VERTICAL,
                                RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL},
                        currentOrientation, chosen -> {
                            RamblerEnhancementsSettings.writeFloatingToolbarOrientation(this, chosen);
                            showToast("Default orientation: " + (RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL.equals(chosen) ? "Horizontal" : "Vertical"));
                            refreshUi();
                        }));
        addToggle("Auto-start dictation", "Start Rambler+ automatically when opening the Floating Voice Toolbar.",
                RamblerEnhancementsSettings.readFloatingToolbarAutoStart(this),
                v -> RamblerEnhancementsSettings.writeFloatingToolbarAutoStart(this, v));
        addRow("Reset positions", "Restore default screen coordinates for Toolbar and Orb.", "Reset", true, () -> {
            RamblerEnhancementsSettings.resetFloatingToolbarPositions(this);
            showToast("Floating Toolbar & Orb positions reset.");
            refreshUi();
        });
        boolean isCustomOrder = !RamblerEnhancementsSettings.DEFAULT_FLOATING_TOOLBAR_BUTTON_ORDER
                .equals(RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(this));
        addRow("Reset toolbar button order",
                "Long-press any toolbar button (Settings, Flip, Shrink, Enter, Keyboard, Mic, or handle) to drag & rearrange all 8 buttons live.",
                isCustomOrder ? "Custom · Reset" : "Default", true, () -> {
                    if (RamblerEnhancementsSettings.resetFloatingToolbarButtonOrder(this)) {
                        RamblerVoiceOrbRuntime.refreshToolbarButtonOrderFromSettings(this);
                        showToast("Floating Toolbar button order reset to default.");
                    } else {
                        showToast("Could not reset Floating Toolbar button order.");
                    }
                    refreshUi();
                });

        addSectionHeader("Google Seamless voice typing");
        boolean nativeVoiceToolbarOn = RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(this);
        addToggle("Google Seamless voice typing",
                "Optional: enable Google's built-in Seamless voice toolbar alongside Rambler's Floating Toolbar.",
                nativeVoiceToolbarOn, checked -> {
                    RamblerEnhancementsSettings.migrateV4010DefaultsIfNeeded(this);
                    RamblerEnhancementsSettings.writeNativeVoiceToolbarEnabled(this, checked);
                    RamblerHiddenFlagOverrideRuntime.applyVoiceToolbarOverrides(this);
                    RamblerFlagRuntime.refreshLiveFlags();
                });
        if (nativeVoiceToolbarOn) {
            addToggle("Auto-collapse on first mic tap",
                    "Collapse the full keyboard into Google's Seamless toolbar on first mic tap.",
                    RamblerEnhancementsSettings.readAutoCollapseOnMic(this), checked -> {
                        RamblerEnhancementsSettings.writeAutoCollapseOnMic(this, checked);
                        RamblerHiddenFlagOverrideRuntime.applyVoiceToolbarOverrides(this);
                        RamblerFlagRuntime.refreshLiveFlags();
                    });
            addToggle("Open directly into Seamless toolbar",
                    "Open text fields directly into Google's collapsed Seamless toolbar.",
                    RamblerEnhancementsSettings.readDirectToVoiceToolbar(this), checked -> {
                        RamblerEnhancementsSettings.writeDirectToVoiceToolbar(this, checked);
                        RamblerHiddenFlagOverrideRuntime.applyVoiceToolbarOverrides(this);
                        RamblerFlagRuntime.refreshLiveFlags();
                    });
        }
        addFooterNote("Tip: Hold the Orb (0.2s) for Toolbar, Settings, Keyboard & Languages. On the Toolbar, long-press a button to drag-rearrange all 8 buttons, or hold the Language chip for + Languages.", 8);
    }

    private void addAiBrandThemeStudio(RamblerWaveformSettings.SettingsSnapshot activeSnap, boolean orbOnly) {
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(this);
        String activePack = RamblerWaveformSettings.detectActiveThemePack(activeSnap);
        LinearLayout wrapper = RamblerUiFactory.col(this);
        wrapper.addView(RamblerUiFactory.text(this, "1-Tap AI Brand Themes", 12.5f, pal.secondary, true),
                RamblerUiFactory.matchWrap(this, 0, 6));

        String[][] packs = {
                {RamblerWaveformSettings.THEME_PACK_PERPLEXITY, "\u25ce Perplexity", "Whole-bar fluid & 3D orb"},
                {RamblerWaveformSettings.THEME_PACK_GEMINI, "\u2726 Gemini", "Diffused plasma & sparkle"},
                {RamblerWaveformSettings.THEME_PACK_CLAUDE, "\u2733 Claude", "Mini Clawd & terracotta"},
                {RamblerWaveformSettings.THEME_PACK_SIRI, "\u25c8 Siri Aura", "Apple pastel nebula mesh"},
                {RamblerWaveformSettings.THEME_PACK_LIQUID_GLASS, "\u25c7 Liquid Glass", "Frosted caustic & studio EQ"},
                {RamblerWaveformSettings.THEME_PACK_HEX, "\u25cf Hex Classic", "Dot Scope, Flow & Pearl"}
        };
        int[][] gradients = {
                {RamblerAiBrandWaveformRenderer.PERPLEXITY_DEEP_ARGB, RamblerAiBrandWaveformRenderer.PERPLEXITY_CYAN_ARGB, RamblerAiBrandWaveformRenderer.PERPLEXITY_MINT_ARGB},
                {RamblerAiBrandWaveformRenderer.GEMINI_BLUE, RamblerAiBrandWaveformRenderer.GEMINI_INDIGO, RamblerAiBrandWaveformRenderer.GEMINI_VIOLET, RamblerAiBrandWaveformRenderer.GEMINI_CYAN},
                {RamblerAiBrandWaveformRenderer.CLAUDE_DEEP_ARGB, RamblerAiBrandWaveformRenderer.CLAUDE_TERRA_ARGB, RamblerAiBrandWaveformRenderer.CLAUDE_AMBER_ARGB},
                {RamblerAiBrandWaveformRenderer.SIRI_PERIWINKLE_ARGB, RamblerAiBrandWaveformRenderer.SIRI_AMETHYST_ARGB, RamblerAiBrandWaveformRenderer.SIRI_ROSE_ARGB, RamblerAiBrandWaveformRenderer.SIRI_APRICOT_ARGB},
                {0xFFE2E8F0, 0xFF94A3B8, 0xFFF8FAFC},
                {0xFFDBD4C4, 0xFF7FA6E8}
        };
        int[] accents = {
                RamblerAiBrandWaveformRenderer.PERPLEXITY_CYAN_ARGB, RamblerAiBrandWaveformRenderer.GEMINI_BLUE,
                RamblerAiBrandWaveformRenderer.CLAUDE_TERRA_ARGB, RamblerAiBrandWaveformRenderer.SIRI_AMETHYST_ARGB,
                pal.accent, pal.accent
        };

        for (int rowIdx = 0; rowIdx < 3; rowIdx++) {
            LinearLayout row = RamblerUiFactory.row(this);
            for (int colIdx = 0; colIdx < 2; colIdx++) {
                int idx = rowIdx * 2 + colIdx;
                String packId = packs[idx][0];
                boolean selected = packId.equals(activePack);
                LinearLayout card = RamblerUiFactory.col(this, 12, 10, 12, 10);
                card.setClickable(true);
                card.setFocusable(true);
                card.setSelected(selected);
                card.setBackground(RamblerUiFactory.roundedBg(
                        this, selected ? pal.selected : pal.surface, 14, selected ? 2 : 1, selected ? accents[idx] : pal.stroke));

                LinearLayout topRow = RamblerUiFactory.rowCenter(this);
                View swatch = new View(this);
                GradientDrawable sw = new GradientDrawable(GradientDrawable.Orientation.TL_BR, gradients[idx]);
                sw.setShape(GradientDrawable.OVAL);
                swatch.setBackground(sw);
                LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(dp(14), dp(14));
                swLp.rightMargin = dp(7);
                topRow.addView(swatch, swLp);
                topRow.addView(RamblerUiFactory.text(this, packs[idx][1], 13.5f, pal.primary, true), RamblerUiFactory.weight1());
                if (selected) topRow.addView(RamblerUiFactory.text(this, "\u2713", 13f, accents[idx], true));
                card.addView(topRow);
                card.addView(RamblerUiFactory.text(this, packs[idx][2], 11.2f, pal.secondary, false),
                        RamblerUiFactory.matchWrap(this, 3, 0));
                card.setOnClickListener(v -> { RamblerWaveformSettings.applyThemePack(this, packId, orbOnly); refreshUi(); });
                row.addView(card, RamblerUiFactory.weight1(this, colIdx == 0 ? 0 : 4, colIdx == 0 ? 4 : 0));
            }
            wrapper.addView(row, RamblerUiFactory.matchWrap(this, 0, 8));
        }
        contentContainer.addView(wrapper, RamblerUiFactory.matchWrap(this, 0, 6));
    }

    // -------------------------------------------------------------------------
    // Custom Instructions, Dictation Behavior & Productivity Sections
    // -------------------------------------------------------------------------

    private void buildCustomInstructionsSection() {
        ensureInstalledAppsLoadedAsync();
        String current = RamblerMuseStatsBridge.readCustomInstruction(this).trim();
        List<RamblerCustomInstructionRules.Rule> rules = RamblerCustomInstructionRules.readRules(this);
        Set<String> disabledApps = RamblerCustomInstructionRules.readDisabledApps(this);
        Map<String, String> labels = packageLabelCache;

        addSectionHeader("Default prompt");
        addRow("Default instruction",
                current.isEmpty() ? "Empty — custom instructions only run in apps matched by a rule below." : current,
                current.isEmpty() ? "Empty" : "Fallback", true,
                () -> showInputDialog("Default custom instruction",
                        "Applied in apps without a matching rule. Leave blank to only use app rules below.",
                        current, false, false, value -> {
                            boolean ok = RamblerMuseStatsBridge.writeCustomInstruction(this, value);
                            showToast(ok ? (value.trim().isEmpty() ? "Default instruction cleared." : "Default instruction saved.")
                                    : "Could not save custom instructions.");
                            refreshUi();
                        }));
        addRow("Quick starter presets",
                "Load a ready-made Rambler prompt (concise, professional email, casual chat, bullet notes, or code/tech terms).",
                "Presets", true, this::showCustomInstructionPresetsDialog);

        if (!current.isEmpty() && rules.isEmpty()) {
            addRow("Use only in selected apps",
                    "Move your current Default instruction into an app rule and pick which apps should use it (clears Default).",
                    "Quick setup", true,
                    () -> withInstalledApps((apps, map) -> RamblerAppRuleDialogs.showAppPickerDialog(
                            this, "Choose apps for your custom instruction",
                            "Your current prompt will only be sent in these apps and cleared as Default.",
                            Collections.emptyList(), apps, picked -> {
                                if (picked.isEmpty()) {
                                    showToast("No apps selected; Default instruction unchanged.");
                                    return;
                                }
                                RamblerCustomInstructionRules.upsertRule(this, new RamblerCustomInstructionRules.Rule(
                                        "rule_" + System.currentTimeMillis(), "Selected apps", current, picked, false));
                                RamblerMuseStatsBridge.writeCustomInstruction(this, "");
                                showToast("Applied custom instruction to " + picked.size() + " app(s).");
                                refreshUi();
                            })));
        }

        addSectionHeader("Per-app rules & behavior overrides");
        for (RamblerCustomInstructionRules.Rule rule : rules) {
            String appSummary = RamblerCustomInstructionRules.formatPackageList(rule.packages, labels, 4);
            String promptPreview = rule.instruction.isEmpty() ? "(Behavior overrides only)" : truncate(rule.instruction, 96);
            String overrideBadges = rule.formatBehaviorOverrideBadges();
            String summary = appSummary + (rule.combineWithDefault ? " · +Default" : "")
                    + (overrideBadges.isEmpty() ? "" : ("\n" + overrideBadges)) + "\n" + promptPreview;
            addRow(rule.displayName(), summary, plural(rule.packages.size(), "app", "apps"), true,
                    () -> withInstalledApps((apps, map) -> RamblerAppRuleDialogs.showRuleEditorDialog(
                            this, rule, null, null, apps, map,
                            updated -> {
                                RamblerCustomInstructionRules.upsertRule(this, updated);
                                showToast("Saved \"" + updated.displayName() + "\".");
                                refreshUi();
                            },
                            () -> showConfirmDialog("Delete \"" + rule.displayName() + "\"?",
                                    "Apps in this rule will fall back to your Default instruction.", () -> {
                                        RamblerCustomInstructionRules.deleteRule(this, rule.id);
                                        showToast("Deleted rule.");
                                        refreshUi();
                                    }))));
        }
        addRow("+ Add app rule",
                "Create a named custom instruction and/or behavior overrides for one or more apps.",
                "Add", true, () -> withInstalledApps((apps, map) -> RamblerAppRuleDialogs.showRuleEditorDialog(
                        this, null, "", "", apps, map, created -> {
                            RamblerCustomInstructionRules.upsertRule(this, created);
                            showToast("Added \"" + created.displayName() + "\".");
                            refreshUi();
                        }, null)));

        addSectionHeader("Per-language rules (by keyboard locale)");
        for (RamblerCustomInstructionRules.LocaleRule localeRule : RamblerCustomInstructionRules.readLocaleRules(this)) {
            addRow(localeRule.displayLabel(), truncate(localeRule.instruction, 96),
                    localeRule.enabled ? localeRule.localeTag : "Paused", true,
                    () -> RamblerAppRuleDialogs.showLocaleRuleEditorDialog(this, localeRule,
                            updated -> {
                                RamblerCustomInstructionRules.upsertLocaleRule(this, updated, localeRule.localeTag);
                                showToast("Saved rule for " + updated.displayLabel() + ".");
                                refreshUi();
                            },
                            () -> {
                                RamblerCustomInstructionRules.deleteLocaleRule(this, localeRule.localeTag);
                                showToast("Deleted rule for " + localeRule.displayLabel() + ".");
                                refreshUi();
                            }));
        }
        addRow("+ Add language rule",
                "Apply a custom instruction whenever Gboard's active keyboard matches a language tag (e.g. bn-bd, en-gb, es, de). Stacks with Default, Bangla script, and per-app rules.",
                "Add", true, () -> RamblerAppRuleDialogs.showLocaleRuleEditorDialog(this, null, created -> {
                    RamblerCustomInstructionRules.upsertLocaleRule(this, created, null);
                    showToast("Added rule for " + created.displayLabel() + ".");
                    refreshUi();
                }, null));

        addSectionHeader("Exclusions");
        addRow("Disabled apps",
                disabledApps.isEmpty()
                        ? "Never send any custom instructions in chosen apps (overrides Default and all rules)."
                        : RamblerCustomInstructionRules.formatPackageList(disabledApps, labels, 5),
                disabledApps.isEmpty() ? "0 apps" : plural(disabledApps.size(), "app", "apps"), true,
                () -> withInstalledApps((apps, map) -> RamblerAppRuleDialogs.showAppPickerDialog(
                        this, "Disabled apps", "Custom instructions will never be sent in these apps.",
                        disabledApps, apps, picked -> {
                            RamblerCustomInstructionRules.writeDisabledApps(this, picked);
                            showToast(picked.isEmpty() ? "Cleared disabled apps."
                                    : "Disabled custom instructions in " + picked.size() + " app(s).");
                            refreshUi();
                        })));
    }

    private void buildDictationBehaviorSection() {
        addSectionHeader("Dictation behavior");
        if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
            addToggle("Append-only dictation",
                    "Insert new speech purely at the cursor (with clean spacing) instead of rewriting earlier words. Selecting text still edits normally.",
                    RamblerEnhancementsSettings.readAppendOnly(this), v -> RamblerEnhancementsSettings.writeAppendOnly(this, v));
            addToggle("Cursor-aware editing",
                    "Send text after the cursor too and enable selected-text-only spoken edits.",
                    RamblerEnhancementsSettings.readCursorEditingEnabled(this), v -> RamblerEnhancementsSettings.writeCursorEditingEnabled(this, v));
            addToggle("Re-select after edit",
                    "Keep edited text highlighted for chained voice edits (off by default so follow-up dictations append cleanly).",
                    RamblerEnhancementsSettings.readReselectAfterEditEnabled(this), v -> RamblerEnhancementsSettings.writeReselectAfterEditEnabled(this, v));
            addToggle("Smart cursor after edit",
                    "Place the cursor right after edited words following mid-text voice edits instead of jumping to the end (active on Gboard 18.8+ builds).",
                    RamblerEnhancementsSettings.readSmartCursorAfterEditEnabled(this), v -> RamblerEnhancementsSettings.writeSmartCursorAfterEditEnabled(this, v));
        }
        boolean showPreserve = RamblerDynamicConfig.FEATURE_CURSOR_EDITING || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        if (showPreserve) {
            addToggle("Keep transcript on undo",
                    "Let Undo toggle back and forth between \"Full transcript\" and \"Cleaned up\" instead of clearing after one revert.",
                    RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(this),
                    v -> RamblerEnhancementsSettings.writePreserveTranscriptOnUndoEnabled(this, v));
        }
        if (RamblerDynamicConfig.FEATURE_APP_CONTEXT) {
            addToggle("App context",
                    "Share the active app name, input type, and field hint so Rambler adapts tone and formatting.",
                    RamblerEnhancementsSettings.readAppContextEnabled(this), v -> RamblerEnhancementsSettings.writeAppContextEnabled(this, v));
        }
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            addToggle("Strip trailing period",
                    "Remove the final period on casual dictations while keeping ellipses (…) and abbreviations (e.g., Dr.). Can also be overridden per app.",
                    RamblerEnhancementsSettings.readStripTrailingPeriod(this), v -> RamblerEnhancementsSettings.writeStripTrailingPeriod(this, v));

            addSectionHeader("Dictation feedback");
            addToggle("Dictation haptics",
                    "Distinct tactile cues for start, stop, cancel, and error/no-text (honors Silent & Do Not Disturb policies).",
                    RamblerEnhancementsSettings.readDictationHapticsEnabled(this), checked -> {
                        RamblerEnhancementsSettings.writeDictationHapticsEnabled(this, checked);
                        if (checked) RamblerDictationHaptics.playListeningCue(this, true);
                    });
            boolean soundsOn = RamblerEnhancementsSettings.readDictationSoundsEnabled(this);
            String soundStyle = RamblerEnhancementsSettings.readDictationSoundsStyle(this);
            String soundVolume = RamblerEnhancementsSettings.readDictationSoundsVolume(this);
            addToggle("Dictation sounds",
                    "Replace Gboard's stock mic beep with custom Start & Commit cues (turn off to keep Gboard's original sound; silent on stop or empty results).",
                    soundsOn, checked -> {
                        RamblerEnhancementsSettings.writeDictationSoundsEnabled(this, checked);
                        if (checked && !RamblerDictationSounds.previewCue(this, soundStyle, soundVolume, RamblerDictationSounds.Cue.START)) {
                            showToast("Phone is on Silent/Vibrate — turn up volume or connect earbuds to hear cues.");
                        }
                    });
            if (soundsOn) {
                addRow("Sound style", RamblerDictationSounds.describeStyle(soundStyle),
                        RamblerDictationSounds.displayStyleName(soundStyle), true, () -> showDictationSoundsStyleDialog(soundStyle));
                addRow("Sound volume", "Relative level scaled by your system UI volume.",
                        RamblerDictationSounds.displayVolumeName(soundVolume), true, () -> showDictationSoundsVolumeDialog(soundVolume));
                addToggle("Headphones & earbuds only",
                        "Play dictation audio cues only when wired, USB, or Bluetooth headphones/earbuds are connected.",
                        RamblerEnhancementsSettings.readDictationSoundsHeadphonesOnly(this),
                        v -> RamblerEnhancementsSettings.writeDictationSoundsHeadphonesOnly(this, v));
            }
        }

        addSectionHeader("Bluetooth earbuds audio");
        String btMode = RamblerEnhancementsSettings.readBluetoothAudioMode(this);
        addRow("Bluetooth earbuds mic mode", describeBluetoothAudioMode(btMode), displayBluetoothAudioMode(btMode),
                true, () -> showBluetoothAudioModeDialog(btMode));
        if (RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(btMode)) {
            int keepWarmSec = RamblerEnhancementsSettings.readBluetoothScoKeepWarmSec(this);
            addRow("Keep earbuds mic warm",
                    "Keeps Bluetooth SCO ready for " + keepWarmSec + "s between utterances so follow-up mic taps start in 0ms (auto-releases when keyboard closes).",
                    keepWarmSec + "s", true, () -> showBluetoothKeepWarmDialog(keepWarmSec));
        }

        addSectionHeader("Session & reliability");
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            addToggle("Auto parallel retry (flaky networks)",
                    "Buffer PCM audio locally and silently retry dictation in parallel when Wi-Fi or 5G drops instead of failing.",
                    RamblerEnhancementsSettings.readAutoParallelRetryEnabled(this), checked -> {
                        RamblerEnhancementsSettings.writeAutoParallelRetryEnabled(this, checked);
                        RamblerHiddenFlagOverrideRuntime.setEnabled(this, RamblerFlagRuntime.AUTO_PARALLEL_RETRY_FLAG, checked);
                        RamblerFlagRuntime.refreshLiveFlags();
                    });
            int maxSec = RamblerEnhancementsSettings.readMaxSessionSeconds(this);
            addRow("Max dictation duration",
                    "Override Rambler's session timeout so long voice dumps aren't cut off early (" + RamblerTextPipeline.formatDurationLabel(maxSec) + ").",
                    RamblerTextPipeline.formatDurationBadge(maxSec), true,
                    () -> RamblerProductivityDialogs.showSessionDurationDialog(this, maxSec, chosen -> {
                        RamblerEnhancementsSettings.writeMaxSessionSeconds(this, chosen);
                        showToast("Max dictation duration: " + RamblerTextPipeline.formatDurationLabel(chosen));
                        refreshUi();
                    }));
        }
        int autoStopSec = RamblerEnhancementsSettings.readRamblerAutoStopSeconds(this);
        addRow("Rambler auto-stop (silence timeout)",
                autoStopSec <= 0 ? "Keep listening until Gboard's session limit (or tap mic to stop)."
                        : ("Stop Rambler automatically after " + autoStopSec + "s of silence while keeping dictated text."),
                autoStopSec <= 0 ? "Off" : (autoStopSec + "s"), true,
                () -> RamblerProductivityDialogs.showRamblerAutoStopDialog(this, autoStopSec, chosen -> {
                    RamblerEnhancementsSettings.writeRamblerAutoStopSeconds(this, chosen);
                    showToast(chosen <= 0 ? "Rambler auto-stop: Off" : ("Rambler auto-stop: " + chosen + "s"));
                    refreshUi();
                }));

        addSectionHeader("Quick access");
        addToggle("Draggable toolbar quick-access button",
                "Adds a draggable \"Rambler\" button in Gboard's 4-dots toolbar menu so you can pin it to the top bar for 1-tap access.",
                RamblerEnhancementsSettings.readToolbarButtonEnabled(this), checked -> {
                    RamblerEnhancementsSettings.writeToolbarButtonEnabled(this, checked);
                    RamblerToolbarAccessPoint.refreshRegisteredControllers(this);
                });
        boolean spacebarEnabled = RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(this);
        addToggle("Long-press spacebar for Rambler",
                "Hold the spacebar stationary to trigger Rambler right under your thumb (sliding on the spacebar still moves the cursor; use the bottom-right keyboard button to switch keyboards).",
                spacebarEnabled, v -> RamblerEnhancementsSettings.writeSpacebarLongPressRamblerEnabled(this, v));
        if (spacebarEnabled) {
            String mode = RamblerEnhancementsSettings.readSpacebarLongPressMode(this);
            addRow("Spacebar trigger mode", describeSpacebarMode(mode), displaySpacebarMode(mode), true, () -> showSpacebarModeDialog(mode));
        }
        boolean spacebarSwipeOn = RamblerEnhancementsSettings.readSpacebarSwipeLanguageEnabled(this);
        addToggle("Swipe Spacebar to switch language (Ridmik style)",
                "Swipe left or right across the Spacebar to switch keyboard languages (e.g. English ↔ বাংলা ↔ abc→বাং). Replaces Gboard's Spacebar cursor glide while enabled; tap and long-press stay unchanged.",
                spacebarSwipeOn, v -> RamblerEnhancementsSettings.writeSpacebarSwipeLanguageEnabled(this, v));
        if (spacebarSwipeOn) {
            String dir = RamblerEnhancementsSettings.readSpacebarSwipeLanguageDirection(this);
            addRow("Spacebar swipe direction", describeSpacebarSwipeDirection(dir), displaySpacebarSwipeDirection(dir),
                    true, () -> showSpacebarSwipeDirectionDialog(dir));
        }

        if (RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS || RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS) {
            addSectionHeader("Rambler UI & live flags");
            for (RamblerHiddenFlagOverrideRuntime.Entry entry : RamblerHiddenFlagOverrideRuntime.voiceEntries()) {
                boolean isPreserveFlag = RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG.equals(entry.flagName);
                if (showPreserve && isPreserveFlag) continue;
                boolean on = isPreserveFlag
                        ? RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(this)
                        : RamblerHiddenFlagOverrideRuntime.isEnabled(this, entry.flagName, entry.defaultEnabled);
                addToggle(entry.title, entry.summary, on, checked -> {
                    if (isPreserveFlag) RamblerEnhancementsSettings.writePreserveTranscriptOnUndoEnabled(this, checked);
                    else {
                        RamblerHiddenFlagOverrideRuntime.setEnabled(this, entry.flagName, checked);
                        RamblerFlagRuntime.refreshLiveFlags();
                    }
                });
            }
        }
    }

    private void buildProductivitySection() {
        ensureInstalledAppsLoadedAsync();
        addSectionHeader("Hands-free voice actions");
        boolean sendOn = RamblerEnhancementsSettings.readVoiceSendEnabled(this);
        String sendTriggers = RamblerEnhancementsSettings.readVoiceSendTriggers(this);
        addToggle("Voice send suffix",
                "Say a trigger phrase at the end of a dictation (e.g. \"pls send the link, hit send\") to strip it, insert the message, and tap Send automatically. Only fires in fields with a Send button.",
                sendOn, v -> RamblerEnhancementsSettings.writeVoiceSendEnabled(this, v));
        if (sendOn) {
            addRow("Send trigger phrases", sendTriggers.isEmpty() ? "No triggers configured (comma-separated)." : sendTriggers,
                    "Edit", true, () -> showInputDialog("Voice send triggers",
                            "Comma-separated end phrases (e.g. hit send, send it)", sendTriggers, false, false, val -> {
                                RamblerEnhancementsSettings.writeVoiceSendTriggers(this, val);
                                showToast("Saved send triggers.");
                                refreshUi();
                            }));
        }
        boolean searchOn = RamblerEnhancementsSettings.readVoiceSearchEnabled(this);
        String searchTriggers = RamblerEnhancementsSettings.readVoiceSearchTriggers(this);
        addToggle("Voice search suffix",
                "Say a trigger phrase at the end of a query (e.g. \"weather in tokyo, hit search\") to submit automatically in Search fields.",
                searchOn, v -> RamblerEnhancementsSettings.writeVoiceSearchEnabled(this, v));
        if (searchOn) {
            addRow("Search trigger phrases", searchTriggers.isEmpty() ? "No triggers configured (comma-separated)." : searchTriggers,
                    "Edit", true, () -> showInputDialog("Voice search triggers",
                            "Comma-separated end phrases (e.g. hit search, search it)", searchTriggers, false, false, val -> {
                                RamblerEnhancementsSettings.writeVoiceSearchTriggers(this, val);
                                showToast("Saved search triggers.");
                                refreshUi();
                            }));
        }
        boolean spokenEditOn = RamblerEnhancementsSettings.readSpokenEditCommandsEnabled(this);
        addToggle("Spoken edit commands",
                "Applies inline voice editing phrases like \"new line\", \"new paragraph\", \"scratch that\", \"delete last word\", and \"undo\" cleanly inside committed text.",
                spokenEditOn, v -> RamblerEnhancementsSettings.writeSpokenEditCommandsEnabled(this, v));
        if (spokenEditOn) {
            addToggle("Bangla spoken edit aliases",
                    "Also recognize Bengali spoken edit phrases (e.g. \"নতুন লাইন\", \"নতুন প্যারা\", \"শেষের শব্দ মুছো\", \"মুছে দাও\").",
                    RamblerEnhancementsSettings.readSpokenEditBanglaAliases(this),
                    v -> RamblerEnhancementsSettings.writeSpokenEditBanglaAliases(this, v));
        }

        addSectionHeader("Search bars");
        addToggle("Auto-strip period in search bars",
                "Automatically removes a trailing period when dictating into Search bars and browser address bars (preserves abbreviations like \"Dr.\" or \"e.g.\").",
                RamblerEnhancementsSettings.readSearchStripTrailingPeriod(this),
                v -> RamblerEnhancementsSettings.writeSearchStripTrailingPeriod(this, v));

        boolean autoSearchOn = RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(this);
        Set<String> autoSearchApps = RamblerEnhancementsSettings.readAutoSearchApps(this);
        Runnable openAutoSearchAppPicker = () -> withInstalledApps((apps, map) -> RamblerAppRuleDialogs.showAppPickerDialog(
                this, "Auto-search apps",
                "Dictation automatically submits Search bars (and browser address bars) only in the apps you select here.",
                RamblerEnhancementsSettings.readAutoSearchApps(this), apps, picked -> {
                    RamblerEnhancementsSettings.writeAutoSearchApps(this, picked);
                    showToast(picked.isEmpty() ? "Cleared auto-search apps."
                            : "Auto-search enabled for " + picked.size() + " app(s).");
                    refreshUi();
                }));
        addToggleRow("Auto-search on commit",
                "Immediately submits the search right after dictation finishes in your selected apps (no need to tap Search or say \"hit search\"). Only fires in Search bars and browser address bars.",
                autoSearchOn, checked -> {
                    RamblerEnhancementsSettings.writeAutoSearchOnCommitEnabled(this, checked);
                    refreshUi();
                    if (checked && RamblerEnhancementsSettings.readAutoSearchApps(this).isEmpty()) {
                        openAutoSearchAppPicker.run();
                    }
                });
        if (autoSearchOn || !autoSearchApps.isEmpty()) {
            addRow("Apps for auto-search",
                    autoSearchApps.isEmpty()
                            ? "No apps selected yet — tap to pick apps (e.g. Chrome, YouTube, Play Store, Settings)."
                            : RamblerCustomInstructionRules.formatPackageList(autoSearchApps, packageLabelCache, 4),
                    autoSearchApps.isEmpty() ? "Select apps" : plural(autoSearchApps.size(), "app", "apps"),
                    true, openAutoSearchAppPicker);
        }

        addSectionHeader("Spoken voice snippets");
        List<RamblerTextPipeline.SnippetRule> snippets = RamblerTextPipeline.readSnippets(this);
        for (RamblerTextPipeline.SnippetRule snippet : snippets) {
            addRow("\"" + snippet.trigger + "\"", "→ " + truncate(snippet.expansion, 80),
                    snippet.enabled ? "Snippet" : "Paused", true,
                    () -> RamblerProductivityDialogs.showSnippetEditorDialog(this, snippet,
                            updated -> { RamblerTextPipeline.upsertSnippet(this, updated); showToast("Saved snippet."); refreshUi(); },
                            () -> { RamblerTextPipeline.deleteSnippet(this, snippet.id); showToast("Deleted snippet."); refreshUi(); }));
        }
        addRow("+ Add spoken voice snippet",
                "Expand a spoken dictation phrase deterministically into an exact email, URL, handle, or template.",
                snippets.size() + " saved", true,
                () -> RamblerProductivityDialogs.showSnippetEditorDialog(this, null,
                        created -> { RamblerTextPipeline.upsertSnippet(this, created); showToast("Added snippet."); refreshUi(); }, null));

        addSectionHeader("Find & replace");
        List<RamblerTextPipeline.ReplaceRule> replaceRules = RamblerTextPipeline.readReplaceRules(this);
        Map<String, String> labels = packageLabelCache;
        for (RamblerTextPipeline.ReplaceRule rule : replaceRules) {
            StringBuilder meta = new StringBuilder("→ ").append(rule.replace.isEmpty() ? "(delete)" : rule.replace);
            if (rule.regex) meta.append(" · Regex");
            if (rule.wholeWord && !rule.regex) meta.append(" · Whole word");
            if (rule.caseSensitive) meta.append(" · Case");
            if (!rule.packages.isEmpty()) {
                meta.append(" · ").append(RamblerCustomInstructionRules.formatPackageList(rule.packages, labels, 2));
            }
            addRow("Replace \"" + rule.find + "\"", meta.toString(), rule.enabled ? "Active" : "Paused", true,
                    () -> withInstalledApps((apps, map) -> RamblerProductivityDialogs.showReplaceRuleEditorDialog(
                            this, rule, apps, map,
                            updated -> { RamblerTextPipeline.upsertReplaceRule(this, updated); showToast("Saved replace rule."); refreshUi(); },
                            () -> { RamblerTextPipeline.deleteReplaceRule(this, rule.id); showToast("Deleted replace rule."); refreshUi(); })));
        }
        addRow("+ Add find & replace rule",
                "Automatically fix recurring misspellings or formatting (plain text or regex, global or per-app).",
                replaceRules.size() + " saved", true,
                () -> withInstalledApps((apps, map) -> RamblerProductivityDialogs.showReplaceRuleEditorDialog(
                        this, null, apps, map,
                        created -> { RamblerTextPipeline.upsertReplaceRule(this, created); showToast("Added replace rule."); refreshUi(); }, null)));
    }

    // -------------------------------------------------------------------------
    // Dictionary, Contacts, History & Personalized Strip Sections
    // -------------------------------------------------------------------------

    private void buildDictionaryAndContactsSection() {
        if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) {
            ensureDictWordsLoadedAsync(false);
            addSectionHeader("Voice dictionary (MUSE_STATS)");
            boolean loaded = dictWordsLoaded;
            List<String> storedWords = loaded ? cachedDictWords : null;
            int dictCount = storedWords == null ? 0 : storedWords.size();
            if (loaded && dictCount > RamblerMuseStatsBridge.MAX_WORDS / 2) {
                addRow(dictCount >= RamblerMuseStatsBridge.MAX_WORDS ? "Dictionary is full" : "Dictionary is large",
                        dictCount + " words stored (limit " + RamblerMuseStatsBridge.MAX_WORDS
                                + "). Importing a typing dictionary from another keyboard pushes contact names into Rambler and makes dictation return them instead of what you said. Clear it and add words by hand.",
                        String.valueOf(dictCount), false, null);
            }
            addToggle("Use dictionary words", "Send stored MUSE_STATS biasing words with every Rambler dictation.",
                    RamblerEnhancementsSettings.readUseDictionaryWords(this), v -> RamblerEnhancementsSettings.writeUseDictionaryWords(this, v));
            boolean autoLearnOn = RamblerEnhancementsSettings.readAutoLearnFixesEnabled(this);
            addToggle("Learn from my fixes",
                    "Off by default. Watches how you correct dictated text and, only after the same correction appears twice, adds the corrected word here so Rambler recognises it next time. Never runs in password, PIN or incognito fields, stops at the dictionary limit, and adds at most "
                            + RamblerLearnedFixesTracker.SESSION_MAX_WORDS + " words per dictation session.",
                    autoLearnOn, v -> RamblerEnhancementsSettings.writeAutoLearnFixesEnabled(this, v));
            if (autoLearnOn) {
                addToggle("Show a confirmation when a word is learned",
                        "Briefly shows what was learned, for example: Rambler learned: \u2018heard\u2019 \u2192 \u2018meant\u2019. The words also appear under Stored words above.",
                        RamblerEnhancementsSettings.readAutoLearnToastEnabled(this), v -> RamblerEnhancementsSettings.writeAutoLearnToastEnabled(this, v));
            }
            List<RamblerLearnedFixes.FixRecord> allRecords = RamblerLearnedFixes.readRecords(this);
            boolean hasAnyFixes = !allRecords.isEmpty();
            if (autoLearnOn || hasAnyFixes) {
                List<RamblerLearnedFixes.FixRecord> activeFixes = RamblerLearnedFixes.readActiveFixes(this);
                List<RamblerLearnedFixes.FixRecord> allLearned = RamblerLearnedFixes.learned(allRecords);
                List<RamblerLearnedFixes.FixRecord> pendingFixes = RamblerLearnedFixes.tracking(allRecords);
                Set<String> nonBlocked = new HashSet<>();
                for (RamblerLearnedFixes.FixRecord r : allLearned) nonBlocked.add(r.id());
                for (RamblerLearnedFixes.FixRecord r : pendingFixes) nonBlocked.add(r.id());
                int blockedCount = 0;
                for (RamblerLearnedFixes.FixRecord r : allRecords) if (!nonBlocked.contains(r.id())) blockedCount++;
                String summary = activeFixes.size() + " active, " + pendingFixes.size() + " pending"
                        + (blockedCount > 0 ? (", " + blockedCount + " blocked") : "")
                        + (!autoLearnOn ? " (Auto-learn paused)" : "")
                        + (hasAnyFixes ? ". Tap to inspect, promote, pause, or delete." : ". Clearing the voice dictionary below also clears these.");
                addRow("Learned fixes", summary, Integer.toString(allRecords.size()),
                        hasAnyFixes, hasAnyFixes ? this::openLearnedFixesDialog : null);
            }
            boolean hasWords = loaded && storedWords != null && !storedWords.isEmpty();
            addRow("Stored words",
                    !loaded ? "Loading stored voice dictionary words…"
                            : (formatDictionaryStatus(storedWords) + (hasWords ? "\nTap to search or remove words." : "")),
                    !loaded ? "…" : (storedWords == null ? "Wait" : Integer.toString(storedWords.size())),
                    hasWords, hasWords ? () -> openWordBrowserDialog(storedWords) : null);
            addRow("+ Add words", "Enter names or jargon separated by commas or new lines.", "Add", true,
                    () -> showInputDialog("Add voice dictionary words", "One word/phrase per line or comma-separated.", "", false, false, raw -> {
                        LinkedHashSet<String> words = RamblerMuseStatsBridge.parseWordList(raw);
                        if (words.isEmpty()) { showToast("No valid words entered."); return; }
                        runAsync(() -> addWordsToDictionaryOnWorker(words, ".", "Dictionary not ready yet. Dictate once first."));
                    }));
            addDictionaryActionBar(hasWords);
        }

        if (isSectionAvailable(SECTION_DICTIONARY)) {
            addSectionHeader("Accuracy & matching");
            addToggle("Strict name & word guard",
                    "Instructs Gemini to bias toward your voice dictionary and contact names only on an exact phonetic match, preventing hallucinated contact names on ordinary words.",
                    RamblerEnhancementsSettings.readStrictBiasingGuardEnabled(this), v -> RamblerEnhancementsSettings.writeStrictBiasingGuardEnabled(this, v));
            RamblerUiFactory.addToggleRow(this, contentContainer, "Dual-stream phonetic arbitration", "EXPERIMENTAL",
                    "Runs a parallel unbiased recognition stream and grafts dictionary/contact edits only when phonetically confirmed (~2× voice upload bandwidth).",
                    RamblerEnhancementsSettings.readDualStreamArbitrationEnabled(this), checked -> {
                        RamblerEnhancementsSettings.writeDualStreamArbitrationEnabled(this, checked);
                        refreshUi();
                    });
        }

        if (RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
            addSectionHeader("Contact names");
            boolean granted = RamblerContactsRuntime.hasContactsPermission(this);
            int seededCount = RamblerContactsRuntime.readSeededCount(this);
            addRow("Sync contact names",
                    granted ? ("Permission granted · " + seededCount + " synced so far. Tap to add new contacts (up to " + RamblerContactsRuntime.MAX_NAMES + ").")
                            : ("Tap to grant Contacts permission and seed up to " + RamblerContactsRuntime.MAX_NAMES + " contact names into Rambler's voice dictionary."),
                    granted ? (seededCount + " synced") : "Grant", true, () -> {
                        if (!RamblerContactsRuntime.hasContactsPermission(this)) {
                            requestPermissions(new String[]{Manifest.permission.READ_CONTACTS}, REQ_CONTACTS_PERMISSION);
                            return;
                        }
                        syncContactsNow();
                    });
            if (seededCount > 0) {
                addRow("Reset sync history",
                        "Clears the local record of already-seeded contacts so removed contacts can be synced again.",
                        "Reset", true, () -> showConfirmDialog("Reset contact sync history?",
                                "Existing words in the dictionary stay, and removed contacts will be eligible to sync again.", () -> {
                                    RamblerContactsRuntime.resetSeededMemory(this);
                                    showToast("Contact sync history cleared.");
                                    refreshUi();
                                }));
            }
        }
    }

    private void addWordsToDictionaryOnWorker(
            LinkedHashSet<String> words, String successSuffix, String notReadyMsg) {
        Context appCtx = appContext();
        List<String> before = RamblerMuseStatsBridge.readWords(appCtx);
        int beforeCount = before == null ? 0 : before.size();
        boolean ok = RamblerMuseStatsBridge.addWords(appCtx, words);
        boolean atCeiling = !ok && RamblerMuseStatsBridge.isAtCeiling(appCtx);
        int delta = 0;
        if (ok) {
            List<String> after = RamblerMuseStatsBridge.readWords(appCtx);
            delta = after != null ? Math.max(0, after.size() - beforeCount) : words.size();
        }
        int finalDelta = delta;
        mainHandler.post(() -> {
            if (!RamblerUiFactory.isUsable(this)) return;
            showToast(ok ? ("Added " + finalDelta + " word(s)" + successSuffix)
                    : (atCeiling ? "Dictionary is full (500-word limit)." : notReadyMsg));
            if (ok) invalidateDictWordsCacheAndReload();
            refreshUi();
        });
    }

    private void addDictionaryActionBar(boolean hasWords) {
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(this);
        LinearLayout bar = RamblerUiFactory.rowCenter(this);
        bar.addView(makeActionChip("Import (.txt)", true, pal, () -> {
            try {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("text/*");
                startActivityForResult(intent, REQ_IMPORT_WORDS);
            } catch (Throwable err) {
                Log.w(TAG, "Import picker failed", err);
                showToast("Could not open file picker.");
            }
        }), RamblerUiFactory.weight1(this, 0, 8));
        bar.addView(makeActionChip("Export (.txt)", hasWords, pal, () -> {
            List<String> words = cachedDictWords;
            if (!dictWordsLoaded || words == null) { showToast("Dictionary not ready yet. Dictate once first."); return; }
            if (words.isEmpty()) { showToast("Voice dictionary is empty."); return; }
            pendingExportKind = EXPORT_KIND_WORDS;
            try {
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_TITLE, EXPORT_FILE_NAME);
                startActivityForResult(intent, REQ_EXPORT_WORDS);
            } catch (Throwable err) {
                Log.w(TAG, "Export picker failed", err);
                pendingExportKind = null;
                showToast("Could not open save dialog.");
            }
        }), RamblerUiFactory.weight1(this, 0, 8));
        bar.addView(makeActionChip("Clear all", hasWords, pal, () -> showConfirmDialog(
                "Clear all voice dictionary words?", "This removes all words from Rambler's MUSE_STATS list.",
                () -> runAsync(() -> {
                    RamblerLearnedFixes.clearAll(this);
                    boolean ok = RamblerMuseStatsBridge.clearAllWords(this);
                    mainHandler.post(() -> {
                        if (!RamblerUiFactory.isUsable(this)) return;
                        showToast(ok ? "Cleared Rambler voice dictionary." : "Dictionary not ready yet.");
                        if (ok) invalidateDictWordsCacheAndReload();
                        refreshUi();
                    });
                }))), RamblerUiFactory.weight1());
        contentContainer.addView(bar, RamblerUiFactory.matchWrap(this, 0, 9));
    }

    private TextView makeActionChip(
            String label, boolean enabled, RamblerWaveformDialogs.Palette pal, Runnable onClick) {
        TextView btn = RamblerUiFactory.text(this, label, 13f, enabled ? pal.accent : pal.secondary, true);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(10), dp(12), dp(10), dp(12));
        btn.setBackground(RamblerWaveformDialogs.tileBackground(this, false));
        btn.setAlpha(enabled ? 1.0f : 0.5f);
        btn.setEnabled(enabled);
        btn.setClickable(enabled);
        btn.setFocusable(enabled);
        if (enabled && onClick != null) btn.setOnClickListener(v -> onClick.run());
        return btn;
    }

    private void openLearnedFixesDialog() {
        List<RamblerLearnedFixes.FixRecord> allRecords = RamblerLearnedFixes.readRecords(this);
        if (allRecords.isEmpty()) { showToast("No learned or pending fixes recorded yet."); return; }
        Set<String> disabledIds = RamblerLearnedFixes.readDisabledIds(this);
        List<RamblerLearnedFixes.FixRecord> learned = RamblerLearnedFixes.learned(allRecords);
        List<RamblerLearnedFixes.FixRecord> pending = RamblerLearnedFixes.tracking(allRecords);
        Set<String> learnedIds = new HashSet<>();
        for (RamblerLearnedFixes.FixRecord f : learned) learnedIds.add(f.id());

        Set<String> seenIds = new HashSet<>();
        List<RamblerLearnedFixes.FixRecord> items = new ArrayList<>(allRecords.size());
        for (RamblerLearnedFixes.FixRecord f : learned) if (seenIds.add(f.id())) items.add(f);
        for (RamblerLearnedFixes.FixRecord p : pending) if (seenIds.add(p.id())) items.add(p);
        for (RamblerLearnedFixes.FixRecord r : allRecords) if (seenIds.add(r.id())) items.add(r);

        String[] labels = new String[items.size()];
        for (int i = 0; i < items.size(); i++) {
            RamblerLearnedFixes.FixRecord r = items.get(i);
            String state = learnedIds.contains(r.id()) ? (disabledIds.contains(r.id()) ? "Paused" : "Learned")
                    : ((r.contradictions > 0 || r.count >= RamblerLearnedFixes.MINIMUM_COUNT) ? "Blocked" : "Pending");
            labels[i] = r.heard + " \u2192 " + r.meant + "  [" + state + ", \u00d7" + r.count + "]";
        }
        showTrackedDialog(this, new AlertDialog.Builder(this)
                .setTitle("Learned fixes (" + items.size() + ")")
                .setItems(labels, (d, which) -> {
                    RamblerLearnedFixes.FixRecord chosen = items.get(which);
                    boolean isLearned = learnedIds.contains(chosen.id());
                    boolean isDisabled = disabledIds.contains(chosen.id());
                    AlertDialog.Builder act = new AlertDialog.Builder(this)
                            .setTitle(chosen.heard + " \u2192 " + chosen.meant)
                            .setMessage("Seen " + chosen.count + " time(s)"
                                    + (chosen.contradictions > 0 ? " (" + chosen.contradictions + " contradicting edit(s))" : ""))
                            .setNegativeButton("Cancel", null)
                            .setNeutralButton("Delete", (d2, w2) -> {
                                RamblerLearnedFixes.deleteRecord(this, chosen.id());
                                showToast("Deleted fix.");
                                refreshUi();
                            });
                    if (isLearned) {
                        act.setPositiveButton(isDisabled ? "Enable" : "Disable", (d2, w2) -> {
                            RamblerLearnedFixes.setFixDisabled(this, chosen.id(), !isDisabled);
                            showToast(isDisabled ? "Fix enabled." : "Fix paused.");
                            refreshUi();
                        });
                    } else {
                        act.setPositiveButton("Promote now", (d2, w2) -> {
                            RamblerLearnedFixes.promoteRecordNow(this, chosen.id(), System.currentTimeMillis());
                            String targetWord = chosen.meant;
                            Context appCtx = appContext();
                            runAsync(() -> {
                                boolean seeded = RamblerMuseStatsBridge.addWords(appCtx, Collections.singletonList(targetWord));
                                boolean atCeiling = !seeded && RamblerMuseStatsBridge.isAtCeiling(appCtx);
                                mainHandler.post(() -> {
                                    if (!RamblerUiFactory.isUsable(this)) return;
                                    if (seeded) invalidateDictWordsCacheAndReload();
                                    showToast(seeded ? ("Promoted & added \"" + targetWord + "\" to voice dictionary.")
                                            : (atCeiling ? "Dictionary is full (500-word limit)."
                                                    : "Promoted fix (dictate once to seed into voice dictionary)."));
                                    refreshUi();
                                });
                            });
                        });
                    }
                    showTrackedDialog(this, act);
                })
                .setNegativeButton("Close", null));
    }

    private void openWordBrowserDialog(List<String> storedWords) {
        RamblerProductivityDialogs.showWordBrowserDialog(this, storedWords, (word, onRemoved) -> runAsync(() -> {
            boolean ok = RamblerMuseStatsBridge.removeWord(this, word);
            mainHandler.post(() -> {
                if (!RamblerUiFactory.isUsable(this)) return;
                if (ok) {
                    showToast("Removed \"" + word + "\".");
                    onRemoved.run();
                    invalidateDictWordsCacheAndReload();
                    refreshUi();
                } else {
                    showToast("Could not remove word.");
                }
            });
        }));
    }

    private void buildHistorySection() {
        int savedCount = RamblerTextPipeline.readHistory(this).size();
        contentContainer.addView(RamblerStatsCardView.buildCard(this, false, null, this::refreshUi),
                RamblerUiFactory.matchWrap(this, 0, 10));
        addToggle("Track local dictation stats",
                "Counts words, sessions, WPM, cloud latency, and time saved privately on device (no dictated text stored).",
                RamblerEnhancementsSettings.readStatsEnabled(this), v -> RamblerEnhancementsSettings.writeStatsEnabled(this, v));
        addSectionHeader("Recent dictations");
        addToggle("Keep local dictation history",
                "Privately stores your last " + RamblerTextPipeline.MAX_HISTORY_ENTRIES + " Rambler dictations on device (excluded from JSON backups).",
                RamblerEnhancementsSettings.readHistoryEnabled(this), v -> RamblerEnhancementsSettings.writeHistoryEnabled(this, v));
        addRow("View dictation history",
                savedCount == 0 ? "No dictations saved yet. Tap to open history."
                        : "Tap to browse, search, copy, or delete your saved local dictations.",
                savedCount == 0 ? "Empty" : (savedCount + " saved"), true, () -> openSection(SECTION_HISTORY_LIST));
    }

    private void buildHistoryListSection() {
        ensureInstalledAppsLoadedAsync();
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(this);
        List<RamblerTextPipeline.HistoryEntry> entries = new ArrayList<>(RamblerTextPipeline.readHistory(this));

        RamblerUiFactory.SearchBarViews search = RamblerUiFactory.searchBar(
                this, "Search " + entries.size() + " dictations or apps…", historySearchQuery, "Clear all", pal, null);
        Runnable syncClearBtn = () -> {
            boolean has = !entries.isEmpty();
            search.actionBtn.setTextColor(has ? pal.accent : pal.secondary);
            search.actionBtn.setAlpha(has ? 1.0f : 0.5f);
            search.actionBtn.setClickable(has);
            search.actionBtn.setFocusable(has);
        };
        syncClearBtn.run();
        contentContainer.addView(search.container, RamblerUiFactory.matchWrap(this, 4, 10));

        LinearLayout listBox = RamblerUiFactory.col(this);
        contentContainer.addView(listBox, RamblerUiFactory.matchWrap());
        SimpleDateFormat fmt = new SimpleDateFormat("MMM d, HH:mm", Locale.getDefault());

        Runnable[] rebuildList = new Runnable[1];
        rebuildList[0] = () -> {
            Map<String, String> labels = packageLabelCache;
            String query = historySearchQuery == null ? "" : historySearchQuery.trim().toLowerCase(Locale.ROOT);
            listBox.removeAllViews();
            int shown = 0;
            for (RamblerTextPipeline.HistoryEntry entry : entries) {
                String appName = (labels != null && !entry.packageName.isEmpty() && labels.containsKey(entry.packageName))
                        ? labels.get(entry.packageName)
                        : (entry.packageName.isEmpty() ? "Unknown app" : entry.packageName);
                if (!query.isEmpty()
                        && !entry.text.toLowerCase(Locale.ROOT).contains(query)
                        && !appName.toLowerCase(Locale.ROOT).contains(query)
                        && !entry.packageName.toLowerCase(Locale.ROOT).contains(query)) {
                    continue;
                }
                shown++;
                LinearLayout card = RamblerUiFactory.card(this, 14, 11, false);
                card.setClickable(true);
                card.setFocusable(true);
                card.setOnClickListener(v -> {
                    RamblerProductivityDialogs.copyToClipboard(this, entry.text);
                    showToast("Copied to clipboard.");
                });
                card.setOnLongClickListener(v -> {
                    RamblerFixAndLearnDialog.show(this, entry, appName, RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY, null);
                    return true;
                });

                LinearLayout metaRow = RamblerUiFactory.rowCenter(this);
                String ts = entry.timestampMs > 0 ? fmt.format(new Date(entry.timestampMs)) : "";
                metaRow.addView(RamblerUiFactory.text(this, ts.isEmpty() ? appName : (appName + " · " + ts), 11f, pal.accent, true),
                        RamblerUiFactory.weight1());
                metaRow.addView(RamblerUiFactory.linkAction(this, "Fix & learn", 11f, pal.accent, 8, 2, 8, 2,
                        () -> RamblerFixAndLearnDialog.show(this, entry, appName, RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY, null)));
                metaRow.addView(RamblerUiFactory.linkAction(this, "Delete", 11f, pal.secondary, 8, 2, 2, 2, () -> {
                    RamblerTextPipeline.deleteHistoryEntry(this, entry.id);
                    entries.remove(entry);
                    search.input.setHint("Search " + entries.size() + " dictations or apps…");
                    syncClearBtn.run();
                    rebuildList[0].run();
                }));
                card.addView(metaRow);
                card.addView(RamblerUiFactory.text(this, entry.text, 13f, pal.primary, false), RamblerUiFactory.matchWrap(this, 4, 0));
                listBox.addView(card, RamblerUiFactory.matchWrap(this, 0, 8));
            }
            if (shown == 0) {
                listBox.addView(RamblerUiFactory.emptyMessage(this,
                        entries.isEmpty() ? "No dictations saved yet. Tap any future dictation here to copy it."
                                : "No matching dictations.", pal));
            }
        };

        search.actionBtn.setOnClickListener(v -> {
            if (entries.isEmpty()) return;
            showConfirmDialog("Clear dictation history?",
                    "Delete all " + entries.size() + " saved local dictations?", () -> {
                        RamblerTextPipeline.clearHistory(this);
                        entries.clear();
                        refreshUi();
                    });
        });
        RamblerUiFactory.onTextChanged(search.input, text -> { historySearchQuery = text; rebuildList[0].run(); });
        historyListRefreshCallback = rebuildList[0];
        rebuildList[0].run();
    }

    private void buildPersonalizedStripSection() {
        addSectionHeader("Saved Strip Entries Manager");
        List<RamblerAtMentionStore.Entry> entries = RamblerAtMentionStore.readEntries(this);
        int totalCount = entries.size(), pinnedCount = 0, snippetCount = 0, commandCount = 0,
                hashtagCount = 0, mentionCount = 0, mailNumCount = 0;
        for (RamblerAtMentionStore.Entry e : entries) {
            if (e == null || e.token == null || e.token.isEmpty()) continue;
            if (e.pinned) pinnedCount++;
            if (e.isSlashSnippet()) snippetCount++;
            else if (e.token.startsWith("/")) commandCount++;
            if (e.token.startsWith("#")) hashtagCount++;
            else if (e.token.startsWith("@")) mentionCount++;
            else if (!e.token.startsWith("/")) mailNumCount++;
        }

        StringBuilder statsSummary = new StringBuilder()
                .append(totalCount).append(" saved · ").append(pinnedCount).append(" pinned · ")
                .append(snippetCount).append(" /snippets · ").append(commandCount).append(" /commands\n")
                .append(mentionCount).append(" @mentions · ").append(hashtagCount).append(" #hashtags · ")
                .append(mailNumCount).append(" emails/numbers");
        if (totalCount > 0) {
            statsSummary.append("\nRecent: ");
            int shown = 0, limit = Math.min(totalCount, PREVIEW_WORD_LIMIT);
            for (int i = 0; i < totalCount && shown < limit; i++) {
                RamblerAtMentionStore.Entry e = entries.get(i);
                if (e == null || e.token == null || e.token.isEmpty()) continue;
                if (shown++ > 0) statsSummary.append(", ");
                statsSummary.append(e.pinned ? ("★" + e.token) : e.token);
            }
            if (totalCount > limit) statsSummary.append(" (+").append(totalCount - limit).append(" more)");
        }
        addRow("Saved strip entries", statsSummary.toString(), totalCount + " saved", false, null);

        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(this);
        TextView ctaButton = RamblerUiFactory.text(this,
                "Open full Strip Manager (search, pin, /snippets, bulk delete)", 15f, pal.accent, true);
        ctaButton.setGravity(Gravity.CENTER);
        ctaButton.setPadding(dp(16), dp(14), dp(16), dp(14));
        ctaButton.setBackground(RamblerWaveformDialogs.tileBackground(this, true));
        ctaButton.setClickable(true);
        ctaButton.setFocusable(true);
        ctaButton.setOnClickListener(v -> {
            if (!RamblerUiFactory.isUsable(this)) return;
            dismissStripManagerDialog();
            activeStripManagerDialog = RamblerStripManagerDialog.show(
                    this, this::refreshUi, () -> activeStripManagerDialog = null);
        });
        contentContainer.addView(ctaButton, RamblerUiFactory.matchWrap(this, 0, 10));
        addFooterNote("Master switches & quick-add live in Patches → Keyboard → Personalized Strip (@, /, #, Emails)", 2);
    }

    // -------------------------------------------------------------------------
    // Background Loaders & Static Model Pack Callback
    // -------------------------------------------------------------------------

    private void ensureDictWordsLoadedAsync(boolean forceRefresh) {
        if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) return;
        if (loadingDictWords) {
            if (forceRefresh) dictWordsReloadPending = true;
            return;
        }
        if (dictWordsLoaded && !forceRefresh) return;
        loadingDictWords = true;
        dictWordsReloadPending = false;
        Context appCtx = appContext();
        runAsync(() -> {
            List<String> loaded = null;
            try {
                List<String> raw = RamblerMuseStatsBridge.readWords(appCtx);
                loaded = raw == null ? null : Collections.unmodifiableList(new ArrayList<>(raw));
            } catch (Throwable ignored) {
            }
            cachedDictWords = loaded;
            dictWordsLoaded = true;
            loadingDictWords = false;
            boolean needsAnotherPass = dictWordsReloadPending;
            dictWordsReloadPending = false;
            mainHandler.post(() -> {
                if (!RamblerUiFactory.isUsable(this)) return;
                if (needsAnotherPass) { ensureDictWordsLoadedAsync(true); return; }
                if (activeSection == null || SECTION_DICTIONARY.equals(activeSection)) refreshUi();
            });
        });
    }

    private void invalidateDictWordsCacheAndReload() {
        dictWordsLoaded = false;
        ensureDictWordsLoadedAsync(true);
    }

    private interface InstalledAppsCallback {
        void onReady(List<RamblerCustomInstructionRules.AppEntry> apps, Map<String, String> labels);
    }

    private static final class PendingInstalledAppsRequest {
        final String expectedSection;
        final InstalledAppsCallback callback;

        PendingInstalledAppsRequest(String expectedSection, InstalledAppsCallback callback) {
            this.expectedSection = expectedSection;
            this.callback = callback;
        }
    }

    private static final class ModelPackDownloadCallback implements RamblerDirectAsrModelManager.DownloadCallback {
        private final Context appCtx;
        private final WeakReference<RamblerEnhancementsActivity> activityRef;
        private final Handler mainHandler = new Handler(Looper.getMainLooper());
        private int lastBucket = -1;

        ModelPackDownloadCallback(Context appCtx, RamblerEnhancementsActivity activity) {
            this.appCtx = appCtx;
            this.activityRef = new WeakReference<>(activity);
        }

        @Override
        public void onProgress(RamblerDirectAsrModelManager.DownloadProgressSnapshot snap) {
            int bucket = snap == null ? -1 : snap.percent / 10;
            if (bucket == lastBucket) return;
            lastBucket = bucket;
            postToActivity(RamblerEnhancementsActivity::refreshUi);
        }

        @Override
        public void onCompleted(RamblerDirectAsrModelManager.ModelPackDescriptor p, File dir, String sha) {
            RamblerEnhancementsSettings.writeDirectAsrPackId(appCtx, p.id);
            postToActivity(act -> { act.showToast("Installed " + p.displayName); act.refreshUi(); });
        }

        @Override
        public void onError(String packId, String msg) {
            postToActivity(act -> { act.showToast("Download failed: " + msg); act.refreshUi(); });
        }

        private void postToActivity(Consumer<RamblerEnhancementsActivity> action) {
            mainHandler.post(() -> {
                RamblerEnhancementsActivity act = activityRef.get();
                if (RamblerUiFactory.isUsable(act)) action.accept(act);
            });
        }
    }

    private void ensureInstalledAppsLoadedAsync() {
        if (installedAppsCache != null) return;
        refreshUiAfterInstalledAppsLoad = true;
        startInstalledAppsScanIfNeeded();
    }

    void withInstalledApps(InstalledAppsCallback callback) {
        if (callback == null || !RamblerUiFactory.isUsable(this)) return;
        List<RamblerCustomInstructionRules.AppEntry> cached = installedAppsCache;
        Map<String, String> cachedLabels = packageLabelCache;
        if (cached != null && cachedLabels != null) {
            if (isActivityResumed) callback.onReady(cached, cachedLabels);
            return;
        }
        pendingInstalledAppsRequests.add(new PendingInstalledAppsRequest(activeSection, callback));
        if (!loadingInstalledApps) showToast("Loading installed apps…");
        startInstalledAppsScanIfNeeded();
    }

    private void startInstalledAppsScanIfNeeded() {
        if (loadingInstalledApps) return;
        loadingInstalledApps = true;
        Context appCtx = appContext();
        runAsync(() -> {
            List<RamblerCustomInstructionRules.AppEntry> apps = RamblerCustomInstructionRules.loadInstalledLauncherApps(appCtx);
            Map<String, String> labels = new HashMap<>();
            for (RamblerCustomInstructionRules.AppEntry entry : apps) labels.put(entry.packageName, entry.label);
            installedAppsCache = apps;
            packageLabelCache = labels;
            loadingInstalledApps = false;
            mainHandler.post(() -> {
                List<PendingInstalledAppsRequest> requests = new ArrayList<>(pendingInstalledAppsRequests);
                pendingInstalledAppsRequests.clear();
                boolean shouldRefresh = refreshUiAfterInstalledAppsLoad;
                refreshUiAfterInstalledAppsLoad = false;
                if (!RamblerUiFactory.isUsable(this)) return;
                if (shouldRefresh) {
                    if (SECTION_HISTORY_LIST.equals(activeSection) && historyListRefreshCallback != null) {
                        historyListRefreshCallback.run();
                    } else {
                        refreshUi();
                    }
                }
                for (PendingInstalledAppsRequest req : requests) {
                    if (isActivityResumed && RamblerUiFactory.isUsable(this)
                            && Objects.equals(activeSection, req.expectedSection)) {
                        req.callback.onReady(apps, labels);
                    }
                }
            });
        });
    }

    private void syncContactsNow() {
        RamblerContactsRuntime.syncNowAsync(this, result -> mainHandler.post(() -> {
            if (!RamblerUiFactory.isUsable(this)) return;
            String msg = switch (result.getStatus()) {
                case ADDED -> { invalidateDictWordsCacheAndReload(); yield "Synced " + result.getAddedCount() + " contact names."; }
                case UP_TO_DATE -> "Contact names are already up to date.";
                case NO_PERMISSION -> "Contacts permission not granted.";
                case STORE_NOT_READY -> "Rambler dictionary isn't ready yet. Dictate once and try again.";
                case BUSY -> "Contact sync is already running.";
                default -> "Contact sync failed.";
            };
            showToast(msg);
            refreshUi();
        }));
    }

    // -------------------------------------------------------------------------
    // Color Pickers & Styled Choice Dialogs
    // -------------------------------------------------------------------------

    private void openWaveformColorDialog(
            boolean orbOnly, boolean isProcessing, String title, String currentColor,
            String currentSelection, String customColor, RamblerWaveformSettings.SettingsSnapshot snapshot) {
        String[] summaries = {
                "Adaptive Hex palette", "System accent", "Blue · Iris · Sky",
                "Terracotta · Cream", "Teal · Cyan · Ice", "Periwinkle · Rose · Gold",
                COLOR_VALUES[6], COLOR_VALUES[7], COLOR_VALUES[8], COLOR_VALUES[9],
                COLOR_VALUES[10], COLOR_VALUES[11], COLOR_VALUES[12], COLOR_VALUES[13],
                customColor == null ? "" : customColor
        };
        RamblerWaveformDialogs.showPaletteDialog(
                this, title, isProcessing ? PROCESSING_COLOR_LABELS : LISTENING_COLOR_LABELS,
                summaries, COLOR_VALUES, currentSelection, snapshot, isProcessing,
                () -> openWaveformCustomColorDialog(orbOnly, isProcessing, title, currentColor, customColor, snapshot),
                selected -> {
                    if (orbOnly) {
                        if (isProcessing) RamblerWaveformSettings.writeOrbProcessingColor(this, selected);
                        else RamblerWaveformSettings.writeOrbListeningColor(this, selected);
                    } else {
                        if (isProcessing) RamblerWaveformSettings.writeProcessingColor(this, selected);
                        else RamblerWaveformSettings.writeListeningColor(this, selected);
                    }
                    refreshUi();
                });
    }

    private void openWaveformCustomColorDialog(
            boolean orbOnly, boolean isProcessing, String title, String currentColor,
            String customColor, RamblerWaveformSettings.SettingsSnapshot snapshot) {
        String fallback = isProcessing
                ? RamblerWaveformSettings.DEFAULT_CUSTOM_PROCESSING_HEX
                : RamblerWaveformSettings.DEFAULT_CUSTOM_LISTENING_HEX;
        String initial = customColor != null ? customColor
                : (RamblerWaveformSettings.tryNormalizeColorHex(currentColor) != null ? currentColor : fallback);
        RamblerWaveformDialogs.showColorPickerDialog(this, title, initial, snapshot, isProcessing, selectedHex -> {
            if (orbOnly) {
                if (isProcessing) RamblerWaveformSettings.writeOrbProcessingCustomColor(this, selectedHex);
                else RamblerWaveformSettings.writeOrbListeningCustomColor(this, selectedHex);
            } else {
                if (isProcessing) RamblerWaveformSettings.writeProcessingCustomColor(this, selectedHex);
                else RamblerWaveformSettings.writeListeningCustomColor(this, selectedHex);
            }
            refreshUi();
        });
    }

    private void showAutoPunctuationModeDialog(String currentMode) {
        RamblerUiFactory.showSingleChoiceDialog(this, "Auto-punctuation style",
                new String[]{
                        "Smart (Recommended)\nAdds Bengali dari (।) for statements and question marks (?) for Bengali/English questions.",
                        "Dari only (।)\nOnly adds trailing Bengali dari (।) without adding question or exclamation marks.",
                        "Off\nLeaves sentence endings untouched."
                },
                new String[]{RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_SMART,
                        RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_DARI_ONLY,
                        RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_OFF},
                currentMode, chosen -> {
                    RamblerEnhancementsSettings.writeAutoPunctuationMode(this, chosen);
                    RamblerEnhancementsSettings.writeAutoPunctuationEnabled(this,
                            !RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_OFF.equals(chosen));
                    showToast("Auto-punctuation: " + displayAutoPunctuationMode(chosen));
                    refreshUi();
                });
    }

    private void showDictationSoundsStyleDialog(String currentStyle) {
        String[] values = {
                RamblerEnhancementsSettings.SOUND_STYLE_SOFT, RamblerEnhancementsSettings.SOUND_STYLE_CLICK,
                RamblerEnhancementsSettings.SOUND_STYLE_WOOD, RamblerEnhancementsSettings.SOUND_STYLE_THOCK,
                RamblerEnhancementsSettings.SOUND_STYLE_CLASSIC
        };
        String[] titles = new String[values.length], descs = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            titles[i] = RamblerDictationSounds.displayStyleName(values[i]);
            descs[i] = RamblerDictationSounds.describeStyle(values[i]);
        }
        RamblerUiFactory.showStyledChoiceDialog(this, "Dictation sound style", "Tap any style to audition Start \u2192 Commit.",
                values, titles, descs, currentStyle, false, "Done", RamblerDictationSounds::cancelAudition, chosen -> {
                    RamblerEnhancementsSettings.writeDictationSoundsStyle(this, chosen);
                    if (!RamblerDictationSounds.auditionStyle(this, chosen, RamblerEnhancementsSettings.readDictationSoundsVolume(this))) {
                        showToast("Phone is on Silent/Vibrate — turn up volume or connect earbuds to audition.");
                    }
                    refreshUi();
                });
    }

    private void showDictationSoundsVolumeDialog(String currentVolume) {
        RamblerUiFactory.showStyledChoiceDialog(this, "Dictation sound volume",
                "Tap a level to preview against your system UI volume.",
                new String[]{RamblerEnhancementsSettings.SOUND_VOLUME_SUBTLE,
                        RamblerEnhancementsSettings.SOUND_VOLUME_MEDIUM,
                        RamblerEnhancementsSettings.SOUND_VOLUME_LOUD},
                new String[]{"Subtle (Recommended)", "Medium", "Loud"},
                new String[]{"Gentle background feedback for quiet rooms and earbuds.",
                        "Clear everyday volume for walking or desk use.",
                        "Full cue level for noisy environments."},
                currentVolume, false, "Done", RamblerDictationSounds::cancelAudition, chosen -> {
                    RamblerEnhancementsSettings.writeDictationSoundsVolume(this, chosen);
                    if (!RamblerDictationSounds.previewCue(this, RamblerEnhancementsSettings.readDictationSoundsStyle(this),
                            chosen, RamblerDictationSounds.Cue.START)) {
                        showToast("Phone is on Silent/Vibrate — turn up volume or connect earbuds to audition.");
                    }
                    refreshUi();
                });
    }

    private void showSpacebarModeDialog(String currentMode) {
        RamblerUiFactory.showStyledChoiceDialog(this, "Spacebar trigger mode",
                "Choose how holding the spacebar controls Rambler.",
                new String[]{RamblerEnhancementsSettings.SPACEBAR_MODE_HYBRID,
                        RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD,
                        RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE},
                new String[]{"Smart hybrid (Recommended)", "Hold to talk (Push-to-Talk)", "Toggle (Hands-free)"},
                new String[]{
                        "Quick release stays hands-free; keep holding while speaking and release to transcribe.",
                        "Hold the spacebar while speaking; lifting your thumb immediately stops & transcribes.",
                        "Hold to start, lift your thumb and talk freely; stop via auto-stop, mic, or another long-press."
                },
                currentMode, true, null, null, chosen -> {
                    RamblerEnhancementsSettings.writeSpacebarLongPressMode(this, chosen);
                    showToast("Spacebar mode: " + displaySpacebarMode(chosen));
                    refreshUi();
                });
    }

    private void showCustomInstructionPresetsDialog() {
        String[] values = {"concise", "email", "casual", "bullets", "tech"};
        String[] titles = {"Concise & direct", "Professional email", "Casual chat (WhatsApp / Messenger)",
                "Structured bullet notes", "Technical & coding terms"};
        String[] prompts = {
                "Remove filler words (um, uh, like) and keep sentences crisp, natural, and direct without changing meaning.",
                "Format dictated messages in clear, polite professional email prose with clean paragraph breaks and punctuation.",
                "Keep tone warm, natural, and conversational for chat apps; skip stiff formality and avoid unnecessary trailing periods on short replies.",
                "When I list multiple items or steps, format them cleanly as concise bullet points.",
                "Preserve technical terms, library names, camelCase identifiers, CLI flags, and version numbers accurately in English."
        };
        RamblerUiFactory.showStyledChoiceDialog(this, "Rambler custom instruction presets",
                "Pick a starter prompt for Default instruction (you can customize it anytime).",
                values, titles, prompts, "", true, null, null, chosen -> {
                    int idx = indexOf(values, chosen);
                    boolean ok = RamblerMuseStatsBridge.writeCustomInstruction(this, prompts[idx]);
                    showToast(ok ? ("Applied preset: " + titles[idx]) : "Could not save custom instructions.");
                    refreshUi();
                });
    }

    private void showBluetoothAudioModeDialog(String currentMode) {
        RamblerUiFactory.showStyledChoiceDialog(this, "Bluetooth earbuds mic mode",
                "Fix the 2–4 second delay when voice typing with Bluetooth earbuds.",
                new String[]{RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_PHONE_MIC,
                        RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST,
                        RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_STOCK},
                new String[]{"Instant phone mic (0ms delay · Recommended)", "Fast earbuds mic (Keep SCO warm)", "Stock Gboard default"},
                new String[]{
                        "Uses the phone's built-in mic while wearing Bluetooth earbuds — zero 2–4s SCO lag, no cut-off first words, stereo music stays crisp (wired/USB headsets still used automatically).",
                        "Speaks into your Bluetooth earbuds mic with a tighter 800ms timeout and keeps SCO warm between sentences so back-to-back dictations start instantly.",
                        "Leaves Gboard's default Bluetooth audio routing untouched."
                },
                currentMode, true, null, null, chosen -> {
                    RamblerEnhancementsSettings.writeBluetoothAudioMode(this, chosen);
                    showToast("Bluetooth audio: " + displayBluetoothAudioMode(chosen));
                    refreshUi();
                });
    }

    private void showBluetoothKeepWarmDialog(int currentSec) {
        RamblerUiFactory.showStyledChoiceDialog(this, "Keep earbuds mic warm",
                "How long to keep Bluetooth SCO ready between consecutive dictations.",
                new String[]{"15", "30", "60", "120"},
                new String[]{"15 seconds", "30 seconds (Recommended)", "60 seconds", "120 seconds"},
                new String[]{
                        "Quick battery-friendly warm window; stereo audio returns after 15s idle.",
                        "Balanced warm window for multi-sentence dictation; releases immediately when keyboard closes.",
                        "Great for long voice-chat replies with pauses between thoughts.",
                        "Extended hands-free warm window while typing continuously."
                },
                String.valueOf(currentSec), true, null, null, chosen -> {
                    try {
                        int sec = Integer.parseInt(chosen);
                        RamblerEnhancementsSettings.writeBluetoothScoKeepWarmSec(this, sec);
                        showToast("Keep-warm window: " + sec + "s");
                        refreshUi();
                    } catch (NumberFormatException ignored) {
                    }
                });
    }

    private void showSpacebarSwipeDirectionDialog(String currentDir) {
        RamblerUiFactory.showStyledChoiceDialog(this, "Spacebar swipe direction",
                "Choose how horizontal swipes on the Spacebar cycle languages.",
                new String[]{RamblerEnhancementsSettings.SPACEBAR_SWIPE_DIR_RIGHT_NEXT,
                        RamblerEnhancementsSettings.SPACEBAR_SWIPE_DIR_LEFT_NEXT},
                new String[]{"Right = Next · Left = Previous (Ridmik default)", "Left = Next · Right = Previous"},
                new String[]{
                        "Swipe right across the Spacebar to advance to the next language; swipe left to go back.",
                        "Swipe left across the Spacebar to advance to the next language; swipe right to go back."
                },
                currentDir, true, null, null, chosen -> {
                    RamblerEnhancementsSettings.writeSpacebarSwipeLanguageDirection(this, chosen);
                    showToast("Spacebar swipe: " + displaySpacebarSwipeDirection(chosen));
                    refreshUi();
                });
    }

    // -------------------------------------------------------------------------
    // UI Shorthands, Formatters & SAF I/O
    // -------------------------------------------------------------------------

    private void addSectionHeader(String title) {
        RamblerUiFactory.addSectionHeader(this, contentContainer, title, RamblerUiFactory.palette(this));
    }

    private void addRow(String title, String summary, String badge, boolean clickable, Runnable onClick) {
        RamblerUiFactory.addSettingsRow(this, contentContainer, title, summary, badge, clickable, onClick);
    }

    private void addToggleRow(String title, String summary, boolean checked, Consumer<Boolean> onToggle) {
        RamblerUiFactory.addToggleRow(this, contentContainer, title, null, summary, checked, onToggle);
    }

    private void addToggle(String title, String summary, boolean checked, Consumer<Boolean> writer) {
        addToggleRow(title, summary, checked, v -> { writer.accept(v); refreshUi(); });
    }

    private void addFooterNote(String text, int topMarginDp) {
        contentContainer.addView(
                RamblerUiFactory.text(this, text, 12f, RamblerUiFactory.palette(this).secondary, false),
                RamblerUiFactory.matchWrap(this, topMarginDp, 0));
    }

    private void showInputDialog(
            String title, String hint, String initial, boolean singleLine, boolean secret, Consumer<String> onSave) {
        RamblerUiFactory.showTextInputDialog(this, title, hint, initial, singleLine, secret, onSave);
    }

    private void showConfirmDialog(String title, String message, Runnable onConfirm) {
        showTrackedDialog(this, new AlertDialog.Builder(this)
                .setTitle(title).setMessage(message)
                .setPositiveButton("Confirm", (ignored, which) -> onConfirm.run())
                .setNegativeButton("Cancel", null));
    }

    private Context appContext() {
        return getApplicationContext() != null ? getApplicationContext() : this;
    }

    private static String plural(int count, String singular, String pluralForm) {
        return count + " " + (count == 1 ? singular : pluralForm);
    }

    private static String truncate(String s, int max) {
        return s.length() > max ? (s.substring(0, max) + "…") : s;
    }

    private static int indexOf(String[] arr, String val) {
        for (int i = 0; i < arr.length; i++) if (arr[i].equals(val)) return i;
        return 0;
    }

    private String formatDictionaryStatus(List<String> words) {
        if (words == null) return "Store not ready yet — dictate once with Rambler to initialize MUSE_STATS.";
        if (words.isEmpty()) return "0 words stored.";
        int shown = Math.min(words.size(), PREVIEW_WORD_LIMIT);
        String preview = String.join(", ", words.subList(0, shown));
        if (words.size() > shown) preview += " (+" + (words.size() - shown) + " more)";
        return words.size() + " word(s): " + preview;
    }

    static BoundedReadResult readBoundedUtf8(InputStream in, int maxBytes) {
        if (in == null) return new BoundedReadResult("", false, true);
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int total = 0, read;
            while ((read = in.read(buffer)) != -1) {
                total += read;
                if (total > maxBytes) return new BoundedReadResult("", true, false);
                out.write(buffer, 0, read);
            }
            return new BoundedReadResult(new String(out.toByteArray(), StandardCharsets.UTF_8), false, false);
        } catch (Throwable err) {
            Log.w(TAG, "Failed to read imported file", err);
            return new BoundedReadResult("", false, true);
        }
    }

    private BoundedReadResult readTextFromUri(Uri uri) {
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            return readBoundedUtf8(in, MAX_SAF_READ_BYTES);
        } catch (Throwable err) {
            Log.w(TAG, "Failed to read imported file", err);
            return new BoundedReadResult("", false, true);
        }
    }

    private boolean writeTextToUri(Uri uri, String content) {
        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
            if (out == null) return false;
            out.write(content.getBytes(StandardCharsets.UTF_8));
            out.flush();
            return true;
        } catch (Throwable err) {
            Log.w(TAG, "Failed to export file", err);
            return false;
        }
    }

    private void runAsync(Runnable task) {
        Thread worker = new Thread(task, "rambler-enhancements-ui-io");
        worker.setDaemon(true);
        worker.start();
    }

    private void toastOnMain(String message) {
        mainHandler.post(() -> { if (RamblerUiFactory.isUsable(this)) showToast(message); });
    }

    private void showToast(String message) {
        try { Toast.makeText(this, message, Toast.LENGTH_SHORT).show(); } catch (Throwable ignored) {}
    }

    private static String displayOrbBackspaceChipMode(String mode) {
        return switch (mode == null ? "" : mode) {
            case RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_SMART -> "Smart";
            case RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_ALWAYS -> "Always visible";
            case RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_OFF -> "Off";
            default -> "Auto-hide";
        };
    }

    private static String describeOrbBackspaceChipMode(String mode) {
        return switch (mode == null ? "" : mode) {
            case RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_SMART ->
                    "Smart (when box has text) — keeps ⌫ and ↵ out whenever text is in the box, hiding cleanly when empty or speaking.";
            case RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_ALWAYS ->
                    "Always visible — keeps ⌫ on the left and ↵ on the right whenever the Orb is open.";
            case RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_OFF ->
                    "Hide both Orb quick wings completely.";
            default ->
                    "Auto-hide (Recommended) — ⌫ and ↵ glide out on text, cursor tap, or dictation, and auto-fold when empty, speaking, or after 7s idle.";
        };
    }

    private static String displayOrbSettingsTarget(String target) {
        return switch (target == null ? "" : target) {
            case RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ENHANCEMENTS -> "Rambler Hub";
            case RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ORB -> "Orb Settings";
            default -> "Gboard Settings";
        };
    }

    private static String describeOrbSettingsTarget(String target) {
        return switch (target == null ? "" : target) {
            case RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ENHANCEMENTS ->
                    "Tapping \u2699 on the Floating Toolbar or Orb radial wheel opens the main Rambler+ Enhancements hub.";
            case RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ORB ->
                    "Tapping \u2699 on the Floating Toolbar or Orb radial wheel jumps straight to Floating Voice Toolbar & Orb settings.";
            default ->
                    "Tapping \u2699 on the Floating Toolbar or Orb radial wheel opens normal Gboard Settings (Languages, Theme, Preferences, Rambler+).";
        };
    }

    private static String displayAutoPunctuationMode(String mode) {
        return switch (mode == null ? "" : mode) {
            case RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_DARI_ONLY -> "Dari only (।)";
            case RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_OFF -> "Off";
            default -> "Smart";
        };
    }

    private static String describeAutoPunctuationMode(String mode) {
        return switch (mode == null ? "" : mode) {
            case RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_DARI_ONLY ->
                    "Adds Bengali dari (।) at sentence endings without auto question marks.";
            case RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_OFF -> "Auto-punctuation is turned off.";
            default -> "Smart punctuation: adds Bengali dari (।) for statements and (?) for questions.";
        };
    }

    private static String displaySpacebarMode(String mode) {
        return switch (mode == null ? "" : mode) {
            case RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD -> "Hold to talk";
            case RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE -> "Toggle";
            default -> "Smart hybrid";
        };
    }

    private static String describeSpacebarMode(String mode) {
        return switch (mode == null ? "" : mode) {
            case RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD ->
                    "Push-to-Talk: keep holding the spacebar while speaking; releasing immediately stops & transcribes.";
            case RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE ->
                    "Hands-free toggle: hold spacebar to start, lift your thumb and talk freely; stop via auto-stop, mic, or another long-press.";
            default ->
                    "Smart hybrid: quick release stays hands-free; keep holding while speaking (>0.6s) and release to stop & transcribe.";
        };
    }

    private static String displayBluetoothAudioMode(String mode) {
        return switch (mode == null ? "" : mode) {
            case RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST -> "Earbuds fast";
            case RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_STOCK -> "Stock";
            default -> "Phone mic (0ms)";
        };
    }

    private static String describeBluetoothAudioMode(String mode) {
        return switch (mode == null ? "" : mode) {
            case RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST ->
                    "Uses Bluetooth earbuds mic with 800ms fast timeout & keep-warm SCO so follow-up dictations start instantly.";
            case RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_STOCK ->
                    "Uses Gboard's stock Bluetooth audio behavior without overrides.";
            default ->
                    "Uses the phone's built-in mic while wearing Bluetooth earbuds for 0ms startup lag and uninterrupted stereo audio.";
        };
    }

    private static String displaySpacebarSwipeDirection(String dir) {
        return RamblerEnhancementsSettings.SPACEBAR_SWIPE_DIR_LEFT_NEXT.equals(dir) ? "Left → Next" : "Right → Next";
    }

    private static String describeSpacebarSwipeDirection(String dir) {
        return RamblerEnhancementsSettings.SPACEBAR_SWIPE_DIR_LEFT_NEXT.equals(dir)
                ? "Swipe left on Spacebar for next language; swipe right for previous."
                : "Swipe right on Spacebar for next language; swipe left for previous (Ridmik style).";
    }

    private static String displayListening(String value) {
        return LISTENING_LABELS[indexOf(LISTENING_VALUES, value)];
    }

    private static String displayProcessing(String value) {
        return PROCESSING_LABELS[indexOf(PROCESSING_VALUES, value)];
    }

    private static String displayColor(String value, boolean isProcessingSlot) {
        String[] labels = isProcessingSlot ? PROCESSING_COLOR_LABELS : LISTENING_COLOR_LABELS;
        if (RamblerWaveformSettings.isHexDefault(value)) return labels[0];
        if (RamblerWaveformSettings.isThemeAuto(value)) return labels[1];
        for (int i = 2; i < COLOR_VALUES.length - 1; i++) {
            if (COLOR_VALUES[i].equals(value)) return labels[i];
        }
        return value;
    }

    private static String displayTuning(RamblerWaveformSettings.SettingsSnapshot snapshot) {
        if (snapshot == null || snapshot.isDefaultTuning()) return "Default";
        if (snapshot.isIosHaloGlow()
                && Math.abs(snapshot.getDotSpacingDp() - RamblerWaveformSettings.DEFAULT_DOT_SPACING_DP) < 0.02f
                && Math.abs(snapshot.getGlowIntensity() - RamblerWaveformSettings.DEFAULT_GLOW_INTENSITY) < 0.02f
                && Math.abs(snapshot.getVoiceResponse() - RamblerWaveformSettings.DEFAULT_VOICE_RESPONSE) < 0.02f) {
            return "iOS halo";
        }
        return "Custom";
    }

    private int dp(int value) {
        return RamblerUiFactory.dp(this, value);
    }
}
