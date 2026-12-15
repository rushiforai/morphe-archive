package app.morphe.extension.shared.patches.toolkit;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.TimePickerDialog;
import android.os.PowerManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.os.StatFs;
import java.util.Collections;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.Calendar;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.app.KeyguardManager;
import android.hardware.biometrics.BiometricPrompt;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.provider.Settings;
import android.os.Build;
import android.os.CancellationSignal;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.util.Pair;
import android.widget.HorizontalScrollView;
import android.media.MediaScannerConnection;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.util.TypedValue;
import android.util.Size;
import android.media.ThumbnailUtils;
import android.provider.MediaStore;
import app.morphe.extension.shared.requests.ExportSafety;
import app.morphe.extension.shared.requests.MediaExport;
import app.morphe.extension.shared.settings.MorpheSettingsScreen;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.diagnostics.DiagnosticRedactor;
import app.morphe.extension.shared.patches.toolkit.similarity.DuplicateFinder;
import app.morphe.extension.shared.requests.TrustedGoogleMedia;
import app.morphe.extension.shared.patches.PhenotypeFlagManager;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.MaterialVectorDrawable;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

import android.util.LruCache;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 1:1 Complete Native Google Photos Toolkit Dialog.
 * Follows the 3-step native workflow:
 *   Step 1: Choose Source (7 sources)
 *   Step 2: Filter Media (All 21 filters with Space inside, Similarity perceptual hash)
 *   Step 3: Choose Action (All 14 actions)
 * Follows Flag Manager's Material 3 Theme tokens (theme.surface, 28dp rounded modal, M3 colors).
 */
public class NativeToolkitDialog {

    private static final ExecutorService THREAD_POOL = Executors.newFixedThreadPool(4, new ThreadFactory() {
        private final AtomicInteger threadNumber = new AtomicInteger(1);
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "ToolkitWorker-" + threadNumber.getAndIncrement());
            t.setPriority(Thread.NORM_PRIORITY - 1);
            return t;
        }
    });

    private static final ExecutorService THUMB_POOL = Executors.newFixedThreadPool(4, new ThreadFactory() {
        private final AtomicInteger threadNumber = new AtomicInteger(1);
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "ToolkitThumb-" + threadNumber.getAndIncrement());
            t.setPriority(Thread.NORM_PRIORITY - 2);
            return t;
        }
    });

    private static final int MAX_CACHE_SIZE_BYTES = (int) Math.min(25 * 1024 * 1024, Runtime.getRuntime().maxMemory() / 8);
    private static final LruCache<String, Bitmap> THUMB_CACHE = new LruCache<String, Bitmap>(MAX_CACHE_SIZE_BYTES) {
        @Override
        protected int sizeOf(String key, Bitmap bitmap) {
            return bitmap != null ? bitmap.getByteCount() : 0;
        }
    };
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    public static void clearCache() {
        THUMB_CACHE.evictAll();
    }
    private static String formatDate(long timestampMs) {
        return new SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()).format(new Date(timestampMs));
    }

    private static String formatFileTimestamp() {
        return new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
    }

    private static StorageScanner.AccountInfo currentAccount = null;
    private static StorageScanner.FilterCriteria currentCriteria = new StorageScanner.FilterCriteria();
    private static List<StorageScanner.MediaItem> allQueriedItems = new ArrayList<>();
    private static List<StorageScanner.AlbumInfo> availableAlbums = new ArrayList<>();
    private static final AtomicInteger sScanSequence = new AtomicInteger(0);
    private static Runnable sRepopulateAlbumCardsRunnable = null;
    private static volatile boolean sLockedFolderAuthenticated = false;
    public enum SortOrder {
        DATE_DESC("Date (Newest first)", "Newest"),
        DATE_ASC("Date (Oldest first)", "Oldest"),
        SIZE_DESC("File Size (Largest first)", "Largest"),
        SIZE_ASC("File Size (Smallest first)", "Smallest"),
        QUOTA_DESC("Cloud Quota Impact", "Quota"),
        NAME_ASC("File Name (A → Z)", "Name");

        public final String fullLabel;
        public final String shortLabel;
        SortOrder(String fullLabel, String shortLabel) {
            this.fullLabel = fullLabel;
            this.shortLabel = shortLabel;
        }
    }

    private static SortOrder currentSortOrder = SortOrder.DATE_DESC;
    private static ProgressBar sProgressBar = null;
    private static TextView sTvProgressInfo = null;

    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        activity.runOnUiThread(() -> {
            try {
                showDialogInternal(activity);
            } catch (Throwable t) {
                Logger.printException(() -> "Error showing NativeToolkitDialog", t);
                Toast.makeText(activity, "Error opening Toolkit: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private static void showDialogInternal(Activity activity) {
        float density = activity.getResources().getDisplayMetrics().density;
        Theme theme = Theme.get(activity);

        currentCriteria = new StorageScanner.FilterCriteria();
        currentSortOrder = SortOrder.DATE_DESC;
        allQueriedItems.clear();
        availableAlbums.clear();

        boolean isLarge = PhenotypeFlagManager.isLargeScreen(activity);

        Dialog dialog = isLarge ? new Dialog(activity) : new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        int statusBarHeight = 0;
        int sbResId = activity.getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (sbResId > 0) {
            statusBarHeight = activity.getResources().getDimensionPixelSize(sbResId);
        }
        if (statusBarHeight <= 0) {
            statusBarHeight = (int) (28 * density);
        }

        Window window = dialog.getWindow();
        if (window != null && !isLarge) {
            MorpheUiPrimitives.applyWindowChrome(window, theme);
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        }

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        if (isLarge) {
            root.setBackground(createRoundedDrawable(theme.surface, 28 * density));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                root.setOutlineProvider(new ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, Outline outline) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), 28 * density);
                    }
                });
                root.setClipToOutline(true);
            }
        } else {
            root.setBackgroundColor(theme.surface);
        }
        root.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setTag("no_avatar");

        // State holder references
        final Runnable[] runScanRef = new Runnable[1];

        // ─────────────────────────────────────────────────────────────────────
        // Top Header Bar
        // ─────────────────────────────────────────────────────────────────────
        LinearLayout topBar = new LinearLayout(activity);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        int tbPad = (int) (16 * density);
        int tbPadV = (int) (8 * density);
        int initialTopPadding = isLarge ? tbPadV : (statusBarHeight + tbPadV);
        topBar.setPadding(tbPad, initialTopPadding, tbPad, tbPadV);

        if (!isLarge) {
            Drawable backDrawable = PhenotypeFlagManager.getStockDrawable(activity, "quantum_gm_ic_arrow_back_vd_theme_24", theme.textPrimary);
            if (backDrawable == null) {
                backDrawable = new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_ARROW_BACK, theme.textPrimary);
            }
            View btnBack = MorpheUiPrimitives.createHeaderIconButton(
                    activity, backDrawable, density, theme, "Navigate back", dialog::dismiss);
            ((LinearLayout.LayoutParams) btnBack.getLayoutParams()).setMargins((int) (-8 * density), 0, (int) (4 * density), 0);
            topBar.addView(btnBack);
        } else {
            FrameLayout iconContainer = new FrameLayout(activity);
            int icBox = (int) (34 * density);
            LinearLayout.LayoutParams icBoxLp = new LinearLayout.LayoutParams(icBox, icBox);
            icBoxLp.setMargins(0, 0, (int) (10 * density), 0);
            iconContainer.setLayoutParams(icBoxLp);
            GradientDrawable icBg = new GradientDrawable();
            icBg.setCornerRadius(10 * density);
            icBg.setColor(theme.surfaceContainer);
            iconContainer.setBackground(icBg);

            ImageView ivLead = new ImageView(activity);
            ivLead.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_TOOLKIT, theme.primary));
            int ivLeadSize = (int) (20 * density);
            FrameLayout.LayoutParams ivLeadLp = new FrameLayout.LayoutParams(ivLeadSize, ivLeadSize, Gravity.CENTER);
            ivLead.setLayoutParams(ivLeadLp);
            iconContainer.addView(ivLead);
            topBar.addView(iconContainer);
        }

        LinearLayout titleCol = new LinearLayout(activity);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvTitle = new TextView(activity);
        tvTitle.setText("Google Photos Toolkit");
        tvTitle.setTextSize(18f);
        tvTitle.setTextColor(theme.textPrimary);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        titleCol.addView(tvTitle);

        if (currentAccount == null) {
            currentAccount = StorageScanner.getActiveAccount(activity);
        }
        if (currentAccount != null) {
            StorageScanner.ensureArchiveConsistency(currentAccount);
        }

        THREAD_POOL.execute(() -> {
            if (currentAccount != null) {
                availableAlbums = StorageScanner.getAvailableAlbums(currentAccount);
                if (sRepopulateAlbumCardsRunnable != null) {
                    sRepopulateAlbumCardsRunnable.run();
                }
            }
        });

        TextView tvSub = new TextView(activity);
        String accLabel = currentAccount != null ? currentAccount.accountName : "No Account";
        tvSub.setText(accLabel + " (Active Account)");
        tvSub.setTextSize(11.5f);
        tvSub.setTextColor(theme.textSecondary);
        titleCol.addView(tvSub);
        topBar.addView(titleCol);

        View btnRefresh = MorpheUiPrimitives.createHeaderIconButton(
                activity,
                new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_REFRESH, theme.textSecondary),
                density, theme, "Refresh toolkit", null);
        topBar.addView(btnRefresh);

        View btnClose = null;
        if (isLarge) {
            btnClose = MorpheUiPrimitives.createHeaderIconButton(
                    activity,
                    new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CLOSE, theme.textSecondary),
                    density, theme, "Close toolkit", null);
            topBar.addView(btnClose);
        }
        root.addView(topBar);

        // Unified Hub Switcher (Settings | Toolkit | Queue)
        final FrameLayout hubSlot = new FrameLayout(activity);
        LinearLayout.LayoutParams hubSlotLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hubSlotLp.setMargins(tbPad, (int) (2 * density), tbPad, (int) (10 * density));
        hubSlot.setLayoutParams(hubSlotLp);
        root.addView(hubSlot);

        final Runnable syncHubSwitcher = () -> {
            ExportSessionLedger.SessionSnapshot snap = MediaExportEngine.getInstance(activity).getSnapshot();
            int remaining = snap.pendingCount + snap.activeCount;
            boolean isPaused = snap.state == ExportSessionLedger.SessionState.PAUSED && remaining > 0;
            boolean isRunning = snap.state == ExportSessionLedger.SessionState.RUNNING && remaining > 0;
            hubSlot.removeAllViews();
            hubSlot.addView(MorpheUiPrimitives.buildHubSwitcher(
                    activity, density, theme, MorpheUiPrimitives.HUB_TOOLKIT,
                    (isRunning || isPaused) ? remaining : 0, isPaused,
                    () -> {
                        dialog.dismiss();
                        MorpheSettingsScreen.show(activity);
                    },
                    null,
                    () -> {
                        dialog.dismiss();
                        ExportQueueDialog.show(activity, density, theme);
                    }));
        };
        syncHubSwitcher.run();

        // Divider
        View divTop = new View(activity);
        divTop.setBackgroundColor(theme.outline);
        divTop.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (1 * density)));
        root.addView(divTop);

        // ─────────────────────────────────────────────────────────────────────
        // Main Container (Adaptive Dual-Pane for Tablets, Single-Pane for Phones)
        // ─────────────────────────────────────────────────────────────────────
        boolean isLandscape = activity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;

        final ScrollView[] mainScrollRef = new ScrollView[1];

        TextView tvScanButtonLabel = new TextView(activity);
        TextView tvResultsStatus = new TextView(activity);
        LinearLayout resultsListContainer = new LinearLayout(activity);
        resultsListContainer.setOrientation(LinearLayout.VERTICAL);

        Set<String> selectedMediaKeys = new HashSet<>();
        boolean[] isGridViewRef = new boolean[]{true};
        Map<String, TextView> actionButtonsMap = new HashMap<>();
        final int[] currentPageRef = new int[]{0};
        Runnable[] updateSelectionSummaryRef = new Runnable[1];
        Runnable[] updateChipsAndBadgeRef = new Runnable[1];
        Runnable[] onRefreshRef = new Runnable[1];
        final TextView[] btnSelectDuplicatesRef = new TextView[1];
        final TextView[] btnKeepRuleRef = new TextView[1];
        final DuplicateFinder.KeepRule[] activeKeepRuleRef = new DuplicateFinder.KeepRule[]{
                DuplicateFinder.getLastScanState() != null
                        ? DuplicateFinder.getLastScanState().keepRule
                        : DuplicateFinder.KeepRule.BEST_QUALITY
        };

        Runnable renderCurrentItems = () -> {
            if (btnSelectDuplicatesRef[0] != null) {
                btnSelectDuplicatesRef[0].setVisibility(currentCriteria.similarityThreshold > 0 ? View.VISIBLE : View.GONE);
            }
            if (btnKeepRuleRef[0] != null) {
                boolean hasClusters = DuplicateFinder.getLastScanState() != null
                        && !DuplicateFinder.getLastScanState().clusters.isEmpty();
                btnKeepRuleRef[0].setVisibility(currentCriteria.similarityThreshold > 0 && hasClusters ? View.VISIBLE : View.GONE);
                btnKeepRuleRef[0].setText("Keep: " + activeKeepRuleRef[0].label);
            }
            tvScanButtonLabel.setText("Scan & Filter (" + allQueriedItems.size() + ")");
            int consuming = 0;
            int freeCount = 0;
            long totalQuotaBytes = 0;
            long totalFreeBytes = 0;
            long totalActualBytes = 0;
            for (StorageScanner.MediaItem it : allQueriedItems) {
                long itemBytes = it.sizeBytes > 0 ? it.sizeBytes : it.quotaBytes;
                totalActualBytes += itemBytes;
                if (it.quotaBytes > 0) {
                    consuming++;
                    totalQuotaBytes += it.quotaBytes;
                } else {
                    freeCount++;
                    totalFreeBytes += itemBytes;
                }
            }
            if (currentCriteria.similarityThreshold > 0) {
                int dupCount = 0;
                int clusterCount = 0;
                for (StorageScanner.MediaItem it : allQueriedItems) {
                    if (it.isDuplicate) dupCount++;
                    if (it.clusterId > clusterCount) clusterCount = it.clusterId;
                }
                tvResultsStatus.setText(clusterCount + " duplicate sets (" + dupCount + " duplicates selected, "
                        + (allQueriedItems.size() - dupCount) + " kept) • Total "
                        + StorageScanner.formatBytes(totalActualBytes) + " (Consumed "
                        + StorageScanner.formatBytes(totalQuotaBytes) + ")");
            } else {
                tvResultsStatus.setText(allQueriedItems.size() + " matched ("
                        + StorageScanner.formatBytes(totalActualBytes) + ") • " + consuming
                        + " consumed (" + StorageScanner.formatBytes(totalQuotaBytes) + ") • "
                        + freeCount + " free (" + StorageScanner.formatBytes(totalFreeBytes) + ")");
            }
            currentPageRef[0] = 0;
            if (updateSelectionSummaryRef[0] != null) updateSelectionSummaryRef[0].run();
            renderResults(activity, resultsListContainer, allQueriedItems, selectedMediaKeys,
                    isGridViewRef[0], updateSelectionSummaryRef[0], density, theme, currentPageRef);
            if (updateChipsAndBadgeRef[0] != null) updateChipsAndBadgeRef[0].run();
        };

        // ─────────────────────────────────────────────────────────────────────
        // Query Execution Engine
        // ─────────────────────────────────────────────────────────────────────
        runScanRef[0] = () -> {
            final int scanSeq = sScanSequence.incrementAndGet();
            MAIN_HANDLER.post(() -> {
                tvResultsStatus.setText("Scanning media matching filters...");
                tvScanButtonLabel.setText("Scanning...");
                if (sProgressBar != null) sProgressBar.setVisibility(View.VISIBLE);
            });
            THREAD_POOL.execute(() -> {
                try {
                    if (scanSeq != sScanSequence.get()) return;
                    if (currentAccount == null) {
                        currentAccount = StorageScanner.getActiveAccount(activity);
                    }
                    if (currentAccount != null) {
                        availableAlbums = StorageScanner.getAvailableAlbums(currentAccount);
                        if (sRepopulateAlbumCardsRunnable != null) {
                            sRepopulateAlbumCardsRunnable.run();
                        }
                        StorageScanner.syncPendingLocalTrash(activity, currentAccount.accountId);
                    }

                    List<StorageScanner.MediaItem> items = StorageScanner.queryMedia(currentAccount, currentCriteria);
                    if (scanSeq != sScanSequence.get()) return;

                    List<StorageScanner.MediaItem> resultItems = new ArrayList<>(items);

                    // If Similarity filter active, compute compact 64-bit dHashes in 32-item chunks (up to 50k) & cluster
                    if (currentCriteria.similarityThreshold > 0 && !items.isEmpty()) {
                        int maxCandidates = Math.min(items.size(),
                                DuplicateFinder.clampCompareLimit(currentCriteria.compareLimit));
                        MAIN_HANDLER.post(() -> {
                            if (scanSeq == sScanSequence.get()) {
                                tvResultsStatus.setText("Hashing up to " + maxCandidates + " items (64-bit dHash)...");
                            }
                        });
                        int accId = currentAccount != null ? currentAccount.accountId : 0;
                        List<List<StorageScanner.MediaItem>> clusters = DuplicateFinder.scanAndCluster(
                                items,
                                currentCriteria.compareLimit,
                                currentCriteria.similarityThreshold,
                                activeKeepRuleRef[0],
                                it -> fetchThumbSync(activity, it.remoteUrl != null ? it.remoteUrl : "", accId),
                                (done, total) -> MAIN_HANDLER.post(() -> {
                                    if (scanSeq == sScanSequence.get()) {
                                        tvResultsStatus.setText("Hashing similarity " + done + " / " + total + "...");
                                    }
                                }),
                                () -> scanSeq != sScanSequence.get()
                        );
                        if (scanSeq != sScanSequence.get()) return;
                        DuplicateFinder.setLastScanState(new DuplicateFinder.ScanState(
                                accId,
                                currentCriteria.similarityThreshold,
                                DuplicateFinder.clampCompareLimit(currentCriteria.compareLimit),
                                activeKeepRuleRef[0],
                                clusters,
                                System.currentTimeMillis()
                        ));
                        resultItems = DuplicateFinder.applyKeepRule(clusters, activeKeepRuleRef[0]);
                    } else {
                        DuplicateFinder.setLastScanState(null);
                    }

                    if (currentCriteria.similarityThreshold <= 0) {
                        sortMediaItems(resultItems, currentSortOrder);
                    }

                    if (scanSeq != sScanSequence.get()) return;

                    final List<StorageScanner.MediaItem> finalResults = resultItems;
                    final Set<String> newSelectedKeys = new HashSet<>();
                    if (currentCriteria.similarityThreshold > 0) {
                        for (StorageScanner.MediaItem it : finalResults) {
                            if (it.isDuplicate) {
                                newSelectedKeys.add(getItemKey(it));
                            }
                        }
                    } else if (currentCriteria.maxCumulativeBytes != 0L) {
                        long cap = currentCriteria.maxCumulativeBytes > 0L ? currentCriteria.maxCumulativeBytes : 0L;
                        long freeBytes = getFreeDeviceBytes();
                        long budget = ToolkitBatchPlanner.computeSafeBatchBudgetBytes(
                                freeBytes, ToolkitBatchPlanner.DEFAULT_RESERVE_BYTES, cap);
                        ToolkitBatchPlanner.BatchSelection batch = selectSmartBatchKeys(
                                activity, finalResults, budget, true, newSelectedKeys);
                        final String batchNote = batch.selectedIndices.isEmpty()
                                ? "Not enough free device storage after 5 GB safety reserve."
                                : ("Smart Batch: " + batch.selectedIndices.size() + " item(s) ("
                                + StorageScanner.formatBytes(batch.totalBytes) + ")"
                                + (batch.skippedAlreadyDone > 0 ? " • " + batch.skippedAlreadyDone + " already exported skipped" : ""));
                        MAIN_HANDLER.post(() -> Toast.makeText(activity, batchNote, Toast.LENGTH_LONG).show());
                    } else {
                        for (StorageScanner.MediaItem it : finalResults) {
                            newSelectedKeys.add(getItemKey(it));
                        }
                    }

                    MAIN_HANDLER.post(() -> {
                        if (scanSeq != sScanSequence.get()) return;
                        if (sProgressBar != null) sProgressBar.setVisibility(View.GONE);
                        allQueriedItems = new ArrayList<>(finalResults);
                        selectedMediaKeys.clear();
                        selectedMediaKeys.addAll(newSelectedKeys);
                        renderCurrentItems.run();
                    });
                } catch (Throwable t) {
                    Logger.printException(() -> "Error in runScan", t);
                    MAIN_HANDLER.post(() -> {
                        if (scanSeq != sScanSequence.get()) return;
                        if (sProgressBar != null) sProgressBar.setVisibility(View.GONE);
                        tvScanButtonLabel.setText("Scan & Filter");
                        tvResultsStatus.setText("Scan error: " + t.getMessage());
                    });
                }
            });
        };

        final MediaExportEngine.EngineListener[] bannerListenerRef = new MediaExportEngine.EngineListener[1];

        if (isLarge && isLandscape) {
            buildTabletStudioLayout(activity, root, density, theme, tvScanButtonLabel, tvResultsStatus,
                    resultsListContainer, actionButtonsMap, selectedMediaKeys, isGridViewRef,
                    currentPageRef, runScanRef, updateSelectionSummaryRef, onRefreshRef);
        } else {
            LinearLayout leftPane;
            LinearLayout rightPane;

            if (isLarge) {
                LinearLayout dualPaneContainer = new LinearLayout(activity);
                dualPaneContainer.setOrientation(LinearLayout.HORIZONTAL);
                dualPaneContainer.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

                ScrollView leftScroll = new ScrollView(activity);
                leftScroll.setLayoutParams(new LinearLayout.LayoutParams((int) (290 * density), ViewGroup.LayoutParams.MATCH_PARENT));
                leftScroll.setPadding(tbPad, (int) (8 * density), (int) (12 * density), (int) (24 * density));
                leftScroll.setClipToPadding(false);

                leftPane = new LinearLayout(activity);
                leftPane.setOrientation(LinearLayout.VERTICAL);
                leftPane.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                leftScroll.addView(leftPane);

                View centerDivider = new View(activity);
                centerDivider.setBackgroundColor(theme.outline);
                centerDivider.setLayoutParams(new LinearLayout.LayoutParams((int) (1 * density), ViewGroup.LayoutParams.MATCH_PARENT));

                ScrollView rightScroll = new ScrollView(activity);
                rightScroll.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.0f));
                rightScroll.setPadding((int) (14 * density), (int) (8 * density), tbPad, (int) (24 * density));
                rightScroll.setClipToPadding(false);

                rightPane = new LinearLayout(activity);
                rightPane.setOrientation(LinearLayout.VERTICAL);
                rightPane.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                rightScroll.addView(rightPane);

                dualPaneContainer.addView(leftScroll);
                dualPaneContainer.addView(centerDivider);
                dualPaneContainer.addView(rightScroll);
                root.addView(dualPaneContainer);
            } else {
                ScrollView mainScrollView = new ScrollView(activity);
                mainScrollRef[0] = mainScrollView;
                mainScrollView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
                mainScrollView.setPadding(tbPad, (int) (8 * density), tbPad, (int) (16 * density));
                mainScrollView.setClipToPadding(false);

                LinearLayout workflowLayout = new LinearLayout(activity);
                workflowLayout.setOrientation(LinearLayout.VERTICAL);
                workflowLayout.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                mainScrollView.addView(workflowLayout);
                root.addView(mainScrollView);

                leftPane = workflowLayout;
                rightPane = workflowLayout;
            }

        final Runnable[] collapseFiltersRef = new Runnable[1];

        // Preset selector callback
        CriteriaConsumer applyPreset = presetCriteria -> {
            currentCriteria = presetCriteria;
            selectedMediaKeys.clear();
            if (updateSelectionSummaryRef[0] != null) updateSelectionSummaryRef[0].run();
            if (!isLarge && collapseFiltersRef[0] != null) collapseFiltersRef[0].run();
            if (updateChipsAndBadgeRef[0] != null) updateChipsAndBadgeRef[0].run();
            if (runScanRef[0] != null) runScanRef[0].run();
        };

        // Active / Resumable Export Banner (only visible when an export session is running or paused)
        final LinearLayout exportBanner = new LinearLayout(activity);
        exportBanner.setOrientation(LinearLayout.HORIZONTAL);
        exportBanner.setGravity(Gravity.CENTER_VERTICAL);
        exportBanner.setMinimumHeight((int) (52 * density));
        exportBanner.setPadding((int) (14 * density), (int) (10 * density), (int) (12 * density), (int) (10 * density));
        exportBanner.setBackground(MorpheUiPrimitives.outlinedDrawable(
                theme.primaryContainer, theme.cardBorderActive, (int) Math.max(1, density), 16 * density));
        LinearLayout.LayoutParams ebLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ebLp.bottomMargin = (int) (10 * density);
        exportBanner.setLayoutParams(ebLp);

        TextView tvExportBanner = new TextView(activity);
        tvExportBanner.setTextSize(13f);
        tvExportBanner.setTypeface(null, Typeface.BOLD);
        tvExportBanner.setTextColor(theme.onPrimaryContainer);
        tvExportBanner.setSingleLine(true);
        tvExportBanner.setEllipsize(TextUtils.TruncateAt.END);
        tvExportBanner.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        exportBanner.addView(tvExportBanner);

        TextView btnBannerResume = new TextView(activity);
        btnBannerResume.setText("Resume");
        btnBannerResume.setTextSize(12f);
        btnBannerResume.setTypeface(null, Typeface.BOLD);
        btnBannerResume.setTextColor(theme.onPrimary);
        btnBannerResume.setGravity(Gravity.CENTER);
        btnBannerResume.setMinimumHeight((int) (38 * density));
        btnBannerResume.setBackground(createActionPillDrawable(theme.primary, 12 * density));
        btnBannerResume.setPadding((int) (12 * density), (int) (6 * density), (int) (12 * density), (int) (6 * density));
        LinearLayout.LayoutParams brLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        brLp.leftMargin = (int) (8 * density);
        btnBannerResume.setLayoutParams(brLp);
        btnBannerResume.setOnClickListener(v -> ExportForegroundService.resumeExport(activity));
        exportBanner.addView(btnBannerResume);

        TextView btnBannerQueue = new TextView(activity);
        btnBannerQueue.setText("View Queue");
        btnBannerQueue.setTextSize(12f);
        btnBannerQueue.setTypeface(null, Typeface.BOLD);
        btnBannerQueue.setTextColor(theme.textPrimary);
        btnBannerQueue.setGravity(Gravity.CENTER);
        btnBannerQueue.setMinimumHeight((int) (38 * density));
        btnBannerQueue.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                theme.surfaceContainer, 0x225AE3CF, theme.cardBorder, (int) Math.max(1, density), 12 * density));
        btnBannerQueue.setPadding((int) (12 * density), (int) (6 * density), (int) (12 * density), (int) (6 * density));
        LinearLayout.LayoutParams bqLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bqLp.leftMargin = (int) (8 * density);
        btnBannerQueue.setLayoutParams(bqLp);
        btnBannerQueue.setOnClickListener(v -> ExportQueueDialog.show(activity, density, theme));
        exportBanner.addView(btnBannerQueue);

        Runnable syncExportBanner = () -> {
            syncHubSwitcher.run();
            ExportSessionLedger.SessionSnapshot snap = MediaExportEngine.getInstance(activity).getSnapshot();
            int remaining = snap.pendingCount + snap.activeCount;
            if ((snap.state == ExportSessionLedger.SessionState.RUNNING || snap.state == ExportSessionLedger.SessionState.PAUSED)
                    && remaining > 0) {
                exportBanner.setVisibility(View.VISIBLE);
                String prefix = snap.state == ExportSessionLedger.SessionState.RUNNING ? "Downloading" : "Export paused";
                tvExportBanner.setText(prefix + " • " + MediaExportEngine.formatBytes(snap.downloadedBytes)
                        + " / " + MediaExportEngine.formatBytes(snap.totalEstimatedBytes)
                        + " (" + remaining + " left)");
                btnBannerResume.setVisibility(snap.state == ExportSessionLedger.SessionState.PAUSED ? View.VISIBLE : View.GONE);
            } else {
                exportBanner.setVisibility(View.GONE);
            }
        };
        syncExportBanner.run();
        leftPane.addView(exportBanner);

        final MediaExportEngine.EngineListener bannerListener = new MediaExportEngine.EngineListener() {
            @Override
            public void onProgressUpdated(ExportSessionLedger.SessionSnapshot snapshot) {
                MAIN_HANDLER.post(syncExportBanner);
            }

            @Override
            public void onSessionFinished(ExportSessionLedger.SessionSnapshot snapshot) {
                MAIN_HANDLER.post(syncExportBanner);
            }
        };
        MediaExportEngine.getInstance(activity).addListener(bannerListener);
        bannerListenerRef[0] = bannerListener;

        // One-Tap Quick Clean Presets
        View presetsView = buildQuickCleanPresets(activity, density, theme, applyPreset);
        leftPane.addView(presetsView);

        // Async load storage breakdown
        final LinearLayout storageContainer = new LinearLayout(activity);
        storageContainer.setOrientation(LinearLayout.VERTICAL);
        leftPane.addView(storageContainer);

        THREAD_POOL.execute(() -> {
            if (currentAccount != null) {
                StorageScanner.StorageBreakdown breakdown = StorageScanner.getStorageSummary(currentAccount);
                MAIN_HANDLER.post(() -> {
                    View barView = buildStorageBreakdownBar(activity, density, theme, breakdown, applyPreset);
                    storageContainer.removeAllViews();
                    storageContainer.addView(barView);
                });
            }
        });

        // ─────────────────────────────────────────────────────────────────────
        // STEP 1: CHOOSE SOURCE (Collapsible)
        // ─────────────────────────────────────────────────────────────────────
        LinearLayout sourceHeaderRow = new LinearLayout(activity);
        sourceHeaderRow.setOrientation(LinearLayout.HORIZONTAL);
        sourceHeaderRow.setGravity(Gravity.CENTER_VERTICAL);
        sourceHeaderRow.setMinimumHeight((int) (48 * density));
        sourceHeaderRow.setPadding(0, (int) (10 * density), 0, (int) (8 * density));
        sourceHeaderRow.setClickable(true);
        sourceHeaderRow.setFocusable(true);

        TextView badge1 = new TextView(activity);
        badge1.setText("1");
        badge1.setTextSize(11f);
        badge1.setTypeface(null, Typeface.BOLD);
        badge1.setTextColor(theme.onPrimary);
        badge1.setGravity(Gravity.CENTER);
        int b1Size = (int) (20 * density);
        LinearLayout.LayoutParams b1Lp = new LinearLayout.LayoutParams(b1Size, b1Size);
        b1Lp.rightMargin = (int) (8 * density);
        badge1.setLayoutParams(b1Lp);
        badge1.setBackground(createRoundedDrawable(theme.primary, 10 * density));
        sourceHeaderRow.addView(badge1);

        TextView tvSourceTitle = new TextView(activity);
        tvSourceTitle.setText("Choose Source");
        tvSourceTitle.setTextSize(14f);
        tvSourceTitle.setTypeface(null, Typeface.BOLD);
        tvSourceTitle.setTextColor(theme.textPrimary);
        sourceHeaderRow.addView(tvSourceTitle);

        TextView tvSourceActiveBadge = new TextView(activity);
        tvSourceActiveBadge.setText(currentCriteria.source.displayName);
        tvSourceActiveBadge.setTextSize(10.5f);
        tvSourceActiveBadge.setTypeface(null, Typeface.BOLD);
        tvSourceActiveBadge.setTextColor(theme.onPrimaryContainer);
        tvSourceActiveBadge.setBackground(createRoundedDrawable(theme.primaryContainer, 10 * density));
        int sabPadH = (int) (7 * density);
        int sabPadV = (int) (2 * density);
        tvSourceActiveBadge.setPadding(sabPadH, sabPadV, sabPadH, sabPadV);
        LinearLayout.LayoutParams sabLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sabLp.leftMargin = (int) (8 * density);
        tvSourceActiveBadge.setLayoutParams(sabLp);
        tvSourceActiveBadge.setVisibility(View.GONE);
        sourceHeaderRow.addView(tvSourceActiveBadge);

        View sourceHeaderSpacer = new View(activity);
        sourceHeaderRow.addView(sourceHeaderSpacer, new LinearLayout.LayoutParams(0, 0, 1f));

        ImageView ivSourceChevron = new ImageView(activity);
        ivSourceChevron.setTag("no_avatar");
        ivSourceChevron.setContentDescription("collapse");
        ivSourceChevron.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHEVRON_UP, theme.textSecondary));
        ivSourceChevron.setLayoutParams(new LinearLayout.LayoutParams((int) (20 * density), (int) (20 * density)));
        sourceHeaderRow.addView(ivSourceChevron);

        leftPane.addView(sourceHeaderRow);

        View sourceSelectorContainer;
        StorageScanner.SourceType[] sources = StorageScanner.SourceType.values();
        List<TextView> sourceViews = new ArrayList<>();

        if (isLarge && isLandscape) {
            LinearLayout sourceGrid = new LinearLayout(activity);
            sourceGrid.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams sgLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sgLp.bottomMargin = (int) (6 * density);
            sourceGrid.setLayoutParams(sgLp);

            int cols = 4;
            LinearLayout currentRow = null;
            for (int i = 0; i < sources.length; i++) {
                final StorageScanner.SourceType src = sources[i];
                if (i % cols == 0) {
                    currentRow = new LinearLayout(activity);
                    currentRow.setOrientation(LinearLayout.HORIZONTAL);
                    LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    if (i > 0) rowLp.topMargin = (int) (4 * density);
                    currentRow.setLayoutParams(rowLp);
                    sourceGrid.addView(currentRow);
                }

                TextView pill = new TextView(activity);
                pill.setText(src.displayName);
                pill.setTextSize(11f);
                pill.setTypeface(null, Typeface.BOLD);
                pill.setClickable(true);
                pill.setFocusable(true);
                pill.setGravity(Gravity.CENTER);
                pill.setMinHeight((int) (30 * density));
                int pH = (int) (4 * density);
                int pV = (int) (5.5f * density);
                pill.setPadding(pH, pV, pH, pV);
                LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (i % cols != cols - 1) pLp.rightMargin = (int) (5 * density);
                pill.setLayoutParams(pLp);

                boolean isSelected = (src == currentCriteria.source);
                pill.setTextColor(isSelected ? theme.onPrimaryContainer : theme.textSecondary);
                pill.setBackground(createRoundedDrawable(isSelected ? theme.primaryContainer : theme.surfaceContainer, 12 * density));

                sourceViews.add(pill);
                if (currentRow != null) currentRow.addView(pill);
            }
            if (currentRow != null) {
                int remainder = sources.length % cols;
                if (remainder != 0) {
                    int missing = cols - remainder;
                    for (int m = 0; m < missing; m++) {
                        View spacer = new View(activity);
                        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(0, 0, 1f);
                        if (m < missing - 1) spLp.rightMargin = (int) (5 * density);
                        spacer.setLayoutParams(spLp);
                        currentRow.addView(spacer);
                    }
                }
            }
            sourceSelectorContainer = sourceGrid;
        } else {
            HorizontalScrollView hSourceScroll = new HorizontalScrollView(activity);
            hSourceScroll.setHorizontalScrollBarEnabled(false);
            LinearLayout.LayoutParams hssLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hssLp.bottomMargin = (int) (6 * density);
            hSourceScroll.setLayoutParams(hssLp);

            LinearLayout sourcePillsInner = new LinearLayout(activity);
            sourcePillsInner.setOrientation(LinearLayout.HORIZONTAL);

            for (StorageScanner.SourceType src : sources) {
                TextView pill = new TextView(activity);
                pill.setText(src.displayName);
                pill.setTextSize(13f);
                pill.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                pill.setGravity(Gravity.CENTER);
                pill.setMinimumHeight((int) (40 * density));
                pill.setClickable(true);
                pill.setFocusable(true);
                int pH = (int) (14 * density);
                int pV = (int) (8 * density);
                pill.setPadding(pH, pV, pH, pV);
                LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                pLp.rightMargin = (int) (8 * density);
                pill.setLayoutParams(pLp);

                boolean isSelected = (src == currentCriteria.source);
                pill.setTextColor(isSelected ? theme.onPrimary : theme.textPrimary);
                pill.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                        isSelected ? theme.primary : theme.surfaceContainer,
                        0x225AE3CF,
                        isSelected ? theme.primary : theme.cardBorder,
                        (int) Math.max(1, density), 14 * density));

                sourceViews.add(pill);
                sourcePillsInner.addView(pill);
            }
            hSourceScroll.addView(sourcePillsInner);
            sourceSelectorContainer = hSourceScroll;
        }

        sourceHeaderRow.setOnClickListener(v -> {
            boolean isExpanded = (sourceSelectorContainer.getVisibility() == View.VISIBLE);
            if (isExpanded) {
                sourceSelectorContainer.setVisibility(View.GONE);
                tvSourceActiveBadge.setVisibility(View.VISIBLE);
                ivSourceChevron.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHEVRON_DOWN, theme.textSecondary));
            } else {
                sourceSelectorContainer.setVisibility(View.VISIBLE);
                tvSourceActiveBadge.setVisibility(View.GONE);
                ivSourceChevron.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHEVRON_UP, theme.textSecondary));
            }
        });

        leftPane.addView(sourceSelectorContainer);

        // Step 2, 3, 4 state & controllers (specific to phone/portrait layout)
        Map<String, View>[] filterCardsRef = new Map[1];
        final LinearLayout[] filtersAccordionContainerRef = new LinearLayout[1];
        TextView[] tvFiltersTitleRef = new TextView[1];

        Runnable onFilterChanged = () -> {
            updateActionStates(currentCriteria.source, currentCriteria, actionButtonsMap);
            if (updateChipsAndBadgeRef[0] != null) updateChipsAndBadgeRef[0].run();
            if (runScanRef[0] != null) runScanRef[0].run();
        };

        // Wire Source pill click listener
        for (int i = 0; i < sources.length; i++) {
            final StorageScanner.SourceType src = sources[i];
            TextView pill = sourceViews.get(i);
            pill.setOnClickListener(v -> {
                Runnable applySourceChange = () -> {
                    currentCriteria.source = src;
                    tvSourceActiveBadge.setText(src.displayName);
                    for (int j = 0; j < sources.length; j++) {
                        boolean sel = (sources[j] == currentCriteria.source);
                        sourceViews.get(j).setTextColor(sel ? theme.onPrimary : theme.textPrimary);
                        sourceViews.get(j).setBackground(MorpheUiPrimitives.ripplePillDrawable(
                                sel ? theme.primary : theme.surfaceContainer,
                                0x225AE3CF,
                                sel ? theme.primary : theme.cardBorder,
                                (int) Math.max(1, density), 14 * density));
                    }
                    int count = updateFilterVisibility(activity, src, filterCardsRef[0], filtersAccordionContainerRef[0], density);
                    if (tvFiltersTitleRef[0] != null) {
                        tvFiltersTitleRef[0].setText("Configure Filters (" + count + ")");
                    }
                    updateActionStates(src, currentCriteria, actionButtonsMap);
                    onFilterChanged.run();
                };

                if (src == StorageScanner.SourceType.LOCKED && !sLockedFolderAuthenticated) {
                    authenticateLockedFolderAccess(activity, () -> {
                        sLockedFolderAuthenticated = true;
                        applySourceChange.run();
                    }, () -> {
                        Toast.makeText(activity, "Biometric authentication required to view Locked Folder", Toast.LENGTH_SHORT).show();
                    });
                    return;
                }
                applySourceChange.run();
            });
        }

        // ─────────────────────────────────────────────────────────────────────
        // STEP 2: CONFIGURE FILTERS (Collapsible Section + Active Filter Chips)
        // ─────────────────────────────────────────────────────────────────────
        LinearLayout filterHeaderRow = new LinearLayout(activity);
        filterHeaderRow.setOrientation(LinearLayout.HORIZONTAL);
        filterHeaderRow.setGravity(Gravity.CENTER_VERTICAL);
        filterHeaderRow.setMinimumHeight((int) (48 * density));
        filterHeaderRow.setPadding(0, (int) (10 * density), 0, (int) (8 * density));
        filterHeaderRow.setClickable(true);
        filterHeaderRow.setFocusable(true);

        TextView badge2 = new TextView(activity);
        badge2.setText("2");
        badge2.setTextSize(11f);
        badge2.setTypeface(null, Typeface.BOLD);
        badge2.setTextColor(theme.onPrimary);
        badge2.setGravity(Gravity.CENTER);
        int b2Size = (int) (20 * density);
        LinearLayout.LayoutParams b2Lp = new LinearLayout.LayoutParams(b2Size, b2Size);
        b2Lp.rightMargin = (int) (8 * density);
        badge2.setLayoutParams(b2Lp);
        badge2.setBackground(createRoundedDrawable(theme.primary, 10 * density));
        filterHeaderRow.addView(badge2);

        TextView tvFiltersTitle = new TextView(activity);
        tvFiltersTitleRef[0] = tvFiltersTitle;
        tvFiltersTitle.setText("Configure Filters");
        tvFiltersTitle.setTextSize(14f);
        tvFiltersTitle.setTypeface(null, Typeface.BOLD);
        tvFiltersTitle.setTextColor(theme.textPrimary);
        filterHeaderRow.addView(tvFiltersTitle);

        TextView tvFiltersActiveBadge = new TextView(activity);
        tvFiltersActiveBadge.setTextSize(10.5f);
        tvFiltersActiveBadge.setTypeface(null, Typeface.BOLD);
        tvFiltersActiveBadge.setTextColor(theme.textSecondary);
        tvFiltersActiveBadge.setBackground(createRoundedDrawable(theme.surfaceContainer, 10 * density));
        tvFiltersActiveBadge.setText("All Media (No filters)");
        tvFiltersActiveBadge.setSingleLine(true);
        tvFiltersActiveBadge.setEllipsize(TextUtils.TruncateAt.END);
        int fabPadH = (int) (7 * density);
        int fabPadV = (int) (2 * density);
        tvFiltersActiveBadge.setPadding(fabPadH, fabPadV, fabPadH, fabPadV);
        LinearLayout.LayoutParams fabLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fabLp.leftMargin = (int) (8 * density);
        fabLp.rightMargin = (int) (6 * density);
        tvFiltersActiveBadge.setLayoutParams(fabLp);
        tvFiltersActiveBadge.setVisibility(View.GONE);
        filterHeaderRow.addView(tvFiltersActiveBadge);

        View filterHeaderSpacer = new View(activity);
        filterHeaderRow.addView(filterHeaderSpacer, new LinearLayout.LayoutParams(0, 0, 1f));

        ImageView ivFiltersChevron = new ImageView(activity);
        ivFiltersChevron.setTag("no_avatar");
        ivFiltersChevron.setContentDescription("collapse");
        ivFiltersChevron.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHEVRON_UP, theme.textSecondary));
        LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams((int) (20 * density), (int) (20 * density));
        ivFiltersChevron.setLayoutParams(ivLp);
        filterHeaderRow.addView(ivFiltersChevron);

        leftPane.addView(filterHeaderRow);

        // Active Filter Chips Row
        HorizontalScrollView hChipsScroll = new HorizontalScrollView(activity);
        hChipsScroll.setHorizontalScrollBarEnabled(false);
        hChipsScroll.setVisibility(View.GONE);
        LinearLayout.LayoutParams hcsLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hcsLp.bottomMargin = (int) (6 * density);
        hChipsScroll.setLayoutParams(hcsLp);

        LinearLayout chipsContainer = new LinearLayout(activity);
        chipsContainer.setOrientation(LinearLayout.HORIZONTAL);
        chipsContainer.setGravity(Gravity.CENTER_VERTICAL);
        hChipsScroll.addView(chipsContainer);
        leftPane.addView(hChipsScroll);

        LinearLayout filtersAccordionContainer = new LinearLayout(activity);
        filtersAccordionContainer.setOrientation(LinearLayout.VERTICAL);
        filtersAccordionContainerRef[0] = filtersAccordionContainer;
        leftPane.addView(filtersAccordionContainer);

        LinearLayout filterActionRow = new LinearLayout(activity);
        filterActionRow.setOrientation(LinearLayout.HORIZONTAL);
        filterActionRow.setPadding(0, (int) (10 * density), 0, (int) (14 * density));

        filterCardsRef[0] = build21FiltersAccordion(activity, filtersAccordionContainer, density, theme, onFilterChanged);
        int initialFilterCount = updateFilterVisibility(activity, currentCriteria.source, filterCardsRef[0], filtersAccordionContainer, density);
        tvFiltersTitle.setText("Configure Filters (" + initialFilterCount + ")");

        // Scan / Filter Trigger Buttons

        TextView btnResetFilters = new TextView(activity);
        btnResetFilters.setText("Reset Filters");
        btnResetFilters.setTextSize(13.5f);
        btnResetFilters.setTypeface(null, Typeface.BOLD);
        btnResetFilters.setTextColor(theme.textPrimary);
        btnResetFilters.setGravity(Gravity.CENTER);
        btnResetFilters.setMinimumHeight((int) (46 * density));
        btnResetFilters.setPadding((int) (14 * density), (int) (10 * density), (int) (14 * density), (int) (10 * density));
        btnResetFilters.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                theme.surfaceContainer, 0x225AE3CF, theme.cardBorder, (int) Math.max(1, density), 14 * density));
        LinearLayout.LayoutParams rfLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        rfLp.rightMargin = (int) (8 * density);
        btnResetFilters.setLayoutParams(rfLp);
        filterActionRow.addView(btnResetFilters);

        LinearLayout btnApplyScan = new LinearLayout(activity);
        btnApplyScan.setOrientation(LinearLayout.HORIZONTAL);
        btnApplyScan.setGravity(Gravity.CENTER);
        btnApplyScan.setMinimumHeight((int) (46 * density));
        btnApplyScan.setClickable(true);
        btnApplyScan.setFocusable(true);
        btnApplyScan.setBackground(createActionPillDrawable(theme.primary, 14 * density));
        btnApplyScan.setPadding((int) (16 * density), (int) (10 * density), (int) (16 * density), (int) (10 * density));
        btnApplyScan.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.4f));

        tvScanButtonLabel.setText("Apply & Scan");
        tvScanButtonLabel.setTextSize(13.5f);
        tvScanButtonLabel.setTypeface(null, Typeface.BOLD);
        tvScanButtonLabel.setTextColor(theme.onPrimary);
        btnApplyScan.addView(tvScanButtonLabel);
        filterActionRow.addView(btnApplyScan);
        leftPane.addView(filterActionRow);

        updateChipsAndBadgeRef[0] = () -> {
            List<Pair<String, Runnable>> activeList = getActiveFilterList(currentCriteria);
            int activeCount = activeList.size();
            if (activeCount > 0) {
                StringBuilder summary = new StringBuilder();
                for (int i = 0; i < Math.min(activeList.size(), 2); i++) {
                    if (i > 0) summary.append(", ");
                    summary.append(activeList.get(i).first);
                }
                if (activeList.size() > 2) summary.append("...");
                tvFiltersActiveBadge.setText(activeCount + " Active: " + summary.toString());
                tvFiltersActiveBadge.setTextColor(theme.onPrimaryContainer);
                tvFiltersActiveBadge.setBackground(createRoundedDrawable(theme.primaryContainer, 10 * density));
                tvFiltersActiveBadge.setVisibility(View.VISIBLE);
                hChipsScroll.setVisibility(View.VISIBLE);
            } else {
                tvFiltersActiveBadge.setVisibility(View.GONE);
                hChipsScroll.setVisibility(View.GONE);
            }

            chipsContainer.removeAllViews();
            for (Pair<String, Runnable> item : activeList) {
                LinearLayout chip = new LinearLayout(activity);
                chip.setOrientation(LinearLayout.HORIZONTAL);
                chip.setGravity(Gravity.CENTER_VERTICAL);
                chip.setMinimumHeight((int) (36 * density));
                chip.setBackground(MorpheUiPrimitives.outlinedDrawable(
                        theme.primaryContainer, theme.cardBorderActive, (int) Math.max(1, density), 12 * density));
                int cPadH = (int) (12 * density);
                int cPadV = (int) (6 * density);
                chip.setPadding(cPadH, cPadV, (int) (10 * density), cPadV);
                LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cLp.rightMargin = (int) (8 * density);
                chip.setLayoutParams(cLp);

                TextView tvChip = new TextView(activity);
                tvChip.setText(item.first);
                tvChip.setTextSize(12f);
                tvChip.setTypeface(null, Typeface.BOLD);
                tvChip.setTextColor(theme.onPrimaryContainer);
                chip.addView(tvChip);

                ImageView ivCloseChip = new ImageView(activity);
                ivCloseChip.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CLOSE, theme.onPrimaryContainer));
                LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams((int) (13 * density), (int) (13 * density));
                icLp.leftMargin = (int) (6 * density);
                ivCloseChip.setLayoutParams(icLp);
                chip.addView(ivCloseChip);

                chip.setClickable(true);
                chip.setFocusable(true);
                chip.setOnClickListener(v -> {
                    item.second.run();
                    filterCardsRef[0] = build21FiltersAccordion(activity, filtersAccordionContainer, density, theme, onFilterChanged);
                    int cCount = updateFilterVisibility(activity, currentCriteria.source, filterCardsRef[0], filtersAccordionContainer, density);
                    if (tvFiltersTitleRef[0] != null) tvFiltersTitleRef[0].setText("Configure Filters (" + cCount + ")");
                    onFilterChanged.run();
                });
                chipsContainer.addView(chip);
            }
        };

        // Header click toggles filter accordion expansion
        collapseFiltersRef[0] = () -> {
            filtersAccordionContainer.setVisibility(View.GONE);
            filterActionRow.setVisibility(View.GONE);
            ivFiltersChevron.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHEVRON_DOWN, theme.textSecondary));
        };
        if (!isLarge) {
            // Keep Step 2 collapsed by default on portrait phones so matched results sit above the fold.
            collapseFiltersRef[0].run();
        }
        filterHeaderRow.setOnClickListener(v -> {
            boolean isExpanded = (filtersAccordionContainer.getVisibility() == View.VISIBLE);
            if (isExpanded) {
                collapseFiltersRef[0].run();
            } else {
                filtersAccordionContainer.setVisibility(View.VISIBLE);
                filterActionRow.setVisibility(View.VISIBLE);
                ivFiltersChevron.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHEVRON_UP, theme.textSecondary));
            }
        });

        btnResetFilters.setOnClickListener(v -> {
            StorageScanner.SourceType savedSource = currentCriteria.source;
            currentCriteria = new StorageScanner.FilterCriteria();
            currentCriteria.source = savedSource;
            filterCardsRef[0] = build21FiltersAccordion(activity, filtersAccordionContainer, density, theme, onFilterChanged);
            int rCount = updateFilterVisibility(activity, currentCriteria.source, filterCardsRef[0], filtersAccordionContainer, density);
            if (tvFiltersTitleRef[0] != null) tvFiltersTitleRef[0].setText("Configure Filters (" + rCount + ")");
            onFilterChanged.run();
            Toast.makeText(activity, "Reset all filters to default", Toast.LENGTH_SHORT).show();
        });

        btnApplyScan.setOnClickListener(v -> {
            // Auto-collapse filters on apply so preview is immediately prominent
            filtersAccordionContainer.setVisibility(View.GONE);
            filterActionRow.setVisibility(View.GONE);
            ivFiltersChevron.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHEVRON_DOWN, theme.textSecondary));
            onFilterChanged.run();
        });

        // ─────────────────────────────────────────────────────────────────────
        // STEP 3: CHOOSE ACTION (13 Actions, Collapsible)
        // ─────────────────────────────────────────────────────────────────────
        LinearLayout actionHeaderRow = new LinearLayout(activity);
        actionHeaderRow.setOrientation(LinearLayout.HORIZONTAL);
        actionHeaderRow.setGravity(Gravity.CENTER_VERTICAL);
        actionHeaderRow.setMinimumHeight((int) (48 * density));
        actionHeaderRow.setPadding(0, (int) (10 * density), 0, (int) (8 * density));
        actionHeaderRow.setClickable(true);
        actionHeaderRow.setFocusable(true);

        TextView badge3 = new TextView(activity);
        badge3.setText("3");
        badge3.setTextSize(11f);
        badge3.setTypeface(null, Typeface.BOLD);
        badge3.setTextColor(theme.onPrimary);
        badge3.setGravity(Gravity.CENTER);
        int b3Size = (int) (20 * density);
        LinearLayout.LayoutParams b3Lp = new LinearLayout.LayoutParams(b3Size, b3Size);
        b3Lp.rightMargin = (int) (8 * density);
        badge3.setLayoutParams(b3Lp);
        badge3.setBackground(createRoundedDrawable(theme.primary, 10 * density));
        actionHeaderRow.addView(badge3);

        TextView tvActionsTitle = new TextView(activity);
        tvActionsTitle.setText("Choose Action (16)");
        tvActionsTitle.setTextSize(14f);
        tvActionsTitle.setTypeface(null, Typeface.BOLD);
        tvActionsTitle.setTextColor(theme.textPrimary);
        actionHeaderRow.addView(tvActionsTitle);

        TextView tvActionsActiveBadge = new TextView(activity);
        tvActionsActiveBadge.setText("0 selected");
        tvActionsActiveBadge.setTextSize(10.5f);
        tvActionsActiveBadge.setTypeface(null, Typeface.BOLD);
        tvActionsActiveBadge.setTextColor(theme.onPrimaryContainer);
        tvActionsActiveBadge.setBackground(createRoundedDrawable(theme.primaryContainer, 10 * density));
        int aabPadH = (int) (7 * density);
        int aabPadV = (int) (2 * density);
        tvActionsActiveBadge.setPadding(aabPadH, aabPadV, aabPadH, aabPadV);
        LinearLayout.LayoutParams aabLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        aabLp.leftMargin = (int) (8 * density);
        tvActionsActiveBadge.setLayoutParams(aabLp);
        actionHeaderRow.addView(tvActionsActiveBadge);

        View actionHeaderSpacer = new View(activity);
        actionHeaderRow.addView(actionHeaderSpacer, new LinearLayout.LayoutParams(0, 0, 1f));

        ImageView ivActionsChevron = new ImageView(activity);
        ivActionsChevron.setTag("no_avatar");
        ivActionsChevron.setContentDescription("collapse");
        ivActionsChevron.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHEVRON_UP, theme.textSecondary));
        ivActionsChevron.setLayoutParams(new LinearLayout.LayoutParams((int) (20 * density), (int) (20 * density)));
        actionHeaderRow.addView(ivActionsChevron);

        rightPane.addView(actionHeaderRow);

        ItemsProvider selectedItemsProvider = () -> {
            List<StorageScanner.MediaItem> list = new ArrayList<>();
            for (StorageScanner.MediaItem it : allQueriedItems) {
                if (selectedMediaKeys.contains(getItemKey(it))) {
                    list.add(it);
                }
            }
            return list;
        };

        LinearLayout actionGrid = buildActionButtonsGrid(activity, density, theme, selectedItemsProvider, runScanRef, actionButtonsMap);
        updateActionStates(currentCriteria.source, currentCriteria, actionButtonsMap);
        rightPane.addView(actionGrid);

        if (!isLarge) {
            // Keep Step 3 inline on phones and collapsed until expanded so results stay above the fold without a bottom bar.
            actionGrid.setVisibility(View.GONE);
            ivActionsChevron.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHEVRON_DOWN, theme.textSecondary));
        }

        actionHeaderRow.setOnClickListener(v -> {
            boolean isExpanded = (actionGrid.getVisibility() == View.VISIBLE);
            if (isExpanded) {
                actionGrid.setVisibility(View.GONE);
                ivActionsChevron.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHEVRON_DOWN, theme.textSecondary));
            } else {
                actionGrid.setVisibility(View.VISIBLE);
                ivActionsChevron.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHEVRON_UP, theme.textSecondary));
            }
        });

        // Visual Material Progress Bar
        sProgressBar = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        sProgressBar.setIndeterminate(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            sProgressBar.setIndeterminateTintList(ColorStateList.valueOf(theme.primary));
        }
        sProgressBar.setVisibility(View.GONE);
        LinearLayout.LayoutParams pbLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (4 * density));
        pbLp.topMargin = (int) (8 * density);
        pbLp.bottomMargin = (int) (4 * density);
        sProgressBar.setLayoutParams(pbLp);
        rightPane.addView(sProgressBar);

        sTvProgressInfo = new TextView(activity);
        sTvProgressInfo.setTextSize(11.5f);
        sTvProgressInfo.setTextColor(theme.primary);
        sTvProgressInfo.setGravity(Gravity.CENTER);
        sTvProgressInfo.setVisibility(View.GONE);
        LinearLayout.LayoutParams piLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        piLp.topMargin = (int) (2 * density);
        piLp.bottomMargin = (int) (6 * density);
        sTvProgressInfo.setLayoutParams(piLp);
        rightPane.addView(sTvProgressInfo);

        // ─────────────────────────────────────────────────────────────────────
        // STEP 4: MATCHED MEDIA RESULTS
        // ─────────────────────────────────────────────────────────────────────
        LinearLayout resultsHeader = new LinearLayout(activity);
        resultsHeader.setOrientation(LinearLayout.VERTICAL);
        resultsHeader.setPadding(0, (int) (8 * density), 0, (int) (6 * density));

        LinearLayout resTitleRow = createSectionHeader(activity, 4, "Matched Media Results", density, theme);
        resultsHeader.addView(resTitleRow);

        HorizontalScrollView hControlsScroll = new HorizontalScrollView(activity);
        hControlsScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout.LayoutParams hctrlLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hctrlLp.topMargin = (int) (1 * density);
        hctrlLp.bottomMargin = (int) (5 * density);
        hControlsScroll.setLayoutParams(hctrlLp);

        LinearLayout controlsRow = new LinearLayout(activity);
        controlsRow.setOrientation(LinearLayout.HORIZONTAL);
        controlsRow.setGravity(Gravity.CENTER_VERTICAL);
        controlsRow.setPadding(0, (int) (2 * density), 0, (int) (2 * density));

        TextView btnSelectDuplicates = new TextView(activity);
        btnSelectDuplicatesRef[0] = btnSelectDuplicates;
        btnSelectDuplicates.setText("Duplicates");
        btnSelectDuplicates.setTextSize(12f);
        btnSelectDuplicates.setTypeface(null, Typeface.BOLD);
        btnSelectDuplicates.setTextColor(theme.primary);
        btnSelectDuplicates.setGravity(Gravity.CENTER);
        btnSelectDuplicates.setMinimumHeight((int) (40 * density));
        btnSelectDuplicates.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                theme.surfaceContainer, 0x225AE3CF, theme.cardBorder, (int) Math.max(1, density), 12 * density));
        btnSelectDuplicates.setPadding((int) (12 * density), (int) (8 * density), (int) (12 * density), (int) (8 * density));
        LinearLayout.LayoutParams dupLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dupLp.rightMargin = (int) (6 * density);
        btnSelectDuplicates.setLayoutParams(dupLp);
        btnSelectDuplicates.setClickable(true);
        btnSelectDuplicates.setFocusable(true);
        btnSelectDuplicates.setVisibility(View.GONE);
        controlsRow.addView(btnSelectDuplicates);

        TextView btnKeepRule = new TextView(activity);
        btnKeepRuleRef[0] = btnKeepRule;
        btnKeepRule.setText("Keep: " + activeKeepRuleRef[0].label);
        btnKeepRule.setTextSize(12f);
        btnKeepRule.setTypeface(null, Typeface.BOLD);
        btnKeepRule.setTextColor(theme.textPrimary);
        btnKeepRule.setGravity(Gravity.CENTER);
        btnKeepRule.setMinimumHeight((int) (40 * density));
        btnKeepRule.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                theme.surfaceContainer, 0x225AE3CF, theme.cardBorder, (int) Math.max(1, density), 12 * density));
        btnKeepRule.setPadding((int) (12 * density), (int) (8 * density), (int) (12 * density), (int) (8 * density));
        LinearLayout.LayoutParams keepLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        keepLp.rightMargin = (int) (6 * density);
        btnKeepRule.setLayoutParams(keepLp);
        btnKeepRule.setClickable(true);
        btnKeepRule.setFocusable(true);
        btnKeepRule.setVisibility(View.GONE);
        controlsRow.addView(btnKeepRule);

        TextView btnSelectAll = new TextView(activity);
        btnSelectAll.setText("All");
        btnSelectAll.setTextSize(12f);
        btnSelectAll.setTypeface(null, Typeface.BOLD);
        btnSelectAll.setTextColor(theme.textPrimary);
        btnSelectAll.setGravity(Gravity.CENTER);
        btnSelectAll.setMinimumHeight((int) (40 * density));
        btnSelectAll.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                theme.surfaceContainer, 0x225AE3CF, theme.cardBorder, (int) Math.max(1, density), 12 * density));
        btnSelectAll.setPadding((int) (14 * density), (int) (8 * density), (int) (14 * density), (int) (8 * density));
        LinearLayout.LayoutParams allLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        allLp.rightMargin = (int) (6 * density);
        btnSelectAll.setLayoutParams(allLp);
        btnSelectAll.setClickable(true);
        btnSelectAll.setFocusable(true);
        controlsRow.addView(btnSelectAll);

        TextView btnSmartBatch = new TextView(activity);
        btnSmartBatch.setText("Smart Batch");
        btnSmartBatch.setTextSize(12f);
        btnSmartBatch.setTypeface(null, Typeface.BOLD);
        btnSmartBatch.setTextColor(theme.onPrimaryContainer);
        btnSmartBatch.setGravity(Gravity.CENTER);
        btnSmartBatch.setMinimumHeight((int) (40 * density));
        btnSmartBatch.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                theme.primaryContainer, 0x225AE3CF, theme.cardBorderActive, (int) Math.max(1, density), 12 * density));
        btnSmartBatch.setPadding((int) (12 * density), (int) (8 * density), (int) (12 * density), (int) (8 * density));
        LinearLayout.LayoutParams batchLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        batchLp.rightMargin = (int) (6 * density);
        btnSmartBatch.setLayoutParams(batchLp);
        btnSmartBatch.setClickable(true);
        btnSmartBatch.setFocusable(true);
        controlsRow.addView(btnSmartBatch);

        TextView btnClearSelect = new TextView(activity);
        btnClearSelect.setText("None");
        btnClearSelect.setTextSize(12f);
        btnClearSelect.setTypeface(null, Typeface.BOLD);
        btnClearSelect.setTextColor(theme.textSecondary);
        btnClearSelect.setGravity(Gravity.CENTER);
        btnClearSelect.setMinimumHeight((int) (40 * density));
        btnClearSelect.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                theme.surfaceContainer, 0x225AE3CF, theme.cardBorder, (int) Math.max(1, density), 12 * density));
        btnClearSelect.setPadding((int) (12 * density), (int) (8 * density), (int) (12 * density), (int) (8 * density));
        LinearLayout.LayoutParams noneLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        noneLp.rightMargin = (int) (6 * density);
        btnClearSelect.setLayoutParams(noneLp);
        btnClearSelect.setClickable(true);
        btnClearSelect.setFocusable(true);
        controlsRow.addView(btnClearSelect);

        TextView btnSort = new TextView(activity);
        btnSort.setText(currentSortOrder.shortLabel);
        btnSort.setTextSize(12f);
        btnSort.setTypeface(null, Typeface.BOLD);
        btnSort.setTextColor(theme.textPrimary);
        btnSort.setGravity(Gravity.CENTER);
        btnSort.setMinimumHeight((int) (40 * density));
        btnSort.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                theme.surfaceContainer, 0x225AE3CF, theme.cardBorder, (int) Math.max(1, density), 12 * density));
        btnSort.setPadding((int) (12 * density), (int) (8 * density), (int) (12 * density), (int) (8 * density));
        Drawable sortVec = new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_SORT, theme.primary);
        sortVec.setBounds(0, 0, (int) (14 * density), (int) (14 * density));
        btnSort.setCompoundDrawables(sortVec, null, null, null);
        btnSort.setCompoundDrawablePadding((int) (5 * density));
        LinearLayout.LayoutParams sortLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sortLp.rightMargin = (int) (6 * density);
        btnSort.setLayoutParams(sortLp);
        btnSort.setClickable(true);
        btnSort.setFocusable(true);
        controlsRow.addView(btnSort);

        TextView btnToggleView = new TextView(activity);
        btnToggleView.setText(isGridViewRef[0] ? "Grid" : "List");
        btnToggleView.setTextSize(12f);
        btnToggleView.setTypeface(null, Typeface.BOLD);
        btnToggleView.setTextColor(theme.onPrimaryContainer);
        btnToggleView.setGravity(Gravity.CENTER);
        btnToggleView.setMinimumHeight((int) (40 * density));
        btnToggleView.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                theme.primaryContainer, 0x225AE3CF, theme.cardBorderActive, (int) Math.max(1, density), 12 * density));
        btnToggleView.setPadding((int) (12 * density), (int) (8 * density), (int) (12 * density), (int) (8 * density));
        Drawable viewVec = new MaterialVectorDrawable(
                isGridViewRef[0] ? MaterialVectorDrawable.TYPE_GRID : MaterialVectorDrawable.TYPE_LIST, theme.onPrimaryContainer);
        viewVec.setBounds(0, 0, (int) (14 * density), (int) (14 * density));
        btnToggleView.setCompoundDrawables(viewVec, null, null, null);
        btnToggleView.setCompoundDrawablePadding((int) (5 * density));
        btnToggleView.setClickable(true);
        btnToggleView.setFocusable(true);
        controlsRow.addView(btnToggleView);

        hControlsScroll.addView(controlsRow);
        resultsHeader.addView(hControlsScroll);

        tvResultsStatus.setText("Scanning items...");
        tvResultsStatus.setTextSize(12.5f);
        tvResultsStatus.setTextColor(theme.textSecondary);
        tvResultsStatus.setPadding(0, (int) (4 * density), 0, 0);
        resultsHeader.addView(tvResultsStatus);
        rightPane.addView(resultsHeader);

        rightPane.addView(resultsListContainer);



        updateSelectionSummaryRef[0] = () -> {
            int selCount = selectedMediaKeys.size();
            if (selCount <= 0) {
                tvActionsActiveBadge.setText("0 selected");
                return;
            }
            long selTotalBytes = 0;
            long selQuotaBytes = 0;
            for (StorageScanner.MediaItem it : allQueriedItems) {
                if (selectedMediaKeys.contains(getItemKey(it))) {
                    selTotalBytes += (it.sizeBytes > 0 ? it.sizeBytes : it.quotaBytes);
                    if (it.quotaBytes > 0) selQuotaBytes += it.quotaBytes;
                }
            }
            String selLabel = selCount + " sel • " + StorageScanner.formatBytes(selTotalBytes);
            if (selQuotaBytes > 0 && selQuotaBytes < selTotalBytes) {
                selLabel += " (" + StorageScanner.formatBytes(selQuotaBytes) + " quota)";
            }
            tvActionsActiveBadge.setText(selLabel);
        };

        btnSort.setOnClickListener(v -> {
            showSortPickerDialog(activity, () -> {
                btnSort.setText(currentSortOrder.shortLabel);
                sortMediaItems(allQueriedItems, currentSortOrder);
                currentPageRef[0] = 0;
                renderResults(activity, resultsListContainer, allQueriedItems, selectedMediaKeys, isGridViewRef[0], updateSelectionSummaryRef[0], density, theme, currentPageRef);
            }, density, theme);
        });

        btnSelectDuplicates.setOnClickListener(v -> {
            selectedMediaKeys.clear();
            for (StorageScanner.MediaItem it : allQueriedItems) {
                if (it.isDuplicate) {
                    selectedMediaKeys.add(getItemKey(it));
                }
            }
            updateSelectionSummaryRef[0].run();
            renderResults(activity, resultsListContainer, allQueriedItems, selectedMediaKeys, isGridViewRef[0], updateSelectionSummaryRef[0], density, theme, currentPageRef);
        });

        btnKeepRule.setOnClickListener(v -> {
            DuplicateFinder.KeepRule[] rules = DuplicateFinder.KeepRule.values();
            String[] labels = new String[rules.length];
            int checked = 0;
            for (int i = 0; i < rules.length; i++) {
                labels[i] = rules[i].label;
                if (rules[i] == activeKeepRuleRef[0]) checked = i;
            }
            MorpheUiPrimitives.showStyledAlertDialog(
                    activity,
                    new android.app.AlertDialog.Builder(activity)
                            .setTitle("Keep one item per duplicate set")
                            .setSingleChoiceItems(labels, checked, (dlg, which) -> {
                                DuplicateFinder.KeepRule chosen = rules[which];
                                activeKeepRuleRef[0] = chosen;
                                DuplicateFinder.ScanState st = DuplicateFinder.getLastScanState();
                                if (st != null && !st.clusters.isEmpty()) {
                                    List<StorageScanner.MediaItem> reranked =
                                            DuplicateFinder.applyKeepRule(st.clusters, chosen);
                                    DuplicateFinder.setLastScanState(new DuplicateFinder.ScanState(
                                            st.accountId, st.threshold, st.compareLimit,
                                            chosen, st.clusters, st.scannedAtMs));
                                    allQueriedItems = new ArrayList<>(reranked);
                                    selectedMediaKeys.clear();
                                    for (StorageScanner.MediaItem it : allQueriedItems) {
                                        if (it.isDuplicate) {
                                            selectedMediaKeys.add(getItemKey(it));
                                        }
                                    }
                                    renderCurrentItems.run();
                                }
                                dlg.dismiss();
                            })
                            .setNegativeButton("Cancel", null));
        });

        btnSelectAll.setOnClickListener(v -> {
            for (StorageScanner.MediaItem it : allQueriedItems) {
                selectedMediaKeys.add(getItemKey(it));
            }
            updateSelectionSummaryRef[0].run();
            renderResults(activity, resultsListContainer, allQueriedItems, selectedMediaKeys, isGridViewRef[0], updateSelectionSummaryRef[0], density, theme, currentPageRef);
        });

        btnSmartBatch.setOnClickListener(v -> {
            showSmartBatchPickerDialog(activity, density, theme, allQueriedItems, selectedMediaKeys, () -> {
                updateSelectionSummaryRef[0].run();
                renderResults(activity, resultsListContainer, allQueriedItems, selectedMediaKeys, isGridViewRef[0], updateSelectionSummaryRef[0], density, theme, currentPageRef);
            });
        });

        btnClearSelect.setOnClickListener(v -> {
            selectedMediaKeys.clear();
            updateSelectionSummaryRef[0].run();
            renderResults(activity, resultsListContainer, allQueriedItems, selectedMediaKeys, isGridViewRef[0], updateSelectionSummaryRef[0], density, theme, currentPageRef);
        });

        btnToggleView.setOnClickListener(v -> {
            isGridViewRef[0] = !isGridViewRef[0];
            btnToggleView.setText(isGridViewRef[0] ? "Grid" : "List");
            Drawable tvVec = new MaterialVectorDrawable(
                    isGridViewRef[0] ? MaterialVectorDrawable.TYPE_GRID : MaterialVectorDrawable.TYPE_LIST, theme.onPrimaryContainer);
            tvVec.setBounds(0, 0, (int) (14 * density), (int) (14 * density));
            btnToggleView.setCompoundDrawables(tvVec, null, null, null);
            renderResults(activity, resultsListContainer, allQueriedItems, selectedMediaKeys, isGridViewRef[0], updateSelectionSummaryRef[0], density, theme, currentPageRef);
        });

        onRefreshRef[0] = () -> {
            currentCriteria = new StorageScanner.FilterCriteria();
            DuplicateFinder.setLastScanState(null);
            currentSortOrder = SortOrder.DATE_DESC;
            selectedMediaKeys.clear();
            if (btnSelectDuplicatesRef[0] != null) {
                btnSelectDuplicatesRef[0].setVisibility(View.GONE);
            }
            if (btnKeepRuleRef[0] != null) {
                btnKeepRuleRef[0].setVisibility(View.GONE);
            }
            if (updateSelectionSummaryRef[0] != null) updateSelectionSummaryRef[0].run();

            tvSourceActiveBadge.setText(currentCriteria.source.displayName);
            for (int j = 0; j < sources.length; j++) {
                boolean sel = (sources[j] == currentCriteria.source);
                sourceViews.get(j).setTextColor(sel ? theme.onPrimary : theme.textPrimary);
                sourceViews.get(j).setBackground(MorpheUiPrimitives.ripplePillDrawable(
                        sel ? theme.primary : theme.surfaceContainer,
                        0x225AE3CF,
                        sel ? theme.primary : theme.cardBorder,
                        (int) Math.max(1, density), 14 * density));
            }
            filterCardsRef[0] = build21FiltersAccordion(activity, filtersAccordionContainer, density, theme, onFilterChanged);
            int rCount = updateFilterVisibility(activity, currentCriteria.source, filterCardsRef[0], filtersAccordionContainer, density);
            if (tvFiltersTitleRef[0] != null) tvFiltersTitleRef[0].setText("Configure Filters (" + rCount + ")");
            updateActionStates(currentCriteria.source, currentCriteria, actionButtonsMap);
            if (updateChipsAndBadgeRef[0] != null) updateChipsAndBadgeRef[0].run();

            THREAD_POOL.execute(() -> {
                if (currentAccount != null) {
                    availableAlbums = StorageScanner.getAvailableAlbums(currentAccount);
                    if (sRepopulateAlbumCardsRunnable != null) {
                        sRepopulateAlbumCardsRunnable.run();
                    }
                }
            });

            if (runScanRef[0] != null) runScanRef[0].run();
        };
    }

    btnRefresh.setOnClickListener(v -> {
        if (onRefreshRef[0] != null) onRefreshRef[0].run();
        Toast.makeText(activity, "Toolkit refreshed", Toast.LENGTH_SHORT).show();
    });

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dialog.dismiss());
        }

        // Window size - Full-screen for phone, adaptive for tablet
        if (!isLarge) {
            MorpheUiPrimitives.applyEdgeToEdgeInsets(
                    root, topBar, mainScrollRef[0], tbPad, tbPadV, (int) (20 * density), statusBarHeight);
        }
        dialog.setContentView(root);
        dialog.setOnDismissListener(d -> {
            if (bannerListenerRef[0] != null) {
                MediaExportEngine.getInstance(activity).removeListener(bannerListenerRef[0]);
            }
            if (PhenotypeFlagManager.getCurrentOpenDialog() == dialog) {
                PhenotypeFlagManager.setCurrentOpenDialog(null);
            }
            sProgressBar = null;
            sTvProgressInfo = null;
            allQueriedItems.clear();
            availableAlbums.clear();
            sRepopulateAlbumCardsRunnable = null;
            currentCriteria = new StorageScanner.FilterCriteria();
            clearCache();
            sLockedFolderAuthenticated = false;
        });
        dialog.show();
        PhenotypeFlagManager.setCurrentOpenDialog(dialog);
        PhenotypeFlagManager.updateDockTabState(activity, PhenotypeFlagManager.DOCK_TAB_TOOLKIT);

        if (isLarge) {
            PhenotypeFlagManager.applyAdaptiveDialogBounds(dialog, activity);
        } else {
            Window win = dialog.getWindow();
            if (win != null) {
                win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                win.setGravity(Gravity.CENTER);
            }
        }

        // Restore persistent duplicate scan results if available, otherwise run initial scan
        DuplicateFinder.ScanState savedDupState = DuplicateFinder.getLastScanState();
        if (savedDupState != null && !savedDupState.clusters.isEmpty()
                && (currentAccount == null || currentAccount.accountId == savedDupState.accountId)) {
            currentCriteria.similarityThreshold = savedDupState.threshold;
            currentCriteria.compareLimit = savedDupState.compareLimit;
            activeKeepRuleRef[0] = savedDupState.keepRule;
            allQueriedItems = DuplicateFinder.applyKeepRule(savedDupState.clusters, activeKeepRuleRef[0]);
            selectedMediaKeys.clear();
            for (StorageScanner.MediaItem it : allQueriedItems) {
                if (it.isDuplicate) selectedMediaKeys.add(getItemKey(it));
            }
            if (sProgressBar != null) sProgressBar.setVisibility(View.GONE);
            renderCurrentItems.run();
        } else {
            runScanRef[0].run();
        }
    }

    private interface OnIndexSelectedListener {
        void onSelected(int index);
    }

    private static LinearLayout createStepBadgeWithLabel(Activity activity, String stepNum, String label, float density, Theme theme) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView badge = new TextView(activity);
        badge.setText(stepNum);
        badge.setTextSize(11f);
        badge.setTypeface(null, Typeface.BOLD);
        badge.setTextColor(theme.onPrimary);
        badge.setGravity(Gravity.CENTER);
        int bSize = (int) (20 * density);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(bSize, bSize);
        bLp.rightMargin = (int) (6 * density);
        badge.setLayoutParams(bLp);
        badge.setBackground(createRoundedDrawable(theme.primary, 10 * density));
        row.addView(badge);

        TextView tv = new TextView(activity);
        tv.setText(label);
        tv.setTextSize(11f);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setTextColor(theme.textPrimary);
        row.addView(tv);

        return row;
    }

    private static TextView createCanvasToolbarButton(Activity activity, String text, int textColor, float density, Theme theme) {
        TextView btn = new TextView(activity);
        btn.setText(text);
        btn.setTextSize(11f);
        btn.setTypeface(null, Typeface.BOLD);
        btn.setTextColor(textColor);
        btn.setBackground(createActionPillDrawable(theme.surfaceContainer, 8 * density));
        btn.setPadding((int) (8 * density), (int) (3 * density), (int) (8 * density), (int) (3 * density));
        btn.setClickable(true);
        btn.setFocusable(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = (int) (5 * density);
        btn.setLayoutParams(lp);
        return btn;
    }

    private static LinearLayout createSegmentedGroup(Activity activity, String[] options, int selectedIdx, float density, Theme theme, OnIndexSelectedListener listener) {
        LinearLayout group = new LinearLayout(activity);
        group.setOrientation(LinearLayout.HORIZONTAL);
        group.setBackground(createRoundedDrawable(theme.surface, 8 * density));
        group.setPadding((int) (2 * density), (int) (2 * density), (int) (2 * density), (int) (2 * density));

        List<TextView> pills = new ArrayList<>();
        final int[] currentIdx = new int[]{selectedIdx};

        Runnable updatePills = () -> {
            for (int i = 0; i < options.length; i++) {
                boolean sel = (i == currentIdx[0]);
                TextView p = pills.get(i);
                p.setTextColor(sel ? theme.onPrimary : theme.textSecondary);
                p.setBackground(createRoundedDrawable(sel ? theme.primary : Color.TRANSPARENT, 6 * density));
            }
        };

        for (int i = 0; i < options.length; i++) {
            final int idx = i;
            TextView p = new TextView(activity);
            p.setText(options[i]);
            p.setTextSize(10f);
            p.setTypeface(null, Typeface.BOLD);
            p.setSingleLine(true);
            p.setLines(1);
            p.setIncludeFontPadding(false);
            p.setGravity(Gravity.CENTER);
            p.setClickable(true);
            p.setFocusable(true);
            p.setPadding((int) (8 * density), (int) (4 * density), (int) (8 * density), (int) (4 * density));
            LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            p.setLayoutParams(pLp);
            p.setOnClickListener(v -> {
                currentIdx[0] = idx;
                updatePills.run();
                if (listener != null) listener.onSelected(idx);
            });
            pills.add(p);
            group.addView(p);
        }
        updatePills.run();
        return group;
    }

    private static EditText createFilterStudioInput(Activity activity, String placeholder, String initialText, float density, Theme theme, SimpleConsumer onText, Runnable onFilterChanged) {
        EditText et = new EditText(activity);
        et.setHint(placeholder);
        et.setHintTextColor(theme.textTertiary);
        et.setTextColor(theme.textPrimary);
        et.setTextSize(11f);
        et.setSingleLine(true);
        et.setBackground(createRoundedDrawable(theme.searchInputBg, 6 * density));
        int padH = (int) (8 * density);
        int padV = (int) (4 * density);
        et.setPadding(padH, padV, padH, padV);
        if (initialText != null && !initialText.isEmpty()) et.setText(initialText);
        et.addTextChangedListener(new DebounceWatcher(onText, onFilterChanged));
        return et;
    }

    private static void showTabletAlbumSelectionDialog(Activity activity, Theme theme, float density, Runnable onFilterChanged) {
        Dialog d = new Dialog(activity);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(createRoundedDrawable(theme.surface, 16 * density));
        int p = (int) (18 * density);
        box.setPadding(p, p, p, (int) (14 * density));

        TextView tvTitle = new TextView(activity);
        tvTitle.setText("Select Target Albums");
        tvTitle.setTextSize(15f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setTextColor(theme.textPrimary);
        box.addView(tvTitle);

        ScrollView scroll = new ScrollView(activity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams((int) (380 * density), (int) (300 * density)));
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);

        populateAlbumCheckboxes(activity, theme, content, () -> {}, false, onFilterChanged);
        box.addView(scroll);

        TextView btnDone = new TextView(activity);
        btnDone.setText("Done");
        btnDone.setTextSize(12.5f);
        btnDone.setTypeface(null, Typeface.BOLD);
        btnDone.setTextColor(theme.onPrimary);
        btnDone.setGravity(Gravity.CENTER);
        btnDone.setBackground(createActionPillDrawable(theme.primary, 10 * density));
        btnDone.setPadding((int) (16 * density), (int) (8 * density), (int) (16 * density), (int) (8 * density));
        btnDone.setOnClickListener(v -> d.dismiss());
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnLp.topMargin = (int) (12 * density);
        btnDone.setLayoutParams(btnLp);
        box.addView(btnDone);

        d.setContentView(box);
        if (d.getWindow() != null) d.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        d.show();
    }

    private static void buildTabletStudioLayout(
            Activity activity, LinearLayout root, float density, Theme theme,
            TextView tvScanButtonLabel, TextView tvResultsStatus, LinearLayout resultsListContainer,
            Map<String, TextView> actionButtonsMap, Set<String> selectedMediaKeys,
            boolean[] isGridViewRef, int[] currentPageRef, Runnable[] runScanRef,
            Runnable[] updateSelectionSummaryRef, Runnable[] onRefreshRef) {

        int p16 = (int) (16 * density);
        int p6 = (int) (6 * density);

        Runnable onFilterChanged = () -> {
            updateActionStates(currentCriteria.source, currentCriteria, actionButtonsMap);
            if (runScanRef[0] != null) runScanRef[0].run();
        };

        // ─────────────────────────────────────────────────────────────────────
        // STEP 1: CHOOSE SOURCE (7 Symmetrical Pills with Icons)
        // ─────────────────────────────────────────────────────────────────────
        LinearLayout sourceRow = new LinearLayout(activity);
        sourceRow.setOrientation(LinearLayout.HORIZONTAL);
        sourceRow.setGravity(Gravity.CENTER_VERTICAL);
        sourceRow.setPadding(p16, p6, p16, p6);
        sourceRow.setBackgroundColor(theme.surfaceContainer);

        LinearLayout step1Header = createStepBadgeWithLabel(activity, "1", "SOURCE", density, theme);
        LinearLayout.LayoutParams s1HdrLp = new LinearLayout.LayoutParams((int) (96 * density), ViewGroup.LayoutParams.WRAP_CONTENT);
        step1Header.setLayoutParams(s1HdrLp);
        sourceRow.addView(step1Header);

        LinearLayout pillsContainer = new LinearLayout(activity);
        pillsContainer.setOrientation(LinearLayout.HORIZONTAL);
        pillsContainer.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final StorageScanner.SourceType[] sources = StorageScanner.SourceType.values();
        final int[] sourceIcons = new int[]{
                MaterialVectorDrawable.TYPE_PHOTO,
                MaterialVectorDrawable.TYPE_SEARCH,
                MaterialVectorDrawable.TYPE_FOLDER,
                MaterialVectorDrawable.TYPE_SHARE,
                MaterialVectorDrawable.TYPE_STAR,
                MaterialVectorDrawable.TYPE_DELETE,
                MaterialVectorDrawable.TYPE_LOCK
        };

        final List<TextView> sourceViews = new ArrayList<>();
        Runnable updateSourceStyles = () -> {
            for (int i = 0; i < sources.length; i++) {
                boolean isSelected = (sources[i] == currentCriteria.source);
                TextView pill = sourceViews.get(i);
                pill.setTextColor(isSelected ? theme.onPrimary : theme.textSecondary);
                pill.setBackground(createRoundedDrawable(isSelected ? theme.primary : theme.surface, 10 * density));
                MaterialVectorDrawable d = new MaterialVectorDrawable(sourceIcons[i], isSelected ? theme.onPrimary : theme.textSecondary);
                d.setBounds(0, 0, (int) (13 * density), (int) (13 * density));
                pill.setCompoundDrawables(d, null, null, null);
            }
        };

        for (int i = 0; i < sources.length; i++) {
            final StorageScanner.SourceType src = sources[i];
            TextView pill = new TextView(activity);
            pill.setText(src.displayName);
            pill.setTextSize(11f);
            pill.setTypeface(null, Typeface.BOLD);
            pill.setGravity(Gravity.CENTER);
            pill.setClickable(true);
            pill.setFocusable(true);
            pill.setSingleLine(true);
            pill.setEllipsize(TextUtils.TruncateAt.END);
            pill.setMinHeight((int) (32 * density));
            pill.setCompoundDrawablePadding((int) (4 * density));
            int padH = (int) (4 * density);
            int padV = (int) (4 * density);
            pill.setPadding(padH, padV, padH, padV);

            LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i < sources.length - 1) pLp.rightMargin = (int) (5 * density);
            pill.setLayoutParams(pLp);

            sourceViews.add(pill);
            pillsContainer.addView(pill);

            pill.setOnClickListener(v -> {
                Runnable applySourceChange = () -> {
                    currentCriteria.source = src;
                    updateSourceStyles.run();
                    updateActionStates(src, currentCriteria, actionButtonsMap);
                    onFilterChanged.run();
                };

                if (src == StorageScanner.SourceType.LOCKED && !sLockedFolderAuthenticated) {
                    authenticateLockedFolderAccess(activity, () -> {
                        sLockedFolderAuthenticated = true;
                        applySourceChange.run();
                    }, () -> {
                        Toast.makeText(activity, "Biometric authentication required to view Locked Folder", Toast.LENGTH_SHORT).show();
                    });
                    return;
                }
                applySourceChange.run();
            });
        }
        updateSourceStyles.run();
        sourceRow.addView(pillsContainer);
        root.addView(sourceRow);

        View div1 = new View(activity);
        div1.setBackgroundColor(theme.outline);
        div1.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (1 * density)));
        root.addView(div1);

        // ─────────────────────────────────────────────────────────────────────
        // STEP 2: FILTERS STUDIO (4 Category Tabs & Compact Inspector Panel)
        // ─────────────────────────────────────────────────────────────────────
        LinearLayout filterStudioContainer = new LinearLayout(activity);
        filterStudioContainer.setOrientation(LinearLayout.VERTICAL);
        filterStudioContainer.setPadding(p16, (int) (6 * density), p16, (int) (6 * density));

        LinearLayout fsTopBar = new LinearLayout(activity);
        fsTopBar.setOrientation(LinearLayout.HORIZONTAL);
        fsTopBar.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams fsTbLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fsTbLp.bottomMargin = (int) (6 * density);
        fsTopBar.setLayoutParams(fsTbLp);

        LinearLayout step2Header = createStepBadgeWithLabel(activity, "2", "FILTERS STUDIO", density, theme);
        fsTopBar.addView(step2Header);

        TextView tvStudioBadge = new TextView(activity);
        tvStudioBadge.setText("18 Available • 0 Active");
        tvStudioBadge.setTextSize(10f);
        tvStudioBadge.setTypeface(null, Typeface.BOLD);
        tvStudioBadge.setTextColor(theme.onPrimaryContainer);
        tvStudioBadge.setBackground(createRoundedDrawable(theme.primaryContainer, 8 * density));
        int sPadH = (int) (8 * density);
        int sPadV = (int) (2.5f * density);
        tvStudioBadge.setPadding(sPadH, sPadV, sPadH, sPadV);
        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sbLp.leftMargin = (int) (8 * density);
        tvStudioBadge.setLayoutParams(sbLp);
        fsTopBar.addView(tvStudioBadge);

        TextView btnResetFilters = new TextView(activity);
        btnResetFilters.setText("Reset");
        btnResetFilters.setTextSize(10.5f);
        btnResetFilters.setTypeface(null, Typeface.BOLD);
        btnResetFilters.setTextColor(theme.primary);
        btnResetFilters.setBackground(createActionPillDrawable(theme.surfaceContainer, 8 * density));
        btnResetFilters.setPadding((int) (8 * density), (int) (2.5f * density), (int) (8 * density), (int) (2.5f * density));
        btnResetFilters.setClickable(true);
        LinearLayout.LayoutParams rfbLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rfbLp.leftMargin = (int) (6 * density);
        btnResetFilters.setLayoutParams(rfbLp);
        fsTopBar.addView(btnResetFilters);

        View fsSpacer = new View(activity);
        fsTopBar.addView(fsSpacer, new LinearLayout.LayoutParams(0, 0, 1f));

        LinearLayout categoryTabsGroup = new LinearLayout(activity);
        categoryTabsGroup.setOrientation(LinearLayout.HORIZONTAL);
        categoryTabsGroup.setBackground(createRoundedDrawable(theme.surfaceContainer, 10 * density));
        categoryTabsGroup.setPadding((int) (2 * density), (int) (2 * density), (int) (2 * density), (int) (2 * density));

        String[] categoryTitles = new String[]{
                "Time & Dimensions (4)",
                "Media & Storage (4)",
                "Status & Flags (6)",
                "Search & Sort (4)"
        };
        int[] categoryIcons = new int[]{
                MaterialVectorDrawable.TYPE_CALENDAR,
                MaterialVectorDrawable.TYPE_TAG,
                MaterialVectorDrawable.TYPE_SHIELD,
                MaterialVectorDrawable.TYPE_SORT
        };

        final int[] activeTabIdx = new int[]{0};
        final List<TextView> categoryTabViews = new ArrayList<>();
        final List<View> categoryPanels = new ArrayList<>();

        FrameLayout panelsContainer = new FrameLayout(activity);
        panelsContainer.setBackground(createRoundedDrawable(theme.surfaceContainer, 12 * density));
        panelsContainer.setPadding((int) (10 * density), (int) (8 * density), (int) (10 * density), (int) (8 * density));
        panelsContainer.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Runnable updateTabStyles = () -> {
            for (int t = 0; t < categoryTitles.length; t++) {
                boolean active = (t == activeTabIdx[0]);
                TextView tabBtn = categoryTabViews.get(t);
                tabBtn.setTextColor(active ? theme.onPrimary : theme.textSecondary);
                tabBtn.setBackground(createRoundedDrawable(active ? theme.primary : Color.TRANSPARENT, 8 * density));
                MaterialVectorDrawable d = new MaterialVectorDrawable(categoryIcons[t], active ? theme.onPrimary : theme.textSecondary);
                d.setBounds(0, 0, (int) (12 * density), (int) (12 * density));
                tabBtn.setCompoundDrawables(d, null, null, null);
                categoryPanels.get(t).setVisibility(active ? View.VISIBLE : View.GONE);
            }
        };

        for (int t = 0; t < categoryTitles.length; t++) {
            final int tabIdx = t;
            TextView tabBtn = new TextView(activity);
            tabBtn.setText(categoryTitles[t]);
            tabBtn.setTextSize(11f);
            tabBtn.setTypeface(null, Typeface.BOLD);
            tabBtn.setGravity(Gravity.CENTER);
            tabBtn.setClickable(true);
            tabBtn.setFocusable(true);
            tabBtn.setCompoundDrawablePadding((int) (4 * density));
            tabBtn.setPadding((int) (10 * density), (int) (5 * density), (int) (10 * density), (int) (5 * density));
            categoryTabViews.add(tabBtn);
            categoryTabsGroup.addView(tabBtn);

            tabBtn.setOnClickListener(v -> {
                activeTabIdx[0] = tabIdx;
                updateTabStyles.run();
            });
        }
        fsTopBar.addView(categoryTabsGroup);
        filterStudioContainer.addView(fsTopBar);

        Runnable updateFilterBadge = () -> {
            int active = getActiveFilterList(currentCriteria).size();
            tvStudioBadge.setText("18 Available • " + active + " Active");
        };

        // ── Panel 0: Time & Dimensions ──
        LinearLayout panelTimeSize = new LinearLayout(activity);
        panelTimeSize.setOrientation(LinearLayout.HORIZONTAL);
        panelTimeSize.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Left 56%: Date Interval (Generous width to accommodate dual segmented groups & pickers)
        LinearLayout p0Left = new LinearLayout(activity);
        p0Left.setOrientation(LinearLayout.VERTICAL);
        p0Left.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.25f));

        LinearLayout p0DateHdr = new LinearLayout(activity);
        p0DateHdr.setOrientation(LinearLayout.HORIZONTAL);
        p0DateHdr.setGravity(Gravity.CENTER_VERTICAL);
        p0DateHdr.setPadding(0, 0, 0, (int) (3 * density));

        TextView tvDateIntervalTitle = new TextView(activity);
        tvDateIntervalTitle.setText("Date Interval");
        tvDateIntervalTitle.setTextSize(11f);
        tvDateIntervalTitle.setTypeface(null, Typeface.BOLD);
        tvDateIntervalTitle.setTextColor(theme.textPrimary);
        MaterialVectorDrawable calIcn = new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CALENDAR, theme.primary);
        calIcn.setBounds(0, 0, (int) (12 * density), (int) (12 * density));
        tvDateIntervalTitle.setCompoundDrawables(calIcn, null, null, null);
        tvDateIntervalTitle.setCompoundDrawablePadding((int) (4 * density));
        p0DateHdr.addView(tvDateIntervalTitle);

        View p0dHdrSpacer = new View(activity);
        p0DateHdr.addView(p0dHdrSpacer, new LinearLayout.LayoutParams(0, 0, 1f));

        LinearLayout grpRange = createSegmentedGroup(activity, new String[]{"Include", "Exclude"},
                "exclude".equals(currentCriteria.intervalType) ? 1 : 0, density, theme, idx -> {
                    currentCriteria.intervalType = (idx == 1) ? "exclude" : "include";
                    updateFilterBadge.run();
                    onFilterChanged.run();
                });
        LinearLayout.LayoutParams grpRangeLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        grpRangeLp.rightMargin = (int) (4 * density);
        grpRange.setLayoutParams(grpRangeLp);
        p0DateHdr.addView(grpRange);

        LinearLayout grpDateType = createSegmentedGroup(activity, new String[]{"Taken", "Uploaded"},
                "uploaded".equals(currentCriteria.dateType) ? 1 : 0, density, theme, idx -> {
                    currentCriteria.dateType = (idx == 1) ? "uploaded" : "taken";
                    updateFilterBadge.run();
                    onFilterChanged.run();
                });
        p0DateHdr.addView(grpDateType);
        p0Left.addView(p0DateHdr);

        // Date Pickers Row (From -> To [Clear])
        LinearLayout p0DateRow = new LinearLayout(activity);
        p0DateRow.setOrientation(LinearLayout.HORIZONTAL);
        p0DateRow.setGravity(Gravity.CENTER_VERTICAL);

        SimpleDateFormat dFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat tFmt = new SimpleDateFormat("HH:mm", Locale.getDefault());

        TextView btnFrom = new TextView(activity);
        btnFrom.setText(currentCriteria.lowerBoundaryDate > 0
                ? (dFmt.format(new Date(currentCriteria.lowerBoundaryDate)) + " " + tFmt.format(new Date(currentCriteria.lowerBoundaryDate)))
                : "From: Any Date");
        btnFrom.setTextSize(10.5f);
        btnFrom.setTypeface(null, Typeface.BOLD);
        btnFrom.setTextColor(currentCriteria.lowerBoundaryDate > 0 ? theme.primary : theme.textSecondary);
        btnFrom.setBackground(createRoundedDrawable(theme.surface, 8 * density));
        btnFrom.setGravity(Gravity.CENTER);
        btnFrom.setPadding((int) (8 * density), (int) (5 * density), (int) (8 * density), (int) (5 * density));
        btnFrom.setClickable(true);
        LinearLayout.LayoutParams bfLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bfLp.rightMargin = (int) (4 * density);
        btnFrom.setLayoutParams(bfLp);
        p0DateRow.addView(btnFrom);

        TextView tvArrow = new TextView(activity);
        tvArrow.setText("→");
        tvArrow.setTextSize(11f);
        tvArrow.setTypeface(null, Typeface.BOLD);
        tvArrow.setTextColor(theme.textTertiary);
        tvArrow.setPadding((int) (2 * density), 0, (int) (2 * density), 0);
        p0DateRow.addView(tvArrow);

        TextView btnTo = new TextView(activity);
        btnTo.setText(currentCriteria.higherBoundaryDate > 0
                ? (dFmt.format(new Date(currentCriteria.higherBoundaryDate)) + " " + tFmt.format(new Date(currentCriteria.higherBoundaryDate)))
                : "To: Any Date");
        btnTo.setTextSize(10.5f);
        btnTo.setTypeface(null, Typeface.BOLD);
        btnTo.setTextColor(currentCriteria.higherBoundaryDate > 0 ? theme.primary : theme.textSecondary);
        btnTo.setBackground(createRoundedDrawable(theme.surface, 8 * density));
        btnTo.setGravity(Gravity.CENTER);
        btnTo.setPadding((int) (8 * density), (int) (5 * density), (int) (8 * density), (int) (5 * density));
        btnTo.setClickable(true);
        LinearLayout.LayoutParams btLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        btLp.leftMargin = (int) (4 * density);
        btLp.rightMargin = (int) (6 * density);
        btnTo.setLayoutParams(btLp);
        p0DateRow.addView(btnTo);

        TextView btnDateClear = new TextView(activity);
        btnDateClear.setText("Clear");
        btnDateClear.setTextSize(10.5f);
        btnDateClear.setTypeface(null, Typeface.BOLD);
        btnDateClear.setTextColor(theme.isDark ? 0xFFFFB4AB : 0xFFBA1A1A);
        btnDateClear.setBackground(createActionPillDrawable(theme.surface, 8 * density));
        btnDateClear.setPadding((int) (8 * density), (int) (5 * density), (int) (8 * density), (int) (5 * density));
        btnDateClear.setClickable(true);
        p0DateRow.addView(btnDateClear);

        btnFrom.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            if (currentCriteria.lowerBoundaryDate > 0) c.setTimeInMillis(currentCriteria.lowerBoundaryDate);
            DatePickerDialog dpd = new DatePickerDialog(activity, (view, year, month, dayOfMonth) -> {
                c.set(Calendar.YEAR, year);
                c.set(Calendar.MONTH, month);
                c.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                TimePickerDialog tpd = new TimePickerDialog(activity, (view2, hourOfDay, minute) -> {
                    c.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    c.set(Calendar.MINUTE, minute);
                    currentCriteria.lowerBoundaryDate = c.getTimeInMillis();
                    btnFrom.setText(dFmt.format(c.getTime()) + " " + tFmt.format(c.getTime()));
                    btnFrom.setTextColor(theme.primary);
                    updateFilterBadge.run();
                    onFilterChanged.run();
                }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true);
                tpd.show();
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
            dpd.show();
        });

        btnTo.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            if (currentCriteria.higherBoundaryDate > 0) c.setTimeInMillis(currentCriteria.higherBoundaryDate);
            DatePickerDialog dpd = new DatePickerDialog(activity, (view, year, month, dayOfMonth) -> {
                c.set(Calendar.YEAR, year);
                c.set(Calendar.MONTH, month);
                c.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                TimePickerDialog tpd = new TimePickerDialog(activity, (view2, hourOfDay, minute) -> {
                    c.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    c.set(Calendar.MINUTE, minute);
                    currentCriteria.higherBoundaryDate = c.getTimeInMillis();
                    btnTo.setText(dFmt.format(c.getTime()) + " " + tFmt.format(c.getTime()));
                    btnTo.setTextColor(theme.primary);
                    updateFilterBadge.run();
                    onFilterChanged.run();
                }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true);
                tpd.show();
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
            dpd.show();
        });

        btnDateClear.setOnClickListener(v -> {
            currentCriteria.lowerBoundaryDate = 0;
            currentCriteria.higherBoundaryDate = 0;
            btnFrom.setText("From: Any Date");
            btnFrom.setTextColor(theme.textSecondary);
            btnTo.setText("To: Any Date");
            btnTo.setTextColor(theme.textSecondary);
            updateFilterBadge.run();
            onFilterChanged.run();
        });

        p0Left.addView(p0DateRow);
        panelTimeSize.addView(p0Left);

        View p0Div = new View(activity);
        p0Div.setBackgroundColor(theme.outline);
        LinearLayout.LayoutParams p0DivLp = new LinearLayout.LayoutParams((int) (1 * density), ViewGroup.LayoutParams.MATCH_PARENT);
        p0DivLp.leftMargin = (int) (12 * density);
        p0DivLp.rightMargin = (int) (12 * density);
        p0Div.setLayoutParams(p0DivLp);
        panelTimeSize.addView(p0Div);

        // Right 50%: Size, Resolution, Duration (3 sub-columns)
        LinearLayout p0Right = new LinearLayout(activity);
        p0Right.setOrientation(LinearLayout.HORIZONTAL);
        p0Right.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        // Subcol 1: Size (MB)
        LinearLayout colSize = new LinearLayout(activity);
        colSize.setOrientation(LinearLayout.VERTICAL);
        colSize.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView tvSizeTitle = new TextView(activity);
        tvSizeTitle.setText("Size (MB)");
        tvSizeTitle.setTextSize(10.5f);
        tvSizeTitle.setTypeface(null, Typeface.BOLD);
        tvSizeTitle.setTextColor(theme.textPrimary);
        colSize.addView(tvSizeTitle);
        LinearLayout rowSizeIn = new LinearLayout(activity);
        rowSizeIn.setOrientation(LinearLayout.HORIZONTAL);
        rowSizeIn.setGravity(Gravity.CENTER_VERTICAL);
        EditText etMinSize = createFilterStudioInput(activity, "> Min", currentCriteria.lowerBoundarySize > 0 ? StorageScanner.formatBytes(currentCriteria.lowerBoundarySize) : "", density, theme, s -> {
            currentCriteria.lowerBoundarySize = parseBytesInput(s);
            updateFilterBadge.run();
        }, onFilterChanged);
        EditText etMaxSize = createFilterStudioInput(activity, "< Max", currentCriteria.higherBoundarySize > 0 ? StorageScanner.formatBytes(currentCriteria.higherBoundarySize) : "", density, theme, s -> {
            currentCriteria.higherBoundarySize = parseBytesInput(s);
            updateFilterBadge.run();
        }, onFilterChanged);
        etMinSize.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        etMaxSize.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        rowSizeIn.addView(etMinSize);
        TextView tvSizeDash = new TextView(activity);
        tvSizeDash.setText("–");
        tvSizeDash.setTextColor(theme.textTertiary);
        tvSizeDash.setPadding((int) (2 * density), 0, (int) (2 * density), 0);
        rowSizeIn.addView(tvSizeDash);
        rowSizeIn.addView(etMaxSize);
        colSize.addView(rowSizeIn);
        LinearLayout.LayoutParams csLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        csLp.rightMargin = (int) (6 * density);
        colSize.setLayoutParams(csLp);
        p0Right.addView(colSize);

        // Subcol 2: Resolution
        LinearLayout colRes = new LinearLayout(activity);
        colRes.setOrientation(LinearLayout.VERTICAL);
        colRes.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView tvResTitle = new TextView(activity);
        tvResTitle.setText("Resolution");
        tvResTitle.setTextSize(10.5f);
        tvResTitle.setTypeface(null, Typeface.BOLD);
        tvResTitle.setTextColor(theme.textPrimary);
        colRes.addView(tvResTitle);
        LinearLayout rowResIn = new LinearLayout(activity);
        rowResIn.setOrientation(LinearLayout.HORIZONTAL);
        rowResIn.setGravity(Gravity.CENTER_VERTICAL);
        EditText etMinRes = createFilterStudioInput(activity, "Min px", currentCriteria.minWidth > 0 ? String.valueOf(currentCriteria.minWidth) : "", density, theme, s -> {
            try { currentCriteria.minWidth = Integer.parseInt(s); } catch (Exception e) { currentCriteria.minWidth = 0; }
            updateFilterBadge.run();
        }, onFilterChanged);
        EditText etMaxRes = createFilterStudioInput(activity, "Max px", currentCriteria.maxWidth > 0 ? String.valueOf(currentCriteria.maxWidth) : "", density, theme, s -> {
            try { currentCriteria.maxWidth = Integer.parseInt(s); } catch (Exception e) { currentCriteria.maxWidth = 0; }
            updateFilterBadge.run();
        }, onFilterChanged);
        etMinRes.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        etMaxRes.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        rowResIn.addView(etMinRes);
        TextView tvResX = new TextView(activity);
        tvResX.setText("×");
        tvResX.setTextColor(theme.textTertiary);
        tvResX.setPadding((int) (2 * density), 0, (int) (2 * density), 0);
        rowResIn.addView(tvResX);
        rowResIn.addView(etMaxRes);
        colRes.addView(rowResIn);
        LinearLayout.LayoutParams crLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        crLp.rightMargin = (int) (6 * density);
        colRes.setLayoutParams(crLp);
        p0Right.addView(colRes);

        // Subcol 3: Duration (s)
        LinearLayout colDur = new LinearLayout(activity);
        colDur.setOrientation(LinearLayout.VERTICAL);
        colDur.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView tvDurTitle = new TextView(activity);
        tvDurTitle.setText("Duration (s)");
        tvDurTitle.setTextSize(10.5f);
        tvDurTitle.setTypeface(null, Typeface.BOLD);
        tvDurTitle.setTextColor(theme.textPrimary);
        colDur.addView(tvDurTitle);
        LinearLayout rowDurIn = new LinearLayout(activity);
        rowDurIn.setOrientation(LinearLayout.HORIZONTAL);
        rowDurIn.setGravity(Gravity.CENTER_VERTICAL);
        EditText etMinDur = createFilterStudioInput(activity, "Min s", currentCriteria.minDuration > 0 ? String.valueOf(currentCriteria.minDuration) : "", density, theme, s -> {
            try { currentCriteria.minDuration = Float.parseFloat(s); } catch (Exception e) { currentCriteria.minDuration = 0; }
            updateFilterBadge.run();
        }, onFilterChanged);
        EditText etMaxDur = createFilterStudioInput(activity, "Max s", currentCriteria.maxDuration > 0 ? String.valueOf(currentCriteria.maxDuration) : "", density, theme, s -> {
            try { currentCriteria.maxDuration = Float.parseFloat(s); } catch (Exception e) { currentCriteria.maxDuration = 0; }
            updateFilterBadge.run();
        }, onFilterChanged);
        etMinDur.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        etMaxDur.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        rowDurIn.addView(etMinDur);
        TextView tvDurDash = new TextView(activity);
        tvDurDash.setText("–");
        tvDurDash.setTextColor(theme.textTertiary);
        tvDurDash.setPadding((int) (2 * density), 0, (int) (2 * density), 0);
        rowDurIn.addView(tvDurDash);
        rowDurIn.addView(etMaxDur);
        colDur.addView(rowDurIn);
        colDur.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        p0Right.addView(colDur);

        panelTimeSize.addView(p0Right);
        categoryPanels.add(panelTimeSize);
        panelsContainer.addView(panelTimeSize);

        // ── Panel 1: Media & Storage (4 Columns) ──
        LinearLayout panelMediaStorage = new LinearLayout(activity);
        panelMediaStorage.setOrientation(LinearLayout.HORIZONTAL);
        panelMediaStorage.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 1. Media Type
        LinearLayout colType = new LinearLayout(activity);
        colType.setOrientation(LinearLayout.VERTICAL);
        TextView tvType = new TextView(activity);
        tvType.setText("Media Type");
        tvType.setTextSize(10.5f);
        tvType.setTypeface(null, Typeface.BOLD);
        tvType.setTextColor(theme.textPrimary);
        colType.addView(tvType);
        int typeIdx = "image".equals(currentCriteria.mediaType) ? 1 : "video".equals(currentCriteria.mediaType) ? 2 : "live".equals(currentCriteria.mediaType) ? 3 : 0;
        colType.addView(createSegmentedGroup(activity, new String[]{"Any", "Photo", "Video", "Live"}, typeIdx, density, theme, idx -> {
            currentCriteria.mediaType = (idx == 1) ? "image" : (idx == 2) ? "video" : (idx == 3) ? "live" : null;
            updateFilterBadge.run();
            onFilterChanged.run();
        }));
        LinearLayout.LayoutParams ctLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        ctLp.rightMargin = (int) (6 * density);
        colType.setLayoutParams(ctLp);
        panelMediaStorage.addView(colType);

        // 2. Quality
        LinearLayout colQuality = new LinearLayout(activity);
        colQuality.setOrientation(LinearLayout.VERTICAL);
        TextView tvQual = new TextView(activity);
        tvQual.setText("Quality");
        tvQual.setTextSize(10.5f);
        tvQual.setTypeface(null, Typeface.BOLD);
        tvQual.setTextColor(theme.textPrimary);
        colQuality.addView(tvQual);
        int qualIdx = "original".equals(currentCriteria.quality) ? 1 : "storage-saver".equals(currentCriteria.quality) ? 2 : 0;
        colQuality.addView(createSegmentedGroup(activity, new String[]{"Any", "Original", "Saver"}, qualIdx, density, theme, idx -> {
            currentCriteria.quality = (idx == 1) ? "original" : (idx == 2) ? "storage-saver" : null;
            updateFilterBadge.run();
            onFilterChanged.run();
        }));
        LinearLayout.LayoutParams cqLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cqLp.rightMargin = (int) (6 * density);
        colQuality.setLayoutParams(cqLp);
        panelMediaStorage.addView(colQuality);

        // 3. Storage Quota (Space)
        LinearLayout colQuota = new LinearLayout(activity);
        colQuota.setOrientation(LinearLayout.VERTICAL);
        TextView tvQuota = new TextView(activity);
        tvQuota.setText("Storage Quota");
        tvQuota.setTextSize(10.5f);
        tvQuota.setTypeface(null, Typeface.BOLD);
        tvQuota.setTextColor(theme.textPrimary);
        colQuota.addView(tvQuota);
        int spaceIdx = (currentCriteria.space == StorageScanner.SpaceFilter.CONSUMING) ? 1 : (currentCriteria.space == StorageScanner.SpaceFilter.NON_CONSUMING) ? 2 : 0;
        colQuota.addView(createSegmentedGroup(activity, new String[]{"Any", "Consuming", "Free"}, spaceIdx, density, theme, idx -> {
            currentCriteria.space = (idx == 1) ? StorageScanner.SpaceFilter.CONSUMING : (idx == 2) ? StorageScanner.SpaceFilter.NON_CONSUMING : StorageScanner.SpaceFilter.ANY;
            updateFilterBadge.run();
            onFilterChanged.run();
        }));
        LinearLayout.LayoutParams cquLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cquLp.rightMargin = (int) (6 * density);
        colQuota.setLayoutParams(cquLp);
        panelMediaStorage.addView(colQuota);

        // 4. Similarity Threshold
        LinearLayout colSim = new LinearLayout(activity);
        colSim.setOrientation(LinearLayout.VERTICAL);
        TextView tvSim = new TextView(activity);
        tvSim.setText("Similarity Threshold");
        tvSim.setTextSize(10.5f);
        tvSim.setTypeface(null, Typeface.BOLD);
        tvSim.setTextColor(theme.textPrimary);
        colSim.addView(tvSim);
        EditText etSim = createFilterStudioInput(activity, "0.01 - 1.0 (e.g. 0.90)", currentCriteria.similarityThreshold > 0 ? String.valueOf(currentCriteria.similarityThreshold) : "", density, theme, s -> {
            try { currentCriteria.similarityThreshold = Float.parseFloat(s); } catch (Exception e) { currentCriteria.similarityThreshold = 0; }
            updateFilterBadge.run();
        }, onFilterChanged);
        colSim.addView(etSim);
        EditText etCompareCap = createFilterStudioInput(activity, "Compare Limit (100 - 50000)",
                String.valueOf(DuplicateFinder.clampCompareLimit(currentCriteria.compareLimit)),
                density, theme, s -> {
                    try {
                        currentCriteria.compareLimit = DuplicateFinder.clampCompareLimit(Integer.parseInt(s.trim()));
                    } catch (Exception e) {
                        currentCriteria.compareLimit = DuplicateFinder.DEFAULT_COMPARE_LIMIT;
                    }
                    updateFilterBadge.run();
                }, onFilterChanged);
        colSim.addView(etCompareCap);
        colSim.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        panelMediaStorage.addView(colSim);

        panelMediaStorage.setVisibility(View.GONE);
        categoryPanels.add(panelMediaStorage);
        panelsContainer.addView(panelMediaStorage);

        // ── Panel 2: Status & Flags (6 Columns) ──
        LinearLayout panelStatusFlags = new LinearLayout(activity);
        panelStatusFlags.setOrientation(LinearLayout.HORIZONTAL);
        panelStatusFlags.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 1. Backup
        LinearLayout colBackup = new LinearLayout(activity);
        colBackup.setOrientation(LinearLayout.VERTICAL);
        TextView tvBkp = new TextView(activity);
        tvBkp.setText("Backup");
        tvBkp.setTextSize(10.5f);
        tvBkp.setTypeface(null, Typeface.BOLD);
        tvBkp.setTextColor(theme.textPrimary);
        colBackup.addView(tvBkp);
        int bkpIdx = "full".equals(currentCriteria.uploadStatus) ? 1 : 0;
        colBackup.addView(createSegmentedGroup(activity, new String[]{"Any", "Cloud"}, bkpIdx, density, theme, idx -> {
            currentCriteria.uploadStatus = (idx == 1) ? "full" : null;
            updateFilterBadge.run();
            onFilterChanged.run();
        }));
        LinearLayout.LayoutParams cbkLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cbkLp.rightMargin = (int) (4 * density);
        colBackup.setLayoutParams(cbkLp);
        panelStatusFlags.addView(colBackup);

        // 2. Archive
        LinearLayout colArch = new LinearLayout(activity);
        colArch.setOrientation(LinearLayout.VERTICAL);
        TextView tvArch = new TextView(activity);
        tvArch.setText("Archive");
        tvArch.setTextSize(10.5f);
        tvArch.setTypeface(null, Typeface.BOLD);
        tvArch.setTextColor(theme.textPrimary);
        colArch.addView(tvArch);
        int archIdx = Boolean.TRUE.equals(currentCriteria.archived) ? 1 : 0;
        colArch.addView(createSegmentedGroup(activity, new String[]{"Active", "Archived"}, archIdx, density, theme, idx -> {
            currentCriteria.archived = (idx == 1) ? Boolean.TRUE : null;
            updateFilterBadge.run();
            onFilterChanged.run();
        }));
        LinearLayout.LayoutParams carLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        carLp.rightMargin = (int) (4 * density);
        colArch.setLayoutParams(carLp);
        panelStatusFlags.addView(colArch);

        // 3. Favorites
        LinearLayout colFav = new LinearLayout(activity);
        colFav.setOrientation(LinearLayout.VERTICAL);
        TextView tvFav = new TextView(activity);
        tvFav.setText("Favorites");
        tvFav.setTextSize(10.5f);
        tvFav.setTypeface(null, Typeface.BOLD);
        tvFav.setTextColor(theme.textPrimary);
        colFav.addView(tvFav);
        int favIdx = Boolean.TRUE.equals(currentCriteria.favorite) ? 1 : currentCriteria.excludeFavorites ? 2 : 0;
        colFav.addView(createSegmentedGroup(activity, new String[]{"Any", "Only", "Omit"}, favIdx, density, theme, idx -> {
            currentCriteria.favorite = (idx == 1) ? Boolean.TRUE : null;
            currentCriteria.excludeFavorites = (idx == 2);
            updateFilterBadge.run();
            onFilterChanged.run();
        }));
        LinearLayout.LayoutParams cfvLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cfvLp.rightMargin = (int) (4 * density);
        colFav.setLayoutParams(cfvLp);
        panelStatusFlags.addView(colFav);

        // 4. Shared
        LinearLayout colShared = new LinearLayout(activity);
        colShared.setOrientation(LinearLayout.VERTICAL);
        TextView tvSh = new TextView(activity);
        tvSh.setText("Shared");
        tvSh.setTextSize(10.5f);
        tvSh.setTypeface(null, Typeface.BOLD);
        tvSh.setTextColor(theme.textPrimary);
        colShared.addView(tvSh);
        int shIdx = currentCriteria.excludeShared ? 1 : 0;
        colShared.addView(createSegmentedGroup(activity, new String[]{"Include", "Omit"}, shIdx, density, theme, idx -> {
            currentCriteria.excludeShared = (idx == 1);
            updateFilterBadge.run();
            onFilterChanged.run();
        }));
        LinearLayout.LayoutParams cshLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cshLp.rightMargin = (int) (4 * density);
        colShared.setLayoutParams(cshLp);
        panelStatusFlags.addView(colShared);

        // 5. Ownership
        LinearLayout colOwn = new LinearLayout(activity);
        colOwn.setOrientation(LinearLayout.VERTICAL);
        TextView tvOwn = new TextView(activity);
        tvOwn.setText("Ownership");
        tvOwn.setTextSize(10.5f);
        tvOwn.setTypeface(null, Typeface.BOLD);
        tvOwn.setTextColor(theme.textPrimary);
        colOwn.addView(tvOwn);
        int ownIdx = Boolean.TRUE.equals(currentCriteria.owned) ? 1 : 0;
        colOwn.addView(createSegmentedGroup(activity, new String[]{"Any", "Mine"}, ownIdx, density, theme, idx -> {
            currentCriteria.owned = (idx == 1) ? Boolean.TRUE : null;
            updateFilterBadge.run();
            onFilterChanged.run();
        }));
        LinearLayout.LayoutParams coLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        coLp.rightMargin = (int) (4 * density);
        colOwn.setLayoutParams(coLp);
        panelStatusFlags.addView(colOwn);

        // 6. Location
        LinearLayout colLoc = new LinearLayout(activity);
        colLoc.setOrientation(LinearLayout.VERTICAL);
        TextView tvLoc = new TextView(activity);
        tvLoc.setText("Location");
        tvLoc.setTextSize(10.5f);
        tvLoc.setTypeface(null, Typeface.BOLD);
        tvLoc.setTextColor(theme.textPrimary);
        colLoc.addView(tvLoc);
        int locIdx = Boolean.TRUE.equals(currentCriteria.hasLocation) ? 1 : 0;
        colLoc.addView(createSegmentedGroup(activity, new String[]{"Any", "GPS"}, locIdx, density, theme, idx -> {
            currentCriteria.hasLocation = (idx == 1) ? Boolean.TRUE : null;
            updateFilterBadge.run();
            onFilterChanged.run();
        }));
        colLoc.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        panelStatusFlags.addView(colLoc);

        panelStatusFlags.setVisibility(View.GONE);
        categoryPanels.add(panelStatusFlags);
        panelsContainer.addView(panelStatusFlags);

        // ── Panel 3: Search & Sort (4 Columns) ──
        LinearLayout panelSearchSort = new LinearLayout(activity);
        panelSearchSort.setOrientation(LinearLayout.HORIZONTAL);
        panelSearchSort.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 1. Sort Order
        LinearLayout colSort = new LinearLayout(activity);
        colSort.setOrientation(LinearLayout.VERTICAL);
        TextView tvSo = new TextView(activity);
        tvSo.setText("Sort Order");
        tvSo.setTextSize(10.5f);
        tvSo.setTypeface(null, Typeface.BOLD);
        tvSo.setTextColor(theme.textPrimary);
        colSort.addView(tvSo);
        int sortIdx = currentCriteria.sortBySize ? 1 : 0;
        colSort.addView(createSegmentedGroup(activity, new String[]{"Date", "Size (Desc)"}, sortIdx, density, theme, idx -> {
            currentCriteria.sortBySize = (idx == 1);
            updateFilterBadge.run();
            onFilterChanged.run();
        }));
        LinearLayout.LayoutParams csoLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        csoLp.rightMargin = (int) (6 * density);
        colSort.setLayoutParams(csoLp);
        panelSearchSort.addView(colSort);

        // 2. Search Query
        LinearLayout colQuery = new LinearLayout(activity);
        colQuery.setOrientation(LinearLayout.VERTICAL);
        TextView tvQ = new TextView(activity);
        tvQ.setText("Search Query");
        tvQ.setTextSize(10.5f);
        tvQ.setTypeface(null, Typeface.BOLD);
        tvQ.setTextColor(theme.textPrimary);
        colQuery.addView(tvQ);
        EditText etQuery = createFilterStudioInput(activity, "Query keywords...", currentCriteria.searchQuery != null ? currentCriteria.searchQuery : "", density, theme, s -> {
            currentCriteria.searchQuery = s;
            updateFilterBadge.run();
        }, onFilterChanged);
        colQuery.addView(etQuery);
        LinearLayout.LayoutParams cqyLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cqyLp.rightMargin = (int) (6 * density);
        colQuery.setLayoutParams(cqyLp);
        panelSearchSort.addView(colQuery);

        // 3. Filename Regex
        LinearLayout colFile = new LinearLayout(activity);
        colFile.setOrientation(LinearLayout.VERTICAL);
        TextView tvFn = new TextView(activity);
        tvFn.setText("Filename Regex");
        tvFn.setTextSize(10.5f);
        tvFn.setTypeface(null, Typeface.BOLD);
        tvFn.setTextColor(theme.textPrimary);
        colFile.addView(tvFn);
        EditText etFile = createFilterStudioInput(activity, "e.g. IMG_.*\\.jpg", currentCriteria.fileNameRegex != null ? currentCriteria.fileNameRegex : "", density, theme, s -> {
            currentCriteria.fileNameRegex = s;
            updateFilterBadge.run();
        }, onFilterChanged);
        colFile.addView(etFile);
        LinearLayout.LayoutParams cflLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cflLp.rightMargin = (int) (6 * density);
        colFile.setLayoutParams(cflLp);
        panelSearchSort.addView(colFile);

        // 4. Caption / Description & Album Selector
        LinearLayout colDesc = new LinearLayout(activity);
        colDesc.setOrientation(LinearLayout.VERTICAL);
        TextView tvDc = new TextView(activity);
        tvDc.setText("Caption / Target");
        tvDc.setTextSize(10.5f);
        tvDc.setTypeface(null, Typeface.BOLD);
        tvDc.setTextColor(theme.textPrimary);
        colDesc.addView(tvDc);

        if (currentCriteria.source == StorageScanner.SourceType.ALBUMS) {
            TextView btnAlbums = new TextView(activity);
            btnAlbums.setText(!currentCriteria.albumsInclude.isEmpty() ? (currentCriteria.albumsInclude.size() + " Albums Selected") : "Select Albums...");
            btnAlbums.setTextSize(11f);
            btnAlbums.setTypeface(null, Typeface.BOLD);
            btnAlbums.setTextColor(theme.primary);
            btnAlbums.setBackground(createActionPillDrawable(theme.surface, 8 * density));
            btnAlbums.setGravity(Gravity.CENTER);
            btnAlbums.setPadding((int) (8 * density), (int) (4 * density), (int) (8 * density), (int) (4 * density));
            btnAlbums.setOnClickListener(v -> showTabletAlbumSelectionDialog(activity, theme, density, onFilterChanged));
            colDesc.addView(btnAlbums);
        } else {
            EditText etDesc = createFilterStudioInput(activity, "Caption text...", currentCriteria.descriptionRegex != null ? currentCriteria.descriptionRegex : "", density, theme, s -> {
                currentCriteria.descriptionRegex = s;
                updateFilterBadge.run();
            }, onFilterChanged);
            colDesc.addView(etDesc);
        }
        colDesc.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        panelSearchSort.addView(colDesc);

        panelSearchSort.setVisibility(View.GONE);
        categoryPanels.add(panelSearchSort);
        panelsContainer.addView(panelSearchSort);

        filterStudioContainer.addView(panelsContainer);
        root.addView(filterStudioContainer);

        btnResetFilters.setOnClickListener(v -> {
            currentCriteria = new StorageScanner.FilterCriteria();
            updateSourceStyles.run();
            updateTabStyles.run();
            updateFilterBadge.run();
            onFilterChanged.run();
            Toast.makeText(activity, "Filters reset", Toast.LENGTH_SHORT).show();
        });

        View div2 = new View(activity);
        div2.setBackgroundColor(theme.outline);
        div2.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (1 * density)));
        root.addView(div2);

        // ─────────────────────────────────────────────────────────────────────
        // STEP 3: CHOOSE ACTION (BELOW FILTERS! 2 Symmetrical Rows x 7 Columns)
        // ─────────────────────────────────────────────────────────────────────
        LinearLayout actionsRow = new LinearLayout(activity);
        actionsRow.setOrientation(LinearLayout.HORIZONTAL);
        actionsRow.setGravity(Gravity.CENTER_VERTICAL);
        actionsRow.setPadding(p16, (int) (6 * density), p16, (int) (6 * density));
        actionsRow.setBackgroundColor(theme.surfaceContainer);

        LinearLayout step3Header = createStepBadgeWithLabel(activity, "3", "ACTIONS", density, theme);
        LinearLayout.LayoutParams s3HdrLp = new LinearLayout.LayoutParams((int) (96 * density), ViewGroup.LayoutParams.WRAP_CONTENT);
        step3Header.setLayoutParams(s3HdrLp);
        actionsRow.addView(step3Header);

        updateSelectionSummaryRef[0] = () -> {
            int selCount = selectedMediaKeys.size();
            int total = allQueriedItems.size();
            int consuming = 0;
            int freeCount = 0;
            long totalActualBytes = 0;
            long totalQuotaBytes = 0;
            long totalFreeBytes = 0;
            long selActualBytes = 0;
            for (StorageScanner.MediaItem it : allQueriedItems) {
                long itemBytes = it.sizeBytes > 0 ? it.sizeBytes : it.quotaBytes;
                totalActualBytes += itemBytes;
                if (it.quotaBytes > 0) {
                    consuming++;
                    totalQuotaBytes += it.quotaBytes;
                } else {
                    freeCount++;
                    totalFreeBytes += itemBytes;
                }
                if (selCount > 0 && selectedMediaKeys.contains(getItemKey(it))) {
                    selActualBytes += itemBytes;
                }
            }
            String selPart = selCount > 0
                    ? (selCount + " sel (" + StorageScanner.formatBytes(selActualBytes) + ") • ")
                    : "";
            tvResultsStatus.setText(total + " matched (" + StorageScanner.formatBytes(totalActualBytes) + ") • " + selPart
                    + consuming + " consumed (" + StorageScanner.formatBytes(totalQuotaBytes) + ") • "
                    + freeCount + " free (" + StorageScanner.formatBytes(totalFreeBytes) + ")");
        };

        LinearLayout actionsGrid = new LinearLayout(activity);
        actionsGrid.setOrientation(LinearLayout.VERTICAL);
        actionsGrid.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        String[][] actionDefsRow1 = new String[][]{
                {"toNewAlbum", "New Album", String.valueOf(MaterialVectorDrawable.TYPE_ADD)},
                {"toExistingAlbum", "Add to Album", String.valueOf(MaterialVectorDrawable.TYPE_FOLDER)},
                {"removeFromAlbum", "Remove Album", String.valueOf(MaterialVectorDrawable.TYPE_COLLAPSE)},
                {"setDateFromFilename", "Date Name", String.valueOf(MaterialVectorDrawable.TYPE_CALENDAR)},
                {"toArchive", "Archive", String.valueOf(MaterialVectorDrawable.TYPE_ARCHIVE)},
                {"unArchive", "Un-Archive", String.valueOf(MaterialVectorDrawable.TYPE_EXPAND)},
                {"toFavorite", "Favorite", String.valueOf(MaterialVectorDrawable.TYPE_STAR)}
        };

        String[][] actionDefsRow2 = new String[][]{
                {"unFavorite", "Un-Favorite", String.valueOf(MaterialVectorDrawable.TYPE_STAR)},
                {"lock", "To Locker", String.valueOf(MaterialVectorDrawable.TYPE_LOCK)},
                {"unLock", "Unlock", String.valueOf(MaterialVectorDrawable.TYPE_LOCK)},
                {"toTrash", "Trash", String.valueOf(MaterialVectorDrawable.TYPE_DELETE)},
                {"restoreTrash", "Restore", String.valueOf(MaterialVectorDrawable.TYPE_REFRESH)},
                {"exportDcim", "Export DCIM", String.valueOf(MaterialVectorDrawable.TYPE_DOWNLOAD)},
                {"safeOffload", "Safe Offload", String.valueOf(MaterialVectorDrawable.TYPE_SHIELD)},
                {"exportMetadata", "Export CSV", String.valueOf(MaterialVectorDrawable.TYPE_EXPORT)}
        };

        ItemsProvider selectedItemsProvider = () -> {
            List<StorageScanner.MediaItem> list = new ArrayList<>();
            for (StorageScanner.MediaItem it : allQueriedItems) {
                if (selectedMediaKeys.contains(getItemKey(it))) {
                    list.add(it);
                }
            }
            return list;
        };

        String[][][] allActionRows = new String[][][]{actionDefsRow1, actionDefsRow2};
        for (int r = 0; r < 2; r++) {
            LinearLayout gridRow = new LinearLayout(activity);
            gridRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams grLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (r > 0) grLp.topMargin = (int) (4 * density);
            gridRow.setLayoutParams(grLp);

            String[][] rowDefs = allActionRows[r];
            for (int c = 0; c < 7; c++) {
                final String actionId = rowDefs[c][0];
                final String actionLabel = rowDefs[c][1];
                final int iconType = Integer.parseInt(rowDefs[c][2]);

                TextView btn = new TextView(activity);
                btn.setText(actionLabel);
                btn.setTextSize(10.5f);
                btn.setTypeface(null, Typeface.BOLD);
                btn.setTextColor(theme.textPrimary);
                btn.setGravity(Gravity.CENTER);
                btn.setClickable(true);
                btn.setFocusable(true);
                btn.setSingleLine(true);
                btn.setEllipsize(TextUtils.TruncateAt.END);
                btn.setMinHeight((int) (28 * density));
                btn.setBackground(createActionPillDrawable(theme.surface, 8 * density));
                btn.setPadding((int) (3 * density), (int) (3 * density), (int) (3 * density), (int) (3 * density));

                MaterialVectorDrawable d = new MaterialVectorDrawable(iconType, theme.primary);
                d.setBounds(0, 0, (int) (12 * density), (int) (12 * density));
                btn.setCompoundDrawables(d, null, null, null);
                btn.setCompoundDrawablePadding((int) (3 * density));

                LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (c < 6) bLp.rightMargin = (int) (5 * density);
                btn.setLayoutParams(bLp);

                btn.setOnClickListener(v -> {
                    if (btn.getAlpha() < 0.6f) {
                        String disabledHint = getActionDisabledHint(actionId, currentCriteria);
                        Toast.makeText(activity, disabledHint != null ? disabledHint : "Action not applicable for current source", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    performActionClick(activity, actionId, actionLabel, selectedItemsProvider, runScanRef, density, theme);
                });

                actionButtonsMap.put(actionId, btn);
                gridRow.addView(btn);
            }
            actionsGrid.addView(gridRow);
        }
        actionsRow.addView(actionsGrid);
        root.addView(actionsRow);

        updateActionStates(currentCriteria.source, currentCriteria, actionButtonsMap);

        View div3 = new View(activity);
        div3.setBackgroundColor(theme.outline);
        div3.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (1 * density)));
        root.addView(div3);

        // ─────────────────────────────────────────────────────────────────────
        // STEP 4: MATCHED MEDIA RESULTS CANVAS (Below Actions Spanning 100% Width)
        // ─────────────────────────────────────────────────────────────────────
        LinearLayout resultsCanvas = new LinearLayout(activity);
        resultsCanvas.setOrientation(LinearLayout.VERTICAL);
        resultsCanvas.setPadding(p16, (int) (6 * density), p16, (int) (6 * density));
        resultsCanvas.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

        LinearLayout tb = new LinearLayout(activity);
        tb.setOrientation(LinearLayout.HORIZONTAL);
        tb.setGravity(Gravity.CENTER_VERTICAL);
        tb.setPadding(0, 0, 0, (int) (4 * density));

        LinearLayout step4Header = createStepBadgeWithLabel(activity, "4", "MATCHED MEDIA RESULTS", density, theme);
        tb.addView(step4Header);

        tvResultsStatus.setText("Scanning media...");
        tvResultsStatus.setTextSize(11f);
        tvResultsStatus.setTextColor(theme.textSecondary);
        LinearLayout.LayoutParams rsLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rsLp.leftMargin = (int) (10 * density);
        tvResultsStatus.setLayoutParams(rsLp);
        tb.addView(tvResultsStatus);

        View tbSpacer = new View(activity);
        tb.addView(tbSpacer, new LinearLayout.LayoutParams(0, 0, 1f));

        TextView btnSort = createCanvasToolbarButton(activity, currentSortOrder.shortLabel, theme.textPrimary, density, theme);
        TextView btnViewToggle = createCanvasToolbarButton(activity, isGridViewRef[0] ? "Grid" : "List", theme.onPrimaryContainer, density, theme);
        btnViewToggle.setBackground(createActionPillDrawable(theme.primaryContainer, 8 * density));

        tb.addView(btnSort);
        tb.addView(btnViewToggle);

        TextView btnScan = new TextView(activity);
        tvScanButtonLabel.setText("Apply & Scan");
        tvScanButtonLabel.setTextSize(11.5f);
        tvScanButtonLabel.setTypeface(null, Typeface.BOLD);
        tvScanButtonLabel.setTextColor(theme.onPrimary);
        btnScan.setText("Apply & Scan");
        btnScan.setTextSize(11.5f);
        btnScan.setTypeface(null, Typeface.BOLD);
        btnScan.setTextColor(theme.onPrimary);
        btnScan.setBackground(createActionPillDrawable(theme.primary, 10 * density));
        btnScan.setPadding((int) (12 * density), (int) (5 * density), (int) (12 * density), (int) (5 * density));
        btnScan.setClickable(true);
        btnScan.setFocusable(true);
        LinearLayout.LayoutParams sbtnLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sbtnLp.leftMargin = (int) (8 * density);
        btnScan.setLayoutParams(sbtnLp);
        btnScan.setOnClickListener(v -> {
            if (runScanRef[0] != null) runScanRef[0].run();
        });
        tb.addView(btnScan);
        resultsCanvas.addView(tb);

        sProgressBar = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        sProgressBar.setIndeterminate(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            sProgressBar.setIndeterminateTintList(ColorStateList.valueOf(theme.primary));
        }
        sProgressBar.setVisibility(View.GONE);
        LinearLayout.LayoutParams pbLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (3 * density));
        pbLp.bottomMargin = (int) (4 * density);
        sProgressBar.setLayoutParams(pbLp);
        resultsCanvas.addView(sProgressBar);

        ScrollView resultsScroll = new ScrollView(activity);
        resultsScroll.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        resultsScroll.setClipToPadding(false);
        resultsScroll.addView(resultsListContainer);
        resultsCanvas.addView(resultsScroll);

        root.addView(resultsCanvas);

        btnSort.setOnClickListener(v -> {
            showSortPickerDialog(activity, () -> {
                btnSort.setText(currentSortOrder.shortLabel);
                sortMediaItems(allQueriedItems, currentSortOrder);
                currentPageRef[0] = 0;
                renderResults(activity, resultsListContainer, allQueriedItems, selectedMediaKeys, isGridViewRef[0], updateSelectionSummaryRef[0], density, theme, currentPageRef);
            }, density, theme);
        });

        btnViewToggle.setOnClickListener(v -> {
            isGridViewRef[0] = !isGridViewRef[0];
            btnViewToggle.setText(isGridViewRef[0] ? "Grid" : "List");
            renderResults(activity, resultsListContainer, allQueriedItems, selectedMediaKeys, isGridViewRef[0], updateSelectionSummaryRef[0], density, theme, currentPageRef);
        });

        onRefreshRef[0] = () -> {
            currentCriteria = new StorageScanner.FilterCriteria();
            currentSortOrder = SortOrder.DATE_DESC;
            selectedMediaKeys.clear();
            if (updateSelectionSummaryRef[0] != null) updateSelectionSummaryRef[0].run();
            updateSourceStyles.run();
            updateTabStyles.run();
            updateFilterBadge.run();
            btnSort.setText(currentSortOrder.shortLabel);
            updateActionStates(currentCriteria.source, currentCriteria, actionButtonsMap);
            THREAD_POOL.execute(() -> {
                if (currentAccount != null) {
                    availableAlbums = StorageScanner.getAvailableAlbums(currentAccount);
                    if (sRepopulateAlbumCardsRunnable != null) {
                        sRepopulateAlbumCardsRunnable.run();
                    }
                }
            });
            if (runScanRef[0] != null) runScanRef[0].run();
        };
    }

    private static List<Pair<String, Runnable>> getActiveFilterList(StorageScanner.FilterCriteria crit) {
        List<Pair<String, Runnable>> list = new ArrayList<>();
        if (!crit.albumsInclude.isEmpty()) {
            list.add(new Pair<>("Albums: " + crit.albumsInclude.size(), () -> crit.albumsInclude.clear()));
        }
        if (crit.searchQuery != null && !crit.searchQuery.trim().isEmpty()) {
            String q = crit.searchQuery.trim();
            if (q.length() > 12) q = q.substring(0, 10) + "..";
            list.add(new Pair<>("Search: \"" + q + "\"", () -> crit.searchQuery = ""));
        }
        if (!crit.albumsExclude.isEmpty()) {
            list.add(new Pair<>("Excl. Albums: " + crit.albumsExclude.size(), () -> crit.albumsExclude.clear()));
        }
        if (crit.lowerBoundaryDate > 0 || crit.higherBoundaryDate > 0) {
            list.add(new Pair<>("Date (" + crit.intervalType + ")", () -> {
                crit.lowerBoundaryDate = 0;
                crit.higherBoundaryDate = 0;
            }));
        }
        if (crit.fileNameRegex != null && !crit.fileNameRegex.trim().isEmpty()) {
            String fn = crit.fileNameRegex.trim();
            if (fn.length() > 12) fn = fn.substring(0, 10) + "..";
            list.add(new Pair<>("File: " + fn, () -> crit.fileNameRegex = ""));
        }
        if (crit.descriptionRegex != null && !crit.descriptionRegex.trim().isEmpty()) {
            String desc = crit.descriptionRegex.trim();
            if (desc.length() > 12) desc = desc.substring(0, 10) + "..";
            list.add(new Pair<>("Desc: " + desc, () -> crit.descriptionRegex = ""));
        }
        if (crit.space != null && crit.space != StorageScanner.SpaceFilter.ANY) {
            list.add(new Pair<>("Space: " + crit.space.name().toLowerCase(), () -> crit.space = StorageScanner.SpaceFilter.ANY));
        }
        if (crit.similarityThreshold > 0) {
            list.add(new Pair<>("Similarity: " + (int) (crit.similarityThreshold * 100) + "%", () -> crit.similarityThreshold = 0f));
        }
        if (crit.lowerBoundarySize > 0 || crit.higherBoundarySize > 0) {
            list.add(new Pair<>("Size Range", () -> {
                crit.lowerBoundarySize = 0;
                crit.higherBoundarySize = 0;
            }));
        }
        if (crit.minWidth > 0 || crit.maxWidth > 0 || crit.minHeight > 0 || crit.maxHeight > 0) {
            list.add(new Pair<>("Resolution", () -> {
                crit.minWidth = 0;
                crit.maxWidth = 0;
                crit.minHeight = 0;
                crit.maxHeight = 0;
            }));
        }
        if (crit.minDuration > 0 || crit.maxDuration > 0) {
            list.add(new Pair<>("Duration", () -> {
                crit.minDuration = 0;
                crit.maxDuration = 0;
            }));
        }
        if (crit.quality != null) {
            list.add(new Pair<>("Quality: " + crit.quality, () -> crit.quality = null));
        }
        if (crit.mediaType != null) {
            list.add(new Pair<>("Type: " + crit.mediaType, () -> crit.mediaType = null));
        }
        if (crit.uploadStatus != null) {
            list.add(new Pair<>("Upload: " + crit.uploadStatus, () -> crit.uploadStatus = null));
        }
        if (crit.archived != null) {
            list.add(new Pair<>("Archived: " + (crit.archived ? "Yes" : "No"), () -> crit.archived = null));
        }
        if (crit.owned != null) {
            list.add(new Pair<>("Owned: " + (crit.owned ? "Yes" : "No"), () -> crit.owned = null));
        }
        if (crit.hasLocation != null || crit.boundSouth != null) {
            list.add(new Pair<>("Location", () -> {
                crit.hasLocation = null;
                crit.boundSouth = null;
                crit.boundWest = null;
                crit.boundNorth = null;
                crit.boundEast = null;
            }));
        }
        if (crit.favorite != null) {
            list.add(new Pair<>("Favorite: " + (crit.favorite ? "Yes" : "No"), () -> crit.favorite = null));
        }
        if (crit.excludeShared) {
            list.add(new Pair<>("Excl. Shared", () -> crit.excludeShared = false));
        }
        if (crit.excludeFavorites) {
            list.add(new Pair<>("Excl. Favs", () -> crit.excludeFavorites = false));
        }
        if (!crit.sortBySize) {
            list.add(new Pair<>("Sort: Default", () -> crit.sortBySize = true));
        }
        return list;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Section Header Builder (Step Badges)
    // ─────────────────────────────────────────────────────────────────────────
    private static LinearLayout createSectionHeader(Activity activity, int stepNum, String title, float density, Theme theme) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, (int) (12 * density), 0, (int) (8 * density));

        TextView badge = new TextView(activity);
        badge.setText(String.valueOf(stepNum));
        badge.setTextSize(11f);
        badge.setTypeface(null, Typeface.BOLD);
        badge.setTextColor(theme.onPrimary);
        badge.setGravity(Gravity.CENTER);
        int bSize = (int) (20 * density);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(bSize, bSize);
        bLp.rightMargin = (int) (8 * density);
        badge.setLayoutParams(bLp);
        badge.setBackground(createRoundedDrawable(theme.primary, 10 * density));
        row.addView(badge);

        TextView tvTitle = new TextView(activity);
        tvTitle.setText(title);
        tvTitle.setTextSize(14f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setTextColor(theme.textPrimary);
        row.addView(tvTitle);

        return row;
    }

    private static void populateAlbumCheckboxes(Activity activity, Theme theme, LinearLayout content, Runnable updateBadge, boolean isExclude, Runnable onFilterChanged) {
        content.removeAllViews();
        if (availableAlbums.isEmpty()) {
            TextView tvEmpty = new TextView(activity);
            tvEmpty.setText("No albums loaded.");
            tvEmpty.setTextColor(theme.textSecondary);
            content.addView(tvEmpty);
        } else {
            for (StorageScanner.AlbumInfo alb : availableAlbums) {
                CheckBox cb = new CheckBox(activity);
                String label = isExclude ? "Exclude: " + alb.title : alb.title + " (" + alb.itemCount + ")";
                cb.setText(label);
                cb.setTextColor(theme.textPrimary);
                List<String> list = isExclude ? currentCriteria.albumsExclude : currentCriteria.albumsInclude;
                cb.setChecked(list.contains(alb.mediaKey));
                cb.setOnCheckedChangeListener((b, c) -> {
                    if (c) {
                        if (!list.contains(alb.mediaKey)) list.add(alb.mediaKey);
                    } else {
                        list.remove(alb.mediaKey);
                    }
                    if (updateBadge != null) updateBadge.run();
                    if (onFilterChanged != null) onFilterChanged.run();
                });
                content.addView(cb);
            }
        }
        if (updateBadge != null) updateBadge.run();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // STEP 2: All 21 Filters Accordion Builder (Direct from user.js)
    // ─────────────────────────────────────────────────────────────────────────
    private static Map<String, View> build21FiltersAccordion(Activity activity, LinearLayout container, float density, Theme theme, Runnable onFilterChanged) {
        container.removeAllViews();
        Set<String> expandedSet = new HashSet<>();
        Map<String, View> cards = new HashMap<>();

        LinearLayout[] includeAlbumsContentRef = new LinearLayout[1];
        Runnable[] includeAlbumsBadgeRef = new Runnable[1];
        LinearLayout[] excludeAlbumsContentRef = new LinearLayout[1];
        Runnable[] excludeAlbumsBadgeRef = new Runnable[1];

        // 1. Select Albums
        cards.put("includeAlbums", addFilterCard(activity, container, density, theme, expandedSet, "Select Albums",
                "Target specific albums (Albums source)",
                () -> currentCriteria.albumsInclude.isEmpty() ? null : currentCriteria.albumsInclude.size() + " selected",
                (content, updateBadge) -> {
                    includeAlbumsContentRef[0] = content;
                    includeAlbumsBadgeRef[0] = updateBadge;
                    populateAlbumCheckboxes(activity, theme, content, updateBadge, false, onFilterChanged);
                }));

        // 2. Search Query
        cards.put("search", addFilterCard(activity, container, density, theme, expandedSet, "Search Query",
                "Query search results",
                () -> (currentCriteria.searchQuery != null && !currentCriteria.searchQuery.trim().isEmpty()) ? "\"" + currentCriteria.searchQuery.trim() + "\"" : null,
                (content, updateBadge) -> {
                    EditText et = createFilterInput(activity, density, theme, "Enter search query...");
                    et.setText(currentCriteria.searchQuery != null ? currentCriteria.searchQuery : "");
                    et.addTextChangedListener(new DebounceWatcher(s -> {
                        currentCriteria.searchQuery = s;
                        updateBadge.run();
                    }, onFilterChanged));
                    content.addView(et);
                }));

        // 3. Exclude Albums
        cards.put("excludeAlbums", addFilterCard(activity, container, density, theme, expandedSet, "Exclude Albums",
                "Omit media present in selected albums",
                () -> currentCriteria.albumsExclude.isEmpty() ? null : currentCriteria.albumsExclude.size() + " excluded",
                (content, updateBadge) -> {
                    excludeAlbumsContentRef[0] = content;
                    excludeAlbumsBadgeRef[0] = updateBadge;
                    populateAlbumCheckboxes(activity, theme, content, updateBadge, true, onFilterChanged);
                }));

        // 4. Date Interval
        cards.put("dateInterval", addFilterCard(activity, container, density, theme, expandedSet, "Date Interval",
                "Filter by capture or upload timestamps",
                () -> {
                    SimpleDateFormat badgeFmt = new SimpleDateFormat("yyyy/MM/dd", Locale.getDefault());
                    if (currentCriteria.lowerBoundaryDate > 0 && currentCriteria.higherBoundaryDate > 0) {
                        return badgeFmt.format(new Date(currentCriteria.lowerBoundaryDate)) + " - " + badgeFmt.format(new Date(currentCriteria.higherBoundaryDate));
                    } else if (currentCriteria.lowerBoundaryDate > 0) {
                        return "From " + badgeFmt.format(new Date(currentCriteria.lowerBoundaryDate));
                    } else if (currentCriteria.higherBoundaryDate > 0) {
                        return "To " + badgeFmt.format(new Date(currentCriteria.higherBoundaryDate));
                    }
                    return null;
                },
                (content, updateBadge) -> {
                    LinearLayout rowFrom = createDateTimePickerRow(activity, density, theme, "From Date & Time:", currentCriteria.lowerBoundaryDate, epochMs -> {
                        currentCriteria.lowerBoundaryDate = epochMs;
                        updateBadge.run();
                        if (onFilterChanged != null) onFilterChanged.run();
                    });

                    LinearLayout rowTo = createDateTimePickerRow(activity, density, theme, "To Date & Time:", currentCriteria.higherBoundaryDate, epochMs -> {
                        currentCriteria.higherBoundaryDate = epochMs;
                        updateBadge.run();
                        if (onFilterChanged != null) onFilterChanged.run();
                    });
                    addHorizontalOrStackedInputs(activity, content, density, rowFrom, rowTo);

                    RadioGroup rgInt = createRadioGroup(activity, new String[]{"Include Range", "Exclude Range"},
                            "include".equals(currentCriteria.intervalType) ? 0 : 1, theme, idx -> {
                                currentCriteria.intervalType = idx == 0 ? "include" : "exclude";
                                updateBadge.run();
                                if (onFilterChanged != null) onFilterChanged.run();
                            });
                    content.addView(rgInt);

                    RadioGroup rgType = createRadioGroup(activity, new String[]{"Date Taken", "Date Uploaded"},
                            "taken".equals(currentCriteria.dateType) ? 0 : 1, theme, idx -> {
                                currentCriteria.dateType = idx == 0 ? "taken" : "uploaded";
                                updateBadge.run();
                                if (onFilterChanged != null) onFilterChanged.run();
                            });
                    content.addView(rgType);
                }));

        // 5. Filename Regex
        cards.put("filename", addFilterCard(activity, container, density, theme, expandedSet, "Filename",
                "Regex matching on file name",
                () -> (currentCriteria.fileNameRegex != null && !currentCriteria.fileNameRegex.trim().isEmpty()) ? currentCriteria.fileNameRegex.trim() : null,
                (content, updateBadge) -> {
                    EditText et = createFilterInput(activity, density, theme, "Regex (e.g. ^IMG_.*\\.jpg$)");
                    et.setText(currentCriteria.fileNameRegex != null ? currentCriteria.fileNameRegex : "");
                    et.addTextChangedListener(new DebounceWatcher(s -> {
                        currentCriteria.fileNameRegex = s;
                        updateBadge.run();
                    }, onFilterChanged));
                    content.addView(et);

                    RadioGroup rg = createRadioGroup(activity, new String[]{"Include Matches", "Exclude Matches"},
                            "include".equals(currentCriteria.fileNameMatchType) ? 0 : 1, theme, idx -> {
                                currentCriteria.fileNameMatchType = idx == 0 ? "include" : "exclude";
                                updateBadge.run();
                                if (onFilterChanged != null) onFilterChanged.run();
                            });
                    content.addView(rg);
                }));

        // 6. Description Regex
        cards.put("description", addFilterCard(activity, container, density, theme, expandedSet, "Description",
                "Regex matching on caption/EXIF",
                () -> (currentCriteria.descriptionRegex != null && !currentCriteria.descriptionRegex.trim().isEmpty()) ? currentCriteria.descriptionRegex.trim() : null,
                (content, updateBadge) -> {
                    EditText et = createFilterInput(activity, density, theme, "Regex (e.g. vacation)");
                    et.setText(currentCriteria.descriptionRegex != null ? currentCriteria.descriptionRegex : "");
                    et.addTextChangedListener(new DebounceWatcher(s -> {
                        currentCriteria.descriptionRegex = s;
                        updateBadge.run();
                    }, onFilterChanged));
                    content.addView(et);

                    RadioGroup rg = createRadioGroup(activity, new String[]{"Include Matches", "Exclude Matches"},
                            "include".equals(currentCriteria.descriptionMatchType) ? 0 : 1, theme, idx -> {
                                currentCriteria.descriptionMatchType = idx == 0 ? "include" : "exclude";
                                updateBadge.run();
                                if (onFilterChanged != null) onFilterChanged.run();
                            });
                    content.addView(rg);
                }));

        // 7. Space (Inside filters accordion!)
        cards.put("space", addFilterCard(activity, container, density, theme, expandedSet, "Space",
                "Filter storage quota impact",
                () -> currentCriteria.space == StorageScanner.SpaceFilter.CONSUMING ? "Consuming Quota" :
                        currentCriteria.space == StorageScanner.SpaceFilter.NON_CONSUMING ? "Non-Consuming" : null,
                (content, updateBadge) -> {
                    int sel = currentCriteria.space == StorageScanner.SpaceFilter.CONSUMING ? 1 :
                            currentCriteria.space == StorageScanner.SpaceFilter.NON_CONSUMING ? 2 : 0;
                    RadioGroup rg = createRadioGroup(activity, new String[]{"Any", "Consuming Quota", "Non-Consuming (Free / 0 B)"},
                            sel, theme, idx -> {
                                currentCriteria.space = idx == 1 ? StorageScanner.SpaceFilter.CONSUMING :
                                        idx == 2 ? StorageScanner.SpaceFilter.NON_CONSUMING : StorageScanner.SpaceFilter.ANY;
                                updateBadge.run();
                                if (onFilterChanged != null) onFilterChanged.run();
                            });
                    content.addView(rg);
                }));

        // 8. Similarity
        cards.put("similarity", addFilterCard(activity, container, density, theme, expandedSet, "Similarity",
                "Group visually similar images via perceptual hashing",
                () -> currentCriteria.similarityThreshold > 0 ? "Threshold " + currentCriteria.similarityThreshold : null,
                (content, updateBadge) -> {
                    TextView tvNote = new TextView(activity);
                    tvNote.setText("Calculates 64-bit dHash/aHash distances between thumbnails to cluster duplicates.\nTip: Filter by Size, Date or Album first to quickly cluster candidates.");
                    tvNote.setTextSize(11.5f);
                    tvNote.setTextColor(theme.textSecondary);
                    tvNote.setPadding(0, 0, 0, (int) (6 * density));
                    content.addView(tvNote);

                    EditText etThresh = createFilterInput(activity, density, theme, "Threshold (0.01 - 1.0, e.g. 0.90)");
                    if (currentCriteria.similarityThreshold > 0) etThresh.setText(String.valueOf(currentCriteria.similarityThreshold));
                    etThresh.addTextChangedListener(new DebounceWatcher(s -> {
                        try { currentCriteria.similarityThreshold = Float.parseFloat(s); } catch (Exception e) { currentCriteria.similarityThreshold = 0; }
                        updateBadge.run();
                    }, onFilterChanged));

                    EditText etCompareLimit = createFilterInput(activity, density, theme, "Compare Limit (100 - 50000, default: 5000)");
                    etCompareLimit.setText(String.valueOf(DuplicateFinder.clampCompareLimit(currentCriteria.compareLimit)));
                    etCompareLimit.addTextChangedListener(new DebounceWatcher(s -> {
                        try {
                            currentCriteria.compareLimit = DuplicateFinder.clampCompareLimit(Integer.parseInt(s.trim()));
                        } catch (Exception e) {
                            currentCriteria.compareLimit = DuplicateFinder.DEFAULT_COMPARE_LIMIT;
                        }
                        updateBadge.run();
                    }, onFilterChanged));
                    addHorizontalOrStackedInputs(activity, content, density, etThresh, etCompareLimit);
                }));

        // 9. Size
        cards.put("size", addFilterCard(activity, container, density, theme, expandedSet, "Size",
                "Filter by file size (bytes or e.g. 5MB, 1.5GB)",
                () -> {
                    if (currentCriteria.lowerBoundarySize > 0 && currentCriteria.higherBoundarySize > 0) {
                        return StorageScanner.formatBytes(currentCriteria.lowerBoundarySize) + " - " + StorageScanner.formatBytes(currentCriteria.higherBoundarySize);
                    } else if (currentCriteria.lowerBoundarySize > 0) {
                        return "> " + StorageScanner.formatBytes(currentCriteria.lowerBoundarySize);
                    } else if (currentCriteria.higherBoundarySize > 0) {
                        return "< " + StorageScanner.formatBytes(currentCriteria.higherBoundarySize);
                    }
                    return null;
                },
                (content, updateBadge) -> {
                    EditText etMin = createFilterInput(activity, density, theme, "More Than (e.g. 5MB, 5000000)");
                    if (currentCriteria.lowerBoundarySize > 0) etMin.setText(StorageScanner.formatBytes(currentCriteria.lowerBoundarySize));
                    etMin.addTextChangedListener(new DebounceWatcher(s -> {
                        currentCriteria.lowerBoundarySize = parseBytesInput(s);
                        updateBadge.run();
                    }, onFilterChanged));

                    EditText etMax = createFilterInput(activity, density, theme, "Less Than (e.g. 50MB, 50000000)");
                    if (currentCriteria.higherBoundarySize > 0) etMax.setText(StorageScanner.formatBytes(currentCriteria.higherBoundarySize));
                    etMax.addTextChangedListener(new DebounceWatcher(s -> {
                        currentCriteria.higherBoundarySize = parseBytesInput(s);
                        updateBadge.run();
                    }, onFilterChanged));
                    addHorizontalOrStackedInputs(activity, content, density, etMin, etMax);
                }));

        // 10. Resolution
        cards.put("resolution", addFilterCard(activity, container, density, theme, expandedSet, "Resolution",
                "Width and height in pixels",
                () -> (currentCriteria.minWidth > 0 || currentCriteria.maxWidth > 0 || currentCriteria.minHeight > 0 || currentCriteria.maxHeight > 0) ? "Resolution set" : null,
                (content, updateBadge) -> {
                    EditText etMinW = createFilterInput(activity, density, theme, "Min Width (px)");
                    if (currentCriteria.minWidth > 0) etMinW.setText(String.valueOf(currentCriteria.minWidth));
                    etMinW.addTextChangedListener(new DebounceWatcher(s -> {
                        try { currentCriteria.minWidth = Integer.parseInt(s); } catch (Exception e) { currentCriteria.minWidth = 0; }
                        updateBadge.run();
                    }, onFilterChanged));

                    EditText etMaxW = createFilterInput(activity, density, theme, "Max Width (px)");
                    if (currentCriteria.maxWidth > 0) etMaxW.setText(String.valueOf(currentCriteria.maxWidth));
                    etMaxW.addTextChangedListener(new DebounceWatcher(s -> {
                        try { currentCriteria.maxWidth = Integer.parseInt(s); } catch (Exception e) { currentCriteria.maxWidth = 0; }
                        updateBadge.run();
                    }, onFilterChanged));
                    addHorizontalOrStackedInputs(activity, content, density, etMinW, etMaxW);

                    EditText etMinH = createFilterInput(activity, density, theme, "Min Height (px)");
                    if (currentCriteria.minHeight > 0) etMinH.setText(String.valueOf(currentCriteria.minHeight));
                    etMinH.addTextChangedListener(new DebounceWatcher(s -> {
                        try { currentCriteria.minHeight = Integer.parseInt(s); } catch (Exception e) { currentCriteria.minHeight = 0; }
                        updateBadge.run();
                    }, onFilterChanged));

                    EditText etMaxH = createFilterInput(activity, density, theme, "Max Height (px)");
                    if (currentCriteria.maxHeight > 0) etMaxH.setText(String.valueOf(currentCriteria.maxHeight));
                    etMaxH.addTextChangedListener(new DebounceWatcher(s -> {
                        try { currentCriteria.maxHeight = Integer.parseInt(s); } catch (Exception e) { currentCriteria.maxHeight = 0; }
                        updateBadge.run();
                    }, onFilterChanged));
                    addHorizontalOrStackedInputs(activity, content, density, etMinH, etMaxH);
                }));

        // 11. Duration
        cards.put("duration", addFilterCard(activity, container, density, theme, expandedSet, "Duration",
                "Video length in seconds",
                () -> (currentCriteria.minDuration > 0 || currentCriteria.maxDuration > 0) ? "Duration set" : null,
                (content, updateBadge) -> {
                    EditText etMinD = createFilterInput(activity, density, theme, "Min Duration (s)");
                    if (currentCriteria.minDuration > 0) etMinD.setText(String.valueOf(currentCriteria.minDuration));
                    etMinD.addTextChangedListener(new DebounceWatcher(s -> {
                        try { currentCriteria.minDuration = Float.parseFloat(s); } catch (Exception e) { currentCriteria.minDuration = 0; }
                        updateBadge.run();
                    }, onFilterChanged));

                    EditText etMaxD = createFilterInput(activity, density, theme, "Max Duration (s)");
                    if (currentCriteria.maxDuration > 0) etMaxD.setText(String.valueOf(currentCriteria.maxDuration));
                    etMaxD.addTextChangedListener(new DebounceWatcher(s -> {
                        try { currentCriteria.maxDuration = Float.parseFloat(s); } catch (Exception e) { currentCriteria.maxDuration = 0; }
                        updateBadge.run();
                    }, onFilterChanged));
                    addHorizontalOrStackedInputs(activity, content, density, etMinD, etMaxD);
                }));

        // 12. Quality
        cards.put("quality", addFilterCard(activity, container, density, theme, expandedSet, "Quality",
                "Storage saver vs original quality",
                () -> "original".equals(currentCriteria.quality) ? "Original" :
                        "storage-saver".equals(currentCriteria.quality) ? "Storage Saver" : null,
                (content, updateBadge) -> {
                    int sel = "original".equals(currentCriteria.quality) ? 1 : "storage-saver".equals(currentCriteria.quality) ? 2 : 0;
                    RadioGroup rg = createRadioGroup(activity, new String[]{"Any", "Original", "Storage Saver"},
                            sel, theme, idx -> {
                                currentCriteria.quality = idx == 1 ? "original" : idx == 2 ? "storage-saver" : null;
                                updateBadge.run();
                                if (onFilterChanged != null) onFilterChanged.run();
                            });
                    content.addView(rg);
                }));

        // 13. Type
        cards.put("type", addFilterCard(activity, container, density, theme, expandedSet, "Type",
                "Image, video, or live photo",
                () -> "image".equals(currentCriteria.mediaType) ? "Images" :
                        "video".equals(currentCriteria.mediaType) ? "Videos" :
                                "live".equals(currentCriteria.mediaType) ? "Live Photos" : null,
                (content, updateBadge) -> {
                    int sel = "image".equals(currentCriteria.mediaType) ? 1 : "video".equals(currentCriteria.mediaType) ? 2 : "live".equals(currentCriteria.mediaType) ? 3 : 0;
                    RadioGroup rg = createRadioGroup(activity, new String[]{"Any", "Images", "Videos", "Live Photos"},
                            sel, theme, idx -> {
                                currentCriteria.mediaType = idx == 1 ? "image" : idx == 2 ? "video" : idx == 3 ? "live" : null;
                                Logger.printInfo(() -> "Type filter changed: idx=" + idx + ", mediaType=" + currentCriteria.mediaType);
                                updateBadge.run();
                                if (onFilterChanged != null) onFilterChanged.run();
                            });
                    content.addView(rg);
                }));

        // 14. Upload Status
        cards.put("uploadStatus", addFilterCard(activity, container, density, theme, expandedSet, "Upload Status",
                "Full vs partial backup",
                () -> "full".equals(currentCriteria.uploadStatus) ? "Full" :
                        "partial".equals(currentCriteria.uploadStatus) ? "Partial" : null,
                (content, updateBadge) -> {
                    int sel = "full".equals(currentCriteria.uploadStatus) ? 1 : "partial".equals(currentCriteria.uploadStatus) ? 2 : 0;
                    RadioGroup rg = createRadioGroup(activity, new String[]{"Any", "Full", "Partial"},
                            sel, theme, idx -> {
                                currentCriteria.uploadStatus = idx == 1 ? "full" : idx == 2 ? "partial" : null;
                                updateBadge.run();
                                if (onFilterChanged != null) onFilterChanged.run();
                            });
                    content.addView(rg);
                }));

        // 15. Archived
        cards.put("archive", addFilterCard(activity, container, density, theme, expandedSet, "Archived",
                "Archive status",
                () -> Boolean.TRUE.equals(currentCriteria.archived) ? "Archived" :
                        Boolean.FALSE.equals(currentCriteria.archived) ? "Unarchived" : null,
                (content, updateBadge) -> {
                    int sel = Boolean.TRUE.equals(currentCriteria.archived) ? 1 : Boolean.FALSE.equals(currentCriteria.archived) ? 2 : 0;
                    RadioGroup rg = createRadioGroup(activity, new String[]{"Any", "Yes", "No"},
                            sel, theme, idx -> {
                                currentCriteria.archived = idx == 1 ? Boolean.TRUE : idx == 2 ? Boolean.FALSE : null;
                                updateBadge.run();
                                if (onFilterChanged != null) onFilterChanged.run();
                            });
                    content.addView(rg);
                }));

        // 16. Ownership
        cards.put("owned", addFilterCard(activity, container, density, theme, expandedSet, "Ownership",
                "Owned vs not owned",
                () -> Boolean.TRUE.equals(currentCriteria.owned) ? "Owned" :
                        Boolean.FALSE.equals(currentCriteria.owned) ? "Not Owned" : null,
                (content, updateBadge) -> {
                    int sel = Boolean.TRUE.equals(currentCriteria.owned) ? 1 : Boolean.FALSE.equals(currentCriteria.owned) ? 2 : 0;
                    RadioGroup rg = createRadioGroup(activity, new String[]{"Any", "Owned", "Not Owned"},
                            sel, theme, idx -> {
                                currentCriteria.owned = idx == 1 ? Boolean.TRUE : idx == 2 ? Boolean.FALSE : null;
                                updateBadge.run();
                                if (onFilterChanged != null) onFilterChanged.run();
                            });
                    content.addView(rg);
                }));

        // 17. Location & Bounding Box
        cards.put("location", addFilterCard(activity, container, density, theme, expandedSet, "Location",
                "GPS coordinates & geographic area",
                () -> Boolean.TRUE.equals(currentCriteria.hasLocation) ? "Has Location" :
                        Boolean.FALSE.equals(currentCriteria.hasLocation) ? "No Location" :
                                (currentCriteria.boundSouth != null || currentCriteria.boundNorth != null) ? "Geo Bounded" : null,
                (content, updateBadge) -> {
                    int sel = Boolean.TRUE.equals(currentCriteria.hasLocation) ? 1 : Boolean.FALSE.equals(currentCriteria.hasLocation) ? 2 : 0;
                    RadioGroup rg = createRadioGroup(activity, new String[]{"Any", "Has Location", "No Location"},
                            sel, theme, idx -> {
                                currentCriteria.hasLocation = idx == 1 ? Boolean.TRUE : idx == 2 ? Boolean.FALSE : null;
                                updateBadge.run();
                                if (onFilterChanged != null) onFilterChanged.run();
                            });
                    content.addView(rg);

                    EditText etS = createFilterInput(activity, density, theme, "South Latitude (-90 to 90)");
                    etS.addTextChangedListener(new DebounceWatcher(s -> {
                        try { currentCriteria.boundSouth = Double.parseDouble(s); } catch (Exception e) { currentCriteria.boundSouth = null; }
                        updateBadge.run();
                    }, onFilterChanged));
                    content.addView(etS);

                    EditText etN = createFilterInput(activity, density, theme, "North Latitude (-90 to 90)");
                    etN.addTextChangedListener(new DebounceWatcher(s -> {
                        try { currentCriteria.boundNorth = Double.parseDouble(s); } catch (Exception e) { currentCriteria.boundNorth = null; }
                        updateBadge.run();
                    }, onFilterChanged));
                    content.addView(etN);
                }));

        // 18. Favorite
        cards.put("favorite", addFilterCard(activity, container, density, theme, expandedSet, "Favorite",
                "Favorite / starred status",
                () -> Boolean.TRUE.equals(currentCriteria.favorite) ? "Favorited" :
                        Boolean.FALSE.equals(currentCriteria.favorite) ? "Not Favorited" : null,
                (content, updateBadge) -> {
                    int sel = Boolean.TRUE.equals(currentCriteria.favorite) ? 1 : Boolean.FALSE.equals(currentCriteria.favorite) ? 2 : 0;
                    RadioGroup rg = createRadioGroup(activity, new String[]{"Any", "Yes", "No"},
                            sel, theme, idx -> {
                                currentCriteria.favorite = idx == 1 ? Boolean.TRUE : idx == 2 ? Boolean.FALSE : null;
                                updateBadge.run();
                                if (onFilterChanged != null) onFilterChanged.run();
                            });
                    content.addView(rg);
                }));

        // 19. Exclude Shared Links
        cards.put("excludeShared", addFilterCard(activity, container, density, theme, expandedSet, "Exclude Shared",
                "Omit shared links",
                () -> currentCriteria.excludeShared ? "Active" : null,
                (content, updateBadge) -> {
                    CheckBox cbShared = new CheckBox(activity);
                    cbShared.setText("Exclude Shared Links");
                    cbShared.setTextColor(theme.textPrimary);
                    cbShared.setChecked(currentCriteria.excludeShared);
                    cbShared.setOnCheckedChangeListener((b, c) -> {
                        currentCriteria.excludeShared = c;
                        updateBadge.run();
                        if (onFilterChanged != null) onFilterChanged.run();
                    });
                    content.addView(cbShared);
                }));

        // 20. Exclude Favorites
        cards.put("excludeFavorites", addFilterCard(activity, container, density, theme, expandedSet, "Exclude Favorites",
                "Omit favorited items",
                () -> currentCriteria.excludeFavorites ? "Active" : null,
                (content, updateBadge) -> {
                    CheckBox cbFav = new CheckBox(activity);
                    cbFav.setText("Exclude Favorites");
                    cbFav.setTextColor(theme.textPrimary);
                    cbFav.setChecked(currentCriteria.excludeFavorites);
                    cbFav.setOnCheckedChangeListener((b, c) -> {
                        currentCriteria.excludeFavorites = c;
                        updateBadge.run();
                        if (onFilterChanged != null) onFilterChanged.run();
                    });
                    content.addView(cbFav);
                }));

        // 21. Sort by Size
        cards.put("sortBySize", addFilterCard(activity, container, density, theme, expandedSet, "Sorting",
                "Result sort order",
                () -> currentCriteria.sortBySize ? "Sort by size" : null,
                (content, updateBadge) -> {
                    CheckBox cbSort = new CheckBox(activity);
                    cbSort.setText("Sort by size");
                    cbSort.setTextColor(theme.textPrimary);
                    cbSort.setChecked(currentCriteria.sortBySize);
                    cbSort.setOnCheckedChangeListener((b, c) -> {
                        currentCriteria.sortBySize = c;
                        updateBadge.run();
                        if (onFilterChanged != null) onFilterChanged.run();
                    });
                    content.addView(cbSort);
                }));

        sRepopulateAlbumCardsRunnable = () -> {
            activity.runOnUiThread(() -> {
                if (includeAlbumsContentRef[0] != null) {
                    populateAlbumCheckboxes(activity, theme, includeAlbumsContentRef[0], includeAlbumsBadgeRef[0], false, onFilterChanged);
                }
                if (excludeAlbumsContentRef[0] != null) {
                    populateAlbumCheckboxes(activity, theme, excludeAlbumsContentRef[0], excludeAlbumsBadgeRef[0], true, onFilterChanged);
                }
            });
        };

        return cards;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // STEP 3: Choose Action Grid Builder (All 14 Actions from user.js)
    // ─────────────────────────────────────────────────────────────────────────
    public interface ItemsProvider {
        List<StorageScanner.MediaItem> get();
    }

    private static void performActionClick(Activity activity, String actionId, String actionLabel,
                                           ItemsProvider itemsProvider, Runnable[] refreshRunner,
                                           float density, Theme theme) {
        if ("localClean".equals(actionId)) {
            showSafeLocalCleanDialog(activity, density, theme, refreshRunner);
            return;
        }
        if ("stampFolder".equals(actionId)) {
            showStampFolderDialog(activity, density, theme);
            return;
        }
        if ("offloadFolder".equals(actionId)) {
            showOffloadFolderDialog(activity, density, theme);
            return;
        }
        List<StorageScanner.MediaItem> items = itemsProvider.get();
        if (items.isEmpty()) {
            if ("toTrash".equals(actionId) && currentCriteria.source == StorageScanner.SourceType.ALBUMS && !currentCriteria.albumsInclude.isEmpty()) {
                String param = TextUtils.join(",", currentCriteria.albumsInclude);
                showActionConfirmDialog(activity, "Delete " + currentCriteria.albumsInclude.size() + " empty album(s)?", () -> {
                    executeDbActionAsync(activity, actionId, items, param, refreshRunner);
                }, density, theme);
                return;
            }
            Toast.makeText(activity, "No matching items to perform " + actionLabel, Toast.LENGTH_SHORT).show();
            return;
        }

        if ("exportDcim".equals(actionId)) {
            File latestFailures = getLatestFailureFile();
            if (latestFailures != null) {
                List<StorageScanner.MediaItem> failedItems = loadFailedItemsFromJson(latestFailures);
                if (!failedItems.isEmpty()) {
                    showM3DualActionDialog(
                            activity, density, theme,
                            "Retry Previous Failures?",
                            "Found " + failedItems.size() + " item(s) that failed in a previous export.\n\nWould you like to retry those failed items now, or export the " + items.size() + " selected items?",
                            "Retry Failed (" + failedItems.size() + ")",
                            () -> {
                                latestFailures.delete();
                                exportItemsToDcim(activity, failedItems, density, theme);
                            },
                            "Export Selected (" + items.size() + ")",
                            () -> exportItemsToDcim(activity, items, density, theme)
                    );
                    return;
                }
            }
            exportItemsToDcim(activity, items, density, theme);
        } else if ("safeOffload".equals(actionId)) {
            showSafeOffloadConfirmDialog(activity, items, density, theme);
        } else if ("exportMetadata".equals(actionId)) {
            showM3DualActionDialog(
                    activity, density, theme,
                    "Export Metadata (CSV)",
                    "Choose the CSV export format for " + items.size() + " selected item(s).\n\n• Basic CSV includes filename, dates, dimensions, and size.\n• Full CSV adds locations, descriptions, and private URLs.",
                    "Basic CSV",
                    () -> exportCsvFile(activity, items, false),
                    "Full CSV",
                    () -> PhenotypeFlagManager.createM3MessageDialog(
                            activity,
                            "Save Full Metadata CSV?",
                            "Full CSV contains personal metadata and private media links. Save it to Downloads?",
                            "Save",
                            () -> exportCsvFile(activity, items, true),
                            false
                    ).show()
            );
        } else if ("toNewAlbum".equals(actionId)) {
            showNewAlbumDialog(activity, items, refreshRunner, density, theme);
        } else if ("toExistingAlbum".equals(actionId)) {
            showAlbumPickerDialog(activity, items, refreshRunner, density, theme);
        } else if ("removeFromAlbum".equals(actionId)) {
            String param = (currentCriteria.source == StorageScanner.SourceType.ALBUMS && !currentCriteria.albumsInclude.isEmpty())
                    ? TextUtils.join(",", currentCriteria.albumsInclude) : null;
            showActionConfirmDialog(activity, "Remove " + items.size() + " item(s) from album?", () -> {
                executeDbActionAsync(activity, actionId, items, param, refreshRunner);
            }, density, theme);
        } else if ("lock".equals(actionId)) {
            int count = items.size();
            String title = (count == 1) ? "Move to Locked Folder?" : ("Move " + count + " items to Locked Folder?");
            int accountId = (currentAccount != null) ? currentAccount.accountId : -1;
            boolean backupEnabled = StorageScanner.isLockedFolderBackupEnabled(activity, accountId);
            String msg = backupEnabled
                    ? "These photos & videos will be hidden and won’t show up as you scroll through Google Photos or in other apps."
                    : "These photos & videos will be hidden and won’t show up as you scroll through Google Photos or in other apps, and won’t be backed up.";
            showActionConfirmDialog(activity, title, msg, "Move", () -> {
                StorageScanner.AccountInfo capturedAccount = currentAccount;
                List<StorageScanner.MediaItem> capturedItems = new ArrayList<>(items);
                THREAD_POOL.execute(() -> {
                    boolean local = capturedAccount != null && capturedItems.stream().anyMatch(it -> StorageScanner.resolveLocalFilePath(capturedAccount, it.dedupKey) != null);
                    MAIN_HANDLER.post(() -> {
                        Runnable move = () -> {
                            if (currentAccount == capturedAccount && !activity.isFinishing() && !activity.isDestroyed())
                                executeDbActionAsync(activity, actionId, capturedItems, null, refreshRunner);
                        };
                        if (local && Build.VERSION.SDK_INT >= 30 && !Environment.isExternalStorageManager())
                            app.morphe.extension.shared.requests.AllFilesPermission.request(activity, move);
                        else move.run();
                    });
                });
            }, density, theme);
        } else if ("unLock".equals(actionId)) {
            int count = items.size();
            String title = (count == 1) ? "Move out of Locked Folder?" : ("Move " + count + " items out of Locked Folder?");
            int accountId = (currentAccount != null) ? currentAccount.accountId : -1;
            boolean lockerBackupEnabled = StorageScanner.isLockedFolderBackupEnabled(activity, accountId);
            int localCount = 0;
            for (StorageScanner.MediaItem it : items) {
                boolean backedUp = it.isCloudBackedUp || StorageScanner.isItemCloudBackedUp(it);
                if (!lockerBackupEnabled || !backedUp) {
                    localCount++;
                }
            }
            StringBuilder msgBuilder = new StringBuilder();
            if (localCount == 0) {
                msgBuilder.append("These photos & videos will be moved out of Locked Folder and will appear in your Google Photos library.");
            } else {
                msgBuilder.append("These photos & videos will no longer be hidden and can now show up as you scroll through Google Photos or in other apps.");
                msgBuilder.append("\n\n⚠️ Storage Notice:\n");
                if (localCount == count) {
                    msgBuilder.append("These items are stored locally only without cloud backup. Moving them out will place them into local device storage (under device folders, e.g. DCIM/Pictures) and will not appear in your cloud photos timeline until backed up.");
                } else {
                    msgBuilder.append(localCount).append(" of these items are stored locally only without cloud backup. Moving them out will place them into local device storage (under device folders, e.g. DCIM/Pictures) and will not appear in your cloud photos timeline until backed up.");
                }
            }
            showActionConfirmDialog(activity, title, msgBuilder.toString(), "Move out", () -> {
                executeDbActionAsync(activity, actionId, items, null, refreshRunner);
            }, density, theme);
        } else if ("setDateFromFilename".equals(actionId)) {
            showActionConfirmDialog(activity, "Update date from filename for " + items.size() + " item(s)?", () -> {
                executeDbActionAsync(activity, actionId, items, null, refreshRunner);
            }, density, theme);
        } else if ("toTrash".equals(actionId)) {
            String param = null;
            String confirmMsg;
            if (currentCriteria.source == StorageScanner.SourceType.ALBUMS && !currentCriteria.albumsInclude.isEmpty()) {
                param = TextUtils.join(",", currentCriteria.albumsInclude);
                confirmMsg = "Move " + items.size() + " items to Trash and delete " + currentCriteria.albumsInclude.size() + " album(s)?";
            } else if (currentCriteria.source == StorageScanner.SourceType.SHARED) {
                confirmMsg = "Move " + items.size() + " items to Trash?\n\nNote: Items only inside shared conversations or un-saved shared albums cannot be trashed here — leave the conversation or use Remove from Album instead.";
            } else {
                confirmMsg = "Move " + items.size() + " items to Trash?";
            }
            final String targetAlbumKeys = param;
            showActionConfirmDialog(activity, confirmMsg, () -> {
                executeDbActionAsync(activity, actionId, items, targetAlbumKeys, refreshRunner);
            }, density, theme);
        } else {
            executeDbActionAsync(activity, actionId, items, null, refreshRunner);
        }
    }

    private static LinearLayout buildActionButtonsGrid(Activity activity, float density, Theme theme,
                                                        ItemsProvider itemsProvider, Runnable[] refreshRunner,
                                                        Map<String, TextView> actionButtonsOut) {
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);

        boolean isLarge = PhenotypeFlagManager.isLargeScreen(activity);
        boolean isLandscape = activity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        int actionCols = isLarge ? (isLandscape ? 4 : 3) : 2;

        if (!isLarge) {
            container.setPadding((int) (12 * density), (int) (10 * density), (int) (12 * density), (int) (8 * density));
            container.setBackground(MorpheUiPrimitives.outlinedDrawable(
                    theme.surfaceContainer, theme.cardBorder, (int) Math.max(1, density), 16 * density));
        }

        String[][][] categoryDefs = new String[][][]{
                {
                        {"__HEADER__", "Export & Space Recovery", String.valueOf(MaterialVectorDrawable.TYPE_DOWNLOAD)},
                        {"safeOffload", "Safe Offload (Free Cloud Space)", String.valueOf(MaterialVectorDrawable.TYPE_CLOUD)},
                        {"exportDcim", "Export to DCIM", String.valueOf(MaterialVectorDrawable.TYPE_DOWNLOAD)},
                        {"stampFolder", "Stamp Folder", String.valueOf(MaterialVectorDrawable.TYPE_TAG)},
                        {"offloadFolder", "Offload Folder", String.valueOf(MaterialVectorDrawable.TYPE_STORAGE)},
                        {"localClean", "Safe Local Clean", String.valueOf(MaterialVectorDrawable.TYPE_SHIELD)},
                        {"exportMetadata", "Export Metadata (CSV)", String.valueOf(MaterialVectorDrawable.TYPE_EXPORT)}
                },
                {
                        {"__HEADER__", "Organize & Curate", String.valueOf(MaterialVectorDrawable.TYPE_FOLDER)},
                        {"toNewAlbum", "New Album", String.valueOf(MaterialVectorDrawable.TYPE_ADD)},
                        {"toExistingAlbum", "Add to Album", String.valueOf(MaterialVectorDrawable.TYPE_FOLDER)},
                        {"removeFromAlbum", "Remove from Album", String.valueOf(MaterialVectorDrawable.TYPE_COLLAPSE)},
                        {"setDateFromFilename", "Date from Name", String.valueOf(MaterialVectorDrawable.TYPE_CALENDAR)},
                        {"toFavorite", "Favorite", String.valueOf(MaterialVectorDrawable.TYPE_STAR)},
                        {"unFavorite", "Un-Favorite", String.valueOf(MaterialVectorDrawable.TYPE_STAR)},
                        {"toArchive", "Archive", String.valueOf(MaterialVectorDrawable.TYPE_ARCHIVE)},
                        {"unArchive", "Un-Archive", String.valueOf(MaterialVectorDrawable.TYPE_EXPAND)}
                },
                {
                        {"__HEADER__", "Privacy & Trash", String.valueOf(MaterialVectorDrawable.TYPE_LOCK)},
                        {"lock", "Move to Locker", String.valueOf(MaterialVectorDrawable.TYPE_LOCK)},
                        {"unLock", "Unlock", String.valueOf(MaterialVectorDrawable.TYPE_LOCK)},
                        {"toTrash", "Trash", String.valueOf(MaterialVectorDrawable.TYPE_DELETE)},
                        {"restoreTrash", "Restore", String.valueOf(MaterialVectorDrawable.TYPE_REFRESH)}
                }
        };

        for (int g = 0; g < categoryDefs.length; g++) {
            String[][] group = categoryDefs[g];
            if (!isLarge) {
                TextView tvCat = new TextView(activity);
                tvCat.setText(group[0][1]);
                tvCat.setTextSize(11.5f);
                tvCat.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                tvCat.setTextColor(theme.textSecondary);
                tvCat.setPadding((int) (2 * density), g == 0 ? 0 : (int) (8 * density), 0, (int) (6 * density));
                container.addView(tvCat);
            }

            int itemCount = group.length - 1;
            LinearLayout currentRow = null;
            for (int idx = 0; idx < itemCount; idx++) {
                String[] def = group[idx + 1];
                final String actionId = def[0];
                final String actionLabel = def[1];
                final int iconType = Integer.parseInt(def[2]);

                if (idx % actionCols == 0) {
                    currentRow = new LinearLayout(activity);
                    currentRow.setOrientation(LinearLayout.HORIZONTAL);
                    currentRow.setLayoutParams(new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                    container.addView(currentRow);
                }

                boolean isPrimaryExport = "safeOffload".equals(actionId) || "exportDcim".equals(actionId);
                boolean isTrash = "toTrash".equals(actionId);
                int fg = isPrimaryExport ? theme.onPrimaryContainer
                        : (isTrash ? MorpheUiPrimitives.dangerFg(theme) : theme.textPrimary);
                int bg = isPrimaryExport ? theme.primaryContainer
                        : (isTrash ? MorpheUiPrimitives.dangerBg(theme) : (isLarge ? theme.surfaceContainer : theme.card));
                int stroke = isPrimaryExport ? theme.cardBorderActive : theme.cardBorder;
                int iconTint = isPrimaryExport ? theme.onPrimaryContainer
                        : (isTrash ? MorpheUiPrimitives.dangerFg(theme) : theme.primary);

                TextView btn = new TextView(activity);
                btn.setText(actionLabel);
                btn.setTextSize(isLarge && isLandscape ? 11.5f : 12.5f);
                btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                btn.setTextColor(fg);
                btn.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
                btn.setMaxLines(2);
                btn.setEllipsize(TextUtils.TruncateAt.END);
                btn.setClickable(true);
                btn.setFocusable(true);
                btn.setMinimumHeight((int) ((isLarge && isLandscape ? 36 : 44) * density));
                int padV = (int) ((isLarge && isLandscape ? 6 : 10) * density);
                int padH = (int) ((isLarge && isLandscape ? 8 : 11) * density);
                btn.setPadding(padH, padV, padH, padV);
                btn.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                        bg, 0x225AE3CF, stroke, (int) Math.max(1, density), 12 * density));

                MaterialVectorDrawable icon = new MaterialVectorDrawable(iconType, iconTint);
                int icPx = (int) (15 * density);
                icon.setBounds(0, 0, icPx, icPx);
                btn.setCompoundDrawables(icon, null, null, null);
                btn.setCompoundDrawablePadding((int) (7 * density));

                LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                bLp.bottomMargin = (int) (6 * density);
                if (idx % actionCols != actionCols - 1) bLp.rightMargin = (int) (6 * density);
                btn.setLayoutParams(bLp);

                btn.setOnClickListener(v -> {
                    if (btn.getAlpha() < 0.6f) {
                        String disabledHint = getActionDisabledHint(actionId, currentCriteria);
                        Toast.makeText(activity, disabledHint != null ? disabledHint : "Action not applicable for current source", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    performActionClick(activity, actionId, actionLabel, itemsProvider, refreshRunner, density, theme);
                });

                if (actionButtonsOut != null) actionButtonsOut.put(actionId, btn);
                if (currentRow != null) currentRow.addView(btn);
            }

            int remainder = itemCount % actionCols;
            if (remainder != 0 && currentRow != null) {
                for (int r = remainder; r < actionCols; r++) {
                    View emptySpacer = new View(activity);
                    LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(0, 0, 1f);
                    if (r < actionCols - 1) spLp.rightMargin = (int) (6 * density);
                    emptySpacer.setLayoutParams(spLp);
                    currentRow.addView(emptySpacer);
                }
            }
        }

        return container;
    }

    private static String getActionDisabledHint(String actionId, StorageScanner.FilterCriteria crit) {
        if ("toTrash".equals(actionId)) {
            return "Items are already in Trash";
        }
        if ("restoreTrash".equals(actionId)) return "Source must be Trash to restore items";
        if ("toArchive".equals(actionId)) {
            if (crit.source == StorageScanner.SourceType.LOCKED) return "Cannot archive items in Locked Folder";
            return "Items are already archived";
        }
        if ("unArchive".equals(actionId)) return "Items are not archived";
        if ("toFavorite".equals(actionId)) {
            if (crit.source == StorageScanner.SourceType.LOCKED) return "Cannot favorite items in Locked Folder";
            return "Items are already favorited";
        }
        if ("unFavorite".equals(actionId)) return "Items are not favorited";
        if ("removeFromAlbum".equals(actionId)) return "Source must be Albums with an active album selected";
        if ("lock".equals(actionId)) {
            if (crit.source == StorageScanner.SourceType.LOCKED) return "Items are already in Locked Folder";
            if (crit.source == StorageScanner.SourceType.TRASH) return "Cannot move Trash items to Locked Folder";
            return null;
        }
        if ("unLock".equals(actionId)) return "Source must be Locked Folder to unlock items";
        if ("setDateFromFilename".equals(actionId)) return "Cannot update date for items in Trash";
        if ("toNewAlbum".equals(actionId) || "toExistingAlbum".equals(actionId)) {
            if (crit.source == StorageScanner.SourceType.TRASH) return "Cannot add Trash items to albums";
        }
        return null;
    }

    private static void updateActionStates(StorageScanner.SourceType src, StorageScanner.FilterCriteria crit, Map<String, TextView> actionButtons) {
        if (actionButtons == null || actionButtons.isEmpty()) return;

        boolean isLocked = (src == StorageScanner.SourceType.LOCKED);
        boolean isTrash = (src == StorageScanner.SourceType.TRASH);

        boolean archivedOnly = Boolean.TRUE.equals(crit.archived);
        boolean archivedExcluded = Boolean.FALSE.equals(crit.archived);
        boolean favoritesOnly = Boolean.TRUE.equals(crit.favorite) || src == StorageScanner.SourceType.FAVORITES;
        boolean favoritesExcluded = Boolean.FALSE.equals(crit.favorite) || crit.excludeFavorites;

        setActionState(actionButtons.get("toNewAlbum"), !isTrash);
        setActionState(actionButtons.get("toExistingAlbum"), !isTrash);
        setActionState(actionButtons.get("removeFromAlbum"), !isLocked && src == StorageScanner.SourceType.ALBUMS && !crit.albumsInclude.isEmpty());

        setActionState(actionButtons.get("toTrash"), !isTrash);
        setActionState(actionButtons.get("restoreTrash"), isTrash);

        setActionState(actionButtons.get("toArchive"), !isLocked && !isTrash && !archivedOnly);
        setActionState(actionButtons.get("unArchive"), !isLocked && !isTrash && !archivedExcluded);

        setActionState(actionButtons.get("toFavorite"), !isLocked && !isTrash && !favoritesOnly && src != StorageScanner.SourceType.FAVORITES);
        setActionState(actionButtons.get("unFavorite"), !isLocked && !isTrash && !favoritesExcluded);

        setActionState(actionButtons.get("lock"), !isTrash && !isLocked);
        setActionState(actionButtons.get("unLock"), isLocked);
        setActionState(actionButtons.get("setDateFromFilename"), !isTrash);
        setActionState(actionButtons.get("localClean"), true);
        setActionState(actionButtons.get("stampFolder"), true);
        setActionState(actionButtons.get("offloadFolder"), true);
        setActionState(actionButtons.get("exportMetadata"), true);
    }

    private static void setActionState(TextView btn, boolean enabled) {
        if (btn == null) return;
        btn.setAlpha(enabled ? 1.0f : 0.35f);
    }

    private static void showNewAlbumDialog(Activity activity, List<StorageScanner.MediaItem> items, Runnable[] refreshRunner, float density, Theme theme) {
        Dialog d = new Dialog(activity);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(createRoundedDrawable(theme.surface, 20 * density));
        int p = (int) (20 * density);
        box.setPadding(p, p, p, (int) (14 * density));

        TextView tv = new TextView(activity);
        tv.setText("Add " + items.size() + " items to New Album");
        tv.setTextSize(15f);
        tv.setTextColor(theme.textPrimary);
        tv.setTypeface(null, Typeface.BOLD);
        box.addView(tv);

        EditText et = createFilterInput(activity, density, theme, "Album title...");
        LinearLayout.LayoutParams etLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        etLp.topMargin = (int) (12 * density);
        etLp.bottomMargin = (int) (12 * density);
        et.setLayoutParams(etLp);
        box.addView(et);

        LinearLayout btnRow = new LinearLayout(activity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.END);

        TextView btnCancel = new TextView(activity);
        btnCancel.setText("Cancel");
        btnCancel.setTextSize(13f);
        btnCancel.setTextColor(theme.primary);
        btnCancel.setPadding((int) (14 * density), (int) (8 * density), (int) (14 * density), (int) (8 * density));
        btnCancel.setBackground(createActionPillDrawable(theme.surfaceContainer, 14 * density));
        btnCancel.setOnClickListener(v -> d.dismiss());
        btnRow.addView(btnCancel);

        TextView btnCreate = new TextView(activity);
        btnCreate.setText("Create & Add");
        btnCreate.setTextSize(13f);
        btnCreate.setTypeface(null, Typeface.BOLD);
        btnCreate.setTextColor(theme.onPrimary);
        btnCreate.setPadding((int) (16 * density), (int) (8 * density), (int) (16 * density), (int) (8 * density));
        btnCreate.setBackground(createActionPillDrawable(theme.primary, 14 * density));
        LinearLayout.LayoutParams okLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        okLp.leftMargin = (int) (8 * density);
        btnCreate.setLayoutParams(okLp);
        btnCreate.setOnClickListener(v -> {
            String title = et.getText() != null ? et.getText().toString().trim() : "";
            if (title.isEmpty()) {
                Toast.makeText(activity, "Please enter an album title", Toast.LENGTH_SHORT).show();
                return;
            }
            d.dismiss();
            executeDbActionAsync(activity, "toNewAlbum", items, title, refreshRunner);
        });
        btnRow.addView(btnCreate);

        box.addView(btnRow);
        d.setContentView(box);
        d.show();

        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int screenWidth = activity.getResources().getDisplayMetrics().widthPixels;
            w.setLayout((int) (screenWidth * 0.90f), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private static void showAlbumPickerDialog(Activity activity, List<StorageScanner.MediaItem> items, Runnable[] refreshRunner, float density, Theme theme) {
        Dialog d = new Dialog(activity);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(createRoundedDrawable(theme.surface, 20 * density));
        int p = (int) (16 * density);
        box.setPadding(p, p, p, (int) (12 * density));

        TextView tv = new TextView(activity);
        tv.setText("Select Album (" + items.size() + " items)");
        tv.setTextSize(15f);
        tv.setTextColor(theme.textPrimary);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setPadding(0, 0, 0, (int) (8 * density));
        box.addView(tv);

        EditText etSearch = createFilterInput(activity, density, theme, "Search album...");
        box.addView(etSearch);

        ScrollView sv = new ScrollView(activity);
        LinearLayout.LayoutParams svLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (260 * density));
        svLp.topMargin = (int) (6 * density);
        svLp.bottomMargin = (int) (10 * density);
        sv.setLayoutParams(svLp);

        LinearLayout albumListLayout = new LinearLayout(activity);
        albumListLayout.setOrientation(LinearLayout.VERTICAL);
        sv.addView(albumListLayout);
        box.addView(sv);

        // Load albums in background
        THREAD_POOL.execute(() -> {
            List<StorageScanner.AlbumInfo> allAlbums = StorageScanner.getAvailableAlbums(currentAccount);
            MAIN_HANDLER.post(() -> {
                Runnable populate = () -> {
                    albumListLayout.removeAllViews();
                    String query = etSearch.getText() != null ? etSearch.getText().toString().trim().toLowerCase() : "";
                    int shown = 0;
                    for (StorageScanner.AlbumInfo alb : allAlbums) {
                        if (!query.isEmpty() && !alb.title.toLowerCase().contains(query)) {
                            continue;
                        }
                        shown++;
                        TextView albRow = new TextView(activity);
                        albRow.setText(alb.title + " (" + alb.itemCount + ")");
                        albRow.setTextSize(13f);
                        albRow.setTextColor(theme.textPrimary);
                        albRow.setPadding((int) (12 * density), (int) (10 * density), (int) (12 * density), (int) (10 * density));
                        albRow.setBackground(createActionPillDrawable(theme.surfaceContainer, 10 * density));
                        albRow.setClickable(true);
                        albRow.setFocusable(true);
                        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        rLp.bottomMargin = (int) (4 * density);
                        albRow.setLayoutParams(rLp);

                        albRow.setOnClickListener(v -> {
                            d.dismiss();
                            executeDbActionAsync(activity, "toExistingAlbum", items, alb.mediaKey, refreshRunner);
                        });
                        albumListLayout.addView(albRow);
                    }
                    if (shown == 0) {
                        TextView tvEmpty = new TextView(activity);
                        tvEmpty.setText("No albums found.");
                        tvEmpty.setTextSize(12.5f);
                        tvEmpty.setTextColor(theme.textSecondary);
                        tvEmpty.setGravity(Gravity.CENTER);
                        tvEmpty.setPadding(0, (int) (16 * density), 0, (int) (16 * density));
                        albumListLayout.addView(tvEmpty);
                    }
                };

                populate.run();
                etSearch.addTextChangedListener(new TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override public void onTextChanged(CharSequence s, int start, int before, int count) { populate.run(); }
                    @Override public void afterTextChanged(Editable s) {}
                });
            });
        });

        LinearLayout btnRow = new LinearLayout(activity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.END);

        TextView btnCancel = new TextView(activity);
        btnCancel.setText("Cancel");
        btnCancel.setTextSize(13f);
        btnCancel.setTextColor(theme.primary);
        btnCancel.setPadding((int) (14 * density), (int) (8 * density), (int) (14 * density), (int) (8 * density));
        btnCancel.setBackground(createActionPillDrawable(theme.surfaceContainer, 14 * density));
        btnCancel.setOnClickListener(v -> d.dismiss());
        btnRow.addView(btnCancel);

        box.addView(btnRow);
        d.setContentView(box);
        d.show();

        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int screenWidth = activity.getResources().getDisplayMetrics().widthPixels;
            w.setLayout((int) (screenWidth * 0.90f), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private static void executeDbActionAsync(Activity activity, String actionId, List<StorageScanner.MediaItem> items, String param, Runnable[] refreshRunner) {
        final int itemCount = (items != null) ? items.size() : 0;
        final boolean isBulk = itemCount >= 25;
        final StorageScanner.AccountInfo capturedAccount = currentAccount;

        final String actionTitle;
        if ("toTrash".equals(actionId)) actionTitle = "Moving to Trash";
        else if ("restoreTrash".equals(actionId)) actionTitle = "Restoring from Trash";
        else if ("lock".equals(actionId)) actionTitle = "Moving to Locked Folder";
        else if ("unLock".equals(actionId)) actionTitle = "Moving out of Locked Folder";
        else if ("setDateFromFilename".equals(actionId)) actionTitle = "Updating Dates from Filename";
        else if ("toArchive".equals(actionId)) actionTitle = "Archiving Media";
        else if ("unArchive".equals(actionId)) actionTitle = "Un-Archiving Media";
        else if ("toFavorite".equals(actionId)) actionTitle = "Adding to Favorites";
        else if ("unFavorite".equals(actionId)) actionTitle = "Removing from Favorites";
        else if ("toNewAlbum".equals(actionId) || "toExistingAlbum".equals(actionId)) actionTitle = "Adding to Album";
        else if ("safeOffload".equals(actionId)) actionTitle = "Safe Offload";
        else actionTitle = "Processing Media";

        MAIN_HANDLER.post(() -> {
            if (sProgressBar != null) sProgressBar.setVisibility(View.VISIBLE);
            if (sTvProgressInfo != null) {
                sTvProgressInfo.setText("Processing " + itemCount + " items...");
                sTvProgressInfo.setVisibility(View.VISIBLE);
            }
            if (isBulk && activity != null && !activity.isFinishing()) {
                Toast.makeText(activity, actionTitle + " for " + itemCount + " items running in background.", Toast.LENGTH_SHORT).show();
            }
        });

        ExportForegroundService.BatchRequest request = new ExportForegroundService.BatchRequest(
                capturedAccount,
                actionId,
                actionTitle,
                items,
                param,
                res -> {
                    if (sProgressBar != null) sProgressBar.setVisibility(View.GONE);
                    if (sTvProgressInfo != null) {
                        sTvProgressInfo.setText("");
                        sTvProgressInfo.setVisibility(View.GONE);
                    }
                    if (!res.success && res.message != null && res.message.length() > 80
                            && activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                        PhenotypeFlagManager.createM3MessageDialog(
                                activity, "Action Failed", res.message, "OK", () -> {}, false
                        ).show();
                    } else if (activity != null && !activity.isFinishing()) {
                        Toast.makeText(activity, res.message, res.success ? Toast.LENGTH_SHORT : Toast.LENGTH_LONG).show();
                    }
                    if (res.success) {
                        if ("toTrash".equals(actionId) && currentCriteria.source == StorageScanner.SourceType.ALBUMS) {
                            currentCriteria.albumsInclude.clear();
                        }
                        THREAD_POOL.execute(() -> {
                            List<StorageScanner.AlbumInfo> updatedAlbums = capturedAccount != null
                                    ? StorageScanner.getAvailableAlbums(capturedAccount)
                                    : null;
                            MAIN_HANDLER.post(() -> {
                                if (updatedAlbums != null && currentAccount == capturedAccount) {
                                    availableAlbums = updatedAlbums;
                                    if (sRepopulateAlbumCardsRunnable != null) {
                                        sRepopulateAlbumCardsRunnable.run();
                                    }
                                }
                                if (refreshRunner != null && refreshRunner[0] != null) {
                                    refreshRunner[0].run();
                                }
                            });
                        });
                    }
                });
        ExportForegroundService.startBatchAction(activity, request);
    }

    private static void exportCsvFile(Activity activity, List<StorageScanner.MediaItem> items, boolean full) {
        THREAD_POOL.execute(() -> {
            try {
                File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (!dir.exists()) dir.mkdirs();
                String name = "Google_Photos_Toolkit_" + formatFileTimestamp() + ".csv";
                File file = new File(dir, name);
                try (java.io.BufferedWriter bw = new java.io.BufferedWriter(new java.io.OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8), 65536)) {
                    StorageScanner.exportToCsv(items, full, bw);
                }
                MAIN_HANDLER.post(() -> {
                    Toast.makeText(activity, "Saved CSV with " + items.size() + " items to Download/" + name, Toast.LENGTH_LONG).show();
                });
            } catch (Throwable t) {
                MAIN_HANDLER.post(() -> {
                    Toast.makeText(activity, "Export failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private static void sortMediaItems(List<StorageScanner.MediaItem> items, SortOrder order) {
        if (items == null || items.size() <= 1) return;
        items.sort((a, b) -> {
            switch (order) {
                case DATE_ASC:
                    return Long.compare(a.captureTimestamp, b.captureTimestamp);
                case SIZE_DESC:
                    return Long.compare(b.sizeBytes, a.sizeBytes);
                case SIZE_ASC:
                    return Long.compare(a.sizeBytes, b.sizeBytes);
                case QUOTA_DESC:
                    int qComp = Long.compare(b.quotaBytes > 0 ? 1 : 0, a.quotaBytes > 0 ? 1 : 0);
                    if (qComp != 0) return qComp;
                    return Long.compare(b.quotaBytes, a.quotaBytes);
                case NAME_ASC:
                    String na = a.filename != null ? a.filename : "";
                    String nb = b.filename != null ? b.filename : "";
                    return na.compareToIgnoreCase(nb);
                case DATE_DESC:
                default:
                    return Long.compare(b.captureTimestamp, a.captureTimestamp);
            }
        });
    }

    private static void showSortPickerDialog(Activity activity, Runnable onSortChanged, float density, Theme theme) {
        Dialog d = new Dialog(activity);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(createRoundedDrawable(theme.surface, 20 * density));
        int p = (int) (18 * density);
        box.setPadding(p, p, p, (int) (14 * density));

        TextView tv = new TextView(activity);
        tv.setText("Sort Results By");
        tv.setTextSize(15f);
        tv.setTextColor(theme.textPrimary);
        tv.setTypeface(null, Typeface.BOLD);
        box.addView(tv);

        TextView sub = new TextView(activity);
        sub.setText("Choose sorting criteria for matched items:");
        sub.setTextSize(11.5f);
        sub.setTextColor(theme.textSecondary);
        sub.setPadding(0, (int) (4 * density), 0, (int) (10 * density));
        box.addView(sub);

        for (SortOrder order : SortOrder.values()) {
            boolean isCur = (order == currentSortOrder);

            LinearLayout optRow = new LinearLayout(activity);
            optRow.setOrientation(LinearLayout.HORIZONTAL);
            optRow.setGravity(Gravity.CENTER_VERTICAL);
            optRow.setPadding((int) (12 * density), (int) (10 * density), (int) (12 * density), (int) (10 * density));
            optRow.setBackground(createActionPillDrawable(isCur ? theme.primaryContainer : theme.surfaceContainer, 10 * density));
            LinearLayout.LayoutParams oLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            oLp.bottomMargin = (int) (6 * density);
            optRow.setLayoutParams(oLp);

            TextView optTv = new TextView(activity);
            optTv.setText(order.fullLabel);
            optTv.setTextSize(12.5f);
            optTv.setTypeface(null, isCur ? Typeface.BOLD : Typeface.NORMAL);
            optTv.setTextColor(isCur ? theme.onPrimaryContainer : theme.textPrimary);
            optRow.addView(optTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            if (isCur) {
                TextView check = new TextView(activity);
                check.setText("✓");
                check.setTextSize(13f);
                check.setTypeface(null, Typeface.BOLD);
                check.setTextColor(theme.primary);
                optRow.addView(check);
            }

            optRow.setClickable(true);
            optRow.setFocusable(true);
            optRow.setOnClickListener(v -> {
                currentSortOrder = order;
                d.dismiss();
                if (onSortChanged != null) onSortChanged.run();
            });
            box.addView(optRow);
        }

        d.setContentView(box);
        d.show();

        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int sw = activity.getResources().getDisplayMetrics().widthPixels;
            w.setLayout(Math.min((int) (sw * 0.88f), (int) (380 * density)), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private static File downloadRemoteFileGlide(Context context, String urlStr, int accountId) {
        if (urlStr == null || urlStr.trim().isEmpty()) return null;
        if (context == null) context = app.morphe.extension.shared.Utils.getContext();
        if (context == null) return null;

        try {
            Object requestManager = getGlideRequestManager(context);
            if (requestManager == null) return null;

            // 1. Find as(Class) method or asFile()
            Object fileReqBuilder = null;
            for (Method m : requestManager.getClass().getMethods()) {
                Class<?>[] pt = m.getParameterTypes();
                if (pt.length == 1 && pt[0] == Class.class && m.getReturnType() != void.class) {
                    try {
                        fileReqBuilder = m.invoke(requestManager, File.class);
                        if (fileReqBuilder != null) break;
                    } catch (Throwable ignored) {}
                }
            }
            if (fileReqBuilder == null) {
                try {
                    Method asFileMethod = requestManager.getClass().getMethod("asFile");
                    fileReqBuilder = asFileMethod.invoke(requestManager);
                } catch (Throwable ignored) {}
            }

            if (fileReqBuilder == null) return null;

            // 2. Build RemoteMediaModel if http/https
            Object model = null;
            if (urlStr.startsWith("http://") || urlStr.startsWith("https://")) {
                List<String[]> modelPairs = ToolkitBindings.pairCandidates(
                        ToolkitBindings.getRemoteMediaModelClass(),
                        ToolkitBindings.getRemoteMediaOptionsClass(),
                        ToolkitMappings.REMOTE_MEDIA_MODEL_PAIRS);
                for (String[] pair : modelPairs) {
                    try {
                        Class<?> mClass = Class.forName(pair[0]);
                        Class<?> oClass = Class.forName(pair[1]);
                        Object defaultOptions = oClass.getField("a").get(null);
                        Constructor<?> ctor = mClass.getConstructor(String.class, int.class, oClass);
                        model = ctor.newInstance(urlStr, accountId, defaultOptions);
                        if (model != null) break;
                    } catch (Throwable ignored) {}
                }
            }

            Object targetModel = (model != null) ? model : (urlStr.startsWith("content://") || urlStr.startsWith("file://") ? Uri.parse(urlStr) : urlStr);

            // 3. Directly invoke load(targetModel) on fileReqBuilder
            Object req = null;
            Class<?> frbClass = fileReqBuilder.getClass();
            String[] candidateNames = (model != null) ? new String[]{"l", "load"} : new String[]{"l", "m", "j", "load"};
            for (String mName : candidateNames) {
                for (Method m : frbClass.getMethods()) {
                    if (m.getName().equals(mName) && m.getParameterTypes().length == 1) {
                        Class<?> pt = m.getParameterTypes()[0];
                        if (pt.isInstance(targetModel) || pt == Object.class || (pt == String.class && targetModel instanceof String) || (pt == Uri.class && targetModel instanceof Uri)) {
                            try {
                                m.setAccessible(true);
                                req = m.invoke(fileReqBuilder, targetModel);
                                if (req != null) break;
                            } catch (Throwable ignored) {}
                        }
                    }
                }
                if (req != null) break;
            }

            if (req == null) {
                for (Method m : frbClass.getMethods()) {
                    if (m.getParameterTypes().length == 1 && m.getReturnType() != void.class) {
                        Class<?> pt = m.getParameterTypes()[0];
                        if (pt.isInstance(targetModel) || pt == Object.class) {
                            try {
                                m.setAccessible(true);
                                req = m.invoke(fileReqBuilder, targetModel);
                                if (req != null) break;
                            } catch (Throwable ignored) {}
                        }
                    }
                }
            }

            if (req != null) {
                for (Method m : req.getClass().getMethods()) {
                    Class<?>[] pt = m.getParameterTypes();
                    if (pt.length == 2 && pt[0] == int.class && pt[1] == int.class && java.util.concurrent.Future.class.isAssignableFrom(m.getReturnType())) {
                        java.util.concurrent.Future<?> future = (java.util.concurrent.Future<?>) m.invoke(req, Integer.MIN_VALUE, Integer.MIN_VALUE);
                        if (future != null) {
                            Object res = future.get(45, java.util.concurrent.TimeUnit.SECONDS);
                            if (res instanceof File) {
                                File f = (File) res;
                                if (f.exists() && f.length() > 0) {
                                    Logger.printInfo(() -> "downloadRemoteFileGlide downloaded full-res file: " + f.length() + " bytes");
                                    return f;
                                }
                            }
                        }
                        break;
                    }
                }
            }
        } catch (Throwable t) {
            Logger.printInfo(() -> "downloadRemoteFileGlide error: " + t.getMessage());
        }
        return null;
    }

    private static void showExportStatusPopup(Activity activity, float density, Theme theme) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        MediaExportEngine engine = MediaExportEngine.getInstance(activity);
        ExportSessionLedger.SessionSnapshot initialSnap = engine.getSnapshot();

        Dialog progressDialog = new Dialog(activity);
        progressDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        progressDialog.setCancelable(true);

        LinearLayout pRoot = new LinearLayout(activity);
        pRoot.setOrientation(LinearLayout.VERTICAL);
        pRoot.setPadding((int) (20 * density), (int) (18 * density), (int) (20 * density), (int) (18 * density));
        pRoot.setBackground(createRoundedDrawable(theme.surface, 20 * density));

        TextView tvTitle = new TextView(activity);
        tvTitle.setText(initialSnap.deleteFromCloudAfter ? "Safe Offload" : "Exporting to DCIM");
        tvTitle.setTextSize(16f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setTextColor(theme.textPrimary);
        pRoot.addView(tvTitle);

        TextView tvStatus = new TextView(activity);
        tvStatus.setText("Preparing...");
        tvStatus.setTextSize(12f);
        tvStatus.setTextColor(theme.textSecondary);
        tvStatus.setPadding(0, (int) (6 * density), 0, (int) (6 * density));
        pRoot.addView(tvStatus);

        final TextView tvActiveDetail = new TextView(activity);
        tvActiveDetail.setTextSize(11f);
        tvActiveDetail.setTextColor(theme.textSecondary);
        tvActiveDetail.setPadding(0, (int) (1 * density), 0, (int) (4 * density));
        tvActiveDetail.setVisibility(View.GONE);
        pRoot.addView(tvActiveDetail);

        ProgressBar pBar = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        pBar.setMax(1000);
        pBar.setProgress(0);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            pBar.setProgressTintList(ColorStateList.valueOf(theme.primary));
        }
        pRoot.addView(pBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (6 * density)));

        TextView tvBgHint = new TextView(activity);
        tvBgHint.setText("Runs safely in the background via Android Foreground Service. Large files resume cleanly if interrupted.");
        tvBgHint.setTextSize(11f);
        tvBgHint.setTextColor(theme.textSecondary);
        tvBgHint.setPadding(0, (int) (8 * density), 0, (int) (12 * density));
        pRoot.addView(tvBgHint);

        LinearLayout btnRow = new LinearLayout(activity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);

        TextView btnQueue = new TextView(activity);
        btnQueue.setText("View Queue");
        btnQueue.setTextSize(12f);
        btnQueue.setTypeface(null, Typeface.BOLD);
        btnQueue.setTextColor(theme.onPrimaryContainer);
        btnQueue.setPadding((int) (12 * density), (int) (6 * density), (int) (12 * density), (int) (6 * density));
        btnQueue.setBackground(createRoundedDrawable(theme.primaryContainer, 12 * density));
        btnQueue.setClickable(true);
        btnQueue.setFocusable(true);
        btnQueue.setOnClickListener(v -> {
            try { progressDialog.dismiss(); } catch (Throwable ignored) {}
            ExportQueueDialog.show(activity, density, theme);
        });
        btnRow.addView(btnQueue);

        View s1 = new View(activity);
        btnRow.addView(s1, new LinearLayout.LayoutParams((int) (8 * density), 0));

        TextView btnBackground = new TextView(activity);
        btnBackground.setText("Background");
        btnBackground.setTextSize(12f);
        btnBackground.setTypeface(null, Typeface.BOLD);
        btnBackground.setTextColor(theme.primary);
        btnBackground.setPadding((int) (10 * density), (int) (6 * density), (int) (10 * density), (int) (6 * density));
        btnBackground.setBackground(createRoundedDrawable(theme.surfaceContainer, 12 * density));
        btnBackground.setClickable(true);
        btnBackground.setFocusable(true);
        btnBackground.setOnClickListener(v -> {
            try { progressDialog.dismiss(); } catch (Throwable ignored) {}
            Toast.makeText(activity, "Export continuing in background. Check notifications.", Toast.LENGTH_SHORT).show();
        });
        btnRow.addView(btnBackground);

        View s2 = new View(activity);
        btnRow.addView(s2, new LinearLayout.LayoutParams((int) (8 * density), 0));

        TextView btnCancel = new TextView(activity);
        btnCancel.setText("Cancel");
        btnCancel.setTextSize(12f);
        btnCancel.setTypeface(null, Typeface.BOLD);
        btnCancel.setTextColor(theme.textSecondary);
        btnCancel.setPadding((int) (8 * density), (int) (6 * density), (int) (8 * density), (int) (6 * density));
        btnCancel.setClickable(true);
        btnCancel.setFocusable(true);
        btnCancel.setOnClickListener(v -> {
            btnCancel.setText("Cancelling...");
            ExportForegroundService.cancelExport(activity);
        });
        btnRow.addView(btnCancel);

        pRoot.addView(btnRow);
        progressDialog.setContentView(pRoot);

        Runnable[] updateUiRef = new Runnable[1];
        MediaExportEngine.EngineListener listener = new MediaExportEngine.EngineListener() {
            @Override
            public void onProgressUpdated(ExportSessionLedger.SessionSnapshot snap) {
                MAIN_HANDLER.post(() -> {
                    if (!progressDialog.isShowing()) return;
                    String[] lines = MediaExportEngine.formatNotificationText(snap);
                    tvTitle.setText(lines[0]);
                    tvStatus.setText(lines[1]);
                    int prog = (int) Math.min(1000L, (snap.downloadedBytes * 1000L) / Math.max(1L, snap.totalEstimatedBytes));
                    pBar.setProgress(prog);
                    if (snap.activeEntries != null && !snap.activeEntries.isEmpty()) {
                        ExportSessionLedger.EntrySnapshot ae = snap.activeEntries.get(0);
                        int pct = ae.totalBytes > 0L ? (int) Math.min(100L, (ae.bytesDownloaded * 100L) / ae.totalBytes) : 0;
                        tvActiveDetail.setText(ae.filename + " • " + MediaExportEngine.formatBytes(ae.bytesDownloaded)
                                + (ae.totalBytes > 0L ? " / " + MediaExportEngine.formatBytes(ae.totalBytes) + " (" + pct + "%)" : ""));
                        tvActiveDetail.setVisibility(View.VISIBLE);
                    } else {
                        tvActiveDetail.setVisibility(View.GONE);
                    }
                });
            }

            @Override
            public void onSessionFinished(ExportSessionLedger.SessionSnapshot snap) {
                MAIN_HANDLER.post(() -> {
                    if (progressDialog.isShowing()) {
                        try { progressDialog.dismiss(); } catch (Throwable ignored) {}
                    }
                    if (!activity.isFinishing() && !activity.isDestroyed()
                            && snap.state == ExportSessionLedger.SessionState.COMPLETED) {
                        if (snap.failedCount == 0) {
                            String msg = snap.deleteFromCloudAfter
                                    ? "Safe Offload complete: Exported " + snap.doneCount + " item(s) & freed " + snap.trashedCount + " in cloud."
                                    : "Exported " + snap.doneCount + " item(s) to Pictures/GooglePhotos_Export";
                            Toast.makeText(activity, msg, Toast.LENGTH_LONG).show();
                        } else {
                            ExportQueueDialog.show(activity, density, theme);
                        }
                    }
                });
            }
        };

        engine.addListener(listener);
        progressDialog.setOnDismissListener(d -> engine.removeListener(listener));
        progressDialog.show();

        Window pw = progressDialog.getWindow();
        if (pw != null) {
            pw.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int sw = activity.getResources().getDisplayMetrics().widthPixels;
            pw.setLayout(Math.min((int) (sw * 0.90f), (int) (420 * density)), ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        listener.onProgressUpdated(initialSnap);

        MAIN_HANDLER.postDelayed(() -> {
            try {
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                    Toast.makeText(activity, "Export continuing in background. Check notifications.", Toast.LENGTH_SHORT).show();
                }
            } catch (Throwable ignored) {}
        }, 1500L);
    }

    public static class ExportFailure {
        public final StorageScanner.MediaItem item;
        public final String filename;
        public final String reason;

        public ExportFailure(StorageScanner.MediaItem item, String filename, String reason) {
            this.item = item;
            this.filename = filename != null ? filename : (item != null && item.filename != null ? item.filename : "Unknown");
            this.reason = reason != null ? reason : "Unknown error";
        }
    }

    private static void showExportResultsDialog(Activity activity, int successCount, int unchangedCount, List<ExportFailure> failures, float density, Theme theme) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || failures == null
                || (failures.isEmpty() && unchangedCount <= 0)) return;

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(createRoundedDrawable(theme.surface, 20 * density));
        int p = (int) (18 * density);
        root.setPadding(p, p, p, (int) (16 * density));

        // 1. Header (Title + Subtitle)
        TextView tvTitle = new TextView(activity);
        tvTitle.setText("Export Results");
        tvTitle.setTextSize(17f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setTextColor(theme.textPrimary);
        root.addView(tvTitle);

        TextView tvSummary = new TextView(activity);
        tvSummary.setText("✅ " + successCount + " exported  •  ❌ " + failures.size() + " failed"
                + (unchangedCount > 0 ? "\n" + unchangedCount + " file(s) exported unchanged. Backing them up will re-link to the quota-using original." : ""));
        tvSummary.setTextSize(12.5f);
        tvSummary.setTextColor(theme.textSecondary);
        tvSummary.setPadding(0, (int) (4 * density), 0, (int) (12 * density));
        root.addView(tvSummary);

        // 2. Scrollable list of failed items
        ScrollView sv = new ScrollView(activity);
        sv.setVerticalScrollBarEnabled(true);
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);

        for (int i = 0; i < failures.size(); i++) {
            ExportFailure f = failures.get(i);
            LinearLayout itemRow = new LinearLayout(activity);
            itemRow.setOrientation(LinearLayout.VERTICAL);
            itemRow.setBackground(createRoundedDrawable(theme.surfaceContainer, 10 * density));
            itemRow.setPadding((int) (12 * density), (int) (9 * density), (int) (12 * density), (int) (9 * density));
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.bottomMargin = (int) (8 * density);
            itemRow.setLayoutParams(rowLp);

            TextView tvName = new TextView(activity);
            tvName.setText((i + 1) + ". " + f.filename);
            tvName.setTextSize(13f);
            tvName.setTypeface(null, Typeface.BOLD);
            tvName.setTextColor(theme.textPrimary);
            tvName.setSingleLine(true);
            tvName.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            itemRow.addView(tvName);

            TextView tvReason = new TextView(activity);
            tvReason.setText("Error: " + f.reason);
            tvReason.setTextSize(11.5f);
            tvReason.setTextColor(0xFFE57373); // Light red for error description
            tvReason.setPadding(0, (int) (3 * density), 0, 0);
            itemRow.addView(tvReason);

            list.addView(itemRow);
        }

        sv.addView(list);
        LinearLayout.LayoutParams svLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        svLp.bottomMargin = (int) (14 * density);
        root.addView(sv, svLp);

        // 3. Actions Footer (Retry, Copy Log, Close)
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);

        // Copy log button
        TextView btnCopy = new TextView(activity);
        btnCopy.setText("Copy Log");
        btnCopy.setTextSize(12f);
        btnCopy.setTypeface(null, Typeface.BOLD);
        btnCopy.setTextColor(theme.primary);
        btnCopy.setBackground(createRoundedDrawable(theme.surfaceContainer, 16 * density));
        btnCopy.setPadding((int) (12 * density), (int) (8 * density), (int) (12 * density), (int) (8 * density));
        btnCopy.setClickable(true);
        btnCopy.setFocusable(true);
        btnCopy.setOnClickListener(v -> {
            StringBuilder sb = new StringBuilder();
            sb.append("=== Morphe Toolkit DCIM Export Failure Report ===\n");
            sb.append("Total Exported: ").append(successCount).append("\n");
            sb.append("Total Failed: ").append(failures.size()).append("\n\n");
            for (ExportFailure ef : failures) {
                sb.append("• ").append(ef.filename).append("\n");
                sb.append("  Reason: ").append(ef.reason).append("\n");
                if (ef.item != null && ef.item.remoteUrl != null) {
                    sb.append("  URL: ").append(ef.item.remoteUrl).append("\n");
                }
            }
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Toolkit Export Errors", DiagnosticRedactor.sanitize(sb.toString())));
                Toast.makeText(activity, "Error report copied to clipboard", Toast.LENGTH_SHORT).show();
            }
        });
        footer.addView(btnCopy);

        // Spacer
        View spacer = new View(activity);
        footer.addView(spacer, new LinearLayout.LayoutParams(0, 0, 1f));

        // Close button
        TextView btnClose = new TextView(activity);
        btnClose.setText("Close");
        btnClose.setTextSize(12f);
        btnClose.setTextColor(theme.textSecondary);
        btnClose.setPadding((int) (10 * density), (int) (8 * density), (int) (10 * density), (int) (8 * density));
        btnClose.setClickable(true);
        btnClose.setFocusable(true);
        btnClose.setOnClickListener(v -> dialog.dismiss());
        footer.addView(btnClose);

        // Retry button
        TextView btnRetry = new TextView(activity);
        btnRetry.setText("Retry Failed (" + failures.size() + ")");
        btnRetry.setVisibility(failures.isEmpty() ? View.GONE : View.VISIBLE);
        btnRetry.setTextSize(12f);
        btnRetry.setTypeface(null, Typeface.BOLD);
        btnRetry.setTextColor(theme.onPrimary);
        btnRetry.setBackground(createRoundedDrawable(theme.primary, 16 * density));
        btnRetry.setPadding((int) (14 * density), (int) (8 * density), (int) (14 * density), (int) (8 * density));
        LinearLayout.LayoutParams retryLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        retryLp.leftMargin = (int) (8 * density);
        btnRetry.setLayoutParams(retryLp);
        btnRetry.setClickable(true);
        btnRetry.setFocusable(true);
        btnRetry.setOnClickListener(v -> {
            dialog.dismiss();
            List<StorageScanner.MediaItem> retryItems = new ArrayList<>();
            for (ExportFailure ef : failures) {
                if (ef.item != null) retryItems.add(ef.item);
            }
            if (!retryItems.isEmpty()) {
                exportItemsToDcim(activity, retryItems, density, theme);
            }
        });
        footer.addView(btnRetry);

        root.addView(footer);

        dialog.setContentView(root);
        dialog.show();

        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int sw = activity.getResources().getDisplayMetrics().widthPixels;
            int sh = activity.getResources().getDisplayMetrics().heightPixels;
            w.setLayout(Math.min((int) (sw * 0.92f), (int) (480 * density)), Math.min((int) (sh * 0.75f), (int) (520 * density)));
        }
    }

    private static void showSafeOffloadConfirmDialog(Activity activity, List<StorageScanner.MediaItem> items, float density, Theme theme) {
        if (activity == null || items == null || items.isEmpty()) return;
        long totalBytes = 0;
        int quotaCount = 0;
        for (StorageScanner.MediaItem it : items) {
            totalBytes += Math.max(0, it.sizeBytes);
            if (it.quotaBytes > 0) quotaCount++;
        }
        String sizeStr = StorageScanner.formatBytes(totalBytes);
        String msg = "Safe Offload guarantees zero data loss:\n\n"
                + "1. Original photos/videos will be exported to Pictures/GooglePhotos_Export.\n"
                + "2. Download integrity is verified byte-by-byte.\n"
                + "3. Dedup links are broken so future backups won't consume storage.\n"
                + "4. Only successfully verified items are moved to Google Cloud Trash to free your storage quota.\n\n"
                + "Items: " + items.size() + " (" + sizeStr + ")\n"
                + (quotaCount > 0 ? "Quota-consuming items: " + quotaCount + "\n\n" : "\n")
                + "Would you like to start Safe Offload?";

        PhenotypeFlagManager.createM3MessageDialog(
                activity,
                "Safe Offload to Device",
                msg,
                "Start Safe Offload",
                () -> exportItemsToDcim(activity, items, density, theme, true),
                false
        ).show();
    }

    private static TextView createFolderDialogBtn(Activity activity, String text, int fg, int bg, float density) {
        TextView btn = new TextView(activity);
        btn.setText(text);
        btn.setTextSize(13f);
        btn.setTypeface(null, Typeface.BOLD);
        btn.setTextColor(fg);
        btn.setPadding((int) (14 * density), (int) (8 * density), (int) (14 * density), (int) (8 * density));
        btn.setBackground(createActionPillDrawable(bg, 14 * density));
        btn.setClickable(true);
        btn.setFocusable(true);
        return btn;
    }

    private static String randomStampValue() {
        long rnd = new java.security.SecureRandom().nextLong() & 0xFFFFFFFFL;
        return "morphe-" + Long.toHexString(rnd);
    }

    private static File defaultExportDirectory() {
        return new File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                "GooglePhotos_Export");
    }

    private static void showStampFolderDialog(Activity activity, float density, Theme theme) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Dialog d = new Dialog(activity);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(createRoundedDrawable(theme.surface, 20 * density));
        int p = (int) (20 * density);
        box.setPadding(p, p, p, (int) (14 * density));

        TextView tvTitle = new TextView(activity);
        tvTitle.setText("Stamp Folder");
        tvTitle.setTextSize(16f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setTextColor(theme.textPrimary);
        box.addView(tvTitle);

        TextView tvDesc = new TextView(activity);
        tvDesc.setText("Inserts a lossless metadata marker into supported JPEG, PNG, GIF, WebP, and ISO-BMFF (MP4/MOV/HEIC) files in place so Photos assigns new dedup keys without re-encoding.");
        tvDesc.setTextSize(12.5f);
        tvDesc.setTextColor(theme.textSecondary);
        tvDesc.setPadding(0, (int) (6 * density), 0, (int) (12 * density));
        box.addView(tvDesc);

        EditText etFolder = new EditText(activity);
        etFolder.setText(defaultExportDirectory().getAbsolutePath());
        etFolder.setHint("Folder path");
        etFolder.setTextColor(theme.textPrimary);
        etFolder.setHintTextColor(theme.textTertiary);
        etFolder.setTextSize(13f);
        etFolder.setSingleLine(true);
        etFolder.setPadding((int) (10 * density), (int) (8 * density), (int) (10 * density), (int) (8 * density));
        etFolder.setBackground(MorpheUiPrimitives.outlinedDrawable(theme.searchInputBg, theme.cardBorder, (int) Math.max(1, density), 10 * density));
        box.addView(etFolder);

        LinearLayout tagRow = new LinearLayout(activity);
        tagRow.setOrientation(LinearLayout.HORIZONTAL);
        tagRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams trLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trLp.topMargin = (int) (10 * density);
        tagRow.setLayoutParams(trLp);

        EditText etTag = new EditText(activity);
        etTag.setText(randomStampValue());
        etTag.setHint("Comment / stamp value");
        etTag.setTextColor(theme.textPrimary);
        etTag.setHintTextColor(theme.textTertiary);
        etTag.setTextSize(13f);
        etTag.setSingleLine(true);
        etTag.setPadding((int) (10 * density), (int) (8 * density), (int) (10 * density), (int) (8 * density));
        etTag.setBackground(MorpheUiPrimitives.outlinedDrawable(theme.searchInputBg, theme.cardBorder, (int) Math.max(1, density), 10 * density));
        etTag.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        tagRow.addView(etTag);

        TextView btnRand = createFolderDialogBtn(activity, "Randomize", theme.textPrimary, theme.card, density);
        LinearLayout.LayoutParams brLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        brLp.leftMargin = (int) (8 * density);
        btnRand.setLayoutParams(brLp);
        btnRand.setOnClickListener(v -> etTag.setText(randomStampValue()));
        tagRow.addView(btnRand);
        box.addView(tagRow);

        LinearLayout btnRow = new LinearLayout(activity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.END);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = (int) (14 * density);
        btnRow.setLayoutParams(rowLp);

        TextView btnCancel = createFolderDialogBtn(activity, "Cancel", theme.primary, theme.surfaceContainer, density);
        btnCancel.setOnClickListener(v -> d.dismiss());

        TextView btnApply = createFolderDialogBtn(activity, "Stamp Files", theme.onPrimary, theme.primary, density);
        LinearLayout.LayoutParams applyLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        applyLp.leftMargin = (int) (8 * density);
        btnApply.setLayoutParams(applyLp);
        btnApply.setOnClickListener(v -> {
            String path = etFolder.getText().toString().trim();
            String tag = etTag.getText().toString().trim();
            if (path.isEmpty() || tag.isEmpty()) {
                Toast.makeText(activity, "Enter a folder path and stamp value", Toast.LENGTH_SHORT).show();
                return;
            }
            d.dismiss();
            Runnable runStamp = () -> {
                Toast.makeText(activity, "Stamping folder...", Toast.LENGTH_SHORT).show();
                THREAD_POOL.execute(() -> {
                    File dir = new File(path);
                    if (!dir.isDirectory()) {
                        MAIN_HANDLER.post(() -> Toast.makeText(activity, "Folder not found: " + path, Toast.LENGTH_LONG).show());
                        return;
                    }
                    File[] files = dir.listFiles();
                    int stamped = 0;
                    List<String> scanned = new ArrayList<>();
                    if (files != null) {
                        for (File f : files) {
                            if (f.isFile()) {
                                try {
                                    if (DedupBreaker.tag(f, tag)) {
                                        stamped++;
                                        scanned.add(f.getAbsolutePath());
                                    }
                                } catch (Throwable ignored) {}
                            }
                        }
                    }
                    if (!scanned.isEmpty()) {
                        try {
                            android.media.MediaScannerConnection.scanFile(
                                    activity.getApplicationContext(), scanned.toArray(new String[0]), null, null);
                        } catch (Throwable ignored) {}
                    }
                    final int totalStamped = stamped;
                    MAIN_HANDLER.post(() -> Toast.makeText(
                            activity,
                            "Stamped " + totalStamped + " file(s) in " + dir.getName(),
                            Toast.LENGTH_LONG).show());
                });
            };
            if (Build.VERSION.SDK_INT >= 30 && !Environment.isExternalStorageManager()) {
                app.morphe.extension.shared.requests.AllFilesPermission.request(activity, runStamp);
            } else {
                runStamp.run();
            }
        });
        btnRow.addView(btnCancel);
        btnRow.addView(btnApply);
        box.addView(btnRow);

        d.setContentView(box);
        d.show();
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int sw = activity.getResources().getDisplayMetrics().widthPixels;
            w.setLayout(Math.min((int) (sw * 0.90f), (int) (460 * density)), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private static void showOffloadFolderDialog(Activity activity, float density, Theme theme) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (currentAccount == null) {
            Toast.makeText(activity, "No active Google Photos account", Toast.LENGTH_SHORT).show();
            return;
        }
        Dialog d = new Dialog(activity);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(createRoundedDrawable(theme.surface, 20 * density));
        int p = (int) (20 * density);
        box.setPadding(p, p, p, (int) (14 * density));

        TextView tvTitle = new TextView(activity);
        tvTitle.setText("Offload Existing Folder");
        tvTitle.setTextSize(16f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setTextColor(theme.textPrimary);
        box.addView(tvTitle);

        TextView tvDesc = new TextView(activity);
        tvDesc.setText("Matches already-exported files in a folder against quota-consuming cloud originals, stamps them in place, schedules manual re-upload, and trashes originals once verified.");
        tvDesc.setTextSize(12.5f);
        tvDesc.setTextColor(theme.textSecondary);
        tvDesc.setPadding(0, (int) (6 * density), 0, (int) (12 * density));
        box.addView(tvDesc);

        EditText etFolder = new EditText(activity);
        etFolder.setText(defaultExportDirectory().getAbsolutePath());
        etFolder.setHint("Folder path");
        etFolder.setTextColor(theme.textPrimary);
        etFolder.setHintTextColor(theme.textTertiary);
        etFolder.setTextSize(13f);
        etFolder.setSingleLine(true);
        etFolder.setPadding((int) (10 * density), (int) (8 * density), (int) (10 * density), (int) (8 * density));
        etFolder.setBackground(MorpheUiPrimitives.outlinedDrawable(theme.searchInputBg, theme.cardBorder, (int) Math.max(1, density), 10 * density));
        box.addView(etFolder);

        LinearLayout btnRow = new LinearLayout(activity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.END);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = (int) (14 * density);
        btnRow.setLayoutParams(rowLp);

        TextView btnCancel = createFolderDialogBtn(activity, "Cancel", theme.primary, theme.surfaceContainer, density);
        btnCancel.setOnClickListener(v -> d.dismiss());

        TextView btnScan = createFolderDialogBtn(activity, "Match & Offload", theme.onPrimary, theme.primary, density);
        LinearLayout.LayoutParams scanLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scanLp.leftMargin = (int) (8 * density);
        btnScan.setLayoutParams(scanLp);
        btnScan.setOnClickListener(v -> {
            String path = etFolder.getText().toString().trim();
            if (path.isEmpty()) return;
            d.dismiss();
            final StorageScanner.AccountInfo acc = currentAccount;
            Runnable runOffload = () -> {
                Toast.makeText(activity, "Scanning folder for quota matches...", Toast.LENGTH_SHORT).show();
                THREAD_POOL.execute(() -> {
                    File dir = new File(path);
                    if (!dir.isDirectory()) {
                        MAIN_HANDLER.post(() -> Toast.makeText(activity, "Folder not found: " + path, Toast.LENGTH_LONG).show());
                        return;
                    }
                    Map<StorageScanner.MediaItem, String> matched =
                            StorageScanner.prepareOffloadFolderCandidates(activity, acc, dir, randomStampValue());
                    MAIN_HANDLER.post(() -> {
                        if (matched.isEmpty()) {
                            Toast.makeText(activity, "No matching quota-consuming cloud items found in " + dir.getName(), Toast.LENGTH_LONG).show();
                            return;
                        }
                        PhenotypeFlagManager.createM3MessageDialog(
                                activity,
                                "Start Offload Folder?",
                                "Matched & stamped " + matched.size() + " file(s) against quota-consuming cloud originals.\n\n"
                                        + "Morphe will schedule their re-upload and trash each original only after its quota-free copy is verified in Google Photos.",
                                "Start Offload (" + matched.size() + ")",
                                () -> {
                                    MediaExportEngine.getInstance(activity).prepareOffloadFolderSession(acc, matched);
                                    ExportForegroundService.startExport(activity);
                                    ExportQueueDialog.show(activity, density, theme);
                                },
                                false
                        ).show();
                    });
                });
            };
            if (Build.VERSION.SDK_INT >= 30 && !Environment.isExternalStorageManager()) {
                app.morphe.extension.shared.requests.AllFilesPermission.request(activity, runOffload);
            } else {
                runOffload.run();
            }
        });
        btnRow.addView(btnCancel);
        btnRow.addView(btnScan);
        box.addView(btnRow);

        d.setContentView(box);
        d.show();
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int sw = activity.getResources().getDisplayMetrics().widthPixels;
            w.setLayout(Math.min((int) (sw * 0.90f), (int) (460 * density)), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private static long getFreeDeviceBytes() {
        return StorageScanner.getAvailableDeviceBytes();
    }

    private static ToolkitBatchPlanner.BatchSelection selectSmartBatchKeys(
            Activity activity,
            List<StorageScanner.MediaItem> items,
            long budgetBytes,
            boolean skipAlreadyExported,
            Set<String> selectedOut) {
        selectedOut.clear();
        if (items == null || items.isEmpty() || budgetBytes <= 0L) {
            return new ToolkitBatchPlanner.BatchSelection(Collections.emptyList(), 0L, 0, 0);
        }
        Set<String> publishedKeys = skipAlreadyExported
                ? MediaExportEngine.getInstance(activity).getLedger().getPublishedItemKeys()
                : Collections.emptySet();
        long[] sizes = new long[items.size()];
        boolean[] skipped = new boolean[items.size()];
        for (int i = 0; i < items.size(); i++) {
            StorageScanner.MediaItem it = items.get(i);
            sizes[i] = it.sizeBytes > 0L ? it.sizeBytes : Math.max(0L, it.quotaBytes);
            String key = getItemKey(it);
            skipped[i] = skipAlreadyExported && publishedKeys.contains(key);
        }
        ToolkitBatchPlanner.BatchSelection sel = ToolkitBatchPlanner.selectBatchIndices(
                sizes, skipped, budgetBytes, 0);
        for (Integer idx : sel.selectedIndices) {
            if (idx != null && idx >= 0 && idx < items.size()) {
                selectedOut.add(getItemKey(items.get(idx)));
            }
        }
        return sel;
    }

    private static void showSmartBatchPickerDialog(Activity activity,
                                                   float density,
                                                   Theme theme,
                                                   List<StorageScanner.MediaItem> items,
                                                   Set<String> selectedMediaKeys,
                                                   Runnable onApplied) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (items == null || items.isEmpty()) {
            Toast.makeText(activity, "No scanned items to slice into a batch.", Toast.LENGTH_SHORT).show();
            return;
        }
        long freeBytes = getFreeDeviceBytes();
        long autoBudget = ToolkitBatchPlanner.computeSafeBatchBudgetBytes(
                freeBytes, ToolkitBatchPlanner.DEFAULT_RESERVE_BYTES, 0L);

        String[] labels = new String[]{
                "Auto-Fit Free Space (<= " + StorageScanner.formatBytes(autoBudget) + ")",
                "Up to 5 GB Batch",
                "Up to 10 GB Batch",
                "Up to 20 GB Batch",
                "Up to 30 GB Batch"
        };
        String[] sublabels = new String[]{
                "Automatically packs items leaving 5 GB device reserve",
                "Quick 5 GB download batch",
                "Medium 10 GB download batch",
                "Large 20 GB download batch",
                "Extra-large 30 GB download batch"
        };
        long[] caps = new long[]{
                0L,
                5L * 1024L * 1024L * 1024L,
                10L * 1024L * 1024L * 1024L,
                20L * 1024L * 1024L * 1024L,
                30L * 1024L * 1024L * 1024L
        };

        LinearLayout pickerLayout = new LinearLayout(activity);
        pickerLayout.setOrientation(LinearLayout.VERTICAL);
        pickerLayout.setPadding((int) (20 * density), (int) (4 * density), (int) (20 * density), (int) (16 * density));

        TextView tvFreeInfo = new TextView(activity);
        tvFreeInfo.setText("Free device storage: " + StorageScanner.formatBytes(freeBytes) + " • Reserves 5 GB safely");
        tvFreeInfo.setTextSize(13f);
        tvFreeInfo.setTextColor(theme.textSecondary);
        tvFreeInfo.setPadding(0, 0, 0, (int) (12 * density));
        pickerLayout.addView(tvFreeInfo);

        final Dialog pickerDialog = PhenotypeFlagManager.createM3Dialog(activity, "Smart Batch Slicer", pickerLayout);
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            LinearLayout opt = new LinearLayout(activity);
            opt.setOrientation(LinearLayout.VERTICAL);
            opt.setMinimumHeight((int) (54 * density));
            opt.setPadding((int) (14 * density), (int) (10 * density), (int) (14 * density), (int) (10 * density));
            opt.setClickable(true);
            opt.setFocusable(true);
            boolean primaryOpt = (i == 0);
            opt.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                    primaryOpt ? theme.cardActive : theme.surfaceContainer,
                    0x225AE3CF,
                    primaryOpt ? theme.cardBorderActive : theme.cardBorder,
                    primaryOpt ? (int) (2 * density) : (int) Math.max(1, density),
                    14 * density));
            LinearLayout.LayoutParams oLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            oLp.bottomMargin = (int) (8 * density);
            opt.setLayoutParams(oLp);

            TextView tvL = new TextView(activity);
            tvL.setText(labels[i]);
            tvL.setTextSize(14.5f);
            tvL.setTypeface(null, Typeface.BOLD);
            tvL.setTextColor(primaryOpt ? theme.onPrimaryContainer : theme.textPrimary);
            opt.addView(tvL);

            TextView tvS = new TextView(activity);
            tvS.setText(sublabels[i]);
            tvS.setTextSize(12f);
            tvS.setTextColor(primaryOpt ? theme.onPrimaryContainer : theme.textSecondary);
            opt.addView(tvS);

            opt.setOnClickListener(v -> {
                pickerDialog.dismiss();
                long budget = ToolkitBatchPlanner.computeSafeBatchBudgetBytes(
                        freeBytes, ToolkitBatchPlanner.DEFAULT_RESERVE_BYTES, caps[idx]);
                ToolkitBatchPlanner.BatchSelection sel = selectSmartBatchKeys(
                        activity, items, budget, true, selectedMediaKeys);
                if (onApplied != null) onApplied.run();
                if (sel.selectedIndices.isEmpty()) {
                    Toast.makeText(activity,
                            "No items fit within " + StorageScanner.formatBytes(budget)
                                    + (sel.skippedTooLarge > 0 ? " (" + sel.skippedTooLarge + " too large)" : ""),
                            Toast.LENGTH_LONG).show();
                    return;
                }
                List<StorageScanner.MediaItem> batchItems = new ArrayList<>(sel.selectedIndices.size());
                for (Integer idxVal : sel.selectedIndices) {
                    if (idxVal != null && idxVal >= 0 && idxVal < items.size()) {
                        batchItems.add(items.get(idxVal));
                    }
                }
                String summary = "Selected " + batchItems.size() + " item(s) totaling "
                        + StorageScanner.formatBytes(sel.totalBytes) + "."
                        + (sel.skippedAlreadyDone > 0 ? "\n(" + sel.skippedAlreadyDone + " already exported skipped)" : "");

                LinearLayout readyLayout = new LinearLayout(activity);
                readyLayout.setOrientation(LinearLayout.VERTICAL);
                readyLayout.setPadding((int) (20 * density), (int) (4 * density), (int) (20 * density), (int) (16 * density));

                TextView tvSummary = new TextView(activity);
                tvSummary.setText(summary + "\n\nChoose how to run this batch:");
                tvSummary.setTextSize(13.5f);
                tvSummary.setTextColor(theme.textSecondary);
                tvSummary.setLineSpacing(2 * density, 1.2f);
                tvSummary.setPadding(0, 0, 0, (int) (14 * density));
                readyLayout.addView(tvSummary);

                final Dialog readyDialog = PhenotypeFlagManager.createM3Dialog(
                        activity, "Batch Ready (" + StorageScanner.formatBytes(sel.totalBytes) + ")", readyLayout);

                TextView btnOffload = new TextView(activity);
                btnOffload.setText("Start Safe Offload (Recommended)");
                btnOffload.setTextSize(14f);
                btnOffload.setTypeface(null, Typeface.BOLD);
                btnOffload.setTextColor(theme.onPrimary);
                btnOffload.setGravity(Gravity.CENTER);
                btnOffload.setMinimumHeight((int) (46 * density));
                btnOffload.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                        theme.primary, 0x22FFFFFF, theme.primary, 0, 14 * density));
                LinearLayout.LayoutParams boLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                boLp.bottomMargin = (int) (8 * density);
                btnOffload.setLayoutParams(boLp);
                btnOffload.setClickable(true);
                btnOffload.setOnClickListener(v2 -> {
                    readyDialog.dismiss();
                    showSafeOffloadConfirmDialog(activity, batchItems, density, theme);
                });
                readyLayout.addView(btnOffload);

                TextView btnDcim = new TextView(activity);
                btnDcim.setText("Export to DCIM Only");
                btnDcim.setTextSize(14f);
                btnDcim.setTypeface(null, Typeface.BOLD);
                btnDcim.setTextColor(theme.textPrimary);
                btnDcim.setGravity(Gravity.CENTER);
                btnDcim.setMinimumHeight((int) (46 * density));
                btnDcim.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                        theme.surfaceContainer, 0x225AE3CF, theme.cardBorder, (int) Math.max(1, density), 14 * density));
                LinearLayout.LayoutParams bdLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                bdLp.bottomMargin = (int) (8 * density);
                btnDcim.setLayoutParams(bdLp);
                btnDcim.setClickable(true);
                btnDcim.setOnClickListener(v2 -> {
                    readyDialog.dismiss();
                    exportItemsToDcim(activity, batchItems, density, theme);
                });
                readyLayout.addView(btnDcim);

                TextView btnSelOnly = new TextView(activity);
                btnSelOnly.setText("Keep Selection Highlighted");
                btnSelOnly.setTextSize(13.5f);
                btnSelOnly.setTypeface(null, Typeface.BOLD);
                btnSelOnly.setTextColor(theme.textSecondary);
                btnSelOnly.setGravity(Gravity.CENTER);
                btnSelOnly.setMinimumHeight((int) (42 * density));
                btnSelOnly.setClickable(true);
                btnSelOnly.setOnClickListener(v2 -> readyDialog.dismiss());
                readyLayout.addView(btnSelOnly);

                readyDialog.show();
            });
            pickerLayout.addView(opt);
        }
        pickerDialog.show();
    }

    private static void showSafeLocalCleanDialog(Activity activity, float density, Theme theme, Runnable[] refreshRunner) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        StorageScanner.AccountInfo account = currentAccount != null ? currentAccount : StorageScanner.getActiveAccount(activity);
        if (account == null) {
            Toast.makeText(activity, "No active Google Photos account found.", Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(activity, "Verifying Pictures/GooglePhotos_Export backups...", Toast.LENGTH_SHORT).show();
        THREAD_POOL.execute(() -> {
            StorageScanner.LocalCleanScanResult res = StorageScanner.scanExportFolderForSafeClean(activity, account, false);
            MAIN_HANDLER.post(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (res.errorMessage != null && !res.errorMessage.isEmpty()) {
                    Toast.makeText(activity, "Safe Local Clean error: " + res.errorMessage, Toast.LENGTH_LONG).show();
                    return;
                }
                if (res.safeFiles.isEmpty() && res.blockedFiles.isEmpty()) {
                    Toast.makeText(activity, "Pictures/GooglePhotos_Export is already clean.", Toast.LENGTH_SHORT).show();
                    return;
                }
                int notBackedUp = 0;
                int stillQuota = 0;
                int inTrash = 0;
                int pendingUp = 0;
                for (StorageScanner.LocalExportFile f : res.blockedFiles) {
                    if (f.verdict == ToolkitBatchPlanner.LocalCleanVerdict.BLOCKED_STILL_QUOTA_CONSUMING) stillQuota++;
                    else if (f.verdict == ToolkitBatchPlanner.LocalCleanVerdict.BLOCKED_TRASH_EXISTS) inTrash++;
                    else if (f.verdict == ToolkitBatchPlanner.LocalCleanVerdict.BLOCKED_UPLOAD_IN_PROGRESS) pendingUp++;
                    else notBackedUp++;
                }

                StringBuilder msg = new StringBuilder();
                msg.append("Scans Pictures/GooglePhotos_Export against cloud backup state:\n\n");
                msg.append("• Safe to clean (Verified 0-quota cloud copy): ")
                        .append(res.safeFiles.size()).append(" file(s) (")
                        .append(StorageScanner.formatBytes(res.safeBytes)).append(")\n");
                msg.append("• Kept safe (Blocked): ").append(res.blockedFiles.size()).append(" file(s)");
                if (!res.blockedFiles.isEmpty()) {
                    msg.append(" (");
                    List<String> parts = new ArrayList<>();
                    if (notBackedUp > 0) parts.add(notBackedUp + " un-uploaded");
                    if (pendingUp > 0) parts.add(pendingUp + " uploading");
                    if (stillQuota > 0) parts.add(stillQuota + " still quota");
                    if (inTrash > 0) parts.add(inTrash + " copied original in trash");
                    msg.append(TextUtils.join(", ", parts)).append(")");
                }
                msg.append("\n");
                if (res.cloudTrashCount > 0) {
                    msg.append("\nReminder: ").append(res.cloudTrashCount)
                            .append(" item(s) remain in Google Cloud Trash — empty Cloud Trash to reclaim cloud storage.\n");
                }

                if (!res.safeFiles.isEmpty()) {
                    PhenotypeFlagManager.createM3MessageDialog(
                            activity,
                            "Safe Local Clean",
                            msg.toString(),
                            "Delete " + res.safeFiles.size() + " Safe (" + StorageScanner.formatBytes(res.safeBytes) + ")",
                            () -> THREAD_POOL.execute(() -> {
                                StorageScanner.ActionResult delRes = StorageScanner.deleteLocalExportFiles(activity, res.safeFiles);
                                MAIN_HANDLER.post(() -> {
                                    Toast.makeText(activity, delRes.message, Toast.LENGTH_LONG).show();
                                    if (refreshRunner != null && refreshRunner.length > 0 && refreshRunner[0] != null) {
                                        refreshRunner[0].run();
                                    }
                                });
                            }),
                            true
                    ).show();
                } else {
                    PhenotypeFlagManager.createM3MessageDialog(
                            activity,
                            "Safe Local Clean",
                            msg.toString(),
                            "OK",
                            () -> {},
                            false
                    ).show();
                }
            });
        });
    }

    private static File getLatestFailureFile() {
        try {
            File exportDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "GooglePhotos_Export");
            if (!exportDir.exists()) return null;
            File[] files = exportDir.listFiles((dir, name) -> name.startsWith("export_failures_") && name.endsWith(".json"));
            if (files == null || files.length == 0) return null;
            File latest = files[0];
            for (File f : files) {
                if (f.lastModified() > latest.lastModified()) latest = f;
            }
            return latest;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static List<StorageScanner.MediaItem> loadFailedItemsFromJson(File jsonFile) {
        List<StorageScanner.MediaItem> result = new ArrayList<>();
        if (jsonFile == null || !jsonFile.exists()) return result;
        try (FileInputStream fis = new FileInputStream(jsonFile)) {
            byte[] data = new byte[(int) jsonFile.length()];
            int read = 0;
            while (read < data.length) {
                int r = fis.read(data, read, data.length - read);
                if (r < 0) break;
                read += r;
            }
            String content = new String(data, StandardCharsets.UTF_8);
            org.json.JSONArray arr = new org.json.JSONArray(content);
            for (int i = 0; i < arr.length(); i++) {
                org.json.JSONObject obj = arr.getJSONObject(i);
                StorageScanner.MediaItem item = new StorageScanner.MediaItem(
                        obj.optString("dedupKey", ""),
                        obj.optString("mediaKey", ""),
                        obj.optString("filename", "Unknown"),
                        obj.optLong("sizeBytes", 0),
                        0, // quotaBytes
                        obj.optLong("captureTimestamp", 0),
                        obj.optString("remoteUrl", ""),
                        0, // trashTimestamp
                        0, 0, // width, height
                        obj.optLong("duration", 0),
                        false, false, false,
                        obj.optString("mimeType", null),
                        0.0, 0.0, ""
                );
                result.add(item);
            }
        } catch (Throwable t) {
            Logger.printException(() -> "Error parsing failure JSON: " + jsonFile.getName(), t);
        }
        return result;
    }

    private static void exportItemsToDcim(Activity activity, List<StorageScanner.MediaItem> items, float density, Theme theme) {
        exportItemsToDcim(activity, items, density, theme, false);
    }

    private static void exportItemsToDcim(Activity activity, List<StorageScanner.MediaItem> items, float density, Theme theme, boolean deleteFromCloudAfter) {
        if (items == null || items.isEmpty() || activity == null || activity.isFinishing()) return;

        MediaExportEngine engine = MediaExportEngine.getInstance(activity);
        if (engine.hasResumableOrActiveSession()) {
            ExportSessionLedger.SessionSnapshot snap = engine.getSnapshot();
            int remaining = snap.pendingCount + snap.activeCount;
            showM3DualActionDialog(
                    activity, density, theme,
                    snap.state == ExportSessionLedger.SessionState.RUNNING ? "Export Already Running" : "Unfinished Export Found",
                    "There is an existing export with " + remaining + " item(s) remaining ("
                            + MediaExportEngine.formatBytes(snap.downloadedBytes) + " / "
                            + MediaExportEngine.formatBytes(snap.totalEstimatedBytes) + ").",
                    snap.state == ExportSessionLedger.SessionState.PAUSED ? "Resume & Queue" : "View Queue",
                    () -> {
                        if (snap.state == ExportSessionLedger.SessionState.PAUSED) {
                            ExportForegroundService.resumeExport(activity);
                        }
                        ExportQueueDialog.show(activity, density, theme);
                    },
                    "Replace with New (" + items.size() + ")",
                    () -> preflightNetworkAndStorage(activity, items, density, theme, deleteFromCloudAfter)
            );
            return;
        }
        preflightNetworkAndStorage(activity, items, density, theme, deleteFromCloudAfter);
    }

    private static void preflightNetworkAndStorage(Activity activity, List<StorageScanner.MediaItem> items,
                                                   float density, Theme theme, boolean deleteFromCloudAfter) {
        boolean hasRemote = false;
        long totalEstimatedBytes = 0L;
        for (StorageScanner.MediaItem it : items) {
            totalEstimatedBytes += Math.max(0L, it.sizeBytes);
            if (!hasRemote && it.remoteUrl != null && it.remoteUrl.startsWith("https://")) {
                hasRemote = true;
            }
        }
        final long estBytes = totalEstimatedBytes;

        if (hasRemote && !MediaExportEngine.isNetworkConnected(activity)) {
            PhenotypeFlagManager.createM3MessageDialog(
                    activity,
                    "No Internet Connection",
                    "No active internet connection detected. You can queue this export now and it will wait for Wi-Fi/internet, or cancel.",
                    "Queue Anyway",
                    () -> preflightStorageAndBattery(activity, items, density, theme, deleteFromCloudAfter, estBytes),
                    false
            ).show();
            return;
        }

        if (hasRemote && estBytes >= 500L * 1024L * 1024L && MediaExportEngine.isMeteredConnection(activity)) {
            PhenotypeFlagManager.createM3MessageDialog(
                    activity,
                    "Large Export on Metered Network",
                    "Estimated size is " + StorageScanner.formatBytes(estBytes) + " on a metered connection (mobile data). Proceed?",
                    "Proceed",
                    () -> preflightStorageAndBattery(activity, items, density, theme, deleteFromCloudAfter, estBytes),
                    false
            ).show();
            return;
        }

        preflightStorageAndBattery(activity, items, density, theme, deleteFromCloudAfter, estBytes);
    }

    private static void preflightStorageAndBattery(Activity activity, List<StorageScanner.MediaItem> items,
                                                   float density, Theme theme, boolean deleteFromCloudAfter, long totalEstimatedBytes) {
        if (totalEstimatedBytes > 0L) {
            try {
                StatFs stat = new StatFs(Environment.getExternalStorageDirectory().getPath());
                long available = stat.getAvailableBytes();
                long required = (long) (totalEstimatedBytes * 1.05);
                if (available < required + (500L * 1024L * 1024L)) {
                    String reqStr = StorageScanner.formatBytes(required);
                    String availStr = StorageScanner.formatBytes(available);
                    PhenotypeFlagManager.createM3MessageDialog(
                            activity,
                            "Low Device Storage Warning",
                            "Exporting requires approx " + reqStr + ", but only " + availStr + " is free on device. Continuing may fail due to insufficient storage space.\n\nDo you want to proceed anyway?",
                            "Proceed Anyway",
                            () -> checkBatteryOptimizationAndStart(activity, items, density, theme, deleteFromCloudAfter, totalEstimatedBytes),
                            true
                    ).show();
                    return;
                }
            } catch (Throwable t) {
                Logger.printDebug(() -> "StatFs check error: " + t.getMessage());
            }
        }
        checkBatteryOptimizationAndStart(activity, items, density, theme, deleteFromCloudAfter, totalEstimatedBytes);
    }

    private static void checkBatteryOptimizationAndStart(Activity activity, List<StorageScanner.MediaItem> items, float density, Theme theme, boolean deleteFromCloudAfter, long totalEstimatedBytes) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && activity != null && !activity.isFinishing()) {
            try {
                PowerManager pm = (PowerManager) activity.getSystemService(Context.POWER_SERVICE);
                if (pm != null && !pm.isIgnoringBatteryOptimizations(activity.getPackageName())) {
                    showM3DualActionDialog(
                            activity, density, theme,
                            "Unrestricted Background Export",
                            "For reliable multi-hour exports in the background or with the screen off, Android recommends unrestricted battery usage for Google Photos.",
                            "Allow Unrestricted",
                            () -> {
                                try {
                                    Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                                    intent.setData(Uri.parse("package:" + activity.getPackageName()));
                                    activity.startActivity(intent);
                                } catch (Throwable t) {
                                    try {
                                        Intent intent = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
                                        activity.startActivity(intent);
                                    } catch (Throwable ignored) {}
                                }
                                startExportExecution(activity, items, density, theme, deleteFromCloudAfter, totalEstimatedBytes);
                            },
                            "Start Export",
                            () -> startExportExecution(activity, items, density, theme, deleteFromCloudAfter, totalEstimatedBytes)
                    );
                    return;
                }
            } catch (Throwable t) {
                Logger.printDebug(() -> "Battery optimization check error: " + t.getMessage());
            }
        }
        startExportExecution(activity, items, density, theme, deleteFromCloudAfter, totalEstimatedBytes);
    }

    private static void showM3DualActionDialog(Activity activity, float density, Theme theme,
                                               String title, String message,
                                               String primaryLabel, Runnable onPrimary,
                                               String secondaryLabel, Runnable onSecondary) {
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding((int) (20 * density), (int) (4 * density), (int) (20 * density), (int) (18 * density));

        TextView tvMsg = new TextView(activity);
        tvMsg.setText(message);
        tvMsg.setTextSize(13.5f);
        tvMsg.setTextColor(theme.textSecondary);
        tvMsg.setLineSpacing(2 * density, 1.2f);
        tvMsg.setPadding(0, 0, 0, (int) (16 * density));
        content.addView(tvMsg);

        final Dialog d = PhenotypeFlagManager.createM3Dialog(activity, title, content);

        TextView btnPrimary = new TextView(activity);
        btnPrimary.setText(primaryLabel);
        btnPrimary.setTextSize(14f);
        btnPrimary.setTypeface(null, Typeface.BOLD);
        btnPrimary.setTextColor(theme.onPrimary);
        btnPrimary.setGravity(Gravity.CENTER);
        btnPrimary.setMinimumHeight((int) (46 * density));
        btnPrimary.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                theme.primary, 0x22FFFFFF, theme.primary, 0, 14 * density));
        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pLp.bottomMargin = (int) (8 * density);
        btnPrimary.setLayoutParams(pLp);
        btnPrimary.setClickable(true);
        btnPrimary.setOnClickListener(v -> {
            d.dismiss();
            if (onPrimary != null) onPrimary.run();
        });
        content.addView(btnPrimary);

        TextView btnSecondary = new TextView(activity);
        btnSecondary.setText(secondaryLabel);
        btnSecondary.setTextSize(14f);
        btnSecondary.setTypeface(null, Typeface.BOLD);
        btnSecondary.setTextColor(theme.textPrimary);
        btnSecondary.setGravity(Gravity.CENTER);
        btnSecondary.setMinimumHeight((int) (46 * density));
        btnSecondary.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                theme.surfaceContainer, 0x225AE3CF, theme.cardBorder, (int) Math.max(1, density), 14 * density));
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.bottomMargin = (int) (6 * density);
        btnSecondary.setLayoutParams(sLp);
        btnSecondary.setClickable(true);
        btnSecondary.setOnClickListener(v -> {
            d.dismiss();
            if (onSecondary != null) onSecondary.run();
        });
        content.addView(btnSecondary);

        TextView btnCancel = new TextView(activity);
        btnCancel.setText("Cancel");
        btnCancel.setTextSize(13.5f);
        btnCancel.setTypeface(null, Typeface.BOLD);
        btnCancel.setTextColor(theme.textSecondary);
        btnCancel.setGravity(Gravity.CENTER);
        btnCancel.setMinimumHeight((int) (42 * density));
        btnCancel.setClickable(true);
        btnCancel.setOnClickListener(v -> d.dismiss());
        content.addView(btnCancel);

        d.show();
    }

    private static void startExportExecution(Activity activity, List<StorageScanner.MediaItem> items, float density, Theme theme, boolean deleteFromCloudAfter, long totalEstimatedBytes) {
        MediaExportEngine.getInstance(activity).prepareNewSession(currentAccount, items, deleteFromCloudAfter);
        ExportForegroundService.startExport(activity);
        showExportStatusPopup(activity, density, theme);
    }

    private static void showPhotoInspectorDialog(Activity activity, StorageScanner.MediaItem currentItem,
                                                 List<StorageScanner.MediaItem> allItems,
                                                 Set<String> selectedKeys,
                                                 Runnable onSelectionChanged,
                                                 float density, Theme theme) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || currentItem == null) return;

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(createRoundedDrawable(theme.surface, 24 * density));
        int p = (int) (18 * density);
        root.setPadding(p, p, p, (int) (16 * density));

        // 1. Header (Title + Close)
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvTitle = new TextView(activity);
        tvTitle.setText("📷 Media Inspector");
        tvTitle.setTextSize(16f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setTextColor(theme.textPrimary);
        header.addView(tvTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        View btnClose = createHeaderIconButton(activity, new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CLOSE, theme.textSecondary), (int) (32 * density), (int) (18 * density));
        btnClose.setOnClickListener(v -> dialog.dismiss());
        header.addView(btnClose);
        root.addView(header);

        // 2. High-Res Preview Image
        FrameLayout previewFrame = new FrameLayout(activity);
        LinearLayout.LayoutParams pfLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (240 * density));
        pfLp.topMargin = (int) (12 * density);
        pfLp.bottomMargin = (int) (12 * density);
        previewFrame.setLayoutParams(pfLp);
        previewFrame.setBackground(createRoundedDrawable(theme.surfaceContainer, 14 * density));
        previewFrame.setClipToOutline(true);

        ImageView previewIv = new ImageView(activity);
        previewIv.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        previewIv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        previewFrame.addView(previewIv);

        int accId = currentAccount != null ? currentAccount.accountId : 0;
        loadThumbAsync(activity, previewIv, currentItem.remoteUrl, currentItem.dedupKey, accId);

        if (currentItem.duration > 0 || (currentItem.mimeType != null && currentItem.mimeType.contains("video"))) {
            TextView tvVid = new TextView(activity);
            tvVid.setText("▶ " + (currentItem.duration > 0 ? (int) currentItem.duration + "s" : "Video"));
            tvVid.setTextSize(11f);
            tvVid.setTypeface(null, Typeface.BOLD);
            tvVid.setTextColor(Color.WHITE);
            tvVid.setBackground(createRoundedDrawable(0xAA000000, 6 * density));
            tvVid.setPadding((int) (8 * density), (int) (4 * density), (int) (8 * density), (int) (4 * density));
            FrameLayout.LayoutParams vLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.START);
            vLp.setMargins((int) (8 * density), 0, 0, (int) (8 * density));
            previewFrame.addView(tvVid, vLp);
        }
        root.addView(previewFrame);

        // 3. Technical Metadata Breakdown Card
        LinearLayout metaCard = new LinearLayout(activity);
        metaCard.setOrientation(LinearLayout.VERTICAL);
        metaCard.setBackground(createRoundedDrawable(theme.surfaceContainer, 12 * density));
        metaCard.setPadding((int) (14 * density), (int) (12 * density), (int) (14 * density), (int) (12 * density));

        TextView tvFilename = new TextView(activity);
        tvFilename.setText(currentItem.filename != null ? currentItem.filename : "Unknown");
        tvFilename.setTextSize(13.5f);
        tvFilename.setTypeface(null, Typeface.BOLD);
        tvFilename.setTextColor(theme.textPrimary);
        metaCard.addView(tvFilename);

        String resStr = (currentItem.width > 0 && currentItem.height > 0)
                ? (currentItem.width + " × " + currentItem.height) : "Standard resolution";
        String quotaStr = currentItem.quotaBytes > 0
                ? ("-" + currentItem.getFormattedQuota() + " (Consumes storage)")
                : "Free (0 B • Storage saver / Pixel perk)";
        String stateStr = (currentItem.isArchived ? "Archived • " : "")
                + (currentItem.isFavorite ? "Favorite • " : "")
                + (currentItem.trashTimestamp > 0 ? "In Trash" : "Active in Library");

        String[][] metaRows = new String[][]{
                {"📐 Resolution", resStr},
                {"📦 File Size", currentItem.getFormattedSize()},
                {"☁️ Quota Impact", quotaStr},
                {"📅 Date Captured", currentItem.captureTimestamp > 0 ? formatDate(currentItem.captureTimestamp) : "Unknown"},
                {"🏷️ MIME Type", currentItem.mimeType != null && !currentItem.mimeType.isEmpty() ? currentItem.mimeType : "image/jpeg"},
                {"📂 Media State", stateStr}
        };

        for (String[] row : metaRows) {
            LinearLayout r = new LinearLayout(activity);
            r.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rLp.topMargin = (int) (5 * density);
            r.setLayoutParams(rLp);

            TextView k = new TextView(activity);
            k.setText(row[0]);
            k.setTextSize(11.5f);
            k.setTextColor(theme.textSecondary);
            k.setLayoutParams(new LinearLayout.LayoutParams((int) (110 * density), ViewGroup.LayoutParams.WRAP_CONTENT));
            r.addView(k);

            TextView v = new TextView(activity);
            v.setText(row[1]);
            v.setTextSize(11.5f);
            v.setTypeface(null, Typeface.BOLD);
            v.setTextColor(theme.textPrimary);
            v.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            r.addView(v);

            metaCard.addView(r);
        }

        if (currentItem.caption != null && !currentItem.caption.trim().isEmpty()) {
            TextView tvCap = new TextView(activity);
            tvCap.setText("💬 " + currentItem.caption.trim());
            tvCap.setTextSize(11.5f);
            tvCap.setTextColor(theme.primary);
            tvCap.setPadding(0, (int) (6 * density), 0, 0);
            metaCard.addView(tvCap);
        }

        root.addView(metaCard);

        // 4. Duplicate / Visual Similarity Cluster Comparison (if clusterId > 0)
        if (currentItem.clusterId > 0 && allItems != null) {
            List<StorageScanner.MediaItem> clusterMembers = new ArrayList<>();
            for (StorageScanner.MediaItem it : allItems) {
                if (it.clusterId == currentItem.clusterId) clusterMembers.add(it);
            }

            if (clusterMembers.size() > 1) {
                LinearLayout clusterBox = new LinearLayout(activity);
                clusterBox.setOrientation(LinearLayout.VERTICAL);
                clusterBox.setBackground(createRoundedDrawable(theme.surfaceContainer, 12 * density));
                clusterBox.setPadding((int) (12 * density), (int) (10 * density), (int) (12 * density), (int) (10 * density));
                LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cbLp.topMargin = (int) (10 * density);
                clusterBox.setLayoutParams(cbLp);

                TextView tvClustTitle = new TextView(activity);
                tvClustTitle.setText("Visual Similarity Cluster #" + currentItem.clusterId + " (" + clusterMembers.size() + " items)");
                tvClustTitle.setTextSize(12.5f);
                tvClustTitle.setTypeface(null, Typeface.BOLD);
                tvClustTitle.setTextColor(theme.primary);
                clusterBox.addView(tvClustTitle);

                TextView tvClustDesc = new TextView(activity);
                tvClustDesc.setText("Tap any candidate to inspect details. Keep the best quality photo and delete the rest.");
                tvClustDesc.setTextSize(11f);
                tvClustDesc.setTextColor(theme.textSecondary);
                tvClustDesc.setPadding(0, (int) (2 * density), 0, (int) (8 * density));
                clusterBox.addView(tvClustDesc);

                HorizontalScrollView hsv = new HorizontalScrollView(activity);
                hsv.setHorizontalScrollBarEnabled(false);
                LinearLayout hRow = new LinearLayout(activity);
                hRow.setOrientation(LinearLayout.HORIZONTAL);

                for (StorageScanner.MediaItem cand : clusterMembers) {
                    boolean isCur = cand.dedupKey != null && cand.dedupKey.equals(currentItem.dedupKey);

                    LinearLayout cCol = new LinearLayout(activity);
                    cCol.setOrientation(LinearLayout.VERTICAL);
                    cCol.setGravity(Gravity.CENTER_HORIZONTAL);
                    int m = (int) (4 * density);
                    LinearLayout.LayoutParams ccLp = new LinearLayout.LayoutParams((int) (90 * density), ViewGroup.LayoutParams.WRAP_CONTENT);
                    ccLp.setMargins(m, m, m, m);
                    cCol.setLayoutParams(ccLp);
                    cCol.setBackground(createRoundedDrawable(isCur ? theme.primaryContainer : theme.surfaceContainer, 8 * density));
                    cCol.setPadding((int) (4 * density), (int) (4 * density), (int) (4 * density), (int) (6 * density));

                    ImageView cThumb = new ImageView(activity);
                    cThumb.setLayoutParams(new LinearLayout.LayoutParams((int) (82 * density), (int) (82 * density)));
                    cThumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    cThumb.setBackground(createRoundedDrawable(theme.surfaceContainer, 6 * density));
                    cThumb.setClipToOutline(true);
                    loadThumbAsync(activity, cThumb, cand.remoteUrl, cand.dedupKey, accId);
                    cCol.addView(cThumb);

                    TextView tvCandSize = new TextView(activity);
                    tvCandSize.setText(cand.getFormattedSize());
                    tvCandSize.setTextSize(10f);
                    tvCandSize.setTypeface(null, Typeface.BOLD);
                    tvCandSize.setTextColor(theme.textPrimary);
                    tvCandSize.setPadding(0, (int) (3 * density), 0, 0);
                    cCol.addView(tvCandSize);

                    TextView tvCandTag = new TextView(activity);
                    tvCandTag.setText(isCur ? "Viewing" : "Candidate");
                    tvCandTag.setTextSize(9f);
                    tvCandTag.setTextColor(isCur ? theme.primary : theme.textSecondary);
                    cCol.addView(tvCandTag);

                    cCol.setClickable(true);
                    cCol.setFocusable(true);
                    cCol.setOnClickListener(v -> {
                        dialog.dismiss();
                        showPhotoInspectorDialog(activity, cand, allItems, selectedKeys, onSelectionChanged, density, theme);
                    });
                    hRow.addView(cCol);
                }
                hsv.addView(hRow);
                clusterBox.addView(hsv);

                // Smart action: Keep this photo
                TextView btnKeepThis = new TextView(activity);
                btnKeepThis.setText("🌟 Keep This Photo (Select " + (clusterMembers.size() - 1) + " Others for Deletion)");
                btnKeepThis.setTextSize(11.5f);
                btnKeepThis.setTypeface(null, Typeface.BOLD);
                btnKeepThis.setTextColor(theme.onPrimary);
                btnKeepThis.setGravity(Gravity.CENTER);
                btnKeepThis.setBackground(createActionPillDrawable(theme.primary, 10 * density));
                btnKeepThis.setPadding((int) (12 * density), (int) (8 * density), (int) (12 * density), (int) (8 * density));
                LinearLayout.LayoutParams ktLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                ktLp.topMargin = (int) (10 * density);
                btnKeepThis.setLayoutParams(ktLp);
                btnKeepThis.setClickable(true);
                btnKeepThis.setFocusable(true);
                btnKeepThis.setOnClickListener(v -> {
                    String curKey = getItemKey(currentItem);
                    selectedKeys.remove(curKey);
                    int count = 0;
                    for (StorageScanner.MediaItem other : clusterMembers) {
                        String oKey = getItemKey(other);
                        if (!oKey.equals(curKey)) {
                            selectedKeys.add(oKey);
                            count++;
                        }
                    }
                    if (onSelectionChanged != null) onSelectionChanged.run();
                    Toast.makeText(activity, "Selected " + count + " duplicates for deletion/archive", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                });
                clusterBox.addView(btnKeepThis);

                root.addView(clusterBox);
            }
        }

        // 5. Footer Row (Toggle Selection & Close)
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END);
        LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fLp.topMargin = (int) (16 * density);
        footer.setLayoutParams(fLp);

        String itemKey = getItemKey(currentItem);
        TextView btnToggleSelect = new TextView(activity);
        btnToggleSelect.setTextSize(12f);
        btnToggleSelect.setTypeface(null, Typeface.BOLD);
        btnToggleSelect.setPadding((int) (14 * density), (int) (8 * density), (int) (14 * density), (int) (8 * density));

        Runnable updateBtnSelectVisual = () -> {
            boolean isSel = selectedKeys.contains(itemKey);
            if (isSel) {
                btnToggleSelect.setText("✓ Selected (Tap to Deselect)");
                btnToggleSelect.setTextColor(theme.onPrimary);
                btnToggleSelect.setBackground(createActionPillDrawable(theme.primary, 10 * density));
            } else {
                btnToggleSelect.setText("＋ Select for Batch Action");
                btnToggleSelect.setTextColor(theme.textPrimary);
                btnToggleSelect.setBackground(createActionPillDrawable(theme.surfaceContainer, 10 * density));
            }
        };
        updateBtnSelectVisual.run();

        btnToggleSelect.setClickable(true);
        btnToggleSelect.setFocusable(true);
        btnToggleSelect.setOnClickListener(v -> {
            if (selectedKeys.contains(itemKey)) {
                selectedKeys.remove(itemKey);
            } else {
                selectedKeys.add(itemKey);
            }
            updateBtnSelectVisual.run();
            if (onSelectionChanged != null) onSelectionChanged.run();
        });
        footer.addView(btnToggleSelect);

        TextView btnDone = new TextView(activity);
        btnDone.setText("Close");
        btnDone.setTextSize(12f);
        btnDone.setTypeface(null, Typeface.BOLD);
        btnDone.setTextColor(theme.primary);
        btnDone.setPadding((int) (14 * density), (int) (8 * density), (int) (14 * density), (int) (8 * density));
        btnDone.setClickable(true);
        btnDone.setFocusable(true);
        btnDone.setOnClickListener(v -> dialog.dismiss());
        footer.addView(btnDone);

        root.addView(footer);

        scroll.addView(root);
        dialog.setContentView(scroll);
        dialog.setOnDismissListener(d -> {
            previewIv.setImageDrawable(null);
        });
        dialog.show();

        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int sw = activity.getResources().getDisplayMetrics().widthPixels;
            w.setLayout(Math.min((int) (sw * 0.94f), (int) (520 * density)), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Results List Renderer
    // ─────────────────────────────────────────────────────────────────────────
    // ─────────────────────────────────────────────────────────────────────────
    private static final int PAGE_SIZE_GRID = 48;
    private static final int PAGE_SIZE_LIST = 30;

    private static TextView createNavButton(Activity activity, String text, boolean enabled, float density, Theme theme) {
        TextView btn = new TextView(activity);
        btn.setText(text);
        btn.setTextSize(12f);
        btn.setTypeface(null, Typeface.BOLD);
        btn.setMinimumHeight((int) (38 * density));
        btn.setPadding((int) (12 * density), (int) (7 * density), (int) (12 * density), (int) (7 * density));
        btn.setGravity(Gravity.CENTER);
        if (enabled) {
            btn.setTextColor(theme.textPrimary);
            btn.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                    theme.surfaceContainer, 0x225AE3CF, theme.cardBorder, (int) Math.max(1, density), 10 * density));
            btn.setClickable(true);
            btn.setFocusable(true);
        } else {
            btn.setTextColor(theme.isDark ? 0x44FFFFFF : 0x44000000);
            btn.setBackground(createActionPillDrawable(theme.isDark ? 0x12FFFFFF : 0x0A000000, 10 * density));
            btn.setClickable(false);
            btn.setFocusable(false);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins((int) (3 * density), 0, (int) (3 * density), 0);
        btn.setLayoutParams(lp);
        return btn;
    }

    private static View createPaginationBar(Activity activity, int[] currentPageRef, int totalPages, int start, int end, int totalItems,
                                            List<StorageScanner.MediaItem> items, Set<String> selectedKeys,
                                            Runnable onSelectionChanged, Runnable reRender, float density, Theme theme) {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.VERTICAL);
        bar.setPadding(0, (int) (4 * density), 0, (int) (6 * density));

        boolean isLarge = PhenotypeFlagManager.isLargeScreen(activity);

        // Count how many on this page are currently selected
        int pageSelectedCount = 0;
        for (int i = start; i < end; i++) {
            if (selectedKeys.contains(getItemKey(items.get(i)))) {
                pageSelectedCount++;
            }
        }
        final boolean allPageSelected = (pageSelectedCount == (end - start)) && (end > start);

        if (isLarge) {
            LinearLayout singleRow = new LinearLayout(activity);
            singleRow.setOrientation(LinearLayout.HORIZONTAL);
            singleRow.setGravity(Gravity.CENTER_VERTICAL);
            singleRow.setPadding((int) (4 * density), (int) (2 * density), (int) (4 * density), (int) (4 * density));

            TextView tvInfo = new TextView(activity);
            tvInfo.setText("Page " + (currentPageRef[0] + 1) + " of " + totalPages + " • " + (start + 1) + "–" + end + " of " + totalItems);
            tvInfo.setTextSize(11f);
            tvInfo.setTextColor(theme.textSecondary);
            tvInfo.setTypeface(null, Typeface.BOLD);
            singleRow.addView(tvInfo);

            View spacerLeft = new View(activity);
            singleRow.addView(spacerLeft, new LinearLayout.LayoutParams(0, 0, 1f));

            if (totalPages > 1) {
                TextView btnFirst = createNavButton(activity, "First", currentPageRef[0] > 0, density, theme);
                btnFirst.setOnClickListener(v -> {
                    if (currentPageRef[0] > 0) {
                        currentPageRef[0] = 0;
                        if (reRender != null) reRender.run();
                    }
                });
                singleRow.addView(btnFirst);

                TextView btnPrev = createNavButton(activity, "Prev", currentPageRef[0] > 0, density, theme);
                btnPrev.setOnClickListener(v -> {
                    if (currentPageRef[0] > 0) {
                        currentPageRef[0]--;
                        if (reRender != null) reRender.run();
                    }
                });
                singleRow.addView(btnPrev);

                TextView tvPageLabel = new TextView(activity);
                tvPageLabel.setText(" " + (currentPageRef[0] + 1) + " / " + totalPages + " ");
                tvPageLabel.setTextSize(11.5f);
                tvPageLabel.setTextColor(theme.textPrimary);
                tvPageLabel.setTypeface(null, Typeface.BOLD);
                tvPageLabel.setGravity(Gravity.CENTER);
                tvPageLabel.setPadding((int) (6 * density), 0, (int) (6 * density), 0);
                singleRow.addView(tvPageLabel);

                TextView btnNext = createNavButton(activity, "Next", currentPageRef[0] < totalPages - 1, density, theme);
                btnNext.setOnClickListener(v -> {
                    if (currentPageRef[0] < totalPages - 1) {
                        currentPageRef[0]++;
                        if (reRender != null) reRender.run();
                    }
                });
                singleRow.addView(btnNext);

                TextView btnLast = createNavButton(activity, "Last", currentPageRef[0] < totalPages - 1, density, theme);
                btnLast.setOnClickListener(v -> {
                    if (currentPageRef[0] < totalPages - 1) {
                        currentPageRef[0] = totalPages - 1;
                        if (reRender != null) reRender.run();
                    }
                });
                singleRow.addView(btnLast);
            }

            View spacerRight = new View(activity);
            singleRow.addView(spacerRight, new LinearLayout.LayoutParams(0, 0, 1f));

            TextView btnPageSelect = new TextView(activity);
            btnPageSelect.setText(allPageSelected ? "Clear Page (" + (end - start) + ")" : "Select Page (" + (end - start) + ")");
            btnPageSelect.setTextSize(11f);
            btnPageSelect.setTextColor(allPageSelected ? theme.primary : theme.textPrimary);
            btnPageSelect.setTypeface(null, Typeface.BOLD);
            btnPageSelect.setPadding((int) (8 * density), (int) (4 * density), (int) (8 * density), (int) (4 * density));
            btnPageSelect.setBackground(createActionPillDrawable(theme.surfaceContainer, 8 * density));
            btnPageSelect.setClickable(true);
            btnPageSelect.setFocusable(true);
            LinearLayout.LayoutParams psLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            psLp.leftMargin = (int) (4 * density);
            btnPageSelect.setLayoutParams(psLp);
            btnPageSelect.setOnClickListener(v -> {
                for (int i = start; i < end; i++) {
                    String key = getItemKey(items.get(i));
                    if (allPageSelected) {
                        selectedKeys.remove(key);
                    } else {
                        selectedKeys.add(key);
                    }
                }
                if (onSelectionChanged != null) onSelectionChanged.run();
                if (reRender != null) reRender.run();
            });
            singleRow.addView(btnPageSelect);

            bar.addView(singleRow);
            return bar;
        }

        // Phone: 2-row layout unchanged
        // Row 1: Item counts and "Select Page" / "Clear Page"
        LinearLayout row1 = new LinearLayout(activity);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.setGravity(Gravity.CENTER_VERTICAL);
        row1.setPadding((int) (2 * density), 0, (int) (2 * density), (int) (4 * density));

        TextView tvInfo = new TextView(activity);
        tvInfo.setText("Page " + (currentPageRef[0] + 1) + " of " + totalPages + " • " + (start + 1) + "–" + end + " of " + totalItems);
        tvInfo.setTextSize(12f);
        tvInfo.setTextColor(theme.textSecondary);
        tvInfo.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        row1.addView(tvInfo, infoLp);

        TextView btnPageSelect = new TextView(activity);
        btnPageSelect.setText(allPageSelected ? "Clear Page (" + (end - start) + ")" : "Select Page (" + (end - start) + ")");
        btnPageSelect.setTextSize(11.5f);
        btnPageSelect.setTextColor(allPageSelected ? theme.onPrimaryContainer : theme.textPrimary);
        btnPageSelect.setTypeface(null, Typeface.BOLD);
        btnPageSelect.setGravity(Gravity.CENTER);
        btnPageSelect.setMinimumHeight((int) (36 * density));
        btnPageSelect.setPadding((int) (10 * density), (int) (6 * density), (int) (10 * density), (int) (6 * density));
        btnPageSelect.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                allPageSelected ? theme.primaryContainer : theme.surfaceContainer,
                0x225AE3CF,
                allPageSelected ? theme.cardBorderActive : theme.cardBorder,
                (int) Math.max(1, density), 10 * density));
        btnPageSelect.setClickable(true);
        btnPageSelect.setFocusable(true);
        btnPageSelect.setOnClickListener(v -> {
            for (int i = start; i < end; i++) {
                String key = getItemKey(items.get(i));
                if (allPageSelected) {
                    selectedKeys.remove(key);
                } else {
                    selectedKeys.add(key);
                }
            }
            if (onSelectionChanged != null) onSelectionChanged.run();
            if (reRender != null) reRender.run();
        });
        row1.addView(btnPageSelect);
        bar.addView(row1);

        // Row 2: Navigation buttons (First, Prev, Page, Next, Last)
        if (totalPages > 1) {
            LinearLayout row2 = new LinearLayout(activity);
            row2.setOrientation(LinearLayout.HORIZONTAL);
            row2.setGravity(Gravity.CENTER);
            row2.setPadding(0, (int) (4 * density), 0, (int) (2 * density));

            // First button
            TextView btnFirst = createNavButton(activity, "First", currentPageRef[0] > 0, density, theme);
            btnFirst.setOnClickListener(v -> {
                if (currentPageRef[0] > 0) {
                    currentPageRef[0] = 0;
                    if (reRender != null) reRender.run();
                }
            });
            row2.addView(btnFirst);

            // Prev button
            TextView btnPrev = createNavButton(activity, "Prev", currentPageRef[0] > 0, density, theme);
            btnPrev.setOnClickListener(v -> {
                if (currentPageRef[0] > 0) {
                    currentPageRef[0]--;
                    if (reRender != null) reRender.run();
                }
            });
            row2.addView(btnPrev);

            // Page label
            TextView tvPageLabel = new TextView(activity);
            tvPageLabel.setText(" " + (currentPageRef[0] + 1) + " / " + totalPages + " ");
            tvPageLabel.setTextSize(12.5f);
            tvPageLabel.setTextColor(theme.textPrimary);
            tvPageLabel.setTypeface(null, Typeface.BOLD);
            tvPageLabel.setGravity(Gravity.CENTER);
            tvPageLabel.setPadding((int) (6 * density), 0, (int) (6 * density), 0);
            row2.addView(tvPageLabel);

            // Next button
            TextView btnNext = createNavButton(activity, "Next", currentPageRef[0] < totalPages - 1, density, theme);
            btnNext.setOnClickListener(v -> {
                if (currentPageRef[0] < totalPages - 1) {
                    currentPageRef[0]++;
                    if (reRender != null) reRender.run();
                }
            });
            row2.addView(btnNext);

            // Last button
            TextView btnLast = createNavButton(activity, "Last", currentPageRef[0] < totalPages - 1, density, theme);
            btnLast.setOnClickListener(v -> {
                if (currentPageRef[0] < totalPages - 1) {
                    currentPageRef[0] = totalPages - 1;
                    if (reRender != null) reRender.run();
                }
            });
            row2.addView(btnLast);

            bar.addView(row2);
        }

        return bar;
    }

    private static void renderResults(Activity activity, LinearLayout container, List<StorageScanner.MediaItem> items,
                                      Set<String> selectedKeys, boolean isGrid, Runnable onSelectionChanged,
                                      float density, Theme theme) {
        renderResults(activity, container, items, selectedKeys, isGrid, onSelectionChanged, density, theme, new int[]{0});
    }

    private static void renderResults(Activity activity, LinearLayout container, List<StorageScanner.MediaItem> rawItems,
                                      Set<String> selectedKeys, boolean isGrid, Runnable onSelectionChanged,
                                      float density, Theme theme, int[] currentPageRef) {
        container.removeAllViews();
        final List<StorageScanner.MediaItem> items = (rawItems != null) ? new ArrayList<>(rawItems) : new ArrayList<>();
        if (items.isEmpty()) {
            TextView tvEmpty = new TextView(activity);
            tvEmpty.setText("No media items matched the selected filters.");
            tvEmpty.setTextSize(13f);
            tvEmpty.setTextColor(theme.textSecondary);
            tvEmpty.setGravity(Gravity.CENTER);
            tvEmpty.setPadding(0, (int) (20 * density), 0, (int) (20 * density));
            container.addView(tvEmpty);
            return;
        }

        if (currentPageRef == null) currentPageRef = new int[]{0};
        int pageSize = isGrid ? PAGE_SIZE_GRID : PAGE_SIZE_LIST;
        int totalPages = Math.max(1, (int) Math.ceil((double) items.size() / pageSize));
        if (currentPageRef[0] >= totalPages) currentPageRef[0] = totalPages - 1;
        if (currentPageRef[0] < 0) currentPageRef[0] = 0;

        int start = currentPageRef[0] * pageSize;
        int end = Math.min(start + pageSize, items.size());
        int accId = currentAccount != null ? currentAccount.accountId : 0;

        final int[] finalCurrentPageRef = currentPageRef;
        Runnable reRender = () -> renderResults(activity, container, items, selectedKeys, isGrid, onSelectionChanged, density, theme, finalCurrentPageRef);

        // Top Pagination Bar
        View topBar = createPaginationBar(activity, finalCurrentPageRef, totalPages, start, end, items.size(), items, selectedKeys, onSelectionChanged, reRender, density, theme);
        container.addView(topBar);

        if (isGrid) {
            // Adaptive Square Tile Grid (3 cols on phone, 4 cols on tablet portrait, 8 cols on tablet landscape)
            int colCount = 3;
            if (PhenotypeFlagManager.isLargeScreen(activity)) {
                boolean isLandscape = activity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
                colCount = isLandscape ? 8 : 4;
            }
            LinearLayout currentRow = null;
            for (int i = start; i < end; i++) {
                if (i >= items.size()) break;
                int colIndex = i - start;
                if (colIndex % colCount == 0) {
                    currentRow = new LinearLayout(activity);
                    currentRow.setOrientation(LinearLayout.HORIZONTAL);
                    LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    rLp.bottomMargin = (int) (3 * density);
                    currentRow.setLayoutParams(rLp);
                    container.addView(currentRow);
                }

                final StorageScanner.MediaItem item = items.get(i);
                final String itemKey = getItemKey(item);

                FrameLayout tile = new FrameLayout(activity) {
                    @Override
                    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                        super.onMeasure(widthMeasureSpec, widthMeasureSpec);
                    }
                };
                LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                int m = (int) (2 * density);
                tLp.setMargins(m, m, m, m);
                tile.setLayoutParams(tLp);
                tile.setBackground(createRoundedDrawable(theme.surfaceContainer, 8 * density));
                tile.setClipToOutline(true);

                ImageView thumb = new ImageView(activity);
                thumb.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
                tile.addView(thumb);

                // Crisp full-tile selection highlight scrim + border
                View selOverlay = new View(activity);
                selOverlay.setLayoutParams(new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                GradientDrawable selOverlayBg = new GradientDrawable();
                selOverlayBg.setCornerRadius(8 * density);
                selOverlayBg.setColor(theme.isDark ? 0x385AE3CF : 0x2E006A60);
                selOverlayBg.setStroke((int) (3 * density), theme.primary);
                selOverlay.setBackground(selOverlayBg);
                selOverlay.setVisibility(selectedKeys.contains(itemKey) ? View.VISIBLE : View.GONE);
                tile.addView(selOverlay);

                // Video indicator (vector play icon instead of unicode glyph)
                if (item.duration > 0 || (item.mimeType != null && item.mimeType.startsWith("video"))) {
                    TextView tvVid = new TextView(activity);
                    tvVid.setText(item.duration > 0 ? (int) item.duration + "s" : "Video");
                    tvVid.setTextSize(9f);
                    tvVid.setTypeface(null, Typeface.BOLD);
                    tvVid.setTextColor(Color.WHITE);
                    Drawable playVec = new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_PLAY, Color.WHITE);
                    playVec.setBounds(0, 0, (int) (10 * density), (int) (10 * density));
                    tvVid.setCompoundDrawables(playVec, null, null, null);
                    tvVid.setCompoundDrawablePadding((int) (3 * density));
                    tvVid.setBackground(createRoundedDrawable(0xBB000000, 4 * density));
                    tvVid.setPadding((int) (5 * density), (int) (2 * density), (int) (5 * density), (int) (2 * density));
                    FrameLayout.LayoutParams vLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.START);
                    vLp.setMargins((int) (4 * density), 0, 0, (int) (4 * density));
                    tile.addView(tvVid, vLp);
                }

                // Quota badge pill
                TextView badge = new TextView(activity);
                badge.setTextSize(8.5f);
                badge.setTypeface(null, Typeface.BOLD);
                badge.setPadding((int) (4 * density), (int) (1.5f * density), (int) (4 * density), (int) (1.5f * density));
                badge.setBackground(createRoundedDrawable(0xBB000000, 4 * density));
                if (item.quotaBytes > 0) {
                    badge.setText("-" + item.getFormattedQuota());
                    badge.setTextColor(0xFFFFB4AB);
                } else {
                    badge.setText("Free");
                    badge.setTextColor(0xFF70F7E3);
                }
                FrameLayout.LayoutParams bLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.END);
                bLp.setMargins(0, 0, (int) (4 * density), (int) (4 * density));
                tile.addView(badge, bLp);

                // Keep vs Duplicate badge overlay for similarity clusters
                if (item.clusterId > 0) {
                    TextView simBadge = new TextView(activity);
                    simBadge.setTextSize(8.5f);
                    simBadge.setTypeface(null, Typeface.BOLD);
                    simBadge.setPadding((int) (5 * density), (int) (2 * density), (int) (5 * density), (int) (2 * density));
                    if (item.isDuplicate) {
                        simBadge.setText("Dup #" + item.clusterId);
                        simBadge.setTextColor(0xFFFFD8E4);
                        simBadge.setBackground(createRoundedDrawable(0xDD7D2938, 4 * density));
                    } else {
                        simBadge.setText("Keep #" + item.clusterId);
                        simBadge.setTextColor(0xFFD0E8FF);
                        simBadge.setBackground(createRoundedDrawable(0xDD004A77, 4 * density));
                    }
                    FrameLayout.LayoutParams sLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END);
                    sLp.setMargins(0, (int) (4 * density), (int) (4 * density), 0);
                    tile.addView(simBadge, sLp);
                }

                // 44dp Checkbox touch target container with crisp vector checkmark
                FrameLayout checkContainer = new FrameLayout(activity);
                int ccSize = (int) (44 * density);
                FrameLayout.LayoutParams ccLp = new FrameLayout.LayoutParams(ccSize, ccSize, Gravity.TOP | Gravity.START);
                checkContainer.setLayoutParams(ccLp);

                FrameLayout checkBox = new FrameLayout(activity);
                int chSize = (int) (24 * density);
                FrameLayout.LayoutParams chLp = new FrameLayout.LayoutParams(chSize, chSize, Gravity.TOP | Gravity.START);
                chLp.setMargins((int) (6 * density), (int) (6 * density), 0, 0);
                checkBox.setLayoutParams(chLp);

                ImageView ivCheck = new ImageView(activity);
                ivCheck.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHECK, theme.onPrimary));
                FrameLayout.LayoutParams ivcLp = new FrameLayout.LayoutParams((int) (14 * density), (int) (14 * density), Gravity.CENTER);
                checkBox.addView(ivCheck, ivcLp);
                checkContainer.addView(checkBox);

                Runnable updateCheckVisual = () -> {
                    boolean sel = selectedKeys.contains(itemKey);
                    selOverlay.setVisibility(sel ? View.VISIBLE : View.GONE);
                    if (sel) {
                        ivCheck.setVisibility(View.VISIBLE);
                        checkBox.setBackground(createRoundedDrawable(theme.primary, 12 * density));
                    } else {
                        ivCheck.setVisibility(View.GONE);
                        GradientDrawable uncheckGd = createRoundedDrawable(0x66000000, 12 * density);
                        uncheckGd.setStroke((int) (1.5f * density), 0xDDFFFFFF);
                        checkBox.setBackground(uncheckGd);
                    }
                };
                updateCheckVisual.run();

                checkContainer.setClickable(true);
                checkContainer.setFocusable(true);
                checkContainer.setOnClickListener(v -> {
                    if (selectedKeys.contains(itemKey)) {
                        selectedKeys.remove(itemKey);
                    } else {
                        selectedKeys.add(itemKey);
                    }
                    updateCheckVisual.run();
                    if (onSelectionChanged != null) onSelectionChanged.run();
                });
                tile.addView(checkContainer);

                tile.setClickable(true);
                tile.setFocusable(true);
                tile.setOnClickListener(v -> {
                    showPhotoInspectorDialog(activity, item, items, selectedKeys, onSelectionChanged, density, theme);
                });
                tile.setOnLongClickListener(v -> {
                    showPhotoInspectorDialog(activity, item, items, selectedKeys, onSelectionChanged, density, theme);
                    return true;
                });

                loadThumbAsync(activity, thumb, item.remoteUrl, item.dedupKey, accId);
                currentRow.addView(tile);
            }

            int remainder = (end - start) % colCount;
            if (remainder != 0 && currentRow != null) {
                for (int r = remainder; r < colCount; r++) {
                    View emptySpacer = new View(activity);
                    currentRow.addView(emptySpacer, new LinearLayout.LayoutParams(0, 0, 1f));
                }
            }
        } else {
            // Detailed List View
            for (int i = start; i < end; i++) {
                if (i >= items.size()) break;
                final StorageScanner.MediaItem item = items.get(i);
                final String itemKey = getItemKey(item);

                LinearLayout card = new LinearLayout(activity);
                card.setOrientation(LinearLayout.HORIZONTAL);
                card.setGravity(Gravity.CENTER_VERTICAL);
                int padH = (int) (10 * density);
                int padV = (int) (10 * density);
                card.setPadding(padH, padV, padH, padV);
                card.setBackground(createCardDrawable(selectedKeys.contains(itemKey), density, theme));
                LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cLp.bottomMargin = (int) (6 * density);
                card.setLayoutParams(cLp);

                // Checkbox 40dp touch target with crisp vector check
                FrameLayout checkHit = new FrameLayout(activity);
                int hitSize = (int) (40 * density);
                LinearLayout.LayoutParams chLp = new LinearLayout.LayoutParams(hitSize, hitSize);
                chLp.rightMargin = (int) (6 * density);
                checkHit.setLayoutParams(chLp);
                checkHit.setClickable(true);
                checkHit.setFocusable(true);

                FrameLayout checkBox = new FrameLayout(activity);
                int chSize = (int) (24 * density);
                checkHit.addView(checkBox, new FrameLayout.LayoutParams(chSize, chSize, Gravity.CENTER));
                ImageView ivCheck = new ImageView(activity);
                ivCheck.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHECK, theme.onPrimary));
                checkBox.addView(ivCheck, new FrameLayout.LayoutParams((int) (14 * density), (int) (14 * density), Gravity.CENTER));

                Runnable updateCheckVisual = () -> {
                    boolean sel = selectedKeys.contains(itemKey);
                    card.setBackground(createCardDrawable(sel, density, theme));
                    if (sel) {
                        ivCheck.setVisibility(View.VISIBLE);
                        checkBox.setBackground(createRoundedDrawable(theme.primary, 12 * density));
                    } else {
                        ivCheck.setVisibility(View.GONE);
                        GradientDrawable uncheckGd = createRoundedDrawable(theme.card, 12 * density);
                        uncheckGd.setStroke((int) (1.5f * density), theme.outline);
                        checkBox.setBackground(uncheckGd);
                    }
                };
                updateCheckVisual.run();

                checkHit.setOnClickListener(v -> {
                    if (selectedKeys.contains(itemKey)) {
                        selectedKeys.remove(itemKey);
                    } else {
                        selectedKeys.add(itemKey);
                    }
                    updateCheckVisual.run();
                    if (onSelectionChanged != null) onSelectionChanged.run();
                });
                card.addView(checkHit);

                ImageView thumb = new ImageView(activity);
                int thSize = (int) (48 * density);
                thumb.setLayoutParams(new LinearLayout.LayoutParams(thSize, thSize));
                thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
                thumb.setBackground(createRoundedDrawable(theme.card, 10 * density));
                thumb.setClipToOutline(true);
                card.addView(thumb);

                LinearLayout textCol = new LinearLayout(activity);
                textCol.setOrientation(LinearLayout.VERTICAL);
                LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                tLp.setMargins((int) (10 * density), 0, (int) (8 * density), 0);
                textCol.setLayoutParams(tLp);

                TextView tvName = new TextView(activity);
                tvName.setText(item.filename);
                tvName.setTextSize(13.5f);
                tvName.setTypeface(null, Typeface.BOLD);
                tvName.setTextColor(theme.textPrimary);
                tvName.setSingleLine(true);
                tvName.setEllipsize(TextUtils.TruncateAt.END);
                textCol.addView(tvName);

                String sub = item.getFormattedSize();
                if (item.captureTimestamp > 0) sub += " • " + formatDate(item.captureTimestamp);
                if (item.clusterId > 0) {
                    sub += item.isDuplicate ? " • Duplicate #" + item.clusterId : " • Keep #" + item.clusterId;
                }
                if (item.caption != null && !item.caption.trim().isEmpty()) {
                    sub += "\n" + item.caption.trim();
                }

                TextView tvSub = new TextView(activity);
                tvSub.setText(sub);
                tvSub.setTextSize(12f);
                tvSub.setTextColor(theme.textSecondary);
                textCol.addView(tvSub);
                card.addView(textCol);

                TextView badge = new TextView(activity);
                badge.setTextSize(11f);
                badge.setTypeface(null, Typeface.BOLD);
                badge.setPadding((int) (8 * density), (int) (3 * density), (int) (8 * density), (int) (3 * density));
                if (item.quotaBytes > 0) {
                    badge.setText("-" + item.getFormattedQuota());
                    badge.setTextColor(theme.isDark ? 0xFFFFB4AB : 0xFFBA1A1A);
                    badge.setBackground(createRoundedDrawable(theme.isDark ? 0xFF3E1E1E : 0xFFFFDAD6, 8 * density));
                } else {
                    badge.setText("Free 0B");
                    badge.setTextColor(theme.isDark ? 0xFF70F7E3 : 0xFF006A60);
                    badge.setBackground(createRoundedDrawable(theme.isDark ? 0xFF1D3E38 : 0xFFCCE8E3, 8 * density));
                }
                card.addView(badge);

                card.setClickable(true);
                card.setFocusable(true);
                card.setOnClickListener(v -> {
                    showPhotoInspectorDialog(activity, item, items, selectedKeys, onSelectionChanged, density, theme);
                });
                card.setOnLongClickListener(v -> {
                    showPhotoInspectorDialog(activity, item, items, selectedKeys, onSelectionChanged, density, theme);
                    return true;
                });

                loadThumbAsync(activity, thumb, item.remoteUrl, item.dedupKey, accId);
                container.addView(card);
            }
        }

        // Bottom Pagination Bar (when items span multiple pages)
        if (totalPages > 1) {
            View bottomBar = createPaginationBar(activity, finalCurrentPageRef, totalPages, start, end, items.size(), items, selectedKeys, onSelectionChanged, reRender, density, theme);
            container.addView(bottomBar);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Universal Dynamic Glide & Thumbnail Resolvers
    // ─────────────────────────────────────────────────────────────────────────
    private static volatile Method sGlideWithMethod = null;
    private static volatile boolean sGlideResolved = false;
    private static volatile boolean sLoggedGlideStrategy = false;

    private static Object getGlideRequestManager(Context context) {
        if (context == null) context = app.morphe.extension.shared.Utils.getContext();
        if (context == null) return null;

        if (!sGlideResolved) {
            synchronized (NativeToolkitDialog.class) {
                if (!sGlideResolved) {
                    List<String> knownGlideClasses = ToolkitBindings.candidates(
                            ToolkitBindings.getGlideSingletonClass(),
                            ToolkitMappings.GLIDE_SINGLETON_CLASSES);
                    for (String name : knownGlideClasses) {
                        try {
                            Class<?> clazz = Class.forName(name);
                            Method m = clazz.getMethod("e", Context.class);
                            sGlideWithMethod = m;
                            Logger.printInfo(() -> "Resolved Glide singleton via: " + name);
                            break;
                        } catch (Throwable ignored) {}
                    }
                    sGlideResolved = true;
                }
            }
        }

        if (sGlideWithMethod != null) {
            try {
                return sGlideWithMethod.invoke(null, context);
            } catch (Throwable t) {
                Logger.printInfo(() -> "getGlideRequestManager invoke failed: " + t.getMessage());
            }
        }
        return null;
    }

    private static Object loadGlideRequestBuilder(Object requestManager, String urlStr, int accountId) {
        if (requestManager == null || urlStr == null) return null;
        if (urlStr.startsWith("http://") || urlStr.startsWith("https://")) return null;
        try {
            Class<?> rmClass = requestManager.getClass();

            // 1. Try RemoteMediaModel for HTTP/HTTPS
            Object model = null;
            if (urlStr.startsWith("http://") || urlStr.startsWith("https://")) {
                List<String[]> modelPairs = ToolkitBindings.pairCandidates(
                        ToolkitBindings.getRemoteMediaModelClass(),
                        ToolkitBindings.getRemoteMediaOptionsClass(),
                        ToolkitMappings.REMOTE_MEDIA_MODEL_PAIRS);
                for (String[] pair : modelPairs) {
                    try {
                        Class<?> mClass = Class.forName(pair[0]);
                        Class<?> oClass = Class.forName(pair[1]);
                        Object defaultOptions = oClass.getField("a").get(null);
                        Constructor<?> ctor = mClass.getConstructor(String.class, int.class, oClass);
                        model = ctor.newInstance(urlStr, accountId, defaultOptions);
                        if (model != null) {
                            if (!sLoggedGlideStrategy) {
                                Logger.printInfo(() -> "Loaded RemoteMediaModel via: " + pair[0]);
                            }
                            break;
                        }
                    } catch (Throwable ignored) {}
                }
            }

            // Primary strategy: request RequestBuilder<Bitmap> or RequestBuilder<Drawable> directly, then call .load(targetModel)
            Object targetModel = (model != null) ? model : (urlStr.startsWith("content://") || urlStr.startsWith("file://") ? Uri.parse(urlStr) : urlStr);

            // Strategy 1: Direct RequestManager load methods (mju.l for Object, mju.m for String, mju.j for Uri in 7.97.0)
            String[] rmCandidateNames = (model != null) ? new String[]{"l", "load"} : new String[]{"l", "m", "j", "load"};
            for (String mName : rmCandidateNames) {
                for (Method m : rmClass.getMethods()) {
                    if (m.getName().equals(mName)) {
                        Class<?>[] pt = m.getParameterTypes();
                        if (pt.length == 1) {
                            Object arg = null;
                            if (pt[0].isInstance(targetModel) || pt[0] == Object.class) {
                                arg = targetModel;
                            } else if (pt[0] == String.class && targetModel instanceof String) {
                                arg = targetModel;
                            } else if (pt[0] == Uri.class && targetModel instanceof Uri) {
                                arg = targetModel;
                            }
                            if (arg != null) {
                                final Object finalArg = arg;
                                try {
                                    m.setAccessible(true);
                                    Object rb = m.invoke(requestManager, finalArg);
                                    if (rb != null && isValidTranscodeTarget(rb) && isModelSet(rb) && hasIntoImageViewMethod(rb)) {
                                        if (!sLoggedGlideStrategy) {
                                            sLoggedGlideStrategy = true;
                                            Logger.printInfo(() -> "Loaded RequestBuilder via rm." + mName + "(" + finalArg.getClass().getSimpleName() + ")");
                                        }
                                        return rb;
                                    }
                                } catch (Throwable ignored) {}
                            }
                        }
                    }
                }
            }

            // Strategy 2: Pre-create RequestBuilder<Bitmap> or RequestBuilder<Drawable>, then invoke .load() (.k / .l / .m / .load)
            Object baseRb = createBitmapOrDrawableRequestBuilder(requestManager);
            if (baseRb != null) {
                String[] rbCandidateNames = new String[]{"k", "l", "m", "load"};
                for (String mName : rbCandidateNames) {
                    for (Method lm : baseRb.getClass().getMethods()) {
                        if (lm.getName().equals(mName)) {
                            Class<?>[] pt = lm.getParameterTypes();
                            if (pt.length == 1) {
                                Object arg = null;
                                if (pt[0].isInstance(targetModel) || pt[0] == Object.class) {
                                    arg = targetModel;
                                } else if (pt[0] == String.class && targetModel instanceof String) {
                                    arg = targetModel;
                                } else if (pt[0] == Uri.class && targetModel instanceof Uri) {
                                    arg = targetModel;
                                }
                                if (arg != null) {
                                    final Object finalArg = arg;
                                    try {
                                        lm.setAccessible(true);
                                        Object finalRb = lm.invoke(baseRb, finalArg);
                                        if (finalRb != null && isValidTranscodeTarget(finalRb) && isModelSet(finalRb) && hasIntoImageViewMethod(finalRb)) {
                                            if (!sLoggedGlideStrategy) {
                                                sLoggedGlideStrategy = true;
                                                Logger.printInfo(() -> "Loaded RequestBuilder via baseRb." + mName + "(" + finalArg.getClass().getSimpleName() + ")");
                                            }
                                            return finalRb;
                                        }
                                    } catch (Throwable ignored) {}
                                }
                            }
                        }
                    }
                }
            }

            // Strategy 3: Dynamic scan across all methods on RequestManager EXCLUDING known non-load methods
            for (Method m : rmClass.getMethods()) {
                String mn = m.getName();
                if (mn.equals("equals") || mn.equals("e") || mn.equals("d") || mn.equals("a") || mn.equals("c") || mn.equals("b")) continue;
                Class<?> rt = m.getReturnType();
                if (rt == void.class || rt.isPrimitive() || rt == Boolean.class || rt == boolean.class || rt == Object.class) continue;
                Class<?>[] pt = m.getParameterTypes();
                if (pt.length == 1) {
                    Object arg = null;
                    if (pt[0].isInstance(targetModel) || pt[0] == Object.class) {
                        arg = targetModel;
                    } else if (pt[0] == String.class && targetModel instanceof String) {
                        arg = targetModel;
                    } else if (pt[0] == Uri.class && targetModel instanceof Uri) {
                        arg = targetModel;
                    }
                    if (arg != null) {
                        try {
                            m.setAccessible(true);
                            Object res = m.invoke(requestManager, arg);
                            if (res != null && isValidTranscodeTarget(res) && isModelSet(res) && hasIntoImageViewMethod(res)) {
                                if (!sLoggedGlideStrategy) {
                                    sLoggedGlideStrategy = true;
                                    Logger.printInfo(() -> "Loaded RequestBuilder via fallback rm." + mn);
                                }
                                return res;
                            }
                        } catch (Throwable ignored) {}
                    }
                }
            }
        } catch (Throwable t) {
            Throwable cause = t.getCause() != null ? t.getCause() : t;
            Logger.printInfo(() -> "loadGlideRequestBuilder error: " + cause.getClass().getSimpleName() + ": " + cause.getMessage());
        }
        return null;
    }

    private static boolean isModelSet(Object requestBuilder) {
        if (requestBuilder == null) return false;
        try {
            for (Class<?> c = requestBuilder.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    java.lang.reflect.Field f = c.getDeclaredField("H");
                    if (f.getType() == boolean.class) {
                        f.setAccessible(true);
                        return f.getBoolean(requestBuilder);
                    }
                } catch (NoSuchFieldException ignored) {}
            }
            // Fallback: check any boolean field that is true on the RequestBuilder
            for (Class<?> c = requestBuilder.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                    if (f.getType() == boolean.class) {
                        f.setAccessible(true);
                        if (f.getBoolean(requestBuilder)) {
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean isValidTranscodeTarget(Object requestBuilder) {
        if (requestBuilder == null) return false;
        try {
            for (Class<?> c = requestBuilder.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                    if (f.getType() == Class.class) {
                        f.setAccessible(true);
                        Class<?> target = (Class<?>) f.get(requestBuilder);
                        if (target != null) {
                            if (File.class.isAssignableFrom(target)) {
                                return false;
                            }
                            if (Bitmap.class.isAssignableFrom(target) || Drawable.class.isAssignableFrom(target)) {
                                return true;
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return true;
    }

    private static Object createBitmapOrDrawableRequestBuilder(Object requestManager) {
        if (requestManager == null) return null;
        Class<?> rmClass = requestManager.getClass();
        // 1. Try as(Bitmap.class) or as(Drawable.class)
        for (Method m : rmClass.getMethods()) {
            if (m.getParameterTypes().length == 1 && m.getParameterTypes()[0] == Class.class && !m.getReturnType().isPrimitive()) {
                try {
                    m.setAccessible(true);
                    Object rb = m.invoke(requestManager, Bitmap.class);
                    if (rb != null && hasIntoImageViewMethod(rb)) {
                        return rb;
                    }
                    rb = m.invoke(requestManager, Drawable.class);
                    if (rb != null && hasIntoImageViewMethod(rb)) {
                        return rb;
                    }
                } catch (Throwable ignored) {}
            }
        }
        // 2. Try zero-arg asBitmap() / asDrawable()
        for (Method m : rmClass.getMethods()) {
            if (m.getParameterTypes().length == 0 && !m.getReturnType().isPrimitive() && !m.getReturnType().equals(Object.class) && !m.getReturnType().equals(void.class)) {
                try {
                    m.setAccessible(true);
                    Object rb = m.invoke(requestManager);
                    if (rb != null && hasIntoImageViewMethod(rb)) {
                        return rb;
                    }
                } catch (Throwable ignored) {}
            }
        }
        return null;
    }

    private static boolean hasIntoImageViewMethod(Object requestBuilder) {
        if (requestBuilder == null) return false;
        if (!isValidTranscodeTarget(requestBuilder)) return false;
        try {
            for (Method m : requestBuilder.getClass().getMethods()) {
                Class<?>[] pt = m.getParameterTypes();
                if (pt.length == 1 && ImageView.class.isAssignableFrom(pt[0])) {
                    return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean applyGlideInto(Object requestBuilder, ImageView iv) {
        if (requestBuilder == null || iv == null) return false;
        try {
            for (Method m : requestBuilder.getClass().getMethods()) {
                Class<?>[] pt = m.getParameterTypes();
                if (pt.length == 1 && ImageView.class.isAssignableFrom(pt[0])) {
                    m.setAccessible(true);
                    m.invoke(requestBuilder, iv);
                    return true;
                }
            }
        } catch (Throwable t) {
            Throwable cause = t.getCause() != null ? t.getCause() : t;
            Logger.printInfo(() -> "applyGlideInto error: " + cause.getClass().getSimpleName() + ": " + cause.getMessage());
        }
        return false;
    }

    private static Bitmap submitGlideFuture(Object requestBuilder, int w, int h) {
        if (requestBuilder == null) return null;
        try {
            for (Method m : requestBuilder.getClass().getMethods()) {
                Class<?>[] pt = m.getParameterTypes();
                if (pt.length == 2 && pt[0] == int.class && pt[1] == int.class && java.util.concurrent.Future.class.isAssignableFrom(m.getReturnType())) {
                    m.setAccessible(true);
                    java.util.concurrent.Future<?> future = (java.util.concurrent.Future<?>) m.invoke(requestBuilder, w, h);
                    if (future != null) {
                        Object result = future.get(8, java.util.concurrent.TimeUnit.SECONDS);
                        if (result instanceof Bitmap) {
                            return (Bitmap) result;
                        } else if (result instanceof android.graphics.drawable.BitmapDrawable) {
                            return ((android.graphics.drawable.BitmapDrawable) result).getBitmap();
                        } else if (result instanceof android.graphics.drawable.Drawable) {
                            android.graphics.drawable.Drawable d = (android.graphics.drawable.Drawable) result;
                            int dw = d.getIntrinsicWidth() > 0 ? d.getIntrinsicWidth() : w;
                            int dh = d.getIntrinsicHeight() > 0 ? d.getIntrinsicHeight() : h;
                            Bitmap b = Bitmap.createBitmap(dw, dh, Bitmap.Config.ARGB_8888);
                            Canvas c = new Canvas(b);
                            d.setBounds(0, 0, dw, dh);
                            d.draw(c);
                            return b;
                        }
                    }
                    break;
                }
            }
        } catch (Throwable t) {
            Throwable cause = t.getCause() != null ? t.getCause() : t;
            Logger.printInfo(() -> "submitGlideFuture error: " + cause.getClass().getSimpleName() + ": " + cause.getMessage());
        }
        return null;
    }

    private static Bitmap loadLocalThumbnail(Context context, String urlStr) {
        if (urlStr == null || context == null) return null;
        try {
            if (urlStr.startsWith("content://")) {
                Uri uri = Uri.parse(urlStr);
                if (Build.VERSION.SDK_INT >= 29) {
                    try {
                        Bitmap bm = context.getContentResolver().loadThumbnail(uri, new Size(384, 384), null);
                        if (bm != null) return bm;
                    } catch (Throwable ignored) {}
                }
                try (InputStream is = context.getContentResolver().openInputStream(uri)) {
                    if (is != null) {
                        BitmapFactory.Options opts = new BitmapFactory.Options();
                        opts.inPreferredConfig = Bitmap.Config.RGB_565;
                        return BitmapFactory.decodeStream(is, null, opts);
                    }
                } catch (Throwable ignored) {}
            } else if (urlStr.startsWith("file://") || urlStr.startsWith("/")) {
                String path = urlStr.startsWith("file://") ? Uri.parse(urlStr).getPath() : urlStr;
                if (path == null) return null;
                File f = new File(path);
                if (f.exists() && f.canRead()) {
                    if (Build.VERSION.SDK_INT >= 29) {
                        try {
                            Bitmap b = ThumbnailUtils.createImageThumbnail(f, new Size(384, 384), null);
                            if (b != null) return b;
                        } catch (Throwable ignored) {}
                    }

                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    opts.inJustDecodeBounds = true;
                    BitmapFactory.decodeFile(path, opts);
                    if (opts.outWidth > 0 && opts.outHeight > 0) {
                        int sampleSize = 1;
                        int halfH = opts.outHeight / 2;
                        int halfW = opts.outWidth / 2;
                        while ((halfH / sampleSize) >= 192 && (halfW / sampleSize) >= 192) {
                            sampleSize *= 2;
                        }
                        opts.inSampleSize = sampleSize;
                        opts.inJustDecodeBounds = false;
                        opts.inPreferredConfig = Bitmap.Config.RGB_565;
                        return BitmapFactory.decodeFile(path, opts);
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    static Bitmap fetchThumbSync(Context context, String urlStr, int accountId) {
        if (urlStr == null || urlStr.trim().isEmpty()) return null;
        if (context == null) context = app.morphe.extension.shared.Utils.getContext();
        if (context == null) return null;

        // 1. Primary for local media
        if (urlStr.startsWith("content://") || urlStr.startsWith("file://") || urlStr.startsWith("/")) {
            Bitmap local = loadLocalThumbnail(context, urlStr);
            if (local != null) return local;
        }

        // 2. Native Google Photos Glide loading
        try {
            Object rm = getGlideRequestManager(context);
            if (rm != null) {
                Object reqBuilder = loadGlideRequestBuilder(rm, urlStr, accountId);
                if (reqBuilder != null) {
                    Bitmap b = submitGlideFuture(reqBuilder, 128, 128);
                    if (b != null) return b;
                }
            }
        } catch (Throwable tGlide) {
            Logger.printInfo(() -> "fetchThumbSync Glide error: " + tGlide.getMessage());
        }

        // 3. Secondary fallback: raw HTTP connection (works for unauthenticated public URLs)
        try {
            String thumbUrl = urlStr.replace("=s0-d", "=s140-c");
            HttpURLConnection conn = TrustedGoogleMedia.open(thumbUrl, null);
            int status = conn.getResponseCode();
            StorageScanner.AccountInfo thumbnailAccount = currentAccount;
            if ((status == 401 || status == 403) && thumbnailAccount != null && thumbnailAccount.accountId == accountId) {
                conn.disconnect();
                String token = app.morphe.extension.shared.patches.LocalCreationDownloader.getAuthToken(context, thumbnailAccount.accountName);
                conn = TrustedGoogleMedia.open(thumbUrl, token);
            }
            try (InputStream is = conn.getInputStream()) {
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inPreferredConfig = Bitmap.Config.RGB_565;
                return BitmapFactory.decodeStream(is, null, opts);
            } finally { conn.disconnect(); }
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void loadThumbAsync(Activity activity, ImageView iv, String urlStr, int accountId) {
        loadThumbAsync(activity, iv, urlStr, null, accountId);
    }

    private static void loadThumbAsync(Activity activity, ImageView iv, String urlStr, String dedupKey, int accountId) {
        iv.setImageDrawable(null);
        String tag = (urlStr != null && !urlStr.trim().isEmpty()) ? urlStr : (dedupKey != null ? dedupKey : "");
        iv.setTag(tag);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        // 1. Memory cache check
        Bitmap cached = THUMB_CACHE.get(tag);
        if (cached != null) {
            iv.setImageBitmap(cached);
            return;
        }

        // 2. Direct local media check (if urlStr is already content:// or file:// or /...)
        if (urlStr != null && (urlStr.startsWith("content://") || urlStr.startsWith("file://") || urlStr.startsWith("/"))) {
            THUMB_POOL.execute(() -> {
                Bitmap bm = loadLocalThumbnail(activity, urlStr);
                if (bm != null) {
                    THUMB_CACHE.put(tag, bm);
                    MAIN_HANDLER.post(() -> {
                        if (tag.equals(iv.getTag())) {
                            iv.setImageBitmap(bm);
                        }
                    });
                }
            });
            return;
        }

        // 3. Fast-path: Check on-device local photo via dedupKey (instant zero-network display)
        if (dedupKey != null && !dedupKey.trim().isEmpty() && currentAccount != null) {
            THUMB_POOL.execute(() -> {
                String localUriOrPath = StorageScanner.resolveLocalFilePath(currentAccount, dedupKey);
                if (localUriOrPath != null && !localUriOrPath.isEmpty()) {
                    Bitmap bm = loadLocalThumbnail(activity, localUriOrPath);
                    if (bm != null) {
                        THUMB_CACHE.put(tag, bm);
                        MAIN_HANDLER.post(() -> {
                            if (tag.equals(iv.getTag())) {
                                iv.setImageBitmap(bm);
                            }
                        });
                        return;
                    }
                }

                // If on-device decode is unavailable, proceed with authenticated Glide loading on Main thread
                if (urlStr != null && !urlStr.trim().isEmpty()) {
                    MAIN_HANDLER.post(() -> {
                        if (!tag.equals(iv.getTag())) return;
                        bindGlideOrBackgroundFetch(activity, iv, urlStr, dedupKey, accountId, tag);
                    });
                }
            });
            return;
        }

        // 4. Remote media (no dedupKey or cloud-only)
        if (urlStr != null && !urlStr.trim().isEmpty()) {
            bindGlideOrBackgroundFetch(activity, iv, urlStr, dedupKey, accountId, tag);
        }
    }

    private static void bindGlideOrBackgroundFetch(Activity activity, ImageView iv, String urlStr, String dedupKey, int accountId, String tag) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            Object rm = getGlideRequestManager(activity);
            if (rm != null) {
                Object reqBuilder = loadGlideRequestBuilder(rm, urlStr, accountId);
                if (reqBuilder != null && applyGlideInto(reqBuilder, iv)) {
                    return;
                }
            }
        } catch (Throwable tGlide) {
            Logger.printInfo(() -> "Glide loadThumbAsync error: " + tGlide.getMessage());
        }

        // Background fetch fallback
        THUMB_POOL.execute(() -> {
            Bitmap bm = fetchThumbSync(activity, urlStr, accountId);
            if (bm == null && dedupKey != null && currentAccount != null) {
                String localPath = StorageScanner.resolveLocalFilePath(currentAccount, dedupKey);
                if (localPath != null) {
                    bm = loadLocalThumbnail(activity, localPath);
                }
            }
            if (bm != null) {
                THUMB_CACHE.put(tag, bm);
                Bitmap finalBm = bm;
                MAIN_HANDLER.post(() -> {
                    if (tag.equals(iv.getTag())) {
                        iv.setImageBitmap(finalBm);
                    }
                });
            }
        });
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UI Helpers (Theme Tokens & Reusable Cards)
    // ─────────────────────────────────────────────────────────────────────────
    public interface FilterStateProvider {
        String getActiveLabel();
    }

    public interface CardContentBuilder {
        void build(LinearLayout content, Runnable updateBadge);
    }

    private static View addFilterCard(Activity activity, LinearLayout container, float density, Theme theme,
                                      Set<String> expandedSet, String title, String subtitle,
                                      FilterStateProvider stateProvider, CardContentBuilder builder) {
        boolean isLarge = PhenotypeFlagManager.isLargeScreen(activity);
        boolean isLandscape = activity != null && activity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        boolean isCompact = isLarge && isLandscape;

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        int padH = (int) ((isCompact ? 9 : 14) * density);
        int padV = (int) ((isCompact ? 5.5f : 10) * density);
        card.setPadding(padH, padV, padH, padV);
        card.setBackground(createCardDrawable(false, density, theme));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.bottomMargin = (int) ((isCompact ? 3.5f : 6) * density);
        card.setLayoutParams(cardLp);

        LinearLayout topRow = new LinearLayout(activity);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvT = new TextView(activity);
        tvT.setText(title);
        tvT.setTextSize(isCompact ? 11.5f : 13.5f);
        tvT.setTypeface(null, Typeface.BOLD);
        tvT.setTextColor(theme.textPrimary);
        topRow.addView(tvT, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvBadge = new TextView(activity);
        tvBadge.setTextSize(isCompact ? 9.5f : 10.5f);
        tvBadge.setTypeface(null, Typeface.BOLD);
        tvBadge.setTextColor(theme.onPrimary);
        tvBadge.setBackground(createActionPillDrawable(theme.primary, 10 * density));
        int bPadH = (int) ((isCompact ? 6 : 8) * density);
        int bPadV = (int) ((isCompact ? 2 : 2.5f) * density);
        tvBadge.setPadding(bPadH, bPadV, bPadH, bPadV);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bLp.rightMargin = (int) ((isCompact ? 5 : 8) * density);
        tvBadge.setLayoutParams(bLp);
        tvBadge.setVisibility(View.GONE);
        topRow.addView(tvBadge);

        ImageView ivChev = new ImageView(activity);
        ivChev.setTag("no_avatar");
        ivChev.setContentDescription("expand/collapse");
        int chevType = expandedSet.contains(title) ? MaterialVectorDrawable.TYPE_CHEVRON_UP : MaterialVectorDrawable.TYPE_CHEVRON_DOWN;
        ivChev.setImageDrawable(new MaterialVectorDrawable(chevType, theme.textSecondary));
        int chevSize = (int) ((isCompact ? 16 : 20) * density);
        ivChev.setLayoutParams(new LinearLayout.LayoutParams(chevSize, chevSize));
        topRow.addView(ivChev);
        card.addView(topRow);

        final TextView tvS;
        if (subtitle != null && !subtitle.isEmpty()) {
            tvS = new TextView(activity);
            tvS.setText(subtitle);
            tvS.setTextSize(11.5f);
            tvS.setTextColor(theme.textSecondary);
            tvS.setPadding(0, (int) (2 * density), 0, 0);
            if (isCompact) {
                tvS.setVisibility(expandedSet.contains(title) ? View.VISIBLE : View.GONE);
            }
            card.addView(tvS);
        } else {
            tvS = null;
        }

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, (int) (10 * density), 0, (int) (4 * density));
        content.setVisibility(expandedSet.contains(title) ? View.VISIBLE : View.GONE);

        Runnable updateBadge = () -> {
            String label = stateProvider != null ? stateProvider.getActiveLabel() : null;
            if (label != null && !label.isEmpty()) {
                tvBadge.setText(label);
                tvBadge.setVisibility(View.VISIBLE);
                card.setBackground(createCardDrawable(true, density, theme));
            } else {
                tvBadge.setVisibility(View.GONE);
                card.setBackground(createCardDrawable(false, density, theme));
            }
        };

        builder.build(content, updateBadge);
        updateBadge.run();
        card.addView(content);

        Runnable collapseThis = () -> {
            expandedSet.remove(title);
            content.setVisibility(View.GONE);
            if (tvS != null && isCompact) tvS.setVisibility(View.GONE);
            ivChev.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHEVRON_DOWN, theme.textSecondary));
        };
        card.setTag(collapseThis);

        View.OnClickListener toggle = v -> {
            if (expandedSet.contains(title)) {
                collapseThis.run();
            } else {
                // Smart Accordion: collapse sibling filter cards so only one stays open
                for (int i = 0; i < container.getChildCount(); i++) {
                    View child = container.getChildAt(i);
                    Object tag = child.getTag();
                    if (tag instanceof Runnable) {
                        ((Runnable) tag).run();
                    } else if (child instanceof ViewGroup) {
                        ViewGroup vg = (ViewGroup) child;
                        for (int j = 0; j < vg.getChildCount(); j++) {
                            Object cTag = vg.getChildAt(j).getTag();
                            if (cTag instanceof Runnable) {
                                ((Runnable) cTag).run();
                            }
                        }
                    }
                }
                expandedSet.clear();
                expandedSet.add(title);
                content.setVisibility(View.VISIBLE);
                if (tvS != null && isCompact) tvS.setVisibility(View.VISIBLE);
                ivChev.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHEVRON_UP, theme.textSecondary));
            }
        };

        card.setClickable(true);
        card.setOnClickListener(toggle);
        return card;
    }

    private static void addHorizontalOrStackedInputs(Activity activity, LinearLayout content, float density, View v1, View v2) {
        boolean isLarge = PhenotypeFlagManager.isLargeScreen(activity);
        boolean isLandscape = activity != null && activity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        if (isLarge && isLandscape) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams p1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            p1.rightMargin = (int) (4 * density);
            v1.setLayoutParams(p1);
            row.addView(v1);

            LinearLayout.LayoutParams p2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            p2.leftMargin = (int) (4 * density);
            v2.setLayoutParams(p2);
            row.addView(v2);

            content.addView(row);
        } else {
            content.addView(v1);
            content.addView(v2);
        }
    }

    private static int updateFilterVisibility(Activity activity, StorageScanner.SourceType src, Map<String, View> filterCards, LinearLayout container, float density) {
        if (filterCards == null || filterCards.isEmpty()) return 0;

        // Hide all initially
        for (View v : filterCards.values()) {
            if (v != null) v.setVisibility(View.GONE);
        }

        View v;

        // 1. Permanent Filters (Always visible on ALL sources including TRASH, matching user.js)
        if ((v = filterCards.get("dateInterval")) != null) v.setVisibility(View.VISIBLE);
        if ((v = filterCards.get("similarity")) != null) v.setVisibility(View.VISIBLE);
        if ((v = filterCards.get("duration")) != null) v.setVisibility(View.VISIBLE);
        if ((v = filterCards.get("type")) != null) v.setVisibility(View.VISIBLE);
        if ((v = filterCards.get("sortBySize")) != null) v.setVisibility(View.VISIBLE);

        // 2. Albums-only filter
        if (src == StorageScanner.SourceType.ALBUMS) {
            if ((v = filterCards.get("includeAlbums")) != null) v.setVisibility(View.VISIBLE);
        }

        // 3. Search-only filter
        if (src == StorageScanner.SourceType.SEARCH) {
            if ((v = filterCards.get("search")) != null) v.setVisibility(View.VISIBLE);
            if ((v = filterCards.get("favorite")) != null) v.setVisibility(View.VISIBLE);
        }

        // 4. Filters visible in Library, Search, and Favorites
        if (src == StorageScanner.SourceType.LIBRARY || src == StorageScanner.SourceType.SEARCH || src == StorageScanner.SourceType.FAVORITES) {
            if ((v = filterCards.get("owned")) != null) v.setVisibility(View.VISIBLE);
            if ((v = filterCards.get("uploadStatus")) != null) v.setVisibility(View.VISIBLE);
            if ((v = filterCards.get("archive")) != null) v.setVisibility(View.VISIBLE);
        }

        // 5. Library-only filter
        if (src == StorageScanner.SourceType.LIBRARY) {
            if ((v = filterCards.get("excludeFavorites")) != null) v.setVisibility(View.VISIBLE);
        }

        // 6. Metadata filters visible everywhere EXCEPT Trash
        if (src != StorageScanner.SourceType.TRASH) {
            if ((v = filterCards.get("quality")) != null) v.setVisibility(View.VISIBLE);
            if ((v = filterCards.get("size")) != null) v.setVisibility(View.VISIBLE);
            if ((v = filterCards.get("resolution")) != null) v.setVisibility(View.VISIBLE);
            if ((v = filterCards.get("location")) != null) v.setVisibility(View.VISIBLE);
            if ((v = filterCards.get("filename")) != null) v.setVisibility(View.VISIBLE);
            if ((v = filterCards.get("description")) != null) v.setVisibility(View.VISIBLE);
            if ((v = filterCards.get("space")) != null) v.setVisibility(View.VISIBLE);

            if (src != StorageScanner.SourceType.LOCKED) {
                if ((v = filterCards.get("excludeAlbums")) != null) v.setVisibility(View.VISIBLE);
            }
            if (src != StorageScanner.SourceType.SHARED) {
                if ((v = filterCards.get("excludeShared")) != null) v.setVisibility(View.VISIBLE);
            }
        }

        boolean isLarge = PhenotypeFlagManager.isLargeScreen(activity);
        boolean isLandscape = activity != null && activity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;

        if (container != null) {
            container.removeAllViews();
            List<View> visibleCards = new ArrayList<>();
            for (View card : filterCards.values()) {
                if (card != null && card.getVisibility() == View.VISIBLE) {
                    ViewGroup p = (ViewGroup) card.getParent();
                    if (p != null) p.removeView(card);
                    visibleCards.add(card);
                }
            }

            if (isLarge && isLandscape) {
                for (int i = 0; i < visibleCards.size(); i += 2) {
                    LinearLayout row = new LinearLayout(activity);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    row.setLayoutParams(rLp);

                    View c1 = visibleCards.get(i);
                    LinearLayout.LayoutParams c1Lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
                    c1Lp.rightMargin = (int) (3 * density);
                    c1Lp.bottomMargin = (int) (3.5f * density);
                    c1.setLayoutParams(c1Lp);
                    row.addView(c1);

                    if (i + 1 < visibleCards.size()) {
                        View c2 = visibleCards.get(i + 1);
                        LinearLayout.LayoutParams c2Lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
                        c2Lp.leftMargin = (int) (3 * density);
                        c2Lp.bottomMargin = (int) (3.5f * density);
                        c2.setLayoutParams(c2Lp);
                        row.addView(c2);
                    } else {
                        View spacer = new View(activity);
                        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(0, 0, 1.0f);
                        spLp.leftMargin = (int) (3 * density);
                        spacer.setLayoutParams(spLp);
                        row.addView(spacer);
                    }
                    container.addView(row);
                }
            } else {
                for (View card : visibleCards) {
                    LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    cLp.bottomMargin = (int) (6 * density);
                    card.setLayoutParams(cLp);
                    container.addView(card);
                }
            }
            return visibleCards.size();
        }

        int visibleCount = 0;
        for (View card : filterCards.values()) {
            if (card != null && card.getVisibility() == View.VISIBLE) {
                visibleCount++;
            }
        }
        return visibleCount;
    }

    public interface OnDateTimeSelectedListener {
        void onSelected(long epochMs);
    }

    private static LinearLayout createDateTimePickerRow(Activity activity, float density, Theme theme, String label, long initialEpochMs, OnDateTimeSelectedListener listener) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, (int) (4 * density), 0, (int) (8 * density));

        TextView tvLabel = new TextView(activity);
        tvLabel.setText(label);
        tvLabel.setTextSize(12f);
        tvLabel.setTypeface(null, Typeface.BOLD);
        tvLabel.setTextColor(theme.textPrimary);
        tvLabel.setPadding(0, 0, 0, (int) (4 * density));
        row.addView(tvLabel);

        LinearLayout pickerControls = new LinearLayout(activity);
        pickerControls.setOrientation(LinearLayout.HORIZONTAL);
        pickerControls.setGravity(Gravity.CENTER_VERTICAL);

        Calendar cal = Calendar.getInstance();
        if (initialEpochMs > 0) {
            cal.setTimeInMillis(initialEpochMs);
        }

        final long[] selectedTime = new long[]{initialEpochMs};

        SimpleDateFormat dFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat tFmt = new SimpleDateFormat("HH:mm", Locale.getDefault());

        TextView btnDate = new TextView(activity);
        btnDate.setText(initialEpochMs > 0 ? dFmt.format(new Date(initialEpochMs)) : "Select Date");
        btnDate.setTextSize(12.5f);
        btnDate.setTextColor(initialEpochMs > 0 ? theme.primary : theme.textSecondary);
        btnDate.setGravity(Gravity.CENTER);
        btnDate.setPadding((int) (12 * density), (int) (8 * density), (int) (12 * density), (int) (8 * density));
        btnDate.setBackground(createRoundedDrawable(theme.searchInputBg, 8 * density));
        LinearLayout.LayoutParams dateLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f);
        dateLp.rightMargin = (int) (6 * density);
        btnDate.setLayoutParams(dateLp);

        TextView btnTime = new TextView(activity);
        btnTime.setText(initialEpochMs > 0 ? tFmt.format(new Date(initialEpochMs)) : "Select Time");
        btnTime.setTextSize(12.5f);
        btnTime.setTextColor(initialEpochMs > 0 ? theme.primary : theme.textSecondary);
        btnTime.setGravity(Gravity.CENTER);
        btnTime.setPadding((int) (12 * density), (int) (8 * density), (int) (12 * density), (int) (8 * density));
        btnTime.setBackground(createRoundedDrawable(theme.searchInputBg, 8 * density));
        LinearLayout.LayoutParams timeLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        timeLp.rightMargin = (int) (6 * density);
        btnTime.setLayoutParams(timeLp);

        TextView btnClear = new TextView(activity);
        btnClear.setText("Clear");
        btnClear.setTextSize(11.5f);
        btnClear.setTextColor(theme.isDark ? 0xFFFFB4AB : 0xFFBA1A1A);
        btnClear.setGravity(Gravity.CENTER);
        btnClear.setPadding((int) (10 * density), (int) (8 * density), (int) (10 * density), (int) (8 * density));
        btnClear.setBackground(createRoundedDrawable(theme.surfaceContainer, 8 * density));

        btnDate.setOnClickListener(v -> {
            DatePickerDialog dpd = new DatePickerDialog(activity, (view, year, month, dayOfMonth) -> {
                cal.set(Calendar.YEAR, year);
                cal.set(Calendar.MONTH, month);
                cal.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                selectedTime[0] = cal.getTimeInMillis();
                btnDate.setText(dFmt.format(cal.getTime()));
                btnDate.setTextColor(theme.primary);
                listener.onSelected(selectedTime[0]);
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
            dpd.show();
        });

        btnTime.setOnClickListener(v -> {
            TimePickerDialog tpd = new TimePickerDialog(activity, (view, hourOfDay, minute) -> {
                cal.set(Calendar.HOUR_OF_DAY, hourOfDay);
                cal.set(Calendar.MINUTE, minute);
                cal.set(Calendar.SECOND, 0);
                selectedTime[0] = cal.getTimeInMillis();
                btnTime.setText(tFmt.format(cal.getTime()));
                btnTime.setTextColor(theme.primary);
                listener.onSelected(selectedTime[0]);
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true);
            tpd.show();
        });

        btnClear.setOnClickListener(v -> {
            selectedTime[0] = 0;
            btnDate.setText("Select Date");
            btnDate.setTextColor(theme.textSecondary);
            btnTime.setText("Select Time");
            btnTime.setTextColor(theme.textSecondary);
            listener.onSelected(0);
        });

        pickerControls.addView(btnDate);
        pickerControls.addView(btnTime);
        pickerControls.addView(btnClear);
        row.addView(pickerControls);
        return row;
    }

    public static long parseBytesInput(String s) {
        if (s == null) return 0;
        String str = s.trim().toUpperCase(Locale.ROOT).replace(",", "");
        if (str.isEmpty()) return 0;
        try {
            if (str.endsWith("GB") || str.endsWith("G")) {
                String num = str.replaceAll("[A-Z]", "").trim();
                return (long) (Double.parseDouble(num) * 1024L * 1024L * 1024L);
            } else if (str.endsWith("MB") || str.endsWith("M")) {
                String num = str.replaceAll("[A-Z]", "").trim();
                return (long) (Double.parseDouble(num) * 1024L * 1024L);
            } else if (str.endsWith("KB") || str.endsWith("K")) {
                String num = str.replaceAll("[A-Z]", "").trim();
                return (long) (Double.parseDouble(num) * 1024L);
            } else {
                return Long.parseLong(str);
            }
        } catch (Exception ignored) {
            return 0;
        }
    }

    private static EditText createFilterInput(Activity activity, float density, Theme theme, String hint) {
        EditText et = new EditText(activity);
        et.setHint(hint);
        et.setTextSize(13.5f);
        et.setTextColor(theme.textPrimary);
        et.setHintTextColor(theme.textSecondary);
        et.setBackground(createRoundedDrawable(theme.searchInputBg, 12 * density));
        int p = (int) (12 * density);
        et.setPadding(p, (int) (10 * density), p, (int) (10 * density));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (6 * density);
        et.setLayoutParams(lp);
        return et;
    }

    public interface OnRadioSelected {
        void onSelected(int index);
    }

    private static RadioGroup createRadioGroup(Activity activity, String[] labels, int defaultIdx, Theme theme, OnRadioSelected listener) {
        RadioGroup rg = new RadioGroup(activity);
        boolean isLarge = PhenotypeFlagManager.isLargeScreen(activity);
        boolean isLandscape = activity != null && activity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        float density = activity.getResources().getDisplayMetrics().density;

        if (isLarge && isLandscape) {
            rg.setOrientation(RadioGroup.HORIZONTAL);
            LinearLayout.LayoutParams rgLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rgLp.topMargin = (int) (4 * density);
            rgLp.bottomMargin = (int) (4 * density);
            rg.setLayoutParams(rgLp);

            int selectedId = -1;
            for (int i = 0; i < labels.length; i++) {
                RadioButton rb = new RadioButton(activity);
                int id = View.generateViewId();
                rb.setId(id);
                rb.setTag(i);
                rb.setText(labels[i]);
                rb.setTextSize(labels.length > 3 ? 10.5f : 11.5f);
                rb.setTypeface(null, Typeface.BOLD);
                rb.setGravity(Gravity.CENTER);
                rb.setButtonDrawable(new ColorDrawable(Color.TRANSPARENT));

                int padV = (int) (6.5f * density);
                int padH = (int) (4 * density);
                rb.setPadding(padH, padV, padH, padV);

                boolean isChecked = (i == defaultIdx);
                rb.setTextColor(isChecked ? theme.onPrimaryContainer : theme.textSecondary);
                rb.setBackground(createActionPillDrawable(isChecked ? theme.primaryContainer : theme.surfaceContainer, 10 * density));

                RadioGroup.LayoutParams rLp = new RadioGroup.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
                if (i > 0) rLp.leftMargin = (int) (4 * density);
                rb.setLayoutParams(rLp);

                rg.addView(rb);
                if (isChecked) {
                    selectedId = id;
                }
            }

            if (selectedId != -1) {
                rg.check(selectedId);
            }

            rg.setOnCheckedChangeListener((group, checkedId) -> {
                for (int c = 0; c < group.getChildCount(); c++) {
                    View child = group.getChildAt(c);
                    if (child instanceof RadioButton) {
                        boolean checked = (child.getId() == checkedId);
                        child.setBackground(createActionPillDrawable(checked ? theme.primaryContainer : theme.surfaceContainer, 10 * density));
                        ((RadioButton) child).setTextColor(checked ? theme.onPrimaryContainer : theme.textSecondary);
                    }
                }
                View v = group.findViewById(checkedId);
                if (v != null && v.getTag() instanceof Integer) {
                    listener.onSelected((Integer) v.getTag());
                }
            });
        } else {
            rg.setOrientation(RadioGroup.VERTICAL);
            int selectedId = -1;
            int padV = (int) (6 * density);
            for (int i = 0; i < labels.length; i++) {
                RadioButton rb = new RadioButton(activity);
                int id = View.generateViewId();
                rb.setId(id);
                rb.setTag(i);
                rb.setText(labels[i]);
                rb.setTextSize(13f);
                rb.setTextColor(theme.textPrimary);
                rb.setPadding(rb.getPaddingLeft(), padV, rb.getPaddingRight(), padV);
                rg.addView(rb);
                if (i == defaultIdx) {
                    selectedId = id;
                }
            }
            if (selectedId != -1) {
                rg.check(selectedId);
            }
            rg.setOnCheckedChangeListener((group, checkedId) -> {
                View v = group.findViewById(checkedId);
                if (v != null && v.getTag() instanceof Integer) {
                    int idx = (Integer) v.getTag();
                    listener.onSelected(idx);
                } else {
                    for (int i = 0; i < group.getChildCount(); i++) {
                        if (group.getChildAt(i).getId() == checkedId) {
                            listener.onSelected(i);
                            break;
                        }
                    }
                }
            });
        }
        return rg;
    }

    private static void showActionConfirmDialog(Activity activity, String msg, Runnable onConfirm, float density, Theme theme) {
        showActionConfirmDialog(activity, null, msg, "Confirm", onConfirm, density, theme);
    }

    private static void showActionConfirmDialog(Activity activity, String title, String msg, String confirmBtnText, Runnable onConfirm, float density, Theme theme) {
        Dialog d = new Dialog(activity);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(createRoundedDrawable(theme.surface, 20 * density));
        int p = (int) (20 * density);
        box.setPadding(p, p, p, (int) (14 * density));

        if (title != null && !title.isEmpty()) {
            TextView tvTitle = new TextView(activity);
            tvTitle.setText(title);
            tvTitle.setTextSize(16f);
            tvTitle.setTextColor(theme.textPrimary);
            tvTitle.setTypeface(null, Typeface.BOLD);
            tvTitle.setPadding(0, 0, 0, (int) (8 * density));
            box.addView(tvTitle);
        }

        TextView tv = new TextView(activity);
        tv.setText(msg);
        tv.setTextSize(13.5f);
        tv.setTextColor(title != null ? theme.textSecondary : theme.textPrimary);
        if (title == null) {
            tv.setTypeface(null, Typeface.BOLD);
        }
        tv.setLineSpacing(0, 1.15f);
        box.addView(tv);

        LinearLayout btnRow = new LinearLayout(activity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.END);
        btnRow.setPadding(0, (int) (16 * density), 0, 0);

        TextView btnCancel = new TextView(activity);
        btnCancel.setText("Cancel");
        btnCancel.setTextSize(13f);
        btnCancel.setTextColor(theme.primary);
        btnCancel.setPadding((int) (14 * density), (int) (8 * density), (int) (14 * density), (int) (8 * density));
        btnCancel.setBackground(createActionPillDrawable(theme.surfaceContainer, 14 * density));
        btnCancel.setOnClickListener(v -> d.dismiss());
        btnRow.addView(btnCancel);

        TextView btnOk = new TextView(activity);
        btnOk.setText(confirmBtnText != null ? confirmBtnText : "Confirm");
        btnOk.setTextSize(13f);
        btnOk.setTypeface(null, Typeface.BOLD);
        btnOk.setTextColor(theme.onPrimary);
        btnOk.setPadding((int) (16 * density), (int) (8 * density), (int) (16 * density), (int) (8 * density));
        btnOk.setBackground(createActionPillDrawable(theme.isDark ? 0xFFBA1A1A : 0xFFB3261E, 14 * density));
        LinearLayout.LayoutParams okLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        okLp.leftMargin = (int) (8 * density);
        btnOk.setLayoutParams(okLp);
        btnOk.setOnClickListener(v -> {
            d.dismiss();
            if (onConfirm != null) onConfirm.run();
        });
        btnRow.addView(btnOk);

        box.addView(btnRow);
        d.setContentView(box);
        d.show();

        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int screenWidth = activity.getResources().getDisplayMetrics().widthPixels;
            w.setLayout(Math.min((int) (screenWidth * 0.88f), (int) (400 * density)), ViewGroup.LayoutParams.WRAP_CONTENT);
            w.setGravity(Gravity.CENTER);
        }
    }

    private static String getItemKey(StorageScanner.MediaItem it) {
        if (it == null) return "";
        if (it.mediaKey != null && !it.mediaKey.isEmpty()) return it.mediaKey;
        if (it.filename != null && !it.filename.isEmpty()) return it.filename;
        return String.valueOf(it.dedupKey);
    }

    private static class DebounceWatcher implements TextWatcher {
        private final SimpleConsumer consumer;
        private final Runnable onDebounced;
        private Runnable pending;

        DebounceWatcher(SimpleConsumer consumer, Runnable onDebounced) {
            this.consumer = consumer;
            this.onDebounced = onDebounced;
        }

        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
            consumer.accept(s.toString());
            if (onDebounced != null) {
                if (pending != null) MAIN_HANDLER.removeCallbacks(pending);
                pending = onDebounced;
                MAIN_HANDLER.postDelayed(pending, 450);
            }
        }
        @Override public void afterTextChanged(Editable s) {}
    }

    private static class SimpleWatcher implements TextWatcher {
        private final SimpleConsumer consumer;
        SimpleWatcher(SimpleConsumer consumer) { this.consumer = consumer; }
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) { consumer.accept(s.toString()); }
        @Override public void afterTextChanged(Editable s) {}
    }

    private interface SimpleConsumer {
        void accept(String s);
    }

    private static GradientDrawable createRoundedDrawable(int color, float radiusPx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setCornerRadius(radiusPx);
        gd.setColor(color);
        return gd;
    }

    private static GradientDrawable createCardDrawable(boolean active, float density, Theme theme) {
        GradientDrawable gd = new GradientDrawable();
        gd.setCornerRadius(14 * density);
        gd.setColor(active ? theme.cardActive : theme.card);
        gd.setStroke(active ? (int) (2f * density) : (int) Math.max(1, density),
                active ? theme.cardBorderActive : theme.cardBorder);
        return gd;
    }

    private static Drawable createActionPillDrawable(int bgColor, float radiusPx) {
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(radiusPx);
        shape.setColor(bgColor);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            GradientDrawable mask = new GradientDrawable();
            mask.setCornerRadius(radiusPx);
            mask.setColor(Color.WHITE);
            ColorStateList rippleColor = ColorStateList.valueOf(0x22888888);
            return new RippleDrawable(rippleColor, shape, mask);
        }
        return shape;
    }

    private static View createHeaderIconButton(Activity activity, Drawable iconDrawable, int touchSizePx, int iconSizePx) {
        FrameLayout box = new FrameLayout(activity);
        box.setClickable(true);
        box.setFocusable(true);
        box.setTag("toolkit_no_avatar");
        box.setLayoutParams(new LinearLayout.LayoutParams(touchSizePx, touchSizePx));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            TypedValue outValue = new TypedValue();
            activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, outValue, true);
            box.setBackgroundResource(outValue.resourceId);
        }

        ImageView iv = new ImageView(activity);
        iv.setImageDrawable(iconDrawable);
        FrameLayout.LayoutParams ivLp = new FrameLayout.LayoutParams(iconSizePx, iconSizePx, Gravity.CENTER);
        iv.setLayoutParams(ivLp);
        box.addView(iv);
        return box;
    }

    private static View createHeaderIconButton(Activity activity, Drawable iconDrawable, int touchSizePx) {
        return createHeaderIconButton(activity, iconDrawable, touchSizePx, (int) (touchSizePx * 0.5f));
    }

    private static View createHeaderIconButton(Activity activity, int color, int touchSizePx) {
        return createHeaderIconButton(activity, new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CLOSE, color), touchSizePx, (int) (touchSizePx * 0.5f));
    }

    private static View createHeaderIconButton(Activity activity, String iconText, int color, int touchSizePx) {
        return createHeaderIconButton(activity, new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CLOSE, color), touchSizePx, (int) (touchSizePx * 0.5f));
    }

    @SuppressLint("MissingPermission")
    private static void authenticateLockedFolderAccess(Activity activity, Runnable onSuccess, Runnable onCancelled) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onCancelled != null) onCancelled.run();
            return;
        }

        try {
            KeyguardManager km = (KeyguardManager) activity.getSystemService(Context.KEYGUARD_SERVICE);
            if (km != null && !km.isDeviceSecure()) {
                if (onSuccess != null) onSuccess.run();
                return;
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                        .setTitle("Locked Folder")
                        .setDescription("Authenticate to view private media in Locked Folder");

                java.util.concurrent.Executor executor = r -> MAIN_HANDLER.post(r);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    builder.setAllowedAuthenticators(
                            android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG |
                            android.hardware.biometrics.BiometricManager.Authenticators.DEVICE_CREDENTIAL
                    );
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    builder.setDeviceCredentialAllowed(true);
                } else {
                    builder.setNegativeButton("Cancel", executor, (d, w) -> {
                        if (onCancelled != null) onCancelled.run();
                    });
                }

                CancellationSignal signal = new CancellationSignal();
                BiometricPrompt prompt = builder.build();
                prompt.authenticate(signal, executor, new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                        MAIN_HANDLER.post(() -> {
                            if (onSuccess != null) onSuccess.run();
                        });
                    }

                    @Override
                    public void onAuthenticationError(int errorCode, CharSequence errString) {
                        MAIN_HANDLER.post(() -> {
                            if (onCancelled != null) onCancelled.run();
                        });
                    }

                    @Override
                    public void onAuthenticationFailed() {
                        // Let biometric prompt handle retry on mismatches
                    }
                });
                return;
            }
        } catch (Throwable t) {
            Logger.printException(() -> "Biometric authentication error; keeping Locked Folder closed", t);
        }

        // Fail closed on Android < P or when biometric prompt cannot run on a secured device.
        if (onCancelled != null) onCancelled.run();
    }

    public interface CriteriaConsumer {
        void accept(StorageScanner.FilterCriteria criteria);
    }

    private static View buildQuickCleanPresets(Activity activity, float density, Theme theme,
                                               CriteriaConsumer onPresetSelected) {
        HorizontalScrollView hScroll = new HorizontalScrollView(activity);
        hScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hLp.topMargin = (int) (4 * density);
        hLp.bottomMargin = (int) (6 * density);
        hScroll.setLayoutParams(hLp);

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding((int) (2 * density), (int) (2 * density), (int) (2 * density), (int) (2 * density));

        final List<LinearLayout> presetCards = new ArrayList<>();
        final int[] activePresetIdx = new int[]{-1};

        final Runnable updatePresetStyles = () -> {
            for (int i = 0; i < presetCards.size(); i++) {
                LinearLayout pc = presetCards.get(i);
                boolean isSel = (i == activePresetIdx[0]);
                int bgFill = isSel ? theme.primary : theme.surfaceContainer;
                int strokeCol = isSel ? theme.primary : theme.cardBorder;
                int fg = isSel ? theme.onPrimary : theme.textPrimary;
                int subBg = isSel ? theme.cardActive : theme.card;
                int subFg = isSel ? theme.onPrimaryContainer : theme.textSecondary;
                pc.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                        bgFill, 0x225AE3CF, strokeCol, isSel ? (int) (2 * density) : (int) Math.max(1, density), 14 * density));
                if (pc.getChildCount() >= 3) {
                    if (pc.getChildAt(0) instanceof ImageView) {
                        ((ImageView) pc.getChildAt(0)).setColorFilter(isSel ? theme.onPrimary : theme.primary);
                    }
                    if (pc.getChildAt(1) instanceof TextView) {
                        ((TextView) pc.getChildAt(1)).setTextColor(fg);
                    }
                    if (pc.getChildAt(2) instanceof TextView) {
                        TextView tvS = (TextView) pc.getChildAt(2);
                        tvS.setTextColor(subFg);
                        tvS.setBackground(MorpheUiPrimitives.roundedDrawable(subBg, 8 * density));
                    }
                }
            }
        };

        // Preset 1: Burst & Duplicates
        presetCards.add((LinearLayout) createPresetCard(activity, MaterialVectorDrawable.TYPE_REFRESH, "Burst Duplicates", "0.80", density, theme, () -> {
            activePresetIdx[0] = 0;
            updatePresetStyles.run();
            StorageScanner.FilterCriteria c = new StorageScanner.FilterCriteria();
            c.source = StorageScanner.SourceType.LIBRARY;
            c.similarityThreshold = 0.80f;
            onPresetSelected.accept(c);
        }));

        // Preset 2: Old Screenshots
        presetCards.add((LinearLayout) createPresetCard(activity, MaterialVectorDrawable.TYPE_PHOTO, "Old Screenshots", "> 90d", density, theme, () -> {
            activePresetIdx[0] = 1;
            updatePresetStyles.run();
            StorageScanner.FilterCriteria c = new StorageScanner.FilterCriteria();
            c.source = StorageScanner.SourceType.LIBRARY;
            c.mediaType = "image";
            c.fileNameRegex = "(?i).*screenshot.*";
            c.higherBoundaryDate = System.currentTimeMillis() - (90L * 24 * 3600 * 1000);
            onPresetSelected.accept(c);
        }));

        // Preset 3: Heavy Videos
        presetCards.add((LinearLayout) createPresetCard(activity, MaterialVectorDrawable.TYPE_VIDEO, "Heavy Videos", "> 500 MB", density, theme, () -> {
            activePresetIdx[0] = 2;
            updatePresetStyles.run();
            StorageScanner.FilterCriteria c = new StorageScanner.FilterCriteria();
            c.source = StorageScanner.SourceType.LIBRARY;
            c.mediaType = "video";
            c.lowerBoundarySize = 500L * 1024 * 1024;
            onPresetSelected.accept(c);
        }));

        // Preset 4: Quota Hogs
        presetCards.add((LinearLayout) createPresetCard(activity, MaterialVectorDrawable.TYPE_SHIELD, "Quota Hogs", "Cloud", density, theme, () -> {
            activePresetIdx[0] = 3;
            updatePresetStyles.run();
            StorageScanner.FilterCriteria c = new StorageScanner.FilterCriteria();
            c.source = StorageScanner.SourceType.LIBRARY;
            c.space = StorageScanner.SpaceFilter.CONSUMING;
            c.quality = "original";
            onPresetSelected.accept(c);
        }));

        // Preset 5: Chat Media (Smart Batch lives cleanly in Step 4 Selection Toolbar)
        presetCards.add((LinearLayout) createPresetCard(activity, MaterialVectorDrawable.TYPE_FOLDER, "Chat Media", "WhatsApp", density, theme, () -> {
            activePresetIdx[0] = 4;
            updatePresetStyles.run();
            StorageScanner.FilterCriteria c = new StorageScanner.FilterCriteria();
            c.source = StorageScanner.SourceType.LIBRARY;
            c.fileNameRegex = "(?i).*(IMG-WA|VID-WA|WhatsApp|Telegram).*";
            onPresetSelected.accept(c);
        }));

        for (LinearLayout pc : presetCards) {
            row.addView(pc);
        }
        updatePresetStyles.run();

        hScroll.addView(row);
        return hScroll;
    }

    private static View createPresetCard(Activity activity, int iconType, String title, String subtitle,
                                         float density, Theme theme, Runnable onClick) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setMinimumHeight((int) (40 * density));
        int padH = (int) (12 * density);
        int padV = (int) (8 * density);
        card.setPadding(padH, padV, padH, padV);

        boolean highlight = "Smart Batch".equals(title);
        int bgFill = highlight ? theme.primaryContainer : theme.surfaceContainer;
        int strokeCol = highlight ? theme.cardBorderActive : theme.cardBorder;
        int fg = highlight ? theme.onPrimaryContainer : theme.textPrimary;
        int iconTint = highlight ? theme.onPrimaryContainer : theme.primary;
        card.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                bgFill, 0x225AE3CF, strokeCol, (int) Math.max(1, density), 14 * density));

        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cLp.rightMargin = (int) (8 * density);
        card.setLayoutParams(cLp);

        ImageView ivIcon = new ImageView(activity);
        ivIcon.setImageDrawable(new MaterialVectorDrawable(iconType, iconTint));
        int icSize = (int) (16 * density);
        LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(icSize, icSize);
        icLp.rightMargin = (int) (7 * density);
        ivIcon.setLayoutParams(icLp);
        card.addView(ivIcon);

        TextView tvTitle = new TextView(activity);
        tvTitle.setText(title);
        tvTitle.setTextSize(12.5f);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvTitle.setTextColor(fg);
        card.addView(tvTitle);

        TextView tvSub = new TextView(activity);
        tvSub.setText(subtitle);
        tvSub.setTextSize(10.5f);
        tvSub.setTypeface(null, Typeface.BOLD);
        tvSub.setTextColor(highlight ? theme.onPrimaryContainer : theme.textSecondary);
        tvSub.setPadding((int) (6 * density), (int) (2 * density), (int) (6 * density), (int) (2 * density));
        tvSub.setBackground(MorpheUiPrimitives.roundedDrawable(highlight ? theme.surfaceContainer : theme.card, 8 * density));
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.leftMargin = (int) (6 * density);
        tvSub.setLayoutParams(sLp);
        card.addView(tvSub);

        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> onClick.run());
        return card;
    }

    private static View buildStorageBreakdownBar(Activity activity, float density, Theme theme,
                                                 StorageScanner.StorageBreakdown b,
                                                 CriteriaConsumer onFilterTrigger) {
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        int cPad = (int) (14 * density);
        container.setPadding(cPad, cPad, cPad, (int) (10 * density));
        container.setBackground(MorpheUiPrimitives.outlinedDrawable(
                theme.headerCardBg, theme.cardBorder, (int) Math.max(1, density), 16 * density));
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cLp.topMargin = (int) (2 * density);
        cLp.bottomMargin = (int) (10 * density);
        container.setLayoutParams(cLp);

        // Multi-segment proportional bar
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackground(createRoundedDrawable(theme.card, 5 * density));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            bar.setClipToOutline(true);
        }
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (8 * density));
        bLp.bottomMargin = (int) (10 * density);
        bar.setLayoutParams(bLp);

        long total = Math.max(1, b.totalBytes);

        int colPhoto = 0xFF4C8DF6;      // Material Blue
        int colVideo = 0xFFA87FFB;      // Material Purple
        int colScreenshot = 0xFFFFB74D; // Material Orange
        int colOther = 0xFF26A69A;      // Material Teal

        if (b.photoBytes > 0) {
            View vPhoto = new View(activity);
            vPhoto.setBackgroundColor(colPhoto);
            bar.addView(vPhoto, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, (float) b.photoBytes / total));
        }

        if (b.videoBytes > 0) {
            View vVideo = new View(activity);
            vVideo.setBackgroundColor(colVideo);
            bar.addView(vVideo, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, (float) b.videoBytes / total));
        }

        if (b.screenshotBytes > 0) {
            View vScreen = new View(activity);
            vScreen.setBackgroundColor(colScreenshot);
            bar.addView(vScreen, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, (float) b.screenshotBytes / total));
        }

        long otherBytes = Math.max(0, b.totalBytes - (b.photoBytes + b.videoBytes + b.screenshotBytes));
        if (otherBytes > 0) {
            View vOther = new View(activity);
            vOther.setBackgroundColor(colOther);
            bar.addView(vOther, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, (float) otherBytes / total));
        }

        container.addView(bar);

        // Cloud + local free storage headline
        TextView tvCloudTotals = new TextView(activity);
        long deviceFree = getFreeDeviceBytes();
        tvCloudTotals.setText("Cloud Total: " + StorageScanner.formatBytes(b.totalBytes)
                + "  •  Quota: " + StorageScanner.formatBytes(b.quotaBytes)
                + "  •  Free: " + StorageScanner.formatBytes(b.freeBytes)
                + (deviceFree > 0L ? "\nDevice Free: " + StorageScanner.formatBytes(deviceFree) : ""));
        tvCloudTotals.setTextSize(12f);
        tvCloudTotals.setLineSpacing(2 * density, 1.15f);
        tvCloudTotals.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvCloudTotals.setTextColor(theme.textPrimary);
        LinearLayout.LayoutParams ctLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ctLp.bottomMargin = (int) (8 * density);
        tvCloudTotals.setLayoutParams(ctLp);
        container.addView(tvCloudTotals);

        // Read-only Storage telemetry legend (filtering lives cleanly in Quick Presets & Step 2)
        HorizontalScrollView hLegend = new HorizontalScrollView(activity);
        hLegend.setHorizontalScrollBarEnabled(false);
        LinearLayout legendRow = new LinearLayout(activity);
        legendRow.setOrientation(LinearLayout.HORIZONTAL);

        if (b.photoBytes > 0) {
            legendRow.addView(createLegendItem(activity, MaterialVectorDrawable.TYPE_PHOTO,
                    "Photos: " + StorageScanner.formatBytes(b.photoBytes), colPhoto, density, theme));
        }

        if (b.videoBytes > 0) {
            legendRow.addView(createLegendItem(activity, MaterialVectorDrawable.TYPE_VIDEO,
                    "Videos: " + StorageScanner.formatBytes(b.videoBytes), colVideo, density, theme));
        }

        if (b.screenshotBytes > 0) {
            legendRow.addView(createLegendItem(activity, MaterialVectorDrawable.TYPE_PHOTO,
                    "Screenshots: " + StorageScanner.formatBytes(b.screenshotBytes), colScreenshot, density, theme));
        }

        hLegend.addView(legendRow);
        container.addView(hLegend);
        return container;
    }

    private static View createLegendItem(Activity activity, int iconType, String label, int dotColor,
                                         float density, Theme theme) {
        TextView tv = new TextView(activity);
        tv.setText(label);
        tv.setTextSize(11.5f);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setTextColor(theme.textPrimary);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding((int) (10 * density), (int) (5 * density), (int) (10 * density), (int) (5 * density));
        tv.setBackground(MorpheUiPrimitives.outlinedDrawable(theme.card, dotColor, (int) Math.max(1, density), 10 * density));
        MaterialVectorDrawable icon = new MaterialVectorDrawable(iconType, dotColor);
        icon.setBounds(0, 0, (int) (13 * density), (int) (13 * density));
        tv.setCompoundDrawables(icon, null, null, null);
        tv.setCompoundDrawablePadding((int) (6 * density));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = (int) (8 * density);
        tv.setLayoutParams(lp);
        return tv;
    }
}
