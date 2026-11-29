package app.hushmessenger.extension;

import android.content.Context;
import android.graphics.Typeface;
import java.io.File;

/**
 * An emoji font picked from the phone (#255). HushMessenger keeps its own copy, and while Use system emoji is on it takes
 * the place of the phone's emoji font, with Messenger's private Like still drawn from Messenger's own set behind it. A
 * name with no copy, or a copy that no longer loads, leaves the phone's emoji in place.
 */
final class OwnEmojiFont {
    /** Color emoji fonts run far larger than text fonts: Noto Color Emoji is about 10 MB, Apple's close to 50. */
    static final int MAX_MEGABYTES = 64;
    static final long MAX_BYTES = MAX_MEGABYTES * 1024L * 1024L;
    static final String NAME = "hushmessenger-emoji-font";
    /** The picked file's display name, empty or missing when none is picked. */
    static final String NAME_KEY = "own_emoji_font_name";

    private OwnEmojiFont() { }

    /** Where the copy lives, beside Use your own font's but never the same file. */
    static File file(Context context) {
        File folder = FontFile.testFolder;
        return new File(folder != null ? folder : context.getFilesDir(), NAME);
    }

    /** The copy when a font is picked and its copy is there, or null. */
    static File picked(Context context) {
        android.content.SharedPreferences prefs = Settings.preferences;
        if (context == null || prefs == null) return null;
        String name;
        try {
            name = prefs.getString(NAME_KEY, "");
        } catch (ClassCastException damaged) {
            return null;
        }
        if (name == null || name.isEmpty()) return null;
        File copy = file(context);
        return copy.isFile() ? copy : null;
    }

    /** The pick as Messenger would read it at start: its name, size and time, so a new file under one name counts. */
    static String inUse(Context context) {
        File copy = picked(context);
        if (copy == null) return "";
        return Settings.preferences.getString(NAME_KEY, "") + "\n" + copy.length() + "\n" + copy.lastModified();
    }

    /**
     * The picked file's check: it loads in Android the way Use your own font's does, then it has emoji of its own. A file
     * that loads without emoji sets [noEmoji]'s first slot, so the row can say why it was turned down.
     */
    static FontFile.Check check(boolean[] noEmoji) {
        return file -> {
            if (!OwnFont.fileCheck.loads(file)) return false;
            if (FontFile.hasEmoji(file)) return true;
            if (noEmoji != null) noEmoji[0] = true;
            return false;
        };
    }

    /** The copy as a typeface, or null when Android builds none from it. */
    static Typeface load(File copy) {
        try {
            return new Typeface.Builder(copy).build();
        } catch (RuntimeException unreadable) {
            return null;
        }
    }
}
