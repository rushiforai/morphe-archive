package app.southstar21.extension.instagram.look;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.fonts.Font;
import android.graphics.fonts.FontFamily;
import android.graphics.fonts.FontStyle;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

/** Builds the typeface for a chosen font from the files kept in the app's files folder. */
final class FontBuild {
    private static final String TAG = "southstar21/Look";

    private FontBuild() {
    }

    static File pickedFile(Context context) {
        return new File(FontFetch.dir(context), "picked.font");
    }

    static File pickedNameFile(Context context) {
        return new File(FontFetch.dir(context), "picked.txt");
    }

    /**
     * The typeface for [font] read from disk, or null when its files aren't there or can't be read.
     * Reads small local files only. Italics are slanted by Android, since only upright fonts are kept.
     */
    static Typeface load(Context context, int font) {
        if (font == LookSettings.FONT_FILE) return load(context, font, null);
        return load(context, font, FontFetch.WEIGHTS);
    }

    /**
     * For the studio's previews: [font] with every weight when they are there, else with the
     * preview's regular and bold, else null.
     */
    static Typeface loadPreview(Context context, int font) {
        if (font == LookSettings.FONT_FILE || FontFetch.hasAll(context, font)) return load(context, font);
        return load(context, font, FontFetch.PREVIEW_WEIGHTS);
    }

    private static Typeface load(Context context, int font, int[] weights) {
        try {
            if (font == LookSettings.FONT_FILE) return fromPicked(context);
            if (!FontFetch.has(context, font, weights)) return null;
            FontFamily.Builder family = null;
            for (int weight : weights) {
                // Instagram's line height, so its rows fit the font as they fit its own.
                File file = FontMetrics.lined(FontFetch.file(context, font, weight));
                String variation = readText(FontFetch.variationFile(context, font, weight));
                Font.Builder b = new Font.Builder(file).setWeight(weight).setSlant(FontStyle.FONT_SLANT_UPRIGHT);
                if (variation != null) b.setFontVariationSettings(variation);
                family = add(family, b.build());
            }
            return typeface(family);
        } catch (Throwable t) {
            Log.w(TAG, "Fonts: could not load " + LookSettings.FONT_NAMES[font] + ": " + t);
            // A broken download: fetch it again next time rather than fail on every start. Not for
            // an Error (out of memory and the like), which says nothing about the files.
            if (font != LookSettings.FONT_FILE && !(t instanceof Error)) FontFetch.deleteAll(context, font);
            return null;
        }
    }

    private static Typeface fromPicked(Context context) throws IOException {
        File file = pickedFile(context);
        if (!file.isFile() || !FontFetch.looksLikeFont(file)) return null;
        FontFamily.Builder family = null;
        File lined = FontMetrics.lined(file);
        if (hasWeightAxis(file)) {
            // A variable font gets each weight from its axis.
            for (int weight : FontFetch.WEIGHTS) {
                Font f = new Font.Builder(lined).setWeight(weight).setSlant(FontStyle.FONT_SLANT_UPRIGHT)
                        .setFontVariationSettings("'wght' " + weight).build();
                family = add(family, f);
            }
        } else {
            family = add(family, new Font.Builder(lined).setWeight(400).setSlant(FontStyle.FONT_SLANT_UPRIGHT).build());
        }
        return typeface(family);
    }

    private static FontFamily.Builder add(FontFamily.Builder family, Font font) {
        return family == null ? new FontFamily.Builder(font) : family.addFont(font);
    }

    private static Typeface typeface(FontFamily.Builder family) {
        // The system sans stays as the fallback for emoji and scripts the font doesn't have.
        return new Typeface.CustomFallbackBuilder(family.build()).setSystemFallback("sans-serif")
                .setStyle(new FontStyle(400, FontStyle.FONT_SLANT_UPRIGHT)).build();
    }

    /** True when the sfnt table directory has an fvar table with a wght axis. */
    static boolean hasWeightAxis(File file) {
        try (InputStream in = new FileInputStream(file)) {
            byte[] head = new byte[12];
            if (in.read(head) != 12) return false;
            if (head[0] == 't' && head[1] == 't' && head[2] == 'c' && head[3] == 'f') return false;
            int tables = ((head[4] & 0xFF) << 8) | (head[5] & 0xFF);
            byte[] dir = new byte[tables * 16];
            int read = 0;
            while (read < dir.length) {
                int n = in.read(dir, read, dir.length - read);
                if (n <= 0) return false;
                read += n;
            }
            for (int i = 0; i < tables; i++) {
                int o = i * 16;
                if (dir[o] == 'f' && dir[o + 1] == 'v' && dir[o + 2] == 'a' && dir[o + 3] == 'r') return true;
            }
        } catch (IOException ignored) {
            // Treated as a plain font.
        }
        return false;
    }

    private static String readText(File file) {
        if (!file.isFile()) return null;
        try (InputStream in = new FileInputStream(file)) {
            byte[] bytes = new byte[(int) Math.min(file.length(), 512)];
            int n = in.read(bytes);
            return n > 0 ? new String(bytes, 0, n, "UTF-8") : null;
        } catch (IOException e) {
            return null;
        }
    }
}
