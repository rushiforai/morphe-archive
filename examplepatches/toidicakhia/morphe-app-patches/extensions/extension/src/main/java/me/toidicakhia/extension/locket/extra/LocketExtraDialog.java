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
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Process;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import me.toidicakhia.extension.BuildConfig;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.camera.LocketAlwaysOnFlash;
import me.toidicakhia.extension.locket.camera.LocketBrightnessBoost;
import me.toidicakhia.extension.locket.camera.LocketDisableHaptics;
import me.toidicakhia.extension.locket.camera.LocketDraftDialog;
import me.toidicakhia.extension.locket.camera.LocketDraftOverlay;
import me.toidicakhia.extension.locket.camera.LocketDraftStore;
import me.toidicakhia.extension.locket.camera.LocketFilmStyle;
import me.toidicakhia.extension.locket.camera.LocketFlashlight;
import me.toidicakhia.extension.locket.camera.LocketGridOverlay;
import me.toidicakhia.extension.locket.camera.LocketHighRefreshRate;
import me.toidicakhia.extension.locket.camera.LocketKeepAwake;
import me.toidicakhia.extension.locket.camera.LocketMicrophone;
import me.toidicakhia.extension.locket.camera.LocketTimer;
import me.toidicakhia.extension.locket.camera.LocketViewfinderDrawer;
import me.toidicakhia.extension.locket.camera.LocketZoomPicker;
import me.toidicakhia.extension.locket.captions.LocketCaptionPresets;
import me.toidicakhia.extension.locket.captions.LocketCustomCaptionsDialog;
import me.toidicakhia.extension.locket.debug.LocketCacheCleaner;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.debug.LocketStorageCleaner;
import me.toidicakhia.extension.locket.debug.LocketUploadDebug;
import me.toidicakhia.extension.locket.friends.LocketFriendExtras;
import me.toidicakhia.extension.locket.history.LocketBookmarksDialog;
import me.toidicakhia.extension.locket.history.LocketBookmarksStore;
import me.toidicakhia.extension.locket.history.LocketHistoryFilterDialog;
import me.toidicakhia.extension.locket.history.LocketQuickActionPill;
import me.toidicakhia.extension.locket.history.LocketVipDialog;
import me.toidicakhia.extension.locket.history.LocketVipStore;
import me.toidicakhia.extension.locket.privacy.LocketAccountPrivacy;
import me.toidicakhia.extension.locket.privacy.LocketGhostMode;
import me.toidicakhia.extension.locket.privacy.LocketHideFromRecents;
import me.toidicakhia.extension.locket.privacy.LocketScreenshotPrivacy;
import me.toidicakhia.extension.locket.privacy.LocketTelemetry;
import me.toidicakhia.extension.locket.settings.FeatureBoolSetting;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.spoof.LocketSpoofDialogs;
import me.toidicakhia.extension.locket.ui.LocketBaseSheetDialog;
import me.toidicakhia.extension.locket.ui.LocketBottomSheetChrome;
import me.toidicakhia.extension.locket.ui.LocketIcons;
import me.toidicakhia.extension.locket.ui.LocketOledTheme;
import me.toidicakhia.extension.locket.ui.LocketOptionPickerDialog;
import me.toidicakhia.extension.locket.ui.LocketSheetComponents;
import me.toidicakhia.extension.locket.ui.LocketSheetComponents.OptionGroupViews;
import me.toidicakhia.extension.locket.ui.LocketSheetComponents.ToggleMode;
import me.toidicakhia.extension.locket.ui.LocketTheme;
import me.toidicakhia.extension.locket.ui.LocketToggleView;
import me.toidicakhia.extension.locket.ui.LocketUiKit;
import me.toidicakhia.extension.locket.widget.LocketCustomWidget;
import me.toidicakhia.extension.shared.settings.BoolSetting;

/**
 * Searchable, filterable bottom-sheet Settings GUI styled after Locket's dark sheet design system
 * and {@code LocketPatchesDialog}, integrating all PR #144, #146, #149, and restored Phase 2–4
 * features.
 */
public final class LocketExtraDialog extends LocketBaseSheetDialog {

    private static final String OWNER_REPO_URL = "https://github.com/toidicakhia/morphe-app-patches";
    private static final String OWNER_REPO_LABEL = "toidicakhia/morphe-app-patches";
    private static final String DONATION_URL = "https://ko-fi.com/toidicakhia";
    private static final String MAINTAINER_URL = "https://github.com/n0td1n0kh0a";
    private static final String AKIRA_REPO_URL = "https://github.com/RyuuseiAkira/locket-patches";
    private static final String KAZEXOR_REPO_URL = "https://github.com/k4z3x0r/kazexor-patches";

    private static final int MAX_QUICK_REACTIONS = 20;
    private static final int MAX_REACTION_TOKEN_LENGTH = 64;

    private static final String[] FONT_LABELS = {
            "Proxima Soft (Default)",
            "Sans serif",
            "Serif",
            "Monospace",
            "Condensed",
            "Light",
            "Medium",
            "Cursive"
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

    private static final ExecutorService DIALOG_IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketExtraDialogIO");
        t.setDaemon(true);
        return t;
    });

    private static volatile boolean pendingRestart;

    public enum FilterCategory {
        ALL("All"),
        MASTER("Master"),
        TOOLS("Tools"),
        APPEARANCE("Appearance"),
        CAPTIONS("Captions"),
        CAMERA("Camera"),
        PRIVACY("Privacy"),
        SYSTEM("System"),
        MODIFIED("Modified");

        public final String label;

        FilterCategory(String label) {
            this.label = label;
        }
    }

    private interface RowGate {
        boolean isAllowed();
    }

    private interface BoolCallback {
        void onChanged(boolean enabled);
    }

    private static final class SearchEntry {
        final View rowView;
        final OptionGroupViews optionGroup;
        final String primaryText;
        final String subOptionsText;
        final FilterCategory category;
        final RowGate modifiedCheck;

        SearchEntry(
                View rowView,
                OptionGroupViews optionGroup,
                String primaryText,
                String subOptionsText,
                FilterCategory category,
                RowGate modifiedCheck
        ) {
            this.rowView = rowView;
            this.optionGroup = optionGroup;
            this.primaryText = primaryText;
            this.subOptionsText = subOptionsText;
            this.category = category;
            this.modifiedCheck = modifiedCheck;
        }
    }

    private static final class SearchSection {
        final TextView headerView;
        final LinearLayout card;

        SearchSection(TextView headerView, LinearLayout card) {
            this.headerView = headerView;
            this.card = card;
        }
    }

    private static final class SubGroup {
        final View headerView;
        final List<View> rows;

        SubGroup(View headerView, List<View> rows) {
            this.headerView = headerView;
            this.rows = rows;
        }
    }

    private final WeakReference<Activity> ownerActivityRef;
    private final List<WeakReference<Dialog>> activeChildDialogs = new ArrayList<>();
    private final List<View> pauseAffectedRows = new ArrayList<>();
    private final List<OptionGroupViews> pauseAffectedOptionGroups = new ArrayList<>();
    private final List<SearchEntry> searchEntries = new ArrayList<>();
    private final List<SearchSection> searchSections = new ArrayList<>();
    private final List<SubGroup> subGroups = new ArrayList<>();
    private final Map<FilterCategory, TextView> categoryChips = new EnumMap<>(FilterCategory.class);
    private final List<Runnable> liveRefreshCallbacks = new ArrayList<>();

    private FilterCategory activeCategory = FilterCategory.ALL;

    private View restartBanner;
    private View pausedBanner;
    private TextView headerStatusPill;
    private ScrollView contentScrollView;
    private EditText searchInput;
    private TextView searchCountPill;
    private View searchClearBtn;
    private View emptySearchView;
    private TextView emptySearchBtn;
    private TextView legendView;

    // Live-updated subtitle/chip references
    private TextView bookmarksToolSubtitle;
    private TextView bookmarksOptionChip;
    private TextView historyFilterToolSubtitle;
    private TextView historyFilterOptionChip;
    private TextView vipToolSubtitle;
    private TextView vipFolderOptionChip;
    private OptionGroupViews vipOptionGroup;
    private LocketToggleView vipAutoSaveSwitch;
    private LocketToggleView vipPerPersonSwitch;
    private TextView vipPerPersonSubtitle;
    private TextView savedDraftsToolSubtitle;
    private TextView savedDraftsOptionChip;
    private TextView customCaptionsToolSubtitle;
    private TextView customCaptionsOptionChip;
    private OptionGroupViews customCaptionsOptionGroup;
    private LocketToggleView customCaptionsSwitch;
    private LocketToggleView customQuickReactionsSwitch;
    private TextView customFontToolSubtitle;
    private TextView customFontValueChip;
    private TextView locationSpoofToolSubtitle;
    private TextView locationSpoofOptionChip;
    private LocketToggleView locationSpoofSwitch;
    private TextView streakSpoofToolSubtitle;
    private TextView streakSpoofOptionChip;
    private LocketToggleView streakSpoofSwitch;
    private TextView timeSpoofToolSubtitle;
    private TextView timeSpoofOptionChip;
    private LocketToggleView timeSpoofSwitch;
    private TextView rcExplorerSubtitle;
    private TextView configOverridesSubtitle;
    private TextView logLevelSubtitle;
    private TextView logAutoDeleteSubtitle;
    private TextView cacheAutoDeleteSubtitle;
    private TextView draftAutoDeleteSubtitle;
    private TextView cleanStorageSubtitle;
    private OptionGroupViews viewfinderIconsGroup;
    private OptionGroupViews quickActionPillGroup;
    private OptionGroupViews alwaysOnFlashGroup;

    private boolean initialFocusSeen;

    public LocketExtraDialog(Activity activity) {
        super(activity, null);
        this.ownerActivityRef = new WeakReference<>(activity);
        buildUi(activity);
    }

    boolean isForActivity(Activity candidate) {
        return candidate != null && ownerActivityRef.get() == candidate;
    }

    private void trackChildDialog(Dialog dialog) {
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

    private void showTrackedChildDialog(Dialog dialog) {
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
        for (String token : trimmed.split("[\\s,|]+")) {
            if (!token.isEmpty() && token.length() > MAX_REACTION_TOKEN_LENGTH) {
                return "Each reaction must be " + MAX_REACTION_TOKEN_LENGTH
                        + " characters or fewer.";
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
        refreshDynamicSubtitlesAsync();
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
            refreshDynamicSubtitlesAsync();
            syncLiveSubtitlesImmediate();
        }
    }

    // ------------------------------------------------------------------
    // Root layout construction
    // ------------------------------------------------------------------

    private void buildUi(Activity host) {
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
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());
        this.backdropView = backdrop;

        LinearLayout sheet = new LinearLayout(host);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setFocusable(true);
        sheet.setFocusableInTouchMode(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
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
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);
        this.contentScrollView = scrollView;

        LinearLayout content = new LinearLayout(host);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(28));

        buildMasterAndPillSection(host, content);
        buildToolsSection(host, content);
        buildGoldAndAppearanceSection(host, content);
        buildCameraSection(host, content);
        buildCaptionsAndChatSection(host, content);
        buildHistoryAndVipSection(host, content);
        buildFriendsAndNetworkSection(host, content);
        buildPrivacyAndSpoofersSection(host, content);
        buildWidgetAndSystemSection(host, content);
        buildAboutSection(host, content);

        legendView = buildLegendFooter(host);
        content.addView(legendView);

        emptySearchView = buildEmptySearchState(host);
        emptySearchView.setVisibility(View.GONE);
        content.addView(emptySearchView);

        scrollView.addView(content);
        sheet.addView(scrollView);
        backdrop.addView(sheet);
        setContentView(backdrop);

        applyPausedVisualState(LocketSettings.PAUSED.get());
        applySearchFilter("", false);
    }

    private View buildHeader(Activity host) {
        LinearLayout header = new LinearLayout(host);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(6), theme.dp(8), theme.dp(10));

        View logoBadge = ui.buildIconBadge(
                "ic_stat_locket", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT, theme.dp(34), theme.dp(19));
        logoBadge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(theme.dp(34), theme.dp(34));
        logoLp.rightMargin = theme.dp(12);
        logoBadge.setLayoutParams(logoLp);
        header.addView(logoBadge);

        TextView title = new TextView(host);
        title.setText("Locket Extra");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        title.setTypeface(theme.fontBold);
        title.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LocketUiKit.setHeadingRole(title);
        header.addView(title);

        headerStatusPill = ui.buildPill(
                LocketSettings.PAUSED.get() ? "PAUSED" : "LIVE",
                LocketSettings.PAUSED.get() ? LocketTheme.COLOR_GOLD_TINT : LocketTheme.COLOR_LIVE_BG,
                LocketSettings.PAUSED.get() ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_LIVE_TEXT
        );
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusLp.rightMargin = theme.dp(4);
        headerStatusPill.setLayoutParams(statusLp);
        header.addView(headerStatusPill);

        View closeBtn = ui.buildCloseButton("Close Locket Extra", this::dismiss);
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
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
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
        input.setHint("Search patches & options...");
        input.setContentDescription("Search patches and options");
        input.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        input.setTextColor(LocketTheme.COLOR_WHITE);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        input.setTypeface(theme.fontMedium);
        input.setSingleLine(true);
        input.setBackground(null);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setPadding(0, theme.dp(10), theme.dp(6), theme.dp(10));
        input.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        input.setOnFocusChangeListener((v, hasFocus) -> {
            barBg.setStroke(theme.dp(1), hasFocus ? LocketTheme.COLOR_GOLD_STROKE : LocketTheme.COLOR_WHITE_08);
            if (searchIcon != null) {
                Drawable d = searchIcon.getDrawable();
                if (d != null) {
                    d.mutate().setColorFilter(
                            hasFocus ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE_50,
                            PorterDuff.Mode.SRC_IN
                    );
                }
            }
        });
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                hideSoftKeyboard(v);
                return true;
            }
            return false;
        });
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                applySearchFilter(s == null ? "" : s.toString(), true);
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
        LinearLayout.LayoutParams countLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        countLp.rightMargin = theme.dp(6);
        countPill.setLayoutParams(countLp);
        countPill.setVisibility(View.GONE);
        this.searchCountPill = countPill;
        bar.addView(countPill);

        View clearBtn = ui.buildIconTouchButton(
                "ic_close_v2",
                LocketTheme.COLOR_WHITE_60,
                LocketTheme.COLOR_WHITE_08,
                theme.dp(24),
                theme.dp(11),
                "Clear search",
                () -> clearSearch(true)
        );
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
        LinearLayout.LayoutParams hsvLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hsvLp.bottomMargin = theme.dp(10);
        hsv.setLayoutParams(hsvLp);

        LinearLayout row = new LinearLayout(host);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        for (final FilterCategory category : FilterCategory.values()) {
            TextView chip = new TextView(host);
            chip.setText(category.label);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            chip.setGravity(Gravity.CENTER);
            chip.setMinimumHeight(theme.dp(38));
            chip.setPadding(theme.dp(14), theme.dp(8), theme.dp(14), theme.dp(8));
            chip.setContentDescription("Filter by " + category.label);
            chip.setClickable(true);
            chip.setFocusable(true);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = theme.dp(8);
            chip.setLayoutParams(clp);
            chip.setOnClickListener(v -> {
                if (activeCategory != category) {
                    activeCategory = category;
                    refreshCategoryChipStyles();
                    String q = (searchInput != null && searchInput.getText() != null)
                            ? searchInput.getText().toString()
                            : "";
                    applySearchFilter(q, true);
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
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = theme.dp(16);
        lp.rightMargin = theme.dp(16);
        lp.bottomMargin = theme.dp(8);
        banner.setLayoutParams(lp);

        TextView label = new TextView(host);
        label.setText("Restart Locket to apply changes");
        label.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        label.setTypeface(theme.fontSemibold);
        label.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        banner.addView(label);

        TextView btn = new TextView(host);
        btn.setText("Restart");
        btn.setTextColor(LocketTheme.COLOR_SHEET_BG);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        btn.setTypeface(theme.fontBold);
        btn.setGravity(Gravity.CENTER);
        btn.setMinimumHeight(theme.dp(48));
        btn.setPadding(theme.dp(16), theme.dp(11), theme.dp(16), theme.dp(11));
        GradientDrawable btnBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{LocketTheme.COLOR_GOLD_LIGHT, LocketTheme.COLOR_GOLD}
        );
        btnBg.setCornerRadius(theme.dp(20));
        btn.setBackground(btnBg);
        LocketUiKit.setButtonRole(btn);
        btn.setOnClickListener(v -> confirmRestart(host));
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
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = theme.dp(16);
        lp.rightMargin = theme.dp(16);
        lp.bottomMargin = theme.dp(8);
        banner.setLayoutParams(lp);

        TextView label = new TextView(host);
        label.setText("Locket Extra is paused — runtime hooks are skipped until unpaused.");
        label.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        label.setTypeface(theme.fontMedium);
        label.setLineSpacing(theme.dp(2), 1.0f);
        banner.addView(label);
        return banner;
    }

    private TextView buildLegendFooter(Activity host) {
        TextView legend = new TextView(host);
        legend.setText("LIVE changes take effect right away \u00B7 RESTART changes apply after restarting Locket");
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
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = theme.dp(14);
        card.setLayoutParams(lp);

        View badge = ui.buildIconBadge(
                "ic_search", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT, theme.dp(42), theme.dp(20));
        badge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(theme.dp(42), theme.dp(42));
        badgeLp.bottomMargin = theme.dp(12);
        badge.setLayoutParams(badgeLp);
        card.addView(badge);

        TextView title = new TextView(host);
        title.setText("No matching settings");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        title.setTypeface(theme.fontBold);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        card.addView(title);

        TextView subtitle = new TextView(host);
        subtitle.setText("Try searching for another feature, option, or category");
        subtitle.setTextColor(LocketTheme.COLOR_WHITE_60);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        subtitle.setTypeface(theme.fontMedium);
        subtitle.setGravity(Gravity.CENTER_HORIZONTAL);
        subtitle.setPadding(0, theme.dp(4), 0, theme.dp(14));
        card.addView(subtitle);

        TextView clearBtn = new TextView(host);
        clearBtn.setText("Clear search");
        clearBtn.setTextColor(LocketTheme.COLOR_SHEET_BG);
        clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        clearBtn.setTypeface(theme.fontBold);
        clearBtn.setGravity(Gravity.CENTER);
        clearBtn.setMinimumHeight(theme.dp(48));
        clearBtn.setPadding(theme.dp(20), theme.dp(12), theme.dp(20), theme.dp(12));
        GradientDrawable btnBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{LocketTheme.COLOR_GOLD_LIGHT, LocketTheme.COLOR_GOLD}
        );
        btnBg.setCornerRadius(theme.dp(20));
        clearBtn.setBackground(btnBg);
        LocketUiKit.setButtonRole(clearBtn);
        clearBtn.setOnClickListener(v -> {
            activeCategory = FilterCategory.ALL;
            refreshCategoryChipStyles();
            clearSearch(true);
            applySearchFilter("", true);
        });
        this.emptySearchBtn = clearBtn;
        card.addView(clearBtn);
        return card;
    }

    // ------------------------------------------------------------------
    // Section 1: Master & Quick-Action Pill
    // ------------------------------------------------------------------

    private void buildMasterAndPillSection(Activity host, LinearLayout content) {
        LinearLayout card = ui.buildCard();

        View pauseRow = ui.addToggleRow(
                card,
                "ic_pause",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                "Pause Locket Extra",
                LocketSettings.PAUSED.description(),
                ToggleMode.RESTART,
                LocketSettings.PAUSED.get(),
                checked -> {
                    LocketSettings.PAUSED.set(host, checked);
                    applyPausedVisualState(checked);
                    LocketQuickActionPill.refresh();
                    LocketViewfinderDrawer.refresh();
                    LocketAlwaysOnFlash.refresh();
                    LocketZoomPicker.refresh();
                    LocketMicrophone.refresh();
                    LocketAccountPrivacy.invalidate(host);
                    LocketGhostMode.install(host);
                    LocketCaptionPresets.pushLiveCustomCaptions();
                },
                this::showRestartBanner
        );
        registerSearchEntry(
                pauseRow,
                null,
                "master pause locket extra skip runtime hooks disable all",
                "",
                FilterCategory.MASTER,
                () -> isBoolModified(LocketSettings.PAUSED)
        );

        if (LocketSettings.isViewfinderDrawerPatchApplied()) {
            View vfRow = ui.addToggleRow(
                    card,
                    "ic_photo_camera",
                    LocketTheme.COLOR_WHITE_88,
                    LocketTheme.COLOR_WHITE_08,
                    "Viewfinder icons",
                    LocketSettings.VIEWFINDER_ICONS_VISIBLE.description(),
                    ToggleMode.LIVE,
                    LocketSettings.VIEWFINDER_ICONS_VISIBLE.get(),
                    checked -> {
                        LocketSettings.VIEWFINDER_ICONS_VISIBLE.set(host, checked);
                        updateViewfinderIconsGroupState();
                        LocketViewfinderDrawer.refresh();
                    },
                    null
            );
            pauseAffectedRows.add(vfRow);

            final OptionGroupViews vfGroup = ui.addCollapsibleOptionGroup(card, buildViewfinderIconsSummary());
            this.viewfinderIconsGroup = vfGroup;
            vfGroup.setLazyContentBuilder(() -> {
                ui.addOptionToggleRow(
                        vfGroup.trayContainer,
                        "Grid",
                        LocketSettings.DRAWER_SHOW_GRID.description(),
                        LocketSettings.DRAWER_SHOW_GRID.get(),
                        checked -> {
                            LocketSettings.DRAWER_SHOW_GRID.set(host, checked);
                            vfGroup.refreshSummary(buildViewfinderIconsSummary());
                            LocketViewfinderDrawer.refresh();
                        },
                        null
                );
                ui.addOptionToggleRow(
                        vfGroup.trayContainer,
                        "Timer",
                        LocketSettings.DRAWER_SHOW_TIMER.description(),
                        LocketSettings.DRAWER_SHOW_TIMER.get(),
                        checked -> {
                            LocketSettings.DRAWER_SHOW_TIMER.set(host, checked);
                            vfGroup.refreshSummary(buildViewfinderIconsSummary());
                            LocketViewfinderDrawer.refresh();
                        },
                        null
                );
                ui.addOptionToggleRow(
                        vfGroup.trayContainer,
                        "Mic",
                        LocketSettings.DRAWER_SHOW_MIC.description(),
                        LocketSettings.DRAWER_SHOW_MIC.get(),
                        checked -> {
                            LocketSettings.DRAWER_SHOW_MIC.set(host, checked);
                            vfGroup.refreshSummary(buildViewfinderIconsSummary());
                            LocketViewfinderDrawer.refresh();
                        },
                        null
                );
                ui.addOptionToggleRow(
                        vfGroup.trayContainer,
                        "Drafts",
                        LocketSettings.DRAWER_SHOW_DRAFTS.description(),
                        LocketSettings.DRAWER_SHOW_DRAFTS.get(),
                        checked -> {
                            LocketSettings.DRAWER_SHOW_DRAFTS.set(host, checked);
                            vfGroup.refreshSummary(buildViewfinderIconsSummary());
                            LocketViewfinderDrawer.refresh();
                        },
                        null
                );
            });
            updateViewfinderIconsGroupState();

            registerSearchEntry(
                    vfRow,
                    vfGroup,
                    "master viewfinder icons drawer overlay buttons camera tools live",
                    "grid timer mic microphone drafts",
                    FilterCategory.MASTER,
                    () -> isBoolModified(LocketSettings.VIEWFINDER_ICONS_VISIBLE)
                            || isBoolModified(LocketSettings.DRAWER_SHOW_GRID)
                            || isBoolModified(LocketSettings.DRAWER_SHOW_TIMER)
                            || isBoolModified(LocketSettings.DRAWER_SHOW_MIC)
                            || isBoolModified(LocketSettings.DRAWER_SHOW_DRAFTS)
            );
        }

        if (LocketSettings.QUICK_ACTION_PILL.isApplied()
                || LocketSettings.HISTORY_SEARCH_BOOKMARKS.isApplied()
                || LocketSettings.VIP_AUTO_SAVE.isApplied()) {
            View pillRow = ui.addToggleRow(
                    card,
                    "ic_sparkle",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Quick-action pill",
                    LocketSettings.QUICK_ACTION_PILL.description(),
                    ToggleMode.LIVE,
                    LocketSettings.QUICK_ACTION_PILL.get(),
                    checked -> {
                        LocketSettings.QUICK_ACTION_PILL.set(host, checked);
                        updateQuickActionPillGroupState();
                        LocketQuickActionPill.refresh();
                    },
                    null
            );
            pauseAffectedRows.add(pillRow);

            final OptionGroupViews pillGroup = ui.addCollapsibleOptionGroup(card, buildQuickActionPillSummary());
            this.quickActionPillGroup = pillGroup;
            pillGroup.setLazyContentBuilder(() -> {
                if (LocketSettings.PILL_SHOW_BOOKMARK.isApplied()) {
                    ui.addOptionToggleRow(
                            pillGroup.trayContainer,
                            "Bookmark button",
                            LocketSettings.PILL_SHOW_BOOKMARK.description(),
                            LocketSettings.PILL_SHOW_BOOKMARK.get(),
                            checked -> {
                                LocketSettings.PILL_SHOW_BOOKMARK.set(host, checked);
                                pillGroup.refreshSummary(buildQuickActionPillSummary());
                                LocketQuickActionPill.refresh();
                            },
                            null
                    );
                }
                if (LocketSettings.PILL_SHOW_SEARCH.isApplied()) {
                    ui.addOptionToggleRow(
                            pillGroup.trayContainer,
                            "Search button",
                            LocketSettings.PILL_SHOW_SEARCH.description(),
                            LocketSettings.PILL_SHOW_SEARCH.get(),
                            checked -> {
                                LocketSettings.PILL_SHOW_SEARCH.set(host, checked);
                                pillGroup.refreshSummary(buildQuickActionPillSummary());
                                LocketQuickActionPill.refresh();
                            },
                            null
                    );
                }
                if (LocketSettings.PILL_SHOW_VIP.isApplied()) {
                    ui.addOptionToggleRow(
                            pillGroup.trayContainer,
                            "Add to VIP button",
                            LocketSettings.PILL_SHOW_VIP.description(),
                            LocketSettings.PILL_SHOW_VIP.get(),
                            checked -> {
                                LocketSettings.PILL_SHOW_VIP.set(host, checked);
                                pillGroup.refreshSummary(buildQuickActionPillSummary());
                                LocketQuickActionPill.refresh();
                            },
                            null
                    );
                }
            });
            updateQuickActionPillGroupState();

            registerSearchEntry(
                    pillRow,
                    pillGroup,
                    "quick action pill floating viewfinder history bar buttons",
                    "bookmark button search button add to vip button ribbon star",
                    FilterCategory.MASTER,
                    () -> isBoolModified(LocketSettings.QUICK_ACTION_PILL)
                            || isBoolModified(LocketSettings.PILL_SHOW_BOOKMARK)
                            || isBoolModified(LocketSettings.PILL_SHOW_SEARCH)
                            || isBoolModified(LocketSettings.PILL_SHOW_VIP)
            );
        }

        registerSection(content, "MASTER", card);
    }

    // ------------------------------------------------------------------
    // Section 2: Tools (grouped into 3 sub-groups)
    // ------------------------------------------------------------------

    private void buildToolsSection(Activity host, LinearLayout content) {
        LinearLayout toolsCard = ui.buildCard();

        // 2a. Captions & Spoofers
        boolean hasCustomCaptions = LocketSettings.CUSTOM_CAPTIONS_STUDIO.isApplied();
        boolean hasLocationSpoof = LocketSettings.LOCATION_SPOOF_ENABLED.isApplied();
        boolean hasStreakSpoof = LocketSettings.STREAK_SPOOF_ENABLED.isApplied();
        boolean hasTimeSpoof = LocketSettings.TIME_SPOOF_ENABLED.isApplied();
        boolean hasCustomFont = LocketSettings.CUSTOM_FONT.isApplied();
        if (hasCustomCaptions || hasLocationSpoof || hasStreakSpoof || hasTimeSpoof || hasCustomFont) {
            View subHeader = ui.addSubGroupHeader(toolsCard, "CAPTIONS & SPOOFERS");
            List<View> groupRows = new ArrayList<>();
            if (hasCustomCaptions) {
                customCaptionsToolSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_text",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Custom Captions Studio",
                        buildCustomCaptionsSubtitle(),
                        LocketTheme.COLOR_WHITE,
                        () -> trackChildDialog(LocketCustomCaptionsDialog.show(host, this::onCustomCaptionsChanged))
                );
                View row = rowFromSubtitle(customCaptionsToolSubtitle);
                groupRows.add(row);
                pauseAffectedRows.add(row);
                registerSearchEntry(
                        row,
                        null,
                        "tools custom captions studio presets gradient emoji cards picker",
                        "",
                        FilterCategory.TOOLS,
                        () -> !LocketSettings.CUSTOM_CAPTIONS_SPEC.get().isEmpty()
                );
            }
            if (hasLocationSpoof) {
                locationSpoofToolSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_location",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Location Spoofer",
                        buildLocationSpoofSubtitle(),
                        LocketTheme.COLOR_WHITE,
                        () -> trackChildDialog(LocketSpoofDialogs.showLocationSpoofer(host, () -> {
                            syncSpoofSubtitles();
                            showRestartBanner();
                        }))
                );
                View row = rowFromSubtitle(locationSpoofToolSubtitle);
                groupRows.add(row);
                pauseAffectedRows.add(row);
                registerSearchEntry(
                        row,
                        null,
                        "tools location spoofer coordinates weather city tokyo paris seoul fake gps",
                        "",
                        FilterCategory.TOOLS,
                        () -> LocketSettings.LOCATION_SPOOF_ENABLED.get() || LocketSettings.hasSpoofCoordinates()
                );
            }
            if (hasStreakSpoof) {
                streakSpoofToolSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_flame",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Streak Spoofer",
                        buildStreakSpoofSubtitle(),
                        LocketTheme.COLOR_WHITE,
                        () -> trackChildDialog(LocketSpoofDialogs.showStreakSpoofer(host, this::syncSpoofSubtitles))
                );
                View row = rowFromSubtitle(streakSpoofToolSubtitle);
                groupRows.add(row);
                pauseAffectedRows.add(row);
                registerSearchEntry(
                        row,
                        null,
                        "tools streak spoofer days count fire flame",
                        "",
                        FilterCategory.TOOLS,
                        () -> LocketSettings.STREAK_SPOOF_ENABLED.get() || LocketSettings.STREAK_SPOOF_DAYS.get() > 0
                );
            }
            if (hasTimeSpoof) {
                timeSpoofToolSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_clock",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Time Spoofer",
                        buildTimeSpoofSubtitle(),
                        LocketTheme.COLOR_WHITE,
                        () -> trackChildDialog(LocketSpoofDialogs.showTimeSpoofer(host, () -> {
                            syncSpoofSubtitles();
                            showRestartBanner();
                        }))
                );
                View row = rowFromSubtitle(timeSpoofToolSubtitle);
                groupRows.add(row);
                pauseAffectedRows.add(row);
                registerSearchEntry(
                        row,
                        null,
                        "tools time spoofer freeze clock date timestamp overlay",
                        "",
                        FilterCategory.TOOLS,
                        () -> LocketSettings.TIME_SPOOF_ENABLED.get() || LocketSettings.TIME_SPOOF_MILLIS.get() > 0L
                );
            }
            if (hasCustomFont) {
                customFontToolSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_font",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Import custom font (.ttf / .otf)",
                        buildCustomFontImportSubtitle(host),
                        LocketTheme.COLOR_WHITE,
                        () -> launchFontFilePickerGuarded(host)
                );
                View row = rowFromSubtitle(customFontToolSubtitle);
                groupRows.add(row);
                pauseAffectedRows.add(row);
                registerSearchEntry(
                        row,
                        null,
                        "tools appearance import custom font ttf otf typeface proxima soft file",
                        "",
                        FilterCategory.TOOLS,
                        () -> !LocketFonts.FAMILY_DEFAULT.equals(
                                LocketFonts.normalizeFontFamily(LocketSettings.CUSTOM_FONT.get()))
                );
            }
            subGroups.add(new SubGroup(subHeader, groupRows));
        }

        // 2b. History, Bookmarks & VIP
        boolean hasHistorySearch = LocketSettings.HISTORY_SEARCH_BOOKMARKS.isApplied();
        boolean hasVip = LocketSettings.VIP_AUTO_SAVE.isApplied();
        boolean hasDrafts = LocketSettings.MOMENT_DRAFTS.isApplied();
        if (hasHistorySearch || hasVip || hasDrafts) {
            View subHeader = ui.addSubGroupHeader(toolsCard, "HISTORY, BOOKMARKS & VIP");
            List<View> groupRows = new ArrayList<>();
            if (hasHistorySearch) {
                bookmarksToolSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_bookmark",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Bookmarks Vault",
                        "Browse offline cached bookmarked moments",
                        LocketTheme.COLOR_WHITE,
                        () -> trackChildDialog(LocketBookmarksDialog.show(host, () -> {
                            refreshDynamicSubtitlesAsync();
                            LocketQuickActionPill.refresh();
                        }))
                );
                View bmRow = rowFromSubtitle(bookmarksToolSubtitle);
                groupRows.add(bmRow);
                pauseAffectedRows.add(bmRow);
                registerSearchEntry(
                        bmRow,
                        null,
                        "tools bookmarks vault favorites saved moments offline backup gallery",
                        "",
                        FilterCategory.TOOLS,
                        null
                );

                historyFilterToolSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_search",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "History Search & Filters",
                        LocketHistoryFilterDialog.getActiveFilterSummary(),
                        LocketTheme.COLOR_WHITE,
                        () -> trackChildDialog(LocketHistoryFilterDialog.show(host, () -> {
                            syncHistoryFilterUi();
                            LocketQuickActionPill.refresh();
                        }))
                );
                View hfRow = rowFromSubtitle(historyFilterToolSubtitle);
                groupRows.add(hfRow);
                pauseAffectedRows.add(hfRow);
                registerSearchEntry(
                        hfRow,
                        null,
                        "tools history search filter caption overlay photo video date range bookmarked",
                        "",
                        FilterCategory.TOOLS,
                        LocketHistoryFilterDialog::isFilterActive
                );
            }
            if (hasVip) {
                vipToolSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_star",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "VIP Auto-Save Manager",
                        buildVipPreviewSummary(),
                        LocketTheme.COLOR_WHITE,
                        () -> trackChildDialog(LocketVipDialog.show(host, () -> {
                            syncVipFolderUi();
                            LocketQuickActionPill.refresh();
                        }))
                );
                View vipRow = rowFromSubtitle(vipToolSubtitle);
                groupRows.add(vipRow);
                pauseAffectedRows.add(vipRow);
                registerSearchEntry(
                        vipRow,
                        null,
                        "tools vip auto-save friends star archive incoming moments folder subfolder",
                        "pictures image dcim locket per person subfolder",
                        FilterCategory.TOOLS,
                        () -> LocketSettings.VIP_AUTO_SAVE.get()
                                || !"Pictures/Locket".equals(LocketSettings.VIP_SAVE_BASE_DIR.get())
                );
            }
            if (hasDrafts) {
                savedDraftsToolSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_draft",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Saved drafts",
                        "Manage saved local photo & video drafts",
                        LocketTheme.COLOR_WHITE,
                        () -> trackChildDialog(LocketDraftDialog.show(host, () -> {
                            refreshDynamicSubtitlesAsync();
                            LocketDraftOverlay.refresh(host);
                        }))
                );
                View draftsRow = rowFromSubtitle(savedDraftsToolSubtitle);
                groupRows.add(draftsRow);
                pauseAffectedRows.add(draftsRow);
                registerSearchEntry(
                        draftsRow,
                        null,
                        "tools saved drafts moment drafts photo video caption local",
                        "",
                        FilterCategory.TOOLS,
                        null
                );
            }
            subGroups.add(new SubGroup(subHeader, groupRows));
        }

        // 2c. Friends & Diagnostics
        View diagHeader = ui.addSubGroupHeader(toolsCard, "FRIENDS & DIAGNOSTICS");
        List<View> diagRows = new ArrayList<>();

        TextView celebSub = ui.addActionRow(
                toolsCard,
                "ic_people",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                "Celeb finder",
                "Find a public celebrity by @username and open their invite",
                LocketTheme.COLOR_WHITE,
                () -> trackChildDialog(LocketToolsDialogs.showCelebFinder(host))
        );
        View celebRow = rowFromSubtitle(celebSub);
        diagRows.add(celebRow);
        registerSearchEntry(celebRow, null, "tools friends celeb finder celebrity username invite", "", FilterCategory.TOOLS, null);

        TextView friendInfoSub = ui.addActionRow(
                toolsCard,
                "ic_person",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                "Friend info",
                "Look up a user by @username or uid: name, Gold status and more",
                LocketTheme.COLOR_WHITE,
                () -> trackChildDialog(LocketToolsDialogs.showFriendInfo(host))
        );
        View friendInfoRow = rowFromSubtitle(friendInfoSub);
        diagRows.add(friendInfoRow);
        registerSearchEntry(friendInfoRow, null, "tools friends friend info lookup username uid gold status", "", FilterCategory.TOOLS, null);

        if (LocketSettings.REMOTE_CONFIG_EXPLORER.isApplied()) {
            rcExplorerSubtitle = ui.addActionRow(
                    toolsCard,
                    "ic_settings",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Remote Config Explorer",
                    buildRcExplorerSubtitle(),
                    LocketTheme.COLOR_WHITE,
                    () -> trackChildDialog(LocketConfigEditorDialog.showRemoteConfig(host))
            );
            View rcRow = rowFromSubtitle(rcExplorerSubtitle);
            diagRows.add(rcRow);
            registerSearchEntry(rcRow, null, "tools debug remote config explorer snapshot keys firebase", "", FilterCategory.TOOLS, null);
        }

        if (LocketSettings.CONFIG_OVERRIDES_ENABLED.isApplied()) {
            configOverridesSubtitle = ui.addActionRow(
                    toolsCard,
                    "ic_settings",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Edit hidden config",
                    buildConfigOverridesSubtitle(),
                    LocketTheme.COLOR_WHITE,
                    () -> trackChildDialog(LocketConfigEditorDialog.showEditor(host, () -> {
                        if (configOverridesSubtitle != null) {
                            configOverridesSubtitle.setText(buildConfigOverridesSubtitle());
                        }
                        showRestartBanner();
                    }))
            );
            View cfgRow = rowFromSubtitle(configOverridesSubtitle);
            diagRows.add(cfgRow);
            registerSearchEntry(
                    cfgRow,
                    null,
                    "tools debug edit hidden config overrides feature flags",
                    "",
                    FilterCategory.TOOLS,
                    () -> !LocketSettings.getConfigOverrides().isEmpty()
            );
        }

        if (LocketSettings.isCacheCleanerPatchApplied()) {
            TextView cacheSub = ui.addActionRow(
                    toolsCard,
                    "ic_delete",
                    LocketTheme.COLOR_WHITE_88,
                    LocketTheme.COLOR_WHITE_08,
                    "Clean thumbnail & cache",
                    "Clear cached thumbnails and temporary media files",
                    LocketTheme.COLOR_WHITE,
                    () -> {
                        final Context appCtx = host.getApplicationContext() != null
                                ? host.getApplicationContext()
                                : host;
                        DIALOG_IO_EXECUTOR.execute(() -> {
                            long freed = LocketCacheCleaner.cleanAll(appCtx);
                            Activity live = getHostActivity();
                            if (live != null) {
                                live.runOnUiThread(() -> {
                                    if (!isHostAlive()) {
                                        return;
                                    }
                                    Toast.makeText(
                                            live,
                                            "Cleaned " + LocketCacheCleaner.formatBytes(freed),
                                            Toast.LENGTH_SHORT
                                    ).show();
                                });
                            }
                        });
                    }
            );
            View cacheRow = rowFromSubtitle(cacheSub);
            diagRows.add(cacheRow);
            registerSearchEntry(cacheRow, null, "tools debug cache cleaner thumbnails clear storage", "", FilterCategory.TOOLS, null);
        }

        logLevelSubtitle = ui.addActionRow(
                toolsCard,
                "ic_settings",
                LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08,
                "Log level",
                logLevelDescription(LocketSettings.getLogLevel()),
                LocketTheme.COLOR_WHITE,
                () -> showLogLevelPicker(host)
        );
        View logLevelRow = rowFromSubtitle(logLevelSubtitle);
        diagRows.add(logLevelRow);
        registerSearchEntry(
                logLevelRow,
                null,
                "tools debug log level minimal normal detailed verbose logging",
                "",
                FilterCategory.TOOLS,
                () -> !LocketLogger.LEVEL_NORMAL.equals(LocketSettings.getLogLevel())
        );

        TextView viewLogsSub = ui.addActionRow(
                toolsCard,
                "ic_bug",
                LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08,
                "View logs",
                "Saved extension messages plus recent native logcat",
                LocketTheme.COLOR_WHITE,
                () -> trackChildDialog(LocketToolsDialogs.showLogs(host))
        );
        View viewLogsRow = rowFromSubtitle(viewLogsSub);
        diagRows.add(viewLogsRow);
        registerSearchEntry(viewLogsRow, null, "tools debug view logs logcat crash diagnostics", "", FilterCategory.TOOLS, null);

        TextView exportLogsSub = ui.addActionRow(
                toolsCard,
                "ic_nav_share",
                LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08,
                "Export logs",
                "Saves a report with native logcat and opens the share sheet",
                LocketTheme.COLOR_WHITE,
                () -> LocketLogger.exportReport(host)
        );
        View exportLogsRow = rowFromSubtitle(exportLogsSub);
        diagRows.add(exportLogsRow);
        registerSearchEntry(exportLogsRow, null, "tools debug export logs share report bug", "", FilterCategory.TOOLS, null);

        logAutoDeleteSubtitle = ui.addActionRow(
                toolsCard,
                "ic_clock",
                LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08,
                "Log auto-delete",
                logAutoDeleteDescription(LocketSettings.getLogAutoDeleteHours()),
                LocketTheme.COLOR_WHITE,
                () -> showLogAutoDeletePicker(host)
        );
        View logAutoDeleteRow = rowFromSubtitle(logAutoDeleteSubtitle);
        diagRows.add(logAutoDeleteRow);
        registerSearchEntry(
                logAutoDeleteRow,
                null,
                "tools debug log auto-delete retention storage cleanup",
                "",
                FilterCategory.TOOLS,
                () -> LocketSettings.getLogAutoDeleteHours() != LocketSettings.DEFAULT_LOG_AUTO_DELETE_HOURS
        );

        cacheAutoDeleteSubtitle = ui.addActionRow(
                toolsCard,
                "ic_clock",
                LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08,
                "Cache auto-delete",
                cacheAutoDeleteDescription(LocketSettings.getCacheAutoDeleteHours()),
                LocketTheme.COLOR_WHITE,
                () -> showCacheAutoDeletePicker(host)
        );
        View cacheAutoDeleteRow = rowFromSubtitle(cacheAutoDeleteSubtitle);
        diagRows.add(cacheAutoDeleteRow);
        registerSearchEntry(
                cacheAutoDeleteRow,
                null,
                "tools debug cache auto-delete temp storage cleanup",
                "",
                FilterCategory.TOOLS,
                () -> LocketSettings.getCacheAutoDeleteHours() != LocketSettings.DEFAULT_CACHE_AUTO_DELETE_HOURS
        );

        if (LocketSettings.MOMENT_DRAFTS.isApplied()) {
            draftAutoDeleteSubtitle = ui.addActionRow(
                    toolsCard,
                    "ic_clock",
                    LocketTheme.COLOR_WHITE_88,
                    LocketTheme.COLOR_WHITE_08,
                    "Drafts auto-delete",
                    draftAutoDeleteDescription(LocketSettings.getDraftAutoDeleteHours()),
                    LocketTheme.COLOR_WHITE,
                    () -> showDraftAutoDeletePicker(host)
            );
            View draftAutoDeleteRow = rowFromSubtitle(draftAutoDeleteSubtitle);
            diagRows.add(draftAutoDeleteRow);
            registerSearchEntry(
                    draftAutoDeleteRow,
                    null,
                    "tools debug drafts auto-delete retention storage cleanup",
                    "",
                    FilterCategory.TOOLS,
                    () -> LocketSettings.getDraftAutoDeleteHours() != LocketSettings.DEFAULT_DRAFT_AUTO_DELETE_HOURS
            );
        }

        View includeAppCacheRow = ui.addToggleRow(
                toolsCard,
                "ic_delete",
                LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08,
                "Include Locket app cache",
                "Also age-prunes Locket's own cache folders while preserving files modified within the last hour.",
                ToggleMode.LIVE,
                LocketSettings.isAutoCleanAppCacheEnabled(),
                enabled -> {
                    LocketSettings.setAutoCleanAppCacheEnabled(host, enabled);
                    refreshStorageUsageSubtitle();
                },
                null
        );
        diagRows.add(includeAppCacheRow);
        registerSearchEntry(
                includeAppCacheRow,
                null,
                "tools debug include locket app cache cleanup storage",
                "",
                FilterCategory.TOOLS,
                LocketSettings::isAutoCleanAppCacheEnabled
        );

        cleanStorageSubtitle = ui.addActionRow(
                toolsCard,
                "ic_delete",
                LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08,
                "Clean logs & cache now",
                "Calculating storage usage\u2026",
                LocketTheme.COLOR_WHITE,
                () -> confirmCleanStorageNow(host)
        );
        View cleanStorageRow = rowFromSubtitle(cleanStorageSubtitle);
        diagRows.add(cleanStorageRow);
        registerSearchEntry(
                cleanStorageRow,
                null,
                "tools debug clean logs cache now storage usage free space",
                "",
                FilterCategory.TOOLS,
                null
        );
        refreshStorageUsageSubtitle();

        subGroups.add(new SubGroup(diagHeader, diagRows));
        registerSection(content, "TOOLS", toolsCard);
    }

    // ------------------------------------------------------------------
    // Section 3: Gold & Appearance
    // ------------------------------------------------------------------

    private void buildGoldAndAppearanceSection(Activity host, LinearLayout content) {
        LinearLayout card = ui.buildCard();

        addFeatureToggle(host, card, LocketSettings.UNLOCK_ALL_GATED, "ic_sparkle", true,
                "Unlock all gated features", ToggleMode.RESTART, FilterCategory.APPEARANCE, "gold flags gates", null);
        addFeatureToggle(host, card, LocketSettings.UNLOCK_GOLD, "ic_crown", true,
                "Unlock Locket Gold", ToggleMode.RESTART, FilterCategory.APPEARANCE, "gold premium subscription", null);
        addFeatureToggle(host, card, LocketSettings.FEATURE_GATES, "ic_sparkle", true,
                "Force feature gates", ToggleMode.RESTART, FilterCategory.APPEARANCE, "gold remote config flags", null);

        if (LocketSettings.GOLD_COLOR.isApplied()) {
            final TextView[] chipRef = new TextView[1];
            TextView chip = ui.addModeChoiceRow(
                    card,
                    "ic_palette",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Gold colour",
                    "Accent colour used for Gold badges and highlights",
                    ToggleMode.RESTART,
                    goldColorLabel(LocketSettings.getGoldColor()),
                    () -> showGoldColorPicker(host, chipRef[0])
            );
            chipRef[0] = chip;
            View row = rowFromChip(chip);
            pauseAffectedRows.add(row);
            registerSearchEntry(
                    row, null, "appearance gold colour color accent theme yellow pink cyan", "",
                    FilterCategory.APPEARANCE,
                    () -> !LocketSettings.STOCK_GOLD_COLOR.equalsIgnoreCase(LocketSettings.getGoldColor())
            );
        }

        addFeatureToggle(host, card, LocketSettings.HIDE_GOLD_BUTTON, "ic_gold_heart", false,
                "Hide Gold subscribe button", ToggleMode.RESTART, FilterCategory.APPEARANCE, "upsell menu clutter", null);
        addFeatureToggle(host, card, LocketSettings.YEAR_OF_HORSE_ICON, "ic_year_of_the_horse_monochrome", true,
                "Year of the Horse icon", ToggleMode.RESTART, FilterCategory.APPEARANCE, "app icon seasonal", null);

        addFeatureToggle(host, card, LocketSettings.OLED_BLACK, "ic_moon_stars", true,
                "Pure black for OLED", ToggleMode.RESTART, FilterCategory.APPEARANCE, "amoled dark theme black", enabled -> {
                    if (enabled) {
                        LocketOledTheme.apply(host);
                    }
                });

        if (LocketSettings.CUSTOM_FONT.isApplied()) {
            customFontValueChip = ui.addModeChoiceRow(
                    card,
                    "ic_font",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Font",
                    "Proxima Soft by default, system family, or custom .ttf / .otf file",
                    ToggleMode.RESTART,
                    currentFontLabel(host),
                    () -> showFontPicker(host)
            );
            View row = rowFromChip(customFontValueChip);
            pauseAffectedRows.add(row);
            registerSearchEntry(
                    row, null, "appearance font typography proxima soft custom ttf otf serif monospace cursive", "",
                    FilterCategory.APPEARANCE,
                    () -> !LocketFonts.FAMILY_DEFAULT.equals(
                            LocketFonts.normalizeFontFamily(LocketSettings.CUSTOM_FONT.get()))
            );
        }

        addFeatureToggle(host, card, LocketSettings.DISABLE_HAPTICS, "ic_flash_small", false,
                "Disable haptic feedback", ToggleMode.LIVE, FilterCategory.APPEARANCE, "vibration tactile feedback",
                enabled -> LocketDisableHaptics.apply(host));
        addFeatureToggle(host, card, LocketSettings.HIGH_REFRESH_RATE, "ic_flash_small", true,
                "High refresh rate (120Hz)", ToggleMode.LIVE, FilterCategory.APPEARANCE, "fps display smooth 90hz 120hz",
                enabled -> LocketHighRefreshRate.apply(host));
        addFeatureToggle(host, card, LocketSettings.HIDE_UI_CLUTTER, "ic_block", false,
                "Hide UI clutter", ToggleMode.RESTART, FilterCategory.APPEARANCE, "upsell prompts friend suggestions", null);
        addFeatureToggle(host, card, LocketSettings.HIDE_TIPS, "ic_block", false,
                "Hide tips & discovery popups", ToggleMode.RESTART, FilterCategory.APPEARANCE, "tooltips qr username tips", null);
        addFeatureToggle(host, card, LocketSettings.FULL_RES_AVATAR, "ic_photo_library", true,
                "Full-res avatar viewer & save", ToggleMode.LIVE, FilterCategory.APPEARANCE, "profile picture long press download", null);

        registerSection(content, "GOLD & APPEARANCE", card);
    }

    // ------------------------------------------------------------------
    // Section 4: Camera & Media
    // ------------------------------------------------------------------

    private void buildCameraSection(Activity host, LinearLayout content) {
        LinearLayout card = ui.buildCard();

        addFeatureToggle(host, card, LocketSettings.QUICK_SNAP, "ic_photo_camera", true,
                "Quick snap (Instant send)", ToggleMode.LIVE, FilterCategory.CAMERA, "shutter immediate send", null);

        if (LocketSettings.isAlwaysOnFlashPatchApplied()) {
            View torchRow = ui.addToggleRow(
                    card,
                    "ic_flash_small",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Always-on flash (hold icon)",
                    LocketSettings.ALWAYS_ON_FLASH.description(),
                    ToggleMode.LIVE,
                    LocketSettings.ALWAYS_ON_FLASH.get(),
                    checked -> {
                        LocketSettings.ALWAYS_ON_FLASH.set(host, checked);
                        updateAlwaysOnFlashGroupState();
                        LocketAlwaysOnFlash.refresh();
                    },
                    null
            );
            pauseAffectedRows.add(torchRow);

            final OptionGroupViews torchGroup = ui.addCollapsibleOptionGroup(card, buildAlwaysOnFlashSummary());
            this.alwaysOnFlashGroup = torchGroup;
            torchGroup.setLazyContentBuilder(() -> {
                final TextView[] delayChip = new TextView[1];
                delayChip[0] = ui.addOptionValueRow(
                        torchGroup.trayContainer,
                        "Hold delay",
                        LocketSettings.TORCH_HOLD_DELAY_MS.get() + " ms",
                        false,
                        () -> showTorchHoldDelayPicker(host, () -> {
                            if (delayChip[0] != null) {
                                delayChip[0].setText(LocketSettings.TORCH_HOLD_DELAY_MS.get() + " ms");
                            }
                            torchGroup.refreshSummary(buildAlwaysOnFlashSummary());
                            LocketAlwaysOnFlash.refresh();
                        })
                );
                ui.addOptionToggleRow(
                        torchGroup.trayContainer,
                        "Auto-off after capture",
                        LocketSettings.TORCH_AUTO_OFF_AFTER_CAPTURE.description(),
                        LocketSettings.TORCH_AUTO_OFF_AFTER_CAPTURE.get(),
                        checked -> {
                            LocketSettings.TORCH_AUTO_OFF_AFTER_CAPTURE.set(host, checked);
                            torchGroup.refreshSummary(buildAlwaysOnFlashSummary());
                            LocketAlwaysOnFlash.refresh();
                        },
                        null
                );
                ui.addOptionToggleRow(
                        torchGroup.trayContainer,
                        "Front camera brightness boost",
                        LocketSettings.TORCH_FRONT_BRIGHTNESS_BOOST.description(),
                        LocketSettings.TORCH_FRONT_BRIGHTNESS_BOOST.get(),
                        checked -> {
                            LocketSettings.TORCH_FRONT_BRIGHTNESS_BOOST.set(host, checked);
                            torchGroup.refreshSummary(buildAlwaysOnFlashSummary());
                            LocketAlwaysOnFlash.refresh();
                        },
                        null
                );
            });
            updateAlwaysOnFlashGroupState();

            registerSearchEntry(
                    torchRow,
                    torchGroup,
                    "camera always on flash hold icon torch led continuous flashlight live",
                    "hold delay 250ms 350ms 500ms 750ms auto-off after capture front camera brightness boost",
                    FilterCategory.CAMERA,
                    () -> isBoolModified(LocketSettings.ALWAYS_ON_FLASH)
                            || LocketSettings.TORCH_HOLD_DELAY_MS.get() != LocketSettings.TORCH_HOLD_DELAY_MS.defaultValue()
                            || isBoolModified(LocketSettings.TORCH_AUTO_OFF_AFTER_CAPTURE)
                            || isBoolModified(LocketSettings.TORCH_FRONT_BRIGHTNESS_BOOST)
            );
        }

        if (LocketSettings.ZOOM_TAP_STOPS.isApplied()) {
            final TextView[] zoomChipRef = new TextView[1];
            TextView zoomChip = ui.addModeChoiceRow(
                    card,
                    "ic_expand_content",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Extended zoom tap stops",
                    "Custom zoom cycle when tapping the viewfinder zoom pill (0.5\u00D7\u201310\u00D7)",
                    ToggleMode.LIVE,
                    formatZoomStopsChip(),
                    () -> showZoomTapStopsPicker(host, zoomChipRef[0])
            );
            zoomChipRef[0] = zoomChip;
            View row = rowFromChip(zoomChip);
            pauseAffectedRows.add(row);
            registerSearchEntry(
                    row, null, "camera extended zoom tap stops 0.5x 1x 2x 3x 5x ultrawide ratio cycle live", "",
                    FilterCategory.CAMERA,
                    () -> !Arrays.asList(0.5f, 1.0f, 2.0f, 3.0f).equals(LocketSettings.getZoomTapStopsList())
            );
        }

        if (LocketSettings.CAMERA_FILM_STYLE.isApplied()) {
            final TextView[] filmChipRef = new TextView[1];
            TextView filmChip = ui.addModeChoiceRow(
                    card,
                    "ic_palette",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Camera film style",
                    "Apply film colour grading to new captures",
                    ToggleMode.LIVE,
                    LocketSettings.CAMERA_FILM_STYLE.description(),
                    () -> showCameraFilmStylePicker(host, filmChipRef[0])
            );
            filmChipRef[0] = filmChip;
            View filmRow = rowFromChip(filmChip);
            pauseAffectedRows.add(filmRow);

            OptionGroupViews filmGroup = ui.addCollapsibleOptionGroup(
                    card,
                    LocketSettings.FILM_BUTTON_ENABLED.get() ? "Viewfinder film button: Shown" : "Viewfinder film button: Hidden"
            );
            pauseAffectedOptionGroups.add(filmGroup);
            filmGroup.setLazyContentBuilder(() -> ui.addOptionToggleRow(
                    filmGroup.trayContainer,
                    "Show film button",
                    LocketSettings.FILM_BUTTON_ENABLED.description(),
                    LocketSettings.FILM_BUTTON_ENABLED.get(),
                    checked -> {
                        LocketSettings.FILM_BUTTON_ENABLED.set(host, checked);
                        filmGroup.refreshSummary(checked ? "Viewfinder film button: Shown" : "Viewfinder film button: Hidden");
                        invalidateFilmTint(host);
                    },
                    null
            ));
            registerSearchEntry(
                    filmRow, filmGroup, "camera film style filter preset color grading", "show film button viewfinder",
                    FilterCategory.CAMERA,
                    () -> !LocketFilmStyle.ORIGINAL_ID.equals(LocketSettings.getCameraFilmStyle())
                            || isBoolModified(LocketSettings.FILM_BUTTON_ENABLED)
            );
        }

        addFeatureToggle(host, card, LocketSettings.VOLUME_ZOOM, "ic_expand_content", false,
                "Volume key zoom", ToggleMode.LIVE, FilterCategory.CAMERA, "volume rocker buttons zoom", null);
        addFeatureToggle(host, card, LocketSettings.ULTRAWIDE_CAMERA, "ic_photo_camera", true,
                "Ultrawide camera", ToggleMode.RESTART, FilterCategory.CAMERA, "0.5x wide lens standalone", null);
        addFeatureToggle(host, card, LocketSettings.BACK_CAMERA, "ic_camera_flip", false,
                "Default to back camera", ToggleMode.RESTART, FilterCategory.CAMERA, "rear lens startup", null);
        addFeatureToggle(host, card, LocketSettings.MIRROR_FRONT, "ic_flip_24", false,
                "Mirror front camera", ToggleMode.RESTART, FilterCategory.CAMERA, "selfie flip horizontal", null);
        addFeatureToggle(host, card, LocketSettings.FAST_CAMERA, "ic_photo_camera", true,
                "Fast camera shutter", ToggleMode.RESTART, FilterCategory.CAMERA, "preview snapshot speed hdr", null);
        addFeatureToggle(host, card, LocketSettings.CAMERA_ROTATION, "ic_camera_flip", false,
                "Camera orientation rotation", ToggleMode.RESTART, FilterCategory.CAMERA, "landscape tilt rotate", null);

        if (LocketSettings.RECORD_VIDEO.isApplied()) {
            View recRow = ui.addToggleRow(
                    card,
                    "ic_videocam",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Record video",
                    LocketSettings.RECORD_VIDEO.description(),
                    ToggleMode.RESTART,
                    LocketSettings.RECORD_VIDEO.get(),
                    checked -> {
                        LocketSettings.RECORD_VIDEO.set(host, checked);
                        LocketMicrophone.refresh();
                    },
                    this::showRestartBanner
            );
            pauseAffectedRows.add(recRow);

            final OptionGroupViews recGroup = ui.addCollapsibleOptionGroup(card, buildRecordVideoSummary());
            pauseAffectedOptionGroups.add(recGroup);
            recGroup.setLazyContentBuilder(() -> {
                final TextView[] bitrateChip = new TextView[1];
                bitrateChip[0] = ui.addOptionValueRow(
                        recGroup.trayContainer,
                        "Video quality (bitrate)",
                        LocketSettings.VIDEO_BITRATE.get() + " kbps",
                        false,
                        () -> showVideoBitratePicker(host, () -> {
                            if (bitrateChip[0] != null) {
                                bitrateChip[0].setText(LocketSettings.VIDEO_BITRATE.get() + " kbps");
                            }
                            recGroup.refreshSummary(buildRecordVideoSummary());
                        })
                );
                final TextView[] maxLenChip = new TextView[1];
                maxLenChip[0] = ui.addOptionValueRow(
                        recGroup.trayContainer,
                        "Max recording time",
                        LocketSettings.MAX_VIDEO_LENGTH_SECONDS.get() + " s",
                        false,
                        () -> showMaxVideoLengthPicker(host, () -> {
                            if (maxLenChip[0] != null) {
                                maxLenChip[0].setText(LocketSettings.MAX_VIDEO_LENGTH_SECONDS.get() + " s");
                            }
                            recGroup.refreshSummary(buildRecordVideoSummary());
                        })
                );
            });
            registerSearchEntry(
                    recRow, recGroup, "camera record video audio duration", "video quality bitrate kbps max recording time seconds length",
                    FilterCategory.CAMERA,
                    () -> isBoolModified(LocketSettings.RECORD_VIDEO)
                            || LocketSettings.VIDEO_BITRATE.get() != LocketSettings.VIDEO_BITRATE.defaultValue()
                            || LocketSettings.MAX_VIDEO_LENGTH_SECONDS.get() != LocketSettings.MAX_VIDEO_LENGTH_SECONDS.defaultValue()
            );
        }

        if (LocketSettings.PHOTO_QUALITY.isApplied()) {
            final TextView[] jpegChipRef = new TextView[1];
            TextView jpegChip = ui.addModeChoiceRow(
                    card,
                    "ic_photo_library",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "JPEG quality",
                    "Full-photo compression quality (50\u2013100%)",
                    ToggleMode.LIVE,
                    LocketSettings.PHOTO_QUALITY.get() + "%",
                    () -> showPhotoQualityPicker(host, jpegChipRef[0])
            );
            jpegChipRef[0] = jpegChip;
            View row = rowFromChip(jpegChip);
            pauseAffectedRows.add(row);
            registerSearchEntry(
                    row, null, "camera jpeg photo quality compression percent", "",
                    FilterCategory.CAMERA,
                    () -> LocketSettings.PHOTO_QUALITY.get() != LocketSettings.PHOTO_QUALITY.defaultValue()
            );
        }

        addFeatureToggle(host, card, LocketSettings.HQ_THUMBNAILS, "ic_photo_library", true,
                "High-quality JPEG thumbnails", ToggleMode.RESTART, FilterCategory.CAMERA, "1440px jpeg webp upload", null);

        if (LocketSettings.VIDEO_NO_CROP.isApplied()) {
            View vncRow = ui.addToggleRow(
                    card,
                    "ic_videocam",
                    LocketTheme.COLOR_WHITE_88,
                    LocketTheme.COLOR_WHITE_08,
                    "Fit videos uncropped",
                    LocketSettings.VIDEO_NO_CROP.description(),
                    ToggleMode.LIVE,
                    LocketSettings.VIDEO_NO_CROP.get(),
                    checked -> LocketSettings.VIDEO_NO_CROP.set(host, checked),
                    null
            );
            pauseAffectedRows.add(vncRow);
            final OptionGroupViews vncGroup = ui.addCollapsibleOptionGroup(card, "Video size: " + formatVideoSizeChip());
            pauseAffectedOptionGroups.add(vncGroup);
            vncGroup.setLazyContentBuilder(() -> {
                final TextView[] sizeChip = new TextView[1];
                sizeChip[0] = ui.addOptionValueRow(
                        vncGroup.trayContainer,
                        "Video size",
                        formatVideoSizeChip(),
                        false,
                        () -> showVideoSizePicker(host, () -> {
                            String label = formatVideoSizeChip();
                            if (sizeChip[0] != null) {
                                sizeChip[0].setText(label);
                            }
                            vncGroup.refreshSummary("Video size: " + label);
                        })
                );
            });
            registerSearchEntry(
                    vncRow, vncGroup, "camera fit videos uncropped no crop square", "video size resolution 720 576 480 auto",
                    FilterCategory.CAMERA,
                    () -> isBoolModified(LocketSettings.VIDEO_NO_CROP)
                            || !LocketSettings.VIDEO_SIZE.get().equals(LocketSettings.VIDEO_SIZE.defaultValue())
            );
        }

        addFeatureToggle(host, card, LocketSettings.PHOTO_NO_CROP, "ic_photo_library", false,
                "Fit photos uncropped", ToggleMode.LIVE, FilterCategory.CAMERA, "no crop gallery portrait landscape blur", null);
        addFeatureToggle(host, card, LocketSettings.MOTION_PHOTO_VIDEO, "ic_videocam", false,
                "Upload motion photos as videos", ToggleMode.LIVE, FilterCategory.CAMERA, "live photo embedded video", null);
        addFeatureToggle(host, card, LocketSettings.CAMERA_TIMER_ENABLED, "ic_timer", false,
                "Camera timer", ToggleMode.LIVE, FilterCategory.CAMERA, "self timer countdown shutter 3s 5s 10s",
                enabled -> LocketTimer.refresh(host));
        addFeatureToggle(host, card, LocketSettings.KEEP_SCREEN_AWAKE, "ic_brightness", false,
                "Keep screen awake", ToggleMode.LIVE, FilterCategory.CAMERA, "screen on sleep timeout",
                enabled -> LocketKeepAwake.apply(host));
        addFeatureToggle(host, card, LocketSettings.CAMERA_BRIGHTNESS_BOOST, "ic_brightness", true,
                "Camera brightness boost", ToggleMode.LIVE, FilterCategory.CAMERA, "full brightness viewfinder",
                enabled -> LocketBrightnessBoost.apply(host));
        addFeatureToggle(host, card, LocketSettings.CAMERA_GRID_OVERLAY, "ic_grid", false,
                "Camera grid overlay", ToggleMode.LIVE, FilterCategory.CAMERA, "rule of thirds composition grid",
                enabled -> LocketGridOverlay.apply(host));
        addFeatureToggle(host, card, LocketSettings.FLASHLIGHT, "ic_flash_small", true,
                "Flashlight", ToggleMode.LIVE, FilterCategory.CAMERA, "led torch light",
                enabled -> LocketFlashlight.apply(host));
        addFeatureToggle(host, card, LocketSettings.REMOVE_SHARE_WATERMARKS, "ic_locket_watermark", false,
                "Remove share watermarks", ToggleMode.LIVE, FilterCategory.CAMERA, "strip watermark share clean", null);
        addFeatureToggle(host, card, LocketSettings.AUTO_SAVE_SENT, "ic_save", true,
                "Auto-save sent moments", ToggleMode.LIVE, FilterCategory.CAMERA, "dcim locket sent photos", null);

        if (LocketSettings.MOMENT_DRAFTS.isApplied()) {
            View draftsRow = ui.addToggleRow(
                    card,
                    "ic_draft",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Moment drafts",
                    LocketSettings.MOMENT_DRAFTS.description(),
                    ToggleMode.LIVE,
                    LocketSettings.MOMENT_DRAFTS.get(),
                    checked -> {
                        LocketSettings.MOMENT_DRAFTS.set(host, checked);
                        LocketDraftOverlay.refresh(host);
                    },
                    null
            );
            pauseAffectedRows.add(draftsRow);
            final OptionGroupViews draftsGroup = ui.addCollapsibleOptionGroup(
                    card,
                    LocketSettings.MOMENT_DRAFTS_SHOW_PILL.get() ? "Floating pill: Shown" : "Floating pill: Hidden"
            );
            pauseAffectedOptionGroups.add(draftsGroup);
            draftsGroup.setLazyContentBuilder(() -> {
                ui.addOptionToggleRow(
                        draftsGroup.trayContainer,
                        "Show floating draft pill",
                        LocketSettings.MOMENT_DRAFTS_SHOW_PILL.description(),
                        LocketSettings.MOMENT_DRAFTS_SHOW_PILL.get(),
                        checked -> {
                            LocketSettings.MOMENT_DRAFTS_SHOW_PILL.set(host, checked);
                            draftsGroup.refreshSummary(checked ? "Floating pill: Shown" : "Floating pill: Hidden");
                            LocketDraftOverlay.refresh(host);
                        },
                        null
                );
                savedDraftsOptionChip = ui.addOptionValueRow(
                        draftsGroup.trayContainer,
                        "Saved drafts",
                        "Open",
                        false,
                        () -> trackChildDialog(LocketDraftDialog.show(host, () -> {
                            refreshDynamicSubtitlesAsync();
                            LocketDraftOverlay.refresh(host);
                        }))
                );
                refreshDynamicSubtitlesAsync();
            });
            registerSearchEntry(
                    draftsRow, draftsGroup, "camera moment drafts save later", "show floating draft pill saved drafts",
                    FilterCategory.CAMERA,
                    () -> isBoolModified(LocketSettings.MOMENT_DRAFTS)
                            || isBoolModified(LocketSettings.MOMENT_DRAFTS_SHOW_PILL)
            );
        }

        registerSection(content, "CAMERA & MEDIA", card);
    }

    // ------------------------------------------------------------------
    // Section 5: Captions & Chat
    // ------------------------------------------------------------------

    private void buildCaptionsAndChatSection(Activity host, LinearLayout content) {
        LinearLayout card = ui.buildCard();

        addFeatureToggle(host, card, LocketSettings.UNLOCK_ALL_OVERLAYS, "ic_music_note", true,
                "Unlock all caption overlays", ToggleMode.RESTART, FilterCategory.CAPTIONS, "polls weather location review streak star sign", null);

        if (LocketSettings.CUSTOM_CAPTIONS_STUDIO.isApplied()) {
            View capRow = ui.addToggleRow(
                    card,
                    "ic_text",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Custom captions studio",
                    LocketSettings.CUSTOM_CAPTIONS_STUDIO.description(),
                    ToggleMode.LIVE,
                    LocketSettings.CUSTOM_CAPTIONS_STUDIO.get(),
                    checked -> {
                        LocketSettings.CUSTOM_CAPTIONS_STUDIO.set(host, checked);
                        LocketPreferences.flush(host);
                        LocketCaptionPresets.pushLiveCustomCaptions();
                    },
                    null
            );
            customCaptionsSwitch = LocketSheetComponents.findToggleView(capRow);
            pauseAffectedRows.add(capRow);
            OptionGroupViews capGroup = ui.addCollapsibleOptionGroup(card, buildCustomCaptionsChipLabel());
            this.customCaptionsOptionGroup = capGroup;
            pauseAffectedOptionGroups.add(capGroup);
            capGroup.setLazyContentBuilder(() -> customCaptionsOptionChip = ui.addOptionValueRow(
                    capGroup.trayContainer,
                    "Open Custom Captions Studio",
                    buildCustomCaptionsChipLabel(),
                    false,
                    () -> trackChildDialog(LocketCustomCaptionsDialog.show(host, this::onCustomCaptionsChanged))
            ));
            registerSearchEntry(
                    capRow, capGroup, "captions custom captions studio gradient emoji", "open custom captions studio cards",
                    FilterCategory.CAPTIONS,
                    () -> isBoolModified(LocketSettings.CUSTOM_CAPTIONS_STUDIO)
                            || !LocketSettings.CUSTOM_CAPTIONS_SPEC.get().isEmpty()
            );
        }

        addFeatureToggle(host, card, LocketSettings.UNSEND_MESSAGE, "ic_delete", true,
                "Unsend message", ToggleMode.RESTART, FilterCategory.CAPTIONS, "chat undo send dm 24h", null);

        if (LocketSettings.DEFAULT_REACTION.isApplied()) {
            final TextView[] reactChipRef = new TextView[1];
            TextView reactChip = ui.addModeChoiceRow(
                    card,
                    "ic_heart",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Default reaction",
                    "Primary reaction emoji shown first",
                    ToggleMode.RESTART,
                    LocketSettings.DEFAULT_REACTION.description(),
                    () -> showDefaultReactionPicker(host, reactChipRef[0])
            );
            reactChipRef[0] = reactChip;
            View row = rowFromChip(reactChip);
            pauseAffectedRows.add(row);
            registerSearchEntry(
                    row, null, "chat default reaction emoji heart fire", "",
                    FilterCategory.CAPTIONS,
                    () -> !LocketSettings.DEFAULT_REACTION.get().isEmpty()
            );
        }

        if (LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.isApplied()) {
            View qrRow = ui.addToggleRow(
                    card,
                    "ic_heart",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Custom quick reactions",
                    LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.description(),
                    ToggleMode.RESTART,
                    LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.get(),
                    checked -> LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.set(host, checked),
                    this::showRestartBanner
            );
            customQuickReactionsSwitch = LocketSheetComponents.findToggleView(qrRow);
            pauseAffectedRows.add(qrRow);
            final OptionGroupViews qrGroup = ui.addCollapsibleOptionGroup(card, formatQuickReactionsSummary());
            pauseAffectedOptionGroups.add(qrGroup);
            qrGroup.setLazyContentBuilder(() -> {
                final TextView[] emojiPreview = new TextView[1];
                emojiPreview[0] = ui.addOptionValueRow(
                        qrGroup.trayContainer,
                        "Reaction emojis",
                        formatQuickReactionsSummary(),
                        true,
                        () -> showCustomQuickReactionsPicker(host, () -> {
                            String summary = formatQuickReactionsSummary();
                            if (emojiPreview[0] != null) {
                                emojiPreview[0].setText(summary);
                            }
                            qrGroup.refreshSummary(summary);
                        })
                );
            });
            registerSearchEntry(
                    qrRow, qrGroup, "chat custom quick reactions emoji row", "reaction emojis bar",
                    FilterCategory.CAPTIONS,
                    () -> isBoolModified(LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED)
                            || !LocketSettings.getCustomQuickReactionsList().isEmpty()
            );
        }

        registerSection(content, "CAPTIONS & CHAT", card);
    }

    // ------------------------------------------------------------------
    // Section 6: History, Bookmarks & VIP Auto-Save
    // ------------------------------------------------------------------

    private void buildHistoryAndVipSection(Activity host, LinearLayout content) {
        LinearLayout card = ui.buildCard();

        if (LocketSettings.HISTORY_SEARCH_BOOKMARKS.isApplied()) {
            View hsbRow = ui.addToggleRow(
                    card,
                    "ic_bookmark",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "History search & Bookmarks Vault",
                    LocketSettings.HISTORY_SEARCH_BOOKMARKS.description(),
                    ToggleMode.LIVE,
                    LocketSettings.HISTORY_SEARCH_BOOKMARKS.get(),
                    checked -> {
                        LocketSettings.HISTORY_SEARCH_BOOKMARKS.set(host, checked);
                        LocketQuickActionPill.refresh();
                    },
                    null
            );
            pauseAffectedRows.add(hsbRow);
            OptionGroupViews hsbGroup = ui.addCollapsibleOptionGroup(card, "Search & Filter \u00B7 Bookmarks Vault");
            pauseAffectedOptionGroups.add(hsbGroup);
            hsbGroup.setLazyContentBuilder(() -> {
                historyFilterOptionChip = ui.addOptionValueRow(
                        hsbGroup.trayContainer,
                        "Search & Filter History",
                        LocketHistoryFilterDialog.getActiveFilterSummary(),
                        false,
                        () -> trackChildDialog(LocketHistoryFilterDialog.show(host, () -> {
                            syncHistoryFilterUi();
                            LocketQuickActionPill.refresh();
                        }))
                );
                bookmarksOptionChip = ui.addOptionValueRow(
                        hsbGroup.trayContainer,
                        "Bookmarks Vault",
                        "Open",
                        false,
                        () -> trackChildDialog(LocketBookmarksDialog.show(host, () -> {
                            refreshDynamicSubtitlesAsync();
                            LocketQuickActionPill.refresh();
                        }))
                );
                refreshDynamicSubtitlesAsync();
            });
            registerSearchEntry(
                    hsbRow, hsbGroup, "history search filter bookmarks vault favorites offline", "search filter history bookmarks vault saved",
                    FilterCategory.PRIVACY,
                    () -> isBoolModified(LocketSettings.HISTORY_SEARCH_BOOKMARKS)
                            || LocketHistoryFilterDialog.isFilterActive()
            );
        }

        if (LocketSettings.VIP_AUTO_SAVE.isApplied()) {
            View vipRow = ui.addToggleRow(
                    card,
                    "ic_star",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "VIP Auto-Save",
                    LocketSettings.VIP_AUTO_SAVE.description(),
                    ToggleMode.LIVE,
                    LocketSettings.VIP_AUTO_SAVE.get(),
                    checked -> {
                        LocketSettings.VIP_AUTO_SAVE.set(host, checked);
                        syncVipFolderUi();
                        LocketQuickActionPill.refresh();
                    },
                    null
            );
            pauseAffectedRows.add(vipRow);
            vipAutoSaveSwitch = LocketSheetComponents.findToggleView(vipRow);

            final OptionGroupViews vipGroup = ui.addCollapsibleOptionGroup(
                    card,
                    "Folder: " + buildVipFolderPreviewNow()
            );
            this.vipOptionGroup = vipGroup;
            pauseAffectedOptionGroups.add(vipGroup);
            vipGroup.setLazyContentBuilder(() -> {
                vipFolderOptionChip = ui.addOptionValueRow(
                        vipGroup.trayContainer,
                        "Save base folder",
                        LocketSettings.VIP_SAVE_BASE_DIR.description(),
                        false,
                        () -> showVipFolderPicker(host)
                );
                View ppRow = ui.addOptionToggleRow(
                        vipGroup.trayContainer,
                        "Per-person subfolder",
                        "Save into " + buildVipFolderPreviewNow(),
                        LocketSettings.VIP_PER_PERSON_SUBFOLDER.get(),
                        checked -> {
                            LocketSettings.VIP_PER_PERSON_SUBFOLDER.set(host, checked);
                            syncVipFolderUi();
                        },
                        null
                );
                vipPerPersonSwitch = LocketSheetComponents.findToggleView(ppRow);
                vipPerPersonSubtitle = LocketSheetComponents.findSubtitleView(ppRow);
                ui.addOptionValueRow(
                        vipGroup.trayContainer,
                        "Manage VIP friends",
                        "Manage",
                        false,
                        () -> trackChildDialog(LocketVipDialog.show(host, () -> {
                            syncVipFolderUi();
                            LocketQuickActionPill.refresh();
                        }))
                );
            });
            registerSearchEntry(
                    vipRow, vipGroup, "history vip auto-save friends archive incoming moments",
                    "save base folder pictures image dcim locket per-person subfolder manage vip friends",
                    FilterCategory.PRIVACY,
                    () -> isBoolModified(LocketSettings.VIP_AUTO_SAVE)
                            || isBoolModified(LocketSettings.VIP_PER_PERSON_SUBFOLDER)
                            || !"Pictures/Locket".equals(LocketSettings.VIP_SAVE_BASE_DIR.get())
            );
        }

        addFeatureToggle(host, card, LocketSettings.MONTHLY_REWIND, "ic_videocam", true,
                "Monthly Rewind 24/7", ToggleMode.RESTART, FilterCategory.PRIVACY, "history recap monthly", null);
        addFeatureToggle(host, card, LocketSettings.CATCH_UP_DECK, "ic_sparkle", false,
                "Unlock Catch Up deck", ToggleMode.RESTART, FilterCategory.PRIVACY, "history missed swipe deck", null);
        addFeatureToggle(host, card, LocketSettings.HISTORY_CACHE_BOOST, "ic_flash_small", false,
                "Larger History cache & pages", ToggleMode.RESTART, FilterCategory.PRIVACY, "history 48 moments journal cache", null);
        addFeatureToggle(host, card, LocketSettings.ALL_SHARE_DESTINATIONS, "ic_nav_share", false,
                "All History share destinations", ToggleMode.RESTART, FilterCategory.PRIVACY, "whatsapp telegram messenger zalo instagram", null);

        registerSection(content, "HISTORY & VIP", card);
    }

    // ------------------------------------------------------------------
    // Section 7: Friends & Network
    // ------------------------------------------------------------------

    private void buildFriendsAndNetworkSection(Activity host, LinearLayout content) {
        LinearLayout card = ui.buildCard();

        addFeatureToggle(host, card, LocketSettings.UNLOCK_SOCIAL, "ic_people", true,
                "Unlock Groups, Rollcall & Birthday", ToggleMode.RESTART, FilterCategory.PRIVACY, "friends groups rollcall birthday frame", null);
        addFeatureToggle(host, card, LocketSettings.QR_SCANNER, "ic_qr_code", true,
                "QR code scanner", ToggleMode.RESTART, FilterCategory.CAMERA, "friends profile qr scan", null);
        addFeatureToggle(host, card, LocketSettings.RAISE_FRIEND_LIMIT, "ic_people", false,
                "Raise friend limit", ToggleMode.RESTART, FilterCategory.PRIVACY, "friends cap 20 1000", null);
        addFeatureToggle(host, card, LocketSettings.USERNAME_SUGGESTIONS, "ic_person", false,
                "Username suggestions", ToggleMode.RESTART, FilterCategory.PRIVACY, "friends handle claim", null);
        addFeatureToggle(host, card, LocketSettings.FOF_SUGGESTIONS, "ic_people", false,
                "Friends-of-friends suggestions", ToggleMode.RESTART, FilterCategory.PRIVACY, "mutual friends add", null);
        addFeatureToggle(host, card, LocketSettings.FRESHER_CACHE, "ic_refresh", false,
                "Fresher friend & profile cache", ToggleMode.RESTART, FilterCategory.SYSTEM, "network cache refresh 1 hour", null);
        addFeatureToggle(host, card, LocketSettings.GROUPS_HEARTBEAT, "ic_flash_small", false,
                "Groups heartbeat (data saver)", ToggleMode.RESTART, FilterCategory.SYSTEM, "network websocket 5 minutes battery", null);
        addFeatureToggle(host, card, LocketSettings.DATA_SAVER, "ic_flash_small", false,
                "Data saver (lower image quality)", ToggleMode.RESTART, FilterCategory.SYSTEM, "network mobile data upload size", null);

        if (LocketSettings.FRIEND_NICKNAMES_ENABLED.isApplied()) {
            View nickRow = ui.addToggleRow(
                    card,
                    "ic_text",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Custom friend nicknames",
                    LocketSettings.FRIEND_NICKNAMES_ENABLED.description(),
                    ToggleMode.LIVE,
                    LocketSettings.FRIEND_NICKNAMES_ENABLED.get(),
                    checked -> LocketSettings.FRIEND_NICKNAMES_ENABLED.set(host, checked),
                    null
            );
            pauseAffectedRows.add(nickRow);
            OptionGroupViews nickGroup = ui.addCollapsibleOptionGroup(card, "Manage custom friend nicknames");
            pauseAffectedOptionGroups.add(nickGroup);
            nickGroup.setLazyContentBuilder(() -> ui.addOptionValueRow(
                    nickGroup.trayContainer,
                    "Manage friend nicknames",
                    "Edit",
                    false,
                    () -> showFriendNicknamesSheet(host)
            ));
            registerSearchEntry(
                    nickRow, nickGroup, "friends custom nicknames rename display name", "manage friend nicknames",
                    FilterCategory.PRIVACY,
                    () -> isBoolModified(LocketSettings.FRIEND_NICKNAMES_ENABLED)
                            || !"{}".equals(LocketSettings.getFriendNicknamesJson())
            );
        }

        if (LocketSettings.FRIEND_LAST_SEND_ENABLED.isApplied()) {
            View lastSendRow = ui.addToggleRow(
                    card,
                    "ic_clock",
                    LocketTheme.COLOR_WHITE_88,
                    LocketTheme.COLOR_WHITE_08,
                    "Friend last locket timestamp",
                    LocketSettings.FRIEND_LAST_SEND_ENABLED.description(),
                    ToggleMode.LIVE,
                    LocketSettings.FRIEND_LAST_SEND_ENABLED.get(),
                    checked -> LocketSettings.FRIEND_LAST_SEND_ENABLED.set(host, checked),
                    null
            );
            pauseAffectedRows.add(lastSendRow);
            OptionGroupViews lastSendGroup = ui.addCollapsibleOptionGroup(card, "View recent friend send timestamps");
            pauseAffectedOptionGroups.add(lastSendGroup);
            lastSendGroup.setLazyContentBuilder(() -> ui.addOptionValueRow(
                    lastSendGroup.trayContainer,
                    "Friend last locket sent",
                    "View",
                    false,
                    () -> showFriendLastSendSheet(host)
            ));
            registerSearchEntry(
                    lastSendRow, lastSendGroup, "friends last locket timestamp date relative time", "friend last locket sent",
                    FilterCategory.PRIVACY,
                    () -> isBoolModified(LocketSettings.FRIEND_LAST_SEND_ENABLED)
            );
        }

        registerSection(content, "FRIENDS & NETWORK", card);
    }

    // ------------------------------------------------------------------
    // Section 8: Privacy & Spoofers
    // ------------------------------------------------------------------

    private void buildPrivacyAndSpoofersSection(Activity host, LinearLayout content) {
        LinearLayout card = ui.buildCard();

        addFeatureToggle(host, card, LocketSettings.GHOST_LOCKETS, "ic_eye_slash", true,
                "Ghost mode for Lockets", ToggleMode.LIVE, FilterCategory.PRIVACY, "viewed receipts silent view ghost lockets",
                enabled -> {
                    LocketPreferences.flush(host);
                    LocketQuickActionPill.refresh();
                    LocketGhostMode.install(host);
                });
        addFeatureToggle(host, card, LocketSettings.GHOST_CHAT, "ic_eye_slash", true,
                "Ghost mode for chat", ToggleMode.LIVE, FilterCategory.PRIVACY, "read receipts dm unseen ghost chat",
                enabled -> {
                    LocketPreferences.flush(host);
                    LocketQuickActionPill.refresh();
                    LocketGhostMode.install(host);
                });
        if (LocketSettings.GHOST_LOCKETS.isApplied() || LocketSettings.GHOST_CHAT.isApplied()) {
            View ghostIconRow = ui.addToggleRow(
                    card,
                    "ic_eye",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Show Mark as Viewed / Read icon",
                    LocketSettings.GHOST_SHOW_MARK_ICON.description(),
                    ToggleMode.LIVE,
                    LocketSettings.GHOST_SHOW_MARK_ICON.get(),
                    checked -> {
                        LocketSettings.GHOST_SHOW_MARK_ICON.set(host, checked);
                        LocketPreferences.flush(host);
                        LocketQuickActionPill.refresh();
                        LocketGhostMode.install(host);
                    },
                    null
            );
            pauseAffectedRows.add(ghostIconRow);
            registerSearchEntry(
                    ghostIconRow,
                    null,
                    "privacy ghost mode show mark as viewed read eye icon button live",
                    "",
                    FilterCategory.PRIVACY,
                    () -> isBoolModified(LocketSettings.GHOST_SHOW_MARK_ICON)
            );
        }
        addFeatureToggle(host, card, LocketSettings.EXIF_SCRUBBER, "ic_shield_verified", true,
                "Strip upload metadata", ToggleMode.LIVE, FilterCategory.PRIVACY, "exif gps scrubber jpeg mp4", null);

        if (LocketSettings.LOCATION_SPOOF_ENABLED.isApplied()) {
            View locRow = ui.addToggleRow(
                    card,
                    "ic_location",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Spoof location",
                    LocketSettings.LOCATION_SPOOF_ENABLED.description(),
                    ToggleMode.RESTART,
                    LocketSettings.LOCATION_SPOOF_ENABLED.get(),
                    checked -> {
                        LocketSettings.LOCATION_SPOOF_ENABLED.set(host, checked);
                        syncSpoofSubtitles();
                    },
                    this::showRestartBanner
            );
            locationSpoofSwitch = LocketSheetComponents.findToggleView(locRow);
            pauseAffectedRows.add(locRow);
            OptionGroupViews locGroup = ui.addCollapsibleOptionGroup(card, buildLocationSpoofChip());
            pauseAffectedOptionGroups.add(locGroup);
            locGroup.setLazyContentBuilder(() -> locationSpoofOptionChip = ui.addOptionValueRow(
                    locGroup.trayContainer,
                    "Spoof coordinates",
                    buildLocationSpoofChip(),
                    false,
                    () -> trackChildDialog(LocketSpoofDialogs.showLocationSpoofer(host, () -> {
                        syncSpoofSubtitles();
                        showRestartBanner();
                    }))
            ));
            liveRefreshCallbacks.add(() -> locGroup.refreshSummary(buildLocationSpoofChip()));
            registerSearchEntry(
                    locRow, locGroup, "privacy spoof location coordinates weather city", "spoof coordinates latitude longitude",
                    FilterCategory.PRIVACY,
                    () -> isBoolModified(LocketSettings.LOCATION_SPOOF_ENABLED) || LocketSettings.hasSpoofCoordinates()
            );
        }

        if (LocketSettings.STREAK_SPOOF_ENABLED.isApplied()) {
            View strRow = ui.addToggleRow(
                    card,
                    "ic_flame",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Spoof streak",
                    LocketSettings.STREAK_SPOOF_ENABLED.description(),
                    ToggleMode.LIVE,
                    LocketSettings.STREAK_SPOOF_ENABLED.get(),
                    checked -> {
                        LocketSettings.STREAK_SPOOF_ENABLED.set(host, checked);
                        syncSpoofSubtitles();
                    },
                    null
            );
            streakSpoofSwitch = LocketSheetComponents.findToggleView(strRow);
            pauseAffectedRows.add(strRow);
            OptionGroupViews strGroup = ui.addCollapsibleOptionGroup(card, LocketSettings.STREAK_SPOOF_DAYS.description());
            pauseAffectedOptionGroups.add(strGroup);
            strGroup.setLazyContentBuilder(() -> streakSpoofOptionChip = ui.addOptionValueRow(
                    strGroup.trayContainer,
                    "Streak days",
                    LocketSettings.STREAK_SPOOF_DAYS.description(),
                    false,
                    () -> trackChildDialog(LocketSpoofDialogs.showStreakSpoofer(host, this::syncSpoofSubtitles))
            ));
            liveRefreshCallbacks.add(() -> strGroup.refreshSummary(LocketSettings.STREAK_SPOOF_DAYS.description()));
            registerSearchEntry(
                    strRow, strGroup, "privacy spoof streak count flame", "streak days",
                    FilterCategory.PRIVACY,
                    () -> isBoolModified(LocketSettings.STREAK_SPOOF_ENABLED) || LocketSettings.STREAK_SPOOF_DAYS.get() > 0
            );
        }

        if (LocketSettings.TIME_SPOOF_ENABLED.isApplied()) {
            View timeRow = ui.addToggleRow(
                    card,
                    "ic_clock",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Spoof time",
                    LocketSettings.TIME_SPOOF_ENABLED.description(),
                    ToggleMode.RESTART,
                    LocketSettings.TIME_SPOOF_ENABLED.get(),
                    checked -> {
                        LocketSettings.TIME_SPOOF_ENABLED.set(host, checked);
                        syncSpoofSubtitles();
                    },
                    this::showRestartBanner
            );
            timeSpoofSwitch = LocketSheetComponents.findToggleView(timeRow);
            pauseAffectedRows.add(timeRow);
            OptionGroupViews timeGroup = ui.addCollapsibleOptionGroup(card, LocketSettings.TIME_SPOOF_MILLIS.description());
            pauseAffectedOptionGroups.add(timeGroup);
            timeGroup.setLazyContentBuilder(() -> timeSpoofOptionChip = ui.addOptionValueRow(
                    timeGroup.trayContainer,
                    "Spoofed time",
                    LocketSettings.TIME_SPOOF_MILLIS.description(),
                    false,
                    () -> trackChildDialog(LocketSpoofDialogs.showTimeSpoofer(host, () -> {
                        syncSpoofSubtitles();
                        showRestartBanner();
                    }))
            ));
            liveRefreshCallbacks.add(() -> timeGroup.refreshSummary(LocketSettings.TIME_SPOOF_MILLIS.description()));
            registerSearchEntry(
                    timeRow, timeGroup, "privacy spoof time clock date", "spoofed time timestamp",
                    FilterCategory.PRIVACY,
                    () -> isBoolModified(LocketSettings.TIME_SPOOF_ENABLED) || LocketSettings.TIME_SPOOF_MILLIS.get() > 0L
            );
        }

        addFeatureToggle(host, card, LocketSettings.HIDE_ACCOUNT_DETAILS, "ic_shield_locked", false,
                "Hide email & phone in settings", ToggleMode.LIVE, FilterCategory.PRIVACY, "account privacy cover email phone",
                enabled -> LocketAccountPrivacy.invalidate(host));
        addFeatureToggle(host, card, LocketSettings.SCREENSHOT_PRIVACY, "ic_no_photography", false,
                "Screenshot privacy", ToggleMode.LIVE, FilterCategory.PRIVACY, "screen recording capture secure flag",
                enabled -> LocketScreenshotPrivacy.apply(host));
        addFeatureToggle(host, card, LocketSettings.HIDE_FROM_RECENTS, "ic_eye_slash", false,
                "Hide Locket in recents", ToggleMode.LIVE, FilterCategory.PRIVACY, "app switcher overview blank",
                enabled -> LocketHideFromRecents.apply(host));

        if (LocketSettings.BIOMETRIC_LOCK.isApplied()) {
            View bioRow = ui.addToggleRow(
                    card,
                    "ic_shield_locked",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "App biometric lock",
                    LocketSettings.BIOMETRIC_LOCK.description(),
                    ToggleMode.LIVE,
                    LocketSettings.BIOMETRIC_LOCK.get(),
                    checked -> LocketSettings.BIOMETRIC_LOCK.set(host, checked),
                    null
            );
            pauseAffectedRows.add(bioRow);
            OptionGroupViews bioGroup = ui.addCollapsibleOptionGroup(
                    card, "Lock timeout: " + LocketSettings.BIOMETRIC_TIMEOUT.description());
            pauseAffectedOptionGroups.add(bioGroup);
            bioGroup.setLazyContentBuilder(() -> {
                final TextView[] timeoutChip = new TextView[1];
                timeoutChip[0] = ui.addOptionValueRow(
                        bioGroup.trayContainer,
                        "Lock timeout",
                        LocketSettings.BIOMETRIC_TIMEOUT.description(),
                        false,
                        () -> showBiometricTimeoutPicker(host, () -> {
                            String d = LocketSettings.BIOMETRIC_TIMEOUT.description();
                            if (timeoutChip[0] != null) {
                                timeoutChip[0].setText(d);
                            }
                            bioGroup.refreshSummary("Lock timeout: " + d);
                        })
                );
            });
            registerSearchEntry(
                    bioRow, bioGroup, "privacy app biometric lock fingerprint face pin", "lock timeout seconds minutes",
                    FilterCategory.PRIVACY,
                    () -> isBoolModified(LocketSettings.BIOMETRIC_LOCK)
                            || LocketSettings.BIOMETRIC_TIMEOUT.get() != LocketSettings.BIOMETRIC_TIMEOUT.defaultValue()
            );
        }

        addFeatureToggle(host, card, LocketSettings.NOTIFICATION_SHIELD, "ic_shield_locked", true,
                "Notification privacy shield", ToggleMode.LIVE, FilterCategory.PRIVACY, "silence push preview hide", null);
        addFeatureToggle(host, card, LocketSettings.DISABLE_HISTORY_ADS, "ic_block", false,
                "Disable History ads", ToggleMode.RESTART, FilterCategory.PRIVACY, "sponsored cards remove ads", null);
        addFeatureToggle(host, card, LocketSettings.DISABLE_TELEMETRY, "ic_shield_verified", false,
                "Disable telemetry", ToggleMode.LIVE, FilterCategory.PRIVACY, "analytics firebase sentry appsflyer amplitude",
                disabled -> LocketTelemetry.apply(host));
        addFeatureToggle(host, card, LocketSettings.STREAK_SILENCER, "ic_mute", false,
                "Streak & nudge silencer", ToggleMode.RESTART, FilterCategory.PRIVACY, "daily streak reminder silence", null);
        addFeatureToggle(host, card, LocketSettings.DAILY_REMINDER_SILENCER, "ic_mute", false,
                "Disable daily reminders", ToggleMode.RESTART, FilterCategory.PRIVACY, "notifications silence daily", null);
        addFeatureToggle(host, card, LocketSettings.STORE_REVIEW_SILENCER, "ic_mute", false,
                "Disable store review prompts", ToggleMode.RESTART, FilterCategory.PRIVACY, "play store rating popup", null);
        addFeatureToggle(host, card, LocketSettings.HIDE_REFERRAL_POPUPS, "ic_block", false,
                "Hide rewarded referral popups", ToggleMode.RESTART, FilterCategory.PRIVACY, "invite referral prompt", null);
        addFeatureToggle(host, card, LocketSettings.HIDE_BIRTHDAY_PROMPT, "ic_block", false,
                "Hide birthday prompt", ToggleMode.LIVE, FilterCategory.PRIVACY,
                "birthday modal bottom sheet popup nag celebrate", null);
        addFeatureToggle(host, card, LocketSettings.PRIVACY_CHOICES, "ic_shield_verified", false,
                "Privacy Choices setting", ToggleMode.RESTART, FilterCategory.PRIVACY, "gdpr consent choices", null);
        addFeatureToggle(host, card, LocketSettings.ACCOUNT_DATA_EXPORT, "ic_save", false,
                "Account data export", ToggleMode.RESTART, FilterCategory.PRIVACY, "download data gdpr export", null);
        addFeatureToggle(host, card, LocketSettings.BYPASS_RECAPTCHA, "ic_shield_verified", false,
                "Bypass reCAPTCHA gates", ToggleMode.RESTART, FilterCategory.PRIVACY, "captcha verification skip", null);
        addFeatureToggle(host, card, LocketSettings.UPLOAD_FAILURE_NOTIFICATIONS, "ic_info", false,
                "Upload failure notifications", ToggleMode.RESTART, FilterCategory.PRIVACY, "moment upload failed alert", null);

        registerSection(content, "PRIVACY & SPOOFERS", card);
    }

    // ------------------------------------------------------------------
    // Section 9: Widget & System
    // ------------------------------------------------------------------

    private void buildWidgetAndSystemSection(Activity host, LinearLayout content) {
        LinearLayout card = ui.buildCard();

        if (LocketSettings.WIDGET_REFRESH_MINUTES.isApplied()) {
            final TextView[] refreshChipRef = new TextView[1];
            TextView refreshChip = ui.addModeChoiceRow(
                    card,
                    "ic_clock",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Widget refresh interval",
                    "How often the home screen widget checks for new Lockets",
                    ToggleMode.RESTART,
                    LocketSettings.WIDGET_REFRESH_MINUTES.get() + " min",
                    () -> showWidgetRefreshPicker(host, refreshChipRef[0])
            );
            refreshChipRef[0] = refreshChip;
            View row = rowFromChip(refreshChip);
            pauseAffectedRows.add(row);
            registerSearchEntry(
                    row, null, "system widget refresh interval minutes background alarm", "",
                    FilterCategory.SYSTEM,
                    () -> LocketSettings.WIDGET_REFRESH_MINUTES.get() != LocketSettings.WIDGET_REFRESH_MINUTES.defaultValue()
            );

            View nightRow = ui.addToggleRow(
                    card,
                    "ic_moon_stars",
                    LocketTheme.COLOR_WHITE_88,
                    LocketTheme.COLOR_WHITE_08,
                    "Pause widget refreshes at night",
                    LocketSettings.WIDGET_PAUSE_NIGHT.description(),
                    ToggleMode.LIVE,
                    LocketSettings.WIDGET_PAUSE_NIGHT.get(),
                    checked -> LocketSettings.WIDGET_PAUSE_NIGHT.set(host, checked),
                    null
            );
            pauseAffectedRows.add(nightRow);
            OptionGroupViews nightGroup = ui.addCollapsibleOptionGroup(card, "Sleep window: " + formatWidgetNightHours());
            pauseAffectedOptionGroups.add(nightGroup);
            nightGroup.setLazyContentBuilder(() -> {
                final TextView[] windowChip = new TextView[1];
                windowChip[0] = ui.addOptionValueRow(
                        nightGroup.trayContainer,
                        "Sleep hours window",
                        formatWidgetNightHours(),
                        false,
                        () -> showWidgetNightHoursSheet(host, () -> {
                            String w = formatWidgetNightHours();
                            if (windowChip[0] != null) {
                                windowChip[0].setText(w);
                            }
                            nightGroup.refreshSummary("Sleep window: " + w);
                        })
                );
            });
            registerSearchEntry(
                    nightRow, nightGroup, "system widget pause night sleep hours", "sleep hours window start end",
                    FilterCategory.SYSTEM,
                    () -> isBoolModified(LocketSettings.WIDGET_PAUSE_NIGHT)
                            || LocketSettings.WIDGET_NIGHT_START_HOUR.get() != LocketSettings.WIDGET_NIGHT_START_HOUR.defaultValue()
                            || LocketSettings.WIDGET_NIGHT_END_HOUR.get() != LocketSettings.WIDGET_NIGHT_END_HOUR.defaultValue()
            );

            View battRow = ui.addToggleRow(
                    card,
                    "ic_battery",
                    LocketTheme.COLOR_WHITE_88,
                    LocketTheme.COLOR_WHITE_08,
                    "Pause widget on low battery",
                    LocketSettings.WIDGET_PAUSE_LOW_BATTERY.description(),
                    ToggleMode.LIVE,
                    LocketSettings.WIDGET_PAUSE_LOW_BATTERY.get(),
                    checked -> LocketSettings.WIDGET_PAUSE_LOW_BATTERY.set(host, checked),
                    null
            );
            pauseAffectedRows.add(battRow);
            OptionGroupViews battGroup = ui.addCollapsibleOptionGroup(
                    card, "Threshold: " + LocketSettings.WIDGET_LOW_BATTERY_PCT.get() + "%");
            pauseAffectedOptionGroups.add(battGroup);
            battGroup.setLazyContentBuilder(() -> {
                final TextView[] battChip = new TextView[1];
                battChip[0] = ui.addOptionValueRow(
                        battGroup.trayContainer,
                        "Low battery threshold",
                        LocketSettings.WIDGET_LOW_BATTERY_PCT.get() + "%",
                        false,
                        () -> showWidgetBatteryThresholdPicker(host, () -> {
                            String pct = LocketSettings.WIDGET_LOW_BATTERY_PCT.get() + "%";
                            if (battChip[0] != null) {
                                battChip[0].setText(pct);
                            }
                            battGroup.refreshSummary("Threshold: " + pct);
                        })
                );
            });
            registerSearchEntry(
                    battRow, battGroup, "system widget pause low battery power saver", "low battery threshold percent",
                    FilterCategory.SYSTEM,
                    () -> isBoolModified(LocketSettings.WIDGET_PAUSE_LOW_BATTERY)
                            || LocketSettings.WIDGET_LOW_BATTERY_PCT.get() != LocketSettings.WIDGET_LOW_BATTERY_PCT.defaultValue()
            );
        }

        if (LocketSettings.CUSTOM_WIDGET.isApplied()) {
            addFeatureToggle(host, card, LocketSettings.WIDGET_HIDE_CAPTIONS, "ic_text", false,
                    "Widget: Hide captions", ToggleMode.LIVE, FilterCategory.SYSTEM, "home screen widget text overlay",
                    enabled -> notifyWidgetChanged(host));
            addFeatureToggle(host, card, LocketSettings.WIDGET_HIDE_SENDER_AVATAR, "ic_eye_slash", false,
                    "Widget: Hide sender avatar", ToggleMode.LIVE, FilterCategory.SYSTEM, "home screen widget profile picture",
                    enabled -> notifyWidgetChanged(host));
            addFeatureToggle(host, card, LocketSettings.WIDGET_HIDE_BADGES, "ic_sparkle", false,
                    "Widget: Hide badges & streak", ToggleMode.LIVE, FilterCategory.SYSTEM, "home screen widget badge",
                    enabled -> notifyWidgetChanged(host));
            addFeatureToggle(host, card, LocketSettings.WIDGET_HIDE_FRAME, "ic_widget", false,
                    "Widget: Hide widget frame", ToggleMode.LIVE, FilterCategory.SYSTEM, "home screen widget decorative border",
                    enabled -> notifyWidgetChanged(host));

            View blurRow = ui.addToggleRow(
                    card,
                    "ic_eye_slash",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Widget privacy blur",
                    LocketSettings.WIDGET_PRIVACY_BLUR.description(),
                    ToggleMode.LIVE,
                    LocketSettings.WIDGET_PRIVACY_BLUR.get(),
                    checked -> {
                        LocketSettings.WIDGET_PRIVACY_BLUR.set(host, checked);
                        notifyWidgetChanged(host);
                    },
                    null
            );
            pauseAffectedRows.add(blurRow);
            OptionGroupViews blurGroup = ui.addCollapsibleOptionGroup(
                    card, "Blur strength: " + LocketSettings.WIDGET_BLUR_STRENGTH.description());
            pauseAffectedOptionGroups.add(blurGroup);
            blurGroup.setLazyContentBuilder(() -> {
                final TextView[] blurChip = new TextView[1];
                blurChip[0] = ui.addOptionValueRow(
                        blurGroup.trayContainer,
                        "Blur strength",
                        LocketSettings.WIDGET_BLUR_STRENGTH.description(),
                        false,
                        () -> showWidgetBlurStrengthPicker(host, () -> {
                            String d = LocketSettings.WIDGET_BLUR_STRENGTH.description();
                            if (blurChip[0] != null) {
                                blurChip[0].setText(d);
                            }
                            blurGroup.refreshSummary("Blur strength: " + d);
                        })
                );
            });
            registerSearchEntry(
                    blurRow, blurGroup, "system widget privacy blur home screen", "blur strength light medium heavy",
                    FilterCategory.SYSTEM,
                    () -> isBoolModified(LocketSettings.WIDGET_PRIVACY_BLUR)
                            || LocketSettings.WIDGET_BLUR_STRENGTH.get() != LocketSettings.WIDGET_BLUR_STRENGTH.defaultValue()
            );
        }

        addFeatureToggle(host, card, LocketSettings.CONFIG_OVERRIDES_ENABLED, "ic_settings", false,
                "Config overrides", ToggleMode.RESTART, FilterCategory.SYSTEM, "debug hidden feature config", null);

        if (LocketSettings.UPLOAD_DEBUG.isApplied()) {
            addFeatureToggle(host, card, LocketSettings.UPLOAD_DEBUG, "ic_bug", false,
                    "Upload size debug", ToggleMode.LIVE, FilterCategory.SYSTEM, "debug toast file size logcat", null);
            TextView lastUpSub = ui.addActionRow(
                    card,
                    "ic_save",
                    LocketTheme.COLOR_WHITE_88,
                    LocketTheme.COLOR_WHITE_08,
                    "Last upload",
                    LocketUploadDebug.getLastUpload(),
                    LocketTheme.COLOR_WHITE,
                    null
            );
            registerSearchEntry(rowFromSubtitle(lastUpSub), null, "system debug last upload size", "", FilterCategory.SYSTEM, null);
        }

        String lastExit = LocketLogger.getLastExitSummary();
        if (lastExit != null) {
            TextView exitSub = ui.addActionRow(
                    card,
                    "ic_info",
                    LocketTheme.COLOR_DANGER,
                    LocketTheme.COLOR_DANGER_TINT,
                    "Last exit",
                    lastExit,
                    LocketTheme.COLOR_WHITE,
                    null
            );
            registerSearchEntry(rowFromSubtitle(exitSub), null, "system debug last exit crash anr", "", FilterCategory.SYSTEM, null);
        }

        TextView restartSub = ui.addActionRow(
                card,
                "ic_refresh",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                "Restart Locket",
                "Closes and reopens Locket so changed settings take effect",
                LocketTheme.COLOR_WHITE,
                () -> confirmRestart(host)
        );
        registerSearchEntry(rowFromSubtitle(restartSub), null, "system restart locket relaunch apply changes", "", FilterCategory.SYSTEM, null);

        TextView resetSub = ui.addActionRow(
                card,
                "ic_reset",
                LocketTheme.COLOR_DANGER,
                LocketTheme.COLOR_DANGER_TINT,
                "Reset settings",
                "Clears all saved Locket Extra settings back to defaults",
                LocketTheme.COLOR_DANGER,
                () -> confirmReset(host)
        );
        registerSearchEntry(rowFromSubtitle(resetSub), null, "system reset settings defaults clear preferences", "", FilterCategory.SYSTEM, null);

        registerSection(content, "WIDGET & SYSTEM", card);
    }

    // ------------------------------------------------------------------
    // Section 10: About & Credits
    // ------------------------------------------------------------------

    private void buildAboutSection(Activity host, LinearLayout content) {
        LinearLayout card = ui.buildCard();
        float d = theme.density();

        View hero = ui.addAuthorSpotlightCard(
                card,
                "T",
                "toidicakhia",
                "OWNER",
                "morphe-app-patches \u00B7 " + bundleVersion(),
                OWNER_REPO_LABEL + " \u00B7 App v" + appVersion(host),
                LocketIcons.buildGitHubDrawable(d, LocketTheme.COLOR_GOLD),
                "GitHub",
                () -> openExternalUrl(host, OWNER_REPO_URL, "GitHub URL"),
                () -> copyTextWithToast(host, "GitHub URL", OWNER_REPO_URL, "Copied repository URL"),
                LocketIcons.buildKofiDrawable(d, LocketTheme.COLOR_WHITE),
                "Donate (Ko-fi)",
                () -> openExternalUrl(host, DONATION_URL, "Ko-fi URL"),
                () -> copyTextWithToast(host, "Ko-fi URL", DONATION_URL, "Copied Ko-fi URL")
        );
        registerSearchEntry(
                hero, null,
                "about credits owner toidicakhia morphe app patches github donate ko-fi version bundle",
                "", FilterCategory.SYSTEM, null
        );

        View dinoRow = ui.addCompactCreditRow(
                card,
                LocketIcons.buildGitHubDrawable(d, LocketTheme.COLOR_WHITE_60),
                "dinokhoa",
                "Collaborator / Maintainer \u00B7 github.com/n0td1n0kh0a",
                "ic_chevron_right",
                () -> openExternalUrl(host, MAINTAINER_URL, "dinokhoa GitHub"),
                () -> copyTextWithToast(host, "GitHub URL", MAINTAINER_URL, "Copied maintainer URL")
        );
        registerSearchEntry(dinoRow, null, "about credits collaborator maintainer dinokhoa", "", FilterCategory.SYSTEM, null);

        View akiraRow = ui.addCompactCreditRow(
                card,
                LocketIcons.buildGitHubDrawable(d, LocketTheme.COLOR_WHITE_60),
                "RyuuseiAkira",
                "Settings UI & restored features adapted from RyuuseiAkira/locket-patches (GPL-3.0)",
                "ic_chevron_right",
                () -> openExternalUrl(host, AKIRA_REPO_URL, "locket-patches GitHub"),
                () -> copyTextWithToast(host, "GitHub URL", AKIRA_REPO_URL, "Copied locket-patches URL")
        );
        registerSearchEntry(akiraRow, null, "about credits akira ryuuseiakira locket-patches ui", "", FilterCategory.SYSTEM, null);

        View kazeRow = ui.addCompactCreditRow(
                card,
                LocketIcons.buildGitHubDrawable(d, LocketTheme.COLOR_WHITE_60),
                "k4z3x0r",
                "Upstream credits \u00B7 k4z3x0r/kazexor-patches (GPL-3.0)",
                "ic_chevron_right",
                () -> openExternalUrl(host, KAZEXOR_REPO_URL, "kazexor-patches GitHub"),
                () -> copyTextWithToast(host, "GitHub URL", KAZEXOR_REPO_URL, "Copied kazexor-patches URL")
        );
        registerSearchEntry(kazeRow, null, "about credits upstream kazexor k4z3x0r", "", FilterCategory.SYSTEM, null);

        TextView discSub = ui.addActionRow(
                card,
                "ic_shield_verified",
                LocketTheme.COLOR_WHITE_60,
                LocketTheme.COLOR_WHITE_08,
                "Official source disclaimer",
                "If you paid for this build, or got it from anywhere other than the owner's official repository above, you are using a fake or replica version.",
                LocketTheme.COLOR_WHITE_88,
                null
        );
        registerSearchEntry(rowFromSubtitle(discSub), null, "about disclaimer official source free gpl", "", FilterCategory.SYSTEM, null);

        registerSection(content, "ABOUT & CREDITS", card);
    }

    // ------------------------------------------------------------------
    // Picker & modal helpers (100% dark bottom sheets)
    // ------------------------------------------------------------------

    private void showGoldColorPicker(Activity host, TextView chip) {
        String[][] options = LocketSettings.GOLD_COLOR_OPTIONS;
        LocketOptionPickerDialog.Spec.Builder b = new LocketOptionPickerDialog.Spec.Builder("Gold colour")
                .subtitle("Applies after restarting Locket")
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(LocketSettings.getGoldColor().toUpperCase(Locale.US))
                .defaultValue(LocketSettings.STOCK_GOLD_COLOR);
        for (String[] opt : options) {
            b.addPreset(opt[1] + " (" + opt[0] + ")", opt[0]);
        }
        b.onSave(val -> {
            LocketSettings.setGoldColor(host, val);
            LocketPreferences.flush(host);
            if (chip != null) {
                chip.setText(goldColorLabel(val));
            }
            showRestartBanner();
        });
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, b.build(), null));
    }

    private void showFontPicker(Activity host) {
        String normalized = LocketFonts.normalizeFontFamily(LocketSettings.CUSTOM_FONT.get());
        LocketOptionPickerDialog.Spec.Builder b = new LocketOptionPickerDialog.Spec.Builder("App font")
                .subtitle("Choose Proxima Soft (default), a system family, or import a .ttf / .otf file")
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(normalized)
                .defaultValue(LocketFonts.FAMILY_DEFAULT)
                .addPreset("Proxima Soft (Default)", LocketFonts.FAMILY_DEFAULT, "Locket's bundled Proxima Soft typeface")
                .addPreset("Import .ttf / .otf file...", "__import__", "Pick a font file from device storage");
        if (LocketFonts.hasCustomImportedFont(host)) {
            b.addPreset("Imported custom font", LocketFonts.FAMILY_CUSTOM_FILE, "Use your saved .ttf / .otf file");
        }
        b.addPreset("Sans serif", "sans-serif")
                .addPreset("Sans serif medium", "sans-serif-medium")
                .addPreset("Sans serif light", "sans-serif-light")
                .addPreset("Sans serif condensed", "sans-serif-condensed")
                .addPreset("Serif", "serif")
                .addPreset("Monospace", "monospace")
                .addPreset("Cursive", "cursive")
                .onSave(val -> {
                    if ("__import__".equals(val)) {
                        launchFontFilePickerGuarded(host);
                        return;
                    }
                    LocketSettings.CUSTOM_FONT.set(host, LocketFonts.FAMILY_DEFAULT.equals(val) ? "" : val);
                    LocketPreferences.flush(host);
                    syncFontUi(host);
                    showRestartBanner();
                })
                .onReset(() -> {
                    LocketSettings.CUSTOM_FONT.set(host, "");
                    LocketPreferences.flush(host);
                    syncFontUi(host);
                    showRestartBanner();
                });
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, b.build(), null));
    }

    private void showCameraFilmStylePicker(Activity host, TextView chip) {
        LocketFilmStyle.Preset[] presets = LocketFilmStyle.presets();
        LocketOptionPickerDialog.Spec.Builder b = new LocketOptionPickerDialog.Spec.Builder("Camera film style")
                .subtitle("Applies to new captures immediately")
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(LocketSettings.getCameraFilmStyle())
                .defaultValue(LocketFilmStyle.ORIGINAL_ID);
        for (LocketFilmStyle.Preset p : presets) {
            b.addPreset(p.label, p.id);
        }
        b.onSave(val -> {
            LocketSettings.setCameraFilmStyle(host, val);
            LocketPreferences.flush(host);
            if (chip != null) {
                chip.setText(LocketSettings.CAMERA_FILM_STYLE.description());
            }
            invalidateFilmTint(host);
        });
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, b.build(), null));
    }

    private void showTorchHoldDelayPicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder("Hold delay")
                .subtitle("How long to hold the viewfinder flash icon to toggle always-on torch (200\u20131000 ms)")
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.TORCH_HOLD_DELAY_MS.min(), LocketSettings.TORCH_HOLD_DELAY_MS.max())
                .unit("ms")
                .currentValue(Integer.toString(LocketSettings.TORCH_HOLD_DELAY_MS.get()))
                .defaultValue(Integer.toString(LocketSettings.TORCH_HOLD_DELAY_MS.defaultValue()))
                .addPreset("250 ms", "250")
                .addPreset("350 ms (Default)", "350")
                .addPreset("500 ms", "500")
                .addPreset("750 ms", "750")
                .onSave(val -> {
                    LocketSettings.TORCH_HOLD_DELAY_MS.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                    LocketAlwaysOnFlash.refresh();
                })
                .onReset(() -> {
                    LocketSettings.TORCH_HOLD_DELAY_MS.set(host, LocketSettings.TORCH_HOLD_DELAY_MS.defaultValue());
                    LocketPreferences.flush(host);
                    LocketAlwaysOnFlash.refresh();
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, onSaved));
    }

    private void showZoomTapStopsPicker(Activity host, TextView chip) {
        String currentEditable = formatZoomStopsEditableCurrent();
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder("Extended zoom tap stops")
                .subtitle("Custom stop cycle when tapping the viewfinder zoom pill (2\u20138 stops, 0.5\u00D7\u201310\u00D7)")
                .kind(LocketOptionPickerDialog.InputKind.ZOOM_STOPS)
                .currentValue(currentEditable)
                .defaultValue("0.5, 1, 2, 3")
                .addPreset("0.5\u00D7 \u00B7 1\u00D7 \u00B7 2\u00D7", "0.5, 1, 2")
                .addPreset("0.5\u00D7 \u00B7 1\u00D7 \u00B7 3\u00D7", "0.5, 1, 3")
                .addPreset("0.5\u00D7 \u00B7 1\u00D7 \u00B7 2\u00D7 \u00B7 3\u00D7 (Default)", "0.5, 1, 2, 3")
                .addPreset("0.5\u00D7 \u00B7 1\u00D7 \u00B7 2\u00D7 \u00B7 3\u00D7 \u00B7 5\u00D7", "0.5, 1, 2, 3, 5")
                .addPreset("1\u00D7 \u00B7 2\u00D7 \u00B7 3\u00D7 (No ultrawide)", "1, 2, 3")
                .validator(LocketExtraDialog::validateZoomTapStopsInput)
                .onSave(val -> {
                    LocketSettings.setZoomTapStops(host, normalizeZoomTapStopsInput(val));
                    LocketPreferences.flush(host);
                    if (chip != null) {
                        chip.setText(formatZoomStopsChip());
                    }
                    Toast.makeText(host, "Zoom stops updated live", Toast.LENGTH_SHORT).show();
                })
                .onReset(() -> {
                    LocketSettings.setZoomTapStops(host, LocketSettings.ZOOM_TAP_STOPS.defaultValue());
                    LocketPreferences.flush(host);
                    if (chip != null) {
                        chip.setText(formatZoomStopsChip());
                    }
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, null));
    }

    private void showPhotoQualityPicker(Activity host, TextView chip) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder("JPEG quality")
                .subtitle("Full-photo compression quality (50\u2013100%). Applies to the next photo.")
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.PHOTO_QUALITY.min(), LocketSettings.PHOTO_QUALITY.max())
                .unit("%")
                .currentValue(Integer.toString(LocketSettings.PHOTO_QUALITY.get()))
                .defaultValue(Integer.toString(LocketSettings.PHOTO_QUALITY.defaultValue()))
                .addPreset("70% (Smaller files)", "70")
                .addPreset("80% (Default)", "80")
                .addPreset("90% (High quality)", "90")
                .addPreset("95% (Very high)", "95")
                .addPreset("100% (Max)", "100")
                .onSave(val -> {
                    LocketSettings.PHOTO_QUALITY.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                    if (chip != null) {
                        chip.setText(LocketSettings.PHOTO_QUALITY.get() + "%");
                    }
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, null));
    }

    private void showVideoBitratePicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder("Video quality (bitrate)")
                .subtitle("Higher bitrate keeps more detail (600\u20131200 kbps). Applies to next video.")
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.VIDEO_BITRATE.min(), LocketSettings.VIDEO_BITRATE.max())
                .unit("kbps")
                .currentValue(Integer.toString(LocketSettings.VIDEO_BITRATE.get()))
                .defaultValue(Integer.toString(LocketSettings.VIDEO_BITRATE.defaultValue()))
                .addPreset("600 kbps (Data saver)", "600")
                .addPreset("800 kbps (Balanced)", "800")
                .addPreset("1000 kbps (Default)", "1000")
                .addPreset("1200 kbps (Max detail)", "1200")
                .onSave(val -> {
                    LocketSettings.VIDEO_BITRATE.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, onSaved));
    }

    private void showMaxVideoLengthPicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder("Max recording time")
                .subtitle("Camera recordings stop at this length (1\u201360 seconds).")
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.MAX_VIDEO_LENGTH_SECONDS.min(), LocketSettings.MAX_VIDEO_LENGTH_SECONDS.max())
                .unit("s")
                .currentValue(Integer.toString(LocketSettings.MAX_VIDEO_LENGTH_SECONDS.get()))
                .defaultValue(Integer.toString(LocketSettings.MAX_VIDEO_LENGTH_SECONDS.defaultValue()))
                .addPreset("10 seconds (Stock)", "10")
                .addPreset("15 seconds", "15")
                .addPreset("30 seconds", "30")
                .addPreset("60 seconds (Default)", "60")
                .onSave(val -> {
                    LocketSettings.MAX_VIDEO_LENGTH_SECONDS.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, onSaved));
    }

    private void showVideoSizePicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder("Video size")
                .subtitle("Square upload target resolution. Applies to the next video.")
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(Integer.toString(LocketSettings.VIDEO_SIZE.get()))
                .defaultValue("0")
                .addPreset("Auto (fit 6 MiB)", "0")
                .addPreset("720\u00D7720", "720")
                .addPreset("576\u00D7576", "576")
                .addPreset("480\u00D7480", "480")
                .addPreset("368\u00D7368", "368")
                .addPreset("256\u00D7256", "256")
                .addPreset("176\u00D7176", "176")
                .onSave(val -> {
                    LocketSettings.VIDEO_SIZE.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, onSaved));
    }

    private void showDefaultReactionPicker(Activity host, TextView chip) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder("Default reaction")
                .subtitle("Enter 1 emoji or choose a preset. Applies after restart.")
                .kind(LocketOptionPickerDialog.InputKind.EMOJI_TEXT)
                .range(1, 1)
                .currentValue(LocketSettings.DEFAULT_REACTION.get())
                .defaultValue("")
                .addPreset("Locket's order (Default)", "")
                .addPreset("\uD83D\uDC9B Yellow heart", "\uD83D\uDC9B")
                .addPreset("\uD83D\uDD25 Fire", "\uD83D\uDD25")
                .addPreset("\uD83D\uDE02 Laugh", "\uD83D\uDE02")
                .addPreset("\u2764\uFE0F Red heart", "\u2764\uFE0F")
                .addPreset("\uD83D\uDC80 Skull", "\uD83D\uDC80")
                .addPreset("\uD83E\uDD70 Smiling hearts", "\uD83E\uDD70")
                .onSave(val -> {
                    LocketSettings.DEFAULT_REACTION.set(host, val);
                    LocketPreferences.flush(host);
                    if (chip != null) {
                        chip.setText(LocketSettings.DEFAULT_REACTION.description());
                    }
                    showRestartBanner();
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, null));
    }

    private void showCustomQuickReactionsPicker(Activity host, Runnable onSaved) {
        String current = String.join(" ", LocketSettings.getCustomQuickReactionsList());
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder("Reaction emojis")
                .subtitle("1\u201320 emojis shown on the quick-reaction bar. Applies after restart.")
                .kind(LocketOptionPickerDialog.InputKind.EMOJI_TEXT)
                .range(1, 20)
                .currentValue(current)
                .defaultValue("")
                .addPreset("Classic (\u2764\uFE0F \uD83D\uDD25 \uD83D\uDE02 \uD83D\uDE2D \uD83D\uDC80)", "\u2764\uFE0F \uD83D\uDD25 \uD83D\uDE02 \uD83D\uDE2D \uD83D\uDC80")
                .addPreset("Warm (\uD83D\uDC9B \uD83E\uDD70 \u2728 \uD83D\uDD25 \uD83D\uDE02)", "\uD83D\uDC9B \uD83E\uDD70 \u2728 \uD83D\uDD25 \uD83D\uDE02")
                .addPreset("Hype (\uD83D\uDD25 \uD83D\uDC80 \uD83D\uDE2D \uD83D\uDCAF \uD83E\uDEF6)", "\uD83D\uDD25 \uD83D\uDC80 \uD83D\uDE2D \uD83D\uDCAF \uD83E\uDEF6")
                .validator(LocketExtraDialog::validateCustomQuickReactionsInput)
                .onSave(val -> {
                    LocketSettings.setCustomQuickReactions(host, val);
                    LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.set(host, true);
                    LocketPreferences.flush(host);
                    if (customQuickReactionsSwitch != null) {
                        customQuickReactionsSwitch.setChecked(true, false);
                    }
                    showRestartBanner();
                })
                .onReset(() -> {
                    LocketSettings.setCustomQuickReactions(host, "");
                    LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.set(host, false);
                    LocketPreferences.flush(host);
                    if (customQuickReactionsSwitch != null) {
                        customQuickReactionsSwitch.setChecked(false, false);
                    }
                    showRestartBanner();
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, onSaved));
    }

    private void showVipFolderPicker(Activity host) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder("VIP save base folder")
                .subtitle("Choose a base gallery folder under Pictures/, DCIM/, or Movies/ (e.g. Pictures/image \u2192 Pictures/image/<Friend>)")
                .kind(LocketOptionPickerDialog.InputKind.FOLDER_PATH)
                .currentValue(LocketSettings.VIP_SAVE_BASE_DIR.get())
                .defaultValue("Pictures/Locket")
                .addPreset("Pictures/Locket (Default)", "Pictures/Locket")
                .addPreset("DCIM/Locket", "DCIM/Locket")
                .addPreset("Pictures/image", "Pictures/image")
                .onSave(val -> {
                    LocketSettings.VIP_SAVE_BASE_DIR.set(host, val);
                    LocketPreferences.flush(host);
                    syncVipFolderUi();
                })
                .onReset(() -> {
                    LocketSettings.VIP_SAVE_BASE_DIR.set(host, "Pictures/Locket");
                    LocketPreferences.flush(host);
                    syncVipFolderUi();
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, null));
    }

    private void showBiometricTimeoutPicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder("Lock timeout")
                .subtitle("Grace period in background before re-locking (0\u20133600 s)")
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(0, 3600)
                .unit("s")
                .currentValue(Integer.toString(LocketSettings.BIOMETRIC_TIMEOUT.get()))
                .defaultValue(Integer.toString(LocketSettings.BIOMETRIC_TIMEOUT.defaultValue()))
                .addPreset("Immediately (0 s)", "0")
                .addPreset("30 seconds", "30")
                .addPreset("1 minute (Default)", "60")
                .addPreset("5 minutes", "300")
                .addPreset("15 minutes", "900")
                .onSave(val -> {
                    LocketSettings.BIOMETRIC_TIMEOUT.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, onSaved));
    }

    private void showWidgetRefreshPicker(Activity host, TextView chip) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder("Widget refresh interval")
                .subtitle("Background polling interval in minutes (1\u201360). Applies after restart.")
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.WIDGET_REFRESH_MINUTES.min(), LocketSettings.WIDGET_REFRESH_MINUTES.max())
                .unit("min")
                .currentValue(Integer.toString(LocketSettings.WIDGET_REFRESH_MINUTES.get()))
                .defaultValue(Integer.toString(LocketSettings.WIDGET_REFRESH_MINUTES.defaultValue()))
                .addPreset("5 minutes", "5")
                .addPreset("8 minutes (Default)", "8")
                .addPreset("15 minutes", "15")
                .addPreset("30 minutes", "30")
                .addPreset("60 minutes", "60")
                .onSave(val -> {
                    LocketSettings.WIDGET_REFRESH_MINUTES.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                    if (chip != null) {
                        chip.setText(LocketSettings.WIDGET_REFRESH_MINUTES.get() + " min");
                    }
                    showRestartBanner();
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, null));
    }

    private void showWidgetBatteryThresholdPicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder("Low battery threshold")
                .subtitle("Pause widget refreshes at or below this battery percentage (5\u201350%)")
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.WIDGET_LOW_BATTERY_PCT.min(), LocketSettings.WIDGET_LOW_BATTERY_PCT.max())
                .unit("%")
                .currentValue(Integer.toString(LocketSettings.WIDGET_LOW_BATTERY_PCT.get()))
                .defaultValue(Integer.toString(LocketSettings.WIDGET_LOW_BATTERY_PCT.defaultValue()))
                .addPreset("10%", "10")
                .addPreset("15% (Default)", "15")
                .addPreset("20%", "20")
                .addPreset("30%", "30")
                .onSave(val -> {
                    LocketSettings.WIDGET_LOW_BATTERY_PCT.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, onSaved));
    }

    private void showWidgetBlurStrengthPicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder("Widget blur strength")
                .subtitle("Privacy blur intensity on the home screen widget (20\u2013100%)")
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.WIDGET_BLUR_STRENGTH.min(), LocketSettings.WIDGET_BLUR_STRENGTH.max())
                .unit("%")
                .currentValue(Integer.toString(LocketSettings.WIDGET_BLUR_STRENGTH.get()))
                .defaultValue(Integer.toString(LocketSettings.WIDGET_BLUR_STRENGTH.defaultValue()))
                .addPreset("Light (40%)", "40")
                .addPreset("Medium (70%, Default)", "70")
                .addPreset("Heavy (95%)", "95")
                .onSave(val -> {
                    LocketSettings.WIDGET_BLUR_STRENGTH.set(host, Integer.parseInt(val));
                    notifyWidgetChanged(host);
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, onSaved));
    }

    private void showFriendNicknamesSheet(Activity host) {
        showTrackedChildDialog(new SimpleModalSheet(host, theme, "Friend Nicknames", "Set or remove custom display nicknames", true) {
            @Override
            protected void populateBody(Activity a, LinearLayout body) {
                LinearLayout card = ui.buildCard();
                card.setPadding(theme.dp(14), theme.dp(14), theme.dp(14), theme.dp(14));

                EditText friendInput = buildModalInput(a, "", "Friend name or username", InputType.TYPE_CLASS_TEXT);
                card.addView(friendInput);

                EditText nickInput = buildModalInput(a, "", "Custom nickname (leave empty to remove)", InputType.TYPE_CLASS_TEXT);
                LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                nlp.topMargin = theme.dp(10);
                nickInput.setLayoutParams(nlp);
                card.addView(nickInput);

                TextView current = new TextView(a);
                current.setText("Saved: " + LocketSettings.getFriendNicknamesJson());
                current.setTextColor(LocketTheme.COLOR_WHITE_60);
                current.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                current.setTypeface(theme.fontMedium);
                current.setPadding(0, theme.dp(10), 0, 0);
                card.addView(current);

                body.addView(card);
                body.addView(buildModalActionRow(a, "Close", "Save", this::dismiss, () -> {
                    LocketFriendExtras.setNickname(
                            a, friendInput.getText().toString(), nickInput.getText().toString());
                    LocketPreferences.flush(a);
                    dismiss();
                }));
            }
        });
    }

    private void showFriendLastSendSheet(Activity host) {
        List<String> lines = LocketFriendExtras.getFormattedLastSends();
        String message = lines.isEmpty()
                ? "No friend Locket timestamps recorded yet."
                : TextUtils.join("\n", lines);
        showTrackedChildDialog(new SimpleModalSheet(host, theme, "Friend Last Locket Sent", "Most recent recorded moment per friend", false) {
            @Override
            protected void populateBody(Activity a, LinearLayout body) {
                LinearLayout card = ui.buildCard();
                card.setPadding(theme.dp(16), theme.dp(14), theme.dp(16), theme.dp(14));
                TextView tv = new TextView(a);
                tv.setText(message);
                tv.setTextColor(LocketTheme.COLOR_WHITE_88);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                tv.setTypeface(theme.fontMedium);
                tv.setLineSpacing(theme.dp(4), 1.0f);
                card.addView(tv);
                body.addView(card);
            }
        });
    }

    private void showWidgetNightHoursSheet(Activity host, Runnable onSaved) {
        showTrackedChildDialog(new SimpleModalSheet(host, theme, "Sleep Hours Window", "Enter 24-hour start and end hours (0\u201323)", true) {
            @Override
            protected void populateBody(Activity a, LinearLayout body) {
                LinearLayout card = ui.buildCard();
                card.setPadding(theme.dp(14), theme.dp(14), theme.dp(14), theme.dp(14));

                EditText startInput = buildModalInput(
                        a, String.valueOf(LocketSettings.getWidgetNightStartHour()),
                        "Start hour (0-23, default 23)", InputType.TYPE_CLASS_NUMBER);
                card.addView(startInput);

                EditText endInput = buildModalInput(
                        a, String.valueOf(LocketSettings.getWidgetNightEndHour()),
                        "End hour (0-23, default 6)", InputType.TYPE_CLASS_NUMBER);
                LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                elp.topMargin = theme.dp(10);
                endInput.setLayoutParams(elp);
                card.addView(endInput);

                body.addView(card);
                body.addView(buildModalActionRow(a, "Cancel", "Save", this::dismiss, () -> {
                    try {
                        int start = Integer.parseInt(startInput.getText().toString().trim());
                        int end = Integer.parseInt(endInput.getText().toString().trim());
                        LocketSettings.setWidgetNightHours(a, start, end);
                        LocketPreferences.flush(a);
                        if (onSaved != null) {
                            onSaved.run();
                        }
                    } catch (NumberFormatException ignored) {
                    }
                    dismiss();
                }));
            }
        });
    }

    private static String logLevelDescription(String level) {
        String normalized = LocketLogger.normalizeLevel(level);
        if (LocketLogger.LEVEL_MINIMAL.equals(normalized)) {
            return "Minimal \u2014 Errors and crashes only.";
        }
        if (LocketLogger.LEVEL_DETAILED.equals(normalized)) {
            return "Detailed \u2014 Includes debug traces and startup logcat.";
        }
        return "Normal \u2014 Errors, warnings, and key events.";
    }

    private void showLogLevelPicker(Activity host) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder("Log level")
                .subtitle("Controls verbosity and local log retention cap. Takes effect immediately.")
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(LocketSettings.getLogLevel())
                .defaultValue(LocketLogger.LEVEL_NORMAL)
                .addPreset("Minimal (errors & crashes)", LocketLogger.LEVEL_MINIMAL)
                .addPreset("Normal (Default)", LocketLogger.LEVEL_NORMAL)
                .addPreset("Detailed (debug & startup logcat)", LocketLogger.LEVEL_DETAILED)
                .onSave(val -> {
                    LocketSettings.setLogLevel(host, val);
                    LocketPreferences.flush(host);
                    if (logLevelSubtitle != null) {
                        logLevelSubtitle.setText(logLevelDescription(LocketSettings.getLogLevel()));
                    }
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, null));
    }

    private static String autoDeleteDurationLabel(int hours) {
        if (hours <= 0) {
            return "Off";
        }
        if (hours == 24) {
            return "24 hours";
        }
        if (hours % 24 == 0) {
            int days = hours / 24;
            return days + (days == 1 ? " day" : " days");
        }
        return hours + " hours";
    }

    private static String logAutoDeleteDescription(int hours) {
        if (hours <= 0) {
            return "Off \u2014 Saved logs are kept until cleared manually.";
        }
        return autoDeleteDurationLabel(hours)
                + " \u00B7 Auto-deletes older extension and exported logs.";
    }

    private void showLogAutoDeletePicker(Activity host) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder("Log auto-delete")
                .subtitle("Removes saved extension and exported logs older than this interval.")
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(Integer.toString(LocketSettings.getLogAutoDeleteHours()))
                .defaultValue(Integer.toString(LocketSettings.DEFAULT_LOG_AUTO_DELETE_HOURS))
                .addPreset("Off", "0")
                .addPreset("24 hours", "24")
                .addPreset("3 days", "72")
                .addPreset("7 days (Default)", "168")
                .addPreset("30 days", "720")
                .onSave(val -> {
                    int hours = Integer.parseInt(val);
                    LocketSettings.setLogAutoDeleteHours(host, hours);
                    LocketPreferences.flush(host);
                    if (logAutoDeleteSubtitle != null) {
                        logAutoDeleteSubtitle.setText(
                                logAutoDeleteDescription(LocketSettings.getLogAutoDeleteHours()));
                    }
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, null));
    }

    private static String cacheAutoDeleteDescription(int hours) {
        if (hours <= 0) {
            return "Off \u2014 Temporary extension files are kept until cleared manually.";
        }
        return autoDeleteDurationLabel(hours)
                + " \u00B7 Prunes extension temp files (preserving files < 1h old).";
    }

    private void showCacheAutoDeletePicker(Activity host) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder("Cache auto-delete")
                .subtitle("Prunes temporary extension media files older than this interval.")
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(Integer.toString(LocketSettings.getCacheAutoDeleteHours()))
                .defaultValue(Integer.toString(LocketSettings.DEFAULT_CACHE_AUTO_DELETE_HOURS))
                .addPreset("Off", "0")
                .addPreset("24 hours", "24")
                .addPreset("3 days", "72")
                .addPreset("7 days (Default)", "168")
                .addPreset("30 days", "720")
                .onSave(val -> {
                    int hours = Integer.parseInt(val);
                    LocketSettings.setCacheAutoDeleteHours(host, hours);
                    LocketPreferences.flush(host);
                    if (cacheAutoDeleteSubtitle != null) {
                        cacheAutoDeleteSubtitle.setText(
                                cacheAutoDeleteDescription(LocketSettings.getCacheAutoDeleteHours()));
                    }
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, null));
    }

    private static String draftAutoDeleteDescription(int hours) {
        if (hours <= 0) {
            return "Off \u2014 Saved drafts are never auto-deleted.";
        }
        return autoDeleteDurationLabel(hours)
                + " \u00B7 Deletes saved drafts older than this interval.";
    }

    private void showDraftAutoDeletePicker(Activity host) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder("Drafts auto-delete")
                .subtitle("Deletes saved drafts older than this interval. Off by default.")
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(Integer.toString(LocketSettings.getDraftAutoDeleteHours()))
                .defaultValue(Integer.toString(LocketSettings.DEFAULT_DRAFT_AUTO_DELETE_HOURS))
                .addPreset("Off (Default)", "0")
                .addPreset("7 days", "168")
                .addPreset("14 days", "336")
                .addPreset("30 days", "720")
                .onSave(val -> {
                    int hours = Integer.parseInt(val);
                    LocketSettings.setDraftAutoDeleteHours(host, hours);
                    LocketPreferences.flush(host);
                    if (draftAutoDeleteSubtitle != null) {
                        draftAutoDeleteSubtitle.setText(
                                draftAutoDeleteDescription(LocketSettings.getDraftAutoDeleteHours()));
                    }
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, null));
    }

    private void refreshStorageUsageSubtitle() {
        final TextView targetSub = cleanStorageSubtitle;
        final Activity host = getHostActivity();
        if (targetSub == null || host == null) {
            return;
        }
        LocketStorageCleaner.measureUsageAsync(host, stats -> {
            Activity live = getHostActivity();
            if (live == null) {
                return;
            }
            live.runOnUiThread(() -> {
                if (!isHostAlive() || !isShowing() || cleanStorageSubtitle != targetSub) {
                    return;
                }
                boolean includeAppCache = LocketSettings.isAutoCleanAppCacheEnabled();
                StringBuilder summary = new StringBuilder();
                summary.append("Logs: ").append(LocketStorageCleaner.formatBytes(stats.logBytes))
                        .append(" \u00B7 Temp cache: ")
                        .append(LocketStorageCleaner.formatBytes(stats.extensionCacheBytes));
                if (includeAppCache) {
                    summary.append(" \u00B7 App cache: ")
                            .append(LocketStorageCleaner.formatBytes(stats.appCacheBytes));
                }
                targetSub.setText(summary.toString());
            });
        });
    }

    private void confirmCleanStorageNow(Activity host) {
        boolean includeAppCache = LocketSettings.isAutoCleanAppCacheEnabled();
        String message = includeAppCache
                ? "Clear saved extension logs, temporary cache files, and Locket app cache "
                        + "older than 1 hour? Saved drafts, bookmarks, custom fonts, and gallery "
                        + "photos are never touched."
                : "Clear saved extension logs and temporary extension cache files? "
                        + "Saved drafts, bookmarks, custom fonts, and gallery photos are never touched.";
        Dialog dialog = LocketUiKit.showConfirmDialog(
                host,
                "Clean logs & cache now",
                message,
                "Clean now",
                "Cancel",
                true,
                () -> LocketStorageCleaner.cleanNowAsync(host, result -> {
                    Activity live = getHostActivity();
                    if (live == null) {
                        return;
                    }
                    live.runOnUiThread(() -> {
                        if (!isHostAlive()) {
                            return;
                        }
                        int count = result.totalDeletedFiles();
                        String toastText = count > 0
                                ? "Cleaned " + count + (count == 1 ? " file (" : " files (")
                                        + LocketStorageCleaner.formatBytes(result.totalFreedBytes())
                                        + " freed)"
                                : "Nothing to clean";
                        Toast.makeText(live, toastText, Toast.LENGTH_SHORT).show();
                        refreshStorageUsageSubtitle();
                    });
                })
        );
        trackChildDialog(dialog);
    }

    private void confirmReset(Activity host) {
        Dialog dialog = LocketUiKit.showConfirmDialog(
                host,
                "Reset settings?",
                "This clears all saved Locket Extra settings back to defaults.",
                "Reset",
                "Cancel",
                true,
                () -> {
                    LocketPreferences.resetToDefaults(host);
                    LocketLogger.setLevel(LocketLogger.LEVEL_NORMAL);
                    LocketPreferences.flush(host);
                    showRestartBanner();
                    Toast.makeText(host, "Settings reset to defaults", Toast.LENGTH_SHORT).show();
                    dismiss();
                }
        );
        trackChildDialog(dialog);
    }

    private void confirmRestart(Activity host) {
        Dialog dialog = LocketUiKit.showConfirmDialog(
                host,
                "Restart Locket",
                "Locket will close and reopen so your pending changes take effect.",
                "Restart",
                "Cancel",
                true,
                this::restartLocket
        );
        trackChildDialog(dialog);
    }

    // ------------------------------------------------------------------
    // Search & filter engine
    // ------------------------------------------------------------------

    private void addFeatureToggle(
            Activity host,
            LinearLayout card,
            FeatureBoolSetting setting,
            String iconName,
            boolean goldAccent,
            String title,
            ToggleMode mode,
            FilterCategory category,
            String extraKeywords,
            BoolCallback afterChange
    ) {
        if (!setting.isApplied()) {
            return;
        }
        View row = ui.addToggleRow(
                card,
                iconName,
                goldAccent ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE_88,
                goldAccent ? LocketTheme.COLOR_GOLD_TINT : LocketTheme.COLOR_WHITE_08,
                title,
                setting.description(),
                mode,
                setting.get(),
                checked -> {
                    setting.set(host, checked);
                    if (afterChange != null) {
                        afterChange.onChanged(checked);
                    }
                },
                mode == ToggleMode.RESTART ? this::showRestartBanner : null
        );
        pauseAffectedRows.add(row);
        registerSearchEntry(
                row,
                null,
                category.label + " " + title + " " + setting.description() + " " + (extraKeywords != null ? extraKeywords : ""),
                "",
                category,
                () -> isBoolModified(setting)
        );
    }

    private void registerSection(LinearLayout parent, String headerTitle, LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        TextView header = ui.addSection(parent, headerTitle, card);
        LocketUiKit.setHeadingRole(header);
        searchSections.add(new SearchSection(header, card));
    }

    private void registerSearchEntry(
            View rowView,
            OptionGroupViews optionGroup,
            String primaryText,
            String subOptionsText,
            FilterCategory category,
            RowGate modifiedCheck
    ) {
        if (rowView == null) {
            return;
        }
        searchEntries.add(new SearchEntry(
                rowView,
                optionGroup,
                normalizeForSearch(primaryText),
                normalizeForSearch(subOptionsText),
                category,
                modifiedCheck
        ));
    }

    private void clearSearch(boolean dismissKeyboard) {
        if (searchInput != null) {
            searchInput.setText("");
            searchInput.clearFocus();
            if (dismissKeyboard) {
                hideSoftKeyboard(searchInput);
            }
        }
        if (sheetContainer != null) {
            sheetContainer.requestFocus();
        }
    }

    private void hideSoftKeyboard(View view) {
        Activity host = getHostActivity();
        if (host == null || view == null) {
            return;
        }
        try {
            InputMethodManager imm = (InputMethodManager) host.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        } catch (RuntimeException ignored) {
        }
    }

    private void applySearchFilter(String rawQuery, boolean resetScroll) {
        String trimmed = normalizeForSearch(rawQuery);
        boolean queryActive = !trimmed.isEmpty();
        boolean categoryActive = activeCategory != FilterCategory.ALL;
        boolean filtering = queryActive || categoryActive;
        if (searchClearBtn != null) {
            searchClearBtn.setVisibility(queryActive ? View.VISIBLE : View.GONE);
        }

        String[] tokens = tokenizeQuery(trimmed);
        int visibleCount = 0;

        for (SearchEntry entry : searchEntries) {
            boolean matchesCategory;
            if (!categoryActive) {
                matchesCategory = true;
            } else if (activeCategory == FilterCategory.MODIFIED) {
                matchesCategory = entry.modifiedCheck != null && entry.modifiedCheck.isAllowed();
            } else {
                matchesCategory = entry.category == activeCategory;
            }
            if (!matchesCategory) {
                entry.rowView.setVisibility(View.GONE);
                if (entry.optionGroup != null) {
                    entry.optionGroup.setSearchExpanded(false);
                    entry.optionGroup.setGroupVisible(false);
                }
                continue;
            }
            if (!queryActive) {
                entry.rowView.setVisibility(View.VISIBLE);
                if (entry.optionGroup != null) {
                    entry.optionGroup.setSearchExpanded(false);
                    entry.optionGroup.setGroupVisible(true);
                }
                visibleCount++;
                continue;
            }
            if (matchesAllTokens(entry.primaryText, entry.subOptionsText, tokens)) {
                entry.rowView.setVisibility(View.VISIBLE);
                if (entry.optionGroup != null) {
                    boolean expandForSub = !entry.subOptionsText.isEmpty()
                            && matchesAnyToken(entry.subOptionsText, tokens);
                    entry.optionGroup.setGroupVisible(true);
                    entry.optionGroup.setSearchExpanded(expandForSub);
                }
                visibleCount++;
            } else {
                entry.rowView.setVisibility(View.GONE);
                if (entry.optionGroup != null) {
                    entry.optionGroup.setSearchExpanded(false);
                    entry.optionGroup.setGroupVisible(false);
                }
            }
        }

        for (SubGroup sg : subGroups) {
            boolean anyRowVisible = false;
            for (View row : sg.rows) {
                if (row != null && row.getVisibility() == View.VISIBLE) {
                    anyRowVisible = true;
                    break;
                }
            }
            sg.headerView.setVisibility(anyRowVisible ? View.VISIBLE : View.GONE);
        }

        for (SearchSection section : searchSections) {
            boolean hasVisible = ui.syncCardDividers(section.card);
            int vis = hasVisible ? View.VISIBLE : View.GONE;
            section.headerView.setVisibility(vis);
            section.card.setVisibility(vis);
        }

        if (searchCountPill != null) {
            if (filtering) {
                searchCountPill.setText(visibleCount == 1 ? "1 match" : (visibleCount + " matches"));
                searchCountPill.setVisibility(View.VISIBLE);
            } else {
                searchCountPill.setVisibility(View.GONE);
            }
        }
        if (emptySearchBtn != null) {
            emptySearchBtn.setText(queryActive ? "Clear search" : "Show all");
        }
        if (emptySearchView != null) {
            emptySearchView.setVisibility(filtering && visibleCount == 0 ? View.VISIBLE : View.GONE);
        }
        if (legendView != null) {
            legendView.setVisibility(filtering ? View.GONE : View.VISIBLE);
        }
        if (resetScroll && contentScrollView != null) {
            contentScrollView.scrollTo(0, 0);
        }
    }

    // ------------------------------------------------------------------
    // Dynamic subtitle sync (off-thread I/O + UI-thread update)
    // ------------------------------------------------------------------

    private void refreshDynamicSubtitlesAsync() {
        Activity host = getHostActivity();
        if (host == null) {
            return;
        }
        final Context appCtx = host.getApplicationContext() != null ? host.getApplicationContext() : host;
        final boolean needBookmarks = bookmarksToolSubtitle != null || bookmarksOptionChip != null;
        final boolean needVip = vipToolSubtitle != null;
        final boolean needDrafts = savedDraftsToolSubtitle != null || savedDraftsOptionChip != null;
        final boolean needFont = customFontToolSubtitle != null || customFontValueChip != null;
        if (!needBookmarks && !needVip && !needDrafts && !needFont) {
            return;
        }
        DIALOG_IO_EXECUTOR.execute(() -> {
            if (needBookmarks) {
                LocketBookmarksStore.init(appCtx);
            }
            if (needVip) {
                LocketVipStore.init(appCtx);
            }
            if (needDrafts) {
                LocketDraftStore.init(appCtx);
            }
            final int bmCount = needBookmarks ? LocketBookmarksStore.getCount(appCtx) : 0;
            final int vipCount = needVip ? LocketVipStore.getVipCount() : 0;
            final int vipSaved = needVip ? LocketVipStore.getSavedVipCount() : 0;
            final int draftCount = needDrafts ? LocketDraftStore.getDraftCount() : 0;
            final String fontImportSub = needFont ? buildCustomFontImportSubtitle(appCtx) : null;
            final String fontChipText = needFont ? currentFontLabel(appCtx) : null;

            Activity live = getHostActivity();
            if (live == null) {
                return;
            }
            live.runOnUiThread(() -> {
                if (!isShowing() || !isHostAlive()) {
                    return;
                }
                refreshStorageUsageSubtitle();
                if (needBookmarks) {
                    String bmSub = bmCount <= 0
                            ? "No bookmarked moments yet \u2014 tap bookmark in History"
                            : bmCount + (bmCount == 1 ? " saved moment cached offline" : " saved moments cached offline");
                    if (bookmarksToolSubtitle != null) {
                        bookmarksToolSubtitle.setText(bmSub);
                    }
                    if (bookmarksOptionChip != null) {
                        bookmarksOptionChip.setText(bmCount > 0 ? (bmCount + " saved") : "Open");
                    }
                }
                if (needVip && vipToolSubtitle != null) {
                    vipToolSubtitle.setText((LocketSettings.VIP_AUTO_SAVE.get() ? "ON" : "OFF")
                            + " \u00B7 " + vipCount + (vipCount == 1 ? " VIP" : " VIPs")
                            + " \u00B7 " + vipSaved + " archived \u00B7 " + buildVipFolderPreviewNow());
                }
                if (needDrafts) {
                    String draftSub = formatSavedDraftsDescription(draftCount, LocketDraftStore.MAX_DRAFTS);
                    if (savedDraftsToolSubtitle != null) {
                        savedDraftsToolSubtitle.setText(draftSub);
                    }
                    if (savedDraftsOptionChip != null) {
                        savedDraftsOptionChip.setText(draftCount > 0 ? (draftCount + " saved") : "Open");
                    }
                }
                if (needFont) {
                    if (customFontToolSubtitle != null && fontImportSub != null) {
                        customFontToolSubtitle.setText(fontImportSub);
                    }
                    if (customFontValueChip != null && fontChipText != null) {
                        customFontValueChip.setText(fontChipText);
                    }
                }
            });
        });
    }

    private void syncLiveSubtitlesImmediate() {
        syncHistoryFilterUi();
        syncSpoofSubtitles();
        syncVipFolderUi();
        if (customCaptionsSwitch != null) {
            customCaptionsSwitch.setChecked(LocketSettings.CUSTOM_CAPTIONS_STUDIO.get(), false);
        }
        if (customCaptionsToolSubtitle != null) {
            customCaptionsToolSubtitle.setText(buildCustomCaptionsSubtitle());
        }
        if (customCaptionsOptionChip != null) {
            customCaptionsOptionChip.setText(buildCustomCaptionsChipLabel());
        }
        if (customCaptionsOptionGroup != null) {
            customCaptionsOptionGroup.refreshSummary(buildCustomCaptionsChipLabel());
        }
        if (customQuickReactionsSwitch != null) {
            customQuickReactionsSwitch.setChecked(LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.get(), false);
        }
        if (rcExplorerSubtitle != null) {
            rcExplorerSubtitle.setText(buildRcExplorerSubtitle());
        }
        if (configOverridesSubtitle != null) {
            configOverridesSubtitle.setText(buildConfigOverridesSubtitle());
        }
        if (restartBanner != null && pendingRestart) {
            restartBanner.setVisibility(View.VISIBLE);
        }
    }

    private void syncHistoryFilterUi() {
        String summary = LocketHistoryFilterDialog.getActiveFilterSummary();
        if (historyFilterToolSubtitle != null) {
            historyFilterToolSubtitle.setText(summary);
        }
        if (historyFilterOptionChip != null) {
            historyFilterOptionChip.setText(summary);
        }
    }

    private void syncVipFolderUi() {
        String preview = buildVipFolderPreviewNow();
        if (vipAutoSaveSwitch != null) {
            vipAutoSaveSwitch.setChecked(LocketSettings.VIP_AUTO_SAVE.get(), false);
        }
        if (vipPerPersonSwitch != null) {
            vipPerPersonSwitch.setChecked(LocketSettings.VIP_PER_PERSON_SUBFOLDER.get(), false);
        }
        if (vipPerPersonSubtitle != null) {
            vipPerPersonSubtitle.setText("Save into " + preview);
        }
        if (vipFolderOptionChip != null) {
            vipFolderOptionChip.setText(LocketSettings.VIP_SAVE_BASE_DIR.description());
        }
        if (vipOptionGroup != null) {
            vipOptionGroup.refreshSummary("Folder: " + preview);
        }
        if (vipToolSubtitle != null) {
            refreshDynamicSubtitlesAsync();
        }
    }

    private void syncSpoofSubtitles() {
        if (locationSpoofToolSubtitle != null) {
            locationSpoofToolSubtitle.setText(buildLocationSpoofSubtitle());
        }
        if (locationSpoofOptionChip != null) {
            locationSpoofOptionChip.setText(buildLocationSpoofChip());
        }
        if (locationSpoofSwitch != null) {
            locationSpoofSwitch.setChecked(LocketSettings.LOCATION_SPOOF_ENABLED.get(), false);
        }
        if (streakSpoofToolSubtitle != null) {
            streakSpoofToolSubtitle.setText(buildStreakSpoofSubtitle());
        }
        if (streakSpoofOptionChip != null) {
            streakSpoofOptionChip.setText(LocketSettings.STREAK_SPOOF_DAYS.description());
        }
        if (streakSpoofSwitch != null) {
            streakSpoofSwitch.setChecked(LocketSettings.STREAK_SPOOF_ENABLED.get(), false);
        }
        if (timeSpoofToolSubtitle != null) {
            timeSpoofToolSubtitle.setText(buildTimeSpoofSubtitle());
        }
        if (timeSpoofOptionChip != null) {
            timeSpoofOptionChip.setText(LocketSettings.TIME_SPOOF_MILLIS.description());
        }
        if (timeSpoofSwitch != null) {
            timeSpoofSwitch.setChecked(LocketSettings.TIME_SPOOF_ENABLED.get(), false);
        }
        for (Runnable r : liveRefreshCallbacks) {
            r.run();
        }
    }

    private void launchFontFilePickerGuarded(Activity host) {
        final WeakReference<LocketExtraDialog> dialogRef = new WeakReference<>(this);
        LocketFonts.launchFontFilePicker(host, () -> {
            LocketExtraDialog dialog = dialogRef.get();
            if (dialog == null || !dialog.isShowing() || !dialog.isHostAlive()) {
                return;
            }
            Activity live = dialog.getHostActivity();
            if (live == null) {
                return;
            }
            dialog.syncFontUi(live);
            dialog.showRestartBanner();
        });
    }

    private void syncFontUi(Context ctx) {
        if (customFontToolSubtitle != null) {
            customFontToolSubtitle.setText(buildCustomFontImportSubtitle(ctx));
        }
        if (customFontValueChip != null) {
            customFontValueChip.setText(currentFontLabel(ctx));
        }
    }

    private void onCustomCaptionsChanged() {
        String chipLabel = buildCustomCaptionsChipLabel();
        if (customCaptionsSwitch != null) {
            customCaptionsSwitch.setChecked(LocketSettings.CUSTOM_CAPTIONS_STUDIO.get(), false);
        }
        if (customCaptionsToolSubtitle != null) {
            customCaptionsToolSubtitle.setText(buildCustomCaptionsSubtitle());
        }
        if (customCaptionsOptionChip != null) {
            customCaptionsOptionChip.setText(chipLabel);
        }
        if (customCaptionsOptionGroup != null) {
            customCaptionsOptionGroup.refreshSummary(chipLabel);
        }
        if (!LocketCaptionPresets.isLiveSyncAvailable()) {
            showRestartBanner();
        }
    }

    private void showRestartBanner() {
        pendingRestart = true;
        if (restartBanner != null) {
            restartBanner.setVisibility(View.VISIBLE);
        }
    }

    private void applyPausedVisualState(boolean paused) {
        if (headerStatusPill != null) {
            headerStatusPill.setText(paused ? "PAUSED" : "LIVE");
            headerStatusPill.setTextColor(paused ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_LIVE_TEXT);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(paused ? LocketTheme.COLOR_GOLD_TINT : LocketTheme.COLOR_LIVE_BG);
            bg.setCornerRadius(theme.dp(8));
            headerStatusPill.setBackground(bg);
        }
        if (pausedBanner != null) {
            pausedBanner.setVisibility(paused ? View.VISIBLE : View.GONE);
        }
        float alpha = paused ? 0.45f : 1.0f;
        for (View row : pauseAffectedRows) {
            row.setAlpha(alpha);
        }
        for (OptionGroupViews group : pauseAffectedOptionGroups) {
            group.setActive(!paused);
        }
        updateViewfinderIconsGroupState();
        updateQuickActionPillGroupState();
        updateAlwaysOnFlashGroupState();
    }

    private void updateViewfinderIconsGroupState() {
        if (viewfinderIconsGroup != null) {
            boolean active = !LocketSettings.PAUSED.get() && LocketSettings.VIEWFINDER_ICONS_VISIBLE.get();
            viewfinderIconsGroup.setActive(active);
        }
    }

    private void updateQuickActionPillGroupState() {
        if (quickActionPillGroup != null) {
            boolean active = !LocketSettings.PAUSED.get() && LocketSettings.QUICK_ACTION_PILL.get();
            quickActionPillGroup.setActive(active);
        }
    }

    private void updateAlwaysOnFlashGroupState() {
        if (alwaysOnFlashGroup != null) {
            boolean active = !LocketSettings.PAUSED.get() && LocketSettings.ALWAYS_ON_FLASH.get();
            alwaysOnFlashGroup.setActive(active);
        }
    }

    // ------------------------------------------------------------------
    // Formatters & utilities
    // ------------------------------------------------------------------

    private static boolean isBoolModified(BoolSetting setting) {
        return setting.get() != setting.defaultValue();
    }

    private static View rowFromSubtitle(TextView subtitle) {
        return (View) subtitle.getParent().getParent();
    }

    private static View rowFromChip(TextView chip) {
        return (View) chip.getParent();
    }

    private String buildViewfinderIconsSummary() {
        StringBuilder sb = new StringBuilder(48);
        appendSummaryItem(sb, LocketSettings.DRAWER_SHOW_GRID.get(), "Grid");
        appendSummaryItem(sb, LocketSettings.DRAWER_SHOW_TIMER.get(), "Timer");
        appendSummaryItem(sb, LocketSettings.DRAWER_SHOW_MIC.get(), "Mic");
        appendSummaryItem(sb, LocketSettings.DRAWER_SHOW_DRAFTS.get(), "Drafts");
        return sb.length() > 0 ? sb.toString() : "All tools hidden";
    }

    private String buildAlwaysOnFlashSummary() {
        StringBuilder sb = new StringBuilder(48);
        sb.append("Hold ").append(LocketSettings.TORCH_HOLD_DELAY_MS.get()).append(" ms");
        if (LocketSettings.TORCH_AUTO_OFF_AFTER_CAPTURE.get()) {
            sb.append(" \u00B7 Auto-off");
        }
        sb.append(LocketSettings.TORCH_FRONT_BRIGHTNESS_BOOST.get()
                ? " \u00B7 Front boost ON"
                : " \u00B7 Front boost OFF");
        return sb.toString();
    }

    private static void appendSummaryItem(StringBuilder sb, boolean include, String label) {
        if (!include) {
            return;
        }
        if (sb.length() > 0) {
            sb.append(" \u00B7 ");
        }
        sb.append(label);
    }

    private String buildQuickActionPillSummary() {
        StringBuilder sb = new StringBuilder(32);
        if (LocketSettings.PILL_SHOW_BOOKMARK.isApplied() && LocketSettings.PILL_SHOW_BOOKMARK.get()) {
            sb.append("Bookmark");
        }
        if (LocketSettings.PILL_SHOW_SEARCH.isApplied() && LocketSettings.PILL_SHOW_SEARCH.get()) {
            if (sb.length() > 0) {
                sb.append(" \u00B7 ");
            }
            sb.append("Search");
        }
        if (LocketSettings.PILL_SHOW_VIP.isApplied() && LocketSettings.PILL_SHOW_VIP.get()) {
            if (sb.length() > 0) {
                sb.append(" \u00B7 ");
            }
            sb.append("VIP");
        }
        return sb.length() > 0 ? sb.toString() : "All buttons hidden";
    }

    private String buildVipFolderPreviewNow() {
        return formatVipFolderPreview(
                LocketSettings.VIP_SAVE_BASE_DIR.get(),
                LocketSettings.VIP_PER_PERSON_SUBFOLDER.get()
        );
    }

    private String buildVipPreviewSummary() {
        return (LocketSettings.VIP_AUTO_SAVE.get() ? "ON" : "OFF") + " \u00B7 " + buildVipFolderPreviewNow();
    }

    private String buildCustomCaptionsSubtitle() {
        int userCount = LocketCaptionPresets.parseCustomCards(LocketSettings.CUSTOM_CAPTIONS_SPEC.get()).size();
        int patchCount = LocketCaptionPresets.parseCustomCards(LocketCaptionPresets.getPatchCustomPresets()).size();
        if (userCount <= 0 && patchCount <= 0) {
            return "0 / " + LocketCaptionPresets.MAX_CUSTOM_CARDS + " cards \u00B7 design emoji & gradient captions";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(userCount).append(" / ").append(LocketCaptionPresets.MAX_CUSTOM_CARDS)
                .append(userCount == 1 ? " studio card" : " studio cards");
        if (patchCount > 0) {
            sb.append(" (+").append(patchCount).append(" patch)");
        }
        return sb.toString();
    }

    private String buildCustomCaptionsChipLabel() {
        int count = LocketCaptionPresets.parseCustomCards(LocketSettings.CUSTOM_CAPTIONS_SPEC.get()).size();
        return count > 0 ? (count + " cards") : "Open";
    }

    private String buildLocationSpoofChip() {
        return LocketSettings.hasSpoofCoordinates()
                ? String.format(Locale.US, "%.4f, %.4f",
                LocketSettings.getSpoofLatitude(), LocketSettings.getSpoofLongitude())
                : "Real location";
    }

    private String buildLocationSpoofSubtitle() {
        return (LocketSettings.LOCATION_SPOOF_ENABLED.get() ? "ON" : "OFF")
                + " \u00B7 " + buildLocationSpoofChip();
    }

    private String buildStreakSpoofSubtitle() {
        return (LocketSettings.STREAK_SPOOF_ENABLED.get() ? "ON" : "OFF")
                + " \u00B7 " + LocketSettings.STREAK_SPOOF_DAYS.description();
    }

    private String buildTimeSpoofSubtitle() {
        return (LocketSettings.TIME_SPOOF_ENABLED.get() ? "ON" : "OFF")
                + " \u00B7 " + LocketSettings.TIME_SPOOF_MILLIS.description();
    }

    private String buildCustomFontImportSubtitle(Context ctx) {
        return LocketFonts.hasCustomImportedFont(ctx)
                ? "Custom font file imported \u2014 tap to replace"
                : "Select a .ttf or .otf file from device storage";
    }

    private String currentFontLabel(Context ctx) {
        String family = LocketFonts.normalizeFontFamily(LocketSettings.CUSTOM_FONT.get());
        if (LocketFonts.FAMILY_CUSTOM_FILE.equals(family)) {
            return LocketFonts.hasCustomImportedFont(ctx)
                    ? fontDisplayName(LocketFonts.FAMILY_CUSTOM_FILE)
                    : fontDisplayName(LocketFonts.FAMILY_DEFAULT);
        }
        return fontDisplayName(family);
    }

    private String buildRcExplorerSubtitle() {
        Map<String, String> snapshot = LocketSettings.getLastSnapshot();
        return snapshot == null
                ? "No snapshot captured yet"
                : snapshot.size() + " feature-config keys captured";
    }

    private String buildConfigOverridesSubtitle() {
        return formatOverridesDescription(LocketSettings.getConfigOverrides().size());
    }

    private String buildRecordVideoSummary() {
        return LocketSettings.VIDEO_BITRATE.get() + " kbps \u00B7 "
                + LocketSettings.MAX_VIDEO_LENGTH_SECONDS.get() + " s max";
    }

    private String formatVideoSizeChip() {
        int size = LocketSettings.VIDEO_SIZE.get();
        return size <= 0 ? "Auto (6 MiB)" : (size + "\u00D7" + size);
    }

    private String formatZoomStopsChip() {
        String raw = LocketSettings.getZoomTapStopsText();
        if (raw.isEmpty()) {
            return "0.5\u00D7 \u00B7 1\u00D7 \u00B7 2\u00D7 \u00B7 3\u00D7";
        }
        try {
            return LocketOptionPickerDialog.formatZoomStopsDisplay(raw);
        } catch (IllegalArgumentException ignored) {
            return raw;
        }
    }

    private String formatZoomStopsEditableCurrent() {
        String raw = LocketSettings.getZoomTapStopsText();
        if (raw.isEmpty()) {
            return "0.5, 1, 2, 3";
        }
        try {
            return LocketOptionPickerDialog.formatZoomStopsEditable(raw);
        } catch (IllegalArgumentException ignored) {
            return raw;
        }
    }

    private String formatQuickReactionsSummary() {
        List<String> list = LocketSettings.getCustomQuickReactionsList();
        return list.isEmpty() ? "Not set" : String.join(" ", list);
    }

    private String formatWidgetNightHours() {
        return LocketSettings.WIDGET_NIGHT_START_HOUR.get() + ":00 \u2013 "
                + LocketSettings.WIDGET_NIGHT_END_HOUR.get() + ":00";
    }

    private static String goldColorLabel(String hex) {
        if (hex != null) {
            String upper = hex.toUpperCase(Locale.US);
            for (String[] opt : LocketSettings.GOLD_COLOR_OPTIONS) {
                if (opt[0].equals(upper)) {
                    return opt[1];
                }
            }
        }
        return "Locket yellow";
    }

    private void invalidateFilmTint(Activity host) {
        Window activityWindow = host.getWindow();
        View decor = activityWindow != null ? activityWindow.getDecorView() : null;
        View tint = decor != null ? decor.findViewWithTag(LocketFilmStyle.TINT_TAG) : null;
        if (tint != null) {
            tint.invalidate();
        }
    }

    private void notifyWidgetChanged(Activity host) {
        LocketPreferences.flush(host);
        LocketCustomWidget.requestWidgetRefresh(host);
    }

    private void restartLocket() {
        Activity host = getHostActivity();
        if (host == null) {
            return;
        }
        if (!LocketPreferences.flush(host)) {
            Toast.makeText(host, "Couldn't save settings. Try again.", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent launch = host.getPackageManager().getLaunchIntentForPackage(host.getPackageName());
        if (launch == null) {
            Toast.makeText(host, "Couldn't restart Locket.", Toast.LENGTH_SHORT).show();
            return;
        }
        pendingRestart = false;
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        dismiss();
        LocketLogger.flushQuietly(500L);
        host.startActivity(launch);
        host.finishAffinity();
        Process.killProcess(Process.myPid());
    }

    private void openExternalUrl(Activity host, String url, String fallbackLabel) {
        try {
            host.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException | SecurityException ignored) {
            copyTextWithToast(host, fallbackLabel, url, "No browser found \u2014 copied " + fallbackLabel);
        }
    }

    private void copyTextWithToast(Activity host, String clipLabel, String text, String toastMessage) {
        try {
            ClipboardManager clipboard = (ClipboardManager) host.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText(clipLabel, text));
                if (toastMessage != null && !toastMessage.isEmpty()
                        && LocketUiKit.shouldShowClipboardToast()) {
                    Toast.makeText(host, toastMessage, Toast.LENGTH_SHORT).show();
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    private String appVersion(Activity host) {
        try {
            String version = host.getPackageManager().getPackageInfo(host.getPackageName(), 0).versionName;
            return version == null || version.isEmpty() ? "unknown" : version;
        } catch (PackageManager.NameNotFoundException ignored) {
            return "unknown";
        }
    }

    private String bundleVersion() {
        return BuildConfig.BUNDLE_VERSION.isEmpty() ? "unknown" : BuildConfig.BUNDLE_VERSION;
    }

    // ------------------------------------------------------------------
    // Compact dark bottom-sheet helper for inline multi-field dialogs
    // ------------------------------------------------------------------

    private abstract static class SimpleModalSheet extends LocketBaseSheetDialog {
        private final boolean imeEnabled;

        SimpleModalSheet(Activity host, LocketTheme theme, String titleText, String subtitleText, boolean imeEnabled) {
            super(host, theme);
            this.imeEnabled = imeEnabled;

            FrameLayout backdrop = new FrameLayout(host);
            backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            backdrop.setOnClickListener(v -> dismiss());
            this.backdropView = backdrop;

            LinearLayout sheet = new LinearLayout(host);
            sheet.setOrientation(LinearLayout.VERTICAL);
            sheet.setClickable(true);
            sheet.setBackground(theme.buildSheetBackground());
            FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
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
            titles.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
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
            header.addView(ui.buildCloseButton("Close", this::dismiss));
            dragHandle.addView(header);
            attachSwipeToDismiss(dragHandle);
            sheet.addView(dragHandle);

            ScrollView scroll = new ScrollView(host);
            scroll.setVerticalScrollBarEnabled(false);
            scroll.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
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

        protected LinearLayout buildModalActionRow(
                Activity a, String secondaryLabel, String primaryLabel, Runnable onSecondary, Runnable onPrimary) {
            LinearLayout row = new LinearLayout(a);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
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
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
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
