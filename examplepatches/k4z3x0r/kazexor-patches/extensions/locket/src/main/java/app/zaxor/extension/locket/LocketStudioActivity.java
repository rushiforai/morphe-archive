/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.app.Activity;
import android.content.Intent;
import android.graphics.*;
import android.net.Uri;
import android.os.Bundle;
import android.view.MotionEvent;
import android.widget.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import static app.zaxor.extension.locket.LocketPatchFeature.*;
import static app.zaxor.extension.locket.LocketSettings.isActive;

/** Local edits only. Never sends, posts or writes to a source URI. */
public final class LocketStudioActivity extends Activity {
    private static final int PICK = 1, SECOND = 2, LUT = 3, SAVE = 4, VIDEO = 5, MUTE = 6;
    private static final LocketPatchFeature[] TOOLS = { GALLERY_IMPORT, REAR_UNMIRROR, EXPOSURE_FOCUS,
            FILM_FILTERS, LUT_GRADING, DUAL_PHOTOBOOTH, DATE_STAMP, DOODLE_STICKER, DRAFTS_VAULT };
    private ImageView preview;
    private LinearLayout controls;
    private TextView status;
    private Bitmap image;
    private Uri video;
    private Thread worker;
    private boolean vi, draw;
    private float lastX, lastY;

    private static boolean photos() {
        for (LocketPatchFeature f : TOOLS) if (isActive(f)) return true;
        return false;
    }

    static boolean available() { return photos() || isActive(VIDEO_FX); }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        LocketSettings.init(this);
        if (!available()) { finish(); return; }
        vi = LocketSettings.isVietnamese();
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(32, 92, 32, 96);
        status = new TextView(this);
        status.setTextSize(17);
        status.setText(vi ? "Bản sao cục bộ · JPEG tối đa 2048 px" : "Local copy · JPEG up to 2048 px");
        body.addView(status);
        preview = new ImageView(this);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        preview.setOnTouchListener((v, event) -> stroke(event));
        body.addView(preview, new LinearLayout.LayoutParams(-1, 0, 3));
        ScrollView scroller = new ScrollView(this);
        controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.VERTICAL);
        scroller.addView(controls);
        body.addView(scroller, new LinearLayout.LayoutParams(-1, 0, 2));
        setContentView(body);
        menu();
    }

    private void button(String label, Runnable click) {
        Button b = new Button(this);
        b.setAllCaps(false);
        b.setText(label);
        b.setOnClickListener(v -> {
            if (worker == null && available()) click.run();
        });
        controls.addView(b);
    }

    private void menu() {
        controls.removeAllViews();
        if (photos()) button(vi ? "Chọn ảnh" : "Choose photo", () -> pick(PICK, "image/*"));
        if (isActive(VIDEO_FX)) button(VIDEO_FX.getTitle(), () -> pick(VIDEO, "video/*"));
        if (isActive(DRAFTS_VAULT) && draft().isFile()) {
            button(vi ? "Mở bản nháp" : "Open draft", () -> work(() -> load(Uri.fromFile(draft()))));
            button(vi ? "Xóa bản nháp" : "Delete draft", () -> new android.app.AlertDialog.Builder(this)
                    .setMessage(vi ? "Xóa bản nháp?" : "Delete draft?")
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(android.R.string.ok, (d, w) -> {
                        if (isActive(DRAFTS_VAULT) && draft().delete()) menu();
                    }).show());
        }
        if (image == null || !photos()) return;
        button(vi ? "Lưu bản sao JPEG" : "Save JPEG copy", () -> create(SAVE, "image/jpeg", ".jpg"));
        if (isActive(DRAFTS_VAULT)) button(vi ? "Lưu đè bản nháp" : "Replace draft", () -> work(() -> {
            android.util.AtomicFile file = new android.util.AtomicFile(draft());
            FileOutputStream out = file.startWrite();
            try {
                writePhoto(out);
                file.finishWrite(out);
            } catch (IOException | RuntimeException e) {
                file.failWrite(out);
                throw e;
            }
            return image;
        }));
        if (isActive(REAR_UNMIRROR)) button(REAR_UNMIRROR.getTitle(), () -> work(() -> {
            Matrix mirror = new Matrix();
            mirror.setScale(-1, 1);
            return Bitmap.createBitmap(image, 0, 0, image.getWidth(), image.getHeight(), mirror, true);
        }));
        if (isActive(EXPOSURE_FOCUS)) {
            button(vi ? "Sáng hơn" : "Lighter", () -> tone(1, 1, 1, 18));
            button(vi ? "Tối hơn" : "Darker", () -> tone(1, 1, 1, -18));
        }
        if (isActive(FILM_FILTERS)) {
            button(vi ? "Phim ấm" : "Warm film", () -> tone(1.09f, 1, .85f, 4));
            button(vi ? "Đen trắng" : "Monochrome", () -> tone(0, 0, 0, 0));
        }
        if (isActive(LUT_GRADING)) button(LUT_GRADING.getTitle() + " (.cube)", () -> pick(LUT, "*/*"));
        if (isActive(DUAL_PHOTOBOOTH)) button(DUAL_PHOTOBOOTH.getTitle(), () -> pick(SECOND, "image/*"));
        if (isActive(DATE_STAMP)) button(DATE_STAMP.getTitle(), () -> {
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            float unit = Math.min(image.getWidth(), image.getHeight()) / 20f;
            paint.setTextSize(unit);
            paint.setColor(Color.WHITE);
            paint.setShadowLayer(4, 1, 1, Color.BLACK);
            new Canvas(image).drawText(new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()),
                    unit, image.getHeight() - unit, paint);
            preview.invalidate();
        });
        if (isActive(DOODLE_STICKER)) button((draw ? "✓ " : "") + DOODLE_STICKER.getTitle(), () -> {
            draw = !draw;
            menu();
        });
    }

    private boolean stroke(MotionEvent e) {
        if (!draw || worker != null || image == null || !isActive(DOODLE_STICKER)) return false;
        Matrix inverse = new Matrix();
        if (!preview.getImageMatrix().invert(inverse)) return false;
        float[] xy = {e.getX(), e.getY()};
        inverse.mapPoints(xy);
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
            lastX = xy[0]; lastY = xy[1];
        }
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0xffffb936);
        paint.setStrokeWidth(Math.max(2, image.getWidth() / 100f));
        paint.setStrokeCap(Paint.Cap.ROUND);
        new Canvas(image).drawLine(lastX, lastY, xy[0], xy[1], paint);
        lastX = xy[0]; lastY = xy[1];
        preview.invalidate();
        return true;
    }

    private File draft() { return new File(getNoBackupFilesDir(), "studio-draft.jpg"); }

    private void pick(int code, String mime) {
        startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType(mime), code);
    }

    private void create(int code, String mime, String suffix) {
        startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType(mime).putExtra(Intent.EXTRA_TITLE, "Locket-" + System.currentTimeMillis() + suffix), code);
    }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        super.onActivityResult(code, result, data);
        if (result != RESULT_OK || data == null || data.getData() == null || worker != null) return;
        Uri uri = data.getData();
        if (!"content".equals(uri.getScheme())) return;
        if (code == PICK && photos()) work(() -> load(uri));
        if (code == SECOND && image != null && isActive(DUAL_PHOTOBOOTH)) work(() -> join(load(uri)));
        if (code == LUT && image != null && isActive(LUT_GRADING)) work(() -> grade(uri));
        if (code == SAVE && image != null && photos()) work(() -> {
            try (OutputStream output = getContentResolver().openOutputStream(uri)) { writePhoto(output); }
            return image;
        });
        if (code == VIDEO && isActive(VIDEO_FX)) {
            video = uri;
            create(MUTE, "video/mp4", ".mp4");
        }
        if (code == MUTE && video != null && !video.equals(uri) && isActive(VIDEO_FX)) work(() -> {
            LocketVideo.mute(this, video, uri);
            return image;
        });
    }

    private void writePhoto(OutputStream out) throws IOException {
        if (out == null || !image.compress(Bitmap.CompressFormat.JPEG, 92, out)) throw new IOException();
    }

    private interface Edit { Bitmap run() throws IOException; }

    private void work(Edit edit) {
        if (worker != null) return;
        status.setText(vi ? "Đang xử lý…" : "Working…");
        worker = new Thread(() -> {
            Bitmap result;
            try {
                result = edit.run();
                if (result != null && !result.isMutable()) result = result.copy(Bitmap.Config.ARGB_8888, true);
            } catch (IOException | RuntimeException | OutOfMemoryError error) {
                runOnUiThread(() -> {
                    worker = null;
                    status.setText(vi ? "Lỗi đọc hoặc ghi. Kiểm tra tệp và dung lượng." : "Read or write failed. Check file and free space.");
                });
                return;
            }
            Bitmap next = result;
            runOnUiThread(() -> {
                worker = null;
                if (isDestroyed()) return;
                image = next;
                preview.setImageBitmap(image);
                status.setText(vi ? "Đã xử lý trên máy" : "Processed locally");
                menu();
            });
        }, "LocketStudio");
        worker.start();
    }

    @Override protected void onDestroy() {
        if (worker != null) worker.interrupt();
        super.onDestroy();
    }

    private Bitmap load(Uri uri) throws IOException {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inJustDecodeBounds = true;
        try (InputStream in = getContentResolver().openInputStream(uri)) { BitmapFactory.decodeStream(in, null, opts); }
        if (opts.outWidth <= 0 || opts.outHeight <= 0 || Math.max(opts.outWidth, opts.outHeight) > 65536) throw new IOException();
        opts.inSampleSize = 1;
        while (Math.max(opts.outWidth, opts.outHeight) > 2048 * opts.inSampleSize) opts.inSampleSize *= 2;
        opts.inMutable = true;
        opts.inJustDecodeBounds = false;
        Bitmap photo;
        try (InputStream in = getContentResolver().openInputStream(uri)) { photo = BitmapFactory.decodeStream(in, null, opts); }
        if (photo == null) throw new IOException();
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) return photo;
            android.media.ExifInterface exif = new android.media.ExifInterface(in);
            int orientation = exif.getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION, 1);
            Matrix m = new Matrix();
            if (orientation == 2 || orientation == 5 || orientation == 7) m.setScale(-1, 1);
            if (orientation == 4) m.setScale(1, -1);
            if (orientation == 3) m.postRotate(180);
            if (orientation == 6 || orientation == 7) m.postRotate(90);
            if (orientation == 5 || orientation == 8) m.postRotate(-90);
            if (!m.isIdentity()) return Bitmap.createBitmap(photo, 0, 0, photo.getWidth(), photo.getHeight(), m, true);
        } catch (IOException ignored) { /* Some formats have no EXIF reader. */ }
        return photo;
    }

    private void tone(float r, float g, float b, float offset) {
        work(() -> {
            ColorMatrix matrix = new ColorMatrix(new float[]{r,0,0,0,offset, 0,g,0,0,offset, 0,0,b,0,offset, 0,0,0,1,0});
            if (r == 0) matrix.setSaturation(0);
            Paint paint = new Paint();
            paint.setColorFilter(new ColorMatrixColorFilter(matrix));
            Bitmap out = Bitmap.createBitmap(image.getWidth(), image.getHeight(), Bitmap.Config.ARGB_8888);
            new Canvas(out).drawBitmap(image, 0, 0, paint);
            return out;
        });
    }

    private Bitmap grade(Uri uri) throws IOException {
        LocketCube lut;
        try (InputStream in = getContentResolver().openInputStream(uri)) { lut = LocketCube.read(in); }
        Bitmap out = image.copy(Bitmap.Config.ARGB_8888, true);
        int w = out.getWidth();
        int[] row = new int[w];
        for (int y = 0; y < out.getHeight(); y++) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
            out.getPixels(row, 0, w, 0, y, w, 1);
            for (int x = 0; x < w; x++) row[x] = lut.color(row[x]);
            out.setPixels(row, 0, w, 0, y, w, 1);
        }
        return out;
    }

    private Bitmap join(Bitmap second) {
        int height = Math.min(image.getHeight(), second.getHeight());
        float left = image.getWidth() * (float) height / image.getHeight();
        float right = second.getWidth() * (float) height / second.getHeight();
        float scale = Math.min(1, 2048f / (left + right));
        int mid = Math.max(1, (int) (left * scale));
        int width = Math.min(2048, mid + Math.max(1, (int) (right * scale)));
        height = Math.max(1, (int) (height * scale));
        Bitmap out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        canvas.drawBitmap(image, null, new Rect(0, 0, mid, height), paint);
        canvas.drawBitmap(second, null, new Rect(mid, 0, width, height), paint);
        return out;
    }
}
