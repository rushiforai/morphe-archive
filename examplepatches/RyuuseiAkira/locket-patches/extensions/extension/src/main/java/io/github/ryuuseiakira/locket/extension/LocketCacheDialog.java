// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketCacheDialog.java
// Java / Android API 26+ / Locket-styled bottom sheet for live cache storage breakdown & safe cleanup

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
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
 *
 * <p>Adapted from {@code k4z3x0r/kazexor-patches} (GPL-3.0).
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

    private View backdropView;
    private View sheetContainer;
    private float dragStartRawY;
    private boolean isDraggingSheet;

    private TextView totalSummaryView;
    private TextView imageSizeView;
    private TextView videoSizeView;
    private TextView tempSizeView;
    private TextView otherSizeView;

    /** Convenience static launcher for callers outside the dialog theme scope. */
    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        new LocketCacheDialog(activity, new LocketTheme(activity), null).show();
    }

    LocketCacheDialog(Activity activity, LocketTheme theme) {
        this(activity, theme, null);
    }

    LocketCacheDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.appContext = activity.getApplicationContext();
        this.theme = theme != null ? theme : new LocketTheme(activity);
        this.ui = new LocketSheetComponents(this.theme);
        this.onChanged = onChanged;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
    }

    @Override
    public void show() {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        super.show();
        LocketLifecycle.registerDialog(this);
    }

    @Override
    public void dismiss() {
        LocketLifecycle.unregisterDialog(this);
        try {
            if (isShowing()) {
                super.dismiss();
            }
        } catch (RuntimeException ignored) {
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.applyEdgeToEdgeDialogWindow(getWindow());
        LocketSheetComponents.applyBottomSheetWindowInsets(
                backdropView, sheetContainer, theme.dp(32), 0);
        if (sheetContainer != null) {
            sheetContainer.setTranslationY(theme.dp(48));
            sheetContainer.setAlpha(0f);
            sheetContainer.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(190L)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
        refreshAsync();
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
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        sheetLp.topMargin = theme.dp(32);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

        // Drag handle + Header (swipe down to dismiss)
        LinearLayout dragHandle = new LinearLayout(hostActivity);
        dragHandle.setOrientation(LinearLayout.VERTICAL);
        dragHandle.addView(ui.buildGrabber());

        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(4), theme.dp(16), theme.dp(12));

        TextView title = new TextView(hostActivity);
        title.setText("Storage & cache manager");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(theme.fontBold);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);

        View closeBtn = ui.buildIconBadge(
                "ic_close_v2", LocketTheme.COLOR_WHITE, LocketTheme.COLOR_WHITE_08, theme.dp(32), theme.dp(15));
        closeBtn.setOnClickListener(v -> dismiss());
        header.addView(closeBtn);
        dragHandle.addView(header);
        attachSwipeToDismiss(dragHandle);
        sheet.addView(dragHandle);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(28));

        // Summary banner
        LinearLayout summaryCard = ui.buildCard();
        summaryCard.setPadding(theme.dp(16), theme.dp(14), theme.dp(16), theme.dp(14));
        totalSummaryView = new TextView(hostActivity);
        totalSummaryView.setText("Scanning cache storage...");
        totalSummaryView.setTextColor(LocketTheme.COLOR_GOLD);
        totalSummaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        totalSummaryView.setTypeface(theme.fontBold);
        summaryCard.addView(totalSummaryView);

        TextView safeNote = new TextView(hostActivity);
        safeNote.setText(
                "100% safe: clears cached images, temp media, and HTTP cache only. "
                        + "Never touches login, unsent vault, or settings."
        );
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
                "Image cache (Glide / History)",
                "...",
                LocketTheme.COLOR_WHITE,
                () -> clearAsync("image")
        );
        videoSizeView = ui.addActionRow(
                breakdownCard,
                "ic_videocam",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                "Video & media cache",
                "...",
                LocketTheme.COLOR_WHITE,
                () -> clearAsync("video")
        );
        tempSizeView = ui.addActionRow(
                breakdownCard,
                "ic_photo_camera",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                "Camera & photo temp files",
                "...",
                LocketTheme.COLOR_WHITE,
                () -> clearAsync("temp")
        );
        otherSizeView = ui.addActionRow(
                breakdownCard,
                "ic_settings",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                "HTTP & misc cache",
                "...",
                LocketTheme.COLOR_WHITE,
                () -> clearAsync("other")
        );
        ui.addSection(content, "TAP A CATEGORY TO CLEAR", breakdownCard);

        // Clear all button
        TextView clearAllBtn = new TextView(hostActivity);
        clearAllBtn.setText("Clear all safe caches");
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
        totalSummaryView.setText(
                "Total cache: " + LocketCacheManager.formatBytes(stats.totalBytes())
                        + " (" + stats.totalFiles + " files)"
        );
        imageSizeView.setText(LocketCacheManager.formatBytes(stats.imageCacheBytes) + " — tap to clear");
        videoSizeView.setText(LocketCacheManager.formatBytes(stats.videoCacheBytes) + " — tap to clear");
        tempSizeView.setText(LocketCacheManager.formatBytes(stats.tempMediaBytes) + " — tap to clear");
        otherSizeView.setText(LocketCacheManager.formatBytes(stats.otherCacheBytes) + " — tap to clear");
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
        totalSummaryView.setText("Clearing cache...");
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
                            "Freed " + LocketCacheManager.formatBytes(freed),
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
                LocketPatchesLogger.warn("Cache", "Clear failed: " + ex.getClass().getSimpleName());
                LocketCacheManager.CacheStats fallbackStats = null;
                try {
                    fallbackStats = LocketCacheManager.scan(appContext);
                } catch (Throwable ignored) {
                }
                final LocketCacheManager.CacheStats finalStats = fallbackStats;
                mainHandler.post(() -> {
                    busy.set(false);
                    if (hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                        return;
                    }
                    if (isShowing() && finalStats != null) {
                        renderStats(finalStats);
                    } else if (isShowing()) {
                        totalSummaryView.setText("Cache cleanup failed");
                    }
                    Toast.makeText(
                            hostActivity,
                            "Could not clear cache",
                            Toast.LENGTH_SHORT
                    ).show();
                });
            }
        });
    }

    private void attachSwipeToDismiss(View handle) {
        final int dismissThreshold = theme.dp(96);
        handle.setOnTouchListener((v, event) -> {
            if (sheetContainer == null) {
                return false;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    dragStartRawY = event.getRawY();
                    isDraggingSheet = true;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (!isDraggingSheet) {
                        return false;
                    }
                    float dy = Math.max(0f, event.getRawY() - dragStartRawY);
                    sheetContainer.setTranslationY(dy);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (!isDraggingSheet) {
                        return false;
                    }
                    isDraggingSheet = false;
                    float dragged = sheetContainer.getTranslationY();
                    if (dragged >= dismissThreshold) {
                        sheetContainer.animate()
                                .translationY(sheetContainer.getHeight())
                                .setDuration(160L)
                                .withEndAction(this::dismiss)
                                .start();
                    } else {
                        sheetContainer.animate()
                                .translationY(0f)
                                .setDuration(180L)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();
                    }
                    return true;
                default:
                    return false;
            }
        });
    }
}
