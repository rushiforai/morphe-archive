package com.zboard.extension.pack;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Typeface;
import android.net.Uri;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * 100% offline SAF .ttf / .otf font & emoji pack manager.
 * Copies user-selected files into filesDir/zboard_fonts or filesDir/zboard_emoji_packs,
 * validates them via Typeface.createFromFile, and caches loaded Typefaces.
 *
 * Non-root note: custom emoji packs style Z-Board's own picker, grid, recent bar, and popups.
 * Sent messages are rendered by Android's system /system/fonts/NotoColorEmoji.ttf.
 */
public final class ZBoardPackManager {
    private static final String FONTS_DIR = "zboard_fonts";
    private static final String EMOJI_DIR = "zboard_emoji_packs";
    private static final Map<String, Typeface> CACHE = new HashMap<>();

    private ZBoardPackManager() {}

    public static float clampFontScale(float scale) {
        if (Float.isNaN(scale) || Float.isInfinite(scale)) return 1.0f;
        return Math.max(0.85f, Math.min(1.15f, scale));
    }

    public static File importPack(Context context, Uri uri, boolean isEmojiPack) {
        if (context == null || uri == null) return null;
        String displayName = resolveDisplayName(context, uri);
        if (displayName == null) return null;
        String lower = displayName.toLowerCase();
        if (!lower.endsWith(".ttf") && !lower.endsWith(".otf")) {
            return null;
        }

        File dir = new File(context.getFilesDir(), isEmojiPack ? EMOJI_DIR : FONTS_DIR);
        if (!dir.exists() && !dir.mkdirs()) return null;

        File temp = new File(dir, ".tmp_" + System.currentTimeMillis());
        try (InputStream in = context.getContentResolver().openInputStream(uri);
             FileOutputStream out = new FileOutputStream(temp)) {
            if (in == null) return null;
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
        } catch (Exception e) {
            temp.delete();
            return null;
        }

        try {
            Typeface tf = Typeface.createFromFile(temp);
            if (tf == null) {
                temp.delete();
                return null;
            }
        } catch (Exception e) {
            temp.delete();
            return null;
        }

        File target = new File(dir, displayName.replaceAll("[^A-Za-z0-9._-]", "_"));
        if (!temp.renameTo(target)) {
            temp.delete();
            return null;
        }
        CACHE.remove(target.getAbsolutePath());
        com.zboard.extension.runtime.ZBoardKeyboardRuntime.clearFontCache();
        return target;
    }

    public static Typeface loadTypeface(File file) {
        if (file == null || !file.exists()) return null;
        String key = file.getAbsolutePath();
        Typeface cached = CACHE.get(key);
        if (cached != null) return cached;
        try {
            Typeface tf = Typeface.createFromFile(file);
            if (tf != null) CACHE.put(key, tf);
            return tf;
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean deletePack(File file) {
        if (file == null) return false;
        CACHE.remove(file.getAbsolutePath());
        com.zboard.extension.runtime.ZBoardKeyboardRuntime.clearFontCache();
        return file.delete();
    }

    private static String resolveDisplayName(Context context, Uri uri) {
        try (Cursor cursor = context.getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) return cursor.getString(idx);
            }
        } catch (Exception ignored) {
        }
        return uri.getLastPathSegment();
    }
}
