package dev.vortexnode.sbrowserx.extension;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.Drawable;
import java.io.InputStream;

/**
 * Loads lightweight WebP screenshot previews for the What's New dialog from APK assets
 * ({@code assets/sbrowserx_changelog/<key>.webp}) so screenshots do not bloat DEX bytecode.
 */
final class SBrowserXChangelogMedia {
    private static final String ASSET_DIR = "sbrowserx_changelog/";

    private SBrowserXChangelogMedia() {}

    private static String assetPathForKey(String key) {
        if (key == null || key.isEmpty()) return null;
        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z')
                    || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9')
                    || c == '_';
            if (!ok) return null;
        }
        return ASSET_DIR + key + ".webp";
    }

    static Bitmap decode(Context ctx, String key) {
        if (ctx == null) return null;
        String path = assetPathForKey(key);
        if (path == null) return null;
        try (InputStream is = ctx.getAssets().open(path)) {
            return BitmapFactory.decodeStream(is);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static boolean isAnimated(String key) {
        return "v161_shortcuts_anim".equals(key);
    }

    static Drawable decodeDrawable(Context ctx, String key) {
        if (ctx == null) return null;
        String path = assetPathForKey(key);
        if (path == null) return null;
        try {
            ImageDecoder.Source source = ImageDecoder.createSource(ctx.getAssets(), path);
            Drawable dr = ImageDecoder.decodeDrawable(source);
            if (dr instanceof AnimatedImageDrawable) {
                ((AnimatedImageDrawable) dr).start();
            }
            return dr;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
