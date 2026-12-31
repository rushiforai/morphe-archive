package io.github.forsigh.waze.extension.audioapps.radars;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.view.View;
import android.view.ViewGroup;

/**
 * The radar card, large enough for a glance from a motorcycle, and a frame around the whole screen while a camera is
 * ahead. Amber within the limit; red over it, the frame flashing. Drawn from Forsigh's card (see apply.py).
 */
final class AlertCard {
    static final int WIDTH = 340, HEIGHT = 144; // dp
    private static final int AMBER = 0xFFFFB300, RED = 0xFFC62828, YELLOW = 0xFFFFEB3B;
    private static final Paint P = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static GradientDrawable frame;
    private static ViewGroup framed;

    private AlertCard() {
    }

    static void draw(Canvas c, View card, int[] cam, int distance, int kmh, int warn) {
        Context context = card.getContext();
        float dp = context.getResources().getDisplayMetrics().density, w = card.getWidth(), h = card.getHeight();
        boolean over = cam[2] > 0 && kmh > cam[2];
        boolean night = RadarExtras.night(cam[0] / 1e6, cam[1] / 1e6, System.currentTimeMillis());
        // a black card reflects the sun, an amber one dazzles at night
        int back = over ? RED : night ? 0xFF0B0B0D : AMBER, ink = over ? Color.WHITE : night ? AMBER : Color.BLACK;
        P.setColor(back);
        c.drawRoundRect(0, 0, w, h, 18 * dp, 18 * dp, P);

        P.setTextAlign(Paint.Align.CENTER);
        P.setTypeface(Typeface.DEFAULT_BOLD);
        float x = 60 * dp, y = 60 * dp;
        P.setColor(Color.WHITE);
        c.drawCircle(x, y, 50 * dp, P);
        P.setColor(0xFFD32F2F);
        c.drawCircle(x, y, 48 * dp, P);
        P.setColor(Color.WHITE);
        c.drawCircle(x, y, 38 * dp, P);
        P.setColor(Color.BLACK);
        text(c, cam[2] > 0 ? String.valueOf(Texts.speed(cam[2])) : "!", x, y + 15 * dp, 66 * dp, 42 * dp);

        P.setTextAlign(Paint.Align.LEFT);
        P.setColor(ink);
        x = 122 * dp;
        float room = w - x - 14 * dp;
        text(c, Texts.distance(distance), x, 54 * dp, room, 54 * dp);
        text(c, Radars.title(cam), x, 82 * dp, room, 20 * dp);
        int volume = volume(context);
        if (volume < 50) { // the beeps would hardly be heard: at a third of the volume they are 32 dB lower
            text(c, "\uD83D\uDD07 " + volume + " %", x, 109 * dp, room, 26 * dp);
        } else {
            text(c, (kmh < 0 ? "" : Texts.speed(kmh) + " " + Texts.speedUnit() + "  ·  ") + RadarExtras.name(cam),
                    x, 106 * dp, room, 18 * dp);
        }

        // fills up as the camera gets closer
        float left = 14 * dp, right = w - left, top = h - 26 * dp, bottom = h - 12 * dp;
        P.setColor(ink & 0x40FFFFFF);
        c.drawRoundRect(left, top, right, bottom, 7 * dp, 7 * dp, P);
        P.setColor(ink);
        float near = warn <= 0 ? 1 : Math.max(0.06f, Math.min(1, 1 - distance / (float) warn));
        c.drawRoundRect(left, top, left + (right - left) * near, bottom, 7 * dp, 7 * dp, P);
    }

    /** One line, smaller when it is too long. */
    private static void text(Canvas c, String text, float x, float y, float room, float size) {
        P.setTextSize(size);
        P.setTextSize(Math.min(size, size * room / P.measureText(text)));
        c.drawText(text, x, y, P);
    }

    /** Of the beeps and the music, in percent. */
    private static int volume(Context context) {
        AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        return 100 * am.getStreamVolume(AudioManager.STREAM_MUSIC) / am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
    }

    /** Around the screen {@code card} is on; it covers no guidance, and is seen from the corner of the eye. */
    static void frame(View card, boolean over, boolean flash) {
        if (!(card.getRootView() instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) card.getRootView();
        if (framed != root) {
            unframe();
            framed = root;
            frame = new GradientDrawable();
            root.getOverlay().add(frame);
        }
        frame.setBounds(0, 0, root.getWidth(), root.getHeight());
        // yellow and red: white is lost on a map by day, black by night
        frame.setStroke(Math.min(root.getWidth(), root.getHeight()) / 34, !over ? AMBER : flash ? YELLOW : RED);
    }

    static void unframe() {
        if (framed != null) framed.getOverlay().remove(frame);
        framed = null;
    }
}
