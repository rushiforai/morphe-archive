package dev.abotmaker.ramblerenhancements;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.os.*;
import android.util.Log;
import android.view.*;
import android.widget.*;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLayoutPair;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings;

import java.io.*;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.*;

import org.json.*;

/** Unified standalone DayNight settings activity launched from Gboard Settings. */
public final class RamblerEnhancementsActivity extends Activity {
    private static final int REQ_IMPORT_WORDS = 4101, REQ_EXPORT_WORDS = 4102, REQ_CONTACTS_PERMISSION = 4103,
            REQ_IMPORT_HEXWORDS = 4104, REQ_EXPORT_HEXWORDS = 4105, REQ_MIC_PERMISSION = 4201, PREVIEW_WORD_LIMIT = 8;
    private static final String TAG = "RamblerEnhancements", EXPORT_FILE_NAME = "rambler-voice-dictionary.txt",
            SAF_FILE_TOO_LARGE_MSG = "File is too large (maximum supported size is 5 MB).",
            STATE_ACTIVE_SECTION = "state_active_section", STATE_BACK_STACK = "state_back_stack",
            STATE_PENDING_EXPORT_KIND = "state_pending_export_kind", STATE_FINISH_ON_STRIP_DISMISS = "state_finish_on_strip_dismiss",
            STATE_SCROLL_Y = "state_scroll_y", STATE_HUB_SEARCH_QUERY = "state_hub_search_query";
    static final int MAX_SAF_READ_BYTES = 5 * 1024 * 1024;
    static final String SECTION_HUB = "", EXPORT_KIND_WORDS = "words",
            GITHUB_ISSUES_URL = "https://github.com/muhib-karim/Rambler-Bangla/issues",
            TAG_HUB_SEARCH_INPUT = "rambler_hub_search_input", TAG_HUB_SEARCH_CLEAR = "rambler_hub_search_clear",
            TAG_HUB_SEARCH_RESULTS = "rambler_hub_search_results", TAG_HUB_BODY = "rambler_hub_body";

    public static final String EXTRA_SECTION = "section", EXTRA_OPEN_MANAGER = "open_manager",
            EXTRA_REQUEST_MIC_PERMISSION = "dev.abotmaker.ramblerenhancements.REQUEST_MIC_PERMISSION",
            EXTRA_AUTO_PROMPT_DOWNLOAD = "dev.abotmaker.ramblerenhancements.AUTO_PROMPT_DOWNLOAD",
            EXTRA_OFFLINE_SELFTEST_WAV = "dev.abotmaker.ramblerenhancements.OFFLINE_SELFTEST_WAV",
            EXTRA_OFFLINE_SELFTEST_ENGINE = "dev.abotmaker.ramblerenhancements.OFFLINE_SELFTEST_ENGINE",
            EXTRA_OFFLINE_SELFTEST_LANG = "dev.abotmaker.ramblerenhancements.OFFLINE_SELFTEST_LANG",
            EXTRA_OFFLINE_SELFTEST_TRANSLATE_SRC = "dev.abotmaker.ramblerenhancements.OFFLINE_SELFTEST_TRANSLATE_SRC",
            EXTRA_OFFLINE_SELFTEST_TRANSLATE_DST = "dev.abotmaker.ramblerenhancements.OFFLINE_SELFTEST_TRANSLATE_DST",
            EXTRA_OFFLINE_SELFTEST_OUT = "dev.abotmaker.ramblerenhancements.OFFLINE_SELFTEST_OUT",
            EXTRA_SELFTEST_LLM_PACK = "dev.abotmaker.ramblerenhancements.SELFTEST_LLM_PACK",
            EXTRA_SELFTEST_LLM_MODE = "dev.abotmaker.ramblerenhancements.SELFTEST_LLM_MODE",
            EXTRA_SELFTEST_LLM_TEXT = "dev.abotmaker.ramblerenhancements.SELFTEST_LLM_TEXT",
            EXTRA_SELFTEST_LLM_CONTEXT = "dev.abotmaker.ramblerenhancements.SELFTEST_LLM_CONTEXT",
            EXTRA_SELFTEST_CHECK_CONTEXT_SERVICES = "dev.abotmaker.ramblerenhancements.SELFTEST_CHECK_CONTEXT_SERVICES",
            SECTION_BANGLA = "bangla", SECTION_BANGLA_AI = "bangla_ai", SECTION_AI_ENGINE = "ai_engine", SECTION_PLAYGROUND = "playground",
            SECTION_WAVEFORM = "waveform", SECTION_VOICE_ORB = "voice_orb", SECTION_OFFLINE_VOICE = "offline_voice",
            SECTION_VOICE_TRANSLATE = "voice_translate", SECTION_VOICE_ROUTING = "voice_routing",
            SECTION_CUSTOM_INSTRUCTIONS = "custom_instructions", SECTION_BEHAVIOR = "behavior", SECTION_PRODUCTIVITY = "productivity",
            SECTION_DICTIONARY = "dictionary", SECTION_CONTACTS = "contacts", SECTION_HISTORY = "history",
            SECTION_HISTORY_LIST = "history_list", SECTION_PERSONALIZED_STRIP = "personalized_strip", SECTION_UPDATES = "updates";

    private static RamblerUiFactory.ChoiceOption opt(String v, String b, String rs, String t, String d) { return RamblerUiFactory.opt(v, b, rs, t, d); }

    private static final RamblerUiFactory.ChoiceOption[] OPT_STANDARD_DELIVERY = {
            opt(RamblerEnhancementsSettings.STANDARD_DELIVERY_LIVE, "Live dictation", "Stream words as you speak (stock Standard behavior; mixed Bangla+English auto-cleaned).", "Live dictation (Default)", "Stream words as you speak; finalized Bangla & mixed Bangla+English phrases are cleaned automatically."),
            opt(RamblerEnhancementsSettings.STANDARD_DELIVERY_ON_STOP, "Insert on stop", "Dictate freely, then insert the full polished text once dictation stops.", "Insert on stop (Buffered)", "Hold speech in memory while dictating, then insert the full polished transcript atomically when you stop.")
    };
    private static final RamblerUiFactory.ChoiceOption[] OPT_AUTO_PUNCT = {
            opt(RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_SMART, "Smart", "Smart punctuation: adds Bengali dari (।) for statements and (?) for questions.", "Smart (Recommended)\nAdds Bengali dari (।) for statements and question marks (?) for Bengali/English questions.", null),
            opt(RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_DARI_ONLY, "Dari only (।)", "Adds Bengali dari (।) at sentence endings without auto question marks.", "Dari only (।)\nOnly adds trailing Bengali dari (।) without adding question or exclamation marks.", null),
            opt(RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_OFF, "Off", "Auto-punctuation is turned off.", "Off\nLeaves sentence endings untouched.", null)
    };
    private static final RamblerUiFactory.ChoiceOption[] OPT_SPACEBAR_MODE = {
            opt(RamblerEnhancementsSettings.SPACEBAR_MODE_HYBRID, "Smart hybrid", "Smart hybrid: quick release stays hands-free; keep holding while speaking (>0.6s) and release to stop & transcribe.", "Smart hybrid (Recommended)", "Quick release stays hands-free; keep holding while speaking and release to transcribe."),
            opt(RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD, "Hold to talk", "Push-to-Talk: keep holding the spacebar while speaking; releasing immediately stops & transcribes.", "Hold to talk (Push-to-Talk)", "Hold the spacebar while speaking; lifting your thumb immediately stops & transcribes."),
            opt(RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE, "Toggle", "Hands-free toggle: hold spacebar to start, lift your thumb and talk freely; stop via auto-stop, mic, or another long-press.", "Toggle (Hands-free)", "Hold to start, lift your thumb and talk freely; stop via auto-stop, mic, or another long-press.")
    };
    private static final RamblerUiFactory.ChoiceOption[] OPT_SPACEBAR_SWIPE = {
            opt(RamblerEnhancementsSettings.SPACEBAR_SWIPE_DIR_RIGHT_NEXT, "Right → Next", "Swipe right on Spacebar for next language; swipe left for previous (Ridmik style).", "Right = Next · Left = Previous (Ridmik default)", "Swipe right across the Spacebar to advance to the next language; swipe left to go back."),
            opt(RamblerEnhancementsSettings.SPACEBAR_SWIPE_DIR_LEFT_NEXT, "Left → Next", "Swipe left on Spacebar for next language; swipe right for previous.", "Left = Next · Right = Previous", "Swipe left across the Spacebar to advance to the next language; swipe right to go back.")
    };
    private static final RamblerUiFactory.ChoiceOption[] OPT_SPACEBAR_SWIPE_STYLE = {
            opt(RamblerEnhancementsSettings.SPACEBAR_SWIPE_STYLE_QUICK, "Quick short swipe", "A short flick across the Spacebar switches language immediately (pre-v44.4.0 behavior).", "Quick short swipe (Default)", "A short horizontal flick switches to the next language immediately."),
            opt(RamblerEnhancementsSettings.SPACEBAR_SWIPE_STYLE_RIDMIK, "Ridmik (80%)", "Swipe 80% of the Spacebar width and lift your finger to switch language (Ridmik style).", "Ridmik — 80% width, switch on release", "Slide across 80% of the Spacebar and lift your finger to switch language.")
    };
    private static final RamblerUiFactory.ChoiceOption[] OPT_BT_MODE = {
            opt(RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_PHONE_MIC, "Phone mic (0ms)", "Uses the phone's built-in mic while wearing Bluetooth earbuds for 0ms startup lag and uninterrupted stereo audio.", "Instant phone mic (0ms delay · Recommended)", "Uses the phone's built-in mic while wearing Bluetooth earbuds — zero 2–4s SCO lag, no cut-off first words, stereo music stays crisp (wired/USB headsets still used automatically)."),
            opt(RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST, "Earbuds fast", "Uses Bluetooth earbuds mic with 800ms fast timeout & keep-warm SCO so follow-up dictations start instantly.", "Fast earbuds mic (Keep SCO warm)", "Speaks into your Bluetooth earbuds mic with a tighter 800ms timeout and keeps SCO warm between sentences so back-to-back dictations start instantly."),
            opt(RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_STOCK, "Stock", "Uses Gboard's stock Bluetooth audio behavior without overrides.", "Stock Gboard default", "Leaves Gboard's default Bluetooth audio routing untouched.")
    };
    private static final RamblerUiFactory.ChoiceOption[] OPT_BT_WARM = {
            opt("15", "15s", null, "15 seconds", "Quick battery-friendly warm window; stereo audio returns after 15s idle."),
            opt("30", "30s", null, "30 seconds (Recommended)", "Balanced warm window for multi-sentence dictation; releases immediately when keyboard closes."),
            opt("60", "60s", null, "60 seconds", "Great for long voice-chat replies with pauses between thoughts."),
            opt("120", "120s", null, "120 seconds", "Extended hands-free warm window while typing continuously.")
    };
    private static final RamblerUiFactory.ChoiceOption[] OPT_SOUND_VOLUME = {
            opt(RamblerEnhancementsSettings.SOUND_VOLUME_SUBTLE, "Subtle", null, "Subtle (Recommended)", "Gentle background feedback for quiet rooms and earbuds."),
            opt(RamblerEnhancementsSettings.SOUND_VOLUME_MEDIUM, "Medium", null, "Medium", "Clear everyday volume for walking or desk use."),
            opt(RamblerEnhancementsSettings.SOUND_VOLUME_LOUD, "Loud", null, "Loud", "Full cue level for noisy environments.")
    };
    private static final Map<String, String> SECTION_TITLES = Map.ofEntries(
            Map.entry(SECTION_BANGLA, "Rambler Bangla (engine & modes)"), Map.entry(SECTION_BANGLA_AI, "On-Device Bangla AI"),
            Map.entry(SECTION_VOICE_ROUTING, "Per-language voice mode"),
            Map.entry(SECTION_OFFLINE_VOICE, "Offline Voice Studio"), Map.entry(SECTION_VOICE_TRANSLATE, "Auto Translation"), Map.entry(SECTION_AI_ENGINE, "Optional Cloud AI (API Key)"),
            Map.entry(SECTION_PLAYGROUND, "Live Dictation Playground"), Map.entry(SECTION_WAVEFORM, "Voice animations"),
            Map.entry(SECTION_VOICE_ORB, "Floating Voice Toolbar"), Map.entry(SECTION_CUSTOM_INSTRUCTIONS, "Instructions & app rules"),
            Map.entry(SECTION_BEHAVIOR, "Dictation & reliability"), Map.entry(SECTION_PRODUCTIVITY, "Voice actions, snippets & replace"),
            Map.entry(SECTION_DICTIONARY, "Voice dictionary & contacts"), Map.entry(SECTION_HISTORY, "Dictation stats & history"),
            Map.entry(SECTION_HISTORY_LIST, "Dictation history"), Map.entry(SECTION_PERSONALIZED_STRIP, "Personalized strip (@, /, #, emails)"),
            Map.entry(SECTION_UPDATES, "App updates"));

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final RamblerPlaygroundSection.State playgroundState = new RamblerPlaygroundSection.State();
    private ScrollView rootScrollView;
    private LinearLayout contentContainer;
    HexDotScopeSimulation.Stage previewStage = HexDotScopeSimulation.Stage.RECORDING;
    int orbPreviewStage = RamblerBorderWaveformRenderer.STAGE_LISTENING;
    private int pendingRestoreScrollY;
    private String pendingExportKind, activeSection, hubSearchQuery = "", historySearchQuery = "";
    private final SectionNavigator navigator = new SectionNavigator();
    private Object backInvokedCallback;
    private Runnable historyListRefreshCallback;
    private volatile List<RamblerCustomInstructionRules.AppEntry> installedAppsCache;
    private volatile Map<String, String> packageLabelCache;
    private volatile boolean loadingInstalledApps, loadingDictWords, dictWordsLoaded, dictWordsReloadPending, checkingForUpdates;
    private boolean refreshUiAfterInstalledAppsLoad, autoUpdateCheckedThisSession, pendingAutoOpenStripManager, finishOnStripManagerDismiss, isActivityResumed;
    private final List<PendingInstalledAppsRequest> pendingInstalledAppsRequests = new ArrayList<>();
    private final Set<AlertDialog> trackedDialogs = new LinkedHashSet<>();
    private volatile List<String> cachedDictWords;
    private AlertDialog activeUpdateProgressDialog, activeStripManagerDialog;
    private TextView activeUpdateStatusView;

    private static final Object UPDATE_STATE_LOCK = new Object(), INSTALL_RECEIVER_LOCK = new Object();
    private static volatile RamblerAutoUpdater.ReleaseInfo availableUpdateInfo;
    private static volatile File lastVerifiedApkFile;
    private static volatile String lastVerifiedApkName, activeUpdateTag, activeUpdateStatusText, activeUpdateError, pendingFallbackMessage;
    private static volatile Intent pendingInstallConfirmIntent;
    private static volatile Handler appMainHandler;
    private static volatile boolean activeUpdateStaging, pendingInstallReady;
    private static volatile AtomicBoolean activeCancelFlag;
    private static volatile int activeUpdateGeneration;
    private static volatile BroadcastReceiver appInstallResultReceiver;
    private static volatile WeakReference<RamblerEnhancementsActivity> activeActivityRef = new WeakReference<>(null);

    static final class SectionNavigator {
        private String currentSection; private final ArrayDeque<String> backStack = new ArrayDeque<>();
        void setRoot(String s) { backStack.clear(); currentSection = normalizeSection(s); }
        String current() { return currentSection; }
        boolean canGoBack() { return !backStack.isEmpty(); }
        ArrayList<String> snapshotBackStack() { return new ArrayList<>(backStack); }
        boolean navigateTo(String s) { String t = normalizeSection(s); if (Objects.equals(t, currentSection)) return false; backStack.push(currentSection == null ? SECTION_HUB : currentSection); currentSection = t; return true; }
        boolean navigateBack() { if (backStack.isEmpty()) return false; String p = backStack.pop(); currentSection = (p == null || p.isEmpty()) ? null : normalizeSection(p); return true; }
        void restore(String c, List<String> stack) { backStack.clear(); currentSection = normalizeSection(c); if (stack != null) for (String t : stack) backStack.addLast(t == null ? SECTION_HUB : t); }
    }
    static final class BoundedReadResult { final String content; final boolean tooLarge, readError; BoundedReadResult(String c, boolean tl, boolean re) { content = c; tooLarge = tl; readError = re; } }
    static final class SettingsSearchEntry { final String title, summary, section, keywords; SettingsSearchEntry(String t, String s, String sec, String kw) { title = t; summary = s; section = sec; keywords = kw; } }
    private static SettingsSearchEntry se(String t, String s, String sec, String kw) { return new SettingsSearchEntry(t, s, sec, kw); }

    private static final SettingsSearchEntry[] SETTINGS_SEARCH_INDEX = {
            se("Bangla script correction (3-keyboard modes)", "বাংলা 100% Unicode, Mixed abc→বাংলা & English (US) phonetic dictation modes.", SECTION_BANGLA, "bangla bengali phonetic mixed english script modes keyboard engine"),
            se("On-Device Bangla AI", "Offline rewrite, summarize, smart replies, context suggestions & private local writing-style learning.", SECTION_BANGLA_AI, "bangla ai rewrite summarize smart reply context style learning writing profile"),
            se("Offline Voice Studio", "Beta (may have errors) \u00B7 On-device speech models (TinyASR, Parakeet, Whisper) & voice settings.", SECTION_OFFLINE_VOICE, "offline voice beta on-device tinyasr zipformer parakeet whisper hex humming shobdo"),
            se("Auto Translation", "Translate voice dictation across Rambler+, Standard & Offline (Google Translate or optional NMT packs).", SECTION_VOICE_TRANSLATE, "auto translation voice translate google translate nmt bangla english language pair"),
            se("Bengali numerals (০-৯) on Bangla keyboard", "Convert spoken numbers and percentages to Bengali digits on the native বাংলা keyboard.", SECTION_BANGLA, "digits numerals numbers bangla ascii zero nine percent"),
            se("Spoken Bangla ITN (numbers, currency & dates)", "Normalize spoken Bengali number phrases, taka amounts, percentages, and dates.", SECTION_BANGLA, "itn inverse text normalization numbers taka currency dates percentage"),
            se("Auto-punctuation (smart dari & questions)", "Restore Bengali dari (।) or question marks (?) when dictated sentences finish.", SECTION_BANGLA, "punctuation autopunct auto-punctuation dari question mark smart"),
            se("Also mix Bangla on English (US) keyboard", "Optional layout pairing to allow Bangla conversion on the English (US) keyboard.", SECTION_BANGLA, "mix english us layout pair banglish keyboard"),
            se("Per-language voice mode (opt-in)", "Choose Standard, Rambler+ or Offline for বাংলা, abc → বাংলা (BN • EN) and English (US).", SECTION_VOICE_ROUTING, "per language keyboard voice typing routing override engine mixed phonetic bnen opt in"),
            se("Pure Bangla on abc → বাংলা", "Dictate in Bengali script without switching the BN • EN keyboard.", SECTION_BANGLA, "force pure bangla phonetic bnen mixed banglish bengali only"),
            se("Optional Cloud AI (API Key)", "Plug in your own Gemini or OpenAI/Whisper API key for BYOK cleanup or Direct ASR.", SECTION_AI_ENGINE, "cloud ai gemini openai whisper api key byok direct asr cleanup"),
            se("Live Dictation Playground", "Test Pure Bangla, Mixed abc→বাংলা & English live with stage trace and 1-tap Fix & Learn.", SECTION_PLAYGROUND, "playground test live trace debug fix learn simulator"),
            se("Voice animations", "56 live styles: Full-Area Matrix, Plasma, 3D Spheres, AI Themes & Classic visualizers.", SECTION_WAVEFORM, "voice animations waveform hex dot scope android wave liquid ribbon spectrum bars aurora filament particle perplexity sonar liquid claude spark gemini starlight aurora siri apple intelligence liquid glass matrix plasma sphere comet orbit prism shimmer color glow full bar halo listening processing"),
            se("Floating Voice Toolbar & Orb", "Movable pill, circular orb, radial wheel, settings destination, dim slider, button reorder, full-bar glow & live voice commands.", SECTION_VOICE_ORB, "floating voice toolbar orb radial wheel horizontal vertical shrink drag reorder arrange settings button destination gboard enhancements language add languages dim level slider opacity full bar glow waveform border backspace chip enter auto hide quick actions undo live voice commands seamless"),
            se("Instructions, per-app & language rules", "Default custom instructions, per-app rules, per-language locale rules, and disabled apps.", SECTION_CUSTOM_INSTRUCTIONS, "custom instructions prompt rules per app language locale tone formatting disabled"),
            se("Append-only dictation & Cursor-aware editing", "Insert speech at the cursor, selected-text spoken edits, and post-edit reselection.", SECTION_BEHAVIOR, "append only cursor aware editing reselect spacing"),
            se("Standard mode delivery (Live vs Insert on stop)", "Choose live streaming dictation or buffered insert-on-stop in Standard Mode.", SECTION_BEHAVIOR, "standard mode live dictation buffered insert on stop mixed"),
            se("App context & Strip trailing period", "Share active app context or remove trailing periods on casual dictations.", SECTION_BEHAVIOR, "app context strip trailing period punctuation casual"),
            se("Dictation haptics & sounds", "Tactile haptics and optional Start/Commit audio cues with stock beep suppression.", SECTION_BEHAVIOR, "haptics vibration sounds audio cue tone click tick soft wood thock classic headphones"),
            se("Session reliability, auto-stop & retry", "Auto parallel retry on flaky networks, max dictation duration, and silence auto-stop.", SECTION_BEHAVIOR, "auto stop silence timeout max duration parallel retry flaky network reliability"),
            se("Long-press spacebar for Rambler & Toolbar button", "Hold spacebar to start Rambler, Ridmik-style Spacebar swipe to switch language, or pin toolbar button.", SECTION_BEHAVIOR, "spacebar long press trigger toolbar quick access button ridmik swipe switch change language bangla english layout"),
            se("Bluetooth earbuds low-latency audio", "Eliminate 2–4s Bluetooth earbuds voice-typing delay with Instant Phone Mic or Keep-Warm SCO mode.", SECTION_BEHAVIOR, "bluetooth earbuds headset airpods galaxy buds delay lag latency sco phone mic keep warm audio"),
            se("Rambler UI & live flags", "Toggle live Rambler feature flags and UI extras.", SECTION_BEHAVIOR, "flags hidden overrides ui extras live"),
            se("Hands-free voice actions (Send & Search)", "Voice Send, Voice Search, and Auto-search on commit per app.", SECTION_PRODUCTIVITY, "voice actions send search auto search commit hands free"),
            se("Spoken snippets & auto-replace rules", "Expand spoken trigger phrases into snippets or apply automatic find-and-replace rules.", SECTION_PRODUCTIVITY, "snippets replace rules macros shortcuts spoken text"),
            se("Voice dictionary, accuracy guard & contacts", "Personal MUSE_STATS voice dictionary, strict name & word guard, dual-stream arbitration, learned fixes, and contacts.", SECTION_DICTIONARY, "dictionary vocabulary words contacts sync learned fixes strict name word guard biasing phoneme hallucination dual stream arbitration experimental"),
            se("Dictation stats & history", "On-device WPM, latency, time-saved metrics, and searchable recent dictation history.", SECTION_HISTORY, "history stats wpm latency time saved recent dictations"),
            se("Personalized strip (@, /, #, emails)", "Quick-insert @mentions, /snippets, #hashtags, and emails from the suggestion strip.", SECTION_PERSONALIZED_STRIP, "personalized strip mention email slash hashtag shortcuts suggestion"),
            se("App updates & Help (GitHub)", "Check SHA-256-verified updates or report an issue / request a feature on GitHub.", SECTION_UPDATES, "updates release download version github auto check ota help feedback bug issue")
    };

    static boolean isSectionAvailable(String section) {
        String norm = normalizeSection(section);
        if (norm == null) return true;
        return switch (norm) {
            case SECTION_BANGLA, SECTION_VOICE_ROUTING -> RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT || RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC;
            case SECTION_BANGLA_AI, SECTION_OFFLINE_VOICE, SECTION_VOICE_TRANSLATE, SECTION_AI_ENGINE, SECTION_PLAYGROUND, SECTION_UPDATES -> true;
            case SECTION_WAVEFORM -> RamblerDynamicConfig.FEATURE_WAVEFORM;
            case SECTION_VOICE_ORB -> RamblerDynamicConfig.FEATURE_VOICE_ORB || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
            case SECTION_CUSTOM_INSTRUCTIONS -> RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS;
            case SECTION_BEHAVIOR -> RamblerDynamicConfig.FEATURE_CURSOR_EDITING || RamblerDynamicConfig.FEATURE_APP_CONTEXT || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS || RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS || RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS;
            case SECTION_PRODUCTIVITY, SECTION_HISTORY, SECTION_HISTORY_LIST -> RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
            case SECTION_DICTIONARY -> RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY || RamblerDynamicConfig.FEATURE_CONTACT_NAMES;
            case SECTION_PERSONALIZED_STRIP -> RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS;
            default -> false;
        };
    }

    static List<SettingsSearchEntry> searchSettings(String rawQuery) {
        List<SettingsSearchEntry> matches = new ArrayList<>();
        String trimmed = rawQuery == null ? "" : rawQuery.trim().toLowerCase(Locale.ROOT);
        if (trimmed.isEmpty()) return matches;
        String[] terms = trimmed.split("\\s+");
        for (SettingsSearchEntry e : SETTINGS_SEARCH_INDEX) {
            if (!isSectionAvailable(e.section)) continue;
            String hay = (e.title + " " + e.summary + " " + e.keywords + " " + titleForSection(e.section)).toLowerCase(Locale.ROOT);
            boolean ok = true; for (String t : terms) if (!t.isEmpty() && !hay.contains(t)) { ok = false; break; }
            if (ok) matches.add(e);
        }
        return matches;
    }

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        RamblerFlagRuntime.seedAndRefreshIfNeeded(this); RamblerWaveformRuntime.seedApplicationContext(this);
        if (RamblerEnhancementsSettings.migrateV3801DefaultsIfNeeded(this) | RamblerEnhancementsSettings.migrateV3901DefaultsIfNeeded(this) | RamblerEnhancementsSettings.migrateV4010DefaultsIfNeeded(this)) {
            RamblerHiddenFlagOverrideRuntime.applyVoiceToolbarOverrides(this); RamblerFlagRuntime.refreshLiveFlags();
        }
        Intent launch = getIntent();
        if (savedInstanceState != null) {
            navigator.restore(savedInstanceState.getString(STATE_ACTIVE_SECTION), savedInstanceState.getStringArrayList(STATE_BACK_STACK));
            activeSection = navigator.current(); pendingExportKind = savedInstanceState.getString(STATE_PENDING_EXPORT_KIND);
            finishOnStripManagerDismiss = savedInstanceState.getBoolean(STATE_FINISH_ON_STRIP_DISMISS, false);
            pendingAutoOpenStripManager = finishOnStripManagerDismiss && SECTION_PERSONALIZED_STRIP.equals(activeSection);
            pendingRestoreScrollY = Math.max(0, savedInstanceState.getInt(STATE_SCROLL_Y, 0));
            String q = savedInstanceState.getString(STATE_HUB_SEARCH_QUERY); hubSearchQuery = q == null ? "" : q;
        } else {
            navigator.setRoot(launch == null ? null : launch.getStringExtra(EXTRA_SECTION)); activeSection = navigator.current();
            pendingAutoOpenStripManager = launch != null && launch.getBooleanExtra(EXTRA_OPEN_MANAGER, false);
            finishOnStripManagerDismiss = pendingAutoOpenStripManager && SECTION_PERSONALIZED_STRIP.equals(activeSection);
            if (launch != null && pendingAutoOpenStripManager) launch.removeExtra(EXTRA_OPEN_MANAGER);
        }
        syncHeaderForActiveSection(); ActionBar ab = getActionBar(); if (ab != null) ab.setDisplayHomeAsUpEnabled(true);
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(this);
        contentContainer = RamblerUiFactory.col(this, 16, 14, 16, 28); ScrollView scroll = RamblerUiFactory.wrapScroll(this, contentContainer);
        scroll.setFitsSystemWindows(true); scroll.setBackgroundColor(pal.background); scroll.setFillViewport(true); setContentView(rootScrollView = scroll);
        activeActivityRef = new WeakReference<>(this); registerInstallResultReceiver(this); handleUpdateInstallIntent(launch);
        if (launch != null && RamblerAutoUpdater.ACTION_INSTALL_RESULT.equals(launch.getAction())) launch.setAction(null);
        refreshUi(); maybeAutoOpenStripManager(); maybeRunAutoUpdateCheck(); maybeHandleMicPermissionIntent(launch); maybeHandleAutoPromptDownloadIntent(launch); maybeRunOfflineSelfTest(launch); maybeRunLlmSelfTest(launch);
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString(STATE_ACTIVE_SECTION, activeSection == null ? SECTION_HUB : activeSection); out.putStringArrayList(STATE_BACK_STACK, navigator.snapshotBackStack());
        if (pendingExportKind != null) out.putString(STATE_PENDING_EXPORT_KIND, pendingExportKind);
        out.putBoolean(STATE_FINISH_ON_STRIP_DISMISS, finishOnStripManagerDismiss);
        out.putInt(STATE_SCROLL_Y, rootScrollView != null ? rootScrollView.getScrollY() : 0); out.putString(STATE_HUB_SEARCH_QUERY, hubSearchQuery == null ? "" : hubSearchQuery);
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent != null && RamblerAutoUpdater.ACTION_INSTALL_RESULT.equals(intent.getAction())) { handleUpdateInstallIntent(intent); return; }
        setIntent(intent);
        String newSection = normalizeSection(intent == null ? null : intent.getStringExtra(EXTRA_SECTION));
        boolean openManager = intent != null && intent.getBooleanExtra(EXTRA_OPEN_MANAGER, false);
        if (!Objects.equals(newSection, activeSection)) { navigator.setRoot(newSection); applySectionChange(false); }
        if (openManager) { pendingAutoOpenStripManager = true; finishOnStripManagerDismiss = SECTION_PERSONALIZED_STRIP.equals(activeSection); intent.removeExtra(EXTRA_OPEN_MANAGER); maybeAutoOpenStripManager(); }
        else finishOnStripManagerDismiss = false;
        maybeHandleMicPermissionIntent(intent);
        maybeHandleAutoPromptDownloadIntent(intent);
        maybeRunOfflineSelfTest(intent);
        maybeRunLlmSelfTest(intent);
    }

    @Override protected void onResume() {
        super.onResume(); isActivityResumed = true; activeActivityRef = new WeakReference<>(this); Context appCtx = appContext();
        runAsync(() -> { if (RamblerBackupManager.flushPendingDictionaryWords(appCtx, true) > 0) postUi(() -> { invalidateDictWordsCacheAndReload(); refreshUi(); }); });
        if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY && (activeSection == null || SECTION_DICTIONARY.equals(activeSection))) ensureDictWordsLoadedAsync(true);
        refreshUi(); syncUpdateUiState(true);
    }
    @Override protected void onPause() { isActivityResumed = false; super.onPause(); }
    @Override protected void onDestroy() {
        unregisterPredictiveBackCallback(); playgroundState.generation.incrementAndGet(); playgroundState.pendingDebounce = null;
        mainHandler.removeCallbacksAndMessages(null); RamblerDictationSounds.cancelAudition();
        historyListRefreshCallback = null; pendingInstalledAppsRequests.clear(); dismissUpdateProgressDialog(); dismissStripManagerDialog(); dismissAllTrackedDialogs();
        if (activeActivityRef.get() == this) activeActivityRef = new WeakReference<>(null);
        super.onDestroy();
    }

    private static final class InstallResultReceiver extends BroadcastReceiver {
        @Override public void onReceive(Context ctx, Intent intent) {
            if (intent == null || !RamblerAutoUpdater.ACTION_INSTALL_RESULT.equals(intent.getAction())) return;
            int status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
            synchronized (UPDATE_STATE_LOCK) {
                activeUpdateGeneration++; clearActiveUpdateStateLocked();
                if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) { Intent c = extractConfirmIntent(intent); if (c != null) pendingInstallConfirmIntent = c; }
                else if (status == PackageInstaller.STATUS_SUCCESS) pendingInstallConfirmIntent = null;
            }
            appMainHandler().post(() -> {
                RamblerEnhancementsActivity a = activeActivityRef.get(); if (RamblerUiFactory.isUsable(a)) { a.handleUpdateInstallIntent(intent); return; }
                synchronized (UPDATE_STATE_LOCK) {
                    if (status == PackageInstaller.STATUS_PENDING_USER_ACTION && extractConfirmIntent(intent) == null) pendingFallbackMessage = "Android did not provide an install confirmation prompt.";
                    else if (status == PackageInstaller.STATUS_FAILURE_ABORTED) activeUpdateError = "Update installation cancelled.";
                    else if (status != PackageInstaller.STATUS_SUCCESS) pendingFallbackMessage = formatInstallerError(status, intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE));
                }
            });
        }
    }
    private static String formatInstallerError(int st, String m) { return "Android PackageInstaller returned error " + st + (m == null || m.isEmpty() ? "." : ": " + m); }
    private static void registerInstallResultReceiver(Context context) {
        if (appInstallResultReceiver != null || context == null) return;
        synchronized (INSTALL_RECEIVER_LOCK) {
            if (appInstallResultReceiver != null) return;
            try {
                Context appCtx = context.getApplicationContext(); if (appCtx == null) return;
                BroadcastReceiver r = new InstallResultReceiver(); IntentFilter f = new IntentFilter(RamblerAutoUpdater.ACTION_INSTALL_RESULT);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) appCtx.registerReceiver(r, f, Context.RECEIVER_NOT_EXPORTED); else appCtx.registerReceiver(r, f);
                appInstallResultReceiver = r;
            } catch (Throwable err) { Log.w(TAG, "Failed to register install result receiver", err); }
        }
    }
    private void maybeAutoOpenStripManager() {
        if (!pendingAutoOpenStripManager) return; pendingAutoOpenStripManager = false;
        if (!SECTION_PERSONALIZED_STRIP.equals(activeSection) || !RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS) { finishOnStripManagerDismiss = false; return; }
        postUi(() -> {
            if (!SECTION_PERSONALIZED_STRIP.equals(activeSection)) return;
            dismissStripManagerDialog(); activeStripManagerDialog = RamblerStripManagerDialog.show(this, this::refreshUi, () -> {
                activeStripManagerDialog = null; if (finishOnStripManagerDismiss && RamblerUiFactory.isUsable(this) && !isChangingConfigurations()) { finishOnStripManagerDismiss = false; finish(); }
            });
        });
    }
    private void handleUpdateInstallIntent(Intent intent) {
        if (intent == null || !RamblerAutoUpdater.ACTION_INSTALL_RESULT.equals(intent.getAction())) return;
        synchronized (UPDATE_STATE_LOCK) { activeUpdateGeneration++; clearActiveUpdateStateLocked(); } dismissUpdateProgressDialog();
        int status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            Intent c = extractConfirmIntent(intent);
            if (c == null) showInstallFallbackDialog("Android did not provide an install confirmation prompt.");
            else if (isActivityResumed && RamblerUiFactory.isUsable(this)) launchConfirmIntentNow(c);
            else { synchronized (UPDATE_STATE_LOCK) { pendingInstallConfirmIntent = c; } refreshUi(); }
        } else if (status == PackageInstaller.STATUS_SUCCESS) { synchronized (UPDATE_STATE_LOCK) { pendingInstallConfirmIntent = null; } showToast("Rambler Bangla updated successfully!"); }
        else if (status == PackageInstaller.STATUS_FAILURE_ABORTED) showToast("Update installation cancelled.");
        else showInstallFallbackDialog(formatInstallerError(status, intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)));
    }
    @SuppressWarnings("deprecation") private static Intent extractConfirmIntent(Intent i) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ? i.getParcelableExtra(Intent.EXTRA_INTENT, Intent.class) : i.getParcelableExtra(Intent.EXTRA_INTENT);
    }
    private void launchConfirmIntentNow(Intent confirm) {
        synchronized (UPDATE_STATE_LOCK) { pendingInstallConfirmIntent = null; }
        try { startActivity(confirm); } catch (Throwable e1) {
            try { confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(confirm); }
            catch (Throwable e2) { synchronized (UPDATE_STATE_LOCK) { pendingInstallConfirmIntent = confirm; } showInstallFallbackDialog("Could not open Android installer: " + e2.getMessage()); }
        }
    }

    static boolean isContextUsableForDialog(Context ctx) { return ctx != null && (!(ctx instanceof Activity a) || (!a.isFinishing() && !a.isDestroyed())); }
    static AlertDialog showTrackedDialog(Context ctx, AlertDialog d) {
        if (d == null || !isContextUsableForDialog(ctx)) return null;
        if (ctx instanceof RamblerEnhancementsActivity a) a.trackDialog(d, null);
        d.show(); return d;
    }
    static AlertDialog showTrackedDialog(Context ctx, AlertDialog.Builder b) { return (b == null || !isContextUsableForDialog(ctx)) ? null : showTrackedDialog(ctx, b.create()); }
    void trackDialog(AlertDialog d, DialogInterface.OnDismissListener onDismiss) {
        if (d == null) return;
        trackedDialogs.add(d); d.setOnDismissListener(ignored -> { trackedDialogs.remove(d); if (onDismiss != null) onDismiss.onDismiss(ignored); });
    }
    private void dismissAllTrackedDialogs() { if (trackedDialogs.isEmpty()) return; List<AlertDialog> copy = new ArrayList<>(trackedDialogs); trackedDialogs.clear(); for (AlertDialog d : copy) dismissSafely(d); }
    int trackedDialogCountForTesting() { return trackedDialogs.size(); }
    private void dismissUpdateProgressDialog() { AlertDialog d = activeUpdateProgressDialog; activeUpdateProgressDialog = null; activeUpdateStatusView = null; dismissSafely(d); }
    private void dismissStripManagerDialog() { AlertDialog d = activeStripManagerDialog; activeStripManagerDialog = null; dismissSafely(d); }
    private static void dismissSafely(AlertDialog d) { if (d != null) try { if (d.isShowing()) d.dismiss(); } catch (Throwable ignored) {} }

    private void showInstallFallbackDialog(String reason) {
        if (!RamblerUiFactory.isUsable(this)) return;
        Intent retry; synchronized (UPDATE_STATE_LOCK) { retry = pendingInstallConfirmIntent; }
        AlertDialog.Builder b = new AlertDialog.Builder(this).setTitle("Installer needs manual step")
                .setMessage(reason + "\n\nYou can save the SHA-256-verified APK directly to your Downloads folder and tap it to install.").setNegativeButton("Close", null);
        if (retry != null) b.setNeutralButton("Retry Installer", (d, w) -> launchConfirmIntentNow(retry));
        if (lastVerifiedApkFile != null && lastVerifiedApkFile.isFile()) {
            File apk = lastVerifiedApkFile; String name = lastVerifiedApkName; Context appCtx = appContext();
            b.setPositiveButton("Save to Downloads", (d, w) -> runAsync(() -> {
                try { toastOnMain("Saved verified APK to " + RamblerAutoUpdater.saveApkToDownloads(appCtx, apk, name) + ". Tap it in Files to install."); }
                catch (Throwable err) { toastOnMain("Could not save APK: " + err.getMessage()); }
            }));
        }
        showTrackedDialog(this, b);
    }

    private void maybeRunAutoUpdateCheck() {
        if (RamblerDynamicConfig.OFFLINE_VOICE_DEV_BUILD || autoUpdateCheckedThisSession || (activeSection != null && !SECTION_UPDATES.equals(activeSection))) return;
        autoUpdateCheckedThisSession = true;
        RamblerAutoUpdater.checkForUpdateAsync(this, false, (latest, newer, err) -> { if (RamblerUiFactory.isUsable(this) && latest != null && newer) { availableUpdateInfo = latest; refreshUi(); } });
    }
    private void triggerManualUpdateCheck() {
        if (RamblerDynamicConfig.OFFLINE_VOICE_DEV_BUILD) { showToast("Dev builds update separately. Install the next Dev APK from GitHub."); return; }
        if (checkingForUpdates) { showToast("Already checking GitHub for updates..."); return; }
        checkingForUpdates = true; refreshUi();
        RamblerAutoUpdater.checkForUpdateAsync(this, true, (latest, newer, err) -> {
            checkingForUpdates = false; if (!RamblerUiFactory.isUsable(this)) return;
            if (err != null) { refreshUi(); showToast("Update check failed: " + err); return; }
            if (latest != null && newer) { availableUpdateInfo = latest; refreshUi(); showUpdateAvailableDialog(latest); }
            else { availableUpdateInfo = null; refreshUi(); showToast("You're on the latest version (v" + RamblerAutoUpdater.CURRENT_VERSION + ")."); }
        });
    }
    private void showUpdateAvailableDialog(RamblerAutoUpdater.ReleaseInfo info) {
        if (!RamblerUiFactory.isUsable(this) || info == null) return;
        String sizeLabel = info.apkSizeBytes > 0L ? String.format(Locale.US, "%.1f MB", info.apkSizeBytes / (1024.0 * 1024.0)) : "APK";
        String msg = "Installed: v" + RamblerAutoUpdater.CURRENT_VERSION + "\nLatest: " + info.tagName + " (" + sizeLabel + ", SHA-256 verified)\n\n"
                + "Tip: After tapping Update (or 'Install without scanning'), Android typically takes 20–30 seconds to verify and install this "
                + (info.apkSizeBytes > 0L ? (sizeLabel + " ") : "") + "keyboard package in the background. Please wait — it will finish automatically.\n\n" + info.notesPreview;
        AlertDialog.Builder b = new AlertDialog.Builder(this).setTitle("Update available: " + info.tagName).setMessage(msg).setNegativeButton("Later", null);
        if (info.hasDirectApk()) b.setPositiveButton("Download & Update", (d, w) -> startInAppUpdateDownload(info));
        else if (!info.htmlUrl.isEmpty()) b.setPositiveButton("Open GitHub", (d, w) -> openUrl(info.htmlUrl, null));
        showTrackedDialog(this, b);
    }

    private void startInAppUpdateDownload(RamblerAutoUpdater.ReleaseInfo info) {
        if (info == null) return;
        if (!RamblerAutoUpdater.canRequestPackageInstalls(this)) {
            showTrackedDialog(this, new AlertDialog.Builder(this).setTitle("Allow in-app updates")
                    .setMessage("Android requires allowing 'Install unknown apps' once for Rambler Bangla so updates can install in 1 tap without leaving the app.")
                    .setNegativeButton("Cancel", null).setPositiveButton("Open permission", (d, w) -> {
                        try { RamblerAutoUpdater.openUnknownAppSourcesSettings(this); } catch (Throwable e) { showToast("Could not open permission screen."); }
                    }));
            return;
        }
        AtomicBoolean cancelFlag = new AtomicBoolean(false); String initStatus = "Downloading " + info.tagName + " and verifying SHA-256...", existingStatus = null; boolean existingStaging = false; int gen;
        synchronized (UPDATE_STATE_LOCK) {
            if (activeUpdateTag != null) { existingStatus = activeUpdateStatusText != null ? activeUpdateStatusText : ("Downloading " + activeUpdateTag + "..."); existingStaging = activeUpdateStaging; gen = activeUpdateGeneration; }
            else { gen = ++activeUpdateGeneration; activeUpdateTag = info.tagName; activeUpdateStatusText = initStatus; activeUpdateStaging = false; activeCancelFlag = cancelFlag; activeUpdateError = null; pendingFallbackMessage = null; pendingInstallReady = false; }
        }
        if (existingStatus != null) { showOrUpdateProgressDialog(existingStatus, existingStaging); return; }
        showOrUpdateProgressDialog(initStatus, false); runInAppUpdateDownload(appContext(), info, cancelFlag, gen);
    }

    private static void runInAppUpdateDownload(Context appCtx, RamblerAutoUpdater.ReleaseInfo info, AtomicBoolean cancelFlag, int gen) {
        RamblerAutoUpdater.downloadAndVerifyAsync(appCtx, info, cancelFlag, new RamblerAutoUpdater.DownloadCallback() {
            @Override public void onProgress(int pct, long dl, long total) {
                String st = (total > 0L && pct >= 0) ? String.format(Locale.US, "Downloading %s... %d%% (%.1f / %.1f MB)", info.tagName, pct, dl / (1024.0 * 1024.0), total / (1024.0 * 1024.0))
                        : String.format(Locale.US, "Downloading %s... %.1f MB", info.tagName, dl / (1024.0 * 1024.0));
                synchronized (UPDATE_STATE_LOCK) { if (activeUpdateGeneration != gen || cancelFlag.get()) return; activeUpdateStatusText = st; }
                dispatchUpdateStateToActiveActivity();
            }
            @Override public void onReadyToInstall(File apk, String sha) { beginInstallStaging(appCtx, info.apkName, apk, sha, cancelFlag, gen); }
            @Override public void onError(String msg) { synchronized (UPDATE_STATE_LOCK) { if (activeUpdateGeneration != gen || cancelFlag.get()) return; clearActiveUpdateStateLocked(); activeUpdateError = "Update failed: " + msg; } dispatchUpdateStateToActiveActivity(); }
        });
    }

    static void beginInstallStaging(Context appCtx, String apkName, File verifiedApk, String sha256Hex, AtomicBoolean cancelFlag, int gen) {
        synchronized (UPDATE_STATE_LOCK) {
            if (activeUpdateGeneration != gen || (cancelFlag != null && cancelFlag.get())) return;
            activeUpdateStaging = true; pendingInstallReady = true; activeUpdateStatusText = "SHA-256 verified!\nPreparing Android installer... 0%";
        }
        lastVerifiedApkFile = verifiedApk; lastVerifiedApkName = apkName; dispatchUpdateStateToActiveActivity();
        RamblerAutoUpdater.launchPackageInstallerAsync(appCtx, verifiedApk, sha256Hex, new RamblerAutoUpdater.InstallStageCallback() {
            @Override public void onStageProgress(int pct) { updateStagingStateLocked(gen, "SHA-256 verified!\nPreparing Android installer... " + pct + "%", false); }
            @Override public void onCommitted(int sid) {
                updateStagingStateLocked(gen, "Opening Android Update confirmation...\n\nAfter tapping Update, please allow ~20–30 seconds for Android to finish updating the keyboard.", false);
                appMainHandler().postDelayed(() -> {
                    boolean timedOut = false;
                    synchronized (UPDATE_STATE_LOCK) { if (activeUpdateGeneration == gen && activeUpdateTag != null && pendingInstallConfirmIntent == null) { clearActiveUpdateStateLocked(); pendingFallbackMessage = "Android did not open the update confirmation sheet within 10 seconds."; timedOut = true; } }
                    if (timedOut) dispatchUpdateStateToActiveActivity();
                }, 10_000L);
            }
            @Override public void onStageError(String msg) { updateStagingStateLocked(gen, "Could not prepare Android installer: " + msg, true); }
        });
    }
    private static void updateStagingStateLocked(int gen, String text, boolean isErr) {
        synchronized (UPDATE_STATE_LOCK) { if (activeUpdateGeneration != gen) return; if (isErr) { clearActiveUpdateStateLocked(); pendingFallbackMessage = text; } else { activeUpdateStaging = true; activeUpdateStatusText = text; } }
        dispatchUpdateStateToActiveActivity();
    }
    private static void clearActiveUpdateStateLocked() { activeUpdateTag = null; activeUpdateStatusText = null; activeUpdateStaging = false; activeCancelFlag = null; pendingInstallReady = false; }
    private static Handler appMainHandler() { Handler h = appMainHandler; if (h == null) synchronized (UPDATE_STATE_LOCK) { if ((h = appMainHandler) == null) h = appMainHandler = new Handler(Looper.getMainLooper()); } return h; }
    private static void dispatchUpdateStateToActiveActivity() { appMainHandler().post(() -> { RamblerEnhancementsActivity a = activeActivityRef.get(); if (RamblerUiFactory.isUsable(a)) a.syncUpdateUiState(false); }); }

    private void showOrUpdateProgressDialog(String statusText, boolean staging) {
        if (!RamblerUiFactory.isUsable(this)) return; String safe = statusText == null ? "" : statusText; AlertDialog existing = activeUpdateProgressDialog;
        if (existing != null && existing.isShowing() && activeUpdateStatusView != null) { activeUpdateStatusView.setText(safe); Button btn = existing.getButton(AlertDialog.BUTTON_NEGATIVE); if (btn != null) btn.setEnabled(!staging); return; }
        TextView sv = new TextView(this); sv.setPadding(dp(24), dp(16), dp(24), dp(8)); sv.setText(safe);
        AlertDialog dlg = new AlertDialog.Builder(this).setTitle("Updating Rambler Bangla").setView(sv).setCancelable(false).setNegativeButton("Cancel", (d, w) -> cancelActiveUpdateDownload()).create();
        dismissUpdateProgressDialog(); activeUpdateProgressDialog = dlg; activeUpdateStatusView = sv; trackDialog(dlg, null); dlg.show();
        Button btn = dlg.getButton(AlertDialog.BUTTON_NEGATIVE); if (btn != null) btn.setEnabled(!staging);
    }
    private void cancelActiveUpdateDownload() {
        AtomicBoolean flag; synchronized (UPDATE_STATE_LOCK) { if (activeUpdateStaging) return; flag = activeCancelFlag; activeUpdateGeneration++; clearActiveUpdateStateLocked(); }
        RamblerAutoUpdater.cancelDownload(flag); dismissUpdateProgressDialog(); showToast("Update download cancelled.");
    }
    private void syncUpdateUiState(boolean launchPendingConfirm) {
        if (!RamblerUiFactory.isUsable(this)) return; String st, err = null, fb = null; boolean staging;
        synchronized (UPDATE_STATE_LOCK) { st = activeUpdateTag != null ? activeUpdateStatusText : null; staging = activeUpdateStaging; if (isActivityResumed) { err = activeUpdateError; activeUpdateError = null; fb = pendingFallbackMessage; pendingFallbackMessage = null; } }
        if (st != null) showOrUpdateProgressDialog(st, staging); else dismissUpdateProgressDialog();
        if (err != null) showToast(err); if (fb != null) showInstallFallbackDialog(fb);
        if (launchPendingConfirm) { Intent c = consumePendingInstallConfirmIntent(); if (c != null) mainHandler.post(() -> { if (isActivityResumed && RamblerUiFactory.isUsable(this)) launchConfirmIntentNow(c); else synchronized (UPDATE_STATE_LOCK) { if (pendingInstallConfirmIntent == null) pendingInstallConfirmIntent = c; } }); }
    }

    static Intent consumePendingInstallConfirmIntent() { synchronized (UPDATE_STATE_LOCK) { Intent c = pendingInstallConfirmIntent; pendingInstallConfirmIntent = null; return c; } }
    static void setPendingInstallConfirmIntentForTesting(Intent c) { synchronized (UPDATE_STATE_LOCK) { pendingInstallConfirmIntent = c; } }
    static int seedActiveUpdateForTesting(String tag, String statusText, boolean staging, AtomicBoolean cancelFlag) {
        synchronized (UPDATE_STATE_LOCK) { int gen = ++activeUpdateGeneration; activeUpdateTag = tag; activeUpdateStatusText = statusText; activeUpdateStaging = staging; activeCancelFlag = cancelFlag; activeUpdateError = null; pendingFallbackMessage = null; pendingInstallReady = staging; return gen; }
    }
    static boolean isUpdateActiveForTesting() { synchronized (UPDATE_STATE_LOCK) { return activeUpdateTag != null; } }
    static boolean isUpdateStagingForTesting() { synchronized (UPDATE_STATE_LOCK) { return activeUpdateStaging; } }
    static String pendingFallbackMessageForTesting() { synchronized (UPDATE_STATE_LOCK) { return pendingFallbackMessage; } }
    static void resetOtaStateForTesting() {
        synchronized (UPDATE_STATE_LOCK) { activeUpdateGeneration++; clearActiveUpdateStateLocked(); activeUpdateError = null; pendingFallbackMessage = null; pendingInstallConfirmIntent = null; }
        lastVerifiedApkFile = null; lastVerifiedApkName = null; availableUpdateInfo = null; activeActivityRef = new WeakReference<>(null);
    }

    private void syncPredictiveBackCallback() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        try {
            if (navigator.canGoBack()) {
                if (backInvokedCallback == null) {
                    android.window.OnBackInvokedCallback cb = () -> { if (!navigateBackInActivity()) finish(); };
                    getOnBackInvokedDispatcher().registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb); backInvokedCallback = cb;
                }
            } else unregisterPredictiveBackCallback();
        } catch (Throwable ignored) {}
    }
    private void unregisterPredictiveBackCallback() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        Object cb = backInvokedCallback; backInvokedCallback = null;
        if (cb instanceof android.window.OnBackInvokedCallback bic) try { getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(bic); } catch (Throwable ignored) {}
    }

    private void syncHeaderForActiveSection() { syncPredictiveBackCallback(); setTitle(titleForSection(activeSection)); }
    private void applySectionChange(boolean checkUpdates) { activeSection = navigator.current(); syncHeaderForActiveSection(); refreshUi(true); if (checkUpdates && SECTION_UPDATES.equals(activeSection)) { autoUpdateCheckedThisSession = false; maybeRunAutoUpdateCheck(); } }
    private boolean navigateBackInActivity() { if (!navigator.navigateBack()) { syncPredictiveBackCallback(); return false; } applySectionChange(false); return true; }
    @Override @SuppressWarnings("deprecation") public void onBackPressed() { if (!navigateBackInActivity()) super.onBackPressed(); }
    @Override public boolean onOptionsItemSelected(MenuItem item) { if (item != null && item.getItemId() == android.R.id.home) { if (!navigateBackInActivity()) finish(); return true; } return super.onOptionsItemSelected(item); }

    @Override protected void onActivityResult(int reqCode, int resCode, Intent data) {
        super.onActivityResult(reqCode, resCode, data);
        if (resCode != RESULT_OK || data == null || data.getData() == null) { pendingExportKind = null; return; }
        Uri uri = data.getData();
        if (reqCode == REQ_IMPORT_WORDS) runSafImport(uri, "Could not read selected file.", c -> {
            LinkedHashSet<String> w = RamblerMuseStatsBridge.parseWordList(c);
            if (w.isEmpty()) toastOnMain("No valid words found to import.");
            else addWordsToDictionaryOnWorker(w, " to Rambler voice dictionary.", "Rambler dictionary isn't ready yet. Dictate once and try again.");
        });
        else if (reqCode == REQ_EXPORT_WORDS) {
            pendingExportKind = null;
            runAsync(() -> {
                List<String> words = RamblerMuseStatsBridge.readWords(this);
                toastOnMain(words == null ? "Dictionary not ready yet. Dictate once first." : (words.isEmpty() ? "Voice dictionary is empty." : (writeTextToUri(uri, RamblerMuseStatsBridge.formatExportText(words)) ? "Exported Rambler voice dictionary." : "Failed to write export file.")));
            });
        } else if (reqCode == REQ_IMPORT_HEXWORDS) runSafImport(uri, "Could not read selected .hexwords file.", c -> { HexVocabularyStore.ImportSummary s = HexVocabularyStore.importHexWordsJson(this, c); postUi(() -> { showToast(s.message); refreshUi(); }); });
        else if (reqCode == REQ_EXPORT_HEXWORDS) runAsync(() -> toastOnMain(writeTextToUri(uri, HexVocabularyStore.exportHexWordsJson(HexVocabularyStore.snapshot(this))) ? "Exported .hexwords vocabulary." : "Failed to write .hexwords file."));
    }
    private void runSafImport(Uri uri, String readErrMsg, Consumer<String> onContent) {
        runAsync(() -> { BoundedReadResult r = readTextFromUri(uri); if (r.tooLarge) toastOnMain(SAF_FILE_TOO_LARGE_MSG); else if (r.readError) toastOnMain(readErrMsg); else onContent.accept(r.content); });
    }

    public static boolean hasRecordAudioPermission(Context ctx) { try { return ctx != null && ctx.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED; } catch (Throwable ignored) { return false; } }
    void requestMicrophonePermissionFromStudio() { if (hasRecordAudioPermission(this)) { refreshUi(); return; } requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_MIC_PERMISSION); }
    private void maybeHandleMicPermissionIntent(Intent i) {
        if (i == null || !i.getBooleanExtra(EXTRA_REQUEST_MIC_PERMISSION, false)) return;
        i.removeExtra(EXTRA_REQUEST_MIC_PERMISSION);
        if (!hasRecordAudioPermission(this)) requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_MIC_PERMISSION);
    }

    private void maybeHandleAutoPromptDownloadIntent(Intent i) {
        if (i == null || !i.getBooleanExtra(EXTRA_AUTO_PROMPT_DOWNLOAD, false)) return;
        i.removeExtra(EXTRA_AUTO_PROMPT_DOWNLOAD);
        if (SECTION_OFFLINE_VOICE.equals(activeSection)) {
            HexOfflineStudioSection.maybeShowFirstTimeDownloadPrompt(this, new HexOfflineStudioSection.SafHost() {
                @Override public void launchImportHexWords() {}
                @Override public void launchExportHexWords() {}
                @Override public void refreshUi() { RamblerEnhancementsActivity.this.refreshUi(); }
            });
        }
    }

    @Override public void onRequestPermissionsResult(int reqCode, String[] perms, int[] grants) {
        super.onRequestPermissionsResult(reqCode, perms, grants);
        boolean granted = grants != null && grants.length > 0 && grants[0] == PackageManager.PERMISSION_GRANTED;
        if (reqCode == REQ_CONTACTS_PERMISSION) { if (granted) syncContactsNow(); else { showToast("Contacts permission not granted."); refreshUi(); } }
        else if (reqCode == REQ_MIC_PERMISSION) {
            if (granted) { showToast("Microphone permission granted."); RamblerOfflineVoiceSelectorRuntime.refreshVoiceMicIcon(); }
            else if (!shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO)) {
                showTrackedDialog(this, new AlertDialog.Builder(this).setTitle("Microphone permission required")
                        .setMessage("Microphone access is currently blocked. Open App Settings to allow Microphone permission for offline dictation.")
                        .setPositiveButton("App Settings", (d, w) -> { try { startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", getPackageName(), null)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Throwable ignored) {} })
                        .setNegativeButton("Cancel", null));
            } else showToast("Microphone permission not granted.");
            refreshUi();
        }
    }

    static String normalizeSection(String s) { if (s == null || s.isEmpty()) return null; String k = SECTION_CONTACTS.equals(s) ? SECTION_DICTIONARY : s; return SECTION_TITLES.containsKey(k) ? k : null; }
    static String titleForSection(String s) { String n = normalizeSection(s); return n == null ? "Rambler Enhancements" : SECTION_TITLES.getOrDefault(n, "Rambler Enhancements"); }
    private void openSection(String s) { if (navigator.navigateTo(s)) applySectionChange(true); }
    String getActiveSectionForTesting() { return activeSection; }
    ScrollView getRootScrollViewForTesting() { return rootScrollView; }
    void openSectionForTesting(String s) { openSection(s); }
    void refreshUiForTesting(boolean resetScroll) { refreshUi(resetScroll); }
    private void refreshUi() { refreshUi(false); }

    private void refreshUi(boolean resetScroll) {
        if (contentContainer == null || !RamblerUiFactory.isUsable(this)) return;
        int savedScrollY = resetScroll ? 0 : (pendingRestoreScrollY > 0 ? pendingRestoreScrollY : (rootScrollView != null ? rootScrollView.getScrollY() : 0));
        pendingRestoreScrollY = 0; historyListRefreshCallback = null; contentContainer.removeAllViews();
        if (activeSection == null || !isSectionAvailable(activeSection)) buildHubScreen();
        else switch (activeSection) {
            case SECTION_BANGLA -> buildBanglaSection();
            case SECTION_VOICE_ROUTING -> {
                buildVoiceRoutingRows();
                if (RamblerEnhancementsSettings.isOfflineVoiceAvailable(this))
                    addNavRow("Offline Voice Studio", "Set up the speech model for Offline dictation.", "Open", SECTION_OFFLINE_VOICE);
            }
            case SECTION_BANGLA_AI -> RamblerBanglaAiSection.build(this, contentContainer, this::refreshUi);
            case SECTION_OFFLINE_VOICE -> HexOfflineStudioSection.build(this, contentContainer, new HexOfflineStudioSection.SafHost() {
                @Override public void launchImportHexWords() { launchSafDoc(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), REQ_IMPORT_HEXWORDS, "Could not open .hexwords file picker."); }
                @Override public void launchExportHexWords() { launchSafDoc(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json").putExtra(Intent.EXTRA_TITLE, HexVocabularyStore.EXPORT_FILE_NAME), REQ_EXPORT_HEXWORDS, "Could not open .hexwords save dialog."); }
                @Override public void refreshUi() { RamblerEnhancementsActivity.this.refreshUi(); }
            });
            case SECTION_VOICE_TRANSLATE -> RamblerVoiceTranslateSheet.buildSettingsSection(this, contentContainer, this::refreshUi);
            case SECTION_AI_ENGINE -> buildAiEngineSection();
            case SECTION_PLAYGROUND -> RamblerPlaygroundSection.build(this, contentContainer, playgroundState, mainHandler);
            case SECTION_WAVEFORM -> RamblerUiFactory.buildWaveformSection(this, contentContainer, isSectionAvailable(SECTION_VOICE_ORB), () -> openSection(SECTION_VOICE_ORB), this::refreshUi);
            case SECTION_VOICE_ORB -> RamblerUiFactory.buildVoiceOrbSection(this, contentContainer, this::refreshUi);
            case SECTION_CUSTOM_INSTRUCTIONS -> { ensureInstalledAppsLoadedAsync(); RamblerAppRuleDialogs.buildSection(this, contentContainer, packageLabelCache, this::refreshUi); }
            case SECTION_BEHAVIOR -> buildDictationBehaviorSection();
            case SECTION_PRODUCTIVITY -> { ensureInstalledAppsLoadedAsync(); RamblerProductivityDialogs.buildSection(this, contentContainer, packageLabelCache, this::refreshUi); }
            case SECTION_DICTIONARY -> buildDictionaryAndContactsSection();
            case SECTION_HISTORY -> buildHistorySection();
            case SECTION_HISTORY_LIST -> historyListRefreshCallback = RamblerFixAndLearnDialog.buildHistoryListSection(this, contentContainer, historySearchQuery, q -> historySearchQuery = q, () -> packageLabelCache, this::ensureInstalledAppsLoadedAsync, this::refreshUi);
            case SECTION_PERSONALIZED_STRIP -> buildPersonalizedStripSection();
            case SECTION_UPDATES -> buildUpdatesSection();
            default -> buildHubScreen();
        }
        if (rootScrollView != null && (resetScroll || savedScrollY > 0)) { ScrollView sv = rootScrollView; int y = resetScroll ? 0 : savedScrollY; sv.scrollTo(0, y); sv.post(() -> sv.scrollTo(0, y)); }
    }

    private void buildHubScreen() {
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(this);
        RamblerUiFactory.SearchBarViews search = RamblerUiFactory.searchBar(this, "Search settings…", hubSearchQuery, "Clear", pal, null);
        search.input.setTag(TAG_HUB_SEARCH_INPUT); search.actionBtn.setTag(TAG_HUB_SEARCH_CLEAR);
        search.actionBtn.setOnClickListener(v -> search.input.setText(""));
        contentContainer.addView(search.container, RamblerUiFactory.matchWrap(this, 0, 10));
        LinearLayout resultsBox = RamblerUiFactory.col(this), hubBodyBox = RamblerUiFactory.col(this), prev = contentContainer;
        resultsBox.setTag(TAG_HUB_SEARCH_RESULTS); hubBodyBox.setTag(TAG_HUB_BODY);
        contentContainer.addView(resultsBox, RamblerUiFactory.matchWrap()); contentContainer.addView(hubBodyBox, RamblerUiFactory.matchWrap());
        contentContainer = hubBodyBox; try { buildHubBodyContent(); } finally { contentContainer = prev; }
        Runnable applyFilter = () -> {
            String query = hubSearchQuery == null ? "" : hubSearchQuery.trim(); boolean hasQuery = !query.isEmpty();
            search.actionBtn.setVisibility(hasQuery ? View.VISIBLE : View.GONE); hubBodyBox.setVisibility(hasQuery ? View.GONE : View.VISIBLE);
            resultsBox.setVisibility(hasQuery ? View.VISIBLE : View.GONE); resultsBox.removeAllViews();
            if (!hasQuery) return;
            List<SettingsSearchEntry> matches = searchSettings(query);
            if (matches.isEmpty()) { TextView empty = RamblerUiFactory.text(this, "No settings match \"" + query + "\".", 13f, pal.secondary, false); empty.setPadding(dp(6), dp(12), dp(6), dp(12)); resultsBox.addView(empty); return; }
            for (SettingsSearchEntry e : matches) {
                if (SECTION_OFFLINE_VOICE.equals(e.section) && !RamblerEnhancementsSettings.isOfflineVoiceAvailable(this)) {
                    RamblerUiFactory.addDisabledRowWithSecretTap(this, resultsBox, e.title, e.summary, "Coming soon", () -> RamblerOfflineDevUnlockHelper.handleSecretTap(this, this::refreshUi)).setTag(e.section);
                } else {
                    RamblerUiFactory.addSettingsRow(this, resultsBox, e.title, e.summary, titleForSection(e.section), true, () -> { hubSearchQuery = ""; openSection(e.section); }).setTag(e.section);
                }
            }
        };
        RamblerUiFactory.onTextChanged(search.input, text -> { hubSearchQuery = text; applyFilter.run(); }); applyFilter.run();
    }

    private void buildHubBodyContent() {
        boolean detailedMenu = RamblerEnhancementsSettings.readDetailedMenuEnabled(this);
        RamblerAutoUpdater.ReleaseInfo pendingUpdate = availableUpdateInfo;
        boolean hasNewer = pendingUpdate != null && RamblerAutoUpdater.isNewerVersion(pendingUpdate.tagName, RamblerAutoUpdater.CURRENT_VERSION);
        if (hasNewer) addRow("App update available (" + pendingUpdate.tagName + ")", "SHA-256-verified release ready — tap to view notes and update.", "Update", true, () -> showUpdateAvailableDialog(pendingUpdate));
        addToggle(
                "Detailed menu",
                detailedMenu
                        ? "Showing all voice, automation, stats & dictionary settings. Turn off for Easy view."
                        : "Easy view · Essential Bangla & voice settings. Turn on for rules, stats & advanced tools.",
                detailedMenu,
                checked -> RamblerEnhancementsSettings.writeDetailedMenuEnabled(this, checked));
        if (detailedMenu && RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) contentContainer.addView(RamblerStatsCardView.buildCard(this, true, () -> openSection(SECTION_HISTORY), this::refreshUi), RamblerUiFactory.matchWrap(this, 0, 10));

        addSectionHeader("Bangla & voice engine");
        if (isSectionAvailable(SECTION_BANGLA)) {
            if (detailedMenu) addNavRow("Per-language voice mode", "Standard, Rambler+ or Offline for বাংলা, BN • EN and English (US)", "Choose", SECTION_VOICE_ROUTING);
            int converted = GboardRamblerScriptFixSettings.getConvertedCount(this); String base = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC ? "3-keyboard modes, ITN & auto-punctuation" : "Lite Bangla script policy";
            addNavRow("Rambler Bangla (engine & modes)", converted > 0 ? (base + " · " + converted + " converted") : base, GboardRamblerScriptFixSettings.isEnabled(this) ? "ON" : "OFF", SECTION_BANGLA);
        }
        if (isSectionAvailable(SECTION_BANGLA_AI)) {
            RamblerBanglaAiSettings.Snapshot ai = RamblerBanglaAiSettings.snapshot(this); int cnt = (ai.rewriteEnabled ? 1 : 0) + (ai.smartRepliesEnabled ? 1 : 0) + (ai.contextSuggestionsEnabled ? 1 : 0) + (ai.styleLearningEnabled ? 1 : 0);
            addNavRow("On-Device Bangla AI", "Offline rewrite & summarize, smart replies, context suggestions & writing profile", !ai.anyEnabled() ? "Off" : (cnt > 0 ? (cnt + " active") : "On"), SECTION_BANGLA_AI);
        }
        if (!RamblerEnhancementsSettings.isOfflineVoiceAvailable(this)) {
            RamblerUiFactory.addDisabledRowWithSecretTap(this, contentContainer, "Offline Voice Studio", "Coming soon \u2014 100% on-device voice typing with the Rambler+ interface.", "Coming soon", () -> RamblerOfflineDevUnlockHelper.handleSecretTap(this, this::refreshUi));
        } else {
            String activeMode = RamblerEnhancementsSettings.readVoiceTypingMode(this); HexOfflineSettings.Snapshot hex = HexOfflineSettings.snapshot(this);
            String badge = RamblerEnhancementsSettings.VOICE_MODE_OFFLINE.equals(activeMode) ? ("Beta \u00B7 " + HexOfflineSettings.displayStyleName(hex.style)) : "Beta";
            addNavRow("Offline Voice Studio", "Beta (may have errors) \u00B7 On-device speech models (TinyASR, Parakeet, Whisper) & voice settings", badge, SECTION_OFFLINE_VOICE);
        }
        if (isSectionAvailable(SECTION_VOICE_TRANSLATE)) {
            RamblerVoiceTranslateSettings.Snapshot vt = RamblerVoiceTranslateSettings.snapshot(this);
            boolean off = RamblerEnhancementsSettings.isOfflineVoiceAvailable(this) && RamblerEnhancementsSettings.VOICE_MODE_OFFLINE.equals(RamblerEnhancementsSettings.readVoiceTypingMode(this));
            String vtBadge = !vt.enabled ? "Off" : (RamblerVoiceTranslateSettings.formatCompactBadge(this) + " \u00B7 "
                    + RamblerVoiceTranslateSettings.displayEngineName(RamblerVoiceTranslateSettings.effectiveEngine(this, off), off));
            addNavRow("Auto Translation", "Translate voice dictation across Rambler+, Standard & Offline", vtBadge, SECTION_VOICE_TRANSLATE);
        }
        if (isSectionAvailable(SECTION_VOICE_ORB)) {
            boolean on = RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(this);
            String badge = !on ? "Off" : (RamblerEnhancementsSettings.readFloatingToolbarShrunk(this) ? (RamblerEnhancementsSettings.readVoiceControlCommandsEnabled(this) ? "Orb · Voice Cmds" : "Orb")
                    : (RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL.equals(RamblerEnhancementsSettings.readFloatingToolbarOrientation(this)) ? "Horizontal" : "Vertical"));
            addNavRow("Floating Voice Toolbar & Orb", "Movable pill, circular orb, radial wheel & live voice commands", badge, SECTION_VOICE_ORB);
        }
        if (RamblerDynamicConfig.FEATURE_WAVEFORM) {
            RamblerWaveformSettings.SettingsSnapshot ws = RamblerWaveformSettings.snapshotFromPreferences(RamblerWaveformSettings.preferencesOrNull(this));
            addNavRow("Voice animations", !ws.isGboardDefault() ? (RamblerUiFactory.displayColor(ws.getListeningColorValue(), false) + " · Processing: " + RamblerUiFactory.displayProcessing(ws.getProcessingStyle()))
                    : "Using Gboard stock light bar", RamblerUiFactory.displayListening(ws.getListeningStyle()), SECTION_WAVEFORM);
        }
        addNavRow("Live Dictation Playground", "Test Bangla modes live with stage trace & Fix & Learn", "Test", SECTION_PLAYGROUND);

        if (detailedMenu && (isSectionAvailable(SECTION_CUSTOM_INSTRUCTIONS) || isSectionAvailable(SECTION_BEHAVIOR))) addSectionHeader("Dictation rules & automation");
        if (detailedMenu && RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS) {
            String defInstr = RamblerMuseStatsBridge.readCustomInstruction(this).trim();
            int rules = RamblerCustomInstructionRules.readRules(this).size(), locs = RamblerCustomInstructionRules.readLocaleRules(this).size(), dis = RamblerCustomInstructionRules.readDisabledApps(this).size(), total = rules + locs;
            addNavRow("Instructions & app rules", (defInstr.isEmpty() ? "No default" : "Default set") + " · " + plural(rules, "app", "apps") + (locs == 0 ? "" : (" · " + locs + " lang")) + (dis == 0 ? "" : (" · " + dis + " off")),
                    total > 0 ? plural(total, "rule", "rules") : (defInstr.isEmpty() ? "Empty" : "Default"), SECTION_CUSTOM_INSTRUCTIONS);
        }
        if (detailedMenu && isSectionAvailable(SECTION_BEHAVIOR)) {
            List<String> parts = new ArrayList<>();
            if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING) { parts.add("Cursor " + (RamblerEnhancementsSettings.readCursorEditingEnabled(this) ? "ON" : "OFF")); if (RamblerEnhancementsSettings.readAppendOnly(this)) parts.add("Append-only"); }
            if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
                if (RamblerEnhancementsSettings.readDictationSoundsEnabled(this)) parts.add("Sounds " + RamblerDictationSounds.displayStyleName(RamblerEnhancementsSettings.readDictationSoundsStyle(this)));
                else if (RamblerEnhancementsSettings.readDictationHapticsEnabled(this)) parts.add("Haptics ON");
                if (RamblerEnhancementsSettings.readAutoParallelRetryEnabled(this)) parts.add("Retry ON");
            }
            int autoStop = RamblerEnhancementsSettings.readRamblerAutoStopSeconds(this); if (autoStop > 0) parts.add("Auto-stop " + autoStop + "s");
            addNavRow("Dictation & reliability", parts.isEmpty() ? "Haptics, sounds, auto-stop & triggers" : String.join(" · ", parts),
                    RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS ? RamblerTextPipeline.formatDurationBadge(RamblerEnhancementsSettings.readMaxSessionSeconds(this)) : "Configure", SECTION_BEHAVIOR);
        }
        if (detailedMenu && RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            boolean sendOn = RamblerEnhancementsSettings.readVoiceSendEnabled(this), searchOn = RamblerEnhancementsSettings.readVoiceSearchEnabled(this);
            int asApps = RamblerEnhancementsSettings.readAutoSearchApps(this).size(), snips = RamblerTextPipeline.readSnippets(this).size(), reps = RamblerTextPipeline.readReplaceRules(this).size();
            boolean asActive = RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(this) && asApps > 0;
            String badge = asActive && sendOn ? "Auto-search · Send" : asActive ? ("Auto-search (" + asApps + ")") : sendOn && searchOn ? "Send · Search" : sendOn ? "Send ON" : searchOn ? "Search ON"
                    : (snips + reps > 0 ? plural(snips + reps, "rule", "rules") : "Off");
            addNavRow("Voice actions, spoken snippets & replace", plural(snips, "snippet", "snippets") + " · " + reps + " replace" + (sendOn ? " · Send ON" : "") + (asActive ? (" · Auto-search (" + asApps + ")") : ""), badge, SECTION_PRODUCTIVITY);
        }

        if (detailedMenu && (isSectionAvailable(SECTION_DICTIONARY) || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS)) addSectionHeader("Vocabulary & history");
        if (detailedMenu && isSectionAvailable(SECTION_DICTIONARY)) {
            List<String> parts = new ArrayList<>(); String badge = "Manage";
            if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) {
                ensureDictWordsLoadedAsync(false); parts.add("Dictionary " + (RamblerEnhancementsSettings.readUseDictionaryWords(this) ? "ON" : "OFF"));
                if (!dictWordsLoaded) { parts.add("Loading…"); badge = "…"; } else if (cachedDictWords == null) parts.add("Store pending"); else { badge = plural(cachedDictWords.size(), "word", "words"); parts.add(badge); }
            }
            if (RamblerDynamicConfig.FEATURE_CONTACT_NAMES) { int seeded = RamblerContactsRuntime.readSeededCount(this); parts.add(seeded + " contacts"); if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) badge = seeded + " synced"; }
            addNavRow("Voice dictionary & contacts", String.join(" · ", parts), badge, SECTION_DICTIONARY);
        }
        if (detailedMenu && RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            addNavRow("Dictation stats & history", (RamblerEnhancementsSettings.readHistoryEnabled(this) ? "History ON" : "History OFF")
                    + " · On-device WPM, time saved & recent dictations", RamblerTextPipeline.readHistory(this).size() + " saved", SECTION_HISTORY);
        }

        addSectionHeader("About & updates");
        addNavRow("App updates", hasNewer ? ("Update " + pendingUpdate.tagName + " ready to install") : "Check GitHub Releases for verified updates", hasNewer ? ("Update " + pendingUpdate.tagName) : ("v" + RamblerAutoUpdater.CURRENT_VERSION), SECTION_UPDATES);
        if (detailedMenu) addRow("Help & feedback", "Report an issue or request a feature on GitHub", "GitHub", true, this::openHelpFeedback);
        addFooterNote("Rambler Bangla v" + RamblerAutoUpdater.CURRENT_VERSION + " — by muhib-karim (GPLv3)", 10);
    }

    private void openUrl(String url, String fallbackToast) { try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Throwable ignored) { if (fallbackToast != null) showToast(fallbackToast); } }

    private void openHelpFeedback() {
        try {
            Class.forName("dev.jason.gboardpatches.extension.helpfeedback.GboardHelpFeedbackRuntime")
                    .getMethod("openGitHubIssues", Context.class)
                    .invoke(null, this);
        } catch (Throwable ignored) {
            openUrl(GITHUB_ISSUES_URL, "Open " + GITHUB_ISSUES_URL);
        }
    }

    private void buildUpdatesSection() {
        addSectionHeader("GitHub Releases auto-updater");
        addToggle("Auto-check for updates", "Automatically checks muhib-karim/Rambler-Bangla on GitHub Releases (at most once every 12h when opening Settings). Downloads are SHA-256 verified before 1-tap install.",
                RamblerEnhancementsSettings.readAutoCheckUpdates(this), c -> { RamblerEnhancementsSettings.writeAutoCheckUpdates(this, c); if (c) triggerManualUpdateCheck(); else refreshUi(); });
        RamblerAutoUpdater.ReleaseInfo pending = availableUpdateInfo;
        boolean hasNewer = pending != null && RamblerAutoUpdater.isNewerVersion(pending.tagName, RamblerAutoUpdater.CURRENT_VERSION);
        String latestSeen = RamblerEnhancementsSettings.readLatestSeenTag(this);
        String badge = checkingForUpdates ? "Checking..." : (hasNewer ? ("Update " + pending.tagName) : ("v" + RamblerAutoUpdater.CURRENT_VERSION));
        String summary = checkingForUpdates ? "Checking GitHub Releases for a newer Rambler Bangla build..."
                : (hasNewer ? ("New release ready (" + pending.tagName + "). Tap to download, verify SHA-256, and update in-place.")
                : ("Installed: v" + RamblerAutoUpdater.CURRENT_VERSION + (latestSeen != null && !latestSeen.isEmpty() ? " · Latest checked: " + latestSeen : "") + ". Tap to check GitHub Releases now."));
        addRow("Check for updates now", summary, badge, true, () -> { if (hasNewer) showUpdateAvailableDialog(pending); else triggerManualUpdateCheck(); });
        addRow("Help & feedback", "Report an issue or request a feature on GitHub", "GitHub", true, this::openHelpFeedback);
        addFooterNote("Updates download exclusively from github.com/" + RamblerAutoUpdater.REPO_SLUG
                + " and verify SHA256SUMS.txt before handing off to Android's installer.\n\n"
                + "Note: Because Rambler Bangla is an ~89 MB full keyboard package, Android typically takes 20–30 seconds after you tap Update (and 'Install without scanning' if prompted) to verify and complete the update in the background. Please wait — your keyboard will refresh automatically.", 10);
    }

    private void buildBanglaSection() {
        addSectionHeader("Bengali script & voice engine");
        boolean enabled = GboardRamblerScriptFixSettings.isEnabled(this);
        addBool("Bangla script correction (3-keyboard modes)", "বাংলা = 100% Bangla Unicode (with loanwords) · abc → বাংলা = Mixed Bangla + English inside the same sentence · English (US) = English / phonetic Latin only. Preserves #hashtags, @handles, URLs, and emails.", GboardRamblerScriptFixSettings::isEnabled, GboardRamblerScriptFixSettings::setEnabled);
        addBool("Pure Bangla on abc → বাংলা", "Use Bengali script for dictation on BN • EN. Requires Bangla script correction. Typing and voice mode stay unchanged.", GboardRamblerScriptFixSettings::isPureOnMixed, GboardRamblerScriptFixSettings::setPureOnMixed);
        addBool("Bengali numerals (০-৯) on Bangla keyboard", "Convert spoken numbers and percentages (e.g. 100% → ১০০%) to Bengali digits on the native বাংলা keyboard. URLs, emails, handles, and times like 10:30am stay ASCII.", GboardRamblerScriptFixSettings::isBanglaDigitsEnabled, GboardRamblerScriptFixSettings::setBanglaDigitsEnabled);
        addBool("Spoken Bangla ITN (numbers, currency & dates)", "Normalizes spoken Bengali number phrases, taka amounts, percentages, and dates (e.g. \"পাঁচশো টাকা\") into clean numerals while keeping URLs and handles untouched.", RamblerEnhancementsSettings::readBanglaItnEnabled, RamblerEnhancementsSettings::writeBanglaItnEnabled);
        String autoPunctMode = RamblerEnhancementsSettings.readAutoPunctuationMode(this);
        boolean effAutoPunct = RamblerEnhancementsSettings.readAutoPunctuationEnabled(this) && !RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_OFF.equals(autoPunctMode);
        addToggle("Auto-punctuation (smart dari & questions)", "Automatically restores Bengali dari (।) or question marks (?) when a dictated sentence finishes without ending punctuation (skipped in search bars and sensitive fields).", effAutoPunct, checked -> {
            RamblerEnhancementsSettings.writeAutoPunctuationEnabled(this, checked);
            if (checked && RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_OFF.equals(RamblerEnhancementsSettings.readAutoPunctuationMode(this))) RamblerEnhancementsSettings.writeAutoPunctuationMode(this, RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_SMART);
        });
        if (effAutoPunct) addOptRow("Auto-punctuation style", OPT_AUTO_PUNCT, autoPunctMode, "Auto-punctuation style", null, false, chosen -> {
            RamblerEnhancementsSettings.writeAutoPunctuationMode(this, chosen); RamblerEnhancementsSettings.writeAutoPunctuationEnabled(this, !RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_OFF.equals(chosen)); showToast("Auto-punctuation: " + RamblerUiFactory.findOpt(OPT_AUTO_PUNCT, chosen).badge);
        });
        addBool("Also mix Bangla on English (US) keyboard", "Off by default so English (US) stays 100% English / phonetic Latin even when you speak Bangla. Turn ON only if you want English (US) to also convert Bangla into Bengali script.", GboardRamblerLayoutPair::isToggleOn, GboardRamblerLayoutPair::setToggleOn);
        buildVoiceRoutingRows();
        buildBanglaStatus(enabled);
    }

    private void buildVoiceRoutingRows() {
        addSectionHeader("Per-language voice mode (opt-in)");
        boolean offAvail = RamblerEnhancementsSettings.isOfflineVoiceAvailable(this);
        RamblerUiFactory.ChoiceOption[] perLangOpts = voiceModeOverrideOptions(offAvail);
        String global = RamblerUiFactory.findOpt(perLangOpts, RamblerEnhancementsSettings.readVoiceTypingMode(this)).badge;
        addFooterNote("Default follows Gboard → Voice typing (currently " + global + "). Tap a keyboard below to override it. BN • EN is abc → বাংলা.", 0);
        addOptRow("\u09AC\u09BE\u0982\u09B2\u09BE keyboard voice mode", perLangOpts, RamblerEnhancementsSettings.readVoiceModeOverrideBangla(this),
                "\u09AC\u09BE\u0982\u09B2\u09BE voice mode", "Default follows your global Gboard voice mode. Choose another engine only if you want per-language routing.", false,
                chosen -> { RamblerEnhancementsSettings.writeVoiceModeOverrideBangla(this, chosen); showToast("\u09AC\u09BE\u0982\u09B2\u09BE voice: " + RamblerUiFactory.findOpt(perLangOpts, chosen).badge); });
        addOptRow("abc \u2192 \u09AC\u09BE\u0982\u09B2\u09BE keyboard voice mode", perLangOpts, RamblerEnhancementsSettings.readVoiceModeOverrideMixed(this),
                "abc \u2192 \u09AC\u09BE\u0982\u09B2\u09BE voice mode", "Default follows your global Gboard voice mode. Choose another engine only if you want per-language routing.", false,
                chosen -> { RamblerEnhancementsSettings.writeVoiceModeOverrideMixed(this, chosen); showToast("Mixed voice: " + RamblerUiFactory.findOpt(perLangOpts, chosen).badge); });
        addOptRow("English keyboard voice mode", perLangOpts, RamblerEnhancementsSettings.readVoiceModeOverrideEnglish(this),
                "English voice mode", "Default follows your global Gboard voice mode. Choose another engine only if you want per-language routing.", false,
                chosen -> { RamblerEnhancementsSettings.writeVoiceModeOverrideEnglish(this, chosen); showToast("English voice: " + RamblerUiFactory.findOpt(perLangOpts, chosen).badge); });
        if (RamblerEnhancementsSettings.readBanglaKeyboardStandardVoice(this)) {
            addBool("Legacy: Standard voice on Bangla keyboards", "Deprecated shortcut from an earlier preview. Turn off and use the per-language pickers above instead.", RamblerEnhancementsSettings::readBanglaKeyboardStandardVoice, RamblerEnhancementsSettings::writeBanglaKeyboardStandardVoice);
        }
    }

    private void buildBanglaStatus(boolean enabled) {
        addSectionHeader("Status");
        String layers = "Active mode: " + GboardRamblerScriptFix.activeModeSummary() + "\n"
                + (RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT ? "Lite prompt policy: ACTIVE\n" : "Lite prompt policy: not patched\n")
                + (RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC ? "3-Mode Phonetic + Mixed + Context LM engine: ACTIVE\n" + GboardRamblerScriptFix.activeEngineMetricsSummary() + "\n" : "Phonetic engine: not patched\n")
                + "Converted voice commits: " + GboardRamblerScriptFixSettings.getConvertedCount(this);
        addRow("Active Bangla layers", layers, enabled ? "Active" : "Paused", false, null);
        boolean cloudOn = RamblerEnhancementsSettings.readByokCleanupEnabled(this) || RamblerEnhancementsSettings.readDirectAsrEnabled(this);
        addNavRow("Optional Cloud AI (API Key)", "Not needed for offline Bangla. Only open this if you want to plug in your own Gemini or OpenAI/Whisper API key.", cloudOn ? "Active" : "Off", SECTION_AI_ENGINE);
    }

    private static RamblerUiFactory.ChoiceOption[] voiceModeOverrideOptions(boolean offlineAvail) {
        if (offlineAvail) {
            return new RamblerUiFactory.ChoiceOption[]{
                    opt(RamblerEnhancementsSettings.VOICE_MODE_OVERRIDE_DEFAULT, "Default", "Follow global voice typing mode (Default).", "Default (Global mode)", "Uses whichever voice mode you selected in Gboard Voice Typing settings."),
                    opt(RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS, "Rambler+", "Always use Rambler+ on this keyboard.", "Rambler+", "Uses Rambler+ whenever this keyboard is active."),
                    opt(RamblerEnhancementsSettings.VOICE_MODE_STANDARD, "Standard", "Always use Gboard Standard voice on this keyboard.", "Standard", "Uses Google Standard voice typing whenever this keyboard is active."),
                    opt(RamblerEnhancementsSettings.VOICE_MODE_OFFLINE, "Offline", "Always use Offline Voice (Beta) on this keyboard.", "Offline (Beta)", "Uses on-device Offline Voice whenever this keyboard is active.")
            };
        }
        return new RamblerUiFactory.ChoiceOption[]{
                opt(RamblerEnhancementsSettings.VOICE_MODE_OVERRIDE_DEFAULT, "Default", "Follow global voice typing mode (Default).", "Default (Global mode)", "Uses whichever voice mode you selected in Gboard Voice Typing settings."),
                opt(RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS, "Rambler+", "Always use Rambler+ on this keyboard.", "Rambler+", "Uses Rambler+ whenever this keyboard is active."),
                opt(RamblerEnhancementsSettings.VOICE_MODE_STANDARD, "Standard", "Always use Gboard Standard voice on this keyboard.", "Standard", "Uses Google Standard voice typing whenever this keyboard is active.")
        };
    }

    private void buildAiEngineSection() {
        addRow("Offline Bangla is already active", "All built-in Bangla & Bangladeshi speech improvements run offline automatically. You do not need anything on this screen unless you have your own Gemini or OpenAI/Whisper API key.", null, false, null);
        addSectionHeader("AI text polish (optional)");
        boolean byokOn = RamblerEnhancementsSettings.readByokCleanupEnabled(this);
        addToggle("Polish Bangla with AI after typing", "Types offline Bangla immediately, then asks Gemini or OpenAI to fix remaining slips in-place. Skipped in passwords & incognito.",
                byokOn, checked -> { RamblerEnhancementsSettings.writeByokCleanupEnabled(this, checked); if (checked && !RamblerEnhancementsSettings.hasUsableByokConfig(this)) showToast("Paste an API key below to activate AI polish."); });
        if (byokOn) {
            boolean isOpenAi = RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT.equals(RamblerEnhancementsSettings.readByokProvider(this));
            String model = RamblerEnhancementsSettings.readByokModel(this), endpoint = RamblerEnhancementsSettings.readByokEndpoint(this);
            addRow("AI provider", isOpenAi ? "OpenAI-compatible HTTPS API or local loopback server (127.0.0.1)" : "Google Gemini API", isOpenAi ? "OpenAI / Local" : "Gemini", true, () -> {
                String next = isOpenAi ? RamblerByokCleanupEngine.PROVIDER_GEMINI : RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT;
                RamblerEnhancementsSettings.writeByokProvider(this, next); RamblerEnhancementsSettings.writeByokModel(this, ""); showToast("AI provider: " + next); refreshUi();
            });
            addInputRow("Model", "Model name sent to the selected AI provider.", model, "AI model", "e.g. gemini-2.5-flash-lite", model, true, false, val -> { RamblerEnhancementsSettings.writeByokModel(this, val); return true; });
            if (isOpenAi) addInputRow("Endpoint URL", "HTTPS URL (or http://127.0.0.1 for a local server).", endpoint.isEmpty() ? "Default" : endpoint, "Endpoint URL", "https://api.groq.com/openai/v1/chat/completions", endpoint, true, false,
                    val -> saveEndpoint(val, RamblerEnhancementsSettings::writeByokEndpoint, "Only HTTPS or localhost loopback endpoints are allowed."));
            addApiKeyRow("API key", "Saved privately on this device only. Never logged and never exported in backups.", "API key (leave blank to clear)", RamblerEnhancementsSettings.readByokApiKey(this), RamblerEnhancementsSettings::writeByokApiKey, "API key cleared", "API key saved");
        }
        addSectionHeader("Cloud mic on Spacebar hold (optional)");
        boolean directOn = RamblerEnhancementsSettings.readDirectAsrEnabled(this), nativeOk = RamblerDirectAsrModelManager.hasNativeRuntimeSupport(this), sherpaOk = nativeOk && RamblerEnhancementsSettings.isOfflineVoiceAvailable(this);
        addToggle("Use Gemini / Whisper mic on Spacebar hold", "Replaces Gboard / Rambler+ when you long-press Spacebar and sends your voice straight to Gemini or Whisper. Requires an API key.",
                directOn, checked -> { RamblerEnhancementsSettings.writeDirectAsrEnabled(this, checked); if (checked && !RamblerEnhancementsSettings.hasUsableDirectAsrConfig(this)) showToast("Paste an API key below — Spacebar hold uses this service while ON."); });
        if (directOn) {
            String asrMode = RamblerEnhancementsSettings.readDirectAsrMode(this);
            if (!sherpaOk && RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA.equals(asrMode)) { asrMode = RamblerDirectAsrEngine.MODE_GEMINI_AUDIO; RamblerEnhancementsSettings.writeDirectAsrMode(this, asrMode); }
            if (!RamblerEnhancementsSettings.hasUsableDirectAsrConfig(this)) addRow("API key required", "Spacebar hold will not dictate until you paste an API key below (or turn the switch above OFF to use normal Rambler+).", "Action needed", false, null);
            String curMode = asrMode;
            addRow("Audio service", sherpaOk ? "Tap to switch: Gemini Audio, Whisper API, or On-Device Pack." : "Tap to switch between Google Gemini Audio and Whisper API.",
                    RamblerDirectAsrEngine.MODE_WHISPER_API.equals(curMode) ? "Whisper API" : (RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA.equals(curMode) ? "On-Device Pack" : "Gemini Audio"), true, () -> {
                        String next = RamblerDirectAsrEngine.MODE_GEMINI_AUDIO.equals(curMode) ? RamblerDirectAsrEngine.MODE_WHISPER_API
                                : (sherpaOk && RamblerDirectAsrEngine.MODE_WHISPER_API.equals(curMode) ? RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA : RamblerDirectAsrEngine.MODE_GEMINI_AUDIO);
                        RamblerEnhancementsSettings.writeDirectAsrMode(this, next); RamblerEnhancementsSettings.writeDirectAsrModel(this, ""); showToast("Audio service: " + next); refreshUi();
                    });
            if (!RamblerDirectAsrEngine.MODE_ON_DEVICE_SHERPA.equals(curMode)) {
                String m = RamblerEnhancementsSettings.readDirectAsrModel(this), ep = RamblerEnhancementsSettings.readDirectAsrEndpoint(this);
                addInputRow("Audio model", "Model name for voice transcription.", m, "Audio model", "e.g. gemini-2.5-flash or whisper-large-v3-turbo", m, true, false, val -> { RamblerEnhancementsSettings.writeDirectAsrModel(this, val); return true; });
                if (RamblerDirectAsrEngine.MODE_WHISPER_API.equals(curMode)) addInputRow("Whisper API URL", "HTTPS /v1/audio/transcriptions URL.", ep.isEmpty() ? "Default" : ep, "Whisper endpoint URL", RamblerDirectAsrEngine.DEFAULT_WHISPER_ENDPOINT, ep, true, false,
                        val -> saveEndpoint(val, RamblerEnhancementsSettings::writeDirectAsrEndpoint, "Only HTTPS or localhost endpoints are allowed."));
                addApiKeyRow("Audio API key", "Reuses your Gemini key automatically if left blank in Gemini Audio mode. Never backed up.", "Audio API key (blank clears)", RamblerEnhancementsSettings.readDirectAsrApiKey(this), RamblerEnhancementsSettings::writeDirectAsrApiKey, "Audio API key cleared", "Audio API key saved");
            }
        }
        List<RamblerDirectAsrModelManager.ModelPackDescriptor> packs = new ArrayList<>();
        if (RamblerEnhancementsSettings.isOfflineVoiceAvailable(this)) for (RamblerDirectAsrModelManager.ModelPackDescriptor p : RamblerDirectAsrModelManager.getCatalog()) if (RamblerDirectAsrModelManager.isPackInstalled(this, p) || (sherpaOk && p.hasValidSha256())) packs.add(p);
        if (!packs.isEmpty()) {
            addSectionHeader("On-device model packs"); Context appCtx = appContext();
            for (RamblerDirectAsrModelManager.ModelPackDescriptor pack : packs) {
                boolean inst = RamblerDirectAsrModelManager.isPackInstalled(this, pack);
                addRow(pack.displayName, pack.description + " (" + String.format(Locale.US, "%.0f MB", pack.sizeBytes / (1024.0 * 1024.0)) + ")", inst ? "Installed" : "Download", true, () -> {
                    if (inst) showConfirmDialog("Delete model pack?", "Remove " + pack.displayName + " from local storage?", () -> { RamblerDirectAsrModelManager.deletePack(this, pack.id); showToast("Deleted " + pack.displayName); refreshUi(); });
                    else { RamblerDirectAsrModelManager.downloadPackAsync(appCtx, pack, new ModelPackDownloadCallback(appCtx, this)); showToast("Downloading " + pack.displayName + "…"); }
                });
            }
        }
    }

    private void addApiKeyRow(String t, String s, String dt, String cur, BiConsumer<Context, String> w, String cm, String sm) {
        addInputRow(t, s, cur.isEmpty() ? "Not set" : "Saved", dt, "Paste API key", "", true, true, val -> { w.accept(this, val); showToast(val.trim().isEmpty() ? cm : sm); return true; });
    }
    private boolean saveEndpoint(String raw, BiConsumer<Context, String> w, String msg) {
        String tr = raw.trim(); if (!tr.isEmpty() && !RamblerByokCleanupEngine.isAllowedEndpoint(tr)) { showToast(msg); return false; } w.accept(this, raw); return true;
    }

    private void buildDictationBehaviorSection() {
        addSectionHeader("Dictation behavior");
        addOptRow("Standard mode delivery", OPT_STANDARD_DELIVERY, RamblerEnhancementsSettings.readStandardVoiceDeliveryMode(this),
                "Standard mode delivery", null, false, chosen -> {
                    RamblerEnhancementsSettings.writeStandardVoiceDeliveryMode(this, chosen);
                    showToast("Standard delivery: " + RamblerUiFactory.findOpt(OPT_STANDARD_DELIVERY, chosen).badge);
                });
        if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
            addBool("Append-only dictation", "Insert new speech purely at the cursor (with clean spacing) instead of rewriting earlier words. Selecting text still edits normally.", RamblerEnhancementsSettings::readAppendOnly, RamblerEnhancementsSettings::writeAppendOnly);
            addBool("Cursor-aware editing", "Send text after the cursor too and enable selected-text-only spoken edits.", RamblerEnhancementsSettings::readCursorEditingEnabled, RamblerEnhancementsSettings::writeCursorEditingEnabled);
            addBool("Re-select after edit", "Keep edited text highlighted for chained voice edits (off by default so follow-up dictations append cleanly).", RamblerEnhancementsSettings::readReselectAfterEditEnabled, RamblerEnhancementsSettings::writeReselectAfterEditEnabled);
            addBool("Smart cursor after edit", "Place the cursor right after edited words following mid-text voice edits instead of jumping to the end (active on Gboard 18.8+ builds).", RamblerEnhancementsSettings::readSmartCursorAfterEditEnabled, RamblerEnhancementsSettings::writeSmartCursorAfterEditEnabled);
        }
        boolean showPreserve = RamblerDynamicConfig.FEATURE_CURSOR_EDITING || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        if (showPreserve) addBool("Keep transcript on undo", "Let Undo toggle back and forth between \"Full transcript\" and \"Cleaned up\" instead of clearing after one revert.", RamblerEnhancementsSettings::readPreserveTranscriptOnUndoEnabled, RamblerEnhancementsSettings::writePreserveTranscriptOnUndoEnabled);
        if (RamblerDynamicConfig.FEATURE_APP_CONTEXT) addBool("App context", "Share the active app name, input type, and field hint so Rambler adapts tone and formatting.", RamblerEnhancementsSettings::readAppContextEnabled, RamblerEnhancementsSettings::writeAppContextEnabled);
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            addBool("Strip trailing period", "Remove the final period on casual dictations while keeping ellipses (…) and abbreviations (e.g., Dr.). Can also be overridden per app.", RamblerEnhancementsSettings::readStripTrailingPeriod, RamblerEnhancementsSettings::writeStripTrailingPeriod);
            addSectionHeader("Dictation feedback");
            addToggle("Dictation haptics", "Distinct tactile cues for start, stop, cancel, and error/no-text (honors Silent & Do Not Disturb policies).", RamblerEnhancementsSettings.readDictationHapticsEnabled(this), c -> { RamblerEnhancementsSettings.writeDictationHapticsEnabled(this, c); if (c) RamblerDictationHaptics.playListeningCue(this, true); });
            boolean soundsOn = RamblerEnhancementsSettings.readDictationSoundsEnabled(this);
            String style = RamblerEnhancementsSettings.readDictationSoundsStyle(this), vol = RamblerEnhancementsSettings.readDictationSoundsVolume(this);
            addToggle("Dictation sounds", "Replace Gboard's stock mic beep with custom Start & Commit cues (turn off to keep Gboard's original sound; silent on stop or empty results).", soundsOn, c -> {
                RamblerEnhancementsSettings.writeDictationSoundsEnabled(this, c); if (c && !RamblerDictationSounds.previewCue(this, style, vol, RamblerDictationSounds.Cue.START)) showToast("Phone is on Silent/Vibrate — turn up volume or connect earbuds to hear cues.");
            });
            if (soundsOn) {
                addRow("Sound style", RamblerDictationSounds.describeStyle(style), RamblerDictationSounds.displayStyleName(style), true, () -> showDictationSoundsStyleDialog(style));
                RamblerUiFactory.addOptRow(this, contentContainer, "Sound volume", "Relative level scaled by your system UI volume.", RamblerDictationSounds.displayVolumeName(vol),
                        OPT_SOUND_VOLUME, vol, "Dictation sound volume", "Tap a level to preview against your system UI volume.", true, "Done", RamblerDictationSounds::cancelAudition, chosen -> {
                            RamblerEnhancementsSettings.writeDictationSoundsVolume(this, chosen);
                            if (!RamblerDictationSounds.previewCue(this, RamblerEnhancementsSettings.readDictationSoundsStyle(this), chosen, RamblerDictationSounds.Cue.START)) showToast("Phone is on Silent/Vibrate — turn up volume or connect earbuds to audition.");
                        }, this::refreshUi);
                addBool("Headphones & earbuds only", "Play dictation audio cues only when wired, USB, or Bluetooth headphones/earbuds are connected.", RamblerEnhancementsSettings::readDictationSoundsHeadphonesOnly, RamblerEnhancementsSettings::writeDictationSoundsHeadphonesOnly);
            }
        }
        addSectionHeader("Bluetooth earbuds audio");
        String btMode = RamblerEnhancementsSettings.readBluetoothAudioMode(this);
        addOptRow("Bluetooth earbuds mic mode", OPT_BT_MODE, btMode, "Bluetooth earbuds mic mode", "Fix the 2–4 second delay when voice typing with Bluetooth earbuds.", true,
                chosen -> { RamblerEnhancementsSettings.writeBluetoothAudioMode(this, chosen); showToast("Bluetooth audio: " + RamblerUiFactory.findOpt(OPT_BT_MODE, chosen).badge); });
        if (RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(btMode)) {
            int keepWarm = RamblerEnhancementsSettings.readBluetoothScoKeepWarmSec(this);
            RamblerUiFactory.addOptRow(this, contentContainer, "Keep earbuds mic warm", "Keeps Bluetooth SCO ready for " + keepWarm + "s between utterances so follow-up mic taps start in 0ms (auto-releases when keyboard closes).",
                    keepWarm + "s", OPT_BT_WARM, String.valueOf(keepWarm), "Keep earbuds mic warm", "How long to keep Bluetooth SCO ready between consecutive dictations.",
                    true, null, null, chosen -> { try { int s = Integer.parseInt(chosen); RamblerEnhancementsSettings.writeBluetoothScoKeepWarmSec(this, s); showToast("Keep-warm window: " + s + "s"); } catch (NumberFormatException ignored) {} }, this::refreshUi);
        }
        addSectionHeader("Session & reliability");
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            addToggle("Auto parallel retry (flaky networks)", "Buffer PCM audio locally and silently retry dictation in parallel when Wi-Fi or 5G drops instead of failing.",
                    RamblerEnhancementsSettings.readAutoParallelRetryEnabled(this), c -> { RamblerEnhancementsSettings.writeAutoParallelRetryEnabled(this, c); RamblerHiddenFlagOverrideRuntime.setEnabled(this, RamblerFlagRuntime.AUTO_PARALLEL_RETRY_FLAG, c); RamblerFlagRuntime.refreshLiveFlags(); });
            int maxSec = RamblerEnhancementsSettings.readMaxSessionSeconds(this);
            addRow("Max dictation duration", "Override Rambler's session timeout so long voice dumps aren't cut off early (" + RamblerTextPipeline.formatDurationLabel(maxSec) + ").",
                    RamblerTextPipeline.formatDurationBadge(maxSec), true, () -> RamblerProductivityDialogs.showSessionDurationDialog(this, maxSec, chosen -> { RamblerEnhancementsSettings.writeMaxSessionSeconds(this, chosen); showToast("Max dictation duration: " + RamblerTextPipeline.formatDurationLabel(chosen)); refreshUi(); }));
        }
        int autoStop = RamblerEnhancementsSettings.readRamblerAutoStopSeconds(this);
        addRow("Rambler auto-stop (silence timeout)", autoStop <= 0 ? "Keep listening until Gboard's session limit (or tap mic to stop)." : ("Stop Rambler automatically after " + autoStop + "s of silence while keeping dictated text."),
                autoStop <= 0 ? "Off" : (autoStop + "s"), true, () -> RamblerProductivityDialogs.showRamblerAutoStopDialog(this, autoStop, chosen -> { RamblerEnhancementsSettings.writeRamblerAutoStopSeconds(this, chosen); showToast(chosen <= 0 ? "Rambler auto-stop: Off" : ("Rambler auto-stop: " + chosen + "s")); refreshUi(); }));
        addSectionHeader("Quick access");
        addToggle("Draggable toolbar quick-access button", "Adds a draggable \"Rambler\" button in Gboard's 4-dots toolbar menu so you can pin it to the top bar for 1-tap access.",
                RamblerEnhancementsSettings.readToolbarButtonEnabled(this), c -> { RamblerEnhancementsSettings.writeToolbarButtonEnabled(this, c); RamblerToolbarAccessPoint.refreshRegisteredControllers(this); });
        boolean sbEnabled = RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(this);
        addBool("Long-press spacebar for Rambler", "Hold the spacebar stationary to trigger Rambler right under your thumb (sliding on the spacebar still moves the cursor; use the bottom-right keyboard button to switch keyboards).", c -> sbEnabled, RamblerEnhancementsSettings::writeSpacebarLongPressRamblerEnabled);
        if (sbEnabled) addOptRow("Spacebar trigger mode", OPT_SPACEBAR_MODE, RamblerEnhancementsSettings.readSpacebarLongPressMode(this), "Spacebar trigger mode", "Choose how holding the spacebar controls Rambler.", true,
                chosen -> { RamblerEnhancementsSettings.writeSpacebarLongPressMode(this, chosen); showToast("Spacebar mode: " + RamblerUiFactory.findOpt(OPT_SPACEBAR_MODE, chosen).badge); });
        boolean sbSwipe = RamblerEnhancementsSettings.readSpacebarSwipeLanguageEnabled(this);
        addBool("Swipe Spacebar to switch language", "Swipe left or right across the Spacebar to switch keyboard languages (e.g. English ↔ বাংলা ↔ abc→বাং). Replaces Gboard's Spacebar cursor glide while enabled; tap and long-press stay unchanged.", c -> sbSwipe, RamblerEnhancementsSettings::writeSpacebarSwipeLanguageEnabled);
        if (sbSwipe) addOptRow("Spacebar swipe direction", OPT_SPACEBAR_SWIPE, RamblerEnhancementsSettings.readSpacebarSwipeLanguageDirection(this), "Spacebar swipe direction", "Choose how horizontal swipes on the Spacebar cycle languages.", true,
                chosen -> { RamblerEnhancementsSettings.writeSpacebarSwipeLanguageDirection(this, chosen); showToast("Spacebar swipe: " + RamblerUiFactory.findOpt(OPT_SPACEBAR_SWIPE, chosen).badge); });
        if (sbSwipe) addOptRow("Spacebar swipe style", OPT_SPACEBAR_SWIPE_STYLE, RamblerEnhancementsSettings.readSpacebarSwipeLanguageStyle(this), "Spacebar swipe style", "Choose quick short swipes or the full-width Ridmik slide.", true,
                chosen -> { RamblerEnhancementsSettings.writeSpacebarSwipeLanguageStyle(this, chosen); showToast("Spacebar swipe style: " + RamblerUiFactory.findOpt(OPT_SPACEBAR_SWIPE_STYLE, chosen).badge); });
        if (RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS || RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS) {
            addSectionHeader("Rambler UI & live flags");
            for (RamblerHiddenFlagOverrideRuntime.Entry entry : RamblerHiddenFlagOverrideRuntime.voiceEntries()) {
                boolean isPres = RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG.equals(entry.flagName); if (showPreserve && isPres) continue;
                boolean on = isPres ? RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(this) : RamblerHiddenFlagOverrideRuntime.isEnabled(this, entry.flagName, entry.defaultEnabled);
                addToggle(entry.title, entry.summary, on, c -> { if (isPres) RamblerEnhancementsSettings.writePreserveTranscriptOnUndoEnabled(this, c); else { RamblerHiddenFlagOverrideRuntime.setEnabled(this, entry.flagName, c); RamblerFlagRuntime.refreshLiveFlags(); } });
            }
        }
    }

    private void buildDictionaryAndContactsSection() {
        if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) {
            ensureDictWordsLoadedAsync(false); addSectionHeader("Voice dictionary (MUSE_STATS)");
            boolean loaded = dictWordsLoaded; List<String> words = loaded ? cachedDictWords : null; int cnt = words == null ? 0 : words.size();
            if (loaded && cnt > RamblerMuseStatsBridge.MAX_WORDS / 2) addRow(cnt >= RamblerMuseStatsBridge.MAX_WORDS ? "Dictionary is full" : "Dictionary is large",
                    cnt + " words stored (limit " + RamblerMuseStatsBridge.MAX_WORDS + "). Importing a typing dictionary from another keyboard pushes contact names into Rambler and makes dictation return them instead of what you said. Clear it and add words by hand.", String.valueOf(cnt), false, null);
            addBool("Use dictionary words", "Send stored MUSE_STATS biasing words with every Rambler dictation.", RamblerEnhancementsSettings::readUseDictionaryWords, RamblerEnhancementsSettings::writeUseDictionaryWords);
            boolean autoLearn = RamblerEnhancementsSettings.readAutoLearnFixesEnabled(this);
            addBool("Learn from my fixes", "Off by default. Watches how you correct dictated text and, only after the same correction appears twice, adds the corrected word here so Rambler recognises it next time. Never runs in password, PIN or incognito fields, stops at the dictionary limit, and adds at most "
                    + RamblerLearnedFixesTracker.SESSION_MAX_WORDS + " words per dictation session.", c -> autoLearn, RamblerEnhancementsSettings::writeAutoLearnFixesEnabled);
            if (autoLearn) addBool("Show a confirmation when a word is learned", "Briefly shows what was learned, for example: Rambler learned: \u2018heard\u2019 \u2192 \u2018meant\u2019. The words also appear under Stored words above.", RamblerEnhancementsSettings::readAutoLearnToastEnabled, RamblerEnhancementsSettings::writeAutoLearnToastEnabled);
            List<RamblerLearnedFixes.FixRecord> allRecords = RamblerLearnedFixes.readRecords(this);
            if (autoLearn || !allRecords.isEmpty()) RamblerFixAndLearnDialog.addLearnedFixesRow(this, contentContainer, allRecords, autoLearn, this::invalidateDictWordsCacheAndReload, this::refreshUi);
            boolean hasWords = loaded && words != null && !words.isEmpty();
            addRow("Stored words", !loaded ? "Loading stored voice dictionary words…" : (formatDictionaryStatus(words) + (hasWords ? "\nTap to search or remove words." : "")),
                    !loaded ? "…" : (words == null ? "Wait" : Integer.toString(words.size())), hasWords, hasWords ? () -> RamblerProductivityDialogs.showWordBrowserDialog(this, words, (w, onRm) -> runAsync(() -> {
                        boolean ok = RamblerMuseStatsBridge.removeWord(this, w);
                        postUi(() -> { if (ok) { showToast("Removed \"" + w + "\"."); onRm.run(); invalidateDictWordsCacheAndReload(); refreshUi(); } else showToast("Could not remove word."); });
                    })) : null);
            addRow("+ Add words", "Enter names or jargon separated by commas or new lines.", "Add", true, () -> RamblerUiFactory.showTextInputDialog(this, "Add voice dictionary words", "One word/phrase per line or comma-separated.", "", false, false, raw -> {
                LinkedHashSet<String> parsed = RamblerMuseStatsBridge.parseWordList(raw);
                if (parsed.isEmpty()) showToast("No valid words entered."); else runAsync(() -> addWordsToDictionaryOnWorker(parsed, ".", "Dictionary not ready yet. Dictate once first."));
            }));
            addDictionaryActionBar(hasWords);
        }
        if (isSectionAvailable(SECTION_DICTIONARY)) {
            addSectionHeader("Accuracy & matching");
            addBool("Strict name & word guard", "Instructs Gemini to bias toward your voice dictionary and contact names only on an exact phonetic match, preventing hallucinated contact names on ordinary words.", RamblerEnhancementsSettings::readStrictBiasingGuardEnabled, RamblerEnhancementsSettings::writeStrictBiasingGuardEnabled);
            RamblerUiFactory.addToggleRow(this, contentContainer, "Dual-stream phonetic arbitration", "EXPERIMENTAL",
                    "Runs a parallel unbiased recognition stream and grafts dictionary/contact edits only when phonetically confirmed (~2× voice upload bandwidth).",
                    RamblerEnhancementsSettings.readDualStreamArbitrationEnabled(this), c -> { RamblerEnhancementsSettings.writeDualStreamArbitrationEnabled(this, c); refreshUi(); });
        }
        if (RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
            addSectionHeader("Contact names"); boolean granted = RamblerContactsRuntime.hasContactsPermission(this); int seeded = RamblerContactsRuntime.readSeededCount(this);
            addRow("Sync contact names", granted ? ("Permission granted · " + seeded + " synced so far. Tap to add new contacts (up to " + RamblerContactsRuntime.MAX_NAMES + ").")
                    : ("Tap to grant Contacts permission and seed up to " + RamblerContactsRuntime.MAX_NAMES + " contact names into Rambler's voice dictionary."), granted ? (seeded + " synced") : "Grant", true,
                    () -> { if (!RamblerContactsRuntime.hasContactsPermission(this)) requestPermissions(new String[]{Manifest.permission.READ_CONTACTS}, REQ_CONTACTS_PERMISSION); else syncContactsNow(); });
            if (seeded > 0) addRow("Reset sync history", "Clears the local record of already-seeded contacts so removed contacts can be synced again.", "Reset", true,
                    () -> showConfirmDialog("Reset contact sync history?", "Existing words in the dictionary stay, and removed contacts will be eligible to sync again.", () -> { RamblerContactsRuntime.resetSeededMemory(this); showToast("Contact sync history cleared."); refreshUi(); }));
        }
    }

    private void addWordsToDictionaryOnWorker(LinkedHashSet<String> words, String successSuffix, String notReadyMsg) {
        Context appCtx = appContext(); List<String> before = RamblerMuseStatsBridge.readWords(appCtx); int beforeCnt = before == null ? 0 : before.size();
        boolean ok = RamblerMuseStatsBridge.addWords(appCtx, words), atCeiling = !ok && RamblerMuseStatsBridge.isAtCeiling(appCtx);
        int delta = ok ? Math.max(0, (RamblerMuseStatsBridge.readWords(appCtx) != null ? RamblerMuseStatsBridge.readWords(appCtx).size() : beforeCnt + words.size()) - beforeCnt) : 0;
        postUi(() -> { showToast(ok ? ("Added " + delta + " word(s)" + successSuffix) : (atCeiling ? "Dictionary is full (500-word limit)." : notReadyMsg)); if (ok) invalidateDictWordsCacheAndReload(); refreshUi(); });
    }
    private void launchSafDoc(Intent intent, int reqCode, String failToast) { try { startActivityForResult(intent, reqCode); } catch (Throwable err) { Log.w(TAG, "SAF picker failed", err); if (reqCode == REQ_EXPORT_WORDS) pendingExportKind = null; showToast(failToast); } }
    private void addDictionaryActionBar(boolean hasWords) {
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(this); LinearLayout bar = RamblerUiFactory.rowCenter(this);
        bar.addView(dictChip(pal, "Import (.txt)", true, () -> launchSafDoc(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("text/*"), REQ_IMPORT_WORDS, "Could not open file picker.")), RamblerUiFactory.weight1(this, 0, 8));
        bar.addView(dictChip(pal, "Export (.txt)", hasWords, () -> {
            List<String> w = cachedDictWords; if (!dictWordsLoaded || w == null) { showToast("Dictionary not ready yet. Dictate once first."); return; } if (w.isEmpty()) { showToast("Voice dictionary is empty."); return; }
            pendingExportKind = EXPORT_KIND_WORDS; launchSafDoc(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("text/plain").putExtra(Intent.EXTRA_TITLE, EXPORT_FILE_NAME), REQ_EXPORT_WORDS, "Could not open save dialog.");
        }), RamblerUiFactory.weight1(this, 0, 8));
        bar.addView(dictChip(pal, "Clear all", hasWords, () -> showConfirmDialog("Clear all voice dictionary words?", "This removes all words from Rambler's MUSE_STATS list.",
                () -> runAsync(() -> { RamblerLearnedFixes.clearAll(this); boolean ok = RamblerMuseStatsBridge.clearAllWords(this); postUi(() -> { showToast(ok ? "Cleared Rambler voice dictionary." : "Dictionary not ready yet."); if (ok) invalidateDictWordsCacheAndReload(); refreshUi(); }); }))), RamblerUiFactory.weight1());
        contentContainer.addView(bar, RamblerUiFactory.matchWrap(this, 0, 9));
    }
    private TextView dictChip(RamblerWaveformDialogs.Palette pal, String label, boolean enabled, Runnable onClick) {
        TextView btn = RamblerUiFactory.actionChip(this, pal, label, pal.surface, enabled ? pal.accent : pal.secondary, pal.stroke, 14, 10, 12, enabled, onClick);
        btn.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13f); btn.setAlpha(enabled ? 1.0f : 0.5f); return btn;
    }

    private void buildHistorySection() {
        int savedCount = RamblerTextPipeline.readHistory(this).size();
        contentContainer.addView(RamblerStatsCardView.buildCard(this, false, null, this::refreshUi), RamblerUiFactory.matchWrap(this, 0, 10));
        addBool("Track local dictation stats", "Counts words, sessions, WPM, cloud latency, and time saved privately on device (no dictated text stored).", RamblerEnhancementsSettings::readStatsEnabled, RamblerEnhancementsSettings::writeStatsEnabled);
        addSectionHeader("Recent dictations");
        addBool("Keep local dictation history", "Privately stores your last " + RamblerTextPipeline.MAX_HISTORY_ENTRIES + " Rambler dictations on device (excluded from JSON backups).", RamblerEnhancementsSettings::readHistoryEnabled, RamblerEnhancementsSettings::writeHistoryEnabled);
        addNavRow("View dictation history", savedCount == 0 ? "No dictations saved yet. Tap to open history." : "Tap to browse, search, copy, or delete your saved local dictations.", savedCount == 0 ? "Empty" : (savedCount + " saved"), SECTION_HISTORY_LIST);
    }

    private void buildPersonalizedStripSection() {
        addSectionHeader("Saved Strip Entries Manager"); List<RamblerAtMentionStore.Entry> entries = RamblerAtMentionStore.readEntries(this);
        int total = entries.size(), pinned = 0, snip = 0, cmd = 0, hash = 0, ment = 0, mail = 0;
        for (RamblerAtMentionStore.Entry e : entries) {
            if (e == null || e.token == null || e.token.isEmpty()) continue;
            if (e.pinned) pinned++; if (e.isSlashSnippet()) snip++; else if (e.token.startsWith("/")) cmd++;
            if (e.token.startsWith("#")) hash++; else if (e.token.startsWith("@")) ment++; else if (!e.token.startsWith("/")) mail++;
        }
        StringBuilder sb = new StringBuilder().append(total).append(" saved · ").append(pinned).append(" pinned · ").append(snip).append(" /snippets · ").append(cmd).append(" /commands\n").append(ment).append(" @mentions · ").append(hash).append(" #hashtags · ").append(mail).append(" emails/numbers");
        if (total > 0) { sb.append("\nRecent: "); for (int i = 0, shown = 0, lim = Math.min(total, PREVIEW_WORD_LIMIT); i < total && shown < lim; i++) { RamblerAtMentionStore.Entry e = entries.get(i); if (e != null && e.token != null && !e.token.isEmpty()) sb.append(shown++ > 0 ? ", " : "").append(e.pinned ? ("★" + e.token) : e.token); } if (total > PREVIEW_WORD_LIMIT) sb.append(" (+").append(total - PREVIEW_WORD_LIMIT).append(" more)"); }
        addRow("Saved strip entries", sb.toString(), total + " saved", false, null);
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(this);
        TextView cta = RamblerUiFactory.text(this, "Open full Strip Manager (search, pin, /snippets, bulk delete)", 15f, pal.accent, true);
        cta.setGravity(Gravity.CENTER); cta.setPadding(dp(16), dp(14), dp(16), dp(14)); cta.setBackground(RamblerWaveformDialogs.tileBackground(this, true)); cta.setClickable(true); cta.setFocusable(true);
        cta.setOnClickListener(v -> { if (!RamblerUiFactory.isUsable(this)) return; dismissStripManagerDialog(); activeStripManagerDialog = RamblerStripManagerDialog.show(this, this::refreshUi, () -> activeStripManagerDialog = null); });
        contentContainer.addView(cta, RamblerUiFactory.matchWrap(this, 0, 10));
        addFooterNote("Master switches & quick-add live in Patches → Keyboard → Personalized Strip (@, /, #, Emails)", 2);
    }

    private void ensureDictWordsLoadedAsync(boolean forceRefresh) {
        if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) return;
        if (loadingDictWords) { if (forceRefresh) dictWordsReloadPending = true; return; }
        if (dictWordsLoaded && !forceRefresh) return;
        loadingDictWords = true; dictWordsReloadPending = false; Context appCtx = appContext();
        runAsync(() -> {
            List<String> loaded = null; try { List<String> raw = RamblerMuseStatsBridge.readWords(appCtx); loaded = raw == null ? null : Collections.unmodifiableList(new ArrayList<>(raw)); } catch (Throwable ignored) {}
            cachedDictWords = loaded; dictWordsLoaded = true; loadingDictWords = false; boolean more = dictWordsReloadPending; dictWordsReloadPending = false;
            postUi(() -> { if (more) ensureDictWordsLoadedAsync(true); else if (activeSection == null || SECTION_DICTIONARY.equals(activeSection)) refreshUi(); });
        });
    }
    private void invalidateDictWordsCacheAndReload() { dictWordsLoaded = false; ensureDictWordsLoadedAsync(true); }
    interface InstalledAppsCallback { void onReady(List<RamblerCustomInstructionRules.AppEntry> apps, Map<String, String> labels); }
    private static final class PendingInstalledAppsRequest { final String expectedSection; final InstalledAppsCallback callback; PendingInstalledAppsRequest(String s, InstalledAppsCallback cb) { expectedSection = s; callback = cb; } }
    private static final class ModelPackDownloadCallback implements RamblerDirectAsrModelManager.DownloadCallback {
        private final Context appCtx; private final WeakReference<RamblerEnhancementsActivity> activityRef; private final Handler mainHandler = new Handler(Looper.getMainLooper()); private int lastBucket = -1;
        ModelPackDownloadCallback(Context appCtx, RamblerEnhancementsActivity activity) { this.appCtx = appCtx; this.activityRef = new WeakReference<>(activity); }
        @Override public void onProgress(RamblerDirectAsrModelManager.DownloadProgressSnapshot s) { int b = s == null ? -1 : s.percent / 10; if (b != lastBucket) { lastBucket = b; post(RamblerEnhancementsActivity::refreshUi); } }
        @Override public void onCompleted(RamblerDirectAsrModelManager.ModelPackDescriptor p, File d, String sha) { RamblerEnhancementsSettings.writeDirectAsrPackId(appCtx, p.id); post(a -> { a.showToast("Installed " + p.displayName); a.refreshUi(); }); }
        @Override public void onError(String packId, String msg) { post(a -> { a.showToast("Download failed: " + msg); a.refreshUi(); }); }
        private void post(Consumer<RamblerEnhancementsActivity> act) { mainHandler.post(() -> { RamblerEnhancementsActivity a = activityRef.get(); if (RamblerUiFactory.isUsable(a)) act.accept(a); }); }
    }
    private void ensureInstalledAppsLoadedAsync() { if (installedAppsCache == null) { refreshUiAfterInstalledAppsLoad = true; startInstalledAppsScanIfNeeded(); } }
    void withInstalledApps(InstalledAppsCallback callback) {
        if (callback == null || !RamblerUiFactory.isUsable(this)) return;
        List<RamblerCustomInstructionRules.AppEntry> apps = installedAppsCache; Map<String, String> labels = packageLabelCache;
        if (apps != null && labels != null) { if (isActivityResumed) callback.onReady(apps, labels); return; }
        pendingInstalledAppsRequests.add(new PendingInstalledAppsRequest(activeSection, callback));
        if (!loadingInstalledApps) showToast("Loading installed apps…");
        startInstalledAppsScanIfNeeded();
    }
    private void startInstalledAppsScanIfNeeded() {
        if (loadingInstalledApps) return; loadingInstalledApps = true; Context appCtx = appContext();
        runAsync(() -> {
            List<RamblerCustomInstructionRules.AppEntry> apps = RamblerCustomInstructionRules.loadInstalledLauncherApps(appCtx);
            Map<String, String> labels = new HashMap<>(); for (RamblerCustomInstructionRules.AppEntry e : apps) labels.put(e.packageName, e.label);
            installedAppsCache = apps; packageLabelCache = labels; loadingInstalledApps = false;
            postUi(() -> {
                List<PendingInstalledAppsRequest> reqs = new ArrayList<>(pendingInstalledAppsRequests); pendingInstalledAppsRequests.clear();
                boolean ref = refreshUiAfterInstalledAppsLoad; refreshUiAfterInstalledAppsLoad = false;
                if (ref) { if (SECTION_HISTORY_LIST.equals(activeSection) && historyListRefreshCallback != null) historyListRefreshCallback.run(); else refreshUi(); }
                for (PendingInstalledAppsRequest r : reqs) if (isActivityResumed && Objects.equals(activeSection, r.expectedSection)) r.callback.onReady(apps, labels);
            });
        });
    }
    private void syncContactsNow() {
        RamblerContactsRuntime.syncNowAsync(this, result -> postUi(() -> {
            showToast(switch (result.getStatus()) {
                case ADDED -> { invalidateDictWordsCacheAndReload(); yield "Synced " + result.getAddedCount() + " contact names."; }
                case UP_TO_DATE -> "Contact names are already up to date.";
                case NO_PERMISSION -> "Contacts permission not granted.";
                case STORE_NOT_READY -> "Rambler dictionary isn't ready yet. Dictate once and try again.";
                case BUSY -> "Contact sync is already running.";
                default -> "Contact sync failed.";
            }); refreshUi();
        }));
    }
    private void showDictationSoundsStyleDialog(String currentStyle) {
        String[] values = {RamblerEnhancementsSettings.SOUND_STYLE_SOFT, RamblerEnhancementsSettings.SOUND_STYLE_CLICK, RamblerEnhancementsSettings.SOUND_STYLE_WOOD, RamblerEnhancementsSettings.SOUND_STYLE_THOCK, RamblerEnhancementsSettings.SOUND_STYLE_CLASSIC};
        String[] titles = new String[values.length], descs = new String[values.length];
        for (int i = 0; i < values.length; i++) { titles[i] = RamblerDictationSounds.displayStyleName(values[i]); descs[i] = RamblerDictationSounds.describeStyle(values[i]); }
        RamblerUiFactory.showStyledChoiceDialog(this, "Dictation sound style", "Tap any style to audition Start \u2192 Commit.",
                values, titles, descs, currentStyle, false, "Done", RamblerDictationSounds::cancelAudition, chosen -> {
                    RamblerEnhancementsSettings.writeDictationSoundsStyle(this, chosen);
                    if (!RamblerDictationSounds.auditionStyle(this, chosen, RamblerEnhancementsSettings.readDictationSoundsVolume(this))) showToast("Phone is on Silent/Vibrate — turn up volume or connect earbuds to audition.");
                    refreshUi();
                });
    }

    private void postUi(Runnable action) { mainHandler.post(() -> { if (RamblerUiFactory.isUsable(this)) action.run(); }); }
    private void addSectionHeader(String t) { RamblerUiFactory.addSectionHeader(this, contentContainer, t, RamblerUiFactory.palette(this)); }
    private void addRow(String t, String s, String b, boolean click, Runnable onClick) { RamblerUiFactory.addSettingsRow(this, contentContainer, t, s, b, click, onClick); }
    private void addNavRow(String t, String s, String b, String sec) { addRow(t, s, b, true, () -> openSection(sec)); }
    private void addToggle(String t, String s, boolean checked, Consumer<Boolean> w) { RamblerUiFactory.addToggleRow(this, contentContainer, t, null, s, checked, v -> { w.accept(v); refreshUi(); }); }
    private void addBool(String t, String s, Predicate<Context> r, BiConsumer<Context, Boolean> w) { RamblerUiFactory.addBool(this, contentContainer, t, s, r, w, this::refreshUi); }
    private void addOptRow(String t, RamblerUiFactory.ChoiceOption[] opts, String cur, String dt, String cap, boolean styled, Consumer<String> onPick) { RamblerUiFactory.addOptRow(this, contentContainer, t, opts, cur, dt, cap, styled, onPick, this::refreshUi); }
    private void addInputRow(String t, String s, String b, String dt, String h, String init, boolean single, boolean sec, Predicate<String> onSave) { addRow(t, s, b, true, () -> RamblerUiFactory.showTextInputDialog(this, dt, h, init, single, sec, val -> { if (onSave.test(val)) refreshUi(); })); }
    private void addFooterNote(String t, int topDp) { RamblerUiFactory.addFooterNote(this, contentContainer, t, topDp); }
    private void showConfirmDialog(String t, String m, Runnable onConfirm) { RamblerUiFactory.showConfirm(this, t, m, "Confirm", onConfirm); }
    private Context appContext() { return getApplicationContext() != null ? getApplicationContext() : this; }
    private static String plural(int c, String s, String p) { return RamblerUiFactory.plural(c, s, p); }
    private String formatDictionaryStatus(List<String> words) {
        if (words == null) return "Store not ready yet — dictate once with Rambler to initialize MUSE_STATS.";
        if (words.isEmpty()) return "0 words stored.";
        int shown = Math.min(words.size(), PREVIEW_WORD_LIMIT);
        return words.size() + " word(s): " + String.join(", ", words.subList(0, shown)) + (words.size() > shown ? (" (+" + (words.size() - shown) + " more)") : "");
    }
    static BoundedReadResult readBoundedUtf8(InputStream in, int maxBytes) {
        if (in == null) return new BoundedReadResult("", false, true);
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream(); byte[] buf = new byte[4096];
            for (int total = 0, read; (read = in.read(buf)) != -1; ) { if ((total += read) > maxBytes) return new BoundedReadResult("", true, false); out.write(buf, 0, read); }
            return new BoundedReadResult(new String(out.toByteArray(), StandardCharsets.UTF_8), false, false);
        } catch (Throwable err) { Log.w(TAG, "Failed to read imported file", err); return new BoundedReadResult("", false, true); }
    }
    private BoundedReadResult readTextFromUri(Uri uri) { try (InputStream in = getContentResolver().openInputStream(uri)) { return readBoundedUtf8(in, MAX_SAF_READ_BYTES); } catch (Throwable err) { Log.w(TAG, "Failed to read imported file", err); return new BoundedReadResult("", false, true); } }
    private boolean writeTextToUri(Uri uri, String content) { try (OutputStream out = getContentResolver().openOutputStream(uri)) { if (out == null) return false; out.write(content.getBytes(StandardCharsets.UTF_8)); out.flush(); return true; } catch (Throwable err) { Log.w(TAG, "Failed to export file", err); return false; } }
    private void maybeRunOfflineSelfTest(Intent intent) {
        if (intent == null || !RamblerEnhancementsSettings.isOfflineVoiceAvailable(this)) return;
        if (!intent.hasExtra(EXTRA_OFFLINE_SELFTEST_OUT) && !intent.hasExtra(EXTRA_OFFLINE_SELFTEST_WAV)) return;
        String wavRel = intent.getStringExtra(EXTRA_OFFLINE_SELFTEST_WAV), engine = intent.getStringExtra(EXTRA_OFFLINE_SELFTEST_ENGINE),
                lang = intent.getStringExtra(EXTRA_OFFLINE_SELFTEST_LANG), trSrc = intent.getStringExtra(EXTRA_OFFLINE_SELFTEST_TRANSLATE_SRC),
                trDst = intent.getStringExtra(EXTRA_OFFLINE_SELFTEST_TRANSLATE_DST), outRel = intent.getStringExtra(EXTRA_OFFLINE_SELFTEST_OUT);
        intent.removeExtra(EXTRA_OFFLINE_SELFTEST_WAV); intent.removeExtra(EXTRA_OFFLINE_SELFTEST_ENGINE);
        intent.removeExtra(EXTRA_OFFLINE_SELFTEST_LANG); intent.removeExtra(EXTRA_OFFLINE_SELFTEST_TRANSLATE_SRC);
        intent.removeExtra(EXTRA_OFFLINE_SELFTEST_TRANSLATE_DST); intent.removeExtra(EXTRA_OFFLINE_SELFTEST_OUT);
        Context appCtx = appContext();
        Thread t = new Thread(() -> runOfflineSelfTestSync(appCtx, wavRel, engine, lang, trSrc, trDst, outRel), "rambler-offline-selftest");
        t.setDaemon(true); t.start();
    }

    static File resolveConfinedFile(File rootDir, String relPath) throws IOException {
        if (rootDir == null || relPath == null || relPath.indexOf('\0') >= 0) throw new IOException("Invalid path.");
        String rel = relPath.trim();
        if (rel.isEmpty() || rel.startsWith("/") || rel.startsWith("\\") || new File(rel).isAbsolute()) throw new IOException("Path must be relative to filesDir.");
        for (String seg : rel.split("[/\\\\]")) if ("..".equals(seg)) throw new IOException("Parent traversal is not allowed.");
        String rootCanon = rootDir.getCanonicalPath();
        String prefix = rootCanon.endsWith(File.separator) ? rootCanon : (rootCanon + File.separator);
        File targetCanon = new File(rootDir, rel).getCanonicalFile();
        if (!targetCanon.getPath().startsWith(prefix)) throw new IOException("Path escapes filesDir.");
        return targetCanon;
    }

    static short[] parseWavPcm16(byte[] wavBytes) throws IOException {
        if (wavBytes == null || wavBytes.length < 12) throw new IOException("WAV too short.");
        if (!matchAscii(wavBytes, 0, "RIFF") || !matchAscii(wavBytes, 8, "WAVE")) throw new IOException("Invalid RIFF/WAVE header.");
        boolean sawFmt = false, sawData = false;
        int pcmStart = 0, pcmLen = 0;
        long offset = 12L;
        while (offset + 8L <= wavBytes.length) {
            int hdr = (int) offset;
            String id = new String(wavBytes, hdr, 4, StandardCharsets.US_ASCII);
            long chunkSize = readLeInt(wavBytes, hdr + 4) & 0xFFFFFFFFL;
            long dataStart = offset + 8L;
            if (dataStart + chunkSize > wavBytes.length) throw new IOException("Truncated WAV chunk: " + id);
            if ("fmt ".equals(id)) {
                if (chunkSize < 16L) throw new IOException("WAV fmt chunk too small.");
                int p = (int) dataStart;
                int audioFormat = readLeShort(wavBytes, p) & 0xFFFF;
                int channels = readLeShort(wavBytes, p + 2) & 0xFFFF;
                int sampleRate = readLeInt(wavBytes, p + 4);
                int bitsPerSample = readLeShort(wavBytes, p + 14) & 0xFFFF;
                if (audioFormat != 1 || channels != 1 || sampleRate != 16000 || bitsPerSample != 16)
                    throw new IOException("Unsupported WAV format: fmt=" + audioFormat + " ch=" + channels + " sr=" + sampleRate + " bps=" + bitsPerSample);
                sawFmt = true;
            } else if ("data".equals(id) && !sawData) {
                if ((chunkSize & 1L) != 0L) throw new IOException("Odd PCM16 data chunk size.");
                pcmStart = (int) dataStart; pcmLen = (int) chunkSize; sawData = true;
            }
            if (sawFmt && sawData) break;
            offset = dataStart + chunkSize + (chunkSize & 1L);
        }
        if (!sawFmt) throw new IOException("Missing WAV fmt chunk.");
        if (!sawData) throw new IOException("Missing WAV data chunk.");
        short[] samples = new short[pcmLen / 2];
        for (int i = 0; i < samples.length; i++) samples[i] = readLeShort(wavBytes, pcmStart + (i << 1));
        return samples;
    }

    static JSONObject runOfflineSelfTestSync(Context ctx, String wavRel, String engine, String lang, String trSrc, String trDst, String outRel) {
        Context appCtx = ctx == null ? null : (ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx);
        HexOfflineSettings.Snapshot cfg = HexOfflineSettings.snapshot(appCtx);
        String effEngine = (engine != null && !engine.trim().isEmpty()) ? engine.trim() : cfg.engine;
        String rawLang = lang == null ? "" : lang.trim();
        boolean overrideKb = "bn-mix".equalsIgnoreCase(rawLang) || "bn-dual".equalsIgnoreCase(rawLang);
        int layout = overrideKb ? ("bn-mix".equalsIgnoreCase(rawLang) ? 2 : 1)
                : com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix.currentLayout3();
        String effLang = overrideKb ? "bn" : (!rawLang.isEmpty() ? HexOfflineSettings.normalizeLanguage(rawLang) : cfg.language);
        JSONObject ping = new JSONObject();
        String packId = "", rawTranscript = "", formattedTranscript = "", translatedText = "", errMsg = "";
        int sampleCount = 0; long asrMs = 0L, translateMs = 0L; boolean ok = false;
        File outFile = null;
        try {
            if (appCtx == null) throw new IllegalStateException("Context is null.");
            File filesDir = appCtx.getFilesDir();
            String safeOut = (outRel == null || outRel.trim().isEmpty()) ? "offline-selftest-result.json" : outRel;
            outFile = resolveConfinedFile(filesDir, safeOut);
            try {
                String pingRaw = RamblerOfflineVoiceBackendClient.getInstance().pingIsolatedService(appCtx);
                ping = (pingRaw != null && pingRaw.trim().startsWith("{")) ? new JSONObject(pingRaw) : new JSONObject().put("raw", pingRaw == null ? "" : pingRaw);
            } catch (Throwable pt) {
                errMsg = safeSelfTestError(pt);
                try { ping.put("ok", false).put("error", errMsg); } catch (Throwable ignored) {}
            }
            if (wavRel != null && !wavRel.trim().isEmpty()) {
                File wavFile = resolveConfinedFile(filesDir, wavRel);
                if (!wavFile.isFile()) throw new FileNotFoundException("WAV not found in filesDir: " + wavFile.getName());
                short[] pcm = parseWavPcm16(readFileBytesBounded(wavFile, 16 * 1024 * 1024));
                sampleCount = pcm.length;
                RamblerDirectAsrModelManager.ModelPackDescriptor pack = RamblerOfflineModelCatalog.resolveInstalledPackFor(appCtx, effEngine, effLang);
                if (pack != null) packId = pack.id;
                long t0 = SystemClock.uptimeMillis();
                String raw = RamblerOfflineVoiceBackendClient.getInstance().transcribeFinal(appCtx, pcm, pcm.length, effEngine, effLang, layout);
                asrMs = Math.max(0L, SystemClock.uptimeMillis() - t0);
                rawTranscript = raw == null ? "" : raw;
                boolean explicitTranslate = trDst != null && !trDst.trim().isEmpty();
                formattedTranscript = rawTranscript.isEmpty() ? "" : RamblerOfflineVoiceController
                        .formatOfflineTranscript(appCtx, null, cfg, effLang, rawTranscript, !explicitTranslate, layout).formattedText;
                if (explicitTranslate) {
                    String src = (trSrc != null && !trSrc.trim().isEmpty()) ? trSrc.trim() : effLang;
                    String trIn = !formattedTranscript.isEmpty() ? formattedTranscript : rawTranscript;
                    if (!trIn.isEmpty()) {
                        long tr0 = SystemClock.uptimeMillis();
                        String tr = RamblerOfflineVoiceBackendClient.getInstance().translate(appCtx, trIn, src, trDst.trim());
                        translateMs = Math.max(0L, SystemClock.uptimeMillis() - tr0);
                        translatedText = tr == null ? "" : tr;
                    }
                }
            }
            ok = errMsg.isEmpty() && ping.optBoolean("ok", false);
        } catch (Throwable err) {
            errMsg = errMsg.isEmpty() ? safeSelfTestError(err) : (errMsg + "; " + safeSelfTestError(err));
            ok = false;
        }
        JSONObject result = new JSONObject();
        try {
            result.put("ok", ok).put("ping", ping).put("packId", packId).put("engine", effEngine)
                    .put("language", effLang).put("sampleCount", sampleCount).put("asrMs", asrMs)
                    .put("rawTranscript", rawTranscript).put("formattedTranscript", formattedTranscript)
                    .put("translatedText", translatedText).put("translateMs", translateMs).put("error", errMsg);
        } catch (Throwable ignored) {}
        if (outFile != null) RamblerIo.writeAtomicUtf8(outFile, result.toString());
        Log.i(TAG, "Offline self-test finished: ok=" + ok + " pack=" + packId + " error=" + errMsg);
        return result;
    }

    private void maybeRunLlmSelfTest(Intent intent) {
        if (intent == null) return;
        if (!intent.hasExtra(EXTRA_SELFTEST_LLM_PACK) && !intent.hasExtra(EXTRA_SELFTEST_LLM_MODE)
                && !intent.hasExtra(EXTRA_SELFTEST_LLM_TEXT) && !intent.hasExtra(EXTRA_SELFTEST_LLM_CONTEXT)
                && !intent.hasExtra(EXTRA_SELFTEST_CHECK_CONTEXT_SERVICES)) return;
        String packId = intent.getStringExtra(EXTRA_SELFTEST_LLM_PACK), mode = intent.getStringExtra(EXTRA_SELFTEST_LLM_MODE),
                text = intent.getStringExtra(EXTRA_SELFTEST_LLM_TEXT), ctxText = intent.getStringExtra(EXTRA_SELFTEST_LLM_CONTEXT);
        Bundle extras = intent.getExtras();
        Object rawTarget = extras != null ? extras.get(EXTRA_SELFTEST_CHECK_CONTEXT_SERVICES) : null;
        String targetPkg = (rawTarget instanceof String s) ? s.trim() : "";
        intent.removeExtra(EXTRA_SELFTEST_LLM_PACK); intent.removeExtra(EXTRA_SELFTEST_LLM_MODE);
        intent.removeExtra(EXTRA_SELFTEST_LLM_TEXT); intent.removeExtra(EXTRA_SELFTEST_LLM_CONTEXT);
        intent.removeExtra(EXTRA_SELFTEST_CHECK_CONTEXT_SERVICES);
        Context appCtx = appContext();
        Thread t = new Thread(() -> runLlmSelfTestSync(appCtx, packId, mode, text, ctxText, targetPkg), "rambler-llm-selftest");
        t.setDaemon(true); t.start();
    }

    static JSONObject runLlmSelfTestSync(Context ctx, String packId, String mode, String text, String contextText, String targetPkg) {
        Context appCtx = ctx == null ? null : (ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx);
        String effPack = packId == null ? "" : packId.trim(), effMode = mode == null ? "" : mode.trim(),
                effText = text == null ? "" : text, effCtx = contextText == null ? "" : contextText,
                effPkg = targetPkg == null ? "" : targetPkg.trim();
        boolean ok = false, usedLlm = false, hexLlmAvailable = false, hexLlmLoaded = false, notifGranted = false, a11yGranted = false;
        String output = "", errMsg = "", notifContext = "", screenContext = "";
        long t0 = SystemClock.uptimeMillis(), elapsedMs = 0L;
        try {
            if (appCtx == null) throw new IllegalStateException("Context is null.");
            hexLlmAvailable = RamblerOfflineNativeLoader.hasHexLlmAsset(appCtx);
            hexLlmLoaded = RamblerOfflineNativeLoader.isHexLlmLoaded();
            notifGranted = RamblerBanglaNotificationListenerService.isSystemPermissionGranted(appCtx);
            a11yGranted = RamblerBanglaContextAccessibilityService.isSystemPermissionGranted(appCtx);
            if (!effPkg.isEmpty()) {
                notifContext = RamblerBanglaNotificationListenerService.getRecentIncomingMessage(appCtx, effPkg);
                screenContext = RamblerBanglaContextAccessibilityService.getVisibleAppContext(appCtx, effPkg);
            }
            if (!effPack.isEmpty() || !effMode.isEmpty() || !effText.isEmpty()) {
                if (!effPack.isEmpty() && (effMode.isEmpty() || "raw".equalsIgnoreCase(effMode))) {
                    RamblerDirectAsrModelManager.ModelPackDescriptor resolved = RamblerOfflineModelCatalog.resolveInstalledLlmPack(appCtx, effPack);
                    String useId = resolved != null ? resolved.id : effPack;
                    String prompt = !effCtx.isEmpty() ? ("Context: " + effCtx + "\n" + effText) : effText;
                    String gen = RamblerOfflineVoiceBackendClient.generateLlm(appCtx, useId, "You are a concise Bangla writing assistant.", prompt, 128, 0.3f);
                    output = gen == null ? "" : gen.trim();
                    usedLlm = !output.isEmpty();
                    ok = usedLlm;
                    if (!ok) errMsg = "Empty LLM output.";
                } else if ("reply".equalsIgnoreCase(effMode) || "smart_reply".equalsIgnoreCase(effMode)) {
                    String incoming = !effCtx.isEmpty() ? effCtx : effText;
                    CountDownLatch latch = new CountDownLatch(1);
                    String[] outHolder = {""};
                    RamblerBanglaSmartReplyEngine.generateRepliesWithOptionalLlm(appCtx, incoming, list -> {
                        JSONArray arr = new JSONArray();
                        if (list != null) for (RamblerBanglaSmartReplyEngine.ReplySuggestion r : list) if (r != null && r.replyText != null) arr.put(r.replyText);
                        outHolder[0] = arr.toString();
                        latch.countDown();
                    });
                    boolean done = latch.await(60L, TimeUnit.SECONDS);
                    output = outHolder[0];
                    hexLlmLoaded = RamblerOfflineNativeLoader.isHexLlmLoaded();
                    ok = done && !output.isEmpty();
                    if (!done) errMsg = "Timed out waiting for smart reply result.";
                } else {
                    String rwMode = effMode.isEmpty() ? RamblerBanglaRewriteEngine.MODE_PROOFREAD : effMode;
                    if (!effPack.isEmpty() && hexLlmAvailable) {
                        RamblerDirectAsrModelManager.ModelPackDescriptor resolved = RamblerOfflineModelCatalog.resolveInstalledLlmPack(appCtx, effPack);
                        if (resolved != null) {
                            String sys = "You are a concise Bangla writing assistant. Reply ONLY in natural Bengali (\u09AC\u09BE\u0982\u09B2\u09BE) script for mode '" + rwMode + "' without explanation.";
                            String prompt = !effCtx.isEmpty() ? ("Context: " + effCtx + "\nInput: " + effText) : effText;
                            int selftestMaxTok = 64;
                            try {
                                String gen = RamblerOfflineVoiceBackendClient.generateLlm(appCtx, resolved.id, sys, prompt, selftestMaxTok, 0.3f);
                                if (gen != null && !gen.trim().isEmpty()) { output = gen.trim(); usedLlm = true; ok = true; }
                            } catch (Throwable llmErr) { errMsg = safeSelfTestError(llmErr); }
                        }
                    }
                    if (!usedLlm && effPack.isEmpty()) {
                        CountDownLatch latch = new CountDownLatch(1);
                        RamblerBanglaRewriteEngine.RewriteResult[] resHolder = new RamblerBanglaRewriteEngine.RewriteResult[1];
                        RamblerBanglaRewriteEngine.rewriteWithOptionalLlm(appCtx, effText, effCtx, rwMode, r -> { resHolder[0] = r; latch.countDown(); });
                        boolean done = latch.await(60L, TimeUnit.SECONDS);
                        if (done && resHolder[0] != null) {
                            output = resHolder[0].rewritten;
                            usedLlm = resHolder[0].usedLlm;
                            ok = true;
                        } else if (errMsg.isEmpty()) errMsg = done ? "Null rewrite result." : "Timed out waiting for rewrite result.";
                    }
                }
                hexLlmLoaded = RamblerOfflineNativeLoader.isHexLlmLoaded();
            } else {
                ok = true;
            }
        } catch (Throwable err) {
            errMsg = errMsg.isEmpty() ? safeSelfTestError(err) : (errMsg + "; " + safeSelfTestError(err));
            ok = false;
        }
        JSONObject ping = null;
        try {
            String pingRaw = RamblerOfflineVoiceBackendClient.getInstance().pingIsolatedService(appCtx);
            if (pingRaw != null && pingRaw.trim().startsWith("{")) {
                ping = new JSONObject(pingRaw);
                hexLlmLoaded = ping.optBoolean("hexLlmLoaded", hexLlmLoaded);
                hexLlmAvailable = ping.optBoolean("hexLlmAvailable", hexLlmAvailable);
            }
        } catch (Throwable ignored) {}
        elapsedMs = Math.max(0L, SystemClock.uptimeMillis() - t0);
        JSONObject result = new JSONObject();
        try {
            result.put("ok", ok).put("usedLlm", usedLlm).put("output", output).put("elapsedMs", elapsedMs)
                    .put("error", errMsg).put("hexLlmAvailable", hexLlmAvailable).put("hexLlmLoaded", hexLlmLoaded)
                    .put("notifGranted", notifGranted).put("a11yGranted", a11yGranted)
                    .put("notifContext", notifContext).put("screenContext", screenContext);
            if (ping != null) result.put("ping", ping);
        } catch (Throwable ignored) {}
        if (appCtx != null && appCtx.getFilesDir() != null) {
            RamblerIo.writeAtomicUtf8(new File(appCtx.getFilesDir(), "selftest_llm_result.json"), result.toString());
        }
        Log.i(TAG, "LLM self-test finished: ok=" + ok + " usedLlm=" + usedLlm + " error=" + errMsg);
        return result;
    }

    private static byte[] readFileBytesBounded(File file, int maxBytes) throws IOException {
        long len = file.length();
        if (len > maxBytes) throw new IOException("WAV exceeds max size (" + maxBytes + " bytes).");
        try (InputStream in = new FileInputStream(file)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream((int) Math.max(64L, Math.min(len, maxBytes)));
            byte[] buf = new byte[8192];
            for (int total = 0, n; (n = in.read(buf)) != -1; ) {
                if ((total += n) > maxBytes) throw new IOException("WAV exceeds max size (" + maxBytes + " bytes).");
                out.write(buf, 0, n);
            }
            return out.toByteArray();
        }
    }

    private static boolean matchAscii(byte[] b, int off, String s) {
        if (off + s.length() > b.length) return false;
        for (int i = 0; i < s.length(); i++) if ((b[off + i] & 0xFF) != s.charAt(i)) return false;
        return true;
    }
    private static short readLeShort(byte[] b, int off) { return (short) ((b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8)); }
    private static int readLeInt(byte[] b, int off) { return (b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8) | ((b[off + 2] & 0xFF) << 16) | ((b[off + 3] & 0xFF) << 24); }
    private static String safeSelfTestError(Throwable t) { String m = t == null ? null : t.getMessage(); return (m != null && !m.trim().isEmpty()) ? m.trim() : (t == null ? "Unknown error" : t.getClass().getSimpleName()); }

    private void runAsync(Runnable r) { Thread w = new Thread(r, "rambler-enhancements-ui-io"); w.setDaemon(true); w.start(); }
    private void toastOnMain(String msg) { postUi(() -> showToast(msg)); }
    private void showToast(String msg) { RamblerUiFactory.toast(this, msg); }
    private int dp(int value) { return RamblerUiFactory.dp(this, value); }
}
