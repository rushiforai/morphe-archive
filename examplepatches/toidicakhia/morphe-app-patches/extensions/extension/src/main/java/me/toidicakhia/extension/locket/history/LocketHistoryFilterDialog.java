/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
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
package me.toidicakhia.extension.locket.history;

import static me.toidicakhia.extension.locket.ui.LocketUiKit.dp;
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
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.ui.LocketBottomSheetChrome;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/**
 * Dark rounded bottom sheet for live History Search & Filters (caption/overlay/friend keyword,
 * media type, date range, Bookmarked-only toggle) backed by {@link LocketHistoryBridge}.
 *
 * <p>Adapted from {@code RyuuseiAkira/locket-patches} (GPL-3.0).
 */
@SuppressWarnings("unused")
public final class LocketHistoryFilterDialog extends Dialog {

    public static final String MEDIA_ALL = "all";
    public static final String MEDIA_PHOTO = "photo";
    public static final String MEDIA_VIDEO = "video";

    public static final String RANGE_ANY = "any";
    public static final String RANGE_TODAY = "today";
    public static final String RANGE_7D = "7d";
    public static final String RANGE_30D = "30d";

    private static final int COLOR_SHEET_BG = 0xFF171717;
    private static final int COLOR_CARD_BG = 0xFF242326;
    private static final int COLOR_STROKE = 0x1AFFFFFF;
    private static final int COLOR_GOLD = 0xFFFFB800;
    private static final int COLOR_GOLD_TINT = 0x26FFB800;
    private static final int COLOR_WHITE = 0xFFFFFFFF;
    private static final int COLOR_WHITE_88 = 0xE0FFFFFF;
    private static final int COLOR_WHITE_60 = 0x99FFFFFF;
    private static final int COLOR_WHITE_50 = 0x80FFFFFF;
    private static final int COLOR_WHITE_08 = 0x14FFFFFF;

    private static volatile String activeQuery = "";
    private static volatile String activeMedia = MEDIA_ALL;
    private static volatile String activeDateRange = RANGE_ANY;
    private static volatile boolean activeBookmarkedOnly;

    private final WeakReference<Activity> hostRef;
    private final Runnable onChanged;
    private final Object historyPager;
    private final float d;

    private FrameLayout backdropView;
    private LinearLayout sheetView;
    private EditText queryInput;
    private String draftMedia;
    private String draftRange;
    private boolean draftBookmarkedOnly;
    private TextView[] mediaChips;
    private TextView[] rangeChips;

    public static Dialog show(Activity hostActivity) {
        return show(hostActivity, null);
    }

    public static Dialog show(Activity hostActivity, Runnable onChanged) {
        return show(hostActivity, onChanged, null);
    }

    static Dialog show(Activity hostActivity, Runnable onChanged, Object historyPager) {
        if (!isAlive(hostActivity)) {
            return null;
        }
        LocketHistoryFilterDialog dialog = new LocketHistoryFilterDialog(hostActivity, onChanged, historyPager);
        try {
            dialog.show();
            LocketUiKit.trackDialogForLifecycle(hostActivity, dialog);
            return dialog.isShowing() ? dialog : null;
        } catch (RuntimeException ignored) {
            return null;
        }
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
        return !activeQuery.isEmpty() || !MEDIA_ALL.equals(activeMedia) || !RANGE_ANY.equals(activeDateRange);
    }

    public static void setBookmarksFeedMode(boolean enabled) {
        activeBookmarkedOnly = enabled;
        syncToBridge();
    }

    public static boolean toggleBookmarksFeedMode() {
        boolean next = !activeBookmarkedOnly;
        setBookmarksFeedMode(next);
        return next;
    }

    public static void clearSearchMode() {
        activeQuery = "";
        activeMedia = MEDIA_ALL;
        activeDateRange = RANGE_ANY;
        syncToBridge();
    }

    public static void clearAllFilters() {
        activeQuery = "";
        activeMedia = MEDIA_ALL;
        activeDateRange = RANGE_ANY;
        activeBookmarkedOnly = false;
        syncToBridge();
    }

    static void clearAllForTest() {
        clearAllFilters();
    }

    public static void applyFilter(String query, String media, String dateRange, boolean bookmarkedOnly) {
        activeQuery = query != null ? query.trim() : "";
        activeMedia = normalizeMedia(media);
        activeDateRange = normalizeRange(dateRange);
        activeBookmarkedOnly = bookmarkedOnly;
        syncToBridge();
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

    public static String getActiveFilterSummaryLocalized() {
        if (!isFilterActive()) {
            return LocketStrings.t("locket.all_moments");
        }
        StringBuilder sb = new StringBuilder();
        if (!activeQuery.isEmpty()) {
            sb.append('"').append(activeQuery).append('"');
        }
        if (MEDIA_PHOTO.equals(activeMedia)) {
            appendPart(sb, LocketStrings.t("locket.photos"));
        } else if (MEDIA_VIDEO.equals(activeMedia)) {
            appendPart(sb, LocketStrings.t("locket.videos"));
        }
        if (RANGE_TODAY.equals(activeDateRange)) {
            appendPart(sb, LocketStrings.t("locket.today"));
        } else if (RANGE_7D.equals(activeDateRange)) {
            appendPart(sb, LocketStrings.t("locket.7_days"));
        } else if (RANGE_30D.equals(activeDateRange)) {
            appendPart(sb, LocketStrings.t("locket.30_days"));
        }
        if (activeBookmarkedOnly) {
            appendPart(sb, LocketStrings.t("locket.bookmarked"));
        }
        return sb.length() == 0 ? LocketStrings.t("locket.all_moments") : sb.toString();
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

    private static void syncToBridge() {
        int bridgeMedia = MEDIA_PHOTO.equals(activeMedia)
                ? LocketHistoryBridge.MEDIA_PHOTOS
                : (MEDIA_VIDEO.equals(activeMedia) ? LocketHistoryBridge.MEDIA_VIDEOS : LocketHistoryBridge.MEDIA_ALL);
        long nowSec = System.currentTimeMillis() / 1000L;
        long fromSec = resolveFromSeconds(activeDateRange, nowSec);
        LocketHistoryBridge.setFilter(
                new LocketHistoryBridge.FilterState(activeQuery, bridgeMedia, fromSec, activeBookmarkedOnly));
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
            sb.append(" \u00B7 ");
        }
        sb.append(part);
    }

    private LocketHistoryFilterDialog(Activity hostActivity, Runnable onChanged, Object historyPager) {
        super(hostActivity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostRef = new WeakReference<>(hostActivity);
        this.onChanged = onChanged;
        this.historyPager = historyPager;
        this.d = density(hostActivity);
        this.draftMedia = activeMedia;
        this.draftRange = activeDateRange;
        this.draftBookmarkedOnly = activeBookmarkedOnly;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        buildUi(hostActivity);
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketBottomSheetChrome.configureWindow(getWindow(), backdropView, sheetView, dp(d, 48), dp(d, 20), true);
    }

    private void buildUi(Activity activity) {
        FrameLayout backdrop = new FrameLayout(activity);
        backdrop.setLayoutParams(
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setBackgroundColor(0x99000000);
        backdrop.setOnClickListener(v -> dismiss());

        LinearLayout sheet = new LinearLayout(activity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(LocketBottomSheetChrome.buildSheetBackground(d, COLOR_SHEET_BG, COLOR_STROKE));
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        sheetLp.topMargin = dp(d, 64);
        sheet.setLayoutParams(sheetLp);
        sheet.setPadding(0, dp(d, 10), 0, dp(d, 20));

        sheet.addView(LocketBottomSheetChrome.buildGrabber(activity, d, 0x4DFFFFFF));
        sheet.addView(buildHeader(activity));

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(d, 16), dp(d, 4), dp(d, 16), dp(d, 18));

        // 1. Keyword Search Input Card
        LinearLayout searchCard = LocketBottomSheetChrome.buildCard(activity, d, COLOR_CARD_BG, COLOR_STROKE);
        searchCard.setPadding(dp(d, 14), dp(d, 10), dp(d, 14), dp(d, 10));
        queryInput = new EditText(activity);
        queryInput.setText(activeQuery);
        queryInput.setSelection(queryInput.getText().length());
        queryInput.setHint(LocketStrings.t("locket.search_captions_overlays_or_friend_name"));
        queryInput.setHintTextColor(COLOR_WHITE_50);
        queryInput.setTextColor(COLOR_WHITE);
        queryInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        queryInput.setTypeface(LocketVipDialog.resolveTypeface(activity, false));
        queryInput.setSingleLine(true);
        queryInput.setInputType(InputType.TYPE_CLASS_TEXT);
        queryInput.setBackground(null);
        searchCard.addView(queryInput);
        content.addView(searchCard);

        // 2. Media Type Chips
        content.addView(buildLabel(activity, LocketStrings.t("locket.media_type")));
        String[] mediaLabels = {LocketStrings.t("locket.all"), LocketStrings.t("locket.photos"), LocketStrings.t("locket.videos")};
        String[] mediaValues = {MEDIA_ALL, MEDIA_PHOTO, MEDIA_VIDEO};
        LinearLayout mediaRow = buildChipRow(activity);
        mediaChips = new TextView[mediaLabels.length];
        for (int i = 0; i < mediaLabels.length; i++) {
            final int idx = i;
            TextView chip =
                    buildChip(activity, mediaLabels[i], mediaValues[i].equals(draftMedia), i < mediaLabels.length - 1);
            chip.setOnClickListener(v -> {
                draftMedia = mediaValues[idx];
                refreshChips(mediaChips, mediaValues, draftMedia);
            });
            mediaChips[i] = chip;
            mediaRow.addView(chip);
        }
        content.addView(mediaRow);

        // 3. Date Range Chips
        content.addView(buildLabel(activity, LocketStrings.t("locket.date_range")));
        String[] rangeLabels = {LocketStrings.t("locket.any"), LocketStrings.t("locket.today"), LocketStrings.t("locket.7_days"), LocketStrings.t("locket.30_days")};
        String[] rangeValues = {RANGE_ANY, RANGE_TODAY, RANGE_7D, RANGE_30D};
        LinearLayout rangeRow = buildChipRow(activity);
        rangeChips = new TextView[rangeLabels.length];
        for (int i = 0; i < rangeLabels.length; i++) {
            final int idx = i;
            TextView chip =
                    buildChip(activity, rangeLabels[i], rangeValues[i].equals(draftRange), i < rangeLabels.length - 1);
            chip.setOnClickListener(v -> {
                draftRange = rangeValues[idx];
                refreshChips(rangeChips, rangeValues, draftRange);
            });
            rangeChips[i] = chip;
            rangeRow.addView(chip);
        }
        content.addView(rangeRow);
        if (historyPager != null) {
            LinearLayout jumpRow = buildChipRow(activity);
            LinearLayout.LayoutParams jumpLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            jumpLp.topMargin = dp(d, 8);
            TextView jump = buildChip(activity, LocketStrings.t("locket.jump_to_date"), false, false);
            jump.setMinHeight(dp(d, 48));
            jump.setOnClickListener(v -> LocketHistoryDatePicker.show(hostRef.get(), historyPager, this::dismiss));
            jumpRow.addView(jump);
            content.addView(jumpRow, jumpLp);
        }

        // 4. Bookmarked-only toggle & Vault shortcut
        LinearLayout bmCard = LocketBottomSheetChrome.buildCard(activity, d, COLOR_CARD_BG, COLOR_STROKE);
        LinearLayout.LayoutParams bmLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bmLp.topMargin = dp(d, 14);
        bmCard.setLayoutParams(bmLp);

        LinearLayout toggleRow = new LinearLayout(activity);
        toggleRow.setOrientation(LinearLayout.HORIZONTAL);
        toggleRow.setGravity(Gravity.CENTER_VERTICAL);
        toggleRow.setPadding(dp(d, 14), dp(d, 12), dp(d, 14), dp(d, 12));

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView tTitle = new TextView(activity);
        tTitle.setText(LocketStrings.t("locket.bookmarked_only"));
        tTitle.setTextColor(COLOR_WHITE);
        tTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        tTitle.setTypeface(LocketVipDialog.resolveTypeface(activity, true));
        textCol.addView(tTitle);

        TextView tSub = new TextView(activity);
        tSub.setText(LocketStrings.t("locket.filter_history_feed_to_saved_bookmarks"));
        tSub.setTextColor(COLOR_WHITE_60);
        tSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tSub.setTypeface(LocketVipDialog.resolveTypeface(activity, false));
        textCol.addView(tSub);
        toggleRow.addView(textCol);

        Switch bmSwitch = new Switch(activity);
        bmSwitch.setChecked(draftBookmarkedOnly);
        bmSwitch.setOnCheckedChangeListener((btn, checked) -> draftBookmarkedOnly = checked);
        toggleRow.addView(bmSwitch);
        bmCard.addView(toggleRow);

        View div = new View(activity);
        div.setBackgroundColor(COLOR_WHITE_08);
        bmCard.addView(div, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(d, 1))));

        LinearLayout vaultRow = new LinearLayout(activity);
        vaultRow.setOrientation(LinearLayout.VERTICAL);
        vaultRow.setPadding(dp(d, 14), dp(d, 12), dp(d, 14), dp(d, 12));
        TextView vTitle = new TextView(activity);
        vTitle.setText(LocketStrings.t("locket.open_bookmarks_vault"));
        vTitle.setTextColor(COLOR_GOLD);
        vTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        vTitle.setTypeface(LocketVipDialog.resolveTypeface(activity, true));
        vaultRow.addView(vTitle);
        vaultRow.setOnClickListener(v -> {
            dismiss();
            Activity a = hostRef.get();
            if (isAlive(a)) {
                LocketBookmarksDialog.show(a, onChanged);
            }
        });
        bmCard.addView(vaultRow);
        View exportDivider = new View(activity);
        exportDivider.setBackgroundColor(COLOR_WHITE_08);
        bmCard.addView(exportDivider,
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(d, 1))));
        TextView exportRow = new TextView(activity);
        exportRow.setText(LocketStrings.t("locket.scrapbook_export"));
        exportRow.setTextColor(COLOR_GOLD);
        exportRow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        exportRow.setTypeface(LocketVipDialog.resolveTypeface(activity, true));
        exportRow.setPadding(dp(d, 14), dp(d, 12), dp(d, 14), dp(d, 12));
        exportRow.setOnClickListener(v -> {
            dismiss();
            LocketHistoryScrapbook.show(hostRef.get());
        });
        bmCard.addView(exportRow);
        content.addView(bmCard);

        // 5. Clear & Apply Row
        LinearLayout btnRow = new LinearLayout(activity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams brLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        brLp.topMargin = dp(d, 16);
        btnRow.setLayoutParams(brLp);

        TextView clearBtn = buildActionButton(activity, LocketStrings.t("locket.clear"), false);
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, dp(d, 46), 1f);
        cLp.rightMargin = dp(d, 8);
        clearBtn.setLayoutParams(cLp);
        clearBtn.setOnClickListener(v -> applyAndDismiss("", MEDIA_ALL, RANGE_ANY, false, LocketStrings.t("locket.filters_cleared")));
        btnRow.addView(clearBtn);

        TextView applyBtn = buildActionButton(activity, LocketStrings.t("locket.apply"), true);
        applyBtn.setLayoutParams(new LinearLayout.LayoutParams(0, dp(d, 46), 1.4f));
        applyBtn.setOnClickListener(v -> {
            String q = queryInput.getText() != null ? queryInput.getText().toString().trim() : "";
            boolean empty =
                    q.isEmpty() && MEDIA_ALL.equals(draftMedia) && RANGE_ANY.equals(draftRange) && !draftBookmarkedOnly;
            applyAndDismiss(q, draftMedia, draftRange,
                    draftBookmarkedOnly, empty ? LocketStrings.t("locket.showing_all_history") : LocketStrings.t("locket.history_filter_applied"));
        });
        btnRow.addView(applyBtn);
        content.addView(btnRow);

        scroll.addView(content);
        sheet.addView(scroll);
        backdrop.addView(sheet);
        this.backdropView = backdrop;
        this.sheetView = sheet;
        setContentView(backdrop);

        setOnShowListener(ignored -> LocketBottomSheetChrome.animateEntrance(sheet, d));
    }

    private void applyAndDismiss(String q, String media, String range, boolean bmOnly, String msg) {
        Activity a = hostRef.get();
        applyFilter(q, media, range, bmOnly);
        if (isAlive(a)) {
            try {
                Toast.makeText(a, LocketStrings.t(msg), Toast.LENGTH_SHORT).show();
            } catch (RuntimeException ignored) {
            }
        }
        if (onChanged != null) {
            try {
                onChanged.run();
            } catch (RuntimeException ignored) {
            }
        }
        dismiss();
    }

    private View buildHeader(Activity activity) {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(d, 20), dp(d, 6), dp(d, 16), dp(d, 8));

        LinearLayout col = new LinearLayout(activity);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(activity);
        title.setText(LocketStrings.t("locket.search_filter_history"));
        title.setTextColor(COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(LocketVipDialog.resolveTypeface(activity, true));
        col.addView(title);

        TextView sub = new TextView(activity);
        sub.setText(LocketStrings.t("locket.filters_vertical_history_3_column_grid_live"));
        sub.setTextColor(COLOR_WHITE_60);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        sub.setTypeface(LocketVipDialog.resolveTypeface(activity, false));
        col.addView(sub);

        header.addView(col);
        header.addView(LocketBottomSheetChrome.buildCloseButton(activity, d, COLOR_WHITE_88, COLOR_WHITE_08,
                LocketStrings.t("locket.close"), this::dismiss));
        return header;
    }

    private TextView buildLabel(Activity activity, String text) {
        TextView tv = new TextView(activity);
        tv.setText(LocketStrings.t(text));
        tv.setTextColor(COLOR_WHITE_60);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTypeface(LocketVipDialog.resolveTypeface(activity, true));
        tv.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(d, 14);
        lp.bottomMargin = dp(d, 6);
        lp.leftMargin = dp(d, 4);
        tv.setLayoutParams(lp);
        return tv;
    }

    private LinearLayout buildChipRow(Activity activity) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        return row;
    }

    private TextView buildChip(Activity activity, String label, boolean selected, boolean trailingGap) {
        TextView tv = new TextView(activity);
        tv.setText(LocketStrings.t(label));
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTypeface(LocketVipDialog.resolveTypeface(activity, true));
        tv.setPadding(dp(d, 8), dp(d, 9), dp(d, 8), dp(d, 9));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (trailingGap) {
            lp.rightMargin = dp(d, 6);
        }
        tv.setLayoutParams(lp);
        styleChip(tv, selected);
        return tv;
    }

    private void styleChip(TextView tv, boolean selected) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(d, 12));
        if (selected) {
            bg.setColor(COLOR_GOLD_TINT);
            bg.setStroke(dp(d, 1), COLOR_GOLD);
            tv.setTextColor(COLOR_GOLD);
        } else {
            bg.setColor(COLOR_CARD_BG);
            bg.setStroke(dp(d, 1), COLOR_WHITE_08);
            tv.setTextColor(COLOR_WHITE_88);
        }
        tv.setBackground(bg);
    }

    private void refreshChips(TextView[] chips, String[] values, String activeVal) {
        for (int i = 0; i < chips.length; i++) {
            styleChip(chips[i], values[i].equals(activeVal));
        }
    }

    private TextView buildActionButton(Activity activity, String text, boolean primary) {
        TextView btn = new TextView(activity);
        btn.setText(LocketStrings.t(text));
        btn.setGravity(Gravity.CENTER);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        btn.setTypeface(LocketVipDialog.resolveTypeface(activity, true));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(d, 14));
        if (primary) {
            bg.setColor(COLOR_GOLD);
            btn.setTextColor(0xFF141414);
        } else {
            bg.setColor(COLOR_CARD_BG);
            bg.setStroke(dp(d, 1), COLOR_WHITE_08);
            btn.setTextColor(COLOR_WHITE);
        }
        btn.setBackground(bg);
        return btn;
    }

    private static float density(Context ctx) {
        float d = ctx.getResources().getDisplayMetrics().density;
        return d > 0f ? d : 1f;
    }


    private static boolean isAlive(Activity a) {
        return a != null && !a.isFinishing() && !a.isDestroyed();
    }
}
