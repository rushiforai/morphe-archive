package app.jaydenlu.extension.gboard;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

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

    private CustomEmojiFont() {
    }

    /** Called from each EmojiView constructor. Remembers the application context only. */
    public static void init(Context viewContext) {
        if (context == null && viewContext != null) {
            Context application = viewContext.getApplicationContext();
            context = application != null ? application : viewContext;
        }
    }

    /** Sets the custom font on the paint that draws an emoji, when the font could be loaded. */
    public static void apply(TextPaint paint) {
        Typeface font = typeface();
        if (font != null && paint != null) {
            paint.setTypeface(font);
        }
    }

    /**
     * Gboard's answer to "can EmojiCompat process this emoji", changed to false while the custom
     * font is in use, so the emoji stays plain text and is drawn with the paint's font.
     */
    public static boolean useEmojiCompat(boolean available) {
        return available && typeface() == null;
    }

    static Typeface typeface() {
        Typeface font = typeface;
        if (font != null || failed) {
            return font;
        }
        synchronized (CustomEmojiFont.class) {
            if (typeface == null && !failed) {
                Context current = context;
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
                    Log.e(TAG, "Could not load the custom emoji font", throwable);
                }
            }
            return typeface;
        }
    }

    /** The font file in Gboard's private files, copied from the asset when the APK changed. */
    private static File fontFile(Context context) throws IOException {
        File directory = new File(context.getFilesDir(), DIRECTORY);
        File file = new File(directory, "font-" + apkStamp(context));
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
}
