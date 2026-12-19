package app.larptok.extension.custom;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.larptok.extension.LarptokApp;
import app.larptok.extension.LarptokLog;
import app.larptok.extension.LarptokSettings;

/**
 * The font TikTok's interface text uses. TikTok's font engine hands every typeface it builds to
 * {@link #apply}, which answers the chosen font in the same weight and slant. TikTok caches the
 * faces it built, so a change shows after TikTok restarts.
 */
@SuppressWarnings("unused")
public final class LarptokFont {
    public static final String KEY = "font";
    public static final String TIKTOK = "tiktok";
    private static final String FILE_PREFIX = "file:";
    private static final String SYSTEM_PREFIX = "system:";

    /** Android's built-in families, as stored, and how the Hub names them. */
    public static final String[] SYSTEM = {"sans-serif", "serif", "monospace", "sans-serif-condensed",
            "casual", "cursive", "sans-serif-smallcaps", "serif-monospace"};
    public static final String[] SYSTEM_LABELS = {"System (Roboto)", "Serif", "Mono", "Schmal",
            "Verspielt", "Handschrift", "Kapitälchen", "Schreibmaschine"};

    private static final ThreadLocal<int[]> STYLE = new ThreadLocal<int[]>();
    private static volatile Typeface base;
    private static volatile String baseFor;

    private LarptokFont() {
    }

    public static String chosen() {
        return LarptokSettings.getString(KEY, TIKTOK);
    }

    public static String system(String family) {
        return SYSTEM_PREFIX + family;
    }

    public static String file(String name) {
        return FILE_PREFIX + name;
    }

    /** The variable build is about to make a face of this weight and slant. */
    public static void style(int weight, boolean italic) {
        STYLE.set(new int[]{weight, italic ? 1 : 0});
    }

    /** TikTok's face, or the chosen font in its weight and slant. */
    public static Typeface apply(Typeface original) {
        int[] style = STYLE.get();
        STYLE.remove();
        try {
            Typeface chosen = base();
            if (chosen == null || original == null) return original;
            int weight = style != null ? style[0] : weightOf(original);
            boolean italic = style != null ? style[1] == 1 : original.isItalic();
            if (Build.VERSION.SDK_INT >= 28) {
                return Typeface.create(chosen, Math.max(1, Math.min(1000, weight)), italic);
            }
            boolean bold = weight >= 600;
            int flags = bold && italic ? Typeface.BOLD_ITALIC : bold ? Typeface.BOLD : italic ? Typeface.ITALIC : Typeface.NORMAL;
            return Typeface.create(chosen, flags);
        } catch (Throwable t) {
            return original;
        }
    }

    private static int weightOf(Typeface face) {
        if (Build.VERSION.SDK_INT >= 28) return face.getWeight();
        return face.isBold() ? 700 : 400;
    }

    /** The chosen font's regular face, or null for TikTok's own. */
    public static Typeface base() {
        String choice = chosen();
        if (choice.equals(baseFor)) return base;
        Typeface face = load(choice);
        base = face;
        baseFor = choice;
        return face;
    }

    /** The regular face of [choice] ("system:serif", "file:x.ttf"), or null. */
    public static Typeface load(String choice) {
        try {
            if (choice == null || TIKTOK.equals(choice)) return null;
            if (choice.startsWith(SYSTEM_PREFIX)) return Typeface.create(choice.substring(SYSTEM_PREFIX.length()), Typeface.NORMAL);
            if (choice.startsWith(FILE_PREFIX)) {
                File file = new File(dir(), choice.substring(FILE_PREFIX.length()));
                if (!file.isFile()) return null;
                if (Build.VERSION.SDK_INT >= 26) return new Typeface.Builder(file).build();
                return Typeface.createFromFile(file);
            }
        } catch (Throwable t) {
            LarptokLog.e("Could not load font " + choice, t);
        }
        return null;
    }

    /** Where imported font files live: files/larptok/fonts. */
    public static File dir() {
        Context context = LarptokApp.context();
        File dir = new File(context.getFilesDir(), "larptok/fonts");
        if (!dir.isDirectory()) dir.mkdirs();
        return dir;
    }

    /** Imported font file names, sorted. */
    public static List<String> imported() {
        File[] files = dir().listFiles();
        List<String> names = new ArrayList<String>();
        if (files != null) for (File file : files) if (file.isFile()) names.add(file.getName());
        String[] sorted = names.toArray(new String[0]);
        Arrays.sort(sorted, String.CASE_INSENSITIVE_ORDER);
        return Arrays.asList(sorted);
    }
}
