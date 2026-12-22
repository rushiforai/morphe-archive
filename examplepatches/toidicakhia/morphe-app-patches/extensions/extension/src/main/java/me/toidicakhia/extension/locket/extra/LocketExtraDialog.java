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
import me.toidicakhia.extension.locket.LocketLocale;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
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

    private static final ExecutorService DIALOG_IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketExtraDialogIO");
        t.setDaemon(true);
        return t;
    });

    private static volatile boolean pendingRestart;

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

    private static String localizedSavedDraftsDescription(int count, int maxDrafts) {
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

    private static String localizedLogAutoDeleteDescription(int hours) {
        if (hours <= 0) {
            return LocketStrings.t("locket.off_saved_logs_are_kept_until_cleared_manually");
        }
        return LocketStrings.t("locket.s_auto_deletes_older_extension_and_exported_logs",
                localizedAutoDeleteDuration(hours));
    }

    private static String localizedCacheAutoDeleteDescription(int hours) {
        if (hours <= 0) {
            return LocketStrings.t("locket.off_temporary_extension_files_are_kept_until_cleared_manuall");
        }
        return LocketStrings.t("locket.s_prunes_extension_temp_files_preserving_files_1h_old",
                localizedAutoDeleteDuration(hours));
    }

    private static String localizedDraftAutoDeleteDescription(int hours) {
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
    private static String localizedFontDisplayName(String family) {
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
            syncLiveSubtitlesImmediate(false);
        }
    }

    // ------------------------------------------------------------------
    // Root layout construction
    // ------------------------------------------------------------------

    private void buildUi(Activity host) {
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
                hideSoftKeyboard(v);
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
        LinearLayout.LayoutParams countLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        countLp.rightMargin = theme.dp(6);
        countPill.setLayoutParams(countLp);
        countPill.setVisibility(View.GONE);
        this.searchCountPill = countPill;
        bar.addView(countPill);

        View clearBtn = ui.buildIconTouchButton("ic_close_v2", LocketTheme.COLOR_WHITE_60, LocketTheme.COLOR_WHITE_08,
                theme.dp(24), theme.dp(11), LocketStrings.t("locket.clear_search"), () -> clearSearch(true));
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
                LocketStrings.t("locket.pause_locket_extra"),
                LocketSettings.PAUSED.localizedDescription(),
                ToggleMode.RESTART,
                LocketSettings.PAUSED.get(),
                checked -> {
                    LocketSettings.PAUSED.set(host, checked);
                    applyPausedVisualState(checked);
                    LocketQuickActionPill.refresh();
                    LocketViewfinderDrawer.refresh();
                    LocketGridOverlay.apply(host);
                    LocketTimer.refresh(host);
                    LocketAlwaysOnFlash.refresh();
                    LocketZoomPicker.refresh();
                    LocketMicrophone.refresh();
                    LocketAccountPrivacy.invalidate(host);
                    LocketGhostMode.install(host);
                    LocketCaptionPresets.pushLiveCustomCaptions();
                },
                this::showRestartBanner);
        registerSearchEntry(pauseRow, null, "master pause locket extra skip runtime hooks disable all", "",
                FilterCategory.MASTER, () -> isBoolModified(LocketSettings.PAUSED));

        if (LocketSettings.isViewfinderDrawerPatchApplied()) {
            View vfRow = ui.addToggleRow(
                    card,
                    "ic_photo_camera",
                    LocketTheme.COLOR_WHITE_88,
                    LocketTheme.COLOR_WHITE_08,
                    LocketStrings.t("locket.viewfinder_icons"),
                    LocketSettings.VIEWFINDER_ICONS_VISIBLE.localizedDescription(),
                    ToggleMode.LIVE,
                    LocketSettings.VIEWFINDER_ICONS_VISIBLE.get(),
                    checked -> {
                        LocketSettings.VIEWFINDER_ICONS_VISIBLE.set(host, checked);
                        updateViewfinderIconsGroupState();
                        LocketViewfinderDrawer.refresh();
                    },
                    null);
            pauseAffectedRows.add(vfRow);

            final OptionGroupViews vfGroup = ui.addCollapsibleOptionGroup(card, buildViewfinderIconsSummary());
            this.viewfinderIconsGroup = vfGroup;
            vfGroup.setLazyContentBuilder(() -> {
                ui.addOptionToggleRow(
                        vfGroup.trayContainer,
                        LocketStrings.t("locket.grid"),
                        LocketSettings.DRAWER_SHOW_GRID.localizedDescription(),
                        LocketSettings.DRAWER_SHOW_GRID.get(),
                        checked -> {
                            LocketSettings.DRAWER_SHOW_GRID.set(host, checked);
                            vfGroup.refreshSummary(buildViewfinderIconsSummary());
                            LocketViewfinderDrawer.refresh();
                        },
                        null);
                ui.addOptionToggleRow(
                        vfGroup.trayContainer,
                        LocketStrings.t("locket.timer"),
                        LocketSettings.DRAWER_SHOW_TIMER.localizedDescription(),
                        LocketSettings.DRAWER_SHOW_TIMER.get(),
                        checked -> {
                            LocketSettings.DRAWER_SHOW_TIMER.set(host, checked);
                            vfGroup.refreshSummary(buildViewfinderIconsSummary());
                            LocketViewfinderDrawer.refresh();
                        },
                        null);
                ui.addOptionToggleRow(
                        vfGroup.trayContainer,
                        LocketStrings.t("locket.mic"),
                        LocketSettings.DRAWER_SHOW_MIC.localizedDescription(),
                        LocketSettings.DRAWER_SHOW_MIC.get(),
                        checked -> {
                            LocketSettings.DRAWER_SHOW_MIC.set(host, checked);
                            vfGroup.refreshSummary(buildViewfinderIconsSummary());
                            LocketViewfinderDrawer.refresh();
                        },
                        null);
                ui.addOptionToggleRow(
                        vfGroup.trayContainer,
                        LocketStrings.t("locket.drafts"),
                        LocketSettings.DRAWER_SHOW_DRAFTS.localizedDescription(),
                        LocketSettings.DRAWER_SHOW_DRAFTS.get(),
                        checked -> {
                            LocketSettings.DRAWER_SHOW_DRAFTS.set(host, checked);
                            vfGroup.refreshSummary(buildViewfinderIconsSummary());
                            LocketViewfinderDrawer.refresh();
                        },
                        null);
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
                            || isBoolModified(LocketSettings.DRAWER_SHOW_DRAFTS));
        }

        if (LocketSettings.QUICK_ACTION_PILL.isApplied()
                || LocketSettings.HISTORY_SEARCH_BOOKMARKS.isApplied()
                || LocketSettings.VIP_AUTO_SAVE.isApplied()) {
            View pillRow = ui.addToggleRow(
                    card,
                    "ic_sparkle",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.quick_action_pill"),
                    LocketSettings.QUICK_ACTION_PILL.localizedDescription(),
                    ToggleMode.LIVE,
                    LocketSettings.QUICK_ACTION_PILL.get(),
                    checked -> {
                        LocketSettings.QUICK_ACTION_PILL.set(host, checked);
                        updateQuickActionPillGroupState();
                        LocketQuickActionPill.refresh();
                    },
                    null);
            pauseAffectedRows.add(pillRow);

            final OptionGroupViews pillGroup = ui.addCollapsibleOptionGroup(card, buildQuickActionPillSummary());
            this.quickActionPillGroup = pillGroup;
            pillGroup.setLazyContentBuilder(() -> {
                if (LocketSettings.PILL_SHOW_BOOKMARK.isApplied()) {
                    ui.addOptionToggleRow(
                            pillGroup.trayContainer,
                            LocketStrings.t("locket.bookmark_button"),
                            LocketSettings.PILL_SHOW_BOOKMARK.localizedDescription(),
                            LocketSettings.PILL_SHOW_BOOKMARK.get(),
                            checked -> {
                                LocketSettings.PILL_SHOW_BOOKMARK.set(host, checked);
                                pillGroup.refreshSummary(buildQuickActionPillSummary());
                                LocketQuickActionPill.refresh();
                            },
                            null);
                }
                if (LocketSettings.PILL_SHOW_SEARCH.isApplied()) {
                    ui.addOptionToggleRow(
                            pillGroup.trayContainer,
                            LocketStrings.t("locket.search_button"),
                            LocketSettings.PILL_SHOW_SEARCH.localizedDescription(),
                            LocketSettings.PILL_SHOW_SEARCH.get(),
                            checked -> {
                                LocketSettings.PILL_SHOW_SEARCH.set(host, checked);
                                pillGroup.refreshSummary(buildQuickActionPillSummary());
                                LocketQuickActionPill.refresh();
                            },
                            null);
                }
                if (LocketSettings.PILL_SHOW_VIP.isApplied()) {
                    ui.addOptionToggleRow(
                            pillGroup.trayContainer,
                            LocketStrings.t("locket.add_to_vip_button"),
                            LocketSettings.PILL_SHOW_VIP.localizedDescription(),
                            LocketSettings.PILL_SHOW_VIP.get(),
                            checked -> {
                                LocketSettings.PILL_SHOW_VIP.set(host, checked);
                                pillGroup.refreshSummary(buildQuickActionPillSummary());
                                LocketQuickActionPill.refresh();
                            },
                            null);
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
                            || isBoolModified(LocketSettings.PILL_SHOW_VIP));
        }

        addDisplayLanguageRow(host, card);

        registerSection(content, LocketStrings.t("locket.master_2"), card);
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
            View subHeader = ui.addSubGroupHeader(toolsCard, LocketStrings.t("locket.captions_spoofers"));
            List<View> groupRows = new ArrayList<>();
            if (hasCustomCaptions) {
                customCaptionsToolSubtitle = ui.addActionRow(toolsCard, "ic_text", LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.custom_captions_studio"), buildCustomCaptionsSubtitle(),
                        LocketTheme.COLOR_WHITE,
                        () -> trackChildDialog(LocketCustomCaptionsDialog.show(host, this::onCustomCaptionsChanged)));
                View row = rowFromSubtitle(customCaptionsToolSubtitle);
                groupRows.add(row);
                pauseAffectedRows.add(row);
                registerSearchEntry(row, null, "tools custom captions studio presets gradient emoji cards picker", "",
                        FilterCategory.TOOLS, () -> !LocketSettings.CUSTOM_CAPTIONS_SPEC.get().isEmpty());
            }
            if (hasLocationSpoof) {
                locationSpoofToolSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_location",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        LocketStrings.t("locket.location_spoofer"),
                        buildLocationSpoofSubtitle(),
                        LocketTheme.COLOR_WHITE,
                        () -> trackChildDialog(LocketSpoofDialogs.showLocationSpoofer(host, () -> {
                            syncSpoofSubtitles();
                            showRestartBanner();
                        })));
                View row = rowFromSubtitle(locationSpoofToolSubtitle);
                groupRows.add(row);
                pauseAffectedRows.add(row);
                registerSearchEntry(row, null,
                        "tools location spoofer coordinates weather city tokyo paris seoul fake gps", "",
                        FilterCategory.TOOLS,
                        () -> LocketSettings.LOCATION_SPOOF_ENABLED.get() || LocketSettings.hasSpoofCoordinates());
            }
            if (hasStreakSpoof) {
                streakSpoofToolSubtitle = ui.addActionRow(toolsCard, "ic_flame", LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.streak_spoofer"), buildStreakSpoofSubtitle(),
                        LocketTheme.COLOR_WHITE,
                        () -> trackChildDialog(LocketSpoofDialogs.showStreakSpoofer(host, this::syncSpoofSubtitles)));
                View row = rowFromSubtitle(streakSpoofToolSubtitle);
                groupRows.add(row);
                pauseAffectedRows.add(row);
                registerSearchEntry(
                        row,
                        null,
                        "tools streak spoofer days count fire flame",
                        "",
                        FilterCategory.TOOLS,
                        () -> LocketSettings.STREAK_SPOOF_ENABLED.get() || LocketSettings.STREAK_SPOOF_DAYS.get() > 0);
            }
            if (hasTimeSpoof) {
                timeSpoofToolSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_clock",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        LocketStrings.t("locket.time_spoofer"),
                        buildTimeSpoofSubtitle(),
                        LocketTheme.COLOR_WHITE,
                        () -> trackChildDialog(LocketSpoofDialogs.showTimeSpoofer(host, () -> {
                            syncSpoofSubtitles();
                            showRestartBanner();
                        })));
                View row = rowFromSubtitle(timeSpoofToolSubtitle);
                groupRows.add(row);
                pauseAffectedRows.add(row);
                registerSearchEntry(
                        row,
                        null,
                        "tools time spoofer freeze clock date timestamp overlay",
                        "",
                        FilterCategory.TOOLS,
                        () -> LocketSettings.TIME_SPOOF_ENABLED.get() || LocketSettings.TIME_SPOOF_MILLIS.get() > 0L);
            }
            if (hasCustomFont) {
                customFontToolSubtitle = ui.addActionRow(toolsCard, "ic_font", LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.import_custom_font_ttf_otf"),
                        buildCustomFontImportSubtitle(host),
                        LocketTheme.COLOR_WHITE, () -> launchFontFilePickerGuarded(host));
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
                                LocketFonts.normalizeFontFamily(LocketSettings.CUSTOM_FONT.get())));
            }
            subGroups.add(new SubGroup(subHeader, groupRows));
        }

        // 2b. History, Bookmarks & VIP
        boolean hasHistorySearch = LocketSettings.HISTORY_SEARCH_BOOKMARKS.isApplied();
        boolean hasVip = LocketSettings.VIP_AUTO_SAVE.isApplied();
        boolean hasDrafts = LocketSettings.MOMENT_DRAFTS.isApplied();
        if (hasHistorySearch || hasVip || hasDrafts) {
            View subHeader = ui.addSubGroupHeader(toolsCard, LocketStrings.t("locket.history_bookmarks_vip"));
            List<View> groupRows = new ArrayList<>();
            if (hasHistorySearch) {
                bookmarksToolSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_bookmark",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        LocketStrings.t("locket.bookmarks_vault"),
                        LocketStrings.t("locket.browse_offline_cached_bookmarked_moments"),
                        LocketTheme.COLOR_WHITE,
                        () -> trackChildDialog(LocketBookmarksDialog.show(host, () -> {
                            refreshDynamicSubtitlesAsync();
                            LocketQuickActionPill.refresh();
                        })));
                View bmRow = rowFromSubtitle(bookmarksToolSubtitle);
                groupRows.add(bmRow);
                pauseAffectedRows.add(bmRow);
                registerSearchEntry(bmRow, null, "tools bookmarks vault favorites saved moments offline backup gallery",
                        "", FilterCategory.TOOLS, null);

                historyFilterToolSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_search",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        LocketStrings.t("locket.history_search_filters"),
                        LocketHistoryFilterDialog.getActiveFilterSummaryLocalized(),
                        LocketTheme.COLOR_WHITE,
                        () -> trackChildDialog(LocketHistoryFilterDialog.show(host, () -> {
                            syncHistoryFilterUi();
                            LocketQuickActionPill.refresh();
                        })));
                View hfRow = rowFromSubtitle(historyFilterToolSubtitle);
                groupRows.add(hfRow);
                pauseAffectedRows.add(hfRow);
                registerSearchEntry(hfRow, null,
                        "tools history search filter caption overlay photo video date range bookmarked", "",
                        FilterCategory.TOOLS, LocketHistoryFilterDialog::isFilterActive);
            }
            if (hasVip) {
                vipToolSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_star",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        LocketStrings.t("locket.vip_auto_save_manager"),
                        buildVipPreviewSummary(),
                        LocketTheme.COLOR_WHITE,
                        () -> trackChildDialog(LocketVipDialog.show(host, () -> {
                            syncVipFolderUi();
                            LocketQuickActionPill.refresh();
                        })));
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
                                || !"Pictures/Locket".equals(LocketSettings.VIP_SAVE_BASE_DIR.get()));
            }
            if (hasDrafts) {
                savedDraftsToolSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_draft",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        LocketStrings.t("locket.saved_drafts"),
                        LocketStrings.t("locket.manage_saved_local_photo_video_drafts"),
                        LocketTheme.COLOR_WHITE,
                        () -> trackChildDialog(LocketDraftDialog.show(host, () -> {
                            refreshDynamicSubtitlesAsync();
                            LocketDraftOverlay.refresh(host);
                        })));
                View draftsRow = rowFromSubtitle(savedDraftsToolSubtitle);
                groupRows.add(draftsRow);
                pauseAffectedRows.add(draftsRow);
                registerSearchEntry(draftsRow, null, "tools saved drafts moment drafts photo video caption local", "",
                        FilterCategory.TOOLS, null);
            }
            subGroups.add(new SubGroup(subHeader, groupRows));
        }

        // 2c. Friends & Diagnostics
        View diagHeader = ui.addSubGroupHeader(toolsCard, LocketStrings.t("locket.friends_diagnostics"));
        List<View> diagRows = new ArrayList<>();

        TextView celebSub = ui.addActionRow(toolsCard, "ic_people", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT,
                LocketStrings.t("locket.celeb_finder"), LocketStrings.t("locket.find_a_public_celebrity_by_username_and_open_their_invite"),
                LocketTheme.COLOR_WHITE, () -> trackChildDialog(LocketToolsDialogs.showCelebFinder(host)));
        View celebRow = rowFromSubtitle(celebSub);
        diagRows.add(celebRow);
        registerSearchEntry(celebRow, null, "tools friends celeb finder celebrity username invite", "", FilterCategory.TOOLS, null);

        TextView friendInfoSub = ui.addActionRow(toolsCard, "ic_person", LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.friend_info"),
                LocketStrings.t("locket.look_up_a_user_by_username_or_uid_name_gold_status_and_more"),
                LocketTheme.COLOR_WHITE, () -> trackChildDialog(LocketToolsDialogs.showFriendInfo(host)));
        View friendInfoRow = rowFromSubtitle(friendInfoSub);
        diagRows.add(friendInfoRow);
        registerSearchEntry(friendInfoRow, null, "tools friends friend info lookup username uid gold status", "", FilterCategory.TOOLS, null);

        if (LocketSettings.REMOTE_CONFIG_EXPLORER.isApplied()) {
            rcExplorerSubtitle = ui.addActionRow(toolsCard, "ic_settings", LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.remote_config_explorer"), buildRcExplorerSubtitle(),
                    LocketTheme.COLOR_WHITE, () -> trackChildDialog(LocketConfigEditorDialog.showRemoteConfig(host)));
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
                    LocketStrings.t("locket.edit_hidden_config"),
                    buildConfigOverridesSubtitle(),
                    LocketTheme.COLOR_WHITE,
                    () -> trackChildDialog(LocketConfigEditorDialog.showEditor(host, () -> {
                        if (configOverridesSubtitle != null) {
                            configOverridesSubtitle.setText(buildConfigOverridesSubtitle());
                        }
                        showRestartBanner();
                    })));
            View cfgRow = rowFromSubtitle(configOverridesSubtitle);
            diagRows.add(cfgRow);
            registerSearchEntry(cfgRow, null, "tools debug edit hidden config overrides feature flags", "",
                    FilterCategory.TOOLS, () -> !LocketSettings.getConfigOverrides().isEmpty());
        }

        if (LocketSettings.isCacheCleanerPatchApplied()) {
            TextView cacheSub = ui.addActionRow(
                    toolsCard,
                    "ic_delete",
                    LocketTheme.COLOR_WHITE_88,
                    LocketTheme.COLOR_WHITE_08,
                    LocketStrings.t("locket.clean_thumbnail_cache"),
                    LocketStrings.t("locket.clear_cached_thumbnails_and_temporary_media_files"),
                    LocketTheme.COLOR_WHITE,
                    () -> {
                        final Context appCtx =
                                host.getApplicationContext() != null ? host.getApplicationContext() : host;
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
                                                    LocketStrings.t("locket.cleaned_s", LocketCacheCleaner.formatBytes(freed)),
                                                    Toast.LENGTH_SHORT)
                                            .show();
                                });
                            }
                        });
                    });
            View cacheRow = rowFromSubtitle(cacheSub);
            diagRows.add(cacheRow);
            registerSearchEntry(cacheRow, null, "tools debug cache cleaner thumbnails clear storage", "", FilterCategory.TOOLS, null);
        }

        logLevelSubtitle = ui.addActionRow(toolsCard, "ic_settings", LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08, LocketStrings.t("locket.log_level"), localizedLogLevelDescription(LocketSettings.getLogLevel()),
                LocketTheme.COLOR_WHITE, () -> showLogLevelPicker(host));
        View logLevelRow = rowFromSubtitle(logLevelSubtitle);
        diagRows.add(logLevelRow);
        registerSearchEntry(logLevelRow, null, "tools debug log level minimal normal detailed verbose logging", "",
                FilterCategory.TOOLS, () -> !LocketLogger.LEVEL_NORMAL.equals(LocketSettings.getLogLevel()));

        TextView viewLogsSub = ui.addActionRow(toolsCard, "ic_bug", LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08, LocketStrings.t("locket.view_logs"), LocketStrings.t("locket.saved_extension_messages_plus_recent_native_logcat"),
                LocketTheme.COLOR_WHITE, () -> trackChildDialog(LocketToolsDialogs.showLogs(host)));
        View viewLogsRow = rowFromSubtitle(viewLogsSub);
        diagRows.add(viewLogsRow);
        registerSearchEntry(viewLogsRow, null, "tools debug view logs logcat crash diagnostics", "", FilterCategory.TOOLS, null);

        TextView exportLogsSub = ui.addActionRow(toolsCard, "ic_nav_share", LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08, LocketStrings.t("locket.export_logs"),
                LocketStrings.t("locket.saves_a_report_with_native_logcat_and_opens_the_share_sheet"),
                LocketTheme.COLOR_WHITE, () -> LocketLogger.exportReport(host));
        View exportLogsRow = rowFromSubtitle(exportLogsSub);
        diagRows.add(exportLogsRow);
        registerSearchEntry(exportLogsRow, null, "tools debug export logs share report bug", "", FilterCategory.TOOLS, null);

        logAutoDeleteSubtitle = ui.addActionRow(toolsCard, "ic_clock", LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08, LocketStrings.t("locket.log_auto_delete"),
                localizedLogAutoDeleteDescription(LocketSettings.getLogAutoDeleteHours()),
                LocketTheme.COLOR_WHITE, () -> showLogAutoDeletePicker(host));
        View logAutoDeleteRow = rowFromSubtitle(logAutoDeleteSubtitle);
        diagRows.add(logAutoDeleteRow);
        registerSearchEntry(logAutoDeleteRow, null, "tools debug log auto-delete retention storage cleanup", "",
                FilterCategory.TOOLS,
                () -> LocketSettings.getLogAutoDeleteHours() != LocketSettings.DEFAULT_LOG_AUTO_DELETE_HOURS);

        cacheAutoDeleteSubtitle = ui.addActionRow(toolsCard, "ic_clock", LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08, LocketStrings.t("locket.cache_auto_delete"),
                localizedCacheAutoDeleteDescription(LocketSettings.getCacheAutoDeleteHours()),
                LocketTheme.COLOR_WHITE, () -> showCacheAutoDeletePicker(host));
        View cacheAutoDeleteRow = rowFromSubtitle(cacheAutoDeleteSubtitle);
        diagRows.add(cacheAutoDeleteRow);
        registerSearchEntry(cacheAutoDeleteRow, null, "tools debug cache auto-delete temp storage cleanup", "",
                FilterCategory.TOOLS,
                () -> LocketSettings.getCacheAutoDeleteHours() != LocketSettings.DEFAULT_CACHE_AUTO_DELETE_HOURS);

        if (LocketSettings.MOMENT_DRAFTS.isApplied()) {
            draftAutoDeleteSubtitle = ui.addActionRow(toolsCard, "ic_clock", LocketTheme.COLOR_WHITE_88,
                    LocketTheme.COLOR_WHITE_08, LocketStrings.t("locket.drafts_auto_delete"),
                    localizedDraftAutoDeleteDescription(LocketSettings.getDraftAutoDeleteHours()),
                    LocketTheme.COLOR_WHITE, () -> showDraftAutoDeletePicker(host));
            View draftAutoDeleteRow = rowFromSubtitle(draftAutoDeleteSubtitle);
            diagRows.add(draftAutoDeleteRow);
            registerSearchEntry(draftAutoDeleteRow, null, "tools debug drafts auto-delete retention storage cleanup",
                    "", FilterCategory.TOOLS,
                    () -> LocketSettings.getDraftAutoDeleteHours() != LocketSettings.DEFAULT_DRAFT_AUTO_DELETE_HOURS);
        }

        View includeAppCacheRow = ui.addToggleRow(
                toolsCard,
                "ic_delete",
                LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08,
                LocketStrings.t("locket.include_locket_app_cache"),
                LocketStrings.t("locket.also_age_prunes_locket_s_own_cache_folders_while_preserving"),
                ToggleMode.LIVE,
                LocketSettings.isAutoCleanAppCacheEnabled(),
                enabled -> {
                    LocketSettings.setAutoCleanAppCacheEnabled(host, enabled);
                    refreshStorageUsageSubtitle();
                },
                null);
        diagRows.add(includeAppCacheRow);
        registerSearchEntry(includeAppCacheRow, null, "tools debug include locket app cache cleanup storage", "",
                FilterCategory.TOOLS, LocketSettings::isAutoCleanAppCacheEnabled);

        cleanStorageSubtitle = ui.addActionRow(toolsCard, "ic_delete", LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08, LocketStrings.t("locket.clean_logs_cache_now"), LocketStrings.t("locket.calculating_storage_usage"),
                LocketTheme.COLOR_WHITE, () -> confirmCleanStorageNow(host));
        View cleanStorageRow = rowFromSubtitle(cleanStorageSubtitle);
        diagRows.add(cleanStorageRow);
        registerSearchEntry(cleanStorageRow, null, "tools debug clean logs cache now storage usage free space", "",
                FilterCategory.TOOLS, null);

        subGroups.add(new SubGroup(diagHeader, diagRows));
        registerSection(content, LocketStrings.t("locket.tools_2"), toolsCard);
    }

    // ------------------------------------------------------------------
    // Section 3: Gold & Appearance
    // ------------------------------------------------------------------

    private void buildGoldAndAppearanceSection(Activity host, LinearLayout content) {
        LinearLayout card = ui.buildCard();

        addFeatureToggle(host, card, LocketSettings.UNLOCK_ALL_GATED, "ic_sparkle", true, LocketStrings.t("locket.unlock_all_gated_features"),
                ToggleMode.RESTART, FilterCategory.APPEARANCE, "gold flags gates", null);
        addFeatureToggle(host, card, LocketSettings.UNLOCK_GOLD, "ic_crown", true, LocketStrings.t("locket.unlock_locket_gold"),
                ToggleMode.RESTART, FilterCategory.APPEARANCE, "gold premium subscription", null);
        addFeatureToggle(host, card, LocketSettings.GOLD_BADGE, "ic_crown", true, LocketStrings.t("locket.show_gold_badge"),
                ToggleMode.RESTART, FilterCategory.APPEARANCE, "gold badge crown profile badge", null);
        addFeatureToggle(host, card, LocketSettings.FEATURE_GATES, "ic_sparkle", true, LocketStrings.t("locket.force_feature_gates"),
                ToggleMode.RESTART, FilterCategory.APPEARANCE, "gold remote config flags", null);

        if (LocketSettings.GOLD_COLOR.isApplied()) {
            final TextView[] chipRef = new TextView[1];
            TextView chip = ui.addModeChoiceRow(card, "ic_palette", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.gold_colour"), LocketStrings.t("locket.accent_colour_used_for_gold_badges_and_highlights"), ToggleMode.RESTART,
                    localizedGoldColorLabel(LocketSettings.getGoldColor()), () -> showGoldColorPicker(host, chipRef[0]));
            chipRef[0] = chip;
            View row = rowFromChip(chip);
            pauseAffectedRows.add(row);
            registerSearchEntry(row, null, "appearance gold colour color accent theme yellow pink cyan", "",
                    FilterCategory.APPEARANCE,
                    () -> !LocketSettings.STOCK_GOLD_COLOR.equalsIgnoreCase(LocketSettings.getGoldColor()));
        }

        addFeatureToggle(host, card, LocketSettings.HIDE_GOLD_BUTTON, "ic_gold_heart", false,
                LocketStrings.t("locket.hide_gold_subscribe_button"), ToggleMode.RESTART, FilterCategory.APPEARANCE,
                "upsell menu clutter", null);
        addFeatureToggle(host, card, LocketSettings.YEAR_OF_HORSE_ICON, "ic_year_of_the_horse_monochrome", true,
                LocketStrings.t("locket.year_of_the_horse_icon"), ToggleMode.RESTART, FilterCategory.APPEARANCE, "app icon seasonal", null);

        addFeatureToggle(
                host,
                card,
                LocketSettings.OLED_BLACK,
                "ic_moon_stars",
                true,
                LocketStrings.t("locket.pure_black_for_oled"),
                ToggleMode.RESTART,
                FilterCategory.APPEARANCE,
                "amoled dark theme black",
                enabled -> {
                    if (enabled) {
                        LocketOledTheme.apply(host);
                    }
                });

        if (LocketSettings.CUSTOM_FONT.isApplied()) {
            customFontValueChip = ui.addModeChoiceRow(card, "ic_font", LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.font"),
                    LocketStrings.t("locket.proxima_soft_by_default_system_family_or_custom_ttf_otf_file"), ToggleMode.RESTART,
                    currentFontLabel(host), () -> showFontPicker(host));
            View row = rowFromChip(customFontValueChip);
            pauseAffectedRows.add(row);
            registerSearchEntry(
                    row,
                    null,
                    "appearance font typography proxima soft custom ttf otf serif monospace cursive",
                    "",
                    FilterCategory.APPEARANCE,
                    () -> !LocketFonts.FAMILY_DEFAULT.equals(
                            LocketFonts.normalizeFontFamily(LocketSettings.CUSTOM_FONT.get())));
        }

        addFeatureToggle(host, card, LocketSettings.DISABLE_HAPTICS, "ic_flash_small", false, LocketStrings.t("locket.disable_haptic_feedback"),
                ToggleMode.LIVE, FilterCategory.APPEARANCE,
                "vibration tactile feedback", enabled -> LocketDisableHaptics.apply(host));
        addFeatureToggle(host, card, LocketSettings.HIGH_REFRESH_RATE, "ic_flash_small", true,
                LocketStrings.t("locket.high_refresh_rate_120hz"), ToggleMode.LIVE, FilterCategory.APPEARANCE,
                "fps display smooth 90hz 120hz", enabled -> LocketHighRefreshRate.apply(host));
        addFeatureToggle(host, card, LocketSettings.HIDE_UI_CLUTTER, "ic_block", false, LocketStrings.t("locket.hide_ui_clutter"),
                ToggleMode.RESTART, FilterCategory.APPEARANCE, "upsell prompts friend suggestions", null);
        addFeatureToggle(host, card, LocketSettings.HIDE_TIPS, "ic_block", false, LocketStrings.t("locket.hide_tips_discovery_popups"),
                ToggleMode.RESTART, FilterCategory.APPEARANCE, "tooltips qr username tips", null);
        addFeatureToggle(host, card, LocketSettings.FULL_RES_AVATAR, "ic_photo_library", true,
                LocketStrings.t("locket.full_res_avatar_viewer_save"), ToggleMode.LIVE, FilterCategory.APPEARANCE,
                "profile picture long press download", null);

        registerSection(content, LocketStrings.t("locket.gold_appearance"), card);
    }

    // ------------------------------------------------------------------
    // Section 4: Camera & Media
    // ------------------------------------------------------------------

    private void buildCameraSection(Activity host, LinearLayout content) {
        LinearLayout card = ui.buildCard();

        addFeatureToggle(host, card, LocketSettings.QUICK_SNAP, "ic_photo_camera", true, LocketStrings.t("locket.quick_snap_instant_send"),
                ToggleMode.LIVE, FilterCategory.CAMERA, "shutter immediate send", null);

        if (LocketSettings.isAlwaysOnFlashPatchApplied()) {
            View torchRow = ui.addToggleRow(
                    card,
                    "ic_flash_small",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.always_on_flash_hold_icon"),
                    LocketSettings.ALWAYS_ON_FLASH.localizedDescription(),
                    ToggleMode.LIVE,
                    LocketSettings.ALWAYS_ON_FLASH.get(),
                    checked -> {
                        LocketSettings.ALWAYS_ON_FLASH.set(host, checked);
                        updateAlwaysOnFlashGroupState();
                        LocketAlwaysOnFlash.refresh();
                    },
                    null);
            pauseAffectedRows.add(torchRow);

            final OptionGroupViews torchGroup = ui.addCollapsibleOptionGroup(card, buildAlwaysOnFlashSummary());
            this.alwaysOnFlashGroup = torchGroup;
            torchGroup.setLazyContentBuilder(() -> {
                final TextView[] delayChip = new TextView[1];
                delayChip[0] = ui.addOptionValueRow(
                        torchGroup.trayContainer,
                        LocketStrings.t("locket.hold_delay"),
                        LocketSettings.TORCH_HOLD_DELAY_MS.get() + LocketStrings.t("locket.ms"),
                        false,
                        () -> showTorchHoldDelayPicker(host, () -> {
                            if (delayChip[0] != null) {
                                delayChip[0].setText(LocketSettings.TORCH_HOLD_DELAY_MS.get() + LocketStrings.t("locket.ms"));
                            }
                            torchGroup.refreshSummary(buildAlwaysOnFlashSummary());
                            LocketAlwaysOnFlash.refresh();
                        }));
                ui.addOptionToggleRow(
                        torchGroup.trayContainer,
                        LocketStrings.t("locket.auto_off_after_capture"),
                        LocketSettings.TORCH_AUTO_OFF_AFTER_CAPTURE.localizedDescription(),
                        LocketSettings.TORCH_AUTO_OFF_AFTER_CAPTURE.get(),
                        checked -> {
                            LocketSettings.TORCH_AUTO_OFF_AFTER_CAPTURE.set(host, checked);
                            torchGroup.refreshSummary(buildAlwaysOnFlashSummary());
                            LocketAlwaysOnFlash.refresh();
                        },
                        null);
                ui.addOptionToggleRow(
                        torchGroup.trayContainer,
                        LocketStrings.t("locket.front_camera_brightness_boost"),
                        LocketSettings.TORCH_FRONT_BRIGHTNESS_BOOST.localizedDescription(),
                        LocketSettings.TORCH_FRONT_BRIGHTNESS_BOOST.get(),
                        checked -> {
                            LocketSettings.TORCH_FRONT_BRIGHTNESS_BOOST.set(host, checked);
                            torchGroup.refreshSummary(buildAlwaysOnFlashSummary());
                            LocketAlwaysOnFlash.refresh();
                        },
                        null);
            });
            updateAlwaysOnFlashGroupState();

            registerSearchEntry(
                    torchRow,
                    torchGroup,
                    "camera always on flash hold icon torch led continuous flashlight live",
                    "hold delay 250ms 350ms 500ms 750ms auto-off after capture front camera brightness boost",
                    FilterCategory.CAMERA,
                    () -> isBoolModified(LocketSettings.ALWAYS_ON_FLASH)
                            || LocketSettings.TORCH_HOLD_DELAY_MS.get()
                                    != LocketSettings.TORCH_HOLD_DELAY_MS.defaultValue()
                            || isBoolModified(LocketSettings.TORCH_AUTO_OFF_AFTER_CAPTURE)
                            || isBoolModified(LocketSettings.TORCH_FRONT_BRIGHTNESS_BOOST));
        }

        if (LocketSettings.ZOOM_TAP_STOPS.isApplied()) {
            final TextView[] zoomChipRef = new TextView[1];
            TextView zoomChip = ui.addModeChoiceRow(card, "ic_expand_content", LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.extended_zoom_tap_stops"),
                    LocketStrings.t("locket.custom_zoom_cycle_when_tapping_the_viewfinder_zoom_pill_0_51"),
                    ToggleMode.LIVE, formatZoomStopsChip(), () -> showZoomTapStopsPicker(host, zoomChipRef[0]));
            zoomChipRef[0] = zoomChip;
            View row = rowFromChip(zoomChip);
            pauseAffectedRows.add(row);
            registerSearchEntry(row, null, "camera extended zoom tap stops 0.5x 1x 2x 3x 5x ultrawide ratio cycle live",
                    "", FilterCategory.CAMERA,
                    () -> !Arrays.asList(0.5f, 1.0f, 2.0f, 3.0f).equals(LocketSettings.getZoomTapStopsList()));
        }

        if (LocketSettings.CAMERA_FILM_STYLE.isApplied()) {
            final TextView[] filmChipRef = new TextView[1];
            TextView filmChip = ui.addModeChoiceRow(card, "ic_palette", LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.camera_film_style"), LocketStrings.t("locket.apply_film_colour_grading_to_new_captures"),
                    ToggleMode.LIVE, LocketSettings.CAMERA_FILM_STYLE.localizedDescription(),
                    () -> showCameraFilmStylePicker(host, filmChipRef[0]));
            filmChipRef[0] = filmChip;
            View filmRow = rowFromChip(filmChip);
            pauseAffectedRows.add(filmRow);

            OptionGroupViews filmGroup = ui.addCollapsibleOptionGroup(
                    card,
                    LocketSettings.FILM_BUTTON_ENABLED.get()
                            ? LocketStrings.t("locket.viewfinder_film_button_shown")
                            : LocketStrings.t("locket.viewfinder_film_button_hidden"));
            pauseAffectedOptionGroups.add(filmGroup);
            filmGroup.setLazyContentBuilder(() -> ui.addOptionToggleRow(
                    filmGroup.trayContainer,
                    LocketStrings.t("locket.show_film_button"),
                    LocketSettings.FILM_BUTTON_ENABLED.localizedDescription(),
                    LocketSettings.FILM_BUTTON_ENABLED.get(),
                    checked -> {
                        LocketSettings.FILM_BUTTON_ENABLED.set(host, checked);
                        filmGroup.refreshSummary(
                                checked ? LocketStrings.t("locket.viewfinder_film_button_shown") : LocketStrings.t("locket.viewfinder_film_button_hidden"));
                        invalidateFilmTint(host);
                    },
                    null));
            registerSearchEntry(
                    filmRow,
                    filmGroup,
                    "camera film style filter preset color grading",
                    "show film button viewfinder",
                    FilterCategory.CAMERA,
                    () -> !LocketFilmStyle.ORIGINAL_ID.equals(LocketSettings.getCameraFilmStyle())
                            || isBoolModified(LocketSettings.FILM_BUTTON_ENABLED));
        }

        addFeatureToggle(host, card, LocketSettings.VOLUME_ZOOM, "ic_expand_content", false, LocketStrings.t("locket.volume_key_zoom"),
                ToggleMode.LIVE, FilterCategory.CAMERA, "volume rocker buttons zoom", null);
        addFeatureToggle(host, card, LocketSettings.ULTRAWIDE_CAMERA, "ic_photo_camera", true, LocketStrings.t("locket.ultrawide_camera"),
                ToggleMode.RESTART, FilterCategory.CAMERA, LocketStrings.t("locket.0_5x_wide_lens_standalone"), null);
        addFeatureToggle(host, card, LocketSettings.BACK_CAMERA, "ic_camera_flip", false, LocketStrings.t("locket.default_to_back_camera"),
                ToggleMode.RESTART, FilterCategory.CAMERA, "rear lens startup", null);
        addFeatureToggle(host, card, LocketSettings.MIRROR_FRONT, "ic_flip_24", false, LocketStrings.t("locket.mirror_front_camera"),
                ToggleMode.RESTART, FilterCategory.CAMERA, "selfie flip horizontal", null);
        addFeatureToggle(host, card, LocketSettings.FAST_CAMERA, "ic_photo_camera", true, LocketStrings.t("locket.fast_camera_shutter"),
                ToggleMode.RESTART, FilterCategory.CAMERA, "preview snapshot speed hdr", null);
        addFeatureToggle(host, card, LocketSettings.CAMERA_ROTATION, "ic_camera_flip", false,
                LocketStrings.t("locket.camera_orientation_rotation"), ToggleMode.RESTART, FilterCategory.CAMERA,
                "landscape tilt rotate", null);

        if (LocketSettings.RECORD_VIDEO.isApplied()) {
            View recRow = ui.addToggleRow(
                    card,
                    "ic_videocam",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.record_video"),
                    LocketSettings.RECORD_VIDEO.localizedDescription(),
                    ToggleMode.RESTART,
                    LocketSettings.RECORD_VIDEO.get(),
                    checked -> {
                        LocketSettings.RECORD_VIDEO.set(host, checked);
                        LocketMicrophone.refresh();
                    },
                    this::showRestartBanner);
            pauseAffectedRows.add(recRow);

            final OptionGroupViews recGroup = ui.addCollapsibleOptionGroup(card, buildRecordVideoSummary());
            pauseAffectedOptionGroups.add(recGroup);
            recGroup.setLazyContentBuilder(() -> {
                final TextView[] bitrateChip = new TextView[1];
                bitrateChip[0] = ui.addOptionValueRow(
                        recGroup.trayContainer,
                        LocketStrings.t("locket.video_quality_bitrate"),
                        LocketSettings.VIDEO_BITRATE.get() + LocketStrings.t("locket.kbps"),
                        false,
                        () -> showVideoBitratePicker(host, () -> {
                            if (bitrateChip[0] != null) {
                                bitrateChip[0].setText(LocketSettings.VIDEO_BITRATE.get() + LocketStrings.t("locket.kbps"));
                            }
                            recGroup.refreshSummary(buildRecordVideoSummary());
                        }));
                final TextView[] maxLenChip = new TextView[1];
                maxLenChip[0] = ui.addOptionValueRow(
                        recGroup.trayContainer,
                        LocketStrings.t("locket.max_recording_time"),
                        LocketSettings.MAX_VIDEO_LENGTH_SECONDS.get() + LocketStrings.t("locket.s"),
                        false,
                        () -> showMaxVideoLengthPicker(host, () -> {
                            if (maxLenChip[0] != null) {
                                maxLenChip[0].setText(LocketSettings.MAX_VIDEO_LENGTH_SECONDS.get() + LocketStrings.t("locket.s"));
                            }
                            recGroup.refreshSummary(buildRecordVideoSummary());
                        }));
            });
            registerSearchEntry(
                    recRow,
                    recGroup,
                    "camera record video audio duration",
                    "video quality bitrate kbps max recording time seconds length",
                    FilterCategory.CAMERA,
                    () -> isBoolModified(LocketSettings.RECORD_VIDEO)
                            || LocketSettings.VIDEO_BITRATE.get() != LocketSettings.VIDEO_BITRATE.defaultValue()
                            || LocketSettings.MAX_VIDEO_LENGTH_SECONDS.get()
                                    != LocketSettings.MAX_VIDEO_LENGTH_SECONDS.defaultValue());
        }

        if (LocketSettings.PHOTO_QUALITY.isApplied()) {
            final TextView[] jpegChipRef = new TextView[1];
            TextView jpegChip = ui.addModeChoiceRow(card, "ic_photo_library", LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.jpeg_quality"), LocketStrings.t("locket.full_photo_compression_quality_50100"),
                    ToggleMode.LIVE,
                    LocketSettings.PHOTO_QUALITY.get() + "%", () -> showPhotoQualityPicker(host, jpegChipRef[0]));
            jpegChipRef[0] = jpegChip;
            View row = rowFromChip(jpegChip);
            pauseAffectedRows.add(row);
            registerSearchEntry(row, null, "camera jpeg photo quality compression percent", "", FilterCategory.CAMERA,
                    () -> LocketSettings.PHOTO_QUALITY.get() != LocketSettings.PHOTO_QUALITY.defaultValue());
        }

        addFeatureToggle(host, card, LocketSettings.HQ_THUMBNAILS, "ic_photo_library", true,
                LocketStrings.t("locket.high_quality_jpeg_thumbnails"), ToggleMode.RESTART, FilterCategory.CAMERA,
                LocketStrings.t("locket.1440px_jpeg_webp_upload"), null);

        if (LocketSettings.VIDEO_NO_CROP.isApplied()) {
            View vncRow = ui.addToggleRow(card, "ic_videocam", LocketTheme.COLOR_WHITE_88, LocketTheme.COLOR_WHITE_08,
                    LocketStrings.t("locket.fit_videos_uncropped"), LocketSettings.VIDEO_NO_CROP.localizedDescription(), ToggleMode.LIVE,
                    LocketSettings.VIDEO_NO_CROP.get(),
                    checked -> LocketSettings.VIDEO_NO_CROP.set(host, checked), null);
            pauseAffectedRows.add(vncRow);
            final OptionGroupViews vncGroup = ui.addCollapsibleOptionGroup(card, LocketStrings.t("locket.video_size_s", formatVideoSizeChip()));
            pauseAffectedOptionGroups.add(vncGroup);
            vncGroup.setLazyContentBuilder(() -> {
                final TextView[] sizeChip = new TextView[1];
                sizeChip[0] = ui.addOptionValueRow(
                        vncGroup.trayContainer,
                        LocketStrings.t("locket.video_size"),
                        formatVideoSizeChip(),
                        false,
                        () -> showVideoSizePicker(host, () -> {
                            String label = formatVideoSizeChip();
                            if (sizeChip[0] != null) {
                                sizeChip[0].setText(label);
                            }
                            vncGroup.refreshSummary(LocketStrings.t("locket.video_size_s", label));
                        }));
            });
            registerSearchEntry(
                    vncRow,
                    vncGroup,
                    "camera fit videos uncropped no crop square",
                    "video size resolution 720 576 480 auto",
                    FilterCategory.CAMERA,
                    () -> isBoolModified(LocketSettings.VIDEO_NO_CROP)
                            || !LocketSettings.VIDEO_SIZE.get().equals(LocketSettings.VIDEO_SIZE.defaultValue()));
        }

        addFeatureToggle(host, card, LocketSettings.PHOTO_NO_CROP, "ic_photo_library", false, LocketStrings.t("locket.fit_photos_uncropped"),
                ToggleMode.LIVE, FilterCategory.CAMERA, "no crop gallery portrait landscape blur", null);
        addFeatureToggle(host, card, LocketSettings.MOTION_PHOTO_VIDEO, "ic_videocam", false,
                LocketStrings.t("locket.upload_motion_photos_as_videos"), ToggleMode.LIVE, FilterCategory.CAMERA,
                "live photo embedded video", null);
        addFeatureToggle(
                host,
                card,
                LocketSettings.CAMERA_TIMER_ENABLED,
                "ic_timer",
                false,
                LocketStrings.t("locket.camera_timer"),
                ToggleMode.LIVE,
                FilterCategory.CAMERA,
                "self timer countdown shutter 3s 5s 10s",
                enabled -> {
                    LocketTimer.refresh(host);
                    LocketViewfinderDrawer.refresh();
                });
        addFeatureToggle(host, card, LocketSettings.KEEP_SCREEN_AWAKE, "ic_brightness", false, LocketStrings.t("locket.keep_screen_awake"),
                ToggleMode.LIVE, FilterCategory.CAMERA,
                "screen on sleep timeout", enabled -> LocketKeepAwake.apply(host));
        addFeatureToggle(host, card, LocketSettings.CAMERA_BRIGHTNESS_BOOST, "ic_brightness", true,
                LocketStrings.t("locket.camera_brightness_boost"), ToggleMode.LIVE, FilterCategory.CAMERA,
                "full brightness viewfinder", enabled -> LocketBrightnessBoost.apply(host));
        addFeatureToggle(
                host,
                card,
                LocketSettings.CAMERA_GRID_OVERLAY,
                "ic_grid",
                false,
                LocketStrings.t("locket.camera_grid_overlay"),
                ToggleMode.LIVE,
                FilterCategory.CAMERA,
                "rule of thirds composition grid",
                enabled -> {
                    LocketGridOverlay.apply(host);
                    LocketViewfinderDrawer.refresh();
                });
        addFeatureToggle(host, card, LocketSettings.FLASHLIGHT, "ic_flash_small", true, LocketStrings.t("locket.flashlight"), ToggleMode.LIVE,
                FilterCategory.CAMERA, "led torch light", enabled -> LocketFlashlight.apply(host));
        addFeatureToggle(host, card, LocketSettings.REMOVE_SHARE_WATERMARKS, "ic_locket_watermark", false,
                LocketStrings.t("locket.remove_share_watermarks"), ToggleMode.LIVE, FilterCategory.CAMERA, "strip watermark share clean", null);
        addFeatureToggle(host, card, LocketSettings.AUTO_SAVE_SENT, "ic_save", true, LocketStrings.t("locket.auto_save_sent_moments"),
                ToggleMode.LIVE, FilterCategory.CAMERA, "dcim locket sent photos", null);

        if (LocketSettings.MOMENT_DRAFTS.isApplied()) {
            View draftsRow = ui.addToggleRow(
                    card,
                    "ic_draft",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.moment_drafts"),
                    LocketSettings.MOMENT_DRAFTS.localizedDescription(),
                    ToggleMode.LIVE,
                    LocketSettings.MOMENT_DRAFTS.get(),
                    checked -> {
                        LocketSettings.MOMENT_DRAFTS.set(host, checked);
                        LocketDraftOverlay.refresh(host);
                    },
                    null);
            pauseAffectedRows.add(draftsRow);
            final OptionGroupViews draftsGroup = ui.addCollapsibleOptionGroup(card,
                    LocketSettings.MOMENT_DRAFTS_SHOW_PILL.get() ? LocketStrings.t("locket.floating_pill_shown") : LocketStrings.t("locket.floating_pill_hidden"));
            pauseAffectedOptionGroups.add(draftsGroup);
            draftsGroup.setLazyContentBuilder(() -> {
                ui.addOptionToggleRow(
                        draftsGroup.trayContainer,
                        LocketStrings.t("locket.show_floating_draft_pill"),
                        LocketSettings.MOMENT_DRAFTS_SHOW_PILL.localizedDescription(),
                        LocketSettings.MOMENT_DRAFTS_SHOW_PILL.get(),
                        checked -> {
                            LocketSettings.MOMENT_DRAFTS_SHOW_PILL.set(host, checked);
                            draftsGroup.refreshSummary(checked ? LocketStrings.t("locket.floating_pill_shown") : LocketStrings.t("locket.floating_pill_hidden"));
                            LocketDraftOverlay.refresh(host);
                        },
                        null);
                savedDraftsOptionChip = ui.addOptionValueRow(
                        draftsGroup.trayContainer,
                        LocketStrings.t("locket.saved_drafts"),
                        LocketStrings.t("locket.open"),
                        false,
                        () -> trackChildDialog(LocketDraftDialog.show(host, () -> {
                            refreshDynamicSubtitlesAsync();
                            LocketDraftOverlay.refresh(host);
                        })));
                refreshDynamicSubtitlesAsync();
            });
            registerSearchEntry(
                    draftsRow,
                    draftsGroup,
                    "camera moment drafts save later",
                    "show floating draft pill saved drafts",
                    FilterCategory.CAMERA,
                    () -> isBoolModified(LocketSettings.MOMENT_DRAFTS)
                            || isBoolModified(LocketSettings.MOMENT_DRAFTS_SHOW_PILL));
        }

        registerSection(content, LocketStrings.t("locket.camera_media"), card);
    }

    // ------------------------------------------------------------------
    // Section 5: Captions & Chat
    // ------------------------------------------------------------------

    private void buildCaptionsAndChatSection(Activity host, LinearLayout content) {
        LinearLayout card = ui.buildCard();

        addFeatureToggle(host, card, LocketSettings.UNLOCK_ALL_OVERLAYS, "ic_music_note", true,
                LocketStrings.t("locket.unlock_all_caption_overlays"), ToggleMode.RESTART, FilterCategory.CAPTIONS,
                "polls weather location review streak star sign", null);

        if (LocketSettings.CUSTOM_CAPTIONS_STUDIO.isApplied()) {
            View capRow = ui.addToggleRow(
                    card,
                    "ic_text",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.custom_captions_studio_2"),
                    LocketSettings.CUSTOM_CAPTIONS_STUDIO.localizedDescription(),
                    ToggleMode.LIVE,
                    LocketSettings.CUSTOM_CAPTIONS_STUDIO.get(),
                    checked -> {
                        LocketSettings.CUSTOM_CAPTIONS_STUDIO.set(host, checked);
                        LocketPreferences.flush(host);
                        LocketCaptionPresets.pushLiveCustomCaptions();
                    },
                    null);
            customCaptionsSwitch = LocketSheetComponents.findToggleView(capRow);
            pauseAffectedRows.add(capRow);
            OptionGroupViews capGroup = ui.addCollapsibleOptionGroup(card, buildCustomCaptionsChipLabel());
            this.customCaptionsOptionGroup = capGroup;
            pauseAffectedOptionGroups.add(capGroup);
            capGroup.setLazyContentBuilder(() -> customCaptionsOptionChip = ui.addOptionValueRow(capGroup.trayContainer,
                    LocketStrings.t("locket.open_custom_captions_studio"), buildCustomCaptionsChipLabel(), false,
                    () -> trackChildDialog(LocketCustomCaptionsDialog.show(host, this::onCustomCaptionsChanged))));
            registerSearchEntry(
                    capRow,
                    capGroup,
                    "captions custom captions studio gradient emoji",
                    "open custom captions studio cards",
                    FilterCategory.CAPTIONS,
                    () -> isBoolModified(LocketSettings.CUSTOM_CAPTIONS_STUDIO)
                            || !LocketSettings.CUSTOM_CAPTIONS_SPEC.get().isEmpty());
        }

        addFeatureToggle(host, card, LocketSettings.UNSEND_MESSAGE, "ic_delete", true, LocketStrings.t("locket.unsend_message"),
                ToggleMode.RESTART, FilterCategory.CAPTIONS, "chat undo send dm 24h", null);

        if (LocketSettings.DEFAULT_REACTION.isApplied()) {
            final TextView[] reactChipRef = new TextView[1];
            TextView reactChip = ui.addModeChoiceRow(card, "ic_heart", LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.default_reaction"), LocketStrings.t("locket.primary_reaction_emoji_shown_first"),
                    ToggleMode.RESTART, LocketSettings.DEFAULT_REACTION.localizedDescription(),
                    () -> showDefaultReactionPicker(host, reactChipRef[0]));
            reactChipRef[0] = reactChip;
            View row = rowFromChip(reactChip);
            pauseAffectedRows.add(row);
            registerSearchEntry(row, null, "chat default reaction emoji heart fire", "",
                    FilterCategory.CAPTIONS, () -> !LocketSettings.DEFAULT_REACTION.get().isEmpty());
        }

        if (LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.isApplied()) {
            View qrRow = ui.addToggleRow(card, "ic_heart", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.custom_quick_reactions"), LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.localizedDescription(),
                    ToggleMode.RESTART, LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.get(),
                    checked -> LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.set(host, checked),
                    this::showRestartBanner);
            customQuickReactionsSwitch = LocketSheetComponents.findToggleView(qrRow);
            pauseAffectedRows.add(qrRow);
            final OptionGroupViews qrGroup = ui.addCollapsibleOptionGroup(card, formatQuickReactionsSummary());
            pauseAffectedOptionGroups.add(qrGroup);
            qrGroup.setLazyContentBuilder(() -> {
                final TextView[] emojiPreview = new TextView[1];
                emojiPreview[0] = ui.addOptionValueRow(
                        qrGroup.trayContainer,
                        LocketStrings.t("locket.reaction_emojis"),
                        formatQuickReactionsSummary(),
                        true,
                        () -> showCustomQuickReactionsPicker(host, () -> {
                            String summary = formatQuickReactionsSummary();
                            if (emojiPreview[0] != null) {
                                emojiPreview[0].setText(summary);
                            }
                            qrGroup.refreshSummary(summary);
                        }));
            });
            registerSearchEntry(
                    qrRow,
                    qrGroup,
                    "chat custom quick reactions emoji row",
                    "reaction emojis bar",
                    FilterCategory.CAPTIONS,
                    () -> isBoolModified(LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED)
                            || !LocketSettings.getCustomQuickReactionsList().isEmpty());
        }

        registerSection(content, LocketStrings.t("locket.captions_chat"), card);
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
                    LocketStrings.t("locket.history_search_bookmarks_vault"),
                    LocketSettings.HISTORY_SEARCH_BOOKMARKS.localizedDescription(),
                    ToggleMode.LIVE,
                    LocketSettings.HISTORY_SEARCH_BOOKMARKS.get(),
                    checked -> {
                        LocketSettings.HISTORY_SEARCH_BOOKMARKS.set(host, checked);
                        LocketQuickActionPill.refresh();
                    },
                    null);
            pauseAffectedRows.add(hsbRow);
            OptionGroupViews hsbGroup = ui.addCollapsibleOptionGroup(card, LocketStrings.t("locket.search_filter_bookmarks_vault"));
            pauseAffectedOptionGroups.add(hsbGroup);
            hsbGroup.setLazyContentBuilder(() -> {
                historyFilterOptionChip = ui.addOptionValueRow(
                        hsbGroup.trayContainer,
                        LocketStrings.t("locket.search_filter_history"),
                        LocketHistoryFilterDialog.getActiveFilterSummaryLocalized(),
                        false,
                        () -> trackChildDialog(LocketHistoryFilterDialog.show(host, () -> {
                            syncHistoryFilterUi();
                            LocketQuickActionPill.refresh();
                        })));
                bookmarksOptionChip = ui.addOptionValueRow(
                        hsbGroup.trayContainer,
                        LocketStrings.t("locket.bookmarks_vault"),
                        LocketStrings.t("locket.open"),
                        false,
                        () -> trackChildDialog(LocketBookmarksDialog.show(host, () -> {
                            refreshDynamicSubtitlesAsync();
                            LocketQuickActionPill.refresh();
                        })));
                refreshDynamicSubtitlesAsync();
            });
            registerSearchEntry(
                    hsbRow,
                    hsbGroup,
                    "history search filter bookmarks vault favorites offline",
                    "search filter history bookmarks vault saved",
                    FilterCategory.PRIVACY,
                    () -> isBoolModified(LocketSettings.HISTORY_SEARCH_BOOKMARKS)
                            || LocketHistoryFilterDialog.isFilterActive());
        }

        if (LocketSettings.VIP_AUTO_SAVE.isApplied()) {
            View vipRow = ui.addToggleRow(
                    card,
                    "ic_star",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.vip_auto_save"),
                    LocketSettings.VIP_AUTO_SAVE.localizedDescription(),
                    ToggleMode.LIVE,
                    LocketSettings.VIP_AUTO_SAVE.get(),
                    checked -> {
                        LocketSettings.VIP_AUTO_SAVE.set(host, checked);
                        syncVipFolderUi();
                        LocketQuickActionPill.refresh();
                    },
                    null);
            pauseAffectedRows.add(vipRow);
            vipAutoSaveSwitch = LocketSheetComponents.findToggleView(vipRow);

            final OptionGroupViews vipGroup =
                    ui.addCollapsibleOptionGroup(card, LocketStrings.t("locket.folder") + buildVipFolderPreviewNow());
            this.vipOptionGroup = vipGroup;
            pauseAffectedOptionGroups.add(vipGroup);
            vipGroup.setLazyContentBuilder(() -> {
                vipFolderOptionChip = ui.addOptionValueRow(vipGroup.trayContainer, LocketStrings.t("locket.save_base_folder"),
                        LocketSettings.VIP_SAVE_BASE_DIR.localizedDescription(), false, () -> showVipFolderPicker(host));
                View ppRow = ui.addOptionToggleRow(
                        vipGroup.trayContainer,
                        LocketStrings.t("locket.per_person_subfolder"),
                        LocketStrings.t("locket.save_into") + buildVipFolderPreviewNow(),
                        LocketSettings.VIP_PER_PERSON_SUBFOLDER.get(),
                        checked -> {
                            LocketSettings.VIP_PER_PERSON_SUBFOLDER.set(host, checked);
                            syncVipFolderUi();
                        },
                        null);
                vipPerPersonSwitch = LocketSheetComponents.findToggleView(ppRow);
                vipPerPersonSubtitle = LocketSheetComponents.findSubtitleView(ppRow);
                ui.addOptionValueRow(
                        vipGroup.trayContainer,
                        LocketStrings.t("locket.manage_vip_friends"),
                        LocketStrings.t("locket.manage"),
                        false,
                        () -> trackChildDialog(LocketVipDialog.show(host, () -> {
                            syncVipFolderUi();
                            LocketQuickActionPill.refresh();
                        })));
            });
            registerSearchEntry(
                    vipRow,
                    vipGroup,
                    "history vip auto-save friends archive incoming moments",
                    "save base folder pictures image dcim locket per-person subfolder manage vip friends",
                    FilterCategory.PRIVACY,
                    () -> isBoolModified(LocketSettings.VIP_AUTO_SAVE)
                            || isBoolModified(LocketSettings.VIP_PER_PERSON_SUBFOLDER)
                            || !"Pictures/Locket".equals(LocketSettings.VIP_SAVE_BASE_DIR.get()));
        }

        addFeatureToggle(host, card, LocketSettings.MONTHLY_REWIND, "ic_videocam", true, LocketStrings.t("locket.monthly_rewind_24_7"),
                ToggleMode.RESTART, FilterCategory.PRIVACY, "history recap monthly", null);
        addFeatureToggle(host, card, LocketSettings.CATCH_UP_DECK, "ic_sparkle", false, LocketStrings.t("locket.unlock_catch_up_deck"),
                ToggleMode.RESTART, FilterCategory.PRIVACY, "history missed swipe deck", null);
        addFeatureToggle(host, card, LocketSettings.HISTORY_CACHE_BOOST, "ic_flash_small", false,
                LocketStrings.t("locket.larger_history_cache_pages"), ToggleMode.RESTART, FilterCategory.PRIVACY,
                "history 48 moments journal cache", null);
        addFeatureToggle(host, card, LocketSettings.ALL_SHARE_DESTINATIONS, "ic_nav_share", false,
                LocketStrings.t("locket.all_history_share_destinations"), ToggleMode.RESTART, FilterCategory.PRIVACY,
                "whatsapp telegram messenger zalo instagram", null);

        registerSection(content, LocketStrings.t("locket.history_vip"), card);
    }

    // ------------------------------------------------------------------
    // Section 7: Friends & Network
    // ------------------------------------------------------------------

    private void buildFriendsAndNetworkSection(Activity host, LinearLayout content) {
        LinearLayout card = ui.buildCard();

        addFeatureToggle(host, card, LocketSettings.UNLOCK_SOCIAL, "ic_people", true,
                LocketStrings.t("locket.unlock_groups_rollcall_birthday"), ToggleMode.RESTART, FilterCategory.PRIVACY,
                "friends groups rollcall birthday frame", null);
        addFeatureToggle(host, card, LocketSettings.QR_SCANNER, "ic_qr_code", true, LocketStrings.t("locket.qr_code_scanner"),
                ToggleMode.RESTART, FilterCategory.CAMERA, "friends profile qr scan", null);
        addFeatureToggle(host, card, LocketSettings.RAISE_FRIEND_LIMIT, "ic_people", false, LocketStrings.t("locket.raise_friend_limit"),
                ToggleMode.RESTART, FilterCategory.PRIVACY, "friends cap 20 1000", null);
        addFeatureToggle(host, card, LocketSettings.USERNAME_SUGGESTIONS, "ic_person", false, LocketStrings.t("locket.username_suggestions"),
                ToggleMode.RESTART, FilterCategory.PRIVACY, "friends handle claim", null);
        addFeatureToggle(host, card, LocketSettings.FOF_SUGGESTIONS, "ic_people", false,
                LocketStrings.t("locket.friends_of_friends_suggestions"), ToggleMode.RESTART, FilterCategory.PRIVACY,
                "mutual friends add", null);
        addFeatureToggle(host, card, LocketSettings.FRESHER_CACHE, "ic_refresh", false,
                LocketStrings.t("locket.fresher_friend_profile_cache"), ToggleMode.RESTART, FilterCategory.SYSTEM,
                "network cache refresh 1 hour", null);
        addFeatureToggle(host, card, LocketSettings.GROUPS_HEARTBEAT, "ic_flash_small", false,
                LocketStrings.t("locket.groups_heartbeat_data_saver"), ToggleMode.RESTART, FilterCategory.SYSTEM,
                "network websocket 5 minutes battery", null);
        addFeatureToggle(host, card, LocketSettings.DATA_SAVER, "ic_flash_small", false,
                LocketStrings.t("locket.data_saver_lower_image_quality"), ToggleMode.RESTART, FilterCategory.SYSTEM,
                "network mobile data upload size", null);

        if (LocketSettings.FRIEND_NICKNAMES_ENABLED.isApplied()) {
            View nickRow = ui.addToggleRow(card, "ic_text", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.custom_friend_nicknames"), LocketSettings.FRIEND_NICKNAMES_ENABLED.localizedDescription(), ToggleMode.LIVE,
                    LocketSettings.FRIEND_NICKNAMES_ENABLED.get(),
                    checked -> LocketSettings.FRIEND_NICKNAMES_ENABLED.set(host, checked), null);
            pauseAffectedRows.add(nickRow);
            OptionGroupViews nickGroup = ui.addCollapsibleOptionGroup(card, LocketStrings.t("locket.manage_custom_friend_nicknames"));
            pauseAffectedOptionGroups.add(nickGroup);
            nickGroup.setLazyContentBuilder(() -> ui.addOptionValueRow(nickGroup.trayContainer,
                    LocketStrings.t("locket.manage_friend_nicknames"), LocketStrings.t("locket.edit"), false, () -> showFriendNicknamesSheet(host)));
            registerSearchEntry(
                    nickRow,
                    nickGroup,
                    "friends custom nicknames rename display name",
                    "manage friend nicknames",
                    FilterCategory.PRIVACY,
                    () -> isBoolModified(LocketSettings.FRIEND_NICKNAMES_ENABLED)
                            || !"{}".equals(LocketSettings.getFriendNicknamesJson()));
        }

        if (LocketSettings.FRIEND_LAST_SEND_ENABLED.isApplied()) {
            View lastSendRow = ui.addToggleRow(card, "ic_clock", LocketTheme.COLOR_WHITE_88, LocketTheme.COLOR_WHITE_08,
                    LocketStrings.t("locket.friend_last_locket_timestamp"), LocketSettings.FRIEND_LAST_SEND_ENABLED.localizedDescription(),
                    ToggleMode.LIVE, LocketSettings.FRIEND_LAST_SEND_ENABLED.get(),
                    checked -> LocketSettings.FRIEND_LAST_SEND_ENABLED.set(host, checked), null);
            pauseAffectedRows.add(lastSendRow);
            OptionGroupViews lastSendGroup = ui.addCollapsibleOptionGroup(card, LocketStrings.t("locket.view_recent_friend_send_timestamps"));
            pauseAffectedOptionGroups.add(lastSendGroup);
            lastSendGroup.setLazyContentBuilder(() -> ui.addOptionValueRow(lastSendGroup.trayContainer,
                    LocketStrings.t("locket.friend_last_locket_sent"), LocketStrings.t("locket.view"), false, () -> showFriendLastSendSheet(host)));
            registerSearchEntry(lastSendRow, lastSendGroup, "friends last locket timestamp date relative time",
                    "friend last locket sent",
                    FilterCategory.PRIVACY, () -> isBoolModified(LocketSettings.FRIEND_LAST_SEND_ENABLED));
        }

        registerSection(content, LocketStrings.t("locket.friends_network"), card);
    }

    // ------------------------------------------------------------------
    // Section 8: Privacy & Spoofers
    // ------------------------------------------------------------------

    private void buildPrivacyAndSpoofersSection(Activity host, LinearLayout content) {
        LinearLayout card = ui.buildCard();

        addFeatureToggle(
                host,
                card,
                LocketSettings.GHOST_LOCKETS,
                "ic_eye_slash",
                true,
                LocketStrings.t("locket.ghost_mode_for_lockets"),
                ToggleMode.LIVE,
                FilterCategory.PRIVACY,
                "viewed receipts silent view ghost lockets",
                enabled -> {
                    LocketPreferences.flush(host);
                    LocketQuickActionPill.refresh();
                    LocketGhostMode.install(host);
                });
        addFeatureToggle(
                host,
                card,
                LocketSettings.GHOST_CHAT,
                "ic_eye_slash",
                true,
                LocketStrings.t("locket.ghost_mode_for_chat"),
                ToggleMode.LIVE,
                FilterCategory.PRIVACY,
                "read receipts dm unseen ghost chat",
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
                    LocketStrings.t("locket.show_mark_as_viewed_read_icon"),
                    LocketSettings.GHOST_SHOW_MARK_ICON.localizedDescription(),
                    ToggleMode.LIVE,
                    LocketSettings.GHOST_SHOW_MARK_ICON.get(),
                    checked -> {
                        LocketSettings.GHOST_SHOW_MARK_ICON.set(host, checked);
                        LocketPreferences.flush(host);
                        LocketQuickActionPill.refresh();
                        LocketGhostMode.install(host);
                    },
                    null);
            pauseAffectedRows.add(ghostIconRow);
            registerSearchEntry(ghostIconRow, null, "privacy ghost mode show mark as viewed read eye icon button live",
                    "", FilterCategory.PRIVACY, () -> isBoolModified(LocketSettings.GHOST_SHOW_MARK_ICON));
        }
        addFeatureToggle(host, card, LocketSettings.EXIF_SCRUBBER, "ic_shield_verified", true, LocketStrings.t("locket.strip_upload_metadata"),
                ToggleMode.LIVE, FilterCategory.PRIVACY, "exif gps scrubber jpeg mp4", null);

        if (LocketSettings.LOCATION_SPOOF_ENABLED.isApplied()) {
            View locRow = ui.addToggleRow(
                    card,
                    "ic_location",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.spoof_location"),
                    LocketSettings.LOCATION_SPOOF_ENABLED.localizedDescription(),
                    ToggleMode.RESTART,
                    LocketSettings.LOCATION_SPOOF_ENABLED.get(),
                    checked -> {
                        LocketSettings.LOCATION_SPOOF_ENABLED.set(host, checked);
                        syncSpoofSubtitles();
                    },
                    this::showRestartBanner);
            locationSpoofSwitch = LocketSheetComponents.findToggleView(locRow);
            pauseAffectedRows.add(locRow);
            OptionGroupViews locGroup = ui.addCollapsibleOptionGroup(card, buildLocationSpoofChip());
            pauseAffectedOptionGroups.add(locGroup);
            locGroup.setLazyContentBuilder(() -> locationSpoofOptionChip = ui.addOptionValueRow(
                    locGroup.trayContainer,
                    LocketStrings.t("locket.spoof_coordinates"),
                    buildLocationSpoofChip(),
                    false,
                    () -> trackChildDialog(LocketSpoofDialogs.showLocationSpoofer(host, () -> {
                        syncSpoofSubtitles();
                        showRestartBanner();
                    }))));
            liveRefreshCallbacks.add(() -> locGroup.refreshSummary(buildLocationSpoofChip()));
            registerSearchEntry(
                    locRow,
                    locGroup,
                    "privacy spoof location coordinates weather city",
                    "spoof coordinates latitude longitude",
                    FilterCategory.PRIVACY,
                    () -> isBoolModified(LocketSettings.LOCATION_SPOOF_ENABLED)
                            || LocketSettings.hasSpoofCoordinates());
        }

        if (LocketSettings.STREAK_SPOOF_ENABLED.isApplied()) {
            View strRow = ui.addToggleRow(
                    card,
                    "ic_flame",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.spoof_streak"),
                    LocketSettings.STREAK_SPOOF_ENABLED.localizedDescription(),
                    ToggleMode.LIVE,
                    LocketSettings.STREAK_SPOOF_ENABLED.get(),
                    checked -> {
                        LocketSettings.STREAK_SPOOF_ENABLED.set(host, checked);
                        syncSpoofSubtitles();
                    },
                    null);
            streakSpoofSwitch = LocketSheetComponents.findToggleView(strRow);
            pauseAffectedRows.add(strRow);
            OptionGroupViews strGroup = ui.addCollapsibleOptionGroup(card, LocketSettings.STREAK_SPOOF_DAYS.localizedDescription());
            pauseAffectedOptionGroups.add(strGroup);
            strGroup.setLazyContentBuilder(() -> streakSpoofOptionChip = ui.addOptionValueRow(strGroup.trayContainer,
                    LocketStrings.t("locket.streak_days"), LocketSettings.STREAK_SPOOF_DAYS.localizedDescription(), false,
                    () -> trackChildDialog(LocketSpoofDialogs.showStreakSpoofer(host, this::syncSpoofSubtitles))));
            liveRefreshCallbacks.add(() -> strGroup.refreshSummary(LocketSettings.STREAK_SPOOF_DAYS.localizedDescription()));
            registerSearchEntry(
                    strRow,
                    strGroup,
                    "privacy spoof streak count flame",
                    "streak days",
                    FilterCategory.PRIVACY,
                    () -> isBoolModified(LocketSettings.STREAK_SPOOF_ENABLED)
                            || LocketSettings.STREAK_SPOOF_DAYS.get() > 0);
        }

        if (LocketSettings.TIME_SPOOF_ENABLED.isApplied()) {
            View timeRow = ui.addToggleRow(
                    card,
                    "ic_clock",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.spoof_time"),
                    LocketSettings.TIME_SPOOF_ENABLED.localizedDescription(),
                    ToggleMode.RESTART,
                    LocketSettings.TIME_SPOOF_ENABLED.get(),
                    checked -> {
                        LocketSettings.TIME_SPOOF_ENABLED.set(host, checked);
                        syncSpoofSubtitles();
                    },
                    this::showRestartBanner);
            timeSpoofSwitch = LocketSheetComponents.findToggleView(timeRow);
            pauseAffectedRows.add(timeRow);
            OptionGroupViews timeGroup = ui.addCollapsibleOptionGroup(card, LocketSettings.TIME_SPOOF_MILLIS.localizedDescription());
            pauseAffectedOptionGroups.add(timeGroup);
            timeGroup.setLazyContentBuilder(() -> timeSpoofOptionChip = ui.addOptionValueRow(
                    timeGroup.trayContainer,
                    LocketStrings.t("locket.spoofed_time"),
                    LocketSettings.TIME_SPOOF_MILLIS.localizedDescription(),
                    false,
                    () -> trackChildDialog(LocketSpoofDialogs.showTimeSpoofer(host, () -> {
                        syncSpoofSubtitles();
                        showRestartBanner();
                    }))));
            liveRefreshCallbacks.add(() -> timeGroup.refreshSummary(LocketSettings.TIME_SPOOF_MILLIS.localizedDescription()));
            registerSearchEntry(
                    timeRow,
                    timeGroup,
                    "privacy spoof time clock date",
                    "spoofed time timestamp",
                    FilterCategory.PRIVACY,
                    () -> isBoolModified(LocketSettings.TIME_SPOOF_ENABLED)
                            || LocketSettings.TIME_SPOOF_MILLIS.get() > 0L);
        }

        addFeatureToggle(host, card, LocketSettings.HIDE_ACCOUNT_DETAILS, "ic_shield_locked", false,
                LocketStrings.t("locket.hide_name_email_phone_in_settings"), ToggleMode.LIVE, FilterCategory.PRIVACY,
                "account privacy cover name email phone", enabled -> LocketAccountPrivacy.invalidate(host));
        addFeatureToggle(host, card, LocketSettings.SCREENSHOT_PRIVACY, "ic_no_photography", false,
                LocketStrings.t("locket.screenshot_privacy"), ToggleMode.LIVE, FilterCategory.PRIVACY,
                "screen recording capture secure flag", enabled -> LocketScreenshotPrivacy.apply(host));
        addFeatureToggle(host, card, LocketSettings.HIDE_FROM_RECENTS, "ic_eye_slash", false, LocketStrings.t("locket.hide_locket_in_recents"),
                ToggleMode.LIVE, FilterCategory.PRIVACY,
                "app switcher overview blank", enabled -> LocketHideFromRecents.apply(host));

        if (LocketSettings.BIOMETRIC_LOCK.isApplied()) {
            View bioRow = ui.addToggleRow(card, "ic_shield_locked", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.app_biometric_lock"), LocketSettings.BIOMETRIC_LOCK.localizedDescription(), ToggleMode.LIVE,
                    LocketSettings.BIOMETRIC_LOCK.get(),
                    checked -> LocketSettings.BIOMETRIC_LOCK.set(host, checked), null);
            pauseAffectedRows.add(bioRow);
            OptionGroupViews bioGroup = ui.addCollapsibleOptionGroup(card,
                    LocketStrings.t("locket.lock_timeout_s", LocketSettings.BIOMETRIC_TIMEOUT.localizedDescription()));
            pauseAffectedOptionGroups.add(bioGroup);
            bioGroup.setLazyContentBuilder(() -> {
                final TextView[] timeoutChip = new TextView[1];
                timeoutChip[0] = ui.addOptionValueRow(
                        bioGroup.trayContainer,
                        LocketStrings.t("locket.lock_timeout"),
                        LocketSettings.BIOMETRIC_TIMEOUT.localizedDescription(),
                        false,
                        () -> showBiometricTimeoutPicker(host, () -> {
                            String d = LocketSettings.BIOMETRIC_TIMEOUT.localizedDescription();
                            if (timeoutChip[0] != null) {
                                timeoutChip[0].setText(d);
                            }
                            bioGroup.refreshSummary(LocketStrings.t("locket.lock_timeout_s", d));
                        }));
            });
            registerSearchEntry(
                    bioRow,
                    bioGroup,
                    "privacy app biometric lock fingerprint face pin",
                    "lock timeout seconds minutes",
                    FilterCategory.PRIVACY,
                    () -> isBoolModified(LocketSettings.BIOMETRIC_LOCK)
                            || LocketSettings.BIOMETRIC_TIMEOUT.get()
                                    != LocketSettings.BIOMETRIC_TIMEOUT.defaultValue());
        }

        addFeatureToggle(host, card, LocketSettings.NOTIFICATION_SHIELD, "ic_shield_locked", true,
                LocketStrings.t("locket.notification_privacy_shield"), ToggleMode.LIVE, FilterCategory.PRIVACY,
                "silence push preview hide", null);
        addFeatureToggle(host, card, LocketSettings.DISABLE_HISTORY_ADS, "ic_block", false, LocketStrings.t("locket.disable_history_ads"),
                ToggleMode.RESTART, FilterCategory.PRIVACY, "sponsored cards remove ads", null);
        addFeatureToggle(host, card, LocketSettings.DISABLE_TELEMETRY, "ic_shield_verified", false, LocketStrings.t("locket.disable_telemetry"),
                ToggleMode.LIVE, FilterCategory.PRIVACY,
                "analytics firebase sentry appsflyer amplitude", disabled -> LocketTelemetry.apply(host));
        addFeatureToggle(host, card, LocketSettings.STREAK_SILENCER, "ic_mute", false, LocketStrings.t("locket.streak_nudge_silencer"),
                ToggleMode.RESTART, FilterCategory.PRIVACY, "daily streak reminder silence", null);
        addFeatureToggle(host, card, LocketSettings.DAILY_REMINDER_SILENCER, "ic_mute", false,
                LocketStrings.t("locket.disable_daily_reminders"), ToggleMode.RESTART, FilterCategory.PRIVACY,
                "notifications silence daily", null);
        addFeatureToggle(host, card, LocketSettings.STORE_REVIEW_SILENCER, "ic_mute", false,
                LocketStrings.t("locket.disable_store_review_prompts"), ToggleMode.RESTART, FilterCategory.PRIVACY,
                "play store rating popup", null);
        addFeatureToggle(host, card, LocketSettings.HIDE_REFERRAL_POPUPS, "ic_block", false,
                LocketStrings.t("locket.hide_rewarded_referral_popups"), ToggleMode.RESTART, FilterCategory.PRIVACY,
                "invite referral prompt", null);
        addFeatureToggle(host, card, LocketSettings.HIDE_BIRTHDAY_PROMPT, "ic_block", false, LocketStrings.t("locket.hide_birthday_prompt"),
                ToggleMode.LIVE, FilterCategory.PRIVACY, "birthday modal bottom sheet popup nag celebrate", null);
        addFeatureToggle(host, card, LocketSettings.PRIVACY_CHOICES, "ic_shield_verified", false,
                LocketStrings.t("locket.privacy_choices_setting"), ToggleMode.RESTART, FilterCategory.PRIVACY, "gdpr consent choices", null);
        addFeatureToggle(host, card, LocketSettings.ACCOUNT_DATA_EXPORT, "ic_save", false, LocketStrings.t("locket.account_data_export"),
                ToggleMode.RESTART, FilterCategory.PRIVACY, "download data gdpr export", null);
        addFeatureToggle(host, card, LocketSettings.BYPASS_RECAPTCHA, "ic_shield_verified", false,
                LocketStrings.t("locket.bypass_recaptcha_gates"), ToggleMode.RESTART, FilterCategory.PRIVACY,
                "captcha verification skip", null);
        addFeatureToggle(host, card, LocketSettings.UPLOAD_FAILURE_NOTIFICATIONS, "ic_info", false,
                LocketStrings.t("locket.upload_failure_notifications"), ToggleMode.RESTART, FilterCategory.PRIVACY,
                "moment upload failed alert", null);

        registerSection(content, LocketStrings.t("locket.privacy_spoofers"), card);
    }

    // ------------------------------------------------------------------
    // Section 9: Widget & System
    // ------------------------------------------------------------------

    private void buildWidgetAndSystemSection(Activity host, LinearLayout content) {
        LinearLayout card = ui.buildCard();

        if (LocketSettings.WIDGET_REFRESH_MINUTES.isApplied()) {
            final TextView[] refreshChipRef = new TextView[1];
            TextView refreshChip = ui.addModeChoiceRow(card, "ic_clock", LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.widget_refresh_interval"),
                    LocketStrings.t("locket.how_often_the_home_screen_widget_checks_for_new_lockets"), ToggleMode.RESTART,
                    LocketSettings.WIDGET_REFRESH_MINUTES.get() + LocketStrings.t("locket.min"),
                    () -> showWidgetRefreshPicker(host, refreshChipRef[0]));
            refreshChipRef[0] = refreshChip;
            View row = rowFromChip(refreshChip);
            pauseAffectedRows.add(row);
            registerSearchEntry(
                    row,
                    null,
                    "system widget refresh interval minutes background alarm",
                    "",
                    FilterCategory.SYSTEM,
                    () -> LocketSettings.WIDGET_REFRESH_MINUTES.get()
                            != LocketSettings.WIDGET_REFRESH_MINUTES.defaultValue());

            View nightRow = ui.addToggleRow(card, "ic_moon_stars", LocketTheme.COLOR_WHITE_88,
                    LocketTheme.COLOR_WHITE_08, LocketStrings.t("locket.pause_widget_refreshes_at_night"),
                    LocketSettings.WIDGET_PAUSE_NIGHT.localizedDescription(), ToggleMode.LIVE,
                    LocketSettings.WIDGET_PAUSE_NIGHT.get(),
                    checked -> LocketSettings.WIDGET_PAUSE_NIGHT.set(host, checked), null);
            pauseAffectedRows.add(nightRow);
            OptionGroupViews nightGroup = ui.addCollapsibleOptionGroup(card, LocketStrings.t("locket.sleep_window_s", formatWidgetNightHours()));
            pauseAffectedOptionGroups.add(nightGroup);
            nightGroup.setLazyContentBuilder(() -> {
                final TextView[] windowChip = new TextView[1];
                windowChip[0] = ui.addOptionValueRow(
                        nightGroup.trayContainer,
                        LocketStrings.t("locket.sleep_hours_window"),
                        formatWidgetNightHours(),
                        false,
                        () -> showWidgetNightHoursSheet(host, () -> {
                            String w = formatWidgetNightHours();
                            if (windowChip[0] != null) {
                                windowChip[0].setText(w);
                            }
                            nightGroup.refreshSummary(LocketStrings.t("locket.sleep_window_s", w));
                        }));
            });
            registerSearchEntry(
                    nightRow,
                    nightGroup,
                    "system widget pause night sleep hours",
                    "sleep hours window start end",
                    FilterCategory.SYSTEM,
                    () -> isBoolModified(LocketSettings.WIDGET_PAUSE_NIGHT)
                            || LocketSettings.WIDGET_NIGHT_START_HOUR.get()
                                    != LocketSettings.WIDGET_NIGHT_START_HOUR.defaultValue()
                            || LocketSettings.WIDGET_NIGHT_END_HOUR.get()
                                    != LocketSettings.WIDGET_NIGHT_END_HOUR.defaultValue());

            View battRow = ui.addToggleRow(card, "ic_battery", LocketTheme.COLOR_WHITE_88, LocketTheme.COLOR_WHITE_08,
                    LocketStrings.t("locket.pause_widget_on_low_battery"), LocketSettings.WIDGET_PAUSE_LOW_BATTERY.localizedDescription(),
                    ToggleMode.LIVE, LocketSettings.WIDGET_PAUSE_LOW_BATTERY.get(),
                    checked -> LocketSettings.WIDGET_PAUSE_LOW_BATTERY.set(host, checked), null);
            pauseAffectedRows.add(battRow);
            OptionGroupViews battGroup = ui.addCollapsibleOptionGroup(card,
                    LocketStrings.t("locket.threshold_s", LocketSettings.WIDGET_LOW_BATTERY_PCT.get() + "%"));
            pauseAffectedOptionGroups.add(battGroup);
            battGroup.setLazyContentBuilder(() -> {
                final TextView[] battChip = new TextView[1];
                battChip[0] = ui.addOptionValueRow(
                        battGroup.trayContainer,
                        LocketStrings.t("locket.low_battery_threshold"),
                        LocketSettings.WIDGET_LOW_BATTERY_PCT.get() + "%",
                        false,
                        () -> showWidgetBatteryThresholdPicker(host, () -> {
                            String pct = LocketSettings.WIDGET_LOW_BATTERY_PCT.get() + "%";
                            if (battChip[0] != null) {
                                battChip[0].setText(pct);
                            }
                            battGroup.refreshSummary(LocketStrings.t("locket.threshold_s", pct));
                        }));
            });
            registerSearchEntry(
                    battRow,
                    battGroup,
                    "system widget pause low battery power saver",
                    "low battery threshold percent",
                    FilterCategory.SYSTEM,
                    () -> isBoolModified(LocketSettings.WIDGET_PAUSE_LOW_BATTERY)
                            || LocketSettings.WIDGET_LOW_BATTERY_PCT.get()
                                    != LocketSettings.WIDGET_LOW_BATTERY_PCT.defaultValue());
        }

        if (LocketSettings.CUSTOM_WIDGET.isApplied()) {
            addFeatureToggle(host, card, LocketSettings.WIDGET_HIDE_CAPTIONS, "ic_text", false, LocketStrings.t("locket.widget_hide_captions"),
                    ToggleMode.LIVE, FilterCategory.SYSTEM,
                    "home screen widget text overlay", enabled -> notifyWidgetChanged(host));
            addFeatureToggle(host, card, LocketSettings.WIDGET_HIDE_SENDER_AVATAR, "ic_eye_slash", false,
                    LocketStrings.t("locket.widget_hide_sender_avatar"), ToggleMode.LIVE, FilterCategory.SYSTEM,
                    "home screen widget profile picture", enabled -> notifyWidgetChanged(host));
            addFeatureToggle(host, card, LocketSettings.WIDGET_HIDE_BADGES, "ic_sparkle", false,
                    LocketStrings.t("locket.widget_hide_badges_streak"), ToggleMode.LIVE, FilterCategory.SYSTEM,
                    "home screen widget badge", enabled -> notifyWidgetChanged(host));
            addFeatureToggle(host, card, LocketSettings.WIDGET_HIDE_FRAME, "ic_widget", false,
                    LocketStrings.t("locket.widget_hide_widget_frame"), ToggleMode.LIVE, FilterCategory.SYSTEM,
                    "home screen widget decorative border", enabled -> notifyWidgetChanged(host));

            View blurRow = ui.addToggleRow(
                    card,
                    "ic_eye_slash",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.widget_privacy_blur"),
                    LocketSettings.WIDGET_PRIVACY_BLUR.localizedDescription(),
                    ToggleMode.LIVE,
                    LocketSettings.WIDGET_PRIVACY_BLUR.get(),
                    checked -> {
                        LocketSettings.WIDGET_PRIVACY_BLUR.set(host, checked);
                        notifyWidgetChanged(host);
                    },
                    null);
            pauseAffectedRows.add(blurRow);
            OptionGroupViews blurGroup = ui.addCollapsibleOptionGroup(card,
                    LocketStrings.t("locket.blur_strength_s", LocketSettings.WIDGET_BLUR_STRENGTH.localizedDescription()));
            pauseAffectedOptionGroups.add(blurGroup);
            blurGroup.setLazyContentBuilder(() -> {
                final TextView[] blurChip = new TextView[1];
                blurChip[0] = ui.addOptionValueRow(
                        blurGroup.trayContainer,
                        LocketStrings.t("locket.blur_strength"),
                        LocketSettings.WIDGET_BLUR_STRENGTH.localizedDescription(),
                        false,
                        () -> showWidgetBlurStrengthPicker(host, () -> {
                            String d = LocketSettings.WIDGET_BLUR_STRENGTH.localizedDescription();
                            if (blurChip[0] != null) {
                                blurChip[0].setText(d);
                            }
                            blurGroup.refreshSummary(LocketStrings.t("locket.blur_strength_s", d));
                        }));
            });
            registerSearchEntry(
                    blurRow,
                    blurGroup,
                    "system widget privacy blur home screen",
                    "blur strength light medium heavy",
                    FilterCategory.SYSTEM,
                    () -> isBoolModified(LocketSettings.WIDGET_PRIVACY_BLUR)
                            || LocketSettings.WIDGET_BLUR_STRENGTH.get()
                                    != LocketSettings.WIDGET_BLUR_STRENGTH.defaultValue());
        }

        addFeatureToggle(host, card, LocketSettings.CONFIG_OVERRIDES_ENABLED, "ic_settings", false, LocketStrings.t("locket.config_overrides"),
                ToggleMode.RESTART, FilterCategory.SYSTEM, "debug hidden feature config", null);

        if (LocketSettings.UPLOAD_DEBUG.isApplied()) {
            addFeatureToggle(host, card, LocketSettings.UPLOAD_DEBUG, "ic_bug", false, LocketStrings.t("locket.upload_size_debug"),
                    ToggleMode.LIVE, FilterCategory.SYSTEM, "debug toast file size logcat", null);
            TextView lastUpSub = ui.addActionRow(card, "ic_save", LocketTheme.COLOR_WHITE_88,
                    LocketTheme.COLOR_WHITE_08, LocketStrings.t("locket.last_upload"), LocketUploadDebug.getLastUploadLocalized(),
                    LocketTheme.COLOR_WHITE, null);
            registerSearchEntry(rowFromSubtitle(lastUpSub), null, "system debug last upload size", "", FilterCategory.SYSTEM, null);
        }

        String lastExit = LocketLogger.getLastExitSummary();
        if (lastExit != null) {
            TextView exitSub = ui.addActionRow(card, "ic_info", LocketTheme.COLOR_DANGER, LocketTheme.COLOR_DANGER_TINT,
                    LocketStrings.t("locket.last_exit"), lastExit, LocketTheme.COLOR_WHITE, null);
            registerSearchEntry(rowFromSubtitle(exitSub), null, "system debug last exit crash anr", "", FilterCategory.SYSTEM, null);
        }

        TextView restartSub = ui.addActionRow(card, "ic_refresh", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT,
                LocketStrings.t("locket.restart_locket"), LocketStrings.t("locket.closes_and_reopens_locket_so_changed_settings_take_effect"),
                LocketTheme.COLOR_WHITE, () -> confirmRestart(host));
        registerSearchEntry(rowFromSubtitle(restartSub), null, "system restart locket relaunch apply changes", "", FilterCategory.SYSTEM, null);

        TextView resetSub = ui.addActionRow(card, "ic_reset", LocketTheme.COLOR_DANGER, LocketTheme.COLOR_DANGER_TINT,
                LocketStrings.t("locket.reset_settings"), LocketStrings.t("locket.clears_all_saved_locket_extra_settings_back_to_defaults"),
                LocketTheme.COLOR_DANGER, () -> confirmReset(host));
        registerSearchEntry(rowFromSubtitle(resetSub), null, "system reset settings defaults clear preferences", "", FilterCategory.SYSTEM, null);

        registerSection(content, LocketStrings.t("locket.widget_system"), card);
    }

    // ------------------------------------------------------------------
    // Section 10: About & Credits
    // ------------------------------------------------------------------

    private void buildAboutSection(Activity host, LinearLayout content) {
        LinearLayout card = ui.buildCard();
        float d = theme.density();

        View hero = ui.addAuthorSpotlightCard(card, "T", "toidicakhia", LocketStrings.t("locket.owner"),
                LocketStrings.t("locket.morphe_app_patches_s", bundleVersion()),
                LocketStrings.t("locket.s_app_v_s", OWNER_REPO_LABEL, appVersion(host)),
                LocketIcons.buildGitHubDrawable(d, LocketTheme.COLOR_GOLD), LocketStrings.t("locket.github"),
                () -> openExternalUrl(host, OWNER_REPO_URL, LocketStrings.t("locket.github_url")),
                () -> copyTextWithToast(host, LocketStrings.t("locket.github_url"), OWNER_REPO_URL, LocketStrings.t("locket.copied_repository_url")),
                LocketIcons.buildKofiDrawable(d, LocketTheme.COLOR_WHITE), LocketStrings.t("locket.donate_ko_fi"),
                () -> openExternalUrl(host, DONATION_URL, LocketStrings.t("locket.ko_fi_url")),
                () -> copyTextWithToast(host, LocketStrings.t("locket.ko_fi_url"), DONATION_URL, LocketStrings.t("locket.copied_ko_fi_url")));
        registerSearchEntry(hero, null,
                "about credits owner toidicakhia morphe app patches github donate ko-fi version bundle", "",
                FilterCategory.SYSTEM, null);

        View dinoRow = ui.addCompactCreditRow(card, LocketIcons.buildGitHubDrawable(d, LocketTheme.COLOR_WHITE_60),
                "dinokhoa", LocketStrings.t("locket.collaborator_maintainer_github_com_n0td1n0kh0a"), "ic_chevron_right",
                () -> openExternalUrl(host, MAINTAINER_URL, "dinokhoa GitHub"),
                () -> copyTextWithToast(host, LocketStrings.t("locket.github_url"), MAINTAINER_URL, LocketStrings.t("locket.copied_maintainer_url")));
        registerSearchEntry(dinoRow, null, "about credits collaborator maintainer dinokhoa", "", FilterCategory.SYSTEM, null);

        View akiraRow = ui.addCompactCreditRow(card, LocketIcons.buildGitHubDrawable(d, LocketTheme.COLOR_WHITE_60),
                "RyuuseiAkira", LocketStrings.t("locket.settings_ui_restored_features_adapted_from_ryuuseiakira_lock"),
                "ic_chevron_right", () -> openExternalUrl(host, AKIRA_REPO_URL, "locket-patches GitHub"),
                () -> copyTextWithToast(host, LocketStrings.t("locket.github_url"), AKIRA_REPO_URL, LocketStrings.t("locket.copied_locket_patches_url")));
        registerSearchEntry(akiraRow, null, "about credits akira ryuuseiakira locket-patches ui", "", FilterCategory.SYSTEM, null);

        View kazeRow = ui.addCompactCreditRow(card, LocketIcons.buildGitHubDrawable(d, LocketTheme.COLOR_WHITE_60),
                "k4z3x0r", LocketStrings.t("locket.upstream_credits_k4z3x0r_kazexor_patches_gpl_3_0"), "ic_chevron_right",
                () -> openExternalUrl(host, KAZEXOR_REPO_URL, "kazexor-patches GitHub"),
                () -> copyTextWithToast(host, LocketStrings.t("locket.github_url"), KAZEXOR_REPO_URL, LocketStrings.t("locket.copied_kazexor_patches_url")));
        registerSearchEntry(kazeRow, null, "about credits upstream kazexor k4z3x0r", "", FilterCategory.SYSTEM, null);

        TextView discSub = ui.addActionRow(card, "ic_shield_verified", LocketTheme.COLOR_WHITE_60,
                LocketTheme.COLOR_WHITE_08, LocketStrings.t("locket.official_source_disclaimer"),
                LocketStrings.t("locket.if_you_paid_for_this_build_or_got_it_from_anywhere_other_tha"),
                LocketTheme.COLOR_WHITE_88, null);
        registerSearchEntry(rowFromSubtitle(discSub), null, "about disclaimer official source free gpl", "", FilterCategory.SYSTEM, null);

        registerSection(content, LocketStrings.t("locket.about_credits"), card);
    }

    // ------------------------------------------------------------------
    // Picker & modal helpers (100% dark bottom sheets)
    // ------------------------------------------------------------------

    private void showGoldColorPicker(Activity host, TextView chip) {
        String[][] options = LocketSettings.GOLD_COLOR_OPTIONS;
        LocketOptionPickerDialog.Spec.Builder b = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.gold_colour"))
                .subtitle(LocketStrings.t("locket.applies_after_restarting_locket"))
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(LocketSettings.getGoldColor().toUpperCase(Locale.US))
                .defaultValue(LocketSettings.STOCK_GOLD_COLOR);
        for (int i = 0; i < options.length; i++) {
            String[] opt = options[i];
            b.addPreset(LocketStrings.t(LocketSettings.GOLD_COLOR_NAME_IDS[i]) + " (" + opt[0] + ")", opt[0]);
        }
        b.onSave(val -> {
            LocketSettings.setGoldColor(host, val);
            LocketPreferences.flush(host);
            if (chip != null) {
                chip.setText(localizedGoldColorLabel(val));
            }
            showRestartBanner();
        });
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, b.build(), null));
    }

    private void showFontPicker(Activity host) {
        String normalized = LocketFonts.normalizeFontFamily(LocketSettings.CUSTOM_FONT.get());
        LocketOptionPickerDialog.Spec.Builder b = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.app_font"))
                .subtitle(LocketStrings.t("locket.choose_proxima_soft_default_a_system_family_or_import_a_ttf"))
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(normalized)
                .defaultValue(LocketFonts.FAMILY_DEFAULT)
                .addPreset(LocketStrings.t("locket.proxima_soft_default"),
                        LocketFonts.FAMILY_DEFAULT, LocketStrings.t("locket.locket_s_bundled_proxima_soft_typeface"))
                .addPreset(LocketStrings.t("locket.import_ttf_otf_file"), "__import__", LocketStrings.t("locket.pick_a_font_file_from_device_storage"));
        if (LocketFonts.hasCustomImportedFont(host)) {
            b.addPreset(LocketStrings.t("locket.imported_custom_font"), LocketFonts.FAMILY_CUSTOM_FILE, LocketStrings.t("locket.use_your_saved_ttf_otf_file"));
        }
        b.addPreset(LocketStrings.t("locket.sans_serif"), "sans-serif")
                .addPreset(LocketStrings.t("locket.sans_serif_medium"), "sans-serif-medium")
                .addPreset(LocketStrings.t("locket.sans_serif_light"), "sans-serif-light")
                .addPreset(LocketStrings.t("locket.sans_serif_condensed"), "sans-serif-condensed")
                .addPreset(LocketStrings.t("locket.serif"), "serif")
                .addPreset(LocketStrings.t("locket.monospace"), "monospace")
                .addPreset(LocketStrings.t("locket.cursive"), "cursive")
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
        LocketOptionPickerDialog.Spec.Builder b = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.camera_film_style"))
                .subtitle(LocketStrings.t("locket.applies_to_new_captures_immediately"))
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
                chip.setText(LocketStrings.t(LocketSettings.CAMERA_FILM_STYLE.localizedDescription()));
            }
            invalidateFilmTint(host);
        });
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, b.build(), null));
    }

    private void showTorchHoldDelayPicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.hold_delay"))
                .subtitle(LocketStrings.t("locket.how_long_to_hold_the_viewfinder_flash_icon_to_toggle_always"))
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.TORCH_HOLD_DELAY_MS.min(), LocketSettings.TORCH_HOLD_DELAY_MS.max())
                .unit("ms")
                .currentValue(Integer.toString(LocketSettings.TORCH_HOLD_DELAY_MS.get()))
                .defaultValue(Integer.toString(LocketSettings.TORCH_HOLD_DELAY_MS.defaultValue()))
                .addPreset(LocketStrings.t("locket.250_ms"), "250")
                .addPreset(LocketStrings.t("locket.350_ms_default"), "350")
                .addPreset(LocketStrings.t("locket.500_ms"), "500")
                .addPreset(LocketStrings.t("locket.750_ms"), "750")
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
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.extended_zoom_tap_stops"))
                .subtitle(
                        LocketStrings.t("locket.custom_stop_cycle_when_tapping_the_viewfinder_zoom_pill_28_s"))
                .kind(LocketOptionPickerDialog.InputKind.ZOOM_STOPS)
                .currentValue(currentEditable)
                .defaultValue("0.5, 1, 2, 3")
                .addPreset(LocketStrings.t("locket.0_5_1_2"), "0.5, 1, 2")
                .addPreset(LocketStrings.t("locket.0_5_1_3"), "0.5, 1, 3")
                .addPreset(LocketStrings.t("locket.0_5_1_2_3_default"), "0.5, 1, 2, 3")
                .addPreset(LocketStrings.t("locket.0_5_1_2_3_5"), "0.5, 1, 2, 3, 5")
                .addPreset(LocketStrings.t("locket.1_2_3_no_ultrawide"), "1, 2, 3")
                .validator(LocketExtraDialog::validateZoomTapStopsInput)
                .onSave(val -> {
                    LocketSettings.setZoomTapStops(host, normalizeZoomTapStopsInput(val));
                    LocketPreferences.flush(host);
                    if (chip != null) {
                        chip.setText(formatZoomStopsChip());
                    }
                    Toast.makeText(host, LocketStrings.t("locket.zoom_stops_updated_live"), Toast.LENGTH_SHORT)
                            .show();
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
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.jpeg_quality"))
                .subtitle(LocketStrings.t("locket.full_photo_compression_quality_50100_applies_to_the_next_pho"))
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.PHOTO_QUALITY.min(), LocketSettings.PHOTO_QUALITY.max())
                .unit("%")
                .currentValue(Integer.toString(LocketSettings.PHOTO_QUALITY.get()))
                .defaultValue(Integer.toString(LocketSettings.PHOTO_QUALITY.defaultValue()))
                .addPreset(LocketStrings.t("locket.70_smaller_files"), "70")
                .addPreset(LocketStrings.t("locket.80_default"), "80")
                .addPreset(LocketStrings.t("locket.90_high_quality"), "90")
                .addPreset(LocketStrings.t("locket.95_very_high"), "95")
                .addPreset(LocketStrings.t("locket.100_max"), "100")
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
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.video_quality_bitrate"))
                .subtitle(LocketStrings.t("locket.higher_bitrate_keeps_more_detail_6001200_kbps_applies_to_nex"))
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.VIDEO_BITRATE.min(), LocketSettings.VIDEO_BITRATE.max())
                .unit("kbps")
                .currentValue(Integer.toString(LocketSettings.VIDEO_BITRATE.get()))
                .defaultValue(Integer.toString(LocketSettings.VIDEO_BITRATE.defaultValue()))
                .addPreset(LocketStrings.t("locket.600_kbps_data_saver"), "600")
                .addPreset(LocketStrings.t("locket.800_kbps_balanced"), "800")
                .addPreset(LocketStrings.t("locket.1000_kbps_default"), "1000")
                .addPreset(LocketStrings.t("locket.1200_kbps_max_detail"), "1200")
                .onSave(val -> {
                    LocketSettings.VIDEO_BITRATE.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, onSaved));
    }

    private void showMaxVideoLengthPicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.max_recording_time"))
                .subtitle(LocketStrings.t("locket.camera_recordings_stop_at_this_length_160_seconds"))
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.MAX_VIDEO_LENGTH_SECONDS.min(), LocketSettings.MAX_VIDEO_LENGTH_SECONDS.max())
                .unit("s")
                .currentValue(Integer.toString(LocketSettings.MAX_VIDEO_LENGTH_SECONDS.get()))
                .defaultValue(Integer.toString(LocketSettings.MAX_VIDEO_LENGTH_SECONDS.defaultValue()))
                .addPreset(LocketStrings.t("locket.10_seconds_stock"), "10")
                .addPreset(LocketStrings.t("locket.15_seconds"), "15")
                .addPreset(LocketStrings.t("locket.30_seconds"), "30")
                .addPreset(LocketStrings.t("locket.60_seconds_default"), "60")
                .onSave(val -> {
                    LocketSettings.MAX_VIDEO_LENGTH_SECONDS.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, onSaved));
    }

    private void showVideoSizePicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.video_size"))
                .subtitle(LocketStrings.t("locket.square_upload_target_resolution_applies_to_the_next_video"))
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(Integer.toString(LocketSettings.VIDEO_SIZE.get()))
                .defaultValue("0")
                .addPreset(LocketStrings.t("locket.auto_fit_6_mib"), "0")
                .addPreset(LocketStrings.t("locket.720720"), "720")
                .addPreset(LocketStrings.t("locket.576576"), "576")
                .addPreset(LocketStrings.t("locket.480480"), "480")
                .addPreset(LocketStrings.t("locket.368368"), "368")
                .addPreset(LocketStrings.t("locket.256256"), "256")
                .addPreset(LocketStrings.t("locket.176176"), "176")
                .onSave(val -> {
                    LocketSettings.VIDEO_SIZE.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, onSaved));
    }

    private void showDefaultReactionPicker(Activity host, TextView chip) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.default_reaction"))
                .subtitle(LocketStrings.t("locket.enter_1_emoji_or_choose_a_preset_applies_after_restart"))
                .kind(LocketOptionPickerDialog.InputKind.EMOJI_TEXT)
                .range(1, 1)
                .currentValue(LocketSettings.DEFAULT_REACTION.get())
                .defaultValue("")
                .addPreset(LocketStrings.t("locket.locket_s_order_default"), "")
                .addPreset(LocketStrings.t("locket.yellow_heart"), "\uD83D\uDC9B")
                .addPreset(LocketStrings.t("locket.fire"), "\uD83D\uDD25")
                .addPreset(LocketStrings.t("locket.laugh"), "\uD83D\uDE02")
                .addPreset(LocketStrings.t("locket.red_heart"), "\u2764\uFE0F")
                .addPreset(LocketStrings.t("locket.skull"), "\uD83D\uDC80")
                .addPreset(LocketStrings.t("locket.smiling_hearts"), "\uD83E\uDD70")
                .onSave(val -> {
                    LocketSettings.DEFAULT_REACTION.set(host, val);
                    LocketPreferences.flush(host);
                    if (chip != null) {
                        chip.setText(LocketStrings.t(LocketSettings.DEFAULT_REACTION.localizedDescription()));
                    }
                    showRestartBanner();
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, null));
    }

    private void showCustomQuickReactionsPicker(Activity host, Runnable onSaved) {
        String current = String.join(" ", LocketSettings.getCustomQuickReactionsList());
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.reaction_emojis"))
                .subtitle(LocketStrings.t("locket.120_emojis_shown_on_the_quick_reaction_bar_applies_after_res"))
                .kind(LocketOptionPickerDialog.InputKind.EMOJI_TEXT)
                .range(1, 20)
                .currentValue(current)
                .defaultValue("")
                .addPreset(LocketStrings.t("locket.classic_2"),
                        "\u2764\uFE0F \uD83D\uDD25 \uD83D\uDE02 \uD83D\uDE2D \uD83D\uDC80")
                .addPreset(LocketStrings.t("locket.warm"),
                        "\uD83D\uDC9B \uD83E\uDD70 \u2728 \uD83D\uDD25 \uD83D\uDE02")
                .addPreset(LocketStrings.t("locket.hype_2"),
                        "\uD83D\uDD25 \uD83D\uDC80 \uD83D\uDE2D \uD83D\uDCAF \uD83E\uDEF6")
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
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.vip_save_base_folder"))
                .subtitle(
                        LocketStrings.t("locket.choose_a_base_gallery_folder_under_pictures_dcim_or_movies_e"))
                .kind(LocketOptionPickerDialog.InputKind.FOLDER_PATH)
                .currentValue(LocketSettings.VIP_SAVE_BASE_DIR.get())
                .defaultValue("Pictures/Locket")
                .addPreset(LocketStrings.t("locket.pictures_locket_default"), "Pictures/Locket")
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
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.lock_timeout"))
                .subtitle(LocketStrings.t("locket.grace_period_in_background_before_re_locking_03600_s"))
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(0, 3600)
                .unit("s")
                .currentValue(Integer.toString(LocketSettings.BIOMETRIC_TIMEOUT.get()))
                .defaultValue(Integer.toString(LocketSettings.BIOMETRIC_TIMEOUT.defaultValue()))
                .addPreset(LocketStrings.t("locket.immediately_0_s"), "0")
                .addPreset(LocketStrings.t("locket.30_seconds"), "30")
                .addPreset(LocketStrings.t("locket.1_minute_default"), "60")
                .addPreset(LocketStrings.t("locket.5_minutes"), "300")
                .addPreset(LocketStrings.t("locket.15_minutes"), "900")
                .onSave(val -> {
                    LocketSettings.BIOMETRIC_TIMEOUT.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, onSaved));
    }

    private void showWidgetRefreshPicker(Activity host, TextView chip) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.widget_refresh_interval"))
                .subtitle(LocketStrings.t("locket.background_polling_interval_in_minutes_160_applies_after_res"))
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.WIDGET_REFRESH_MINUTES.min(), LocketSettings.WIDGET_REFRESH_MINUTES.max())
                .unit("min")
                .currentValue(Integer.toString(LocketSettings.WIDGET_REFRESH_MINUTES.get()))
                .defaultValue(Integer.toString(LocketSettings.WIDGET_REFRESH_MINUTES.defaultValue()))
                .addPreset(LocketStrings.t("locket.5_minutes"), "5")
                .addPreset(LocketStrings.t("locket.8_minutes_default"), "8")
                .addPreset(LocketStrings.t("locket.15_minutes"), "15")
                .addPreset(LocketStrings.t("locket.30_minutes"), "30")
                .addPreset(LocketStrings.t("locket.60_minutes"), "60")
                .onSave(val -> {
                    LocketSettings.WIDGET_REFRESH_MINUTES.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                    if (chip != null) {
                        chip.setText(LocketSettings.WIDGET_REFRESH_MINUTES.get() + LocketStrings.t("locket.min"));
                    }
                    showRestartBanner();
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, null));
    }

    private void showWidgetBatteryThresholdPicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.low_battery_threshold"))
                .subtitle(LocketStrings.t("locket.pause_widget_refreshes_at_or_below_this_battery_percentage_5"))
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.WIDGET_LOW_BATTERY_PCT.min(), LocketSettings.WIDGET_LOW_BATTERY_PCT.max())
                .unit("%")
                .currentValue(Integer.toString(LocketSettings.WIDGET_LOW_BATTERY_PCT.get()))
                .defaultValue(Integer.toString(LocketSettings.WIDGET_LOW_BATTERY_PCT.defaultValue()))
                .addPreset(LocketStrings.t("locket.10"), "10")
                .addPreset(LocketStrings.t("locket.15_default"), "15")
                .addPreset(LocketStrings.t("locket.20"), "20")
                .addPreset(LocketStrings.t("locket.30"), "30")
                .onSave(val -> {
                    LocketSettings.WIDGET_LOW_BATTERY_PCT.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, onSaved));
    }

    private void showWidgetBlurStrengthPicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.widget_blur_strength"))
                .subtitle(LocketStrings.t("locket.privacy_blur_intensity_on_the_home_screen_widget_20100"))
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.WIDGET_BLUR_STRENGTH.min(), LocketSettings.WIDGET_BLUR_STRENGTH.max())
                .unit("%")
                .currentValue(Integer.toString(LocketSettings.WIDGET_BLUR_STRENGTH.get()))
                .defaultValue(Integer.toString(LocketSettings.WIDGET_BLUR_STRENGTH.defaultValue()))
                .addPreset(LocketStrings.t("locket.light_40"), "40")
                .addPreset(LocketStrings.t("locket.medium_70_default"), "70")
                .addPreset(LocketStrings.t("locket.heavy_95"), "95")
                .onSave(val -> {
                    LocketSettings.WIDGET_BLUR_STRENGTH.set(host, Integer.parseInt(val));
                    notifyWidgetChanged(host);
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, onSaved));
    }

    private void showFriendNicknamesSheet(Activity host) {
        showTrackedChildDialog(
                new SimpleModalSheet(host, theme, LocketStrings.t("locket.friend_nicknames"), LocketStrings.t("locket.set_or_remove_custom_display_nicknames"), true) {
                    @Override
                    protected void populateBody(Activity a, LinearLayout body) {
                        LinearLayout card = ui.buildCard();
                        card.setPadding(theme.dp(14), theme.dp(14), theme.dp(14), theme.dp(14));

                        EditText friendInput =
                                buildModalInput(a, "", LocketStrings.t("locket.friend_name_or_username"), InputType.TYPE_CLASS_TEXT);
                        card.addView(friendInput);

                        EditText nickInput = buildModalInput(
                                a, "", LocketStrings.t("locket.custom_nickname_leave_empty_to_remove"), InputType.TYPE_CLASS_TEXT);
                        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        nlp.topMargin = theme.dp(10);
                        nickInput.setLayoutParams(nlp);
                        card.addView(nickInput);

                        TextView current = new TextView(a);
                        current.setText(LocketStrings.t("locket.saved_s", LocketSettings.getFriendNicknamesJson()));
                        current.setTextColor(LocketTheme.COLOR_WHITE_60);
                        current.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                        current.setTypeface(theme.fontMedium);
                        current.setPadding(0, theme.dp(10), 0, 0);
                        card.addView(current);

                        body.addView(card);
                        body.addView(buildModalActionRow(a, LocketStrings.t("locket.close"), LocketStrings.t("locket.save"), this::dismiss, () -> {
                            String friendKey = friendInput.getText() == null
                                    ? ""
                                    : friendInput.getText().toString().trim();
                            String nickname = nickInput.getText() == null
                                    ? ""
                                    : nickInput.getText().toString().trim();
                            if (friendKey.isEmpty()) {
                                friendInput.setError(LocketStrings.t("locket.enter_a_friend_name_or_username"));
                                return;
                            }
                            LocketFriendExtras.setNickname(a, friendKey, nickname);
                            LocketPreferences.flush(a);
                            dismiss();
                        }));
                    }
                });
    }

    private void showFriendLastSendSheet(Activity host) {
        List<String> lines = LocketFriendExtras.getFormattedLastSends();
        String message = lines.isEmpty()
                ? LocketStrings.t("locket.no_friend_locket_timestamps_recorded_yet")
                : TextUtils.join("\n", lines);
        showTrackedChildDialog(
                new SimpleModalSheet(
                        host, theme, LocketStrings.t("locket.friend_last_locket_sent_2"), LocketStrings.t("locket.most_recent_recorded_moment_per_friend"), false) {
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
        showTrackedChildDialog(
                new SimpleModalSheet(
                        host, theme, LocketStrings.t("locket.sleep_hours_window_2"), LocketStrings.t("locket.enter_24_hour_start_and_end_hours_023"), true) {
                    @Override
                    protected void populateBody(Activity a, LinearLayout body) {
                        LinearLayout card = ui.buildCard();
                        card.setPadding(theme.dp(14), theme.dp(14), theme.dp(14), theme.dp(14));

                        EditText startInput = buildModalInput(
                                a,
                                String.valueOf(LocketSettings.getWidgetNightStartHour()),
                                LocketStrings.t("locket.start_hour_0_23_default_23"),
                                InputType.TYPE_CLASS_NUMBER);
                        card.addView(startInput);

                        EditText endInput = buildModalInput(
                                a,
                                String.valueOf(LocketSettings.getWidgetNightEndHour()),
                                LocketStrings.t("locket.end_hour_0_23_default_6"),
                                InputType.TYPE_CLASS_NUMBER);
                        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        elp.topMargin = theme.dp(10);
                        endInput.setLayoutParams(elp);
                        card.addView(endInput);

                        body.addView(card);
                        body.addView(buildModalActionRow(a, LocketStrings.t("locket.cancel"), LocketStrings.t("locket.save"), this::dismiss, () -> {
                            String startRaw = startInput.getText() == null
                                    ? ""
                                    : startInput.getText().toString().trim();
                            String endRaw = endInput.getText() == null
                                    ? ""
                                    : endInput.getText().toString().trim();
                            final int start;
                            final int end;
                            try {
                                start = Integer.parseInt(startRaw);
                                end = Integer.parseInt(endRaw);
                            } catch (NumberFormatException ignored) {
                                startInput.setError(LocketStrings.t("locket.enter_hours_between_0_and_23"));
                                return;
                            }
                            if (start < 0 || start > 23) {
                                startInput.setError(LocketStrings.t("locket.start_hour_must_be_023"));
                                return;
                            }
                            if (end < 0 || end > 23) {
                                endInput.setError(LocketStrings.t("locket.end_hour_must_be_023"));
                                return;
                            }
                            LocketSettings.setWidgetNightHours(a, start, end);
                            LocketPreferences.flush(a);
                            if (onSaved != null) {
                                onSaved.run();
                            }
                            dismiss();
                        }));
                    }
                });
    }

    private static String logLevelDescription(String level) {
        String normalized = LocketLogger.normalizeLevel(level);
        if (LocketLogger.LEVEL_MINIMAL.equals(normalized)) {
            return "Minimal (errors and crashes only)";
        }
        if (LocketLogger.LEVEL_DETAILED.equals(normalized)) {
            return "Detailed (includes debug traces and startup logcat)";
        }
        return "Normal (errors, warnings, and key events)";
    }

    private static String localizedLogLevelDescription(String level) {
        String normalized = LocketLogger.normalizeLevel(level);
        if (LocketLogger.LEVEL_MINIMAL.equals(normalized)) {
            return LocketStrings.t("locket.minimal_errors_and_crashes_only");
        }
        if (LocketLogger.LEVEL_DETAILED.equals(normalized)) {
            return LocketStrings.t("locket.detailed_includes_debug_traces_and_startup_logcat");
        }
        return LocketStrings.t("locket.normal_errors_warnings_and_key_events");
    }

    private void addDisplayLanguageRow(Activity host, LinearLayout card) {
        String current = LocketSettings.DISPLAY_LANGUAGE.get();
        ui.addModeChoiceRow(
                card,
                "ic_settings",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                LocketStrings.t("locket.display_language"),
                LocketStrings.t("locket.applies_to_every_locket_extra_screen_right_away"),
                null,
                LocketStrings.languageLabel(current),
                () -> showDisplayLanguagePicker(host));
    }

    private void showDisplayLanguagePicker(Activity host) {
        String current = LocketSettings.DISPLAY_LANGUAGE.get();
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.choose_display_language"))
                .subtitle(LocketStrings.t("locket.applies_to_every_locket_extra_screen_right_away"))
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(current)
                .defaultValue("auto")
                .addPreset(LocketStrings.t("locket.auto"), "auto")
                .addPreset(LocketStrings.t("locket.tieng_viet"), "vi")
                .addPreset(LocketStrings.t("locket.english"), "en")
                .onSave(val -> applyDisplayLanguage(host, val))
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, null));
    }

    private void applyDisplayLanguage(Activity host, String value) {
        int scrollY = contentScrollView != null ? contentScrollView.getScrollY() : 0;
        LocketSettings.DISPLAY_LANGUAGE.set(host, value);
        LocketPreferences.flush(host);
        LocketStrings.setLanguage(LocketSettings.resolveEffectiveLanguage());
        buildUi(host);
        LocketLocale.applyHostLanguage(host, value);
        if (contentScrollView != null) {
            contentScrollView.post(() -> {
                if (contentScrollView != null) {
                    contentScrollView.scrollTo(0, scrollY);
                }
            });
        }
    }

    private void showLogLevelPicker(Activity host) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.log_level"))
                .subtitle(LocketStrings.t("locket.controls_verbosity_and_local_log_retention_cap_takes_effect"))
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(LocketSettings.getLogLevel())
                .defaultValue(LocketLogger.LEVEL_NORMAL)
                .addPreset(LocketStrings.t("locket.minimal_errors_crashes"), LocketLogger.LEVEL_MINIMAL)
                .addPreset(LocketStrings.t("locket.normal_default"), LocketLogger.LEVEL_NORMAL)
                .addPreset(LocketStrings.t("locket.detailed_debug_startup_logcat"), LocketLogger.LEVEL_DETAILED)
                .onSave(val -> {
                    LocketSettings.setLogLevel(host, val);
                    LocketPreferences.flush(host);
                    if (logLevelSubtitle != null) {
                        logLevelSubtitle.setText(localizedLogLevelDescription(LocketSettings.getLogLevel()));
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

    private static String localizedAutoDeleteDurationLabel(int hours) {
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

    private static String logAutoDeleteDescription(int hours) {
        if (hours <= 0) {
            return LocketStrings.t("locket.off_saved_logs_are_kept_until_cleared_manually");
        }
        return LocketStrings.t("locket.s_auto_deletes_older_extension_and_exported_logs",
                localizedAutoDeleteDurationLabel(hours));
    }

    private void showLogAutoDeletePicker(Activity host) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.log_auto_delete"))
                .subtitle(LocketStrings.t("locket.removes_saved_extension_and_exported_logs_older_than_this_in"))
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(Integer.toString(LocketSettings.getLogAutoDeleteHours()))
                .defaultValue(Integer.toString(LocketSettings.DEFAULT_LOG_AUTO_DELETE_HOURS))
                .addPreset(LocketStrings.t("locket.off_2"), "0")
                .addPreset(LocketStrings.t("locket.24_hours"), "24")
                .addPreset(LocketStrings.t("locket.3_days"), "72")
                .addPreset(LocketStrings.t("locket.7_days_default"), "168")
                .addPreset(LocketStrings.t("locket.30_days"), "720")
                .onSave(val -> {
                    int hours = Integer.parseInt(val);
                    LocketSettings.setLogAutoDeleteHours(host, hours);
                    LocketPreferences.flush(host);
                    if (logAutoDeleteSubtitle != null) {
                        logAutoDeleteSubtitle.setText(localizedLogAutoDeleteDescription(LocketSettings.getLogAutoDeleteHours()));
                    }
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, null));
    }

    private static String cacheAutoDeleteDescription(int hours) {
        if (hours <= 0) {
            return LocketStrings.t("locket.off_temporary_extension_files_are_kept_until_cleared_manuall");
        }
        return LocketStrings.t("locket.s_prunes_extension_temp_files_preserving_files_1h_old",
                localizedAutoDeleteDurationLabel(hours));
    }

    private void showCacheAutoDeletePicker(Activity host) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.cache_auto_delete"))
                .subtitle(LocketStrings.t("locket.prunes_temporary_extension_media_files_older_than_this_inter"))
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(Integer.toString(LocketSettings.getCacheAutoDeleteHours()))
                .defaultValue(Integer.toString(LocketSettings.DEFAULT_CACHE_AUTO_DELETE_HOURS))
                .addPreset(LocketStrings.t("locket.off_2"), "0")
                .addPreset(LocketStrings.t("locket.24_hours"), "24")
                .addPreset(LocketStrings.t("locket.3_days"), "72")
                .addPreset(LocketStrings.t("locket.7_days_default"), "168")
                .addPreset(LocketStrings.t("locket.30_days"), "720")
                .onSave(val -> {
                    int hours = Integer.parseInt(val);
                    LocketSettings.setCacheAutoDeleteHours(host, hours);
                    LocketPreferences.flush(host);
                    if (cacheAutoDeleteSubtitle != null) {
                        cacheAutoDeleteSubtitle.setText(
                                localizedCacheAutoDeleteDescription(LocketSettings.getCacheAutoDeleteHours()));
                    }
                })
                .build();
        showTrackedChildDialog(new LocketOptionPickerDialog(host, theme, spec, null));
    }

    private static String draftAutoDeleteDescription(int hours) {
        if (hours <= 0) {
            return LocketStrings.t("locket.off_saved_drafts_are_never_auto_deleted");
        }
        return LocketStrings.t("locket.s_deletes_saved_drafts_older_than_this_interval",
                localizedAutoDeleteDurationLabel(hours));
    }

    private void showDraftAutoDeletePicker(Activity host) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.drafts_auto_delete"))
                .subtitle(LocketStrings.t("locket.deletes_saved_drafts_older_than_this_interval_off_by_default"))
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(Integer.toString(LocketSettings.getDraftAutoDeleteHours()))
                .defaultValue(Integer.toString(LocketSettings.DEFAULT_DRAFT_AUTO_DELETE_HOURS))
                .addPreset(LocketStrings.t("locket.off_default"), "0")
                .addPreset(LocketStrings.t("locket.7_days"), "168")
                .addPreset(LocketStrings.t("locket.14_days"), "336")
                .addPreset(LocketStrings.t("locket.30_days"), "720")
                .onSave(val -> {
                    int hours = Integer.parseInt(val);
                    LocketSettings.setDraftAutoDeleteHours(host, hours);
                    LocketPreferences.flush(host);
                    if (draftAutoDeleteSubtitle != null) {
                        draftAutoDeleteSubtitle.setText(
                                localizedDraftAutoDeleteDescription(LocketSettings.getDraftAutoDeleteHours()));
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
                String summary = LocketStrings.t("locket.logs_s_temp_cache_s",
                        LocketStorageCleaner.formatBytes(stats.logBytes),
                        LocketStorageCleaner.formatBytes(stats.extensionCacheBytes));
                if (includeAppCache) {
                    summary += LocketStrings.t("locket.app_cache_s",
                            LocketStorageCleaner.formatBytes(stats.appCacheBytes));
                }
                targetSub.setText(summary);
            });
        });
    }

    private void confirmCleanStorageNow(Activity host) {
        boolean includeAppCache = LocketSettings.isAutoCleanAppCacheEnabled();
        String message = LocketStrings.t(includeAppCache
                ? "locket.clear_saved_extension_logs_temporary_cache_files_and_locket"
                : "locket.clear_saved_extension_logs_and_temporary_extension_cache_fil");
        Dialog dialog = LocketUiKit.showConfirmDialog(
                host,
                LocketStrings.t("locket.clean_logs_cache_now"),
                message,
                LocketStrings.t("locket.clean_now"),
                LocketStrings.t("locket.cancel"),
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
                        String freed = LocketStorageCleaner.formatBytes(result.totalFreedBytes());
                        String toastText = count > 0
                                ? LocketStrings.t(
                                        count == 1 ? LocketStrings.t("locket.cleaned_d_file_s_freed") : LocketStrings.t("locket.cleaned_d_files_s_freed"),
                                        count, freed)
                                : LocketStrings.t("locket.nothing_to_clean");
                        Toast.makeText(live, toastText, Toast.LENGTH_SHORT).show();
                        refreshStorageUsageSubtitle();
                    });
                }));
        trackChildDialog(dialog);
    }

    private void confirmReset(Activity host) {
        Dialog dialog = LocketUiKit.showConfirmDialog(
                host,
                LocketStrings.t("locket.reset_settings_2"),
                LocketStrings.t("locket.this_clears_all_saved_locket_extra_settings_back_to_defaults"),
                LocketStrings.t("locket.reset"),
                LocketStrings.t("locket.cancel"),
                true,
                () -> {
                    LocketPreferences.resetToDefaults(host);
                    LocketLogger.setLevel(LocketLogger.LEVEL_NORMAL);
                    LocketPreferences.flush(host);
                    LocketAccountPrivacy.invalidate(host);
                    showRestartBanner();
                    Toast.makeText(host, LocketStrings.t("locket.settings_reset_to_defaults"), Toast.LENGTH_SHORT)
                            .show();
                    dismiss();
                });
        trackChildDialog(dialog);
    }

    private void confirmRestart(Activity host) {
        Dialog dialog = LocketUiKit.showConfirmDialog(host, LocketStrings.t("locket.restart_locket"),
                LocketStrings.t("locket.locket_will_close_and_reopen_so_your_pending_changes_take_ef"), LocketStrings.t("locket.restart_2"), LocketStrings.t("locket.cancel"),
                true, this::restartLocket);
        trackChildDialog(dialog);
    }

    // ------------------------------------------------------------------
    // Search & filter engine
    // ------------------------------------------------------------------

    private void addFeatureToggle(Activity host, LinearLayout card, FeatureBoolSetting setting, String iconName,
            boolean goldAccent, String title, ToggleMode mode, FilterCategory category,
            String extraKeywords, BoolCallback afterChange) {
        if (!setting.isApplied()) {
            return;
        }
        View row = ui.addToggleRow(
                card,
                iconName,
                goldAccent ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE_88,
                goldAccent ? LocketTheme.COLOR_GOLD_TINT : LocketTheme.COLOR_WHITE_08,
                title,
                setting.localizedDescription(),
                mode,
                setting.get(),
                checked -> {
                    setting.set(host, checked);
                    if (afterChange != null) {
                        afterChange.onChanged(checked);
                    }
                },
                mode == ToggleMode.RESTART ? this::showRestartBanner : null);
        pauseAffectedRows.add(row);
        String description = setting.localizedDescription();
        registerSearchEntry(
                row,
                null,
                category.label + " " + category.localizedLabel() + " " + title + " " + description + " "
                        + setting.description() + " "
                        + (extraKeywords != null ? extraKeywords : ""),
                "",
                category,
                () -> isBoolModified(setting));
    }

    private void registerSection(LinearLayout parent, String headerTitle, LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        TextView header = ui.addSection(parent, headerTitle, card);
        LocketUiKit.setHeadingRole(header);
        searchSections.add(new SearchSection(header, card));
    }

    private void registerSearchEntry(View rowView, OptionGroupViews optionGroup, String primaryText,
            String subOptionsText, FilterCategory category, RowGate modifiedCheck) {
        if (rowView == null) {
            return;
        }
        String renderedText = collectRenderedText(rowView);
        String primaryWithRendered = primaryText + " " + renderedText;
        String subWithRendered = subOptionsText + (renderedText.isEmpty() ? "" : " " + renderedText);
        searchEntries.add(new SearchEntry(rowView, optionGroup, normalizeForSearch(primaryWithRendered),
                normalizeForSearch(subWithRendered), category, modifiedCheck));
    }

    private static String collectRenderedText(View root) {
        StringBuilder sb = new StringBuilder();
        int[] budget = {48};
        appendRenderedText(root, sb, budget);
        return sb.toString();
    }

    private static void appendRenderedText(View view, StringBuilder out, int[] budget) {
        if (view == null || budget[0] <= 0) {
            return;
        }
        budget[0]--;
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            if (text != null && text.length() > 0) {
                if (out.length() > 0) {
                    out.append(' ');
                }
                out.append(text);
            }
            CharSequence desc = view.getContentDescription();
            if (desc != null && desc.length() > 0) {
                out.append(' ').append(desc);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            int count = Math.min(group.getChildCount(), 24);
            for (int i = 0; i < count; i++) {
                appendRenderedText(group.getChildAt(i), out, budget);
            }
        }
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
                    boolean expandForSub =
                            !entry.subOptionsText.isEmpty() && matchesAnyToken(entry.subOptionsText, tokens);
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
                searchCountPill.setText(visibleCount == 1
                        ? LocketStrings.t("locket.1_match")
                        : LocketStrings.t("locket.d_matches", visibleCount));
                searchCountPill.setVisibility(View.VISIBLE);
            } else {
                searchCountPill.setVisibility(View.GONE);
            }
        }
        if (emptySearchBtn != null) {
            emptySearchBtn.setText(queryActive
                    ? LocketStrings.t("locket.clear_search")
                    : LocketStrings.t("locket.show_all"));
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
                            ? LocketStrings.t("locket.no_bookmarked_moments_yet_tap_bookmark_in_history")
                            : (bmCount == 1
                                    ? LocketStrings.t("locket.d_saved_moment_cached_offline", bmCount)
                                    : LocketStrings.t("locket.d_saved_moments_cached_offline", bmCount));
                    if (bookmarksToolSubtitle != null) {
                        bookmarksToolSubtitle.setText(bmSub);
                    }
                    if (bookmarksOptionChip != null) {
                        bookmarksOptionChip.setText(bmCount > 0 ? LocketStrings.t("locket.d_saved", bmCount) : LocketStrings.t("locket.open"));
                    }
                }
                if (needVip && vipToolSubtitle != null) {
                    vipToolSubtitle.setText(LocketStrings.t(
                            "locket.s_d_s_d_archived_s",
                            LocketSettings.VIP_AUTO_SAVE.get()
                                    ? LocketStrings.t("locket.on")
                                    : LocketStrings.t("locket.off"),
                            vipCount,
                            vipCount == 1
                                    ? LocketStrings.t("locket.vip")
                                    : LocketStrings.t("locket.vips"),
                            vipSaved,
                            buildVipFolderPreviewNow()));
                }
                if (needDrafts) {
                    String draftSub = localizedSavedDraftsDescription(draftCount, LocketDraftStore.MAX_DRAFTS);
                    if (savedDraftsToolSubtitle != null) {
                        savedDraftsToolSubtitle.setText(draftSub);
                    }
                    if (savedDraftsOptionChip != null) {
                        savedDraftsOptionChip.setText(draftCount > 0 ? LocketStrings.t("locket.d_saved", draftCount) : LocketStrings.t("locket.open"));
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
        syncLiveSubtitlesImmediate(true);
    }

    private void syncLiveSubtitlesImmediate(boolean refreshVipAsync) {
        syncHistoryFilterUi();
        syncSpoofSubtitles();
        syncVipFolderUi(refreshVipAsync);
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
        String summary = LocketHistoryFilterDialog.getActiveFilterSummaryLocalized();
        if (historyFilterToolSubtitle != null) {
            historyFilterToolSubtitle.setText(summary);
        }
        if (historyFilterOptionChip != null) {
            historyFilterOptionChip.setText(summary);
        }
    }

    private void syncVipFolderUi() {
        syncVipFolderUi(true);
    }

    private void syncVipFolderUi(boolean refreshVipAsync) {
        String preview = buildVipFolderPreviewNow();
        if (vipAutoSaveSwitch != null) {
            vipAutoSaveSwitch.setChecked(LocketSettings.VIP_AUTO_SAVE.get(), false);
        }
        if (vipPerPersonSwitch != null) {
            vipPerPersonSwitch.setChecked(LocketSettings.VIP_PER_PERSON_SUBFOLDER.get(), false);
        }
        if (vipPerPersonSubtitle != null) {
            vipPerPersonSubtitle.setText(LocketStrings.t("locket.save_into_s", preview));
        }
        if (vipFolderOptionChip != null) {
            vipFolderOptionChip.setText(LocketStrings.t(LocketSettings.VIP_SAVE_BASE_DIR.localizedDescription()));
        }
        if (vipOptionGroup != null) {
            vipOptionGroup.refreshSummary(LocketStrings.t("locket.folder_s", preview));
        }
        if (refreshVipAsync && vipToolSubtitle != null) {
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
            streakSpoofOptionChip.setText(LocketStrings.t(LocketSettings.STREAK_SPOOF_DAYS.localizedDescription()));
        }
        if (streakSpoofSwitch != null) {
            streakSpoofSwitch.setChecked(LocketSettings.STREAK_SPOOF_ENABLED.get(), false);
        }
        if (timeSpoofToolSubtitle != null) {
            timeSpoofToolSubtitle.setText(buildTimeSpoofSubtitle());
        }
        if (timeSpoofOptionChip != null) {
            timeSpoofOptionChip.setText(LocketStrings.t(LocketSettings.TIME_SPOOF_MILLIS.localizedDescription()));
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
            headerStatusPill.setText(paused
                    ? LocketStrings.t("locket.paused")
                    : LocketStrings.t("locket.live"));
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
        appendSummaryItem(sb, LocketSettings.DRAWER_SHOW_GRID.get(), LocketStrings.t("locket.grid"));
        appendSummaryItem(sb, LocketSettings.DRAWER_SHOW_TIMER.get(), LocketStrings.t("locket.timer"));
        appendSummaryItem(sb, LocketSettings.DRAWER_SHOW_MIC.get(), LocketStrings.t("locket.mic"));
        appendSummaryItem(sb, LocketSettings.DRAWER_SHOW_DRAFTS.get(), LocketStrings.t("locket.drafts"));
        return sb.length() > 0 ? sb.toString() : LocketStrings.t("locket.all_tools_hidden");
    }

    private String buildAlwaysOnFlashSummary() {
        StringBuilder sb = new StringBuilder(48);
        sb.append(LocketStrings.t("locket.hold_d_ms", LocketSettings.TORCH_HOLD_DELAY_MS.get()));
        if (LocketSettings.TORCH_AUTO_OFF_AFTER_CAPTURE.get()) {
            sb.append(LocketStrings.t("locket.auto_off_2"));
        }
        sb.append(
                LocketSettings.TORCH_FRONT_BRIGHTNESS_BOOST.get()
                        ? LocketStrings.t("locket.front_boost_on_2")
                        : LocketStrings.t("locket.front_boost_off_2"));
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
            sb.append(LocketStrings.t("locket.bookmark"));
        }
        if (LocketSettings.PILL_SHOW_SEARCH.isApplied() && LocketSettings.PILL_SHOW_SEARCH.get()) {
            if (sb.length() > 0) {
                sb.append(" \u00B7 ");
            }
            sb.append(LocketStrings.t("locket.search"));
        }
        if (LocketSettings.PILL_SHOW_VIP.isApplied() && LocketSettings.PILL_SHOW_VIP.get()) {
            if (sb.length() > 0) {
                sb.append(" \u00B7 ");
            }
            sb.append(LocketStrings.t("locket.vip"));
        }
        return sb.length() > 0 ? sb.toString() : LocketStrings.t("locket.all_buttons_hidden");
    }

    private String buildVipFolderPreviewNow() {
        return formatVipFolderPreview(LocketSettings.VIP_SAVE_BASE_DIR.get(),
                LocketSettings.VIP_PER_PERSON_SUBFOLDER.get());
    }

    private String buildVipPreviewSummary() {
        return (LocketSettings.VIP_AUTO_SAVE.get() ? LocketStrings.t("locket.on") : LocketStrings.t("locket.off")) + " \u00B7 " + buildVipFolderPreviewNow();
    }

    private String buildCustomCaptionsSubtitle() {
        int userCount = LocketCaptionPresets.parseCustomCards(LocketSettings.CUSTOM_CAPTIONS_SPEC.get()).size();
        int patchCount = LocketCaptionPresets.parseCustomCards(LocketCaptionPresets.getPatchCustomPresets()).size();
        if (userCount <= 0 && patchCount <= 0) {
            return LocketStrings.t("locket.0_d_cards_design_emoji_gradient_captions",
                    LocketCaptionPresets.MAX_CUSTOM_CARDS);
        }
        StringBuilder sb = new StringBuilder();
        sb.append(userCount == 1
                ? LocketStrings.t("locket.d_d_studio_card", userCount, LocketCaptionPresets.MAX_CUSTOM_CARDS)
                : LocketStrings.t("locket.d_d_studio_cards", userCount, LocketCaptionPresets.MAX_CUSTOM_CARDS));
        if (patchCount > 0) {
            sb.append(LocketStrings.t("locket.d_patch", patchCount));
        }
        return sb.toString();
    }

    private String buildCustomCaptionsChipLabel() {
        int count = LocketCaptionPresets.parseCustomCards(LocketSettings.CUSTOM_CAPTIONS_SPEC.get()).size();
        return count > 0 ? LocketStrings.t("locket.d_cards", count) : LocketStrings.t("locket.open");
    }

    private String buildLocationSpoofChip() {
        return LocketSettings.hasSpoofCoordinates()
                ? String.format(Locale.US, "%.4f, %.4f",
                        LocketSettings.getSpoofLatitude(), LocketSettings.getSpoofLongitude())
                : LocketStrings.t("locket.real_location");
    }

    private String buildLocationSpoofSubtitle() {
        return LocketStrings.t("locket.s_s",
                LocketSettings.LOCATION_SPOOF_ENABLED.get()
                        ? LocketStrings.t("locket.on")
                        : LocketStrings.t("locket.off"),
                buildLocationSpoofChip());
    }

    private String buildStreakSpoofSubtitle() {
        return LocketStrings.t("locket.s_s",
                LocketSettings.STREAK_SPOOF_ENABLED.get()
                        ? LocketStrings.t("locket.on")
                        : LocketStrings.t("locket.off"),
                LocketSettings.STREAK_SPOOF_DAYS.localizedDescription());
    }

    private String buildTimeSpoofSubtitle() {
        return LocketStrings.t("locket.s_s",
                LocketSettings.TIME_SPOOF_ENABLED.get()
                        ? LocketStrings.t("locket.on")
                        : LocketStrings.t("locket.off"),
                LocketSettings.TIME_SPOOF_MILLIS.localizedDescription());
    }

    private String buildCustomFontImportSubtitle(Context ctx) {
        return LocketFonts.hasCustomImportedFont(ctx)
                ? LocketStrings.t("locket.custom_font_file_imported_tap_to_replace")
                : LocketStrings.t("locket.select_a_ttf_or_otf_file_from_device_storage");
    }

    private String currentFontLabel(Context ctx) {
        String family = LocketFonts.normalizeFontFamily(LocketSettings.CUSTOM_FONT.get());
        if (LocketFonts.FAMILY_CUSTOM_FILE.equals(family)) {
            return LocketFonts.hasCustomImportedFont(ctx)
                    ? localizedFontDisplayName(LocketFonts.FAMILY_CUSTOM_FILE)
                    : localizedFontDisplayName(LocketFonts.FAMILY_DEFAULT);
        }
        return localizedFontDisplayName(family);
    }

    private String buildRcExplorerSubtitle() {
        Map<String, String> snapshot = LocketSettings.getLastSnapshot();
        return snapshot == null
                ? LocketStrings.t("locket.no_snapshot_captured_yet")
                : LocketStrings.t("locket.d_feature_config_keys_captured", snapshot.size());
    }

    private String buildConfigOverridesSubtitle() {
        int count = LocketSettings.getConfigOverrides().size();
        if (count <= 0) {
            return LocketStrings.t("locket.no_overrides_stock_values");
        }
        return count == 1
                ? LocketStrings.t("locket.1_override_active")
                : LocketStrings.t("locket.d_overrides_active", count);
    }

    private String buildRecordVideoSummary() {
        return LocketStrings.t("locket.d_kbps_d_s_max",
                LocketSettings.VIDEO_BITRATE.get(), LocketSettings.MAX_VIDEO_LENGTH_SECONDS.get());
    }

    private String formatVideoSizeChip() {
        int size = LocketSettings.VIDEO_SIZE.get();
        return size <= 0 ? LocketStrings.t("locket.auto_6_mib") : (size + "\u00D7" + size);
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
        return list.isEmpty() ? LocketStrings.t("locket.not_set") : String.join(" ", list);
    }

    private String formatWidgetNightHours() {
        return LocketSettings.WIDGET_NIGHT_START_HOUR.get() + ":00 \u2013 " + LocketSettings.WIDGET_NIGHT_END_HOUR.get()
                + ":00";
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

    private static String localizedGoldColorLabel(String hex) {
        if (hex != null) {
            String upper = hex.toUpperCase(Locale.US);
            for (int i = 0; i < LocketSettings.GOLD_COLOR_OPTIONS.length; i++) {
                if (LocketSettings.GOLD_COLOR_OPTIONS[i][0].equals(upper)) {
                    return LocketStrings.t(LocketSettings.GOLD_COLOR_NAME_IDS[i]);
                }
            }
        }
        return LocketStrings.t("locket.locket_yellow");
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
            Toast.makeText(host, LocketStrings.t("locket.couldn_t_save_settings_try_again"), Toast.LENGTH_SHORT).show();
            return;
        }
        Intent launch = host.getPackageManager().getLaunchIntentForPackage(host.getPackageName());
        if (launch == null) {
            Toast.makeText(host, LocketStrings.t("locket.couldn_t_restart_locket"), Toast.LENGTH_SHORT).show();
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
            copyTextWithToast(host, fallbackLabel, url,
                    LocketStrings.t("locket.no_browser_found_copied_s", fallbackLabel));
        }
    }

    private void copyTextWithToast(Activity host, String clipLabel, String text, String toastMessage) {
        try {
            ClipboardManager clipboard = (ClipboardManager) host.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText(clipLabel, text));
                if (toastMessage != null && !toastMessage.isEmpty() && LocketUiKit.shouldShowClipboardToast()) {
                    Toast.makeText(host, toastMessage, Toast.LENGTH_SHORT).show();
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    private String appVersion(Activity host) {
        try {
            String version = host.getPackageManager().getPackageInfo(host.getPackageName(), 0).versionName;
            return version == null || version.isEmpty() ? LocketStrings.t("locket.unknown") : version;
        } catch (PackageManager.NameNotFoundException ignored) {
            return LocketStrings.t("locket.unknown");
        }
    }

    private String bundleVersion() {
        return BuildConfig.BUNDLE_VERSION.isEmpty() ? LocketStrings.t("locket.unknown") : BuildConfig.BUNDLE_VERSION;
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
