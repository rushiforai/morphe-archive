package app.schweizerle.extension.beeper.settings;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;

import app.schweizerle.extension.beeper.ChatDetails;
import app.schweizerle.extension.beeper.Landscape;
import app.schweizerle.extension.beeper.LinkCard;
import app.schweizerle.extension.beeper.Reactions;
import app.schweizerle.extension.beeper.ReplyLine;
import app.schweizerle.extension.beeper.RowGlass;
import app.schweizerle.extension.beeper.TypingDrops;
import app.schweizerle.extension.beeper.Veil;
import app.schweizerle.extension.beeper.VoiceWave;

import static app.schweizerle.extension.beeper.RowGlass.alpha;
import static app.schweizerle.extension.beeper.settings.Options.*;

/**
 * The part of the chat that shows the small elements: a link, a voice message, a reply with
 * reactions and somebody typing. A tap plays with the reactions and the voice message.
 */
final class DetailArt {
    private static final float TYPING_W = 58f, TYPING_H = 36f, CHIP_H = 26f, CHIP_OVERLAP = 7f, GAP = 10f;
    private static final float QUOTE_H = 34f, QUOTE_X = 52f, THREAD_X = 33f, REPLY_H = 40f, VOICE_W = 226f, VOICE_H = 50f;
    private static final float LINK_W = 286f, LINK_H = 58f, LINK_PICTURE = 64f, MARGIN = 14f;
    private static final float HOLD_MS = 2300f, HOLD_IN_MS = 220f, HOLD_OUT_MS = 380f, LIFT = .035f;
    private static final int BARS = 34, SECONDS = 9;
    private static final String QUOTE = "Kaffee am Hafen?", REPLY = "Zimtschnecken sind auch da";
    private static final String[] EMOJI = {"\u2764\uFE0F", "\uD83D\uDE02"};

    private final StageArt a;
    private final ChatArt chat;
    private final Path shape = new Path();
    private final RectF box = new RectF();
    private final RectF[] chips = {new RectF(), new RectF()};
    private final RectF voice = new RectF();
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final boolean[] own = {true, false};
    private final long[] reactedAt = new long[2];
    private boolean playing = true;
    private float position = .38f;
    private long lastFrame, heldAt;
    private float replyTop;

    DetailArt(StageArt art, ChatArt chat) {
        a = art;
        this.chat = chat;
    }

    /** The page was opened: a reaction arrives, so its spark is seen without a tap. */
    void open() {
        reactedAt[0] = SystemClock.uptimeMillis();
    }

    /** Holds the reply for a moment, to show what appears behind it. */
    void hold() {
        heldAt = SystemClock.uptimeMillis();
    }

    /** True if the tap hit something that answers. */
    boolean tap(float x, float y) {
        for (int i = 0; i < chips.length; i++) {
            if (x < chips[i].left - 6 || x > chips[i].right + 6 || y < chips[i].top - 6 || y > chips[i].bottom + 8) continue;
            own[i] = !own[i];
            if (own[i]) reactedAt[i] = SystemClock.uptimeMillis();
            return true;
        }
        if (!voice.contains(x, y)) return false;
        playing = !playing;
        return true;
    }

    void draw(Canvas c, Draft d, float w, float h, float bottom, float top, boolean bends) {
        float y = bottom - TYPING_H;
        typing(c, d, y);
        y -= GAP + VOICE_H;
        voice(c, d, y, w, h, bends);
        y -= GAP + CHIP_H - CHIP_OVERLAP + REPLY_H;
        reply(c, d, y, w, h, bends);
        y -= GAP + QUOTE_H + LINK_H + 4;
        // On a small screen the oldest message is half way out, as in any chat.
        c.save();
        c.clipRect(0, top, w, h);
        link(c, d, y);
        c.restore();
    }

    /** The held message above everything else, or nothing. */
    void held(Canvas c, Draft d, float w, float h) {
        float t = SystemClock.uptimeMillis() - heldAt;
        if (heldAt == 0 || t >= HOLD_MS) return;
        float level = Math.min(1f, Math.min(t / HOLD_IN_MS, (HOLD_MS - t) / HOLD_OUT_MS));
        if (VEIL.get(d)) Veil.paint(c, w, h, a.look.warm, a.look.cool, level);
        else {
            // Beeper fills the screen with the accent colour.
            a.fill.setColor(alpha(Color.BLACK, level));
            a.fill.setShader(new LinearGradient(0, 0, 0, h, a.primary, RowGlass.blend(a.primary, Color.BLACK, .4f), Shader.TileMode.CLAMP));
            c.drawRect(0, 0, w, h, a.fill);
            a.fill.setShader(null);
        }
        c.save();
        c.scale(1 + LIFT * level, 1 + LIFT * level, MARGIN, replyTop);
        answer(c, d, replyTop, w, h, false);
        c.restore();
    }

    private int tone() {
        return RowGlass.onPaper(Contacts.tone(0), a.base);
    }

    private void typing(Canvas c, Draft d, float top) {
        String style = TYPING.get(d);
        c.save();
        c.translate(MARGIN, top);
        if (ChatDetails.ORIGINAL.equals(style)) {
            a.fill.setColor(a.surface);
            c.drawRoundRect(0, 0, TYPING_W, TYPING_H, TYPING_H / 2, TYPING_H / 2, a.fill);
            for (int i = 0; i < 3; i++) {
                double beat = SystemClock.uptimeMillis() / 160.0 - i;
                a.fill.setColor(alpha(a.ink, .22f + .2f * (float) Math.sin(beat)));
                c.drawCircle(TYPING_W / 2 + 9 * (i - 1), TYPING_H / 2, 3, a.fill);
            }
        } else {
            boolean motion = Landscape.motion(true) && c.isHardwareAccelerated();
            TypingDrops.paint(c, TYPING_W, TYPING_H, a.base, a.surface, a.look.warm, a.look.cool, style,
                    motion ? SystemClock.uptimeMillis() / 1000f : .3f, 1f, 3f);
        }
        c.restore();
    }

    private void voice(Canvas c, Draft d, float top, float w, float h, boolean bends) {
        float left = w - MARGIN - VOICE_W;
        voice.set(left, top, left + VOICE_W, top + VOICE_H);
        int ink = chat.body(c, d, true, voice, w, h, bends);
        advance();
        float middle = top + VOICE_H / 2;
        a.fill.setColor(ink);
        shape.rewind();
        if (playing) {
            c.drawRoundRect(left + 17, middle - 8, left + 21.5f, middle + 8, 1.5f, 1.5f, a.fill);
            c.drawRoundRect(left + 25.5f, middle - 8, left + 30, middle + 8, 1.5f, 1.5f, a.fill);
        } else {
            shape.moveTo(left + 18, middle - 9);
            shape.lineTo(left + 32, middle);
            shape.lineTo(left + 18, middle + 9);
            shape.close();
            c.drawPath(shape, a.fill);
        }
        String style = VOICE.get(d);
        int head = Math.round(position * BARS) - 1;
        for (int i = 0; i < BARS; i++) {
            float x = left + 44 + i * VoiceWave.STEP_DP, half = 3 + 10 * loudness(i);
            a.fill.setColor(alpha(ink, .38f));
            c.drawRoundRect(x, middle - half, x + 2, middle + half, 1, 1, a.fill);
            if (i > head) continue;
            a.fill.setColor(ink);
            if (ChatDetails.ORIGINAL.equals(style)) c.drawRoundRect(x, middle - half, x + 2, middle + half, 1, 1, a.fill);
            else VoiceWave.paint(c, x, middle - half, x + 2, middle + half, i, head, ink, a.primary, a.look.warm, style);
        }
        a.label(c, "0:0" + (int) (position * SECONDS), left + VOICE_W - 34, middle + 4.5f, 12, ink, false);
    }

    private void advance() {
        long now = SystemClock.uptimeMillis(), passed = Math.min(64, now - lastFrame);
        lastFrame = now;
        if (playing && Landscape.motion(true)) position = (position + passed / (1000f * SECONDS)) % 1f;
    }

    private static float loudness(int bar) {
        return (float) Math.abs(Math.sin(bar * 1.7) * Math.cos(bar * .53 + .4));
    }

    private void reply(Canvas c, Draft d, float top, float w, float h, boolean bends) {
        String style = REPLY_LINE.get(d);
        boolean original = ChatDetails.ORIGINAL.equals(style);
        float quoteTop = top - 4 - QUOTE_H, corner = Math.min(QUOTE_H / 2, 16 * CORNER_SCALE.get(d));
        a.text.setTextSize(13.5f);
        box.set(QUOTE_X, quoteTop, QUOTE_X + a.text.measureText(QUOTE) + 26, quoteTop + QUOTE_H);
        shape.rewind();
        shape.addRoundRect(box, corner, corner, Path.Direction.CW);
        if (!original) ReplyLine.quote(c, shape, box, corner, a.base, tone(), 1f);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(original ? 2f : 1f);
        line.setColor(alpha(RowGlass.blend(a.ink, a.base, .7f), 1f));
        c.drawRoundRect(box, corner, corner, line);
        a.label(c, QUOTE, QUOTE_X + 13, quoteTop + 22, 13.5f, a.secondary, false);
        thread(c, style, quoteTop + QUOTE_H / 2, top - 3);
        replyTop = top;
        if (chat.pull <= 0) {
            answer(c, d, top, w, h, bends);
            return;
        }
        chat.puck(c, d, MARGIN + 18, top + REPLY_H / 2);
        c.save();
        c.translate(chat.pull * ChatArt.PULL_DP, 0);
        answer(c, d, top, w, h, false);
        c.restore();
    }

    private void answer(Canvas c, Draft d, float top, float w, float h, boolean bends) {
        a.text.setTextSize(15);
        box.set(MARGIN, top, MARGIN + a.text.measureText(REPLY) + 28, top + REPLY_H);
        int ink = chat.body(c, d, false, box, w, h, bends);
        a.label(c, REPLY, MARGIN + 14, top + 25, 15, ink, false);
        reactions(c, d, top + REPLY_H - CHIP_OVERLAP);
    }

    /** From the quoted message around the corner down to the answer. */
    private void thread(Canvas c, String style, float from, float to) {
        shape.rewind();
        shape.moveTo(QUOTE_X - 3, from);
        shape.lineTo(THREAD_X + 9, from);
        shape.quadTo(THREAD_X, from, THREAD_X, from + 9);
        shape.lineTo(THREAD_X, to);
        if (!ChatDetails.ORIGINAL.equals(style)) {
            ReplyLine.paint(c, shape, a.base, tone(), style, 1f);
            return;
        }
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(4);
        line.setColor(RowGlass.blend(a.ink, a.base, .78f) | 0xFF000000);
        c.drawPath(shape, line);
    }

    private void reactions(Canvas c, Draft d, float top) {
        String style = REACTIONS.get(d);
        float x = MARGIN + 12;
        for (int i = 0; i < EMOJI.length; i++) {
            String count = String.valueOf((i == 0 ? 2 : 1) + (own[i] ? 1 : 0));
            float width = 48;
            chips[i].set(x, top, x + width, top + CHIP_H);
            c.save();
            c.translate(x, top);
            if (ChatDetails.ORIGINAL.equals(style)) {
                a.fill.setColor(a.surface);
                a.fill.setShadowLayer(3, 0, 1, 0x50000000);
                c.drawRoundRect(0, 0, width, CHIP_H, CHIP_H / 2, CHIP_H / 2, a.fill);
                a.fill.clearShadowLayer();
            } else {
                float t = reactedAt[i] == 0 || !Landscape.motion(true) ? 1f
                        : Math.min(1f, (SystemClock.uptimeMillis() - reactedAt[i]) / Reactions.BURST_MS);
                Reactions.paint(c, width, CHIP_H, a.base, a.surface, a.primary, style, own[i], t);
            }
            a.label(c, EMOJI[i], 8, 18, 13, Color.WHITE, false);
            a.label(c, count, 32, 17.6f, 12.5f, a.ink, own[i]);
            c.restore();
            x += width + 6;
        }
    }

    private void link(Canvas c, Draft d, float top) {
        float corner = Math.min(18, 18 * CORNER_SCALE.get(d));
        box.set(MARGIN, top, MARGIN + LINK_W, top + LINK_H);
        shape.rewind();
        shape.addRoundRect(box, corner, corner, Path.Direction.CW);
        c.save();
        c.clipPath(shape);
        if (LINKS.get(d)) LinkCard.paint(c, shape, box, corner, a.base, a.surface, tone(), 1f);
        else {
            a.fill.setColor(a.surface);
            c.drawPath(shape, a.fill);
        }
        picture(c, top);
        a.label(c, "Café am alten Hafen", MARGIN + LINK_PICTURE + 12, top + 25, 14, a.primary, true);
        a.label(c, "Täglich ab acht, sonntags Frühstück", MARGIN + LINK_PICTURE + 12, top + 43, 12, a.secondary, false);
        c.restore();
    }

    /** A harbour at dusk. */
    private void picture(Canvas c, float top) {
        float bottom = top + LINK_H, right = MARGIN + LINK_PICTURE;
        a.fill.setColor(0xFFE9A06F);
        c.drawRect(MARGIN, top, right, bottom, a.fill);
        a.fill.setColor(0xFFF8D9A6);
        c.drawCircle(right - 19, top + 32, 10, a.fill);
        a.fill.setColor(0xFF356B86);
        c.drawRect(MARGIN, top + 39, right, bottom, a.fill);
        a.fill.setColor(0xFF1F3F57);
        for (int i = 0; i < 3; i++) c.drawRect(MARGIN + 6 + 11 * i, top + 26 - 6 * (i % 2), MARGIN + 15 + 11 * i, top + 39, a.fill);
    }
}
