/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.locket;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraTokens;

/**
 * Exclusive KazeXor Offline Monthly &amp; Bestie Film-Roll Collage Poster Studio for Locket.
 *
 * <p>Bundles 2–9 saved Locket moments into share-ready HD posters across 3 curated aesthetics:
 * 3×3 Polaroid Grid (1440×1760), 2×2 Story Card (1080×1920), or Authentic 35mm Sprocket Film
 * Strip (1080×2160), saved cleanly to {@code Pictures/LocketX0R_Posters}.</p>
 */
public final class LocketCollagePosterStudio {
    private LocketCollagePosterStudio() { }

    public static final int LAYOUT_POLAROID_GRID = 0;
    public static final int LAYOUT_STORY_2X2 = 1;
    public static final int LAYOUT_FILM_STRIP_35MM = 2;

    public static final class CellRect {
        public final int left;
        public final int top;
        public final int right;
        public final int bottom;

        public CellRect(int left, int top, int right, int bottom) {
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
        }

        public int width() { return Math.max(0, right - left); }
        public int height() { return Math.max(0, bottom - top); }
    }

    public static final class PosterSpec {
        public final int width;
        public final int height;
        public final List<CellRect> cells;

        public PosterSpec(int width, int height, List<CellRect> cells) {
            this.width = width;
            this.height = height;
            this.cells = cells;
        }
    }

    /** Pure deterministic poster cell geometry builder (100% JVM testable). */
    public static PosterSpec computePosterLayout(int layoutType, int photoCount) {
        int count = Math.max(1, Math.min(photoCount, 9));
        List<CellRect> cells = new ArrayList<>();
        if (layoutType == LAYOUT_STORY_2X2) {
            int w = 1080;
            int h = 1920;
            int cols = 2;
            int rows = Math.min(2, (count + 1) / 2);
            int pad = 56;
            int gap = 28;
            int topStart = 280;
            int cellSize = (w - pad * 2 - gap) / cols;
            for (int i = 0; i < Math.min(count, 4); i++) {
                int r = i / cols;
                int c = i % cols;
                int l = pad + c * (cellSize + gap);
                int t = topStart + r * (cellSize + gap);
                cells.add(new CellRect(l, t, l + cellSize, t + cellSize));
            }
            return new PosterSpec(w, h, cells);
        }
        if (layoutType == LAYOUT_FILM_STRIP_35MM) {
            int slots = Math.min(count, 4);
            int w = 1080;
            int sideRail = 126;
            int frameW = w - sideRail * 2;
            int frameH = 440;
            int gap = 36;
            int headerH = 140;
            int footerH = 160;
            int h = headerH + footerH + slots * frameH + Math.max(0, slots - 1) * gap;
            for (int i = 0; i < slots; i++) {
                int t = headerH + i * (frameH + gap);
                cells.add(new CellRect(sideRail, t, sideRail + frameW, t + frameH));
            }
            return new PosterSpec(w, h, cells);
        }

        // Default: Polaroid Grid (2x2 for <=4, 3x3 for 5..9)
        int cols = count <= 4 ? 2 : 3;
        int rows = (count + cols - 1) / cols;
        int w = 1440;
        int pad = 72;
        int gap = 28;
        int headerH = 150;
        int footerH = 210;
        int cellSize = (w - pad * 2 - gap * (cols - 1)) / cols;
        int h = headerH + footerH + rows * cellSize + Math.max(0, rows - 1) * gap;
        for (int i = 0; i < count; i++) {
            int r = i / cols;
            int c = i % cols;
            int l = pad + c * (cellSize + gap);
            int t = headerH + r * (cellSize + gap);
            cells.add(new CellRect(l, t, l + cellSize, t + cellSize));
        }
        return new PosterSpec(w, h, cells);
    }

    /** Computes aspect-preserving center-crop source rect to fill any target poster cell cleanly. */
    public static CellRect computeCenterCropSrc(int srcW, int srcH, int dstW, int dstH) {
        int sw = Math.max(1, srcW);
        int sh = Math.max(1, srcH);
        float srcAspect = (float) sw / (float) sh;
        float dstAspect = (float) Math.max(1, dstW) / (float) Math.max(1, dstH);
        if (srcAspect > dstAspect) {
            int cropW = Math.max(1, Math.round(sh * dstAspect));
            int left = (sw - cropW) / 2;
            return new CellRect(left, 0, left + cropW, sh);
        } else {
            int cropH = Math.max(1, Math.round(sw / dstAspect));
            int top = (sh - cropH) / 2;
            return new CellRect(0, top, sw, top + cropH);
        }
    }

    /** Opens the Monthly &amp; Bestie Collage Poster Maker inside Locket X0R Settings. */
    public static void openPosterStudio(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = LocketI18n.isVietnamese();
        AuroraTokens.BrandSpec brand = LocketTheme.brandSpec(activity);

        List<Uri> uris = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        queryRecentMoments(activity, uris, labels, 24);
        if (uris.size() < 2) {
            Toast.makeText(activity,
                vi ? "Cần ít nhất 2 ảnh trong thư viện để ghép Poster"
                    : "Need at least 2 saved photos in gallery to build a poster",
                Toast.LENGTH_LONG).show();
            return;
        }

        boolean[] sel = new boolean[labels.size()];
        for (int i = 0; i < Math.min(4, sel.length); i++) sel[i] = true;

        AuroraComponents.showGlassMultiChoiceSheet(activity, brand,
            vi ? "Ghép Poster Locket Tháng & Bestie" : "Monthly & Bestie Collage Poster",
            vi ? "Chọn 2–9 khoảnh khắc Locket gần đây để dàn thành Poster HD 100% offline"
                : "Select 2–9 recent moments to craft a share-ready HD collage poster offline",
            labels.toArray(new String[0]), null, sel,
            vi ? "Chọn Khung Poster" : "Choose Layout",
            chosen -> {
                List<Uri> picked = new ArrayList<>();
                for (int i = 0; i < chosen.length && i < uris.size(); i++) {
                    if (chosen[i] && picked.size() < 9) picked.add(uris.get(i));
                }
                if (picked.size() < 2) {
                    Toast.makeText(activity,
                        vi ? "Hãy chọn tối thiểu 2 ảnh" : "Please pick at least 2 photos",
                        Toast.LENGTH_SHORT).show();
                    return;
                }
                chooseLayoutAndRender(activity, brand, picked, vi);
            });
    }

    private static void chooseLayoutAndRender(Activity activity, AuroraTokens.BrandSpec brand,
            List<Uri> picked, boolean vi) {
        List<AuroraComponents.SheetAction> layouts = new ArrayList<>();
        layouts.add(AuroraComponents.SheetAction.of(
            vi ? "Lưới Polaroid Cổ Điển (2×2 / 3×3)" : "Classic Polaroid Grid (2×2 / 3×3)",
            vi ? "Khung trắng kem kèm chữ ký ngày tháng — đẹp xuất sắc"
                : "Warm cream Polaroid border with subtle date footer",
            () -> renderAndSaveAsync(activity, picked, LAYOUT_POLAROID_GRID, vi)));
        layouts.add(AuroraComponents.SheetAction.of(
            vi ? "Story Dọc 9:16 (2×2 Tối Giản)" : "9:16 Aesthetic Story Card (2×2)",
            vi ? "Chuẩn tỷ lệ đăng Story Instagram / TikTok / Zalo"
                : "Exact 1080×1920 vertical canvas for IG / TikTok / Zalo Stories",
            () -> renderAndSaveAsync(activity, picked, LAYOUT_STORY_2X2, vi)));
        layouts.add(AuroraComponents.SheetAction.of(
            vi ? "Cuộn Phim 35mm Có Răng Cưa" : "Authentic 35mm Sprocket Film Strip",
            vi ? "Đục lỗ cuộn phim cổ điển + mã khung ảnh Kodak style"
                : "Authentic black 35mm film strip with punched sprocket holes",
            () -> renderAndSaveAsync(activity, picked, LAYOUT_FILM_STRIP_35MM, vi)));

        AuroraComponents.showGlassActionSheet(activity, brand,
            vi ? ("Dàn Poster (" + picked.size() + " ảnh)") : ("Poster Style (" + picked.size() + " photos)"),
            vi ? "Xuất PNG nét căng vào Pictures/LocketX0R_Posters"
                : "Saves crisp HD PNG into Pictures/LocketX0R_Posters",
            layouts, vi ? "Đóng" : "Close", null);
    }

    private static void renderAndSaveAsync(Activity activity, List<Uri> picked, int layoutType, boolean vi) {
        final Context appCtx = activity.getApplicationContext();
        Toast.makeText(activity,
            vi ? "Đang dựng Poster HD..." : "Rendering HD Poster...",
            Toast.LENGTH_SHORT).show();

        Thread worker = new Thread(() -> {
            Uri saved = null;
            try {
                PosterSpec spec = computePosterLayout(layoutType, picked.size());
                Bitmap out = Bitmap.createBitmap(spec.width, spec.height, Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(out);
                boolean isDark = layoutType != LAYOUT_POLAROID_GRID;
                canvas.drawColor(isDark ? 0xFF101116 : 0xFFF8F6F1);

                Paint imgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
                for (int i = 0; i < spec.cells.size() && i < picked.size(); i++) {
                    CellRect cell = spec.cells.get(i);
                    Bitmap bmp = decodeScaled(appCtx, picked.get(i), 960);
                    if (bmp == null) continue;
                    CellRect src = computeCenterCropSrc(bmp.getWidth(), bmp.getHeight(),
                        cell.width(), cell.height());
                    Rect sRect = new Rect(src.left, src.top, src.right, src.bottom);
                    RectF dRect = new RectF(cell.left, cell.top, cell.right, cell.bottom);
                    canvas.drawBitmap(bmp, sRect, dRect, imgPaint);
                    bmp.recycle();
                }

                if (layoutType == LAYOUT_FILM_STRIP_35MM) {
                    Paint hole = new Paint(Paint.ANTI_ALIAS_FLAG);
                    hole.setColor(0xFFE8E6DF);
                    for (int y = 60; y < spec.height - 60; y += 92) {
                        canvas.drawRoundRect(new RectF(36, y, 86, y + 48), 10, 10, hole);
                        canvas.drawRoundRect(new RectF(spec.width - 86, y, spec.width - 36, y + 48), 10, 10, hole);
                    }
                }

                Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                textPaint.setTypeface(Typeface.DEFAULT_BOLD);
                textPaint.setTextAlign(Paint.Align.CENTER);
                textPaint.setColor(isDark ? 0xFFFFD54F : 0xFF1E222B);
                textPaint.setTextSize(46f);
                String monthLabel = new SimpleDateFormat("MMMM yyyy", Locale.US).format(new Date()).toUpperCase(Locale.US);
                canvas.drawText("LOCKET Aurora \u2022 " + monthLabel, spec.width * 0.5f, spec.height - 76f, textPaint);

                String fileName = "LocketX0R_Poster_" + System.currentTimeMillis() + ".png";
                saved = savePosterPng(appCtx, out, fileName);
                out.recycle();
            } catch (Throwable ignored) { }

            final Uri finalUri = saved;
            new Handler(Looper.getMainLooper()).post(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (finalUri == null) {
                    Toast.makeText(activity,
                        vi ? "Không thể lưu Poster — kiểm tra bộ nhớ trống" : "Failed to save poster",
                        Toast.LENGTH_LONG).show();
                    return;
                }
                Toast.makeText(activity,
                    vi ? "Đã lưu Poster HD vào Pictures/LocketX0R_Posters!"
                        : "Saved HD Poster to Pictures/LocketX0R_Posters!",
                    Toast.LENGTH_LONG).show();
                try {
                    Intent share = new Intent(Intent.ACTION_SEND);
                    share.setType("image/png");
                    share.putExtra(Intent.EXTRA_STREAM, finalUri);
                    share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    activity.startActivity(Intent.createChooser(share,
                        vi ? "Chia sẻ Poster Locket" : "Share Locket Poster"));
                } catch (Throwable ignored) { }
            });
        }, "LocketPosterStudio");
        worker.setDaemon(true);
        worker.start();
    }

    private static Bitmap decodeScaled(Context ctx, Uri uri, int maxSide) {
        try {
            BitmapFactory.Options b = new BitmapFactory.Options();
            b.inJustDecodeBounds = true;
            try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
                if (is == null) return null;
                BitmapFactory.decodeStream(is, null, b);
            }
            int s = 1;
            while (Math.max(b.outWidth / s, b.outHeight / s) > maxSide) s *= 2;
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inSampleSize = s;
            o.inPreferredConfig = Bitmap.Config.ARGB_8888;
            try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
                if (is == null) return null;
                return BitmapFactory.decodeStream(is, null, o);
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Uri savePosterPng(Context ctx, Bitmap bmp, String fileName) throws Exception {
        if (Build.VERSION.SDK_INT >= 29) {
            return Api29PicturesHelper.savePng(ctx, bmp, fileName);
        }
        File dir = new File(Environment.getExternalStoragePublicDirectory(
            Environment.DIRECTORY_PICTURES), "LocketX0R_Posters");
        if (!dir.exists()) dir.mkdirs();
        File out = new File(dir, fileName);
        try (FileOutputStream fos = new FileOutputStream(out)) {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
        }
        return Uri.fromFile(out);
    }

    private static final class Api29PicturesHelper {
        static Uri savePng(Context ctx, Bitmap bmp, String fileName) throws Exception {
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            cv.put(MediaStore.MediaColumns.MIME_TYPE, "image/png");
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + "/LocketX0R_Posters");
            Uri uri = ctx.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) return null;
            try (OutputStream os = ctx.getContentResolver().openOutputStream(uri)) {
                if (os == null) return null;
                bmp.compress(Bitmap.CompressFormat.PNG, 100, os);
            }
            return uri;
        }
    }

    private static void queryRecentMoments(Context ctx, List<Uri> outUris, List<String> outLabels, int limit) {
        String[] proj = new String[] {
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATE_MODIFIED
        };
        try (Cursor c = ctx.getContentResolver().query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, proj, null, null,
                MediaStore.Images.Media.DATE_MODIFIED + " DESC")) {
            if (c == null) return;
            int idCol = c.getColumnIndex(MediaStore.Images.Media._ID);
            int nameCol = c.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME);
            while (c.moveToNext() && outUris.size() < limit) {
                long id = c.getLong(idCol);
                String name = nameCol >= 0 ? c.getString(nameCol) : ("Moment_" + id);
                outUris.add(Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, String.valueOf(id)));
                outLabels.add(name != null ? name : ("Moment_" + id));
            }
        } catch (Throwable ignored) { }
    }
}
