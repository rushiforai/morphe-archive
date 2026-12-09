// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketBackupDialog.java
// Java / Android API 26+ / Locket-styled bottom sheet for JSON settings backup & restore

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.TransactionTooLargeException;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Bottom sheet launched from {@link LocketPatchesDialog} ("Backup & restore settings") offering
 * JSON export (Save to file via SAF, Share text, Copy to clipboard) with an opt-in checkbox for
 * saved Anti-unsend DM messages, plus validated atomic import (Pick JSON file via SAF or Paste
 * from clipboard).
 */
final class LocketBackupDialog extends Dialog {

    private static final int MAX_IMPORT_BYTES = LocketBackupManager.MAX_BACKUP_BYTES;

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketBackupIO");
        t.setDaemon(true);
        return t;
    });

    private final Activity hostActivity;
    private final Context appContext;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private final Runnable onRestored;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private View backdropView;
    private View sheetContainer;
    private float dragStartRawY;
    private boolean isDraggingSheet;
    private boolean includeUnsentVault;

    LocketBackupDialog(Activity activity, Runnable onRestored) {
        this(activity, null, onRestored);
    }

    LocketBackupDialog(Activity activity, LocketTheme theme, Runnable onRestored) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.appContext = activity.getApplicationContext();
        this.theme = theme != null ? theme : new LocketTheme(activity);
        this.ui = new LocketSheetComponents(this.theme);
        this.onRestored = onRestored;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        LocketUnsentStore.init(this.appContext);
        buildUi();
    }

    @Override
    public void show() {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        try {
            super.show();
            LocketLifecycle.registerDialog(this);
        } catch (RuntimeException t) {
            LocketLifecycle.unregisterDialog(this);
            LocketPatchesLogger.warn("Dialog", "LocketBackupDialog show failed: " + t.getClass().getSimpleName());
        }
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
        LocketSheetComponents.animateSheetEntrance(sheetContainer, theme.dp(48), 190L);
    }

    private void buildUi() {
        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());
        this.backdropView = backdrop;

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setBackground(theme.buildSheetBackground());
        sheet.setClickable(true);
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
        title.setText("Backup & restore");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(theme.fontBold);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);

        View closeBtn = ui.buildCloseButton("Close backup and restore", this::dismiss);
        header.addView(closeBtn);
        dragHandle.addView(header);
        attachSwipeToDismiss(dragHandle);
        sheet.addView(dragHandle);

        ScrollView scroll = new ScrollView(hostActivity);
        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(16), 0, theme.dp(16), theme.dp(24));

        // 1. Export section
        LinearLayout exportCard = ui.buildCard();
        addVaultToggleRow(exportCard);
        ui.addActionRow(
                exportCard,
                "ic_save",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                "Save backup to file",
                "Export settings JSON via Android file picker",
                LocketTheme.COLOR_WHITE,
                this::exportToSafFile
        );
        ui.addActionRow(
                exportCard,
                "ic_share",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                "Share backup JSON",
                "Send settings snapshot to Notes, Drive, or another device",
                LocketTheme.COLOR_WHITE,
                this::shareBackupText
        );
        ui.addActionRow(
                exportCard,
                "ic_copy",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                "Copy JSON to clipboard",
                "Copy full backup JSON for quick paste",
                LocketTheme.COLOR_WHITE,
                this::copyBackupToClipboard
        );
        ui.addSection(content, "EXPORT SETTINGS", exportCard);

        // 2. Import section
        LinearLayout importCard = ui.buildCard();
        ui.addActionRow(
                importCard,
                "ic_photo_library",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                "Import from file",
                "Pick a previously exported .json backup file",
                LocketTheme.COLOR_WHITE,
                this::importFromSafFile
        );
        ui.addActionRow(
                importCard,
                "ic_copy_link",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                "Restore from clipboard",
                "Validate and import backup JSON currently on your clipboard",
                LocketTheme.COLOR_WHITE,
                this::importFromClipboard
        );
        ui.addSection(content, "IMPORT SETTINGS", importCard);

        scroll.addView(content);
        sheet.addView(scroll);
        backdrop.addView(sheet);
        setContentView(backdrop);
    }

    private void addVaultToggleRow(LinearLayout card) {
        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(theme.dp(48));
        row.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));
        row.setBackground(theme.buildRowRipple());

        LinearLayout textCol = new LinearLayout(hostActivity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(hostActivity);
        title.setText("Include saved unsent messages");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        title.setTypeface(theme.fontSemibold);
        textCol.addView(title);

        LocketUnsentStore.Stats stats = LocketUnsentStore.getStats();
        TextView sub = new TextView(hostActivity);
        sub.setText(stats.unsentCount + " unsent, " + stats.cachedCount + " cached (off by default for privacy)");
        sub.setTextColor(LocketTheme.COLOR_WHITE_50);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        sub.setTypeface(theme.fontMedium);
        sub.setPadding(0, theme.dp(2), theme.dp(8), 0);
        textCol.addView(sub);
        row.addView(textCol);

        LocketToggleView toggle = new LocketToggleView(hostActivity, includeUnsentVault, true);
        toggle.setOnToggleListener(checked -> includeUnsentVault = checked);
        row.setOnClickListener(v -> toggle.toggle());
        row.addView(toggle);
        LocketSheetComponents.bindSwitchAccessibility(row, toggle, null);

        card.addView(row);
    }

    private void exportToSafFile() {
        final boolean withVault = includeUnsentVault;
        if (withVault) {
            LocketAppLock.authenticateAction(
                    hostActivity,
                    "Export unsent messages vault",
                    () -> performExportToSafFile(true)
            );
            return;
        }
        performExportToSafFile(false);
    }

    private void performExportToSafFile(final boolean withVault) {
        Activity launchHost = resolveLiveHostActivity();
        if (launchHost == null) {
            return;
        }
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        intent.putExtra(Intent.EXTRA_TITLE, LocketBackupManager.DEFAULT_FILENAME);
        LocketResultActivity.launch(launchHost, intent, (resultCode, data) -> {
            if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
                return;
            }
            final Uri uri = data.getData();
            IO_EXECUTOR.execute(() -> {
                try {
                    String json = LocketBackupManager.exportBackupJson(appContext, withVault);
                    try (OutputStream os = openOutputStreamCompat(uri)) {
                        if (os == null) {
                            postToast("Could not open file for writing");
                            return;
                        }
                        os.write(json.getBytes(StandardCharsets.UTF_8));
                        os.flush();
                        postToast("Saved settings backup");
                    }
                } catch (IOException | RuntimeException ex) {
                    LocketPatchesLogger.warn("Backup", "Failed writing SAF backup: " + ex.getMessage());
                    postToast("Backup save failed: " + ex.getMessage());
                }
            });
        });
    }

    private OutputStream openOutputStreamCompat(Uri uri) throws IOException {
        try {
            return appContext.getContentResolver().openOutputStream(uri, "wt");
        } catch (IllegalArgumentException unsupportedMode) {
            return appContext.getContentResolver().openOutputStream(uri, "w");
        }
    }

    private void shareBackupText() {
        final boolean withVault = includeUnsentVault;
        if (withVault) {
            LocketAppLock.authenticateAction(
                    hostActivity,
                    "Share unsent messages vault",
                    () -> performShareBackupText(true)
            );
            return;
        }
        performShareBackupText(false);
    }

    private void performShareBackupText(final boolean withVault) {
        IO_EXECUTOR.execute(() -> {
            String json = null;
            try {
                json = LocketBackupManager.exportBackupJson(appContext, withVault);
                final String payload = json;
                mainHandler.post(() -> {
                    Activity liveHost = resolveLiveHostActivity();
                    if (liveHost == null) {
                        return;
                    }
                    try {
                        Intent share = new Intent(Intent.ACTION_SEND);
                        share.setType("text/plain");
                        share.putExtra(Intent.EXTRA_SUBJECT, LocketBackupManager.DEFAULT_FILENAME);
                        share.putExtra(Intent.EXTRA_TEXT, payload);
                        liveHost.startActivity(Intent.createChooser(share, "Share Akira Patches backup"));
                    } catch (RuntimeException ex) {
                        LocketPatchesLogger.warn("Backup", "Share backup failed: " + ex.getMessage());
                        if (isOversizedPayloadFailure(ex, payload)) {
                            toast("Backup too large to share as text — use \"Save backup to file\"");
                        } else {
                            toast("Could not share backup — try \"Save backup to file\"");
                        }
                    }
                });
            } catch (RuntimeException ex) {
                LocketPatchesLogger.warn("Backup", "Share backup failed: " + ex.getMessage());
                if (isOversizedPayloadFailure(ex, json)) {
                    postToast("Backup too large to share as text — use \"Save backup to file\"");
                } else {
                    postToast("Could not share backup — try \"Save backup to file\"");
                }
            }
        });
    }

    private void copyBackupToClipboard() {
        final boolean withVault = includeUnsentVault;
        if (withVault) {
            LocketAppLock.authenticateAction(
                    hostActivity,
                    "Copy unsent messages vault",
                    () -> performCopyBackupToClipboard(true)
            );
            return;
        }
        performCopyBackupToClipboard(false);
    }

    private void performCopyBackupToClipboard(final boolean withVault) {
        IO_EXECUTOR.execute(() -> {
            String json = null;
            try {
                json = LocketBackupManager.exportBackupJson(appContext, withVault);
                final String payload = json;
                mainHandler.post(() -> {
                    try {
                        Activity liveHost = resolveLiveHostActivity();
                        Context targetCtx = liveHost != null ? liveHost : appContext;
                        ClipboardManager cm = (ClipboardManager) targetCtx.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("Akira Patches Backup", payload));
                            toast("Copied backup JSON to clipboard");
                        } else {
                            toast("Clipboard unavailable");
                        }
                    } catch (RuntimeException ex) {
                        LocketPatchesLogger.warn("Backup", "Copy backup to clipboard failed: " + ex.getMessage());
                        if (isOversizedPayloadFailure(ex, payload)) {
                            toast("Backup too large for clipboard — use \"Save backup to file\"");
                        } else {
                            toast("Clipboard copy failed: " + (ex.getMessage() != null ? ex.getMessage() : "unexpected error"));
                        }
                    }
                });
            } catch (RuntimeException ex) {
                LocketPatchesLogger.warn("Backup", "Copy backup to clipboard failed: " + ex.getMessage());
                if (isOversizedPayloadFailure(ex, json)) {
                    postToast("Backup too large for clipboard — use \"Save backup to file\"");
                } else {
                    postToast("Clipboard copy failed: " + (ex.getMessage() != null ? ex.getMessage() : "unexpected error"));
                }
            }
        });
    }

    private static boolean isOversizedPayloadFailure(Throwable ex, String json) {
        Throwable cursor = ex;
        while (cursor != null) {
            if (cursor instanceof TransactionTooLargeException) {
                return true;
            }
            String msg = cursor.getMessage();
            if (msg != null && msg.contains("TransactionTooLarge")) {
                return true;
            }
            cursor = cursor.getCause();
        }
        return json != null && json.length() > 256 * 1024;
    }

    private void importFromSafFile() {
        Activity launchHost = resolveLiveHostActivity();
        if (launchHost == null) {
            return;
        }
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/json", "text/plain"});
        LocketResultActivity.launch(launchHost, intent, (resultCode, data) -> {
            if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
                return;
            }
            final Uri uri = data.getData();
            IO_EXECUTOR.execute(() -> {
                try (InputStream is = appContext.getContentResolver().openInputStream(uri);
                     ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                    if (is == null) {
                        postToast("Could not read selected file");
                        return;
                    }
                    byte[] buf = new byte[4096];
                    int n;
                    int total = 0;
                    while ((n = is.read(buf)) >= 0) {
                        total += n;
                        if (total > MAX_IMPORT_BYTES) {
                            postToast("Backup file too large (> 2 MB)");
                            return;
                        }
                        baos.write(buf, 0, n);
                    }
                    final String raw = new String(baos.toByteArray(), StandardCharsets.UTF_8);
                    final LocketBackupManager.ImportPlan plan = LocketBackupManager.parseBackupJson(raw);
                    mainHandler.post(() -> confirmAndApplyPlan(plan));
                } catch (IOException | RuntimeException ex) {
                    LocketPatchesLogger.warn("Backup", "Failed reading SAF backup: " + ex.getMessage());
                    postToast("Import failed: " + ex.getMessage());
                }
            });
        });
    }

    private void importFromClipboard() {
        try {
            ClipboardManager cm = (ClipboardManager) appContext.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) {
                toast("Clipboard is empty");
                return;
            }
            ClipData clip = cm.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) {
                toast("Clipboard is empty");
                return;
            }
            CharSequence text = clip.getItemAt(0).coerceToText(appContext);
            if (text != null && text.length() > MAX_IMPORT_BYTES) {
                toast("Clipboard backup too large (> 2 MB)");
                return;
            }
            final String raw = text == null ? "" : text.toString();
            if (raw.getBytes(StandardCharsets.UTF_8).length > MAX_IMPORT_BYTES) {
                toast("Clipboard backup too large (> 2 MB)");
                return;
            }
            IO_EXECUTOR.execute(() -> {
                try {
                    final LocketBackupManager.ImportPlan plan = LocketBackupManager.parseBackupJson(raw);
                    mainHandler.post(() -> confirmAndApplyPlan(plan));
                } catch (RuntimeException ex) {
                    LocketPatchesLogger.warn("Backup", "Backup validation failed: " + ex.getMessage());
                    postToast(ex.getMessage() != null ? ex.getMessage() : "Invalid backup JSON");
                }
            });
        } catch (RuntimeException ex) {
            toast("Could not read clipboard");
        }
    }

    private void confirmAndApplyPlan(final LocketBackupManager.ImportPlan plan) {
        final Activity liveHost = resolveLiveHostActivity();
        if (liveHost == null) {
            Toast.makeText(
                    appContext,
                    "Return to Locket to confirm settings restore",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }
        StringBuilder msg = new StringBuilder();
        msg.append("Restore ").append(plan.summaryLine()).append("?");
        if (plan.bundleVersion != null && !plan.bundleVersion.isEmpty()) {
            msg.append("\n\nSource bundle: v").append(plan.bundleVersion);
        }
        msg.append("\n\nExisting Akira Patches toggles and options will be replaced.");
        LocketSheetComponents sheetUi = (liveHost == hostActivity)
                ? ui
                : new LocketSheetComponents(new LocketTheme(liveHost));
        sheetUi.showConfirmSheet(
                liveHost,
                "Restore settings backup?",
                msg.toString(),
                "Restore",
                false,
                "Cancel",
                () -> {
                    Activity authHost = resolveLiveHostActivity();
                    if (authHost == null) {
                        postToast("Restore cancelled — reopen Locket to confirm");
                        return;
                    }
                    if (LocketAppLock.isActionAuthRequired(authHost)) {
                        LocketAppLock.authenticateAction(
                                authHost,
                                "Restore settings backup",
                                () -> applyImportPlanAsync(plan)
                        );
                    } else {
                        applyImportPlanAsync(plan);
                    }
                }
        );
    }

    private void applyImportPlanAsync(final LocketBackupManager.ImportPlan plan) {
        IO_EXECUTOR.execute(() -> {
            try {
                LocketBackupManager.applyImportPlan(appContext, plan);
                mainHandler.post(() -> {
                    Activity liveHost = resolveLiveHostActivity();
                    Toast.makeText(
                            liveHost != null ? liveHost : appContext,
                            "Restored: " + plan.summaryLine(),
                            Toast.LENGTH_SHORT
                    ).show();
                    dismiss();
                    if (liveHost != null && onRestored != null) {
                        if (liveHost == hostActivity) {
                            onRestored.run();
                        } else {
                            LocketPatchesEntry.dismissIfShowing();
                            LocketPatchesEntry.show(liveHost);
                        }
                    }
                });
            } catch (RuntimeException ex) {
                LocketPatchesLogger.warn("Backup", "Backup restore failed: " + ex.getMessage());
                postToast(ex.getMessage() != null ? ex.getMessage() : "Restore failed");
            }
        });
    }

    private Activity resolveLiveHostActivity() {
        if (hostActivity != null && !hostActivity.isFinishing() && !hostActivity.isDestroyed()) {
            return hostActivity;
        }
        return LocketPatchesEntry.getCurrentActivity();
    }

    private void postToast(final String message) {
        mainHandler.post(() -> {
            Activity liveHost = resolveLiveHostActivity();
            Toast.makeText(liveHost != null ? liveHost : appContext, message, Toast.LENGTH_SHORT).show();
        });
    }

    private void toast(String message) {
        Activity liveHost = resolveLiveHostActivity();
        Toast.makeText(liveHost != null ? liveHost : appContext, message, Toast.LENGTH_SHORT).show();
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
                        LocketSheetComponents.animateSheetDismiss(sheetContainer, this::dismiss);
                    } else {
                        LocketSheetComponents.animateSheetSnapBack(sheetContainer);
                    }
                    return true;
                default:
                    return false;
            }
        });
    }
}
