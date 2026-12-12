package app.morphe.extension.gphotos.usbscanner;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.storage.StorageVolume;
import android.provider.DocumentsContract;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;

/**
 * Built-in Material-style External Storage & USB Media Scanner UI (Android 9 -> Android 17).
 * - Proper Android 15-17 edge-to-edge WindowInsets & light/dark system bar icon contrast.
 * - Auto-detects mounted removable USB/SD drives with one-tap StorageVolume.createOpenDocumentTreeIntent().
 * - Live Phase 1 / Phase 2 progress, drive management, and scanner toggles.
 */
public final class UsbScannerActivity extends Activity {

    private static final int REQ_OPEN_DOCUMENT_TREE = 4091;

    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private boolean darkMode;

    private int colorBg;
    private int colorCard;
    private int colorCardBorder;
    private int colorTextPrimary;
    private int colorTextSecondary;
    private int colorAccent;
    private int colorDanger;
    private int colorSuccess;

    private TextView statusBadgeView;
    private TextView statusTitleView;
    private TextView statusDetailView;
    private ProgressBar progressBar;
    private TextView detectedHeaderView;
    private LinearLayout detectedCardView;
    private LinearLayout detectedContainer;
    private LinearLayout drivesContainer;
    private TextView cacheSummaryView;
    private final TextView[] speedModePills = new TextView[3];

    private final Runnable refreshRunnable = new Runnable() {
        @Override
        public void run() {
            updateStatusCard();
            refreshDetectedVolumes();
            refreshDrivesList();
            updateCacheSummary();
            UsbScannerDatabase db = UsbScannerDatabase.getInstance(UsbScannerActivity.this);
            boolean hashingActive = false;
            if (UsbScannerConfig.isScannerActive(UsbScannerActivity.this)) {
                if (UsbScannerConfig.isHashOnlyBackedUpFoldersEnabled(UsbScannerActivity.this)) {
                    java.util.Set<Integer> buckets = UsbMediaStoreBridge.getBackupEnabledBucketIds(UsbScannerActivity.this);
                    boolean mainBackup = UsbMediaStoreBridge.isMainBackupEnabled(UsbScannerActivity.this);
                    int target = db.getActiveExternalCountForBuckets(buckets, mainBackup);
                    hashingActive = target > 0 && db.getActiveExternalCachedSha1CountForBuckets(buckets, mainBackup) < target;
                } else {
                    int target = db.getActiveExternalCount();
                    hashingActive = target > 0 && db.getActiveExternalCachedSha1Count() < target;
                }
            }
            if (UsbMediaScannerEngine.PROGRESS.running || UsbMediaScannerEngine.PROGRESS.enriching) {
                uiHandler.postDelayed(this, 700L);
            } else if (hashingActive) {
                uiHandler.postDelayed(this, 1000L);
            } else {
                uiHandler.postDelayed(this, 2500L);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        UsbMediaStoreBridge.init(this);

        int nightMask = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        darkMode = (nightMask == Configuration.UI_MODE_NIGHT_YES);
        initColors();

        View ui = buildUi();
        setContentView(ui);
        // Must run AFTER setContentView() on Android 15-17 so WindowInsetsController is attached!
        configureSystemBars();
        ui.post(this::configureSystemBars);

        updateStatusCard();
        refreshDetectedVolumes();
        refreshDrivesList();
        updateCacheSummary();
    }

    @Override
    protected void onResume() {
        super.onResume();
        UsbScannerConfig.invalidateCache();
        updateStatusCard();
        refreshDetectedVolumes();
        refreshDrivesList();
        updateCacheSummary();
        uiHandler.removeCallbacks(refreshRunnable);
        uiHandler.postDelayed(refreshRunnable, 500L);
    }

    @Override
    protected void onPause() {
        super.onPause();
        uiHandler.removeCallbacks(refreshRunnable);
    }

    private void initColors() {
        if (darkMode) {
            colorBg = Color.parseColor("#111318");
            colorCard = Color.parseColor("#1B1F27");
            colorCardBorder = Color.parseColor("#2A303C");
            colorTextPrimary = Color.parseColor("#F1F3F4");
            colorTextSecondary = Color.parseColor("#9AA0A6");
            colorAccent = Color.parseColor("#8AB4F8");
            colorDanger = Color.parseColor("#F28B82");
            colorSuccess = Color.parseColor("#81C995");
        } else {
            colorBg = Color.parseColor("#F8F9FA");
            colorCard = Color.parseColor("#FFFFFF");
            colorCardBorder = Color.parseColor("#DADCE0");
            colorTextPrimary = Color.parseColor("#202124");
            colorTextSecondary = Color.parseColor("#5F6368");
            colorAccent = Color.parseColor("#1A73E8");
            colorDanger = Color.parseColor("#D93025");
            colorSuccess = Color.parseColor("#188038");
        }
    }

    @SuppressWarnings("deprecation")
    private void configureSystemBars() {
        try {
            Window window = getWindow();
            if (Build.VERSION.SDK_INT < 35) {
                window.setStatusBarColor(colorBg);
                window.setNavigationBarColor(colorBg);
            }
            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsetsController ctrl = window.getInsetsController();
                if (ctrl != null) {
                    int lightFlags = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    ctrl.setSystemBarsAppearance(darkMode ? 0 : lightFlags, lightFlags);
                }
            } else if (!darkMode) {
                View decor = window.getDecorView();
                int vis = decor.getSystemUiVisibility() | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= 26) {
                    vis |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
                decor.setSystemUiVisibility(vis);
            }
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("deprecation")
    private View buildUi() {
        final LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(colorBg);

        // Android 15-17 enforced edge-to-edge WindowInsets listener (works cleanly on Android 9-17)
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int top = 0, bottom = 0, left = 0, right = 0;
            if (Build.VERSION.SDK_INT >= 30) {
                Insets bars = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                top = bars.top;
                bottom = bars.bottom;
                left = bars.left;
                right = bars.right;
            } else {
                top = insets.getSystemWindowInsetTop();
                bottom = insets.getSystemWindowInsetBottom();
                left = insets.getSystemWindowInsetLeft();
                right = insets.getSystemWindowInsetRight();
            }
            v.setPadding(left, top, right, bottom);
            return insets;
        });

        // Top Bar
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(12), dp(14), dp(16), dp(14));

        TextView backBtn = new TextView(this);
        backBtn.setText("\u2190");
        backBtn.setTextColor(colorTextPrimary);
        backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        backBtn.setPadding(dp(8), dp(4), dp(14), dp(4));
        backBtn.setOnClickListener(v -> finish());
        header.addView(backBtn);

        TextView title = new TextView(this);
        title.setText("USB & External Storage");
        title.setTextColor(colorTextPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title);
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(4), dp(16), dp(28));

        // 1. Live Status Card
        LinearLayout statusCard = makeCard();
        LinearLayout statusHeaderRow = new LinearLayout(this);
        statusHeaderRow.setOrientation(LinearLayout.HORIZONTAL);
        statusHeaderRow.setGravity(Gravity.CENTER_VERTICAL);

        statusTitleView = new TextView(this);
        statusTitleView.setTextColor(colorTextPrimary);
        statusTitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        statusTitleView.setTypeface(Typeface.DEFAULT_BOLD);
        statusHeaderRow.addView(statusTitleView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        statusBadgeView = new TextView(this);
        statusBadgeView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        statusBadgeView.setTypeface(Typeface.DEFAULT_BOLD);
        statusBadgeView.setPadding(dp(10), dp(4), dp(10), dp(4));
        statusHeaderRow.addView(statusBadgeView);
        statusCard.addView(statusHeaderRow);

        statusDetailView = new TextView(this);
        statusDetailView.setTextColor(colorTextSecondary);
        statusDetailView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        statusDetailView.setPadding(0, dp(6), 0, dp(8));
        statusCard.addView(statusDetailView);

        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setVisibility(View.GONE);
        statusCard.addView(progressBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(6)));

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setPadding(0, dp(10), 0, 0);

        Button addBtn = makeActionButton("+ Add Any Folder", colorAccent, darkMode ? Color.parseColor("#111318") : Color.WHITE);
        addBtn.setOnClickListener(v -> launchGenericSafPicker());
        LinearLayout.LayoutParams addLp = new LinearLayout.LayoutParams(0, dp(42), 1.3f);
        addLp.rightMargin = dp(8);
        btnRow.addView(addBtn, addLp);

        Button rescanBtn = makeOutlineButton("Rescan");
        rescanBtn.setOnClickListener(v -> {
            if (!UsbScannerConfig.isScannerActive(this)) {
                Toast.makeText(this, "Add a USB drive or enable Always Mirror first", Toast.LENGTH_SHORT).show();
                return;
            }
            UsbMediaStoreBridge.triggerAsyncScan(false);
            Toast.makeText(this, "Fast scan started...", Toast.LENGTH_SHORT).show();
            uiHandler.postDelayed(this::updateStatusCard, 250L);
        });
        btnRow.addView(rescanBtn, new LinearLayout.LayoutParams(0, dp(42), 0.7f));
        statusCard.addView(btnRow);

        content.addView(statusCard, cardParams());

        // 2. Auto-Detected Mounted USB / SD Drives (One-Tap Direct Grant!)
        detectedHeaderView = makeSectionHeader("DETECTED USB & SD DRIVES");
        content.addView(detectedHeaderView);
        detectedCardView = makeCard();
        detectedContainer = new LinearLayout(this);
        detectedContainer.setOrientation(LinearLayout.VERTICAL);
        detectedCardView.addView(detectedContainer);
        content.addView(detectedCardView, cardParams());

        // 3. Authorized USB Drives / SAF Folders Card
        content.addView(makeSectionHeader("AUTHORIZED FOLDERS"));
        LinearLayout drivesCard = makeCard();
        drivesContainer = new LinearLayout(this);
        drivesContainer.setOrientation(LinearLayout.VERTICAL);
        drivesCard.addView(drivesContainer);
        content.addView(drivesCard, cardParams());

        // 4. Scanner Settings Card
        content.addView(makeSectionHeader("SCANNER SETTINGS"));
        LinearLayout settingsCard = makeCard();

        addHashingSpeedSelectorRow(settingsCard);

        addDivider(settingsCard);

        addToggleRow(
                settingsCard,
                "Only hash backed-up folders",
                "Smart mode: skips hashing unbacked-up USB folders during background scans (0 reads, 0 heat). Tapping Back up now on any single item still works on demand.",
                UsbScannerConfig.isHashOnlyBackedUpFoldersEnabled(this),
                (btn, checked) -> {
                    UsbScannerConfig.setHashOnlyBackedUpFoldersEnabled(this, checked);
                    if (!checked && UsbScannerConfig.isScannerActive(this)) {
                        UsbMediaStoreBridge.triggerHashForBuckets(this, null);
                        Toast.makeText(this, "Hashing all USB folders...", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this,
                                checked ? "Smart mode: hashing backed-up folders only" : "Hashing all USB folders",
                                Toast.LENGTH_SHORT).show();
                    }
                    updateStatusCard();
                    updateCacheSummary();
                }
        );

        addDivider(settingsCard);

        addToggleRow(
                settingsCard,
                "Background EXIF & video metadata",
                "Phase 1 indexes in ~2s. Phase 2 gently extracts exact EXIF dates, dimensions & video duration in background.",
                UsbScannerConfig.isExifEnrichmentEnabled(this),
                (btn, checked) -> {
                    UsbScannerConfig.setExifEnrichmentEnabled(this, checked);
                    if (!checked) {
                        UsbMediaScannerEngine.cancelEnrichment();
                    } else if (UsbScannerConfig.isScannerActive(this)) {
                        UsbMediaStoreBridge.triggerAsyncScan(false);
                    }
                    updateStatusCard();
                }
        );

        addDivider(settingsCard);

        addToggleRow(
                settingsCard,
                "Tag USB folders with \"(USB)\"",
                "Shows pendrive folders as \"Photos (USB)\" so they stand out from internal folders.",
                UsbScannerConfig.isTagUsbFoldersEnabled(this),
                (btn, checked) -> {
                    UsbScannerConfig.setTagUsbFoldersEnabled(this, checked);
                    if (UsbScannerConfig.isScannerActive(this)) {
                        UsbMediaStoreBridge.triggerAsyncScan(false);
                        Toast.makeText(this, "Updating folder labels...", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        addDivider(settingsCard);

        addToggleRow(
                settingsCard,
                "Use USB volume_name (Experimental)",
                "Tags pendrive rows with their real volume UUID (e.g. fb76-dff0) instead of external_primary.",
                UsbScannerConfig.isUseUsbVolumeNameEnabled(this),
                (btn, checked) -> {
                    UsbScannerConfig.setUseUsbVolumeNameEnabled(this, checked);
                    if (UsbScannerConfig.isScannerActive(this)) {
                        UsbMediaStoreBridge.triggerAsyncScan(false);
                        Toast.makeText(this, "Updating volume_name...", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        addDivider(settingsCard);

        addToggleRow(
                settingsCard,
                "Always mirror OS MediaStore",
                "Off = zero-overhead passthrough until a USB folder is added. Turn on for devices with broken MediaStore.",
                UsbScannerConfig.isAlwaysMirrorEnabled(this),
                (btn, checked) -> {
                    UsbScannerConfig.setAlwaysMirrorEnabled(this, checked);
                    if (checked) {
                        UsbMediaStoreBridge.triggerAsyncScan(false);
                    }
                    updateStatusCard();
                }
        );

        addDivider(settingsCard);

        LinearLayout maintRow = new LinearLayout(this);
        maintRow.setOrientation(LinearLayout.VERTICAL);
        maintRow.setPadding(0, dp(8), 0, 0);

        cacheSummaryView = new TextView(this);
        cacheSummaryView.setTextColor(colorTextSecondary);
        cacheSummaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        cacheSummaryView.setPadding(0, 0, 0, dp(8));
        maintRow.addView(cacheSummaryView);

        LinearLayout maintBtns = new LinearLayout(this);
        maintBtns.setOrientation(LinearLayout.HORIZONTAL);

        Button fullExifBtn = makeOutlineButton("Full EXIF Rescan");
        fullExifBtn.setOnClickListener(v -> {
            if (!UsbScannerConfig.isScannerActive(this)) {
                Toast.makeText(this, "Scanner is in passthrough mode", Toast.LENGTH_SHORT).show();
                return;
            }
            UsbMediaStoreBridge.triggerAsyncScan(true);
            Toast.makeText(this, "Full metadata rescan started...", Toast.LENGTH_SHORT).show();
        });
        LinearLayout.LayoutParams feLp = new LinearLayout.LayoutParams(0, dp(38), 1f);
        feLp.rightMargin = dp(8);
        maintBtns.addView(fullExifBtn, feLp);

        Button clearCacheBtn = makeOutlineButton("Clear SAF Cache");
        clearCacheBtn.setOnClickListener(v -> {
            long freed = UsbMediaStoreBridge.clearSafCache(this);
            updateCacheSummary();
            Toast.makeText(this, String.format(Locale.US, "Cleared %.1f MB", freed / (1024.0 * 1024.0)),
                    Toast.LENGTH_SHORT).show();
        });
        maintBtns.addView(clearCacheBtn, new LinearLayout.LayoutParams(0, dp(38), 1f));

        maintRow.addView(maintBtns);
        settingsCard.addView(maintRow);
        content.addView(settingsCard, cardParams());

        TextView tip = new TextView(this);
        tip.setText("Files stream directly from your USB drive (not copied to phone). "
                + "After granting a drive, folders appear in Collections \u2192 On this device in ~2s. "
                + "Enable backup per folder in Backup \u2192 Back up device folders.");
        tip.setTextColor(colorTextSecondary);
        tip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tip.setPadding(dp(4), dp(4), dp(4), dp(8));
        content.addView(tip);

        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return root;
    }

    private void refreshDetectedVolumes() {
        detectedContainer.removeAllViews();
        List<StorageVolume> volumes = UsbScannerConfig.getMountedRemovableVolumes(this);
        if (volumes.isEmpty()) {
            detectedHeaderView.setVisibility(View.GONE);
            detectedCardView.setVisibility(View.GONE);
            return;
        }
        detectedHeaderView.setVisibility(View.VISIBLE);
        detectedCardView.setVisibility(View.VISIBLE);

        for (int i = 0; i < volumes.size(); i++) {
            final StorageVolume sv = volumes.get(i);
            if (i > 0) addDivider(detectedContainer);

            String desc = sv.getDescription(this);
            String uuid = sv.getUuid();
            String label = !TextUtils.isEmpty(desc) ? desc : "USB Drive";
            if (!TextUtils.isEmpty(uuid)) {
                label = label + " (" + uuid + ")";
            }
            boolean alreadyGranted = UsbScannerConfig.isVolumeAlreadyAuthorized(this, uuid);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(6), 0, dp(6));

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);

            TextView nameView = new TextView(this);
            nameView.setText(label);
            nameView.setTextColor(colorTextPrimary);
            nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            nameView.setTypeface(Typeface.DEFAULT_BOLD);
            info.addView(nameView);

            TextView subView = new TextView(this);
            subView.setText(alreadyGranted
                    ? "Authorized \u2022 Auto-syncs on plug/unplug"
                    : "Mounted \u2022 Tap Grant to open directly in picker");
            subView.setTextColor(alreadyGranted ? colorSuccess : colorTextSecondary);
            subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            info.addView(subView);

            row.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            if (alreadyGranted) {
                TextView ok = new TextView(this);
                ok.setText("ACTIVE");
                ok.setTextColor(colorSuccess);
                ok.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                ok.setTypeface(Typeface.DEFAULT_BOLD);
                ok.setPadding(dp(10), dp(4), dp(10), dp(4));
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(dp(10));
                bg.setColor((colorSuccess & 0x00FFFFFF) | 0x22000000);
                ok.setBackground(bg);
                row.addView(ok);
            } else {
                Button grantBtn = makeActionButton("Grant", colorAccent, darkMode ? Color.parseColor("#111318") : Color.WHITE);
                grantBtn.setOnClickListener(v -> launchVolumeSafPicker(sv));
                row.addView(grantBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36)));
            }
            detectedContainer.addView(row);
        }
    }

    private void launchVolumeSafPicker(StorageVolume sv) {
        try {
            Intent intent = null;
            if (Build.VERSION.SDK_INT >= 29 && sv != null) {
                intent = sv.createOpenDocumentTreeIntent();
            }
            if (intent == null) {
                intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            }
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                    | Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);
            startActivityForResult(intent, REQ_OPEN_DOCUMENT_TREE);
        } catch (Throwable t) {
            launchGenericSafPicker();
        }
    }

    private void launchGenericSafPicker() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                    | Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);
            startActivityForResult(intent, REQ_OPEN_DOCUMENT_TREE);
        } catch (Throwable t) {
            Toast.makeText(this, "Cannot open Android folder picker: " + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_OPEN_DOCUMENT_TREE && resultCode == RESULT_OK && data != null) {
            Uri treeUri = data.getData();
            if (treeUri != null) {
                boolean persistedOk = false;
                try {
                    getContentResolver().takePersistableUriPermission(
                            treeUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    persistedOk = true;
                } catch (Throwable t) {
                    Toast.makeText(this, "Failed persisting USB permission: " + t.getMessage(),
                            Toast.LENGTH_LONG).show();
                }
                if (persistedOk) {
                    UsbScannerConfig.addCustomSafTreeUri(this, treeUri);
                    UsbMediaStoreBridge.triggerAsyncScan(false);
                    Toast.makeText(this, "Added " + UsbScannerConfig.formatFriendlySafLabel(treeUri) + " — scanning...",
                            Toast.LENGTH_SHORT).show();
                }
                UsbScannerConfig.invalidateCache();
                updateStatusCard();
                refreshDetectedVolumes();
                refreshDrivesList();
            }
        }
    }

    private void updateStatusCard() {
        boolean active = UsbScannerConfig.isScannerActive(this);
        UsbMediaScannerEngine.ScanProgress p = UsbMediaScannerEngine.PROGRESS;

        if (!active) {
            statusTitleView.setText("Scanner Idle (Passthrough)");
            setBadge("PASSTHROUGH", colorTextSecondary);
            statusDetailView.setText("Zero overhead mode active. Plug in a USB drive and tap Grant, or tap \"+ Add Any Folder\".");
            progressBar.setVisibility(View.GONE);
            return;
        }

        if (p.running) {
            statusTitleView.setText("Phase 1: Fast Indexing");
            setBadge("SCANNING", colorAccent);
            String target = p.currentTarget.isEmpty() ? "" : (" (" + p.currentTarget + ")");
            statusDetailView.setText("Discovered " + p.phase1Discovered + " files" + target + "...");
            progressBar.setIndeterminate(true);
            progressBar.setVisibility(View.VISIBLE);
        } else if (p.enriching) {
            statusTitleView.setText("Phase 2: Background EXIF");
            setBadge("ENRICHING", colorAccent);
            String p1Sec = String.format(Locale.US, "%.1fs", p.lastPhase1ElapsedMs / 1000.0);
            statusDetailView.setText(p.totalActive + " items already visible in Photos (Phase 1: " + p1Sec
                    + "). Enriching metadata: " + p.enrichDone + " / " + p.enrichTotal);
            progressBar.setIndeterminate(false);
            progressBar.setMax(Math.max(1, p.enrichTotal));
            progressBar.setProgress(Math.min(p.enrichDone, Math.max(1, p.enrichTotal)));
            progressBar.setVisibility(View.VISIBLE);
        } else {
            UsbScannerDatabase db = UsbScannerDatabase.getInstance(this);
            int safCount = db.getActiveCountBySource(UsbScannerDatabase.SOURCE_SAF);
            int fsCount = db.getActiveCountBySource(UsbScannerDatabase.SOURCE_FILESYSTEM);
            int nativeCount = db.getActiveCountBySource(UsbScannerDatabase.SOURCE_NATIVE_MEDIASTORE);
            int total = db.getActiveMediaCount();
            int extTotal = db.getActiveExternalCount();
            boolean smartOnly = UsbScannerConfig.isHashOnlyBackedUpFoldersEnabled(this);
            int speedMode = UsbScannerConfig.getHashingSpeedMode(this);

            int targetTotal;
            int targetCached;
            if (smartOnly) {
                java.util.Set<Integer> buckets = UsbMediaStoreBridge.getBackupEnabledBucketIds(this);
                boolean mainBackup = UsbMediaStoreBridge.isMainBackupEnabled(this);
                targetTotal = db.getActiveExternalCountForBuckets(buckets, mainBackup);
                targetCached = db.getActiveExternalCachedSha1CountForBuckets(buckets, mainBackup);
            } else {
                targetTotal = extTotal;
                targetCached = db.getActiveExternalCachedSha1Count();
            }

            StringBuilder sb = new StringBuilder();
            sb.append(String.format(Locale.US, "%,d total indexed (USB/SAF: %,d", total, safCount));
            if (fsCount > 0) sb.append(String.format(Locale.US, ", Direct: %,d", fsCount));
            sb.append(String.format(Locale.US, ", Phone: %,d)", nativeCount));
            if (p.lastPhase1ElapsedMs > 0L) {
                sb.append(String.format(Locale.US, "\nLast fast scan: %.1fs", p.lastPhase1ElapsedMs / 1000.0));
                if (p.phase1Restored > 0) {
                    sb.append(String.format(Locale.US, " (restored %,d cached)", p.phase1Restored));
                }
            }

            if (extTotal > 0 && smartOnly && targetTotal == 0) {
                statusTitleView.setText("Scanner Ready (Smart Mode)");
                setBadge("READY", colorSuccess);
                sb.append("\n0 USB backup folders ON (0 background reads \u2022 Back up now works on demand)");
                progressBar.setVisibility(View.GONE);
            } else if (targetTotal > 0 && targetCached < targetTotal) {
                int pct = (int) ((targetCached * 100L) / targetTotal);
                statusTitleView.setText(smartOnly ? "Hashing Backed-Up Folders" : "Caching SHA-1 Fingerprints");
                setBadge("HASHING " + pct + "%", colorAccent);
                sb.append(String.format(Locale.US,
                        "\n%s (SHA-1): %,d / %,d (%d%%) \u2022 %s",
                        smartOnly ? "Backup folders" : "Backup-ready",
                        targetCached, targetTotal, pct, UsbScannerConfig.getHashingSpeedLabel(speedMode)));
                progressBar.setIndeterminate(false);
                progressBar.setMax(targetTotal);
                progressBar.setProgress(targetCached);
                progressBar.setVisibility(View.VISIBLE);
            } else if (targetTotal > 0) {
                statusTitleView.setText("Scanner Ready");
                setBadge("READY", colorSuccess);
                sb.append(String.format(Locale.US,
                        "\n%s (SHA-1): %,d / %,d (100%% \u2022 instant replug)",
                        smartOnly ? "Backup folders" : "Backup-ready",
                        targetCached, targetTotal));
                progressBar.setVisibility(View.GONE);
            } else {
                statusTitleView.setText("Scanner Active");
                setBadge("ACTIVE", colorSuccess);
                progressBar.setVisibility(View.GONE);
            }
            statusDetailView.setText(sb.toString());
        }
    }

    private void setBadge(String label, int fgColor) {
        statusBadgeView.setText(label);
        statusBadgeView.setTextColor(fgColor);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(12));
        bg.setColor((fgColor & 0x00FFFFFF) | 0x22000000);
        statusBadgeView.setBackground(bg);
    }

    private void refreshDrivesList() {
        drivesContainer.removeAllViews();
        List<Uri> safUris = UsbScannerConfig.getAuthorizedSafTreeUris(this);
        if (safUris.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No authorized folders yet. Tap Grant on a detected USB drive above or \"+ Add Any Folder\".");
            empty.setTextColor(colorTextSecondary);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            empty.setPadding(0, dp(4), 0, dp(4));
            drivesContainer.addView(empty);
            return;
        }

        UsbScannerDatabase db = UsbScannerDatabase.getInstance(this);
        for (int i = 0; i < safUris.size(); i++) {
            final Uri treeUri = safUris.get(i);
            if (i > 0) addDivider(drivesContainer);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(6), 0, dp(6));

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);

            TextView nameView = new TextView(this);
            nameView.setText(UsbScannerConfig.formatFriendlySafLabel(treeUri));
            nameView.setTextColor(colorTextPrimary);
            nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            nameView.setTypeface(Typeface.DEFAULT_BOLD);
            info.addView(nameView);

            int count = db.getActiveCountForSafTree(treeUri.toString());
            boolean reachable = isSafTreeReachable(treeUri);
            TextView subView = new TextView(this);
            subView.setText((reachable ? "Mounted" : "Unplugged / Unavailable") + " \u2022 " + count + " items");
            subView.setTextColor(reachable ? colorSuccess : colorTextSecondary);
            subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            info.addView(subView);

            row.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView removeBtn = new TextView(this);
            removeBtn.setText("Remove");
            removeBtn.setTextColor(colorDanger);
            removeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            removeBtn.setTypeface(Typeface.DEFAULT_BOLD);
            removeBtn.setPadding(dp(12), dp(8), dp(4), dp(8));
            removeBtn.setOnClickListener(v -> {
                UsbScannerConfig.removeSafTreeUri(this, treeUri);
                new Thread(() -> {
                    int removed = UsbScannerDatabase.getInstance(this).deleteRecordsForSafTree(treeUri.toString());
                    UsbMediaStoreBridge.scheduleBulkRemovalDrainNudges(this, Math.max(removed, 1));
                    uiHandler.post(() -> {
                        updateStatusCard();
                        refreshDetectedVolumes();
                        refreshDrivesList();
                    });
                }).start();
                Toast.makeText(this, "Removed folder", Toast.LENGTH_SHORT).show();
            });
            row.addView(removeBtn);
            drivesContainer.addView(row);
        }
    }

    private boolean isSafTreeReachable(Uri treeUri) {
        UsbMediaStoreBridge.enterInternalQuery();
        try {
            String docId = DocumentsContract.getTreeDocumentId(treeUri);
            Uri docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId);
            try (Cursor c = getContentResolver().query(
                    docUri,
                    new String[]{DocumentsContract.Document.COLUMN_DOCUMENT_ID},
                    null, null, null)) {
                return c != null && c.moveToFirst();
            }
        } catch (Throwable ignored) {
            return false;
        } finally {
            UsbMediaStoreBridge.exitInternalQuery();
        }
    }

    private void updateCacheSummary() {
        long usedBytes = UsbMediaStoreBridge.getSafCacheSizeBytes(this);
        long limitBytes = UsbScannerConfig.getSafCacheLimitBytes(this);
        UsbScannerDatabase db = UsbScannerDatabase.getInstance(this);
        int cachedSha1 = db.getCachedSha1Count();
        int extTotal = db.getActiveExternalCount();
        int extCached = db.getActiveExternalCachedSha1Count();
        long sha1Hits = UsbMediaStoreBridge.getSha1CacheHits();
        String hitsSuffix = sha1Hits > 0L ? String.format(Locale.US, " \u2022 %,d replug hits", sha1Hits) : "";
        String sha1Line = (extTotal > 0)
                ? String.format(Locale.US, "SHA-1 cache: %,d / %,d (%d%%)%s",
                        extCached, extTotal, (int) ((extCached * 100L) / extTotal), hitsSuffix)
                : String.format(Locale.US, "SHA-1 cache: %,d stored%s", cachedSha1, hitsSuffix);
        cacheSummaryView.setText(String.format(Locale.US,
                "%s\nSAF temp cache: %.1f MB / %.0f MB (auto LRU, videos always stream)",
                sha1Line,
                usedBytes / (1024.0 * 1024.0),
                limitBytes / (1024.0 * 1024.0)));
    }

    private void addHashingSpeedSelectorRow(LinearLayout parent) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(0, dp(6), 0, dp(6));

        TextView t = new TextView(this);
        t.setText("USB hashing speed");
        t.setTextColor(colorTextPrimary);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        container.addView(t);

        TextView s = new TextView(this);
        s.setText("Controls one-time SHA-1 hashing speed & drive heat (Balanced = 1 stream, 35 MB/s + auto thermal backoff). Viewing, playback & uploads stay full speed.");
        s.setTextColor(colorTextSecondary);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        s.setPadding(0, dp(2), 0, dp(8));
        container.addView(s);

        LinearLayout pillRow = new LinearLayout(this);
        pillRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] labels = new String[]{"Cool (20)", "Balanced (35)", "Fast (Max)"};
        for (int i = 0; i < 3; i++) {
            final int mode = i;
            TextView pill = new TextView(this);
            pill.setText(labels[i]);
            pill.setGravity(Gravity.CENTER);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            pill.setPadding(dp(8), dp(8), dp(8), dp(8));
            pill.setOnClickListener(v -> {
                UsbScannerConfig.setHashingSpeedMode(this, mode);
                refreshSpeedModePills();
                updateStatusCard();
                Toast.makeText(this, "USB hashing: " + UsbScannerConfig.getHashingSpeedLabel(mode),
                        Toast.LENGTH_SHORT).show();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i < 2) lp.rightMargin = dp(6);
            pillRow.addView(pill, lp);
            speedModePills[i] = pill;
        }
        container.addView(pillRow);
        parent.addView(container);
        refreshSpeedModePills();
    }

    private void refreshSpeedModePills() {
        int current = UsbScannerConfig.getHashingSpeedMode(this);
        int selectedFg = darkMode ? Color.parseColor("#111318") : Color.WHITE;
        for (int i = 0; i < speedModePills.length; i++) {
            TextView pill = speedModePills[i];
            if (pill == null) continue;
            boolean selected = (i == current);
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(10));
            if (selected) {
                bg.setColor(colorAccent);
                pill.setTextColor(selectedFg);
            } else {
                bg.setColor(Color.TRANSPARENT);
                bg.setStroke(dp(1), colorCardBorder);
                pill.setTextColor(colorTextSecondary);
            }
            pill.setBackground(bg);
        }
    }

    // ==================== UI Helpers ====================

    private LinearLayout makeCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(colorCard);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), colorCardBorder);
        card.setBackground(bg);
        return card;
    }

    private LinearLayout.LayoutParams cardParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(14);
        return lp;
    }

    private TextView makeSectionHeader(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(colorAccent);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(4), dp(4), dp(4), dp(6));
        return tv;
    }

    private void addToggleRow(
            LinearLayout parent, String title, String subtitle,
            boolean initial, android.widget.CompoundButton.OnCheckedChangeListener listener
    ) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(6), 0, dp(6));

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(colorTextPrimary);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(t);

        TextView s = new TextView(this);
        s.setText(subtitle);
        s.setTextColor(colorTextSecondary);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        s.setPadding(0, dp(2), dp(8), 0);
        textCol.addView(s);

        row.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Switch sw = new Switch(this);
        sw.setChecked(initial);
        sw.setOnCheckedChangeListener(listener);
        row.addView(sw);

        parent.addView(row);
    }

    private void addDivider(LinearLayout parent) {
        View div = new View(this);
        div.setBackgroundColor(colorCardBorder);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        lp.topMargin = dp(6);
        lp.bottomMargin = dp(6);
        parent.addView(div, lp);
    }

    private Button makeActionButton(String text, int bgColor, int fgColor) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextColor(fgColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(10));
        btn.setBackground(bg);
        btn.setPadding(dp(14), 0, dp(14), 0);
        return btn;
    }

    private Button makeOutlineButton(String text) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextColor(colorAccent);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.TRANSPARENT);
        bg.setCornerRadius(dp(10));
        bg.setStroke(dp(1), colorAccent);
        btn.setBackground(bg);
        btn.setPadding(dp(10), 0, dp(10), 0);
        return btn;
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }
}
