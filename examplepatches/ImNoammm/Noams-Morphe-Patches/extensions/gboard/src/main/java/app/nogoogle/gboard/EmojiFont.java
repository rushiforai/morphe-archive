package app.nogoogle.gboard;

import android.graphics.Paint;
import android.os.Build;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;

/**
 * Emojis newer than the phone's own font. Their pictures are a font that comes with the keyboard (Fonts) and has only what
 * Android 12L, the oldest Android Gboard runs on, doesn't know.
 */
@SuppressWarnings("unused")
public final class EmojiFont {
    private static final String VERSION = "android.support.text.emoji.emojiCompat_metadataVersion";
    private static final Paint PHONE = new Paint();

    private EmojiFont() {
    }

    /** The newest emoji this Gboard has in its lists. The "Newest emojis" patch puts it here. */
    public static String newest() {
        return null;
    }

    /** Called before Gboard looks for an emoji in the font: true when the phone has it anyway. */
    public static boolean phoneHas(String emoji) {
        return PHONE.hasGlyph(emoji) // Android 12 denies some it has while they end with the sign for "in color"
                || Build.VERSION.SDK_INT < 33 && PHONE.hasGlyph(emoji.replace("\uFE0F", ""));
    }

    /**
     * Called with each text field before Gboard looks which emojis its app can show. Apps with Android's emoji library say so
     * there. These draw their own and say nothing: Google's list (emoji_compat_app_whitelist) gives them all there are, with a
     * box for each one they don't have yet. In the library's numbers they had Emoji 17 (12) and 16 (11) in December 2026, see
     * emojipedia.org/whatsapp and /facebook.
     */
    public static void field(EditorInfo field) {
        int version = "com.whatsapp".equals(field.packageName) ? 12
                : "com.facebook.katana".equals(field.packageName) || "com.facebook.orca".equals(field.packageName) ? 11 : 0;
        if (version == 0) return;
        if (field.extras == null) field.extras = new Bundle();
        if (!field.extras.containsKey(VERSION)) field.extras.putInt(VERSION, version);
    }

    /** True when the patch was applied and this Gboard has emojis the phone doesn't. */
    static boolean useful() {
        return newest() != null && !PHONE.hasGlyph(newest());
    }
}
