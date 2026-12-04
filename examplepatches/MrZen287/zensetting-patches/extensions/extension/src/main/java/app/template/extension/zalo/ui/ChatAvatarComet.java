package app.template.extension.zalo.ui;

import android.animation.ValueAnimator;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
import android.graphics.SweepGradient;
import android.os.SystemClock;
import android.view.View;

import app.template.extension.zalo.settings.NezumiPrefs;

public final class ChatAvatarComet {
    public static final String MASTER_ENABLED = "avatar_borders_enabled";
    public static final String ENABLED = "chat_avatar_comet";
    public static final String LIST_ENABLED = "chat_avatar_comet_list";
    public static final String COLOR = "chat_avatar_comet_color";
    private static final int[][] COLORS = {
        {0xFF82BAFF, 0xFFF0F9FF},
        {0xFF267CF5, 0xFFE6F8FF},
        {0xFFD3A46E, 0xFFFFF9EE}
    };
    private static final Paint PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final SweepGradient[] SHADERS = new SweepGradient[COLORS.length];

    private ChatAvatarComet() {}

    public static void drawRowAvatarAndRestore(View view, Canvas canvas) {
        try {
            draw(view, canvas);
        } finally {
            canvas.restore();
        }
    }

    private static void draw(View view, Canvas canvas) {
        float center = Math.round(28 * view.getResources().getDisplayMetrics().density) / 2f;
        if (drawRing(view, canvas, center, center, center, ENABLED) && view.isAttachedToWindow()) {
            view.postInvalidateOnAnimation();
        }
    }

    private static final WeakHashMap<Object, WeakReference<View>> LIST_AVATARS = new WeakHashMap<>();

    public static void markListAvatar(View row, Object avatar) {
        LIST_AVATARS.put(avatar, new WeakReference<>(row));
    }

    public static void drawListAvatar(Object avatar, Canvas canvas, int width, int height) {
        WeakReference<View> reference = LIST_AVATARS.get(avatar);
        View row = reference == null ? null : reference.get();
        if (row == null) return;
        float x = width / 2f;
        float y = height / 2f;
        if (drawRing(row, canvas, x, y, Math.min(x, y), LIST_ENABLED) && row.isAttachedToWindow()) {
            row.postInvalidateDelayed(32);
        }
    }

    public static boolean isEnabled(SharedPreferences prefs) {
        return prefs.getBoolean(MASTER_ENABLED, prefs.getBoolean(ENABLED, true) || prefs.getBoolean(LIST_ENABLED, true));
    }

    private static boolean drawRing(View view, Canvas canvas, float centerX, float centerY, float halfSize, String enableKey) {
        if (!view.isShown()) return false;
        SharedPreferences prefs = NezumiPrefs.of(view.getContext());
        if (!isEnabled(prefs) || !prefs.getBoolean(enableKey, true)) return false;
        int color = prefs.getInt(COLOR, 0);
        if (color < 0 || color >= COLORS.length) color = 0;
        float density = view.getResources().getDisplayMetrics().density;

        float radius = halfSize - density;
        if (radius <= 0) return false;

        SweepGradient shader = SHADERS[color];
        if (shader == null) {
            int trail = COLORS[color][0];
            shader = new SweepGradient(0, 0,
                new int[] {0, 0, trail & 0x26FFFFFF, trail, COLORS[color][1], 0},
                new float[] {0f, .64f, .71f, .92f, .975f, 1f});
            SHADERS[color] = shader;
        }
        boolean animate = android.os.Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled();
        float angle = animate ? (SystemClock.uptimeMillis() % 3200L) * (360f / 3200f) : 0f;
        int checkpoint = canvas.save();
        canvas.translate(centerX, centerY);
        canvas.rotate(angle);
        PAINT.setStyle(Paint.Style.STROKE);
        PAINT.setStrokeWidth(1.5f * density);
        PAINT.setShader(shader);
        canvas.drawCircle(0, 0, radius, PAINT);
        canvas.restoreToCount(checkpoint);
        return animate;
    }
}