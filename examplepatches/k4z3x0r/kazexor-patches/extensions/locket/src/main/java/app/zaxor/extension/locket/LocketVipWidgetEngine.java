// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketVipWidgetEngine.java
// Java / Android API 26+ / VIP-Only Home Widget photo selector, slideshow rotation & decorative frame renderer

package app.zaxor.extension.locket;

import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.RemoteViews;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Customizes Locket's Home-Screen Widget {@link RemoteViews} to display pinned VIP / Favorite
 * photos (latest or rotating slideshow) framed in Gold Glow, Neon Cyber, or Classic Polaroid borders.
 *
 * <p>Hooked right after {@link LocketCleanWidget#apply(Context, RemoteViews)} inside
 * {@code AppWidgetManager.updateAppWidget(int, RemoteViews)} with zero extra DEX hooks.
 */
@SuppressWarnings("unused")
public final class LocketVipWidgetEngine {

    public static final String MODE_OFF = "off";
    public static final String MODE_VIP_LATEST = "vip_latest";
    public static final String MODE_VIP_SLIDESHOW = "vip_slideshow";
    public static final String MODE_FAV_SLIDESHOW = "favorites_slideshow";

    public static final String FRAME_NONE = "none";
    public static final String FRAME_GOLD_GLOW = "gold_glow";
    public static final String FRAME_NEON_CYBER = "neon_cyber";
    public static final String FRAME_POLAROID = "polaroid";

    private static final String PREF_SLIDESHOW_IDX = "lp_vip_widget_slide_idx";
    // 384x384 ARGB_8888 = 576 KB (strictly under Android's 1 MB Binder RemoteViews transaction limit).
    private static final int WIDGET_RENDER_PX = 384;

    private LocketVipWidgetEngine() {
    }

    public static boolean isActive() {
        if (LocketPatchesSettings.isPaused()) {
            return false;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.VIP_WIDGET_STUDIO)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.VIP_WIDGET_STUDIO)) {
            return false;
        }
        String mode = LocketPatchesSettings.getOptionString(LocketPatchOption.VIP_WIDGET_MODE);
        return mode != null && !mode.isEmpty() && !MODE_OFF.equals(mode);
    }

    /** Advances the slideshow cursor explicitly when the user taps the 1-tap Widget Memory Shuffle action. */
    private static volatile boolean manualShufflePending;

    public static void bumpManualShuffleCursor(Context context) {
        if (context == null) return;
        int cur = 0;
        try {
            cur = Integer.parseInt(LocketPatchesSettings.getExtraString(PREF_SLIDESHOW_IDX, "0"));
        } catch (NumberFormatException ignored) {
        }
        manualShufflePending = true;
        LocketPatchesSettings.setExtraString(context, PREF_SLIDESHOW_IDX, String.valueOf((cur + 1) & 0x3FFFFFFF));
    }

    /** Fast downscale-upscale Gaussian-like blur protecting Home Widget photo privacy. */
    public static Bitmap applyPrivacyBlur(Bitmap src, int strengthPct) {
        if (src == null || src.isRecycled()) {
            return src;
        }
        int w = src.getWidth();
        int h = src.getHeight();
        if (w < 16 || h < 16) {
            return src;
        }
        int clamped = Math.max(20, Math.min(100, strengthPct));
        int downDiv = Math.max(6, Math.round(6 + (clamped / 100f) * 26f));
        int sw = Math.max(8, w / downDiv);
        int sh = Math.max(8, h / downDiv);
        Bitmap small = Bitmap.createScaledBitmap(src, sw, sh, true);
        Bitmap blurred = Bitmap.createScaledBitmap(small, w, h, true);
        if (small != src && !small.isRecycled()) {
            small.recycle();
        }
        return blurred;
    }

    /** Called immediately before `AppWidgetManager.updateAppWidget(int, RemoteViews)`. */
    public static void applyToWidget(Context context, RemoteViews views) {
        if (context == null || views == null) {
            return;
        }
        LocketPatchesSettings.init(context);
        boolean widgetProOn = !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.WIDGET_PRO_ENCRYPTED_BACKUP)
                && LocketPatchesSettings.isActive(LocketPatchFeature.WIDGET_PRO_ENCRYPTED_BACKUP);
        boolean blurOn = widgetProOn
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.WIDGET_PRIVACY_BLUR);
        boolean shuffleOn = widgetProOn
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.WIDGET_TAP_SHUFFLE);

        if (!isActive() && !blurOn && !shuffleOn) {
            return;
        }
        String mode = isActive()
                ? LocketPatchesSettings.getOptionString(LocketPatchOption.VIP_WIDGET_MODE)
                : MODE_VIP_SLIDESHOW;
        String frame = isActive()
                ? LocketPatchesSettings.getOptionString(LocketPatchOption.VIP_WIDGET_FRAME)
                : FRAME_NONE;
        boolean wasManualShuffle = manualShufflePending;
        manualShufflePending = false;
        // Avoid double-advancing cursor (+2 per tap) when bumpManualShuffleCursor already stepped +1.
        boolean shouldAutoAdvance = isActive() && !wasManualShuffle;
        try {
            Bitmap decoded = decodeSelectedWidgetPhoto(context, mode, WIDGET_RENDER_PX, shouldAutoAdvance);
            if (decoded == null) {
                if (blurOn) {
                    // Fallback obsidian frosted shield when Privacy Blur is ON and no cached local photo exists.
                    decoded = LocketTextStatusRenderer.renderStatusCard(
                            LocketI18n.tr("🔒 Đang bảo vệ quyền riêng tư", "🔒 Privacy Blur Active"),
                            "🛡️", LocketTextStatusRenderer.THEME_FROSTED_OBSIDIAN, "s", "center", false, WIDGET_RENDER_PX);
                } else {
                    LocketPatchesLogger.debug("VipWidget", "No VIP/Favorite local photo available yet for mode=" + mode);
                    return;
                }
            }
            if (blurOn) {
                int blurStrength = LocketPatchesSettings.getOptionInt(LocketPatchOption.WIDGET_BLUR_STRENGTH);
                Bitmap blurred = applyPrivacyBlur(decoded, blurStrength);
                if (blurred != decoded && !decoded.isRecycled()) {
                    decoded.recycle();
                }
                decoded = blurred;
            }
            Bitmap styled = applyWidgetFrame(decoded, frame);
            if (styled != decoded && !decoded.isRecycled()) {
                decoded.recycle();
            }
            int imageId = context.getResources().getIdentifier("locket_image_view", "id", context.getPackageName());
            if (imageId != 0) {
                views.setImageViewBitmap(imageId, styled);
                if (shuffleOn) {
                    android.content.Intent shuf = new android.content.Intent(context, LocketWidgetActionReceiver.class);
                    shuf.setAction(LocketWidgetActionReceiver.ACTION_SHUFFLE_MEMORY);
                    android.app.PendingIntent pi = android.app.PendingIntent.getBroadcast(
                            context, 43_101, shuf,
                            android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE);
                    views.setOnClickPendingIntent(imageId, pi);
                }
                // Hide all 19 stock overlay/badge/frame views over pinned VIP photos so nothing leaks over custom frames.
                hideAllIfPresent(context, views, LocketCleanWidget.CAPTION_VIEW_NAMES);
                hideAllIfPresent(context, views, LocketCleanWidget.SENDER_AVATAR_VIEW_NAMES);
                hideAllIfPresent(context, views, LocketCleanWidget.BADGE_VIEW_NAMES);
                hideAllIfPresent(context, views, LocketCleanWidget.FRAME_VIEW_NAMES);
                LocketPatchesLogger.info("VipWidget", "Applied widget mode=" + mode + " frame=" + frame
                        + " blur=" + blurOn + " shuffle=" + shuffleOn);
            }
        } catch (Throwable t) {
            LocketPatchesLogger.warn("VipWidget", "Widget render skipped: " + t.getMessage());
        }
    }

    /** Renders a live Studio preview bitmap using either a real VIP/Favorite photo or a rich fallback card. */
    public static Bitmap renderPreviewBitmap(Context context, String mode, String frame, int sizePx) {
        Bitmap base = context != null ? decodeSelectedWidgetPhoto(context, mode, sizePx, false) : null;
        if (base == null) {
            base = LocketLutEngine.createPreviewSampleCard(sizePx, sizePx);
        }
        Bitmap styled = applyWidgetFrame(base, frame);
        if (styled != base && !base.isRecycled()) {
            base.recycle();
        }
        return styled;
    }

    /** Counts available local VIP / Favorite photos ready to populate the widget. */
    public static int countAvailablePhotos(Context context, String mode) {
        int fileCount = collectCandidatePhotos(context, mode).size();
        if (fileCount > 0 || context == null || Build.VERSION.SDK_INT < 29 || MODE_FAV_SLIDESHOW.equals(mode)) {
            return fileCount;
        }
        return queryScopedVipMediaUris(context).size();
    }

    private static Bitmap decodeSelectedWidgetPhoto(Context context, String mode, int targetPx, boolean advanceCursor) {
        File sample = selectWidgetPhotoFile(context, mode, advanceCursor);
        if (sample != null && sample.isFile()) {
            return decodeSquareThumbnail(sample, targetPx);
        }
        if (context != null && Build.VERSION.SDK_INT >= 29 && !MODE_FAV_SLIDESHOW.equals(mode)) {
            List<Uri> uris = queryScopedVipMediaUris(context);
            if (!uris.isEmpty()) {
                Uri chosen = selectWidgetPhotoItem(context, uris, mode, advanceCursor);
                if (chosen != null) {
                    return decodeSquareThumbnailUri(context, chosen, targetPx);
                }
            }
        }
        return null;
    }

    private static <T> T selectWidgetPhotoItem(Context context, List<T> items, String mode, boolean advanceCursor) {
        if (items == null || items.isEmpty()) {
            return null;
        }
        if (MODE_VIP_LATEST.equals(mode) || items.size() == 1) {
            return items.get(0);
        }
        int idx = 0;
        try {
            idx = Integer.parseInt(LocketPatchesSettings.getExtraString(PREF_SLIDESHOW_IDX, "0"));
        } catch (NumberFormatException ignored) {
        }
        int safeIdx = Math.abs(idx) % items.size();
        if (advanceCursor) {
            LocketPatchesSettings.setExtraString(context, PREF_SLIDESHOW_IDX, String.valueOf((safeIdx + 1) % items.size()));
        }
        return items.get(safeIdx);
    }

    /** Android 10+ Scoped Storage MediaStore query for DCIM/Locket/VIP and Pictures/Locket/VIP. */
    private static List<Uri> queryScopedVipMediaUris(Context context) {
        List<Uri> out = new ArrayList<>();
        if (context == null || Build.VERSION.SDK_INT < 29) {
            return out;
        }
        String[] proj = {MediaStore.Images.Media._ID};
        String sel = MediaStore.Images.Media.RELATIVE_PATH + " LIKE ? OR "
                + MediaStore.Images.Media.RELATIVE_PATH + " LIKE ? OR (("
                + MediaStore.Images.Media.RELATIVE_PATH + " LIKE ? OR "
                + MediaStore.Images.Media.RELATIVE_PATH + " LIKE ?) AND "
                + MediaStore.Images.Media.DISPLAY_NAME + " LIKE ?)";
        String[] args = {
                "%DCIM/Locket/VIP%",
                "%Pictures/Locket/VIP%",
                "%DCIM/Locket%",
                "%Pictures/Locket%",
                "Locket_VIP_%",
        };
        try (Cursor c = context.getContentResolver().query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                proj,
                sel,
                args,
                MediaStore.Images.Media.DATE_ADDED + " DESC"
        )) {
            if (c != null) {
                int idCol = c.getColumnIndex(MediaStore.Images.Media._ID);
                while (idCol >= 0 && c.moveToNext() && out.size() < 60) {
                    long id = c.getLong(idCol);
                    out.add(ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id));
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static Bitmap decodeSquareThumbnailUri(Context context, Uri uri, int targetPx) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream is = context.getContentResolver().openInputStream(uri)) {
                if (is == null) return null;
                BitmapFactory.decodeStream(is, null, bounds);
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0
                    || bounds.outWidth > 16384 || bounds.outHeight > 16384) {
                return null;
            }
            int sample = 1;
            int maxDim = Math.max(bounds.outWidth, bounds.outHeight);
            while (maxDim / (sample * 2) >= targetPx) {
                sample *= 2;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap raw;
            try (InputStream is = context.getContentResolver().openInputStream(uri)) {
                if (is == null) return null;
                raw = BitmapFactory.decodeStream(is, null, opts);
            }
            if (raw == null) {
                return null;
            }
            int w = raw.getWidth();
            int h = raw.getHeight();
            int sq = Math.min(w, h);
            int left = (w - sq) / 2;
            int top = (h - sq) / 2;
            Bitmap out = Bitmap.createBitmap(targetPx, targetPx, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(out);
            c.drawBitmap(raw, new Rect(left, top, left + sq, top + sq), new Rect(0, 0, targetPx, targetPx),
                    new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG));
            raw.recycle();
            return out;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static File selectWidgetPhotoFile(Context context, String mode, boolean advanceCursor) {
        List<File> files = collectCandidatePhotos(context, mode);
        if (files.isEmpty()) {
            return null;
        }
        if (MODE_VIP_LATEST.equals(mode) || files.size() == 1) {
            return files.get(0);
        }
        int idx = 0;
        try {
            idx = Integer.parseInt(LocketPatchesSettings.getExtraString(PREF_SLIDESHOW_IDX, "0"));
        } catch (NumberFormatException ignored) {
        }
        int safeIdx = Math.abs(idx) % files.size();
        if (advanceCursor) {
            LocketPatchesSettings.setExtraString(context, PREF_SLIDESHOW_IDX, String.valueOf((safeIdx + 1) % files.size()));
        }
        return files.get(safeIdx);
    }

    static List<File> collectCandidatePhotos(Context context, String mode) {
        List<File> out = new ArrayList<>();
        if (MODE_FAV_SLIDESHOW.equals(mode)) {
            out.addAll(LocketFavoritesStore.listCachedFavoriteImages(context));
            if (!out.isEmpty()) {
                return out;
            }
        }
        // Scan DCIM/Locket/VIP & Pictures/Locket/VIP first, plus flat DCIM/Locket & Pictures/Locket Locket_VIP_* files
        try {
            File dcimLocket = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM), "Locket");
            File picLocket = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Locket");
            addImageFilesNewestFirst(new File(dcimLocket, "VIP"), null, out);
            addImageFilesNewestFirst(new File(picLocket, "VIP"), null, out);
            if (out.isEmpty() || !LocketPatchesSettings.getOptionBoolean(LocketPatchOption.VIP_AUTO_SAVE_SUBFOLDER)) {
                addImageFilesNewestFirst(dcimLocket, "locket_vip_", out);
                addImageFilesNewestFirst(picLocket, "locket_vip_", out);
            }
        } catch (Throwable ignored) {
        }
        // Fallback to Favorites cached images if VIP folder is empty
        if (out.isEmpty() && context != null) {
            out.addAll(LocketFavoritesStore.listCachedFavoriteImages(context));
        }
        return out;
    }

    private static void addImageFilesNewestFirst(File dir, String requiredLowerPrefix, List<File> out) {
        if (dir == null || !dir.isDirectory()) {
            return;
        }
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) {
            return;
        }
        Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        for (File f : files) {
            if (!f.isFile() || f.length() < 512L) continue;
            String n = f.getName().toLowerCase(Locale.US);
            if (requiredLowerPrefix != null && !n.startsWith(requiredLowerPrefix)) continue;
            if (n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png") || n.endsWith(".webp")) {
                if (!out.contains(f)) {
                    out.add(f);
                }
                if (out.size() >= 60) break;
            }
        }
    }

    private static void hideAllIfPresent(Context context, RemoteViews views, String[] names) {
        if (names == null) return;
        for (String name : names) {
            hideIfPresent(context, views, name);
        }
    }

    /** Paints the requested rounded-corner decorative frame onto a square bitmap. */
    public static Bitmap applyWidgetFrame(Bitmap src, String frameStyle) {
        if (src == null || src.isRecycled()) {
            return src;
        }
        int size = Math.min(src.getWidth(), src.getHeight());
        if (size <= 0) {
            return src;
        }
        if (frameStyle == null || frameStyle.isEmpty() || FRAME_NONE.equals(frameStyle)) {
            return src;
        }
        Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Paint imgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

        if (FRAME_POLAROID.equals(frameStyle)) {
            c.drawColor(0xFFFAF9F6);
            float side = size * 0.065f;
            float top = size * 0.065f;
            float bottom = size * 0.17f;
            RectF dst = new RectF(side, top, size - side, size - bottom);
            c.drawBitmap(src, null, dst, imgPaint);

            Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
            border.setStyle(Paint.Style.STROKE);
            border.setStrokeWidth(Math.max(1.5f, size * 0.003f));
            border.setColor(0x22000000);
            c.drawRect(dst, border);

            Paint lbl = new Paint(Paint.ANTI_ALIAS_FLAG);
            lbl.setColor(0xFF1F1F24);
            lbl.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
            lbl.setTextSize(Math.max(14f, size * 0.036f));
            lbl.setTextAlign(Paint.Align.CENTER);
            lbl.setLetterSpacing(0.10f);
            c.drawText("★  VIP  •  LOCKET", size * 0.5f, size - bottom * 0.38f, lbl);
            return out;
        }

        // Gold Glow or Neon Cyber rounded frame
        float cornerR = size * 0.14f;
        float stroke = size * 0.042f;
        float inset = stroke * 0.5f;
        RectF full = new RectF(0, 0, size, size);
        Path clip = new Path();
        clip.addRoundRect(full, cornerR, cornerR, Path.Direction.CW);
        c.save();
        c.clipPath(clip);
        c.drawBitmap(src, null, full, imgPaint);
        c.restore();

        Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
        glow.setStyle(Paint.Style.STROKE);
        glow.setStrokeWidth(stroke);
        if (FRAME_NEON_CYBER.equals(frameStyle)) {
            glow.setShader(new LinearGradient(0, 0, size, size,
                    new int[]{0xFF00F5FF, 0xFFB829FF, 0xFFFF2E93},
                    new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        } else {
            // Gold / Custom Accent Glow
            int accent = LocketAccentColorEngine.getActiveAccentArgb();
            int light = LocketAccentColorEngine.blendTowardsWhite(accent, 0.42f);
            int dark = LocketAccentColorEngine.blendTowardsBlack(accent, 0.22f);
            glow.setShader(new LinearGradient(0, 0, size, size,
                    new int[]{light, accent, dark, light},
                    new float[]{0f, 0.35f, 0.7f, 1f}, Shader.TileMode.CLAMP));
        }
        c.drawRoundRect(new RectF(inset, inset, size - inset, size - inset),
                Math.max(4f, cornerR - inset * 0.5f), Math.max(4f, cornerR - inset * 0.5f), glow);
        return out;
    }

    private static Bitmap decodeSquareThumbnail(File file, int targetPx) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0
                || bounds.outWidth > 16384 || bounds.outHeight > 16384) {
            return null;
        }
        int sample = 1;
        int maxDim = Math.max(bounds.outWidth, bounds.outHeight);
        while (maxDim / (sample * 2) >= targetPx) {
            sample *= 2;
        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
        Bitmap raw = BitmapFactory.decodeFile(file.getAbsolutePath(), opts);
        if (raw == null) {
            return null;
        }
        int w = raw.getWidth();
        int h = raw.getHeight();
        int sq = Math.min(w, h);
        int left = (w - sq) / 2;
        int top = (h - sq) / 2;
        Bitmap out = Bitmap.createBitmap(targetPx, targetPx, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        c.drawBitmap(raw, new Rect(left, top, left + sq, top + sq), new Rect(0, 0, targetPx, targetPx),
                new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG));
        raw.recycle();
        return out;
    }

    private static void hideIfPresent(Context context, RemoteViews views, String idName) {
        int id = context.getResources().getIdentifier(idName, "id", context.getPackageName());
        if (id != 0) {
            views.setViewVisibility(id, View.GONE);
        }
    }
}
