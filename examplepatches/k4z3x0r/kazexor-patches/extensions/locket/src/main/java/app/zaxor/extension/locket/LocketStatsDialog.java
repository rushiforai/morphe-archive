/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketStatsDialog.java
// Java / Android API 26+ / Offline Locket Wrapped & Activity Analytics dashboard + Share Card exporter

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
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

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

/**
 * 100% local, zero-network Locket Wrapped analytics dashboard backed by {@link LocketBulkSaveManager}'s
 * indexed moments and {@link LocketFriendMuteStore}'s friend directory. Also exports a crisp
 * 1080×1080 dark-gold Wrapped summary card straight into {@code DCIM/Locket} for 1-tap sharing!
 */
final class LocketStatsDialog extends Dialog {

    static final class FriendStat {
        final String uid;
        final String displayName;
        final int count;

        FriendStat(String uid, String displayName, int count) {
            this.uid = uid;
            this.displayName = displayName;
            this.count = count;
        }
    }

    static final class WrappedSummary {
        final int totalMoments;
        final int photoCount;
        final int videoCount;
        final int sentByMe;
        final int receivedFromFriends;
        final int activeDays;
        final int longestStreakDays;
        final int peakHour;
        final int[] timeOfDayBuckets; // [morning 6-11, afternoon 12-17, evening 18-22, night 23-5]
        final List<FriendStat> topFriends;

        WrappedSummary(
                int totalMoments,
                int photoCount,
                int videoCount,
                int sentByMe,
                int receivedFromFriends,
                int activeDays,
                int longestStreakDays,
                int peakHour,
                int[] timeOfDayBuckets,
                List<FriendStat> topFriends
        ) {
            this.totalMoments = totalMoments;
            this.photoCount = photoCount;
            this.videoCount = videoCount;
            this.sentByMe = sentByMe;
            this.receivedFromFriends = receivedFromFriends;
            this.activeDays = activeDays;
            this.longestStreakDays = longestStreakDays;
            this.peakHour = peakHour;
            this.timeOfDayBuckets = timeOfDayBuckets;
            this.topFriends = topFriends;
        }
    }

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private LinearLayout bodyContainer;
    private WrappedSummary currentSummary;
    private boolean initialLoadTriggered;

    LocketStatsDialog(Activity activity, LocketTheme theme) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.ui = new LocketSheetComponents(theme);
        LocketFriendMuteStore.init(activity);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
        renderStats();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, false);
        if (!initialLoadTriggered) {
            initialLoadTriggered = true;
            // Trigger a fresh background moment index sync after window attaches.
            LocketBulkSaveManager.requestMomentIndexFromJs((total, mine, friends, authors) ->
                    hostActivity.runOnUiThread(() -> {
                        if (isShowing()) {
                            renderStats();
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
        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setBackgroundColor(LocketTheme.COLOR_BACKDROP);
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        sheetLp.gravity = Gravity.BOTTOM;
        sheetLp.topMargin = theme.dp(68);
        sheet.setLayoutParams(sheetLp);

        backdrop.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottomInset = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                    ? insets.getInsets(WindowInsets.Type.systemBars()).bottom
                    : legacyBottomInset(insets);
            sheet.setPadding(0, 0, 0, bottomInset);
            return insets;
        });

        sheet.addView(ui.buildGrabber());

        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(8), theme.dp(16), theme.dp(8));

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("Locket Wrapped • Thống kê", "Locket Wrapped • Analytics"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(theme.fontBold);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);

        View closeBtn = ui.buildIconBadge(
                "ic_close_v2", LocketTheme.COLOR_WHITE, LocketTheme.COLOR_WHITE_08, theme.dp(32), theme.dp(15));
        closeBtn.setOnClickListener(v -> dismiss());
        header.addView(closeBtn);
        sheet.addView(header);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setVerticalScrollBarEnabled(false);

        bodyContainer = new LinearLayout(hostActivity);
        bodyContainer.setOrientation(LinearLayout.VERTICAL);
        bodyContainer.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(28));

        scroll.addView(bodyContainer);
        sheet.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        backdrop.addView(sheet);
        setContentView(backdrop);
    }

    private void renderStats() {
        bodyContainer.removeAllViews();
        List<LocketBulkSaveManager.MomentItem> moments = LocketBulkSaveManager.getIndexedMomentsSnapshot();
        String selfUid = LocketBulkSaveManager.getCurrentAuthUid();
        currentSummary = computeSummary(moments, selfUid);

        // Hero KPI 2x2 grid
        LinearLayout kpiCard = ui.buildCard();
        kpiCard.setPadding(theme.dp(12), theme.dp(12), theme.dp(12), theme.dp(12));

        LinearLayout row1 = new LinearLayout(hostActivity);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.addView(buildKpiBox(
                String.valueOf(currentSummary.totalMoments),
                LocketI18n.tr("Tổng khoảnh khắc", "Total Moments"),
                LocketTheme.COLOR_GOLD
        ), kpiLp(true));
        row1.addView(buildKpiBox(
                currentSummary.longestStreakDays + LocketI18n.tr(" ngày", "d"),
                LocketI18n.tr("Chuỗi dài nhất", "Longest Streak"),
                LocketTheme.COLOR_LIVE_TEXT
        ), kpiLp(false));
        kpiCard.addView(row1);

        LinearLayout row2 = new LinearLayout(hostActivity);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r2Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r2Lp.topMargin = theme.dp(8);
        row2.addView(buildKpiBox(
                currentSummary.photoCount + " / " + currentSummary.videoCount,
                LocketI18n.tr("Ảnh / Video", "Photos / Videos"),
                LocketTheme.COLOR_WHITE
        ), kpiLp(true));
        row2.addView(buildKpiBox(
                formatPeakHour(currentSummary.peakHour),
                LocketI18n.tr("Giờ hoạt động đỉnh", "Peak Hour"),
                LocketTheme.COLOR_GOLD_LIGHT
        ), kpiLp(false));
        kpiCard.addView(row2, r2Lp);

        TextView splitLine = new TextView(hostActivity);
        splitLine.setText(LocketI18n.tr(
                "Bạn gửi: " + currentSummary.sentByMe + "  •  Nhận từ bạn bè: " + currentSummary.receivedFromFriends
                        + "  •  Ngày hoạt động: " + currentSummary.activeDays,
                "Sent by you: " + currentSummary.sentByMe + "  •  From friends: " + currentSummary.receivedFromFriends
                        + "  •  Active days: " + currentSummary.activeDays
        ));
        splitLine.setTextColor(LocketTheme.COLOR_WHITE_60);
        splitLine.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        splitLine.setTypeface(theme.fontMedium);
        splitLine.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        spLp.topMargin = theme.dp(10);
        kpiCard.addView(splitLine, spLp);

        bodyContainer.addView(kpiCard);

        // Top Friends leaderboard
        LinearLayout lbCard = ui.buildCard();
        lbCard.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));
        if (currentSummary.topFriends.isEmpty()) {
            TextView empty = new TextView(hostActivity);
            empty.setText(LocketI18n.tr(
                    "Đang đồng bộ khoảnh khắc... Hãy mở Lịch sử Locket để tải thêm ảnh cũ rồi quay lại xem BXH bạn thân!",
                    "Syncing moments... Scroll Locket History to load older moments, then view your Best Friends leaderboard!"
            ));
            empty.setTextColor(LocketTheme.COLOR_WHITE_60);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            empty.setTypeface(theme.fontMedium);
            lbCard.addView(empty);
        } else {
            int maxCount = Math.max(1, currentSummary.topFriends.get(0).count);
            for (int i = 0; i < currentSummary.topFriends.size(); i++) {
                FriendStat fs = currentSummary.topFriends.get(i);
                lbCard.addView(buildLeaderboardRow(i + 1, fs, maxCount));
            }
        }
        ui.addSection(bodyContainer, LocketI18n.tr("TOP BẠN THÂN TƯƠNG TÁC", "TOP FRIENDS LEADERBOARD"), lbCard);

        // Export Wrapped Card CTA
        TextView exportBtn = new TextView(hostActivity);
        exportBtn.setText(LocketI18n.tr("Xuất thẻ Locket Wrapped 1080×1080 ra Thư viện", "Export 1080×1080 Wrapped Card to Gallery"));
        exportBtn.setTextColor(0xFF121212);
        exportBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        exportBtn.setTypeface(theme.fontBold);
        exportBtn.setGravity(Gravity.CENTER);
        exportBtn.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(LocketTheme.COLOR_GOLD);
        btnBg.setCornerRadius(theme.dp(14));
        exportBtn.setBackground(btnBg);
        exportBtn.setOnClickListener(v -> exportWrappedCardAsync());
        LinearLayout.LayoutParams exLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        exLp.topMargin = theme.dp(16);
        bodyContainer.addView(exportBtn, exLp);
    }

    private LinearLayout.LayoutParams kpiLp(boolean left) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (left) lp.rightMargin = theme.dp(8);
        return lp;
    }

    private View buildKpiBox(String value, String label, int accentColor) {
        LinearLayout box = new LinearLayout(hostActivity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(theme.dp(10), theme.dp(12), theme.dp(10), theme.dp(12));
        box.setBackground(theme.buildSubCardBackground());

        TextView vText = new TextView(hostActivity);
        vText.setText(value);
        vText.setTextColor(accentColor);
        vText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        vText.setTypeface(theme.fontBold);
        box.addView(vText);

        TextView lText = new TextView(hostActivity);
        lText.setText(label);
        lText.setTextColor(LocketTheme.COLOR_WHITE_60);
        lText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        lText.setTypeface(theme.fontMedium);
        lText.setPadding(0, theme.dp(3), 0, 0);
        box.addView(lText);
        return box;
    }

    private View buildLeaderboardRow(int rank, FriendStat fs, int maxCount) {
        LinearLayout wrap = new LinearLayout(hostActivity);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(0, theme.dp(5), 0, theme.dp(5));

        LinearLayout top = new LinearLayout(hostActivity);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView rankView = new TextView(hostActivity);
        rankView.setText("#" + rank);
        rankView.setTextColor(rank == 1 ? LocketTheme.COLOR_GOLD : (rank == 2 ? 0xFFD9DCE0 : (rank == 3 ? 0xFFCD7F32 : LocketTheme.COLOR_WHITE_50)));
        rankView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        rankView.setTypeface(theme.fontBold);
        rankView.setWidth(theme.dp(32));
        top.addView(rankView);

        TextView nameView = new TextView(hostActivity);
        nameView.setText(fs.displayName);
        nameView.setTextColor(LocketTheme.COLOR_WHITE);
        nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        nameView.setTypeface(theme.fontSemibold);
        top.addView(nameView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView countView = new TextView(hostActivity);
        countView.setText(fs.count + LocketI18n.tr(" ảnh", " posts"));
        countView.setTextColor(LocketTheme.COLOR_GOLD);
        countView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        countView.setTypeface(theme.fontBold);
        top.addView(countView);
        wrap.addView(top);

        // Progress bar
        FrameLayout track = new FrameLayout(hostActivity);
        GradientDrawable trackBg = new GradientDrawable();
        trackBg.setColor(LocketTheme.COLOR_WHITE_08);
        trackBg.setCornerRadius(theme.dp(4));
        track.setBackground(trackBg);

        View fill = new View(hostActivity);
        GradientDrawable fillBg = new GradientDrawable();
        fillBg.setColor(rank == 1 ? LocketTheme.COLOR_GOLD : 0xCCFFB800);
        fillBg.setCornerRadius(theme.dp(4));
        fill.setBackground(fillBg);

        float ratio = Math.max(0.08f, Math.min(1f, fs.count / (float) maxCount));
        LinearLayout barRow = new LinearLayout(hostActivity);
        barRow.setOrientation(LinearLayout.HORIZONTAL);
        barRow.addView(fill, new LinearLayout.LayoutParams(0, theme.dp(6), ratio));
        if (ratio < 1f) {
            barRow.addView(new View(hostActivity), new LinearLayout.LayoutParams(0, theme.dp(6), 1f - ratio));
        }
        track.addView(barRow);

        LinearLayout.LayoutParams trLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, theme.dp(6));
        trLp.topMargin = theme.dp(5);
        trLp.leftMargin = theme.dp(32);
        wrap.addView(track, trLp);
        return wrap;
    }

    static String formatPeakHour(int peakHour) {
        return peakHour < 0 ? "--:--" : String.format(Locale.US, "%02d:00", peakHour);
    }

    /** Pure-JVM analytics computation (unit-tested directly without Android framework). */
    static WrappedSummary computeSummary(List<LocketBulkSaveManager.MomentItem> moments, String selfUid) {
        int total = 0;
        int photos = 0;
        int videos = 0;
        int sentByMe = 0;
        int received = 0;
        int[] hourCounts = new int[24];
        int[] buckets = new int[4];
        TreeSet<Long> activeDayEpochs = new TreeSet<>();
        Map<String, Integer> friendCounts = new HashMap<>();

        Calendar cal = Calendar.getInstance();
        if (moments != null) {
            for (LocketBulkSaveManager.MomentItem m : moments) {
                if (m == null) continue;
                total++;
                if (m.isVideo()) videos++; else photos++;
                boolean mine = selfUid != null && !selfUid.isEmpty() && selfUid.equals(m.authorUid);
                if (mine) {
                    sentByMe++;
                } else {
                    received++;
                    if (m.authorUid != null && !m.authorUid.isEmpty()) {
                        Integer cur = friendCounts.get(m.authorUid);
                        friendCounts.put(m.authorUid, cur == null ? 1 : cur + 1);
                    }
                }
                if (m.timestampMs > 0L) {
                    cal.setTimeInMillis(m.timestampMs);
                    int h = cal.get(Calendar.HOUR_OF_DAY);
                    hourCounts[h]++;
                    if (h >= 6 && h <= 11) buckets[0]++;
                    else if (h >= 12 && h <= 17) buckets[1]++;
                    else if (h >= 18 && h <= 22) buckets[2]++;
                    else buckets[3]++;

                    LocalDate localDay = LocalDate.of(
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH) + 1,
                            cal.get(Calendar.DAY_OF_MONTH)
                    );
                    activeDayEpochs.add(localDay.toEpochDay());
                }
            }
        }

        int peakHour = -1;
        int maxHourCount = 0;
        for (int h = 0; h < 24; h++) {
            if (hourCounts[h] > maxHourCount) {
                maxHourCount = hourCounts[h];
                peakHour = h;
            }
        }

        int longestStreak = 0;
        int currentStreak = 0;
        long prevDay = Long.MIN_VALUE;
        for (Long day : activeDayEpochs) {
            if (prevDay != Long.MIN_VALUE && day == prevDay + 1L) {
                currentStreak++;
            } else {
                currentStreak = 1;
            }
            if (currentStreak > longestStreak) {
                longestStreak = currentStreak;
            }
            prevDay = day;
        }

        List<FriendStat> leaderboard = new ArrayList<>();
        for (Map.Entry<String, Integer> e : friendCounts.entrySet()) {
            String name = LocketFriendMuteStore.resolveDisplayName(null, e.getKey());
            if (name == null || name.isEmpty()) {
                name = e.getKey().length() > 10 ? e.getKey().substring(0, 10) : e.getKey();
            }
            leaderboard.add(new FriendStat(e.getKey(), name, e.getValue()));
        }
        Collections.sort(leaderboard, new Comparator<FriendStat>() {
            @Override
            public int compare(FriendStat a, FriendStat b) {
                return Integer.compare(b.count, a.count);
            }
        });
        if (leaderboard.size() > 10) {
            leaderboard = new ArrayList<>(leaderboard.subList(0, 10));
        }

        return new WrappedSummary(
                total,
                photos,
                videos,
                sentByMe,
                received,
                activeDayEpochs.size(),
                longestStreak,
                peakHour,
                buckets,
                leaderboard
        );
    }

    private void exportWrappedCardAsync() {
        final WrappedSummary snap = currentSummary;
        if (snap == null) return;
        new Thread(() -> {
            Bitmap card = renderWrappedCardBitmap(snap);
            try {
                boolean ok = savePngToGallery(card);
                hostActivity.runOnUiThread(() -> Toast.makeText(
                        hostActivity,
                        ok
                                ? LocketI18n.tr("Đã lưu thẻ Locket Wrapped vào DCIM/Locket!", "Saved Locket Wrapped card to DCIM/Locket!")
                                : LocketI18n.tr("Không thể lưu thẻ Wrapped.", "Failed to save Wrapped card."),
                        Toast.LENGTH_LONG
                ).show());
            } catch (Throwable t) {
                LocketPatchesLogger.warn("Wrapped", "Export failed: " + t.getMessage());
            } finally {
                if (!card.isRecycled()) card.recycle();
            }
        }, "LocketWrappedExport").start();
    }

    /** Renders a sleek 1080×1080 dark-gold Locket Wrapped card ready to post directly on Locket. */
    private Bitmap renderWrappedCardBitmap(WrappedSummary s) {
        int size = 1080;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setShader(new LinearGradient(
                0f, 0f, size, size,
                new int[]{0xFF0A0A0D, 0xFF1A1408, 0xFF0A0A0D},
                new float[]{0f, 0.52f, 1f},
                Shader.TileMode.CLAMP
        ));
        c.drawRect(0f, 0f, size, size, bgPaint);

        Paint goldBorder = new Paint(Paint.ANTI_ALIAS_FLAG);
        goldBorder.setStyle(Paint.Style.STROKE);
        goldBorder.setStrokeWidth(4f);
        goldBorder.setColor(0x66FFB800);
        c.drawRoundRect(new RectF(36f, 36f, size - 36f, size - 36f), 42f, 42f, goldBorder);

        Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        titlePaint.setColor(0xFFFFB800);
        titlePaint.setTextSize(56f);
        titlePaint.setTextAlign(Paint.Align.CENTER);
        c.drawText("LOCKET WRAPPED", size * 0.5f, 138f, titlePaint);

        Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        subPaint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        subPaint.setColor(0xAAFFFFFF);
        subPaint.setTextSize(26f);
        subPaint.setTextAlign(Paint.Align.CENTER);
        c.drawText(
                s.totalMoments + " MOMENTS  •  " + s.longestStreakDays + "D STREAK  •  PEAK "
                        + formatPeakHour(s.peakHour),
                size * 0.5f, 194f, subPaint
        );

        // Top 5 friends bars
        Paint cardFill = new Paint(Paint.ANTI_ALIAS_FLAG);
        cardFill.setColor(0x22FFFFFF);
        c.drawRoundRect(new RectF(76f, 250f, size - 76f, 890f), 28f, 28f, cardFill);

        Paint hdrPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        hdrPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        hdrPaint.setColor(0xFFFFFFFF);
        hdrPaint.setTextSize(34f);
        c.drawText("TOP FRIENDS", 116f, 316f, hdrPaint);

        int max = s.topFriends.isEmpty() ? 1 : Math.max(1, s.topFriends.get(0).count);
        int showCount = Math.min(5, s.topFriends.size());
        Paint rowName = new Paint(Paint.ANTI_ALIAS_FLAG);
        rowName.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        rowName.setColor(0xFFFFFFFF);
        rowName.setTextSize(30f);

        Paint rowVal = new Paint(Paint.ANTI_ALIAS_FLAG);
        rowVal.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        rowVal.setColor(0xFFFFB800);
        rowVal.setTextSize(28f);
        rowVal.setTextAlign(Paint.Align.RIGHT);

        Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        barPaint.setColor(0xFFFFB800);

        for (int i = 0; i < showCount; i++) {
            FriendStat fs = s.topFriends.get(i);
            float y = 390f + i * 96f;
            c.drawText("#" + (i + 1) + "  " + fs.displayName, 116f, y, rowName);
            c.drawText(String.valueOf(fs.count), size - 116f, y, rowVal);
            float barMaxW = size - 232f;
            float barW = Math.max(40f, barMaxW * (fs.count / (float) max));
            c.drawRoundRect(new RectF(116f, y + 18f, 116f + barW, y + 36f), 9f, 9f, barPaint);
        }

        Paint footPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        footPaint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        footPaint.setColor(0x88FFFFFF);
        footPaint.setTextSize(24f);
        footPaint.setTextAlign(Paint.Align.CENTER);
        c.drawText("LOCKET Aurora • KAZEXOR PATCHES", size * 0.5f, 972f, footPaint);
        return bmp;
    }

    private boolean savePngToGallery(Bitmap bmp) throws IOException {
        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        String name = "Locket_Wrapped_" + ts + ".png";
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver cr = hostActivity.getContentResolver();
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Images.Media.DISPLAY_NAME, name);
            cv.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_DCIM + "/Locket");
            cv.put(MediaStore.Images.Media.IS_PENDING, 1);
            Uri uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) {
                cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Locket");
                uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            }
            if (uri == null) return false;
            try (OutputStream out = cr.openOutputStream(uri)) {
                if (out == null || !bmp.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                    cr.delete(uri, null, null);
                    return false;
                }
            } catch (IOException | RuntimeException ex) {
                cr.delete(uri, null, null);
                throw ex;
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.Images.Media.IS_PENDING, 0);
            cr.update(uri, done, null, null);
            return true;
        }
        @SuppressWarnings("deprecation")
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM), "Locket");
        if (!dir.exists() && !dir.mkdirs()) return false;
        File outFile = new File(dir, name);
        try (FileOutputStream fos = new FileOutputStream(outFile)) {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
        }
        MediaScannerConnection.scanFile(hostActivity, new String[]{outFile.getAbsolutePath()}, new String[]{"image/png"}, null);
        return true;
    }

    @SuppressWarnings("deprecation")
    private static int legacyBottomInset(WindowInsets insets) {
        return insets.getSystemWindowInsetBottom();
    }
}
