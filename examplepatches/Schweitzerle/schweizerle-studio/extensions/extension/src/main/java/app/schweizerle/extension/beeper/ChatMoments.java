package app.schweizerle.extension.beeper;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/** Small elements inside a chat that the patches draw, each behind a marker colour of its own. */
final class ChatMoments {
    private static final int FAMILY = 0xE;
    private static final int KIND_SHIFT = 12;
    private static final int VALUE_MASK = 0xFFF;
    private static final float BUBBLE_RADIUS_DP = 16f;
    static final int DAY_FLOATING = 1, DAY_INLINE = 2, REPLY = 3, UNREAD = 4;
    static final int CHIP = 5, TYPING = 6, LINE = 7, QUOTE = 8, LINK = 9, VOICE = 10, VEIL = 11;

    private static final RectF BOX = new RectF();
    private static final Path OUTLINE = new Path();

    private ChatMoments() {
    }

    /** The colour that makes a shape one of these elements. The value is up to the element. */
    static int marker(int kind, int value) {
        return RowGlass.tag(FAMILY) | (kind << KIND_SHIFT) | (value & VALUE_MASK);
    }

    static boolean isKind(int color, int kind) {
        return RowGlass.isTagged(color, FAMILY) && (color & 0xFFFF) >> KIND_SHIFT == kind;
    }

    /** The two elements that keep Beeper's own outline, which may have a different radius in each corner. */
    static boolean drawPath(Canvas canvas, Path path, Paint paint) {
        if (ReplyLine.isLine(paint)) {
            ReplyLine.drawPath(canvas, path);
            return true;
        }
        int tag = RowGlass.tagged(paint, FAMILY);
        if (tag < 0) return false;
        path.computeBounds(BOX, true);
        pane(canvas, tag >> KIND_SHIFT, path, BUBBLE_RADIUS_DP * Resources.getSystem().getDisplayMetrics().density
                * Corners.factor());
        return true;
    }

    private static void pane(Canvas canvas, int kind, Path shape, float radius) {
        if (kind == QUOTE) ReplyLine.drawQuote(canvas, shape, BOX, radius);
        else if (kind == LINK) LinkCard.draw(canvas, shape, BOX, radius);
    }

    static boolean draw(Canvas canvas, float left, float top, float right, float bottom, float radius, Paint paint) {
        int tag = RowGlass.tagged(paint, FAMILY);
        if (tag < 0) return false;
        try {
            switch (tag >> KIND_SHIFT) {
                case DAY_FLOATING:
                    DayPill.drawFloating(canvas, left, top, right, bottom);
                    break;
                case DAY_INLINE:
                    DayPill.drawInline(canvas, left, top, right, bottom, tag & VALUE_MASK);
                    break;
                case REPLY:
                    ReplyPuck.draw(canvas, left, top, right, bottom);
                    break;
                case UNREAD:
                    Horizon.draw(canvas, left, top, right, bottom);
                    break;
                case CHIP:
                    Reactions.draw(canvas, left, top, right, bottom, tag & VALUE_MASK);
                    break;
                case TYPING:
                    TypingDrops.draw(canvas, left, top, right, bottom);
                    break;
                case VOICE:
                    VoiceWave.draw(canvas, left, top, right, bottom);
                    break;
                case VEIL:
                    Veil.draw(canvas, left, top, right, bottom);
                    break;
                case QUOTE:
                case LINK:
                    BOX.set(left, top, right, bottom);
                    OUTLINE.rewind();
                    OUTLINE.addRoundRect(BOX, radius, radius, Path.Direction.CW);
                    pane(canvas, tag >> KIND_SHIFT, OUTLINE, radius);
                    break;
                default:
                    break;
            }
        } catch (RuntimeException e) {
            // The text or icon on top stays usable without its background.
        }
        return true;
    }

    /** The contact's colour or the theme changed. */
    static void refresh() {
        DayPill.refresh();
        ReplyPuck.refresh();
        Horizon.refresh();
        TypingDrops.refresh();
        ToneNodes.refresh();
    }

    static void resetSettings() {
        DayPill.resetSettings();
        ReplyPuck.resetSettings();
        ChatDetails.resetSettings();
        ChatTone.reset();
    }
}
