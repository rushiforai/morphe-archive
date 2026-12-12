package app.jaydenlu.extension.gboard;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.provider.MediaStore;
import android.content.pm.PackageInfo;
import android.graphics.Typeface;
import android.graphics.fonts.Font;
import android.graphics.text.PositionedGlyphs;
import android.graphics.text.TextRunShaper;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.TextPaint;
import android.util.Log;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Draws the emoji of Gboard's emoji picker with a font file that the patch put in the APK.
 *
 * <p>Gboard draws each emoji of the picker into a bitmap on a background thread. Before it draws,
 * the patch calls {@link #apply(TextPaint)} to set this font on the paint, and
 * {@link #useEmojiCompat(boolean)} to skip EmojiCompat. EmojiCompat would replace the emoji with
 * spans that draw glyphs of Google's Noto Color Emoji Compat font and ignore the paint's font.
 *
 * <p>The font is created from a file, not from the asset, so that the system can map the file
 * instead of keeping a copy of a large emoji font in memory. The asset is copied to Gboard's
 * private files once per installed APK.
 */
public final class CustomEmojiFont {
    private static final String TAG = "CustomEmojiFont";

    /** The path in the APK's assets. The patch writes the font file here. */
    public static final String ASSET = "jaydenlu/custom_emoji_font";

    private static final String DIRECTORY = "jaydenlu_custom_emoji";

    private static volatile Context context;
    private static volatile Typeface typeface;
    private static volatile boolean failed;
    private static volatile String failure;
    private static volatile boolean reported;
    private static volatile boolean initReported;
    private static volatile int applyCalls;
    private static volatile int emojiCompatCalls;

    private CustomEmojiFont() {
    }

    /** Called from each EmojiView constructor. Remembers the application context only. */
    public static void init(Context viewContext) {
        if (context == null && viewContext != null) {
            Context application = viewContext.getApplicationContext();
            context = application != null ? application : viewContext;
        }
        if (!initReported && context != null) {
            initReported = true;
            writeDiagnostic(context, "init", "EmojiView 已建立（修補有生效），還沒畫 emoji。");
        }
    }

    /** Sets the custom font on the paint that draws an emoji, when the font could be loaded. */
    public static void apply(TextPaint paint) {
        applyCalls++;
        Typeface font = typeface();
        if (font != null && paint != null) {
            paint.setTypeface(font);
        }
        report(paint);
    }

    /**
     * Shows once per Gboard process what happened: whether the font loaded, and which font file
     * Android actually picks for an emoji with it. The patch cannot be checked on a device any
     * other way without a computer.
     */
    private static void report(TextPaint paint) {
        if (reported || paint == null) {
            return;
        }
        Context current = context();
        if (current == null) {
            return;
        }
        reported = true;
        String message;
        if (typeface == null) {
            message = "自訂 emoji 字型載入失敗：" + failure;
        } else {
            message = "自訂 emoji 字型已載入。😀 實際使用：" + fontFileFor(paint, "\uD83D\uDE00");
        }
        Log.i(TAG, message);
        writeDiagnostic(current, "draw", message
                + "\n套件：" + current.getPackageName()
                + "\nAndroid API：" + Build.VERSION.SDK_INT
                + "\nEmojiView 已建立：" + initReported
                + "\napply 呼叫次數：" + applyCalls
                + "\nuseEmojiCompat 呼叫次數：" + emojiCompatCalls
                + "\n字型資產大小：" + assetSize(current));
        new Handler(Looper.getMainLooper()).post(() ->
                Toast.makeText(current, message, Toast.LENGTH_LONG).show());
    }

    /** The name of the font file Android uses for [text] with [paint], or why it is unknown. */
    private static String fontFileFor(TextPaint paint, String text) {
        if (Build.VERSION.SDK_INT < 31) {
            return "（Android 12 以上才查得到）";
        }
        try {
            PositionedGlyphs glyphs = TextRunShaper.shapeTextRun(
                    text, 0, text.length(), 0, text.length(), 0f, 0f, false, paint);
            if (glyphs.glyphCount() == 0) {
                return "（沒有字形）";
            }
            Font font = glyphs.getFont(0);
            File file = font.getFile();
            String name = file != null ? file.getName() : "（記憶體中的字型）";
            return name.startsWith("font-") ? "自訂字型" : name;
        } catch (Throwable throwable) {
            return "（查詢失敗：" + throwable + "）";
        }
    }

    private static Context context() {
        Context current = context;
        if (current != null) {
            return current;
        }
        // The renderer can run before an EmojiView handed over its context.
        try {
            Object application = Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            if (application instanceof Context) {
                context = (Context) application;
            }
        } catch (Throwable ignored) {
            // Keep waiting for an EmojiView.
        }
        return context;
    }

    /**
     * Gboard's answer to "can EmojiCompat process this emoji", changed to false while the custom
     * font is in use, so the emoji stays plain text and is drawn with the paint's font.
     */
    public static boolean useEmojiCompat(boolean available) {
        emojiCompatCalls++;
        return available && typeface() == null;
    }

    static Typeface typeface() {
        Typeface font = typeface;
        if (font != null || failed) {
            return font;
        }
        synchronized (CustomEmojiFont.class) {
            if (typeface == null && !failed) {
                Context current = context();
                if (current == null) {
                    // No EmojiView has been created yet. Try again on the next emoji.
                    return null;
                }
                try {
                    Typeface loaded = Typeface.createFromFile(fontFile(current));
                    // Android answers a file it cannot read as a font with the default font.
                    if (loaded == null || loaded == Typeface.DEFAULT) {
                        throw new IOException("The custom emoji font is not a font Android can read");
                    }
                    typeface = loaded;
                } catch (Throwable throwable) {
                    // A broken font must not break the keyboard: Gboard keeps its own emoji.
                    failed = true;
                    failure = throwable.getClass().getSimpleName() + ": " + throwable.getMessage();
                    Log.e(TAG, "Could not load the custom emoji font", throwable);
                }
            }
            return typeface;
        }
    }

    /** The font file in Gboard's private files, copied from the asset when the APK changed. */
    private static File fontFile(Context context) throws IOException {
        File directory = new File(context.getFilesDir(), DIRECTORY);
        File file = new File(directory, "font-" + apkStamp(context) + ".ttf");
        if (file.isFile() && file.length() > 0) {
            return file;
        }

        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IOException("Cannot create " + directory);
        }
        File[] old = directory.listFiles();
        if (old != null) {
            for (File stale : old) {
                //noinspection ResultOfMethodCallIgnored
                stale.delete();
            }
        }

        File partial = new File(directory, file.getName() + ".tmp");
        try (InputStream input = context.getAssets().open(ASSET);
             OutputStream output = new FileOutputStream(partial)) {
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
        }
        if (!partial.renameTo(file)) {
            //noinspection ResultOfMethodCallIgnored
            partial.delete();
            throw new IOException("Cannot rename " + partial + " to " + file);
        }
        return file;
    }

    /** Changes whenever a new APK is installed, so a font from an older patch is not reused. */
    private static String apkStamp(Context context) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            return Long.toString(info.lastUpdateTime);
        } catch (Throwable throwable) {
            return "0";
        }
    }

    private static String assetSize(Context context) {
        try (InputStream input = context.getAssets().open(ASSET)) {
            long size = 0;
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = input.read(buffer)) != -1) {
                size += read;
            }
            return size + " bytes";
        } catch (Throwable throwable) {
            return "讀不到（" + throwable + "）";
        }
    }

    /**
     * Writes [text] to a file in the phone's Download folder, where the user can open it. Writing
     * there through MediaStore needs no permission on Android 10 and later.
     */
    private static void writeDiagnostic(Context context, String step, String text) {
        if (Build.VERSION.SDK_INT < 29) {
            return;
        }
        try {
            String time = new SimpleDateFormat("HHmmss", Locale.ROOT).format(new Date());
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, "gboard-emoji-" + step + "-" + time + ".txt");
            values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/");
            Uri uri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) {
                return;
            }
            try (OutputStream output = context.getContentResolver().openOutputStream(uri)) {
                if (output != null) {
                    output.write(text.getBytes(StandardCharsets.UTF_8));
                }
            }
        } catch (Throwable throwable) {
            Log.e(TAG, "Could not write the diagnostic file", throwable);
        }
    }
}
