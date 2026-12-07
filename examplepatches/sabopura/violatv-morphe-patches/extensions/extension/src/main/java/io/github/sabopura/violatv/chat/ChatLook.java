package io.github.sabopura.violatv.chat;

import android.graphics.Color;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import java.util.Map;
import java.util.WeakHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.OnWindow;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature E2. Twitch's chat has no size for its text and no spacing between lines, and gives its text
 * its look again each time it shows a message in a row. While the switch is on, just before the chat
 * list draws, each row's text that Twitch has given its own size again is sized and spaced as chosen,
 * each row gets the chosen room above and below it (most messages take one line, where a line spacing
 * alone would change nothing), and every other row is tinted over the background Twitch gives it (RowPaint).
 */
public final class ChatLook {
    private static final int FEATURE = Features.CHAT_LOOK;

    private ChatLook() {
    }

    /**
     * Hook (ReplaceResult where the chat's list view takes its RecyclerView): follows the list while it is on screen
     * (a list closed with its stream is let go: QA 1.1.0, Q13b).
     */
    public static View list(View list) {
        try {
            if (list instanceof ViewGroup && on()) OnWindow.preDraw(list, new Look((ViewGroup) list), error -> Guard.failed(FEATURE, error));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return list;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** How much larger than Twitch's the text is, for the chosen size. */
    static float scale(String size) {
        switch (size) {
            case "small": return 0.85f;
            case "large": return 1.15f;
            case "larger": return 1.3f;
            default: return 1f;
        }
    }

    /** The line spacing, as a multiple of the text's height, for the chosen spacing. */
    static float spacing(String spacing) {
        switch (spacing) {
            case "roomy": return 1.2f;
            case "roomier": return 1.4f;
            default: return 1f;
        }
    }

    /** The room added above and below a row, in pixels, for a [spacing] and text [textSize] pixels high. */
    static int gap(float spacing, float textSize) {
        return Math.round((spacing - 1f) * textSize);
    }

    /** The tint for every other row: light on dark text's background, dark on light. */
    static int tint(int textColor) {
        return luminance(textColor) > 0.5 ? 0x14FFFFFF : 0x0E000000;
    }

    static double luminance(int color) {
        return (0.299 * ((color >> 16) & 0xFF) + 0.587 * ((color >> 8) & 0xFF) + 0.114 * (color & 0xFF)) / 255;
    }

    /** Keeps one chat list's rows as chosen, before each frame it draws. */
    static final class Look implements ViewTreeObserver.OnPreDrawListener {
        private final ViewGroup list;
        /** For each text: the size Twitch gave it, and the size this gave it. */
        private final Map<TextView, float[]> sized = new WeakHashMap<>();
        /** For each row: the padding above and below Twitch gave it, and the padding this gave it. */
        private final Map<View, int[]> padded = new WeakHashMap<>();

        Look(ViewGroup list) {
            this.list = list;
        }

        @Override
        public boolean onPreDraw() {
            try {
                if (!on()) return true;
                float scale = scale(Settings.choice(Features.CHOICE_CHAT_LOOK_TEXT_SIZE));
                float spacing = spacing(Settings.choice(Features.CHOICE_CHAT_LOOK_SPACING));
                boolean rows = "tinted".equals(Settings.choice(Features.CHOICE_CHAT_LOOK_ROWS));
                for (int i = 0; i < list.getChildCount(); i++) {
                    View row = list.getChildAt(i);
                    TextView text = size(row, scale, spacing);
                    space(row, text == null ? 0 : gap(spacing, text.getTextSize()));
                    paint(row, rows && positionOf(row) % 2 == 1, text);
                }
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
            return true;
        }

        /** Sizes and spaces the texts of [view] as chosen; returns the last text found. */
        private TextView size(View view, float scale, float spacing) {
            if (view instanceof TextView) {
                TextView text = (TextView) view;
                float now = text.getTextSize();
                float[] was = sized.get(text);
                float twitch = was != null && was[1] == now ? was[0] : now;
                float wanted = twitch * scale;
                if (wanted != now) text.setTextSize(TypedValue.COMPLEX_UNIT_PX, wanted);
                sized.put(text, new float[] {twitch, wanted});
                if (text.getLineSpacingMultiplier() != spacing) text.setLineSpacing(text.getLineSpacingExtra(), spacing);
                return text;
            }
            TextView last = null;
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) {
                    TextView found = size(group.getChildAt(i), scale, spacing);
                    if (found != null) last = found;
                }
            }
            return last;
        }

        /** Gives [row] [gap] more room above and below than Twitch gave it, again after Twitch pads it again. */
        private void space(View row, int gap) {
            int top = row.getPaddingTop();
            int bottom = row.getPaddingBottom();
            int[] was = padded.get(row);
            boolean ours = was != null && was[2] == top && was[3] == bottom;
            int twitchTop = ours ? was[0] : top;
            int twitchBottom = ours ? was[1] : bottom;
            if (twitchTop + gap != top || twitchBottom + gap != bottom) row.setPadding(row.getPaddingLeft(), twitchTop + gap, row.getPaddingRight(), twitchBottom + gap);
            padded.put(row, new int[] {twitchTop, twitchBottom, twitchTop + gap, twitchBottom + gap});
        }

        /** Stripes [row] when [odd], in a shade that suits its text. */
        private void paint(View row, boolean odd, TextView text) {
            RowPaint.stripe(row, odd, tint(text == null ? Color.WHITE : text.getCurrentTextColor()));
        }
    }

    /** A bridge: the patch fills this with RecyclerView's place of a row in its list (-1 when none). */
    static int positionOf(View row) {
        return -1;
    }
}
