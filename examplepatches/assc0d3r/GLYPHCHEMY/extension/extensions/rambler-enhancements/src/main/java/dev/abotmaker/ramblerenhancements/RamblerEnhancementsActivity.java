package dev.abotmaker.ramblerenhancements;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Unified standalone Material You / DayNight settings activity launched from Gboard Settings
 * (Voice typing -> Rambler voice typing or Voice typing -> Rambler Enhancements).
 *
 * <p>When opened without {@link #EXTRA_SECTION}, renders a Material 3 Expressive Dashboard Hub
 * with live settings search, a collapsible in-settings dictation sandbox, stats card, and
 * 7 categorized subpages. When opened with {@link #EXTRA_SECTION}, renders that focused subpage
 * with in-place state updates and deep-jump highlight support.</p>
 */
public final class RamblerEnhancementsActivity extends Activity {
    private static final String TAG = "RamblerEnhancements";
    private static final int REQ_IMPORT_WORDS = 4101;
    private static final int REQ_EXPORT_WORDS = 4102;
    private static final int REQ_CONTACTS_PERMISSION = 4103;
    private static final int REQ_EXPORT_BACKUP = 4104;
    private static final int REQ_IMPORT_BACKUP = 4105;
    private static final int REQ_HOME_NETWORK_PERMISSION = 4106;
    private static final String HOME_NETWORK_PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK";
    private static final int ANDROID_17 = 37;
    private static final int PREVIEW_WORD_LIMIT = 8;
    private static final long HIGHLIGHT_DURATION_MS = 1450L;
    private static final long UNDO_BANNER_TIMEOUT_MS = 6000L;
    private static final String EXPORT_FILE_NAME = "rambler-voice-dictionary.txt";
    private Runnable afterHomeNetworkPermission;

    private static final String[] LISTENING_VALUES = {
            RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
            RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE,
            RamblerWaveformSettings.LISTENING_STOCK,
            RamblerWaveformSettings.LISTENING_STOCK_GRADIENT
    };
    private static final String[] LISTENING_LABELS = {
            "Hex Dot Scope",
            "Hex Android Wave",
            "Gboard Default",
            "Gboard Default (Gradient)"
    };
    private static final String[] LISTENING_DESCS = {
            "Braided dual-trace dot oscilloscope with phosphor trails (Hex macOS/iOS).",
            "7-row scrolling dot sine wave driven by live speech level (Hex Android).",
            "Disable Hex animations and use Gboard's stock Rambler light bar.",
            "Gboard's stock bar in its four-colour GLIF gradient look, which Gboard itself "
                    + "switches to while it listens."
    };

    private static final String[] PROCESSING_VALUES = {
            RamblerWaveformSettings.PROCESSING_FLOW,
            RamblerWaveformSettings.PROCESSING_PULSE,
            RamblerWaveformSettings.PROCESSING_SWEEP
    };
    private static final String[] PROCESSING_LABELS = {
            "Flow",
            "Pulse",
            "Sweep"
    };
    private static final String[] PROCESSING_DESCS = {
            "Braid keeps turning while light flows left to right.",
            "Light rings pulse outward from the center.",
            "Braid flattens into a line and a light beam sweeps back and forth."
    };

    private static final String[] COLOR_VALUES = {
            RamblerWaveformSettings.COLOR_HEX_DEFAULT,
            RamblerWaveformSettings.COLOR_THEME_AUTO,
            RamblerWaveformSettings.PRESET_PEARL,
            RamblerWaveformSettings.PRESET_AGENT_BLUE,
            RamblerWaveformSettings.PRESET_CORAL,
            RamblerWaveformSettings.PRESET_EMERALD,
            RamblerWaveformSettings.PRESET_VIOLET,
            RamblerWaveformSettings.PRESET_AMBER,
            RamblerWaveformSettings.PRESET_CYAN,
            RamblerWaveformSettings.PRESET_WHITE,
            RamblerWaveformSettings.COLOR_SELECTION_CUSTOM
    };
    private static final String[] LISTENING_COLOR_LABELS = {
            "Hex Pearl", "Theme accent", "Pearl", "Agent Blue", "Coral",
            "Emerald", "Violet", "Amber", "Cyan", "White", "Custom"
    };
    private static final String[] PROCESSING_COLOR_LABELS = {
            "Hex Blue", "Theme accent", "Pearl", "Agent Blue", "Coral",
            "Emerald", "Violet", "Amber", "Cyan", "White", "Custom"
    };

    private static final String[] SOUND_STYLE_VALUES = {
            RamblerEnhancementsSettings.SOUND_STYLE_SOFT,
            RamblerEnhancementsSettings.SOUND_STYLE_CLICK,
            RamblerEnhancementsSettings.SOUND_STYLE_WOOD,
            RamblerEnhancementsSettings.SOUND_STYLE_THOCK,
            RamblerEnhancementsSettings.SOUND_STYLE_CLASSIC
    };

    private static final String[] SOUND_VOLUME_VALUES = {
            RamblerEnhancementsSettings.SOUND_VOLUME_SUBTLE,
            RamblerEnhancementsSettings.SOUND_VOLUME_MEDIUM,
            RamblerEnhancementsSettings.SOUND_VOLUME_LOUD
    };
    private static final String[] SOUND_VOLUME_CHIP_LABELS = {
            "Subtle",
            "Balanced",
            "Crisp"
    };

    private static final String[] SPACEBAR_MODE_VALUES = {
            RamblerEnhancementsSettings.SPACEBAR_MODE_HYBRID,
            RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD,
            RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE
    };
    private static final String[] SPACEBAR_MODE_CHIP_LABELS = {
            "Smart hybrid",
            "Hold",
            "Toggle"
    };

    static final String GITHUB_ISSUES_URL =
            "https://github.com/abotmaker/gboard-rambler-enhancements/issues";
    static final String X_PROFILE_URL = "https://x.com/akhileshutup";
    static final String HUB_SUBTITLE = "abotmaker patches";
    public static final String EXTRA_SECTION = "section";
    public static final String EXTRA_HIGHLIGHT_KEY = "highlight_key";
    public static final String EXTRA_FALLBACK_HIGHLIGHT_KEY = "fallback_highlight_key";
    public static final String SECTION_WAVEFORM = "waveform";
    public static final String SECTION_LIVE_PREVIEW = "live_preview";
    public static final String SECTION_CUSTOM_INSTRUCTIONS = "custom_instructions";
    public static final String SECTION_BEHAVIOR = "behavior";
    public static final String SECTION_PRODUCTIVITY = "productivity";
    public static final String SECTION_POST_AI = "post_ai";
    public static final String SECTION_DICTIONARY = "dictionary";
    public static final String SECTION_CONTACTS = "contacts";
    public static final String SECTION_HISTORY = "history";
    public static final String SECTION_HISTORY_LIST = "history_list";
    public static final String SECTION_WRITING_TOOLS = "writing_tools";
    public static final String SECTION_BACKUP = "backup";
    public static final String SECTION_UPDATES = "updates";

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Map<String, View> rowViewsByKey = new HashMap<String, View>();

    private ScrollView scrollView;
    private LinearLayout contentContainer;
    private HexDotScopeSimulation.Stage previewStage = HexDotScopeSimulation.Stage.RECORDING;
    private String pendingExportPayload;
    private String activeSection;
    private String pendingHighlightKey;
    private String pendingFallbackHighlightKey;
    private boolean firstResume = true;

    private String hubSearchQuery = "";
    private boolean sandboxExpanded = false;
    private boolean sandboxSearchMode = false;
    private String sandboxDraftText = "";
    private Runnable expandAndFocusSandboxAction;

    private String historySearchQuery = "";
    private Runnable activeHistoryListRefresher;
    private RamblerTextPipeline.HistoryEntry lastDeletedHistoryEntry;
    private int lastDeletedHistoryIndex = -1;
    private Runnable pendingUndoDismissTask;

    private volatile List<RamblerCustomInstructionRules.AppEntry> installedAppsCache;
    private volatile Map<String, String> packageLabelCache;
    private volatile boolean loadingInstalledApps;
    private volatile RamblerAutoUpdater.ReleaseInfo availableUpdateInfo;
    private volatile boolean checkingForUpdates;
    private boolean autoUpdateCheckedThisSession;
    private boolean isActivityResumed;
    private boolean installReceiverRegistered;
    private AlertDialog activeUpdateProgressDialog;
    private java.io.File lastVerifiedApkFile;
    private String lastVerifiedApkName;
    private Intent pendingInstallConfirmIntent;

    private final BroadcastReceiver installResultReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && RamblerAutoUpdater.ACTION_INSTALL_RESULT.equals(intent.getAction())) {
                mainHandler.post(() -> handleUpdateInstallIntent(intent));
            }
        }
    };

    private static final class RowHandle {
        final LinearLayout card;
        final TextView titleView;
        final TextView summaryView;
        final TextView badgeView;

        RowHandle(LinearLayout card, TextView titleView, TextView summaryView, TextView badgeView) {
            this.card = card;
            this.titleView = titleView;
            this.summaryView = summaryView;
            this.badgeView = badgeView;
        }

        void setEnabledState(boolean enabled, RamblerWaveformDialogs.Palette pal) {
            card.setEnabled(enabled);
            card.setClickable(enabled);
            card.setFocusable(enabled);
            card.setAlpha(enabled ? 1.0f : 0.55f);
            if (badgeView != null) {
                badgeView.setTextColor(enabled ? pal.accent : pal.secondary);
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        RamblerFlagRuntime.seedAndRefreshIfNeeded(this);
        RamblerWaveformRuntime.seedApplicationContext(this);
        Intent launchIntent = getIntent();
        activeSection = normalizeSection(
                launchIntent == null ? null : launchIntent.getStringExtra(EXTRA_SECTION));
        if (launchIntent != null) {
            pendingHighlightKey = launchIntent.getStringExtra(EXTRA_HIGHLIGHT_KEY);
            pendingFallbackHighlightKey = launchIntent.getStringExtra(EXTRA_FALLBACK_HIGHLIGHT_KEY);
        }
        String pageTitle = titleForSection(activeSection);
        setTitle(pageTitle);

        RamblerUiKit.TopBarScaffold scaffold = RamblerUiKit.createEdgeToEdgeScaffold(
                this, pageTitle, activeSection == null ? HUB_SUBTITLE : null, this::finish);
        scrollView = scaffold.scrollView;
        contentContainer = scaffold.contentContainer;
        setContentView(scaffold.root);

        registerInstallResultReceiver();
        handleUpdateInstallIntent(launchIntent);
        refreshUi();
        maybeRunAutoUpdateCheck();
    }

    private void registerInstallResultReceiver() {
        if (installReceiverRegistered) {
            return;
        }
        try {
            IntentFilter filter = new IntentFilter(RamblerAutoUpdater.ACTION_INSTALL_RESULT);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(installResultReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(installResultReceiver, filter);
            }
            installReceiverRegistered = true;
        } catch (Throwable err) {
            Log.w(TAG, "Failed to register install result receiver", err);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent != null && RamblerAutoUpdater.ACTION_INSTALL_RESULT.equals(intent.getAction())) {
            handleUpdateInstallIntent(intent);
            return;
        }
        String newSection = normalizeSection(
                intent == null ? null : intent.getStringExtra(EXTRA_SECTION));
        if ((newSection == null && activeSection != null)
                || (newSection != null && !newSection.equals(activeSection))) {
            activeSection = newSection;
            setTitle(titleForSection(activeSection));
            refreshUi();
            if (SECTION_UPDATES.equals(activeSection)) {
                autoUpdateCheckedThisSession = false;
                maybeRunAutoUpdateCheck();
            }
        }
    }

    private void handleUpdateInstallIntent(Intent intent) {
        if (intent == null || !RamblerAutoUpdater.ACTION_INSTALL_RESULT.equals(intent.getAction())) {
            return;
        }
        dismissUpdateProgressDialog();
        int status = intent.getIntExtra(
                android.content.pm.PackageInstaller.EXTRA_STATUS,
                android.content.pm.PackageInstaller.STATUS_FAILURE);
        if (status == android.content.pm.PackageInstaller.STATUS_PENDING_USER_ACTION) {
            Intent confirm = extractConfirmIntent(intent);
            if (confirm != null) {
                if (isActivityResumed && !isFinishing() && !isDestroyed()) {
                    launchConfirmIntentNow(confirm);
                } else {
                    pendingInstallConfirmIntent = confirm;
                    refreshUi();
                }
            } else {
                showInstallFallbackDialog("Android did not provide an install confirmation prompt.");
            }
        } else if (status == android.content.pm.PackageInstaller.STATUS_SUCCESS) {
            pendingInstallConfirmIntent = null;
            showToast("Rambler updated successfully!");
        } else if (status == android.content.pm.PackageInstaller.STATUS_FAILURE_ABORTED) {
            showToast("Update installation cancelled.");
        } else {
            String msg = intent.getStringExtra(android.content.pm.PackageInstaller.EXTRA_STATUS_MESSAGE);
            String detail = "Android PackageInstaller returned error " + status
                    + (msg == null || msg.isEmpty() ? "." : ": " + msg);
            showInstallFallbackDialog(detail);
        }
    }

    @SuppressWarnings("deprecation")
    private static Intent extractConfirmIntent(Intent intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent.class);
        }
        return intent.getParcelableExtra(Intent.EXTRA_INTENT);
    }

    private void launchConfirmIntentNow(Intent confirm) {
        pendingInstallConfirmIntent = null;
        try {
            // Launch directly from the live foreground Activity (exempt from Android 14-16 BAL)
            startActivity(confirm);
        } catch (Throwable firstErr) {
            try {
                confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(confirm);
            } catch (Throwable secondErr) {
                pendingInstallConfirmIntent = confirm;
                showInstallFallbackDialog("Could not open Android installer: " + secondErr.getMessage());
            }
        }
    }

    private void dismissUpdateProgressDialog() {
        AlertDialog dlg = activeUpdateProgressDialog;
        activeUpdateProgressDialog = null;
        if (dlg != null) {
            try {
                dlg.dismiss();
            } catch (Throwable ignored) {
            }
        }
    }

    private void showInstallFallbackDialog(String reason) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle("Installer needs manual step")
                .setMessage(reason + "\n\nYou can save the SHA-256-verified APK directly to your Downloads folder and tap it to install.")
                .setNegativeButton("Close", null);
        if (pendingInstallConfirmIntent != null) {
            final Intent retryIntent = pendingInstallConfirmIntent;
            b.setNeutralButton("Retry Installer", (d, w) -> launchConfirmIntentNow(retryIntent));
        }
        if (lastVerifiedApkFile != null && lastVerifiedApkFile.isFile()) {
            final java.io.File apk = lastVerifiedApkFile;
            final String name = lastVerifiedApkName;
            b.setPositiveButton("Save to Downloads", (d, w) -> runAsync(() -> {
                try {
                    String saved = RamblerAutoUpdater.saveApkToDownloads(this, apk, name);
                    toastOnMain("Saved verified APK to " + saved + ". Tap it in Files to install.");
                } catch (Throwable err) {
                    toastOnMain("Could not save APK: " + err.getMessage());
                }
            }));
        }
        b.show();
    }

    private void maybeRunAutoUpdateCheck() {
        if (autoUpdateCheckedThisSession
                || (activeSection != null && !SECTION_UPDATES.equals(activeSection))) {
            return;
        }
        autoUpdateCheckedThisSession = true;
        RamblerAutoUpdater.checkForUpdateAsync(this, false, (latest, newer, err) -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            if (latest != null && newer) {
                availableUpdateInfo = latest;
                refreshUi();
            }
        });
    }

    private void triggerManualUpdateCheck() {
        if (checkingForUpdates) {
            showToast("Already checking GitHub for updates...");
            return;
        }
        checkingForUpdates = true;
        refreshUi();
        RamblerAutoUpdater.checkForUpdateAsync(this, true, (latest, newer, err) -> {
            checkingForUpdates = false;
            if (isFinishing() || isDestroyed()) {
                return;
            }
            if (err != null) {
                refreshUi();
                showToast("Update check failed: " + err);
                return;
            }
            if (latest != null && newer) {
                availableUpdateInfo = latest;
                refreshUi();
                showUpdateAvailableDialog(latest);
            } else {
                availableUpdateInfo = null;
                refreshUi();
                showToast("You're on the latest version (v" + RamblerAutoUpdater.CURRENT_VERSION + ").");
            }
        });
    }

    private void showUpdateAvailableDialog(RamblerAutoUpdater.ReleaseInfo info) {
        if (isFinishing() || isDestroyed() || info == null) {
            return;
        }
        String sizeLabel = info.apkSizeBytes > 0L
                ? String.format(Locale.US, "%.1f MB", info.apkSizeBytes / (1024.0 * 1024.0))
                : "APK";
        String msg = "Installed: v" + RamblerAutoUpdater.CURRENT_VERSION
                + "\nLatest: " + info.tagName + " (" + sizeLabel + ", SHA-256 verified)\n\n"
                + "Tip: After tapping Update (or 'Install without scanning'), Android typically takes 20–30 seconds to verify and install this ~89 MB keyboard package in the background. Please wait — it will finish automatically.\n\n"
                + info.notesPreview;
        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle("Update available: " + info.tagName)
                .setMessage(msg)
                .setNegativeButton("Later", null);
        if (info.hasDirectApk()) {
            b.setPositiveButton("Download & Update", (d, w) -> startInAppUpdateDownload(info));
        } else if (!info.htmlUrl.isEmpty()) {
            b.setPositiveButton("Open GitHub", (d, w) -> {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(info.htmlUrl)));
                } catch (Throwable ignored) {
                }
            });
        }
        b.show();
    }

    private void startInAppUpdateDownload(RamblerAutoUpdater.ReleaseInfo info) {
        if (!RamblerAutoUpdater.canRequestPackageInstalls(this)) {
            new AlertDialog.Builder(this)
                    .setTitle("Allow in-app updates")
                    .setMessage("Android requires allowing 'Install unknown apps' once for Rambler so updates can install in 1 tap without leaving the app.")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Open permission", (d, w) -> {
                        try {
                            RamblerAutoUpdater.openUnknownAppSourcesSettings(this);
                        } catch (Throwable err) {
                            showToast("Could not open permission screen.");
                        }
                    })
                    .show();
            return;
        }
        TextView statusView = new TextView(this);
        statusView.setPadding(dp(24), dp(16), dp(24), dp(8));
        statusView.setText("Downloading " + info.tagName + " and verifying SHA-256...");
        AlertDialog progressDialog = new AlertDialog.Builder(this)
                .setTitle("Updating Rambler")
                .setView(statusView)
                .setCancelable(false)
                .create();
        dismissUpdateProgressDialog();
        activeUpdateProgressDialog = progressDialog;
        progressDialog.show();

        RamblerAutoUpdater.downloadAndVerifyAsync(this, info, new RamblerAutoUpdater.DownloadCallback() {
            @Override
            public void onProgress(int percent, long downloadedBytes, long totalBytes) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                double dlMb = downloadedBytes / (1024.0 * 1024.0);
                double totMb = totalBytes / (1024.0 * 1024.0);
                statusView.setText(String.format(
                        Locale.US, "Downloading %s... %d%% (%.1f / %.1f MB)",
                        info.tagName, percent, dlMb, totMb));
            }

            @Override
            public void onReadyToInstall(java.io.File verifiedApk, String sha256Hex) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                lastVerifiedApkFile = verifiedApk;
                lastVerifiedApkName = info.apkName;
                statusView.setText("SHA-256 verified!\nPreparing Android installer... 0%");
                RamblerAutoUpdater.launchPackageInstallerAsync(
                        RamblerEnhancementsActivity.this,
                        verifiedApk,
                        new RamblerAutoUpdater.InstallStageCallback() {
                            @Override
                            public void onStageProgress(int percent) {
                                if (!isFinishing() && !isDestroyed()) {
                                    statusView.setText("SHA-256 verified!\nPreparing Android installer... " + percent + "%");
                                }
                            }

                            @Override
                            public void onCommitted(int sessionId) {
                                if (!isFinishing() && !isDestroyed()) {
                                    statusView.setText("Opening Android Update confirmation...\n\nAfter tapping Update, please allow ~20–30 seconds for Android to finish updating the keyboard.");
                                    // Safety watchdog: never leave user stuck on a spinner if an OEM delays/drops callback
                                    mainHandler.postDelayed(() -> {
                                        if (activeUpdateProgressDialog == progressDialog
                                                && !isFinishing() && !isDestroyed()) {
                                            dismissUpdateProgressDialog();
                                            showInstallFallbackDialog(
                                                    "Android did not open the update confirmation sheet within 10 seconds.");
                                        }
                                    }, 10_000L);
                                }
                            }

                            @Override
                            public void onStageError(String message) {
                                dismissUpdateProgressDialog();
                                showInstallFallbackDialog("Could not prepare Android installer: " + message);
                            }
                        });
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                dismissUpdateProgressDialog();
                showToast("Update failed: " + message);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        isActivityResumed = true;
        if (firstResume) {
            firstResume = false;
            refreshUi();
        } else if (activeSection == null
                || SECTION_HISTORY.equals(activeSection)
                || SECTION_HISTORY_LIST.equals(activeSection)
                || SECTION_CUSTOM_INSTRUCTIONS.equals(activeSection)
                || SECTION_DICTIONARY.equals(activeSection)) {
            refreshUiPreservingScroll();
        }
        if (pendingInstallConfirmIntent != null) {
            Intent confirm = pendingInstallConfirmIntent;
            mainHandler.post(() -> {
                if (isActivityResumed && !isFinishing() && !isDestroyed()) {
                    launchConfirmIntentNow(confirm);
                }
            });
        }
    }

    @Override
    protected void onPause() {
        isActivityResumed = false;
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        dismissUpdateProgressDialog();
        if (installReceiverRegistered) {
            installReceiverRegistered = false;
            try {
                unregisterReceiver(installResultReceiver);
            } catch (Throwable ignored) {
            }
        }
        RamblerDictationSounds.cancelAudition();
        mainHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item != null && item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            pendingExportPayload = null;
            return;
        }
        Uri uri = data.getData();
        if (requestCode == REQ_IMPORT_WORDS) {
            runAsync(() -> {
                String content = readTextFromUri(uri);
                LinkedHashSet<String> words = RamblerMuseStatsBridge.parseWordList(content);
                if (words.isEmpty()) {
                    toastOnMain("No valid words found to import.");
                    return;
                }
                boolean ok = RamblerMuseStatsBridge.addWords(this, words);
                mainHandler.post(() -> {
                    showToast(ok
                            ? "Added " + words.size() + " words to Rambler voice dictionary."
                            : "Rambler dictionary isn't ready yet. Dictate once and try again.");
                    refreshUiPreservingScroll();
                });
            });
        } else if (requestCode == REQ_EXPORT_WORDS) {
            final String payload = pendingExportPayload;
            pendingExportPayload = null;
            if (payload == null) {
                return;
            }
            runAsync(() -> {
                boolean ok = writeTextToUri(uri, payload);
                toastOnMain(ok
                        ? "Exported Rambler voice dictionary."
                        : "Failed to write export file.");
            });
        } else if (requestCode == REQ_EXPORT_BACKUP) {
            final String payload = pendingExportPayload;
            pendingExportPayload = null;
            if (payload == null) {
                return;
            }
            runAsync(() -> {
                boolean ok = writeTextToUri(uri, payload);
                toastOnMain(ok
                        ? "Exported Rambler Enhancements backup (.json)."
                        : "Failed to write backup file.");
            });
        } else if (requestCode == REQ_IMPORT_BACKUP) {
            runAsync(() -> {
                String content = readTextFromUri(uri);
                RamblerBackupManager.ImportResult result =
                        RamblerBackupManager.importJson(this, content);
                mainHandler.post(() -> {
                    showToast(result.message);
                    refreshUiPreservingScroll();
                });
            });
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_CONTACTS_PERMISSION) {
            boolean granted = grantResults != null
                    && grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED;
            if (granted) {
                syncContactsNow();
            } else {
                showToast("Contacts permission not granted.");
                refreshUiPreservingScroll();
            }
        } else if (requestCode == REQ_HOME_NETWORK_PERMISSION && afterHomeNetworkPermission != null) {
            Runnable next = afterHomeNetworkPermission;
            afterHomeNetworkPermission = null;
            next.run();
        }
    }

    /** Runs {@code next} once Android has asked for access to an AI server on the home network. */
    void askHomeNetworkPermission(String serverUrl, Runnable next) {
        if (Build.VERSION.SDK_INT < ANDROID_17
                || !RamblerWritingToolsByokClient.isHomeNetworkEndpoint(serverUrl)
                || checkSelfPermission(HOME_NETWORK_PERMISSION) == PackageManager.PERMISSION_GRANTED) {
            next.run();
            return;
        }
        afterHomeNetworkPermission = next;
        requestPermissions(new String[]{HOME_NETWORK_PERMISSION}, REQ_HOME_NETWORK_PERMISSION);
    }

    static String normalizeSection(String section) {
        if (section == null || section.isEmpty()) {
            return null;
        }
        if (SECTION_CONTACTS.equals(section)) {
            return SECTION_DICTIONARY;
        }
        if (SECTION_WAVEFORM.equals(section)
                || SECTION_LIVE_PREVIEW.equals(section)
                || SECTION_CUSTOM_INSTRUCTIONS.equals(section)
                || SECTION_BEHAVIOR.equals(section)
                || SECTION_PRODUCTIVITY.equals(section)
                || SECTION_POST_AI.equals(section)
                || SECTION_DICTIONARY.equals(section)
                || SECTION_HISTORY.equals(section)
                || SECTION_HISTORY_LIST.equals(section)
                || SECTION_WRITING_TOOLS.equals(section)
                || SECTION_BACKUP.equals(section)
                || SECTION_UPDATES.equals(section)) {
            return section;
        }
        return null;
    }

    static String titleForSection(String section) {
        String normalized = normalizeSection(section);
        if (SECTION_WAVEFORM.equals(normalized)) {
            return "Waveform animation (Hex)";
        }
        if (SECTION_LIVE_PREVIEW.equals(normalized)) {
            return "Live transcription preview";
        }
        if (SECTION_CUSTOM_INSTRUCTIONS.equals(normalized)) {
            return "Instructions & app rules";
        }
        if (SECTION_BEHAVIOR.equals(normalized)) {
            return "Dictation & reliability";
        }
        if (SECTION_PRODUCTIVITY.equals(normalized)) {
            return "Voice actions, snippets & replace";
        }
        if (SECTION_POST_AI.equals(normalized)) {
            return "Post-dictation AI";
        }
        if (SECTION_DICTIONARY.equals(normalized)) {
            return "Voice dictionary & contacts";
        }
        if (SECTION_HISTORY.equals(normalized)) {
            return "Dictation stats & history";
        }
        if (SECTION_HISTORY_LIST.equals(normalized)) {
            return "Dictation history";
        }
        if (SECTION_WRITING_TOOLS.equals(normalized)) {
            return "AI Write & saved prompts";
        }
        if (SECTION_BACKUP.equals(normalized)) {
            return "Backup & restore";
        }
        if (SECTION_UPDATES.equals(normalized)) {
            return "App updates";
        }
        return "Rambler Enhancements";
    }

    private void openSection(String section) {
        openSection(section, null, null);
    }

    private void openSection(String section, String highlightKey, String fallbackHighlightKey) {
        Intent intent = new Intent(this, RamblerEnhancementsActivity.class);
        intent.putExtra(EXTRA_SECTION, section);
        if (highlightKey != null && !highlightKey.isEmpty()) {
            intent.putExtra(EXTRA_HIGHLIGHT_KEY, highlightKey);
        }
        if (fallbackHighlightKey != null && !fallbackHighlightKey.isEmpty()) {
            intent.putExtra(EXTRA_FALLBACK_HIGHLIGHT_KEY, fallbackHighlightKey);
        }
        startActivity(intent);
    }

    private void refreshUiPreservingScroll() {
        final int savedY = scrollView != null ? scrollView.getScrollY() : 0;
        refreshUi();
        if (scrollView != null && savedY > 0) {
            scrollView.post(() -> scrollView.scrollTo(0, savedY));
        }
    }

    private void refreshUi() {
        if (contentContainer == null) {
            return;
        }
        activeHistoryListRefresher = null;
        expandAndFocusSandboxAction = null;
        rowViewsByKey.clear();
        contentContainer.setLayoutTransition(null);
        contentContainer.removeAllViews();

        if (activeSection == null) {
            buildHubScreen();
        }         else if (SECTION_WAVEFORM.equals(activeSection) && RamblerDynamicConfig.FEATURE_WAVEFORM) {
            buildWaveformSection();
        } else if (SECTION_LIVE_PREVIEW.equals(activeSection)
                && RamblerDynamicConfig.FEATURE_LIVE_PREVIEW) {
            buildLivePreviewSection();
        } else if (SECTION_CUSTOM_INSTRUCTIONS.equals(activeSection)
                && RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS) {
            buildCustomInstructionsSection();
        } else if (SECTION_BEHAVIOR.equals(activeSection)
                && (RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                || RamblerDynamicConfig.FEATURE_APP_CONTEXT
                || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                || RamblerDynamicConfig.FEATURE_HINGLISH_LAYOUT)) {
            buildDictationBehaviorSection();
        } else if (SECTION_PRODUCTIVITY.equals(activeSection)
                && RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            buildProductivitySection();
        } else if (SECTION_DICTIONARY.equals(activeSection)
                && (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                || RamblerDynamicConfig.FEATURE_CONTACT_NAMES)) {
            buildDictionaryAndContactsSection();
        } else if (SECTION_HISTORY.equals(activeSection)
                && RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            buildHistorySection();
        } else if (SECTION_HISTORY_LIST.equals(activeSection)
                && RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            buildHistoryListSection();
        } else if (SECTION_WRITING_TOOLS.equals(activeSection)
                && RamblerDynamicConfig.FEATURE_WRITING_TOOLS) {
            buildWritingToolsSection();
        } else if (SECTION_BACKUP.equals(activeSection)) {
            buildBackupSection();
        } else if (SECTION_UPDATES.equals(activeSection)) {
            buildUpdatesSection();
        } else {
            buildHubScreen();
        }

        scrollToAndHighlightPendingKey();
    }

    private void registerRowKey(String key, View view) {
        if (key != null && !key.isEmpty() && view != null) {
            rowViewsByKey.put(key, view);
        }
    }

    View findRegisteredRowForTesting(String key) {
        return rowViewsByKey.get(key);
    }

    LinearLayout getContentContainerForTesting() {
        return contentContainer;
    }

    private void scrollToAndHighlightPendingKey() {
        if (pendingHighlightKey == null || pendingHighlightKey.isEmpty()) {
            return;
        }
        final String key = pendingHighlightKey;
        final String fallbackKey = pendingFallbackHighlightKey;
        pendingHighlightKey = null;
        pendingFallbackHighlightKey = null;

        View candidate = rowViewsByKey.get(key);
        if (candidate == null || candidate.getVisibility() != View.VISIBLE) {
            if (fallbackKey != null) {
                candidate = rowViewsByKey.get(fallbackKey);
            }
        }
        if (candidate == null || candidate.getVisibility() != View.VISIBLE) {
            return;
        }
        final View target = candidate;
        Runnable trigger = () -> {
            if (isFinishing()) {
                return;
            }
            if (scrollView != null && contentContainer != null) {
                int topY = computeTopRelativeToContainer(target, contentContainer);
                scrollView.smoothScrollTo(0, Math.max(0, topY - dp(64)));
            }
            RamblerUiKit.CardPosition pos = RamblerUiKit.getCardPosition(target);
            target.setSelected(true);
            target.setBackground(RamblerUiKit.groupedCardBackground(this, pos, true));
            mainHandler.postDelayed(() -> {
                if (!isFinishing()) {
                    target.setSelected(false);
                    target.setBackground(RamblerUiKit.groupedCardBackground(
                            this, RamblerUiKit.getCardPosition(target), false));
                }
            }, HIGHLIGHT_DURATION_MS);
        };
        if (scrollView != null) {
            scrollView.post(trigger);
        } else {
            trigger.run();
        }
    }

    private static int computeTopRelativeToContainer(View view, View container) {
        int y = 0;
        View current = view;
        while (current != null && current != container) {
            y += current.getTop();
            if (current.getParent() instanceof View) {
                current = (View) current.getParent();
            } else {
                break;
            }
        }
        return y;
    }

    // =========================================================================
    // HUB SCREEN (Search bar, Stats, Collapsible Sandbox, 7 Grouped Categories)
    // =========================================================================

    private void buildHubScreen() {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);

        // 1. Hub Settings Search Bar (filters all settings across subpages in place)
        LinearLayout searchBar = new LinearLayout(this);
        searchBar.setOrientation(LinearLayout.HORIZONTAL);
        searchBar.setGravity(Gravity.CENTER_VERTICAL);
        searchBar.setPadding(dp(14), dp(4), dp(8), dp(4));
        searchBar.setMinimumHeight(dp(48));
        searchBar.setBackground(RamblerUiKit.roundedBackground(this, 24, pal.surface, pal.stroke, 1));

        RamblerUiKit.VectorIconView searchIcon =
                new RamblerUiKit.VectorIconView(this, RamblerUiKit.IconType.SEARCH, pal.secondary);
        LinearLayout.LayoutParams sIconLp = new LinearLayout.LayoutParams(dp(18), dp(18));
        sIconLp.rightMargin = dp(10);
        searchBar.addView(searchIcon, sIconLp);

        EditText searchInput = new EditText(this);
        searchInput.setTag("hub_search_input");
        searchInput.setHint("Search settings…");
        searchInput.setText(hubSearchQuery);
        searchInput.setSelection(searchInput.getText().length());
        searchInput.setSingleLine(true);
        searchInput.setBackground(null);
        searchInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        searchInput.setTextColor(pal.primary);
        searchInput.setHintTextColor(pal.secondary);
        searchInput.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        searchInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        searchBar.addView(searchInput, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        FrameLayout clearSearchBtn = new FrameLayout(this);
        clearSearchBtn.setClickable(true);
        clearSearchBtn.setFocusable(true);
        clearSearchBtn.setContentDescription("Clear search");
        clearSearchBtn.setBackground(RamblerUiKit.ovalRipple(this, Color.TRANSPARENT, pal.pressed));
        clearSearchBtn.setVisibility(hubSearchQuery.isEmpty() ? View.GONE : View.VISIBLE);
        RamblerUiKit.VectorIconView clearIcon =
                new RamblerUiKit.VectorIconView(this, RamblerUiKit.IconType.CLEAR, pal.secondary);
        clearSearchBtn.addView(clearIcon, new FrameLayout.LayoutParams(
                dp(16), dp(16), Gravity.CENTER));
        clearSearchBtn.setOnClickListener(v -> searchInput.setText(""));
        searchBar.addView(clearSearchBtn, new LinearLayout.LayoutParams(dp(36), dp(36)));

        LinearLayout.LayoutParams searchBarLp = matchWrap();
        searchBarLp.bottomMargin = dp(12);
        contentContainer.addView(searchBar, searchBarLp);

        // Live search results container (hidden when search query is empty)
        LinearLayout searchResultsContainer = new LinearLayout(this);
        searchResultsContainer.setTag("hub_search_results");
        searchResultsContainer.setOrientation(LinearLayout.VERTICAL);
        searchResultsContainer.setVisibility(View.GONE);
        contentContainer.addView(searchResultsContainer, matchWrap());

        // Normal Hub body container
        LinearLayout hubBodyContainer = new LinearLayout(this);
        hubBodyContainer.setTag("hub_body_container");
        hubBodyContainer.setOrientation(LinearLayout.VERTICAL);
        contentContainer.addView(hubBodyContainer, matchWrap());

        // Stats card
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            LinearLayout statsCard = RamblerStatsCardView.buildCard(
                    this, true, () -> openSection(SECTION_HISTORY), this::refreshUiPreservingScroll);
            LinearLayout.LayoutParams statsParams = matchWrap();
            statsParams.bottomMargin = dp(10);
            hubBodyContainer.addView(statsCard, statsParams);
        }

        // Collapsible "Try Rambler here" Dictation Sandbox
        LinearLayout sandboxCard = buildTrySandboxCard(pal);
        LinearLayout.LayoutParams sandboxLp = matchWrap();
        sandboxLp.bottomMargin = dp(6);
        hubBodyContainer.addView(sandboxCard, sandboxLp);

        // Group 1: Appearance & prompts
        if (RamblerDynamicConfig.FEATURE_WAVEFORM
                || RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS) {
            addSectionHeader(hubBodyContainer, "Appearance & prompts");
            LinearLayout group1 = RamblerUiKit.createCardGroup(this, false);
            if (RamblerDynamicConfig.FEATURE_WAVEFORM) {
                SharedPreferences prefs = RamblerWaveformSettings.preferencesOrNull(this);
                RamblerWaveformSettings.SettingsSnapshot snap =
                        RamblerWaveformSettings.snapshotFromPreferences(prefs);
                boolean hexOn = !snap.isStock();
                String badge = displayListening(snap.getListeningStyle());
                String summary = hexOn
                        ? "Listening: " + displayColor(snap.getListeningColorValue(), false)
                        + " · Processing: " + displayProcessing(snap.getProcessingStyle())
                        + " (" + displayColor(snap.getProcessingColorValue(), true) + ")"
                        : "Using Gboard's stock Rambler light bar.";
                addHubCategoryRow(
                        group1,
                        RamblerUiKit.IconType.WAVEFORM,
                        "Waveform animation (Hex)",
                        summary,
                        badge,
                        () -> openSection(SECTION_WAVEFORM));
            }
            if (RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS) {
                String defInstr = RamblerMuseStatsBridge.readCustomInstruction(this).trim();
                List<RamblerCustomInstructionRules.Rule> rules =
                        RamblerCustomInstructionRules.readRules(this);
                List<RamblerCustomInstructionRules.LocaleRule> localeRules =
                        RamblerCustomInstructionRules.readLocaleRules(this);
                java.util.Set<String> disabled =
                        RamblerCustomInstructionRules.readDisabledApps(this);
                int totalRules = rules.size() + localeRules.size();
                String badge = totalRules > 0
                        ? (totalRules + (totalRules == 1 ? " rule" : " rules"))
                        : (defInstr.isEmpty() ? "Empty" : "Default");
                String summary = (defInstr.isEmpty() ? "Default empty" : "Default set")
                        + " · " + rules.size() + (rules.size() == 1 ? " app rule" : " app rules")
                        + (localeRules.isEmpty()
                                ? ""
                                : (" · " + localeRules.size()
                                        + (localeRules.size() == 1 ? " language" : " languages")))
                        + (disabled.isEmpty() ? "" : (" · " + disabled.size() + " disabled"));
                addHubCategoryRow(
                        group1,
                        RamblerUiKit.IconType.INSTRUCTIONS,
                        "Instructions & app rules",
                        summary,
                        badge,
                        () -> openSection(SECTION_CUSTOM_INSTRUCTIONS));
            }
            addGroupToParent(hubBodyContainer, group1);
        }

        // Group 2: Behavior & power tools
        if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                || RamblerDynamicConfig.FEATURE_APP_CONTEXT
                || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                || RamblerDynamicConfig.FEATURE_UNLIMITED_UNDO
                || RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO
                || RamblerDynamicConfig.FEATURE_HINGLISH_LAYOUT
                || RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                || RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
            addSectionHeader(hubBodyContainer, "Behavior & power tools");
            LinearLayout group2 = RamblerUiKit.createCardGroup(this, false);

            if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                    || RamblerDynamicConfig.FEATURE_APP_CONTEXT
                    || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                    || RamblerDynamicConfig.FEATURE_UNLIMITED_UNDO
                    || RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO
                    || RamblerDynamicConfig.FEATURE_HINGLISH_LAYOUT) {
                List<String> parts = new ArrayList<String>();
                if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
                    parts.add("Append-only "
                            + (RamblerEnhancementsSettings.readAppendOnly(this) ? "ON" : "OFF"));
                    parts.add("Cursor "
                            + (RamblerEnhancementsSettings.readCursorEditingEnabled(this) ? "ON" : "OFF"));
                }
                if (RamblerDynamicConfig.FEATURE_APP_CONTEXT) {
                    parts.add("App context "
                            + (RamblerEnhancementsSettings.readAppContextEnabled(this) ? "ON" : "OFF"));
                }
                if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
                    parts.add("Strip period "
                            + (RamblerEnhancementsSettings.readStripTrailingPeriod(this) ? "ON" : "OFF"));
                    if (RamblerEnhancementsSettings.readDictationSoundsEnabled(this)) {
                        parts.add("Sounds "
                                + RamblerDictationSounds.displayStyleName(
                                        RamblerEnhancementsSettings.readDictationSoundsStyle(this)));
                    }
                    parts.add("Retry "
                            + (RamblerEnhancementsSettings.readAutoParallelRetryEnabled(this) ? "ON" : "OFF"));
                }
                int maxSec = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                        ? RamblerEnhancementsSettings.readMaxSessionSeconds(this)
                        : 0;
                String badge = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                        ? RamblerTextPipeline.formatDurationBadge(maxSec)
                        : "Configure";
                addHubCategoryRow(
                        group2,
                        RamblerUiKit.IconType.BEHAVIOR,
                        "Dictation & reliability",
                        joinMiddleDot(parts),
                        badge,
                        () -> openSection(SECTION_BEHAVIOR));
            }

            if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
                boolean sendOn = RamblerEnhancementsSettings.readVoiceSendEnabled(this);
                boolean searchOn = RamblerEnhancementsSettings.readVoiceSearchEnabled(this);
                boolean autoSearchOn = RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(this);
                int autoSearchAppCount = RamblerEnhancementsSettings.readAutoSearchApps(this).size();
                boolean autoSearchActive = autoSearchOn && autoSearchAppCount > 0;
                boolean autoLearnOn = RamblerEnhancementsSettings.readAutoLearnFixesEnabled(this);
                int learnedActiveCount = RamblerLearnedFixes.readActiveFixes(this).size();
                int snippetCount = RamblerTextPipeline.readSnippets(this).size();
                int replaceCount = RamblerTextPipeline.readReplaceRules(this).size();
                String badge;
                if (autoSearchActive && sendOn) {
                    badge = "Auto-search · Send";
                } else if (autoSearchActive) {
                    badge = "Auto-search (" + autoSearchAppCount + ")";
                } else if (sendOn && searchOn) {
                    badge = "Send · Search";
                } else if (sendOn) {
                    badge = "Send ON";
                } else if (searchOn) {
                    badge = "Search ON";
                } else if (autoLearnOn && learnedActiveCount > 0) {
                    badge = learnedActiveCount + " learned";
                } else if (snippetCount + replaceCount > 0) {
                    int total = snippetCount + replaceCount;
                    badge = total + (total == 1 ? " rule" : " rules");
                } else if (autoLearnOn) {
                    badge = "Auto-learn ON";
                } else {
                    badge = "Off";
                }
                String autoSearchPart = autoSearchOn
                        ? ("Auto-search " + autoSearchAppCount + (autoSearchAppCount == 1 ? " app" : " apps"))
                        : "Auto-search OFF";
                String autoLearnPart = autoLearnOn
                        ? (learnedActiveCount > 0
                                ? ("Auto-learn (" + learnedActiveCount + ")")
                                : "Auto-learn ON")
                        : "Auto-learn OFF";
                String summary = autoSearchPart
                        + " · " + autoLearnPart
                        + " · " + snippetCount + (snippetCount == 1 ? " snippet" : " snippets")
                        + " · " + replaceCount + " replace";
                addHubCategoryRow(
                        group2,
                        RamblerUiKit.IconType.PRODUCTIVITY,
                        "Voice actions, snippets & replace",
                        summary,
                        badge,
                        () -> openSection(SECTION_PRODUCTIVITY));
            }

            if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                    || RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
                List<String> parts = new ArrayList<String>();
                String badge = "Manage";
                if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) {
                    boolean useDict = RamblerEnhancementsSettings.readUseDictionaryWords(this);
                    List<String> words = RamblerMuseStatsBridge.readWords(this);
                    parts.add("Dictionary " + (useDict ? "ON" : "OFF"));
                    if (words == null) {
                        parts.add("Store pending");
                    } else {
                        parts.add(words.size() + (words.size() == 1 ? " word" : " words"));
                        badge = words.size() + (words.size() == 1 ? " word" : " words");
                    }
                }
                if (RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
                    int seeded = RamblerContactsRuntime.readSeededCount(this);
                    parts.add(seeded + " contacts synced");
                    if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) {
                        badge = seeded + " synced";
                    }
                }
                addHubCategoryRow(
                        group2,
                        RamblerUiKit.IconType.DICTIONARY,
                        "Voice dictionary & contacts",
                        joinMiddleDot(parts),
                        badge,
                        () -> openSection(SECTION_DICTIONARY));
            }
            addGroupToParent(hubBodyContainer, group2);
        }

        // Group 3: Data & backup
        addSectionHeader(hubBodyContainer, "Data & backup");
        LinearLayout group3 = RamblerUiKit.createCardGroup(this, false);
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            boolean histOn = RamblerEnhancementsSettings.readHistoryEnabled(this);
            int count = RamblerTextPipeline.readHistory(this).size();
            String summary = (histOn ? "History ON" : "History OFF")
                    + " · On-device WPM, latency & time-saved stats plus your last "
                    + RamblerTextPipeline.MAX_HISTORY_ENTRIES + " dictations.";
            addHubCategoryRow(
                    group3,
                    RamblerUiKit.IconType.HISTORY,
                    "Dictation stats & history",
                    summary,
                    count + " saved",
                    () -> openSection(SECTION_HISTORY));
        }
        addHubCategoryRow(
                group3,
                RamblerUiKit.IconType.BACKUP,
                "Backup & restore (.json)",
                "Export or import all settings, per-app rules, snippets, replace rules, and dictionary words.",
                "JSON",
                () -> openSection(SECTION_BACKUP));
        addGroupToParent(hubBodyContainer, group3);

        // Group 4: Community & support (GitHub Issues & X follow)
        addSectionHeader(hubBodyContainer, "Community & support");
        LinearLayout group4 = RamblerUiKit.createCardGroup(this, false);
        LinearLayout githubRow = addHubCategoryRow(
                group4,
                RamblerUiKit.IconType.GITHUB,
                "Issues & feedback on GitHub",
                "Report bugs, request features, or browse releases.",
                "GitHub",
                () -> openExternalUrl(GITHUB_ISSUES_URL));
        githubRow.setTag("hub_github_issues_row");
        LinearLayout xRow = addHubCategoryRow(
                group4,
                RamblerUiKit.IconType.X_SOCIAL,
                "Want to pay?",
                "Pay me by following on X (@akhileshutup)",
                "@akhileshutup",
                () -> openExternalUrl(X_PROFILE_URL));
        xRow.setTag("hub_x_follow_row");
        addGroupToParent(hubBodyContainer, group4);

        // In-app footer (upstream credits live in GitHub repository docs)
        TextView creditView = new TextView(this);
        creditView.setText("Rambler v" + RamblerAutoUpdater.CURRENT_VERSION
                + " — GLYPHCHEMY (GPLv3)");
        creditView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        creditView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams creditParams = matchWrap();
        creditParams.topMargin = dp(8);
        creditParams.leftMargin = dp(4);
        creditParams.rightMargin = dp(4);
        hubBodyContainer.addView(creditView, creditParams);

        // Wire live Hub search filtering
        Runnable applyHubSearch = () -> {
            String q = hubSearchQuery == null ? "" : hubSearchQuery.trim();
            clearSearchBtn.setVisibility(q.isEmpty() ? View.GONE : View.VISIBLE);
            if (q.isEmpty()) {
                searchResultsContainer.setVisibility(View.GONE);
                hubBodyContainer.setVisibility(View.VISIBLE);
                return;
            }
            hubBodyContainer.setVisibility(View.GONE);
            searchResultsContainer.setVisibility(View.VISIBLE);
            searchResultsContainer.removeAllViews();

            List<RamblerSettingsCatalog.SettingSearchItem> matches =
                    RamblerSettingsCatalog.filterSettings(q);
            if (matches.isEmpty()) {
                TextView empty = new TextView(this);
                empty.setText("No settings match \"" + q + "\".");
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                empty.setTextColor(pal.secondary);
                empty.setPadding(dp(8), dp(20), dp(8), dp(20));
                searchResultsContainer.addView(empty);
                return;
            }

            addSectionHeader(searchResultsContainer,
                    matches.size() + (matches.size() == 1 ? " matching setting" : " matching settings"));
            LinearLayout resGroup = RamblerUiKit.createCardGroup(this, false);
            for (RamblerSettingsCatalog.SettingSearchItem item : matches) {
                addHubCategoryRow(
                        resGroup,
                        item.iconType,
                        item.title,
                        item.summary,
                        item.sectionLabel,
                        () -> {
                            if (item.section == null
                                    && RamblerSettingsCatalog.KEY_TRY_SANDBOX.equals(item.key)) {
                                searchInput.setText("");
                                if (expandAndFocusSandboxAction != null) {
                                    expandAndFocusSandboxAction.run();
                                }
                            } else {
                                openSection(item.section, item.key, item.fallbackKey);
                            }
                        });
            }
            addGroupToParent(searchResultsContainer, resGroup);
        };

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                hubSearchQuery = s == null ? "" : s.toString();
                applyHubSearch.run();
            }
        });
        applyHubSearch.run();
    }

    private void buildUpdatesSection() {
        addSectionHeader("GitHub Releases auto-updater");
        boolean autoUpdateOn = RamblerEnhancementsSettings.readAutoCheckUpdates(this);
        addToggleRow(
                "Auto-check for updates",
                "Automatically checks GitHub Releases (at most once every 12h when opening Settings). Downloads are SHA-256 verified before 1-tap install.",
                autoUpdateOn,
                checked -> {
                    RamblerEnhancementsSettings.writeAutoCheckUpdates(this, checked);
                    if (checked) {
                        triggerManualUpdateCheck();
                    } else {
                        refreshUi();
                    }
                });
        RamblerAutoUpdater.ReleaseInfo pendingUpdate = availableUpdateInfo;
        String latestSeen = RamblerEnhancementsSettings.readLatestSeenTag(this);
        String updateBadge;
        String updateSummary;
        if (checkingForUpdates) {
            updateBadge = "Checking...";
            updateSummary = "Checking GitHub Releases for a newer Rambler build...";
        } else if (pendingUpdate != null && RamblerAutoUpdater.isNewerVersion(pendingUpdate.tagName, RamblerAutoUpdater.CURRENT_VERSION)) {
            updateBadge = "Update " + pendingUpdate.tagName;
            updateSummary = "New release ready (" + pendingUpdate.tagName + "). Tap to download, verify SHA-256, and update in-place.";
        } else {
            updateBadge = "v" + RamblerAutoUpdater.CURRENT_VERSION;
            updateSummary = "Installed: v" + RamblerAutoUpdater.CURRENT_VERSION
                    + (latestSeen != null && !latestSeen.isEmpty() ? " · Latest checked: " + latestSeen : "")
                    + ". Tap to check GitHub Releases now.";
        }
        addRow(
                "Check for updates now",
                updateSummary,
                updateBadge,
                true,
                () -> {
                    if (pendingUpdate != null && RamblerAutoUpdater.isNewerVersion(pendingUpdate.tagName, RamblerAutoUpdater.CURRENT_VERSION)) {
                        showUpdateAvailableDialog(pendingUpdate);
                    } else {
                        triggerManualUpdateCheck();
                    }
                });

        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        TextView infoView = new TextView(this);
        infoView.setText("Updates download exclusively from github.com/"
                + RamblerAutoUpdater.REPO_SLUG
                + " and verify SHA256SUMS.txt before handing off to Android's installer.\n\n"
                + "Note: Because Rambler is a full keyboard package, Android typically takes 20–30 seconds after you tap Update (and 'Install without scanning' if prompted) to verify and complete the update in the background. Please wait — your keyboard will refresh automatically.");
        infoView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        infoView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        infoParams.topMargin = dp(10);
        contentContainer.addView(infoView, infoParams);
    }

    private LinearLayout buildTrySandboxCard(RamblerWaveformDialogs.Palette pal) {
        LinearLayout card = new LinearLayout(this);
        card.setTag("try_sandbox_card");
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(RamblerUiKit.groupedCardBackground(
                this, RamblerUiKit.CardPosition.SINGLE, false));
        card.setLayoutTransition(RamblerUiKit.createSmoothLayoutTransition());
        registerRowKey(RamblerSettingsCatalog.KEY_TRY_SANDBOX, card);

        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setTag("try_sandbox_header");
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        headerRow.setPadding(dp(14), dp(12), dp(14), dp(12));
        headerRow.setClickable(true);
        headerRow.setFocusable(true);

        FrameLayout iconBadge = RamblerUiKit.createCategoryIconBadge(
                this, RamblerUiKit.IconType.SANDBOX, pal);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(40), dp(40));
        iconLp.rightMargin = dp(12);
        headerRow.addView(iconBadge, iconLp);

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = new TextView(this);
        titleView.setText("Try Rambler here");
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(pal.primary);
        titleCol.addView(titleView);

        TextView subView = new TextView(this);
        subView.setText("Test waveform, haptics, sounds, or Smart Search Bars without leaving Settings.");
        subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        subView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams subLp = matchWrap();
        subLp.topMargin = dp(2);
        titleCol.addView(subView, subLp);

        headerRow.addView(titleCol, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView statePill = new TextView(this);
        statePill.setText(sandboxExpanded ? "Hide" : "Try");
        statePill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        statePill.setTypeface(Typeface.DEFAULT_BOLD);
        statePill.setTextColor(pal.accent);
        statePill.setPadding(dp(10), dp(4), dp(10), dp(4));
        statePill.setBackground(RamblerUiKit.roundedBackground(this, 999, pal.selected, 0, 0));
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.leftMargin = dp(8);
        headerRow.addView(statePill, pillLp);

        card.addView(headerRow, matchWrap());

        // Collapsible sandbox body
        LinearLayout body = new LinearLayout(this);
        body.setTag("try_sandbox_body");
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(14), dp(0), dp(14), dp(14));
        body.setVisibility(sandboxExpanded ? View.VISIBLE : View.GONE);

        EditText sandboxInput = new EditText(this);
        sandboxInput.setTag("try_sandbox_input");
        sandboxInput.setText(sandboxDraftText);
        sandboxInput.setSelection(sandboxInput.getText().length());
        sandboxInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        sandboxInput.setTextColor(pal.primary);
        sandboxInput.setHintTextColor(pal.secondary);
        sandboxInput.setPadding(dp(14), dp(12), dp(14), dp(12));
        sandboxInput.setGravity(Gravity.TOP | Gravity.START);
        sandboxInput.setBackground(RamblerUiKit.roundedBackground(
                this, 14, pal.surfaceAlt, pal.stroke, 1));
        body.addView(sandboxInput, matchWrap());

        TextView feedbackView = new TextView(this);
        feedbackView.setTag("try_sandbox_feedback");
        feedbackView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        feedbackView.setTypeface(Typeface.DEFAULT_BOLD);
        feedbackView.setTextColor(pal.accent);
        feedbackView.setPadding(dp(10), dp(6), dp(10), dp(6));
        feedbackView.setBackground(RamblerUiKit.roundedBackground(this, 10, pal.selected, 0, 0));
        feedbackView.setVisibility(View.GONE);
        LinearLayout.LayoutParams fbLp = matchWrap();
        fbLp.topMargin = dp(8);
        body.addView(feedbackView, fbLp);

        Runnable applySandboxInputMode = () -> {
            int sel = sandboxInput.getSelectionEnd();
            if (sandboxSearchMode) {
                String currentText = sandboxInput.getText() == null
                        ? ""
                        : sandboxInput.getText().toString();
                if (currentText.indexOf('\n') >= 0 || currentText.indexOf('\r') >= 0) {
                    String flattened = currentText.replaceAll("[\\r\\n]+", " ").trim();
                    sandboxInput.setText(flattened);
                    sel = Math.min(Math.max(0, sel), flattened.length());
                }
                sandboxInput.setInputType(
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
                sandboxInput.setSingleLine(true);
                sandboxInput.setMinLines(1);
                sandboxInput.setMaxLines(1);
                sandboxInput.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
                sandboxInput.setHint("Search bar mode (IME_ACTION_SEARCH) — dictate to test auto-search…");
            } else {
                sandboxInput.setSingleLine(false);
                sandboxInput.setInputType(InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                        | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
                sandboxInput.setMinLines(2);
                sandboxInput.setMaxLines(5);
                sandboxInput.setImeOptions(EditorInfo.IME_ACTION_NONE);
                sandboxInput.setHint("Tap here, then dictate with Rambler…");
            }
            if (sel >= 0 && sel <= sandboxInput.length()) {
                sandboxInput.setSelection(sel);
            }
            try {
                InputMethodManager imm =
                        (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null && sandboxInput.hasFocus()) {
                    imm.restartInput(sandboxInput);
                }
            } catch (Throwable ignored) {
                // Safe in headless/Robolectric environments.
            }
        };
        applySandboxInputMode.run();

        sandboxInput.setOnEditorActionListener((v, actionId, event) -> {
            boolean isSearch = actionId == EditorInfo.IME_ACTION_SEARCH
                    || (sandboxSearchMode
                    && event != null
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN);
            if (isSearch) {
                String query = sandboxInput.getText() == null
                        ? ""
                        : sandboxInput.getText().toString().trim();
                feedbackView.setText(query.isEmpty()
                        ? "\u2713 Search action fired (empty query)"
                        : ("\u2713 Search submitted: \"" + query + "\""));
                feedbackView.setVisibility(View.VISIBLE);
                return true;
            }
            return false;
        });

        sandboxInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                sandboxDraftText = s == null ? "" : s.toString();
            }
        });

        // Controls row: Search bar mode toggle chip + Clear button
        LinearLayout controlsRow = new LinearLayout(this);
        controlsRow.setOrientation(LinearLayout.HORIZONTAL);
        controlsRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams ctrlLp = matchWrap();
        ctrlLp.topMargin = dp(10);

        TextView searchModeChip = new TextView(this);
        searchModeChip.setTag("try_sandbox_search_mode_toggle");
        searchModeChip.setGravity(Gravity.CENTER);
        searchModeChip.setSingleLine(true);
        searchModeChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        searchModeChip.setPadding(dp(13), dp(8), dp(13), dp(8));
        searchModeChip.setMinimumHeight(dp(36));
        searchModeChip.setClickable(true);
        searchModeChip.setFocusable(true);
        Runnable styleSearchModeChip = () -> {
            searchModeChip.setSelected(sandboxSearchMode);
            searchModeChip.setText(sandboxSearchMode ? "\u2713 Search bar mode" : "Search bar mode");
            searchModeChip.setTypeface(sandboxSearchMode ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            searchModeChip.setTextColor(sandboxSearchMode ? pal.accent : pal.primary);
            searchModeChip.setBackground(RamblerUiKit.pillBackground(
                    this,
                    sandboxSearchMode ? pal.selected : pal.surfaceAlt,
                    sandboxSearchMode ? pal.accent : pal.stroke,
                    1,
                    pal.pressed));
        };
        styleSearchModeChip.run();
        searchModeChip.setOnClickListener(v -> {
            sandboxSearchMode = !sandboxSearchMode;
            feedbackView.setVisibility(View.GONE);
            styleSearchModeChip.run();
            applySandboxInputMode.run();
        });
        controlsRow.addView(searchModeChip);

        View spacer = new View(this);
        controlsRow.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1.0f));

        TextView clearBtn = RamblerUiKit.createPillButton(
                this,
                "Clear",
                false,
                pal,
                () -> {
                    sandboxInput.setText("");
                    feedbackView.setVisibility(View.GONE);
                });
        clearBtn.setTag("try_sandbox_clear");
        controlsRow.addView(clearBtn);

        body.addView(controlsRow, ctrlLp);
        card.addView(body, matchWrap());

        headerRow.setOnClickListener(v -> {
            sandboxExpanded = !sandboxExpanded;
            body.setVisibility(sandboxExpanded ? View.VISIBLE : View.GONE);
            statePill.setText(sandboxExpanded ? "Hide" : "Try");
            if (sandboxExpanded) {
                sandboxInput.requestFocus();
            }
        });

        expandAndFocusSandboxAction = () -> {
            sandboxExpanded = true;
            body.setVisibility(View.VISIBLE);
            statePill.setText("Hide");
            sandboxInput.requestFocus();
            if (scrollView != null && contentContainer != null) {
                scrollView.post(() -> {
                    int y = computeTopRelativeToContainer(card, contentContainer);
                    scrollView.smoothScrollTo(0, Math.max(0, y - dp(16)));
                });
            }
        };

        return card;
    }

    private LinearLayout addHubCategoryRow(
            LinearLayout group,
            RamblerUiKit.IconType iconType,
            String title,
            String summary,
            String badgeValue,
            Runnable onClick) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(13), dp(12), dp(13));
        card.setClickable(onClick != null);
        card.setFocusable(onClick != null);
        if (onClick != null) {
            card.setOnClickListener(v -> onClick.run());
        }

        FrameLayout iconBadge = RamblerUiKit.createCategoryIconBadge(this, iconType, pal);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(40), dp(40));
        iconLp.rightMargin = dp(12);
        card.addView(iconBadge, iconLp);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);

        LinearLayout titleLine = new LinearLayout(this);
        titleLine.setOrientation(LinearLayout.HORIZONTAL);
        titleLine.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(pal.primary);
        titleLine.addView(titleView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        if (badgeValue != null && !badgeValue.isEmpty()) {
            TextView badge = new TextView(this);
            badge.setText(badgeValue);
            badge.setSingleLine(true);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setTextColor(pal.accent);
            badge.setPadding(dp(8), dp(2), dp(8), dp(2));
            badge.setBackground(RamblerUiKit.roundedBackground(this, 999, pal.selected, 0, 0));
            LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            badgeLp.leftMargin = dp(8);
            titleLine.addView(badge, badgeLp);
        }
        textCol.addView(titleLine, matchWrap());

        TextView summaryView = new TextView(this);
        summaryView.setText(summary);
        summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        summaryView.setTextColor(pal.secondary);
        summaryView.setMaxLines(2);
        summaryView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams sumLp = matchWrap();
        sumLp.topMargin = dp(3);
        textCol.addView(summaryView, sumLp);

        card.addView(textCol, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        RamblerUiKit.VectorIconView chevron =
                new RamblerUiKit.VectorIconView(this, RamblerUiKit.IconType.CHEVRON, pal.secondary);
        LinearLayout.LayoutParams chevLp = new LinearLayout.LayoutParams(dp(18), dp(18));
        chevLp.leftMargin = dp(6);
        card.addView(chevron, chevLp);

        group.addView(card, matchWrap());
        return card;
    }

    // =========================================================================
    // WAVEFORM SECTION (Segmented [Listening|Processing|Commit] + 1-Tap Presets)
    // =========================================================================

    private void buildWaveformSection() {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        final RamblerWaveformSettings.SettingsSnapshot[] snapRef = {
                RamblerWaveformSettings.snapshotFromPreferences(
                        RamblerWaveformSettings.preferencesOrNull(this))
        };
        if (snapRef[0].isStock()) {
            previewStage = HexDotScopeSimulation.Stage.RECORDING;
        }

        // Live preview card holding the persistent RamblerWaveformPreviewView + segmented bar
        LinearLayout previewCard = new LinearLayout(this);
        previewCard.setOrientation(LinearLayout.VERTICAL);
        previewCard.setPadding(dp(14), dp(12), dp(14), dp(14));
        previewCard.setBackground(RamblerUiKit.groupedCardBackground(
                this, RamblerUiKit.CardPosition.SINGLE, false));

        int initialSeg = previewStage == HexDotScopeSimulation.Stage.PROCESSING
                ? 1
                : (previewStage == HexDotScopeSimulation.Stage.DONE ? 2 : 0);

        RamblerWaveformPreviewView preview = new RamblerWaveformPreviewView(this);
        preview.setTag("waveform_live_preview");
        preview.setPreviewState(snapRef[0], previewStage);

        RamblerUiKit.SegmentedControl stageSegment = RamblerUiKit.createSegmentedControl(
                this,
                new String[]{"Listening", "Processing", "Commit"},
                initialSeg,
                idx -> {
                    if (idx == 1) {
                        previewStage = HexDotScopeSimulation.Stage.PROCESSING;
                    } else if (idx == 2) {
                        previewStage = HexDotScopeSimulation.Stage.DONE;
                    } else {
                        previewStage = HexDotScopeSimulation.Stage.RECORDING;
                    }
                    // In-place update on the living preview view — zero teardown or flicker!
                    preview.setPreviewState(snapRef[0], previewStage);
                });
        stageSegment.view.setTag("waveform_stage_segment");
        stageSegment.setSegmentEnabled(1, !snapRef[0].isStock());
        stageSegment.setSegmentEnabled(2, !snapRef[0].isStock());

        LinearLayout.LayoutParams segLp = matchWrap();
        segLp.bottomMargin = dp(10);
        previewCard.addView(stageSegment.view, segLp);

        previewCard.addView(preview, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(64)));

        LinearLayout.LayoutParams previewCardLp = matchWrap();
        previewCardLp.bottomMargin = dp(10);
        contentContainer.addView(previewCard, previewCardLp);

        // 1-tap Waveform Presets card
        addSectionHeader(contentContainer, "Quick presets");
        LinearLayout presetsCard = new LinearLayout(this);
        presetsCard.setOrientation(LinearLayout.VERTICAL);
        presetsCard.setPadding(dp(16), dp(13), dp(16), dp(14));
        presetsCard.setBackground(RamblerUiKit.groupedCardBackground(
                this, RamblerUiKit.CardPosition.SINGLE, false));
        registerRowKey("waveform_presets", presetsCard);

        TextView presetsSub = new TextView(this);
        presetsSub.setText("Tap a preset to apply animation, colors, glow, and sensitivity in one tap.");
        presetsSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        presetsSub.setTextColor(pal.secondary);
        LinearLayout.LayoutParams pSubLp = matchWrap();
        pSubLp.bottomMargin = dp(10);
        presetsCard.addView(presetsSub, pSubLp);

        List<RamblerSettingsCatalog.WaveformPreset> presets = RamblerSettingsCatalog.WAVEFORM_PRESETS;
        String[] presetIds = new String[presets.size()];
        String[] presetLabels = new String[presets.size()];
        int[] presetDots = new int[presets.size()];
        for (int i = 0; i < presets.size(); i++) {
            presetIds[i] = presets.get(i).id;
            presetLabels[i] = presets.get(i).label;
            presetDots[i] = presets.get(i).dotColor;
        }

        final Runnable[] updateInPlace = new Runnable[1];
        RamblerUiKit.InlineChipGroup presetChips = RamblerUiKit.createInlineChoiceChips(
                this,
                presetIds,
                presetLabels,
                presetDots,
                RamblerSettingsCatalog.findMatchingPresetId(snapRef[0]),
                chosenId -> {
                    RamblerSettingsCatalog.WaveformPreset preset =
                            RamblerSettingsCatalog.findPresetById(chosenId);
                    if (preset != null) {
                        RamblerWaveformSettings.writePreset(this, preset.snapshot);
                        if (updateInPlace[0] != null) {
                            updateInPlace[0].run();
                        }
                    }
                });
        presetChips.view.setTag("waveform_presets_chips");
        presetsCard.addView(presetChips.view, matchWrap());

        LinearLayout.LayoutParams presetsCardLp = matchWrap();
        presetsCardLp.bottomMargin = dp(6);
        contentContainer.addView(presetsCard, presetsCardLp);

        // Customize grouped stack (5 rows updated in place)
        addSectionHeader(contentContainer, "Customize");
        LinearLayout customGroup = RamblerUiKit.createCardGroup(this, false);

        RowHandle listeningRow = addGroupRow(
                customGroup,
                "listening_animation",
                "Listening animation",
                "Plays while you speak. Choose Hex Dot Scope, Hex Android Wave, or Gboard Default.",
                displayListening(snapRef[0].getListeningStyle()),
                true,
                () -> RamblerWaveformDialogs.showAnimationChoiceDialog(
                        this,
                        "Listening animation",
                        "Shown while you speak. Tap an option to preview.",
                        LISTENING_LABELS,
                        LISTENING_DESCS,
                        LISTENING_VALUES,
                        snapRef[0].getListeningStyle(),
                        snapRef[0],
                        false,
                        selected -> {
                            RamblerWaveformSettings.writeListeningStyle(this, selected);
                            updateInPlace[0].run();
                        }));

        RowHandle processingRow = addGroupRow(
                customGroup,
                "processing_animation",
                "Processing animation",
                "",
                "",
                !snapRef[0].isStock(),
                () -> RamblerWaveformDialogs.showAnimationChoiceDialog(
                        this,
                        "Processing animation",
                        "Shown briefly after you stop speaking while Rambler transcribes.",
                        PROCESSING_LABELS,
                        PROCESSING_DESCS,
                        PROCESSING_VALUES,
                        snapRef[0].getProcessingStyle(),
                        snapRef[0],
                        true,
                        selected -> {
                            RamblerWaveformSettings.writeProcessingStyle(this, selected);
                            updateInPlace[0].run();
                        }));

        RowHandle listeningColorRow = addGroupRow(
                customGroup,
                "listening_color",
                "Listening color",
                "",
                "",
                !snapRef[0].isStock(),
                () -> {
                    SharedPreferences p = RamblerWaveformSettings.preferencesOrNull(this);
                    openColorDialog(
                            "Listening waveform color",
                            snapRef[0].getListeningColorValue(),
                            RamblerWaveformSettings.readListeningColorSelection(p),
                            RamblerWaveformSettings.readListeningCustomColor(p),
                            snapRef[0],
                            false,
                            updateInPlace[0]);
                });

        RowHandle processingColorRow = addGroupRow(
                customGroup,
                "processing_color",
                "Processing color",
                "",
                "",
                !snapRef[0].isStock(),
                () -> {
                    SharedPreferences p = RamblerWaveformSettings.preferencesOrNull(this);
                    openColorDialog(
                            "Processing waveform color",
                            snapRef[0].getProcessingColorValue(),
                            RamblerWaveformSettings.readProcessingColorSelection(p),
                            RamblerWaveformSettings.readProcessingCustomColor(p),
                            snapRef[0],
                            true,
                            updateInPlace[0]);
                });

        RowHandle tuningRow = addGroupRow(
                customGroup,
                "hex_tuning",
                "Hex tuning",
                "",
                "",
                !snapRef[0].isStock(),
                () -> RamblerWaveformDialogs.showTuningDialog(
                        this,
                        snapRef[0],
                        (glowLook, spacing, glow, response) -> {
                            RamblerWaveformSettings.writeTuning(
                                    this, glowLook, spacing, glow, response);
                            updateInPlace[0].run();
                        }));

        addGroupToParent(contentContainer, customGroup);

        updateInPlace[0] = () -> {
            SharedPreferences prefs = RamblerWaveformSettings.preferencesOrNull(this);
            RamblerWaveformSettings.SettingsSnapshot snap =
                    RamblerWaveformSettings.snapshotFromPreferences(prefs);
            snapRef[0] = snap;
            boolean hexEnabled = !snap.isStock();
            if (!hexEnabled && previewStage != HexDotScopeSimulation.Stage.RECORDING) {
                previewStage = HexDotScopeSimulation.Stage.RECORDING;
                stageSegment.setSelectedIndex(0);
            }
            stageSegment.setSegmentEnabled(1, hexEnabled);
            stageSegment.setSegmentEnabled(2, hexEnabled);
            preview.setPreviewState(snap, previewStage);
            presetChips.setSelectedValue(RamblerSettingsCatalog.findMatchingPresetId(snap));

            listeningRow.badgeView.setText(displayListening(snap.getListeningStyle()));

            processingRow.summaryView.setText(hexEnabled
                    ? "Plays after you stop speaking, while Rambler transcribes and formats."
                    : "Select a Hex listening animation above to customize.");
            processingRow.badgeView.setText(hexEnabled ? displayProcessing(snap.getProcessingStyle()) : "Stock");
            processingRow.setEnabledState(hexEnabled, pal);

            listeningColorRow.summaryView.setText(hexEnabled
                    ? "Waveform color shown while you speak."
                    : "Select a Hex listening animation above to customize.");
            listeningColorRow.badgeView.setText(
                    hexEnabled ? displayColor(snap.getListeningColorValue(), false) : "Stock");
            listeningColorRow.setEnabledState(hexEnabled, pal);

            processingColorRow.summaryView.setText(hexEnabled
                    ? "Animation color shown while Rambler transcribes."
                    : "Select a Hex listening animation above to customize.");
            processingColorRow.badgeView.setText(
                    hexEnabled ? displayColor(snap.getProcessingColorValue(), true) : "Stock");
            processingColorRow.setEnabledState(hexEnabled, pal);

            tuningRow.summaryView.setText(hexEnabled
                    ? "Glow style (Strip trace or iOS halo), dot spacing, glow strength, and voice response."
                    : "Select a Hex listening animation above to customize.");
            tuningRow.badgeView.setText(hexEnabled ? displayTuning(snap) : "Stock");
            tuningRow.setEnabledState(hexEnabled, pal);
        };
        updateInPlace[0].run();
    }

    private void buildLivePreviewSection() {
        boolean enabled = RamblerEnhancementsSettings.readLivePreviewEnabled(this);
        addSectionHeader("Live transcription preview");
        addToggleRow(
                "Live transcription preview",
                "Stream live words above the keyboard while speaking. Rambler's final polished output stays untouched. Experimental; never edits the text box directly and hides automatically if offline.",
                enabled,
                checked -> {
                    RamblerEnhancementsSettings.writeLivePreviewEnabled(this, checked);
                    refreshUi();
                });
        if (!enabled) {
            return;
        }

        addSectionHeader("Appearance");
        String style = RamblerEnhancementsSettings.readLivePreviewStyle(this);
        boolean docked = RamblerEnhancementsSettings.LIVE_PREVIEW_STYLE_DOCKED.equals(style);
        addRow(
                "Style",
                docked
                        ? "Slim edge-to-edge caption strip flush on top of the keyboard."
                        : "Rounded bubble floating slightly above the keyboard.",
                docked ? "Docked bar" : "Floating pill",
                true,
                this::showLivePreviewStyleDialog);
        boolean compact = RamblerEnhancementsSettings.readLivePreviewCompact(this);
        addRow(
                "Height",
                compact
                        ? "Single-line ticker to keep more of the app visible."
                        : "Shows up to two lines. Automatically collapses to 1 line in landscape.",
                compact ? "1 line" : "2 lines",
                true,
                this::showLivePreviewLinesDialog);

        addSectionHeader("Behavior");
        String lang = RamblerEnhancementsSettings.readLivePreviewLanguageMode(this);
        boolean auto = RamblerEnhancementsSettings.LIVE_PREVIEW_LANG_AUTO.equals(lang);
        addRow(
                "Preview language",
                auto
                        ? "Auto-detects linked keyboard languages, but multi-recognizer can be slower to show the first words."
                        : "Recommended. Works best when you speak in your active keyboard language.",
                auto ? "Multilingual" : "Fast (keyboard)",
                true,
                this::showLivePreviewLanguageDialog);
        addToggleRow(
                "Show indicator while waiting",
                "Display a compact voice-reactive wave right when the mic opens, before the first words arrive.",
                RamblerEnhancementsSettings.readLivePreviewShowWhileWaiting(this),
                checked -> {
                    RamblerEnhancementsSettings.writeLivePreviewShowWhileWaiting(this, checked);
                    refreshUi();
                });
    }

    private void showLivePreviewStyleDialog() {
        final String[] values = {
                RamblerEnhancementsSettings.LIVE_PREVIEW_STYLE_PILL,
                RamblerEnhancementsSettings.LIVE_PREVIEW_STYLE_DOCKED
        };
        final String[] items = {
                "Floating pill\nRounded bubble floating slightly above the keyboard.",
                "Docked bar\nSlim edge-to-edge caption strip flush on top of the keyboard."
        };
        String current = RamblerEnhancementsSettings.readLivePreviewStyle(this);
        int checked = RamblerEnhancementsSettings.LIVE_PREVIEW_STYLE_DOCKED.equals(current) ? 1 : 0;
        new AlertDialog.Builder(this)
                .setTitle("Live preview style")
                .setSingleChoiceItems(items, checked, (dialog, which) -> {
                    RamblerEnhancementsSettings.writeLivePreviewStyle(this, values[which]);
                    dialog.dismiss();
                    refreshUi();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showLivePreviewLinesDialog() {
        final boolean[] values = {false, true};
        final String[] items = {
                "2 lines\nShows up to two lines. Automatically collapses to 1 line in landscape.",
                "Compact (1 line)\nSingle-line ticker to keep more of the app visible."
        };
        int checked = RamblerEnhancementsSettings.readLivePreviewCompact(this) ? 1 : 0;
        new AlertDialog.Builder(this)
                .setTitle("Live preview height")
                .setSingleChoiceItems(items, checked, (dialog, which) -> {
                    RamblerEnhancementsSettings.writeLivePreviewCompact(this, values[which]);
                    dialog.dismiss();
                    refreshUi();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showLivePreviewLanguageDialog() {
        final String[] values = {
                RamblerEnhancementsSettings.LIVE_PREVIEW_LANG_FAST,
                RamblerEnhancementsSettings.LIVE_PREVIEW_LANG_AUTO
        };
        final String[] items = {
                "Fast (keyboard)\nRecommended. Works best when you speak in your active keyboard language.",
                "Multilingual (slower)\nAuto-detects linked keyboard languages, but multi-recognizer can be noticeably slower to show the first words."
        };
        String current = RamblerEnhancementsSettings.readLivePreviewLanguageMode(this);
        int checked = RamblerEnhancementsSettings.LIVE_PREVIEW_LANG_AUTO.equals(current) ? 1 : 0;
        new AlertDialog.Builder(this)
                .setTitle("Preview language")
                .setSingleChoiceItems(items, checked, (dialog, which) -> {
                    RamblerEnhancementsSettings.writeLivePreviewLanguageMode(this, values[which]);
                    dialog.dismiss();
                    refreshUi();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    // =========================================================================
    // CUSTOM INSTRUCTIONS & APP RULES (with Starter Templates)
    // =========================================================================

    private void buildCustomInstructionsSection() {
        ensureInstalledAppsLoadedAsync();
        String current = RamblerMuseStatsBridge.readCustomInstruction(this).trim();
        List<RamblerCustomInstructionRules.Rule> rules =
                RamblerCustomInstructionRules.readRules(this);
        java.util.Set<String> disabledApps =
                RamblerCustomInstructionRules.readDisabledApps(this);
        Map<String, String> labels = packageLabelCache;

        addSectionHeader(contentContainer, "Default prompt");
        LinearLayout defGroup = RamblerUiKit.createCardGroup(this, false);
        addGroupRow(
                defGroup,
                "default_instruction",
                "Default instruction",
                current.isEmpty()
                        ? "Empty — custom instructions only run in apps matched by a rule below."
                        : current,
                current.isEmpty() ? "Empty" : "Fallback",
                true,
                () -> showDefaultInstructionDialog(current));

        if (!current.isEmpty() && rules.isEmpty()) {
            addGroupRow(
                    defGroup,
                    null,
                    "Use only in selected apps",
                    "Move your current Default instruction into an app rule and pick which apps should use it (clears Default).",
                    "Quick setup",
                    true,
                    () -> withInstalledApps((apps, map) -> RamblerAppRuleDialogs.showAppPickerDialog(
                            this,
                            "Choose apps for your custom instruction",
                            "Your current prompt will only be sent in these apps and cleared as Default.",
                            Collections.<String>emptyList(),
                            apps,
                            picked -> {
                                if (picked.isEmpty()) {
                                    showToast("No apps selected; Default instruction unchanged.");
                                    return;
                                }
                                RamblerCustomInstructionRules.Rule rule =
                                        new RamblerCustomInstructionRules.Rule(
                                                "rule_" + System.currentTimeMillis(),
                                                "Selected apps",
                                                current,
                                                picked,
                                                false);
                                RamblerCustomInstructionRules.upsertRule(this, rule);
                                RamblerMuseStatsBridge.writeCustomInstruction(this, "");
                                showToast("Applied custom instruction to " + picked.size() + " app(s).");
                                refreshUiPreservingScroll();
                            })));
        }
        addGroupToParent(contentContainer, defGroup);

        if (RamblerDynamicConfig.FEATURE_SCRIPT_OUTPUT
                || RamblerDynamicConfig.FEATURE_SCRIPT_POLICY
                || RamblerDynamicConfig.FEATURE_PHONETIC_ENGINE) {
            addSectionHeader(contentContainer, "Rambler output script");
            LinearLayout scriptGroup = RamblerUiKit.createCardGroup(this, false);
            addGroupToggleRow(
                    scriptGroup,
                    "output_script",
                    "Prefer native Indic script",
                    "EXPERIMENTAL",
                    "Very unstable. Native-script output is not guaranteed. Requests scripts "
                            + "like Devanagari for Indic speech and Latin script for English.",
                    RamblerEnhancementsSettings.readPreferNativeIndicScript(this),
                    checked -> {
                        if (!RamblerEnhancementsSettings.writePreferNativeIndicScript(this, checked)) {
                            showToast("Couldn't save the output script preference.");
                            refreshUiPreservingScroll();
                        }
                    });
            if (RamblerDynamicConfig.FEATURE_SCRIPT_POLICY) {
                String policyMode = RamblerEnhancementsSettings.readScriptPolicyMode(this);
                addGroupToggleRow(
                        scriptGroup,
                        "script_policy_native",
                        "Native Indic script preservation",
                        "AUTO",
                        "Keep Hindi and other Indic languages in their native script (Devanagari "
                                + "for Hindi) and keep English words in Latin script. Auto mode "
                                + "already does this when a native Indic language is enabled.",
                        RamblerEnhancementsSettings.SCRIPT_POLICY_NATIVE.equals(policyMode),
                        checked -> {
                            if (!RamblerEnhancementsSettings.writeScriptPolicyMode(
                                    this,
                                    checked
                                            ? RamblerEnhancementsSettings.SCRIPT_POLICY_NATIVE
                                            : RamblerEnhancementsSettings.SCRIPT_POLICY_AUTO)) {
                                showToast("Couldn't save the script policy.");
                                refreshUiPreservingScroll();
                            }
                        });
                addGroupToggleRow(
                        scriptGroup,
                        "script_policy_hinglish",
                        "Romanized Hinglish output",
                        "",
                        "Transcribe Hindi and other Indic speech in Romanized Latin script "
                                + "(Hinglish) instead of native scripts.",
                        RamblerEnhancementsSettings.SCRIPT_POLICY_HINGLISH.equals(policyMode),
                        checked -> {
                            if (!RamblerEnhancementsSettings.writeScriptPolicyMode(
                                    this,
                                    checked
                                            ? RamblerEnhancementsSettings.SCRIPT_POLICY_HINGLISH
                                            : RamblerEnhancementsSettings.SCRIPT_POLICY_AUTO)) {
                                showToast("Couldn't save the script policy.");
                                refreshUiPreservingScroll();
                            }
                        });
                addGroupToggleRow(
                        scriptGroup,
                        "script_policy_english",
                        "English / Latin only output",
                        "",
                        "Keep all output in English/ASCII Latin script and phonetically "
                                + "Romanize any Indic words. Never emits Devanagari or other "
                                + "Indic Unicode script.",
                        RamblerEnhancementsSettings.SCRIPT_POLICY_ENGLISH.equals(policyMode),
                        checked -> {
                            if (!RamblerEnhancementsSettings.writeScriptPolicyMode(
                                    this,
                                    checked
                                            ? RamblerEnhancementsSettings.SCRIPT_POLICY_ENGLISH
                                            : RamblerEnhancementsSettings.SCRIPT_POLICY_AUTO)) {
                                showToast("Couldn't save the script policy.");
                                refreshUiPreservingScroll();
                            }
                        });
                addGroupToggleRow(
                        scriptGroup,
                        "script_policy_off",
                        "Disable script policy",
                        "",
                        "Leave Gboard's stock Hinglish override rule unchanged.",
                        RamblerEnhancementsSettings.SCRIPT_POLICY_OFF.equals(policyMode),
                        checked -> {
                            if (!RamblerEnhancementsSettings.writeScriptPolicyMode(
                                    this,
                                    checked
                                            ? RamblerEnhancementsSettings.SCRIPT_POLICY_OFF
                                            : RamblerEnhancementsSettings.SCRIPT_POLICY_AUTO)) {
                                showToast("Couldn't save the script policy.");
                                refreshUiPreservingScroll();
                            }
                        });
            }
            if (RamblerDynamicConfig.FEATURE_PHONETIC_ENGINE) {
                addGroupToggleRow(
                        scriptGroup,
                        "phonetic_engine_enabled",
                        "Phonetic & multilingual engine",
                        "",
                        "Normalize Devanagari and mixed Hindi/English text (Unicode NFC) after "
                                + "dictation. Applies to committed dictation text and skips "
                                + "password and incognito fields.",
                        RamblerEnhancementsSettings.readPhoneticEngineEnabled(this),
                        checked -> {
                            if (!RamblerEnhancementsSettings.writePhoneticEngineEnabled(this, checked)) {
                                showToast("Couldn't save the phonetic engine preference.");
                                refreshUiPreservingScroll();
                            }
                        });
                addGroupToggleRow(
                        scriptGroup,
                        "phonetic_hinglish_to_devanagari",
                        "Hinglish → Devanagari",
                        "",
                        "Transliterate Romanized Hindi (Hinglish) words into Devanagari while "
                                + "keeping common English words, URLs, emails, #hashtags and "
                                + "@handles in Latin script.",
                        RamblerEnhancementsSettings.readPhoneticHinglishToDevanagari(this),
                        checked -> {
                            if (!RamblerEnhancementsSettings.writePhoneticHinglishToDevanagari(
                                    this, checked)) {
                                showToast("Couldn't save the phonetic engine preference.");
                                refreshUiPreservingScroll();
                            }
                        });
                addGroupToggleRow(
                        scriptGroup,
                        "phonetic_devanagari_to_hinglish",
                        "Devanagari → Hinglish",
                        "",
                        "Romanize Devanagari words into Latin Hinglish.",
                        RamblerEnhancementsSettings.readPhoneticDevanagariToHinglish(this),
                        checked -> {
                            if (!RamblerEnhancementsSettings.writePhoneticDevanagariToHinglish(
                                    this, checked)) {
                                showToast("Couldn't save the phonetic engine preference.");
                                refreshUiPreservingScroll();
                            }
                        });
                addGroupToggleRow(
                        scriptGroup,
                        "phonetic_devanagari_digits",
                        "Devanagari digits",
                        "",
                        "Convert numbers in Devanagari text to Devanagari numerals (०-९).",
                        RamblerEnhancementsSettings.readPhoneticDevanagariDigits(this),
                        checked -> {
                            if (!RamblerEnhancementsSettings.writePhoneticDevanagariDigits(
                                    this, checked)) {
                                showToast("Couldn't save the phonetic engine preference.");
                                refreshUiPreservingScroll();
                            }
                        });
            }
            addGroupToParent(contentContainer, scriptGroup);
        }

        addSectionHeader(contentContainer, "Per-app rules & behavior overrides");
        LinearLayout appRulesGroup = RamblerUiKit.createCardGroup(this, false);
        for (RamblerCustomInstructionRules.Rule rule : rules) {
            String appSummary = RamblerCustomInstructionRules.formatPackageList(
                    rule.packages, labels, 4);
            String promptPreview = rule.instruction.isEmpty()
                    ? "(Behavior overrides only)"
                    : (rule.instruction.length() > 96
                            ? rule.instruction.substring(0, 96) + "…"
                            : rule.instruction);
            String modeTag = rule.combineWithDefault ? " · +Default" : "";
            String overrideBadges = rule.formatBehaviorOverrideBadges();
            StringBuilder summaryBuilder = new StringBuilder(appSummary).append(modeTag);
            if (!overrideBadges.isEmpty()) {
                summaryBuilder.append('\n').append(overrideBadges);
            }
            summaryBuilder.append('\n').append(promptPreview);
            addGroupRow(
                    appRulesGroup,
                    null,
                    rule.displayName(),
                    summaryBuilder.toString(),
                    rule.packages.size() + (rule.packages.size() == 1 ? " app" : " apps"),
                    true,
                    () -> withInstalledApps((apps, map) -> RamblerAppRuleDialogs.showRuleEditorDialog(
                            this,
                            rule,
                            null,
                            null,
                            apps,
                            map,
                            updated -> {
                                RamblerCustomInstructionRules.upsertRule(this, updated);
                                showToast("Saved \"" + updated.displayName() + "\".");
                                refreshUiPreservingScroll();
                            },
                            () -> showConfirmDialog(
                                    "Delete \"" + rule.displayName() + "\"?",
                                    "Apps in this rule will fall back to your Default instruction.",
                                    () -> {
                                        RamblerCustomInstructionRules.deleteRule(this, rule.id);
                                        showToast("Deleted rule.");
                                        refreshUiPreservingScroll();
                                    }))));
        }

        addGroupRow(
                appRulesGroup,
                "app_rules",
                "+ Add app rule",
                "Create a named custom instruction and/or behavior overrides for one or more apps.",
                "Add",
                true,
                () -> withInstalledApps((apps, map) -> RamblerAppRuleDialogs.showRuleEditorDialog(
                        this,
                        null,
                        "",
                        "",
                        apps,
                        map,
                        created -> {
                            RamblerCustomInstructionRules.upsertRule(this, created);
                            showToast("Added \"" + created.displayName() + "\".");
                            refreshUiPreservingScroll();
                        },
                        null)));
        addGroupToParent(contentContainer, appRulesGroup);

        addSectionHeader(contentContainer, "Per-language rules (by keyboard locale)");
        LinearLayout localeGroup = RamblerUiKit.createCardGroup(this, false);
        List<RamblerCustomInstructionRules.LocaleRule> localeRules =
                RamblerCustomInstructionRules.readLocaleRules(this);
        for (RamblerCustomInstructionRules.LocaleRule localeRule : localeRules) {
            String preview = localeRule.instruction.length() > 96
                    ? localeRule.instruction.substring(0, 96) + "…"
                    : localeRule.instruction;
            String title = localeRule.displayLabel().equalsIgnoreCase(localeRule.localeTag)
                    ? localeRule.localeTag
                    : (localeRule.displayLabel() + " (" + localeRule.localeTag + ")");
            addGroupRow(
                    localeGroup,
                    null,
                    title,
                    preview,
                    localeRule.enabled ? localeRule.localeTag : "Paused",
                    true,
                    () -> RamblerAppRuleDialogs.showLocaleRuleEditorDialog(
                            this,
                            localeRule,
                            updated -> {
                                RamblerCustomInstructionRules.upsertLocaleRule(
                                        this, updated, localeRule.localeTag);
                                showToast("Saved \"" + updated.localeTag + "\" language rule.");
                                refreshUiPreservingScroll();
                            },
                            () -> showConfirmDialog(
                                    "Delete \"" + title + "\" rule?",
                                    "Rambler will stop applying this per-language instruction.",
                                    () -> {
                                        RamblerCustomInstructionRules.deleteLocaleRule(
                                                this, localeRule.localeTag);
                                        showToast("Deleted language rule.");
                                        refreshUiPreservingScroll();
                                    })));
        }
        addGroupRow(
                localeGroup,
                "locale_rules",
                "+ Add language rule",
                "Apply automatic tone, spelling, or formatting instructions whenever you switch keyboard languages (e.g. en-gb, es, de, ja). Stacks with Default and app rules.",
                localeRules.isEmpty()
                        ? "Add"
                        : (localeRules.size() + " saved"),
                true,
                () -> RamblerAppRuleDialogs.showLocaleRuleEditorDialog(
                        this,
                        null,
                        created -> {
                            RamblerCustomInstructionRules.upsertLocaleRule(this, created, null);
                            showToast("Added \"" + created.localeTag + "\" language rule.");
                            refreshUiPreservingScroll();
                        },
                        null));
        addGroupToParent(contentContainer, localeGroup);

        addSectionHeader(contentContainer, "Exclusions");
        LinearLayout exclGroup = RamblerUiKit.createCardGroup(this, false);
        addGroupRow(
                exclGroup,
                "disabled_apps",
                "Disabled apps",
                disabledApps.isEmpty()
                        ? "Never send any custom instructions in chosen apps (overrides Default and all rules)."
                        : RamblerCustomInstructionRules.formatPackageList(disabledApps, labels, 5),
                disabledApps.isEmpty() ? "0 apps" : (disabledApps.size()
                        + (disabledApps.size() == 1 ? " app" : " apps")),
                true,
                () -> withInstalledApps((apps, map) -> RamblerAppRuleDialogs.showAppPickerDialog(
                        this,
                        "Disabled apps",
                        "Custom instructions will never be sent in these apps.",
                        disabledApps,
                        apps,
                        picked -> {
                            RamblerCustomInstructionRules.writeDisabledApps(this, picked);
                            showToast(picked.isEmpty()
                                    ? "Cleared disabled apps."
                                    : "Disabled custom instructions in " + picked.size() + " app(s).");
                            refreshUiPreservingScroll();
                        })));
        addGroupToParent(contentContainer, exclGroup);
    }

    private void showDefaultInstructionDialog(String current) {
        ScrollView scroll = new ScrollView(this);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(20), dp(12), dp(20), dp(6));
        scroll.addView(container, matchWrap());

        EditText input = new EditText(this);
        input.setHint("Applied in apps without a matching rule. Leave blank to only use app rules.");
        input.setText(current == null ? "" : current);
        input.setSelection(input.getText().length());
        input.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setMinLines(3);
        input.setMaxLines(8);
        container.addView(input, matchWrap());

        List<RamblerUiKit.TemplateChip> templates = new ArrayList<RamblerUiKit.TemplateChip>();
        templates.add(new RamblerUiKit.TemplateChip(
                "Clean & concise",
                "Remove filler words, fix grammar, and keep phrasing clear and concise without changing my meaning."));
        templates.add(new RamblerUiKit.TemplateChip(
                "Casual chat",
                "Use relaxed, natural conversational phrasing. Skip unnecessary formality and avoid trailing periods on short replies."));
        templates.add(new RamblerUiKit.TemplateChip(
                "Professional email",
                "Write in polished, polite professional prose with clear paragraph breaks and proper punctuation."));
        templates.add(new RamblerUiKit.TemplateChip(
                "Bullet notes",
                "Format ideas as concise, scannable bullet points with clear action items."));
        templates.add(new RamblerUiKit.TemplateChip(
                "British English",
                "Use British English spelling (colour, organise, realise) and natural UK phrasing."));
        final boolean[] syncingDefaultTemplate = {false};
        RamblerUiKit.TemplateChipStrip defaultStrip = RamblerUiKit.addStarterTemplateStrip(
                this,
                container,
                "Starter templates",
                templates,
                chip -> {
                    syncingDefaultTemplate[0] = true;
                    try {
                        input.setText(chip.value);
                        input.setSelection(chip.value.length());
                    } finally {
                        syncingDefaultTemplate[0] = false;
                    }
                });
        Runnable syncDefaultStrip = () -> {
            String cur = input.getText() == null ? "" : input.getText().toString().trim();
            for (RamblerUiKit.TemplateChip template : templates) {
                if (cur.equals(template.value)) {
                    defaultStrip.setSelectedLabel(template.label);
                    return;
                }
            }
            defaultStrip.clearSelection();
        };
        syncDefaultStrip.run();
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!syncingDefaultTemplate[0]) {
                    syncDefaultStrip.run();
                }
            }
        });

        new AlertDialog.Builder(this)
                .setTitle("Default custom instruction")
                .setView(scroll)
                .setPositiveButton("Save", (ignored, which) -> {
                    String value = input.getText() == null ? "" : input.getText().toString();
                    boolean ok = RamblerMuseStatsBridge.writeCustomInstruction(this, value);
                    showToast(ok
                            ? (value.trim().isEmpty()
                                    ? "Default instruction cleared."
                                    : "Default instruction saved.")
                            : "Could not save custom instructions.");
                    refreshUiPreservingScroll();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // =========================================================================
    // DICTATION & RELIABILITY (No-Flicker In-Place Toggles + Inline 1-Tap Chips)
    // =========================================================================

    private void buildDictationBehaviorSection() {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);

        // Group 1: Dictation behavior (all in-place toggles)
        addSectionHeader(contentContainer, "Dictation behavior");
        LinearLayout behaviorGroup = RamblerUiKit.createCardGroup(this, false);
        if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
            addGroupToggleRow(
                    behaviorGroup,
                    "append_only",
                    "Append-only dictation",
                    null,
                    "Insert new speech purely at the cursor (with clean spacing) instead of rewriting earlier words. Selecting text still edits normally.",
                    RamblerEnhancementsSettings.readAppendOnly(this),
                    checked -> RamblerEnhancementsSettings.writeAppendOnly(this, checked));
            addGroupToggleRow(
                    behaviorGroup,
                    "cursor_editing",
                    "Cursor-aware editing",
                    null,
                    "Send text after the cursor too and enable selected-text-only spoken edits.",
                    RamblerEnhancementsSettings.readCursorEditingEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeCursorEditingEnabled(this, checked));
            addGroupToggleRow(
                    behaviorGroup,
                    "smart_cursor",
                    "Smart cursor after edit",
                    null,
                    "After mid-text edits, place the cursor right after the changed words instead of jumping to the end (Gboard 18.8+).",
                    RamblerEnhancementsSettings.readSmartCursorAfterEditEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeSmartCursorAfterEditEnabled(this, checked));
            addGroupToggleRow(
                    behaviorGroup,
                    "reselect_after_edit",
                    "Re-select after edit",
                    null,
                    "Keep edited text highlighted for chained voice edits (off by default so follow-up dictations append cleanly).",
                    RamblerEnhancementsSettings.readReselectAfterEditEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeReselectAfterEditEnabled(this, checked));
        }
        if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            addGroupToggleRow(
                    behaviorGroup,
                    "keep_transcript_undo",
                    "Keep transcript on undo",
                    null,
                    "Let Undo toggle back and forth between \"Full transcript\" and \"Cleaned up\" instead of clearing after one revert.",
                    RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(this),
                    checked -> RamblerEnhancementsSettings.writePreserveTranscriptOnUndoEnabled(
                            this, checked));
        }
        if (RamblerDynamicConfig.FEATURE_APP_CONTEXT) {
            addGroupToggleRow(
                    behaviorGroup,
                    "app_context",
                    "App context",
                    null,
                    "Share the active app name, input type, and field hint so Rambler adapts tone and formatting.",
                    RamblerEnhancementsSettings.readAppContextEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeAppContextEnabled(this, checked));
        }
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            addGroupToggleRow(
                    behaviorGroup,
                    "strip_trailing_period",
                    "Strip trailing period",
                    null,
                    "Remove the final period on casual dictations while keeping ellipses (…) and abbreviations (e.g., Dr.). Can also be overridden per app.",
                    RamblerEnhancementsSettings.readStripTrailingPeriod(this),
                    checked -> RamblerEnhancementsSettings.writeStripTrailingPeriod(this, checked));
            if (RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON) {
                addGroupToggleRow(
                        behaviorGroup,
                        "minimize_keyboard_button",
                        "Minimize keyboard button on Rambler bar",
                        null,
                        "Show Gboard's downward arrow on the left of the Rambler bar to collapse the keyboard into a compact voice bar while keeping dictation active.",
                        RamblerEnhancementsSettings.readMinimizeKeyboardButtonEnabled(this),
                        checked -> RamblerEnhancementsSettings.writeMinimizeKeyboardButtonEnabled(
                                this, checked));
            }
            if (RamblerDynamicConfig.FEATURE_ROTATION_GRACE) {
                addGroupToggleRow(
                        behaviorGroup,
                        "survive_screen_rotation",
                        "Survive screen rotation",
                        null,
                        "Give active dictation up to 2.5 seconds to reconnect when the keyboard detaches.",
                        RamblerEnhancementsSettings.readSurviveScreenRotation(this),
                        checked -> RamblerEnhancementsSettings.writeSurviveScreenRotation(this, checked));
                addGroupToggleRow(
                        behaviorGroup,
                        "rescue_detached_transcript",
                        "Rescue detached transcript to clipboard",
                        null,
                        "With Survive screen rotation enabled, copy the finalized transcript if the original text field stays detached.",
                        RamblerEnhancementsSettings.readRescueDetachedTranscript(this),
                        checked -> RamblerEnhancementsSettings.writeRescueDetachedTranscript(this, checked));
            }
        }
        if (RamblerDynamicConfig.FEATURE_UNLIMITED_UNDO) {
            addGroupToggleRow(
                    behaviorGroup,
                    "unlimited_undo",
                    "Unlimited undo history",
                    null,
                    "Remove Gboard's Undo stack chunk-count and 65,536-character eviction caps so long typing or dictation sessions stay undoable.",
                    RamblerEnhancementsSettings.readUnlimitedUndoEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeUnlimitedUndoEnabled(this, checked));
            addGroupToggleRow(
                    behaviorGroup,
                    "proactive_undo",
                    "Proactive undo",
                    null,
                    "Enable Gboard's hidden proactive undo flags (chunk fusion, larger undo chunk budget, and undo handling for autocorrect).",
                    RamblerEnhancementsSettings.readProactiveUndoEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeProactiveUndoEnabled(this, checked));
        }
        if (RamblerDynamicConfig.FEATURE_HINGLISH_LAYOUT) {
            addGroupToggleRow(
                    behaviorGroup,
                    "hinglish_zwnj_key",
                    "Show Hindi ZWNJ/ZWJ key",
                    null,
                    "The optional Hinglish Devanagari keyboard hides Gboard's stock Hindi ZWNJ/ZWJ key (slot A06) by default. Enable to restore it on Hindi and Hinglish layouts.",
                    RamblerEnhancementsSettings.readHinglishZwnjKeyEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeHinglishZwnjKeyEnabled(this, checked));
        }
        if (RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO) {
            addGroupToggleRow(
                    behaviorGroup,
                    "row_swipe_undo",
                    "Row swipe undo & redo",
                    null,
                    "Swipe left or right on the 2nd (A-L) and 3rd (Z-M) keyboard rows to undo or redo via Gboard's native Undo engine, with editor fallback.",
                    RamblerEnhancementsSettings.readRowSwipeUndoEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeRowSwipeUndoEnabled(this, checked));
            addGroupToggleRow(
                    behaviorGroup,
                    "row_swipe_delete_word",
                    "Swipe delete previous word",
                    null,
                    "In Row swipe mode, swiping left deletes the previous word (Flexboard style) and swiping right restores it instead of undo/redo.",
                    RamblerEnhancementsSettings.ROW_SWIPE_MODE_DELETE_WORD.equals(
                            RamblerEnhancementsSettings.readRowSwipeUndoMode(this)),
                    checked -> RamblerEnhancementsSettings.writeRowSwipeUndoMode(
                            this,
                            checked
                                    ? RamblerEnhancementsSettings.ROW_SWIPE_MODE_DELETE_WORD
                                    : RamblerEnhancementsSettings.ROW_SWIPE_MODE_UNDO_REDO));
            addGroupToggleRow(
                    behaviorGroup,
                    "row_swipe_third_row",
                    "Enable swipe on 3rd (Z-M) row",
                    null,
                    "When off, row swipe gestures only run on the 2nd (A-L) keyboard row.",
                    !RamblerEnhancementsSettings.ROW_SWIPE_ROWS_SECOND_ONLY.equals(
                            RamblerEnhancementsSettings.readRowSwipeUndoRows(this)),
                    checked -> RamblerEnhancementsSettings.writeRowSwipeUndoRows(
                            this,
                            checked
                                    ? RamblerEnhancementsSettings.ROW_SWIPE_ROWS_BOTH
                                    : RamblerEnhancementsSettings.ROW_SWIPE_ROWS_SECOND_ONLY));
        }
        if (behaviorGroup.getChildCount() > 0) {
            addGroupToParent(contentContainer, behaviorGroup);
        }

        // Group 2: Dictation feedback (haptics + sounds with smooth in-place inline chips!)
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            addSectionHeader(contentContainer, "Dictation feedback");
            LinearLayout feedbackGroup = RamblerUiKit.createCardGroup(this, true);

            addGroupToggleRow(
                    feedbackGroup,
                    "dictation_haptics",
                    "Dictation haptics",
                    null,
                    "Feel crisp tactile cues when Rambler starts, stops, cancels, or finishes with no text (works even when system Touch feedback is off).",
                    RamblerEnhancementsSettings.readDictationHapticsEnabled(this),
                    checked -> {
                        RamblerEnhancementsSettings.writeDictationHapticsEnabled(this, checked);
                        if (checked) {
                            RamblerDictationHaptics.playListeningCue(this, true);
                        }
                    });

            boolean soundsOn = RamblerEnhancementsSettings.readDictationSoundsEnabled(this);
            final View[] soundChildren = new View[3];

            addGroupToggleRow(
                    feedbackGroup,
                    "dictation_sounds",
                    "Dictation sounds",
                    null,
                    "Replace Gboard's stock mic beep with custom Start & Commit cues (turn off to keep Gboard's original sound; silent on stop or empty results).",
                    soundsOn,
                    checked -> {
                        RamblerEnhancementsSettings.writeDictationSoundsEnabled(this, checked);
                        int vis = checked ? View.VISIBLE : View.GONE;
                        for (View child : soundChildren) {
                            if (child != null) {
                                child.setVisibility(vis);
                            }
                        }
                        RamblerUiKit.updateGroupCorners(this, feedbackGroup);
                        if (checked) {
                            String style = RamblerEnhancementsSettings.readDictationSoundsStyle(this);
                            String volume = RamblerEnhancementsSettings.readDictationSoundsVolume(this);
                            boolean audible = RamblerDictationSounds.previewCue(
                                    this, style, volume, RamblerDictationSounds.Cue.START);
                            if (!audible) {
                                showToast("Phone is on Silent/Vibrate — turn up volume or connect earbuds to hear cues.");
                            }
                        } else {
                            RamblerDictationSounds.cancelAudition();
                        }
                    });

            // Child 1: Inline Sound style 1-tap chips + ▶ Commit preview pill
            LinearLayout soundStyleCard = buildSoundStyleChipCard(pal);
            soundStyleCard.setVisibility(soundsOn ? View.VISIBLE : View.GONE);
            registerRowKey("sound_style", soundStyleCard);
            feedbackGroup.addView(soundStyleCard, matchWrap());
            soundChildren[0] = soundStyleCard;

            // Child 2: Inline Sound volume 1-tap chips (Subtle | Balanced | Crisp)
            LinearLayout soundVolumeCard = buildSoundVolumeChipCard(pal);
            soundVolumeCard.setVisibility(soundsOn ? View.VISIBLE : View.GONE);
            registerRowKey("sound_volume", soundVolumeCard);
            feedbackGroup.addView(soundVolumeCard, matchWrap());
            soundChildren[1] = soundVolumeCard;

            // Child 3: Headphones & earbuds only toggle
            LinearLayout headphonesCard = addGroupToggleRow(
                    feedbackGroup,
                    "headphones_only",
                    "Headphones & earbuds only",
                    null,
                    "Only play dictation sounds over wired or Bluetooth headphones/earbuds (keeps phone speaker silent).",
                    RamblerEnhancementsSettings.readDictationSoundsHeadphonesOnly(this),
                    checked -> RamblerEnhancementsSettings.writeDictationSoundsHeadphonesOnly(
                            this, checked));
            headphonesCard.setVisibility(soundsOn ? View.VISIBLE : View.GONE);
            soundChildren[2] = headphonesCard;

            addGroupToParent(contentContainer, feedbackGroup);

            // Group 3: Session & reliability
            addSectionHeader(contentContainer, "Session & reliability");
            LinearLayout sessionGroup = RamblerUiKit.createCardGroup(this, false);
            addGroupToggleRow(
                    sessionGroup,
                    "auto_parallel_retry",
                    "Auto parallel retry (flaky networks)",
                    null,
                    "Buffer PCM audio locally and silently retry dictation in parallel when Wi-Fi or 5G drops instead of failing.",
                    RamblerEnhancementsSettings.readAutoParallelRetryEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeAutoParallelRetryEnabled(
                            this, checked));

            final int[] maxSecRef = {RamblerEnhancementsSettings.readMaxSessionSeconds(this)};
            final RowHandle[] durationRowRef = {null};
            durationRowRef[0] = addGroupRow(
                    sessionGroup,
                    "max_duration",
                    "Max dictation duration",
                    "Override Rambler's session timeout so long voice dumps aren't cut off early ("
                            + RamblerTextPipeline.formatDurationLabel(maxSecRef[0]) + ").",
                    RamblerTextPipeline.formatDurationBadge(maxSecRef[0]),
                    true,
                    () -> RamblerProductivityDialogs.showSessionDurationDialog(
                            this,
                            maxSecRef[0],
                            chosen -> {
                                RamblerEnhancementsSettings.writeMaxSessionSeconds(this, chosen);
                                maxSecRef[0] = chosen;
                                durationRowRef[0].summaryView.setText(
                                        "Override Rambler's session timeout so long voice dumps aren't cut off early ("
                                                + RamblerTextPipeline.formatDurationLabel(chosen) + ").");
                                durationRowRef[0].badgeView.setText(
                                        RamblerTextPipeline.formatDurationBadge(chosen));
                                showToast("Max dictation duration: "
                                        + RamblerTextPipeline.formatDurationLabel(chosen));
                            }));
            addGroupToParent(contentContainer, sessionGroup);
        }

        // Group 4: Quick access (Toolbar button + Spacebar with smooth inline mode chips!)
        addSectionHeader(contentContainer, "Quick access");
        LinearLayout quickGroup = RamblerUiKit.createCardGroup(this, true);
        addGroupToggleRow(
                quickGroup,
                "toolbar_button",
                "Toolbar quick-access button",
                null,
                "Adds a draggable \"Rambler\" button in Gboard's 4-dots toolbar menu so you can pin it to the top bar for 1-tap access.",
                RamblerEnhancementsSettings.readToolbarButtonEnabled(this),
                checked -> {
                    RamblerEnhancementsSettings.writeToolbarButtonEnabled(this, checked);
                    RamblerToolbarAccessPoint.refreshRegisteredControllers(this);
                });

        boolean spacebarEnabled =
                RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(this);
        final View[] spacebarModeCardRef = {null};
        addGroupToggleRow(
                quickGroup,
                "spacebar_long_press",
                "Long-press spacebar for Rambler",
                null,
                "Hold the spacebar stationary to trigger Rambler right under your thumb (sliding on the spacebar still moves the cursor; use the bottom-right keyboard button to switch keyboards).",
                spacebarEnabled,
                checked -> {
                    RamblerEnhancementsSettings.writeSpacebarLongPressRamblerEnabled(this, checked);
                    if (spacebarModeCardRef[0] != null) {
                        spacebarModeCardRef[0].setVisibility(checked ? View.VISIBLE : View.GONE);
                        RamblerUiKit.updateGroupCorners(this, quickGroup);
                    }
                });

        LinearLayout spacebarModeCard = buildSpacebarModeChipCard(pal);
        spacebarModeCard.setVisibility(spacebarEnabled ? View.VISIBLE : View.GONE);
        registerRowKey("spacebar_mode", spacebarModeCard);
        quickGroup.addView(spacebarModeCard, matchWrap());
        spacebarModeCardRef[0] = spacebarModeCard;

        addGroupToParent(contentContainer, quickGroup);
    }

    private LinearLayout buildSoundStyleChipCard(RamblerWaveformDialogs.Palette pal) {
        String currentStyle = RamblerEnhancementsSettings.readDictationSoundsStyle(this);
        LinearLayout card = new LinearLayout(this);
        card.setTag("sound_style_chip_card");
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(13), dp(16), dp(14));

        LinearLayout topLine = new LinearLayout(this);
        topLine.setOrientation(LinearLayout.HORIZONTAL);
        topLine.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = new TextView(this);
        titleView.setText("Sound style");
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(pal.primary);
        topLine.addView(titleView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView commitPreviewBtn = RamblerUiKit.createPillButton(
                this,
                "\u25B6 Commit",
                true,
                pal,
                () -> {
                    String style = RamblerEnhancementsSettings.readDictationSoundsStyle(this);
                    String volume = RamblerEnhancementsSettings.readDictationSoundsVolume(this);
                    boolean audible = RamblerDictationSounds.previewCue(
                            this, style, volume, RamblerDictationSounds.Cue.DONE);
                    if (!audible) {
                        showToast("Phone is on Silent/Vibrate — turn up volume or connect earbuds to audition.");
                    }
                });
        commitPreviewBtn.setTag("sound_style_commit_preview");
        commitPreviewBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        commitPreviewBtn.setPadding(dp(12), dp(6), dp(12), dp(6));
        commitPreviewBtn.setMinimumHeight(dp(36));
        topLine.addView(commitPreviewBtn);
        card.addView(topLine, matchWrap());

        TextView descView = new TextView(this);
        descView.setText(RamblerDictationSounds.describeStyle(currentStyle));
        descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        descView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams descLp = matchWrap();
        descLp.topMargin = dp(3);
        descLp.bottomMargin = dp(10);
        card.addView(descView, descLp);

        String[] labels = new String[SOUND_STYLE_VALUES.length];
        for (int i = 0; i < SOUND_STYLE_VALUES.length; i++) {
            labels[i] = RamblerDictationSounds.displayStyleName(SOUND_STYLE_VALUES[i]);
        }
        RamblerUiKit.InlineChipGroup chips = RamblerUiKit.createInlineChoiceChips(
                this,
                SOUND_STYLE_VALUES,
                labels,
                null,
                currentStyle,
                chosen -> {
                    RamblerEnhancementsSettings.writeDictationSoundsStyle(this, chosen);
                    descView.setText(RamblerDictationSounds.describeStyle(chosen));
                    String volume = RamblerEnhancementsSettings.readDictationSoundsVolume(this);
                    boolean audible = RamblerDictationSounds.previewCue(
                            this, chosen, volume, RamblerDictationSounds.Cue.START);
                    if (!audible) {
                        showToast("Phone is on Silent/Vibrate — turn up volume or connect earbuds to audition.");
                    }
                });
        chips.view.setTag("sound_style_chips");
        card.addView(chips.view, matchWrap());
        return card;
    }

    private LinearLayout buildSoundVolumeChipCard(RamblerWaveformDialogs.Palette pal) {
        String currentVolume = RamblerEnhancementsSettings.readDictationSoundsVolume(this);
        LinearLayout card = new LinearLayout(this);
        card.setTag("sound_volume_chip_card");
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(13), dp(16), dp(14));

        TextView titleView = new TextView(this);
        titleView.setText("Sound volume");
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(pal.primary);
        card.addView(titleView, matchWrap());

        TextView descView = new TextView(this);
        descView.setText(describeSoundVolume(currentVolume));
        descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        descView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams descLp = matchWrap();
        descLp.topMargin = dp(3);
        descLp.bottomMargin = dp(10);
        card.addView(descView, descLp);

        RamblerUiKit.InlineChipGroup chips = RamblerUiKit.createInlineChoiceChips(
                this,
                SOUND_VOLUME_VALUES,
                SOUND_VOLUME_CHIP_LABELS,
                null,
                currentVolume,
                chosen -> {
                    RamblerEnhancementsSettings.writeDictationSoundsVolume(this, chosen);
                    descView.setText(describeSoundVolume(chosen));
                    String style = RamblerEnhancementsSettings.readDictationSoundsStyle(this);
                    boolean audible = RamblerDictationSounds.previewCue(
                            this, style, chosen, RamblerDictationSounds.Cue.START);
                    if (!audible) {
                        showToast("Phone is on Silent/Vibrate — turn up volume or connect earbuds to audition.");
                    }
                });
        chips.view.setTag("sound_volume_chips");
        card.addView(chips.view, matchWrap());
        return card;
    }

    private LinearLayout buildSpacebarModeChipCard(RamblerWaveformDialogs.Palette pal) {
        String currentMode = RamblerEnhancementsSettings.readSpacebarLongPressMode(this);
        LinearLayout card = new LinearLayout(this);
        card.setTag("spacebar_mode_chip_card");
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(13), dp(16), dp(14));

        TextView titleView = new TextView(this);
        titleView.setText("Spacebar trigger mode");
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(pal.primary);
        card.addView(titleView, matchWrap());

        TextView descView = new TextView(this);
        descView.setText(describeSpacebarMode(currentMode));
        descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        descView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams descLp = matchWrap();
        descLp.topMargin = dp(3);
        descLp.bottomMargin = dp(10);
        card.addView(descView, descLp);

        RamblerUiKit.InlineChipGroup chips = RamblerUiKit.createInlineChoiceChips(
                this,
                SPACEBAR_MODE_VALUES,
                SPACEBAR_MODE_CHIP_LABELS,
                null,
                currentMode,
                chosen -> {
                    RamblerEnhancementsSettings.writeSpacebarLongPressMode(this, chosen);
                    descView.setText(describeSpacebarMode(chosen));
                });
        chips.view.setTag("spacebar_mode_chips");
        card.addView(chips.view, matchWrap());
        return card;
    }

    private static String describeSoundVolume(String volume) {
        String normalized = RamblerEnhancementsSettings.normalizeDictationSoundsVolume(volume);
        if (RamblerEnhancementsSettings.SOUND_VOLUME_LOUD.equals(normalized)) {
            return "Crisp cue level for noisy environments.";
        }
        if (RamblerEnhancementsSettings.SOUND_VOLUME_MEDIUM.equals(normalized)) {
            return "Balanced everyday volume for walking or desk use.";
        }
        return "Subtle background feedback for quiet rooms and earbuds.";
    }

    // =========================================================================
    // PRODUCTIVITY (In-Place Dependent Rows + M3 Expressive Groups)
    // =========================================================================

    private void buildProductivitySection() {
        ensureInstalledAppsLoadedAsync();

        // Group 1: Hands-free voice actions
        addSectionHeader(contentContainer, "Hands-free voice actions");
        LinearLayout actionsGroup = RamblerUiKit.createCardGroup(this, true);

        boolean sendOn = RamblerEnhancementsSettings.readVoiceSendEnabled(this);
        final String[] sendTriggersRef = {RamblerEnhancementsSettings.readVoiceSendTriggers(this)};
        final RowHandle[] sendTriggerRowRef = {null};
        addGroupToggleRow(
                actionsGroup,
                "voice_send",
                "Voice send suffix",
                null,
                "Say a trigger phrase at the end of a dictation (e.g. \"pls send the link, hit send\") to strip it, insert the message, and tap Send automatically. Only fires in fields with a Send button.",
                sendOn,
                checked -> {
                    RamblerEnhancementsSettings.writeVoiceSendEnabled(this, checked);
                    if (sendTriggerRowRef[0] != null) {
                        sendTriggerRowRef[0].card.setVisibility(checked ? View.VISIBLE : View.GONE);
                        RamblerUiKit.updateGroupCorners(this, actionsGroup);
                    }
                });
        sendTriggerRowRef[0] = addGroupRow(
                actionsGroup,
                null,
                "Send trigger phrases",
                sendTriggersRef[0].isEmpty()
                        ? "No triggers configured (comma-separated)."
                        : sendTriggersRef[0],
                "Edit",
                true,
                () -> showTextInputDialog(
                        "Voice send triggers",
                        "Comma-separated end phrases (e.g. hit send, send it)",
                        sendTriggersRef[0],
                        val -> {
                            RamblerEnhancementsSettings.writeVoiceSendTriggers(this, val);
                            sendTriggersRef[0] = RamblerEnhancementsSettings.readVoiceSendTriggers(this);
                            sendTriggerRowRef[0].summaryView.setText(sendTriggersRef[0].isEmpty()
                                    ? "No triggers configured (comma-separated)."
                                    : sendTriggersRef[0]);
                            showToast("Saved send triggers.");
                        }));
        sendTriggerRowRef[0].card.setVisibility(sendOn ? View.VISIBLE : View.GONE);

        boolean searchOn = RamblerEnhancementsSettings.readVoiceSearchEnabled(this);
        final String[] searchTriggersRef = {RamblerEnhancementsSettings.readVoiceSearchTriggers(this)};
        final RowHandle[] searchTriggerRowRef = {null};
        addGroupToggleRow(
                actionsGroup,
                "voice_search",
                "Voice search suffix",
                null,
                "Say a trigger phrase at the end of a query (e.g. \"weather in tokyo, hit search\") to submit automatically in Search fields.",
                searchOn,
                checked -> {
                    RamblerEnhancementsSettings.writeVoiceSearchEnabled(this, checked);
                    if (searchTriggerRowRef[0] != null) {
                        searchTriggerRowRef[0].card.setVisibility(checked ? View.VISIBLE : View.GONE);
                        RamblerUiKit.updateGroupCorners(this, actionsGroup);
                    }
                });
        searchTriggerRowRef[0] = addGroupRow(
                actionsGroup,
                null,
                "Search trigger phrases",
                searchTriggersRef[0].isEmpty()
                        ? "No triggers configured (comma-separated)."
                        : searchTriggersRef[0],
                "Edit",
                true,
                () -> showTextInputDialog(
                        "Voice search triggers",
                        "Comma-separated end phrases (e.g. hit search, search it)",
                        searchTriggersRef[0],
                        val -> {
                            RamblerEnhancementsSettings.writeVoiceSearchTriggers(this, val);
                            searchTriggersRef[0] =
                                    RamblerEnhancementsSettings.readVoiceSearchTriggers(this);
                            searchTriggerRowRef[0].summaryView.setText(searchTriggersRef[0].isEmpty()
                                    ? "No triggers configured (comma-separated)."
                                    : searchTriggersRef[0]);
                            showToast("Saved search triggers.");
                        }));
        searchTriggerRowRef[0].card.setVisibility(searchOn ? View.VISIBLE : View.GONE);
        addGroupToParent(contentContainer, actionsGroup);

        // Group 2: Search bars
        addSectionHeader(contentContainer, "Search bars");
        LinearLayout searchBarsGroup = RamblerUiKit.createCardGroup(this, true);
        addGroupToggleRow(
                searchBarsGroup,
                "search_strip_period",
                "Auto-strip period in search bars",
                null,
                "Automatically removes a trailing period when dictating into Search bars and browser address bars (preserves abbreviations like \"Dr.\" or \"e.g.\").",
                RamblerEnhancementsSettings.readSearchStripTrailingPeriod(this),
                checked -> RamblerEnhancementsSettings.writeSearchStripTrailingPeriod(this, checked));

        boolean autoSearchOn = RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(this);
        java.util.Set<String> autoSearchApps = RamblerEnhancementsSettings.readAutoSearchApps(this);
        final RowHandle[] autoSearchAppsRowRef = {null};
        Runnable updateAutoSearchRow = () -> {
            if (autoSearchAppsRowRef[0] == null) {
                return;
            }
            boolean enabledNow = RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(this);
            java.util.Set<String> appsNow = RamblerEnhancementsSettings.readAutoSearchApps(this);
            autoSearchAppsRowRef[0].card.setVisibility(
                    (enabledNow || !appsNow.isEmpty()) ? View.VISIBLE : View.GONE);
            autoSearchAppsRowRef[0].summaryView.setText(appsNow.isEmpty()
                    ? "No apps selected yet — tap to pick apps (e.g. Chrome, YouTube, Play Store, Settings)."
                    : RamblerCustomInstructionRules.formatPackageList(
                            appsNow, packageLabelCache, 4));
            autoSearchAppsRowRef[0].badgeView.setText(appsNow.isEmpty()
                    ? "Select apps"
                    : appsNow.size() + (appsNow.size() == 1 ? " app" : " apps"));
            RamblerUiKit.updateGroupCorners(this, searchBarsGroup);
        };
        Runnable openAutoSearchAppPicker = () -> withInstalledApps((apps, map) ->
                RamblerAppRuleDialogs.showAppPickerDialog(
                        this,
                        "Auto-search apps",
                        "Dictation automatically submits Search bars (and browser address bars) only in the apps you select here.",
                        RamblerEnhancementsSettings.readAutoSearchApps(this),
                        apps,
                        picked -> {
                            RamblerEnhancementsSettings.writeAutoSearchApps(this, picked);
                            showToast(picked.isEmpty()
                                    ? "Cleared auto-search apps."
                                    : "Auto-search enabled for " + picked.size() + " app(s).");
                            updateAutoSearchRow.run();
                        }));
        addGroupToggleRow(
                searchBarsGroup,
                "auto_search",
                "Auto-search on commit",
                null,
                "Immediately submits the search right after dictation finishes in your selected apps (no need to tap Search or say \"hit search\"). Only fires in Search bars and browser address bars.",
                autoSearchOn,
                checked -> {
                    RamblerEnhancementsSettings.writeAutoSearchOnCommitEnabled(this, checked);
                    updateAutoSearchRow.run();
                    if (checked && RamblerEnhancementsSettings.readAutoSearchApps(this).isEmpty()) {
                        openAutoSearchAppPicker.run();
                    }
                });
        String appsSubtitle = autoSearchApps.isEmpty()
                ? "No apps selected yet — tap to pick apps (e.g. Chrome, YouTube, Play Store, Settings)."
                : RamblerCustomInstructionRules.formatPackageList(
                        autoSearchApps, packageLabelCache, 4);
        String appsBadge = autoSearchApps.isEmpty()
                ? "Select apps"
                : autoSearchApps.size() + (autoSearchApps.size() == 1 ? " app" : " apps");
        autoSearchAppsRowRef[0] = addGroupRow(
                searchBarsGroup,
                null,
                "Apps for auto-search",
                appsSubtitle,
                appsBadge,
                true,
                openAutoSearchAppPicker);
        autoSearchAppsRowRef[0].card.setVisibility(
                (autoSearchOn || !autoSearchApps.isEmpty()) ? View.VISIBLE : View.GONE);
        addGroupToParent(contentContainer, searchBarsGroup);

        // Group 3: Voice snippets
        addSectionHeader(contentContainer, "Voice snippets");
        LinearLayout snippetsGroup = RamblerUiKit.createCardGroup(this, false);
        List<RamblerTextPipeline.SnippetRule> snippets = RamblerTextPipeline.readSnippets(this);
        for (RamblerTextPipeline.SnippetRule snippet : snippets) {
            String preview = snippet.expansion.length() > 80
                    ? snippet.expansion.substring(0, 80) + "…"
                    : snippet.expansion;
            addGroupRow(
                    snippetsGroup,
                    null,
                    "\"" + snippet.trigger + "\"",
                    "→ " + preview,
                    snippet.enabled ? "Snippet" : "Paused",
                    true,
                    () -> RamblerProductivityDialogs.showSnippetEditorDialog(
                            this,
                            snippet,
                            updated -> {
                                RamblerTextPipeline.upsertSnippet(this, updated);
                                showToast("Saved snippet.");
                                refreshUiPreservingScroll();
                            },
                            () -> {
                                RamblerTextPipeline.deleteSnippet(this, snippet.id);
                                showToast("Deleted snippet.");
                                refreshUiPreservingScroll();
                            }));
        }
        addGroupRow(
                snippetsGroup,
                "voice_snippets",
                "+ Add voice snippet",
                "Expand a spoken phrase deterministically into an exact email, URL, handle, or template.",
                snippets.size() + " saved",
                true,
                () -> RamblerProductivityDialogs.showSnippetEditorDialog(
                        this,
                        null,
                        created -> {
                            RamblerTextPipeline.upsertSnippet(this, created);
                            showToast("Added snippet.");
                            refreshUiPreservingScroll();
                        },
                        null));
        addGroupToParent(contentContainer, snippetsGroup);

        // Group 4: Auto-learn from fixes (Beta)
        addSectionHeader(contentContainer, "Auto-learn from fixes (Beta)");
        LinearLayout autoLearnGroup = RamblerUiKit.createCardGroup(this, true);
        boolean autoLearnOn = RamblerEnhancementsSettings.readAutoLearnFixesEnabled(this);
        List<RamblerLearnedFixes.FixRecord> allLearnedRecords =
                RamblerLearnedFixes.readRecords(this);
        final View[] toastRowRef = {null};
        final View[] learnedRowRef = {null};

        addGroupToggleRow(
                autoLearnGroup,
                "auto_learn",
                "Auto-learn from my fixes",
                "BETA",
                "Opt-in beta: watches each dictation locally in memory for 60s (never in password fields). After you fix the same misheard word twice, Rambler learns it automatically and retires false rules if you later keep the original.",
                autoLearnOn,
                checked -> {
                    RamblerEnhancementsSettings.writeAutoLearnFixesEnabled(this, checked);
                    if (toastRowRef[0] != null) {
                        toastRowRef[0].setVisibility(checked ? View.VISIBLE : View.GONE);
                    }
                    if (learnedRowRef[0] != null) {
                        boolean hasRecs = !RamblerLearnedFixes.readRecords(this).isEmpty();
                        learnedRowRef[0].setVisibility((checked || hasRecs) ? View.VISIBLE : View.GONE);
                    }
                    RamblerUiKit.updateGroupCorners(this, autoLearnGroup);
                });

        toastRowRef[0] = addGroupToggleRow(
                autoLearnGroup,
                null,
                "Toast when auto-learned",
                null,
                "Show a brief notification whenever Rambler automatically learns a new fix.",
                RamblerEnhancementsSettings.readAutoLearnToastEnabled(this),
                checked -> RamblerEnhancementsSettings.writeAutoLearnToastEnabled(this, checked));
        toastRowRef[0].setVisibility(autoLearnOn ? View.VISIBLE : View.GONE);

        List<RamblerLearnedFixes.FixRecord> learnedList =
                RamblerLearnedFixes.learned(allLearnedRecords);
        java.util.Set<String> disabledLearnedIds = RamblerLearnedFixes.readDisabledIds(this);
        int activeLearnedCount =
                RamblerLearnedFixes.active(learnedList, disabledLearnedIds).size();
        int pausedLearnedCount = Math.max(0, learnedList.size() - activeLearnedCount);
        int trackingLearnedCount = RamblerLearnedFixes.tracking(allLearnedRecords).size();
        String learnedBadge;
        if (activeLearnedCount > 0) {
            learnedBadge = activeLearnedCount + " active";
        } else if (trackingLearnedCount > 0) {
            learnedBadge = trackingLearnedCount + " tracking";
        } else if (pausedLearnedCount > 0) {
            learnedBadge = pausedLearnedCount + " paused";
        } else {
            learnedBadge = "0 learned";
        }
        String learnedSummary;
        if (learnedList.isEmpty() && trackingLearnedCount == 0) {
            learnedSummary = "No learned fixes yet. Fix a misheard word twice after dictating and Rambler will auto-learn it.";
        } else {
            List<String> learnedParts = new ArrayList<String>();
            if (activeLearnedCount > 0) {
                learnedParts.add(activeLearnedCount + " active");
            }
            if (pausedLearnedCount > 0) {
                learnedParts.add(pausedLearnedCount + " paused");
            }
            if (trackingLearnedCount > 0) {
                learnedParts.add(trackingLearnedCount + " tracking (1/2)");
            }
            learnedSummary = joinMiddleDot(learnedParts)
                    + " · Tap to review, pause, promote, or delete.";
        }
        RowHandle learnedRow = addGroupRow(
                autoLearnGroup,
                null,
                "Learned fixes",
                learnedSummary,
                learnedBadge,
                true,
                () -> RamblerProductivityDialogs.showLearnedFixesDialog(
                        this, this::refreshUiPreservingScroll));
        learnedRow.card.setVisibility(
                (autoLearnOn || !allLearnedRecords.isEmpty()) ? View.VISIBLE : View.GONE);
        learnedRowRef[0] = learnedRow.card;
        addGroupToParent(contentContainer, autoLearnGroup);

        // Group 5: Find & replace
        addSectionHeader(contentContainer, "Find & replace");
        LinearLayout replaceGroup = RamblerUiKit.createCardGroup(this, false);
        List<RamblerTextPipeline.ReplaceRule> replaceRules =
                RamblerTextPipeline.readReplaceRules(this);
        Map<String, String> labels = packageLabelCache;
        for (RamblerTextPipeline.ReplaceRule rule : replaceRules) {
            StringBuilder meta = new StringBuilder();
            meta.append("→ ").append(rule.replace.isEmpty() ? "(delete)" : rule.replace);
            if (rule.regex) {
                meta.append(" · Regex");
            }
            if (rule.caseSensitive) {
                meta.append(" · Case");
            }
            if (!rule.packages.isEmpty()) {
                meta.append(" · ").append(RamblerCustomInstructionRules.formatPackageList(
                        rule.packages, labels, 2));
            }
            addGroupRow(
                    replaceGroup,
                    null,
                    "Replace \"" + rule.find + "\"",
                    meta.toString(),
                    rule.enabled ? "Active" : "Paused",
                    true,
                    () -> withInstalledApps((apps, map) ->
                            RamblerProductivityDialogs.showReplaceRuleEditorDialog(
                                    this,
                                    rule,
                                    apps,
                                    map,
                                    updated -> {
                                        RamblerTextPipeline.upsertReplaceRule(this, updated);
                                        showToast("Saved replace rule.");
                                        refreshUiPreservingScroll();
                                    },
                                    () -> {
                                        RamblerTextPipeline.deleteReplaceRule(this, rule.id);
                                        showToast("Deleted replace rule.");
                                        refreshUiPreservingScroll();
                                    })));
        }
        addGroupRow(
                replaceGroup,
                "find_replace",
                "+ Add find & replace rule",
                "Automatically fix recurring misspellings or formatting (plain text or regex, global or per-app).",
                replaceRules.size() + " saved",
                true,
                () -> withInstalledApps((apps, map) ->
                        RamblerProductivityDialogs.showReplaceRuleEditorDialog(
                                this,
                                null,
                                apps,
                                map,
                                created -> {
                                    RamblerTextPipeline.upsertReplaceRule(this, created);
                                    showToast("Added replace rule.");
                                    refreshUiPreservingScroll();
                                },
                                null)));
        addGroupToParent(contentContainer, replaceGroup);
    }

    // =========================================================================
    // DICTIONARY & CONTACTS
    // =========================================================================

    private void buildDictionaryAndContactsSection() {
        if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) {
            addSectionHeader(contentContainer, "Voice dictionary (MUSE_STATS)");
            LinearLayout dictGroup = RamblerUiKit.createCardGroup(this, false);
            addGroupToggleRow(
                    dictGroup,
                    "use_dictionary",
                    "Use dictionary words",
                    null,
                    "Send stored MUSE_STATS biasing words with every Rambler dictation.",
                    RamblerEnhancementsSettings.readUseDictionaryWords(this),
                    checked -> RamblerEnhancementsSettings.writeUseDictionaryWords(this, checked));
            List<String> storedWords = RamblerMuseStatsBridge.readWords(this);
            boolean hasWords = storedWords != null && !storedWords.isEmpty();
            addGroupRow(
                    dictGroup,
                    "stored_words",
                    "Stored words",
                    formatDictionaryStatus(storedWords)
                            + (hasWords ? "\nTap to search or remove words." : ""),
                    storedWords == null ? "Wait" : Integer.toString(storedWords.size()),
                    hasWords,
                    hasWords ? () -> openWordBrowserDialog(storedWords) : null);
            addGroupRow(
                    dictGroup,
                    null,
                    "+ Add words",
                    "Enter names or jargon separated by commas or new lines.",
                    "Add",
                    true,
                    () -> showTextInputDialog(
                            "Add voice dictionary words",
                            "One word/phrase per line or comma-separated.",
                            "",
                            raw -> {
                                LinkedHashSet<String> words =
                                        RamblerMuseStatsBridge.parseWordList(raw);
                                if (words.isEmpty()) {
                                    showToast("No valid words entered.");
                                    return;
                                }
                                runAsync(() -> {
                                    boolean ok = RamblerMuseStatsBridge.addWords(this, words);
                                    mainHandler.post(() -> {
                                        showToast(ok
                                                ? "Added " + words.size() + " word(s)."
                                                : "Dictionary not ready yet. Dictate once first.");
                                        refreshUiPreservingScroll();
                                    });
                                });
                            }));
            addGroupToParent(contentContainer, dictGroup);
            addDictionaryActionBar(hasWords);
        }

        if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                || RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
            addSectionHeader(contentContainer, "Accuracy & matching");
            LinearLayout accGroup = RamblerUiKit.createCardGroup(this, false);
            addGroupToggleRow(
                    accGroup,
                    "strict_guard",
                    "Strict name & word guard",
                    null,
                    "Requires an exact phonetic match before substituting a contact or dictionary word — stops Rambler from falsely replacing ordinary words with similar-sounding names.",
                    RamblerEnhancementsSettings.readStrictBiasingGuardEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeStrictBiasingGuardEnabled(
                            this, checked));
            addGroupToggleRow(
                    accGroup,
                    "dual_stream",
                    "Dual-stream phonetic arbitration",
                    "EXPERIMENTAL",
                    "Runs biased and unbiased recognition in parallel and only keeps dictionary/contact swaps that match phonetically. Uses ~2× voice upload bandwidth.",
                    RamblerEnhancementsSettings.readDualStreamArbitrationEnabled(this),
                    checked -> RamblerEnhancementsSettings.writeDualStreamArbitrationEnabled(
                            this, checked));
            addGroupToParent(contentContainer, accGroup);
        }

        if (RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
            addSectionHeader(contentContainer, "Contact names");
            LinearLayout contactsGroup = RamblerUiKit.createCardGroup(this, false);
            boolean granted = RamblerContactsRuntime.hasContactsPermission(this);
            int seededCount = RamblerContactsRuntime.readSeededCount(this);
            addGroupRow(
                    contactsGroup,
                    "sync_contacts",
                    "Sync contact names",
                    granted
                            ? "Permission granted · " + seededCount
                            + " synced so far. Tap to add new contacts (up to 1,000)."
                            : "Tap to grant Contacts permission and seed up to 1,000 contact names into Rambler's voice dictionary.",
                    granted ? (seededCount + " synced") : "Grant",
                    true,
                    () -> {
                        if (!RamblerContactsRuntime.hasContactsPermission(this)) {
                            requestPermissions(
                                    new String[]{Manifest.permission.READ_CONTACTS},
                                    REQ_CONTACTS_PERMISSION);
                            return;
                        }
                        syncContactsNow();
                    });
            if (seededCount > 0) {
                addGroupRow(
                        contactsGroup,
                        null,
                        "Reset sync history",
                        "Clears the local record of already-seeded contacts so removed contacts can be synced again.",
                        "Reset",
                        true,
                        () -> showConfirmDialog(
                                "Reset contact sync history?",
                                "Existing words in the dictionary stay, and removed contacts will be eligible to sync again.",
                                () -> {
                                    RamblerContactsRuntime.resetSeededMemory(this);
                                    showToast("Contact sync history cleared.");
                                    refreshUiPreservingScroll();
                                }));
            }
            addGroupToParent(contentContainer, contactsGroup);
        }
    }

    private void addDictionaryActionBar(boolean hasWords) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);

        bar.addView(makeActionChip("Import (.txt)", true, pal, () -> {
            try {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("text/*");
                startActivityForResult(intent, REQ_IMPORT_WORDS);
            } catch (Throwable err) {
                Log.w(TAG, "Import picker failed", err);
                showToast("Could not open file picker.");
            }
        }), actionChipParams(0, dp(8)));

        bar.addView(makeActionChip("Export (.txt)", hasWords, pal, () -> {
            List<String> words = RamblerMuseStatsBridge.readWords(this);
            if (words == null) {
                showToast("Dictionary not ready yet. Dictate once first.");
                return;
            }
            if (words.isEmpty()) {
                showToast("Voice dictionary is empty.");
                return;
            }
            pendingExportPayload = RamblerMuseStatsBridge.formatExportText(words);
            try {
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_TITLE, EXPORT_FILE_NAME);
                startActivityForResult(intent, REQ_EXPORT_WORDS);
            } catch (Throwable err) {
                Log.w(TAG, "Export picker failed", err);
                pendingExportPayload = null;
                showToast("Could not open save dialog.");
            }
        }), actionChipParams(0, dp(8)));

        bar.addView(makeActionChip("Clear all", hasWords, pal, () -> showConfirmDialog(
                "Clear all voice dictionary words?",
                "This removes all words from Rambler's MUSE_STATS list.",
                () -> runAsync(() -> {
                    boolean ok = RamblerMuseStatsBridge.clearAllWords(this);
                    mainHandler.post(() -> {
                        showToast(ok
                                ? "Cleared Rambler voice dictionary."
                                : "Dictionary not ready yet.");
                        refreshUiPreservingScroll();
                    });
                }))), actionChipParams(0, 0));

        LinearLayout.LayoutParams barParams = matchWrap();
        barParams.bottomMargin = dp(8);
        contentContainer.addView(bar, barParams);
    }

    private TextView makeActionChip(
            String label, boolean enabled, RamblerWaveformDialogs.Palette pal, Runnable onClick) {
        TextView btn = new TextView(this);
        btn.setText(label);
        btn.setGravity(Gravity.CENTER);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(enabled ? pal.accent : pal.secondary);
        btn.setPadding(dp(10), dp(11), dp(10), dp(11));
        btn.setMinimumHeight(dp(42));
        btn.setBackground(RamblerUiKit.groupedCardBackground(
                this, RamblerUiKit.CardPosition.SINGLE, false));
        btn.setAlpha(enabled ? 1.0f : 0.5f);
        btn.setEnabled(enabled);
        btn.setClickable(enabled);
        btn.setFocusable(enabled);
        if (enabled && onClick != null) {
            btn.setOnClickListener(v -> onClick.run());
        }
        return btn;
    }

    private LinearLayout.LayoutParams actionChipParams(int leftMargin, int rightMargin) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        params.leftMargin = leftMargin;
        params.rightMargin = rightMargin;
        return params;
    }

    private void openWordBrowserDialog(List<String> storedWords) {
        RamblerProductivityDialogs.showWordBrowserDialog(
                this,
                storedWords,
                (word, onRemoved) -> runAsync(() -> {
                    boolean ok = RamblerMuseStatsBridge.removeWord(this, word);
                    mainHandler.post(() -> {
                        if (ok) {
                            showToast("Removed \"" + word + "\".");
                            onRemoved.run();
                            refreshUiPreservingScroll();
                        } else {
                            showToast("Could not remove word.");
                        }
                    });
                }));
    }

    // =========================================================================
    // STATS & HISTORY (In-Place Stats Host + Upgraded History Pill Buttons + Undo)
    // =========================================================================

    private void buildHistorySection() {
        boolean statsOn = RamblerEnhancementsSettings.readStatsEnabled(this);
        boolean historyOn = RamblerEnhancementsSettings.readHistoryEnabled(this);
        int savedCount = RamblerTextPipeline.readHistory(this).size();

        FrameLayout statsHost = new FrameLayout(this);
        Runnable[] rebuildStatsCard = new Runnable[1];
        rebuildStatsCard[0] = () -> {
            statsHost.removeAllViews();
            statsHost.addView(RamblerStatsCardView.buildCard(
                    this, false, null, rebuildStatsCard[0]));
        };
        rebuildStatsCard[0].run();
        LinearLayout.LayoutParams statsParams = matchWrap();
        statsParams.bottomMargin = dp(10);
        contentContainer.addView(statsHost, statsParams);

        LinearLayout statsGroup = RamblerUiKit.createCardGroup(this, false);
        addGroupToggleRow(
                statsGroup,
                "dictation_stats",
                "Track local dictation stats",
                null,
                "Counts words, sessions, WPM, cloud latency, and time saved privately on device (no dictated text stored).",
                statsOn,
                checked -> {
                    RamblerEnhancementsSettings.writeStatsEnabled(this, checked);
                    rebuildStatsCard[0].run();
                });
        addGroupToParent(contentContainer, statsGroup);

        addSectionHeader(contentContainer, "Recent dictations");
        LinearLayout histGroup = RamblerUiKit.createCardGroup(this, false);
        addGroupToggleRow(
                histGroup,
                null,
                "Keep local dictation history",
                null,
                "Privately stores your last " + RamblerTextPipeline.MAX_HISTORY_ENTRIES
                        + " Rambler dictations on device (excluded from JSON backups).",
                historyOn,
                checked -> RamblerEnhancementsSettings.writeHistoryEnabled(this, checked));
        addGroupRow(
                histGroup,
                "dictation_history",
                "View dictation history",
                savedCount == 0
                        ? "No dictations saved yet. Tap to open history."
                        : "Tap to browse, search, copy, or delete your saved local dictations.",
                savedCount == 0 ? "Empty" : (savedCount + " saved"),
                true,
                () -> openSection(SECTION_HISTORY_LIST));
        addGroupToParent(contentContainer, histGroup);
    }

    private void buildHistoryListSection() {
        ensureInstalledAppsLoadedAsync();
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        List<RamblerTextPipeline.HistoryEntry> entries =
                new ArrayList<RamblerTextPipeline.HistoryEntry>(
                        RamblerTextPipeline.readHistory(this));

        // Pill search bar + Clear all pill button
        LinearLayout searchRow = new LinearLayout(this);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        searchRow.setPadding(dp(14), dp(4), dp(8), dp(4));
        searchRow.setMinimumHeight(dp(48));
        searchRow.setBackground(RamblerUiKit.roundedBackground(this, 24, pal.surface, pal.stroke, 1));

        RamblerUiKit.VectorIconView searchIcon =
                new RamblerUiKit.VectorIconView(this, RamblerUiKit.IconType.SEARCH, pal.secondary);
        LinearLayout.LayoutParams sIconLp = new LinearLayout.LayoutParams(dp(18), dp(18));
        sIconLp.rightMargin = dp(10);
        searchRow.addView(searchIcon, sIconLp);

        EditText searchInput = new EditText(this);
        searchInput.setTag("history_search_input");
        searchInput.setHint("Search " + entries.size() + " dictations or apps…");
        searchInput.setText(historySearchQuery);
        searchInput.setSelection(searchInput.getText().length());
        searchInput.setSingleLine(true);
        searchInput.setBackground(null);
        searchInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        searchInput.setTextColor(pal.primary);
        searchInput.setHintTextColor(pal.secondary);
        searchInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        searchRow.addView(searchInput, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView clearAllBtn = RamblerUiKit.createPillButton(this, "Clear all", true, pal, null);
        clearAllBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        clearAllBtn.setPadding(dp(12), dp(6), dp(12), dp(6));
        clearAllBtn.setMinimumHeight(dp(36));
        Runnable updateClearAllState = () -> {
            boolean hasAny = !entries.isEmpty();
            clearAllBtn.setTextColor(hasAny ? pal.accent : pal.secondary);
            clearAllBtn.setAlpha(hasAny ? 1.0f : 0.45f);
            clearAllBtn.setEnabled(hasAny);
            clearAllBtn.setClickable(hasAny);
            clearAllBtn.setFocusable(hasAny);
        };
        updateClearAllState.run();
        searchRow.addView(clearAllBtn);

        LinearLayout.LayoutParams searchParams = matchWrap();
        searchParams.bottomMargin = dp(10);
        contentContainer.addView(searchRow, searchParams);

        // Inline Undo banner (shown smoothly right after deleting an entry)
        LinearLayout undoBanner = new LinearLayout(this);
        undoBanner.setTag("history_undo_banner");
        undoBanner.setOrientation(LinearLayout.HORIZONTAL);
        undoBanner.setGravity(Gravity.CENTER_VERTICAL);
        undoBanner.setPadding(dp(14), dp(8), dp(10), dp(8));
        undoBanner.setBackground(RamblerUiKit.roundedBackground(
                this, 16, pal.selected, pal.accent, 1));
        undoBanner.setVisibility(View.GONE);

        TextView undoMsg = new TextView(this);
        undoMsg.setTag("history_undo_message");
        undoMsg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        undoMsg.setTypeface(Typeface.DEFAULT_BOLD);
        undoMsg.setTextColor(pal.primary);
        undoMsg.setSingleLine(true);
        undoMsg.setEllipsize(TextUtils.TruncateAt.END);
        undoBanner.addView(undoMsg, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView undoActionBtn = RamblerUiKit.createPillButton(this, "Undo", true, pal, null);
        undoActionBtn.setTag("history_undo_button");
        undoActionBtn.setBackground(RamblerUiKit.pillBackground(
                this, pal.accent, pal.accent, 0, pal.pressed));
        undoActionBtn.setTextColor(pal.onAccent);
        LinearLayout.LayoutParams undoBtnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        undoBtnLp.leftMargin = dp(10);
        undoBanner.addView(undoActionBtn, undoBtnLp);

        LinearLayout.LayoutParams undoBannerLp = matchWrap();
        undoBannerLp.bottomMargin = dp(10);
        contentContainer.addView(undoBanner, undoBannerLp);

        LinearLayout listBox = new LinearLayout(this);
        listBox.setTag("history_list_box");
        listBox.setOrientation(LinearLayout.VERTICAL);
        contentContainer.addView(listBox, matchWrap());

        // Enable smooth transitions for Undo banner reveal/hide
        contentContainer.setLayoutTransition(RamblerUiKit.createSmoothLayoutTransition());

        SimpleDateFormat fmt = new SimpleDateFormat("MMM d, HH:mm", Locale.getDefault());

        Runnable hideUndoBanner = () -> {
            if (pendingUndoDismissTask != null) {
                mainHandler.removeCallbacks(pendingUndoDismissTask);
                pendingUndoDismissTask = null;
            }
            lastDeletedHistoryEntry = null;
            lastDeletedHistoryIndex = -1;
            undoBanner.setVisibility(View.GONE);
        };

        Runnable[] rebuildList = new Runnable[1];
        rebuildList[0] = () -> {
            Map<String, String> labels = packageLabelCache;
            String query = historySearchQuery == null
                    ? ""
                    : historySearchQuery.trim().toLowerCase(Locale.ROOT);
            listBox.removeAllViews();
            int shown = 0;
            for (int idx = 0; idx < entries.size(); idx++) {
                final RamblerTextPipeline.HistoryEntry entry = entries.get(idx);
                String appName = (labels != null && !entry.packageName.isEmpty()
                        && labels.containsKey(entry.packageName))
                        ? labels.get(entry.packageName)
                        : (entry.packageName.isEmpty() ? "Unknown app" : entry.packageName);
                if (!query.isEmpty()
                        && !entry.text.toLowerCase(Locale.ROOT).contains(query)
                        && !appName.toLowerCase(Locale.ROOT).contains(query)
                        && !entry.packageName.toLowerCase(Locale.ROOT).contains(query)) {
                    continue;
                }
                shown++;
                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(dp(15), dp(12), dp(15), dp(12));
                card.setBackground(RamblerUiKit.groupedCardBackground(
                        this, RamblerUiKit.CardPosition.SINGLE, false));
                card.setClickable(true);
                card.setFocusable(true);
                card.setOnClickListener(v -> {
                    RamblerProductivityDialogs.copyToClipboard(this, entry.text);
                    showToast("Copied to clipboard.");
                });
                card.setOnLongClickListener(v -> {
                    RamblerFixAndLearnDialog.show(
                            this,
                            entry,
                            appName,
                            RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY,
                            null);
                    return true;
                });

                TextView meta = new TextView(this);
                String ts = entry.timestampMs > 0 ? fmt.format(new Date(entry.timestampMs)) : "";
                meta.setText(ts.isEmpty() ? appName : (appName + " · " + ts));
                meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                meta.setTypeface(Typeface.DEFAULT_BOLD);
                meta.setTextColor(pal.accent);
                card.addView(meta, matchWrap());

                TextView body = new TextView(this);
                body.setText(entry.text);
                body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                body.setTextColor(pal.primary);
                body.setLineSpacing(0f, 1.18f);
                LinearLayout.LayoutParams bodyParams = matchWrap();
                bodyParams.topMargin = dp(5);
                card.addView(body, bodyParams);

                // Accessible pill action bar (>= 36dp tall touch targets)
                LinearLayout actionsRow = new LinearLayout(this);
                actionsRow.setOrientation(LinearLayout.HORIZONTAL);
                actionsRow.setGravity(Gravity.CENTER_VERTICAL);
                LinearLayout.LayoutParams actionsLp = matchWrap();
                actionsLp.topMargin = dp(10);

                TextView copyBtn = RamblerUiKit.createPillButton(
                        this,
                        "Copy",
                        false,
                        pal,
                        () -> {
                            RamblerProductivityDialogs.copyToClipboard(this, entry.text);
                            showToast("Copied to clipboard.");
                        });
                copyBtn.setTag("history_copy_btn");
                LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                copyLp.rightMargin = dp(8);
                actionsRow.addView(copyBtn, copyLp);

                TextView fixBtn = RamblerUiKit.createPillButton(
                        this,
                        "Fix & learn",
                        true,
                        pal,
                        () -> RamblerFixAndLearnDialog.show(
                                this,
                                entry,
                                appName,
                                RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY,
                                null));
                fixBtn.setTag("history_fix_btn");
                LinearLayout.LayoutParams fixLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                fixLp.rightMargin = dp(8);
                actionsRow.addView(fixBtn, fixLp);

                View actionSpacer = new View(this);
                actionsRow.addView(actionSpacer, new LinearLayout.LayoutParams(0, 1, 1.0f));

                TextView delBtn = RamblerUiKit.createPillButton(
                        this,
                        "Delete",
                        false,
                        pal,
                        () -> {
                            int originalIdx = entries.indexOf(entry);
                            RamblerTextPipeline.deleteHistoryEntry(this, entry.id);
                            entries.remove(entry);
                            lastDeletedHistoryEntry = entry;
                            lastDeletedHistoryIndex = Math.max(0, originalIdx);
                            String snippet = entry.text.length() > 26
                                    ? entry.text.substring(0, 26) + "…"
                                    : entry.text;
                            undoMsg.setText("Deleted \"" + snippet + "\"");
                            undoBanner.setVisibility(View.VISIBLE);
                            if (pendingUndoDismissTask != null) {
                                mainHandler.removeCallbacks(pendingUndoDismissTask);
                            }
                            pendingUndoDismissTask = hideUndoBanner;
                            mainHandler.postDelayed(pendingUndoDismissTask, UNDO_BANNER_TIMEOUT_MS);

                            searchInput.setHint("Search " + entries.size() + " dictations or apps…");
                            updateClearAllState.run();
                            rebuildList[0].run();
                        });
                delBtn.setTag("history_delete_btn");
                actionsRow.addView(delBtn);

                card.addView(actionsRow, actionsLp);

                LinearLayout.LayoutParams cardParams = matchWrap();
                cardParams.bottomMargin = dp(9);
                listBox.addView(card, cardParams);
            }
            if (shown == 0) {
                TextView empty = new TextView(this);
                empty.setText(entries.isEmpty()
                        ? "No dictations saved yet. Tap any future dictation here to copy it."
                        : "No matching dictations.");
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                empty.setTextColor(pal.secondary);
                empty.setPadding(dp(6), dp(16), dp(6), dp(16));
                listBox.addView(empty);
            }
        };
        activeHistoryListRefresher = rebuildList[0];

        undoActionBtn.setOnClickListener(v -> {
            RamblerTextPipeline.HistoryEntry toRestore = lastDeletedHistoryEntry;
            int restoreIdx = lastDeletedHistoryIndex;
            hideUndoBanner.run();
            if (toRestore == null) {
                return;
            }
            RamblerTextPipeline.restoreHistoryEntry(this, toRestore, restoreIdx);
            int insertAt = Math.max(0, Math.min(restoreIdx, entries.size()));
            entries.add(insertAt, toRestore);
            searchInput.setHint("Search " + entries.size() + " dictations or apps…");
            updateClearAllState.run();
            rebuildList[0].run();
            showToast("Restored dictation.");
        });

        clearAllBtn.setOnClickListener(v -> {
            if (entries.isEmpty()) {
                return;
            }
            showConfirmDialog(
                    "Clear dictation history?",
                    "Delete all " + entries.size() + " saved local dictations?",
                    () -> {
                        hideUndoBanner.run();
                        RamblerTextPipeline.clearHistory(this);
                        entries.clear();
                        searchInput.setHint("Search 0 dictations or apps…");
                        updateClearAllState.run();
                        rebuildList[0].run();
                    });
        });

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                historySearchQuery = s == null ? "" : s.toString();
                rebuildList[0].run();
            }
        });
        rebuildList[0].run();
    }

    // =========================================================================
    // BACKUP & RESTORE
    // =========================================================================

    private void buildBackupSection() {
        addSectionHeader(contentContainer, "Portable JSON backup");
        LinearLayout group = RamblerUiKit.createCardGroup(this, false);
        addGroupRow(
                group,
                "backup_export",
                "Export all settings (.json)",
                "Save waveform preset/colors, per-app rules, snippets, find/replace rules, behavior toggles, and voice dictionary words into one portable JSON file.",
                "Export",
                true,
                () -> runAsync(() -> {
                    String payload = RamblerBackupManager.exportJson(this);
                    mainHandler.post(() -> {
                        pendingExportPayload = payload;
                        try {
                            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                            intent.addCategory(Intent.CATEGORY_OPENABLE);
                            intent.setType("application/json");
                            intent.putExtra(Intent.EXTRA_TITLE, RamblerBackupManager.BACKUP_FILE_NAME);
                            startActivityForResult(intent, REQ_EXPORT_BACKUP);
                        } catch (Throwable err) {
                            Log.w(TAG, "Backup export picker failed", err);
                            pendingExportPayload = null;
                            showToast("Could not open save dialog.");
                        }
                    });
                }));
        addGroupRow(
                group,
                "backup_import",
                "Import settings (.json)",
                "Restore a previously exported Rambler Enhancements backup file.",
                "Import",
                true,
                () -> {
                    try {
                        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                        intent.addCategory(Intent.CATEGORY_OPENABLE);
                        intent.setType("*/*");
                        intent.putExtra(Intent.EXTRA_MIME_TYPES,
                                new String[]{"application/json", "text/plain", "*/*"});
                        startActivityForResult(intent, REQ_IMPORT_BACKUP);
                    } catch (Throwable err) {
                        Log.w(TAG, "Backup import picker failed", err);
                        showToast("Could not open file picker.");
                    }
                });
        addGroupToParent(contentContainer, group);
    }

    // =========================================================================
    // SHARED HELPERS, GROUPED CARDS & PILL SWITCH ROWS
    // =========================================================================

    private interface InstalledAppsCallback {
        void onReady(
                List<RamblerCustomInstructionRules.AppEntry> apps,
                Map<String, String> labels);
    }

    private void ensureInstalledAppsLoadedAsync() {
        if (installedAppsCache != null || loadingInstalledApps) {
            return;
        }
        loadingInstalledApps = true;
        runAsync(() -> {
            List<RamblerCustomInstructionRules.AppEntry> apps =
                    RamblerCustomInstructionRules.loadInstalledLauncherApps(this);
            Map<String, String> labels = new HashMap<String, String>();
            for (RamblerCustomInstructionRules.AppEntry entry : apps) {
                labels.put(entry.packageName, entry.label);
            }
            installedAppsCache = apps;
            packageLabelCache = labels;
            loadingInstalledApps = false;
            mainHandler.post(() -> {
                if (isFinishing()) {
                    return;
                }
                if (SECTION_HISTORY_LIST.equals(activeSection) && activeHistoryListRefresher != null) {
                    activeHistoryListRefresher.run();
                } else if (SECTION_CUSTOM_INSTRUCTIONS.equals(activeSection)) {
                    if (!RamblerCustomInstructionRules.readRules(this).isEmpty()
                            || !RamblerCustomInstructionRules.readDisabledApps(this).isEmpty()) {
                        refreshUiPreservingScroll();
                    }
                } else if (SECTION_PRODUCTIVITY.equals(activeSection)) {
                    boolean hasScopedPackages = !RamblerEnhancementsSettings.readAutoSearchApps(this).isEmpty();
                    if (!hasScopedPackages) {
                        for (RamblerTextPipeline.ReplaceRule rule : RamblerTextPipeline.readReplaceRules(this)) {
                            if (!rule.packages.isEmpty()) {
                                hasScopedPackages = true;
                                break;
                            }
                        }
                    }
                    if (hasScopedPackages) {
                        refreshUiPreservingScroll();
                    }
                }
            });
        });
    }

    private void withInstalledApps(InstalledAppsCallback callback) {
        List<RamblerCustomInstructionRules.AppEntry> cached = installedAppsCache;
        Map<String, String> cachedLabels = packageLabelCache;
        if (cached != null && cachedLabels != null) {
            callback.onReady(cached, cachedLabels);
            return;
        }
        showToast("Loading installed apps…");
        runAsync(() -> {
            List<RamblerCustomInstructionRules.AppEntry> apps =
                    RamblerCustomInstructionRules.loadInstalledLauncherApps(this);
            Map<String, String> labels = new HashMap<String, String>();
            for (RamblerCustomInstructionRules.AppEntry entry : apps) {
                labels.put(entry.packageName, entry.label);
            }
            installedAppsCache = apps;
            packageLabelCache = labels;
            loadingInstalledApps = false;
            mainHandler.post(() -> {
                if (!isFinishing()) {
                    callback.onReady(apps, labels);
                }
            });
        });
    }

    private void syncContactsNow() {
        RamblerContactsRuntime.syncNowAsync(this, result -> mainHandler.post(() -> {
            switch (result.getStatus()) {
                case ADDED:
                    showToast("Synced " + result.getAddedCount() + " contact names.");
                    break;
                case UP_TO_DATE:
                    showToast("Contact names are already up to date.");
                    break;
                case NO_PERMISSION:
                    showToast("Contacts permission not granted.");
                    break;
                case STORE_NOT_READY:
                    showToast("Rambler dictionary isn't ready yet. Dictate once and try again.");
                    break;
                case BUSY:
                    showToast("Contact sync is already running.");
                    break;
                default:
                    showToast("Contact sync failed.");
                    break;
            }
            refreshUiPreservingScroll();
        }));
    }

    private void openColorDialog(
            String title,
            String currentColor,
            String currentSelection,
            String customColor,
            RamblerWaveformSettings.SettingsSnapshot snapshot,
            boolean isProcessingSlot,
            Runnable onUpdated) {
        String[] summaries = {
                "Adaptive Hex palette",
                "System accent",
                COLOR_VALUES[2], COLOR_VALUES[3], COLOR_VALUES[4], COLOR_VALUES[5],
                COLOR_VALUES[6], COLOR_VALUES[7], COLOR_VALUES[8], COLOR_VALUES[9],
                customColor == null ? "" : customColor
        };
        String[] labels = isProcessingSlot ? PROCESSING_COLOR_LABELS : LISTENING_COLOR_LABELS;
        RamblerWaveformDialogs.showPaletteDialog(
                this,
                title,
                labels,
                summaries,
                COLOR_VALUES,
                currentSelection,
                snapshot,
                isProcessingSlot,
                () -> openCustomColorDialog(
                        title, currentColor, customColor, snapshot, isProcessingSlot, onUpdated),
                selected -> {
                    if (isProcessingSlot) {
                        RamblerWaveformSettings.writeProcessingColor(this, selected);
                    } else {
                        RamblerWaveformSettings.writeListeningColor(this, selected);
                    }
                    if (onUpdated != null) {
                        onUpdated.run();
                    }
                });
    }

    private void openCustomColorDialog(
            String title,
            String currentColor,
            String customColor,
            RamblerWaveformSettings.SettingsSnapshot snapshot,
            boolean isProcessingSlot,
            Runnable onUpdated) {
        String fallback = isProcessingSlot
                ? RamblerWaveformSettings.DEFAULT_CUSTOM_PROCESSING_HEX
                : RamblerWaveformSettings.DEFAULT_CUSTOM_LISTENING_HEX;
        String initial = customColor != null
                ? customColor
                : (RamblerWaveformSettings.tryNormalizeColorHex(currentColor) != null
                        ? currentColor
                        : fallback);
        RamblerWaveformDialogs.showColorPickerDialog(
                this,
                title,
                initial,
                snapshot,
                isProcessingSlot,
                selectedHex -> {
                    if (isProcessingSlot) {
                        RamblerWaveformSettings.writeProcessingCustomColor(this, selectedHex);
                    } else {
                        RamblerWaveformSettings.writeListeningCustomColor(this, selectedHex);
                    }
                    if (onUpdated != null) {
                        onUpdated.run();
                    }
                });
    }

    // =========================================================================
    // AI WRITE & SAVED PROMPTS (Writing Tools V2)
    // =========================================================================

    private void buildWritingToolsSection() {
        boolean promptFixOn = RamblerEnhancementsSettings.readWritingToolsPromptFixEnabled(this);
        boolean chipsBarOn =
                RamblerEnhancementsSettings.readWritingToolsSavedPromptsBarEnabled(this);
        List<RamblerWritingToolsPrompts.SavedPrompt> savedPrompts =
                RamblerWritingToolsPrompts.readPrompts(this);
        java.util.Set<String> hiddenBuiltIns =
                RamblerWritingToolsPrompts.readHiddenBuiltInStyles(this);
        String placement = RamblerWritingToolsPrompts.readMainPanelPlacement(this);

        addSectionHeader("Writing Tools V2 (AI Write)");
        addToggleRow(
                "Fix \"Describe your edit\" (v10)",
                "Uses the v10 prompt template, repairs server prompt formatting for Gboard Server, "
                        + "and recovers truncated <DRAFT> responses.",
                promptFixOn,
                checked -> {
                    if (!RamblerEnhancementsSettings.writeWritingToolsPromptFixEnabled(
                            this, checked)) {
                        showToast("Couldn't save AI Write prompt fix preference.");
                    }
                    refreshUi();
                });
        addToggleRow(
                "Show saved prompts in AI Rewrite & Describe your edit",
                "Adds your saved prompts as native pills on the AI Rewrite bar and quick-tap chips "
                        + "above \"Describe your edit\", plus a quick-save star button.",
                chipsBarOn,
                checked -> {
                    if (!RamblerEnhancementsSettings.writeWritingToolsSavedPromptsBarEnabled(
                            this, checked)) {
                        showToast("Couldn't save AI Write bar preference.");
                    }
                    refreshUi();
                });
        addRow(
                "Saved prompt position on AI Rewrite bar",
                "Choose where saved prompts appear relative to built-in styles.",
                RamblerWritingToolsPrompts.placementLabel(placement),
                true,
                () -> showWritingToolsPlacementDialog(placement));

        addSectionHeader("Saved AI Write prompts (" + savedPrompts.size() + ")");
        if (savedPrompts.isEmpty()) {
            addRow(
                    "+ Add AI Write prompt",
                    "Save instructions you use often (or tap \u2606 inside \"Describe your edit\" "
                            + "in Gboard).",
                    "Add",
                    true,
                    () -> RamblerWritingToolsDialogs.showPromptEditorDialog(
                            this,
                            null,
                            saved -> {
                                showToast("Saved \"" + saved.displayLabel() + "\".");
                                refreshUi();
                            },
                            null));
        }
        for (int i = 0; i < savedPrompts.size(); i++) {
            final int index = i;
            final RamblerWritingToolsPrompts.SavedPrompt prompt = savedPrompts.get(i);
            String preview = prompt.instruction.length() > 110
                    ? prompt.instruction.substring(0, 110) + "\u2026"
                    : prompt.instruction;
            addRow(
                    "\u2605 " + prompt.displayLabel(),
                    preview,
                    prompt.showInMainPanel ? "On bar" : "Off bar",
                    true,
                    () -> showSavedPromptActions(prompt, index, savedPrompts.size()));
        }
        if (!savedPrompts.isEmpty()) {
            addRow(
                    "+ Add AI Write prompt",
                    "Create another quick-tap chip for the AI Rewrite & Describe your edit bars.",
                    "Add",
                    true,
                    () -> RamblerWritingToolsDialogs.showPromptEditorDialog(
                            this,
                            null,
                            saved -> {
                                showToast("Saved \"" + saved.displayLabel() + "\".");
                                refreshUi();
                            },
                            null));
        }

        int totalBuiltIns = RamblerWritingToolsPrompts.BUILT_IN_STYLES.size();
        int visibleBuiltIns = 0;
        for (RamblerWritingToolsPrompts.BuiltInStyle style
                : RamblerWritingToolsPrompts.BUILT_IN_STYLES) {
            if (!hiddenBuiltIns.contains(style.key)) {
                visibleBuiltIns++;
            }
        }
        addSectionHeader(
                "Built-in AI Rewrite styles (" + visibleBuiltIns + "/" + totalBuiltIns
                        + " visible)");
        for (final RamblerWritingToolsPrompts.BuiltInStyle style
                : RamblerWritingToolsPrompts.BUILT_IN_STYLES) {
            boolean visible = !hiddenBuiltIns.contains(style.key);
            addToggleRow(
                    style.label,
                    style.summary,
                    visible,
                    checked -> {
                        if (!RamblerWritingToolsPrompts.setBuiltInStyleVisible(
                                this, style.key, checked)) {
                            showToast("Couldn't update built-in style visibility.");
                        }
                        refreshUi();
                    });
        }
        if (!hiddenBuiltIns.isEmpty()) {
            addRow(
                    "Show all built-in styles",
                    "Restore all hidden built-in pills on the AI Rewrite bar.",
                    "Reset",
                    true,
                    () -> {
                        RamblerWritingToolsPrompts.resetBuiltInStyles(this);
                        showToast("Restored all built-in AI Rewrite styles.");
                        refreshUi();
                    });
        }

        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        TextView tip = new TextView(this);
        tip.setText("Tip: On the AI Rewrite bar, tap any saved prompt pill to run it in place, "
                + "long-press a saved pill or tap \"\u2699 Manage\" to edit your pills, or open "
                + "\"Describe your edit\" and tap \u2606 to save what you just typed.");
        tip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tip.setTextColor(pal.secondary);
        LinearLayout.LayoutParams tipLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tipLp.topMargin = dp(6);
        tipLp.bottomMargin = dp(8);
        contentContainer.addView(tip, tipLp);
    }

    private void showSavedPromptActions(
            final RamblerWritingToolsPrompts.SavedPrompt prompt,
            final int index,
            final int total) {
        List<String> labels = new ArrayList<String>();
        labels.add("Edit prompt");
        labels.add(prompt.showInMainPanel ? "Remove from AI Rewrite bar" : "Show on AI Rewrite bar");
        if (index > 0) {
            labels.add("Move up");
        }
        if (index < total - 1) {
            labels.add("Move down");
        }
        labels.add("Delete");
        final String[] items = labels.toArray(new String[0]);
        new AlertDialog.Builder(this)
                .setTitle(prompt.displayLabel())
                .setItems(items, (dialog, which) -> {
                    String choice = items[which];
                    if ("Edit prompt".equals(choice)) {
                        RamblerWritingToolsDialogs.showPromptEditorDialog(
                                this,
                                prompt,
                                saved -> {
                                    showToast("Saved \"" + saved.displayLabel() + "\".");
                                    refreshUi();
                                },
                                () -> confirmDeletePrompt(prompt));
                    } else if (choice.startsWith("Remove from")) {
                        RamblerWritingToolsPrompts.setPromptInMainPanel(this, prompt.id, false);
                        showToast("Removed \"" + prompt.displayLabel() + "\" from AI Rewrite bar.");
                        refreshUi();
                    } else if (choice.startsWith("Show on")) {
                        RamblerWritingToolsPrompts.setPromptInMainPanel(this, prompt.id, true);
                        showToast("Added \"" + prompt.displayLabel() + "\" to AI Rewrite bar.");
                        refreshUi();
                    } else if ("Move up".equals(choice)) {
                        RamblerWritingToolsPrompts.movePrompt(this, index, index - 1);
                        refreshUi();
                    } else if ("Move down".equals(choice)) {
                        RamblerWritingToolsPrompts.movePrompt(this, index, index + 1);
                        refreshUi();
                    } else if ("Delete".equals(choice)) {
                        confirmDeletePrompt(prompt);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDeletePrompt(final RamblerWritingToolsPrompts.SavedPrompt prompt) {
        showConfirmDialog(
                "Delete \"" + prompt.displayLabel() + "\"?",
                "This prompt will be removed from your AI Write quick chips.",
                () -> {
                    RamblerWritingToolsPrompts.deletePrompt(this, prompt.id);
                    showToast("Deleted prompt.");
                    refreshUi();
                });
    }

    private void showWritingToolsPlacementDialog(String currentPlacement) {
        final String[] keys = new String[] {
                RamblerWritingToolsPrompts.PLACEMENT_AFTER_FIRST,
                RamblerWritingToolsPrompts.PLACEMENT_FIRST,
                RamblerWritingToolsPrompts.PLACEMENT_AFTER_BUILTIN
        };
        final String[] labels = new String[] {
                RamblerWritingToolsPrompts.placementLabel(keys[0]),
                RamblerWritingToolsPrompts.placementLabel(keys[1]),
                RamblerWritingToolsPrompts.placementLabel(keys[2])
        };
        int checked = 0;
        for (int i = 0; i < keys.length; i++) {
            if (keys[i].equals(currentPlacement)) {
                checked = i;
                break;
            }
        }
        new AlertDialog.Builder(this)
                .setTitle("Saved prompt position")
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    RamblerWritingToolsPrompts.writeMainPanelPlacement(this, keys[which]);
                    dialog.dismiss();
                    refreshUi();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void addSectionHeader(String title) {
        addSectionHeader(contentContainer, title);
    }

    private void addRow(
            String title,
            String summary,
            String badgeValue,
            boolean clickable,
            Runnable onClick) {
        addGroupRow(contentContainer, null, title, summary, badgeValue, clickable, onClick);
    }

    private void addToggleRow(
            String title,
            String summary,
            boolean initialChecked,
            BooleanConsumer onToggle) {
        addGroupToggleRow(contentContainer, null, title, null, summary, initialChecked, onToggle);
    }

    private void addSectionHeader(LinearLayout parent, String title) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        TextView header = new TextView(this);
        header.setText(title);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setTextColor(pal.accent);
        LinearLayout.LayoutParams params = matchWrap();
        params.topMargin = parent.getChildCount() == 0 ? dp(2) : dp(14);
        params.bottomMargin = dp(7);
        params.leftMargin = dp(6);
        parent.addView(header, params);
    }

    private void addGroupToParent(LinearLayout parent, LinearLayout group) {
        RamblerUiKit.updateGroupCorners(this, group);
        LinearLayout.LayoutParams lp = matchWrap();
        lp.bottomMargin = dp(6);
        parent.addView(group, lp);
    }

    private RowHandle addGroupRow(
            LinearLayout group,
            String rowKey,
            String title,
            String summary,
            String badgeValue,
            boolean clickable,
            Runnable onClick) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(13), dp(16), dp(13));
        card.setEnabled(clickable || onClick == null);
        card.setClickable(clickable && onClick != null);
        card.setFocusable(clickable && onClick != null);
        card.setAlpha((clickable || onClick == null) ? 1.0f : 0.55f);
        if (onClick != null) {
            card.setOnClickListener(v -> {
                if (card.isEnabled()) {
                    onClick.run();
                }
            });
        }

        LinearLayout topLine = new LinearLayout(this);
        topLine.setOrientation(LinearLayout.HORIZONTAL);
        topLine.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(pal.primary);
        topLine.addView(titleView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView valueView = null;
        if (badgeValue != null) {
            valueView = new TextView(this);
            valueView.setText(badgeValue);
            valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            valueView.setTypeface(Typeface.DEFAULT_BOLD);
            valueView.setTextColor((clickable || onClick == null) ? pal.accent : pal.secondary);
            LinearLayout.LayoutParams valueParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            valueParams.leftMargin = dp(10);
            topLine.addView(valueView, valueParams);
        }
        card.addView(topLine, matchWrap());

        TextView summaryView = new TextView(this);
        summaryView.setText(summary);
        summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        summaryView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams sumParams = matchWrap();
        sumParams.topMargin = dp(4);
        card.addView(summaryView, sumParams);

        registerRowKey(rowKey, card);
        group.addView(card, matchWrap());
        return new RowHandle(card, titleView, summaryView, valueView);
    }

    private interface BooleanConsumer {
        void accept(boolean value);
    }

    private LinearLayout addGroupToggleRow(
            LinearLayout group,
            String rowKey,
            String title,
            String tagBadge,
            String summary,
            boolean initialChecked,
            BooleanConsumer onToggle) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(this);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(13), dp(16), dp(13));
        card.setClickable(true);
        card.setFocusable(true);

        LinearLayout topLine = new LinearLayout(this);
        topLine.setOrientation(LinearLayout.HORIZONTAL);
        topLine.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout titleWrap = new LinearLayout(this);
        titleWrap.setOrientation(LinearLayout.HORIZONTAL);
        titleWrap.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(pal.primary);
        titleWrap.addView(titleView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (tagBadge != null && !tagBadge.isEmpty()) {
            TextView pill = new TextView(this);
            pill.setText(tagBadge);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            pill.setTextColor(pal.accent);
            pill.setPadding(dp(7), dp(2), dp(7), dp(2));
            GradientDrawable pillBg = new GradientDrawable();
            pillBg.setShape(GradientDrawable.RECTANGLE);
            pillBg.setCornerRadius(dp(99));
            pillBg.setColor(RamblerWaveformDialogs.withAlpha(pal.accent, 38));
            pillBg.setStroke(
                    Math.max(1, dp(1)),
                    RamblerWaveformDialogs.withAlpha(pal.accent, 110));
            pill.setBackground(pillBg);
            LinearLayout.LayoutParams pillParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pillParams.leftMargin = dp(8);
            titleWrap.addView(pill, pillParams);
        }

        topLine.addView(titleWrap, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        RamblerUiKit.PillSwitchView toggle = new RamblerUiKit.PillSwitchView(this);
        if (rowKey != null) {
            toggle.setTag("switch_" + rowKey);
        }
        toggle.setContentDescription(title);
        toggle.setCheckedSilent(initialChecked);
        toggle.setOnCheckedChangeListener((ignored, checked) -> {
            if (onToggle != null) {
                onToggle.accept(checked);
            }
        });
        LinearLayout.LayoutParams switchLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        switchLp.leftMargin = dp(10);
        topLine.addView(toggle, switchLp);
        card.addView(topLine, matchWrap());

        card.setOnClickListener(v -> toggle.toggle());

        TextView summaryView = new TextView(this);
        summaryView.setText(summary);
        summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        summaryView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams sumParams = matchWrap();
        sumParams.topMargin = dp(4);
        card.addView(summaryView, sumParams);

        registerRowKey(rowKey, card);
        group.addView(card, matchWrap());
        return card;
    }

    private void showTextInputDialog(
            String title,
            String hint,
            String initialValue,
            RamblerWaveformDialogs.SelectionConsumer onSave) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(20), dp(12), dp(20), dp(4));

        EditText input = new EditText(this);
        input.setHint(hint);
        input.setText(initialValue == null ? "" : initialValue);
        input.setSelection(input.getText().length());
        input.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setMinLines(3);
        input.setMaxLines(8);
        container.addView(input, matchWrap());

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(container)
                .setPositiveButton("Save", (ignored, which) ->
                        onSave.accept(input.getText() == null ? "" : input.getText().toString()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private static String describeSpacebarMode(String mode) {
        if (RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD.equals(mode)) {
            return "Push-to-Talk: keep holding the spacebar while speaking; releasing immediately stops & transcribes.";
        }
        if (RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE.equals(mode)) {
            return "Hands-free toggle: hold spacebar to start, lift your thumb and talk freely; stop via auto-stop, mic, or another long-press.";
        }
        return "Smart hybrid: quick release stays hands-free; keep holding while speaking (>0.6s) and release to stop & transcribe.";
    }

    private void showConfirmDialog(String title, String message, Runnable onConfirm) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Confirm", (ignored, which) -> onConfirm.run())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String formatDictionaryStatus(List<String> words) {
        if (words == null) {
            return "Store not ready yet — dictate once with Rambler to initialize MUSE_STATS.";
        }
        if (words.isEmpty()) {
            return "0 words stored.";
        }
        StringBuilder preview = new StringBuilder();
        int shown = Math.min(words.size(), PREVIEW_WORD_LIMIT);
        for (int i = 0; i < shown; i++) {
            if (i > 0) {
                preview.append(", ");
            }
            preview.append(words.get(i));
        }
        if (words.size() > shown) {
            preview.append(" (+" + (words.size() - shown) + " more)");
        }
        return words.size() + " word(s): " + preview;
    }

    private static String joinMiddleDot(List<String> parts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                sb.append(" · ");
            }
            sb.append(parts.get(i));
        }
        return sb.toString();
    }

    private String readTextFromUri(Uri uri) {
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) {
                return "";
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        } catch (Throwable err) {
            Log.w(TAG, "Failed to read imported file", err);
            return "";
        }
    }

    private boolean writeTextToUri(Uri uri, String content) {
        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
            if (out == null) {
                return false;
            }
            out.write(content.getBytes(StandardCharsets.UTF_8));
            out.flush();
            return true;
        } catch (Throwable err) {
            Log.w(TAG, "Failed to export file", err);
            return false;
        }
    }

    private void runAsync(Runnable task) {
        Thread worker = new Thread(task, "rambler-enhancements-ui-io");
        worker.setDaemon(true);
        worker.start();
    }

    private void toastOnMain(String message) {
        mainHandler.post(() -> showToast(message));
    }

    private void openExternalUrl(String url) {
        if (!RamblerPreferenceLauncher.openExternalUrl(this, url)) {
            showToast("Unable to open link.");
        }
    }

    private void showToast(String message) {
        try {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
            // Safe no-op in headless tests.
        }
    }

    private static String displayListening(String value) {
        for (int i = 0; i < LISTENING_VALUES.length; i++) {
            if (LISTENING_VALUES[i].equals(value)) {
                return LISTENING_LABELS[i];
            }
        }
        return LISTENING_LABELS[0];
    }

    private static String displayProcessing(String value) {
        for (int i = 0; i < PROCESSING_VALUES.length; i++) {
            if (PROCESSING_VALUES[i].equals(value)) {
                return PROCESSING_LABELS[i];
            }
        }
        return PROCESSING_LABELS[0];
    }

    private static String displayColor(String value, boolean isProcessingSlot) {
        String[] labels = isProcessingSlot ? PROCESSING_COLOR_LABELS : LISTENING_COLOR_LABELS;
        if (RamblerWaveformSettings.isHexDefault(value)) {
            return labels[0];
        }
        if (RamblerWaveformSettings.isThemeAuto(value)) {
            return labels[1];
        }
        for (int i = 2; i < COLOR_VALUES.length - 1; i++) {
            if (COLOR_VALUES[i].equals(value)) {
                return labels[i];
            }
        }
        return value;
    }

    private static String displayTuning(RamblerWaveformSettings.SettingsSnapshot snapshot) {
        if (snapshot == null || snapshot.isDefaultTuning()) {
            return "Default";
        }
        if (snapshot.isIosHaloGlow()
                && Math.abs(snapshot.getDotSpacingDp()
                        - RamblerWaveformSettings.DEFAULT_DOT_SPACING_DP) < 0.02f
                && Math.abs(snapshot.getGlowIntensity()
                        - RamblerWaveformSettings.DEFAULT_GLOW_INTENSITY) < 0.02f
                && Math.abs(snapshot.getVoiceResponse()
                        - RamblerWaveformSettings.DEFAULT_VOICE_RESPONSE) < 0.02f) {
            return "iOS halo";
        }
        return "Custom";
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return RamblerWaveformDialogs.dp(this, value);
    }
}
