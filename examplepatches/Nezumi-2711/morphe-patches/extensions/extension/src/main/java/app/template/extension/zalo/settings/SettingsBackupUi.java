package app.template.extension.zalo.settings;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.ui.ZaloForm;
import app.template.extension.zalo.ui.ZaloUi;

/** The "Backup & restore" group of the Nezumi page: export or import {@link SettingsBackup} by file or clipboard. */
final class SettingsBackupUi {
    private SettingsBackupUi() { }

    private static final String TAG = "SettingsBackupUi";
    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    static void addRows(LinearLayout list, Context context, boolean darkMode, boolean vi) {
        ZaloUi.addGroup(list, context, vi ? "Sao lưu & khôi phục" : "Backup & restore", darkMode);
        addRow(list, context, SearchIndex.of("backup_export_file"), "download", darkMode,
            () -> askExport(context, darkMode, vi, (sensitive, notes) -> exportToFile(context, darkMode, vi, sensitive, notes)));
        addRow(list, context, SearchIndex.of("backup_import_file"), "folder_open", darkMode,
            () -> importFromFile(context, darkMode, vi));
        addRow(list, context, SearchIndex.of("backup_copy_clipboard"), "my_documents", darkMode,
            () -> askExport(context, darkMode, vi, (sensitive, notes) -> copyToClipboard(context, vi, sensitive, notes)));
        addRow(list, context, SearchIndex.of("backup_paste_clipboard"), "edit_text", darkMode,
            () -> importFromClipboard(context, darkMode, vi));
    }

    private static void addRow(LinearLayout list, Context context, SearchIndex.Entry entry, String icon, boolean darkMode, Runnable action) {
        View row = SearchIndex.row(context, entry, ZaloUi.icon(context, icon, darkMode), false, darkMode, null);
        row.setOnClickListener(view -> {
            try {
                action.run();
            } catch (RuntimeException failure) {
                NezumiLog.e(Patch.CORE, TAG, "backup action failed", failure);
                toast(context, failure, null);
            }
        });
        list.addView(row);
    }

    private interface SensitiveChoice {
        void chosen(boolean sensitive, boolean notes);
    }

    /** Export options: "include notes" (on by default) and "include sensitive info" (off by default); neither is remembered. */
    private static void askExport(Context context, boolean darkMode, boolean vi, SensitiveChoice choice) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = ZaloForm.box(context, darkMode);
        box.addView(ZaloForm.heading(context, darkMode, vi ? "Xuất cài đặt" : "Export settings"));
        TextView body = ZaloUi.text(context, vi
            ? "Gồm cài đặt Nezumi và cấu hình ZVault. Không gồm tệp phông chữ, biểu tượng, âm thanh tùy chỉnh."
            : "Includes Nezumi settings and ZVault configuration. Custom font, icon and sound files are not included.", darkMode);
        body.setTextColor(ZaloUi.secondaryText(darkMode));
        box.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        CheckBox includeNotes = new CheckBox(context);
        includeNotes.setText(vi ? "Bao gồm ghi chú" : "Include notes");
        includeNotes.setTextColor(ZaloUi.primaryText(context, darkMode));
        includeNotes.setChecked(true);
        box.addView(includeNotes);
        CheckBox include = new CheckBox(context);
        include.setText(vi ? "Gồm thông tin nhạy cảm" : "Include sensitive info");
        include.setTextColor(ZaloUi.primaryText(context, darkMode));
        box.addView(include);
        TextView warning = ZaloUi.text(context, vi
            ? "Máy chủ S3 (khóa truy cập, khóa bí mật), muối kho và danh sách chat bị khóa sẽ được lưu dạng văn bản thuần. Hãy giữ tệp an toàn."
            : "The S3 server (access and secret keys), vault salt and locked chats list are written as plain text. Keep the file safe.", darkMode);
        warning.setTextColor(ZaloForm.ERROR_COLOR);
        warning.setTextSize(13);
        warning.setVisibility(View.GONE);
        box.addView(warning);
        include.setOnCheckedChangeListener((button, checked) -> warning.setVisibility(checked ? View.VISIBLE : View.GONE));
        LinearLayout actions = new LinearLayout(context);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        TextView cancel = ZaloUi.button(context, vi ? "Hủy" : "Cancel", false, darkMode);
        TextView export = ZaloUi.button(context, vi ? "Xuất" : "Export", true, darkMode);
        actions.addView(cancel);
        LinearLayout.LayoutParams exportParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        exportParams.leftMargin = ZaloUi.px(context, 8);
        actions.addView(export, exportParams);
        LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionParams.topMargin = ZaloUi.px(context, 12);
        box.addView(actions, actionParams);
        cancel.setOnClickListener(view -> dialog.dismiss());
        export.setOnClickListener(view -> {
            dialog.dismiss();
            choice.chosen(include.isChecked(), includeNotes.isChecked());
        });
        ZaloForm.showDialog(dialog, box, context);
    }

    private static String stamp() {
        return new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date());
    }

    private static void exportToFile(Context context, boolean darkMode, boolean vi, boolean sensitive, boolean notes) {
        boolean started = DocumentPicker.create(context, "nezumi-settings-" + stamp() + ".json", "application/json", uri ->
            runAsync(() -> {
                String json = SettingsBackup.export(context, sensitive, notes);
                try (OutputStream out = context.getContentResolver().openOutputStream(uri, "wt")) {
                    if (out == null) throw new java.io.IOException("no output stream");
                    out.write(json.getBytes(StandardCharsets.UTF_8));
                }
                return null;
            }, ignored -> toast(context, null, vi ? "Đã xuất cài đặt" : "Settings exported"), failure -> {
                NezumiLog.e(Patch.CORE, TAG, "export to file failed", failure);
                toast(context, failure, vi ? "Không thể xuất cài đặt" : "Unable to export settings");
            }));
        if (!started) toast(context, null, vi ? "Không thể mở trình chọn tệp" : "Cannot open the file picker");
    }

    private static void copyToClipboard(Context context, boolean vi, boolean sensitive, boolean notes) {
        runAsync(() -> SettingsBackup.export(context, sensitive, notes), json -> {
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard == null) {
                toast(context, null, vi ? "Không truy cập được bộ nhớ tạm" : "Clipboard unavailable");
                return;
            }
            ClipData clip = ClipData.newPlainText("Nezumi settings", json);
            if (sensitive) {
                // ClipDescription.EXTRA_IS_SENSITIVE (API 33): hides the secret from the clipboard preview.
                android.os.PersistableBundle extras = new android.os.PersistableBundle();
                extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                clip.getDescription().setExtras(extras);
            }
            clipboard.setPrimaryClip(clip);
            toast(context, null, vi ? "Đã sao chép cài đặt" : "Settings copied");
        }, failure -> {
            NezumiLog.e(Patch.CORE, TAG, "copy to clipboard failed", failure);
            toast(context, failure, vi ? "Không thể sao chép cài đặt" : "Unable to copy settings");
        });
    }

    private static void importFromFile(Context context, boolean darkMode, boolean vi) {
        boolean started = DocumentPicker.open(context, "*/*", uri -> runAsync(() -> read(context, uri),
            text -> confirmRestore(context, darkMode, vi, text), failure -> {
                NezumiLog.e(Patch.CORE, TAG, "reading the backup file failed", failure);
                toast(context, failure, vi ? "Không thể đọc tệp" : "Unable to read the file");
            }));
        if (!started) toast(context, null, vi ? "Không thể mở trình chọn tệp" : "Cannot open the file picker");
    }

    private static void importFromClipboard(Context context, boolean darkMode, boolean vi) {
        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = clipboard == null ? null : clipboard.getPrimaryClip();
        CharSequence text = clip == null || clip.getItemCount() == 0 ? null : clip.getItemAt(0).coerceToText(context);
        if (text == null || text.length() == 0) {
            toast(context, null, vi ? "Bộ nhớ tạm trống" : "The clipboard is empty");
            return;
        }
        confirmRestore(context, darkMode, vi, text.toString());
    }

    private static String read(Context context, Uri uri) throws java.io.IOException {
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) throw new java.io.IOException("no input stream");
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            int count;
            while ((count = in.read(chunk)) != -1) {
                if (buffer.size() + count > MAX_BYTES) throw new java.io.IOException("file too large");
                buffer.write(chunk, 0, count);
            }
            return buffer.toString("UTF-8");
        }
    }

    private static void confirmRestore(Context context, boolean darkMode, boolean vi, String text) {
        SettingsBackup.Backup backup;
        try {
            backup = SettingsBackup.parse(text);
        } catch (org.json.JSONException invalid) {
            toast(context, null, vi ? "Đây không phải bản sao lưu cài đặt Nezumi" : "This is not a Nezumi settings backup");
            return;
        }
        SettingsBackup.Backup parsed = backup;
        int notes = parsed.noteCount();
        String message = vi
            ? "Áp dụng " + parsed.accepted + " cài đặt từ bản sao lưu (phiên bản " + parsed.patchVersion
                + ") vào máy này? Cài đặt có trong bản sao lưu sẽ ghi đè cài đặt hiện tại; các cài đặt khác giữ nguyên."
                + (notes > 0 ? "\n\nBản sao lưu có " + notes + " ghi chú. Với mỗi cuộc trò chuyện, ghi chú mới hơn được giữ; ghi chú chỉ có ở một bên cũng được giữ lại." : "")
            : "Apply " + parsed.accepted + " settings from this backup (version " + parsed.patchVersion
                + ")? Settings in the backup overwrite the current ones; everything else is kept."
                + (notes > 0 ? "\n\nThe backup has " + notes + " notes. For each chat the newer note wins; notes found on one side only are kept." : "");
        ZaloUi.confirm(context, darkMode, vi ? "Khôi phục cài đặt?" : "Restore settings?", message,
            vi ? "Hủy" : "Cancel", vi ? "Khôi phục" : "Restore", null, () -> runAsync(
                () -> SettingsBackup.apply(context, parsed), result -> showRestored(context, darkMode, vi, result), failure -> {
                    NezumiLog.e(Patch.CORE, TAG, "restore failed", failure);
                    toast(context, failure, vi ? "Không thể khôi phục cài đặt" : "Unable to restore settings");
                }));
    }

    private static void showRestored(Context context, boolean darkMode, boolean vi, SettingsBackup.Result result) {
        String message = vi
            ? "Đã khôi phục " + result.applied + " cài đặt" + (result.notes > 0 ? " và " + result.notes + " ghi chú" : "")
                + (result.skipped > 0 ? ", bỏ qua " + result.skipped + " mục không hợp lệ" : "")
                + ".\n\nCần chọn lại: phông chữ, biểu tượng và âm thanh tùy chỉnh, thư mục ghi âm cuộc gọi."
                + "\n\nKhởi động lại Zalo để áp dụng đầy đủ?"
            : "Restored " + result.applied + " settings" + (result.notes > 0 ? " and " + result.notes + " notes" : "")
                + (result.skipped > 0 ? ", skipped " + result.skipped + " invalid entries" : "")
                + ".\n\nTo pick again: custom font, icon and sounds, the call recording folder."
                + "\n\nRestart Zalo to apply everything?";
        ZaloUi.confirm(context, darkMode, vi ? "Đã khôi phục" : "Settings restored", message,
            vi ? "Để sau" : "Later", vi ? "Khởi động lại" : "Restart", null, () -> RestartPrompt.restart(context));
    }

    private interface Work<T> {
        T run() throws Exception;
    }

    private interface Done<T> {
        void done(T value);
    }

    /** Runs {@code work} on a worker thread and reports on the main thread. */
    private static <T> void runAsync(Work<T> work, Done<T> onDone, Done<Exception> onFailure) {
        Thread thread = new Thread(() -> {
            T value = null;
            Exception failure = null;
            try {
                value = work.run();
            } catch (Exception exception) {
                failure = exception;
            }
            T result = value;
            Exception error = failure;
            MAIN.post(() -> {
                if (error != null) onFailure.done(error);
                else onDone.done(result);
            });
        }, "NezumiSettingsBackup");
        thread.setDaemon(true);
        thread.start();
    }

    private static void toast(Context context, Exception failure, String message) {
        Toast.makeText(context, message != null ? message : String.valueOf(failure), Toast.LENGTH_LONG).show();
    }
}
