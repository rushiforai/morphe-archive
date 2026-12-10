/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketMemoriesDialog.java
// Java / Android API 26+ / 3-Tab Memories Studio: Monthly Calendar Heatmap, Offline Favorites ★ Vault & Streak Guard

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Unified 3-tab Memories Studio powered 100% offline by {@link LocketBulkSaveManager},
 * {@link LocketFavoritesStore}, and {@link LocketStreakGuard}:
 * <ol>
 *   <li><b>Calendar Heatmap:</b> Monthly grid shaded by daily moment density; tap any day to list & star moments.</li>
 *   <li><b>Favorites ★ Vault:</b> Searchable offline pinned memories with 1-tap Gallery export.</li>
 *   <li><b>Streak Guard 🔥:</b> Live today/streak tracker, evening reminder hour picker & 1-tap test notification.</li>
 * </ol>
 */
final class LocketMemoriesDialog extends Dialog {

    private static final int TAB_CALENDAR = 0;
    private static final int TAB_FAVORITES = 1;
    private static final int TAB_STREAK = 2;

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final List<LocketBulkSaveManager.MomentItem> allMoments = new ArrayList<>();
    private final Map<LocalDate, List<LocketBulkSaveManager.MomentItem>> byDate = new HashMap<>();

    private int activeTab = TAB_CALENDAR;
    private YearMonth displayMonth = YearMonth.now();
    private LocalDate selectedDay = LocalDate.now();
    private String favQuery = "";

    private final TextView[] tabViews = new TextView[3];
    private LinearLayout bodyContainer;

    LocketMemoriesDialog(Activity activity, LocketTheme theme) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        LocketFavoritesStore.init(activity);
        loadMomentsFromCache();
        buildUi();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, false);
    }

    @Override
    protected void onStop() {
        LocketPatchesEntry.unregisterDialog(this);
        super.onStop();
    }

    private void loadMomentsFromCache() {
        allMoments.clear();
        byDate.clear();
        allMoments.addAll(LocketBulkSaveManager.getIndexedMomentsSnapshot());
        ZoneId z = ZoneId.systemDefault();
        LocalDate newest = null;
        for (LocketBulkSaveManager.MomentItem m : allMoments) {
            if (m == null || m.timestampMs <= 0L) continue;
            LocalDate d = Instant.ofEpochMilli(m.timestampMs).atZone(z).toLocalDate();
            List<LocketBulkSaveManager.MomentItem> bucket = byDate.get(d);
            if (bucket == null) {
                bucket = new ArrayList<>();
                byDate.put(d, bucket);
            }
            bucket.add(m);
            if (newest == null || d.isAfter(newest)) {
                newest = d;
            }
        }
        if (newest != null) {
            displayMonth = YearMonth.from(newest);
            selectedDay = newest;
        }
    }

    private void buildUi() {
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
        backdrop.addView(sheet, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (hostActivity.getResources().getDisplayMetrics().heightPixels * 0.84f), Gravity.BOTTOM));
        LocketSheetComponents.applyBottomInsets(backdrop, sheet, 0, 0, 0, theme.dp(8), false);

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
        header.setPadding(theme.dp(18), theme.dp(4), theme.dp(14), theme.dp(8));
        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("📅 Lịch Ký Ức, Yêu Thích ★ & Chuỗi Lửa", "📅 Memories, Favorites ★ & Streak Guard"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView close = new TextView(hostActivity);
        close.setText("✕");
        close.setTextColor(LocketTheme.COLOR_WHITE_60);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        close.setPadding(theme.dp(10), theme.dp(4), theme.dp(10), theme.dp(4));
        close.setOnClickListener(v -> dismiss());
        header.addView(close);
        sheet.addView(header);

        // 3 Tab bar
        LinearLayout tabBar = new LinearLayout(hostActivity);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setPadding(theme.dp(16), theme.dp(2), theme.dp(16), theme.dp(10));
        String[] labels = {
                LocketI18n.tr("📅 Lịch tháng", "📅 Calendar"),
                LocketI18n.tr("★ Yêu thích", "★ Favorites"),
                LocketI18n.tr("🔥 Giữ chuỗi", "🔥 Streak"),
        };
        for (int i = 0; i < 3; i++) {
            final int tabIdx = i;
            TextView tv = buildChip(labels[i]);
            tv.setOnClickListener(v -> {
                activeTab = tabIdx;
                renderActiveTab();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lp.leftMargin = theme.dp(6);
            tabBar.addView(tv, lp);
            tabViews[i] = tv;
        }
        sheet.addView(tabBar);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setVerticalScrollBarEnabled(false);
        bodyContainer = new LinearLayout(hostActivity);
        bodyContainer.setOrientation(LinearLayout.VERTICAL);
        bodyContainer.setPadding(theme.dp(16), theme.dp(2), theme.dp(16), theme.dp(28));
        scroll.addView(bodyContainer);
        sheet.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(backdrop);
        final int baseBodyBottom = theme.dp(28);
        backdrop.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottom = Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.navigationBars()).bottom
                    : insets.getSystemWindowInsetBottom();
            sheet.setPadding(0, 0, 0, theme.dp(8) + bottom);
            bodyContainer.setPadding(theme.dp(16), theme.dp(2), theme.dp(16), baseBodyBottom);
            return insets;
        });

        renderActiveTab();
        // Refresh moment index asynchronously if currently empty
        if (allMoments.isEmpty()) {
            LocketBulkSaveManager.requestMomentIndexFromJs((total, mine, friends, authors) ->
                    hostActivity.runOnUiThread(() -> {
                        if (isShowing()) {
                            loadMomentsFromCache();
                            renderActiveTab();
                        }
                    }));
        }
    }

    private void renderActiveTab() {
        for (int i = 0; i < 3; i++) {
            styleChip(tabViews[i], i == activeTab);
        }
        bodyContainer.removeAllViews();
        if (activeTab == TAB_CALENDAR) {
            renderCalendarTab();
        } else if (activeTab == TAB_FAVORITES) {
            renderFavoritesTab();
        } else {
            renderStreakTab();
        }
    }

    private void renderCalendarTab() {
        // Month navigation row
        LinearLayout nav = new LinearLayout(hostActivity);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.bottomMargin = theme.dp(10);

        TextView prev = buildChip("‹");
        styleChip(prev, false);
        prev.setOnClickListener(v -> {
            displayMonth = displayMonth.minusMonths(1);
            renderActiveTab();
        });
        nav.addView(prev, new LinearLayout.LayoutParams(theme.dp(44), ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView mLabel = new TextView(hostActivity);
        mLabel.setText(String.format(Locale.US, "%02d / %d  (%d %s)",
                displayMonth.getMonthValue(), displayMonth.getYear(), countMomentsInMonth(displayMonth),
                LocketI18n.tr("ảnh", "moments")));
        mLabel.setGravity(Gravity.CENTER);
        mLabel.setTextColor(LocketTheme.COLOR_WHITE);
        mLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        mLabel.setTypeface(Typeface.DEFAULT_BOLD);
        nav.addView(mLabel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView next = buildChip("›");
        styleChip(next, false);
        next.setOnClickListener(v -> {
            displayMonth = displayMonth.plusMonths(1);
            renderActiveTab();
        });
        nav.addView(next, new LinearLayout.LayoutParams(theme.dp(44), ViewGroup.LayoutParams.WRAP_CONTENT));
        bodyContainer.addView(nav, nlp);

        // Weekday header row
        String[] dows = LocketI18n.isVietnamese()
                ? new String[]{"T2", "T3", "T4", "T5", "T6", "T7", "CN"}
                : new String[]{"Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"};
        LinearLayout dowRow = new LinearLayout(hostActivity);
        dowRow.setOrientation(LinearLayout.HORIZONTAL);
        for (String d : dows) {
            TextView tv = new TextView(hostActivity);
            tv.setText(d);
            tv.setGravity(Gravity.CENTER);
            tv.setTextColor(LocketTheme.COLOR_WHITE_50);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            dowRow.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        LinearLayout.LayoutParams drLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        drLp.bottomMargin = theme.dp(6);
        bodyContainer.addView(dowRow, drLp);

        // Calendar cells (up to 6 weeks)
        LocalDate first = displayMonth.atDay(1);
        int startOffset = first.getDayOfWeek().getValue() - 1; // 0 = Mon
        int daysInMonth = displayMonth.lengthOfMonth();
        int totalCells = ((startOffset + daysInMonth + 6) / 7) * 7;

        for (int rowStart = 0; rowStart < totalCells; rowStart += 7) {
            LinearLayout weekRow = new LinearLayout(hostActivity);
            weekRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            wlp.bottomMargin = theme.dp(5);
            for (int col = 0; col < 7; col++) {
                int dayNum = rowStart + col - startOffset + 1;
                TextView cell = new TextView(hostActivity);
                cell.setGravity(Gravity.CENTER);
                cell.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                cell.setTypeface(Typeface.DEFAULT_BOLD);
                cell.setIncludeFontPadding(false);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, theme.dp(46), 1f);
                if (col > 0) clp.leftMargin = theme.dp(4);
                if (dayNum >= 1 && dayNum <= daysInMonth) {
                    final LocalDate date = displayMonth.atDay(dayNum);
                    List<LocketBulkSaveManager.MomentItem> list = byDate.get(date);
                    int cnt = list != null ? list.size() : 0;
                    cell.setText(cnt > 0 ? (dayNum + "\n•" + cnt) : String.valueOf(dayNum));
                    cell.setTextSize(TypedValue.COMPLEX_UNIT_SP, cnt > 0 ? 10.5f : 12f);
                    boolean isSel = date.equals(selectedDay);
                    GradientDrawable bg = new GradientDrawable();
                    bg.setCornerRadius(theme.dp(9));
                    bg.setColor(heatmapColor(cnt));
                    bg.setStroke(theme.dp(isSel ? 2 : 1), isSel ? Color.WHITE : 0x1AFFFFFF);
                    cell.setBackground(bg);
                    cell.setTextColor(cnt >= 3 ? 0xFF14120B : LocketTheme.COLOR_WHITE);
                    cell.setOnClickListener(v -> {
                        selectedDay = date;
                        renderActiveTab();
                    });
                }
                weekRow.addView(cell, clp);
            }
            bodyContainer.addView(weekRow, wlp);
        }

        // Day detail section
        List<LocketBulkSaveManager.MomentItem> dayMoments = byDate.get(selectedDay);
        TextView dayHdr = new TextView(hostActivity);
        dayHdr.setText(LocketI18n.tr(
                "Ngày " + selectedDay + " • " + (dayMoments != null ? dayMoments.size() : 0) + " khoảnh khắc",
                "Date " + selectedDay + " • " + (dayMoments != null ? dayMoments.size() : 0) + " moments"
        ));
        dayHdr.setTextColor(LocketTheme.COLOR_GOLD);
        dayHdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        dayHdr.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams dhlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dhlp.topMargin = theme.dp(10);
        dhlp.bottomMargin = theme.dp(8);
        bodyContainer.addView(dayHdr, dhlp);

        if (dayMoments == null || dayMoments.isEmpty()) {
            TextView empty = new TextView(hostActivity);
            empty.setText(LocketI18n.tr("Không có khoảnh khắc nào trong ngày này.", "No moments recorded on this date."));
            empty.setTextColor(LocketTheme.COLOR_WHITE_50);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            bodyContainer.addView(empty);
            return;
        }
        SimpleDateFormat tf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        for (int i = 0; i < Math.min(25, dayMoments.size()); i++) {
            final LocketBulkSaveManager.MomentItem m = dayMoments.get(i);
            final String author = resolveAuthorDisplay(m.authorUid);
            LinearLayout row = buildMomentRowCard(
                    author + "  •  " + tf.format(new Date(m.timestampMs)) + (m.isVideo() ? " 🎬" : " 📷"),
                    m.caption.isEmpty() ? LocketI18n.tr("(Không có chú thích)", "(No caption)") : m.caption,
                    LocketFavoritesStore.isFavorite(m.uid) ? LocketI18n.tr("★ Đã ghim", "★ Pinned") : LocketI18n.tr("☆ Ghim", "☆ Pin"),
                    LocketFavoritesStore.isFavorite(m.uid),
                    () -> {
                        boolean pinned = LocketFavoritesStore.toggleFavorite(hostActivity, m, author);
                        Toast.makeText(hostActivity,
                                pinned ? LocketI18n.tr("Đã ghim vào Album Yêu Thích ★", "Pinned to Favorites ★")
                                        : LocketI18n.tr("Đã bỏ ghim", "Unpinned"),
                                Toast.LENGTH_SHORT).show();
                        renderActiveTab();
                    }
            );
            bodyContainer.addView(row);
        }
    }

    private void renderFavoritesTab() {
        EditText search = new EditText(hostActivity);
        search.setText(favQuery);
        search.setHint(LocketI18n.tr("🔍 Tìm theo tên bạn bè hoặc chú thích...", "🔍 Search by friend name or caption..."));
        search.setTextColor(LocketTheme.COLOR_WHITE);
        search.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        search.setSingleLine(true);
        search.setPadding(theme.dp(14), theme.dp(10), theme.dp(14), theme.dp(10));
        GradientDrawable sbg = new GradientDrawable();
        sbg.setColor(0xFF1F1E24);
        sbg.setCornerRadius(theme.dp(12));
        sbg.setStroke(theme.dp(1), 0x26FFFFFF);
        search.setBackground(sbg);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.bottomMargin = theme.dp(10);
        bodyContainer.addView(search, slp);

        LinearLayout listBox = new LinearLayout(hostActivity);
        listBox.setOrientation(LinearLayout.VERTICAL);
        bodyContainer.addView(listBox);

        Runnable populate = () -> {
            listBox.removeAllViews();
            List<LocketFavoritesStore.FavoriteItem> favs = LocketFavoritesStore.listFavorites(hostActivity, favQuery);
            if (favs.isEmpty()) {
                TextView empty = new TextView(hostActivity);
                empty.setText(LocketI18n.tr(
                        "Chưa có khoảnh khắc nào được ghim ★.\nChuyển sang tab '📅 Lịch tháng', chọn 1 ngày bất kỳ rồi bấm '☆ Ghim' để lưu vĩnh viễn tại đây!",
                        "No pinned ★ Favorites yet.\nOpen the '📅 Calendar' tab, pick any day, and tap '☆ Pin' to archive it offline here!"
                ));
                empty.setTextColor(LocketTheme.COLOR_WHITE_60);
                empty.setGravity(Gravity.CENTER);
                empty.setPadding(theme.dp(12), theme.dp(32), theme.dp(12), theme.dp(32));
                listBox.addView(empty);
                return;
            }
            SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            for (final LocketFavoritesStore.FavoriteItem fav : favs) {
                LinearLayout card = buildMomentRowCard(
                        "★ " + (fav.authorName.isEmpty() ? fav.authorUid : fav.authorName) + " • " + df.format(new Date(fav.timestampMs)),
                        fav.caption.isEmpty() ? LocketI18n.tr("(Ảnh đã lưu ngoại tuyến)", "(Offline archived memory)") : fav.caption,
                        LocketI18n.tr("💾 Lưu", "💾 Save"),
                        true,
                        () -> LocketFavoritesStore.exportFavoriteToGalleryAsync(
                                hostActivity,
                                fav,
                                () -> Toast.makeText(hostActivity,
                                        LocketI18n.tr("Đang xuất vào thư viện...", "Exporting to gallery..."),
                                        Toast.LENGTH_SHORT).show(),
                                (saved, err) -> hostActivity.runOnUiThread(() -> {
                                    if (err == null && saved != null) {
                                        Toast.makeText(hostActivity,
                                                LocketI18n.tr("Đã lưu: " + saved, "Saved: " + saved),
                                                Toast.LENGTH_SHORT).show();
                                    } else {
                                        String msg = err != null && err.getMessage() != null ? err.getMessage() : "";
                                        Toast.makeText(hostActivity,
                                                LocketI18n.tr("Xuất thất bại: ", "Export failed: ") + msg,
                                                Toast.LENGTH_SHORT).show();
                                    }
                                })
                        )
                );
                card.setOnLongClickListener(v -> {
                    LocketFavoritesStore.removeFavorite(hostActivity, fav.uid);
                    Toast.makeText(hostActivity, LocketI18n.tr("Đã bỏ ghim khỏi Yêu thích", "Removed from Favorites"), Toast.LENGTH_SHORT).show();
                    renderActiveTab();
                    return true;
                });
                listBox.addView(card);
            }
        };
        populate.run();
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                favQuery = s.toString();
                populate.run();
            }
        });
    }

    private void renderStreakTab() {
        String ownUid = LocketBulkSaveManager.getCurrentAuthUid();
        LocketStreakGuard.StreakStatus status = LocketStreakGuard.computeStreakStatus(
                allMoments, LocalDate.now(), ZoneId.systemDefault(), ownUid);

        LinearLayout hero = new LinearLayout(hostActivity);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(theme.dp(18), theme.dp(18), theme.dp(18), theme.dp(18));
        GradientDrawable hbg = new GradientDrawable();
        hbg.setColor(0xFF1F1D24);
        hbg.setCornerRadius(theme.dp(18));
        hbg.setStroke(theme.dp(1), 0x44FFB800);
        hero.setBackground(hbg);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.bottomMargin = theme.dp(14);

        TextView big = new TextView(hostActivity);
        big.setText("🔥 " + status.currentStreakDays + " " + LocketI18n.tr("Ngày Liên Tiếp", "Day Streak"));
        big.setTextColor(LocketTheme.COLOR_GOLD);
        big.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        big.setTypeface(Typeface.DEFAULT_BOLD);
        hero.addView(big);

        TextView sub = new TextView(hostActivity);
        sub.setText(status.postedToday
                ? LocketI18n.tr("✅ An toàn! Hôm nay đã có " + status.todayMomentsCount + " khoảnh khắc.",
                "✅ Safe! " + status.todayMomentsCount + " moment(s) recorded today.")
                : LocketI18n.tr("⚠️ Chưa thấy ảnh hôm nay — chụp 1 tấm trước 00:00 để giữ chuỗi!",
                "⚠️ No moment recorded today yet — snap one before midnight!"));
        sub.setTextColor(status.postedToday ? 0xFF5CE08A : 0xFFFFB800);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = theme.dp(6);
        hero.addView(sub, slp);
        bodyContainer.addView(hero, hlp);

        // Toggle & hour picker
        boolean enabled = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.STREAK_GUARD_ENABLED);
        int hour = LocketPatchesSettings.getOptionInt(LocketPatchOption.STREAK_GUARD_HOUR);

        TextView toggleBtn = buildActionBtn(
                enabled ? LocketI18n.tr("🔔 Nhắc Giữ Chuỗi Hằng Ngày: ĐANG BẬT", "🔔 Daily Streak Guard: ENABLED")
                        : LocketI18n.tr("🔕 Nhắc Giữ Chuỗi Hằng Ngày: ĐANG TẮT (Chạm để bật)", "🔕 Daily Streak Guard: OFF (Tap to enable)"),
                enabled ? 0x3334C759 : 0xFF28262E,
                enabled ? 0xFF5CE08A : LocketTheme.COLOR_WHITE
        );
        toggleBtn.setOnClickListener(v -> {
            LocketPatchesSettings.setOptionBoolean(hostActivity, LocketPatchOption.STREAK_GUARD_ENABLED, !enabled);
            LocketStreakGuard.scheduleNextDailyReminder(hostActivity);
            renderActiveTab();
        });
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.bottomMargin = theme.dp(12);
        bodyContainer.addView(toggleBtn, tlp);

        TextView hrLbl = new TextView(hostActivity);
        hrLbl.setText(LocketI18n.tr("GIỜ NHẮC BUỔI TỐI", "EVENING REMINDER HOUR"));
        hrLbl.setTextColor(LocketTheme.COLOR_WHITE_50);
        hrLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        hrLbl.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams hrlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hrlp.bottomMargin = theme.dp(6);
        bodyContainer.addView(hrLbl, hrlp);

        LinearLayout hrRow = new LinearLayout(hostActivity);
        hrRow.setOrientation(LinearLayout.HORIZONTAL);
        int[] hours = {18, 19, 20, 21, 22, 23};
        for (int i = 0; i < hours.length; i++) {
            final int h = hours[i];
            TextView ch = buildChip(h + "h");
            ch.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            ch.setPadding(theme.dp(4), theme.dp(9), theme.dp(4), theme.dp(9));
            styleChip(ch, h == hour);
            ch.setOnClickListener(v -> {
                LocketPatchesSettings.setOptionInt(hostActivity, LocketPatchOption.STREAK_GUARD_HOUR, h);
                LocketStreakGuard.scheduleNextDailyReminder(hostActivity);
                renderActiveTab();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lp.leftMargin = theme.dp(5);
            hrRow.addView(ch, lp);
        }
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = theme.dp(16);
        bodyContainer.addView(hrRow, rlp);

        TextView testBtn = buildActionBtn(
                LocketI18n.tr("🔔 Gửi thử thông báo nhắc chuỗi ngay", "🔔 Send Test Streak Notification Now"),
                LocketTheme.COLOR_GOLD, 0xFF14120B);
        testBtn.setOnClickListener(v -> {
            boolean ok = LocketStreakGuard.sendTestReminderNow(hostActivity, status.currentStreakDays);
            Toast.makeText(hostActivity,
                    ok ? LocketI18n.tr("Đã bắn thông báo nhắc chuỗi lên thanh trạng thái!", "Sent local Streak Guard notification!")
                            : LocketI18n.tr("Hãy cấp quyền Thông báo cho Locket trong Cài đặt máy!", "Please grant Notification permission to Locket!"),
                    Toast.LENGTH_SHORT).show();
        });
        bodyContainer.addView(testBtn);
    }

    private LinearLayout buildMomentRowCard(String titleText, String subText, String btnText,
                                            boolean goldBtn, Runnable onBtnClick) {
        LinearLayout card = new LinearLayout(hostActivity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(theme.dp(12), theme.dp(10), theme.dp(10), theme.dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF1D1C22);
        bg.setCornerRadius(theme.dp(13));
        bg.setStroke(theme.dp(1), 0x1EFFFFFF);
        card.setBackground(bg);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = theme.dp(8);
        card.setLayoutParams(clp);

        LinearLayout left = new LinearLayout(hostActivity);
        left.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(hostActivity);
        t.setText(titleText);
        t.setTextColor(LocketTheme.COLOR_WHITE);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setSingleLine(true);
        left.addView(t);

        TextView s = new TextView(hostActivity);
        s.setText(subText);
        s.setTextColor(LocketTheme.COLOR_WHITE_60);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        s.setMaxLines(2);
        left.addView(s);
        card.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView btn = new TextView(hostActivity);
        btn.setText(btnText);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setPadding(theme.dp(10), theme.dp(7), theme.dp(10), theme.dp(7));
        GradientDrawable bbg = new GradientDrawable();
        bbg.setCornerRadius(theme.dp(10));
        bbg.setColor(goldBtn ? 0x33FFB800 : 0xFF2A2832);
        bbg.setStroke(theme.dp(1), goldBtn ? LocketTheme.COLOR_GOLD : 0x33FFFFFF);
        btn.setBackground(bbg);
        btn.setTextColor(goldBtn ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE);
        btn.setOnClickListener(v -> onBtnClick.run());
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.leftMargin = theme.dp(8);
        card.addView(btn, blp);
        return card;
    }

    private int countMomentsInMonth(YearMonth ym) {
        int sum = 0;
        for (Map.Entry<LocalDate, List<LocketBulkSaveManager.MomentItem>> e : byDate.entrySet()) {
            if (YearMonth.from(e.getKey()).equals(ym)) {
                sum += e.getValue().size();
            }
        }
        return sum;
    }

    private static int heatmapColor(int count) {
        if (count <= 0) return 0xFF1D1C22;
        if (count == 1) return 0xFF523C0E;
        if (count == 2) return 0xFF8C650D;
        if (count <= 4) return 0xFFD69A00;
        return 0xFFFFB800;
    }

    private String resolveAuthorDisplay(String uid) {
        if (uid == null || uid.isEmpty()) return LocketI18n.tr("Bạn", "You");
        String ownUid = LocketBulkSaveManager.getCurrentAuthUid();
        if (ownUid != null && !ownUid.isEmpty() && uid.equals(ownUid)) {
            return LocketI18n.tr("Bạn", "You");
        }
        for (LocketFriendMuteStore.FriendEntry fe : LocketFriendMuteStore.getAllFriends(hostActivity)) {
            if (uid.equals(fe.uid)) {
                if (fe.name != null && !fe.name.isEmpty() && !"null".equalsIgnoreCase(fe.name)) {
                    return fe.name;
                }
                if (fe.username != null && !fe.username.isEmpty() && !"null".equalsIgnoreCase(fe.username)) {
                    return "@" + fe.username;
                }
            }
        }
        return uid.length() > 10 ? uid.substring(0, 10) : uid;
    }

    private TextView buildChip(String text) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(theme.dp(8), theme.dp(10), theme.dp(8), theme.dp(10));
        tv.setSingleLine(true);
        return tv;
    }

    private void styleChip(TextView chip, boolean active) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(theme.dp(12));
        bg.setColor(active ? 0x33FFB800 : 0xFF1F1E24);
        bg.setStroke(theme.dp(active ? 2 : 1), active ? LocketTheme.COLOR_GOLD : 0x26FFFFFF);
        chip.setBackground(bg);
        chip.setTextColor(active ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE);
    }

    private TextView buildActionBtn(String text, int bgColor, int fgColor) {
        TextView btn = new TextView(hostActivity);
        btn.setText(text);
        btn.setGravity(Gravity.CENTER);
        btn.setTextColor(fgColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setPadding(theme.dp(14), theme.dp(13), theme.dp(14), theme.dp(13));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(theme.dp(14));
        btn.setBackground(bg);
        return btn;
    }
}
