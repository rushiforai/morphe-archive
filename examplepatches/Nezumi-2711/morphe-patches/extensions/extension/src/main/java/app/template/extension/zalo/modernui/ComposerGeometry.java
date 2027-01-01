package app.template.extension.zalo.modernui;

/**
 * The sizes and curves of {@link FloatingComposer}, without Android types. Everything is in dp.
 */
final class ComposerGeometry {
    private ComposerGeometry() { }

    /** From the screen's edges to the pill, the circle and the reply card. */
    static final float EDGE = 10f;
    /** Between the pill and the circle, the card, the formatting row and what is below. */
    static final float GAP = 8f;
    static final float PILL = 44f;
    static final float PILL_RADIUS = 22f;
    static final float CARD_RADIUS = 16f;
    /** Zalo's input buttons and the height of its input row. */
    static final float BUTTON = 42f;
    static final float ROW = 48f;
    /** Paddings of the input row: with the pill centred in Zalo's 48dp they leave {@link #GAP} above and below it. */
    static final float ROW_PAD_VERTICAL = GAP - (ROW - PILL) / 2f;
    static final float ROW_PAD_START = EDGE;
    /** Puts the centre of Zalo's 42dp gallery and Send buttons on the centre of the circle. */
    static final float ROW_PAD_END = EDGE + (PILL - BUTTON) / 2f;
    /** The sticker button's right margin in the input row: its right edge is the pill's. */
    static final float STICKER_MARGIN_END = EDGE + PILL + GAP - ROW_PAD_END;
    /** Zalo's Send arrow has its weight on its left: this much to the right, it looks centred in the circle. */
    static final float SEND_SHIFT = 2.5f;
    static final float TEXT_INSET = 14f;
    static final float TEXT_INSET_BESIDE_BUTTON = 2f;

    /** From the button that sits on the circle to what precedes it, with a sticker slot of the width. */
    static float circleMargin(float sticker) {
        return sticker + GAP + (PILL - BUTTON) / 2f;
    }

    /**
     * The message field's right margin. {@code mode} is the bar's: 0 buttons, 1 Send, 2 close (sticker search);
     * {@code functions} is the width of the button group, margins included.
     */
    static float inputMarginEnd(int mode, float functions, float sticker) {
        float circle = BUTTON + circleMargin(sticker);
        return mode == 0 && functions > 0f ? functions : circle;
    }

    /** A rounded rectangle. */
    static final class Box {
        float left;
        float top;
        float right;
        float bottom;
        float radius;

        Box() { }

        Box(float left, float top, float right, float bottom, float radius) {
            set(left, top, right, bottom, radius);
        }

        Box set(float left, float top, float right, float bottom, float radius) {
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
            this.radius = Math.max(0f, Math.min(radius, Math.min(right - left, bottom - top) / 2f));
            return this;
        }

        float width() {
            return right - left;
        }

        float height() {
            return bottom - top;
        }

        float centerX() {
            return (left + right) / 2f;
        }
    }

    /** The pill in the input row, whose paddings leave {@code contentTop..contentBottom}; a circle follows it or not. */
    static Box pill(float width, float contentTop, float contentBottom, boolean circle) {
        float inset = (ROW - PILL) / 2f;
        float right = width - EDGE - (circle ? PILL + GAP : 0f);
        return new Box(EDGE, contentTop + inset, right, contentBottom - inset, PILL_RADIUS);
    }

    /** The circle beside the pill's last line. */
    static Box circle(float width, Box pill) {
        return new Box(width - EDGE - PILL, pill.bottom - PILL, width - EDGE, pill.bottom, PILL_RADIUS);
    }

    // ==================== the reply card ====================

    private static final float[][] GAP_CURVE = {
        // Progress, gap between the card and the pill, slope: it lingers between 0 and 8, where the neck is.
        { 0f, -44f, 100f }, { 0.5f, 0f, 38f }, { 0.74f, 4.2f, 15f }, { 1f, GAP, 46f },
    };

    static float clamp(float value, float low, float high) {
        return value < low ? low : value > high ? high : value;
    }

    static float lerp(float from, float to, float t) {
        return from + (to - from) * t;
    }

    static float smooth(float t) {
        t = clamp(t, 0f, 1f);
        return t * t * (3f - 2f * t);
    }

    /** The gap for the rise spring at {@code progress}: cubic Hermite segments, straight past the ends. */
    static float gapAt(float progress) {
        float[] first = GAP_CURVE[0];
        float[] last = GAP_CURVE[GAP_CURVE.length - 1];
        if (progress <= first[0]) return first[1] + (progress - first[0]) * first[2];
        if (progress >= last[0]) return last[1] + (progress - last[0]) * last[2];
        int index = 0;
        while (progress > GAP_CURVE[index + 1][0]) index++;
        float[] a = GAP_CURVE[index];
        float[] b = GAP_CURVE[index + 1];
        float length = b[0] - a[0];
        float t = (progress - a[0]) / length;
        float t2 = t * t;
        float t3 = t2 * t;
        return (2 * t3 - 3 * t2 + 1) * a[1] + (t3 - 2 * t2 + t) * length * a[2]
            + (-2 * t3 + 3 * t2) * b[1] + (t3 - t2) * length * b[2];
    }

    /** How far the two shapes melt into each other: nothing while the card is hidden or at rest. */
    static float neck(float strength, float progress, float gap) {
        float apart = gap <= 0f ? 1f : (float) Math.pow(Math.max(0f, 1f - (gap / GAP) * (gap / GAP)), 0.6);
        return strength * smooth(progress / 0.34f) * apart;
    }

    /** The part of the neck that is taken away at its middle as the card leaves. */
    static float taper(float gap) {
        return clamp((gap + 10f) / 12f, 0f, 1f);
    }

    /** Where the neck is pinched, and half of the width over which it tapers. */
    static float neckCenter(Box pill, Box card) {
        return (Math.max(pill.left, card.left) + Math.min(pill.right, card.right)) / 2f;
    }

    static float neckHalfWidth(Box pill, Box card) {
        return Math.min(pill.width(), card.width()) * 0.36f;
    }

    /** The pill giving under the card: {@code squash} lowers its top and widens it. */
    static Box squashed(Box pill, float squash) {
        return new Box(pill.left - squash * 0.6f, pill.top + squash, pill.right + squash * 0.6f, pill.bottom, PILL_RADIUS);
    }

    /**
     * The card on its way between the pill and {@code rest}, the place Zalo gives it ({@link #GAP} above the pill
     * when nothing is between them): {@code rise} moves and grows it in height, {@code wide} in width.
     */
    static Box card(Box pill, Box rest, float rise, float wide) {
        float grown = clamp(rise, 0f, 1f);
        float spread = clamp(wide, 0f, 1.012f);
        float narrow = Math.min(0.6f * rest.width(), pill.width() - 16f);
        float width = lerp(narrow, rest.width(), spread);
        float center = lerp(pill.centerX(), rest.centerX(), clamp(wide, 0f, 1f));
        float height = lerp(40f, rest.height(), grown);
        float bottom = rest.bottom + GAP - gapAt(rise);
        return new Box(center - width / 2f, bottom - height, center + width / 2f, bottom,
            lerp(PILL_RADIUS, CARD_RADIUS, smooth(spread)));
    }
}
