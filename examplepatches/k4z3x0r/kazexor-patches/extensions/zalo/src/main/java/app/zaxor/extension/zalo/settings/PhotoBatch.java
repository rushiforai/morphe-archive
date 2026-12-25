/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.WindowManager;
import java.io.*;
import java.util.*;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;

/** Explicit export of a bounded selection. Never publish message bodies, paths or contact names. */
final class PhotoBatch {
    static final long MAX_BYTES = 40L * 1024 * 1024;
    static final int MAX_FILES = 20;
    private static final String ACTION = "photos";

    static String suffix(String mime) {
        if (mime == null) return null;
        return switch (mime) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> null;
        };
    }
    static boolean validSize(long size) { return size > 0 && size <= MAX_BYTES; }
    static String folder(String account, String id) {
        String key = ConversationTools.token(account, id);
        return key == null ? null : "Download/Zalo/Chat-" + key.substring(0, 16);
    }
    static final class Item {
        final File file;
        final long size, modified;
        final String mime, caption;
        final int width, height;
        Item(File file, BitmapFactory.Options info) {
            this.file = file;
            size = file.length();
            modified = file.lastModified();
            mime = info.outMimeType;
            width = info.outWidth;
            height = info.outHeight;
            caption = file.getName().replaceAll("[\\p{Cc}\\p{Cf}]", "") + " · " + info.outWidth + "×" + info.outHeight;
        }
        boolean unchanged() throws IOException {
            return file.equals(file.getCanonicalFile()) && file.isFile() && validSize(size)
                && file.length() == size && file.lastModified() == modified;
        }
    }
    static void prepare(Activity a, String ac, String id, List<File> files) {
        ArrayList<Item> items = new ArrayList<>();
        int inspected = 0;
        for (File file : files) {
            if (!ArchiveTools.photo(file) || !validSize(file.length())) continue;
            if (++inspected > 60 || items.size() >= MAX_FILES || !allowed(a, ac, id)) break;
            BitmapFactory.Options info = new BitmapFactory.Options();
            info.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getPath(), info);
            if (info.outWidth > 0 && info.outHeight > 0 && suffix(info.outMimeType) != null) items.add(new Item(file, info));
        }
        Wave901.main.post(() -> choose(a, ac, id, items));
    }
    static boolean allowed(Activity a, String ac, String id) {
        return !a.isFinishing() && !a.isDestroyed() && Studio.enabled(a, ACTION) && Studio.accessible(a, ac, id);
    }
    private static void choose(Activity a, String ac, String id, List<Item> items) {
        if (!ArchiveTools.visible(a, ac, id, ACTION) || android.os.Build.VERSION.SDK_INT < 29) return;
        if (items.isEmpty()) {
            Wave901.note(a, label(a, "No readable JPEG, PNG or WebP up to 40 MiB", "Không có JPEG, PNG hoặc WebP đọc được tối đa 40 MiB"));
            return;
        }
        String[] names = new String[items.size()];
        for (int i = 0; i < names.length; i++) names[i] = items.get(i).caption;
        boolean[] selected = new boolean[names.length];
        AlertDialog picker = new AlertDialog.Builder(a).setTitle(Studio.title(a, ACTION))
            .setMultiChoiceItems(names, selected, (d, i, value) -> selected[i] = value)
            .setNeutralButton(label(a, "Compare / compress", "So sánh / nén"), null)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(android.R.string.ok, (d, which) -> {
                ArrayList<Item> batch = new ArrayList<>();
                for (int i = 0; i < names.length; i++) if (selected[i]) batch.add(items.get(i));
                if (!batch.isEmpty()) confirm(a, ac, id, batch);
            }).create();
        if (picker.getWindow() != null) picker.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        picker.show();
        android.widget.Button compare = picker.getButton(AlertDialog.BUTTON_NEUTRAL);
        compare.setOnClickListener(button -> {
            if (!ArchiveTools.visible(a, ac, id, ACTION) || !picker.isShowing()) return;
            ArrayList<Item> pair = new ArrayList<>();
            for (int i = 0; i < selected.length; i++) if (selected[i]) pair.add(items.get(i));
            if (pair.size() == 1) {
                PhotoEncoding.choose(a, ac, id, pair.get(0), compare, () -> {
                    if (!picker.isShowing() || !ArchiveTools.visible(a, ac, id, ACTION)) return false;
                    for (int i = 0; i < selected.length; i++) if (selected[i] != (pair.get(0) == items.get(i))) return false;
                    return true;
                });
                return;
            }
            if (pair.size() != 2) {
                Wave901.note(a, label(a, "Select one photo to compress or two to compare", "Chọn một ảnh để nén hoặc hai ảnh để so sánh"));
                return;
            }
            compare.setEnabled(false);
            ArchiveTools.workers.execute(() -> {
                Bitmap[] images = new Bitmap[2];
                try {
                    for (int i = 0; i < 2 && allowed(a, ac, id); i++) {
                        images[i] = preview(pair.get(i));
                        if (images[i] == null) break;
                    }
                } catch (IOException | RuntimeException | OutOfMemoryError unavailable) {
                    images[1] = null;
                }
                Wave901.main.post(() -> {
                    compare.setEnabled(true);
                    if (!picker.isShowing() || !ArchiveTools.visible(a, ac, id, ACTION)) return;
                    for (int i = 0; i < selected.length; i++) if (selected[i] != pair.contains(items.get(i))) return;
                    if (images[0] == null || images[1] == null) {
                        Wave901.note(a, label(a, "Cannot preview these files", "Không thể xem trước hai tệp này"));
                        return;
                    }
                    showPair(a, ac, id, pair, images);
                });
            });
        });
    }

    static int sample(int width, int height) {
        int edge = Math.max(width, height);
        if (width <= 0 || height <= 0 || edge > 32768 || (long) width * height > 100_000_000L) return 0;
        int step = 1;
        while (edge > 768 * step) step *= 2;
        return step;
    }

    static Bitmap preview(Item item) throws IOException {
        int step = sample(item.width, item.height);
        if (step == 0 || suffix(item.mime) == null || !item.unchanged()) return null;
        try (FileInputStream input = new FileInputStream(item.file)) {
            BitmapFactory.Options info = new BitmapFactory.Options();
            info.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(input, null, info);
            if (item.width != info.outWidth || item.height != info.outHeight || !item.mime.equals(info.outMimeType)) return null;
            input.getChannel().position(0);
            info.inJustDecodeBounds = false;
            info.inSampleSize = step;
            info.inScaled = false;
            Bitmap result = BitmapFactory.decodeStream(input, null, info);
            return item.unchanged() ? result : null;
        }
    }

    private static void showPair(Activity a, String ac, String id, List<Item> pair, Bitmap[] images) {
        compare(a, ac, id, pair, images, null);
    }
    static void showEncoding(Activity a, String ac, String id, Item item, PhotoEncoding.Result result) {
        compare(a, ac, id, Collections.singletonList(item), new Bitmap[]{result.before, result.after}, result);
    }
    private static void compare(Activity a, String ac, String id, List<Item> pair, Bitmap[] images, PhotoEncoding.Result result) {
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        int height = Math.max(1, a.getResources().getDisplayMetrics().heightPixels / 3);
        for (int i = 0; i < 2; i++) {
            LinearLayout column = new LinearLayout(a);
            column.setOrientation(LinearLayout.VERTICAL);
            ImageView image = new ImageView(a);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setImageBitmap(images[i]);
            column.addView(image, new LinearLayout.LayoutParams(-1, height));
            Item item = pair.get(result == null ? i : 0);
            boolean output = result != null && i == 1;
            String mime = output ? result.mime : item.mime;
            long size = output ? result.bytes.length : item.size;
            String title = result == null ? (i == 0 ? "A" : "B") : output ? result.quality + "%" : label(a, "Original", "Gốc");
            int width = result == null ? item.width : result.width, h = result == null ? item.height : result.height;
            TextView text = new TextView(a);
            text.setGravity(android.view.Gravity.CENTER);
            text.setText(title + " · " + mime.substring(6).toUpperCase(Locale.ROOT)
                + "\n" + width + " × " + h + "\n" + android.text.format.Formatter.formatFileSize(a, size));
            column.addView(text);
            row.addView(column, new LinearLayout.LayoutParams(0, -2, 1f));
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(a).setTitle(label(a, "Local previews", "Ảnh xem trước trên máy"))
            .setView(row).setNegativeButton(android.R.string.cancel, null);
        if (result != null) builder.setPositiveButton(label(a, "Save copy…", "Lưu bản sao…"), (d, i) ->
            confirm(a, ac, id, pair, result));
        AlertDialog dialog = builder.create();
        if (dialog.getWindow() == null) return;
        dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        Runnable check = new Runnable() {
            public void run() {
                if (!dialog.isShowing()) return;
                if (!ArchiveTools.visible(a, ac, id, ACTION) || !row.hasWindowFocus()) dialog.dismiss();
                else row.postDelayed(this, 500);
            }
        };
        dialog.setOnDismissListener(d -> row.removeCallbacks(check));
        dialog.show();
        row.postDelayed(check, 500);
    }
    private static void confirm(Activity a, String ac, String id, List<Item> batch) {
        confirm(a, ac, id, batch, null);
    }
    private static void confirm(Activity a, String ac, String id, List<Item> batch, PhotoEncoding.Result result) {
        String path = folder(ac, id);
        if (path == null || !ArchiveTools.visible(a, ac, id, ACTION)) return;
        long bytes = 0;
        for (Item item : batch) bytes += result == null ? item.size : result.bytes.length;
        new AlertDialog.Builder(a).setTitle(label(a, "Export selected photos", "Xuất ảnh đã chọn"))
            .setMessage(batch.size() + " · " + android.text.format.Formatter.formatFileSize(a, bytes) + "\n" + path + "\n\n" +
                (result != null ? label(a, "Save the displayed compressed copy in public Downloads? The original stays unchanged.",
                    "Lưu bản nén vừa xem vào thư mục Tải xuống công khai? Ảnh gốc được giữ nguyên.") :
                label(a, "Public copies include original metadata, possibly GPS. No files will be deleted.",
                    "Bản sao công khai giữ siêu dữ liệu gốc, có thể gồm GPS. Không xóa tệp nào.")))
            .setNegativeButton(android.R.string.cancel, null).setPositiveButton(android.R.string.ok, (d, i) -> {
                if (!ArchiveTools.visible(a, ac, id, ACTION)) return;
                ArchiveTools.workers.execute(() -> {
                    int saved = 0;
                    for (Item item : batch) {
                        try {
                            if (!allowed(a, ac, id)) break;
                            if (Api29.publish(a, ac, id, path, item, result)) saved++;
                        } catch (IOException | RuntimeException unavailable) { /* Count only published files. */ }
                    }
                    SessionResults.record(SessionResults.Operation.PHOTOS, SessionResults.files(saved, batch.size()));
                    int count = saved;
                    Wave901.main.post(() -> {
                        if (ArchiveTools.visible(a, ac, id, ACTION)) Wave901.note(a,
                            label(a, "Photos saved", "Ảnh đã lưu") + " · " + count + "/" + batch.size());
                    });
                });
            }).show();
    }
    @android.annotation.TargetApi(29)
    private static final class Api29 {
        private static boolean publish(Activity a, String ac, String id, String path, Item item, PhotoEncoding.Result result) throws IOException {
            if (!item.unchanged()) return false;
            ContentResolver resolver = a.getContentResolver();
            ContentValues values = new ContentValues();
            String mime = result == null ? item.mime : result.mime;
            values.put("_display_name", "Photo-" + UUID.randomUUID() + suffix(mime));
            values.put("mime_type", mime);
            values.put("relative_path", path);
            values.put("is_pending", 1);
            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) return false;
            boolean done = false;
            try {
                try (InputStream in = result == null ? new FileInputStream(item.file) : new ByteArrayInputStream(result.bytes); OutputStream out = resolver.openOutputStream(uri)) {
                    if (out == null) return false;
                    byte[] buffer = new byte[65536];
                    long remaining = result == null ? item.size : result.bytes.length;
                    while (remaining > 0) {
                        int n = in.read(buffer, 0, (int) Math.min(remaining, buffer.length));
                        if (n <= 0) return false;
                        out.write(buffer, 0, n);
                        remaining -= n;
                    }
                    if (in.read() != -1) return false;
                }
                if (!item.unchanged() || !allowed(a, ac, id)) return false;
                values.clear();
                values.put("is_pending", 0);
                done = resolver.update(uri, values, null, null) == 1;
                return done;
            } finally {
                if (!done) resolver.delete(uri, null, null);
            }
        }
    }
}
