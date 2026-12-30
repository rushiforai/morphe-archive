package app.southstar21.extension.youtubemusic.liquidglass;

/**
 * The numbers behind the full-screen album art's blend into the blurred cover: how it fades, and how
 * dark it has to be for the player's text. Colors are 0..1 per channel, as stored (sRGB).
 */
final class CoverBlend {
    /** The contrast white and grey text needs with what's behind it (WCAG AA). */
    static final float TEXT_CONTRAST = 4.5f;
    /** The artist's name: white at 67%, over whatever is behind it. */
    static final float ARTIST_ALPHA = 0.67f;
    /** The times: an even light grey. */
    static final float TIME_GREY = 170 / 255f;
    /** The brightest the glass in the top row may look through to, for its white icons. */
    static final float GLASS_MAX = 0.40f;

    private CoverBlend() {
    }

    /** 0 to 1 with no visible start or end. */
    static float smooth(float t) {
        t = clamp(t);
        return t * t * t * (t * (t * 6f - 15f) + 10f);
    }

    static float clamp(float t) {
        return Math.max(0f, Math.min(1f, t));
    }

    static float linear(float c) {
        return c <= 0.04045f ? c / 12.92f : (float) Math.pow((c + 0.055f) / 1.055f, 2.4);
    }

    static float stored(float l) {
        return l <= 0.0031308f ? l * 12.92f : 1.055f * (float) Math.pow(l, 1 / 2.4) - 0.055f;
    }

    /** {@link #linear} of each of a channel's 256 values. */
    private static final float[] LINEAR = new float[256];

    static {
        for (int i = 0; i < LINEAR.length; i++) LINEAR[i] = linear(i / 255f);
    }

    private static float light(int argb) {
        return 0.2126f * LINEAR[argb >> 16 & 0xFF] + 0.7152f * LINEAR[argb >> 8 & 0xFF] + 0.0722f * LINEAR[argb & 0xFF];
    }

    /** The grey as bright as {@code argb}. */
    static float grey(int argb) {
        return stored(light(argb));
    }

    /** The brightest pixel of each row of a picture {@code width} wide, as greys, without {@code beside} on each side. */
    static float[] rows(int[] pixels, int width, int beside) {
        float[] rows = new float[pixels.length / width];
        for (int y = 0; y < rows.length; y++) {
            float max = 0f;
            for (int i = y * width + beside, end = (y + 1) * width - beside; i < end; i++) max = Math.max(max, light(pixels[i]));
            rows[y] = stored(max);
        }
        return rows;
    }

    /** The brightest of a picture between two of its heights (0 to 1), from its {@link #rows}. */
    static float brightest(float[] rows, float from, float to) {
        int h = rows.length;
        int y0 = Math.max(0, Math.min(h - 1, Math.round(from * h))), y1 = Math.max(y0 + 1, Math.min(h, Math.round(to * h)));
        float max = 0f;
        for (int y = y0; y < y1; y++) max = Math.max(max, rows[y]);
        return max;
    }

    static float contrast(float text, float behind) {
        float a = linear(text) + 0.05f, b = linear(behind) + 0.05f;
        return Math.max(a, b) / Math.min(a, b);
    }

    /** The brightest grey white text at {@code alpha} reads over. */
    static float brightestBehind(float alpha) {
        float low = 0f, high = 1f;
        for (int i = 0; i < 16; i++) {
            float mid = (low + high) / 2f;
            if (contrast(alpha + (1f - alpha) * mid, mid) >= TEXT_CONTRAST) low = mid;
            else high = mid;
        }
        return low;
    }

    /** The brightest grey the even grey {@code text} reads over. */
    static float brightestUnder(float text) {
        return stored(Math.max(0f, (linear(text) + 0.05f) / TEXT_CONTRAST - 0.05f));
    }

    /** What to multiply something as bright as {@code grey} by, to be no brighter than {@code max}. */
    static float dim(float grey, float max) {
        return grey <= max ? 1f : max / grey;
    }

    /** How much black to lay over something as bright as {@code grey}, for the same. */
    static float shade(float grey, float max) {
        return 1f - dim(grey, max);
    }

    /**
     * Whether the pager of the songs' covers rests on one, rather than being swiped: YouTube Music
     * may keep showing a song's cover in it, for the whole song.
     *
     * @param rested it did in the frame before
     * @param same   the page nearest the middle is the one of the frame before
     * @param x      where that page is, and {@code before} where it was
     * @param held   a finger is on the screen
     */
    static boolean rests(boolean rested, boolean same, float x, float before, boolean held) {
        if (Math.abs(x) > 0.5f || !same) return false;
        return rested || !held && Math.abs(before) <= 0.5f;
    }

    /**
     * How much of the top row's own shade there is {@code y} down the page: all of it behind the
     * row's glass and what that bends into view, {@code reach} below the row, then less and less.
     */
    static float rowShade(float y, float rowEnd, float reach) {
        return 1f - smooth((y - rowEnd - reach) / reach);
    }

    /**
     * Two pictures crossfade behind one mask, drawn one after the other: how much of the old one to
     * draw first, where the mask is {@code mask} and the new one, {@code t} of the way in, goes over
     * it at {@code mask * t}. What's under both then keeps showing through as much as the mask says.
     */
    static float before(float mask, float t) {
        float rest = 1f - mask * t;
        return rest <= 0.0001f ? 0f : clamp(1f - (1f - mask) / rest);
    }
}
