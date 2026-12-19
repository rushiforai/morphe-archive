package app.mapsvoice.extension.livecard.nowplaying;

import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

/**
 * The font of the Live card and its settings: the one Maps' own text uses (Maps asks Google Play services for Google Sans
 * and falls back to a system font without them), copied from a text of Maps on the screen; Android's sans-serif until one
 * is found. Moved out of {@link NowPlayingCard} (cleanup, 2026-12-19); the card looks it up and remembers it here.
 */
final class MapsFont {
    static final int REGULAR = 400, MEDIUM = 500, BOLD = 700;

    /** The font the card found on Maps' screen, or null. */
    private static Typeface foundFont;

    private MapsFont() {
    }

    static void found(Typeface font) {
        foundFont = font;
    }

    /** Maps' font for a settings page over [host]: from a text on its screen, or the one the card found, or null. */
    static Typeface mapsFont(android.app.Activity host) {
        TextView sample = mapsText(host.getWindow().getDecorView(), 0);
        return sample != null ? sample.getTypeface() : foundFont;
    }

    static Typeface weighted(Typeface mapsFont, int weight) {
        if (mapsFont == null) {
            if (weight >= BOLD) return Typeface.create("sans-serif", Typeface.BOLD);
            return Typeface.create(weight >= MEDIUM ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL);
        }
        // Maps may load only one weight of Google Sans: bold then asks Android for a synthetic bold.
        if (weight >= BOLD) return Typeface.create(mapsFont, Typeface.BOLD);
        if (android.os.Build.VERSION.SDK_INT >= 28) return Typeface.create(mapsFont, weight, false);
        return Typeface.create(mapsFont, weight >= BOLD ? Typeface.BOLD : Typeface.NORMAL);
    }

    /**
     * Words, not an icon font's name: several words, or one capitalised word ("Search"; icon fonts use lower-case
     * names like "search" or "arrow_back").
     */
    private static boolean isWords(String text) {
        if (text.isEmpty() || text.indexOf('_') >= 0) return false;
        if (text.indexOf(' ') > 0) return true;
        return text.length() >= 3 && Character.isUpperCase(text.charAt(0)) && Character.isLetter(text.charAt(1));
    }

    /**
     * Whether [tf] is a font of Maps' own (Google Sans) and not Android's: Maps' texts show in Android's font until Google
     * Sans has arrived, and some always use it. Told apart letter by letter: whole words of two fonts can be about as
     * wide, single letters aren't.
     */
    private static boolean ownFont(Typeface tf) {
        if (tf == null) return false;
        Typeface system = android.os.Build.VERSION.SDK_INT >= 28
                ? Typeface.create(Typeface.DEFAULT, tf.getWeight(), tf.isItalic())
                : Typeface.create(Typeface.DEFAULT, tf.getStyle());
        return letterDifference(tf, system) > 0.04f
                && letterDifference(tf, Typeface.create("sans-serif-medium", Typeface.NORMAL)) > 0.04f;
    }

    /** How different two fonts' letter widths are: 0 = the same font. */
    static float letterDifference(Typeface a, Typeface b) {
        android.graphics.Paint pa = new android.graphics.Paint(), pb = new android.graphics.Paint();
        pa.setTextSize(100);
        pb.setTextSize(100);
        pa.setTypeface(a);
        pb.setTypeface(b);
        String letters = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        float diff = 0, total = 0;
        for (int i = 0; i < letters.length(); i++) {
            String c = letters.substring(i, i + 1);
            float wa = pa.measureText(c), wb = pb.measureText(c);
            diff += Math.abs(wa - wb);
            total += wb;
        }
        return total == 0 ? 0 : diff / total;
    }

    /**
     * A text of Maps' on the screen: words (see {@link #isWords}), shown, in Maps' own font (see {@link #ownFont}).
     */
    static TextView mapsText(View v, int depth) {
        if (v == null || depth > 60 || v.getVisibility() != View.VISIBLE) return null;
        if (v.getClass().getName().startsWith("app.mapsvoice.")) return null;
        if (v instanceof TextView && !(v instanceof android.widget.EditText) && v.getWidth() > 0) {
            CharSequence text = ((TextView) v).getText();
            if (text != null && isWords(text.toString().trim()) && ownFont(((TextView) v).getTypeface())) {
                return (TextView) v;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                TextView found = mapsText(g.getChildAt(i), depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }
}
