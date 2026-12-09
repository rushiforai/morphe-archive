package io.github.sabopura.violatv.chat;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * The background of a chat row: Twitch's own, with ViolaTV's stripe (feature E2) or highlight (feature
 * E3) or first-message green (feature E8) laid over it. Twitch gives a row no background, a plain color, or a drawable of its own; ViolaTV
 * lays its tint over the first two and leaves a drawable of Twitch's alone. A highlight goes over the
 * first-message green, which goes over a stripe. Whatever Twitch sets later is taken as its new background.
 */
final class RowPaint {
    /** Twitch's purple, faint: a highlighted message. */
    static final int HIGHLIGHT = 0x339147FF;
    /** Green, faint: a viewer's first message in the channel (feature E8). */
    static final int FIRST = 0x4D00C853;
    /** Twitch's red, faint, and its line on the row's left: a message that mentions the viewer (chat.mentions). */
    static final int MENTION = 0x29E91916, MENTION_LINE = 0xFFE91916;
    /** The width of a mention's line, in dp. */
    static final float LINE_DP = 3f;
    private static final Map<View, State> ROWS = Collections.synchronizedMap(new WeakHashMap<>());

    private RowPaint() {
    }

    /** What is known of one row. */
    private static final class State {
        /** Twitch's background: null, a ColorDrawable, or a drawable of its own. */
        Drawable twitch;
        boolean stripe;
        int stripeColor;
        boolean highlight;
        boolean first;
        boolean mention;
        /** The background ViolaTV set, and its color. */
        Drawable ours;
        int oursColor;
    }

    /** Lays the stripe [color] over [row], or takes it away. */
    static void stripe(View row, boolean on, int color) {
        State state = state(row);
        state.stripe = on;
        state.stripeColor = color;
        apply(row, state);
    }

    /** Lays the highlight over [row], or takes it away. */
    static void highlight(View row, boolean on) {
        State state = state(row);
        state.highlight = on;
        apply(row, state);
    }

    /** Lays the first-message green over [row], or takes it away. */
    static void first(View row, boolean on) {
        State state = state(row);
        state.first = on;
        apply(row, state);
    }

    /** Lays the mention's tint and line over [row], or takes them away. */
    static void mention(View row, boolean on) {
        State state = state(row);
        state.mention = on;
        apply(row, state);
    }

    /** Twitch gives [row] the background [color]; the row's highlight is [highlight]. */
    static void twitchColor(View row, int color, boolean highlight) {
        State state = state(row);
        row.setBackgroundColor(color);
        state.twitch = row.getBackground();
        state.ours = null;
        state.highlight = highlight;
        apply(row, state);
    }

    /** The row's state, with whatever Twitch set since ViolaTV last looked taken as Twitch's background. */
    private static State state(View row) {
        State state = ROWS.get(row);
        Drawable now = row.getBackground();
        if (state == null) {
            state = new State();
            state.twitch = now;
            ROWS.put(row, state);
        } else if (now != state.ours || state.ours == null) {
            state.twitch = now;
            state.ours = null;
        }
        return state;
    }

    private static void apply(View row, State state) {
        boolean plain = state.twitch == null || state.twitch instanceof ColorDrawable;
        if (!plain || !(state.mention || state.highlight || state.first || state.stripe)) {
            if (state.ours != null) row.setBackground(state.twitch);
            state.ours = null;
            return;
        }
        int base = state.twitch == null ? 0 : ((ColorDrawable) state.twitch).getColor();
        int color = over(state.mention ? MENTION : state.highlight ? HIGHLIGHT : state.first ? FIRST : state.stripeColor, base);
        if (state.ours != null && state.oursColor == color && state.ours instanceof Marked == state.mention) return;
        Drawable ours = state.mention ? new Marked(color, Math.round(LINE_DP * row.getResources().getDisplayMetrics().density)) : new ColorDrawable(color);
        row.setBackground(ours);
        state.ours = ours;
        state.oursColor = color;
    }

    /** A mention's background: its color, and the line on its left [line] pixels wide. */
    static final class Marked extends ColorDrawable {
        final int line;
        private final Paint paint = new Paint();

        Marked(int color, int line) {
            super(color);
            this.line = line;
            paint.setColor(MENTION_LINE);
        }

        @Override
        public void draw(Canvas canvas) {
            super.draw(canvas);
            Rect bounds = getBounds();
            canvas.drawRect(bounds.left, bounds.top, bounds.left + line, bounds.bottom, paint);
        }
    }

    /** [top] laid over [base], both ARGB, as a view draws one color over another. */
    static int over(int top, int base) {
        int topAlpha = top >>> 24, baseAlpha = base >>> 24;
        int alpha = topAlpha + baseAlpha * (255 - topAlpha) / 255;
        if (alpha == 0) return 0;
        int color = alpha << 24;
        for (int shift = 0; shift <= 16; shift += 8) {
            int t = (top >> shift) & 0xFF, b = (base >> shift) & 0xFF;
            int mixed = (t * topAlpha + b * baseAlpha * (255 - topAlpha) / 255) / alpha;
            color |= Math.min(255, mixed) << shift;
        }
        return color;
    }
}
