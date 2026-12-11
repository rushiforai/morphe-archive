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
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraTokens;

/**
 * Exclusive KazeXor Smart Best-Shot Sharpness Ranker (Pure-Java 3×3 Laplacian Variance Engine).
 *
 * <p>Solves blurry night/moving selfie selection: compares 2–8 recent shots offline using
 * deterministic 2D discrete Laplacian variance to rank the sharpest frame in milliseconds.</p>
 */
public final class LocketSharpBurstEngine {
    private LocketSharpBurstEngine() { }

    public static final class RankedShot implements Comparable<RankedShot> {
        public final String label;
        public final double sharpnessScore;
        public final String verdict;

        public RankedShot(String label, double sharpnessScore, String verdict) {
            this.label = label;
            this.sharpnessScore = sharpnessScore;
            this.verdict = verdict;
        }

        @Override
        public int compareTo(RankedShot other) {
            return Double.compare(other.sharpnessScore, this.sharpnessScore);
        }
    }

    /**
     * Computes pure discrete 4-neighbor Laplacian variance over an 8-bit luma grid
     * {@code (w * h)}. Higher variance indicates crisper high-frequency edges (less motion blur).
     */
    public static double computeLaplacianSharpness(int[] luma, int width, int height) {
        if (luma == null || width < 3 || height < 3 || luma.length < width * height) {
            return 0.0;
        }
        int count = (width - 2) * (height - 2);
        double sum = 0.0;
        double sumSq = 0.0;
        for (int y = 1; y < height - 1; y++) {
            int row = y * width;
            for (int x = 1; x < width - 1; x++) {
                int idx = row + x;
                int lap = luma[idx - width] + luma[idx + width] + luma[idx - 1] + luma[idx + 1]
                    - (4 * luma[idx]);
                sum += lap;
                sumSq += (double) lap * (double) lap;
            }
        }
        double mean = sum / count;
        return Math.max(0.0, (sumSq / count) - (mean * mean));
    }

    public static String gradeSharpness(double variance, boolean vi) {
        if (variance >= 350.0) return vi ? "Siêu nét (Chuẩn đăng)" : "Razor Sharp (Best Pick)";
        if (variance >= 140.0) return vi ? "Khá nét" : "Crisp";
        if (variance >= 55.0) return vi ? "Hơi mềm" : "Soft";
        return vi ? "Rung / Nhòe" : "Motion Blur";
    }

    /** Opens the Best-Shot Sharpness Ranker inside Locket X0R Settings. */
    public static void openBestShotRanker(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = LocketI18n.isVietnamese();
        AuroraTokens.BrandSpec brand = LocketTheme.brandSpec(activity);

        List<Uri> uris = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        queryRecentPhotos(activity, uris, labels, 16);
        if (uris.size() < 2) {
            Toast.makeText(activity,
                vi ? "Cần ít nhất 2 ảnh gần đây để chấm độ nét" : "Need at least 2 recent photos to compare",
                Toast.LENGTH_LONG).show();
            return;
        }
        boolean[] sel = new boolean[labels.size()];
        for (int i = 0; i < Math.min(4, sel.length); i++) sel[i] = true;

        AuroraComponents.showGlassMultiChoiceSheet(activity, brand,
            vi ? "Chấm Độ Nét Chọn Tấm Đẹp Nhất" : "Smart Best-Shot Sharpness Ranker",
            vi ? "So sánh 2–8 ảnh chụp liên tiếp bằng toán học Laplacian để tìm tấm ít rung nhòe nhất"
                : "Compare 2–8 recent shots via offline Laplacian variance to pick the sharpest frame",
            labels.toArray(new String[0]), null, sel,
            vi ? "Chấm Độ Nét" : "Rank Sharpness",
            chosen -> {
                List<Uri> pickedUris = new ArrayList<>();
                List<String> pickedLabels = new ArrayList<>();
                for (int i = 0; i < chosen.length && i < uris.size(); i++) {
                    if (chosen[i] && pickedUris.size() < 8) {
                        pickedUris.add(uris.get(i));
                        pickedLabels.add(labels.get(i));
                    }
                }
                if (pickedUris.size() < 2) return;
                rankAsync(activity, brand, pickedUris, pickedLabels, vi);
            });
    }

    private static void rankAsync(Activity activity, AuroraTokens.BrandSpec brand,
            List<Uri> uris, List<String> labels, boolean vi) {
        final Context appCtx = activity.getApplicationContext();
        Toast.makeText(activity,
            vi ? "Đang đo độ nét Laplacian..." : "Measuring Laplacian edge sharpness...",
            Toast.LENGTH_SHORT).show();

        Thread worker = new Thread(() -> {
            List<RankedShot> ranked = new ArrayList<>();
            for (int i = 0; i < uris.size(); i++) {
                double score = measureUriSharpness(appCtx, uris.get(i));
                ranked.add(new RankedShot(labels.get(i), score, gradeSharpness(score, vi)));
            }
            Collections.sort(ranked);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < ranked.size(); i++) {
                RankedShot r = ranked.get(i);
                sb.append("#").append(i + 1).append(i == 0 ? " ★ " : "  ")
                    .append(r.label).append('\n')
                    .append("   ").append(String.format(Locale.US, "%.1f", r.sharpnessScore))
                    .append(" \u2022 ").append(r.verdict).append("\n\n");
            }
            final String report = sb.toString().trim();
            final String winner = ranked.isEmpty() ? "" : ranked.get(0).label;
            new Handler(Looper.getMainLooper()).post(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                AuroraComponents.showGlassMessageModal(activity, brand,
                    vi ? "Bảng Xếp Hạng Độ Nét Ảnh" : "Best-Shot Sharpness Ranking",
                    vi ? ("Tấm nét nhất: " + winner) : ("Sharpest Pick: " + winner),
                    report, false, null, null, null, null,
                    vi ? "Đóng" : "Close", null);
            });
        }, "LocketBestShotRanker");
        worker.setDaemon(true);
        worker.start();
    }

    private static double measureUriSharpness(Context ctx, Uri uri) {
        try {
            BitmapFactory.Options b = new BitmapFactory.Options();
            b.inJustDecodeBounds = true;
            try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
                if (is == null) return 0.0;
                BitmapFactory.decodeStream(is, null, b);
            }
            int s = 1;
            while (Math.max(b.outWidth / s, b.outHeight / s) > 320) s *= 2;
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inSampleSize = s;
            o.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap bmp;
            try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
                if (is == null) return 0.0;
                bmp = BitmapFactory.decodeStream(is, null, o);
            }
            if (bmp == null) return 0.0;
            int w = bmp.getWidth();
            int h = bmp.getHeight();
            int[] pixels = new int[w * h];
            bmp.getPixels(pixels, 0, w, 0, 0, w, h);
            bmp.recycle();
            int[] luma = new int[w * h];
            for (int i = 0; i < pixels.length; i++) {
                int c = pixels[i];
                int r = (c >> 16) & 0xFF;
                int g = (c >> 8) & 0xFF;
                int bl = c & 0xFF;
                luma[i] = (r * 77 + g * 150 + bl * 29) >> 8;
            }
            return computeLaplacianSharpness(luma, w, h);
        } catch (Throwable ignored) {
            return 0.0;
        }
    }

    private static void queryRecentPhotos(Context ctx, List<Uri> outUris, List<String> outLabels, int limit) {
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
                String name = nameCol >= 0 ? c.getString(nameCol) : ("Shot_" + id);
                outUris.add(Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, String.valueOf(id)));
                outLabels.add(name != null ? name : ("Shot_" + id));
            }
        } catch (Throwable ignored) { }
    }
}
