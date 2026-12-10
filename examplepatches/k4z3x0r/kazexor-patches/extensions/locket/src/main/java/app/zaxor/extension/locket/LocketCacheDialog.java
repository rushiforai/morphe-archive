/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketCacheDialog.java
// Java / Android API 26+ / Locket-styled bottom sheet for live cache storage breakdown & safe cleanup

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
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

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Interactive Locket-native bottom sheet inspecting live disk usage across Glide image caches,
 * video caches, camera temp snapshots, and HTTP caches with 1-tap safe cleanup.
 */
final class LocketCacheDialog extends Dialog {

    private static final ExecutorService CACHE_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketCacheIO");
        t.setDaemon(true);
        return t;
    });

    private final Activity hostActivity;
    private final Context appContext;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private final Runnable onChanged;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final AtomicBoolean busy = new AtomicBoolean(false);

    private TextView totalSummaryView;
    private TextView imageSizeView;
    private TextView videoSizeView;
    private TextView tempSizeView;
    private TextView otherSizeView;
    private boolean initialLoadTriggered;

    LocketCacheDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.appContext = activity.getApplicationContext();
        this.theme = theme;
        this.ui = new LocketSheetComponents(theme);
        this.onChanged = onChanged;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, false);
        if (!initialLoadTriggered) {
            initialLoadTriggered = true;
            refreshAsync();
        }
    }

    @Override
    public void dismiss() {
        mainHandler.removeCallbacksAndMessages(null);
        LocketPatchesEntry.unregisterDialog(this);
        super.dismiss();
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
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sheetLp.gravity = Gravity.BOTTOM;
        sheetLp.topMargin = theme.dp(96);
        sheet.setLayoutParams(sheetLp);

        backdrop.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottomInset;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                bottomInset = insets.getInsets(WindowInsets.Type.systemBars()).bottom;
            } else {
                bottomInset = legacyBottomInset(insets);
            }
            sheet.setPadding(0, 0, 0, bottomInset);
            return insets;
        });

        sheet.addView(ui.buildGrabber());

        // Header
        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(8), theme.dp(16), theme.dp(10));

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("Quản lý bộ nhớ đệm", "Storage & cache manager"));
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

        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(28));

        // Summary banner
        LinearLayout summaryCard = ui.buildCard();
        summaryCard.setPadding(theme.dp(16), theme.dp(14), theme.dp(16), theme.dp(14));
        totalSummaryView = new TextView(hostActivity);
        totalSummaryView.setText(LocketI18n.tr("Đang quét dung lượng bộ nhớ đệm...", "Scanning cache storage..."));
        totalSummaryView.setTextColor(LocketTheme.COLOR_GOLD);
        totalSummaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        totalSummaryView.setTypeface(theme.fontBold);
        summaryCard.addView(totalSummaryView);

        TextView safeNote = new TextView(hostActivity);
        safeNote.setText(LocketI18n.tr(
                "An toàn 100%: chỉ xóa ảnh đệm, video tạm và tệp rác. Không ảnh hưởng đăng nhập, tin nhắn thu hồi hay cài đặt.",
                "100% safe: clears cached images, temp media, and HTTP cache only. Never touches login, unsent vault, or settings."
        ));
        safeNote.setTextColor(LocketTheme.COLOR_WHITE_60);
        safeNote.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        safeNote.setTypeface(theme.fontMedium);
        safeNote.setPadding(0, theme.dp(4), 0, 0);
        summaryCard.addView(safeNote);
        content.addView(summaryCard);

        // Breakdown card
        LinearLayout breakdownCard = ui.buildCard();
        imageSizeView = ui.addActionRow(
                breakdownCard,
                "ic_photo_library",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                LocketI18n.tr("Bộ nhớ đệm ảnh (Glide / History)", "Image cache (Glide / History)"),
                "...",
                LocketTheme.COLOR_WHITE,
                () -> clearAsync("image")
        );
        videoSizeView = ui.addActionRow(
                breakdownCard,
                "ic_videocam",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                LocketI18n.tr("Bộ nhớ đệm video", "Video & media cache"),
                "...",
                LocketTheme.COLOR_WHITE,
                () -> clearAsync("video")
        );
        tempSizeView = ui.addActionRow(
                breakdownCard,
                "ic_photo_camera",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                LocketI18n.tr("Tệp tạm camera & chỉnh ảnh", "Camera & photo temp files"),
                "...",
                LocketTheme.COLOR_WHITE,
                () -> clearAsync("temp")
        );
        otherSizeView = ui.addActionRow(
                breakdownCard,
                "ic_settings",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                LocketI18n.tr("Bộ nhớ đệm mạng & khác", "HTTP & misc cache"),
                "...",
                LocketTheme.COLOR_WHITE,
                () -> clearAsync("other")
        );
        ui.addSection(content, LocketI18n.tr("CHẠM ĐỂ DỌN TỪNG MỤC", "TAP A CATEGORY TO CLEAR"), breakdownCard);

        // Clear all button
        TextView clearAllBtn = new TextView(hostActivity);
        clearAllBtn.setText(LocketI18n.tr("Dọn sạch toàn bộ bộ nhớ đệm", "Clear all safe caches"));
        clearAllBtn.setTextColor(LocketTheme.COLOR_SHEET_BG);
        clearAllBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        clearAllBtn.setTypeface(theme.fontBold);
        clearAllBtn.setGravity(Gravity.CENTER);
        clearAllBtn.setPadding(theme.dp(18), theme.dp(13), theme.dp(18), theme.dp(13));
        GradientDrawable btnBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{LocketTheme.COLOR_GOLD_LIGHT, LocketTheme.COLOR_GOLD}
        );
        btnBg.setCornerRadius(theme.dp(16));
        clearAllBtn.setBackground(btnBg);
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnLp.topMargin = theme.dp(16);
        clearAllBtn.setLayoutParams(btnLp);
        clearAllBtn.setOnClickListener(v -> clearAsync("all"));
        content.addView(clearAllBtn);

        scroll.addView(content);
        sheet.addView(scroll);
        backdrop.addView(sheet);
        setContentView(backdrop);
    }

    private void renderStats(LocketCacheManager.CacheStats stats) {
        totalSummaryView.setText(LocketI18n.tr(
                "Tổng bộ nhớ đệm: " + LocketCacheManager.formatBytes(stats.totalBytes())
                        + " (" + stats.totalFiles + " tệp)",
                "Total cache: " + LocketCacheManager.formatBytes(stats.totalBytes())
                        + " (" + stats.totalFiles + " files)"
        ));
        imageSizeView.setText(LocketCacheManager.formatBytes(stats.imageCacheBytes)
                + LocketI18n.tr(" — chạm để xóa", " — tap to clear"));
        videoSizeView.setText(LocketCacheManager.formatBytes(stats.videoCacheBytes)
                + LocketI18n.tr(" — chạm để xóa", " — tap to clear"));
        tempSizeView.setText(LocketCacheManager.formatBytes(stats.tempMediaBytes)
                + LocketI18n.tr(" — chạm để xóa", " — tap to clear"));
        otherSizeView.setText(LocketCacheManager.formatBytes(stats.otherCacheBytes)
                + LocketI18n.tr(" — chạm để xóa", " — tap to clear"));
    }

    private void refreshAsync() {
        CACHE_EXECUTOR.execute(() -> {
            LocketCacheManager.CacheStats stats = LocketCacheManager.scan(appContext);
            mainHandler.post(() -> {
                if (hostActivity.isFinishing() || hostActivity.isDestroyed() || !isShowing()) {
                    return;
                }
                renderStats(stats);
            });
        });
    }

    private void clearAsync(String category) {
        if (!busy.compareAndSet(false, true)) {
            return;
        }
        totalSummaryView.setText(LocketI18n.tr("Đang dọn bộ nhớ đệm...", "Clearing cache..."));
        CACHE_EXECUTOR.execute(() -> {
            try {
                long freed = LocketCacheManager.clearCategory(appContext, category);
                LocketCacheManager.CacheStats updated = LocketCacheManager.scan(appContext);
                mainHandler.post(() -> {
                    busy.set(false);
                    if (hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                        return;
                    }
                    Toast.makeText(
                            hostActivity,
                            LocketI18n.tr(
                                    "Đã giải phóng " + LocketCacheManager.formatBytes(freed),
                                    "Freed " + LocketCacheManager.formatBytes(freed)
                            ),
                            Toast.LENGTH_SHORT
                    ).show();
                    if (isShowing()) {
                        renderStats(updated);
                    }
                    if (onChanged != null) {
                        onChanged.run();
                    }
                });
            } catch (Throwable ex) {
                busy.set(false);
                LocketPatchesLogger.warn("Cache", "Clear failed: " + ex.getClass().getSimpleName());
            }
        });
    }

    @SuppressWarnings("deprecation")
    private static int legacyBottomInset(WindowInsets insets) {
        return insets.getSystemWindowInsetBottom();
    }
}
