package app.schweizerle.extension.beeper;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The small elements of a chat behind the same calls the patches add to Beeper. Everything is
 * recorded once. The typing bubble leaves the screen after a while and has to stop by itself.
 */
final class DetailsStage extends View {
    private static final long TYPING_MS = 5000L, SECOND_LOOK_MS = 1500L;

    private final BeeperFakes beeper;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final boolean dark;
    private final int fresh, old, typing, line, quote, link, veil;
    private long start;
    private int recorded;

    DetailsStage(Context context, boolean dark) {
        super(context);
        this.dark = dark;
        try {
            beeper = (BeeperFakes) Class.forName("Fakes").getConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
        SchemeColors.root("window");
        SchemeColors.provide("window", new MomentsStage.Scheme(dark ? 0xffffb1d5 : 0xff8c3a63, dark ? 0xff21131e : 0xfffff4f8));
        long surface = SchemeColors.fromArgb(dark ? 0xff3a2834 : 0xfff3dfe8), now = System.currentTimeMillis();
        check(ChatDetails.hasVeil() && ChatDetails.hasGlassLinks() && Reactions.isFlat(), "Defaults");

        Object heart = beeper.reaction("m1", "heart", now);
        Reactions.group(Arrays.asList(beeper.reaction("m1", "heart", now - 90_000), heart));
        fresh = color(Reactions.chip(surface, heart));
        // The server answers with its own time. That is still the same reaction.
        Reactions.group(Arrays.asList(beeper.reaction("m1", "heart", now + 900)));
        check(color(Reactions.chip(surface, heart)) == fresh, "Reaction sparks twice");
        Reactions.group(Arrays.asList(beeper.reaction("m1", "joy", now - 60_000)));
        old = color(Reactions.chip(surface, null));
        check(old != fresh && old == color(Reactions.plain(surface)), "Old reaction");
        Reactions.group("nothing useful");

        check(TypingDrops.surface(surface) == 0L && TypingDrops.dots(surface) == 0L, "Beeper's own bubble");
        String modifier = TypingDrops.bubble(beeper.modifier()).toString();
        check(modifier.contains("positioned drawBehind modifier background"), modifier);
        typing = beeper.lastColor();
        long marked = ReplyLine.line(surface);
        check(ReplyLine.line(marked) == marked, "A piece may be marked twice");
        line = color(marked);
        check(ReplyLine.edge(2f) == 1f, "Frame of the quote");
        ReplyLine.quote(beeper.modifier(), "shape");
        quote = beeper.lastColor();
        check(LinkCard.surface(surface) == 0L, "Beeper's own link");
        LinkCard.card(beeper.modifier(), "shape");
        link = beeper.lastColor();
        Object untouched = new Object();
        veil = color(beeper.brush(Veil.cover(untouched)));
    }

    private static void check(boolean condition, String what) {
        if (!condition) throw new AssertionError(what);
    }

    private static int color(long compose) {
        return (int) (compose >>> 32);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        start = SystemClock.uptimeMillis();
        beeper.place(beeper.coordinates(() -> SystemClock.uptimeMillis() - start < TYPING_MS));
        postDelayed(() -> Log.i("SchweizerlePatches", "Details recorded " + recorded + "x"), TYPING_MS + SECOND_LOOK_MS);
    }

    @Override protected void onDraw(Canvas c) {
        recorded++;
        float dp = getResources().getDisplayMetrics().density;
        c.drawColor(SchemeColors.baseColor());
        for (int i = 0; i < 9; i++) {
            fill(i % 2 == 0 ? 0x40e66824 : 0x403388d4);
            c.drawCircle((40 + i * 44) * dp, (130 + (i * 67) % 180) * dp, 60 * dp, paint);
        }
        round(c, fresh, 30, 70, 86, 100, 15, dp);
        round(c, old, 94, 70, 150, 100, 15, dp);
        round(c, old, 158, 70, 188, 100, 15, dp);
        round(c, typing, 30, 130, 88, 166, 18, dp);
        // Corners of a message in the middle of a group: Compose draws them as a path.
        path.rewind();
        float r = 16 * dp, small = 4 * dp;
        path.addRoundRect(60 * dp, 190 * dp, 250 * dp, 226 * dp, new float[]{small, small, r, r, r, r, small, small}, Path.Direction.CW);
        fill(quote);
        RowGlass.drawPath(c, path, paint);
        thread(c, dp);
        round(c, link, 30, 300, 300, 400, 16, dp);
        voice(c, dp);
        fill(veil);
        RowGlass.drawRect(c, 0, 520 * dp, getWidth(), 760 * dp, paint);
        fill(0xffffffff);
        paint.setTextSize(15 * dp);
        c.drawText("Gedrückt gehaltene Nachricht", 60 * dp, 640 * dp, paint);
    }

    /** Beeper draws a corner in one row and straight pieces in the rows below. */
    private void thread(Canvas c, float dp) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(4 * dp);
        paint.setColor(line);
        path.rewind();
        path.moveTo(58 * dp, 208 * dp);
        path.lineTo(43 * dp, 208 * dp);
        path.quadTo(33 * dp, 208 * dp, 33 * dp, 218 * dp);
        path.lineTo(33 * dp, 240 * dp);
        RowGlass.drawPath(c, path, paint);
        RowGlass.drawLine(c, 33 * dp, 240 * dp, 33 * dp, 285 * dp, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void voice(Canvas c, float dp) {
        List<Integer> bars = new ArrayList<>();
        for (int i = 0; i < 40; i++) bars.add((int) (4 + 12 * Math.abs(Math.sin(i * 1.7))));
        long ink = SchemeColors.fromArgb(dark ? 0xfff5f8ff : 0xff14212d);
        for (int pass = 0; pass < 2; pass++) {
            List<Integer> shown = pass == 0 ? bars : bars.subList(0, 26);
            if (pass == 1) VoiceWave.played(shown);
            c.save();
            c.translate(40 * dp, 460 * dp);
            for (int i = 0; i < shown.size(); i++) {
                fill(pass == 0 ? RowGlass.alpha(color(ink), .35f) : color(VoiceWave.bar(ink)));
                RowGlass.drawRoundRect(c, i * 4 * dp, -shown.get(i) * dp, (i * 4 + 2) * dp, shown.get(i) * dp, 2 * dp, 2 * dp, paint);
            }
            c.restore();
        }
    }

    private void fill(int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
    }

    private void round(Canvas c, int color, float l, float t, float r, float b, float radius, float dp) {
        fill(color);
        RowGlass.drawRoundRect(c, l * dp, t * dp, r * dp, b * dp, radius * dp, radius * dp, paint);
    }
}
