/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Java / Android API 27+ / Locket-native bottom-sheet Settings GUI matching old LocketPatchesDialog

package me.toidicakhia.extension.locket.extra;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.ui.LocketBaseSheetDialog;
import me.toidicakhia.extension.locket.ui.LocketBottomSheetChrome;
import me.toidicakhia.extension.locket.ui.LocketOptionPickerDialog;
import me.toidicakhia.extension.locket.ui.LocketSheetComponents.OptionGroupViews;
import me.toidicakhia.extension.locket.ui.LocketTheme;
import me.toidicakhia.extension.locket.ui.LocketToggleView;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/**
 * Searchable, filterable bottom-sheet Settings GUI styled after Locket's dark sheet design system
 * and {@code LocketPatchesDialog}, integrating all PR #144, #146, #149, and restored Phase 2–4
 * features.
 *
 * <p>Built in the compact card/section style used by hxreborn's patches menu
 * (https://github.com/hxreborn/morphe-patches).
 */
public final class LocketExtraDialog extends LocketBaseSheetDialog {
    final LocketExtraToolsSections toolsSections = new LocketExtraToolsSections(this);

    final LocketExtraMediaSections mediaSections = new LocketExtraMediaSections(this);

    final LocketExtraSystemSections systemSections = new LocketExtraSystemSections(this);

    final LocketExtraPickers pickers = new LocketExtraPickers(this);

    final LocketExtraSearch search = new LocketExtraSearch(this);

    final LocketExtraSubtitles subtitles = new LocketExtraSubtitles(this);

    final LocketExtraFormat fmt = new LocketExtraFormat(this);

    static final String OWNER_REPO_URL = "https://github.com/toidicakhia/morphe-app-patches";
    static final String OWNER_REPO_LABEL = "toidicakhia/morphe-app-patches";
    static final String DONATION_URL = "https://ko-fi.com/toidicakhia";
    static final String MAINTAINER_URL = "https://github.com/n0td1n0kh0a";
    static final String AKIRA_REPO_URL = "https://github.com/RyuuseiAkira/locket-patches";
    static final String KAZEXOR_REPO_URL = "https://github.com/k4z3x0r/kazexor-patches";

    private static final int MAX_QUICK_REACTIONS = 20;
    private static final int MAX_REACTION_TOKEN_LENGTH = 64;

    private static final String[] FONT_LABELS = {
        LocketStrings.t("locket.proxima_soft_default"), LocketStrings.t("locket.sans_serif"), LocketStrings.t("locket.serif"), LocketStrings.t("locket.monospace"), LocketStrings.t("locket.condensed"), LocketStrings.t("locket.light"), LocketStrings.t("locket.medium"), LocketStrings.t("locket.cursive")
    };
    private static final String[] FONT_LABEL_IDS = {
        "locket.proxima_soft_default",
        "locket.sans_serif",
        "locket.serif",
        "locket.monospace",
        "locket.condensed",
        "locket.light",
        "locket.medium",
        "locket.cursive"
    };
    private static final String[] FONT_FAMILIES = {
        LocketFonts.FAMILY_DEFAULT,
        "sans-serif",
        "serif",
        "monospace",
        "sans-serif-condensed",
        "sans-serif-light",
        "sans-serif-medium",
        "cursive"
    };

    static final ExecutorService DIALOG_IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketExtraDialogIO");
        t.setDaemon(true);
        return t;
    });

    static volatile boolean pendingRestart;

    public enum FilterCategory {
        ALL("All", "locket.all"),
        MASTER("Master", "locket.master"),
        TOOLS("Tools", "locket.tools"),
        APPEARANCE("Appearance", "locket.appearance"),
        CAPTIONS("Captions", "locket.captions"),
        CAMERA("Camera", "locket.camera"),
        PRIVACY("Privacy", "locket.privacy"),
        SYSTEM("System", "locket.system"),
        MODIFIED("Modified", "locket.modified");

        public final String label;
        public final String labelId;

        FilterCategory(String label, String labelId) {
            this.label = label;
            this.labelId = labelId;
        }

        public String localizedLabel() {
            return LocketStrings.t(labelId);
        }
    }

    interface RowGate {
        boolean isAllowed();
    }

    interface BoolCallback {
        void onChanged(boolean enabled);
    }

    static final class SearchEntry {
        final View rowView;
        final OptionGroupViews optionGroup;
        final String primaryText;
        final String subOptionsText;
        final FilterCategory category;
        final RowGate modifiedCheck;

        SearchEntry(View rowView, OptionGroupViews optionGroup, String primaryText, String subOptionsText,
                FilterCategory category, RowGate modifiedCheck) {
            this.rowView = rowView;
            this.optionGroup = optionGroup;
            this.primaryText = primaryText;
            this.subOptionsText = subOptionsText;
            this.category = category;
            this.modifiedCheck = modifiedCheck;
        }
    }

    static final class SearchSection {
        final TextView headerView;
        final LinearLayout card;

        SearchSection(TextView headerView, LinearLayout card) {
            this.headerView = headerView;
            this.card = card;
        }
    }

    static final class SubGroup {
        final View headerView;
        final List<View> rows;

        SubGroup(View headerView, List<View> rows) {
            this.headerView = headerView;
            this.rows = rows;
        }
    }

    private final WeakReference<Activity> ownerActivityRef;
    private final List<WeakReference<Dialog>> activeChildDialogs = new ArrayList<>();
    final List<View> pauseAffectedRows = new ArrayList<>();
    final List<OptionGroupViews> pauseAffectedOptionGroups = new ArrayList<>();
    final List<SearchEntry> searchEntries = new ArrayList<>();
    final List<SearchSection> searchSections = new ArrayList<>();
    final List<SubGroup> subGroups = new ArrayList<>();
    private final Map<FilterCategory, TextView> categoryChips = new EnumMap<>(FilterCategory.class);
    final List<Runnable> liveRefreshCallbacks = new ArrayList<>();

    FilterCategory activeCategory = FilterCategory.ALL;

    View restartBanner;
    View pausedBanner;
    TextView headerStatusPill;
    ScrollView contentScrollView;
    EditText searchInput;
    TextView searchCountPill;
    View searchClearBtn;
    View emptySearchView;
    TextView emptySearchBtn;
    TextView legendView;

    // Live-updated subtitle/chip references
    TextView bookmarksToolSubtitle;
    TextView bookmarksOptionChip;
    TextView historyFilterToolSubtitle;
    TextView historyFilterOptionChip;
    TextView vipToolSubtitle;
    TextView vipFolderOptionChip;
    OptionGroupViews vipOptionGroup;
    LocketToggleView vipAutoSaveSwitch;
    LocketToggleView vipPerPersonSwitch;
    TextView vipPerPersonSubtitle;
    TextView savedDraftsToolSubtitle;
    TextView savedDraftsOptionChip;
    TextView customCaptionsToolSubtitle;
    TextView customCaptionsOptionChip;
    OptionGroupViews customCaptionsOptionGroup;
    LocketToggleView customCaptionsSwitch;
    LocketToggleView customQuickReactionsSwitch;
    TextView customFontToolSubtitle;
    TextView customFontValueChip;
    TextView locationSpoofToolSubtitle;
    TextView locationSpoofOptionChip;
    LocketToggleView locationSpoofSwitch;
    TextView streakSpoofToolSubtitle;
    TextView streakSpoofOptionChip;
    LocketToggleView streakSpoofSwitch;
    TextView timeSpoofToolSubtitle;
    TextView timeSpoofOptionChip;
    LocketToggleView timeSpoofSwitch;
    TextView rcExplorerSubtitle;
    TextView configOverridesSubtitle;
    TextView logLevelSubtitle;
    TextView logAutoDeleteSubtitle;
    TextView cacheAutoDeleteSubtitle;
    TextView draftAutoDeleteSubtitle;
    TextView cleanStorageSubtitle;
    OptionGroupViews viewfinderIconsGroup;
    OptionGroupViews quickActionPillGroup;
    OptionGroupViews alwaysOnFlashGroup;

    private boolean initialFocusSeen;

    public LocketExtraDialog(Activity activity) {
        super(activity, null);
        this.ownerActivityRef = new WeakReference<>(activity);
        buildUi(activity);
    }

    boolean isForActivity(Activity candidate) {
        return candidate != null && ownerActivityRef.get() == candidate;
    }

    void trackChildDialog(Dialog dialog) {
        if (dialog == null) {
            return;
        }
        Iterator<WeakReference<Dialog>> iterator = activeChildDialogs.iterator();
        while (iterator.hasNext()) {
            Dialog existing = iterator.next().get();
            if (existing == null || !existing.isShowing()) {
                iterator.remove();
            }
        }
        activeChildDialogs.add(new WeakReference<>(dialog));
    }

    void showTrackedChildDialog(Dialog dialog) {
        if (dialog == null) {
            return;
        }
        dialog.show();
        trackChildDialog(dialog);
    }

    private void dismissAllChildDialogs() {
        for (WeakReference<Dialog> ref : activeChildDialogs) {
            Dialog child = ref.get();
            if (child != null && child.isShowing()) {
                try {
                    child.dismiss();
                } catch (RuntimeException ignored) {
                }
            }
        }
        activeChildDialogs.clear();
    }

    // ------------------------------------------------------------------
    // Pure-Java search & preview helpers (unit-testable on JVM)
    // ------------------------------------------------------------------

    /**
     * Normalizes text to lowercase ASCII with diacritics stripped (NFD decomposition + {@code đ}/{@code Đ}
     * mapped to {@code d}, {@code ×} to {@code x}, en/em dashes to {@code -}, collapsed whitespace runs,
     * and trimmed) for forgiving search matching.
     */
    public static String normalizeForSearch(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        String lower = input.toLowerCase(Locale.US)
                .replace('\u0111', 'd')
                .replace('\u00D7', 'x')
                .replace('\u2013', '-')
                .replace('\u2014', '-');
        String nfd = Normalizer.normalize(lower, Normalizer.Form.NFD);
        StringBuilder out = new StringBuilder(nfd.length());
        boolean prevSpace = true;
        for (int i = 0; i < nfd.length(); i++) {
            char c = nfd.charAt(i);
            if (Character.getType(c) == Character.NON_SPACING_MARK) {
                continue;
            }
            if (Character.isWhitespace(c) || Character.isSpaceChar(c)) {
                if (!prevSpace) {
                    out.append(' ');
                    prevSpace = true;
                }
            } else {
                out.append(c);
                prevSpace = false;
            }
        }
        int len = out.length();
        if (len > 0 && out.charAt(len - 1) == ' ') {
            out.setLength(len - 1);
        }
        return out.toString();
    }

    /** Splits a normalized query string into whitespace-delimited search tokens. */
    public static String[] tokenizeQuery(String normalizedQuery) {
        if (normalizedQuery == null) {
            return new String[0];
        }
        String trimmed = normalizedQuery.trim();
        if (trimmed.isEmpty()) {
            return new String[0];
        }
        return trimmed.split("\\s+");
    }

    /** Returns {@code true} if every token appears in either {@code primaryText} or {@code subOptionsText}. */
    public static boolean matchesAllTokens(String primaryText, String subOptionsText, String[] tokens) {
        if (tokens == null || tokens.length == 0) {
            return true;
        }
        String p = primaryText == null ? "" : primaryText;
        String s = subOptionsText == null ? "" : subOptionsText;
        for (String token : tokens) {
            if (!token.isEmpty() && !p.contains(token) && !s.contains(token)) {
                return false;
            }
        }
        return true;
    }

    /** Returns {@code true} if any token appears in {@code text}. */
    public static boolean matchesAnyToken(String text, String[] tokens) {
        if (text == null || text.isEmpty() || tokens == null || tokens.length == 0) {
            return false;
        }
        for (String token : tokens) {
            if (!token.isEmpty() && text.contains(token)) {
                return true;
            }
        }
        return false;
    }

    /** Formats a live preview of where VIP Auto-Save writes incoming friend moments. */
    public static String formatVipFolderPreview(String baseDir, boolean perPersonSubfolder) {
        String normalizedBase;
        try {
            normalizedBase = LocketOptionPickerDialog.normalizeFolderPath(baseDir);
        } catch (IllegalArgumentException ignored) {
            normalizedBase = "Pictures/Locket";
        }
        return perPersonSubfolder ? (normalizedBase + "/<Friend>") : (normalizedBase + "/VIP");
    }

    // ------------------------------------------------------------------
    // Live Validation & Formatting Helpers (JVM-Testable)
    // ------------------------------------------------------------------

    /** Validates zoom tap stops using the canonical picker bounds (2-8 stops, 0.5x-10x). */
    public static String validateZoomTapStopsInput(String input) {
        return LocketOptionPickerDialog.validateZoomStops(input);
    }

    /** Normalizes validated zoom stops (including uppercase 'X' suffixes) for LocketSettings. */
    public static String normalizeZoomTapStopsInput(String input) {
        if (input == null) {
            return "";
        }
        return input.trim().toLowerCase(Locale.ROOT);
    }

    /** Validates custom quick reactions (1-20 emojis, each token <= 64 chars). */
    public static String validateCustomQuickReactionsInput(String input) {
        String emojiError = LocketOptionPickerDialog.validateEmojis(input, 1, MAX_QUICK_REACTIONS);
        if (emojiError != null) {
            return emojiError;
        }
        String trimmed = input == null ? "" : input.trim();
        for (String token : trimmed.split("[\\s,]+")) {
            if (!token.isEmpty() && token.length() > MAX_REACTION_TOKEN_LENGTH) {
                return LocketStrings.t("locket.each_reaction_must_be_d_characters_or_fewer", MAX_REACTION_TOKEN_LENGTH);
            }
        }
        return null;
    }

    public static String formatOverridesDescription(int count) {
        if (count <= 0) {
            return "No overrides \u2014 stock values";
        }
        return count == 1 ? "1 override active" : count + " overrides active";
    }

    public static String formatSavedDraftsDescription(int count, int maxDrafts) {
        if (count <= 0) {
            return "No saved drafts yet.";
        }
        return count + " of " + maxDrafts + " drafts saved.";
    }

    static String localizedSavedDraftsDescription(int count, int maxDrafts) {
        if (count <= 0) {
            return LocketStrings.t("locket.no_saved_drafts_yet");
        }
        return LocketStrings.t("locket.d_of_d_drafts_saved", count, maxDrafts);
    }

    private static String localizedAutoDeleteDuration(int hours) {
        if (hours <= 0) {
            return LocketStrings.t("locket.off_2");
        }
        if (hours == 24) {
            return LocketStrings.t("locket.24_hours");
        }
        if (hours % 24 == 0) {
            int days = hours / 24;
            return days == 1 ? LocketStrings.t("locket.1_day") : LocketStrings.t("locket.d_days", days);
        }
        return LocketStrings.t("locket.d_hours", hours);
    }

    static String localizedLogAutoDeleteDescription(int hours) {
        if (hours <= 0) {
            return LocketStrings.t("locket.off_saved_logs_are_kept_until_cleared_manually");
        }
        return LocketStrings.t("locket.s_auto_deletes_older_extension_and_exported_logs",
                localizedAutoDeleteDuration(hours));
    }

    static String localizedCacheAutoDeleteDescription(int hours) {
        if (hours <= 0) {
            return LocketStrings.t("locket.off_temporary_extension_files_are_kept_until_cleared_manuall");
        }
        return LocketStrings.t("locket.s_prunes_extension_temp_files_preserving_files_1h_old",
                localizedAutoDeleteDuration(hours));
    }

    static String localizedDraftAutoDeleteDescription(int hours) {
        if (hours <= 0) {
            return LocketStrings.t("locket.off_saved_drafts_are_never_auto_deleted");
        }
        return LocketStrings.t("locket.s_deletes_saved_drafts_older_than_this_interval",
                localizedAutoDeleteDuration(hours));
    }

    public static String fontDisplayName(String family) {
        String normalized = LocketFonts.normalizeFontFamily(family);
        if (LocketFonts.FAMILY_DEFAULT.equals(normalized)) {
            return FONT_LABELS[0];
        }
        if (LocketFonts.FAMILY_CUSTOM_FILE.equals(normalized)) {
            return "Imported custom font";
        }
        for (int i = 0; i < FONT_FAMILIES.length; i++) {
            if (FONT_FAMILIES[i].equals(normalized)) {
                return FONT_LABELS[i];
            }
        }
        return family;
    }

    /** Localized label for a font family; keeps {@link #fontDisplayName} English for tests. */
    static String localizedFontDisplayName(String family) {
        String normalized = LocketFonts.normalizeFontFamily(family);
        if (LocketFonts.FAMILY_DEFAULT.equals(normalized)) {
            return LocketStrings.t(FONT_LABEL_IDS[0]);
        }
        if (LocketFonts.FAMILY_CUSTOM_FILE.equals(normalized)) {
            return LocketStrings.t("locket.imported_custom_font");
        }
        for (int i = 0; i < FONT_FAMILIES.length; i++) {
            if (FONT_FAMILIES[i].equals(normalized)) {
                return LocketStrings.t(FONT_LABEL_IDS[i]);
            }
        }
        return family;
    }

    // ------------------------------------------------------------------
    // Sheet lifecycle
    // ------------------------------------------------------------------

    @Override
    protected int getTopInsetGapPx() {
        return theme.dp(28);
    }

    @Override
    protected float getEntranceOffsetPx() {
        return theme.dp(64);
    }

    @Override
    protected long getEntranceDurationMs() {
        return 220L;
    }

    @Override
    protected int getSwipeDismissThresholdPx() {
        return theme.dp(110);
    }

    @Override
    protected void onSheetStarted() {
        initialFocusSeen = false;
        LocketBottomSheetChrome.applyTabletMaxWidth(sheetContainer);
        subtitles.refreshDynamicSubtitlesAsync();
    }

    @Override
    protected void onSheetDismissed() {
        dismissAllChildDialogs();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            if (!initialFocusSeen) {
                initialFocusSeen = true;
                return;
            }
            subtitles.refreshDynamicSubtitlesAsync();
            subtitles.syncLiveSubtitlesImmediate(false);
        }
    }

    // ------------------------------------------------------------------
    // Root layout construction
    // ------------------------------------------------------------------

    void buildUi(Activity host) {
        LocketStrings.setLanguage(LocketSettings.resolveEffectiveLanguage());
        pauseAffectedRows.clear();
        pauseAffectedOptionGroups.clear();
        searchEntries.clear();
        searchSections.clear();
        subGroups.clear();
        categoryChips.clear();
        liveRefreshCallbacks.clear();
        logLevelSubtitle = null;
        logAutoDeleteSubtitle = null;
        cacheAutoDeleteSubtitle = null;
        draftAutoDeleteSubtitle = null;
        cleanStorageSubtitle = null;
        activeCategory = FilterCategory.ALL;

        FrameLayout backdrop = new FrameLayout(host);
        backdrop.setLayoutParams(
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());
        this.backdropView = backdrop;

        LinearLayout sheet = new LinearLayout(host);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setFocusable(true);
        sheet.setFocusableInTouchMode(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetLp =
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        sheetLp.topMargin = theme.dp(48);
        sheet.setLayoutParams(sheetLp);
        LocketBottomSheetChrome.applyTabletMaxWidth(sheet);
        this.sheetContainer = sheet;

        LinearLayout dragHandle = new LinearLayout(host);
        dragHandle.setOrientation(LinearLayout.VERTICAL);
        dragHandle.addView(ui.buildGrabber());
        dragHandle.addView(buildHeader(host));
        attachSwipeToDismiss(dragHandle);
        sheet.addView(dragHandle);

        sheet.addView(buildSearchBar(host));
        sheet.addView(buildCategoryChipBar(host));

        restartBanner = buildRestartBanner(host);
        restartBanner.setVisibility(pendingRestart ? View.VISIBLE : View.GONE);
        sheet.addView(restartBanner);

        pausedBanner = buildPausedBanner(host);
        pausedBanner.setVisibility(LocketSettings.PAUSED.get() ? View.VISIBLE : View.GONE);
        sheet.addView(pausedBanner);

        ScrollView scrollView = new ScrollView(host);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);
        this.contentScrollView = scrollView;

        LinearLayout content = new LinearLayout(host);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(28));

        toolsSections.buildMasterAndPillSection(host, content);
        toolsSections.buildToolsSection(host, content);
        mediaSections.buildGoldAndAppearanceSection(host, content);
        mediaSections.buildCameraSection(host, content);
        mediaSections.buildCaptionsAndChatSection(host, content);
        mediaSections.buildHistoryAndVipSection(host, content);
        systemSections.buildFriendsAndNetworkSection(host, content);
        systemSections.buildPrivacyAndSpoofersSection(host, content);
        systemSections.buildWidgetAndSystemSection(host, content);
        systemSections.buildAboutSection(host, content);

        legendView = buildLegendFooter(host);
        content.addView(legendView);

        emptySearchView = buildEmptySearchState(host);
        emptySearchView.setVisibility(View.GONE);
        content.addView(emptySearchView);

        scrollView.addView(content);
        sheet.addView(scrollView);
        backdrop.addView(sheet);
        setContentView(backdrop);

        subtitles.applyPausedVisualState(LocketSettings.PAUSED.get());
        search.applySearchFilter("", false);
    }

    private View buildHeader(Activity host) {
        LinearLayout header = new LinearLayout(host);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(6), theme.dp(8), theme.dp(10));

        View logoBadge = ui.buildIconBadge("ic_stat_locket", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT,
                theme.dp(34), theme.dp(19));
        logoBadge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(theme.dp(34), theme.dp(34));
        logoLp.rightMargin = theme.dp(12);
        logoBadge.setLayoutParams(logoLp);
        header.addView(logoBadge);

        TextView title = new TextView(host);
        title.setText(LocketStrings.t("locket.locket_extra"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        title.setTypeface(theme.fontBold);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LocketUiKit.setHeadingRole(title);
        header.addView(title);

        headerStatusPill = ui.buildPill(LocketSettings.PAUSED.get() ? LocketStrings.t("locket.paused") : LocketStrings.t("locket.live"),
                LocketSettings.PAUSED.get() ? LocketTheme.COLOR_GOLD_TINT : LocketTheme.COLOR_LIVE_BG,
                LocketSettings.PAUSED.get() ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_LIVE_TEXT);
        LinearLayout.LayoutParams statusLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusLp.rightMargin = theme.dp(4);
        headerStatusPill.setLayoutParams(statusLp);
        header.addView(headerStatusPill);

        View closeBtn = ui.buildCloseButton(LocketStrings.t("locket.close_locket_extra"), this::dismiss);
        header.addView(closeBtn);
        return header;
    }

    private View buildSearchBar(Activity host) {
        LinearLayout bar = new LinearLayout(host);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setMinimumHeight(theme.dp(46));
        bar.setPadding(theme.dp(14), theme.dp(2), theme.dp(6), theme.dp(2));
        final GradientDrawable barBg = new GradientDrawable();
        barBg.setColor(LocketTheme.COLOR_CARD_BG);
        barBg.setCornerRadius(theme.dp(16));
        barBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
        bar.setBackground(barBg);
        LinearLayout.LayoutParams barLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.leftMargin = theme.dp(16);
        barLp.rightMargin = theme.dp(16);
        barLp.bottomMargin = theme.dp(10);
        bar.setLayoutParams(barLp);

        final ImageView searchIcon = ui.buildTintedIcon("ic_search", LocketTheme.COLOR_WHITE_50, theme.dp(17));
        if (searchIcon != null) {
            searchIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(theme.dp(17), theme.dp(17));
            iconLp.rightMargin = theme.dp(10);
            searchIcon.setLayoutParams(iconLp);
            bar.addView(searchIcon);
        }

        EditText input = new EditText(host);
        input.setHint(LocketStrings.t("locket.search_patches_options"));
        input.setContentDescription(LocketStrings.t("locket.search_patches_and_options"));
        input.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        input.setTextColor(LocketTheme.COLOR_WHITE);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        input.setTypeface(theme.fontMedium);
        input.setSingleLine(true);
        input.setBackground(null);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setPadding(0, theme.dp(10), theme.dp(6), theme.dp(10));
        input.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        input.setOnFocusChangeListener((v, hasFocus) -> {
            barBg.setStroke(theme.dp(1), hasFocus ? LocketTheme.COLOR_GOLD_STROKE : LocketTheme.COLOR_WHITE_08);
            if (searchIcon != null) {
                Drawable d = searchIcon.getDrawable();
                if (d != null) {
                    d.mutate()
                            .setColorFilter(hasFocus ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE_50,
                                    PorterDuff.Mode.SRC_IN);
                }
            }
        });
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                search.hideSoftKeyboard(v);
                return true;
            }
            return false;
        });
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                search.applySearchFilter(s == null ? "" : s.toString(), true);
            }
        });
        this.searchInput = input;
        bar.addView(input);

        TextView countPill = new TextView(host);
        countPill.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        countPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        countPill.setTypeface(theme.fontBold);
        countPill.setPadding(theme.dp(8), theme.dp(3), theme.dp(8), theme.dp(3));
        GradientDrawable countBg = new GradientDrawable();
        countBg.setColor(LocketTheme.COLOR_GOLD_TINT);
        countBg.setCornerRadius(theme.dp(9));
        countBg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
        countPill.setBackground(countBg);
        LinearLayout.LayoutParams countLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        countLp.rightMargin = theme.dp(6);
        countPill.setLayoutParams(countLp);
        countPill.setVisibility(View.GONE);
        this.searchCountPill = countPill;
        bar.addView(countPill);

        View clearBtn = ui.buildIconTouchButton("ic_close_v2", LocketTheme.COLOR_WHITE_60, LocketTheme.COLOR_WHITE_08,
                theme.dp(24), theme.dp(11), LocketStrings.t("locket.clear_search"), () -> search.clearSearch(true));
        clearBtn.setVisibility(View.GONE);
        this.searchClearBtn = clearBtn;
        bar.addView(clearBtn);

        return bar;
    }

    private View buildCategoryChipBar(Activity host) {
        HorizontalScrollView hsv = new HorizontalScrollView(host);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setClipToPadding(false);
        hsv.setPadding(theme.dp(16), 0, theme.dp(16), 0);
        LinearLayout.LayoutParams hsvLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hsvLp.bottomMargin = theme.dp(10);
        hsv.setLayoutParams(hsvLp);

        LinearLayout row = new LinearLayout(host);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        for (final FilterCategory category : FilterCategory.values()) {
            TextView chip = new TextView(host);
            chip.setText(category.localizedLabel());
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            chip.setGravity(Gravity.CENTER);
            chip.setMinimumHeight(theme.dp(38));
            chip.setPadding(theme.dp(14), theme.dp(8), theme.dp(14), theme.dp(8));
            chip.setContentDescription(LocketStrings.t("locket.filter_by_s", category.localizedLabel()));
            chip.setClickable(true);
            chip.setFocusable(true);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = theme.dp(8);
            chip.setLayoutParams(clp);
            chip.setOnClickListener(v -> {
                if (activeCategory != category) {
                    activeCategory = category;
                    refreshCategoryChipStyles();
                    String q = (searchInput != null && searchInput.getText() != null)
                            ? searchInput.getText().toString()
                            : "";
                    search.applySearchFilter(q, true);
                }
            });
            categoryChips.put(category, chip);
            row.addView(chip);
        }
        refreshCategoryChipStyles();
        hsv.addView(row);
        return hsv;
    }

    private void refreshCategoryChipStyles() {
        for (Map.Entry<FilterCategory, TextView> e : categoryChips.entrySet()) {
            boolean selected = e.getKey() == activeCategory;
            TextView chip = e.getValue();
            LocketUiKit.setSelectedState(chip, selected);
            chip.setTextColor(selected ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE_60);
            chip.setTypeface(selected ? theme.fontBold : theme.fontSemibold);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(selected ? LocketTheme.COLOR_GOLD_TINT : LocketTheme.COLOR_CARD_BG);
            bg.setCornerRadius(theme.dp(18));
            bg.setStroke(theme.dp(1), selected ? LocketTheme.COLOR_GOLD_STROKE : LocketTheme.COLOR_WHITE_08);
            chip.setBackground(bg);
        }
    }

    private View buildRestartBanner(Activity host) {
        LinearLayout banner = new LinearLayout(host);
        banner.setOrientation(LinearLayout.HORIZONTAL);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(LocketTheme.COLOR_GOLD_BANNER);
        bg.setCornerRadius(theme.dp(16));
        bg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
        banner.setBackground(bg);
        banner.setPadding(theme.dp(14), theme.dp(8), theme.dp(10), theme.dp(8));
        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = theme.dp(16);
        lp.rightMargin = theme.dp(16);
        lp.bottomMargin = theme.dp(8);
        banner.setLayoutParams(lp);

        TextView label = new TextView(host);
        label.setText(LocketStrings.t("locket.restart_locket_to_apply_changes"));
        label.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        label.setTypeface(theme.fontSemibold);
        label.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        banner.addView(label);

        TextView btn = new TextView(host);
        btn.setText(LocketStrings.t("locket.restart_2"));
        btn.setTextColor(LocketTheme.COLOR_SHEET_BG);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        btn.setTypeface(theme.fontBold);
        btn.setGravity(Gravity.CENTER);
        btn.setMinimumHeight(theme.dp(48));
        btn.setPadding(theme.dp(16), theme.dp(11), theme.dp(16), theme.dp(11));
        GradientDrawable btnBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[] {LocketTheme.COLOR_GOLD_LIGHT, LocketTheme.COLOR_GOLD});
        btnBg.setCornerRadius(theme.dp(20));
        btn.setBackground(btnBg);
        LocketUiKit.setButtonRole(btn);
        btn.setOnClickListener(v -> pickers.confirmRestart(host));
        banner.addView(btn);
        return banner;
    }

    private View buildPausedBanner(Activity host) {
        LinearLayout banner = new LinearLayout(host);
        banner.setOrientation(LinearLayout.HORIZONTAL);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF261910);
        bg.setCornerRadius(theme.dp(16));
        bg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
        banner.setBackground(bg);
        banner.setPadding(theme.dp(14), theme.dp(10), theme.dp(14), theme.dp(10));
        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = theme.dp(16);
        lp.rightMargin = theme.dp(16);
        lp.bottomMargin = theme.dp(8);
        banner.setLayoutParams(lp);

        TextView label = new TextView(host);
        label.setText(LocketStrings.t("locket.locket_extra_is_paused_runtime_hooks_are_skipped_until_unpau"));
        label.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        label.setTypeface(theme.fontMedium);
        label.setLineSpacing(theme.dp(2), 1.0f);
        banner.addView(label);
        return banner;
    }

    private TextView buildLegendFooter(Activity host) {
        TextView legend = new TextView(host);
        legend.setText(LocketStrings.t("locket.live_changes_take_effect_right_away_restart_changes_apply_af"));
        legend.setTextColor(LocketTheme.COLOR_WHITE_50);
        legend.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        legend.setTypeface(theme.fontMedium);
        legend.setGravity(Gravity.CENTER_HORIZONTAL);
        legend.setPadding(theme.dp(12), theme.dp(18), theme.dp(12), theme.dp(4));
        return legend;
    }

    private View buildEmptySearchState(Activity host) {
        LinearLayout card = ui.buildCard();
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        card.setPadding(theme.dp(20), theme.dp(26), theme.dp(20), theme.dp(24));
        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = theme.dp(14);
        card.setLayoutParams(lp);

        View badge = ui.buildIconBadge("ic_search", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT,
                theme.dp(42), theme.dp(20));
        badge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(theme.dp(42), theme.dp(42));
        badgeLp.bottomMargin = theme.dp(12);
        badge.setLayoutParams(badgeLp);
        card.addView(badge);

        TextView title = new TextView(host);
        title.setText(LocketStrings.t("locket.no_matching_settings"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        title.setTypeface(theme.fontBold);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        card.addView(title);

        TextView subtitle = new TextView(host);
        subtitle.setText(LocketStrings.t("locket.try_searching_for_another_feature_option_or_category"));
        subtitle.setTextColor(LocketTheme.COLOR_WHITE_60);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        subtitle.setTypeface(theme.fontMedium);
        subtitle.setGravity(Gravity.CENTER_HORIZONTAL);
        subtitle.setPadding(0, theme.dp(4), 0, theme.dp(14));
        card.addView(subtitle);

        TextView clearBtn = new TextView(host);
        clearBtn.setText(LocketStrings.t("locket.clear_search"));
        clearBtn.setTextColor(LocketTheme.COLOR_SHEET_BG);
        clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        clearBtn.setTypeface(theme.fontBold);
        clearBtn.setGravity(Gravity.CENTER);
        clearBtn.setMinimumHeight(theme.dp(48));
        clearBtn.setPadding(theme.dp(20), theme.dp(12), theme.dp(20), theme.dp(12));
        GradientDrawable btnBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[] {LocketTheme.COLOR_GOLD_LIGHT, LocketTheme.COLOR_GOLD});
        btnBg.setCornerRadius(theme.dp(20));
        clearBtn.setBackground(btnBg);
        LocketUiKit.setButtonRole(clearBtn);
        clearBtn.setOnClickListener(v -> {
            activeCategory = FilterCategory.ALL;
            refreshCategoryChipStyles();
            search.clearSearch(true);
            search.applySearchFilter("", true);
        });
        this.emptySearchBtn = clearBtn;
        card.addView(clearBtn);
        return card;
    }

    // ------------------------------------------------------------------
    // Compact dark bottom-sheet helper for inline multi-field dialogs
    // ------------------------------------------------------------------

    abstract static class SimpleModalSheet extends LocketBaseSheetDialog {
        private final boolean imeEnabled;

        SimpleModalSheet(Activity host, LocketTheme theme, String titleText, String subtitleText, boolean imeEnabled) {
            super(host, theme);
            this.imeEnabled = imeEnabled;

            FrameLayout backdrop = new FrameLayout(host);
            backdrop.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            backdrop.setOnClickListener(v -> dismiss());
            this.backdropView = backdrop;

            LinearLayout sheet = new LinearLayout(host);
            sheet.setOrientation(LinearLayout.VERTICAL);
            sheet.setClickable(true);
            sheet.setBackground(theme.buildSheetBackground());
            FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
            slp.topMargin = theme.dp(56);
            sheet.setLayoutParams(slp);
            LocketBottomSheetChrome.applyTabletMaxWidth(sheet);
            this.sheetContainer = sheet;

            LinearLayout dragHandle = new LinearLayout(host);
            dragHandle.setOrientation(LinearLayout.VERTICAL);
            dragHandle.addView(ui.buildGrabber());

            LinearLayout header = new LinearLayout(host);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.setPadding(theme.dp(20), theme.dp(6), theme.dp(12), theme.dp(10));

            LinearLayout titles = new LinearLayout(host);
            titles.setOrientation(LinearLayout.VERTICAL);
            titles.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView title = new TextView(host);
            title.setText(titleText);
            title.setTextColor(LocketTheme.COLOR_WHITE);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            title.setTypeface(theme.fontBold);
            titles.addView(title);
            if (subtitleText != null && !subtitleText.isEmpty()) {
                TextView sub = new TextView(host);
                sub.setText(subtitleText);
                sub.setTextColor(LocketTheme.COLOR_WHITE_60);
                sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                sub.setTypeface(theme.fontMedium);
                sub.setPadding(0, theme.dp(2), 0, 0);
                titles.addView(sub);
            }
            header.addView(titles);
            header.addView(ui.buildCloseButton(LocketStrings.t("locket.close"), this::dismiss));
            dragHandle.addView(header);
            attachSwipeToDismiss(dragHandle);
            sheet.addView(dragHandle);

            ScrollView scroll = new ScrollView(host);
            scroll.setVerticalScrollBarEnabled(false);
            scroll.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout body = new LinearLayout(host);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(22));
            populateBody(host, body);
            scroll.addView(body);
            sheet.addView(scroll);
            backdrop.addView(sheet);
            setContentView(backdrop);
        }

        protected abstract void populateBody(Activity host, LinearLayout body);

        @Override
        protected boolean includeImeInsets() {
            return imeEnabled;
        }

        protected EditText buildModalInput(Activity a, String initial, String hint, int inputType) {
            EditText input = new EditText(a);
            input.setText(initial != null ? initial : "");
            input.setHint(hint);
            input.setHintTextColor(LocketTheme.COLOR_WHITE_50);
            input.setTextColor(LocketTheme.COLOR_WHITE);
            input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
            input.setTypeface(theme.fontMedium);
            input.setInputType(inputType);
            input.setSingleLine(true);
            input.setMinimumHeight(theme.dp(46));
            input.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(LocketTheme.COLOR_SHEET_BG);
            bg.setCornerRadius(theme.dp(12));
            bg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_20);
            input.setBackground(bg);
            return input;
        }

        protected LinearLayout buildModalActionRow(Activity a, String secondaryLabel, String primaryLabel,
                Runnable onSecondary, Runnable onPrimary) {
            LinearLayout row = new LinearLayout(a);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.topMargin = theme.dp(14);
            row.setLayoutParams(rlp);

            TextView sec = new TextView(a);
            sec.setText(secondaryLabel);
            sec.setTextColor(LocketTheme.COLOR_WHITE);
            sec.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            sec.setTypeface(theme.fontBold);
            sec.setGravity(Gravity.CENTER);
            sec.setMinimumHeight(theme.dp(48));
            GradientDrawable secBg = new GradientDrawable();
            secBg.setColor(LocketTheme.COLOR_CARD_BG);
            secBg.setCornerRadius(theme.dp(14));
            secBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
            sec.setBackground(secBg);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            slp.rightMargin = theme.dp(10);
            sec.setLayoutParams(slp);
            sec.setOnClickListener(v -> onSecondary.run());
            row.addView(sec);

            TextView pri = new TextView(a);
            pri.setText(primaryLabel);
            pri.setTextColor(LocketTheme.COLOR_SHEET_BG);
            pri.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            pri.setTypeface(theme.fontBold);
            pri.setGravity(Gravity.CENTER);
            pri.setMinimumHeight(theme.dp(48));
            GradientDrawable priBg = new GradientDrawable();
            priBg.setColor(LocketTheme.COLOR_GOLD);
            priBg.setCornerRadius(theme.dp(14));
            pri.setBackground(priBg);
            pri.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            pri.setOnClickListener(v -> onPrimary.run());
            row.addView(pri);
            return row;
        }
    }
}
