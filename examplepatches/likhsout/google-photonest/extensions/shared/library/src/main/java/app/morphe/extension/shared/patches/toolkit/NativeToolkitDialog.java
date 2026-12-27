package app.morphe.extension.shared.patches.toolkit;

import android.annotation.SuppressLint;
import android.app.*;
import android.content.*;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.hardware.biometrics.*;
import android.media.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.text.*;
import android.util.*;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.lang.reflect.*;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.patches.LocalCreationDownloader;
import app.morphe.extension.shared.patches.PhenotypeFlagManager;
import app.morphe.extension.shared.patches.toolkit.similarity.DuplicateFinder;
import app.morphe.extension.shared.requests.*;
import app.morphe.extension.shared.settings.MorpheSettingsScreen;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.MaterialVectorDrawable;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

import static app.morphe.extension.shared.settings.MorpheUiPrimitives.*;

/**
 * Native Google Photos Toolkit Dialog.
 * Step 1: Source (7) -> Step 2: Filters (21 + dHash similarity) -> Step 3: Actions (16) -> Step 4: Results.
 */
public class NativeToolkitDialog {

    private static ExecutorService newNamedPool(String prefix, int prioOffset) {
        return Executors.newFixedThreadPool(4, new ThreadFactory() {
            private final AtomicInteger seq = new AtomicInteger(1);
            @Override public Thread newThread(Runnable r) {
                Thread t = new Thread(r, prefix + seq.getAndIncrement());
                t.setPriority(Thread.NORM_PRIORITY - prioOffset);
                return t;
            }
        });
    }

    private static final ExecutorService THREAD_POOL = newNamedPool("ToolkitWorker-", 1);
    private static final ExecutorService THUMB_POOL = newNamedPool("ToolkitThumb-", 2);
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final int MAX_CACHE_BYTES = (int) Math.min(25L * 1024 * 1024, Runtime.getRuntime().maxMemory() / 8);
    private static final LruCache<String, Bitmap> THUMB_CACHE = new LruCache<String, Bitmap>(MAX_CACHE_BYTES) {
        @Override protected int sizeOf(String k, Bitmap b) { return b != null ? b.getByteCount() : 0; }
    };
    private static final int PAGE_SIZE_GRID = 48, PAGE_SIZE_LIST = 30;

    public static void clearCache() { THUMB_CACHE.evictAll(); }
    private static String fmt(String pattern, long ts) { return new SimpleDateFormat(pattern, Locale.getDefault()).format(new Date(ts)); }
    private static String formatDate(long ts) { return fmt("MMM d, yyyy • h:mm a", ts); }
    private static String formatFileTimestamp() { return new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()); }

    private static StorageScanner.AccountInfo currentAccount = null;
    private static StorageScanner.FilterCriteria currentCriteria = new StorageScanner.FilterCriteria();
    private static List<StorageScanner.MediaItem> allQueriedItems = new ArrayList<>();
    private static List<StorageScanner.AlbumInfo> availableAlbums = new ArrayList<>();
    private static final AtomicInteger sScanSequence = new AtomicInteger(0);
    private static Runnable sRepopulateAlbumCardsRunnable = null;
    /** Album to tick when the dialog next opens; consumed by that open. */
    private static volatile String sPresetAlbumKey = null;
    private static volatile boolean sLockedFolderAuthenticated = false;
    private static SortOrder currentSortOrder = SortOrder.DATE_DESC;
    private static ProgressBar sProgressBar = null;
    private static TextView sTvProgressInfo = null;
    private static volatile Method sGlideWithMethod = null;
    private static volatile boolean sGlideResolved = false, sLoggedGlideStrategy = false;

    public enum SortOrder {
        DATE_DESC("Date (Newest first)", "Newest"), DATE_ASC("Date (Oldest first)", "Oldest"),
        SIZE_DESC("File Size (Largest first)", "Largest"), SIZE_ASC("File Size (Smallest first)", "Smallest"),
        QUOTA_DESC("Cloud Quota Impact", "Quota"), NAME_ASC("File Name (A → Z)", "Name");
        public final String fullLabel, shortLabel;
        SortOrder(String fullLabel, String shortLabel) { this.fullLabel = fullLabel; this.shortLabel = shortLabel; }
    }

    public interface ItemsProvider { List<StorageScanner.MediaItem> get(); }
    public interface FilterStateProvider { String getActiveLabel(); }
    public interface CardContentBuilder { void build(LinearLayout content, Runnable updateBadge); }
    public interface OnDateTimeSelectedListener { void onSelected(long epochMs); }
    public interface OnRadioSelected { void onSelected(int index); }
    public interface CriteriaConsumer { void accept(StorageScanner.FilterCriteria criteria); }
    private interface OnIndexSelectedListener { void onSelected(int index); }
    private interface SimpleConsumer { void accept(String s); }

    /**
     * Opens the Toolkit on the Albums source with one album already ticked, so its items are
     * listed straight away. {@code albumKey} is the album's key as {@link StorageScanner#getAvailableAlbums}
     * reports it; an empty key opens the Toolkit as usual.
     */
    public static void showForAlbum(Activity activity, String albumKey) {
        open(activity, albumKey != null && !albumKey.trim().isEmpty() ? albumKey.trim() : null);
    }

    public static void show(Activity activity) { open(activity, null); }

    private static void open(Activity activity, String presetAlbumKey) {
        // Set on every open, so a preset from an open that never reached the screen cannot leak into the next one.
        sPresetAlbumKey = presetAlbumKey;
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        activity.runOnUiThread(() -> {
            try { showDialogInternal(activity); }
            catch (Throwable t) {
                Logger.printException(() -> "Error showing NativeToolkitDialog", t);
                toast(activity, "Error opening Toolkit: " + t.getMessage(), true);
            }
        });
    }

    private static boolean isLargeLand(Activity a) {
        return PhenotypeFlagManager.isLargeScreen(a) && a != null
                && a.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
    }

    private static final String[][][] ACTION_GROUPS = {
        {{"__HEADER__", "Export & Space Recovery"}, {"safeOffload", "Safe Offload (Free Cloud Space)", String.valueOf(MaterialVectorDrawable.TYPE_CLOUD)}, {"exportDcim", "Export to DCIM", String.valueOf(MaterialVectorDrawable.TYPE_DOWNLOAD)}, {"stampFolder", "Stamp Folder", String.valueOf(MaterialVectorDrawable.TYPE_TAG)}, {"offloadFolder", "Offload Folder", String.valueOf(MaterialVectorDrawable.TYPE_STORAGE)}, {"localClean", "Safe Local Clean", String.valueOf(MaterialVectorDrawable.TYPE_SHIELD)}, {"exportMetadata", "Export Metadata (CSV)", String.valueOf(MaterialVectorDrawable.TYPE_EXPORT)}},
        {{"__HEADER__", "Organize & Curate"}, {"toNewAlbum", "New Album", String.valueOf(MaterialVectorDrawable.TYPE_ADD)}, {"toExistingAlbum", "Add to Album", String.valueOf(MaterialVectorDrawable.TYPE_FOLDER)}, {"removeFromAlbum", "Remove from Album", String.valueOf(MaterialVectorDrawable.TYPE_COLLAPSE)}, {"setDateFromFilename", "Date from Name", String.valueOf(MaterialVectorDrawable.TYPE_CALENDAR)}, {"toFavorite", "Favorite", String.valueOf(MaterialVectorDrawable.TYPE_STAR)}, {"unFavorite", "Un-Favorite", String.valueOf(MaterialVectorDrawable.TYPE_STAR)}, {"toArchive", "Archive", String.valueOf(MaterialVectorDrawable.TYPE_ARCHIVE)}, {"unArchive", "Un-Archive", String.valueOf(MaterialVectorDrawable.TYPE_EXPAND)}},
        {{"__HEADER__", "Privacy & Trash"}, {"lock", "Move to Locker", String.valueOf(MaterialVectorDrawable.TYPE_LOCK)}, {"unLock", "Unlock", String.valueOf(MaterialVectorDrawable.TYPE_LOCK)}, {"toTrash", "Trash", String.valueOf(MaterialVectorDrawable.TYPE_DELETE)}, {"restoreTrash", "Restore", String.valueOf(MaterialVectorDrawable.TYPE_REFRESH)}}
    };

    private static final String[][][] TABLET_ACTION_ROWS = {
        {{"toNewAlbum", "New Album", String.valueOf(MaterialVectorDrawable.TYPE_ADD)}, {"toExistingAlbum", "Add to Album", String.valueOf(MaterialVectorDrawable.TYPE_FOLDER)}, {"removeFromAlbum", "Remove Album", String.valueOf(MaterialVectorDrawable.TYPE_COLLAPSE)}, {"setDateFromFilename", "Date Name", String.valueOf(MaterialVectorDrawable.TYPE_CALENDAR)}, {"toArchive", "Archive", String.valueOf(MaterialVectorDrawable.TYPE_ARCHIVE)}, {"unArchive", "Un-Archive", String.valueOf(MaterialVectorDrawable.TYPE_EXPAND)}, {"toFavorite", "Favorite", String.valueOf(MaterialVectorDrawable.TYPE_STAR)}, {"localClean", "Local Clean", String.valueOf(MaterialVectorDrawable.TYPE_SHIELD)}},
        {{"unFavorite", "Un-Favorite", String.valueOf(MaterialVectorDrawable.TYPE_STAR)}, {"lock", "To Locker", String.valueOf(MaterialVectorDrawable.TYPE_LOCK)}, {"unLock", "Unlock", String.valueOf(MaterialVectorDrawable.TYPE_LOCK)}, {"toTrash", "Trash", String.valueOf(MaterialVectorDrawable.TYPE_DELETE)}, {"restoreTrash", "Restore", String.valueOf(MaterialVectorDrawable.TYPE_REFRESH)}, {"exportDcim", "Export DCIM", String.valueOf(MaterialVectorDrawable.TYPE_DOWNLOAD)}, {"safeOffload", "Safe Offload", String.valueOf(MaterialVectorDrawable.TYPE_SHIELD)}, {"exportMetadata", "Export CSV", String.valueOf(MaterialVectorDrawable.TYPE_EXPORT)}}
    };

    private static final class ToolkitSessionUi {
        final TextView tvScanButtonLabel, tvResultsStatus;
        final LinearLayout resultsListContainer;
        final Map<String, TextView> actionButtonsMap = new HashMap<>();
        final Set<String> selectedMediaKeys = new HashSet<>();
        final boolean[] isGridViewRef = {true};
        final int[] currentPageRef = {0};
        final Runnable[] runScanRef = new Runnable[1], updateSelectionSummaryRef = new Runnable[1],
                updateChipsAndBadgeRef = new Runnable[1], onRefreshRef = new Runnable[1];
        final TextView[] btnSelectDuplicatesRef = new TextView[1], btnKeepRuleRef = new TextView[1];
        final DuplicateFinder.KeepRule[] activeKeepRuleRef;

        ToolkitSessionUi(Activity activity) {
            tvScanButtonLabel = new TextView(activity);
            tvResultsStatus = new TextView(activity);
            resultsListContainer = col(activity);
            DuplicateFinder.ScanState last = DuplicateFinder.getLastScanState();
            activeKeepRuleRef = new DuplicateFinder.KeepRule[]{last != null ? last.keepRule : DuplicateFinder.KeepRule.BEST_QUALITY};
        }

        List<StorageScanner.MediaItem> getSelectedItems() {
            List<StorageScanner.MediaItem> list = new ArrayList<>();
            for (StorageScanner.MediaItem it : allQueriedItems) if (selectedMediaKeys.contains(getItemKey(it))) list.add(it);
            return list;
        }
    }

    /** Computes [totalActual, consuming, totalQuota, freeCount, totalFree, selCount, selBytes, selQuota, dupCount, maxCluster]. */
    private static long[] computeStats(Set<String> selectedKeys) {
        long[] st = new long[10];
        for (StorageScanner.MediaItem it : allQueriedItems) {
            long b = it.sizeBytes > 0 ? it.sizeBytes : it.quotaBytes;
            st[0] += b;
            if (it.quotaBytes > 0) { st[1]++; st[2] += it.quotaBytes; } else { st[3]++; st[4] += b; }
            if (selectedKeys != null && selectedKeys.contains(getItemKey(it))) {
                st[5]++; st[6] += b;
                if (it.quotaBytes > 0) st[7] += it.quotaBytes;
            }
            if (it.isDuplicate) st[8]++;
            if (it.clusterId > st[9]) st[9] = it.clusterId;
        }
        return st;
    }

    private static View spacer(Context c) {
        View v = new View(c);
        v.setLayoutParams(lp(0, 0, 1f));
        return v;
    }

    private static TextView smallPill(Activity a, float d, Theme theme, String label, int bg, int fg, int stroke, float radDp,
                                      float sp, int minHDp, int padHDp, int padVDp, Runnable onClick) {
        TextView btn = pillButton(a, d, theme, label, bg, fg, stroke, radDp, onClick);
        btn.setTextSize(sp);
        btn.setMinimumHeight(minHDp > 0 ? dp(d, minHDp) : 0);
        pad(btn, dp(d, padHDp), dp(d, padVDp));
        return btn;
    }

    private static void bindSortClick(Activity a, TextView btnSort, float d, Theme theme, ToolkitSessionUi ui) {
        clickable(btnSort, () -> showSortPickerDialog(a, () -> {
            btnSort.setText(currentSortOrder.shortLabel);
            sortMediaItems(allQueriedItems, currentSortOrder);
            ui.currentPageRef[0] = 0;
            reRenderPage(a, d, theme, ui);
        }, d, theme));
    }

    private static void bindViewClick(Activity a, TextView btnView, float d, Theme theme, ToolkitSessionUi ui, boolean withIcon) {
        clickable(btnView, () -> {
            ui.isGridViewRef[0] = !ui.isGridViewRef[0];
            btnView.setText(withIcon ? "" : (ui.isGridViewRef[0] ? "Grid" : "List"));
            btnView.setContentDescription(ui.isGridViewRef[0] ? "Grid view" : "List view");
            if (withIcon) setLeftIcon(btnView, ui.isGridViewRef[0] ? MaterialVectorDrawable.TYPE_GRID : MaterialVectorDrawable.TYPE_LIST, theme.onPrimaryContainer, d, 14, 5);
            reRenderPage(a, d, theme, ui);
        });
    }

    private static void showDialogInternal(Activity activity) {
        float d = activity.getResources().getDisplayMetrics().density;
        Theme theme = Theme.get(activity);
        currentCriteria = new StorageScanner.FilterCriteria();
        String presetAlbum = sPresetAlbumKey;
        sPresetAlbumKey = null;
        if (presetAlbum != null) {
            currentCriteria.source = StorageScanner.SourceType.ALBUMS;
            currentCriteria.albumsInclude.add(presetAlbum);
        }
        currentSortOrder = SortOrder.DATE_DESC;
        allQueriedItems.clear();
        availableAlbums.clear();

        boolean isLarge = PhenotypeFlagManager.isLargeScreen(activity);
        Dialog dialog = isLarge ? new Dialog(activity) : new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        int statusBarH = resolveFallbackStatusBarHeight(activity, d);
        Window win = dialog.getWindow();
        if (win != null && !isLarge) {
            applyWindowChrome(win, theme);
            win.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        }

        LinearLayout root = col(activity);
        root.setLayoutParams(lp(MATCH, MATCH));
        root.setTag("no_avatar");
        if (isLarge) {
            root.setBackground(roundedDrawable(theme.surface, 28 * d));
            clipToRoundedRect(root, 28 * d);
        } else {
            root.setBackgroundColor(theme.surface);
        }

        if (currentAccount == null) currentAccount = StorageScanner.getActiveAccount(activity);
        if (currentAccount != null) StorageScanner.ensureArchiveConsistency(currentAccount);
        reloadAlbumsAsync();

        ToolkitSessionUi ui = new ToolkitSessionUi(activity);
        int tbPad = dp(d, 16), tbPadV = dp(d, 8);
        LinearLayout topBar = buildTopBar(activity, dialog, d, theme, isLarge, statusBarH, tbPad, tbPadV, ui);
        root.addView(topBar);

        FrameLayout hubSlot = new FrameLayout(activity);
        hubSlot.setLayoutParams(margins(lp(MATCH, WRAP), tbPad, dp(d, 2), tbPad, dp(d, 10)));
        root.addView(hubSlot);

        Runnable syncHub = () -> {
            ExportSessionLedger.SessionSnapshot snap = MediaExportEngine.getInstance(activity).getSnapshot();
            int rem = snap.pendingCount + snap.activeCount;
            boolean paused = snap.state == ExportSessionLedger.SessionState.PAUSED && rem > 0;
            boolean active = (snap.state == ExportSessionLedger.SessionState.RUNNING || paused) && rem > 0;
            hubSlot.removeAllViews();
            hubSlot.addView(buildHubSwitcher(activity, d, theme, HUB_TOOLKIT, active ? rem : 0, paused,
                    () -> { dialog.dismiss(); MorpheSettingsScreen.show(activity); },
                    null,
                    () -> { dialog.dismiss(); ExportQueueDialog.show(activity, d, theme); }));
        };
        syncHub.run();
        addDivider(activity, root, d, theme, false);

        Runnable renderCur = () -> renderSummaryAndResults(activity, d, theme, ui);
        ui.runScanRef[0] = () -> executeScanAsync(activity, ui, renderCur);

        ScrollView[] mainScrollRef = new ScrollView[1];
        MediaExportEngine.EngineListener[] bannerListenerRef = new MediaExportEngine.EngineListener[1];

        if (isLargeLand(activity)) {
            buildTabletStudioLayout(activity, root, d, theme, ui);
        } else {
            LinearLayout[] panes = createPhoneOrPortraitPanes(activity, root, mainScrollRef, d, theme, isLarge, tbPad);
            LinearLayout leftPane = panes[0], rightPane = panes[1];
            Runnable[] collapseFiltersRef = new Runnable[1];
            CriteriaConsumer applyPreset = preset -> {
                currentCriteria = preset;
                ui.selectedMediaKeys.clear();
                if (ui.updateSelectionSummaryRef[0] != null) ui.updateSelectionSummaryRef[0].run();
                if (!isLarge && collapseFiltersRef[0] != null) collapseFiltersRef[0].run();
                if (ui.updateChipsAndBadgeRef[0] != null) ui.updateChipsAndBadgeRef[0].run();
                if (ui.runScanRef[0] != null) ui.runScanRef[0].run();
            };
            bannerListenerRef[0] = attachExportBanner(activity, leftPane, d, theme, syncHub);
            TextView tvPresets = tv(activity, "Quick presets", 11.5f, theme.textSecondary, true);
            tvPresets.setPadding(dp(d, 2), dp(d, 10), 0, dp(d, 2)); leftPane.addView(tvPresets);
            leftPane.addView(buildQuickCleanPresets(activity, d, theme, applyPreset));
            LinearLayout storageContainer = col(activity);
            leftPane.addView(storageContainer);
            loadStorageBreakdownAsync(activity, d, theme, storageContainer);
            buildPhoneStepSections(activity, leftPane, rightPane, d, theme, isLarge, collapseFiltersRef, ui, renderCur);
        }

        if (!isLarge) applyEdgeToEdgeInsets(root, topBar, mainScrollRef[0], tbPad, tbPadV, dp(d, 20), statusBarH);
        dialog.setContentView(root);
        dialog.setOnDismissListener(dlg -> {
            if (bannerListenerRef[0] != null) MediaExportEngine.getInstance(activity).removeListener(bannerListenerRef[0]);
            if (PhenotypeFlagManager.getCurrentOpenDialog() == dialog) PhenotypeFlagManager.setCurrentOpenDialog(null);
            sProgressBar = null; sTvProgressInfo = null;
            allQueriedItems.clear(); availableAlbums.clear();
            sRepopulateAlbumCardsRunnable = null;
            currentCriteria = new StorageScanner.FilterCriteria();
            clearCache();
            sLockedFolderAuthenticated = false;
        });
        dialog.show();
        PhenotypeFlagManager.setCurrentOpenDialog(dialog);
        PhenotypeFlagManager.updateDockTabState(activity, PhenotypeFlagManager.DOCK_TAB_TOOLKIT);
        if (isLarge) PhenotypeFlagManager.applyAdaptiveDialogBounds(dialog, activity);
        else if (win != null) { win.setLayout(MATCH, MATCH); win.setGravity(Gravity.CENTER); }

        DuplicateFinder.ScanState savedDup = DuplicateFinder.getLastScanState();
        if (savedDup != null && !savedDup.clusters.isEmpty() && (currentAccount == null || currentAccount.accountId == savedDup.accountId)) {
            currentCriteria.similarityThreshold = savedDup.threshold;
            currentCriteria.compareLimit = savedDup.compareLimit;
            ui.activeKeepRuleRef[0] = savedDup.keepRule;
            allQueriedItems = DuplicateFinder.applyKeepRule(savedDup.clusters, ui.activeKeepRuleRef[0]);
            selectAllDuplicates(ui.selectedMediaKeys);
            if (sProgressBar != null) sProgressBar.setVisibility(View.GONE);
            renderCur.run();
        } else if (ui.runScanRef[0] != null) ui.runScanRef[0].run();
    }

    private static void selectAllDuplicates(Set<String> keys) {
        keys.clear();
        for (StorageScanner.MediaItem it : allQueriedItems) if (it.isDuplicate) keys.add(getItemKey(it));
    }

    private static void reloadAlbumsAsync() {
        THREAD_POOL.execute(() -> {
            if (currentAccount != null) {
                availableAlbums = StorageScanner.getAvailableAlbums(currentAccount);
                if (sRepopulateAlbumCardsRunnable != null) sRepopulateAlbumCardsRunnable.run();
            }
        });
    }

    private static LinearLayout buildTopBar(Activity activity, Dialog dialog, float d, Theme theme, boolean isLarge,
                                            int statusH, int tbPad, int tbPadV, ToolkitSessionUi ui) {
        LinearLayout topBar = row(activity, Gravity.CENTER_VERTICAL);
        topBar.setPadding(tbPad, isLarge ? tbPadV : statusH + tbPadV, tbPad, tbPadV);
        if (!isLarge) {
            Drawable back = PhenotypeFlagManager.getStockDrawable(activity, "quantum_gm_ic_arrow_back_vd_theme_24", theme.textPrimary);
            if (back == null) back = new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_ARROW_BACK, theme.textPrimary);
            View b = createHeaderIconButton(activity, back, d, theme, "Navigate back", dialog::dismiss);
            margins(b, dp(d, -8), 0, dp(d, 4), 0);
            topBar.addView(b);
        } else {
            topBar.addView(margins(iconWell(activity, d,
                    new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_TOOLKIT, theme.primary), theme.surfaceContainer, 10f, 34, 20), 0, 0, dp(d, 10), 0));
        }
        LinearLayout titleCol = col(activity);
        titleCol.setLayoutParams(lp(0, WRAP, 1f));
        TextView tvTitle = tv(activity, "Google Photos Toolkit", 18f, theme.textPrimary, true);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        titleCol.addView(tvTitle);
        TextView tvAccount = tv(activity, currentAccount != null ? currentAccount.accountName : "No account", 12f, theme.textSecondary, false);
        singleLine(tvAccount); tvAccount.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        titleCol.addView(tvAccount);
        topBar.addView(titleCol);
        topBar.addView(createHeaderIconButton(activity,
                new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_REFRESH, theme.textSecondary),
                d, theme, "Refresh toolkit", () -> {
                    if (ui.onRefreshRef[0] != null) ui.onRefreshRef[0].run();
                    toast(activity, "Toolkit refreshed");
                }));
        if (isLarge) {
            topBar.addView(createHeaderIconButton(activity,
                    new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CLOSE, theme.textSecondary), d, theme, "Close toolkit", dialog::dismiss));
        }
        return topBar;
    }

    private static void addDivider(Activity a, LinearLayout p, float d, Theme t, boolean vertical) {
        View v = new View(a); v.setBackgroundColor(t.outline);
        int px = Math.max(1, dp(d, 1));
        v.setLayoutParams(vertical ? lp(px, MATCH) : lp(MATCH, px));
        p.addView(v);
    }

    private static ScrollView makeScrollPane(Activity a, LinearLayout paneOut, int pL, int pT, int pR, int pB, ViewGroup.LayoutParams lpParams) {
        ScrollView sv = new ScrollView(a);
        sv.setLayoutParams(lpParams);
        sv.setPadding(pL, pT, pR, pB);
        sv.setClipToPadding(false);
        paneOut.setLayoutParams(new FrameLayout.LayoutParams(MATCH, WRAP));
        sv.addView(paneOut);
        return sv;
    }

    private static LinearLayout[] createPhoneOrPortraitPanes(Activity a, LinearLayout root, ScrollView[] mainScrollRef,
                                                             float d, Theme theme, boolean isLarge, int tbPad) {
        if (isLarge) {
            LinearLayout dual = row(a); dual.setLayoutParams(lp(MATCH, 0, 1f));
            LinearLayout left = col(a), right = col(a);
            dual.addView(makeScrollPane(a, left, tbPad, dp(d, 8), dp(d, 12), dp(d, 24), lp(dp(d, 290), MATCH)));
            addDivider(a, dual, d, theme, true);
            dual.addView(makeScrollPane(a, right, dp(d, 14), dp(d, 8), tbPad, dp(d, 24), lp(0, MATCH, 1f)));
            root.addView(dual);
            return new LinearLayout[]{left, right};
        }
        LinearLayout wf = col(a);
        mainScrollRef[0] = makeScrollPane(a, wf, tbPad, dp(d, 8), tbPad, dp(d, 40), lp(MATCH, 0, 1f));
        root.addView(mainScrollRef[0]);
        return new LinearLayout[]{wf, wf};
    }

    private static MediaExportEngine.EngineListener attachExportBanner(Activity activity, LinearLayout leftPane, float d, Theme theme, Runnable syncHub) {
        LinearLayout banner = row(activity, Gravity.CENTER_VERTICAL);
        banner.setMinimumHeight(dp(d, 52));
        pad(banner, dp(d, 14), dp(d, 10), dp(d, 12), dp(d, 10));
        banner.setBackground(outlinedDrawable(theme.primaryContainer, theme.cardBorderActive, Math.max(1, dp(d, 1)), 16 * d));
        banner.setLayoutParams(margins(lp(MATCH, WRAP), 0, 0, 0, dp(d, 10)));

        TextView tvBanner = tv(activity, "", 13f, theme.onPrimaryContainer, true);
        singleLine(tvBanner);
        tvBanner.setLayoutParams(lp(0, WRAP, 1f));
        banner.addView(tvBanner);

        TextView btnResume = pillButton(activity, d, theme, "Resume", theme.primary, theme.onPrimary, theme.primary, 12f,
                () -> ExportForegroundService.resumeExport(activity));
        margins(btnResume, dp(d, 8), 0, 0, 0);
        TextView btnQueue = pillButton(activity, d, theme, "View Queue", false, () -> ExportQueueDialog.show(activity, d, theme));
        margins(btnQueue, dp(d, 8), 0, 0, 0);
        banner.addView(btnResume); banner.addView(btnQueue);

        Runnable sync = () -> {
            syncHub.run();
            ExportSessionLedger.SessionSnapshot snap = MediaExportEngine.getInstance(activity).getSnapshot();
            int rem = snap.pendingCount + snap.activeCount;
            if ((snap.state == ExportSessionLedger.SessionState.RUNNING || snap.state == ExportSessionLedger.SessionState.PAUSED) && rem > 0) {
                banner.setVisibility(View.VISIBLE);
                tvBanner.setText((snap.state == ExportSessionLedger.SessionState.RUNNING ? "Downloading" : "Export paused")
                        + " • " + MediaExportEngine.formatBytes(snap.downloadedBytes) + " / " + MediaExportEngine.formatBytes(snap.totalEstimatedBytes) + " (" + rem + " left)");
                btnResume.setVisibility(snap.state == ExportSessionLedger.SessionState.PAUSED ? View.VISIBLE : View.GONE);
            } else banner.setVisibility(View.GONE);
        };
        sync.run();
        leftPane.addView(banner);

        MediaExportEngine.EngineListener listener = new MediaExportEngine.EngineListener() {
            @Override public void onProgressUpdated(ExportSessionLedger.SessionSnapshot s) { MAIN_HANDLER.post(sync); }
            @Override public void onSessionFinished(ExportSessionLedger.SessionSnapshot s) { MAIN_HANDLER.post(sync); }
        };
        MediaExportEngine.getInstance(activity).addListener(listener);
        return listener;
    }

    private static void loadStorageBreakdownAsync(Activity activity, float d, Theme theme, LinearLayout container) {
        THREAD_POOL.execute(() -> {
            if (currentAccount != null) {
                StorageScanner.StorageBreakdown breakdown = StorageScanner.getStorageSummary(currentAccount);
                MAIN_HANDLER.post(() -> {
                    container.removeAllViews();
                    container.addView(buildStorageBreakdownBar(activity, d, theme, breakdown));
                });
            }
        });
    }

    private static void renderSummaryAndResults(Activity activity, float d, Theme theme, ToolkitSessionUi ui) {
        boolean simOn = currentCriteria.similarityThreshold > 0;
        if (ui.btnSelectDuplicatesRef[0] != null) ui.btnSelectDuplicatesRef[0].setVisibility(simOn ? View.VISIBLE : View.GONE);
        if (ui.btnKeepRuleRef[0] != null) {
            boolean hasClusters = DuplicateFinder.getLastScanState() != null && !DuplicateFinder.getLastScanState().clusters.isEmpty();
            ui.btnKeepRuleRef[0].setVisibility(simOn && hasClusters ? View.VISIBLE : View.GONE);
            ui.btnKeepRuleRef[0].setText("Keep: " + ui.activeKeepRuleRef[0].label);
        }
        ui.tvScanButtonLabel.setText("Scan & Filter (" + allQueriedItems.size() + ")");
        long[] st = computeStats(null);
        ui.tvResultsStatus.setText(simOn
                ? st[9] + " duplicate sets (" + st[8] + " duplicates selected, " + (allQueriedItems.size() - st[8])
                        + " kept) • Total " + StorageScanner.formatBytes(st[0]) + " (Consumed " + StorageScanner.formatBytes(st[2]) + ")"
                : allQueriedItems.size() + " matched · " + StorageScanner.formatBytes(st[0]) + "\n" + st[1]
                        + " use quota (" + StorageScanner.formatBytes(st[2]) + ") · " + st[3] + " free of quota (" + StorageScanner.formatBytes(st[4]) + ")");
        ui.currentPageRef[0] = 0;
        if (ui.updateSelectionSummaryRef[0] != null) ui.updateSelectionSummaryRef[0].run();
        reRenderPage(activity, d, theme, ui);
        if (ui.updateChipsAndBadgeRef[0] != null) ui.updateChipsAndBadgeRef[0].run();
    }

    private static void executeScanAsync(Activity activity, ToolkitSessionUi ui, Runnable renderCurrentItems) {
        final int seq = sScanSequence.incrementAndGet();
        MAIN_HANDLER.post(() -> {
            ui.tvResultsStatus.setText("Scanning media matching filters...");
            ui.tvScanButtonLabel.setText("Scanning...");
            if (sProgressBar != null) sProgressBar.setVisibility(View.VISIBLE);
        });
        THREAD_POOL.execute(() -> {
            try {
                if (seq != sScanSequence.get()) return;
                if (currentAccount == null) currentAccount = StorageScanner.getActiveAccount(activity);
                if (currentAccount != null) {
                    availableAlbums = StorageScanner.getAvailableAlbums(currentAccount);
                    if (sRepopulateAlbumCardsRunnable != null) sRepopulateAlbumCardsRunnable.run();
                    StorageScanner.syncPendingLocalTrash(activity, currentAccount.accountId);
                }
                List<StorageScanner.MediaItem> items = StorageScanner.queryMedia(currentAccount, currentCriteria);
                if (seq != sScanSequence.get()) return;

                List<StorageScanner.MediaItem> res = new ArrayList<>(items);
                if (currentCriteria.similarityThreshold > 0 && !items.isEmpty()) {
                    int maxCand = Math.min(items.size(), DuplicateFinder.clampCompareLimit(currentCriteria.compareLimit));
                    MAIN_HANDLER.post(() -> { if (seq == sScanSequence.get()) ui.tvResultsStatus.setText("Hashing up to " + maxCand + " items (64-bit dHash)..."); });
                    int accId = currentAccount != null ? currentAccount.accountId : 0;
                    List<List<StorageScanner.MediaItem>> clusters = DuplicateFinder.scanAndCluster(
                            items, currentCriteria.compareLimit, currentCriteria.similarityThreshold, ui.activeKeepRuleRef[0],
                            it -> fetchThumbSync(activity, it.remoteUrl != null ? it.remoteUrl : "", accId),
                            (done, total) -> MAIN_HANDLER.post(() -> { if (seq == sScanSequence.get()) ui.tvResultsStatus.setText("Hashing similarity " + done + " / " + total + "..."); }),
                            () -> seq != sScanSequence.get());
                    if (seq != sScanSequence.get()) return;
                    DuplicateFinder.setLastScanState(new DuplicateFinder.ScanState(
                            accId, currentCriteria.similarityThreshold, DuplicateFinder.clampCompareLimit(currentCriteria.compareLimit),
                            ui.activeKeepRuleRef[0], clusters, System.currentTimeMillis()));
                    res = DuplicateFinder.applyKeepRule(clusters, ui.activeKeepRuleRef[0]);
                } else {
                    DuplicateFinder.setLastScanState(null);
                    sortMediaItems(res, currentSortOrder);
                }
                if (seq != sScanSequence.get()) return;

                Set<String> newSel = new HashSet<>();
                if (currentCriteria.similarityThreshold > 0) {
                    for (StorageScanner.MediaItem it : res) if (it.isDuplicate) newSel.add(getItemKey(it));
                } else if (currentCriteria.maxCumulativeBytes != 0L) {
                    long budget = ToolkitBatchPlanner.computeSafeBatchBudgetBytes(getFreeDeviceBytes(), ToolkitBatchPlanner.DEFAULT_RESERVE_BYTES,
                            Math.max(0L, currentCriteria.maxCumulativeBytes));
                    ToolkitBatchPlanner.BatchSelection batch = selectSmartBatchKeys(activity, res, budget, true, newSel);
                    String note = batch.selectedIndices.isEmpty()
                            ? "Not enough free device storage after 5 GB safety reserve."
                            : "Smart Batch: " + batch.selectedIndices.size() + " item(s) (" + StorageScanner.formatBytes(batch.totalBytes) + ")"
                                    + (batch.skippedAlreadyDone > 0 ? " • " + batch.skippedAlreadyDone + " already exported skipped" : "");
                    MAIN_HANDLER.post(() -> toast(activity, note, true));
                } else {
                    for (StorageScanner.MediaItem it : res) newSel.add(getItemKey(it));
                }

                final List<StorageScanner.MediaItem> finalRes = res;
                MAIN_HANDLER.post(() -> {
                    if (seq != sScanSequence.get()) return;
                    if (sProgressBar != null) sProgressBar.setVisibility(View.GONE);
                    allQueriedItems = new ArrayList<>(finalRes);
                    ui.selectedMediaKeys.clear();
                    ui.selectedMediaKeys.addAll(newSel);
                    renderCurrentItems.run();
                });
            } catch (Throwable t) {
                Logger.printException(() -> "Error in runScan", t);
                MAIN_HANDLER.post(() -> {
                    if (seq != sScanSequence.get()) return;
                    if (sProgressBar != null) sProgressBar.setVisibility(View.GONE);
                    ui.tvScanButtonLabel.setText("Scan & Filter");
                    ui.tvResultsStatus.setText("Scan error: " + t.getMessage());
                });
            }
        });
    }

    private static TextView createStepBadge(Activity a, String num, int sizeDp, float d, Theme theme) {
        TextView b = tv(a, num, 11f, theme.onPrimary, true);
        b.setGravity(Gravity.CENTER); b.setBackground(roundedDrawable(theme.primary, (sizeDp / 2f) * d));
        int sz = dp(d, sizeDp); b.setLayoutParams(margins(lp(sz, sz), 0, 0, dp(d, 8), 0));
        return b;
    }

    private static LinearLayout createStepBadgeWithLabel(Activity a, String num, String label, float d, Theme t) {
        LinearLayout h = row(a, Gravity.CENTER_VERTICAL);
        TextView b = createStepBadge(a, num, 18, d, t);
        b.setTextSize(10f); b.setLayoutParams(margins(lp(dp(d, 18), dp(d, 18)), 0, 0, dp(d, 6), 0));
        h.addView(b); h.addView(tv(a, label, 10.5f, t.textPrimary, true));
        return h;
    }

    private static LinearLayout buildStepHeader(Activity a, LinearLayout pane, String num, String title, float d, Theme theme,
                                              TextView[] badgeOut, ImageView[] chevOut, boolean chevUp) {
        LinearLayout hdr = row(a, Gravity.CENTER_VERTICAL);
        hdr.setMinimumHeight(dp(d, 52)); hdr.setPadding(0, dp(d, 16), 0, dp(d, 10));
        hdr.addView(createStepBadge(a, num, 22, d, theme));
        TextView tvTitle = tv(a, title, 15f, theme.textPrimary, true); singleLine(tvTitle);
        if (badgeOut != null && badgeOut.length > 1) badgeOut[1] = tvTitle;
        hdr.addView(tvTitle);
        if (badgeOut != null) {
            TextView b = pad(tv(a, "", 10.5f, theme.onPrimaryContainer, true), dp(d, 7), dp(d, 2));
            b.setBackground(roundedDrawable(theme.primaryContainer, 10 * d)); singleLine(b);
            b.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams blp = lp(0, WRAP, 1f); blp.setMargins(dp(d, 8), 0, dp(d, 6), 0);
            LinearLayout slot = row(a, Gravity.CENTER_VERTICAL); slot.setLayoutParams(blp); slot.addView(b, lp(WRAP, WRAP));
            fitTextToWidth(b, slot, 10.5f, 8.5f);
            badgeOut[0] = b; hdr.addView(slot);
        } else {
            hdr.addView(spacer(a));
        }
        chevOut[0] = chevronIcon(a, chevUp ? MaterialVectorDrawable.TYPE_CHEVRON_UP : MaterialVectorDrawable.TYPE_CHEVRON_DOWN, d, theme);
        hdr.addView(chevOut[0]); pane.addView(hdr);
        return hdr;
    }

    private static void buildPhoneStepSections(Activity activity, LinearLayout leftPane, LinearLayout rightPane,
                                               float d, Theme theme, boolean isLarge, Runnable[] collapseFiltersRef,
                                               ToolkitSessionUi ui, Runnable renderCurrentItems) {
        TextView[] srcSlots = new TextView[1]; ImageView[] srcChev = new ImageView[1];
        LinearLayout srcHdr = buildStepHeader(activity, leftPane, "1", "Choose Source", d, theme, srcSlots, srcChev, true);
        TextView tvSrcBadge = srcSlots[0]; tvSrcBadge.setText(currentCriteria.source.displayName); tvSrcBadge.setVisibility(View.GONE);

        StorageScanner.SourceType[] sources = StorageScanner.SourceType.values();
        List<TextView> sourceViews = new ArrayList<>();
        View srcContainer = buildPhoneSourceSelector(activity, d, theme, sources, sourceViews);
        leftPane.addView(srcContainer);
        srcHdr.setOnClickListener(v -> {
            boolean exp = srcContainer.getVisibility() == View.VISIBLE;
            srcContainer.setVisibility(exp ? View.GONE : View.VISIBLE);
            tvSrcBadge.setVisibility(exp ? View.VISIBLE : View.GONE);
            srcChev[0].setImageDrawable(new MaterialVectorDrawable(exp ? MaterialVectorDrawable.TYPE_CHEVRON_DOWN : MaterialVectorDrawable.TYPE_CHEVRON_UP, theme.textSecondary));
        });

        Map<String, View>[] filterCardsRef = new Map[1];
        LinearLayout[] filtersContainerRef = new LinearLayout[1];
        TextView[] filterSlots = new TextView[2]; ImageView[] filterChev = new ImageView[1];
        LinearLayout filterHdr = buildStepHeader(activity, leftPane, "2", "Configure Filters", d, theme, filterSlots, filterChev, true);
        TextView tvFiltersActiveBadge = filterSlots[0], tvFiltersTitle = filterSlots[1];
        tvFiltersActiveBadge.setText("All Media (No filters)"); tvFiltersActiveBadge.setVisibility(View.GONE);

        Runnable onFilterChanged = () -> {
            updateActionStates(currentCriteria.source, currentCriteria, ui.actionButtonsMap);
            if (ui.updateChipsAndBadgeRef[0] != null) ui.updateChipsAndBadgeRef[0].run();
            if (ui.runScanRef[0] != null) ui.runScanRef[0].run();
        };
        Runnable rebuildFilters = () -> {
            filterCardsRef[0] = build21FiltersAccordion(activity, filtersContainerRef[0], d, theme, onFilterChanged);
            tvFiltersTitle.setText("Configure Filters (" + updateFilterVisibility(activity, currentCriteria.source, filterCardsRef[0], filtersContainerRef[0], d) + ")");
        };
        Runnable syncSourcePills = () -> {
            tvSrcBadge.setText(currentCriteria.source.displayName);
            for (int j = 0; j < sources.length; j++) {
                boolean sel = sources[j] == currentCriteria.source;
                TextView pill = sourceViews.get(j);
                pill.setTextColor(sel ? theme.onPrimary : theme.textPrimary);
                pill.setBackground(ripplePillDrawable(sel ? theme.primary : theme.surfaceContainer, 0x225AE3CF,
                        sel ? theme.primary : theme.cardBorder, Math.max(1, dp(d, 1)), 14 * d));
            }
        };
        for (int i = 0; i < sources.length; i++) {
            final StorageScanner.SourceType src = sources[i];
            sourceViews.get(i).setOnClickListener(v -> selectSourceWithAuth(activity, src, () -> {
                currentCriteria.source = src;
                syncSourcePills.run();
                tvFiltersTitle.setText("Configure Filters (" + updateFilterVisibility(activity, src, filterCardsRef[0], filtersContainerRef[0], d) + ")");
                onFilterChanged.run();
            }));
        }

        HorizontalScrollView hChips = new HorizontalScrollView(activity); hChips.setHorizontalScrollBarEnabled(false);
        hChips.setVisibility(View.GONE); hChips.setLayoutParams(margins(lp(MATCH, WRAP), 0, 0, 0, dp(d, 6)));
        LinearLayout chipsContainer = row(activity, Gravity.CENTER_VERTICAL); hChips.addView(chipsContainer); leftPane.addView(hChips);

        LinearLayout filtersContainer = col(activity); filtersContainerRef[0] = filtersContainer; leftPane.addView(filtersContainer);
        rebuildFilters.run();

        LinearLayout filterActionRow = row(activity); filterActionRow.setPadding(0, dp(d, 10), 0, dp(d, 14));
        TextView btnReset = pillButton(activity, d, theme, "Reset Filters", false, () -> {
            StorageScanner.SourceType saved = currentCriteria.source;
            currentCriteria = new StorageScanner.FilterCriteria(); currentCriteria.source = saved;
            rebuildFilters.run(); onFilterChanged.run(); toast(activity, "Reset all filters to default");
        });
        btnReset.setLayoutParams(margins(lp(0, WRAP, 1f), 0, 0, dp(d, 8), 0)); filterActionRow.addView(btnReset);

        LinearLayout btnApplyScan = row(activity, Gravity.CENTER); btnApplyScan.setMinimumHeight(dp(d, 46));
        btnApplyScan.setBackground(ripplePillDrawable(theme.primary, 0x22888888, theme.primary, 0, 14 * d));
        pad(btnApplyScan, dp(d, 16), dp(d, 10)); btnApplyScan.setLayoutParams(lp(0, WRAP, 1.4f));
        ui.tvScanButtonLabel.setText("Apply & Scan"); ui.tvScanButtonLabel.setTextSize(13.5f);
        ui.tvScanButtonLabel.setTypeface(null, Typeface.BOLD); ui.tvScanButtonLabel.setTextColor(theme.onPrimary);
        btnApplyScan.addView(ui.tvScanButtonLabel); filterActionRow.addView(btnApplyScan); leftPane.addView(filterActionRow);

        ui.updateChipsAndBadgeRef[0] = () -> rebuildFilterChips(activity, d, theme, hChips, chipsContainer,
                tvFiltersActiveBadge, rebuildFilters, onFilterChanged);

        collapseFiltersRef[0] = () -> {
            filtersContainer.setVisibility(View.GONE); filterActionRow.setVisibility(View.GONE);
            filterChev[0].setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHEVRON_DOWN, theme.textSecondary));
        };
        if (!isLarge) collapseFiltersRef[0].run();
        filterHdr.setOnClickListener(v -> {
            if (filtersContainer.getVisibility() == View.VISIBLE) collapseFiltersRef[0].run();
            else {
                filtersContainer.setVisibility(View.VISIBLE); filterActionRow.setVisibility(View.VISIBLE);
                filterChev[0].setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHEVRON_UP, theme.textSecondary));
            }
        });
        clickable(btnApplyScan, () -> { collapseFiltersRef[0].run(); onFilterChanged.run(); });

        TextView[] selSlots = new TextView[1]; ImageView[] actChev = new ImageView[1];
        LinearLayout actionHdr = buildStepHeader(activity, rightPane, "3", "Choose Action (16)", d, theme, selSlots, actChev, isLarge);
        TextView tvSelBadge = selSlots[0]; tvSelBadge.setText("0 selected");

        LinearLayout actionGrid = buildActionButtonsGrid(activity, d, theme, ui::getSelectedItems, ui.runScanRef, ui.actionButtonsMap);
        updateActionStates(currentCriteria.source, currentCriteria, ui.actionButtonsMap);
        rightPane.addView(actionGrid);
        if (!isLarge) actionGrid.setVisibility(View.GONE);
        actionHdr.setOnClickListener(v -> {
            boolean exp = actionGrid.getVisibility() == View.VISIBLE;
            actionGrid.setVisibility(exp ? View.GONE : View.VISIBLE);
            actChev[0].setImageDrawable(new MaterialVectorDrawable(exp ? MaterialVectorDrawable.TYPE_CHEVRON_DOWN : MaterialVectorDrawable.TYPE_CHEVRON_UP, theme.textSecondary));
        });

        attachProgressViews(activity, rightPane, d, theme);
        buildPhoneResultsSection(activity, rightPane, d, theme, ui, tvSelBadge, renderCurrentItems);

        ui.onRefreshRef[0] = () -> {
            currentCriteria = new StorageScanner.FilterCriteria(); DuplicateFinder.setLastScanState(null);
            currentSortOrder = SortOrder.DATE_DESC; ui.selectedMediaKeys.clear();
            if (ui.btnSelectDuplicatesRef[0] != null) ui.btnSelectDuplicatesRef[0].setVisibility(View.GONE);
            if (ui.btnKeepRuleRef[0] != null) ui.btnKeepRuleRef[0].setVisibility(View.GONE);
            if (ui.updateSelectionSummaryRef[0] != null) ui.updateSelectionSummaryRef[0].run();
            syncSourcePills.run(); rebuildFilters.run();
            updateActionStates(currentCriteria.source, currentCriteria, ui.actionButtonsMap);
            if (ui.updateChipsAndBadgeRef[0] != null) ui.updateChipsAndBadgeRef[0].run();
            reloadAlbumsAsync();
            if (ui.runScanRef[0] != null) ui.runScanRef[0].run();
        };
    }

    private static ImageView chevronIcon(Activity a, int type, float d, Theme t) {
        ImageView iv = new ImageView(a); iv.setTag("no_avatar"); iv.setContentDescription("collapse");
        iv.setImageDrawable(new MaterialVectorDrawable(type, t.textSecondary)); iv.setLayoutParams(lp(dp(d, 20), dp(d, 20)));
        return iv;
    }

    private static void selectSourceWithAuth(Activity activity, StorageScanner.SourceType src, Runnable apply) {
        if (src == StorageScanner.SourceType.LOCKED && !sLockedFolderAuthenticated) {
            authenticateLockedFolderAccess(activity, () -> { sLockedFolderAuthenticated = true; apply.run(); },
                    () -> toast(activity, "Biometric authentication required to view Locked Folder"));
            return;
        }
        apply.run();
    }

    private static View buildPhoneSourceSelector(Activity activity, float d, Theme theme, StorageScanner.SourceType[] sources, List<TextView> outViews) {
        HorizontalScrollView hScroll = new HorizontalScrollView(activity); hScroll.setHorizontalScrollBarEnabled(false);
        hScroll.setLayoutParams(margins(lp(MATCH, WRAP), 0, 0, 0, dp(d, 6)));
        LinearLayout inner = row(activity);
        for (StorageScanner.SourceType src : sources) {
            boolean sel = src == currentCriteria.source;
            TextView pill = tv(activity, src.displayName, 13f, sel ? theme.onPrimary : theme.textPrimary, true);
            pill.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD)); pill.setGravity(Gravity.CENTER);
            pill.setMinimumHeight(dp(d, 40)); pad(pill, dp(d, 14), dp(d, 8));
            pill.setLayoutParams(margins(lp(WRAP, WRAP), 0, 0, dp(d, 8), 0));
            pill.setBackground(ripplePillDrawable(sel ? theme.primary : theme.surfaceContainer, 0x225AE3CF,
                    sel ? theme.primary : theme.cardBorder, Math.max(1, dp(d, 1)), 14 * d));
            clickable(pill, null); outViews.add(pill); inner.addView(pill);
        }
        hScroll.addView(inner);
        return hScroll;
    }

    private static void rebuildFilterChips(Activity activity, float d, Theme theme, HorizontalScrollView hChipsScroll,
                                           LinearLayout chipsContainer, TextView tvFiltersActiveBadge,
                                           Runnable rebuildFilters, Runnable onFilterChanged) {
        List<Pair<String, Runnable>> activeList = getActiveFilterList(currentCriteria);
        if (!activeList.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < Math.min(activeList.size(), 2); i++) { if (i > 0) sb.append(", "); sb.append(activeList.get(i).first); }
            if (activeList.size() > 2) sb.append("...");
            tvFiltersActiveBadge.setText(activeList.size() + " Active: " + sb);
            tvFiltersActiveBadge.setTextColor(theme.onPrimaryContainer);
            tvFiltersActiveBadge.setBackground(roundedDrawable(theme.primaryContainer, 10 * d));
            tvFiltersActiveBadge.setVisibility(View.VISIBLE); hChipsScroll.setVisibility(View.VISIBLE);
        } else {
            tvFiltersActiveBadge.setVisibility(View.GONE); hChipsScroll.setVisibility(View.GONE);
        }
        chipsContainer.removeAllViews();
        for (Pair<String, Runnable> item : activeList) {
            LinearLayout chip = row(activity, Gravity.CENTER_VERTICAL); chip.setMinimumHeight(dp(d, 36));
            chip.setBackground(outlinedDrawable(theme.primaryContainer, theme.cardBorderActive, Math.max(1, dp(d, 1)), 12 * d));
            pad(chip, dp(d, 12), dp(d, 6), dp(d, 10), dp(d, 6));
            chip.setLayoutParams(margins(lp(WRAP, WRAP), 0, 0, dp(d, 8), 0));
            chip.addView(tv(activity, item.first, 12f, theme.onPrimaryContainer, true));
            ImageView ivClose = new ImageView(activity); ivClose.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CLOSE, theme.onPrimaryContainer));
            chip.addView(ivClose, margins(lp(dp(d, 13), dp(d, 13)), dp(d, 6), 0, 0, 0));
            clickable(chip, () -> { item.second.run(); rebuildFilters.run(); onFilterChanged.run(); });
            chipsContainer.addView(chip);
        }
    }

    private static void attachProgressViews(Activity a, LinearLayout parent, float d, Theme theme) {
        sProgressBar = new ProgressBar(a, null, android.R.attr.progressBarStyleHorizontal); sProgressBar.setIndeterminate(true);
        if (Build.VERSION.SDK_INT >= 21) sProgressBar.setIndeterminateTintList(ColorStateList.valueOf(theme.primary));
        sProgressBar.setVisibility(View.GONE); sProgressBar.setLayoutParams(margins(lp(MATCH, dp(d, 4)), 0, dp(d, 8), 0, dp(d, 4)));
        parent.addView(sProgressBar);
        sTvProgressInfo = tv(a, "", 11.5f, theme.primary, false); sTvProgressInfo.setGravity(Gravity.CENTER);
        sTvProgressInfo.setVisibility(View.GONE); sTvProgressInfo.setLayoutParams(margins(lp(MATCH, WRAP), 0, dp(d, 2), 0, dp(d, 6)));
        parent.addView(sTvProgressInfo);
    }

    private static void buildPhoneResultsSection(Activity activity, LinearLayout rightPane, float d, Theme theme,
                                                 ToolkitSessionUi ui, TextView tvSelBadge, Runnable renderCurrentItems) {
        LinearLayout hdr = col(activity); hdr.setPadding(0, dp(d, 8), 0, dp(d, 6));
        LinearLayout titleRow = row(activity, Gravity.CENTER_VERTICAL); titleRow.setPadding(0, dp(d, 16), 0, dp(d, 10));
        titleRow.addView(createStepBadge(activity, "4", 22, d, theme));
        titleRow.addView(tv(activity, "Matched Media Results", 15f, theme.textPrimary, true)); hdr.addView(titleRow);

        HorizontalScrollView hCtrl = new HorizontalScrollView(activity); hCtrl.setHorizontalScrollBarEnabled(false);
        hCtrl.setLayoutParams(margins(lp(MATCH, WRAP), 0, dp(d, 1), 0, dp(d, 5)));
        LinearLayout ctrlRow = row(activity, Gravity.CENTER_VERTICAL); ctrlRow.setPadding(0, dp(d, 2), 0, dp(d, 2));

        TextView btnDup = ctrlPill(activity, d, theme, "Duplicates", theme.primary, theme.surfaceContainer, theme.cardBorder, () -> {
            selectAllDuplicates(ui.selectedMediaKeys); ui.updateSelectionSummaryRef[0].run(); reRenderPage(activity, d, theme, ui);
        });
        btnDup.setVisibility(View.GONE); ui.btnSelectDuplicatesRef[0] = btnDup;
        TextView btnKeep = ctrlPill(activity, d, theme, "Keep: " + ui.activeKeepRuleRef[0].label, theme.textPrimary, theme.surfaceContainer, theme.cardBorder,
                () -> showKeepRulePicker(activity, ui, renderCurrentItems));
        btnKeep.setVisibility(View.GONE); ui.btnKeepRuleRef[0] = btnKeep;
        TextView btnAll = ctrlPill(activity, d, theme, "All", theme.textPrimary, theme.surfaceContainer, theme.cardBorder, () -> {
            for (StorageScanner.MediaItem it : allQueriedItems) ui.selectedMediaKeys.add(getItemKey(it));
            ui.updateSelectionSummaryRef[0].run(); reRenderPage(activity, d, theme, ui);
        });
        TextView btnBatch = ctrlPill(activity, d, theme, "Smart Batch", theme.onPrimaryContainer, theme.primaryContainer, theme.cardBorderActive, () ->
                showSmartBatchPickerDialog(activity, d, theme, allQueriedItems, ui.selectedMediaKeys, () -> {
                    ui.updateSelectionSummaryRef[0].run(); reRenderPage(activity, d, theme, ui);
                }));
        TextView btnNone = ctrlPill(activity, d, theme, "None", theme.textSecondary, theme.surfaceContainer, theme.cardBorder, () -> {
            ui.selectedMediaKeys.clear(); ui.updateSelectionSummaryRef[0].run(); reRenderPage(activity, d, theme, ui);
        });
        TextView btnSort = ctrlPill(activity, d, theme, currentSortOrder.shortLabel, theme.textPrimary, theme.surfaceContainer, theme.cardBorder, null);
        setLeftIcon(btnSort, MaterialVectorDrawable.TYPE_SORT, theme.primary, d, 14, 5);
        TextView btnView = ctrlPill(activity, d, theme, "", theme.onPrimaryContainer, theme.primaryContainer, theme.cardBorderActive, null);
        btnView.setContentDescription(ui.isGridViewRef[0] ? "Grid view" : "List view");
        ((LinearLayout.LayoutParams) btnView.getLayoutParams()).rightMargin = 0;
        setLeftIcon(btnView, ui.isGridViewRef[0] ? MaterialVectorDrawable.TYPE_GRID : MaterialVectorDrawable.TYPE_LIST, theme.onPrimaryContainer, d, 16, 0);
        bindSortClick(activity, btnSort, d, theme, ui); bindViewClick(activity, btnView, d, theme, ui, true);

        // Selection first (All, None, Smart Batch), then how the list is shown (sort, view).
        for (View v : new View[]{btnDup, btnKeep, btnAll, btnNone, btnBatch}) ctrlRow.addView(v);
        View gap = new View(activity); ctrlRow.addView(gap, lp(dp(d, 10), 1));
        ctrlRow.addView(btnSort); ctrlRow.addView(btnView);
        hCtrl.addView(ctrlRow); hdr.addView(hCtrl);

        ui.tvResultsStatus.setText("Scanning items..."); ui.tvResultsStatus.setTextSize(12.5f);
        ui.tvResultsStatus.setTextColor(theme.textSecondary); ui.tvResultsStatus.setPadding(0, dp(d, 6), 0, dp(d, 4)); ui.tvResultsStatus.setLineSpacing(2 * d, 1.1f);
        hdr.addView(ui.tvResultsStatus); rightPane.addView(hdr); rightPane.addView(ui.resultsListContainer);

        ui.updateSelectionSummaryRef[0] = () -> {
            long[] st = computeStats(ui.selectedMediaKeys);
            if (st[5] <= 0) { tvSelBadge.setText("0 selected"); return; }
            tvSelBadge.setText(st[5] + " selected · " + StorageScanner.formatBytes(st[6]));
        };
    }

    private static TextView ctrlPill(Activity a, float d, Theme theme, String label, int fg, int bg, int stroke, Runnable onClick) {
        TextView btn = smallPill(a, d, theme, label, bg, fg, stroke, 12f, 12f, 40, 10, 8, onClick);
        btn.setLayoutParams(margins(lp(WRAP, WRAP), 0, 0, dp(d, 6), 0));
        return btn;
    }

    private static void reRenderPage(Activity a, float d, Theme theme, ToolkitSessionUi ui) {
        renderResults(a, ui.resultsListContainer, allQueriedItems, ui.selectedMediaKeys, ui.isGridViewRef[0], ui.updateSelectionSummaryRef[0], d, theme, ui.currentPageRef);
    }

    private static void showKeepRulePicker(Activity activity, ToolkitSessionUi ui, Runnable renderCurrentItems) {
        DuplicateFinder.KeepRule[] rules = DuplicateFinder.KeepRule.values();
        String[] labels = new String[rules.length]; int checked = 0;
        for (int i = 0; i < rules.length; i++) { labels[i] = rules[i].label; if (rules[i] == ui.activeKeepRuleRef[0]) checked = i; }
        showStyledAlertDialog(activity, new AlertDialog.Builder(activity)
                .setTitle("Keep one item per duplicate set")
                .setSingleChoiceItems(labels, checked, (dlg, which) -> {
                    DuplicateFinder.KeepRule chosen = rules[which]; ui.activeKeepRuleRef[0] = chosen;
                    DuplicateFinder.ScanState st = DuplicateFinder.getLastScanState();
                    if (st != null && !st.clusters.isEmpty()) {
                        DuplicateFinder.setLastScanState(new DuplicateFinder.ScanState(st.accountId, st.threshold, st.compareLimit, chosen, st.clusters, st.scannedAtMs));
                        allQueriedItems = new ArrayList<>(DuplicateFinder.applyKeepRule(st.clusters, chosen));
                        selectAllDuplicates(ui.selectedMediaKeys); renderCurrentItems.run();
                    }
                    dlg.dismiss();
                }).setNegativeButton("Cancel", null));
    }

    // ─── Tablet Studio Layout (Large Landscape) ─────────────────────────────────
    private static LinearLayout createSegmentedGroup(Activity a, String[] options, int selIdx, float d, Theme theme, OnIndexSelectedListener listener) {
        LinearLayout group = row(a); group.setBackground(roundedDrawable(theme.surface, 8 * d)); pad(group, dp(d, 2), dp(d, 2));
        List<TextView> pills = new ArrayList<>(); int[] cur = {selIdx};
        Runnable sync = () -> {
            for (int i = 0; i < options.length; i++) {
                boolean sel = i == cur[0];
                pills.get(i).setTextColor(sel ? theme.onPrimary : theme.textSecondary);
                pills.get(i).setBackground(roundedDrawable(sel ? theme.primary : Color.TRANSPARENT, 6 * d));
            }
        };
        for (int i = 0; i < options.length; i++) {
            final int idx = i; TextView p = tv(a, options[i], 10f, theme.textSecondary, true);
            p.setSingleLine(true); p.setIncludeFontPadding(false); p.setGravity(Gravity.CENTER);
            pad(p, dp(d, 8), dp(d, 4)); p.setLayoutParams(lp(WRAP, WRAP, 1f));
            clickable(p, () -> { cur[0] = idx; sync.run(); if (listener != null) listener.onSelected(idx); });
            pills.add(p); group.addView(p);
        }
        sync.run(); return group;
    }

    private static EditText createFilterInput(Activity a, float d, Theme theme, String hint, boolean compact) {
        EditText et = new EditText(a); et.setHint(hint); et.setTextColor(theme.textPrimary);
        et.setHintTextColor(compact ? theme.textTertiary : theme.textSecondary);
        et.setTextSize(compact ? 11f : 13.5f); et.setSingleLine(compact);
        et.setBackground(roundedDrawable(theme.searchInputBg, (compact ? 6 : 12) * d));
        pad(et, dp(d, compact ? 8 : 12), dp(d, compact ? 4 : 10));
        if (!compact) et.setLayoutParams(margins(lp(MATCH, WRAP), 0, 0, 0, dp(d, 6)));
        return et;
    }

    private static void showTabletAlbumSelectionDialog(Activity activity, Theme theme, float d, Runnable onFilterChanged) {
        LinearLayout content = col(activity), list = col(activity);
        populateAlbumCheckboxes(activity, theme, list, () -> {}, false, onFilterChanged);
        content.addView(makeScrollPane(activity, list, 0, 0, 0, 0, lp(dp(d, 380), dp(d, 300))));
        Dialog dlg = createM3Dialog(activity, "Select Target Albums", content);
        TextView btnDone = pillButton(activity, d, theme, "Done", true, dlg::dismiss);
        btnDone.setLayoutParams(margins(lp(WRAP, WRAP), 0, dp(d, 10), 0, 0)); content.addView(btnDone); dlg.show();
    }

    private static LinearLayout studioCol(Activity a, float d, Theme theme, String title, int rightDp, float weight) {
        LinearLayout c = col(a); c.addView(tv(a, title, 10.5f, theme.textPrimary, true));
        c.setLayoutParams(margins(lp(0, WRAP, weight), 0, 0, dp(d, rightDp), 0));
        return c;
    }

    private static void addSegCol(Activity a, LinearLayout p, float d, Theme theme, String title, String[] opts, int sel, int rightDp, OnIndexSelectedListener l) {
        LinearLayout c = studioCol(a, d, theme, title, rightDp, 1f);
        c.addView(createSegmentedGroup(a, opts, sel, d, theme, l)); p.addView(c);
    }

    private static void addPairRangeCol(Activity a, LinearLayout p, float d, Theme theme, String title, String h1, String v1, SimpleConsumer c1,
                                        String h2, String v2, SimpleConsumer c2, String sep, int rightDp, Runnable onFilterChanged) {
        LinearLayout c = studioCol(a, d, theme, title, rightDp, 1f), r = row(a, Gravity.CENTER_VERTICAL);
        EditText e1 = boundInput(a, d, theme, h1, v1, c1, onFilterChanged, true); e1.setLayoutParams(lp(0, WRAP, 1f));
        EditText e2 = boundInput(a, d, theme, h2, v2, c2, onFilterChanged, true); e2.setLayoutParams(lp(0, WRAP, 1f));
        TextView tvSep = tv(a, sep, 11f, theme.textTertiary, false); tvSep.setPadding(dp(d, 2), 0, dp(d, 2), 0);
        r.addView(e1); r.addView(tvSep); r.addView(e2); c.addView(r); p.addView(c);
    }

    private static void buildTabletStudioLayout(Activity activity, LinearLayout root, float d, Theme theme, ToolkitSessionUi ui) {
        int p16 = dp(d, 16), p6 = dp(d, 6);
        Runnable onFilterChanged = () -> { updateActionStates(currentCriteria.source, currentCriteria, ui.actionButtonsMap); if (ui.runScanRef[0] != null) ui.runScanRef[0].run(); };

        LinearLayout sourceRow = row(activity, Gravity.CENTER_VERTICAL);
        sourceRow.setPadding(p16, p6, p16, p6); sourceRow.setBackgroundColor(theme.surfaceContainer);
        LinearLayout s1Hdr = createStepBadgeWithLabel(activity, "1", "SOURCE", d, theme);
        s1Hdr.setLayoutParams(lp(dp(d, 96), WRAP)); sourceRow.addView(s1Hdr);
        LinearLayout pillsContainer = row(activity); pillsContainer.setLayoutParams(lp(0, WRAP, 1f));
        StorageScanner.SourceType[] sources = StorageScanner.SourceType.values();
        int[] srcIcons = {MaterialVectorDrawable.TYPE_PHOTO, MaterialVectorDrawable.TYPE_SEARCH, MaterialVectorDrawable.TYPE_FOLDER,
                MaterialVectorDrawable.TYPE_SHARE, MaterialVectorDrawable.TYPE_STAR, MaterialVectorDrawable.TYPE_DELETE, MaterialVectorDrawable.TYPE_LOCK};
        List<TextView> srcViews = new ArrayList<>();
        Runnable updateSourceStyles = () -> {
            for (int i = 0; i < sources.length; i++) {
                boolean sel = sources[i] == currentCriteria.source; TextView p = srcViews.get(i);
                p.setTextColor(sel ? theme.onPrimary : theme.textSecondary); p.setBackground(roundedDrawable(sel ? theme.primary : theme.surface, 10 * d));
                setLeftIcon(p, srcIcons[i], sel ? theme.onPrimary : theme.textSecondary, d, 13, 4);
            }
        };
        for (int i = 0; i < sources.length; i++) {
            final StorageScanner.SourceType src = sources[i];
            TextView pill = pad(tv(activity, src.displayName, 11f, theme.textSecondary, true), dp(d, 4), dp(d, 4));
            pill.setGravity(Gravity.CENTER); singleLine(pill); pill.setMinHeight(dp(d, 32));
            pill.setLayoutParams(margins(lp(0, WRAP, 1f), 0, 0, i < sources.length - 1 ? dp(d, 5) : 0, 0));
            clickable(pill, () -> selectSourceWithAuth(activity, src, () -> { currentCriteria.source = src; updateSourceStyles.run(); onFilterChanged.run(); }));
            srcViews.add(pill); pillsContainer.addView(pill);
        }
        updateSourceStyles.run(); sourceRow.addView(pillsContainer); root.addView(sourceRow); addDivider(activity, root, d, theme, false);

        LinearLayout studio = col(activity); studio.setPadding(p16, p6, p16, p6);
        LinearLayout fsTop = row(activity, Gravity.CENTER_VERTICAL); fsTop.setLayoutParams(margins(lp(MATCH, WRAP), 0, 0, 0, p6));
        fsTop.addView(createStepBadgeWithLabel(activity, "2", "FILTERS STUDIO", d, theme));
        TextView tvStudioBadge = pad(tv(activity, "18 Available • 0 Active", 10f, theme.onPrimaryContainer, true), dp(d, 8), dp(d, 2.5f));
        tvStudioBadge.setBackground(roundedDrawable(theme.primaryContainer, 8 * d));
        tvStudioBadge.setLayoutParams(margins(lp(WRAP, WRAP), dp(d, 8), 0, 0, 0)); fsTop.addView(tvStudioBadge);
        TextView btnReset = smallPill(activity, d, theme, "Reset", theme.surfaceContainer, theme.primary, theme.cardBorder, 8f, 10.5f, 0, 8, 2, null);
        margins(btnReset, p6, 0, 0, 0);
        fsTop.addView(btnReset); fsTop.addView(spacer(activity));

        String[] catTitles = {"Time & Dimensions (4)", "Media & Storage (4)", "Status & Flags (6)", "Search & Sort (4)"};
        int[] catIcons = {MaterialVectorDrawable.TYPE_CALENDAR, MaterialVectorDrawable.TYPE_TAG, MaterialVectorDrawable.TYPE_SHIELD, MaterialVectorDrawable.TYPE_SORT};
        int[] activeTabIdx = {0}; List<TextView> tabBtns = new ArrayList<>(); List<View> panels = new ArrayList<>();
        LinearLayout tabsGroup = pad(row(activity), dp(d, 2), dp(d, 2)); tabsGroup.setBackground(roundedDrawable(theme.surfaceContainer, 10 * d));
        FrameLayout panelsBox = new FrameLayout(activity); panelsBox.setBackground(roundedDrawable(theme.surfaceContainer, 12 * d));
        pad(panelsBox, dp(d, 10), dp(d, 8)); panelsBox.setLayoutParams(lp(MATCH, WRAP));

        Runnable updateTabStyles = () -> {
            for (int t = 0; t < catTitles.length; t++) {
                boolean active = t == activeTabIdx[0];
                tabBtns.get(t).setTextColor(active ? theme.onPrimary : theme.textSecondary);
                tabBtns.get(t).setBackground(roundedDrawable(active ? theme.primary : Color.TRANSPARENT, 8 * d));
                setLeftIcon(tabBtns.get(t), catIcons[t], active ? theme.onPrimary : theme.textSecondary, d, 12, 4);
                panels.get(t).setVisibility(active ? View.VISIBLE : View.GONE);
            }
        };
        for (int t = 0; t < catTitles.length; t++) {
            final int ti = t; TextView tb = pad(tv(activity, catTitles[t], 11f, theme.textSecondary, true), dp(d, 10), dp(d, 5));
            tb.setGravity(Gravity.CENTER); clickable(tb, () -> { activeTabIdx[0] = ti; updateTabStyles.run(); });
            tabBtns.add(tb); tabsGroup.addView(tb);
        }
        fsTop.addView(tabsGroup); studio.addView(fsTop);
        Runnable updateBadge = () -> tvStudioBadge.setText("18 Available • " + getActiveFilterList(currentCriteria).size() + " Active");

        LinearLayout p0 = row(activity); p0.setLayoutParams(new FrameLayout.LayoutParams(MATCH, WRAP));
        LinearLayout p0Left = col(activity); p0Left.setLayoutParams(lp(0, WRAP, 1.25f));
        LinearLayout p0DateHdr = row(activity, Gravity.CENTER_VERTICAL); p0DateHdr.setPadding(0, 0, 0, dp(d, 3));
        TextView tvDi = tv(activity, "Date Interval", 11f, theme.textPrimary, true);
        setLeftIcon(tvDi, MaterialVectorDrawable.TYPE_CALENDAR, theme.primary, d, 12, 4);
        p0DateHdr.addView(tvDi); p0DateHdr.addView(spacer(activity));
        LinearLayout grpRange = createSegmentedGroup(activity, new String[]{"Include", "Exclude"},
                "exclude".equals(currentCriteria.intervalType) ? 1 : 0, d, theme, idx -> { currentCriteria.intervalType = idx == 1 ? "exclude" : "include"; updateBadge.run(); onFilterChanged.run(); });
        grpRange.setLayoutParams(margins(lp(WRAP, WRAP), 0, 0, dp(d, 4), 0)); p0DateHdr.addView(grpRange);
        p0DateHdr.addView(createSegmentedGroup(activity, new String[]{"Taken", "Uploaded"},
                "uploaded".equals(currentCriteria.dateType) ? 1 : 0, d, theme, idx -> { currentCriteria.dateType = idx == 1 ? "uploaded" : "taken"; updateBadge.run(); onFilterChanged.run(); }));
        p0Left.addView(p0DateHdr);

        LinearLayout p0DateRow = row(activity, Gravity.CENTER_VERTICAL);
        TextView btnFrom = tv(activity, currentCriteria.lowerBoundaryDate > 0 ? fmt("yyyy-MM-dd HH:mm", currentCriteria.lowerBoundaryDate) : "From: Any Date", 10.5f, currentCriteria.lowerBoundaryDate > 0 ? theme.primary : theme.textSecondary, true);
        TextView btnTo = tv(activity, currentCriteria.higherBoundaryDate > 0 ? fmt("yyyy-MM-dd HH:mm", currentCriteria.higherBoundaryDate) : "To: Any Date", 10.5f, currentCriteria.higherBoundaryDate > 0 ? theme.primary : theme.textSecondary, true);
        for (TextView b : new TextView[]{btnFrom, btnTo}) { b.setBackground(roundedDrawable(theme.surface, 8 * d)); b.setGravity(Gravity.CENTER); pad(b, dp(d, 8), dp(d, 5)); }
        btnFrom.setLayoutParams(margins(lp(0, WRAP, 1f), 0, 0, dp(d, 4), 0)); btnTo.setLayoutParams(margins(lp(0, WRAP, 1f), dp(d, 4), 0, p6, 0));
        clickable(btnFrom, () -> showDateTimePickerDialog(activity, currentCriteria.lowerBoundaryDate, ms -> { currentCriteria.lowerBoundaryDate = ms; btnFrom.setText(fmt("yyyy-MM-dd HH:mm", ms)); btnFrom.setTextColor(theme.primary); updateBadge.run(); onFilterChanged.run(); }));
        clickable(btnTo, () -> showDateTimePickerDialog(activity, currentCriteria.higherBoundaryDate, ms -> { currentCriteria.higherBoundaryDate = ms; btnTo.setText(fmt("yyyy-MM-dd HH:mm", ms)); btnTo.setTextColor(theme.primary); updateBadge.run(); onFilterChanged.run(); }));
        TextView btnDClear = pad(tv(activity, "Clear", 10.5f, dangerFg(theme), true), dp(d, 8), dp(d, 5));
        btnDClear.setBackground(roundedDrawable(theme.surface, 8 * d));
        clickable(btnDClear, () -> {
            currentCriteria.lowerBoundaryDate = 0; currentCriteria.higherBoundaryDate = 0;
            btnFrom.setText("From: Any Date"); btnFrom.setTextColor(theme.textSecondary);
            btnTo.setText("To: Any Date"); btnTo.setTextColor(theme.textSecondary);
            updateBadge.run(); onFilterChanged.run();
        });
        p0DateRow.addView(btnFrom); p0DateRow.addView(pad(tv(activity, "→", 11f, theme.textTertiary, true), dp(d, 2), 0)); p0DateRow.addView(btnTo); p0DateRow.addView(btnDClear);
        p0Left.addView(p0DateRow); p0.addView(p0Left);

        View p0Div = new View(activity); p0Div.setBackgroundColor(theme.outline);
        p0Div.setLayoutParams(margins(lp(Math.max(1, dp(d, 1)), MATCH), dp(d, 12), 0, dp(d, 12), 0)); p0.addView(p0Div);
        LinearLayout p0Right = row(activity); p0Right.setLayoutParams(lp(0, WRAP, 1f));
        addPairRangeCol(activity, p0Right, d, theme, "Size (MB)", "> Min", currentCriteria.lowerBoundarySize > 0 ? StorageScanner.formatBytes(currentCriteria.lowerBoundarySize) : "", s -> { currentCriteria.lowerBoundarySize = parseBytesInput(s); updateBadge.run(); },
                "< Max", currentCriteria.higherBoundarySize > 0 ? StorageScanner.formatBytes(currentCriteria.higherBoundarySize) : "", s -> { currentCriteria.higherBoundarySize = parseBytesInput(s); updateBadge.run(); }, "–", 6, onFilterChanged);
        addPairRangeCol(activity, p0Right, d, theme, "Resolution", "Min px", currentCriteria.minWidth > 0 ? String.valueOf(currentCriteria.minWidth) : "", s -> { currentCriteria.minWidth = parseIntOrZero(s); updateBadge.run(); },
                "Max px", currentCriteria.maxWidth > 0 ? String.valueOf(currentCriteria.maxWidth) : "", s -> { currentCriteria.maxWidth = parseIntOrZero(s); updateBadge.run(); }, "×", 6, onFilterChanged);
        addPairRangeCol(activity, p0Right, d, theme, "Duration (s)", "Min s", currentCriteria.minDuration > 0 ? String.valueOf(currentCriteria.minDuration) : "", s -> { currentCriteria.minDuration = parseFloatOrZero(s); updateBadge.run(); },
                "Max s", currentCriteria.maxDuration > 0 ? String.valueOf(currentCriteria.maxDuration) : "", s -> { currentCriteria.maxDuration = parseFloatOrZero(s); updateBadge.run(); }, "–", 0, onFilterChanged);
        p0.addView(p0Right); panels.add(p0); panelsBox.addView(p0);

        LinearLayout p1 = row(activity); p1.setLayoutParams(new FrameLayout.LayoutParams(MATCH, WRAP)); p1.setVisibility(View.GONE);
        addSegCol(activity, p1, d, theme, "Media Type", new String[]{"Any", "Photo", "Video", "Live"},
                "image".equals(currentCriteria.mediaType) ? 1 : "video".equals(currentCriteria.mediaType) ? 2 : "live".equals(currentCriteria.mediaType) ? 3 : 0, 6,
                idx -> { currentCriteria.mediaType = idx == 1 ? "image" : idx == 2 ? "video" : idx == 3 ? "live" : null; updateBadge.run(); onFilterChanged.run(); });
        addSegCol(activity, p1, d, theme, "Quality", new String[]{"Any", "Original", "Saver"},
                "original".equals(currentCriteria.quality) ? 1 : "storage-saver".equals(currentCriteria.quality) ? 2 : 0, 6,
                idx -> { currentCriteria.quality = idx == 1 ? "original" : idx == 2 ? "storage-saver" : null; updateBadge.run(); onFilterChanged.run(); });
        addSegCol(activity, p1, d, theme, "Storage Quota", new String[]{"Any", "Consuming", "Free"},
                currentCriteria.space == StorageScanner.SpaceFilter.CONSUMING ? 1 : currentCriteria.space == StorageScanner.SpaceFilter.NON_CONSUMING ? 2 : 0, 6,
                idx -> { currentCriteria.space = idx == 1 ? StorageScanner.SpaceFilter.CONSUMING : idx == 2 ? StorageScanner.SpaceFilter.NON_CONSUMING : StorageScanner.SpaceFilter.ANY; updateBadge.run(); onFilterChanged.run(); });
        LinearLayout colSim = studioCol(activity, d, theme, "Similarity Threshold", 0, 1f);
        colSim.addView(boundInput(activity, d, theme, "0.01 - 1.0 (e.g. 0.90)", currentCriteria.similarityThreshold > 0 ? String.valueOf(currentCriteria.similarityThreshold) : "",
                s -> { currentCriteria.similarityThreshold = parseFloatOrZero(s); updateBadge.run(); }, onFilterChanged, true));
        colSim.addView(boundInput(activity, d, theme, "Compare Limit (100 - 50000)", String.valueOf(DuplicateFinder.clampCompareLimit(currentCriteria.compareLimit)),
                s -> { int n = parseIntOrZero(s.trim()); currentCriteria.compareLimit = n > 0 ? DuplicateFinder.clampCompareLimit(n) : DuplicateFinder.DEFAULT_COMPARE_LIMIT; updateBadge.run(); }, onFilterChanged, true));
        p1.addView(colSim); panels.add(p1); panelsBox.addView(p1);

        LinearLayout p2 = row(activity); p2.setLayoutParams(new FrameLayout.LayoutParams(MATCH, WRAP)); p2.setVisibility(View.GONE);
        addSegCol(activity, p2, d, theme, "Backup", new String[]{"Any", "Cloud"}, "full".equals(currentCriteria.uploadStatus) ? 1 : 0, 4, idx -> { currentCriteria.uploadStatus = idx == 1 ? "full" : null; updateBadge.run(); onFilterChanged.run(); });
        addSegCol(activity, p2, d, theme, "Archive", new String[]{"Active", "Archived"}, Boolean.TRUE.equals(currentCriteria.archived) ? 1 : 0, 4, idx -> { currentCriteria.archived = idx == 1 ? Boolean.TRUE : null; updateBadge.run(); onFilterChanged.run(); });
        addSegCol(activity, p2, d, theme, "Favorites", new String[]{"Any", "Only", "Omit"}, Boolean.TRUE.equals(currentCriteria.favorite) ? 1 : currentCriteria.excludeFavorites ? 2 : 0, 4,
                idx -> { currentCriteria.favorite = idx == 1 ? Boolean.TRUE : null; currentCriteria.excludeFavorites = idx == 2; updateBadge.run(); onFilterChanged.run(); });
        addSegCol(activity, p2, d, theme, "Shared", new String[]{"Include", "Omit"}, currentCriteria.excludeShared ? 1 : 0, 4, idx -> { currentCriteria.excludeShared = idx == 1; updateBadge.run(); onFilterChanged.run(); });
        addSegCol(activity, p2, d, theme, "Ownership", new String[]{"Any", "Mine"}, Boolean.TRUE.equals(currentCriteria.owned) ? 1 : 0, 4, idx -> { currentCriteria.owned = idx == 1 ? Boolean.TRUE : null; updateBadge.run(); onFilterChanged.run(); });
        addSegCol(activity, p2, d, theme, "Location", new String[]{"Any", "GPS"}, Boolean.TRUE.equals(currentCriteria.hasLocation) ? 1 : 0, 0, idx -> { currentCriteria.hasLocation = idx == 1 ? Boolean.TRUE : null; updateBadge.run(); onFilterChanged.run(); });
        panels.add(p2); panelsBox.addView(p2);

        LinearLayout p3 = row(activity); p3.setLayoutParams(new FrameLayout.LayoutParams(MATCH, WRAP)); p3.setVisibility(View.GONE);
        addSegCol(activity, p3, d, theme, "Sort Order", new String[]{"Date", "Size (Desc)"}, currentCriteria.sortBySize ? 1 : 0, 6, idx -> { currentCriteria.sortBySize = idx == 1; updateBadge.run(); onFilterChanged.run(); });
        LinearLayout colQ = studioCol(activity, d, theme, "Search Query", 6, 1f);
        colQ.addView(boundInput(activity, d, theme, "Query keywords...", currentCriteria.searchQuery, s -> { currentCriteria.searchQuery = s; updateBadge.run(); }, onFilterChanged, true)); p3.addView(colQ);
        LinearLayout colFn = studioCol(activity, d, theme, "Filename Regex", 6, 1f);
        colFn.addView(boundInput(activity, d, theme, "e.g. IMG_.*\\.jpg", currentCriteria.fileNameRegex, s -> { currentCriteria.fileNameRegex = s; updateBadge.run(); }, onFilterChanged, true)); p3.addView(colFn);
        LinearLayout colDesc = studioCol(activity, d, theme, "Caption / Target", 0, 1f);
        if (currentCriteria.source == StorageScanner.SourceType.ALBUMS) {
            TextView btnAlb = smallPill(activity, d, theme, !currentCriteria.albumsInclude.isEmpty() ? currentCriteria.albumsInclude.size() + " Albums Selected" : "Select Albums...",
                    theme.surface, theme.primary, theme.cardBorder, 8f, 11f, 0, 8, 4, () -> showTabletAlbumSelectionDialog(activity, theme, d, onFilterChanged));
            colDesc.addView(btnAlb);
        } else {
            colDesc.addView(boundInput(activity, d, theme, "Caption text...", currentCriteria.descriptionRegex, s -> { currentCriteria.descriptionRegex = s; updateBadge.run(); }, onFilterChanged, true));
        }
        p3.addView(colDesc); panels.add(p3); panelsBox.addView(p3);
        updateTabStyles.run(); studio.addView(panelsBox); root.addView(studio);
        clickable(btnReset, () -> { currentCriteria = new StorageScanner.FilterCriteria(); updateSourceStyles.run(); updateTabStyles.run(); updateBadge.run(); onFilterChanged.run(); toast(activity, "Filters reset"); });
        addDivider(activity, root, d, theme, false);

        LinearLayout actionsRow = row(activity, Gravity.CENTER_VERTICAL); actionsRow.setPadding(p16, p6, p16, p6); actionsRow.setBackgroundColor(theme.surfaceContainer);
        LinearLayout s3Hdr = createStepBadgeWithLabel(activity, "3", "ACTIONS", d, theme); s3Hdr.setLayoutParams(lp(dp(d, 96), WRAP)); actionsRow.addView(s3Hdr);
        ui.updateSelectionSummaryRef[0] = () -> {
            long[] st = computeStats(ui.selectedMediaKeys);
            String selPart = st[5] > 0 ? st[5] + " sel (" + StorageScanner.formatBytes(st[6]) + ") • " : "";
            ui.tvResultsStatus.setText(allQueriedItems.size() + " matched (" + StorageScanner.formatBytes(st[0]) + ") • " + selPart
                    + st[1] + " consumed (" + StorageScanner.formatBytes(st[2]) + ") • " + st[3] + " free (" + StorageScanner.formatBytes(st[4]) + ")");
        };
        ItemsProvider selectedItems = ui::getSelectedItems;
        LinearLayout actionsGrid = col(activity); actionsGrid.setLayoutParams(lp(0, WRAP, 1f));
        for (int r = 0; r < TABLET_ACTION_ROWS.length; r++) {
            LinearLayout gridRow = row(activity); gridRow.setLayoutParams(margins(lp(MATCH, WRAP), 0, r > 0 ? dp(d, 4) : 0, 0, 0));
            String[][] defs = TABLET_ACTION_ROWS[r];
            for (int c = 0; c < defs.length; c++) {
                final String actionId = defs[c][0], actionLabel = defs[c][1];
                TextView btn = pad(tv(activity, actionLabel, 10.5f, theme.textPrimary, true), dp(d, 3), dp(d, 3));
                btn.setGravity(Gravity.CENTER); singleLine(btn); btn.setMinHeight(dp(d, 28));
                btn.setBackground(ripplePillDrawable(theme.surface, 0x22888888, theme.cardBorder, 0, 8 * d));
                setLeftIcon(btn, Integer.parseInt(defs[c][2]), theme.primary, d, 12, 3);
                btn.setLayoutParams(margins(lp(0, WRAP, 1f), 0, 0, c < defs.length - 1 ? dp(d, 5) : 0, 0));
                clickable(btn, () -> handleActionClickWithHint(activity, btn, actionId, actionLabel, selectedItems, ui.runScanRef, d, theme));
                ui.actionButtonsMap.put(actionId, btn); gridRow.addView(btn);
            }
            actionsGrid.addView(gridRow);
        }
        actionsRow.addView(actionsGrid); root.addView(actionsRow);
        updateActionStates(currentCriteria.source, currentCriteria, ui.actionButtonsMap);
        addDivider(activity, root, d, theme, false);

        LinearLayout canvas = col(activity); canvas.setPadding(p16, p6, p16, p6); canvas.setLayoutParams(lp(MATCH, 0, 1f));
        LinearLayout tb = row(activity, Gravity.CENTER_VERTICAL); tb.setPadding(0, 0, 0, dp(d, 4));
        tb.addView(createStepBadgeWithLabel(activity, "4", "MATCHED MEDIA RESULTS", d, theme));
        ui.tvResultsStatus.setText("Scanning media..."); ui.tvResultsStatus.setTextSize(11f); ui.tvResultsStatus.setTextColor(theme.textSecondary);
        ui.tvResultsStatus.setLayoutParams(margins(lp(WRAP, WRAP), dp(d, 10), 0, 0, 0));
        tb.addView(ui.tvResultsStatus); tb.addView(spacer(activity));

        TextView btnSort = smallPill(activity, d, theme, currentSortOrder.shortLabel, theme.surfaceContainer, theme.textPrimary, theme.cardBorder, 8f, 11.5f, 0, 10, 5, null);
        TextView btnView = smallPill(activity, d, theme, ui.isGridViewRef[0] ? "Grid" : "List", theme.primaryContainer, theme.onPrimaryContainer, theme.cardBorderActive, 8f, 11.5f, 0, 10, 5, null);
        bindSortClick(activity, btnSort, d, theme, ui); bindViewClick(activity, btnView, d, theme, ui, false);
        margins(btnSort, dp(d, 6), 0, 0, 0); tb.addView(btnSort);
        margins(btnView, dp(d, 6), 0, 0, 0); tb.addView(btnView);
        TextView btnScan = smallPill(activity, d, theme, "Apply & Scan", theme.primary, theme.onPrimary, theme.primary, 10f, 11.5f, 0, 12, 5,
                () -> { if (ui.runScanRef[0] != null) ui.runScanRef[0].run(); });
        margins(btnScan, dp(d, 8), 0, 0, 0); tb.addView(btnScan);
        canvas.addView(tb); attachProgressViews(activity, canvas, d, theme);
        canvas.addView(makeScrollPane(activity, ui.resultsListContainer, 0, 0, 0, 0, lp(MATCH, MATCH)));
        root.addView(canvas);

        ui.onRefreshRef[0] = () -> {
            currentCriteria = new StorageScanner.FilterCriteria(); currentSortOrder = SortOrder.DATE_DESC;
            ui.selectedMediaKeys.clear();
            if (ui.updateSelectionSummaryRef[0] != null) ui.updateSelectionSummaryRef[0].run();
            updateSourceStyles.run(); updateTabStyles.run(); updateBadge.run(); btnSort.setText(currentSortOrder.shortLabel);
            updateActionStates(currentCriteria.source, currentCriteria, ui.actionButtonsMap);
            reloadAlbumsAsync();
            if (ui.runScanRef[0] != null) ui.runScanRef[0].run();
        };
    }

    // ─── Active Filters & 21-Filter Accordion ───────────────────────────────────
    private static String abbreviate(String raw) { String s = raw.trim(); return s.length() > 12 ? s.substring(0, 10) + ".." : s; }
    private static String nonEmptyOrNull(String s) { return (s != null && !s.trim().isEmpty()) ? s.trim() : null; }

    private static List<Pair<String, Runnable>> getActiveFilterList(StorageScanner.FilterCriteria c) {
        List<Pair<String, Runnable>> list = new ArrayList<>();
        if (!c.albumsInclude.isEmpty()) list.add(new Pair<>("Albums: " + c.albumsInclude.size(), () -> c.albumsInclude.clear()));
        if (nonEmptyOrNull(c.searchQuery) != null) list.add(new Pair<>("Search: \"" + abbreviate(c.searchQuery) + "\"", () -> c.searchQuery = ""));
        if (!c.albumsExclude.isEmpty()) list.add(new Pair<>("Excl. Albums: " + c.albumsExclude.size(), () -> c.albumsExclude.clear()));
        if (c.lowerBoundaryDate > 0 || c.higherBoundaryDate > 0) list.add(new Pair<>("Date (" + c.intervalType + ")", () -> { c.lowerBoundaryDate = 0; c.higherBoundaryDate = 0; }));
        if (nonEmptyOrNull(c.fileNameRegex) != null) list.add(new Pair<>("File: " + abbreviate(c.fileNameRegex), () -> c.fileNameRegex = ""));
        if (nonEmptyOrNull(c.descriptionRegex) != null) list.add(new Pair<>("Desc: " + abbreviate(c.descriptionRegex), () -> c.descriptionRegex = ""));
        if (c.space != null && c.space != StorageScanner.SpaceFilter.ANY) list.add(new Pair<>("Space: " + c.space.name().toLowerCase(), () -> c.space = StorageScanner.SpaceFilter.ANY));
        if (c.similarityThreshold > 0) list.add(new Pair<>("Similarity: " + (int) (c.similarityThreshold * 100) + "%", () -> c.similarityThreshold = 0f));
        if (c.lowerBoundarySize > 0 || c.higherBoundarySize > 0) list.add(new Pair<>("Size Range", () -> { c.lowerBoundarySize = 0; c.higherBoundarySize = 0; }));
        if (c.minWidth > 0 || c.maxWidth > 0 || c.minHeight > 0 || c.maxHeight > 0) list.add(new Pair<>("Resolution", () -> { c.minWidth = 0; c.maxWidth = 0; c.minHeight = 0; c.maxHeight = 0; }));
        if (c.minDuration > 0 || c.maxDuration > 0) list.add(new Pair<>("Duration", () -> { c.minDuration = 0; c.maxDuration = 0; }));
        if (c.quality != null) list.add(new Pair<>("Quality: " + c.quality, () -> c.quality = null));
        if (c.mediaType != null) list.add(new Pair<>("Type: " + c.mediaType, () -> c.mediaType = null));
        if (c.uploadStatus != null) list.add(new Pair<>("Upload: " + c.uploadStatus, () -> c.uploadStatus = null));
        if (c.archived != null) list.add(new Pair<>("Archived: " + (c.archived ? "Yes" : "No"), () -> c.archived = null));
        if (c.owned != null) list.add(new Pair<>("Owned: " + (c.owned ? "Yes" : "No"), () -> c.owned = null));
        if (c.hasLocation != null || c.boundSouth != null) list.add(new Pair<>("Location", () -> { c.hasLocation = null; c.boundSouth = null; c.boundWest = null; c.boundNorth = null; c.boundEast = null; }));
        if (c.favorite != null) list.add(new Pair<>("Favorite: " + (c.favorite ? "Yes" : "No"), () -> c.favorite = null));
        if (c.excludeShared) list.add(new Pair<>("Excl. Shared", () -> c.excludeShared = false));
        if (c.excludeFavorites) list.add(new Pair<>("Excl. Favs", () -> c.excludeFavorites = false));
        if (!c.sortBySize) list.add(new Pair<>("Sort: Default", () -> c.sortBySize = true));
        return list;
    }

    private static void populateAlbumCheckboxes(Activity a, Theme theme, LinearLayout content, Runnable updateBadge, boolean isExclude, Runnable onFilterChanged) {
        content.removeAllViews();
        // One snapshot per build: the album list is replaced from a background thread on reload.
        List<StorageScanner.AlbumInfo> albums = availableAlbums;
        if (albums.isEmpty()) { content.addView(tv(a, "No albums loaded.", 12.5f, theme.textSecondary, false)); return; }
        List<String> list = isExclude ? currentCriteria.albumsExclude : currentCriteria.albumsInclude;
        float d = a.getResources().getDisplayMetrics().density;
        List<String> titles = new ArrayList<>(albums.size());
        for (StorageScanner.AlbumInfo alb : albums) titles.add(alb.title);
        LinearLayout rows = col(a);
        SimpleConsumer fill = query -> {
            rows.removeAllViews();
            // Ticked albums are listed first, so a selection stays visible in a long list.
            List<Boolean> ticked = new ArrayList<>(albums.size());
            for (StorageScanner.AlbumInfo alb : albums) ticked.add(list.contains(alb.mediaKey));
            List<Integer> order = AlbumSearch.order(titles, ticked, query);
            for (int idx : order) {
                StorageScanner.AlbumInfo alb = albums.get(idx);
                CheckBox cb = new CheckBox(a);
                cb.setText(isExclude ? "Exclude: " + alb.title : alb.title + " (" + alb.itemCount + ")");
                cb.setTextColor(theme.textPrimary); cb.setChecked(ticked.get(idx));
                cb.setOnCheckedChangeListener((b, c) -> {
                    if (c) { if (!list.contains(alb.mediaKey)) list.add(alb.mediaKey); } else list.remove(alb.mediaKey);
                    updateBadge.run(); if (onFilterChanged != null) onFilterChanged.run();
                });
                rows.addView(cb);
            }
            if (order.isEmpty()) rows.addView(tv(a, "No albums match.", 12.5f, theme.textSecondary, false));
        };
        if (albums.size() >= AlbumSearch.MIN_ALBUMS_FOR_SEARCH) {
            EditText etSearch = createFilterInput(a, d, theme, "Search albums...", false);
            attachTextWatcher(etSearch, fill, null, 0);
            content.addView(etSearch);
        }
        content.addView(rows);
        fill.accept("");
    }

    private static View addRadioFilterCard(Activity a, LinearLayout cont, float d, Theme t, Set<String> exp,
                                           String title, String sub, FilterStateProvider badge, String[] labels,
                                           int selIdx, OnRadioSelected onSelect, Runnable onFilterChanged) {
        return addFilterCard(a, cont, d, t, exp, title, sub, badge, (content, updateBadge) ->
                content.addView(createRadioGroup(a, labels, selIdx, t, idx -> {
                    onSelect.onSelected(idx); updateBadge.run(); if (onFilterChanged != null) onFilterChanged.run();
                })));
    }

    private static View addTriBoolFilterCard(Activity a, LinearLayout cont, float d, Theme t, Set<String> exp,
                                             String title, String sub, Boolean val, String posLbl, String negLbl,
                                             String opt1, String opt2, BoolSetter setter, Runnable onFilterChanged) {
        return addRadioFilterCard(a, cont, d, t, exp, title, sub,
                () -> Boolean.TRUE.equals(val) ? posLbl : Boolean.FALSE.equals(val) ? negLbl : null,
                new String[]{"Any", opt1, opt2},
                Boolean.TRUE.equals(val) ? 1 : Boolean.FALSE.equals(val) ? 2 : 0,
                idx -> setter.set(idx == 1 ? Boolean.TRUE : idx == 2 ? Boolean.FALSE : null), onFilterChanged);
    }
    private interface BoolSetter { void set(Boolean b); }

    private static View addCheckFilterCard(Activity a, LinearLayout cont, float d, Theme t, Set<String> exp,
                                           String title, String sub, FilterStateProvider badge, String cbLabel,
                                           boolean checked, BoolCallback onChanged, Runnable onFilterChanged) {
        return addFilterCard(a, cont, d, t, exp, title, sub, badge, (content, updateBadge) -> {
            CheckBox cb = new CheckBox(a); cb.setText(cbLabel); cb.setTextColor(t.textPrimary); cb.setChecked(checked);
            cb.setOnCheckedChangeListener((b, c) -> { onChanged.onChanged(c); updateBadge.run(); if (onFilterChanged != null) onFilterChanged.run(); });
            content.addView(cb);
        });
    }

    private static View addRegexFilterCard(Activity a, LinearLayout cont, float d, Theme t, Set<String> exp,
                                           String title, String sub, FilterStateProvider badge, String hint, String initVal, String matchType,
                                           SimpleConsumer onRegex, SimpleConsumer onMatchType, Runnable onFilterChanged) {
        return addFilterCard(a, cont, d, t, exp, title, sub, badge, (content, updateBadge) -> {
            content.addView(boundInput(a, d, t, hint, initVal, s -> { onRegex.accept(s); updateBadge.run(); }, onFilterChanged, false));
            content.addView(createRadioGroup(a, new String[]{"Include Matches", "Exclude Matches"},
                    "include".equals(matchType) ? 0 : 1, t, idx -> {
                        onMatchType.accept(idx == 0 ? "include" : "exclude"); updateBadge.run(); if (onFilterChanged != null) onFilterChanged.run();
                    }));
        });
    }

    private static EditText boundInput(Activity a, float d, Theme t, String hint, String init, SimpleConsumer onChange, Runnable onDebounced, boolean compact) {
        EditText et = createFilterInput(a, d, t, hint, compact);
        if (init != null && !init.isEmpty()) et.setText(init);
        attachTextWatcher(et, onChange, onDebounced, compact ? 450 : 450);
        return et;
    }

    private static void attachTextWatcher(EditText et, SimpleConsumer onChange, Runnable onDebounced, int delayMs) {
        et.addTextChangedListener(new TextWatcher() {
            Runnable pending;
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                if (onChange != null) onChange.accept(s.toString());
                if (onDebounced != null) { if (pending != null) MAIN_HANDLER.removeCallbacks(pending); pending = onDebounced; MAIN_HANDLER.postDelayed(pending, delayMs); }
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private static Map<String, View> build21FiltersAccordion(Activity a, LinearLayout container, float d, Theme t, Runnable onFilterChanged) {
        container.removeAllViews();
        Set<String> exp = new HashSet<>(); Map<String, View> cards = new LinkedHashMap<>();
        LinearLayout[] incContent = new LinearLayout[1], excContent = new LinearLayout[1];
        Runnable[] incBadge = new Runnable[1], excBadge = new Runnable[1];

        cards.put("includeAlbums", addFilterCard(a, container, d, t, exp, "Select Albums", "Target specific albums (Albums source)",
                () -> currentCriteria.albumsInclude.isEmpty() ? null : currentCriteria.albumsInclude.size() + " selected",
                (c, u) -> { incContent[0] = c; incBadge[0] = u; populateAlbumCheckboxes(a, t, c, u, false, onFilterChanged); }));
        cards.put("search", addFilterCard(a, container, d, t, exp, "Search Query", "Query search results",
                () -> nonEmptyOrNull(currentCriteria.searchQuery) != null ? "\"" + currentCriteria.searchQuery.trim() + "\"" : null,
                (c, u) -> c.addView(boundInput(a, d, t, "Enter search query...", currentCriteria.searchQuery, s -> { currentCriteria.searchQuery = s; u.run(); }, onFilterChanged, false))));
        cards.put("excludeAlbums", addFilterCard(a, container, d, t, exp, "Exclude Albums", "Omit media present in selected albums",
                () -> currentCriteria.albumsExclude.isEmpty() ? null : currentCriteria.albumsExclude.size() + " excluded",
                (c, u) -> { excContent[0] = c; excBadge[0] = u; populateAlbumCheckboxes(a, t, c, u, true, onFilterChanged); }));

        cards.put("dateInterval", addFilterCard(a, container, d, t, exp, "Date Interval", "Filter by capture or upload timestamps",
                () -> currentCriteria.lowerBoundaryDate > 0 && currentCriteria.higherBoundaryDate > 0
                        ? fmt("yyyy/MM/dd", currentCriteria.lowerBoundaryDate) + " - " + fmt("yyyy/MM/dd", currentCriteria.higherBoundaryDate)
                        : currentCriteria.lowerBoundaryDate > 0 ? "From " + fmt("yyyy/MM/dd", currentCriteria.lowerBoundaryDate)
                        : currentCriteria.higherBoundaryDate > 0 ? "To " + fmt("yyyy/MM/dd", currentCriteria.higherBoundaryDate) : null,
                (c, u) -> {
                    addHorizontalOrStackedInputs(a, c, d,
                            createDateTimePickerRow(a, d, t, "From Date & Time:", currentCriteria.lowerBoundaryDate, ms -> { currentCriteria.lowerBoundaryDate = ms; u.run(); if (onFilterChanged != null) onFilterChanged.run(); }),
                            createDateTimePickerRow(a, d, t, "To Date & Time:", currentCriteria.higherBoundaryDate, ms -> { currentCriteria.higherBoundaryDate = ms; u.run(); if (onFilterChanged != null) onFilterChanged.run(); }));
                    c.addView(createRadioGroup(a, new String[]{"Include Range", "Exclude Range"}, "include".equals(currentCriteria.intervalType) ? 0 : 1, t,
                            idx -> { currentCriteria.intervalType = idx == 0 ? "include" : "exclude"; u.run(); if (onFilterChanged != null) onFilterChanged.run(); }));
                    c.addView(createRadioGroup(a, new String[]{"Date Taken", "Date Uploaded"}, "taken".equals(currentCriteria.dateType) ? 0 : 1, t,
                            idx -> { currentCriteria.dateType = idx == 0 ? "taken" : "uploaded"; u.run(); if (onFilterChanged != null) onFilterChanged.run(); }));
                }));

        cards.put("filename", addRegexFilterCard(a, container, d, t, exp, "Filename", "Regex matching on file name",
                () -> nonEmptyOrNull(currentCriteria.fileNameRegex), "Regex (e.g. ^IMG_.*\\.jpg$)",
                currentCriteria.fileNameRegex, currentCriteria.fileNameMatchType, s -> currentCriteria.fileNameRegex = s, s -> currentCriteria.fileNameMatchType = s, onFilterChanged));
        cards.put("description", addRegexFilterCard(a, container, d, t, exp, "Description", "Regex matching on caption/EXIF",
                () -> nonEmptyOrNull(currentCriteria.descriptionRegex), "Regex (e.g. vacation)",
                currentCriteria.descriptionRegex, currentCriteria.descriptionMatchType, s -> currentCriteria.descriptionRegex = s, s -> currentCriteria.descriptionMatchType = s, onFilterChanged));

        cards.put("space", addRadioFilterCard(a, container, d, t, exp, "Space", "Filter storage quota impact",
                () -> currentCriteria.space == StorageScanner.SpaceFilter.CONSUMING ? "Consuming Quota" : currentCriteria.space == StorageScanner.SpaceFilter.NON_CONSUMING ? "Non-Consuming" : null,
                new String[]{"Any", "Consuming Quota", "Non-Consuming (Free / 0 B)"},
                currentCriteria.space == StorageScanner.SpaceFilter.CONSUMING ? 1 : currentCriteria.space == StorageScanner.SpaceFilter.NON_CONSUMING ? 2 : 0,
                idx -> currentCriteria.space = idx == 1 ? StorageScanner.SpaceFilter.CONSUMING : idx == 2 ? StorageScanner.SpaceFilter.NON_CONSUMING : StorageScanner.SpaceFilter.ANY, onFilterChanged));

        cards.put("similarity", addFilterCard(a, container, d, t, exp, "Similarity", "Group visually similar images via perceptual hashing",
                () -> currentCriteria.similarityThreshold > 0 ? "Threshold " + currentCriteria.similarityThreshold : null,
                (c, u) -> {
                    TextView note = tv(a, "Calculates 64-bit dHash/aHash distances between thumbnails to cluster duplicates.\nTip: Filter by Size, Date or Album first to quickly cluster candidates.", 11.5f, t.textSecondary, false);
                    note.setPadding(0, 0, 0, dp(d, 6)); c.addView(note);
                    addHorizontalOrStackedInputs(a, c, d,
                            boundInput(a, d, t, "Threshold (0.01 - 1.0, e.g. 0.90)", currentCriteria.similarityThreshold > 0 ? String.valueOf(currentCriteria.similarityThreshold) : "",
                                    s -> { currentCriteria.similarityThreshold = parseFloatOrZero(s); u.run(); }, onFilterChanged, false),
                            boundInput(a, d, t, "Compare Limit (100 - 50000, default: 5000)", String.valueOf(DuplicateFinder.clampCompareLimit(currentCriteria.compareLimit)),
                                    s -> { int n = parseIntOrZero(s.trim()); currentCriteria.compareLimit = n > 0 ? DuplicateFinder.clampCompareLimit(n) : DuplicateFinder.DEFAULT_COMPARE_LIMIT; u.run(); }, onFilterChanged, false));
                }));

        cards.put("size", addFilterCard(a, container, d, t, exp, "Size", "Filter by file size (bytes or e.g. 5MB, 1.5GB)",
                () -> (currentCriteria.lowerBoundarySize > 0 && currentCriteria.higherBoundarySize > 0)
                        ? StorageScanner.formatBytes(currentCriteria.lowerBoundarySize) + " - " + StorageScanner.formatBytes(currentCriteria.higherBoundarySize)
                        : currentCriteria.lowerBoundarySize > 0 ? "> " + StorageScanner.formatBytes(currentCriteria.lowerBoundarySize)
                        : currentCriteria.higherBoundarySize > 0 ? "< " + StorageScanner.formatBytes(currentCriteria.higherBoundarySize) : null,
                (c, u) -> addHorizontalOrStackedInputs(a, c, d,
                        boundInput(a, d, t, "More Than (e.g. 5MB, 5000000)", currentCriteria.lowerBoundarySize > 0 ? StorageScanner.formatBytes(currentCriteria.lowerBoundarySize) : "", s -> { currentCriteria.lowerBoundarySize = parseBytesInput(s); u.run(); }, onFilterChanged, false),
                        boundInput(a, d, t, "Less Than (e.g. 50MB, 50000000)", currentCriteria.higherBoundarySize > 0 ? StorageScanner.formatBytes(currentCriteria.higherBoundarySize) : "", s -> { currentCriteria.higherBoundarySize = parseBytesInput(s); u.run(); }, onFilterChanged, false))));

        cards.put("resolution", addFilterCard(a, container, d, t, exp, "Resolution", "Width and height in pixels",
                () -> (currentCriteria.minWidth > 0 || currentCriteria.maxWidth > 0 || currentCriteria.minHeight > 0 || currentCriteria.maxHeight > 0) ? "Resolution set" : null,
                (c, u) -> {
                    addHorizontalOrStackedInputs(a, c, d,
                            boundInput(a, d, t, "Min Width (px)", currentCriteria.minWidth > 0 ? String.valueOf(currentCriteria.minWidth) : "", s -> { currentCriteria.minWidth = parseIntOrZero(s); u.run(); }, onFilterChanged, false),
                            boundInput(a, d, t, "Max Width (px)", currentCriteria.maxWidth > 0 ? String.valueOf(currentCriteria.maxWidth) : "", s -> { currentCriteria.maxWidth = parseIntOrZero(s); u.run(); }, onFilterChanged, false));
                    addHorizontalOrStackedInputs(a, c, d,
                            boundInput(a, d, t, "Min Height (px)", currentCriteria.minHeight > 0 ? String.valueOf(currentCriteria.minHeight) : "", s -> { currentCriteria.minHeight = parseIntOrZero(s); u.run(); }, onFilterChanged, false),
                            boundInput(a, d, t, "Max Height (px)", currentCriteria.maxHeight > 0 ? String.valueOf(currentCriteria.maxHeight) : "", s -> { currentCriteria.maxHeight = parseIntOrZero(s); u.run(); }, onFilterChanged, false));
                }));

        cards.put("duration", addFilterCard(a, container, d, t, exp, "Duration", "Video length in seconds",
                () -> (currentCriteria.minDuration > 0 || currentCriteria.maxDuration > 0) ? "Duration set" : null,
                (c, u) -> addHorizontalOrStackedInputs(a, c, d,
                        boundInput(a, d, t, "Min Duration (s)", currentCriteria.minDuration > 0 ? String.valueOf(currentCriteria.minDuration) : "", s -> { currentCriteria.minDuration = parseFloatOrZero(s); u.run(); }, onFilterChanged, false),
                        boundInput(a, d, t, "Max Duration (s)", currentCriteria.maxDuration > 0 ? String.valueOf(currentCriteria.maxDuration) : "", s -> { currentCriteria.maxDuration = parseFloatOrZero(s); u.run(); }, onFilterChanged, false))));

        cards.put("quality", addRadioFilterCard(a, container, d, t, exp, "Quality", "Storage saver vs original quality",
                () -> "original".equals(currentCriteria.quality) ? "Original" : "storage-saver".equals(currentCriteria.quality) ? "Storage Saver" : null,
                new String[]{"Any", "Original", "Storage Saver"}, "original".equals(currentCriteria.quality) ? 1 : "storage-saver".equals(currentCriteria.quality) ? 2 : 0,
                idx -> currentCriteria.quality = idx == 1 ? "original" : idx == 2 ? "storage-saver" : null, onFilterChanged));
        cards.put("type", addRadioFilterCard(a, container, d, t, exp, "Type", "Image, video, or live photo",
                () -> "image".equals(currentCriteria.mediaType) ? "Images" : "video".equals(currentCriteria.mediaType) ? "Videos" : "live".equals(currentCriteria.mediaType) ? "Live Photos" : null,
                new String[]{"Any", "Images", "Videos", "Live Photos"}, "image".equals(currentCriteria.mediaType) ? 1 : "video".equals(currentCriteria.mediaType) ? 2 : "live".equals(currentCriteria.mediaType) ? 3 : 0,
                idx -> currentCriteria.mediaType = idx == 1 ? "image" : idx == 2 ? "video" : idx == 3 ? "live" : null, onFilterChanged));
        cards.put("uploadStatus", addRadioFilterCard(a, container, d, t, exp, "Upload Status", "Full vs partial backup",
                () -> "full".equals(currentCriteria.uploadStatus) ? "Full" : "partial".equals(currentCriteria.uploadStatus) ? "Partial" : null,
                new String[]{"Any", "Full", "Partial"}, "full".equals(currentCriteria.uploadStatus) ? 1 : "partial".equals(currentCriteria.uploadStatus) ? 2 : 0,
                idx -> currentCriteria.uploadStatus = idx == 1 ? "full" : idx == 2 ? "partial" : null, onFilterChanged));
        cards.put("archive", addTriBoolFilterCard(a, container, d, t, exp, "Archived", "Archive status", currentCriteria.archived, "Archived", "Unarchived", "Yes", "No", v -> currentCriteria.archived = v, onFilterChanged));
        cards.put("owned", addTriBoolFilterCard(a, container, d, t, exp, "Ownership", "Owned vs not owned", currentCriteria.owned, "Owned", "Not Owned", "Owned", "Not Owned", v -> currentCriteria.owned = v, onFilterChanged));

        cards.put("location", addFilterCard(a, container, d, t, exp, "Location", "GPS coordinates & geographic area",
                () -> Boolean.TRUE.equals(currentCriteria.hasLocation) ? "Has Location" : Boolean.FALSE.equals(currentCriteria.hasLocation) ? "No Location"
                        : (currentCriteria.boundSouth != null || currentCriteria.boundNorth != null) ? "Geo Bounded" : null,
                (c, u) -> {
                    c.addView(createRadioGroup(a, new String[]{"Any", "Has Location", "No Location"},
                            Boolean.TRUE.equals(currentCriteria.hasLocation) ? 1 : Boolean.FALSE.equals(currentCriteria.hasLocation) ? 2 : 0, t,
                            idx -> { currentCriteria.hasLocation = idx == 1 ? Boolean.TRUE : idx == 2 ? Boolean.FALSE : null; u.run(); if (onFilterChanged != null) onFilterChanged.run(); }));
                    c.addView(boundInput(a, d, t, "South Latitude (-90 to 90)", currentCriteria.boundSouth != null ? String.valueOf(currentCriteria.boundSouth) : "", s -> { currentCriteria.boundSouth = parseDoubleOrNull(s); u.run(); }, onFilterChanged, false));
                    c.addView(boundInput(a, d, t, "North Latitude (-90 to 90)", currentCriteria.boundNorth != null ? String.valueOf(currentCriteria.boundNorth) : "", s -> { currentCriteria.boundNorth = parseDoubleOrNull(s); u.run(); }, onFilterChanged, false));
                }));

        cards.put("favorite", addTriBoolFilterCard(a, container, d, t, exp, "Favorite", "Favorite / starred status", currentCriteria.favorite, "Favorited", "Not Favorited", "Yes", "No", v -> currentCriteria.favorite = v, onFilterChanged));
        cards.put("excludeShared", addCheckFilterCard(a, container, d, t, exp, "Exclude Shared", "Omit shared links", () -> currentCriteria.excludeShared ? "Active" : null, "Exclude Shared Links", currentCriteria.excludeShared, c -> currentCriteria.excludeShared = c, onFilterChanged));
        cards.put("excludeFavorites", addCheckFilterCard(a, container, d, t, exp, "Exclude Favorites", "Omit favorited items", () -> currentCriteria.excludeFavorites ? "Active" : null, "Exclude Favorites", currentCriteria.excludeFavorites, c -> currentCriteria.excludeFavorites = c, onFilterChanged));
        cards.put("sortBySize", addCheckFilterCard(a, container, d, t, exp, "Sorting", "Result sort order", () -> currentCriteria.sortBySize ? "Sort by size" : null, "Sort by size", currentCriteria.sortBySize, c -> currentCriteria.sortBySize = c, onFilterChanged));

        sRepopulateAlbumCardsRunnable = () -> a.runOnUiThread(() -> {
            if (incContent[0] != null) populateAlbumCheckboxes(a, t, incContent[0], incBadge[0], false, onFilterChanged);
            if (excContent[0] != null) populateAlbumCheckboxes(a, t, excContent[0], excBadge[0], true, onFilterChanged);
        });
        return cards;
    }

    // ─── Actions Grid & Execution ───────────────────────────────────────────────
    private static void handleActionClickWithHint(Activity activity, TextView btn, String actionId, String actionLabel,
                                                  ItemsProvider itemsProvider, Runnable[] refreshRunner, float d, Theme theme) {
        if (btn.getAlpha() < 0.6f) {
            String hint = getActionDisabledHint(actionId, currentCriteria);
            toast(activity, hint != null ? hint : "Action not applicable for current source");
            return;
        }
        performActionClick(activity, actionId, actionLabel, itemsProvider, refreshRunner, d, theme);
    }

    private static void performActionClick(Activity activity, String actionId, String actionLabel,
                                           ItemsProvider itemsProvider, Runnable[] refreshRunner, float d, Theme theme) {
        if ("localClean".equals(actionId)) { showSafeLocalCleanDialog(activity, d, theme, refreshRunner); return; }
        if ("stampFolder".equals(actionId) || "offloadFolder".equals(actionId)) { showFolderToolDialog(activity, d, theme, "offloadFolder".equals(actionId)); return; }

        List<StorageScanner.MediaItem> items = itemsProvider.get();
        if (items.isEmpty()) {
            if ("toTrash".equals(actionId) && currentCriteria.source == StorageScanner.SourceType.ALBUMS && !currentCriteria.albumsInclude.isEmpty()) {
                String param = TextUtils.join(",", currentCriteria.albumsInclude);
                showActionConfirmDialog(activity, null, "Delete " + currentCriteria.albumsInclude.size() + " empty album(s)?", "Confirm",
                        () -> executeDbActionAsync(activity, actionId, items, param, refreshRunner));
                return;
            }
            toast(activity, "No matching items to perform " + actionLabel);
            return;
        }
        if ("exportDcim".equals(actionId)) {
            File latest = getLatestFailureFile();
            List<StorageScanner.MediaItem> failed = latest != null ? loadFailedItemsFromJson(latest) : Collections.emptyList();
            if (!failed.isEmpty()) {
                showM3DualActionDialog(activity, d, theme, "Retry Previous Failures?",
                        "Found " + failed.size() + " item(s) that failed in a previous export.\n\nWould you like to retry those failed items now, or export the " + items.size() + " selected items?",
                        "Retry Failed (" + failed.size() + ")", () -> { latest.delete(); exportItemsToDcim(activity, failed, d, theme, false); },
                        "Export Selected (" + items.size() + ")", () -> exportItemsToDcim(activity, items, d, theme, false));
                return;
            }
            exportItemsToDcim(activity, items, d, theme, false);
        } else if ("safeOffload".equals(actionId)) showSafeOffloadConfirmDialog(activity, items, d, theme);
        else if ("exportMetadata".equals(actionId)) {
            showM3DualActionDialog(activity, d, theme, "Export Metadata (CSV)",
                    "Choose the CSV export format for " + items.size() + " selected item(s).\n\n• Basic CSV includes filename, dates, dimensions, and size.\n• Full CSV adds locations, descriptions, and private URLs.",
                    "Basic CSV", () -> exportCsvFile(activity, items, false),
                    "Full CSV", () -> createM3MessageDialog(activity, "Save Full Metadata CSV?",
                            "Full CSV contains personal metadata and private media links. Save it to Downloads?", "Save", () -> exportCsvFile(activity, items, true), false).show());
        } else if ("toNewAlbum".equals(actionId)) showNewAlbumDialog(activity, items, refreshRunner, d, theme);
        else if ("toExistingAlbum".equals(actionId)) showAlbumPickerDialog(activity, items, refreshRunner, d, theme);
        else if ("removeFromAlbum".equals(actionId)) {
            String param = (currentCriteria.source == StorageScanner.SourceType.ALBUMS && !currentCriteria.albumsInclude.isEmpty()) ? TextUtils.join(",", currentCriteria.albumsInclude) : null;
            showActionConfirmDialog(activity, null, "Remove " + items.size() + " item(s) from album?", "Confirm", () -> executeDbActionAsync(activity, actionId, items, param, refreshRunner));
        } else if ("lock".equals(actionId)) confirmAndRunLock(activity, items, refreshRunner);
        else if ("unLock".equals(actionId)) confirmAndRunUnlock(activity, items, refreshRunner);
        else if ("setDateFromFilename".equals(actionId)) {
            showActionConfirmDialog(activity, null, "Update date from filename for " + items.size() + " item(s)?", "Confirm", () -> executeDbActionAsync(activity, actionId, items, null, refreshRunner));
        } else if ("toTrash".equals(actionId)) confirmAndRunTrash(activity, items, refreshRunner);
        else executeDbActionAsync(activity, actionId, items, null, refreshRunner);
    }

    private static void confirmAndRunLock(Activity activity, List<StorageScanner.MediaItem> items, Runnable[] refreshRunner) {
        int count = items.size(), accId = currentAccount != null ? currentAccount.accountId : -1;
        String msg = StorageScanner.isLockedFolderBackupEnabled(activity, accId)
                ? "These photos & videos will be hidden and won’t show up as you scroll through Google Photos or in other apps."
                : "These photos & videos will be hidden and won’t show up as you scroll through Google Photos or in other apps, and won’t be backed up.";
        showActionConfirmDialog(activity, count == 1 ? "Move to Locked Folder?" : "Move " + count + " items to Locked Folder?", msg, "Move", () -> {
            StorageScanner.AccountInfo capAcc = currentAccount; List<StorageScanner.MediaItem> capItems = new ArrayList<>(items);
            THREAD_POOL.execute(() -> {
                boolean local = false;
                if (capAcc != null) for (StorageScanner.MediaItem it : capItems) if (StorageScanner.resolveLocalFilePath(capAcc, it.dedupKey) != null) { local = true; break; }
                final boolean hasLocal = local;
                MAIN_HANDLER.post(() -> {
                    Runnable move = () -> { if (currentAccount == capAcc && !activity.isFinishing() && !activity.isDestroyed()) executeDbActionAsync(activity, "lock", capItems, null, refreshRunner); };
                    if (hasLocal) runWithAllFilesPermission(activity, move); else move.run();
                });
            });
        });
    }

    private static void confirmAndRunUnlock(Activity activity, List<StorageScanner.MediaItem> items, Runnable[] refreshRunner) {
        int count = items.size(), accId = currentAccount != null ? currentAccount.accountId : -1, localCount = 0;
        boolean lockerBackup = StorageScanner.isLockedFolderBackupEnabled(activity, accId);
        for (StorageScanner.MediaItem it : items) if (!lockerBackup || (!it.isCloudBackedUp && !StorageScanner.isItemCloudBackedUp(it))) localCount++;
        String msg = localCount == 0
                ? "These photos & videos will be moved out of Locked Folder and will appear in your Google Photos library."
                : "These photos & videos will no longer be hidden and can now show up as you scroll through Google Photos or in other apps.\n\n⚠️ Storage Notice:\n"
                        + (localCount == count ? "These items" : localCount + " of these items")
                        + " are stored locally only without cloud backup. Moving them out will place them into local device storage (under device folders, e.g. DCIM/Pictures) and will not appear in your cloud photos timeline until backed up.";
        showActionConfirmDialog(activity, count == 1 ? "Move out of Locked Folder?" : "Move " + count + " items out of Locked Folder?", msg, "Move out", () -> executeDbActionAsync(activity, "unLock", items, null, refreshRunner));
    }

    private static void confirmAndRunTrash(Activity activity, List<StorageScanner.MediaItem> items, Runnable[] refreshRunner) {
        String param = null, msg;
        if (currentCriteria.source == StorageScanner.SourceType.ALBUMS && !currentCriteria.albumsInclude.isEmpty()) {
            param = TextUtils.join(",", currentCriteria.albumsInclude);
            msg = "Move " + items.size() + " items to Trash and delete " + currentCriteria.albumsInclude.size() + " album(s)?";
        } else if (currentCriteria.source == StorageScanner.SourceType.SHARED) {
            msg = "Move " + items.size() + " items to Trash?\n\nNote: Items only inside shared conversations or un-saved shared albums cannot be trashed here — leave the conversation or use Remove from Album instead.";
        } else msg = "Move " + items.size() + " items to Trash?";
        final String albumKeys = param;
        showActionConfirmDialog(activity, null, msg, "Confirm", () -> executeDbActionAsync(activity, "toTrash", items, albumKeys, refreshRunner));
    }

    private static LinearLayout buildActionButtonsGrid(Activity activity, float d, Theme theme, ItemsProvider itemsProvider,
                                                       Runnable[] refreshRunner, Map<String, TextView> out) {
        LinearLayout container = col(activity);
        boolean isLarge = PhenotypeFlagManager.isLargeScreen(activity), isLand = isLargeLand(activity);
        int cols = isLarge ? (isLand ? 4 : 3) : 2;
        if (!isLarge) { pad(container, dp(d, 12), dp(d, 10), dp(d, 12), dp(d, 8)); container.setBackground(outlinedDrawable(theme.surfaceContainer, theme.cardBorder, Math.max(1, dp(d, 1)), 16 * d)); }
        for (int g = 0; g < ACTION_GROUPS.length; g++) {
            String[][] group = ACTION_GROUPS[g];
            if (!isLarge) {
                TextView tvCat = tv(activity, group[0][1], 11.5f, theme.textSecondary, true);
                tvCat.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                tvCat.setPadding(dp(d, 2), g == 0 ? 0 : dp(d, 8), 0, dp(d, 6)); container.addView(tvCat);
            }
            int itemCount = group.length - 1; LinearLayout curRow = null;
            for (int idx = 0; idx < itemCount; idx++) {
                if (idx % cols == 0) { curRow = row(activity); curRow.setBaselineAligned(false); curRow.setLayoutParams(margins(lp(MATCH, WRAP), 0, 0, 0, dp(d, 6))); container.addView(curRow); }
                String[] def = group[idx + 1]; String id = def[0], label = def[1];
                boolean prim = "safeOffload".equals(id) || "exportDcim".equals(id), trash = "toTrash".equals(id);
                int fg = prim ? theme.onPrimaryContainer : (trash ? dangerFg(theme) : theme.textPrimary);
                int bg = prim ? theme.primaryContainer : (trash ? dangerBg(theme) : (isLarge ? theme.surfaceContainer : theme.card));
                int stroke = prim ? theme.cardBorderActive : theme.cardBorder;
                int tint = prim ? theme.onPrimaryContainer : (trash ? dangerFg(theme) : theme.primary);
                TextView btn = smallPill(activity, d, theme, label, bg, fg, stroke, 12f, isLand ? 11.5f : 12.5f, isLand ? 36 : 44, isLand ? 8 : 11, isLand ? 6 : 10, null);
                btn.setGravity(Gravity.CENTER_VERTICAL | Gravity.START); btn.setSingleLine(false); btn.setMaxLines(2); btn.setEllipsize(TextUtils.TruncateAt.END);
                btn.setLineSpacing(0f, 0.95f);
                setLeftIcon(btn, Integer.parseInt(def[2]), tint, d, 15, 7);
                btn.setLayoutParams(margins(lp(0, MATCH, 1f), 0, 0, idx % cols != cols - 1 ? dp(d, 6) : 0, 0));
                btn.setOnClickListener(v -> handleActionClickWithHint(activity, btn, id, label, itemsProvider, refreshRunner, d, theme));
                if (out != null) out.put(id, btn); if (curRow != null) curRow.addView(btn);
            }
            int rem = itemCount % cols;
            if (rem != 0 && curRow != null) for (int r = rem; r < cols; r++) {
                View sp = new View(activity); sp.setLayoutParams(margins(lp(0, 0, 1f), 0, 0, r < cols - 1 ? dp(d, 6) : 0, 0)); curRow.addView(sp);
            }
        }
        return container;
    }

    private static String getActionDisabledHint(String id, StorageScanner.FilterCriteria c) {
        switch (id) {
            case "toTrash": return "Items are already in Trash";
            case "restoreTrash": return "Source must be Trash to restore items";
            case "toArchive": return c.source == StorageScanner.SourceType.LOCKED ? "Cannot archive items in Locked Folder" : "Items are already archived";
            case "unArchive": return "Items are not archived";
            case "toFavorite": return c.source == StorageScanner.SourceType.LOCKED ? "Cannot favorite items in Locked Folder" : "Items are already favorited";
            case "unFavorite": return "Items are not favorited";
            case "removeFromAlbum": return "Source must be Albums with an active album selected";
            case "lock": return c.source == StorageScanner.SourceType.LOCKED ? "Items are already in Locked Folder" : (c.source == StorageScanner.SourceType.TRASH ? "Cannot move Trash items to Locked Folder" : null);
            case "unLock": return "Source must be Locked Folder to unlock items";
            case "setDateFromFilename": return "Cannot update date for items in Trash";
            case "toNewAlbum": case "toExistingAlbum": return c.source == StorageScanner.SourceType.TRASH ? "Cannot add Trash items to albums" : null;
            default: return null;
        }
    }

    private static void updateActionStates(StorageScanner.SourceType src, StorageScanner.FilterCriteria crit, Map<String, TextView> btns) {
        if (btns == null || btns.isEmpty()) return;
        boolean locked = src == StorageScanner.SourceType.LOCKED, trash = src == StorageScanner.SourceType.TRASH;
        boolean archOnly = Boolean.TRUE.equals(crit.archived), archExcl = Boolean.FALSE.equals(crit.archived);
        boolean favOnly = Boolean.TRUE.equals(crit.favorite) || src == StorageScanner.SourceType.FAVORITES, favExcl = Boolean.FALSE.equals(crit.favorite) || crit.excludeFavorites;
        setActionState(btns.get("toNewAlbum"), !trash); setActionState(btns.get("toExistingAlbum"), !trash);
        setActionState(btns.get("removeFromAlbum"), !locked && src == StorageScanner.SourceType.ALBUMS && !crit.albumsInclude.isEmpty());
        setActionState(btns.get("toTrash"), !trash); setActionState(btns.get("restoreTrash"), trash);
        setActionState(btns.get("toArchive"), !locked && !trash && !archOnly); setActionState(btns.get("unArchive"), !locked && !trash && !archExcl);
        setActionState(btns.get("toFavorite"), !locked && !trash && !favOnly); setActionState(btns.get("unFavorite"), !locked && !trash && !favExcl);
        setActionState(btns.get("lock"), !trash && !locked); setActionState(btns.get("unLock"), locked);
        setActionState(btns.get("setDateFromFilename"), !trash);
        for (String id : new String[]{"localClean", "stampFolder", "offloadFolder", "exportMetadata"}) setActionState(btns.get(id), true);
    }

    private static void setActionState(TextView btn, boolean enabled) { if (btn != null) btn.setAlpha(enabled ? 1f : 0.35f); }

    private static void showNewAlbumDialog(Activity a, List<StorageScanner.MediaItem> items, Runnable[] refreshRunner, float d, Theme t) {
        LinearLayout c = col(a); EditText et = createFilterInput(a, d, t, "Album title...", false);
        et.setLayoutParams(margins(lp(MATCH, WRAP), 0, dp(d, 4), 0, dp(d, 8))); c.addView(et);
        createM3ActionDialog(a, "Add " + items.size() + " items to New Album", c, "Create & Add", () -> {
            String title = et.getText() != null ? et.getText().toString().trim() : "";
            if (title.isEmpty()) toast(a, "Please enter an album title"); else executeDbActionAsync(a, "toNewAlbum", items, title, refreshRunner);
        }, false).show();
    }

    private static void showAlbumPickerDialog(Activity a, List<StorageScanner.MediaItem> items, Runnable[] refreshRunner, float d, Theme t) {
        LinearLayout content = col(a), albumList = col(a);
        EditText etSearch = createFilterInput(a, d, t, "Search album...", false); content.addView(etSearch);
        content.addView(makeScrollPane(a, albumList, 0, 0, 0, 0, margins(lp(MATCH, dp(d, 260)), 0, dp(d, 6), 0, 0)));
        Dialog dlg = createM3Dialog(a, "Select Album (" + items.size() + " items)", content);
        THREAD_POOL.execute(() -> {
            List<StorageScanner.AlbumInfo> allAlbums = StorageScanner.getAvailableAlbums(currentAccount);
            MAIN_HANDLER.post(() -> {
                Runnable populate = () -> {
                    albumList.removeAllViews();
                    String q = etSearch.getText() != null ? etSearch.getText().toString().trim().toLowerCase() : "";
                    int shown = 0;
                    for (StorageScanner.AlbumInfo alb : allAlbums) {
                        if (!q.isEmpty() && !alb.title.toLowerCase().contains(q)) continue;
                        shown++;
                        TextView r = smallPill(a, d, t, alb.title + " (" + alb.itemCount + ")", t.surfaceContainer, t.textPrimary, t.cardBorder, 10f, 13f, 42, 12, 10, () -> {
                            dlg.dismiss(); executeDbActionAsync(a, "toExistingAlbum", items, alb.mediaKey, refreshRunner);
                        });
                        r.setGravity(Gravity.START | Gravity.CENTER_VERTICAL); r.setLayoutParams(margins(lp(MATCH, WRAP), 0, 0, 0, dp(d, 4)));
                        albumList.addView(r);
                    }
                    if (shown == 0) { TextView empty = tv(a, "No albums found.", 12.5f, t.textSecondary, false); empty.setGravity(Gravity.CENTER); empty.setPadding(0, dp(d, 16), 0, dp(d, 16)); albumList.addView(empty); }
                };
                populate.run(); attachTextWatcher(etSearch, s -> populate.run(), null, 0);
            });
        });
        dlg.show();
    }

    private static String actionProgressTitle(String id) {
        switch (id) {
            case "toTrash": return "Moving to Trash"; case "restoreTrash": return "Restoring from Trash";
            case "lock": return "Moving to Locked Folder"; case "unLock": return "Moving out of Locked Folder";
            case "setDateFromFilename": return "Updating Dates from Filename";
            case "toArchive": return "Archiving Media"; case "unArchive": return "Un-Archiving Media";
            case "toFavorite": return "Adding to Favorites"; case "unFavorite": return "Removing from Favorites";
            case "toNewAlbum": case "toExistingAlbum": return "Adding to Album";
            case "safeOffload": return "Safe Offload"; default: return "Processing Media";
        }
    }

    private static void executeDbActionAsync(Activity activity, String actionId, List<StorageScanner.MediaItem> items, String param, Runnable[] refreshRunner) {
        int itemCount = items != null ? items.size() : 0; StorageScanner.AccountInfo capturedAcc = currentAccount;
        String actionTitle = actionProgressTitle(actionId);
        MAIN_HANDLER.post(() -> {
            if (sProgressBar != null) sProgressBar.setVisibility(View.VISIBLE);
            if (sTvProgressInfo != null) { sTvProgressInfo.setText("Processing " + itemCount + " items..."); sTvProgressInfo.setVisibility(View.VISIBLE); }
            if (itemCount >= 25 && activity != null && !activity.isFinishing()) toast(activity, actionTitle + " for " + itemCount + " items running in background.");
        });
        ExportForegroundService.startBatchAction(activity, new ExportForegroundService.BatchRequest(
                capturedAcc, actionId, actionTitle, items, param, res -> {
                    if (sProgressBar != null) sProgressBar.setVisibility(View.GONE);
                    if (sTvProgressInfo != null) { sTvProgressInfo.setText(""); sTvProgressInfo.setVisibility(View.GONE); }
                    if (!res.success && res.message != null && res.message.length() > 80 && activity != null && !activity.isFinishing() && !activity.isDestroyed())
                        createM3MessageDialog(activity, "Action Failed", res.message, "OK", () -> {}, false).show();
                    else if (activity != null && !activity.isFinishing()) toast(activity, res.message, !res.success);
                    if (res.success) {
                        if ("toTrash".equals(actionId) && currentCriteria.source == StorageScanner.SourceType.ALBUMS) currentCriteria.albumsInclude.clear();
                        THREAD_POOL.execute(() -> {
                            List<StorageScanner.AlbumInfo> updated = capturedAcc != null ? StorageScanner.getAvailableAlbums(capturedAcc) : null;
                            MAIN_HANDLER.post(() -> {
                                if (updated != null && currentAccount == capturedAcc) {
                                    availableAlbums = updated; if (sRepopulateAlbumCardsRunnable != null) sRepopulateAlbumCardsRunnable.run();
                                }
                                if (refreshRunner != null && refreshRunner[0] != null) refreshRunner[0].run();
                            });
                        });
                    }
                }));
    }

    private static void exportCsvFile(Activity activity, List<StorageScanner.MediaItem> items, boolean full) {
        THREAD_POOL.execute(() -> {
            try {
                File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (!dir.exists()) dir.mkdirs();
                String name = "Google_Photos_Toolkit_" + formatFileTimestamp() + ".csv";
                try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(new File(dir, name)), StandardCharsets.UTF_8), 65536)) {
                    StorageScanner.exportToCsv(items, full, bw);
                }
                MAIN_HANDLER.post(() -> toast(activity, "Saved CSV with " + items.size() + " items to Download/" + name, true));
            } catch (Throwable t) { MAIN_HANDLER.post(() -> toast(activity, "Export failed: " + t.getMessage())); }
        });
    }

    private static void sortMediaItems(List<StorageScanner.MediaItem> items, SortOrder order) {
        if (items == null || items.size() <= 1) return;
        Collections.sort(items, (a, b) -> {
            switch (order) {
                case DATE_ASC: return Long.compare(a.captureTimestamp, b.captureTimestamp);
                case SIZE_DESC: return Long.compare(b.sizeBytes, a.sizeBytes);
                case SIZE_ASC: return Long.compare(a.sizeBytes, b.sizeBytes);
                case QUOTA_DESC: int q = Long.compare(b.quotaBytes > 0 ? 1 : 0, a.quotaBytes > 0 ? 1 : 0); return q != 0 ? q : Long.compare(b.quotaBytes, a.quotaBytes);
                case NAME_ASC: return (a.filename != null ? a.filename : "").compareToIgnoreCase(b.filename != null ? b.filename : "");
                default: return Long.compare(b.captureTimestamp, a.captureTimestamp);
            }
        });
    }

    private static void showSortPickerDialog(Activity activity, Runnable onSortChanged, float d, Theme theme) {
        LinearLayout content = col(activity);
        content.addView(margins(tv(activity, "Choose sorting criteria for matched items:", 11.5f, theme.textSecondary, false), 0, 0, 0, dp(d, 10)));
        Dialog dlg = createM3Dialog(activity, "Sort Results By", content);
        for (SortOrder order : SortOrder.values()) {
            boolean cur = order == currentSortOrder;
            LinearLayout opt = pad(row(activity, Gravity.CENTER_VERTICAL), dp(d, 12), dp(d, 10));
            opt.setBackground(ripplePillDrawable(cur ? theme.primaryContainer : theme.surfaceContainer, 0x22888888, cur ? theme.cardBorderActive : theme.cardBorder, 0, 10 * d));
            opt.setLayoutParams(margins(lp(MATCH, WRAP), 0, 0, 0, dp(d, 6)));
            opt.addView(tv(activity, order.fullLabel, 12.5f, cur ? theme.onPrimaryContainer : theme.textPrimary, cur), lp(0, WRAP, 1f));
            if (cur) opt.addView(tv(activity, "✓", 13f, theme.primary, true));
            clickable(opt, () -> { currentSortOrder = order; dlg.dismiss(); if (onSortChanged != null) onSortChanged.run(); });
            content.addView(opt);
        }
        dlg.show();
    }

    // ─── Export Status, Safe Offload, Folder Tools, Smart Batch, Safe Clean ─────
    private static void showExportStatusPopup(Activity activity, float d, Theme theme) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        MediaExportEngine engine = MediaExportEngine.getInstance(activity);
        ExportSessionLedger.SessionSnapshot initSnap = engine.getSnapshot();
        LinearLayout pRoot = col(activity);
        TextView tvStatus = tv(activity, "Preparing...", 12f, theme.textSecondary, false); tvStatus.setPadding(0, dp(d, 2), 0, dp(d, 6));
        TextView tvDetail = tv(activity, "", 11f, theme.textSecondary, false); tvDetail.setPadding(0, dp(d, 1), 0, dp(d, 4)); tvDetail.setVisibility(View.GONE);
        ProgressBar pBar = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal); pBar.setMax(1000);
        if (Build.VERSION.SDK_INT >= 21) pBar.setProgressTintList(ColorStateList.valueOf(theme.primary));
        TextView tvHint = tv(activity, "Runs safely in the background via Android Foreground Service. Large files resume cleanly if interrupted.", 11f, theme.textSecondary, false);
        tvHint.setPadding(0, dp(d, 8), 0, dp(d, 12));
        pRoot.addView(tvStatus); pRoot.addView(tvDetail); pRoot.addView(pBar, lp(MATCH, dp(d, 6))); pRoot.addView(tvHint);

        Dialog dlg = createM3Dialog(activity, initSnap.deleteFromCloudAfter ? "Safe Offload" : "Exporting to DCIM", pRoot);
        LinearLayout btnRow = row(activity, Gravity.END | Gravity.CENTER_VERTICAL);
        TextView btnQueue = smallPill(activity, d, theme, "View Queue", theme.primaryContainer, theme.onPrimaryContainer, theme.cardBorderActive, 12f, 12f, 36, 12, 6, () -> {
            try { dlg.dismiss(); } catch (Throwable ignored) {} ExportQueueDialog.show(activity, d, theme);
        });
        TextView btnBg = smallPill(activity, d, theme, "Background", theme.surfaceContainer, theme.textPrimary, theme.cardBorder, 12f, 12f, 36, 12, 6, () -> {
            try { dlg.dismiss(); } catch (Throwable ignored) {} toast(activity, "Export continuing in background. Check notifications.");
        });
        margins(btnBg, dp(d, 8), 0, 0, 0);
        TextView[] btnCancelRef = new TextView[1];
        TextView btnCancel = smallPill(activity, d, theme, "Cancel", Color.TRANSPARENT, theme.textSecondary, Color.TRANSPARENT, 12f, 12f, 36, 12, 6, () -> {
            if (btnCancelRef[0] != null) btnCancelRef[0].setText("Cancelling..."); ExportForegroundService.cancelExport(activity);
        });
        margins(btnCancel, dp(d, 6), 0, 0, 0);
        btnCancelRef[0] = btnCancel;
        btnRow.addView(btnQueue); btnRow.addView(btnBg); btnRow.addView(btnCancel); pRoot.addView(btnRow);

        MediaExportEngine.EngineListener listener = new MediaExportEngine.EngineListener() {
            @Override public void onProgressUpdated(ExportSessionLedger.SessionSnapshot snap) {
                MAIN_HANDLER.post(() -> {
                    if (!dlg.isShowing()) return;
                    tvStatus.setText(MediaExportEngine.formatNotificationText(snap)[1]);
                    pBar.setProgress((int) Math.min(1000L, (snap.downloadedBytes * 1000L) / Math.max(1L, snap.totalEstimatedBytes)));
                    if (snap.activeEntries != null && !snap.activeEntries.isEmpty()) {
                        ExportSessionLedger.EntrySnapshot ae = snap.activeEntries.get(0);
                        int pct = ae.totalBytes > 0L ? (int) Math.min(100L, (ae.bytesDownloaded * 100L) / ae.totalBytes) : 0;
                        tvDetail.setText(ae.filename + " • " + MediaExportEngine.formatBytes(ae.bytesDownloaded)
                                + (ae.totalBytes > 0L ? " / " + MediaExportEngine.formatBytes(ae.totalBytes) + " (" + pct + "%)" : ""));
                        tvDetail.setVisibility(View.VISIBLE);
                    } else tvDetail.setVisibility(View.GONE);
                });
            }
            @Override public void onSessionFinished(ExportSessionLedger.SessionSnapshot snap) {
                MAIN_HANDLER.post(() -> {
                    if (dlg.isShowing()) try { dlg.dismiss(); } catch (Throwable ignored) {}
                    if (!activity.isFinishing() && !activity.isDestroyed() && snap.state == ExportSessionLedger.SessionState.COMPLETED) {
                        if (snap.failedCount == 0) {
                            toast(activity, snap.deleteFromCloudAfter
                                    ? "Safe Offload complete: Exported " + snap.doneCount + " item(s) & freed " + snap.trashedCount + " in cloud."
                                    : "Exported " + snap.doneCount + " item(s) to Pictures/GooglePhotos_Export", true);
                        } else ExportQueueDialog.show(activity, d, theme);
                    }
                });
            }
        };
        engine.addListener(listener); dlg.setOnDismissListener(x -> engine.removeListener(listener)); dlg.show();
        listener.onProgressUpdated(initSnap);
        MAIN_HANDLER.postDelayed(() -> {
            try { if (dlg.isShowing()) { dlg.dismiss(); toast(activity, "Export continuing in background. Check notifications."); } } catch (Throwable ignored) {}
        }, 6000);
    }

    private static void showSafeOffloadConfirmDialog(Activity a, List<StorageScanner.MediaItem> items, float d, Theme t) {
        if (a == null || items == null || items.isEmpty()) return;
        long total = 0; int quotaCnt = 0;
        for (StorageScanner.MediaItem it : items) { total += Math.max(0, it.sizeBytes); if (it.quotaBytes > 0) quotaCnt++; }
        String msg = "Safe Offload guarantees zero data loss:\n\n1. Original photos/videos will be exported to Pictures/GooglePhotos_Export.\n2. Download integrity is verified byte-by-byte.\n3. Dedup links are broken so future backups won't consume storage.\n4. Only successfully verified items are moved to Google Cloud Trash to free your storage quota.\n\nItems: " + items.size() + " (" + StorageScanner.formatBytes(total) + ")\n" + (quotaCnt > 0 ? "Quota-consuming items: " + quotaCnt + "\n\n" : "\n") + "Would you like to start Safe Offload?";
        createM3MessageDialog(a, "Safe Offload to Device", msg, "Start Safe Offload", () -> exportItemsToDcim(a, items, d, t, true), false).show();
    }

    private static String randomStampValue() { return "morphe-" + Long.toHexString(new SecureRandom().nextLong() & 0xFFFFFFFFL); }
    private static File defaultExportDirectory() { return new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "GooglePhotos_Export"); }

    private static EditText singleLineField(Activity a, float d, Theme theme, String value, String hint) {
        EditText et = createFilterInput(a, d, theme, hint, true);
        et.setText(value); et.setTextSize(13f); pad(et, dp(d, 10), dp(d, 8));
        et.setBackground(outlinedDrawable(theme.searchInputBg, theme.cardBorder, Math.max(1, dp(d, 1)), 10 * d));
        return et;
    }

    private static void runWithAllFilesPermission(Activity a, Runnable task) {
        if (Build.VERSION.SDK_INT >= 30 && !Environment.isExternalStorageManager()) AllFilesPermission.request(a, task); else task.run();
    }

    private static void showFolderToolDialog(Activity activity, float d, Theme theme, boolean offloadMode) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (offloadMode && currentAccount == null) { toast(activity, "No active Google Photos account"); return; }
        LinearLayout content = col(activity);
        String desc = offloadMode
                ? "Matches already-exported files in a folder against quota-consuming cloud originals, stamps them in place, schedules manual re-upload, and trashes originals once verified."
                : "Inserts a lossless metadata marker into supported JPEG, PNG, GIF, WebP, and ISO-BMFF (MP4/MOV/HEIC) files in place so Photos assigns new dedup keys without re-encoding.";
        content.addView(margins(tv(activity, desc, 12.5f, theme.textSecondary, false), 0, 0, 0, dp(d, 12)));
        EditText etFolder = singleLineField(activity, d, theme, defaultExportDirectory().getAbsolutePath(), "Folder path");
        content.addView(etFolder);
        EditText etTag = offloadMode ? null : singleLineField(activity, d, theme, randomStampValue(), "Comment / stamp value");
        if (!offloadMode) {
            LinearLayout tagRow = row(activity, Gravity.CENTER_VERTICAL); tagRow.setLayoutParams(margins(lp(MATCH, WRAP), 0, dp(d, 10), 0, 0));
            etTag.setLayoutParams(lp(0, WRAP, 1f));
            TextView btnRand = pillButton(activity, d, theme, "Randomize", theme.card, theme.textPrimary, theme.cardBorder, 14f, () -> etTag.setText(randomStampValue()));
            margins(btnRand, dp(d, 8), 0, 0, 0);
            tagRow.addView(etTag); tagRow.addView(btnRand); content.addView(tagRow);
        }
        StorageScanner.AccountInfo acc = currentAccount;
        createM3ActionDialog(activity, offloadMode ? "Offload Existing Folder" : "Stamp Folder", content, offloadMode ? "Match & Offload" : "Stamp Files", () -> {
            String path = etFolder.getText().toString().trim(), tag = etTag != null ? etTag.getText().toString().trim() : "";
            if (path.isEmpty() || (!offloadMode && tag.isEmpty())) { toast(activity, offloadMode ? "Enter a folder path" : "Enter a folder path and stamp value"); return; }
            runWithAllFilesPermission(activity, () -> {
                toast(activity, offloadMode ? "Scanning folder for quota matches..." : "Stamping folder...");
                THREAD_POOL.execute(() -> {
                    File dir = new File(path);
                    if (!dir.isDirectory()) { MAIN_HANDLER.post(() -> toast(activity, "Folder not found: " + path, true)); return; }
                    if (offloadMode) {
                        Map<StorageScanner.MediaItem, String> matched = StorageScanner.prepareOffloadFolderCandidates(activity, acc, dir, randomStampValue());
                        MAIN_HANDLER.post(() -> {
                            if (matched.isEmpty()) { toast(activity, "No matching quota-consuming cloud items found in " + dir.getName(), true); return; }
                            createM3MessageDialog(activity, "Start Offload Folder?",
                                    "Matched & stamped " + matched.size() + " file(s) against quota-consuming cloud originals.\n\nMorphe will schedule their re-upload and trash each original only after its quota-free copy is verified in Google Photos.",
                                    "Start Offload (" + matched.size() + ")", () -> {
                                        MediaExportEngine.getInstance(activity).prepareOffloadFolderSession(acc, matched);
                                        ExportForegroundService.startExport(activity); ExportQueueDialog.show(activity, d, theme);
                                    }, false).show();
                        });
                    } else {
                        File[] files = dir.listFiles(); int stamped = 0; List<String> scanned = new ArrayList<>();
                        if (files != null) for (File f : files) if (f.isFile()) try { if (DedupBreaker.tag(f, tag)) { stamped++; scanned.add(f.getAbsolutePath()); } } catch (Throwable ignored) {}
                        if (!scanned.isEmpty()) try { MediaScannerConnection.scanFile(activity.getApplicationContext(), scanned.toArray(new String[0]), null, null); } catch (Throwable ignored) {}
                        final int total = stamped; MAIN_HANDLER.post(() -> toast(activity, "Stamped " + total + " file(s) in " + dir.getName(), true));
                    }
                });
            });
        }, false).show();
    }

    private static long getFreeDeviceBytes() { return StorageScanner.getAvailableDeviceBytes(); }

    private static ToolkitBatchPlanner.BatchSelection selectSmartBatchKeys(Activity a, List<StorageScanner.MediaItem> items,
                                                                           long budgetBytes, boolean skipDone, Set<String> selectedOut) {
        selectedOut.clear();
        if (items == null || items.isEmpty() || budgetBytes <= 0L) return new ToolkitBatchPlanner.BatchSelection(Collections.emptyList(), 0L, 0, 0);
        Set<String> published = skipDone ? MediaExportEngine.getInstance(a).getLedger().getPublishedItemKeys() : Collections.emptySet();
        long[] sizes = new long[items.size()]; boolean[] skipped = new boolean[items.size()];
        for (int i = 0; i < items.size(); i++) {
            StorageScanner.MediaItem it = items.get(i);
            sizes[i] = it.sizeBytes > 0L ? it.sizeBytes : Math.max(0L, it.quotaBytes);
            skipped[i] = skipDone && published.contains(getItemKey(it));
        }
        ToolkitBatchPlanner.BatchSelection sel = ToolkitBatchPlanner.selectBatchIndices(sizes, skipped, budgetBytes, 0);
        for (Integer idx : sel.selectedIndices) if (idx != null && idx >= 0 && idx < items.size()) selectedOut.add(getItemKey(items.get(idx)));
        return sel;
    }

    private static void showSmartBatchPickerDialog(Activity a, float d, Theme theme, List<StorageScanner.MediaItem> items,
                                                   Set<String> selectedMediaKeys, Runnable onApplied) {
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        if (items == null || items.isEmpty()) { toast(a, "No scanned items to slice into a batch."); return; }
        long freeBytes = getFreeDeviceBytes();
        long autoBudget = ToolkitBatchPlanner.computeSafeBatchBudgetBytes(freeBytes, ToolkitBatchPlanner.DEFAULT_RESERVE_BYTES, 0L);
        String[] labels = {"Auto-Fit Free Space (<= " + StorageScanner.formatBytes(autoBudget) + ")", "Up to 5 GB Batch", "Up to 10 GB Batch", "Up to 20 GB Batch", "Up to 30 GB Batch"};
        String[] subs = {"Automatically packs items leaving 5 GB device reserve", "Quick 5 GB download batch", "Medium 10 GB download batch", "Large 20 GB download batch", "Extra-large 30 GB download batch"};
        long[] caps = {0L, 5L << 30, 10L << 30, 20L << 30, 30L << 30};

        LinearLayout layout = col(a);
        layout.addView(margins(tv(a, "Free device storage: " + StorageScanner.formatBytes(freeBytes) + " • Reserves 5 GB safely", 13f, theme.textSecondary, false), 0, 0, 0, dp(d, 12)));
        Dialog picker = createM3Dialog(a, "Smart Batch Slicer", layout);
        for (int i = 0; i < labels.length; i++) {
            final int idx = i; boolean prim = i == 0;
            LinearLayout opt = pad(col(a), dp(d, 14), dp(d, 10)); opt.setMinimumHeight(dp(d, 54));
            opt.setBackground(ripplePillDrawable(prim ? theme.cardActive : theme.surfaceContainer, 0x225AE3CF, prim ? theme.cardBorderActive : theme.cardBorder, prim ? dp(d, 2) : Math.max(1, dp(d, 1)), 14 * d));
            opt.setLayoutParams(margins(lp(MATCH, WRAP), 0, 0, 0, dp(d, 8)));
            opt.addView(tv(a, labels[i], 14.5f, prim ? theme.onPrimaryContainer : theme.textPrimary, true));
            opt.addView(tv(a, subs[i], 12f, prim ? theme.onPrimaryContainer : theme.textSecondary, false));
            clickable(opt, () -> {
                picker.dismiss();
                long budget = ToolkitBatchPlanner.computeSafeBatchBudgetBytes(freeBytes, ToolkitBatchPlanner.DEFAULT_RESERVE_BYTES, caps[idx]);
                ToolkitBatchPlanner.BatchSelection sel = selectSmartBatchKeys(a, items, budget, true, selectedMediaKeys);
                if (onApplied != null) onApplied.run();
                if (sel.selectedIndices.isEmpty()) { toast(a, "No items fit within " + StorageScanner.formatBytes(budget) + (sel.skippedTooLarge > 0 ? " (" + sel.skippedTooLarge + " too large)" : ""), true); return; }
                List<StorageScanner.MediaItem> batchItems = new ArrayList<>(sel.selectedIndices.size());
                for (Integer iv : sel.selectedIndices) if (iv != null && iv >= 0 && iv < items.size()) batchItems.add(items.get(iv));
                String summary = "Selected " + batchItems.size() + " item(s) totaling " + StorageScanner.formatBytes(sel.totalBytes) + "."
                        + (sel.skippedAlreadyDone > 0 ? "\n(" + sel.skippedAlreadyDone + " already exported skipped)" : "");
                showM3DualActionDialog(a, d, theme, "Batch Ready (" + StorageScanner.formatBytes(sel.totalBytes) + ")", summary + "\n\nChoose how to run this batch:",
                        "Start Safe Offload (Recommended)", () -> showSafeOffloadConfirmDialog(a, batchItems, d, theme),
                        "Export to DCIM Only", () -> exportItemsToDcim(a, batchItems, d, theme, false));
            });
            layout.addView(opt);
        }
        picker.show();
    }

    private static void showSafeLocalCleanDialog(Activity a, float d, Theme t, Runnable[] refreshRunner) {
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        StorageScanner.AccountInfo acc = currentAccount != null ? currentAccount : StorageScanner.getActiveAccount(a);
        if (acc == null) { toast(a, "No active Google Photos account found."); return; }
        toast(a, "Verifying Pictures/GooglePhotos_Export backups...");
        THREAD_POOL.execute(() -> {
            StorageScanner.LocalCleanScanResult res = StorageScanner.scanExportFolderForSafeClean(a, acc, false);
            MAIN_HANDLER.post(() -> {
                if (a.isFinishing() || a.isDestroyed()) return;
                if (res.errorMessage != null && !res.errorMessage.isEmpty()) { toast(a, "Safe Local Clean error: " + res.errorMessage, true); return; }
                if (res.safeFiles.isEmpty() && res.blockedFiles.isEmpty()) { toast(a, "Pictures/GooglePhotos_Export is already clean."); return; }
                int notUp = 0, stillQ = 0, inTrash = 0, pendUp = 0;
                for (StorageScanner.LocalExportFile f : res.blockedFiles) {
                    if (f.verdict == ToolkitBatchPlanner.LocalCleanVerdict.BLOCKED_STILL_QUOTA_CONSUMING) stillQ++;
                    else if (f.verdict == ToolkitBatchPlanner.LocalCleanVerdict.BLOCKED_TRASH_EXISTS) inTrash++;
                    else if (f.verdict == ToolkitBatchPlanner.LocalCleanVerdict.BLOCKED_UPLOAD_IN_PROGRESS) pendUp++;
                    else notUp++;
                }
                StringBuilder msg = new StringBuilder("Scans Pictures/GooglePhotos_Export against cloud backup state:\n\n")
                        .append("• Safe to clean (Verified 0-quota cloud copy): ").append(res.safeFiles.size()).append(" file(s) (").append(StorageScanner.formatBytes(res.safeBytes)).append(")\n")
                        .append("• Kept safe (Blocked): ").append(res.blockedFiles.size()).append(" file(s)");
                if (!res.blockedFiles.isEmpty()) {
                    List<String> parts = new ArrayList<>();
                    if (notUp > 0) parts.add(notUp + " un-uploaded"); if (pendUp > 0) parts.add(pendUp + " uploading");
                    if (stillQ > 0) parts.add(stillQ + " still quota"); if (inTrash > 0) parts.add(inTrash + " copied original in trash");
                    msg.append(" (").append(TextUtils.join(", ", parts)).append(")");
                }
                msg.append("\n");
                if (res.cloudTrashCount > 0) msg.append("\nReminder: ").append(res.cloudTrashCount).append(" item(s) remain in Google Cloud Trash — empty Cloud Trash to reclaim cloud storage.\n");
                if (!res.safeFiles.isEmpty()) {
                    createM3MessageDialog(a, "Safe Local Clean", msg.toString(),
                            "Delete " + res.safeFiles.size() + " Safe (" + StorageScanner.formatBytes(res.safeBytes) + ")",
                            () -> THREAD_POOL.execute(() -> {
                                StorageScanner.ActionResult delRes = StorageScanner.deleteLocalExportFiles(a, res.safeFiles);
                                MAIN_HANDLER.post(() -> { toast(a, delRes.message, true); if (refreshRunner != null && refreshRunner.length > 0 && refreshRunner[0] != null) refreshRunner[0].run(); });
                            }), true).show();
                } else createM3MessageDialog(a, "Safe Local Clean", msg.toString(), "OK", () -> {}, false).show();
            });
        });
    }

    private static File getLatestFailureFile() {
        try {
            File[] files = defaultExportDirectory().listFiles((d, name) -> name.startsWith("export_failures_") && name.endsWith(".json"));
            if (files == null || files.length == 0) return null;
            File latest = files[0]; for (File f : files) if (f.lastModified() > latest.lastModified()) latest = f;
            return latest;
        } catch (Throwable ignored) { return null; }
    }

    private static List<StorageScanner.MediaItem> loadFailedItemsFromJson(File jsonFile) {
        List<StorageScanner.MediaItem> result = new ArrayList<>();
        if (jsonFile == null || !jsonFile.exists()) return result;
        try (FileInputStream fis = new FileInputStream(jsonFile)) {
            byte[] data = new byte[(int) jsonFile.length()]; int off = 0, r;
            while (off < data.length && (r = fis.read(data, off, data.length - off)) >= 0) off += r;
            JSONArray arr = new JSONArray(new String(data, 0, off, StandardCharsets.UTF_8));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                result.add(new StorageScanner.MediaItem(o.optString("dedupKey", ""), o.optString("mediaKey", ""), o.optString("filename", "Unknown"),
                        o.optLong("sizeBytes", 0), 0, o.optLong("captureTimestamp", 0), o.optString("remoteUrl", ""),
                        0, 0, 0, o.optLong("duration", 0), false, false, false, o.optString("mimeType", null), 0.0, 0.0, ""));
            }
        } catch (Throwable t) { Logger.printException(() -> "Error parsing failure JSON: " + jsonFile.getName(), t); }
        return result;
    }

    private static void exportItemsToDcim(Activity a, List<StorageScanner.MediaItem> items, float d, Theme t, boolean deleteCloud) {
        if (items == null || items.isEmpty() || a == null || a.isFinishing()) return;
        MediaExportEngine engine = MediaExportEngine.getInstance(a);
        if (engine.hasResumableOrActiveSession()) {
            ExportSessionLedger.SessionSnapshot snap = engine.getSnapshot();
            showM3DualActionDialog(a, d, t, snap.state == ExportSessionLedger.SessionState.RUNNING ? "Export Already Running" : "Unfinished Export Found",
                    "There is an existing export with " + (snap.pendingCount + snap.activeCount) + " item(s) remaining ("
                            + MediaExportEngine.formatBytes(snap.downloadedBytes) + " / " + MediaExportEngine.formatBytes(snap.totalEstimatedBytes) + ").",
                    snap.state == ExportSessionLedger.SessionState.PAUSED ? "Resume & Queue" : "View Queue",
                    () -> { if (snap.state == ExportSessionLedger.SessionState.PAUSED) ExportForegroundService.resumeExport(a); ExportQueueDialog.show(a, d, t); },
                    "Replace with New (" + items.size() + ")", () -> preflightNetworkAndStorage(a, items, d, t, deleteCloud));
            return;
        }
        preflightNetworkAndStorage(a, items, d, t, deleteCloud);
    }

    private static void preflightNetworkAndStorage(Activity a, List<StorageScanner.MediaItem> items, float d, Theme t, boolean deleteCloud) {
        boolean hasRemote = false; long est = 0L;
        for (StorageScanner.MediaItem it : items) { est += Math.max(0L, it.sizeBytes); if (!hasRemote && it.remoteUrl != null && it.remoteUrl.startsWith("https://")) hasRemote = true; }
        final long totalEst = est;
        if (hasRemote && !MediaExportEngine.isNetworkConnected(a)) {
            createM3MessageDialog(a, "No Internet Connection", "No active internet connection detected. You can queue this export now and it will wait for Wi-Fi/internet, or cancel.",
                    "Queue Anyway", () -> preflightStorageAndBattery(a, items, d, t, deleteCloud, totalEst), false).show();
            return;
        }
        if (hasRemote && totalEst >= 500L * 1024 * 1024 && MediaExportEngine.isMeteredConnection(a)) {
            createM3MessageDialog(a, "Large Export on Metered Network", "Estimated size is " + StorageScanner.formatBytes(totalEst) + " on a metered connection (mobile data). Proceed?",
                    "Proceed", () -> preflightStorageAndBattery(a, items, d, t, deleteCloud, totalEst), false).show();
            return;
        }
        preflightStorageAndBattery(a, items, d, t, deleteCloud, totalEst);
    }

    private static void preflightStorageAndBattery(Activity a, List<StorageScanner.MediaItem> items, float d, Theme t, boolean deleteCloud, long estBytes) {
        if (estBytes > 0L) try {
            long avail = new StatFs(Environment.getExternalStorageDirectory().getPath()).getAvailableBytes(), req = (long) (estBytes * 1.05);
            if (avail < req + 500L * 1024 * 1024) {
                createM3MessageDialog(a, "Low Device Storage Warning",
                        "Exporting requires approx " + StorageScanner.formatBytes(req) + ", but only " + StorageScanner.formatBytes(avail) + " is free on device. Continuing may fail due to insufficient storage space.\n\nDo you want to proceed anyway?",
                        "Proceed Anyway", () -> checkBatteryOptimizationAndStart(a, items, d, t, deleteCloud), true).show();
                return;
            }
        } catch (Throwable err) { Logger.printDebug(() -> "StatFs check error: " + err.getMessage()); }
        checkBatteryOptimizationAndStart(a, items, d, t, deleteCloud);
    }

    private static void checkBatteryOptimizationAndStart(Activity a, List<StorageScanner.MediaItem> items, float d, Theme t, boolean deleteCloud) {
        if (Build.VERSION.SDK_INT >= 23 && !a.isFinishing()) try {
            PowerManager pm = (PowerManager) a.getSystemService(Context.POWER_SERVICE);
            if (pm != null && !pm.isIgnoringBatteryOptimizations(a.getPackageName())) {
                showM3DualActionDialog(a, d, t, "Unrestricted Background Export",
                        "For reliable multi-hour exports in the background or with the screen off, Android recommends unrestricted battery usage for Google Photos.",
                        "Allow Unrestricted", () -> {
                            try { a.startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:" + a.getPackageName()))); }
                            catch (Throwable ignored) { try { a.startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)); } catch (Throwable ignored2) {} }
                            startExportExecution(a, items, d, t, deleteCloud);
                        }, "Start Export", () -> startExportExecution(a, items, d, t, deleteCloud));
                return;
            }
        } catch (Throwable err) { Logger.printDebug(() -> "Battery optimization check error: " + err.getMessage()); }
        startExportExecution(a, items, d, t, deleteCloud);
    }

    private static void showM3DualActionDialog(Activity a, float d, Theme t, String title, String message,
                                               String primaryLabel, Runnable onPrimary, String secondaryLabel, Runnable onSecondary) {
        LinearLayout c = col(a); TextView tvMsg = tv(a, message, 13.5f, t.textSecondary, false); tvMsg.setLineSpacing(2 * d, 1.2f);
        c.addView(margins(tvMsg, 0, 0, 0, dp(d, 16))); Dialog dlg = createM3Dialog(a, title, c);
        TextView b1 = pillButton(a, d, t, primaryLabel, true, () -> { dlg.dismiss(); if (onPrimary != null) onPrimary.run(); });
        b1.setLayoutParams(margins(lp(MATCH, WRAP), 0, 0, 0, dp(d, 8)));
        TextView b2 = pillButton(a, d, t, secondaryLabel, false, () -> { dlg.dismiss(); if (onSecondary != null) onSecondary.run(); });
        b2.setLayoutParams(margins(lp(MATCH, WRAP), 0, 0, 0, dp(d, 6)));
        TextView b3 = pillButton(a, d, t, "Cancel", Color.TRANSPARENT, t.textSecondary, Color.TRANSPARENT, 14f, dlg::dismiss);
        b3.setMinimumHeight(dp(d, 42)); c.addView(b1); c.addView(b2); c.addView(b3); dlg.show();
    }

    private static void startExportExecution(Activity a, List<StorageScanner.MediaItem> items, float d, Theme t, boolean deleteCloud) {
        MediaExportEngine.getInstance(a).prepareNewSession(currentAccount, items, deleteCloud);
        ExportForegroundService.startExport(a); showExportStatusPopup(a, d, t);
    }

    // ─── Media Inspector Dialog ─────────────────────────────────────────────────
    private static void showPhotoInspectorDialog(Activity a, StorageScanner.MediaItem item, List<StorageScanner.MediaItem> allItems,
                                                 Set<String> selectedKeys, Runnable onSelectionChanged, float d, Theme t) {
        if (a == null || a.isFinishing() || a.isDestroyed() || item == null) return;
        LinearLayout content = col(a); FrameLayout frame = new FrameLayout(a);
        frame.setLayoutParams(margins(lp(MATCH, dp(d, 240)), 0, dp(d, 4), 0, dp(d, 12)));
        frame.setBackground(roundedDrawable(t.surfaceContainer, 14 * d)); clipToRoundedRect(frame, 14 * d);
        ImageView previewIv = new ImageView(a); previewIv.setLayoutParams(new FrameLayout.LayoutParams(MATCH, MATCH));
        previewIv.setScaleType(ImageView.ScaleType.FIT_CENTER); frame.addView(previewIv);
        int accId = currentAccount != null ? currentAccount.accountId : 0;
        loadThumbAsync(a, previewIv, item.remoteUrl, item.dedupKey, accId);
        if (item.duration > 0 || (item.mimeType != null && item.mimeType.contains("video"))) {
            TextView tvVid = pad(tv(a, "▶ " + (item.duration > 0 ? (int) item.duration + "s" : "Video"), 11f, Color.WHITE, true), dp(d, 8), dp(d, 4));
            tvVid.setBackground(roundedDrawable(0xAA000000, 6 * d));
            FrameLayout.LayoutParams vLp = new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.BOTTOM | Gravity.START);
            vLp.setMargins(dp(d, 8), 0, 0, dp(d, 8)); frame.addView(tvVid, vLp);
        }
        content.addView(frame);

        LinearLayout metaCard = addSurfaceCard(a, content, d, t, 12f, 14, 0);
        metaCard.addView(tv(a, item.filename != null ? item.filename : "Unknown", 13.5f, t.textPrimary, true));
        String[][] rows = {
                {"📐 Resolution", item.width > 0 && item.height > 0 ? item.width + " × " + item.height : "Standard resolution"},
                {"📦 File Size", item.getFormattedSize()},
                {"☁️ Quota Impact", item.quotaBytes > 0 ? "-" + item.getFormattedQuota() + " (Consumes storage)" : "Free (0 B • Storage saver / Pixel perk)"},
                {"📅 Date Captured", item.captureTimestamp > 0 ? formatDate(item.captureTimestamp) : "Unknown"},
                {"🏷️ MIME Type", item.mimeType != null && !item.mimeType.isEmpty() ? item.mimeType : "image/jpeg"},
                {"📂 Media State", (item.isArchived ? "Archived • " : "") + (item.isFavorite ? "Favorite • " : "") + (item.trashTimestamp > 0 ? "In Trash" : "Active in Library")}
        };
        for (String[] rd : rows) {
            LinearLayout r = row(a); r.setLayoutParams(margins(lp(MATCH, WRAP), 0, dp(d, 5), 0, 0));
            r.addView(tv(a, rd[0], 11.5f, t.textSecondary, false), lp(dp(d, 110), WRAP));
            r.addView(tv(a, rd[1], 11.5f, t.textPrimary, true), lp(0, WRAP, 1f)); metaCard.addView(r);
        }
        if (item.caption != null && !item.caption.trim().isEmpty()) {
            TextView tvCap = tv(a, "💬 " + item.caption.trim(), 11.5f, t.primary, false); tvCap.setPadding(0, dp(d, 6), 0, 0); metaCard.addView(tvCap);
        }

        Dialog dlg = createM3Dialog(a, "📷 Media Inspector", content);
        if (item.clusterId > 0 && allItems != null) {
            List<StorageScanner.MediaItem> members = new ArrayList<>();
            for (StorageScanner.MediaItem it : allItems) if (it.clusterId == item.clusterId) members.add(it);
            if (members.size() > 1) {
                LinearLayout clusterBox = addSurfaceCard(a, content, d, t, 12f, 12, 0);
                margins(clusterBox, 0, dp(d, 10), 0, 0);
                clusterBox.addView(tv(a, "Visual Similarity Cluster #" + item.clusterId + " (" + members.size() + " items)", 12.5f, t.primary, true));
                TextView tvDesc = tv(a, "Tap any candidate to inspect details. Keep the best quality photo and delete the rest.", 11f, t.textSecondary, false);
                tvDesc.setPadding(0, dp(d, 2), 0, dp(d, 8)); clusterBox.addView(tvDesc);
                HorizontalScrollView hsv = new HorizontalScrollView(a); hsv.setHorizontalScrollBarEnabled(false); LinearLayout hRow = row(a);
                for (StorageScanner.MediaItem cand : members) {
                    boolean cur = cand.dedupKey != null && cand.dedupKey.equals(item.dedupKey);
                    LinearLayout cCol = pad(col(a), dp(d, 4), dp(d, 4), dp(d, 4), dp(d, 6)); cCol.setGravity(Gravity.CENTER_HORIZONTAL);
                    cCol.setLayoutParams(margins(lp(dp(d, 90), WRAP), dp(d, 4), dp(d, 4), dp(d, 4), dp(d, 4)));
                    cCol.setBackground(roundedDrawable(cur ? t.primaryContainer : t.surfaceContainer, 8 * d));
                    ImageView cThumb = new ImageView(a); cThumb.setLayoutParams(lp(dp(d, 82), dp(d, 82)));
                    cThumb.setScaleType(ImageView.ScaleType.CENTER_CROP); cThumb.setBackground(roundedDrawable(t.surfaceContainer, 6 * d)); clipToRoundedRect(cThumb, 6 * d);
                    loadThumbAsync(a, cThumb, cand.remoteUrl, cand.dedupKey, accId); cCol.addView(cThumb);
                    TextView tvSz = tv(a, cand.getFormattedSize(), 10f, t.textPrimary, true); tvSz.setPadding(0, dp(d, 3), 0, 0);
                    cCol.addView(tvSz); cCol.addView(tv(a, cur ? "Viewing" : "Candidate", 9f, cur ? t.primary : t.textSecondary, false));
                    clickable(cCol, () -> { dlg.dismiss(); showPhotoInspectorDialog(a, cand, allItems, selectedKeys, onSelectionChanged, d, t); });
                    hRow.addView(cCol);
                }
                hsv.addView(hRow); clusterBox.addView(hsv);
                TextView btnKeep = smallPill(a, d, t, "🌟 Keep This Photo (Select " + (members.size() - 1) + " Others for Deletion)",
                        t.primary, t.onPrimary, t.primary, 10f, 11.5f, 38, 12, 8, () -> {
                            String curKey = getItemKey(item); selectedKeys.remove(curKey); int cnt = 0;
                            for (StorageScanner.MediaItem other : members) { String ok = getItemKey(other); if (!ok.equals(curKey)) { selectedKeys.add(ok); cnt++; } }
                            if (onSelectionChanged != null) onSelectionChanged.run();
                            toast(a, "Selected " + cnt + " duplicates for deletion/archive"); dlg.dismiss();
                        });
                margins(btnKeep, 0, dp(d, 10), 0, 0); clusterBox.addView(btnKeep);
            }
        }

        LinearLayout footer = row(a, Gravity.END | Gravity.CENTER_VERTICAL); footer.setLayoutParams(margins(lp(MATCH, WRAP), 0, dp(d, 16), 0, 0));
        String itemKey = getItemKey(item);
        TextView btnToggle = smallPill(a, d, t, "", t.surfaceContainer, t.textPrimary, t.cardBorder, 10f, 12f, 38, 12, 8, null);
        Runnable syncSel = () -> {
            boolean sel = selectedKeys.contains(itemKey);
            btnToggle.setText(sel ? "✓ Selected (Tap to Deselect)" : "＋ Select for Batch Action");
            btnToggle.setTextColor(sel ? t.onPrimary : t.textPrimary);
            btnToggle.setBackground(ripplePillDrawable(sel ? t.primary : t.surfaceContainer, 0x22888888, sel ? t.primary : t.cardBorder, 0, 10 * d));
        };
        syncSel.run();
        clickable(btnToggle, () -> { if (!selectedKeys.remove(itemKey)) selectedKeys.add(itemKey); syncSel.run(); if (onSelectionChanged != null) onSelectionChanged.run(); });
        TextView btnDone = smallPill(a, d, t, "Close", Color.TRANSPARENT, t.primary, Color.TRANSPARENT, 10f, 12f, 38, 12, 8, dlg::dismiss);
        margins(btnDone, dp(d, 8), 0, 0, 0);
        footer.addView(btnToggle); footer.addView(btnDone); content.addView(footer);
        dlg.setOnDismissListener(x -> previewIv.setImageDrawable(null)); dlg.show();
    }

    // ─── Results Grid / List Renderer & Pagination ──────────────────────────────
    private static TextView createNavButton(Activity a, String text, boolean enabled, float d, Theme t, Runnable onClick) {
        TextView btn = smallPill(a, d, t, text, enabled ? t.surfaceContainer : (t.isDark ? 0x12FFFFFF : 0x0A000000),
                enabled ? t.textPrimary : (t.isDark ? 0x44FFFFFF : 0x44000000), enabled ? t.cardBorder : Color.TRANSPARENT,
                10f, 12f, 38, 12, 7, enabled ? onClick : null);
        btn.setClickable(enabled); btn.setFocusable(enabled);
        btn.setLayoutParams(margins(lp(WRAP, WRAP), dp(d, 3), 0, dp(d, 3), 0));
        return btn;
    }

    private static TextView createNavArrow(Activity a, String glyph, String desc, boolean enabled, float d, Theme t, Runnable onClick) {
        TextView btn = smallPill(a, d, t, glyph, enabled ? t.surfaceContainer : (t.isDark ? 0x12FFFFFF : 0x0A000000),
                enabled ? t.textPrimary : (t.isDark ? 0x44FFFFFF : 0x44000000), enabled ? t.cardBorder : Color.TRANSPARENT,
                10f, 16f, 36, 11, 2, enabled ? onClick : null);
        btn.setClickable(enabled); btn.setFocusable(enabled); btn.setContentDescription(desc); btn.setGravity(Gravity.CENTER);
        btn.setMinWidth(dp(d, 36));
        btn.setLayoutParams(margins(lp(WRAP, WRAP), 0, 0, dp(d, 4), 0));
        return btn;
    }

    private static void addNavButtons(Activity a, LinearLayout row, int[] pageRef, int totalPages, float d, Theme t, Runnable reRender) {
        row.addView(createNavButton(a, "First", pageRef[0] > 0, d, t, () -> { pageRef[0] = 0; if (reRender != null) reRender.run(); }));
        row.addView(createNavButton(a, "Prev", pageRef[0] > 0, d, t, () -> { pageRef[0]--; if (reRender != null) reRender.run(); }));
        TextView lbl = pad(tv(a, " " + (pageRef[0] + 1) + " / " + totalPages + " ", 12f, t.textPrimary, true), dp(d, 6), 0);
        lbl.setGravity(Gravity.CENTER); row.addView(lbl);
        row.addView(createNavButton(a, "Next", pageRef[0] < totalPages - 1, d, t, () -> { pageRef[0]++; if (reRender != null) reRender.run(); }));
        row.addView(createNavButton(a, "Last", pageRef[0] < totalPages - 1, d, t, () -> { pageRef[0] = totalPages - 1; if (reRender != null) reRender.run(); }));
    }

    private static View createPaginationBar(Activity a, int[] pageRef, int totalPages, int start, int end, int totalItems,
                                            List<StorageScanner.MediaItem> items, Set<String> selectedKeys,
                                            Runnable onSelChanged, Runnable reRender, float d, Theme t) {
        LinearLayout bar = col(a); bar.setPadding(0, dp(d, 4), 0, dp(d, 6));
        boolean isLarge = PhenotypeFlagManager.isLargeScreen(a);
        int pageSelCount = 0; for (int i = start; i < end; i++) if (selectedKeys.contains(getItemKey(items.get(i)))) pageSelCount++;
        boolean allPageSel = pageSelCount == (end - start) && end > start;
        Runnable togglePageSel = () -> {
            for (int i = start; i < end; i++) { String k = getItemKey(items.get(i)); if (allPageSel) selectedKeys.remove(k); else selectedKeys.add(k); }
            if (onSelChanged != null) onSelChanged.run(); if (reRender != null) reRender.run();
        };
        String infoTxt = "Page " + (pageRef[0] + 1) + " of " + totalPages + " • " + (start + 1) + "–" + end + " of " + totalItems;
        String selTxt = (allPageSel ? "Clear Page (" : "Select Page (") + (end - start) + ")";
        if (isLarge) {
            LinearLayout r = pad(row(a, Gravity.CENTER_VERTICAL), dp(d, 4), dp(d, 2), dp(d, 4), dp(d, 4));
            r.addView(tv(a, infoTxt, 11f, t.textSecondary, true)); r.addView(spacer(a));
            if (totalPages > 1) addNavButtons(a, r, pageRef, totalPages, d, t, reRender);
            r.addView(spacer(a));
            TextView btnSel = smallPill(a, d, t, selTxt, t.surfaceContainer, allPageSel ? t.primary : t.textPrimary, Color.TRANSPARENT, 8f, 11f, 0, 8, 4, togglePageSel);
            margins(btnSel, dp(d, 4), 0, 0, 0);
            r.addView(btnSel); bar.addView(r); return bar;
        }
        // Phone: one row. Compact arrows and "page / pages" on the left, the page selection toggle on the right.
        TextView tvRange = tv(a, "Showing " + (start + 1) + "–" + end + " of " + totalItems, 11.5f, t.textSecondary, false);
        tvRange.setPadding(dp(d, 2), 0, 0, dp(d, 6)); bar.addView(tvRange);
        LinearLayout r1 = row(a, Gravity.CENTER_VERTICAL);
        if (totalPages > 1) {
            r1.addView(createNavArrow(a, "«", "First page", pageRef[0] > 0, d, t, () -> { pageRef[0] = 0; if (reRender != null) reRender.run(); }));
            r1.addView(createNavArrow(a, "‹", "Previous page", pageRef[0] > 0, d, t, () -> { pageRef[0]--; if (reRender != null) reRender.run(); }));
            TextView lbl = pad(tv(a, (pageRef[0] + 1) + " / " + totalPages, 12.5f, t.textPrimary, true), dp(d, 8), 0);
            lbl.setGravity(Gravity.CENTER); singleLine(lbl); r1.addView(lbl);
            r1.addView(createNavArrow(a, "›", "Next page", pageRef[0] < totalPages - 1, d, t, () -> { pageRef[0]++; if (reRender != null) reRender.run(); }));
            r1.addView(createNavArrow(a, "»", "Last page", pageRef[0] < totalPages - 1, d, t, () -> { pageRef[0] = totalPages - 1; if (reRender != null) reRender.run(); }));
        }
        r1.addView(spacer(a));
        r1.addView(smallPill(a, d, t, allPageSel ? "Clear page" : "Select page", allPageSel ? t.primaryContainer : t.surfaceContainer,
                allPageSel ? t.onPrimaryContainer : t.textPrimary, allPageSel ? t.cardBorderActive : t.cardBorder, 10f, 11.5f, 36, 10, 6, togglePageSel));
        bar.addView(r1);
        return bar;
    }

    private static void renderResults(Activity a, LinearLayout container, List<StorageScanner.MediaItem> rawItems, Set<String> selectedKeys,
                                      boolean isGrid, Runnable onSelChanged, float d, Theme theme, int[] pageRef) {
        container.removeAllViews();
        List<StorageScanner.MediaItem> items = rawItems != null ? new ArrayList<>(rawItems) : new ArrayList<>();
        if (items.isEmpty()) {
            TextView tvEmpty = tv(a, "No media items matched the selected filters.", 13f, theme.textSecondary, false);
            tvEmpty.setGravity(Gravity.CENTER); tvEmpty.setPadding(0, dp(d, 20), 0, dp(d, 20)); container.addView(tvEmpty); return;
        }
        if (pageRef == null) pageRef = new int[]{0};
        int pageSize = isGrid ? PAGE_SIZE_GRID : PAGE_SIZE_LIST, totalPages = Math.max(1, (int) Math.ceil((double) items.size() / pageSize));
        pageRef[0] = Math.max(0, Math.min(pageRef[0], totalPages - 1));
        int start = pageRef[0] * pageSize, end = Math.min(start + pageSize, items.size()), accId = currentAccount != null ? currentAccount.accountId : 0;
        final int[] curRef = pageRef;
        Runnable reRender = () -> renderResults(a, container, items, selectedKeys, isGrid, onSelChanged, d, theme, curRef);

        container.addView(createPaginationBar(a, curRef, totalPages, start, end, items.size(), items, selectedKeys, onSelChanged, reRender, d, theme));
        if (isGrid) {
            int cols = PhenotypeFlagManager.isLargeScreen(a) ? (isLargeLand(a) ? 8 : 4) : 3; LinearLayout curRow = null;
            for (int i = start; i < end; i++) {
                if ((i - start) % cols == 0) { curRow = row(a); curRow.setLayoutParams(margins(lp(MATCH, WRAP), 0, 0, 0, dp(d, 3))); container.addView(curRow); }
                curRow.addView(buildGridTile(a, items.get(i), items, selectedKeys, onSelChanged, accId, d, theme));
            }
            int rem = (end - start) % cols;
            if (rem != 0 && curRow != null) for (int r = rem; r < cols; r++) curRow.addView(spacer(a));
        } else {
            for (int i = start; i < end; i++) container.addView(buildListItemCard(a, items.get(i), items, selectedKeys, onSelChanged, accId, d, theme));
        }
        if (totalPages > 1) container.addView(createPaginationBar(a, curRef, totalPages, start, end, items.size(), items, selectedKeys, onSelChanged, reRender, d, theme));
    }

    private static View buildGridTile(Activity a, StorageScanner.MediaItem item, List<StorageScanner.MediaItem> items,
                                      Set<String> selectedKeys, Runnable onSelChanged, int accId, float d, Theme theme) {
        String key = getItemKey(item);
        FrameLayout tile = new FrameLayout(a) { @Override protected void onMeasure(int wSpec, int hSpec) { super.onMeasure(wSpec, wSpec); } };
        int m = dp(d, 2); tile.setLayoutParams(margins(lp(0, WRAP, 1f), m, m, m, m));
        tile.setBackground(roundedDrawable(theme.surfaceContainer, 8 * d)); clipToRoundedRect(tile, 8 * d);
        ImageView thumb = new ImageView(a); thumb.setLayoutParams(new FrameLayout.LayoutParams(MATCH, MATCH));
        thumb.setScaleType(ImageView.ScaleType.CENTER_CROP); tile.addView(thumb);

        View selOverlay = new View(a); selOverlay.setLayoutParams(new FrameLayout.LayoutParams(MATCH, MATCH));
        selOverlay.setBackground(outlinedDrawable(theme.isDark ? 0x385AE3CF : 0x2E006A60, theme.primary, dp(d, 3), 8 * d)); tile.addView(selOverlay);

        if (item.duration > 0 || (item.mimeType != null && item.mimeType.startsWith("video"))) {
            TextView tvVid = pad(tv(a, item.duration > 0 ? (int) item.duration + "s" : "Video", 9f, Color.WHITE, true), dp(d, 5), dp(d, 2));
            setLeftIcon(tvVid, MaterialVectorDrawable.TYPE_PLAY, Color.WHITE, d, 10, 3);
            tvVid.setBackground(roundedDrawable(0xBB000000, 4 * d));
            FrameLayout.LayoutParams vLp = new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.BOTTOM | Gravity.START);
            vLp.setMargins(dp(d, 4), 0, 0, dp(d, 4)); tile.addView(tvVid, vLp);
        }
        TextView badge = pad(tv(a, item.quotaBytes > 0 ? "-" + item.getFormattedQuota() : "Free", 8.5f, item.quotaBytes > 0 ? 0xFFFFB4AB : 0xFF70F7E3, true), dp(d, 4), dp(d, 1.5f));
        badge.setBackground(roundedDrawable(0xBB000000, 4 * d));
        FrameLayout.LayoutParams bLp = new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.BOTTOM | Gravity.END); bLp.setMargins(0, 0, dp(d, 4), dp(d, 4));
        tile.addView(badge, bLp);

        if (item.clusterId > 0) {
            TextView sim = pad(tv(a, (item.isDuplicate ? "Dup #" : "Keep #") + item.clusterId, 8.5f, item.isDuplicate ? 0xFFFFD8E4 : 0xFFD0E8FF, true), dp(d, 5), dp(d, 2));
            sim.setBackground(roundedDrawable(item.isDuplicate ? 0xDD7D2938 : 0xDD004A77, 4 * d));
            FrameLayout.LayoutParams sLp = new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.TOP | Gravity.END); sLp.setMargins(0, dp(d, 4), dp(d, 4), 0);
            tile.addView(sim, sLp);
        }

        FrameLayout checkCont = new FrameLayout(a); checkCont.setLayoutParams(new FrameLayout.LayoutParams(dp(d, 44), dp(d, 44), Gravity.TOP | Gravity.START));
        FrameLayout checkBox = new FrameLayout(a);
        FrameLayout.LayoutParams chLp = new FrameLayout.LayoutParams(dp(d, 24), dp(d, 24), Gravity.TOP | Gravity.START); chLp.setMargins(dp(d, 6), dp(d, 6), 0, 0);
        checkBox.setLayoutParams(chLp);
        ImageView ivCheck = new ImageView(a); ivCheck.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHECK, theme.onPrimary));
        checkBox.addView(ivCheck, new FrameLayout.LayoutParams(dp(d, 14), dp(d, 14), Gravity.CENTER)); checkCont.addView(checkBox);

        bindSelectionCheck(checkCont, key, selectedKeys, () -> {
            boolean sel = selectedKeys.contains(key);
            selOverlay.setVisibility(sel ? View.VISIBLE : View.GONE); ivCheck.setVisibility(sel ? View.VISIBLE : View.GONE);
            checkBox.setBackground(sel ? roundedDrawable(theme.primary, 12 * d) : outlinedDrawable(0x66000000, 0xDDFFFFFF, dp(d, 1.5f), 12 * d));
        }, onSelChanged);
        tile.addView(checkCont);

        clickable(tile, () -> showPhotoInspectorDialog(a, item, items, selectedKeys, onSelChanged, d, theme));
        tile.setOnLongClickListener(v -> { showPhotoInspectorDialog(a, item, items, selectedKeys, onSelChanged, d, theme); return true; });
        loadThumbAsync(a, thumb, item.remoteUrl, item.dedupKey, accId);
        return tile;
    }

    private static View buildListItemCard(Activity a, StorageScanner.MediaItem item, List<StorageScanner.MediaItem> items,
                                          Set<String> selectedKeys, Runnable onSelChanged, int accId, float d, Theme theme) {
        String key = getItemKey(item);
        LinearLayout card = pad(row(a, Gravity.CENTER_VERTICAL), dp(d, 10), dp(d, 10));
        card.setLayoutParams(margins(lp(MATCH, WRAP), 0, 0, 0, dp(d, 6)));

        FrameLayout checkHit = new FrameLayout(a); checkHit.setLayoutParams(margins(lp(dp(d, 40), dp(d, 40)), 0, 0, dp(d, 6), 0));
        FrameLayout checkBox = new FrameLayout(a); checkHit.addView(checkBox, new FrameLayout.LayoutParams(dp(d, 24), dp(d, 24), Gravity.CENTER));
        ImageView ivCheck = new ImageView(a); ivCheck.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHECK, theme.onPrimary));
        checkBox.addView(ivCheck, new FrameLayout.LayoutParams(dp(d, 14), dp(d, 14), Gravity.CENTER));

        bindSelectionCheck(checkHit, key, selectedKeys, () -> {
            boolean sel = selectedKeys.contains(key); card.setBackground(createCardDrawable(sel, d, theme));
            ivCheck.setVisibility(sel ? View.VISIBLE : View.GONE);
            checkBox.setBackground(sel ? roundedDrawable(theme.primary, 12 * d) : outlinedDrawable(theme.card, theme.outline, dp(d, 1.5f), 12 * d));
        }, onSelChanged);
        card.addView(checkHit);

        ImageView thumb = new ImageView(a); thumb.setLayoutParams(lp(dp(d, 48), dp(d, 48)));
        thumb.setScaleType(ImageView.ScaleType.CENTER_CROP); thumb.setBackground(roundedDrawable(theme.card, 10 * d)); clipToRoundedRect(thumb, 10 * d);
        card.addView(thumb);

        LinearLayout textCol = col(a); textCol.setLayoutParams(margins(lp(0, WRAP, 1f), dp(d, 10), 0, dp(d, 8), 0));
        TextView tvName = tv(a, item.filename, 13.5f, theme.textPrimary, true); singleLine(tvName); textCol.addView(tvName);
        String sub = item.getFormattedSize() + (item.captureTimestamp > 0 ? " • " + formatDate(item.captureTimestamp) : "")
                + (item.clusterId > 0 ? (item.isDuplicate ? " • Duplicate #" : " • Keep #") + item.clusterId : "")
                + (item.caption != null && !item.caption.trim().isEmpty() ? "\n" + item.caption.trim() : "");
        textCol.addView(tv(a, sub, 12f, theme.textSecondary, false)); card.addView(textCol);

        TextView badge = pad(tv(a, item.quotaBytes > 0 ? "-" + item.getFormattedQuota() : "Free 0B", 11f,
                item.quotaBytes > 0 ? dangerFg(theme) : successFg(theme), true), dp(d, 8), dp(d, 3));
        badge.setBackground(roundedDrawable(item.quotaBytes > 0 ? dangerBg(theme) : successBg(theme), 8 * d));
        card.addView(badge);

        clickable(card, () -> showPhotoInspectorDialog(a, item, items, selectedKeys, onSelChanged, d, theme));
        card.setOnLongClickListener(v -> { showPhotoInspectorDialog(a, item, items, selectedKeys, onSelChanged, d, theme); return true; });
        loadThumbAsync(a, thumb, item.remoteUrl, item.dedupKey, accId);
        return card;
    }

    private static void bindSelectionCheck(View hitTarget, String key, Set<String> selectedKeys, Runnable syncVisual, Runnable onSelChanged) {
        syncVisual.run();
        clickable(hitTarget, () -> { if (!selectedKeys.remove(key)) selectedKeys.add(key); syncVisual.run(); if (onSelChanged != null) onSelChanged.run(); });
    }

    // ─── Universal Dynamic Glide & Thumbnail Resolvers ──────────────────────────
    private static Object getGlideRequestManager(Context ctx) {
        if (ctx == null) ctx = app.morphe.extension.shared.Utils.getContext();
        if (ctx == null) return null;
        if (!sGlideResolved) synchronized (NativeToolkitDialog.class) {
            if (!sGlideResolved) {
                for (String name : ToolkitBindings.candidates(ToolkitBindings.getGlideSingletonClass(), ToolkitMappings.GLIDE_SINGLETON_CLASSES)) {
                    try { sGlideWithMethod = Class.forName(name).getMethod("e", Context.class); Logger.printInfo(() -> "Resolved Glide singleton via: " + name); break; }
                    catch (Throwable ignored) {}
                }
                sGlideResolved = true;
            }
        }
        try { return sGlideWithMethod != null ? sGlideWithMethod.invoke(null, ctx) : null; }
        catch (Throwable t) { Logger.printInfo(() -> "getGlideRequestManager invoke failed: " + t.getMessage()); return null; }
    }

    private static Object invokeGlideLoad(Object target, String[] names, Object model, String label) {
        Method[] methods = target.getClass().getMethods();
        if (names != null) {
            for (String n : names) for (Method m : methods) if (m.getName().equals(n)) {
                Object rb = tryInvokeSingleMethodLoad(target, m, model, label + "." + n + "(" + model.getClass().getSimpleName() + ")");
                if (rb != null) return rb;
            }
            return null;
        }
        for (Method m : methods) {
            String mn = m.getName(); Class<?> rt = m.getReturnType();
            if ("equals".equals(mn) || mn.length() == 1 && "abcde".contains(mn)) continue;
            if (rt == void.class || rt.isPrimitive() || rt == Boolean.class || rt == Object.class) continue;
            Object rb = tryInvokeSingleMethodLoad(target, m, model, "fallback rm." + mn);
            if (rb != null) return rb;
        }
        return null;
    }

    private static Object tryInvokeSingleMethodLoad(Object target, Method m, Object model, String stratLabel) {
        Class<?>[] pt = m.getParameterTypes();
        if (pt.length != 1) return null;
        Class<?> p0 = pt[0];
        if (!p0.isInstance(model) && p0 != Object.class && !(p0 == String.class && model instanceof String) && !(p0 == Uri.class && model instanceof Uri)) return null;
        try {
            m.setAccessible(true);
            Object rb = m.invoke(target, model);
            if (rb != null && isValidTranscodeTarget(rb) && isModelSet(rb) && findIntoImageViewMethod(rb) != null) {
                if (!sLoggedGlideStrategy) { sLoggedGlideStrategy = true; Logger.printInfo(() -> "Loaded RequestBuilder via " + stratLabel); }
                return rb;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static Object loadGlideRequestBuilder(Object rm, String urlStr) {
        if (rm == null || urlStr == null || urlStr.startsWith("http://") || urlStr.startsWith("https://")) return null;
        try {
            Object model = (urlStr.startsWith("content://") || urlStr.startsWith("file://")) ? Uri.parse(urlStr) : urlStr;
            Object rb = invokeGlideLoad(rm, new String[]{"l", "m", "j", "load"}, model, "rm");
            if (rb != null) return rb;
            Object baseRb = createBitmapOrDrawableRequestBuilder(rm);
            if (baseRb != null && (rb = invokeGlideLoad(baseRb, new String[]{"k", "l", "m", "load"}, model, "baseRb")) != null) return rb;
            return invokeGlideLoad(rm, null, model, null);
        } catch (Throwable t) {
            Throwable c = t.getCause() != null ? t.getCause() : t;
            Logger.printInfo(() -> "loadGlideRequestBuilder error: " + c.getClass().getSimpleName() + ": " + c.getMessage());
            return null;
        }
    }

    private static boolean isModelSet(Object rb) {
        if (rb == null) return false;
        try {
            for (Class<?> c = rb.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                try { Field f = c.getDeclaredField("H"); if (f.getType() == boolean.class) { f.setAccessible(true); return f.getBoolean(rb); } }
                catch (NoSuchFieldException ignored) {}
            }
            for (Class<?> c = rb.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) if (f.getType() == boolean.class) { f.setAccessible(true); if (f.getBoolean(rb)) return true; }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean isValidTranscodeTarget(Object rb) {
        if (rb == null) return false;
        try {
            for (Class<?> c = rb.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) if (f.getType() == Class.class) {
                    f.setAccessible(true); Class<?> tgt = (Class<?>) f.get(rb);
                    if (tgt != null) {
                        if (File.class.isAssignableFrom(tgt)) return false;
                        if (Bitmap.class.isAssignableFrom(tgt) || Drawable.class.isAssignableFrom(tgt)) return true;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return true;
    }

    private static Method findIntoImageViewMethod(Object rb) {
        if (rb == null || !isValidTranscodeTarget(rb)) return null;
        try {
            for (Method m : rb.getClass().getMethods()) {
                Class<?>[] pt = m.getParameterTypes();
                if (pt.length == 1 && ImageView.class.isAssignableFrom(pt[0])) return m;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static Object createBitmapOrDrawableRequestBuilder(Object rm) {
        if (rm == null) return null;
        Method[] methods = rm.getClass().getMethods();
        for (Method m : methods) if (m.getParameterTypes().length == 1 && m.getParameterTypes()[0] == Class.class && !m.getReturnType().isPrimitive()) try {
            m.setAccessible(true);
            for (Class<?> cls : new Class<?>[]{Bitmap.class, Drawable.class}) { Object rb = m.invoke(rm, cls); if (findIntoImageViewMethod(rb) != null) return rb; }
        } catch (Throwable ignored) {}
        for (Method m : methods) {
            Class<?> rt = m.getReturnType();
            if (m.getParameterTypes().length == 0 && !rt.isPrimitive() && rt != Object.class && rt != void.class) try {
                m.setAccessible(true); Object rb = m.invoke(rm); if (findIntoImageViewMethod(rb) != null) return rb;
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private static boolean applyGlideInto(Object rb, ImageView iv) {
        Method into = findIntoImageViewMethod(rb);
        if (into == null || iv == null) return false;
        try { into.setAccessible(true); into.invoke(rb, iv); return true; }
        catch (Throwable t) { Throwable c = t.getCause() != null ? t.getCause() : t; Logger.printInfo(() -> "applyGlideInto error: " + c.getClass().getSimpleName() + ": " + c.getMessage()); return false; }
    }

    private static Bitmap submitGlideFuture(Object rb, int w, int h) {
        if (rb == null) return null;
        try {
            for (Method m : rb.getClass().getMethods()) {
                Class<?>[] pt = m.getParameterTypes();
                if (pt.length == 2 && pt[0] == int.class && pt[1] == int.class && Future.class.isAssignableFrom(m.getReturnType())) {
                    m.setAccessible(true); Object res = ((Future<?>) m.invoke(rb, w, h)).get(8, TimeUnit.SECONDS);
                    if (res instanceof Bitmap) return (Bitmap) res;
                    if (res instanceof BitmapDrawable) return ((BitmapDrawable) res).getBitmap();
                    if (res instanceof Drawable) {
                        Drawable dr = (Drawable) res;
                        int dw = dr.getIntrinsicWidth() > 0 ? dr.getIntrinsicWidth() : w, dh = dr.getIntrinsicHeight() > 0 ? dr.getIntrinsicHeight() : h;
                        Bitmap b = Bitmap.createBitmap(dw, dh, Bitmap.Config.ARGB_8888); dr.setBounds(0, 0, dw, dh); dr.draw(new Canvas(b)); return b;
                    }
                    break;
                }
            }
        } catch (Throwable t) { Throwable c = t.getCause() != null ? t.getCause() : t; Logger.printInfo(() -> "submitGlideFuture error: " + c.getClass().getSimpleName() + ": " + c.getMessage()); }
        return null;
    }

    private static Bitmap loadLocalThumbnail(Context context, String urlStr) {
        if (urlStr == null || context == null) return null;
        try {
            if (urlStr.startsWith("content://")) {
                Uri uri = Uri.parse(urlStr);
                if (Build.VERSION.SDK_INT >= 29) try { Bitmap bm = context.getContentResolver().loadThumbnail(uri, new Size(384, 384), null); if (bm != null) return bm; } catch (Throwable ignored) {}
                try (InputStream is = context.getContentResolver().openInputStream(uri)) {
                    if (is != null) { BitmapFactory.Options o = new BitmapFactory.Options(); o.inPreferredConfig = Bitmap.Config.RGB_565; return BitmapFactory.decodeStream(is, null, o); }
                } catch (Throwable ignored) {}
            } else if (urlStr.startsWith("file://") || urlStr.startsWith("/")) {
                String path = urlStr.startsWith("file://") ? Uri.parse(urlStr).getPath() : urlStr;
                File f = path != null ? new File(path) : null;
                if (f != null && f.exists() && f.canRead()) {
                    if (Build.VERSION.SDK_INT >= 29) try { Bitmap b = ThumbnailUtils.createImageThumbnail(f, new Size(384, 384), null); if (b != null) return b; } catch (Throwable ignored) {}
                    BitmapFactory.Options o = new BitmapFactory.Options(); o.inJustDecodeBounds = true; BitmapFactory.decodeFile(path, o);
                    if (o.outWidth > 0 && o.outHeight > 0) {
                        int s = 1, hh = o.outHeight / 2, hw = o.outWidth / 2;
                        while ((hh / s) >= 192 && (hw / s) >= 192) s *= 2;
                        o.inSampleSize = s; o.inJustDecodeBounds = false; o.inPreferredConfig = Bitmap.Config.RGB_565;
                        return BitmapFactory.decodeFile(path, o);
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
        if (urlStr.startsWith("content://") || urlStr.startsWith("file://") || urlStr.startsWith("/")) {
            Bitmap local = loadLocalThumbnail(context, urlStr); if (local != null) return local;
        }
        try {
            Object rm = getGlideRequestManager(context);
            if (rm != null) {
                Object rb = loadGlideRequestBuilder(rm, urlStr);
                Bitmap b = rb != null ? submitGlideFuture(rb, 128, 128) : null; if (b != null) return b;
            }
        } catch (Throwable t) { Logger.printInfo(() -> "fetchThumbSync Glide error: " + t.getMessage()); }
        try {
            String thumbUrl = urlStr.replace("=s0-d", "=s140-c");
            HttpURLConnection conn = TrustedGoogleMedia.open(thumbUrl, null);
            int status = conn.getResponseCode(); StorageScanner.AccountInfo acc = currentAccount;
            if ((status == 401 || status == 403) && acc != null && acc.accountId == accountId) {
                conn.disconnect(); conn = TrustedGoogleMedia.open(thumbUrl, LocalCreationDownloader.getAuthToken(context, acc.accountName));
            }
            try (InputStream is = conn.getInputStream()) {
                BitmapFactory.Options o = new BitmapFactory.Options(); o.inPreferredConfig = Bitmap.Config.RGB_565; return BitmapFactory.decodeStream(is, null, o);
            } finally { conn.disconnect(); }
        } catch (Throwable ignored) { return null; }
    }

    private static void postCachedBitmap(ImageView iv, String tag, Bitmap bm) {
        if (bm == null) return; THUMB_CACHE.put(tag, bm);
        MAIN_HANDLER.post(() -> { if (tag.equals(iv.getTag())) iv.setImageBitmap(bm); });
    }

    private static void loadThumbAsync(Activity activity, ImageView iv, String urlStr, String dedupKey, int accountId) {
        iv.setImageDrawable(null); String tag = nonEmptyOrNull(urlStr) != null ? urlStr : (dedupKey != null ? dedupKey : ""); iv.setTag(tag);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Bitmap cached = THUMB_CACHE.get(tag); if (cached != null) { iv.setImageBitmap(cached); return; }
        if (urlStr != null && (urlStr.startsWith("content://") || urlStr.startsWith("file://") || urlStr.startsWith("/"))) {
            THUMB_POOL.execute(() -> postCachedBitmap(iv, tag, loadLocalThumbnail(activity, urlStr))); return;
        }
        if (nonEmptyOrNull(dedupKey) != null && currentAccount != null) {
            THUMB_POOL.execute(() -> {
                String lpPath = StorageScanner.resolveLocalFilePath(currentAccount, dedupKey);
                Bitmap bm = nonEmptyOrNull(lpPath) != null ? loadLocalThumbnail(activity, lpPath) : null;
                if (bm != null) { postCachedBitmap(iv, tag, bm); return; }
                if (nonEmptyOrNull(urlStr) != null) MAIN_HANDLER.post(() -> { if (tag.equals(iv.getTag())) bindGlideOrBackgroundFetch(activity, iv, urlStr, dedupKey, accountId, tag); });
            });
            return;
        }
        if (nonEmptyOrNull(urlStr) != null) bindGlideOrBackgroundFetch(activity, iv, urlStr, dedupKey, accountId, tag);
    }

    private static void bindGlideOrBackgroundFetch(Activity a, ImageView iv, String urlStr, String dedupKey, int accId, String tag) {
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        try {
            Object rm = getGlideRequestManager(a), rb = rm != null ? loadGlideRequestBuilder(rm, urlStr) : null;
            if (rb != null && applyGlideInto(rb, iv)) return;
        } catch (Throwable t) { Logger.printInfo(() -> "Glide loadThumbAsync error: " + t.getMessage()); }
        THUMB_POOL.execute(() -> {
            Bitmap bm = fetchThumbSync(a, urlStr, accId);
            if (bm == null && dedupKey != null && currentAccount != null) { String p = StorageScanner.resolveLocalFilePath(currentAccount, dedupKey); if (p != null) bm = loadLocalThumbnail(a, p); }
            postCachedBitmap(iv, tag, bm);
        });
    }

    // ─── Filter Cards, Inputs, Pickers, Biometrics, Presets, Storage Bar ────────
    private static View addFilterCard(Activity a, LinearLayout container, float d, Theme theme, Set<String> expSet,
                                      String title, String subtitle, FilterStateProvider stateProvider, CardContentBuilder builder) {
        boolean compact = isLargeLand(a);
        LinearLayout card = pad(col(a), dp(d, compact ? 9 : 14), dp(d, compact ? 5.5f : 9));
        card.setBackground(createCardDrawable(false, d, theme)); card.setLayoutParams(margins(lp(MATCH, WRAP), 0, 0, 0, dp(d, compact ? 3.5f : 5)));
        LinearLayout topRow = row(a, Gravity.CENTER_VERTICAL);
        topRow.addView(tv(a, title, compact ? 11.5f : 13.5f, theme.textPrimary, true), lp(0, WRAP, 1f));
        TextView tvBadge = pad(tv(a, "", compact ? 9.5f : 10.5f, theme.onPrimary, true), dp(d, compact ? 6 : 8), dp(d, compact ? 2 : 2.5f));
        tvBadge.setBackground(roundedDrawable(theme.primary, 10 * d)); tvBadge.setLayoutParams(margins(lp(WRAP, WRAP), 0, 0, dp(d, compact ? 5 : 8), 0));
        tvBadge.setVisibility(View.GONE); topRow.addView(tvBadge);

        ImageView ivChev = chevronIcon(a, expSet.contains(title) ? MaterialVectorDrawable.TYPE_CHEVRON_UP : MaterialVectorDrawable.TYPE_CHEVRON_DOWN, d, theme);
        ivChev.setContentDescription("expand/collapse"); int sz = dp(d, compact ? 16 : 20); ivChev.setLayoutParams(lp(sz, sz));
        topRow.addView(ivChev); card.addView(topRow);

        TextView tvS = nonEmptyOrNull(subtitle) != null ? tv(a, subtitle, 11.5f, theme.textSecondary, false) : null;
        if (tvS != null) { tvS.setPadding(0, dp(d, 2), 0, 0); tvS.setVisibility(expSet.contains(title) ? View.VISIBLE : View.GONE); card.addView(tvS); }
        LinearLayout content = col(a); content.setPadding(0, dp(d, 10), 0, dp(d, 4)); content.setVisibility(expSet.contains(title) ? View.VISIBLE : View.GONE);
        Runnable updateBadge = () -> {
            String lbl = stateProvider != null ? stateProvider.getActiveLabel() : null; boolean has = lbl != null && !lbl.isEmpty();
            if (has) tvBadge.setText(lbl); tvBadge.setVisibility(has ? View.VISIBLE : View.GONE); card.setBackground(createCardDrawable(has, d, theme));
        };
        builder.build(content, updateBadge); updateBadge.run(); card.addView(content);

        Runnable collapseThis = () -> {
            expSet.remove(title); content.setVisibility(View.GONE); if (tvS != null) tvS.setVisibility(View.GONE);
            ivChev.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHEVRON_DOWN, theme.textSecondary));
        };
        card.setTag(collapseThis); card.setClickable(true);
        card.setOnClickListener(v -> {
            if (expSet.contains(title)) { collapseThis.run(); return; }
            for (int i = 0; i < container.getChildCount(); i++) {
                View ch = container.getChildAt(i);
                if (ch.getTag() instanceof Runnable) ((Runnable) ch.getTag()).run();
                else if (ch instanceof ViewGroup) for (int j = 0; j < ((ViewGroup) ch).getChildCount(); j++)
                    if (((ViewGroup) ch).getChildAt(j).getTag() instanceof Runnable) ((Runnable) ((ViewGroup) ch).getChildAt(j).getTag()).run();
            }
            expSet.clear(); expSet.add(title); content.setVisibility(View.VISIBLE);
            if (tvS != null) tvS.setVisibility(View.VISIBLE);
            ivChev.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHEVRON_UP, theme.textSecondary));
        });
        return card;
    }

    private static void addHorizontalOrStackedInputs(Activity a, LinearLayout content, float d, View v1, View v2) {
        if (isLargeLand(a)) {
            LinearLayout r = row(a);
            v1.setLayoutParams(margins(lp(0, WRAP, 1f), 0, 0, dp(d, 4), 0)); v2.setLayoutParams(margins(lp(0, WRAP, 1f), dp(d, 4), 0, 0, 0));
            r.addView(v1); r.addView(v2); content.addView(r);
        } else { content.addView(v1); content.addView(v2); }
    }

    private static void showCardIf(Map<String, View> cards, String key, boolean show) { View v = show ? cards.get(key) : null; if (v != null) v.setVisibility(View.VISIBLE); }

    private static int updateFilterVisibility(Activity a, StorageScanner.SourceType src, Map<String, View> cards, LinearLayout container, float d) {
        if (cards == null || cards.isEmpty()) return 0;
        for (View v : cards.values()) if (v != null) v.setVisibility(View.GONE);
        for (String k : new String[]{"dateInterval", "similarity", "duration", "type", "sortBySize"}) showCardIf(cards, k, true);
        showCardIf(cards, "includeAlbums", src == StorageScanner.SourceType.ALBUMS);
        showCardIf(cards, "search", src == StorageScanner.SourceType.SEARCH); showCardIf(cards, "favorite", src == StorageScanner.SourceType.SEARCH);
        boolean libSearchFav = src == StorageScanner.SourceType.LIBRARY || src == StorageScanner.SourceType.SEARCH || src == StorageScanner.SourceType.FAVORITES;
        for (String k : new String[]{"owned", "uploadStatus", "archive"}) showCardIf(cards, k, libSearchFav);
        showCardIf(cards, "excludeFavorites", src == StorageScanner.SourceType.LIBRARY);
        if (src != StorageScanner.SourceType.TRASH) {
            for (String k : new String[]{"quality", "size", "resolution", "location", "filename", "description", "space"}) showCardIf(cards, k, true);
            showCardIf(cards, "excludeAlbums", src != StorageScanner.SourceType.LOCKED); showCardIf(cards, "excludeShared", src != StorageScanner.SourceType.SHARED);
        }
        if (container == null) { int n = 0; for (View card : cards.values()) if (card != null && card.getVisibility() == View.VISIBLE) n++; return n; }
        container.removeAllViews();
        List<View> visible = new ArrayList<>();
        for (View card : cards.values()) if (card != null && card.getVisibility() == View.VISIBLE) {
            if (card.getParent() instanceof ViewGroup) ((ViewGroup) card.getParent()).removeView(card);
            visible.add(card);
        }
        if (isLargeLand(a)) {
            for (int i = 0; i < visible.size(); i += 2) {
                LinearLayout r = row(a); r.setLayoutParams(lp(MATCH, WRAP));
                View c1 = visible.get(i); c1.setLayoutParams(margins(lp(0, WRAP, 1f), 0, 0, dp(d, 3), dp(d, 3.5f))); r.addView(c1);
                if (i + 1 < visible.size()) { View c2 = visible.get(i + 1); c2.setLayoutParams(margins(lp(0, WRAP, 1f), dp(d, 3), 0, 0, dp(d, 3.5f))); r.addView(c2); }
                else { View sp = new View(a); sp.setLayoutParams(margins(lp(0, 0, 1f), dp(d, 3), 0, 0, 0)); r.addView(sp); }
                container.addView(r);
            }
        } else for (View card : visible) { card.setLayoutParams(margins(lp(MATCH, WRAP), 0, 0, 0, dp(d, 6))); container.addView(card); }
        return visible.size();
    }

    private static void showDateTimePickerDialog(Activity a, long initialMs, OnDateTimeSelectedListener listener) {
        Calendar c = Calendar.getInstance(); if (initialMs > 0) c.setTimeInMillis(initialMs);
        new DatePickerDialog(a, (v, y, m, day) -> {
            c.set(y, m, day);
            new TimePickerDialog(a, (v2, h, min) -> { c.set(Calendar.HOUR_OF_DAY, h); c.set(Calendar.MINUTE, min); c.set(Calendar.SECOND, 0); listener.onSelected(c.getTimeInMillis()); },
                    c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private static LinearLayout createDateTimePickerRow(Activity a, float d, Theme t, String label, long initialEpochMs, OnDateTimeSelectedListener listener) {
        LinearLayout box = col(a); box.setPadding(0, dp(d, 4), 0, dp(d, 8));
        TextView tvLbl = tv(a, label, 12f, t.textPrimary, true); tvLbl.setPadding(0, 0, 0, dp(d, 4)); box.addView(tvLbl);
        LinearLayout ctrls = row(a, Gravity.CENTER_VERTICAL);
        Calendar cal = Calendar.getInstance(); if (initialEpochMs > 0) cal.setTimeInMillis(initialEpochMs);
        SimpleDateFormat dFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()), tFmt = new SimpleDateFormat("HH:mm", Locale.getDefault());
        TextView btnDate = pad(tv(a, initialEpochMs > 0 ? dFmt.format(new Date(initialEpochMs)) : "Select Date", 12.5f, initialEpochMs > 0 ? t.primary : t.textSecondary, false), dp(d, 12), dp(d, 8));
        TextView btnTime = pad(tv(a, initialEpochMs > 0 ? tFmt.format(new Date(initialEpochMs)) : "Select Time", 12.5f, initialEpochMs > 0 ? t.primary : t.textSecondary, false), dp(d, 12), dp(d, 8));
        for (TextView b : new TextView[]{btnDate, btnTime}) { b.setGravity(Gravity.CENTER); b.setBackground(roundedDrawable(t.searchInputBg, 8 * d)); }
        btnDate.setLayoutParams(margins(lp(0, WRAP, 1.2f), 0, 0, dp(d, 6), 0)); btnTime.setLayoutParams(margins(lp(0, WRAP, 1f), 0, 0, dp(d, 6), 0));
        TextView btnClear = pad(tv(a, "Clear", 11.5f, dangerFg(t), false), dp(d, 10), dp(d, 8));
        btnClear.setGravity(Gravity.CENTER); btnClear.setBackground(roundedDrawable(t.surfaceContainer, 8 * d));
        clickable(btnDate, () -> new DatePickerDialog(a, (view, y, m, day) -> { cal.set(y, m, day); btnDate.setText(dFmt.format(cal.getTime())); btnDate.setTextColor(t.primary); listener.onSelected(cal.getTimeInMillis()); }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show());
        clickable(btnTime, () -> new TimePickerDialog(a, (view, h, min) -> { cal.set(Calendar.HOUR_OF_DAY, h); cal.set(Calendar.MINUTE, min); cal.set(Calendar.SECOND, 0); btnTime.setText(tFmt.format(cal.getTime())); btnTime.setTextColor(t.primary); listener.onSelected(cal.getTimeInMillis()); }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show());
        clickable(btnClear, () -> { btnDate.setText("Select Date"); btnDate.setTextColor(t.textSecondary); btnTime.setText("Select Time"); btnTime.setTextColor(t.textSecondary); listener.onSelected(0); });
        ctrls.addView(btnDate); ctrls.addView(btnTime); ctrls.addView(btnClear); box.addView(ctrls);
        return box;
    }

    public static long parseBytesInput(String s) {
        if (s == null) return 0; String str = s.trim().toUpperCase(Locale.ROOT).replace(",", ""); if (str.isEmpty()) return 0;
        try {
            if (str.endsWith("GB") || str.endsWith("G")) return (long) (Double.parseDouble(str.replaceAll("[A-Z]", "").trim()) * (1L << 30));
            if (str.endsWith("MB") || str.endsWith("M")) return (long) (Double.parseDouble(str.replaceAll("[A-Z]", "").trim()) * (1L << 20));
            if (str.endsWith("KB") || str.endsWith("K")) return (long) (Double.parseDouble(str.replaceAll("[A-Z]", "").trim()) * 1024L);
            return Long.parseLong(str);
        } catch (Exception ignored) { return 0; }
    }
    private static int parseIntOrZero(String s) { try { return Integer.parseInt(s); } catch (Exception e) { return 0; } }
    private static float parseFloatOrZero(String s) { try { return Float.parseFloat(s); } catch (Exception e) { return 0f; } }
    private static Double parseDoubleOrNull(String s) { try { return Double.parseDouble(s); } catch (Exception e) { return null; } }

    private static RadioGroup createRadioGroup(Activity a, String[] labels, int defIdx, Theme t, OnRadioSelected listener) {
        RadioGroup rg = new RadioGroup(a); float d = a.getResources().getDisplayMetrics().density; boolean horiz = isLargeLand(a);
        rg.setOrientation(horiz ? RadioGroup.HORIZONTAL : RadioGroup.VERTICAL);
        if (horiz) rg.setLayoutParams(margins(lp(MATCH, WRAP), 0, dp(d, 4), 0, dp(d, 4)));
        int selId = -1;
        for (int i = 0; i < labels.length; i++) {
            RadioButton rb = new RadioButton(a); int id = View.generateViewId(); rb.setId(id); rb.setTag(i); rb.setText(labels[i]); boolean chk = i == defIdx;
            if (horiz) {
                rb.setTextSize(labels.length > 3 ? 10.5f : 11.5f); rb.setTypeface(null, Typeface.BOLD); rb.setGravity(Gravity.CENTER);
                rb.setButtonDrawable(new ColorDrawable(Color.TRANSPARENT)); pad(rb, dp(d, 4), dp(d, 6.5f));
                rb.setTextColor(chk ? t.onPrimaryContainer : t.textSecondary); rb.setBackground(roundedDrawable(chk ? t.primaryContainer : t.surfaceContainer, 10 * d));
                RadioGroup.LayoutParams rLp = new RadioGroup.LayoutParams(0, WRAP, 1f); if (i > 0) rLp.leftMargin = dp(d, 4); rb.setLayoutParams(rLp);
            } else { rb.setTextSize(13f); rb.setTextColor(t.textPrimary); rb.setPadding(rb.getPaddingLeft(), dp(d, 6), rb.getPaddingRight(), dp(d, 6)); }
            rg.addView(rb); if (chk) selId = id;
        }
        if (selId != -1) rg.check(selId);
        rg.setOnCheckedChangeListener((group, cid) -> {
            if (horiz) for (int c = 0; c < group.getChildCount(); c++) {
                View ch = group.getChildAt(c);
                if (ch instanceof RadioButton) {
                    boolean on = ch.getId() == cid;
                    ch.setBackground(roundedDrawable(on ? t.primaryContainer : t.surfaceContainer, 10 * d));
                    ((RadioButton) ch).setTextColor(on ? t.onPrimaryContainer : t.textSecondary);
                }
            }
            View v = group.findViewById(cid);
            if (v != null && v.getTag() instanceof Integer) { listener.onSelected((Integer) v.getTag()); return; }
            for (int i = 0; i < group.getChildCount(); i++) if (group.getChildAt(i).getId() == cid) { listener.onSelected(i); break; }
        });
        return rg;
    }

    private static void showActionConfirmDialog(Activity a, String title, String msg, String okText, Runnable onOk) {
        createM3MessageDialog(a, title != null && !title.isEmpty() ? title : "Confirm Action", msg, okText != null ? okText : "Confirm", onOk != null ? onOk : () -> {}, true).show();
    }

    private static String getItemKey(StorageScanner.MediaItem it) {
        if (it == null) return "";
        if (it.mediaKey != null && !it.mediaKey.isEmpty()) return it.mediaKey;
        return (it.filename != null && !it.filename.isEmpty()) ? it.filename : String.valueOf(it.dedupKey);
    }

    private static GradientDrawable createCardDrawable(boolean active, float d, Theme t) {
        return outlinedDrawable(active ? t.cardActive : t.card, active ? t.cardBorderActive : t.cardBorder, active ? dp(d, 2) : Math.max(1, dp(d, 1)), 14 * d);
    }

    @SuppressLint("MissingPermission")
    private static void authenticateLockedFolderAccess(Activity a, Runnable onSuccess, Runnable onCancelled) {
        if (a == null || a.isFinishing() || a.isDestroyed()) { if (onCancelled != null) onCancelled.run(); return; }
        try {
            KeyguardManager km = (KeyguardManager) a.getSystemService(Context.KEYGUARD_SERVICE);
            if (km != null && !km.isDeviceSecure()) { if (onSuccess != null) onSuccess.run(); return; }
            if (Build.VERSION.SDK_INT >= 28) {
                BiometricPrompt.Builder b = new BiometricPrompt.Builder(a).setTitle("Locked Folder").setDescription("Authenticate to view private media in Locked Folder");
                Executor exec = MAIN_HANDLER::post;
                if (Build.VERSION.SDK_INT >= 30) b.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
                else if (Build.VERSION.SDK_INT >= 29) b.setDeviceCredentialAllowed(true);
                else b.setNegativeButton("Cancel", exec, (d, w) -> { if (onCancelled != null) onCancelled.run(); });
                b.build().authenticate(new CancellationSignal(), exec, new BiometricPrompt.AuthenticationCallback() {
                    @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult r) { MAIN_HANDLER.post(() -> { if (onSuccess != null) onSuccess.run(); }); }
                    @Override public void onAuthenticationError(int code, CharSequence err) { MAIN_HANDLER.post(() -> { if (onCancelled != null) onCancelled.run(); }); }
                });
                return;
            }
        } catch (Throwable t) { Logger.printException(() -> "Biometric authentication error; keeping Locked Folder closed", t); }
        if (onCancelled != null) onCancelled.run();
    }

    private static View buildQuickCleanPresets(Activity a, float d, Theme theme, CriteriaConsumer onPresetSelected) {
        HorizontalScrollView hScroll = new HorizontalScrollView(a); hScroll.setHorizontalScrollBarEnabled(false);
        hScroll.setLayoutParams(margins(lp(MATCH, WRAP), 0, dp(d, 4), 0, dp(d, 6)));
        LinearLayout r = pad(row(a), dp(d, 2), dp(d, 2)); List<LinearLayout> cards = new ArrayList<>(); int[] activeIdx = {-1};
        Runnable syncStyles = () -> {
            for (int i = 0; i < cards.size(); i++) {
                LinearLayout pc = cards.get(i); boolean sel = i == activeIdx[0];
                pc.setBackground(ripplePillDrawable(sel ? theme.primary : theme.surfaceContainer, 0x225AE3CF, sel ? theme.primary : theme.cardBorder, sel ? dp(d, 2) : Math.max(1, dp(d, 1)), 14 * d));
                if (pc.getChildCount() >= 3) {
                    ((ImageView) pc.getChildAt(0)).setColorFilter(sel ? theme.onPrimary : theme.primary);
                    ((TextView) pc.getChildAt(1)).setTextColor(sel ? theme.onPrimary : theme.textPrimary);
                    TextView tvS = (TextView) pc.getChildAt(2); tvS.setTextColor(sel ? theme.onPrimaryContainer : theme.textSecondary);
                    tvS.setBackground(roundedDrawable(sel ? theme.cardActive : theme.card, 8 * d));
                }
            }
        };
        Object[][] presets = {
                {MaterialVectorDrawable.TYPE_REFRESH, "Burst Duplicates", "0.80"}, {MaterialVectorDrawable.TYPE_PHOTO, "Old Screenshots", "> 90d"},
                {MaterialVectorDrawable.TYPE_VIDEO, "Heavy Videos", "> 500 MB"}, {MaterialVectorDrawable.TYPE_SHIELD, "Quota Hogs", "Cloud"},
                {MaterialVectorDrawable.TYPE_FOLDER, "Chat Media", "WhatsApp"}
        };
        for (int i = 0; i < presets.length; i++) {
            final int idx = i;
            LinearLayout card = createPresetCard(a, (Integer) presets[i][0], (String) presets[i][1], (String) presets[i][2], d, theme, () -> {
                activeIdx[0] = idx; syncStyles.run(); StorageScanner.FilterCriteria c = new StorageScanner.FilterCriteria(); c.source = StorageScanner.SourceType.LIBRARY;
                if (idx == 0) c.similarityThreshold = 0.80f;
                else if (idx == 1) { c.mediaType = "image"; c.fileNameRegex = "(?i).*screenshot.*"; c.higherBoundaryDate = System.currentTimeMillis() - (90L * 24 * 3600 * 1000); }
                else if (idx == 2) { c.mediaType = "video"; c.lowerBoundarySize = 500L << 20; }
                else if (idx == 3) { c.space = StorageScanner.SpaceFilter.CONSUMING; c.quality = "original"; }
                else c.fileNameRegex = "(?i).*(IMG-WA|VID-WA|WhatsApp|Telegram).*";
                onPresetSelected.accept(c);
            });
            cards.add(card); r.addView(card);
        }
        syncStyles.run(); hScroll.addView(r); return hScroll;
    }

    private static LinearLayout createPresetCard(Activity a, int iconType, String title, String sub, float d, Theme theme, Runnable onClick) {
        LinearLayout card = pad(row(a, Gravity.CENTER_VERTICAL), dp(d, 12), dp(d, 8)); card.setMinimumHeight(dp(d, 40));
        card.setBackground(ripplePillDrawable(theme.surfaceContainer, 0x225AE3CF, theme.cardBorder, Math.max(1, dp(d, 1)), 14 * d));
        card.setLayoutParams(margins(lp(WRAP, WRAP), 0, 0, dp(d, 8), 0));
        ImageView iv = new ImageView(a); iv.setImageDrawable(new MaterialVectorDrawable(iconType, theme.primary));
        card.addView(iv, margins(lp(dp(d, 16), dp(d, 16)), 0, 0, dp(d, 7), 0));
        TextView tvT = tv(a, title, 12.5f, theme.textPrimary, true); tvT.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD)); card.addView(tvT);
        TextView tvSub = pad(tv(a, sub, 10.5f, theme.textSecondary, true), dp(d, 6), dp(d, 2)); tvSub.setBackground(roundedDrawable(theme.card, 8 * d));
        card.addView(tvSub, margins(lp(WRAP, WRAP), dp(d, 6), 0, 0, 0)); clickable(card, onClick);
        return card;
    }

    /** Remembered for the session only; the card opens expanded after a restart. */
    private static volatile boolean sStorageCardCollapsed;

    public static View buildStorageBreakdownBar(Activity a, float d, Theme theme, StorageScanner.StorageBreakdown b) {
        int cPad = dp(d, 14);
        LinearLayout container = pad(col(a), cPad, cPad, cPad, dp(d, 10));
        container.setBackground(outlinedDrawable(theme.headerCardBg, theme.cardBorder, Math.max(1, dp(d, 1)), 16 * d));
        container.setLayoutParams(margins(lp(MATCH, WRAP), 0, dp(d, 2), 0, dp(d, 10)));
        LinearLayout bar = row(a); bar.setBackground(roundedDrawable(theme.card, 5 * d)); clipToRoundedRect(bar, 5 * d);
        bar.setLayoutParams(margins(lp(MATCH, dp(d, 8)), 0, 0, 0, dp(d, 10)));
        long total = Math.max(1, b.totalBytes), otherBytes = Math.max(0, b.totalBytes - (b.photoBytes + b.videoBytes + b.screenshotBytes));
        int[] cols = {0xFF4C8DF6, 0xFFA87FFB, 0xFFFFB74D, 0xFF26A69A}; long[] segs = {b.photoBytes, b.videoBytes, b.screenshotBytes, otherBytes};
        for (int i = 0; i < segs.length; i++) if (segs[i] > 0) { View seg = new View(a); seg.setBackgroundColor(cols[i]); bar.addView(seg, lp(0, MATCH, (float) segs[i] / total)); }
        container.addView(bar);

        long devFree = getFreeDeviceBytes();
        TextView tvCompact = tv(a, StorageScanner.formatBytes(b.freeBytes) + " free of " + StorageScanner.formatBytes(b.totalBytes) + " · tap for details",
                11.5f, theme.textSecondary, false);
        singleLine(tvCompact); container.addView(tvCompact);
        LinearLayout stats = row(a); stats.setLayoutParams(margins(lp(MATCH, WRAP), 0, 0, 0, dp(d, 10)));
        stats.addView(createStatCell(a, "Cloud total", StorageScanner.formatBytes(b.totalBytes), d, theme));
        stats.addView(createStatCell(a, "Uses quota", StorageScanner.formatBytes(b.quotaBytes), d, theme));
        stats.addView(createStatCell(a, "Cloud free", StorageScanner.formatBytes(b.freeBytes), d, theme));
        if (devFree > 0L) stats.addView(createStatCell(a, "Device free", StorageScanner.formatBytes(devFree), d, theme));
        container.addView(stats);

        HorizontalScrollView hLeg = new HorizontalScrollView(a); hLeg.setHorizontalScrollBarEnabled(false); LinearLayout legRow = row(a);
        if (b.photoBytes > 0) legRow.addView(createLegendItem(a, MaterialVectorDrawable.TYPE_PHOTO, "Photos: " + StorageScanner.formatBytes(b.photoBytes), cols[0], d, theme));
        if (b.videoBytes > 0) legRow.addView(createLegendItem(a, MaterialVectorDrawable.TYPE_VIDEO, "Videos: " + StorageScanner.formatBytes(b.videoBytes), cols[1], d, theme));
        if (b.screenshotBytes > 0) legRow.addView(createLegendItem(a, MaterialVectorDrawable.TYPE_PHOTO, "Screenshots: " + StorageScanner.formatBytes(b.screenshotBytes), cols[2], d, theme));
        hLeg.addView(legRow); container.addView(hLeg);
        Runnable syncCollapsed = () -> {
            tvCompact.setVisibility(sStorageCardCollapsed ? View.VISIBLE : View.GONE);
            stats.setVisibility(sStorageCardCollapsed ? View.GONE : View.VISIBLE);
            hLeg.setVisibility(sStorageCardCollapsed ? View.GONE : View.VISIBLE);
        };
        syncCollapsed.run();
        clickable(container, () -> { sStorageCardCollapsed = !sStorageCardCollapsed; syncCollapsed.run(); });
        container.setContentDescription("Storage summary. Tap to collapse or expand.");
        return container;
    }

    /** One equal-width figure in the storage card: small label above, value below, each on a single line. */
    /** Shrinks single-line text (never below minSp) until it fits the space its parent gives it. */
    private static void fitTextToWidth(TextView tv, View bounds, float maxSp, float minSp) {
        bounds.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            int avail = (r - l) - bounds.getPaddingLeft() - bounds.getPaddingRight() - tv.getPaddingLeft() - tv.getPaddingRight();
            CharSequence text = tv.getText();
            if (avail <= 0 || text == null || text.length() == 0) return;
            android.util.DisplayMetrics dm = tv.getResources().getDisplayMetrics();
            android.graphics.Paint p = new android.graphics.Paint(tv.getPaint());
            float sp = maxSp;
            while (true) {
                p.setTextSize(android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP, sp, dm));
                if (sp <= minSp || p.measureText(text, 0, text.length()) <= avail) break;
                sp -= 0.5f;
            }
            final float target = sp;
            float px = android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP, target, dm);
            if (Math.abs(tv.getTextSize() - px) > 0.5f) tv.post(() -> tv.setTextSize(target));
        });
    }

    private static View createStatCell(Activity a, String label, String value, float d, Theme theme) {
        LinearLayout cell = col(a); cell.setLayoutParams(lp(0, WRAP, 1f)); cell.setPadding(0, 0, dp(d, 6), 0);
        TextView tvLabel = tv(a, label, 10.5f, theme.textSecondary, false); singleLine(tvLabel);
        TextView tvValue = tv(a, value, 13.5f, theme.textPrimary, true); singleLine(tvValue);
        tvValue.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD)); tvValue.setPadding(0, dp(d, 2), 0, 0);
        cell.addView(tvLabel); cell.addView(tvValue);
        fitTextToWidth(tvValue, cell, 13.5f, 9.5f);
        return cell;
    }

    private static View createLegendItem(Activity a, int iconType, String label, int dotColor, float d, Theme theme) {
        TextView v = pad(tv(a, label, 11.5f, theme.textPrimary, true), dp(d, 10), dp(d, 5));
        v.setGravity(Gravity.CENTER); v.setBackground(outlinedDrawable(theme.card, dotColor, Math.max(1, dp(d, 1)), 10 * d));
        setLeftIcon(v, iconType, dotColor, d, 13, 6); v.setLayoutParams(margins(lp(WRAP, WRAP), 0, 0, dp(d, 8), 0));
        return v;
    }
}
