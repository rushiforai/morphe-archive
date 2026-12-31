package io.github.sabopura.violatv.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import io.github.sabopura.violatv.appearance.CustomFonts;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.danmaku.CommentFilter;
import io.github.sabopura.violatv.danmaku.DanmakuTranslate;
import io.github.sabopura.violatv.danmaku.Layer;

/**
 * The danmaku's preview: sample messages fly across a video-sized box with the danmaku's own speed, size,
 * opacity, area, strips kept clear and lanes (Layer's), white with a black outline, a highlighted one in purple while
 * the chat filters are on. It moves only while the switch is on. The video outside the lanes is dimmed, and the samples
 * take the lanes in turn, so the whole area shows (a busy chat fills it too, but a sample's few would stay on top).
 */
final class DanmakuPreview extends PreviewFrame {
    private static final long EVERY_MILLIS = 450;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint outline = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint video = new Paint();
    private final Paint outside = new Paint();
    private final List<Flight> flights = new ArrayList<>();
    private final String[] samples;
    private long[] lanes = new long[0];
    /** Where the lanes go in the box, {top, bottom} (Layer's band). */
    private final float[] band = new float[2];
    private long next;
    private int sent;
    private int lastLane = -1;

    /** One message on its way across. */
    private static final class Flight {
        final String text;
        final CustomFonts.EmojiLine styled;
        final int color;
        final int lane;
        final long start;
        final float width;

        Flight(String text, CustomFonts.EmojiLine styled, int color, int lane, long start, float width) {
            this.styled = styled;
            this.text = text;
            this.color = color;
            this.lane = lane;
            this.start = start;
            this.width = width;
        }
    }

    DanmakuPreview(Context context, Palette palette, TwitchStyle style, boolean japanese) {
        super(context, palette, style, japanese);
        samples = japanese ? new String[] {"こんばんは", "88888", "🔥🎉", "初見です", "ナイス！👏", "神回", "GG", "今の見た？"}
                : new String[] {"hello", "GG", "🔥🎉", "nice play 🔥", "first time here", "Pog", "lol", "did you see that?"};
        outline.setStyle(Paint.Style.STROKE);
        outline.setColor(Layer.BLACK);
        outside.setColor(0x8C000000);
    }

    @Override
    int heightDp() {
        return 168;
    }

    @Override
    void draw(Canvas canvas, RectF box) {
        // The box keeps its size once laid out, so its gradient is made once rather than each frame.
        if (video.getShader() == null) video.setShader(new LinearGradient(box.left, box.top, box.right, box.bottom, 0xFF2B1650, 0xFF0E3A4A, Shader.TileMode.CLAMP));
        canvas.drawRect(box, video);
        boolean on = Settings.working(Features.DANMAKU_CHAT);
        float size = Layer.size(Settings.choice(Features.CHOICE_DANMAKU_CHAT_SIZE)) * getResources().getDisplayMetrics().scaledDensity;
        android.graphics.Typeface face = CustomFonts.displayFace(null);
        if (fill.getTypeface() != face) {
            flights.clear();
            fill.setTypeface(face);
            outline.setTypeface(face);
        }
        fill.setTextSize(size);
        outline.setTextSize(size);
        outline.setStrokeWidth(Math.max(1f, size / 8f));
        if (!on) flights.clear();
        if (!on) fill.setColor(0xB3FFFFFF);
        if (!on) canvas.drawText(japanese ? "弾幕はオフです" : "Danmaku is off", box.left + dp(16), box.centerY(), fill);
        if (on) fly(canvas, box, size);
    }

    /** Sends the next sample when its lane is free, moves every message on, and asks for the next frame. */
    private void fly(Canvas canvas, RectF box, float size) {
        long now = SystemClock.uptimeMillis();
        long duration = Layer.duration(Settings.choice(Features.CHOICE_DANMAKU_CHAT_SPEED));
        int width = Math.round(box.width());
        String clear = Settings.choice(Features.CHOICE_DANMAKU_CHAT_KEEP_CLEAR);
        Layer.band(width, Math.round(box.height()), Settings.choice(Features.CHOICE_DANMAKU_CHAT_AREA), clear, band);
        if (band[0] > 0) canvas.drawRect(box.left, box.top, box.right, box.top + band[0], outside);
        canvas.drawRect(box.left, box.top + band[1], box.right, box.bottom, outside);
        int count = Layer.laneCount(band[1] - band[0], size, !Layer.clears(clear));
        if (lanes.length != count) resize(count);
        int lane = now >= next ? freeLaneInTurn(now) : -1;
        if (lane >= 0) send(lane, now, duration, width, size);
        int alpha = Layer.opacity(Settings.choice(Features.CHOICE_DANMAKU_CHAT_OPACITY));
        for (Iterator<Flight> it = flights.iterator(); it.hasNext(); ) {
            Flight flight = it.next();
            float x = box.left + Layer.x(width, flight.width, now - flight.start, duration);
            float y = box.top + band[0] + (flight.lane + 1) * size * 1.25f;
            outline.setColor(Layer.outlineColor(flight.color));
            outline.setAlpha(alpha);
            fill.setColor(flight.color);
            fill.setAlpha(alpha);
            if (flight.styled != null) flight.styled.draw(canvas, x, y, outline, fill);
            else {
                canvas.drawText(flight.text, x, y, outline);
                canvas.drawText(flight.text, x, y, fill);
            }
            if (now - flight.start >= duration) it.remove();
        }
        postInvalidateOnAnimation();
    }

    /** Makes [count] lanes, those kept still busy until their message moves on; messages in lanes that are gone leave at once. */
    private void resize(int count) {
        lanes = Arrays.copyOf(lanes, count);
        for (Iterator<Flight> it = flights.iterator(); it.hasNext(); ) if (it.next().lane >= count) it.remove();
    }

    /** The first lane free at [now] after the last one used, round again from the top; -1 when none is. */
    private int freeLaneInTurn(long now) {
        // From the farthest in turn back to the nearest, so the nearest free one is kept.
        int free = -1;
        for (int i = lanes.length; i >= 1; i--) {
            int lane = (lastLane + i) % lanes.length;
            if (lanes[lane] <= now) free = lane;
        }
        return free;
    }

    /** Sends the next sample in [lane]; the lane is free again once the message's tail has left a gap behind it. */
    private void send(int lane, long now, long duration, int width, float size) {
        String text = nextSample();
        // Every fifth message stands for one the chat filters highlight.
        int color = sent % 5 == 4 && Settings.working(Features.CHAT_FILTERS) ? Layer.PURPLE : Layer.textColor();
        CustomFonts.EmojiLine styled = CustomFonts.emojiLine(text, fill);
        float textWidth = styled == null ? fill.measureText(text) : styled.width;
        float speed = (width + textWidth) / duration;
        lanes[lane] = now + (long) ((textWidth + size) / Math.max(speed, 0.001f));
        flights.add(new Flight(text, styled, color, lane, now, textWidth));
        lastLane = lane;
        next = now + EVERY_MILLIS;
        sent++;
    }

    /** Picks the next sample passing the comment filter, and previews translation style when danmaku.translate is on. */
    private String nextSample() {
        String filter = Settings.choice(Features.CHOICE_DANMAKU_CHAT_FILTER);
        if (DanmakuTranslate.enabled() && !CommentFilter.EMOJI_ONLY.equals(filter) && sent % 3 == 1) {
            return japanese ? DanmakuTranslate.preview("nice play", "ナイスプレイ", true)
                    : DanmakuTranslate.preview("神回", "epic stream", false);
        }
        String chosen = samples[sent % samples.length];
        for (int i = 0; i < samples.length; i++) {
            String candidate = CommentFilter.preview(samples[(sent + i) % samples.length], filter);
            if (candidate != null) {
                chosen = candidate;
                break;
            }
        }
        return chosen;
    }
}
