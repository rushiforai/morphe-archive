package io.github.jordanwoodson.extension.shared;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.fonts.Font;
import android.graphics.fonts.FontFamily;
import android.graphics.fonts.FontStyle;
import android.graphics.fonts.FontVariationAxis;
import android.graphics.text.PositionedGlyphs;
import android.graphics.text.TextRunShaper;
import android.os.Build;
import android.view.ContextThemeWrapper;
import android.widget.TextView;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * App font: the app's text in the phone's font or a picked one, and its emojis from a picked font. The patch sends
 * every typeface the app sets, on a Paint or a text view, through {@link #typeface}, which answers one with the same
 * weight and slant. An emoji font goes in as a fallback before Android's own, so only what the text font lacks comes
 * from it. Read once, at the first text: a change applies after a restart, as the settings say.
 */
public final class AppFont {
    /** 0 leaves the app's fonts, 1 is the phone's, 2 a picked file. */
    public static final String TEXT = "app_font";
    /** 0 leaves the phone's emojis, 1 is a picked file. */
    public static final String EMOJI = "emoji_font";
    private static final int PHONE = 1, TEXT_FILE = 2, EMOJI_FILE = 1;
    /** Far more than an app uses; only against one that makes typefaces without end. */
    private static final int MAX_KNOWN = 256;
    /** React Native fonts whose letters are pictures. */
    private static final Pattern ICONS = Pattern.compile("(?i)symbol|icon|awesome|glyph");

    private static volatile AppFont chosen;
    private static final ThreadLocal<String> FAMILY = new ThreadLocal<>();
    private static final Set<Typeface> PICTURES = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    /** The picked text font, or null. */
    private final File text;
    /** The range of its weight axis when it is a variable font, or null. */
    private final int[] weights;
    /** The phone's font when that is the choice, or null. */
    private final Typeface phone;
    private final FontFamily emojis;
    private final Map<Typeface, Typeface> known = new HashMap<>();

    private AppFont(File text, int[] weights, Typeface phone, FontFamily emojis) {
        this.text = text;
        this.weights = weights;
        this.phone = phone;
        this.emojis = emojis;
    }

    // ---------------------------------------------------------------------------------------------
    // Injection points

    /** Injection point: in place of the app's own Paint.setTypeface(Typeface). */
    public static Typeface setTypeface(Paint paint, Typeface typeface) {
        return paint.setTypeface(typeface(typeface));
    }

    /** Injection point: in place of the app's own TextView.setTypeface(Typeface). */
    public static void setTypeface(TextView view, Typeface typeface) {
        view.setTypeface(typeface(typeface));
    }

    /** Injection point: in place of the app's own TextView.setTypeface(Typeface, int). */
    public static void setTypeface(TextView view, Typeface typeface, int style) {
        view.setTypeface(typeface(typeface), style);
    }

    /** Injection point: after the app makes a TextPaint, which has Android's default font until it gets another. */
    public static void created(Paint paint) {
        if (chosen() != null) paint.setTypeface(typeface(null));
    }

    /**
     * Injection point: the start of setTypeface in AppCompat's text views, which Android's TextView calls itself with
     * the font of a layout, or with null for its default. What to use for {@code typeface}: itself when nothing is
     * chosen.
     */
    public static Typeface typeface(Typeface typeface) {
        AppFont font = chosen();
        if (font == null || typeface != null && PICTURES.contains(typeface)) return typeface;
        try {
            return font.replacement(typeface == null ? Typeface.DEFAULT : typeface);
        } catch (RuntimeException | IOException e) {
            Logger.w("app font: " + e.getClass().getSimpleName());
            return typeface;
        }
    }

    /** Injection point: the start of React Native's ReactFontManager.getTypeface, with the family asked for. */
    public static void family(String name) {
        FAMILY.set(name);
    }

    /** Injection point: each return of ReactFontManager.getTypeface. A font of icons stays as it is. */
    public static void loaded(Typeface typeface) {
        String name = FAMILY.get();
        FAMILY.remove();
        if (name != null && typeface != null && ICONS.matcher(name).find()) PICTURES.add(typeface);
    }

    /** Injection point: the start of React Native's applyFontWeightAdjustment. How much bolder {@code typeface} gets. */
    public static int adjustment(Typeface typeface, int adjustment) {
        return typeface != null && PICTURES.contains(typeface) ? 0 : adjustment;
    }

    /**
     * Injection point: a text view React Native made. It measures text by the letters' widths alone. Android 15 draws
     * with room for strokes that reach past them, as script fonts have, and the last word would go to a line that
     * nobody sees.
     */
    public static void drawAsMeasured(TextView view) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM && chosen() != null) view.setUseBoundsForWidth(false);
    }

    // ---------------------------------------------------------------------------------------------

    private static final AppFont NONE = new AppFont(null, null, null, null);

    /** What is chosen, or null for nothing, and until the settings can be read. */
    private static AppFont chosen() {
        AppFont font = chosen;
        if (font == null) {
            Context context = Settings.isRegistered(TEXT) ? Settings.appContext() : null;
            if (context == null) return null;
            synchronized (AppFont.class) {
                font = chosen;
                if (font == null) chosen = font = load(context);
            }
        }
        return font == NONE ? null : font;
    }

    private static AppFont load(Context context) {
        // Android 10 can put fonts together, older ones can't.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return NONE;
        int choice = Settings.getInt(TEXT);
        File text = null;
        int[] weights = null;
        Typeface phone = null;
        FontFamily emojis = null;
        if (choice == TEXT_FILE) {
            try {
                text = FontFile.path(context, TEXT);
                if (text != null) {
                    new Font.Builder(text).build();
                    weights = FontFile.weights(text);
                }
            } catch (IOException | RuntimeException e) {
                Logger.w("app font: this phone can't use the font: " + e.getClass().getSimpleName());
                text = null;
            }
        } else if (choice == PHONE) {
            String family = phoneFamily(context);
            phone = family == null ? Typeface.DEFAULT : Typeface.create(family, Typeface.NORMAL);
        }
        if (Settings.getInt(EMOJI) == EMOJI_FILE) {
            try {
                File file = FontFile.path(context, EMOJI);
                if (file != null) emojis = new FontFamily.Builder(new Font.Builder(file).build()).build();
            } catch (IOException | RuntimeException e) {
                Logger.w("app font: this phone can't use the emoji font: " + e.getClass().getSimpleName());
            }
        }
        if (text == null && phone == null && emojis == null) return NONE;
        Logger.d("app font: text " + (text != null ? weights == null ? "file" : "variable file" : phone != null ? "phone" : "app")
                + ", emojis " + (emojis == null ? "phone" : "file"));
        return new AppFont(text, weights, phone, emojis);
    }

    private Typeface replacement(Typeface original) throws IOException {
        synchronized (known) {
            Typeface made = known.get(original);
            if (made != null) return made;
        }
        Typeface made = make(original);
        synchronized (known) {
            if (known.size() >= MAX_KNOWN) known.clear();
            known.put(original, made);
            known.put(made, made);
        }
        return made;
    }

    private Typeface make(Typeface original) throws IOException {
        int weight = Math.max(FontStyle.FONT_WEIGHT_MIN, Math.min(FontStyle.FONT_WEIGHT_MAX, original.getWeight()));
        boolean italic = original.isItalic();
        FontFamily family;
        if (text != null) {
            Font.Builder font = new Font.Builder(text);
            if (weights != null) {
                int nearest = Math.max(weights[0], Math.min(weights[1], weight));
                font.setFontVariationSettings(new FontVariationAxis[]{new FontVariationAxis("wght", nearest)}).setWeight(nearest);
            }
            family = new FontFamily.Builder(font.build()).build();
        } else {
            Typeface base = phone == null ? original : Typeface.create(phone, weight, italic);
            // The font behind a typeface, to put the emojis after it, can only be asked for since Android 12.
            Font font = emojis == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S ? null : fontOf(base);
            if (font == null) return base;
            family = new FontFamily.Builder(font).build();
        }
        // Android slants and thickens a font that has no such style itself.
        Typeface.CustomFallbackBuilder typeface = new Typeface.CustomFallbackBuilder(family)
                .setStyle(new FontStyle(weight, italic ? FontStyle.FONT_SLANT_ITALIC : FontStyle.FONT_SLANT_UPRIGHT))
                .setSystemFallback("sans-serif");
        if (emojis != null) typeface.addCustomFallback(emojis);
        return typeface.build();
    }

    /** The font {@code typeface} draws letters with. */
    private static Font fontOf(Typeface typeface) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null;
        Paint paint = new Paint();
        paint.setTypeface(typeface);
        PositionedGlyphs glyphs = TextRunShaper.shapeTextRun("A", 0, 1, 0, 1, 0, 0, false, paint);
        return glyphs.glyphCount() == 0 ? null : glyphs.getFont(0);
    }

    /**
     * The font family the phone maker's own apps use for text, such as google-sans-text on a Pixel, or null when the
     * phone names none.
     */
    public static String phoneFamily(Context context) {
        TypedArray values = new ContextThemeWrapper(context, android.R.style.Theme_DeviceDefault)
                .obtainStyledAttributes(android.R.style.TextAppearance_DeviceDefault, new int[]{android.R.attr.fontFamily});
        try {
            String family = values.getString(0);
            return family != null && family.matches("[A-Za-z0-9 _-]{1,64}") ? family : null;
        } finally {
            values.recycle();
        }
    }
}
