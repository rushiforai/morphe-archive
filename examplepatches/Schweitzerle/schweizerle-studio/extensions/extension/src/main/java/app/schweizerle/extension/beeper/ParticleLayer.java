package app.schweizerle.extension.beeper;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;

import static app.schweizerle.extension.beeper.InboxFinish.*;
import static app.schweizerle.extension.beeper.PatchSettings.*;

/** A separate display list. A moving spark must not re-record the chat rows or wallpaper. */
public final class ParticleLayer extends View {
    /** Height of the header in the studio. */
    public static final float PREVIEW_HEADER = 74f;
    private static final float TOOLBAR = 64f, DOCK = 86f, STATUS = 24f, EDGE = 26f;
    private static final long CALM_FRAME_MS = 33L;
    private static final float ARRIVAL_MS = 900f;

    private final ParticleField field = new ParticleField();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Rect cell = new Rect();
    private final RectF unit = new RectF(-.5f, -.5f, .5f, .5f);
    private final boolean preview;
    private String rows = NONE, top = NONE;
    private float detail, headerDetail, density, force, scale, lastX, lastY;
    private boolean dark, dragging;
    private long clock, since, movedAt;

    public ParticleLayer(Context context, boolean preview) {
        super(context);
        this.preview = preview;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setVisibility(INVISIBLE);
    }

    static ParticleLayer create(View parent) {
        SharedPreferences p = preferences(parent.getContext());
        if (!p.getBoolean(KEY_PARTICLES, true)) return null;
        String finish = p.getString(KEY_INBOX_FINISH, NONE);
        boolean link = p.getBoolean(KEY_LINK_FINISH, true);
        String header = link ? finish : p.getString(KEY_HEADER_FINISH, NONE);
        if (!glassBars(p)) return null;
        if (!animated(finish) && !animated(header)) return null;
        ParticleLayer layer = new ParticleLayer(parent.getContext(), false);
        layer.configure(finish, header, p.getFloat(KEY_INBOX_DETAIL, DEFAULT_DETAIL),
                p.getFloat(link ? KEY_INBOX_DETAIL : KEY_HEADER_DETAIL, DEFAULT_DETAIL),
                p.getFloat(KEY_DENSITY, DEFAULT_DENSITY), p.getFloat(KEY_FORCE, DEFAULT_FORCE), SchemeColors.baseColor());
        return layer;
    }

    public void configure(String finish, String header, float amount, float above, float density, float force, int base) {
        rows = finish;
        top = header;
        detail = amount;
        headerDetail = above;
        this.density = density;
        this.force = force;
        tone(base);
    }

    void tone(int base) {
        dark = SchemeColors.isDark(base);
        invalidate();
    }

    public void show(boolean enabled) {
        boolean visible = enabled && density > 0 && Landscape.motion(true)
                && (animated(rows) && detail > 0 || animated(top) && headerDetail > 0);
        if (visible == (getVisibility() == VISIBLE)) return;
        clock = since = 0;
        release();
        setVisibility(visible ? VISIBLE : INVISIBLE);
    }

    private void release() {
        dragging = false;
        field.release();
    }

    public void motion(MotionEvent event) {
        if (getVisibility() != VISIBLE || scale <= 0 || force <= 0) return;
        int action = event.getActionMasked();
        if (event.getPointerCount() != 1 || action != MotionEvent.ACTION_MOVE && action != MotionEvent.ACTION_DOWN) {
            release();
            return;
        }
        float x = (preview ? event.getX() : event.getRawX()) / scale;
        float y = (preview ? event.getY() : event.getRawY()) / scale;
        if (action == MotionEvent.ACTION_MOVE && dragging) {
            field.drag(x, y, x - lastX, y - lastY, (event.getEventTime() - movedAt) * .001f, force);
        } else {
            field.touch(x, y, force);
        }
        postInvalidateOnAnimation();
        dragging = true;
        movedAt = event.getEventTime();
        lastX = x;
        lastY = y;
    }

    @Override
    public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        release();
        clock = 0;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        if (!hasWindowFocus() || !isShown() || !Landscape.motion(true) || getHeight() == 0 || getWidth() == 0) return;
        if (waits(rows) | waits(top)) return;
        long now = SystemClock.uptimeMillis();
        if (since == 0) since = now;
        float dt = clock == 0 ? 0 : Math.min(.05f, (now - clock) * .001f);
        clock = now;
        scale = getResources().getDisplayMetrics().density;
        float w = getWidth() / scale, h = getHeight() / scale;
        WindowInsets insets = getRootWindowInsets();
        float bar = preview ? 0 : insets == null ? STATUS : insets.getSystemWindowInsetTop() / scale;
        float split = bar + (preview ? PREVIEW_HEADER : TOOLBAR), end = h - (preview ? 0 : DOCK);
        field.advance(dt, w, h, density, air(animated(rows) ? rows : top));
        float arrival = ramp(0, ARRIVAL_MS, now - since);
        c.save();
        c.scale(scale, scale);
        c.clipRect(0, bar, w, end);
        // What is near lies above what is far.
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < field.count; i++) {
                ParticleField.Speck s = field.points[i];
                if (s.depth > .7f != (pass == 1)) continue;
                boolean header = s.y < split;
                String style = header ? top : rows;
                float room = Math.min(1, Math.min(s.y - bar, end - s.y) / EDGE + 1);
                float strength = (header ? headerDetail : detail) * room * arrival * calm(s, header, w);
                if (animated(style) && room > 0) speck(c, s, style, strength, h);
            }
        }
        c.restore();
        if (field.isStirred()) postInvalidateOnAnimation();
        else postInvalidateDelayed(CALM_FRAME_MS);
    }

    /** Whether the pictures of a decor are still being computed. */
    private boolean waits(String kind) {
        return animated(kind) && !Sprites.isReady(kind, !dark, this::postInvalidate);
    }

    /** Words stay readable: the text columns of list and header get less of everything. */
    private static float calm(ParticleField.Speck s, boolean header, float w) {
        float stir = Math.min(.5f, (Math.abs(s.vx) + Math.abs(s.vy)) * .004f);
        float words = header ? 1 - ramp(w * .26f, w * .46f, s.x) : ramp(62, 100, s.x) * (1 - ramp(w - 74, w - 16, s.x));
        return Math.min(1, 1 - .62f * words + stir);
    }

    private static float ramp(float from, float to, float v) {
        float t = Math.max(0, Math.min(1, (v - from) / (to - from)));
        return t * t * (3 - 2 * t);
    }

    private static ParticleField.Air air(String style) {
        switch (style) {
            case SAKURA:
                return ParticleField.Air.PETAL;
            case REEF:
                return ParticleField.Air.BUBBLE;
            case FIREFLY:
                return ParticleField.Air.FIREFLY;
            case EMBER:
                return ParticleField.Air.SPARK;
            case SNOW:
                return ParticleField.Air.SNOW;
            default:
                return ParticleField.Air.STAR;
        }
    }

    private void speck(Canvas c, ParticleField.Speck s, String style, float level, float h) {
        float t = field.time() * s.speed, near = ramp(.72f, .95f, s.depth), alpha = (.55f + .45f * s.depth) * (1 - .5f * near);
        float size, turn = 0, wide = 1, tall = 1;
        // A crystal far away is nothing but a soft flake.
        int variant = SNOW.equals(style) && s.depth < .5f ? 2 + s.variant % 2 : s.variant;
        switch (style) {
            case SAKURA:
                size = 14;
                turn = s.phase * 57 + 34 * t * (s.variant % 2 == 0 ? 1 : -1) + s.vx * .12f;
                tall = .30f + .70f * Math.abs((float) Math.cos(t * 1.25f + s.phase));
                break;
            case REEF:
                size = 9.5f;
                wide = 1 + .05f * (float) Math.sin(t * 5 + s.phase);
                tall = 2 - wide;
                break;
            case FIREFLY:
                // A quick flash that fades slowly, each at its own pace.
                float beat = t * .23f + s.phase;
                beat -= (float) Math.floor(beat);
                alpha *= .10f + .90f * (beat < .12f ? beat / .12f : (float) Math.exp(-(beat - .12f) * 3.6f));
                size = 23;
                break;
            case EMBER:
                // Sparks cool down while they rise.
                float height = Math.max(0, Math.min(1, 1 - s.y / h));
                alpha *= (1 - ramp(.35f, 1f, height)) * (.72f + .28f * (float) Math.sin(t * 13 + s.phase * 5));
                size = 13 - 5 * height;
                turn = s.phase * 57 + 80 * t;
                break;
            case SNOW:
                size = variant < 2 ? 13 : 7;
                turn = s.phase * 57 + 16 * t;
                break;
            default:
                float light = .5f + .5f * (float) Math.sin(t * 1.9f + s.phase);
                alpha *= .28f + .72f * light * light;
                size = s.variant % 2 == 0 ? 8 : 15;
                break;
        }
        size *= s.size * (.62f + .62f * s.depth) * (1 + .7f * near);
        alpha = Math.max(0, Math.min(1, alpha * level * 1.25f));
        if (alpha < .01f) return;
        Bitmap sheet = Sprites.sheet(style, !dark);
        int left = variant * Sprites.CELL, above = near > .3f ? Sprites.CELL : 0;
        if (above > 0) size *= Sprites.ROOM;
        cell.set(left, above, left + Sprites.CELL, above + Sprites.CELL);
        paint.setAlpha(Math.round(255 * alpha));
        c.save();
        c.translate(s.x, s.y);
        c.rotate(turn);
        c.scale(size * wide, size * tall);
        c.drawBitmap(sheet, cell, unit, paint);
        c.restore();
    }
}
