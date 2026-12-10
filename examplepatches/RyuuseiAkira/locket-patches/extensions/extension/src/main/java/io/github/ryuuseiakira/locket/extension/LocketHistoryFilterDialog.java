// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketHistoryFilterDialog.java
// Java / Android API 26+ / Locket-styled bottom sheet for History search & live filter sync

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Native bottom sheet for {@link LocketPatchFeature#HISTORY_SEARCH_FILTER}. Lets users filter both
 * vertical History and the 3-column History Grid live by caption/overlay keyword, media type
 * (All / Photos / Videos), date range (Any / Today / 7 days / 30 days), and Bookmarked-only status.
 */
@SuppressWarnings("unused")
public final class LocketHistoryFilterDialog extends LocketBaseSheetDialog {

    public static final String MEDIA_ALL = "all";
    public static final String MEDIA_PHOTO = "photo";
    public static final String MEDIA_VIDEO = "video";

    public static final String RANGE_ANY = "any";
    public static final String RANGE_TODAY = "today";
    public static final String RANGE_7D = "7d";
    public static final String RANGE_30D = "30d";

    private static volatile String activeQuery = "";
    private static volatile String activeMedia = MEDIA_ALL;
    private static volatile String activeDateRange = RANGE_ANY;
    private static volatile boolean activeBookmarkedOnly;

    private final Runnable onChanged;

    private EditText queryInput;
    private String draftMedia;
    private String draftRange;
    private boolean draftBookmarkedOnly;

    private TextView[] mediaChips;
    private TextView[] rangeChips;
    private LocketToggleView bookmarkedToggle;

    public static void show(Activity hostActivity) {
        show(hostActivity, null);
    }

    public static void show(Activity hostActivity, Runnable onChanged) {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        new LocketHistoryFilterDialog(hostActivity, new LocketTheme(hostActivity), onChanged).show();
    }

    public static boolean isFilterActive() {
        return !activeQuery.isEmpty()
                || !MEDIA_ALL.equals(activeMedia)
                || !RANGE_ANY.equals(activeDateRange)
                || activeBookmarkedOnly;
    }

    public static boolean isBookmarksModeActive() {
        return activeBookmarkedOnly;
    }

    public static boolean isSearchModeActive() {
        return !activeQuery.isEmpty()
                || !MEDIA_ALL.equals(activeMedia)
                || !RANGE_ANY.equals(activeDateRange);
    }

    public static void setBookmarksFeedMode(Context context, boolean enabled) {
        activeBookmarkedOnly = enabled;
        emitCurrentFilterState(context);
    }

    public static void toggleBookmarksFeedMode(Context context) {
        setBookmarksFeedMode(context, !activeBookmarkedOnly);
    }

    public static void clearBookmarksMode(Context context) {
        setBookmarksFeedMode(context, false);
    }

    public static void clearSearchMode(Context context) {
        activeQuery = "";
        activeMedia = MEDIA_ALL;
        activeDateRange = RANGE_ANY;
        emitCurrentFilterState(context);
    }

    /** Updates the full History filter state and emits {@code historyFilter} (+ bookmarks if active). */
    public static void applyFilter(
            Context context,
            String query,
            String media,
            String dateRange,
            boolean bookmarkedOnly
    ) {
        activeQuery = query != null ? query.trim() : "";
        activeMedia = normalizeMedia(media);
        activeDateRange = normalizeRange(dateRange);
        activeBookmarkedOnly = bookmarkedOnly;
        emitCurrentFilterState(context);
    }

    private static void emitCurrentFilterState(Context context) {
        long nowSec = System.currentTimeMillis() / 1000L;
        String json = buildFilterJson(activeQuery, activeMedia, activeDateRange, activeBookmarkedOnly, nowSec);
        LocketJsChannel.emitJson("historyFilter", json);
        if (activeBookmarkedOnly) {
            LocketBookmarksStore.pushLiveUidMap(context);
            LocketBookmarksStore.pushLiveSnapshots(context);
        }
        LocketGridDrawable.refreshAll();
    }

    public static String getActiveFilterSummary() {
        if (!isFilterActive()) {
            return "All moments";
        }
        StringBuilder sb = new StringBuilder();
        if (!activeQuery.isEmpty()) {
            sb.append('"').append(activeQuery).append('"');
        }
        if (MEDIA_PHOTO.equals(activeMedia)) {
            appendPart(sb, "Photos");
        } else if (MEDIA_VIDEO.equals(activeMedia)) {
            appendPart(sb, "Videos");
        }
        if (RANGE_TODAY.equals(activeDateRange)) {
            appendPart(sb, "Today");
        } else if (RANGE_7D.equals(activeDateRange)) {
            appendPart(sb, "7 days");
        } else if (RANGE_30D.equals(activeDateRange)) {
            appendPart(sb, "30 days");
        }
        if (activeBookmarkedOnly) {
            appendPart(sb, "Bookmarked");
        }
        return sb.length() == 0 ? "All moments" : sb.toString();
    }

    /** Pure-JVM testable JSON builder for {@code LocketJsChannel.emitJson("historyFilter", json)}. */
    public static String buildFilterJson(
            String query,
            String media,
            String dateRange,
            boolean bookmarkedOnly,
            long nowSeconds
    ) {
        String cleanQuery = query == null ? "" : query.trim();
        String cleanMedia = normalizeMedia(media);
        long fromSec = resolveFromSeconds(dateRange, nowSeconds);

        StringBuilder sb = new StringBuilder(128);
        sb.append("{\"q\":");
        LocketBookmarksStore.appendJsonString(sb, cleanQuery);
        sb.append(",\"media\":");
        LocketBookmarksStore.appendJsonString(sb, cleanMedia);
        sb.append(",\"from\":").append(fromSec);
        sb.append(",\"fromSec\":").append(fromSec);
        sb.append(",\"bookmark\":").append(bookmarkedOnly ? "true" : "false");
        sb.append(",\"bookmarked\":").append(bookmarkedOnly ? "true" : "false");
        sb.append('}');
        return sb.toString();
    }

    public static long resolveFromSeconds(String dateRange, long nowSeconds) {
        long safeNow = Math.max(0L, nowSeconds);
        if (RANGE_TODAY.equals(dateRange)) {
            return Math.max(0L, safeNow - 86_400L);
        }
        if (RANGE_7D.equals(dateRange)) {
            return Math.max(0L, safeNow - 7L * 86_400L);
        }
        if (RANGE_30D.equals(dateRange)) {
            return Math.max(0L, safeNow - 30L * 86_400L);
        }
        return 0L;
    }

    private static String normalizeMedia(String raw) {
        if (MEDIA_PHOTO.equals(raw) || MEDIA_VIDEO.equals(raw)) {
            return raw;
        }
        return MEDIA_ALL;
    }

    private static String normalizeRange(String raw) {
        if (RANGE_TODAY.equals(raw) || RANGE_7D.equals(raw) || RANGE_30D.equals(raw)) {
            return raw;
        }
        return RANGE_ANY;
    }

    private static void appendPart(StringBuilder sb, String part) {
        if (sb.length() > 0) {
            sb.append(" · ");
        }
        sb.append(part);
    }

    public LocketHistoryFilterDialog(Activity hostActivity, LocketTheme theme) {
        this(hostActivity, theme, null);
    }

    public LocketHistoryFilterDialog(Activity hostActivity, LocketTheme theme, Runnable onChanged) {
        super(hostActivity, theme);
        this.onChanged = onChanged;
        this.draftMedia = activeMedia;
        this.draftRange = activeDateRange;
        this.draftBookmarkedOnly = activeBookmarkedOnly;
        buildUi();
    }

    @Override
    protected float getEntranceOffsetPx() {
        return theme.dp(56);
    }

    @Override
    protected long getEntranceDurationMs() {
        return 200L;
    }

    private void buildUi() {
        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());
        this.backdropView = backdrop;

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sheetLp.gravity = Gravity.BOTTOM;
        sheetLp.topMargin = theme.dp(64);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

        sheet.addView(ui.buildGrabber());
        sheet.addView(buildHeader());

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(20));

        // 1. Keyword Search Input Card
        LinearLayout searchCard = ui.buildCard();
        searchCard.setPadding(theme.dp(14), theme.dp(10), theme.dp(14), theme.dp(10));
        queryInput = new EditText(hostActivity);
        queryInput.setText(activeQuery);
        queryInput.setSelection(queryInput.getText().length());
        queryInput.setHint("Search captions & overlay text...");
        queryInput.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        queryInput.setTextColor(LocketTheme.COLOR_WHITE);
        queryInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        queryInput.setTypeface(theme.fontMedium);
        queryInput.setSingleLine(true);
        queryInput.setInputType(InputType.TYPE_CLASS_TEXT);
        queryInput.setBackground(null);
        queryInput.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        searchCard.addView(queryInput);
        content.addView(searchCard);

        // 2. Media Type Chips
        content.addView(buildLabel("MEDIA TYPE"));
        String[] mediaLabels = {"All", "Photos", "Videos"};
        final String[] mediaValues = {MEDIA_ALL, MEDIA_PHOTO, MEDIA_VIDEO};
        LinearLayout mediaRow = buildChipRow();
        mediaChips = new TextView[mediaLabels.length];
        for (int i = 0; i < mediaLabels.length; i++) {
            final int idx = i;
            TextView chip = buildChip(mediaLabels[i], mediaValues[i].equals(draftMedia));
            chip.setOnClickListener(v -> {
                draftMedia = mediaValues[idx];
                refreshChips(mediaChips, mediaValues, draftMedia);
            });
            mediaChips[i] = chip;
            mediaRow.addView(chip);
        }
        content.addView(mediaRow);

        // 3. Date Range Chips
        content.addView(buildLabel("DATE RANGE"));
        String[] rangeLabels = {"Any", "Today", "7 days", "30 days"};
        final String[] rangeValues = {RANGE_ANY, RANGE_TODAY, RANGE_7D, RANGE_30D};
        LinearLayout rangeRow = buildChipRow();
        rangeChips = new TextView[rangeLabels.length];
        for (int i = 0; i < rangeLabels.length; i++) {
            final int idx = i;
            TextView chip = buildChip(rangeLabels[i], rangeValues[i].equals(draftRange));
            chip.setOnClickListener(v -> {
                draftRange = rangeValues[idx];
                refreshChips(rangeChips, rangeValues, draftRange);
            });
            rangeChips[i] = chip;
            rangeRow.addView(chip);
        }
        content.addView(rangeRow);

        // 4. Bookmarked-only toggle & Vault shortcut (when Bookmarks Vault is active)
        boolean bookmarksActive = LocketPatchesSettings.isApplied(LocketPatchFeature.BOOKMARKS_VAULT)
                && LocketPatchesSettings.isActive(LocketPatchFeature.BOOKMARKS_VAULT);
        if (bookmarksActive) {
            LinearLayout bmCard = ui.buildCard();
            LinearLayout.LayoutParams bmLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bmLp.topMargin = theme.dp(14);
            bmCard.setLayoutParams(bmLp);

            LinearLayout toggleRow = new LinearLayout(hostActivity);
            toggleRow.setOrientation(LinearLayout.HORIZONTAL);
            toggleRow.setGravity(Gravity.CENTER_VERTICAL);
            toggleRow.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));

            LinearLayout textCol = new LinearLayout(hostActivity);
            textCol.setOrientation(LinearLayout.VERTICAL);
            textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView tTitle = new TextView(hostActivity);
            tTitle.setText("Bookmarked only");
            tTitle.setTextColor(LocketTheme.COLOR_WHITE);
            tTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            tTitle.setTypeface(theme.fontSemibold);
            textCol.addView(tTitle);

            int count = LocketBookmarksStore.getCount(hostActivity);
            TextView tSub = new TextView(hostActivity);
            tSub.setText(count == 1 ? "1 saved moment in Bookmarks Vault" : count + " saved moments in Bookmarks Vault");
            tSub.setTextColor(LocketTheme.COLOR_WHITE_60);
            tSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            tSub.setTypeface(theme.fontMedium);
            textCol.addView(tSub);

            toggleRow.addView(textCol);

            bookmarkedToggle = new LocketToggleView(hostActivity, draftBookmarkedOnly);
            bookmarkedToggle.setOnToggleListener(checked -> draftBookmarkedOnly = checked);
            toggleRow.addView(bookmarkedToggle);
            toggleRow.setOnClickListener(v -> {
                draftBookmarkedOnly = !draftBookmarkedOnly;
                bookmarkedToggle.setChecked(draftBookmarkedOnly, true);
            });
            bmCard.addView(toggleRow);

            ui.addActionRow(
                    bmCard,
                    "ic_heart",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Open Bookmarks Vault",
                    "Browse, save to gallery, or share your offline bookmarked moments",
                    LocketTheme.COLOR_WHITE,
                    () -> {
                        dismiss();
                        LocketBookmarksDialog.show(hostActivity, onChanged);
                    }
            );
            content.addView(bmCard);
        } else {
            draftBookmarkedOnly = false;
        }

        // 5. Reset & Apply Action Row
        LinearLayout btnRow = new LinearLayout(hostActivity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams btnRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnRowLp.topMargin = theme.dp(16);
        btnRow.setLayoutParams(btnRowLp);

        TextView resetBtn = buildActionButton("Reset", false);
        LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(0, theme.dp(46), 1f);
        resetLp.rightMargin = theme.dp(8);
        resetBtn.setLayoutParams(resetLp);
        resetBtn.setOnClickListener(v -> applyAndEmit("", MEDIA_ALL, RANGE_ANY, false, "Filters cleared"));
        btnRow.addView(resetBtn);

        TextView applyBtn = buildActionButton("Apply", true);
        LinearLayout.LayoutParams applyLp = new LinearLayout.LayoutParams(0, theme.dp(46), 1.4f);
        applyBtn.setLayoutParams(applyLp);
        applyBtn.setOnClickListener(v -> {
            String q = queryInput.getText() != null ? queryInput.getText().toString().trim() : "";
            applyAndEmit(q, draftMedia, draftRange, draftBookmarkedOnly,
                    (q.isEmpty() && MEDIA_ALL.equals(draftMedia) && RANGE_ANY.equals(draftRange) && !draftBookmarkedOnly)
                            ? "Showing all History"
                            : "History filter applied");
        });
        btnRow.addView(applyBtn);

        content.addView(btnRow);

        scroll.addView(content);
        sheet.addView(scroll);
        backdrop.addView(sheet);
        setContentView(backdrop);
    }

    private void applyAndEmit(String query, String media, String range, boolean bookmarkedOnly, String toastMsg) {
        applyFilter(hostActivity, query, media, range, bookmarkedOnly);
        try {
            Toast.makeText(hostActivity, toastMsg, Toast.LENGTH_SHORT).show();
        } catch (RuntimeException ignored) {
        }
        if (onChanged != null) {
            try {
                onChanged.run();
            } catch (RuntimeException ignored) {
            }
        }
        dismiss();
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(8), theme.dp(16), theme.dp(8));

        LinearLayout col = new LinearLayout(hostActivity);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(hostActivity);
        title.setText("Search & Filter History");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(theme.fontBold);
        col.addView(title);

        TextView sub = new TextView(hostActivity);
        sub.setText("Updates vertical History & 3-column Grid live");
        sub.setTextColor(LocketTheme.COLOR_WHITE_60);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        sub.setTypeface(theme.fontMedium);
        col.addView(sub);

        header.addView(col);
        header.addView(ui.buildCloseButton("Close", this::dismiss));
        return header;
    }

    private TextView buildLabel(String text) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setTextColor(LocketTheme.COLOR_WHITE_60);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTypeface(theme.fontBold);
        tv.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = theme.dp(14);
        lp.bottomMargin = theme.dp(6);
        lp.leftMargin = theme.dp(4);
        tv.setLayoutParams(lp);
        return tv;
    }

    private LinearLayout buildChipRow() {
        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return row;
    }

    private TextView buildChip(String label, boolean selected) {
        TextView tv = new TextView(hostActivity);
        tv.setText(label);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTypeface(theme.fontSemibold);
        tv.setPadding(theme.dp(10), theme.dp(9), theme.dp(10), theme.dp(9));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.rightMargin = theme.dp(6);
        tv.setLayoutParams(lp);
        styleChip(tv, selected);
        return tv;
    }

    private void styleChip(TextView tv, boolean selected) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(theme.dp(12));
        if (selected) {
            bg.setColor(LocketTheme.COLOR_GOLD_TINT);
            bg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD);
            tv.setTextColor(LocketTheme.COLOR_GOLD);
        } else {
            bg.setColor(LocketTheme.COLOR_CARD_BG);
            bg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
            tv.setTextColor(LocketTheme.COLOR_WHITE_88);
        }
        tv.setBackground(bg);
    }

    private void refreshChips(TextView[] chips, String[] values, String activeVal) {
        for (int i = 0; i < chips.length; i++) {
            styleChip(chips[i], values[i].equals(activeVal));
        }
    }

    private TextView buildActionButton(String text, boolean primary) {
        TextView btn = new TextView(hostActivity);
        btn.setText(text);
        btn.setGravity(Gravity.CENTER);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        btn.setTypeface(theme.fontBold);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(theme.dp(14));
        if (primary) {
            bg.setColor(LocketTheme.COLOR_GOLD);
            btn.setTextColor(0xFF141414);
        } else {
            bg.setColor(LocketTheme.COLOR_CARD_BG);
            bg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
            btn.setTextColor(LocketTheme.COLOR_WHITE);
        }
        btn.setBackground(bg);
        return btn;
    }
}
