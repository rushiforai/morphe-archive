/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Environment;
import android.widget.TextView;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import java.util.regex.Pattern;

/** User-initiated review of a single selected public image. No text leaves the worker. */
public final class PhotoTextReview {
    private PhotoTextReview() {}
    private static final AtomicBoolean BUSY = new AtomicBoolean();
    private static final Pattern HINT = Pattern.compile(
            "\\b(?:cccd|cmnd|can cuoc|chung minh nhan dan|ho chieu|passport|identity card|"
            + "so tai khoan|account number|sao ke|bank statement|otp|ma xac thuc|verification code|"
            + "cvv|cvc|(?:[0-9][ .-]?){11,18}[0-9])\\b");

    static boolean sensitive(String text) {
        return text != null && HINT.matcher(ArchiveTools.fold(text).replaceAll("\\s+", " ")).find();
    }

    static boolean publicPhoto(String root, String path) {
        if (path == null || root == null || root.isEmpty() || !path.startsWith(root + "/")) return false;
        String relative = path.substring(root.length() + 1);
        return (relative.startsWith("DCIM/") || relative.startsWith("Pictures/") || relative.startsWith("Download/"))
                && !relative.contains("../") && !relative.contains("/./") && !relative.contains("//")
                && ArchiveTools.photo(new File(path));
    }

    private static String root() { return Environment.getExternalStorageDirectory().getAbsolutePath(); }

    public static boolean available(Activity a, String account, String chat, String path) {
        return path != null && publicPhoto(root(), path) && Studio.enabled(a, "ocr") && Studio.accessible(a, account, chat);
    }

    static int inspect(File file, String storage, java.util.function.Function<Bitmap,String> reader) throws IOException {
        if (!publicPhoto(storage.replace(File.separatorChar, '/'), file.getPath().replace(File.separatorChar, '/')) || !file.equals(file.getCanonicalFile()) || !file.isFile()
                || file.length() > 32L * 1024 * 1024) return -1;
        try (FileInputStream in = new FileInputStream(file)) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(in, null, options);
            int edge = Math.max(options.outWidth, options.outHeight);
            if (options.outWidth < 1 || options.outHeight < 1 || edge > 32768) return -1;
            options.inSampleSize = 1;
            while (edge / options.inSampleSize > 1600) options.inSampleSize *= 2;
            options.inJustDecodeBounds = false;
            in.getChannel().position(0);
            Bitmap image = BitmapFactory.decodeStream(in, null, options);
            if (image == null) return -1;
            try {
                String text = reader.apply(image);
                if (text == null || text.trim().isEmpty()) return -1;
                return sensitive(text) ? 1 : 0;
            } finally { image.recycle(); }
        }
    }

    public static void scan(Activity a, Dialog dialog, TextView body, String account, String chat,
            String path, BooleanSupplier valid, boolean vi, String initial) {
        if (!dialog.isShowing() || !valid.getAsBoolean() || !available(a, account, chat, path)) return;
        if (!BUSY.compareAndSet(false, true)) { android.widget.Toast.makeText(a, vi ? "Đang quét ảnh" : "Photo review in progress", android.widget.Toast.LENGTH_SHORT).show(); return; }
        body.setText(initial + "\n\n" + (vi ? "Đang kiểm tra chữ trên ảnh…" : "Checking photo text…"));
        AtomicBoolean canceled = new AtomicBoolean();
        dialog.setOnDismissListener(ignored -> canceled.set(true));
        try {
            ArchiveTools.workers.execute(() -> {
                int result = -1;
                try {
                    if (!canceled.get() && available(a, account, chat, path)) {
                        result = inspect(new File(path), root(), bitmap -> {
                            if (canceled.get() || !available(a, account, chat, path)) return null;
                            try { return ArchiveTools.recognize(bitmap, "latin"); }
                            catch (Exception ignored) { return null; }
                        });
                    }
                } catch (Exception | LinkageError | OutOfMemoryError ignored) {
                    // A failed scan never implies that the image is safe.
                } finally { BUSY.set(false); }
                int outcome = result;
                a.runOnUiThread(() -> {
                    if (canceled.get() || !dialog.isShowing()) return;
                    if (!valid.getAsBoolean() || !available(a, account, chat, path)) { dialog.dismiss(); return; }
                    body.setText(initial + "\n\n" + (outcome > 0 ? (vi ? "Có thể có thông tin định danh, tài chính hoặc mã xác thực. Hãy kiểm tra trước khi gửi." : "Possible identity, financial or verification details. Review before sending.")
                            : outcome == 0 ? (vi ? "Chưa thấy dấu hiệu trong chữ đọc được. OCR có thể bỏ sót." : "No hints in recognized text. OCR may miss details.")
                            : (vi ? "Không đọc được chữ hoặc thiếu mô hình. Hãy tự kiểm tra ảnh." : "Text unreadable or model unavailable. Check the photo manually.")));
                });
            });
        } catch (RuntimeException rejected) { BUSY.set(false); body.setText(initial); }
    }
}
