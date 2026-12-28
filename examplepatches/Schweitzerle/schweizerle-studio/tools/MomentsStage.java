package app.schweizerle.extension.beeper;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;

/**
 * A chat without Beeper: the markers are recorded once, like a cached Compose display list. From
 * then on the date capsule and the reply sign have to move by themselves.
 */
final class MomentsStage extends View implements Runnable {
    private static final long NOON = 1_766_750_400_000L;

    /** The fields of Material's ColorScheme the patch reads. */
    static final class Scheme {
        final long a, n;
        Scheme(int primary, int background) {
            a = SchemeColors.fromArgb(primary);
            n = SchemeColors.fromArgb(background);
        }
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final BeeperFakes beeper;
    private final boolean dark;
    private final int inlineColor, unreadColor;
    private int recorded;
    private long start;

    MomentsStage(Context context, boolean dark) {
        super(context);
        this.dark = dark;
        try {
            beeper = (BeeperFakes) Class.forName("Fakes").getConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
        // A nested theme, such as the photo viewer, must not count.
        SchemeColors.root("window");
        SchemeColors.provide("window", new Scheme(dark ? 0xffffb1d5 : 0xff8c3a63, dark ? 0xff21131e : 0xfffff4f8));
        SchemeColors.provide("photo viewer", new Scheme(0xff00ff00, dark ? 0xffffffff : 0xff000000));
        if (SchemeColors.isDark() != dark) throw new AssertionError("Nested theme taken for the window");
        DayPill.time("7:15 PM");
        String modifier = DayPill.inline(beeper.modifier()).toString();
        if (!modifier.contains("background 12.0 padding")) throw new AssertionError(modifier);
        inlineColor = beeper.lastColor();
        if (!ReplyPuck.glass(beeper.modifier()).toString().contains("background")) throw new AssertionError();
        Horizon.light(beeper.modifier());
        unreadColor = beeper.lastColor();
        DayPill.top(new Object());
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        start = SystemClock.uptimeMillis();
        postDelayed(this, 700);
    }

    /** Two days of scrolling and a pull, then everything rests at half past nine in the morning. */
    @Override public void run() {
        float t = Math.min(1f, (SystemClock.uptimeMillis() - start - 700) / 2600f);
        long time = NOON - (long) (t * 2 * 86_400_000L) - 2L * 3_600_000L;
        DayPill.top(t < .5f ? beeper.date(time) : beeper.message(time));
        ReplyPuck.progress(t);
        if (t < 1f) postDelayed(this, 16);
        else Log.i("SchweizerlePatches", "Moments done, stage recorded " + recorded + "x");
    }

    @Override protected void onDraw(Canvas c) {
        recorded++;
        float dp = getResources().getDisplayMetrics().density;
        c.drawColor(SchemeColors.baseColor());
        // Something behind the glass.
        for (int i = 0; i < 9; i++) {
            paint.setColor(RowGlass.alpha(i % 2 == 0 ? 0xffe66824 : 0xff3388d4, .25f));
            c.drawCircle((40 + i * 44) * dp, (130 + (i * 67) % 180) * dp, 60 * dp, paint);
        }
        marker(c, (int) (DayPill.surface(0L) >>> 32), 150, 90, 262, 118, "Mittwoch", dp);
        marker(c, inlineColor, 128, 210, 284, 236, "Mittwoch, 19:15", dp);
        marker(c, ChatMoments.marker(ChatMoments.REPLY, 0), 40, 290, 76, 326, "", dp);
        // Beeper's plain surface colour: a sheet, a chip, and a full-width bar that stays open.
        int surface = Surfaces.BAR_ALPHA | (SchemeColors.baseColor() & 0xffffff);
        marker(c, surface, 110, 290, 372, 330, "Kleines Panel", dp);
        marker(c, surface, 24, 360, 388, 520, "Bottom Sheet oder Dialog", dp);
        marker(c, unreadColor, 0, 560, getWidth() / dp, 584, "Neue Nachrichten", dp);
        paint.setColor(surface);
        RowGlass.drawRect(c, 0, 640 * dp, getWidth(), 700 * dp, paint);
    }

    private void marker(Canvas c, int color, float l, float t, float r, float b, String label, float dp) {
        paint.setColor(color);
        float radius = Math.min(28, (b - t) / 2) * dp;
        RowGlass.drawRoundRect(c, l * dp, t * dp, r * dp, b * dp, radius, radius, paint);
        paint.setColor(dark ? 0xfff4eef2 : 0xff14212d);
        paint.setTextSize(13 * dp);
        paint.setTextAlign(Paint.Align.CENTER);
        c.drawText(label, (l + r) / 2 * dp, (t + b) / 2 * dp + 4.6f * dp, paint);
    }
}
