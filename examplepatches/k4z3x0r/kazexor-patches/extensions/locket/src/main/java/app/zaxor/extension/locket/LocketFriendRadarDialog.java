/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketFriendRadarDialog.java
// Java / Android API 26+ / Offline Ghost Friends Detector & Activity Radar Studio

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/**
 * Interactive 100% offline Ghost Friends Detector &amp; Activity Radar Studio:
 * shows KPI cards (Active / Ghosts / Night Owls), configurable inactivity threshold chips
 * (14d / 30d / 60d / 90d), 3 ranked friend tabs, clipboard report copy, and 1080×1080 PNG export.
 */
final class LocketFriendRadarDialog extends Dialog {

    private static final int TAB_GHOSTS = 0;
    private static final int TAB_ACTIVE = 1;
    private static final int TAB_NIGHT_OWLS = 2;
    private static final int[] THRESHOLDS = {7, 14, 30, 60, 90, 180};

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final Runnable onChanged;

    private int selectedTab = TAB_GHOSTS;
    private int thresholdDays;
    private boolean initialLoadTriggered;
    private LocketFriendRadarEngine.RadarReport currentReport;

    private TextView kpiActiveVal;
    private TextView kpiGhostVal;
    private TextView kpiNightVal;
    private TextView summarySubtitle;
    private LinearLayout listContainer;
    private final TextView[] thresholdBtns = new TextView[THRESHOLDS.length];
    private final TextView[] tabBtns = new TextView[3];

    LocketFriendRadarDialog(Activity activity, LocketTheme theme) {
        this(activity, theme, null);
    }

    LocketFriendRadarDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.onChanged = onChanged;
        this.thresholdDays = LocketFriendRadarEngine.clampThresholdDays(
                LocketPatchesSettings.getOptionInt(LocketPatchOption.GHOST_RADAR_INACTIVE_DAYS));
        LocketFriendMuteStore.init(activity);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
        refreshData();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, false);
        if (!initialLoadTriggered) {
            initialLoadTriggered = true;
            // Sync latest moments from JS history cache after window attaches.
            LocketBulkSaveManager.requestMomentIndexFromJs((total, mine, friends, authors) ->
                    hostActivity.runOnUiThread(() -> {
                        if (isShowing()) {
                            refreshData();
                        }
                    }));
        }
    }

    @Override
    protected void onStop() {
        LocketPatchesEntry.unregisterDialog(this);
        super.onStop();
    }

    private void buildUi() {
        int accent = LocketAccentColorEngine.getActiveAccentArgb();

        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setBackgroundColor(LocketTheme.COLOR_BACKDROP);
        backdrop.setOnClickListener(v -> dismiss());

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable sheetBg = new GradientDrawable();
        sheetBg.setColor(LocketTheme.COLOR_SHEET_BG);
        float r = theme.dp(24);
        sheetBg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        sheet.setBackground(sheetBg);
        sheet.setOnClickListener(v -> {});
        int maxHeight = (int) (hostActivity.getResources().getDisplayMetrics().heightPixels * 0.86f);
        backdrop.addView(sheet, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, maxHeight, Gravity.BOTTOM));

        View handle = new View(hostActivity);
        GradientDrawable hBg = new GradientDrawable();
        hBg.setColor(0x4DFFFFFF);
        hBg.setCornerRadius(theme.dp(3));
        handle.setBackground(hBg);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(theme.dp(40), theme.dp(4));
        hlp.gravity = Gravity.CENTER_HORIZONTAL;
        hlp.topMargin = theme.dp(10);
        hlp.bottomMargin = theme.dp(8);
        sheet.addView(handle, hlp);

        // Header
        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(4), theme.dp(16), theme.dp(4));

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("👻 Radar Bạn Bè Ngủ Đông", "👻 Ghost Friends & Activity Radar"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView close = new TextView(hostActivity);
        close.setText("✕");
        close.setTextColor(LocketTheme.COLOR_WHITE_60);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        close.setPadding(theme.dp(10), theme.dp(4), theme.dp(6), theme.dp(4));
        close.setOnClickListener(v -> dismiss());
        header.addView(close);
        sheet.addView(header);

        summarySubtitle = new TextView(hostActivity);
        summarySubtitle.setTextColor(LocketTheme.COLOR_WHITE_60);
        summarySubtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        summarySubtitle.setPadding(theme.dp(20), 0, theme.dp(20), theme.dp(10));
        sheet.addView(summarySubtitle);

        // 3 KPI Boxes
        LinearLayout kpiRow = new LinearLayout(hostActivity);
        kpiRow.setOrientation(LinearLayout.HORIZONTAL);
        kpiRow.setPadding(theme.dp(18), 0, theme.dp(18), theme.dp(10));
        kpiActiveVal = addKpiCard(kpiRow, LocketI18n.tr("Tích cực", "Active"), 0xFF22C55E, false);
        kpiGhostVal = addKpiCard(kpiRow, LocketI18n.tr("Ngủ đông", "Ghosts"), 0xFFFF6B6B, true);
        kpiNightVal = addKpiCard(kpiRow, LocketI18n.tr("Cú đêm", "Night Owls"), accent, true);
        sheet.addView(kpiRow);

        // Threshold Chips (2 clean 3-chip rows covering full 7..180d range)
        LinearLayout thWrap = new LinearLayout(hostActivity);
        thWrap.setOrientation(LinearLayout.VERTICAL);
        thWrap.setPadding(theme.dp(18), 0, theme.dp(18), theme.dp(10));
        for (int rowIdx = 0; rowIdx < 2; rowIdx++) {
            LinearLayout thRow = new LinearLayout(hostActivity);
            thRow.setOrientation(LinearLayout.HORIZONTAL);
            for (int col = 0; col < 3; col++) {
                int i = rowIdx * 3 + col;
                final int days = THRESHOLDS[i];
                TextView chip = buildChip(
                        LocketI18n.tr("≥ " + days + " ngày", "≥ " + days + "d"),
                        days == thresholdDays,
                        accent
                );
                thresholdBtns[i] = chip;
                chip.setOnClickListener(v -> {
                    thresholdDays = days;
                    LocketPatchesSettings.setOptionInt(hostActivity, LocketPatchOption.GHOST_RADAR_INACTIVE_DAYS, days);
                    refreshThresholdButtons(accent);
                    refreshData();
                    if (onChanged != null) {
                        onChanged.run();
                    }
                });
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, theme.dp(32), 1f);
                if (col > 0) clp.leftMargin = theme.dp(6);
                thRow.addView(chip, clp);
            }
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (rowIdx > 0) rlp.topMargin = theme.dp(6);
            thWrap.addView(thRow, rlp);
        }
        sheet.addView(thWrap);

        // 3 Tabs
        LinearLayout tabRow = new LinearLayout(hostActivity);
        tabRow.setOrientation(LinearLayout.HORIZONTAL);
        tabRow.setPadding(theme.dp(18), 0, theme.dp(18), theme.dp(10));
        String[] tabLabels = {
                LocketI18n.tr("👻 Ngủ đông", "👻 Ghosts"),
                LocketI18n.tr("🏆 Tích cực", "🏆 Active"),
                LocketI18n.tr("🌙 Cú đêm", "🌙 Night Owls"),
        };
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            TextView tab = buildChip(tabLabels[i], i == selectedTab, accent);
            tabBtns[i] = tab;
            tab.setOnClickListener(v -> {
                selectedTab = idx;
                refreshTabButtons(accent);
                renderFriendList();
            });
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, theme.dp(36), 1f);
            if (i > 0) tlp.leftMargin = theme.dp(6);
            tabRow.addView(tab, tlp);
        }
        sheet.addView(tabRow);

        // Scrollable Friend List
        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setVerticalScrollBarEnabled(false);
        listContainer = new LinearLayout(hostActivity);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        listContainer.setPadding(theme.dp(18), theme.dp(2), theme.dp(18), theme.dp(12));
        scroll.addView(listContainer);
        sheet.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Bottom Action Footer (Copy + Export PNG)
        LinearLayout footer = new LinearLayout(hostActivity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        final int baseFootBottom = theme.dp(24);
        footer.setPadding(theme.dp(18), theme.dp(10), theme.dp(18), baseFootBottom);
        sheet.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottomInset = Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.navigationBars()).bottom
                    : insets.getSystemWindowInsetBottom();
            footer.setPadding(theme.dp(18), theme.dp(10), theme.dp(18), baseFootBottom + bottomInset);
            return insets;
        });

        TextView copyBtn = buildChip(LocketI18n.tr("📋 Sao chép", "📋 Copy Text"), false, accent);
        copyBtn.setOnClickListener(v -> {
            if (currentReport == null) return;
            try {
                String reportText = LocketFriendRadarEngine.formatTextReport(currentReport, LocketI18n.isVietnamese());
                ClipboardManager cm = (ClipboardManager) hostActivity.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    ClipData clip = ClipData.newPlainText("Locket Friend Radar", reportText);
                    if (Build.VERSION.SDK_INT >= 24) {
                        android.os.PersistableBundle extras = new android.os.PersistableBundle();
                        extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                        clip.getDescription().setExtras(extras);
                    }
                    cm.setPrimaryClip(clip);
                    Toast.makeText(hostActivity,
                            LocketI18n.tr("📋 Đã sao chép báo cáo Radar!", "📋 Copied Radar report!"),
                            Toast.LENGTH_SHORT).show();
                }
            } catch (RuntimeException ignored) {}
        });
        LinearLayout.LayoutParams cblp = new LinearLayout.LayoutParams(0, theme.dp(44), 1f);
        cblp.rightMargin = theme.dp(6);
        footer.addView(copyBtn, cblp);

        TextView exportBtn = new TextView(hostActivity);
        exportBtn.setText(LocketI18n.tr("🖼️ Xuất thẻ PNG", "🖼️ Export PNG Card"));
        exportBtn.setTextColor(Color.BLACK);
        exportBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        exportBtn.setTypeface(Typeface.DEFAULT_BOLD);
        exportBtn.setGravity(Gravity.CENTER);
        GradientDrawable eBg = new GradientDrawable();
        eBg.setColor(accent);
        eBg.setCornerRadius(theme.dp(14));
        exportBtn.setBackground(eBg);
        exportBtn.setOnClickListener(v -> {
            final LocketFriendRadarEngine.RadarReport snapshot = currentReport;
            if (snapshot == null) return;
            exportBtn.setEnabled(false);
            exportBtn.setAlpha(0.6f);
            final Context appCtx = hostActivity.getApplicationContext();
            final boolean isVi = LocketI18n.isVietnamese();
            Thread t = new Thread(() -> {
                final Uri saved = LocketFriendRadarEngine.exportSummaryCardToGallery(appCtx, snapshot, isVi);
                hostActivity.runOnUiThread(() -> {
                    exportBtn.setEnabled(true);
                    exportBtn.setAlpha(1f);
                    if (saved != null) {
                        Toast.makeText(hostActivity,
                                LocketI18n.tr("🖼️ Đã lưu thẻ Radar 1080×1080 vào DCIM/Locket!",
                                        "🖼️ Saved 1080×1080 Radar card to DCIM/Locket!"),
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(hostActivity,
                                LocketI18n.tr("Xuất thẻ PNG thất bại", "PNG export failed"),
                                Toast.LENGTH_SHORT).show();
                    }
                });
            }, "ZaxorRadarExport");
            t.setDaemon(true);
            t.start();
        });
        LinearLayout.LayoutParams eblp = new LinearLayout.LayoutParams(0, theme.dp(44), 1.35f);
        eblp.leftMargin = theme.dp(6);
        footer.addView(exportBtn, eblp);

        sheet.addView(footer);
        setContentView(backdrop);
    }

    private TextView addKpiCard(LinearLayout parent, String label, int color, boolean leftMargin) {
        LinearLayout box = new LinearLayout(hostActivity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(theme.dp(8), theme.dp(10), theme.dp(8), theme.dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF212128);
        bg.setCornerRadius(theme.dp(14));
        bg.setStroke(1, (color & 0x00FFFFFF) | 0x55000000);
        box.setBackground(bg);

        TextView val = new TextView(hostActivity);
        val.setText("0");
        val.setTextColor(color);
        val.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        val.setTypeface(Typeface.DEFAULT_BOLD);
        val.setGravity(Gravity.CENTER);
        box.addView(val);

        TextView lbl = new TextView(hostActivity);
        lbl.setText(label);
        lbl.setTextColor(LocketTheme.COLOR_WHITE_60);
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        lbl.setGravity(Gravity.CENTER);
        box.addView(lbl);

        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (leftMargin) blp.leftMargin = theme.dp(8);
        parent.addView(box, blp);
        return val;
    }

    private void refreshData() {
        currentReport = LocketFriendRadarEngine.analyzeCurrentWithThreshold(hostActivity, thresholdDays);
        if (kpiActiveVal != null) kpiActiveVal.setText(String.valueOf(currentReport.activeFriendsCount));
        if (kpiGhostVal != null) kpiGhostVal.setText(String.valueOf(currentReport.ghostFriendsCount));
        if (kpiNightVal != null) kpiNightVal.setText(String.valueOf(currentReport.nightOwlCount));
        if (summarySubtitle != null) {
            summarySubtitle.setText(LocketI18n.tr(
                    currentReport.totalFriends + " bạn bè • " + currentReport.totalIndexedMoments
                            + " khoảnh khắc đã quét offline • Ngủ đông ≥ " + currentReport.inactiveThresholdDays + " ngày",
                    currentReport.totalFriends + " friends • " + currentReport.totalIndexedMoments
                            + " indexed moments • Ghost ≥ " + currentReport.inactiveThresholdDays + "d"));
        }
        renderFriendList();
    }

    private void renderFriendList() {
        if (listContainer == null || currentReport == null) {
            return;
        }
        listContainer.removeAllViews();
        List<LocketFriendRadarEngine.FriendActivityItem> items;
        if (selectedTab == TAB_ACTIVE) {
            items = currentReport.activeFriends;
        } else if (selectedTab == TAB_NIGHT_OWLS) {
            items = currentReport.nightOwls;
        } else {
            items = currentReport.ghostFriends;
        }
        if (items.isEmpty()) {
            TextView empty = new TextView(hostActivity);
            empty.setText(selectedTab == TAB_GHOSTS
                    ? LocketI18n.tr("🎉 Tuyệt vời! Không có bạn nào ngủ đông trong danh sách đã quét.",
                            "🎉 Great! No dormant friends detected in indexed history.")
                    : LocketI18n.tr("Chưa có dữ liệu cho mục này — hãy lướt Lịch sử để Locket nạp thêm khoảnh khắc.",
                            "No entries yet — scroll History briefly so Locket indexes moments."));
            empty.setTextColor(LocketTheme.COLOR_WHITE_60);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(theme.dp(16), theme.dp(32), theme.dp(16), theme.dp(32));
            listContainer.addView(empty);
            return;
        }

        int accent = LocketAccentColorEngine.getActiveAccentArgb();
        int cap = Math.min(80, items.size());
        for (int i = 0; i < cap; i++) {
            LocketFriendRadarEngine.FriendActivityItem f = items.get(i);
            LinearLayout row = new LinearLayout(hostActivity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(theme.dp(14), theme.dp(11), theme.dp(14), theme.dp(11));
            GradientDrawable rBg = new GradientDrawable();
            rBg.setColor(0xFF202027);
            rBg.setCornerRadius(theme.dp(14));
            row.setBackground(rBg);

            LinearLayout left = new LinearLayout(hostActivity);
            left.setOrientation(LinearLayout.VERTICAL);

            TextView name = new TextView(hostActivity);
            name.setText((i + 1) + ". " + f.displayName);
            name.setTextColor(Color.WHITE);
            name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            name.setTypeface(Typeface.DEFAULT_BOLD);
            name.setMaxLines(1);
            left.addView(name);

            TextView sub = new TextView(hostActivity);
            String subLine;
            if (selectedTab == TAB_GHOSTS) {
                subLine = (f.totalMoments == 0 || f.daysSinceLast < 0)
                        ? LocketI18n.tr("0 khoảnh khắc trong bộ nhớ lịch sử", "0 moments in cached history")
                        : LocketI18n.tr("Im ắng " + f.daysSinceLast + " ngày • Tổng " + f.totalMoments + " bài",
                                f.daysSinceLast + "d silent • " + f.totalMoments + " total moments");
            } else if (selectedTab == TAB_NIGHT_OWLS) {
                subLine = LocketI18n.tr(f.nightMoments + " bài lúc 23h–05h • Tổng " + f.totalMoments + " bài",
                        f.nightMoments + " late-night posts (23:00–05:00) • " + f.totalMoments + " total");
            } else {
                subLine = LocketI18n.tr(f.photoCount + " ảnh • " + f.videoCount + " video"
                                + (f.daysSinceLast >= 0 ? " • Gần nhất " + f.daysSinceLast + " ngày trước" : ""),
                        f.photoCount + " photos • " + f.videoCount + " videos"
                                + (f.daysSinceLast >= 0 ? " • Last " + f.daysSinceLast + "d ago" : ""));
            }
            sub.setText(subLine);
            sub.setTextColor(LocketTheme.COLOR_WHITE_60);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            left.addView(sub);

            row.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView badge = new TextView(hostActivity);
            String badgeText;
            int badgeColor;
            if (selectedTab == TAB_GHOSTS) {
                badgeText = f.daysSinceLast < 0
                        ? LocketI18n.tr("0 bài", "0 posts")
                        : LocketI18n.tr(f.daysSinceLast + " ngày", f.daysSinceLast + "d");
                badgeColor = 0xFFFF6B6B;
            } else if (selectedTab == TAB_NIGHT_OWLS) {
                badgeText = "🌙 " + f.nightMoments;
                badgeColor = accent;
            } else {
                badgeText = "🔥 " + f.totalMoments;
                badgeColor = 0xFF22C55E;
            }
            badge.setText(badgeText);
            badge.setTextColor(badgeColor);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setPadding(theme.dp(10), theme.dp(5), theme.dp(10), theme.dp(5));
            GradientDrawable bBg = new GradientDrawable();
            bBg.setColor((badgeColor & 0x00FFFFFF) | 0x22000000);
            bBg.setCornerRadius(theme.dp(10));
            badge.setBackground(bBg);
            row.addView(badge);

            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = theme.dp(8);
            listContainer.addView(row, rlp);
        }
    }

    private void refreshThresholdButtons(int accent) {
        for (int i = 0; i < THRESHOLDS.length; i++) {
            styleChip(thresholdBtns[i], THRESHOLDS[i] == thresholdDays, accent);
        }
    }

    private void refreshTabButtons(int accent) {
        for (int i = 0; i < 3; i++) {
            styleChip(tabBtns[i], i == selectedTab, accent);
        }
    }

    private TextView buildChip(String text, boolean selected, int accent) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        styleChip(tv, selected, accent);
        return tv;
    }

    private void styleChip(TextView tv, boolean selected, int accent) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(theme.dp(12));
        if (selected) {
            bg.setColor(accent);
            tv.setTextColor(Color.BLACK);
        } else {
            bg.setColor(0xFF26262E);
            bg.setStroke(1, 0x33FFFFFF);
            tv.setTextColor(Color.WHITE);
        }
        tv.setBackground(bg);
    }
}
