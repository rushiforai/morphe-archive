package app.southstar21.extension.instagram.look;

import app.southstar21.extension.instagram.Background;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import app.southstar21.extension.instagram.Health;


/**
 * Look's font and text size. The studio calls in here for its previews and the file picker.
 */
public final class LookFonts {
    private static final String TAG = "southstar21/Look";
    /** Where it records that it stopped working. */
    private static final Health.Feature FEATURE = Health.feature("Look", "Font");
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    /** Typefaces the studio has asked for, by font index. */
    private static final Map<Integer, Typeface> previews = new HashMap<>();
    private static boolean started;

    private LookFonts() {
    }

    /** Callback for {@link #preview}: the typeface, or null when it isn't available. */
    public interface Result {
        void done(Typeface typeface);
    }

    /**
     * Called once at the top of Application.onCreate, before Instagram has made a typeface or a
     * screen. With Instagram's font and 100% text this returns after reading two settings (and
     * asking the engine to install before the first activity). Never throws.
     */
    public static void start(Application app) {
        try {
            if (started) return;
            started = true;
            // Instagram's other processes draw nothing.
            if (!app.getPackageName().equals(Application.getProcessName())) return;
            if (Build.VERSION.SDK_INT < 30) return;
            Shapes.readButtonsAtStart();
            if (!LookPatch.SETTINGS.isActive()) return;
            LookEngine.installBeforeFirstActivity(app);
            int font = LookSettings.font();
            int size = LookSettings.TEXT_SIZE.get();
            if (font == LookSettings.FONT_INSTAGRAM && size == 100) return;
            if (size != 100) {
                FontScale.install(app, size);
                Log.d(TAG, "Fonts: text size " + size + "%");
            }
            if (font != LookSettings.FONT_INSTAGRAM) installFont(app, font);
        } catch (Throwable t) {
            Health.report(FEATURE, t);
        }
    }

    private static void installFont(Application app, int font) {
        Typeface family = font == LookSettings.FONT_PHONE ? null : FontBuild.load(app, font);
        if (font == LookSettings.FONT_PHONE) {
            // Android's own default sans in place of Instagram's fonts.
            family = Typeface.create("sans-serif", Typeface.NORMAL);
        }
        if (family == null) {
            // Not on disk yet (or gone): Instagram's font this time, and get it ready for the next start.
            Log.w(TAG, "Fonts: " + LookSettings.FONT_NAMES[font] + " is not on this device yet, using Instagram's");
            if (font != LookSettings.FONT_FILE) fetchInBackground(app, font, FontFetch.WEIGHTS, null);
            return;
        }
        FontApply.apply(app, family);
        Log.d(TAG, "Fonts: " + LookSettings.FONT_NAMES[font] + " applied");
    }

    private static void fetchInBackground(Context context, int font, int[] weights, Runnable then) {
        Context app = context.getApplicationContext();
        Background.runLong(() -> {
            boolean ok = FontFetch.fetch(app, font, weights);
            if (then != null) MAIN.post(then);
            if (!ok) Log.w(TAG, "Fonts: could not fetch " + LookSettings.FONT_NAMES[font]);
        });
    }

    /**
     * Hands the typeface for [font] (a LookSettings.FONT index) to [result] on the main thread,
     * fetching it first if needed: only its regular and bold, all the previews use. Instagram's
     * own font for FONT_INSTAGRAM.
     */
    public static void preview(Context context, int font, Result result) {
        try {
            Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            Typeface known = previews.get(font);
            if (known != null) {
                result.done(known);
                return;
            }
            if (font == LookSettings.FONT_INSTAGRAM) {
                Typeface ig = FontApply.instagramSans;
                if (ig == null) {
                    int id = app.getResources().getIdentifier("prism_sans", "font", app.getPackageName());
                    ig = id == 0 ? null : app.getResources().getFont(id);
                }
                remember(font, ig);
                result.done(ig);
            } else if (font == LookSettings.FONT_PHONE) {
                Typeface sys = FontApply.systemSans != null ? FontApply.systemSans
                        : Typeface.create("sans-serif", Typeface.NORMAL);
                remember(font, sys);
                result.done(sys);
            } else if (font == LookSettings.FONT_FILE) {
                Typeface picked = FontBuild.load(app, font);
                remember(font, picked);
                result.done(picked);
            } else {
                Typeface disk = FontBuild.loadPreview(app, font);
                if (disk != null) {
                    remember(font, disk);
                    result.done(disk);
                    return;
                }
                fetchInBackground(app, font, FontFetch.PREVIEW_WEIGHTS, () -> {
                    Typeface loaded = FontBuild.loadPreview(app, font);
                    remember(font, loaded);
                    result.done(loaded);
                });
            }
        } catch (Throwable t) {
            Log.w(TAG, "Fonts: preview failed: " + t);
            result.done(null);
        }
    }

    /**
     * What Instagram's code gets when it reads Typeface.DEFAULT, DEFAULT_BOLD or SANS_SERIF (the
     * patch routes those reads here, since the fields can't be swapped). The framework's own
     * typeface while the font is Instagram's.
     */
    public static Typeface defaultTypeface() {
        Typeface b = FontApply.base;
        return b != null ? b : Typeface.DEFAULT;
    }

    public static Typeface defaultBold() {
        Typeface b = FontApply.bold;
        return b != null ? b : Typeface.DEFAULT_BOLD;
    }

    public static Typeface sansSerif() {
        Typeface b = FontApply.base;
        return b != null ? b : Typeface.SANS_SERIF;
    }

    /** Instagram's text fonts by descriptor name, and the typefaces already answered. */
    private static final Map<Typeface, Typeface> answered = new java.util.concurrent.ConcurrentHashMap<>();
    private static boolean fontFailed;
    /** Its own flag, so a failing file font hook leaves the repository hook on. */
    private static boolean fileFontFailed;

    /**
     * Called with each typeface Instagram's typeface repository gives out and the descriptor it
     * was asked for. While the font is Instagram's this returns at its first line; otherwise the
     * answer for each distinct typeface is worked out once. Icon, logo and creative fonts stay.
     */
    public static Typeface font(Typeface original, Object descriptor) {
        Typeface base = FontApply.base;
        if (base == null || original == null || fontFailed) return original;
        try {
            Typeface known = answered.get(original);
            if (known != null) return known;
            Typeface mapped = original;
            String name = String.valueOf(descriptor);
            if (name.startsWith("PRISM_SANS") || name.startsWith("INSTAGRAM_SANS")
                    || (name.startsWith("OPTIMISTIC_") && !name.startsWith("OPTIMISTIC_MONO"))) {
                int weight = original.getWeight();
                if (name.contains("SEMI_BOLD") || name.contains("SEMIBOLD")) weight = 600;
                else if (name.contains("BOLD")) weight = 700;
                else if (name.contains("MEDIUM")) weight = 500;
                else if (name.contains("LIGHT")) weight = 300;
                mapped = Typeface.create(base, weight, name.contains("ITALIC") || original.isItalic());
            }
            answered.put(original, mapped);
            return mapped;
        } catch (Throwable t) {
            fontFailed = true;
            Health.report(FEATURE, t);
            return original;
        }
    }

    /**
     * Called with each typeface Instagram's file font loader builds (variable fonts it keeps in
     * files) and the loader. Worked out once per typeface; returns at the first line while the
     * font is Instagram's.
     */
    public static Typeface fileFont(Typeface original, Object loader) {
        Typeface base = FontApply.base;
        if (base == null || original == null || fileFontFailed) return original;
        return fileFont(original, loader, original.isItalic());
    }

    /**
     * The same, with the loader's own italic flag (what it sets the 'ital' axis from), which the
     * typeface it built may not report.
     */
    public static Typeface fileFont(Typeface original, Object loader, boolean italic) {
        Typeface base = FontApply.base;
        if (base == null || original == null || fileFontFailed) return original;
        try {
            Typeface known = answered.get(original);
            if (known != null) return known;
            String path = "";
            int weight = original.getWeight();
            for (java.lang.reflect.Field f : loader.getClass().getDeclaredFields()) {
                f.setAccessible(true);
                if (f.getType() == File.class) path = String.valueOf(f.get(loader));
                else if (f.getType() == String.class) path += "|" + f.get(loader);
                else if (f.getType() == int.class) {
                    // The loader's weight; any other int is not one.
                    int w = f.getInt(loader);
                    if (w >= 1 && w <= 1000) weight = w;
                }
            }
            Typeface mapped = original;
            if (isTextFontFile(path)) mapped = Typeface.create(base, weight, italic || original.isItalic());
            answered.put(original, mapped);
            return mapped;
        } catch (Throwable t) {
            fileFontFailed = true;
            Health.report(FEATURE, t);
            return original;
        }
    }

    /**
     * Hook: the text Litho is about to lay out. Bold names Instagram only draws bold are measured
     * bold too while a Look font is in use; returns [text] at its first line otherwise.
     */
    public static CharSequence layoutText(CharSequence text) {
        if (FontApply.base == null) return text;
        return FontMeasure.measured(text);
    }

    /** Hook: Litho's Paint.getOffsetForAdvance when it cuts text for its own ellipsis. */
    public static int offsetForAdvance(android.graphics.Paint paint, CharSequence text, int start, int end,
                                       int contextStart, int contextEnd, boolean rtl, float advance) {
        if (FontApply.base == null) {
            return paint.getOffsetForAdvance(text, start, end, contextStart, contextEnd, rtl, advance);
        }
        return FontMeasure.offsetForAdvance(paint, text, start, end, contextStart, contextEnd, rtl, advance);
    }

    /** Instagram's own text fonts; its creative and icon fonts come through the same loaders. */
    private static boolean isTextFontFile(String path) {
        String p = path.toLowerCase(java.util.Locale.ROOT);
        return p.contains("optimistic") || p.contains("instagram_sans") || p.contains("prism");
    }

    private static void remember(int font, Typeface typeface) {
        if (typeface != null) previews.put(font, typeface);
    }

    /**
     * Hook: an Instagram activity has put a new configuration into its resources (it handles size
     * changes itself). Sets the text size back; returns at its first line at 100%.
     */
    public static void configurationChanged(Activity activity) {
        if (!FontScale.installed) return;
        FontScale.reapply(activity);
    }

    /** Lets the user pick a .ttf or .otf file; [onPicked] runs on the main thread once it's saved. */
    public static void pickFile(Activity activity, Runnable onPicked) {
        FontPick.start(activity, onPicked);
    }

    /** A new file was picked: the preview of the old one is stale. Main thread. */
    static void forgetPicked() {
        previews.remove(LookSettings.FONT_FILE);
    }

    /** The length of [bytes] up to [n] without a UTF-8 character cut off at the end. */
    static int utf8Start(byte[] bytes, int n) {
        int last = n - 1;
        while (last > 0 && (bytes[last] & 0xC0) == 0x80) last--;
        int lead = bytes[last] & 0xFF;
        int length = lead < 0x80 ? 1 : lead >= 0xF0 ? 4 : lead >= 0xE0 ? 3 : lead >= 0xC0 ? 2 : 1;
        return last + length <= n ? n : last;
    }

    /** The picked file's name, or null if none was picked yet. */
    public static String pickedFileName(Context context) {
        try {
            File file = FontBuild.pickedNameFile(context);
            if (!file.isFile() || !FontBuild.pickedFile(context).isFile()) return null;
            try (InputStream in = new FileInputStream(file)) {
                byte[] bytes = new byte[(int) Math.min(file.length(), 256)];
                int n = in.read(bytes);
                // A longer name is cut where a character starts, not in the middle of one.
                if (n > 0 && n < file.length()) n = utf8Start(bytes, n);
                return n > 0 ? new String(bytes, 0, n, "UTF-8") : null;
            }
        } catch (IOException e) {
            return null;
        }
    }
}
