package app.southstar21.extension.instagram.consciousgate;

import android.app.Activity;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.View;

import app.southstar21.extension.instagram.preview.Hero;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.settings.TimeSetting;
import app.southstar21.extension.shared.settings.Tr;

/**
 * Conscious gate's header: a ring of today's time, the minutes left counting in its middle, and
 * the five screens it can close under it, each locking with a spring when it's gated. With quiet
 * hours on, the ring turns into a night dial.
 */
final class GateHero extends Hero {
    private static final int TEAL = 0xFF30D1C4, NIGHT = 0xFF5E5CE6;
    private static final BooleanSetting[] SCREENS = {ConsciousGatePatch.GATE_HOME, ConsciousGatePatch.GATE_REELS,
            ConsciousGatePatch.GATE_EXPLORE, ConsciousGatePatch.GATE_STORIES, ConsciousGatePatch.GATE_FEEDS};
    private static final String[] ICONS = {"home", "reels", "compass", "stories", "news"};

    private final Spring frac = smooth(0f), minutes = spring(0f, 120f, 0.9f), night = spring(0f, 110f, 0.9f),
            nightArc = smooth(0f), active = smooth(0f);
    private final Spring[] locks = new Spring[SCREENS.length];
    private final Paint blur = new Paint(Paint.ANTI_ALIAS_FLAG);

    private GateHero(Activity activity) {
        super(activity, ConsciousGatePatch.SETTINGS);
        for (int i = 0; i < locks.length; i++) locks[i] = bouncy(SCREENS[i].get() ? 1f : 0f);
        blur.setStyle(Paint.Style.STROKE);
        blur.setStrokeCap(Paint.Cap.ROUND);
        blur.setMaskFilter(new BlurMaskFilter(9f, BlurMaskFilter.Blur.NORMAL));
        // It opens with the ring sweeping in and the minutes counting up to today's.
        // Everything else opens as it stands, so nothing changes under the eye as the page opens.
        update(null);
        night.snap(night.target);
        active.snap(active.target);
        nightArc.snap(nightArc.target);
        for (Spring l : locks) l.snap(l.target);
        frac.snap(0f);
        minutes.snap(0f);
        frac.to(target[0]);
        minutes.to(target[1]);
    }

    static View create(Activity activity) {
        return new GateHero(activity);
    }

    /** Today's share left and minutes left, as last worked out. */
    private final float[] target = new float[2];

    @Override
    protected String word(BooleanSetting s, boolean on) {
        for (BooleanSetting g : SCREENS) if (g == s) return on ? "Gated" : "Open";
        return super.word(s, on);
    }

    @Override
    protected void update(Setting setting) {
        long[] t = ConsciousGatePatch.timeToday();
        target[0] = Math.min(1f, t[0] / (float) t[1]);
        target[1] = (float) Math.ceil(t[0] / 60000.0);
        frac.to(target[0]);
        minutes.to(target[1]);
        active.to(ConsciousGatePatch.SETTINGS.enabled.get() ? 1f : 0f);
        boolean quiet = ConsciousGatePatch.QUIET_HOURS.get();
        night.to(quiet ? 1f : 0f);
        int from = ConsciousGatePatch.QUIET_FROM.get(), until = ConsciousGatePatch.QUIET_UNTIL.get();
        int span = Math.floorMod(until - from, 24 * 60);
        nightArc.to(quiet ? span / (24f * 60f) : 0f);
        for (int i = 0; i < SCREENS.length; i++) locks[i].to(SCREENS[i].get() ? 1f : 0f);
    }

    @Override
    protected void paintHero(Canvas c) {
        float cx = w / 2f, cy = 152f, r = 84f;
        // While the patch is off: a quiet grey ring with "Off" in it, no locks.
        float on = active.clamped();
        float n = night.clamped();
        glow(c, cx, cy, 152f, TEAL, (1f - n) * on);
        glow(c, cx, cy, 152f, NIGHT, n * on);
        glow(c, cx, cy, 152f, 0xFF8E8E93, 0.6f * (1f - on));

        // The track, then the day's arc with its soft glow, then the night's.
        rect.set(cx - r, cy - r, cx + r, cy + r);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(24f);
        paint.setColor(dark ? 0x12FFFFFF : 0x0F000000);
        c.drawCircle(cx, cy, r, paint);
        float sweep = 360f * Math.max(0f, frac.x);
        if (sweep > 0.5f && n < 1f) {
            Shader day = new LinearGradient(cx - r, cy - r, cx + r, cy + r, new int[]{0xFF64E8B0, TEAL, 0xFF3AA8FF},
                    null, Shader.TileMode.CLAMP);
            blur.setShader(day);
            blur.setStrokeWidth(24f);
            blur.setColor(0xFF000000);
            blur.setAlpha(Math.round(140 * (1f - n) * on));
            c.drawArc(rect, -90f, sweep, false, blur);
            paint.setShader(day);
            paint.setColor(0xFF000000);
            paint.setAlpha(Math.round(255 * (1f - n) * (0.18f + 0.82f * on)));
            c.drawArc(rect, -90f, sweep, false, paint);
        }
        float nightSweep = 360f * Math.max(0f, nightArc.x);
        if (nightSweep > 0.5f && n > 0f) {
            paint.setShader(new LinearGradient(cx - r, cy - r, cx + r, cy + r, 0xFFC7B5FF, NIGHT, Shader.TileMode.CLAMP));
            paint.setColor(0xFF000000);
            paint.setAlpha(Math.round(255 * n * (0.18f + 0.82f * on)));
            c.drawArc(rect, -90f, nightSweep, false, paint);
        }
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);

        // The middle: the minutes left, or the night's closing time.
        if (on < 1f) {
            c.save();
            float s = 1.12f - 0.12f * (1f - on);
            c.scale(s, s, cx, cy);
            say(c, "Off", cx, cy + 12f, 40f, withAlpha(ink, 1f - on), true);
            say(c, "Turn it on below", cx, cy + 36f, 13f, withAlpha(sub, 1f - on), false);
            c.restore();
        }
        n *= on;
        if (n < 1f && on > 0f) {
            c.save();
            float s = 1f - 0.18f * n;
            c.scale(s, s, cx, cy);
            say(c, String.valueOf(Math.max(0, Math.round(minutes.x))), cx, cy + 14f, 56f, withAlpha(ink, (1f - n) * on), true);
            say(c, "min left today", cx, cy + 36f, 13f, withAlpha(sub, (1f - n) * on), false);
            c.restore();
        }
        if (n > 0f) {
            c.save();
            float s = 1.18f - 0.18f * n;
            c.scale(s, s, cx, cy);
            // Inside the ring's hole: the moon, "Closed until", and the time, sized to fit.
            float room = 2f * (r - 12f) - 24f;
            icon(c, "moon", cx, cy - 26f, 34f, dark ? 0xFFC9B8FF : NIGHT, 1.8f, n * on);
            say(c, "Closed until", cx, cy + 8f, 13f, withAlpha(sub, n * on), false);
            String until = TimeSetting.format(ConsciousGatePatch.QUIET_UNTIL.get());
            text.setTypeface(MEDIUM);
            text.setTextSize(24f);
            float sp = Math.min(24f, 24f * room / Math.max(1f, text.measureText(until)));
            say(c, until, cx, cy + 34f, sp, withAlpha(ink, n * on), true);
            c.restore();
        }

        // The screens it closes: glass discs, a teal lock springing onto each one that's gated.
        float dy = 288f;
        for (int i = 0; i < SCREENS.length; i++) {
            float dx = cx + (i - 2) * 58f;
            float l = locks[i].x * on;
            paint.setColor(dark ? 0x14FFFFFF : 0x0D000000);
            c.drawCircle(dx, dy, 22f, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(0.8f);
            paint.setColor(dark ? 0x2EFFFFFF : 0x14000000);
            c.drawCircle(dx, dy, 22f, paint);
            paint.setStyle(Paint.Style.FILL);
            icon(c, ICONS[i], dx, dy, 21f, ink, 1.9f, 0.35f + 0.65f * Math.max(0f, Math.min(1f, l)));
            if (l > 0.01f) {
                c.save();
                c.scale(Math.max(0f, l), Math.max(0f, l), dx + 16f, dy + 16f);
                paint.setColor(page);
                c.drawCircle(dx + 16f, dy + 16f, 12.5f, paint);
                paint.setColor(TEAL);
                c.drawCircle(dx + 16f, dy + 16f, 10f, paint);
                icon(c, "lock", dx + 16f, dy + 16f, 11f, 0xFF00201C, 2.6f, 1f);
                c.restore();
            }
        }
    }
}
