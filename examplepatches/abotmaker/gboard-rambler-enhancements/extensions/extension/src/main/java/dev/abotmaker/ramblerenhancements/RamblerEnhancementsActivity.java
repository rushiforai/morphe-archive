package dev.abotmaker.ramblerenhancements;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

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
    private static final int REQ_IMPORT_WORDS = 4101;
    private static final int REQ_EXPORT_WORDS = 4102;
    private static final int REQ_CONTACTS_PERMISSION = 4103;
    private static final int REQ_EXPORT_BACKUP = 4104;
    private static final int REQ_IMPORT_BACKUP = 4105;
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
    static final String X_PROFILE_URL = "https://x.com/akhileshutup";
    static final String HUB_SUBTITLE = "abotmaker patches";
    public static final String EXTRA_SECTION = "section";
    public static final String EXTRA_HIGHLIGHT_KEY = "highlight_key";
    public static final String EXTRA_FALLBACK_HIGHLIGHT_KEY = "fallback_highlight_key";
    public static final String SECTION_WAVEFORM = "waveform";
    public static final String SECTION_CUSTOM_INSTRUCTIONS = "custom_instructions";
    public static final String SECTION_BEHAVIOR = "behavior";
    public static final String SECTION_PRODUCTIVITY = "productivity";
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
    private String pendingExportPayload;
    private String activeSection;
    private String pendingHighlightKey;
    private String pendingFallbackHighlightKey;
    private boolean firstResume = true;

    private String hubSearchQuery = "";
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

        void setEnabledState(boolean enabled, RamblerWaveformDialogs.Palette pal) {
            card.setEnabled(enabled);
            card.setClickable(enabled);
            card.setFocusable(enabled);
            card.setAlpha(enabled ? 1.0f : 0.55f);
            if (badgeView != null) {
                badgeView.setTextColor(enabled ? pal.accent : pal.secondary);
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        RamblerFlagRuntime.seedAndRefreshIfNeeded(this);
        RamblerWaveformRuntime.seedApplicationContext(this);
        Intent launchIntent = getIntent();
        activeSection = normalizeSection(
                launchIntent == null ? null : launchIntent.getStringExtra(EXTRA_SECTION));
        if (launchIntent != null) {
            pendingHighlightKey = launchIntent.getStringExtra(EXTRA_HIGHLIGHT_KEY);
            pendingFallbackHighlightKey = launchIntent.getStringExtra(EXTRA_FALLBACK_HIGHLIGHT_KEY);
        }
        String pageTitle = titleForSection(this, activeSection);
        setTitle(pageTitle);

        RamblerUiKit.TopBarScaffold scaffold = RamblerUiKit.createEdgeToEdgeScaffold(
                this, pageTitle, activeSection == null ? HUB_SUBTITLE : null, this::finish);
        topBarTitleView = scaffold.titleView;
        scrollView = scaffold.scrollView;
        contentContainer = scaffold.contentContainer;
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
                || SECTION_DICTIONARY.equals(activeSection)) {
            refreshUiPreservingScroll();
        }
    }

    @Override
    protected void onDestroy() {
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
        }
    }

    static String normalizeSection(String section) {
        if (section == null || section.isEmpty()) {
            return null;
        }
        if (SECTION_CONTACTS.equals(section)) {
            return SECTION_DICTIONARY;
        }
        if (SECTION_WAVEFORM.equals(section)
                || SECTION_CUSTOM_INSTRUCTIONS.equals(section)
                || SECTION_WRITING_TOOLS.equals(section)
                || SECTION_BEHAVIOR.equals(section)
                || SECTION_PRODUCTIVITY.equals(section)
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
        contentContainer.setLayoutTransition(null);
        contentContainer.removeAllViews();

        if (activeSection == null) {
            buildHubScreen();
        } else if (SECTION_WAVEFORM.equals(activeSection) && RamblerDynamicConfig.FEATURE_WAVEFORM) {
            buildWaveformSection();
        } else if (SECTION_CUSTOM_INSTRUCTIONS.equals(activeSection)
                && RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS) {
            buildCustomInstructionsSection();
        } else if (SECTION_WRITING_TOOLS.equals(activeSection)
                && RamblerDynamicConfig.FEATURE_WRITING_TOOLS) {
            buildWritingToolsSection();
        } else if (SECTION_BEHAVIOR.equals(activeSection)
                && (RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                || RamblerDynamicConfig.FEATURE_APP_CONTEXT
                || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS)) {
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
        } else if (SECTION_BACKUP.equals(activeSection)) {
            buildBackupSection();
        } else {
            buildHubScreen();
        }

        scrollToAndHighlightPendingKey();
    }

    private void registerRowKey(String key, View view) {
        if (key != null && !key.isEmpty() && view != null) {
            rowViewsByKey.put(key, view);
        }
    }

    View findRegisteredRowForTesting(String key) {
        return rowViewsByKey.get(key);
    }

    LinearLayout getContentContainerForTesting() {
        return contentContainer;
    }

    private void scrollToAndHighlightPendingKey() {
        if (pendingHighlightKey == null || pendingHighlightKey.isEmpty()) {
            return;
        }
        final String key = pendingHighlightKey;
        final String fallbackKey = pendingFallbackHighlightKey;
        pendingHighlightKey = null;
        pendingFallbackHighlightKey = null;

        View candidate = rowViewsByKey.get(key);
        if (candidate == null || candidate.getVisibility() != View.VISIBLE) {
            if (fallbackKey != null) {
                candidate = rowViewsByKey.get(fallbackKey);
            }
        }
        if (candidate == null || candidate.getVisibility() != View.VISIBLE) {
            return;
        }
        final View target = candidate;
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

    private void buildHubScreen() {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        String onCaps = RamblerText.get(this, R.string.rambler_hub_state_on_caps);
        String offCaps = RamblerText.get(this, R.string.rambler_hub_state_off_caps);

        // 1. Hub Settings Search Bar (filters all settings across subpages in place)
        LinearLayout searchBar = new LinearLayout(this);
        searchBar.setOrientation(LinearLayout.HORIZONTAL);
        searchBar.setGravity(Gravity.CENTER_VERTICAL);
        searchBar.setPadding(dp(14), dp(4), dp(8), dp(4));
        searchBar.setMinimumHeight(dp(48));
        searchBar.setBackground(RamblerUiKit.roundedBackground(this, 24, pal.surface, pal.stroke, 1));

        RamblerUiKit.VectorIconView searchIcon =
                new RamblerUiKit.VectorIconView(this, RamblerUiKit.IconType.SEARCH, pal.secondary);
        LinearLayout.LayoutParams sIconLp = new LinearLayout.LayoutParams(dp(18), dp(18));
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
        searchBarLp.bottomMargin = dp(12);
        contentContainer.addView(searchBar, searchBarLp);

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

        // Stats card
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            LinearLayout statsCard = RamblerStatsCardView.buildCard(
                    this, true, () -> openSection(SECTION_HISTORY), this::refreshUiPreservingScroll);
            LinearLayout.LayoutParams statsParams = matchWrap();
            statsParams.bottomMargin = dp(10);
            hubBodyContainer.addView(statsCard, statsParams);
        }

        // Collapsible "Try Rambler here" Dictation Sandbox
        LinearLayout sandboxCard = buildTrySandboxCard(pal);
        LinearLayout.LayoutParams sandboxLp = matchWrap();
        sandboxLp.bottomMargin = dp(6);
        hubBodyContainer.addView(sandboxCard, sandboxLp);

        // Dedicated Group 0: AI Rewrite enhancements (Writing Tools V2 + BYOK)
        if (RamblerDynamicConfig.FEATURE_WRITING_TOOLS) {
            addSectionHeader(hubBodyContainer, RamblerText.get(this, R.string.rambler_section_writing_tools));
            LinearLayout aiRewriteGroup = RamblerUiKit.createCardGroup(this, false);

            List<RamblerWritingToolsPrompts.SavedPrompt> wtPrompts =
                    RamblerWritingToolsPrompts.readPrompts(this);
            boolean fixOn = RamblerEnhancementsSettings.readWritingToolsPromptFixEnabled(this);
            boolean barOn =
                    RamblerEnhancementsSettings.readWritingToolsSavedPromptsBarEnabled(this);
            String wtBadge = wtPrompts.isEmpty()
                    ? RamblerText.get(
                            this,
                            fixOn ? R.string.rambler_hub_wt_badge_v10 : R.string.rambler_common_off)
                    : RamblerText.quantity(this, R.plurals.rambler_count_saved, wtPrompts.size());
            String wtSummary = wtPrompts.isEmpty()
                    ? RamblerText.format(
                            this,
                            R.string.rambler_hub_wt_summary_empty,
                            fixOn ? onCaps : offCaps,
                            barOn ? onCaps : offCaps)
                    : RamblerText.format(
                            this,
                            R.string.rambler_hub_wt_summary_count,
                            fixOn ? onCaps : offCaps,
                            barOn ? onCaps : offCaps,
                            RamblerText.quantity(this, R.plurals.rambler_count_prompt, wtPrompts.size()));
            addHubCategoryRow(
                    aiRewriteGroup,
                    RamblerUiKit.IconType.AI_REWRITE,
                    RamblerText.get(this, R.string.rambler_hub_wt_row_title),
                    wtSummary,
                    wtBadge,
                    () -> openSection(SECTION_WRITING_TOOLS));

            RamblerWritingToolsByokClient.Config byokCfg =
                    RamblerWritingToolsByokClient.readConfig(this);
            String byokHubBadge = byokCfg.isReady()
                    ? byokCfg.providerLabel()
                    : RamblerText.get(
                            this,
                            byokCfg.hasCredentials()
                                    ? R.string.rambler_stats_badge_paused
                                    : R.string.rambler_hub_byok_badge_setup);
            String byokHubSummary;
            if (byokCfg.hasCredentials()) {
                List<String> byokParts = new ArrayList<String>();
                byokParts.add(RamblerText.format(
                        this,
                        R.string.rambler_hub_byok_summary_configured,
                        byokCfg.providerLabel(),
                        byokCfg.model,
                        byokCfg.maskedKey(this)));
                if (byokCfg.fallbackToGboard) {
                    byokParts.add(RamblerText.get(this, R.string.rambler_hub_byok_part_fallback));
                }
                if (!byokCfg.enabled) {
                    byokParts.add(RamblerText.get(this, R.string.rambler_stats_badge_paused));
                }
                byokHubSummary = joinMiddleDot(byokParts);
            } else {
                byokHubSummary = RamblerText.get(this, R.string.rambler_hub_byok_summary_empty);
            }
            addHubCategoryRow(
                    aiRewriteGroup,
                    RamblerUiKit.IconType.LLM_API,
                    RamblerText.get(this, R.string.rambler_hub_byok_title),
                    byokHubSummary,
                    byokHubBadge,
                    () -> RamblerWritingToolsDialogs.showByokConfigDialog(
                            this, this::refreshUiPreservingScroll));

            addGroupToParent(hubBodyContainer, aiRewriteGroup);
        }

        // Group 1: Voice dictation & appearance
        if (RamblerDynamicConfig.FEATURE_WAVEFORM
                || RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS) {
            addSectionHeader(hubBodyContainer, RamblerText.get(this, R.string.rambler_hub_group_voice));
            LinearLayout group1 = RamblerUiKit.createCardGroup(this, false);
            if (RamblerDynamicConfig.FEATURE_WAVEFORM) {
                SharedPreferences prefs = RamblerWaveformSettings.preferencesOrNull(this);
                RamblerWaveformSettings.SettingsSnapshot snap =
                        RamblerWaveformSettings.snapshotFromPreferences(prefs);
                boolean hexOn = !snap.isStock();
                String badge = displayListening(snap.getListeningStyle());
                String summary = hexOn
                        ? RamblerText.format(
                                this,
                                R.string.rambler_hub_wf_summary_hex,
                                displayColor(snap.getListeningColorValue(), false),
                                displayProcessing(snap.getProcessingStyle()),
                                displayColor(snap.getProcessingColorValue(), true))
                        : RamblerText.get(this, R.string.rambler_hub_wf_summary_stock);
                addHubCategoryRow(
                        group1,
                        RamblerUiKit.IconType.WAVEFORM,
                        RamblerText.get(this, R.string.rambler_section_waveform),
                        summary,
                        badge,
                        () -> openSection(SECTION_WAVEFORM));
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
                        ? RamblerText.quantity(this, R.plurals.rambler_count_rule, totalRules)
                        : RamblerText.get(
                                this,
                                defInstr.isEmpty()
                                        ? R.string.rambler_hub_badge_empty
                                        : R.string.rambler_common_default);
                List<String> instrParts = new ArrayList<String>();
                instrParts.add(RamblerText.get(
                        this,
                        defInstr.isEmpty()
                                ? R.string.rambler_hub_instr_default_empty
                                : R.string.rambler_hub_instr_default_set));
                instrParts.add(RamblerText.quantity(this, R.plurals.rambler_count_app_rule, rules.size()));
                if (!localeRules.isEmpty()) {
                    instrParts.add(RamblerText.quantity(
                            this, R.plurals.rambler_count_language, localeRules.size()));
                }
                if (!disabled.isEmpty()) {
                    instrParts.add(RamblerText.format(
                            this, R.string.rambler_hub_instr_disabled_part, disabled.size()));
                }
                addHubCategoryRow(
                        group1,
                        RamblerUiKit.IconType.INSTRUCTIONS,
                        RamblerText.get(this, R.string.rambler_section_custom_instructions),
                        joinMiddleDot(instrParts),
                        badge,
                        () -> openSection(SECTION_CUSTOM_INSTRUCTIONS));
            }
            addGroupToParent(hubBodyContainer, group1);
        }

        // Group 2: Behavior & power tools
        if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                || RamblerDynamicConfig.FEATURE_APP_CONTEXT
                || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                || RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                || RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
            addSectionHeader(hubBodyContainer, RamblerText.get(this, R.string.rambler_hub_group_behavior));
            LinearLayout group2 = RamblerUiKit.createCardGroup(this, false);

            if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                    || RamblerDynamicConfig.FEATURE_APP_CONTEXT
                    || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
                List<String> parts = new ArrayList<String>();
                if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
                    parts.add(RamblerText.format(
                            this,
                            R.string.rambler_hub_beh_part_append,
                            RamblerEnhancementsSettings.readAppendOnly(this) ? onCaps : offCaps));
                    parts.add(RamblerText.format(
                            this,
                            R.string.rambler_hub_beh_part_cursor,
                            RamblerEnhancementsSettings.readCursorEditingEnabled(this) ? onCaps : offCaps));
                }
                if (RamblerDynamicConfig.FEATURE_APP_CONTEXT) {
                    parts.add(RamblerText.format(
                            this,
                            R.string.rambler_hub_beh_part_context,
                            RamblerEnhancementsSettings.readAppContextEnabled(this) ? onCaps : offCaps));
                }
                if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
                    parts.add(RamblerText.format(
                            this,
                            R.string.rambler_hub_beh_part_strip,
                            RamblerEnhancementsSettings.readStripTrailingPeriod(this) ? onCaps : offCaps));
                    if (RamblerEnhancementsSettings.readDictationSoundsEnabled(this)) {
                        parts.add(RamblerText.format(
                                this,
                                R.string.rambler_hub_beh_part_sounds,
                                RamblerDictationSounds.displayStyleName(
                                        this, RamblerEnhancementsSettings.readDictationSoundsStyle(this))));
                    }
                    parts.add(RamblerText.format(
                            this,
                            R.string.rambler_hub_beh_part_retry,
                            RamblerEnhancementsSettings.readAutoParallelRetryEnabled(this) ? onCaps : offCaps));
                }
                int maxSec = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                        ? RamblerEnhancementsSettings.readMaxSessionSeconds(this)
                        : 0;
                String badge = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                        ? RamblerTextPipeline.formatDurationBadge(this, maxSec)
                        : RamblerText.get(this, R.string.rambler_hub_beh_badge_configure);
                addHubCategoryRow(
                        group2,
                        RamblerUiKit.IconType.BEHAVIOR,
                        RamblerText.get(this, R.string.rambler_section_behavior),
                        joinMiddleDot(parts),
                        badge,
                        () -> openSection(SECTION_BEHAVIOR));
            }

            if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
                boolean sendOn = RamblerEnhancementsSettings.readVoiceSendEnabled(this);
                boolean searchOn = RamblerEnhancementsSettings.readVoiceSearchEnabled(this);
                boolean autoSearchOn = RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(this);
                int autoSearchAppCount = RamblerEnhancementsSettings.readAutoSearchApps(this).size();
                boolean autoSearchActive = autoSearchOn && autoSearchAppCount > 0;
                boolean autoLearnOn = RamblerEnhancementsSettings.readAutoLearnFixesEnabled(this);
                int learnedActiveCount = RamblerLearnedFixes.readActiveFixes(this).size();
                int snippetCount = RamblerTextPipeline.readSnippets(this).size();
                int replaceCount = RamblerTextPipeline.readReplaceRules(this).size();
                String badge;
                if (autoSearchActive && sendOn) {
                    badge = RamblerText.get(this, R.string.rambler_hub_prod_badge_auto_search_send);
                } else if (autoSearchActive) {
                    badge = RamblerText.format(
                            this, R.string.rambler_hub_prod_badge_auto_search_count, autoSearchAppCount);
                } else if (sendOn && searchOn) {
                    badge = RamblerText.get(this, R.string.rambler_hub_prod_badge_send_search);
                } else if (sendOn) {
                    badge = RamblerText.get(this, R.string.rambler_hub_prod_badge_send_on);
                } else if (searchOn) {
                    badge = RamblerText.get(this, R.string.rambler_hub_prod_badge_search_on);
                } else if (autoLearnOn && learnedActiveCount > 0) {
                    badge = RamblerText.format(
                            this, R.string.rambler_hub_prod_badge_learned, learnedActiveCount);
                } else if (snippetCount + replaceCount > 0) {
                    int total = snippetCount + replaceCount;
                    badge = RamblerText.quantity(this, R.plurals.rambler_count_rule, total);
                } else if (autoLearnOn) {
                    badge = RamblerText.get(this, R.string.rambler_hub_prod_badge_autolearn_on);
                } else {
                    badge = RamblerText.get(this, R.string.rambler_common_off);
                }
                String autoSearchPart = autoSearchOn
                        ? RamblerText.format(
                                this,
                                R.string.rambler_hub_prod_part_autosearch_apps,
                                RamblerText.quantity(
                                        this, R.plurals.rambler_apps_count_list, autoSearchAppCount))
                        : RamblerText.get(this, R.string.rambler_hub_prod_part_autosearch_off);
                String autoLearnPart = autoLearnOn
                        ? (learnedActiveCount > 0
                                ? RamblerText.format(
                                        this,
                                        R.string.rambler_hub_prod_part_autolearn_count,
                                        learnedActiveCount)
                                : RamblerText.get(this, R.string.rambler_hub_prod_part_autolearn_on))
                        : RamblerText.get(this, R.string.rambler_hub_prod_part_autolearn_off);
                List<String> prodParts = new ArrayList<String>();
                prodParts.add(autoSearchPart);
                prodParts.add(autoLearnPart);
                prodParts.add(RamblerText.quantity(this, R.plurals.rambler_count_snippet, snippetCount));
                prodParts.add(RamblerText.format(this, R.string.rambler_hub_prod_part_replace, replaceCount));
                addHubCategoryRow(
                        group2,
                        RamblerUiKit.IconType.PRODUCTIVITY,
                        RamblerText.get(this, R.string.rambler_section_productivity),
                        joinMiddleDot(prodParts),
                        badge,
                        () -> openSection(SECTION_PRODUCTIVITY));
            }

            if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                    || RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
                List<String> parts = new ArrayList<String>();
                String badge = RamblerText.get(this, R.string.rambler_common_manage);
                if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) {
                    boolean useDict = RamblerEnhancementsSettings.readUseDictionaryWords(this);
                    List<String> words = RamblerMuseStatsBridge.readWords(this);
                    parts.add(RamblerText.format(
                            this, R.string.rambler_hub_dict_part_state, useDict ? onCaps : offCaps));
                    if (words == null) {
                        parts.add(RamblerText.get(this, R.string.rambler_hub_dict_part_pending));
                    } else {
                        String wc = RamblerText.quantity(this, R.plurals.rambler_count_word, words.size());
                        parts.add(wc);
                        badge = wc;
                    }
                }
                if (RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
                    int seeded = RamblerContactsRuntime.readSeededCount(this);
                    parts.add(RamblerText.format(
                            this, R.string.rambler_hub_dict_part_contacts_synced, seeded));
                    if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) {
                        badge = RamblerText.format(
                                this, R.string.rambler_hub_dict_badge_synced, seeded);
                    }
                }
                addHubCategoryRow(
                        group2,
                        RamblerUiKit.IconType.DICTIONARY,
                        RamblerText.get(this, R.string.rambler_section_dictionary),
                        joinMiddleDot(parts),
                        badge,
                        () -> openSection(SECTION_DICTIONARY));
            }
            addGroupToParent(hubBodyContainer, group2);
        }

        // Group 3: Data & backup (plus UI language selector)
        addSectionHeader(hubBodyContainer, RamblerText.get(this, R.string.rambler_hub_group_data));
        LinearLayout group3 = RamblerUiKit.createCardGroup(this, false);
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            boolean histOn = RamblerEnhancementsSettings.readHistoryEnabled(this);
            int count = RamblerTextPipeline.readHistory(this).size();
            String summary = RamblerText.format(
                    this,
                    R.string.rambler_hub_hist_summary,
                    RamblerText.get(
                            this,
                            histOn ? R.string.rambler_hub_hist_on : R.string.rambler_hub_hist_off),
                    RamblerTextPipeline.MAX_HISTORY_ENTRIES);
            addHubCategoryRow(
                    group3,
                    RamblerUiKit.IconType.HISTORY,
                    RamblerText.get(this, R.string.rambler_section_history),
                    summary,
                    RamblerText.quantity(this, R.plurals.rambler_count_saved, count),
                    () -> openSection(SECTION_HISTORY));
        }
        addHubCategoryRow(
                group3,
                RamblerUiKit.IconType.BACKUP,
                RamblerText.get(this, R.string.rambler_hub_backup_title),
                RamblerText.get(this, R.string.rambler_hub_backup_summary),
                RamblerText.get(this, R.string.rambler_hub_backup_badge),
                () -> openSection(SECTION_BACKUP));

        String currentUiLang = RamblerEnhancementsSettings.readUiLanguage(this);
        String uiLangBadge = RamblerEnhancementsSettings.UI_LANGUAGE_SYSTEM.equalsIgnoreCase(currentUiLang)
                ? RamblerText.get(this, R.string.rambler_ui_language_badge_auto)
                : currentUiLang;
        LinearLayout uiLangRow = addHubCategoryRow(
                group3,
                RamblerUiKit.IconType.LANGUAGE,
                RamblerText.get(this, R.string.rambler_ui_language_title),
                RamblerText.displayNameForLanguageTag(this, currentUiLang),
                uiLangBadge,
                this::showUiLanguageDialog);
        uiLangRow.setTag("hub_ui_language_row");
        registerRowKey(RamblerSettingsCatalog.KEY_UI_LANGUAGE, uiLangRow);
        addGroupToParent(hubBodyContainer, group3);

        // Group 4: Community & support (GitHub Issues & X follow)
        addSectionHeader(hubBodyContainer, RamblerText.get(this, R.string.rambler_hub_group_community));
        LinearLayout group4 = RamblerUiKit.createCardGroup(this, false);
        LinearLayout githubRow = addHubCategoryRow(
                group4,
                RamblerUiKit.IconType.GITHUB,
                RamblerText.get(this, R.string.rambler_hub_github_title),
                RamblerText.get(this, R.string.rambler_hub_github_summary),
                RamblerText.get(this, R.string.rambler_hub_github_badge),
                () -> openExternalUrl(GITHUB_ISSUES_URL));
        githubRow.setTag("hub_github_issues_row");
        LinearLayout xRow = addHubCategoryRow(
                group4,
                RamblerUiKit.IconType.X_SOCIAL,
                RamblerText.get(this, R.string.rambler_hub_x_title),
                RamblerText.get(this, R.string.rambler_hub_x_summary),
                "@akhileshutup",
                () -> openExternalUrl(X_PROFILE_URL));
        xRow.setTag("hub_x_follow_row");
        addGroupToParent(hubBodyContainer, group4);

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

        // Wire live Hub search filtering
        Runnable applyHubSearch = () -> {
            String q = hubSearchQuery == null ? "" : hubSearchQuery.trim();
            clearSearchBtn.setVisibility(q.isEmpty() ? View.GONE : View.VISIBLE);
            if (q.isEmpty()) {
                searchResultsContainer.setVisibility(View.GONE);
                hubBodyContainer.setVisibility(View.VISIBLE);
                return;
            }
            hubBodyContainer.setVisibility(View.GONE);
            searchResultsContainer.setVisibility(View.VISIBLE);
            searchResultsContainer.removeAllViews();

            List<RamblerSettingsCatalog.SettingSearchItem> matches =
                    RamblerSettingsCatalog.filterSettings(this, q);
            if (matches.isEmpty()) {
                TextView empty = new TextView(this);
                empty.setText(RamblerText.format(this, R.string.rambler_hub_search_empty, q));
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                empty.setTextColor(pal.secondary);
                empty.setPadding(dp(8), dp(20), dp(8), dp(20));
                searchResultsContainer.addView(empty);
                return;
            }

            addSectionHeader(
                    searchResultsContainer,
                    RamblerText.quantity(this, R.plurals.rambler_hub_search_results, matches.size()));
            LinearLayout resGroup = RamblerUiKit.createCardGroup(this, false);
            for (RamblerSettingsCatalog.SettingSearchItem item : matches) {
                addHubCategoryRow(
                        resGroup,
                        item.iconType,
                        item.title,
                        item.summary,
                        item.sectionLabel,
                        () -> {
                            if (item.section == null
                                    && RamblerSettingsCatalog.KEY_TRY_SANDBOX.equals(item.key)) {
                                searchInput.setText("");
                                if (expandAndFocusSandboxAction != null) {
                                    expandAndFocusSandboxAction.run();
                                }
                            } else if (item.section == null
                                    && RamblerSettingsCatalog.KEY_UI_LANGUAGE.equals(item.key)) {
                                searchInput.setText("");
                                showUiLanguageDialog();
                            } else {
                                openSection(item.section, item.key, item.fallbackKey);
                            }
                        });
            }
            addGroupToParent(searchResultsContainer, resGroup);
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
                applyHubSearch.run();
            }
        });
        applyHubSearch.run();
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
        new AlertDialog.Builder(this)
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
                .show();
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
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(40), dp(40));
        iconLp.rightMargin = dp(12);
        headerRow.addView(iconBadge, iconLp);

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = new TextView(this);
        titleView.setText(RamblerText.get(this, R.string.rambler_hub_sandbox_title));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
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
        statePill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        statePill.setTypeface(Typeface.DEFAULT_BOLD);
        statePill.setTextColor(pal.accent);
        statePill.setPadding(dp(10), dp(4), dp(10), dp(4));
        statePill.setBackground(RamblerUiKit.roundedBackground(this, 999, pal.selected, 0, 0));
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
        feedbackView.setTypeface(Typeface.DEFAULT_BOLD);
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
            searchModeChip.setTypeface(sandboxSearchMode ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            searchModeChip.setTextColor(sandboxSearchMode ? pal.accent : pal.primary);
            searchModeChip.setBackground(RamblerUiKit.pillBackground(
                    this,
                    sandboxSearchMode ? pal.selected : pal.surfaceAlt,
                    sandboxSearchMode ? pal.accent : pal.stroke,
                    1,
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
                sandboxInput.requestFocus();
            }
        });

        expandAndFocusSandboxAction = () -> {
            sandboxExpanded = true;
            body.setVisibility(View.VISIBLE);
            statePill.setText(RamblerText.get(this, R.string.rambler_hub_sandbox_pill_hide));
            sandboxInput.requestFocus();
            if (scrollView != null && contentContainer != null) {
                scrollView.post(() -> {
                    int y = computeTopRelativeToContainer(card, contentContainer);
                    scrollView.smoothScrollTo(0, Math.max(0, y - dp(16)));
                });
            }
        };

        return card;
    }

    private LinearLayout addHubCategoryRow(
            LinearLayout group,
            RamblerUiKit.IconType iconType,
            String title,
            String summary,
            String badgeValue,
            Runnable onClick) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(13), dp(12), dp(13));
        card.setClickable(onClick != null);
        card.setFocusable(onClick != null);
        if (onClick != null) {
            card.setOnClickListener(v -> onClick.run());
        }

        FrameLayout iconBadge = RamblerUiKit.createCategoryIconBadge(this, iconType, pal);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(40), dp(40));
        iconLp.rightMargin = dp(12);
        card.addView(iconBadge, iconLp);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);

        LinearLayout titleLine = new LinearLayout(this);
        titleLine.setOrientation(LinearLayout.HORIZONTAL);
        titleLine.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(pal.primary);
        titleLine.addView(titleView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        if (badgeValue != null && !badgeValue.isEmpty()) {
            TextView badge = new TextView(this);
            badge.setText(badgeValue);
            badge.setSingleLine(true);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setTextColor(pal.accent);
            badge.setPadding(dp(8), dp(2), dp(8), dp(2));
            badge.setBackground(RamblerUiKit.roundedBackground(this, 999, pal.selected, 0, 0));
            LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            badgeLp.leftMargin = dp(8);
            titleLine.addView(badge, badgeLp);
        }
        textCol.addView(titleLine, matchWrap());

        TextView summaryView = new TextView(this);
        summaryView.setText(summary);
        summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        summaryView.setTextColor(pal.secondary);
        summaryView.setMaxLines(2);
        summaryView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams sumLp = matchWrap();
        sumLp.topMargin = dp(3);
        textCol.addView(summaryView, sumLp);

        card.addView(textCol, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        RamblerUiKit.VectorIconView chevron =
                new RamblerUiKit.VectorIconView(this, RamblerUiKit.IconType.CHEVRON, pal.secondary);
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

        RowHandle tuningRow = addGroupRow(
                customGroup,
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

    private void buildWritingToolsSection() {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        boolean promptFixOn = RamblerEnhancementsSettings.readWritingToolsPromptFixEnabled(this);
        boolean chipsBarOn = RamblerEnhancementsSettings.readWritingToolsSavedPromptsBarEnabled(this);
        List<RamblerWritingToolsPrompts.SavedPrompt> savedPrompts =
                RamblerWritingToolsPrompts.readPrompts(this);
        Set<String> hiddenBuiltIns =
                RamblerWritingToolsPrompts.readHiddenBuiltInStyles(this);
        String placement = RamblerWritingToolsPrompts.readMainPanelPlacement(this);

        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_wt_sec_header));
        LinearLayout wtGroup = RamblerUiKit.createCardGroup(this, false);
        addGroupToggleRow(
                wtGroup,
                "writing_tools_prompt_fix",
                RamblerText.get(this, R.string.rambler_wt_row_fix_title),
                null,
                RamblerText.get(this, R.string.rambler_wt_row_fix_summary),
                promptFixOn,
                checked -> {
                    if (!RamblerEnhancementsSettings.writeWritingToolsPromptFixEnabled(this, checked)) {
                        showToast(RamblerText.get(this, R.string.rambler_wt_toast_fix_err));
                        refreshUiPreservingScroll();
                    }
                });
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
                        refreshUiPreservingScroll();
                    }
                });
        addGroupRow(
                wtGroup,
                "writing_tools_main_placement",
                RamblerText.get(this, R.string.rambler_wt_row_placement_title),
                RamblerText.get(this, R.string.rambler_wt_row_placement_summary),
                RamblerWritingToolsPrompts.placementLabel(this, placement),
                true,
                () -> showWritingToolsPlacementDialog(placement));
        addGroupToParent(contentContainer, wtGroup);

        RamblerWritingToolsByokClient.Config byokConfig =
                RamblerWritingToolsByokClient.readConfig(this);
        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_hub_byok_title));
        LinearLayout byokGroup = RamblerUiKit.createCardGroup(this, false);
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
                                this, this::refreshUiPreservingScroll);
                        refreshUiPreservingScroll();
                        return;
                    }
                    if (!RamblerWritingToolsByokClient.writeEnabled(this, checked)) {
                        showToast(RamblerText.get(this, R.string.rambler_wt_byok_toggle_err));
                    }
                    refreshUiPreservingScroll();
                });
        String byokSubtitle;
        if (byokConfig.hasCredentials()) {
            List<String> byokParts = new ArrayList<String>();
            byokParts.add(RamblerText.format(
                    this,
                    R.string.rambler_hub_byok_summary_configured,
                    byokConfig.providerLabel(),
                    byokConfig.model,
                    byokConfig.maskedKey(this)));
            if (byokConfig.fallbackToGboard) {
                byokParts.add(RamblerText.get(this, R.string.rambler_hub_byok_part_fallback));
            }
            if (!byokConfig.enabled) {
                byokParts.add(RamblerText.get(this, R.string.rambler_stats_badge_paused));
            }
            byokSubtitle = joinMiddleDot(byokParts);
        } else {
            byokSubtitle = RamblerText.get(this, R.string.rambler_wt_byok_row_summary_empty);
        }
        addGroupRow(
                byokGroup,
                "writing_tools_byok_config",
                RamblerText.get(this, R.string.rambler_wt_byok_row_title),
                byokSubtitle,
                byokConfig.isReady()
                        ? RamblerText.get(this, R.string.rambler_wt_byok_badge_change)
                        : RamblerText.get(
                                this,
                                byokConfig.hasCredentials()
                                        ? R.string.rambler_common_edit
                                        : R.string.rambler_hub_byok_badge_setup),
                true,
                () -> RamblerWritingToolsDialogs.showByokConfigDialog(
                        this, this::refreshUiPreservingScroll));
        addGroupToParent(contentContainer, byokGroup);

        addSectionHeader(
                contentContainer,
                RamblerText.format(this, R.string.rambler_wt_sec_saved_prompts, savedPrompts.size()));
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
            card.setOnClickListener(v -> RamblerWritingToolsDialogs.showPromptEditorDialog(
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
                            })));

            TextView titleView = new TextView(this);
            titleView.setText("\u2605 " + prompt.displayLabel());
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            titleView.setTypeface(Typeface.DEFAULT_BOLD);
            titleView.setTextColor(pal.primary);
            card.addView(titleView, matchWrap());

            TextView summaryView = new TextView(this);
            summaryView.setText(preview);
            summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            summaryView.setTextColor(pal.secondary);
            LinearLayout.LayoutParams sumLp = matchWrap();
            sumLp.topMargin = dp(3);
            card.addView(summaryView, sumLp);

            LinearLayout actionsRow = new LinearLayout(this);
            actionsRow.setOrientation(LinearLayout.HORIZONTAL);
            actionsRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams actLp = matchWrap();
            actLp.topMargin = dp(8);

            TextView barToggleBtn = RamblerUiKit.createPillButton(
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
            LinearLayout.LayoutParams barBtnLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            barBtnLp.rightMargin = dp(6);
            actionsRow.addView(barToggleBtn, barBtnLp);

            if (index > 0) {
                TextView upBtn = RamblerUiKit.createPillButton(this, "\u2191", false, pal, () -> {
                    RamblerWritingToolsPrompts.movePrompt(this, index, index - 1);
                    refreshUiPreservingScroll();
                });
                LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                btnLp.rightMargin = dp(6);
                actionsRow.addView(upBtn, btnLp);
            }
            if (index < savedPrompts.size() - 1) {
                TextView downBtn = RamblerUiKit.createPillButton(this, "\u2193", false, pal, () -> {
                    RamblerWritingToolsPrompts.movePrompt(this, index, index + 1);
                    refreshUiPreservingScroll();
                });
                LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                btnLp.rightMargin = dp(6);
                actionsRow.addView(downBtn, btnLp);
            }

            View spacer = new View(this);
            actionsRow.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1.0f));

            TextView deleteBtn = RamblerUiKit.createPillButton(
                    this,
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
            actionsRow.addView(deleteBtn);
            card.addView(actionsRow, actLp);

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
                RamblerText.get(this, R.string.rambler_common_add),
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
                    RamblerText.get(this, R.string.rambler_common_reset),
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
        new AlertDialog.Builder(this)
                .setTitle(RamblerText.get(this, R.string.rambler_wt_dialog_placement_title))
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    RamblerWritingToolsPrompts.writeMainPanelPlacement(this, keys[which]);
                    dialog.dismiss();
                    refreshUiPreservingScroll();
                })
                .setNegativeButton(RamblerText.get(this, R.string.rambler_common_cancel), null)
                .show();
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
                    RamblerText.get(this, R.string.rambler_ci_badge_quick_setup),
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

        if (RamblerDynamicConfig.FEATURE_SCRIPT_OUTPUT) {
            addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_ci_sec_script));
            LinearLayout scriptGroup = RamblerUiKit.createCardGroup(this, false);
            addGroupToggleRow(
                    scriptGroup,
                    "output_script",
                    RamblerText.get(this, R.string.rambler_ci_row_indic_title),
                    RamblerText.get(this, R.string.rambler_ci_badge_experimental),
                    RamblerText.get(this, R.string.rambler_ci_row_indic_summary),
                    RamblerEnhancementsSettings.readPreferNativeIndicScript(this),
                    checked -> {
                        if (!RamblerEnhancementsSettings.writePreferNativeIndicScript(this, checked)) {
                            showToast(RamblerText.get(this, R.string.rambler_ci_toast_script_err));
                            refreshUiPreservingScroll();
                        }
                    });
            addGroupToParent(contentContainer, scriptGroup);
        }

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
                    RamblerText.quantity(this, R.plurals.rambler_apps_count_list, rule.packages.size()),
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
                                    }))));
        }

        addGroupRow(
                appRulesGroup,
                "app_rules",
                RamblerText.get(this, R.string.rambler_ci_row_add_app_rule_title),
                RamblerText.get(this, R.string.rambler_ci_row_add_app_rule_summary),
                RamblerText.get(this, R.string.rambler_common_add),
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
                                    })));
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
                RamblerText.quantity(this, R.plurals.rambler_apps_count_list, disabledApps.size()),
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
                        })));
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

        new AlertDialog.Builder(this)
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
                .show();
    }

    // =========================================================================
    // DICTATION & RELIABILITY (No-Flicker In-Place Toggles + Inline 1-Tap Chips)
    // =========================================================================

    private void buildDictationBehaviorSection() {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);

        // Group 1: Dictation behavior (all in-place toggles)
        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_beh_sec_behavior));
        LinearLayout behaviorGroup = RamblerUiKit.createCardGroup(this, false);
        if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
            addGroupToggleRow(
                    behaviorGroup,
                    "append_only",
                    RamblerText.get(this, R.string.rambler_beh_append_title),
                    null,
                    RamblerText.get(this, R.string.rambler_beh_append_summary),
                    RamblerEnhancementsSettings.readAppendOnly(this),
                    checked -> RamblerEnhancementsSettings.writeAppendOnly(this, checked));
            addGroupToggleRow(
                    behaviorGroup,
                    "cursor_editing",
                    RamblerText.get(this, R.string.rambler_beh_cursor_title),
                    null,
                    RamblerText.get(this, R.string.rambler_beh_cursor_summary),
                    RamblerEnhancementsSettings.readCursorEditingEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeCursorEditingEnabled(this, checked));
            addGroupToggleRow(
                    behaviorGroup,
                    "smart_cursor",
                    RamblerText.get(this, R.string.rambler_beh_smart_cursor_title),
                    null,
                    RamblerText.get(this, R.string.rambler_beh_smart_cursor_summary),
                    RamblerEnhancementsSettings.readSmartCursorAfterEditEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeSmartCursorAfterEditEnabled(this, checked));
            addGroupToggleRow(
                    behaviorGroup,
                    "reselect_after_edit",
                    RamblerText.get(this, R.string.rambler_beh_reselect_title),
                    null,
                    RamblerText.get(this, R.string.rambler_beh_reselect_summary),
                    RamblerEnhancementsSettings.readReselectAfterEditEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeReselectAfterEditEnabled(this, checked));
        }
        if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            addGroupToggleRow(
                    behaviorGroup,
                    "keep_transcript_undo",
                    RamblerText.get(this, R.string.rambler_beh_keep_undo_title),
                    null,
                    RamblerText.get(this, R.string.rambler_beh_keep_undo_summary),
                    RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(this),
                    checked -> RamblerEnhancementsSettings.writePreserveTranscriptOnUndoEnabled(
                            this, checked));
        }
        if (RamblerDynamicConfig.FEATURE_APP_CONTEXT) {
            addGroupToggleRow(
                    behaviorGroup,
                    "app_context",
                    RamblerText.get(this, R.string.rambler_beh_app_ctx_title),
                    null,
                    RamblerText.get(this, R.string.rambler_beh_app_ctx_summary),
                    RamblerEnhancementsSettings.readAppContextEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeAppContextEnabled(this, checked));
        }
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            addGroupToggleRow(
                    behaviorGroup,
                    "strip_trailing_period",
                    RamblerText.get(this, R.string.rambler_beh_strip_period_title),
                    null,
                    RamblerText.get(this, R.string.rambler_beh_strip_period_summary),
                    RamblerEnhancementsSettings.readStripTrailingPeriod(this),
                    checked -> RamblerEnhancementsSettings.writeStripTrailingPeriod(this, checked));
            if (RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON) {
                addGroupToggleRow(
                        behaviorGroup,
                        "minimize_keyboard_button",
                        RamblerText.get(this, R.string.rambler_beh_minimize_btn_title),
                        null,
                        RamblerText.get(this, R.string.rambler_beh_minimize_btn_summary),
                        RamblerEnhancementsSettings.readMinimizeKeyboardButtonEnabled(this),
                        checked -> RamblerEnhancementsSettings.writeMinimizeKeyboardButtonEnabled(
                                this, checked));
            }
            if (RamblerDynamicConfig.FEATURE_ROTATION_GRACE) {
                addGroupToggleRow(
                        behaviorGroup,
                        "survive_screen_rotation",
                        RamblerText.get(this, R.string.rambler_beh_rotation_title),
                        null,
                        RamblerText.get(this, R.string.rambler_beh_rotation_summary),
                        RamblerEnhancementsSettings.readSurviveScreenRotation(this),
                        checked -> RamblerEnhancementsSettings.writeSurviveScreenRotation(this, checked));
                addGroupToggleRow(
                        behaviorGroup,
                        "rescue_detached_transcript",
                        RamblerText.get(this, R.string.rambler_beh_rescue_title),
                        null,
                        RamblerText.get(this, R.string.rambler_beh_rescue_summary),
                        RamblerEnhancementsSettings.readRescueDetachedTranscript(this),
                        checked -> RamblerEnhancementsSettings.writeRescueDetachedTranscript(this, checked));
            }
        }
        if (behaviorGroup.getChildCount() > 0) {
            addGroupToParent(contentContainer, behaviorGroup);
        }

        // Group 2: Dictation feedback (haptics + sounds with smooth in-place inline chips!)
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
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
            registerRowKey("sound_style", soundStyleCard);
            feedbackGroup.addView(soundStyleCard, matchWrap());
            soundChildren[0] = soundStyleCard;

            // Child 2: Inline Sound volume 1-tap chips (Subtle | Balanced | Crisp)
            LinearLayout soundVolumeCard = buildSoundVolumeChipCard(pal);
            soundVolumeCard.setVisibility(soundsOn ? View.VISIBLE : View.GONE);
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
            headphonesCard.setVisibility(soundsOn ? View.VISIBLE : View.GONE);
            soundChildren[2] = headphonesCard;

            addGroupToParent(contentContainer, feedbackGroup);

            // Group 3: Session & reliability
            addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_beh_sec_session));
            LinearLayout sessionGroup = RamblerUiKit.createCardGroup(this, false);
            addGroupToggleRow(
                    sessionGroup,
                    "auto_parallel_retry",
                    RamblerText.get(this, R.string.rambler_beh_retry_title),
                    null,
                    RamblerText.get(this, R.string.rambler_beh_retry_summary),
                    RamblerEnhancementsSettings.readAutoParallelRetryEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeAutoParallelRetryEnabled(
                            this, checked));

            final int[] maxSecRef = {RamblerEnhancementsSettings.readMaxSessionSeconds(this)};
            final RowHandle[] durationRowRef = {null};
            durationRowRef[0] = addGroupRow(
                    sessionGroup,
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
            addGroupToParent(contentContainer, sessionGroup);
        }

        // Group 4: Quick access (Toolbar button + Spacebar with smooth inline mode chips!)
        addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_beh_sec_quick_access));
        LinearLayout quickGroup = RamblerUiKit.createCardGroup(this, true);
        addGroupToggleRow(
                quickGroup,
                "toolbar_button",
                RamblerText.get(this, R.string.rambler_beh_toolbar_title),
                null,
                RamblerText.get(this, R.string.rambler_beh_toolbar_summary),
                RamblerEnhancementsSettings.readToolbarButtonEnabled(this),
                checked -> {
                    RamblerEnhancementsSettings.writeToolbarButtonEnabled(this, checked);
                    RamblerToolbarAccessPoint.refreshRegisteredControllers(this);
                });

        boolean spacebarEnabled =
                RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(this);
        final View[] spacebarModeCardRef = {null};
        addGroupToggleRow(
                quickGroup,
                "spacebar_long_press",
                RamblerText.get(this, R.string.rambler_beh_spacebar_title),
                null,
                RamblerText.get(this, R.string.rambler_beh_spacebar_summary),
                spacebarEnabled,
                checked -> {
                    RamblerEnhancementsSettings.writeSpacebarLongPressRamblerEnabled(this, checked);
                    if (spacebarModeCardRef[0] != null) {
                        spacebarModeCardRef[0].setVisibility(checked ? View.VISIBLE : View.GONE);
                        RamblerUiKit.updateGroupCorners(this, quickGroup);
                    }
                });

        LinearLayout spacebarModeCard = buildSpacebarModeChipCard(pal);
        spacebarModeCard.setVisibility(spacebarEnabled ? View.VISIBLE : View.GONE);
        registerRowKey("spacebar_mode", spacebarModeCard);
        quickGroup.addView(spacebarModeCard, matchWrap());
        spacebarModeCardRef[0] = spacebarModeCard;

        addGroupToParent(contentContainer, quickGroup);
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
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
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
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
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

    private LinearLayout buildSpacebarModeChipCard(RamblerWaveformDialogs.Palette pal) {
        String currentMode = RamblerEnhancementsSettings.readSpacebarLongPressMode(this);
        LinearLayout card = new LinearLayout(this);
        card.setTag("spacebar_mode_chip_card");
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(13), dp(16), dp(14));

        TextView titleView = new TextView(this);
        titleView.setText(RamblerText.get(this, R.string.rambler_beh_spacebar_mode_title));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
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
                RamblerText.get(this, R.string.rambler_common_edit),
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
                RamblerText.get(this, R.string.rambler_common_edit),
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
                    : RamblerText.quantity(this, R.plurals.rambler_apps_count_list, appsNow.size()));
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
                : RamblerText.quantity(this, R.plurals.rambler_apps_count_list, autoSearchApps.size());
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
                            }));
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

        // Group 4: Auto-learn from fixes (Beta)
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
                null,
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

        // Group 5: Find & replace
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
    // DICTIONARY & CONTACTS
    // =========================================================================

    private void buildDictionaryAndContactsSection() {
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
                    null,
                    RamblerText.get(this, R.string.rambler_dict_add_title),
                    RamblerText.get(this, R.string.rambler_dict_add_summary),
                    RamblerText.get(this, R.string.rambler_common_add),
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

        if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                || RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
            addSectionHeader(contentContainer, RamblerText.get(this, R.string.rambler_dict_sec_accuracy));
            LinearLayout accGroup = RamblerUiKit.createCardGroup(this, false);
            addGroupToggleRow(
                    accGroup,
                    "strict_guard",
                    RamblerText.get(this, R.string.rambler_dict_strict_title),
                    null,
                    RamblerText.get(this, R.string.rambler_dict_strict_summary),
                    RamblerEnhancementsSettings.readStrictBiasingGuardEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeStrictBiasingGuardEnabled(
                            this, checked));
            addGroupToggleRow(
                    accGroup,
                    "dual_stream",
                    RamblerText.get(this, R.string.rambler_dict_dual_title),
                    RamblerText.get(this, R.string.rambler_ci_badge_experimental),
                    RamblerText.get(this, R.string.rambler_dict_dual_summary),
                    RamblerEnhancementsSettings.readDualStreamArbitrationEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeDualStreamArbitrationEnabled(
                            this, checked));
            addGroupToParent(contentContainer, accGroup);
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
            if (seededCount > 0) {
                addGroupRow(
                        contactsGroup,
                        null,
                        RamblerText.get(this, R.string.rambler_dict_reset_sync_title),
                        RamblerText.get(this, R.string.rambler_dict_reset_sync_summary),
                        RamblerText.get(this, R.string.rambler_common_reset),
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
            }
            addGroupToParent(contentContainer, contactsGroup);
        }
    }

    private void addDictionaryActionBar(boolean hasWords) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        LinearLayout bar = new LinearLayout(this);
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
                        Log.w(TAG, "Import picker failed", err);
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
                        Log.w(TAG, "Export picker failed", err);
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
        btn.setTypeface(Typeface.DEFAULT_BOLD);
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
        searchRow.setBackground(RamblerUiKit.roundedBackground(this, 24, pal.surface, pal.stroke, 1));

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
        searchParams.bottomMargin = dp(10);
        contentContainer.addView(searchRow, searchParams);

        // Inline Undo banner (shown smoothly right after deleting an entry)
        LinearLayout undoBanner = new LinearLayout(this);
        undoBanner.setTag("history_undo_banner");
        undoBanner.setOrientation(LinearLayout.HORIZONTAL);
        undoBanner.setGravity(Gravity.CENTER_VERTICAL);
        undoBanner.setPadding(dp(14), dp(8), dp(10), dp(8));
        undoBanner.setBackground(RamblerUiKit.roundedBackground(
                this, 16, pal.selected, pal.accent, 1));
        undoBanner.setVisibility(View.GONE);

        TextView undoMsg = new TextView(this);
        undoMsg.setTag("history_undo_message");
        undoMsg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        undoMsg.setTypeface(Typeface.DEFAULT_BOLD);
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
        rebuildList[0] = () -> {
            Map<String, String> labels = packageLabelCache;
            String query = historySearchQuery == null
                    ? ""
                    : historySearchQuery.trim().toLowerCase(Locale.ROOT);
            listBox.removeAllViews();
            int shown = 0;
            String unknownApp = RamblerText.get(this, R.string.rambler_prod_history_unknown_app);
            for (int idx = 0; idx < entries.size(); idx++) {
                final RamblerTextPipeline.HistoryEntry entry = entries.get(idx);
                String appName = (labels != null && !entry.packageName.isEmpty()
                        && labels.containsKey(entry.packageName))
                        ? labels.get(entry.packageName)
                        : (entry.packageName.isEmpty() ? unknownApp : entry.packageName);
                if (!query.isEmpty()
                        && !entry.text.toLowerCase(Locale.ROOT).contains(query)
                        && !appName.toLowerCase(Locale.ROOT).contains(query)
                        && !entry.packageName.toLowerCase(Locale.ROOT).contains(query)) {
                    continue;
                }
                shown++;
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

                TextView meta = new TextView(this);
                String ts = entry.timestampMs > 0 ? fmt.format(new Date(entry.timestampMs)) : "";
                meta.setText(ts.isEmpty() ? appName : (appName + " · " + ts));
                meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                meta.setTypeface(Typeface.DEFAULT_BOLD);
                meta.setTextColor(pal.accent);
                card.addView(meta, matchWrap());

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
                RamblerText.get(this, R.string.rambler_backup_export_badge),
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
                            Log.w(TAG, "Backup export picker failed", err);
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
                RamblerText.get(this, R.string.rambler_backup_import_badge),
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
                        Log.w(TAG, "Backup import picker failed", err);
                        showToast(RamblerText.get(this, R.string.rambler_act_toast_no_file_picker));
                    }
                });
        addGroupToParent(contentContainer, group);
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
                if (SECTION_HISTORY_LIST.equals(activeSection) && activeHistoryListRefresher != null) {
                    activeHistoryListRefresher.run();
                } else if (SECTION_CUSTOM_INSTRUCTIONS.equals(activeSection)) {
                    if (!RamblerCustomInstructionRules.readRules(this).isEmpty()
                            || !RamblerCustomInstructionRules.readDisabledApps(this).isEmpty()) {
                        refreshUiPreservingScroll();
                    }
                } else if (SECTION_PRODUCTIVITY.equals(activeSection)) {
                    boolean hasScopedPackages = !RamblerEnhancementsSettings.readAutoSearchApps(this).isEmpty();
                    if (!hasScopedPackages) {
                        for (RamblerTextPipeline.ReplaceRule rule : RamblerTextPipeline.readReplaceRules(this)) {
                            if (!rule.packages.isEmpty()) {
                                hasScopedPackages = true;
                                break;
                            }
                        }
                    }
                    if (hasScopedPackages) {
                        refreshUiPreservingScroll();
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
        header.setText(title);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setTextColor(pal.accent);
        LinearLayout.LayoutParams params = matchWrap();
        params.topMargin = parent.getChildCount() == 0 ? dp(2) : dp(14);
        params.bottomMargin = dp(7);
        params.leftMargin = dp(6);
        parent.addView(header, params);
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
        card.setPadding(dp(16), dp(13), dp(16), dp(13));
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
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(pal.primary);
        topLine.addView(titleView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView valueView = null;
        if (badgeValue != null) {
            valueView = new TextView(this);
            valueView.setText(badgeValue);
            valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            valueView.setTypeface(Typeface.DEFAULT_BOLD);
            valueView.setTextColor((clickable || onClick == null) ? pal.accent : pal.secondary);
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
        sumParams.topMargin = dp(4);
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
        card.setPadding(dp(16), dp(13), dp(16), dp(13));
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
            pillBg.setColor(RamblerWaveformDialogs.withAlpha(pal.accent, 38));
            pillBg.setStroke(
                    Math.max(1, dp(1)),
                    RamblerWaveformDialogs.withAlpha(pal.accent, 110));
            pill.setBackground(pillBg);
            LinearLayout.LayoutParams pillParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pillParams.leftMargin = dp(8);
            titleWrap.addView(pill, pillParams);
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
        container.addView(input, matchWrap());

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(container)
                .setPositiveButton(RamblerText.get(this, R.string.rambler_common_save), (ignored, which) ->
                        onSave.accept(input.getText() == null ? "" : input.getText().toString()))
                .setNegativeButton(RamblerText.get(this, R.string.rambler_common_cancel), null)
                .show();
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

    private void showConfirmDialog(String title, String message, Runnable onConfirm) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(
                        RamblerText.get(this, R.string.rambler_common_confirm),
                        (ignored, which) -> onConfirm.run())
                .setNegativeButton(RamblerText.get(this, R.string.rambler_common_cancel), null)
                .show();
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
            Log.w(TAG, "Failed to read imported file", err);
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
