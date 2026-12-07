// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketBackupDialog.java
// Java / Android API 26+ / Locket-styled bottom sheet for JSON settings backup & restore

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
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

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketBackupIO");
        t.setDaemon(true);
        return t;
    });

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private final Runnable onRestored;

    private View sheetContainer;
    private float dragStartRawY;
    private boolean isDraggingSheet;
    private boolean includeUnsentVault;

    LocketBackupDialog(Activity activity, Runnable onRestored) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = new LocketTheme(activity);
        this.ui = new LocketSheetComponents(theme);
        this.onRestored = onRestored;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);

        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setBackgroundColor(LocketTheme.COLOR_BACKDROP);
        backdrop.setOnClickListener(v -> dismiss());

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable sheetBg = new GradientDrawable();
        sheetBg.setColor(LocketTheme.COLOR_SHEET_BG);
        float r = theme.dp(26);
        sheetBg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        sheet.setBackground(sheetBg);
        sheet.setClickable(true);
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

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

        // Drag handle + Header (swipe down to dismiss)
        LinearLayout dragHandle = new LinearLayout(hostActivity);
        dragHandle.setOrientation(LinearLayout.VERTICAL);

        View handle = new View(hostActivity);
        GradientDrawable handleBg = new GradientDrawable();
        handleBg.setColor(LocketTheme.COLOR_WHITE_20);
        handleBg.setCornerRadius(theme.dp(3));
        handle.setBackground(handleBg);
        LinearLayout.LayoutParams handleLp = new LinearLayout.LayoutParams(theme.dp(40), theme.dp(4));
        handleLp.gravity = Gravity.CENTER_HORIZONTAL;
        handleLp.topMargin = theme.dp(10);
        handleLp.bottomMargin = theme.dp(8);
        handle.setLayoutParams(handleLp);
        dragHandle.addView(handle);

        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(4), theme.dp(16), theme.dp(12));

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("Sao lưu & khôi phục", "Backup & restore"));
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
                LocketI18n.tr("Lưu bản sao lưu ra tệp", "Save backup to file"),
                LocketI18n.tr("Xuất tệp cài đặt JSON qua trình chọn tệp Android", "Export settings JSON via Android file picker"),
                LocketTheme.COLOR_WHITE,
                this::exportToSafFile
        );
        ui.addActionRow(
                exportCard,
                "ic_share",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                LocketI18n.tr("Chia sẻ JSON sao lưu", "Share backup JSON"),
                LocketI18n.tr("Gửi bản sao lưu sang Ghi chú, Drive hoặc máy khác", "Send settings snapshot to Notes, Drive, or another device"),
                LocketTheme.COLOR_WHITE,
                this::shareBackupText
        );
        ui.addActionRow(
                exportCard,
                "ic_copy",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                LocketI18n.tr("Sao chép JSON vào bộ nhớ tạm", "Copy JSON to clipboard"),
                LocketI18n.tr("Chép toàn bộ JSON sao lưu để dán nhanh", "Copy full backup JSON for quick paste"),
                LocketTheme.COLOR_WHITE,
                this::copyBackupToClipboard
        );
        ui.addSection(content, LocketI18n.tr("XUẤT CÀI ĐẶT", "EXPORT SETTINGS"), exportCard);

        // 2. Import section
        LinearLayout importCard = ui.buildCard();
        ui.addActionRow(
                importCard,
                "ic_photo_library",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                LocketI18n.tr("Nhập từ tệp sao lưu", "Import from file"),
                LocketI18n.tr("Chọn tệp sao lưu .json đã xuất trước đó", "Pick a previously exported .json backup file"),
                LocketTheme.COLOR_WHITE,
                this::importFromSafFile
        );
        ui.addActionRow(
                importCard,
                "ic_copy_link",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                LocketI18n.tr("Khôi phục từ bộ nhớ tạm", "Restore from clipboard"),
                LocketI18n.tr("Kiểm tra và nhập JSON sao lưu đang có trong bộ nhớ tạm", "Validate and import backup JSON currently on your clipboard"),
                LocketTheme.COLOR_WHITE,
                this::importFromClipboard
        );
        ui.addSection(content, LocketI18n.tr("NHẬP CÀI ĐẶT", "IMPORT SETTINGS"), importCard);

        scroll.addView(content);
        sheet.addView(scroll);
        backdrop.addView(sheet);
        setContentView(backdrop);
        LocketSheetComponents.configureEdgeToEdgeWindow(this, false);
    }

    @Override
    protected void onStop() {
        LocketPatchesEntry.unregisterDialog(this);
        super.onStop();
    }

    private void addVaultToggleRow(LinearLayout card) {
        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));

        LinearLayout textCol = new LinearLayout(hostActivity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("Kèm kho tin nhắn thu hồi đã lưu", "Include saved unsent messages"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        title.setTypeface(theme.fontSemibold);
        textCol.addView(title);

        LocketUnsentStore.Stats stats = LocketUnsentStore.getStats();
        TextView sub = new TextView(hostActivity);
        sub.setText(LocketI18n.isVietnamese()
                ? (stats.unsentCount + " tin thu hồi, " + stats.cachedCount + " bộ đệm (mặc định tắt để bảo mật)")
                : (stats.unsentCount + " unsent, " + stats.cachedCount + " cached (off by default for privacy)"));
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

        card.addView(row);
    }

    private void runWithOptionalVaultAuth(boolean withVault, Runnable action) {
        if (!withVault) {
            action.run();
            return;
        }
        LocketAppLock.authenticateAction(
                hostActivity,
                LocketI18n.tr("Xác thực xuất kho tin thu hồi", "Authenticate vault export"),
                LocketI18n.tr("Xác nhận danh tính trước khi xuất tin nhắn đã thu hồi", "Verify identity before exporting saved unsent messages"),
                action
        );
    }

    private void exportToSafFile() {
        final boolean withVault = includeUnsentVault;
        runWithOptionalVaultAuth(withVault, () -> {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/json");
            intent.putExtra(Intent.EXTRA_TITLE, LocketBackupManager.DEFAULT_FILENAME);
            LocketResultActivity.launch(hostActivity, intent, (resultCode, data) -> {
                if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
                    return;
                }
                final Uri uri = data.getData();
                // Open the SAF OutputStream synchronously BEFORE LocketResultActivity finishes so
                // Android 15 transient URI grants are never revoked before the worker thread starts.
                final OutputStream openedOs;
                try {
                    openedOs = openOutputStreamCompat(uri);
                } catch (IOException | RuntimeException ex) {
                    LocketPatchesLogger.warn("Backup", "Failed opening SAF backup stream: " + ex.getMessage());
                    postToast(LocketI18n.tr("Lưu bản sao lưu thất bại: ", "Backup save failed: ") + ex.getMessage());
                    return;
                }
                if (openedOs == null) {
                    postToast(LocketI18n.tr("Không thể mở tệp để ghi dữ liệu", "Could not open file for writing"));
                    return;
                }
                IO_EXECUTOR.execute(() -> {
                    try (OutputStream os = openedOs) {
                        String json = LocketBackupManager.exportBackupJson(hostActivity, withVault);
                        os.write(json.getBytes(StandardCharsets.UTF_8));
                        os.flush();
                        postToast(LocketI18n.tr("Đã lưu tệp sao lưu cài đặt", "Saved settings backup"));
                    } catch (IOException | RuntimeException ex) {
                        LocketPatchesLogger.warn("Backup", "Failed writing SAF backup: " + ex.getMessage());
                        postToast(LocketI18n.tr("Lưu bản sao lưu thất bại: ", "Backup save failed: ") + ex.getMessage());
                    }
                });
            });
        });
    }

    private OutputStream openOutputStreamCompat(Uri uri) throws IOException {
        try {
            return hostActivity.getContentResolver().openOutputStream(uri, "wt");
        } catch (IllegalArgumentException unsupportedMode) {
            return hostActivity.getContentResolver().openOutputStream(uri, "w");
        }
    }

    private void shareBackupText() {
        final boolean withVault = includeUnsentVault;
        runWithOptionalVaultAuth(withVault, () -> {
            String json = LocketBackupManager.exportBackupJson(hostActivity, withVault);
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_SUBJECT, LocketBackupManager.DEFAULT_FILENAME);
            share.putExtra(Intent.EXTRA_TEXT, json);
            try {
                hostActivity.startActivity(Intent.createChooser(share, LocketI18n.tr("Chia sẻ bản sao lưu Locket X0R", "Share Locket Patches backup")));
            } catch (RuntimeException ex) {
                LocketPatchesLogger.warn("Backup", "Share backup failed: " + ex.getMessage());
                toast(LocketI18n.tr("Không có ứng dụng hỗ trợ chia sẻ bản sao lưu", "No app available to share backup"));
            }
        });
    }

    private void copyBackupToClipboard() {
        final boolean withVault = includeUnsentVault;
        runWithOptionalVaultAuth(withVault, () -> {
            String json = LocketBackupManager.exportBackupJson(hostActivity, withVault);
            try {
                ClipboardManager cm = (ClipboardManager) hostActivity.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    ClipData clip = ClipData.newPlainText("Locket Patches Backup", json);
                    if (android.os.Build.VERSION.SDK_INT >= 24) {
                        android.os.PersistableBundle extras = new android.os.PersistableBundle();
                        extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                        clip.getDescription().setExtras(extras);
                    }
                    cm.setPrimaryClip(clip);
                    toast(LocketI18n.tr("Đã sao chép JSON sao lưu vào bộ nhớ tạm", "Copied backup JSON to clipboard"));
                }
            } catch (RuntimeException ex) {
                toast(LocketI18n.tr("Sao chép bộ nhớ tạm thất bại", "Clipboard copy failed"));
            }
        });
    }

    private void importFromSafFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/json", "text/plain"});
        LocketResultActivity.launch(hostActivity, intent, (resultCode, data) -> {
            if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
                return;
            }
            final Uri uri = data.getData();
            // Open the SAF InputStream synchronously BEFORE LocketResultActivity finishes so
            // Android 15 transient URI grants are never revoked before the worker thread starts.
            final InputStream openedIs;
            try {
                openedIs = hostActivity.getContentResolver().openInputStream(uri);
            } catch (IOException | RuntimeException ex) {
                LocketPatchesLogger.warn("Backup", "Failed opening SAF backup input: " + ex.getMessage());
                postToast(LocketI18n.tr("Nhập sao lưu thất bại: ", "Import failed: ") + ex.getMessage());
                return;
            }
            if (openedIs == null) {
                postToast(LocketI18n.tr("Không thể đọc tệp đã chọn", "Could not read selected file"));
                return;
            }
            IO_EXECUTOR.execute(() -> {
                try (InputStream is = openedIs;
                     ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                    byte[] buf = new byte[4096];
                    int n;
                    int total = 0;
                    while ((n = is.read(buf)) >= 0) {
                        total += n;
                        if (total > 2 * 1024 * 1024) {
                            postToast(LocketI18n.tr("Tệp sao lưu quá lớn (> 2 MB)", "Backup file too large (> 2 MB)"));
                            return;
                        }
                        baos.write(buf, 0, n);
                    }
                    final String raw = new String(baos.toByteArray(), StandardCharsets.UTF_8);
                    final LocketBackupManager.ImportPlan plan = LocketBackupManager.parseBackupJson(raw);
                    runOnUiSafe(() -> confirmAndApplyPlan(plan));
                } catch (IOException | RuntimeException ex) {
                    LocketPatchesLogger.warn("Backup", "Failed reading SAF backup: " + ex.getMessage());
                    postToast(LocketI18n.tr("Nhập sao lưu thất bại: ", "Import failed: ") + ex.getMessage());
                }
            });
        });
    }

    private void importFromClipboard() {
        try {
            ClipboardManager cm = (ClipboardManager) hostActivity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) {
                toast(LocketI18n.tr("Bộ nhớ tạm đang trống", "Clipboard is empty"));
                return;
            }
            ClipData clip = cm.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) {
                toast(LocketI18n.tr("Bộ nhớ tạm đang trống", "Clipboard is empty"));
                return;
            }
            CharSequence text = clip.getItemAt(0).coerceToText(hostActivity);
            if (text != null && text.length() > 2 * 1024 * 1024) {
                toast(LocketI18n.tr("Dữ liệu sao lưu quá lớn (> 2 MB)", "Clipboard backup too large (> 2 MB)"));
                return;
            }
            final String raw = text == null ? "" : text.toString();
            IO_EXECUTOR.execute(() -> {
                try {
                    final LocketBackupManager.ImportPlan plan = LocketBackupManager.parseBackupJson(raw);
                    runOnUiSafe(() -> confirmAndApplyPlan(plan));
                } catch (RuntimeException ex) {
                    LocketPatchesLogger.warn("Backup", "Backup validation failed: " + ex.getMessage());
                    postToast(ex.getMessage() != null ? ex.getMessage() : LocketI18n.tr("JSON sao lưu không hợp lệ", "Invalid backup JSON"));
                }
            });
        } catch (RuntimeException ex) {
            toast(LocketI18n.tr("Không thể đọc bộ nhớ tạm", "Could not read clipboard"));
        }
    }

    private void confirmAndApplyPlan(final LocketBackupManager.ImportPlan plan) {
        if (hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        StringBuilder msg = new StringBuilder();
        msg.append(LocketI18n.tr("Khôi phục ", "Restore ")).append(plan.summaryLine()).append("?");
        if (plan.bundleVersion != null && !plan.bundleVersion.isEmpty()) {
            msg.append(LocketI18n.tr("\n\nPhiên bản bản vá nguồn: v", "\n\nSource bundle: v")).append(plan.bundleVersion);
        }
        msg.append(LocketI18n.tr(
                "\n\nCác công tắc và tùy chọn Locket X0R hiện tại sẽ được thay thế.",
                "\n\nExisting Locket Patches toggles and options will be replaced."
        ));
        new AlertDialog.Builder(hostActivity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(LocketI18n.tr("Khôi phục bản sao lưu cài đặt?", "Restore settings backup?"))
                .setMessage(msg.toString())
                .setNegativeButton(LocketI18n.tr("Hủy", "Cancel"), null)
                .setPositiveButton(LocketI18n.tr("Khôi phục", "Restore"), (d, which) ->
                        LocketAppLock.authenticateAction(
                                hostActivity,
                                LocketI18n.tr("Xác thực khôi phục cài đặt", "Authenticate backup restore"),
                                LocketI18n.tr("Xác nhận danh tính trước khi ghi đè cài đặt hiện tại", "Verify identity before replacing current settings"),
                                () -> IO_EXECUTOR.execute(() -> {
                                    try {
                                        LocketBackupManager.applyImportPlan(hostActivity, plan);
                                        runOnUiSafe(() -> {
                                            toast(LocketI18n.tr("Đã khôi phục: ", "Restored: ") + plan.summaryLine());
                                            if (isShowing()) {
                                                dismiss();
                                            }
                                            if (onRestored != null) {
                                                onRestored.run();
                                            }
                                        });
                                    } catch (RuntimeException ex) {
                                        LocketPatchesLogger.warn("Backup", "Backup restore failed: " + ex.getMessage());
                                        postToast(ex.getMessage() != null ? ex.getMessage() : LocketI18n.tr("Khôi phục thất bại", "Restore failed"));
                                    }
                                })
                        ))
                .show();
    }

    private void runOnUiSafe(Runnable action) {
        if (hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        hostActivity.runOnUiThread(() -> {
            if (!hostActivity.isFinishing() && !hostActivity.isDestroyed()) {
                action.run();
            }
        });
    }

    private void postToast(String message) {
        runOnUiSafe(() -> toast(message));
    }

    private void toast(String message) {
        Toast.makeText(hostActivity, message, Toast.LENGTH_SHORT).show();
    }

    @SuppressWarnings("deprecation")
    private static void applyLegacySystemBarColors(Window window) {
        window.setStatusBarColor(0x00000000);
        window.setNavigationBarColor(LocketTheme.COLOR_SHEET_BG);
    }

    @SuppressWarnings("deprecation")
    private static int legacyBottomInset(WindowInsets insets) {
        return insets.getSystemWindowInsetBottom();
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
