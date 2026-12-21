package app.template.extension.brave.ntp;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.DisplayMetrics;

import java.io.InputStream;

/**
 * "Custom new tab wallpaper": the NTP background loader decodes the patch-time image (an asset) instead of
 * Brave's bundled catalog drawable. Runs on the loader's background thread.
 */
public final class NtpWallpaper {
    /** Same name as NTP_WALLPAPER_ASSET in the patch. */
    private static final String ASSET = "heval_ntp_wallpaper";

    private NtpWallpaper() { }

    /**
     * Replaces BitmapFactory.decodeResource(res, id, opts) in the loader. Decodes the asset, downsampled so
     * both sides stay at least the screen's longer side; falls back to the stock drawable if the asset is
     * missing or cannot be decoded. Never throws.
     */
    public static Bitmap decodeResource(Resources res, int id, BitmapFactory.Options opts) {
        if (res != null) {
            try {
                if (opts != null && opts.inJustDecodeBounds) {
                    decodeAsset(res, opts);
                    if (opts.outWidth > 0) return null;
                } else {
                    Bitmap bitmap = decodeScaled(res, opts);
                    if (bitmap != null) return bitmap;
                }
            } catch (Throwable ignored) {
                // Fall through to Brave's own image.
            }
        }
        return BitmapFactory.decodeResource(res, id, opts);
    }

    private static Bitmap decodeScaled(Resources res, BitmapFactory.Options opts) throws Exception {
        BitmapFactory.Options options = opts != null ? opts : new BitmapFactory.Options();
        if (options.inSampleSize <= 1) {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            decodeAsset(res, bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            DisplayMetrics metrics = res.getDisplayMetrics();
            int target = Math.max(metrics.widthPixels, metrics.heightPixels);
            int sample = 1;
            if (target > 0) {
                while (bounds.outWidth / (sample * 2) >= target && bounds.outHeight / (sample * 2) >= target) {
                    sample *= 2;
                }
            }
            options.inSampleSize = sample;
        }
        return decodeAsset(res, options);
    }

    private static Bitmap decodeAsset(Resources res, BitmapFactory.Options opts) throws Exception {
        InputStream in = res.getAssets().open(ASSET);
        try {
            return BitmapFactory.decodeStream(in, null, opts);
        } finally {
            in.close();
        }
    }
}
