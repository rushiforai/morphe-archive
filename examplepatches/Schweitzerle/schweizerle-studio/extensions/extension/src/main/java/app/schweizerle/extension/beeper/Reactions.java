package app.schweizerle.extension.beeper;

import static app.schweizerle.extension.beeper.RowGlass.alpha;
import static app.schweizerle.extension.beeper.RowGlass.blend;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.Log;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The chips below a message. Each is a bead of glass, one's own is lit in the accent colour. A
 * reaction that has just arrived springs up with a ring and a few sparks, older ones stay still.
 */
@SuppressWarnings("unused")
public final class Reactions {
    public static final String GLASS = "glass", COLOR = "color";
    public static final float BURST_MS = 900f;

    private static final int OWN = 1, FRESH = 2, ID_SHIFT = 2, ID_MASK = 0x3FF;
    /** The server's clock and this one may differ a little. */
    private static final long FRESH_MS = 8000L;
    /** A reaction gets the server's time once it is sent. That is not a second reaction. */
    private static final long SAME_MS = 3000L;
    private static final int BURSTS = 8, SPARKS = 7;
    private static final float BLEED_DP = 24f;

    private static final Paint BRUSH = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private static final RectF BOX = new RectF();
    private static final Path OUTLINE = new Path();
    private static final Map<String, Burst> RECENT = new LinkedHashMap<>();

    private static Field timestamp, message, emoji;
    private static boolean unsupported;
    private static Burst pending;
    private static int fill, lastId;

    private Reactions() {
    }

    private static final class Burst implements LiveNode.Art {
        final int id;
        final long sent, born = android.os.SystemClock.uptimeMillis();
        final LiveNode node = new LiveNode(this, BLEED_DP * density());
        boolean own;

        Burst(int id, long sent) {
            this.id = id;
            this.sent = sent;
        }

        @Override
        public boolean draw(Canvas canvas, float width, float height, long now) {
            float t = Landscape.motion(true) ? Math.min(1f, (now - born) / BURST_MS) : 1f;
            chip(canvas, width, height, own, t);
            return t < 1f;
        }
    }

    private static float density() {
        return Resources.getSystem().getDisplayMetrics().density;
    }

    static void reset() {
        RECENT.clear();
        pending = null;
    }

    private static boolean styled() {
        return !ChatDetails.ORIGINAL.equals(ChatDetails.reactions());
    }

    // region Hooks

    /** Everyone's reactions with one emoji, right before their chip is composed. */
    public static void group(Object reactions) {
        pending = null;
        if (unsupported || !styled() || !(reactions instanceof List) || ((List<?>) reactions).isEmpty()) return;
        try {
            Object newest = null;
            long sent = 0;
            for (Object reaction : (List<?>) reactions) {
                find(reaction.getClass());
                if (timestamp.getLong(reaction) > sent) sent = timestamp.getLong(newest = reaction);
            }
            if (newest == null || Math.abs(System.currentTimeMillis() - sent) > FRESH_MS) return;
            pending = burst(message.get(newest) + " " + emoji.get(newest), sent);
        } catch (ReflectiveOperationException | RuntimeException e) {
            unsupported = true;
            Log.w("SchweizerlePatches", "Time of reactions unavailable");
        }
    }

    /** 4.64.0: eza with originalId, description and timestamp. */
    private static void find(Class<?> type) throws ReflectiveOperationException {
        if (timestamp != null) return;
        message = type.getDeclaredField("c");
        emoji = type.getDeclaredField("e");
        Field time = type.getDeclaredField("h");
        message.setAccessible(true);
        emoji.setAccessible(true);
        time.setAccessible(true);
        timestamp = time;
    }

    private static Burst burst(String key, long sent) {
        Burst known = RECENT.get(key);
        if (known != null && Math.abs(known.sent - sent) < SAME_MS) return known;
        Burst burst = new Burst(lastId = (lastId + 1) & ID_MASK, sent);
        RECENT.remove(key);
        RECENT.put(key, burst);
        if (RECENT.size() > BURSTS) RECENT.remove(RECENT.keySet().iterator().next());
        return burst;
    }

    /** Called with a chip's background and one's own reaction in it, or null. */
    public static long chip(long color, Object own) {
        if (!styled()) return color;
        Burst burst = pending;
        pending = null;
        int value = own == null ? 0 : OWN;
        if (burst != null) {
            burst.own = own != null;
            value |= FRESH | burst.id << ID_SHIFT;
        }
        return mark(color, value);
    }

    /** The other chips in that row: more reactions and the thread. */
    public static long plain(long color) {
        return styled() ? mark(color, 0) : color;
    }

    /** Beeper's two shadows would shine through glass. The chips bring their own. */
    public static boolean isFlat() {
        return styled();
    }

    private static long mark(long color, int value) {
        fill = (int) (color >>> 32);
        return SchemeColors.fromArgb(ChatMoments.marker(ChatMoments.CHIP, value));
    }

    // endregion

    static void draw(Canvas canvas, float left, float top, float right, float bottom, int value) {
        if ((value & FRESH) != 0) {
            for (Burst burst : RECENT.values()) {
                if (burst.id != value >> ID_SHIFT) continue;
                burst.node.draw(canvas, left, top, right, bottom);
                return;
            }
        }
        canvas.save();
        canvas.translate(left, top);
        chip(canvas, right - left, bottom - top, (value & OWN) != 0, 1f);
        canvas.restore();
    }

    private static void chip(Canvas canvas, float width, float height, boolean own, float t) {
        float dp = density();
        canvas.save();
        canvas.scale(dp, dp);
        paint(canvas, width / dp, height / dp, SchemeColors.baseColor(), fill | 0xFF000000,
                SchemeColors.primaryColor() | 0xFF000000, ChatDetails.reactions(), own, t);
        canvas.restore();
    }

    /** A chip in logical dp, t from 0 when it arrives to 1. Also used by the studio preview. */
    public static void paint(Canvas c, float w, float h, int base, int fill, int accent, String style, boolean own, float t) {
        boolean dark = SchemeColors.isDark(base), glass = GLASS.equals(style);
        float spring = t < 1f ? .30f * (float) (Math.exp(-5.5 * t) * Math.sin(13 * t)) : 0f;
        if (t < 1f) burst(c, w, h, accent, t);
        c.save();
        c.scale(1 + spring, 1 + spring, w / 2, h / 2);
        float r = h / 2;
        BOX.set(0, 0, w, h);
        OUTLINE.rewind();
        OUTLINE.addRoundRect(BOX, r, r, Path.Direction.CW);
        Paint p = BRUSH;
        plain(p);
        float lit = own ? glass ? dark ? .40f : .30f : dark ? .52f : .42f : glass ? 0f : .16f;
        int body = blend(glass ? blend(fill, Color.WHITE, dark ? .06f : .5f) : fill, accent, lit);
        p.setColor(alpha(body, glass ? .92f : 1f));
        if (glass) p.setShadowLayer(5f, 0, 1.8f, alpha(dark ? Color.BLACK : 0xFF1E2B45, dark ? .42f : .18f));
        c.drawPath(OUTLINE, p);
        p.clearShadowLayer();
        if (glass) Optics.illuminate(c, OUTLINE, BOX, r, 1f, accent, false);
        if (own || !glass) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(own ? 1.3f : .8f);
            p.setColor(alpha(accent, own ? .9f : .32f));
            BOX.inset(.65f, .65f);
            c.drawRoundRect(BOX, r, r, p);
            plain(p);
        }
        c.restore();
    }

    /** A ring runs outwards, sparks fly on and burn out. */
    private static void burst(Canvas c, float w, float h, int accent, float t) {
        float out = 1 - (1 - t) * (1 - t) * (1 - t), left = 1 - t;
        Paint p = BRUSH;
        plain(p);
        float grow = 13f * out;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.4f * left + .2f);
        p.setColor(alpha(accent, .65f * left));
        c.drawRoundRect(-grow, -grow, w + grow, h + grow, h / 2 + grow, h / 2 + grow, p);
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < SPARKS; i++) {
            double angle = Math.PI * 2 * (i + .25) / SPARKS;
            float reach = .5f + out * (.42f + .16f * (i % 3));
            float x = w / 2 + (float) Math.cos(angle) * (w * reach * .82f + 5 * out);
            float y = h / 2 + (float) Math.sin(angle) * (h * reach * 1.12f + 5 * out);
            p.setColor(alpha(i % 2 == 0 ? accent : blend(accent, Color.WHITE, .55f), left));
            c.drawCircle(x, y, (1.1f + .5f * (i % 3)) * (.4f + left), p);
        }
        plain(p);
    }

    private static void plain(Paint p) {
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.BLACK);
    }
}
