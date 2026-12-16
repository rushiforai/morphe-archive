package app.morphe.extension.gphotos.usbscanner;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.provider.DocumentsContract;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import java.util.*;

import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.BoolCallback;
import static app.morphe.extension.shared.settings.MorpheUiPrimitives.*;

/** Built-in Material-style External Storage & USB Media Scanner UI (Android 9 -> Android 17). */
public final class UsbScannerActivity extends Activity {

    private static final int REQ_OPEN_DOCUMENT_TREE = 4091;
    private static final String[] SPEED_LABELS = {"Cool (20)", "Balanced (35)", "Fast (Max)"};

    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private boolean darkMode;
    private float density;
    private int colorBg, colorCard, colorCardBorder, colorTextPrimary, colorTextSecondary, colorAccent, colorDanger, colorSuccess;
    private TextView statusBadgeView, statusTitleView, statusDetailView, detectedHeaderView, cacheSummaryView;
    private ProgressBar progressBar;
    private LinearLayout detectedCardView, detectedContainer, drivesContainer;
    private final TextView[] speedModePills = new TextView[3];

    private final Runnable refreshRunnable = new Runnable() {
        @Override public void run() {
            refreshAll();
            UsbScannerDatabase db = UsbScannerDatabase.getInstance(UsbScannerActivity.this);
            boolean hashing = false;
            if (UsbScannerConfig.isScannerActive(UsbScannerActivity.this)) {
                int tgt;
                if (UsbScannerConfig.isHashOnlyBackedUpFoldersEnabled(UsbScannerActivity.this)) {
                    Set<Integer> b = UsbMediaStoreBridge.getBackupEnabledBucketIds(UsbScannerActivity.this);
                    boolean m = UsbMediaStoreBridge.isMainBackupEnabled(UsbScannerActivity.this);
                    tgt = db.getActiveExternalCountForBuckets(b, m);
                    hashing = tgt > 0 && db.getActiveExternalCachedSha1CountForBuckets(b, m) < tgt;
                } else {
                    tgt = db.getActiveExternalCount();
                    hashing = tgt > 0 && db.getActiveExternalCachedSha1Count() < tgt;
                }
            }
            uiHandler.postDelayed(this, (UsbMediaScannerEngine.PROGRESS.running || UsbMediaScannerEngine.PROGRESS.enriching) ? 700L : (hashing ? 1000L : 2500L));
        }
    };

    private void refreshAll() { updateStatusCard(); refreshDetectedVolumes(); refreshDrivesList(); updateCacheSummary(); }

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        UsbMediaStoreBridge.init(this);
        density = getResources().getDisplayMetrics().density;
        darkMode = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        colorBg = Color.parseColor(darkMode ? "#111318" : "#F8F9FA");
        colorCard = Color.parseColor(darkMode ? "#1B1F27" : "#FFFFFF");
        colorCardBorder = Color.parseColor(darkMode ? "#2A303C" : "#DADCE0");
        colorTextPrimary = Color.parseColor(darkMode ? "#F1F3F4" : "#202124");
        colorTextSecondary = Color.parseColor(darkMode ? "#9AA0A6" : "#5F6368");
        colorAccent = Color.parseColor(darkMode ? "#8AB4F8" : "#1A73E8");
        colorDanger = Color.parseColor(darkMode ? "#F28B82" : "#D93025");
        colorSuccess = Color.parseColor(darkMode ? "#81C995" : "#188038");

        View ui = buildUi();
        setContentView(ui);
        configureSystemBars();
        ui.post(this::configureSystemBars);
        refreshAll();
    }

    @Override protected void onResume() {
        super.onResume();
        UsbScannerConfig.invalidateCache();
        refreshAll();
        uiHandler.removeCallbacks(refreshRunnable);
        uiHandler.postDelayed(refreshRunnable, 500L);
    }

    @Override protected void onPause() { super.onPause(); uiHandler.removeCallbacks(refreshRunnable); }

    @SuppressWarnings("deprecation")
    private void configureSystemBars() {
        try {
            Window window = getWindow();
            if (Build.VERSION.SDK_INT < 35) { window.setStatusBarColor(colorBg); window.setNavigationBarColor(colorBg); }
            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsetsController ctrl = window.getInsetsController();
                if (ctrl != null) {
                    int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    ctrl.setSystemBarsAppearance(darkMode ? 0 : light, light);
                }
            } else if (!darkMode) {
                View decor = window.getDecorView();
                int vis = decor.getSystemUiVisibility() | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= 26) vis |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                decor.setSystemUiVisibility(vis);
            }
        } catch (Throwable ignored) {}
    }

    @SuppressWarnings("deprecation")
    private View buildUi() {
        LinearLayout root = col(this);
        root.setBackgroundColor(colorBg);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            } else {
                v.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });

        LinearLayout header = pad(row(this), dp(12), dp(14), dp(16), dp(14));
        TextView backBtn = pad(tv(this, "\u2190", 22f, colorTextPrimary, false), dp(8), dp(4), dp(14), dp(4));
        backBtn.setOnClickListener(v -> finish());
        header.addView(backBtn);
        header.addView(tv(this, "USB & External Storage", 20f, colorTextPrimary, true));
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout content = pad(col(this), dp(16), dp(4), dp(16), dp(28));

        LinearLayout statusCard = makeCard(), shRow = row(this);
        statusTitleView = tv(this, "", 16f, colorTextPrimary, true);
        statusBadgeView = pad(tv(this, "", 11f, colorAccent, true), dp(10), dp(4));
        shRow.addView(statusTitleView, lp(0, WRAP, 1f));
        shRow.addView(statusBadgeView);
        statusCard.addView(shRow);

        statusDetailView = pad(tv(this, "", 13f, colorTextSecondary, false), 0, dp(6), 0, dp(8));
        statusCard.addView(statusDetailView);
        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setVisibility(View.GONE);
        statusCard.addView(progressBar, lp(MATCH, dp(6)));

        LinearLayout btnRow = pad(row(this), 0, dp(10), 0, 0);
        btnRow.addView(makePillBtn("+ Add Any Folder", colorAccent, darkMode ? Color.parseColor("#111318") : Color.WHITE, 0, () -> startSafPicker(null)),
                margins(lp(0, dp(42), 1.3f), 0, 0, dp(8), 0));
        btnRow.addView(makePillBtn("Rescan", Color.TRANSPARENT, colorAccent, colorAccent, () -> {
            if (!UsbScannerConfig.isScannerActive(this)) { toast(this, "Add a USB drive or enable Always Mirror first"); return; }
            UsbMediaStoreBridge.triggerAsyncScan(false);
            toast(this, "Fast scan started...");
            uiHandler.postDelayed(this::updateStatusCard, 250L);
        }), lp(0, dp(42), 0.7f));
        statusCard.addView(btnRow);
        content.addView(statusCard, cardParams());

        detectedHeaderView = makeSectionHeader("DETECTED USB & SD DRIVES");
        content.addView(detectedHeaderView);
        detectedCardView = makeCard();
        detectedContainer = col(this);
        detectedCardView.addView(detectedContainer);
        content.addView(detectedCardView, cardParams());

        content.addView(makeSectionHeader("AUTHORIZED FOLDERS"));
        LinearLayout drivesCard = makeCard();
        drivesContainer = col(this);
        drivesCard.addView(drivesContainer);
        content.addView(drivesCard, cardParams());

        content.addView(makeSectionHeader("SCANNER SETTINGS"));
        LinearLayout settingsCard = makeCard();
        addHashingSpeedSelectorRow(settingsCard);
        addDivider(settingsCard);
        addToggleRow(settingsCard, "Only hash backed-up folders",
                "Smart mode: skips hashing unbacked-up USB folders during background scans (0 reads, 0 heat). Tapping Back up now on any single item still works on demand.",
                UsbScannerConfig.isHashOnlyBackedUpFoldersEnabled(this), c -> {
                    UsbScannerConfig.setHashOnlyBackedUpFoldersEnabled(this, c);
                    if (!c && UsbScannerConfig.isScannerActive(this)) { UsbMediaStoreBridge.triggerHashForBuckets(this, null); toast(this, "Hashing all USB folders..."); }
                    else toast(this, c ? "Smart mode: hashing backed-up folders only" : "Hashing all USB folders");
                    updateStatusCard(); updateCacheSummary();
                });
        addDivider(settingsCard);
        addToggleRow(settingsCard, "Background EXIF & video metadata",
                "Phase 1 indexes in ~2s. Phase 2 gently extracts exact EXIF dates, dimensions & video duration in background.",
                UsbScannerConfig.isExifEnrichmentEnabled(this), c -> {
                    UsbScannerConfig.setExifEnrichmentEnabled(this, c);
                    if (!c) UsbMediaScannerEngine.cancelEnrichment();
                    else if (UsbScannerConfig.isScannerActive(this)) UsbMediaStoreBridge.triggerAsyncScan(false);
                    updateStatusCard();
                });
        addDivider(settingsCard);
        addToggleRow(settingsCard, "Tag USB folders with \"(USB)\"",
                "Shows pendrive folders as \"Photos (USB)\" so they stand out from internal folders.",
                UsbScannerConfig.isTagUsbFoldersEnabled(this), c -> {
                    UsbScannerConfig.setTagUsbFoldersEnabled(this, c);
                    if (UsbScannerConfig.isScannerActive(this)) { UsbMediaStoreBridge.triggerAsyncScan(false); toast(this, "Updating folder labels..."); }
                });
        addDivider(settingsCard);
        addToggleRow(settingsCard, "Use USB volume_name (Experimental)",
                "Tags pendrive rows with their real volume UUID (e.g. fb76-dff0) instead of external_primary.",
                UsbScannerConfig.isUseUsbVolumeNameEnabled(this), c -> {
                    UsbScannerConfig.setUseUsbVolumeNameEnabled(this, c);
                    if (UsbScannerConfig.isScannerActive(this)) { UsbMediaStoreBridge.triggerAsyncScan(false); toast(this, "Updating volume_name..."); }
                });
        addDivider(settingsCard);
        addToggleRow(settingsCard, "Always mirror OS MediaStore",
                "Off = zero-overhead passthrough until a USB folder is added. Turn on for devices with broken MediaStore.",
                UsbScannerConfig.isAlwaysMirrorEnabled(this), c -> {
                    UsbScannerConfig.setAlwaysMirrorEnabled(this, c);
                    if (c) UsbMediaStoreBridge.triggerAsyncScan(false);
                    updateStatusCard();
                });
        addDivider(settingsCard);

        LinearLayout maintRow = pad(col(this), 0, dp(8), 0, 0), maintBtns = row(this);
        cacheSummaryView = pad(tv(this, "", 12f, colorTextSecondary, false), 0, 0, 0, dp(8));
        maintRow.addView(cacheSummaryView);
        maintBtns.addView(makePillBtn("Full EXIF Rescan", Color.TRANSPARENT, colorAccent, colorAccent, () -> {
            if (!UsbScannerConfig.isScannerActive(this)) { toast(this, "Scanner is in passthrough mode"); return; }
            UsbMediaStoreBridge.triggerAsyncScan(true);
            toast(this, "Full metadata rescan started...");
        }), margins(lp(0, dp(38), 1f), 0, 0, dp(8), 0));
        maintBtns.addView(makePillBtn("Clear SAF Cache", Color.TRANSPARENT, colorAccent, colorAccent, () -> {
            long freed = UsbMediaStoreBridge.clearSafCache(this);
            updateCacheSummary();
            toast(this, String.format(Locale.US, "Cleared %.1f MB", freed / (1024.0 * 1024.0)));
        }), lp(0, dp(38), 1f));
        maintRow.addView(maintBtns);
        settingsCard.addView(maintRow);
        content.addView(settingsCard, cardParams());

        content.addView(pad(tv(this,
                "Files stream directly from your USB drive (not copied to phone). After granting a drive, folders appear in Collections \u2192 On this device in ~2s. Enable backup per folder in Backup \u2192 Back up device folders.",
                12f, colorTextSecondary, false), dp(4), dp(4), dp(4), dp(8)));

        scroll.addView(content);
        root.addView(scroll, lp(MATCH, MATCH));
        return root;
    }

    private void refreshDetectedVolumes() {
        detectedContainer.removeAllViews();
        List<android.os.storage.StorageVolume> volumes = UsbScannerConfig.getMountedRemovableVolumes(this);
        int vis = volumes.isEmpty() ? View.GONE : View.VISIBLE;
        detectedHeaderView.setVisibility(vis); detectedCardView.setVisibility(vis);
        for (int i = 0; i < volumes.size(); i++) {
            android.os.storage.StorageVolume sv = volumes.get(i);
            if (i > 0) addDivider(detectedContainer);
            String desc = sv.getDescription(this), uuid = sv.getUuid();
            String label = (!TextUtils.isEmpty(desc) ? desc : "USB Drive") + (TextUtils.isEmpty(uuid) ? "" : " (" + uuid + ")");
            boolean granted = UsbScannerConfig.isVolumeAlreadyAuthorized(this, uuid);
            LinearLayout r = pad(row(this), 0, dp(6)), info = col(this);
            info.addView(tv(this, label, 14f, colorTextPrimary, true));
            info.addView(tv(this, granted ? "Authorized \u2022 Auto-syncs on plug/unplug" : "Mounted \u2022 Tap Grant to open directly in picker",
                    12f, granted ? colorSuccess : colorTextSecondary, false));
            r.addView(info, lp(0, WRAP, 1f));
            if (granted) {
                TextView ok = pad(tv(this, "ACTIVE", 11f, colorSuccess, true), dp(10), dp(4));
                ok.setBackground(roundedDrawable((colorSuccess & 0x00FFFFFF) | 0x22000000, dp(10)));
                r.addView(ok);
            } else {
                r.addView(makePillBtn("Grant", colorAccent, darkMode ? Color.parseColor("#111318") : Color.WHITE, 0, () -> startSafPicker(sv)), lp(WRAP, dp(36)));
            }
            detectedContainer.addView(r);
        }
    }

    private void startSafPicker(android.os.storage.StorageVolume sv) {
        try {
            Intent intent = (Build.VERSION.SDK_INT >= 29 && sv != null) ? sv.createOpenDocumentTreeIntent() : null;
            if (intent == null) intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION | Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);
            startActivityForResult(intent, REQ_OPEN_DOCUMENT_TREE);
        } catch (Throwable t) {
            if (sv != null) startSafPicker(null);
            else toast(this, "Cannot open Android folder picker: " + t.getMessage(), true);
        }
    }

    @Override protected void onActivityResult(int reqCode, int resCode, Intent data) {
        super.onActivityResult(reqCode, resCode, data);
        if (reqCode != REQ_OPEN_DOCUMENT_TREE || resCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            UsbScannerConfig.addCustomSafTreeUri(this, uri);
            UsbMediaStoreBridge.triggerAsyncScan(false);
            toast(this, "Added " + UsbScannerConfig.formatFriendlySafLabel(uri) + " — scanning...");
        } catch (Throwable t) { toast(this, "Failed persisting USB permission: " + t.getMessage(), true); }
        UsbScannerConfig.invalidateCache();
        updateStatusCard(); refreshDetectedVolumes(); refreshDrivesList();
    }

    private void updateStatusCard() {
        if (!UsbScannerConfig.isScannerActive(this)) {
            statusTitleView.setText("Scanner Idle (Passthrough)"); setBadge("PASSTHROUGH", colorTextSecondary);
            statusDetailView.setText("Zero overhead mode active. Plug in a USB drive and tap Grant, or tap \"+ Add Any Folder\".");
            progressBar.setVisibility(View.GONE);
            return;
        }
        UsbMediaScannerEngine.ScanProgress p = UsbMediaScannerEngine.PROGRESS;
        if (p.running) {
            statusTitleView.setText("Phase 1: Fast Indexing"); setBadge("SCANNING", colorAccent);
            statusDetailView.setText("Discovered " + p.phase1Discovered + " files" + (p.currentTarget.isEmpty() ? "" : " (" + p.currentTarget + ")") + "...");
            progressBar.setIndeterminate(true); progressBar.setVisibility(View.VISIBLE);
        } else if (p.enriching) {
            statusTitleView.setText("Phase 2: Background EXIF"); setBadge("ENRICHING", colorAccent);
            statusDetailView.setText(String.format(Locale.US, "%d items already visible in Photos (Phase 1: %.1fs). Enriching metadata: %d / %d",
                    p.totalActive, p.lastPhase1ElapsedMs / 1000.0, p.enrichDone, p.enrichTotal));
            progressBar.setIndeterminate(false); progressBar.setMax(Math.max(1, p.enrichTotal));
            progressBar.setProgress(Math.min(p.enrichDone, Math.max(1, p.enrichTotal)));
            progressBar.setVisibility(View.VISIBLE);
        } else {
            UsbScannerDatabase db = UsbScannerDatabase.getInstance(this);
            int saf = db.getActiveCountBySource(UsbScannerDatabase.SOURCE_SAF), fs = db.getActiveCountBySource(UsbScannerDatabase.SOURCE_FILESYSTEM);
            int nat = db.getActiveCountBySource(UsbScannerDatabase.SOURCE_NATIVE_MEDIASTORE), extTotal = db.getActiveExternalCount();
            boolean smart = UsbScannerConfig.isHashOnlyBackedUpFoldersEnabled(this);
            int mode = UsbScannerConfig.getHashingSpeedMode(this), tgtTotal = extTotal, tgtCached;
            if (smart) {
                Set<Integer> b = UsbMediaStoreBridge.getBackupEnabledBucketIds(this);
                boolean m = UsbMediaStoreBridge.isMainBackupEnabled(this);
                tgtTotal = db.getActiveExternalCountForBuckets(b, m);
                tgtCached = db.getActiveExternalCachedSha1CountForBuckets(b, m);
            } else tgtCached = db.getActiveExternalCachedSha1Count();
            StringBuilder sb = new StringBuilder(String.format(Locale.US, "%,d total indexed (USB/SAF: %,d", db.getActiveMediaCount(), saf));
            if (fs > 0) sb.append(String.format(Locale.US, ", Direct: %,d", fs));
            sb.append(String.format(Locale.US, ", Phone: %,d)", nat));
            if (p.lastPhase1ElapsedMs > 0L) {
                sb.append(String.format(Locale.US, "\nLast fast scan: %.1fs", p.lastPhase1ElapsedMs / 1000.0));
                if (p.phase1Restored > 0) sb.append(String.format(Locale.US, " (restored %,d cached)", p.phase1Restored));
            }
            if (extTotal > 0 && smart && tgtTotal == 0) {
                statusTitleView.setText("Scanner Ready (Smart Mode)"); setBadge("READY", colorSuccess);
                sb.append("\n0 USB backup folders ON (0 background reads \u2022 Back up now works on demand)");
                progressBar.setVisibility(View.GONE);
            } else if (tgtTotal > 0 && tgtCached < tgtTotal) {
                int pct = (int) ((tgtCached * 100L) / tgtTotal);
                statusTitleView.setText(smart ? "Hashing Backed-Up Folders" : "Caching SHA-1 Fingerprints");
                setBadge("HASHING " + pct + "%", colorAccent);
                sb.append(String.format(Locale.US, "\n%s (SHA-1): %,d / %,d (%d%%) \u2022 %s",
                        smart ? "Backup folders" : "Backup-ready", tgtCached, tgtTotal, pct, UsbScannerConfig.getHashingSpeedLabel(mode)));
                progressBar.setIndeterminate(false); progressBar.setMax(tgtTotal); progressBar.setProgress(tgtCached);
                progressBar.setVisibility(View.VISIBLE);
            } else if (tgtTotal > 0) {
                statusTitleView.setText("Scanner Ready"); setBadge("READY", colorSuccess);
                sb.append(String.format(Locale.US, "\n%s (SHA-1): %,d / %,d (100%% \u2022 instant replug)",
                        smart ? "Backup folders" : "Backup-ready", tgtCached, tgtTotal));
                progressBar.setVisibility(View.GONE);
            } else {
                statusTitleView.setText("Scanner Active"); setBadge("ACTIVE", colorSuccess);
                progressBar.setVisibility(View.GONE);
            }
            statusDetailView.setText(sb.toString());
        }
    }

    private void setBadge(String label, int fg) {
        statusBadgeView.setText(label); statusBadgeView.setTextColor(fg);
        statusBadgeView.setBackground(roundedDrawable((fg & 0x00FFFFFF) | 0x22000000, dp(12)));
    }

    private void refreshDrivesList() {
        drivesContainer.removeAllViews();
        List<Uri> uris = UsbScannerConfig.getAuthorizedSafTreeUris(this);
        if (uris.isEmpty()) {
            drivesContainer.addView(pad(tv(this, "No authorized folders yet. Tap Grant on a detected USB drive above or \"+ Add Any Folder\".",
                    13f, colorTextSecondary, false), 0, dp(4)));
            return;
        }
        UsbScannerDatabase db = UsbScannerDatabase.getInstance(this);
        for (int i = 0; i < uris.size(); i++) {
            Uri tree = uris.get(i);
            if (i > 0) addDivider(drivesContainer);
            LinearLayout r = pad(row(this), 0, dp(6)), info = col(this);
            info.addView(tv(this, UsbScannerConfig.formatFriendlySafLabel(tree), 14f, colorTextPrimary, true));
            boolean ok = isSafTreeReachable(tree);
            info.addView(tv(this, (ok ? "Mounted" : "Unplugged / Unavailable") + " \u2022 " + db.getActiveCountForSafTree(tree.toString()) + " items",
                    12f, ok ? colorSuccess : colorTextSecondary, false));
            r.addView(info, lp(0, WRAP, 1f));
            TextView rm = pad(tv(this, "Remove", 13f, colorDanger, true), dp(12), dp(8), dp(4), dp(8));
            rm.setOnClickListener(v -> {
                UsbScannerConfig.removeSafTreeUri(this, tree);
                new Thread(() -> {
                    int n = UsbScannerDatabase.getInstance(this).deleteRecordsForSafTree(tree.toString());
                    UsbMediaStoreBridge.scheduleBulkRemovalDrainNudges(this, Math.max(n, 1));
                    uiHandler.post(() -> { updateStatusCard(); refreshDetectedVolumes(); refreshDrivesList(); });
                }).start();
                toast(this, "Removed folder");
            });
            r.addView(rm); drivesContainer.addView(r);
        }
    }

    private boolean isSafTreeReachable(Uri treeUri) {
        UsbMediaStoreBridge.enterInternalQuery();
        try {
            Uri doc = DocumentsContract.buildDocumentUriUsingTree(treeUri, DocumentsContract.getTreeDocumentId(treeUri));
            try (Cursor c = getContentResolver().query(doc, new String[]{DocumentsContract.Document.COLUMN_DOCUMENT_ID}, null, null, null)) {
                return c != null && c.moveToFirst();
            }
        } catch (Throwable ignored) { return false; }
        finally { UsbMediaStoreBridge.exitInternalQuery(); }
    }

    private void updateCacheSummary() {
        UsbScannerDatabase db = UsbScannerDatabase.getInstance(this);
        int extTotal = db.getActiveExternalCount(), extCached = db.getActiveExternalCachedSha1Count();
        long hits = UsbMediaStoreBridge.getSha1CacheHits();
        String hitsSuffix = hits > 0L ? String.format(Locale.US, " \u2022 %,d replug hits", hits) : "";
        String sha1 = extTotal > 0
                ? String.format(Locale.US, "SHA-1 cache: %,d / %,d (%d%%)%s", extCached, extTotal, (int) ((extCached * 100L) / extTotal), hitsSuffix)
                : String.format(Locale.US, "SHA-1 cache: %,d stored%s", db.getCachedSha1Count(), hitsSuffix);
        cacheSummaryView.setText(String.format(Locale.US, "%s\nSAF temp cache: %.1f MB / %.0f MB (auto LRU, videos always stream)",
                sha1, UsbMediaStoreBridge.getSafCacheSizeBytes(this) / (1024.0 * 1024.0), UsbScannerConfig.getSafCacheLimitBytes(this) / (1024.0 * 1024.0)));
    }

    private void addHashingSpeedSelectorRow(LinearLayout parent) {
        LinearLayout box = pad(col(this), 0, dp(6)), pills = row(this);
        box.addView(tv(this, "USB hashing speed", 14f, colorTextPrimary, true));
        box.addView(pad(tv(this, "Controls one-time SHA-1 hashing speed & drive heat (Balanced = 1 stream, 35 MB/s + auto thermal backoff). Viewing, playback & uploads stay full speed.",
                12f, colorTextSecondary, false), 0, dp(2), 0, dp(8)));
        for (int i = 0; i < 3; i++) {
            final int mode = i;
            TextView pill = pad(tv(this, SPEED_LABELS[i], 12f, colorTextSecondary, true), dp(8), dp(8));
            pill.setGravity(Gravity.CENTER);
            pill.setOnClickListener(v -> {
                UsbScannerConfig.setHashingSpeedMode(this, mode); refreshSpeedModePills(); updateStatusCard();
                toast(this, "USB hashing: " + UsbScannerConfig.getHashingSpeedLabel(mode));
            });
            speedModePills[i] = pill;
            pills.addView(pill, margins(lp(0, WRAP, 1f), 0, 0, i < 2 ? dp(6) : 0, 0));
        }
        box.addView(pills); parent.addView(box); refreshSpeedModePills();
    }

    private void refreshSpeedModePills() {
        int cur = UsbScannerConfig.getHashingSpeedMode(this), selFg = darkMode ? Color.parseColor("#111318") : Color.WHITE;
        for (int i = 0; i < 3; i++) {
            boolean sel = i == cur;
            speedModePills[i].setTextColor(sel ? selFg : colorTextSecondary);
            speedModePills[i].setBackground(sel ? roundedDrawable(colorAccent, dp(10)) : outlinedDrawable(Color.TRANSPARENT, colorCardBorder, dp(1), dp(10)));
        }
    }

    private LinearLayout makeCard() {
        LinearLayout c = pad(col(this), dp(16), dp(14));
        c.setBackground(outlinedDrawable(colorCard, colorCardBorder, dp(1), dp(14)));
        return c;
    }

    private LinearLayout.LayoutParams cardParams() { return margins(lp(MATCH, WRAP), 0, 0, 0, dp(14)); }
    private TextView makeSectionHeader(String text) { return pad(tv(this, text, 11f, colorAccent, true), dp(4), dp(4), dp(4), dp(6)); }

    private void addToggleRow(LinearLayout parent, String title, String sub, boolean init, BoolCallback cb) {
        LinearLayout r = pad(row(this), 0, dp(6)), tc = col(this);
        tc.addView(tv(this, title, 14f, colorTextPrimary, true));
        tc.addView(pad(tv(this, sub, 12f, colorTextSecondary, false), 0, dp(2), dp(8), 0));
        r.addView(tc, lp(0, WRAP, 1f));
        Switch sw = new Switch(this); sw.setChecked(init); sw.setOnCheckedChangeListener((b, c) -> cb.onChanged(c));
        r.addView(sw); parent.addView(r);
    }

    private void addDivider(LinearLayout parent) {
        View d = new View(this); d.setBackgroundColor(colorCardBorder);
        parent.addView(d, margins(lp(MATCH, dp(1)), 0, dp(6), 0, dp(6)));
    }

    private TextView makePillBtn(String text, int bg, int fg, int stroke, Runnable onClick) {
        TextView b = pad(tv(this, text, 13f, fg, true), dp(12), dp(8));
        b.setGravity(Gravity.CENTER); singleLine(b); clickable(b, onClick);
        b.setBackground(stroke != 0 ? outlinedDrawable(bg, stroke, dp(1), dp(10)) : roundedDrawable(bg, dp(10)));
        return b;
    }

    private int dp(int v) { return Math.round(v * density); }
}
