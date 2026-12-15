package app.mapsvoice.extension.livecard.nowplaying;

import android.graphics.Bitmap;
import android.graphics.Color;

/**
 * The card's colours from the song's picture, like Material You: the picture's main hue as a light, soft accent
 * (wave and play button), a dark tone of it for content on the accent, and a dark scrim over the picture so white
 * text keeps at least 4.5:1 contrast.
 */
final class ArtColors {
    /** Without a picture, or a grey one: Material blue. */
    private static final float DEFAULT_HUE = 205f;

    final int accent, onAccent, scrim, track;

    private ArtColors(float hue) {
        accent = Color.HSVToColor(new float[]{hue, 0.38f, 0.97f});
        onAccent = Color.HSVToColor(new float[]{hue, 0.85f, 0.20f});
        scrim = Color.HSVToColor(new float[]{hue, 0.55f, 0.16f});
        track = Color.HSVToColor(0x66, new float[]{hue, 0.15f, 0.95f});
    }

    private ArtColors(int accent, int onAccent, int scrim, int track) {
        this.accent = accent;
        this.onAccent = onAccent;
        this.scrim = scrim;
        this.track = track;
    }

    /** Colours part-way between two sets (a colour change interrupted by the next song). */
    static ArtColors mixed(int accent, int onAccent, int scrim, int track) {
        return new ArtColors(accent, onAccent, scrim, track);
    }

    static final ArtColors DEFAULT = new ArtColors(DEFAULT_HUE);

    static ArtColors of(Bitmap bitmap) {
        if (bitmap == null) return DEFAULT;
        try {
            Bitmap small = Bitmap.createScaledBitmap(bitmap, 24, 24, true);
            double x = 0, y = 0, weight = 0;
            float[] hsv = new float[3];
            for (int i = 0; i < 24; i++) {
                for (int j = 0; j < 24; j++) {
                    Color.colorToHSV(small.getPixel(i, j), hsv);
                    double w = hsv[1] * hsv[2];   // colourful and bright pixels count most
                    x += Math.cos(Math.toRadians(hsv[0])) * w;
                    y += Math.sin(Math.toRadians(hsv[0])) * w;
                    weight += w;
                }
            }
            if (small != bitmap) small.recycle();
            if (weight < 24 * 24 * 0.04) return DEFAULT;
            float hue = (float) Math.toDegrees(Math.atan2(y, x));
            return new ArtColors(hue < 0 ? hue + 360 : hue);
        } catch (Throwable t) {
            return DEFAULT;
        }
    }
}
