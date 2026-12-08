package dev.abotmaker.ramblerenhancements;

import android.Manifest;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLayoutPair;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Unified standalone DayNight settings activity launched from Gboard Settings
 * (Voice typing -> Rambler voice typing or Voice typing -> Rambler Enhancements).
 *
 * <p>When opened without {@link #EXTRA_SECTION}, renders a compact grouped Dashboard Hub
 * with live at-a-glance status badges that drills into focused subpages (zero duplication).
 * When opened with {@link #EXTRA_SECTION}, renders only that focused subpage.</p>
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
    static final String TAG_HUB_SEARCH_INPUT = "rambler_hub_search_input";
    static final String TAG_HUB_SEARCH_CLEAR = "rambler_hub_search_clear";
    static final String TAG_HUB_SEARCH_RESULTS = "rambler_hub_search_results";
    static final String TAG_HUB_BODY = "rambler_hub_body";

    private static final String[] LISTENING_VALUES = {
            RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
            RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE,
            RamblerWaveformSettings.LISTENING_LIQUID_RIBBON,
            RamblerWaveformSettings.LISTENING_SPECTRUM_BARS,
            RamblerWaveformSettings.LISTENING_AURORA_WAVE,
            RamblerWaveformSettings.LISTENING_VOICE_FILAMENT,
            RamblerWaveformSettings.LISTENING_PARTICLE_STREAM,
            RamblerWaveformSettings.LISTENING_STOCK,
            RamblerWaveformSettings.LISTENING_STOCK_GRADIENT
    };
    private static final String[] LISTENING_LABELS = {
            "Hex Dot Scope",
            "Hex Android Wave",
            "Liquid Ribbon",
            "Spectrum Bars",
            "Aurora Wave",
            "Voice Filament",
            "Particle Stream",
            "Gboard Default",
            "Gboard Default (Gradient)"
    };
    private static final String[] LISTENING_DESCS = {
            "Braided dual-trace dot oscilloscope with phosphor trails (Hex macOS/iOS).",
            "7-row scrolling dot sine wave driven by live speech level (Hex Android).",
            "Three overlapping translucent harmonic silk ribbons with an incandescent crest.",
            "Center-mirrored studio EQ capsules with spring-damped peak-hold caps.",
            "Flowing luminous aurora curtains crowned by a razor-sharp horizon spline.",
            "Analog CRT phosphor oscilloscope spline with dual fading ghost-echo trails.",
            "Center-emitting stardust embers with velocity micro-streaks and soft halos.",
            "Disable custom animations and use Gboard's stock Rambler light bar.",
            "Gboard's stock bar in its four-colour GLIF gradient look, which Gboard itself "
                    + "switches to while it listens."
    };

    private static final String[] PROCESSING_VALUES = {
            RamblerWaveformSettings.PROCESSING_FLOW,
            RamblerWaveformSettings.PROCESSING_PULSE,
            RamblerWaveformSettings.PROCESSING_SWEEP,
            RamblerWaveformSettings.PROCESSING_COMET_ORBIT,
            RamblerWaveformSettings.PROCESSING_THINKING_WAVE,
            RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE,
            RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER
    };
    private static final String[] PROCESSING_LABELS = {
            "Flow",
            "Pulse",
            "Sweep",
            "Comet Orbit",
            "Thinking Wave",
            "Harmonic Ripple",
            "Prism Shimmer"
    };
    private static final String[] PROCESSING_DESCS = {
            "Braid keeps turning while light flows left to right.",
            "Light rings pulse outward from the center.",
            "Braid flattens into a line and a light beam sweeps back and forth.",
            "Three glowing beads glide along a figure-8 Lissajous orbit with comet tails.",
            "Calm breathing dual silk ribbon with a bright traveling phase crest.",
            "Symmetrical center-out cosine ripple gliding across rounded studio bars.",
            "Translucent AI thinking capsule with dual counter-traveling shimmer highlights."
    };

    private static final String[] COLOR_VALUES = {
            RamblerWaveformSettings.COLOR_HEX_DEFAULT,
            RamblerWaveformSettings.COLOR_THEME_AUTO,
            RamblerWaveformSettings.PRESET_PEARL,
            RamblerWaveformSettings.PRESET_AGENT_BLUE,
            RamblerWaveformSettings.PRESET_CORAL,
            RamblerWaveformSettings.PRESET_EMERALD,
            RamblerWaveformSettings.PRESET_VIOLET,
            RamblerWaveformSettings.PRESET_AMBER,
            RamblerWaveformSettings.PRESET_CYAN,
            RamblerWaveformSettings.PRESET_WHITE,
            RamblerWaveformSettings.COLOR_SELECTION_CUSTOM
    };
    private static final String[] LISTENING_COLOR_LABELS = {
            "Hex Pearl", "Theme accent", "Pearl", "Agent Blue", "Coral",
            "Emerald", "Violet", "Amber", "Cyan", "White", "Custom"
    };
    private static final String[] PROCESSING_COLOR_LABELS = {
            "Hex Blue", "Theme accent", "Pearl", "Agent Blue", "Coral",
            "Emerald", "Violet", "Amber", "Cyan", "White", "Custom"
    };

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

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final RamblerPlaygroundSection.State playgroundState =
            new RamblerPlaygroundSection.State();
    private ScrollView rootScrollView;
    private LinearLayout contentContainer;
    private HexDotScopeSimulation.Stage previewStage = HexDotScopeSimulation.Stage.RECORDING;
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
    private static volatile java.io.File lastVerifiedApkFile;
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
    private static volatile WeakReference<RamblerEnhancementsActivity> activeActivityRef =
            new WeakReference<RamblerEnhancementsActivity>(null);

    static final class SectionNavigator {
        private String currentSection;
        private final ArrayDeque<String> backStack = new ArrayDeque<String>();

        void setRoot(String section) {
            backStack.clear();
            currentSection = normalizeSection(section);
        }

        String current() {
            return currentSection;
        }

        boolean navigateTo(String section) {
            String target = normalizeSection(section);
            if ((target == null && currentSection == null)
                    || (target != null && target.equals(currentSection))) {
                return false;
            }
            backStack.push(currentSection == null ? SECTION_HUB : currentSection);
            currentSection = target;
            return true;
        }

        boolean navigateBack() {
            if (backStack.isEmpty()) {
                return false;
            }
            String previous = backStack.pop();
            currentSection = (previous == null || previous.isEmpty())
                    ? null
                    : normalizeSection(previous);
            return true;
        }

        boolean canGoBack() {
            return !backStack.isEmpty();
        }

        ArrayList<String> snapshotBackStack() {
            return new ArrayList<String>(backStack);
        }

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
        final String title;
        final String summary;
        final String section;
        final String keywords;

        SettingsSearchEntry(String title, String summary, String section, String keywords) {
            this.title = title;
            this.summary = summary;
            this.section = section;
            this.keywords = keywords;
        }
    }

    private static final SettingsSearchEntry[] SETTINGS_SEARCH_INDEX = {
            new SettingsSearchEntry(
                    "Bangla script correction (3-keyboard modes)",
                    "বাংলা 100% Unicode, Mixed abc→বাংলা & English (US) phonetic dictation modes.",
                    SECTION_BANGLA,
                    "bangla bengali phonetic mixed english script modes keyboard engine"),
            new SettingsSearchEntry(
                    "Bengali numerals (০-৯) on Bangla keyboard",
                    "Convert spoken numbers and percentages to Bengali digits on the native বাংলা keyboard.",
                    SECTION_BANGLA,
                    "digits numerals numbers bangla ascii zero nine percent"),
            new SettingsSearchEntry(
                    "Spoken Bangla ITN (numbers, currency & dates)",
                    "Normalize spoken Bengali number phrases, taka amounts, percentages, and dates.",
                    SECTION_BANGLA,
                    "itn inverse text normalization numbers taka currency dates percentage"),
            new SettingsSearchEntry(
                    "Auto-punctuation (smart dari & questions)",
                    "Restore Bengali dari (।) or question marks (?) when dictated sentences finish.",
                    SECTION_BANGLA,
                    "punctuation autopunct auto-punctuation dari question mark smart"),
            new SettingsSearchEntry(
                    "Also mix Bangla on English (US) keyboard",
                    "Optional layout pairing to allow Bangla conversion on the English (US) keyboard.",
                    SECTION_BANGLA,
                    "mix english us layout pair banglish keyboard"),
            new SettingsSearchEntry(
                    "Optional Cloud AI (API Key)",
                    "Plug in your own Gemini or OpenAI/Whisper API key for BYOK cleanup or Direct ASR.",
                    SECTION_AI_ENGINE,
                    "cloud ai gemini openai whisper api key byok direct asr cleanup"),
            new SettingsSearchEntry(
                    "Live Dictation Playground",
                    "Test Pure Bangla, Mixed abc→বাংলা & English live with stage trace and 1-tap Fix & Learn.",
                    SECTION_PLAYGROUND,
                    "playground test live trace debug fix learn simulator"),
            new SettingsSearchEntry(
                    "Waveform animation (Hex & Studio)",
                    "Hex Dot Scope, Liquid Ribbon, Spectrum Bars, Aurora Wave, Voice Filament, Particle Stream & 7 processing effects.",
                    SECTION_WAVEFORM,
                    "waveform hex dot scope android wave liquid ribbon spectrum bars aurora filament particle comet orbit prism shimmer color glow halo listening processing bar"),
            new SettingsSearchEntry(
                    "Floating Voice Toolbar",
                    "Movable Horizontal/Vertical pill, shrinkable Circular Rambler+ Orb, GTA 5 hold-wheel for languages & waveform border.",
                    SECTION_VOICE_ORB,
                    "floating voice toolbar orb radial wheel horizontal vertical shrink drag language waveform border"),
            new SettingsSearchEntry(
                    "Instructions, per-app & language rules",
                    "Default custom instructions, per-app rules, per-language locale rules, and disabled apps.",
                    SECTION_CUSTOM_INSTRUCTIONS,
                    "custom instructions prompt rules per app language locale tone formatting disabled"),
            new SettingsSearchEntry(
                    "Append-only dictation & Cursor-aware editing",
                    "Insert speech at the cursor, selected-text spoken edits, and post-edit reselection.",
                    SECTION_BEHAVIOR,
                    "append only cursor aware editing reselect spacing"),
            new SettingsSearchEntry(
                    "App context & Strip trailing period",
                    "Share active app context or remove trailing periods on casual dictations.",
                    SECTION_BEHAVIOR,
                    "app context strip trailing period punctuation casual"),
            new SettingsSearchEntry(
                    "Dictation haptics & sounds",
                    "Tactile haptics and optional Start/Commit audio cues with stock beep suppression.",
                    SECTION_BEHAVIOR,
                    "haptics vibration sounds audio cue tone click tick soft wood thock classic headphones"),
            new SettingsSearchEntry(
                    "Session reliability, auto-stop & retry",
                    "Auto parallel retry on flaky networks, max dictation duration, and silence auto-stop.",
                    SECTION_BEHAVIOR,
                    "auto stop silence timeout max duration parallel retry flaky network reliability"),
            new SettingsSearchEntry(
                    "Long-press spacebar for Rambler & Toolbar button",
                    "Hold spacebar to start Rambler or pin the draggable Rambler toolbar quick-access button.",
                    SECTION_BEHAVIOR,
                    "spacebar long press trigger toolbar quick access button"),
            new SettingsSearchEntry(
                    "Rambler UI & live flags",
                    "Toggle live Rambler feature flags and UI extras.",
                    SECTION_BEHAVIOR,
                    "flags hidden overrides ui extras live"),
            new SettingsSearchEntry(
                    "Hands-free voice actions (Send & Search)",
                    "Voice Send, Voice Search, and Auto-search on commit per app.",
                    SECTION_PRODUCTIVITY,
                    "voice actions send search auto search commit hands free"),
            new SettingsSearchEntry(
                    "Spoken snippets & auto-replace rules",
                    "Expand spoken trigger phrases into snippets or apply automatic find-and-replace rules.",
                    SECTION_PRODUCTIVITY,
                    "snippets replace rules macros shortcuts spoken text"),
            new SettingsSearchEntry(
                    "Voice dictionary, accuracy guard & contacts",
                    "Personal MUSE_STATS voice dictionary, strict name & word guard, dual-stream arbitration, learned fixes, and contacts.",
                    SECTION_DICTIONARY,
                    "dictionary vocabulary words contacts sync learned fixes strict name word guard biasing phoneme hallucination dual stream arbitration experimental"),
            new SettingsSearchEntry(
                    "Dictation stats & history",
                    "On-device WPM, latency, time-saved metrics, and searchable recent dictation history.",
                    SECTION_HISTORY,
                    "history stats wpm latency time saved recent dictations"),
            new SettingsSearchEntry(
                    "Personalized strip (@, /, #, emails)",
                    "Quick-insert @mentions, /snippets, #hashtags, and emails from the suggestion strip.",
                    SECTION_PERSONALIZED_STRIP,
                    "personalized strip mention email slash hashtag shortcuts suggestion"),
            new SettingsSearchEntry(
                    "App updates (GitHub Releases)",
                    "Check for SHA-256-verified Rambler Bangla updates and install in-place.",
                    SECTION_UPDATES,
                    "updates release download version github auto check ota")
    };

    static boolean isSectionAvailable(String section) {
        String normalized = normalizeSection(section);
        if (normalized == null) {
            return true;
        }
        if (SECTION_BANGLA.equals(normalized)) {
            return RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT
                    || RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC;
        }
        if (SECTION_AI_ENGINE.equals(normalized)
                || SECTION_PLAYGROUND.equals(normalized)
                || SECTION_UPDATES.equals(normalized)) {
            return true;
        }
        if (SECTION_WAVEFORM.equals(normalized)) {
            return RamblerDynamicConfig.FEATURE_WAVEFORM;
        }
        if (SECTION_VOICE_ORB.equals(normalized)) {
            return RamblerDynamicConfig.FEATURE_VOICE_ORB
                    || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        }
        if (SECTION_CUSTOM_INSTRUCTIONS.equals(normalized)) {
            return RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS;
        }
        if (SECTION_BEHAVIOR.equals(normalized)) {
            return RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                    || RamblerDynamicConfig.FEATURE_APP_CONTEXT
                    || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                    || RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS
                    || RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS;
        }
        if (SECTION_PRODUCTIVITY.equals(normalized)
                || SECTION_HISTORY.equals(normalized)
                || SECTION_HISTORY_LIST.equals(normalized)) {
            return RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        }
        if (SECTION_DICTIONARY.equals(normalized)) {
            return RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                    || RamblerDynamicConfig.FEATURE_CONTACT_NAMES;
        }
        if (SECTION_PERSONALIZED_STRIP.equals(normalized)) {
            return RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS;
        }
        return false;
    }

    static List<SettingsSearchEntry> searchSettings(String rawQuery) {
        List<SettingsSearchEntry> matches = new ArrayList<SettingsSearchEntry>();
        if (rawQuery == null) {
            return matches;
        }
        String trimmed = rawQuery.trim().toLowerCase(Locale.ROOT);
        if (trimmed.isEmpty()) {
            return matches;
        }
        String[] terms = trimmed.split("\\s+");
        for (SettingsSearchEntry entry : SETTINGS_SEARCH_INDEX) {
            if (!isSectionAvailable(entry.section)) {
                continue;
            }
            String haystack = (entry.title + " " + entry.summary + " " + entry.keywords
                    + " " + titleForSection(entry.section)).toLowerCase(Locale.ROOT);
            boolean allMatched = true;
            for (String term : terms) {
                if (!term.isEmpty() && !haystack.contains(term)) {
                    allMatched = false;
                    break;
                }
            }
            if (allMatched) {
                matches.add(entry);
            }
        }
        return matches;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        RamblerFlagRuntime.seedAndRefreshIfNeeded(this);
        RamblerWaveformRuntime.seedApplicationContext(this);
        boolean migrated3801 = RamblerEnhancementsSettings.migrateV3801DefaultsIfNeeded(this);
        boolean migrated3901 = RamblerEnhancementsSettings.migrateV3901DefaultsIfNeeded(this);
        boolean migrated4010 = RamblerEnhancementsSettings.migrateV4010DefaultsIfNeeded(this);
        if (migrated3801 || migrated3901 || migrated4010) {
            RamblerHiddenFlagOverrideRuntime.applyVoiceToolbarOverrides(this);
            RamblerFlagRuntime.refreshLiveFlags();
        }
        Intent launchIntent = getIntent();
        if (savedInstanceState != null) {
            navigator.restore(
                    savedInstanceState.getString(STATE_ACTIVE_SECTION),
                    savedInstanceState.getStringArrayList(STATE_BACK_STACK));
            activeSection = navigator.current();
            pendingExportKind = savedInstanceState.getString(STATE_PENDING_EXPORT_KIND);
            finishOnStripManagerDismiss =
                    savedInstanceState.getBoolean(STATE_FINISH_ON_STRIP_DISMISS, false);
            pendingAutoOpenStripManager = finishOnStripManagerDismiss
                    && SECTION_PERSONALIZED_STRIP.equals(activeSection);
            pendingRestoreScrollY = Math.max(0, savedInstanceState.getInt(STATE_SCROLL_Y, 0));
            String savedHubQuery = savedInstanceState.getString(STATE_HUB_SEARCH_QUERY);
            hubSearchQuery = savedHubQuery == null ? "" : savedHubQuery;
        } else {
            navigator.setRoot(launchIntent == null ? null : launchIntent.getStringExtra(EXTRA_SECTION));
            activeSection = navigator.current();
            pendingAutoOpenStripManager =
                    launchIntent != null && launchIntent.getBooleanExtra(EXTRA_OPEN_MANAGER, false);
            finishOnStripManagerDismiss = pendingAutoOpenStripManager
                    && SECTION_PERSONALIZED_STRIP.equals(activeSection);
            if (launchIntent != null && pendingAutoOpenStripManager) {
                launchIntent.removeExtra(EXTRA_OPEN_MANAGER);
            }
        }
        setTitle(titleForSection(activeSection));
        ActionBar actionBar = getActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        scroll.setBackgroundColor(pal.background);
        scroll.setFillViewport(true);
        rootScrollView = scroll;

        contentContainer = new LinearLayout(this);
        contentContainer.setOrientation(LinearLayout.VERTICAL);
        contentContainer.setPadding(dp(16), dp(14), dp(16), dp(28));
        scroll.addView(contentContainer, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(scroll);
        activeActivityRef = new WeakReference<RamblerEnhancementsActivity>(this);
        registerInstallResultReceiver(this);
        syncPredictiveBackCallback();
        handleUpdateInstallIntent(launchIntent);
        refreshUi();
        maybeAutoOpenStripManager();
        maybeRunAutoUpdateCheck();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_ACTIVE_SECTION, activeSection == null ? SECTION_HUB : activeSection);
        outState.putStringArrayList(STATE_BACK_STACK, navigator.snapshotBackStack());
        if (pendingExportKind != null) {
            outState.putString(STATE_PENDING_EXPORT_KIND, pendingExportKind);
        }
        outState.putBoolean(STATE_FINISH_ON_STRIP_DISMISS, finishOnStripManagerDismiss);
        outState.putInt(STATE_SCROLL_Y, rootScrollView != null ? rootScrollView.getScrollY() : 0);
        outState.putString(STATE_HUB_SEARCH_QUERY, hubSearchQuery == null ? "" : hubSearchQuery);
    }

    /** Static BroadcastReceiver so app-scoped registration never retains an Activity reference. */
    private static final class InstallResultReceiver extends BroadcastReceiver {
        private final Handler appMainHandler = new Handler(Looper.getMainLooper());

        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null
                    || !RamblerAutoUpdater.ACTION_INSTALL_RESULT.equals(intent.getAction())) {
                return;
            }
            int status = intent.getIntExtra(
                    android.content.pm.PackageInstaller.EXTRA_STATUS,
                    android.content.pm.PackageInstaller.STATUS_FAILURE);
            synchronized (UPDATE_STATE_LOCK) {
                activeUpdateGeneration++;
                clearActiveUpdateStateLocked();
                if (status == android.content.pm.PackageInstaller.STATUS_PENDING_USER_ACTION) {
                    Intent confirm = extractConfirmIntent(intent);
                    if (confirm != null) {
                        // Save immediately so screen rotation never drops the pending confirmation sheet.
                        pendingInstallConfirmIntent = confirm;
                    }
                } else if (status == android.content.pm.PackageInstaller.STATUS_SUCCESS) {
                    pendingInstallConfirmIntent = null;
                }
            }
            appMainHandler.post(() -> {
                RamblerEnhancementsActivity activity = activeActivityRef.get();
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    activity.handleUpdateInstallIntent(intent);
                } else {
                    synchronized (UPDATE_STATE_LOCK) {
                        if (status == android.content.pm.PackageInstaller.STATUS_PENDING_USER_ACTION) {
                            if (extractConfirmIntent(intent) == null) {
                                pendingFallbackMessage =
                                        "Android did not provide an install confirmation prompt.";
                            }
                        } else if (status == android.content.pm.PackageInstaller.STATUS_FAILURE_ABORTED) {
                            activeUpdateError = "Update installation cancelled.";
                        } else if (status != android.content.pm.PackageInstaller.STATUS_SUCCESS) {
                            String msg = intent.getStringExtra(
                                    android.content.pm.PackageInstaller.EXTRA_STATUS_MESSAGE);
                            pendingFallbackMessage = "Android PackageInstaller returned error "
                                    + status + (msg == null || msg.isEmpty() ? "." : ": " + msg);
                        }
                    }
                }
            });
        }
    }

    private static void registerInstallResultReceiver(Context context) {
        if (appInstallResultReceiver != null || context == null) {
            return;
        }
        synchronized (INSTALL_RECEIVER_LOCK) {
            if (appInstallResultReceiver != null) {
                return;
            }
            try {
                Context appCtx = context.getApplicationContext();
                if (appCtx == null) {
                    return;
                }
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

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent != null && RamblerAutoUpdater.ACTION_INSTALL_RESULT.equals(intent.getAction())) {
            handleUpdateInstallIntent(intent);
            return;
        }
        String newSection = normalizeSection(
                intent == null ? null : intent.getStringExtra(EXTRA_SECTION));
        boolean openManager = intent != null && intent.getBooleanExtra(EXTRA_OPEN_MANAGER, false);
        if ((newSection == null && activeSection != null)
                || (newSection != null && !newSection.equals(activeSection))) {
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

    private void maybeAutoOpenStripManager() {
        if (!pendingAutoOpenStripManager) {
            return;
        }
        pendingAutoOpenStripManager = false;
        if (!SECTION_PERSONALIZED_STRIP.equals(activeSection)
                || !RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS) {
            finishOnStripManagerDismiss = false;
            return;
        }
        mainHandler.post(() -> {
            if (!isFinishing() && !isDestroyed()
                    && SECTION_PERSONALIZED_STRIP.equals(activeSection)) {
                dismissStripManagerDialog();
                activeStripManagerDialog = RamblerStripManagerDialog.show(this, this::refreshUi, () -> {
                    activeStripManagerDialog = null;
                    if (finishOnStripManagerDismiss
                            && !isFinishing()
                            && !isDestroyed()
                            && !isChangingConfigurations()) {
                        finishOnStripManagerDismiss = false;
                        finish();
                    }
                });
            }
        });
    }

    private void handleUpdateInstallIntent(Intent intent) {
        if (intent == null || !RamblerAutoUpdater.ACTION_INSTALL_RESULT.equals(intent.getAction())) {
            return;
        }
        synchronized (UPDATE_STATE_LOCK) {
            activeUpdateGeneration++;
            clearActiveUpdateStateLocked();
        }
        dismissUpdateProgressDialog();
        int status = intent.getIntExtra(
                android.content.pm.PackageInstaller.EXTRA_STATUS,
                android.content.pm.PackageInstaller.STATUS_FAILURE);
        if (status == android.content.pm.PackageInstaller.STATUS_PENDING_USER_ACTION) {
            Intent confirm = extractConfirmIntent(intent);
            if (confirm != null) {
                if (isActivityResumed && !isFinishing() && !isDestroyed()) {
                    launchConfirmIntentNow(confirm);
                } else {
                    synchronized (UPDATE_STATE_LOCK) {
                        pendingInstallConfirmIntent = confirm;
                    }
                    refreshUi();
                }
            } else {
                showInstallFallbackDialog("Android did not provide an install confirmation prompt.");
            }
        } else if (status == android.content.pm.PackageInstaller.STATUS_SUCCESS) {
            synchronized (UPDATE_STATE_LOCK) {
                pendingInstallConfirmIntent = null;
            }
            showToast("Rambler Bangla updated successfully!");
        } else if (status == android.content.pm.PackageInstaller.STATUS_FAILURE_ABORTED) {
            showToast("Update installation cancelled.");
        } else {
            String msg = intent.getStringExtra(android.content.pm.PackageInstaller.EXTRA_STATUS_MESSAGE);
            String detail = "Android PackageInstaller returned error " + status
                    + (msg == null || msg.isEmpty() ? "." : ": " + msg);
            showInstallFallbackDialog(detail);
        }
    }

    @SuppressWarnings("deprecation")
    private static Intent extractConfirmIntent(Intent intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent.class);
        }
        return intent.getParcelableExtra(Intent.EXTRA_INTENT);
    }

    private void launchConfirmIntentNow(Intent confirm) {
        synchronized (UPDATE_STATE_LOCK) {
            pendingInstallConfirmIntent = null;
        }
        try {
            // Launch directly from the live foreground Activity (exempt from Android 14-16 BAL)
            startActivity(confirm);
        } catch (Throwable firstErr) {
            try {
                confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(confirm);
            } catch (Throwable secondErr) {
                synchronized (UPDATE_STATE_LOCK) {
                    pendingInstallConfirmIntent = confirm;
                }
                showInstallFallbackDialog("Could not open Android installer: " + secondErr.getMessage());
            }
        }
    }

    private void dismissUpdateProgressDialog() {
        AlertDialog dlg = activeUpdateProgressDialog;
        activeUpdateProgressDialog = null;
        activeUpdateStatusView = null;
        if (dlg != null) {
            try {
                dlg.dismiss();
            } catch (Throwable ignored) {
            }
        }
    }

    private void dismissStripManagerDialog() {
        AlertDialog dlg = activeStripManagerDialog;
        activeStripManagerDialog = null;
        if (dlg != null) {
            try {
                dlg.dismiss();
            } catch (Throwable ignored) {
            }
        }
    }

    private void showInstallFallbackDialog(String reason) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        final Intent retryIntent;
        synchronized (UPDATE_STATE_LOCK) {
            retryIntent = pendingInstallConfirmIntent;
        }
        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle("Installer needs manual step")
                .setMessage(reason + "\n\nYou can save the SHA-256-verified APK directly to your Downloads folder and tap it to install.")
                .setNegativeButton("Close", null);
        if (retryIntent != null) {
            b.setNeutralButton("Retry Installer", (d, w) -> launchConfirmIntentNow(retryIntent));
        }
        if (lastVerifiedApkFile != null && lastVerifiedApkFile.isFile()) {
            final java.io.File apk = lastVerifiedApkFile;
            final String name = lastVerifiedApkName;
            final Context appCtx = getApplicationContext() != null ? getApplicationContext() : this;
            b.setPositiveButton("Save to Downloads", (d, w) -> runAsync(() -> {
                try {
                    String saved = RamblerAutoUpdater.saveApkToDownloads(appCtx, apk, name);
                    toastOnMain("Saved verified APK to " + saved + ". Tap it in Files to install.");
                } catch (Throwable err) {
                    toastOnMain("Could not save APK: " + err.getMessage());
                }
            }));
        }
        b.show();
    }

    private void maybeRunAutoUpdateCheck() {
        if (autoUpdateCheckedThisSession
                || (activeSection != null && !SECTION_UPDATES.equals(activeSection))) {
            return;
        }
        autoUpdateCheckedThisSession = true;
        RamblerAutoUpdater.checkForUpdateAsync(this, false, (latest, newer, err) -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            if (latest != null && newer) {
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
            if (isFinishing() || isDestroyed()) {
                return;
            }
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
        if (isFinishing() || isDestroyed() || info == null) {
            return;
        }
        String sizeLabel = info.apkSizeBytes > 0L
                ? String.format(Locale.US, "%.1f MB", info.apkSizeBytes / (1024.0 * 1024.0))
                : "APK";
        String msg = "Installed: v" + RamblerAutoUpdater.CURRENT_VERSION
                + "\nLatest: " + info.tagName + " (" + sizeLabel + ", SHA-256 verified)\n\n"
                + "Tip: After tapping Update (or 'Install without scanning'), Android typically takes 20–30 seconds to verify and install this ~89 MB keyboard package in the background. Please wait — it will finish automatically.\n\n"
                + info.notesPreview;
        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle("Update available: " + info.tagName)
                .setMessage(msg)
                .setNegativeButton("Later", null);
        if (info.hasDirectApk()) {
            b.setPositiveButton("Download & Update", (d, w) -> startInAppUpdateDownload(info));
        } else if (!info.htmlUrl.isEmpty()) {
            b.setPositiveButton("Open GitHub", (d, w) -> {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(info.htmlUrl)));
                } catch (Throwable ignored) {
                }
            });
        }
        b.show();
    }

    private void startInAppUpdateDownload(RamblerAutoUpdater.ReleaseInfo info) {
        if (info == null) {
            return;
        }
        if (!RamblerAutoUpdater.canRequestPackageInstalls(this)) {
            new AlertDialog.Builder(this)
                    .setTitle("Allow in-app updates")
                    .setMessage("Android requires allowing 'Install unknown apps' once for Rambler Bangla so updates can install in 1 tap without leaving the app.")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Open permission", (d, w) -> {
                        try {
                            RamblerAutoUpdater.openUnknownAppSourcesSettings(this);
                        } catch (Throwable err) {
                            showToast("Could not open permission screen.");
                        }
                    })
                    .show();
            return;
        }
        final AtomicBoolean cancelFlag = new AtomicBoolean(false);
        final String initialStatus = "Downloading " + info.tagName + " and verifying SHA-256...";
        final int generation;
        String existingStatus = null;
        boolean existingStaging = false;
        synchronized (UPDATE_STATE_LOCK) {
            if (activeUpdateTag != null) {
                existingStatus = activeUpdateStatusText != null
                        ? activeUpdateStatusText
                        : "Downloading " + activeUpdateTag + "...";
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
        final Context appCtx = getApplicationContext() != null ? getApplicationContext() : this;
        runInAppUpdateDownload(appCtx, info, cancelFlag, generation);
    }

    /**
     * Static coordinator so OTA download &amp; PackageInstaller staging survive Activity
     * rotation without capturing an Activity reference or aborting when the original
     * Activity is destroyed.
     */
    private static void runInAppUpdateDownload(
            final Context appCtx,
            final RamblerAutoUpdater.ReleaseInfo info,
            final AtomicBoolean cancelFlag,
            final int generation) {
        RamblerAutoUpdater.downloadAndVerifyAsync(appCtx, info, cancelFlag, new RamblerAutoUpdater.DownloadCallback() {
            @Override
            public void onProgress(int percent, long downloadedBytes, long totalBytes) {
                double dlMb = downloadedBytes / (1024.0 * 1024.0);
                double totMb = totalBytes / (1024.0 * 1024.0);
                String status = String.format(
                        Locale.US, "Downloading %s... %d%% (%.1f / %.1f MB)",
                        info.tagName, percent, dlMb, totMb);
                synchronized (UPDATE_STATE_LOCK) {
                    if (activeUpdateGeneration != generation || cancelFlag.get()) {
                        return;
                    }
                    activeUpdateStatusText = status;
                }
                dispatchUpdateStateToActiveActivity();
            }

            @Override
            public void onReadyToInstall(java.io.File verifiedApk, String sha256Hex) {
                beginInstallStaging(appCtx, info.apkName, verifiedApk, sha256Hex, cancelFlag, generation);
            }

            @Override
            public void onError(String message) {
                synchronized (UPDATE_STATE_LOCK) {
                    if (activeUpdateGeneration != generation || cancelFlag.get()) {
                        return;
                    }
                    clearActiveUpdateStateLocked();
                    activeUpdateError = "Update failed: " + message;
                }
                dispatchUpdateStateToActiveActivity();
            }
        });
    }

    static void beginInstallStaging(
            final Context appCtx,
            final String apkName,
            final java.io.File verifiedApk,
            final String sha256Hex,
            final AtomicBoolean cancelFlag,
            final int generation) {
        synchronized (UPDATE_STATE_LOCK) {
            if (activeUpdateGeneration != generation
                    || (cancelFlag != null && cancelFlag.get())) {
                return;
            }
            activeUpdateStaging = true;
            pendingInstallReady = true;
            activeUpdateStatusText = "SHA-256 verified!\nPreparing Android installer... 0%";
        }
        lastVerifiedApkFile = verifiedApk;
        lastVerifiedApkName = apkName;
        dispatchUpdateStateToActiveActivity();

        RamblerAutoUpdater.launchPackageInstallerAsync(
                appCtx,
                verifiedApk,
                sha256Hex,
                new RamblerAutoUpdater.InstallStageCallback() {
                    @Override
                    public void onStageProgress(int percent) {
                        synchronized (UPDATE_STATE_LOCK) {
                            if (activeUpdateGeneration != generation) {
                                return;
                            }
                            activeUpdateStaging = true;
                            activeUpdateStatusText =
                                    "SHA-256 verified!\nPreparing Android installer... "
                                            + percent + "%";
                        }
                        dispatchUpdateStateToActiveActivity();
                    }

                    @Override
                    public void onCommitted(int sessionId) {
                        synchronized (UPDATE_STATE_LOCK) {
                            if (activeUpdateGeneration != generation) {
                                return;
                            }
                            activeUpdateStaging = true;
                            activeUpdateStatusText =
                                    "Opening Android Update confirmation...\n\n"
                                            + "After tapping Update, please allow ~20–30 seconds "
                                            + "for Android to finish updating the keyboard.";
                        }
                        dispatchUpdateStateToActiveActivity();
                        // Safety watchdog: never leave user stuck on a spinner if an OEM
                        // delays or drops the PackageInstaller callback.
                        appMainHandler().postDelayed(() -> {
                            boolean timedOut = false;
                            synchronized (UPDATE_STATE_LOCK) {
                                if (activeUpdateGeneration == generation
                                        && activeUpdateTag != null
                                        && pendingInstallConfirmIntent == null) {
                                    clearActiveUpdateStateLocked();
                                    pendingFallbackMessage =
                                            "Android did not open the update confirmation sheet "
                                                    + "within 10 seconds.";
                                    timedOut = true;
                                }
                            }
                            if (timedOut) {
                                dispatchUpdateStateToActiveActivity();
                            }
                        }, 10_000L);
                    }

                    @Override
                    public void onStageError(String message) {
                        synchronized (UPDATE_STATE_LOCK) {
                            if (activeUpdateGeneration != generation) {
                                return;
                            }
                            clearActiveUpdateStateLocked();
                            pendingFallbackMessage =
                                    "Could not prepare Android installer: " + message;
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
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                activity.syncUpdateUiState(false);
            }
        });
    }

    private void showOrUpdateProgressDialog(String statusText, boolean staging) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        String safeStatus = statusText == null ? "" : statusText;
        AlertDialog existing = activeUpdateProgressDialog;
        if (existing != null && existing.isShowing() && activeUpdateStatusView != null) {
            activeUpdateStatusView.setText(safeStatus);
            Button cancelBtn = existing.getButton(AlertDialog.BUTTON_NEGATIVE);
            if (cancelBtn != null) {
                cancelBtn.setEnabled(!staging);
            }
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
        progressDialog.show();
        Button cancelBtn = progressDialog.getButton(AlertDialog.BUTTON_NEGATIVE);
        if (cancelBtn != null) {
            cancelBtn.setEnabled(!staging);
        }
    }

    private void cancelActiveUpdateDownload() {
        AtomicBoolean flagToCancel;
        synchronized (UPDATE_STATE_LOCK) {
            if (activeUpdateStaging) {
                return;
            }
            flagToCancel = activeCancelFlag;
            activeUpdateGeneration++;
            clearActiveUpdateStateLocked();
        }
        RamblerAutoUpdater.cancelDownload(flagToCancel);
        dismissUpdateProgressDialog();
        showToast("Update download cancelled.");
    }

    private void syncUpdateUiState(boolean launchPendingConfirm) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        String statusText;
        boolean staging;
        String errorMsg = null;
        String fallbackMsg = null;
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
        if (statusText != null) {
            showOrUpdateProgressDialog(statusText, staging);
        } else {
            dismissUpdateProgressDialog();
        }
        if (errorMsg != null) {
            showToast(errorMsg);
        }
        if (fallbackMsg != null) {
            showInstallFallbackDialog(fallbackMsg);
        }
        if (launchPendingConfirm) {
            final Intent confirm = consumePendingInstallConfirmIntent();
            if (confirm != null) {
                mainHandler.post(() -> {
                    if (isActivityResumed && !isFinishing() && !isDestroyed()) {
                        launchConfirmIntentNow(confirm);
                    } else {
                        synchronized (UPDATE_STATE_LOCK) {
                            if (pendingInstallConfirmIntent == null) {
                                pendingInstallConfirmIntent = confirm;
                            }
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
        synchronized (UPDATE_STATE_LOCK) {
            pendingInstallConfirmIntent = confirm;
        }
    }

    static int seedActiveUpdateForTesting(
            String tag, String statusText, boolean staging, AtomicBoolean cancelFlag) {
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

    static boolean isUpdateActiveForTesting() {
        synchronized (UPDATE_STATE_LOCK) {
            return activeUpdateTag != null;
        }
    }

    static boolean isUpdateStagingForTesting() {
        synchronized (UPDATE_STATE_LOCK) {
            return activeUpdateStaging;
        }
    }

    static String pendingFallbackMessageForTesting() {
        synchronized (UPDATE_STATE_LOCK) {
            return pendingFallbackMessage;
        }
    }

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
        activeActivityRef = new WeakReference<RamblerEnhancementsActivity>(null);
    }

    @Override
    protected void onResume() {
        super.onResume();
        isActivityResumed = true;
        activeActivityRef = new WeakReference<RamblerEnhancementsActivity>(this);
        final Context appCtx = getApplicationContext() != null ? getApplicationContext() : this;
        runAsync(() -> {
            int flushed = RamblerBackupManager.flushPendingDictionaryWords(appCtx, true);
            if (flushed > 0) {
                mainHandler.post(() -> {
                    if (!isFinishing() && !isDestroyed()) {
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
        dismissUpdateProgressDialog();
        dismissStripManagerDialog();
        if (activeActivityRef.get() == this) {
            activeActivityRef = new WeakReference<RamblerEnhancementsActivity>(null);
        }
        super.onDestroy();
    }

    private void syncPredictiveBackCallback() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }
        try {
            if (navigator.canGoBack()) {
                if (backInvokedCallback == null) {
                    android.window.OnBackInvokedCallback cb = () -> {
                        if (!navigateBackInActivity()) {
                            finish();
                        }
                    };
                    getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                            android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb);
                    backInvokedCallback = cb;
                }
            } else {
                unregisterPredictiveBackCallback();
            }
        } catch (Throwable ignored) {
            // Fall back to onBackPressed on devices/tests without a dispatcher.
        }
    }

    private void unregisterPredictiveBackCallback() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }
        Object cb = backInvokedCallback;
        backInvokedCallback = null;
        if (cb instanceof android.window.OnBackInvokedCallback) {
            try {
                getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                        (android.window.OnBackInvokedCallback) cb);
            } catch (Throwable ignored) {
            }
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
        if (navigateBackInActivity()) {
            return;
        }
        super.onBackPressed();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item != null && item.getItemId() == android.R.id.home) {
            if (!navigateBackInActivity()) {
                finish();
            }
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
                if (read.tooLarge) {
                    toastOnMain(SAF_FILE_TOO_LARGE_MSG);
                    return;
                }
                if (read.readError) {
                    toastOnMain("Could not read selected file.");
                    return;
                }
                LinkedHashSet<String> words = RamblerMuseStatsBridge.parseWordList(read.content);
                if (words.isEmpty()) {
                    toastOnMain("No valid words found to import.");
                    return;
                }
                boolean ok = RamblerMuseStatsBridge.addWords(this, words);
                mainHandler.post(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    showToast(ok
                            ? "Added " + words.size() + " words to Rambler voice dictionary."
                            : "Rambler dictionary isn't ready yet. Dictate once and try again.");
                    if (ok) {
                        invalidateDictWordsCacheAndReload();
                    }
                    refreshUi();
                });
            });
        } else if (requestCode == REQ_EXPORT_WORDS) {
            pendingExportKind = null;
            runAsync(() -> {
                List<String> words = RamblerMuseStatsBridge.readWords(this);
                if (words == null) {
                    toastOnMain("Dictionary not ready yet. Dictate once first.");
                    return;
                }
                if (words.isEmpty()) {
                    toastOnMain("Voice dictionary is empty.");
                    return;
                }
                String payload = RamblerMuseStatsBridge.formatExportText(words);
                boolean ok = writeTextToUri(uri, payload);
                toastOnMain(ok
                        ? "Exported Rambler voice dictionary."
                        : "Failed to write export file.");
            });
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_CONTACTS_PERMISSION) {
            boolean granted = grantResults != null
                    && grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED;
            if (granted) {
                syncContactsNow();
            } else {
                showToast("Contacts permission not granted.");
                refreshUi();
            }
        }
    }

    static String normalizeSection(String section) {
        if (section == null || section.isEmpty()) {
            return null;
        }
        if (SECTION_CONTACTS.equals(section)) {
            return SECTION_DICTIONARY;
        }
        if (SECTION_BANGLA.equals(section)
                || SECTION_AI_ENGINE.equals(section)
                || SECTION_PLAYGROUND.equals(section)
                || SECTION_WAVEFORM.equals(section)
                || SECTION_VOICE_ORB.equals(section)
                || SECTION_CUSTOM_INSTRUCTIONS.equals(section)
                || SECTION_BEHAVIOR.equals(section)
                || SECTION_PRODUCTIVITY.equals(section)
                || SECTION_DICTIONARY.equals(section)
                || SECTION_HISTORY.equals(section)
                || SECTION_HISTORY_LIST.equals(section)
                || SECTION_PERSONALIZED_STRIP.equals(section)
                || SECTION_UPDATES.equals(section)) {
            return section;
        }
        return null;
    }

    static String titleForSection(String section) {
        String normalized = normalizeSection(section);
        if (SECTION_BANGLA.equals(normalized)) {
            return "Rambler Bangla (engine & modes)";
        }
        if (SECTION_AI_ENGINE.equals(normalized)) {
            return "Optional Cloud AI (API Key)";
        }
        if (SECTION_PLAYGROUND.equals(normalized)) {
            return "Live Dictation Playground";
        }
        if (SECTION_WAVEFORM.equals(normalized)) {
            return "Waveform animation (Hex)";
        }
        if (SECTION_VOICE_ORB.equals(normalized)) {
            return "Floating Voice Toolbar";
        }
        if (SECTION_CUSTOM_INSTRUCTIONS.equals(normalized)) {
            return "Instructions & app rules";
        }
        if (SECTION_BEHAVIOR.equals(normalized)) {
            return "Dictation & reliability";
        }
        if (SECTION_PRODUCTIVITY.equals(normalized)) {
            return "Voice actions, snippets & replace";
        }
        if (SECTION_DICTIONARY.equals(normalized)) {
            return "Voice dictionary & contacts";
        }
        if (SECTION_HISTORY.equals(normalized)) {
            return "Dictation stats & history";
        }
        if (SECTION_HISTORY_LIST.equals(normalized)) {
            return "Dictation history";
        }
        if (SECTION_PERSONALIZED_STRIP.equals(normalized)) {
            return "Personalized strip (@, /, #, emails)";
        }
        if (SECTION_UPDATES.equals(normalized)) {
            return "App updates";
        }
        return "Rambler Enhancements";
    }

    private void openSection(String section) {
        if (!navigator.navigateTo(section)) {
            return;
        }
        activeSection = navigator.current();
        syncPredictiveBackCallback();
        setTitle(titleForSection(activeSection));
        refreshUi(true);
        if (SECTION_UPDATES.equals(activeSection)) {
            autoUpdateCheckedThisSession = false;
            maybeRunAutoUpdateCheck();
        }
    }

    String getActiveSectionForTesting() {
        return activeSection;
    }

    ScrollView getRootScrollViewForTesting() {
        return rootScrollView;
    }

    void openSectionForTesting(String section) {
        openSection(section);
    }

    void refreshUiForTesting(boolean resetScroll) {
        refreshUi(resetScroll);
    }

    private void refreshUi() {
        refreshUi(false);
    }

    private void refreshUi(boolean resetScroll) {
        if (contentContainer == null || isFinishing() || isDestroyed()) {
            return;
        }
        final int savedScrollY;
        if (resetScroll) {
            savedScrollY = 0;
            pendingRestoreScrollY = 0;
        } else if (pendingRestoreScrollY > 0) {
            savedScrollY = pendingRestoreScrollY;
            pendingRestoreScrollY = 0;
        } else if (rootScrollView != null) {
            savedScrollY = rootScrollView.getScrollY();
        } else {
            savedScrollY = 0;
        }
        historyListRefreshCallback = null;
        contentContainer.removeAllViews();

        if (activeSection == null) {
            buildHubScreen();
        } else if (SECTION_BANGLA.equals(activeSection)
                && (RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT
                || RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC)) {
            buildBanglaSection();
        } else if (SECTION_AI_ENGINE.equals(activeSection)) {
            buildAiEngineSection();
        } else if (SECTION_PLAYGROUND.equals(activeSection)) {
            RamblerPlaygroundSection.build(this, contentContainer, playgroundState, mainHandler);
        } else if (SECTION_WAVEFORM.equals(activeSection) && RamblerDynamicConfig.FEATURE_WAVEFORM) {
            buildWaveformSection();
        } else if (SECTION_VOICE_ORB.equals(activeSection)
                && (RamblerDynamicConfig.FEATURE_VOICE_ORB
                || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS)) {
            buildVoiceOrbSection();
        } else if (SECTION_CUSTOM_INSTRUCTIONS.equals(activeSection)
                && RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS) {
            buildCustomInstructionsSection();
        } else if (SECTION_BEHAVIOR.equals(activeSection)
                && (RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                || RamblerDynamicConfig.FEATURE_APP_CONTEXT
                || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                || RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS
                || RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS)) {
            buildDictationBehaviorSection();
        } else if (SECTION_PRODUCTIVITY.equals(activeSection)
                && RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            buildProductivitySection();
        } else if (SECTION_DICTIONARY.equals(activeSection)
                && (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                || RamblerDynamicConfig.FEATURE_CONTACT_NAMES)) {
            buildDictionaryAndContactsSection();
        } else if (SECTION_HISTORY.equals(activeSection)
                && RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            buildHistorySection();
        } else if (SECTION_HISTORY_LIST.equals(activeSection)
                && RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            buildHistoryListSection();
        } else if (SECTION_PERSONALIZED_STRIP.equals(activeSection)
                && RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS) {
            buildPersonalizedStripSection();
        } else if (SECTION_UPDATES.equals(activeSection)) {
            buildUpdatesSection();
        } else {
            buildHubScreen();
        }

        if (rootScrollView != null) {
            final ScrollView sv = rootScrollView;
            if (resetScroll) {
                sv.scrollTo(0, 0);
                sv.post(() -> sv.scrollTo(0, 0));
            } else if (savedScrollY > 0) {
                sv.scrollTo(0, savedScrollY);
                sv.post(() -> sv.scrollTo(0, savedScrollY));
            }
        }
    }

    private void buildHubScreen() {
        RamblerWaveformDialogs.Palette searchPal = RamblerWaveformDialogs.palette(this);
        LinearLayout searchBar = new LinearLayout(this);
        searchBar.setOrientation(LinearLayout.HORIZONTAL);
        searchBar.setGravity(Gravity.CENTER_VERTICAL);
        searchBar.setPadding(dp(14), dp(6), dp(14), dp(6));
        searchBar.setBackground(RamblerWaveformDialogs.tileBackground(this, false));

        EditText searchInput = new EditText(this);
        searchInput.setTag(TAG_HUB_SEARCH_INPUT);
        searchInput.setHint("Search settings…");
        searchInput.setText(hubSearchQuery == null ? "" : hubSearchQuery);
        searchInput.setSelection(searchInput.getText().length());
        searchInput.setSingleLine(true);
        searchInput.setBackground(null);
        searchInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        searchInput.setTextColor(searchPal.primary);
        searchInput.setHintTextColor(searchPal.secondary);
        searchInput.setInputType(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        searchBar.addView(searchInput, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView clearBtn = new TextView(this);
        clearBtn.setTag(TAG_HUB_SEARCH_CLEAR);
        clearBtn.setText("Clear");
        clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        clearBtn.setTypeface(Typeface.DEFAULT_BOLD);
        clearBtn.setTextColor(searchPal.accent);
        clearBtn.setPadding(dp(10), dp(6), dp(2), dp(6));
        clearBtn.setClickable(true);
        clearBtn.setFocusable(true);
        clearBtn.setOnClickListener(v -> searchInput.setText(""));
        searchBar.addView(clearBtn);

        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchParams.bottomMargin = dp(10);
        contentContainer.addView(searchBar, searchParams);

        LinearLayout searchResultsBox = new LinearLayout(this);
        searchResultsBox.setTag(TAG_HUB_SEARCH_RESULTS);
        searchResultsBox.setOrientation(LinearLayout.VERTICAL);
        contentContainer.addView(searchResultsBox, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout hubBodyBox = new LinearLayout(this);
        hubBodyBox.setTag(TAG_HUB_BODY);
        hubBodyBox.setOrientation(LinearLayout.VERTICAL);
        contentContainer.addView(hubBodyBox, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout previousContainer = contentContainer;
        contentContainer = hubBodyBox;
        try {
            buildHubBodyContent();
        } finally {
            contentContainer = previousContainer;
        }

        Runnable applyFilter = () -> {
            String query = hubSearchQuery == null ? "" : hubSearchQuery.trim();
            if (query.isEmpty()) {
                clearBtn.setVisibility(View.GONE);
                searchResultsBox.removeAllViews();
                searchResultsBox.setVisibility(View.GONE);
                hubBodyBox.setVisibility(View.VISIBLE);
                return;
            }
            clearBtn.setVisibility(View.VISIBLE);
            hubBodyBox.setVisibility(View.GONE);
            searchResultsBox.setVisibility(View.VISIBLE);
            searchResultsBox.removeAllViews();
            List<SettingsSearchEntry> matches = searchSettings(query);
            if (matches.isEmpty()) {
                TextView empty = new TextView(this);
                empty.setText("No settings match \"" + query + "\".");
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                empty.setTextColor(searchPal.secondary);
                empty.setPadding(dp(6), dp(12), dp(6), dp(12));
                searchResultsBox.addView(empty);
                return;
            }
            for (SettingsSearchEntry entry : matches) {
                addHubSearchResultCard(searchResultsBox, entry);
            }
        };

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                hubSearchQuery = s == null ? "" : s.toString();
                applyFilter.run();
            }
        });
        applyFilter.run();
    }

    private void addHubSearchResultCard(LinearLayout target, SettingsSearchEntry entry) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(13), dp(16), dp(13));
        card.setBackground(RamblerWaveformDialogs.tileBackground(this, false));
        card.setClickable(true);
        card.setFocusable(true);
        card.setTag(entry.section);
        card.setOnClickListener(v -> {
            hubSearchQuery = "";
            openSection(entry.section);
        });

        LinearLayout topLine = new LinearLayout(this);
        topLine.setOrientation(LinearLayout.HORIZONTAL);
        topLine.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = new TextView(this);
        titleView.setText(entry.title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(pal.primary);
        topLine.addView(titleView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView sectionBadge = new TextView(this);
        sectionBadge.setText(titleForSection(entry.section));
        sectionBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        sectionBadge.setTypeface(Typeface.DEFAULT_BOLD);
        sectionBadge.setTextColor(pal.accent);
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeParams.leftMargin = dp(10);
        topLine.addView(sectionBadge, badgeParams);
        card.addView(topLine);

        TextView summaryView = new TextView(this);
        summaryView.setText(entry.summary);
        summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        summaryView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams sumParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sumParams.topMargin = dp(4);
        card.addView(summaryView, sumParams);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = dp(9);
        target.addView(card, cardParams);
    }

    private void buildHubBodyContent() {
        RamblerAutoUpdater.ReleaseInfo pendingUpdate = availableUpdateInfo;
        boolean hasNewerUpdate = pendingUpdate != null
                && RamblerAutoUpdater.isNewerVersion(
                        pendingUpdate.tagName, RamblerAutoUpdater.CURRENT_VERSION);
        if (hasNewerUpdate) {
            addRow(
                    "App update available (" + pendingUpdate.tagName + ")",
                    "New SHA-256-verified Rambler Bangla release ready. Tap to view notes and update in-place.",
                    "Update",
                    true,
                    () -> showUpdateAvailableDialog(pendingUpdate));
        }

        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            LinearLayout statsCard = RamblerStatsCardView.buildCard(
                    this, true, () -> openSection(SECTION_HISTORY), this::refreshUi);
            LinearLayout.LayoutParams statsParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            statsParams.bottomMargin = dp(10);
            contentContainer.addView(statsCard, statsParams);
        }

        // Group 1: Bangla & voice engine
        addSectionHeader("Bangla & voice engine");
        if (RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT
                || RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC) {
            boolean enabled = GboardRamblerScriptFixSettings.isEnabled(this);
            int converted = GboardRamblerScriptFixSettings.getConvertedCount(this);
            String badge = enabled ? "ON" : "OFF";
            String summary = (RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT ? "Lite policy" : "")
                    + (RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT
                    && RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC ? " · " : "")
                    + (RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC ? "Phonetic, ITN & punctuation" : "")
                    + (converted > 0 ? (" · " + converted + " converted") : "");
            addRow("Rambler Bangla (engine & modes)", summary, badge, true,
                    () -> openSection(SECTION_BANGLA));
        }

        addRow(
                "Live Dictation Playground",
                "Test Pure Bangla, Mixed abc→বাংলা & English live with stage-by-stage trace and 1-tap Fix & Learn.",
                "Test",
                true,
                () -> openSection(SECTION_PLAYGROUND));

        if (RamblerDynamicConfig.FEATURE_WAVEFORM) {
            SharedPreferences prefs = RamblerWaveformSettings.preferencesOrNull(this);
            RamblerWaveformSettings.SettingsSnapshot snap =
                    RamblerWaveformSettings.snapshotFromPreferences(prefs);
            boolean hexOn = !snap.isGboardDefault();
            String badge = displayListening(snap.getListeningStyle());
            String summary = hexOn
                    ? "Listening: " + displayColor(snap.getListeningColorValue(), false)
                    + " · Processing: " + displayProcessing(snap.getProcessingStyle())
                    + " (" + displayColor(snap.getProcessingColorValue(), true) + ")"
                    : "Using Gboard's stock Rambler light bar.";
            addRow("Waveform animation (Hex)", summary, badge, true,
                    () -> openSection(SECTION_WAVEFORM));
        }

        if (RamblerDynamicConfig.FEATURE_VOICE_ORB
                || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            boolean floatingOn =
                    RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(this);
            String orientation =
                    RamblerEnhancementsSettings.readFloatingToolbarOrientation(this);
            boolean shrunk =
                    RamblerEnhancementsSettings.readFloatingToolbarShrunk(this);
            String badge;
            if (!floatingOn) {
                badge = "Off";
            } else if (shrunk) {
                badge = "Orb";
            } else {
                badge = RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL.equals(orientation)
                        ? "Horizontal"
                        : "Vertical";
            }
            addRow(
                    "Floating Voice Toolbar",
                    "Movable Horizontal/Vertical toolbar, shrinkable Circular Orb, GTA 5 hold-wheel & perimeter waveform border",
                    badge,
                    true,
                    () -> openSection(SECTION_VOICE_ORB));
        }

        // Group 2: Dictation rules & automation
        boolean hasRulesGroup = RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS
                || RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                || RamblerDynamicConfig.FEATURE_APP_CONTEXT
                || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                || RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS
                || RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS;
        if (hasRulesGroup) {
            addSectionHeader("Dictation rules & automation");
        }
        if (RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS) {
            String defInstr = RamblerMuseStatsBridge.readCustomInstruction(this).trim();
            List<RamblerCustomInstructionRules.Rule> rules =
                    RamblerCustomInstructionRules.readRules(this);
            List<RamblerCustomInstructionRules.LocaleRule> localeRules =
                    RamblerCustomInstructionRules.readLocaleRules(this);
            java.util.Set<String> disabled =
                    RamblerCustomInstructionRules.readDisabledApps(this);
            int totalRules = rules.size() + localeRules.size();
            String badge = totalRules > 0
                    ? (totalRules + (totalRules == 1 ? " rule" : " rules"))
                    : (defInstr.isEmpty() ? "Empty" : "Default");
            String summary = (defInstr.isEmpty() ? "Default empty" : "Default set")
                    + " · " + rules.size() + (rules.size() == 1 ? " app" : " apps")
                    + (localeRules.isEmpty()
                            ? ""
                            : (" · " + localeRules.size()
                                    + (localeRules.size() == 1 ? " language" : " languages")))
                    + (disabled.isEmpty() ? "" : (" · " + disabled.size() + " disabled"));
            addRow("Instructions & app rules", summary, badge, true,
                    () -> openSection(SECTION_CUSTOM_INSTRUCTIONS));
        }

        if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                || RamblerDynamicConfig.FEATURE_APP_CONTEXT
                || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                || RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS
                || RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS) {
            List<String> parts = new ArrayList<String>();
            if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
                parts.add("Append-only "
                        + (RamblerEnhancementsSettings.readAppendOnly(this) ? "ON" : "OFF"));
                parts.add("Cursor "
                        + (RamblerEnhancementsSettings.readCursorEditingEnabled(this) ? "ON" : "OFF"));
            }
            if (RamblerDynamicConfig.FEATURE_APP_CONTEXT) {
                parts.add("App context "
                        + (RamblerEnhancementsSettings.readAppContextEnabled(this) ? "ON" : "OFF"));
            }
            if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
                parts.add("Strip period "
                        + (RamblerEnhancementsSettings.readStripTrailingPeriod(this) ? "ON" : "OFF"));
                parts.add("Retry "
                        + (RamblerEnhancementsSettings.readAutoParallelRetryEnabled(this) ? "ON" : "OFF"));
                if (RamblerEnhancementsSettings.readDictationSoundsEnabled(this)) {
                    parts.add("Sounds " + RamblerDictationSounds.displayStyleName(
                            RamblerEnhancementsSettings.readDictationSoundsStyle(this)));
                }
            }
            int autoStopSec = RamblerEnhancementsSettings.readRamblerAutoStopSeconds(this);
            if (autoStopSec > 0) {
                parts.add("Auto-stop " + autoStopSec + "s");
            }
            String summary = parts.isEmpty()
                    ? "Quick access & Rambler UI flags"
                    : joinMiddleDot(parts);
            int maxSec = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                    ? RamblerEnhancementsSettings.readMaxSessionSeconds(this)
                    : 0;
            String badge = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                    ? RamblerTextPipeline.formatDurationBadge(maxSec)
                    : "Configure";
            addRow("Dictation & reliability", summary, badge, true,
                    () -> openSection(SECTION_BEHAVIOR));
        }

        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            boolean sendOn = RamblerEnhancementsSettings.readVoiceSendEnabled(this);
            boolean searchOn = RamblerEnhancementsSettings.readVoiceSearchEnabled(this);
            boolean autoSearchOn = RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(this);
            int autoSearchAppCount = RamblerEnhancementsSettings.readAutoSearchApps(this).size();
            boolean autoSearchActive = autoSearchOn && autoSearchAppCount > 0;
            int snippetCount = RamblerTextPipeline.readSnippets(this).size();
            int replaceCount = RamblerTextPipeline.readReplaceRules(this).size();
            String badge;
            if (autoSearchActive && sendOn) {
                badge = "Auto-search · Send";
            } else if (autoSearchActive) {
                badge = "Auto-search (" + autoSearchAppCount + ")";
            } else if (sendOn && searchOn) {
                badge = "Send · Search";
            } else if (sendOn) {
                badge = "Send ON";
            } else if (searchOn) {
                badge = "Search ON";
            } else if (snippetCount + replaceCount > 0) {
                int total = snippetCount + replaceCount;
                badge = total + (total == 1 ? " rule" : " rules");
            } else {
                badge = "Off";
            }
            String autoSearchPart = autoSearchOn
                    ? ("Auto-search " + autoSearchAppCount + (autoSearchAppCount == 1 ? " app" : " apps"))
                    : "Auto-search OFF";
            String summary = autoSearchPart
                    + " · Send " + (sendOn ? "ON" : "OFF")
                    + " · " + snippetCount + (snippetCount == 1 ? " snippet" : " snippets")
                    + " · " + replaceCount + " replace";
            addRow("Voice actions, spoken snippets & replace", summary, badge, true,
                    () -> openSection(SECTION_PRODUCTIVITY));
        }

        // Group 3: Vocabulary & history
        boolean hasVocabGroup = RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                || RamblerDynamicConfig.FEATURE_CONTACT_NAMES
                || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        if (hasVocabGroup) {
            addSectionHeader("Vocabulary & history");
        }
        if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                || RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
            List<String> parts = new ArrayList<String>();
            String badge = "Manage";
            if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) {
                ensureDictWordsLoadedAsync(false);
                boolean useDict = RamblerEnhancementsSettings.readUseDictionaryWords(this);
                parts.add("Dictionary " + (useDict ? "ON" : "OFF"));
                if (!dictWordsLoaded) {
                    parts.add("Loading words…");
                    badge = "…";
                } else {
                    List<String> words = cachedDictWords;
                    if (words == null) {
                        parts.add("Store pending");
                    } else {
                        parts.add(words.size() + (words.size() == 1 ? " word" : " words"));
                        badge = words.size() + (words.size() == 1 ? " word" : " words");
                    }
                }
            }
            if (RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
                int seeded = RamblerContactsRuntime.readSeededCount(this);
                parts.add(seeded + " contacts synced");
                if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) {
                    badge = seeded + " synced";
                }
            }
            addRow("Voice dictionary & contacts", joinMiddleDot(parts), badge, true,
                    () -> openSection(SECTION_DICTIONARY));
        }

        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            boolean histOn = RamblerEnhancementsSettings.readHistoryEnabled(this);
            int count = RamblerTextPipeline.readHistory(this).size();
            String summary = (histOn ? "History ON" : "History OFF")
                    + " · On-device WPM, latency & time-saved stats plus your last "
                    + RamblerTextPipeline.MAX_HISTORY_ENTRIES + " dictations.";
            addRow("Dictation stats & history", summary, count + " saved", true,
                    () -> openSection(SECTION_HISTORY));
        }

        // In-app footer (Backup lives in Patches → System → Backup & Restore; App updates lives in Settings → About)
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        TextView creditView = new TextView(this);
        creditView.setText("Rambler Bangla v" + RamblerAutoUpdater.CURRENT_VERSION
                + " — by muhib-karim (GPLv3)");
        creditView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        creditView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams creditParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        creditParams.topMargin = dp(10);
        contentContainer.addView(creditView, creditParams);
    }

    private void buildUpdatesSection() {
        addSectionHeader("GitHub Releases auto-updater");
        boolean autoUpdateOn = RamblerEnhancementsSettings.readAutoCheckUpdates(this);
        addToggleRow(
                "Auto-check for updates",
                "Automatically checks muhib-karim/Rambler-Bangla on GitHub Releases (at most once every 12h when opening Settings). Downloads are SHA-256 verified before 1-tap install.",
                autoUpdateOn,
                checked -> {
                    RamblerEnhancementsSettings.writeAutoCheckUpdates(this, checked);
                    if (checked) {
                        triggerManualUpdateCheck();
                    } else {
                        refreshUi();
                    }
                });
        RamblerAutoUpdater.ReleaseInfo pendingUpdate = availableUpdateInfo;
        String latestSeen = RamblerEnhancementsSettings.readLatestSeenTag(this);
        String updateBadge;
        String updateSummary;
        if (checkingForUpdates) {
            updateBadge = "Checking...";
            updateSummary = "Checking GitHub Releases for a newer Rambler Bangla build...";
        } else if (pendingUpdate != null && RamblerAutoUpdater.isNewerVersion(pendingUpdate.tagName, RamblerAutoUpdater.CURRENT_VERSION)) {
            updateBadge = "Update " + pendingUpdate.tagName;
            updateSummary = "New release ready (" + pendingUpdate.tagName + "). Tap to download, verify SHA-256, and update in-place.";
        } else {
            updateBadge = "v" + RamblerAutoUpdater.CURRENT_VERSION;
            updateSummary = "Installed: v" + RamblerAutoUpdater.CURRENT_VERSION
                    + (latestSeen != null && !latestSeen.isEmpty() ? " · Latest checked: " + latestSeen : "")
                    + ". Tap to check GitHub Releases now.";
        }
        addRow(
                "Check for updates now",
                updateSummary,
                updateBadge,
                true,
                () -> {
                    if (pendingUpdate != null && RamblerAutoUpdater.isNewerVersion(pendingUpdate.tagName, RamblerAutoUpdater.CURRENT_VERSION)) {
                        showUpdateAvailableDialog(pendingUpdate);
                    } else {
                        triggerManualUpdateCheck();
                    }
                });

        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        TextView infoView = new TextView(this);
        infoView.setText("Updates download exclusively from github.com/"
                + RamblerAutoUpdater.REPO_SLUG
                + " and verify SHA256SUMS.txt before handing off to Android's installer.\n\n"
                + "Note: Because Rambler Bangla is an ~89 MB full keyboard package, Android typically takes 20–30 seconds after you tap Update (and 'Install without scanning' if prompted) to verify and complete the update in the background. Please wait — your keyboard will refresh automatically.");
        infoView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        infoView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        infoParams.topMargin = dp(10);
        contentContainer.addView(infoView, infoParams);
    }

    private void buildBanglaSection() {
        addSectionHeader("Bengali script & voice engine");
        boolean enabled = GboardRamblerScriptFixSettings.isEnabled(this);
        addToggleRow(
                "Bangla script correction (3-keyboard modes)",
                "বাংলা = 100% Bangla Unicode (with loanwords) · abc → বাংলা = Mixed Bangla + English inside the same sentence · English (US) = English / phonetic Latin only. Preserves #hashtags, @handles, URLs, and emails.",
                enabled,
                checked -> {
                    GboardRamblerScriptFixSettings.setEnabled(this, checked);
                    refreshUi();
                });

        boolean banglaDigitsOn = GboardRamblerScriptFixSettings.isBanglaDigitsEnabled(this);
        addToggleRow(
                "Bengali numerals (০-৯) on Bangla keyboard",
                "Convert spoken numbers and percentages (e.g. 100% → ১০০%) to Bengali digits on the native বাংলা keyboard. URLs, emails, handles, and times like 10:30am stay ASCII.",
                banglaDigitsOn,
                checked -> {
                    GboardRamblerScriptFixSettings.setBanglaDigitsEnabled(this, checked);
                    refreshUi();
                });

        boolean banglaItnOn = RamblerEnhancementsSettings.readBanglaItnEnabled(this);
        addToggleRow(
                "Spoken Bangla ITN (numbers, currency & dates)",
                "Normalizes spoken Bengali number phrases, taka amounts, percentages, and dates (e.g. \"পাঁচশো টাকা\") into clean numerals while keeping URLs and handles untouched.",
                banglaItnOn,
                checked -> {
                    RamblerEnhancementsSettings.writeBanglaItnEnabled(this, checked);
                    refreshUi();
                });

        boolean autoPunctEnabled = RamblerEnhancementsSettings.readAutoPunctuationEnabled(this);
        String autoPunctMode = RamblerEnhancementsSettings.readAutoPunctuationMode(this);
        boolean effectiveAutoPunct = autoPunctEnabled
                && !RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_OFF.equals(autoPunctMode);
        addToggleRow(
                "Auto-punctuation (smart dari & questions)",
                "Automatically restores Bengali dari (।) or question marks (?) when a dictated sentence finishes without ending punctuation (skipped in search bars and sensitive fields).",
                effectiveAutoPunct,
                checked -> {
                    RamblerEnhancementsSettings.writeAutoPunctuationEnabled(this, checked);
                    if (checked
                            && RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_OFF.equals(
                                    RamblerEnhancementsSettings.readAutoPunctuationMode(this))) {
                        RamblerEnhancementsSettings.writeAutoPunctuationMode(
                                this, RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_SMART);
                    }
                    refreshUi();
                });
        if (effectiveAutoPunct) {
            addRow(
                    "Auto-punctuation style",
                    describeAutoPunctuationMode(autoPunctMode),
                    displayAutoPunctuationMode(autoPunctMode),
                    true,
                    () -> showAutoPunctuationModeDialog(autoPunctMode));
        }

        boolean pairOn = GboardRamblerLayoutPair.isToggleOn(this);
        addToggleRow(
                "Also mix Bangla on English (US) keyboard",
                "Off by default so English (US) stays 100% English / phonetic Latin even when you speak Bangla. Turn ON only if you want English (US) to also convert Bangla into Bengali script.",
                pairOn,
                checked -> {
                    GboardRamblerLayoutPair.setToggleOn(this, checked);
                    refreshUi();
                });

        addSectionHeader("Status");
        int converted = GboardRamblerScriptFixSettings.getConvertedCount(this);
        String activeLayers = "Active mode: " + GboardRamblerScriptFix.activeModeSummary() + "\n"
                + (RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT
                ? "Lite prompt policy: ACTIVE\n" : "Lite prompt policy: not patched\n")
                + (RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC
                ? "3-Mode Phonetic + Mixed + Context LM engine: ACTIVE\n"
                        + GboardRamblerScriptFix.activeEngineMetricsSummary() + "\n"
                : "Phonetic engine: not patched\n")
                + "Converted voice commits: " + converted;
        addRow("Active Bangla layers", activeLayers, enabled ? "Active" : "Paused", false, null);
        boolean cloudAiActive = RamblerEnhancementsSettings.readByokCleanupEnabled(this)
                || RamblerEnhancementsSettings.readDirectAsrEnabled(this);
        addRow(
                "Optional Cloud AI (API Key)",
                "Not needed for offline Bangla. Only open this if you want to plug in your own Gemini or OpenAI/Whisper API key.",
                cloudAiActive ? "Active" : "Off",
                true,
                () -> openSection(SECTION_AI_ENGINE));
    }

    private void buildAiEngineSection() {
        addRow(
                "Offline Bangla is already active",
                "All built-in Bangla & Bangladeshi speech improvements run offline automatically. You do not need anything on this screen unless you have your own Gemini or OpenAI/Whisper API key.",
                null,
                false,
                null);

        addSectionHeader("AI text polish (optional)");
        boolean byokOn = RamblerEnhancementsSettings.readByokCleanupEnabled(this);
        String provider = RamblerEnhancementsSettings.readByokProvider(this);
        String byokModel = RamblerEnhancementsSettings.readByokModel(this);
        String byokEndpoint = RamblerEnhancementsSettings.readByokEndpoint(this);
        boolean hasByokKey = !RamblerEnhancementsSettings.readByokApiKey(this).isEmpty();
        addToggleRow(
                "Polish Bangla with AI after typing",
                "Types offline Bangla immediately, then asks Gemini or OpenAI to fix remaining slips in-place. Skipped in passwords & incognito.",
                byokOn,
                checked -> {
                    RamblerEnhancementsSettings.writeByokCleanupEnabled(this, checked);
                    if (checked && !RamblerEnhancementsSettings.hasUsableByokConfig(this)) {
                        showToast("Paste an API key below to activate AI polish.");
                    }
                    refreshUi();
                });
        if (byokOn) {
            addRow(
                    "AI provider",
                    RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT.equals(provider)
                            ? "OpenAI-compatible HTTPS API or local loopback server (127.0.0.1)"
                            : "Google Gemini API",
                    RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT.equals(provider) ? "OpenAI / Local" : "Gemini",
                    true,
                    () -> {
                        String next = RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT.equals(provider)
                                ? RamblerByokCleanupEngine.PROVIDER_GEMINI
                                : RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT;
                        RamblerEnhancementsSettings.writeByokProvider(this, next);
                        RamblerEnhancementsSettings.writeByokModel(this, "");
                        showToast("AI provider: " + next);
                        refreshUi();
                    });
            addRow(
                    "Model",
                    "Model name sent to the selected AI provider.",
                    byokModel,
                    true,
                    () -> showSingleLineInputDialog("AI model", "e.g. gemini-2.5-flash-lite", byokModel, false, val -> {
                        RamblerEnhancementsSettings.writeByokModel(this, val);
                        refreshUi();
                    }));
            if (RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT.equals(provider)) {
                addRow(
                        "Endpoint URL",
                        "HTTPS URL (or http://127.0.0.1 for a local server).",
                        byokEndpoint.isEmpty() ? "Default" : byokEndpoint,
                        true,
                        () -> showSingleLineInputDialog("Endpoint URL", "https://api.groq.com/openai/v1/chat/completions", byokEndpoint, false, val -> {
                            if (!val.trim().isEmpty() && !RamblerByokCleanupEngine.isAllowedEndpoint(val.trim())) {
                                showToast("Only HTTPS or localhost loopback endpoints are allowed.");
                                return;
                            }
                            RamblerEnhancementsSettings.writeByokEndpoint(this, val);
                            refreshUi();
                        }));
            }
            addRow(
                    "API key",
                    "Saved privately on this device only. Never logged and never exported in backups.",
                    hasByokKey ? "Saved" : "Not set",
                    true,
                    () -> showSingleLineInputDialog("API key (leave blank to clear)", "Paste API key", "", true, val -> {
                        RamblerEnhancementsSettings.writeByokApiKey(this, val);
                        showToast(val.trim().isEmpty() ? "API key cleared" : "API key saved");
                        refreshUi();
                    }));
        }

        addSectionHeader("Cloud mic on Spacebar hold (optional)");
        boolean directOn = RamblerEnhancementsSettings.readDirectAsrEnabled(this);
        String asrMode = RamblerEnhancementsSettings.readDirectAsrMode(this);
        String asrModel = RamblerEnhancementsSettings.readDirectAsrModel(this);
        String asrEndpoint = RamblerEnhancementsSettings.readDirectAsrEndpoint(this);
        boolean nativeOk = RamblerDirectAsrModelManager.hasNativeRuntimeSupport(this);
        addToggleRow(
                "Use Gemini / Whisper mic on Spacebar hold",
                "Replaces Gboard / Rambler+ when you long-press Spacebar and sends your voice straight to Gemini or Whisper. Requires an API key.",
                directOn,
                checked -> {
                    RamblerEnhancementsSettings.writeDirectAsrEnabled(this, checked);
                    if (checked && !RamblerEnhancementsSettings.hasUsableDirectAsrConfig(this)) {
                        showToast("Paste an API key below — Spacebar hold uses this service while ON.");
                    }
                    refreshUi();
                });
        if (directOn) {
            if (!nativeOk && RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA.equals(asrMode)) {
                asrMode = RamblerDirectAsrEngine.MODE_GEMINI_AUDIO;
                RamblerEnhancementsSettings.writeDirectAsrMode(this, asrMode);
            }
            boolean hasAsrKey = !RamblerEnhancementsSettings.readDirectAsrApiKey(this).isEmpty();
            if (!RamblerEnhancementsSettings.hasUsableDirectAsrConfig(this)) {
                addRow(
                        "API key required",
                        "Spacebar hold will not dictate until you paste an API key below (or turn the switch above OFF to use normal Rambler+).",
                        "Action needed",
                        false,
                        null);
            }
            final String activeAsrMode = asrMode;
            String modeLabel = RamblerDirectAsrEngine.MODE_WHISPER_API.equals(activeAsrMode)
                    ? "Whisper API"
                    : (RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA.equals(activeAsrMode)
                            ? "On-Device Pack"
                            : "Gemini Audio");
            addRow(
                    "Audio service",
                    nativeOk
                            ? "Tap to switch: Gemini Audio, Whisper API, or On-Device Pack."
                            : "Tap to switch between Google Gemini Audio and Whisper API.",
                    modeLabel,
                    true,
                    () -> {
                        String next;
                        if (RamblerDirectAsrEngine.MODE_GEMINI_AUDIO.equals(activeAsrMode)) {
                            next = RamblerDirectAsrEngine.MODE_WHISPER_API;
                        } else if (nativeOk && RamblerDirectAsrEngine.MODE_WHISPER_API.equals(activeAsrMode)) {
                            next = RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA;
                        } else {
                            next = RamblerDirectAsrEngine.MODE_GEMINI_AUDIO;
                        }
                        RamblerEnhancementsSettings.writeDirectAsrMode(this, next);
                        RamblerEnhancementsSettings.writeDirectAsrModel(this, "");
                        showToast("Audio service: " + next);
                        refreshUi();
                    });
            if (!RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA.equals(activeAsrMode)) {
                addRow(
                        "Audio model",
                        "Model name for voice transcription.",
                        asrModel,
                        true,
                        () -> showSingleLineInputDialog("Audio model", "e.g. gemini-2.5-flash or whisper-large-v3-turbo", asrModel, false, val -> {
                            RamblerEnhancementsSettings.writeDirectAsrModel(this, val);
                            refreshUi();
                        }));
                if (RamblerDirectAsrEngine.MODE_WHISPER_API.equals(activeAsrMode)) {
                    addRow(
                            "Whisper API URL",
                            "HTTPS /v1/audio/transcriptions URL.",
                            asrEndpoint.isEmpty() ? "Default" : asrEndpoint,
                            true,
                            () -> showSingleLineInputDialog("Whisper endpoint URL", RamblerDirectAsrEngine.DEFAULT_WHISPER_ENDPOINT, asrEndpoint, false, val -> {
                                if (!val.trim().isEmpty() && !RamblerByokCleanupEngine.isAllowedEndpoint(val.trim())) {
                                    showToast("Only HTTPS or localhost endpoints are allowed.");
                                    return;
                                }
                                RamblerEnhancementsSettings.writeDirectAsrEndpoint(this, val);
                                refreshUi();
                            }));
                }
                addRow(
                        "Audio API key",
                        "Reuses your Gemini key automatically if left blank in Gemini Audio mode. Never backed up.",
                        hasAsrKey ? "Saved" : "Not set",
                        true,
                        () -> showSingleLineInputDialog("Audio API key (blank clears)", "Paste API key", "", true, val -> {
                            RamblerEnhancementsSettings.writeDirectAsrApiKey(this, val);
                            showToast(val.trim().isEmpty() ? "Audio API key cleared" : "Audio API key saved");
                            refreshUi();
                        }));
            }
        }

        // Only display downloadable on-device packs when at least one published/installed pack or native runtime exists.
        java.util.List<RamblerDirectAsrModelManager.ModelPackDescriptor> availablePacks =
                new java.util.ArrayList<RamblerDirectAsrModelManager.ModelPackDescriptor>();
        for (RamblerDirectAsrModelManager.ModelPackDescriptor pack : RamblerDirectAsrModelManager.getCatalog()) {
            if (RamblerDirectAsrModelManager.isPackInstalled(this, pack)
                    || (nativeOk && pack.hasValidSha256())) {
                availablePacks.add(pack);
            }
        }
        if (!availablePacks.isEmpty()) {
            addSectionHeader("On-device model packs");
            for (RamblerDirectAsrModelManager.ModelPackDescriptor pack : availablePacks) {
                boolean installed = RamblerDirectAsrModelManager.isPackInstalled(this, pack);
                String sizeMb = String.format(Locale.US, "%.0f MB", pack.sizeBytes / (1024.0 * 1024.0));
                addRow(
                        pack.displayName,
                        pack.description + " (" + sizeMb + ")",
                        installed ? "Installed" : "Download",
                        true,
                        () -> {
                            if (installed) {
                                showConfirmDialog(
                                        "Delete model pack?",
                                        "Remove " + pack.displayName + " from local storage?",
                                        () -> {
                                            RamblerDirectAsrModelManager.deletePack(this, pack.id);
                                            showToast("Deleted " + pack.displayName);
                                            refreshUi();
                                        });
                            } else {
                                final Context appCtx = getApplicationContext();
                                final int[] lastBucket = new int[] { -1 };
                                RamblerDirectAsrModelManager.downloadPackAsync(
                                        appCtx,
                                        pack,
                                        new RamblerDirectAsrModelManager.DownloadCallback() {
                                            @Override
                                            public void onProgress(RamblerDirectAsrModelManager.DownloadProgressSnapshot snap) {
                                                int bucket = snap == null ? -1 : snap.percent / 10;
                                                if (bucket == lastBucket[0]) {
                                                    return;
                                                }
                                                lastBucket[0] = bucket;
                                                mainHandler.post(() -> {
                                                    if (isFinishing() || isDestroyed()) {
                                                        return;
                                                    }
                                                    refreshUi();
                                                });
                                            }

                                            @Override
                                            public void onCompleted(
                                                    RamblerDirectAsrModelManager.ModelPackDescriptor p,
                                                    java.io.File dir,
                                                    String sha) {
                                                RamblerEnhancementsSettings.writeDirectAsrPackId(appCtx, p.id);
                                                mainHandler.post(() -> {
                                                    if (isFinishing() || isDestroyed()) {
                                                        return;
                                                    }
                                                    showToast("Installed " + p.displayName);
                                                    refreshUi();
                                                });
                                            }

                                            @Override
                                            public void onError(String packId, String msg) {
                                                mainHandler.post(() -> {
                                                    if (isFinishing() || isDestroyed()) {
                                                        return;
                                                    }
                                                    showToast("Download failed: " + msg);
                                                    refreshUi();
                                                });
                                            }
                                        });
                                showToast("Downloading " + pack.displayName + "…");
                            }
                        });
            }
        }
    }

    private void buildWaveformSection() {
        SharedPreferences prefs = RamblerWaveformSettings.preferencesOrNull(this);
        RamblerWaveformSettings.SettingsSnapshot snapshot =
                RamblerWaveformSettings.snapshotFromPreferences(prefs);
        boolean hexEnabled = !snapshot.isGboardDefault();
        if (!hexEnabled) {
            previewStage = HexDotScopeSimulation.Stage.RECORDING;
        }

        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        LinearLayout previewHeader = new LinearLayout(this);
        previewHeader.setOrientation(LinearLayout.HORIZONTAL);
        previewHeader.setGravity(Gravity.CENTER_VERTICAL);
        TextView previewLabel = new TextView(this);
        previewLabel.setText("Live preview");
        previewLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        previewLabel.setTextColor(pal.secondary);
        previewHeader.addView(previewLabel, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        if (hexEnabled) {
            TextView stageToggle = new TextView(this);
            stageToggle.setText(previewStage == HexDotScopeSimulation.Stage.RECORDING
                    ? "Listening (tap for Processing)"
                    : "Processing (tap for Listening)");
            stageToggle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            stageToggle.setTypeface(Typeface.DEFAULT_BOLD);
            stageToggle.setTextColor(pal.accent);
            stageToggle.setPadding(dp(8), dp(2), dp(4), dp(2));
            stageToggle.setClickable(true);
            stageToggle.setFocusable(true);
            stageToggle.setOnClickListener(v -> {
                previewStage = previewStage == HexDotScopeSimulation.Stage.RECORDING
                        ? HexDotScopeSimulation.Stage.PROCESSING
                        : HexDotScopeSimulation.Stage.RECORDING;
                refreshUi();
            });
            previewHeader.addView(stageToggle);
        }
        contentContainer.addView(previewHeader);

        RamblerWaveformPreviewView preview = new RamblerWaveformPreviewView(this);
        preview.setPreviewState(snapshot, previewStage);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(60));
        previewParams.topMargin = dp(6);
        previewParams.bottomMargin = dp(12);
        contentContainer.addView(preview, previewParams);

        addRow(
                "Listening animation",
                "Plays while you speak. Choose from 7 custom waveforms or Gboard Default.",
                displayListening(snapshot.getListeningStyle()),
                true,
                () -> RamblerWaveformDialogs.showAnimationChoiceDialog(
                        this,
                        "Listening animation",
                        "Shown while you speak. Tap an option to preview.",
                        LISTENING_LABELS,
                        LISTENING_DESCS,
                        LISTENING_VALUES,
                        snapshot.getListeningStyle(),
                        snapshot,
                        false,
                        selected -> {
                            RamblerWaveformSettings.writeListeningStyle(this, selected);
                            refreshUi();
                        }));

        addRow(
                "Processing animation",
                hexEnabled
                        ? "Plays after you stop speaking, while Rambler transcribes and formats."
                        : "Select a Hex listening animation above to customize.",
                hexEnabled ? displayProcessing(snapshot.getProcessingStyle()) : "Stock",
                hexEnabled,
                () -> RamblerWaveformDialogs.showAnimationChoiceDialog(
                        this,
                        "Processing animation",
                        "Shown briefly after you stop speaking while Rambler transcribes.",
                        PROCESSING_LABELS,
                        PROCESSING_DESCS,
                        PROCESSING_VALUES,
                        snapshot.getProcessingStyle(),
                        snapshot,
                        true,
                        selected -> {
                            RamblerWaveformSettings.writeProcessingStyle(this, selected);
                            refreshUi();
                        }));

        String listenSelection = RamblerWaveformSettings.readListeningColorSelection(prefs);
        String listenCustom = RamblerWaveformSettings.readListeningCustomColor(prefs);
        addRow(
                "Listening color",
                hexEnabled
                        ? "Waveform color shown while you speak."
                        : "Select a Hex listening animation above to customize.",
                hexEnabled ? displayColor(snapshot.getListeningColorValue(), false) : "Stock",
                hexEnabled,
                () -> openColorDialog(
                        "Listening waveform color",
                        snapshot.getListeningColorValue(),
                        listenSelection,
                        listenCustom,
                        snapshot,
                        false));

        String processSelection = RamblerWaveformSettings.readProcessingColorSelection(prefs);
        String processCustom = RamblerWaveformSettings.readProcessingCustomColor(prefs);
        addRow(
                "Processing color",
                hexEnabled
                        ? "Animation color shown while Rambler transcribes."
                        : "Select a Hex listening animation above to customize.",
                hexEnabled ? displayColor(snapshot.getProcessingColorValue(), true) : "Stock",
                hexEnabled,
                () -> openColorDialog(
                        "Processing waveform color",
                        snapshot.getProcessingColorValue(),
                        processSelection,
                        processCustom,
                        snapshot,
                        true));

        addRow(
                "Hex tuning",
                hexEnabled
                        ? "Glow style (Strip trace or iOS halo), dot spacing, glow strength, and voice response."
                        : "Select a Hex listening animation above to customize.",
                hexEnabled ? displayTuning(snapshot) : "Stock",
                hexEnabled,
                () -> RamblerWaveformDialogs.showTuningDialog(
                        this,
                        snapshot,
                        (glowLook, spacing, glow, response) -> {
                            RamblerWaveformSettings.writeTuning(
                                    this, glowLook, spacing, glow, response);
                            refreshUi();
                        }));
    }

    private void buildCustomInstructionsSection() {
        ensureInstalledAppsLoadedAsync();
        String current = RamblerMuseStatsBridge.readCustomInstruction(this).trim();
        List<RamblerCustomInstructionRules.Rule> rules =
                RamblerCustomInstructionRules.readRules(this);
        java.util.Set<String> disabledApps =
                RamblerCustomInstructionRules.readDisabledApps(this);
        Map<String, String> labels = packageLabelCache;

        addSectionHeader("Default prompt");
        addRow(
                "Default instruction",
                current.isEmpty()
                        ? "Empty — custom instructions only run in apps matched by a rule below."
                        : current,
                current.isEmpty() ? "Empty" : "Fallback",
                true,
                () -> showTextInputDialog(
                        "Default custom instruction",
                        "Applied in apps without a matching rule. Leave blank to only use app rules below.",
                        current,
                        value -> {
                            boolean ok = RamblerMuseStatsBridge.writeCustomInstruction(this, value);
                            showToast(ok
                                    ? (value.trim().isEmpty()
                                            ? "Default instruction cleared."
                                            : "Default instruction saved.")
                                    : "Could not save custom instructions.");
                            refreshUi();
                        }));

        if (!current.isEmpty() && rules.isEmpty()) {
            addRow(
                    "Use only in selected apps",
                    "Move your current Default instruction into an app rule and pick which apps should use it (clears Default).",
                    "Quick setup",
                    true,
                    () -> withInstalledApps((apps, map) -> RamblerAppRuleDialogs.showAppPickerDialog(
                            this,
                            "Choose apps for your custom instruction",
                            "Your current prompt will only be sent in these apps and cleared as Default.",
                            Collections.<String>emptyList(),
                            apps,
                            picked -> {
                                if (picked.isEmpty()) {
                                    showToast("No apps selected; Default instruction unchanged.");
                                    return;
                                }
                                RamblerCustomInstructionRules.Rule rule =
                                        new RamblerCustomInstructionRules.Rule(
                                                "rule_" + System.currentTimeMillis(),
                                                "Selected apps",
                                                current,
                                                picked,
                                                false);
                                RamblerCustomInstructionRules.upsertRule(this, rule);
                                RamblerMuseStatsBridge.writeCustomInstruction(this, "");
                                showToast("Applied custom instruction to " + picked.size() + " app(s).");
                                refreshUi();
                            })));
        }

        addSectionHeader("Per-app rules & behavior overrides");
        for (RamblerCustomInstructionRules.Rule rule : rules) {
            String appSummary = RamblerCustomInstructionRules.formatPackageList(
                    rule.packages, labels, 4);
            String promptPreview = rule.instruction.isEmpty()
                    ? "(Behavior overrides only)"
                    : (rule.instruction.length() > 96
                            ? rule.instruction.substring(0, 96) + "…"
                            : rule.instruction);
            String modeTag = rule.combineWithDefault ? " · +Default" : "";
            String overrideBadges = rule.formatBehaviorOverrideBadges();
            StringBuilder summaryBuilder = new StringBuilder(appSummary).append(modeTag);
            if (!overrideBadges.isEmpty()) {
                summaryBuilder.append('\n').append(overrideBadges);
            }
            summaryBuilder.append('\n').append(promptPreview);
            addRow(
                    rule.displayName(),
                    summaryBuilder.toString(),
                    rule.packages.size() + (rule.packages.size() == 1 ? " app" : " apps"),
                    true,
                    () -> withInstalledApps((apps, map) -> RamblerAppRuleDialogs.showRuleEditorDialog(
                            this,
                            rule,
                            null,
                            null,
                            apps,
                            map,
                            updated -> {
                                RamblerCustomInstructionRules.upsertRule(this, updated);
                                showToast("Saved \"" + updated.displayName() + "\".");
                                refreshUi();
                            },
                            () -> showConfirmDialog(
                                    "Delete \"" + rule.displayName() + "\"?",
                                    "Apps in this rule will fall back to your Default instruction.",
                                    () -> {
                                        RamblerCustomInstructionRules.deleteRule(this, rule.id);
                                        showToast("Deleted rule.");
                                        refreshUi();
                                    }))));
        }

        addRow(
                "+ Add app rule",
                "Create a named custom instruction and/or behavior overrides for one or more apps.",
                "Add",
                true,
                () -> withInstalledApps((apps, map) -> RamblerAppRuleDialogs.showRuleEditorDialog(
                        this,
                        null,
                        "",
                        "",
                        apps,
                        map,
                        created -> {
                            RamblerCustomInstructionRules.upsertRule(this, created);
                            showToast("Added \"" + created.displayName() + "\".");
                            refreshUi();
                        },
                        null)));

        List<RamblerCustomInstructionRules.LocaleRule> localeRules =
                RamblerCustomInstructionRules.readLocaleRules(this);
        addSectionHeader("Per-language rules (by keyboard locale)");
        for (RamblerCustomInstructionRules.LocaleRule localeRule : localeRules) {
            String preview = localeRule.instruction.length() > 96
                    ? (localeRule.instruction.substring(0, 96) + "…")
                    : localeRule.instruction;
            addRow(
                    localeRule.displayLabel(),
                    preview,
                    localeRule.enabled ? localeRule.localeTag : "Paused",
                    true,
                    () -> RamblerAppRuleDialogs.showLocaleRuleEditorDialog(
                            this,
                            localeRule,
                            updated -> {
                                RamblerCustomInstructionRules.upsertLocaleRule(
                                        this, updated, localeRule.localeTag);
                                showToast("Saved rule for " + updated.displayLabel() + ".");
                                refreshUi();
                            },
                            () -> {
                                RamblerCustomInstructionRules.deleteLocaleRule(
                                        this, localeRule.localeTag);
                                showToast("Deleted rule for " + localeRule.displayLabel() + ".");
                                refreshUi();
                            }));
        }
        addRow(
                "+ Add language rule",
                "Apply a custom instruction whenever Gboard's active keyboard matches a language tag (e.g. bn-bd, en-gb, es, de). Stacks with Default, Bangla script, and per-app rules.",
                "Add",
                true,
                () -> RamblerAppRuleDialogs.showLocaleRuleEditorDialog(
                        this,
                        null,
                        created -> {
                            RamblerCustomInstructionRules.upsertLocaleRule(this, created, null);
                            showToast("Added rule for " + created.displayLabel() + ".");
                            refreshUi();
                        },
                        null));

        addSectionHeader("Exclusions");
        addRow(
                "Disabled apps",
                disabledApps.isEmpty()
                        ? "Never send any custom instructions in chosen apps (overrides Default and all rules)."
                        : RamblerCustomInstructionRules.formatPackageList(disabledApps, labels, 5),
                disabledApps.isEmpty() ? "0 apps" : (disabledApps.size()
                        + (disabledApps.size() == 1 ? " app" : " apps")),
                true,
                () -> withInstalledApps((apps, map) -> RamblerAppRuleDialogs.showAppPickerDialog(
                        this,
                        "Disabled apps",
                        "Custom instructions will never be sent in these apps.",
                        disabledApps,
                        apps,
                        picked -> {
                            RamblerCustomInstructionRules.writeDisabledApps(this, picked);
                            showToast(picked.isEmpty()
                                    ? "Cleared disabled apps."
                                    : "Disabled custom instructions in " + picked.size() + " app(s).");
                            refreshUi();
                        })));
    }

    private void buildVoiceOrbSection() {
        addSectionHeader("Floating Voice Toolbar");
        boolean buttonEnabled =
                RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(this);
        addToggleRow(
                "Show \"Voice Toolbar\" button in quick menu",
                "Adds a single clean \"Voice Toolbar\" button inside Gboard's 4-square grid menu (pin it to the top strip for 1-tap toggle).",
                buttonEnabled,
                checked -> {
                    RamblerEnhancementsSettings.writeFloatingVoiceToolbarEnabled(this, checked);
                    RamblerToolbarAccessPoint.refreshRegisteredControllers(this);
                    if (!checked && RamblerVoiceOrbRuntime.isFloatingModeActive()) {
                        RamblerVoiceOrbRuntime.exitFloatingMode();
                    }
                    refreshUi();
                });

        String currentOrientation =
                RamblerEnhancementsSettings.readFloatingToolbarOrientation(this);
        String orientationLabel = RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL
                .equals(currentOrientation)
                ? "Horizontal"
                : "Vertical";
        addRow(
                "Default orientation",
                "Choose whether the full floating toolbar opens Vertical or Horizontal (you can flip live anytime).",
                orientationLabel,
                true,
                () -> showFloatingOrientationDialog(currentOrientation));

        addToggleRow(
                "Auto-start Rambler+ when opening toolbar",
                "Starts Rambler+ voice dictation automatically right after opening the Floating Voice Toolbar.",
                RamblerEnhancementsSettings.readFloatingToolbarAutoStart(this),
                checked -> {
                    RamblerEnhancementsSettings.writeFloatingToolbarAutoStart(this, checked);
                    refreshUi();
                });

        addRow(
                "Reset saved Toolbar & Orb positions",
                "Restores default on-screen coordinates for both the floating toolbar and the shrunk circular orb.",
                "Reset",
                false,
                () -> {
                    RamblerEnhancementsSettings.resetFloatingToolbarPositions(this);
                    showToast("Floating Toolbar & Orb positions reset.");
                    refreshUi();
                });

        addSectionHeader("How it works");
        addRow(
                "Drag anywhere without resizing apps",
                "Grab the handle or drag from anywhere on the pill or circular orb to move it freely across your screen.",
                null,
                false,
                null);
        addRow(
                "Flip orientation & shrink to Circular Orb",
                "Tap the flip button to switch Vertical ↔ Horizontal in place, or tap shrink to collapse into the compact movable Rambler+ Orb.",
                null,
                false,
                null);
        addRow(
                "GTA 5 hold-wheel for languages & expand",
                "Hold the Circular Orb (or toolbar Language button) for 0.2s and slide to pick any enabled Gboard language, expand back to Toolbar (12 o'clock), or return to Full Keyboard (6 o'clock).",
                null,
                false,
                null);
        addRow(
                "Animated perimeter waveform border",
                "Your active Waveform style and colors animate live around the full pill or circular orb border while dictating, processing, and committing text.",
                null,
                false,
                null);
    }

    private void showFloatingOrientationDialog(String currentOrientation) {
        final String[] values = {
                RamblerEnhancementsSettings.FLOATING_ORIENTATION_VERTICAL,
                RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL
        };
        final String[] items = {
                "Vertical (Recommended)\nSleek compact side pill that stays out of your way.",
                "Horizontal\nCompact top/bottom pill with wide thumb controls."
        };
        int checkedIndex = RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL
                .equals(currentOrientation) ? 1 : 0;
        new AlertDialog.Builder(this)
                .setTitle("Default orientation")
                .setSingleChoiceItems(items, checkedIndex, (dialog, which) -> {
                    if (which >= 0 && which < values.length) {
                        RamblerEnhancementsSettings.writeFloatingToolbarOrientation(
                                this, values[which]);
                        showToast("Default orientation: "
                                + (which == 1 ? "Horizontal" : "Vertical"));
                        refreshUi();
                    }
                    dialog.dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void buildDictationBehaviorSection() {
        addSectionHeader("Dictation behavior");
        if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
            addToggleRow(
                    "Append-only dictation",
                    "Insert new speech purely at the cursor (with clean spacing) instead of rewriting earlier words. Selecting text still edits normally.",
                    RamblerEnhancementsSettings.readAppendOnly(this),
                    checked -> {
                        RamblerEnhancementsSettings.writeAppendOnly(this, checked);
                        refreshUi();
                    });
            addToggleRow(
                    "Cursor-aware editing",
                    "Send text after the cursor too and enable selected-text-only spoken edits.",
                    RamblerEnhancementsSettings.readCursorEditingEnabled(this),
                    checked -> {
                        RamblerEnhancementsSettings.writeCursorEditingEnabled(this, checked);
                        refreshUi();
                    });
            addToggleRow(
                    "Re-select after edit",
                    "Keep edited text highlighted for chained voice edits (off by default so follow-up dictations append cleanly).",
                    RamblerEnhancementsSettings.readReselectAfterEditEnabled(this),
                    checked -> {
                        RamblerEnhancementsSettings.writeReselectAfterEditEnabled(this, checked);
                        refreshUi();
                    });
        }
        if (RamblerDynamicConfig.FEATURE_APP_CONTEXT) {
            addToggleRow(
                    "App context",
                    "Share the active app name, input type, and field hint so Rambler adapts tone and formatting.",
                    RamblerEnhancementsSettings.readAppContextEnabled(this),
                    checked -> {
                        RamblerEnhancementsSettings.writeAppContextEnabled(this, checked);
                        refreshUi();
                    });
        }
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            addToggleRow(
                    "Strip trailing period",
                    "Remove the final period on casual dictations while keeping ellipses (…) and abbreviations (e.g., Dr.). Can also be overridden per app.",
                    RamblerEnhancementsSettings.readStripTrailingPeriod(this),
                    checked -> {
                        RamblerEnhancementsSettings.writeStripTrailingPeriod(this, checked);
                        refreshUi();
                    });

            addSectionHeader("Dictation feedback");
            addToggleRow(
                    "Dictation haptics",
                    "Distinct tactile cues for start, stop, cancel, and error/no-text (honors Silent & Do Not Disturb policies).",
                    RamblerEnhancementsSettings.readDictationHapticsEnabled(this),
                    checked -> {
                        RamblerEnhancementsSettings.writeDictationHapticsEnabled(this, checked);
                        if (checked) {
                            RamblerDictationHaptics.playListeningCue(this, true);
                        }
                        refreshUi();
                    });
            boolean soundsOn = RamblerEnhancementsSettings.readDictationSoundsEnabled(this);
            String soundStyle = RamblerEnhancementsSettings.readDictationSoundsStyle(this);
            String soundVolume = RamblerEnhancementsSettings.readDictationSoundsVolume(this);
            boolean soundHeadphonesOnly =
                    RamblerEnhancementsSettings.readDictationSoundsHeadphonesOnly(this);
            addToggleRow(
                    "Dictation sounds",
                    "Play subtle, procedural Start & Commit cues and suppress Gboard's stock voice beep.",
                    soundsOn,
                    checked -> {
                        RamblerEnhancementsSettings.writeDictationSoundsEnabled(this, checked);
                        if (checked) {
                            boolean audible = RamblerDictationSounds.previewCue(
                                    this, soundStyle, soundVolume, RamblerDictationSounds.Cue.START);
                            if (!audible) {
                                showToast("Phone is on Silent/Vibrate — turn up volume or connect earbuds to hear cues.");
                            }
                        }
                        refreshUi();
                    });
            if (soundsOn) {
                addRow(
                        "Sound style",
                        RamblerDictationSounds.describeStyle(soundStyle),
                        RamblerDictationSounds.displayStyleName(soundStyle),
                        true,
                        () -> showDictationSoundsStyleDialog(soundStyle));
                addRow(
                        "Sound volume",
                        "Relative level scaled by your system UI volume.",
                        RamblerDictationSounds.displayVolumeName(soundVolume),
                        true,
                        () -> showDictationSoundsVolumeDialog(soundVolume));
                addToggleRow(
                        "Headphones & earbuds only",
                        "Play dictation audio cues only when wired, USB, or Bluetooth headphones/earbuds are connected.",
                        soundHeadphonesOnly,
                        checked -> {
                            RamblerEnhancementsSettings.writeDictationSoundsHeadphonesOnly(
                                    this, checked);
                            refreshUi();
                        });
            }
        }

        addSectionHeader("Session & reliability");
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            addToggleRow(
                    "Auto parallel retry (flaky networks)",
                    "Buffer PCM audio locally and silently retry dictation in parallel when Wi-Fi or 5G drops instead of failing.",
                    RamblerEnhancementsSettings.readAutoParallelRetryEnabled(this),
                    checked -> {
                        RamblerEnhancementsSettings.writeAutoParallelRetryEnabled(this, checked);
                        RamblerHiddenFlagOverrideRuntime.setEnabled(
                                this, RamblerFlagRuntime.AUTO_PARALLEL_RETRY_FLAG, checked);
                        RamblerFlagRuntime.refreshLiveFlags();
                        refreshUi();
                    });
            int maxSec = RamblerEnhancementsSettings.readMaxSessionSeconds(this);
            addRow(
                    "Max dictation duration",
                    "Override Rambler's session timeout so long voice dumps aren't cut off early ("
                            + RamblerTextPipeline.formatDurationLabel(maxSec) + ").",
                    RamblerTextPipeline.formatDurationBadge(maxSec),
                    true,
                    () -> RamblerProductivityDialogs.showSessionDurationDialog(
                            this,
                            maxSec,
                            chosen -> {
                                RamblerEnhancementsSettings.writeMaxSessionSeconds(this, chosen);
                                showToast("Max dictation duration: "
                                        + RamblerTextPipeline.formatDurationLabel(chosen));
                                refreshUi();
                            }));
        }
        int autoStopSec = RamblerEnhancementsSettings.readRamblerAutoStopSeconds(this);
        addRow(
                "Rambler auto-stop (silence timeout)",
                autoStopSec <= 0
                        ? "Keep listening until Gboard's session limit (or tap mic to stop)."
                        : ("Stop Rambler automatically after " + autoStopSec + "s of silence while keeping dictated text."),
                autoStopSec <= 0 ? "Off" : (autoStopSec + "s"),
                true,
                () -> RamblerProductivityDialogs.showRamblerAutoStopDialog(
                        this,
                        autoStopSec,
                        chosen -> {
                            RamblerEnhancementsSettings.writeRamblerAutoStopSeconds(this, chosen);
                            showToast(chosen <= 0
                                    ? "Rambler auto-stop: Off"
                                    : ("Rambler auto-stop: " + chosen + "s"));
                            refreshUi();
                        }));

        addSectionHeader("Quick access");
        addToggleRow(
                "Draggable toolbar quick-access button",
                "Adds a draggable \"Rambler\" button in Gboard's 4-dots toolbar menu so you can pin it to the top bar for 1-tap access.",
                RamblerEnhancementsSettings.readToolbarButtonEnabled(this),
                checked -> {
                    RamblerEnhancementsSettings.writeToolbarButtonEnabled(this, checked);
                    RamblerToolbarAccessPoint.refreshRegisteredControllers(this);
                    refreshUi();
                });
        boolean spacebarEnabled =
                RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(this);
        addToggleRow(
                "Long-press spacebar for Rambler",
                "Hold the spacebar stationary to trigger Rambler right under your thumb (sliding on the spacebar still moves the cursor; use the bottom-right keyboard button to switch keyboards).",
                spacebarEnabled,
                checked -> {
                    RamblerEnhancementsSettings.writeSpacebarLongPressRamblerEnabled(this, checked);
                    refreshUi();
                });
        if (spacebarEnabled) {
            String currentMode = RamblerEnhancementsSettings.readSpacebarLongPressMode(this);
            addRow(
                    "Spacebar trigger mode",
                    describeSpacebarMode(currentMode),
                    displaySpacebarMode(currentMode),
                    true,
                    () -> showSpacebarModeDialog(currentMode));
        }

        if (RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS || RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS) {
            addSectionHeader("Rambler UI & live flags");
            for (RamblerHiddenFlagOverrideRuntime.Entry entry :
                    RamblerHiddenFlagOverrideRuntime.voiceEntries()) {
                boolean on = RamblerHiddenFlagOverrideRuntime.isEnabled(
                        this, entry.flagName, entry.defaultEnabled);
                final String flagName = entry.flagName;
                addToggleRow(entry.title, entry.summary, on, checked -> {
                    RamblerHiddenFlagOverrideRuntime.setEnabled(this, flagName, checked);
                    RamblerFlagRuntime.refreshLiveFlags();
                    refreshUi();
                });
            }
        }
    }

    private void buildProductivitySection() {
        ensureInstalledAppsLoadedAsync();
        addSectionHeader("Hands-free voice actions");
        boolean sendOn = RamblerEnhancementsSettings.readVoiceSendEnabled(this);
        String sendTriggers = RamblerEnhancementsSettings.readVoiceSendTriggers(this);
        addToggleRow(
                "Voice send suffix",
                "Say a trigger phrase at the end of a dictation (e.g. \"pls send the link, hit send\") to strip it, insert the message, and tap Send automatically. Only fires in fields with a Send button.",
                sendOn,
                checked -> {
                    RamblerEnhancementsSettings.writeVoiceSendEnabled(this, checked);
                    refreshUi();
                });
        if (sendOn) {
            addRow(
                    "Send trigger phrases",
                    sendTriggers.isEmpty()
                            ? "No triggers configured (comma-separated)."
                            : sendTriggers,
                    "Edit",
                    true,
                    () -> showTextInputDialog(
                            "Voice send triggers",
                            "Comma-separated end phrases (e.g. hit send, send it)",
                            sendTriggers,
                            val -> {
                                RamblerEnhancementsSettings.writeVoiceSendTriggers(this, val);
                                showToast("Saved send triggers.");
                                refreshUi();
                            }));
        }

        boolean searchOn = RamblerEnhancementsSettings.readVoiceSearchEnabled(this);
        String searchTriggers = RamblerEnhancementsSettings.readVoiceSearchTriggers(this);
        addToggleRow(
                "Voice search suffix",
                "Say a trigger phrase at the end of a query (e.g. \"weather in tokyo, hit search\") to submit automatically in Search fields.",
                searchOn,
                checked -> {
                    RamblerEnhancementsSettings.writeVoiceSearchEnabled(this, checked);
                    refreshUi();
                });
        if (searchOn) {
            addRow(
                    "Search trigger phrases",
                    searchTriggers.isEmpty()
                            ? "No triggers configured (comma-separated)."
                            : searchTriggers,
                    "Edit",
                    true,
                    () -> showTextInputDialog(
                            "Voice search triggers",
                            "Comma-separated end phrases (e.g. hit search, search it)",
                            searchTriggers,
                            val -> {
                                RamblerEnhancementsSettings.writeVoiceSearchTriggers(this, val);
                                showToast("Saved search triggers.");
                                refreshUi();
                            }));
        }

        boolean spokenEditOn = RamblerEnhancementsSettings.readSpokenEditCommandsEnabled(this);
        addToggleRow(
                "Spoken edit commands",
                "Applies inline voice editing phrases like \"new line\", \"new paragraph\", \"scratch that\", \"delete last word\", and \"undo\" cleanly inside committed text.",
                spokenEditOn,
                checked -> {
                    RamblerEnhancementsSettings.writeSpokenEditCommandsEnabled(this, checked);
                    refreshUi();
                });
        if (spokenEditOn) {
            addToggleRow(
                    "Bangla spoken edit aliases",
                    "Also recognize Bengali spoken edit phrases (e.g. \"নতুন লাইন\", \"নতুন প্যারা\", \"শেষের শব্দ মুছো\", \"মুছে দাও\").",
                    RamblerEnhancementsSettings.readSpokenEditBanglaAliases(this),
                    checked -> {
                        RamblerEnhancementsSettings.writeSpokenEditBanglaAliases(this, checked);
                        refreshUi();
                    });
        }

        addSectionHeader("Search bars");
        boolean searchStripPeriodOn =
                RamblerEnhancementsSettings.readSearchStripTrailingPeriod(this);
        addToggleRow(
                "Auto-strip period in search bars",
                "Automatically removes a trailing period when dictating into Search bars and browser address bars (preserves abbreviations like \"Dr.\" or \"e.g.\").",
                searchStripPeriodOn,
                checked -> {
                    RamblerEnhancementsSettings.writeSearchStripTrailingPeriod(this, checked);
                    refreshUi();
                });

        boolean autoSearchOn = RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(this);
        java.util.Set<String> autoSearchApps =
                RamblerEnhancementsSettings.readAutoSearchApps(this);
        Runnable openAutoSearchAppPicker = () -> withInstalledApps((apps, map) ->
                RamblerAppRuleDialogs.showAppPickerDialog(
                        this,
                        "Auto-search apps",
                        "Dictation automatically submits Search bars (and browser address bars) only in the apps you select here.",
                        RamblerEnhancementsSettings.readAutoSearchApps(this),
                        apps,
                        picked -> {
                            RamblerEnhancementsSettings.writeAutoSearchApps(this, picked);
                            showToast(picked.isEmpty()
                                    ? "Cleared auto-search apps."
                                    : "Auto-search enabled for " + picked.size() + " app(s).");
                            refreshUi();
                        }));
        addToggleRow(
                "Auto-search on commit",
                "Immediately submits the search right after dictation finishes in your selected apps (no need to tap Search or say \"hit search\"). Only fires in Search bars and browser address bars.",
                autoSearchOn,
                checked -> {
                    RamblerEnhancementsSettings.writeAutoSearchOnCommitEnabled(this, checked);
                    refreshUi();
                    if (checked && RamblerEnhancementsSettings.readAutoSearchApps(this).isEmpty()) {
                        openAutoSearchAppPicker.run();
                    }
                });
        if (autoSearchOn || !autoSearchApps.isEmpty()) {
            String appsSubtitle = autoSearchApps.isEmpty()
                    ? "No apps selected yet — tap to pick apps (e.g. Chrome, YouTube, Play Store, Settings)."
                    : RamblerCustomInstructionRules.formatPackageList(
                            autoSearchApps, packageLabelCache, 4);
            String appsBadge = autoSearchApps.isEmpty()
                    ? "Select apps"
                    : autoSearchApps.size() + (autoSearchApps.size() == 1 ? " app" : " apps");
            addRow(
                    "Apps for auto-search",
                    appsSubtitle,
                    appsBadge,
                    true,
                    openAutoSearchAppPicker);
        }

        addSectionHeader("Spoken voice snippets");
        List<RamblerTextPipeline.SnippetRule> snippets = RamblerTextPipeline.readSnippets(this);
        for (RamblerTextPipeline.SnippetRule snippet : snippets) {
            String preview = snippet.expansion.length() > 80
                    ? snippet.expansion.substring(0, 80) + "…"
                    : snippet.expansion;
            addRow(
                    "\"" + snippet.trigger + "\"",
                    "→ " + preview,
                    snippet.enabled ? "Snippet" : "Paused",
                    true,
                    () -> RamblerProductivityDialogs.showSnippetEditorDialog(
                            this,
                            snippet,
                            updated -> {
                                RamblerTextPipeline.upsertSnippet(this, updated);
                                showToast("Saved snippet.");
                                refreshUi();
                            },
                            () -> {
                                RamblerTextPipeline.deleteSnippet(this, snippet.id);
                                showToast("Deleted snippet.");
                                refreshUi();
                            }));
        }
        addRow(
                "+ Add spoken voice snippet",
                "Expand a spoken dictation phrase deterministically into an exact email, URL, handle, or template.",
                snippets.size() + " saved",
                true,
                () -> RamblerProductivityDialogs.showSnippetEditorDialog(
                        this,
                        null,
                        created -> {
                            RamblerTextPipeline.upsertSnippet(this, created);
                            showToast("Added snippet.");
                            refreshUi();
                        },
                        null));

        addSectionHeader("Find & replace");
        List<RamblerTextPipeline.ReplaceRule> replaceRules =
                RamblerTextPipeline.readReplaceRules(this);
        Map<String, String> labels = packageLabelCache;
        for (RamblerTextPipeline.ReplaceRule rule : replaceRules) {
            StringBuilder meta = new StringBuilder();
            meta.append("→ ").append(rule.replace.isEmpty() ? "(delete)" : rule.replace);
            if (rule.regex) {
                meta.append(" · Regex");
            }
            if (rule.wholeWord && !rule.regex) {
                meta.append(" · Whole word");
            }
            if (rule.caseSensitive) {
                meta.append(" · Case");
            }
            if (!rule.packages.isEmpty()) {
                meta.append(" · ").append(RamblerCustomInstructionRules.formatPackageList(
                        rule.packages, labels, 2));
            }
            addRow(
                    "Replace \"" + rule.find + "\"",
                    meta.toString(),
                    rule.enabled ? "Active" : "Paused",
                    true,
                    () -> withInstalledApps((apps, map) ->
                            RamblerProductivityDialogs.showReplaceRuleEditorDialog(
                                    this,
                                    rule,
                                    apps,
                                    map,
                                    updated -> {
                                        RamblerTextPipeline.upsertReplaceRule(this, updated);
                                        showToast("Saved replace rule.");
                                        refreshUi();
                                    },
                                    () -> {
                                        RamblerTextPipeline.deleteReplaceRule(this, rule.id);
                                        showToast("Deleted replace rule.");
                                        refreshUi();
                                    })));
        }
        addRow(
                "+ Add find & replace rule",
                "Automatically fix recurring misspellings or formatting (plain text or regex, global or per-app).",
                replaceRules.size() + " saved",
                true,
                () -> withInstalledApps((apps, map) ->
                        RamblerProductivityDialogs.showReplaceRuleEditorDialog(
                                this,
                                null,
                                apps,
                                map,
                                created -> {
                                    RamblerTextPipeline.upsertReplaceRule(this, created);
                                    showToast("Added replace rule.");
                                    refreshUi();
                                },
                                null)));
    }

    private void buildDictionaryAndContactsSection() {
        if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) {
            ensureDictWordsLoadedAsync(false);
            addSectionHeader("Voice dictionary (MUSE_STATS)");
            final boolean loaded = dictWordsLoaded;
            final List<String> storedWords = loaded ? cachedDictWords : null;
            int dictCount = storedWords == null ? 0 : storedWords.size();
            if (loaded && dictCount > RamblerMuseStatsBridge.MAX_WORDS / 2) {
                // A big list is not a feature: every entry competes with the words being spoken.
                addRow(
                        dictCount >= RamblerMuseStatsBridge.MAX_WORDS
                                ? "Dictionary is full"
                                : "Dictionary is large",
                        dictCount + " words stored (limit " + RamblerMuseStatsBridge.MAX_WORDS
                                + "). Importing a typing dictionary from another keyboard pushes"
                                + " contact names into Rambler and makes dictation return them"
                                + " instead of what you said. Clear it and add words by hand.",
                        String.valueOf(dictCount),
                        false,
                        null);
            }
            addToggleRow(
                    "Use dictionary words",
                    "Send stored MUSE_STATS biasing words with every Rambler dictation.",
                    RamblerEnhancementsSettings.readUseDictionaryWords(this),
                    checked -> {
                        RamblerEnhancementsSettings.writeUseDictionaryWords(this, checked);
                        refreshUi();
                    });
            boolean autoLearnOn = RamblerEnhancementsSettings.readAutoLearnFixesEnabled(this);
            addToggleRow(
                    "Learn from my fixes",
                    "Off by default. Watches how you correct dictated text and, only after the same"
                            + " correction appears twice, adds the corrected word here so Rambler"
                            + " recognises it next time. Never runs in password, PIN or incognito"
                            + " fields, stops at the dictionary limit, and adds at most "
                            + RamblerLearnedFixesTracker.SESSION_MAX_WORDS
                            + " words per dictation session.",
                    autoLearnOn,
                    checked -> {
                        RamblerEnhancementsSettings.writeAutoLearnFixesEnabled(this, checked);
                        refreshUi();
                    });
            if (autoLearnOn) {
                addToggleRow(
                        "Show a confirmation when a word is learned",
                        "Briefly shows what was learned, for example: Rambler learned: \u2018heard\u2019"
                                + " \u2192 \u2018meant\u2019. The words also appear under Stored words"
                                + " above.",
                        RamblerEnhancementsSettings.readAutoLearnToastEnabled(this),
                        checked -> {
                            RamblerEnhancementsSettings.writeAutoLearnToastEnabled(this, checked);
                            refreshUi();
                        });
            }
            List<RamblerLearnedFixes.FixRecord> allRecords =
                    RamblerLearnedFixes.readRecords(this);
            boolean hasAnyFixes = !allRecords.isEmpty();
            if (autoLearnOn || hasAnyFixes) {
                List<RamblerLearnedFixes.FixRecord> activeFixes =
                        RamblerLearnedFixes.readActiveFixes(this);
                List<RamblerLearnedFixes.FixRecord> allLearned =
                        RamblerLearnedFixes.learned(allRecords);
                List<RamblerLearnedFixes.FixRecord> pendingFixes =
                        RamblerLearnedFixes.tracking(allRecords);
                java.util.Set<String> nonBlockedIds = new java.util.HashSet<String>();
                for (RamblerLearnedFixes.FixRecord r : allLearned) {
                    nonBlockedIds.add(r.id());
                }
                for (RamblerLearnedFixes.FixRecord r : pendingFixes) {
                    nonBlockedIds.add(r.id());
                }
                int blockedCount = 0;
                for (RamblerLearnedFixes.FixRecord r : allRecords) {
                    if (!nonBlockedIds.contains(r.id())) {
                        blockedCount++;
                    }
                }
                StringBuilder summary = new StringBuilder();
                summary.append(activeFixes.size()).append(" active, ")
                        .append(pendingFixes.size()).append(" pending");
                if (blockedCount > 0) {
                    summary.append(", ").append(blockedCount).append(" blocked");
                }
                if (!autoLearnOn) {
                    summary.append(" (Auto-learn paused)");
                }
                summary.append(hasAnyFixes
                        ? ". Tap to inspect, promote, pause, or delete."
                        : ". Clearing the voice dictionary below also clears these.");
                addRow(
                        "Learned fixes",
                        summary.toString(),
                        Integer.toString(allRecords.size()),
                        hasAnyFixes,
                        hasAnyFixes ? this::openLearnedFixesDialog : null);
            }
            boolean hasWords = loaded && storedWords != null && !storedWords.isEmpty();
            String storedSummary = !loaded
                    ? "Loading stored voice dictionary words…"
                    : (formatDictionaryStatus(storedWords)
                            + (hasWords ? "\nTap to search or remove words." : ""));
            String storedBadge = !loaded
                    ? "…"
                    : (storedWords == null ? "Wait" : Integer.toString(storedWords.size()));
            addRow(
                    "Stored words",
                    storedSummary,
                    storedBadge,
                    hasWords,
                    hasWords ? () -> openWordBrowserDialog(storedWords) : null);
            addRow(
                    "+ Add words",
                    "Enter names or jargon separated by commas or new lines.",
                    "Add",
                    true,
                    () -> showTextInputDialog(
                            "Add voice dictionary words",
                            "One word/phrase per line or comma-separated.",
                            "",
                            raw -> {
                                LinkedHashSet<String> words =
                                        RamblerMuseStatsBridge.parseWordList(raw);
                                if (words.isEmpty()) {
                                    showToast("No valid words entered.");
                                    return;
                                }
                                runAsync(() -> {
                                    boolean ok = RamblerMuseStatsBridge.addWords(this, words);
                                    mainHandler.post(() -> {
                                        if (isFinishing() || isDestroyed()) {
                                            return;
                                        }
                                        showToast(ok
                                                ? "Added " + words.size() + " word(s)."
                                                : "Dictionary not ready yet. Dictate once first.");
                                        if (ok) {
                                            invalidateDictWordsCacheAndReload();
                                        }
                                        refreshUi();
                                    });
                                });
                            }));
            addDictionaryActionBar(hasWords);
        }

        if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                || RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
            addSectionHeader("Accuracy & matching");
            addToggleRow(
                    "Strict name & word guard",
                    "Instructs Gemini to bias toward your voice dictionary and contact names only on an exact phonetic match, preventing hallucinated contact names on ordinary words.",
                    RamblerEnhancementsSettings.readStrictBiasingGuardEnabled(this),
                    checked -> {
                        RamblerEnhancementsSettings.writeStrictBiasingGuardEnabled(this, checked);
                        refreshUi();
                    });
            addToggleRow(
                    "Dual-stream phonetic arbitration",
                    "EXPERIMENTAL",
                    "Runs a parallel unbiased recognition stream and grafts dictionary/contact edits only when phonetically confirmed (~2× voice upload bandwidth).",
                    RamblerEnhancementsSettings.readDualStreamArbitrationEnabled(this),
                    checked -> {
                        RamblerEnhancementsSettings.writeDualStreamArbitrationEnabled(
                                this, checked);
                        refreshUi();
                    });
        }

        if (RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
            addSectionHeader("Contact names");
            boolean granted = RamblerContactsRuntime.hasContactsPermission(this);
            int seededCount = RamblerContactsRuntime.readSeededCount(this);
            addRow(
                    "Sync contact names",
                    granted
                            ? "Permission granted · " + seededCount
                            + " synced so far. Tap to add new contacts (up to "
                            + RamblerContactsRuntime.MAX_NAMES + ")."
                            : "Tap to grant Contacts permission and seed up to "
                            + RamblerContactsRuntime.MAX_NAMES + " contact names into Rambler's voice dictionary.",
                    granted ? (seededCount + " synced") : "Grant",
                    true,
                    () -> {
                        if (!RamblerContactsRuntime.hasContactsPermission(this)) {
                            requestPermissions(
                                    new String[]{Manifest.permission.READ_CONTACTS},
                                    REQ_CONTACTS_PERMISSION);
                            return;
                        }
                        syncContactsNow();
                    });
            if (seededCount > 0) {
                addRow(
                        "Reset sync history",
                        "Clears the local record of already-seeded contacts so removed contacts can be synced again.",
                        "Reset",
                        true,
                        () -> showConfirmDialog(
                                "Reset contact sync history?",
                                "Existing words in the dictionary stay, and removed contacts will be eligible to sync again.",
                                () -> {
                                    RamblerContactsRuntime.resetSeededMemory(this);
                                    showToast("Contact sync history cleared.");
                                    refreshUi();
                                }));
            }
        }
    }

    private void addDictionaryActionBar(boolean hasWords) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);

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
        }), actionChipParams(0, dp(8)));

        bar.addView(makeActionChip("Export (.txt)", hasWords, pal, () -> {
            List<String> words = cachedDictWords;
            if (!dictWordsLoaded || words == null) {
                showToast("Dictionary not ready yet. Dictate once first.");
                return;
            }
            if (words.isEmpty()) {
                showToast("Voice dictionary is empty.");
                return;
            }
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
        }), actionChipParams(0, dp(8)));

        bar.addView(makeActionChip("Clear all", hasWords, pal, () -> showConfirmDialog(
                "Clear all voice dictionary words?",
                "This removes all words from Rambler's MUSE_STATS list.",
                () -> runAsync(() -> {
                    // Also drop the learner's records so a cleared word cannot come back.
                    RamblerLearnedFixes.clearAll(this);
                    boolean ok = RamblerMuseStatsBridge.clearAllWords(this);
                    mainHandler.post(() -> {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        showToast(ok
                                ? "Cleared Rambler voice dictionary."
                                : "Dictionary not ready yet.");
                        if (ok) {
                            invalidateDictWordsCacheAndReload();
                        }
                        refreshUi();
                    });
                }))), actionChipParams(0, 0));

        LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barParams.bottomMargin = dp(9);
        contentContainer.addView(bar, barParams);
    }

    private TextView makeActionChip(
            String label, boolean enabled, RamblerWaveformDialogs.Palette pal, Runnable onClick) {
        TextView btn = new TextView(this);
        btn.setText(label);
        btn.setGravity(Gravity.CENTER);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(enabled ? pal.accent : pal.secondary);
        btn.setPadding(dp(10), dp(12), dp(10), dp(12));
        btn.setBackground(RamblerWaveformDialogs.tileBackground(this, false));
        btn.setAlpha(enabled ? 1.0f : 0.5f);
        btn.setEnabled(enabled);
        btn.setClickable(enabled);
        btn.setFocusable(enabled);
        if (enabled && onClick != null) {
            btn.setOnClickListener(v -> onClick.run());
        }
        return btn;
    }

    private LinearLayout.LayoutParams actionChipParams(int leftMargin, int rightMargin) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        params.leftMargin = leftMargin;
        params.rightMargin = rightMargin;
        return params;
    }

    private void openLearnedFixesDialog() {
        List<RamblerLearnedFixes.FixRecord> allRecords = RamblerLearnedFixes.readRecords(this);
        if (allRecords.isEmpty()) {
            showToast("No learned or pending fixes recorded yet.");
            return;
        }
        java.util.Set<String> disabledIds = RamblerLearnedFixes.readDisabledIds(this);
        List<RamblerLearnedFixes.FixRecord> learned = RamblerLearnedFixes.learned(allRecords);
        java.util.Set<String> learnedIds = new java.util.HashSet<String>();
        for (RamblerLearnedFixes.FixRecord f : learned) {
            learnedIds.add(f.id());
        }
        List<RamblerLearnedFixes.FixRecord> pending = RamblerLearnedFixes.tracking(allRecords);
        java.util.Set<String> seenIds = new java.util.HashSet<String>();
        List<RamblerLearnedFixes.FixRecord> items =
                new ArrayList<RamblerLearnedFixes.FixRecord>(allRecords.size());
        for (RamblerLearnedFixes.FixRecord f : learned) {
            if (seenIds.add(f.id())) {
                items.add(f);
            }
        }
        for (RamblerLearnedFixes.FixRecord p : pending) {
            if (seenIds.add(p.id())) {
                items.add(p);
            }
        }
        // Always include Blocked entries (contradicted or ambiguous) so users can inspect/promote/delete them.
        for (RamblerLearnedFixes.FixRecord r : allRecords) {
            if (seenIds.add(r.id())) {
                items.add(r);
            }
        }
        String[] labels = new String[items.size()];
        for (int i = 0; i < items.size(); i++) {
            RamblerLearnedFixes.FixRecord r = items.get(i);
            String state;
            if (learnedIds.contains(r.id())) {
                state = disabledIds.contains(r.id()) ? "Paused" : "Learned";
            } else if (r.contradictions > 0 || r.count >= RamblerLearnedFixes.MINIMUM_COUNT) {
                state = "Blocked";
            } else {
                state = "Pending";
            }
            labels[i] = r.heard + " \u2192 " + r.meant + "  [" + state + ", \u00d7" + r.count + "]";
        }
        new AlertDialog.Builder(this)
                .setTitle("Learned fixes (" + items.size() + ")")
                .setItems(labels, (d, which) -> {
                    RamblerLearnedFixes.FixRecord chosen = items.get(which);
                    boolean isLearned = learnedIds.contains(chosen.id());
                    boolean isDisabled = disabledIds.contains(chosen.id());
                    AlertDialog.Builder act = new AlertDialog.Builder(this)
                            .setTitle(chosen.heard + " \u2192 " + chosen.meant)
                            .setMessage("Seen " + chosen.count + " time(s)"
                                    + (chosen.contradictions > 0
                                    ? " (" + chosen.contradictions + " contradicting edit(s))"
                                    : ""))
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
                            RamblerLearnedFixes.promoteRecordNow(
                                    this, chosen.id(), System.currentTimeMillis());
                            final String targetWord = chosen.meant;
                            final Context appCtx =
                                    getApplicationContext() != null ? getApplicationContext() : this;
                            runAsync(() -> {
                                boolean seeded = RamblerMuseStatsBridge.addWords(
                                        appCtx, Collections.singletonList(targetWord));
                                mainHandler.post(() -> {
                                    if (isFinishing() || isDestroyed()) {
                                        return;
                                    }
                                    if (seeded) {
                                        invalidateDictWordsCacheAndReload();
                                    }
                                    showToast(seeded
                                            ? "Promoted & added \"" + targetWord + "\" to voice dictionary."
                                            : "Promoted fix (dictate once to seed into voice dictionary).");
                                    refreshUi();
                                });
                            });
                        });
                    }
                    act.show();
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void openWordBrowserDialog(List<String> storedWords) {
        RamblerProductivityDialogs.showWordBrowserDialog(
                this,
                storedWords,
                (word, onRemoved) -> runAsync(() -> {
                    boolean ok = RamblerMuseStatsBridge.removeWord(this, word);
                    mainHandler.post(() -> {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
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
        boolean statsOn = RamblerEnhancementsSettings.readStatsEnabled(this);
        boolean historyOn = RamblerEnhancementsSettings.readHistoryEnabled(this);
        int savedCount = RamblerTextPipeline.readHistory(this).size();

        LinearLayout statsCard = RamblerStatsCardView.buildCard(
                this, false, null, this::refreshUi);
        LinearLayout.LayoutParams statsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statsParams.bottomMargin = dp(10);
        contentContainer.addView(statsCard, statsParams);

        addToggleRow(
                "Track local dictation stats",
                "Counts words, sessions, WPM, cloud latency, and time saved privately on device (no dictated text stored).",
                statsOn,
                checked -> {
                    RamblerEnhancementsSettings.writeStatsEnabled(this, checked);
                    refreshUi();
                });

        addSectionHeader("Recent dictations");

        addToggleRow(
                "Keep local dictation history",
                "Privately stores your last " + RamblerTextPipeline.MAX_HISTORY_ENTRIES
                        + " Rambler dictations on device (excluded from JSON backups).",
                historyOn,
                checked -> {
                    RamblerEnhancementsSettings.writeHistoryEnabled(this, checked);
                    refreshUi();
                });

        addRow(
                "View dictation history",
                savedCount == 0
                        ? "No dictations saved yet. Tap to open history."
                        : "Tap to browse, search, copy, or delete your saved local dictations.",
                savedCount == 0 ? "Empty" : (savedCount + " saved"),
                true,
                () -> openSection(SECTION_HISTORY_LIST));
    }

    private void buildHistoryListSection() {
        ensureInstalledAppsLoadedAsync();
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        List<RamblerTextPipeline.HistoryEntry> entries =
                new ArrayList<RamblerTextPipeline.HistoryEntry>(
                        RamblerTextPipeline.readHistory(this));

        // Search bar + Clear all button
        LinearLayout searchRow = new LinearLayout(this);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        searchRow.setPadding(dp(14), dp(6), dp(14), dp(6));
        searchRow.setBackground(RamblerWaveformDialogs.tileBackground(this, false));

        EditText searchInput = new EditText(this);
        searchInput.setHint("Search " + entries.size() + " dictations or apps…");
        searchInput.setText(historySearchQuery);
        searchInput.setSelection(searchInput.getText().length());
        searchInput.setSingleLine(true);
        searchInput.setBackground(null);
        searchInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        searchInput.setTextColor(pal.primary);
        searchInput.setHintTextColor(pal.secondary);
        searchInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        searchRow.addView(searchInput, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView clearAllBtn = new TextView(this);
        clearAllBtn.setText("Clear all");
        clearAllBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        clearAllBtn.setTypeface(Typeface.DEFAULT_BOLD);
        clearAllBtn.setTextColor(entries.isEmpty() ? pal.secondary : pal.accent);
        clearAllBtn.setAlpha(entries.isEmpty() ? 0.5f : 1.0f);
        clearAllBtn.setPadding(dp(10), dp(6), dp(2), dp(6));
        clearAllBtn.setClickable(!entries.isEmpty());
        clearAllBtn.setFocusable(!entries.isEmpty());
        searchRow.addView(clearAllBtn);

        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchParams.topMargin = dp(4);
        searchParams.bottomMargin = dp(10);
        contentContainer.addView(searchRow, searchParams);

        LinearLayout listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        contentContainer.addView(listBox, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        SimpleDateFormat fmt = new SimpleDateFormat("MMM d, HH:mm", Locale.getDefault());

        Runnable[] rebuildList = new Runnable[1];
        rebuildList[0] = () -> {
            Map<String, String> labels = packageLabelCache;
            String query = historySearchQuery == null
                    ? ""
                    : historySearchQuery.trim().toLowerCase(Locale.ROOT);
            listBox.removeAllViews();
            int shown = 0;
            for (RamblerTextPipeline.HistoryEntry entry : entries) {
                String appName = (labels != null && !entry.packageName.isEmpty()
                        && labels.containsKey(entry.packageName))
                        ? labels.get(entry.packageName)
                        : (entry.packageName.isEmpty() ? "Unknown app" : entry.packageName);
                if (!query.isEmpty()
                        && !entry.text.toLowerCase(Locale.ROOT).contains(query)
                        && !appName.toLowerCase(Locale.ROOT).contains(query)
                        && !entry.packageName.toLowerCase(Locale.ROOT).contains(query)) {
                    continue;
                }
                shown++;
                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(dp(14), dp(11), dp(14), dp(11));
                card.setBackground(RamblerWaveformDialogs.tileBackground(this, false));
                card.setClickable(true);
                card.setFocusable(true);
                card.setOnClickListener(v -> {
                    RamblerProductivityDialogs.copyToClipboard(this, entry.text);
                    showToast("Copied to clipboard.");
                });
                card.setOnLongClickListener(v -> {
                    RamblerFixAndLearnDialog.show(
                            this,
                            entry,
                            appName,
                            RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY,
                            null);
                    return true;
                });

                LinearLayout metaRow = new LinearLayout(this);
                metaRow.setOrientation(LinearLayout.HORIZONTAL);
                metaRow.setGravity(Gravity.CENTER_VERTICAL);

                TextView meta = new TextView(this);
                String ts = entry.timestampMs > 0 ? fmt.format(new Date(entry.timestampMs)) : "";
                meta.setText(ts.isEmpty() ? appName : (appName + " · " + ts));
                meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                meta.setTypeface(Typeface.DEFAULT_BOLD);
                meta.setTextColor(pal.accent);
                metaRow.addView(meta, new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

                TextView fixBtn = new TextView(this);
                fixBtn.setText("Fix & learn");
                fixBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                fixBtn.setTypeface(Typeface.DEFAULT_BOLD);
                fixBtn.setTextColor(pal.accent);
                fixBtn.setPadding(dp(8), dp(2), dp(8), dp(2));
                fixBtn.setOnClickListener(v -> RamblerFixAndLearnDialog.show(
                        this,
                        entry,
                        appName,
                        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY,
                        null));
                metaRow.addView(fixBtn);

                TextView delBtn = new TextView(this);
                delBtn.setText("Delete");
                delBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                delBtn.setTypeface(Typeface.DEFAULT_BOLD);
                delBtn.setTextColor(pal.secondary);
                delBtn.setPadding(dp(8), dp(2), dp(2), dp(2));
                delBtn.setOnClickListener(v -> {
                    RamblerTextPipeline.deleteHistoryEntry(this, entry.id);
                    entries.remove(entry);
                    searchInput.setHint("Search " + entries.size() + " dictations or apps…");
                    clearAllBtn.setTextColor(entries.isEmpty() ? pal.secondary : pal.accent);
                    clearAllBtn.setAlpha(entries.isEmpty() ? 0.5f : 1.0f);
                    clearAllBtn.setClickable(!entries.isEmpty());
                    rebuildList[0].run();
                });
                metaRow.addView(delBtn);
                card.addView(metaRow);

                TextView body = new TextView(this);
                body.setText(entry.text);
                body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                body.setTextColor(pal.primary);
                LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                bodyParams.topMargin = dp(4);
                card.addView(body, bodyParams);

                LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cardParams.bottomMargin = dp(8);
                listBox.addView(card, cardParams);
            }
            if (shown == 0) {
                TextView empty = new TextView(this);
                empty.setText(entries.isEmpty()
                        ? "No dictations saved yet. Tap any future dictation here to copy it."
                        : "No matching dictations.");
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                empty.setTextColor(pal.secondary);
                empty.setPadding(dp(4), dp(14), dp(4), dp(14));
                listBox.addView(empty);
            }
        };

        clearAllBtn.setOnClickListener(v -> {
            if (entries.isEmpty()) {
                return;
            }
            showConfirmDialog(
                    "Clear dictation history?",
                    "Delete all " + entries.size() + " saved local dictations?",
                    () -> {
                        RamblerTextPipeline.clearHistory(this);
                        entries.clear();
                        refreshUi();
                    });
        });

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                historySearchQuery = s == null ? "" : s.toString();
                rebuildList[0].run();
            }
        });
        historyListRefreshCallback = rebuildList[0];
        rebuildList[0].run();
    }

    private void buildPersonalizedStripSection() {
        addSectionHeader("Saved Strip Entries Manager");

        List<RamblerAtMentionStore.Entry> entries = RamblerAtMentionStore.readEntries(this);
        int totalCount = entries.size();
        int pinnedCount = 0;
        int snippetCount = 0;
        int hashtagCount = 0;
        int mentionCount = 0;
        int mailNumCount = 0;
        for (RamblerAtMentionStore.Entry e : entries) {
            if (e == null || e.token == null || e.token.isEmpty()) {
                continue;
            }
            if (e.pinned) {
                pinnedCount++;
            }
            if (e.isSlashSnippet()) {
                snippetCount++;
            }
            if (e.token.startsWith("#")) {
                hashtagCount++;
            } else if (e.token.startsWith("@")) {
                mentionCount++;
            } else if (!e.token.startsWith("/")) {
                mailNumCount++;
            }
        }

        StringBuilder statsSummary = new StringBuilder();
        statsSummary.append(totalCount).append(" saved · ")
                .append(pinnedCount).append(" pinned · ")
                .append(snippetCount).append(" /snippets\n")
                .append(mentionCount).append(" @mentions · ")
                .append(hashtagCount).append(" #hashtags · ")
                .append(mailNumCount).append(" emails/numbers");
        if (totalCount > 0) {
            statsSummary.append("\nRecent: ");
            int shown = 0;
            int limit = Math.min(totalCount, PREVIEW_WORD_LIMIT);
            for (int i = 0; i < totalCount && shown < limit; i++) {
                RamblerAtMentionStore.Entry e = entries.get(i);
                if (e == null || e.token == null || e.token.isEmpty()) {
                    continue;
                }
                if (shown > 0) {
                    statsSummary.append(", ");
                }
                statsSummary.append(e.pinned ? ("★" + e.token) : e.token);
                shown++;
            }
            if (totalCount > limit) {
                statsSummary.append(" (+").append(totalCount - limit).append(" more)");
            }
        }

        addRow(
                "Saved strip entries",
                statsSummary.toString(),
                totalCount + " saved",
                false,
                null);

        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        TextView ctaButton = new TextView(this);
        ctaButton.setText("Open full Strip Manager (search, pin, /snippets, bulk delete)");
        ctaButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        ctaButton.setTypeface(Typeface.DEFAULT_BOLD);
        ctaButton.setTextColor(pal.accent);
        ctaButton.setGravity(Gravity.CENTER);
        ctaButton.setPadding(dp(16), dp(14), dp(16), dp(14));
        ctaButton.setBackground(RamblerWaveformDialogs.tileBackground(this, true));
        ctaButton.setClickable(true);
        ctaButton.setFocusable(true);
        ctaButton.setOnClickListener(v -> {
            dismissStripManagerDialog();
            activeStripManagerDialog = RamblerStripManagerDialog.show(
                    this, this::refreshUi, () -> activeStripManagerDialog = null);
        });
        LinearLayout.LayoutParams ctaParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ctaParams.bottomMargin = dp(10);
        contentContainer.addView(ctaButton, ctaParams);

        TextView noteView = new TextView(this);
        noteView.setText(
                "Master switches & quick-add live in Patches → Keyboard → Personalized Strip (@, /, #, Emails)");
        noteView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        noteView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        noteParams.topMargin = dp(2);
        contentContainer.addView(noteView, noteParams);
    }

    private void ensureDictWordsLoadedAsync(boolean forceRefresh) {
        if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) {
            return;
        }
        if (loadingDictWords) {
            if (forceRefresh) {
                dictWordsReloadPending = true;
            }
            return;
        }
        if (dictWordsLoaded && !forceRefresh) {
            return;
        }
        loadingDictWords = true;
        dictWordsReloadPending = false;
        final Context appCtx = getApplicationContext() != null ? getApplicationContext() : this;
        runAsync(() -> {
            List<String> loaded = null;
            try {
                List<String> raw = RamblerMuseStatsBridge.readWords(appCtx);
                loaded = raw == null
                        ? null
                        : Collections.unmodifiableList(new ArrayList<String>(raw));
            } catch (Throwable ignored) {
                loaded = null;
            }
            cachedDictWords = loaded;
            dictWordsLoaded = true;
            loadingDictWords = false;
            boolean needsAnotherPass = dictWordsReloadPending;
            dictWordsReloadPending = false;
            mainHandler.post(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (needsAnotherPass) {
                    ensureDictWordsLoadedAsync(true);
                    return;
                }
                if (activeSection == null || SECTION_DICTIONARY.equals(activeSection)) {
                    refreshUi();
                }
            });
        });
    }

    private void invalidateDictWordsCacheAndReload() {
        dictWordsLoaded = false;
        ensureDictWordsLoadedAsync(true);
    }

    private interface InstalledAppsCallback {
        void onReady(
                List<RamblerCustomInstructionRules.AppEntry> apps,
                Map<String, String> labels);
    }

    private void ensureInstalledAppsLoadedAsync() {
        if (installedAppsCache != null || loadingInstalledApps) {
            return;
        }
        loadingInstalledApps = true;
        runAsync(() -> {
            List<RamblerCustomInstructionRules.AppEntry> apps =
                    RamblerCustomInstructionRules.loadInstalledLauncherApps(this);
            Map<String, String> labels = new java.util.HashMap<String, String>();
            for (RamblerCustomInstructionRules.AppEntry entry : apps) {
                labels.put(entry.packageName, entry.label);
            }
            installedAppsCache = apps;
            packageLabelCache = labels;
            loadingInstalledApps = false;
            mainHandler.post(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (SECTION_HISTORY_LIST.equals(activeSection) && historyListRefreshCallback != null) {
                    // Refresh only the list rows so searchInput keeps focus and typed text.
                    historyListRefreshCallback.run();
                } else {
                    refreshUi();
                }
            });
        });
    }

    private void withInstalledApps(InstalledAppsCallback callback) {
        List<RamblerCustomInstructionRules.AppEntry> cached = installedAppsCache;
        Map<String, String> cachedLabels = packageLabelCache;
        if (cached != null && cachedLabels != null) {
            callback.onReady(cached, cachedLabels);
            return;
        }
        showToast("Loading installed apps…");
        runAsync(() -> {
            List<RamblerCustomInstructionRules.AppEntry> apps =
                    RamblerCustomInstructionRules.loadInstalledLauncherApps(this);
            Map<String, String> labels = new java.util.HashMap<String, String>();
            for (RamblerCustomInstructionRules.AppEntry entry : apps) {
                labels.put(entry.packageName, entry.label);
            }
            installedAppsCache = apps;
            packageLabelCache = labels;
            loadingInstalledApps = false;
            mainHandler.post(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    callback.onReady(apps, labels);
                }
            });
        });
    }

    private void syncContactsNow() {
        RamblerContactsRuntime.syncNowAsync(this, result -> mainHandler.post(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            switch (result.getStatus()) {
                case ADDED:
                    showToast("Synced " + result.getAddedCount() + " contact names.");
                    invalidateDictWordsCacheAndReload();
                    break;
                case UP_TO_DATE:
                    showToast("Contact names are already up to date.");
                    break;
                case NO_PERMISSION:
                    showToast("Contacts permission not granted.");
                    break;
                case STORE_NOT_READY:
                    showToast("Rambler dictionary isn't ready yet. Dictate once and try again.");
                    break;
                case BUSY:
                    showToast("Contact sync is already running.");
                    break;
                default:
                    showToast("Contact sync failed.");
                    break;
            }
            refreshUi();
        }));
    }

    private void openColorDialog(
            String title,
            String currentColor,
            String currentSelection,
            String customColor,
            RamblerWaveformSettings.SettingsSnapshot snapshot,
            boolean isProcessingSlot) {
        String[] summaries = {
                "Adaptive Hex palette",
                "System accent",
                COLOR_VALUES[2], COLOR_VALUES[3], COLOR_VALUES[4], COLOR_VALUES[5],
                COLOR_VALUES[6], COLOR_VALUES[7], COLOR_VALUES[8], COLOR_VALUES[9],
                customColor == null ? "" : customColor
        };
        String[] labels = isProcessingSlot ? PROCESSING_COLOR_LABELS : LISTENING_COLOR_LABELS;
        RamblerWaveformDialogs.showPaletteDialog(
                this,
                title,
                labels,
                summaries,
                COLOR_VALUES,
                currentSelection,
                snapshot,
                isProcessingSlot,
                () -> openCustomColorDialog(
                        title, currentColor, customColor, snapshot, isProcessingSlot),
                selected -> {
                    if (isProcessingSlot) {
                        RamblerWaveformSettings.writeProcessingColor(this, selected);
                    } else {
                        RamblerWaveformSettings.writeListeningColor(this, selected);
                    }
                    refreshUi();
                });
    }

    private void openCustomColorDialog(
            String title,
            String currentColor,
            String customColor,
            RamblerWaveformSettings.SettingsSnapshot snapshot,
            boolean isProcessingSlot) {
        String fallback = isProcessingSlot
                ? RamblerWaveformSettings.DEFAULT_CUSTOM_PROCESSING_HEX
                : RamblerWaveformSettings.DEFAULT_CUSTOM_LISTENING_HEX;
        String initial = customColor != null
                ? customColor
                : (RamblerWaveformSettings.tryNormalizeColorHex(currentColor) != null
                        ? currentColor
                        : fallback);
        RamblerWaveformDialogs.showColorPickerDialog(
                this,
                title,
                initial,
                snapshot,
                isProcessingSlot,
                selectedHex -> {
                    if (isProcessingSlot) {
                        RamblerWaveformSettings.writeProcessingCustomColor(this, selectedHex);
                    } else {
                        RamblerWaveformSettings.writeListeningCustomColor(this, selectedHex);
                    }
                    refreshUi();
                });
    }

    private void addSectionHeader(String title) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        TextView header = new TextView(this);
        header.setText(title);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setTextColor(pal.accent);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = contentContainer.getChildCount() == 0 ? dp(2) : dp(16);
        params.bottomMargin = dp(8);
        contentContainer.addView(header, params);
    }

    private void addRow(
            String title,
            String summary,
            String badgeValue,
            boolean clickable,
            Runnable onClick) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(13), dp(16), dp(13));
        card.setBackground(RamblerWaveformDialogs.tileBackground(this, false));
        card.setEnabled(clickable || onClick == null);
        card.setClickable(clickable && onClick != null);
        card.setFocusable(clickable && onClick != null);
        card.setAlpha((clickable || onClick == null) ? 1.0f : 0.55f);
        if (clickable && onClick != null) {
            card.setOnClickListener(v -> onClick.run());
        }

        LinearLayout topLine = new LinearLayout(this);
        topLine.setOrientation(LinearLayout.HORIZONTAL);
        topLine.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(pal.primary);
        topLine.addView(titleView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        if (badgeValue != null && !badgeValue.isEmpty()) {
            TextView valueView = new TextView(this);
            valueView.setText(badgeValue);
            valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            valueView.setTypeface(Typeface.DEFAULT_BOLD);
            valueView.setTextColor((clickable || onClick == null) ? pal.accent : pal.secondary);
            LinearLayout.LayoutParams valueParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            valueParams.leftMargin = dp(10);
            topLine.addView(valueView, valueParams);
        }
        card.addView(topLine);

        TextView summaryView = new TextView(this);
        summaryView.setText(summary);
        summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        summaryView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams sumParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sumParams.topMargin = dp(4);
        card.addView(summaryView, sumParams);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = dp(9);
        contentContainer.addView(card, cardParams);
    }

    private interface BooleanConsumer {
        void accept(boolean value);
    }

    private interface StringChoiceConsumer {
        void onSelect(String value);
    }

    private void addToggleRow(
            String title,
            String summary,
            boolean initialChecked,
            BooleanConsumer onToggle) {
        addToggleRow(title, null, summary, initialChecked, onToggle);
    }

    private void addToggleRow(
            String title,
            String tagBadge,
            String summary,
            boolean initialChecked,
            BooleanConsumer onToggle) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(13), dp(16), dp(13));
        card.setBackground(RamblerWaveformDialogs.tileBackground(this, false));
        card.setClickable(true);
        card.setFocusable(true);

        LinearLayout topLine = new LinearLayout(this);
        topLine.setOrientation(LinearLayout.HORIZONTAL);
        topLine.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout titleWrap = new LinearLayout(this);
        titleWrap.setOrientation(LinearLayout.HORIZONTAL);
        titleWrap.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(pal.primary);
        titleWrap.addView(titleView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (tagBadge != null && !tagBadge.isEmpty()) {
            TextView pill = new TextView(this);
            pill.setText(tagBadge);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            pill.setTextColor(pal.accent);
            pill.setPadding(dp(7), dp(2), dp(7), dp(2));
            GradientDrawable pillBg = new GradientDrawable();
            pillBg.setShape(GradientDrawable.RECTANGLE);
            pillBg.setCornerRadius(dp(99));
            pillBg.setColor(Color.argb(
                    38, Color.red(pal.accent), Color.green(pal.accent), Color.blue(pal.accent)));
            pillBg.setStroke(
                    Math.max(1, dp(1)),
                    Color.argb(110, Color.red(pal.accent), Color.green(pal.accent), Color.blue(pal.accent)));
            pill.setBackground(pillBg);
            LinearLayout.LayoutParams pillParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pillParams.leftMargin = dp(8);
            titleWrap.addView(pill, pillParams);
        }

        topLine.addView(titleWrap, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        Switch toggle = new Switch(this);
        toggle.setChecked(initialChecked);
        toggle.setOnCheckedChangeListener((ignored, checked) -> onToggle.accept(checked));
        topLine.addView(toggle);
        card.addView(topLine);

        card.setOnClickListener(v -> toggle.setChecked(!toggle.isChecked()));

        TextView summaryView = new TextView(this);
        summaryView.setText(summary);
        summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        summaryView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams sumParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sumParams.topMargin = dp(4);
        card.addView(summaryView, sumParams);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = dp(9);
        contentContainer.addView(card, cardParams);
    }

    private void showTextInputDialog(
            String title,
            String hint,
            String initialValue,
            RamblerWaveformDialogs.SelectionConsumer onSave) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(20), dp(12), dp(20), dp(4));

        EditText input = new EditText(this);
        input.setHint(hint);
        input.setText(initialValue == null ? "" : initialValue);
        input.setSelection(input.getText().length());
        input.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setMinLines(3);
        input.setMaxLines(8);
        container.addView(input, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(container)
                .setPositiveButton("Save", (ignored, which) ->
                        onSave.accept(input.getText() == null ? "" : input.getText().toString()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showSingleLineInputDialog(
            String title,
            String hint,
            String initialValue,
            boolean isSecret,
            RamblerWaveformDialogs.SelectionConsumer onSave) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(20), dp(12), dp(20), dp(4));

        EditText input = new EditText(this);
        input.setHint(hint);
        input.setText(initialValue == null ? "" : initialValue);
        input.setSelection(input.getText().length());
        input.setSingleLine(true);
        if (isSecret) {
            input.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_VARIATION_PASSWORD
                    | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            input.setImeOptions(input.getImeOptions()
                    | android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        } else {
            input.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_VARIATION_URI
                    | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        }
        container.addView(input, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(container)
                .setPositiveButton("Save", (ignored, which) ->
                        onSave.accept(input.getText() == null ? "" : input.getText().toString()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAutoPunctuationModeDialog(String currentMode) {
        final String[] values = {
                RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_SMART,
                RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_DARI_ONLY,
                RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_OFF
        };
        final String[] items = {
                "Smart (Recommended)\nAdds Bengali dari (।) for statements and question marks (?) for Bengali/English questions.",
                "Dari only (।)\nOnly adds trailing Bengali dari (।) without adding question or exclamation marks.",
                "Off\nLeaves sentence endings untouched."
        };
        int checkedIndex = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(currentMode)) {
                checkedIndex = i;
                break;
            }
        }
        new AlertDialog.Builder(this)
                .setTitle("Auto-punctuation style")
                .setSingleChoiceItems(items, checkedIndex, (dialog, which) -> {
                    if (which >= 0 && which < values.length) {
                        String chosen = values[which];
                        RamblerEnhancementsSettings.writeAutoPunctuationMode(this, chosen);
                        if (RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_OFF.equals(chosen)) {
                            RamblerEnhancementsSettings.writeAutoPunctuationEnabled(this, false);
                        } else {
                            RamblerEnhancementsSettings.writeAutoPunctuationEnabled(this, true);
                        }
                        showToast("Auto-punctuation: " + displayAutoPunctuationMode(chosen));
                        refreshUi();
                    }
                    dialog.dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private static String displayAutoPunctuationMode(String mode) {
        if (RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_DARI_ONLY.equals(mode)) {
            return "Dari only (।)";
        }
        if (RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_OFF.equals(mode)) {
            return "Off";
        }
        return "Smart";
    }

    private static String describeAutoPunctuationMode(String mode) {
        if (RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_DARI_ONLY.equals(mode)) {
            return "Adds Bengali dari (।) at sentence endings without auto question marks.";
        }
        if (RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_OFF.equals(mode)) {
            return "Auto-punctuation is turned off.";
        }
        return "Smart punctuation: adds Bengali dari (।) for statements and (?) for questions.";
    }

    private void showStyledChoiceDialog(
            String title,
            String subtitle,
            String[] values,
            String[] titles,
            String[] descriptions,
            String currentValue,
            boolean dismissOnSelect,
            String positiveButtonLabel,
            Runnable onDismiss,
            StringChoiceConsumer onSelect) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        String[] selected = {currentValue};

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(6), dp(18), dp(4));

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView subView = new TextView(this);
            subView.setText(subtitle);
            subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            subView.setTextColor(pal.secondary);
            LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            subParams.bottomMargin = dp(12);
            root.addView(subView, subParams);
        }

        LinearLayout[] cards = new LinearLayout[values.length];
        TextView[] titleViews = new TextView[values.length];
        TextView[] checkViews = new TextView[values.length];
        AlertDialog[] dialogRef = {null};

        for (int index = 0; index < values.length; index++) {
            final int rowIndex = index;
            final String optionValue = values[index];
            boolean isSelected = optionValue.equals(selected[0]);

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(14), dp(11), dp(14), dp(11));
            card.setClickable(true);
            card.setFocusable(true);
            card.setSelected(isSelected);
            card.setBackground(RamblerWaveformDialogs.tileBackground(this, isSelected));

            LinearLayout textCol = new LinearLayout(this);
            textCol.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams textColParams = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            textColParams.rightMargin = dp(12);

            TextView titleView = new TextView(this);
            titleView.setText(titles[index]);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
            titleView.setTypeface(Typeface.DEFAULT_BOLD);
            titleView.setTextColor(isSelected ? pal.accent : pal.primary);
            textCol.addView(titleView);

            TextView descView = new TextView(this);
            descView.setText(descriptions[index]);
            descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            descView.setTextColor(pal.secondary);
            descView.setLineSpacing(0f, 1.15f);
            LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            descParams.topMargin = dp(2);
            textCol.addView(descView, descParams);

            TextView checkBadge = new TextView(this);
            checkBadge.setGravity(Gravity.CENTER);
            checkBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            checkBadge.setTypeface(Typeface.DEFAULT_BOLD);
            styleChoiceCheckBadge(checkBadge, pal, isSelected);
            LinearLayout.LayoutParams checkParams = new LinearLayout.LayoutParams(dp(22), dp(22));

            card.addView(textCol, textColParams);
            card.addView(checkBadge, checkParams);

            cards[index] = card;
            titleViews[index] = titleView;
            checkViews[index] = checkBadge;

            card.setOnClickListener(ignored -> {
                selected[0] = optionValue;
                for (int i = 0; i < cards.length; i++) {
                    boolean active = i == rowIndex;
                    cards[i].setSelected(active);
                    cards[i].setBackground(RamblerWaveformDialogs.tileBackground(this, active));
                    titleViews[i].setTextColor(active ? pal.accent : pal.primary);
                    styleChoiceCheckBadge(checkViews[i], pal, active);
                }
                onSelect.onSelect(optionValue);
                if (dismissOnSelect && dialogRef[0] != null) {
                    dialogRef[0].dismiss();
                }
            });

            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cardParams.bottomMargin = index == values.length - 1 ? dp(2) : dp(8);
            root.addView(card, cardParams);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        scroll.addView(root);

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(scroll);
        if (positiveButtonLabel != null) {
            builder.setPositiveButton(positiveButtonLabel, null);
        } else {
            builder.setNegativeButton("Cancel", null);
        }
        AlertDialog dialog = builder.create();
        dialogRef[0] = dialog;
        if (onDismiss != null) {
            dialog.setOnDismissListener(ignored -> onDismiss.run());
        }
        dialog.show();
    }

    private void styleChoiceCheckBadge(
            TextView badge, RamblerWaveformDialogs.Palette pal, boolean selected) {
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        if (selected) {
            circle.setColor(pal.accent);
            badge.setText("\u2713");
            badge.setTextColor(pal.background);
        } else {
            circle.setColor(Color.TRANSPARENT);
            circle.setStroke(dp(1), pal.stroke);
            badge.setText("");
        }
        badge.setBackground(circle);
    }

    private void showDictationSoundsStyleDialog(String currentStyle) {
        final String[] values = {
                RamblerEnhancementsSettings.SOUND_STYLE_SOFT,
                RamblerEnhancementsSettings.SOUND_STYLE_CLICK,
                RamblerEnhancementsSettings.SOUND_STYLE_WOOD,
                RamblerEnhancementsSettings.SOUND_STYLE_THOCK,
                RamblerEnhancementsSettings.SOUND_STYLE_CLASSIC
        };
        final String[] titles = new String[values.length];
        final String[] descriptions = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            titles[i] = RamblerDictationSounds.displayStyleName(values[i]);
            descriptions[i] = RamblerDictationSounds.describeStyle(values[i]);
        }
        showStyledChoiceDialog(
                "Dictation sound style",
                "Tap any style to audition Start \u2192 Commit.",
                values,
                titles,
                descriptions,
                currentStyle,
                false,
                "Done",
                RamblerDictationSounds::cancelAudition,
                chosen -> {
                    RamblerEnhancementsSettings.writeDictationSoundsStyle(this, chosen);
                    String volume = RamblerEnhancementsSettings.readDictationSoundsVolume(this);
                    boolean audible = RamblerDictationSounds.auditionStyle(this, chosen, volume);
                    if (!audible) {
                        showToast("Phone is on Silent/Vibrate — turn up volume or connect earbuds to audition.");
                    }
                    refreshUi();
                });
    }

    private void showDictationSoundsVolumeDialog(String currentVolume) {
        final String[] values = {
                RamblerEnhancementsSettings.SOUND_VOLUME_SUBTLE,
                RamblerEnhancementsSettings.SOUND_VOLUME_MEDIUM,
                RamblerEnhancementsSettings.SOUND_VOLUME_LOUD
        };
        final String[] titles = {
                "Subtle (Recommended)",
                "Medium",
                "Loud"
        };
        final String[] descriptions = {
                "Gentle background feedback for quiet rooms and earbuds.",
                "Clear everyday volume for walking or desk use.",
                "Full cue level for noisy environments."
        };
        showStyledChoiceDialog(
                "Dictation sound volume",
                "Tap a level to preview against your system UI volume.",
                values,
                titles,
                descriptions,
                currentVolume,
                false,
                "Done",
                RamblerDictationSounds::cancelAudition,
                chosen -> {
                    RamblerEnhancementsSettings.writeDictationSoundsVolume(this, chosen);
                    String style = RamblerEnhancementsSettings.readDictationSoundsStyle(this);
                    boolean audible = RamblerDictationSounds.previewCue(
                            this, style, chosen, RamblerDictationSounds.Cue.START);
                    if (!audible) {
                        showToast("Phone is on Silent/Vibrate — turn up volume or connect earbuds to audition.");
                    }
                    refreshUi();
                });
    }

    private void showSpacebarModeDialog(String currentMode) {
        final String[] values = {
                RamblerEnhancementsSettings.SPACEBAR_MODE_HYBRID,
                RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD,
                RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE
        };
        final String[] titles = {
                "Smart hybrid (Recommended)",
                "Hold to talk (Push-to-Talk)",
                "Toggle (Hands-free)"
        };
        final String[] descriptions = {
                "Quick release stays hands-free; keep holding while speaking and release to transcribe.",
                "Hold the spacebar while speaking; lifting your thumb immediately stops & transcribes.",
                "Hold to start, lift your thumb and talk freely; stop via auto-stop, mic, or another long-press."
        };
        showStyledChoiceDialog(
                "Spacebar trigger mode",
                "Choose how holding the spacebar controls Rambler.",
                values,
                titles,
                descriptions,
                currentMode,
                true,
                null,
                null,
                chosen -> {
                    RamblerEnhancementsSettings.writeSpacebarLongPressMode(this, chosen);
                    showToast("Spacebar mode: " + displaySpacebarMode(chosen));
                    refreshUi();
                });
    }

    private static String displaySpacebarMode(String mode) {
        if (RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD.equals(mode)) {
            return "Hold to talk";
        }
        if (RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE.equals(mode)) {
            return "Toggle";
        }
        return "Smart hybrid";
    }

    private static String describeSpacebarMode(String mode) {
        if (RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD.equals(mode)) {
            return "Push-to-Talk: keep holding the spacebar while speaking; releasing immediately stops & transcribes.";
        }
        if (RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE.equals(mode)) {
            return "Hands-free toggle: hold spacebar to start, lift your thumb and talk freely; stop via auto-stop, mic, or another long-press.";
        }
        return "Smart hybrid: quick release stays hands-free; keep holding while speaking (>0.6s) and release to stop & transcribe.";
    }

    private void showConfirmDialog(String title, String message, Runnable onConfirm) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Confirm", (ignored, which) -> onConfirm.run())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String formatDictionaryStatus(List<String> words) {
        if (words == null) {
            return "Store not ready yet — dictate once with Rambler to initialize MUSE_STATS.";
        }
        if (words.isEmpty()) {
            return "0 words stored.";
        }
        StringBuilder preview = new StringBuilder();
        int shown = Math.min(words.size(), PREVIEW_WORD_LIMIT);
        for (int i = 0; i < shown; i++) {
            if (i > 0) {
                preview.append(", ");
            }
            preview.append(words.get(i));
        }
        if (words.size() > shown) {
            preview.append(" (+" + (words.size() - shown) + " more)");
        }
        return words.size() + " word(s): " + preview;
    }

    private static String joinMiddleDot(List<String> parts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                sb.append(" · ");
            }
            sb.append(parts.get(i));
        }
        return sb.toString();
    }

    static BoundedReadResult readBoundedUtf8(InputStream in, int maxBytes) {
        if (in == null) {
            return new BoundedReadResult("", false, true);
        }
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int total = 0;
            int read;
            while ((read = in.read(buffer)) != -1) {
                total += read;
                if (total > maxBytes) {
                    return new BoundedReadResult("", true, false);
                }
                out.write(buffer, 0, read);
            }
            return new BoundedReadResult(
                    new String(out.toByteArray(), StandardCharsets.UTF_8), false, false);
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
            if (out == null) {
                return false;
            }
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
        mainHandler.post(() -> {
            if (!isFinishing() && !isDestroyed()) {
                showToast(message);
            }
        });
    }

    private void showToast(String message) {
        try {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
            // Safe no-op in headless tests.
        }
    }

    private static String displayListening(String value) {
        for (int i = 0; i < LISTENING_VALUES.length; i++) {
            if (LISTENING_VALUES[i].equals(value)) {
                return LISTENING_LABELS[i];
            }
        }
        return LISTENING_LABELS[0];
    }

    private static String displayProcessing(String value) {
        for (int i = 0; i < PROCESSING_VALUES.length; i++) {
            if (PROCESSING_VALUES[i].equals(value)) {
                return PROCESSING_LABELS[i];
            }
        }
        return PROCESSING_LABELS[0];
    }

    private static String displayColor(String value, boolean isProcessingSlot) {
        String[] labels = isProcessingSlot ? PROCESSING_COLOR_LABELS : LISTENING_COLOR_LABELS;
        if (RamblerWaveformSettings.isHexDefault(value)) {
            return labels[0];
        }
        if (RamblerWaveformSettings.isThemeAuto(value)) {
            return labels[1];
        }
        for (int i = 2; i < COLOR_VALUES.length - 1; i++) {
            if (COLOR_VALUES[i].equals(value)) {
                return labels[i];
            }
        }
        return value;
    }

    private static String displayTuning(RamblerWaveformSettings.SettingsSnapshot snapshot) {
        if (snapshot == null || snapshot.isDefaultTuning()) {
            return "Default";
        }
        if (snapshot.isIosHaloGlow()
                && Math.abs(snapshot.getDotSpacingDp()
                        - RamblerWaveformSettings.DEFAULT_DOT_SPACING_DP) < 0.02f
                && Math.abs(snapshot.getGlowIntensity()
                        - RamblerWaveformSettings.DEFAULT_GLOW_INTENSITY) < 0.02f
                && Math.abs(snapshot.getVoiceResponse()
                        - RamblerWaveformSettings.DEFAULT_VOICE_RESPONSE) < 0.02f) {
            return "iOS halo";
        }
        return "Custom";
    }

    private int dp(int value) {
        return RamblerWaveformDialogs.dp(this, value);
    }
}
