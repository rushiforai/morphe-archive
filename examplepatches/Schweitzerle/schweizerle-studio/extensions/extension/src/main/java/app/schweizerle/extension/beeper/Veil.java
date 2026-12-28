package app.schweizerle.extension.beeper;

import static app.schweizerle.extension.beeper.RowGlass.alpha;
import static app.schweizerle.extension.beeper.RowGlass.blend;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.util.Log;

import java.lang.reflect.Constructor;

/**
 * What lies between the chat and a message that is held down. Beeper fills the screen with the
 * accent colour, which is plain red with a red palette. This is the dark of a room instead, with
 * the contact's two lights in opposite corners. It is dark in both themes: Beeper writes on it in white.
 */
@SuppressWarnings("unused")
public final class Veil {
    private static final int NIGHT = 0xFF0A0C13;
    private static final Paint BRUSH = new Paint(Paint.DITHER_FLAG);
    private static Constructor<?> solid;
    private static boolean unsupported;

    private Veil() {
    }

    /** Called with Beeper's brush for the whole screen. */
    public static Object cover(Object brush) {
        if (unsupported || !ChatDetails.hasVeil()) return brush;
        try {
            if (solid == null) {
                // 4.64.0: wkc is SolidColor.
                solid = Class.forName("wkc", false, Veil.class.getClassLoader()).getDeclaredConstructor(long.class);
                solid.setAccessible(true);
            }
            return solid.newInstance(SchemeColors.fromArgb(ChatMoments.marker(ChatMoments.VEIL, 0)));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            unsupported = true;
            Log.w("SchweizerlePatches", "Brush for long press unavailable");
            return brush;
        }
    }

    static void draw(Canvas canvas, float left, float top, float right, float bottom) {
        boolean chat = AvatarBackdrop.inConversation();
        int warm = chat ? ChatTone.warm() : ChatTone.accent();
        canvas.save();
        canvas.translate(left, top);
        paint(canvas, right - left, bottom - top, warm, chat ? ChatTone.cool() : ChatTone.counter(warm), 1f);
        canvas.restore();
    }

    public static void paint(Canvas c, float w, float h, int warm, int cool, float opacity) {
        BRUSH.setShader(null);
        BRUSH.setColor(alpha(blend(NIGHT, blend(warm, cool, .5f), .09f), .90f * opacity));
        c.drawRect(0, 0, w, h, BRUSH);
        glow(c, w, h, w * .04f, h * .98f, Math.max(w, h * .62f), warm, .34f * opacity);
        glow(c, w, h, w * .98f, h * .04f, Math.max(w, h * .50f), cool, .26f * opacity);
        BRUSH.setShader(null);
    }

    private static void glow(Canvas c, float w, float h, float x, float y, float radius, int color, float level) {
        BRUSH.setColor(Color.BLACK);
        BRUSH.setShader(new RadialGradient(x, y, radius,
                new int[]{alpha(color, level), alpha(color, level * .38f), alpha(color, 0)},
                new float[]{0, .45f, 1}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, BRUSH);
    }
}
