package app.schweizerle.extension.beeper;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.SystemClock;

/** The two main colours of the open chat's profile picture, for its scene and the small moments. */
final class ChatTone {
    private static final int GRID = 8;
    /** How much of the theme's accent stays in the contact's colour. */
    private static final float ACCENT_SHARE = .25f;
    private static final float CHANGE_MS = 700f;
    /** Closer hues than this look like one colour. The second one then moves around the wheel. */
    private static final float MIN_HUE_DISTANCE = 32f, COUNTER_HUE = 62f;

    private static int contact;
    private static int warm, cool, fromWarm, fromCool;
    private static long changedMs;

    private ChatTone() {
    }

    static void reset() {
        contact = warm = cool = 0;
        changedMs = 0;
    }

    /** The picture's two main colours, or null for a picture without any. */
    private static int[] pigments(Bitmap picture) {
        try {
            Bitmap small = Bitmap.createScaledBitmap(picture, GRID, GRID, true);
            int[] pixels = new int[GRID * GRID];
            small.getPixels(pixels, 0, GRID, 0, 0, GRID, GRID);
            return PortraitPalette.extract(pixels);
        } catch (RuntimeException e) {
            // The theme's accent is a good answer too.
            return null;
        }
    }

    /** Warm and cool light for a picture. */
    static int[] lights(Bitmap picture, int accent) {
        return lights(pigments(picture), accent);
    }

    private static int[] lights(int[] pair, int accent) {
        int first = vivid(pair == null ? accent : pair[0]);
        return new int[]{first, pair == null ? counter(first) : distinct(first, vivid(pair[1]))};
    }

    static void read(Bitmap picture) {
        int[] pair = pigments(picture);
        contact = pair == null ? 0 : RowTint.harmonize(pair[0], RowTint.PRIMARY_VALUE);
        int[] lights = lights(pair, accent());
        int first = lights[0], second = lights[1];
        if (first != warm || second != cool) {
            fromWarm = warm();
            fromCool = cool();
            warm = first;
            cool = second;
            changedMs = SystemClock.uptimeMillis();
        }
        ChatMoments.refresh();
    }

    /** Readable on the current theme. Falls back to the theme's accent. */
    static int color() {
        int accent = SchemeColors.primaryColor();
        if (accent == 0) accent = 0xFF9CB8E8;
        return contact == 0 ? accent | 0xFF000000
                : RowGlass.blend(RowGlass.onPaper(contact, SchemeColors.baseColor()), accent, ACCENT_SHARE);
    }

    static int warm() {
        return warm == 0 ? accent() : between(fromWarm, warm);
    }

    static int cool() {
        return cool == 0 ? counter(accent()) : between(fromCool, cool);
    }

    static boolean isChanging() {
        return changedMs != 0 && SystemClock.uptimeMillis() - changedMs < CHANGE_MS;
    }

    private static int between(int from, int to) {
        return isChanging() ? RowGlass.blend(from, to, (SystemClock.uptimeMillis() - changedMs) / CHANGE_MS) : to;
    }

    /** The theme's accent as coloured light. */
    static int accent() {
        int accent = SchemeColors.primaryColor();
        return vivid(accent == 0 ? 0xFF62E6C0 : accent);
    }

    /** A neighbour on the colour wheel, for a scene that needs two colours but has one. */
    static int counter(int color) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[0] = (hsv[0] + 360f - COUNTER_HUE) % 360f;
        return Color.HSVToColor(hsv);
    }

    private static int distinct(int first, int second) {
        float[] a = new float[3], b = new float[3];
        Color.colorToHSV(first, a);
        Color.colorToHSV(second, b);
        float distance = Math.abs(a[0] - b[0]);
        return Math.min(distance, 360f - distance) < MIN_HUE_DISTANCE ? counter(first) : second;
    }

    /** Light has no brown and no grey: enough colour and full brightness, only the hue is the picture's. */
    static int vivid(int color) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[1] = Math.max(.50f, Math.min(.78f, hsv[1] * 1.15f));
        hsv[2] = Math.max(.90f, hsv[2]);
        return Color.HSVToColor(hsv);
    }
}
