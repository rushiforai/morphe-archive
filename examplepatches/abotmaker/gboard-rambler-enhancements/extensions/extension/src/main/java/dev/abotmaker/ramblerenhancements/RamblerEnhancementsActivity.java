package dev.abotmaker.ramblerenhancements;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.BackgroundColorSpan;
import android.text.style.ImageSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.Collator;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * Unified standalone Material You / DayNight settings activity launched from Gboard Settings
 * (Voice typing -> Rambler voice typing or Voice typing -> Rambler Enhancements).
 *
 * <p>When opened without {@link #EXTRA_SECTION}, renders a Material 3 Expressive Dashboard Hub
 * with live settings search, a collapsible in-settings dictation sandbox, stats card, and
 * 7 categorized subpages. When opened with {@link #EXTRA_SECTION}, renders that focused subpage
 * with in-place state updates and deep-jump highlight support.</p>
 */
public final class RamblerEnhancementsActivity extends Activity {
    private static final String TAG = "RamblerEnhancements";
    /** Stands in for a picture inside a text. */
    private static final String ICON_PLACEHOLDER = "\uFFFC";
    private static final int REQ_IMPORT_WORDS = 4101;
    private static final int REQ_EXPORT_WORDS = 4102;
    private static final int REQ_CONTACTS_PERMISSION = 4103;
    private static final int REQ_EXPORT_BACKUP = 4104;
    private static final int REQ_IMPORT_BACKUP = 4105;
    private static final int REQ_HOME_NETWORK_PERMISSION = 4106;
    private static final String HOME_NETWORK_PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK";
    private static final int ANDROID_17 = 37;
    private static final int PREVIEW_WORD_LIMIT = 8;
    private static final long HIGHLIGHT_DURATION_MS = 1450L;
    private static final long UNDO_BANNER_TIMEOUT_MS = 6000L;
    private static final String EXPORT_FILE_NAME = "rambler-voice-dictionary.txt";

    private static final String[] LISTENING_VALUES = {
            RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
            RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE,
            RamblerWaveformSettings.LISTENING_STOCK
    };
    private static final int[] LISTENING_LABEL_RES = {
            R.string.rambler_wf_listening_hex_dot_scope,
            R.string.rambler_wf_listening_hex_android_wave,
            R.string.rambler_wf_listening_stock
    };
    private static final int[] LISTENING_DESC_RES = {
            R.string.rambler_wf_listening_hex_dot_scope_desc,
            R.string.rambler_wf_listening_hex_android_wave_desc,
            R.string.rambler_wf_listening_stock_desc
    };

    private static final String[] PROCESSING_VALUES = {
            RamblerWaveformSettings.PROCESSING_FLOW,
            RamblerWaveformSettings.PROCESSING_PULSE,
            RamblerWaveformSettings.PROCESSING_SWEEP
    };
    private static final int[] PROCESSING_LABEL_RES = {
            R.string.rambler_wf_processing_flow,
            R.string.rambler_wf_processing_pulse,
            R.string.rambler_wf_processing_sweep
    };
    private static final int[] PROCESSING_DESC_RES = {
            R.string.rambler_wf_processing_flow_desc,
            R.string.rambler_wf_processing_pulse_desc,
            R.string.rambler_wf_processing_sweep_desc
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
    private static final int[] LISTENING_COLOR_LABEL_RES = {
            R.string.rambler_wf_color_hex_pearl,
            R.string.rambler_wf_color_theme_accent,
            R.string.rambler_wf_color_pearl,
            R.string.rambler_wf_color_agent_blue,
            R.string.rambler_wf_color_coral,
            R.string.rambler_wf_color_emerald,
            R.string.rambler_wf_color_violet,
            R.string.rambler_wf_color_amber,
            R.string.rambler_wf_color_cyan,
            R.string.rambler_wf_color_white,
            R.string.rambler_wf_color_custom
    };
    private static final int[] PROCESSING_COLOR_LABEL_RES = {
            R.string.rambler_wf_color_hex_blue,
            R.string.rambler_wf_color_theme_accent,
            R.string.rambler_wf_color_pearl,
            R.string.rambler_wf_color_agent_blue,
            R.string.rambler_wf_color_coral,
            R.string.rambler_wf_color_emerald,
            R.string.rambler_wf_color_violet,
            R.string.rambler_wf_color_amber,
            R.string.rambler_wf_color_cyan,
            R.string.rambler_wf_color_white,
            R.string.rambler_wf_color_custom
    };

    private static final String[] SOUND_STYLE_VALUES = {
            RamblerEnhancementsSettings.SOUND_STYLE_SOFT,
            RamblerEnhancementsSettings.SOUND_STYLE_CLICK,
            RamblerEnhancementsSettings.SOUND_STYLE_WOOD,
            RamblerEnhancementsSettings.SOUND_STYLE_THOCK,
            RamblerEnhancementsSettings.SOUND_STYLE_CLASSIC
    };

    private static final String[] SOUND_VOLUME_VALUES = {
            RamblerEnhancementsSettings.SOUND_VOLUME_SUBTLE,
            RamblerEnhancementsSettings.SOUND_VOLUME_MEDIUM,
            RamblerEnhancementsSettings.SOUND_VOLUME_LOUD
    };
    private static final int[] SOUND_VOLUME_CHIP_LABEL_RES = {
            R.string.rambler_sound_volume_subtle,
            R.string.rambler_beh_sound_vol_balanced,
            R.string.rambler_beh_sound_vol_crisp
    };

    private static final String[] SPACEBAR_MODE_VALUES = {
            RamblerEnhancementsSettings.SPACEBAR_MODE_HYBRID,
            RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD,
            RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE
    };
    private static final int[] SPACEBAR_MODE_CHIP_LABEL_RES = {
            R.string.rambler_beh_spacebar_chip_hybrid,
            R.string.rambler_beh_spacebar_chip_hold,
            R.string.rambler_beh_spacebar_chip_toggle
    };

    static final String GITHUB_ISSUES_URL =
            "https://github.com/abotmaker/gboard-rambler-enhancements/issues";
    static final String GITHUB_NEW_ISSUE_URL =
            "https://github.com/abotmaker/gboard-rambler-enhancements/issues/new";
    static final String X_PROFILE_URL = "https://x.com/akhileshutup";
    private static final long KEYBOARD_OPEN_MS = 450L;
    private static final long[] KEYBOARD_RESTART_RETRY_MS = {1_200L, 2_800L};
    static final String HUB_SUBTITLE = "abotmaker patches";
    public static final String EXTRA_SECTION = "section";
    public static final String EXTRA_HIGHLIGHT_KEY = "highlight_key";
    public static final String EXTRA_FALLBACK_HIGHLIGHT_KEY = "fallback_highlight_key";
    static final String EXTRA_HIGHLIGHT_TITLE = "highlight_title";
    static final String EXTRA_HISTORY_QUERY = "history_query";
    public static final String SECTION_WAVEFORM = "waveform";
    public static final String SECTION_LIVE_PREVIEW = "live_preview";
    public static final String SECTION_LOCAL_ASR = "local_asr";
    public static final String SECTION_CUSTOM_INSTRUCTIONS = "custom_instructions";
    public static final String SECTION_BEHAVIOR = "behavior";
    public static final String SECTION_PRODUCTIVITY = "productivity";
    public static final String SECTION_POST_AI = "post_ai";
    public static final String SECTION_DICTIONARY = "dictionary";
    public static final String SECTION_CONTACTS = "contacts";
    public static final String SECTION_HISTORY = "history";
    public static final String SECTION_HISTORY_LIST = "history_list";
    public static final String SECTION_WRITING_TOOLS = "writing_tools";
    public static final String SECTION_BACKUP = "backup";

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Map<String, View> rowViewsByKey = new HashMap<String, View>();

    private ScrollView scrollView;
    private LinearLayout contentContainer;
    private TextView topBarTitleView;
    private HexDotScopeSimulation.Stage previewStage = HexDotScopeSimulation.Stage.RECORDING;
    private String waveformPreviewTheme = RamblerWaveformPreviewView.PREVIEW_THEME_AUTO;
    private boolean livePreviewWaitingStage = false;
    /** The second line of each language, by pack id, so progress doesn't rebuild the page. */
    private final Map<String, TextView> localAsrProgressViews = new HashMap<String, TextView>();
    private RamblerTinyAsrModels.DownloadListener localAsrDownloadListener;
    private boolean subpageSandboxVisible = false;
    private LinearLayout subpageSandboxDrawer;
    private EditText subpageSandboxInput;
    private TextView subpageSandboxBtnLabel;
    private String historyAppFilter = "";
    private String pendingExportPayload;
    private Runnable afterHomeNetworkPermission;
    private String activeSection;
    private String pendingHighlightKey;
    /** Advanced blocks the user opened or closed themselves, by block id. */
    private final Map<String, Boolean> advancedChoices = new HashMap<>();
    private final Map<View, Runnable> advancedToggles = new HashMap<>();
    private String pendingFallbackHighlightKey;
    private String pendingHighlightTitle;
    private View highlightedRow;
    private boolean firstResume = true;

    private String hubSearchQuery = "";
    private boolean hubSearchFocused;
    private int hubSearchAiGen;
    /** Shows the results for the current query again. */
    private Runnable hubSearchRefresher;
    private boolean showAllSearchResults;
    /** Everything the settings search can find, or null before the first search. */
    private List<RamblerSettingsSearch.Entry> searchIndex;
    private boolean searchIndexFresh;
    private List<RamblerSettingsSearch.Entry> searchIndexInProgress;
    private final ArrayDeque<String> pagesToIndex = new ArrayDeque<>();
    private List<RamblerSettingsSearch.Entry> hubRowsForSearch;
    /** What was new when this page was opened, so its labels stay until the page is left. */
    private final Set<String> newOnThisPage = new HashSet<String>();
    private boolean readingHiddenPage;
    private boolean sandboxExpanded = false;
    private boolean sandboxSearchMode = false;
    private String sandboxDraftText = "";
    private Runnable expandAndFocusSandboxAction;

    private String historySearchQuery = "";
    private Runnable activeHistoryListRefresher;
    private RamblerTextPipeline.HistoryEntry lastDeletedHistoryEntry;
    private int lastDeletedHistoryIndex = -1;
    private Runnable pendingUndoDismissTask;

    private volatile List<RamblerCustomInstructionRules.AppEntry> installedAppsCache;
    private volatile Map<String, String> packageLabelCache;
    private volatile boolean loadingInstalledApps;

    private static final class RowHandle {
        final LinearLayout card;
        final TextView titleView;
        final TextView summaryView;
        final TextView badgeView;

        RowHandle(LinearLayout card, TextView titleView, TextView summaryView, TextView badgeView) {
            this.card = card;
            this.titleView = titleView;
            this.summaryView = summaryView;
            this.badgeView = badgeView;
        }

        /** Lets the settings search find a text the row shortens or leaves out. */
        RowHandle alsoFind(String text) {
            RamblerUiKit.setSearchText(card, text);
            return this;
        }

        /** Appends a compact strip of real app icons below the row summary when non-empty. */
        RowHandle attachAppIcons(
                Context context, List<String> packages, Map<String, String> labels) {
            LinearLayout strip = RamblerAppIconCache.createIconStrip(
                    context, packages, labels, 5, 20);
            if (strip != null) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.topMargin = RamblerUiKit.dp(context, 7);
                card.addView(strip, lp);
            }
            return this;
        }

        void setEnabledState(boolean enabled, RamblerWaveformDialogs.Palette pal) {
            card.setEnabled(enabled);
            card.setClickable(enabled);
            card.setFocusable(enabled);
            card.setAlpha(enabled ? 1.0f : 0.55f);
            if (badgeView != null) {
                badgeView.setTextColor(pal.secondary);
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        RamblerNewSettings.onSettingsOpened(this);
        RamblerFlagRuntime.seedAndRefreshIfNeeded(this);
        RamblerWaveformRuntime.seedApplicationContext(this);
        Intent launchIntent = getIntent();
        activeSection = normalizeSection(
                launchIntent == null ? null : launchIntent.getStringExtra(EXTRA_SECTION));
        if (launchIntent != null) {
            pendingHighlightKey = launchIntent.getStringExtra(EXTRA_HIGHLIGHT_KEY);
            pendingFallbackHighlightKey = launchIntent.getStringExtra(EXTRA_FALLBACK_HIGHLIGHT_KEY);
            pendingHighlightTitle = launchIntent.getStringExtra(EXTRA_HIGHLIGHT_TITLE);
            String historyQuery = launchIntent.getStringExtra(EXTRA_HISTORY_QUERY);
            if (savedInstanceState == null && historyQuery != null) {
                historySearchQuery = historyQuery;
            }
        }
        String pageTitle = titleForSection(this, activeSection);
        setTitle(pageTitle);

        RamblerUiKit.TopBarScaffold scaffold = RamblerUiKit.createEdgeToEdgeScaffold(
                this, pageTitle, activeSection == null ? HUB_SUBTITLE : null, this::finish);
        topBarTitleView = scaffold.titleView;
        scrollView = scaffold.scrollView;
        contentContainer = scaffold.contentContainer;
        if (supportsQuickSandbox(activeSection)) {
            attachSubpageSandbox(scaffold);
        }
        setContentView(scaffold.root);

        refreshUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (firstResume) {
            firstResume = false;
            return;
        }
        // Only rebuild on resume when returning to the Hub (to pick up subpage badge changes)
        // or to a list/stats page that could have changed while away.
        if (activeSection == null
                || SECTION_HISTORY.equals(activeSection)
                || SECTION_HISTORY_LIST.equals(activeSection)
                || SECTION_CUSTOM_INSTRUCTIONS.equals(activeSection)
                || SECTION_WRITING_TOOLS.equals(activeSection)
                || SECTION_POST_AI.equals(activeSection)
                || SECTION_DICTIONARY.equals(activeSection)
                || SECTION_LOCAL_ASR.equals(activeSection)) {
            refreshUiPreservingScroll();
        }
    }

    @Override
    protected void onDestroy() {
        if (localAsrDownloadListener != null) {
            RamblerTinyAsrModels.removeDownloadListener(localAsrDownloadListener);
            localAsrDownloadListener = null;
        }
        RamblerDictationSounds.cancelAudition();
        mainHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item != null && item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            pendingExportPayload = null;
            return;
        }
        Uri uri = data.getData();
        if (requestCode == REQ_IMPORT_WORDS) {
            runAsync(() -> {
                String content = readTextFromUri(uri);
                LinkedHashSet<String> words = RamblerMuseStatsBridge.parseWordList(content);
                if (words.isEmpty()) {
                    toastOnMain(RamblerText.get(this, R.string.rambler_dict_toast_no_import_words));
                    return;
                }
                boolean ok = RamblerMuseStatsBridge.addWords(this, words);
                mainHandler.post(() -> {
                    showToast(ok
                            ? RamblerText.quantity(
                                    this, R.plurals.rambler_dict_toast_imported_words, words.size())
                            : RamblerText.get(this, R.string.rambler_dict_toast_not_ready));
                    refreshUiPreservingScroll();
                });
            });
        } else if (requestCode == REQ_EXPORT_WORDS) {
            final String payload = pendingExportPayload;
            pendingExportPayload = null;
            if (payload == null) {
                return;
            }
            runAsync(() -> {
                boolean ok = writeTextToUri(uri, payload);
                toastOnMain(RamblerText.get(
                        this,
                        ok
                                ? R.string.rambler_dict_toast_exported
                                : R.string.rambler_dict_toast_export_failed));
            });
        } else if (requestCode == REQ_EXPORT_BACKUP) {
            final String payload = pendingExportPayload;
            pendingExportPayload = null;
            if (payload == null) {
                return;
            }
            runAsync(() -> {
                boolean ok = writeTextToUri(uri, payload);
                toastOnMain(RamblerText.get(
                        this,
                        ok
                                ? R.string.rambler_backup_toast_exported
                                : R.string.rambler_backup_toast_export_failed));
            });
        } else if (requestCode == REQ_IMPORT_BACKUP) {
            runAsync(() -> {
                String content = readTextFromUri(uri);
                RamblerBackupManager.ImportResult result =
                        RamblerBackupManager.importJson(this, content);
                mainHandler.post(() -> {
                    showToast(result.message);
                    refreshUiPreservingScroll();
                });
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
                showToast(RamblerText.get(this, R.string.rambler_dict_toast_contacts_no_perm));
                refreshUiPreservingScroll();
            }
        } else if (requestCode == REQ_HOME_NETWORK_PERMISSION && afterHomeNetworkPermission != null) {
            Runnable next = afterHomeNetworkPermission;
            afterHomeNetworkPermission = null;
            next.run();
        }
    }

    /** Runs {@code next} once Android has asked for access to an AI server on the home network. */
    void askHomeNetworkPermission(String serverUrl, Runnable next) {
        if (Build.VERSION.SDK_INT < ANDROID_17
                || !RamblerWritingToolsByokClient.isHomeNetworkEndpoint(serverUrl)
                || checkSelfPermission(HOME_NETWORK_PERMISSION) == PackageManager.PERMISSION_GRANTED) {
            next.run();
            return;
        }
        afterHomeNetworkPermission = next;
        requestPermissions(new String[]{HOME_NETWORK_PERMISSION}, REQ_HOME_NETWORK_PERMISSION);
    }

    static String normalizeSection(String section) {
        if (section == null || section.isEmpty()) {
            return null;
        }
        if (SECTION_CONTACTS.equals(section)) {
            return SECTION_DICTIONARY;
        }
        if (SECTION_WAVEFORM.equals(section)
                || SECTION_LIVE_PREVIEW.equals(section)
                || SECTION_LOCAL_ASR.equals(section)
                || SECTION_CUSTOM_INSTRUCTIONS.equals(section)
                || SECTION_WRITING_TOOLS.equals(section)
                || SECTION_BEHAVIOR.equals(section)
                || SECTION_PRODUCTIVITY.equals(section)
                || SECTION_POST_AI.equals(section)
                || SECTION_DICTIONARY.equals(section)
                || SECTION_HISTORY.equals(section)
                || SECTION_HISTORY_LIST.equals(section)
                || SECTION_BACKUP.equals(section)) {
            return section;
        }
        return null;
    }

    static String titleForSection(String section) {
        return titleForSection(null, section);
    }

    static String titleForSection(Context context, String section) {
        String normalized = normalizeSection(section);
        if (SECTION_WAVEFORM.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_section_waveform);
        }
        if (SECTION_LIVE_PREVIEW.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_section_live_preview);
        }
        if (SECTION_LOCAL_ASR.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_section_local_asr);
        }
        if (SECTION_CUSTOM_INSTRUCTIONS.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_section_custom_instructions);
        }
        if (SECTION_WRITING_TOOLS.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_section_writing_tools);
        }
        if (SECTION_BEHAVIOR.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_section_behavior);
        }
        if (SECTION_PRODUCTIVITY.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_section_productivity);
        }
        if (SECTION_POST_AI.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_section_post_ai);
        }
        if (SECTION_DICTIONARY.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_section_dictionary);
        }
        if (SECTION_HISTORY.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_section_history);
        }
        if (SECTION_HISTORY_LIST.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_section_history_list);
        }
        if (SECTION_BACKUP.equals(normalized)) {
            return RamblerText.get(context, R.string.rambler_section_backup);
        }
        return RamblerText.get(context, R.string.rambler_section_hub);
    }

    private void openSection(String section) {
        openSection(section, null, null);
    }

    private void openSection(String section, String highlightKey, String fallbackHighlightKey) {
        Intent intent = new Intent(this, RamblerEnhancementsActivity.class);
        intent.putExtra(EXTRA_SECTION, section);
        if (highlightKey != null && !highlightKey.isEmpty()) {
            intent.putExtra(EXTRA_HIGHLIGHT_KEY, highlightKey);
        }
        if (fallbackHighlightKey != null && !fallbackHighlightKey.isEmpty()) {
            intent.putExtra(EXTRA_FALLBACK_HIGHLIGHT_KEY, fallbackHighlightKey);
        }
        startActivity(intent);
    }

    /** Opens the page a search result is on and points at its row. */
    Intent searchResultIntent(RamblerSettingsSearch.Entry entry) {
        Intent intent = new Intent(this, RamblerEnhancementsActivity.class);
        intent.putExtra(EXTRA_SECTION, entry.section);
        if (RamblerSettingsSearch.KEY_HISTORY_TEXT.equals(entry.key)) {
            for (RamblerTextPipeline.HistoryEntry past : RamblerTextPipeline.readHistory(this)) {
                if (RamblerSettingsSearch.containsAllWords(hubSearchQuery, past.text)) {
                    intent.putExtra(EXTRA_HISTORY_QUERY, hubSearchQuery.trim());
                    break;
                }
            }
        } else {
            intent.putExtra(EXTRA_HIGHLIGHT_KEY, entry.key);
            intent.putExtra(EXTRA_FALLBACK_HIGHLIGHT_KEY, entry.fallbackKey);
            intent.putExtra(EXTRA_HIGHLIGHT_TITLE, entry.title);
        }
        return intent;
    }

    private void refreshUiPreservingScroll() {
        final int savedY = scrollView != null ? scrollView.getScrollY() : 0;
        refreshUi();
        if (scrollView != null && savedY > 0) {
            scrollView.post(() -> scrollView.scrollTo(0, savedY));
        }
    }

    private void refreshUi() {
        if (contentContainer == null) {
            return;
        }
        activeHistoryListRefresher = null;
        expandAndFocusSandboxAction = null;
        rowViewsByKey.clear();
        advancedToggles.clear();
        hubSearchRefresher = null;
        hubRowsForSearch = null;
        searchIndexFresh = false;
        contentContainer.setLayoutTransition(null);
        contentContainer.removeAllViews();

        if (!buildSectionPage()) {
            buildHubScreen();
        }

        scrollToAndHighlightPendingKey();
    }

    /** Fills the page for {@link #activeSection}. False on the main page, or when it is not available. */
    private boolean buildSectionPage() {
        if (SECTION_WAVEFORM.equals(activeSection) && RamblerDynamicConfig.FEATURE_WAVEFORM) {
            buildWaveformSection();
        } else if (SECTION_LIVE_PREVIEW.equals(activeSection)
                && RamblerDynamicConfig.FEATURE_LIVE_PREVIEW) {
            buildLivePreviewSection();
        } else if (SECTION_LOCAL_ASR.equals(activeSection)
                && RamblerDynamicConfig.FEATURE_LOCAL_TINYASR) {
            buildLocalAsrSection();
        } else if (SECTION_CUSTOM_INSTRUCTIONS.equals(activeSection)
                && RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS) {
            buildCustomInstructionsSection();
        } else if (SECTION_WRITING_TOOLS.equals(activeSection)
                && RamblerDynamicConfig.FEATURE_WRITING_TOOLS) {
            buildWritingToolsSection();
        } else if (SECTION_BEHAVIOR.equals(activeSection)) {
            buildDictationBehaviorSection();
        } else if (SECTION_PRODUCTIVITY.equals(activeSection)
                && RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            buildProductivitySection();
        } else if (SECTION_POST_AI.equals(activeSection)
                && RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            buildPostAiSection();
        } else if (SECTION_DICTIONARY.equals(activeSection)
                && (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                || RamblerDynamicConfig.FEATURE_CONTACT_NAMES
                || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS)) {
            buildDictionaryAndContactsSection();
        } else if (SECTION_HISTORY.equals(activeSection)
                && RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            buildHistorySection();
        } else if (SECTION_HISTORY_LIST.equals(activeSection)
                && RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            buildHistoryListSection();
        } else if (SECTION_BACKUP.equals(activeSection)) {
            buildBackupSection();
        } else {
            return false;
        }
        return true;
    }

    private void registerRowKey(String key, View view) {
        if (key != null && !key.isEmpty() && view != null) {
            rowViewsByKey.put(key, view);
        }
    }

    /** Whether to label this row as new. Being on the page counts as having seen it. */
    private boolean showsAsNew(String key) {
        if (activeSection == null || readingHiddenPage) {
            return false;
        }
        if (RamblerNewSettings.isNew(this, key)) {
            newOnThisPage.add(key);
            RamblerNewSettings.markOpened(this, key);
        }
        return newOnThisPage.contains(key);
    }

    View findRegisteredRowForTesting(String key) {
        return rowViewsByKey.get(key);
    }

    View getHighlightedRowForTesting() {
        return highlightedRow;
    }

    RamblerSettingsSearch.Result searchForTesting(String query) {
        return searchSettings(contentContainer.findViewWithTag("hub_body_container"), query);
    }

    LinearLayout getContentContainerForTesting() {
        return contentContainer;
    }

    private void scrollToAndHighlightPendingKey() {
        final String key = pendingHighlightKey;
        final String fallbackKey = pendingFallbackHighlightKey;
        final String title = pendingHighlightTitle;
        pendingHighlightKey = null;
        pendingFallbackHighlightKey = null;
        pendingHighlightTitle = null;
        if (key == null && title == null) {
            return;
        }

        if (RamblerSettingsCatalog.KEY_TRY_SANDBOX.equals(key) && expandAndFocusSandboxAction != null) {
            expandAndFocusSandboxAction.run();
            // Right after a restart the keyboard is not ready for the first request.
            for (long delay : KEYBOARD_RESTART_RETRY_MS) {
                mainHandler.postDelayed(() -> {
                    if (sandboxExpanded && expandAndFocusSandboxAction != null) {
                        expandAndFocusSandboxAction.run();
                    }
                }, delay);
            }
            return;
        }
        View candidate = key == null ? findRowByTitle(title) : rowViewsByKey.get(key);
        openAdvancedAround(candidate);
        if ((candidate == null || candidate.getVisibility() != View.VISIBLE) && fallbackKey != null) {
            candidate = rowViewsByKey.get(fallbackKey);
            openAdvancedAround(candidate);
        }
        View offline = contentContainer.findViewWithTag("local_asr_languages");
        if (offline != null && offline.getVisibility() != View.VISIBLE
                && isInside(candidate, offline)) {
            // The languages show up once the phone may do the dictation, so point at that choice.
            candidate = rowViewsByKey.get("local_asr_engine_local");
        }
        candidate = nearestVisibleRow(candidate);
        if (candidate == null) {
            return;
        }
        final View target = candidate;
        highlightedRow = target;
        Runnable trigger = () -> {
            if (isFinishing()) {
                return;
            }
            if (scrollView != null && contentContainer != null) {
                int topY = computeTopRelativeToContainer(target, contentContainer);
                scrollView.smoothScrollTo(0, Math.max(0, topY - dp(64)));
            }
            RamblerUiKit.CardPosition pos = RamblerUiKit.getCardPosition(target);
            target.setSelected(true);
            target.setBackground(RamblerUiKit.groupedCardBackground(this, pos, true));
            mainHandler.postDelayed(() -> {
                if (!isFinishing()) {
                    target.setSelected(false);
                    target.setBackground(RamblerUiKit.groupedCardBackground(
                            this, RamblerUiKit.getCardPosition(target), false));
                }
            }, HIGHLIGHT_DURATION_MS);
        };
        if (scrollView != null) {
            scrollView.post(trigger);
        } else {
            trigger.run();
        }
    }

    private View findRowByTitle(String title) {
        for (RamblerSettingsSearch.Entry entry : readShownPage(contentContainer, activeSection)) {
            if (entry.title.equals(title)) {
                return entry.row;
            }
        }
        return null;
    }

    private void openAdvancedAround(View row) {
        for (View view = row; view != null && view != contentContainer;
                view = view.getParent() instanceof View ? (View) view.getParent() : null) {
            Runnable toggle = advancedToggles.get(view);
            if (toggle != null && view.getVisibility() != View.VISIBLE) {
                toggle.run();
            }
        }
    }

    private static boolean isInside(View view, View group) {
        for (View v = view; v != null;
                v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            if (v == group) {
                return true;
            }
        }
        return false;
    }

    /** A row under a switch that is off is hidden, so this gives the row with that switch. */
    private static View nearestVisibleRow(View row) {
        if (row == null || row.getVisibility() == View.VISIBLE) {
            return row;
        }
        if (row.getParent() instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) row.getParent();
            for (int i = group.indexOfChild(row) - 1; i >= 0; i--) {
                if (group.getChildAt(i).getVisibility() == View.VISIBLE) {
                    return group.getChildAt(i);
                }
            }
        }
        return null;
    }

    private static int computeTopRelativeToContainer(View view, View container) {
        int y = 0;
        View current = view;
        while (current != null && current != container) {
            y += current.getTop();
            if (current.getParent() instanceof View) {
                current = (View) current.getParent();
            } else {
                break;
            }
        }
        return y;
    }

    // =========================================================================
    // HUB SCREEN (Search bar, Stats, Collapsible Sandbox, 7 Grouped Categories)
    // =========================================================================

    private static final int SEARCH_RESULTS_SHOWN_FIRST = 30;
    private static final int SEARCH_MARK_ALPHA = 90;
    private static final String[] SEARCHED_SECTIONS = {
            SECTION_BEHAVIOR,
            SECTION_WAVEFORM,
            SECTION_LIVE_PREVIEW,
            SECTION_LOCAL_ASR,
            SECTION_CUSTOM_INSTRUCTIONS,
            SECTION_DICTIONARY,
            SECTION_PRODUCTIVITY,
            SECTION_WRITING_TOOLS,
            SECTION_POST_AI,
            SECTION_HISTORY,
            SECTION_BACKUP
    };

    private static RamblerUiKit.IconType iconForSection(String section) {
        switch (section == null ? "" : section) {
            case SECTION_WAVEFORM:
                return RamblerUiKit.IconType.WAVEFORM;
            case SECTION_LIVE_PREVIEW:
                return RamblerUiKit.IconType.LIVE_PREVIEW;
            case SECTION_LOCAL_ASR:
                return RamblerUiKit.IconType.LOCAL_VOICE;
            case SECTION_CUSTOM_INSTRUCTIONS:
                return RamblerUiKit.IconType.INSTRUCTIONS;
            case SECTION_DICTIONARY:
                return RamblerUiKit.IconType.DICTIONARY;
            case SECTION_PRODUCTIVITY:
                return RamblerUiKit.IconType.PRODUCTIVITY;
            case SECTION_WRITING_TOOLS:
                return RamblerUiKit.IconType.AI_REWRITE;
            case SECTION_POST_AI:
                return RamblerUiKit.IconType.AI_ACTIONS;
            case SECTION_HISTORY:
                return RamblerUiKit.IconType.HISTORY;
            case SECTION_BACKUP:
                return RamblerUiKit.IconType.BACKUP;
            default:
                return RamblerUiKit.IconType.BEHAVIOR;
        }
    }

    private List<RamblerSettingsSearch.Entry> readShownPage(ViewGroup page, String section) {
        Map<View, String> keysByRow = new HashMap<>();
        for (Map.Entry<String, View> row : rowViewsByKey.entrySet()) {
            keysByRow.put(row.getValue(), row.getKey());
        }
        String label = section == null
                ? RamblerText.get(this, R.string.rambler_section_hub_short)
                : titleForSection(this, section);
        return RamblerSettingsSearch.readPage(
                page,
                section,
                label,
                iconForSection(section),
                keysByRow);
    }

    /** Builds a page without showing it, only to read what is on it. */
    private List<RamblerSettingsSearch.Entry> readHiddenPage(String section) {
        LinearLayout shownContainer = contentContainer;
        String shownSection = activeSection;
        HexDotScopeSimulation.Stage shownStage = previewStage;
        Map<String, View> shownRows = new HashMap<>(rowViewsByKey);
        Map<View, Runnable> shownToggles = new HashMap<>(advancedToggles);
        try {
            contentContainer = new LinearLayout(this);
            contentContainer.setOrientation(LinearLayout.VERTICAL);
            activeSection = section;
            readingHiddenPage = true;
            rowViewsByKey.clear();
            if (!buildSectionPage()) {
                return Collections.emptyList();
            }
            List<RamblerSettingsSearch.Entry> entries = readShownPage(contentContainer, section);
            for (RamblerSettingsSearch.Entry entry : entries) {
                entry.row = null;
            }
            return entries;
        } catch (RuntimeException err) {
            // One unreadable page must not take the whole search down.
            RamblerLog.w(TAG, "Search could not read " + section, err);
            return Collections.emptyList();
        } finally {
            contentContainer = shownContainer;
            activeSection = shownSection;
            readingHiddenPage = false;
            previewStage = shownStage;
            rowViewsByKey.clear();
            rowViewsByKey.putAll(shownRows);
            advancedToggles.clear();
            advancedToggles.putAll(shownToggles);
        }
    }

    /** Reads the pages one at a time between frames, so opening the search doesn't stutter. */
    private void startSearchIndex() {
        if (searchIndexFresh) {
            return;
        }
        searchIndexFresh = true;
        searchIndexInProgress = new ArrayList<>();
        pagesToIndex.clear();
        Collections.addAll(pagesToIndex, SEARCHED_SECTIONS);
        mainHandler.removeCallbacks(searchIndexStep);
        mainHandler.post(searchIndexStep);
    }

    private final Runnable searchIndexStep = new Runnable() {
        @Override
        public void run() {
            if (isFinishing() || pagesToIndex.isEmpty()) {
                return;
            }
            indexNextPage();
            if (!pagesToIndex.isEmpty()) {
                mainHandler.post(this);
            } else if (hubSearchRefresher != null && !hubSearchQuery.trim().isEmpty()) {
                hubSearchRefresher.run();
            }
        }
    };

    private void indexNextPage() {
        searchIndexInProgress.addAll(readHiddenPage(pagesToIndex.poll()));
        if (pagesToIndex.isEmpty()) {
            searchIndex = RamblerSettingsSearch.complete(this, searchIndexInProgress);
            searchIndexInProgress = null;
        }
    }

    /** Marks the searched words in {@code searched}, which is all or the end of {@code shown}. */
    private CharSequence markMatches(
            String shown, String searched, String query, boolean allowTypos) {
        List<int[]> parts = RamblerSettingsSearch.matchedParts(searched, query, allowTypos);
        int offset = shown.lastIndexOf(searched);
        if (parts.isEmpty() || offset < 0) {
            return shown;
        }
        int color = RamblerWaveformDialogs.withAlpha(
                RamblerWaveformDialogs.palette(this).accent, SEARCH_MARK_ALPHA);
        SpannableString marked = new SpannableString(shown);
        for (int[] part : parts) {
            marked.setSpan(new BackgroundColorSpan(color), offset + part[0], offset + part[1],
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return marked;
    }

    private List<RamblerSettingsSearch.Entry> currentSearchEntries(ViewGroup hubBody) {
        startSearchIndex();
        while (searchIndex == null) {
            indexNextPage();
        }
        if (hubRowsForSearch == null) {
            hubRowsForSearch = new ArrayList<>();
            for (RamblerSettingsSearch.Entry entry : readShownPage(hubBody, null)) {
                // The other cards on the main page repeat what their own pages say.
                if (entry.row != null && RamblerUiKit.isCardGroup((View) entry.row.getParent())) {
                    hubRowsForSearch.add(entry);
                }
            }
        }
        List<RamblerSettingsSearch.Entry> all = new ArrayList<>();
        for (RamblerSettingsSearch.Entry entry : hubRowsForSearch) {
            if (RamblerSettingsSearch.byKey(searchIndex, null, entry.key) == null) {
                all.add(entry);
            }
        }
        all.addAll(searchIndex);
        return all;
    }

    private RamblerSettingsSearch.Result searchSettings(ViewGroup hubBody, String query) {
        return RamblerSettingsSearch.find(currentSearchEntries(hubBody), query);
    }

    private void buildHubScreen() {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);

        // 1. Hub Settings Search Bar (filters all settings across subpages in place)
        LinearLayout searchBar = new LinearLayout(this);
        searchBar.setTag("hub_search_bar");
        searchBar.setOrientation(LinearLayout.HORIZONTAL);
        searchBar.setGravity(Gravity.CENTER_VERTICAL);
        searchBar.setPadding(dp(14), dp(4), dp(8), dp(4));
        searchBar.setMinimumHeight(dp(48));
        searchBar.setBackground(RamblerUiKit.roundedBackground(this, 24, pal.surface, 0, 0));

        RamblerUiKit.VectorIconView searchIcon =
                new RamblerUiKit.VectorIconView(this, RamblerUiKit.IconType.SEARCH_AI, pal.secondary);
        LinearLayout.LayoutParams sIconLp = new LinearLayout.LayoutParams(dp(19), dp(19));
        sIconLp.rightMargin = dp(10);
        searchBar.addView(searchIcon, sIconLp);

        EditText searchInput = new EditText(this);
        searchInput.setTag("hub_search_input");
        searchInput.setHint(RamblerText.get(this, R.string.rambler_hub_search_hint));
        searchInput.setText(hubSearchQuery);
        searchInput.setSelection(searchInput.getText().length());
        searchInput.setSingleLine(true);
        searchInput.setBackground(null);
        searchInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        searchInput.setTextColor(pal.primary);
        searchInput.setHintTextColor(pal.secondary);
        searchInput.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        searchInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        searchBar.addView(searchInput, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        FrameLayout clearSearchBtn = new FrameLayout(this);
        clearSearchBtn.setClickable(true);
        clearSearchBtn.setFocusable(true);
        clearSearchBtn.setContentDescription(RamblerText.get(this, R.string.rambler_hub_search_clear));
        clearSearchBtn.setBackground(RamblerUiKit.ovalRipple(this, Color.TRANSPARENT, pal.pressed));
        clearSearchBtn.setVisibility(hubSearchQuery.isEmpty() ? View.GONE : View.VISIBLE);
        RamblerUiKit.VectorIconView clearIcon =
                new RamblerUiKit.VectorIconView(this, RamblerUiKit.IconType.CLEAR, pal.secondary);
        clearSearchBtn.addView(clearIcon, new FrameLayout.LayoutParams(
                dp(16), dp(16), Gravity.CENTER));
        clearSearchBtn.setOnClickListener(v -> searchInput.setText(""));
        searchBar.addView(clearSearchBtn, new LinearLayout.LayoutParams(dp(36), dp(36)));

        LinearLayout.LayoutParams searchBarLp = matchWrap();
        searchBarLp.bottomMargin = dp(10);
        contentContainer.addView(searchBar, searchBarLp);

        // Dismissible "Describe what you want" smart search tip card (shown on focus when empty)
        LinearLayout searchTipCard = buildSearchTipCard(pal, searchInput);
        LinearLayout.LayoutParams tipCardLp = matchWrap();
        tipCardLp.bottomMargin = dp(10);
        contentContainer.addView(searchTipCard, tipCardLp);

        // Live search results container (hidden when search query is empty)
        LinearLayout searchResultsContainer = new LinearLayout(this);
        searchResultsContainer.setTag("hub_search_results");
        searchResultsContainer.setOrientation(LinearLayout.VERTICAL);
        searchResultsContainer.setVisibility(View.GONE);
        contentContainer.addView(searchResultsContainer, matchWrap());

        // Normal Hub body container
        LinearLayout hubBodyContainer = new LinearLayout(this);
        hubBodyContainer.setTag("hub_body_container");
        hubBodyContainer.setOrientation(LinearLayout.VERTICAL);
        contentContainer.addView(hubBodyContainer, matchWrap());

        // Next step for someone who has not dictated yet
        addStartCard(hubBodyContainer, pal);

        // Stats card
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            LinearLayout statsCard = RamblerStatsCardView.buildCard(
                    this, true, () -> openSection(SECTION_HISTORY), this::refreshUiPreservingScroll);
            statsCard.setTag("hub_stats_card");
            RamblerStatsCardView.addHistoryRow(
                    this, statsCard, () -> openSection(SECTION_HISTORY_LIST));
            LinearLayout.LayoutParams statsParams = matchWrap();
            statsParams.bottomMargin = dp(10);
            hubBodyContainer.addView(statsCard, statsParams);
        }

        // Collapsible "Try Rambler here" Dictation Sandbox
        LinearLayout sandboxCard = buildTrySandboxCard(pal);
        LinearLayout.LayoutParams sandboxLp = matchWrap();
        sandboxLp.bottomMargin = dp(6);
        hubBodyContainer.addView(sandboxCard, sandboxLp);

        // Dictating
        LinearLayout dictating = RamblerUiKit.createCardGroup(this, false);
        addHubCategoryRow(
                dictating,
                RamblerUiKit.IconType.BEHAVIOR,
                RamblerText.get(this, R.string.rambler_section_behavior),
                RamblerText.get(this, dictationSummary()),
                null,
                SECTION_BEHAVIOR);
        if (RamblerDynamicConfig.FEATURE_LOCAL_TINYASR) {
            addHubCategoryRow(
                    dictating,
                    RamblerUiKit.IconType.LOCAL_VOICE,
                    RamblerText.get(this, R.string.rambler_section_local_asr),
                    RamblerText.get(this, R.string.rambler_hub_local_asr_summary),
                    formatLocalAsrHubBadge(),
                    SECTION_LOCAL_ASR);
        }
        if (RamblerDynamicConfig.FEATURE_WAVEFORM) {
            RamblerWaveformSettings.SettingsSnapshot snap =
                    RamblerWaveformSettings.snapshotFromPreferences(
                            RamblerWaveformSettings.preferencesOrNull(this));
            addHubCategoryRow(
                    dictating,
                    RamblerUiKit.IconType.WAVEFORM,
                    RamblerText.get(this, R.string.rambler_section_waveform),
                    RamblerText.get(this, R.string.rambler_hub_waveform_summary),
                    displayListening(snap.getListeningStyle()),
                    SECTION_WAVEFORM);
        }
        if (RamblerDynamicConfig.FEATURE_LIVE_PREVIEW) {
            addHubCategoryRow(
                    dictating,
                    RamblerUiKit.IconType.LIVE_PREVIEW,
                    RamblerText.get(this, R.string.rambler_section_live_preview),
                    RamblerText.get(this, R.string.rambler_hub_live_preview_summary),
                    formatLivePreviewHubBadge(),
                    SECTION_LIVE_PREVIEW);
        }
        addHubGroup(hubBodyContainer, R.string.rambler_hub_group_voice, dictating);

        // Writing style and words
        LinearLayout words = RamblerUiKit.createCardGroup(this, false);
        if (RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS) {
            int totalRules = RamblerCustomInstructionRules.readRules(this).size()
                    + RamblerCustomInstructionRules.readLocaleRules(this).size();
            addHubCategoryRow(
                    words,
                    RamblerUiKit.IconType.INSTRUCTIONS,
                    RamblerText.get(this, R.string.rambler_section_custom_instructions),
                    RamblerText.get(this, R.string.rambler_hub_style_summary),
                    totalRules > 0
                            ? RamblerText.quantity(this, R.plurals.rambler_count_rule, totalRules)
                            : null,
                    SECTION_CUSTOM_INSTRUCTIONS);
        }
        if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                || RamblerDynamicConfig.FEATURE_CONTACT_NAMES
                || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            String badge = null;
            if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) {
                List<String> stored = RamblerMuseStatsBridge.readWords(this);
                if (stored != null) {
                    badge = RamblerText.quantity(this, R.plurals.rambler_count_word, stored.size());
                }
            }
            addHubCategoryRow(
                    words,
                    RamblerUiKit.IconType.DICTIONARY,
                    RamblerText.get(this, R.string.rambler_section_dictionary),
                    RamblerText.get(this, wordsSummary()),
                    badge,
                    SECTION_DICTIONARY);
        }
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            addHubCategoryRow(
                    words,
                    RamblerUiKit.IconType.PRODUCTIVITY,
                    RamblerText.get(this, R.string.rambler_section_productivity),
                    RamblerText.get(this, R.string.rambler_hub_actions_summary),
                    null,
                    SECTION_PRODUCTIVITY);
        }
        addHubGroup(hubBodyContainer, R.string.rambler_hub_group_behavior, words);

        // AI
        LinearLayout ai = RamblerUiKit.createCardGroup(this, false);
        if (RamblerDynamicConfig.FEATURE_WRITING_TOOLS) {
            RamblerWritingToolsByokClient.Config byokCfg =
                    RamblerWritingToolsByokClient.readConfig(this);
            String serviceBadge = byokCfg.isReady()
                    ? byokCfg.providerLabel()
                    : RamblerText.get(
                            this,
                            byokCfg.hasCredentials()
                                    ? R.string.rambler_stats_badge_paused
                                    : R.string.rambler_hub_byok_badge_setup);
            addHubCategoryRow(
                    ai,
                    RamblerUiKit.IconType.LLM_API,
                    RamblerText.get(this, R.string.rambler_hub_byok_title),
                    RamblerText.get(this, R.string.rambler_hub_ai_service_summary),
                    serviceBadge,
                    () -> RamblerWritingToolsDialogs.showByokConfigDialog(
                            this, this::refreshUiPreservingScroll));

            int saved = RamblerWritingToolsPrompts.readPrompts(this).size();
            addHubCategoryRow(
                    ai,
                    RamblerUiKit.IconType.AI_REWRITE,
                    RamblerText.get(this, R.string.rambler_hub_wt_row_title),
                    saved == 0
                            ? RamblerText.get(this, R.string.rambler_hub_wt_summary_empty)
                            : RamblerText.quantity(
                                    this, R.plurals.rambler_count_saved_prompts, saved),
                    null,
                    SECTION_WRITING_TOOLS);
        }
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            boolean on = RamblerEnhancementsSettings.readVoiceTranslateEnabled(this)
                    || RamblerEnhancementsSettings.readCustomPostPromptsEnabled(this)
                    || RamblerEnhancementsSettings.readPostActionChipsEnabled(this);
            addHubCategoryRow(
                    ai,
                    RamblerUiKit.IconType.AI_ACTIONS,
                    RamblerText.get(this, R.string.rambler_section_post_ai),
                    RamblerText.get(this, R.string.rambler_hub_post_ai_summary),
                    RamblerText.get(this, on
                            ? R.string.rambler_prod_badge_active
                            : R.string.rambler_hub_post_ai_badge_off),
                    SECTION_POST_AI);
        }
        addHubGroup(hubBodyContainer, R.string.rambler_hub_group_ai, ai);

        // Your data
        LinearLayout data = RamblerUiKit.createCardGroup(this, false);
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            addHubCategoryRow(
                    data,
                    RamblerUiKit.IconType.HISTORY,
                    RamblerText.get(this, R.string.rambler_section_history),
                    RamblerText.get(this, R.string.rambler_hub_history_summary),
                    RamblerEnhancementsSettings.readHistoryEnabled(this)
                            ? null
                            : RamblerText.get(this, R.string.rambler_hub_hist_off),
                    SECTION_HISTORY);
        }
        addHubCategoryRow(
                data,
                RamblerUiKit.IconType.BACKUP,
                RamblerText.get(this, R.string.rambler_hub_backup_title),
                RamblerText.get(this, R.string.rambler_hub_backup_summary),
                null,
                SECTION_BACKUP);
        addHubGroup(hubBodyContainer, R.string.rambler_hub_group_data, data);

        // App settings
        LinearLayout app = RamblerUiKit.createCardGroup(this, false);
        String currentUiLang = RamblerEnhancementsSettings.readUiLanguage(this);
        String uiLangBadge = RamblerEnhancementsSettings.UI_LANGUAGE_SYSTEM.equalsIgnoreCase(currentUiLang)
                ? RamblerText.get(this, R.string.rambler_ui_language_badge_auto)
                : currentUiLang;
        LinearLayout uiLangRow = addHubCategoryRow(
                app,
                RamblerUiKit.IconType.LANGUAGE,
                RamblerText.get(this, R.string.rambler_ui_language_title),
                RamblerText.displayNameForLanguageTag(this, currentUiLang),
                uiLangBadge,
                this::showUiLanguageDialog);
        uiLangRow.setTag("hub_ui_language_row");
        registerRowKey(RamblerSettingsCatalog.KEY_UI_LANGUAGE, uiLangRow);

        String currentUiAccent = RamblerEnhancementsSettings.readUiAccentColor(this);
        String uiAccentBadge = RamblerEnhancementsSettings.UI_ACCENT_SYSTEM.equals(currentUiAccent)
                ? RamblerText.get(this, R.string.rambler_ui_language_badge_auto)
                : null;
        LinearLayout uiAccentRow = addHubCategoryRow(
                app,
                RamblerUiKit.IconType.PALETTE,
                RamblerText.get(this, R.string.rambler_ui_accent_title),
                displayNameForUiAccent(currentUiAccent),
                uiAccentBadge,
                RamblerNewSettings.isNew(this, RamblerSettingsCatalog.KEY_UI_ACCENT_COLOR),
                this::showUiAccentDialog);
        uiAccentRow.setTag("hub_ui_accent_row");
        View accentDot = new View(this);
        accentDot.setTag("hub_ui_accent_swatch");
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(pal.accent);
        accentDot.setBackground(dotBg);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(11), dp(11));
        dotLp.leftMargin = dp(8);
        dotLp.rightMargin = dp(2);
        uiAccentRow.addView(accentDot, Math.max(0, uiAccentRow.getChildCount() - 1), dotLp);
        registerRowKey(RamblerSettingsCatalog.KEY_UI_ACCENT_COLOR, uiAccentRow);
        addHubGroup(hubBodyContainer, R.string.rambler_hub_group_app, app);

        // Help
        LinearLayout help = RamblerUiKit.createCardGroup(this, false);
        LinearLayout reportRow = addHubCategoryRow(
                help,
                RamblerUiKit.IconType.HELP,
                RamblerText.get(this, R.string.rambler_report_title),
                RamblerText.get(this, R.string.rambler_report_summary),
                null,
                this::openProblemReport);
        reportRow.setTag("hub_report_problem_row");
        registerRowKey(RamblerSettingsCatalog.KEY_REPORT_PROBLEM, reportRow);
        LinearLayout githubRow = addHubCategoryRow(
                help,
                RamblerUiKit.IconType.GITHUB,
                RamblerText.get(this, R.string.rambler_hub_github_title),
                RamblerText.get(this, R.string.rambler_hub_github_summary),
                null,
                () -> openExternalUrl(GITHUB_ISSUES_URL));
        githubRow.setTag("hub_github_issues_row");
        LinearLayout xRow = addHubCategoryRow(
                help,
                RamblerUiKit.IconType.X_SOCIAL,
                RamblerText.get(this, R.string.rambler_hub_x_title),
                RamblerText.get(this, R.string.rambler_hub_x_summary),
                null,
                () -> openExternalUrl(X_PROFILE_URL));
        xRow.setTag("hub_x_follow_row");
        addHubGroup(hubBodyContainer, R.string.rambler_hub_group_community, help);

        // Credits footer
        TextView creditView = new TextView(this);
        creditView.setText(RamblerText.get(this, R.string.rambler_hub_credits));
        creditView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        creditView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams creditParams = matchWrap();
        creditParams.topMargin = dp(8);
        creditParams.leftMargin = dp(4);
        creditParams.rightMargin = dp(4);
        hubBodyContainer.addView(creditView, creditParams);

        Runnable updateSearchChrome = () -> {
            String q = hubSearchQuery == null ? "" : hubSearchQuery.trim();
            boolean active = hubSearchFocused || !q.isEmpty();
            searchIcon.setIconColor(active ? pal.accent : pal.secondary);
            searchBar.setBackground(RamblerUiKit.roundedBackground(
                    this, 24, pal.surface, active ? pal.accent : 0, active ? 2 : 0));
            boolean showTip = hubSearchFocused
                    && q.isEmpty()
                    && !RamblerEnhancementsSettings.readSearchTipDismissed(this);
            searchTipCard.setVisibility(showTip ? View.VISIBLE : View.GONE);
        };

        // Wire live Hub search filtering
        Runnable applyHubSearch = () -> {
            hubSearchAiGen++;
            String q = hubSearchQuery == null ? "" : hubSearchQuery.trim();
            clearSearchBtn.setVisibility(q.isEmpty() ? View.GONE : View.VISIBLE);
            updateSearchChrome.run();
            if (q.isEmpty()) {
                searchResultsContainer.setVisibility(View.GONE);
                hubBodyContainer.setVisibility(View.VISIBLE);
                return;
            }
            hubBodyContainer.setVisibility(View.GONE);
            searchResultsContainer.setVisibility(View.VISIBLE);
            searchResultsContainer.removeAllViews();

            RamblerSettingsSearch.Result result = searchSettings(hubBodyContainer, q);
            List<RamblerSettingsSearch.Match> matches = result.matches;
            if (matches.isEmpty()) {
                TextView empty = new TextView(this);
                empty.setText(RamblerText.format(this, R.string.rambler_hub_search_empty, q));
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                empty.setTextColor(pal.secondary);
                empty.setPadding(dp(8), dp(20), dp(8), dp(12));
                searchResultsContainer.addView(empty);
                appendOptionalAiSearchSection(
                        searchResultsContainer, hubBodyContainer, searchInput, pal, q);
                return;
            }

            addSectionHeader(
                    searchResultsContainer,
                    result.exact
                            ? RamblerText.quantity(
                                    this, R.plurals.rambler_hub_search_results, matches.size())
                            : RamblerText.get(this, result.intentMatched
                                    ? R.string.rambler_hub_search_suggested
                                    : R.string.rambler_hub_search_close));
            LinearLayout resGroup = RamblerUiKit.createCardGroup(this, false);
            int shown = showAllSearchResults
                    ? matches.size()
                    : Math.min(matches.size(), SEARCH_RESULTS_SHOWN_FIRST);
            for (RamblerSettingsSearch.Match match : matches.subList(0, shown)) {
                RamblerSettingsSearch.Entry item = match.entry;
                addHubCategoryRow(
                        resGroup,
                        item.iconType,
                        markMatches(item.title, item.title, q, !result.exact),
                        markMatches(
                                match.shownIsFromInside
                                        ? RamblerText.format(
                                                this,
                                                R.string.rambler_hub_search_includes,
                                                match.shown)
                                        : match.shown,
                                match.shown,
                                q,
                                !result.exact),
                        markMatches(item.sectionLabel, item.sectionLabel, q, !result.exact),
                        () -> openSearchResult(item, searchInput));
            }
            addGroupToParent(searchResultsContainer, resGroup);
            if (shown < matches.size()) {
                TextView showAll = makeActionChip(
                        RamblerText.format(
                                this, R.string.rambler_hub_search_show_all, matches.size()),
                        true,
                        pal,
                        () -> {
                            showAllSearchResults = true;
                            hubSearchRefresher.run();
                        });
                showAll.setTag("hub_search_show_all");
                searchResultsContainer.addView(showAll, matchWrap());
            }
            if (!result.exact) {
                appendOptionalAiSearchSection(
                        searchResultsContainer, hubBodyContainer, searchInput, pal, q);
            }
        };
        hubSearchRefresher = applyHubSearch;
        searchInput.setOnFocusChangeListener((view, focused) -> {
            hubSearchFocused = focused;
            if (focused) {
                startSearchIndex();
            }
            updateSearchChrome.run();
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
                hubSearchQuery = s == null ? "" : s.toString();
                showAllSearchResults = false;
                applyHubSearch.run();
            }
        });
        applyHubSearch.run();
    }

    private void openSearchResult(RamblerSettingsSearch.Entry item, EditText searchInput) {
        if (item == null) {
            return;
        }
        if (item.section != null) {
            startActivity(searchResultIntent(item));
        } else if (RamblerSettingsCatalog.KEY_TRY_SANDBOX.equals(item.key)) {
            searchInput.setText("");
            if (expandAndFocusSandboxAction != null) {
                expandAndFocusSandboxAction.run();
            }
        } else if (RamblerSettingsCatalog.KEY_UI_LANGUAGE.equals(item.key)) {
            searchInput.setText("");
            showUiLanguageDialog();
        } else if (RamblerSettingsCatalog.KEY_UI_ACCENT_COLOR.equals(item.key)) {
            searchInput.setText("");
            showUiAccentDialog();
        } else if (RamblerSettingsCatalog.KEY_REPORT_PROBLEM.equals(item.key)) {
            searchInput.setText("");
            openProblemReport();
        } else if (item.row != null) {
            item.row.performClick();
        }
    }

    private LinearLayout buildSearchTipCard(
            RamblerWaveformDialogs.Palette pal, EditText searchInput) {
        LinearLayout card = new LinearLayout(this);
        card.setTag("hub_search_tip_card");
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(12), dp(14));
        card.setBackground(RamblerUiKit.roundedBackground(this, 20, pal.surface, 0, 0));
        card.setVisibility(View.GONE);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        RamblerUiKit.VectorIconView sparkle = new RamblerUiKit.VectorIconView(
                this, RamblerUiKit.IconType.SPARKLE, pal.accent);
        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(dp(20), dp(20));
        spLp.rightMargin = dp(10);
        header.addView(sparkle, spLp);

        TextView title = new TextView(this);
        title.setText(RamblerText.get(this, R.string.rambler_hub_search_tip_title));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        title.setTypeface(RamblerUiKit.FONT_MEDIUM);
        title.setTextColor(pal.primary);
        header.addView(title, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView dismissBtn = new TextView(this);
        dismissBtn.setTag("hub_search_tip_dismiss");
        dismissBtn.setText("\u2715");
        dismissBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        dismissBtn.setTextColor(pal.secondary);
        dismissBtn.setGravity(Gravity.CENTER);
        dismissBtn.setClickable(true);
        dismissBtn.setFocusable(true);
        dismissBtn.setContentDescription(
                RamblerText.get(this, R.string.rambler_hub_search_tip_dismiss_cd));
        dismissBtn.setBackground(RamblerUiKit.ovalRipple(this, Color.TRANSPARENT, pal.pressed));
        dismissBtn.setOnClickListener(v -> {
            RamblerEnhancementsSettings.writeSearchTipDismissed(this, true);
            card.setVisibility(View.GONE);
        });
        header.addView(dismissBtn, new LinearLayout.LayoutParams(dp(34), dp(34)));
        card.addView(header, matchWrap());

        TextView body = new TextView(this);
        body.setText(RamblerText.get(this, R.string.rambler_hub_search_tip_body));
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        body.setTextColor(pal.secondary);
        LinearLayout.LayoutParams bodyLp = matchWrap();
        bodyLp.topMargin = dp(4);
        bodyLp.rightMargin = dp(8);
        card.addView(body, bodyLp);

        RamblerUiKit.FlowRowLayout examples = new RamblerUiKit.FlowRowLayout(this, dp(6), dp(6));
        int[] exampleRes = {
                R.string.rambler_hub_search_tip_ex1,
                R.string.rambler_hub_search_tip_ex2,
                R.string.rambler_hub_search_tip_ex3
        };
        for (int i = 0; i < exampleRes.length; i++) {
            final String exampleText = RamblerText.get(this, exampleRes[i]);
            TextView chip = new TextView(this);
            chip.setTag("hub_search_tip_ex_" + (i + 1));
            chip.setText(exampleText);
            chip.setSingleLine(true);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            chip.setTextColor(pal.primary);
            chip.setPadding(dp(11), dp(6), dp(11), dp(6));
            chip.setClickable(true);
            chip.setFocusable(true);
            chip.setBackground(RamblerUiKit.pillBackground(
                    this, pal.surfaceAlt, Color.TRANSPARENT, 0, pal.pressed));
            chip.setOnClickListener(v -> {
                searchInput.setText(exampleText);
                searchInput.setSelection(exampleText.length());
            });
            examples.addView(chip);
        }
        LinearLayout.LayoutParams exLp = matchWrap();
        exLp.topMargin = dp(10);
        exLp.rightMargin = dp(4);
        card.addView(examples, exLp);
        return card;
    }

    private void appendOptionalAiSearchSection(
            LinearLayout container,
            LinearLayout hubBody,
            EditText searchInput,
            RamblerWaveformDialogs.Palette pal,
            String query) {
        if (!RamblerSmartSearch.shouldOfferAiSearch(query)) {
            return;
        }
        RamblerWritingToolsByokClient.Config cfg = RamblerWritingToolsByokClient.readConfig(this);
        if (cfg == null || !cfg.isReady()) {
            return;
        }
        final int runGen = hubSearchAiGen;
        LinearLayout aiSlot = new LinearLayout(this);
        aiSlot.setTag("hub_search_ai_slot");
        aiSlot.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams slotLp = matchWrap();
        slotLp.topMargin = dp(8);
        container.addView(aiSlot, slotLp);

        LinearLayout askBtn = new LinearLayout(this);
        askBtn.setTag("hub_search_ask_ai");
        askBtn.setOrientation(LinearLayout.HORIZONTAL);
        askBtn.setGravity(Gravity.CENTER_VERTICAL);
        askBtn.setPadding(dp(14), dp(11), dp(14), dp(11));
        askBtn.setClickable(true);
        askBtn.setFocusable(true);
        askBtn.setBackground(RamblerUiKit.pillBackground(
                this, pal.selected, Color.TRANSPARENT, 0, pal.pressed));

        RamblerUiKit.VectorIconView sparkle = new RamblerUiKit.VectorIconView(
                this, RamblerUiKit.IconType.SPARKLE, pal.accent);
        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(dp(17), dp(17));
        spLp.rightMargin = dp(8);
        askBtn.addView(sparkle, spLp);

        TextView askLabel = new TextView(this);
        askLabel.setText(RamblerText.format(
                this, R.string.rambler_hub_search_ask_ai, cfg.serviceName()));
        askLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        askLabel.setTypeface(RamblerUiKit.FONT_MEDIUM);
        askLabel.setTextColor(pal.accent);
        askBtn.addView(askLabel, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        aiSlot.addView(askBtn, matchWrap());

        TextView privacy = new TextView(this);
        privacy.setText(RamblerText.get(this, R.string.rambler_hub_search_ai_privacy));
        privacy.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        privacy.setTextColor(pal.secondary);
        LinearLayout.LayoutParams privLp = matchWrap();
        privLp.topMargin = dp(5);
        privLp.leftMargin = dp(6);
        aiSlot.addView(privacy, privLp);

        askBtn.setOnClickListener(v -> {
            askBtn.setEnabled(false);
            askBtn.setAlpha(0.7f);
            askLabel.setText(RamblerText.format(
                    this, R.string.rambler_hub_search_ai_loading, cfg.serviceName()));
            final List<RamblerSettingsSearch.Entry> snapshot =
                    new ArrayList<RamblerSettingsSearch.Entry>(currentSearchEntries(hubBody));
            Runnable worker = () -> runAsync(() -> {
                RamblerSmartSearch.AiSearchResult aiRes =
                        RamblerSmartSearch.askAi(this, cfg, snapshot, query);
                mainHandler.post(() -> {
                    if (isFinishing() || isDestroyed() || runGen != hubSearchAiGen) {
                        return;
                    }
                    aiSlot.removeAllViews();
                    if (!aiRes.success) {
                        TextView errView = new TextView(this);
                        errView.setTag("hub_search_ai_error");
                        errView.setText(aiRes.errorMessage);
                        errView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                        errView.setTextColor(pal.isDark ? 0xFFF28B82 : 0xFFC5221F);
                        errView.setPadding(dp(8), dp(6), dp(8), dp(6));
                        aiSlot.addView(errView, matchWrap());
                        return;
                    }
                    if (aiRes.matches.isEmpty()) {
                        TextView none = new TextView(this);
                        none.setText(RamblerText.format(
                                this, R.string.rambler_hub_search_ai_empty, aiRes.serviceName));
                        none.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                        none.setTextColor(pal.secondary);
                        none.setPadding(dp(8), dp(6), dp(8), dp(6));
                        aiSlot.addView(none, matchWrap());
                        return;
                    }
                    addSectionHeader(
                            aiSlot,
                            RamblerText.format(
                                    this, R.string.rambler_hub_search_ai_header, aiRes.serviceName));
                    LinearLayout aiGroup = RamblerUiKit.createCardGroup(this, false);
                    aiGroup.setTag("hub_search_ai_results");
                    for (RamblerSmartSearch.AiMatch m : aiRes.matches) {
                        String sub = !m.reason.isEmpty() ? m.reason : m.entry.summary;
                        addHubCategoryRow(
                                aiGroup,
                                m.entry.iconType,
                                m.entry.title,
                                sub,
                                m.entry.sectionLabel,
                                () -> openSearchResult(m.entry, searchInput));
                    }
                    addGroupToParent(aiSlot, aiGroup);
                });
            });
            askHomeNetworkPermission(cfg.baseUrl, worker);
        });
    }

    private void showUiLanguageDialog() {
        String[] supported = RamblerText.supportedLanguageTags();
        final String[] values = new String[supported.length + 1];
        final String[] labels = new String[supported.length + 1];
        values[0] = RamblerEnhancementsSettings.UI_LANGUAGE_SYSTEM;
        labels[0] = RamblerText.displayNameForLanguageTag(this, values[0]);
        for (int i = 0; i < supported.length; i++) {
            values[i + 1] = supported[i];
            labels[i + 1] = RamblerText.displayNameForLanguageTag(this, supported[i]);
        }
        String current = RamblerEnhancementsSettings.readUiLanguage(this);
        int checked = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i].equalsIgnoreCase(current)) {
                checked = i;
                break;
            }
        }
        AlertDialog langDialog = new AlertDialog.Builder(this)
                .setTitle(RamblerText.get(this, R.string.rambler_ui_language_dialog_title))
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    String chosen = values[which];
                    RamblerEnhancementsSettings.writeUiLanguage(this, chosen);
                    dialog.dismiss();
                    String updatedTitle = titleForSection(this, activeSection);
                    setTitle(updatedTitle);
                    if (topBarTitleView != null) {
                        topBarTitleView.setText(updatedTitle);
                    }
                    showToast(RamblerText.format(
                            this,
                            R.string.rambler_ui_language_toast_changed,
                            RamblerText.displayNameForLanguageTag(this, chosen)));
                    refreshUiPreservingScroll();
                })
                .setNegativeButton(RamblerText.get(this, R.string.rambler_common_cancel), null)
                .create();
        RamblerUiKit.showM3Dialog(langDialog);
    }

    private String displayNameForUiAccent(String value) {
        String normalized = RamblerEnhancementsSettings.normalizeUiAccentColor(value);
        if (RamblerEnhancementsSettings.UI_ACCENT_BLUE.equals(normalized)) {
            return RamblerText.get(this, R.string.rambler_ui_accent_blue);
        }
        if (RamblerEnhancementsSettings.UI_ACCENT_TEAL.equals(normalized)) {
            return RamblerText.get(this, R.string.rambler_ui_accent_teal);
        }
        if (RamblerEnhancementsSettings.UI_ACCENT_EMERALD.equals(normalized)) {
            return RamblerText.get(this, R.string.rambler_ui_accent_emerald);
        }
        if (RamblerEnhancementsSettings.UI_ACCENT_VIOLET.equals(normalized)) {
            return RamblerText.get(this, R.string.rambler_ui_accent_violet);
        }
        if (RamblerEnhancementsSettings.UI_ACCENT_ROSE.equals(normalized)) {
            return RamblerText.get(this, R.string.rambler_ui_accent_rose);
        }
        if (RamblerEnhancementsSettings.UI_ACCENT_AMBER.equals(normalized)) {
            return RamblerText.get(this, R.string.rambler_ui_accent_amber);
        }
        if (RamblerEnhancementsSettings.UI_ACCENT_MONOCHROME.equals(normalized)) {
            return RamblerText.get(this, R.string.rambler_ui_accent_monochrome);
        }
        if (normalized.startsWith("#")) {
            return normalized;
        }
        return RamblerText.get(this, R.string.rambler_ui_accent_system);
    }

    private void showUiAccentDialog() {
        RamblerNewSettings.markOpened(this, RamblerSettingsCatalog.KEY_UI_ACCENT_COLOR);
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        String current = RamblerEnhancementsSettings.readUiAccentColor(this);
        String[] presetValues = {
                RamblerEnhancementsSettings.UI_ACCENT_SYSTEM,
                RamblerEnhancementsSettings.UI_ACCENT_BLUE,
                RamblerEnhancementsSettings.UI_ACCENT_TEAL,
                RamblerEnhancementsSettings.UI_ACCENT_EMERALD,
                RamblerEnhancementsSettings.UI_ACCENT_VIOLET,
                RamblerEnhancementsSettings.UI_ACCENT_ROSE,
                RamblerEnhancementsSettings.UI_ACCENT_AMBER,
                RamblerEnhancementsSettings.UI_ACCENT_MONOCHROME
        };
        String[] presetLabels = new String[presetValues.length];
        int[] presetDots = new int[presetValues.length];
        for (int i = 0; i < presetValues.length; i++) {
            presetLabels[i] = displayNameForUiAccent(presetValues[i]);
            presetDots[i] = RamblerWaveformDialogs.accentSwatchColor(
                    this, presetValues[i], pal.isDark);
        }

        ScrollView scroll = new ScrollView(this);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(20), dp(12), dp(20), dp(8));
        scroll.addView(container, matchWrap());

        final String[] selectedValue = {current};
        final boolean[] programmaticHex = {false};

        View previewSwatch = new View(this);
        previewSwatch.setTag("ui_accent_hex_preview");
        GradientDrawable previewBg = new GradientDrawable();
        previewBg.setShape(GradientDrawable.OVAL);
        previewBg.setColor(RamblerWaveformDialogs.accentSwatchColor(this, current, pal.isDark));
        previewSwatch.setBackground(previewBg);

        EditText hexInput = new EditText(this);
        hexInput.setTag("ui_accent_hex_input");
        hexInput.setHint(RamblerText.get(this, R.string.rambler_ui_accent_custom_hint));
        hexInput.setSingleLine(true);
        hexInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        if (current.startsWith("#")) {
            hexInput.setText(current);
            hexInput.setSelection(current.length());
        }
        RamblerUiKit.styleInput(this, hexInput);

        TextView hexError = new TextView(this);
        hexError.setTag("ui_accent_hex_error");
        hexError.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        hexError.setTextColor(pal.isDark ? 0xFFF28B82 : 0xFFC5221F);
        hexError.setVisibility(View.GONE);

        RamblerUiKit.InlineChipGroup chips = RamblerUiKit.createInlineChoiceChips(
                this,
                presetValues,
                presetLabels,
                presetDots,
                current.startsWith("#") ? null : current,
                chosen -> {
                    selectedValue[0] = chosen;
                    previewBg.setColor(RamblerWaveformDialogs.accentSwatchColor(
                            this, chosen, pal.isDark));
                    hexError.setVisibility(View.GONE);
                    programmaticHex[0] = true;
                    try {
                        hexInput.setText("");
                    } finally {
                        programmaticHex[0] = false;
                    }
                });
        chips.view.setTag("ui_accent_preset_chips");
        container.addView(chips.view, matchWrap());

        TextView customLabel = new TextView(this);
        customLabel.setText(RamblerText.get(this, R.string.rambler_ui_accent_custom_label));
        customLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        customLabel.setTypeface(RamblerUiKit.FONT_MEDIUM);
        customLabel.setTextColor(pal.secondary);
        LinearLayout.LayoutParams lblLp = matchWrap();
        lblLp.topMargin = dp(16);
        lblLp.bottomMargin = dp(6);
        container.addView(customLabel, lblLp);

        LinearLayout hexRow = new LinearLayout(this);
        hexRow.setOrientation(LinearLayout.HORIZONTAL);
        hexRow.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(dp(28), dp(28));
        swLp.rightMargin = dp(10);
        hexRow.addView(previewSwatch, swLp);
        hexRow.addView(hexInput, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        container.addView(hexRow, matchWrap());

        LinearLayout.LayoutParams errLp = matchWrap();
        errLp.topMargin = dp(6);
        container.addView(hexError, errLp);

        hexInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (programmaticHex[0]) {
                    return;
                }
                hexError.setVisibility(View.GONE);
                String typed = s == null ? "" : s.toString().trim();
                if (typed.isEmpty()) {
                    return;
                }
                String normalized = RamblerEnhancementsSettings.normalizeUiAccentColor(typed);
                if (normalized.startsWith("#")) {
                    selectedValue[0] = normalized;
                    chips.setSelectedValue(null);
                    previewBg.setColor(RamblerWaveformDialogs.accentSwatchColor(
                            RamblerEnhancementsActivity.this, normalized, pal.isDark));
                }
            }
        });

        AlertDialog accentDialog = new AlertDialog.Builder(this)
                .setTitle(RamblerText.get(this, R.string.rambler_ui_accent_dialog_title))
                .setView(scroll)
                .setNegativeButton(RamblerText.get(this, R.string.rambler_common_cancel), null)
                .setPositiveButton(RamblerText.get(this, R.string.rambler_common_save), null)
                .create();
        RamblerUiKit.showM3Dialog(accentDialog);
        android.widget.Button saveBtn = accentDialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (saveBtn != null) {
            saveBtn.setOnClickListener(v -> {
                String typed = hexInput.getText() == null
                        ? ""
                        : hexInput.getText().toString().trim();
                String chosen = selectedValue[0];
                if (!typed.isEmpty()) {
                    String normalized = RamblerEnhancementsSettings.normalizeUiAccentColor(typed);
                    if (!normalized.startsWith("#")) {
                        hexError.setText(RamblerText.get(
                                this, R.string.rambler_ui_accent_err_hex));
                        hexError.setVisibility(View.VISIBLE);
                        return;
                    }
                    chosen = normalized;
                }
                if (!RamblerEnhancementsSettings.writeUiAccentColor(this, chosen)) {
                    hexError.setText(RamblerText.get(
                            this, R.string.rambler_ui_accent_err_save));
                    hexError.setVisibility(View.VISIBLE);
                    return;
                }
                accentDialog.dismiss();
                showToast(RamblerText.format(
                        this,
                        R.string.rambler_ui_accent_toast_changed,
                        displayNameForUiAccent(chosen)));
                refreshUiPreservingScroll();
            });
        }
    }

    // =========================================================================
    // REPORT A PROBLEM
    // =========================================================================

    private void openProblemReport() {
        runAsync(() -> {
            String report = RamblerDebugReport.build(this);
            mainHandler.post(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    showProblemReport(report);
                }
            });
        });
    }

    private void showProblemReport(String report) {
        TextView preview = new TextView(this);
        preview.setTag("problem_report_preview");
        preview.setTypeface(Typeface.MONOSPACE);
        preview.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        preview.setTextIsSelectable(true);
        preview.setText(RamblerText.get(this, R.string.rambler_report_notice) + "\n\n" + report);
        preview.setPadding(dp(20), dp(8), dp(20), dp(8));
        ScrollView scroll = new ScrollView(this);
        scroll.addView(preview);
        AlertDialog reportDialog = new AlertDialog.Builder(this)
                .setTitle(RamblerText.get(this, R.string.rambler_report_title))
                .setView(scroll)
                .setPositiveButton(RamblerText.get(this, R.string.rambler_common_copy),
                        (dialog, which) -> copyProblemReport(report))
                .setNeutralButton(RamblerText.get(this, R.string.rambler_report_share),
                        (dialog, which) -> shareProblemReport(report))
                .setNegativeButton(RamblerText.get(this, R.string.rambler_report_github),
                        (dialog, which) -> {
                            // Too long for a link, so the user pastes it into the new issue.
                            if (copyProblemReport(report)) {
                                openExternalUrl(GITHUB_NEW_ISSUE_URL);
                            }
                        })
                .create();
        RamblerUiKit.showM3Dialog(reportDialog);
    }

    private boolean copyProblemReport(String report) {
        try {
            ClipboardManager clipboard =
                    (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(ClipData.newPlainText("Rambler problem report", report));
            showToast(RamblerText.get(this, R.string.rambler_report_copied));
            return true;
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Failed to copy problem report", err);
            showToast(RamblerText.get(this, R.string.rambler_report_failed));
            return false;
        }
    }

    private void shareProblemReport(String report) {
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_SUBJECT, "Rambler Enhancements problem report");
            send.putExtra(Intent.EXTRA_TEXT, report);
            startActivity(Intent.createChooser(
                    send, RamblerText.get(this, R.string.rambler_report_share)));
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Failed to share problem report", err);
            showToast(RamblerText.get(this, R.string.rambler_report_failed));
        }
    }

    private void addStartCard(LinearLayout parent, RamblerWaveformDialogs.Palette pal) {
        RamblerBaseFeatures.StartCard kind = RamblerBaseFeatures.startCard(this);
        if (kind == RamblerBaseFeatures.StartCard.NONE) {
            return;
        }
        boolean welcome = kind == RamblerBaseFeatures.StartCard.WELCOME;
        LinearLayout card = new LinearLayout(this);
        card.setTag(welcome ? "hub_welcome_card" : "hub_rambler_off_card");
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackground(RamblerUiKit.roundedBackground(this, 22, pal.selected, 0, 0));

        TextView title = new TextView(this);
        title.setText(RamblerText.get(this, !welcome
                ? R.string.rambler_start_off_title
                : RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(this)
                        ? R.string.rambler_start_welcome_title
                        : R.string.rambler_start_welcome_title_mic));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f);
        title.setTypeface(RamblerUiKit.FONT_MEDIUM);
        title.setTextColor(pal.primary);
        card.addView(title, matchWrap());

        TextView message = new TextView(this);
        message.setText(RamblerText.get(this, welcome
                ? R.string.rambler_start_welcome_message
                : R.string.rambler_start_off_message));
        message.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        message.setTextColor(pal.secondary);
        LinearLayout.LayoutParams messageLp = matchWrap();
        messageLp.topMargin = dp(4);
        card.addView(message, messageLp);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        TextView action = RamblerUiKit.createPillButton(
                this,
                RamblerText.get(this, welcome
                        ? R.string.rambler_start_welcome_action
                        : R.string.rambler_start_off_action),
                true,
                pal,
                () -> {
                    if (!welcome) {
                        turnOnRambler();
                        return;
                    }
                    RamblerBaseFeatures.hideStartCard(this, kind);
                    card.setVisibility(View.GONE);
                    if (expandAndFocusSandboxAction != null) {
                        expandAndFocusSandboxAction.run();
                        TextView input = parent.findViewWithTag("try_sandbox_input");
                        input.setHint(title.getText());
                    }
                });
        action.setTag("hub_start_action");
        action.setTextColor(pal.surface);
        action.setBackground(RamblerUiKit.pillBackground(
                this, pal.accent, pal.accent, 1, pal.pressed));
        buttons.addView(action);
        TextView dismiss = RamblerUiKit.createPillButton(
                this,
                RamblerText.get(this, welcome
                        ? R.string.rambler_start_welcome_dismiss
                        : R.string.rambler_start_off_dismiss),
                false,
                pal,
                () -> {
                    RamblerBaseFeatures.hideStartCard(this, kind);
                    card.setVisibility(View.GONE);
                });
        dismiss.setTag("hub_start_dismiss");
        LinearLayout.LayoutParams dismissLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dismissLp.setMarginStart(dp(8));
        buttons.addView(dismiss, dismissLp);
        LinearLayout.LayoutParams buttonsLp = matchWrap();
        buttonsLp.topMargin = dp(12);
        card.addView(buttons, buttonsLp);

        LinearLayout.LayoutParams cardLp = matchWrap();
        cardLp.bottomMargin = dp(10);
        parent.addView(card, cardLp);
    }

    /** Gboard reads its voice typing choice when it starts, so the keyboard has to restart. */
    private void turnOnRambler() {
        if (!RamblerBaseFeatures.turnOn(this)) {
            showToast(RamblerText.get(this, R.string.rambler_start_off_failed));
            return;
        }
        startActivity(new Intent(this, RamblerEnhancementsActivity.class)
                .putExtra(EXTRA_HIGHLIGHT_KEY, RamblerSettingsCatalog.KEY_TRY_SANDBOX)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        Runtime.getRuntime().exit(0);
    }

    private LinearLayout buildTrySandboxCard(RamblerWaveformDialogs.Palette pal) {
        LinearLayout card = new LinearLayout(this);
        card.setTag("try_sandbox_card");
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(RamblerUiKit.groupedCardBackground(
                this, RamblerUiKit.CardPosition.SINGLE, false));
        card.setLayoutTransition(RamblerUiKit.createSmoothLayoutTransition());
        registerRowKey(RamblerSettingsCatalog.KEY_TRY_SANDBOX, card);

        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setTag("try_sandbox_header");
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        headerRow.setPadding(dp(14), dp(12), dp(14), dp(12));
        headerRow.setClickable(true);
        headerRow.setFocusable(true);

        FrameLayout iconBadge = RamblerUiKit.createCategoryIconBadge(
                this, RamblerUiKit.IconType.SANDBOX, pal);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(24), dp(24));
        iconLp.leftMargin = dp(2);
        iconLp.rightMargin = dp(14);
        headerRow.addView(iconBadge, iconLp);

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = new TextView(this);
        titleView.setText(RamblerText.get(this, R.string.rambler_hub_sandbox_title));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleView.setTypeface(RamblerUiKit.FONT_REGULAR);
        titleView.setTextColor(pal.primary);
        titleCol.addView(titleView);

        TextView subView = new TextView(this);
        subView.setText(RamblerText.get(this, R.string.rambler_hub_sandbox_summary));
        subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        subView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams subLp = matchWrap();
        subLp.topMargin = dp(2);
        titleCol.addView(subView, subLp);

        headerRow.addView(titleCol, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView statePill = new TextView(this);
        statePill.setText(RamblerText.get(
                this,
                sandboxExpanded
                        ? R.string.rambler_hub_sandbox_pill_hide
                        : R.string.rambler_hub_sandbox_pill_try));
        statePill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        statePill.setTypeface(RamblerUiKit.FONT_MEDIUM);
        statePill.setTextColor(pal.accent);
        statePill.setPadding(dp(4), dp(4), dp(2), dp(4));
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.leftMargin = dp(8);
        headerRow.addView(statePill, pillLp);

        card.addView(headerRow, matchWrap());

        // Collapsible sandbox body
        LinearLayout body = new LinearLayout(this);
        body.setTag("try_sandbox_body");
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(14), dp(0), dp(14), dp(14));
        body.setVisibility(sandboxExpanded ? View.VISIBLE : View.GONE);

        EditText sandboxInput = new EditText(this);
        sandboxInput.setTag("try_sandbox_input");
        sandboxInput.setText(sandboxDraftText);
        sandboxInput.setSelection(sandboxInput.getText().length());
        sandboxInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        sandboxInput.setTextColor(pal.primary);
        sandboxInput.setHintTextColor(pal.secondary);
        sandboxInput.setPadding(dp(14), dp(12), dp(14), dp(12));
        sandboxInput.setGravity(Gravity.TOP | Gravity.START);
        sandboxInput.setBackground(RamblerUiKit.roundedBackground(
                this, 14, pal.surfaceAlt, pal.stroke, 1));
        body.addView(sandboxInput, matchWrap());

        TextView feedbackView = new TextView(this);
        feedbackView.setTag("try_sandbox_feedback");
        feedbackView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        feedbackView.setTypeface(RamblerUiKit.FONT_MEDIUM);
        feedbackView.setTextColor(pal.accent);
        feedbackView.setPadding(dp(10), dp(6), dp(10), dp(6));
        feedbackView.setBackground(RamblerUiKit.roundedBackground(this, 10, pal.selected, 0, 0));
        feedbackView.setVisibility(View.GONE);
        LinearLayout.LayoutParams fbLp = matchWrap();
        fbLp.topMargin = dp(8);
        body.addView(feedbackView, fbLp);

        Runnable applySandboxInputMode = () -> {
            int sel = sandboxInput.getSelectionEnd();
            if (sandboxSearchMode) {
                String currentText = sandboxInput.getText() == null
                        ? ""
                        : sandboxInput.getText().toString();
                if (currentText.indexOf('\n') >= 0 || currentText.indexOf('\r') >= 0) {
                    String flattened = currentText.replaceAll("[\\r\\n]+", " ").trim();
                    sandboxInput.setText(flattened);
                    sel = Math.min(Math.max(0, sel), flattened.length());
                }
                sandboxInput.setInputType(
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
                sandboxInput.setSingleLine(true);
                sandboxInput.setMinLines(1);
                sandboxInput.setMaxLines(1);
                sandboxInput.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
                sandboxInput.setHint(RamblerText.get(this, R.string.rambler_hub_sandbox_hint_search));
            } else {
                sandboxInput.setSingleLine(false);
                sandboxInput.setInputType(InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                        | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
                sandboxInput.setMinLines(2);
                sandboxInput.setMaxLines(5);
                sandboxInput.setImeOptions(EditorInfo.IME_ACTION_NONE);
                sandboxInput.setHint(RamblerText.get(this, R.string.rambler_hub_sandbox_hint_normal));
            }
            if (sel >= 0 && sel <= sandboxInput.length()) {
                sandboxInput.setSelection(sel);
            }
            try {
                InputMethodManager imm =
                        (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null && sandboxInput.hasFocus()) {
                    imm.restartInput(sandboxInput);
                }
            } catch (Throwable ignored) {
                // Safe in headless/Robolectric environments.
            }
        };
        applySandboxInputMode.run();

        sandboxInput.setOnEditorActionListener((v, actionId, event) -> {
            boolean isSearch = actionId == EditorInfo.IME_ACTION_SEARCH
                    || (sandboxSearchMode
                    && event != null
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN);
            if (isSearch) {
                String query = sandboxInput.getText() == null
                        ? ""
                        : sandboxInput.getText().toString().trim();
                feedbackView.setText(query.isEmpty()
                        ? RamblerText.get(this, R.string.rambler_hub_sandbox_search_empty)
                        : RamblerText.format(this, R.string.rambler_hub_sandbox_search_submitted, query));
                feedbackView.setVisibility(View.VISIBLE);
                return true;
            }
            return false;
        });

        sandboxInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                sandboxDraftText = s == null ? "" : s.toString();
            }
        });

        // Controls row: Search bar mode toggle chip + Clear button
        LinearLayout controlsRow = new LinearLayout(this);
        controlsRow.setOrientation(LinearLayout.HORIZONTAL);
        controlsRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams ctrlLp = matchWrap();
        ctrlLp.topMargin = dp(10);

        TextView searchModeChip = new TextView(this);
        searchModeChip.setTag("try_sandbox_search_mode_toggle");
        searchModeChip.setGravity(Gravity.CENTER);
        searchModeChip.setSingleLine(true);
        searchModeChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        searchModeChip.setPadding(dp(13), dp(8), dp(13), dp(8));
        searchModeChip.setMinimumHeight(dp(36));
        searchModeChip.setClickable(true);
        searchModeChip.setFocusable(true);
        Runnable styleSearchModeChip = () -> {
            searchModeChip.setSelected(sandboxSearchMode);
            searchModeChip.setText(RamblerText.get(
                    this,
                    sandboxSearchMode
                            ? R.string.rambler_hub_sandbox_search_mode_active
                            : R.string.rambler_hub_sandbox_search_mode));
            searchModeChip.setTypeface(sandboxSearchMode
                    ? RamblerUiKit.FONT_MEDIUM
                    : RamblerUiKit.FONT_REGULAR);
            searchModeChip.setTextColor(sandboxSearchMode ? pal.accent : pal.primary);
            searchModeChip.setBackground(RamblerUiKit.pillBackground(
                    this,
                    sandboxSearchMode ? pal.selected : pal.surfaceAlt,
                    Color.TRANSPARENT,
                    0,
                    pal.pressed));
        };
        styleSearchModeChip.run();
        searchModeChip.setOnClickListener(v -> {
            sandboxSearchMode = !sandboxSearchMode;
            feedbackView.setVisibility(View.GONE);
            styleSearchModeChip.run();
            applySandboxInputMode.run();
        });
        controlsRow.addView(searchModeChip);

        View spacer = new View(this);
        controlsRow.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1.0f));

        TextView clearBtn = RamblerUiKit.createPillButton(
                this,
                RamblerText.get(this, R.string.rambler_common_clear),
                false,
                pal,
                () -> {
                    sandboxInput.setText("");
                    feedbackView.setVisibility(View.GONE);
                });
        clearBtn.setTag("try_sandbox_clear");
        controlsRow.addView(clearBtn);

        body.addView(controlsRow, ctrlLp);
        card.addView(body, matchWrap());

        headerRow.setOnClickListener(v -> {
            sandboxExpanded = !sandboxExpanded;
            body.setVisibility(sandboxExpanded ? View.VISIBLE : View.GONE);
            statePill.setText(RamblerText.get(
                    this,
                    sandboxExpanded
                            ? R.string.rambler_hub_sandbox_pill_hide
                            : R.string.rambler_hub_sandbox_pill_try));
            if (sandboxExpanded) {
                focusSandboxInput(card, sandboxInput);
            }
        });

        expandAndFocusSandboxAction = () -> {
            sandboxExpanded = true;
            body.setVisibility(View.VISIBLE);
            statePill.setText(RamblerText.get(this, R.string.rambler_hub_sandbox_pill_hide));
            focusSandboxInput(card, sandboxInput);
        };

        return card;
    }

    /** Opens the keyboard, then scrolls again once it has taken its half of the screen. */
    private void focusSandboxInput(View card, EditText input) {
        input.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
        }
        Runnable scroll = () -> {
            if (scrollView != null && contentContainer != null && card.isAttachedToWindow()) {
                int y = computeTopRelativeToContainer(card, contentContainer);
                scrollView.smoothScrollTo(0, Math.max(0, y - dp(16)));
            }
        };
        mainHandler.post(scroll);
        mainHandler.postDelayed(scroll, KEYBOARD_OPEN_MS);
    }

    /** A row that opens a page. With something new on that page it says so and leads there. */
    private LinearLayout addHubCategoryRow(
            LinearLayout group,
            RamblerUiKit.IconType iconType,
            CharSequence title,
            CharSequence summary,
            CharSequence badgeValue,
            String section) {
        return addHubCategoryRow(group, iconType, title, summary, badgeValue,
                RamblerNewSettings.firstNewIn(this, section) != null,
                () -> openSection(section, RamblerNewSettings.rowToShow(this, section), null));
    }

    private LinearLayout addHubCategoryRow(
            LinearLayout group,
            RamblerUiKit.IconType iconType,
            CharSequence title,
            CharSequence summary,
            CharSequence badgeValue,
            Runnable onClick) {
        return addHubCategoryRow(group, iconType, title, summary, badgeValue, false, onClick);
    }

    private LinearLayout addHubCategoryRow(
            LinearLayout group,
            RamblerUiKit.IconType iconType,
            CharSequence title,
            CharSequence summary,
            CharSequence badgeValue,
            boolean isNew,
            Runnable onClick) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(15), dp(14), dp(12), dp(14));
        card.setClickable(onClick != null);
        card.setFocusable(onClick != null);
        if (onClick != null) {
            card.setOnClickListener(v -> onClick.run());
        }

        FrameLayout iconBadge = RamblerUiKit.createCategoryIconBadge(this, iconType, pal);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(24), dp(24));
        iconLp.leftMargin = dp(2);
        iconLp.rightMargin = dp(14);
        card.addView(iconBadge, iconLp);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);

        LinearLayout titleLine = new LinearLayout(this);
        titleLine.setOrientation(LinearLayout.HORIZONTAL);
        titleLine.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleView.setTypeface(RamblerUiKit.FONT_REGULAR);
        titleView.setTextColor(pal.primary);
        titleLine.addView(RamblerUiKit.withNewLabel(titleView, isNew, pal),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        if (!TextUtils.isEmpty(badgeValue)) {
            TextView badge = new TextView(this);
            badge.setText(badgeValue);
            badge.setSingleLine(true);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            badge.setTypeface(RamblerUiKit.FONT_REGULAR);
            badge.setTextColor(pal.secondary);
            LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            badgeLp.leftMargin = dp(10);
            titleLine.addView(badge, badgeLp);
        }
        textCol.addView(titleLine, matchWrap());

        TextView summaryView = new TextView(this);
        summaryView.setText(summary);
        summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        summaryView.setTextColor(pal.secondary);
        summaryView.setMaxLines(2);
        summaryView.setVisibility(TextUtils.isEmpty(summary) ? View.GONE : View.VISIBLE);
        summaryView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams sumLp = matchWrap();
        sumLp.topMargin = dp(2);
        textCol.addView(summaryView, sumLp);

        card.addView(textCol, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        RamblerUiKit.VectorIconView chevron =
                new RamblerUiKit.VectorIconView(this, RamblerUiKit.IconType.CHEVRON, pal.secondary);
        chevron.setAlpha(0.55f);
        LinearLayout.LayoutParams chevLp = new LinearLayout.LayoutParams(dp(18), dp(18));
        chevLp.leftMargin = dp(6);
        card.addView(chevron, chevLp);

        group.addView(card, matchWrap());
        return card;
    }

    // =========================================================================
    // WAVEFORM SECTION (Segmented [Listening|Processing|Commit] + 1-Tap Presets)
    // =========================================================================

    private void buildWaveformSection() {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        final RamblerWaveformSettings.SettingsSnapshot[] snapRef = {
                RamblerWaveformSettings.snapshotFromPreferences(
                        RamblerWaveformSettings.preferencesOrNull(this))
        };
        if (snapRef[0].isStock()) {
            previewStage = HexDotScopeSimulation.Stage.RECORDING;
        }

        // Live preview card holding the persistent RamblerWaveformPreviewView + segmented bar
        LinearLayout previewCard = new LinearLayout(this);
        previewCard.setOrientation(LinearLayout.VERTICAL);
        previewCard.setPadding(dp(14), dp(12), dp(14), dp(14));
        previewCard.setBackground(RamblerUiKit.groupedCardBackground(
                this, RamblerUiKit.CardPosition.SINGLE, false));

        int initialSeg = previewStage == HexDotScopeSimulation.Stage.PROCESSING
                ? 1
                : (previewStage == HexDotScopeSimulation.Stage.DONE ? 2 : 0);

        RamblerWaveformPreviewView preview = new RamblerWaveformPreviewView(this);
        preview.setTag("waveform_live_preview");
        preview.setPreviewState(snapRef[0], previewStage);

        RamblerUiKit.SegmentedControl stageSegment = RamblerUiKit.createSegmentedControl(
                this,
                new String[]{
                        RamblerText.get(this, R.string.rambler_wf_stage_listening),
                        RamblerText.get(this, R.string.rambler_wf_stage_processing),
                        RamblerText.get(this, R.string.rambler_wf_stage_commit)
                },
                initialSeg,
                idx -> {
                    if (idx == 1) {
                        previewStage = HexDotScopeSimulation.Stage.PROCESSING;
                    } else if (idx == 2) {
                        previewStage = HexDotScopeSimulation.Stage.DONE;
                    } else {
                        previewStage = HexDotScopeSimulation.Stage.RECORDING;
                    }
                    // In-place update on the living preview view — zero teardown or flicker!
                    preview.setPreviewState(snapRef[0], previewStage);
                });
        stageSegment.view.setTag("waveform_stage_segment");
        stageSegment.setSegmentEnabled(1, !snapRef[0].isStock());
        stageSegment.setSegmentEnabled(2, !snapRef[0].isStock());

        LinearLayout.LayoutParams segLp = matchWrap();
        segLp.bottomMargin = dp(10);
        previewCard.addView(stageSegment.view, segLp);

        previewCard.addView(preview, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(64)));
        preview.setPreviewTheme(waveformPreviewTheme);

        // Quick Dark / AMOLED / Light preview theme toggle
        String initialThemeVal = RamblerWaveformPreviewView.PREVIEW_THEME_AUTO.equals(waveformPreviewTheme)
                ? (pal.isDark
                        ? RamblerWaveformPreviewView.PREVIEW_THEME_DARK
                        : RamblerWaveformPreviewView.PREVIEW_THEME_LIGHT)
                : waveformPreviewTheme;
        RamblerUiKit.InlineChipGroup themeChips = RamblerUiKit.createInlineChoiceChips(
                this,
                new String[]{
                        RamblerWaveformPreviewView.PREVIEW_THEME_DARK,
                        RamblerWaveformPreviewView.PREVIEW_THEME_AMOLED,
                        RamblerWaveformPreviewView.PREVIEW_THEME_LIGHT
                },
                new String[]{
                        RamblerText.get(this, R.string.rambler_wf_theme_dark),
                        RamblerText.get(this, R.string.rambler_wf_theme_amoled),
                        RamblerText.get(this, R.string.rambler_wf_theme_light)
                },
                new int[]{0xFF1F2229, 0xFF000000, 0xFFF4F2EE},
                initialThemeVal,
                chosen -> {
                    waveformPreviewTheme = chosen;
                    preview.setPreviewTheme(chosen);
                });
        themeChips.view.setTag("waveform_preview_theme_toggle");
        LinearLayout.LayoutParams themeLp = matchWrap();
        themeLp.topMargin = dp(10);
        previewCard.addView(themeChips.view, themeLp);

        LinearLayout.LayoutParams previewCardLp = matchWrap();
        previewCardLp.bottomMargin = dp(10);
        contentContainer.addView(previewCard, previewCardLp);

        // 1-tap Waveform Presets card
        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_wf_section_presets));
        LinearLayout presetsCard = new LinearLayout(this);
        presetsCard.setOrientation(LinearLayout.VERTICAL);
        presetsCard.setPadding(dp(16), dp(13), dp(16), dp(14));
        presetsCard.setBackground(RamblerUiKit.groupedCardBackground(
                this, RamblerUiKit.CardPosition.SINGLE, false));
        registerRowKey("waveform_presets", presetsCard);

        TextView presetsSub = new TextView(this);
        presetsSub.setText(RamblerText.get(this, R.string.rambler_wf_presets_desc));
        presetsSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        presetsSub.setTextColor(pal.secondary);
        LinearLayout.LayoutParams pSubLp = matchWrap();
        pSubLp.bottomMargin = dp(10);
        presetsCard.addView(presetsSub, pSubLp);

        List<RamblerSettingsCatalog.WaveformPreset> presets = RamblerSettingsCatalog.WAVEFORM_PRESETS;
        String[] presetIds = new String[presets.size()];
        String[] presetLabels = new String[presets.size()];
        int[] presetDots = new int[presets.size()];
        for (int i = 0; i < presets.size(); i++) {
            presetIds[i] = presets.get(i).id;
            presetLabels[i] = presets.get(i).localizedLabel(this);
            presetDots[i] = presets.get(i).dotColor;
        }

        final Runnable[] updateInPlace = new Runnable[1];
        RamblerUiKit.InlineChipGroup presetChips = RamblerUiKit.createInlineChoiceChips(
                this,
                presetIds,
                presetLabels,
                presetDots,
                RamblerSettingsCatalog.findMatchingPresetId(snapRef[0]),
                chosenId -> {
                    RamblerSettingsCatalog.WaveformPreset preset =
                            RamblerSettingsCatalog.findPresetById(chosenId);
                    if (preset != null) {
                        RamblerWaveformSettings.writePreset(this, preset.snapshot);
                        if (updateInPlace[0] != null) {
                            updateInPlace[0].run();
                        }
                    }
                });
        presetChips.view.setTag("waveform_presets_chips");
        presetsCard.addView(presetChips.view, matchWrap());

        LinearLayout.LayoutParams presetsCardLp = matchWrap();
        presetsCardLp.bottomMargin = dp(6);
        contentContainer.addView(presetsCard, presetsCardLp);

        // Customize grouped stack (5 rows updated in place)
        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_wf_section_customize));
        LinearLayout customGroup = RamblerUiKit.createCardGroup(this, false);

        RowHandle listeningRow = addGroupRow(
                customGroup,
                "listening_animation",
                RamblerText.get(this, R.string.rambler_wf_row_listening_title),
                RamblerText.get(this, R.string.rambler_wf_row_listening_summary),
                displayListening(snapRef[0].getListeningStyle()),
                true,
                () -> RamblerWaveformDialogs.showAnimationChoiceDialog(
                        this,
                        RamblerText.get(this, R.string.rambler_wf_row_listening_title),
                        RamblerText.get(this, R.string.rambler_wf_dialog_listening_sub),
                        resolveTextArray(LISTENING_LABEL_RES),
                        resolveTextArray(LISTENING_DESC_RES),
                        LISTENING_VALUES,
                        snapRef[0].getListeningStyle(),
                        snapRef[0],
                        false,
                        selected -> {
                            RamblerWaveformSettings.writeListeningStyle(this, selected);
                            updateInPlace[0].run();
                        }));

        RowHandle processingRow = addGroupRow(
                customGroup,
                "processing_animation",
                RamblerText.get(this, R.string.rambler_wf_row_processing_title),
                "",
                "",
                !snapRef[0].isStock(),
                () -> RamblerWaveformDialogs.showAnimationChoiceDialog(
                        this,
                        RamblerText.get(this, R.string.rambler_wf_row_processing_title),
                        RamblerText.get(this, R.string.rambler_wf_dialog_processing_sub),
                        resolveTextArray(PROCESSING_LABEL_RES),
                        resolveTextArray(PROCESSING_DESC_RES),
                        PROCESSING_VALUES,
                        snapRef[0].getProcessingStyle(),
                        snapRef[0],
                        true,
                        selected -> {
                            RamblerWaveformSettings.writeProcessingStyle(this, selected);
                            updateInPlace[0].run();
                        }));

        RowHandle listeningColorRow = addGroupRow(
                customGroup,
                "listening_color",
                RamblerText.get(this, R.string.rambler_wf_row_listening_color_title),
                "",
                "",
                !snapRef[0].isStock(),
                () -> {
                    SharedPreferences p = RamblerWaveformSettings.preferencesOrNull(this);
                    openColorDialog(
                            RamblerText.get(this, R.string.rambler_wf_dialog_listening_color_title),
                            snapRef[0].getListeningColorValue(),
                            RamblerWaveformSettings.readListeningColorSelection(p),
                            RamblerWaveformSettings.readListeningCustomColor(p),
                            snapRef[0],
                            false,
                            updateInPlace[0]);
                });

        RowHandle processingColorRow = addGroupRow(
                customGroup,
                "processing_color",
                RamblerText.get(this, R.string.rambler_wf_row_processing_color_title),
                "",
                "",
                !snapRef[0].isStock(),
                () -> {
                    SharedPreferences p = RamblerWaveformSettings.preferencesOrNull(this);
                    openColorDialog(
                            RamblerText.get(this, R.string.rambler_wf_dialog_processing_color_title),
                            snapRef[0].getProcessingColorValue(),
                            RamblerWaveformSettings.readProcessingColorSelection(p),
                            RamblerWaveformSettings.readProcessingCustomColor(p),
                            snapRef[0],
                            true,
                            updateInPlace[0]);
                });

        LinearLayout tuningGroup = RamblerUiKit.createCardGroup(this, false);
        RowHandle tuningRow = addGroupRow(
                tuningGroup,
                "hex_tuning",
                RamblerText.get(this, R.string.rambler_wf_row_tuning_title),
                "",
                "",
                !snapRef[0].isStock(),
                () -> RamblerWaveformDialogs.showTuningDialog(
                        this,
                        snapRef[0],
                        (glowLook, spacing, glow, response) -> {
                            RamblerWaveformSettings.writeTuning(
                                    this, glowLook, spacing, glow, response);
                            updateInPlace[0].run();
                        }));

        addGroupToParent(contentContainer, customGroup);

        LinearLayout tuningBody = new LinearLayout(this);
        tuningBody.setOrientation(LinearLayout.VERTICAL);
        addGroupToParent(tuningBody, tuningGroup);
        addAdvancedSection(
                "waveform",
                RamblerText.get(this, R.string.rambler_adv_waveform_summary),
                this::countChangedWaveformTuning,
                tuningBody);

        updateInPlace[0] = () -> {
            SharedPreferences prefs = RamblerWaveformSettings.preferencesOrNull(this);
            RamblerWaveformSettings.SettingsSnapshot snap =
                    RamblerWaveformSettings.snapshotFromPreferences(prefs);
            snapRef[0] = snap;
            boolean hexEnabled = !snap.isStock();
            if (!hexEnabled && previewStage != HexDotScopeSimulation.Stage.RECORDING) {
                previewStage = HexDotScopeSimulation.Stage.RECORDING;
                stageSegment.setSelectedIndex(0);
            }
            stageSegment.setSegmentEnabled(1, hexEnabled);
            stageSegment.setSegmentEnabled(2, hexEnabled);
            preview.setPreviewState(snap, previewStage);
            presetChips.setSelectedValue(RamblerSettingsCatalog.findMatchingPresetId(snap));

            listeningRow.badgeView.setText(displayListening(snap.getListeningStyle()));

            String stockLabel = RamblerText.get(this, R.string.rambler_wf_badge_stock);
            String selectHexHint = RamblerText.get(this, R.string.rambler_wf_select_hex_hint);

            processingRow.summaryView.setText(hexEnabled
                    ? RamblerText.get(this, R.string.rambler_wf_row_processing_summary)
                    : selectHexHint);
            processingRow.badgeView.setText(
                    hexEnabled ? displayProcessing(snap.getProcessingStyle()) : stockLabel);
            processingRow.setEnabledState(hexEnabled, pal);

            listeningColorRow.summaryView.setText(hexEnabled
                    ? RamblerText.get(this, R.string.rambler_wf_row_listening_color_summary)
                    : selectHexHint);
            listeningColorRow.badgeView.setText(
                    hexEnabled ? displayColor(snap.getListeningColorValue(), false) : stockLabel);
            listeningColorRow.setEnabledState(hexEnabled, pal);

            processingColorRow.summaryView.setText(hexEnabled
                    ? RamblerText.get(this, R.string.rambler_wf_row_processing_color_summary)
                    : selectHexHint);
            processingColorRow.badgeView.setText(
                    hexEnabled ? displayColor(snap.getProcessingColorValue(), true) : stockLabel);
            processingColorRow.setEnabledState(hexEnabled, pal);

            tuningRow.summaryView.setText(hexEnabled
                    ? RamblerText.get(this, R.string.rambler_wf_row_tuning_summary)
                    : selectHexHint);
            tuningRow.badgeView.setText(hexEnabled ? displayTuning(snap) : stockLabel);
            tuningRow.setEnabledState(hexEnabled, pal);
        };
        updateInPlace[0].run();
    }

    // =========================================================================
    // AI WRITE & SAVED PROMPTS (Writing Tools V2)
    // =========================================================================

    private int countChangedWaveformTuning() {
        RamblerWaveformSettings.SettingsSnapshot snap =
                RamblerWaveformSettings.snapshotFromPreferences(
                        RamblerWaveformSettings.preferencesOrNull(this));
        int changed = RamblerWaveformSettings.DEFAULT_GLOW_LOOK.equals(snap.getGlowLook()) ? 0 : 1;
        changed += snap.getDotSpacingDp() != RamblerWaveformSettings.DEFAULT_DOT_SPACING_DP ? 1 : 0;
        changed += snap.getGlowIntensity() != RamblerWaveformSettings.DEFAULT_GLOW_INTENSITY ? 1 : 0;
        changed += snap.getVoiceResponse() != RamblerWaveformSettings.DEFAULT_VOICE_RESPONSE ? 1 : 0;
        return changed;
    }

    private void buildWritingToolsSection() {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        boolean chipsBarOn = RamblerEnhancementsSettings.readWritingToolsSavedPromptsBarEnabled(this);
        List<RamblerWritingToolsPrompts.SavedPrompt> savedPrompts =
                RamblerWritingToolsPrompts.readPrompts(this);
        Set<String> hiddenBuiltIns =
                RamblerWritingToolsPrompts.readHiddenBuiltInStyles(this);
        String placement = RamblerWritingToolsPrompts.readMainPanelPlacement(this);

        RamblerWritingToolsByokClient.Config byokConfig =
                RamblerWritingToolsByokClient.readConfig(this);
        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_hub_byok_title));
        LinearLayout byokGroup = RamblerUiKit.createCardGroup(this, false);
        String byokSubtitle;
        if (byokConfig.hasCredentials()) {
            List<String> byokParts = new ArrayList<String>();
            byokParts.add(RamblerText.format(
                    this,
                    R.string.rambler_hub_byok_summary_configured,
                    byokConfig.providerLabel(),
                    byokConfig.model,
                    byokConfig.maskedKey(this)));
            if (!byokConfig.enabled) {
                byokParts.add(RamblerText.get(this, R.string.rambler_stats_badge_paused));
            }
            byokSubtitle = joinMiddleDot(byokParts);
        } else {
            byokSubtitle = RamblerText.get(this, R.string.rambler_ai_edits_summary_empty);
        }
        boolean byokPaused = !byokConfig.isReady() && byokConfig.hasCredentials();
        addGroupRow(
                byokGroup,
                "writing_tools_byok_config",
                RamblerText.format(
                        this,
                        R.string.rambler_ai_edits_use,
                        byokConfig.isReady()
                                ? byokConfig.serviceName()
                                : RamblerText.get(this, R.string.rambler_ai_google)),
                byokSubtitle,
                RamblerText.get(
                        this,
                        byokConfig.isReady()
                                ? R.string.rambler_wt_byok_badge_change
                                : byokPaused
                                        ? R.string.rambler_ai_turn_on
                                        : R.string.rambler_hub_byok_badge_setup),
                true,
                () -> {
                    if (byokPaused) {
                        turnOnAiService();
                        return;
                    }
                    RamblerWritingToolsDialogs.showByokConfigDialog(
                            this, this::refreshUiPreservingScroll, false);
                });
        addGroupToggleRow(
                byokGroup,
                "writing_tools_byok_enabled",
                RamblerText.get(this, R.string.rambler_wt_byok_toggle_title),
                null,
                RamblerText.get(this, R.string.rambler_wt_byok_toggle_summary),
                byokConfig.isReady(),
                checked -> {
                    if (checked && !byokConfig.hasCredentials()) {
                        RamblerWritingToolsDialogs.showByokConfigDialog(
                                this, this::refreshUiPreservingScroll, false);
                        refreshUiPreservingScroll();
                        return;
                    }
                    if (!RamblerWritingToolsByokClient.writeEnabled(this, checked)) {
                        showToast(RamblerText.get(this, R.string.rambler_wt_byok_toggle_err));
                    }
                    refreshUiPreservingScroll();
                });
        addGroupToParent(contentContainer, byokGroup);

        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_wt_sec_header));
        LinearLayout wtGroup = RamblerUiKit.createCardGroup(this, false);
        addGroupToggleRow(
                wtGroup,
                "writing_tools_saved_prompts_bar",
                RamblerText.get(this, R.string.rambler_wt_row_bar_title),
                null,
                RamblerText.get(this, R.string.rambler_wt_row_bar_summary),
                chipsBarOn,
                checked -> {
                    if (!RamblerEnhancementsSettings.writeWritingToolsSavedPromptsBarEnabled(this, checked)) {
                        showToast(RamblerText.get(this, R.string.rambler_wt_toast_bar_err));
                    }
                    refreshUiPreservingScroll();
                });
        if (chipsBarOn) {
            addGroupRow(
                    wtGroup,
                    "writing_tools_main_placement",
                    RamblerText.get(this, R.string.rambler_wt_row_placement_title),
                    RamblerText.get(this, R.string.rambler_wt_row_placement_summary),
                    RamblerWritingToolsPrompts.placementLabel(this, placement),
                    true,
                    () -> showWritingToolsPlacementDialog(placement));
        }
        addGroupToParent(contentContainer, wtGroup);

        addSectionHeader(
                contentContainer,
                RamblerText.format(this, R.string.rambler_wt_sec_saved_prompts, savedPrompts.size()));
        addSectionNote(contentContainer, R.string.rambler_note_saved_prompts);
        LinearLayout promptsGroup = RamblerUiKit.createCardGroup(this, false);

        for (int i = 0; i < savedPrompts.size(); i++) {
            final int index = i;
            final RamblerWritingToolsPrompts.SavedPrompt prompt = savedPrompts.get(i);
            String preview = prompt.instruction.length() > 110
                    ? prompt.instruction.substring(0, 110) + "\u2026"
                    : prompt.instruction;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(12), dp(14), dp(10));
            card.setClickable(true);
            card.setFocusable(true);
            Runnable editPrompt = () -> RamblerWritingToolsDialogs.showPromptEditorDialog(
                    this,
                    prompt,
                    saved -> {
                        showToast(RamblerText.format(
                                this, R.string.rambler_wt_toast_prompt_saved, saved.displayLabel()));
                        refreshUiPreservingScroll();
                    },
                    () -> showConfirmDialog(
                            RamblerText.format(
                                    this, R.string.rambler_wt_dialog_delete_title, prompt.displayLabel()),
                            RamblerText.get(this, R.string.rambler_wt_dialog_delete_msg),
                            () -> {
                                RamblerWritingToolsPrompts.deletePrompt(this, prompt.id);
                                showToast(RamblerText.get(this, R.string.rambler_wt_toast_prompt_deleted));
                                refreshUiPreservingScroll();
                            }));
            card.setOnClickListener(v -> editPrompt.run());

            LinearLayout titleRow = new LinearLayout(this);
            titleRow.setOrientation(LinearLayout.HORIZONTAL);
            titleRow.setGravity(Gravity.CENTER_VERTICAL);

            FrameLayout pinStarBtn = RamblerUiKit.createIconButton(
                    this,
                    prompt.showInMainPanel
                            ? RamblerUiKit.IconType.STAR_FILLED
                            : RamblerUiKit.IconType.STAR_OUTLINE,
                    RamblerText.get(this, R.string.rambler_wt_cd_pin_bar),
                    prompt.showInMainPanel,
                    pal,
                    () -> {
                        boolean next = !prompt.showInMainPanel;
                        RamblerWritingToolsPrompts.setPromptInMainPanel(this, prompt.id, next);
                        showToast(RamblerText.format(
                                this,
                                next
                                        ? R.string.rambler_wt_toast_added_bar
                                        : R.string.rambler_wt_toast_removed_bar,
                                prompt.displayLabel()));
                        refreshUiPreservingScroll();
                    });
            pinStarBtn.setTag("pin_prompt_" + prompt.id);
            LinearLayout.LayoutParams starLp = new LinearLayout.LayoutParams(dp(34), dp(34));
            starLp.rightMargin = dp(10);
            titleRow.addView(pinStarBtn, starLp);

            TextView titleView = new TextView(this);
            titleView.setText(prompt.displayLabel());
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            titleView.setTypeface(RamblerUiKit.FONT_REGULAR);
            titleView.setTextColor(pal.primary);
            titleView.setSingleLine(true);
            titleView.setEllipsize(TextUtils.TruncateAt.END);
            titleRow.addView(titleView, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

            if (!prompt.service.isEmpty()) {
                TextView svcPill = new TextView(this);
                svcPill.setText(RamblerWritingToolsByokClient.serviceName(prompt.service));
                svcPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                svcPill.setTypeface(RamblerUiKit.FONT_REGULAR);
                svcPill.setTextColor(pal.secondary);
                LinearLayout.LayoutParams svcLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                svcLp.leftMargin = dp(8);
                titleRow.addView(svcPill, svcLp);
            }
            card.addView(titleRow, matchWrap());

            TextView summaryView = new TextView(this);
            summaryView.setText(preview);
            summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            summaryView.setTextColor(pal.secondary);
            LinearLayout.LayoutParams sumLp = matchWrap();
            sumLp.topMargin = dp(5);
            card.addView(summaryView, sumLp);

            LinearLayout actionsRow = new LinearLayout(this);
            actionsRow.setOrientation(LinearLayout.HORIZONTAL);
            actionsRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams actLp = matchWrap();
            actLp.topMargin = dp(9);

            TextView barStatusChip = RamblerUiKit.createPillButton(
                    this,
                    RamblerText.get(
                            this,
                            prompt.showInMainPanel
                                    ? R.string.rambler_wt_pill_on_bar
                                    : R.string.rambler_wt_pill_off_bar),
                    prompt.showInMainPanel,
                    pal,
                    () -> {
                        boolean next = !prompt.showInMainPanel;
                        RamblerWritingToolsPrompts.setPromptInMainPanel(this, prompt.id, next);
                        showToast(RamblerText.format(
                                this,
                                next
                                        ? R.string.rambler_wt_toast_added_bar
                                        : R.string.rambler_wt_toast_removed_bar,
                                prompt.displayLabel()));
                        refreshUiPreservingScroll();
                    });
            barStatusChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            barStatusChip.setPadding(dp(11), dp(5), dp(11), dp(5));
            barStatusChip.setMinimumHeight(dp(32));
            LinearLayout.LayoutParams barBtnLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            barBtnLp.rightMargin = dp(6);
            actionsRow.addView(barStatusChip, barBtnLp);

            if (index > 0) {
                FrameLayout upBtn = RamblerUiKit.createIconButton(
                        this,
                        RamblerUiKit.IconType.ARROW_UP,
                        RamblerText.get(this, R.string.rambler_wt_cd_move_up),
                        false,
                        pal,
                        () -> {
                            RamblerWritingToolsPrompts.movePrompt(this, index, index - 1);
                            refreshUiPreservingScroll();
                        });
                LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(dp(34), dp(34));
                btnLp.rightMargin = dp(6);
                actionsRow.addView(upBtn, btnLp);
            }
            if (index < savedPrompts.size() - 1) {
                FrameLayout downBtn = RamblerUiKit.createIconButton(
                        this,
                        RamblerUiKit.IconType.ARROW_DOWN,
                        RamblerText.get(this, R.string.rambler_wt_cd_move_down),
                        false,
                        pal,
                        () -> {
                            RamblerWritingToolsPrompts.movePrompt(this, index, index + 1);
                            refreshUiPreservingScroll();
                        });
                LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(dp(34), dp(34));
                btnLp.rightMargin = dp(6);
                actionsRow.addView(downBtn, btnLp);
            }

            View spacer = new View(this);
            actionsRow.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1.0f));

            FrameLayout editBtn = RamblerUiKit.createIconButton(
                    this,
                    RamblerUiKit.IconType.EDIT,
                    RamblerText.get(this, R.string.rambler_common_edit),
                    false,
                    pal,
                    editPrompt);
            editBtn.setTag("edit_prompt_" + prompt.id);
            LinearLayout.LayoutParams editLp = new LinearLayout.LayoutParams(dp(34), dp(34));
            editLp.rightMargin = dp(6);
            actionsRow.addView(editBtn, editLp);

            FrameLayout deleteBtn = RamblerUiKit.createIconButton(
                    this,
                    RamblerUiKit.IconType.DELETE,
                    RamblerText.get(this, R.string.rambler_common_delete),
                    false,
                    pal,
                    () -> showConfirmDialog(
                            RamblerText.format(
                                    this, R.string.rambler_wt_dialog_delete_title, prompt.displayLabel()),
                            RamblerText.get(this, R.string.rambler_wt_dialog_delete_msg),
                            () -> {
                                RamblerWritingToolsPrompts.deletePrompt(this, prompt.id);
                                showToast(RamblerText.get(this, R.string.rambler_wt_toast_prompt_deleted));
                                refreshUiPreservingScroll();
                            }));
            actionsRow.addView(deleteBtn, new LinearLayout.LayoutParams(dp(34), dp(34)));
            card.addView(actionsRow, actLp);

            RamblerUiKit.setSearchText(card, prompt.instruction);
            promptsGroup.addView(card, matchWrap());
            if (index == 0) {
                registerRowKey("writing_tools_saved_prompts", card);
            }
        }

        RowHandle addRow = addGroupRow(
                promptsGroup,
                savedPrompts.isEmpty() ? "writing_tools_saved_prompts" : null,
                RamblerText.get(this, R.string.rambler_wt_row_add_prompt_title),
                RamblerText.get(
                        this,
                        savedPrompts.isEmpty()
                                ? R.string.rambler_wt_row_add_prompt_empty
                                : R.string.rambler_wt_row_add_prompt_more),
                null,
                true,
                () -> RamblerWritingToolsDialogs.showPromptEditorDialog(
                        this,
                        null,
                        saved -> {
                            showToast(RamblerText.format(
                                    this, R.string.rambler_wt_toast_prompt_saved, saved.displayLabel()));
                            refreshUiPreservingScroll();
                        },
                        null));
        if (addRow != null && savedPrompts.isEmpty()) {
            registerRowKey("writing_tools_saved_prompts", addRow.card);
        }
        addGroupToParent(contentContainer, promptsGroup);

        int totalBuiltIns = RamblerWritingToolsPrompts.BUILT_IN_STYLES.size();
        int visibleBuiltIns = 0;
        for (RamblerWritingToolsPrompts.BuiltInStyle style
                : RamblerWritingToolsPrompts.BUILT_IN_STYLES) {
            if (!hiddenBuiltIns.contains(style.key)) {
                visibleBuiltIns++;
            }
        }
        addSectionHeader(
                contentContainer,
                RamblerText.format(
                        this, R.string.rambler_wt_sec_builtin, visibleBuiltIns, totalBuiltIns));
        LinearLayout builtInGroup = RamblerUiKit.createCardGroup(this, false);
        for (final RamblerWritingToolsPrompts.BuiltInStyle style
                : RamblerWritingToolsPrompts.BUILT_IN_STYLES) {
            boolean visible = !hiddenBuiltIns.contains(style.key);
            addGroupToggleRow(
                    builtInGroup,
                    "writing_tools_builtin_" + style.key,
                    style.displayLabel(this),
                    null,
                    style.displaySummary(this),
                    visible,
                    checked -> {
                        if (!RamblerWritingToolsPrompts.setBuiltInStyleVisible(
                                this, style.key, checked)) {
                            showToast(RamblerText.get(this, R.string.rambler_wt_toast_builtin_err));
                        }
                        refreshUiPreservingScroll();
                    });
        }
        if (!hiddenBuiltIns.isEmpty()) {
            addGroupRow(
                    builtInGroup,
                    null,
                    RamblerText.get(this, R.string.rambler_wt_row_show_all_builtin),
                    RamblerText.get(this, R.string.rambler_wt_row_show_all_builtin_summary),
                    null,
                    true,
                    () -> {
                        RamblerWritingToolsPrompts.resetBuiltInStyles(this);
                        showToast(RamblerText.get(this, R.string.rambler_wt_toast_builtin_restored));
                        refreshUiPreservingScroll();
                    });
        }
        addGroupToParent(contentContainer, builtInGroup);

        TextView tip = new TextView(this);
        tip.setText(RamblerText.get(this, R.string.rambler_wt_tip));
        tip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tip.setTextColor(pal.secondary);
        LinearLayout.LayoutParams tipLp = matchWrap();
        tipLp.topMargin = dp(6);
        tipLp.bottomMargin = dp(8);
        contentContainer.addView(tip, tipLp);
    }

    private void showWritingToolsPlacementDialog(String currentPlacement) {
        final String[] keys = new String[] {
                RamblerWritingToolsPrompts.PLACEMENT_AFTER_FIRST,
                RamblerWritingToolsPrompts.PLACEMENT_FIRST,
                RamblerWritingToolsPrompts.PLACEMENT_AFTER_BUILTIN
        };
        final String[] labels = new String[] {
                RamblerWritingToolsPrompts.placementLabel(this, keys[0]),
                RamblerWritingToolsPrompts.placementLabel(this, keys[1]),
                RamblerWritingToolsPrompts.placementLabel(this, keys[2])
        };
        int checked = 0;
        for (int i = 0; i < keys.length; i++) {
            if (keys[i].equals(currentPlacement)) {
                checked = i;
                break;
            }
        }
        AlertDialog placementDialog = new AlertDialog.Builder(this)
                .setTitle(RamblerText.get(this, R.string.rambler_wt_dialog_placement_title))
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    RamblerWritingToolsPrompts.writeMainPanelPlacement(this, keys[which]);
                    dialog.dismiss();
                    refreshUiPreservingScroll();
                })
                .setNegativeButton(RamblerText.get(this, R.string.rambler_common_cancel), null)
                .create();
        RamblerUiKit.showM3Dialog(placementDialog);
    }

    // =========================================================================
    // CUSTOM INSTRUCTIONS & APP RULES (with Starter Templates)
    // =========================================================================

    private void buildCustomInstructionsSection() {
        ensureInstalledAppsLoadedAsync();
        String current = RamblerMuseStatsBridge.readCustomInstruction(this).trim();
        List<RamblerCustomInstructionRules.Rule> rules =
                RamblerCustomInstructionRules.readRules(this);
        java.util.Set<String> disabledApps =
                RamblerCustomInstructionRules.readDisabledApps(this);
        Map<String, String> labels = packageLabelCache;

        int unusedNote = cloudOnlyNote();
        if (unusedNote != 0) {
            LinearLayout notice = RamblerUiKit.createCardGroup(this, false);
            RowHandle noticeRow = addGroupRow(
                    notice,
                    "styles_not_used",
                    RamblerText.get(this, unusedNote),
                    RamblerText.get(this, R.string.rambler_cloud_only_styles),
                    RamblerText.get(this, R.string.rambler_wt_byok_badge_change),
                    true,
                    () -> openSection(SECTION_LOCAL_ASR));
            noticeRow.badgeView.setTextColor(RamblerWaveformDialogs.palette(this).accent);
            addGroupToParent(contentContainer, notice);
        }
        addSectionNote(contentContainer, R.string.rambler_note_custom_instructions);
        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_ci_sec_default));
        LinearLayout defGroup = RamblerUiKit.createCardGroup(this, false);
        addGroupRow(
                defGroup,
                "default_instruction",
                RamblerText.get(this, R.string.rambler_ci_row_default_title),
                current.isEmpty()
                        ? RamblerText.get(this, R.string.rambler_ci_row_default_empty)
                        : current,
                RamblerText.get(
                        this,
                        current.isEmpty()
                                ? R.string.rambler_hub_badge_empty
                                : R.string.rambler_ci_badge_fallback),
                true,
                () -> showDefaultInstructionDialog(current));

        if (!current.isEmpty() && rules.isEmpty()) {
            addGroupRow(
                    defGroup,
                    null,
                    RamblerText.get(this, R.string.rambler_ci_row_selected_only_title),
                    RamblerText.get(this, R.string.rambler_ci_row_selected_only_summary),
                    null,
                    true,
                    () -> withInstalledApps((apps, map) -> RamblerAppRuleDialogs.showAppPickerDialog(
                            this,
                            RamblerText.get(this, R.string.rambler_ci_picker_selected_title),
                            RamblerText.get(this, R.string.rambler_ci_picker_selected_sub),
                            Collections.<String>emptyList(),
                            apps,
                            picked -> {
                                if (picked.isEmpty()) {
                                    showToast(RamblerText.get(
                                            this, R.string.rambler_ci_toast_no_apps_unchanged));
                                    return;
                                }
                                RamblerCustomInstructionRules.Rule rule =
                                        new RamblerCustomInstructionRules.Rule(
                                                "rule_" + System.currentTimeMillis(),
                                                RamblerText.get(
                                                        this, R.string.rambler_app_rule_default_name),
                                                current,
                                                picked,
                                                false);
                                RamblerCustomInstructionRules.upsertRule(this, rule);
                                RamblerMuseStatsBridge.writeCustomInstruction(this, "");
                                showToast(RamblerText.quantity(
                                        this, R.plurals.rambler_ci_toast_applied_apps, picked.size()));
                                refreshUiPreservingScroll();
                            })));
        }
        addGroupToParent(contentContainer, defGroup);

        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_ci_sec_app_rules));
        LinearLayout appRulesGroup = RamblerUiKit.createCardGroup(this, false);
        for (RamblerCustomInstructionRules.Rule rule : rules) {
            String appSummary = RamblerCustomInstructionRules.formatPackageList(
                    this, rule.packages, labels, 4);
            String promptPreview = rule.instruction.isEmpty()
                    ? RamblerText.get(this, R.string.rambler_ci_overrides_only)
                    : (rule.instruction.length() > 96
                            ? rule.instruction.substring(0, 96) + "…"
                            : rule.instruction);
            String modeTag = rule.combineWithDefault
                    ? RamblerText.get(this, R.string.rambler_ci_mode_plus_default)
                    : "";
            String overrideBadges = rule.formatBehaviorOverrideBadges(this);
            StringBuilder summaryBuilder = new StringBuilder(appSummary).append(modeTag);
            if (!overrideBadges.isEmpty()) {
                summaryBuilder.append('\n').append(overrideBadges);
            }
            summaryBuilder.append('\n').append(promptPreview);
            addGroupRow(
                    appRulesGroup,
                    null,
                    rule.displayName(this),
                    summaryBuilder.toString(),
                    RamblerText.quantity(this, R.plurals.rambler_count_app, rule.packages.size()),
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
                                showToast(RamblerText.format(
                                        this, R.string.rambler_wt_toast_prompt_saved, updated.displayName(this)));
                                refreshUiPreservingScroll();
                            },
                            () -> showConfirmDialog(
                                    RamblerText.format(
                                            this, R.string.rambler_wt_dialog_delete_title, rule.displayName(this)),
                                    RamblerText.get(this, R.string.rambler_ci_delete_rule_msg),
                                    () -> {
                                        RamblerCustomInstructionRules.deleteRule(this, rule.id);
                                        showToast(RamblerText.get(this, R.string.rambler_ci_toast_rule_deleted));
                                        refreshUiPreservingScroll();
                                    }))))
                    .attachAppIcons(this, rule.packages, labels)
                    .alsoFind(rule.instruction);
        }

        addGroupRow(
                appRulesGroup,
                "app_rules",
                RamblerText.get(this, R.string.rambler_ci_row_add_app_rule_title),
                RamblerText.get(this, R.string.rambler_ci_row_add_app_rule_summary),
                null,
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
                            showToast(RamblerText.format(
                                    this, R.string.rambler_ci_toast_rule_added, created.displayName(this)));
                            refreshUiPreservingScroll();
                        },
                        null)));
        addGroupToParent(contentContainer, appRulesGroup);

        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_ci_sec_locale_rules));
        LinearLayout localeGroup = RamblerUiKit.createCardGroup(this, false);
        List<RamblerCustomInstructionRules.LocaleRule> localeRules =
                RamblerCustomInstructionRules.readLocaleRules(this);
        for (RamblerCustomInstructionRules.LocaleRule localeRule : localeRules) {
            String preview = localeRule.instruction.length() > 96
                    ? localeRule.instruction.substring(0, 96) + "…"
                    : localeRule.instruction;
            String title = localeRule.displayLabel().equalsIgnoreCase(localeRule.localeTag)
                    ? localeRule.localeTag
                    : (localeRule.displayLabel() + " (" + localeRule.localeTag + ")");
            addGroupRow(
                    localeGroup,
                    null,
                    title,
                    preview,
                    localeRule.enabled
                            ? localeRule.localeTag
                            : RamblerText.get(this, R.string.rambler_stats_badge_paused),
                    true,
                    () -> RamblerAppRuleDialogs.showLocaleRuleEditorDialog(
                            this,
                            localeRule,
                            updated -> {
                                RamblerCustomInstructionRules.upsertLocaleRule(
                                        this, updated, localeRule.localeTag);
                                showToast(RamblerText.format(
                                        this, R.string.rambler_ci_toast_locale_saved, updated.localeTag));
                                refreshUiPreservingScroll();
                            },
                            () -> showConfirmDialog(
                                    RamblerText.format(
                                            this, R.string.rambler_ci_delete_locale_title, title),
                                    RamblerText.get(this, R.string.rambler_ci_delete_locale_msg),
                                    () -> {
                                        RamblerCustomInstructionRules.deleteLocaleRule(
                                                this, localeRule.localeTag);
                                        showToast(RamblerText.get(
                                                this, R.string.rambler_ci_toast_locale_deleted));
                                        refreshUiPreservingScroll();
                                    }))).alsoFind(localeRule.instruction);
        }
        addGroupRow(
                localeGroup,
                "locale_rules",
                RamblerText.get(this, R.string.rambler_ci_row_add_locale_title),
                RamblerText.get(this, R.string.rambler_ci_row_add_locale_summary),
                localeRules.isEmpty()
                        ? RamblerText.get(this, R.string.rambler_common_add)
                        : RamblerText.quantity(this, R.plurals.rambler_count_saved, localeRules.size()),
                true,
                () -> RamblerAppRuleDialogs.showLocaleRuleEditorDialog(
                        this,
                        null,
                        created -> {
                            RamblerCustomInstructionRules.upsertLocaleRule(this, created, null);
                            showToast(RamblerText.format(
                                    this, R.string.rambler_ci_toast_locale_added, created.localeTag));
                            refreshUiPreservingScroll();
                        },
                        null));
        addGroupToParent(contentContainer, localeGroup);

        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_ci_sec_exclusions));
        LinearLayout exclGroup = RamblerUiKit.createCardGroup(this, false);
        addGroupRow(
                exclGroup,
                "disabled_apps",
                RamblerText.get(this, R.string.rambler_ci_row_disabled_title),
                disabledApps.isEmpty()
                        ? RamblerText.get(this, R.string.rambler_ci_row_disabled_summary)
                        : RamblerCustomInstructionRules.formatPackageList(this, disabledApps, labels, 5),
                RamblerText.quantity(this, R.plurals.rambler_count_app, disabledApps.size()),
                true,
                () -> withInstalledApps((apps, map) -> RamblerAppRuleDialogs.showAppPickerDialog(
                        this,
                        RamblerText.get(this, R.string.rambler_ci_row_disabled_title),
                        RamblerText.get(this, R.string.rambler_ci_picker_disabled_sub),
                        disabledApps,
                        apps,
                        picked -> {
                            RamblerCustomInstructionRules.writeDisabledApps(this, picked);
                            showToast(picked.isEmpty()
                                    ? RamblerText.get(this, R.string.rambler_ci_toast_disabled_cleared)
                                    : RamblerText.quantity(
                                            this, R.plurals.rambler_ci_toast_disabled_apps, picked.size()));
                            refreshUiPreservingScroll();
                        })))
                .attachAppIcons(this, new ArrayList<String>(disabledApps), labels);
        addGroupToParent(contentContainer, exclGroup);
    }

    private void showDefaultInstructionDialog(String current) {
        ScrollView scroll = new ScrollView(this);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(20), dp(12), dp(20), dp(6));
        scroll.addView(container, matchWrap());

        EditText input = new EditText(this);
        input.setHint(RamblerText.get(this, R.string.rambler_ci_dialog_default_hint));
        input.setText(current == null ? "" : current);
        input.setSelection(input.getText().length());
        input.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setMinLines(3);
        input.setMaxLines(8);
        input.setGravity(Gravity.TOP | Gravity.START);
        RamblerUiKit.styleInput(this, input);
        container.addView(input, matchWrap());

        List<RamblerUiKit.TemplateChip> templates = new ArrayList<RamblerUiKit.TemplateChip>();
        templates.add(new RamblerUiKit.TemplateChip(
                RamblerText.get(this, R.string.rambler_app_rule_tmpl_clean_concise),
                "Remove filler words, fix grammar, and keep phrasing clear and concise without changing my meaning."));
        templates.add(new RamblerUiKit.TemplateChip(
                RamblerText.get(this, R.string.rambler_app_rule_tmpl_casual_chat),
                "Use relaxed, natural conversational phrasing. Skip unnecessary formality and avoid trailing periods on short replies."));
        templates.add(new RamblerUiKit.TemplateChip(
                RamblerText.get(this, R.string.rambler_ci_tmpl_prof_email),
                "Write in polished, polite professional prose with clear paragraph breaks and proper punctuation."));
        templates.add(new RamblerUiKit.TemplateChip(
                RamblerText.get(this, R.string.rambler_app_rule_tmpl_bullet_notes),
                "Format ideas as concise, scannable bullet points with clear action items."));
        templates.add(new RamblerUiKit.TemplateChip(
                RamblerText.get(this, R.string.rambler_locale_rule_tmpl_uk),
                "Use British English spelling (colour, organise, realise) and natural UK phrasing."));
        final boolean[] syncingDefaultTemplate = {false};
        RamblerUiKit.TemplateChipStrip defaultStrip = RamblerUiKit.addStarterTemplateStrip(
                this,
                container,
                RamblerText.get(this, R.string.rambler_prod_starter_templates_header),
                templates,
                chip -> {
                    syncingDefaultTemplate[0] = true;
                    try {
                        input.setText(chip.value);
                        input.setSelection(chip.value.length());
                    } finally {
                        syncingDefaultTemplate[0] = false;
                    }
                });
        Runnable syncDefaultStrip = () -> {
            String cur = input.getText() == null ? "" : input.getText().toString().trim();
            for (RamblerUiKit.TemplateChip template : templates) {
                if (cur.equals(template.value)) {
                    defaultStrip.setSelectedLabel(template.label);
                    return;
                }
            }
            defaultStrip.clearSelection();
        };
        syncDefaultStrip.run();
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!syncingDefaultTemplate[0]) {
                    syncDefaultStrip.run();
                }
            }
        });

        AlertDialog defaultInstrDialog = new AlertDialog.Builder(this)
                .setTitle(RamblerText.get(this, R.string.rambler_ci_dialog_default_title))
                .setView(scroll)
                .setPositiveButton(RamblerText.get(this, R.string.rambler_common_save), (ignored, which) -> {
                    String value = input.getText() == null ? "" : input.getText().toString();
                    boolean ok = RamblerMuseStatsBridge.writeCustomInstruction(this, value);
                    showToast(RamblerText.get(
                            this,
                            ok
                                    ? (value.trim().isEmpty()
                                            ? R.string.rambler_ci_toast_default_cleared
                                            : R.string.rambler_ci_toast_default_saved)
                                    : R.string.rambler_ci_toast_default_err));
                    refreshUiPreservingScroll();
                })
                .setNegativeButton(RamblerText.get(this, R.string.rambler_common_cancel), null)
                .create();
        RamblerUiKit.showM3Dialog(defaultInstrDialog);
    }

    // =========================================================================
    // DICTATION & RELIABILITY (No-Flicker In-Place Toggles + Inline 1-Tap Chips)
    // =========================================================================

    /** The space bar and the toolbar button come with every patch, their switches always show. */
    private int dictationSummary() {
        return RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                || RamblerDynamicConfig.FEATURE_APP_CONTEXT
                || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                ? R.string.rambler_hub_dictation_summary
                : R.string.rambler_hub_dictation_summary_start;
    }

    private static int wordsSummary() {
        if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            return R.string.rambler_hub_words_summary_names;
        }
        return RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                || RamblerDynamicConfig.FEATURE_CONTACT_NAMES
                ? R.string.rambler_hub_words_summary
                : R.string.rambler_hub_words_summary_fixes;
    }

    private void buildDictationBehaviorSection() {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        boolean productivity = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        boolean cursor = RamblerDynamicConfig.FEATURE_CURSOR_EDITING;

        // How you start
        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_beh_sec_start));
        LinearLayout startGroup = RamblerUiKit.createCardGroup(this, true);
        boolean spacebarEnabled =
                RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(this);
        boolean gesturesEnabled = RamblerEnhancementsSettings.readSpacebarGesturesEnabled(this);
        final boolean[] spacebarEnabledRef = {spacebarEnabled};
        final boolean[] gesturesEnabledRef = {gesturesEnabled};
        final String[] spacebarModeRef = {
                RamblerEnhancementsSettings.readSpacebarLongPressMode(this)
        };
        final boolean[] pauseEnabledRef = {
                RamblerDynamicConfig.FEATURE_PAUSE_RESUME
                        && RamblerEnhancementsSettings.readPauseResumeEnabled(this)
        };

        RamblerSpacebarGestureGuideView gestureGuide = new RamblerSpacebarGestureGuideView(this);
        indentSubOption(gestureGuide);
        gestureGuide.updateState(spacebarModeRef[0], pauseEnabledRef[0]);

        final View[] spacebarChildren = new View[2];
        Runnable syncGestureGuide = () -> {
            gestureGuide.updateState(spacebarModeRef[0], pauseEnabledRef[0]);
            gestureGuide.setVisibility(
                    (spacebarEnabledRef[0] && gesturesEnabledRef[0]) ? View.VISIBLE : View.GONE);
            RamblerUiKit.updateGroupCorners(this, startGroup);
        };

        addGroupToggleRow(
                startGroup,
                "spacebar_long_press",
                RamblerText.get(this, R.string.rambler_beh_spacebar_title),
                null,
                RamblerText.get(this, R.string.rambler_beh_spacebar_summary),
                spacebarEnabled,
                checked -> {
                    spacebarEnabledRef[0] = checked;
                    RamblerEnhancementsSettings.writeSpacebarLongPressRamblerEnabled(this, checked);
                    for (View child : spacebarChildren) {
                        if (child != null) {
                            child.setVisibility(checked ? View.VISIBLE : View.GONE);
                        }
                    }
                    syncGestureGuide.run();
                });
        LinearLayout spacebarModeCard = buildSpacebarModeChipCard(pal, chosen -> {
            spacebarModeRef[0] = chosen;
            gestureGuide.updateState(spacebarModeRef[0], pauseEnabledRef[0]);
        });
        indentSubOption(spacebarModeCard);
        spacebarModeCard.setVisibility(spacebarEnabled ? View.VISIBLE : View.GONE);
        registerRowKey("spacebar_mode", spacebarModeCard);
        startGroup.addView(spacebarModeCard, matchWrap());
        spacebarChildren[0] = spacebarModeCard;
        LinearLayout gesturesRow = addGroupToggleRow(
                startGroup,
                "spacebar_gestures",
                RamblerText.get(this, R.string.rambler_beh_spacebar_gestures_title),
                null,
                RamblerText.get(this, R.string.rambler_beh_spacebar_gestures_summary),
                gesturesEnabled,
                checked -> {
                    gesturesEnabledRef[0] = checked;
                    RamblerEnhancementsSettings.writeSpacebarGesturesEnabled(this, checked);
                    syncGestureGuide.run();
                });
        indentSubOption(gesturesRow);
        gesturesRow.setVisibility(spacebarEnabled ? View.VISIBLE : View.GONE);
        spacebarChildren[1] = gesturesRow;
        gestureGuide.setVisibility((spacebarEnabled && gesturesEnabled) ? View.VISIBLE : View.GONE);
        startGroup.addView(gestureGuide, matchWrap());
        addGroupToggleRow(
                startGroup,
                "toolbar_button",
                RamblerText.get(this, R.string.rambler_beh_toolbar_title),
                null,
                RamblerText.get(this, R.string.rambler_beh_toolbar_summary),
                RamblerEnhancementsSettings.readToolbarButtonEnabled(this),
                checked -> {
                    RamblerEnhancementsSettings.writeToolbarButtonEnabled(this, checked);
                    RamblerToolbarAccessPoint.refreshRegisteredControllers(this);
                });
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                || RamblerDynamicConfig.FEATURE_LOCAL_TINYASR) {
            addGroupToggleRow(
                    startGroup,
                    "swap_toolbar_mic_menu",
                    RamblerText.get(this, R.string.rambler_beh_swap_mic_menu_title),
                    null,
                    RamblerText.get(this, R.string.rambler_beh_swap_mic_menu_summary),
                    RamblerEnhancementsSettings.readSwapToolbarMicMenu(this),
                    checked -> {
                        RamblerEnhancementsSettings.writeSwapToolbarMicMenu(this, checked);
                        RamblerToolbarMicSwap.refresh(this);
                    });
        }
        addGroupToParent(contentContainer, startGroup);

        // While you're speaking
        LinearLayout speakingGroup = RamblerUiKit.createCardGroup(this, true);
        if (RamblerDynamicConfig.FEATURE_PAUSE_RESUME) {
            boolean pauseOn = RamblerEnhancementsSettings.readPauseResumeEnabled(this);
            final LinearLayout[] pausePeekRowRef = {null};
            addGroupToggleRow(
                    speakingGroup,
                    "pause_resume_dictation",
                    RamblerText.get(this, R.string.rambler_beh_pause_resume_title),
                    RamblerText.get(this, R.string.rambler_ci_badge_experimental),
                    RamblerText.get(this, R.string.rambler_beh_pause_resume_summary),
                    pauseOn,
                    checked -> {
                        pauseEnabledRef[0] = checked;
                        RamblerEnhancementsSettings.writePauseResumeEnabled(this, checked);
                        gestureGuide.updateState(spacebarModeRef[0], pauseEnabledRef[0]);
                        if (pausePeekRowRef[0] != null) {
                            pausePeekRowRef[0].setVisibility(checked ? View.VISIBLE : View.GONE);
                            RamblerUiKit.updateGroupCorners(this, speakingGroup);
                        }
                    });
            boolean peekOn = RamblerEnhancementsSettings.readPauseTranscriptPeek(this);
            LinearLayout peekPreview = buildPausePeekMiniPreview(pal, peekOn);
            LinearLayout peekRow = addGroupToggleRowWithPreview(
                    speakingGroup,
                    "pause_transcript_peek",
                    RamblerText.get(this, R.string.rambler_pause_peek_title),
                    RamblerText.get(this, R.string.rambler_pause_peek_summary),
                    peekOn,
                    peekPreview,
                    checked -> {
                        RamblerEnhancementsSettings.writePauseTranscriptPeek(this, checked);
                        peekPreview.setAlpha(checked ? 1.0f : 0.58f);
                    });
            indentSubOption(peekRow);
            peekRow.setVisibility(pauseOn ? View.VISIBLE : View.GONE);
            pausePeekRowRef[0] = peekRow;
        }
        if (productivity && RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON) {
            addGroupToggleRow(
                    speakingGroup,
                    "minimize_keyboard_button",
                    RamblerText.get(this, R.string.rambler_beh_minimize_btn_title),
                    null,
                    RamblerText.get(this, R.string.rambler_beh_minimize_btn_summary),
                    RamblerEnhancementsSettings.readMinimizeKeyboardButtonEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeMinimizeKeyboardButtonEnabled(
                            this, checked));
        }
        if (productivity) {
            final int[] maxSecRef = {RamblerEnhancementsSettings.readMaxSessionSeconds(this)};
            final RowHandle[] durationRowRef = {null};
            durationRowRef[0] = addGroupRow(
                    speakingGroup,
                    "max_duration",
                    RamblerText.get(this, R.string.rambler_beh_duration_title),
                    RamblerText.format(
                            this,
                            R.string.rambler_beh_duration_summary,
                            RamblerTextPipeline.formatDurationLabel(this, maxSecRef[0])),
                    RamblerTextPipeline.formatDurationBadge(this, maxSecRef[0]),
                    true,
                    () -> RamblerProductivityDialogs.showSessionDurationDialog(
                            this,
                            maxSecRef[0],
                            chosen -> {
                                RamblerEnhancementsSettings.writeMaxSessionSeconds(this, chosen);
                                maxSecRef[0] = chosen;
                                String label = RamblerTextPipeline.formatDurationLabel(this, chosen);
                                durationRowRef[0].summaryView.setText(RamblerText.format(
                                        this, R.string.rambler_beh_duration_summary, label));
                                durationRowRef[0].badgeView.setText(
                                        RamblerTextPipeline.formatDurationBadge(this, chosen));
                                showToast(RamblerText.format(
                                        this, R.string.rambler_beh_duration_toast, label));
                            }));
        }
        if (speakingGroup.getChildCount() > 0) {
            addSectionHeader(
                    contentContainer, RamblerText.get(this, R.string.rambler_beh_sec_speaking));
            addGroupToParent(contentContainer, speakingGroup);
        }

        // Sound and vibration
        if (productivity) {
            buildDictationFeedbackGroup(pal);
        }

        // How your text comes out
        LinearLayout textGroup = RamblerUiKit.createCardGroup(this, false);
        if (cursor) {
            addGroupToggleRow(
                    textGroup,
                    "append_only",
                    RamblerText.get(this, R.string.rambler_beh_append_title),
                    null,
                    cloudOnlySummary(R.string.rambler_beh_append_summary),
                    RamblerEnhancementsSettings.readAppendOnly(this),
                    checked -> RamblerEnhancementsSettings.writeAppendOnly(this, checked));
        }
        if (productivity) {
            addGroupToggleRow(
                    textGroup,
                    "strip_trailing_period",
                    RamblerText.get(this, R.string.rambler_beh_strip_period_title),
                    null,
                    RamblerText.get(this, R.string.rambler_beh_strip_period_summary),
                    RamblerEnhancementsSettings.readStripTrailingPeriod(this),
                    checked -> RamblerEnhancementsSettings.writeStripTrailingPeriod(this, checked));
        }
        if (RamblerDynamicConfig.FEATURE_APP_CONTEXT) {
            addGroupToggleRow(
                    textGroup,
                    "app_context",
                    RamblerText.get(this, R.string.rambler_beh_app_ctx_title),
                    null,
                    cloudOnlySummary(R.string.rambler_beh_app_ctx_summary),
                    RamblerEnhancementsSettings.readAppContextEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeAppContextEnabled(this, checked));
        }
        if (textGroup.getChildCount() > 0) {
            addSectionHeader(
                    contentContainer, RamblerText.get(this, R.string.rambler_beh_sec_behavior));
            addGroupToParent(contentContainer, textGroup);
        }

        // Advanced: editing and reliability options that need some technical knowledge.
        LinearLayout advancedBody = new LinearLayout(this);
        advancedBody.setOrientation(LinearLayout.VERTICAL);
        LinearLayout editingGroup = RamblerUiKit.createCardGroup(this, false);
        if (cursor) {
            addGroupToggleRow(
                    editingGroup,
                    "cursor_editing",
                    RamblerText.get(this, R.string.rambler_beh_cursor_title),
                    null,
                    cloudOnlySummary(R.string.rambler_beh_cursor_summary),
                    RamblerEnhancementsSettings.readCursorEditingEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeCursorEditingEnabled(this, checked));
            addGroupToggleRow(
                    editingGroup,
                    "smart_cursor",
                    RamblerText.get(this, R.string.rambler_beh_smart_cursor_title),
                    null,
                    cloudOnlySummary(R.string.rambler_beh_smart_cursor_summary),
                    RamblerEnhancementsSettings.readSmartCursorAfterEditEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeSmartCursorAfterEditEnabled(this, checked));
            addGroupToggleRow(
                    editingGroup,
                    "reselect_after_edit",
                    RamblerText.get(this, R.string.rambler_beh_reselect_title),
                    null,
                    cloudOnlySummary(R.string.rambler_beh_reselect_summary),
                    RamblerEnhancementsSettings.readReselectAfterEditEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeReselectAfterEditEnabled(this, checked));
        }
        if (cursor || productivity) {
            addGroupToggleRow(
                    editingGroup,
                    "keep_transcript_undo",
                    RamblerText.get(this, R.string.rambler_beh_keep_undo_title),
                    null,
                    cloudOnlySummary(R.string.rambler_beh_keep_undo_summary),
                    RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(this),
                    checked -> RamblerEnhancementsSettings.writePreserveTranscriptOnUndoEnabled(
                            this, checked));
        }
        if (editingGroup.getChildCount() > 0) {
            addSectionHeader(advancedBody, RamblerText.get(this, R.string.rambler_adv_editing));
            addGroupToParent(advancedBody, editingGroup);
        }
        LinearLayout reliabilityGroup = RamblerUiKit.createCardGroup(this, false);
        if (productivity) {
            addGroupToggleRow(
                    reliabilityGroup,
                    "auto_parallel_retry",
                    RamblerText.get(this, R.string.rambler_beh_retry_title),
                    null,
                    RamblerEnhancementsSettings.VOICE_ENGINE_AUTO.equals(
                            RamblerEnhancementsSettings.readVoiceEngine(this))
                            ? RamblerText.get(this, R.string.rambler_beh_retry_summary)
                            : cloudOnlySummary(R.string.rambler_beh_retry_summary),
                    RamblerEnhancementsSettings.readAutoParallelRetryEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeAutoParallelRetryEnabled(
                            this, checked));
            if (RamblerDynamicConfig.FEATURE_ROTATION_GRACE) {
                addGroupToggleRow(
                        reliabilityGroup,
                        "survive_screen_rotation",
                        RamblerText.get(this, R.string.rambler_beh_rotation_title),
                        null,
                        RamblerText.get(this, R.string.rambler_beh_rotation_summary),
                        RamblerEnhancementsSettings.readSurviveScreenRotation(this),
                        checked -> RamblerEnhancementsSettings.writeSurviveScreenRotation(this, checked));
                addGroupToggleRow(
                        reliabilityGroup,
                        "rescue_detached_transcript",
                        RamblerText.get(this, R.string.rambler_beh_rescue_title),
                        null,
                        cloudOnlySummary(R.string.rambler_beh_rescue_summary),
                        RamblerEnhancementsSettings.readRescueDetachedTranscript(this),
                        checked -> RamblerEnhancementsSettings.writeRescueDetachedTranscript(this, checked));
            }
        }
        if (reliabilityGroup.getChildCount() > 0) {
            addSectionHeader(advancedBody, RamblerText.get(this, R.string.rambler_adv_reliability));
            addGroupToParent(advancedBody, reliabilityGroup);
        }
        if (advancedBody.getChildCount() > 0) {
            addAdvancedSection(
                    "behavior",
                    RamblerText.get(this, R.string.rambler_adv_behavior_summary),
                    this::countChangedDictationOptions,
                    advancedBody);
        }
    }

    private void buildDictationFeedbackGroup(RamblerWaveformDialogs.Palette pal) {
        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_beh_sec_feedback));
        LinearLayout feedbackGroup = RamblerUiKit.createCardGroup(this, true);

        addGroupToggleRow(
                feedbackGroup,
                "dictation_haptics",
                RamblerText.get(this, R.string.rambler_beh_haptics_title),
                null,
                RamblerText.get(this, R.string.rambler_beh_haptics_summary),
                RamblerEnhancementsSettings.readDictationHapticsEnabled(this),
                checked -> {
                    RamblerEnhancementsSettings.writeDictationHapticsEnabled(this, checked);
                    if (checked) {
                        RamblerDictationHaptics.playListeningCue(this, true);
                    }
                });

        boolean soundsOn = RamblerEnhancementsSettings.readDictationSoundsEnabled(this);
        final View[] soundChildren = new View[3];

        addGroupToggleRow(
                feedbackGroup,
                "dictation_sounds",
                RamblerText.get(this, R.string.rambler_beh_sounds_title),
                null,
                RamblerText.get(this, R.string.rambler_beh_sounds_summary),
                soundsOn,
                checked -> {
                    RamblerEnhancementsSettings.writeDictationSoundsEnabled(this, checked);
                    int vis = checked ? View.VISIBLE : View.GONE;
                    for (View child : soundChildren) {
                        if (child != null) {
                            child.setVisibility(vis);
                        }
                    }
                    RamblerUiKit.updateGroupCorners(this, feedbackGroup);
                    if (checked) {
                        String style = RamblerEnhancementsSettings.readDictationSoundsStyle(this);
                        String volume = RamblerEnhancementsSettings.readDictationSoundsVolume(this);
                        boolean audible = RamblerDictationSounds.previewCue(
                                this, style, volume, RamblerDictationSounds.Cue.START);
                        if (!audible) {
                            showToast(RamblerText.get(this, R.string.rambler_beh_toast_silent_cues));
                        }
                    } else {
                        RamblerDictationSounds.cancelAudition();
                    }
                });

        // Child 1: Inline Sound style 1-tap chips + ▶ Commit preview pill
        LinearLayout soundStyleCard = buildSoundStyleChipCard(pal);
        soundStyleCard.setVisibility(soundsOn ? View.VISIBLE : View.GONE);
        indentSubOption(soundStyleCard);
        registerRowKey("sound_style", soundStyleCard);
        feedbackGroup.addView(soundStyleCard, matchWrap());
        soundChildren[0] = soundStyleCard;

        // Child 2: Inline Sound volume 1-tap chips (Subtle | Balanced | Crisp)
        LinearLayout soundVolumeCard = buildSoundVolumeChipCard(pal);
        soundVolumeCard.setVisibility(soundsOn ? View.VISIBLE : View.GONE);
        indentSubOption(soundVolumeCard);
        registerRowKey("sound_volume", soundVolumeCard);
        feedbackGroup.addView(soundVolumeCard, matchWrap());
        soundChildren[1] = soundVolumeCard;

        // Child 3: Headphones & earbuds only toggle
        LinearLayout headphonesCard = addGroupToggleRow(
                feedbackGroup,
                "headphones_only",
                RamblerText.get(this, R.string.rambler_beh_headphones_title),
                null,
                RamblerText.get(this, R.string.rambler_beh_headphones_summary),
                RamblerEnhancementsSettings.readDictationSoundsHeadphonesOnly(this),
                checked -> RamblerEnhancementsSettings.writeDictationSoundsHeadphonesOnly(
                        this, checked));
        indentSubOption(headphonesCard);
        headphonesCard.setVisibility(soundsOn ? View.VISIBLE : View.GONE);
        soundChildren[2] = headphonesCard;

        addGroupToParent(contentContainer, feedbackGroup);
    }

    private LinearLayout buildSoundStyleChipCard(RamblerWaveformDialogs.Palette pal) {
        String currentStyle = RamblerEnhancementsSettings.readDictationSoundsStyle(this);
        LinearLayout card = new LinearLayout(this);
        card.setTag("sound_style_chip_card");
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(13), dp(16), dp(14));

        LinearLayout topLine = new LinearLayout(this);
        topLine.setOrientation(LinearLayout.HORIZONTAL);
        topLine.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = new TextView(this);
        titleView.setText(RamblerText.get(this, R.string.rambler_beh_sound_style_title));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleView.setTypeface(RamblerUiKit.FONT_REGULAR);
        titleView.setTextColor(pal.primary);
        topLine.addView(titleView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView commitPreviewBtn = RamblerUiKit.createPillButton(
                this,
                RamblerText.get(this, R.string.rambler_beh_sound_commit_preview),
                true,
                pal,
                () -> {
                    String style = RamblerEnhancementsSettings.readDictationSoundsStyle(this);
                    String volume = RamblerEnhancementsSettings.readDictationSoundsVolume(this);
                    boolean audible = RamblerDictationSounds.previewCue(
                            this, style, volume, RamblerDictationSounds.Cue.DONE);
                    if (!audible) {
                        showToast(RamblerText.get(this, R.string.rambler_beh_toast_silent_audition));
                    }
                });
        commitPreviewBtn.setTag("sound_style_commit_preview");
        commitPreviewBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        commitPreviewBtn.setPadding(dp(12), dp(6), dp(12), dp(6));
        commitPreviewBtn.setMinimumHeight(dp(36));
        topLine.addView(commitPreviewBtn);
        card.addView(topLine, matchWrap());

        TextView descView = new TextView(this);
        descView.setText(RamblerDictationSounds.describeStyle(this, currentStyle));
        descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        descView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams descLp = matchWrap();
        descLp.topMargin = dp(3);
        descLp.bottomMargin = dp(10);
        card.addView(descView, descLp);

        String[] labels = new String[SOUND_STYLE_VALUES.length];
        for (int i = 0; i < SOUND_STYLE_VALUES.length; i++) {
            labels[i] = RamblerDictationSounds.displayStyleName(this, SOUND_STYLE_VALUES[i]);
        }
        RamblerUiKit.InlineChipGroup chips = RamblerUiKit.createInlineChoiceChips(
                this,
                SOUND_STYLE_VALUES,
                labels,
                null,
                currentStyle,
                chosen -> {
                    RamblerEnhancementsSettings.writeDictationSoundsStyle(this, chosen);
                    descView.setText(RamblerDictationSounds.describeStyle(this, chosen));
                    String volume = RamblerEnhancementsSettings.readDictationSoundsVolume(this);
                    boolean audible = RamblerDictationSounds.previewCue(
                            this, chosen, volume, RamblerDictationSounds.Cue.START);
                    if (!audible) {
                        showToast(RamblerText.get(this, R.string.rambler_beh_toast_silent_audition));
                    }
                });
        chips.view.setTag("sound_style_chips");
        card.addView(chips.view, matchWrap());
        return card;
    }

    private LinearLayout buildSoundVolumeChipCard(RamblerWaveformDialogs.Palette pal) {
        String currentVolume = RamblerEnhancementsSettings.readDictationSoundsVolume(this);
        LinearLayout card = new LinearLayout(this);
        card.setTag("sound_volume_chip_card");
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(13), dp(16), dp(14));

        TextView titleView = new TextView(this);
        titleView.setText(RamblerText.get(this, R.string.rambler_beh_sound_volume_title));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleView.setTypeface(RamblerUiKit.FONT_REGULAR);
        titleView.setTextColor(pal.primary);
        card.addView(titleView, matchWrap());

        TextView descView = new TextView(this);
        descView.setText(describeSoundVolume(currentVolume));
        descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        descView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams descLp = matchWrap();
        descLp.topMargin = dp(3);
        descLp.bottomMargin = dp(10);
        card.addView(descView, descLp);

        RamblerUiKit.InlineChipGroup chips = RamblerUiKit.createInlineChoiceChips(
                this,
                SOUND_VOLUME_VALUES,
                resolveTextArray(SOUND_VOLUME_CHIP_LABEL_RES),
                null,
                currentVolume,
                chosen -> {
                    RamblerEnhancementsSettings.writeDictationSoundsVolume(this, chosen);
                    descView.setText(describeSoundVolume(chosen));
                    String style = RamblerEnhancementsSettings.readDictationSoundsStyle(this);
                    boolean audible = RamblerDictationSounds.previewCue(
                            this, style, chosen, RamblerDictationSounds.Cue.START);
                    if (!audible) {
                        showToast(RamblerText.get(this, R.string.rambler_beh_toast_silent_audition));
                    }
                });
        chips.view.setTag("sound_volume_chips");
        card.addView(chips.view, matchWrap());
        return card;
    }

    private LinearLayout buildSpacebarModeChipCard(
            RamblerWaveformDialogs.Palette pal,
            RamblerUiKit.StringSelectionConsumer onModeChanged) {
        String currentMode = RamblerEnhancementsSettings.readSpacebarLongPressMode(this);
        LinearLayout card = new LinearLayout(this);
        card.setTag("spacebar_mode_chip_card");
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(13), dp(16), dp(14));

        TextView titleView = new TextView(this);
        titleView.setText(RamblerText.get(this, R.string.rambler_beh_spacebar_mode_title));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleView.setTypeface(RamblerUiKit.FONT_REGULAR);
        titleView.setTextColor(pal.primary);
        card.addView(titleView, matchWrap());

        TextView descView = new TextView(this);
        descView.setText(describeSpacebarMode(currentMode));
        descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        descView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams descLp = matchWrap();
        descLp.topMargin = dp(3);
        descLp.bottomMargin = dp(10);
        card.addView(descView, descLp);

        RamblerUiKit.InlineChipGroup chips = RamblerUiKit.createInlineChoiceChips(
                this,
                SPACEBAR_MODE_VALUES,
                resolveTextArray(SPACEBAR_MODE_CHIP_LABEL_RES),
                null,
                currentMode,
                chosen -> {
                    RamblerEnhancementsSettings.writeSpacebarLongPressMode(this, chosen);
                    descView.setText(describeSpacebarMode(chosen));
                    if (onModeChanged != null) {
                        onModeChanged.onSelected(chosen);
                    }
                });
        chips.view.setTag("spacebar_mode_chips");
        card.addView(chips.view, matchWrap());
        return card;
    }

    private String describeSoundVolume(String volume) {
        String normalized = RamblerEnhancementsSettings.normalizeDictationSoundsVolume(volume);
        if (RamblerEnhancementsSettings.SOUND_VOLUME_LOUD.equals(normalized)) {
            return RamblerText.get(this, R.string.rambler_beh_sound_vol_crisp_desc);
        }
        if (RamblerEnhancementsSettings.SOUND_VOLUME_MEDIUM.equals(normalized)) {
            return RamblerText.get(this, R.string.rambler_beh_sound_vol_balanced_desc);
        }
        return RamblerText.get(this, R.string.rambler_beh_sound_vol_subtle_desc);
    }

    // =========================================================================
    // LIVE TRANSCRIPTION PREVIEW (Experimental)
    // =========================================================================

    private String formatLivePreviewHubBadge() {
        if (!RamblerEnhancementsSettings.readLivePreviewEnabled(this)) {
            return RamblerText.get(this, R.string.rambler_lp_badge_experimental);
        }
        String style = RamblerEnhancementsSettings.readLivePreviewStyle(this);
        String lang = RamblerEnhancementsSettings.readLivePreviewLanguageMode(this);
        String styleLabel = RamblerEnhancementsSettings.LIVE_PREVIEW_STYLE_DOCKED.equals(style)
                ? RamblerText.get(this, R.string.rambler_lp_badge_docked)
                : RamblerText.get(this, R.string.rambler_lp_badge_pill);
        String langLabel = RamblerEnhancementsSettings.LIVE_PREVIEW_LANG_AUTO.equals(lang)
                ? RamblerText.get(this, R.string.rambler_lp_badge_auto)
                : RamblerText.get(this, R.string.rambler_lp_badge_fast);
        return styleLabel + " \u00B7 " + langLabel;
    }

    private void buildLivePreviewSection() {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        boolean enabled = RamblerEnhancementsSettings.readLivePreviewEnabled(this);
        final String[] styleRef = {RamblerEnhancementsSettings.readLivePreviewStyle(this)};
        final boolean[] compactRef = {RamblerEnhancementsSettings.readLivePreviewCompact(this)};
        final boolean[] waitingRef = {
                RamblerEnhancementsSettings.readLivePreviewShowWhileWaiting(this)
        };
        final boolean[] badgesRef = {
                RamblerEnhancementsSettings.readLivePreviewActiveBadges(this)
        };

        // Interactive live-preview mockup card (updates in place with zero rebuild flicker)
        LinearLayout mockupCard = new LinearLayout(this);
        mockupCard.setTag("live_preview_mockup_card");
        mockupCard.setOrientation(LinearLayout.VERTICAL);
        mockupCard.setPadding(dp(14), dp(12), dp(14), dp(14));
        mockupCard.setBackground(RamblerUiKit.groupedCardBackground(
                this, RamblerUiKit.CardPosition.SINGLE, false));
        mockupCard.setAlpha(enabled ? 1.0f : 0.65f);

        RamblerLivePreviewMockupView mockup = new RamblerLivePreviewMockupView(this);
        Runnable syncMockup = () -> mockup.setPreviewOptions(
                styleRef[0], compactRef[0], waitingRef[0], livePreviewWaitingStage, badgesRef[0]);
        syncMockup.run();

        RamblerUiKit.SegmentedControl stageSeg = RamblerUiKit.createSegmentedControl(
                this,
                new String[]{
                        RamblerText.get(this, R.string.rambler_lp_preview_stage_speaking),
                        RamblerText.get(this, R.string.rambler_lp_preview_stage_waiting)
                },
                livePreviewWaitingStage ? 1 : 0,
                idx -> {
                    livePreviewWaitingStage = (idx == 1);
                    syncMockup.run();
                });
        stageSeg.view.setTag("live_preview_mockup_stage");
        LinearLayout.LayoutParams segLp = matchWrap();
        segLp.bottomMargin = dp(10);
        mockupCard.addView(stageSeg.view, segLp);
        mockupCard.addView(mockup, matchWrap());

        LinearLayout.LayoutParams mockupCardLp = matchWrap();
        mockupCardLp.bottomMargin = dp(10);
        contentContainer.addView(mockupCard, mockupCardLp);

        LinearLayout masterGroup = RamblerUiKit.createCardGroup(this, false);
        addGroupToggleRow(
                masterGroup,
                "live_transcription_preview",
                RamblerText.get(this, R.string.rambler_beh_live_preview_title),
                RamblerText.get(this, R.string.rambler_lp_badge_experimental),
                RamblerText.get(this, R.string.rambler_beh_live_preview_summary),
                enabled,
                checked -> {
                    RamblerEnhancementsSettings.writeLivePreviewEnabled(this, checked);
                    refreshUiPreservingScroll();
                });
        addGroupToParent(contentContainer, masterGroup);

        if (enabled) {
            addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_lp_sec_appearance));
            LinearLayout appearanceGroup = RamblerUiKit.createCardGroup(this, false);
            LinearLayout styleCard = buildLivePreviewStyleChipCard(pal, chosen -> {
                styleRef[0] = chosen;
                syncMockup.run();
            });
            rowViewsByKey.put("live_preview_style", styleCard);
            appearanceGroup.addView(styleCard, matchWrap());

            LinearLayout linesCard = buildLivePreviewLinesChipCard(pal, nextCompact -> {
                compactRef[0] = nextCompact;
                syncMockup.run();
            });
            rowViewsByKey.put("live_preview_lines", linesCard);
            appearanceGroup.addView(linesCard, matchWrap());

            LinearLayout badgesInlinePreview = buildLivePreviewBadgesMiniPreview(pal, badgesRef[0]);
            addGroupToggleRowWithPreview(
                    appearanceGroup,
                    "live_preview_active_badges",
                    RamblerText.get(this, R.string.rambler_lp_badges_title),
                    RamblerText.get(this, R.string.rambler_lp_badges_summary),
                    badgesRef[0],
                    badgesInlinePreview,
                    checked -> {
                        badgesRef[0] = checked;
                        RamblerEnhancementsSettings.writeLivePreviewActiveBadges(this, checked);
                        badgesInlinePreview.setAlpha(checked ? 1.0f : 0.58f);
                        syncMockup.run();
                    });
            addGroupToParent(contentContainer, appearanceGroup);

            addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_lp_sec_behavior));
            LinearLayout behaviorGroup = RamblerUiKit.createCardGroup(this, false);
            LinearLayout langCard = buildLivePreviewLanguageChipCard(pal);
            rowViewsByKey.put("live_preview_language", langCard);
            behaviorGroup.addView(langCard, matchWrap());

            addGroupToggleRow(
                    behaviorGroup,
                    "live_preview_show_waiting",
                    RamblerText.get(this, R.string.rambler_lp_waiting_title),
                    null,
                    RamblerText.get(this, R.string.rambler_lp_waiting_summary),
                    waitingRef[0],
                    checked -> {
                        waitingRef[0] = checked;
                        RamblerEnhancementsSettings.writeLivePreviewShowWhileWaiting(this, checked);
                        syncMockup.run();
                    });
            addGroupToParent(contentContainer, behaviorGroup);
        }

        addSectionNote(contentContainer, RamblerText.get(this, R.string.rambler_lp_note) + " "
                + RamblerText.get(this, RamblerDynamicConfig.FEATURE_LOCAL_TINYASR
                        ? R.string.rambler_lp_note_offline_phone
                        : R.string.rambler_lp_note_offline_hidden));
    }

    private LinearLayout buildLivePreviewStyleChipCard(
            RamblerWaveformDialogs.Palette pal,
            RamblerUiKit.StringSelectionConsumer onStyleChanged) {
        String currentStyle = RamblerEnhancementsSettings.readLivePreviewStyle(this);
        String[] values = {
                RamblerEnhancementsSettings.LIVE_PREVIEW_STYLE_PILL,
                RamblerEnhancementsSettings.LIVE_PREVIEW_STYLE_DOCKED
        };
        String[] labels = {
                RamblerText.get(this, R.string.rambler_lp_style_pill),
                RamblerText.get(this, R.string.rambler_lp_style_docked)
        };
        LinearLayout card = new LinearLayout(this);
        card.setTag("live_preview_style_card");
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(13), dp(16), dp(14));

        TextView titleView = new TextView(this);
        titleView.setText(RamblerText.get(this, R.string.rambler_lp_style_title));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleView.setTypeface(RamblerUiKit.FONT_REGULAR);
        titleView.setTextColor(pal.primary);
        card.addView(titleView, matchWrap());

        TextView descView = new TextView(this);
        descView.setText(describeLivePreviewStyle(currentStyle));
        descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        descView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams descLp = matchWrap();
        descLp.topMargin = dp(3);
        descLp.bottomMargin = dp(10);
        card.addView(descView, descLp);

        RamblerUiKit.InlineChipGroup chips = RamblerUiKit.createInlineChoiceChips(
                this,
                values,
                labels,
                null,
                currentStyle,
                chosen -> {
                    RamblerEnhancementsSettings.writeLivePreviewStyle(this, chosen);
                    descView.setText(describeLivePreviewStyle(chosen));
                    if (onStyleChanged != null) {
                        onStyleChanged.onSelected(chosen);
                    }
                });
        chips.view.setTag("live_preview_style_chips");
        card.addView(chips.view, matchWrap());
        return card;
    }

    private LinearLayout buildLivePreviewLinesChipCard(
            RamblerWaveformDialogs.Palette pal, BooleanConsumer onCompactChanged) {
        boolean compact = RamblerEnhancementsSettings.readLivePreviewCompact(this);
        String current = compact ? "1" : "2";
        String[] values = {"2", "1"};
        String[] labels = {
                RamblerText.get(this, R.string.rambler_lp_lines_two),
                RamblerText.get(this, R.string.rambler_lp_lines_one)
        };
        LinearLayout card = new LinearLayout(this);
        card.setTag("live_preview_lines_card");
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(13), dp(16), dp(14));

        TextView titleView = new TextView(this);
        titleView.setText(RamblerText.get(this, R.string.rambler_lp_lines_title));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleView.setTypeface(RamblerUiKit.FONT_REGULAR);
        titleView.setTextColor(pal.primary);
        card.addView(titleView, matchWrap());

        TextView descView = new TextView(this);
        descView.setText(RamblerText.get(
                this,
                compact ? R.string.rambler_lp_lines_one_desc : R.string.rambler_lp_lines_two_desc));
        descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        descView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams descLp = matchWrap();
        descLp.topMargin = dp(3);
        descLp.bottomMargin = dp(10);
        card.addView(descView, descLp);

        RamblerUiKit.InlineChipGroup chips = RamblerUiKit.createInlineChoiceChips(
                this,
                values,
                labels,
                null,
                current,
                chosen -> {
                    boolean nextCompact = "1".equals(chosen);
                    RamblerEnhancementsSettings.writeLivePreviewCompact(this, nextCompact);
                    descView.setText(RamblerText.get(
                            this,
                            nextCompact
                                    ? R.string.rambler_lp_lines_one_desc
                                    : R.string.rambler_lp_lines_two_desc));
                    if (onCompactChanged != null) {
                        onCompactChanged.accept(nextCompact);
                    }
                });
        chips.view.setTag("live_preview_lines_chips");
        card.addView(chips.view, matchWrap());
        return card;
    }

    private LinearLayout buildLivePreviewLanguageChipCard(RamblerWaveformDialogs.Palette pal) {
        String currentLang = RamblerEnhancementsSettings.readLivePreviewLanguageMode(this);
        String[] values = {
                RamblerEnhancementsSettings.LIVE_PREVIEW_LANG_FAST,
                RamblerEnhancementsSettings.LIVE_PREVIEW_LANG_AUTO
        };
        String[] labels = {
                RamblerText.get(this, R.string.rambler_lp_lang_fast),
                RamblerText.get(this, R.string.rambler_lp_lang_auto)
        };
        LinearLayout card = new LinearLayout(this);
        card.setTag("live_preview_language_card");
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(13), dp(16), dp(14));

        TextView titleView = new TextView(this);
        titleView.setText(RamblerText.get(this, R.string.rambler_lp_lang_title));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleView.setTypeface(RamblerUiKit.FONT_REGULAR);
        titleView.setTextColor(pal.primary);
        card.addView(titleView, matchWrap());

        TextView descView = new TextView(this);
        descView.setText(describeLivePreviewLanguage(currentLang));
        descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        descView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams descLp = matchWrap();
        descLp.topMargin = dp(3);
        descLp.bottomMargin = dp(10);
        card.addView(descView, descLp);

        RamblerUiKit.InlineChipGroup chips = RamblerUiKit.createInlineChoiceChips(
                this,
                values,
                labels,
                null,
                currentLang,
                chosen -> {
                    RamblerEnhancementsSettings.writeLivePreviewLanguageMode(this, chosen);
                    descView.setText(describeLivePreviewLanguage(chosen));
                });
        chips.view.setTag("live_preview_language_chips");
        card.addView(chips.view, matchWrap());
        return card;
    }

    private String describeLivePreviewStyle(String style) {
        return RamblerEnhancementsSettings.LIVE_PREVIEW_STYLE_DOCKED.equals(
                RamblerEnhancementsSettings.normalizeLivePreviewStyle(style))
                ? RamblerText.get(this, R.string.rambler_lp_style_docked_desc)
                : RamblerText.get(this, R.string.rambler_lp_style_pill_desc);
    }

    private String describeLivePreviewLanguage(String mode) {
        return RamblerEnhancementsSettings.LIVE_PREVIEW_LANG_AUTO.equals(
                RamblerEnhancementsSettings.normalizeLivePreviewLanguageMode(mode))
                ? RamblerText.get(this, R.string.rambler_lp_lang_auto_desc)
                : RamblerText.get(this, R.string.rambler_lp_lang_fast_desc);
    }

    // =========================================================================
    // PRODUCTIVITY (In-Place Dependent Rows + M3 Expressive Groups)
    // =========================================================================

    private void buildProductivitySection() {
        ensureInstalledAppsLoadedAsync();

        // Group 1: Hands-free voice actions
        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_prod_sec_actions));
        LinearLayout actionsGroup = RamblerUiKit.createCardGroup(this, true);

        boolean sendOn = RamblerEnhancementsSettings.readVoiceSendEnabled(this);
        final String[] sendTriggersRef = {RamblerEnhancementsSettings.readVoiceSendTriggers(this)};
        final RowHandle[] sendTriggerRowRef = {null};
        addGroupToggleRow(
                actionsGroup,
                "voice_send",
                RamblerText.get(this, R.string.rambler_prod_voice_send_title),
                null,
                RamblerText.get(this, R.string.rambler_prod_voice_send_summary),
                sendOn,
                checked -> {
                    RamblerEnhancementsSettings.writeVoiceSendEnabled(this, checked);
                    if (sendTriggerRowRef[0] != null) {
                        sendTriggerRowRef[0].card.setVisibility(checked ? View.VISIBLE : View.GONE);
                        RamblerUiKit.updateGroupCorners(this, actionsGroup);
                    }
                });
        sendTriggerRowRef[0] = addGroupRow(
                actionsGroup,
                null,
                RamblerText.get(this, R.string.rambler_prod_send_triggers_title),
                sendTriggersRef[0].isEmpty()
                        ? RamblerText.get(this, R.string.rambler_prod_triggers_empty)
                        : sendTriggersRef[0],
                null,
                true,
                () -> showTextInputDialog(
                        RamblerText.get(this, R.string.rambler_prod_send_triggers_dialog),
                        RamblerText.get(this, R.string.rambler_prod_send_triggers_hint),
                        sendTriggersRef[0],
                        val -> {
                            RamblerEnhancementsSettings.writeVoiceSendTriggers(this, val);
                            sendTriggersRef[0] = RamblerEnhancementsSettings.readVoiceSendTriggers(this);
                            sendTriggerRowRef[0].summaryView.setText(sendTriggersRef[0].isEmpty()
                                    ? RamblerText.get(this, R.string.rambler_prod_triggers_empty)
                                    : sendTriggersRef[0]);
                            showToast(RamblerText.get(
                                    this, R.string.rambler_prod_toast_send_triggers_saved));
                        }));
        sendTriggerRowRef[0].card.setVisibility(sendOn ? View.VISIBLE : View.GONE);

        boolean searchOn = RamblerEnhancementsSettings.readVoiceSearchEnabled(this);
        final String[] searchTriggersRef = {RamblerEnhancementsSettings.readVoiceSearchTriggers(this)};
        final RowHandle[] searchTriggerRowRef = {null};
        addGroupToggleRow(
                actionsGroup,
                "voice_search",
                RamblerText.get(this, R.string.rambler_prod_voice_search_title),
                null,
                RamblerText.get(this, R.string.rambler_prod_voice_search_summary),
                searchOn,
                checked -> {
                    RamblerEnhancementsSettings.writeVoiceSearchEnabled(this, checked);
                    if (searchTriggerRowRef[0] != null) {
                        searchTriggerRowRef[0].card.setVisibility(checked ? View.VISIBLE : View.GONE);
                        RamblerUiKit.updateGroupCorners(this, actionsGroup);
                    }
                });
        searchTriggerRowRef[0] = addGroupRow(
                actionsGroup,
                null,
                RamblerText.get(this, R.string.rambler_prod_search_triggers_title),
                searchTriggersRef[0].isEmpty()
                        ? RamblerText.get(this, R.string.rambler_prod_triggers_empty)
                        : searchTriggersRef[0],
                null,
                true,
                () -> showTextInputDialog(
                        RamblerText.get(this, R.string.rambler_prod_search_triggers_dialog),
                        RamblerText.get(this, R.string.rambler_prod_search_triggers_hint),
                        searchTriggersRef[0],
                        val -> {
                            RamblerEnhancementsSettings.writeVoiceSearchTriggers(this, val);
                            searchTriggersRef[0] =
                                    RamblerEnhancementsSettings.readVoiceSearchTriggers(this);
                            searchTriggerRowRef[0].summaryView.setText(searchTriggersRef[0].isEmpty()
                                    ? RamblerText.get(this, R.string.rambler_prod_triggers_empty)
                                    : searchTriggersRef[0]);
                            showToast(RamblerText.get(
                                    this, R.string.rambler_prod_toast_search_triggers_saved));
                        }));
        searchTriggerRowRef[0].card.setVisibility(searchOn ? View.VISIBLE : View.GONE);
        addGroupToParent(contentContainer, actionsGroup);

        // Group 2: Search bars
        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_prod_sec_search_bars));
        LinearLayout searchBarsGroup = RamblerUiKit.createCardGroup(this, true);
        addGroupToggleRow(
                searchBarsGroup,
                "search_strip_period",
                RamblerText.get(this, R.string.rambler_prod_search_strip_title),
                null,
                RamblerText.get(this, R.string.rambler_prod_search_strip_summary),
                RamblerEnhancementsSettings.readSearchStripTrailingPeriod(this),
                checked -> RamblerEnhancementsSettings.writeSearchStripTrailingPeriod(this, checked));

        boolean autoSearchOn = RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(this);
        java.util.Set<String> autoSearchApps = RamblerEnhancementsSettings.readAutoSearchApps(this);
        final RowHandle[] autoSearchAppsRowRef = {null};
        Runnable updateAutoSearchRow = () -> {
            if (autoSearchAppsRowRef[0] == null) {
                return;
            }
            boolean enabledNow = RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(this);
            java.util.Set<String> appsNow = RamblerEnhancementsSettings.readAutoSearchApps(this);
            autoSearchAppsRowRef[0].card.setVisibility(
                    (enabledNow || !appsNow.isEmpty()) ? View.VISIBLE : View.GONE);
            autoSearchAppsRowRef[0].summaryView.setText(appsNow.isEmpty()
                    ? RamblerText.get(this, R.string.rambler_prod_auto_search_apps_empty)
                    : RamblerCustomInstructionRules.formatPackageList(
                            this, appsNow, packageLabelCache, 4));
            autoSearchAppsRowRef[0].badgeView.setText(appsNow.isEmpty()
                    ? RamblerText.get(this, R.string.rambler_prod_auto_search_badge_select)
                    : RamblerText.quantity(this, R.plurals.rambler_count_app, appsNow.size()));
            RamblerUiKit.updateGroupCorners(this, searchBarsGroup);
        };
        Runnable openAutoSearchAppPicker = () -> withInstalledApps((apps, map) ->
                RamblerAppRuleDialogs.showAppPickerDialog(
                        this,
                        RamblerText.get(this, R.string.rambler_prod_auto_search_picker_title),
                        RamblerText.get(this, R.string.rambler_prod_auto_search_picker_sub),
                        RamblerEnhancementsSettings.readAutoSearchApps(this),
                        apps,
                        picked -> {
                            RamblerEnhancementsSettings.writeAutoSearchApps(this, picked);
                            showToast(picked.isEmpty()
                                    ? RamblerText.get(
                                            this, R.string.rambler_prod_toast_auto_search_cleared)
                                    : RamblerText.quantity(
                                            this,
                                            R.plurals.rambler_prod_toast_auto_search_enabled,
                                            picked.size()));
                            updateAutoSearchRow.run();
                        }));
        addGroupToggleRow(
                searchBarsGroup,
                "auto_search",
                RamblerText.get(this, R.string.rambler_prod_auto_search_title),
                null,
                RamblerText.get(this, R.string.rambler_prod_auto_search_summary),
                autoSearchOn,
                checked -> {
                    RamblerEnhancementsSettings.writeAutoSearchOnCommitEnabled(this, checked);
                    updateAutoSearchRow.run();
                    if (checked && RamblerEnhancementsSettings.readAutoSearchApps(this).isEmpty()) {
                        openAutoSearchAppPicker.run();
                    }
                });
        String appsSubtitle = autoSearchApps.isEmpty()
                ? RamblerText.get(this, R.string.rambler_prod_auto_search_apps_empty)
                : RamblerCustomInstructionRules.formatPackageList(
                        this, autoSearchApps, packageLabelCache, 4);
        String appsBadge = autoSearchApps.isEmpty()
                ? RamblerText.get(this, R.string.rambler_prod_auto_search_badge_select)
                : RamblerText.quantity(this, R.plurals.rambler_count_app, autoSearchApps.size());
        autoSearchAppsRowRef[0] = addGroupRow(
                searchBarsGroup,
                null,
                RamblerText.get(this, R.string.rambler_prod_auto_search_apps_title),
                appsSubtitle,
                appsBadge,
                true,
                openAutoSearchAppPicker);
        autoSearchAppsRowRef[0].card.setVisibility(
                (autoSearchOn || !autoSearchApps.isEmpty()) ? View.VISIBLE : View.GONE);
        addGroupToParent(contentContainer, searchBarsGroup);

        // Group 3: Voice snippets
        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_prod_sec_snippets));
        LinearLayout snippetsGroup = RamblerUiKit.createCardGroup(this, false);
        List<RamblerTextPipeline.SnippetRule> snippets = RamblerTextPipeline.readSnippets(this);
        for (RamblerTextPipeline.SnippetRule snippet : snippets) {
            String preview = snippet.expansion.length() > 80
                    ? snippet.expansion.substring(0, 80) + "…"
                    : snippet.expansion;
            addGroupRow(
                    snippetsGroup,
                    null,
                    "\"" + snippet.trigger + "\"",
                    "→ " + preview,
                    RamblerText.get(
                            this,
                            snippet.enabled
                                    ? R.string.rambler_prod_badge_snippet
                                    : R.string.rambler_stats_badge_paused),
                    true,
                    () -> RamblerProductivityDialogs.showSnippetEditorDialog(
                            this,
                            snippet,
                            updated -> {
                                RamblerTextPipeline.upsertSnippet(this, updated);
                                showToast(RamblerText.get(this, R.string.rambler_prod_toast_snippet_saved));
                                refreshUiPreservingScroll();
                            },
                            () -> {
                                RamblerTextPipeline.deleteSnippet(this, snippet.id);
                                showToast(RamblerText.get(this, R.string.rambler_prod_toast_snippet_deleted));
                                refreshUiPreservingScroll();
                            })).alsoFind(snippet.expansion);
        }
        addGroupRow(
                snippetsGroup,
                "voice_snippets",
                RamblerText.get(this, R.string.rambler_prod_row_add_snippet_title),
                RamblerText.get(this, R.string.rambler_prod_row_add_snippet_summary),
                RamblerText.quantity(this, R.plurals.rambler_count_saved, snippets.size()),
                true,
                () -> RamblerProductivityDialogs.showSnippetEditorDialog(
                        this,
                        null,
                        created -> {
                            RamblerTextPipeline.upsertSnippet(this, created);
                            showToast(RamblerText.get(this, R.string.rambler_prod_toast_snippet_added));
                            refreshUiPreservingScroll();
                        },
                        null));
        addGroupToParent(contentContainer, snippetsGroup);

    }

    /** Learned fixes and Find & replace, shown on the "Names, words and fixes" page. */
    private void buildFixesAndReplacements() {
        // Auto-learn from fixes (Beta)
        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_prod_sec_autolearn));
        LinearLayout autoLearnGroup = RamblerUiKit.createCardGroup(this, true);
        boolean autoLearnOn = RamblerEnhancementsSettings.readAutoLearnFixesEnabled(this);
        List<RamblerLearnedFixes.FixRecord> allLearnedRecords =
                RamblerLearnedFixes.readRecords(this);
        final View[] toastRowRef = {null};
        final View[] learnedRowRef = {null};

        addGroupToggleRow(
                autoLearnGroup,
                "auto_learn",
                RamblerText.get(this, R.string.rambler_prod_autolearn_title),
                RamblerText.get(this, R.string.rambler_prod_badge_beta),
                RamblerText.get(this, R.string.rambler_prod_autolearn_summary),
                autoLearnOn,
                checked -> {
                    RamblerEnhancementsSettings.writeAutoLearnFixesEnabled(this, checked);
                    if (toastRowRef[0] != null) {
                        toastRowRef[0].setVisibility(checked ? View.VISIBLE : View.GONE);
                    }
                    if (learnedRowRef[0] != null) {
                        boolean hasRecs = !RamblerLearnedFixes.readRecords(this).isEmpty();
                        learnedRowRef[0].setVisibility((checked || hasRecs) ? View.VISIBLE : View.GONE);
                    }
                    RamblerUiKit.updateGroupCorners(this, autoLearnGroup);
                });

        toastRowRef[0] = addGroupToggleRow(
                autoLearnGroup,
                null,
                RamblerText.get(this, R.string.rambler_prod_autolearn_toast_title),
                null,
                RamblerText.get(this, R.string.rambler_prod_autolearn_toast_summary),
                RamblerEnhancementsSettings.readAutoLearnToastEnabled(this),
                checked -> RamblerEnhancementsSettings.writeAutoLearnToastEnabled(this, checked));
        toastRowRef[0].setVisibility(autoLearnOn ? View.VISIBLE : View.GONE);

        List<RamblerLearnedFixes.FixRecord> learnedList =
                RamblerLearnedFixes.learned(allLearnedRecords);
        java.util.Set<String> disabledLearnedIds = RamblerLearnedFixes.readDisabledIds(this);
        int activeLearnedCount =
                RamblerLearnedFixes.active(learnedList, disabledLearnedIds).size();
        int pausedLearnedCount = Math.max(0, learnedList.size() - activeLearnedCount);
        int trackingLearnedCount = RamblerLearnedFixes.tracking(allLearnedRecords).size();
        String learnedBadge;
        if (activeLearnedCount > 0) {
            learnedBadge = RamblerText.format(
                    this, R.string.rambler_prod_learned_badge_active, activeLearnedCount);
        } else if (trackingLearnedCount > 0) {
            learnedBadge = RamblerText.format(
                    this, R.string.rambler_prod_learned_badge_tracking, trackingLearnedCount);
        } else if (pausedLearnedCount > 0) {
            learnedBadge = RamblerText.format(
                    this, R.string.rambler_prod_learned_badge_paused_count, pausedLearnedCount);
        } else {
            learnedBadge = RamblerText.get(this, R.string.rambler_prod_learned_badge_zero);
        }
        String learnedSummary;
        if (learnedList.isEmpty() && trackingLearnedCount == 0) {
            learnedSummary = RamblerText.get(this, R.string.rambler_prod_learned_summary_empty);
        } else {
            List<String> learnedParts = new ArrayList<String>();
            if (activeLearnedCount > 0) {
                learnedParts.add(RamblerText.format(
                        this, R.string.rambler_prod_learned_badge_active, activeLearnedCount));
            }
            if (pausedLearnedCount > 0) {
                learnedParts.add(RamblerText.format(
                        this, R.string.rambler_prod_learned_badge_paused_count, pausedLearnedCount));
            }
            if (trackingLearnedCount > 0) {
                learnedParts.add(RamblerText.format(
                        this, R.string.rambler_prod_learned_part_tracking, trackingLearnedCount));
            }
            learnedSummary = RamblerText.format(
                    this, R.string.rambler_prod_learned_summary_suffix, joinMiddleDot(learnedParts));
        }
        RowHandle learnedRow = addGroupRow(
                autoLearnGroup,
                "learned_fixes",
                RamblerText.get(this, R.string.rambler_prod_learned_row_title),
                learnedSummary,
                learnedBadge,
                true,
                () -> RamblerProductivityDialogs.showLearnedFixesDialog(
                        this, this::refreshUiPreservingScroll));
        learnedRow.card.setVisibility(
                (autoLearnOn || !allLearnedRecords.isEmpty()) ? View.VISIBLE : View.GONE);
        learnedRowRef[0] = learnedRow.card;
        addGroupToParent(contentContainer, autoLearnGroup);

        // Find & replace
        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_prod_sec_replace));
        LinearLayout replaceGroup = RamblerUiKit.createCardGroup(this, false);
        List<RamblerTextPipeline.ReplaceRule> replaceRules =
                RamblerTextPipeline.readReplaceRules(this);
        Map<String, String> labels = packageLabelCache;
        for (RamblerTextPipeline.ReplaceRule rule : replaceRules) {
            StringBuilder meta = new StringBuilder();
            meta.append("→ ").append(rule.replace.isEmpty()
                    ? RamblerText.get(this, R.string.rambler_fix_label_delete)
                    : rule.replace);
            if (rule.regex) {
                meta.append(" · ").append(RamblerText.get(this, R.string.rambler_prod_replace_meta_regex));
            }
            if (rule.caseSensitive) {
                meta.append(" · ").append(RamblerText.get(this, R.string.rambler_prod_replace_meta_case));
            }
            if (!rule.packages.isEmpty()) {
                meta.append(" · ").append(RamblerCustomInstructionRules.formatPackageList(
                        this, rule.packages, labels, 2));
            }
            addGroupRow(
                    replaceGroup,
                    null,
                    RamblerText.format(this, R.string.rambler_prod_replace_row_title, rule.find),
                    meta.toString(),
                    RamblerText.get(
                            this,
                            rule.enabled
                                    ? R.string.rambler_prod_badge_active
                                    : R.string.rambler_stats_badge_paused),
                    true,
                    () -> withInstalledApps((apps, map) ->
                            RamblerProductivityDialogs.showReplaceRuleEditorDialog(
                                    this,
                                    rule,
                                    apps,
                                    map,
                                    updated -> {
                                        RamblerTextPipeline.upsertReplaceRule(this, updated);
                                        showToast(RamblerText.get(
                                                this, R.string.rambler_prod_toast_replace_saved));
                                        refreshUiPreservingScroll();
                                    },
                                    () -> {
                                        RamblerTextPipeline.deleteReplaceRule(this, rule.id);
                                        showToast(RamblerText.get(
                                                this, R.string.rambler_prod_toast_replace_deleted));
                                        refreshUiPreservingScroll();
                                    })));
        }
        addGroupRow(
                replaceGroup,
                "find_replace",
                RamblerText.get(this, R.string.rambler_prod_row_add_replace_title),
                RamblerText.get(this, R.string.rambler_prod_row_add_replace_summary),
                RamblerText.quantity(this, R.plurals.rambler_count_saved, replaceRules.size()),
                true,
                () -> withInstalledApps((apps, map) ->
                        RamblerProductivityDialogs.showReplaceRuleEditorDialog(
                                this,
                                null,
                                apps,
                                map,
                                created -> {
                                    RamblerTextPipeline.upsertReplaceRule(this, created);
                                    showToast(RamblerText.get(
                                            this, R.string.rambler_prod_toast_replace_added));
                                    refreshUiPreservingScroll();
                                },
                                null)));
        addGroupToParent(contentContainer, replaceGroup);
    }

    // =========================================================================
    // POST-AI PROCESSING (Voice Translation & Custom Prompts)
    // =========================================================================

    private void buildSpokenTemplatesFold() {
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        addSectionHeader(body, RamblerText.get(this, R.string.rambler_pd_sec_templates));
        LinearLayout group = RamblerUiKit.createCardGroup(this, false);
        addGroupToggleRow(
                group,
                "spoken_templates",
                RamblerText.get(this, R.string.rambler_pd_templates_enable_title),
                null,
                RamblerText.get(this, R.string.rambler_pd_templates_enable_summary),
                RamblerEnhancementsSettings.readDynamicTemplatesEnabled(this),
                checked -> RamblerEnhancementsSettings.writeDynamicTemplatesEnabled(this, checked));
        List<RamblerPostDictationByok.DynamicTemplate> templates =
                RamblerPostDictationByok.readTemplates(this);
        for (RamblerPostDictationByok.DynamicTemplate template : templates) {
            addGroupRow(
                    group,
                    null,
                    template.name.isEmpty() ? template.trigger : template.name,
                    RamblerText.format(
                            this, R.string.rambler_pd_cp_meta_trigger, template.trigger),
                    template.enabled
                            ? null
                            : RamblerText.get(this, R.string.rambler_stats_badge_paused),
                    true,
                    () -> RamblerPostDictationDialogs.showTemplateEditorDialog(
                            this,
                            template,
                            updated -> {
                                RamblerPostDictationByok.upsertTemplate(this, updated);
                                showToast(RamblerText.get(this, R.string.rambler_pd_toast_tpl_saved));
                                refreshUiPreservingScroll();
                            },
                            () -> {
                                RamblerPostDictationByok.deleteTemplate(this, template.id);
                                showToast(RamblerText.get(this, R.string.rambler_pd_toast_tpl_deleted));
                                refreshUiPreservingScroll();
                            })).alsoFind(template.trigger + "\n" + template.templateBody);
        }
        if (templates.isEmpty()) {
            addGroupRow(
                    group,
                    null,
                    RamblerText.get(this, R.string.rambler_pd_tpl_starters_title),
                    RamblerText.get(this, R.string.rambler_pd_tpl_starters_summary),
                    null,
                    true,
                    () -> {
                        RamblerPostDictationByok.writeTemplates(
                                this, RamblerPostDictationByok.starterTemplates());
                        showToast(RamblerText.get(
                                this, R.string.rambler_pd_toast_tpl_starters_added));
                        refreshUiPreservingScroll();
                    });
        }
        addGroupRow(
                group,
                null,
                RamblerText.get(this, R.string.rambler_pd_tpl_add_title),
                RamblerText.get(this, R.string.rambler_pd_tpl_add_summary),
                null,
                true,
                () -> RamblerPostDictationDialogs.showTemplateEditorDialog(
                        this,
                        null,
                        created -> {
                            RamblerPostDictationByok.upsertTemplate(this, created);
                            showToast(RamblerText.get(this, R.string.rambler_pd_toast_tpl_saved));
                            refreshUiPreservingScroll();
                        },
                        null));
        addGroupToParent(body, group);
        addAdvancedSection(
                "templates",
                RamblerText.get(this, R.string.rambler_adv_templates_summary),
                () -> RamblerEnhancementsSettings.readDynamicTemplatesEnabled(this) ? 1 : 0,
                body);
    }

    private void buildPostAiSection() {
        ensureInstalledAppsLoadedAsync();
        buildPostDictationByokGroups();
        buildSpokenTemplatesFold();
    }

    private void buildPostDictationByokGroups() {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        RamblerWritingToolsByokClient.Config byokCfg =
                RamblerWritingToolsByokClient.readConfig(this);
        Map<String, String> labels = packageLabelCache;
        List<RamblerPostDictationByok.TranslationRule> trRules =
                RamblerPostDictationByok.readTranslationRules(this);
        String defaultLang = RamblerEnhancementsSettings.readVoiceTranslateDefaultLang(this);
        boolean translateOn = RamblerEnhancementsSettings.readVoiceTranslateEnabled(this);

        int activePerAppRules = 0;
        for (RamblerPostDictationByok.TranslationRule r : trRules) {
            if (r != null && r.enabled && !r.targetLanguage.isEmpty()) {
                activePerAppRules++;
            }
        }

        String translateSummary;
        if (!translateOn) {
            translateSummary = RamblerText.get(this, R.string.rambler_pd_translate_status_off);
        } else if (!defaultLang.isEmpty()) {
            translateSummary = RamblerText.format(
                    this, R.string.rambler_pd_translate_status_all, defaultLang);
        } else if (activePerAppRules > 0) {
            translateSummary = RamblerText.format(
                    this, R.string.rambler_pd_translate_status_apps_only, activePerAppRules);
        } else {
            translateSummary = RamblerText.get(
                    this, R.string.rambler_pd_translate_status_needs_target);
        }

        // Group 6: Voice translation (BYOK)
        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_pd_sec_translate));
        LinearLayout trGroup = RamblerUiKit.createCardGroup(this, false);
        addGroupToggleRow(
                trGroup,
                "voice_translate",
                RamblerText.get(this, R.string.rambler_pd_translate_enable_title),
                null,
                translateSummary,
                translateOn,
                checked -> {
                    if (checked && !byokCfg.isReady()) {
                        turnOnWithAiService(byokCfg, () -> {
                            RamblerEnhancementsSettings.writeVoiceTranslateEnabled(this, true);
                        });
                        refreshUiPreservingScroll();
                        return;
                    }
                    RamblerEnhancementsSettings.writeVoiceTranslateEnabled(this, checked);
                    refreshUiPreservingScroll();
                });

        if (translateOn) {
            trGroup.addView(buildDefaultTranslateLanguageCard(pal, defaultLang), matchWrap());
            addGroupToggleRow(
                    trGroup,
                    null,
                    RamblerText.get(this, R.string.rambler_pd_apply_rules_title),
                    null,
                    RamblerText.get(this, R.string.rambler_pd_apply_rules_summary),
                    RamblerEnhancementsSettings.readByokApplyAppRulesEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeByokApplyAppRulesEnabled(this, checked));
            for (RamblerPostDictationByok.TranslationRule rule : trRules) {
                StringBuilder meta = new StringBuilder();
                meta.append(rule.packages.isEmpty()
                        ? RamblerText.get(this, R.string.rambler_pd_tr_scope_all)
                        : RamblerCustomInstructionRules.formatPackageList(
                                this, rule.packages, labels, 2));
                meta.append(" · ").append(RamblerPostDictationDialogs.styleLabel(this, rule.style));
                if (rule.bilingual) {
                    meta.append(" · ").append(
                            RamblerText.get(this, R.string.rambler_pd_translate_bilingual_tag));
                }
                addGroupRow(
                        trGroup,
                        null,
                        RamblerText.format(
                                this, R.string.rambler_pd_translate_row_title, rule.targetLanguage),
                        meta.toString(),
                        RamblerText.get(
                                this,
                                rule.enabled
                                        ? R.string.rambler_prod_badge_active
                                        : R.string.rambler_stats_badge_paused),
                        true,
                        () -> withInstalledApps((apps, map) ->
                                RamblerPostDictationDialogs.showTranslationRuleEditorDialog(
                                        this,
                                        rule,
                                        apps,
                                        map,
                                        updated -> {
                                            RamblerPostDictationByok.upsertTranslationRule(
                                                    this, updated);
                                            showToast(RamblerText.get(
                                                    this, R.string.rambler_pd_toast_tr_saved));
                                            refreshUiPreservingScroll();
                                        },
                                        () -> {
                                            RamblerPostDictationByok.deleteTranslationRule(
                                                    this, rule.id);
                                            showToast(RamblerText.get(
                                                    this, R.string.rambler_pd_toast_tr_deleted));
                                            refreshUiPreservingScroll();
                                        })))
                        .attachAppIcons(this, rule.packages, labels);
            }
            addGroupRow(
                    trGroup,
                    null,
                    RamblerText.get(this, R.string.rambler_pd_translate_add_rule_title),
                    RamblerText.get(this, R.string.rambler_pd_translate_add_rule_summary),
                    RamblerText.quantity(this, R.plurals.rambler_count_saved, trRules.size()),
                    true,
                    () -> withInstalledApps((apps, map) ->
                            RamblerPostDictationDialogs.showTranslationRuleEditorDialog(
                                    this,
                                    null,
                                    apps,
                                    map,
                                    created -> {
                                        RamblerPostDictationByok.upsertTranslationRule(this, created);
                                        showToast(RamblerText.get(
                                                this, R.string.rambler_pd_toast_tr_saved));
                                        refreshUiPreservingScroll();
                                    },
                                    null)));
        }

        // Compact shared BYOK footer row.
        addGroupRow(
                trGroup,
                null,
                RamblerText.get(this, R.string.rambler_pd_byok_footer_title),
                byokCfg.isReady()
                        ? RamblerText.format(
                                this,
                                R.string.rambler_pd_byok_footer_ready,
                                byokCfg.providerLabel(this),
                                byokCfg.model)
                        : RamblerText.get(this, R.string.rambler_pd_byok_status_missing),
                byokCfg.isReady()
                        ? RamblerText.get(this, R.string.rambler_wt_byok_badge_change)
                        : RamblerText.get(this, R.string.rambler_hub_byok_badge_setup),
                true,
                () -> RamblerWritingToolsDialogs.showByokConfigDialog(
                        this, this::refreshUiPreservingScroll));
        addGroupToParent(contentContainer, trGroup);

        // Group 2: Custom post-processing prompts (replaces rigid {{placeholder}} templates)
        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_pd_sec_custom_prompts));
        addSectionNote(contentContainer, R.string.rambler_note_custom_prompts);
        LinearLayout cpGroup = RamblerUiKit.createCardGroup(this, false);
        boolean cpOn = RamblerEnhancementsSettings.readCustomPostPromptsEnabled(this);
        addGroupToggleRow(
                cpGroup,
                "custom_post_prompts",
                RamblerText.get(this, R.string.rambler_pd_cp_enable_title),
                null,
                RamblerText.get(this, R.string.rambler_pd_cp_enable_summary),
                cpOn,
                checked -> {
                    if (checked && !byokCfg.isReady()) {
                        turnOnWithAiService(byokCfg, () -> {
                            RamblerEnhancementsSettings.writeCustomPostPromptsEnabled(this, true);
                        });
                        refreshUiPreservingScroll();
                        return;
                    }
                    RamblerEnhancementsSettings.writeCustomPostPromptsEnabled(this, checked);
                    refreshUiPreservingScroll();
                });

        List<RamblerPostDictationByok.CustomPrompt> customPrompts =
                RamblerPostDictationByok.readCustomPrompts(this);
        boolean chipsOn = RamblerEnhancementsSettings.readPostActionChipsEnabled(this);
        if (cpOn || chipsOn || !customPrompts.isEmpty()) {
            for (RamblerPostDictationByok.CustomPrompt cp : customPrompts) {
                String scope = cp.packages.isEmpty()
                        ? RamblerText.get(this, R.string.rambler_pd_tr_scope_all)
                        : RamblerCustomInstructionRules.formatPackageList(
                                this, cp.packages, labels, 2);
                String triggerPart = cp.trigger.isEmpty()
                        ? RamblerText.get(this, R.string.rambler_pd_cp_meta_always)
                        : RamblerText.format(this, R.string.rambler_pd_cp_meta_trigger, cp.trigger);
                int cpBadgeRes = !cp.enabled
                        ? R.string.rambler_stats_badge_paused
                        : (cpOn ? R.string.rambler_prod_badge_active : R.string.rambler_pd_cp_badge_manual);
                addGroupRow(
                        cpGroup,
                        null,
                        cp.name,
                        triggerPart + " · " + scope + (cp.service.isEmpty()
                                ? ""
                                : " · " + RamblerWritingToolsByokClient.serviceName(cp.service)),
                        RamblerText.get(this, cpBadgeRes),
                        true,
                        () -> withInstalledApps((apps, map) ->
                                RamblerPostDictationDialogs.showCustomPromptEditorDialog(
                                        this,
                                        cp,
                                        apps,
                                        map,
                                        updated -> {
                                            RamblerPostDictationByok.upsertCustomPrompt(this, updated);
                                            showToast(RamblerText.get(
                                                    this, R.string.rambler_pd_toast_cp_saved));
                                            refreshUiPreservingScroll();
                                        },
                                        () -> {
                                            RamblerPostDictationByok.deleteCustomPrompt(this, cp.id);
                                            showToast(RamblerText.get(
                                                    this, R.string.rambler_pd_toast_cp_deleted));
                                            refreshUiPreservingScroll();
                                        })))
                        .attachAppIcons(this, cp.packages, labels)
                        .alsoFind(cp.prompt);
            }
            if (customPrompts.isEmpty()) {
                addGroupRow(
                        cpGroup,
                        null,
                        RamblerText.get(this, R.string.rambler_pd_cp_starters_title),
                        RamblerText.get(this, R.string.rambler_pd_cp_starters_summary),
                        null,
                        true,
                        () -> {
                            RamblerPostDictationByok.writeCustomPrompts(
                                    this, RamblerPostDictationByok.starterCustomPrompts());
                            showToast(RamblerText.get(
                                    this, R.string.rambler_pd_toast_cp_starters_added));
                            refreshUiPreservingScroll();
                        });
            }
            addGroupRow(
                    cpGroup,
                    null,
                    RamblerText.get(this, R.string.rambler_pd_cp_add_title),
                    RamblerText.get(this, R.string.rambler_pd_cp_add_summary),
                    RamblerText.quantity(this, R.plurals.rambler_count_saved, customPrompts.size()),
                    true,
                    () -> withInstalledApps((apps, map) ->
                            RamblerPostDictationDialogs.showCustomPromptEditorDialog(
                                    this,
                                    null,
                                    apps,
                                    map,
                                    created -> {
                                        RamblerPostDictationByok.upsertCustomPrompt(this, created);
                                        showToast(RamblerText.get(
                                                this, R.string.rambler_pd_toast_cp_saved));
                                        refreshUiPreservingScroll();
                                    },
                                    null)));
        }
        addGroupToParent(contentContainer, cpGroup);

        // Group 3: On-demand quick action chips (floating bar after dictation)
        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_pd_sec_action_chips));
        addSectionNote(contentContainer, R.string.rambler_note_quick_actions);
        LinearLayout chipsGroup = RamblerUiKit.createCardGroup(this, false);
        addGroupToggleRow(
                chipsGroup,
                "post_action_chips",
                RamblerText.get(this, R.string.rambler_pd_chips_enable_title),
                null,
                RamblerText.get(this, R.string.rambler_pd_chips_enable_summary),
                chipsOn,
                checked -> {
                    if (checked && !byokCfg.isReady()) {
                        turnOnWithAiService(byokCfg, () -> writeQuickActions(true));
                        refreshUiPreservingScroll();
                        return;
                    }
                    writeQuickActions(checked);
                    if (RamblerToolbarAccessPoint.readQuickActionsSpot(this)
                            == RamblerToolbarAccessPoint.QuickActionsSpot.ON_TOOLBAR) {
                        showToast(RamblerText.get(this, R.string.rambler_pd_chips_toast_on_toolbar));
                    }
                    refreshUiPreservingScroll();
                });

        if (chipsOn) {
            if (RamblerToolbarAccessPoint.readQuickActionsSpot(this)
                    == RamblerToolbarAccessPoint.QuickActionsSpot.IN_MENU) {
                addGroupRow(
                        chipsGroup,
                        null,
                        RamblerText.get(this, R.string.rambler_pd_chips_add_toolbar_title),
                        RamblerText.get(this, R.string.rambler_pd_chips_add_toolbar_summary),
                        null,
                        true,
                        () -> {
                            addQuickActionsToToolbar();
                            refreshUiPreservingScroll();
                        });
            }
            boolean autoMode = RamblerEnhancementsSettings.POST_ACTION_CHIPS_MODE_AUTO.equals(
                    RamblerEnhancementsSettings.readPostActionChipsMode(this));
            LinearLayout chipsTimeoutCard = buildPostActionChipsTimeoutCard(pal);
            chipsTimeoutCard.setVisibility(autoMode ? View.VISIBLE : View.GONE);
            registerRowKey("post_action_chips_timeout", chipsTimeoutCard);

            LinearLayout chipsModeCard = buildPostActionChipsModeCard(pal, chipsGroup, chipsTimeoutCard);
            registerRowKey("post_action_chips_mode", chipsModeCard);
            chipsGroup.addView(chipsModeCard, matchWrap());
            chipsGroup.addView(chipsTimeoutCard, matchWrap());

            boolean countdownOn = RamblerEnhancementsSettings.readPostActionBarCountdown(this);
            LinearLayout countdownPreview = buildPostBarCountdownMiniPreview(pal, countdownOn);
            addGroupToggleRowWithPreview(
                    chipsGroup,
                    "post_action_bar_countdown",
                    RamblerText.get(this, R.string.rambler_pd_countdown_title),
                    RamblerText.get(this, R.string.rambler_pd_countdown_summary),
                    countdownOn,
                    countdownPreview,
                    checked -> {
                        RamblerEnhancementsSettings.writePostActionBarCountdown(this, checked);
                        countdownPreview.setAlpha(checked ? 1.0f : 0.58f);
                    });

            List<RamblerPostDictationByok.ActionChip> pinned =
                    RamblerPostDictationByok.resolveEffectiveActionChips(this);
            String pinnedSummary;
            if (pinned.isEmpty()) {
                pinnedSummary = RamblerText.get(this, R.string.rambler_pd_chips_pinned_none);
            } else {
                List<String> names = new ArrayList<String>(pinned.size());
                for (RamblerPostDictationByok.ActionChip chip : pinned) {
                    names.add(chip.label);
                }
                pinnedSummary = joinMiddleDot(names);
            }
            addGroupRow(
                    chipsGroup,
                    null,
                    RamblerText.get(this, R.string.rambler_pd_chips_pinned_title),
                    pinnedSummary,
                    pinned.size() + " / " + RamblerPostDictationByok.MAX_ACTION_CHIPS,
                    true,
                    () -> RamblerPostDictationDialogs.showActionChipsPickerDialog(
                            this, pinned, this::refreshUiPreservingScroll));
        }
        addGroupToParent(contentContainer, chipsGroup);
    }

    private LinearLayout buildPostActionChipsModeCard(
            RamblerWaveformDialogs.Palette pal,
            LinearLayout chipsGroup,
            LinearLayout chipsTimeoutCard) {
        String currentMode = RamblerEnhancementsSettings.readPostActionChipsMode(this);
        String[] modeValues = {
                RamblerEnhancementsSettings.POST_ACTION_CHIPS_MODE_TOOLBAR,
                RamblerEnhancementsSettings.POST_ACTION_CHIPS_MODE_AUTO
        };
        String[] modeLabels = {
                RamblerText.get(this, R.string.rambler_pd_chips_mode_toolbar),
                RamblerText.get(this, R.string.rambler_pd_chips_mode_auto)
        };
        LinearLayout card = new LinearLayout(this);
        card.setTag("post_action_chips_mode_card");
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(13), dp(16), dp(14));

        TextView titleView = new TextView(this);
        titleView.setText(RamblerText.get(this, R.string.rambler_pd_chips_mode_title));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleView.setTypeface(RamblerUiKit.FONT_REGULAR);
        titleView.setTextColor(pal.primary);
        card.addView(titleView, matchWrap());

        TextView descView = new TextView(this);
        descView.setText(describePostActionChipsMode(currentMode));
        descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        descView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams descLp = matchWrap();
        descLp.topMargin = dp(3);
        descLp.bottomMargin = dp(10);
        card.addView(descView, descLp);

        RamblerUiKit.InlineChipGroup chips = RamblerUiKit.createInlineChoiceChips(
                this,
                modeValues,
                modeLabels,
                null,
                currentMode,
                chosen -> {
                    RamblerEnhancementsSettings.writePostActionChipsMode(this, chosen);
                    descView.setText(describePostActionChipsMode(chosen));
                    boolean showTimer = RamblerEnhancementsSettings.POST_ACTION_CHIPS_MODE_AUTO
                            .equals(RamblerEnhancementsSettings.normalizePostActionChipsMode(chosen));
                    chipsTimeoutCard.setVisibility(showTimer ? View.VISIBLE : View.GONE);
                    RamblerUiKit.updateGroupCorners(this, chipsGroup);
                });
        chips.view.setTag("post_action_chips_mode_chips");
        card.addView(chips.view, matchWrap());
        return card;
    }

    private LinearLayout buildPostActionChipsTimeoutCard(RamblerWaveformDialogs.Palette pal) {
        int currentSeconds =
                RamblerEnhancementsSettings.readPostActionChipsAutoTimeoutSeconds(this);
        String[] values = {"5", "7", "10", "15", "30"};
        String[] labels = {"5s", "7s", "10s", "15s", "30s"};
        String selected = String.valueOf(currentSeconds);
        boolean matched = false;
        for (String v : values) {
            if (v.equals(selected)) {
                matched = true;
                break;
            }
        }
        if (!matched) {
            selected = String.valueOf(
                    RamblerEnhancementsSettings.DEFAULT_POST_ACTION_CHIPS_AUTO_TIMEOUT_SEC);
        }

        LinearLayout card = new LinearLayout(this);
        card.setTag("post_action_chips_timeout_card");
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(13), dp(16), dp(14));

        TextView titleView = new TextView(this);
        titleView.setText(RamblerText.get(this, R.string.rambler_pd_chips_timeout_title));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleView.setTypeface(RamblerUiKit.FONT_REGULAR);
        titleView.setTextColor(pal.primary);
        card.addView(titleView, matchWrap());

        TextView descView = new TextView(this);
        descView.setText(RamblerText.get(this, R.string.rambler_pd_chips_timeout_desc));
        descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        descView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams descLp = matchWrap();
        descLp.topMargin = dp(3);
        descLp.bottomMargin = dp(10);
        card.addView(descView, descLp);

        RamblerUiKit.InlineChipGroup chips = RamblerUiKit.createInlineChoiceChips(
                this,
                values,
                labels,
                null,
                selected,
                chosen -> {
                    try {
                        RamblerEnhancementsSettings.writePostActionChipsAutoTimeoutSeconds(
                                this, Integer.parseInt(chosen));
                    } catch (NumberFormatException ignored) {
                        RamblerEnhancementsSettings.writePostActionChipsAutoTimeoutSeconds(
                                this,
                                RamblerEnhancementsSettings.DEFAULT_POST_ACTION_CHIPS_AUTO_TIMEOUT_SEC);
                    }
                });
        chips.view.setTag("post_action_chips_timeout_chips");
        card.addView(chips.view, matchWrap());
        return card;
    }

    private String describePostActionChipsMode(String mode) {
        if (RamblerEnhancementsSettings.POST_ACTION_CHIPS_MODE_AUTO.equals(
                RamblerEnhancementsSettings.normalizePostActionChipsMode(mode))) {
            return RamblerText.get(this, R.string.rambler_pd_chips_mode_auto_desc);
        }
        return RamblerText.get(this, R.string.rambler_pd_chips_mode_toolbar_desc);
    }

    private LinearLayout buildDefaultTranslateLanguageCard(
            RamblerWaveformDialogs.Palette pal, String currentLang) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(13), dp(16), dp(14));

        TextView titleView = new TextView(this);
        titleView.setText(RamblerText.get(this, R.string.rambler_pd_translate_quick_title));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleView.setTypeface(RamblerUiKit.FONT_REGULAR);
        titleView.setTextColor(pal.primary);
        card.addView(titleView, matchWrap());

        TextView descView = new TextView(this);
        descView.setText(RamblerText.get(this, R.string.rambler_pd_translate_quick_desc));
        descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        descView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams descLp = matchWrap();
        descLp.topMargin = dp(3);
        descLp.bottomMargin = dp(10);
        card.addView(descView, descLp);

        String[] quickValues = {"", "English", "French", "Spanish", "German", "Hindi", "__other__"};
        String[] quickLabels = {
                RamblerText.get(this, R.string.rambler_pd_translate_chip_off),
                "English", "French", "Spanish", "German", "Hindi",
                RamblerText.get(this, R.string.rambler_pd_translate_chip_other)
        };
        String selectedValue = "__other__";
        for (int i = 0; i < quickValues.length - 1; i++) {
            if (quickValues[i].equalsIgnoreCase(currentLang)) {
                selectedValue = quickValues[i];
                break;
            }
        }
        RamblerUiKit.InlineChipGroup chips = RamblerUiKit.createInlineChoiceChips(
                this,
                quickValues,
                quickLabels,
                null,
                selectedValue,
                chosen -> {
                    if ("__other__".equals(chosen)) {
                        showTextInputDialog(
                                RamblerText.get(this, R.string.rambler_pd_translate_default_dialog),
                                RamblerText.get(this, R.string.rambler_pd_translate_default_hint),
                                currentLang,
                                val -> {
                                    RamblerEnhancementsSettings.writeVoiceTranslateDefaultLang(this, val);
                                    showToast(RamblerText.get(
                                            this, R.string.rambler_pd_toast_tr_default_saved));
                                    refreshUiPreservingScroll();
                                });
                        return;
                    }
                    RamblerEnhancementsSettings.writeVoiceTranslateDefaultLang(this, chosen);
                    refreshUiPreservingScroll();
                });
        card.addView(chips.view, matchWrap());
        return card;
    }

    // =========================================================================
    // DICTIONARY & CONTACTS
    // =========================================================================

    private void buildDictionaryAndContactsSection() {
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            ensureInstalledAppsLoadedAsync();
        }
        if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) {
            addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_dict_sec_header));
            LinearLayout dictGroup = RamblerUiKit.createCardGroup(this, false);
            addGroupToggleRow(
                    dictGroup,
                    "use_dictionary",
                    RamblerText.get(this, R.string.rambler_dict_use_title),
                    null,
                    RamblerText.get(this, R.string.rambler_dict_use_summary),
                    RamblerEnhancementsSettings.readUseDictionaryWords(this),
                    checked -> RamblerEnhancementsSettings.writeUseDictionaryWords(this, checked));
            List<String> storedWords = RamblerMuseStatsBridge.readWords(this);
            boolean hasWords = storedWords != null && !storedWords.isEmpty();
            addGroupRow(
                    dictGroup,
                    "stored_words",
                    RamblerText.get(this, R.string.rambler_dict_stored_title),
                    formatDictionaryStatus(storedWords)
                            + (hasWords
                                    ? ("\n" + RamblerText.get(this, R.string.rambler_dict_stored_tap_hint))
                                    : ""),
                    storedWords == null
                            ? RamblerText.get(this, R.string.rambler_dict_badge_wait)
                            : Integer.toString(storedWords.size()),
                    hasWords,
                    hasWords ? () -> openWordBrowserDialog(storedWords) : null);
            addGroupRow(
                    dictGroup,
                    "add_words",
                    RamblerText.get(this, R.string.rambler_dict_add_title),
                    RamblerText.get(this, R.string.rambler_dict_add_summary),
                    null,
                    true,
                    () -> showTextInputDialog(
                            RamblerText.get(this, R.string.rambler_dict_add_dialog_title),
                            RamblerText.get(this, R.string.rambler_dict_add_dialog_hint),
                            "",
                            raw -> {
                                LinkedHashSet<String> words =
                                        RamblerMuseStatsBridge.parseWordList(raw);
                                if (words.isEmpty()) {
                                    showToast(RamblerText.get(
                                            this, R.string.rambler_dict_toast_no_valid_words));
                                    return;
                                }
                                runAsync(() -> {
                                    boolean ok = RamblerMuseStatsBridge.addWords(this, words);
                                    mainHandler.post(() -> {
                                        showToast(ok
                                                ? RamblerText.quantity(
                                                        this,
                                                        R.plurals.rambler_dict_toast_added_words,
                                                        words.size())
                                                : RamblerText.get(
                                                        this, R.string.rambler_dict_toast_not_ready_short));
                                        refreshUiPreservingScroll();
                                    });
                                });
                            }));
            addGroupToParent(contentContainer, dictGroup);
            addDictionaryActionBar(hasWords);
        }

        if (RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
            addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_dict_sec_contacts));
            LinearLayout contactsGroup = RamblerUiKit.createCardGroup(this, false);
            boolean granted = RamblerContactsRuntime.hasContactsPermission(this);
            boolean autoSync = RamblerEnhancementsSettings.readAutoSyncContactsEnabled(this);
            int seededCount = RamblerContactsRuntime.readSeededCount(this);
            addGroupToggleRow(
                    contactsGroup,
                    "auto_sync_contacts",
                    RamblerText.get(this, R.string.rambler_dict_auto_sync_title),
                    null,
                    RamblerText.get(this, R.string.rambler_dict_auto_sync_summary),
                    autoSync,
                    checked -> {
                        RamblerEnhancementsSettings.writeAutoSyncContactsEnabled(this, checked);
                        if (checked) {
                            if (!RamblerContactsRuntime.hasContactsPermission(this)) {
                                requestPermissions(
                                        new String[]{Manifest.permission.READ_CONTACTS},
                                        REQ_CONTACTS_PERMISSION);
                            } else {
                                syncContactsNow();
                            }
                        } else {
                            showToast(RamblerText.get(
                                    this, R.string.rambler_dict_toast_auto_sync_off));
                            refreshUiPreservingScroll();
                        }
                    });
            addGroupRow(
                    contactsGroup,
                    "sync_contacts",
                    RamblerText.get(this, R.string.rambler_dict_sync_now_title),
                    granted
                            ? RamblerText.format(
                                    this, R.string.rambler_dict_sync_now_granted, seededCount)
                            : RamblerText.get(this, R.string.rambler_dict_sync_now_ungranted),
                    granted
                            ? RamblerText.format(this, R.string.rambler_hub_dict_badge_synced, seededCount)
                            : RamblerText.get(this, R.string.rambler_dict_badge_grant),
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
            addGroupToParent(contentContainer, contactsGroup);
        }

        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            buildFixesAndReplacements();
        }
        if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                && !RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
            return;
        }

        LinearLayout advancedBody = new LinearLayout(this);
        advancedBody.setOrientation(LinearLayout.VERTICAL);
        addSectionHeader(advancedBody, RamblerText.get(this, R.string.rambler_dict_sec_accuracy));
        LinearLayout accGroup = RamblerUiKit.createCardGroup(this, false);
        addGroupToggleRow(
                accGroup,
                "strict_guard",
                RamblerText.get(this, R.string.rambler_dict_strict_title),
                null,
                cloudOnlySummary(R.string.rambler_dict_strict_summary),
                RamblerEnhancementsSettings.readStrictBiasingGuardEnabled(this),
                checked -> RamblerEnhancementsSettings.writeStrictBiasingGuardEnabled(
                        this, checked));
        addGroupToggleRow(
                accGroup,
                "dual_stream",
                RamblerText.get(this, R.string.rambler_dict_dual_title),
                RamblerText.get(this, R.string.rambler_ci_badge_experimental),
                cloudOnlySummary(R.string.rambler_dict_dual_summary),
                RamblerEnhancementsSettings.readDualStreamArbitrationEnabled(this),
                checked -> RamblerEnhancementsSettings.writeDualStreamArbitrationEnabled(
                        this, checked));
        addGroupToParent(advancedBody, accGroup);
        if (RamblerDynamicConfig.FEATURE_CONTACT_NAMES
                && RamblerContactsRuntime.readSeededCount(this) > 0) {
            LinearLayout resetGroup = RamblerUiKit.createCardGroup(this, false);
            addGroupRow(
                    resetGroup,
                    null,
                    RamblerText.get(this, R.string.rambler_dict_reset_sync_title),
                    RamblerText.get(this, R.string.rambler_dict_reset_sync_summary),
                    null,
                    true,
                    () -> showConfirmDialog(
                            RamblerText.get(this, R.string.rambler_dict_reset_sync_dialog_title),
                            RamblerText.get(this, R.string.rambler_dict_reset_sync_dialog_msg),
                            () -> {
                                RamblerContactsRuntime.resetSeededMemory(this);
                                showToast(RamblerText.get(
                                        this, R.string.rambler_dict_toast_reset_sync));
                                refreshUiPreservingScroll();
                            }));
            addGroupToParent(advancedBody, resetGroup);
        }
        addAdvancedSection(
                "dictionary",
                RamblerText.get(this, R.string.rambler_adv_dictionary_summary),
                () -> (RamblerEnhancementsSettings.readStrictBiasingGuardEnabled(this)
                        != RamblerEnhancementsSettings.DEFAULT_STRICT_BIASING_GUARD ? 1 : 0)
                        + (RamblerEnhancementsSettings.readDualStreamArbitrationEnabled(this)
                        != RamblerEnhancementsSettings.DEFAULT_DUAL_STREAM_ARBITRATION ? 1 : 0),
                advancedBody);
    }

    private void addDictionaryActionBar(boolean hasWords) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        LinearLayout bar = new LinearLayout(this);
        bar.setTag(RamblerSettingsSearch.TAG_ACTION_BAR);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);

        bar.addView(makeActionChip(
                RamblerText.get(this, R.string.rambler_dict_action_import),
                true,
                pal,
                () -> {
                    try {
                        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                        intent.addCategory(Intent.CATEGORY_OPENABLE);
                        intent.setType("text/*");
                        startActivityForResult(intent, REQ_IMPORT_WORDS);
                    } catch (Throwable err) {
                        RamblerLog.w(TAG, "Import picker failed", err);
                        showToast(RamblerText.get(this, R.string.rambler_act_toast_no_file_picker));
                    }
                }), actionChipParams(0, dp(8)));

        bar.addView(makeActionChip(
                RamblerText.get(this, R.string.rambler_dict_action_export),
                hasWords,
                pal,
                () -> {
                    List<String> words = RamblerMuseStatsBridge.readWords(this);
                    if (words == null) {
                        showToast(RamblerText.get(this, R.string.rambler_dict_toast_not_ready_short));
                        return;
                    }
                    if (words.isEmpty()) {
                        showToast(RamblerText.get(this, R.string.rambler_dict_toast_empty));
                        return;
                    }
                    pendingExportPayload = RamblerMuseStatsBridge.formatExportText(words);
                    try {
                        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                        intent.addCategory(Intent.CATEGORY_OPENABLE);
                        intent.setType("text/plain");
                        intent.putExtra(Intent.EXTRA_TITLE, EXPORT_FILE_NAME);
                        startActivityForResult(intent, REQ_EXPORT_WORDS);
                    } catch (Throwable err) {
                        RamblerLog.w(TAG, "Export picker failed", err);
                        pendingExportPayload = null;
                        showToast(RamblerText.get(this, R.string.rambler_act_toast_no_save_dialog));
                    }
                }), actionChipParams(0, dp(8)));

        bar.addView(makeActionChip(
                RamblerText.get(this, R.string.rambler_prod_clear_all),
                hasWords,
                pal,
                () -> showConfirmDialog(
                        RamblerText.get(this, R.string.rambler_dict_clear_dialog_title),
                        RamblerText.get(this, R.string.rambler_dict_clear_dialog_msg),
                        () -> runAsync(() -> {
                            boolean ok = RamblerMuseStatsBridge.clearAllWords(this);
                            mainHandler.post(() -> {
                                showToast(RamblerText.get(
                                        this,
                                        ok
                                                ? R.string.rambler_dict_toast_cleared
                                                : R.string.rambler_dict_toast_not_ready_simple));
                                refreshUiPreservingScroll();
                            });
                        }))), actionChipParams(0, 0));

        LinearLayout.LayoutParams barParams = matchWrap();
        barParams.bottomMargin = dp(8);
        contentContainer.addView(bar, barParams);
    }

    private TextView makeActionChip(
            String label, boolean enabled, RamblerWaveformDialogs.Palette pal, Runnable onClick) {
        TextView btn = new TextView(this);
        btn.setText(label);
        btn.setGravity(Gravity.CENTER);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        btn.setTypeface(RamblerUiKit.FONT_MEDIUM);
        btn.setTextColor(enabled ? pal.accent : pal.secondary);
        btn.setPadding(dp(10), dp(11), dp(10), dp(11));
        btn.setMinimumHeight(dp(42));
        btn.setBackground(RamblerUiKit.groupedCardBackground(
                this, RamblerUiKit.CardPosition.SINGLE, false));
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

    private void openWordBrowserDialog(List<String> storedWords) {
        RamblerProductivityDialogs.showWordBrowserDialog(
                this,
                storedWords,
                (word, onRemoved) -> runAsync(() -> {
                    boolean ok = RamblerMuseStatsBridge.removeWord(this, word);
                    mainHandler.post(() -> {
                        if (ok) {
                            showToast(RamblerText.format(
                                    this, R.string.rambler_dict_toast_removed_word, word));
                            onRemoved.run();
                            refreshUiPreservingScroll();
                        } else {
                            showToast(RamblerText.get(
                                    this, R.string.rambler_dict_toast_remove_failed));
                        }
                    });
                }));
    }

    // =========================================================================
    // STATS & HISTORY (In-Place Stats Host + Upgraded History Pill Buttons + Undo)
    // =========================================================================

    private void buildHistorySection() {
        boolean statsOn = RamblerEnhancementsSettings.readStatsEnabled(this);
        boolean historyOn = RamblerEnhancementsSettings.readHistoryEnabled(this);
        int savedCount = RamblerTextPipeline.readHistory(this).size();

        FrameLayout statsHost = new FrameLayout(this);
        Runnable[] rebuildStatsCard = new Runnable[1];
        rebuildStatsCard[0] = () -> {
            statsHost.removeAllViews();
            statsHost.addView(RamblerStatsCardView.buildCard(
                    this, false, null, rebuildStatsCard[0]));
        };
        rebuildStatsCard[0].run();
        LinearLayout.LayoutParams statsParams = matchWrap();
        statsParams.bottomMargin = dp(10);
        contentContainer.addView(statsHost, statsParams);

        LinearLayout statsGroup = RamblerUiKit.createCardGroup(this, false);
        addGroupToggleRow(
                statsGroup,
                "dictation_stats",
                RamblerText.get(this, R.string.rambler_hist_track_stats_title),
                null,
                RamblerText.get(this, R.string.rambler_hist_track_stats_summary),
                statsOn,
                checked -> {
                    RamblerEnhancementsSettings.writeStatsEnabled(this, checked);
                    rebuildStatsCard[0].run();
                });
        addGroupToParent(contentContainer, statsGroup);

        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_hist_sec_recent));
        LinearLayout histGroup = RamblerUiKit.createCardGroup(this, false);
        addGroupToggleRow(
                histGroup,
                null,
                RamblerText.get(this, R.string.rambler_hist_keep_title),
                null,
                RamblerText.format(
                        this,
                        R.string.rambler_hist_keep_summary,
                        RamblerTextPipeline.MAX_HISTORY_ENTRIES),
                historyOn,
                checked -> RamblerEnhancementsSettings.writeHistoryEnabled(this, checked));
        addGroupRow(
                histGroup,
                "dictation_history",
                RamblerText.get(this, R.string.rambler_hist_view_title),
                RamblerText.get(
                        this,
                        savedCount == 0
                                ? R.string.rambler_hist_view_empty
                                : R.string.rambler_hist_view_nonempty),
                savedCount == 0
                        ? RamblerText.get(this, R.string.rambler_hub_badge_empty)
                        : RamblerText.quantity(this, R.plurals.rambler_count_saved, savedCount),
                true,
                () -> openSection(SECTION_HISTORY_LIST));
        addGroupToParent(contentContainer, histGroup);
    }

    private void buildHistoryListSection() {
        ensureInstalledAppsLoadedAsync();
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        List<RamblerTextPipeline.HistoryEntry> entries =
                new ArrayList<RamblerTextPipeline.HistoryEntry>(
                        RamblerTextPipeline.readHistory(this));

        // Pill search bar + Clear all pill button
        LinearLayout searchRow = new LinearLayout(this);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        searchRow.setPadding(dp(14), dp(4), dp(8), dp(4));
        searchRow.setMinimumHeight(dp(48));
        searchRow.setBackground(RamblerUiKit.roundedBackground(this, 24, pal.surface, 0, 0));

        RamblerUiKit.VectorIconView searchIcon =
                new RamblerUiKit.VectorIconView(this, RamblerUiKit.IconType.SEARCH, pal.secondary);
        LinearLayout.LayoutParams sIconLp = new LinearLayout.LayoutParams(dp(18), dp(18));
        sIconLp.rightMargin = dp(10);
        searchRow.addView(searchIcon, sIconLp);

        EditText searchInput = new EditText(this);
        searchInput.setTag("history_search_input");
        searchInput.setHint(RamblerText.quantity(
                this, R.plurals.rambler_hist_search_hint, entries.size()));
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

        TextView clearAllBtn = RamblerUiKit.createPillButton(
                this, RamblerText.get(this, R.string.rambler_prod_clear_all), true, pal, null);
        clearAllBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        clearAllBtn.setPadding(dp(12), dp(6), dp(12), dp(6));
        clearAllBtn.setMinimumHeight(dp(36));
        Runnable updateClearAllState = () -> {
            boolean hasAny = !entries.isEmpty();
            clearAllBtn.setTextColor(hasAny ? pal.accent : pal.secondary);
            clearAllBtn.setAlpha(hasAny ? 1.0f : 0.45f);
            clearAllBtn.setEnabled(hasAny);
            clearAllBtn.setClickable(hasAny);
            clearAllBtn.setFocusable(hasAny);
        };
        updateClearAllState.run();
        searchRow.addView(clearAllBtn);

        LinearLayout.LayoutParams searchParams = matchWrap();
        searchParams.bottomMargin = dp(8);
        contentContainer.addView(searchRow, searchParams);

        // App filter chip strip (shown when history spans multiple apps)
        HorizontalScrollView appFiltersScroll = new HorizontalScrollView(this);
        appFiltersScroll.setTag("history_app_filters");
        appFiltersScroll.setHorizontalScrollBarEnabled(false);
        appFiltersScroll.setVisibility(View.GONE);
        LinearLayout appFiltersRow = new LinearLayout(this);
        appFiltersRow.setOrientation(LinearLayout.HORIZONTAL);
        appFiltersRow.setGravity(Gravity.CENTER_VERTICAL);
        appFiltersScroll.addView(appFiltersRow, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams filterLp = matchWrap();
        filterLp.bottomMargin = dp(10);
        contentContainer.addView(appFiltersScroll, filterLp);

        // Inline Undo banner (shown smoothly right after deleting an entry)
        LinearLayout undoBanner = new LinearLayout(this);
        undoBanner.setTag("history_undo_banner");
        undoBanner.setOrientation(LinearLayout.HORIZONTAL);
        undoBanner.setGravity(Gravity.CENTER_VERTICAL);
        undoBanner.setPadding(dp(14), dp(8), dp(10), dp(8));
        undoBanner.setBackground(RamblerUiKit.roundedBackground(
                this, 16, pal.selected, 0, 0));
        undoBanner.setVisibility(View.GONE);

        TextView undoMsg = new TextView(this);
        undoMsg.setTag("history_undo_message");
        undoMsg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        undoMsg.setTypeface(RamblerUiKit.FONT_MEDIUM);
        undoMsg.setTextColor(pal.primary);
        undoMsg.setSingleLine(true);
        undoMsg.setEllipsize(TextUtils.TruncateAt.END);
        undoBanner.addView(undoMsg, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView undoActionBtn = RamblerUiKit.createPillButton(
                this, RamblerText.get(this, R.string.rambler_hist_undo_btn), true, pal, null);
        undoActionBtn.setTag("history_undo_button");
        undoActionBtn.setBackground(RamblerUiKit.pillBackground(
                this, pal.accent, pal.accent, 0, pal.pressed));
        undoActionBtn.setTextColor(pal.onAccent);
        LinearLayout.LayoutParams undoBtnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        undoBtnLp.leftMargin = dp(10);
        undoBanner.addView(undoActionBtn, undoBtnLp);

        LinearLayout.LayoutParams undoBannerLp = matchWrap();
        undoBannerLp.bottomMargin = dp(10);
        contentContainer.addView(undoBanner, undoBannerLp);

        LinearLayout listBox = new LinearLayout(this);
        listBox.setTag("history_list_box");
        listBox.setOrientation(LinearLayout.VERTICAL);
        contentContainer.addView(listBox, matchWrap());

        // Enable smooth transitions for Undo banner reveal/hide
        contentContainer.setLayoutTransition(RamblerUiKit.createSmoothLayoutTransition());

        SimpleDateFormat fmt = new SimpleDateFormat("MMM d, HH:mm", Locale.getDefault());
        SimpleDateFormat timeOnlyFmt = new SimpleDateFormat("HH:mm", Locale.getDefault());

        Runnable hideUndoBanner = () -> {
            if (pendingUndoDismissTask != null) {
                mainHandler.removeCallbacks(pendingUndoDismissTask);
                pendingUndoDismissTask = null;
            }
            lastDeletedHistoryEntry = null;
            lastDeletedHistoryIndex = -1;
            undoBanner.setVisibility(View.GONE);
        };

        Runnable[] rebuildList = new Runnable[1];
        Runnable rebuildAppFilters = () -> {
            Map<String, String> labels = packageLabelCache;
            Map<String, Integer> appCounts = new LinkedHashMap<String, Integer>();
            for (RamblerTextPipeline.HistoryEntry e : entries) {
                String pkg = e.packageName == null ? "" : e.packageName.trim();
                if (!pkg.isEmpty()) {
                    Integer c = appCounts.get(pkg);
                    appCounts.put(pkg, c == null ? 1 : (c + 1));
                }
            }
            if (!historyAppFilter.isEmpty() && !appCounts.containsKey(historyAppFilter)) {
                historyAppFilter = "";
            }
            if (appCounts.size() < 2) {
                appFiltersScroll.setVisibility(View.GONE);
                appFiltersRow.removeAllViews();
                return;
            }
            List<Map.Entry<String, Integer>> sorted =
                    new ArrayList<Map.Entry<String, Integer>>(appCounts.entrySet());
            Collections.sort(sorted, (a, b) -> Integer.compare(b.getValue(), a.getValue()));

            appFiltersRow.removeAllViews();
            appFiltersScroll.setVisibility(View.VISIBLE);

            // "All" chip
            boolean allSelected = historyAppFilter.isEmpty();
            TextView allChip = RamblerUiKit.createPillButton(
                    this,
                    RamblerText.get(this, R.string.rambler_hist_filter_all)
                            + " (" + entries.size() + ")",
                    allSelected,
                    pal,
                    () -> {
                        if (!historyAppFilter.isEmpty()) {
                            historyAppFilter = "";
                            rebuildList[0].run();
                        }
                    });
            allChip.setTag("history_filter_all");
            allChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            allChip.setPadding(dp(12), dp(6), dp(12), dp(6));
            allChip.setMinimumHeight(dp(34));
            LinearLayout.LayoutParams allLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            allLp.rightMargin = dp(6);
            appFiltersRow.addView(allChip, allLp);

            int maxChips = Math.min(sorted.size(), 8);
            for (int i = 0; i < maxChips; i++) {
                String pkg = sorted.get(i).getKey();
                int count = sorted.get(i).getValue();
                String appName = (labels != null && labels.containsKey(pkg)) ? labels.get(pkg) : pkg;
                boolean active = pkg.equals(historyAppFilter);

                LinearLayout chip = new LinearLayout(this);
                chip.setTag("history_filter_app_" + pkg);
                chip.setOrientation(LinearLayout.HORIZONTAL);
                chip.setGravity(Gravity.CENTER_VERTICAL);
                chip.setPadding(dp(9), dp(5), dp(11), dp(5));
                chip.setMinimumHeight(dp(34));
                chip.setClickable(true);
                chip.setFocusable(true);
                chip.setBackground(RamblerUiKit.pillBackground(
                        this,
                        active ? pal.selected : pal.surfaceAlt,
                        Color.TRANSPARENT,
                        0,
                        pal.pressed));

                ImageView icon = RamblerAppIconCache.createIconView(this, pkg, appName, 16);
                LinearLayout.LayoutParams iLp = new LinearLayout.LayoutParams(dp(16), dp(16));
                iLp.rightMargin = dp(6);
                chip.addView(icon, iLp);

                TextView tv = new TextView(this);
                tv.setText(appName + " (" + count + ")");
                tv.setSingleLine(true);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                tv.setTypeface(active ? RamblerUiKit.FONT_MEDIUM : RamblerUiKit.FONT_REGULAR);
                tv.setTextColor(active ? pal.accent : pal.primary);
                chip.addView(tv);

                chip.setOnClickListener(v -> {
                    historyAppFilter = pkg.equals(historyAppFilter) ? "" : pkg;
                    rebuildList[0].run();
                });

                LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cLp.rightMargin = dp(6);
                appFiltersRow.addView(chip, cLp);
            }
        };

        rebuildList[0] = () -> {
            rebuildAppFilters.run();
            Map<String, String> labels = packageLabelCache;
            listBox.removeAllViews();
            int shown = 0;
            String unknownApp = RamblerText.get(this, R.string.rambler_prod_history_unknown_app);

            long nowMs = RamblerDictationStats.currentWallTimeMs();
            int todayDay = calendarDayOrdinal(nowMs);
            Calendar yesterday = Calendar.getInstance();
            yesterday.setTimeInMillis(nowMs);
            yesterday.add(Calendar.DAY_OF_YEAR, -1);
            int yesterdayDay = calendarDayOrdinal(yesterday.getTimeInMillis());
            String lastGroupBucket = null;

            for (int idx = 0; idx < entries.size(); idx++) {
                final RamblerTextPipeline.HistoryEntry entry = entries.get(idx);
                if (!historyAppFilter.isEmpty()
                        && !historyAppFilter.equals(entry.packageName)) {
                    continue;
                }
                String appName = (labels != null && !entry.packageName.isEmpty()
                        && labels.containsKey(entry.packageName))
                        ? labels.get(entry.packageName)
                        : (entry.packageName.isEmpty() ? unknownApp : entry.packageName);
                if (!RamblerSettingsSearch.containsAllWords(
                        historySearchQuery, entry.text, appName, entry.packageName)) {
                    continue;
                }
                shown++;

                String bucket;
                if (entry.timestampMs > 0L) {
                    int entryDay = calendarDayOrdinal(entry.timestampMs);
                    if (entryDay == todayDay) {
                        bucket = RamblerText.get(this, R.string.rambler_hist_group_today);
                    } else if (entryDay == yesterdayDay) {
                        bucket = RamblerText.get(this, R.string.rambler_hist_group_yesterday);
                    } else {
                        bucket = RamblerText.get(this, R.string.rambler_hist_group_earlier);
                    }
                } else {
                    bucket = RamblerText.get(this, R.string.rambler_hist_group_earlier);
                }

                if (!bucket.equals(lastGroupBucket)) {
                    lastGroupBucket = bucket;
                    TextView groupHeader = new TextView(this);
                    groupHeader.setTag("history_date_header");
                    groupHeader.setText(bucket);
                    groupHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                    groupHeader.setTypeface(RamblerUiKit.FONT_MEDIUM);
                    groupHeader.setTextColor(pal.accent);
                    LinearLayout.LayoutParams ghLp = matchWrap();
                    ghLp.topMargin = shown == 1 ? dp(2) : dp(8);
                    ghLp.bottomMargin = dp(6);
                    ghLp.leftMargin = dp(4);
                    listBox.addView(groupHeader, ghLp);
                }

                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(dp(15), dp(12), dp(15), dp(12));
                card.setBackground(RamblerUiKit.groupedCardBackground(
                        this, RamblerUiKit.CardPosition.SINGLE, false));
                card.setClickable(true);
                card.setFocusable(true);
                card.setOnClickListener(v -> {
                    RamblerProductivityDialogs.copyToClipboard(this, entry.text);
                    showToast(RamblerText.get(this, R.string.rambler_prod_history_copied));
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
                if (!entry.packageName.isEmpty()) {
                    ImageView appIcon = RamblerAppIconCache.createIconView(
                            this, entry.packageName, appName, 18);
                    LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(18), dp(18));
                    iconLp.rightMargin = dp(7);
                    metaRow.addView(appIcon, iconLp);
                }

                TextView meta = new TextView(this);
                boolean isTodayOrYest = entry.timestampMs > 0L
                        && calendarDayOrdinal(entry.timestampMs) >= yesterdayDay;
                String ts = entry.timestampMs > 0
                        ? (isTodayOrYest
                                ? timeOnlyFmt.format(new Date(entry.timestampMs))
                                : fmt.format(new Date(entry.timestampMs)))
                        : "";
                meta.setText(ts.isEmpty() ? appName : (appName + " · " + ts));
                meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                meta.setTypeface(RamblerUiKit.FONT_MEDIUM);
                meta.setTextColor(pal.accent);
                metaRow.addView(meta, new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
                card.addView(metaRow, matchWrap());

                TextView body = new TextView(this);
                body.setText(entry.text);
                body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                body.setTextColor(pal.primary);
                body.setLineSpacing(0f, 1.18f);
                LinearLayout.LayoutParams bodyParams = matchWrap();
                bodyParams.topMargin = dp(5);
                card.addView(body, bodyParams);

                // Accessible pill action bar (>= 36dp tall touch targets)
                LinearLayout actionsRow = new LinearLayout(this);
                actionsRow.setOrientation(LinearLayout.HORIZONTAL);
                actionsRow.setGravity(Gravity.CENTER_VERTICAL);
                LinearLayout.LayoutParams actionsLp = matchWrap();
                actionsLp.topMargin = dp(10);

                TextView copyBtn = RamblerUiKit.createPillButton(
                        this,
                        RamblerText.get(this, R.string.rambler_common_copy),
                        false,
                        pal,
                        () -> {
                            RamblerProductivityDialogs.copyToClipboard(this, entry.text);
                            showToast(RamblerText.get(this, R.string.rambler_prod_history_copied));
                        });
                copyBtn.setTag("history_copy_btn");
                LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                copyLp.rightMargin = dp(8);
                actionsRow.addView(copyBtn, copyLp);

                TextView fixBtn = RamblerUiKit.createPillButton(
                        this,
                        RamblerText.get(this, R.string.rambler_hist_fix_learn_btn),
                        true,
                        pal,
                        () -> RamblerFixAndLearnDialog.show(
                                this,
                                entry,
                                appName,
                                RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY,
                                null));
                fixBtn.setTag("history_fix_btn");
                LinearLayout.LayoutParams fixLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                fixLp.rightMargin = dp(8);
                actionsRow.addView(fixBtn, fixLp);

                View actionSpacer = new View(this);
                actionsRow.addView(actionSpacer, new LinearLayout.LayoutParams(0, 1, 1.0f));

                TextView delBtn = RamblerUiKit.createPillButton(
                        this,
                        RamblerText.get(this, R.string.rambler_common_delete),
                        false,
                        pal,
                        () -> {
                            int originalIdx = entries.indexOf(entry);
                            RamblerTextPipeline.deleteHistoryEntry(this, entry.id);
                            entries.remove(entry);
                            lastDeletedHistoryEntry = entry;
                            lastDeletedHistoryIndex = Math.max(0, originalIdx);
                            String snippet = entry.text.length() > 26
                                    ? entry.text.substring(0, 26) + "…"
                                    : entry.text;
                            undoMsg.setText(RamblerText.format(
                                    this, R.string.rambler_hist_deleted_banner, snippet));
                            undoBanner.setVisibility(View.VISIBLE);
                            if (pendingUndoDismissTask != null) {
                                mainHandler.removeCallbacks(pendingUndoDismissTask);
                            }
                            pendingUndoDismissTask = hideUndoBanner;
                            mainHandler.postDelayed(pendingUndoDismissTask, UNDO_BANNER_TIMEOUT_MS);

                            searchInput.setHint(RamblerText.quantity(
                                    this, R.plurals.rambler_hist_search_hint, entries.size()));
                            updateClearAllState.run();
                            rebuildList[0].run();
                        });
                delBtn.setTag("history_delete_btn");
                actionsRow.addView(delBtn);

                card.addView(actionsRow, actionsLp);

                LinearLayout.LayoutParams cardParams = matchWrap();
                cardParams.bottomMargin = dp(9);
                listBox.addView(card, cardParams);
            }
            if (shown == 0) {
                TextView empty = new TextView(this);
                empty.setText(RamblerText.get(
                        this,
                        entries.isEmpty()
                                ? R.string.rambler_hist_empty_list
                                : R.string.rambler_prod_history_no_matches));
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                empty.setTextColor(pal.secondary);
                empty.setPadding(dp(6), dp(16), dp(6), dp(16));
                listBox.addView(empty);
            }
        };
        activeHistoryListRefresher = rebuildList[0];

        undoActionBtn.setOnClickListener(v -> {
            RamblerTextPipeline.HistoryEntry toRestore = lastDeletedHistoryEntry;
            int restoreIdx = lastDeletedHistoryIndex;
            hideUndoBanner.run();
            if (toRestore == null) {
                return;
            }
            RamblerTextPipeline.restoreHistoryEntry(this, toRestore, restoreIdx);
            int insertAt = Math.max(0, Math.min(restoreIdx, entries.size()));
            entries.add(insertAt, toRestore);
            searchInput.setHint(RamblerText.quantity(
                    this, R.plurals.rambler_hist_search_hint, entries.size()));
            updateClearAllState.run();
            rebuildList[0].run();
            showToast(RamblerText.get(this, R.string.rambler_hist_toast_restored));
        });

        clearAllBtn.setOnClickListener(v -> {
            if (entries.isEmpty()) {
                return;
            }
            showConfirmDialog(
                    RamblerText.get(this, R.string.rambler_prod_history_clear_title),
                    RamblerText.quantity(
                            this, R.plurals.rambler_prod_history_clear_message, entries.size()),
                    () -> {
                        hideUndoBanner.run();
                        RamblerTextPipeline.clearHistory(this);
                        entries.clear();
                        searchInput.setHint(RamblerText.quantity(
                                this, R.plurals.rambler_hist_search_hint, 0));
                        updateClearAllState.run();
                        rebuildList[0].run();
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
        rebuildList[0].run();
    }

    // =========================================================================
    // BACKUP & RESTORE
    // =========================================================================

    private void buildBackupSection() {
        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_backup_sec_header));
        LinearLayout group = RamblerUiKit.createCardGroup(this, false);
        addGroupRow(
                group,
                "backup_export",
                RamblerText.get(this, R.string.rambler_backup_export_title),
                RamblerText.get(this, R.string.rambler_backup_export_summary),
                null,
                true,
                () -> runAsync(() -> {
                    String payload = RamblerBackupManager.exportJson(this);
                    mainHandler.post(() -> {
                        pendingExportPayload = payload;
                        try {
                            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                            intent.addCategory(Intent.CATEGORY_OPENABLE);
                            intent.setType("application/json");
                            intent.putExtra(Intent.EXTRA_TITLE, RamblerBackupManager.BACKUP_FILE_NAME);
                            startActivityForResult(intent, REQ_EXPORT_BACKUP);
                        } catch (Throwable err) {
                            RamblerLog.w(TAG, "Backup export picker failed", err);
                            pendingExportPayload = null;
                            showToast(RamblerText.get(this, R.string.rambler_act_toast_no_save_dialog));
                        }
                    });
                }));
        addGroupRow(
                group,
                "backup_import",
                RamblerText.get(this, R.string.rambler_backup_import_title),
                RamblerText.get(this, R.string.rambler_backup_import_summary),
                null,
                true,
                () -> {
                    try {
                        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                        intent.addCategory(Intent.CATEGORY_OPENABLE);
                        intent.setType("*/*");
                        intent.putExtra(Intent.EXTRA_MIME_TYPES,
                                new String[]{"application/json", "text/plain", "*/*"});
                        startActivityForResult(intent, REQ_IMPORT_BACKUP);
                    } catch (Throwable err) {
                        RamblerLog.w(TAG, "Backup import picker failed", err);
                        showToast(RamblerText.get(this, R.string.rambler_act_toast_no_file_picker));
                    }
                });
        addGroupToParent(contentContainer, group);

        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_defaults_sec_header));
        LinearLayout defaultsGroup = RamblerUiKit.createCardGroup(this, false);
        addGroupRow(
                defaultsGroup,
                "restore_defaults",
                RamblerText.get(this, R.string.rambler_defaults_title),
                RamblerText.get(this, R.string.rambler_defaults_summary),
                null,
                true,
                this::confirmRestoreDefaults);
        addGroupToParent(contentContainer, defaultsGroup);
    }

    private void confirmRestoreDefaults() {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(RamblerText.get(this, R.string.rambler_defaults_dialog_title))
                .setMessage(RamblerText.get(this, R.string.rambler_defaults_dialog_message))
                .setPositiveButton(
                        RamblerText.get(this, R.string.rambler_common_reset),
                        (ignored, which) -> {
                            boolean restored = RamblerDefaultSettings.restore(this);
                            showToast(RamblerText.get(this, restored
                                    ? R.string.rambler_defaults_toast_done
                                    : R.string.rambler_defaults_toast_failed));
                            refreshUiPreservingScroll();
                        })
                .setNegativeButton(RamblerText.get(this, R.string.rambler_common_cancel), null)
                .create();
        RamblerUiKit.showM3Dialog(dialog);
    }

    private static boolean supportsQuickSandbox(String section) {
        return SECTION_WAVEFORM.equals(section)
                || SECTION_LIVE_PREVIEW.equals(section)
                || SECTION_LOCAL_ASR.equals(section)
                || SECTION_BEHAVIOR.equals(section);
    }

    /** Says when an option that only Google Rambler follows does nothing, or 0 when it works. */
    private int cloudOnlyNote() {
        if (!RamblerDynamicConfig.FEATURE_LOCAL_TINYASR) {
            return 0;
        }
        String engine = RamblerEnhancementsSettings.readVoiceEngine(this);
        if (RamblerEnhancementsSettings.VOICE_ENGINE_LOCAL.equals(engine)) {
            return R.string.rambler_cloud_only_phone;
        }
        return RamblerEnhancementsSettings.VOICE_ENGINE_AUTO.equals(engine)
                ? R.string.rambler_cloud_only_offline
                : 0;
    }

    private String cloudOnlySummary(int summaryRes) {
        String summary = RamblerText.get(this, summaryRes);
        int note = cloudOnlyNote();
        return note == 0 ? summary : summary + "\n" + RamblerText.get(this, note);
    }

    private String formatLocalAsrHubBadge() {
        String engine = RamblerEnhancementsSettings.readVoiceEngine(this);
        if (RamblerEnhancementsSettings.VOICE_ENGINE_LOCAL.equals(engine)) {
            return RamblerText.get(this, R.string.rambler_local_asr_engine_local);
        }
        if (RamblerEnhancementsSettings.VOICE_ENGINE_AUTO.equals(engine)) {
            return RamblerText.get(this, R.string.rambler_local_asr_engine_auto);
        }
        return RamblerText.get(this, R.string.rambler_local_asr_engine_rambler);
    }

    private void buildLocalAsrSection() {
        ensureLocalAsrDownloadListener();
        localAsrProgressViews.clear();
        String engine = RamblerEnhancementsSettings.readVoiceEngine(this);
        boolean styles = RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS;

        addSectionHeader(contentContainer,
                RamblerText.get(this, R.string.rambler_local_asr_engine_header));
        LinearLayout engines = RamblerUiKit.createCardGroup(this, false);
        addVoiceEngineRow(engines, "local_asr_engine", engine,
                RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER,
                R.string.rambler_local_asr_engine_rambler,
                styles ? R.string.rambler_local_asr_engine_rambler_desc
                        : R.string.rambler_local_asr_engine_rambler_desc_plain);
        addVoiceEngineRow(engines, "local_asr_engine_auto", engine,
                RamblerEnhancementsSettings.VOICE_ENGINE_AUTO,
                R.string.rambler_local_asr_engine_auto,
                R.string.rambler_local_asr_engine_auto_desc);
        addVoiceEngineRow(engines, "local_asr_engine_local", engine,
                RamblerEnhancementsSettings.VOICE_ENGINE_LOCAL,
                R.string.rambler_local_asr_engine_local,
                styles ? R.string.rambler_local_asr_engine_local_desc
                        : R.string.rambler_local_asr_engine_local_desc_plain);
        addGroupToParent(contentContainer, engines);
        if (RamblerDynamicConfig.MIC_ICON_HOOKED) {
            addSectionNote(contentContainer, R.string.rambler_local_asr_icon_note);
            LinearLayout micGesture = RamblerUiKit.createCardGroup(this, false);
            addGroupToggleRow(
                    micGesture,
                    "local_asr_mic_swipe",
                    RamblerText.get(this, R.string.rambler_local_asr_mic_swipe_title),
                    null,
                    RamblerText.get(this, R.string.rambler_local_asr_mic_swipe_summary),
                    RamblerEnhancementsSettings.readLocalAsrMicSwipeEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeLocalAsrMicSwipeEnabled(
                            this, checked));
            addGroupToParent(contentContainer, micGesture);
        }
        if (!RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER.equals(engine)) {
            addSectionNote(contentContainer, localAsrLimits(styles));
            addSectionNote(contentContainer, RamblerDynamicConfig.LOCAL_MIC_BUTTON_HOOKED
                    ? R.string.rambler_local_asr_mic_note
                    : R.string.rambler_local_asr_mic_cloud_note);
        }

        // Google Rambler needs no downloads. The rows are still built, so search can find them.
        LinearLayout offline = new LinearLayout(this);
        offline.setTag("local_asr_languages");
        offline.setOrientation(LinearLayout.VERTICAL);
        offline.setVisibility(RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER.equals(engine)
                ? View.GONE : View.VISIBLE);
        contentContainer.addView(offline, matchWrap());
        addSectionHeader(offline,
                RamblerText.get(this, R.string.rambler_local_asr_packs_header));
        LinearLayout languages = RamblerUiKit.createCardGroup(this, false);
        registerRowKey("local_asr_packs", languages);
        List<String> userTags = RamblerTinyAsrModels.keyboardLanguageTags(this);
        List<RamblerTinyAsrModels.ModelPack> installed = RamblerTinyAsrModels.installedPacks(this);
        List<RamblerTinyAsrModels.ModelPack> listed =
                new ArrayList<RamblerTinyAsrModels.ModelPack>(installed);
        for (RamblerTinyAsrModels.ModelPack pack
                : RamblerTinyAsrModels.suggestedPacks(this, userTags)) {
            listed.add(pack);
        }
        for (RamblerTinyAsrModels.ModelPack pack : RamblerTinyAsrModels.CATALOG) {
            // Picked under "Add another language".
            if (!listed.contains(pack)
                    && (RamblerTinyAsrModels.downloadPercent(pack)
                                    != RamblerTinyAsrModels.NOT_DOWNLOADING
                            || RamblerTinyAsrModels.downloadError(pack) != null)) {
                listed.add(pack);
            }
        }
        // The keyboard's own language first, whether it is downloaded or not.
        listed.sort((a, b) -> Integer.compare(
                firstLanguageMatch(a, userTags), firstLanguageMatch(b, userTags)));
        Set<String> covered = new LinkedHashSet<String>();
        for (RamblerTinyAsrModels.ModelPack pack : listed) {
            addLocalAsrPackRow(languages, pack, installed.contains(pack), userTags, covered);
            covered.addAll(pack.languages);
        }
        addGroupRow(
                languages,
                "local_asr_add_language",
                RamblerText.get(this, R.string.rambler_local_asr_pack_add),
                RamblerText.get(this, R.string.rambler_local_asr_pack_add_summary),
                null,
                true,
                this::showAddLocalAsrLanguage);
        addGroupToParent(offline, languages);

        if (installed.isEmpty()) {
            // Search results for it lead to where a language can be downloaded.
            registerRowKey("local_asr_language", languages);
        } else {
            LinearLayout spoken = RamblerUiKit.createCardGroup(this, false);
            List<String> switchable = RamblerTinyAsrModels.spokenLanguages(this);
            String chosen = RamblerEnhancementsSettings.readLocalAsrLanguage(this);
            addGroupRow(
                    spoken,
                    "local_asr_language",
                    RamblerText.get(this, R.string.rambler_local_asr_lang_title),
                    RamblerText.get(this, R.string.rambler_local_asr_lang_summary),
                    !switchable.isEmpty()
                            ? localAsrLanguageSigns(switchable)
                            : RamblerEnhancementsSettings.LOCAL_ASR_LANG_AUTO
                                            .equalsIgnoreCase(chosen)
                                    ? RamblerText.get(this, R.string.rambler_local_asr_lang_auto)
                                    : RamblerTinyAsrModels.languageDisplayName(this, chosen),
                    true,
                    this::showLocalAsrLanguagePicker);
            if (!switchable.isEmpty()) {
                addLocalAsrExtraRow(spoken, "local_asr_suggest",
                        RamblerTinyAsrModels.LANGUAGE_CHECK,
                        R.string.rambler_local_asr_suggest_title,
                        R.string.rambler_local_asr_suggest_summary,
                        RamblerEnhancementsSettings.readLocalAsrSuggestLanguage(this),
                        on -> RamblerTinyAsrModels.setSuggestsLanguage(this, on));
            }
            if (!readingHiddenPage
                    && !RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER.equals(engine)) {
                // For languages downloaded before there were paragraphs.
                RamblerTinyAsrModels.downloadMissingExtras(this);
            }
            addLocalAsrExtraRow(spoken, "local_asr_paragraphs",
                    RamblerTinyAsrModels.PARAGRAPHS,
                    R.string.rambler_local_asr_paragraphs_title,
                    R.string.rambler_local_asr_paragraphs_summary,
                    RamblerEnhancementsSettings.readLocalAsrParagraphs(this),
                    on -> RamblerTinyAsrModels.setParagraphs(this, on));
            addGroupToParent(offline, spoken);
        }
    }

    private static String localAsrLanguageSigns(List<String> codes) {
        List<String> signs = new ArrayList<String>();
        for (String code : codes) {
            signs.add(RamblerTinyAsrModels.languageSign(code));
        }
        return TextUtils.join(" / ", signs);
    }

    /** A setting that needs a small download of its own. */
    private void addLocalAsrExtraRow(
            LinearLayout group, String rowKey, RamblerTinyAsrModels.ModelPack extra,
            int titleRes, int summaryRes, boolean on, BooleanConsumer onChange) {
        int percent = RamblerTinyAsrModels.downloadPercent(extra);
        boolean downloading = percent != RamblerTinyAsrModels.NOT_DOWNLOADING;
        boolean installed = RamblerTinyAsrModels.isPackInstalled(this, extra);
        RamblerTinyAsrModels.DownloadError error = RamblerTinyAsrModels.downloadError(extra);
        String summary = downloading
                ? localAsrProgressText(percent)
                : error != null && !installed
                        ? RamblerText.get(this, localAsrErrorText(error))
                        : RamblerText.format(this, summaryRes, extra.approxDownloadMb);
        LinearLayout row = addGroupToggleRow(
                group,
                rowKey,
                RamblerText.get(this, titleRes),
                null,
                summary,
                downloading || (installed && on),
                checked -> {
                    onChange.accept(checked);
                    refreshUiPreservingScroll();
                });
        // The summary is the last line.
        localAsrProgressViews.put(extra.id, (TextView) row.getChildAt(row.getChildCount() - 1));
    }

    /** What works while the phone does the dictation, naming only what was patched in. */
    private String localAsrLimits(boolean styles) {
        String limits = RamblerText.get(this, styles
                ? R.string.rambler_local_asr_limits_styles
                : R.string.rambler_local_asr_limits_plain);
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            limits += "\n" + RamblerText.get(this, R.string.rambler_local_asr_limits_tools);
        }
        if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                || RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
            limits += "\n" + RamblerText.get(this, R.string.rambler_local_asr_limits_words);
        }
        return limits;
    }

    private static int firstLanguageMatch(
            RamblerTinyAsrModels.ModelPack pack, List<String> userTags) {
        for (int i = 0; i < userTags.size(); i++) {
            if (pack.findMatchingLanguageCode(userTags.get(i)) != null) {
                return i;
            }
        }
        return userTags.size();
    }

    private void addVoiceEngineRow(
            LinearLayout group, String rowKey, String current, String value,
            int titleRes, int summaryRes) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        final boolean checked = value.equals(current);
        RadioButton radio = new RadioButton(this);
        radio.setChecked(checked);
        radio.setButtonTintList(ColorStateList.valueOf(checked ? pal.accent : pal.secondary));
        radio.setClickable(false);
        radio.setFocusable(false);
        radio.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout card = addLocalAsrRow(
                group, rowKey, radio, RamblerText.get(this, titleRes),
                RamblerText.get(this, summaryRes), voiceEngineIcon(value, pal.primary));
        card.setSelected(checked);
        card.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(RadioButton.class.getName());
                info.setCheckable(true);
                info.setChecked(checked);
            }
        });
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> {
            RamblerEnhancementsSettings.writeVoiceEngine(this, value);
            RamblerMicIcon.refresh(this);
            refreshUiPreservingScroll();
            if (!RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER.equals(value)) {
                offerMissingLocalAsrLanguage();
            }
        });
    }

    /** The mic the keyboard shows for this choice, or nothing when its icon can't follow. */
    private View voiceEngineIcon(String engine, int color) {
        if (!RamblerDynamicConfig.MIC_ICON_HOOKED) {
            return null;
        }
        ImageView icon = new ImageView(this);
        icon.setImageDrawable(RamblerMicIcon.forSettings(this, engine, color));
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return icon;
    }

    /** A row with an optional view on each side. Its second line is {@code android.R.id.summary}. */
    private LinearLayout addLocalAsrRow(
            LinearLayout group, String rowKey, View start, String title, String summary, View end) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        if (start != null) {
            LinearLayout.LayoutParams startLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            startLp.setMarginEnd(dp(10));
            card.addView(start, startLp);
        }
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleView.setTypeface(RamblerUiKit.FONT_REGULAR);
        titleView.setTextColor(pal.primary);
        // Offline dictation is a new page as a whole, so its main choice needs no label of its own.
        showsAsNew(rowKey);
        texts.addView(titleView, matchWrap());
        TextView summaryView = new TextView(this);
        summaryView.setId(android.R.id.summary);
        summaryView.setText(summary);
        summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        summaryView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams summaryLp = matchWrap();
        summaryLp.topMargin = dp(3);
        texts.addView(summaryView, summaryLp);
        card.addView(texts, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        if (end != null) {
            LinearLayout.LayoutParams endLp = end instanceof FrameLayout
                    ? new LinearLayout.LayoutParams(dp(40), dp(40))
                    : new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);
            endLp.setMarginStart(dp(12));
            card.addView(end, endLp);
        }
        registerRowKey(rowKey, card);
        group.addView(card, matchWrap());
        return card;
    }

    private void addLocalAsrPackRow(
            LinearLayout group,
            RamblerTinyAsrModels.ModelPack pack,
            boolean installed,
            List<String> userTags,
            Set<String> covered) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        // The user's own languages name the row, and the rest of the pack is a bonus. A language
        // that a row above already has can't name this one too, as "Delete English?" twice would.
        LinkedHashSet<String> own = new LinkedHashSet<String>();
        for (String tag : userTags) {
            String code = pack.findMatchingLanguageCode(tag);
            if (code != null) {
                own.add(code);
            }
        }
        own.removeAll(covered);
        if (own.isEmpty()) {
            own.addAll(pack.languages);
            own.removeAll(covered);
        }
        if (own.isEmpty()) {
            own.addAll(pack.languages);
        }
        List<String> others = new ArrayList<String>(pack.languages);
        others.removeAll(own);
        List<String> ownNames = new ArrayList<String>();
        for (String code : own) {
            ownNames.add(RamblerTinyAsrModels.languageDisplayName(this, code));
        }
        String title = TextUtils.join(", ", ownNames);

        int percent = RamblerTinyAsrModels.downloadPercent(pack);
        RamblerTinyAsrModels.DownloadError error = RamblerTinyAsrModels.downloadError(pack);
        String summary;
        View button;
        if (installed) {
            long bytes = RamblerTinyAsrModels.packFile(this, pack).length();
            int mb = (int) Math.max(1L, Math.round(bytes / (1024.0 * 1024.0)));
            summary = RamblerText.format(this, R.string.rambler_local_asr_pack_ready, mb);
            button = RamblerUiKit.createIconButton(
                    this, RamblerUiKit.IconType.DELETE,
                    RamblerText.format(this, R.string.rambler_local_asr_pack_delete_cd, title),
                    false, pal, () -> confirmDeleteLocalAsrPack(pack, title));
        } else if (percent != RamblerTinyAsrModels.NOT_DOWNLOADING) {
            summary = localAsrProgressText(percent);
            button = RamblerUiKit.createPillButton(
                    this, RamblerText.get(this, R.string.rambler_common_cancel), false, pal,
                    () -> RamblerTinyAsrModels.cancelDownload(pack));
        } else {
            summary = error != null
                    ? RamblerText.get(this, localAsrErrorText(error))
                    : RamblerText.format(
                            this, R.string.rambler_local_asr_pack_size, pack.approxDownloadMb);
            button = RamblerUiKit.createPillButton(
                    this, RamblerText.get(this, R.string.rambler_local_asr_pack_get), true, pal,
                    () -> downloadLocalAsrPack(pack, title));
        }
        if (!others.isEmpty()
                && error == null
                && percent == RamblerTinyAsrModels.NOT_DOWNLOADING) {
            summary = summary + "\n" + RamblerText.format(
                    this, R.string.rambler_local_asr_pack_also, localAsrLanguageNames(others));
        }
        LinearLayout card = addLocalAsrRow(
                group, "local_asr_pack_" + pack.id, null, title, summary, button);
        localAsrProgressViews.put(pack.id, card.findViewById(android.R.id.summary));
    }

    private String localAsrLanguageNames(Collection<String> codes) {
        List<String> names = new ArrayList<String>();
        for (String code : codes) {
            names.add(RamblerTinyAsrModels.languageNameInSentence(this, code));
        }
        return TextUtils.join(", ", names);
    }

    private String localAsrProgressText(int percent) {
        return percent == RamblerTinyAsrModels.WAITING
                ? RamblerText.get(this, R.string.rambler_local_asr_pack_waiting)
                : RamblerText.format(this, R.string.rambler_local_asr_pack_downloading, percent);
    }

    private static int localAsrErrorText(RamblerTinyAsrModels.DownloadError error) {
        switch (error) {
            case NO_CONNECTION:
                return R.string.rambler_local_asr_err_connection;
            case NO_SPACE:
                return R.string.rambler_local_asr_err_space;
            default:
                return R.string.rambler_local_asr_err_other;
        }
    }

    private void ensureLocalAsrDownloadListener() {
        if (localAsrDownloadListener != null) {
            return;
        }
        localAsrDownloadListener = (pack, startedOrEnded) -> {
            if (isFinishing() || isDestroyed() || !SECTION_LOCAL_ASR.equals(activeSection)) {
                return;
            }
            if (startedOrEnded) {
                refreshUiPreservingScroll();
                return;
            }
            TextView progress = localAsrProgressViews.get(pack.id);
            int percent = RamblerTinyAsrModels.downloadPercent(pack);
            if (progress != null && percent != RamblerTinyAsrModels.NOT_DOWNLOADING) {
                progress.setText(localAsrProgressText(percent));
            }
        };
        RamblerTinyAsrModels.addDownloadListener(localAsrDownloadListener);
    }

    private boolean isOnMobileData() {
        ConnectivityManager cm = getSystemService(ConnectivityManager.class);
        return cm != null
                && RamblerTinyAsrRuntime.isNetworkOnline(this)
                && cm.isActiveNetworkMetered();
    }

    private void downloadLocalAsrPack(RamblerTinyAsrModels.ModelPack pack, String name) {
        if (isOnMobileData()) {
            askToDownloadLocalAsrPack(pack, name, R.string.rambler_local_asr_metered_msg);
        } else {
            RamblerTinyAsrModels.startDownload(this, pack);
        }
    }

    private void askToDownloadLocalAsrPack(
            RamblerTinyAsrModels.ModelPack pack, String name, int messageRes) {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(RamblerText.format(this, R.string.rambler_local_asr_need_title, name))
                .setMessage(RamblerText.format(this, messageRes, pack.approxDownloadMb))
                .setPositiveButton(
                        RamblerText.get(this, R.string.rambler_local_asr_pack_get),
                        (d, which) -> RamblerTinyAsrModels.startDownload(this, pack))
                .setNegativeButton(RamblerText.get(this, R.string.rambler_start_off_dismiss), null)
                .create();
        RamblerUiKit.showM3Dialog(dialog);
    }

    /** Choosing to dictate on the phone does nothing until the language is there. */
    private void offerMissingLocalAsrLanguage() {
        List<String> userTags = RamblerTinyAsrModels.keyboardLanguageTags(this);
        String wanted = RamblerTinyAsrModels.wantedLanguage(
                RamblerEnhancementsSettings.readLocalAsrLanguage(this), userTags.get(0));
        if (RamblerTinyAsrModels.resolveReadyModel(this, wanted, wanted) != null) {
            return;
        }
        RamblerTinyAsrModels.ModelPack pack =
                RamblerTinyAsrModels.packToDownload(wanted, userTags);
        if (pack == null) {
            showToast(RamblerText.format(this, R.string.rambler_local_asr_toast_unsupported,
                    RamblerTinyAsrModels.languageDisplayName(this, wanted)));
        } else if (RamblerTinyAsrModels.downloadPercent(pack)
                == RamblerTinyAsrModels.NOT_DOWNLOADING) {
            askToDownloadLocalAsrPack(
                    pack,
                    RamblerTinyAsrModels.languageDisplayName(
                            this, pack.findMatchingLanguageCode(wanted)),
                    isOnMobileData()
                            ? R.string.rambler_local_asr_metered_msg
                            : R.string.rambler_local_asr_need_msg);
        }
    }

    private void showAddLocalAsrLanguage() {
        List<String> codes = RamblerTinyAsrModels.downloadableLanguageCodes(this);
        Collator collator = Collator.getInstance(
                Locale.forLanguageTag(RamblerText.resolveLanguageTag(this)));
        codes.sort((a, b) -> collator.compare(
                RamblerTinyAsrModels.languageDisplayName(this, a),
                RamblerTinyAsrModels.languageDisplayName(this, b)));
        String[] labels = new String[codes.size()];
        for (int i = 0; i < labels.length; i++) {
            labels[i] = RamblerTinyAsrModels.languageDisplayName(this, codes.get(i));
        }
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(RamblerText.get(this, R.string.rambler_local_asr_pack_add))
                .setItems(labels, (d, which) -> downloadLocalAsrPack(
                        RamblerTinyAsrModels.packToDownload(
                                codes.get(which), RamblerTinyAsrModels.keyboardLanguageTags(this)),
                        labels[which]))
                .setNegativeButton(RamblerText.get(this, R.string.rambler_common_cancel), null)
                .create();
        RamblerUiKit.showM3Dialog(dialog);
    }

    /** None is the keyboard's language, one is always that, and several get a button to switch. */
    private void showLocalAsrLanguagePicker() {
        List<String> codes = RamblerTinyAsrModels.installedLanguageCodes(this);
        final LinkedHashSet<String> picked =
                new LinkedHashSet<String>(RamblerTinyAsrModels.spokenLanguages(this));
        String current = RamblerEnhancementsSettings.readLocalAsrLanguage(this);
        if (picked.isEmpty() && codes.contains(current)) {
            picked.add(current);
        }
        String[] labels = new String[codes.size() + 1];
        boolean[] checked = new boolean[labels.length];
        labels[0] = RamblerText.get(this, R.string.rambler_local_asr_lang_auto);
        checked[0] = picked.isEmpty();
        for (int i = 0; i < codes.size(); i++) {
            labels[i + 1] = RamblerTinyAsrModels.languageDisplayName(this, codes.get(i));
            checked[i + 1] = picked.contains(codes.get(i));
        }
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(RamblerText.get(this, R.string.rambler_local_asr_lang_title))
                .setMultiChoiceItems(labels, checked, (d, which, on) -> {
                    ListView list = ((AlertDialog) d).getListView();
                    if (which == 0) {
                        picked.clear();
                    } else if (!on) {
                        picked.remove(codes.get(which - 1));
                    } else if (picked.size() < RamblerTinyAsrModels.MAX_SPOKEN_LANGUAGES) {
                        picked.add(codes.get(which - 1));
                    } else {
                        showToast(RamblerText.format(this, R.string.rambler_local_asr_toast_lang_max,
                                RamblerTinyAsrModels.MAX_SPOKEN_LANGUAGES));
                    }
                    for (int i = 0; i < checked.length; i++) {
                        checked[i] = i == 0
                                ? picked.isEmpty() : picked.contains(codes.get(i - 1));
                        list.setItemChecked(i, checked[i]);
                    }
                })
                .setPositiveButton(RamblerText.get(this, R.string.rambler_common_save), (d, which) -> {
                    List<String> chosen = new ArrayList<String>(codes);
                    chosen.retainAll(picked);
                    if (!RamblerTinyAsrModels.pickLanguages(this, chosen)) {
                        showToast(RamblerText.get(this, R.string.rambler_local_asr_toast_lang_failed));
                    }
                    refreshUiPreservingScroll();
                })
                .setNegativeButton(RamblerText.get(this, R.string.rambler_common_cancel), null)
                .create();
        RamblerUiKit.showM3Dialog(dialog);
    }

    private void confirmDeleteLocalAsrPack(RamblerTinyAsrModels.ModelPack pack, String name) {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(RamblerText.format(
                        this, R.string.rambler_local_asr_pack_delete_title, name))
                .setMessage(RamblerText.format(
                        this,
                        R.string.rambler_local_asr_pack_delete_msg,
                        localAsrLanguageNames(pack.languages)))
                .setPositiveButton(
                        RamblerText.get(this, R.string.rambler_common_delete),
                        (d, which) -> {
                            RamblerTinyAsrModels.deletePack(this, pack);
                            refreshUiPreservingScroll();
                        })
                .setNegativeButton(RamblerText.get(this, R.string.rambler_common_cancel), null)
                .create();
        RamblerUiKit.showM3Dialog(dialog);
    }

    /**
     * Adds a top-bar "Try" pill button and a pinned slide-down dictation sandbox drawer right
     * below the top bar so users can test waveform, live preview, or dictation tweaks on the spot.
     */
    private void attachSubpageSandbox(RamblerUiKit.TopBarScaffold scaffold) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        LinearLayout drawer = new LinearLayout(this);
        drawer.setTag("subpage_sandbox_drawer");
        drawer.setOrientation(LinearLayout.VERTICAL);
        drawer.setBackgroundColor(pal.background);
        drawer.setPadding(dp(16), dp(8), dp(16), dp(10));
        drawer.setVisibility(View.GONE);

        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.HORIZONTAL);
        inner.setGravity(Gravity.CENTER_VERTICAL);
        inner.setPadding(dp(12), dp(6), dp(8), dp(6));
        inner.setBackground(RamblerUiKit.roundedBackground(this, 16, pal.surface, pal.accent, 1));

        EditText input = new EditText(this);
        input.setTag("subpage_sandbox_input");
        input.setHint(RamblerText.get(this, R.string.rambler_hub_sandbox_hint_normal));
        input.setText(sandboxDraftText);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        input.setTextColor(pal.primary);
        input.setHintTextColor(pal.secondary);
        input.setBackground(null);
        input.setSingleLine(false);
        input.setMinLines(1);
        input.setMaxLines(3);
        input.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                sandboxDraftText = s == null ? "" : s.toString();
            }
        });
        inner.addView(input, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView clearBtn = RamblerUiKit.createPillButton(
                this,
                RamblerText.get(this, R.string.rambler_common_clear),
                false,
                pal,
                () -> input.setText(""));
        clearBtn.setTag("subpage_sandbox_clear");
        clearBtn.setPadding(dp(10), dp(5), dp(10), dp(5));
        clearBtn.setMinimumHeight(dp(32));
        LinearLayout.LayoutParams clLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clLp.leftMargin = dp(8);
        inner.addView(clearBtn, clLp);

        drawer.addView(inner, matchWrap());

        View bottomLine = new View(this);
        bottomLine.setBackgroundColor(pal.stroke);
        LinearLayout.LayoutParams lineLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1)));
        lineLp.topMargin = dp(8);
        drawer.addView(bottomLine, lineLp);

        // Insert right below the top bar (index 1), above ScrollView so keyboard never hides it.
        scaffold.root.addView(drawer, 1, matchWrap());
        subpageSandboxDrawer = drawer;
        subpageSandboxInput = input;

        LinearLayout actionPill = scaffold.addActionPill(
                this,
                RamblerText.get(this, R.string.rambler_topbar_try_btn),
                RamblerUiKit.IconType.SANDBOX,
                "topbar_try_sandbox_btn",
                () -> {
                    subpageSandboxVisible = !subpageSandboxVisible;
                    drawer.setVisibility(subpageSandboxVisible ? View.VISIBLE : View.GONE);
                    if (subpageSandboxBtnLabel != null) {
                        subpageSandboxBtnLabel.setText(RamblerText.get(
                                this,
                                subpageSandboxVisible
                                        ? R.string.rambler_topbar_try_hide
                                        : R.string.rambler_topbar_try_btn));
                    }
                    if (subpageSandboxVisible) {
                        input.requestFocus();
                        input.setSelection(input.getText().length());
                        InputMethodManager imm = (InputMethodManager) getSystemService(
                                Context.INPUT_METHOD_SERVICE);
                        if (imm != null) {
                            imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
                        }
                    } else {
                        InputMethodManager imm = (InputMethodManager) getSystemService(
                                Context.INPUT_METHOD_SERVICE);
                        if (imm != null) {
                            imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
                        }
                    }
                });
        for (int i = 0; i < actionPill.getChildCount(); i++) {
            View child = actionPill.getChildAt(i);
            if (child instanceof TextView) {
                subpageSandboxBtnLabel = (TextView) child;
                break;
            }
        }
    }

    private static int calendarDayOrdinal(long wallMs) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(wallMs);
        return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR);
    }

    /**
     * Toggle row with an embedded visual mini-preview right below the summary so users can see
     * how an opt-in keyboard UI feature will look before turning it on.
     */
    private LinearLayout addGroupToggleRowWithPreview(
            LinearLayout group,
            String rowKey,
            String title,
            String summary,
            boolean initialChecked,
            View previewView,
            BooleanConsumer onToggle) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(12), dp(14), dp(13));
        card.setClickable(true);
        card.setFocusable(true);

        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleView.setTypeface(RamblerUiKit.FONT_REGULAR);
        titleView.setTextColor(pal.primary);
        textCol.addView(
                RamblerUiKit.withNewLabel(titleView, showsAsNew(rowKey), pal), matchWrap());

        TextView summaryView = new TextView(this);
        summaryView.setText(summary);
        summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        summaryView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams sumLp = matchWrap();
        sumLp.topMargin = dp(3);
        textCol.addView(summaryView, sumLp);

        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        textLp.rightMargin = dp(12);
        headerRow.addView(textCol, textLp);

        RamblerUiKit.PillSwitchView pillSwitch = new RamblerUiKit.PillSwitchView(this);
        pillSwitch.setCheckedSilent(initialChecked);
        pillSwitch.setClickable(false);
        pillSwitch.setFocusable(false);
        headerRow.addView(pillSwitch);

        card.addView(headerRow, matchWrap());

        if (previewView != null) {
            LinearLayout.LayoutParams prevLp = matchWrap();
            prevLp.topMargin = dp(10);
            card.addView(previewView, prevLp);
        }

        card.setOnClickListener(v -> {
            boolean next = !pillSwitch.isChecked();
            pillSwitch.setChecked(next, true);
            onToggle.accept(next);
        });

        registerRowKey(rowKey, card);
        group.addView(card, matchWrap());
        return card;
    }

    private LinearLayout buildLivePreviewBadgesMiniPreview(
            RamblerWaveformDialogs.Palette pal, boolean enabled) {
        LinearLayout strip = new LinearLayout(this);
        strip.setTag("live_preview_badges_inline_preview");
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.setGravity(Gravity.CENTER_VERTICAL);
        strip.setPadding(dp(10), dp(7), dp(10), dp(7));
        strip.setBackground(RamblerUiKit.roundedBackground(this, 12, pal.surfaceAlt, 0, 0));
        strip.setAlpha(enabled ? 1.0f : 0.58f);

        TextView trPill = new TextView(this);
        trPill.setText(RamblerText.get(this, R.string.rambler_lp_badge_sample_translate));
        trPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        trPill.setTypeface(RamblerUiKit.FONT_MEDIUM);
        trPill.setTextColor(pal.accent);
        trPill.setPadding(dp(8), dp(2), dp(8), dp(2));
        trPill.setBackground(RamblerUiKit.roundedBackground(this, 999, pal.selected, 0, 0));
        strip.addView(trPill);

        TextView stylePill = new TextView(this);
        stylePill.setText(RamblerText.get(this, R.string.rambler_lp_badge_sample_style));
        stylePill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        stylePill.setTypeface(RamblerUiKit.FONT_MEDIUM);
        stylePill.setTextColor(pal.primary);
        stylePill.setPadding(dp(8), dp(2), dp(8), dp(2));
        stylePill.setBackground(RamblerUiKit.roundedBackground(this, 999, pal.surface, 0, 0));
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.leftMargin = dp(6);
        strip.addView(stylePill, sLp);
        return strip;
    }

    private LinearLayout buildPostBarCountdownMiniPreview(
            RamblerWaveformDialogs.Palette pal, boolean enabled) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setTag("post_bar_countdown_preview");
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setAlpha(enabled ? 1.0f : 0.58f);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.VERTICAL);
        bar.setPadding(dp(10), dp(7), dp(10), dp(4));
        bar.setBackground(RamblerUiKit.roundedBackground(this, 16, pal.surfaceAlt, 0, 0));

        LinearLayout chipsRow = new LinearLayout(this);
        chipsRow.setOrientation(LinearLayout.HORIZONTAL);
        chipsRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView closeX = new TextView(this);
        closeX.setText("\u2715");
        closeX.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        closeX.setTextColor(pal.secondary);
        closeX.setGravity(Gravity.CENTER);
        closeX.setBackground(RamblerUiKit.roundedBackground(this, 999, pal.surface, pal.stroke, 1));
        LinearLayout.LayoutParams xLp = new LinearLayout.LayoutParams(dp(22), dp(22));
        xLp.rightMargin = dp(6);
        chipsRow.addView(closeX, xLp);

        String[] sampleChips = {
                RamblerText.get(this, R.string.rambler_pd_undo_chip_original),
                RamblerText.get(this, R.string.rambler_pd_chips_builtin_shorten),
                RamblerText.get(this, R.string.rambler_pd_chips_builtin_polish)
        };
        for (int i = 0; i < sampleChips.length; i++) {
            TextView chip = new TextView(this);
            chip.setText(sampleChips[i]);
            chip.setSingleLine(true);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            chip.setTypeface(i == 0 ? RamblerUiKit.FONT_MEDIUM : RamblerUiKit.FONT_REGULAR);
            chip.setTextColor(i == 0 ? pal.accent : pal.primary);
            chip.setPadding(dp(8), dp(3), dp(8), dp(3));
            chip.setBackground(RamblerUiKit.roundedBackground(
                    this, 999, i == 0 ? pal.selected : pal.surface, 0, 0));
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i < sampleChips.length - 1) {
                cLp.rightMargin = dp(5);
            }
            chipsRow.addView(chip, cLp);
        }
        bar.addView(chipsRow, matchWrap());

        // 2dp countdown hairline preview along the bottom of the capsule
        FrameLayout track = new FrameLayout(this);
        track.setBackground(RamblerUiKit.roundedBackground(
                this, 999, RamblerWaveformDialogs.withAlpha(pal.accent, 42), 0, 0));
        View fill = new View(this);
        fill.setBackground(RamblerUiKit.roundedBackground(this, 999, pal.accent, 0, 0));
        track.addView(fill, new FrameLayout.LayoutParams(dp(140), ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout.LayoutParams trLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(2, dp(2)));
        trLp.topMargin = dp(6);
        trLp.leftMargin = dp(4);
        trLp.rightMargin = dp(4);
        bar.addView(track, trLp);

        wrap.addView(bar, matchWrap());

        TextView caption = new TextView(this);
        caption.setText(RamblerText.get(this, R.string.rambler_pd_countdown_preview_caption));
        caption.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        caption.setTextColor(pal.secondary);
        LinearLayout.LayoutParams capLp = matchWrap();
        capLp.topMargin = dp(5);
        wrap.addView(caption, capLp);
        return wrap;
    }

    private LinearLayout buildPausePeekMiniPreview(
            RamblerWaveformDialogs.Palette pal, boolean enabled) {
        LinearLayout bar = new LinearLayout(this);
        bar.setTag("pause_peek_preview");
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(12), dp(7), dp(8), dp(7));
        bar.setBackground(RamblerUiKit.roundedBackground(this, 999, pal.surfaceAlt, 0, 0));
        bar.setAlpha(enabled ? 1.0f : 0.58f);

        TextView cancel = new TextView(this);
        cancel.setText("\u2715");
        cancel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        cancel.setTextColor(pal.primary);
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cLp.rightMargin = dp(10);
        bar.addView(cancel, cLp);

        LinearLayout center = new LinearLayout(this);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView status = new TextView(this);
        status.setText(RamblerText.get(this, R.string.rambler_pause_peek_sample_status));
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        status.setTypeface(RamblerUiKit.FONT_MEDIUM);
        status.setTextColor(pal.primary);
        status.setSingleLine(true);
        center.addView(status);

        TextView tail = new TextView(this);
        tail.setText(RamblerText.get(this, R.string.rambler_pause_peek_sample_tail));
        tail.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        tail.setTextColor(pal.secondary);
        tail.setSingleLine(true);
        tail.setEllipsize(TextUtils.TruncateAt.START);
        center.addView(tail);

        bar.addView(center, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView resume = new TextView(this);
        resume.setText("\u25B6");
        resume.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        resume.setTextColor(pal.primary);
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rLp.leftMargin = dp(8);
        rLp.rightMargin = dp(8);
        bar.addView(resume, rLp);

        TextView done = new TextView(this);
        done.setText("\u2713");
        done.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        done.setTypeface(RamblerUiKit.FONT_MEDIUM);
        done.setTextColor(pal.onAccent);
        done.setGravity(Gravity.CENTER);
        done.setBackground(RamblerUiKit.roundedBackground(this, 999, pal.accent, 0, 0));
        bar.addView(done, new LinearLayout.LayoutParams(dp(24), dp(24)));

        return bar;
    }

    // =========================================================================
    // SHARED HELPERS, GROUPED CARDS & PILL SWITCH ROWS
    // =========================================================================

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
            Map<String, String> labels = new HashMap<String, String>();
            for (RamblerCustomInstructionRules.AppEntry entry : apps) {
                labels.put(entry.packageName, entry.label);
            }
            installedAppsCache = apps;
            packageLabelCache = labels;
            loadingInstalledApps = false;
            mainHandler.post(() -> {
                if (isFinishing()) {
                    return;
                }
                if (activeSection == null) {
                    // Rules were read with package names. Read them again with app names.
                    searchIndexFresh = false;
                    if (hubSearchRefresher != null && !hubSearchQuery.trim().isEmpty()) {
                        startSearchIndex();
                    }
                } else if (SECTION_HISTORY_LIST.equals(activeSection) && activeHistoryListRefresher != null) {
                    activeHistoryListRefresher.run();
                } else if (SECTION_CUSTOM_INSTRUCTIONS.equals(activeSection)) {
                    if (!RamblerCustomInstructionRules.readRules(this).isEmpty()
                            || !RamblerCustomInstructionRules.readDisabledApps(this).isEmpty()) {
                        refreshUiPreservingScroll();
                    }
                } else if (SECTION_POST_AI.equals(activeSection)) {
                    boolean hasScoped = false;
                    for (RamblerPostDictationByok.TranslationRule rule : RamblerPostDictationByok.readTranslationRules(this)) {
                        if (!rule.packages.isEmpty()) {
                            hasScoped = true;
                            break;
                        }
                    }
                    if (!hasScoped) {
                        for (RamblerPostDictationByok.CustomPrompt cp : RamblerPostDictationByok.readCustomPrompts(this)) {
                            if (!cp.packages.isEmpty()) {
                                hasScoped = true;
                                break;
                            }
                        }
                    }
                    if (hasScoped) {
                        refreshUiPreservingScroll();
                    }
                } else if (SECTION_PRODUCTIVITY.equals(activeSection)) {
                    if (!RamblerEnhancementsSettings.readAutoSearchApps(this).isEmpty()) {
                        refreshUiPreservingScroll();
                    }
                } else if (SECTION_DICTIONARY.equals(activeSection)) {
                    for (RamblerTextPipeline.ReplaceRule rule : RamblerTextPipeline.readReplaceRules(this)) {
                        if (!rule.packages.isEmpty()) {
                            refreshUiPreservingScroll();
                            break;
                        }
                    }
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
        showToast(RamblerText.get(this, R.string.rambler_act_toast_loading_apps));
        runAsync(() -> {
            List<RamblerCustomInstructionRules.AppEntry> apps =
                    RamblerCustomInstructionRules.loadInstalledLauncherApps(this);
            Map<String, String> labels = new HashMap<String, String>();
            for (RamblerCustomInstructionRules.AppEntry entry : apps) {
                labels.put(entry.packageName, entry.label);
            }
            installedAppsCache = apps;
            packageLabelCache = labels;
            loadingInstalledApps = false;
            mainHandler.post(() -> {
                if (!isFinishing()) {
                    callback.onReady(apps, labels);
                }
            });
        });
    }

    private void syncContactsNow() {
        RamblerContactsRuntime.syncNowAsync(this, result -> mainHandler.post(() -> {
            switch (result.getStatus()) {
                case ADDED:
                    showToast(RamblerText.quantity(
                            this,
                            R.plurals.rambler_dict_toast_contacts_synced,
                            result.getAddedCount()));
                    break;
                case UP_TO_DATE:
                    showToast(RamblerText.get(this, R.string.rambler_dict_toast_contacts_up_to_date));
                    break;
                case NO_PERMISSION:
                    showToast(RamblerText.get(this, R.string.rambler_dict_toast_contacts_no_perm));
                    break;
                case STORE_NOT_READY:
                    showToast(RamblerText.get(this, R.string.rambler_dict_toast_not_ready));
                    break;
                case BUSY:
                    showToast(RamblerText.get(this, R.string.rambler_dict_toast_contacts_busy));
                    break;
                default:
                    showToast(RamblerText.get(this, R.string.rambler_dict_toast_contacts_failed));
                    break;
            }
            refreshUiPreservingScroll();
        }));
    }

    private void openColorDialog(
            String title,
            String currentColor,
            String currentSelection,
            String customColor,
            RamblerWaveformSettings.SettingsSnapshot snapshot,
            boolean isProcessingSlot,
            Runnable onUpdated) {
        String[] summaries = {
                RamblerText.get(this, R.string.rambler_wf_color_adaptive_summary),
                RamblerText.get(this, R.string.rambler_wf_color_system_accent_summary),
                COLOR_VALUES[2], COLOR_VALUES[3], COLOR_VALUES[4], COLOR_VALUES[5],
                COLOR_VALUES[6], COLOR_VALUES[7], COLOR_VALUES[8], COLOR_VALUES[9],
                customColor == null ? "" : customColor
        };
        String[] labels = resolveTextArray(
                isProcessingSlot ? PROCESSING_COLOR_LABEL_RES : LISTENING_COLOR_LABEL_RES);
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
                        title, currentColor, customColor, snapshot, isProcessingSlot, onUpdated),
                selected -> {
                    if (isProcessingSlot) {
                        RamblerWaveformSettings.writeProcessingColor(this, selected);
                    } else {
                        RamblerWaveformSettings.writeListeningColor(this, selected);
                    }
                    if (onUpdated != null) {
                        onUpdated.run();
                    }
                });
    }

    private void openCustomColorDialog(
            String title,
            String currentColor,
            String customColor,
            RamblerWaveformSettings.SettingsSnapshot snapshot,
            boolean isProcessingSlot,
            Runnable onUpdated) {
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
                    if (onUpdated != null) {
                        onUpdated.run();
                    }
                });
    }

    private void addSectionHeader(LinearLayout parent, String title) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        TextView header = new TextView(this);
        header.setTag(RamblerSettingsSearch.TAG_HEADER);
        header.setText(title);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        header.setTypeface(RamblerUiKit.FONT_MEDIUM);
        header.setTextColor(pal.accent);
        LinearLayout.LayoutParams params = matchWrap();
        params.topMargin = parent.getChildCount() == 0 ? dp(2) : dp(16);
        params.bottomMargin = dp(7);
        params.leftMargin = dp(6);
        parent.addView(header, params);
    }

    private int countChangedDictationOptions() {
        int changed = 0;
        if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
            changed += RamblerEnhancementsSettings.readCursorEditingEnabled(this)
                    != RamblerEnhancementsSettings.DEFAULT_CURSOR_EDITING_ENABLED ? 1 : 0;
            changed += RamblerEnhancementsSettings.readSmartCursorAfterEditEnabled(this)
                    != RamblerEnhancementsSettings.DEFAULT_SMART_CURSOR_AFTER_EDIT ? 1 : 0;
            changed += RamblerEnhancementsSettings.readReselectAfterEditEnabled(this)
                    != RamblerEnhancementsSettings.DEFAULT_RESELECT_AFTER_EDIT ? 1 : 0;
        }
        changed += RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(this)
                != RamblerEnhancementsSettings.DEFAULT_PRESERVE_TRANSCRIPT_ON_UNDO ? 1 : 0;
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            changed += RamblerEnhancementsSettings.readAutoParallelRetryEnabled(this)
                    != RamblerEnhancementsSettings.DEFAULT_AUTO_PARALLEL_RETRY ? 1 : 0;
            if (RamblerDynamicConfig.FEATURE_ROTATION_GRACE) {
                changed += RamblerEnhancementsSettings.readSurviveScreenRotation(this)
                        != RamblerEnhancementsSettings.DEFAULT_SURVIVE_SCREEN_ROTATION ? 1 : 0;
                changed += RamblerEnhancementsSettings.readRescueDetachedTranscript(this) ? 1 : 0;
            }
        }
        return changed;
    }

    /** Options that only apply while the switch above them is on. */
    private void indentSubOption(View card) {
        card.setPaddingRelative(dp(32), card.getPaddingTop(), dp(16), card.getPaddingBottom());
    }

    private void addHubGroup(LinearLayout parent, int titleRes, LinearLayout group) {
        if (group.getChildCount() == 0) {
            return;
        }
        addSectionHeader(parent, RamblerText.get(this, titleRes));
        addGroupToParent(parent, group);
    }

    private void addSectionNote(LinearLayout parent, int textRes) {
        addSectionNote(parent, RamblerText.get(this, textRes));
    }

    private void addSectionNote(LinearLayout parent, String text) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        TextView note = new TextView(this);
        note.setTag(RamblerSettingsSearch.TAG_NOTE);
        note.setText(text);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        note.setTextColor(pal.secondary);
        LinearLayout.LayoutParams params = matchWrap();
        params.bottomMargin = dp(7);
        params.leftMargin = dp(6);
        params.rightMargin = dp(6);
        parent.addView(note, params);
    }

    /**
     * A folded "Advanced" block. It is closed when a page opens and says how many settings inside
     * were changed, so nothing altered is hidden silently. A search result inside it opens it.
     */
    private void addAdvancedSection(
            String id,
            String summary,
            IntSupplier changedCount,
            LinearLayout body) {
        boolean open = Boolean.TRUE.equals(advancedChoices.get(id));
        body.setTag("advanced_body_" + id);
        body.setVisibility(open ? View.VISIBLE : View.GONE);

        Supplier<String> badge = () -> {
            if (body.getVisibility() == View.VISIBLE) {
                return RamblerText.get(this, R.string.rambler_adv_hide);
            }
            int changed = changedCount.getAsInt();
            return changed > 0
                    ? RamblerText.format(this, R.string.rambler_adv_changed, changed)
                    : RamblerText.get(this, R.string.rambler_adv_show);
        };
        LinearLayout headerGroup = RamblerUiKit.createCardGroup(this, false);
        final RowHandle[] header = new RowHandle[1];
        Runnable toggle = () -> {
            boolean next = body.getVisibility() != View.VISIBLE;
            advancedChoices.put(id, next);
            body.setVisibility(next ? View.VISIBLE : View.GONE);
            header[0].badgeView.setText(badge.get());
        };
        advancedToggles.put(body, toggle);
        header[0] = addGroupRow(
                headerGroup,
                "advanced_" + id,
                RamblerText.get(this, R.string.rambler_adv_title),
                summary,
                badge.get(),
                true,
                toggle);
        addGroupToParent(contentContainer, headerGroup);
        ((LinearLayout.LayoutParams) headerGroup.getLayoutParams()).topMargin = dp(14);
        body.setPadding(0, dp(8), 0, 0);
        contentContainer.addView(body, matchWrap());
    }

    private void addGroupToParent(LinearLayout parent, LinearLayout group) {
        RamblerUiKit.updateGroupCorners(this, group);
        LinearLayout.LayoutParams lp = matchWrap();
        lp.bottomMargin = dp(6);
        parent.addView(group, lp);
    }

    private RowHandle addGroupRow(
            LinearLayout group,
            String rowKey,
            String title,
            String summary,
            String badgeValue,
            boolean clickable,
            Runnable onClick) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setEnabled(clickable || onClick == null);
        card.setClickable(clickable && onClick != null);
        card.setFocusable(clickable && onClick != null);
        card.setAlpha((clickable || onClick == null) ? 1.0f : 0.55f);
        if (onClick != null) {
            card.setOnClickListener(v -> {
                if (card.isEnabled()) {
                    onClick.run();
                }
            });
        }

        LinearLayout topLine = new LinearLayout(this);
        topLine.setOrientation(LinearLayout.HORIZONTAL);
        topLine.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleView.setTypeface(RamblerUiKit.FONT_REGULAR);
        titleView.setTextColor(pal.primary);
        topLine.addView(RamblerUiKit.withNewLabel(titleView, showsAsNew(rowKey), pal),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView valueView = null;
        if (badgeValue != null) {
            valueView = new TextView(this);
            valueView.setText(badgeValue);
            valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            valueView.setTypeface(RamblerUiKit.FONT_REGULAR);
            valueView.setTextColor(pal.secondary);
            LinearLayout.LayoutParams valueParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            valueParams.leftMargin = dp(10);
            topLine.addView(valueView, valueParams);
        }
        card.addView(topLine, matchWrap());

        TextView summaryView = new TextView(this);
        summaryView.setText(summary);
        summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        summaryView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams sumParams = matchWrap();
        sumParams.topMargin = dp(3);
        card.addView(summaryView, sumParams);

        registerRowKey(rowKey, card);
        group.addView(card, matchWrap());
        return new RowHandle(card, titleView, summaryView, valueView);
    }

    private interface BooleanConsumer {
        void accept(boolean value);
    }

    private LinearLayout addGroupToggleRow(
            LinearLayout group,
            String rowKey,
            String title,
            String tagBadge,
            String summary,
            boolean initialChecked,
            BooleanConsumer onToggle) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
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
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleView.setTypeface(RamblerUiKit.FONT_REGULAR);
        titleView.setTextColor(pal.primary);
        titleWrap.addView(RamblerUiKit.withNewLabel(titleView, showsAsNew(rowKey), pal),
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (tagBadge != null && !tagBadge.isEmpty()) {
            TextView tagView = new TextView(this);
            tagView.setText("\u00B7 " + tagBadge);
            tagView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            tagView.setTypeface(RamblerUiKit.FONT_MEDIUM);
            tagView.setTextColor(pal.secondary);
            LinearLayout.LayoutParams tagParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tagParams.leftMargin = dp(6);
            titleWrap.addView(tagView, tagParams);
        }

        topLine.addView(titleWrap, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        RamblerUiKit.PillSwitchView toggle = new RamblerUiKit.PillSwitchView(this);
        if (rowKey != null) {
            toggle.setTag("switch_" + rowKey);
        }
        toggle.setContentDescription(title);
        toggle.setCheckedSilent(initialChecked);
        toggle.setOnCheckedChangeListener((ignored, checked) -> {
            if (onToggle != null) {
                onToggle.accept(checked);
            }
        });
        LinearLayout.LayoutParams switchLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        switchLp.leftMargin = dp(10);
        topLine.addView(toggle, switchLp);
        card.addView(topLine, matchWrap());

        card.setOnClickListener(v -> toggle.toggle());

        TextView summaryView = new TextView(this);
        summaryView.setText(summary);
        summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        summaryView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams sumParams = matchWrap();
        sumParams.topMargin = dp(4);
        card.addView(summaryView, sumParams);

        registerRowKey(rowKey, card);
        group.addView(card, matchWrap());
        return card;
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
        input.setGravity(Gravity.TOP | Gravity.START);
        RamblerUiKit.styleInput(this, input);
        container.addView(input, matchWrap());

        AlertDialog inputDialog = new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(container)
                .setPositiveButton(RamblerText.get(this, R.string.rambler_common_save), (ignored, which) ->
                        onSave.accept(input.getText() == null ? "" : input.getText().toString()))
                .setNegativeButton(RamblerText.get(this, R.string.rambler_common_cancel), null)
                .create();
        RamblerUiKit.showM3Dialog(inputDialog);
    }

    private String describeSpacebarMode(String mode) {
        if (RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD.equals(mode)) {
            return RamblerText.get(this, R.string.rambler_beh_spacebar_desc_hold);
        }
        if (RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE.equals(mode)) {
            return RamblerText.get(this, R.string.rambler_beh_spacebar_desc_toggle);
        }
        return RamblerText.get(this, R.string.rambler_beh_spacebar_desc_hybrid);
    }

    private boolean turnOnAiService() {
        boolean saved = RamblerWritingToolsByokClient.writeEnabled(this, true);
        if (!saved) {
            showToast(RamblerText.get(this, R.string.rambler_wt_byok_toggle_err));
        }
        refreshUiPreservingScroll();
        return saved;
    }

    /**
     * The first key was just added. Quick actions only run on a tap, so they come on with it.
     * Translation and custom prompts change text by themselves, so those are only offered.
     *
     * @param feature what the user was turning on when we asked for the key, or null
     */
    void onAiServiceAdded(RamblerWritingToolsByokClient.Config config, Runnable feature) {
        boolean quickBefore = RamblerEnhancementsSettings.readPostActionChipsEnabled(this);
        if (feature != null) {
            feature.run();
        }
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                && !RamblerEnhancementsSettings.hasChosenPostActionChips(this)) {
            writeQuickActions(true);
        }
        boolean quickAdded = !quickBefore
                && RamblerEnhancementsSettings.readPostActionChipsEnabled(this);
        if (feature != null || !RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            boolean onToolbar = RamblerToolbarAccessPoint.readQuickActionsSpot(this)
                    == RamblerToolbarAccessPoint.QuickActionsSpot.ON_TOOLBAR;
            showToast(quickAdded
                    ? RamblerText.format(
                            this,
                            onToolbar
                                    ? R.string.rambler_ai_toast_ready_toolbar
                                    : R.string.rambler_ai_toast_ready_quick,
                            config.serviceName())
                    : RamblerText.format(
                            this,
                            R.string.rambler_wt_byok_toast_enabled,
                            config.providerLabel(this),
                            config.model));
            return;
        }
        showAiServiceReady(config, quickAdded);
    }

    private void writeQuickActions(boolean enabled) {
        RamblerEnhancementsSettings.writePostActionChipsEnabled(this, enabled);
        RamblerToolbarAccessPoint.refreshRegisteredControllers(this);
    }

    private boolean addQuickActionsToToolbar() {
        boolean added = RamblerToolbarAccessPoint.addQuickActionsToToolbar(this);
        showToast(RamblerText.get(this, added
                ? R.string.rambler_pd_chips_toast_on_toolbar
                : R.string.rambler_pd_chips_toast_add_failed));
        return added;
    }

    /** The "ready" text with a small picture of the button, so people know what to look for. */
    private CharSequence quickActionsOnToolbarMessage(RamblerWaveformDialogs.Palette pal) {
        String text = RamblerText.format(
                this, R.string.rambler_ai_ready_message_toolbar, ICON_PLACEHOLDER);
        int at = text.indexOf(ICON_PLACEHOLDER);
        Icon icon = RamblerToolbarAccessPoint.createQuickActionsToolbarIcon(this);
        Drawable picture = icon == null ? null : icon.loadDrawable(this);
        if (at < 0 || picture == null) {
            return text.replace(ICON_PLACEHOLDER, "").trim();
        }
        picture.setTint(pal.accent);
        picture.setBounds(0, 0, dp(20), dp(20));
        SpannableString message = new SpannableString(text);
        message.setSpan(
                new ImageSpan(picture, ImageSpan.ALIGN_BOTTOM),
                at,
                at + ICON_PLACEHOLDER.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return message;
    }

    private void showAiServiceReady(
            RamblerWritingToolsByokClient.Config config, boolean quickAdded) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        RamblerToolbarAccessPoint.QuickActionsSpot spot = quickAdded
                ? RamblerToolbarAccessPoint.readQuickActionsSpot(this)
                : RamblerToolbarAccessPoint.QuickActionsSpot.UNKNOWN;
        LinearLayout options = new LinearLayout(this);
        options.setOrientation(LinearLayout.VERTICAL);
        options.setPadding(dp(24), dp(12), dp(24), dp(4));
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(RamblerText.format(
                        this, R.string.rambler_ai_ready_title, config.serviceName()))
                .setMessage(spot == RamblerToolbarAccessPoint.QuickActionsSpot.ON_TOOLBAR
                        ? quickActionsOnToolbarMessage(pal)
                        : RamblerText.get(
                                this,
                                quickAdded
                                        ? R.string.rambler_ai_ready_message_quick
                                        : R.string.rambler_ai_ready_message))
                .setView(options)
                .setPositiveButton(RamblerText.get(this, R.string.rambler_common_done), null)
                .create();
        if (spot == RamblerToolbarAccessPoint.QuickActionsSpot.IN_MENU) {
            // They arranged the toolbar themselves, so it only changes if they want it to.
            TextView[] add = new TextView[1];
            add[0] = RamblerUiKit.createPillButton(
                    this, RamblerText.get(this, R.string.rambler_ai_ready_add_toolbar), true, pal,
                    () -> {
                        if (addQuickActionsToToolbar()) {
                            add[0].setVisibility(View.GONE);
                        }
                    });
            add[0].setTag("ai_ready_add_toolbar");
            LinearLayout.LayoutParams addParams = matchWrap();
            addParams.bottomMargin = dp(8);
            options.addView(add[0], addParams);
        }
        int[] labels = {
            R.string.rambler_pd_translate_enable_title, R.string.rambler_ai_ready_custom};
        String[] rows = {"voice_translate", "custom_post_prompts"};
        for (int i = 0; i < rows.length; i++) {
            String row = rows[i];
            TextView option = RamblerUiKit.createPillButton(
                    this, RamblerText.get(this, labels[i]), false, pal, () -> {
                        dialog.dismiss();
                        openSection(SECTION_POST_AI, row, null);
                    });
            option.setTag("ai_ready_" + row);
            LinearLayout.LayoutParams params = matchWrap();
            params.bottomMargin = dp(8);
            options.addView(option, params);
        }
        RamblerUiKit.showM3Dialog(dialog);
    }

    /** A feature that needs the missing or paused service would look on but do nothing. */
    private void turnOnWithAiService(
            RamblerWritingToolsByokClient.Config config, Runnable turnOnFeature) {
        if (!config.hasCredentials()) {
            RamblerWritingToolsDialogs.showByokConfigDialog(
                    this, this::refreshUiPreservingScroll, true, turnOnFeature);
            return;
        }
        AlertDialog askDialog = new AlertDialog.Builder(this)
                .setTitle(RamblerText.get(this, R.string.rambler_ai_ask_title))
                .setMessage(RamblerText.format(
                        this, R.string.rambler_ai_ask_message, config.serviceName()))
                .setPositiveButton(
                        RamblerText.get(this, R.string.rambler_ai_turn_on),
                        (ignored, which) -> {
                            if (turnOnAiService()) {
                                turnOnFeature.run();
                                refreshUiPreservingScroll();
                            }
                        })
                .setNegativeButton(RamblerText.get(this, R.string.rambler_common_cancel), null)
                .create();
        RamblerUiKit.showM3Dialog(askDialog);
    }

    private void showConfirmDialog(String title, String message, Runnable onConfirm) {
        AlertDialog confirmDialog = new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(
                        RamblerText.get(this, R.string.rambler_common_confirm),
                        (ignored, which) -> onConfirm.run())
                .setNegativeButton(RamblerText.get(this, R.string.rambler_common_cancel), null)
                .create();
        RamblerUiKit.showM3Dialog(confirmDialog);
    }

    private String formatDictionaryStatus(List<String> words) {
        if (words == null) {
            return RamblerText.get(this, R.string.rambler_dict_status_not_ready);
        }
        if (words.isEmpty()) {
            return RamblerText.get(this, R.string.rambler_dict_status_empty);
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
            preview.append(" ").append(RamblerText.format(
                    this, R.string.rambler_dict_status_more, words.size() - shown));
        }
        return RamblerText.quantity(
                this,
                R.plurals.rambler_dict_status_preview,
                words.size(),
                words.size(),
                preview.toString());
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

    private String readTextFromUri(Uri uri) {
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) {
                return "";
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Failed to read imported file", err);
            return "";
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
            RamblerLog.w(TAG, "Failed to export file", err);
            return false;
        }
    }

    private void runAsync(Runnable task) {
        Thread worker = new Thread(task, "rambler-enhancements-ui-io");
        worker.setDaemon(true);
        worker.start();
    }

    private void toastOnMain(String message) {
        mainHandler.post(() -> showToast(message));
    }

    private void openExternalUrl(String url) {
        if (!RamblerPreferenceLauncher.openExternalUrl(this, url)) {
            showToast(RamblerText.get(this, R.string.rambler_act_toast_unable_open_link));
        }
    }

    private void showToast(String message) {
        try {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
            // Safe no-op in headless tests.
        }
    }

    private String[] resolveTextArray(int[] resIds) {
        String[] result = new String[resIds.length];
        for (int i = 0; i < resIds.length; i++) {
            result[i] = RamblerText.get(this, resIds[i]);
        }
        return result;
    }

    private String displayListening(String value) {
        for (int i = 0; i < LISTENING_VALUES.length; i++) {
            if (LISTENING_VALUES[i].equals(value)) {
                return RamblerText.get(this, LISTENING_LABEL_RES[i]);
            }
        }
        return RamblerText.get(this, LISTENING_LABEL_RES[0]);
    }

    private String displayProcessing(String value) {
        for (int i = 0; i < PROCESSING_VALUES.length; i++) {
            if (PROCESSING_VALUES[i].equals(value)) {
                return RamblerText.get(this, PROCESSING_LABEL_RES[i]);
            }
        }
        return RamblerText.get(this, PROCESSING_LABEL_RES[0]);
    }

    private String displayColor(String value, boolean isProcessingSlot) {
        int[] labelRes = isProcessingSlot ? PROCESSING_COLOR_LABEL_RES : LISTENING_COLOR_LABEL_RES;
        if (RamblerWaveformSettings.isHexDefault(value)) {
            return RamblerText.get(this, labelRes[0]);
        }
        if (RamblerWaveformSettings.isThemeAuto(value)) {
            return RamblerText.get(this, labelRes[1]);
        }
        for (int i = 2; i < COLOR_VALUES.length - 1; i++) {
            if (COLOR_VALUES[i].equals(value)) {
                return RamblerText.get(this, labelRes[i]);
            }
        }
        return value;
    }

    private String displayTuning(RamblerWaveformSettings.SettingsSnapshot snapshot) {
        if (snapshot == null || snapshot.isDefaultTuning()) {
            return RamblerText.get(this, R.string.rambler_common_default);
        }
        if (snapshot.isIosHaloGlow()
                && Math.abs(snapshot.getDotSpacingDp()
                        - RamblerWaveformSettings.DEFAULT_DOT_SPACING_DP) < 0.02f
                && Math.abs(snapshot.getGlowIntensity()
                        - RamblerWaveformSettings.DEFAULT_GLOW_INTENSITY) < 0.02f
                && Math.abs(snapshot.getVoiceResponse()
                        - RamblerWaveformSettings.DEFAULT_VOICE_RESPONSE) < 0.02f) {
            return RamblerText.get(this, R.string.rambler_wf_badge_ios_halo);
        }
        return RamblerText.get(this, R.string.rambler_wf_color_custom);
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return RamblerWaveformDialogs.dp(this, value);
    }
}
