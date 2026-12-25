/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.os.Build;
import android.widget.Button;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.function.BooleanSupplier;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;

/** An explicit, local re-encode. No output file exists until the user confirms export. */
final class PhotoEncoding {
    private PhotoEncoding() {}
    private static final int LIMIT = 8 * 1024 * 1024;
    private static final int[] LEVELS = {50, 65, 75, 85, 90, 95, 100};
    static final class Result {
        final Bitmap before, after;
        final int width, height, quality;
        final String mime;
        final byte[] bytes;
        Result(Bitmap before, Bitmap after, int width, int height, int quality, String mime, byte[] bytes) {
            this.before = before; this.after = after; this.width = width; this.height = height;
            this.quality = quality; this.mime = mime; this.bytes = bytes;
        }
    }
    static boolean fits(int width, int height) {
        return width > 0 && height > 0 && width <= 8192 && height <= 8192 && (long) width * height <= 16_000_000L;
    }
    private static final class Limited extends ByteArrayOutputStream {
        boolean overflow;
        @Override public synchronized void write(byte[] b, int off, int len) {
            if (len > LIMIT - count) { overflow = true; throw new IllegalStateException(); }
            super.write(b, off, len);
        }
        @Override public synchronized void write(int b) {
            if (count == LIMIT) { overflow = true; throw new IllegalStateException(); }
            super.write(b);
        }
    }
    static void choose(Activity a, String account, String id, PhotoBatch.Item item, Button button, BooleanSupplier current) {
        if (!fits(item.width, item.height)) {
            Wave901.note(a, label(a, "Choose a still image up to 16 MP and 8192 px per side", "Chọn ảnh tĩnh tối đa 16 MP và 8192 px mỗi cạnh"));
            return;
        }
        String[] names = new String[LEVELS.length * 2];
        for (int i = 0; i < names.length; i++) names[i] = (i < LEVELS.length ? "JPEG" : "WebP") + " · " + LEVELS[i % LEVELS.length] + "%";
        new AlertDialog.Builder(a).setTitle(label(a, "Compare compression", "So sánh bản nén"))
            .setItems(names, (dialog, i) -> {
                if (!current.getAsBoolean()) return;
                button.setEnabled(false);
                ArchiveTools.workers.execute(() -> {
                    Result result = null;
                    try {
                        if (PhotoBatch.allowed(a, account, id) && item.unchanged()) {
                            Bitmap source = Api28.decode(item);
                            result = encode(source, i >= LEVELS.length, LEVELS[i % LEVELS.length]);
                            if (!item.unchanged()) result = null;
                        }
                    } catch (IOException | RuntimeException | OutOfMemoryError unavailable) { result = null; }
                    Result ready = result;
                    Wave901.main.post(() -> {
                        button.setEnabled(true);
                        if (!current.getAsBoolean()) return;
                        if (ready == null) Wave901.note(a, label(a, "Cannot encode. Use WebP for transparency. Output limit 8 MiB.",
                            "Không thể nén. Dùng WebP cho ảnh trong suốt. Tệp đầu ra tối đa 8 MiB."));
                        else PhotoBatch.showEncoding(a, account, id, item, ready);
                    });
                });
            }).setNegativeButton(android.R.string.cancel, null).show();
    }
    @android.annotation.TargetApi(28)
    private static final class Api28 {
        static Bitmap decode(PhotoBatch.Item item) throws IOException {
            return ImageDecoder.decodeBitmap(ImageDecoder.createSource(item.file), (decoder, info, source) -> {
                int w = info.getSize().getWidth(), h = info.getSize().getHeight();
                if (info.isAnimated() || !fits(w, h) || !item.mime.equals(info.getMimeType()) ||
                    !((w == item.width && h == item.height) || (w == item.height && h == item.width))) throw new IllegalArgumentException();
                decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
            });
        }
    }
    @android.annotation.TargetApi(30)
    private static final class Api30 {
        static Bitmap.CompressFormat webp() { return Bitmap.CompressFormat.WEBP_LOSSY; }
    }
    @SuppressWarnings("deprecation")
    static Result encode(Bitmap source, boolean webp, int quality) {
        if (source == null || !fits(source.getWidth(), source.getHeight()) || quality < 1 || quality > 100) return null;
        if (!webp && source.hasAlpha()) return null;
        Bitmap.CompressFormat format = !webp ? Bitmap.CompressFormat.JPEG : Build.VERSION.SDK_INT >= 30
            ? Api30.webp() : Bitmap.CompressFormat.WEBP;
        Limited out = new Limited();
        if (!source.compress(format, quality, out) || out.overflow || out.size() == 0) return null;
        byte[] data = out.toByteArray();
        int w = source.getWidth(), h = source.getHeight();
        BitmapFactory.Options info = new BitmapFactory.Options();
        info.inSampleSize = PhotoBatch.sample(w, h);
        Bitmap after = BitmapFactory.decodeByteArray(data, 0, data.length, info);
        String mime = webp ? "image/webp" : "image/jpeg";
        if (after == null || !mime.equals(info.outMimeType)) return null;
        Bitmap before = Bitmap.createScaledBitmap(source, after.getWidth(), after.getHeight(), true);
        return new Result(before, after, w, h, quality, mime, data);
    }
}
