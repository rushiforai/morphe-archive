package app.schweizerle.extension.beeper;

import static app.schweizerle.extension.beeper.RowGlass.alpha;
import static app.schweizerle.extension.beeper.RowGlass.blend;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

import java.util.List;

/**
 * The bars of a voice message. While it plays, a swell runs with the voice and the bars behind it
 * take on the contact's colour.
 */
@SuppressWarnings("unused")
public final class VoiceWave {
    public static final String TIDE = "tide", DUO = "duo";

    /** Beeper draws a bar of 2 dp every 4 dp. */
    public static final float STEP_DP = 4f;
    private static final Paint BRUSH = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static int ink, head;

    private VoiceWave() {
    }

    private static boolean styled() {
        return !ChatDetails.ORIGINAL.equals(ChatDetails.voice());
    }

    // region Hooks

    /** The bars that have been played, right before they are drawn one after the other. */
    public static void played(List<?> bars) {
        head = bars.size() - 1;
    }

    public static long bar(long color) {
        if (!styled()) return color;
        ink = (int) (color >>> 32);
        return SchemeColors.fromArgb(ChatMoments.marker(ChatMoments.VOICE, 0));
    }

    // endregion

    static void draw(Canvas canvas, float left, float top, float right, float bottom) {
        float dp = Resources.getSystem().getDisplayMetrics().density;
        paint(canvas, left, top, right, bottom, Math.round(left / (STEP_DP * dp)), head, ink, ChatTone.accent(),
                ChatTone.warm(), ChatDetails.voice());
    }

    /** A played bar. Index and head count bars from the left. */
    public static void paint(Canvas c, float left, float top, float right, float bottom, int index, int head,
                             int ink, int accent, int tone, String style) {
        boolean light = Color.luminance(ink) > .5f;
        float width = right - left, middle = (top + bottom) / 2, behind = Math.max(0, head - index);
        if (DUO.equals(style)) {
            BRUSH.setColor(readable(accent, light));
            c.drawRoundRect(left, top, right, bottom, width / 2, width / 2, BRUSH);
            return;
        }
        float swell = (float) Math.exp(-behind * behind / 7f);
        float half = (bottom - top) / 2 * (1 + .42f * swell);
        if (behind < 2) {
            BRUSH.setColor(alpha(readable(tone, light), .30f));
            c.drawRoundRect(left - width, middle - half - width, right + width, middle + half + width,
                    width * 1.5f, width * 1.5f, BRUSH);
        }
        BRUSH.setColor(blend(ink, readable(tone, light), Math.min(.62f, behind * .055f)));
        c.drawRoundRect(left, middle - half, right, middle + half, width / 2, width / 2, BRUSH);
    }

    /** As light or as dark as Beeper's own bars, so it stands out from the same bubble. */
    private static int readable(int color, boolean light) {
        return blend(color, light ? Color.WHITE : Color.BLACK, light ? .38f : .42f) | 0xFF000000;
    }
}
