package dev.jason.gboardpatches.extension.vietextras;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** The dialogs around {@link VietBackup}, for all screens that need them. */
final class BackupScreens {
    private BackupScreens() {
    }

    static AlertDialog.Builder dialog(Context context) {
        // The import screen is see-through, and its dialogs would look like those of 2012.
        return new AlertDialog.Builder(context, KeyboardHost.isDark(context)
                ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert);
    }

    static Intent chooseTarget() {
        return new Intent(Intent.ACTION_CREATE_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType(VietBackup.MIME)
                .putExtra(Intent.EXTRA_TITLE, "gboard-viet-"
                        + new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date())
                        + ".zip");
    }

    static Intent chooseSource() {
        // Chat apps save it as all kinds of types.
        return new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
    }

    static void save(Context context, Uri target) {
        Context app = context.getApplicationContext();
        KeyboardHost.toast(app, "Đang sao lưu, đợi chút");
        new Thread(() -> {
            String message;
            try (OutputStream output = app.getContentResolver().openOutputStream(target, "wt")) {
                boolean complete = output != null && VietBackup.writeBackup(app, output);
                message = output == null ? "Không ghi được file"
                        : complete ? "Đã sao lưu xong"
                        : "Đã sao lưu sticker và cài đặt, thiếu một phần dữ liệu của Gboard";
            } catch (Exception | OutOfMemoryError e) {
                Log.e(KeyboardHost.TAG, "No backup", e);
                message = "Sao lưu lỗi, thử lại chỗ lưu khác";
            }
            String result = message;
            KeyboardHost.MAIN.post(() -> KeyboardHost.toast(app, result));
        }, "viet-backup").start();
    }

    /** True for a ZIP file, whatever the other app calls it. Not on the main thread. */
    static boolean isZip(Context context, Uri uri) {
        try (InputStream input = context.getContentResolver().openInputStream(uri)) {
            return input != null && input.read() == 'P' && input.read() == 'K';
        } catch (Exception e) {
            return false;
        }
    }

    /** Says what is in the file and asks before adding it. {@code finished} runs at the end. */
    static void offer(Activity activity, Uri uri, Runnable finished) {
        Context app = activity.getApplicationContext();
        new Thread(() -> {
            VietBackup.Content opened = null;
            try {
                StickerStore.refuseOwn(app, uri);
                opened = VietBackup.open(app, uri);
            } catch (Exception e) {
                Log.w(KeyboardHost.TAG, "File not read", e);
            }
            VietBackup.Content content = opened;
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (content == null) {
                    KeyboardHost.toast(app, "File này không phải sao lưu hay gói sticker");
                    finished.run();
                } else {
                    ask(activity, content, finished);
                }
            });
        }, "viet-open").start();
    }

    private static void ask(Activity activity, VietBackup.Content content, Runnable finished) {
        AlertDialog.Builder dialog = dialog(activity)
                .setOnCancelListener(d -> finished.run())
                .setNegativeButton("Thôi", (d, which) -> finished.run());
        if (content.backup) {
            dialog.setTitle("Nạp bản sao lưu?")
                    .setMessage("Có " + content.stickers + " sticker, " + content.shortcuts
                            + " gõ tắt, cài đặt và dữ liệu Gboard.\n\nCài đặt hiện tại sẽ bị thay. "
                            + "Sticker và gõ tắt đang có vẫn giữ. Chỉ nạp hết nếu file là của bạn.")
                    .setPositiveButton("Nạp hết",
                            (d, which) -> restore(activity, content, true, finished))
                    .setNeutralButton("Chỉ sticker",
                            (d, which) -> restore(activity, content, false, finished));
        } else {
            dialog.setTitle("Thêm gói sticker?")
                    .setMessage("Có " + content.stickers + " sticker.")
                    .setPositiveButton("Thêm",
                            (d, which) -> restore(activity, content, false, finished));
        }
        dialog.show();
    }

    private static void restore(Activity activity, VietBackup.Content content,
            boolean everything, Runnable finished) {
        Context app = activity.getApplicationContext();
        KeyboardHost.toast(app, "Đang nạp, đợi chút");
        new Thread(() -> {
            String message;
            try {
                VietBackup.Result result = VietBackup.restore(app, content, everything);
                message = "Đã thêm " + result.added + " sticker"
                        + (result.known > 0 ? ", " + result.known + " cái có sẵn" : "")
                        + (result.broken > 0 ? ", lỗi " + result.broken : "")
                        + (result.settings ? ". Đã nạp cài đặt" : "")
                        + (Boolean.FALSE.equals(result.gboard)
                                ? ", thiếu một phần dữ liệu của Gboard" : "")
                        + (result.settings ? ". Đóng bàn phím rồi mở lại" : "");
            } catch (Exception | OutOfMemoryError e) {
                Log.e(KeyboardHost.TAG, "Not restored", e);
                message = "Nạp lỗi, file có thể bị hỏng";
            }
            String result = message;
            activity.runOnUiThread(() -> {
                KeyboardHost.toast(app, result);
                KeyboardHost.attempt("comma key", LanguageKey::refresh);
                finished.run();
            });
        }, "viet-restore").start();
    }

    static void share(Context context, List<String> ids) {
        Context app = context.getApplicationContext();
        new Thread(() -> {
            Uri made = null;
            try {
                made = VietBackup.sharePack(app, ids);
            } catch (Exception | OutOfMemoryError e) {
                Log.e(KeyboardHost.TAG, "No pack", e);
            }
            Uri pack = made;
            KeyboardHost.MAIN.post(() -> {
                if (pack == null) {
                    KeyboardHost.toast(app, "Không tạo được gói sticker");
                    return;
                }
                Intent send = new Intent(Intent.ACTION_SEND).setType(VietBackup.MIME)
                        .putExtra(Intent.EXTRA_STREAM, pack)
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                send.setClipData(android.content.ClipData.newRawUri("Gói sticker", pack));
                KeyboardHost.attempt("share", () -> app.startActivity(
                        Intent.createChooser(send, "Gửi gói sticker")
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)));
            });
        }, "viet-pack").start();
    }
}
